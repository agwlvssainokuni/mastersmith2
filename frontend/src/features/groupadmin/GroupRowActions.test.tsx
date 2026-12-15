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
// グループの一覧の行の操作のテスト（Intent 261004-role-menu の U6 の D6、Intent 261016-business-data-views の U4 の
// D1〜D4）。roleadmin の行の操作と同じ形のため、共通のテスト（describeNamedAdminRowActions）にグループの違いを渡して流す。
import { describeNamedAdminRowActions } from '../../shared/named-admin/testing/namedAdminDialogTests'
import { GROUP_ADMIN_PROFILE } from './testing/groupAdminProfile'

describeNamedAdminRowActions(GROUP_ADMIN_PROFILE)
