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
// 取り消しの確かめ（S1-M2、functional-spec.md の W9、D9・D12、frontend-components.md の 4節）。
// make-you-chic-ui の Modal（role="alertdialog"、背景のクリックで閉じない、閉じるボタンの名前は画面の言語、
// はじめのフォーカスは「やめる」）。本文は Modal がダイアログの説明（aria-describedby）として結ぶ。
// 要求中は閉じない。「取り消す」は Button の loading で「取り消しています」、「やめる」は押せない。
// 閉じるとフォーカスは開く前の行の「取り消す」へ戻る（Modal の決まり）。Modal・ボタンの並び・要求中の扱いの骨組みは
// 共通の部品（src/shared/modal/ConfirmDialog。2巡目 段2）が持つ。
import type { Invitation } from './api/types'
import { useFeatureText } from '../../shared/i18n/useFeatureText'
import { ConfirmDialog } from '../../shared/modal/ConfirmDialog'
import './InviteDialog.css'

export interface CancelConfirmDialogProps {
  /** 取り消しの確かめの対象（閉じているときは null） */
  target: Invitation | null
  /** 取り消しの要求中 */
  busy: boolean
  onConfirm: () => void
  onClose: () => void
}

/** 取り消しの確かめ */
export function CancelConfirmDialog({
  target,
  busy,
  onConfirm,
  onClose,
}: CancelConfirmDialogProps) {
  const t = useFeatureText()

  if (target === null) {
    return null
  }

  return (
    <ConfirmDialog
      title={t('invitation.revoke.title')}
      closeLabel={t('invitation.action.close')}
      busy={busy}
      onConfirm={onConfirm}
      onCancel={onClose}
      className="invitation-invite"
      testId="invitation-revoke-dialog"
      actionsClassName="invitation-dialog-actions"
      cancelLabel={t('invitation.action.cancel')}
      cancelTestId="invitation-revoke-cancel"
      confirmLabel={t(busy ? 'invitation.action.revoking' : 'invitation.action.revoke')}
      confirmTestId="invitation-revoke-confirm"
      confirmVariant="danger"
    >
      <p className="invitation-dialog-text">
        {t('invitation.revoke.body', { email: target.email })}
      </p>
    </ConfirmDialog>
  )
}
