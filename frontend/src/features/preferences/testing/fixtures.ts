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
// プリファレンスとパスワードの変更の画面のテストの値と、fetch の差し替えの組み立て（テストからだけ使う。
// unit-test-instructions.md の 5節・6節）。メールアドレスは予約されたドメイン（example.test）の下の値、氏名は架空の値だけを使う。
// 応答の見本と偽のサーバーは共通の部品（src/shared/testing/）を使う。
import type { Preferences } from '../preferencesApi'
import { jsonResponse, problemResponse } from '../../../shared/testing/apiResponses'
// 応答の見本と偽のサーバーは共通の部品を使う（読み込み元を変えずに済むよう、ここから出し直す）
export {
  DETAIL_MARKER,
  jsonResponse,
  noContent,
  problemResponse,
} from '../../../shared/testing/apiResponses'
export {
  installFakeServer,
  type FakeAnswer,
  type FakeServer,
  type RecordedRequest,
} from '../../../shared/testing/fakeFetch'
// 解決を手で決める約束は共通の部品を使う（読み込み元を変えずに済むよう、ここから出し直す）
export { deferred, type Deferred } from '../../../shared/testing/deferred'

/** 初期値の形の利用者（氏名はメールアドレス、ja・system・md。AC4.1.10） */
export const INITIAL_PREFERENCES: Preferences = {
  displayName: 'preferences-leak-check@example.test',
  language: 'ja',
  theme: 'system',
  fontSize: 'md',
  displayTimeZone: null,
}

/** 名前を付けた利用者の見本 */
export const NAMED_PREFERENCES: Preferences = {
  displayName: '検査 太郎',
  language: 'ja',
  theme: 'light',
  fontSize: 'md',
  displayTimeZone: null,
}

/** トークンの更新（ログイン状態の復元）の API のパス */
export const REFRESH_PATH = '/api/auth/session/refresh'

/** ログアウトの API のパス */
export const LOGOUT_PATH = '/api/auth/session/logout'

/** 400 VALIDATION_FAILED と項目ごとの誤り */
export function validationFailed(fieldErrors?: unknown): Response {
  return problemResponse(400, 'VALIDATION_FAILED', fieldErrors === undefined ? {} : { fieldErrors })
}

/** トークンの更新の成功の応答（ログインした利用者と、その表示の設定。契約 C3） */
export function sessionResponse(prefs: Preferences, admin = false): Response {
  return jsonResponse(200, {
    accessToken: 'access-token-marker',
    expiresAt: '2099-01-01T00:00:00Z',
    user: { email: 'preferences-leak-check@example.test', admin, ...prefs },
  })
}
