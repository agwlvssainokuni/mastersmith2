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
// グループ・ロールの一覧（Intent 261004-role-menu の U6、functional-spec.md の 3.1・3.4 W6.1・4.1、D5〜D9・D28〜D31、
// frontend-components.md の 2.2・8節）。groupadmin の GroupListPage と roleadmin の RoleListPage が同じ形を持っていたため、
// ここに1つにまとめた。機能ごとの違い（文言の鍵・data-testid・class の名前の接頭辞、行の ID と詳細の道、数の列）は
// NamedAdminListPageConfig で受け取る。状態と操作（API・失敗の code・使用中の知らせのリンク）は、機能のフックが
// useNamedAdminList で作って渡す（src/shared/ は src/app/ と機能を読まない）。
// 一覧の読み込み・送信の間は「〜を作る」を押しても開かないため、aria-disabled を付けて押せないことを伝える（disabled にはせず
// フォーカスを保つ。利用者の管理の［検索］と同じ形）。
// 見出し（h1）と「〜を作る」、画面の上の知らせ（Alert。成功は role="status"、拒否は role="alert" で読み上げる。1つだけ）、
// 読み込みの失敗（「もう一度」）、一覧の見出し（h2、tabIndex=-1、フォーカスの行き先）、読み込みの状態（role="status"）、
// 表を並べる。状態と操作は useNamedAdminList が持ち、この部品は値と操作を渡すだけ。403 は骨組みが受け持つため forbidden の
// 状態を持たない。名前・数は React の文字として描く（HTML として解釈しない）。表は make-you-chic-ui の Table に画面の言語の
// labels を渡す。
import { Alert, Button, Table, type TableColumn, type TableLabels } from 'make-you-chic-ui'
import { useEffect, useId, useRef } from 'react'
import { Link } from 'react-router'
import { useFeatureText } from '../i18n/useFeatureText'
import { PAGE_SIZE } from '../paging/paging'
import { NamedAdminDeleteDialog } from './NamedAdminDeleteDialog'
import { NamedAdminNameDialog } from './NamedAdminNameDialog'
import { NamedAdminRowActions } from './NamedAdminRowActions'
import type { NamedAdminListState, NamedAdminPage, NamedAdminRow } from './useNamedAdminList'
import './NamedAdmin.css'

/** 数の列（見出しは `<prefix>.column.<key>`、中身は `<prefix>.count.<key>` の文言に数を埋める） */
export interface NamedAdminCountColumn<R> {
  /** 列の鍵 */
  key: string
  /** 行の数 */
  count: (row: R) => number
}

/** 一覧の画面の機能ごとの違い */
export interface NamedAdminListPageConfig<R> {
  /** 文言の鍵・data-testid・class の名前の接頭辞（例: groupadmin） */
  prefix: string
  /** 行の ID */
  idOf: (row: R) => number
  /** 行の「開く」の先（詳細の画面の道） */
  detailPath: (id: number) => string
  /** 名前の列と操作の列の間に並べる数の列 */
  countColumns: readonly NamedAdminCountColumn<R>[]
}

export interface NamedAdminListPageProps<R extends NamedAdminRow, P extends NamedAdminPage<R>> {
  /** 一覧の状態と操作（機能のフックが useNamedAdminList で作る） */
  state: NamedAdminListState<R, P>
  /** 機能ごとの違い（モジュールの定数を渡す） */
  config: NamedAdminListPageConfig<R>
}

/** グループ・ロールの一覧 */
export function NamedAdminListPage<R extends NamedAdminRow, P extends NamedAdminPage<R>>({
  state,
  config,
}: NamedAdminListPageProps<R, P>) {
  const { prefix, idOf } = config
  const t = useFeatureText()
  const headingId = useId()
  const headingRef = useRef<HTMLHeadingElement>(null)
  const retryRef = useRef<HTMLButtonElement>(null)
  const createRef = useRef<HTMLButtonElement>(null)
  const actionRefs = useRef(new Map<number, HTMLSpanElement>())
  // Modal を閉じた後にフォーカスを戻す先（「〜を作る」か、開いた元の行の「操作」）。
  const dialogReturnRef = useRef<HTMLElement | null>(null)
  const { view, list, focusTarget, consumeFocus, dialog } = state

  useEffect(() => {
    if (focusTarget === null || view === 'loading' || view === 'reloading') {
      return
    }
    if (focusTarget.kind === 'row') {
      const button = actionRefs.current.get(focusTarget.id)?.querySelector('button')
      ;(button ?? headingRef.current)?.focus()
    } else if (focusTarget.kind === 'retry') {
      ;(retryRef.current ?? headingRef.current)?.focus()
    } else {
      headingRef.current?.focus()
    }
    consumeFocus()
  }, [focusTarget, view, consumeFocus])

  function registerActions(id: number) {
    return (element: HTMLSpanElement | null) => {
      if (element) {
        actionRefs.current.set(id, element)
      } else {
        actionRefs.current.delete(id)
      }
    }
  }

  const busy = state.loading || state.submitting
  const labels: TableLabels = {
    previousPage: t(`${prefix}.pager.prev`),
    nextPage: t(`${prefix}.pager.next`),
    selectAllRows: t(`${prefix}.table.selectAllRows`),
    selectRow: t(`${prefix}.table.selectRow`),
    emptyStatus: t(`${prefix}.table.emptyStatus`),
    toggleRowDetail: t(`${prefix}.table.toggleRowDetail`),
    pageStatus: (current, totalPages, totalCount) =>
      t(`${prefix}.pager.status`, { page: current, pages: totalPages, total: totalCount }),
  }
  const columns: TableColumn<R>[] = [
    {
      key: 'name',
      header: t(`${prefix}.column.name`),
      render: (row) => <span className={`${prefix}-wrap`}>{row.name}</span>,
    },
    ...config.countColumns.map((column): TableColumn<R> => ({
      key: column.key,
      header: t(`${prefix}.column.${column.key}`),
      render: (row) => (
        <span className={`${prefix}-nowrap`}>
          {t(`${prefix}.count.${column.key}`, { count: column.count(row) })}
        </span>
      ),
    })),
    {
      key: 'actions',
      header: t(`${prefix}.column.actions`),
      render: (row) => (
        <NamedAdminRowActions
          prefix={prefix}
          id={idOf(row)}
          name={row.name}
          detailPath={config.detailPath(idOf(row))}
          busy={busy}
          containerRef={registerActions(idOf(row))}
          onSelect={(action) => {
            dialogReturnRef.current =
              actionRefs.current.get(idOf(row))?.querySelector('button') ?? null
            if (action === 'rename') {
              state.openRename(row)
            } else {
              state.openDelete(row)
            }
          }}
        />
      ),
    },
  ]

  function handlePageChange(next: number): void {
    if (busy) {
      // Table にページ送りを押せなくする口が無いため、読み直しの間の押下はここで捨てる（D5）。
      return
    }
    state.goToPage(next, next < state.page ? 'prev' : 'next')
  }

  const showTable = list !== null && (view === 'populated' || view === 'reloading')
  const statusText =
    view === 'loading'
      ? t(`${prefix}.list.loading`)
      : view === 'reloading'
        ? t(`${prefix}.list.reloading`)
        : state.liveMessage
  const statusVisible = view === 'loading' || view === 'reloading'
  const notice = state.notice

  return (
    <div className={`${prefix}-page`} data-testid={`${prefix}-list-page`}>
      <div className={`${prefix}-page-header`}>
        <h1 className={`${prefix}-heading`}>{t(`${prefix}.title`)}</h1>
        <Button
          ref={createRef}
          variant="primary"
          onClick={() => {
            dialogReturnRef.current = createRef.current
            state.openCreate()
          }}
          aria-disabled={busy || undefined}
          data-testid={`${prefix}-create`}
        >
          {t(`${prefix}.action.create`)}
        </Button>
      </div>
      <div className={`${prefix}-notice`} data-testid={`${prefix}-notice`}>
        {notice !== null && (
          <Alert
            variant={notice.variant}
            onDismiss={state.dismissNotice}
            dismissLabel={t(`${prefix}.action.dismiss`)}
          >
            <span className={`${prefix}-wrap`}>{t(notice.key, notice.values)}</span>
            {notice.inUseLink !== undefined && (
              <>
                {' '}
                <Link
                  to={notice.inUseLink}
                  className={`${prefix}-link`}
                  data-testid={`${prefix}-inuse-link`}
                >
                  {t(`${prefix}.inUse.link`)}
                </Link>
              </>
            )}
          </Alert>
        )}
      </div>
      {view === 'load-error' && (
        <div className={`${prefix}-load-error`} data-testid={`${prefix}-load-error`}>
          <Alert variant="danger">{t(`${prefix}.list.loadFailed`)}</Alert>
          <div>
            <Button
              ref={retryRef}
              variant="secondary"
              onClick={state.retry}
              data-testid={`${prefix}-retry`}
            >
              {t(`${prefix}.action.retry`)}
            </Button>
          </div>
        </div>
      )}
      <section className={`${prefix}-list`} aria-labelledby={headingId}>
        <h2
          id={headingId}
          ref={headingRef}
          tabIndex={-1}
          className={`${prefix}-list-heading`}
          data-testid={`${prefix}-list-heading`}
        >
          {t(`${prefix}.list.heading`)}
        </h2>
        <p
          role="status"
          className={statusVisible ? `${prefix}-status` : `${prefix}-visually-hidden`}
          data-testid={`${prefix}-status`}
        >
          {statusText}
        </p>
        {view === 'empty' && (
          <div className={`${prefix}-empty`} data-testid={`${prefix}-empty`}>
            <p className={`${prefix}-empty-text`}>{t(`${prefix}.list.empty`)}</p>
            <div>
              <Button
                variant="secondary"
                onClick={(event) => {
                  dialogReturnRef.current = event.currentTarget
                  state.openCreate()
                }}
                aria-disabled={busy || undefined}
                data-testid={`${prefix}-empty-create`}
              >
                {t(`${prefix}.action.create`)}
              </Button>
            </div>
          </div>
        )}
        {showTable && (
          <div
            className={`${prefix}-table`}
            aria-busy={busy || undefined}
            data-testid={`${prefix}-table`}
          >
            <Table<R>
              columns={columns}
              data={list.items}
              totalCount={list.total}
              page={state.page}
              pageSize={PAGE_SIZE}
              onPageChange={handlePageChange}
              getRowId={(row) => String(idOf(row))}
              aria-label={t(`${prefix}.list.heading`)}
              labels={labels}
            />
          </div>
        )}
      </section>
      {(dialog.kind === 'create' || dialog.kind === 'rename') && (
        <NamedAdminNameDialog
          prefix={prefix}
          // 開くたびに入力を初めから作る（名前の変更は今の名前から）。
          key={dialog.kind === 'rename' ? `rename-${idOf(dialog.row)}` : 'create'}
          mode={dialog.kind}
          initialName={dialog.kind === 'rename' ? dialog.row.name : ''}
          submitting={state.submitting}
          slow={state.slow}
          serverProblem={state.nameProblem ?? undefined}
          dialogMessage={state.dialogMessage ?? undefined}
          onSubmit={state.submitName}
          onChange={state.changeName}
          onCancel={state.closeDialog}
          finalFocusRef={dialogReturnRef}
        />
      )}
      {dialog.kind === 'delete' && (
        <NamedAdminDeleteDialog
          prefix={prefix}
          name={dialog.row.name}
          submitting={state.submitting}
          slow={state.slow}
          dialogMessage={state.dialogMessage ?? undefined}
          onConfirm={state.confirmDelete}
          onCancel={state.closeDialog}
          finalFocusRef={dialogReturnRef}
        />
      )}
    </div>
  )
}
