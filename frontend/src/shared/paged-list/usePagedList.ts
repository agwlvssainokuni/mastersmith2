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
// ページ付きの管理の一覧（利用者・グループ・ロール）の読み込みの状態と読み込み。
// - 読み込みごとに世代（shared/latest-load）を進め、最後に始めた読み込みの答え（失敗を含む）だけを使う。画面を離れた後の
//   答えは捨てる（要求は止めない）。
// - 今の読む条件（ページなど）は、答えを受けたときだけ読んだ値に置き換える（送る前と失敗では書き換えない）。
// - 今のページが空で全件数が 1 以上なら、correctedPage の最後のページを読む。補正は1回の読み込みにつき1回まで。
// - 読み込みの最中の印は、最後に始めた読み込みが終わったときにだけ戻す（呼ぶ側が読み込みの最中の押下を捨てるのに使う）。
// - 画面を開いたときと read が変わったときに initial を読む。決まった間隔の読み直しはしない。
import { useCallback, useEffect, useRef, useState } from 'react'
import type { FeatureText } from '../i18n/useFeatureText'
import { createLatestLoad } from '../latest-load/latestLoad'
import {
  correctedPage,
  pageRange,
  pagerButtonDisabledAfter,
  type PagerDirection,
} from '../paging/paging'

/** 一覧の読み込みの状態 */
type PagedListLoadState = 'loading' | 'reloading' | 'loaded' | 'failed'

/** 一覧の画面の状態 */
export type PagedListView = 'loading' | 'populated' | 'empty' | 'reloading' | 'load-error'

/** 一覧の1ページ */
interface PagedListPage {
  items: readonly unknown[]
  total: number
}

/** 読み込みの後のフォーカスの行き先のうち、このフックが決めるもの */
type PagedListFocus = { kind: 'heading' } | { kind: 'retry' }

/** 読み込みの添え（F は機能ごとのフォーカスの行き先） */
export interface PagedListLoadOptions<F> {
  /** 読めた後に当てるフォーカス */
  focus?: F
  /** 押したページ送りのボタン（押せなくなったら一覧の見出しへ） */
  pagerDirection?: PagerDirection
  /** 「もう一度読み込む」から（また失敗したら「もう一度読み込む」へフォーカス） */
  retry?: boolean
}

/** フックが受ける口（T は読む条件、P は一覧の1ページ） */
export interface UsePagedListOptions<T extends { page: number }, P extends PagedListPage> {
  /** 画面を開いたときに読む条件 */
  initial: T
  /** 1ページを読む。変わると initial を読み直すため、api などが変わったときだけ作り直す（useCallback） */
  read: (target: T) => Promise<P>
  /** 文言を引く関数（件数の範囲の読み上げに使う） */
  t: FeatureText
  /** 件数の範囲の読み上げの文言の鍵 */
  rangeKey: string
  /** 行が無いときの読み上げの文言の鍵（無ければ読み上げを空にする） */
  emptyKey?: string
  /** 読めたときに機能の側で行うこと */
  onLoaded?: () => void
  /**
   * 失敗を機能の側で扱ったら true を返す（一覧と今の読む条件を前のまま残す）。false なら一覧を消して失敗の表示にする。
   * target は失敗した読み込みの条件（補正した先のページを含む）、hasList は失敗の前に一覧を持っていたか。
   */
  onFailure: (error: unknown, target: T, hasList: boolean) => boolean
}

/** 読めた後に当てるフォーカス（求めた行き先、または押したページ送りのボタンが押せなくなったら一覧の見出し）。 */
export function focusAfterLoad<F>(
  options: Pick<PagedListLoadOptions<F>, 'focus' | 'pagerDirection'>,
  page: number,
  total: number,
): F | { kind: 'heading' } | undefined {
  if (options.focus !== undefined) {
    return options.focus
  }
  return options.pagerDirection !== undefined &&
    pagerButtonDisabledAfter(options.pagerDirection, page, total)
    ? { kind: 'heading' }
    : undefined
}

function viewOf(loadState: PagedListLoadState, list: PagedListPage | null): PagedListView {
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

/** ページ付きの一覧の読み込みの状態と読み込み（F は機能ごとのフォーカスの行き先） */
export function usePagedList<T extends { page: number }, P extends PagedListPage, F>(
  options: UsePagedListOptions<T, P>,
) {
  const { read } = options
  const [list, setList] = useState<P | null>(null)
  const [target, setTarget] = useState<T>(options.initial)
  const [loadState, setLoadState] = useState<PagedListLoadState>('loading')
  const [liveMessage, setLiveMessage] = useState('')
  const [focusTarget, setFocusTarget] = useState<F | PagedListFocus | null>(null)

  const mounted = useRef(true)
  const latest = useRef(createLatestLoad())
  const loadingRef = useRef(false)
  const listRef = useRef<P | null>(null)
  const current = useRef(options.initial)
  const latestOptions = useRef(options)

  // 答えを受けた後（描画の外）で使う関数と文言の鍵は、最新のものを参照に置く。
  useEffect(() => {
    latestOptions.current = options
  })

  useEffect(() => {
    mounted.current = true
    return () => {
      mounted.current = false
    }
  }, [])

  const load = useCallback(
    async (next: T, loadOptions: PagedListLoadOptions<F> = {}): Promise<void> => {
      const generation = latest.current.begin()
      const isLatest = () => mounted.current && latest.current.isLatest(generation)
      loadingRef.current = true
      setLoadState(listRef.current === null ? 'loading' : 'reloading')
      let readTarget = next
      try {
        let result = await read(readTarget)
        if (!isLatest()) {
          return
        }
        const corrected = correctedPage(readTarget.page, result.total, result.items.length)
        if (corrected !== undefined) {
          // 補正した先も空なら、そのまま空の表示にする。
          readTarget = { ...readTarget, page: corrected }
          result = await read(readTarget)
          if (!isLatest()) {
            return
          }
        }
        const { t, rangeKey, emptyKey, onLoaded } = latestOptions.current
        current.current = readTarget
        listRef.current = result
        setTarget(readTarget)
        setList(result)
        setLoadState('loaded')
        onLoaded?.()
        const range = pageRange(readTarget.page, result.total)
        setLiveMessage(
          result.items.length > 0
            ? t(rangeKey, { ...range, total: result.total })
            : emptyKey !== undefined
              ? t(emptyKey)
              : '',
        )
        const focus = focusAfterLoad(loadOptions, readTarget.page, result.total)
        if (focus !== undefined) {
          setFocusTarget(focus)
        }
      } catch (error: unknown) {
        if (!isLatest()) {
          return
        }
        const hasList = listRef.current !== null
        if (latestOptions.current.onFailure(error, readTarget, hasList)) {
          setLoadState(hasList ? 'loaded' : 'loading')
          return
        }
        listRef.current = null
        setList(null)
        setLoadState('failed')
        setLiveMessage('')
        if (loadOptions.retry === true) {
          setFocusTarget({ kind: 'retry' })
        }
      } finally {
        if (latest.current.isLatest(generation)) {
          loadingRef.current = false
        }
      }
    },
    [read],
  )

  useEffect(() => {
    void load(latestOptions.current.initial)
  }, [load])

  const consumeFocus = useCallback(() => setFocusTarget(null), [])

  return {
    list,
    /** 最後に読めた条件 */
    target,
    view: viewOf(loadState, list),
    liveMessage,
    focusTarget,
    loading: loadState === 'loading' || loadState === 'reloading',
    mounted,
    isLoading: (): boolean => loadingRef.current,
    load,
    /** 最後に読めた条件のまま、ページだけを変えて読む */
    loadPage: (page: number, loadOptions?: PagedListLoadOptions<F>): void => {
      void load({ ...current.current, page }, loadOptions)
    },
    /** 最後に読めた条件を読み直す */
    reload: (loadOptions?: PagedListLoadOptions<F>): void => {
      void load(current.current, loadOptions)
    },
    consumeFocus,
  }
}
