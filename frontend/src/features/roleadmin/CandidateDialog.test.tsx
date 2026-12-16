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
// 候補の Modal のテスト（Intent 261004-role-menu の U6 の D17・D18、AC2.2.15・AC2.2.16、計画 13節 Q3: A）。部品は
// groupadmin と共通の src/shared/named-admin の NamedAdminCandidateDialog で、割り当て（AssignmentPanel）と同じく接頭辞
// roleadmin・外枠の data-testid・補足の文字の class・題の文言の鍵を渡して描く（2巡目 段2 で、roleadmin の CandidateDialog を
// 共通の部品にまとめた。済みの印の文字は呼ぶ側から受けずに roleadmin.candidate.taken を引く）。
// 利用者の検索は Enter でも行い打つたびには読まない、上限の 254 コードポイントを超えると送らない、件数を role="status" で
// 伝える、閉じる、axe は groupadmin の候補の Modal と同じ形のため、共通のテスト（itBehavesAsUserCandidateDialog）で流す。
// 済み・相手がいない候補は押せず理由を文字で示す、足した後も開いたまま、グループはページ送り、はここで確かめる。
import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import {
  NamedAdminCandidateDialog,
  type Candidate,
  type NamedAdminCandidateDialogProps,
} from '../../shared/named-admin/NamedAdminCandidateDialog'
import { itBehavesAsUserCandidateDialog } from '../../shared/named-admin/testing/candidateDialogTests'
import { renderRoleAdmin } from './testing/renderRoleAdmin'

const PEOPLE: Candidate[] = [
  { id: 1, name: '田中 一郎', email: 'tanaka.ichiro@example.com', suspended: false },
  { id: 2, name: '鈴木 次郎', email: 'suzuki.jiro@example.com', suspended: true },
]

async function renderDialog(props: Partial<NamedAdminCandidateDialogProps> = {}) {
  const onAdd = vi.fn(() =>
    Promise.resolve({
      status: 'added' as const,
      messageKey: 'roleadmin.assign.userAdded',
      values: { name: '鈴木 次郎' },
    }),
  )
  const onClose = vi.fn()
  const search = vi.fn(() => Promise.resolve(PEOPLE))
  const view = renderRoleAdmin(
    <NamedAdminCandidateDialog
      prefix="roleadmin"
      kind="user"
      titleKey="roleadmin.candidate.userTitle"
      testId="roleadmin-candidate-user"
      noteClassName="roleadmin-physical"
      isTaken={(id) => id === 1}
      search={search}
      onAdd={onAdd}
      onClose={onClose}
      {...props}
    />,
  )
  await screen.findByRole('dialog')
  return { ...view, onAdd, onClose, search }
}

describe('CandidateDialog', () => {
  itBehavesAsUserCandidateDialog({ prefix: 'roleadmin', renderDialog })

  it('marks taken and suspended candidates in text and disables adding a taken one with a reason', async () => {
    const user = userEvent.setup()
    await renderDialog()
    await user.type(screen.getByTestId('roleadmin-candidate-input'), 'x{Enter}')
    const taken = await screen.findByTestId('roleadmin-candidate-row-1')
    const button = within(taken).getByRole('button', { name: '田中 一郎を足す' })
    expect(button).toBeDisabled()
    expect(button).toHaveAccessibleDescription('割り当て済み')
    expect(screen.getByTestId('roleadmin-candidate-row-2')).toHaveTextContent('（利用停止）')
  })

  it('keeps the dialog open after adding, and makes an unavailable candidate unpressable', async () => {
    const user = userEvent.setup()
    const onAdd = vi
      .fn()
      .mockResolvedValueOnce({ status: 'unavailable', messageKey: 'roleadmin.user.missing' })
    const { onClose } = await renderDialog({ onAdd })
    await user.type(screen.getByTestId('roleadmin-candidate-input'), 'x{Enter}')
    const row = await screen.findByTestId('roleadmin-candidate-row-2')
    await user.click(within(row).getByRole('button', { name: '鈴木 次郎を足す' }))
    expect(await screen.findByTestId('roleadmin-candidate-status')).toHaveTextContent(
      'この利用者はいません。',
    )
    expect(within(row).getByRole('button', { name: '鈴木 次郎を足す' })).toBeDisabled()
    expect(screen.getByRole('dialog')).toBeInTheDocument()
    expect(onClose).not.toHaveBeenCalled()
  })

  it('shows the failure and lets the candidate be added again after a failed add', async () => {
    const user = userEvent.setup()
    const onAdd = vi
      .fn()
      .mockResolvedValueOnce({ status: 'failed', messageKey: 'roleadmin.busy' })
      .mockResolvedValueOnce({
        status: 'added',
        messageKey: 'roleadmin.assign.userAdded',
        values: { name: '鈴木 次郎' },
      })
    await renderDialog({ onAdd })
    await user.type(screen.getByTestId('roleadmin-candidate-input'), 'x{Enter}')
    const row = await screen.findByTestId('roleadmin-candidate-row-2')
    await user.click(within(row).getByRole('button', { name: '鈴木 次郎を足す' }))
    expect(await screen.findByTestId('roleadmin-candidate-status')).toHaveTextContent(
      'ほかの操作と重なりました。',
    )
    await user.click(within(row).getByRole('button', { name: '鈴木 次郎を足す' }))
    expect(await screen.findByTestId('roleadmin-candidate-status')).toHaveTextContent(
      '鈴木 次郎さんに割り当てました。',
    )
  })

  it('pages through groups', async () => {
    const user = userEvent.setup()
    const loadPage = vi.fn((page: number) =>
      Promise.resolve({
        items: [{ id: page * 100, name: `グループ${page}` }],
        total: 25,
      }),
    )
    await renderDialog({
      kind: 'group',
      titleKey: 'roleadmin.candidate.groupTitle',
      testId: 'roleadmin-candidate-group',
      loadPage,
      search: undefined,
    })
    expect(await screen.findByText('グループ1')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: '次へ' }))
    expect(await screen.findByText('グループ2')).toBeInTheDocument()
    expect(loadPage.mock.calls.map(([page]) => page)).toEqual([1, 2])
    expect(screen.getByRole('button', { name: '次へ' })).toBeDisabled()
    expect(screen.getByTestId('roleadmin-candidate-status')).toHaveTextContent(
      '2 / 2ページ（全25件）',
    )
  })
})
