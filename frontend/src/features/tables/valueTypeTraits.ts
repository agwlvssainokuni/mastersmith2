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
// - 読める形はフォーム（formPattern）と検索（searchPattern）で別に持つ。両者は受ける形が違う（DECIMAL の `1.`・`.5` は
//   フォームだけが受け、日時の区切りの空白は検索だけが受ける）ため、1つにまとめない。
// - 入力の部品もフォーム・検索・ピッカーで違う（INTEGER はフォームとピッカーが type=number、検索は文字の欄）ため、
//   検索とピッカーの分を別に持つ。フォームは部品（formPart）で決まり、型からは textNumber だけを見る。
// - TIME_TZ は時差を持つが時点ではない（日付が無い）ため、表示のタイムゾーンで変換しない（dateTimeKind は null）。
import type { ValueType } from './businessDataTypes'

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
      readonly type: 'text' | 'number' | 'date'
      readonly inputMode?: 'decimal'
      readonly step?: number
      /** 説明文の文言の鍵（作成・更新の画面と同じ鍵） */
      readonly hintKeys: readonly string[]
      /** 日時の条件の種類（日時でなければ項目なし） */
      readonly dateTime?: DateTimeKind
    }

/** 型1つの性質 */
export interface ValueTypeTraits {
  /** 数の型か（範囲を数に直さず文字のまま比べる）。decimal は桁（precision・scale）も確かめる */
  readonly numeric: 'integer' | 'decimal' | null
  /** 数をフォームで文字の欄にするか（JavaScript の数に収まらない桁を失わないため type=number にしない） */
  readonly textNumber: boolean
  /** 日時の欄の種類（日時の欄でなければ null） */
  readonly dateTimeKind: DateTimeKind | null
  /** 日時の型か（参照の表示の文字を日時の書式にするか） */
  readonly temporal: boolean
  readonly cell: CellFormat
  /** フォームで送る値の読める形（null はどんな文字も受ける） */
  readonly formPattern: RegExp | null
  /** 検索で送る値の読める形（null はどんな文字も受ける） */
  readonly searchPattern: RegExp | null
  /** 検索の範囲の向きの比べ方（null は比べない） */
  readonly rangeOrder: RangeOrder | null
  readonly searchInput: SearchInputAttributes
  /** ピッカーの CONTAINS でない条件の入力の部品 */
  readonly pickerInput: PickerInputSpec
}

const FORM_INTEGER = /^[+-]?[0-9]+$/
const FORM_DECIMAL = /^[+-]?([0-9]+(\.[0-9]*)?|\.[0-9]+)$/
const FORM_DATETIME = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d{1,9})?)?([+-]\d{2}:\d{2}|[Zz])?$/
const FORM_TIME = /^\d{2}:\d{2}(:\d{2}(\.\d{1,9})?)?([+-]\d{2}:\d{2}|[Zz])?$/

const SEARCH_INTEGER = /^[+-]?\d+$/
const SEARCH_DECIMAL = /^[+-]?\d+(\.\d+)?$/
const SEARCH_TIME = /^\d{2}:\d{2}(:\d{2}(\.\d+)?)?$/
const SEARCH_OFFSET = '([Zz]|[+-]\\d{2}:\\d{2})?'
const SEARCH_TIME_TZ = new RegExp(`^\\d{2}:\\d{2}(:\\d{2}(\\.\\d+)?)?${SEARCH_OFFSET}$`)
const SEARCH_DATETIME = /^\d{4}-\d{2}-\d{2}[T ]\d{2}:\d{2}(:\d{2}(\.\d+)?)?$/
const SEARCH_DATETIME_TZ = new RegExp(
  `^\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}(:\\d{2}(\\.\\d+)?)?${SEARCH_OFFSET}$`,
)

const BOOLEAN_TEXT = /^(?:true|false)$/
const DATE_TEXT = /^\d{4}-\d{2}-\d{2}$/

const TEXT_SEARCH_INPUT: SearchInputAttributes = { type: 'text' }
const TEXT_PICKER_INPUT: PickerInputSpec = { kind: 'text', type: 'text', hintKeys: [] }
const NUMBER_HINT_KEYS = ['tables.form.numberHint']

/** 文字として扱う型（数・日時・真偽値でない型）の性質 */
const PLAIN: Omit<ValueTypeTraits, 'cell'> = {
  numeric: null,
  textNumber: false,
  dateTimeKind: null,
  temporal: false,
  formPattern: null,
  searchPattern: null,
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
    cell: 'text',
    formPattern: FORM_INTEGER,
    searchPattern: SEARCH_INTEGER,
    rangeOrder: 'number',
    searchInput: { type: 'text', inputMode: 'numeric' },
    pickerInput: { kind: 'text', type: 'number', hintKeys: [] },
  },
  BIG_INTEGER: {
    ...PLAIN,
    numeric: 'integer',
    textNumber: true,
    cell: 'text',
    formPattern: FORM_INTEGER,
    searchPattern: SEARCH_INTEGER,
    rangeOrder: 'number',
    searchInput: { type: 'text', inputMode: 'numeric' },
    pickerInput: { kind: 'text', type: 'text', inputMode: 'decimal', hintKeys: NUMBER_HINT_KEYS },
  },
  DECIMAL: {
    ...PLAIN,
    numeric: 'decimal',
    textNumber: true,
    cell: 'text',
    formPattern: FORM_DECIMAL,
    searchPattern: SEARCH_DECIMAL,
    rangeOrder: 'number',
    searchInput: { type: 'text', inputMode: 'decimal' },
    pickerInput: { kind: 'text', type: 'text', inputMode: 'decimal', hintKeys: NUMBER_HINT_KEYS },
  },
  BOOLEAN: {
    ...PLAIN,
    cell: 'boolean',
    formPattern: BOOLEAN_TEXT,
    searchPattern: BOOLEAN_TEXT,
    pickerInput: { kind: 'boolean' },
  },
  DATE: {
    ...PLAIN,
    temporal: true,
    cell: 'temporal',
    formPattern: DATE_TEXT,
    searchPattern: DATE_TEXT,
    rangeOrder: 'lexical',
    searchInput: { type: 'date' },
    pickerInput: { kind: 'text', type: 'date', hintKeys: ['tables.form.dateHint'] },
  },
  DATETIME: {
    ...PLAIN,
    dateTimeKind: 'local',
    temporal: true,
    cell: 'temporal',
    formPattern: FORM_DATETIME,
    searchPattern: SEARCH_DATETIME,
    rangeOrder: 'local-date-time',
    pickerInput: { kind: 'text', type: 'text', hintKeys: [], dateTime: 'local' },
  },
  DATETIME_TZ: {
    ...PLAIN,
    dateTimeKind: 'instant',
    temporal: true,
    cell: 'instant',
    formPattern: FORM_DATETIME,
    searchPattern: SEARCH_DATETIME_TZ,
    rangeOrder: 'instant',
    pickerInput: { kind: 'text', type: 'text', hintKeys: [], dateTime: 'instant' },
  },
  TIME: {
    ...PLAIN,
    temporal: true,
    cell: 'temporal',
    formPattern: FORM_TIME,
    searchPattern: SEARCH_TIME,
    rangeOrder: 'lexical',
    searchInput: { type: 'time', step: 1 },
  },
  // 時差をそろえないと比べられないため、範囲の向きはサーバーの判定に任せる
  TIME_TZ: {
    ...PLAIN,
    temporal: true,
    cell: 'temporal-offset',
    formPattern: FORM_TIME,
    searchPattern: SEARCH_TIME_TZ,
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
