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
// 英語の表示と漏えいの横断のテスト（Intent 261004-role-menu の U6 の D28・D3、NFR4.3・NFR4.6・NFR1.6）。en で S6 の
// 一覧・詳細・候補の文言がすべて英語で、部品の日本語の既定が出ない（名前と氏名は訳さない）。操作の後に console が
// 呼ばれず、ブラウザの保存に書かれず、URL に検索の文字が入らない。一覧の側は roleadmin と同じ形のため、共通のテスト
// （itShowsNamedAdminListInEnglish）で流す。
import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Route, Routes } from 'react-router'
import { describe, expect, it, vi } from 'vitest'
import { GroupDetailPage } from './GroupDetailPage'
import { itShowsNamedAdminListInEnglish } from '../../shared/named-admin/testing/namedAdminListTests'
import { expectEnglishOnly } from '../../shared/named-admin/testing/namedAdminTestProfile'
import { detailOf, fakeGroupAdminApi, memberOf } from './testing/fixtures'
import { GROUP_ADMIN_PROFILE } from './testing/groupAdminProfile'
import { renderGroupAdmin } from './testing/renderGroupAdmin'

const EN = ['en-US']

describe('groupadmin in English and without leaks', () => {
  itShowsNamedAdminListInEnglish(GROUP_ADMIN_PROFILE)

  it('shows the detail and the candidate dialog in English, and leaks nothing', async () => {
    const user = userEvent.setup()
    const consoleSpies = (['log', 'info', 'warn', 'error', 'debug'] as const).map((name) =>
      vi.spyOn(console, name),
    )
    const api = fakeGroupAdminApi()
    api.getGroup.mockResolvedValue(detailOf({ members: [memberOf({ suspended: true })] }))
    api.getGroupRoles.mockResolvedValue([{ roleId: 5, name: '営業' }])
    api.searchUsers.mockResolvedValue([])
    renderGroupAdmin(
      <Routes>
        <Route path="/admin/groups/:groupId" element={<GroupDetailPage api={api} />} />
      </Routes>,
      { route: '/admin/groups/3', languages: EN },
    )
    expect(
      await screen.findByRole('heading', { level: 1, name: 'Group: 営業部' }),
    ).toBeInTheDocument()
    const setItem = vi.spyOn(Storage.prototype, 'setItem')
    await user.click(screen.getByTestId('groupadmin-add-member'))
    const dialog = await screen.findByRole('dialog')
    await user.type(within(dialog).getByTestId('groupadmin-candidate-input'), 'kensaku{Enter}')
    await waitFor(() =>
      expect(within(dialog).getByTestId('groupadmin-candidate-status')).toHaveTextContent(
        'Nothing was found.',
      ),
    )
    expectEnglishOnly(['営業部', '営業', '田中 一郎'])
    for (const spy of consoleSpies) {
      expect(spy).not.toHaveBeenCalled()
    }
    expect(setItem).not.toHaveBeenCalled()
    expect(window.location.href).not.toContain('kensaku')
    expect(screen.getByTestId('location')).not.toHaveTextContent('kensaku')
  })
})
