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
// テストの補助: fetch の差し替え（テストからだけ使う。画面からは読み込まない）。
// - installApiFetchMock: ApiClient を初めに戻し、fetch を vi.fn に差し替え、ログイン中（アクセストークンあり・
//   更新は失敗）の認証の手段を登録する。API の関数のテストの準備に使う。
// - installFakeServer: パス（とメソッド）ごとに決めた答えを返す偽のサーバー。画面のテストに使う。
// 差し替えた fetch は、共通の準備（vitest.setup.ts）の後片付けの vi.unstubAllGlobals で戻る。
import { vi, type Mock } from 'vitest'
import { registerAuthHandlers, resetApiClient } from '../api-client/apiClient'
import { problemResponse } from './apiResponses'

/** fetch の差し替え */
export type FetchMock = Mock<(input: RequestInfo | URL, init?: RequestInit) => Promise<Response>>

/** ApiClient を初めに戻し、fetch を差し替えて、ログイン中の認証の手段を登録する。 */
export function installApiFetchMock(): FetchMock {
  resetApiClient()
  const fetchMock: FetchMock = vi.fn()
  vi.stubGlobal('fetch', fetchMock)
  registerAuthHandlers({
    getAccessToken: () => 'access-token',
    refresh: () => Promise.resolve(false),
    onUnauthenticated: () => {},
  })
  return fetchMock
}

/** 送った要求の記録 */
export interface RecordedRequest {
  path: string
  method: string
  headers: Headers
  /** JSON として読めた本文（読めなければ undefined） */
  body: unknown
}

/** 1つの要求への答え（Error は通信の失敗として拒否する） */
export type FakeAnswer = Response | Error | Promise<Response>

/** 偽のサーバー */
export interface FakeServer {
  /** 送られた要求（送った順） */
  requests: RecordedRequest[]
  /** パスとメソッドごとの要求（メソッドを省くとパスだけで選ぶ） */
  requestsTo: (path: string, method?: string) => RecordedRequest[]
  /** パス（とメソッド）への次の答えを足す（最後の1つは繰り返し使う） */
  answer: (key: string, ...answers: FakeAnswer[]) => void
}

function readBody(init: RequestInit | undefined): unknown {
  if (typeof init?.body !== 'string') {
    return undefined
  }
  try {
    return JSON.parse(init.body) as unknown
  } catch {
    return undefined
  }
}

/**
 * fetch を差し替え、`"<METHOD> <path>"` か `"<path>"` ごとに決めた答えを返す。
 * メソッドつきの鍵を先に見る。答えの無い要求は 404 を返す。
 */
export function installFakeServer(initial: Record<string, FakeAnswer[]> = {}): FakeServer {
  const queues = new Map<string, FakeAnswer[]>()
  const requests: RecordedRequest[] = []
  const answer = (key: string, ...answers: FakeAnswer[]) => {
    queues.set(key, [...(queues.get(key) ?? []), ...answers])
  }
  for (const [key, answers] of Object.entries(initial)) {
    answer(key, ...answers)
  }
  const fetchMock = vi.fn((input: RequestInfo | URL, init?: RequestInit) => {
    const path =
      typeof input === 'string' ? input : input instanceof URL ? input.pathname : input.url
    const method = init?.method ?? 'GET'
    requests.push({ path, method, headers: new Headers(init?.headers), body: readBody(init) })
    const key = queues.has(`${method} ${path}`) ? `${method} ${path}` : path
    const queue = queues.get(key) ?? []
    const next = queue.length > 1 ? queue.shift() : queue[0]
    if (next === undefined) {
      return Promise.resolve(problemResponse(404, 'NOT_FOUND'))
    }
    if (next instanceof Error) {
      return Promise.reject(next)
    }
    // 同じ Response の本文は1回しか読めないため、繰り返し使うときは複製を返す。
    return Promise.resolve(next).then((response) => response.clone())
  })
  vi.stubGlobal('fetch', fetchMock)
  return {
    requests,
    requestsTo: (path, method) =>
      requests.filter(
        (request) => request.path === path && (method === undefined || request.method === method),
      ),
    answer,
  }
}
