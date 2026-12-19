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
// コードの健全性（複雑さ・重複・ホットスポット）を測り、Markdown と JSON に書き出す。値で止めない（知らせるだけ）。
//
// 流し方（リポジトリのルートで。道具は tools/metrics の版で入れる。手順は docs/verification.md）:
//   npm ci --prefix tools/metrics
//   python3 -m pip install --require-hashes -r tools/metrics/requirements.txt
//   node scripts/code-metrics.mjs [--out <dir>]
//   既定の出力先は build/code-metrics（metrics.md・metrics.json と、道具の生の出力）。
//
// 道具: lizard（PATH の lizard。環境変数 LIZARD で替えられる）と jscpd（tools/metrics/node_modules/.bin/jscpd）。
// 対象は git が管理するファイルだけ:
// - 製品のコード: backend/src/main/java の *.java と、frontend/src のテストでない *.ts・*.tsx（複雑さ・重複・ホットスポット）
// - テストのコード: backend/src/test/java の *.java と、frontend/src の *.test.ts(x)・testing/ の下（重複だけ）
// 複雑さは関数ごとの循環的複雑度（CCN）。React の部品は1つの関数として数えるため、JSX の中の条件も入る。
// 重複は 50 トークン以上の一致で、コメントは数えない（ライセンスのヘッダーを重複に数えないため）。
// ホットスポットは、今のブランチの first-parent の履歴で製品のファイルを変えたコミットの数 × そのファイルの CCN の合計。
//
// 終了コード: 0（書き出した）、2（道具や git が失敗した）、3（引数の誤り）。
import { spawnSync } from 'node:child_process'
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const repoRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const jscpdBin = path.join(repoRoot, 'tools/metrics/node_modules/.bin/jscpd')
const RECENT_DAYS = 30
const TOP = { functions: 10, pairs: 10, features: 10, hotspots: 20 }

/** 引数の誤り（終了コード 3）。 */
class ArgError extends Error {}

/** 道具や git の失敗（終了コード 2）。 */
class ToolError extends Error {}

function parseArgs(argv) {
  const options = { out: 'build/code-metrics' }
  for (let i = 0; i < argv.length; i++) {
    if (argv[i] !== '--out') throw new ArgError(`分からない引数です: ${argv[i]}`)
    const value = argv[i + 1]
    if (value === undefined || value.startsWith('--')) throw new ArgError('--out の値がありません')
    options.out = value
    i++
  }
  return options
}

/** 外の道具を起動して標準出力を返す。失敗したら標準エラーの末尾を添えて ToolError にする。 */
function run(command, args) {
  const result = spawnSync(command, args, {
    cwd: repoRoot,
    encoding: 'utf8',
    maxBuffer: 256 * 1024 * 1024,
  })
  if (result.error || result.status !== 0) {
    const detail = result.error ? result.error.message : (result.stderr ?? '').trim().slice(-500)
    throw new ToolError(
      `${path.basename(command)} が失敗しました（${result.status ?? '-'}）: ${detail}`,
    )
  }
  return result.stdout
}

/** 製品のコードとテストのコードのファイルの一覧（git が管理するものだけ）。 */
function listFiles() {
  const files = run('git', ['ls-files', '-z', 'backend/src', 'frontend/src'])
    .split('\0')
    .filter(Boolean)
  const isFrontTest = (f) => /\.test\.tsx?$/.test(f) || f.includes('/testing/')
  const product = files.filter(
    (f) =>
      (f.startsWith('backend/src/main/java/') && f.endsWith('.java')) ||
      (f.startsWith('frontend/src/') && /\.tsx?$/.test(f) && !isFrontTest(f)),
  )
  const test = files.filter(
    (f) =>
      (f.startsWith('backend/src/test/java/') && f.endsWith('.java')) ||
      (f.startsWith('frontend/src/') && /\.tsx?$/.test(f) && isFrontTest(f)),
  )
  return { product, test }
}

/** lizard の CSV の1行を読む（関数の名前と場所に引用符つきの値がある）。 */
function parseCsvLine(line) {
  const cells = []
  let cell = ''
  let quoted = false
  for (let i = 0; i < line.length; i++) {
    const c = line[i]
    if (quoted) {
      if (c === '"' && line[i + 1] === '"') {
        cell += '"'
        i++
      } else if (c === '"') quoted = false
      else cell += c
    } else if (c === '"') quoted = true
    else if (c === ',') {
      cells.push(cell)
      cell = ''
    } else cell += c
  }
  cells.push(cell)
  return cells
}

function median(values) {
  const sorted = [...values].sort((a, b) => a - b)
  const mid = Math.floor(sorted.length / 2)
  return sorted.length % 2 ? sorted[mid] : (sorted[mid - 1] + sorted[mid]) / 2
}

/** 関数ごとの複雑さを測り、言語ごとの要約と CCN の高い関数を返す。 */
function measureComplexity(product, outDir) {
  const lizard = process.env.LIZARD || 'lizard'
  const csv = run(lizard, ['-l', 'java', '-l', 'typescript', '-l', 'tsx', '--csv', ...product])
  writeFileSync(path.join(outDir, 'lizard.csv'), csv)
  const functions = csv
    .split('\n')
    .filter((line) => line.trim() !== '')
    .map(parseCsvLine)
    .map((c) => ({ nloc: Number(c[0]), ccn: Number(c[1]), name: c[7], file: c[6] }))
  const summary = {}
  for (const [language, test] of [
    ['Java', (f) => f.endsWith('.java')],
    ['TypeScript', (f) => /\.tsx?$/.test(f)],
  ]) {
    const rows = functions.filter((f) => test(f.file))
    const ccn = rows.map((f) => f.ccn)
    summary[language] = {
      functions: rows.length,
      meanCcn: rows.length ? ccn.reduce((a, b) => a + b, 0) / rows.length : 0,
      medianCcn: rows.length ? median(ccn) : 0,
      over10: ccn.filter((c) => c > 10).length,
      over15: ccn.filter((c) => c > 15).length,
      over25: ccn.filter((c) => c > 25).length,
      nlocOver60: rows.filter((f) => f.nloc > 60).length,
    }
  }
  const top = [...functions]
    .sort((a, b) => b.ccn - a.ccn || b.nloc - a.nloc)
    .slice(0, TOP.functions)
  return { functions, summary, top }
}

/** 製品のファイルか機能の名前（重複の集計の単位）。 */
function featureOf(file) {
  const backend = /cherry\/mastersmith\/([^/]+)\//.exec(file)
  if (backend) return `backend: ${backend[1]}`
  const frontend = /^frontend\/src\/(features\/[^/]+|app|shared)/.exec(file)
  return frontend ? `frontend: ${frontend[1]}` : file
}

/** jscpd で重複を測る。 */
function measureDuplication(files, outDir, label) {
  const reportDir = path.join(outDir, `jscpd-${label}`)
  run(jscpdBin, [
    '--min-tokens',
    '50',
    '--mode',
    'weak',
    '--format',
    'java,typescript,tsx',
    '--reporters',
    'json',
    '--output',
    reportDir,
    '--silent',
    ...files,
  ])
  const report = JSON.parse(readFileSync(path.join(reportDir, 'jscpd-report.json'), 'utf8'))
  const total = report.statistics.total
  // jscpd は名前を渡し方で変わる場所からの相対で出すため、渡した一覧の中で後ろが一致するファイルに戻す
  const resolve = (name) => {
    const hits = files.filter((f) => f === name || f.endsWith(`/${name}`))
    return hits.length === 1 ? hits[0] : name
  }
  const byFeature = new Map()
  const pairs = new Map()
  const kinds = { sameFile: 0, sameFeature: 0, crossFeature: 0 }
  for (const clone of report.duplicates) {
    const a = resolve(clone.firstFile.name)
    const b = resolve(clone.secondFile.name)
    const fa = featureOf(a)
    const fb = featureOf(b)
    byFeature.set(fa, (byFeature.get(fa) ?? 0) + clone.lines)
    const key = [path.basename(a), path.basename(b)].sort().join(' ↔ ')
    pairs.set(key, (pairs.get(key) ?? 0) + clone.lines)
    if (a === b) kinds.sameFile += clone.lines
    else if (fa === fb) kinds.sameFeature += clone.lines
    else kinds.crossFeature += clone.lines
  }
  const ranked = (map, n) =>
    [...map.entries()]
      .sort((x, y) => y[1] - x[1])
      .slice(0, n)
      .map(([name, lines]) => ({ name, lines }))
  return {
    files: total.sources,
    lines: total.lines,
    duplicatedLines: total.duplicatedLines,
    percentage: total.percentage,
    clones: total.clones,
    kinds,
    byFeature: ranked(byFeature, TOP.features),
    pairs: ranked(pairs, TOP.pairs),
  }
}

/** first-parent の履歴から、製品のファイルごとの変更の回数・量と、最近の変更の回数を数える。 */
function measureHotspots(productFiles, functions) {
  const known = new Set(productFiles)
  const log = run('git', [
    'log',
    '--first-parent',
    '--no-renames',
    '--format=@%cs',
    '--numstat',
    'HEAD',
    '--',
    'backend/src/main/java',
    'frontend/src',
  ])
  const since = new Date(Date.now() - RECENT_DAYS * 86_400_000).toISOString().slice(0, 10)
  const stats = new Map()
  let date = ''
  let commits = 0
  let first = ''
  for (const line of log.split('\n')) {
    if (line.startsWith('@')) {
      date = line.slice(1)
      commits++
      first = date
      continue
    }
    const parts = line.split('\t')
    if (parts.length !== 3 || !known.has(parts[2])) continue
    const entry = stats.get(parts[2]) ?? { commits: 0, churn: 0, recent: 0 }
    entry.commits++
    entry.churn += (Number(parts[0]) || 0) + (Number(parts[1]) || 0)
    if (date >= since) entry.recent++
    stats.set(parts[2], entry)
  }
  const size = new Map()
  for (const f of functions) {
    const entry = size.get(f.file) ?? { ccn: 0, nloc: 0, maxCcn: 0 }
    entry.ccn += f.ccn
    entry.nloc += f.nloc
    entry.maxCcn = Math.max(entry.maxCcn, f.ccn)
    size.set(f.file, entry)
  }
  const rows = [...stats.entries()].map(([file, s]) => {
    const z = size.get(file) ?? { ccn: 0, nloc: 0, maxCcn: 0 }
    return { file, ...s, ...z, score: s.commits * z.ccn }
  })
  rows.sort((a, b) => b.score - a.score || b.commits - a.commits)
  return { commits, since: first, top: rows.slice(0, TOP.hotspots) }
}

const number = (n) => n.toLocaleString('en-US')
const short = (file) =>
  file
    .replace('backend/src/main/java/cherry/mastersmith/', 'backend: ')
    .replace('frontend/src/', 'frontend: ')

function toMarkdown(result) {
  const { complexity, duplication, hotspots, commit } = result
  const lines = [
    `# コードの健全性（${result.measuredAt} UTC、${commit}）`,
    '',
    '値で止めない計測です。数え方は `scripts/code-metrics.mjs` の冒頭と `docs/verification.md`。',
    '',
    '## 複雑さ（lizard、関数ごとの循環的複雑度 CCN）',
    '',
    '| | 関数 | CCN の平均 | 中央値 | CCN > 10 | CCN > 15 | CCN > 25 | 60 行を超える関数 |',
    '|---|---:|---:|---:|---:|---:|---:|---:|',
  ]
  for (const [language, s] of Object.entries(complexity.summary)) {
    lines.push(
      `| ${language} | ${number(s.functions)} | ${s.meanCcn.toFixed(2)} | ${s.medianCcn} | ${s.over10} | ${s.over15} | ${s.over25} | ${s.nlocOver60} |`,
    )
  }
  lines.push(
    '',
    `### CCN の高い関数（上位 ${TOP.functions}）`,
    '',
    '| CCN | 行 | 関数 | ファイル |',
    '|---:|---:|---|---|',
  )
  for (const f of complexity.top)
    lines.push(`| ${f.ccn} | ${f.nloc} | \`${f.name}\` | ${short(f.file)} |`)
  lines.push(
    '',
    '## 重複（jscpd、50 トークン以上の一致。コメントは数えない）',
    '',
    '| | ファイル | 行 | 重複の行 | 割合 | 塊 | 同じファイルの中 | 同じ機能の中 | 機能をまたぐ |',
    '|---|---:|---:|---:|---:|---:|---:|---:|---:|',
  )
  for (const [label, d] of [
    ['製品', duplication.product],
    ['テスト', duplication.test],
  ]) {
    lines.push(
      `| ${label} | ${number(d.files)} | ${number(d.lines)} | ${number(d.duplicatedLines)} | ${d.percentage.toFixed(2)}% | ${number(d.clones)} | ${number(d.kinds.sameFile)} | ${number(d.kinds.sameFeature)} | ${number(d.kinds.crossFeature)} |`,
    )
  }
  for (const [label, d] of [
    ['製品', duplication.product],
    ['テスト', duplication.test],
  ]) {
    lines.push('', `### ${label}: 重複の行の多い機能と、ファイルの組（上位 ${TOP.features}）`, '')
    lines.push('| 機能 | 重複の行 | | ファイルの組 | 重複の行 |', '|---|---:|---|---|---:|')
    for (let i = 0; i < Math.max(d.byFeature.length, d.pairs.length); i++) {
      const f = d.byFeature[i]
      const p = d.pairs[i]
      lines.push(
        `| ${f ? f.name : ''} | ${f ? number(f.lines) : ''} | | ${p ? p.name : ''} | ${p ? number(p.lines) : ''} |`,
      )
    }
  }
  lines.push(
    '',
    `## ホットスポット（上位 ${TOP.hotspots}）`,
    '',
    `first-parent の履歴の ${number(hotspots.commits)} コミット（${hotspots.since} から）で、製品のファイルを変えた回数 × そのファイルの CCN の合計。「最近」は直近 ${RECENT_DAYS} 日の変更の回数。`,
    '',
    '| 点 | 変更の回数 | 最近 | 変更の行 | 行 | CCN の合計 | 最大の CCN | ファイル |',
    '|---:|---:|---:|---:|---:|---:|---:|---|',
  )
  for (const h of hotspots.top) {
    lines.push(
      `| ${number(h.score)} | ${h.commits} | ${h.recent} | ${number(h.churn)} | ${number(h.nloc)} | ${h.ccn} | ${h.maxCcn} | ${short(h.file)} |`,
    )
  }
  return `${lines.join('\n')}\n`
}

function main() {
  const options = parseArgs(process.argv.slice(2))
  const outDir = path.resolve(repoRoot, options.out)
  mkdirSync(outDir, { recursive: true })
  const { product, test } = listFiles()
  const complexity = measureComplexity(product, outDir)
  const result = {
    measuredAt: new Date().toISOString().slice(0, 10),
    commit: run('git', ['rev-parse', '--short', 'HEAD']).trim(),
    complexity: { summary: complexity.summary, top: complexity.top },
    duplication: {
      product: measureDuplication(product, outDir, 'product'),
      test: measureDuplication(test, outDir, 'test'),
    },
    hotspots: measureHotspots(product, complexity.functions),
  }
  writeFileSync(path.join(outDir, 'metrics.json'), `${JSON.stringify(result, null, 2)}\n`)
  writeFileSync(path.join(outDir, 'metrics.md'), toMarkdown(result))
  process.stdout.write(
    `${path.relative(repoRoot, outDir)}/metrics.md と metrics.json を書き出しました\n`,
  )
  return 0
}

try {
  process.exitCode = main()
} catch (error) {
  if (error instanceof ArgError) {
    process.stderr.write(`${error.message}\n使い方: node scripts/code-metrics.mjs [--out <dir>]\n`)
    process.exitCode = 3
  } else if (error instanceof ToolError) {
    process.stderr.write(`${error.message}\n`)
    process.exitCode = 2
  } else {
    throw error
  }
}
