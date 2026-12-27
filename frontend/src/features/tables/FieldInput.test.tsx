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
// 作成・更新のフォームの入力の部品1つのテスト。formPart と valueType の組ごとに、描く要素（役割・type・inputMode・
// autocomplete・案内の文・選択肢）と、入力したときに渡す値を、今の振る舞いのとおりに固定する。
// 画面全体のテスト（BusinessDataFormPage.test.tsx）が確かめている text・select（参照）・lookup・datetime は重ねない。
import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import { renderWithProviders } from '../../app/testing/renderWithProviders'
import type { ColumnDefinition, FormPart, ValueType } from './businessDataTypes'
import { FieldInput, type FieldInputProps } from './FieldInput'
import type { FormMode } from './formDiff'
import { registration } from './registration'

const NAME = '項目'
const REQUIRED_LABEL = `${NAME} *必須`

function column(overrides: Partial<ColumnDefinition> = {}): ColumnDefinition {
  return {
    column: 'c1',
    displayName: { ja: NAME, en: 'Field' },
    valueType: 'STRING',
    listFormat: null,
    width: null,
    editableOnCreate: true,
    editableOnUpdate: true,
    masked: false,
    formPart: 'text',
    required: false,
    nullable: true,
    minLength: null,
    maxLength: null,
    precision: null,
    scale: null,
    min: null,
    max: null,
    choices: [],
    hasPattern: false,
    reference: null,
    ...overrides,
  }
}

type HarnessProps = Partial<Omit<FieldInputProps, 'column'>> & { column: ColumnDefinition }

/** 値を状態に持つ入れ物（受け取った値を onChange の偽物にも渡す） */
function Harness(props: HarnessProps) {
  const [value, setValue] = useState(props.value ?? '')
  return (
    <FieldInput
      index={3}
      name={NAME}
      mode="create"
      error={undefined}
      disabled={false}
      onBlur={() => {}}
      {...props}
      value={value}
      onChange={(next) => {
        setValue(next)
        props.onChange?.(next)
      }}
    />
  )
}

function renderInput(props: HarnessProps, languages: readonly string[] = ['ja-JP']) {
  return renderWithProviders(<Harness {...props} />, { registrations: [registration], languages })
}

describe('FieldInput', () => {
  describe('text-like inputs', () => {
    interface TextCase {
      formPart: FormPart | null
      valueType: ValueType
      mode: FormMode
      maxLength?: number | null
      required?: boolean
      type: string
      inputMode: string | null
      autoComplete: string
      description: string
    }
    const cases: TextCase[] = [
      {
        formPart: 'password',
        valueType: 'STRING',
        mode: 'create',
        maxLength: 20,
        type: 'password',
        inputMode: null,
        autoComplete: 'new-password',
        description: '',
      },
      {
        formPart: 'password',
        valueType: 'STRING',
        mode: 'update',
        maxLength: 20,
        type: 'password',
        inputMode: null,
        autoComplete: 'new-password',
        description: '入れたときだけ変わります',
      },
      {
        formPart: 'date',
        valueType: 'DATE',
        mode: 'create',
        type: 'date',
        inputMode: null,
        autoComplete: 'off',
        description: '形: YYYY-MM-DD',
      },
      {
        formPart: 'number',
        valueType: 'INTEGER',
        mode: 'create',
        type: 'text',
        inputMode: 'numeric',
        autoComplete: 'off',
        description: '例: 1234',
      },
      {
        formPart: 'number',
        valueType: 'BIG_INTEGER',
        mode: 'create',
        type: 'text',
        inputMode: 'numeric',
        autoComplete: 'off',
        description: '例: 1234',
      },
      {
        formPart: 'number',
        valueType: 'DECIMAL',
        mode: 'update',
        type: 'text',
        inputMode: 'decimal',
        autoComplete: 'off',
        description: '例: 1234.56',
      },
      {
        formPart: 'text',
        valueType: 'BIG_INTEGER',
        mode: 'create',
        type: 'text',
        inputMode: 'numeric',
        autoComplete: 'off',
        description: '例: 1234',
      },
      {
        formPart: null,
        valueType: 'INTEGER',
        mode: 'create',
        type: 'text',
        inputMode: 'numeric',
        autoComplete: 'off',
        description: '例: 1234',
      },
      {
        formPart: 'text',
        valueType: 'STRING',
        mode: 'update',
        maxLength: 20,
        type: 'text',
        inputMode: null,
        autoComplete: 'off',
        description: '20 文字まで 空にすると空の文字列になります',
      },
      {
        formPart: 'text',
        valueType: 'STRING',
        mode: 'update',
        maxLength: 20,
        required: true,
        type: 'text',
        inputMode: null,
        autoComplete: 'off',
        description: '20 文字まで',
      },
      {
        formPart: 'text',
        valueType: 'STRING',
        mode: 'create',
        maxLength: null,
        type: 'text',
        inputMode: null,
        autoComplete: 'off',
        description: '10000 文字まで',
      },
      {
        formPart: 'text',
        valueType: 'STRING',
        mode: 'create',
        maxLength: 20_000,
        type: 'text',
        inputMode: null,
        autoComplete: 'off',
        description: '10000 文字まで',
      },
    ]

    it.each(cases)(
      'renders formPart=$formPart valueType=$valueType mode=$mode required=$required as type=$type',
      async (testCase) => {
        const onChange = vi.fn()
        const required = testCase.required === true
        renderInput({
          column: column({
            formPart: testCase.formPart,
            valueType: testCase.valueType,
            maxLength: testCase.maxLength ?? null,
            required,
          }),
          mode: testCase.mode,
          onChange,
        })
        const input = await screen.findByLabelText(required ? REQUIRED_LABEL : NAME)
        expect(input.tagName).toBe('INPUT')
        expect(input).toHaveAttribute('type', testCase.type)
        if (testCase.inputMode === null) {
          expect(input).not.toHaveAttribute('inputmode')
        } else {
          expect(input).toHaveAttribute('inputmode', testCase.inputMode)
        }
        expect(input).toHaveAttribute('autocomplete', testCase.autoComplete)
        expect(input).toHaveAccessibleDescription(testCase.description)
        if (required) {
          expect(input).toHaveAttribute('aria-required', 'true')
        } else {
          expect(input).not.toHaveAttribute('aria-required')
        }
      },
    )

    it.each([
      { formPart: 'password', valueType: 'STRING', typed: 'p@ss' },
      { formPart: 'number', valueType: 'INTEGER', typed: '42' },
      { formPart: 'number', valueType: 'DECIMAL', typed: '-12.5' },
      { formPart: 'date', valueType: 'DATE', typed: '2026-12-27' },
    ] as const)(
      'passes the typed text as is for formPart=$formPart valueType=$valueType',
      async ({ formPart, valueType, typed }) => {
        const user = userEvent.setup()
        const onChange = vi.fn()
        renderInput({ column: column({ formPart, valueType }), onChange })
        const input = await screen.findByLabelText(NAME)
        if (formPart === 'date') {
          // jsdom の type=date は1文字ずつの入力を受けないため、値をまとめて貼る
          await user.click(input)
          await user.paste(typed)
        } else {
          await user.type(input, typed)
        }
        await waitFor(() => expect(onChange).toHaveBeenLastCalledWith(typed))
        expect(input).toHaveValue(typed)
      },
    )

    it('calls onBlur and disables the input', async () => {
      const user = userEvent.setup()
      const onBlur = vi.fn()
      const { unmount } = renderInput({ column: column({ formPart: 'password' }), onBlur })
      await user.click(await screen.findByLabelText(NAME))
      await user.tab()
      expect(onBlur).toHaveBeenCalledTimes(1)
      unmount()

      renderInput({ column: column({ formPart: 'number', valueType: 'INTEGER' }), disabled: true })
      expect(await screen.findByLabelText(NAME)).toBeDisabled()
    })

    it('shows the error instead of the hints', async () => {
      renderInput({
        column: column({ formPart: 'number', valueType: 'DECIMAL' }),
        error: '数の形ではありません',
      })
      const input = await screen.findByLabelText(NAME)
      expect(screen.getByRole('alert')).toHaveTextContent('数の形ではありません')
      expect(input).toHaveAccessibleDescription('数の形ではありません')
      expect(screen.queryByText('例: 1234.56')).not.toBeInTheDocument()
    })
  })

  describe('boolean inputs', () => {
    it.each([
      { formPart: 'checkbox', role: 'checkbox' },
      { formPart: 'switch', role: 'switch' },
    ] as const)(
      'renders formPart=$formPart as role=$role and toggles between true and false',
      async ({ formPart, role }) => {
        const user = userEvent.setup()
        const onChange = vi.fn()
        renderInput({
          column: column({ formPart, valueType: 'BOOLEAN' }),
          value: 'true',
          onChange,
        })
        const input = await screen.findByRole(role)
        expect(input).toBeChecked()
        expect(input).not.toHaveAttribute('aria-required')
        expect(input).not.toHaveAccessibleDescription()
        await user.click(input)
        expect(onChange).toHaveBeenLastCalledWith('false')
        await waitFor(() => expect(input).not.toBeChecked())
        await user.click(input)
        expect(onChange).toHaveBeenLastCalledWith('true')
        await waitFor(() => expect(input).toBeChecked())
      },
    )

    it.each([
      { formPart: 'checkbox', role: 'checkbox' },
      { formPart: 'switch', role: 'switch' },
    ] as const)(
      'treats values other than true as unchecked and marks required for formPart=$formPart',
      async ({ formPart, role }) => {
        const user = userEvent.setup()
        const onBlur = vi.fn()
        renderInput({
          column: column({ formPart, valueType: 'BOOLEAN', required: true }),
          value: '',
          onBlur,
        })
        const input = await screen.findByRole(role)
        expect(input).not.toBeChecked()
        expect(input).toHaveAttribute('aria-required', 'true')
        await user.click(input)
        await user.tab()
        expect(onBlur).toHaveBeenCalledTimes(1)
      },
    )

    it('disables the switch', async () => {
      renderInput({
        column: column({ formPart: 'switch', valueType: 'BOOLEAN' }),
        disabled: true,
      })
      expect(await screen.findByRole('switch')).toBeDisabled()
    })
  })

  describe('choice inputs', () => {
    const choices = [
      { value: 'A', label: { ja: '甲', en: 'Alpha' } },
      { value: 'B', label: { ja: '', en: 'Beta' } },
      { value: 'C', label: { ja: '', en: '' } },
    ]

    it.each([
      { languages: ['ja-JP'], unselected: '（選ばない）', labels: ['甲', 'Beta', 'C'] },
      { languages: ['en-US'], unselected: '(not selected)', labels: ['Alpha', 'Beta', 'C'] },
    ])(
      'renders radio options with labels for $languages',
      async ({ languages, unselected, labels }) => {
        const user = userEvent.setup()
        const onChange = vi.fn()
        renderInput(
          { column: column({ formPart: 'radio', choices }), value: 'A', onChange },
          languages,
        )
        const radios = await screen.findAllByRole('radio')
        // 任意の項目は先頭に select と同じ「選ばない」を置き、選んだ後も空に戻せる
        expect(radios.map((radio) => radio.getAttribute('value'))).toEqual(['', 'A', 'B', 'C'])
        expect(radios[0]).toHaveAccessibleName(unselected)
        labels.forEach((label, i) => expect(radios[i + 1]).toHaveAccessibleName(label))
        expect(radios.every((radio) => radio.getAttribute('name') === 'tables-form-r3')).toBe(true)
        expect(radios[1]).toBeChecked()
        await user.click(radios[2])
        expect(onChange).toHaveBeenLastCalledWith('B')
        await waitFor(() => expect(radios[2]).toBeChecked())
        await user.click(radios[0])
        expect(onChange).toHaveBeenLastCalledWith('')
      },
    )

    it('names the radio group by the field label and marks it as required', async () => {
      renderInput({ column: column({ formPart: 'radio', choices, required: true }), value: '' })
      const group = await screen.findByRole('radiogroup', { name: REQUIRED_LABEL })
      expect(group).toHaveAttribute('aria-required', 'true')
      // 必須の項目には「未選択」を置かない
      expect(screen.getAllByRole('radio').map((radio) => radio.getAttribute('value'))).toEqual([
        'A',
        'B',
        'C',
      ])
      expect(screen.getAllByRole('radio').some((radio) => radio.matches(':checked'))).toBe(false)
    })

    it('does not mark an optional radio group as required', async () => {
      renderInput({ column: column({ formPart: 'radio', choices }), value: '' })
      const group = await screen.findByRole('radiogroup', { name: NAME })
      expect(group).not.toHaveAttribute('aria-required')
    })

    it('disables every radio', async () => {
      renderInput({ column: column({ formPart: 'radio', choices }), disabled: true })
      const radios = await screen.findAllByRole('radio')
      expect(radios.every((radio) => radio.matches(':disabled'))).toBe(true)
    })

    it.each([
      { required: false, value: '', options: ['', 'A', 'B', 'C'] },
      { required: false, value: 'A', options: ['', 'A', 'B', 'C'] },
      { required: true, value: '', options: ['', 'A', 'B', 'C'] },
      { required: true, value: 'A', options: ['A', 'B', 'C'] },
    ])(
      'renders select options for required=$required value="$value"',
      async ({ required, value, options }) => {
        renderInput({ column: column({ formPart: 'select', choices, required }), value })
        const select = await screen.findByRole('combobox', {
          name: required ? REQUIRED_LABEL : NAME,
        })
        const rendered = Array.from(select.querySelectorAll('option'))
        expect(rendered.map((option) => option.value)).toEqual(options)
        if (options[0] === '') {
          expect(rendered[0]).toHaveTextContent('（選ばない）')
        }
        expect(select).toHaveValue(value)
        expect(select).toHaveAttribute('autocomplete', 'off')
        if (required) {
          expect(select).toHaveAttribute('aria-required', 'true')
        } else {
          expect(select).not.toHaveAttribute('aria-required')
        }
      },
    )

    it('passes the selected value and drops the unselected option once a required value is chosen', async () => {
      const user = userEvent.setup()
      const onChange = vi.fn()
      renderInput({
        column: column({ formPart: 'select', choices, required: true }),
        value: '',
        onChange,
      })
      const select = await screen.findByRole('combobox', { name: REQUIRED_LABEL })
      await user.selectOptions(select, 'B')
      expect(onChange).toHaveBeenLastCalledWith('B')
      await waitFor(() => expect(select.querySelectorAll('option')).toHaveLength(3))
      expect(select).toHaveValue('B')
    })

    it.each(['select', 'radio'] as const)(
      'does not show the STRING max length hint on a %s',
      async (formPart) => {
        renderInput({ column: column({ formPart, choices, maxLength: 1 }), mode: 'update' })
        const control =
          formPart === 'select'
            ? await screen.findByRole('combobox')
            : (await screen.findAllByRole('radio'))[0]
        expect(control).toHaveAccessibleDescription('')
        expect(document.body).not.toHaveTextContent('1 文字まで')
      },
    )
  })

  describe('textarea', () => {
    it('passes multi-line text and shows the hints', async () => {
      const user = userEvent.setup()
      const onChange = vi.fn()
      renderInput({
        column: column({ formPart: 'textarea', maxLength: 200 }),
        mode: 'update',
        onChange,
      })
      const textarea = await screen.findByRole('textbox', { name: NAME })
      expect(textarea.tagName).toBe('TEXTAREA')
      expect(textarea).toHaveAttribute('rows', '4')
      expect(textarea).toHaveAccessibleDescription('200 文字まで 空にすると空の文字列になります')
      await user.type(textarea, 'a{Enter}b')
      await waitFor(() => expect(onChange).toHaveBeenLastCalledWith('a\nb'))
    })
  })
})
