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
// 業務データの画面の文言のテスト（Intent 261016-business-data-views の U3、frontend-components.md の 5節、U3-NFR6.3）。
import { describe, expect, it } from 'vitest'
import { tablesMessages } from './messages'
import {
  DATE_TIME_ERROR_REASONS,
  FIELD_ERROR_REASONS,
  fieldErrorMessageKey,
  readProblemMessageKey,
  type ReadProblemKind,
} from './problemMessage'

const KINDS: ReadProblemKind[] = [
  'forbidden',
  'table-not-found',
  'row-not-found',
  'dsl-not-applied',
  'unavailable',
  'mismatch',
  'not-unique',
  'payload-too-large',
  'bad-request',
  'unknown-client',
  'unknown-server',
  'network',
]

describe('tablesMessages', () => {
  it('has the same keys in Japanese and English without the removed placeholder text', () => {
    expect(Object.keys(tablesMessages.ja).sort()).toEqual(Object.keys(tablesMessages.en).sort())
    expect(tablesMessages.ja).not.toHaveProperty('tables.preparing')
    // 差し込みの名前が ja と en で同じ（2巡目 段3 で、部品ごとの英語の確かめが見ていた差し込みを、すべての鍵に広げた）
    const names = (value: string | undefined) => (value?.match(/\{\{\w+\}\}/g) ?? []).sort()
    for (const [key, text] of Object.entries(tablesMessages.ja)) {
      expect(text.trim(), key).not.toBe('')
      expect(tablesMessages.en[key]?.trim(), key).not.toBe('')
      expect(names(tablesMessages.en[key]), key).toEqual(names(text))
    }
  })

  it('has a text for every problem kind and every field error reason', () => {
    for (const kind of KINDS) {
      expect(tablesMessages.ja).toHaveProperty([readProblemMessageKey(kind)])
    }
    for (const reason of FIELD_ERROR_REASONS) {
      expect(tablesMessages.ja).toHaveProperty([`tables.error.${reason}`])
    }
  })

  it('has the date and time error texts and no longer has the UTC hint', () => {
    for (const reason of DATE_TIME_ERROR_REASONS) {
      expect(fieldErrorMessageKey(reason)).toBe(`tables.error.${reason}`)
      expect(tablesMessages.ja).toHaveProperty([`tables.error.${reason}`])
    }
    expect(tablesMessages.ja['tables.error.DATE_TIME_GAP']).toContain('{{zone}}')
    expect(tablesMessages.ja).not.toHaveProperty(['tables.form.utc'])
  })
})
