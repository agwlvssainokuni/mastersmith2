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
// 作成・更新のフォームの画面の検証（Intent 261016-business-data-views の U3 の L5、D21、FR10.1・SM4、AC2.4.1・AC2.4.2）。
// - 定義の検証の材料（required・nullable・minLength・maxLength・precision・scale・min・max・choices・formPart）で、
//   U2 の WriteRequestValidator と同じ順に当て、最初に当たった誤りだけを返す（reason はサーバーと同じ名前）。
// - 長さはコードポイントで数える（countCodePoints。Java の String.codePointCount と同じ）。文字の上限は DSL の maxLength と
//   10,000（MAX_WRITE_VALUE_LENGTH）の短い方。
// - pattern は画面で当てない（保存のときのサーバーの誤りを入力に出す）。判定はサーバーを正とする。
// - 数・範囲は文字のまま比べ、数に直さない（桁を失わない）。min・max の形が読めなければ範囲は当てない（サーバーに任せる）。
// - 入力不可の参照の項目（Intent 261029-reference-lookup-cleanup の U3、D15・X-5）は任意の最後の引数で渡し、検証の対象にしない
//   （作成の必須の入力不可の項目の誤り D13 は画面が別に足す）。渡さなければ今と同じ結果。
// - 必須の判定（isRequiredInput）は、参照の項目（reference がある項目）に限り isRequiredColumn（NULL を許さないか required が真）
//   で見る。参照でない項目は今どおり required だけを見る（Intent 261029-reference-lookup-cleanup の直しの Bolt B7、U3 R-01）。
// - 日時の欄（Intent 261102-timezone-ui-polish の U4、計画 Step 9、D18〜D22）は、resolveFormDateTimes の判定の結果を任意の
//   最後の引数 dateTimes で受け、ok でない欄を画面だけの理由（DATE_TIME_FORMAT・DATE_TIME_GAP・DATE_TIME_OVERLAP・
//   TIME_ZONE_UNAVAILABLE）の誤りにする。書式・範囲・夏時間の判定は resolveDateTimeInput（U1 の parseLocalDateTime）だけで行い、
//   ここで別の規則を作らない。ok の欄は送る値（時点）を今の決まりで確かめる。
import { countCodePoints } from '../../shared/validation/codePoints'
import { MAX_WRITE_VALUE_LENGTH } from './businessDataLimits'
import type { CellValue, ColumnDefinition, RowValues } from './businessDataTypes'
import { NO_LOCKED, isBooleanInput, isEditable, type FormMode } from './formDiff'
import { isRequiredColumn } from './references/referenceField'
import {
  dateTimeErrorReason,
  type DateTimeErrorReason,
  type DateTimeResolution,
} from './resolveDateTimeInput'
import { traitsOf, VALUE_TYPE_TRAITS } from './valueTypeTraits'

export type { DateTimeErrorReason }

/** 画面の検証の誤りの理由（サーバーの BusinessDataFieldErrorReason の一部と、日時の欄の画面だけの理由） */
export type FormErrorReason =
  | 'REQUIRED'
  | 'NOT_NULL'
  | 'INVALID_VALUE'
  | 'TOO_LONG'
  | 'TOO_SHORT'
  | 'NOT_A_CHOICE'
  | 'TOO_MANY_DIGITS'
  | 'OUT_OF_RANGE'
  | DateTimeErrorReason

/** カラムごとの誤り（カラムの名前と理由） */
export type FormErrors = Readonly<Record<string, FormErrorReason>>

/** 小数として読める形（範囲の比べに使う。フォームの DECIMAL の読める形と同じ） */
const DECIMAL_TEXT = VALUE_TYPE_TRAITS.DECIMAL.formPattern

/** 文字の上限（DSL の maxLength と 10,000 の短い方） */
export function effectiveMaxLength(column: ColumnDefinition): number {
  const dsl = column.maxLength ?? null
  return dsl === null ? MAX_WRITE_VALUE_LENGTH : Math.min(dsl, MAX_WRITE_VALUE_LENGTH)
}

/** 小数の文字を、符号・整数部（先頭の 0 を除く）・小数部（末尾の 0 を除く）に分ける */
function splitDecimal(text: string): { negative: boolean; integer: string; fraction: string } {
  const negative = text.startsWith('-')
  const unsigned = text.replace(/^[+-]/, '')
  const [integerPart, fractionPart = ''] = unsigned.split('.')
  return {
    negative,
    integer: integerPart.replace(/^0+/, ''),
    fraction: fractionPart.replace(/0+$/, ''),
  }
}

/** 0 以上の2つの小数を比べる（整数部と小数部の文字で） */
function compareMagnitude(
  a: { integer: string; fraction: string },
  b: { integer: string; fraction: string },
): number {
  if (a.integer.length !== b.integer.length) {
    return a.integer.length < b.integer.length ? -1 : 1
  }
  if (a.integer !== b.integer) {
    return a.integer < b.integer ? -1 : 1
  }
  const width = Math.max(a.fraction.length, b.fraction.length)
  const fa = a.fraction.padEnd(width, '0')
  const fb = b.fraction.padEnd(width, '0')
  return fa === fb ? 0 : fa < fb ? -1 : 1
}

/** 2つの小数の文字を比べる（数に直さない）。どちらかが小数の形でなければ undefined。 */
export function compareDecimalText(a: string, b: string): number | undefined {
  if (!DECIMAL_TEXT.test(a) || !DECIMAL_TEXT.test(b)) {
    return undefined
  }
  const x = splitDecimal(a)
  const y = splitDecimal(b)
  const xZero = x.integer === '' && x.fraction === ''
  const yZero = y.integer === '' && y.fraction === ''
  const xNegative = x.negative && !xZero
  const yNegative = y.negative && !yZero
  if (xNegative !== yNegative) {
    return xNegative ? -1 : 1
  }
  const magnitude = compareMagnitude(x, y)
  // 等しいときは +0 を返す（負の数どうしで -magnitude にすると -0 になるため。性質のテストの seed 1380462492 で見つかった）
  if (magnitude === 0) {
    return 0
  }
  return xNegative ? -magnitude : magnitude
}

/** DECIMAL(p,s) の桁を超えるか（小数の桁が s を超える・整数部が p−s を超える。丸めない） */
function tooManyDigits(column: ColumnDefinition, text: string): boolean {
  const precision = column.precision ?? null
  if (precision === null) {
    return false
  }
  const scale = column.scale ?? 0
  const { integer, fraction } = splitDecimal(text)
  return fraction.length > scale || integer.length > precision - scale
}

/**
 * 値を入れなければならない項目か（空の値・作成で値が無いときに REQUIRED にする条件）。参照の項目は isRequiredColumn
 * （NULL を許さないか required が真）、参照でない項目は required だけで見る（直しの Bolt B7、U3 R-01）。
 */
export function isRequiredInput(column: ColumnDefinition): boolean {
  if (column.reference !== undefined && column.reference !== null) {
    return isRequiredColumn(column)
  }
  return column.required === true
}

/** 送る値（NULL でない文字）1つの確かめ1段（当たらなければ undefined） */
type ValueCheck = (column: ColumnDefinition, value: string) => FormErrorReason | undefined

/** 空の文字・真偽値の部品の値が型に合うか */
const checkShape: ValueCheck = (column, value) => {
  if (value === '' && column.valueType !== 'STRING') {
    return 'INVALID_VALUE'
  }
  if (isBooleanInput(column) && value !== 'true' && value !== 'false') {
    return 'INVALID_VALUE'
  }
  return undefined
}

/** 文字の長さ（コードポイントで数える。空の文字は下限を当てない） */
const checkLength: ValueCheck = (column, value) => {
  if (column.valueType !== 'STRING') {
    return undefined
  }
  const length = countCodePoints(value)
  if (length > effectiveMaxLength(column)) {
    return 'TOO_LONG'
  }
  const min = column.minLength ?? null
  return min !== null && length > 0 && length < min ? 'TOO_SHORT' : undefined
}

const checkChoice: ValueCheck = (column, value) => {
  const choices = column.choices ?? []
  return choices.length > 0 && !choices.some((choice) => choice.value === value)
    ? 'NOT_A_CHOICE'
    : undefined
}

const checkReadable: ValueCheck = (column, value) => {
  const pattern = traitsOf(column.valueType).formPattern
  return pattern === null || pattern.test(value) ? undefined : 'INVALID_VALUE'
}

/** 数の桁と範囲（min・max の形が読めなければ範囲は当てない） */
const checkNumber: ValueCheck = (column, value) => {
  const numeric = traitsOf(column.valueType).numeric
  if (numeric === null) {
    return undefined
  }
  if (numeric === 'decimal' && tooManyDigits(column, value)) {
    return 'TOO_MANY_DIGITS'
  }
  const min = column.min ?? null
  const max = column.max ?? null
  const belowMin = min === null ? undefined : compareDecimalText(value, min)
  const aboveMax = max === null ? undefined : compareDecimalText(value, max)
  return (belowMin !== undefined && belowMin < 0) || (aboveMax !== undefined && aboveMax > 0)
    ? 'OUT_OF_RANGE'
    : undefined
}

/** 確かめの順（U2 の WriteRequestValidator.check と同じ。最初に当たった誤りを返すため、順を変えない） */
const VALUE_CHECKS: readonly ValueCheck[] = [
  checkShape,
  checkLength,
  checkChoice,
  checkReadable,
  checkNumber,
]

/** 送る値1つを確かめる（U2 の WriteRequestValidator.check と同じ順。最初に当たった誤りだけ）。 */
export function validateValue(
  column: ColumnDefinition,
  value: CellValue,
): FormErrorReason | undefined {
  const empty = value === null || value === ''
  if (empty && isRequiredInput(column)) {
    return 'REQUIRED'
  }
  if (value === null) {
    return column.nullable === false ? 'NOT_NULL' : undefined
  }
  for (const check of VALUE_CHECKS) {
    const reason = check(column, value)
    if (reason !== undefined) {
      return reason
    }
  }
  return undefined
}

/** フォーム全体を確かめる（保存のとき）。送る値を確かめ、作成では送らない必須のカラムを REQUIRED にする。 */
export function validateForm(
  columns: readonly ColumnDefinition[],
  mode: FormMode,
  values: RowValues,
  truncatedColumns: readonly string[] = [],
  lockedColumns: ReadonlySet<string> = NO_LOCKED,
  dateTimes: Readonly<Record<string, DateTimeResolution>> = {},
): FormErrors {
  const entries: [string, FormErrorReason][] = []
  for (const column of columns) {
    if (!isEditable(column, mode, truncatedColumns) || lockedColumns.has(column.column)) {
      continue
    }
    const dateTime = Object.hasOwn(dateTimes, column.column)
      ? dateTimeErrorReason(dateTimes[column.column])
      : undefined
    if (dateTime !== undefined) {
      entries.push([column.column, dateTime])
    } else if (Object.hasOwn(values, column.column)) {
      const reason = validateValue(column, values[column.column])
      if (reason !== undefined) {
        entries.push([column.column, reason])
      }
    } else if (mode === 'create' && isRequiredInput(column)) {
      entries.push([column.column, 'REQUIRED'])
    }
  }
  return Object.fromEntries(entries)
}
