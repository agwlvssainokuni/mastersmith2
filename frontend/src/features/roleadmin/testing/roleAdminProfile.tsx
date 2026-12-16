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
// ロールの管理の画面の、共通のテスト（src/shared/named-admin/testing/）に渡す違い（テストからだけ使う。画面からは
// 読み込まない）。一覧は、ロールの薄い包み（RoleListPage）を描き、包みの配線もあわせて確かめる。名前の Modal・削除の
// 確かめ・行の操作は、一覧の画面（NamedAdminListPage）と同じく共通の部品（NamedAdminNameDialog・NamedAdminDeleteDialog・
// NamedAdminRowActions）に接頭辞 roleadmin と詳細の道を渡して描く。使用中の知らせには割り当てへのリンクを添える。
import { NamedAdminDeleteDialog } from '../../../shared/named-admin/NamedAdminDeleteDialog'
import { NamedAdminNameDialog } from '../../../shared/named-admin/NamedAdminNameDialog'
import { NamedAdminRowActions } from '../../../shared/named-admin/NamedAdminRowActions'
import type { Role, RolePage, RoleRow } from '../api/types'
import { ROLE_LIST_PATH, roleDetailPath } from '../paths'
import { registration } from '../registration'
import { RoleListPage } from '../RoleListPage'
import type { NamedAdminTestProfile } from '../../../shared/named-admin/testing/namedAdminTestProfile'
import {
  fakeRoleAdminApi,
  roleOf,
  rolePageOf,
  roleRowOf,
  roleRowsOf,
  sampleRoleRows,
  type FakeRoleAdminApi,
} from './fixtures'
import { renderRoleAdmin } from './renderRoleAdmin'

/** ロールの管理の画面の違い */
export const ROLE_ADMIN_PROFILE: NamedAdminTestProfile<FakeRoleAdminApi, RoleRow, RolePage, Role> =
  {
    prefix: 'roleadmin',
    screenId: 'S3',
    noun: 'ロール',
    codePrefix: 'ROLE',
    apiRoot: '/api/admin/roles',
    defaultName: '営業',
    render: (ui, options = {}) => renderRoleAdmin(ui, options),
    renderListInShell: (api) =>
      renderRoleAdmin(<RoleListPage api={api} />, {
        withShell: true,
        registrations: [registration],
        route: ROLE_LIST_PATH,
      }),
    listPage: (api) => <RoleListPage api={api} />,
    nameDialog: (props) => <NamedAdminNameDialog prefix="roleadmin" {...props} />,
    deleteDialog: (props) => <NamedAdminDeleteDialog prefix="roleadmin" {...props} />,
    rowActions: ({ id, name, busy, onSelect }) => (
      <NamedAdminRowActions
        prefix="roleadmin"
        id={id}
        name={name}
        detailPath={roleDetailPath(id)}
        busy={busy}
        onSelect={onSelect}
      />
    ),
    rowOf: ({ id, name } = {}) =>
      roleRowOf({
        ...(id === undefined ? {} : { roleId: id }),
        ...(name === undefined ? {} : { name }),
      }),
    rowsOf: roleRowsOf,
    sampleRows: sampleRoleRows,
    pageOf: rolePageOf,
    fakeApi: () => fakeRoleAdminApi(),
    mocks: (api) => ({
      list: api.listRoles,
      create: api.createRole,
      rename: api.renameRole,
      remove: api.deleteRole,
    }),
    createdOf: (name) => roleOf({ roleId: 9, name }),
    detailHref: (id) => `/admin/roles/${id}`,
    deleteConfirmText: (name) =>
      `ロール「${name}」を削除します。権限の設定も消え、元に戻せません。`,
    inUse: {
      counts: { assignedUsers: 2, assignedGroups: 1 },
      unreadable: { assignedUsers: '2' },
      message:
        'ロール「営業」は利用者 2 人とグループ 1 つに割り当てられているため削除できません。先に割り当てを外してください。',
      noCountMessage:
        'ロール「営業」は割り当てられているため削除できません。先に割り当てを外してください。',
      linkHref: (id) => `/admin/roles/${id}/assignments`,
    },
    english: {
      title: 'Roles',
      inUseText: '2 users and 1 groups',
    },
  }
