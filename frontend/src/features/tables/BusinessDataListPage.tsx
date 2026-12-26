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
// S1 業務データの一覧（Intent 261016-business-data-views の U3 の L7、D3・D7〜D14・F1・F2・F3・F6・F8、
// frontend-components.md の 4節、interaction-spec.md の BusinessDataListPage、AC1.1.1〜AC1.3.15、
// U3-NFR1.7・1.9・2.10・4.2・4.20・5.9・5.10、計画 4.8 の P-7・P-9）。
// - 道の引数（schema・table・item）を読み、定義（useTableDefinition）と一覧（useRowSearch）で描く。見てよいかと許す操作は
//   サーバーが判定し、画面は定義の operations に従って出すだけ。
// - 枠に tables-page、見出し（h1。テーブルの表示名）に tables-heading を引き継ぐ（P-7）。
// - 全体の件数と表示の範囲を aria-live="polite" で伝える（D12）。読み直しの間は前の表を残し aria-busy を立てる（D14）。
// - 行を開くときは、主キーを記憶に置いて意味の無い印を作り、履歴の状態に { rowToken } だけを置いて詳細へ移る（D2）。
//   移る前に押した要素（行の番号と、リンクか操作か）を一覧の状態に置き、戻ったらそこへフォーカスを戻す。
// - 開けないとき（403・404・503 など）は S6 の表示に置き換え、前の行を残さない（F8）。
// - 定義が変わったと分かったら定義を読み直し、「表示の設定が変わりました」を読み上げにも伝える（F6）。
// - 作成・更新・削除（B6）: 許す操作に CREATE があれば「作成」（行の無いテーブルの表示にも添える）。行の操作の「更新」は印を
//   作って更新の画面へ、「削除」は S5 の確かめを開き、削除できたら一覧の状態を保ったまま読み直して Toast で知らせる。
//   書き込みの 403 は S6 の 403 の表示にする（D3）。
// - 表示のタイムゾーン（Intent 261102-timezone-ui-polish の U4、計画 Step 13、D6・D9〜D11・D28、W1）: 一覧の列か検索の項目に
//   時点を表す型があるときだけ、読み込み中は今の読み込み中の表示のまま待つ（要求も送らない）。ready なら見出しの下に案内の
//   1行（一覧の列に時点があるときだけ）を出し、セルと行のラベルを表示のタイムゾーンで書式にする。読み込みの失敗では上に
//   「再読み込み」の帯を出し、時点のセルは短い文にする。表示のタイムゾーンが変わると読み込み直さずに時刻が切り替わる。
//   検索の案内の今の時差は、画面を開いたときに1回だけ取った今の時刻（now。テストで差し替える）で決める。
import { Alert, Button, useToast } from 'make-you-chic-ui'
import { useCallback, useEffect, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useLocation, useNavigate } from 'react-router'
import { DisplayTimeZoneErrorBar } from '../../app/display-settings/DisplayTimeZoneErrorBar'
import { useDisplayLanguage } from '../../app/i18n/I18nProvider'
import { toTablePath } from '../../app/navigation/tablePlaceholderPath'
import { PageSizeSelect } from '../../shared/page-size/PageSizeSelect'
import { ScrollRegion } from '../../shared/scroll-region/ScrollRegion'
import { searchRows } from './businessDataApi'
import { putRowKey, saveListState } from './businessDataStore'
import {
  PAGE_SIZES,
  type ListState,
  type PageSize,
  type SearchInputs,
  type SortKey,
} from './businessDataTypes'
import { BusinessDataProblemView } from './BusinessDataProblemView'
import { BusinessDataTable } from './BusinessDataTable'
import { DeleteConfirmModal } from './DeleteConfirmModal'
import { displayRange, isPageOverflow, previousPageFor } from './listPaging'
import { readProblemMessageKey } from './problemMessage'
import { canWriteWhenConfigured, RestrictionNotice } from './RestrictionNotice'
import { SearchPanel } from './SearchPanel'
import { countActiveConditions } from './searchConditions'
import { useForbiddenFollowUp, useTableRefFromSearch, useWorkRoleKey } from './tableHookSupport'
import { localizedName, useValueTexts } from './tablesText'
import { TimeZoneNotice } from './TimeZoneNotice'
import { useRowDeleteFlow } from './useRowDeleteFlow'
import { useRowSearch } from './useRowSearch'
import { useTableDefinition } from './useTableDefinition'
import {
  columnsNeedTimeZone,
  searchFieldsNeedTimeZone,
  useTablesTimeZone,
} from './useTablesTimeZone'
import { isInstantType } from './valueTypeTraits'
import './tablesCommon.css'
import './BusinessDataListPage.css'

/** 今の時刻を返す（既定。テストで差し替える） */
const systemNow = (): Date => new Date()

export interface BusinessDataListPageProps {
  /** 今の時刻を返す関数（検索の案内の今の時差に使う。開いたときに1回だけ呼ぶ。テストで差し替える） */
  now?: () => Date
}

/** S1 業務データの一覧 */
export function BusinessDataListPage({ now = systemNow }: BusinessDataListPageProps = {}) {
  const { t } = useTranslation()
  const language = useDisplayLanguage()
  const texts = useValueTexts()
  const { search } = useLocation()
  const navigate = useNavigate()
  const { ref, itemId } = useTableRefFromSearch(search)
  const { roleId } = useWorkRoleKey()
  const definitionState = useTableDefinition(ref)
  const { definition, reload: reloadDefinition } = definitionState
  const [definitionChanged, setDefinitionChanged] = useState(false)
  const onDefinitionStale = useCallback(() => {
    setDefinitionChanged(true)
    reloadDefinition()
  }, [reloadDefinition])
  const needsTimeZone =
    definition !== null &&
    (columnsNeedTimeZone(definition.listColumns) ||
      searchFieldsNeedTimeZone(definition.searchFields))
  const time = useTablesTimeZone(needsTimeZone)
  const [nowText] = useState(() => now().toISOString())
  const rows = useRowSearch(ref, definition, onDefinitionStale, searchRows, {
    timeZone: time.timeZone,
    waiting: time.waiting,
  })
  const { listState, setListState } = rows
  const sectionRef = useRef<HTMLElement | null>(null)
  const toast = useToast()
  const followUp = useForbiddenFollowUp()
  const [writeForbidden, setWriteForbidden] = useState(false)
  const { retry: reloadRows } = rows
  const deletion = useRowDeleteFlow({
    ref: ref ?? { schemaName: '', tableName: '' },
    definition,
    onDeleted: () => {
      reloadRows()
      toast.show({ message: t('tables.toast.deleted'), variant: 'success' })
    },
    onForbidden: () => {
      setWriteForbidden(true)
      followUp()
    },
    onDefinitionStale,
  })

  const tableName =
    definition === null ? '' : localizedName(definition.displayName, language, definition.table)
  const detailHref = ref === null ? '/' : toTablePath('row', ref, itemId)

  const change = useCallback(
    (next: Partial<ListState>) => {
      if (listState !== null) {
        setListState({ ...listState, ...next, returnFocus: undefined })
      }
    },
    [listState, setListState],
  )

  const onOpenRow = useCallback(
    (index: number, via: 'link' | 'actions') => {
      const item = rows.page?.items[index]
      if (ref === null || item === undefined || item.key === null || listState === null) {
        return
      }
      const rowToken = putRowKey(item.key, roleId)
      saveListState(ref, roleId, { ...listState, returnFocus: { index, via } })
      void navigate(toTablePath('row', ref, itemId), { state: { rowToken } })
    },
    [rows.page, ref, roleId, listState, itemId, navigate],
  )

  const onRowAction = useCallback(
    (index: number, action: 'update' | 'delete', label: string) => {
      const item = rows.page?.items[index]
      if (ref === null || item === undefined || item.key === null || listState === null) {
        return
      }
      if (action === 'delete') {
        deletion.open({ key: item.key, label, index })
        return
      }
      const rowToken = putRowKey(item.key, roleId)
      saveListState(ref, roleId, { ...listState, returnFocus: { index, via: 'actions' } })
      void navigate(toTablePath('edit', ref, itemId), { state: { rowToken } })
    },
    [rows.page, ref, roleId, listState, itemId, navigate, deletion],
  )

  const canCreate = definition !== null && definition.operations.includes('CREATE') && ref !== null
  const createButton = canCreate ? (
    <Button
      variant="primary"
      size="sm"
      onClick={() => void navigate(toTablePath('new', ref, itemId))}
      data-testid="tables-create"
    >
      {t('tables.list.create')}
    </Button>
  ) : null

  // 詳細から戻ったら、移る前に押した行のリンクか「操作」のトリガーへフォーカスを戻す（1回だけ）。
  const returnFocus = listState?.returnFocus
  const pageReady = rows.status === 'ready' && rows.page !== null
  useEffect(() => {
    if (!pageReady || returnFocus === undefined || ref === null || listState === null) {
      return
    }
    const root = sectionRef.current
    const target =
      returnFocus.via === 'link'
        ? root?.querySelector<HTMLElement>(`[data-testid="tables-row-link-r${returnFocus.index}"]`)
        : root?.querySelector<HTMLElement>(
            `[data-testid="tables-row-actions-r${returnFocus.index}"] button`,
          )
    target?.focus()
    saveListState(ref, roleId, { ...listState, returnFocus: undefined })
  }, [pageReady, returnFocus, ref, roleId, listState])

  let body: React.JSX.Element
  let announcement = ''
  let busy = false
  if (writeForbidden) {
    announcement = t('tables.problem.writeForbiddenDelete')
    body = (
      <BusinessDataProblemView kind="forbidden" messageKey="tables.problem.writeForbiddenDelete" />
    )
  } else if (definitionState.status === 'problem' && definitionState.failure !== null) {
    announcement = t(readProblemMessageKey(definitionState.failure.kind))
    body = (
      <BusinessDataProblemView
        kind={definitionState.failure.kind}
        onRetry={definitionState.retry}
      />
    )
  } else if (rows.status === 'problem' && rows.failure !== null) {
    announcement = t(readProblemMessageKey(rows.failure.kind))
    body = <BusinessDataProblemView kind={rows.failure.kind} onRetry={rows.retry} />
  } else if (definition === null || listState === null || time.waiting) {
    busy = true
    body = (
      <h1 className="tables-heading" data-testid="tables-heading">
        {t('tables.loading')}
      </h1>
    )
  } else {
    busy = rows.busy
    const page = rows.page
    const range = page === null ? null : displayRange(page.page, listState.size, page.items.length)
    const countText =
      page === null
        ? ''
        : range === null
          ? t('tables.list.countEmpty', { total: page.total })
          : t('tables.list.count', { total: page.total, from: range.from, to: range.to })
    announcement = [definitionChanged ? t('tables.definitionChanged') : '', countText]
      .filter((text) => text !== '')
      .join(' ')
    const active = countActiveConditions(definition.searchFields, listState.search)
    let content: React.JSX.Element
    if (page === null) {
      content = <p className="tables-text">{t('tables.loading')}</p>
    } else if (page.items.length === 0) {
      if (isPageOverflow(page.items.length, page.total)) {
        content = (
          <div className="tables-empty" data-testid="tables-page-overflow">
            <p className="tables-text">{t('tables.list.pageOverflow')}</p>
            <button
              type="button"
              className="tables-text-button"
              onClick={() =>
                change({ page: previousPageFor(listState.page, page.total, listState.size) })
              }
            >
              {t('tables.list.prevPage')}
            </button>
          </div>
        )
      } else if (active > 0) {
        content = (
          <div className="tables-empty" data-testid="tables-empty-filtered">
            <p className="tables-text">{t('tables.list.empty.filtered')}</p>
            <button
              type="button"
              className="tables-text-button"
              onClick={() => change({ search: {}, page: 1 })}
            >
              {t('tables.search.clear')}
            </button>
          </div>
        )
      } else {
        content = (
          <div className="tables-empty" data-testid="tables-empty-table">
            <p className="tables-text">{t('tables.list.empty.table')}</p>
            {createButton}
          </div>
        )
      }
    } else {
      content = (
        <ScrollRegion
          label={t('tables.list.regionLabel', { name: tableName })}
          testId="tables-scroll"
        >
          <BusinessDataTable
            definition={definition}
            page={page}
            sort={listState.sort}
            size={listState.size}
            busy={rows.busy}
            language={language}
            tableName={tableName}
            texts={texts}
            timeZone={time.cell}
            detailHref={detailHref}
            onSortChange={(sort: SortKey | null) => change({ sort, page: 1 })}
            onPageChange={(next: number) => change({ page: next })}
            onOpenRow={onOpenRow}
            onRowAction={onRowAction}
          />
        </ScrollRegion>
      )
    }
    body = (
      <>
        <div className="tables-title-bar">
          <h1 className="tables-heading" data-testid="tables-heading">
            {tableName}
          </h1>
          {createButton}
        </div>
        {time.state.status === 'ready' &&
          definition.listColumns.some((column) => isInstantType(column.valueType)) && (
            <TimeZoneNotice timeZone={time.state.timeZone} source={time.state.source} />
          )}
        <RestrictionNotice
          reason={definition.restrictionReason}
          writeConfigured={definition.writeConfigured}
          writeAllowed={canWriteWhenConfigured(definition)}
        />
        {rows.notice !== null && (
          <Alert variant="warning">{t(readProblemMessageKey(rows.notice.kind))}</Alert>
        )}
        {definition.searchFields.length > 0 && (
          <SearchPanel
            key={`${JSON.stringify(listState.search)}|${time.state.status}|${time.timeZone ?? ''}`}
            fields={definition.searchFields}
            columns={[...definition.listColumns, ...definition.detailColumns]}
            values={listState.search}
            serverErrors={rows.fieldErrors}
            expanded={listState.searchExpanded}
            language={language}
            texts={texts}
            timeZone={time.field}
            now={nowText}
            onSearch={(values: SearchInputs) => change({ search: values, page: 1 })}
            onClear={() => change({ search: {}, page: 1 })}
            onToggle={() => change({ searchExpanded: !listState.searchExpanded })}
          />
        )}
        <div className="tables-list-bar">
          <p className="tables-count" data-testid="tables-count">
            {countText}
          </p>
          <PageSizeSelect<PageSize>
            value={listState.size}
            options={PAGE_SIZES}
            label={t('tables.list.pageSize')}
            disabled={rows.busy}
            onChange={(size) => change({ size, page: 1 })}
          />
        </div>
        {content}
      </>
    )
  }

  return (
    <section ref={sectionRef} className="tables-page" data-testid="tables-page" aria-busy={busy}>
      {needsTimeZone && <DisplayTimeZoneErrorBar />}
      {body}
      <p className="tables-visually-hidden" aria-live="polite" data-testid="tables-live">
        {busy ? '' : announcement}
      </p>
      {deletion.target !== null && definition !== null && (
        <DeleteConfirmModal
          title={t('tables.delete.title', { table: tableName, label: deletion.target.label })}
          phase={deletion.phase}
          busy={deletion.busy}
          slow={deletion.slow}
          message={deletion.message}
          unknown={deletion.unknown}
          onCheck={() => {
            deletion.cancel()
            reloadRows()
          }}
          onCancel={deletion.cancel}
          onConfirm={deletion.confirm}
        />
      )}
    </section>
  )
}
