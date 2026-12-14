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
// グループの作成・名前の変更の Modal（Intent 261004-role-menu の U6 の D7・D4・D3、functional-spec.md の 4.2・W3.3・W3.4、
// frontend-components.md の 2.2）。本体は roleadmin と共通の src/shared/named-admin の NamedAdminNameDialog が持ち、この
// ファイルは接頭辞 groupadmin（文言の鍵・data-testid・class の名前）を渡すだけ。
import {
  NamedAdminNameDialog,
  type NamedAdminNameDialogProps,
} from '../../shared/named-admin/NamedAdminNameDialog'

export type GroupNameDialogProps = Omit<NamedAdminNameDialogProps, 'prefix'>

/** グループの作成・名前の変更の Modal */
export function GroupNameDialog(props: GroupNameDialogProps) {
  return <NamedAdminNameDialog prefix="groupadmin" {...props} />
}
