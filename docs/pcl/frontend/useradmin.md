# 利用者の管理の画面（useradmin）のテストの PCL

`frontend/src/features/useradmin/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。このディレクトリに性質ベースのテスト（fast-check）はありません。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `focusTarget.test.ts` | [UI] |
| `lockedUntilInZone.test.ts` | [UI] |
| `failureMessage.test.ts` | [UI] |
| `profileInput.test.ts` | [UI] |
| `api/userAdminApi.test.ts` | [UI] |
| `rowActions.test.ts` | [UI]・[Prop] |
| `UserSearchBox.test.tsx` | [UI] |
| `UserTable.test.tsx` | [UI] |
| `UserRowActions.test.tsx` | [UI] |
| `UserRolesDialog.test.tsx` | [UI] |
| `ConfirmActionDialog.test.tsx` | [UI] |
| `EditProfileDialog.test.tsx` | [UI] |
| `UserAdminPage.test.tsx` | [UI] |

パスは `frontend/src/features/useradmin/` からの相対です。

## 表の目次

1. 利用者の管理の画面の登録（`registration`）（7 列）
2. 読み直しの後のフォーカスの行き先（`focusTarget`）（5 列）
3. 表示の時間帯での解除の時刻（`lockedUntilInZone`・`todayIn`）（9 列）
4. 失敗の文言の鍵（`failureMessage`）（22 列）
5. 氏名と言語の入力（`profileInput`）（19 列）
6. 利用者の管理の API（`userAdminApi`・要求）（12 列）
7. 利用者の管理の API（`userAdminApi`・応答）（22 列）
8. 行の操作の項目（`rowActions`）（5 列）
9. 検索の部品（`UserSearchBox`）（8 列）
10. 一覧の表（`UserTable`）（10 列）
11. 行の操作のメニュー（`UserRowActions`）（14 列）
12. 利用者のロール（`UserRolesDialog`）（8 列）
13. 行の操作の確かめ（`ConfirmActionDialog`）（20 列）
14. 氏名と言語の入力（`EditProfileDialog`）（18 列）
15. 利用者の管理の画面（`UserAdminPage`・表示と読み込み）（13 列）
16. 利用者の管理の画面（`UserAdminPage`・ページ送り・検索・二重の送信）（14 列）
17. 利用者の管理の画面（`UserAdminPage`・行の操作の結果）（21 列）
18. 利用者の管理の画面（`UserAdminPage`・氏名と言語の保存）（9 列）
19. 利用者の管理の画面（`UserAdminPage`・権限・個人の値・言語・アクセシビリティ）（15 列）

## 重複候補の要約

- 全体で 19 枚の表・251 列（重複を消す前は 274 列。段4で1列（`UserAdminPage`（行の操作の結果）の C24）を足した。2巡目 段3 の前は表の列を数え直すと 262 列で、この行の 261 列と1列食い違っていた（目次の列の数の和は 262）。2巡目 段3 で 11 列を外した）。重複が疑われる列の組は約 52 組（各表の「重複候補」の項目の数。1項目に複数の組を含むものがある）。
- 段3で消した列（14 列）: `registration` の C02・C07、`focusTarget` の C03、`failureMessage` の C11・C14・C19・C20・C27、`rowActions` の C02・C03、`UserAdminPage`（二重の送信）の C10、`UserAdminPage`（行の操作の結果）の C17・C18。列の一部を消したもの: `UserTable` の C04（明日までのロック）、`UserAdminPage`（保存）の C02（ほかの人の言語を当てない）。残した消す候補: `profileInput` の C17・C18（項目ごとの表のデータ）、`userAdminApi`（応答）の C02・C03（`null` と欠けるを別の条件で判定）、`UserAdminPage`（行の操作の結果）の C10〜C15（code ごとの文言が辞書から引けることの唯一の確かめ）、`UserRowActions` の C03・C04（描いた項目の文言を兼ねる）。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - まとめた（3 か所。ケースの数は変えない）: `EditProfileDialog` の読み取り専用の2つのテスト（C07・C08）、`UserAdminPage`（行の操作の結果）のやめるの2つのテスト（C06〜C08。やめるのボタンで入力を閉じる組を C24 として足した）、`UserAdminPage`（保存）の一般の失敗の2つのテスト（C06・C07）を、それぞれ1つの it.each の2行にした。
  - 残した（まとめない）: 各表の変換メモの 24 か所。多くは、別の層・別のファイルの表との重なり、1つの it の中で既にまとまっているもの（axe の状態ごとの確かめ、入口ごとの 401・403）、列を消す・絞る案（段4で消すもの（依頼で個別に挙げたもの）ではない）。
  - 辞書を引くだけの英語の確かめと、axe を別の it で何度も呼ぶものは、同じファイルの中に並んでいなかった（どのファイルも1件か、1つの it の中）。
- 部品ごとの英語の辞書の引き当てだけを確かめる列（まとめる候補）: `UserSearchBox` C07・`UserRowActions` C09・`ConfirmActionDialog` C16 の3列。辞書の抜けは `registration` の C08（ja と en のキーの組・差し込み・HTML の印の検査）で拾え、画面の層の英語の確かめ（`UserAdminPage`（権限・言語）C10）が上位にある。`UserTable` C06（表の部品の日本語の既定の文言の上書き）と `UserRowActions` C10・C11（見える文字から始まる名前）は振る舞いの確かめのため残す価値がある。dsl より英語の列が少ない。 → 残した（まとめない）: 3列は別々のファイル（部品ごと）に1本ずつで、同じファイルに辞書を引くだけの英語の確かめが並んでいない（ファイルをまたいではまとめない。列を消す案は段4の対象外）。 → 2巡目 段3 で3列とも消した（下）。
- 1つの部品に axe の確かめが2つ以上あるもの（まとめる候補）: `UserAdminPage`（11 個: 状態5つ・テーマと文字の大きさの組6つ）、`ConfirmActionDialog`（5 個: 操作ごと）、`UserSearchBox`（2 個）、`UserRowActions`（2 個）、`EditProfileDialog`（2 個）。 → 残した（まとめない）: どれも1つの it の中（状態ごと）か1つの it のループ（操作・組ごと）で axe を呼び、別の it に分かれていない。it.each に分けるとケースの数が変わり、1つに絞ると axe の確かめが減る（`UserAdminPage` のテーマと文字の大きさの組を絞るかは、表 19 の要確認のまま）。 → 2巡目 段3 で `UserAdminPage` のテーマと文字の大きさの組6つを消した（下）。
- 2巡目 段3（重なったテストを消す・まとめる）の結果（理由は各表の変換メモに書いた）:
  - 消した（11 列）: `profileInput` の C20（定数を写しただけ）、部品ごとの英語の辞書を引くだけの列（`UserSearchBox` の C07・`UserRowActions` の C09・`ConfirmActionDialog` の C16）、`UserAdminPage`（行の操作の結果）の C21（`UserRowActions` の C05 と入力も分岐も同じ）、`UserAdminPage`（権限・個人の値・言語・アクセシビリティ）の C16〜C21（同じ DOM にテーマと文字の大きさの組ごとに axe をかけていた）。
  - まとめた（列の数は変えない）: `UserAdminPage`（権限・個人の値・言語・アクセシビリティ）の C09（個人の値を保存・URL・履歴・console に出さない）を、すべての流れをもう一度操作する1件から、ファイルの `afterEach`（すべてのテストの後に確かめる）へ移した（設計との差は表 19 の変換メモ）。
- 目立つもの:
  - `rowActions#lists the items in the order of the W4 table` は、`rowActions#matches the W4 table for all 16 combinations of the four row values`（全 16 通りを並びまで比べる）に含まれる。同じ層で消す候補。→ 消した。性質ベースのテスト4つ（[Prop]）も入力が 16 通りしかないため全組のテストに含まれるが、決まりで要るため1つにまとめる候補。 → 残した（まとめない）: 4つの性質は確かめる中身が違い（データだけの違いではない）、1つにするとケースの数が減る。
  - `UserAdminPage operation results#shows the reason of %s and reloads`（6つ）と `...#shows the general message for an unknown code, ...`（4つ）は、`failureMessageKey#picks the reason message for each of the six operation codes`・`failureMessageKey#uses the general operation message for ...` と同じ code の写しを画面の層で繰り返す。画面の側は配線（知らせ・読み直し・詳細を出さない）の確かめ1〜2個に絞る候補。→ 一般の文言の4つは2つ（知らない code・通信の失敗）に絞った。code ごとの6つは、文言が辞書から引けることを確かめる唯一のテストのため残した。
  - `failureMessageKey#uses a key that exists for every code of the operation scene` は、code ごとの鍵の確かめ（同じファイルの最初のテスト）から導ける。→ 消した。
  - `ConfirmActionDialog`・`EditProfileDialog` の閉じ方とフォーカスの戻し（やめる・Escape・背景・`finalFocusRef`）は、どちらも make-you-chic-ui の Modal の同じ振る舞いを部品ごとに4〜5列ずつ確かめる（dsl の `DslConfirmDialog` にも同じ形）。共通の確かめにまとめる候補。 → 残した（まとめない）: 別の部品（別のファイル）で、共通の確かめを置く先（make-you-chic-ui の Modal の側・dsl）は受け持ちの外。同じファイルの中の組は表 13・14 の変換メモのとおり。
  - `useradmin registration#passes the checks ...` の利用者の管理だけの検査は、ほかの機能と合わせた検査に含まれる。`focusAfterReload#moves to the list heading when the list is empty` は、行が無い場合の同じ分岐。→ どちらも消した。
- 決まりに関わる要確認: `UserRowActions#has no accessibility violations with the own row menu open and while busy` は axe の規則を絞って（`runOnly` の WCAG のタグ、`color-contrast`・`link-in-text-block` を外して）流す。`project.md` の Forbidden（規則を外して axe の違反を通さない）との関係を依頼者に確かめる。

## 表

## 登録・純粋な関数

### 利用者の管理の画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 道の定義 | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 認証・DSL・招待の登録と合わせてシェルの登録の検査 |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ サイドバーの項目の定義 |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 招待・DSL と合わせてサイドバーの管理の項目を選ぶ |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 利用者の管理だけでサイドバーの管理の項目を選ぶ |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ 登録の文言（ja・en） |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 道の画面を Suspense の中で描く（API は応答を返さない） |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[ログインの状態]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理者 |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 管理者でない利用者 |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[道と登録の検査]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 機能の ID は `useradmin`、道は1つ（`/admin/users`・シェルの中・管理者向け） | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 登録の検査が例外を出さない |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 画面は遅延読み込みで、読み込み後に画面の印が出る |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[サイドバー]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 項目の id・文言のキー・道・順（230）・管理者にだけ・利用者のアイコン |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ DSL・招待の後に並ぶ |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 項目を出さない（空） |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[文言]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ja と en のキーの組が一致し、すべて `useradmin.` で始まり、空白だけでない |  |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ サイドバーの文言（ja・en） |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ ja と en の差し込み（`{{name}}` の形）の名前の組が一致 |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 文言に HTML の印（`<` で始まるタグの形）を含まない |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `useradmin registration#registers the screen as an ADMIN route inside the application shell` [UI]
- C03: `useradmin registration#passes the checks of the application shell together with the other features`（ほかの機能と合わせて） [UI] — 利用者の管理だけの検査（元の C02）は段3で消した
- C04: `useradmin registration#shows the sidebar item only to an administrator, right after the invitation item`（定義） [UI]
- C05〜C07: 同上（管理者・管理者でない・未ログインで選ぶ） [UI] — 独立した3つの入力を分けた
- C08: `useradmin registration#has every message in Japanese and in English, not empty, with keys starting with useradmin.` [UI]
- C09: `useradmin registration#loads the screen lazily` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02（利用者の管理だけの登録の検査。残す側は C03）。検査は登録ごと・項目ごとに同じ決まりを当て、利用者の管理の項目の道は自分の登録の道を指すため、ほかの登録を足しても利用者の管理の側の問題が消える組は無い。dsl の登録のテストの C01 と同じ形で、そちらも消した。
- 消した: C07（未ログイン。残す側は C06）。`selectAdminSidebarItems` は `!loggedIn || !admin` の1つの分岐で空を返す（判定はサーバーで、サイドバーは見せ方だけ。テストの冒頭のとおり 401・403・200 はサーバー側のテストが確かめる）。
- C08 の文言の検査（キーの一致・接頭辞・差し込み・HTML の印）は groupadmin・roleadmin・dsl の登録のテストと同じ形で、機能をまたいで `describe.each` にまとめる余地がある。この検査があるため、部品ごとの英語の辞書の引き当てだけを確かめる列（後の表）はまとめる候補になる。 → 残した（まとめない）: 機能をまたぐまとめ（groupadmin・roleadmin・dsl の登録のテスト）は、同じファイルの中のまとめではなく、ほかの担当の受け持ちにかかる。

### 読み直しの後のフォーカスの行き先（`focusTarget`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[求めた行き先]** |  |  |  |  |  |
| IN | IN-1.1 | └ 行の操作 | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 一覧の見出し |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 読み直しのボタン |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 無し（`null`） |  |  |  |  | ◯ |
| IN | IN-2 | **[読み直した後のページの行]** |  |  |  |  |  |
| IN | IN-2.1 | └ 求めた行がある | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 求めた行が無い（ほかの行はある） |  | ◯ | ◯ |  | ◯ |
| IN | IN-2.3 | └ 空 |  |  |  | ◯ |  |
| OU | OU-1 | **[行き先]** |  |  |  |  |  |
| OU | OU-1.1 | └ 同じ行の操作 | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 一覧の見出し |  | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ 読み直しのボタン |  |  |  | ◯ |  |
| OU | OU-1.4 | └ 無し（`null`） |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `focusAfterReload#keeps the actions of the same row when the row is still on the page` [UI]
- C02: `focusAfterReload#moves to the list heading when the row is no longer on the page` [UI]
- C04: `focusAfterReload#keeps the heading and the retry targets as they are`（見出し） [UI]
- C05: 同上（読み直し） [UI] — 同じメソッドの独立した2つの入力を分けた
- C06: `focusAfterReload#gives no target when none was asked for` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C03 `focusAfterReload#moves to the list heading when the list is empty`（残す側は C02）。どちらも `rowIds.includes(...)` が偽になる同じ分岐で一覧の見出しを返す。
- 画面の層の確かめ（`UserAdminPage` の表）で、操作の後に同じ行・見出しへフォーカスが移ることを確かめる列と重なる（そちらを参照）。

### 表示の時間帯での解除の時刻（`lockedUntilInZone`・`todayIn`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今日の日付（`todayIn`）]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ UTC より進んだ時間帯 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ UTC より遅れた時間帯（UTC と日付が違う） |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 読めない時間帯の名前 |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[解除の時刻（`lockedUntilInZone`）]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 表示の時間帯で今日の時刻 |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 表示の時間帯で明日の時刻 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ UTC では前の日だが、表示の時間帯では今日 |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ UTC では今日だが、表示の時間帯では翌日の 0 時 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.5 | └ 読めない値 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 今日の日付が分からない（`null`） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[今日の日付]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ その時間帯での日付 | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `null` |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[解除の時刻の表示]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 時刻と時差だけ |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 日付・時刻・時差 |  |  |  |  | ◯ |  | ◯ |  | ◯ |
| OU | OU-2.3 | └ 元の文字のまま |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01・C02: `todayIn#gives the date of now in the zone`（進んだ・遅れた時間帯） [UI] — 独立した2つの入力を分けた
- C03: `todayIn#gives null for a zone that cannot be interpreted` [UI]
- C04: `lockedUntilInZone#shows only the time and the offset when it is today in the zone` [UI]
- C05: `lockedUntilInZone#shows the date as well when it is not today in the zone` [UI]
- C06・C07: `lockedUntilInZone#judges today in the display zone, across the day boundary`（前の日・翌日） [UI] — 独立した2つの入力を分けた
- C08: `lockedUntilInZone#returns the original text for an unreadable value` [UI]
- C09: `lockedUntilInZone#shows the date when today could not be determined` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は C04 と、C07 は C05 と同じ OU を持つが、日付の境目（UTC と表示の時間帯で日付が変わる）を通る別の入力で、境目の値の確かめのため重複ではない。
- この関数は日時のタイムゾーンの変換に触れる。`src/shared/format` の日時の書式のテストと時差の書き方が重なるかは、この PCL の範囲の外（`docs/pcl/frontend/app.md` などを参照）。

### 失敗の文言の鍵（`failureMessage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 | C15 | C16 | C17 | C18 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[場面]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 行の操作（`operation`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 一覧（`list`） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 保存（`save`） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 知っている code の判定（`knownCode`）・一覧（`USER_ADMIN_ERROR_CODES`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 404 `USER_NOT_FOUND` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 409 `USER_ADMIN_SELF_OPERATION` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 409 `USER_ADMIN_TARGET_SUSPENDED` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 409 `USER_ADMIN_NO_CHANGE` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 409 `USER_ADMIN_LAST_ADMIN`（detail・title に目印） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 409 `USER_ADMIN_BUSY` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 409 の知らない code |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 400（code なし） |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 400 `VALIDATION_FAILED` |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 500 |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 403 `ACCESS_DENIED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.13 | └ 値が無い（`undefined`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.14 | └ 失敗でない例外（`Error`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2.16 | └ 一覧そのもの |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[行の操作の鍵]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ code ごとの理由の文言（`useradmin.error.<code>`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一般の文言（`useradmin.error.general`） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[一覧の鍵]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 検索の誤り（`useradmin.search.invalid`） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 読み込めなかった（`useradmin.list.loadFailed`） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[保存の鍵]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 見つからない（`useradmin.edit.notFound`） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 入力の誤り（`useradmin.edit.formInvalid`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 一般の保存の失敗（`useradmin.edit.failed`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4 | **[code の判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 鍵に detail・title の目印を含まず、code を知っている code として返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.2 | └ 一覧の code は 7つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.3 | └ 知らない code として `undefined` を返す（例外を出さない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01〜C06: `failureMessageKey#picks the reason message for each of the six operation codes`（404 の1つと、ループの 409 の5つ） [UI] — ループの code ごとに列を分けた
- C07〜C10: `failureMessageKey#uses the general operation message for unknown codes, no code, 5xx and 400` [UI] — 独立した4つの入力を分けた。通信の失敗（元の C11）は段3で消し、名前を直した
- C12・C13: `failureMessageKey#shows the search error for a list 400 VALIDATION_FAILED and the load failure otherwise` [UI] — 独立した2つの入力を分けた。通信の失敗（元の C14）は段3で消した
- C15: `failureMessageKey#treats a list 400 without a code (an HTML 400) as a load failure` [UI]
- C16〜C18: `failureMessageKey#picks not-found, the form message and the general save message when saving` [UI] — 独立した3つの入力を分けた。409 と通信の失敗（元の C19・C20）は段3で消した
- C21: `failureMessageKey#reads only the code and the status, not detail or title` [UI]
- C22〜C26: `failureMessageKey#knows only the listed codes and tolerates values that are not errors` [UI] — 独立した5つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C27 `failureMessageKey#uses a key that exists for every code of the operation scene`（残す側は C01〜C06 と C22）。C01〜C06 が6つの code それぞれの鍵を確かめ、C22 が一覧の code が7つ（6つと入力の誤り）であることを確かめるため、6つの別の鍵になることはそこから導ける。テストの名前にある「鍵が辞書にある」ことは確かめていなかった（辞書から引けることは `UserAdminPage`（行の操作の結果）の C10〜C15 が画面の文字で確かめる）。
- 消した: C14（一覧の通信の失敗。残す側は C13）、C19・C20（保存の 409・通信の失敗。残す側は C18）、C11（行の操作の通信の失敗。残す側は C10）。場面ごとに、code が `undefined` か場面で使わない code のときの同じ「ほか」の分岐を通る。通信の失敗で code が `undefined` になることは C24・C25（値が無い・失敗でない例外）と同じ `knownCode` の分岐。
- 重複候補: C21 の目印の確かめは、`apiError` の部品がすべての列で detail・title に目印を入れているため、ほかの列も同じことを間接に確かめている。C21 は意図を明示する列として残す価値がある。
- C23 の 403 `ACCESS_DENIED` は知らない code として扱う（権限が無い画面への置き換えは画面の側。`UserAdminPage` の表を参照）。

### 氏名と言語の入力（`profileInput`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[氏名の確かめ（`checkProfileName`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ふつうの氏名 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 半角と全角の空白だけ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 255 文字 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 制御文字を含む |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 254 文字の前後に空白 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[文言の鍵（`profileMessageKey`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 氏名・必須 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 氏名・長すぎる |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 氏名・使えない文字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 言語・サーバーの `INVALID_VALUE` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 言語・サーバーの `REQUIRED` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 氏名・知らない理由 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ 言語・知らない理由 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ 氏名・値の誤り（言語の理由） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[サーバーの理由の読み替え（`toProfileReason`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `REQUIRED` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `TOO_LONG` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ `INVALID_CHARACTER` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ `INVALID_VALUE` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 知らない理由 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.6 | └ 物の持つ性質の名前と同じ理由（`constructor`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[画面の理由]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 誤りなし（前後の空白を除いて数える） | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 必須（`required`） |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 長すぎる（`tooLong`） |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 使えない文字（`invalidCharacter`） |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 値の誤り（`invalidValue`） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 知らない（`unknown`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[文言の鍵]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 氏名の理由ごとの鍵 |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 言語の誤りの鍵（理由を問わない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 鍵なし（項目に結び付けない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `profileInput#checks the name with the three screen reasons in order` [UI] — 独立した5つの入力を分けた
- C06〜C08: `profileInput#maps each screen reason of the name to its message key` [UI]
- C09〜C12: `profileInput#maps the server reasons to the same kinds as the screen reasons` [UI]
- C13・C14: `profileInput#maps a language error from the server to the language message` [UI]
- C15〜C19: `profileInput#does not tie an unknown reason to a field` [UI] — 独立した5つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した: C17 と C18（氏名・言語の知らない理由で鍵なし）。`profileMessageKey` は分岐を持たず項目ごとの表を引くだけで、2つの列は別の項目の表のデータ（`unknown` を持たないこと）を確かめる。片方を消すと、その項目の表に `unknown` を足しても気づけない。
- 重複候補: C01〜C05 の氏名の確かめは、`EditProfileDialog` の表の画面の層の確かめ（空・長すぎる・使えない文字を画面に示す）と同じ判定を通る。境目（255 文字・前後の空白）は純粋な関数の側にしかないため、画面の側は理由ごとの表示に絞る候補。
- 「255 文字は長すぎる」「254 文字は通る」の境目は、前後の空白を除いた 254 文字（C05）と 255 文字（C03）で確かめる。空白なしの 254 文字そのものは確かめていない。
- 消した（2巡目 段3）: C20（要求の項目の一覧 `PROFILE_FIELDS` が氏名と言語の2つだけ。定数を写しただけの確かめ）は、`UserAdminPage profile#shows the server field errors under the fields and the form message otherwise`（表 18）に含まれる。画面は `PROFILE_FIELDS` で項目の誤りを読み分け（`useUserAdmin` の `readFieldErrors(problem, PROFILE_FIELDS)`）、氏名・言語の誤りは入力欄の下に、一覧に無い項目（`email`）の誤りは入力の全体の知らせに出ることを確かめる。

## API の包み

`userAdminApi` のテストは列が 30 を超えるため、要求の形と応答の読み取りの2つの表に分けます。

### 利用者の管理の API（`userAdminApi`・要求）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧（`listUsers`）・検索の文字なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 一覧・日本語の検索の文字 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 一覧・URL で特別な意味を持つ文字と全角の記号 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 管理の権限を付ける（`grantAdmin`） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 管理の権限を外す（`revokeAdmin`） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 利用を止める（`suspendUser`） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ 利用を戻す（`resumeUser`） |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ ロックを解く（`resetLoginFailures`） |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.9 | └ 操作の道を組む（`userAdminOperationPath`・ふつうの ID） |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.10 | └ 操作の道を組む（数でない ID） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.11 | └ 氏名と言語を変える（`updateProfile`・要求に余分な項目） |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.12 | └ 利用者のロールを読む（`getUserRoles`） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ GET `/api/admin/users?page=<n>`（`q` を付けない） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `q` に符号化した検索の文字を付ける |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ POST `/api/admin/users/<id>/<操作>` で本文なし |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 根の道（`/api/admin/users`）と ID・操作をつなぐ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.5 | └ PUT `/api/admin/users/<id>/profile`、JSON で氏名と言語だけを送る |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ GET `/api/admin/users/<id>/roles` |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `userAdminApi requests#reads a page and adds q only when there is search text`（検索の文字なし・あり） [UI] — 独立した2つの入力を分けた
- C03: `userAdminApi requests#encodes special characters of the search text` [UI]
- C04〜C08: `userAdminApi requests#sends the five operations to their paths without a body` [UI] — 操作ごとに列を分けた
- C09・C10: `userAdminApi requests#builds the operation paths from the root and an encoded user id`（ふつう・数でない） [UI]
- C11: `userAdminApi requests#sends only the name and the language when updating the profile` [UI]
- C12: `userAdminApi roles of a user#reads the roles of a user and maps the source type to the kind`（要求の部分） [UI] — 応答の読み取りの部分は次の表の C17

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C03 は同じ OU（`q` を符号化して付ける）。C03 は符号化の難しい文字の確かめで、C02 の日本語の符号化を含む（`encodeURIComponent` の振る舞い）。同じ層でまとめる候補。 → 残した（まとめない）: C02 は `q` を付けない呼び出しと付ける呼び出しの2つを1本で見る形で、C03（1つの呼び出し）と形が違う。it.each にするとケースの数が変わる。
- 重複候補: C04〜C08 は道の名前だけが違う同じ形の確かめで、既に1つのテストにまとまっている。
- C10 の数でない ID の道は「符号化した ID」を名前にするが、確かめるのは `NaN` をそのまま道に入れること。[要確認: ID の符号化（`/` などを含む値）を確かめる意図があるか]

### 利用者の管理の API（`userAdminApi`・応答）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧（`listUsers`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 行の操作（`suspendUser`・`revokeAdmin`） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 氏名と言語を変える（`updateProfile`） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 利用者のロールを読む（`getUserRoles`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 200・行と本文に余分な項目（パスワードのハッシュ・ロックの判定の内部の値・トークンの形） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 200・ロックの解除の時刻が `null` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 200・ロックの解除の時刻が欠ける |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 200・ロックの解除の時刻が文字 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 200・JSON でない本文 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 200・全数が数でない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 200・行の ID が文字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 200・言語が知らない値 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 200・ロックの解除の時刻が数 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 200・自分の印が欠ける |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 200・本文がページでなく配列 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 204（本文なし） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 409 の Problem Details（detail に目印） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ 400 の HTML |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ 通信の例外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.16 | └ 200・ロールの出どころが直接とグループ（余分な項目あり） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.17 | └ 200・ロールの本文が配列でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.18 | └ 200・ロールの出どころが知らない種類 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.19 | └ 200・ロールの出どころが配列でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.20 | └ 404 `USER_NOT_FOUND` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[成功]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 決めた項目だけを残し、余分な項目を落とす（ページは4つの項目） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ロックの解除の時刻を持たない行にする |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ ロックの解除の時刻を文字のまま残す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `undefined` で解決する |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 出どころの種類を `kind` に読み替え、直接は ID と名前を持たない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `network` の失敗で拒否する |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2.2 | └ 種類・状態コード・code だけを持つ失敗で拒否する（detail を持たない） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ code の無い `response` の失敗で拒否する |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 状態コードと code を持つ失敗で拒否する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `userAdminApi success bodies#keeps only the C3 fields and drops extra ones such as the password hash` [UI]
- C02〜C04: `userAdminApi success bodies#maps a null or missing lockedUntil to no value and keeps a string`（`null`・欠ける・文字） [UI] — 1つの応答の3つの行を分けた
- C05〜C11: `userAdminApi success bodies#treats an unreadable or malformed body as a network failure` [UI] — 独立した7つの入力を分けた
- C12・C13: `userAdminApi success bodies#treats the empty 204 body of an operation as a success`（行の操作・氏名と言語） [UI]
- C14〜C16: `userAdminApi failures#passes the kind, status and code of a failure through as they are`（409・400 の HTML・通信の例外） [UI] — 独立した3つの入力を分けた
- C17: `userAdminApi roles of a user#reads the roles of a user and maps the source type to the kind`（読み取りの部分） [UI]
- C18〜C21: `userAdminApi roles of a user#rejects a body that is not an array or has an unknown source type as a network error` [UI] — 独立した4つの入力を分けた
- C22: `userAdminApi roles of a user#passes USER_NOT_FOUND through` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した: C02 と C03（ロックの解除の時刻が `null`・欠ける）。実装は形の検査で `lockedUntil !== undefined && lockedUntil !== null && typeof lockedUntil !== 'string'` と2つを別の条件で判定するため、別の道を通る。
- 重複候補: C05（一覧の JSON でない本文）と C21（ロールの JSON でない本文）は、共通の `apiClient` の同じ分岐（本文を JSON として読めない）を通る。関数ごとに1つずつある形で、`dslApi` のテスト（`docs/pcl/frontend/dsl.md` の `dslApi` の表の C11）とも同じ。機能をまたいだ重複で、共通の部品の側に寄せる候補。
- 重複候補: C14〜C16 の失敗の素通しは、共通の `toApiError` の振る舞い。`dslApi` の表の C10 と同じ形で、機能をまたいで共通の部品の側に寄せる候補。C14 の「detail を持たない」は、`failureMessage` の表の C21（detail・title を読まない）と組で、応答の側と文言の側の両方から確かめる（層が同じでも見る場所が違うため残す価値がある）。
- C01 は、API の応答にパスワードのハッシュなどを含めない決まり（`project.md` の Forbidden）を画面の側でも落とす確かめ。サーバー側の応答の確かめは backend の PCL の範囲。

## 画面の部品

### 行の操作の項目（`rowActions`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[行の値（管理者・利用停止・ロックを解ける・自分）]** |  |  |  |  |  |
| IN | IN-1.1 | └ 16 通りのすべての組 | ◯ |  |  |  |  |
| IN | IN-1.4 | └ ランダムな組で、自分の行に固定 |  | ◯ |  |  |  |
| IN | IN-1.5 | └ ランダムな組で、利用停止に固定 |  |  | ◯ |  |  |
| IN | IN-1.6 | └ ランダムな組 |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[項目]** |  |  |  |  |  |
| OU | OU-1.1 | └ W4 の表から組み立てた期待の項目の並び（押せなさの理由を含む）と一致 | ◯ |  |  |  |  |
| OU | OU-2 | **[性質]** |  |  |  |  |  |
| OU | OU-2.1 | └ 自分の行では、管理の権限を外す・止めるは、あれば必ず押せない（理由付き） |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 利用停止の行では、管理の項目と止めるが無く、戻すがある |  |  | ◯ |  |  |
| OU | OU-2.3 | └ ロックを解くは、解けるときだけ、いつも押せる形で出る |  |  |  | ◯ |  |
| OU | OU-2.4 | └ 氏名と言語はいつも押せ、ロールを見るはいつも最後、管理の項目は多くて1つ、止める・戻すはちょうど1つ、押せないのは自分の行の2つだけ |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `rowActions#matches the W4 table for all 16 combinations of the four row values` [UI] — 16 通りを入れ子のループで回し、期待の関数と比べる。組ごとに分けると 16 列になり、同じ確かめのため1列にした
- C04: `rowActions#always shows revoke and suspend as disabled on the own row` [Prop]
- C05: `rowActions#shows no admin items and no suspend but resume on a suspended row` [Prop]
- C06: `rowActions#shows reset failures only when resettable and then always enabled` [Prop]
- C07: `rowActions#always shows an enabled edit item, never both admin items, and exactly one of suspend and resume` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02・C03 `rowActions#lists the items in the order of the W4 table`（残す側は C01）。C01 は同じ2つの入力を含む 16 通りすべてで、期待の関数の項目の並びと `toEqual` で比べ、期待の関数はその2つの入力で C02・C03 と同じ並びを返す。
- 重複候補: C04〜C07 の性質ベースのテストは、入力の組が 16 通りしかなく、C01 がすべての組を期待の関数と比べるため、C01 に含まれる（性質は期待の関数とは別の言い方で決まりを書く価値がある）。性質ベースのテストは決まりで要るため消さず、4つを1つの性質のテストにまとめる候補。 → 残した（まとめない）: 4つの性質は確かめる中身が違い（データだけの違いではない）、1つにするとケースの数が減る。
- 期待の関数（`expected`）はテストの中で W4 の表を写したもので、実装と同じ形の書き方になっている。[要確認: 期待の関数が実装の写しになっていないか（実装と同じ誤りを持つおそれ）]

### 検索の部品（`UserSearchBox`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[状態]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 誤りなし | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ 誤りあり |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-2.3 | └ 処理中 |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 文字を打って検索のボタンを押す | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ Enter のキー |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 検索を消すのボタンを押す |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.4 | └ 検索・検索を消すのボタン・Enter のキー |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[検索]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 検索を知らせ、入力を残す | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 消すを1回知らせ、検索は知らせない |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ ボタンは押せない印（`aria-disabled`）だが止めず、押してもフォーカスが残り、何も知らせない |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[説明と誤り]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 検索の領域があり、入力の説明（上限）が付き、誤りの印と表示は無い |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 誤りの印を付け、入力の下に誤りを出し、説明は誤りと上限の両方、入力は残す |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反が無い |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `UserSearchBox#searches with the button and with Enter`（ボタン） [UI]
- C02: 同上（Enter） [UI] — 一連の流れだが、ボタンと Enter の独立した操作を分けた
- C03: `UserSearchBox#links the description and shows no error by default` [UI]
- C04: `UserSearchBox#shows the limit error under the input with aria-invalid and keeps the description` [UI]
- C05: `UserSearchBox#clears the search with the clear button` [UI]
- C06: `UserSearchBox#ignores the buttons and Enter while busy and keeps the focus` [UI]
- C08: `UserSearchBox#has no accessibility violations by default and with an error`（誤りなし） [UI]
- C09: 同上（誤りあり） [UI] — 描き直す2つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08 と C09 は同じ部品の axe の確かめが2つ（1つのテストの中）。部品ごとに1つが決まりのため、誤りありの状態の1つにまとめる候補（誤りありは誤りなしの要素をすべて含む）。 → 残した（まとめない）: 1つの it の中の2つの状態で、別の it に分かれていない。1つに絞ると axe の確かめが減る。
- 重複候補: C07（英語の文言）は、部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` の表の C08（キーの一致）と `UserAdminPage` の英語の確かめに含まれるため、まとめる候補。 → 2巡目 段3 で消した（下）。
- C04 の誤りの文言は呼ぶ側が渡す値で、上限の判定そのものは画面の表（`UserAdminPage`）の範囲。
- 消した（2巡目 段3）: C07（英語の画面の検索の入力とボタンの名前）は、`useradmin registration#has every message in Japanese and in English, not empty, with keys starting with useradmin.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと・差し込みの名前の一致）に含まれる。部品は文言を鍵から引くだけで、言語で書式や振る舞いを変えない。

### 一覧の表（`UserTable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[行]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 見本の5行（自分・管理者・利用停止・今日まで ロック中・長いメールアドレスと記号の氏名・2語の氏名） | ◯ |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ 印の値が欠けた行 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 明日までロック中の行 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 43件の2ページ目 |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.5 | └ 余分な項目（パスワードのハッシュの形）を持つ行 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[操作・状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 処理中に次へ・前へを押す |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 次へ・前へを押す |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[列と印]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前の付いた表に7つの列の見出し | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 自分・管理者・利用停止・有効・ロック中の印を文字で出し、呼ぶ側の操作を描く | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 今日までのロックは時刻と時差だけ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 欠けた印は「なし」と読み、ダッシュは読み上げから隠す |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[値の書き方]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 長いメールアドレス・2語の氏名・記号を文字のまま出し、要素を作らない |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 登録した日時を、画面の言語と時間帯で日付・時刻・時差で出す |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 余分な項目の値を出さない |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[ページ送り]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ページの状態と前へのボタン（押せる）を日本語で出す |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ ページの状態と前へ・次へが英語で、表の部品の日本語の既定の文言が残らない |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 押しても知らせず、表に処理中の印 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ 行き先のページと向きを知らせる |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserTable#shows the columns and the marks as text` [UI]
- C02: `UserTable#reads a missing mark as none and hides the dash` [UI]
- C03: `UserTable#draws long emails, two-word names and symbols as text` [UI]
- C04: `UserTable#formats the dates in the screen language and the time zone` [UI] — 段3で、明日までのロックの書き方の確かめを消した
- C05: `UserTable#shows the page status and the pager in the screen language` [UI]
- C06: `UserTable#shows English text without the Japanese defaults of the table` [UI]
- C07: `UserTable#drops pager presses while busy and passes the direction otherwise`（処理中） [UI]
- C08: 同上（ふだん） [UI] — 描き直す2つの入力を分けた
- C09: `UserTable#does not show values of extra fields of a row` [UI]
- C10: `UserTable#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04 の明日までのロックの書き方（残す側は C01 と `lockedUntilInZone` の表の C05）。表は `lockedUntilInZone` に今日の日付と時間帯を渡して「まで」を付けるだけで、今日か別の日かの分かれ目は関数の側が受け持つ。表の配線は C01（今日までのロック）が確かめる。
- 重複候補: C09（余分な項目の値を出さない）は、`userAdminApi`（応答）の表の C01（余分な項目を落とす）と同じ決まりを、API の包みと表の2か所で確かめる。API の包みで落とすため表には届かないが、表は項目を選んで描くことの確かめとして層の違う守り。まとめる候補とまでは言えない。 → 残した（まとめない）: 別の層（API の包みと表）の確かめ。
- C06 は英語の辞書の引き当てに加えて、make-you-chic-ui の表の部品の日本語の既定の文言（ページ・前へ・次へ）を上書きしていることを確かめるため、辞書の引き当てだけの列ではない。残す価値がある。
- 表のテストの見本の行の値（氏名・メールアドレス）は `testing/` の部品の値で、この PCL には写さない。

### 行の操作のメニュー（`UserRowActions`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2 | **[行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ほかの人の有効な行 | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-2.2 | └ ほかの人の有効な行で、ロックを解ける |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 自分の行（管理者） |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ 氏名に HTML に使う文字 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[状態と操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 描いた直後 | ◯ |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ 処理中 |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |
| IN | IN-3.3 | └ メニューを開いて押せる項目を押す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ メニューを開く |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.5 | └ 押せない項目を押す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 押せない項目で Enter・Space のキー |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ Enter で開き、下の矢印のキー、Escape のキー |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 処理中にボタンを押す・Enter・Space のキー |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[ボタン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前は氏名とメールアドレスを含み、メニューを持つ印 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 名前に処理中を足し、押せない印と処理中の印（止めはしない） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 英語の名前は見える文字から始まる |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 英語の処理中の名前の前に空白 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ テストの印の入れ物の中にあり、見える文字は「操作」だけ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 氏名を文字のまま名前に入れ、要素を作らない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[メニュー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 行の項目を順に並べ、押した項目を知らせ、メニューを閉じる |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 自分の行の管理の権限を外す・止めるに押せない印と理由の説明、ほかの項目は押せる |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 押せない項目は知らせず、メニューは開いたまま |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 押せない項目にも矢印でフォーカスが移り、Escape で閉じてボタンにフォーカスを戻す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 処理中は開かず、フォーカスが残る |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ メニューを開いた状態で、WCAG の A・AA の規則（コントラストなど2つを外す）で axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ 処理中で axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserRowActions#names the button with the name and the email, and adds processing while busy`（ふだん） [UI]
- C02: 同上（処理中） [UI] — 描き直す2つの入力を分けた
- C03: `UserRowActions#opens the menu with the items of the row and selects an enabled item` [UI]
- C04: `UserRowActions#marks the disabled items of the own row and links the reason` [UI]
- C05: `UserRowActions#does not select a disabled item by click, Enter or Space and keeps the menu open`（押す） [UI]
- C06: 同上（Enter・Space） [UI] — 独立した操作を分けた
- C07: `UserRowActions#moves the focus to disabled items with the arrow keys and returns it with Escape` [UI] — 開いてから閉じるまでの一連の流れを1列にした
- C08: `UserRowActions#does not open the menu while busy by click, Enter or Space and keeps the focus` [UI]
- C10: `UserRowActions#starts the English name with the visible label and keeps the space before processing`（ふだん） [UI]
- C11: 同上（処理中） [UI] — 描き直す2つの入力を分けた
- C12: `UserRowActions#keeps the test id and the visible text of the trigger` [UI]
- C13: `UserRowActions#keeps markup-like characters of the name as plain text in the name` [UI]
- C14: `UserRowActions#has no accessibility violations with the own row menu open and while busy`（メニューを開く） [UI]
- C15: 同上（処理中） [UI] — 描き直す2つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C14 と C15 は同じ部品の axe の確かめが2つ（1つのテストの中）。部品ごとに1つが決まりのため、まとめる候補（メニューを開いた状態の方が検査の範囲が広い）。 → 残した（まとめない）: 1つの it の中の2つの状態で、別の it に分かれていない。1つに絞ると axe の確かめが減る。
- [要確認: C14 は `runOnly` で WCAG の A・AA のタグに絞り、`color-contrast` と `link-in-text-block` を外して axe を流す（コメントでは、メニューが body の直下に描かれ best-practice の `region` の規則に当たるためと、jsdom でコントラストを計算できないため、と説明）。`project.md` の Forbidden の「アクセシビリティの検査の規則を外して axe の違反を通さない」との関係を確かめる。テストのコードの事実だけを書き、判断はしない]
- 重複候補: C09（英語の項目と理由）は部品ごとの英語の辞書の引き当て。`registration` の表の C08 と `UserAdminPage` の英語の確かめに含まれるため、まとめる候補。C10・C11（見える文字から始まる名前・処理中の前の空白）は英語の文の組み立ての振る舞い（見える文字と名前の一致）のため残す価値がある。 → 2巡目 段3 で C09 を消した（下）。C10・C11 は残した。
- 残した: C03 の項目の並びと C04 の押せない理由（`rowActions` の表の C01・C04 と同じ決まり）。描いた項目の名前（種類ごとの文言）と押せない理由の文言が辞書から引けることを兼ねて確かめるため。
- 重複候補: C05 と C06 は同じ OU（押せない項目は知らせず、メニューは開いたまま）で、押す・キーの違い。make-you-chic-ui の Dropdown の振る舞い（テストの冒頭のとおり固定先の本物の Dropdown を通す）の確かめで、部品の側のテストに任せる候補。C08 の処理中のキーの扱いも同じ形。
- 消した（2巡目 段3）: C09（英語の画面のメニューの項目と押せない理由）は、`useradmin registration#has every message in Japanese and in English, not empty, with keys starting with useradmin.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと・差し込みの名前の一致）に含まれる。項目と理由は `useradmin.menu.*`・`useradmin.disabled.*` の鍵を引くだけで、言語で書式や振る舞いを変えない（名前の組み立ては C10・C11 が英語で見る）。
- 消した（2巡目 段3、ほかの表）: `UserAdminPage operation results#does not start anything for a disabled item of the own row`（表 17 の C21）は、この表の C05 に含まれる。押せない項目は `onSelect` を呼ばない（`UserRowActions` の項目は押せない印を持ち `onClick` を持たない）ため、画面は確かめの表示を開かず API も呼ばない。入力（自分の行で、管理者の印を外すを押す）も分岐も同じ。

### 利用者のロール（`UserRolesDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ロールの応答]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 遅れて届く2つのロール（直接とグループ、グループだけ） | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 空 |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 404 `USER_NOT_FOUND` |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 500 |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 403 `ACCESS_DENIED`（骨組みが受け取る） |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 名前が HTML のタグの形のロール（直接） |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.7 | └ 1つのロール（直接） |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 閉じるを押す |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 題に氏名、読み込み中を状態の役割で示す | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 名前の付いた一覧に、ロールと出どころ（直接・グループの名前）を並べる | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 押した行の利用者の ID で1回だけ読む | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ ロールの一覧の画面へのリンク | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ ロールが無いことを示す |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ 名前を文字のまま出し、要素を作らない |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[失敗]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 利用者がいないと示す |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 読み込めなかったと示す |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 失敗と要求の道を骨組みに渡し、自分の文言は出さない |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[閉じる]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 閉じるを1回知らせる |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反が無い |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserRolesDialog#titles the dialog with the name, shows loading, then the roles with their sources` [UI] — 読み込み中から一覧までの一連の流れを1列にした
- C02: `UserRolesDialog#says there are no roles when the list is empty` [UI]
- C03: `UserRolesDialog#shows USER_NOT_FOUND and other failures in text`（404） [UI]
- C04: 同上（500） [UI] — 描き直す2つの入力を分けた
- C05: `UserRolesDialog#passes a 403 to the shell and shows no message of its own` [UI]
- C06: `UserRolesDialog#closes from the close button and draws names that look like markup as text`（文字のまま） [UI]
- C07: 同上（閉じる） [UI] — 同じメソッドの独立した2つの確かめを分けた
- C08: `UserRolesDialog#has no accessibility violations with roles shown` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C05 の 403 を骨組みに渡す確かめは、`UserAdminPage` の 403 の確かめ（行の操作など）と同じ仕組みの別の入口で、重複ではない。
- 英語の文言の確かめは無い（`registration` のキーの一致の検査に任せている）。

### 行の操作の確かめ（`ConfirmActionDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理の権限を付ける | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 管理の権限を外す |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 利用を止める |  |  | ◯ |  |  | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 停止を解く |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ ロックを解く |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[状態と操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 開いた直後 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 背景を押す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ やめるを押す |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ Escape のキー |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 戻り先（`finalFocusRef`）を渡して閉じる |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 操作のボタンを押す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 送っている途中に Escape・閉じるを押す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.8 | └ 送っている途中で時間がかかっている |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 操作ごとの題の付いた確かめの役割の Modal に、対象（氏名とメールアドレス）・効き目・操作のボタン | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 説明は対象から始まる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 操作のボタンは危険の見た目 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 操作のボタンはふつうの見た目 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[閉じ方とフォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 最初のフォーカスはやめる |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 背景を押しても、やめる・確かめるを知らせない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ やめるを知らせ、確かめるは知らせない |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 閉じた後、渡した戻り先にフォーカスを移す |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 確かめるを1回知らせる |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[送っている途中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 操作のボタンは処理中の名前と印、やめるは押せず、閉じず、時間の知らせはまだ無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 時間がかかっている知らせを出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `ConfirmActionDialog#shows the title, the target, the effect and the button of each of the five actions` [UI] — ループの操作ごとに列を分けた
- C06: `ConfirmActionDialog#starts the description with the target and the effect and uses the danger look for revoke and suspend`（止める） [UI]
- C07: 同上（停止を解く） [UI] — 描き直す2つの入力を分けた
- C08: `ConfirmActionDialog#puts the first focus on cancel and does not close with a backdrop click` [UI]
- C09: `ConfirmActionDialog#cancels with the cancel button and Escape without confirming`（やめる） [UI]
- C10: 同上（Escape） [UI] — 独立した2つの操作を分けた
- C11・C12: `ConfirmActionDialog#moves the focus to the element given as finalFocusRef after closing with %s (FR1.2)`（やめる・Escape） [UI] — `it.each` の引数ごとに分けた
- C13: `ConfirmActionDialog#confirms with the action button` [UI]
- C14: `ConfirmActionDialog#does not close while submitting and shows processing and the slow notice`（送っている途中） [UI]
- C15: 同上（時間がかかっている） [UI] — 描き直す2つの入力を分けた
- C17〜C21: `ConfirmActionDialog#has no accessibility violations for the five actions` [UI] — ループの操作ごとに列を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C17〜C21 は同じ部品の axe の確かめが5つ（1つのテストのループ）。部品ごとに1つが決まりのため、まとめる候補。操作の種類で変わるのは題・文・ボタンの見た目だけで、構造は同じ。危険の見た目のボタン（止める）と、ふつうの見た目のボタン（停止を解く）の2つに絞る形も考えられる。 → 残した（まとめない）: 1つの it のループで既に1本。2つに絞ると axe の確かめが減る。
- 重複候補: C09・C10（やめる・Escape でやめるを知らせる）と C11・C12（同じ操作で戻り先にフォーカスを移す）は同じ IN で、OU が別（知らせ・フォーカス）。同じ層で `it.each` の1つにまとめる候補。`EditProfileDialog` の表の C13〜C16 にも同じ形の4列があり、make-you-chic-ui の Modal の振る舞い（閉じ方とフォーカスの戻し）を部品ごとに確かめている（機能をまたいで dsl の `DslConfirmDialog` の C02・C03 も同じ形）。部品の側のテストに任せるか、共通の確かめにまとめる候補。 → 残した（まとめない）: C09・C10 は部品の口（やめるの知らせ）を見る1つの it、C11・C12 は試しの部品（フォーカスの戻し）を見る既にある it.each で、描き方が違う。1つの it.each にするとケースの数が3から2に減る。`EditProfileDialog`・`DslConfirmDialog` とは別のファイル。
- 重複候補: C08 の「背景を押しても閉じない」は、`EditProfileDialog` の C12 と同じ形（同じ Modal の設定）。上と同じくまとめる候補。 → 残した（まとめない）: 別の部品（別のファイル）の確かめ。
- 重複候補: C16（英語の文言）は部品ごとの英語の辞書の引き当てだけを確かめる列。`registration` の表の C08 と `UserAdminPage` の英語の確かめに含まれるため、まとめる候補。 → 2巡目 段3 で消した（下）。
- 部品の骨組み（2巡目 段2）: `ConfirmActionDialog` の Modal・ボタンの並び・送信中の扱い（alertdialog・はじめのフォーカスは「やめる」・背景のクリックで閉じない・送信中は閉じず押せない）を、共通の部品 `src/shared/modal/ConfirmDialog` にまとめた。文言・class の名前・data-testid・本文は今のまま渡すため、このテストは変えていない（列・名前・表明は同じ）。骨組みそのものは `docs/pcl/frontend/shared.md` の表 42（`ConfirmDialog`）が確かめる。
- 消した（2巡目 段3）: C16（英語の画面の題・閉じる・やめる・対象の文）は、`useradmin registration#has every message in Japanese and in English, not empty, with keys starting with useradmin.`（表 1 の C08。ja と en の鍵の組の一致・空でないこと・差し込みの名前の一致）に含まれる。題・やめる・対象の文は鍵を引くだけ（対象の文の括弧は辞書の文の中身）。閉じるの名前は、共通の部品 `ConfirmDialog` の必須の口 `closeLabel` に `useradmin.action.close` を渡すだけで、make-you-chic-ui の Modal の既定（日本語）を画面の言語で上書きする配線は `ConfirmDialog` の中にあり、英語の画面での上書きは invitation の `CancelConfirmDialog#names the close button in the screen language`（`docs/pcl/frontend/invitation.md`）が同じ配線を通して確かめる。

### 氏名と言語の入力（`EditProfileDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 開いた（今の値） | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 利用者が見つからない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 保存に失敗した（入力を変えた後） |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 送っている途中（時間がかかっている） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 送っている途中 |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 氏名と言語の誤りと、入力の誤りの知らせがある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 氏名を空白だけにし、言語を変えて保存（氏名の誤りが返る） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 保存（言語の誤りが返る） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 入力の送信 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 保存を押す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ Escape・処理中のボタン・背景を押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 氏名に文字を打つ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 別の言語を選ぶ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 背景を押す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ やめるを押す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-2.10 | └ Escape のキー |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-2.11 | └ 戻り先（`finalFocusRef`）を渡して閉じる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1 | **[開いた表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前の付いた Modal に対象、氏名は今の値（自動の補完なし）で最初のフォーカス、言語は今の値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ メールアドレス・パスワードの入力は無い | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 氏名に誤りの印と説明を付け、入力を残し、フォーカスを移す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 言語の選びの下に誤りを出し、選びにフォーカスを移す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 見つからない知らせを出し、保存を止め、送信しても保存を知らせない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 一般の失敗の知らせを出し、入力を残し、もう一度保存を知らせる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[送っている途中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 保存は処理中の名前と印、やめるは押せず、時間の知らせを出し、閉じず保存も知らせない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 氏名は読むだけで、打っても値が変わらない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 氏名は読むだけでなく、打つと値が変わる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 言語の選びを止め、選んでも知らせず、今の値のまま |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 言語を選べ、選んだ値を知らせて選ばれる |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-4 | **[閉じ方とフォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 背景を押してもやめるを知らせない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.2 | └ やめるを知らせる |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-4.3 | └ 最初のフォーカスは氏名で、閉じた後、渡した戻り先にフォーカスを移す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `EditProfileDialog#opens with the current values, the target and the first focus on the name` [UI]
- C02: `EditProfileDialog#shows a name error under the input, keeps the input and moves the focus to it` [UI]
- C03: `EditProfileDialog#shows a server language error under the language group and focuses it` [UI]
- C04: `EditProfileDialog#shows not-found and does not allow saving` [UI]
- C05: `EditProfileDialog#keeps the input after a general failure and allows saving again` [UI]
- C06: `EditProfileDialog#does not close or save while submitting and shows the slow notice` [UI]
- C07: `EditProfileDialog#makes the name read-only only while submitting (%s)`（`submitting`） [UI]
- C08: 同上（`open`） [UI] — `it.each` の引数ごとに分けた（段4で2つのテストを1つの `it.each` にまとめた）
- C09: `EditProfileDialog#makes the language choices unselectable while submitting (FR3.1)` [UI]
- C10・C11: `EditProfileDialog#keeps the language selectable when the status is %s (FR3.1)`（`open`・`failed`） [UI] — `it.each` の引数ごとに分けた
- C12: `EditProfileDialog#cancels with the cancel button and Escape but not with a backdrop click`（背景） [UI]
- C13・C14: 同上（やめる・Escape） [UI] — 独立した3つの操作を分けた
- C15・C16: `EditProfileDialog#moves the focus to the element given as finalFocusRef after closing with %s (FR1.2)`（やめる・Escape） [UI] — `it.each` の引数ごとに分けた
- C17: `EditProfileDialog#has no accessibility violations with the current values and with errors`（今の値） [UI]
- C18: 同上（誤りあり） [UI] — 描き直す2つの入力を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C17 と C18 は同じ部品の axe の確かめが2つ（1つのテストの中）。部品ごとに1つが決まりのため、誤りありの状態の1つにまとめる候補。 → 残した（まとめない）: 1つの it の中の2つの状態で、別の it に分かれていない。1つに絞ると axe の確かめが減る。
- 重複候補: C12〜C16 は `ConfirmActionDialog` の表の C08〜C12 と同じ形（Modal の閉じ方とフォーカスの戻し）。同じ層で、部品ごとに同じ make-you-chic-ui の Modal の振る舞いを確かめている。まとめる候補（そちらを参照）。 → 残した（まとめない）: 別の部品（別のファイル）。同じファイルの中は C12〜C14（1つの it）と C15・C16（既にある it.each）で、描き方が違い、1つにするとケースの数が減る。
- 重複候補: C08 は C07 の対（送っていないときは読むだけでない）で、C01 と同じ入力。C07 と `it.each` にまとめる候補。 → まとめた: C07・C08 を `EditProfileDialog#makes the name read-only only while submitting (%s)` の it.each の2行（`submitting`・`open`）にした。`open` の行は打つと値が変わることも確かめる（C08 に IN-2.6 を、OU-3.3 に「打つと値が変わる」を足した）。
- 重複候補: C10 と C11 は同じ OU（言語を選べる）で、状態だけが違う（`open`・`failed`）。決まり（FR3.1）の境目の確かめとして `it.each` で既にまとまっている。
- C02・C03 の誤りは試しの部品が渡す値で、氏名の判定そのもの（空白だけは必須の誤り）は `profileInput` の表と `UserAdminPage` の表の範囲。英語の文言の確かめはこの部品に無い。

## 画面

`UserAdminPage` のテストは 60 件を超える列になるため、`describe` の大項目に沿って5つの表に分けます。どれも `userAdminApi` の関数を偽物（`vi.fn`）に差し替え、時間帯と今の時刻を固定して描きます。骨組みの `useAdminForbidden` に渡した道は、本物を包んで記録します。権限が無い画面（S6）と自分の氏名・言語の反映は、画面を骨組みの `ShellLayout` の中に描いて確かめます。

### 利用者の管理の画面（`UserAdminPage`・表示と読み込み）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧の応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 1ページ目の5件 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 3件 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 43件の1ページ目で、次のページの応答は遅れて届く |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 検索の結果が0件 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 全数はあるが、ページが空（直しの後も空） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 全数はあるが、ページが空（最後のページは行あり） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 500 の後に通信の失敗、その後に成功 |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ 最初の読み込みが 400 `VALIDATION_FAILED` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.9 | └ 最初の読み込みが 400（code なし） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.10 | └ 保存の失敗で2回読み直し、新しい方が先に、古い方が後に届く |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.11 | └ 画面を離れた後に届く |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.12 | └ 読めた後、10 分たつ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 開く | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ 次へを押す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 検索の文字を打って検索する |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ もう一度読み込むを押す（失敗する） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ もう一度読み込むを押す（成功する） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 氏名と言語を2回保存して失敗する |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[読み込みと表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出し、読み込み中の知らせ、骨組みの表示（読み上げから隠す） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 1ページ目を検索なしで1回だけ求め、件数の範囲とページの状態を示す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 行の操作の名前を見える文字から組み、一覧をほかに求めない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 読み直しの間は行を残し、表と行の操作に処理中の印、届くと新しい行 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 検索の文字を含む「当たる利用者はいない」を示し、表を出さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 最後のページを1回だけ読み直し、また空なら空のページを示す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 最後のページへ移って行を示す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[読み込みの失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み込めなかったと示し、表を出さず、読み直しのボタンにフォーカス |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 読めると一覧の見出しにフォーカスし、詳細（detail）を画面に出さない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 読み込めなかったと示す（検索の誤りにしない） |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-3 | **[応答の順と時間]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 最後に求めた読み直しの応答だけを使い、古い応答で上書きしない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 画面を離れた後の応答でコンソールに誤りを出さない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ 時間がたっても自分で読み直さない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminPage states#reads the first page without search on open and announces the range` [UI]
- C02: `UserAdminPage states#names the row actions with the visible label without extra list requests` [UI]
- C03: `UserAdminPage states#keeps the rows while reloading and marks the row actions as processing` [UI]
- C04: `UserAdminPage states#shows the empty search message with the search text` [UI]
- C05: `UserAdminPage states#reads the last page once and stops with the empty page when it is empty again` [UI]
- C06: `UserAdminPage states#moves to the last page given by correctedPage` [UI]
- C07: `UserAdminPage states#shows the load error, loads again and focuses the heading or the retry button`（読み直しも失敗） [UI]
- C08: 同上（読み直しが成功） [UI] — 一連の流れだが、フォーカスの行き先が分かれる2つの段を分けた
- C09: `UserAdminPage states#treats a 400 of the first load and a 400 without a code as a load error`（`VALIDATION_FAILED`） [UI]
- C10: 同上（code なし） [UI] — 描き直す2つの入力を分けた
- C11: `UserAdminPage reading#uses only the answer of the last reload` [UI]
- C12: `UserAdminPage reading#ignores an answer that arrives after leaving the screen` [UI]
- C13: `UserAdminPage reading#never reloads on its own as time passes` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 と C10 は同じ OU（読み込めなかった）。C10 は `failureMessage` の表の C15（一覧の 400 の code なしは読み込みの失敗）を画面の層で確かめる。C09 は「最初の読み込みの 400 `VALIDATION_FAILED` は検索の誤りにしない」の画面にしかない分岐（`failureMessage` の C12 では検索の誤りの鍵になる）のため残す価値がある。C10 は純粋な関数の側に任せてまとめる候補。 → 残した（まとめない）: C09・C10 は1つの it の中の2つの入力で既に1本。C10 を関数の側に任せるのは列を消す案で、段4の対象外。
- 重複候補: C02 の行の操作の名前は、`UserRowActions` の表の C01 と同じ確かめ。画面の層にしかないのは「名前を組むために一覧をほかに求めない」の確かめで、名前の文字の確かめは部品の側に任せる候補。
- 重複候補: C08 の一覧の見出しへのフォーカスは、`focusTarget` の表の C04（見出しのまま）とつながる。画面の層は配線の確かめとして価値がある。
- C11 は、権限の表の C08（古い読み直しの 403 を無視する）と同じ「最後の読み直しだけ」の仕組みを、成功の応答で確かめる。入力（成功・403）が違うため重複ではない。


### 利用者の管理の画面（`UserAdminPage`・ページ送り・検索・二重の送信）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 次へ → 前後に空白のある検索 → 次へ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 3ページ目で、検索が 400 `VALIDATION_FAILED` → 次へ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 255 文字の検索の文字で検索する |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 検索した後に検索を消す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 次へで最後のページ（3件）に移る |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 読み直しの途中に、次へ・検索・検索を消す・行の操作を押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 確かめの操作のボタンを続けて2回押す（応答は遅れる） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 保存のボタンを続けて2回押す（応答は遅れる） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.9 | └ 止める操作が 409 で失敗した後に、もう一度止める |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.11 | └ 止める操作が想定外の例外の後に、もう一度止める |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.12 | └ 検索が 400 の後に、もう一度検索する |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.13 | └ 検索が通信の失敗の後に、もう一度読み込む |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.14 | └ 検索が想定外の例外の後に、もう一度読み込む |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.15 | └ 止める操作の送っている途中に画面を離れ、開き直して止める |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[ページ送りと検索]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ページ送りで検索の文字を保ち、検索では前後の空白を除いて1ページ目を読み、入力はそのまま | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 検索の誤りを示し、今の行と入力を残し、次へは前の検索の条件で次のページを読む |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 上限の誤りを入力の下に示し、送らない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 検索の文字を空にし、検索なしの1ページ目を読む |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 押した次へが押せる間はフォーカスを残し、押せなくなったときだけ一覧の見出しにフォーカスを移す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[二重の送信]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み直しの途中は、一覧を新たに求めず、行の操作のメニューも開かない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 操作を1回だけ送る |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 保存を1回だけ送る |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 失敗の知らせの後、次の操作を送れる |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.5 | └ 失敗の後、次の読み込みを送れる |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-2.6 | └ 開き直した画面で最初の読み込みと操作を送れる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminPage pages and search#keeps the search text when paging and reads page 1 when searching` [UI] — 一連の流れを1列にした
- C02: `UserAdminPage pages and search#keeps the page and the search text after a search 400 so that next reads page 4` [UI] — 一連の流れを1列にした
- C03: `UserAdminPage pages and search#does not send a search over the limit and shows the limit under the input` [UI]
- C04: `UserAdminPage pages and search#clears the search, the input and its error and reads page 1 without search` [UI]
- C05: `UserAdminPage pages and search#moves the focus to the heading only when the pressed pager button becomes disabled` [UI]
- C06: `UserAdminPage double sending#does not add requests for paging, searching or opening a row while reloading` [UI]
- C07: `UserAdminPage double sending#sends the operation and the save only once when pressed twice`（操作） [UI]
- C08: 同上（保存） [UI] — 同じ画面の独立した2つの操作を分けた
- C09・C11: `UserAdminPage double sending#lets the next operation through after %s while sending`（409・想定外の例外） [UI] — `it.each` の引数ごとに分けた。通信の失敗（元の C10）は段3で消した
- C12〜C14: `UserAdminPage double sending#lets the next reading through after %s while reading`（400・通信の失敗・想定外の例外） [UI] — `it.each` の引数ごとに分けた
- C15: `UserAdminPage double sending#lets the first reading and an operation through after leaving while sending` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C10（通信の失敗。残す側は C09）。確かめの送信は 401 と「権限が無い」のほかは同じ catch の分岐（知らせを出して読み直す）を通り、送っている印は finally で戻す。
- 残した: C12 と C13。C12 は検索の誤りの分岐、C13 は読み込みの失敗の分岐で、表示が別のため。
- 重複候補: C06 の「読み直しの途中は行の操作のメニューを開かない」は、`UserRowActions` の表の C08（処理中は開かない）を画面の状態から渡す配線ごと確かめる。画面の層は一覧を新たに求めないことも確かめるため、残す価値がある。
- 重複候補: C03 の上限の誤りの表示は、`UserSearchBox` の表の C04（渡された誤りを示す）とつながる。判定と送らないことはこの列にしかない。
- C02 で、検索が 400 の後の次へは、最後の呼び出しが検索の文字なし（`[4, '']`）になる。テストの名前の「検索の文字を保つ」は入力の値のことで、求める条件は前の成功した検索（ここでは検索なし）のまま。


### 利用者の管理の画面（`UserAdminPage`・行の操作の結果）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C19 | C20 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[行と操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ほかの人の行で管理の権限を付ける | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 管理者の行で管理の権限を外す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 有効な行で止める |  |  | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ 利用停止の行で停止を解く |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ ロック中の行でロックを解く |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 有効な行で氏名と言語を直す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.8 | └ ロールを見る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[確かめと応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 確かめる → 成功 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ やめるを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 氏名に文字を打ち、Escape のキー |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ Escape のキー |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 確かめる → 成功し、読み直すと行が無い |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 確かめる → 404 `USER_NOT_FOUND` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 確かめる → 409 `USER_ADMIN_SELF_OPERATION` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 確かめる → 409 `USER_ADMIN_TARGET_SUSPENDED` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 確かめる → 409 `USER_ADMIN_NO_CHANGE` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 確かめる → 409 `USER_ADMIN_LAST_ADMIN` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 確かめる → 409 `USER_ADMIN_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-2.12 | └ 確かめる → 409 の知らない code |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.15 | └ 確かめる → 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.16 | └ 読み直した後、知らせの閉じるを押す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.17 | └ 確かめる → 応答が 4999 ms・5000 ms まで届かず、その後に届く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.18 | └ ロールの Modal を閉じる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.19 | └ 氏名に文字を打ち、やめるを押す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[成功]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 操作ごとの知らせ（トースト）を出し、行の ID で API を呼び、一覧を読み直す | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 確かめを閉じ、同じ行の操作のボタンにフォーカス | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 読み直した後に行が無ければ一覧の見出しにフォーカス |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[やめる]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 確かめ・入力を閉じ、行の操作のボタンにフォーカスを戻し、API と読み直しを呼ばない |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ 確かめの最初のフォーカスはやめる |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ code ごとの理由（氏名の差し込みを含む）を知らせ、一覧を読み直す |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 一般の文言を知らせ、一覧を読み直す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 詳細（detail・title）を画面に出さない |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 知らせは読み直しで消えず、閉じるで消える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[そのほか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 5000 ms で時間がかかっている知らせを出し（4999 ms では出さない）、応答で消す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.3 | └ ロールの Modal を氏名の題で開き、行の ID でロールを読み、一覧はほかに求めない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.4 | └ 閉じると行の操作のボタンにフォーカスを戻し、表の列は7つのまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01〜C05: `UserAdminPage operation results#runs %s, shows the toast, reloads and focuses the same row`（付ける・外す・止める・解く・ロックを解く） [UI] — `it.each` の引数ごとに分けた
- C06: `UserAdminPage operation results#cancels the confirm and the edit with %s without requests and returns the focus to the row (FR1.2)`（the cancel button・確かめ） [UI]
- C07: 同上（Escape・氏名と言語） [UI]
- C08: 同上（Escape・確かめ） [UI] — `it.each` の引数ごとに、同じ画面の独立した2つの操作（確かめ・氏名と言語）を分けた（段4で2つのテストを1つの `it.each` にまとめた）
- C09: `UserAdminPage operation results#focuses the heading when the row is no longer on the page after the reload` [UI]
- C10〜C15: `UserAdminPage operation results#shows the reason of %s and reloads` [UI] — `it.each` の引数ごとに分けた
- C16・C19: `UserAdminPage operation results#shows the general message for an unknown code and a network failure` [UI] — ループの失敗ごとに分けた。code の無い 400 と 5xx（元の C17・C18）は段3で消し、名前を直した
- C20: `UserAdminPage operation results#removes the notice with the close button but not with a reload` [UI]
- C22: `UserAdminPage waiting#shows the slow notice at 5000 ms, not at 4999 ms, and removes it on the answer` [UI]
- C23: `UserAdminPage roles of a user#opens the roles of the row from "view roles" and returns focus to the row actions on close` [UI]
- C24: `UserAdminPage operation results#cancels the confirm and the edit with %s without requests and returns the focus to the row (FR1.2)`（the cancel button・氏名と言語） [UI] — 段4で `it.each` にまとめたときに足した組（入力もやめるのボタンで閉じる）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10〜C15 と C16〜C19（C17・C18 は段3で消した）は、`failureMessage` の表の C01〜C06（code ごとの鍵）と C07〜C10（一般の鍵。C11 は段3で消した）を画面の層で確かめる。画面の層にしかないのは「知らせを出し、一覧を読み直し、詳細を出さない」の配線で、code ごとの文言の確かめは純粋な関数の側と `registration` の文言の検査で足りる。画面の側は code ごとの理由1つ（氏名の差し込みのある `USER_ADMIN_TARGET_SUSPENDED` など）と一般の文言1つに絞る候補。
- 消した: C17・C18（code の無い 400・503。残す側は C16 と C19）。確かめの送信の失敗は 401 と「権限が無い」のほかは同じ catch の分岐を通り、一般の文言は1つの鍵で同じ文字になる。応答の失敗（C16）と応答の無い失敗（C19）を1つずつ残した。
- 残した: C10〜C15（code ごとの理由）。code ごとに文言の鍵が違い、その鍵が辞書から引けて画面に出ることを確かめるのはこの6列だけのため（`failureMessage` の表は鍵の名前までしか見ない）。
- 重複候補: C06 と C08 は同じ IN（確かめでやめる）と同じ OU（行の操作のボタンにフォーカスを戻し、API を呼ばない）で、やめるのボタンと Escape の違いだけ。`ConfirmActionDialog` の表の C11・C12（戻り先にフォーカス）と同じ仕組みを画面の層で確かめる。同じ層の C06 と C08 は `it.each` にまとめる候補。 → まとめた: C06〜C08 の2つのテストを `UserAdminPage operation results#cancels the confirm and the edit with %s without requests and returns the focus to the row (FR1.2)` の it.each の2行（やめるのボタン・Escape）にした。どちらの行も確かめと氏名・言語の入力を同じ閉じ方で閉じる。やめるのボタンの行で入力をやめるのボタンで閉じる組は前に無かったため、C24 として足した（ケースの数は2のまま）。
- 重複候補: C09 の見出しへのフォーカスは、`focusTarget` の表の C02（行が無ければ見出し）を画面の層で確かめる。配線の確かめとして残す価値がある。
- 重複候補: C21 は `UserRowActions` の表の C05（押せない項目は知らせない）を画面の層で確かめる。部品は知らせないところまで、画面は確かめを開かず API を呼ばないところまでで、層の違う確かめ。まとめる候補とまでは言えない。 → 残した（まとめない）: 別の層（部品と画面）の確かめ。 → 2巡目 段3 で消した（下）。
- 重複候補: C23 は `UserRolesDialog` の表の C01 とつながる。画面の層は行の ID を渡すこととフォーカスを戻すことの確かめ。
- C22 は `ConfirmActionDialog` の表の C15（渡された時間の印で知らせを出す）とつながる。5000 ms の境目の判定はこの列にしかない。
- 消した（2巡目 段3）: C21（自分の行の押せない項目で何も始まらない）は、`UserRowActions#does not select a disabled item by click, Enter or Space and keeps the menu open`（`UserRowActions` の表の C05）に含まれる。入力（自分の行で、管理者の印を外すを押す）が同じで、押せない項目は `onSelect` を呼ばない。画面は `onSelect` を受けたときだけ確かめを開き API を呼ぶため、知らせが無ければ確かめも API も起きない。


### 利用者の管理の画面（`UserAdminPage`・氏名と言語の保存）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の行]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ほかの人の行 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 自分の行（骨組みの中に描く） |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 氏名を空にする | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 前後に全角と半角の空白のある氏名と、英語を選ぶ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 今の値のまま |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 氏名に1文字足す |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.5 | └ 氏名を変えて英語を選ぶ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 英語を選ぶ（骨組みの中に描く） |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[保存の応答]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ （送らない） | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 成功 |  | ◯ |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3.3 | └ 400 `VALIDATION_FAILED`（氏名と言語の項目の誤り） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 400 `VALIDATION_FAILED`（要求に無い項目の誤り） |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.5 | └ 404 `USER_NOT_FOUND` |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.6 | └ 500 |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.7 | └ 400（code なし。HTML の 400） |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[画面の確かめ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 必須の誤りを示して氏名にフォーカスし、送らない | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[成功]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 前後の空白を除いた氏名と言語を送り、閉じ、知らせを出し、一覧を読み直す |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ ほかの人の言語を自分の画面に当てない（文書の言語と自分の頭文字の画像はそのまま） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ 自分の氏名と言語を、知らせの前に当て（知らせは英語）、文書の言語・頭文字の画像・見出しを変え、その後に読み直す |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[失敗]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 項目の誤りをそれぞれの項目の下に示し、氏名にフォーカスし、読み直さない |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 入力の誤りの知らせを出す（項目に結び付けない） |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 見つからない知らせを出し、保存を止め、裏で読み直し、入力は開いたまま |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 保存できなかった知らせを出し、入力を残し、裏で読み直す |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3.5 | └ 氏名に誤りの印を付けず、保存は押せ、詳細を出さない |  |  |  |  |  | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `UserAdminPage profile#checks the name on the screen and does not send an invalid name` [UI]
- C02: `UserAdminPage profile#sends the trimmed name and the language, closes, shows the toast and reloads` [UI]
- C03: `UserAdminPage profile#shows the server field errors under the fields and the form message otherwise`（項目の誤り） [UI]
- C04: 同上（要求に無い項目の誤り） [UI] — 同じ画面で応答を変えた2回の保存を分けた
- C05: `UserAdminPage profile#shows not-found for a 404 and reloads in the background` [UI]
- C06: `UserAdminPage profile#keeps the input after a general failure (%s) and reloads in the background`（500） [UI]
- C07: 同上（a 400 without a code (an HTML 400)） [UI] — `it.each` の引数ごとに分けた（段4で2つのテストを1つの `it.each` にまとめた）
- C08: `UserAdminPage own profile#applies the own name and language before the toast, in English, and before the reload` [UI]
- C09: `UserAdminPage own profile#does not apply the language of another user to the own screen` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C07 は同じ OU（保存できなかった知らせ・入力を残す・裏で読み直す）で、応答（500 と code の無い 400）が違う。C07 の分岐は `failureMessage` の表の C18（保存の 400 の code なしは一般の失敗）と同じ。C07 にしかない「氏名に誤りの印を付けない」は、code の無い 400 を項目の誤りにしないことの確かめのため残す価値があるが、C06 と `it.each` にまとめる候補。 → まとめた: C06・C07 を `UserAdminPage profile#keeps the input after a general failure (%s) and reloads in the background` の it.each の2行（500・code の無い 400）にした。どちらの行も C07 の確かめ（誤りの印を付けない・保存を押せる・詳細を出さない）を見る（C06 に OU-3.5 を足した）。
- 消した: C02 の最後の確かめ（文書の言語が日本語のまま。残す側は C09）。C09 は骨組みの中に描き、自分のログインの状態があるときに、ほかの人の行の保存では言語を当てないことを確かめる。C02 は骨組みの外に描くため、自分かどうかの判定を通らない。
- 重複候補: C05 の見つからない知らせと保存の止めは、`EditProfileDialog` の表の C04 と同じ表示を、404 の応答から状態に写す配線ごと確かめる。画面の層にしかないのは裏で読み直すことで、残す価値がある。C06 と `EditProfileDialog` の C05 も同じ関係。
- 重複候補: C01 の必須の誤りは、`profileInput` の表の C02（空白だけは必須）と `EditProfileDialog` の C02（渡された誤りを示す）とつながる。判定・表示・送らないの3つを層ごとに分けて確かめていて、画面の層は「送らない」の唯一の根拠。
- C03 の項目の誤りの読み替えは、`profileInput` の表の C11・C13（サーバーの理由から鍵へ）を画面の層で確かめる。


### 利用者の管理の画面（`UserAdminPage`・権限・個人の値・言語・アクセシビリティ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[描き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 画面だけ（日本語） | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 骨組みの中（管理者） |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 画面だけ（英語） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[失敗の応答と状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 一覧の読み込みが 403 `ACCESS_DENIED` | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 止める操作が 403 `ACCESS_DENIED` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 保存が 403 `ACCESS_DENIED` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 止める操作が 403（code なし） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 止める操作が 401 `AUTHENTICATION_REQUIRED` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 保存が 401 `AUTHENTICATION_REQUIRED` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 保存の失敗で2回読み直し、古い方が 403、その後に新しい方が 403 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ このファイルのすべてのテスト（検索・ページ送り・操作の失敗と成功・保存の失敗と成功を含む）の後 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 止める操作が 409 `USER_ADMIN_LAST_ADMIN` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.10 | └ 読み込み中 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.11 | └ 読み込めなかった |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.12 | └ 空 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.13 | └ 見本の行を表示 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.14 | └ 操作の失敗の知らせがある |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[権限]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 失敗と要求の道（一覧・操作・保存）を骨組みに渡し、画面の失敗の表示を出さない | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 確かめを閉じ、一覧を読み直さない |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 権限が無い画面に置き換わり、見出しに画面の名前、利用者の管理の画面は残らない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 一般の失敗として知らせる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 何も示さず、確かめ・入力を閉じ、一覧を読み直さない |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 古い読み直しの 403 は無視して入力を残し、最新の 403 で権限が無い画面に置き換え、入力を閉じる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[個人の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ メールアドレス・氏名・検索の文字を、ブラウザの保存・URL・履歴・コンソールに残さない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 表の名前・見出し・ページの状態・日時・行の操作・確かめ・失敗の知らせ・閉じるが英語 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminPage 403 and 401#passes the list, operation and save 403 with the request path and shows nothing`（一覧） [UI]
- C02: 同上（操作） [UI]
- C03: 同上（保存） [UI] — 描き直しと操作の3つの入力を分けた
- C04: `UserAdminPage 403 and 401#replaces the screen with the forbidden view in the shell` [UI]
- C05: `UserAdminPage 403 and 401#treats a 403 without ACCESS_DENIED as a general failure` [UI]
- C06: `UserAdminPage 403 and 401#shows nothing and closes the confirm and the edit dialogs on a 401`（確かめ） [UI]
- C07: 同上（保存） [UI] — 同じ画面の独立した2つの操作を分けた
- C08: `UserAdminPage 403 and 401#ignores the 403 of a stale reload and shows the forbidden view for the latest one (U4 R-04)` [UI]
- C09: `UserAdminPage.test.tsx` のファイルの `afterEach`（すべての it の後に確かめる） [UI] — 2巡目 段3 で、一連の操作の後に確かめる1件（`UserAdminPage privacy, language and accessibility#keeps addresses, names and search text out of storage, the URL, the history and the console`）から移した
- C10: `UserAdminPage privacy, language and accessibility#shows every text in English on an English screen` [UI]
- C11〜C15: `UserAdminPage privacy, language and accessibility#has no accessibility violations when shown, loading, failed, empty and with a notice`（読み込み中・失敗・空・表示・知らせ） [UI] — 状態ごとに分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C04 は同じ決まり（403 `ACCESS_DENIED` は骨組みに渡す）を入口ごとに確かめ、C04 は C01 と同じ入力を骨組みの中で描いて S6 への置き換えまで確かめる。認可の失敗の確かめは決まりで要るため、消す候補ではなく「まとめる候補」（C01 は C04 に含まれる部分が大きい）。dsl の画面の 403 の確かめと同じ形。 → 残した（まとめない）: 認可の失敗の確かめのため中身を減らさない。C01〜C03 は1つの it の中の3つの入口、C04 は骨組みの中に描く別の準備で、形が違う。
- 重複候補: C06 と C07（401 で何も示さず閉じる）は同じ OU で、入口（確かめ・保存）が違う。認証の失敗の確かめのため「まとめる候補」。 → 残した（まとめない）: 認証の失敗の確かめ。1つの it の中の2つの入口で既に1本。
- 重複候補: C11〜C15 と C16〜C21 は、同じ画面の axe の確かめが 11 個。部品ごとに1つが決まりのため、まとめる候補。jsdom では色のコントラストを計算できず、テーマと文字の大きさの組の違いが axe の結果に出にくい（実際のブラウザの検査は E2E の側）。状態の違い（C11〜C15）は描く要素が違うため意味がある一方、C16〜C21 は1つの組に絞る候補。`project.md` の「すべての組で行う」の決まりは実際のブラウザの axe（E2E）のため、ここを絞っても決まりに反しない [要確認: 依頼者の判断]。 → 残した（まとめない）: C11〜C15 は1つの it の中、C16〜C21 は1つの it のループで、別の it に分かれていない。組を絞るのは axe の確かめを減らす案で、依頼者の判断の要確認のまま。 → 2巡目 段3 で C16〜C21 を消した（下）。
- 重複候補: C10（英語の画面）は画面の層の英語の確かめで、部品ごとの英語の確かめ（`UserSearchBox` C07・`UserTable` C06 の一部・`UserRowActions` C09・`ConfirmActionDialog` C16）を含む上位の確かめ。辞書の抜けは `registration` の C08 で拾えるため、部品ごとの辞書の引き当てだけの列はまとめる候補、この列は残す。 → 残した（まとめない）: 画面の層の英語の確かめはこの1件で、部品ごとの英語の列は別のファイル。 → 2巡目 段3 で、部品ごとの3列（`UserSearchBox` C07・`UserRowActions` C09・`ConfirmActionDialog` C16）を消した（各表の変換メモ）。この列は残した。
- 重複候補: C09 の個人の値の確かめは、`userAdminApi`（応答）の C01・`UserTable` の C09（余分な項目を出さない）とは対象が違う（保存・URL・履歴・コンソール）。重複ではない。
- まとめた（2巡目 段3）: C09 の確かめを、すべての流れ（検索・ページ送り・操作の失敗と成功・保存の失敗と成功）をもう一度操作する1件から、このファイルの `afterEach` へ移した。すべてのテストの後に、console の5つのメソッドが呼ばれていないこと、ブラウザの保存（localStorage・sessionStorage）に見本のメールアドレス・氏名・検索の文字が無いこと（元の1件の2つの値に、見本のメールアドレスのドメインを足した）、URL と履歴の長さが変わらないこと、骨組みの道が `/admin/users` のままであることを確かめる。元の1件が操作した流れは、同じファイルのほかのテスト（表 15〜18 と表 19 の C01〜C08・C10〜C15）が1つずつ操作しており、その各テストの後に同じ確かめが当たる。確かめは `expect.soft` にし、外れても共通の準備の後片付け（描画・保存・差し替えの戻し）が走るようにした。
- 設計との差（2巡目 段3）: security-design.md の 6節の確かめ方を「流れの再操作」から「ファイルの全テストの後に確かめる」へ変えた。確かめる中身（保存・URL・履歴・console）は同じで、確かめる時点がファイルのすべてのテストの後に広がった。
- 消した（2巡目 段3）: C16〜C21（テーマ2つ × 文字の大きさ3つの組ごとの axe）は、C14（見本の行を表示した状態の axe）に含まれる。画面のテストは `css: false` で `color-contrast` を止めており（`vitest.setup.ts`）、DOM はテーマと文字の大きさで変わらないため、同じ DOM に axe を6回かけていた。`<html>` のテーマと文字の大きさの属性の当て方は `DisplaySettingsProvider` のテスト（`docs/pcl/frontend/app.md`）、実際の色と文字の大きさの組は E2E（`frontend/e2e/120-user-admin-accessibility.e2e.ts`）が確かめる。上の要確認（組を絞るか）はこれで解いた。状態ごとの axe（C11〜C15）は残した。

