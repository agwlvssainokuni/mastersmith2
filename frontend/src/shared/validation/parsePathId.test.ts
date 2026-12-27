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
import { parsePathId } from './parsePathId'

describe('parsePathId', () => {
  it.each([
    ['1', 1],
    ['120', 120],
    ['9007199254740991', Number.MAX_SAFE_INTEGER],
  ])('reads %s', (text, id) => {
    expect(parsePathId(text)).toBe(id)
  })

  it.each([undefined, '', '0', '01', '-1', '+1', '1.0', '1e3', ' 1', 'abc', '9007199254740992'])(
    'does not read %j',
    (text) => {
      expect(parsePathId(text)).toBeUndefined()
    },
  )
})
