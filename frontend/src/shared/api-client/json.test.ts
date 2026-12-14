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
// 応答の本文を確かめて写す部品のテスト。
import { describe, expect, it } from 'vitest'
import {
  isInteger,
  isNullableBoolean,
  isNullableString,
  isObject,
  jsonInit,
  mapAll,
  oneOf,
  readBody,
  readJson,
  required,
} from './json'

describe('json type guards', () => {
  it('accepts only non-array objects as objects', () => {
    expect(isObject({ a: 1 })).toBe(true)
    expect(isObject([])).toBe(false)
    expect(isObject(null)).toBe(false)
    expect(isObject('x')).toBe(false)
  })

  it('accepts only integers', () => {
    expect(isInteger(3)).toBe(true)
    expect(isInteger(3.5)).toBe(false)
    expect(isInteger('3')).toBe(false)
  })

  it('accepts null or the given type for nullable guards', () => {
    expect(isNullableString(null)).toBe(true)
    expect(isNullableString('a')).toBe(true)
    expect(isNullableString(1)).toBe(false)
    expect(isNullableBoolean(null)).toBe(true)
    expect(isNullableBoolean(false)).toBe(true)
    expect(isNullableBoolean('true')).toBe(false)
  })

  it('accepts only listed strings', () => {
    const values = ['A', 'B'] as const
    expect(oneOf(values, 'A')).toBe(true)
    expect(oneOf(values, 'C')).toBe(false)
    expect(oneOf(values, 1)).toBe(false)
  })
})

describe('mapAll', () => {
  const toNumber = (item: unknown) => (typeof item === 'number' ? item : undefined)

  it('converts every item', () => {
    expect(mapAll([1, 2], toNumber)).toEqual([1, 2])
  })

  it('returns undefined when any item fails or the value is not an array', () => {
    expect(mapAll([1, 'x'], toNumber)).toBeUndefined()
    expect(mapAll({ length: 0 }, toNumber)).toBeUndefined()
  })
})

describe('reading the body', () => {
  it('reads a JSON body', async () => {
    expect(await readJson(new Response('{"a":1}'))).toEqual({ a: 1 })
  })

  it('throws a network error when the body is not JSON', async () => {
    await expect(readJson(new Response('<html>'))).rejects.toEqual({ kind: 'network' })
  })

  it('throws a network error when the value is undefined', () => {
    expect(required(0)).toBe(0)
    expect(() => required(undefined)).toThrow()
    try {
      required(undefined)
    } catch (error) {
      expect(error).toEqual({ kind: 'network' })
    }
  })

  it('reads and converts the body, or throws a network error on a wrong shape', async () => {
    const convert = (value: unknown) =>
      isObject(value) && isInteger(value.a) ? value.a : undefined
    expect(await readBody(new Response('{"a":1}'), convert)).toBe(1)
    await expect(readBody(new Response('{"a":"x"}'), convert)).rejects.toEqual({ kind: 'network' })
    await expect(readBody(new Response('oops'), convert)).rejects.toEqual({ kind: 'network' })
  })
})

describe('jsonInit', () => {
  it('builds a JSON request', () => {
    expect(jsonInit('PUT', { name: 'n' })).toEqual({
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: '{"name":"n"}',
    })
  })
})
