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
// グループ・ロールの候補の Modal（Intent 261004-role-menu の U6 の D17・D18、functional-spec.md の W5.2・W5.3・W6.3・4.4、
// frontend-components.md の 2.2・4節・8節、AC2.1.8・AC2.2.15・AC2.2.16）。groupadmin（メンバーを足す）と roleadmin
// （利用者・グループを割り当てる）が同じ形を持っていたため、ここに1つにまとめた（2巡目 段2）。文言の鍵・data-testid・
// class の名前は機能の接頭辞（prefix）から組み、機能ごとに違う外枠の data-testid と補足の文字の class は呼ぶ側から受け取る。
// 利用者は氏名かメールアドレスの一部で検索（Enter でも、打つたびには読まない、最大 20 件）、グループは 20 件ずつのページ
// 送り。1件ずつ足し、足した後も開いたまま、その候補を済みに変えて結果を Modal の中の role="status" で伝える。済み・利用停止
// は文字で示し、済みの候補は「足す」を押せず、理由の文字と aria-describedby で結ぶ。検索の文字は画面でも上限
// （254 コードポイント）を確かめる（shared/validation/searchText、判定の正はサーバー）。閉じたら呼ぶ側が読み直す。
// 名前・メールアドレスは React の文字として描く。候補の行の `<prefix>-target`・`<prefix>-wrap` と補足の文字の class は、
// 機能の画面の CSS（詳細の画面・割り当ての画面の表と同じ見た目）が当てる。
import { Button, FormField, Modal, TextInput } from 'make-you-chic-ui'
import {
  useCallback,
  useEffect,
  useId,
  useRef,
  useState,
  type FormEvent,
  type RefObject,
} from 'react'
import { pageCount, PAGE_SIZE } from '../paging/paging'
import { checkSearchInput } from '../validation/searchText'
import { useFeatureText } from '../i18n/useFeatureText'
import './NamedAdmin.css'

/** 候補の1件 */
export interface Candidate {
  id: number
  name: string
  email?: string
  suspended?: boolean
}

/** 候補の1ページ（グループ） */
export interface CandidatePage {
  items: Candidate[]
  total: number
}

/** 足した結果 */
export interface AddResult {
  /**
   * added: 足した・taken: すでに済み・unavailable: 相手がいない・failed: ほかの失敗（もう一度押せる）・
   * handled: 骨組みが扱った（401・403。画面は独自の文言を出さない、D2）
   */
  status: 'added' | 'taken' | 'unavailable' | 'failed' | 'handled'
  /** Modal の中に出す文言の鍵 */
  messageKey: string
  values?: Readonly<Record<string, string | number>>
}

export interface NamedAdminCandidateDialogProps {
  /** 機能の接頭辞（文言の鍵・data-testid・class の名前の頭。例: groupadmin） */
  prefix: string
  /** 利用者は検索、グループはページ送り */
  kind: 'user' | 'group'
  /** 題の文言の鍵 */
  titleKey: string
  /** Modal の中の外枠の data-testid（例: groupadmin-candidate・roleadmin-candidate-user） */
  testId: string
  /** 候補の補足（メールアドレス・利用停止・済みの理由）の class（例: groupadmin-sub・roleadmin-physical） */
  noteClassName: string
  /** 開いた時点で済みか */
  isTaken: (id: number) => boolean
  /** 利用者の検索（kind が user のとき） */
  search?: (text: string) => Promise<Candidate[]>
  /** グループの1ページ（kind が group のとき） */
  loadPage?: (page: number) => Promise<CandidatePage>
  /** 1件を足す */
  onAdd: (candidate: Candidate) => Promise<AddResult>
  /** 閉じる（呼ぶ側が読み直す） */
  onClose: () => void
  /** 閉じた後にフォーカスを戻す先 */
  finalFocusRef?: RefObject<HTMLElement | null>
}

type Phase = 'idle' | 'loading' | 'results' | 'failed'

/** グループ・ロールの候補の Modal */
export function NamedAdminCandidateDialog({
  prefix,
  kind,
  titleKey,
  testId,
  noteClassName,
  isTaken,
  search,
  loadPage,
  onAdd,
  onClose,
  finalFocusRef,
}: NamedAdminCandidateDialogProps) {
  const t = useFeatureText()
  const inputRef = useRef<HTMLInputElement>(null)
  const closeRef = useRef<HTMLButtonElement>(null)
  const idPrefix = useId()
  const [input, setInput] = useState('')
  const [searchError, setSearchError] = useState<string | undefined>(undefined)
  const [phase, setPhase] = useState<Phase>(kind === 'group' ? 'loading' : 'idle')
  const [items, setItems] = useState<Candidate[]>([])
  const [page, setPage] = useState(1)
  const [total, setTotal] = useState(0)
  const [status, setStatus] = useState('')
  const [addingId, setAddingId] = useState<number | null>(null)
  const [taken, setTaken] = useState<ReadonlySet<number>>(new Set())
  const [unavailable, setUnavailable] = useState<ReadonlySet<number>>(new Set())
  const seq = useRef(0)
  const mounted = useRef(true)

  useEffect(() => {
    mounted.current = true
    return () => {
      mounted.current = false
    }
  }, [])

  const showPage = useCallback(
    async (next: number): Promise<void> => {
      if (loadPage === undefined) {
        return
      }
      seq.current += 1
      const current = seq.current
      setPhase('loading')
      try {
        const result = await loadPage(next)
        if (!mounted.current || current !== seq.current) {
          return
        }
        setItems(result.items)
        setTotal(result.total)
        setPage(next)
        setPhase('results')
        setStatus(
          t(`${prefix}.pager.status`, {
            page: next,
            pages: pageCount(result.total),
            total: result.total,
          }),
        )
      } catch {
        if (mounted.current && current === seq.current) {
          setPhase('failed')
          setStatus(t(`${prefix}.candidate.loadFailed`))
        }
      }
    },
    [loadPage, prefix, t],
  )

  // グループの候補は開いたら1ページ目を読む。状態の更新を効果の中で同期に呼ばないよう、マイクロタスクで始める。
  useEffect(() => {
    let active = true
    queueMicrotask(() => {
      if (active && kind === 'group') {
        void showPage(1)
      }
    })
    return () => {
      active = false
    }
  }, [kind, showPage])

  async function runSearch(): Promise<void> {
    if (search === undefined || phase === 'loading') {
      return
    }
    const checked = checkSearchInput(input)
    if (!checked.ok) {
      setSearchError(t(`${prefix}.candidate.searchTooLong`))
      inputRef.current?.focus()
      return
    }
    setSearchError(undefined)
    seq.current += 1
    const current = seq.current
    setPhase('loading')
    setStatus(t(`${prefix}.candidate.searching`))
    try {
      const result = await search(checked.searchText)
      if (!mounted.current || current !== seq.current) {
        return
      }
      setItems(result.slice(0, PAGE_SIZE))
      setPhase('results')
      setStatus(
        result.length > 0
          ? t(`${prefix}.candidate.results`, { count: Math.min(result.length, PAGE_SIZE) })
          : t(`${prefix}.candidate.none`),
      )
    } catch {
      if (mounted.current && current === seq.current) {
        setPhase('failed')
        setStatus(t(`${prefix}.candidate.loadFailed`))
      }
    }
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>): void {
    event.preventDefault()
    void runSearch()
  }

  async function add(candidate: Candidate): Promise<void> {
    if (addingId !== null) {
      return
    }
    setAddingId(candidate.id)
    try {
      const result = await onAdd(candidate)
      if (!mounted.current) {
        return
      }
      if (result.status === 'added' || result.status === 'taken') {
        setTaken((current) => new Set(current).add(candidate.id))
      } else if (result.status === 'unavailable') {
        setUnavailable((current) => new Set(current).add(candidate.id))
      }
      setStatus(result.status === 'handled' ? '' : t(result.messageKey, result.values))
    } finally {
      if (mounted.current) {
        setAddingId(null)
      }
    }
  }

  function handleClose(): void {
    if (addingId === null) {
      onClose()
    }
  }

  const pages = pageCount(total)

  return (
    <Modal
      open
      title={t(titleKey)}
      onClose={handleClose}
      initialFocusRef={kind === 'user' ? inputRef : closeRef}
      finalFocusRef={finalFocusRef}
      closeLabel={t(`${prefix}.action.close`)}
      closeOnBackdropClick={false}
    >
      <div className={`${prefix}-dialog`} data-testid={testId}>
        {kind === 'user' && (
          <form className={`${prefix}-candidate-search`} noValidate onSubmit={handleSubmit}>
            <FormField label={t(`${prefix}.candidate.searchLabel`)} error={searchError}>
              <TextInput
                ref={inputRef}
                type="search"
                autoComplete="off"
                value={input}
                onChange={(value) => {
                  setInput(value)
                  setSearchError(undefined)
                }}
                data-testid={`${prefix}-candidate-input`}
              />
            </FormField>
            <div>
              <Button type="submit" variant="secondary" loading={phase === 'loading'}>
                {t(`${prefix}.candidate.search`)}
              </Button>
            </div>
          </form>
        )}
        <p role="status" className={`${prefix}-status`} data-testid={`${prefix}-candidate-status`}>
          {phase === 'loading' && kind === 'group' ? t(`${prefix}.candidate.loading`) : status}
        </p>
        {items.length > 0 && phase !== 'failed' && (
          <ul className={`${prefix}-candidates`} aria-label={t(`${prefix}.candidate.list`)}>
            {items.map((candidate) => {
              const done = isTaken(candidate.id) || taken.has(candidate.id)
              const gone = unavailable.has(candidate.id)
              const reasonId = `${idPrefix}-reason-${candidate.id}`
              return (
                <li
                  key={candidate.id}
                  className={`${prefix}-candidate`}
                  data-testid={`${prefix}-candidate-row-${candidate.id}`}
                >
                  <span className={`${prefix}-target`}>
                    <span className={`${prefix}-wrap`}>{candidate.name}</span>
                    {candidate.email !== undefined && (
                      <span className={`${prefix}-wrap ${noteClassName}`}>{candidate.email}</span>
                    )}
                    {candidate.suspended === true && (
                      <span className={noteClassName}>{t(`${prefix}.suspended`)}</span>
                    )}
                    {(done || gone) && (
                      <span id={reasonId} className={noteClassName}>
                        {done ? t(`${prefix}.candidate.taken`) : t(`${prefix}.${kind}.missing`)}
                      </span>
                    )}
                  </span>
                  <Button
                    variant="secondary"
                    size="sm"
                    disabled={done || gone}
                    loading={addingId === candidate.id}
                    aria-describedby={done || gone ? reasonId : undefined}
                    aria-label={t(`${prefix}.candidate.addName`, { name: candidate.name })}
                    onClick={() => void add(candidate)}
                  >
                    {t(`${prefix}.candidate.add`)}
                  </Button>
                </li>
              )
            })}
          </ul>
        )}
        <div className={`${prefix}-dialog-actions`}>
          {kind === 'group' && pages > 1 && (
            <>
              <Button
                variant="secondary"
                size="sm"
                disabled={page <= 1 || phase === 'loading'}
                onClick={() => void showPage(page - 1)}
              >
                {t(`${prefix}.pager.prev`)}
              </Button>
              <Button
                variant="secondary"
                size="sm"
                disabled={page >= pages || phase === 'loading'}
                onClick={() => void showPage(page + 1)}
              >
                {t(`${prefix}.pager.next`)}
              </Button>
            </>
          )}
          <Button
            ref={closeRef}
            variant="secondary"
            disabled={addingId !== null}
            onClick={handleClose}
            data-testid={`${prefix}-candidate-close`}
          >
            {t(`${prefix}.action.close`)}
          </Button>
        </div>
      </div>
    </Modal>
  )
}
