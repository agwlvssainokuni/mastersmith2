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
// グループ・ロールの名前の Modal・削除の確かめ・一覧の行の操作（NamedAdminNameDialog・NamedAdminDeleteDialog・
// NamedAdminRowActions）の共通のテスト（テストからだけ使う。画面からは読み込まない。Intent 261004-role-menu の U6 の
// D3・D4・D6〜D8、functional-spec.md の 4.2・8.1・W3.4〜W3.6、AC1.1.7、NFR1.4）。groupadmin と roleadmin の
// 名前の Modal・削除の確かめ・行の操作のテストが同じ形で写していたものを1つにし、各機能のテストのファイルが自分の違い
// （NamedAdminTestProfile）を渡して呼ぶ。部品は NamedAdminTestProfile が描く（共通の部品に機能の接頭辞を渡す形と、
// 機能の薄い包み GroupNameDialog）。
import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { axe } from 'vitest-axe'
import type { NamedAdminDeleteDialogProps } from '../NamedAdminDeleteDialog'
import type { NamedAdminNameDialogProps } from '../NamedAdminNameDialog'
import type { NamedAdminPage, NamedAdminRow } from '../useNamedAdminList'
import {
  LONG_ADMIN_NAME,
  SCRIPT_NAME,
  ZERO_WIDTH_NAME,
  type NamedAdminTestProfile,
} from './namedAdminTestProfile'

/**
 * 作成・名前の変更の Modal のテスト。画面の検査の境界（64 と 65 コードポイント、サロゲートペア、空、前後の空白、制御文字、
 * 書式文字）と、サーバーの拒否の文言の置き場、送信中の扱いを確かめる。
 */
export function describeNamedAdminNameDialog<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R>,
  C,
>(p: NamedAdminTestProfile<A, R, P, C>): void {
  const testId = (name: string) => `${p.prefix}-${name}`

  async function renderDialog(props: Partial<Omit<NamedAdminNameDialogProps, 'prefix'>> = {}) {
    const onSubmit = vi.fn()
    const onCancel = vi.fn()
    p.render(
      p.nameDialog({
        mode: 'create',
        submitting: false,
        slow: false,
        onSubmit,
        onCancel,
        ...props,
      }),
    )
    await screen.findByTestId(testId('name-input'))
    return { onSubmit, onCancel }
  }

  function nameInput(): HTMLInputElement {
    return screen.getByTestId(testId('name-input'))
  }

  describe(`${p.prefix} name dialog (NamedAdminNameDialog)`, () => {
    it('sends a name of exactly 64 code points, counting a surrogate pair as one', async () => {
      const user = userEvent.setup()
      const { onSubmit } = await renderDialog()
      const name = `${'あ'.repeat(62)}𠮷𠮷`
      await user.type(nameInput(), name)
      expect(screen.getByText('残り 0 文字')).toBeInTheDocument()
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(onSubmit).toHaveBeenCalledWith(name)
    })

    it('rejects 65 code points with the message under the field and does not send', async () => {
      const user = userEvent.setup()
      const { onSubmit } = await renderDialog()
      await user.type(nameInput(), `${LONG_ADMIN_NAME}い`)
      await user.click(screen.getByTestId(testId('name-submit')))
      const message = screen.getByText('名前は 64 文字以内で入れてください。')
      expect(nameInput()).toHaveAttribute('aria-invalid', 'true')
      expect(nameInput().getAttribute('aria-describedby')).toContain(message.id)
      expect(onSubmit).not.toHaveBeenCalled()
    })

    it('rejects an empty name', async () => {
      const user = userEvent.setup()
      const { onSubmit } = await renderDialog()
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(screen.getByText('名前を入れてください。')).toBeInTheDocument()
      expect(onSubmit).not.toHaveBeenCalled()
    })

    it('counts the length after removing surrounding white space', async () => {
      const user = userEvent.setup()
      const { onSubmit } = await renderDialog()
      const name = `　 ${LONG_ADMIN_NAME} 　`
      await user.type(nameInput(), name)
      expect(screen.getByText('残り 0 文字')).toBeInTheDocument()
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(onSubmit).toHaveBeenCalledWith(name)
    })

    it('rejects a control character and accepts a zero width space (Cf)', async () => {
      const user = userEvent.setup()
      const { onSubmit } = await renderDialog({ mode: 'rename', initialName: '営業\u0007部' })
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(screen.getByText('名前に改行などの制御文字は使えません。')).toBeInTheDocument()
      await user.clear(nameInput())
      await user.type(nameInput(), ZERO_WIDTH_NAME)
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(onSubmit).toHaveBeenCalledWith(ZERO_WIDTH_NAME)
    })

    it('shows a server rejection under the field and a busy message inside the dialog, keeping the input', async () => {
      await renderDialog({
        mode: 'rename',
        initialName: p.defaultName,
        serverProblem: `${p.prefix}.name.duplicate`,
        dialogMessage: `${p.prefix}.busy`,
      })
      const message = screen.getByText(`同じ名前の${p.noun}があります。`)
      expect(nameInput().getAttribute('aria-describedby')).toContain(message.id)
      expect(screen.getByTestId(testId('name-alert'))).toHaveTextContent(
        'ほかの操作と重なりました。少し待ってからもう一度お試しください。',
      )
      expect(nameInput()).toHaveValue(p.defaultName)
      expect(screen.getByRole('dialog')).toHaveAccessibleName('名前を変える')
    })

    it('keeps the dialog open while submitting and shows the slow notice', async () => {
      const user = userEvent.setup()
      const { onCancel, onSubmit } = await renderDialog({
        submitting: true,
        slow: true,
        initialName: p.defaultName,
      })
      expect(screen.getByTestId(testId('name-cancel'))).toBeDisabled()
      expect(screen.getByTestId(testId('name-slow'))).toHaveTextContent(
        '時間がかかっています。そのままお待ちください。',
      )
      await user.keyboard('{Escape}')
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(onCancel).not.toHaveBeenCalled()
      expect(onSubmit).not.toHaveBeenCalled()
    })

    it('calls onCancel from the cancel button and puts the first focus on the input', async () => {
      const user = userEvent.setup()
      const { onCancel } = await renderDialog()
      await waitFor(() => expect(nameInput()).toHaveFocus())
      await user.click(screen.getByTestId(testId('name-cancel')))
      expect(onCancel).toHaveBeenCalledTimes(1)
    })

    it('has no accessibility violations with an error and a 64 character name', async () => {
      await renderDialog({
        mode: 'rename',
        initialName: LONG_ADMIN_NAME,
        serverProblem: `${p.prefix}.name.noChange`,
      })
      expect(screen.getByText('今と同じ名前です。')).toBeInTheDocument()
      expect(await axe(document.body)).toHaveNoViolations()
    })
  })
}

/**
 * 削除の確かめのテスト。はじめのフォーカスは「やめる」、やめると送らない、送信中は閉じない、BUSY の文言を Modal の中に
 * 出す、名前は文字のまま出す。
 */
export function describeNamedAdminDeleteDialog<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R>,
  C,
>(p: NamedAdminTestProfile<A, R, P, C>): void {
  const testId = (name: string) => `${p.prefix}-${name}`

  async function renderDialog(props: Partial<Omit<NamedAdminDeleteDialogProps, 'prefix'>> = {}) {
    const onConfirm = vi.fn()
    const onCancel = vi.fn()
    p.render(
      p.deleteDialog({
        name: p.defaultName,
        submitting: false,
        slow: false,
        onConfirm,
        onCancel,
        ...props,
      }),
    )
    await screen.findByTestId(testId('delete-dialog'))
    return { onConfirm, onCancel }
  }

  describe(`${p.prefix} delete dialog (NamedAdminDeleteDialog)`, () => {
    it('is an alertdialog with the confirmation text and the first focus on cancel', async () => {
      await renderDialog()
      expect(screen.getByRole('alertdialog')).toHaveAccessibleName(`${p.noun}を削除する`)
      expect(screen.getByTestId(testId('delete-text'))).toHaveTextContent(
        p.deleteConfirmText(p.defaultName),
      )
      await waitFor(() => expect(screen.getByTestId(testId('delete-cancel'))).toHaveFocus())
    })

    it('does not confirm when cancelled', async () => {
      const user = userEvent.setup()
      const { onConfirm, onCancel } = await renderDialog()
      await user.click(screen.getByTestId(testId('delete-cancel')))
      expect(onCancel).toHaveBeenCalledTimes(1)
      expect(onConfirm).not.toHaveBeenCalled()
    })

    it('confirms from the delete button', async () => {
      const user = userEvent.setup()
      const { onConfirm } = await renderDialog()
      await user.click(screen.getByTestId(testId('delete-submit')))
      expect(onConfirm).toHaveBeenCalledTimes(1)
    })

    it('stays open while submitting, ignores a second press and shows the busy message', async () => {
      const user = userEvent.setup()
      const { onConfirm, onCancel } = await renderDialog({
        submitting: true,
        slow: true,
        dialogMessage: `${p.prefix}.busy`,
      })
      expect(screen.getByTestId(testId('delete-cancel'))).toBeDisabled()
      await user.keyboard('{Escape}')
      await user.click(screen.getByTestId(testId('delete-submit')))
      expect(onCancel).not.toHaveBeenCalled()
      expect(onConfirm).not.toHaveBeenCalled()
      expect(screen.getByTestId(testId('delete-alert'))).toHaveTextContent(
        'ほかの操作と重なりました。少し待ってからもう一度お試しください。',
      )
      expect(screen.getByTestId(testId('delete-slow'))).toBeInTheDocument()
    })

    it('shows a name that looks like markup as plain text', async () => {
      await renderDialog({ name: SCRIPT_NAME })
      expect(screen.getByTestId(testId('delete-text'))).toHaveTextContent(SCRIPT_NAME)
      expect(document.querySelector('script')).toBeNull()
    })

    it('has no accessibility violations with a 64 character name and a message', async () => {
      await renderDialog({ name: LONG_ADMIN_NAME, dialogMessage: `${p.prefix}.error.general` })
      expect(await axe(document.body)).toHaveNoViolations()
    })
  })
}

/**
 * 一覧の行の操作のテスト。「開く」のリンクの先と読み上げの名前、Dropdown の項目と bottom-end、busy の間はメニューを開かず
 * 選んでも呼ばないことを確かめる。行の操作の名前は見える文字で始める「操作: 〔名前〕」（Intent 261016-business-data-views の
 * U4 の D1〜D4、U4-NFR5.5・6.1）。
 */
export function describeNamedAdminRowActions<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R>,
  C,
>(p: NamedAdminTestProfile<A, R, P, C>): void {
  const actionsId = `${p.prefix}-row-actions-7`

  async function renderActions(busy = false, name = p.defaultName) {
    const onSelect = vi.fn()
    p.render(p.rowActions({ id: 7, name, busy, onSelect }))
    await screen.findByTestId(actionsId)
    return { onSelect }
  }

  describe(`${p.prefix} row actions (NamedAdminRowActions)`, () => {
    it('links "open" to the detail with the name in its accessible name', async () => {
      await renderActions()
      const link = screen.getByRole('link', { name: `${p.defaultName}を開く` })
      expect(link).toHaveAttribute('href', p.detailHref(7))
      expect(link).toHaveTextContent('開く')
    })

    it('opens the menu with rename and delete and reports the choice', async () => {
      const user = userEvent.setup()
      const { onSelect } = await renderActions()
      await user.click(screen.getByRole('button', { name: `操作: ${p.defaultName}` }))
      const menu = screen.getByRole('menu')
      expect(
        within(menu)
          .getAllByRole('menuitem')
          .map((item) => item.textContent),
      ).toEqual(['名前を変える', '削除'])
      await user.click(within(menu).getByRole('menuitem', { name: '削除' }))
      expect(onSelect).toHaveBeenCalledWith('delete')
    })

    it('places the menu at bottom-end (its right edge on the trigger right edge)', async () => {
      const user = userEvent.setup()
      // jsdom は配置を計算しないため、trigger と menu の矩形を与えて、Dropdown が求めた位置で bottom-end を確かめる。
      vi.spyOn(HTMLElement.prototype, 'getBoundingClientRect').mockImplementation(function (
        this: HTMLElement,
      ) {
        const menu = this.getAttribute('role') === 'menu'
        return menu
          ? DOMRect.fromRect({ x: 0, y: 0, width: 200, height: 80 })
          : DOMRect.fromRect({ x: 300, y: 100, width: 80, height: 30 })
      })
      await renderActions()
      await user.click(screen.getByRole('button', { name: `操作: ${p.defaultName}` }))
      const menu = await screen.findByRole('menu')
      await waitFor(() => expect(menu.style.left).toBe('180px'))
    })

    it('marks the trigger busy and does not open the menu while busy', async () => {
      const user = userEvent.setup()
      const { onSelect } = await renderActions(true)
      const trigger = screen.getByRole('button', { name: `操作: ${p.defaultName}（処理中）` })
      await user.click(trigger)
      expect(screen.queryByRole('menu')).toBeNull()
      expect(onSelect).not.toHaveBeenCalled()
    })

    // 英語の「操作」のボタンの名前（見える文字で始め、処理中の後ろ書きの前に空白を置く）。辞書を引くだけのため表にする。
    it.each([
      { state: 'idle', busy: false, name: 'Actions: Sales' },
      { state: 'busy', busy: true, name: 'Actions: Sales (processing)' },
    ])('names the English trigger starting with the visible label ($state)', async (row) => {
      p.render(p.rowActions({ id: 7, name: 'Sales', busy: row.busy, onSelect: vi.fn() }), {
        languages: ['en-US'],
      })
      expect(await screen.findByRole('button', { name: row.name })).toBeInTheDocument()
    })

    it('keeps the test id and the visible text of the trigger', async () => {
      await renderActions()
      const button = screen.getByRole('button', { name: `操作: ${p.defaultName}` })
      expect(screen.getByTestId(actionsId)).toContainElement(button)
      expect(button).toHaveTextContent(/^操作$/)
    })

    it('keeps markup-like characters of the name as plain text in the name', async () => {
      await renderActions(false, '<b>営業</b> & "企画"')
      expect(screen.getByRole('button', { name: '操作: <b>営業</b> & "企画"' })).toBeInTheDocument()
      expect(screen.getByTestId(actionsId).querySelector('b')).toBeNull()
    })

    it('has no accessibility violations with a 64 character name and the menu open', async () => {
      const user = userEvent.setup()
      await renderActions(false, LONG_ADMIN_NAME)
      await user.click(screen.getByRole('button', { name: `操作: ${LONG_ADMIN_NAME}` }))
      await screen.findByRole('menu')
      // メニューは make-you-chic-ui が body の直下に描く（ランドマークの外）ため、best-practice の region の規則に当たる。
      // useradmin の UserRowActions のテストと同じく、WCAG 2.0・2.1 の A・AA の規則で確かめる（文字のコントラストは
      // jsdom で計算できないため、実際のブラウザの 140 で確かめる）。
      expect(
        await axe(document.body, {
          runOnly: { type: 'tag', values: ['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'] },
          rules: {
            'color-contrast': { enabled: false },
            'link-in-text-block': { enabled: false },
          },
        }),
      ).toHaveNoViolations()
    })
  })
}
