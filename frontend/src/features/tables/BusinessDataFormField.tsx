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
// 作成・更新の画面（BusinessDataFormPage）のカラムごとの欄。
// - 部品は ReferenceColumnField（chooseFieldKind）が選ぶ。参照でないカラムは FieldInput、日時の文字の欄は DateTimeField。
// - 更新で入力できないカラムは、今の値を読み取りで出す（書式は開いたときに固定した表示のタイムゾーン）。
// - 日時の欄で夏時間の2択が未選択の誤りは、欄の誤りではなく2択の誤りとして出す。
// - LOOKUP のラベルは、選んだ行のラベル（picked）を読めたラベルより優先する。
// - 誤りのまとめからフォーカスの先を探すため、欄の並びの要素を fieldsRef で渡す。
import type { RefObject } from 'react'
import { useTranslation } from 'react-i18next'
import { useDisplayLanguage } from '../../app/i18n/I18nProvider'
import type { TableRef } from '../../app/navigation/tablePlaceholderPath'
import { NullValue } from '../../shared/null-value/NullValue'
import type { OverlapChoice } from '../../shared/format/timeZone'
import type {
  BusinessFieldError,
  CellValue,
  ColumnDefinition,
  RowDetail,
} from './businessDataTypes'
import { DateTimeField } from './DateTimeField'
import { FieldInput } from './FieldInput'
import { dateTimeInputKind, type FormMode } from './formDiff'
import type { FormState } from './reconcileForm'
import { ReferenceColumnField } from './references/ReferenceColumnField'
import type { ReferenceLabelState } from './references/useReferenceLabels'
import type { DateTimeResolution, OverlapOffsets } from './resolveDateTimeInput'
import { localizedName, useValueTexts } from './tablesText'
import type { BusinessDataFormState } from './useBusinessDataForm'
import type { FormErrorText } from './formFieldErrors'
import type { FieldErrors } from './useFormSubmit'
import type { FieldTimeZone } from './useTablesTimeZone'
import { formatCell, type CellTimeZone } from './valueFormat'

/** 参照元のテーブルが無いときに渡す空の組 */
const NO_TABLE: TableRef = { schemaName: '', tableName: '' }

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

/** 組から値を読む（無ければ fallback） */
function valueOf<T>(record: Readonly<Record<string, T>>, key: string, fallback: T): T {
  return Object.hasOwn(record, key) ? record[key] : fallback
}

/** BusinessDataFormField の引数 */
export interface BusinessDataFormFieldProps {
  column: ColumnDefinition
  index: number
  mode: FormMode
  truncated: readonly string[]
  /** 参照元のスキーマ・テーブル */
  table: TableRef | null
  form: FormState
  /** 更新の今の行（読み取りの表示に使う。作成は null） */
  row: RowDetail | null
  fieldErrors: FieldErrors
  errorText: FormErrorText
  /** 保存中 */
  saving: boolean
  /** LOOKUP で選んだ行のラベル（カラムごと。クリアは null） */
  picked: Readonly<Record<string, string | null>>
  referenceLabels: ReferenceLabelState
  cellTimeZone: CellTimeZone
  fieldTimeZone: FieldTimeZone
  /** 開いたときの今の時刻（ISO 8601） */
  nowText: string
  onInput: (column: string, value: string) => void
  onPick: (column: string, label: string | null) => void
  onBlur: (column: ColumnDefinition) => void
  onOverlapChoice: (column: ColumnDefinition, choice: OverlapChoice) => void
}

/** 更新で入力できないカラムの読み取りの表示 */
function FormReadOnlyValue({
  column,
  index,
  name,
  row,
  cellTimeZone,
}: Pick<BusinessDataFormFieldProps, 'column' | 'index' | 'row' | 'cellTimeZone'> & {
  name: string
}) {
  const { t } = useTranslation()
  const texts = useValueTexts()
  const value: CellValue | undefined =
    row === null ? undefined : valueOf<CellValue | undefined>(row.values, column.column, undefined)
  const formatted = formatCell(column, value, texts, cellTimeZone)
  return (
    <div className="tables-form-readonly" data-testid={`tables-form-field-c${index}`}>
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

/** 参照でないカラムの入力（日時の文字の欄は DateTimeField） */
function FormPlainField({
  column,
  index,
  name,
  mode,
  form,
  error,
  errorMessage,
  saving,
  fieldTimeZone,
  nowText,
  onInput,
  onBlur,
  onOverlapChoice,
}: Pick<
  BusinessDataFormFieldProps,
  | 'column'
  | 'index'
  | 'mode'
  | 'form'
  | 'saving'
  | 'fieldTimeZone'
  | 'nowText'
  | 'onInput'
  | 'onBlur'
  | 'onOverlapChoice'
> & {
  name: string
  error: BusinessFieldError | undefined
  errorMessage: string | undefined
}) {
  const { t } = useTranslation()
  const value = valueOf(form.current, column.column, '')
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
        disabled={saving}
        onChange={(next) => onInput(column.column, next)}
        onBlur={() => onBlur(column)}
      />
    )
  }
  const required = column.required === true
  const overlapPending = error?.reason === 'DATE_TIME_OVERLAP'
  return (
    <DateTimeField
      kind={dateTime}
      purpose="form"
      label={required ? `${name} ${t('tables.form.required')}` : name}
      name={`tables-form-c${index}`}
      value={value}
      onChange={(next) => onInput(column.column, next)}
      onBlur={() => onBlur(column)}
      timeZone={fieldTimeZone}
      now={nowText}
      error={overlapPending ? undefined : errorMessage}
      overlap={overlapOf(
        valueOf<DateTimeResolution | undefined>(form.checks, column.column, undefined),
      )}
      overlapChoice={valueOf<OverlapChoice | null>(form.overlapChoices, column.column, null)}
      onOverlapChoice={(next) => onOverlapChoice(column, next)}
      overlapError={overlapPending ? errorMessage : undefined}
      required={required}
      disabled={saving}
      testId={`tables-form-datetime-c${index}`}
    />
  )
}

/** カラムごとの欄 */
export function BusinessDataFormField(props: BusinessDataFormFieldProps) {
  const { column, index, mode, truncated, form, fieldErrors, picked, referenceLabels } = props
  const language = useDisplayLanguage()
  const name = localizedName(column.displayName, language, column.column)
  const error = valueOf<BusinessFieldError | undefined>(fieldErrors, column.column, undefined)
  const errorMessage = error === undefined ? undefined : props.errorText(error, column)
  const pickedLabel = Object.hasOwn(picked, column.column)
  return (
    <ReferenceColumnField
      column={column}
      index={index}
      name={name}
      mode={mode}
      truncated={truncated}
      table={props.table ?? NO_TABLE}
      value={valueOf(form.current, column.column, '')}
      initialValue={valueOf(form.initial, column.column, '')}
      error={errorMessage}
      disabled={props.saving}
      lookupLabel={
        pickedLabel ? picked[column.column] : (referenceLabels.labels[column.column] ?? null)
      }
      lookupLabelLoading={!pickedLabel && referenceLabels.loading.has(column.column)}
      onChange={(next, label) => {
        props.onInput(column.column, next)
        if (label !== undefined) {
          props.onPick(column.column, label)
        }
      }}
      onBlur={() => props.onBlur(column)}
      renderLocked={() => (
        <FormReadOnlyValue
          key={column.column}
          column={column}
          index={index}
          name={name}
          row={props.row}
          cellTimeZone={props.cellTimeZone}
        />
      )}
      timeZone={props.cellTimeZone}
      now={props.nowText}
      renderPlain={() => (
        <FormPlainField {...props} name={name} error={error} errorMessage={errorMessage} />
      )}
    />
  )
}

/** BusinessDataFormFields の引数 */
export interface BusinessDataFormFieldsProps {
  state: Pick<
    BusinessDataFormState,
    | 'columns'
    | 'truncated'
    | 'row'
    | 'fieldErrors'
    | 'picked'
    | 'referenceLabels'
    | 'cellTimeZone'
    | 'fieldTimeZone'
    | 'nowText'
    | 'setInput'
    | 'pick'
    | 'validateOnBlur'
    | 'chooseOverlap'
  >
  form: FormState
  mode: FormMode
  table: TableRef | null
  saving: boolean
  errorText: FormErrorText
  fieldsRef: RefObject<HTMLDivElement | null>
}

/** カラムの並びの欄 */
export function BusinessDataFormFields({
  state,
  form,
  mode,
  table,
  saving,
  errorText,
  fieldsRef,
}: BusinessDataFormFieldsProps) {
  return (
    <div ref={fieldsRef} className="tables-form-fields" data-testid="tables-form-fields">
      {state.columns.map((column, index) => (
        <BusinessDataFormField
          key={column.column}
          column={column}
          index={index}
          mode={mode}
          truncated={state.truncated}
          table={table}
          form={form}
          row={state.row}
          fieldErrors={state.fieldErrors}
          errorText={errorText}
          saving={saving}
          picked={state.picked}
          referenceLabels={state.referenceLabels}
          cellTimeZone={state.cellTimeZone}
          fieldTimeZone={state.fieldTimeZone}
          nowText={state.nowText}
          onInput={state.setInput}
          onPick={state.pick}
          onBlur={state.validateOnBlur}
          onOverlapChoice={state.chooseOverlap}
        />
      ))}
    </div>
  )
}
