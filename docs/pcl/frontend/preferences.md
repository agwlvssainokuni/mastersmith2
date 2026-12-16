# プリファレンスとパスワードの変更の画面（preferences）のテストの PCL

`frontend/src/features/preferences/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。

テストの部品 `testing/fixtures.ts` は、偽のサーバー `installFakeServer`・`deferred`・`problemResponse`・`DETAIL_MARKER` などを共通の部品（`frontend/src/shared/testing/`）から出し直し（`frontend/src/features/registration/testing/fixtures.ts` も同じ）、この機能に固有の `validationFailed`・`sessionResponse` を持ちます。段4で、プリファレンスの画面とパスワードの変更の画面のテストのファイルにあった漏えいの確かめの補助の写し（console の呼び出しの記録・ブラウザの保存の中身）を、ここの `spyOnConsole`・`storedValues` に寄せました（テストの条件は変えていません）。

氏名とパスワードの確かめは、共用の `src/shared/validation/validateDisplayName`・`validatePassword` を通します。共用の関数には自分のテストがあり（`docs/pcl/frontend/shared.md` が受け持つ）、この機能の境界のテストはそれと重なります（表 5・6・13・15 の変換メモ）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `PreferencesLoadFailure.test.tsx` | [UI] |
| `errorMessages.test.ts` | [UI] |
| `formChecks.test.ts` | [UI] |
| `PasswordChangeForm.test.tsx` | [UI] |
| `TimeZoneSelect.test.tsx` | [UI] |
| `TimeZoneOptionsPerformance.test.ts` | [UI] |
| `buildTimeZoneOptions.test.ts` | [UI]・[Prop] |
| `PreferencesForm.test.tsx` | [UI] |
| `PreferencesPage.test.tsx` | [UI] |
| `PasswordChangePage.test.tsx` | [UI] |
| `preferencesApi.test.ts` | [UI] |

パスは `frontend/src/features/preferences/` からの相対です。

## 表の目次

1. プリファレンスとパスワードの変更の登録（`registration`）（7 列）
2. 読み込みの失敗の表示（`PreferencesLoadFailure`）（4 列）
3. 理由の寄せ方（`toFieldReason`）（12 列）
4. 文言の鍵の選び方（`fieldMessageKey`）（17 列）
5. 送る前のプリファレンスの確かめ（`checkPreferencesForm`）（9 列）
6. 送る前のパスワードの変更の確かめ（`checkPasswordChangeForm`）（10 列）
7. パスワードの変更のフォーム（`PasswordChangeForm`）（6 列）
8. 表示のタイムゾーンの選択（`TimeZoneSelect`）（11 列）
9. タイムゾーンの選択肢の組み立ての時間（`buildTimeZoneOptions` の性能）（1 列）
10. タイムゾーンの選択肢の組み立て（`buildTimeZoneOptions`・`readSupportedTimeZoneNames`）（17 列）
11. プリファレンスのフォーム（`PreferencesForm`）（12 列）
12. プリファレンスの画面（読み込み・フォームの状態・保存の値への合わせ・見せ方）（13 列）
13. プリファレンスの画面（保存・保存中・離れる・漏えい・アクセシビリティ）（20 列）
14. プリファレンスの画面（表示のタイムゾーン）（6 列）
15. パスワードの変更の画面（20 列）
16. 自分の設定の API（`preferencesApi`）（28 列）

## 重複候補の要約

- 全体で 16 枚の表・193 列（重複を消す前は 207 列。2巡目 段3 で 3 列を外した）。重複が疑われる列の組は 24 組（うち同じ層で消す候補は 3 組、ほかはまとめる候補）。段3で、消す候補の3組をすべて消した（下の1〜3つ目、11 列）。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - まとめた: テストの条件のまとめは無し。プリファレンスの画面とパスワードの変更の画面のテストのファイルにあった漏えいの確かめの補助の写し（console の呼び出しの記録・ブラウザの保存の中身）を `testing/fixtures.ts` の `spyOnConsole`・`storedValues` に寄せた（列とケースの数は変えない）。
  - 残した（まとめない）: 各表の変換メモの 23 か所。多くは、別の層（部品・純粋な関数と画面）の表との重なり、1つの it のループや既にある it.each で既にまとまっているもの、列を消す・代表に絞る案（段4で消すもの（依頼で個別に挙げたもの）ではない）、離れた時の競り合いの不具合の再現のテスト。
  - 辞書を引くだけの英語の確かめと、axe を別の it で何度も呼ぶものは、同じファイルの中に並んでいなかった（どのファイルも1件）。
- 2巡目 段3（重なったテストを消す・まとめる）の結果: 消した 3 列。部品ごとの英語の辞書を引くだけの列（`PreferencesLoadFailure` の C04、`TimeZoneSelect` の C02）と、パスワードの変更の画面の絵文字 11 個の行（表 15 の C06。11 文字の行と同じ分岐）。画面ごとの英語の確かめ（`PreferencesPage` の英語の利用者の画面）は残した。理由は各表の変換メモに書いた。
- 目立つもの:
  - `formChecks#checkPreferencesForm accepts 254 code points and rejects 255 as tooLong`（表 5 の C07〜C10）は、共用の `validateDisplayName.test.ts` の境界（253・254・255、前後の空白）をそのまま機能の入口で重ねる。消す候補。→ 消した。
  - `formChecks#checkPasswordChangeForm checks the boundaries of the new password`（表 6 の C06〜C11）は、共用の `validatePassword.test.ts` の境界（12 文字・72 バイト・絵文字）を重ね、さらに `PasswordChangePage#stops %j ...`・`sends 12 code points, 72 bytes and 12 emoji ...`（表 15 の C04〜C06・C08〜C10）でも同じ境界を見る（3層）。表 6 の境界の列は消す候補、画面の側は代表に絞るまとめる候補。→ 表 6 の境界の列を消した（画面の側は残した）。 → 残した（まとめない）: 画面の側を代表に絞るのは列を消す案で、段4の対象外（段4で消すのは依頼で個別に挙げたものだけ）。
  - `PreferencesPage saving#keeps the values and preview and does not move the focus on other failures` の 400（別の code）と 500（表 13 の C11・C12）は同じ OU。片方は消す候補。→ 500 を消した。
  - `preferencesApi#passes 400 errors with the code and the problem as they are` の `PASSWORD_CURRENT_MISMATCH` と `does not refresh the tokens for 400 PASSWORD_CURRENT_MISMATCH`（表 16 の C24・C28）は同じ入力。1つにまとめる候補。 → 残した（まとめない）: IN が同じでも OU が別（受け渡しと、更新しないこと）の2つの it で、1つにするとケースの数が減る。
  - `PreferencesLoadFailure#shows the failure ...`・`calls onRetry ...`（表 2 の C01・C02）と `PreferencesPage loading#shows a failure with Load again ...`・`loads again ...`（表 12 の C03〜C06）は、失敗の表示と再読み込みを部品と画面で重ねる。まとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- 離れた後の答えの競り合い（表 13 の C16・C18、表 15 の C18・C19）は不具合の再現の性格があるため、消す候補ではなく「まとめる候補」。 → 残した（まとめない）: 離れた時の競り合いの不具合の再現（回帰）のテストのため、まとめない。

## 表

## 登録・純粋な関数

### プリファレンスとパスワードの変更の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録の定義（機能の id・2つの道） | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 利用者のメニューの組み立て（auth と合わせて、ログイン済みの管理者）とサイドバーの選び出し |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ アプリシェルの登録の検査（単独、および auth・dsl・invitation・registration と合わせて） |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 文言の ja・en の一覧 |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[アプリ全体で描く]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログインしていない（トークンの更新が 401）で `/me/preferences` を開く |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ ログインしていない（トークンの更新が 401）で `/me/password` を開く |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 英語の利用者でログインし、ホームから利用者のメニューでパスワードの変更、次にプリファレンスを開く |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[道]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 機能の id は `preferences`、道は2つで、どちらも SHELL・ログイン済み・ロールなし | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ どちらの画面も遅延読み込みの部品 | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[メニュー]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ サイドバーとログイン状態の提供を持たず、管理者のサイドバーにも出ない |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 利用者のメニューは、プリファレンス・パスワードの変更・ログアウトの順（id・道・順の値） |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[検査]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 単独でも、ほかの機能と合わせても例外を出さない |  |  | ◯ |  |  |  |  |
| OU | OU-4 | **[文言]** |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ja と en の鍵の組が一致し、決まった件数で、すべて `preferences.` で始まり、値が空でない |  |  |  | ◯ |  |  |  |
| OU | OU-4.2 | └ HTML のタグを含まない |  |  |  | ◯ |  |  |  |
| OU | OU-5 | **[ログインしていない]** |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ ログインの画面へ送り、画面を出さず、プリファレンスの API を呼ばない |  |  |  |  | ◯ | ◯ |  |
| OU | OU-6 | **[メニューから開く]** |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ メニューの項目は英語で、ログアウトの前に2つ並ぶ |  |  |  |  |  |  | ◯ |
| OU | OU-6.2 | └ 読み込み直さずにパスワードの変更の画面へ移る（道が変わる） |  |  |  |  |  |  | ◯ |
| OU | OU-6.3 | └ プリファレンスの画面は英語で、言語の選択肢はそれぞれの言語の名前で、利用者の言語が選ばれる |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `preferences feature registration#registers two lazy SHELL screens for logged-in users` [UI]
- C02: `preferences feature registration#adds two path items before the logout and no sidebar item` [UI]
- C03: `preferences feature registration#passes the checks of the application shell together with the other features` [UI]
- C04: `preferences feature registration#has every message in Japanese and in English, not empty, with keys starting with preferences.` [UI]
- C05・C06: `preferences feature registration#sends logged-out users to the login screen for both screens` [UI]（ループの2つの道を列に分けた）
- C07: `preferences feature registration#opens both screens from the user menu without reloading, in the order before the logout (AC5.1.9)` [UI]（一連の流れのため1列にした）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 の OU-2.2（メニューの順）と C07 の OU-6.1（描いたメニューの順）は、同じ順を登録の値と描画で確かめる。描画の側は英語の文言と移動を見るため、まとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C05・C06 のログインしていない利用者の送り先は、骨組み（app）の道の守りの振る舞いで、他の機能の登録のテストにも同じ形がありうる。認証の失敗の確かめのため残す（まとめる候補）。 → 残した（まとめない）: 認証の失敗の確かめ。1つの it のループ（2つの画面）で既に1本。

### 読み込みの失敗の表示（`PreferencesLoadFailure`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面の言語]** |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |
| IN | IN-2.1 | └ もう一度読み込むを押す |  | ◯ |  |  |
| IN | IN-2.2 | └ 再読み込みへのフォーカスを頼む値（retryFocusSeq）を後から変える |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |
| OU | OU-1.1 | └ alert に機能の失敗の文言を出す | ◯ |  |  |  |
| OU | OU-2 | **[操作]** |  |  |  |  |
| OU | OU-2.1 | └ onRetry を1回呼ぶ |  | ◯ |  |  |
| OU | OU-2.2 | └ 頼まれるまではフォーカスを移さず、頼まれたらボタンへ移す |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PreferencesLoadFailure#shows the failure as an alert with the message of the feature` [UI]
- C02: `PreferencesLoadFailure#calls onRetry when the button is pressed` [UI]
- C03: `PreferencesLoadFailure#moves the focus to the button only when a retry focus is asked for` [UI]
- C05: `PreferencesLoadFailure#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 は、画面の側の読み込みの失敗の列（プリファレンスの画面とパスワードの変更の画面の表）と、文言と再読み込みのボタンで重なる。部品の側は onRetry の受け渡しだけを見るため、まとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- 消した（2巡目 段3）: C04（英語の文言とボタン）は、`preferences feature registration#has every message in Japanese and in English, not empty, with keys starting with preferences.`（表 1 の C04。ja と en の鍵の組の一致・空でないこと）に含まれる。部品は失敗の文言と `preferences.load.retry` の鍵を引くだけで、言語で書式や振る舞いを変えない。

### 理由の寄せ方（`toFieldReason`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[サーバーの理由]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `REQUIRED` | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `TOO_SHORT` |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `TOO_LONG` |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `INVALID_CHARACTER` |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ `MISMATCH` |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ `INVALID_VALUE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[知らない値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 空の文字列 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 小文字の知っている名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 新しい知らない名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ オブジェクトの持つ名前（`toString`・`__proto__`・`constructor`） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 対応する画面の理由（required・tooShort・tooLong・invalidCharacter・mismatch・invalidValue） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ `unknown` |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C06: `toFieldReason#maps the six reasons of the server` [UI]（6つの入力を列に分けた）
- C07〜C12: `toFieldReason#maps unknown values to unknown, including lower case and prototype names` [UI]（ループの6つの入力を列に分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

### 文言の鍵の選び方（`fieldMessageKey`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[表にある組]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 氏名と required・tooLong・invalidCharacter | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 今のパスワードと required |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 新しいパスワードと required・tooShort・tooLong |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 確かめと required・mismatch |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[表の外の組]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 氏名と unknown |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 氏名と mismatch |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 今のパスワードと tooShort |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 新しいパスワードと invalidValue |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 言語・テーマ・文字の大きさと、すべての理由 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-3 | **[文言の網羅]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 失敗の知らせの鍵5つと、すべての欄とすべての理由の組の鍵 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[鍵]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 欄と理由ごとの鍵 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一般の欄の誤りの鍵 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 選択の誤りの鍵 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-2 | **[文言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 鍵は 16 件以上で、すべて ja と en の文言が空でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C09: `fieldMessageKey#chooses the key of the table for each field and reason` [UI]（9つの組を列に分けた）
- C10〜C16: `fieldMessageKey#uses the general messages for pairs outside the table and for unknown` [UI]（4つの組と、選択の3つの欄（理由はループ）を列に分けた）
- C17: `fieldMessageKey#has every key of the table and the notices in Japanese and in English, not empty` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（C17 はすべての組の鍵に文言があることを網羅で見るが、C01〜C16 は鍵の名前そのものを見るため別）。

### 送る前のプリファレンスの確かめ（`checkPreferencesForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[氏名]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ふつうの氏名 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ メールアドレスの形の氏名 |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空 |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 半角の空白だけ |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 全角の空白だけ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ タブだけ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.11 | └ 中に改行 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.12 | └ 中にタブ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.13 | └ 中にゼロ幅の空白 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 誤りなし（最初の欄なし） | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ required、最初の欄は氏名 |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ invalidCharacter |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `checkPreferencesForm#has no problem for a valid name` [UI]（2つの入力を列に分けた）
- C03〜C06: `checkPreferencesForm#rejects a name of only white space as required` [UI]（ループの4つの入力を列に分けた）
- C11〜C13: `checkPreferencesForm#rejects inner line breaks and zero width spaces as invalidCharacter` [UI]（ループの3つの入力を列に分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（残した）: C03〜C06 は同じ OU を4つの空白の形で見る。空白の種類の違いは共用の関数の側の確かめでもあり、代表の2件（空と全角の空白）にまとめる候補。 → 残した（まとめない）: 1つの it の中の4つの入力で既に1本。代表に絞るのは列を消す案で、段4の対象外。
- テストの冒頭に「共用の関数は差し替えずに通す」とある。氏名の判定は共用の `src/shared/validation/validateDisplayName` に任せており、その関数には自分のテスト（`validateDisplayName.test.ts`。空白だけ・253／254／255 の境界・前後の空白・中の改行とタブと見えない文字・性質ベース）がある。C03〜C13 はその境界を機能の入口で重ねて確かめるため、境界の列（C07〜C10）は消す候補、空白・文字の列は代表1件ずつ（理由の写しと最初の欄の確かめ）に絞る候補。
- 消した: C07〜C10 `checkPreferencesForm#accepts 254 code points and rejects 255 as tooLong`（残す側は `shared/validation/validateDisplayName.test.ts` の境界のテストと、この表の C01・C03）。`checkPreferencesForm` は `validateDisplayName` の答えを項目の理由として写すだけ（`collect` は理由の値で分けない）で、境界の判定はすべて共用の関数の同じ分岐を通る。空白・文字の列（C03〜C06・C11〜C13）は「まとめる・絞る候補」のため段4へ回した。登録の完了の画面（`docs/pcl/frontend/registration.md` の表 5・表 12）も同じ関数を通して同じ境界を見る。

### 送る前のパスワードの変更の確かめ（`checkPasswordChangeForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今のパスワード]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空（ほかは正しい） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 11 文字（規則を当てない） |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 100 文字（規則を当てない） |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[新しいパスワード]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい値（確かめも一致） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[確かめ]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 空 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ 末尾に空白を足した別の値 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4 | **[複数の誤り]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 3つとも空 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ 新しいパスワードが短く、確かめが別の値 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.3 | └ 新しいパスワードは正しく、確かめが別の値 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 誤りなし | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 今のパスワードの required、最初の欄は今のパスワード |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 新しいパスワードの required |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 確かめの required |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 確かめの mismatch |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 3つの required、最初の欄は今のパスワード |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 最初の欄は新しいパスワード |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 最初の欄は確かめ |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `checkPasswordChangeForm#has no problem for valid values` [UI]
- C02〜C04: `checkPasswordChangeForm#checks only emptiness for the current password` [UI]（3つの入力を列に分けた）
- C05: `checkPasswordChangeForm#requires a new password (AC5.1.3)` [UI] — 段3で境界の6つの入力（元の C06〜C11）を消し、名前を直した
- C12・C13: `checkPasswordChangeForm#checks the confirmation` [UI]（2つの入力を列に分けた）
- C14〜C16: `checkPasswordChangeForm#points to the first invalid field in the order of the screen` [UI]（3つの入力を列に分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05〜C11 の新しいパスワードの境界（12 文字・72 バイト・絵文字）と C12・C13 の確かめは、共用の `src/shared/validation/validatePassword`（自分のテスト `validatePassword.test.ts` がある）に任せた判定を機能の入口で重ねて見る。登録の完了の画面（`docs/pcl/frontend/registration.md` の表 12 の C03〜C06・C10〜C12）も同じ関数の同じ境界を画面で確かめる。機能の側は理由の写しと最初の欄（C02〜C04・C14〜C16）に絞り、境界の列（C06〜C11）は消す候補。
- 消した: C06〜C11（新しいパスワードの 12 文字・72 バイト・絵文字の境界。残す側は `shared/validation/validatePassword.test.ts` の境界と性質ベースのテスト、この表の C05・C15）。`checkPasswordChangeForm` は `validateNewPassword` の答えを写すだけで、境界の判定は共用の関数の同じ分岐を通る。画面の側の境界（表 15）は残した。
- C15 と C16 は同じ「確かめが別の値」の形で、新しいパスワードの正しさだけが違う。最初の欄の決め方の確かめとして、どちらも要る。

## 画面の部品

### パスワードの変更のフォーム（`PasswordChangeForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空の値・誤りなし・送信中でない（日本語） | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 今のパスワードの誤りと、その欄へのフォーカスの頼み |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 送信中 |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 英語の画面 |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 新しいパスワード・確かめの誤りと失敗の知らせ |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 新しいパスワードに打つ |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 送信中のボタンを押す |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 変更のボタンを押す |  |  |  |  | ◯ |  |
| OU | OU-1 | **[欄]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 3つの欄は type password で、今のパスワードは current-password、ほかは new-password | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 打つ前から長さの案内が説明として付き、打った値を欄の名前と一緒に渡す |  | ◯ |  |  |  |  |
| OU | OU-2 | **[誤り]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 欄に `aria-invalid` と誤りの文言を結び、頼まれた欄へフォーカスを移す |  |  | ◯ |  |  |  |
| OU | OU-3 | **[送信中]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ ボタンは変更中の文言で `aria-disabled`・`aria-busy`、3つの欄は読み取り専用 |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 押しても送信を渡さない |  |  |  | ◯ |  |  |
| OU | OU-4 | **[送信]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ フォームに method・action が無く、ボタンで送信を1回渡す |  |  |  |  | ◯ |  |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |  |
| OU | OU-5.1 | └ 誤りと知らせのある状態で axe の違反なし |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PasswordChangeForm#has three password fields with their autocomplete values (CR6.9)` [UI]
- C02: `PasswordChangeForm#shows the hint of 12 characters before the input and passes the typed values` [UI]
- C03: `PasswordChangeForm#links errors to their fields and focuses the asked field` [UI]
- C04: `PasswordChangeForm#shows the sending state and keeps the fields focusable but read only` [UI]
- C05: `PasswordChangeForm#has no method or action and submits through the handler` [UI]
- C06: `PasswordChangeForm#has no accessibility violations with errors and an alert` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 は、パスワードの変更の画面の送信中の列（表 15 の C17）と、ビジーのボタン・読み取り専用の欄で重なる。画面の側は要求が1回になることを足して見るため、まとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C01 の autocomplete の確かめは、登録の完了のフォーム（`docs/pcl/frontend/registration.md` の表 10 の C02）と同じ形を別の部品で見る。部品が別のため重複とはしない。

### 表示のタイムゾーンの選択（`TimeZoneSelect`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値（保存したタイムゾーン）]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 未設定（null） | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ 一覧にある名前 |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 一覧に無いが解釈できる名前 |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 解釈できない名前 |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-1.5 | └ 一覧に無く解釈できない、スクリプトの URL の形の名前 |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 64 文字の長い名前 |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[そのほかの入力]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ サーバーの拒否の文言 |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-2.3 | └ 保存中（disabled） |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 名前の一覧に HTML のタグ・引用符・スクリプトの URL の形の名前が混ざる |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ キーボードで一覧の別の名前を選ぶ |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ ブラウザに合わせるを選ぶ |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[選択肢]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 先頭はブラウザに合わせる、ほかは名前の順で、時差を付けて並ぶ（現在時刻を注入） | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 欄の名前で選択の欄が見つかる | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 一覧に無い保存の名前は、ブラウザに合わせるの直後に時差付きで出て、選ばれる |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[選んだ値の受け渡し]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 選んだ名前を渡す |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ ブラウザに合わせるは null を渡し、表示の値は親が変えるまで変わらない |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[警告と誤り]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 解釈できない名前は alert の警告を出し、ブラウザに合わせるを選び、その名前を選択肢に出さない |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 一覧にある名前・未設定では警告を出さない |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 拒否の文言を欄の下に出し、`aria-invalid` を付ける |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 保存中は disabled |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-5 | **[差し込み]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 名前を文字としてだけ描き、画像・リンクの要素を作らない |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.2 | └ 長い名前でも欄を描ける |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-6 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 警告と誤りのある状態で axe の違反なし |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `TimeZoneSelect#shows the browser choice first and labels every name with its offset` [UI]
- C03・C04: `TimeZoneSelect#selects with the keyboard and passes the name, or null for the browser choice` [UI]（2つの選択を列に分けた）
- C05: `TimeZoneSelect#shows a saved name that is not in the browser list, right after the browser choice` [UI]
- C06: `TimeZoneSelect#shows a warning and the browser choice when the saved name cannot be interpreted` [UI]
- C07: `TimeZoneSelect#shows no warning for a saved name or for unset` [UI]
- C08: `TimeZoneSelect#shows a server rejection under the field and marks it invalid` [UI]
- C09: `TimeZoneSelect#is disabled while saving` [UI]
- C10: `TimeZoneSelect#draws a hostile name as text only: no element is added and no link is made` [UI]
- C11: `TimeZoneSelect#draws a very long saved name without breaking the field` [UI]
- C12: `TimeZoneSelect#has no accessibility violations, including with the warning and an error` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C05・C06 の選択肢の並べ方は、`buildTimeZoneOptions`（表 10）の純粋な関数の確かめ（並び・保存の名前の差し込み・解釈できない名前）と重なる。描画の側は文字と選ばれた値を見るため層の価値はあるが、並び方の細部は純粋な関数に任せてまとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C07 は名前が「保存した名前または未設定」とあるが、テストは一覧にある名前の1件だけを描く。[要確認: 未設定で警告を出さないことは C01 などの前提で暗に満たされるが、C07 では確かめていない]
- C11 は欄が描けることだけを確かめ、はみ出しなどの見た目は確かめない。
- 消した（2巡目 段3）: C02（英語の欄の名前とブラウザに合わせるの文言）は、`preferences feature registration#has every message in Japanese and in English, not empty, with keys starting with preferences.`（表 1 の C04）に含まれる。部品は `preferences.timeZone`・`preferences.timeZone.browser` の鍵を引くだけで、名前と時差の選択肢（C01）は言語によらず同じ形で組み立てる。

### タイムゾーンの選択肢の組み立ての時間（`buildTimeZoneOptions` の性能）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[測り方]** |  |
| IN | IN-1.1 | └ 実行環境が持つすべての名前、現在時刻を注入、毎回整形器のキャッシュを空にして新しい配列で 5 回組み立てる | ◯ |
| OU | OU-1 | **[結果]** |  |
| OU | OU-1.1 | └ 各回の選択肢は 100 件を超える | ◯ |
| OU | OU-1.2 | └ 5 回の中央値が 100 ミリ秒以内 | ◯ |
| OU | OU-1.3 | └ 各回の値・個数・Node の版・CPU を記録に出す | ◯ |

#### 2. 列とテストの対応表
- C01: `time zone options performance#builds the whole list within 100 ms by the median of 5 cold runs` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。性能の目標（NFR）の確かめで、上限を延ばさない決まりがテストに書かれている。
- 記録のために console.info を呼ぶ。console を呼ばないことを確かめる他の画面のテストとは別のファイルのため、干渉しない。

### タイムゾーンの選択肢の組み立て（`buildTimeZoneOptions`・`readSupportedTimeZoneNames`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前の一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 1つの名前 | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ UTC を含まない名前 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ UTC を重ねて含む名前 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 解釈できない名前（架空の地域・時差の文字）が混ざる |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 夏時間のある名前・分の時差のある名前 |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 同じ配列で3回組み立てる（保存の名前・時刻を変える） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ 正しくない時刻で組み立てた後に、同じ配列で正しい時刻で2回組み立てる |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ 実行環境が持つすべての名前 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.9 | └ 任意の文字列の配列と任意の保存の名前（fast-check、100 回） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[時刻]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 1月 | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 7月（夏時間） |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3 | **[保存の名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 一覧に無く解釈できる名前 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 一覧にある名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 解釈できない名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ UTC |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4 | **[名前の読み取り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 実行環境が名前の一覧を答える |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ 実行環境が名前の一覧で例外を出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[並び]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 先頭は空の値のブラウザに合わせる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ コードポイントの順に並べ、UTC は無いときだけ足し、重ねない |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 解釈できない名前を並べない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 解釈できる保存の名前を、ブラウザに合わせるの直後に時差付きで足す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 保存の名前を重ねない・解釈できない保存の名前を足さない・UTC を重ねない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 値は重ならず、UTC が必ずある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[時差]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ その時刻の時差を名前に付ける（分の時差を含む） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 夏時間の時差を付ける |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[求め直しとキャッシュ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 同じ配列では時差を名前ごとに1回だけ求め、2回目以降は求め直さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 正しくない時刻ではブラウザに合わせるだけを返し、その空の結果を配列に残さない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 整形器を作らず、formatToParts を1回も呼ばない（不具合の再現） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 表示のタイムゾーンの共用の整形器のキャッシュを変えない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[名前の読み取り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 100 を超える名前を返し、日本の名前を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 空の一覧を返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[件数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 選択肢は 100 件を超える |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `buildTimeZoneOptions#puts the browser choice first with an empty value` [UI]
- C02・C03: `buildTimeZoneOptions#sorts by code point, adds UTC only when missing, and leaves no duplicates` [UI]（2つの入力を列に分けた）
- C04: `buildTimeZoneOptions#does not list names this browser cannot interpret` [UI]
- C05・C06: `buildTimeZoneOptions#labels each name with its offset at the given time (summer time and minute offsets)` [UI]（1月と7月の2つの時刻を列に分けた）
- C07: `buildTimeZoneOptions#adds a saved name that is not in the list right after the browser choice when it can be interpreted` [UI]
- C08〜C10: `buildTimeZoneOptions#does not add a saved name twice, nor one that cannot be interpreted, nor UTC again` [UI]（3つの入力を列に分けた）
- C11: `buildTimeZoneOptions#builds the offsets once per array and does not format again for the same array` [UI]
- C12: `buildTimeZoneOptions#gives only the browser choice for an invalid date and does not keep that empty result for the array` [UI]（一連の流れのため1列にした）
- C13: `buildTimeZoneOptions#creates no formatter and calls formatToParts zero times for all the names (temporal path, regression)` [UI]
- C14: `buildTimeZoneOptions#leaves the shared formatter cache of the display time zone untouched` [UI]
- C15: `buildTimeZoneOptions#reads the names the browser supports, including at least UTC-capable zones` [UI]
- C16: `buildTimeZoneOptions#falls back to an empty list when the browser cannot answer` [UI]
- C17: `buildTimeZoneOptions#has properties: the head is the browser choice, values are unique and ascending, UTC is always present` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02・C03 は C17（性質ベース）に含まれる（先頭・並び・UTC・重なりなし）。性質ベースのテストは決まりで必要なため残し、C01〜C03 は代表例として1件にまとめる候補。 → 残した（まとめない）: 性質ベースのテストの例の列で、3つの it は確かめる中身が違う。1件にするとケースの数が減る。
- C13 は不具合の再現のテストのため残す。C15 と C13・C14 の前提（すべての名前の読み取り）は重なるが、確かめる結果が別。
- 描画の側（`TimeZoneSelect`、表 8 の C01・C05・C06）と並び・保存の名前の差し込みで重なる（表 8 を参照）。
- 性能の測り（表 9）と C13 は、すべての名前で組み立てる同じ入力を使う。確かめる結果（時間と呼び出しの回数）が別のため重複とはしない。


### プリファレンスのフォーム（`PreferencesForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 名前を付けた利用者の値（ライト・標準）・誤りなし・変更なし・保存中でない（日本語） | ◯ |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 英語の画面 |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 氏名の誤り（長すぎる）と言語の選択の誤り |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 変更あり |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 変更あり・保存中 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 保存の失敗の知らせ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ 文字の大きさ（大）へのフォーカスの頼み |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 変更あり・知らせ・氏名の必須の誤り・テーマの選択の誤り |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ テーマを押して矢印のキー、文字の大きさ・言語を押し、氏名に打つ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 元に戻すを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 保存中の保存のボタンを押す |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 保存のボタンを押す |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 氏名の欄で Enter |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 知らせの閉じるを押す |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[まとまり]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前付きのフォームに3つの fieldset（言語は案内を名前に含む・テーマ・文字の大きさ） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 見た目は選ぶと反映される旨の案内 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `lang` は言語の名前にだけ付き、テーマは画面イメージの順（system・light・dark）で、今の値が選ばれる |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[操作の受け渡し]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 選んだテーマ・文字の大きさ・言語と、打った氏名を渡す |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 元に戻すを1回渡す |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 保存のボタンと Enter で保存を渡す（合わせて2回） |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2.4 | └ 知らせを閉じるを1回渡す |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 氏名の誤りは欄に `aria-invalid` と文言を結ぶ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 選択の誤りは fieldset の名前に含める |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[元に戻す]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 変更が無ければ disabled |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 変更があれば押せる |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5 | **[保存中]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 保存のボタンは保存中の文言で `aria-disabled`・`aria-busy`、disabled ではない |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5.2 | └ 氏名は読み取り専用、元に戻すは disabled、選択肢は disabled ではない |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5.3 | └ 押しても保存を渡さない |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-6 | **[知らせ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 知らせは1つで、言語に合う文言と閉じるのボタン |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-7 | **[フォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ 頼まれたまとまりの選ばれた選択肢へフォーカスを移す |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-8 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-8.1 | └ 誤りと知らせのある状態で axe の違反なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PreferencesForm#draws three groups as fieldsets named by their legends, the language with its hint` [UI]
- C02: `PreferencesForm#marks the language names with their lang and orders the themes as in the mockup` [UI]
- C03: `PreferencesForm#chooses with the arrow keys and passes the chosen values` [UI]（一連の操作のため1列にした）
- C04: `PreferencesForm#links the name error to the field and puts choice errors in the legend` [UI]
- C05・C06: `PreferencesForm#enables Revert only when changed and not saving` [UI]（変更の有無の2つの状態を列に分けた）
- C07: `PreferencesForm#shows the saving state without disabling the save button or the radios` [UI]
- C08・C09: `PreferencesForm#submits with the save button and with Enter in the name field` [UI]（2つの操作を列に分けた。回数はまとめて確かめる）
- C10: `PreferencesForm#shows one alert with a localized close button` [UI]
- C11: `PreferencesForm#moves the focus to the chosen radio of a group when asked` [UI]
- C12: `PreferencesForm#has no accessibility violations with errors and an alert` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07 は、プリファレンスの画面の保存中の列（表 13 の C15）と保存のボタンのビジー・読み取り専用で重なる（まとめる候補）。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C01・C02 の fieldset と `lang` の確かめは、登録の完了のフォーム（`docs/pcl/frontend/registration.md` の表 10 の C05）と同じ形を別の部品で見る。表示の設定の選択肢の部品が共通なら、共通の部品のテストへ寄せる余地がある。[要確認: 言語・テーマ・文字の大きさの選択肢を描く部品が registration と preferences で共通か]
- 表示のタイムゾーンの選択（`TimeZoneSelect`）はフォームの中にあるが、このファイルでは確かめない（表 8 が受け持つ）。

## プリファレンスの画面（`PreferencesPage`・`usePreferencesForm`）

偽のサーバーに fetch を差し替え、preferencesApi・ApiClient・表示の設定の口・ログイン状態（auth の本物の状態）は本物で動かすテストです。表示の設定の口（`applyUserPreferences`）の呼ばれ方は、本物へ渡したうえで記録して確かめます。どの列も、ログインした利用者（トークンの更新が成功）で画面を開いてから始めます。

### プリファレンスの画面（読み込み・フォームの状態・保存の値への合わせ・見せ方）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの値と読み取りの答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 名前を付けた利用者（ja・ライト・標準）、読み取りは同じ値 |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 読み取りの答えを保留し、後で同じ値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 初期値の形の利用者（氏名はメールアドレス・system）、OS はダーク |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 読み取りが 500 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 読み取りの通信の失敗 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 読み取りの本文が壊れている（知らないテーマ） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 読み取りが 500、503、200 の順 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 英語の利用者（画面のブラウザの言語は日本語） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.9 | └ 読み取りの値がログインの値と違う（氏名・en・ダーク・大） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ もう一度読み込むを2回押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 氏名を消して保存を押し、元と同じ氏名を打ち直す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ ダーク・大を選び、English を選ぶ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 氏名を消してダークを選び、保存を押した後に元に戻すを押す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ ダーク・小を選び、利用者のメニューからパスワードの変更の画面へ移る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[読み込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 読み込み中は `aria-busy` と status を出し、フォームを出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 値が届くと見出しとフォームに値を出し、読み取りは1回 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 初期値の形の利用者の値を出し、system は OS に合わせるで、`<html>` は OS に合わせてダーク |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[読み込みの失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 失敗の alert ともう一度読み込むを出し、フォームを出さず、サーバーの detail を出さず、読み取りは1回 |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 再読み込みがまた失敗したらボタンへ、成功したら氏名へフォーカスを移し、読み取りは3回 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[フォームの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 元に戻すは変更した後だけ押せ、元の値に戻すと再び disabled |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 誤りは値を打ち直しても消えない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 英語の利用者には画面を英語で出し、言語の名前は訳さず、利用者の言語が選ばれる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[保存の値への合わせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 読み取りの値がログインの値と違えば、表示の設定の口を1回呼び、`<html>` とメニューの氏名に当て、Toast は出さない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ 同じなら表示の設定の口を呼ばない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-5 | **[見せ方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ テーマと文字の大きさは選ぶとすぐ `<html>` に当たる |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.2 | └ 言語は保存まで `<html lang>` と画面の文言を変えず、表示の設定の口を呼ばない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.3 | └ 元に戻すで値と見せ方を戻し、誤りを消し、元に戻すは disabled、保存のボタンへフォーカス |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.4 | └ 保存せずに離れると見せ方を取りやめる（`<html>` が元に戻る） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PreferencesPage loading (W2・W3)#shows loading with aria-busy until the values arrive, and sends GET once (NFR6.4)` [UI]
- C02: `PreferencesPage loading (W2・W3)#shows the initial values of an existing user and Match OS for system on a dark OS (AC4.1.1・AC4.1.10)` [UI]
- C03〜C05: `PreferencesPage loading (W2・W3)#shows a failure with Load again and no form for %s`（it.each の3件: 500・通信の失敗・壊れた本文） [UI]
- C06: `PreferencesPage loading (W2・W3)#loads again and focuses the name on success, or the button on another failure` [UI]（一連の流れのため1列にした）
- C07: `PreferencesPage form state (W4・W13)#enables Revert only after a change and keeps an error while the value changes` [UI]（一連の流れのため1列にした）
- C08: `PreferencesPage form state (W4・W13)#shows the screen in English for an English user, with the language names untranslated` [UI]
- C09: `PreferencesPage alignment with the stored values (D2)#applies the loaded values when they differ from the applied ones, without a notice` [UI]
- C10: `PreferencesPage alignment with the stored values (D2)#does not call applyUserPreferences when the loaded values are already applied` [UI]
- C11: `PreferencesPage preview (W4〜W6・AC4.1.11)#shows the theme and size at once, keeps the language until saving` [UI]
- C12: `PreferencesPage preview (W4〜W6・AC4.1.11)#reverts the form and the preview, clears errors and focuses Save` [UI]（一連の流れのため1列にした）
- C13: `PreferencesPage preview (W4〜W6・AC4.1.11)#drops the preview when leaving the screen without saving` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03〜C05 は同じ OU を3つの入力で見る。C05（壊れた本文）は `preferencesApi`（表 16 の C06〜C18）の形の誤りが画面で読み込みの失敗になる唯一の根拠のため残し、C03・C04 は応答の失敗と通信の失敗の代表として残す。重複ではない。
- C03〜C06 の失敗の表示ともう一度読み込むは、`PreferencesLoadFailure`（表 2 の C01・C02・C03）と重なる。画面の側は読み取りの回数と状態の移りを足して見るため、部品の側の C01・C02 はまとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C11 のテーマと文字の大きさを選ぶとすぐ当たる確かめと、C13 の離れると取りやめる確かめは、登録の完了の画面（`docs/pcl/frontend/registration.md` の表 12 の C01・表 13 の C08）と同じ表示の設定の口の振る舞いを別の画面で見る。画面が別のため重複とはしないが、口の側（app の表示の設定）のテストと重なる可能性がある。
- C08 の英語の利用者の画面は、`registration`（表 1 の C07）の英語の画面と重なる（言語の名前を訳さない・利用者の言語が選ばれる）。まとめる候補。 → 残した（まとめない）: 別のファイル（`registration`）の表との重なりで、このファイルの英語の確かめはこの1件。

### プリファレンスの画面（保存・保存中・離れる・漏えい・アクセシビリティ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力と操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 氏名を前後に空白のある新しい名前にし、English を選んで保存 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ ダークを選び、氏名を空白だけにして保存 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ダークを選び、氏名を 255 コードポイントにして保存 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ ダークを選び、氏名の中にタブを入れて保存 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ ダークを選び、氏名の中にゼロ幅の空白を入れて保存 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 誤りの後に氏名を 254 コードポイントにして保存 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ そのまま保存を押す |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.8 | └ 氏名を変え、ダークを選んで保存を繰り返す |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ ダークを選び、氏名で Enter、保存のボタン、Enter を続け、送信中に大を選ぶ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.10 | └ ダークを選んで保存し、答えの前に利用者のメニューからパスワードの変更の画面へ移る |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-1.11 | └ 戻ってもう一度保存し、答えの前にまた離れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.12 | └ ダークを選んだ後にトークンを更新し、次に大を選ぶ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.13 | └ 初期値の形の利用者で、氏名を変えて保存し、もう一度保存 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[保存の答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 200（保存した値は en） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 400 と `VALIDATION_FAILED`（氏名の長すぎると言語の値の誤り） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 400 と `VALIDATION_FAILED`（言語の値の誤りだけ） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 400 と `VALIDATION_FAILED`（この画面に無い欄の誤り） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 400 と `VALIDATION_FAILED`（欄の誤りなし） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 400 と別の code |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 200 で本文が壊れている（知らない文字の大きさ） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 保留の後に 200（ダーク） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.11 | └ 離れた後に 200（ダーク） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.12 | └ 離れた後に 500 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.13 | └ 次の画面の DOM が置かれた直後（効果の後片付けの前）に 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.14 | └ 1回目が 200、2回目が 500 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[保存の成功]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 英語の Toast を出し、`<html lang>` とメニューの氏名がすぐ変わる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 氏名は保存した値（前後の空白なし）を出し、保存のボタンと fieldset は同じ要素のまま、保存のボタンにフォーカス、元に戻すは disabled | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 送った本文は入れたとおり（空白を除かない）で、表示の設定の口を保存した値で1回呼ぶ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[画面での確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 値に合う誤りの文言を出し、氏名に `aria-invalid` を付けてフォーカスを移す |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 保存を送らず、見せ方（ダーク）を保つ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 254 コードポイントは送る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[サーバーの欄の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 欄の誤りを出し、最初の誤りの欄（氏名）へフォーカス、言語の誤りは fieldset の名前に含める |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 次の答えで前の誤りを消し、言語の選ばれた選択肢へフォーカス、サーバーの detail を出さない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 写せる欄が無ければ入力を確かめての知らせを出す |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[ほかの失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 保存できない旨の知らせを出し、保存のボタンにフォーカス、値と見せ方を保ち、サーバーの detail を出さない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 表示の設定の口を呼ばず、メニューの氏名は変わらない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-5 | **[保存中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 保存は1回だけ、Enter で送るとフォーカスは氏名に残る |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5.2 | └ 保存のボタンは `aria-disabled`・`aria-busy`、氏名は読み取り専用、元に戻すは disabled |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5.3 | └ 送信中の選択は無視（選択も `<html>` も変わらない） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5.4 | └ 答えの後に Toast を出し、保存した見た目が当たる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-6 | **[離れる]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 離れた後の 200 は表示の設定の口へ当て、Toast を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-6.2 | └ 離れた後の失敗は捨て、表示の設定の口を呼ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-6.3 | └ console を呼ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-7 | **[トークンの更新]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ 更新で見せ方が捨てられ `<html>` は当たっている値に戻り、フォームの選択は残る（食い違いの記録） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-7.2 | └ 次の選択で見せ方が当たり直す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-8 | **[漏えい]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-8.1 | └ ブラウザの保存に氏名・保存した氏名・アクセストークンが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-8.2 | └ アドレスに問い合わせの文字列とフラグメントが無く、道は変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-8.3 | └ console を呼ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-9 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-9.1 | └ フォームの出た画面で axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PreferencesPage saving (W7・W8)#saves, switches to English at once and shows the new name and an English toast (AC4.1.4・AC4.1.8・AC4.1.12)` [UI]
- C02〜C06: `PreferencesPage saving (W7・W8)#stops invalid names on the screen and focuses the name, keeping the preview (AC4.1.7)` [UI]（ループの4つの値と、最後の 254 コードポイントの送信を列に分けた）
- C07・C08: `PreferencesPage saving (W7・W8)#shows server field errors under the fields and focuses the first one` [UI]（2つの答えを列に分けた）
- C09・C10: `PreferencesPage saving (W7・W8)#shows the form notice when no field error can be matched` [UI]（ループの2つの答えを列に分けた）
- C11・C13・C14: `PreferencesPage saving (W7・W8)#keeps the values and preview and does not move the focus on other failures` [UI]（ループの3つの答えを列に分けた）— 段3で 500 の答え（元の C12）を消した
- C15: `PreferencesPage while saving (D10・NFR6.5)#sends PUT once, shows the saving state and ignores changes` [UI]（一連の流れのため1列にした）
- C16・C17: `PreferencesPage while saving (D10・NFR6.5)#applies a 200 that arrives after leaving, without a toast, and drops a failure` [UI]（成功と失敗の2つの流れを列に分けた）
- C18: `PreferencesPage when the login state is renewed during a preview#shows no toast for a 200 that arrives the moment the next screen is placed in the DOM, before any effect cleanup` [UI]
- C19: `PreferencesPage when the login state is renewed during a preview#records what the screen and the form show after a token refresh` [UI]
- C20: `PreferencesPage secrets and personal values (NFR2.1)#keeps the name out of the browser storage, the console and the URL` [UI]（一連の流れのため1列にした）
- C21: `PreferencesPage secrets and personal values (NFR2.1)#has no accessibility violations when ready` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02〜C06 は `checkPreferencesForm`（表 5）と、さらに共用の `validateDisplayName` のテストと入力の形が重なる（3層）。画面の側は送らないこと・見せ方の保持・フォーカスを足して見るため、代表1〜2件に絞る、まとめる候補。 → 残した（まとめない）: 1つの it のループで既に1本。代表に絞るのは列を消す案で、段4の対象外。
- 消した: C12（500。残す側は C11）。保存の失敗は `VALIDATION_FAILED` の 400 のほかは同じ分岐（保存できない旨の知らせ）を通り、400 の別の code（C11）と 500 は同じ OU。保存の 500 は C20 の2回目の答えでも通る。
- C09 と C10 は同じ OU で、写せない欄の誤りと欄の誤りなしの違い。振り分けの境界として両方の価値はあるが、まとめる候補。 → 残した（まとめない）: 1つの it のループの2つの答えで既に1本。it.each に分けるとケースの数が変わる。
- C16 と C18 は同じ「離れた後の 200 を当て、Toast を出さない」を、答えの届く時点を変えて見る。C18 は時点の競り合いの再現のテストのため、まとめる候補（消さない）。 → 残した（まとめない）: 不具合の再現（回帰）のテストのため、まとめない。
- C15 は `PreferencesForm`（表 11 の C07）と保存中の表示で重なる（表 11 を参照）。
- C07・C08 のサーバーの欄の誤りは、パスワードの変更の画面（表 15 の C13・C14）と同じ形を別の画面で見る。画面が別のため重複とはしない。

### プリファレンスの画面（表示のタイムゾーン）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み取りの値]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 保存したタイムゾーンの名前がある | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 未設定 |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作と保存の答え]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 一覧の名前を選んで保存（200 はその名前） |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 次にブラウザに合わせるを選んで保存（200 は未設定） |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 名前を選んで元に戻すを押す |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 名前を選んで保存（400 でタイムゾーンの値の誤り） |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 保存を押し、答えを保留 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 保存した名前が選ばれ、読み込んだ後に表示のタイムゾーンの提供元へ保存の名前を知らせ、読み取りは1回 | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 未設定ではブラウザに合わせるが選ばれる |  | ◯ |  |  |  |  |
| OU | OU-2 | **[保存]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 選んだ名前を本文に入れて送り、保存の答えの名前を提供元へ知らせる |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ ブラウザに合わせるは null を送り、提供元へ null を知らせる |  |  | ◯ |  |  |  |
| OU | OU-3 | **[変更と元に戻す]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ タイムゾーンの変更で元に戻すが押せ、元に戻すで未設定に戻る |  |  |  | ◯ |  |  |
| OU | OU-4 | **[拒否]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ 欄の下に誤りを出し、選択を保ち、欄へフォーカスを移し、提供元へ知らせない |  |  |  |  | ◯ |  |
| OU | OU-5 | **[保存中]** |  |  |  |  |  |  |
| OU | OU-5.1 | └ 保存中は選択の欄を disabled にし、答えの後に戻す |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PreferencesPage display time zone (BR2.15〜BR2.18)#shows the saved name and tells the provider the saved name once the screen has loaded` [UI]
- C02・C03: `PreferencesPage display time zone (BR2.15〜BR2.18)#sends the chosen name and null for the browser choice, and tells the provider the saved answer` [UI]（2回の保存を列に分けた）
- C04: `PreferencesPage display time zone (BR2.15〜BR2.18)#counts the zone as a change, and reverts it` [UI]
- C05: `PreferencesPage display time zone (BR2.15〜BR2.18)#shows a server rejection of the zone under the field, keeps the choice and does not tell the provider` [UI]
- C06: `PreferencesPage display time zone (BR2.15〜BR2.18)#disables the select while saving` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 の欄の下の誤りと `aria-invalid` は `TimeZoneSelect`（表 8 の C08）と、C06 は表 8 の C09 と重なる。画面の側は答えから欄への写しと提供元へ知らせないことを足して見るため、部品の側はまとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数と画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C02・C03 の送る本文は、`preferencesApi`（表 16 の C20）とタイムゾーンの名前を送る確かめで重なる。層が違う（画面の値の受け渡しと API の本文の形）。

## パスワードの変更の画面（`PasswordChangePage`・`usePasswordChangeForm`）

偽のサーバーに fetch を差し替え、ApiClient とログイン状態（auth の本物の状態）、共用の確かめの関数は本物で動かすテストです。どの列も、ログインした利用者（トークンの更新が成功）で `/me/password` を開いてから始めます。

### パスワードの変更の画面

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力（今・新しい・確かめ）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 何も入れない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 今のパスワードが空 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 新しいパスワードと確かめが空 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 新しいパスワードが 11 文字 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 新しいパスワードが 73 バイト（全角 24 文字＋半角1文字） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 確かめが別の値 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 今のパスワードは短い値、新しいパスワードが 12 文字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 今のパスワードは短い値、新しいパスワードが 72 バイト（全角 24 文字） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 今のパスワードは短い値、新しいパスワードが絵文字 12 個 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 正しい3つの値 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[変更の答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 204 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 400 と `PASSWORD_CURRENT_MISMATCH` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 400 と `VALIDATION_FAILED`（新しいパスワードの短すぎると確かめの不一致） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 400 と `VALIDATION_FAILED`（この画面に無い欄の誤りだけ） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 500 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 保留（送信中のまま） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 保留の後に、利用者のメニューからプリファレンスの画面へ移り、その読み込みの要求の後に 204 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 保留の後に、プリファレンスの画面へ移り、その DOM が置かれた直後（効果の後片付けの前）に 204 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ 1回目が 500、2回目が 204 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[送信中の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 変更のボタンをもう一度押し、確かめの欄で Enter、新しいパスワードに打つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[開いた時]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出しと3つの空の欄を出し、トークンの更新のほかに API を呼ばない（設定の API も呼ばない） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[画面での確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 値に合う誤りの文言を出し、その欄に `aria-invalid` を付け、フォーカスを移す |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 変更を送らず、新しいパスワードの値が残る |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 境界の値は送り、今のパスワードの規則は当てない（送った本文が入れたとおり） |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[成功]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 変更した旨の Toast を出し、3つの欄を空にし、変更のボタンにフォーカス |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ ログインしたまま（ログインの画面に移らず、道も変わらず、トークンの更新は最初の1回だけ） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[今のパスワードの不一致]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 今のパスワードの欄に誤りを結び、フォーカスを移し、3つの値が残る |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ ログインしたまま（トークンの更新は最初の1回だけ）、サーバーの detail を出さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[サーバーの欄の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 欄ごとの誤りを出し、最初の誤りの欄へフォーカスを移す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 写せる欄が無ければ入力を確かめての知らせを出す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-6 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 変更できない旨の知らせを出し、値が残り、変更のボタンにフォーカス、サーバーの detail を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-7 | **[送信中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ 変更の要求は1回だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-7.2 | └ ボタンは変更中の文言で `aria-disabled`、3つの欄は読み取り専用で、打っても値が変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-7.3 | └ フォーカスは確かめの欄に残る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-8 | **[離れる]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-8.1 | └ 離れた後の答えでは Toast を出さず、console を呼ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-9 | **[漏えい]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-9.1 | └ 入れた時・失敗の後・成功の後のどれでも、ブラウザの保存にパスワードが無く、アドレスに問い合わせの文字列とフラグメントが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-9.2 | └ console を呼ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-10 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-10.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PasswordChangePage#opens without calling the API and shows three empty fields (NFR6.4)` [UI]
- C02〜C05・C07: `PasswordChangePage#stops %j on the screen and focuses the %s field (AC5.1.3)`（it.each の5件） [UI] — 2巡目 段3 で、絵文字 11 個の行（元の C06）を消した
- C08〜C10: `PasswordChangePage#sends 12 code points, 72 bytes and 12 emoji, and does not check the current password rules` [UI]（ループの3つの値を列に分けた）
- C11: `PasswordChangePage#empties the fields, shows a toast and stays logged in on success (AC5.1.8)` [UI]
- C12: `PasswordChangePage#links the current password mismatch to its field and stays logged in (AC5.1.6・AC5.1.7・NFR9.3)` [UI]
- C13・C14: `PasswordChangePage#shows server field errors, or the form notice when none can be matched` [UI]（2つの答えを列に分けた）
- C15・C16: `PasswordChangePage#shows the notice and keeps the values for %s`（it.each の2件: 500・通信の失敗） [UI]
- C17: `PasswordChangePage#sends POST once while sending and shows the sending state (NFR6.5)` [UI]
- C18: `PasswordChangePage#drops the answer when the screen is left while sending` [UI]
- C19: `PasswordChangePage#drops the answer that arrives the moment the next screen is placed in the DOM, before any effect cleanup` [UI]
- C20: `PasswordChangePage#keeps the passwords out of the browser storage, the URL and the console (NFR9.1)` [UI]（3つの時点を続けて確かめる一連の流れのため1列にした）
- C21: `PasswordChangePage#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02〜C10 は `checkPasswordChangeForm`（表 6 の C02〜C11）と、さらに共用の `validatePassword` のテストと、入力の境界が重なる。画面の側は送らないこと・フォーカス・値の保持を足して見るが、境界の値（C04〜C06・C08〜C10）は3層で同じ組を見ている。画面の側は代表（空・短い・不一致）に絞り、バイトと絵文字の境界は共用の関数に任せる、まとめる候補。 → 残した（まとめない）: 画面の側の C02〜C07 は既にある it.each で、代表に絞るのは列を消す案で、段4の対象外。
- C18 と C19 は同じ「離れた後の答えを捨てる」の OU を、答えの届く時点だけを変えて見る。C19 は時点の競り合いを確実に起こすための再現のテストで、どちらも離れた時の競り合いの不具合に当たるため、消さずにまとめる候補（`it.each` で時点だけを変える形）。[要確認: C18 の時点（後片付けの後）を C19 が覆うか] → 残した（まとめない）: 離れた時の競り合いの不具合の再現（回帰）のテストのため、まとめない。
- C15・C16 の2件は同じ OU。失敗の振り分けは同じ文言のため、まとめる候補。 → 残した（まとめない）: 既に1つの it.each（500・通信の失敗）にまとまっている。
- C17 は `PasswordChangeForm`（表 7 の C04）と送信中の表示で重なる（表 7 を参照）。
- C12 の「ログインしたまま・トークンを更新しない」は、`preferencesApi`（表 16 の C28）と同じ狙いを画面の経路で見る。画面の側はログイン状態とログインの画面に移らないことを見るため、層の価値がある。
- 消した（2巡目 段3）: C06（新しいパスワードが絵文字 11 個で止まる）は、C04（11 文字で止まる）に含まれる。画面は `validateNewPassword` の結果（短すぎる）で止め、文言・`aria-invalid`・フォーカス・送らないことは C04 と同じ分岐を通る。絵文字を1文字と数える数え方は、共用の `validatePassword.test.ts` の `validateNewPassword#counts emoji as one character each (AC3.2.4)`（`docs/pcl/frontend/shared.md`）が確かめる。絵文字 12 個を送る境界（C10）は残した。

## API

### 自分の設定の API（`preferencesApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 読み取り（GET） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 保存（PUT）に5つの値のほかの項目を足す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ パスワードの変更（POST）に3つの値のほかの項目を足す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[成功の本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 読み取りの本文に5つの値のほかの項目が混ざる |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 保存の本文に5つの値のほかの項目が混ざる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 保存したタイムゾーンの名前（読み取り） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 保存したタイムゾーンの名前（保存） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 64 文字のタイムゾーンの名前（読み取り） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ パスワードの変更の 204 の空の本文 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[壊れた本文（読み取り）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 言語が知らない値 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ テーマが大文字で始まる値 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 文字の大きさが知らない値 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 氏名が数 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ タイムゾーンが数 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ タイムゾーンが真偽 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ タイムゾーンが配列 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ タイムゾーンが 65 文字 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ タイムゾーンの項目が無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 氏名とタイムゾーンの項目が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ 本文が配列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.12 | └ 本文が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.13 | └ 保存の本文が JSON でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[失敗の応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 保存が 400 と `VALIDATION_FAILED`（項目ごとの誤りあり） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.2 | └ パスワードの変更が 400 と `PASSWORD_CURRENT_MISMATCH` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-4.3 | └ 読み取りが 500 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.4 | └ 読み取りの通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.5 | └ 読み取りが 401 と `AUTHENTICATION_REQUIRED`、更新の後は 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[要求の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ メソッドと道（GET・PUT は設定の道、POST はパスワードの道） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 保存の本文は5つの値だけで、JSON の Content-Type |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ パスワードの変更の本文は3つの値だけ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Authorization と Accept-Language は ApiClient が付ける値だけ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 保存の本文にタイムゾーンの名前を入れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[成功の読み取り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 5つの値だけを返す |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ タイムゾーンの名前を読み、未設定は null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ パスワードの変更は undefined で終わる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 形の誤り（`PreferencesShapeError`）を投げる |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[失敗の受け渡し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 状態コード・code・problem の項目ごとの誤りをそのまま渡す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 500 を応答の失敗として渡す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 通信の失敗として渡す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[トークンの更新]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 1回だけ更新して送り直し、成功を返し、未認証の扱いを呼ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.2 | └ 更新せず、未認証の扱いを呼ばず、要求は1回だけ（更新の道を呼ばない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `preferencesApi#sends GET, PUT with only the five values and POST with only the three passwords` [UI]（3つの要求を列に分けた）
- C04・C05: `preferencesApi#returns only the five values of a successful answer` [UI]（2つの要求を列に分けた）
- C06〜C18: `preferencesApi#throws a shape error for values outside the allowed ones or a broken body` [UI]（ループの12件と保存の1件を列に分けた）
- C19〜C21: `preferencesApi#reads and sends a saved zone name, and null as unset` [UI]（3つの呼び出しを列に分けた）
- C22: `preferencesApi#treats an empty 204 as a successful password change` [UI]
- C23・C24: `preferencesApi#passes 400 errors with the code and the problem as they are` [UI]（2つの要求を列に分けた）
- C25・C26: `preferencesApi#passes 500 and network failures as ApiError` [UI]（2つの入力を列に分けた）
- C27: `preferencesApi#refreshes once on 401 AUTHENTICATION_REQUIRED and sends the request again` [UI]
- C28: `preferencesApi#does not refresh the tokens for 400 PASSWORD_CURRENT_MISMATCH (NFR9.3)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C24 と C28 は同じ入力（パスワードの変更が 400 と `PASSWORD_CURRENT_MISMATCH`）で、OU が別（受け渡しと、更新しないこと）。1つのテストにまとめられる（まとめる候補）。 → 残した（まとめない）: OU が別の2つの it で、1つにするとケースの数が減る。
- C27 の 401 の更新と送り直しは、ApiClient の振る舞いで、`src/shared/api-client/` の自分のテスト（`apiClient.test.ts`）と重なる可能性がある。この機能の道でも効くことの確かめとして残すか、まとめる候補。[要確認: 共用の ApiClient のテストで 401 の更新と送り直しを確かめているか] → 残した（まとめない）: 別のファイル（共通の部品 `apiClient.test.ts`）との重なりで、この機能の道で効くことの確かめは残す。
- C13（65 文字は形の誤り）と C21（64 文字は受け付ける）は境界の組で、両方要る。
- 名前の「未設定は null」は、OU-2.2 で読み取りの値として確かめるが、テストの名前のとおりの「null を送る」確かめは C01〜C03 の保存の本文（null の値）で暗に満たされる。
