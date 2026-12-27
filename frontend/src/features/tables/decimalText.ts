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
// 小数の文字（受け渡しの形）を、数に直さずに桁を保って扱う。フォームの確かめと検索の範囲の向きで同じものを使う。
// 読める形はサーバー（ColumnValueCodec）と同じで、`1.`・`.5` も受ける。

/** 小数として読める形（受け渡しの DECIMAL の形） */
export const DECIMAL_TEXT = /^[+-]?([0-9]+(\.[0-9]*)?|\.[0-9]+)$/

/** 小数の文字を、符号・整数部（先頭の 0 を除く）・小数部（末尾の 0 を除く）に分ける */
export function splitDecimal(text: string): {
  negative: boolean
  integer: string
  fraction: string
} {
  const negative = text.startsWith('-')
  const unsigned = text.replace(/^[+-]/, '')
  const [integerPart, fractionPart = ''] = unsigned.split('.')
  return {
    negative,
    integer: integerPart.replace(/^0+/, ''),
    fraction: fractionPart.replace(/0+$/, ''),
  }
}

/** 0 以上の2つの小数を比べる（整数部と小数部の文字で） */
function compareMagnitude(
  a: { integer: string; fraction: string },
  b: { integer: string; fraction: string },
): number {
  if (a.integer.length !== b.integer.length) {
    return a.integer.length < b.integer.length ? -1 : 1
  }
  if (a.integer !== b.integer) {
    return a.integer < b.integer ? -1 : 1
  }
  const width = Math.max(a.fraction.length, b.fraction.length)
  const fa = a.fraction.padEnd(width, '0')
  const fb = b.fraction.padEnd(width, '0')
  return fa === fb ? 0 : fa < fb ? -1 : 1
}

/** 2つの小数の文字を比べる（数に直さない）。どちらかが小数の形でなければ undefined。 */
export function compareDecimalText(a: string, b: string): number | undefined {
  if (!DECIMAL_TEXT.test(a) || !DECIMAL_TEXT.test(b)) {
    return undefined
  }
  const x = splitDecimal(a)
  const y = splitDecimal(b)
  const xZero = x.integer === '' && x.fraction === ''
  const yZero = y.integer === '' && y.fraction === ''
  const xNegative = x.negative && !xZero
  const yNegative = y.negative && !yZero
  if (xNegative !== yNegative) {
    return xNegative ? -1 : 1
  }
  const magnitude = compareMagnitude(x, y)
  // 等しいときは +0 を返す（負の数どうしで -magnitude にすると -0 になるため。性質のテストの seed 1380462492 で見つかった）
  if (magnitude === 0) {
    return 0
  }
  return xNegative ? -magnitude : magnitude
}
