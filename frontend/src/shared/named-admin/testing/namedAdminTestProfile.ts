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
// グループ・ロールの管理の画面の共通のテストの補助（テストからだけ使う。画面からは読み込まない）。
// groupadmin と roleadmin は一覧・名前の Modal・行の操作・削除の確かめを src/shared/named-admin/ の共通の部品で作るため、
// その振る舞いのテストも共通にし（namedAdminListTests.tsx・namedAdminDialogTests.tsx）、各機能のテストのファイルが自分の
// 違いを NamedAdminTestProfile で渡して呼ぶ。src/shared/ は src/app/ と機能を読まないため、描き方（骨組みの Provider）・
// 機能の部品の包み・見本の行・差し替えた API・期待の文言は、機能の側の testing/ が作って渡す。
// 見本の名前（64 文字・HTML に見える記号・書式文字）は、両機能の見本（testing/fixtures.ts）もここから出し直す。
import type { RenderResult } from '@testing-library/react'
import type { ReactElement } from 'react'
import { expect, type Mock } from 'vitest'
import type { ApiError } from '../../api-client/apiError'
import type { NamedAdminDeleteDialogProps } from '../NamedAdminDeleteDialog'
import type { NamedAdminNameDialogProps } from '../NamedAdminNameDialog'
import type { NamedAdminRowAction } from '../NamedAdminRowActions'
import type { NamedAdminPage, NamedAdminRow } from '../useNamedAdminList'

/** 64 文字の名前 */
export const LONG_ADMIN_NAME = 'あ'.repeat(64)

/** スクリプトのタグに見える名前（文字のまま出ることの確かめ） */
export const SCRIPT_NAME = '<script>alert(1)</script>'

/** 画像のタグに見える名前 */
export const IMG_NAME = '<img src=x onerror=alert(1)>'

/** 記号の名前 */
export const SYMBOL_NAME = '営業 & "経理" \'総務\''

/** 書式文字（U+200B）を含む名前（サーバーの規則で受け付ける） */
export const ZERO_WIDTH_NAME = '営業​部'

/** 通信の失敗 */
export const NETWORK_ERROR: ApiError = { kind: 'network' }

/** 日本語の文字（ひらがな・カタカナ・漢字・全角の記号） */
const JAPANESE = /[぀-ヿ㐀-鿿＀-￯]/u

/** 名前（訳さない値）を除いた画面の文字に日本語が無いこと */
export function expectEnglishOnly(names: readonly string[]): void {
  // body の textContent は null にならない（null になるのは文書そのものなど）。
  let text = String(document.body.textContent)
  for (const name of names) {
    text = text.split(name).join('')
  }
  expect(text).not.toMatch(JAPANESE)
}

/** 一覧・作成・名前の変更・削除の差し替えた関数（P は一覧の1ページ、C は作った結果） */
export interface NamedAdminApiMocks<P, C> {
  list: Mock<(page: number) => Promise<P>>
  create: Mock<(name: string) => Promise<C>>
  rename: Mock<(id: number, name: string) => Promise<void>>
  remove: Mock<(id: number) => Promise<void>>
}

/** 行の操作の描き方に渡す値 */
export interface NamedAdminRowActionsInput {
  id: number
  name: string
  busy: boolean
  onSelect: (action: NamedAdminRowAction) => void
}

/** 描き方の選択 */
export interface NamedAdminRenderOptions {
  /** ブラウザの希望言語（既定は ja） */
  languages?: readonly string[]
}

/**
 * 機能ごとの違い（A は差し替えた API、R は一覧の1行、P は一覧の1ページ、C は作った結果）。
 * 一覧の画面は機能の薄い包み（GroupListPage・RoleListPage）を描き、包みの配線もあわせて確かめる。名前の Modal・削除の
 * 確かめ・行の操作は、共通の部品に機能の接頭辞を渡して描く（包みがあるもの（GroupNameDialog）は包みを描く）。
 */
export interface NamedAdminTestProfile<A, R extends NamedAdminRow, P extends NamedAdminPage<R>, C> {
  /** 機能の接頭辞（data-testid・文言の鍵の頭。例: groupadmin） */
  prefix: string
  /** 一覧の画面の番号（403 の表の行の名前の頭。例: S6） */
  screenId: string
  /** 対象の呼び名（期待の文言を組む。例: グループ） */
  noun: string
  /** 失敗の code の頭（例: GROUP。GROUP_BUSY などを組む） */
  codePrefix: string
  /** 一覧の API の道（例: /api/admin/groups） */
  apiRoot: string
  /** 見本の行（rowOf の既定）の名前 */
  defaultName: string
  /** 部品を機能の文言と骨組みの Provider の中に描く */
  render: (ui: ReactElement, options?: NamedAdminRenderOptions) => RenderResult
  /** 一覧の画面を、機能の登録つきで骨組みの ShellLayout の中に描く（403 の表示の確かめ） */
  renderListInShell: (api: A) => RenderResult
  /** 一覧の画面 */
  listPage: (api: A) => ReactElement
  /** 作成・名前の変更の Modal */
  nameDialog: (props: Omit<NamedAdminNameDialogProps, 'prefix'>) => ReactElement
  /** 削除の確かめ */
  deleteDialog: (props: Omit<NamedAdminDeleteDialogProps, 'prefix'>) => ReactElement
  /** 一覧の行の操作 */
  rowActions: (input: NamedAdminRowActionsInput) => ReactElement
  /** 一覧の1行（ID の既定は 1、名前の既定は defaultName） */
  rowOf: (overrides?: { id?: number; name?: string }) => R
  /** n 件の行（ID は start から） */
  rowsOf: (count: number, start?: number) => R[]
  /** 見本の行（1行目は rowOf の既定。記号・64 文字・書式文字の名前を含む 7 行） */
  sampleRows: () => R[]
  /** 一覧の1ページ */
  pageOf: (items: R[], overrides?: { page?: number; total?: number }) => P
  /** 差し替えた API（決めていない関数は通信の失敗） */
  fakeApi: () => A
  /** 一覧・作成・名前の変更・削除の差し替えた関数 */
  mocks: (api: A) => NamedAdminApiMocks<P, C>
  /** 作った結果 */
  createdOf: (name: string) => C
  /** 詳細の画面の道 */
  detailHref: (id: number) => string
  /** 削除の確かめの文 */
  deleteConfirmText: (name: string) => string
  /** 使用中で削除を断られたとき */
  inUse: {
    /** 数を読める断りに添える値 */
    counts: Readonly<Record<string, unknown>>
    /** 数を読めない断りに添える値 */
    unreadable: Readonly<Record<string, unknown>>
    /** 数を読めたときの知らせ（行の名前は defaultName） */
    message: string
    /** 数を読めないときの知らせ */
    noCountMessage: string
    /** 知らせに添えるリンクの先（リンクを添える機能だけ） */
    linkHref?: (id: number) => string
  }
  /** 英語の表示 */
  english: {
    /** 一覧の画面の見出し */
    title: string
    /** 使用中の知らせに入る数の文（counts のとき） */
    inUseText: string
  }
}
