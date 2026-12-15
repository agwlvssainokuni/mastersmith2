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
// 文言の鍵から、値を埋めた文言を引く（DSL の管理・招待・利用者の管理・グループとロールの管理・権限の受け渡しの画面で使う）。
// 埋める値（テーブル名・氏名・メールアドレス・件数など）は文言として解釈されない（i18next の既定で、埋めた値の中の入れ子の
// 指定は展開しない）。表示は React の文字として描き、HTML として解釈しない。
// 言語を渡したときは i18next の lng の指定で引く（利用者の管理で、自分の言語を直した直後の Toast を送った言語で出すため。
// 利用者の管理の機能設計の承認の場の R-02）。
import { useCallback } from 'react'
import { useTranslation } from 'react-i18next'

/** 文言の鍵と埋める値（と言語）から文言を返す関数 */
export type FeatureText = (
  key: string,
  values?: Readonly<Record<string, string | number>>,
  language?: string,
) => string

/** 画面の文言を引く関数を返す。 */
export function useFeatureText(): FeatureText {
  const { t } = useTranslation()
  return useCallback<FeatureText>(
    (key, values, language) => {
      if (language !== undefined) {
        return t(key, { ...values, lng: language })
      }
      return values ? t(key, values) : t(key)
    },
    [t],
  )
}
