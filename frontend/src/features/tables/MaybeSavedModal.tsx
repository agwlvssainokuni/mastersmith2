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
// 「保存済みかもしれません」の確かめ（BusinessDataFormPage から分けた。D4: A）。
import { Button, Modal } from 'make-you-chic-ui'
import { useRef } from 'react'
import { useTranslation } from 'react-i18next'

/** MaybeSavedModal の引数 */
export interface MaybeSavedModalProps {
  /** 作成か（文言を選ぶ） */
  create: boolean
  /** やめる */
  onCancel: () => void
  /** もう一度送る */
  onConfirm: () => void
}

/** 「保存済みかもしれません」の確かめ（D4: A。はじめのフォーカスは「やめる」） */
export function MaybeSavedModal({ create, onCancel, onConfirm }: MaybeSavedModalProps) {
  const { t } = useTranslation()
  const cancelRef = useRef<HTMLButtonElement>(null)
  return (
    <Modal
      open
      role="alertdialog"
      title={t('tables.write.maybeSavedTitle')}
      onClose={onCancel}
      initialFocusRef={cancelRef}
      closeLabel={t('tables.write.cancel')}
      closeOnBackdropClick={false}
    >
      <div className="tables-dialog" data-testid="tables-maybe-saved">
        <p className="tables-text">
          {create ? t('tables.write.maybeSavedCreateBody') : t('tables.write.maybeSavedBody')}
        </p>
        <div className="tables-dialog-actions">
          <Button
            ref={cancelRef}
            variant="secondary"
            onClick={onCancel}
            data-testid="tables-maybe-saved-cancel"
          >
            {t('tables.write.cancel')}
          </Button>
          <Button variant="primary" onClick={onConfirm} data-testid="tables-maybe-saved-send">
            {t('tables.write.sendAgain')}
          </Button>
        </div>
      </div>
    </Modal>
  )
}
