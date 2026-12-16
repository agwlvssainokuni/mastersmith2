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
// @vitest-environment node
//
//
// 失敗の状態コードと code を読む部品のテスト。
import { describe, expect, it } from 'vitest'
import { codeMatcher, isUnauthorized, networkError, responseStatus } from './apiError'

describe('responseStatus', () => {
  it('returns the status of an error response', () => {
    expect(responseStatus({ kind: 'response', status: 409 })).toBe(409)
  })

  it('returns undefined for a network error or a value that is not an error response', () => {
    expect(responseStatus(networkError())).toBeUndefined()
    expect(responseStatus(undefined)).toBeUndefined()
    expect(responseStatus(null)).toBeUndefined()
    expect(responseStatus('response')).toBeUndefined()
    expect(responseStatus({ kind: 'response', status: '409' })).toBeUndefined()
  })
})

describe('isUnauthorized', () => {
  it('is true only for an error response with the status 401', () => {
    expect(isUnauthorized({ kind: 'response', status: 401 })).toBe(true)
    expect(isUnauthorized({ kind: 'response', status: 401, code: 'AUTHENTICATION_REQUIRED' })).toBe(
      true,
    )
    expect(isUnauthorized({ kind: 'response', status: 403 })).toBe(false)
    expect(isUnauthorized(networkError())).toBe(false)
    expect(isUnauthorized(undefined)).toBe(false)
  })
})

describe('codeMatcher', () => {
  const knownCode = codeMatcher(['A_CODE', 'B_CODE'] as const)

  it('returns a listed code', () => {
    expect(knownCode({ kind: 'response', status: 409, code: 'B_CODE' })).toBe('B_CODE')
  })

  it('returns undefined for unknown, missing or non-response codes', () => {
    expect(knownCode({ kind: 'response', status: 409, code: 'OTHER' })).toBeUndefined()
    expect(knownCode({ kind: 'response', status: 500 })).toBeUndefined()
    expect(knownCode({ kind: 'network', code: 'A_CODE' })).toBeUndefined()
    expect(knownCode(networkError())).toBeUndefined()
    expect(knownCode(null)).toBeUndefined()
    expect(knownCode(undefined)).toBeUndefined()
  })
})
