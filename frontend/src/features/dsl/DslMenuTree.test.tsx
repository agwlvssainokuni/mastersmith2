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
// メニューの木のテスト（BR5.9、NFR1.19・NFR3.9・NFR9.1・NFR10.1、AC6.2.5）。
import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import { axe } from 'vitest-axe'
import type { MenuNode } from './api/types'
import { DslMenuTree } from './DslMenuTree'
import { renderDsl } from './testing/renderDsl'

const tree: MenuNode[] = [
  {
    label: { ja: '基本マスタ', en: 'Basic masters' },
    table: null,
    children: [
      {
        label: { ja: '部署', en: 'Departments' },
        table: { schema: 'sales', name: 'dept_mst' },
        children: [],
      },
      {
        label: { ja: '品目', en: 'Items' },
        table: null,
        children: [
          {
            label: { ja: '価格', en: 'Prices' },
            table: { schema: 'sales', name: 'price_mst' },
            children: [],
          },
        ],
      },
    ],
  },
  { label: { ja: '', en: '' }, table: { schema: 'sales', name: 'no_label' }, children: [] },
]

describe('DslMenuTree', () => {
  it('opens only the first level and shows Japanese labels with physical names', () => {
    renderDsl(<DslMenuTree nodes={tree} />)

    expect(screen.getByRole('button', { name: '基本マスタ を閉じる' })).toHaveAttribute(
      'aria-expanded',
      'true',
    )
    expect(screen.getByTestId('dsl-menu-node-0.0').textContent).toBe('部署（sales.dept_mst）')
    expect(screen.getByRole('button', { name: '品目 を開く' })).toHaveAttribute(
      'aria-expanded',
      'false',
    )
    expect(screen.queryByText('価格')).not.toBeInTheDocument()
    expect(screen.getByTestId('dsl-menu-node-1')).toHaveTextContent('—（sales.no_label）')
  })

  it('opens and closes a deeper level with the keyboard', async () => {
    const user = userEvent.setup()
    renderDsl(<DslMenuTree nodes={tree} />)

    screen.getByRole('button', { name: '品目 を開く' }).focus()
    await user.keyboard('{Enter}')
    expect(screen.getByTestId('dsl-menu-node-0.1.0')).toHaveTextContent('価格（sales.price_mst）')

    await user.click(screen.getByRole('button', { name: '基本マスタ を閉じる' }))
    expect(screen.queryByTestId('dsl-menu-node-0.0')).not.toBeInTheDocument()
  })

  it('shows English labels without translating the physical names', () => {
    renderDsl(<DslMenuTree nodes={tree} />, ['en'])

    expect(screen.getByRole('button', { name: 'Collapse Basic masters' })).toBeInTheDocument()
    expect(screen.getByTestId('dsl-menu-node-0.0')).toHaveTextContent(
      'Departments (sales.dept_mst)',
    )
    expect(screen.getByTestId('dsl-menu-node-0.0').textContent).not.toMatch(/[（）]/)
  })

  // 名前（ラベル）の側と、スキーマとテーブルの名前の組の側の、別の差し込みの場所で、HTML に見える文字を文字のまま出す。
  it.each([
    {
      place: 'a label',
      node: {
        label: { ja: '<script>alert(1)</script>', en: 'x' },
        table: { schema: 's', name: 't' },
        children: [],
      },
      expectText: () => {
        expect(screen.getByText('<script>alert(1)</script>')).toBeInTheDocument()
      },
      tags: 'script',
    },
    {
      place: 'the pair of schema and table names',
      node: {
        label: { ja: 'X', en: 'X' },
        table: { schema: `<b>"s"</b>`, name: `a&b'<i>` },
        children: [],
      },
      expectText: () => {
        expect(screen.getByTestId('dsl-menu-node-0')).toHaveTextContent(`X（<b>"s"</b>.a&b'<i>）`)
      },
      tags: 'b, i',
    },
  ])('keeps $place that looks like HTML as text', ({ node, expectText, tags }) => {
    const { container } = renderDsl(<DslMenuTree nodes={[node]} />)

    expectText()
    expect(container.querySelector(tags)).toBeNull()
  })

  it('tells that there is no menu', () => {
    renderDsl(<DslMenuTree nodes={[]} />)

    expect(screen.getByTestId('dsl-menu-empty')).toHaveTextContent('メニューはありません')
  })

  it('has no accessibility violations', async () => {
    const { container } = renderDsl(<DslMenuTree nodes={tree} />)

    expect(await axe(container)).toHaveNoViolations()
  })
})
