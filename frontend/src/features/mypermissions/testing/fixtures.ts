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
// 自分の権限の画面のテストの値（テストからだけ使う。画面からは読み込まない）。
// 状態のテスト（useMyPermissions）と画面のテスト（MyPermissionsPage）が同じ形の節と作業ロールを使うため、ここに置く。
import type { MyPermissionNode } from '../myPermissionsApi'

/** 作業ロール */
export const WORK_ROLE = { roleId: 1, name: '営業' }

/** 権限の木の節（既定はスキーマ SALES の節。extra で上書きする） */
export function permissionNodeOf(extra: Partial<MyPermissionNode> = {}): MyPermissionNode {
  return {
    schemaName: 'SALES',
    tableName: null,
    columnName: null,
    displayName: '販売',
    effective: { main: 'READ', create: false, delete: false },
    inMenu: false,
    hasChildren: true,
    ...extra,
  }
}
