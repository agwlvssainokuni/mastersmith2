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
// @vitest-environment node
//
//
// 入力の起点の作り直しの判定（reconcileForm）のテスト。開く・そのまま・定義の変更での作り直し（F6・D35・D12）を確かめる。
import { describe, expect, it } from 'vitest'
import type { TableDefinition } from './businessDataTypes'
import { definitionKeyOf, reconcileForm, type FormState } from './reconcileForm'
import { SAMPLE_DEFINITION_ID, wireColumn } from './testing/businessDataSamples'
import { wireBlocked, wireReference } from './testing/referenceSamples'
import { sampleDefinition } from './testing/sampleDefinition'

const EDITABLE = { editableOnCreate: true, editableOnUpdate: true, formPart: 'text' }

/** 入力の欄 code・name と、時点の型の欄 at を持つ定義 */
function definitionOf(
  overrides: { name?: Record<string, unknown>; dslHash?: string } = {},
): TableDefinition {
  const columns = [
    wireColumn('code', EDITABLE),
    wireColumn('name', { ...EDITABLE, ...overrides.name }),
    wireColumn('at', { ...EDITABLE, valueType: 'DATETIME_TZ' }),
  ]
  return sampleDefinition({
    definitionId: { ...SAMPLE_DEFINITION_ID, dslHash: overrides.dslHash ?? 'hash-1' },
    listColumns: columns,
    detailColumns: columns,
  })
}

const ROW_VALUES = { code: 'A-1', name: '見本の品', at: '2026-01-01T00:00:00Z' }

function openForm(definition: TableDefinition, timeZone: string | null): FormState {
  const result = reconcileForm(null, {
    definition,
    mode: 'update',
    rowValues: ROW_VALUES,
    truncated: [],
    timeZone,
  })
  if (result.kind !== 'open') {
    throw new Error('the form did not open')
  }
  return result.form
}

describe('reconcileForm', () => {
  it('opens the form from the row values and fixes the time zone', () => {
    const definition = definitionOf()
    const result = reconcileForm(null, {
      definition,
      mode: 'update',
      rowValues: ROW_VALUES,
      truncated: [],
      timeZone: 'Asia/Tokyo',
    })
    expect(result.kind).toBe('open')
    if (result.kind !== 'open') {
      return
    }
    expect(result.form.definitionKey).toBe(definitionKeyOf(definition))
    expect(result.form.initial.code).toBe('A-1')
    expect(result.form.initial.name).toBe('見本の品')
    expect(result.form.initial.at).not.toBe('')
    expect(result.form.current).toBe(result.form.initial)
    expect(result.form.version).toBe(0)
    expect(result.form.timeZone).toBe('Asia/Tokyo')
    expect(result.form.overlapChoices).toEqual({})
    expect(result.form.checks).toEqual({})
  })

  it('opens an empty create form without row values', () => {
    const result = reconcileForm(null, {
      definition: definitionOf(),
      mode: 'create',
      rowValues: {},
      truncated: [],
      timeZone: null,
    })
    expect(result.kind).toBe('open')
    if (result.kind === 'open') {
      expect(result.form.initial).toEqual({ code: '', name: '', at: '' })
      expect(result.form.timeZone).toBeNull()
    }
  })

  it('keeps the form while the definition is the same', () => {
    const definition = definitionOf()
    const form = openForm(definition, 'Asia/Tokyo')
    const result = reconcileForm(
      { ...form, current: { ...form.current, name: '変えた名前' }, version: 3 },
      { definition, mode: 'update', rowValues: ROW_VALUES, truncated: [], timeZone: 'UTC' },
    )
    expect(result).toEqual({ kind: 'keep' })
  })

  it('rebases on a changed definition, keeps still editable inputs and clears the notice', () => {
    const form = openForm(definitionOf(), 'Asia/Tokyo')
    const edited: FormState = {
      ...form,
      current: { ...form.current, code: 'B-2' },
      version: 2,
      overlapChoices: { at: 'earlier' },
      checks: { at: { kind: 'invalid' } },
    }
    const changed = definitionOf({ dslHash: 'hash-2' })
    const result = reconcileForm(edited, {
      definition: changed,
      mode: 'update',
      rowValues: ROW_VALUES,
      truncated: [],
      timeZone: 'UTC',
    })
    expect(result.kind).toBe('rebase')
    if (result.kind !== 'rebase') {
      return
    }
    expect(result.form.definitionKey).toBe(definitionKeyOf(changed))
    expect(result.form.current.code).toBe('B-2')
    expect(result.form.initial.code).toBe('A-1')
    expect(result.form.version).toBe(3)
    // 開いたときに固定したタイムゾーンを使い続ける（D12）
    expect(result.form.timeZone).toBe('Asia/Tokyo')
    expect(result.form.overlapChoices).toBe(edited.overlapChoices)
    expect(result.form.checks).toEqual({})
    expect(result.notice).toBeNull()
  })

  it('fixes the current time zone when a form without one gains a time column', () => {
    const form = openForm(definitionOf(), null)
    const result = reconcileForm(form, {
      definition: definitionOf({ dslHash: 'hash-2' }),
      mode: 'update',
      rowValues: ROW_VALUES,
      truncated: [],
      timeZone: 'UTC',
    })
    expect(result.kind === 'rebase' && result.form.timeZone).toBe('UTC')
  })

  it('discards changes of columns that are no longer editable and notifies', () => {
    const form = openForm(definitionOf(), 'Asia/Tokyo')
    const edited: FormState = { ...form, current: { ...form.current, name: '変えた名前' } }
    const result = reconcileForm(edited, {
      definition: definitionOf({ dslHash: 'hash-2', name: { editableOnUpdate: false } }),
      mode: 'update',
      rowValues: ROW_VALUES,
      truncated: [],
      timeZone: 'Asia/Tokyo',
    })
    expect(result.kind).toBe('rebase')
    if (result.kind !== 'rebase') {
      return
    }
    expect(Object.hasOwn(result.form.current, 'name')).toBe(false)
    expect(result.notice).toEqual({
      keys: ['tables.form.definitionChangedDiscard'],
      backToList: false,
    })
  })

  it('does not notify when a dropped column was not changed', () => {
    const form = openForm(definitionOf(), 'Asia/Tokyo')
    const result = reconcileForm(form, {
      definition: definitionOf({ dslHash: 'hash-2', name: { editableOnUpdate: false } }),
      mode: 'update',
      rowValues: ROW_VALUES,
      truncated: [],
      timeZone: 'Asia/Tokyo',
    })
    expect(result.kind === 'rebase' && result.notice).toBeNull()
  })

  it('discards inputs of reference columns that became locked (D35)', () => {
    const form = openForm(
      definitionOf({ name: { formPart: 'select', reference: wireReference() } }),
      null,
    )
    const edited: FormState = { ...form, current: { ...form.current, name: 'C-9' } }
    const result = reconcileForm(edited, {
      definition: definitionOf({
        dslHash: 'hash-2',
        name: { formPart: 'select', reference: wireBlocked('REFERENCE', 'TOO_MANY') },
      }),
      mode: 'update',
      rowValues: ROW_VALUES,
      truncated: [],
      timeZone: null,
    })
    expect(result.kind).toBe('rebase')
    if (result.kind !== 'rebase') {
      return
    }
    expect(result.form.current.name).toBe(result.form.initial.name)
    expect(result.notice?.keys).toEqual(['tables.form.definitionChangedDiscard'])
  })
})
