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
// S3 行の作成・S4 行の更新（Intent 261016-business-data-views の U3 の L7、D19〜D25a・D2・D3・D4・F4・F6・F7・F8、
// frontend-components.md の 4節、interaction-spec.md の BusinessDataFormPage、mockups.md の 4節、AC2.1.x・AC2.2.x・AC2.4.x）。
// - 作成は `/tables/new`、更新は `/tables/edit`（主キーは履歴の状態の印 rowToken で記憶から引く。D2）。どちらもこの画面で、
//   道で作成か更新かを決める（registration の同じ lazy）。
// - フォームは定義の詳細のカラムから作る（D19）。入力にするのは作成の editableOnCreate・更新の editableOnUpdate（省略した
//   値のカラムを除く）で、ほかは更新では読み取りで出す。部品は formPart に従い、BIGINT・DECIMAL は文字の入力。
// - 送る本文は formDiff（D20）、画面の検証は formValidation（D21）。誤りは誤りのまとめ（role="alert"）へフォーカスを移し、
//   各入力に FormField の aria-invalid・aria-describedby で結ぶ。入力は消さない（D22）。必須は印と文、aria-required を付ける。
// - 保存中は保存・やめるを押せなくし「保存しています…」、5 秒で「時間がかかっています」（D23）。
// - 保存の成功: markClean() → 切り替えの確かめを外す → 移動 → Toast（D24・D25）。作成で key があればその行の詳細へ、
//   無ければ一覧へ。更新は詳細へ戻る。
//   保存の最中に画面を離れていたら（サイドバー・戻る・作業ロールの切り替え）、届いた結果では何もしない（R-01）。
// - 保存の結果が分からない（D4: A）: 入力を残し、文と確かめる入口（作成は一覧、更新はその行を開き直す）を出す。もう一度押すと
//   「保存済みかもしれません」の確かめ（はじめのフォーカスは「やめる」）を経て送る。
// - 書き込みの 403（D3: A）: S6 の 403 の表示に替え、tables.problem.writeForbidden を出す。入力は捨てる（RQ5: A）。
// - 作業ロールが変わったら（D2: A）、同じテーブルの一覧へ置き換えて移る。変更のある間は、作業ロールの切り替えの前に確かめる（D25a）。
// - 定義が変わったら（F6）、今も入力できるカラムの入力だけを残し、入力できなくなったカラムの変更を捨てて知らせる。
// - 入力には autocomplete="off"（password は new-password）を付ける。行の値を data-testid・id・document.title に入れない。
// - 他テーブル参照（Intent 261029-reference-lookup-cleanup の U3、D1・D2・D5・D13〜D15・D18・D19・D31〜D35）:
//   定義は用途（作成 CREATE・更新 UPDATE）つきで開くたびに読む。カラムごとの部品は ReferenceColumnField（chooseFieldKind）で
//   選ぶ。入力不可の参照の項目は送る本文・変更の有無・画面の検証から外し（D15）、作成の必須の入力不可の項目は保存の前の
//   検証で D13 の文の誤りにして送らない。項目の誤りの文は referenceErrorKey で選ぶ（D31・D32）。LOOKUP のラベルは
//   useReferenceLabels と画面の状態に持つ（D18・D19）。定義の読み直しの後は、入力不可に変わった項目の入力を捨てる（D35）。
// - 日時（Intent 261102-timezone-ui-polish の U4、計画 Step 13、D10〜D22・D35、NFR 設計の Q1: A、W2）:
//   定義の詳細のカラム（参照のラベル・ピッカーを含む）に時点を表す型があるときは、表示のタイムゾーンが ready になってから
//   フォームを開き、そのときのタイムゾーンをフォームに固定する（開いている間に変わっても、入れた文字の意味を変えない。D12）。
//   読み込みの失敗の間はフォームを開かず、読み込み中の表示の位置に「再読み込み」の帯を出し、再読み込みが成功したら開く（Q1: A）。
//   日時の文字の欄（dateTimeInputKind）は DateTimeField。確かめは欄を離れたとき・保存の押下・2択の選択のときだけで、
//   夏時間で2回ある時刻は、作成の欄と更新で変えた欄に2択を出す（D21・D22）。文字を書き換えると2択の選択を解く。
//   案内の今の時差は、画面を開いたときに1回だけ取った今の時刻（now。テストで差し替える）で決める。
// - 分けたもの: 入力の起点の作り直しの判定は reconcileForm（描く途中で結果をその場で状態に反映する）、保存の流れは
//   useFormSubmit、入力の部品は FieldInput、「保存済みかもしれません」の確かめは MaybeSavedModal。
import { Alert, Button, useToast } from 'make-you-chic-ui'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useLocation, useNavigate } from 'react-router'
import { DisplayTimeZoneErrorBar } from '../../app/display-settings/DisplayTimeZoneErrorBar'
import { useDisplayLanguage } from '../../app/i18n/I18nProvider'
import { TABLE_PATHS, toTablePath } from '../../app/navigation/tablePlaceholderPath'
import { useWorkRole } from '../../app/work-role/WorkRoleProvider'
import { NullValue } from '../../shared/null-value/NullValue'
import { LeaveConfirmDialog } from '../../shared/unsaved-guard/LeaveConfirmDialog'
import { useUnsavedGuard } from '../../shared/unsaved-guard/useUnsavedGuard'
import type { OverlapChoice } from '../../shared/format/timeZone'
import { getDefinition } from './businessDataApi'
import type { BusinessFieldError, CellValue, ColumnDefinition } from './businessDataTypes'
import { BusinessDataProblemView } from './BusinessDataProblemView'
import { DateTimeField } from './DateTimeField'
import { FieldInput } from './FieldInput'
import {
  dateTimeInputKind,
  diffForm,
  hasFormChanges,
  resolveFormDateTime,
  type FormMode,
  type FormTime,
} from './formDiff'
import { isRequiredInput, validateValue } from './formValidation'
import { MaybeSavedModal } from './MaybeSavedModal'
import { fieldErrorMessageKey, readProblemMessageKey, referenceErrorKey } from './problemMessage'
import { reconcileForm, type FormState, type TopNotice } from './reconcileForm'
import { ReferenceColumnField } from './references/ReferenceColumnField'
import { chooseFieldKind, lockedReferenceColumns } from './references/referenceField'
import { useReferenceLabels, type LabelItem } from './references/useReferenceLabels'
import {
  dateTimeErrorReason,
  type DateTimeResolution,
  type OverlapOffsets,
} from './resolveDateTimeInput'
import { rowLabelParts, rowLabelText } from './rowLabel'
import { useForbiddenFollowUp, useTableRefFromSearch, useWorkRoleKey } from './tableHookSupport'
import { localizedName, useValueTexts } from './tablesText'
import { useFormSubmit, type FieldErrors } from './useFormSubmit'
import { useRowDetail } from './useRowDetail'
import { useRowWrite, type RowWriteApi } from './useRowWrite'
import { useScreenPresence } from './useScreenPresence'
import { useTableDefinition } from './useTableDefinition'
import { columnsNeedTimeZone, useTablesTimeZone, type FieldTimeZone } from './useTablesTimeZone'
import { formatCell, type CellTimeZone } from './valueFormat'
import './tablesCommon.css'
import './BusinessDataFormPage.css'

/** 空の一覧（描くたびに新しい配列を作らない） */
const NO_COLUMNS: readonly ColumnDefinition[] = []
const NO_COLUMNS_NAMES: readonly string[] = []

/** 履歴の状態から印を読む（形が違えば undefined） */
function readRowToken(state: unknown): unknown {
  return typeof state === 'object' && state !== null && 'rowToken' in state
    ? (state as { rowToken: unknown }).rowToken
    : undefined
}

/** 2択を出すときの2つの時差（2回ある時刻の確かめの結果のときだけ） */
function overlapOf(check: DateTimeResolution | undefined): OverlapOffsets | null {
  if (check === undefined) {
    return null
  }
  if (check.kind === 'overlap-pending') {
    return check.overlap
  }
  return check.kind === 'ok' ? check.overlap : null
}

/** 組から1つの鍵を除く（無ければ同じ物を返す） */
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

/** 今の時刻を返す（既定。テストで差し替える） */
const systemNow = (): Date => new Date()

export interface BusinessDataFormPageProps {
  /** 作成か更新か（無ければ道で決める） */
  mode?: FormMode
  /** 書き込みの API（テストで差し替える） */
  api?: RowWriteApi
  /** 今の時刻を返す関数（日時の案内の今の時差に使う。開いたときに1回だけ呼ぶ。テストで差し替える） */
  now?: () => Date
}

/** S3 行の作成・S4 行の更新 */
export function BusinessDataFormPage({
  mode: forcedMode,
  api,
  now = systemNow,
}: BusinessDataFormPageProps) {
  const { t } = useTranslation()
  const language = useDisplayLanguage()
  const texts = useValueTexts()
  const toast = useToast()
  const location = useLocation()
  const navigate = useNavigate()
  const beginPresence = useScreenPresence()
  const mode: FormMode = forcedMode ?? (location.pathname === TABLE_PATHS.new ? 'create' : 'update')
  const { ref, itemId } = useTableRefFromSearch(location.search)
  const { settled, roleId } = useWorkRoleKey()
  const { registerSwitchGuard } = useWorkRole()
  const followUp = useForbiddenFollowUp()
  const token = mode === 'update' ? readRowToken(location.state) : undefined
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
  const write = useRowWrite(ref ?? { schemaName: '', tableName: '' }, api)
  const [form, setForm] = useState<FormState | null>(null)
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [notice, setNotice] = useState<TopNotice | null>(null)
  const [forbidden, setForbidden] = useState(false)
  const [summaryFocus, setSummaryFocus] = useState(0)
  const [switchPrompt, setSwitchPrompt] = useState<((allowed: boolean) => void) | null>(null)
  const [startRoleId, setStartRoleId] = useState<number | null | undefined>(undefined)
  /** LOOKUP で選んだ行のラベル（カラムごと。クリアは null。D19） */
  const [picked, setPicked] = useState<Readonly<Record<string, string | null>>>({})
  const headingRef = useRef<HTMLHeadingElement | null>(null)
  const summaryRef = useRef<HTMLDivElement | null>(null)
  const fieldsRef = useRef<HTMLDivElement | null>(null)
  const unregisterSwitchRef = useRef<() => void>(() => {})

  const listPath = ref === null ? '/' : toTablePath('list', ref, itemId)
  const detailPath = ref === null ? '/' : toTablePath('row', ref, itemId)
  const row = mode === 'update' && detail.status === 'ready' ? detail.row : null
  const truncated = row?.truncatedColumns ?? NO_COLUMNS_NAMES
  const needsTimeZone = definition !== null && columnsNeedTimeZone(definition.detailColumns)
  const time = useTablesTimeZone(needsTimeZone)
  const [nowText] = useState(() => now().toISOString())

  // 作業ロールの読み込みが済んだときの ID を覚え、変わったら一覧へ移る（D2: A）。
  if (settled && startRoleId === undefined) {
    setStartRoleId(roleId)
  }
  const workRoleChanged = settled && startRoleId !== undefined && startRoleId !== roleId
  const missing = mode === 'update' && detail.status === 'missing'
  useEffect(() => {
    if (workRoleChanged || missing) {
      void navigate(listPath, { replace: true })
    }
  }, [workRoleChanged, missing, listPath, navigate])

  // 入力の起点を作る（定義と、更新では今の値を読んだ後）。定義が変わったら、今も入力できるカラムの入力だけを残す（F6）。
  // 時点を表す型があるフォームは、表示のタイムゾーンが ready になってから開き、そのタイムゾーンを固定する（D12・Q1: A）。
  const timeZoneReady = !needsTimeZone || time.timeZone !== null
  const ready = definition !== null && (mode === 'create' || row !== null) && timeZoneReady
  if (ready && definition !== null) {
    const next = reconcileForm(form, {
      definition,
      mode,
      rowValues: row?.values ?? {},
      truncated,
      timeZone: needsTimeZone ? time.timeZone : null,
    })
    if (next.kind === 'open') {
      setForm(next.form)
    } else if (next.kind === 'rebase') {
      setForm(next.form)
      setNotice(next.notice)
    }
  }

  const columns = definition?.detailColumns ?? NO_COLUMNS
  // フォームの日時の受け渡し（開いたときに固定した表示のタイムゾーンと2択の選択。D12・D21）
  const fixedTimeZone = form?.timeZone ?? null
  const overlapChoices = form?.overlapChoices
  const formTime = useMemo<FormTime>(
    () => ({ timeZone: fixedTimeZone, overlapChoices: overlapChoices ?? {} }),
    [fixedTimeZone, overlapChoices],
  )
  // 書式と日時の欄に渡す表示のタイムゾーン（固定した値。時点の型が無いフォームは今の値）
  const cellTimeZone = useMemo<CellTimeZone>(
    () => (fixedTimeZone === null ? time.cell : { status: 'ready', timeZone: fixedTimeZone }),
    [fixedTimeZone, time.cell],
  )
  const fieldTimeZone = useMemo<FieldTimeZone>(
    () => (fixedTimeZone === null ? time.field : { status: 'ready', timeZone: fixedTimeZone }),
    [fixedTimeZone, time.field],
  )
  // 入力不可の参照の項目（送る本文・変更の有無・画面の検証から外す。D15）
  const locked = useMemo(
    () => lockedReferenceColumns(columns, mode, truncated),
    [columns, mode, truncated],
  )
  const dirty =
    form !== null &&
    !forbidden &&
    hasFormChanges(columns, mode, form.initial, form.current, truncated, locked)

  // 更新の画面の LOOKUP の保存済みの値のラベル（D18）。定義の読み直しで世代を進める。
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
  const referenceLabels = useReferenceLabels(labelItems, labelKey)
  const discard = useCallback(() => {
    setForm((previous) =>
      previous === null
        ? previous
        : { ...previous, current: previous.initial, overlapChoices: {}, checks: {} },
    )
  }, [])
  const guard = useUnsavedGuard(dirty, discard, { version: form?.version ?? 0 })
  const { markClean } = guard

  // 変更のある間だけ、作業ロールの切り替えの前の確かめを登録する（D25a）。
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

  // 開いたら見出しへ、誤りのまとめを出したらまとめへフォーカスを移す（D22）。
  const formReady = form !== null
  useEffect(() => {
    if (formReady) {
      headingRef.current?.focus()
    }
  }, [formReady])
  useEffect(() => {
    if (summaryFocus > 0) {
      summaryRef.current?.focus()
    }
  }, [summaryFocus])

  const setInput = useCallback((column: string, value: string) => {
    // 文字を書き換えたら、その欄の2択の選択と確かめの結果を解く（D21）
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
  }, [])

  /** 夏時間の2択を選ぶ（その欄を選んだ側で確かめ直し、誤りを消す。D21） */
  const chooseOverlap = useCallback((column: ColumnDefinition, choice: OverlapChoice) => {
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
  }, [])

  /** 入力から離れたときに、そのカラムだけを確かめる（D21） */
  const validateOnBlur = useCallback(
    (column: ColumnDefinition) => {
      if (form === null) {
        return
      }
      const text = Object.hasOwn(form.current, column.column) ? form.current[column.column] : ''
      const unchanged =
        mode === 'update' &&
        Object.hasOwn(form.initial, column.column) &&
        form.initial[column.column] === text
      if (dateTimeInputKind(column) !== null && text !== '' && !unchanged) {
        // 日時の欄は、この欄だけを1回変換して確かめる（D18〜D21。更新で変えていない欄は確かめない。D22）
        const check = resolveFormDateTime(column, text, formTime)
        if (check !== null) {
          setForm((previous) =>
            previous === null
              ? previous
              : { ...previous, checks: { ...previous.checks, [column.column]: check } },
          )
          const reason =
            check.kind === 'ok'
              ? validateValue(column, check.wire)
              : check.kind === 'overlap-pending'
                ? undefined
                : dateTimeErrorReason(check)
          setFieldErrors((previous) =>
            reason === undefined
              ? withoutKey(previous, column.column)
              : { ...previous, [column.column]: { field: column.column, reason } },
          )
          return
        }
      }
      // 離れた欄だけを写す（ほかの日時の欄を変換しない。保存の押下で離れたときも変換を増やさない。NFR2.1.4）
      const values = diffForm([column], mode, form.initial, form.current, truncated, locked)
      let reason: string | undefined
      if (Object.hasOwn(values, column.column)) {
        reason = validateValue(column, values[column.column])
      } else if (mode === 'create' && isRequiredInput(column)) {
        // 参照の項目は isRequiredColumn で見る（validateForm と同じ条件。直しの Bolt B7、U3 R-01）
        reason = 'REQUIRED'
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
    [form, mode, truncated, locked, formTime],
  )

  // 保存の流れ（送る本文・検証・送信・結果の扱い。D20〜D25・D3・D4・F6・R-01）
  const { unknown, maybeOpen, save, sendAgain, setMaybeOpen } = useFormSubmit({
    form,
    setForm,
    definition,
    ref,
    mode,
    row,
    truncated,
    columns,
    locked,
    formTime,
    token,
    roleId,
    listPath,
    detailPath,
    write,
    markClean,
    unregisterSwitchRef,
    followUp,
    onDefinitionStale,
    beginPresence,
    setFieldErrors,
    setNotice,
    setSummaryFocus,
    setForbidden,
    navigate,
    toast,
    t,
  })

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
      // 入力を捨てて切り替える。切り替えの後は一覧へ移る（D2）。
      markClean()
      unregisterSwitchRef.current()
      switchPrompt(true)
      setSwitchPrompt(null)
    }
  }, [guard, switchPrompt, markClean])

  const errorText = useCallback(
    (error: BusinessFieldError, column?: ColumnDefinition): string => {
      const key =
        column === undefined
          ? fieldErrorMessageKey(error.reason)
          : referenceErrorKey(column, error.reason, mode, truncated)
      return error.reason === 'PATTERN_MISMATCH' && error.message !== undefined
        ? localizedName(error.message, language, t(key))
        : t(key, { zone: fixedTimeZone ?? '' })
    },
    [language, t, mode, truncated, fixedTimeZone],
  )

  let body: React.JSX.Element
  if (forbidden) {
    body = (
      <BusinessDataProblemView
        kind="forbidden"
        messageKey="tables.problem.writeForbidden"
        listPath={listPath}
      />
    )
  } else if (definitionState.status === 'problem' && definitionState.failure !== null) {
    body = (
      <BusinessDataProblemView
        kind={definitionState.failure.kind}
        onRetry={definitionState.retry}
        listPath={listPath}
      />
    )
  } else if (detail.status === 'problem' && detail.failure !== null) {
    body = (
      <BusinessDataProblemView
        kind={detail.failure.kind}
        onRetry={detail.retry}
        listPath={listPath}
      />
    )
  } else if (
    definition !== null &&
    !definition.operations.includes(mode === 'create' ? 'CREATE' : 'UPDATE')
  ) {
    body = (
      <div className="tables-problem" data-testid="tables-problem">
        <h1 className="tables-heading" data-testid="tables-heading">
          {t('tables.form.notAllowed')}
        </h1>
        <div className="tables-actions">
          <Link className="tables-link" to={listPath}>
            {t('tables.backToList')}
          </Link>
        </div>
      </div>
    )
  } else if (form === null && needsTimeZone && time.state.status === 'error') {
    // 表示のタイムゾーンを読み込めない間は、時点の欄を持つフォームを開かない（Q1: A。再読み込みが成功したら開く）
    body = <DisplayTimeZoneErrorBar />
  } else if (definition === null || form === null) {
    body = (
      <h1 className="tables-heading" data-testid="tables-heading">
        {t('tables.loading')}
      </h1>
    )
  } else {
    const tableName = localizedName(definition.displayName, language, definition.table)
    const label =
      row === null
        ? ''
        : rowLabelText(rowLabelParts(definition, row.values, texts, cellTimeZone), texts)
    const changed = hasFormChanges(columns, mode, form.initial, form.current, truncated, locked)
    const errorEntries = Object.entries(fieldErrors)
    body = (
      <>
        <Link
          className="tables-link"
          to={mode === 'create' ? listPath : detailPath}
          state={mode === 'create' ? undefined : { rowToken: token }}
          data-testid="tables-form-back"
        >
          {mode === 'create' ? t('tables.backToList') : t('tables.form.backToDetail')}
        </Link>
        <h1
          ref={headingRef}
          className="tables-heading"
          data-testid="tables-form-heading"
          tabIndex={-1}
        >
          {mode === 'create'
            ? t('tables.form.createTitle', { table: tableName })
            : t('tables.form.updateTitle', { table: tableName, label })}
        </h1>
        {errorEntries.length > 0 && (
          <div
            ref={summaryRef}
            className="tables-form-summary"
            role="alert"
            tabIndex={-1}
            data-testid="tables-form-summary"
          >
            <p className="tables-form-summary-title">
              {t('tables.form.errorSummary', { count: errorEntries.length })}
            </p>
            <ul className="tables-form-summary-list">
              {errorEntries.map(([column, error]) => {
                const index = columns.findIndex((item) => item.column === column)
                const target = columns[index]
                const name =
                  target === undefined ? '' : localizedName(target.displayName, language, column)
                // 2択が未選択の誤りは、2択の最初の選択肢へ移す（NFR 設計の Q2 の 1）
                const selector =
                  error.reason === 'DATE_TIME_OVERLAP'
                    ? `[data-testid="tables-form-datetime-c${index}-overlap"] input`
                    : `[data-testid="tables-form-field-c${index}"] input, [data-testid="tables-form-field-c${index}"] textarea, [data-testid="tables-form-field-c${index}"] select`
                return (
                  <li key={column}>
                    <button
                      type="button"
                      className="tables-text-button"
                      onClick={() =>
                        fieldsRef.current?.querySelector<HTMLElement>(selector)?.focus()
                      }
                    >
                      {`${name}: ${errorText(error, target)}`}
                    </button>
                  </li>
                )
              })}
            </ul>
          </div>
        )}
        {notice !== null && (
          <div data-testid="tables-form-notice">
            <Alert variant="danger">{notice.keys.map((key) => t(key)).join(' ')}</Alert>
            {notice.backToList && (
              <Link className="tables-link" to={listPath}>
                {t('tables.backToList')}
              </Link>
            )}
          </div>
        )}
        {unknown && (
          <div data-testid="tables-form-unknown">
            <Alert variant="warning">{t('tables.write.unknown')}</Alert>
            {mode === 'create' ? (
              <Link className="tables-link" to={listPath}>
                {t('tables.write.checkList')}
              </Link>
            ) : (
              <Link className="tables-link" to={detailPath} state={{ rowToken: token }}>
                {t('tables.write.reopen')}
              </Link>
            )}
          </div>
        )}
        <div ref={fieldsRef} className="tables-form-fields" data-testid="tables-form-fields">
          {columns.map((column, index) => {
            const name = localizedName(column.displayName, language, column.column)
            const renderLocked = () => {
              const value: CellValue | undefined =
                row !== null && Object.hasOwn(row.values, column.column)
                  ? row.values[column.column]
                  : undefined
              const formatted = formatCell(column, value, texts, cellTimeZone)
              return (
                <div
                  key={column.column}
                  className="tables-form-readonly"
                  data-testid={`tables-form-field-c${index}`}
                >
                  <span className="tables-form-readonly-name">{name}</span>
                  <span className="tables-form-readonly-value">
                    {formatted.kind === 'null' ? (
                      <NullValue text={texts.null} spokenText={t('tables.value.nullSpoken')} />
                    ) : (
                      formatted.text
                    )}
                    <span className="tables-form-readonly-mark">{t('tables.form.readOnly')}</span>
                  </span>
                </div>
              )
            }
            const error = Object.hasOwn(fieldErrors, column.column)
              ? fieldErrors[column.column]
              : undefined
            const errorMessage = error === undefined ? undefined : errorText(error, column)
            const value = Object.hasOwn(form.current, column.column)
              ? form.current[column.column]
              : ''
            const pickedLabel = Object.hasOwn(picked, column.column)
            return (
              <ReferenceColumnField
                key={column.column}
                column={column}
                index={index}
                name={name}
                mode={mode}
                truncated={truncated}
                table={ref ?? { schemaName: '', tableName: '' }}
                value={value}
                initialValue={
                  Object.hasOwn(form.initial, column.column) ? form.initial[column.column] : ''
                }
                error={errorMessage}
                disabled={write.saving}
                lookupLabel={
                  pickedLabel
                    ? picked[column.column]
                    : (referenceLabels.labels[column.column] ?? null)
                }
                lookupLabelLoading={!pickedLabel && referenceLabels.loading.has(column.column)}
                onChange={(next, label) => {
                  setInput(column.column, next)
                  if (label !== undefined) {
                    setPicked((previous) => ({ ...previous, [column.column]: label }))
                  }
                }}
                onBlur={() => validateOnBlur(column)}
                renderLocked={renderLocked}
                timeZone={cellTimeZone}
                now={nowText}
                renderPlain={() => {
                  const dateTime = dateTimeInputKind(column)
                  if (dateTime === null) {
                    return (
                      <FieldInput
                        column={column}
                        index={index}
                        name={name}
                        mode={mode}
                        value={value}
                        error={errorMessage}
                        disabled={write.saving}
                        onChange={(next) => setInput(column.column, next)}
                        onBlur={() => validateOnBlur(column)}
                      />
                    )
                  }
                  const required = column.required === true
                  const overlapPending = error?.reason === 'DATE_TIME_OVERLAP'
                  const check = Object.hasOwn(form.checks, column.column)
                    ? form.checks[column.column]
                    : undefined
                  const choice = Object.hasOwn(form.overlapChoices, column.column)
                    ? form.overlapChoices[column.column]
                    : null
                  return (
                    <DateTimeField
                      kind={dateTime}
                      purpose="form"
                      label={required ? `${name} ${t('tables.form.required')}` : name}
                      name={`tables-form-c${index}`}
                      value={value}
                      onChange={(next) => setInput(column.column, next)}
                      onBlur={() => validateOnBlur(column)}
                      timeZone={fieldTimeZone}
                      now={nowText}
                      error={overlapPending ? undefined : errorMessage}
                      overlap={overlapOf(check)}
                      overlapChoice={choice}
                      onOverlapChoice={(next) => chooseOverlap(column, next)}
                      overlapError={overlapPending ? errorMessage : undefined}
                      required={required}
                      disabled={write.saving}
                      testId={`tables-form-datetime-c${index}`}
                    />
                  )
                }}
              />
            )
          })}
        </div>
        <div className="tables-form-actions">
          {write.saving && (
            <p role="status" className="tables-text" data-testid="tables-form-status">
              {write.slow ? t('tables.form.slow') : t('tables.form.saving')}
            </p>
          )}
          {!changed && (
            <p
              className="tables-text"
              id="tables-form-no-change"
              data-testid="tables-form-no-change"
            >
              {t('tables.form.noChange')}
            </p>
          )}
          <Button
            variant="secondary"
            disabled={write.saving}
            onClick={() =>
              void navigate(mode === 'create' ? listPath : detailPath, {
                state: mode === 'create' ? undefined : { rowToken: token },
              })
            }
            data-testid="tables-form-cancel"
          >
            {t('tables.form.cancel')}
          </Button>
          <Button
            variant="primary"
            disabled={!changed}
            loading={write.saving}
            aria-describedby={changed ? undefined : 'tables-form-no-change'}
            onClick={() => {
              if (!write.saving) {
                save()
              }
            }}
            data-testid="tables-form-save"
          >
            {t('tables.form.save')}
          </Button>
        </div>
      </>
    )
  }

  return (
    <section
      className="tables-page"
      data-testid="tables-page"
      aria-busy={definition === null || form === null}
    >
      {body}
      <p className="tables-visually-hidden" aria-live="polite" data-testid="tables-live">
        {definitionChanged ? t('tables.definitionChanged') : ''}
        {definitionState.status === 'problem' && definitionState.failure !== null
          ? t(readProblemMessageKey(definitionState.failure.kind))
          : ''}
      </p>
      {(guard.blocked || switchPrompt !== null) && (
        <LeaveConfirmDialog
          onStay={stay}
          onLeave={leave}
          labels={{
            title: t('tables.leave.title'),
            body: t('tables.leave.body'),
            stay: t('tables.leave.stay'),
            leave: t('tables.leave.leave'),
            close: t('tables.leave.stay'),
          }}
          testIdPrefix="tables-leave"
        />
      )}
      {maybeOpen && (
        <MaybeSavedModal
          create={mode === 'create'}
          onCancel={() => setMaybeOpen(false)}
          onConfirm={sendAgain}
        />
      )}
    </section>
  )
}
