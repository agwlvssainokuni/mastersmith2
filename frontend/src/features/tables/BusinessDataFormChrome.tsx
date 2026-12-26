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
// 作成・更新の画面（BusinessDataFormPage）の、欄のまわりの部品。
// - formGate: フォームの代わりに描くもの。上から順に: 書き込みの 403（入力は捨てる）・定義の読み込みの失敗・行の読み込みの
//   失敗・その操作を許されない定義・表示のタイムゾーンの読み込みの失敗（時点の欄を持つフォームは、再読み込みが成功する
//   まで開かない）・読み込み中。
// - FormHeading: 戻る入口と見出し。作成は一覧へ、更新はその行の詳細へ戻る（行の印を履歴の状態で渡す）。見出しには開いた
//   直後にフォーカスを移すため tabIndex={-1} を付ける。行の値は document.title に入れない。
// - FormErrorSummary: 誤りのまとめ（role="alert"）。各行を押すと、その欄の入力へフォーカスを移す。夏時間の2択が未選択の
//   誤りは、2択の最初の選択肢へ移す。
// - FormNotices: 保存されなかった知らせ（必要なら一覧へ戻る入口を添える）と、保存の結果が分からない帯（入力は残し、確かめる
//   入口を出す。作成は一覧、更新はその行を開き直す）。
// - FormActions: 保存中は保存・やめるを押せなくし「保存しています…」、5 秒を超えたら「時間がかかっています」を出す。変更が
//   無い間は保存を押せなくし、その理由の文を aria-describedby で結ぶ。やめるは、作成は一覧へ、更新はその行の詳細へ移る。
// - FormLeaveDialog: 変更のある間に画面を離れるときと作業ロールを切り替えるときの確かめ。
import { Alert, Button } from 'make-you-chic-ui'
import type { RefObject } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate } from 'react-router'
import { DisplayTimeZoneErrorBar } from '../../app/display-settings/DisplayTimeZoneErrorBar'
import { useDisplayLanguage } from '../../app/i18n/I18nProvider'
import { LeaveConfirmDialog } from '../../shared/unsaved-guard/LeaveConfirmDialog'
import type {
  BusinessFieldError,
  ColumnDefinition,
  RowDetail,
  TableDefinition,
} from './businessDataTypes'
import { BusinessDataProblemView } from './BusinessDataProblemView'
import type { FormMode } from './formDiff'
import type { FormErrorText } from './formFieldErrors'
import type { TopNotice } from './reconcileForm'
import { rowLabelParts, rowLabelText } from './rowLabel'
import { localizedName, useValueTexts } from './tablesText'
import type { BusinessDataFormState, FormLeaveGuards, FormRoute } from './useBusinessDataForm'
import type { FieldErrors } from './useFormSubmit'
import type { CellTimeZone } from './valueFormat'

/** 描くものを選ぶ画面の状態 */
type FormGateState = Pick<
  BusinessDataFormState,
  'forbidden' | 'definitionState' | 'detail' | 'definition' | 'form' | 'needsTimeZone' | 'time'
>

/** 描くものを選ぶ道と文言 */
interface FormGateContext {
  mode: FormMode
  listPath: string
  t: ReturnType<typeof useTranslation>['t']
}

/** その操作を許されない定義の表示 */
function NotAllowedView({ listPath, t }: Pick<FormGateContext, 'listPath' | 't'>) {
  return (
    <div className="tables-problem" data-testid="tables-problem">
      <h1 className="tables-heading" data-testid="tables-heading">
        {t('tables.form.notAllowed')}
      </h1>
      <div className="tables-actions">
        <Link className="tables-link" to={listPath}>
          {t('tables.backToList')}
        </Link>
      </div>
    </div>
  )
}

/** フォームの代わりに描くものを返す（フォームを描いてよければ null） */
export function formGate(
  state: FormGateState,
  { mode, listPath, t }: FormGateContext,
): React.JSX.Element | null {
  const { definitionState, detail, definition, form } = state
  if (state.forbidden) {
    return (
      <BusinessDataProblemView
        kind="forbidden"
        messageKey="tables.problem.writeForbidden"
        listPath={listPath}
      />
    )
  }
  if (definitionState.status === 'problem' && definitionState.failure !== null) {
    return (
      <BusinessDataProblemView
        kind={definitionState.failure.kind}
        onRetry={definitionState.retry}
        listPath={listPath}
      />
    )
  }
  if (detail.status === 'problem' && detail.failure !== null) {
    return (
      <BusinessDataProblemView
        kind={detail.failure.kind}
        onRetry={detail.retry}
        listPath={listPath}
      />
    )
  }
  if (
    definition !== null &&
    !definition.operations.includes(mode === 'create' ? 'CREATE' : 'UPDATE')
  ) {
    return <NotAllowedView listPath={listPath} t={t} />
  }
  if (form === null && state.needsTimeZone && state.time.state.status === 'error') {
    return <DisplayTimeZoneErrorBar />
  }
  if (definition === null || form === null) {
    return (
      <h1 className="tables-heading" data-testid="tables-heading">
        {t('tables.loading')}
      </h1>
    )
  }
  return null
}

/** FormHeading の引数 */
export interface FormHeadingProps {
  route: Pick<FormRoute, 'mode' | 'listPath' | 'detailPath' | 'token'>
  definition: TableDefinition
  /** 更新の今の行（作成は null） */
  row: RowDetail | null
  cellTimeZone: CellTimeZone
  headingRef: RefObject<HTMLHeadingElement | null>
}

/** 戻る入口と見出し */
export function FormHeading({
  route,
  definition,
  row,
  cellTimeZone,
  headingRef,
}: FormHeadingProps) {
  const { mode, listPath, detailPath, token } = route
  const { t } = useTranslation()
  const language = useDisplayLanguage()
  const texts = useValueTexts()
  const create = mode === 'create'
  const tableName = localizedName(definition.displayName, language, definition.table)
  const label =
    row === null
      ? ''
      : rowLabelText(rowLabelParts(definition, row.values, texts, cellTimeZone), texts)
  return (
    <>
      <Link
        className="tables-link"
        to={create ? listPath : detailPath}
        state={create ? undefined : { rowToken: token }}
        data-testid="tables-form-back"
      >
        {create ? t('tables.backToList') : t('tables.form.backToDetail')}
      </Link>
      <h1
        ref={headingRef}
        className="tables-heading"
        data-testid="tables-form-heading"
        tabIndex={-1}
      >
        {create
          ? t('tables.form.createTitle', { table: tableName })
          : t('tables.form.updateTitle', { table: tableName, label })}
      </h1>
    </>
  )
}

/** FormErrorSummary の引数 */
export interface FormErrorSummaryProps {
  fieldErrors: FieldErrors
  columns: readonly ColumnDefinition[]
  errorText: FormErrorText
  summaryRef: RefObject<HTMLDivElement | null>
  /** 欄の並びの要素（フォーカスの先を探す） */
  fieldsRef: RefObject<HTMLDivElement | null>
}

/** 誤りから、フォーカスを移す先の要素の選び方を返す */
function focusSelector(error: BusinessFieldError, index: number): string {
  if (error.reason === 'DATE_TIME_OVERLAP') {
    return `[data-testid="tables-form-datetime-c${index}-overlap"] input`
  }
  const field = `[data-testid="tables-form-field-c${index}"]`
  return `${field} input, ${field} textarea, ${field} select`
}

/** 誤りのまとめ（誤りが無ければ描かない） */
export function FormErrorSummary({
  fieldErrors,
  columns,
  errorText,
  summaryRef,
  fieldsRef,
}: FormErrorSummaryProps) {
  const { t } = useTranslation()
  const language = useDisplayLanguage()
  const errorEntries = Object.entries(fieldErrors)
  if (errorEntries.length === 0) {
    return null
  }
  return (
    <div
      ref={summaryRef}
      className="tables-form-summary"
      role="alert"
      tabIndex={-1}
      data-testid="tables-form-summary"
    >
      <p className="tables-form-summary-title">
        {t('tables.form.errorSummary', { count: errorEntries.length })}
      </p>
      <ul className="tables-form-summary-list">
        {errorEntries.map(([column, error]) => {
          const index = columns.findIndex((item) => item.column === column)
          const target = columns[index]
          const name =
            target === undefined ? '' : localizedName(target.displayName, language, column)
          const selector = focusSelector(error, index)
          return (
            <li key={column}>
              <button
                type="button"
                className="tables-text-button"
                onClick={() => fieldsRef.current?.querySelector<HTMLElement>(selector)?.focus()}
              >
                {`${name}: ${errorText(error, target)}`}
              </button>
            </li>
          )
        })}
      </ul>
    </div>
  )
}

/** FormNotices の引数 */
export interface FormNoticesProps {
  notice: TopNotice | null
  /** 保存の結果が分からなかったか */
  unknown: boolean
  route: Pick<FormRoute, 'mode' | 'listPath' | 'detailPath' | 'token'>
}

/** 保存されなかった知らせと、結果が分からない帯 */
export function FormNotices({ notice, unknown, route }: FormNoticesProps) {
  const { mode, listPath, detailPath, token } = route
  const { t } = useTranslation()
  return (
    <>
      {notice !== null && (
        <div data-testid="tables-form-notice">
          <Alert variant="danger">{notice.keys.map((key) => t(key)).join(' ')}</Alert>
          {notice.backToList && (
            <Link className="tables-link" to={listPath}>
              {t('tables.backToList')}
            </Link>
          )}
        </div>
      )}
      {unknown && (
        <div data-testid="tables-form-unknown">
          <Alert variant="warning">{t('tables.write.unknown')}</Alert>
          {mode === 'create' ? (
            <Link className="tables-link" to={listPath}>
              {t('tables.write.checkList')}
            </Link>
          ) : (
            <Link className="tables-link" to={detailPath} state={{ rowToken: token }}>
              {t('tables.write.reopen')}
            </Link>
          )}
        </div>
      )}
    </>
  )
}

/** FormActions の引数 */
export interface FormActionsProps {
  route: Pick<FormRoute, 'mode' | 'listPath' | 'detailPath' | 'token'>
  saving: boolean
  /** 5 秒を超えても答えが無いか */
  slow: boolean
  /** 変更があるか */
  changed: boolean
  onSave: () => void
}

/** 保存の状態の文と、やめる・保存のボタン */
export function FormActions({ route, saving, slow, changed, onSave }: FormActionsProps) {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const { mode, listPath, detailPath, token } = route
  return (
    <div className="tables-form-actions">
      {saving && (
        <p role="status" className="tables-text" data-testid="tables-form-status">
          {slow ? t('tables.form.slow') : t('tables.form.saving')}
        </p>
      )}
      {!changed && (
        <p className="tables-text" id="tables-form-no-change" data-testid="tables-form-no-change">
          {t('tables.form.noChange')}
        </p>
      )}
      <Button
        variant="secondary"
        disabled={saving}
        onClick={() =>
          void navigate(mode === 'create' ? listPath : detailPath, {
            state: mode === 'create' ? undefined : { rowToken: token },
          })
        }
        data-testid="tables-form-cancel"
      >
        {t('tables.form.cancel')}
      </Button>
      <Button
        variant="primary"
        disabled={!changed}
        loading={saving}
        aria-describedby={changed ? undefined : 'tables-form-no-change'}
        onClick={() => {
          if (!saving) {
            onSave()
          }
        }}
        data-testid="tables-form-save"
      >
        {t('tables.form.save')}
      </Button>
    </div>
  )
}

/** FormLeaveDialog の引数 */
export interface FormLeaveDialogProps {
  guards: Pick<FormLeaveGuards, 'confirming' | 'stay' | 'leave'>
}

/** 離れるときの確かめ（確かめの最中でなければ描かない） */
export function FormLeaveDialog({ guards }: FormLeaveDialogProps) {
  const { t } = useTranslation()
  if (!guards.confirming) {
    return null
  }
  return (
    <LeaveConfirmDialog
      onStay={guards.stay}
      onLeave={guards.leave}
      labels={{
        title: t('tables.leave.title'),
        body: t('tables.leave.body'),
        stay: t('tables.leave.stay'),
        leave: t('tables.leave.leave'),
        close: t('tables.leave.stay'),
      }}
      testIdPrefix="tables-leave"
    />
  )
}
