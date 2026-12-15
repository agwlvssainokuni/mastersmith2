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
// 作成・更新の画面（BusinessDataFormPage）のフォームの状態と、入力の起点の作り直しの判定（純粋な関数）。
// - 画面は描く途中でこの判定を呼び、結果が keep でなければその場で状態を置き換える（React の「描く途中で状態を合わせる」形）。
// - open: まだフォームが無い。定義と（更新では）今の値から入力の起点を作る。時点の型があるフォームは、そのときの表示の
//   タイムゾーンを固定する（D12・Q1: A）。
// - rebase: 定義が変わった（F6）。今も入力できるカラムの入力だけを残し、入力不可の参照の項目に変わったカラムの入力も
//   捨てる（D35）。捨てた変更があれば知らせを出し、無ければ知らせを消す。
import type { OverlapChoice } from '../../shared/format/timeZone'
import type { CellValue, TableDefinition } from './businessDataTypes'
import { initialInputs, type FormInputs, type FormMode } from './formDiff'
import { lockedReferenceColumns } from './references/referenceField'
import type { DateTimeResolution } from './resolveDateTimeInput'

/** フォームの入力の状態 */
export interface FormState {
  /** 起点にした定義の識別（F6 で起点を作り直す） */
  definitionKey: string
  initial: FormInputs
  current: FormInputs
  /** 入力を変えるたびに 1 進む（未保存の確かめの版の数） */
  version: number
  /** フォームを開いたときに固定した表示のタイムゾーン（時点を表す型が無いフォームは null。D12） */
  timeZone: string | null
  /** 日時の欄ごとの夏時間の2択の選択（D21） */
  overlapChoices: Readonly<Record<string, OverlapChoice | null>>
  /** 日時の欄ごとの最後の確かめの結果（欄を離れたとき・保存の押下・2択の選択。2択の出し入れに使う） */
  checks: Readonly<Record<string, DateTimeResolution>>
}

/** フォームの上に出す知らせ */
export interface TopNotice {
  /** 文言の鍵（複数） */
  keys: readonly string[]
  /** 一覧へ戻る入口を添えるか */
  backToList: boolean
}

/** 定義の識別（DSL の版と作業ロール）を1つの文字にする */
export function definitionKeyOf(definition: TableDefinition): string {
  return JSON.stringify([definition.definitionId.dslHash, definition.definitionId.workRoleId])
}

/** 入力の起点の判定の材料 */
export interface ReconcileFormInput {
  /** 読み終えた定義 */
  definition: TableDefinition
  /** 作成か更新か */
  mode: FormMode
  /** 更新の今の値（作成では空の組） */
  rowValues: Readonly<Record<string, CellValue>>
  /** 先頭だけを受けたカラム */
  truncated: readonly string[]
  /** 今の表示のタイムゾーン（時点を表す型が無いフォームは null） */
  timeZone: string | null
}

/** 入力の起点の判定の結果 */
export type FormReconciliation =
  /** 今のフォームのままでよい */
  | { kind: 'keep' }
  /** フォームを開く */
  | { kind: 'open'; form: FormState }
  /** 定義が変わったので起点を作り直す（知らせも置き換える） */
  | { kind: 'rebase'; form: FormState; notice: TopNotice | null }

/**
 * 今のフォームと読み終えた材料から、フォームを開く・作り直す・そのままにするを決める。
 *
 * @param form 今のフォーム（まだ開いていなければ null）
 * @param input 定義・作成か更新か・今の値・先頭だけを受けたカラム・今の表示のタイムゾーン
 */
export function reconcileForm(
  form: FormState | null,
  input: ReconcileFormInput,
): FormReconciliation {
  const { definition, mode, rowValues, truncated, timeZone } = input
  const key = definitionKeyOf(definition)
  if (form === null) {
    const initial = initialInputs(definition.detailColumns, mode, rowValues, truncated, timeZone)
    return {
      kind: 'open',
      form: {
        definitionKey: key,
        initial,
        current: initial,
        version: 0,
        timeZone,
        overlapChoices: {},
        checks: {},
      },
    }
  }
  if (form.definitionKey === key) {
    return { kind: 'keep' }
  }
  // 開いたときに固定したタイムゾーンを使い続ける（固定が無いフォームに時点の型が増えたときだけ今の値で固定する）
  const fixed = form.timeZone ?? timeZone
  const initial = initialInputs(definition.detailColumns, mode, rowValues, truncated, fixed)
  const current: Record<string, string> = { ...initial }
  // 入力不可の参照の項目に変わったカラムの入力も捨てる（D35）
  const nowLocked = lockedReferenceColumns(definition.detailColumns, mode, truncated)
  let discarded = false
  for (const [column, value] of Object.entries(form.current)) {
    if (Object.hasOwn(initial, column) && !nowLocked.has(column)) {
      current[column] = value
    } else if (value !== form.initial[column]) {
      discarded = true
    }
  }
  return {
    kind: 'rebase',
    form: {
      definitionKey: key,
      initial,
      current,
      version: form.version + 1,
      timeZone: fixed,
      overlapChoices: form.overlapChoices,
      checks: {},
    },
    notice: discarded
      ? { keys: ['tables.form.definitionChangedDiscard'], backToList: false }
      : null,
  }
}
