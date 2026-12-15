# 自分の権限の画面（mypermissions）のテストの PCL

`frontend/src/features/mypermissions/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.ts` | [UI] |
| `myPermissionsApi.test.ts` | [UI] |
| `useMyPermissions.test.tsx` | [UI] |
| `MyPermissionsPage.test.tsx` | [UI] |

パスは `frontend/src/features/mypermissions/` からの相対です。

## 表の目次

1. 自分の権限の画面の登録（`registration`）（3 列）
2. 自分の権限の API（`myPermissionsApi`）（11 列）
3. 自分の権限の状態と操作（`useMyPermissions`）（2 列）
4. 自分の権限の画面（`MyPermissionsPage`）（11 列）

## 重複候補の要約

- 全体で 4 枚の表・27 列。重複が疑われる列の組は 3 組。段3で消したものは無い（3組とも、不具合の再現のテストか、価値の違う重なりのため残した）。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - 消した列は無い。テストの件数は 20 のまま。まとめたテストは無い（同じファイルの中に、データだけが違う同じ形の it が無い）。
  - 補助の写しをまとめた（確かめは変えない）: `useMyPermissions.test.tsx` と `MyPermissionsPage.test.tsx` が同じ形で持っていた権限の木の節の組み立て（`item`）と作業ロール（`ROLE`）を、新しく作った `testing/fixtures.ts` の `permissionNodeOf`・`WORK_ROLE` にした。
  - 残した（まとめない）候補: 各表の変換メモの 3 か所（まとめた: 0 か所）。2 か所は不具合の再現のテスト（回帰）、1 か所は機能をまたぐ重なり。
- 目立つもの:
  - `useMyPermissions#keeps hasChildren on a schema node and turns it off on a table node` と `MyPermissionsPage#shows no expand button on a table node even when the API says it has children` は、同じ不具合（テーブルの節に開閉を出さない、Deployment Execution の S8）を状態の層と描画の層で確かめる。不具合の再現のテストのため、消す候補ではなく「まとめる候補」。 → 残した（まとめない）: 不具合の再現のテスト（回帰）で、別の層（状態と描画）の別のファイルにある。
  - 画面の表の C01（見出し・作業ロール・木）の確認事項の多くは、ほかの列の前提の確認と重なる（OU の多くを C02・C04 などが途中で確かめる）。C01 は「選ぶ前の案内」の唯一の根拠のため残す価値がある。

## 表

### 自分の権限の画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |
| IN | IN-1.1 | └ 登録の道の一覧 | ◯ |  |  |
| IN | IN-1.2 | └ 認証・表示の設定・自分の権限の登録から利用者のメニューを組む（ログイン済み・管理者でない） |  | ◯ |  |
| IN | IN-1.3 | └ 登録の文言（ja・en）と認証・表示の設定の登録を合わせた検査 |  |  | ◯ |
| OU | OU-1 | **[道]** |  |  |  |
| OU | OU-1.1 | └ 道は1つ（`/me/permissions`）で、ログイン済みの利用者向け・シェルの中に置く | ◯ |  |  |
| OU | OU-1.2 | └ 画面は遅延読み込み | ◯ |  |  |
| OU | OU-1.3 | └ サイドバーの項目は登録しない | ◯ |  |  |
| OU | OU-2 | **[利用者のメニュー]** |  |  |  |
| OU | OU-2.1 | └ 自分の権限の項目が先頭（id・文言のキー・道・順の値） |  | ◯ |  |
| OU | OU-2.2 | └ 最後はログアウトの項目 |  | ◯ |  |
| OU | OU-3 | **[文言]** |  |  |  |
| OU | OU-3.1 | └ シェルの登録の検査が例外を出さない |  |  | ◯ |
| OU | OU-3.2 | └ ja と en のキーの組が一致し、すべて `mypermissions.` で始まる |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `mypermissions registration#registers /me/permissions as a lazy screen for logged-in users inside the shell` [UI]
- C02: `mypermissions registration#puts the user menu item before the preferences and the logout` [UI]
- C03: `mypermissions registration#passes the checks of the shell with every message in both languages` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。同じ形の登録のテストは他の機能（tables・groupadmin など）にもあり、機能をまたいで `describe.each` にまとめる余地はある（文言のキーの一致と接頭辞の確かめ）。 → 残した（まとめない）: 機能をまたぐ重なりで、同じファイルの同じ形のテストではない（機能をまたいではまとめない）。

### 自分の権限の API（`myPermissionsApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマ・テーブル・カラムの3段を読む（名前に `/`・`?`・`&`・`=` を含む） | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[200 の応答の本文]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 知らない項目（作業ロール・節・最上位）を含む正しい本文 |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 作業ロールが null・表示名が null |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | **[壊れた本文]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.1 | └ 表示名が文字列でない（言語ごとの組） |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3.2 | └ 主権限が知らない値 |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3.3 | └ メニューの印が真偽でない |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3.4 | └ 作業ロールの id が数でない |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3.5 | └ 節の一覧が無い |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3.6 | └ 本文が null |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[失敗の応答]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 400（`VALIDATION_FAILED`） |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[道の組み立て]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `myPermissionsPath('schemas')` |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[要求の道]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 3段の道と、名前を URL の符号にした問い合わせ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 道の組み立ての値がスキーマの道と一致 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[読んだ結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 知っている項目だけを写す |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 作業ロールは null のまま、表示名は空の文字 |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ `parseMyPermissions` が undefined |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-2.4 | └ 読み込みが通信の失敗（`kind: 'network'`）で失敗 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-2.5 | └ 応答の失敗（`kind: 'response'`・状態 400）で失敗 |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `myPermissionsApi#reads the three levels with the names in the query`（3段の道） [UI]
- C02: `myPermissionsApi#copies a string display name and only the known fields` [UI]
- C03: `myPermissionsApi#accepts a null work role and a null display name` [UI]
- C04〜C09: `myPermissionsApi#treats broken bodies as network failures`（ループの本文ごと。表示名の組・主権限の値・メニューの印・作業ロールの id・一覧の欠け・null の順） [UI] — ループの要素ごとに列を分けた
- C10: `myPermissionsApi#passes a failed response as the API error` [UI]
- C11: `myPermissionsApi#reads the three levels with the names in the query`（最後の `myPermissionsPath` の確かめ） [UI] — 同じメソッドの独立した確かめを分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C04〜C09 は壊れ方ごとに別の検査の分岐を通るため重複ではない。
- C10 の「応答の失敗をそのまま渡す」は共通の API の部品（`shared/api-client`）の振る舞いで、`apiClient.test.ts` の失敗の応答の列と同じ組（共通の部品の側を参照。`docs/pcl/frontend/shared.md`）。機能の API の包みが共通の部品を通すことの確かめとして残す価値はある。

### 自分の権限の状態と操作（`useMyPermissions`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[前提]** |  |  |
| IN | IN-1.1 | └ API はスキーマ・テーブルの節をともに子ありとして返す | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |
| IN | IN-2.1 | └ スキーマの節の子を読む | ◯ |  |
| IN | IN-2.2 | └ テーブルの節の子を読む |  | ◯ |
| OU | OU-1 | **[節]** |  |  |
| OU | OU-1.1 | └ 最上位はスキーマの節で、子ありのまま | ◯ |  |
| OU | OU-1.2 | └ テーブルの節は子なしに変える（id はスキーマとテーブルの組） | ◯ |  |
| OU | OU-1.3 | └ テーブルの節の子は空 |  | ◯ |
| OU | OU-2 | **[要求]** |  |  |
| OU | OU-2.1 | └ テーブルの一覧をスキーマ名で1回だけ読む | ◯ |  |
| OU | OU-2.2 | └ テーブルの一覧の要求を出さない |  | ◯ |

#### 2. 列とテストの対応表
- C01: `useMyPermissions#keeps hasChildren on a schema node and turns it off on a table node` [UI]
- C02: `useMyPermissions#does not send a request when asked for the children of a table node` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の OU-1.2 は、画面の表の C03（テーブルの節に開閉を出さない）と同じ不具合の再現（層は状態と描画）。不具合の再現のテストのため「まとめる候補」にとどめる。 → 残した（まとめない）: 不具合の再現のテスト（回帰）で、別の層（状態と描画）の別のファイルにある。
- カラムの一覧（`listMyColumns`）を読む経路は、この表では確かめていない（画面の表の C02 で確かめる）。

### 自分の権限の画面（`MyPermissionsPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み込みの結果]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作業ロールありでスキーマ1つ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 作業ロールが null |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 作業ロールありで対象が空 |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 1回目の読み込みが失敗し、2回目は成功 |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 何もしない | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ スキーマを開き、テーブルを選ぶ |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.3 | └ スキーマを開くだけ（テーブルの節は API で子あり） |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ スキーマを選ぶ |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.5 | └ 「もう一度」を押す |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 選んだ後に作業ロールを切り替える |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 表示の言語を英語に替える |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[画面の幅]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 768px 未満（`matchMedia` が真） |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[見出しと案内]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出し（日本語）と今の作業ロールの名前を出す | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 木にスキーマの節を出す | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 「左の木から対象を選んでください。」の案内 | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 作業ロールが無い旨（すべて NONE・不可） |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 対象が無い旨 |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 英語の見出し |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[選んだ対象の権限]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ テーブルの値は4つ（主権限の説明・作成・削除・業務メニューに出るか） |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ カラムの表に名前と主権限の説明 |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ スキーマの値は3つ（業務メニューの列なし） |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 作業ロールの切り替えで選んだ対象の表が消える |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[木の開閉]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 開閉のボタンはスキーマの節の1つだけで、テーブルの節に無い |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ テーブルの一覧をスキーマ名で、カラムの一覧をスキーマとテーブルで1回ずつ読む |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ スキーマの一覧を最初から読み直す（2回目） |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-5 | **[配置とフォーカス]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 縦に積む配置のクラスが付く |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.2 | └ 選んだ後に「選んだ対象の権限」の見出しへフォーカスが移る |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-6 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 木を開いてカラムの表を出した状態で axe の違反なし |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `MyPermissionsPage#shows the heading, the current work role and the schemas in the tree` [UI]
- C02: `MyPermissionsPage#opens a schema, selects a table and shows its values and the column table with text` [UI]
- C03: `MyPermissionsPage#shows no expand button on a table node even when the API says it has children` [UI]（不具合の再現）
- C04: `MyPermissionsPage#shows the schema values without the business menu column` [UI]
- C05: `MyPermissionsPage#tells when there is no work role and when there is nothing to show`（作業ロールが null） [UI]
- C06: 同上（対象が空） [UI] — 1つのメソッドの独立した2つの描画を分けた
- C07: `MyPermissionsPage#shows a load error and reads again with Try again` [UI] — 失敗から再読み込みまでの一連の流れを1列にした
- C08: `MyPermissionsPage#reads again from the top and drops the selection after a work role switch` [UI] — 一連の流れを1列にした
- C09: `MyPermissionsPage#reads again from the top when the display language changes` [UI]
- C10: `MyPermissionsPage#stacks vertically below 768px and moves the focus to the values after a selection` [UI]
- C11: `MyPermissionsPage#has no accessibility violations with the tree open and the column table shown` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と `useMyPermissions` の表の C01（OU-1.2）は同じ不具合を別の層で確かめる。描画の側は「押すと自分自身を子に持って止まらない」ことの元を直接見るため価値がある。不具合の再現のテストのため「まとめる候補」。 → 残した（まとめない）: 不具合の再現のテスト（回帰）で、別の層（状態と描画）の別のファイルにある。
- 重複候補: C08 と C09 は「読み直す」（OU-4.2）を共有するが、きっかけ（作業ロール・言語）が違うため重複ではない。
- C07 は読み込みの失敗の表示そのもの（文言）を確かめず、「もう一度」のボタンがあることだけで失敗の状態を読み取っている。[要確認: 失敗の文言の確かめが要るか]
- C11 はアクセシビリティの検査で、決まりで必要なテストのため消す候補にしない。
