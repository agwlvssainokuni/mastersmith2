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
// 画面と API の組の 403 の表のテスト（Intent 261004-role-menu の U6 の D2、NFR1.1、security-design.md 1節）。読み込みと
// 各操作の API が 403 ACCESS_DENIED を返すと、useAdminForbidden に要求の道を添えて1回渡し、画面は独自の文言を出さない。
// 骨組みの ShellLayout の中では権限なしの表示に置き換わる。判定の正はサーバー（group のサーバー側のテストが確かめる）。
// 一覧の側（読み込み・作成・名前の変更・削除と骨組みの中の置き換え）は roleadmin と同じ形のため、共通のテスト
// （itPassesNamedAdminListForbidden・itReplacesNamedAdminListWithForbiddenView）で流し、詳細の側はここで確かめる。
import { screen, waitFor } from '@testing-library/react'
import userEvent, { type UserEvent } from '@testing-library/user-event'
import { Route, Routes } from 'react-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { GroupDetailPage } from './GroupDetailPage'
import {
  itPassesNamedAdminListForbidden,
  itReplacesNamedAdminListWithForbiddenView,
} from '../../shared/named-admin/testing/namedAdminListTests'
import {
  apiError,
  DETAIL_MARKER,
  detailOf,
  fakeGroupAdminApi,
  type FakeGroupAdminApi,
} from './testing/fixtures'
import { GROUP_ADMIN_PROFILE } from './testing/groupAdminProfile'
import { renderGroupAdmin } from './testing/renderGroupAdmin'

const recorded = vi.hoisted(() => ({ paths: [] as string[] }))

vi.mock('../../app/admin-forbidden/AdminForbiddenProvider', async (importOriginal) => {
  const actual =
    await importOriginal<typeof import('../../app/admin-forbidden/AdminForbiddenProvider')>()
  return {
    ...actual,
    useAdminForbidden: () => {
      const handle = actual.useAdminForbidden()
      return (error: unknown, apiPath: string) => {
        recorded.paths.push(apiPath)
        return handle(error, apiPath)
      }
    },
  }
})

const FORBIDDEN = apiError(403, 'ACCESS_DENIED')

function readyApi(): FakeGroupAdminApi {
  const api = fakeGroupAdminApi()
  api.getGroup.mockResolvedValue(detailOf())
  api.getGroupRoles.mockResolvedValue([])
  api.searchUsers.mockResolvedValue([
    { userId: 30, displayName: '鈴木 三郎', email: 'suzuki.saburo@example.com', suspended: false },
  ])
  return api
}

interface Row {
  name: string
  path: string
  arrange: (api: FakeGroupAdminApi) => void
  act: (user: UserEvent) => Promise<void>
}

const DETAIL_ROWS: Row[] = [
  {
    name: 'S6 detail',
    path: '/api/admin/groups/3',
    arrange: (api) => api.getGroup.mockRejectedValue(FORBIDDEN),
    act: async () => {},
  },
  {
    name: 'S6 rename',
    path: '/api/admin/groups/3',
    arrange: (api) => api.renameGroup.mockRejectedValue(FORBIDDEN),
    act: async (user) => {
      await user.click(await screen.findByTestId('groupadmin-rename'))
      await user.type(await screen.findByTestId('groupadmin-name-input'), '二')
      await user.click(screen.getByTestId('groupadmin-name-submit'))
    },
  },
  {
    name: 'S6 add member',
    path: '/api/admin/groups/3/members',
    arrange: (api) => api.addMember.mockRejectedValue(FORBIDDEN),
    act: async (user) => {
      await user.click(await screen.findByTestId('groupadmin-add-member'))
      await user.type(await screen.findByTestId('groupadmin-candidate-input'), 's{Enter}')
      await user.click(await screen.findByRole('button', { name: '鈴木 三郎を足す' }))
    },
  },
  {
    name: 'S6 remove member',
    path: '/api/admin/groups/3/members/21',
    arrange: (api) => api.removeMember.mockRejectedValue(FORBIDDEN),
    act: async (user) => {
      await user.click(await screen.findByRole('button', { name: '田中 一郎を外す' }))
    },
  },
]

describe('groupadmin 403 table', () => {
  beforeEach(() => {
    recorded.paths = []
  })

  itPassesNamedAdminListForbidden(GROUP_ADMIN_PROFILE, () => recorded.paths)

  it.each(DETAIL_ROWS)('$name passes the 403 with $path once', async (row) => {
    const user = userEvent.setup()
    const api = readyApi()
    row.arrange(api)
    renderGroupAdmin(
      <Routes>
        <Route path="/admin/groups/:groupId" element={<GroupDetailPage api={api} />} />
      </Routes>,
      { route: '/admin/groups/3' },
    )
    await row.act(user)
    await waitFor(() => expect(recorded.paths).toContain(row.path))
    expect(recorded.paths.filter((path) => path === row.path)).toHaveLength(1)
    expect(document.body).not.toHaveTextContent('操作できませんでした')
    expect(document.body).not.toHaveTextContent('読み込めませんでした')
    expect(document.body).not.toHaveTextContent(DETAIL_MARKER)
  })

  itReplacesNamedAdminListWithForbiddenView(GROUP_ADMIN_PROFILE)
})
