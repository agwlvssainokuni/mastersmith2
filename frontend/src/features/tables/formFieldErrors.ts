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
// 作成・更新の画面（BusinessDataFormPage）の項目の確かめと誤りの文。
// - validateFieldOnBlur: 入力から離れた欄だけを確かめる。日時の欄は、その欄だけを1回変換して確かめる（更新で変えていない
//   欄・空の欄は日時として確かめない）。ほかの欄は、離れた欄だけを送る本文に写して確かめる（ほかの日時の欄を変換しない。
//   保存の押下で離れたときも変換を増やさない）。
// - useFormErrorText: 項目に結んだ誤りは referenceErrorKey で文を選ぶ（参照の項目は参照の文になる）。DSL の文を持つ
//   PATTERN_MISMATCH は、その文を表示の言語で出す。日時の誤りの文には、フォームに固定した表示のタイムゾーンを差し込む。
import { useCallback } from 'react'
import { useTranslation } from 'react-i18next'
import { useDisplayLanguage } from '../../app/i18n/I18nProvider'
import type { BusinessFieldError, ColumnDefinition } from './businessDataTypes'
import {
  dateTimeInputKind,
  diffForm,
  resolveFormDateTime,
  type FormInputs,
  type FormMode,
  type FormTime,
} from './formDiff'
import { isRequiredInput, validateValue } from './formValidation'
import { fieldErrorMessageKey, referenceErrorKey } from './problemMessage'
import { dateTimeErrorReason, type DateTimeResolution } from './resolveDateTimeInput'
import { localizedName } from './tablesText'

/** 欄を離れたときの確かめの結果（reason が undefined なら誤りなし） */
type FieldBlurResult =
  | {
      /** 日時の欄を変換して確かめた（check をフォームの確かめの結果に残す） */
      kind: 'date-time'
      check: DateTimeResolution
      reason: string | undefined
    }
  | { kind: 'value'; reason: string | undefined }

/** 確かめに使うフォームの値と条件 */
interface FieldBlurInput {
  mode: FormMode
  initial: FormInputs
  current: FormInputs
  truncated: readonly string[]
  /** 入力不可の参照の項目（送る本文から外す） */
  locked: ReadonlySet<string>
  formTime: FormTime
}

/** 日時の欄を変換した確かめの結果を誤りの理由にする（2択が未選択の間は誤りにしない） */
function dateTimeReason(column: ColumnDefinition, check: DateTimeResolution): string | undefined {
  if (check.kind === 'ok') {
    return validateValue(column, check.wire)
  }
  return check.kind === 'overlap-pending' ? undefined : dateTimeErrorReason(check)
}

/** 入力から離れたカラムだけを確かめる */
export function validateFieldOnBlur(
  column: ColumnDefinition,
  { mode, initial, current, truncated, locked, formTime }: FieldBlurInput,
): FieldBlurResult {
  const text = Object.hasOwn(current, column.column) ? current[column.column] : ''
  const unchanged =
    mode === 'update' && Object.hasOwn(initial, column.column) && initial[column.column] === text
  if (dateTimeInputKind(column) !== null && text !== '' && !unchanged) {
    const check = resolveFormDateTime(column, text, formTime)
    if (check !== null) {
      return { kind: 'date-time', check, reason: dateTimeReason(column, check) }
    }
  }
  const values = diffForm([column], mode, initial, current, truncated, locked)
  if (Object.hasOwn(values, column.column)) {
    return { kind: 'value', reason: validateValue(column, values[column.column]) }
  }
  // 必須の判定は、参照の項目を含めて保存の押下の validateForm と同じ条件で見る
  return {
    kind: 'value',
    reason: mode === 'create' && isRequiredInput(column) ? 'REQUIRED' : undefined,
  }
}

/** 誤りの文を返す関数（column を渡さなければ項目に結ばない誤り） */
export type FormErrorText = (error: BusinessFieldError, column?: ColumnDefinition) => string

/** 項目の誤りの文を返す関数を返す */
export function useFormErrorText(
  mode: FormMode,
  truncated: readonly string[],
  fixedTimeZone: string | null,
): FormErrorText {
  const { t } = useTranslation()
  const language = useDisplayLanguage()
  return useCallback(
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
}
