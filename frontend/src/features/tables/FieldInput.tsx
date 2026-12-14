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
// 作成・更新のフォームの入力の部品1つ（BusinessDataFormPage から分けた。formPart に従う。6.2）。
import {
  Checkbox,
  FormField,
  RadioGroup,
  Select,
  Switch,
  Textarea,
  TextInput,
} from 'make-you-chic-ui'
import { useTranslation } from 'react-i18next'
import { useDisplayLanguage } from '../../app/i18n/I18nProvider'
import type { ColumnDefinition } from './businessDataTypes'
import { isBooleanInput, type FormMode } from './formDiff'
import { effectiveMaxLength } from './formValidation'
import { localizedName } from './tablesText'

/** FieldInput の引数 */
export interface FieldInputProps {
  column: ColumnDefinition
  index: number
  name: string
  mode: FormMode
  value: string
  error: string | undefined
  disabled: boolean
  onChange: (value: string) => void
  onBlur: () => void
}

/** 入力の部品1つ（formPart に従う。6.2） */
export function FieldInput({
  column,
  index,
  name,
  mode,
  value,
  error,
  disabled,
  onChange,
  onBlur,
}: FieldInputProps) {
  const { t } = useTranslation()
  const language = useDisplayLanguage()
  const required = column.required === true
  const label = required ? `${name} ${t('tables.form.required')}` : name
  const hints: string[] = []
  const wide = column.valueType === 'BIG_INTEGER' || column.valueType === 'DECIMAL'
  if (column.valueType === 'STRING' && column.formPart !== 'password') {
    hints.push(t('tables.form.maxLength', { count: effectiveMaxLength(column) }))
    if (mode === 'update' && !required) {
      hints.push(t('tables.form.emptyStringHint'))
    }
  }
  if (column.formPart === 'date') {
    hints.push(t('tables.form.dateHint'))
  }
  if (wide) {
    hints.push(t('tables.form.numberHint'))
  }
  if (column.formPart === 'password' && mode === 'update') {
    hints.push(t('tables.form.passwordHint'))
  }
  const helperText = hints.length === 0 ? undefined : hints.join(' ')
  const common = {
    disabled,
    onBlur,
    'aria-required': required ? true : undefined,
    autoComplete: column.formPart === 'password' ? 'new-password' : 'off',
  }
  const choices = (column.choices ?? []).map((choice) => ({
    value: choice.value,
    label: localizedName(choice.label, language, choice.value),
  }))
  let input: React.JSX.Element
  if (isBooleanInput(column)) {
    const Component = column.formPart === 'switch' ? Switch : Checkbox
    input = (
      <Component
        checked={value === 'true'}
        onChange={(checked: boolean) => onChange(checked ? 'true' : 'false')}
        disabled={disabled}
        onBlur={onBlur}
        aria-required={required ? true : undefined}
      />
    )
  } else if (column.formPart === 'radio') {
    input = (
      <RadioGroup
        name={`tables-form-r${index}`}
        options={choices}
        value={value}
        onChange={onChange}
        disabled={disabled}
        legend={<span className="tables-visually-hidden">{label}</span>}
      />
    )
  } else if (column.formPart === 'select') {
    const options =
      required && value !== ''
        ? choices
        : [{ value: '', label: t('tables.form.unselected') }, ...choices]
    input = <Select {...common} options={options} value={value} onChange={onChange} />
  } else if (column.formPart === 'textarea') {
    input = <Textarea {...common} value={value} onChange={onChange} rows={4} />
  } else {
    let type = 'text'
    if (column.formPart === 'password') {
      type = 'password'
    } else if (column.formPart === 'date') {
      type = 'date'
    } else if (column.formPart === 'number' && !wide) {
      type = 'number'
    }
    input = (
      <TextInput
        {...common}
        type={type}
        inputMode={wide ? 'decimal' : undefined}
        value={value}
        onChange={onChange}
      />
    )
  }
  return (
    <FormField label={label} error={error} helperText={helperText}>
      {input}
    </FormField>
  )
}
