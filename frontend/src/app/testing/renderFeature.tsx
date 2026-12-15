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
// 管理の画面などの機能のテストの描き方の共通の部品（テストからだけ使う。画面からは読み込まない）。
// make-you-chic-ui の Toast・Modal の Provider の中に部品を置き（選べば骨組みの ShellLayout の中に置き）、
// 骨組みの Provider（renderWithProviders、MemoryRouter）で描く。機能ごとの描き方（renderDsl など）は、
// 最初の URL・文言の登録・ログイン状態の提供元の既定を決めて、これを呼ぶ。
import type { RenderResult } from '@testing-library/react'
import { ModalStackProvider, ToastProvider } from 'make-you-chic-ui'
import type { ReactElement } from 'react'
import { ShellLayout } from '../layout/ShellLayout'
import { renderWithProviders, type RenderOptions } from './renderWithProviders'

/** 描き方の選択（renderWithProviders の選択に、ShellLayout の中に描く選択を足す） */
export interface RenderFeatureOptions extends RenderOptions {
  /** 部品を骨組みの ShellLayout の中に描く（403 の表示・上の帯の確かめ） */
  withShell?: boolean
}

/** 部品を Toast・Modal の Provider の中に描く。 */
export function renderFeature(ui: ReactElement, options: RenderFeatureOptions = {}): RenderResult {
  const { withShell = false, ...rest } = options
  const content = withShell ? <ShellLayout>{ui}</ShellLayout> : ui
  return renderWithProviders(
    <ToastProvider>
      <ModalStackProvider>{content}</ModalStackProvider>
    </ToastProvider>,
    rest,
  )
}
