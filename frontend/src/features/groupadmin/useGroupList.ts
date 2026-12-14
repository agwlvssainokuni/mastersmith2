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
// S6 グループの一覧の状態と操作（Intent 261004-role-menu の U6、functional-spec.md の 3.4 W6.1・4.1・4.2・5節、
// D3〜D9・D29・D30、frontend-components.md の 2.2、L4・L5、NFR2.10・NFR2.11）。
// 状態と操作の本体は roleadmin と共通の src/shared/named-admin の useNamedAdminList が持ち、このファイルはグループの違い
// （文言の鍵の接頭辞・API の関数と道・失敗の code・使用中の数）を渡すだけ。使用中の知らせにリンクは添えない。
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
import {
  groupListPath,
  groupPath,
  GROUP_ADMIN_API_ROOT,
  type GroupAdminApi,
} from './api/groupAdminApi'
import type { GroupPage, GroupRow } from './api/types'
import { failureMessageKey, inUseCounts, knownCode } from './failureMessage'

/** 一覧の画面の状態（4.1） */
export type GroupListView = NamedAdminListView

/** 開いている Modal（4.1 の dialog-open） */
export type GroupListDialog = NamedAdminListDialog<GroupRow>

/** 画面の上の知らせ（D30。1つだけ持ち、次の操作で置き換える） */
export type GroupListNotice = NamedAdminListNotice

/** 読み込みの後のフォーカスの行き先 */
export type GroupListFocus = NamedAdminListFocus

/** フックが受ける口 */
export interface UseGroupListOptions {
  /** API の関数の集まり（テストで差し替える） */
  api: GroupAdminApi
  /** 文言を引く関数 */
  t: FeatureText
  /** 管理の画面の 403 を骨組みに渡す口（useAdminForbidden） */
  reportForbidden: (error: unknown, apiPath: string) => boolean
}

/** グループの一覧の違い */
const GROUP_LIST_CONFIG: NamedAdminListConfig<GroupAdminApi, GroupRow, GroupPage> = {
  prefix: 'groupadmin',
  missingKey: 'groupadmin.group.missing',
  idOf: (row) => row.groupId,
  apiRoot: GROUP_ADMIN_API_ROOT,
  itemPath: (id) => groupPath(id),
  listPath: groupListPath,
  list: (api, page) => api.listGroups(page),
  create: (api, name) => api.createGroup(name),
  rename: (api, id, name) => api.renameGroup(id, name),
  remove: (api, id) => api.deleteGroup(id),
  codes: {
    notFound: 'GROUP_NOT_FOUND',
    nameDuplicate: 'GROUP_NAME_DUPLICATE',
    noChange: 'GROUP_NO_CHANGE',
    inUse: 'GROUP_IN_USE',
  },
  knownCode,
  failureMessageKey,
  inUseCounts,
}

/** 一覧の画面の状態を導く（4.1）。 */
export function groupListViewOf(
  loadState: 'loading' | 'reloading' | 'loaded' | 'failed',
  list: GroupPage | null,
): GroupListView {
  return namedAdminListViewOf(loadState, list)
}

/** S6 の状態と操作 */
export function useGroupList({ api, t, reportForbidden }: UseGroupListOptions) {
  return useNamedAdminList({ api, t, reportForbidden, config: GROUP_LIST_CONFIG })
}
