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
import { renderHook } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { useLoadOnOpen } from './useLoadOnOpen'

const loader = () => vi.fn(() => Promise.resolve())

describe('useLoadOnOpen', () => {
  it('loads once in a microtask after opening, and not again on a re-render', async () => {
    const load = loader()
    const { rerender } = renderHook(() => useLoadOnOpen(load))
    expect(load).not.toHaveBeenCalled()
    await Promise.resolve()
    expect(load).toHaveBeenCalledTimes(1)
    rerender()
    await Promise.resolve()
    expect(load).toHaveBeenCalledTimes(1)
  })

  it('does not load when the screen closes before the microtask runs', async () => {
    const load = loader()
    const { unmount } = renderHook(() => useLoadOnOpen(load))
    unmount()
    await Promise.resolve()
    expect(load).not.toHaveBeenCalled()
  })

  it('loads with only the last function when it changes before the microtask runs', async () => {
    const first = loader()
    const second = loader()
    const { rerender } = renderHook(({ load }) => useLoadOnOpen(load), {
      initialProps: { load: first },
    })
    rerender({ load: second })
    await Promise.resolve()
    expect(first).not.toHaveBeenCalled()
    expect(second).toHaveBeenCalledTimes(1)
  })
})
