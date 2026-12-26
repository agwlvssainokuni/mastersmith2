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
// 作成・更新の画面（BusinessDataFormPage）の保存の流れ（D20〜D25・D3・D4・F6・R-01）。
// - save: 日時の欄を確かめ、送る本文を作り、画面の検証の誤りがあれば誤りのまとめへ移す。結果が分からなかった後は
//   「保存済みかもしれません」の確かめを開く。
// - send: 作成・更新を送り、結果で移動・Toast・知らせを出す。送った後に画面を離れていたら何もしない（R-01）。
// - sendAgain: 確かめで「もう一度送る」を選んだとき。
// - 保存されていない結果（showNotSaved）は、403 を S6 の表示に替え、項目の誤りと上の知らせに分ける。
import type { useToast } from 'make-you-chic-ui'
import { useCallback, useState, type Dispatch, type RefObject, type SetStateAction } from 'react'
import type { useTranslation } from 'react-i18next'
import type { NavigateFunction } from 'react-router'
import type { TableRef } from '../../app/navigation/tablePlaceholderPath'
import { putRowKey } from './businessDataStore'
import type {
  BusinessFieldError,
  BusinessProblem,
  ColumnDefinition,
  RowDetail,
  RowValues,
  TableDefinition,
} from './businessDataTypes'
import {
  diffForm,
  isEditable,
  resolveFormDateTimes,
  type FormMode,
  type FormTime,
} from './formDiff'
import { validateForm } from './formValidation'
import {
  fieldErrorMessageKey,
  needsDefinitionReload,
  writeProblemKind,
  writeProblemMessageKey,
} from './problemMessage'
import type { FormState, TopNotice } from './reconcileForm'
import { isBlockedRequired } from './references/referenceField'
import type { RowWriteState } from './useRowWrite'

/** カラムごとの誤り（サーバーの誤りは DSL の文を持つことがある） */
export type FieldErrors = Readonly<Record<string, BusinessFieldError>>

/** そのフォームで入力にするカラムか（作成・更新の可否と、更新では省略した値でないこと） */
function editableColumns(
  definition: TableDefinition,
  mode: FormMode,
  truncated: readonly string[],
): ColumnDefinition[] {
  return definition.detailColumns.filter((column) => isEditable(column, mode, truncated))
}

/** 保存の流れが読む画面の状態と、その書き換え */
export interface FormSubmitStateInput {
  form: FormState | null
  setForm: Dispatch<SetStateAction<FormState | null>>
  definition: TableDefinition | null
  /** 更新の今の行（作成・読み込み前は null） */
  row: RowDetail | null
  truncated: readonly string[]
  columns: readonly ColumnDefinition[]
  locked: ReadonlySet<string>
  formTime: FormTime
  setFieldErrors: Dispatch<SetStateAction<FieldErrors>>
  setNotice: Dispatch<SetStateAction<TopNotice | null>>
  setForbidden: Dispatch<SetStateAction<boolean>>
  onDefinitionStale: () => void
}

/** 保存の流れが使う道（送り先と移る先） */
export interface FormSubmitRoute {
  ref: TableRef | null
  mode: FormMode
  /** 履歴の状態の印（更新で詳細へ戻すときに渡す） */
  token: unknown
  roleId: number | null
  listPath: string
  detailPath: string
}

/** 保存の流れが起こす振る舞い（送信・確かめの解除・移動・知らせ） */
export interface FormSubmitEffects {
  write: RowWriteState
  markClean: () => void
  unregisterSwitchRef: RefObject<() => void>
  followUp: () => void
  beginPresence: () => () => boolean
  setSummaryFocus: Dispatch<SetStateAction<number>>
  navigate: NavigateFunction
  toast: ReturnType<typeof useToast>
  t: ReturnType<typeof useTranslation>['t']
}

/** useFormSubmit に渡す値 */
export interface UseFormSubmitOptions {
  state: FormSubmitStateInput
  route: FormSubmitRoute
  effects: FormSubmitEffects
}

/** useFormSubmit が返す値 */
export interface FormSubmitState {
  /** 保存の結果が分からなかったか（D4: A） */
  unknown: boolean
  /** 「保存済みかもしれません」の確かめを開いているか */
  maybeOpen: boolean
  /** 保存を押したとき */
  save: () => void
  /** 確かめで「もう一度送る」を選んだとき */
  sendAgain: () => void
  /** 確かめを閉じる（やめる） */
  setMaybeOpen: Dispatch<SetStateAction<boolean>>
}

/** 作成・更新のフォームの保存の流れを返す */
export function useFormSubmit({ state, route, effects }: UseFormSubmitOptions): FormSubmitState {
  const {
    form,
    setForm,
    definition,
    row,
    truncated,
    columns,
    locked,
    formTime,
    setFieldErrors,
    setNotice,
    setForbidden,
    onDefinitionStale,
  } = state
  const { ref, mode, token, roleId, listPath, detailPath } = route
  const {
    write,
    markClean,
    unregisterSwitchRef,
    followUp,
    beginPresence,
    setSummaryFocus,
    navigate,
    toast,
    t,
  } = effects
  const [unknown, setUnknown] = useState(false)
  const [maybeOpen, setMaybeOpen] = useState(false)

  /** 保存されていない結果を画面に出す */
  const showNotSaved = useCallback(
    (problem: BusinessProblem) => {
      if (definition === null) {
        return
      }
      const kind = writeProblemKind(problem)
      if (kind === 'forbidden') {
        markClean()
        unregisterSwitchRef.current()
        setForbidden(true)
        followUp()
        return
      }
      if (kind === 'definition-changed' || needsDefinitionReload(problem, definition)) {
        onDefinitionStale()
      }
      const editable = new Set(editableColumns(definition, mode, truncated).map((c) => c.column))
      const nextErrors: Record<string, BusinessFieldError> = {}
      const topKeys: string[] = []
      for (const error of problem.fieldErrors) {
        if (error.field !== '' && editable.has(error.field)) {
          nextErrors[error.field] = error
        } else {
          topKeys.push(fieldErrorMessageKey(error.reason))
        }
      }
      const hasFieldErrors = Object.keys(nextErrors).length > 0
      if (topKeys.length === 0 && !hasFieldErrors) {
        topKeys.push(writeProblemMessageKey(kind, 'save'))
      } else if (kind === 'unavailable' || kind === 'payload-too-large') {
        topKeys.unshift(writeProblemMessageKey(kind, 'save'))
      }
      setFieldErrors(nextErrors)
      setNotice({
        keys: topKeys,
        backToList:
          kind === 'row-not-found' ||
          kind === 'table-not-found' ||
          kind === 'dsl-not-applied' ||
          kind === 'mismatch' ||
          kind === 'not-unique' ||
          kind === 'write-not-configured',
      })
      if (hasFieldErrors) {
        setSummaryFocus((value) => value + 1)
      }
    },
    [
      definition,
      mode,
      truncated,
      markClean,
      followUp,
      onDefinitionStale,
      unregisterSwitchRef,
      setForbidden,
      setFieldErrors,
      setNotice,
      setSummaryFocus,
    ],
  )

  const send = useCallback(
    (values: RowValues) => {
      if (definition === null || ref === null) {
        return
      }
      const pending =
        mode === 'create'
          ? write.create(definition.definitionId, values)
          : row === null
            ? undefined
            : write.update(definition.definitionId, row.key, values)
      if (pending === undefined) {
        return
      }
      const stillHere = beginPresence()
      void pending.then((outcome) => {
        // 送った後に画面を離れていたら（サイドバー・戻る・作業ロールの切り替え）、移動・履歴の書き換え・Toast を行わない
        // （コードのレビューの R-01）。サーバーでは保存は済んでいるかもしれないが、利用者を引き戻さない。
        if (!stillHere()) {
          return
        }
        if (outcome.kind === 'saved') {
          // 自分の保存の成功の移動を未保存の確かめが止めないよう、移る前に「変更なし」にする（D24・D25）。
          markClean()
          unregisterSwitchRef.current()
          if (mode === 'create') {
            if (outcome.key !== null) {
              const rowToken = putRowKey(outcome.key, roleId)
              void navigate(detailPath, { replace: true, state: { rowToken } })
            } else {
              void navigate(listPath, { replace: true })
            }
            toast.show({ message: t('tables.toast.created'), variant: 'success' })
          } else {
            void navigate(detailPath, { replace: true, state: { rowToken: token } })
            toast.show({ message: t('tables.toast.updated'), variant: 'success' })
          }
          return
        }
        if (outcome.kind === 'unknown') {
          setUnknown(true)
          setFieldErrors({})
          setNotice(null)
          return
        }
        setUnknown(false)
        showNotSaved(outcome.problem)
      })
    },
    [
      definition,
      ref,
      mode,
      write,
      row,
      markClean,
      roleId,
      navigate,
      detailPath,
      listPath,
      toast,
      t,
      token,
      showNotSaved,
      beginPresence,
      unregisterSwitchRef,
      setFieldErrors,
      setNotice,
    ],
  )

  const save = useCallback(() => {
    if (form === null || definition === null) {
      return
    }
    // 日時の欄は送る対象（作成は空でない欄、更新は変えた欄）だけを確かめ、2択の出し入れにも使う（D18〜D22）
    const dateTimes = resolveFormDateTimes(
      columns,
      mode,
      form.initial,
      form.current,
      truncated,
      locked,
      formTime,
    )
    if (Object.keys(dateTimes).length > 0) {
      setForm((previous) =>
        previous === null
          ? previous
          : { ...previous, checks: { ...previous.checks, ...dateTimes } },
      )
    }
    // 確かめた欄の結果を使い回し、保存の押下での変換を欄ごとに1回にする
    const values = diffForm(
      columns,
      mode,
      form.initial,
      form.current,
      truncated,
      locked,
      formTime,
      dateTimes,
    )
    if (Object.keys(values).length === 0 && Object.keys(dateTimes).length === 0) {
      return
    }
    const errors: Record<string, string> = {
      ...validateForm(columns, mode, values, truncated, locked, dateTimes),
    }
    // 作成の必須の入力不可の参照の項目は、送らずに D13 の文の誤りにする（送信の前に示す）
    for (const column of columns) {
      if (isBlockedRequired(column, mode, truncated)) {
        errors[column.column] = 'REQUIRED'
      }
    }
    const entries = Object.entries(errors)
    if (entries.length > 0) {
      setFieldErrors(
        Object.fromEntries(entries.map(([column, reason]) => [column, { field: column, reason }])),
      )
      setNotice(null)
      setSummaryFocus((value) => value + 1)
      return
    }
    setFieldErrors({})
    if (unknown) {
      setMaybeOpen(true)
      return
    }
    setNotice(null)
    send(values)
  }, [
    form,
    definition,
    columns,
    mode,
    truncated,
    locked,
    unknown,
    send,
    formTime,
    setForm,
    setFieldErrors,
    setNotice,
    setSummaryFocus,
  ])

  const sendAgain = useCallback(() => {
    setMaybeOpen(false)
    if (form === null) {
      return
    }
    setNotice(null)
    send(diffForm(columns, mode, form.initial, form.current, truncated, locked, formTime))
  }, [form, columns, mode, truncated, locked, send, formTime, setNotice])

  return { unknown, maybeOpen, save, sendAgain, setMaybeOpen }
}
