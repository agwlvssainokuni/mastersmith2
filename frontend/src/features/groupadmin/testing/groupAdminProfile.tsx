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
// グループの管理の画面の、共通のテスト（src/shared/named-admin/testing/）に渡す違い（テストからだけ使う。画面からは
// 読み込まない）。一覧と名前の Modal は、グループの薄い包み（GroupListPage・GroupNameDialog。名前の Modal は詳細の画面も
// 使う）を描き、包みの配線もあわせて確かめる。削除の確かめと行の操作は、一覧の画面（NamedAdminListPage）と同じく共通の
// 部品（NamedAdminDeleteDialog・NamedAdminRowActions）に接頭辞 groupadmin と詳細の道を渡して描く。
import { NamedAdminDeleteDialog } from '../../../shared/named-admin/NamedAdminDeleteDialog'
import { NamedAdminRowActions } from '../../../shared/named-admin/NamedAdminRowActions'
import type { Group, GroupPage, GroupRow } from '../api/types'
import { GroupListPage } from '../GroupListPage'
import { GroupNameDialog } from '../GroupNameDialog'
import { GROUP_LIST_PATH, groupDetailPath } from '../paths'
import { registration } from '../registration'
import type { NamedAdminTestProfile } from '../../../shared/named-admin/testing/namedAdminTestProfile'
import {
  fakeGroupAdminApi,
  groupPageOf,
  groupRowOf,
  groupRowsOf,
  sampleGroupRows,
  type FakeGroupAdminApi,
} from './fixtures'
import { renderGroupAdmin } from './renderGroupAdmin'

/** グループの管理の画面の違い */
export const GROUP_ADMIN_PROFILE: NamedAdminTestProfile<
  FakeGroupAdminApi,
  GroupRow,
  GroupPage,
  Group
> = {
  prefix: 'groupadmin',
  screenId: 'S6',
  noun: 'グループ',
  codePrefix: 'GROUP',
  apiRoot: '/api/admin/groups',
  defaultName: '営業部',
  render: (ui, options = {}) => renderGroupAdmin(ui, options),
  renderListInShell: (api) =>
    renderGroupAdmin(<GroupListPage api={api} />, {
      withShell: true,
      registrations: [registration],
      route: GROUP_LIST_PATH,
    }),
  listPage: (api) => <GroupListPage api={api} />,
  nameDialog: (props) => <GroupNameDialog {...props} />,
  deleteDialog: (props) => <NamedAdminDeleteDialog prefix="groupadmin" {...props} />,
  rowActions: ({ id, name, busy, onSelect }) => (
    <NamedAdminRowActions
      prefix="groupadmin"
      id={id}
      name={name}
      detailPath={groupDetailPath(id)}
      busy={busy}
      onSelect={onSelect}
    />
  ),
  rowOf: ({ id, name } = {}) =>
    groupRowOf({
      ...(id === undefined ? {} : { groupId: id }),
      ...(name === undefined ? {} : { name }),
    }),
  rowsOf: groupRowsOf,
  sampleRows: sampleGroupRows,
  pageOf: groupPageOf,
  fakeApi: () => fakeGroupAdminApi(),
  mocks: (api) => ({
    list: api.listGroups,
    create: api.createGroup,
    rename: api.renameGroup,
    remove: api.deleteGroup,
  }),
  createdOf: (name) => ({
    groupId: 9,
    name,
    createdAt: '2026-10-05T00:00:00Z',
    updatedAt: '2026-10-05T00:00:00Z',
  }),
  detailHref: (id) => `/admin/groups/${id}`,
  deleteConfirmText: (name) => `グループ「${name}」を削除します。元に戻せません。`,
  inUse: {
    counts: { members: 3, assignedRoles: 1 },
    unreadable: { members: '3' },
    message: 'グループ「営業部」はメンバー 3 人とロール 1 つが残っているため削除できません。',
    noCountMessage: 'グループ「営業部」はメンバーかロールが残っているため削除できません。',
  },
  english: {
    title: 'Groups',
    inUseText: '3 members and 1 roles',
  },
}
