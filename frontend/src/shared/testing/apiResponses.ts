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
// テストの補助: API の応答と失敗の値の見本（テストからだけ使う。画面からは読み込まない）。
// - jsonResponse・noContent・problemResponse: fetch の差し替えが返す Response。
// - apiError: ApiClient が投げる失敗の値（Problem Details を数えない property の problem に持つ）。
// Problem Details の detail と title には目印（DETAIL_MARKER）を入れ、画面に出ないことを確かめる。
import type { ApiError } from '../api-client/apiError'

/** 応答の detail・title に入れる目印（画面に出てはいけない） */
export const DETAIL_MARKER = 'server-detail-marker'

/** JSON の応答 */
export function jsonResponse(status: number, body: unknown): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

/** 本文の無い 204 */
export function noContent(): Response {
  return new Response(null, { status: 204 })
}

/** problem+json の応答（本文は目印を入れずにそのまま置く。文字はそのまま、ほかは JSON にする） */
export function problemJsonResponse(body: unknown, status: number): Response {
  return new Response(typeof body === 'string' ? body : JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/problem+json' },
  })
}

/** Problem Details の応答（detail・title に目印を入れる。extra は後から重ねる） */
export function problemResponse(
  status: number,
  code?: string,
  extra: Readonly<Record<string, unknown>> = {},
): Response {
  return new Response(
    JSON.stringify({ status, code, detail: DETAIL_MARKER, title: DETAIL_MARKER, ...extra }),
    { status, headers: { 'Content-Type': 'application/problem+json' } },
  )
}

/** 失敗の値（problem の detail・title に目印を入れる。extra は problem に重ねる） */
export function apiError(
  status: number,
  code?: string,
  extra: Readonly<Record<string, unknown>> = {},
): ApiError {
  const error: ApiError =
    code !== undefined ? { kind: 'response', status, code } : { kind: 'response', status }
  Object.defineProperty(error, 'problem', {
    value: { status, code, detail: DETAIL_MARKER, title: DETAIL_MARKER, ...extra },
    enumerable: false,
  })
  return error
}
