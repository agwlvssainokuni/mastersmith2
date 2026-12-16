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
// 確かめの Modal の骨組みのテスト（2巡目 段2）。alertdialog・はじめのフォーカスは「やめる」・本文はボタンの並びの前・
// 渡した文言と class と data-testid・押した方の口が呼ばれる・送信中は閉じず押せない・閉じた後のフォーカスの戻し先を確かめる。
// 機能の文言で描いたときの振る舞いは、各機能の確かめの Modal のテスト（ConfirmActionDialog・CancelConfirmDialog・
// ApplyConfirmDialog・DeleteConfirmModal）が確かめる。
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useRef, useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import { axe } from 'vitest-axe'
import { ConfirmDialog, type ConfirmDialogProps } from './ConfirmDialog'

async function renderDialog(props: Partial<ConfirmDialogProps> = {}) {
  const onConfirm = vi.fn()
  const onCancel = vi.fn()
  const view = render(
    <ConfirmDialog
      title="削除の確かめ"
      closeLabel="閉じる"
      busy={false}
      onConfirm={onConfirm}
      onCancel={onCancel}
      className="example-dialog"
      testId="example-dialog"
      actionsClassName="example-actions"
      cancelLabel="やめる"
      cancelTestId="example-cancel"
      confirmLabel="削除する"
      confirmTestId="example-confirm"
      confirmVariant="danger"
      {...props}
    >
      <p data-testid="example-body">元に戻せません。</p>
    </ConfirmDialog>,
  )
  await screen.findByTestId('example-dialog')
  return { ...view, onConfirm, onCancel }
}

/** 開くボタンと、閉じた後のフォーカスの戻し先を持つ画面 */
function Opener() {
  const [open, setOpen] = useState(false)
  const backRef = useRef<HTMLButtonElement>(null)
  return (
    <>
      <button type="button" onClick={() => setOpen(true)}>
        開く
      </button>
      <button type="button" ref={backRef}>
        戻し先
      </button>
      {open && (
        <ConfirmDialog
          title="確かめ"
          closeLabel="閉じる"
          busy={false}
          onConfirm={() => setOpen(false)}
          onCancel={() => setOpen(false)}
          finalFocusRef={backRef}
          className="example-dialog"
          testId="example-dialog"
          actionsClassName="example-actions"
          cancelLabel="やめる"
          cancelTestId="example-cancel"
          confirmLabel="適用する"
          confirmTestId="example-confirm"
          confirmVariant="primary"
        >
          <p>本文</p>
        </ConfirmDialog>
      )}
    </>
  )
}

describe('ConfirmDialog', () => {
  it('is an alertdialog with the body before the buttons and the first focus on cancel', async () => {
    await renderDialog()
    const dialog = screen.getByRole('alertdialog')
    expect(dialog).toHaveAccessibleName('削除の確かめ')
    const box = screen.getByTestId('example-dialog')
    expect(box).toHaveClass('example-dialog')
    expect(box.firstElementChild).toBe(screen.getByTestId('example-body'))
    expect(box.lastElementChild).toHaveClass('example-actions')
    expect(screen.getByTestId('example-cancel')).toHaveTextContent('やめる')
    expect(screen.getByTestId('example-confirm')).toHaveTextContent('削除する')
    expect(screen.getByRole('button', { name: '閉じる' })).toBeInTheDocument()
    await waitFor(() => expect(screen.getByTestId('example-cancel')).toHaveFocus())
  })

  it('cancels from the cancel button and Escape, and confirms from the confirm button', async () => {
    const user = userEvent.setup()
    const { onConfirm, onCancel } = await renderDialog()
    await user.click(screen.getByTestId('example-cancel'))
    await user.keyboard('{Escape}')
    expect(onCancel).toHaveBeenCalledTimes(2)
    expect(onConfirm).not.toHaveBeenCalled()
    await user.click(screen.getByTestId('example-confirm'))
    expect(onConfirm).toHaveBeenCalledTimes(1)
    expect(onCancel).toHaveBeenCalledTimes(2)
  })

  it('does not close or confirm while busy', async () => {
    const user = userEvent.setup()
    const { onConfirm, onCancel } = await renderDialog({ busy: true })
    expect(screen.getByTestId('example-cancel')).toBeDisabled()
    expect(screen.getByTestId('example-confirm')).toHaveAttribute('aria-busy', 'true')
    await user.keyboard('{Escape}')
    await user.click(screen.getByRole('button', { name: '閉じる' }))
    await user.click(screen.getByTestId('example-confirm'))
    expect(onCancel).not.toHaveBeenCalled()
    expect(onConfirm).not.toHaveBeenCalled()
    expect(screen.getByRole('alertdialog')).toBeInTheDocument()
  })

  it('returns the focus to the given element after closing', async () => {
    const user = userEvent.setup()
    render(<Opener />)
    await user.click(screen.getByRole('button', { name: '開く' }))
    await screen.findByTestId('example-dialog')
    await user.click(screen.getByTestId('example-confirm'))
    await waitFor(() => expect(screen.getByRole('button', { name: '戻し先' })).toHaveFocus())
  })

  it('has no accessibility violations', async () => {
    await renderDialog()
    expect(await axe(document.body)).toHaveNoViolations()
  })
})
