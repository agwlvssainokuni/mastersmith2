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
// カラムごとの部品の選び分けのテスト（Intent 261029-reference-lookup-cleanup の U3、D5、X-4）。選び分けの表を1件ずつ描く。
import { screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { axe } from 'vitest-axe'
import { renderReference } from '../testing/renderReference'
import { referenceColumn as column } from '../testing/referenceSamples'
import { ReferenceColumnField, type ReferenceColumnFieldProps } from './ReferenceColumnField'

function renderColumn(overrides: Partial<ReferenceColumnFieldProps> = {}) {
  const props: ReferenceColumnFieldProps = {
    column: column(),
    index: 5,
    name: '顧客',
    mode: 'create',
    truncated: [],
    table: { schemaName: 'shop', tableName: 'order' },
    value: '',
    initialValue: 'C001',
    error: undefined,
    disabled: false,
    lookupLabel: null,
    lookupLabelLoading: false,
    onChange: vi.fn(),
    onBlur: vi.fn(),
    renderPlain: () => <p>既存の入力</p>,
    renderLocked: () => <p>既存の読み取り</p>,
    timeZone: { status: 'ready', timeZone: 'Asia/Tokyo' },
    now: '2026-07-01T00:00:00Z',
    ...overrides,
  }
  return renderReference(<ReferenceColumnField {...props} />)
}

describe('ReferenceColumnField', () => {
  it('renders nothing for a column that cannot be entered on the create screen', () => {
    const view = renderColumn({ column: column({ editableOnCreate: false }) })
    expect(view.container.querySelector('[data-testid="tables-form-field-c5"]')).toBeNull()
    expect(screen.queryByText('既存の読み取り')).toBeNull()
  })

  it('has no accessibility violations', async () => {
    const view = renderColumn()
    await screen.findByRole('combobox')
    expect(await axe(view.container)).toHaveNoViolations()
  })
})
