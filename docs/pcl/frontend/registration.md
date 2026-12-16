# 登録の完了の画面（registration）のテストの PCL

`frontend/src/features/registration/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。

招待のメールのリンク（フラグメントにトークン）から開く、ログイン前の公開の画面です。`RegistrationPage.test.tsx` は、`afterEach` で「console が呼ばれていない（jsdom の `Not implemented` を除く）」ことを全テストで確かめます。この確かめは各表の OU に「console の呼び出しなし」として載せます。

テストの部品 `testing/fixtures.ts` は、偽のサーバー `installFakeServer`・`deferred`・`problemResponse`・`DETAIL_MARKER` などを共通の部品（`frontend/src/shared/testing/`）から出し直します（`frontend/src/features/preferences/testing/fixtures.ts` も同じ）。段4で、`failureKind.test.ts` の中の失敗の値の組み立ての写しを共通の `apiError` に、`registrationApi.test.ts` の fetch の差し替えとログイン中の認証の手段の登録の写しを共通の `installApiFetchMock` に置き換えました（テストの条件は変えていません）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `registrationToken.test.ts` | [UI]・[Prop] |
| `failureKind.test.ts` | [UI] |
| `formProblems.test.ts` | [UI] |
| `registrationApi.test.ts` | [UI] |
| `RegistrationStatus.test.tsx` | [UI] |
| `RegistrationUnavailable.test.tsx` | [UI] |
| `RegistrationLoggedInNotice.test.tsx` | [UI] |
| `RegistrationForm.test.tsx` | [UI] |
| `RegistrationPage.test.tsx` | [UI] |

パスは `frontend/src/features/registration/` からの相対です。

## 表の目次

1. 登録の完了の画面の登録（`registration`）（5 列）
2. フラグメントからトークンを取り出す（`readRegistrationToken`）（13 列）
3. 確かめの失敗の振り分け（`verifyFailureKind`）（9 列）
4. 完了の失敗の振り分け（`completeFailureKind`）（10 列）
5. フォームの誤りを集める（`checkRegistrationForm`）（9 列）
6. 登録の完了の API（`registrationApi`）（12 列）
7. 確かめ中・読み込めないの表示（`RegistrationStatus`）（4 列）
8. 使えないリンクの表示（`RegistrationUnavailable`）（4 列）
9. ログイン中の案内（`RegistrationLoggedInNotice`）（4 列）
10. 登録の完了のフォーム（`RegistrationForm`）（13 列）
11. 登録の完了の画面（`RegistrationPage`）（開く・トークン・確かめ・ログイン中）（14 列）
12. 登録の完了の画面（`RegistrationPage`）（選択・入力の検査・送信）（13 列）
13. 登録の完了の画面（`RegistrationPage`）（完了・離れる・アクセシビリティ）（10 列）

## 重複候補の要約

- 全体で 13 枚の表・120 列（重複を消す前は 127 列。2巡目 段3 で 4 列を外した）。重複が疑われる列の組は 16 組（うち同じ層で消す候補は 3 組、ほかはまとめる候補）。段3で、消す候補の3組（`verifyFailureKind` の C10・C11、`completeFailureKind` の C10）をすべて消した。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - まとめた: テストの条件のまとめは無し。テストのファイルの中の補助の写しを、既にある共通の補助に置き換えた（`failureKind.test.ts` の `response` → `src/shared/testing/apiResponses.ts` の `apiError`、`registrationApi.test.ts` の準備 → `src/shared/testing/fakeFetch.ts` の `installApiFetchMock`。列とケースの数は変えない）。
  - 残した（まとめない）: 各表の変換メモの 17 か所。多くは、別の層（部品・純粋な関数・API の包みと画面）の表との重なり、性質ベースの例の列、列を消す・代表に絞る案（段4で消すもの（依頼で個別に挙げたもの）ではない）。
  - 辞書を引くだけの英語の確かめと、axe を別の it で何度も呼ぶものは、同じファイルの中に並んでいなかった（どのファイルも1件か、1つの it の中）。
- 2巡目 段3（重なったテストを消す・まとめる）の結果: 消した 4 列。部品ごとの英語の辞書を引くだけの列（`RegistrationStatus` の C04・C05、`RegistrationUnavailable` の C04、`RegistrationLoggedInNotice` の C04）。ja と en の鍵の組は表 1 の C04 が確かめ、画面ごとの英語の確かめ（`RegistrationPage` の表 12 の英語の画面と Accept-Language・`<html lang>`）は残した。理由は各表の変換メモに書いた。
- 目立つもの:
  - `failureKind#does not change the result by the detail, title or type of the problem` の最初の確かめ（404 `REGISTRATION_LINK_INVALID` に detail あり → unavailable）は、`sends 404 REGISTRATION_LINK_INVALID to unavailable` と結果が同じ。detail を変えても結果が変わらないことが狙いのため、detail の違う2件を並べる最後の確かめ（completeFailureKind の C11）だけで足りる。同じ層・ほぼ同じ組で、消す候補。→ 消した（同じ it の目印を足した3つの確かめ）。
  - `registrationApi#sends the token only in the body of the verify request, without an access token` と `RegistrationPage#sends the token only in the body and removes the fragment ...` は、どちらも「トークンは本文だけ、パスに出さない」を確かめる。画面の側はフラグメントを消す置き換えも見るため残し、API の側は Authorization・Accept-Language の付け方の根拠として残す。まとめる候補（本文とパスの確かめを片方に寄せる）。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
  - `RegistrationForm#shows the busy submit button and read-only fields while submitting` と `RegistrationPage#sends the completion once while busy ...` は、送信中のボタンの `aria-disabled`・`aria-busy`・フォーカスの保持・欄の読み取り専用を両方で確かめる。画面の側は二重送信が1回になることを足して見るため、部品の側の重なる確かめはまとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
  - `RegistrationStatus#shows the load failure as an alert with the reload button` ＋ `calls onReload ...` と、`RegistrationPage#shows the load failure for %s and verifies again ...` は、読み込めないの表示と再読み込みのボタンを部品と画面で重ねて確かめる。画面の側は同じトークンで確かめ直すことを足すため、部品の側の2件は1件にまとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。部品の側の2件を1件にするとケースの数が減る。
  - `formProblems#returns the message key of a single problem`（短いパスワード）と `RegistrationPage#does not send for 11 code points ...` は、同じ入力の境界を純粋な関数と画面で重ねる。画面の側は送らない・フォーカス・値の保持を足して見るため、層の違う価値がある。まとめる候補にとどめる。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。

## 表

## 登録・純粋な関数・API

### 登録の完了の画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |
| IN | IN-1.1 | └ 登録の定義（機能の id・道・サイドバー・利用者のメニュー） | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ アプリシェルの登録の検査（単独、および auth・dsl・invitation と合わせて） |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 文言の ja・en の一覧 |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 道の画面を Suspense の中で描く（英語の画面、確かめの API は en の招待を返す） |  |  |  |  | ◯ |
| OU | OU-1 | **[道]** |  |  |  |  |  |
| OU | OU-1.1 | └ 機能の id は `registration`、道は `/register` の1つ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ レイアウトは STANDALONE、公開（PUBLIC）、ロールの指定なし | ◯ |  |  |  |  |
| OU | OU-2 | **[メニュー]** |  |  |  |  |  |
| OU | OU-2.1 | └ サイドバー・利用者のメニュー・ログイン状態の提供を持たない |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 管理者のサイドバーの項目を選んでも空 |  | ◯ |  |  |  |
| OU | OU-3 | **[検査]** |  |  |  |  |  |
| OU | OU-3.1 | └ 単独でも、ほかの機能と合わせても例外を出さない |  |  | ◯ |  |  |
| OU | OU-4 | **[文言]** |  |  |  |  |  |
| OU | OU-4.1 | └ ja と en の鍵の組が一致し、決まった件数 |  |  |  | ◯ |  |
| OU | OU-4.2 | └ すべての鍵が `registration.` で始まり、値が空でない |  |  |  | ◯ |  |
| OU | OU-4.3 | └ 有効期限の長さ（数字と時間の単位）と HTML のタグを含まない |  |  |  | ◯ |  |
| OU | OU-5 | **[遅延読み込みの画面]** |  |  |  |  |  |
| OU | OU-5.1 | └ フォームが出る |  |  |  |  | ◯ |
| OU | OU-5.2 | └ 言語の選択肢はそれぞれの言語の名前で出て、招待の言語（en）が選ばれている |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `registration feature#registers /register as a public standalone screen without a role` [UI]
- C02: `registration feature#has no sidebar or user menu items` [UI]
- C03: `registration feature#passes the checks of the application shell together with the other features` [UI]
- C04: `registration feature#has every message in Japanese and in English, not empty, with keys starting with registration.` [UI]
- C05: `registration feature#loads the screen lazily and names the languages in their own language on an English screen` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 の「言語の選択肢をそれぞれの言語の名前で出す」は、`RegistrationForm#draws the three choices as named fieldsets with lang only on the language options`（表 10 の C05）と重なる。C05 は遅延読み込みの確かめが主で、言語の名前は付けたしの確かめのため、まとめる候補。 → 残した（まとめない）: 別のファイル（`RegistrationForm`）の表との重なり。
- C04 の OU-4.3（有効期限の長さを書かない）は、`RegistrationUnavailable#does not show the token, an email address or the length of validity`（表 8 の C03）と同じ狙いを、文言の一覧と描いた表示の両方で見る。層（文言の定義と描画）が違うため、重複とはしない。

### フラグメントからトークンを取り出す（`readRegistrationToken`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[フラグメントの形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 先頭に `#` あり、`token=` の値だけ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 先頭に `#` なし、`token=` の値だけ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ほかの鍵の間に `token` がある |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 名前が `token` で始まる別の鍵（`tokens`）が先にある |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 値が URL の符号化（`+`・`=`・`&` を含む）で書かれている |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[トークンが無い・空]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 空の文字列 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ `#` だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ `token=` の値が空 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ `token` に `=` が無い |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ ほかの鍵だけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[壊れた符号化]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ UTF-8 の途中で切れたパーセント符号 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.2 | └ 16 進でないパーセント符号 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ encodeURIComponent で符号化できる空でない任意の文字列（fast-check） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ トークンの値を返す | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 符号化を戻した値を返す |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ undefined を返す |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01・C02: `readRegistrationToken#reads the token with or without the leading hash` [UI]（2つの入力を列に分けた）
- C03・C04: `readRegistrationToken#reads the token among other keys` [UI]（2つの入力を列に分けた）
- C05: `readRegistrationToken#decodes the URL encoding of the value` [UI]
- C06〜C10: `readRegistrationToken#returns undefined when the token is missing or empty` [UI]（5つの入力を列に分けた）
- C11・C12: `readRegistrationToken#returns undefined for a broken percent encoding` [UI]（2つの入力を列に分けた）
- C13: `readRegistrationToken#restores any non-empty value encoded with encodeURIComponent` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 は C13（性質ベース）に含まれる（`+`・`=`・`&` を含む値は任意の文字列の一例）。性質ベースのテストは決まりで必要なため残し、C05 は読みやすい代表例として残す価値もある。まとめる候補にとどめる。 → 残した（まとめない）: 性質ベースのテストの例の列。1件減らすとケースの数が減る。
- 画面の側の空のトークン・トークンなし（表 11 の C04〜C06）は、この関数の C06・C08・C10 と同じ入力の形を画面の経路で見る（API を呼ばないことが主の確かめ）。

### 確かめの失敗の振り分け（`verifyFailureKind`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答の失敗]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 404 と `REGISTRATION_LINK_INVALID` | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 404 と別の code |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 404 で code なし |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 400・401・403・429・500・503 と `VALIDATION_FAILED` |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 400・401・403・429・500・503 で code なし |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 400 と `REGISTRATION_LINK_INVALID` |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[応答でない失敗]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 通信の失敗 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ ApiError でない Error |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ undefined |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[振り分け]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `unavailable` | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `loadFailed` |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `verifyFailureKind#sends 404 REGISTRATION_LINK_INVALID to unavailable` [UI]
- C02・C03: `verifyFailureKind#sends 404 with another code or without a code to loadFailed` [UI]（2つの入力を列に分けた）
- C04〜C09: `verifyFailureKind#sends the other statuses, network failures and unknown values to loadFailed` [UI]（C04・C05 は状態コードの6件をループで回す。code の有無で列を分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C10・C11（`completeFailureKind#does not change the result by the detail, title or type of the problem` の中で verifyFailureKind を呼ぶ2件。残す側は C01・C05 と、完了の側の C11）。`verifyFailureKind` は problem の detail・title・type を読まず、C10 は C01、C11 は C05 の 500 と同じ分岐を通る。目印で結果が変わらないことは完了の側の C11 が確かめる。

### 完了の失敗の振り分け（`completeFailureKind`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答の失敗]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 404 と `REGISTRATION_LINK_INVALID` | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 400 と `VALIDATION_FAILED` |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 400 と別の code |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 400 で code なし |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 404 と `VALIDATION_FAILED` |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 404 で code なし |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 401・403・409・429・500・503 と `REGISTRATION_LINK_INVALID` |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.9 | └ 404 と `REGISTRATION_LINK_INVALID` で、detail だけが違う2件 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[応答でない失敗]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 通信の失敗 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ null |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[振り分け]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `unavailable` | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `validationFailed` |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `submitFailed` |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.4 | └ detail が違っても同じ結果 |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `completeFailureKind#sends 404 REGISTRATION_LINK_INVALID to unavailable and 400 VALIDATION_FAILED to validationFailed` [UI]（2つの入力を列に分けた）
- C03〜C06: `completeFailureKind#sends 400 and 404 with another code or without a code to submitFailed` [UI]（4つの入力を列に分けた）
- C07〜C09: `completeFailureKind#sends the other statuses and network failures to submitFailed` [UI]（C07 は状態コードの6件をループで回す）
- C11: `completeFailureKind#does not change the result by the detail, title or type of the problem` [UI] — 段3で、目印を足した 400 の確かめ（元の C10）と verifyFailureKind の2件を消し、この1件だけが残る

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C10（400 `VALIDATION_FAILED` に目印を足す。残す側は C02 と C11）。`completeFailureKind` は problem の目印を読まず、C02 と同じ分岐を通る。
- 完了の側には「Error」「undefined」の入力が無く（null だけ）、確かめの側には null が無い。振り分けの既定の枝の確かめとしてはどちらも足りるが、入力の種類がそろっていない。

### フォームの誤りを集める（`checkRegistrationForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 正しい値（氏名・12 文字以上のパスワード・一致する確かめ） | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 氏名が空白だけ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ パスワードが 11 文字（確かめは一致） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 確かめが別の値 |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 氏名が 255 コードポイント・パスワードと確かめが空 |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-1.6 | └ パスワードが 73 バイト（全角 24 文字＋半角1文字）・確かめが空 |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ すべて空 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 氏名に改行・パスワードと確かめが短く別の値 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.9 | └ 氏名が 255 コードポイント・パスワードが 73 文字・確かめが別の値 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[誤り]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 誤りなし・最初の欄なし | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 氏名の必須の鍵、最初の欄は氏名 |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ パスワードが短いの鍵、最初の欄はパスワード |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 確かめの不一致の鍵、最初の欄は確かめ |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 氏名が長い・パスワードの必須・確かめの必須の3つの鍵、最初の欄は氏名 |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 最初の欄はパスワード（氏名に誤りが無いとき） |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[文言]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 集めた鍵が 8 件以上あり、すべて ja と en の文言を持つ |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `checkRegistrationForm#returns no problems for valid values` [UI]
- C02・C03: `checkRegistrationForm#returns the message key of a single problem` [UI]（2つの入力を列に分けた）
- C04: `checkRegistrationForm#returns the mismatch key for a different confirmation` [UI]
- C05・C06: `checkRegistrationForm#chooses the first field in the order of name, password and confirmation` [UI]（2つの入力を列に分けた）
- C07〜C09: `checkRegistrationForm#uses only keys that have ja and en messages` [UI]（3つの入力の鍵をまとめて確かめるため、OU-2.1 は3列に付けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（同じ層の中では）。画面の側の入力の検査（表 12 の C03〜C09）と、C02・C03・C04 の入力の形が重なる。画面の側は送らない・フォーカス・値の保持・表示の文言を足して見るため、層の違う価値がある（まとめる候補）。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
- 73 バイトの上限は C06 で「最初の欄がパスワード」だけを見ていて、出る鍵（長すぎる）は確かめていない。[要確認: パスワードが長すぎるの鍵が `registration.password.tooLong` などで返ること。画面の側の表 12 の C04 が文言で確かめている]
- C09 の確かめ（73 文字）が出す鍵の中身は、C07〜C09 の OU-2.1 でしか見ていない。

### 登録の完了の API（`registrationApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 確かめと完了の道の定数 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[確かめ（verify）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログイン中（アクセストークンあり）、言語の解決は en、200 の正しい本文 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 200 の本文に知らない項目がある |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 200 の本文の言語が知らない値 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 200 の本文のメールアドレスが文字列でない |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 200 の本文が配列 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 200 の本文が JSON でない |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 404 と `REGISTRATION_LINK_INVALID` |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ 401（更新の口は成功を返す） |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[完了（complete）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 7 項目に知らない項目を足した要求、204 の空の応答 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ 400 と `VALIDATION_FAILED` |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ 500 で code なし |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.4 | └ 通信の失敗（fetch が投げる） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 2つの道がトークンなしの道の一覧に入っている | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ POST で `/api/registration/verify`、本文はトークンだけ、JSON の Content-Type |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ POST で `/api/registration/complete`、本文は決まった 7 項目だけ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ パスにトークンが入らない |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ Authorization を付けない |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.5 | └ Accept-Language は ApiClient が画面の言語（en）で付ける |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[応答の読み取り]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ メールアドレスと言語だけを返す |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 完了は undefined で終わる |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 壊れた本文は通信の失敗（`network`）として返す |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ 失敗の状態コードと code をそのまま返す（code が無ければ状態コードだけ） |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3.5 | └ 通信の失敗をそのまま返す |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[401]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ トークンの更新を呼ばず、要求は1回だけ |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `registrationApi#uses the same paths as the tokenless API paths of ApiClient` [UI]
- C02: `registrationApi#sends the token only in the body of the verify request, without an access token` [UI]
- C03: `registrationApi#returns only the email and language of the invitation` [UI]
- C04〜C07: `registrationApi#treats a malformed verify body as a network failure` [UI]（4つの入力を列に分けた）
- C08: `registrationApi#sends only the seven items in the complete request and accepts an empty 204` [UI]
- C09・C10: `registrationApi#passes the status and code of a failure as they are` [UI]（確かめの 404 を C09、完了の 400 と 500 を C10 に分けた。C10 は同じ口の2件をまとめた）
- C11・C12: `registrationApi#does not refresh the token on 401 and reports a network failure as it is` [UI]（2つの入力を列に分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 の OU-2.1・OU-2.3 は、`RegistrationPage#sends the token only in the body and removes the fragment ...`（表 11 の C03）と重なる。画面の側はフラグメントを消す置き換えを見るのが主。まとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C02 の OU-2.4（Authorization を付けない）は、`RegistrationPage#shows the notice without verifying, and verifies once after logging out`（表 11 の C12）でも確かめる。画面の側はログアウトの後の確かめの文脈のため、価値は別。

### 確かめ中・読み込めないの表示（`RegistrationStatus`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[種類]** |  |  |  |  |
| IN | IN-1.1 | └ 確かめ中（verifying） | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ 読み込めない（loadFailed） |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[画面の言語]** |  |  |  |  |
| IN | IN-2.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |
| IN | IN-3.1 | └ 再読み込みのボタンを押す |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |
| OU | OU-1.1 | └ 確かめ中の文言を status で出し、alert とボタンを出さない | ◯ |  |  |  |
| OU | OU-1.2 | └ 読み込めないの文言を alert で出し、再読み込みのボタンを出す |  | ◯ |  |  |
| OU | OU-2 | **[操作の受け渡し]** |  |  |  |  |
| OU | OU-2.1 | └ onReload を1回呼ぶ |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationStatus#shows the checking text as a status while verifying` [UI]
- C02: `RegistrationStatus#shows the load failure as an alert with the reload button` [UI]
- C03: `RegistrationStatus#calls onReload when the reload button is pressed` [UI]
- C06: `RegistrationStatus#has no accessibility violations in both kinds` [UI]（2つの種類を続けて見るため1列にした）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C03 は同じ入力（読み込めない・日本語）で、C03 は押す操作を足しただけ。C02 の確かめ（alert とボタンの存在）は C03 の前提にもなるため、1件にまとめる候補。 → 残した（まとめない）: 確かめる OU が違う2つの it（表示と、押すと onReload を呼ぶ）で、1つにするとケースの数が減る。
- C02・C03 は `RegistrationPage#shows the load failure for %s and verifies again with the same token`（表 11 の C08〜C10）とも重なる。画面の側は同じトークンで確かめ直すことを足して見る。
- C04 は `RegistrationPage#shows the checking status in the screen language before the invitation is known`（表 11 の C02）と重なる（英語の確かめ中の文言）。画面の側は招待の言語に切り替わる流れを見るため、まとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C06 はアクセシビリティの確かめ（部品ごとに1件の決まり）のため、残す。
- 消した（2巡目 段3）: C04・C05（英語の画面の確かめ中・読み込めないの文言とボタン）は、`registration feature#has every message in Japanese and in English, not empty, with keys starting with registration.`（表 1 の C04。ja と en の鍵の組の一致・空でないこと）に含まれる。部品は `registration.verifying`・`registration.loadFailed`・`registration.reload` の鍵を引くだけで、言語で書式や振る舞いを変えない。英語の確かめ中の文言は、画面の側の表 11 の C02 も確かめる。

### 使えないリンクの表示（`RegistrationUnavailable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面の言語]** |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |
| IN | IN-2.1 | └ ログインの画面へのリンクを押す |  | ◯ |  |  |
| OU | OU-1 | **[表示]** |  |  |  |  |
| OU | OU-1.1 | └ 理由によらない同じ警告を alert で出し、フォームを出さない | ◯ |  |  |  |
| OU | OU-1.2 | └ ログインの画面への画面の中のリンク（`/login`）で、ボタンを出さない |  | ◯ |  |  |
| OU | OU-2 | **[移動]** |  |  |  |  |
| OU | OU-2.1 | └ リンクを押すと `/login` へ移る |  | ◯ |  |  |
| OU | OU-3 | **[漏えい]** |  |  |  |  |
| OU | OU-3.1 | └ 表示にトークン・メールアドレス（`@`）・有効期限の長さを含まない |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationUnavailable#shows the same warning for every reason as an alert` [UI]
- C02: `RegistrationUnavailable#links to the login page with an in-app link, not a button` [UI]
- C03: `RegistrationUnavailable#does not show the token, an email address or the length of validity` [UI]
- C05: `RegistrationUnavailable#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の「理由によらず同じ」は、部品が理由を受け取らないため部品の側では言い切れず、`RegistrationPage#shows the same unavailable display for 404 whatever the detail says`（表 11 の C07）が detail の違う2件を比べて裏付ける。C01 と表 11 の C07 は表示の存在とフォームを出さないことで重なる。まとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C02 のリンクの `href` は、表 11 の C07 でも確かめる。
- 消した（2巡目 段3）: C04（英語の警告とリンクの文言）は、`registration feature#has every message in Japanese and in English, not empty, with keys starting with registration.`（表 1 の C04。ja と en の鍵の組の一致・空でないこと・有効期限の長さと HTML の印を含まないこと）に含まれる。部品は `registration.unavailable`・`registration.toLogin` の鍵を引くだけで、言語で書式や振る舞いを変えない。

### ログイン中の案内（`RegistrationLoggedInNotice`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |
| IN | IN-1.1 | └ ログアウト中でない | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ ログアウト中 |  |  | ◯ |  |
| IN | IN-2 | **[画面の言語]** |  |  |  |  |
| IN | IN-2.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |
| IN | IN-3.1 | └ 「ログアウトして続ける」と「ホームへ戻る」を押す |  | ◯ |  |  |
| IN | IN-3.2 | └ ログアウト中のボタンをクリックと Enter で押す |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |
| OU | OU-1.1 | └ 案内を status で出し、alert を出さない | ◯ |  |  |  |
| OU | OU-2 | **[操作の受け渡し]** |  |  |  |  |
| OU | OU-2.1 | └ onLogout と onHome をそれぞれ1回呼ぶ |  | ◯ |  |  |
| OU | OU-2.2 | └ ログアウト中のボタンは `aria-disabled`・`aria-busy` で、disabled ではない |  |  | ◯ |  |
| OU | OU-2.3 | └ 押しても onLogout を呼ばず、フォーカスが残る |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationLoggedInNotice#shows the notice as an information status, not as an alert` [UI]
- C02: `RegistrationLoggedInNotice#passes the two buttons up` [UI]
- C03: `RegistrationLoggedInNotice#makes the logout button busy while logging out, keeps focus and ignores presses` [UI]
- C05: `RegistrationLoggedInNotice#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（同じ層の中では）。C02 の2つのボタンは、画面の側の表 11 の C12（ログアウトして続ける）・C14（ホームへ戻る）でも押す。画面の側は API の呼び出しの数と移動を見るため、価値は別。
- 消した（2巡目 段3）: C04（英語の案内と2つのボタンの文言）は、`registration feature#has every message in Japanese and in English, not empty, with keys starting with registration.`（表 1 の C04。ja と en の鍵の組の一致・空でないこと）に含まれる。部品は `registration.loggedIn.*` の鍵を引くだけで、言語で書式や振る舞いを変えない。

### 登録の完了のフォーム（`RegistrationForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値と状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 初期の値（氏名はメールアドレス、パスワードは空、ja・system・md）、誤りなし、送信中でない | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ パスワードと確かめに誤りの鍵（短い・不一致） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 送信中 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 失敗の知らせ（validationFailed、日本語） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 失敗の知らせ（submitFailed、英語） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ フォーカスの先の指定（氏名・パスワード・確かめ・失敗の知らせのどれか、知らせは submitFailed） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.7 | └ 氏名の誤りと失敗の知らせ（validationFailed） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ パスワード・確かめ・氏名に打ち、送信のボタンを押す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ テーマ・文字の大きさを押し、言語を矢印のキーで選ぶ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 送信中のボタンを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1 | **[欄の属性]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ フォームは名前付きで `novalidate` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ メールアドレスは読み取り専用・type email・autocomplete username・disabled ではない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 2つのパスワードの欄は type password・autocomplete new-password |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 打つ前から長さの案内（パスワード）と氏名の案内が説明として付く |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[操作の受け渡し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 打った値と送信を上へ渡す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 選んだテーマ・文字の大きさ・言語を上へ渡す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 誤りの欄は `aria-invalid` で、誤りの文言が説明として付き、値が残る |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 誤りの無い欄に `aria-invalid` を付けない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[表示の設定の選択肢]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 見出し・言語・テーマ・文字の大きさの名前付きの fieldset |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ `lang` は言語の選択肢にだけ付く |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 初期の値が選ばれ、選ぶと反映される旨の案内がある |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[送信中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ ボタンは `aria-disabled`・`aria-busy` で、disabled ではない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 氏名とパスワードの欄は読み取り専用、選択肢は disabled ではない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5.3 | └ 押しても送信を渡さず、フォーカスが残る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-6 | **[失敗の知らせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ フォームの上に alert で、種類と言語に合う文言を出す |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-7 | **[フォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ 描いた後に指定の先へフォーカスを移し、onFocusHandled を1回呼ぶ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-8 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-8.1 | └ 誤りと失敗の知らせのある状態で axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationForm#shows the email as a read-only username field that is not disabled (AC3.2.16)` [UI]
- C02: `RegistrationForm#uses new-password for both password fields and shows the length hint before typing` [UI]
- C03: `RegistrationForm#passes typing and the submit up` [UI]（打つ・押すの一連の操作のため1列にした）
- C04: `RegistrationForm#ties the errors to the fields as text and keeps the values` [UI]
- C05: `RegistrationForm#draws the three choices as named fieldsets with lang only on the language options` [UI]（描画の確かめと3つの選択の操作を1列にした）
- C06: `RegistrationForm#shows the busy submit button and read-only fields while submitting` [UI]
- C07・C08: `RegistrationForm#shows a failure notice as an alert above the form` [UI]（2つの種類を列に分けた）
- C09〜C12: `RegistrationForm#moves focus to %s after rendering and reports it`（it.each の4件: 氏名・パスワード・確かめ・失敗の知らせ） [UI]
- C13: `RegistrationForm#has no accessibility violations with errors and a failure notice` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は `RegistrationPage#sends the completion once while busy, keeping focus and the body`（表 12 の C13）と OU-5.1・OU-5.2・OU-5.3 が重なる。画面の側は要求が1回になることと送る本文を足すため、部品の側の確かめを減らしてまとめる候補。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C07 は `RegistrationPage#keeps the values after 400, moves focus to the notice ...`（表 13 の C03）と、C08 は表 13 の C05〜C07 と、知らせの文言の確かめで重なる。画面の側は失敗の振り分けと値の保持を足して見る。
- C12（失敗の知らせへのフォーカス）は、表 13 の C03 の「知らせにフォーカスが移る」と重なる。
- C05 の言語の `lang` 属性は、表 1 の C05 と表 12 の C02（`日本語` に lang=ja）でも確かめる。3か所で重なるため、まとめる候補。 → 残した（まとめない）: 3か所は別のファイル（登録・フォーム・画面）で、同じファイルの同じ形のテストではない。

## 登録の完了の画面（`RegistrationPage`）

共通の OU: どの列も、`afterEach` で console が呼ばれていない（トークン・パスワード・メールアドレスを含む呼び出しも無い）ことを確かめます。各表の OU-9.1 に載せます。

### 登録の完了の画面（`RegistrationPage`）（開く・トークン・確かめ・ログイン中）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[開き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ログインしていない、フラグメントに正しいトークン | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 確かめの答えを保留 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 道に問い合わせの文字列とトークンのフラグメント |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ フラグメントが無い・トークンの値が空・ほかの鍵だけ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 一度開いた後に、フラグメントの無いアドレスで開き直す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ ログイン中（トークンの更新が成功する） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.7 | └ ログイン中で、ログイン状態の提供がログアウトを持たない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[前提の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ブラウザに保存した表示の設定（テーマ・文字の大きさ） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 画面の言語は英語 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[確かめの答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 200（ja の招待） | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |
| IN | IN-3.2 | └ 200（en の招待、保留の後に返す） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 404 と `REGISTRATION_LINK_INVALID`（detail の違う2件で開き直す） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 1回目が 500 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.5 | └ 1回目が通信の失敗 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.6 | └ 1回目が 404 と別の code |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 再読み込みのボタンを押す |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-4.2 | └ 「ログアウトして続ける」を2回続けて押す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.3 | └ 「ログアウトして続ける」を押し、戻った後にもう一度押す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.4 | └ 「ホームへ戻る」を押す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[開いた画面]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出しと氏名（メールアドレス）・メールアドレスの欄、初期の選択（招待の言語・system・md） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `<html>` は招待の言語と保存した見た目、保存の値は変わらない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ アプリの名前を出し、アプリシェルのナビゲーションを出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 確かめ中の状態を画面の言語（英語）で出し、`<html lang>` も英語 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 答えの後は招待の言語（英語）の見出しのフォームを出す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[トークン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 確かめは POST で、本文はトークンだけ、パスにトークンが入らない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ フラグメントを置き換え（REPLACE）で消し、問い合わせの文字列は残す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ ブラウザの保存と画面の文字にトークン・パスワード・メールアドレス・サーバーの detail が無い |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 確かめの要求を送らず、使えないリンクを出し、フォームを出さない |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 開き直すと使えないリンクを出し、確かめは最初の1回だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[確かめの失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 使えないリンクの表示は detail によらず同じで、detail の目印を含まない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ ログインの画面へのリンク（`/login`）を出し、フォームを出さない、要求は1回 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 読み込めないの alert を出し、サーバーの detail を出さない |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.4 | └ 再読み込みで同じトークンを送り直し、フォームを出す（確かめは2回） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-4 | **[ログイン中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ログイン中の案内を出し、確かめを送らず、フラグメントは消す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ ログアウトは1回だけ送り、その後に確かめを1回だけ送る（Authorization なし、本文はトークン） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.3 | └ ログアウトの口が無いときは案内に戻り、押し直せる。ログアウト・確かめは送らない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.4 | └ ホームへ移り、確かめ・ログアウトを送らない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-9 | **[共通]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-9.1 | └ console の呼び出しなし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationPage opening#shows the form in the invitation language with the initial values and the stored look (AC3.2.1)` [UI]
- C02: `RegistrationPage opening#shows the checking status in the screen language before the invitation is known` [UI]
- C03: `RegistrationPage token#sends the token only in the body and removes the fragment by replacing the entry (NFR1.1)` [UI]
- C04〜C06: `RegistrationPage token#shows the unavailable link without any request for %s (D1)`（it.each の3件: フラグメントなし・値が空・ほかの鍵） [UI]
- C07: `RegistrationPage token#shows the unavailable link after a reload, because only the address without the fragment remains` [UI]
- C08: `RegistrationPage verification failures#shows the same unavailable display for 404 whatever the detail says (NFR3.1)` [UI]（detail の違う2回の開き直しを比べるため1列にした）
- C09〜C11: `RegistrationPage verification failures#shows the load failure for %s and verifies again with the same token (D5)`（it.each の3件: 500・通信の失敗・404 と別の code） [UI]
- C12: `RegistrationPage while logged in#shows the notice without verifying, and verifies once after logging out (Q1 A)` [UI]（一連の流れのため1列にした）
- C13: `RegistrationPage while logged in#returns to the notice and lets the user press again when the provider has no logout (plan D-7)` [UI]（一連の流れのため1列にした）
- C14: `RegistrationPage while logged in#goes back to home without verifying` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C11（404 と別の code）は、`verifyFailureKind#sends 404 with another code or without a code to loadFailed`（表 3 の C02）を画面の経路で確かめる。C09・C10 と同じ OU のため、振り分けは純粋な関数に任せ、画面の側は C09（応答の失敗）と C10（通信の失敗）の2件に絞る余地がある（まとめる候補）。 → 残した（まとめない）: C09〜C11 は既に1つの it.each。絞るのは列を消す案で、段4の対象外。
- C03 は `registrationApi`（表 6 の C02）と OU-2.1 が重なる（まとめる候補。表 6 を参照）。 → 残した（まとめない）: 別の層（部品・純粋な関数・API の包みと画面）の表との重なりで、同じファイルの同じ形のテストではない。
- C08 は `RegistrationUnavailable`（表 8 の C01・C02）と表示の存在・リンクで重なる（表 8 を参照）。
- C02 は `RegistrationStatus`（表 7 の C04）と英語の確かめ中の文言で重なる（表 7 を参照）。
- C04〜C06 の入力の形は `readRegistrationToken`（表 2 の C06・C08・C10）と同じ。画面の側は要求を送らないことが主の確かめのため、価値は別。

### 登録の完了の画面（`RegistrationPage`）（選択・入力の検査・送信）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ブラウザに保存した表示の設定（ライト・小）、確かめは ja の招待 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 確かめは ja の招待、保存の値なし |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[選択の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ テーマ（ダーク）と文字の大きさ（大）を押す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 短いパスワードで送って誤りを出した後に、言語の English を押し、正しいパスワードで送る（完了は 204） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[入力の検査で送らない値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ パスワードが 11 コードポイント |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ パスワードが 73 バイト（全角 24 文字＋半角1文字） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ パスワードが絵文字 11 個 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ パスワードが空 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 確かめが別の値 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.6 | └ 氏名が 255 コードポイント |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.7 | └ 氏名が空白（半角・全角・タブ）だけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[境界の値で送る]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 氏名 254 コードポイントと、パスワード 12 コードポイント（完了は 500） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.2 | └ 氏名 254 コードポイントと、パスワード 72 バイト（全角 24 文字、完了は 500） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.3 | └ 氏名 254 コードポイントと、パスワード 絵文字 12 個（完了は 500） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5 | **[送信中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 完了の答えを保留し、送信中にボタン・Enter・テーマ・氏名の欄を操作する |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[選択の反映]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 選んだ軸だけを選んだ時に `<html>` へ当て、フォーカスは選んだ選択肢に残る | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ブラウザの保存の値は変わらない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 文字・`<html lang>`・出ている誤りが英語に切り替わり、フォーカスは English に残る |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 日本語の選択肢に `lang` が付く |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 完了の要求の Accept-Language と本文の言語が en |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[入力の検査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 値に合う誤りの文言を出す |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 完了を送らず、失敗の知らせを出さない |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.3 | └ フォーカスは `aria-invalid` の欄にあり、入れた値が残る |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 境界の値は受け付けて送り、送った本文のパスワードが入れたとおり |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-3 | **[送信中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ボタンは `aria-disabled`・`aria-busy` で、フォーカスが残る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ 氏名の欄は読み取り専用、テーマの選択は変わらず `<html>` にも当たらない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.3 | └ 完了の要求は1回だけで、本文は決まった 7 項目（初期の値のまま） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.4 | └ 完了の後にログインの画面へ移る |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-9 | **[共通]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-9.1 | └ console の呼び出しなし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationPage choices#applies only the chosen axis at the time of choosing and keeps the stored values (D7)` [UI]
- C02: `RegistrationPage choices#switches the texts, <html lang>, shown errors and Accept-Language to English (CR1, NFR8.2)` [UI]（一連の流れのため1列にした）
- C03〜C09: `RegistrationPage validation on the screen#does not send for %s, shows the error and keeps the values`（it.each の7件） [UI]
- C10〜C12: `RegistrationPage validation on the screen#accepts the boundary values of 254 code points, 12 code points, 72 bytes and 12 emoji` [UI]（ループの3つのパスワードを列に分けた。氏名 254 は3列に共通）
- C13: `RegistrationPage submitting#sends the completion once while busy, keeping focus and the body (NFR9.4)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C13 は `RegistrationForm`（表 10 の C06）と送信中の表示で重なる（表 10 を参照）。
- C03〜C09 は `checkRegistrationForm`（表 5）と入力の形で重なる（C03 と表 5 の C03、C07 と表 5 の C04、C09 と表 5 の C02）。画面の側は送らないこと・フォーカス・値の保持を足すため、まとめる候補にとどめる。C03 と C05（コードポイントで数える）、C04（バイトで数える）は境界の確かめとして層をまたいで残す価値がある。 → 残した（まとめない）: C03〜C09 は既に1つの it.each。別の層（純粋な関数）の表との重なり。
- C10〜C12 の境界の値（12 コードポイント・72 バイト・絵文字 12 個・氏名 254）は、純粋な関数の表 5 には無く、画面の側でだけ確かめている。

### 登録の完了の画面（`RegistrationPage`）（完了・離れる・アクセシビリティ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提と操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 確かめは ja の招待、正しいパスワードで送る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 送る前に English・ダーク・大を選ぶ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ログインの画面の代わりに受け渡しの値を見る部品を置く |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 保存の値（ja・ライト・標準）、確かめは en の招待、ダーク・大・日本語・English を選び、完了が 404 で使えないリンクからログインの画面へ移る |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 確かめの答えを保留し、答えの前に画面を外す |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 確かめは ja の招待、フォームが出た状態 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[完了の答え]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 204 | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 1回目が 400 と `VALIDATION_FAILED`、送り直しは 204 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 404 と `REGISTRATION_LINK_INVALID` |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 500 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 通信の失敗 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 403 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[完了]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ログインの画面に完了の案内を出し、メールアドレスの欄に入れておく | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 置き換え（REPLACE）で `/login` へ移り、問い合わせの文字列とフラグメントは空 | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 選んだ言語・テーマ・文字の大きさを保存し、`<html>` に当てる | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ ログイン・トークンの更新の要求を送らない（自動でログインしない） | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 成功の Toast を出さない（案内は1件だけ） | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 受け渡しの値はメールアドレスだけ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[完了の失敗]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 入力を確かめての知らせを出し、知らせへフォーカスを移し、値が残る |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 送り直すと完了し、完了の要求は2回 |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 使えないリンクに移り、フォームと入れたパスワードを消す |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 登録できないの知らせを出し、2つのパスワードの値が残る |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.5 | └ 画面の文字にサーバーの detail が無い |  |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.6 | └ ブラウザの保存と画面の文字にトークン・パスワード・メールアドレスが無い | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3 | **[離れる]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 完了せずに離れると、言語・テーマ・文字の大きさを保存の値に戻す |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 保存の値は変わらない |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ 外した後に届いた答えでは、言語の見せ方を置かない |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ フォームの出た画面で axe の違反なし |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-9 | **[共通]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-9.1 | └ console の呼び出しなし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationPage completion#saves the choices, hands the email to the login page and does not log in (AC3.2.5, AC3.2.17, AC3.2.18)` [UI]
- C02: `RegistrationPage completion#hands over only the email address` [UI]
- C03: `RegistrationPage completion#keeps the values after 400, moves focus to the notice and completes after sending again (AC3.2.10)` [UI]（一連の流れのため1列にした）
- C04: `RegistrationPage completion#moves to the unavailable display and drops the form after 404 (AC3.2.11)` [UI]
- C05〜C07: `RegistrationPage completion#shows the submit failure for %s and keeps the values (CR6.4, D10)`（it.each の3件: 500・通信の失敗・403） [UI]
- C08: `RegistrationPage leaving#returns the language, theme and text size to the stored values when leaving without completing (D12)` [UI]（一連の流れのため1列にした）
- C09: `RegistrationPage leaving#ignores an answer that arrives after leaving` [UI]
- C10: `RegistrationPage accessibility#has no accessibility violations on the ready screen` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 の受け渡しの値は、C01 の「メールアドレスの欄に入れておく」と一部重なる。C02 は「メールアドレスだけ」を言い切る唯一の根拠のため残す。
- C05〜C07 は同じ OU（submitFailed）を3つの入力で確かめる。振り分けは `completeFailureKind`（表 4 の C07・C08）が網羅しているため、画面の側は応答の失敗1件と通信の失敗1件に絞る余地がある（まとめる候補）。 → 残した（まとめない）: C05〜C07 は既に1つの it.each。絞るのは列を消す案で、段4の対象外。
- C03 は `RegistrationForm`（表 10 の C07・C12）と知らせの文言とフォーカスで重なる（表 10 を参照）。
- C08 の中で完了が 404 の後に使えないリンクを押す流れは、C04 と前半が重なるが、確かめる狙い（離れた後の見せ方の戻し）が違う。
- C10 は画面ごとのアクセシビリティの確かめのため、残す。
