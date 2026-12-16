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
// 確かめの Modal の骨組み（2巡目 段2）。useradmin の操作の確かめ（ConfirmActionDialog）・invitation の取り消しの確かめ
// （CancelConfirmDialog）・roletransfer の適用の確かめ（ApplyConfirmDialog）・tables の削除の確かめ（DeleteConfirmModal）が
// 同じ形を写していたものをまとめた。make-you-chic-ui の Modal（role="alertdialog"、背景のクリックで閉じない、
// はじめのフォーカスは「やめる」、閉じたら開いた所か finalFocusRef へ戻す）。送信中は Escape・[×]・「やめる」で閉じず、
// 「やめる」を押せず、実行のボタンは Button の loading にする（loading の間は押しても onConfirm を呼ばない）。
// 本文（呼ぶ側の文・知らせ・待ちの案内）はボタンの並びの前に置く。src/shared/ は機能を読まないため、文言・class の名前・
// data-testid は呼ぶ側が渡す（機能ごとの今の名前のまま）。
import { Button, Modal } from 'make-you-chic-ui'
import { useRef, type ReactNode, type RefObject } from 'react'

export interface ConfirmDialogProps {
  /** 題（ダイアログの読み上げの名前） */
  title: string
  /** [×] の読み上げの名前 */
  closeLabel: string
  /** 送信中 */
  busy: boolean
  /** 実行のボタンを押した */
  onConfirm: () => void
  /** やめる（Escape・[×]・「やめる」。送信中は呼ばない） */
  onCancel: () => void
  /** 閉じた後にフォーカスを戻す先（無ければ Modal の既定の戻し先） */
  finalFocusRef?: RefObject<HTMLElement | null>
  /** 本文とボタンを包む外枠の class */
  className: string
  /** 外枠の data-testid */
  testId: string
  /** ボタンを並べる枠の class */
  actionsClassName: string
  /** 「やめる」の文字 */
  cancelLabel: string
  /** 「やめる」の data-testid */
  cancelTestId: string
  /** 実行のボタンの文字（送信中の文字も呼ぶ側が選ぶ） */
  confirmLabel: string
  /** 実行のボタンの data-testid */
  confirmTestId: string
  /** 実行のボタンの見た目 */
  confirmVariant: 'primary' | 'danger'
  /** 本文（ボタンの並びの前に置く） */
  children: ReactNode
}

/** 確かめの Modal の骨組み */
export function ConfirmDialog({
  title,
  closeLabel,
  busy,
  onConfirm,
  onCancel,
  finalFocusRef,
  className,
  testId,
  actionsClassName,
  cancelLabel,
  cancelTestId,
  confirmLabel,
  confirmTestId,
  confirmVariant,
  children,
}: ConfirmDialogProps) {
  const cancelRef = useRef<HTMLButtonElement>(null)

  function handleClose(): void {
    if (!busy) {
      onCancel()
    }
  }

  return (
    <Modal
      open
      role="alertdialog"
      title={title}
      onClose={handleClose}
      initialFocusRef={cancelRef}
      finalFocusRef={finalFocusRef}
      closeLabel={closeLabel}
      closeOnBackdropClick={false}
    >
      <div className={className} data-testid={testId}>
        {children}
        <div className={actionsClassName}>
          <Button
            ref={cancelRef}
            variant="secondary"
            disabled={busy}
            onClick={handleClose}
            data-testid={cancelTestId}
          >
            {cancelLabel}
          </Button>
          <Button
            variant={confirmVariant}
            loading={busy}
            onClick={onConfirm}
            data-testid={confirmTestId}
          >
            {confirmLabel}
          </Button>
        </div>
      </div>
    </Modal>
  )
}
