/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
//
// 作成・更新の画面（BusinessDataFormPage）の状態のフック。
// - useFormRoute: 道から作成（`/tables/new`）か更新（`/tables/edit`）かを決め、テーブル・行の印 rowToken・戻り先を読む。
// - useBusinessDataFormState: 定義は用途（作成 CREATE・更新 UPDATE）つきで読み、更新では今の行も読む。定義が古くなったら
//   読み直して知らせる。作業ロールが変わったら、または更新の行の印が引けなければ、同じテーブルの一覧へ置き換えて移る。
//   入力の起点は reconcileForm が描く途中で作る・作り直す（定義が変わったら、今も入力できるカラムの入力だけを残す）。
//   時点を表す型があるフォームは、表示のタイムゾーンが ready になってから開き、そのタイムゾーンを固定する
//   （開いている間に変わっても、入れた文字の意味を変えない）。入力不可の参照の項目は、送る本文・変更の有無・画面の検証
//   から外す。更新の画面の LOOKUP の保存済みの値のラベルを読む（定義の読み直しで世代を進める）。
// - useFormInputs: 文字を書き換えたら、その欄の夏時間の2択の選択と確かめの結果を解く。2択を選んだら、その欄を選んだ側で
//   確かめ直し、その欄の誤りを消す。欄を離れたら、その欄だけを確かめる（validateFieldOnBlur）。
// - useFormLeaveGuards: 画面を離れるときは useUnsavedGuard が止める。作業ロールの切り替えの前の確かめは、変更のある間
//   だけ登録する。切り替えを選んだら入力を捨てて切り替え、切り替えの後は一覧へ移る。どちらも同じダイアログで出す。
// - フックの中の効果の順（定義・行の読み込み → 一覧へ移る → ラベルの読み込み）は、画面の効果の順そのもののため変えない。
import {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
  type Dispatch,
  type RefObject,
  type SetStateAction,
} from 'react'
import { useLocation, type NavigateFunction } from 'react-router'
import { TABLE_PATHS, toTablePath, type TableRef } from '../../app/navigation/tablePlaceholderPath'
import { useWorkRole } from '../../app/work-role/WorkRoleProvider'
import type { OverlapChoice } from '../../shared/format/timeZone'
import { useUnsavedGuard } from '../../shared/unsaved-guard/useUnsavedGuard'
import { getDefinition } from './businessDataApi'
import type { ColumnDefinition, RowDetail, TableDefinition } from './businessDataTypes'
import { hasFormChanges, resolveFormDateTime, type FormMode, type FormTime } from './formDiff'
import { validateFieldOnBlur } from './formFieldErrors'
import { reconcileForm, type FormState, type TopNotice } from './reconcileForm'
import { chooseFieldKind, lockedReferenceColumns } from './references/referenceField'
import {
  useReferenceLabels,
  type LabelItem,
  type ReferenceLabelState,
} from './references/useReferenceLabels'
import { useTableRefFromSearch } from './tableHookSupport'
import type { FieldErrors } from './useFormSubmit'
import { useRowDetail, type RowDetailState } from './useRowDetail'
import { useTableDefinition, type TableDefinitionState } from './useTableDefinition'
import {
  columnsNeedTimeZone,
  useTablesTimeZone,
  type FieldTimeZone,
  type TablesTimeZone,
} from './useTablesTimeZone'
import type { CellTimeZone } from './valueFormat'

/** 作成・更新の画面の道から読んだ値 */
export interface FormRoute {
  mode: FormMode
  ref: TableRef | null
  itemId: string | null
  /** 履歴の状態の印（更新で詳細へ戻すときに渡す。作成は undefined） */
  token: unknown
  listPath: string
  detailPath: string
}

/** 履歴の状態から印を読む（形が違えば undefined） */
function readRowToken(state: unknown): unknown {
  return typeof state === 'object' && state !== null && 'rowToken' in state
    ? (state as { rowToken: unknown }).rowToken
    : undefined
}

/** 道から作成か更新か・テーブル・行の印・戻り先を読む（forcedMode があれば道より優先する） */
export function useFormRoute(forcedMode: FormMode | undefined): FormRoute {
  const location = useLocation()
  const mode: FormMode = forcedMode ?? (location.pathname === TABLE_PATHS.new ? 'create' : 'update')
  const { ref, itemId } = useTableRefFromSearch(location.search)
  const token = mode === 'update' ? readRowToken(location.state) : undefined
  const listPath = ref === null ? '/' : toTablePath('list', ref, itemId)
  const detailPath = ref === null ? '/' : toTablePath('row', ref, itemId)
  return { mode, ref, itemId, token, listPath, detailPath }
}

/** 組から1つの鍵を除く（無ければ同じ物を返し、描き直しを起こさない） */
function withoutKey<T>(
  record: Readonly<Record<string, T>>,
  key: string,
): Readonly<Record<string, T>> {
  if (!Object.hasOwn(record, key)) {
    return record
  }
  const rest = { ...record }
  delete rest[key]
  return rest
}

/** useFormInputs に渡す値 */
interface UseFormInputsOptions {
  form: FormState | null
  setForm: Dispatch<SetStateAction<FormState | null>>
  setFieldErrors: Dispatch<SetStateAction<FieldErrors>>
  mode: FormMode
  truncated: readonly string[]
  locked: ReadonlySet<string>
  formTime: FormTime
}

/** useFormInputs が返す値 */
interface FormInputHandlers {
  setInput: (column: string, value: string) => void
  chooseOverlap: (column: ColumnDefinition, choice: OverlapChoice) => void
  validateOnBlur: (column: ColumnDefinition) => void
}

/** 入力の書き換え・2択の選択・欄を離れたときの確かめを返す */
function useFormInputs({
  form,
  setForm,
  setFieldErrors,
  mode,
  truncated,
  locked,
  formTime,
}: UseFormInputsOptions): FormInputHandlers {
  const setInput = useCallback(
    (column: string, value: string) => {
      setForm((previous) =>
        previous === null
          ? previous
          : {
              ...previous,
              current: { ...previous.current, [column]: value },
              version: previous.version + 1,
              overlapChoices: withoutKey(previous.overlapChoices, column),
              checks: withoutKey(previous.checks, column),
            },
      )
    },
    [setForm],
  )

  const chooseOverlap = useCallback(
    (column: ColumnDefinition, choice: OverlapChoice) => {
      setForm((previous) => {
        if (previous === null) {
          return previous
        }
        const choices = { ...previous.overlapChoices, [column.column]: choice }
        const text = Object.hasOwn(previous.current, column.column)
          ? previous.current[column.column]
          : ''
        const check = resolveFormDateTime(column, text, {
          timeZone: previous.timeZone,
          overlapChoices: choices,
        })
        return {
          ...previous,
          overlapChoices: choices,
          checks: check === null ? previous.checks : { ...previous.checks, [column.column]: check },
        }
      })
      setFieldErrors((previous) => withoutKey(previous, column.column))
    },
    [setForm, setFieldErrors],
  )

  const validateOnBlur = useCallback(
    (column: ColumnDefinition) => {
      if (form === null) {
        return
      }
      const result = validateFieldOnBlur(column, {
        mode,
        initial: form.initial,
        current: form.current,
        truncated,
        locked,
        formTime,
      })
      const { reason } = result
      if (result.kind === 'date-time') {
        const { check } = result
        setForm((previous) =>
          previous === null
            ? previous
            : { ...previous, checks: { ...previous.checks, [column.column]: check } },
        )
        setFieldErrors((previous) =>
          reason === undefined
            ? withoutKey(previous, column.column)
            : { ...previous, [column.column]: { field: column.column, reason } },
        )
        return
      }
      setFieldErrors((previous) => {
        const next = { ...previous }
        if (reason === undefined) {
          delete next[column.column]
        } else {
          next[column.column] = { field: column.column, reason }
        }
        return next
      })
    },
    [form, mode, truncated, locked, formTime, setForm, setFieldErrors],
  )

  return { setInput, chooseOverlap, validateOnBlur }
}

/** useFormLeaveGuards に渡す値 */
interface UseFormLeaveGuardsOptions {
  dirty: boolean
  /** 離れるときに入力を捨てる */
  discard: () => void
  /** 入力の版の数 */
  version: number
}

/** useFormLeaveGuards が返す値 */
export interface FormLeaveGuards {
  /** 保存の成功の直後などに「変更なし」にする */
  markClean: () => void
  /** 作業ロールの切り替えの確かめの登録を外す（登録していなければ何もしない） */
  unregisterSwitchRef: RefObject<() => void>
  /** 確かめのダイアログを出すか */
  confirming: boolean
  stay: () => void
  leave: () => void
}

/** 画面を離れるときと作業ロールの切り替えの前の確かめを返す */
export function useFormLeaveGuards({
  dirty,
  discard,
  version,
}: UseFormLeaveGuardsOptions): FormLeaveGuards {
  const { registerSwitchGuard } = useWorkRole()
  const [switchPrompt, setSwitchPrompt] = useState<((allowed: boolean) => void) | null>(null)
  const unregisterSwitchRef = useRef<() => void>(() => {})
  const guard = useUnsavedGuard(dirty, discard, { version })
  const { markClean } = guard

  useEffect(() => {
    if (!dirty) {
      return undefined
    }
    const unregister = registerSwitchGuard(
      () =>
        new Promise<boolean>((resolve) => {
          setSwitchPrompt(() => resolve)
        }),
    )
    unregisterSwitchRef.current = unregister
    return () => {
      unregister()
      unregisterSwitchRef.current = () => {}
    }
  }, [dirty, registerSwitchGuard])

  const stay = useCallback(() => {
    if (guard.blocked) {
      guard.stay()
    } else if (switchPrompt !== null) {
      switchPrompt(false)
      setSwitchPrompt(null)
    }
  }, [guard, switchPrompt])

  const leave = useCallback(() => {
    if (guard.blocked) {
      guard.leave()
    } else if (switchPrompt !== null) {
      markClean()
      unregisterSwitchRef.current()
      switchPrompt(true)
      setSwitchPrompt(null)
    }
  }, [guard, switchPrompt, markClean])

  return {
    markClean,
    unregisterSwitchRef,
    confirming: guard.blocked || switchPrompt !== null,
    stay,
    leave,
  }
}

/** 空の一覧（描くたびに新しい配列を作らない） */
const NO_COLUMNS: readonly ColumnDefinition[] = []
const NO_COLUMNS_NAMES: readonly string[] = []

/** useBusinessDataFormState に渡す値 */
interface UseBusinessDataFormStateOptions {
  route: FormRoute
  /** 作業ロールの読み込みが済んだか */
  settled: boolean
  roleId: number | null
  navigate: NavigateFunction
  /** 今の時刻を返す関数（開いたときに1回だけ呼ぶ） */
  now: () => Date
}

/** 作成・更新の画面の状態 */
export interface BusinessDataFormState extends FormInputHandlers {
  definitionState: TableDefinitionState
  definition: TableDefinition | null
  /** 定義が変わったことを知らせるか */
  definitionChanged: boolean
  onDefinitionStale: () => void
  detail: RowDetailState
  /** 更新の今の行（作成・読み込み前は null） */
  row: RowDetail | null
  truncated: readonly string[]
  columns: readonly ColumnDefinition[]
  /** 時点を表す型があり、表示のタイムゾーンが要るか */
  needsTimeZone: boolean
  time: TablesTimeZone
  /** 開いたときの今の時刻（ISO 8601） */
  nowText: string
  form: FormState | null
  setForm: Dispatch<SetStateAction<FormState | null>>
  fieldErrors: FieldErrors
  setFieldErrors: Dispatch<SetStateAction<FieldErrors>>
  notice: TopNotice | null
  setNotice: Dispatch<SetStateAction<TopNotice | null>>
  /** 書き込みの 403 を受けたか */
  forbidden: boolean
  setForbidden: Dispatch<SetStateAction<boolean>>
  /** フォームを開いたときに固定した表示のタイムゾーン（時点の型が無いフォームは null） */
  fixedTimeZone: string | null
  formTime: FormTime
  cellTimeZone: CellTimeZone
  fieldTimeZone: FieldTimeZone
  locked: ReadonlySet<string>
  /** 未保存の変更があるか（403 の後は無いものとする） */
  dirty: boolean
  /** 入力を開いたときの値に戻す */
  discard: () => void
  /** LOOKUP で選んだ行のラベル（カラムごと。クリアは null） */
  picked: Readonly<Record<string, string | null>>
  pick: (column: string, label: string | null) => void
  referenceLabels: ReferenceLabelState
}

/** 作業ロールが変わったら、または更新の行が引けなければ一覧へ置き換えて移る */
function useLeaveOnRoleChange(
  settled: boolean,
  roleId: number | null,
  missing: boolean,
  listPath: string,
  navigate: NavigateFunction,
): void {
  // 作業ロールの読み込みが済んだときの ID を覚える（描く途中で状態に反映する）
  const [startRoleId, setStartRoleId] = useState<number | null | undefined>(undefined)
  if (settled && startRoleId === undefined) {
    setStartRoleId(roleId)
  }
  const workRoleChanged = settled && startRoleId !== undefined && startRoleId !== roleId
  useEffect(() => {
    if (workRoleChanged || missing) {
      void navigate(listPath, { replace: true })
    }
  }, [workRoleChanged, missing, listPath, navigate])
}

/** フォームの日時の受け渡しと、書式・日時の欄に渡す表示のタイムゾーン（固定した値。時点の型が無ければ今の値） */
function useFormTimeZone(
  form: FormState | null,
  time: TablesTimeZone,
): {
  fixedTimeZone: string | null
  formTime: FormTime
  cellTimeZone: CellTimeZone
  fieldTimeZone: FieldTimeZone
} {
  const fixedTimeZone = form?.timeZone ?? null
  const overlapChoices = form?.overlapChoices
  const formTime = useMemo<FormTime>(
    () => ({ timeZone: fixedTimeZone, overlapChoices: overlapChoices ?? {} }),
    [fixedTimeZone, overlapChoices],
  )
  const cellTimeZone = useMemo<CellTimeZone>(
    () => (fixedTimeZone === null ? time.cell : { status: 'ready', timeZone: fixedTimeZone }),
    [fixedTimeZone, time.cell],
  )
  const fieldTimeZone = useMemo<FieldTimeZone>(
    () => (fixedTimeZone === null ? time.field : { status: 'ready', timeZone: fixedTimeZone }),
    [fixedTimeZone, time.field],
  )
  return { fixedTimeZone, formTime, cellTimeZone, fieldTimeZone }
}

/** 更新の画面の LOOKUP の保存済みの値のラベルを読む（定義の識別を世代にする） */
function useFormReferenceLabels(
  mode: FormMode,
  definition: TableDefinition | null,
  ref: TableRef | null,
  form: FormState | null,
  columns: readonly ColumnDefinition[],
  truncated: readonly string[],
): ReferenceLabelState {
  const labelItems = useMemo<LabelItem[]>(() => {
    if (mode !== 'update' || definition === null || ref === null || form === null) {
      return []
    }
    return columns
      .filter(
        (column) =>
          chooseFieldKind(column, mode, truncated).kind === 'lookup' &&
          Object.hasOwn(form.initial, column.column) &&
          form.initial[column.column] !== '',
      )
      .map((column) => ({
        column: column.column,
        source: { schemaName: ref.schemaName, tableName: ref.tableName, column: column.column },
        value: form.initial[column.column],
      }))
  }, [mode, definition, ref, form, columns, truncated])
  const labelKey = labelItems.length === 0 || form === null ? '' : form.definitionKey
  return useReferenceLabels(labelItems, labelKey)
}

/** openForm に渡す値 */
interface OpenFormInput {
  form: FormState | null
  setForm: Dispatch<SetStateAction<FormState | null>>
  setNotice: Dispatch<SetStateAction<TopNotice | null>>
  definition: TableDefinition | null
  mode: FormMode
  row: RowDetail | null
  truncated: readonly string[]
  needsTimeZone: boolean
  /** 今の表示のタイムゾーン（ready のときだけ） */
  timeZone: string | null
}

/**
 * 入力の起点を作る・作り直す（描く途中で状態に反映する）。定義と、更新では今の値を読み、時点の型があれば表示の
 * タイムゾーンも ready になった後に開く。
 */
function openForm({
  form,
  setForm,
  setNotice,
  definition,
  mode,
  row,
  truncated,
  needsTimeZone,
  timeZone,
}: OpenFormInput): void {
  const timeZoneReady = !needsTimeZone || timeZone !== null
  if (definition === null || (mode !== 'create' && row === null) || !timeZoneReady) {
    return
  }
  const next = reconcileForm(form, {
    definition,
    mode,
    rowValues: row?.values ?? {},
    truncated,
    timeZone: needsTimeZone ? timeZone : null,
  })
  if (next.kind === 'open') {
    setForm(next.form)
  } else if (next.kind === 'rebase') {
    setForm(next.form)
    setNotice(next.notice)
  }
}

/** 作成・更新の画面の状態を返す */
export function useBusinessDataFormState({
  route,
  settled,
  roleId,
  navigate,
  now,
}: UseBusinessDataFormStateOptions): BusinessDataFormState {
  const { mode, ref, token, listPath } = route
  const definitionState = useTableDefinition(
    ref,
    getDefinition,
    mode === 'create' ? 'CREATE' : 'UPDATE',
  )
  const { definition, reload: reloadDefinition } = definitionState
  const [definitionChanged, setDefinitionChanged] = useState(false)
  const onDefinitionStale = useCallback(() => {
    setDefinitionChanged(true)
    reloadDefinition()
  }, [reloadDefinition])
  const detail = useRowDetail(mode === 'update' ? ref : null, token, definition, onDefinitionStale)
  const [form, setForm] = useState<FormState | null>(null)
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [notice, setNotice] = useState<TopNotice | null>(null)
  const [forbidden, setForbidden] = useState(false)
  const [picked, setPicked] = useState<Readonly<Record<string, string | null>>>({})

  const row = mode === 'update' && detail.status === 'ready' ? detail.row : null
  const truncated = row?.truncatedColumns ?? NO_COLUMNS_NAMES
  const needsTimeZone = definition !== null && columnsNeedTimeZone(definition.detailColumns)
  const time = useTablesTimeZone(needsTimeZone)
  const [nowText] = useState(() => now().toISOString())

  useLeaveOnRoleChange(
    settled,
    roleId,
    mode === 'update' && detail.status === 'missing',
    listPath,
    navigate,
  )

  openForm({
    form,
    setForm,
    setNotice,
    definition,
    mode,
    row,
    truncated,
    needsTimeZone,
    timeZone: time.timeZone,
  })

  const columns = definition?.detailColumns ?? NO_COLUMNS
  const zones = useFormTimeZone(form, time)
  const locked = useMemo(
    () => lockedReferenceColumns(columns, mode, truncated),
    [columns, mode, truncated],
  )
  const dirty =
    form !== null &&
    !forbidden &&
    hasFormChanges(columns, mode, form.initial, form.current, truncated, locked)
  const referenceLabels = useFormReferenceLabels(mode, definition, ref, form, columns, truncated)
  const discard = useCallback(() => {
    setForm((previous) =>
      previous === null
        ? previous
        : { ...previous, current: previous.initial, overlapChoices: {}, checks: {} },
    )
  }, [])
  const pick = useCallback((column: string, label: string | null) => {
    setPicked((previous) => ({ ...previous, [column]: label }))
  }, [])
  const inputs = useFormInputs({
    form,
    setForm,
    setFieldErrors,
    mode,
    truncated,
    locked,
    formTime: zones.formTime,
  })

  return {
    definitionState,
    definition,
    definitionChanged,
    onDefinitionStale,
    detail,
    row,
    truncated,
    columns,
    needsTimeZone,
    time,
    nowText,
    form,
    setForm,
    fieldErrors,
    setFieldErrors,
    notice,
    setNotice,
    forbidden,
    setForbidden,
    ...zones,
    locked,
    dirty,
    discard,
    picked,
    pick,
    referenceLabels,
    ...inputs,
  }
}
