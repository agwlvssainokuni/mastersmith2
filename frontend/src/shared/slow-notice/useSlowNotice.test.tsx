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
// 送信の待ちの案内と、送信中の2回目の呼び出しを捨てる口のテスト（Intent 261004-role-menu の U6 の L5、NFR2.10）。
// groupadmin・roleadmin・roletransfer の複製にあった3つのテストを、共有のフックのテスト1つにまとめた（Intent
// 261015-deps-ui-carryover の FR6.1・FR6.2。観点は前の Build and Test の Q3 C、role-admin-ui の R-02 のまま）。
// 時計は Vitest の偽の時計で進め、実時刻と sleep に頼らない。5 秒の案内・送信中の2回目を捨てる・失敗の後に次を受け付けることは、
// 画面のテスト（UserAdminPage.test.tsx）に任せた（3巡目 層の重なりで、ここから消した）。ここには外した後の確かめだけが残る。
import { act, renderHook } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { SLOW_NOTICE_MS, useSlowNotice } from './useSlowNotice'
import { deferred } from '../testing/deferred'

describe('useSlowNotice', () => {
  beforeEach(() => {
    vi.useFakeTimers()
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('does not update the state after unmount, and advancing the clock calls nothing', () => {
    const { result, unmount } = renderHook(() => useSlowNotice())
    const answer = deferred<void>()
    const task = vi.fn(() => answer.promise)
    act(() => {
      void result.current.run(task)
    })
    unmount()
    expect(() => {
      vi.advanceTimersByTime(SLOW_NOTICE_MS * 3)
    }).not.toThrow()
    expect(task).toHaveBeenCalledTimes(1)
    expect(vi.getTimerCount()).toBe(0)
  })
})
