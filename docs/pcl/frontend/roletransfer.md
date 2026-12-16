# 権限の受け渡しの画面（roletransfer）のテストの PCL

`frontend/src/features/roletransfer/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包み・状態のテストも、画面の側のテストとして `[UI]` にします）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `transferLimits.test.ts` | [UI] |
| `safeFileName.test.ts` | [UI] |
| `changePaging.test.ts` | [UI]・[Prop] |
| `reasonMessage.test.ts` | [UI]・[Prop] |
| `failureMessage.test.ts` | [UI] |
| `api/roleTransferApi.test.ts` | [UI] |
| `useRoleTransfer.test.tsx` | [UI] |
| `TransferFilePicker.test.tsx` | [UI] |
| `TransferCheckTable.test.tsx` | [UI] |
| `TransferErrorList.test.tsx` | [UI] |
| `ApplyConfirmDialog.test.tsx` | [UI] |
| `RoleTransferPage.test.tsx` | [UI] |
| `RoleTransferForbidden.test.tsx` | [UI] |

パスは `frontend/src/features/roletransfer/` からの相対です。`testing/fixtures.tsx` はテストの部品のため表にしません。

## 表の目次

1. 権限の受け渡しの登録（`registration`）（8 列）
2. ファイルの上限（`transferLimits`）（4 列）
3. 書き出しの保存の名前（`safeFileName`）（11 列）
4. 変わる点のページ送り（`changePaging`）（9 列）
5. 誤りの理由の文言の鍵（`reasonMessage`）（8 列）
6. 失敗の文言の鍵（`failureMessage`）（12 列）
7. 権限の受け渡しの API（`roleTransferApi`）（15 列）
8. 権限の受け渡しの状態と操作（`useRoleTransfer`）（16 列）
9. ファイルの選択（`TransferFilePicker`）（5 列）
10. 確かめの結果の表（`TransferCheckTable`）（5 列）
11. 誤りの一覧（`TransferErrorList`）（5 列）
12. 適用の確かめ（`ApplyConfirmDialog`）（4 列）
13. 権限の受け渡しの画面（`RoleTransferPage`）（17 列。`RoleTransferForbidden.test.tsx` の列を含む）

## 重複候補の要約

- 全体で 13 枚の表・119 列（重複を消す前は 120 列）。重複が疑われる列の組は 14 組（ほとんどが、純粋な関数・状態・画面の層をまたいで同じ条件を確かめる組）。段3で消したのは `failureMessage` の C04（同じ層で C09 に含まれる）の1列。状態（`useRoleTransfer`）と画面（`RoleTransferPage`）の層をまたぐ組は、状態の層が段階や内部の値（`fileInfo`・`confirmOpen` など）を直に確かめ、上限を超えたファイルでは画面で押せない確かめの操作を状態の側だけが呼んで守りを確かめるなど、確かめる道が違うため残した。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - まとめた: テストの条件のまとめは無し。テストのファイルの中の失敗の値の組み立ての写し（`failureMessage.test.ts` の `responseError`、`api/roleTransferApi.test.ts` の `invalid` の中身）を、既にある共通の補助 `src/shared/testing/apiResponses.ts` の `apiError` に置き換えた（列とケースの数は変えない）。
  - 残した（まとめない）: 各表の変換メモの 11 か所。多くは、別の層（純粋な関数・状態・部品と画面）の表との重なり、権限ごとの 403 の確かめ、機能をまたぐまとめ、ケースの数が変わる・減る案。
  - 辞書を引くだけの英語の確かめと、axe を別の it で何度も呼ぶものは、同じファイルの中に並んでいなかった（英語の確かめは `RoleTransferForbidden` の1件、axe はどのファイルも1件）。
- 目立つもの:
  - 上限の境界（5,242,880 バイトは通し、1 バイト超えは送らない）を `transferLimits#sends a file of exactly the limit ...`・`useRoleTransfer#accepts a file of exactly 5,242,880 bytes ...`・`RoleTransferPage#refuses a file over the limit without sending it` の3層で確かめる。1 バイト超えで送らない組は、状態の層と画面の層で IN・OU が同じ。
  - STALE の扱い（ファイルの選択を残し、結果を消す）を `useRoleTransfer#keeps the file selection on STALE ...` と `RoleTransferPage#keeps the file selection on STALE ...` が同じ組で確かめる。画面は文言と押せるボタンを足すだけ。
  - 誤りの一覧の警告にフォーカスが移ることを `TransferErrorList#focuses the count alert when shown` と `RoleTransferPage#shows the error list with focus on ROLE_TRANSFER_INVALID` が確かめる。
  - 適用をやめると送らないことを `ApplyConfirmDialog#sends nothing when cancelled, ...` と `RoleTransferPage#sends nothing when the apply is cancelled, ...` が確かめる。
  - 書き出しの名前の `../` を退けることを `safeFileName#falls back to roles.yaml for path separators ...` と `roleTransferApi export#uses the safe file name ...` の2つ目の応答が確かめる。

## 表

### 権限の受け渡しの登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 登録の道の一覧と、認証・グループの管理と合わせたシェルの検査 | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ `/admin/role-transfer` の道の判定（`decideRoute`） |   | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.3 | └ サイドバーの項目 |   |   |   |   | ◯ | ◯ | ◯ |   |
| IN | IN-1.4 | └ 登録のすべての文言（ja・en） |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[ログインの状態]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 管理者 |   | ◯ |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ 管理者でない利用者 |   |   | ◯ |   |   | ◯ |   |   |
| IN | IN-2.3 | └ 未ログイン |   |   |   | ◯ |   |   | ◯ |   |
| OU | OU-1 | **[道]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 機能の id は `roletransfer`、道は1つ、シェルの中・管理者向け・遅延読み込み | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ シェルの登録の検査が例外を出さない | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 画面を描く（`SCREEN`） |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ 権限なし（`ADMIN_FORBIDDEN`） |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.5 | └ ログインへ（`REDIRECT_TO_LOGIN`） |   |   |   | ◯ |   |   |   |   |
| OU | OU-2 | **[サイドバー]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 項目の id・文言のキー・道・順の値（260）・管理者向け・管理の区分 |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ グループの管理の後に並ぶ |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.3 | └ 項目を出さない |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-3 | **[文言]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ ja と en のキーの組が一致し、すべて `roletransfer.` で始まり、空でない |   |   |   |   |   |   |   | ◯ |
| OU | OU-3.2 | └ サイドバーの名前が ja・en で決めた値 |   |   |   |   |   |   |   | ◯ |
| OU | OU-3.3 | └ 差し込みの名前（`{{…}}`）の組が ja と en で同じ |   |   |   |   |   |   |   | ◯ |
| OU | OU-3.4 | └ 文言にタグ（`<` と英字など）を含まない |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `roletransfer registration#registers one lazy ADMIN route in the shell` [UI]
- C02〜C04: `roletransfer registration#decides %s by the login state`（`/admin/role-transfer`）[UI] — 1つのメソッドで3つのログインの状態を確かめるため、状態ごとに列を分けた
- C05〜C07: `roletransfer registration#shows the sidebar item "権限の受け渡し" (260) only to an administrator, after the groups` [UI] — ログインの状態ごとに列を分けた
- C08: `roletransfer registration#has every message in Japanese and English with the same placeholders and no markup` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 機能の中では無し。道の判定（C02〜C04）・サイドバー（C05〜C07）・文言の検査は、roleadmin・groupadmin の登録のテストと同じ形で、機能をまたいで `describe.each` にまとめる余地がある（`docs/pcl/frontend/roleadmin.md` の「groupadmin との対応」も参照）。 → 残した（まとめない）: 機能をまたぐまとめ（roleadmin・groupadmin の登録のテスト）は、同じファイルの中のまとめではなく、ほかの担当の受け持ちにかかる。
- 決まりで必要な権限ごとの判定（管理者・管理者でない・未ログイン）に当たるため、まとめても3つの状態は残す。

### ファイルの上限（`transferLimits`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |   |   |   |   |
| IN | IN-1.1 | └ 上限の定数 | ◯ |   |   |   |
| IN | IN-2 | **[大きさ（バイト）]** |   |   |   |   |
| IN | IN-2.1 | └ 上限ちょうど（5,242,880） |   | ◯ |   |   |
| IN | IN-2.2 | └ 上限より 1 多い |   |   | ◯ |   |
| IN | IN-2.3 | └ 0 |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |
| OU | OU-1.1 | └ 上限は契約の値 5,242,880 バイト（5 MiB） | ◯ |   |   |   |
| OU | OU-1.2 | └ 上限の内（true） |   | ◯ |   | ◯ |
| OU | OU-1.3 | └ 上限の外（false） |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01: `transferLimits#uses the contract value of 5,242,880 bytes (5 MiB)` [UI]
- C02〜C04: `transferLimits#sends a file of exactly the limit and stops one byte over the limit` [UI] — 大きさごとに列を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C03 の境界は、`useRoleTransfer` の C01・C02 と `RoleTransferPage` の C10 でも確かめる（下の表を参照）。純粋な関数の層は境界の値、状態と画面の層は「送らない」ことの確かめで、価値は別。
- 抜け漏れ: サーバーの側の上限と同じ値であることは、コメントにあるとおり人の手でそろえる決まりで、テストでは結ばれていない。

### 書き出しの保存の名前（`safeFileName`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[Content-Disposition]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | **[安全な名前]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1.1 | └ 引用符つきの `.yaml` | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1.2 | └ 引用符なしの `.yml`（英数字・`-`・`_`） |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | **[道の区切り]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.1 | └ 親のディレクトリ（`../`） |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2.2 | └ `/` を含む |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2.3 | └ `\` を含む |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | **[そのほかの安全でない名前]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3.1 | └ 制御文字を含む |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.3.2 | └ 空の名前 |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.3.3 | └ yaml・yml 以外の拡張子 |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.3.4 | └ 拡張子だけ（`.yaml`） |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.4 | **[名前が無い]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4.1 | └ ヘッダーが無い（null） |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.4.2 | └ `attachment` だけ |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 渡された名前をそのまま使う | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 既定の名前（`roles.yaml`）に戻す |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `safeFileName#uses a safe yaml name from the Content-Disposition` [UI]
- C03〜C05: `safeFileName#falls back to roles.yaml for path separators and parent directories` [UI]
- C06〜C09: `safeFileName#falls back to roles.yaml for control characters, an empty name and other extensions` [UI]
- C10・C11: `safeFileName#falls back to roles.yaml when there is no header or no file name` [UI]
- どのメソッドも独立した入力を並べているため、入力ごとに列を分けた。

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C03 は `roleTransferApi` の C01・C02（書き出しの応答の名前）と同じ入力の形。API の層はヘッダーを読む配線の確かめを足すため、価値は別（「まとめる候補」までにとどまらない）。 → 残した（まとめない）: 別の層（API の包み）の表との重なり。
- C03〜C11 は OU が同じで、`it.each` の表にまとめられる（列は減らない）。 → 残した（まとめない）: 3つの it に入力を2〜4件ずつ並べた短い形で、ケースの数を変えずに it.each の3行にすると、入力の配列の分だけ行が増えて長くなる（試すと 17 行が 25 行になった）。

### 変わる点のページ送り（`changePaging`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[件数を数える（`changePageCount`）]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 0 件 | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 100 件（1ページちょうど） |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 101 件 |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2 | **[範囲を求める（`changePageRange`）]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 250 件の 2 ページ目（途中のページ） |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.2 | └ 250 件の 3 ページ目（最後の半端なページ） |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.3 | └ 0 件の 1 ページ目 |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.4 | └ 5 件の 0 ページ目（範囲より前） |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.5 | └ 150 件の 9 ページ目（範囲より後） |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[性質ベース]** |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 0〜5000 件の任意の件数で、すべてのページをたどる |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[ページの数]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 1ページの大きさは 100 | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 0 | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 1 |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 2 |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[範囲]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 開始・終わりが 100 件ずつの位置 |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.2 | └ 終わりは全体の件数で止まる |   |   |   |   | ◯ |   |   | ◯ |   |
| OU | OU-2.3 | └ 空の範囲（ページ 0・ページの数 0） |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.4 | └ 範囲の外のページを範囲の中（最初・最後）へ寄せる |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-2.5 | └ 重ならず抜けなく、各ページは 1〜100 件、最後は全体の件数で終わる |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `changePaging#divides the changes by 100` [UI] — 入力ごとに列を分けた（C01 は定数の確かめを含む）
- C06〜C08: `changePaging#gives an empty range for no changes and moves a page outside the range into it` [UI]
- C09: `changePaging#covers all the changes without overlap (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C05 の組は C09 の性質に含まれる（範囲の性質）。性質ベースのテストは決まりで入れるものため残し、例のテストは境界（C02・C03・C06〜C08）に絞る余地がある。 → 残した（まとめない）: 性質ベースのテストの例の列。絞るのは列を消す案で、段4の対象外。
- 重複候補: 150 件の2ページ目（C08 の近く）は、`TransferCheckTable` の C03（150 件を 100 件と 50 件で見せる）で画面の層からも確かめる。画面の層はボタンの押せなさも確かめるため、価値は別。

### 誤りの理由の文言の鍵（`reasonMessage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 理由の一覧の定数 | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ サーバーの 13 個の理由すべて |   | ◯ |   |   |   |   |   |   |
| IN | IN-2 | **[知らない値]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 一覧に無い文字列 |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.2 | └ 空の文字列 |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.3 | └ undefined |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.4 | └ 数 |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.5 | └ オブジェクトの持つ名前（`toString`） |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[性質ベース]** |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 任意の文字列（binary） |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 理由は 13 個 | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 鍵は `roletransfer.reason.<理由>` で、ja・en の文言がある |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 汎用の鍵の ja・en の文言がある |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ 汎用の鍵を返す |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-1.5 | └ 例外を出さず、汎用の鍵か一覧にある理由の鍵を返す |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `reasonMessage#has the 13 reasons of the server` [UI]
- C02: `reasonMessage#maps every reason to a message that exists in Japanese and English` [UI]
- C03〜C07: `reasonMessage#uses the general message for unknown values and values that are not strings` [UI] — 入力ごとに列を分けた
- C08: `reasonMessage#never throws and gives a known key for any string (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C04 は C08 の性質に含まれる。C05〜C07 は文字列でない値・プロトタイプの名前で、性質ベースのテストでは出ない入力のため残す価値がある。
- 理由の文言が画面に出ることは `TransferErrorList` の C02 と `RoleTransferPage` の C17（英語）で確かめる。

### 失敗の文言の鍵（`failureMessage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答の code]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 409 `ROLE_TRANSFER_STALE` | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 409 `DSL_NOT_APPLIED` |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 409 `ROLE_NO_CHANGE` |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 409 `ROLE_BUSY` |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.5 | └ 400 `ROLE_TRANSFER_INVALID` |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 413 `PAYLOAD_TOO_LARGE` |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ 413（code なし） |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.8 | └ 415 `UNSUPPORTED_MEDIA_TYPE` |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.9 | └ 409 で知らない code（他の機能の `GROUP_BUSY`） |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.10 | └ 500（code なし） |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2 | **[応答のほかの項目]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ detail・title に目印の文字 |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3 | **[応答でない]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 通信の誤り |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.2 | └ null |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[文言の鍵]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ `roletransfer.stale` | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ `roletransfer.noDsl` |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ `roletransfer.noChange` |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ `roletransfer.busy`（detail・title で変わらない） |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.5 | └ `roletransfer.invalid.summary` |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ `roletransfer.file.tooLarge` |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-1.7 | └ 汎用の鍵 |   |   |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C06（C04 を除く）: `roletransfer failureMessage#chooses the message by the code` [UI] — code ごとに列を分けた。`ROLE_BUSY` の確かめ（元の C04）は段3で消した
- C07・C08: `roletransfer failureMessage#uses the too-large message for 413 without a code and the general message for 415` [UI]
- C09: `roletransfer failureMessage#does not change the message by the detail or the title of the server` [UI]
- C10〜C13: `roletransfer failureMessage#uses the general message for unknown codes, responses without a code and network errors` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`ROLE_BUSY`。残す側は C09）。`failureMessageKey` は problem の detail・title を読まず、C09 が同じ `ROLE_BUSY` の分岐を通って同じ鍵を確かめる。
- 重複候補: C01・C02・C04（段3で消した。今は C09）・C07・C08 は `useRoleTransfer`・`RoleTransferPage` の列で同じ code を状態・文言として確かめる。鍵を選ぶ層と、文言を出す層で価値は別。
- 文言の鍵の表（code ごとの写し）は roleadmin の `failureMessage` と形が同じで、機能をまたいで `describe.each` にまとめる余地がある。 → 残した（まとめない）: 関数は機能ごとで、機能をまたぐまとめはほかの担当（roleadmin）の受け持ちにかかる。

### 権限の受け渡しの API（`roleTransferApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[書き出し（GET export）の応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 安全な名前・上限超えのヘッダーが `true` | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 親のディレクトリを含む名前・上限超えのヘッダーなし |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 名前なし・上限超えのヘッダーが `false` |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 名前なし・上限超えのヘッダーが `TRUE`（大文字） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[確かめ（POST check）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 正しい本文（知らない項目を含む） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ ロールの変わり方が知らない値 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 変わる点の理由が知らない値 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 指紋が文字列でない |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3 | **[適用（POST apply）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 正しい本文（知らない項目を含む） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 作成の件数が数でない |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4 | **[誤りの一覧（`transferErrors`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 400 の問題の `errors`（行・列・道に null を含み、ほかの項目あり） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-4.2 | └ `errors` が無い |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4.3 | └ `errors` の要素が壊れている |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.4 | └ 通信の誤り |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4.5 | └ undefined |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[要求]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 書き出しの道へ GET | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 確かめの道へ POST・本文は YAML の文字のまま・`application/yaml`・指紋のヘッダーなし |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 適用の道へ POST・同じ本文・`application/yaml`・指紋のヘッダー |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[書き出しの結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 名前は応答の名前 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 名前は既定の `roles.yaml` |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 上限超えは true（中身も返す） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 上限超えは false |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[確かめ・適用の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 決めた項目だけを写す（知らない項目を落とす） |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 形が違えば通信の誤りとして退ける |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |
| OU | OU-4 | **[誤りの一覧]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 理由・行・列・道だけを写し、null を保つ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-4.2 | └ 空の一覧 |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `roleTransferApi export#uses the safe file name and reports the limit header only when it is true` [UI] — 4つの応答を順に返す。応答ごとに独立した入力のため列を分けた
- C05: `roleTransferApi check and apply#sends the YAML text as application/yaml and maps the check result` [UI]
- C06: `roleTransferApi check and apply#sends the same text and the fingerprint header when applying` [UI]
- C07〜C10: `roleTransferApi check and apply#rejects wrong shapes of the check and the result as a network error` [UI] — 応答ごとに列を分けた
- C11: `roleTransferApi error list#reads the errors with nullable line, column and path and drops other fields` [UI]
- C12〜C15: `roleTransferApi error list#gives an empty list for a missing or broken list` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 は `safeFileName` の C03 と同じ入力の形（`../`）。API の層はヘッダーを読む配線を足して確かめるため、価値は別。
- C03 と C04 は IN が違う（`false` と大文字の `TRUE`）が OU は同じ。大文字を退けることの確かめのため両方を残す価値がある。
- 抜け漏れ: 書き出し・確かめ・適用の 4xx の応答の変換は、この表では確かめていない（共通の ApiClient のテストに任せていると見られる）。[要確認: `shared/api-client` の側で覆われているか]

### 権限の受け渡しの状態と操作（`useRoleTransfer`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ファイルの選択]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 上限ちょうど | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 上限より 1 バイト多い（その後に確かめを押す） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 確かめの答えを待つ間に別のファイルを選び直す |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[確かめの結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 変わる点あり（指紋あり） |   |   | ◯ |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.2 | └ 変わる点なし（ロールが空） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 400 `ROLE_TRANSFER_INVALID`（誤りの一覧あり） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 413（code なし） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.5 | └ 403 `ACCESS_DENIED` |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.6 | └ 答えを待つ間に画面を離れる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[適用の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 成功（その後にもう一度適用を押す） |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 409 `ROLE_TRANSFER_STALE` |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 409 `ROLE_BUSY` の後に成功 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-4 | **[書き出し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 403 `ACCESS_DENIED` |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4.2 | └ 成功・上限超えの印あり |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.3 | └ 成功・上限超えの印なし（2回目） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-5 | **[変わる点なしの判定（`hasNoChange`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ ロールが空 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.2 | └ 置き換えで足す・変わる・消えるが 0 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.3 | └ 作成のロール（件数は 0） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1 | **[段階（phase）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ ファイルを選んだ（`fileSelected`） | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 大きすぎる（`fileTooLarge`）、選んだファイルの名前と大きさを持つ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 確かめ済み（`checked`） |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ 変わる点なし（`noChange`） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 古い（`stale`） |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 誤りあり（`invalid`）、誤りの一覧を持つ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.7 | └ 退けられた（`rejected`）、上限の値を入れた警告 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.8 | └ 始め（`idle`）に戻る |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[送るもの]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 確かめを送らない |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 確かめに選んだ本文を送る |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 適用に確かめた本文と指紋を送る |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.4 | └ 適用は1回だけ（結果を忘れた後は送らない） |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[結果・選択の保ち方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 確かめの結果・ファイルを忘れ、成功の知らせ（作成・置き換えの件数） |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 古い答えを捨て、適用の確かめを開けない |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ 適用の確かめを開けない |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3.4 | └ 結果を消し、ファイルの選択を残し、古い旨の知らせ、確かめを閉じる |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.5 | └ 結果を残し、重なりの知らせ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-4 | **[判定]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 変わる点なし（true） |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.2 | └ 変わる点あり（false） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-5 | **[403]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 要求の道（確かめ・書き出し）を添えて渡し、自分の知らせは出さない |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-6 | **[書き出しの保存]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ 応答の名前で保存（リンクを1回押す）、URL をすぐ捨てる、上限超えの印を立てる |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-6.2 | └ 上限超えの印を下ろし、リンクを残さない |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-7 | **[画面を離れた後]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-7.1 | └ console.error を出さない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `useRoleTransfer#accepts a file of exactly 5,242,880 bytes and refuses 5,242,881 bytes without sending` [UI] — 大きさごとに列を分けた
- C03: `useRoleTransfer#sends the checked text with the fingerprint when applying, then forgets them` [UI] — 選ぶ・確かめる・適用・2回目の適用の一連を1列にした
- C04: `useRoleTransfer#forgets the text and fingerprint when another file is chosen, including a check in flight` [UI]
- C05〜C08: `useRoleTransfer#detects no change and keeps apply closed` [UI] — `hasNoChange` の3つの入力（C05〜C07）と、状態の流れ（C08）に列を分けた
- C09: `useRoleTransfer#keeps the file selection on STALE and clears the result` [UI]
- C10: `useRoleTransfer#keeps the result on ROLE_BUSY while applying, so it can be applied again` [UI]
- C11・C12: `useRoleTransfer#shows the error list on ROLE_TRANSFER_INVALID and the size message on 413 without a code` [UI] — 応答ごとに列を分けた
- C13: `useRoleTransfer#passes a 403 with the request path and shows no message of its own` [UI]
- C14・C15: `useRoleTransfer#saves the exported file under its name, revokes the URL at once and reports the import limit` [UI] — 応答ごとに列を分けた
- C16: `useRoleTransfer#ignores answers after leaving the screen` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と `RoleTransferPage` の C10 は、IN（1 バイト超え）と OU（確かめを送らない）が同じ。画面の層は警告の表示とボタンの押せなさを足すため、どちらかに寄せるなら画面の層を残す。 → 残した（まとめない）: 別の層（純粋な関数・状態・部品と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C09 と `RoleTransferPage` の C05 は同じ組（STALE で結果を消し、選択を残す）。
- 重複候補: C08 と `RoleTransferPage` の C03 は同じ組（変わる点なしで適用できない）。
- 重複候補: C03 と `RoleTransferPage` の C04 は、確かめた本文と指紋を適用で送り、結果を忘れることを共有する。C03 は2回目の適用を送らないこと、C04 はやめると送らないことを足す。
- 重複候補: C13 と `RoleTransferPage` の C13・C14（403 の表）は、確かめ・書き出しの 403 を道を添えて渡す組を共有する。権限ごとの 403 の確かめのため「まとめる候補」。 → 残した（まとめない）: 権限ごとの 403 の確かめのため中身を減らさない。状態と画面の別の層の確かめ。
- C13 は `APPLY_PATH` の値も確かめるが、適用の 403 は流していない（適用の 403 は `RoleTransferPage` の C15 が受け持つ）。

### ファイルの選択（`TransferFilePicker`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[props]** |   |   |   |   |   |
| IN | IN-1.1 | └ ファイル未選択・使える | ◯ |   |   |   |   |
| IN | IN-1.2 | └ 選んだファイル（名前にタグの形の文字を含む） |   | ◯ |   |   |   |
| IN | IN-1.3 | └ 大きすぎる（上限より 1 バイト多い） |   |   | ◯ |   | ◯ |
| IN | IN-1.4 | └ 使えない（disabled） |   |   |   | ◯ |   |
| IN | IN-2 | **[操作]** |   |   |   |   |   |
| IN | IN-2.1 | └ ファイルを選ぶ | ◯ |   |   |   |   |
| IN | IN-2.2 | └ 描いただけ |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[入力の欄]** |   |   |   |   |   |
| OU | OU-1.1 | └ 見える名前で結ばれ、受ける拡張子は `.yaml`・`.yml`、未選択の説明が付く | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 選んだファイルを渡す | ◯ |   |   |   |   |
| OU | OU-1.3 | └ 使えない |   |   |   | ◯ |   |
| OU | OU-2 | **[文字]** |   |   |   |   |   |
| OU | OU-2.1 | └ 名前と大きさを文字のまま出す（タグとして解かない） |   | ◯ |   |   |   |
| OU | OU-2.2 | └ 上限（定数の 5 MiB）を入れた大きすぎる旨の警告 |   |   | ◯ |   |   |
| OU | OU-3 | **[アクセシビリティ]** |   |   |   |   |   |
| OU | OU-3.1 | └ 大きすぎる旨の警告を出した状態で axe の違反が無い |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `TransferFilePicker#labels the file input and passes the chosen file` [UI]
- C02: `TransferFilePicker#shows the chosen name and size as text` [UI]
- C03: `TransferFilePicker#shows the too-large message with the limit from the constant` [UI]
- C04: `TransferFilePicker#cannot be used while disabled` [UI]
- C05: `TransferFilePicker#has no accessibility violations with the too-large message` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 は `RoleTransferPage` の C10（大きすぎる旨を出す）と重なる。画面の層は送らないことを足すため、価値は別。

### 確かめの結果の表（`TransferCheckTable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめの結果]** |   |   |   |   |   |
| IN | IN-1.1 | └ 既定の見本（置き換えと作成の2ロール、変わる点2件） | ◯ | ◯ |   |   | ◯ |
| IN | IN-1.2 | └ 1ロールで変わる点 150 件（先頭は今の DSL に無い） |   |   | ◯ |   |   |
| IN | IN-1.3 | └ ロールの名前が script のタグの形・消える 4 件・ファイルに無いロール2つ |   |   |   | ◯ |   |
| IN | IN-2 | **[操作]** |   |   |   |   |   |
| IN | IN-2.1 | └ 描いただけ | ◯ |   |   | ◯ |   |
| IN | IN-2.2 | └ 行を開いて閉じる |   | ◯ |   |   |   |
| IN | IN-2.3 | └ 行を開いて「次へ」 |   |   | ◯ |   |   |
| IN | IN-2.4 | └ 行を開く |   |   |   |   | ◯ |
| OU | OU-1 | **[表]** |   |   |   |   |   |
| OU | OU-1.1 | └ 名前つきの表と列の見出し（ロール・変わり方・足す・変わる・消える・今の DSL に無い） | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 変わり方の文言（置き換える・作る） | ◯ |   |   |   |   |
| OU | OU-2 | **[行の開閉]** |   |   |   |   |   |
| OU | OU-2.1 | └ 開閉のボタンは名前つきで aria-expanded を持ち、aria-controls が変わる点の表を指す |   | ◯ |   |   |   |
| OU | OU-2.2 | └ 変わる点の行に対象・前後の権限・ファイルに無い旨を出す |   | ◯ |   |   |   |
| OU | OU-2.3 | └ 閉じると変わる点の表が消える |   | ◯ |   |   |   |
| OU | OU-3 | **[ページ送り]** |   |   |   |   |   |
| OU | OU-3.1 | └ 100 件を出し、何件目かの文を出す |   |   | ◯ |   |   |
| OU | OU-3.2 | └ 今の DSL に無い対象に ⚠ の文字 |   |   | ◯ |   |   |
| OU | OU-3.3 | └ 次のページで残りの 50 件、「次へ」は押せない |   |   | ◯ |   |   |
| OU | OU-4 | **[表の下の文]** |   |   |   |   |   |
| OU | OU-4.1 | └ 消える件数と、ファイルに無いロールは残る旨 |   |   |   | ◯ |   |
| OU | OU-4.2 | └ 名前を文字のまま出す（script の要素を作らない） |   |   |   | ◯ |   |
| OU | OU-5 | **[アクセシビリティ]** |   |   |   |   |   |
| OU | OU-5.1 | └ 行を開いた状態で axe の違反が無い |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `TransferCheckTable#lists each role with its action and counts` [UI]
- C02: `TransferCheckTable#opens and closes a row with a named toggle bound to the change table` [UI] — 開く・閉じるの一連を1列にした
- C03: `TransferCheckTable#pages the changes of an opened row by 100 and marks targets not in the DSL` [UI]
- C04: `TransferCheckTable#explains cleared settings and the roles that remain, and shows names as text` [UI]
- C05: `TransferCheckTable#has no accessibility violations with an opened row` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 のページ送りは `changePaging` の C04・C05（範囲）を画面の層で確かめる。価値は別。
- `RoleTransferPage` の C16（結果の表を出した画面の axe）は、行を閉じた状態の表を含む。C05 は開いた行を含むため、描くものが違う。

### 誤りの一覧（`TransferErrorList`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[誤りの一覧]** |   |   |   |   |   |
| IN | IN-1.1 | └ 2件（すべての値ありで知っている理由・すべての値なしで知らない理由） | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-1.2 | └ 0件 |   |   |   | ◯ |   |
| OU | OU-1 | **[件数の警告]** |   |   |   |   |   |
| OU | OU-1.1 | └ role=alert で件数を出し、フォーカスが移る | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 0 件の警告だけを出し、表の領域を出さない |   |   |   | ◯ |   |
| OU | OU-2 | **[行]** |   |   |   |   |   |
| OU | OU-2.1 | └ 行・列・点の形の道・画面の言語の理由の文言を出す |   | ◯ |   |   |   |
| OU | OU-2.2 | └ 無い値は「—」、知らない理由は汎用の文言 |   | ◯ |   |   |   |
| OU | OU-3 | **[表の領域]** |   |   |   |   |   |
| OU | OU-3.1 | └ 名前つきの領域で、フォーカスを受ける（tabindex 0） |   |   | ◯ |   |   |
| OU | OU-4 | **[アクセシビリティ]** |   |   |   |   |   |
| OU | OU-4.1 | └ axe の違反が無い |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `TransferErrorList#focuses the count alert when shown` [UI]
- C02: `TransferErrorList#shows line, column, dotted path and the localized reason, with a dash for missing values` [UI]
- C03: `TransferErrorList#makes the scrolling table region focusable and named` [UI]
- C04: `TransferErrorList#shows only the alert when the list is empty` [UI]
- C05: `TransferErrorList#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と `RoleTransferPage` の C06 は、どちらも誤りの一覧の警告にフォーカスが移ることを確かめる。画面の層はサーバーの文言を出さないことを足すため、どちらかに寄せるなら画面の層を残す。 → 残した（まとめない）: 別の層（純粋な関数・状態・部品と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C01〜C03 は IN が同じで OU だけが違う。1つにまとめられる。 → 残した（まとめない）: OU が違う3つの it で、1つにするとケースの数が減る。

### 適用の確かめ（`ApplyConfirmDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[props]** |   |   |   |   |
| IN | IN-1.1 | └ ロール2つ・消える4件・送信中でない | ◯ | ◯ |   | ◯ |
| IN | IN-1.2 | └ 送信中・待ちが長い |   |   | ◯ |   |
| IN | IN-2 | **[操作]** |   |   |   |   |
| IN | IN-2.1 | └ 描いただけ | ◯ |   |   | ◯ |
| IN | IN-2.2 | └ やめるを押し、次に適用を押す |   | ◯ |   |   |
| IN | IN-2.3 | └ Escape を押し、適用を押す |   |   | ◯ |   |
| OU | OU-1 | **[表示]** |   |   |   |   |
| OU | OU-1.1 | └ alertdialog に件数を入れた文言 | ◯ |   |   |   |
| OU | OU-1.2 | └ はじめのフォーカスは「やめる」 | ◯ |   |   |   |
| OU | OU-1.3 | └ 待ちの案内（最大 30 秒） |   |   | ◯ |   |
| OU | OU-2 | **[知らせ]** |   |   |   |   |
| OU | OU-2.1 | └ やめると、やめるの知らせを1回、適用の知らせは無い |   | ◯ |   |   |
| OU | OU-2.2 | └ 適用を押すと、適用の知らせを1回 |   | ◯ |   |   |
| OU | OU-2.3 | └ 送信中は閉じず、2回目を送らない |   |   | ◯ |   |
| OU | OU-3 | **[アクセシビリティ]** |   |   |   |   |
| OU | OU-3.1 | └ axe の違反が無い |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `ApplyConfirmDialog#states the counts and puts the first focus on cancel` [UI]
- C02: `ApplyConfirmDialog#sends nothing when cancelled, and confirms from the apply button` [UI] — やめる・適用を同じ描画で続けて押すため1列にした
- C03: `ApplyConfirmDialog#stays open while submitting, ignores another press and shows the slow notice` [UI]
- C04: `ApplyConfirmDialog#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と `RoleTransferPage` の C04 は、やめると送らない・確かめた後に送ることを共有する。画面の層は送る本文と指紋・後の状態を足すため、価値は別。
- 同じ形（はじめのフォーカスは「やめる」・やめると送らない・送信中は閉じない）は roleadmin の削除の確かめ（`NamedAdminDeleteDialog`、2巡目 段2 で包み `DeleteConfirmDialog` を消した）にもある。
- 部品の骨組み（2巡目 段2）: `ApplyConfirmDialog` の Modal・ボタンの並び・送信中の扱い（alertdialog・はじめのフォーカスは「やめる」・背景のクリックで閉じない・送信中は閉じず押せない）を、共通の部品 `src/shared/modal/ConfirmDialog` にまとめた。文言・class の名前・data-testid・本文は今のまま渡すため、このテストは変えていない（列・名前・表明は同じ）。骨組みそのものは `docs/pcl/frontend/shared.md` の表 42（`ConfirmDialog`）が確かめる。

### 権限の受け渡しの画面（`RoleTransferPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面の言語・骨組み]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 日本語・画面だけ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |
| IN | IN-1.2 | └ 日本語・骨組み（シェル）の中 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.3 | └ 英語 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[書き出し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 答えを待つ間に2回押し、上限超えの印ありで返る | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 403 `ACCESS_DENIED` |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |
| IN | IN-3 | **[ファイルと確かめ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ ファイルを選ぶ前 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 選んで確かめ、変わる点あり |   | ◯ |   | ◯ | ◯ |   |   |   |   |   |   | ◯ |   |   | ◯ |   | ◯ |
| IN | IN-3.3 | └ 選んで確かめ、変わる点なし |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ 確かめが 400 `ROLE_TRANSFER_INVALID` |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3.5 | └ 確かめが 409 `DSL_NOT_APPLIED` |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ 確かめが 415 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.7 | └ 確かめが 409 `ROLE_BUSY` |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.8 | └ 上限より 1 バイト多いファイルを選ぶ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.9 | └ 確かめの答えが来ない（5 秒の前後） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3.10 | └ 確かめが 403 `ACCESS_DENIED` |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4 | **[適用]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ やめる、その後に確かめて適用し成功 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.2 | └ 適用が 409 `ROLE_TRANSFER_STALE` |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.3 | └ 適用が 403 `ACCESS_DENIED` |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-5 | **[英語の画面の操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 行を開いた後、もう一度確かめる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[書き出し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 書き出しの間は押せず、API は1回 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 上限超えの案内（5 MiB） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[確かめ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 選ぶ前は確かめを押せない |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 選んだ本文を送り、結果の表を出し、適用を押せる |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 変わる点なしの文を出し、適用を押せない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 誤りの一覧の警告にフォーカスが移る |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ code ごとの文言（DSL 未適用・汎用・重なり）を出し、確かめを押せる |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ サーバーの文言（detail の目印）を出さない |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.7 | └ 大きすぎる旨を出し、確かめを押せず、送らない |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.8 | └ 5 秒までは待ちの案内を出さず、過ぎると最大 15 秒の案内 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3 | **[適用]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ やめると送らず、適用のボタンにフォーカスが戻る |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 確かめた本文と指紋を送り、成功の知らせ（件数）、表を消し、ファイルの選択を消す |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ 古い旨の知らせ、表を消し、ファイルの選択を残し、確かめを押せる |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4 | **[403]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 要求の道を添えて1回渡し、画面の知らせは空 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-4.2 | └ 骨組みの中では権限なしの表示に置き換わり、見出しは画面の名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-5 | **[英語と漏えい]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 画面・結果の表・誤りの一覧の文言がすべて英語（ロールの名前を除く） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5.2 | └ console に何も出さず、ブラウザの保存に書かない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-6 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ 見出し（h1）が画面の名前で、結果の表を出した状態で axe の違反が無い |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `RoleTransferPage#disables export while exporting and shows the import limit notice` [UI]
- C02: `RoleTransferPage#cannot check before a file is chosen, and checks the chosen file` [UI] — 選ぶ前・選んだ後の一連を1列にした
- C03: `RoleTransferPage#shows "no change" and keeps apply disabled` [UI]
- C04: `RoleTransferPage#sends nothing when the apply is cancelled, and applies after confirmation` [UI] — やめる・適用の一連を1列にした
- C05: `RoleTransferPage#keeps the file selection on STALE so it can be checked again` [UI]
- C06: `RoleTransferPage#shows the error list with focus on ROLE_TRANSFER_INVALID` [UI]
- C07〜C09: `RoleTransferPage#shows the message for a rejected check (%#)` [UI] — `it.each` の組ごと
- C10: `RoleTransferPage#refuses a file over the limit without sending it` [UI]
- C11: `RoleTransferPage#shows the slow notice with the 15 second check bound after 5 seconds` [UI]
- C12: `RoleTransferPage#has no accessibility violations with the result table` [UI]
- C13〜C15: `roletransfer 403 table and English#$name passes the 403 with $path once`（export・check・apply）[UI]（`RoleTransferForbidden.test.tsx`）
- C16: `roletransfer 403 table and English#replaces the screen with the forbidden view inside the shell` [UI]（`RoleTransferForbidden.test.tsx`）
- C17: `roletransfer 403 table and English#shows the screen, the result table and the error list in English without leaking` [UI]（`RoleTransferForbidden.test.tsx`）— 英語の結果の表・誤りの一覧の一連を1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10 と `useRoleTransfer` の C02（1 バイト超えで送らない）。C05 と `useRoleTransfer` の C09（STALE）。C03 と `useRoleTransfer` の C08（変わる点なし）。C04 と `useRoleTransfer` の C03・`ApplyConfirmDialog` の C02。C06 と `TransferErrorList` の C01。いずれも状態・部品の層と画面の層で同じ組を確かめる。画面の層は配線（ボタンの押せなさ・文言）を足すため、寄せるなら状態の層の側を絞る。 → 残した（まとめない）: 別の層（純粋な関数・状態・部品と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C13・C14 と `useRoleTransfer` の C13（403 の道を添える）。権限ごとの 403 の確かめのため「まとめる候補」。 → 残した（まとめない）: 権限ごとの 403 の確かめのため中身を減らさない。状態と画面の別の層の確かめ。
- 重複候補: C07〜C09 の文言は `failureMessage` の C02・C08・C09（元は C04。段3で消した）の鍵を画面の層で確かめるもの。サーバーの文言を出さない確かめ（OU-2.6）があるため、価値は別。
- C17 は英語の表示と漏えい（console・ブラウザの保存）を1つにまとめた確かめ。漏えいの確かめは決まりに当たるため、分けても消さない。
