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
// 受け渡しの型（valueType）ごとの性質の表。型ごとの判定はここを引き、各所で型の名前を並べ直さない。
// - 送る値の読める形（wirePattern）は、フォーム・検索・ピッカーで1つにし、サーバー（ColumnValueCodec）の読み方とそろえる。
//   DECIMAL は `1.`・`.5` も受ける。時差を持たない日時・時刻（DATETIME・TIME）は時差を受けず、区切りは `T` だけを受ける。
// - 数の型は、フォーム・検索・ピッカーのどれでも文字の欄にする（type=number は大きな整数の桁を落とし、`1e3` も入力できるため）。
//   整数は inputMode=numeric と整数の例、小数は inputMode=decimal と小数の例を出す（numberInput）。
// - 入力の部品の属性は検索とピッカーの分を別に持つ。フォームは部品（formPart）で決まり、型からは numberInput だけを見る。
// - TIME_TZ は時差を持つが時点ではない（日付が無い）ため、表示のタイムゾーンで変換しない（dateTimeKind は null）。
import type { ValueType } from './businessDataTypes'
import { DECIMAL_TEXT } from './decimalText'

/** 日時の欄の種類（instant は時点を表す型、local は時差を持たない日時） */
export type DateTimeKind = 'instant' | 'local'

/**
 * 表のセル・詳細の書式の種類。instant は表示のタイムゾーンで書式にする。temporal は区切りの `T` を空白にするだけ、
 * temporal-offset はそれに加えて末尾の `Z` を `+00:00` にする（DB の値と時差のまま出す）。
 */
export type CellFormat = 'binary' | 'boolean' | 'instant' | 'temporal' | 'temporal-offset' | 'text'

/**
 * 検索の範囲の向きの比べ方。number は小数の文字として、lexical は区切りを `T` にそろえた文字として、local-date-time は
 * 端数の桁をそろえて、instant は時点として比べる。null は画面で比べない（サーバーに任せる）。
 */
export type RangeOrder = 'number' | 'lexical' | 'local-date-time' | 'instant'

/** 検索の文字の欄の属性（日時の条件は DateTimeField で描くため、ここは使わない） */
export interface SearchInputAttributes {
  readonly type: string
  readonly inputMode?: 'numeric' | 'decimal'
  readonly step?: number
}

/** ピッカーの条件の入力の部品（CONTAINS は型によらず文字の欄） */
export type PickerInputSpec =
  | { readonly kind: 'boolean' }
  | {
      readonly kind: 'text'
      readonly type: 'text' | 'date'
      readonly inputMode?: 'numeric' | 'decimal'
      readonly step?: number
      /** 説明文の文言の鍵（作成・更新の画面と同じ鍵） */
      readonly hintKeys: readonly string[]
      /** 日時の条件の種類（日時でなければ項目なし） */
      readonly dateTime?: DateTimeKind
    }

/** 数の文字の欄の属性 */
export interface NumberInput {
  readonly inputMode: 'numeric' | 'decimal'
  readonly hintKey: string
}

/** 型1つの性質 */
export interface ValueTypeTraits {
  /** 数の型か（範囲を数に直さず文字のまま比べる）。decimal は桁（precision・scale）も確かめる */
  readonly numeric: 'integer' | 'decimal' | null
  /** 数の文字の欄の inputMode と例の文言の鍵（数の型でなければ null） */
  readonly numberInput: NumberInput | null
  /** 日時の欄の種類（日時の欄でなければ null） */
  readonly dateTimeKind: DateTimeKind | null
  /** 日時の型か（参照の表示の文字を日時の書式にするか） */
  readonly temporal: boolean
  readonly cell: CellFormat
  /** 送る値の読める形（null はどんな文字も受ける） */
  readonly wirePattern: RegExp | null
  /** 検索の範囲の向きの比べ方（null は比べない） */
  readonly rangeOrder: RangeOrder | null
  readonly searchInput: SearchInputAttributes
  /** ピッカーの CONTAINS でない条件の入力の部品 */
  readonly pickerInput: PickerInputSpec
}

const INTEGER_TEXT = /^[+-]?[0-9]+$/
const LOCAL_TIME = '\\d{2}:\\d{2}(:\\d{2}(\\.\\d{1,9})?)?'
const LOCAL_DATE_TIME = `\\d{4}-\\d{2}-\\d{2}T${LOCAL_TIME}`
const OFFSET = '([+-]\\d{2}:\\d{2}|[Zz])?'
const DATETIME_TEXT = new RegExp(`^${LOCAL_DATE_TIME}$`)
const DATETIME_TZ_TEXT = new RegExp(`^${LOCAL_DATE_TIME}${OFFSET}$`)
const TIME_TEXT = new RegExp(`^${LOCAL_TIME}$`)
const TIME_TZ_TEXT = new RegExp(`^${LOCAL_TIME}${OFFSET}$`)

const BOOLEAN_TEXT = /^(?:true|false)$/
const DATE_TEXT = /^\d{4}-\d{2}-\d{2}$/

const TEXT_SEARCH_INPUT: SearchInputAttributes = { type: 'text' }
const TEXT_PICKER_INPUT: PickerInputSpec = { kind: 'text', type: 'text', hintKeys: [] }
const INTEGER_INPUT: NumberInput = { inputMode: 'numeric', hintKey: 'tables.form.integerHint' }
const DECIMAL_INPUT: NumberInput = { inputMode: 'decimal', hintKey: 'tables.form.numberHint' }
const INTEGER_PICKER_INPUT: PickerInputSpec = {
  kind: 'text',
  type: 'text',
  inputMode: INTEGER_INPUT.inputMode,
  hintKeys: [INTEGER_INPUT.hintKey],
}

/** 文字として扱う型（数・日時・真偽値でない型）の性質 */
const PLAIN: Omit<ValueTypeTraits, 'cell'> = {
  numeric: null,
  numberInput: null,
  dateTimeKind: null,
  temporal: false,
  wirePattern: null,
  rangeOrder: null,
  searchInput: TEXT_SEARCH_INPUT,
  pickerInput: TEXT_PICKER_INPUT,
}

/** 型ごとの性質の表 */
export const VALUE_TYPE_TRAITS = {
  STRING: { ...PLAIN, cell: 'text' },
  INTEGER: {
    ...PLAIN,
    numeric: 'integer',
    numberInput: INTEGER_INPUT,
    cell: 'text',
    wirePattern: INTEGER_TEXT,
    rangeOrder: 'number',
    searchInput: { type: 'text', inputMode: 'numeric' },
    pickerInput: INTEGER_PICKER_INPUT,
  },
  BIG_INTEGER: {
    ...PLAIN,
    numeric: 'integer',
    numberInput: INTEGER_INPUT,
    cell: 'text',
    wirePattern: INTEGER_TEXT,
    rangeOrder: 'number',
    searchInput: { type: 'text', inputMode: 'numeric' },
    pickerInput: INTEGER_PICKER_INPUT,
  },
  DECIMAL: {
    ...PLAIN,
    numeric: 'decimal',
    numberInput: DECIMAL_INPUT,
    cell: 'text',
    wirePattern: DECIMAL_TEXT,
    rangeOrder: 'number',
    searchInput: { type: 'text', inputMode: 'decimal' },
    pickerInput: {
      kind: 'text',
      type: 'text',
      inputMode: DECIMAL_INPUT.inputMode,
      hintKeys: [DECIMAL_INPUT.hintKey],
    },
  },
  BOOLEAN: {
    ...PLAIN,
    cell: 'boolean',
    wirePattern: BOOLEAN_TEXT,
    pickerInput: { kind: 'boolean' },
  },
  DATE: {
    ...PLAIN,
    temporal: true,
    cell: 'temporal',
    wirePattern: DATE_TEXT,
    rangeOrder: 'lexical',
    searchInput: { type: 'date' },
    pickerInput: { kind: 'text', type: 'date', hintKeys: ['tables.form.dateHint'] },
  },
  DATETIME: {
    ...PLAIN,
    dateTimeKind: 'local',
    temporal: true,
    cell: 'temporal',
    wirePattern: DATETIME_TEXT,
    rangeOrder: 'local-date-time',
    pickerInput: { kind: 'text', type: 'text', hintKeys: [], dateTime: 'local' },
  },
  DATETIME_TZ: {
    ...PLAIN,
    dateTimeKind: 'instant',
    temporal: true,
    cell: 'instant',
    wirePattern: DATETIME_TZ_TEXT,
    rangeOrder: 'instant',
    pickerInput: { kind: 'text', type: 'text', hintKeys: [], dateTime: 'instant' },
  },
  TIME: {
    ...PLAIN,
    temporal: true,
    cell: 'temporal',
    wirePattern: TIME_TEXT,
    rangeOrder: 'lexical',
    searchInput: { type: 'time', step: 1 },
  },
  // 時差をそろえないと比べられないため、範囲の向きはサーバーの判定に任せる
  TIME_TZ: {
    ...PLAIN,
    temporal: true,
    cell: 'temporal-offset',
    wirePattern: TIME_TZ_TEXT,
    searchInput: { type: 'time', step: 1 },
  },
  BINARY: { ...PLAIN, cell: 'binary' },
  OTHER: { ...PLAIN, cell: 'text' },
} as const satisfies Record<ValueType, ValueTypeTraits>

/** 型の性質を引く */
export function traitsOf(valueType: ValueType): ValueTypeTraits {
  return VALUE_TYPE_TRAITS[valueType]
}

/** 時点を表す型か（表示のタイムゾーンが要る。型が分からない null は違う） */
export function isInstantType(valueType: ValueType | null): boolean {
  return valueType !== null && traitsOf(valueType).dateTimeKind === 'instant'
}
