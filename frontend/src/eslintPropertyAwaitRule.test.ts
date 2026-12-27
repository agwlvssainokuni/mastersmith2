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
// fast-check 5 の fc.assert（と assertPropertyRedacted）を待たずに捨てる書き方を止める決まり（eslint.config.js の
// no-restricted-syntax）を、本物の設定で確かめる。
import { join, resolve } from 'node:path'
import { ESLint } from 'eslint'
import { beforeAll, describe, expect, it } from 'vitest'

const FRONTEND_DIR = resolve(import.meta.dirname, '..')

let eslint: ESLint

beforeAll(async () => {
  eslint = new ESLint({ cwd: FRONTEND_DIR })
  // 設定とプラグインの初回の読み込みを、各テストの時間の上限の外で済ませる（eslintTimeZoneRule.test.ts と同じ）。
  await eslint.lintText('', { filePath: join(FRONTEND_DIR, 'src/features/x/Warmup.test.ts') })
}, 60_000)

async function syntaxErrors(code: string) {
  const [result] = await eslint.lintText(code, {
    filePath: join(FRONTEND_DIR, 'src/features/x/Sample.test.ts'),
  })
  return result.messages.filter((message) => message.ruleId === 'no-restricted-syntax')
}

describe('property await rule', () => {
  it.each([
    ['a bare fc.assert', 'fc.assert(p)'],
    ['a bare assertPropertyRedacted', 'assertPropertyRedacted(p)'],
    ['a bare fc.assert in a test body', "it('x', () => { fc.assert(p) })"],
  ])('rejects %s', async (_label, code) => {
    expect(await syntaxErrors(code)).toHaveLength(1)
  })

  it.each([
    ['an awaited fc.assert', "it('x', async () => { await fc.assert(p) })"],
    ['a returned fc.assert', "it('x', () => { return fc.assert(p) })"],
    ['fc.assert as an arrow body', "it('x', () => fc.assert(p))"],
    ['an awaited assertPropertyRedacted', 'await assertPropertyRedacted(p)'],
  ])('allows %s', async (_label, code) => {
    expect(await syntaxErrors(code)).toEqual([])
  })
})
