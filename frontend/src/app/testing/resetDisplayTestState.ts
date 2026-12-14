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
// テストの補助: 表示の設定まわりの状態を初めに戻す（テストからだけ使う。画面からは読み込まない）。
// 共通の準備（vitest.setup.ts）が jsdom の環境のテストの後ごとに呼ぶ。テストの前に初めに戻したいときは、テストから呼んでもよい。
// 描画の補助（renderWithProviders.tsx）は make-you-chic-ui などを読むため、共通の準備から軽く読めるよう別のファイルに置く。
import { resetApiClient } from '../../shared/api-client/apiClient'
import { resetAppearanceLoad } from '../display-settings/appearanceLoad'
import { resetDisplaySettings } from '../display-settings/displaySettingsStore'
import { resetLoginHandoff } from '../login-handoff/loginHandoff'

/**
 * 表示の設定まわりのモジュールの状態とブラウザの保存・<html> の属性を初めに戻す
 * （表示の設定の置き場・受け渡し・見た目の設定の約束・ApiClient の登録）。
 */
export function resetDisplayTestState(): void {
  resetDisplaySettings()
  resetLoginHandoff()
  resetAppearanceLoad()
  resetApiClient()
  localStorage.clear()
  sessionStorage.clear()
  const html = document.documentElement
  for (const name of ['data-theme', 'data-font-size', 'data-brand', 'data-font-family']) {
    html.removeAttribute(name)
  }
  html.removeAttribute('lang')
}
