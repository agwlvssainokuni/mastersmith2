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
// グループの削除の確かめ（Intent 261004-role-menu の U6 の D8・D4・D3、functional-spec.md の W3.5）。本体は roleadmin と
// 共通の src/shared/named-admin の NamedAdminDeleteDialog が持ち、このファイルは接頭辞 groupadmin（文言の鍵・data-testid・
// class の名前）を渡すだけ。
import {
  NamedAdminDeleteDialog,
  type NamedAdminDeleteDialogProps,
} from '../../shared/named-admin/NamedAdminDeleteDialog'

export type DeleteConfirmDialogProps = Omit<NamedAdminDeleteDialogProps, 'prefix'>

/** グループの削除の確かめ */
export function DeleteConfirmDialog(props: DeleteConfirmDialogProps) {
  return <NamedAdminDeleteDialog prefix="groupadmin" {...props} />
}
