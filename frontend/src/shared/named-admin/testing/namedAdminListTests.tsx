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
// グループ・ロールの一覧（NamedAdminListPage・useNamedAdminList）の共通のテスト（テストからだけ使う。画面からは読み込まない。
// Intent 261004-role-menu の U6、functional-spec.md の 3.1・4.1・4.2・5節・8.1、D2・D5〜D9・D28〜D30、NFR2.10・NFR2.11）。
// groupadmin の GroupListPage.test.tsx と roleadmin の RoleListPage.test.tsx が同じ形で写していたテストを1つにし、
// 各機能のテストのファイルが自分の違い（NamedAdminTestProfile）を渡して呼ぶ。API の関数を差し替え、答えを返さない約束で
// 止めて途中の表示を見る。英語の表示（itShowsNamedAdminListInEnglish）と一覧の側の 403 の表（itPassesNamedAdminListForbidden・
// itReplacesNamedAdminListWithForbiddenView）も、各機能の英語・403 のテストのファイルから呼ぶ。
import { act, configure, screen, waitFor, within } from '@testing-library/react'
import userEvent, { type UserEvent } from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { axe } from 'vitest-axe'
import { apiError, DETAIL_MARKER } from '../../testing/apiResponses'
import { deferred } from '../../testing/deferred'
import type { NamedAdminPage, NamedAdminRow } from '../useNamedAdminList'
import {
  expectEnglishOnly,
  IMG_NAME,
  LONG_ADMIN_NAME,
  NETWORK_ERROR,
  SCRIPT_NAME,
  type NamedAdminTestProfile,
} from './namedAdminTestProfile'

/**
 * 値で解決する約束。型の引数（一覧のページ P・作った結果 C）は約束でないと型で言えず、mockResolvedValue の Awaited<P> に
 * 渡せないため、約束を作って mockReturnValue・mockImplementation に渡す。
 */
function resolved<T>(value: T): Promise<T> {
  return Promise.resolve(value)
}

/** 行の「操作」のメニューを開く */
async function openMenu(user: UserEvent, name: string) {
  await user.click(await screen.findByRole('button', { name: `操作: ${name}` }))
  return screen.findByRole('menu')
}

/** 一覧の画面の読み込み・表示・作成・名前の変更・削除のテスト */
export function describeNamedAdminListPage<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R>,
  C,
>(p: NamedAdminTestProfile<A, R, P, C>): void {
  const tableName = `${p.noun}の一覧`
  const testId = (name: string) => `${p.prefix}-${name}`

  async function renderPage(api: A) {
    const view = p.render(p.listPage(api))
    await screen.findByTestId(testId('list-page'))
    return view
  }

  /** いつも同じページを返す API */
  function listOf(page: P): A {
    const api = p.fakeApi()
    p.mocks(api).list.mockImplementation(() => resolved(page))
    return api
  }

  describe(`${p.prefix} list page (NamedAdminListPage)`, () => {
    afterEach(() => {
      configure({ reactStrictMode: false })
      vi.useRealTimers()
    })

    it('names the row actions with the visible label without extra list requests', async () => {
      const rows = p.rowsOf(3)
      const api = listOf(p.pageOf(rows))
      await renderPage(api)
      await waitFor(() =>
        expect(screen.getByRole('button', { name: `操作: ${rows[1].name}` })).toBeInTheDocument(),
      )
      expect(screen.getAllByRole('button', { name: /^操作: / })).toHaveLength(3)
      expect(p.mocks(api).list).toHaveBeenCalledTimes(1)
    })

    it('shows the rows in server order with counts, and names that look like markup as text', async () => {
      const api = listOf(p.pageOf(p.sampleRows()))
      await renderPage(api)
      const table = await screen.findByRole('table', { name: tableName })
      const rows = within(table).getAllByRole('row').slice(1)
      expect(rows).toHaveLength(7)
      expect(rows[0]).toHaveTextContent(p.defaultName)
      expect(rows[0]).toHaveTextContent('2 人')
      expect(within(table).getByText(SCRIPT_NAME)).toBeInTheDocument()
      expect(within(table).getByText(IMG_NAME)).toBeInTheDocument()
      expect(document.querySelector('script')).toBeNull()
      expect(document.querySelector('img')).toBeNull()
      expect(screen.getByTestId(testId('status'))).toHaveTextContent('1〜7 件目 / 全 7 件')
      expect(p.mocks(api).list).toHaveBeenCalledWith(1)
    })

    it('shows the empty guide with a create button when the list is empty', async () => {
      const user = userEvent.setup()
      await renderPage(listOf(p.pageOf([])))
      expect(await screen.findByTestId(testId('empty'))).toHaveTextContent(
        `${p.noun}がありません。`,
      )
      await user.click(screen.getByTestId(testId('empty-create')))
      expect(await screen.findByRole('dialog', { name: `${p.noun}を作る` })).toBeInTheDocument()
    })

    it('marks "create" unavailable while the list loads and opens nothing on a click there', async () => {
      const user = userEvent.setup()
      const api = p.fakeApi()
      const first = deferred<P>()
      p.mocks(api).list.mockReturnValueOnce(first.promise)
      await renderPage(api)
      const create = screen.getByTestId(testId('create'))
      expect(create).toHaveAttribute('aria-disabled', 'true')
      await user.click(create)
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
      await act(async () => first.resolve(p.pageOf([])))
      await waitFor(() => expect(create).not.toHaveAttribute('aria-disabled'))
      expect(screen.getByTestId(testId('empty-create'))).not.toHaveAttribute('aria-disabled')
      await user.click(create)
      expect(await screen.findByRole('dialog', { name: `${p.noun}を作る` })).toBeInTheDocument()
    })

    it('shows the load failure and reloads with "retry", moving focus to the heading', async () => {
      const user = userEvent.setup()
      const api = p.fakeApi()
      p.mocks(api)
        .list.mockRejectedValueOnce(NETWORK_ERROR)
        .mockReturnValueOnce(resolved(p.pageOf([p.rowOf()])))
      await renderPage(api)
      expect(await screen.findByTestId(testId('load-error'))).toHaveTextContent(
        '読み込めませんでした。',
      )
      await user.click(screen.getByTestId(testId('retry')))
      expect(await screen.findByRole('table', { name: tableName })).toBeInTheDocument()
      await waitFor(() => expect(screen.getByTestId(testId('list-heading'))).toHaveFocus())
    })

    it('pages forward, drops a second press while reloading, and moves focus when the button disappears', async () => {
      const user = userEvent.setup()
      const api = p.fakeApi()
      const { list } = p.mocks(api)
      const second = deferred<P>()
      list
        .mockReturnValueOnce(resolved(p.pageOf(p.rowsOf(20), { total: 25 })))
        .mockReturnValueOnce(second.promise)
      await renderPage(api)
      await screen.findByRole('table', { name: tableName })
      await user.click(screen.getByRole('button', { name: '次へ' }))
      await user.click(screen.getByRole('button', { name: '次へ' }))
      expect(list.mock.calls.map(([page]) => page)).toEqual([1, 2])
      await act(async () => {
        second.resolve(p.pageOf(p.rowsOf(5, 21), { page: 2, total: 25 }))
        await second.promise
      })
      await waitFor(() =>
        expect(screen.getByTestId(testId('status'))).toHaveTextContent('21〜25 件目 / 全 25 件'),
      )
      await waitFor(() => expect(screen.getByTestId(testId('list-heading'))).toHaveFocus())
    })

    it('reads the last page once when the requested page has become empty', async () => {
      const user = userEvent.setup()
      const api = p.fakeApi()
      const { list } = p.mocks(api)
      list
        .mockReturnValueOnce(resolved(p.pageOf(p.rowsOf(20), { total: 25 })))
        .mockReturnValueOnce(resolved(p.pageOf([], { page: 2, total: 20 })))
        .mockReturnValueOnce(resolved(p.pageOf(p.rowsOf(20), { page: 1, total: 20 })))
      await renderPage(api)
      await screen.findByRole('table', { name: tableName })
      await user.click(screen.getByRole('button', { name: '次へ' }))
      await waitFor(() =>
        expect(screen.getByTestId(testId('status'))).toHaveTextContent('1〜20 件目 / 全 20 件'),
      )
      expect(list.mock.calls.map(([page]) => page)).toEqual([1, 2, 1])
    })

    it('creates an item, closes the dialog, announces it and reloads the current page', async () => {
      const user = userEvent.setup()
      const api = listOf(p.pageOf([p.rowOf()]))
      const { create, list } = p.mocks(api)
      create.mockImplementation(() => resolved(p.createdOf('総務')))
      await renderPage(api)
      await user.click(await screen.findByTestId(testId('create')))
      await user.type(await screen.findByTestId(testId('name-input')), '総務')
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(create).toHaveBeenCalledWith('総務')
      await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull())
      expect(await screen.findByTestId(testId('notice'))).toHaveTextContent(
        `${p.noun}「総務」を作りました。`,
      )
      await waitFor(() => expect(list).toHaveBeenCalledTimes(2))
    })

    it('keeps the dialog and the input on a duplicate name or BUSY, and never shows the detail', async () => {
      const user = userEvent.setup()
      const api = listOf(p.pageOf([p.rowOf()]))
      p.mocks(api)
        .create.mockRejectedValueOnce(apiError(409, `${p.codePrefix}_NAME_DUPLICATE`))
        .mockRejectedValueOnce(apiError(409, `${p.codePrefix}_BUSY`))
      await renderPage(api)
      await user.click(await screen.findByTestId(testId('create')))
      const input = await screen.findByTestId(testId('name-input'))
      await user.type(input, p.defaultName)
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(await screen.findByText(`同じ名前の${p.noun}があります。`)).toBeInTheDocument()
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(await screen.findByTestId(testId('name-alert'))).toHaveTextContent(
        'ほかの操作と重なりました。',
      )
      expect(screen.getByTestId(testId('name-input'))).toHaveValue(p.defaultName)
      expect(document.body).not.toHaveTextContent(DETAIL_MARKER)
    })

    it('sends only once when submit is pressed twice while the request is in flight', async () => {
      const user = userEvent.setup()
      const api = listOf(p.pageOf([p.rowOf()]))
      const { rename } = p.mocks(api)
      const answer = deferred<void>()
      rename.mockReturnValue(answer.promise)
      await renderPage(api)
      const menu = await openMenu(user, p.defaultName)
      await user.click(within(menu).getByRole('menuitem', { name: '名前を変える' }))
      const input = await screen.findByTestId(testId('name-input'))
      await user.clear(input)
      await user.type(input, '総務部')
      await user.click(screen.getByTestId(testId('name-submit')))
      await user.click(screen.getByTestId(testId('name-submit')))
      expect(rename).toHaveBeenCalledTimes(1)
      expect(rename).toHaveBeenCalledWith(1, '総務部')
      await act(async () => {
        answer.resolve()
        await answer.promise
      })
      expect(await screen.findByTestId(testId('notice'))).toHaveTextContent(
        `${p.noun}の名前を「総務部」に変えました。`,
      )
      await waitFor(() =>
        expect(screen.getByRole('button', { name: `操作: ${p.defaultName}` })).toHaveFocus(),
      )
    })

    it(`shows "no change" under the field, and closes and reloads on ${p.codePrefix}_NOT_FOUND`, async () => {
      const user = userEvent.setup()
      const api = listOf(p.pageOf([p.rowOf()]))
      const { rename, list } = p.mocks(api)
      rename
        .mockRejectedValueOnce(apiError(409, `${p.codePrefix}_NO_CHANGE`))
        .mockRejectedValueOnce(apiError(404, `${p.codePrefix}_NOT_FOUND`))
      await renderPage(api)
      let menu = await openMenu(user, p.defaultName)
      await user.click(within(menu).getByRole('menuitem', { name: '名前を変える' }))
      await user.click(await screen.findByTestId(testId('name-submit')))
      expect(await screen.findByText('今と同じ名前です。')).toBeInTheDocument()
      await user.click(screen.getByTestId(testId('name-submit')))
      await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull())
      expect(await screen.findByTestId(testId('notice'))).toHaveTextContent(
        `この${p.noun}はありません。`,
      )
      await waitFor(() => expect(list).toHaveBeenCalledTimes(2))
      menu = await openMenu(user, p.defaultName)
      expect(menu).toBeInTheDocument()
    })

    it('sends nothing when the delete is cancelled, and deletes after confirmation', async () => {
      const user = userEvent.setup()
      const api = listOf(p.pageOf([p.rowOf()]))
      const { remove } = p.mocks(api)
      remove.mockResolvedValue()
      await renderPage(api)
      let menu = await openMenu(user, p.defaultName)
      await user.click(within(menu).getByRole('menuitem', { name: '削除' }))
      await user.click(await screen.findByTestId(testId('delete-cancel')))
      expect(remove).not.toHaveBeenCalled()
      await waitFor(() =>
        expect(screen.getByRole('button', { name: `操作: ${p.defaultName}` })).toHaveFocus(),
      )
      menu = await openMenu(user, p.defaultName)
      await user.click(within(menu).getByRole('menuitem', { name: '削除' }))
      await user.click(await screen.findByTestId(testId('delete-submit')))
      expect(remove).toHaveBeenCalledWith(1)
      expect(await screen.findByTestId(testId('notice'))).toHaveTextContent(
        `${p.noun}「${p.defaultName}」を削除しました。`,
      )
      await waitFor(() => expect(screen.getByTestId(testId('list-heading'))).toHaveFocus())
    })

    it(`explains ${p.codePrefix}_IN_USE with the counts, or without counts when they cannot be read`, async () => {
      const user = userEvent.setup()
      const api = listOf(p.pageOf([p.rowOf({ id: 5 })]))
      const { remove, list } = p.mocks(api)
      remove
        .mockRejectedValueOnce(apiError(409, `${p.codePrefix}_IN_USE`, p.inUse.counts))
        .mockRejectedValueOnce(apiError(409, `${p.codePrefix}_IN_USE`, p.inUse.unreadable))
      await renderPage(api)
      for (const expected of [p.inUse.message, p.inUse.noCountMessage]) {
        const menu = await openMenu(user, p.defaultName)
        await user.click(within(menu).getByRole('menuitem', { name: '削除' }))
        await user.click(await screen.findByTestId(testId('delete-submit')))
        await waitFor(() => expect(screen.queryByRole('alertdialog')).toBeNull())
        expect(await screen.findByTestId(testId('notice'))).toHaveTextContent(expected)
        // 割り当てへのリンクは、リンクを添える機能（ロール）だけに出る。
        const link = screen.queryByTestId(testId('inuse-link'))
        if (p.inUse.linkHref === undefined) {
          expect(link).toBeNull()
        } else {
          expect(link).toHaveAttribute('href', p.inUse.linkHref(5))
        }
      }
      expect(list).toHaveBeenCalledTimes(1)
      expect(document.body).not.toHaveTextContent(DETAIL_MARKER)
    })

    it(`keeps the delete confirmation open with the busy message on ${p.codePrefix}_BUSY`, async () => {
      const user = userEvent.setup()
      const api = listOf(p.pageOf([p.rowOf()]))
      p.mocks(api).remove.mockRejectedValueOnce(apiError(409, `${p.codePrefix}_BUSY`))
      await renderPage(api)
      const menu = await openMenu(user, p.defaultName)
      await user.click(within(menu).getByRole('menuitem', { name: '削除' }))
      await user.click(await screen.findByTestId(testId('delete-submit')))
      expect(await screen.findByTestId(testId('delete-alert'))).toHaveTextContent(
        'ほかの操作と重なりました。少し待ってからもう一度お試しください。',
      )
      expect(screen.getByRole('alertdialog')).toBeInTheDocument()
    })

    it('draws only the latest answer when two loads answer in reverse order', async () => {
      // StrictMode（Testing Library の reactStrictMode で根を包む）は開いたときの効果を2回走らせるため、一覧の読み込みが
      // 2つ重なる。
      configure({ reactStrictMode: true })
      const api = p.fakeApi()
      const { list } = p.mocks(api)
      const first = deferred<P>()
      const second = deferred<P>()
      list.mockReturnValueOnce(first.promise).mockReturnValueOnce(second.promise)
      await renderPage(api)
      // 開いたときの効果で読み込みが始まるため、同期で数えずに待つ（team.md の「描画の後に反映される値は waitFor」）。
      await waitFor(() => expect(list).toHaveBeenCalledTimes(2))
      await act(async () => {
        second.resolve(p.pageOf([p.rowOf({ id: 2, name: '新しい答え' })]))
        await second.promise
      })
      expect(await screen.findByText('新しい答え')).toBeInTheDocument()
      await act(async () => {
        first.resolve(p.pageOf([p.rowOf({ id: 1, name: '古い答え' })]))
        await first.promise
      })
      expect(screen.queryByText('古い答え')).toBeNull()
      expect(screen.getByText('新しい答え')).toBeInTheDocument()
    })

    it('ignores an answer after leaving the screen and never reloads on its own', async () => {
      const api = p.fakeApi()
      const answer = deferred<P>()
      p.mocks(api).list.mockReturnValueOnce(answer.promise)
      const errors = vi.spyOn(console, 'error')
      const view = await renderPage(api)
      view.unmount()
      await act(async () => {
        answer.resolve(p.pageOf([p.rowOf()]))
        await answer.promise
      })
      expect(errors).not.toHaveBeenCalled()

      const again = listOf(p.pageOf([p.rowOf()]))
      await renderPage(again)
      await screen.findByRole('table', { name: tableName })
      vi.useFakeTimers()
      act(() => {
        vi.advanceTimersByTime(10 * 60 * 1000)
      })
      expect(p.mocks(again).list).toHaveBeenCalledTimes(1)
    })

    it('has no accessibility violations in the loading, failed and populated states', async () => {
      const loading = p.fakeApi()
      p.mocks(loading).list.mockReturnValue(new Promise<P>(() => {}))
      const loadingView = await renderPage(loading)
      expect(await axe(loadingView.container)).toHaveNoViolations()
      loadingView.unmount()

      const failedView = await renderPage(p.fakeApi())
      await screen.findByTestId(testId('load-error'))
      expect(await axe(failedView.container)).toHaveNoViolations()
      failedView.unmount()

      const shownView = await renderPage(
        listOf(p.pageOf([p.rowOf({ name: LONG_ADMIN_NAME }), ...p.sampleRows().slice(1)])),
      )
      await screen.findByRole('table', { name: tableName })
      expect(await axe(shownView.container)).toHaveNoViolations()
    })
  })
}

/**
 * 英語の表示のテスト。en で一覧・ページ送り・メニュー・削除の確かめ・
 * 使用中の知らせ・名前の Modal の文言がすべて英語で、make-you-chic-ui の部品の日本語の既定（Table の「前へ」・Modal の
 * 「閉じる」など）が出ない（名前は訳さない）。呼ぶ側の describe の中で呼ぶ。
 */
export function itShowsNamedAdminListInEnglish<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R>,
  C,
>(p: NamedAdminTestProfile<A, R, P, C>): void {
  it('shows the list, its pager, menu and dialogs in English', async () => {
    const user = userEvent.setup()
    const api = p.fakeApi()
    const { list, remove } = p.mocks(api)
    const page = p.pageOf(
      [
        p.rowOf(),
        ...Array.from({ length: 19 }, (_, index) =>
          p.rowOf({ id: index + 2, name: `item-${index + 2}` }),
        ),
      ],
      { total: 25 },
    )
    list.mockImplementation(() => resolved(page))
    remove.mockRejectedValue(apiError(409, `${p.codePrefix}_IN_USE`, p.inUse.counts))
    p.render(p.listPage(api), { languages: ['en-US'] })
    expect(
      await screen.findByRole('heading', { level: 1, name: p.english.title }),
    ).toBeInTheDocument()
    expect(await screen.findByRole('button', { name: 'Next' })).toBeInTheDocument()
    expect(screen.queryByText('前へ')).toBeNull()
    await user.click(screen.getByRole('button', { name: `Actions: ${p.defaultName}` }))
    const menu = await screen.findByRole('menu')
    expectEnglishOnly([p.defaultName])
    await user.click(within(menu).getByRole('menuitem', { name: 'Delete' }))
    expect(await screen.findByRole('alertdialog')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Close' })).toBeInTheDocument()
    expectEnglishOnly([p.defaultName])
    await user.click(screen.getByTestId(`${p.prefix}-delete-submit`))
    expect(await screen.findByTestId(`${p.prefix}-notice`)).toHaveTextContent(p.english.inUseText)
    expectEnglishOnly([p.defaultName])
    await user.click(screen.getByTestId(`${p.prefix}-create`))
    await user.click(await screen.findByTestId(`${p.prefix}-name-submit`))
    expect(await screen.findByText('Enter a name.')).toBeInTheDocument()
    expect(screen.getByRole('alert')).toBeInTheDocument()
    expectEnglishOnly([p.defaultName])
  })
}

/** 403 の表の1行（一覧の画面の側） */
interface ForbiddenListRow<A> {
  name: string
  path: string
  arrange: (api: A, forbidden: unknown) => void
  act: (user: UserEvent) => Promise<void>
}

/**
 * 一覧の画面の 403 の表。一覧の読み込みと作成・名前の変更・削除の API が
 * 403 ACCESS_DENIED を返すと、useAdminForbidden に要求の道を添えて1回渡し、画面は独自の文言を出さない。recordedPaths は、
 * 呼ぶ側のテストのファイルが useAdminForbidden を包んで記録した道（vi.mock はファイルごとのため、呼ぶ側に置く）。
 * 呼ぶ側の describe の中で呼ぶ。
 */
export function itPassesNamedAdminListForbidden<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R>,
  C,
>(p: NamedAdminTestProfile<A, R, P, C>, recordedPaths: () => readonly string[]): void {
  async function openRowMenu(user: UserEvent, item: string) {
    await user.click(await screen.findByRole('button', { name: `操作: ${p.defaultName}` }))
    await user.click(within(await screen.findByRole('menu')).getByRole('menuitem', { name: item }))
  }
  const rows: ForbiddenListRow<A>[] = [
    {
      name: `${p.screenId} list`,
      path: `${p.apiRoot}?page=1`,
      arrange: (api, forbidden) => p.mocks(api).list.mockRejectedValue(forbidden),
      act: async () => {},
    },
    {
      name: `${p.screenId} create`,
      path: p.apiRoot,
      arrange: (api, forbidden) => p.mocks(api).create.mockRejectedValue(forbidden),
      act: async (user) => {
        await user.click(await screen.findByTestId(`${p.prefix}-create`))
        await user.type(await screen.findByTestId(`${p.prefix}-name-input`), '総務部')
        await user.click(screen.getByTestId(`${p.prefix}-name-submit`))
      },
    },
    {
      name: `${p.screenId} rename`,
      path: `${p.apiRoot}/1`,
      arrange: (api, forbidden) => p.mocks(api).rename.mockRejectedValue(forbidden),
      act: async (user) => {
        await openRowMenu(user, '名前を変える')
        await user.type(await screen.findByTestId(`${p.prefix}-name-input`), '二')
        await user.click(screen.getByTestId(`${p.prefix}-name-submit`))
      },
    },
    {
      name: `${p.screenId} delete`,
      path: `${p.apiRoot}/1`,
      arrange: (api, forbidden) => p.mocks(api).remove.mockRejectedValue(forbidden),
      act: async (user) => {
        await openRowMenu(user, '削除')
        await user.click(await screen.findByTestId(`${p.prefix}-delete-submit`))
      },
    },
  ]

  it.each(rows)('$name passes the 403 with $path once', async (row) => {
    const user = userEvent.setup()
    const api = p.fakeApi()
    const page = p.pageOf([p.rowOf()])
    p.mocks(api).list.mockImplementation(() => resolved(page))
    row.arrange(api, apiError(403, 'ACCESS_DENIED'))
    p.render(p.listPage(api))
    await screen.findByTestId(`${p.prefix}-list-page`)
    await row.act(user)
    await waitFor(() => expect(recordedPaths()).toContain(row.path))
    expect(recordedPaths().filter((path) => path === row.path)).toHaveLength(1)
    // 知らせの欄（一覧の画面がいつも描く）は空のまま。
    expect(screen.getByTestId(`${p.prefix}-notice`).textContent).toBe('')
    expect(document.body).not.toHaveTextContent('操作できませんでした')
    expect(document.body).not.toHaveTextContent('読み込めませんでした')
    expect(document.body).not.toHaveTextContent(DETAIL_MARKER)
  })
}

/**
 * 骨組みの ShellLayout の中では、一覧の読み込みの 403 で画面全体が権限なしの表示に置き換わる（見出しは機能の名前）。
 * 呼ぶ側の describe の中で呼ぶ。
 */
export function itReplacesNamedAdminListWithForbiddenView<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R>,
  C,
>(p: NamedAdminTestProfile<A, R, P, C>): void {
  it('replaces the list screen with the forbidden view inside the shell', async () => {
    const api = p.fakeApi()
    p.mocks(api).list.mockRejectedValue(apiError(403, 'ACCESS_DENIED'))
    p.renderListInShell(api)
    expect(await screen.findByTestId('admin-forbidden-view')).toBeInTheDocument()
    expect(screen.getByTestId('admin-forbidden-heading')).toHaveTextContent(p.noun)
    expect(screen.queryByTestId(`${p.prefix}-list-page`)).toBeNull()
  })
}
