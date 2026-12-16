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
// Modal が閉じ終わった後に処理を始める口を、画面の部品の寿命に結ぶフック（Intent 261003-user-admin-followup の G1）。
// 返す関数は runAfterModalClosed（afterModalClosed.ts）で待ち、前に頼んだ待ちが残っていればやめてから待ち直す。
// 画面を離れたら待ちをやめ、離れた後は処理を始めない。groupadmin・roleadmin・invitation と共通の一覧
// （named-admin）の4つのフックが同じ参照と後片付けを写していたものを、2巡目 段2 でまとめた。
import { useCallback, useEffect, useRef } from 'react'
import { runAfterModalClosed } from './afterModalClosed'

/**
 * Modal が閉じ終わった後（背景の inert が外れ、フォーカスの戻しが済んだ後）に処理を始める関数を返す。
 * 返す関数は、表示を閉じる状態の更新と同じ時点で呼ぶ。描画ごとに同じ関数を返す。
 */
export function useAfterModalClosed(): (action: () => void) => void {
  const mounted = useRef(true)
  /** 閉じ終わるのを待っている処理をやめる関数（待っていなければ null） */
  const cancel = useRef<(() => void) | null>(null)

  useEffect(() => {
    mounted.current = true
    return () => {
      mounted.current = false
      cancel.current?.()
      cancel.current = null
    }
  }, [])

  return useCallback((action: () => void): void => {
    cancel.current?.()
    cancel.current = runAfterModalClosed(() => {
      cancel.current = null
      if (mounted.current) {
        action()
      }
    })
  }, [])
}
