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
// S6 グループの一覧（Intent 261004-role-menu の U6、functional-spec.md の 3.4 W6.1・4.1、D5〜D9・D28〜D31、frontend-components.md
// の 2.2・8節）。画面の本体は roleadmin と共通の src/shared/named-admin の NamedAdminListPage が持ち、このファイルは
// グループの違い（接頭辞 groupadmin・詳細の道・数の列「メンバー」「ロール」）と、useGroupList の状態を渡すだけ。
// 403 は骨組みが受け持つ（useAdminForbidden）。
import { useAdminForbidden } from '../../app/admin-forbidden/AdminForbiddenProvider'
import { useFeatureText } from '../../shared/i18n/useFeatureText'
import {
  NamedAdminListPage,
  type NamedAdminListPageConfig,
} from '../../shared/named-admin/NamedAdminListPage'
import { groupAdminApi, type GroupAdminApi } from './api/groupAdminApi'
import type { GroupRow } from './api/types'
import { groupDetailPath } from './paths'
import { useGroupList } from './useGroupList'

export interface GroupListPageProps {
  /** API の関数の集まり（テストで差し替える） */
  api?: GroupAdminApi
}

/** グループの一覧の画面の違い */
const GROUP_LIST_PAGE_CONFIG: NamedAdminListPageConfig<GroupRow> = {
  prefix: 'groupadmin',
  idOf: (row) => row.groupId,
  detailPath: groupDetailPath,
  countColumns: [
    { key: 'members', count: (row) => row.memberCount },
    { key: 'roles', count: (row) => row.assignedRoleCount },
  ],
}

/** S6 グループの一覧 */
export function GroupListPage({ api = groupAdminApi }: GroupListPageProps) {
  const t = useFeatureText()
  const reportForbidden = useAdminForbidden()
  const state = useGroupList({ api, t, reportForbidden })
  return <NamedAdminListPage state={state} config={GROUP_LIST_PAGE_CONFIG} />
}
