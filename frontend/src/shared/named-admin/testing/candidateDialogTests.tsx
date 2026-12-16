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
// 利用者の候補の Modal の共通のテスト（テストからだけ使う。画面からは読み込まない。Intent 261004-role-menu の U6 の D17、
// AC2.1.8・AC2.2.15、計画 13節 Q3: A）。groupadmin（メンバーを足す）と roleadmin（利用者・グループを割り当てる）は、
// 候補の Modal を共通の部品（NamedAdminCandidateDialog。2巡目 段2 で、機能ごとに持っていた CandidateDialog をまとめた）に
// 接頭辞を渡して描く。利用者の検索の形（Enter でだけ検索し件数を伝える、254 コードポイントを超えると送らない、閉じる、axe）の
// テストを1つにし、各機能の CandidateDialog のテストが自分の描き方（機能の文言）を渡して、自分の describe の中で呼ぶ。
// 機能ごとに確かめてきた振る舞い（済みの印の文字、足した後の扱い、グループのページ送り）は機能の側に残す。
import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it, type Mock } from 'vitest'
import { axe } from 'vitest-axe'

/** 描いた候補の Modal の差し替えた関数 */
export interface CandidateDialogRendered {
  /** 利用者の検索 */
  search: Mock
  /** 閉じる */
  onClose: Mock
}

/** 機能ごとの違い */
export interface CandidateDialogTestProfile {
  /** 機能の接頭辞（data-testid の頭。例: groupadmin） */
  prefix: string
  /**
   * 利用者の検索の Modal を描き、開くまで待つ。検索は2件（ID 1・2、ID 1 は済み、ID 2 は利用停止）を返し、
   * 1件目の行の data-testid は `<prefix>-candidate-row-1`。
   */
  renderDialog: () => Promise<CandidateDialogRendered>
}

/** 候補の Modal の利用者の検索の共通のテスト（呼ぶ側の describe の中で呼ぶ） */
export function itBehavesAsUserCandidateDialog(p: CandidateDialogTestProfile): void {
  const testId = (name: string) => `${p.prefix}-${name}`

  it('searches only on Enter, trimmed, and announces the result count', async () => {
    const user = userEvent.setup()
    const { search } = await p.renderDialog()
    const input = screen.getByTestId(testId('candidate-input'))
    await waitFor(() => expect(input).toHaveFocus())
    await user.type(input, ' 田中 ')
    expect(search).not.toHaveBeenCalled()
    await user.keyboard('{Enter}')
    expect(search).toHaveBeenCalledWith('田中')
    expect(await screen.findByTestId(testId('candidate-status'))).toHaveTextContent(
      '2 件見つかりました。',
    )
  })

  it('does not send search text longer than 254 code points', async () => {
    const user = userEvent.setup()
    const { search } = await p.renderDialog()
    await user.click(screen.getByTestId(testId('candidate-input')))
    await user.paste('あ'.repeat(255))
    await user.click(screen.getByRole('button', { name: '検索' }))
    expect(search).not.toHaveBeenCalled()
    expect(screen.getByText('検索の文字は 254 文字以内で入れてください。')).toBeInTheDocument()
  })

  it('closes from the close button', async () => {
    const user = userEvent.setup()
    const { onClose } = await p.renderDialog()
    await user.click(screen.getByTestId(testId('candidate-close')))
    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('has no accessibility violations with results', async () => {
    const user = userEvent.setup()
    await p.renderDialog()
    await user.type(screen.getByTestId(testId('candidate-input')), 'x{Enter}')
    await screen.findByTestId(testId('candidate-row-1'))
    expect(await axe(document.body)).toHaveNoViolations()
  })
}
