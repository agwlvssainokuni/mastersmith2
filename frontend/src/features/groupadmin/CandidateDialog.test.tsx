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
// メンバーの候補の Modal のテスト（Intent 261004-role-menu の U6 の D17、AC2.1.8、計画 13節 Q3: A）。部品は roleadmin と
// 共通の src/shared/named-admin の NamedAdminCandidateDialog で、詳細の画面（GroupDetailPage）と同じく接頭辞 groupadmin・
// 外枠の data-testid・補足の文字の class・題の文言の鍵を渡して描く（2巡目 段2 で、groupadmin の CandidateDialog を共通の
// 部品にまとめた）。検索は Enter でも行い打つたびには読まない、上限の 254 コードポイントを超えると送らない、件数を
// role="status" で伝える、閉じる、axe は roleadmin の候補の Modal と同じ形のため、共通のテスト
// （itBehavesAsUserCandidateDialog）で流す。済みの候補は押せず理由を文字で示す、足した後も開いたまま、読み込みの失敗を
// 伝える、はここで確かめる。
import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import {
  NamedAdminCandidateDialog,
  type Candidate,
  type NamedAdminCandidateDialogProps,
} from '../../shared/named-admin/NamedAdminCandidateDialog'
import { itBehavesAsUserCandidateDialog } from '../../shared/named-admin/testing/candidateDialogTests'
import { renderGroupAdmin } from './testing/renderGroupAdmin'

const PEOPLE: Candidate[] = [
  { id: 1, name: '田中 一郎', email: 'tanaka.ichiro@example.com', suspended: false },
  { id: 2, name: '鈴木 次郎', email: 'suzuki.jiro@example.com', suspended: true },
]

async function renderDialog(props: Partial<NamedAdminCandidateDialogProps> = {}) {
  const onAdd = vi.fn(() =>
    Promise.resolve({
      status: 'added' as const,
      messageKey: 'groupadmin.member.added',
      values: { name: '鈴木 次郎' },
    }),
  )
  const onClose = vi.fn()
  const search = vi.fn(() => Promise.resolve(PEOPLE))
  const view = renderGroupAdmin(
    <NamedAdminCandidateDialog
      prefix="groupadmin"
      kind="user"
      titleKey="groupadmin.candidate.title"
      testId="groupadmin-candidate"
      noteClassName="groupadmin-sub"
      isTaken={(id) => id === 1}
      search={search}
      onAdd={onAdd}
      onClose={onClose}
      {...props}
    />,
  )
  await screen.findByRole('dialog', { name: 'メンバーを足す' })
  return { ...view, onAdd, onClose, search }
}

describe('groupadmin CandidateDialog', () => {
  itBehavesAsUserCandidateDialog({ prefix: 'groupadmin', renderDialog })

  it('marks a member as taken with a reason and keeps the dialog open after adding', async () => {
    const user = userEvent.setup()
    const { onAdd, onClose } = await renderDialog()
    await user.type(screen.getByTestId('groupadmin-candidate-input'), 'x{Enter}')
    const taken = within(await screen.findByTestId('groupadmin-candidate-row-1')).getByRole(
      'button',
      {
        name: '田中 一郎を足す',
      },
    )
    expect(taken).toBeDisabled()
    expect(taken).toHaveAccessibleDescription('メンバー済み')
    const row = screen.getByTestId('groupadmin-candidate-row-2')
    expect(row).toHaveTextContent('（利用停止）')
    await user.click(within(row).getByRole('button', { name: '鈴木 次郎を足す' }))
    expect(onAdd).toHaveBeenCalledWith(PEOPLE[1])
    expect(await screen.findByTestId('groupadmin-candidate-status')).toHaveTextContent(
      '鈴木 次郎さんをメンバーにしました。',
    )
    expect(within(row).getByRole('button', { name: '鈴木 次郎を足す' })).toBeDisabled()
    expect(onClose).not.toHaveBeenCalled()
  })

  it('shows nothing found and a failure of the search', async () => {
    const user = userEvent.setup()
    const search = vi.fn().mockResolvedValueOnce([]).mockRejectedValueOnce(new Error('x'))
    await renderDialog({ search })
    await user.type(screen.getByTestId('groupadmin-candidate-input'), 'x{Enter}')
    expect(await screen.findByTestId('groupadmin-candidate-status')).toHaveTextContent(
      '見つかりませんでした。',
    )
    await user.keyboard('{Enter}')
    await waitFor(() =>
      expect(screen.getByTestId('groupadmin-candidate-status')).toHaveTextContent(
        '読み込めませんでした。',
      ),
    )
  })
})
