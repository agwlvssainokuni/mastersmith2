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
// グループ・ロールの削除の確かめ（Intent 261004-role-menu の U6 の D8・D4・D3、functional-spec.md の W3.5）。groupadmin と
// roleadmin が同じ形を持っていたため、ここに1つにまとめた。文言の鍵・data-testid・class の名前は機能の接頭辞（prefix）から
// 組む。make-you-chic-ui の Modal（role="alertdialog"、背景のクリックで閉じない、はじめのフォーカスは「やめる」、閉じたら
// 開いた所へ戻す）。「やめる」では何も送らない（AC1.1.7）。送信中は閉じず、BUSY とほかの失敗は Modal の中に出して開いた
// ままにする。
import { Alert, Button, Modal } from 'make-you-chic-ui'
import { useRef, type RefObject } from 'react'
import { useFeatureText } from '../i18n/useFeatureText'
import './NamedAdmin.css'

export interface NamedAdminDeleteDialogProps {
  /** 機能の接頭辞（文言の鍵・data-testid・class の名前の頭。例: groupadmin） */
  prefix: string
  /** 削除するグループ・ロールの名前 */
  name: string
  /** 送信中 */
  submitting: boolean
  /** 送信から 5 秒を過ぎた */
  slow: boolean
  /** BUSY・ほかの失敗（Modal の中に出す文言の鍵） */
  dialogMessage?: string
  onConfirm: () => void
  onCancel: () => void
  /** 閉じた後にフォーカスを戻す先 */
  finalFocusRef?: RefObject<HTMLElement | null>
}

/** グループ・ロールの削除の確かめ */
export function NamedAdminDeleteDialog({
  prefix,
  name,
  submitting,
  slow,
  dialogMessage,
  onConfirm,
  onCancel,
  finalFocusRef,
}: NamedAdminDeleteDialogProps) {
  const t = useFeatureText()
  const cancelRef = useRef<HTMLButtonElement>(null)

  function handleClose(): void {
    if (!submitting) {
      onCancel()
    }
  }

  return (
    <Modal
      open
      role="alertdialog"
      title={t(`${prefix}.delete.title`)}
      onClose={handleClose}
      initialFocusRef={cancelRef}
      finalFocusRef={finalFocusRef}
      closeLabel={t(`${prefix}.action.close`)}
      closeOnBackdropClick={false}
    >
      <div className={`${prefix}-dialog`} data-testid={`${prefix}-delete-dialog`}>
        <p className={`${prefix}-dialog-text`} data-testid={`${prefix}-delete-text`}>
          {t(`${prefix}.delete.confirm`, { name })}
        </p>
        {dialogMessage !== undefined && (
          <div data-testid={`${prefix}-delete-alert`}>
            <Alert variant="danger">{t(dialogMessage)}</Alert>
          </div>
        )}
        {submitting && slow && (
          <p
            role="status"
            className={`${prefix}-dialog-slow`}
            data-testid={`${prefix}-delete-slow`}
          >
            {t(`${prefix}.slow`)}
          </p>
        )}
        <div className={`${prefix}-dialog-actions`}>
          <Button
            ref={cancelRef}
            variant="secondary"
            disabled={submitting}
            onClick={handleClose}
            data-testid={`${prefix}-delete-cancel`}
          >
            {t(`${prefix}.action.cancel`)}
          </Button>
          <Button
            variant="danger"
            loading={submitting}
            onClick={() => {
              if (!submitting) {
                onConfirm()
              }
            }}
            data-testid={`${prefix}-delete-submit`}
          >
            {t(submitting ? `${prefix}.action.processing` : `${prefix}.delete.submit`)}
          </Button>
        </div>
      </div>
    </Modal>
  )
}
