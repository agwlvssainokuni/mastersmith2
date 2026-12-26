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
// S3 行の作成・S4 行の更新（Intent 261016-business-data-views の U3 の L7、D19〜D25a・D2・D3・D4・F4・F6・F7・F8、
// frontend-components.md の 4節、interaction-spec.md の BusinessDataFormPage、mockups.md の 4節、AC2.1.x・AC2.2.x・AC2.4.x）。
// - 作成は `/tables/new`、更新は `/tables/edit`（主キーは履歴の状態の印 rowToken で記憶から引く。D2）。どちらもこの画面で、
//   道で作成か更新かを決める（registration の同じ lazy）。
// - フォームは定義の詳細のカラムから作る（D19）。入力にするのは作成の editableOnCreate・更新の editableOnUpdate（省略した
//   値のカラムを除く）で、ほかは更新では読み取りで出す。部品は formPart に従い、BIGINT・DECIMAL は文字の入力。
// - 送る本文は formDiff（D20）、画面の検証は formValidation（D21）。誤りは誤りのまとめ（role="alert"）へフォーカスを移し、
//   各入力に FormField の aria-invalid・aria-describedby で結ぶ。入力は消さない（D22）。必須は印と文、aria-required を付ける。
// - 保存中は保存・やめるを押せなくし「保存しています…」、5 秒で「時間がかかっています」（D23）。
// - 保存の成功: markClean() → 切り替えの確かめを外す → 移動 → Toast（D24・D25）。作成で key があればその行の詳細へ、
//   無ければ一覧へ。更新は詳細へ戻る。
//   保存の最中に画面を離れていたら（サイドバー・戻る・作業ロールの切り替え）、届いた結果では何もしない（R-01）。
// - 保存の結果が分からない（D4: A）: 入力を残し、文と確かめる入口（作成は一覧、更新はその行を開き直す）を出す。もう一度押すと
//   「保存済みかもしれません」の確かめ（はじめのフォーカスは「やめる」）を経て送る。
// - 書き込みの 403（D3: A）: S6 の 403 の表示に替え、tables.problem.writeForbidden を出す。入力は捨てる（RQ5: A）。
// - 作業ロールが変わったら（D2: A）、同じテーブルの一覧へ置き換えて移る。変更のある間は、作業ロールの切り替えの前に確かめる（D25a）。
// - 定義が変わったら（F6）、今も入力できるカラムの入力だけを残し、入力できなくなったカラムの変更を捨てて知らせる。
// - 入力には autocomplete="off"（password は new-password）を付ける。行の値を data-testid・id・document.title に入れない。
// - 他テーブル参照（Intent 261029-reference-lookup-cleanup の U3、D1・D2・D5・D13〜D15・D18・D19・D31〜D35）:
//   定義は用途（作成 CREATE・更新 UPDATE）つきで開くたびに読む。カラムごとの部品は ReferenceColumnField（chooseFieldKind）で
//   選ぶ。入力不可の参照の項目は送る本文・変更の有無・画面の検証から外し（D15）、作成の必須の入力不可の項目は保存の前の
//   検証で D13 の文の誤りにして送らない。項目の誤りの文は referenceErrorKey で選ぶ（D31・D32）。LOOKUP のラベルは
//   useReferenceLabels と画面の状態に持つ（D18・D19）。定義の読み直しの後は、入力不可に変わった項目の入力を捨てる（D35）。
// - 日時（Intent 261102-timezone-ui-polish の U4、計画 Step 13、D10〜D22・D35、NFR 設計の Q1: A、W2）:
//   定義の詳細のカラム（参照のラベル・ピッカーを含む）に時点を表す型があるときは、表示のタイムゾーンが ready になってから
//   フォームを開き、そのときのタイムゾーンをフォームに固定する（開いている間に変わっても、入れた文字の意味を変えない。D12）。
//   読み込みの失敗の間はフォームを開かず、読み込み中の表示の位置に「再読み込み」の帯を出し、再読み込みが成功したら開く（Q1: A）。
//   日時の文字の欄（dateTimeInputKind）は DateTimeField。確かめは欄を離れたとき・保存の押下・2択の選択のときだけで、
//   夏時間で2回ある時刻は、作成の欄と更新で変えた欄に2択を出す（D21・D22）。文字を書き換えると2択の選択を解く。
//   案内の今の時差は、画面を開いたときに1回だけ取った今の時刻（now。テストで差し替える）で決める。
// - 分けたもの: 道・定義・行・入力の状態と離れるときの確かめは useBusinessDataForm（入力の起点の作り直しの判定は
//   reconcileForm）、欄を離れたときの確かめと誤りの文は formFieldErrors、保存の流れは useFormSubmit、カラムごとの欄は
//   BusinessDataFormField、門・見出し・誤りのまとめ・知らせ・下のボタン・離れるときの確かめのダイアログは
//   BusinessDataFormChrome、「保存済みかもしれません」の確かめは MaybeSavedModal。
import { useToast } from 'make-you-chic-ui'
import { useEffect, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useNavigate } from 'react-router'
import {
  FormActions,
  FormErrorSummary,
  FormHeading,
  FormLeaveDialog,
  FormNotices,
  formGate,
} from './BusinessDataFormChrome'
import { BusinessDataFormFields } from './BusinessDataFormField'
import { hasFormChanges, type FormMode } from './formDiff'
import { useFormErrorText } from './formFieldErrors'
import { MaybeSavedModal } from './MaybeSavedModal'
import { readProblemMessageKey } from './problemMessage'
import { useForbiddenFollowUp, useWorkRoleKey } from './tableHookSupport'
import { useBusinessDataFormState, useFormLeaveGuards, useFormRoute } from './useBusinessDataForm'
import { useFormSubmit } from './useFormSubmit'
import { useRowWrite, type RowWriteApi } from './useRowWrite'
import { useScreenPresence } from './useScreenPresence'
import './tablesCommon.css'
import './BusinessDataFormPage.css'

/** 今の時刻を返す（既定。テストで差し替える） */
const systemNow = (): Date => new Date()

export interface BusinessDataFormPageProps {
  /** 作成か更新か（無ければ道で決める） */
  mode?: FormMode
  /** 書き込みの API（テストで差し替える） */
  api?: RowWriteApi
  /** 今の時刻を返す関数（日時の案内の今の時差に使う。開いたときに1回だけ呼ぶ。テストで差し替える） */
  now?: () => Date
}

/** S3 行の作成・S4 行の更新 */
export function BusinessDataFormPage({
  mode: forcedMode,
  api,
  now = systemNow,
}: BusinessDataFormPageProps) {
  const { t } = useTranslation()
  const toast = useToast()
  const navigate = useNavigate()
  const beginPresence = useScreenPresence()
  const route = useFormRoute(forcedMode)
  const { mode, ref, listPath } = route
  const { settled, roleId } = useWorkRoleKey()
  const followUp = useForbiddenFollowUp()
  const write = useRowWrite(ref ?? { schemaName: '', tableName: '' }, api)
  // 効果の順（定義・行の読み込み → 一覧へ移る → ラベル → 離れるときの確かめ → フォーカス）を、フックを呼ぶ順で保つ
  const state = useBusinessDataFormState({ route, settled, roleId, navigate, now })
  const { definitionState, definition, form, columns, truncated, locked, fixedTimeZone } = state
  const [summaryFocus, setSummaryFocus] = useState(0)
  const headingRef = useRef<HTMLHeadingElement | null>(null)
  const summaryRef = useRef<HTMLDivElement | null>(null)
  const fieldsRef = useRef<HTMLDivElement | null>(null)
  const guards = useFormLeaveGuards({
    dirty: state.dirty,
    discard: state.discard,
    version: form?.version ?? 0,
  })

  // 開いたら見出しへ、誤りのまとめを出したらまとめへフォーカスを移す（D22）。
  const formReady = form !== null
  useEffect(() => {
    if (formReady) {
      headingRef.current?.focus()
    }
  }, [formReady])
  useEffect(() => {
    if (summaryFocus > 0) {
      summaryRef.current?.focus()
    }
  }, [summaryFocus])

  // 保存の流れ（送る本文・検証・送信・結果の扱い。D20〜D25・D3・D4・F6・R-01）
  const { unknown, maybeOpen, save, sendAgain, setMaybeOpen } = useFormSubmit({
    state,
    route: { ...route, roleId },
    effects: {
      write,
      markClean: guards.markClean,
      unregisterSwitchRef: guards.unregisterSwitchRef,
      followUp,
      beginPresence,
      setSummaryFocus,
      navigate,
      toast,
      t,
    },
  })

  const errorText = useFormErrorText(mode, truncated, fixedTimeZone)
  const gate = formGate(state, { mode, listPath, t })
  const body =
    gate !== null || definition === null || form === null ? (
      gate
    ) : (
      <>
        <FormHeading
          route={route}
          definition={definition}
          row={state.row}
          cellTimeZone={state.cellTimeZone}
          headingRef={headingRef}
        />
        <FormErrorSummary
          fieldErrors={state.fieldErrors}
          columns={columns}
          errorText={errorText}
          summaryRef={summaryRef}
          fieldsRef={fieldsRef}
        />
        <FormNotices notice={state.notice} unknown={unknown} route={route} />
        <BusinessDataFormFields
          state={state}
          form={form}
          mode={mode}
          table={ref}
          saving={write.saving}
          errorText={errorText}
          fieldsRef={fieldsRef}
        />
        <FormActions
          route={route}
          saving={write.saving}
          slow={write.slow}
          changed={hasFormChanges(columns, mode, form.initial, form.current, truncated, locked)}
          onSave={save}
        />
      </>
    )

  return (
    <section
      className="tables-page"
      data-testid="tables-page"
      aria-busy={definition === null || form === null}
    >
      {body}
      <p className="tables-visually-hidden" aria-live="polite" data-testid="tables-live">
        {state.definitionChanged ? t('tables.definitionChanged') : ''}
        {definitionState.status === 'problem' && definitionState.failure !== null
          ? t(readProblemMessageKey(definitionState.failure.kind))
          : ''}
      </p>
      <FormLeaveDialog guards={guards} />
      {maybeOpen && (
        <MaybeSavedModal
          create={mode === 'create'}
          onCancel={() => setMaybeOpen(false)}
          onConfirm={sendAgain}
        />
      )}
    </section>
  )
}
