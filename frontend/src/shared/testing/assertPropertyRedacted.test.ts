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
import * as fc from 'fast-check'
import { describe, expect, it } from 'vitest'
import { assertPropertyRedacted } from './assertPropertyRedacted'

const SECRET_LIKE = 'eyJ' + 'hdrRedacted'

describe('assertPropertyRedacted', () => {
  it('resolves when the property holds', async () => {
    await expect(
      assertPropertyRedacted(fc.property(fc.nat(), (n) => n >= 0)),
    ).resolves.toBeUndefined()
  })

  it('rejects with the seed, path and runs only, without the counterexample', async () => {
    const failure = assertPropertyRedacted(
      fc.property(fc.constant(SECRET_LIKE), (value) => value.length === 0),
      { seed: 42 },
    )
    await expect(failure).rejects.toThrow(/^property failed: seed=42 path=\S* runs=\d+$/)
    await expect(failure).rejects.not.toThrow(SECRET_LIKE)
  })
})
