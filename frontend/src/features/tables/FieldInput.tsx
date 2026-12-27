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
import { traitsOf } from './valueTypeTraits'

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

/** 文言を引く関数（useTranslation の t） */
type Translate = ReturnType<typeof useTranslation>['t']

/** 文字を自由に書ける部品か（選ぶ部品とパスワードでは文字の上限・空の文字の案内を出さない） */
function isFreeText(column: ColumnDefinition): boolean {
  return (
    column.formPart !== 'password' && column.formPart !== 'select' && column.formPart !== 'radio'
  )
}

/** 入力の下の案内の文（文字の上限・空の文字・日付・数・パスワードの順。案内が無ければ undefined） */
function helperTextOf(
  column: ColumnDefinition,
  mode: FormMode,
  required: boolean,
  t: Translate,
): string | undefined {
  const hints: string[] = []
  if (column.valueType === 'STRING' && isFreeText(column)) {
    hints.push(t('tables.form.maxLength', { count: effectiveMaxLength(column) }))
    if (mode === 'update' && !required) {
      hints.push(t('tables.form.emptyStringHint'))
    }
  }
  if (column.formPart === 'date') {
    hints.push(t('tables.form.dateHint'))
  }
  const numberInput = traitsOf(column.valueType).numberInput
  if (numberInput !== null) {
    hints.push(t(numberInput.hintKey))
  }
  if (column.formPart === 'password' && mode === 'update') {
    hints.push(t('tables.form.passwordHint'))
  }
  return hints.length === 0 ? undefined : hints.join(' ')
}

/** 文字の欄の type（数の部品も type=number にせず文字の欄にする） */
function textInputType(column: ColumnDefinition): string {
  switch (column.formPart) {
    case 'password':
      return 'password'
    case 'date':
      return 'date'
    default:
      return 'text'
  }
}

/** 部品を選ぶときに要るもの（FieldInput の引数と、そこから作った値） */
interface ControlContext extends FieldInputProps {
  required: boolean
  label: string
  t: Translate
  language: ReturnType<typeof useDisplayLanguage>
}

/** 真偽値（checkbox・switch） */
function booleanControl({ column, value, disabled, required, onChange, onBlur }: ControlContext) {
  const Component = column.formPart === 'switch' ? Switch : Checkbox
  return (
    <Component
      checked={value === 'true'}
      onChange={(checked: boolean) => onChange(checked ? 'true' : 'false')}
      disabled={disabled}
      onBlur={onBlur}
      aria-required={required ? true : undefined}
    />
  )
}

/** 選択肢・文字の欄（真偽値の部品でないもの） */
function choiceOrTextControl(context: ControlContext): React.JSX.Element {
  const { column, index, value, disabled, required, label, t, language, onChange, onBlur } = context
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
  switch (column.formPart) {
    case 'radio':
      return (
        <RadioGroup
          name={`tables-form-r${index}`}
          options={
            required ? choices : [{ value: '', label: t('tables.form.unselected') }, ...choices]
          }
          value={value}
          onChange={onChange}
          disabled={disabled}
          legend={<span className="tables-visually-hidden">{label}</span>}
        />
      )
    case 'select': {
      const options =
        required && value !== ''
          ? choices
          : [{ value: '', label: t('tables.form.unselected') }, ...choices]
      return <Select {...common} options={options} value={value} onChange={onChange} />
    }
    case 'textarea':
      return <Textarea {...common} value={value} onChange={onChange} rows={4} />
    default: {
      return (
        <TextInput
          {...common}
          type={textInputType(column)}
          inputMode={traitsOf(column.valueType).numberInput?.inputMode}
          value={value}
          onChange={onChange}
        />
      )
    }
  }
}

/** 入力の部品1つ（formPart に従う。6.2） */
export function FieldInput(props: FieldInputProps) {
  const { t } = useTranslation()
  const language = useDisplayLanguage()
  const { column, name, mode, error } = props
  const required = column.required === true
  const label = required ? `${name} ${t('tables.form.required')}` : name
  const context: ControlContext = { ...props, required, label, t, language }
  const input = isBooleanInput(column) ? booleanControl(context) : choiceOrTextControl(context)
  return (
    <FormField label={label} error={error} helperText={helperTextOf(column, mode, required, t)}>
      {input}
    </FormField>
  )
}
