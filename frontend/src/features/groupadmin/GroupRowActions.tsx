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
// グループの一覧の行の操作（Intent 261004-role-menu の U6 の D6、functional-spec.md の W6.1、frontend-components.md の 4節・
// 8節）。本体は roleadmin と共通の src/shared/named-admin の NamedAdminRowActions が持ち、このファイルは接頭辞 groupadmin
// と、行の ID・名前・詳細の画面への道を渡すだけ。
import {
  NamedAdminRowActions,
  type NamedAdminRowAction,
} from '../../shared/named-admin/NamedAdminRowActions'
import type { GroupRow } from './api/types'
import { groupDetailPath } from './paths'

/** 行の Dropdown の項目 */
export type GroupRowAction = NamedAdminRowAction

export interface GroupRowActionsProps {
  /** 対象の行 */
  group: GroupRow
  /** 一覧の読み直しの間、または送信中 */
  busy: boolean
  /** 項目を選んだ */
  onSelect: (action: GroupRowAction) => void
  /** Dropdown の trigger を包む要素（フォーカスを戻すときに中のボタンを探す） */
  containerRef?: (element: HTMLSpanElement | null) => void
}

/** グループの一覧の行の操作 */
export function GroupRowActions({ group, busy, onSelect, containerRef }: GroupRowActionsProps) {
  return (
    <NamedAdminRowActions
      prefix="groupadmin"
      id={group.groupId}
      name={group.name}
      detailPath={groupDetailPath(group.groupId)}
      busy={busy}
      onSelect={onSelect}
      containerRef={containerRef}
    />
  )
}
