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
import { describe, expect, it } from 'vitest'
import type { ValueType } from './businessDataTypes'
import { validateValue } from './formValidation'
import { EMPTY_SEARCH_INPUT, isReadableAs, validateSearchInputs } from './searchConditions'
import { editableColumn as column, searchField as field } from './testing/sampleDefinition'
import { traitsOf } from './valueTypeTraits'

// 送る値の読める形は、サーバー（ColumnValueCodec の read）と同じ1組。フォームと検索で同じ答えになることを確かめる。
const WIRE_FORMS: readonly (readonly [ValueType, string, boolean])[] = [
  ['INTEGER', '+12', true],
  ['INTEGER', '1.5', false],
  ['DECIMAL', '1.', true],
  ['DECIMAL', '.5', true],
  ['DECIMAL', '-.5', true],
  ['DECIMAL', '.', false],
  ['DECIMAL', '1e3', false],
  ['DATETIME', '2026-10-18T09:30:00.123456789', true],
  ['DATETIME', '2026-10-18 09:30', false],
  ['DATETIME', '2026-10-18T09:30+09:00', false],
  ['DATETIME', '2026-10-18T09:30:00.1234567890', false],
  ['DATETIME_TZ', '2026-10-18T09:30Z', true],
  ['DATETIME_TZ', '2026-10-18T09:30:00+09:00', true],
  ['DATETIME_TZ', '2026-10-18 09:30:00+09:00', false],
  ['TIME', '09:30:00.5', true],
  ['TIME', '09:30Z', false],
  ['TIME_TZ', '09:30:00-05:00', true],
  ['TIME_TZ', '09:30z', true],
]

describe('valueTypeTraits wire forms', () => {
  it.each(WIRE_FORMS)('reads %s %j as %s in the form and in the search', (valueType, text, ok) => {
    expect(traitsOf(valueType).wirePattern?.test(text)).toBe(ok)
    expect(isReadableAs(valueType, text)).toBe(ok)
    expect(validateValue(column('c', { valueType }), text)).toBe(ok ? undefined : 'INVALID_VALUE')
  })

  it('orders decimal ranges written without an integer or fraction part', () => {
    const price = field('price', { operator: 'RANGE', valueType: 'DECIMAL' })
    const check = (from: string, to: string) =>
      validateSearchInputs([price], { price: { ...EMPTY_SEARCH_INPUT, from, to } }, 'Asia/Tokyo')
    expect(check('.7', '0.6')).toEqual({ price: 'RANGE_REVERSED' })
    expect(check('.5', '1.')).toEqual({})
    expect(check('-.5', '-0.6')).toEqual({ price: 'RANGE_REVERSED' })
  })
})
