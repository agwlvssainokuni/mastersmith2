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
// ビルドした WAR で、初期管理者のログインからログアウトまでを確かめる（FR2.1、FR2.4、FR5.3、FR6.1、BR8.1〜BR8.8）。
// 1件目は、チームの代表の流れ「ログイン → 管理画面に入れるか → ログアウト」（FR2.2、FR8.1、BR4.1、BR5.1〜BR5.3。team.md
// Testing Posture。U2 計画の C9 で U3 が足した確かめ）も兼ねる。2巡目 段3で、もとの 030-admin-access.e2e.ts（この1件目に、
// ホームの管理のカードから利用者の管理を開く段を足しただけのもの）をこの1件目に寄せた。
// 管理者でない利用者の 403 は、E2E には初期管理者しかいないためサーバー側の結合テストで確かめる（U3 計画の C8）。
// 文中の U1〜U3 と「計画」は、前の Intent（260922-auth-audit-base）の単位の番号とその Code Generation の計画を指す。
import { expect, test, type ConsoleMessage, type Page } from '@playwright/test'
import { adminEmail, adminPassword } from '../playwright.config'
import { openHomeCard } from './support/adminLogin'
import { mentionsPath, watchPage } from './support/pageProblems'

/**
 * 起動時のトークンの更新（未ログイン）と、わざと誤ったパスワードで送るログインは 401 になる。ブラウザはこれを「資源の読み込みの
 * 失敗」として表示するため、認証の API の分だけを除く（support/pageProblems.ts の watchPage に渡す）。
 */
function isAuthApiFailure(message: ConsoleMessage): boolean {
  return mentionsPath(message, '/api/auth/')
}

async function fillLogin(page: Page, email: string, password: string): Promise<void> {
  await page.getByTestId('login-form-email-input').fill(email)
  await page.getByTestId('login-form-password-input').fill(password)
  await page.getByTestId('login-form-submit-button').click()
}

test.describe('020 authentication on the built WAR', () => {
  test('logs in as the initial administrator, keeps the session over a reload, opens a real administration screen from the home card and logs out', async ({
    page,
  }) => {
    const { problems } = await watchPage(page, { ignoreConsoleError: isAuthApiFailure })

    await page.goto('/')
    await expect(page.getByTestId('login-layout')).toBeVisible()

    await fillLogin(page, adminEmail, adminPassword)

    await expect(page.getByTestId('home-page')).toBeVisible()

    await page.reload()
    await expect(page.getByTestId('home-page')).toBeVisible()

    // ホームの管理の入口のカード（利用者の管理）から、実際の管理の画面を開く（もとの 030。Intent 261102-timezone-ui-polish の
    // U5（D26）で、管理の仮の画面（/admin）を廃止したため、入口をホームの管理のカードに書き換えた）。
    const adminSection = page.getByTestId('home-admin-section')
    await expect(adminSection).toBeVisible()
    await expect(adminSection.getByRole('heading', { level: 2, name: '管理' })).toBeVisible()
    await openHomeCard(page, '利用者の管理')

    await expect(page.getByTestId('useradmin-page')).toBeVisible()
    await expect(page.getByRole('heading', { level: 1, name: '利用者の管理' })).toBeVisible()

    // 利用者の管理の一覧の行の「操作」にも同じメールアドレスの名前が付くため、上のバーのユーザーメニューに絞る。
    await page.locator('.mycui-topbar-user-trigger').click()
    await page.getByRole('menuitem', { name: 'ログアウト' }).click()

    await expect(page.getByTestId('login-layout')).toBeVisible()

    await page.reload()
    await expect(page.getByTestId('login-layout')).toBeVisible()

    await page.waitForLoadState('networkidle')
    expect(problems).toEqual([])
  })

  test('shows one message for a wrong password and stays on the login screen', async ({ page }) => {
    const { problems } = await watchPage(page, { ignoreConsoleError: isAuthApiFailure })

    await page.goto('/')
    await fillLogin(page, adminEmail, 'まちがったパスワード-9999')

    await expect(page.getByTestId('login-form-error-text')).toHaveText(
      'メールアドレスまたはパスワードが正しくありません',
    )
    await expect(page.getByTestId('login-form-password-input')).toHaveValue('')
    await expect(page.getByTestId('login-layout')).toBeVisible()

    await page.waitForLoadState('networkidle')
    expect(problems).toEqual([])
  })
})
