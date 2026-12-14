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
// S1 の検索の領域（SearchPanel）の項目ごとの入力。演算子と型ごとに5つの形を持つ:
// 日時の範囲（DateTimeField を2つ）・範囲（文字の欄を2つ）・選択肢（チェックボックス）・日時の一致（DateTimeField）・
// 文字（1つの欄）。状態（入力の途中の値・誤り・2択）は SearchPanel が持ち、ここは描くことと変更の知らせだけを受け持つ。
// - inputRef は、誤りのときにフォーカスを移す最初の欄（範囲は下限、選択肢は最初の選択肢）にだけ渡す。
import { Checkbox, FormField, TextInput } from 'make-you-chic-ui'
import { useTranslation } from 'react-i18next'
import type { OverlapChoice } from '../../shared/format/timeZone'
import type { SearchField, SearchInput, ValueType } from './businessDataTypes'
import { DateTimeField, dateTimeHint } from './DateTimeField'
import type { DateTimeKind, OverlapOffsets } from './resolveDateTimeInput'
import type { FieldTimeZone } from './useTablesTimeZone'

/** 文言を引く関数（鍵と差し込みの値だけを渡す形） */
type Translate = (key: string, options?: Record<string, string>) => string

/** 型ごとの入力の種類（日時の条件は DateTimeField で描く） */
function inputAttributes(type: ValueType): {
  type: string
  inputMode?: 'numeric' | 'decimal'
  step?: number
} {
  switch (type) {
    case 'DATE':
      return { type: 'date' }
    case 'TIME':
    case 'TIME_TZ':
      return { type: 'time', step: 1 }
    case 'INTEGER':
    case 'BIG_INTEGER':
      return { type: 'text', inputMode: 'numeric' }
    case 'DECIMAL':
      return { type: 'text', inputMode: 'decimal' }
    default:
      return { type: 'text' }
  }
}

/** 項目の誤りの文（誤りがあるときだけ描く） */
function SearchFieldError({ id, error }: { id: string; error: string | undefined }) {
  if (error === undefined) {
    return null
  }
  return (
    <p id={id} className="tables-search-error" role="alert">
      {error}
    </p>
  )
}

/** 日時の範囲の条件の入力の受け渡し */
export interface DateTimeRangeSearchInputProps {
  /** 項目の番号（data-testid に使う） */
  index: number
  /** DOM の id・name の元（`${baseId}-f${index}`） */
  idPrefix: string
  kind: DateTimeKind
  /** 項目のラベル（legend） */
  label: string
  /** カラムの表示名（下限・上限のラベルに差し込む） */
  name: string
  input: SearchInput
  error: string | undefined
  timeZone: FieldTimeZone
  now: string
  translate: Translate
  onChange: (next: Partial<SearchInput>) => void
  inputRef: (element: HTMLInputElement | null) => void
}

/** 日時の範囲の条件（両端の案内は入れ物に1つだけ出す） */
export function DateTimeRangeSearchInput({
  index,
  idPrefix,
  kind,
  label,
  name,
  input,
  error,
  timeZone,
  now,
  translate,
  onChange,
  inputRef,
}: DateTimeRangeSearchInputProps) {
  const { t } = useTranslation()
  const errorId = `${idPrefix}-error`
  const hintId = `${idPrefix}-hint`
  const describedBy = error !== undefined ? `${hintId} ${errorId}` : hintId
  const common = {
    kind,
    timeZone,
    now,
    overlap: null,
    overlapChoice: null,
    onOverlapChoice: () => {},
    showHint: false,
    describedBy,
    invalid: error !== undefined,
  }
  return (
    <fieldset className="tables-search-group" data-testid={`tables-search-field-f${index}`}>
      <legend>{label}</legend>
      <div className="tables-search-range">
        <DateTimeField
          {...common}
          purpose="range-from"
          label={t('tables.search.from', { name })}
          name={`${idPrefix}-from`}
          value={input.from}
          onChange={(value) => onChange({ from: value })}
          inputRef={inputRef}
        />
        <span aria-hidden="true">〜</span>
        <DateTimeField
          {...common}
          purpose="range-to"
          label={t('tables.search.to', { name })}
          name={`${idPrefix}-to`}
          value={input.to}
          onChange={(value) => onChange({ to: value })}
        />
      </div>
      <p id={hintId} className="tables-search-hint">
        {dateTimeHint(translate, kind, 'range-from', timeZone, now)}
      </p>
      <SearchFieldError id={errorId} error={error} />
    </fieldset>
  )
}

/** 範囲の条件の入力の受け渡し */
export interface RangeSearchInputProps {
  /** DOM の id の元（`${baseId}-f${index}`） */
  idPrefix: string
  valueType: ValueType
  /** 項目のラベル（legend） */
  label: string
  /** カラムの表示名（下限・上限のラベルに差し込む） */
  name: string
  input: SearchInput
  error: string | undefined
  onChange: (next: Partial<SearchInput>) => void
  inputRef: (element: HTMLInputElement | null) => void
}

/** 範囲の条件（下限と上限） */
export function RangeSearchInput({
  idPrefix,
  valueType,
  label,
  name,
  input,
  error,
  onChange,
  inputRef,
}: RangeSearchInputProps) {
  const { t } = useTranslation()
  const errorId = `${idPrefix}-error`
  const attributes = inputAttributes(valueType)
  return (
    <fieldset className="tables-search-group">
      <legend>{label}</legend>
      <div className="tables-search-range">
        <FormField label={t('tables.search.from', { name })}>
          <TextInput
            ref={inputRef}
            {...attributes}
            autoComplete="off"
            value={input.from}
            aria-invalid={error !== undefined || undefined}
            aria-describedby={error !== undefined ? errorId : undefined}
            onChange={(value) => onChange({ from: value })}
          />
        </FormField>
        <span aria-hidden="true">〜</span>
        <FormField label={t('tables.search.to', { name })}>
          <TextInput
            {...attributes}
            autoComplete="off"
            value={input.to}
            aria-invalid={error !== undefined || undefined}
            aria-describedby={error !== undefined ? errorId : undefined}
            onChange={(value) => onChange({ to: value })}
          />
        </FormField>
      </div>
      <SearchFieldError id={errorId} error={error} />
    </fieldset>
  )
}

/** 選択肢の条件の入力の受け渡し */
export interface ChoiceSearchInputProps {
  /** DOM の id の元（`${baseId}-f${index}`） */
  idPrefix: string
  field: SearchField
  /** 項目のラベル（legend） */
  label: string
  input: SearchInput
  error: string | undefined
  /** 選択肢の表示の文言 */
  optionLabel: (option: SearchField['options'][number]) => string
  onChange: (next: Partial<SearchInput>) => void
  inputRef: (element: HTMLInputElement | null) => void
}

/** 選択肢の条件（チェックボックス。最初の選択肢にフォーカスを移す） */
export function ChoiceSearchInput({
  idPrefix,
  field,
  label,
  input,
  error,
  optionLabel,
  onChange,
  inputRef,
}: ChoiceSearchInputProps) {
  const errorId = `${idPrefix}-error`
  return (
    <fieldset className="tables-search-group">
      <legend>{label}</legend>
      <div className="tables-search-choices">
        {field.options.map((option, optionIndex) => (
          <Checkbox
            key={option.value}
            ref={optionIndex === 0 ? inputRef : undefined}
            label={optionLabel(option)}
            checked={input.values.includes(option.value)}
            aria-invalid={error !== undefined || undefined}
            aria-describedby={error !== undefined ? errorId : undefined}
            onChange={(checked) =>
              onChange({
                values: checked
                  ? [...input.values, option.value]
                  : input.values.filter((value) => value !== option.value),
              })
            }
          />
        ))}
      </div>
      <SearchFieldError id={errorId} error={error} />
    </fieldset>
  )
}

/** 日時の一致の条件の入力の受け渡し */
export interface DateTimeEqualsSearchInputProps {
  /** 項目の番号（data-testid に使う） */
  index: number
  /** DOM の name の元（`${baseId}-f${index}`） */
  idPrefix: string
  kind: DateTimeKind
  label: string
  input: SearchInput
  error: string | undefined
  /** 2択の未選択の誤りか（誤りの文を2択の側に出す） */
  overlapPending: boolean
  overlap: OverlapOffsets | null
  timeZone: FieldTimeZone
  now: string
  onChange: (next: Partial<SearchInput>) => void
  onBlur: () => void
  onOverlapChoice: (choice: OverlapChoice) => void
  inputRef: (element: HTMLInputElement | null) => void
}

/** 日時の一致の条件（夏時間で2回ある時刻は2択を出す） */
export function DateTimeEqualsSearchInput({
  index,
  idPrefix,
  kind,
  label,
  input,
  error,
  overlapPending,
  overlap,
  timeZone,
  now,
  onChange,
  onBlur,
  onOverlapChoice,
  inputRef,
}: DateTimeEqualsSearchInputProps) {
  return (
    <DateTimeField
      kind={kind}
      purpose="equals"
      label={label}
      name={idPrefix}
      value={input.value}
      onChange={(value) => onChange({ value })}
      onBlur={onBlur}
      timeZone={timeZone}
      now={now}
      error={overlapPending ? undefined : error}
      overlap={overlap}
      overlapChoice={input.overlapChoice ?? null}
      onOverlapChoice={onOverlapChoice}
      overlapError={overlapPending ? error : undefined}
      inputRef={inputRef}
      testId={`tables-search-field-f${index}`}
    />
  )
}

/** 1つの欄の条件の入力の受け渡し */
export interface TextSearchInputProps {
  valueType: ValueType
  label: string
  input: SearchInput
  error: string | undefined
  onChange: (next: Partial<SearchInput>) => void
  inputRef: (element: HTMLInputElement | null) => void
}

/** 1つの欄の条件（EQUALS・CONTAINS） */
export function TextSearchInput({
  valueType,
  label,
  input,
  error,
  onChange,
  inputRef,
}: TextSearchInputProps) {
  return (
    <FormField label={label} error={error}>
      <TextInput
        ref={inputRef}
        {...inputAttributes(valueType)}
        autoComplete="off"
        value={input.value}
        onChange={(value) => onChange({ value })}
      />
    </FormField>
  )
}
