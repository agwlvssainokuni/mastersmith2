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
// 利用者の管理の画面の状態と操作（frontend-components.md の 3節、functional-spec.md の 4〜6節・D1〜D4・D8〜D14・D17・D20、
// performance-design.md の 2節・3節、security-design.md の 2.2・6.1）。
// - 画面の状態はこの画面の中だけで持ち、アプリ全体の置き場・ブラウザの保存・URL・履歴・コンソールに出さない（D2・D20）。
// - 一覧を読むのは、開いたとき・ページ送り・検索・検索を消す・操作と保存の応答の後・「もう一度読み込む」のときだけ。
//   読み込み（最後の答えだけを使う・今のページと検索の文字は応答 200 のときだけ置き換える・空のページの補正・読み込みの
//   最中の印）は shared/paged-list の usePagedList が持つ。古い答えは useAdminForbidden にも渡さない。
// - 二重の送信を参照で防ぐ（D13 の (3)）。読み込みの最中（usePagedList）・送信の最中（submittingRef）の押下を捨て、
//   submittingRef は立てた関数の finally で必ず戻す（PD 3.2、R-03）。
// - 失敗の扱いは handledCommonly の1か所に集め（一覧は usePagedList の onFailure から呼ぶ）、401 → 権限が無い（useAdminForbidden）→ 場面ごとの順に行う（D11・D12、SD 2.2）。
// - 送信から 5 秒を過ぎたら「時間がかかっています」を出す。時間で要求を打ち切らない（D14）。
// - 自分の行の保存が成功したら、反映（applyOwnProfile）→ Toast（送った言語で引く）→ 読み直しの順に行う（D17・W8、R-02）。
import { useToast } from 'make-you-chic-ui'
import { useCallback, useEffect, useRef, useState } from 'react'
import type { ApplyOwnProfileInput } from '../../app/display-settings/useApplyOwnProfile'
import { readFieldErrors } from '../../shared/api-client/fieldErrors'
import { trimDisplayName } from '../../shared/validation/codePoints'
import { checkSearchInput } from '../../shared/validation/searchText'
import { usePagedList, type PagedListView } from '../../shared/paged-list/usePagedList'
import { useSlowNotice } from '../../shared/slow-notice/useSlowNotice'
import type { PagerDirection } from '../../shared/paging/paging'
import type { AdminUser, AdminUserPage, UserLanguage } from './api/types'
import {
  USER_ADMIN_API_ROOT,
  userAdminOperationPath,
  type UserAdminApi,
  type UserAdminOperation,
} from './api/userAdminApi'
import { isUnauthorized, responseStatus } from '../../shared/api-client/apiError'
import { failureMessageKey, knownCode } from './failureMessage'
import type { FocusTarget } from './focusTarget'
import {
  checkProfileName,
  PROFILE_FIELDS,
  PROFILE_FORM_INVALID_KEY,
  profileMessageKey,
  toProfileReason,
  type ProfileField,
} from './profileInput'
import { rowActions, type ConfirmActionKind, type RowActionKind } from './rowActions'
import type { FeatureText } from '../../shared/i18n/useFeatureText'

/** 画面の状態（functional-spec.md の 4.1 の6つ。一覧の画面の状態・list・searchText から導く） */
export type UserAdminView =
  'loading' | 'reloading' | 'populated' | 'empty-search' | 'empty-page' | 'load-error'

/** 業務の失敗の知らせ（文言の鍵と差し込む氏名） */
export interface FailureNotice {
  key: string
  name?: string
}

/** 確かめの表示（S3）の状態 */
export interface ConfirmState {
  action: ConfirmActionKind
  user: AdminUser
  submitting: boolean
}

/** 氏名・言語の入力（S4）の状態の種類（invalid は fieldErrors があることで表す） */
export type EditStatus = 'open' | 'submitting' | 'notFound' | 'failed'

/** 氏名・言語の入力（S4）の状態 */
export interface EditState {
  user: AdminUser
  displayName: string
  language: UserLanguage
  /** 項目ごとの誤りの文言の鍵 */
  fieldErrors: Partial<Record<ProfileField, string>>
  /** 誤りを出した回数（同じ誤りでも描いた後に最初の誤りの欄へフォーカスを移すため） */
  errorSeq: number
  status: EditStatus
  /** not-found・failed の文言の鍵 */
  dialogMessage: string | null
}

/** フックが受ける口 */
export interface UseUserAdminOptions {
  /** API の関数の集まり（テストで差し替える） */
  api: UserAdminApi
  /** 文言を引く関数（Toast と読み上げに使う） */
  t: FeatureText
  /** 管理の画面の 403 を骨組みに渡す口（U4 の useAdminForbidden、C4） */
  reportForbidden: (error: unknown, apiPath: string) => boolean
  /** 自分の氏名と言語を当てる口（U4 の useApplyOwnProfile、C4） */
  applyOwnProfile: (profile: ApplyOwnProfileInput) => void
}

/** 読み込みの目当て（読むページと検索の文字） */
interface LoadTarget {
  page: number
  searchText: string
}

const INITIAL_TARGET: LoadTarget = { page: 1, searchText: '' }

/** 確かめの操作と API の操作の名前 */
const OPERATIONS: Readonly<Record<ConfirmActionKind, UserAdminOperation>> = {
  grantAdmin: 'grantAdmin',
  revokeAdmin: 'revokeAdmin',
  suspend: 'suspend',
  resume: 'resume',
  resetFailures: 'resetFailures',
}

function callOperation(
  api: UserAdminApi,
  action: ConfirmActionKind,
  userId: number,
): Promise<void> {
  switch (action) {
    case 'grantAdmin':
      return api.grantAdmin(userId)
    case 'revokeAdmin':
      return api.revokeAdmin(userId)
    case 'suspend':
      return api.suspendUser(userId)
    case 'resume':
      return api.resumeUser(userId)
    case 'resetFailures':
      return api.resetLoginFailures(userId)
  }
}

/** 画面の状態を導く（4.1）。行が無いときは、検索で1件も無いか、空のページかを分ける。 */
function viewOf(
  view: PagedListView,
  list: AdminUserPage | null,
  searchText: string,
): UserAdminView {
  if (view !== 'empty') {
    return view
  }
  return list?.total === 0 && searchText !== '' ? 'empty-search' : 'empty-page'
}

/** 画面の状態と操作 */
export function useUserAdmin({ api, t, reportForbidden, applyOwnProfile }: UseUserAdminOptions) {
  const toast = useToast()
  const slowNotice = useSlowNotice()
  const [searchInput, setSearchInput] = useState('')
  const [searchError, setSearchError] = useState<string | null>(null)
  const [failure, setFailure] = useState<FailureNotice | null>(null)
  const [confirm, setConfirm] = useState<ConfirmState | null>(null)
  const [edit, setEdit] = useState<EditState | null>(null)
  const [rolesUser, setRolesUser] = useState<AdminUser | null>(null)
  const [busyUserId, setBusyUserId] = useState<number | null>(null)

  const submittingRef = useRef(false)
  const text = useRef(t)
  const forbidden = useRef(reportForbidden)
  const applyOwn = useRef(applyOwnProfile)

  // 応答を受けた後（描画の外）で使う関数は、最新のものを参照に置く。
  useEffect(() => {
    text.current = t
    forbidden.current = reportForbidden
    applyOwn.current = applyOwnProfile
  }, [t, reportForbidden, applyOwnProfile])

  /**
   * 失敗の扱いの入口（D11・D12）。401 なら開いている S3・S4 を閉じて終わり、権限が無い（403・ACCESS_DENIED）なら骨組みに
   * 渡して終わり、どちらでもなければ false を返して、呼び出し元が場面ごとに扱う。
   */
  function handledCommonly(error: unknown, apiPath: string): boolean {
    if (isUnauthorized(error)) {
      setConfirm(null)
      setEdit(null)
      return true
    }
    return forbidden.current(error, apiPath)
  }

  const read = useCallback(
    (target: LoadTarget) => api.listUsers(target.page, target.searchText),
    [api],
  )
  const paged = usePagedList<LoadTarget, AdminUserPage, FocusTarget>({
    initial: INITIAL_TARGET,
    read,
    t,
    rangeKey: 'useradmin.list.range',
    onLoaded: () => setSearchError(null),
    // 401・403 は一覧の状態を変えない（ログインの画面・権限が無いときの画面へ移る）。
    onFailure: (error, _target, hasList) => {
      if (handledCommonly(error, USER_ADMIN_API_ROOT)) {
        return true
      }
      if (hasList && failureMessageKey(error, 'list') !== 'useradmin.list.loadFailed') {
        // 400 VALIDATION_FAILED: 一覧と今のページ・今の検索の文字は前のまま、入力欄の下に出す。
        setSearchError(failureMessageKey(error, 'list'))
        return true
      }
      return false
    },
  })
  const { mounted, reload } = paged

  const busy = (): boolean => paged.isLoading() || submittingRef.current

  function goToPage(next: number, direction: PagerDirection): void {
    if (busy()) {
      return
    }
    setFailure(null)
    paged.loadPage(next, { pagerDirection: direction })
  }

  function changeSearchInput(value: string): void {
    setSearchInput(value)
  }

  function submitSearch(): void {
    if (busy()) {
      return
    }
    const checked = checkSearchInput(searchInput)
    if (!checked.ok) {
      setSearchError('useradmin.search.tooLong')
      return
    }
    setFailure(null)
    void paged.load({ page: 1, searchText: checked.searchText })
  }

  function clearSearch(): void {
    if (busy()) {
      return
    }
    setFailure(null)
    setSearchInput('')
    setSearchError(null)
    void paged.load({ page: 1, searchText: '' })
  }

  function retry(): void {
    if (busy()) {
      return
    }
    setFailure(null)
    reload({ focus: { kind: 'heading' }, retry: true })
  }

  function selectAction(user: AdminUser, action: RowActionKind): void {
    if (busy()) {
      return
    }
    const item = rowActions(user).find((candidate) => candidate.kind === action)
    if (item === undefined || item.disabledReason !== undefined) {
      return
    }
    setFailure(null)
    if (action === 'viewRoles') {
      // 読み取りの Modal を開くだけ（確かめを出さない。Intent 261004-role-menu の U6 の D27）。
      setRolesUser(user)
      return
    }
    if (action === 'editProfile') {
      setEdit({
        user,
        displayName: user.displayName,
        language: user.language,
        fieldErrors: {},
        errorSeq: 0,
        status: 'open',
        dialogMessage: null,
      })
      return
    }
    setConfirm({ action, user, submitting: false })
  }

  /**
   * 送信を1つ始める。送信の最中の印（submittingRef）と処理中の行を立て、送信と 5 秒の時計は useSlowNotice の run に任せる
   * （答え・失敗で時計を止めて slow を偽に戻す。D14）。呼ぶのは submittingRef が偽のときだけで、useSlowNotice の送信の
   * 最中（submittingRef を戻す endSubmit より前に終わる）と重ならないため、run は必ず送信の約束を返す。
   */
  function beginSubmit<T>(userId: number, task: () => Promise<T>): Promise<T> | undefined {
    submittingRef.current = true
    setBusyUserId(userId)
    return slowNotice.run(task)
  }

  function endSubmit(): void {
    submittingRef.current = false
    if (mounted.current) {
      setBusyUserId(null)
    }
  }

  async function confirmAction(): Promise<void> {
    if (submittingRef.current || confirm === null || confirm.submitting) {
      return
    }
    const { action, user } = confirm
    const path = userAdminOperationPath(user.userId, OPERATIONS[action])
    const sent = beginSubmit(user.userId, () => callOperation(api, action, user.userId))
    setConfirm({ ...confirm, submitting: true })
    setFailure(null)
    try {
      await sent
      if (!mounted.current) {
        return
      }
      setConfirm(null)
      toast.show({
        message: text.current(`useradmin.toast.${action}`, { name: user.displayName }),
        variant: 'success',
      })
      reload({ focus: { kind: 'row', userId: user.userId } })
    } catch (error: unknown) {
      if (!mounted.current) {
        return
      }
      if (handledCommonly(error, path)) {
        setConfirm(null)
        return
      }
      setConfirm(null)
      setFailure({ key: failureMessageKey(error, 'operation'), name: user.displayName })
      reload({ focus: { kind: 'row', userId: user.userId } })
    } finally {
      endSubmit()
    }
  }

  function closeConfirm(): void {
    if (confirm === null || confirm.submitting) {
      return
    }
    setConfirm(null)
  }

  function changeEditName(value: string): void {
    setEdit((state) => (state ? { ...state, displayName: value } : state))
  }

  function changeEditLanguage(value: UserLanguage): void {
    setEdit((state) => (state ? { ...state, language: value } : state))
  }

  /** サーバーの 400 の項目ごとの誤りを、画面の文言の鍵にする（項目に結び付くものだけ）。 */
  function serverFieldErrors(error: unknown): Partial<Record<ProfileField, string>> {
    const problem =
      typeof error === 'object' && error !== null
        ? (error as { problem?: unknown }).problem
        : undefined
    const result: Partial<Record<ProfileField, string>> = {}
    for (const { field, reason } of readFieldErrors(problem, PROFILE_FIELDS)) {
      const key = profileMessageKey(field, toProfileReason(reason))
      if (key !== undefined) {
        result[field] = key
      }
    }
    return result
  }

  async function saveEdit(): Promise<void> {
    if (
      submittingRef.current ||
      edit === null ||
      edit.status === 'submitting' ||
      edit.status === 'notFound'
    ) {
      return
    }
    const nameProblem = checkProfileName(edit.displayName)
    if (nameProblem !== undefined) {
      setEdit({
        ...edit,
        fieldErrors: { displayName: profileMessageKey('displayName', nameProblem) },
        errorSeq: edit.errorSeq + 1,
        status: 'open',
        dialogMessage: null,
      })
      return
    }
    const { user } = edit
    // 氏名は前後の White_Space を除いた値を送る（サーバーと同じ集合で除く。W7 の 4）。
    const sent: ApplyOwnProfileInput = {
      displayName: trimDisplayName(edit.displayName),
      language: edit.language,
    }
    const path = userAdminOperationPath(user.userId, 'profile')
    const request = beginSubmit(user.userId, () => api.updateProfile(user.userId, sent))
    setEdit({ ...edit, fieldErrors: {}, status: 'submitting', dialogMessage: null })
    try {
      await request
      if (!mounted.current) {
        return
      }
      setEdit(null)
      if (user.self) {
        // 反映 → Toast（送った言語で引く）→ 読み直しの順（W8 の 3）。
        applyOwn.current(sent)
      }
      toast.show({
        message: text.current(
          'useradmin.toast.editProfile',
          { name: sent.displayName },
          user.self ? sent.language : undefined,
        ),
        variant: 'success',
      })
      reload({ focus: { kind: 'row', userId: user.userId } })
    } catch (error: unknown) {
      if (!mounted.current) {
        return
      }
      if (handledCommonly(error, path)) {
        setEdit(null)
        return
      }
      const code = knownCode(error)
      if (code === 'VALIDATION_FAILED' && responseStatus(error) === 400) {
        const fieldErrors = serverFieldErrors(error)
        const bound = Object.keys(fieldErrors).length > 0
        setEdit((state) =>
          state
            ? {
                ...state,
                fieldErrors,
                errorSeq: bound ? state.errorSeq + 1 : state.errorSeq,
                status: bound ? 'open' : 'failed',
                dialogMessage: bound ? null : PROFILE_FORM_INVALID_KEY,
              }
            : state,
        )
        return
      }
      const notFound = code === 'USER_NOT_FOUND'
      setEdit((state) =>
        state
          ? {
              ...state,
              status: notFound ? 'notFound' : 'failed',
              dialogMessage: failureMessageKey(error, 'save'),
            }
          : state,
      )
      // 後ろで一覧を読み直す（フォーカスは入力の表示に残す）。
      reload()
    } finally {
      endSubmit()
    }
  }

  function closeEdit(): void {
    if (edit === null || edit.status === 'submitting') {
      return
    }
    setEdit(null)
  }

  function dismissFailure(): void {
    setFailure(null)
  }

  return {
    view: viewOf(paged.view, paged.list, paged.target.searchText),
    list: paged.list,
    page: paged.target.page,
    searchText: paged.target.searchText,
    searchInput,
    searchError,
    failure,
    liveMessage: paged.liveMessage,
    confirm,
    edit,
    rolesUser,
    busyUserId,
    slow: slowNotice.slow,
    focusTarget: paged.focusTarget,
    loading: paged.loading,
    goToPage,
    changeSearchInput,
    submitSearch,
    clearSearch,
    retry,
    selectAction,
    confirmAction,
    closeConfirm,
    changeEditName,
    changeEditLanguage,
    saveEdit,
    closeEdit,
    closeRoles: () => setRolesUser(null),
    dismissFailure,
    consumeFocus: paged.consumeFocus,
  }
}
