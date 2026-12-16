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
// S6 グループの一覧のテスト（useGroupList を通す。Intent 261004-role-menu の U6、functional-spec.md の 3.1・4.1・4.2・5節・
// 8.1、D5〜D9・D29・D30、NFR2.10・NFR2.11）。roleadmin の一覧と同じ形のため、共通のテスト（describeNamedAdminListPage）に
// グループの違いを渡して流す。一覧の画面が描く削除の確かめ（D8・D4、AC1.1.7）と行の操作（D6、Intent
// 261016-business-data-views の U4 の D1〜D4）も、共通のテスト（describeNamedAdminDeleteDialog・
// describeNamedAdminRowActions）にグループの違いを渡して流す（2巡目 段2 で、包み DeleteConfirmDialog・GroupRowActions と
// それぞれのテストのファイルを消し、ここへ移した）。
import {
  describeNamedAdminDeleteDialog,
  describeNamedAdminRowActions,
} from '../../shared/named-admin/testing/namedAdminDialogTests'
import { describeNamedAdminListPage } from '../../shared/named-admin/testing/namedAdminListTests'
import { GROUP_ADMIN_PROFILE } from './testing/groupAdminProfile'

describeNamedAdminListPage(GROUP_ADMIN_PROFILE)
describeNamedAdminDeleteDialog(GROUP_ADMIN_PROFILE)
describeNamedAdminRowActions(GROUP_ADMIN_PROFILE)
