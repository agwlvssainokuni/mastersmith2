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
// 行の書き込みの送信のテスト（Intent 261016-business-data-views の U3 の L7、計画 Step 33、D23）。
// useRowWrite は送信を useSlowNotice の run に任せるだけのため、二度押しを捨てることと 5 秒の遅い知らせは
// src/shared/slow-notice/useSlowNotice.test.tsx で確かめる。ここでは、作成・更新・削除を API の関数へ引数のまま渡す配線を見る。
import { act, renderHook } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { useRowWrite, type RowWriteApi } from './useRowWrite'

const REF = { schemaName: 'shop', tableName: 'item' }
const ID = { dslHash: 'h', workRoleId: 1 }

describe('useRowWrite', () => {
  it('passes the create, update and delete arguments', async () => {
    const seen: unknown[] = []
    const api: RowWriteApi = {
      createRow: (...args) => {
        seen.push(['create', ...args])
        return Promise.resolve({ kind: 'saved', key: null })
      },
      updateRow: (...args) => {
        seen.push(['update', ...args])
        return Promise.resolve({ kind: 'saved', key: null })
      },
      deleteRow: (...args) => {
        seen.push(['delete', ...args])
        return Promise.resolve({ kind: 'saved', key: null })
      },
    }
    const { result } = renderHook(() => useRowWrite(REF, api))
    await act(async () => {
      await result.current.create(ID, { code: 'K' })
    })
    await act(async () => {
      await result.current.update(ID, { code: 'K' }, { name: '' })
    })
    await act(async () => {
      await result.current.remove(ID, { code: 'K' })
    })
    expect(seen).toEqual([
      ['create', REF, ID, { code: 'K' }],
      ['update', REF, ID, { code: 'K' }, { name: '' }],
      ['delete', REF, ID, { code: 'K' }],
    ])
  })
})
