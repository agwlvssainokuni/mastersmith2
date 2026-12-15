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
// S3 ロールの一覧（Intent 261004-role-menu の U6、functional-spec.md の 3.1・4.1、D5〜D9・D28〜D31、frontend-components.md
// の 2.2・8節）。画面の本体は groupadmin と共通の src/shared/named-admin の NamedAdminListPage が持ち、このファイルは
// ロールの違い（接頭辞 roleadmin・詳細の道・数の列「利用者」「グループ」）と、useRoleList の状態を渡すだけ。使用中で
// 削除を断られた知らせには、割り当てのタブへのリンクが付く（useRoleList が知らせにリンクの先を添える。D9）。
// 403 は骨組みが受け持つ（useAdminForbidden）。
import { useAdminForbidden } from '../../app/admin-forbidden/AdminForbiddenProvider'
import { useFeatureText } from '../../shared/i18n/useFeatureText'
import {
  NamedAdminListPage,
  type NamedAdminListPageConfig,
} from '../../shared/named-admin/NamedAdminListPage'
import { roleAdminApi, type RoleAdminApi } from './api/roleAdminApi'
import type { RoleRow } from './api/types'
import { roleDetailPath } from './paths'
import { useRoleList } from './useRoleList'

export interface RoleListPageProps {
  /** API の関数の集まり（テストで差し替える） */
  api?: RoleAdminApi
}

/** ロールの一覧の画面の違い */
const ROLE_LIST_PAGE_CONFIG: NamedAdminListPageConfig<RoleRow> = {
  prefix: 'roleadmin',
  idOf: (row) => row.roleId,
  detailPath: roleDetailPath,
  countColumns: [
    { key: 'users', count: (row) => row.userCount },
    { key: 'groups', count: (row) => row.groupCount },
  ],
}

/** S3 ロールの一覧 */
export function RoleListPage({ api = roleAdminApi }: RoleListPageProps) {
  const t = useFeatureText()
  const reportForbidden = useAdminForbidden()
  const state = useRoleList({ api, t, reportForbidden })
  return <NamedAdminListPage state={state} config={ROLE_LIST_PAGE_CONFIG} />
}
