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
// グループ・ロールの一覧の行の操作（Intent 261004-role-menu の U6 の D6、functional-spec.md の W3.4〜W3.6・W6.1、
// frontend-components.md の 4節・8節）。groupadmin と roleadmin が同じ形を持っていたため、ここに1つにまとめた。文言の鍵・
// data-testid・class の名前は機能の接頭辞（prefix）から組み、詳細の画面への道は呼ぶ側から受け取る。
// 「開く」（詳細の画面へのリンク、読み上げの名前に対象の名前）と、Dropdown（placement="bottom-end"）の「名前を変える」
// 「削除」。削除は割り当ての数によらず押せ、判定はサーバー（D6）。trigger の名前は見える文字で始める「操作: 〔名前〕」
// （Intent 261016-business-data-views の U4 の D1〜D4、src/shared/row-actions の rowActionsName。WCAG 2.5.3）、busy なら
// 「（処理中）」を添え、Button の loading でメニューを開かない（既存の UserRowActions と同じ形）。
// Dropdown は trigger の ref を置き換えるため、フォーカスを戻す先は包む要素の中のボタンから探す。
import { Button, Dropdown, type MenuItem } from 'make-you-chic-ui'
import { Link } from 'react-router'
import { rowActionsName } from '../row-actions/rowActionsName'
import { useFeatureText } from '../i18n/useFeatureText'
import './NamedAdmin.css'

/** 行の Dropdown の項目 */
export type NamedAdminRowAction = 'rename' | 'delete'

export interface NamedAdminRowActionsProps {
  /** 機能の接頭辞（文言の鍵・data-testid・class の名前の頭。例: groupadmin） */
  prefix: string
  /** 対象の行の ID（data-testid に入れる） */
  id: number
  /** 対象の行の名前 */
  name: string
  /** 「開く」のリンクの先（詳細の画面の道） */
  detailPath: string
  /** 一覧の読み直しの間、または送信中 */
  busy: boolean
  /** 項目を選んだ */
  onSelect: (action: NamedAdminRowAction) => void
  /** Dropdown の trigger を包む要素（フォーカスを戻すときに中のボタンを探す） */
  containerRef?: (element: HTMLSpanElement | null) => void
}

/** グループ・ロールの一覧の行の操作 */
export function NamedAdminRowActions({
  prefix,
  id,
  name,
  detailPath,
  busy,
  onSelect,
  containerRef,
}: NamedAdminRowActionsProps) {
  const t = useFeatureText()
  const baseName = rowActionsName(t(`${prefix}.actions.button`), name)
  const accessibleName = busy ? `${baseName}${t(`${prefix}.actions.busySuffix`)}` : baseName
  const items: MenuItem[] = (['rename', 'delete'] as const).map((action) => ({
    label: t(`${prefix}.menu.${action}`),
    onClick: () => {
      if (!busy) {
        onSelect(action)
      }
    },
  }))

  return (
    <span className={`${prefix}-row-actions`} data-testid={`${prefix}-row-actions-${id}`}>
      <Link
        to={detailPath}
        className={`${prefix}-link`}
        aria-label={t(`${prefix}.action.openName`, { name })}
        data-testid={`${prefix}-open-${id}`}
      >
        {t(`${prefix}.action.open`)}
      </Link>
      <span ref={containerRef} className={`${prefix}-row-menu`}>
        <Dropdown
          trigger={
            <Button variant="secondary" size="sm" loading={busy} aria-label={accessibleName}>
              {t(`${prefix}.actions.button`)}
            </Button>
          }
          items={items}
          // 「操作」は表の右端の列に置くため、メニューの右端を trigger の右端にそろえる（project.md の学び）。
          placement="bottom-end"
        />
      </span>
    </span>
  )
}
