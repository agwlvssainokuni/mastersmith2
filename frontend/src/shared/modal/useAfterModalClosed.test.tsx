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
// Modal が閉じ終わった後に処理を始める口を画面の部品の寿命に結ぶフックのテスト（G1、2巡目 段2）。背景の inert は
// make-you-chic-ui の ModalStackProvider と同じく body の直下の要素に付け外しして作る。すぐに始める・待ち直すと前の待ちを
// やめる・画面を離れたら待ちをやめる、を確かめる（待ちそのものの決まりは afterModalClosed.test.ts が確かめる）。
import { renderHook } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { useAfterModalClosed } from './useAfterModalClosed'

const created: HTMLElement[] = []

function inertBackground(): HTMLElement {
  const element = document.createElement('div')
  element.setAttribute('inert', '')
  document.body.appendChild(element)
  created.push(element)
  return element
}

afterEach(() => {
  for (const element of created.splice(0)) {
    element.remove()
  }
})

describe('useAfterModalClosed', () => {
  it('runs the action at once when no background element is inert, and returns the same function', () => {
    const { result, rerender } = renderHook(() => useAfterModalClosed())
    const first = result.current
    const action = vi.fn()
    first(action)
    expect(action).toHaveBeenCalledTimes(1)
    rerender()
    expect(result.current).toBe(first)
  })

  it('waits for the background, and a second request cancels the first one', async () => {
    const background = inertBackground()
    const { result } = renderHook(() => useAfterModalClosed())
    const first = vi.fn()
    const second = vi.fn()
    result.current(first)
    result.current(second)
    expect(second).not.toHaveBeenCalled()
    background.removeAttribute('inert')
    await vi.waitFor(() => expect(second).toHaveBeenCalledTimes(1))
    expect(first).not.toHaveBeenCalled()
  })

  it('does not run the action after the component is unmounted', async () => {
    const background = inertBackground()
    const { result, unmount } = renderHook(() => useAfterModalClosed())
    const action = vi.fn()
    result.current(action)
    unmount()
    background.removeAttribute('inert')
    await Promise.resolve()
    await Promise.resolve()
    expect(action).not.toHaveBeenCalled()
  })
})
