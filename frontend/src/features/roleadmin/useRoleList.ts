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
// S3 ロールの一覧の状態と操作（Intent 261004-role-menu の U6、functional-spec.md の 3.1 W3.1〜W3.6・4.1・4.2・5節、
// D3〜D9・D29・D30、frontend-components.md の 2.2、L4・L5、NFR2.10・NFR2.11）。
// 状態と操作の本体は groupadmin と共通の src/shared/named-admin の useNamedAdminList が持ち、このファイルはロールの違い
// （文言の鍵の接頭辞・API の関数と道・失敗の code・使用中の数）を渡すだけ。ROLE_IN_USE の知らせには割り当てのタブへの
// リンクを添える（D9）。
import type { FeatureText } from '../../shared/i18n/useFeatureText'
import {
  namedAdminListViewOf,
  useNamedAdminList,
  type NamedAdminListConfig,
  type NamedAdminListDialog,
  type NamedAdminListFocus,
  type NamedAdminListNotice,
  type NamedAdminListView,
} from '../../shared/named-admin/useNamedAdminList'
import { roleListPath, rolePath, ROLE_ADMIN_API_ROOT, type RoleAdminApi } from './api/roleAdminApi'
import type { RolePage, RoleRow } from './api/types'
import { failureMessageKey, inUseCounts, knownCode } from './failureMessage'
import { roleAssignmentsPath } from './paths'

/** 一覧の画面の状態（4.1） */
export type RoleListView = NamedAdminListView

/** 開いている Modal（4.1 の dialog-open） */
export type RoleListDialog = NamedAdminListDialog<RoleRow>

/** 画面の上の知らせ（D30。1つだけ持ち、次の操作で置き換える。使用中のときは割り当てのタブへのリンクの先を添える） */
export type RoleListNotice = NamedAdminListNotice

/** 読み込みの後のフォーカスの行き先 */
export type RoleListFocus = NamedAdminListFocus

/** フックが受ける口 */
export interface UseRoleListOptions {
  /** API の関数の集まり（テストで差し替える） */
  api: RoleAdminApi
  /** 文言を引く関数 */
  t: FeatureText
  /** 管理の画面の 403 を骨組みに渡す口（useAdminForbidden） */
  reportForbidden: (error: unknown, apiPath: string) => boolean
}

/** ロールの一覧の違い */
const ROLE_LIST_CONFIG: NamedAdminListConfig<RoleAdminApi, RoleRow, RolePage> = {
  prefix: 'roleadmin',
  missingKey: 'roleadmin.role.missing',
  idOf: (row) => row.roleId,
  apiRoot: ROLE_ADMIN_API_ROOT,
  itemPath: (id) => rolePath(id),
  listPath: roleListPath,
  list: (api, page) => api.listRoles(page),
  create: (api, name) => api.createRole(name),
  rename: (api, id, name) => api.renameRole(id, name),
  remove: (api, id) => api.deleteRole(id),
  codes: {
    notFound: 'ROLE_NOT_FOUND',
    nameDuplicate: 'ROLE_NAME_DUPLICATE',
    noChange: 'ROLE_NO_CHANGE',
    inUse: 'ROLE_IN_USE',
  },
  knownCode,
  failureMessageKey,
  inUseCounts,
  inUseLinkPath: roleAssignmentsPath,
}

/** 一覧の画面の状態を導く（4.1）。 */
export function roleListViewOf(
  loadState: 'loading' | 'reloading' | 'loaded' | 'failed',
  list: RolePage | null,
): RoleListView {
  return namedAdminListViewOf(loadState, list)
}

/** S3 の状態と操作 */
export function useRoleList({ api, t, reportForbidden }: UseRoleListOptions) {
  return useNamedAdminList({ api, t, reportForbidden, config: ROLE_LIST_CONFIG })
}
