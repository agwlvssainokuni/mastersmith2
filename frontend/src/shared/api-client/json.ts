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
// API の応答の本文（JSON）を確かめて写すための小さな部品。各機能の API の関数が使う。
// 本文が読めない・形が違うときは通信の失敗（networkError）として投げ、画面は一般の文言を出す。
import { networkError } from './apiError'

/** JSON のオブジェクト */
export type Json = Readonly<Record<string, unknown>>

/** 配列でないオブジェクトか。 */
export function isObject(value: unknown): value is Json {
  return typeof value === 'object' && value !== null && !Array.isArray(value)
}

/** 整数か。 */
export function isInteger(value: unknown): value is number {
  return typeof value === 'number' && Number.isInteger(value)
}

/** null か文字列か。 */
export function isNullableString(value: unknown): value is string | null {
  return value === null || typeof value === 'string'
}

/** null か真偽値か。 */
export function isNullableBoolean(value: unknown): value is boolean | null {
  return value === null || typeof value === 'boolean'
}

/** 決まった文字列の1つか。 */
export function oneOf<T extends string>(values: readonly T[], value: unknown): value is T {
  return typeof value === 'string' && (values as readonly string[]).includes(value)
}

/** 配列の各要素を写す。配列でない・1つでも形が違えば undefined。 */
export function mapAll<T>(
  value: unknown,
  convert: (item: unknown) => T | undefined,
): T[] | undefined {
  if (!Array.isArray(value)) {
    return undefined
  }
  const result: T[] = []
  for (const item of value as unknown[]) {
    const converted = convert(item)
    if (converted === undefined) {
      return undefined
    }
    result.push(converted)
  }
  return result
}

/** 本文を JSON として読む。読めなければ通信の失敗として投げる。 */
export async function readJson(response: Response): Promise<unknown> {
  try {
    return (await response.json()) as unknown
  } catch {
    throw networkError()
  }
}

/** 写した値が undefined（形の違い）なら通信の失敗として投げる。 */
export function required<T>(value: T | undefined): T {
  if (value === undefined) {
    throw networkError()
  }
  return value
}

/** 本文を JSON として読み、形を確かめて写す。読めない・形が違えば通信の失敗として投げる。 */
export async function readBody<T>(
  response: Response,
  convert: (value: unknown) => T | undefined,
): Promise<T> {
  return required(convert(await readJson(response)))
}

/** JSON の本文を送る要求の設定。 */
export function jsonInit(method: string, body: unknown): RequestInit {
  return {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  }
}
