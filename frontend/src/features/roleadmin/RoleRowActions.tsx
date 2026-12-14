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
// ロールの一覧の行の操作（Intent 261004-role-menu の U6 の D6、functional-spec.md の W3.4〜W3.6、frontend-components.md
// の 8節）。本体は groupadmin と共通の src/shared/named-admin の NamedAdminRowActions が持ち、このファイルは接頭辞
// roleadmin と、行の ID・名前・詳細の画面への道を渡すだけ。
import {
  NamedAdminRowActions,
  type NamedAdminRowAction,
} from '../../shared/named-admin/NamedAdminRowActions'
import type { RoleRow } from './api/types'
import { roleDetailPath } from './paths'

/** 行の Dropdown の項目 */
export type RoleRowAction = NamedAdminRowAction

export interface RoleRowActionsProps {
  /** 対象の行 */
  role: RoleRow
  /** 一覧の読み直しの間、または送信中 */
  busy: boolean
  /** 項目を選んだ */
  onSelect: (action: RoleRowAction) => void
  /** Dropdown の trigger を包む要素（フォーカスを戻すときに中のボタンを探す） */
  containerRef?: (element: HTMLSpanElement | null) => void
}

/** ロールの一覧の行の操作 */
export function RoleRowActions({ role, busy, onSelect, containerRef }: RoleRowActionsProps) {
  return (
    <NamedAdminRowActions
      prefix="roleadmin"
      id={role.roleId}
      name={role.name}
      detailPath={roleDetailPath(role.roleId)}
      busy={busy}
      onSelect={onSelect}
      containerRef={containerRef}
    />
  )
}
