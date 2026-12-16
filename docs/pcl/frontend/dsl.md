# DSL の管理の画面（dsl）のテストの PCL

`frontend/src/features/dsl/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `format.test.ts` | [UI] |
| `diffCounts.test.ts` | [UI] |
| `submitInput.test.ts` | [UI]・[Prop] |
| `api/dslApi.test.ts` | [UI] |
| `DslTabs.test.tsx` | [UI] |
| `DslWarningList.test.tsx` | [UI] |
| `DslHistoryTable.test.tsx` | [UI] |
| `DslErrorList.test.tsx` | [UI] |
| `DslMenuTree.test.tsx` | [UI] |
| `DslStatusPanel.test.tsx` | [UI] |
| `DslConfirmDialog.test.tsx` | [UI] |
| `DslSubmitForm.test.tsx` | [UI] |
| `DslDiffTable.test.tsx` | [UI] |
| `DslPreviewPanel.test.tsx` | [UI] |
| `DslAdminPage.test.tsx` | [UI] |

パスは `frontend/src/features/dsl/` からの相対です。

## 表の目次

1. DSL の管理の画面の登録（`registration`）（8 列）
2. 表示の書式（`format`）（5 列）
3. 違いの数え方（`diffCounts`）（3 列）
4. 投入の入力（`submitInput`）（13 列）
5. DSL の管理の API（`dslApi`）（13 列）
6. ファイル名の読み取り（`fileNameFromContentDisposition`）（7 列）
7. 誤りの一覧の読み取り（`readErrorReport`）（10 列）
8. タブ（`DslTabs`）（4 列）
9. 照合の警告の一覧（`DslWarningList`）（6 列）
10. 適用の履歴（`DslHistoryTable`）（8 列）
11. 誤りの一覧（`DslErrorList`）（13 列）
12. メニューの木（`DslMenuTree`）（8 列）
13. 今の状態（`DslStatusPanel`）（13 列）
14. 確かめる表示（`DslConfirmDialog`）（15 列）
15. 投入の入力（`DslSubmitForm`）（11 列）
16. 違いの表（`DslDiffTable`）（17 列）
17. プレビュー（`DslPreviewPanel`）（20 列）
18. DSL の管理の画面（`DslAdminPage`・読み込みと表示）（8 列）
19. DSL の管理の画面（`DslAdminPage`・操作の流れ）（14 列）
20. DSL の管理の画面（`DslAdminPage`・失敗と権限）（16 列）

## 重複候補の要約

- 全体で 20 枚の表・212 列（重複を消す前は 229 列。2巡目 段3 で 9 列を外した）。重複が疑われる列の組は約 55 組（各表の「重複候補」の項目の数。1項目に複数の組を含むものがある）。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - 消した列は無い。テストの件数は 171 のまま（`it.each` の1行を1件と数える）。
  - まとめた（同じファイルの中の同じ形）: 辞書を引くだけの英語の確かめ（`DslErrorList` の2件、`DslStatusPanel` の3件）をファイルごとに1つの it.each に、アクセシビリティの確かめ（`DslStatusPanel` の3件、`DslErrorList`・`DslDiffTable`・`DslPreviewPanel` の各2件）を部品ごとに1つの it.each に、`dslApi` の投入の source の2件、`DslMenuTree` の HTML に見える文字の2件、`DslAdminPage` の権限なし（403 `ACCESS_DENIED`）の2件をそれぞれ1つの it.each にした。
  - 補助の写しを共通の補助へ寄せた（確かめは変えない）: `DslAdminPage` の problem+json の応答を `src/shared/testing/apiResponses` の `problemJsonResponse` に、`dslApi` の本文の無い 204 を `noContent` にした。
  - 残した（まとめない）候補: 各表の変換メモの 34 か所（まとめた: 9 か所）。多くは、別の層・別の部品の表との重なり、ファイルに1件しか無い英語の確かめ、1つの it の中の列、性質ベースの例の列、列を減らす案。
- 段3で消した列（8 列）: `registration` の C01・C07、`diffCounts` の C02、`DslErrorList` の C06、`DslMenuTree` の C05、`DslStatusPanel` の C14、`DslSubmitForm` の C04、`DslDiffTable` の C12。`DslMenuTree` の C01 と `DslSubmitForm` の C02 は、消した列を含めるために確かめを全文の一致に変えた。残した消す候補: `fileNameFromContentDisposition` の C04・C05（別の分岐）、`DslConfirmDialog` の C04 の後半（前提が違う）、`DslPreviewPanel` の C14（警告の場所の確かめが子に無い）。
- 部品ごとの英語の辞書の引き当てだけを確かめる列が 15 列ある（`DslTabs` C04・`DslWarningList` C05・`DslHistoryTable` C08・`DslErrorList` C10/C12・`DslStatusPanel` C08/C11/C15・`DslConfirmDialog` C08/C14・`DslSubmitForm` C12・`DslDiffTable` C10/C17 の一部・`DslPreviewPanel` C15・`DslAdminPage`（失敗）C13）。辞書の抜けは `registration` の C08（ja と en のキーの組の一致）で拾え、画面の層の英語の確かめ（`DslAdminPage`（読み込み）C07）が上位にあるため、まとめる候補。言語で書式を変える振る舞いの列（コロン・括弧・中黒とカンマの切り替え、名前は訳さない）は残す価値がある。 → 段4: 同じファイルに辞書を引くだけの英語の it が複数あった `DslErrorList`（C10・C12）と `DslStatusPanel`（C08・C11・C15）を、ファイルごとに1つの it.each にまとめた。ほかの部品は、ファイルに辞書を引くだけの英語の it が1件しか無いか（`DslTabs`・`DslWarningList`・`DslHistoryTable`・`DslSubmitForm`・`DslPreviewPanel`・`DslAdminPage`）、日本語と英語を1つの it で描く・axe と合わせた it のため（`DslConfirmDialog`・`DslDiffTable`）、残した。
- 2巡目 段3（重なったテストを消す・まとめる）の結果（理由は各表の変換メモに書いた）:
  - 消した 9 列（部品ごとの英語の辞書を引くだけの列）: `DslTabs` の C04、`DslHistoryTable` の C08、`DslErrorList` の C12、`DslStatusPanel` の C08・C11・C15、`DslConfirmDialog` の C08、`DslSubmitForm` の C12、`DslPreviewPanel` の C15。
  - 足した: `registration` の C08 に、すべての鍵で ja と en の差し込みの名前が同じことの確かめ（消した列のうち差し込みのある文言の en を守るため。表 1 の変換メモ）。
  - 残した: `DslErrorList` の C10（全数と一覧の数が違う唯一の入力）、言語で書式や名前の扱いを変える列（`DslErrorList` の C05 のコロン、`DslSubmitForm` の C03 の半角の括弧、`DslDiffTable` の C05 のカンマ・C10 の日本語と英語の案内・C11 の訳さない名前、`DslWarningList` の C05 と `DslMenuTree` の C04 の訳さない名前）、make-you-chic-ui の既定の文言（日本語）を画面の言語で上書きする列（`DslConfirmDialog` の C14、`DslAdminPage`（失敗）の C13）、操作ごとの本文の選び分けを英語で見る `DslConfirmDialog` の C11、画面の英語の確かめ（`DslAdminPage`（読み込み）の C07）。
- 1つの部品に axe の確かめが2つ以上あるもの（まとめる候補）: `DslStatusPanel`（3つ: C12・C16・C17）、`DslErrorList`（2つ: C14・C15）、`DslDiffTable`（2つ: C17・C18）、`DslPreviewPanel`（2つ: C20・C21）。 → 段4: 4つの部品とも、部品ごとに1つの it.each（状態ごとの行）にまとめた（行の数は前の it の数と同じ）。
- 目立つもの:
  - `DslDiffTable#counts the changes of the tables and of the columns` は描かずに `diffCounts` の関数を呼ぶだけで、`diffCounts#sums the tables and the columns of all schemas` と同じ関数・同じ見本の入力。同じ層で消す候補。→ 消した。
  - `DslMenuTree#keeps the full-width parentheses around the schema and table names in Japanese` と `DslMenuTree#opens only the first level and shows Japanese labels with physical names`、`DslSubmitForm#keeps the full-width parentheses around the file size in Japanese` と `DslSubmitForm#reads a file of exactly 10MB as text and submits it as UPLOAD` は、同じ入力・同じ OU を部分一致と全文の一致で確かめる違いだけ。片方は消す候補。→ 後者の側の確かめを全文の一致にして、前者の2つを消した。
  - `DslStatusPanel#shows no warning when the applied DSL is in use` と `DslStatusPanel#shows no pruned warning when nothing was pruned, and shows it in English`（前半）は同じ既定の状態の入力で、前者が後者の OU を含む。→ 後者の前半を消した。
  - `DslPreviewPanel#keeps server text that looks like HTML as text` は、子の部品（`DslWarningList#keeps the message of the server as text`・`DslMenuTree#keeps $place that looks like HTML as text`（a label。段4で it.each の行にした））と同じ描く経路を通る。→ 警告の場所（path）の確かめが子に無いため残した。
  - `DslAdminPage#shows the error list with the focus on the count and keeps the input for 422` と `DslErrorList#draws only the first 100 of 128 errors and shows the rest` は同じ形の入力（全 128件・一覧 100件）と同じ件数の OU。画面の側はフォーカスと入力を残すことに絞る候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
  - `registration` の C01（DSL だけの登録の検査）は C02（認証と合わせた検査）に含まれる。→ 消した。
  - `submitInput` の例の値のバイト数（C01〜C03）は性質ベースのテスト（C05）でほぼ覆われる（性質ベースは決まりで要るため、例の値の方をまとめる候補）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。

## 表

## 登録・純粋な関数

### DSL の管理の画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 認証の登録と合わせてシェルの登録の検査 | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 道の定義 |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ サイドバーの項目の定義 |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ サイドバーの管理の項目を選ぶ |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.6 | └ 登録の文言（ja・en） |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.7 | └ 道の画面を Suspense の中で描く（API は応答を返さない） |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[ログインの状態]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理者 |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 管理者でない利用者 |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[登録の検査]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 例外を出さない | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[道]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 機能の ID は `dsl`、道は1つ（`/admin/dsl`・シェルの中・管理者向け） |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 画面は遅延読み込みで、読み込み後に画面の印が出る |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[サイドバー]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 順（210）・管理者にだけ・編集のアイコン |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ 項目は `dsl` の1つ（文言のキー・道） |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 項目を出さない（空） |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[文言]** |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ja と en のキーの組が一致し、すべて `dsl.` で始まり、空でない |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 失敗の code は9つで、どれにも ja の文言がある |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.3 | └ `DSL_BUSY` の文言が決めた文で、大きさの上限の文言に 10MB を含む |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.4 | └ 誤りの種類・取り込みの元・違いの種類の ja の文言がある |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.5 | └ ja と en の差し込み（`{{…}}`）の名前がすべての鍵で同じ |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C02: `dsl registration#passes the checks of the application shell together with the other features`（認証と合わせて） [UI] — DSL だけの検査（元の C01）は消した
- C03: `dsl registration#registers the DSL screen as an ADMIN route inside the application shell` [UI]
- C04: `dsl registration#shows the sidebar item to an administrator, with an edit icon`（定義） [UI]
- C05: 同上（管理者で選ぶ） [UI]
- C06: `dsl registration#hides the sidebar item from users without the administrator flag`（管理者でない） [UI] — 未ログインの確かめ（元の C07）は消した
- C08: `dsl registration#has every message in Japanese and in English with keys starting with dsl.` [UI]
- C09: `dsl registration#has a message for each of the nine codes including DSL_BUSY and the 10MB limit` [UI]
- C10: `dsl registration#loads the screen lazily` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01（DSL だけの登録の検査。残す側は C02）。検査は登録ごと・項目ごとに同じ決まりを当て、DSL の項目の道は DSL の登録の道（`/admin/dsl`）を指すため、認証の登録を足しても DSL の側の問題が消える組は無い。C02 が同じ検査を DSL の登録に当てる。
- 消した: C07（未ログイン。残す側は C06）。`selectAdminSidebarItems` は `!loggedIn || !admin` の1つの分岐で空を返す。未ログインの空は `navigationItems` の表（app の PCL）でも確かめる。
- 重複候補: C08 の文言のキーの一致の確かめは、groupadmin・roleadmin・useradmin の登録のテストと同じ形で、機能をまたいで `describe.each` にまとめる余地がある。C09 の失敗の code ごとの文言の確かめは、`DslAdminPage` の英語の文言の確かめ（画面の表を参照）とは見る言語が違う（ここは ja だけ）。 → 残した（まとめない）: 機能をまたぐ重なりで、同じファイルの同じ形のテストではない（機能をまたいではまとめない）。
- C08 は ja と en の差し込み（`{{name}}`）の名前の一致と HTML の印を確かめていない（groupadmin の登録のテストは確かめる）。[要確認: DSL の文言に差し込みの名前の一致の検査が要るか] → 2巡目 段3 で、差し込みの名前の一致を C08 に足した（OU-4.5）。HTML の印の検査は足していない。
- 足した（2巡目 段3）: C08 に、すべての鍵で ja と en の差し込みの名前が同じことの確かめを足した（useradmin の登録のテストと同じ形）。部品ごとの英語の辞書を引くだけの確かめ（`DslTabs` C04・`DslHistoryTable` C08・`DslErrorList` C12・`DslStatusPanel` C08・C11・C15・`DslConfirmDialog` C08・`DslSubmitForm` C12・`DslPreviewPanel` C15）を消すにあたり、そのうち差し込みのある文言（履歴の戻すのボタンの日時、スキーマの数、落とした項目の件数と上限）の en の差し込みを、すべての鍵の検査で守るため。

### 表示の書式（`format`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ID を短くする（`shortHash`）]** |  |  |  |  |  |
| IN | IN-1.1 | └ 12 文字より長い ID | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 12 文字より短い ID |  | ◯ |  |  |  |
| IN | IN-2 | **[ファイルの大きさ（`formatBytes`）]** |  |  |  |  |  |
| IN | IN-2.1 | └ 1KB 未満 |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 1KB 以上 1MB 未満（端数あり） |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 1MB 以上（端数あり） |  |  |  |  | ◯ |
| OU | OU-1 | **[ID]** |  |  |  |  |  |
| OU | OU-1.1 | └ 先頭の 12 文字 | ◯ |  |  |  |  |
| OU | OU-1.2 | └ そのまま |  | ◯ |  |  |  |
| OU | OU-2 | **[大きさ]** |  |  |  |  |  |
| OU | OU-2.1 | └ `B` の単位で整数 |  |  | ◯ |  |  |
| OU | OU-2.2 | └ `KB` の単位で小数1桁 |  |  |  | ◯ |  |
| OU | OU-2.3 | └ `MB` の単位で小数1桁 |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `format#shortens an ID to its first 12 characters`（長い・短い） [UI] — 独立した2つの入力を分けた
- C03〜C05: `format#formats the size of a file`（B・KB・MB） [UI] — 独立した3つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- ちょうど 12 文字の ID と、ちょうど 1024B・1MB の境目は確かめていない。[要確認: 境目の値の表示を決めているか]

### 違いの数え方（`diffCounts`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[適用中の DSL]** |  |  |  |
| IN | IN-1.1 | └ ある |  ◯ | ◯ | ◯ |
| IN | IN-2 | **[スキーマの違い]** |  |  |  |
| IN | IN-2.1 | └ 追加・削除・変更・変更なしが混ざる（表は無い） | ◯ |  |  |
| IN | IN-2.3 | └ スキーマが無い |  | ◯ |  |
| IN | IN-2.4 | └ 変更なし・変更のスキーマ2つに、同じ見本の表の組（追加・削除・変更・変更なしの表と列） |  |  | ◯ |
| OU | OU-1 | **[スキーマの数（`countSchemaChanges`）]** |  |  |  |
| OU | OU-1.1 | └ 種類ごとの数で、変更なしは数えない | ◯ |  |  |
| OU | OU-1.3 | └ すべて0 |  | ◯ |  |
| OU | OU-2 | **[表と列の数]** |  |  |  |
| OU | OU-2.1 | └ 全スキーマの表を合わせて並べる（`allTables`） |  |  | ◯ |
| OU | OU-2.2 | └ 表の種類ごとの数を全スキーマで合計（`countTableChanges`） |  |  | ◯ |
| OU | OU-2.3 | └ 列の種類ごとの数を全スキーマで合計（`countColumnChanges`） |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `diffCounts#counts the schemas by change and leaves the unchanged ones out` [UI]
- C03: `diffCounts#counts no schema when there are none` [UI]
- C04: `diffCounts#sums the tables and the columns of all schemas` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02 `diffCounts#counts every schema as added when nothing is applied yet`（残す側は C01）。`countSchemaChanges` は分岐を持たず `appliedExists` を見ないため、C01 の追加を数える確かめと同じ道を通る。

### 投入の入力（`submitInput`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[UTF-8 のバイト数（`utf8ByteLength`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ASCII の文字 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 2バイト・3バイトの文字（日本語・アクセント付き） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ サロゲートペアの文字（絵文字） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 対にならないサロゲート（上位・下位・後ろに ASCII） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ ランダムな文字列（書記素・任意のコード単位） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[ファイルを選ぶ入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ちょうど 10MB のファイル |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 10MB を1バイト超えるファイル |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ ファイルが無く、貼り付けの文字だけがある |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[貼り付けの入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ ちょうど 10MB のバイト数の文字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 10MB を1バイト超える文字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ 文字の数は上限より少ないが、バイト数で上限を超える日本語 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.4 | └ 貼り付けの文字が空で、ファイルだけがある |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.5 | └ 貼り付けの文字とファイルの両方がある |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[バイト数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 文字ごとの UTF-8 のバイト数の合計 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 対にならないサロゲートは置き換えの文字の 3 バイトに数える |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ いつも `TextEncoder` の長さと一致 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[投入の可否（`submitReadiness`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `ready` |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ `tooLarge` |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-2.3 | └ `empty`（選んでいない方の入力は使わない） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3 | **[投入する中身（`readSubmitPayload`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ファイルの中身と取り込みの元 `UPLOAD` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `null` で、ファイルを読まない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 貼り付けの文字と取り込みの元 `PASTE`（ファイルは使わない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `submitInput#counts the UTF-8 bytes of Japanese, emoji and lone surrogates like TextEncoder`（ASCII・2〜3バイト・絵文字・対にならないサロゲート） [UI] — 独立した入力を文字の種類ごとに分けた
- C05: `submitInput#always agrees with the length of TextEncoder` [Prop]
- C06: `submitInput#accepts a file of exactly 10MB and rejects one byte more without reading it`（ちょうど） [UI]
- C07: 同上（1バイト超え） [UI] — 同じメソッドの独立した2つの入力を分けた
- C08〜C10: `submitInput#judges a pasted text by its UTF-8 bytes`（ちょうど・1バイト超え・日本語でバイト数が超え） [UI]
- C11〜C13: `submitInput#uses only the chosen input and is empty without it`（貼り付けでファイルだけ・ファイルで貼り付けだけ・貼り付けで両方） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C04（例の値）と C05（性質ベース）は同じ OU（`TextEncoder` と同じバイト数）を別の入力の選び方で確かめる。性質ベースのテストは決まりで要るため消さない。C01〜C03 は C05 の書記素の文字列でほぼ覆われるため、まとめる候補（C04 の対にならないサロゲートは C05 の任意のコード単位でも出るが、例として残す価値がある）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C09 と C10 は同じ OU（`tooLarge`）で、どちらも「バイト数で判定する」の同じ分岐を通る。C10 は「文字の数ではなくバイト数」を示す例で、C08・C09 の文字も日本語を含むため、C10 は同じ層でまとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。

## API の包み

### DSL の管理の API（`dslApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 状態を読む（`getStatus`） | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 下書きを読む（`getPreview`） |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 投入する（`submitPreview`・貼り付け） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 投入する（`submitPreview`・ファイル） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 内部DB から生成する（`generatePreview`） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 履歴から戻す（`restoreRevision`・ID に `/` と空白を含む） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 適用する（`applyPreview`） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.8 | └ 下書きを捨てる（`discardPreview`） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.9 | └ 履歴を読む（`getHistory`） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.10 | └ 下書きを取り出す（`downloadPreview`） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.11 | └ 適用中を取り出す（`downloadApplied`） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功（JSON・知らない項目を含む） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 204（本文なし） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 404 の Problem Details |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 200 で本文が JSON でない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.5 | └ 200 の本文と、ファイル名の付いた `Content-Disposition` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 200 の本文で、`Content-Disposition` なし |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ GET `/api/admin/dsl/status` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `/api/admin/dsl/preview` に、アクセストークンの `Authorization` ヘッダーを付ける |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ POST `/api/admin/dsl/preview?source=PASTE`、`application/yaml` で本文はそのまま |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 道の `source=UPLOAD`（段4で、POST・`application/yaml`・本文はそのまま、の確かめも C03 とそろえた） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ POST `/api/admin/dsl/preview/generate` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ POST `/api/admin/dsl/history/<符号化した ID>/restore` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ `/api/admin/dsl/apply` に JSON で下書きの ID を送る |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.8 | └ DELETE `/api/admin/dsl/preview` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.9 | └ `/api/admin/dsl/history` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.10 | └ `/api/admin/dsl/preview/download` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.11 | └ `/api/admin/dsl/applied/download` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 応答の本文を読んだ値を返す | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ `undefined` で解決する |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 状態コードと `code` を持つ `response` の失敗で拒否する |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ `network` の失敗で拒否する |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ サーバーのファイル名と中身を返す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.6 | └ 既定のファイル名を返す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `dslApi#reads the status and the preview with the access token`（状態） [UI]
- C02: 同上（下書き） [UI] — 同じメソッドの2つの呼び出しを分けた
- C03: `dslApi#submits the text as application/yaml with $source as the source in the query`（PASTE） [UI] — 段4で C04 と it.each の2行にした（元は `#submits the text as application/yaml with the source in the query`）
- C04: 同上（UPLOAD） [UI] — 元は `#sends UPLOAD as the source of a file`。段4で確かめを C03 とそろえた
- C05〜C07: `dslApi#posts generate, restore and apply to their paths`（生成・戻す・適用） [UI]
- C08: `dslApi#discards the preview and reads the history`（捨てる） [UI]
- C09: 同上（履歴） [UI]
- C10: `dslApi#rejects with the status and the code of a failure` [UI]
- C11: `dslApi#rejects as a network error when a success body is not JSON` [UI]
- C12: `dslApi#downloads the preview and the applied DSL with the file name of the server`（下書き） [UI]
- C13: 同上（適用中） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C04 は同じ関数で、道の `source` の値だけが違う。C04 は C03 の確かめの一部（道）だけを見るため、同じ層で `it.each` にまとめる候補。 → まとめた: C03・C04 を `dslApi#submits the text as application/yaml with $source as the source in the query` の it.each の2行（PASTE・UPLOAD）にした。確かめは両方の行で、道・POST・Content-Type・本文の4つにそろえた（C04 に OU-1.3 の道以外の確かめが足された）。
- 重複候補: C13 の既定のファイル名は、`fileNameFromContentDisposition` の表の C04（ヘッダーなし）と同じ分岐を通る。API の包みが名前の読み取りを呼んでいることの確かめとして残す価値はあるが、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C10・C11 の失敗の読み取りは共通の `apiClient`・`toApiError` の振る舞いで、ほかの機能の API のテスト（useradmin など）にも同じ形がある。機能をまたいだ重複（共通の部品の側に寄せる候補）。 → 残した（まとめない）: 機能をまたぐ重なりで、同じファイルの同じ形のテストではない（機能をまたいではまとめない）。

### ファイル名の読み取り（`fileNameFromContentDisposition`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[`Content-Disposition` の値]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 引用符付きの `filename` | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 引用符なしの `filename` |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ `filename` と、UTF-8 の拡張の `filename*` の両方 |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 値なし（`null`） |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ ファイル名の指定なし |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 空のファイル名 |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 拡張の `filename*` の符号化が壊れている |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[ファイル名]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 指定のファイル名 | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 拡張の側を復号したファイル名（拡張を優先） |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 既定の `dsl.yaml` |  |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `fileNameFromContentDisposition#reads the quoted, the unquoted and the extended file names` [UI] — 独立した3つの入力を分けた
- C04〜C07: `fileNameFromContentDisposition#falls back to dsl.yaml when the name cannot be read` [UI] — 独立した4つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した: C04 と C05（値なし・指定なし）。実装は値なし（`null`）を先の `if (!header)` で分けて返し、指定なしは最後の `name || DEFAULT_DOWNLOAD_FILE_NAME` で既定にするため、別の分岐。
- `dslApi` の表の C13 とも重なる（そちらを参照）。

### 誤りの一覧の読み取り（`readErrorReport`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[失敗の値]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 422 `DSL_INVALID` の Problem Details | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ `network` の失敗 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 値が無い（`undefined`） |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ `code` の無い `response` の失敗 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[本文の数と一覧]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 数と一覧があり、行・列・道が有る・null・欠けるものが混ざる | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 数も一覧も無い |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 数が 0 で一覧が空 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 数が整数でない |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 一覧が配列でない |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 一覧の項目に `message` が無い |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.7 | └ 一覧の項目の行が数でない |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 数と一覧を返し、欠けた行・列・道は `null` にそろえる | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `undefined`（知らない失敗として扱う） |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `readErrorReport#reads the total and the errors of DSL_INVALID` [UI]
- C02〜C07: `readErrorReport#treats a body without a usable total or errors as an unknown error` [UI] — 独立した6つの入力を分けた
- C08〜C10: `readErrorReport#reads nothing from a network error or a value that is not an error` [UI] — 独立した3つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C02〜C10 は同じ OU だが、どれも別の検査の分岐（本文の形の検査）を通るため重複ではない。`it.each` にまとめると読みやすくなる程度。 → 残した（まとめない）: 1つの it の中の入力（またはループ）を列に分けたもので、it.each に分けるとケースの数が変わる。
- `DslErrorList` の表（下）で、`readErrorReport` が `undefined` を返したときの画面の振る舞いを確かめる。

## 画面の部品

### タブ（`DslTabs`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |
| IN | IN-2.1 | └ 描いた直後（操作なし） | ◯ |  |  | ◯ |
| IN | IN-2.2 | └ 先頭のタブで右の矢印のキー |  | ◯ |  |  |
| IN | IN-2.3 | └ 別のタブを押す |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |
| OU | OU-1.1 | └ 名前の付いたタブの並びがあり、プレビューが選ばれ、そのパネルだけを出す | ◯ |  |  |  |
| OU | OU-2 | **[切り替え]** |  |  |  |  |
| OU | OU-2.1 | └ 次のタブを選んだと知らせ、フォーカスが移り、そのパネルを出す |  | ◯ |  |  |
| OU | OU-2.2 | └ 押したタブを選んだと知らせ、そのパネルを出す |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |
| OU | OU-3.1 | └ axe の違反が無い |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslTabs#selects the preview first and shows only its panel` [UI]
- C02: `DslTabs#moves between the tabs with the arrow keys and clicks`（矢印のキー） [UI]
- C03: 同上（押す） [UI] — 前の段の状態を引き継ぐ流れだが、操作が独立しているため分けた
- C05: `DslTabs#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04（英語の文言）は部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` の表の C08（ja と en のキーの組の一致）と、`DslAdminPage` の英語の画面の確かめ（後の表）に含まれる。同じ層でまとめる候補（キーの一致の検査で辞書の抜けは拾えるため）。 → 残した（まとめない）: ファイルに辞書を引くだけの英語の確かめが1件しか無く、同じファイルにまとめる相手が無い（ファイルをまたいではまとめない）。 → 2巡目 段3 で消した（下）。
- 矢印のキーの左・Home・End は確かめていない（make-you-chic-ui の Tabs の振る舞い）。
- 消した（2巡目 段3）: C04（英語のタブの文言）は、`dsl registration#has every message in Japanese and in English with keys starting with dsl.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと・差し込みの名前の一致）に含まれる。部品はタブの文言を `dsl.tab.*` の鍵から引くだけで、言語で書式や振る舞いを変えない。英語の画面のプレビューのタブは、`DslAdminPage` の英語の画面の確かめ（表 18 の C07）も見る。

### 照合の警告の一覧（`DslWarningList`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  | ◯ |  |
| IN | IN-2 | **[警告]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 型の違い・無いカラム（2件）・照合できない（道なし）が混ざる | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-2.2 | └ 上に、スキーマの名前の違いを足す |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 文言に HTML のタグの形を含む |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 警告が無い |  |  |  | ◯ |  |  |
| OU | OU-1 | **[まとめ方]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 種類ごとに見出しでまとめ、照合できないを先頭に置く | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 同じ種類の件数分の項目を並べ、道と文言を区切りの印でつなぐ | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 道の無い警告は区切りの印を出さない | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ スキーマの名前の違いは照合できないの次（照合しなかった種類の集まりに入り、表の欠けは入らない） |  | ◯ |  |  |  |  |
| OU | OU-2 | **[文言]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ サーバーの文言を文字のまま出し、スクリプトの要素を作らない |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 食い違いが無いことを示す |  |  |  | ◯ |  |  |
| OU | OU-2.3 | └ 見出しは英語で、道は訳さない |  |  |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反が無い |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslWarningList#groups the warnings by kind with the not-compared warning first` [UI]
- C02: `DslWarningList#puts SCHEMA_MISMATCH among the not-compared kinds, after the unavailable target` [UI]
- C03: `DslWarningList#keeps the message of the server as text` [UI]
- C04: `DslWarningList#tells that there is no warning` [UI]
- C05: `DslWarningList#shows English headings without translating the places` [UI]
- C06: `DslWarningList#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05（英語の見出し）は部品ごとの英語の辞書の引き当て。「道は訳さない」は C01 の道の表示と同じ分岐（道は辞書を通らない）。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補。 → 残した（まとめない）: ファイルに辞書を引くだけの英語の確かめが1件しか無く、同じファイルにまとめる相手が無い（ファイルをまたいではまとめない）。
- 文字のまま出す（C03）の確かめは、`DslErrorList` の表にも同じ形がある（そちらを参照）。部品ごとに描く経路が別のため、重複ではない。

### 適用の履歴（`DslHistoryTable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[読み込みの状態]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 読めた（適用中の版と、適用した人の分からない古い版） | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ 読めた（履歴が空） |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 読み込み中 |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 読めなかった |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 古い版の戻すを押す |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 適用中を取り出すを押す |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ ほかの処理中で、古い版を戻している途中 |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ もう一度読み込むを押す |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[行]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ サーバーの順で並べ、日時（時差付き）・適用した人・短い ID を出す | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 適用中の版にだけ文字で印を付ける | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 適用した人が分からない版は「不明」 | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[操作]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 押した版を渡して戻すを知らせる（日時を含むボタンの名前） |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 取り出すを1回知らせる |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 戻すのボタンを止め、戻している版は処理中の印、取り出すは押せる |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 読み直しを1回知らせる |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[状態の表示]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ まだ適用していないことを示す |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 読み込み中の印 |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反が無い |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslHistoryTable#lists the history in the order of the server with the applied mark in text` [UI]
- C02: `DslHistoryTable#restores an older version and downloads the applied one`（戻す） [UI]
- C03: 同上（取り出す） [UI] — 同じメソッドの独立した2つの操作を分けた
- C04: `DslHistoryTable#disables the restore while busy but keeps the download` [UI]
- C05〜C07: `DslHistoryTable#shows the empty, loading and failed states`（空・読み込み中・失敗） [UI] — 描き直す3つの入力を分けた
- C09: `DslHistoryTable#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08（英語の文言）は部品ごとの英語の辞書の引き当て。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補（日時の時差の書式は `src/shared/format` の側で確かめる）。 → 残した（まとめない）: ファイルに辞書を引くだけの英語の確かめが1件しか無く、同じファイルにまとめる相手が無い（ファイルをまたいではまとめない）。 → 2巡目 段3 で消した（下）。
- 消した（2巡目 段3）: C08（英語の見出し・「不明」・戻すのボタンの名前）は、`dsl registration#has every message in Japanese and in English with keys starting with dsl.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと・差し込みの名前の一致）に含まれる。部品は見出しと「不明」を鍵から引き、戻すのボタンの名前は `dsl.history.restoreLabel` に日時を差し込むだけで、日時は言語によらず同じ書式（`useDisplayTimeText`）。差し込みの名前（`{{at}}`）は、表 1 の C08 に足した差し込みの名前の一致で守る。
- 重複候補: C02・C03 の戻す・取り出すの操作は、`DslAdminPage` の表の履歴から戻す・取り出す流れ（API の呼び出しまで）とつながる。部品は知らせるところまで、画面は API の呼び出しまでで層が違うため、消す候補ではない。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C07 は失敗の文言そのもの（表示）を確かめていない。[要確認: 失敗の文言の表示を確かめるか]

### 誤りの一覧（`DslErrorList`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 | C10 | C11 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[誤りの報告]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 100件ちょうど | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 100件を超える（全数と一覧が同じ数） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 100件を超える（全数が一覧の数より多い） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 行・列・道の有る誤りと、すべて欠けた誤り（文言に HTML のタグの形） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 危ない形の誤り（大きさの上限）1件だけ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 書式の版の誤り1件だけ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 構文の誤り1件だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 本文の形が分からない（`null`） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 数件（2〜5件） |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |
| IN | IN-2.10 | └ 長い道の誤りを含む2件 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ Tab のキー |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[件数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 先頭に全数と「受け付けていない」を示す | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 残りの案内を出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 先頭の 100件だけを描き、残りの数を示す |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ すべての行を描く | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[表の行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 名前の付いた表に、行・列・道・種類（訳した名前）・文言を出す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 欠けた値はダッシュ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 文言を文字のまま出し、スクリプトの要素を作らない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 1件でも表で出す（理由だけの表示にしない） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[理由だけの表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 種類と理由を全角のコロンでつなぐ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 種類と理由を英語のコロンでつなぎ、全角のコロンを含まない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 表と件数を出さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 表の領域を出さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[分からない形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 一般の文言を出し、表を出さない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5 | **[フォーカスと領域]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 件数の知らせにフォーカスを移す（`tabindex=-1`） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5.2 | └ 表を名前の付いた領域で包み、キーで届く（`tabindex=0`）・Tab でフォーカスが移る |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-6 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `DslErrorList#shows the count first and every error when there are 100 or fewer` [UI]
- C02: `DslErrorList#draws only the first 100 of 128 errors and shows the rest` [UI]
- C03: `DslErrorList#shows the line, column, place, kind and message, with a dash for missing values` [UI]
- C04: `DslErrorList#shows only the reason for a single dangerous-shape error` [UI]
- C05: `DslErrorList#separates the kind and the reason with an English colon on the English screen` [UI]
- C07: `DslErrorList#shows a table for a single syntax error` [UI]
- C08: `DslErrorList#shows a general message when the shape of the body is unknown` [UI]
- C09: `DslErrorList#moves the focus to the count alert when shown` [UI]
- C10: `DslErrorList#shows the count and the rest in English` [UI] — 段4で C12 と it.each の2行にし、2巡目 段3 で C12 を消して1つの it に戻した（元は `#shows English text`）
- C11: `DslErrorList#lets the keyboard reach the table region, which has a name, so that a wide table can be scrolled` [UI]
- C13: `DslErrorList#has no table region when only a single reason is shown` [UI]
- C14: `DslErrorList#has no accessibility violations $state`（with a long place in the table region） [UI] — 段4で C15 と it.each の2行にした
- C15: 同上（with five errors） [UI] — 元は `#has no accessibility violations`

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C14 と C15 は同じ部品の axe の確かめが2つ。部品ごとに1つが決まりのため、長い道の誤りを含む C14 の入力に寄せて1つにまとめる候補。 → まとめた: C14・C15 を `DslErrorList#has no accessibility violations $state` の it.each の2行（with a long place in the table region・with five errors）にした（1つの入力に寄せると列が減るため、行は2つのまま）。
- 重複候補: C04 と C13 は同じ入力（危ない形の誤り1件）で、C04 は「表が無い」、C13 は「表の領域が無い」を確かめる。表の領域は表を包むだけのため、C13 は C04 に含まれる（C04 に1行の確かめを足してまとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 消した: C06 `DslErrorList#keeps the full-width colon between the kind and the reason on the Japanese screen`（残す側は C04）。どちらも日本語の画面で、理由だけを出す同じ分岐（危ない形の誤り1件）を通り、種類の名前と理由を全角のコロンで続けて出す。C04 の `toHaveTextContent` は前後に空白の入らない「種類：理由」の並びを確かめる。
- 重複候補: C10（英語の件数・残りの文言）と C12（英語の領域の名前）は、部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補。C05 は言語でコロンを変える振る舞いを確かめるため、辞書の引き当てだけの列ではない。 → まとめた: C10・C12 を `DslErrorList#shows $name in English` の it.each の2行（the count and the rest・the name of the table region）にした。
- 重複候補: C01 と C02 の件数の表示（OU-1.1）は、C10 にも含まれる。C10 は全数と一覧の数が違う場合（サーバーが 100件だけ返す）の唯一の根拠のため、英語の確かめを外しても入力の形は残す価値がある。 → 残した（まとめない）: 変換メモのとおり両方に残す価値があり、データだけが違う同じ形の it でもない。
- 文字のまま出す（OU-2.3）は `DslWarningList` の表の C03 と同じ形（部品が別のため重複ではない）。
- 消した（2巡目 段3）: C12（英語の表の領域の名前）は、`dsl registration#has every message in Japanese and in English with keys starting with dsl.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと）に含まれる。部品は領域の名前を鍵から引くだけで、名前の付いた領域があることは C11 が日本語で確かめる。
- 残した（2巡目 段3）: C10。辞書を引くだけの英語の確かめの行としてまとめていたが、全数（150）と一覧の数（100）が違う場合に全数と残りの数を全数から出す（`report.total - shown.length`）ことを確かめる唯一の入力のため、消さずに1つの it に戻した（上の重複候補の C01・C02 の項目のとおり）。

### メニューの木（`DslMenuTree`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[木]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 3段の木（表の付いた葉・子を持つ節）と、名前の空の葉 | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ 名前が HTML のタグの形 |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ スキーマ・表の名前が HTML に使う文字を含む |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 空 |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 閉じた2段目の節で Enter のキー |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 開いた1段目の節を押す |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[開閉]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 1段目だけを開き、2段目は閉じる（ボタンの名前と `aria-expanded`） | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 子を出す |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 子を隠す |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[名前]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 日本語の名前と、全角の括弧で包んだスキーマ・表の名前 | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 名前が空ならダッシュ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 英語の名前と開閉の名前、半角の括弧（スキーマ・表の名前は訳さない） |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 文字のまま出し、要素を作らない |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2.5 | └ メニューが無いことを示す |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反が無い |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslMenuTree#opens only the first level and shows Japanese labels with physical names` [UI] — 段3で、表の付いた葉の名前の確かめを全文の一致にした（元の C05 を含めるため）
- C02: `DslMenuTree#opens and closes a deeper level with the keyboard`（開く） [UI]
- C03: 同上（閉じる） [UI] — 一連の流れだが、開く・閉じるの独立した操作を分けた
- C04: `DslMenuTree#shows English labels without translating the physical names` [UI]
- C06: `DslMenuTree#keeps $place that looks like HTML as text`（a label） [UI] — 段4で C07 と it.each の2行にした（元は `#keeps a label that looks like HTML as text`）
- C07: 同上（the pair of schema and table names） [UI] — 元は `#shows the pair of schema and table names as text even with HTML-like characters`
- C08: `DslMenuTree#tells that there is no menu` [UI]
- C09: `DslMenuTree#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05 `DslMenuTree#keeps the full-width parentheses around the schema and table names in Japanese`（残す側は C01）。C01 の同じ節の名前の確かめを `textContent` の全文の一致に変え、C05 と同じ確かめにした。
- 重複候補: C06 と C07 は同じ OU（文字のまま出す）で、名前の側とスキーマ・表の名前の側の別の差し込みの場所を通る。描く経路が違うため重複とまでは言えないが、`it.each` にまとめる候補。 → まとめた: C06・C07 を `DslMenuTree#keeps $place that looks like HTML as text` の it.each の2行（a label・the pair of schema and table names）にした。行ごとに、見える文字の確かめと、作られてはいけない要素（script、b と i）を持つ。
- C04 の開閉のボタンの名前は辞書の引き当て。括弧の言語の切り替えは振る舞いのため、この列は残す価値がある。

### 今の状態（`DslStatusPanel`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C12 | C13 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 既定（適用中と下書きがあり、使われていて、落とした項目なし） | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ 適用中も下書きも無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 下書きの人が消えた・適用中の値が HTML の形 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 読み込み中 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 読めなかった |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 適用中の DSL が読めない（使われていない） |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 起動のときにメニューの項目を落とした |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ もう一度読み込むを押す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ スキーマを読み込むを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ ほかの処理中で、生成している途中 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[適用中と下書き]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 短い ID・全体の ID・人・取り込みの元（訳した名前）・時差付きの日時 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ まだ適用していない・下書きが無いことを示す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 人が分からないときは「不明」 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 値を文字のまま出し、要素を作らない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[読み込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み込み中の文言 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 失敗の文言を出し、読み直しを1回知らせる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[スキーマを読み込む]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 読み込むを1回知らせる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ ボタンを止め、処理中の印を付ける |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ ボタンを押せる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[読めない警告]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 閉じるボタンの無い警告と、やり直しの案内を出し、適用中の行は残す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.2 | └ 警告を出さない（知らせの役割の要素も無い） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-5 | **[落とした項目の警告]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 閉じるボタンの無い警告に、件数と深さの上限を出し、適用中の行は残す |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-6 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `DslStatusPanel#shows the applied DSL and the preview with short IDs, people, sources and local times` [UI]
- C02: `DslStatusPanel#tells that nothing is applied and that there is no preview` [UI]
- C03: `DslStatusPanel#shows an unknown person when the user no longer exists and keeps a script as text` [UI]
- C04: `DslStatusPanel#shows the loading message and the error with a retry`（読み込み中） [UI]
- C05: 同上（失敗と読み直し） [UI] — 描き直す2つの入力を分けた
- C06: `DslStatusPanel#reads the schema from the button and disables it while another operation runs`（押す） [UI]
- C07: 同上（処理中） [UI] — 描き直す2つの入力を分けた
- C09: `DslStatusPanel#shows a warning without a close button when the applied DSL cannot be read, and keeps the applied row` [UI]
- C10: `DslStatusPanel#shows no warning when the applied DSL is in use` [UI]
- C12: `DslStatusPanel#has no accessibility violations $state`（with the unreadable warning） [UI] — 段4で C16・C17 と it.each の3行にした
- C13: `DslStatusPanel#warns with the count and the depth limit when menu items were pruned at startup (FR3.2)` [UI]
- C16: `DslStatusPanel#has no accessibility violations $state`（with the pruned warning） [UI]
- C17: 同上（in the default state） [UI] — 元は `#has no accessibility violations`

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12・C16・C17 は同じ部品の axe の確かめが3つ。部品ごとに1つが決まりのため、読めない警告と落とした項目の警告を両方出した状態（`appliedUnreadable: true` と `prunedMenuItems` を同時に指定）の1つにまとめる候補。 → まとめた: C12・C16・C17 を `DslStatusPanel#has no accessibility violations $state` の it.each の3行（with the unreadable warning・with the pruned warning・in the default state）にした（1つの状態に寄せると列が減るため、行は3つのまま）。
- 消した: C14（落とした項目なし。残す側は C10）。どちらも既定の状態（落とした項目は 0）で `prunedMenuItems > 0` の偽の分岐を通る。落とした項目の警告は知らせの役割を持つ（C15）ため、C10 の「知らせの役割の要素が無い」が C14 の「警告が無い」を含む。
- 重複候補: C08・C11・C15 は、部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補（C15 の件数の差し込みは、差し込みの名前の一致の検査が無いため、残すなら C15 を1つ残す）。 → まとめた: C08・C11・C15 を `DslStatusPanel#shows $name in English` の it.each の3行（the state and the button without translating the IDs・the unreadable warning・the pruned warning）にした。
- 重複候補: C01 の短い ID・人・時差付きの日時は、`DslHistoryTable` の表の C01 と同じ書式の部品（`shortHash`・`formatDateTime`）の確かめ。部品が別のため重複ではないが、書式そのものの確かめは `format` の表の範囲。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 消した（2巡目 段3）: C08・C11・C15（英語の今の状態の領域の名前・取り込みの元・ボタン、読めない警告、落とした項目の警告）は、`dsl registration#has every message in Japanese and in English with keys starting with dsl.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと・差し込みの名前の一致）に含まれる。部品は鍵を引くだけで、落とした項目の件数と上限は `{{count}}`・`{{limit}}` の差し込み（ja の値は C13 が確かめ、en の差し込みの名前は表 1 の C08 に足した確かめが守る）。ID を訳さないことは、`DslAdminPage` の英語の画面の確かめ（表 18 の C07。英語の画面でプレビューの短い ID を出す）と C01 に含まれる。上の重複候補の「残すなら C15 を1つ残す」は、差し込みの名前の一致を表 1 の C08 に足したことで要らなくなった。

### 確かめる表示（`DslConfirmDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |
| IN | IN-2 | **[確かめる種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 下書きの置き換え（投入） | ◯ |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 下書きの置き換え（生成） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 下書きの置き換え（履歴から戻す） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 適用（違いと警告の数あり） |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 適用（スキーマの数がすべて 0） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 適用（警告が 0） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 下書きの破棄（置いた人が消えた） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 開いた直後に Enter のキー |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ Escape のキー |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 背景を押す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ Tab のキーを繰り返す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 適用するを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前の付いたモーダルで、本文と今の下書きの出どころ・置いた人・日時、置き換えるのボタン | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ スキーマ・テーブル・カラムの違いの数と警告の件数 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ スキーマの数の行を、すべて 0 でも出す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 警告が無いことを示す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 破棄の名前と本文、置いた人は「不明」、破棄するのボタンは危険の見た目 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ 生成の本文と置き換えるのボタン（英語） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ 履歴から戻すの本文 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.9 | └ 閉じるボタンの名前が表示の言語（日本語） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.10 | └ 閉じるボタンの名前が英語で、日本語の名前は無い |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.11 | └ 本文がモーダルの説明になる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[閉じ方とフォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 最初のフォーカスはやめる |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ やめるを1回知らせ、確かめるは知らせない |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 閉じて、開いたボタンにフォーカスを戻す |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 背景を押しても閉じず、やめるも知らせない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ フォーカスがモーダルの中に留まる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 確かめるを1回知らせる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslConfirmDialog#shows the source, the person and the time of the current preview before replacing` [UI]
- C02: `DslConfirmDialog#puts the first focus on cancel and sends nothing when cancelled` [UI]
- C03: `DslConfirmDialog#closes with Escape and returns the focus to the opening button` [UI]
- C04: `DslConfirmDialog#does not close when the background is clicked` [UI] — 背景を押した後に Escape で閉じる一連の流れを1列にした
- C05: `DslConfirmDialog#keeps the focus inside the dialog with Tab` [UI]
- C06: `DslConfirmDialog#shows the counts of the differences and of the warnings before applying` [UI]
- C07: `DslConfirmDialog#shows the schema count row even when every schema count is 0` [UI]
- C09: `DslConfirmDialog#tells that there is no warning` [UI]
- C10: `DslConfirmDialog#shows the discard confirmation with a destructive button` [UI]
- C11: `DslConfirmDialog#names the confirm button after the operation for generate and restore in English`（生成・英語） [UI]
- C12: 同上（履歴から戻す・日本語） [UI] — 描き直す2つの入力を分けた
- C13: `DslConfirmDialog#names the close button in the display language`（日本語） [UI]
- C14: 同上（英語） [UI] — 描き直す2つの入力を分けた
- C15: `DslConfirmDialog#describes the dialog with its body text` [UI]
- C16: `DslConfirmDialog#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した: C04 の後半（Escape でやめるを知らせる）。前提が「背景を押した後」で C03 と違い、背景を押したことでやめるが知らされていない（Escape の後に合わせて1回だけ）ことの裏付けになるため。
- 重複候補: C08（英語のスキーマの数の行）・C14（英語の閉じるボタン）は、部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補。C14 の閉じるボタンの名前は make-you-chic-ui の Modal に渡す文言のため、C13 と合わせて `it.each` の1つにまとめる候補。C11 は操作ごとの本文の選び分け（振る舞い）を英語で見るため、言語を日本語にして C12 と `it.each` にまとめる候補。 → 残した（まとめない）: C08 はファイルの中で辞書を引くだけの英語の it が1件だけ。C13・C14 と C11・C12 は、それぞれ1つの it の中の2つの描画（日本語と英語、生成と履歴から戻す）を列に分けたもので、it.each に分けるとケースの数が変わる。
- 重複候補: C02・C03 の「閉じてフォーカスを戻す」は make-you-chic-ui の Modal の振る舞いで、useradmin の `ConfirmActionDialog`・`EditProfileDialog` にも同じ形がある（機能をまたいだ重複。部品の側のテストに任せる候補）。 → 残した（まとめない）: 機能をまたぐ重なりで、同じファイルの同じ形のテストではない（機能をまたいではまとめない）。
- 消した（2巡目 段3）: C08（英語のスキーマの数の行）は、`dsl registration#has every message in Japanese and in English with keys starting with dsl.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと・差し込みの名前の一致）に含まれる。部品は `dsl.confirm.schemaCounts` に数を差し込むだけで、区切り（中黒）は辞書の文の中身。数の差し込みの ja の値は C06・C07 が確かめる。C14（英語の閉じるボタン）は、make-you-chic-ui の Modal の既定の文言（日本語）を画面の言語で上書きすることの確かめのため残した。C11 も操作ごとの本文の選び分けを見るため残した。

### 投入の入力（`DslSubmitForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 入力なし | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2.2 | └ ちょうど 10MB のファイルを選ぶ |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 1KB を超えるファイルを選ぶ |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 10MB を超えるファイルを選ぶ |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 貼り付けに切り替えて文字を打つ |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ バイト数で 10MB を超える日本語を貼り付けた状態 |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ ファイルと貼り付けの両方がある状態で、入力の種類を切り替える |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 読めないファイル |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ ほかの処理中（貼り付けあり） |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[投入のボタン]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 押せず、入力を促す説明が付く | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 押せない |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |
| OU | OU-2 | **[ファイル名]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 選ばれていないことを示す | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 名前と大きさを全角の括弧で示す |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 名前と大きさを半角の括弧で示す（全角を含まない） |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[投入]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ファイルの中身を `UPLOAD` で知らせる |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 貼り付けの文字を `PASTE` で知らせる |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 切り替えてもほかの入力を残し、選んだ方だけを送る |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 知らせない |  |  |  | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[大きさと読み込みの失敗]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 送る前に 10MB を超えると示し、入力の説明にし、ファイルを読まない |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 貼り付けた DSL が 10MB を超えると知らせる |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.3 | └ 読み込めなかったと示す |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-5 | **[書式へのリンク]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 同じオリジンの決まった道で、取り出しの属性付き |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-7 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslSubmitForm#cannot submit without input and guides the user` [UI]
- C02: `DslSubmitForm#reads a file of exactly 10MB as text and submits it as UPLOAD` [UI] — 段3で、名前と大きさの確かめを全文の一致にした（元の C04 を含めるため）
- C03: `DslSubmitForm#shows the chosen file name and size with half-width parentheses in English` [UI]
- C05: `DslSubmitForm#tells before sending that a file over 10MB is too large and never reads it` [UI]
- C06: `DslSubmitForm#submits the pasted text as PASTE and judges it by UTF-8 bytes` [UI]
- C07: `DslSubmitForm#tells that a pasted Japanese text over 10MB in bytes is too large` [UI]
- C08: `DslSubmitForm#keeps the other input when switching and sends only the chosen one` [UI] — 切り替えて送る一連の流れを1列にした
- C09: `DslSubmitForm#shows a message when the file cannot be read` [UI]
- C10: `DslSubmitForm#cannot submit while another operation runs` [UI]
- C11: `DslSubmitForm#links to the JSON Schema on the same origin with a fixed path` [UI]
- C13: `DslSubmitForm#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04 `DslSubmitForm#keeps the full-width parentheses around the file size in Japanese`（残す側は C02）。C02 の名前と大きさの確かめを `textContent` の全文の一致に変えた。大きさの書式（KB・MB）は `format` の表で確かめる。
- 重複候補: C02・C05・C07 は、`submitInput` の表の C06・C07・C10 と同じ判定（ちょうど 10MB は受け、超えると読まずに断る、日本語はバイト数で判定）を画面の層で確かめる。画面の層は文言・説明・ボタンの止めを足して確かめるため消す候補ではないが、判定の境目の確かめは純粋な関数の側に寄せ、画面の側は「超えたときの表示」1つに絞る候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C06 の名前は「UTF-8 のバイト数で判定する」だが、実際に確かめるのは `PASTE` で送ることだけ（判定は C07）。C08 も `PASTE` で送ることを確かめ、C06 の OU を含む。同じ層でまとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C12（英語の文言）は、部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補。 → 残した（まとめない）: ファイルに辞書を引くだけの英語の確かめが1件しか無く、同じファイルにまとめる相手が無い（ファイルをまたいではまとめない）。（同じファイルのもう1つの英語の it は、括弧を半角にする書式の振る舞いを見るもので、辞書を引くだけではない） → 2巡目 段3 で消した（下）。
- 消した（2巡目 段3）: C12（英語のファイルの欄の名前・書式のリンク・投入のボタン）は、`dsl registration#has every message in Japanese and in English with keys starting with dsl.`（表 1 の C08）に含まれる。部品は鍵を引くだけで、英語のファイルの欄の名前は C03（半角の括弧の書式の確かめ）も英語の画面で引く。

### 違いの表（`DslDiffTable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2 | **[違い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 見本の1スキーマ（追加・削除・変更・変更なしの表） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ 100 カラムが変わった表が 100 個 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 適用中が無く、すべて追加 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 変更なしの表だけ |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 表とカラムの名前が HTML のタグの形 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 2つのスキーマ（変更・追加。名前の表示名あり） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 2つのスキーマに同じ名前の表 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 変更なしのスキーマ（変わった表なし）と、表示名だけ変わったスキーマ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 見本の表の組を持つ2つのスキーマ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ 2つのスキーマ（変更・削除） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ すべて表示を入れる |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 行の開くを押す |  |  | ◯ |  | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |
| IN | IN-3.3 | └ 開いた行で Enter のキー |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[件数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 表の違いを種類ごとに数えて示す | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 全スキーマの表を合わせて数える |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 件数の文言が英語 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 既定は変わった表だけを、文字の印とカラムの数の内訳付きで出す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 変わらない表も出し、内訳はダッシュで、開くボタンは無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 100 行を出し、開くまでカラムを描かない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[開閉]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 開いた行のカラムだけを描き、`aria-expanded`・名前が変わり、フォーカスが残る |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 変わった項目を中黒でつなぐ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 閉じてカラムを消す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 変わった項目を英語のカンマでつなぎ、中黒を含まない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 同じ名前の表でもスキーマごとに開閉を分ける |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4 | **[案内]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 適用中が無い案内を出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ すべて追加になる案内を出す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 違いが無く、メニューは比べていないことを示す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 比べる範囲（メニューは比べない）の案内（日本語） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ 比べる範囲の案内と、違いが無いの案内が英語 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5 | **[名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 表とカラムの名前を文字のまま出し、要素を作らず、訳さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-6 | **[スキーマの見出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 各スキーマの表の前に、行の集まりの見出し（名前・表示名・違いの種類）を置き、表はその下 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-6.2 | └ 変わった表の無い変更なしのスキーマは隠し、表示名の変わったスキーマは見出しを残す（変わらない表は出さない） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-6.3 | └ すべて表示で、隠したスキーマと表を出す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-6.4 | └ 表の名前とスキーマの見出しが英語 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-7 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `DslDiffTable#shows only the changed tables with text badges and the counts by default` [UI]
- C02: `DslDiffTable#shows the unchanged tables too when show all is on` [UI]
- C03: `DslDiffTable#draws the columns of an opened row only and toggles aria-expanded`（開く） [UI]
- C04: 同上（Enter で閉じる） [UI] — 一連の流れだが、開く・閉じるの独立した操作を分けた
- C05: `DslDiffTable#joins the changed items with a comma in English` [UI]
- C06: `DslDiffTable#does not draw the columns of 100 tables with 100 columns until a row is opened` [UI]
- C07: `DslDiffTable#tells that everything is added when nothing is applied yet` [UI]
- C08: `DslDiffTable#tells that there is no difference` [UI]
- C09: `DslDiffTable#tells that only schemas, tables and columns are compared, not menus, in Japanese and English (FR3.2)`（日本語） [UI]
- C10: 同上（英語・違いなし） [UI] — 描き直す2つの入力を分けた
- C11: `DslDiffTable#keeps table and column names that look like HTML as text and does not translate them` [UI]
- C13: `DslDiffTable#puts a rowgroup heading with the schema name, label and change before the tables of each schema` [UI]
- C14: `DslDiffTable#keeps the open state apart for tables of the same name in two schemas` [UI]
- C15: `DslDiffTable#hides an unchanged schema without changed tables unless show all is on, but keeps a relabeled one` [UI] — すべて表示を入れる前後の一連の流れを1列にした
- C16: `DslDiffTable#counts the tables of all schemas together` [UI]
- C17: `DslDiffTable#has no accessibility violations $state`（with schema headings in English） [UI] — 段4で C18 と it.each の2行にした
- C18: 同上（with an opened row） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C12 `DslDiffTable#counts the changes of the tables and of the columns`（残す側は `diffCounts` の表の C04）。描かずに同じ関数を同じ見本の表の組で呼ぶだけで、C04 は2つのスキーマの合計まで確かめる。
- 重複候補: C16（全スキーマの表を合わせて数えて示す）は、`diffCounts` の表の C04（`countTableChanges` の全スキーマの合計）を画面の層で確かめる。画面が数え方の関数を呼んで示すことの確かめとして C01 と重なり、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C17 と C18 は同じ部品の axe の確かめが2つ。部品ごとに1つが決まりのため、行を開いた状態とスキーマの見出しを両方含む1つにまとめる候補。C17 の英語の表の名前と見出しの確かめは辞書の引き当て。 → まとめた: C17・C18 を `DslDiffTable#has no accessibility violations $state` の it.each の2行（with schema headings in English・with an opened row）にした（1つの状態に寄せると列が減るため、行は2つのまま）。C17 の英語の表の名前と見出しの確かめは、その行の axe の前の確かめとして残した。
- 重複候補: C10・C17 の英語の文言の確かめ（範囲の案内・表の名前・見出し）は、部品ごとの英語の辞書の引き当て。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補。C05（中黒とカンマの切り替え）と C11（名前は訳さない）は振る舞いのため残す価値がある。 → 残した（まとめない）: C10 は1つの it の中の日本語と英語の2つの描画を列に分けたもの、C17 は axe の行（上でまとめた）で、辞書を引くだけの英語の it が同じファイルに複数並ぶ形ではない。
- 重複候補: C08 の「メニューは比べていない」と C09 の範囲の案内は、FR3.2 の同じ決まりの別の文言。重複ではない。

### プレビュー（`DslPreviewPanel`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[下書き]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 見本（食い違いの警告2件・表示名の未設定1件・メニューあり） | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ 警告が照合できない1件だけ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 表示名の未設定が全 250件で、一覧は先頭の 100件 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 表示名の未設定の全数が無く、一覧は3件 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 警告とメニューの名前が HTML のタグの形 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ スキーマの数あり |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 今の書式で読めない（誤りの報告あり） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 警告がスキーマの名前の違いだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 警告がスキーマの名前の違いと表の欠け |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ 無い（理由なし） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 無い（別の管理者が破棄した） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 無い（読み込み中） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 無い（読めなかった） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ 無く、誤りの報告だけがある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[操作・状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 場所を見るを押す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ ダウンロードを押す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ 破棄するを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 適用するを押す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ ほかの処理中で、適用している途中 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ スキーマを読み込む・投入のタブへを押す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 別の管理者が置き換えたため断られ、最新を表示するを押す |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ もう一度読み込むを押す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1 | **[検証と食い違い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 検証を通ったことと、食い違いの件数（適用はできる）を示し、照合できない案内は出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 照合できない案内を出し、食い違いの件数は出さず、適用は押せる |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ スキーマの名前の違いは照合できない扱いで、食い違いに数えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2 | **[要約]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 表（うちビュー）・カラム・表示名の未設定の数 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 違いの表・比べる範囲の案内・警告の一覧・メニューの木を含み、見出しの順と段 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 表示名の未設定の全数を示し、場所の一覧は開くまで出さない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 開くと先頭の 100件と全数の案内、場所と言語の表 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 全数が無いときは一覧の数を示す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ スキーマの数を示す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ダウンロードを1回知らせる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 破棄を1回知らせる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 示している下書きの ID を渡して適用を知らせる |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 破棄・適用を止め（適用は処理中の印）、ダウンロードは押せる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[下書きが無い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 無いことを見出しで示し、下書きの操作を出さず、読み込む・投入のタブへを知らせる |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 別の管理者が破棄したことを見出しで示す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 読み込み中の印 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 読み直しを1回知らせる |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5 | **[置き換えと読めない下書き]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 置き換えられたことを示し、そこにフォーカスを移し、最新の表示を知らせる |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 読めない知らせ・案内・誤りの一覧を出し、適用と検証の結果は出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-6 | **[文字のまま・英語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ サーバーの文字を文字のまま出し、要素を作らない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-7 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `DslPreviewPanel#shows the validation result, the mismatch count, the summary, the differences and the menu` [UI]
- C02: `DslPreviewPanel#puts the not-compared warning first and still shows the preview` [UI]
- C03: `DslPreviewPanel#shows the first 100 missing display names with the total and the language` [UI] — 開く前後の一連の流れを1列にした
- C04: `DslPreviewPanel#uses the number of the list when the total is missing` [UI]
- C05〜C07: `DslPreviewPanel#downloads, discards and applies the shown preview`（ダウンロード・破棄・適用） [UI] — 独立した3つの操作を分けた
- C08: `DslPreviewPanel#disables discard and apply while busy but keeps the download` [UI]
- C09: `DslPreviewPanel#shows the empty state without the preview operations` [UI]
- C10: `DslPreviewPanel#tells that another administrator discarded the preview` [UI]
- C11: `DslPreviewPanel#shows the rejection by a replaced preview with the focus and a way to the latest` [UI]
- C12: `DslPreviewPanel#shows the loading and the failed states`（読み込み中） [UI]
- C13: 同上（失敗） [UI] — 描き直す2つの入力を分けた
- C14: `DslPreviewPanel#keeps server text that looks like HTML as text` [UI]
- C16: `DslPreviewPanel#shows the schema count before the table count` [UI]
- C17: `DslPreviewPanel#shows an unreadable preview with the errors, the guidance, download and discard but no apply` [UI]
- C18: `DslPreviewPanel#treats SCHEMA_MISMATCH as not compared and never as a mismatch`（違いだけ） [UI]
- C19: 同上（違いと表の欠け） [UI] — 描き直す2つの入力を分けた
- C20: `DslPreviewPanel#has no accessibility violations $state`（for an unreadable preview） [UI] — 段4で C21 と it.each の2行にした
- C21: 同上（for a readable preview） [UI] — 元は `#has no accessibility violations`

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C20 と C21 は同じ部品の axe の確かめが2つ。部品ごとに1つが決まりのため、まとめる候補（読めない下書きの状態と通常の状態は描く要素が大きく違うため、`it.each` で1つのテストにまとめる形）。なお、このパネルは `DslDiffTable`・`DslWarningList`・`DslMenuTree`・`DslErrorList` を中に描くため、子の部品の axe の確かめとも重なる。 → まとめた: C20・C21 を `DslPreviewPanel#has no accessibility violations $state` の it.each の2行（for an unreadable preview・for a readable preview）にした。
- 残した: C14 の文字のまま出す確かめ。警告の文言とメニューの名前は子の部品（`DslWarningList` の C03・`DslMenuTree` の C06）に含まれるが、警告の場所（path）を文字のまま出して `b` の要素を作らない確かめは C14 だけにあり、子の側に無いため。
- 重複候補: C01 のメニューの木の名前（全角の括弧）と C15 の英語のメニューの名前は、`DslMenuTree` の表の C01・C04 と同じ確かめ。C01 の残りは子の部品を組んだことの確かめとして価値があるが、メニューの名前の書式の行は子の側に任せる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C15（英語の文言）は、部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` のキーの一致の検査と `DslAdminPage` の英語の確かめに含まれるため、まとめる候補。 → 残した（まとめない）: ファイルに辞書を引くだけの英語の確かめが1件しか無く、同じファイルにまとめる相手が無い（ファイルをまたいではまとめない）。 → 2巡目 段3 で消した（下）。
- 消した（2巡目 段3）: C15（英語の検証の結果・適用のボタン・メニューの名前）は、`dsl registration#has every message in Japanese and in English with keys starting with dsl.`（表 1 の C08）と `DslMenuTree#shows English labels without translating the physical names`（`DslMenuTree` の表の C04。英語の名前と半角の括弧の物理名）に含まれる。部品は鍵を引くだけで、メニューの名前は子の部品 `DslMenuTree` が描く。
- 重複候補: C18 の「スキーマの名前の違いは照合できない扱い」は、`DslWarningList` の表の C02（`NOT_COMPARED_KINDS` に含む）と同じ決まり。パネルは件数の数え方に同じ集まりを使うため、層は同じだが確かめる場所（件数の数え方）が違う。重複とまでは言えない。
- 重複候補: C09 と `DslStatusPanel` の C06 は、どちらもスキーマを読み込むを知らせる（別の部品のボタン）。重複ではない。

## 画面

`DslAdminPage` のテストは 31 件あり、列が 40 を超えるため、IN の大項目で3つの表に分けます。どれも `dslApi` の関数を偽物（`vi.fn`）に差し替えて描きます。403 の3件だけは、画面を骨組みの `ShellLayout` の中に本物の登録と管理者の提供元で描きます。

### DSL の管理の画面（`DslAdminPage`・読み込みと表示）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[状態と下書きの応答]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ どちらも成功（状態の応答は遅れて届く） | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ どちらも成功 |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2.3 | └ 状態に起動のときに落としたメニューの項目の数 |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 適用中も下書きも無い（下書きは 404） |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 状態は通信の失敗、下書きは 503 `DSL_BUSY`（2回目は成功） |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 下書きが 422 `DSL_INVALID`（今の書式で読めない） |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 下書きの応答が遅れ、その間に投入が成功する |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 投入のタブへを押す |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 状態と下書きのもう一度読み込むを押す |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ 読めない下書きを確かめて破棄する |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[読み込み]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 状態と下書きを同時に1回ずつ求め、履歴は求めない | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 届いた方から示す（状態は読み込み中の後に適用中の短い ID）・見出し | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 落とした項目の警告を件数付きで示す |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 下書きが無い・まだ適用していないを示し、投入のタブが選ばれる |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 状態と下書きの失敗を示し、`DSL_BUSY` の知らせを出し、読み直しでそれぞれもう1回求めて示す |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 読めない下書きの誤りを示し、適用を出さず、破棄で下書きが無い状態に戻る |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 遅れた古い応答で新しい下書きを上書きしない |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[英語]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ タブ・ボタンが英語で、表の名前・ID は訳さない |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反が無い |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslAdminPage#asks for the status and the preview at the same time and shows both` [UI]
- C02: `DslAdminPage#shows the pruned menu warning from the status answer on the page (FR3.2)` [UI]
- C03: `DslAdminPage#guides to loading or submitting when nothing is applied and there is no preview` [UI]
- C04: `DslAdminPage#offers to load again when the status or the preview cannot be read` [UI] — 失敗から読み直す一連の流れを1列にした
- C05: `DslAdminPage#shows an unreadable stored preview with the errors and no apply, and discarding returns to no preview` [UI] — 一連の流れを1列にした
- C06: `DslAdminPage#never overwrites a newer preview with an older response` [UI]
- C07: `DslAdminPage#shows English text for an English browser` [UI]
- C08: `DslAdminPage#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 は `DslStatusPanel` の表の C13（落とした項目の警告）と同じ OU を、状態の応答から画面に渡す配線ごと確かめる。部品の側で文言と件数を確かめているため、画面の側は「警告が出る」の確かめに絞ってまとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C07（英語の画面）は画面の層の英語の確かめで、部品ごとの英語の確かめ（`DslTabs` C04・`DslHistoryTable` C08・`DslErrorList` C10/C12・`DslStatusPanel` C08/C11/C15・`DslConfirmDialog` C08/C14・`DslSubmitForm` C12・`DslDiffTable` C10/C17・`DslPreviewPanel` C15・`DslWarningList` C05・`DslMenuTree` C04 の辞書の引き当ての部分）を含む上位の確かめ。辞書の抜けは `registration` の表の C08（ja と en のキーの組の一致）で拾えるため、部品ごとの辞書の引き当てだけの英語の列はまとめる候補、この列は残す。 → 残した（まとめない）: 画面の層の上位の英語の確かめで、このファイルに辞書を引くだけの英語の it はこの1件（ほかの部品の英語の確かめは別のファイル）。 → 2巡目 段3 で、部品ごとの辞書を引くだけの英語の列（9 列）を消した（各表の変換メモ）。この列は残した。
- 重複候補: C05 の破棄の後に下書きが無い状態に戻る OU は、操作の表の C07（読める下書きの破棄）と同じ。前提の状態（読めない下書き）が違うため、残す価値がある。 → 残した（まとめない）: 変換メモのとおり両方に残す価値があり、データだけが違う同じ形の it でもない。
- C08 の axe は描いた直後の状態だけ。開いた確かめる表示や失敗の知らせのある状態は、各部品の axe に任せている。

### DSL の管理の画面（`DslAdminPage`・操作の流れ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマを読み込む → 置き換える | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.2 | └ スキーマを読み込む → やめる |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 貼り付けて投入する（下書きなし。確かめは出ない） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 貼り付けて投入する → やめる |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 適用する → 適用する（確かめる） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 適用する（確かめる表示を開くだけ。スキーマの追加・削除と、スキーマの名前の違いの警告だけ） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 破棄する → 破棄する（成功） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 破棄する → 破棄する（404） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.9 | └ 下書きを取り出す（成功） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.10 | └ 下書きを取り出す（404） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.11 | └ 履歴の版を戻す → 置き換える（422） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.12 | └ 履歴の版を戻す → 置き換える（成功） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.13 | └ 読めない下書きがある状態で、投入する → 置き換える |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[応答の時期]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 生成の応答が届く前 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[確かめる表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 置き換えの確かめに今の下書きの置いた人を示し、確かめるまで送らない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 送らず、確かめる表示を閉じ、押したボタンにフォーカスを戻す |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 投入の入力を残す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 適用の確かめにスキーマ・テーブル・カラムの数と警告の件数を渡す |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ スキーマの名前の違いは食い違いに数えない（警告は「ありません」） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 破棄の確かめを示す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[成功の後]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 成功の知らせを出し、API を1回呼び、状態を読み直し、プレビューの見出しにフォーカス | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 投入を `PASTE` で送り、プレビューのタブに移ってフォーカス、入力を空に戻す（ファイルの選択に戻る） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 示している下書きを適用し、下書きが無い状態の見出しにフォーカス、状態も下書きなし、履歴のタブで履歴を1回読む |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 破棄の知らせを出し、下書きが無い状態にする |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 404 でも「下書きは無い」の知らせを出し、下書きが無い状態にする |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.6 | └ サーバーのファイル名で保存する |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.7 | └ 「下書きは無い」の知らせを出し、状態を読み直し、保存しない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ 履歴のタブのまま、誤り（種類と理由）の知らせにフォーカス |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.9 | └ 戻した知らせを出し、押した版の ID で戻し、プレビューのタブに移る |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.10 | └ 読めない下書きを消し、新しい下書きを示す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[処理中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 読み込む・適用・破棄を止め、取り出しは押せ、処理中を読み上げの領域で知らせ、タブは切り替えられる |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ 応答が届くと成功の知らせを出し、読み上げの領域を空に戻す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `DslAdminPage#confirms the replacement, loads the schema and moves to the new preview` [UI]
- C02: `DslAdminPage#sends nothing when the replacement is cancelled` [UI]
- C03: `DslAdminPage#submits pasted text, switches to the preview and empties the input` [UI] — 投入から入力が空になるまでの一連の流れを1列にした
- C04: `DslAdminPage#keeps the input and sends nothing when the replacement of a submission is cancelled` [UI]
- C05: `DslAdminPage#applies the shown preview after confirming the counts and empties the preview` [UI] — 適用から履歴を読むまでの一連の流れを1列にした
- C06: `DslAdminPage#passes the schema counts to the apply confirmation and does not count SCHEMA_MISMATCH as a mismatch` [UI]
- C07: `DslAdminPage#discards the preview after confirming and shows the empty state even for a 404`（成功） [UI]
- C08: 同上（404） [UI] — 描き直す2つの入力を分けた
- C09: `DslAdminPage#downloads the preview and reads again after a 404 download`（成功） [UI]
- C10: 同上（404） [UI] — 同じ画面で応答を変えた2つの操作を分けた
- C11: `DslAdminPage#restores a version from the history and shows its 422 in the history tab`（422） [UI]
- C12: 同上（成功） [UI] — 同じ画面で応答を変えた2つの操作を分けた
- C13: `DslAdminPage#disables the operations while one runs but lets the tabs switch` [UI]
- C14: `DslAdminPage#clears the unreadable preview when a new submission succeeds` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C04 は同じ OU（送らず、閉じてフォーカスを戻す）で、操作の入口（読み込む・投入）だけが違う。C04 は入力を残すことも確かめるため、C02 は C04 にほぼ含まれる。同じ層で、`it.each` にまとめる候補。`DslConfirmDialog` の表の C02（やめるは確かめるを知らせない）とも重なるが、画面の層は API を呼ばないことを確かめるため、残す価値がある。 → 残した（まとめない）: 入口の操作と流れ（タブの切り替え・入力・入力を残す確かめ）が違い、データだけが違う形ではない。C02 を C04 に含めるのは列を減らす案で、段4で消すものではない。
- 重複候補: C06 の「スキーマの名前の違いは食い違いに数えない」は、`DslPreviewPanel` の表の C18・C19（件数の数え方）と同じ決まりを、確かめる表示に渡す数で確かめる。数える場所が画面（確かめる表示への値）とパネル（食い違いの件数）で別のため、重複とまでは言えない。スキーマの数を渡すことは `DslConfirmDialog` の C06・C07 の表示とつながる配線の確かめ。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C05 の確かめる表示の数の文言は、`DslConfirmDialog` の表の C06 と同じ形の確かめ（画面は数を渡す配線を確かめる）。画面の側は渡した数だけを見るように絞る候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C13 の止め方は、`DslPreviewPanel` の C08・`DslStatusPanel` の C07 の処理中の確かめを、画面の状態から渡す配線ごと確かめる。読み上げの領域とタブの切り替えはこの列にしかないため残す価値がある。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 履歴の表の取り出し（適用中の DSL の取り出しの成功）は、画面の層では確かめていない（失敗の表の C09 の 404 だけ）。[要確認: 適用中の取り出しの成功の配線を確かめるか]

### DSL の管理の画面（`DslAdminPage`・失敗と権限）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[描き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 画面だけ（日本語） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 画面だけ（英語） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 骨組みの中に、本物の登録と管理者のログインで |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[失敗した操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 投入 | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 生成 |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.3 | └ 適用 |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ 履歴の版を戻す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 適用中の取り出し |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 状態の読み込み |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-3 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 422 `DSL_INVALID`（全 128件・一覧は 100件） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 422 `DSL_INVALID`（本文の形が分からない） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 503 `TARGET_DB_UNCONFIGURED`（詳細に接続先を含む） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 503 `TARGET_DB_UNAVAILABLE` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 503 `DSL_BUSY` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 409 `DSL_PREVIEW_CHANGED`（読み直すと別の下書き） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 409 `DSL_PREVIEW_CHANGED`（読み直すと下書きなし） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 404 `DSL_REVISION_NOT_FOUND` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 404 `DSL_APPLIED_NOT_FOUND` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 422 `DSL_INVALID`（2件） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.11 | └ 500 の知らない code（詳細に内部の例外を含む） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.12 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3.13 | └ 403 `ACCESS_DENIED` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3.14 | └ 403（code なし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 最新のプレビューを表示するを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 知らせの閉じるを押す |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1 | **[誤りの一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 投入のタブに全数と残りの数の知らせを出してフォーカスし、100 行を描き、入力を残す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一般の文言（受け付けられなかった）を出す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 下書きを読めない下書きに変え、誤りを示し、通常のパネルを出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[知らせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 接続先が設定されていないと知らせ、詳細（接続先）を出さない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 接続できないと知らせ、状態と下書きを読み直さず、パネルを残す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ ほかの処理中と知らせ、入力を残し、読み直さない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 版が履歴に無いと知らせ、履歴を読み直す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 適用中が無いと知らせ、履歴を読み直す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ サーバーの問題の一般の文言を出し、詳細を出さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.7 | └ つながらなかったと知らせ、閉じるで知らせを消す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ 閉じるのボタンの名前が英語（日本語の名前は無い）で、押すと消える |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[他の管理者の変更]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 置き換えられたと知らせ、最新を読み直して知らせを消し、適用は1回だけ（自分で適用し直さない） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 別の管理者が破棄したと見出しで示し、適用は1回だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[権限]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 権限が無い画面に置き換わり、DSL の画面・タブ・知らせ・見つからない画面・確かめる表示が残らない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-4.2 | └ 状態を1回だけ求める |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.3 | └ 適用を1回呼び、状態と下書きを読み直さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.4 | └ 通常の失敗の扱い（状態の失敗を示し、画面を残し、権限が無い画面・見つからない画面にしない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.5 | └ 下書きも1回だけ求める（段4で C14 に足した確かめ） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `DslAdminPage#shows the error list with the focus on the count and keeps the input for 422` [UI]
- C02: `DslAdminPage#shows a general message for a 422 body of an unknown shape` [UI]
- C03: `DslAdminPage#tells apart an unconfigured and an unreachable target database without changing anything`（未設定） [UI]
- C04: 同上（接続できない） [UI] — 同じ画面で応答を変えた2つの操作を分けた
- C05: `DslAdminPage#shows DSL_BUSY without reading again and keeps the input` [UI]
- C06: `DslAdminPage#tells that another administrator replaced the preview and never applies by itself` [UI]
- C07: `DslAdminPage#tells that another administrator discarded the preview after a 409` [UI]
- C08: `DslAdminPage#tells that a version or the applied DSL no longer exists and reads the history again`（版） [UI]
- C09: 同上（適用中） [UI] — 同じ画面の2つの操作を分けた
- C10: `DslAdminPage#turns the preview into an unreadable one when applying is 422 DSL_INVALID` [UI]
- C11: `DslAdminPage#shows a general message for an unknown code or a lost connection without the detail`（知らない code） [UI]
- C12: 同上（通信の失敗と閉じる） [UI] — 同じ画面で応答を変えた2つの操作を分けた
- C13: `DslAdminPage#names the dismiss button of the alert Close in English` [UI]
- C14: `DslAdminPage#shows the forbidden view when $when 403 ACCESS_DENIED`（the status read answers） [UI] — 段4で C15 と it.each の2行にした（元は `#shows the forbidden view when the server answers 403 ACCESS_DENIED`）
- C15: 同上（applying answers (closing the open confirmation)） [UI] — 元は `#closes the open confirmation and shows the forbidden view when an operation answers 403`
- C16: `DslAdminPage#keeps the usual failure handling for a 403 without ACCESS_DENIED` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 は `DslErrorList` の表の C02（全 128件・100 行・残りの数）と同じ形の入力と OU を、画面の層で確かめる。画面の層にしかないのは「投入のタブのまま、入力を残し、フォーカスする」の部分。件数・残りの数・行の数の確かめは部品の側に任せ、画面の側は配線とフォーカスと入力を残すことに絞る候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C02 は `DslErrorList` の表の C08（形が分からないときの一般の文言）と、`readErrorReport` の表の C02 と同じ分岐。画面の層は「投入の誤りの知らせに出る」の配線の確かめのため、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C03 と C11 は同じ OU の型（詳細を画面に出さない）で、code が違う。どちらも「サーバーの `detail` を使わない」の同じ決まりの確かめで、知らない code の扱いは C11 にしかないため両方残す価値がある。 → 残した（まとめない）: 変換メモのとおり両方に残す価値があり、データだけが違う同じ形の it でもない。
- 重複候補: C12 と C13 は同じ IN（通信の失敗）・同じ OU（閉じるで知らせが消える）で、言語だけが違う。C13 は閉じるのボタンの英語の名前の辞書の引き当てを足すだけのため、同じ層で C12 にまとめる候補（`DslConfirmDialog` の C13・C14 の閉じるの名前の確かめとも同じ形）。 → 残した（まとめない）: C12 は別の it（知らない code と通信の失敗を続けて操作する）の後半を列に分けたもので、C13 と同じ形の it ではない。C13 を C12 に寄せるのは列を減らす案で、段4で消すものではない。
- 重複候補: C06・C07 は、`DslPreviewPanel` の表の C11・C10 の表示を、409 の後に状態を読み直して選ぶ配線ごと確かめる。画面の層にしかない「自分で適用し直さない」を確かめるため、残す価値がある。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C14・C15 は同じ OU（権限が無い画面に置き換わる）で、入口（読み込み・操作）が違う。決まりで要る認可の失敗の確かめのため、消す候補ではなく「まとめる候補」（`it.each` にする程度）。useradmin の画面にも同じ形の 403 の確かめがある。 → まとめた: C14・C15 を `DslAdminPage#shows the forbidden view when $when 403 ACCESS_DENIED` の it.each の2行（the status read answers・applying answers (closing the open confirmation)）にした。403 を返す API の関数とそこまでの操作だけが違い、確かめ（権限が無い画面・その関数の呼び出しが1回・状態と下書きを1回だけ求める）は2行とも同じ（C14 に下書きを1回だけ求める確かめ（OU-4.5）が足された）。
