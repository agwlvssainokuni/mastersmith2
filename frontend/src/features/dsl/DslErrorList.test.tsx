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
// 誤りの一覧のテスト（BR5.1〜BR5.4、NFR1.21・NFR3.9・NFR9.1・NFR10.1、AC2.2.9）。
import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { axe } from 'vitest-axe'
import type { DslErrorReport } from './api/types'
import { DslErrorList } from './DslErrorList'
import { errorReport } from './testing/fixtures'
import { renderDsl } from './testing/renderDsl'

describe('DslErrorList', () => {
  it('shows the count first and every error when there are 100 or fewer', () => {
    renderDsl(<DslErrorList report={errorReport(100)} />)

    expect(screen.getByTestId('dsl-error-list-count')).toHaveTextContent(
      'DSL に誤りが 100件あります。受け付けていません。',
    )
    expect(screen.queryByTestId('dsl-error-list-rest')).not.toBeInTheDocument()
    expect(screen.getAllByTestId('dsl-error-list-row')).toHaveLength(100)
  })

  it('shows the line, column, place, kind and message, with a dash for missing values', () => {
    const report: DslErrorReport = {
      total: 2,
      errors: [
        {
          kind: 'SEMANTIC',
          line: 12,
          column: 5,
          path: 'tables.dept_mst',
          message: 'ラベルがありません',
        },
        { kind: 'SYNTAX', line: null, column: null, path: null, message: '<script>x</script>' },
      ],
    }
    const { container } = renderDsl(<DslErrorList report={report} />)

    const table = screen.getByRole('table', { name: 'DSL の誤りの一覧' })
    const rows = within(table).getAllByRole('row')
    expect(rows[1]).toHaveTextContent('125tables.dept_mst意味ラベルがありません')
    expect(
      within(rows[2])
        .getAllByRole('cell')
        .map((c) => c.textContent),
    ).toEqual(['—', '—', '—', '構文', '<script>x</script>'])
    expect(container.querySelector('script')).toBeNull()
  })

  it('shows only the reason for a single dangerous-shape error', () => {
    renderDsl(
      <DslErrorList
        report={{
          total: 1,
          errors: [
            { kind: 'SIZE_LIMIT', line: null, column: null, path: null, message: '大きすぎます' },
          ],
        }}
      />,
    )

    expect(screen.getByTestId('dsl-error-list-single')).toHaveTextContent('大きさ：大きすぎます')
    expect(screen.queryByRole('table')).not.toBeInTheDocument()
    expect(screen.queryByTestId('dsl-error-list-count')).not.toBeInTheDocument()
  })

  it('separates the kind and the reason with an English colon on the English screen', () => {
    renderDsl(
      <DslErrorList
        report={{
          total: 1,
          errors: [
            {
              kind: 'UNSUPPORTED_VERSION',
              line: null,
              column: null,
              path: null,
              message: 'Version 2 is not supported',
            },
          ],
        }}
      />,
      ['en-US'],
    )

    const single = screen.getByTestId('dsl-error-list-single')
    expect(single).toHaveTextContent('Format version: Version 2 is not supported')
    expect(single.textContent).not.toContain('：')
  })

  it('shows a table for a single syntax error', () => {
    renderDsl(
      <DslErrorList
        report={{
          total: 1,
          errors: [{ kind: 'SYNTAX', line: 1, column: 1, path: null, message: '構文の誤り' }],
        }}
      />,
    )

    expect(screen.getByRole('table')).toBeInTheDocument()
    expect(screen.queryByTestId('dsl-error-list-single')).not.toBeInTheDocument()
  })

  // 全数（150）と一覧の数（サーバーが返した 100件）が違う場合に、全数と残りの数を全数から出すことを確かめる唯一の入力
  // （英語の画面で確かめる。2巡目 段3 で、辞書を引くだけの表の領域の名前の行を消し、この行だけを残した）。
  it('shows the count and the rest in English', () => {
    renderDsl(<DslErrorList report={{ total: 150, errors: errorReport(150, 100).errors }} />, [
      'en-US',
    ])

    expect(screen.getByTestId('dsl-error-list-count')).toHaveTextContent(
      'The DSL has 150 errors. It was not accepted.',
    )
    expect(screen.getByTestId('dsl-error-list-rest')).toHaveTextContent(
      'Showing the first 100 (50 more).',
    )
  })

  it('lets the keyboard reach the table region, which has a name, so that a wide table can be scrolled', async () => {
    const user = userEvent.setup()
    renderDsl(<DslErrorList report={errorReport(2)} />)

    const region = screen.getByRole('region', { name: '誤りの一覧の表（横に動かして読めます）' })
    expect(region).toHaveAttribute('tabindex', '0')
    expect(region).toBe(screen.getByTestId('dsl-error-list-table-region'))
    expect(within(region).getByRole('table', { name: 'DSL の誤りの一覧' })).toBeInTheDocument()

    await user.tab()
    expect(region).toHaveFocus()
  })

  it('has no table region when only a single reason is shown', () => {
    renderDsl(
      <DslErrorList
        report={{
          total: 1,
          errors: [
            { kind: 'SIZE_LIMIT', line: null, column: null, path: null, message: '大きすぎます' },
          ],
        }}
      />,
    )

    expect(screen.queryByTestId('dsl-error-list-table-region')).not.toBeInTheDocument()
  })

  it.each([
    {
      state: 'with a long place in the table region',
      report: {
        total: 2,
        errors: [
          ...errorReport(1).errors,
          {
            kind: 'SEMANTIC' as const,
            line: 12,
            column: 23,
            path: 'menus.0.items.0.items.0.items.0.items.0.items.0',
            message: 'メニューの深さが上限（5 段）を超えています。',
          },
        ],
      },
    },
    { state: 'with five errors', report: errorReport(5) },
  ])('has no accessibility violations $state', async ({ report }) => {
    const { container } = renderDsl(<DslErrorList report={report} />)

    expect(await axe(container)).toHaveNoViolations()
  })
})
