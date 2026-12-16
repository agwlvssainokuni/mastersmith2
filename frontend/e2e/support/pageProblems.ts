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
// 画面で起きた CSP の違反・スクリプトのエラーと、要求の一覧を集める（U4 の NFR 設計 performance-design.md 3.3、
// logical-components.md 5.1）。page.goto より前に張る（NFR 設計の承認の場の U4 R-01）。
// 2巡目 段3で、spec のファイルに写してあった補助（010〜040 の collectProblems、120・130・135・140・160・185 の
// watchExcludedConsole・withoutExcluded、120・140・160・185 の終わりの確かめ）をここに寄せた。ファイルごとの違い
// （除く表示・除く道・注記の名前と項目・口の確かめ）は引数で渡す。
import { expect, test, type ConsoleMessage, type Page } from '@playwright/test'

/** 集めた問題と要求 */
export interface PageWatch {
  /** CSP の違反・スクリプトのエラー（数えない console の誤りを除く。既定は未ログインのトークンの更新の 401 の1件） */
  problems: string[]
  /** CSP の違反だけ */
  cspViolations: string[]
  /** 送られた要求の URL */
  requests: string[]
}

/** console の誤りの表示の位置の URL か文に、渡した道（URL の一部）を含むか */
export function mentionsPath(message: ConsoleMessage, fragment: string): boolean {
  return message.location().url.includes(fragment) || message.text().includes(fragment)
}

/**
 * 未ログインで画面を開くと、ログイン状態の復元がトークンの更新を1回試みて 401 になる（BR8.4）。ブラウザはこれを
 * 「資源の読み込みの失敗」として表示するため、その1件だけを数えない（watchPage の既定）。
 */
export function isRefreshFailure(message: ConsoleMessage): boolean {
  return mentionsPath(message, '/api/auth/session/refresh')
}

/** watchPage の選び方 */
export interface WatchPageOptions {
  /** 数えない console の誤りを選ぶ（既定は isRefreshFailure） */
  ignoreConsoleError?: (message: ConsoleMessage) => boolean
}

/** ページの見張りを張る。 */
export async function watchPage(page: Page, options: WatchPageOptions = {}): Promise<PageWatch> {
  const ignoreConsoleError = options.ignoreConsoleError ?? isRefreshFailure
  const watch: PageWatch = { problems: [], cspViolations: [], requests: [] }
  page.on('pageerror', (error) => watch.problems.push(`pageerror: ${error.message}`))
  page.on('console', (message) => {
    if (message.type() !== 'error' || ignoreConsoleError(message)) {
      return
    }
    const text = message.text()
    watch.problems.push(`console: ${text}`)
    if (text.startsWith('CSP violation:')) {
      watch.cspViolations.push(text)
    }
  })
  page.on('request', (request) => watch.requests.push(request.url()))
  await page.addInitScript(() => {
    document.addEventListener('securitypolicyviolation', (event) => {
      console.error(`CSP violation: ${event.violatedDirective} ${event.blockedURI}`)
    })
  })
  return watch
}

/**
 * 差し替えた失敗に Chrome が出す「Failed to load resource:」の表示のうち、位置の URL の道（pathname）が isExcludedPath に
 * 当たるものを集める（watchPage の後に張る）。位置の URL を解けない表示は集めない。除く道はファイルごとに渡す。
 */
export function watchExcludedConsole(
  page: Page,
  isExcludedPath: (pathname: string) => boolean,
): string[] {
  const excludedTexts: string[] = []
  page.on('console', (message) => {
    if (message.type() !== 'error' || !message.text().startsWith('Failed to load resource:')) {
      return
    }
    let pathname = ''
    try {
      pathname = new URL(message.location().url).pathname
    } catch {
      return
    }
    if (isExcludedPath(pathname)) {
      excludedTexts.push(`console: ${message.text()}`)
    }
  })
  return excludedTexts
}

/** 問題の一覧の写しから、除く表示を1件ずつ取り除いた残りを返す。 */
export function withoutExcluded(
  problems: readonly string[],
  excluded: readonly string[],
): string[] {
  const rest = [...problems]
  for (const text of excluded) {
    const index = rest.indexOf(text)
    if (index >= 0) {
      rest.splice(index, 1)
    }
  }
  return rest
}

/** 終わりの確かめのうち、差し替えの口ごとに違う部分（画面が落ち着いた後に読む） */
export interface RouteOutcome {
  /** 注記の項目（combo の後、excludedConsole の前に、この順で並べる） */
  counts: Record<string, number>
  /** 口の確かめ（見本の無い要求が無いことなど。除いた表示の件数の確かめの前に流す） */
  expectRoutesClean: () => void
  /** 除いた表示の件数の上限（差し替えで失敗を返した件数の和） */
  allowedExcluded: number
}

/**
 * 終わりの確かめ（120・140・160・185）。画面が落ち着くのを待ち、除いた表示を引いた残りを数え、注記 annotationType に
 * 組の名前と件数だけを残してから、口・除いた表示の件数・CSP の違反・画面の問題を確かめる。口の値は落ち着いた後に読む。
 */
export async function finishPage(
  page: Page,
  watch: PageWatch,
  excludedTexts: readonly string[],
  label: string,
  annotationType: string,
  readOutcome: () => RouteOutcome,
): Promise<void> {
  await page.waitForLoadState('networkidle')
  const outcome = readOutcome()
  const remaining = withoutExcluded(watch.problems, excludedTexts)
  test.info().annotations.push({
    type: annotationType,
    description: JSON.stringify({
      combo: label,
      ...outcome.counts,
      excludedConsole: excludedTexts.length,
      remainingProblems: remaining.length,
      cspViolations: watch.cspViolations.length,
    }),
  })
  outcome.expectRoutesClean()
  expect(excludedTexts.length, `${label}: 除いた表示の件数`).toBeLessThanOrEqual(
    outcome.allowedExcluded,
  )
  expect(watch.cspViolations, `${label}: CSP の違反`).toEqual([])
  expect(remaining, `${label}: 画面の問題`).toEqual([])
}
