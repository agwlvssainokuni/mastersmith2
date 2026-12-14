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
// グループ・ロールの一覧の状態と操作（Intent 261004-role-menu の U6、functional-spec.md の 3.1・3.4・4.1・4.2・5節、
// D3〜D9・D29・D30、frontend-components.md の 2.2、L4・L5、NFR2.10・NFR2.11）。groupadmin の useGroupList と roleadmin の
// useRoleList が同じ形を持っていたため、ここに1つにまとめた。機能ごとの違い（文言の鍵の接頭辞・API の関数と道・失敗の code・
// 使用中の数・使用中の知らせのリンク）は NamedAdminListConfig で受け取る（src/shared/ は機能を読まない）。
// - 一覧の読み込みは latestLoad の世代で見分け、最後に始めた読み込みの答えだけを使う。画面を離れたら世代を進める。
// - 読み直しの間のページ送り・操作の押下は捨てる（D5）。空のページは correctedPage で最後のページを1回だけ読む。
// - 送信は useSlowNotice の run で1つずつ行い、送信の最中の2回目の押下を捨てる。5 秒で待ちの案内を出す。
// - 失敗は code と状態だけで文言を選ぶ（機能の failureMessage.ts）。403 は reportForbidden に要求の道を添えて渡し、画面は
//   独自の文言を出さない（D2）。401 は ApiClient とログインの状態に任せ、開いている Modal を閉じる。
// - Modal を閉じた後の読み直しは、Modal が閉じ終わる（背景の inert が外れ、開いた所へフォーカスが戻る）のを待ってから
//   始める（shared/modal/afterModalClosed。読み直しの後に当てるフォーカスを Modal の戻しが上書きしないため）。
// - 応答・要求の値をコンソールとブラウザの保存に出さない（D3）。
import { useCallback, useEffect, useRef, useState } from 'react'
import { responseStatus } from '../api-client/apiError'
import type { FeatureText } from '../i18n/useFeatureText'
import { createLatestLoad } from '../latest-load/latestLoad'
import { runAfterModalClosed } from '../modal/afterModalClosed'
import {
  correctedPage,
  pagerButtonDisabledAfter,
  pageRange,
  type PagerDirection,
} from '../paging/paging'
import { useSlowNotice } from '../slow-notice/useSlowNotice'

/** 一覧の1行（名前を持つ） */
export interface NamedAdminRow {
  name: string
}

/** 一覧の1ページ */
export interface NamedAdminPage<R extends NamedAdminRow> {
  items: R[]
  total: number
}

/** 一覧の画面の状態（4.1） */
export type NamedAdminListView = 'loading' | 'populated' | 'empty' | 'reloading' | 'load-error'

/** 開いている Modal（4.1 の dialog-open） */
export type NamedAdminListDialog<R> =
  { kind: 'none' } | { kind: 'create' } | { kind: 'rename'; row: R } | { kind: 'delete'; row: R }

/** 画面の上の知らせ（D30。1つだけ持ち、次の操作で置き換える） */
export interface NamedAdminListNotice {
  variant: 'success' | 'warning'
  key: string
  values?: Readonly<Record<string, string | number>>
  /** 使用中で削除を断られたときに添えるリンクの先（リンクを添える機能だけ。D9） */
  inUseLink?: string
}

/** 読み込みの後のフォーカスの行き先 */
export type NamedAdminListFocus =
  { kind: 'heading' } | { kind: 'retry' } | { kind: 'row'; id: number }

/** 名前の送信で扱う失敗の code（機能ごとの名前） */
export interface NamedAdminErrorCodes {
  /** 対象が無い（例: GROUP_NOT_FOUND） */
  notFound: string
  /** 同じ名前がある（例: GROUP_NAME_DUPLICATE） */
  nameDuplicate: string
  /** 名前が変わらない（例: GROUP_NO_CHANGE） */
  noChange: string
  /** 使用中で削除できない（例: GROUP_IN_USE） */
  inUse: string
}

/** 機能ごとの違い（A は API の関数の集まり、R は一覧の1行、P は一覧の1ページ） */
export interface NamedAdminListConfig<
  A,
  R extends NamedAdminRow,
  P extends NamedAdminPage<R> = NamedAdminPage<R>,
> {
  /** 文言の鍵の接頭辞（例: groupadmin） */
  prefix: string
  /** 対象が無いときの知らせの文言の鍵（例: groupadmin.group.missing） */
  missingKey: string
  /** 行の ID */
  idOf: (row: R) => number
  /** 作成の要求の道（403 を骨組みに渡すときに添える） */
  apiRoot: string
  /** 1件の要求の道 */
  itemPath: (id: number) => string
  /** 一覧の要求の道 */
  listPath: (page: number) => string
  /** 一覧を読む */
  list: (api: A, page: number) => Promise<P>
  /** 作る（作った名前を返す） */
  create: (api: A, name: string) => Promise<{ name: string }>
  /** 名前を変える */
  rename: (api: A, id: number, name: string) => Promise<void>
  /** 削除する */
  remove: (api: A, id: number) => Promise<void>
  /** 失敗の code の名前 */
  codes: NamedAdminErrorCodes
  /** 失敗の code（画面が扱うものだけ。ほかは undefined） */
  knownCode: (error: unknown) => string | undefined
  /** 失敗の文言の鍵 */
  failureMessageKey: (error: unknown, scene: 'name' | 'delete') => string
  /** 使用中の数（読めないときは undefined） */
  inUseCounts: (error: unknown) => Readonly<Record<string, number>> | undefined
  /** 使用中の知らせに添えるリンクの先（割り当てのタブなど。無い機能はリンクを出さない。D9） */
  inUseLinkPath?: (id: number) => string
}

/** フックが受ける口 */
export interface UseNamedAdminListOptions<A, R extends NamedAdminRow, P extends NamedAdminPage<R>> {
  /** API の関数の集まり（テストで差し替える） */
  api: A
  /** 文言を引く関数 */
  t: FeatureText
  /** 管理の画面の 403 を骨組みに渡す口（useAdminForbidden） */
  reportForbidden: (error: unknown, apiPath: string) => boolean
  /** 機能ごとの違い（モジュールの定数を渡し、描画ごとに作り直さない） */
  config: NamedAdminListConfig<A, R, P>
}

interface LoadOptions {
  focus?: NamedAdminListFocus
  pagerDirection?: PagerDirection
  retry?: boolean
}

/** 未認証の状態コード（ApiClient とログインの状態に任せる） */
const UNAUTHORIZED = 401

/** 一覧の画面の状態を導く（4.1）。 */
export function namedAdminListViewOf(
  loadState: 'loading' | 'reloading' | 'loaded' | 'failed',
  list: { items: readonly unknown[] } | null,
): NamedAdminListView {
  if (loadState === 'failed') {
    return 'load-error'
  }
  if (list === null || loadState === 'loading') {
    return 'loading'
  }
  if (loadState === 'reloading') {
    return 'reloading'
  }
  return list.items.length > 0 ? 'populated' : 'empty'
}

/** 一覧の状態と操作 */
export function useNamedAdminList<A, R extends NamedAdminRow, P extends NamedAdminPage<R>>({
  api,
  t,
  reportForbidden,
  config,
}: UseNamedAdminListOptions<A, R, P>) {
  const { prefix } = config
  const slowNotice = useSlowNotice()
  const [list, setList] = useState<P | null>(null)
  const [page, setPage] = useState(1)
  const [loadState, setLoadState] = useState<'loading' | 'reloading' | 'loaded' | 'failed'>(
    'loading',
  )
  const [dialog, setDialog] = useState<NamedAdminListDialog<R>>({ kind: 'none' })
  const [nameProblem, setNameProblem] = useState<string | null>(null)
  const [dialogMessage, setDialogMessage] = useState<string | null>(null)
  const [notice, setNotice] = useState<NamedAdminListNotice | null>(null)
  const [liveMessage, setLiveMessage] = useState('')
  const [focusTarget, setFocusTarget] = useState<NamedAdminListFocus | null>(null)

  const latest = useRef(createLatestLoad())
  const mounted = useRef(true)
  const loadingRef = useRef(false)
  const listRef = useRef<P | null>(null)
  const pageRef = useRef(1)
  const text = useRef(t)
  const forbidden = useRef(reportForbidden)
  const cancelAfterClose = useRef<(() => void) | null>(null)

  // 応答を受けた後（描画の外）で使う関数は、最新のものを参照に置く。
  useEffect(() => {
    text.current = t
    forbidden.current = reportForbidden
  }, [t, reportForbidden])

  useEffect(() => {
    const load = latest.current
    mounted.current = true
    return () => {
      // 画面を離れたら世代を進め、後から届いた答えをすべて捨てる（NFR2.11）。
      mounted.current = false
      load.invalidate()
      cancelAfterClose.current?.()
      cancelAfterClose.current = null
    }
  }, [])

  /** 401・403 を扱ったら true（呼び出し元は何もしない）。 */
  const handledCommonly = useCallback((error: unknown, apiPath: string): boolean => {
    if (responseStatus(error) === UNAUTHORIZED) {
      setDialog({ kind: 'none' })
      return true
    }
    return forbidden.current(error, apiPath)
  }, [])

  /** 一覧を読む（最後に始めた読み込みの答えだけを使う）。 */
  const load = useCallback(
    async (target: number, options: LoadOptions = {}): Promise<void> => {
      const generation = latest.current.begin()
      const isLatest = () => mounted.current && latest.current.isLatest(generation)
      loadingRef.current = true
      setLoadState(listRef.current === null ? 'loading' : 'reloading')
      let readPage = target
      try {
        let result = await config.list(api, readPage)
        if (!isLatest()) {
          return
        }
        const corrected = correctedPage(readPage, result.total, result.items.length)
        if (corrected !== undefined) {
          // 空のページの補正は1回の読み込みにつき1回まで（W3.2 の 2）。
          readPage = corrected
          result = await config.list(api, readPage)
          if (!isLatest()) {
            return
          }
        }
        listRef.current = result
        pageRef.current = readPage
        setList(result)
        setPage(readPage)
        setLoadState('loaded')
        setLiveMessage(
          result.items.length > 0
            ? text.current(`${config.prefix}.list.range`, {
                ...pageRange(readPage, result.total),
                total: result.total,
              })
            : text.current(`${config.prefix}.list.empty`),
        )
        if (options.focus !== undefined) {
          setFocusTarget(options.focus)
        } else if (
          options.pagerDirection !== undefined &&
          pagerButtonDisabledAfter(options.pagerDirection, readPage, result.total)
        ) {
          setFocusTarget({ kind: 'heading' })
        }
      } catch (error: unknown) {
        if (!isLatest()) {
          return
        }
        if (handledCommonly(error, config.listPath(readPage))) {
          setLoadState(listRef.current === null ? 'loading' : 'loaded')
          return
        }
        listRef.current = null
        setList(null)
        setLoadState('failed')
        setLiveMessage('')
        if (options.retry === true) {
          setFocusTarget({ kind: 'retry' })
        }
      } finally {
        if (latest.current.isLatest(generation)) {
          loadingRef.current = false
        }
      }
    },
    [api, config, handledCommonly],
  )

  // 画面を開いたら1ページ目を読む（W3.1）。決まった間隔の自動の読み直しはしない。
  useEffect(() => {
    void load(1)
  }, [load])

  const busy = (): boolean => loadingRef.current || slowNotice.submitting

  /** Modal を閉じる状態の更新と同じ時点で呼び、閉じ終わった後に一覧を読み直す。 */
  function reloadAfterDialogClosed(options: LoadOptions): void {
    cancelAfterClose.current?.()
    cancelAfterClose.current = runAfterModalClosed(() => {
      cancelAfterClose.current = null
      if (mounted.current) {
        void load(pageRef.current, options)
      }
    })
  }

  function goToPage(next: number, direction: PagerDirection): void {
    if (busy()) {
      return
    }
    setNotice(null)
    void load(next, { pagerDirection: direction })
  }

  function retry(): void {
    if (busy()) {
      return
    }
    setNotice(null)
    void load(pageRef.current, { focus: { kind: 'heading' }, retry: true })
  }

  function openDialog(next: NamedAdminListDialog<R>): void {
    if (busy()) {
      return
    }
    setNotice(null)
    setNameProblem(null)
    setDialogMessage(null)
    setDialog(next)
  }

  function openCreate(): void {
    openDialog({ kind: 'create' })
  }

  function openRename(row: R): void {
    openDialog({ kind: 'rename', row })
  }

  function openDelete(row: R): void {
    openDialog({ kind: 'delete', row })
  }

  function closeDialog(): void {
    if (slowNotice.submitting) {
      return
    }
    setDialog({ kind: 'none' })
  }

  /** 名前の Modal の入力が変わった（サーバーの拒否の文言を消す）。 */
  function changeName(): void {
    setNameProblem(null)
    setDialogMessage(null)
  }

  /** 対象が無かった（Modal を閉じて知らせを出し、一覧を読み直す）。 */
  function handleMissing(): void {
    setDialog({ kind: 'none' })
    setNotice({ variant: 'warning', key: config.missingKey })
    reloadAfterDialogClosed({ focus: { kind: 'heading' } })
  }

  /** 名前の送信の拒否を扱う（4.2 の rejected、W3.3 の 5・W3.4 の 2）。 */
  function handleNameFailure(error: unknown, apiPath: string): void {
    if (handledCommonly(error, apiPath)) {
      return
    }
    const code = config.knownCode(error)
    if (code === config.codes.notFound) {
      handleMissing()
      return
    }
    const key = config.failureMessageKey(error, 'name')
    if (
      code === 'VALIDATION_FAILED' ||
      code === config.codes.nameDuplicate ||
      code === config.codes.noChange
    ) {
      setNameProblem(key)
    } else {
      setDialogMessage(key)
    }
  }

  /** 名前を送る（W3.3・W3.4）。画面の検査を通った名前だけが届く。 */
  function submitName(name: string): void {
    const current = dialog
    if (current.kind !== 'create' && current.kind !== 'rename') {
      return
    }
    const apiPath =
      current.kind === 'create' ? config.apiRoot : config.itemPath(config.idOf(current.row))
    const sent = slowNotice.run(() =>
      current.kind === 'create'
        ? config.create(api, name).then((created) => created.name)
        : config.rename(api, config.idOf(current.row), name).then(() => name),
    )
    if (sent === undefined) {
      return
    }
    setNameProblem(null)
    setDialogMessage(null)
    sent.then(
      (savedName) => {
        if (!mounted.current) {
          return
        }
        setDialog({ kind: 'none' })
        setNotice({
          variant: 'success',
          key: current.kind === 'create' ? `${prefix}.result.created` : `${prefix}.result.renamed`,
          values: { name: savedName },
        })
        reloadAfterDialogClosed(
          current.kind === 'rename' ? { focus: { kind: 'row', id: config.idOf(current.row) } } : {},
        )
      },
      (error: unknown) => {
        if (mounted.current) {
          handleNameFailure(error, apiPath)
        }
      },
    )
  }

  /** 削除を送る（W3.5 の 3・4）。 */
  function confirmDelete(): void {
    const current = dialog
    if (current.kind !== 'delete') {
      return
    }
    const { row } = current
    const id = config.idOf(row)
    const sent = slowNotice.run(() => config.remove(api, id))
    if (sent === undefined) {
      return
    }
    setDialogMessage(null)
    sent.then(
      () => {
        if (!mounted.current) {
          return
        }
        setDialog({ kind: 'none' })
        setNotice({
          variant: 'success',
          key: `${prefix}.result.deleted`,
          values: { name: row.name },
        })
        reloadAfterDialogClosed({ focus: { kind: 'heading' } })
      },
      (error: unknown) => {
        if (!mounted.current || handledCommonly(error, config.itemPath(id))) {
          return
        }
        const code = config.knownCode(error)
        if (code === config.codes.inUse) {
          // 確かめを閉じ、数（と、機能によっては割り当てのタブへのリンク）を知らせに出す（D9）。数が読めないときは
          // 数を除いた文言。
          const counts = config.inUseCounts(error)
          setDialog({ kind: 'none' })
          setNotice({
            variant: 'warning',
            key: counts !== undefined ? `${prefix}.inUse` : `${prefix}.inUse.noCount`,
            values: counts !== undefined ? { name: row.name, ...counts } : { name: row.name },
            ...(config.inUseLinkPath !== undefined ? { inUseLink: config.inUseLinkPath(id) } : {}),
          })
          return
        }
        if (code === config.codes.notFound) {
          handleMissing()
          return
        }
        // BUSY（D4）とほかの失敗（D3）は確かめを開いたまま、理由を Modal の中に出す。
        setDialogMessage(config.failureMessageKey(error, 'delete'))
      },
    )
  }

  function dismissNotice(): void {
    setNotice(null)
  }

  const consumeFocus = useCallback((): void => {
    setFocusTarget(null)
  }, [])

  return {
    view: namedAdminListViewOf(loadState, list),
    list,
    page,
    dialog,
    nameProblem,
    dialogMessage,
    notice,
    liveMessage,
    focusTarget,
    submitting: slowNotice.submitting,
    slow: slowNotice.slow,
    loading: loadState === 'loading' || loadState === 'reloading',
    goToPage,
    retry,
    openCreate,
    openRename,
    openDelete,
    closeDialog,
    changeName,
    submitName,
    confirmDelete,
    dismissNotice,
    consumeFocus,
  }
}

/** 一覧の状態と操作（useNamedAdminList の戻り値） */
export type NamedAdminListState<R extends NamedAdminRow, P extends NamedAdminPage<R>> = ReturnType<
  typeof useNamedAdminList<unknown, R, P>
>
