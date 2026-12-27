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
// 画面を開いたら読む効果。読み込みの関数は始めに状態を更新しうるため、効果の中で同期に呼ばず、マイクロタスクで始める。
// 始める前に後始末が来たら（画面を離れた・load が変わった）取りやめる。始めた後の古い答えを捨てるのは、読み込みの側
// （latestLoad の世代など）が受け持つ。
import { useEffect } from 'react'

/** 開いたときと load が変わったときに、load を1回呼ぶ。load は useCallback で安定させて渡す */
export function useLoadOnOpen(load: () => Promise<unknown>): void {
  useEffect(() => {
    let active = true
    queueMicrotask(() => {
      if (active) {
        void load()
      }
    })
    return () => {
      active = false
    }
  }, [load])
}
