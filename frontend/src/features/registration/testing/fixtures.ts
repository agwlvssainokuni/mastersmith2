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
// 登録の完了の画面のテストの値と、fetch の差し替えの組み立て（テストからだけ使う。unit-test-instructions.md の 5節・6節）。
// メールアドレスは予約されたドメイン（example.test）の下の値だけ、トークンは見分けやすい低いエントロピーの値を使う。
import type { VerifiedInvitation } from '../registrationApi'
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

/** テストのトークン（見分けやすい低いエントロピーの値。どの招待にも当たらない） */
export const TEST_TOKEN = 'registration-test-token-value'

/** 確かめの 200 の見本（言語 ja の招待） */
export const VERIFIED_JA: VerifiedInvitation = {
  email: 'registration-leak-check@example.test',
  language: 'ja',
}

/** 確かめの 200 の見本（言語 en の招待） */
export const VERIFIED_EN: VerifiedInvitation = {
  email: 'registration-leak-check@example.test',
  language: 'en',
}
