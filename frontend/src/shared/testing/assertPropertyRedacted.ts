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
// 性質のテストを、失敗の報告に反例の値を出さずに流す（テストからだけ使う）。秘密に似た値（JWT の形・招待のトークンに似た値）を
// 作る性質のテストで、失敗の報告とテストの記録に値が残らないようにする。種（seed）・道（path）・回数だけを載せて投げるので、
// 再現は fc.assert の引数に { seed, path } を足して流す。
// fast-check の既定の報告（反例の値を載せる）を外し（noDefaultPlugins）、代わりにこの報告のプラグインを入れる。
import * as fc from 'fast-check'

/** 失敗したときに、種・道・回数だけを載せた誤りを投げる報告のプラグイン */
function redactedReporter<Ts>(): fc.Plugin<Ts> {
  return () => ({
    onAllRunsComplete: (details) => {
      if (details.failed) {
        throw new Error(
          `property failed: seed=${details.seed} path=${details.counterexamplePath ?? ''} runs=${details.numRuns}`,
        )
      }
    },
  })
}

/** 性質を確かめる。失敗のときは反例の値を出さずに、種・道・回数だけを載せて拒む */
export async function assertPropertyRedacted<Ts>(
  property: fc.Property<Ts>,
  params: fc.Parameters<Ts> = {},
): Promise<void> {
  await fc.assert(property, {
    ...params,
    noDefaultPlugins: true,
    plugins: [...(params.plugins ?? []), redactedReporter<Ts>()],
  })
}
