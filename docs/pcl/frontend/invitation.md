# 招待の管理の画面（invitation）のテストの PCL

`frontend/src/features/invitation/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `focusTarget.test.ts` | [UI] |
| `inviteInput.test.ts` | [UI]・[Prop] |
| `failureMessage.test.ts` | [UI] |
| `unavailable.test.ts` | [UI] |
| `InviteDialog.test.tsx` | [UI] |
| `CancelConfirmDialog.test.tsx` | [UI] |
| `InvitationUnavailableAlert.test.tsx` | [UI] |
| `InvitationList.test.tsx` | [UI] |
| `InvitationAdminPage.test.tsx` | [UI] |
| `api/invitationApi.test.ts` | [UI] |

パスは `frontend/src/features/invitation/` からの相対です。

## 表の目次

1. 招待の管理の画面の登録（`registration`）（6 列）
2. フォーカスの行き先（`resolveFocusTarget`）（11 列）
3. 空の判定（`isBlankEmail`）（9 列）
4. 失敗の文言の鍵（`failureMessageKey`・`generalFailureKey`・`knownCode`）（16 列）
5. 使えない理由の警告の形（`unavailableNotice`・`knownReasons`）（7 列）
6. 招待の入力の Modal（`InviteDialog`）（10 列）
7. 取り消しの確かめ（`CancelConfirmDialog`）（6 列）
8. 招待を使えないときの警告（`InvitationUnavailableAlert`）（7 列）
9. 招待中の人の一覧（`InvitationList`）（19 列）
10. 招待の管理の画面（読み込み）（8 列）
11. 招待の管理の画面（招待する）（13 列）
12. 招待の管理の画面（送り直しと取り消し）（13 列）
13. 招待の管理の画面（未認証・離れる・権限なし・言語・漏えい・アクセシビリティ）（13 列）
14. 招待の管理の API（`invitationApi`）（25 列）

## 重複候補の要約

- 全体で 14 枚の表・163 列（重複を消す前は 166 列）。重複が疑われる列の組は 22 組（うち同じ層で消す候補は 3 組、ほかはまとめる候補）。段3で、消す候補の3組をすべて消した（下の3つ）。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - 消した列は無い。テストの件数は 99 のまま（`it.each` の1行を1件と数える）。
  - まとめた: 画面の権限なし（403）の3件（表 13 の C08〜C10）を、`InvitationAdminPage admin forbidden (U4)#shows the forbidden view when $when 403 ACCESS_DENIED` の it.each の3行にした（403 を返す API の関数と、そこまでの操作だけが違う）。
  - 補助の写しを共通の補助へ寄せた（確かめは変えない）: `invitationApi` の本文の無い 204 を `src/shared/testing/apiResponses` の `noContent` にした。
  - 残した（まとめない）候補: 各表の変換メモの 18 か所（まとめた: 1 か所）。多くは、別の層・別の部品の表との重なり、1つの it の中の列、性質ベースの例の列、G1 の不具合の再現のテスト。
- 2巡目 段3（重なったテストを消す・まとめる）: 消した列は無い。表 13 の C12（メールアドレスと氏名を保存・URL・console に出さない）を、すべての流れをもう一度操作する1件から、ファイルの `afterEach`（すべてのテストの後に確かめる）へ移した（設計との差は表 13 の変換メモ）。
- 目立つもの:
  - `InvitationAdminPage inviting#shows the general message inside the dialog for 403, unknown codes, 5xx and network failures` の 403（code なし）と 422（code なし）は、同じ「4xx の一般の文言」を画面で二重に確かめる（表 11 の C11・C12）。振り分けは `failureMessageKey` が受け持つため、片方は消す候補。→ 422 を消し、名前を `...for 403, 5xx and network failures` に直した。
  - `InvitationAdminPage resending and revoking#does not reload after 403, 5xx or network failures ...` の 403 と 502（表 12 の C05・C06）も、同じ OU（一般の文言・読み直さない・フォーカスが残る）。状態コードの種類の違いは純粋な関数が確かめるため、片方は消す候補。→ 502 を消し、名前を `...after 403 or network failures ...` に直した。
  - `failureMessage#does not let the detail or title change the key` の 404 の確かめ（表 4 の C13）は、`picks the message of each known code` の 404（C04）と結果が同じ。目印で鍵が変わらないことは同じ it の 418 の確かめで言えるため、消す候補。→ 消した。
  - `InvitationList#marks the highlighted row and moves focus to the requested place after drawing`（表 9 の C09〜C13）は、`resolveFocusTarget`（表 2）の行き先の決め方を描画でもう一度たどる。描画の側は代表の1〜2件と「読み込み中は移さない」に絞る、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
  - `InviteDialog` と `CancelConfirmDialog` の「送信中・取り消し中のビジーのボタン、やめるの disabled、Escape・閉じるで閉じない」と「背景では閉じない」（表 6 の C05・C06 と表 7 の C02・C04）は、同じ Modal の振る舞いを別の部品で確かめる。make-you-chic-ui の Modal の決まりを2つの包みで重ねて見ているため、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- G1（Modal が閉じ終わる前に読み直す不具合）の再現のテスト（表 11 の C08、表 12 の C12）と、401・403 の確かめ（表 13 の C01〜C04・C08〜C10）は、決まりで必要なため「まとめる候補」にとどめる。 → G1 の再現のテストは残した（まとめない）: 不具合の再現のテスト（回帰）。401 の C01〜C04 は残した（まとめない）: 1つの it の中の一連の流れを列に分けたもの。403 の C08〜C10 は、まとめた: it.each の3行にした（表 13 の変換メモ）。

## 表

## 登録・純粋な関数

### 招待の管理の画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録の定義（機能の id・道） | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ アプリシェルの登録の検査（単独、および auth・dsl と合わせて） |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ サイドバーの項目と、管理者・管理者でない利用者・ログインしていない利用者での選び出し（dsl と合わせて） |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 文言の ja・en の一覧 |  |  |  | ◯ | ◯ |  |
| IN | IN-1.5 | └ 道の画面を Suspense の中で描く（一覧の API は答えない） |  |  |  |  |  | ◯ |
| OU | OU-1 | **[道]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 機能の id は `invitation`、道は `/admin/invitations` の1つ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ レイアウトは SHELL、管理者だけ（ADMIN） | ◯ |  |  |  |  |  |
| OU | OU-2 | **[検査]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 単独でも、ほかの機能と合わせても例外を出さない |  | ◯ |  |  |  |  |
| OU | OU-3 | **[サイドバー]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 項目の id・文言の鍵・道・順の値・管理者だけ・アイコン |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 管理者には DSL の直後に出る |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 管理者でない・ログインしていない利用者には出ない |  |  | ◯ |  |  |  |
| OU | OU-4 | **[文言]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ ja と en の鍵の組が一致し、すべて `invitation.` で始まり、値が空でない |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 有効期限の長さ（`24`）と HTML のタグを含まない |  |  |  |  | ◯ |  |
| OU | OU-5 | **[遅延読み込み]** |  |  |  |  |  |  |
| OU | OU-5.1 | └ 招待の管理の画面が出る |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `invitation registration#registers the screen as an ADMIN route inside the application shell` [UI]
- C02: `invitation registration#passes the checks of the application shell together with the other features` [UI]
- C03: `invitation registration#shows the sidebar item only to an administrator, right after the DSL item` [UI]（3つの利用者の状態を続けて見るため1列にした）
- C04: `invitation registration#has every message in Japanese and in English, not empty, with keys starting with invitation.` [UI]
- C05: `invitation registration#does not put the validity period or anything shaped like an HTML tag into the messages` [UI]
- C06: `invitation registration#loads the screen lazily` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。同じ形の登録のテストは registration・preferences などにもある（機能をまたいで `describe.each` にまとめる余地がある）。 → 残した（まとめない）: 機能をまたぐ重なりで、同じファイルの同じ形のテストではない（機能をまたいではまとめない）。
- 画面でメニューを隠すことはサーバー側の判定の代わりにしない旨がテストの冒頭に書かれている。401・403 はサーバー側のテストの受け持ち。

### フォーカスの行き先（`resolveFocusTarget`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[頼まれた行き先]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 送り直しのボタン（行あり） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ メールアドレスの欄（行あり） |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 送り直しのボタン（行が無い） |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ メールアドレスの欄（行が無い） |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 見出し |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-1.6 | └ 空の案内 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 送り直しのボタン・メールアドレスの欄（一覧が空） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[一覧の状態]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 行あり・招待を使える・送り直し中でない | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 招待を使えない |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ その行を送り直し中 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 一覧が空（行なし・全件 0） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[行き先]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 送り直しのボタン | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ メールアドレスの欄 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 一覧の見出し |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ 空の案内 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `resolveFocusTarget#focuses the resend button when the row is there and can be pressed` [UI]
- C02〜C04: `resolveFocusTarget#falls back to the email cell when resend cannot be pressed` [UI]（3つの入力を列に分けた）
- C05・C06: `resolveFocusTarget#falls back to the list heading when the row is gone` [UI]（2つの入力を列に分けた）
- C07・C08: `resolveFocusTarget#focuses the heading when asked and there are rows` [UI]（2つの入力を列に分けた）
- C09〜C11: `resolveFocusTarget#focuses the empty message when the list is empty` [UI]（3つの入力を列に分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C04（メールアドレスの欄をそのまま返す）は「送り直しのボタンが押せないとき」の it の中にあるが、条件は別（押せるかに関係なく欄を頼む）。
- 一覧の部品（表 9 の C09〜C13）と画面（表 10〜12）のフォーカスの確かめは、この関数の結果が DOM に当たることを見る。

### 空の判定（`isBlankEmail`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空の文字列 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 半角の空白だけ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 全角の空白だけ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ タブ・改行・復帰・空白の混ざり |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 前後に半角の空白があるメールアドレス |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 全角の空白の後に文字 |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ メールアドレスの形でない文字列 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 改行を挟んだ文字 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.9 | └ 空白の文字（6種）だけを並べた任意の文字列（fast-check） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 空（true） | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 空でない（false、値は正規化しない） |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `isBlankEmail#treats an empty value as blank` [UI]
- C02〜C04: `isBlankEmail#treats half-width and full-width spaces, tabs and line breaks as blank` [UI]（3つの入力を列に分けた）
- C05・C06: `isBlankEmail#does not treat a value with spaces around it as blank` [UI]（2つの入力を列に分けた）
- C07・C08: `isBlankEmail#does not treat a value that is not an email address as blank (the server judges the format)` [UI]（2つの入力を列に分けた）
- C09: `isBlankEmail#treats every string made only of whitespace as blank` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C04 は C09（性質ベース、長さ 0 も含む）に含まれる。性質ベースのテストは決まりで必要なため残し、C01〜C04 は代表例として1件にまとめる候補。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。

### 失敗の文言の鍵（`failureMessageKey`・`generalFailureKey`・`knownCode`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[知っている code]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 400 と `VALIDATION_FAILED` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 409 と `INVITATION_EMAIL_REGISTERED` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 409 と `INVITATION_ALREADY_PENDING` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 404 と `INVITATION_NOT_FOUND` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 503 と `INVITATION_NOT_CONFIGURED` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[知らない code・code なし]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 403 と別の code |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 403 で code なし |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 409 で code なし |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 500 と `INTERNAL_ERROR` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 502 で code なし |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 418 で code なしに problem の目印を足す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[応答でない失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ ApiError でない Error |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[ほかの関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `generalFailureKey` に 400 と `VALIDATION_FAILED` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ `knownCode` に 400 と `VALIDATION_FAILED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.3 | └ `knownCode` に 400 と知らない code |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[failureMessageKey の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ code ごとの文言の鍵（`invitation.error.<code>`） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 使えないの一般の文の鍵 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 4xx の一般の文言の鍵（client） |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 5xx の一般の文言の鍵（server） |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 通信の一般の文言の鍵（network） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2 | **[ほかの関数の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 状態コードの種類だけで一般の鍵（client）を返し、code を見ない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 知っている code はそのまま返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 知らない code は undefined |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `failureMessage#picks the message of each known code` [UI]（5つの入力を列に分けた）
- C06〜C08: `failureMessage#uses the general client message for an unknown code or no code on a 4xx` [UI]（3つの入力を列に分けた）
- C09・C10: `failureMessage#uses the general server message on a 5xx` [UI]（2つの入力を列に分けた）
- C11・C12: `failureMessage#uses the general network message when no response came` [UI]（2つの入力を列に分けた）
- C14: `failureMessage#does not let the detail or title change the key` [UI] — 404 の確かめ（元の C13）は消した
- C15〜C17: `failureMessage#reads the general key by the kind of status only, ignoring the code` [UI]（3つの入力を列に分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C13（404 に目印を足す。残す側は C04 と C14）。`failureMessageKey` は problem の detail・title を読まず、知っている code の分岐で C04 と同じ鍵を返す。目印で鍵が変わらないことは C14 が確かめる。
- C06〜C08 は同じ OU を3つの入力で確かめる。どれも「4xx で知らない code・code なし」の代表で、境界が別ではない。まとめる候補。 → 残した（まとめない）: 1つの it の中の一連の流れ（またはループ）を列に分けたもので、it.each に分けるとケースの数が変わる。（C06〜C08 は1つの it の3つの expect）。1件にまとめるのは列を減らす案で、段4で消すものではない。

### 使えない理由の警告の形（`unavailableNotice`・`knownReasons`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[理由の一覧]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ SMTP が未設定だけ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ ベースの URL が未設定だけ |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ ベースの URL と SMTP の2つ（この順） |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 知らない理由（文字列・数・null）だけ |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 知らない値と、重複した SMTP（`knownReasons`） |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 知らない値と SMTP |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 空 |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[警告の形]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 1つの文（`single`）で、理由ごとの文言の鍵 | ◯ | ◯ |  |  |  | ◯ |  |
| OU | OU-1.2 | └ 見出しの下に、応答の順に理由を並べる（`multiple`） |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 見出しと一般の文（`unknown`）で、知らない値を出さない |  |  |  | ◯ |  |  | ◯ |
| OU | OU-1.4 | └ 知らない値と重複を落とし、知っている理由だけ1件 |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01・C02: `unavailableNotice#uses the single sentence for each known reason` [UI]（2つの入力を列に分けた）
- C03: `unavailableNotice#lists both reasons under the title in the order of the response` [UI]
- C04: `unavailableNotice#shows the general sentence when only unknown reasons come` [UI]
- C05・C06: `unavailableNotice#drops unknown values and duplicates when mixed with known ones` [UI]（`knownReasons` と `unavailableNotice` の2つの呼び出しを列に分けた）
- C07: `unavailableNotice#shows the general sentence when no reason is given` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は C01 と結果が同じで、違いは知らない値が混ざることだけ。知らない値を落とすことは C05 で言えるが、C06 は「混ざっても single になる」を見るため、価値は小さいが別の条件。まとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 描画の側（`InvitationUnavailableAlert`、表 8）は、同じ4つの形（single・multiple・unknown・出さない）を描いて確かめる。純粋な関数と描画で重なるが、描画の側は文言と順を見るため層の価値がある。

## 画面の部品

### 招待の入力の Modal（`InviteDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空のメールアドレス・言語 ja・送信中でない・誤りなし | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 言語 en・英語の画面 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 形の誤りの鍵とその値 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 送信中 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 招待中の誤りと、招待中の位置 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ Modal の中の警告（使えない理由が SMTP） |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ Modal の中の警告（通信の一般の文言） |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 必須の誤り |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ メールアドレスに打ち、English を選び、招待するを押す |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 送信中のボタン・Escape・閉じる・やめるを押す |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 背景を押し、Escape・閉じる・やめるを押す |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 一覧でこの招待を見るを押す |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[開いた時]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前付きの dialog で、メールアドレスの欄は空・type email・autocomplete off・フォーカスあり | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 言語の group で、渡した言語が選ばれ、選択肢に `lang` が付き、初期値の案内がある | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 英語の画面で Modal・閉じる・言語の group が英語の名前で、English が選ばれる |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[操作の受け渡し]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 打った値・選んだ言語・送信を上へ渡し、形を自分で検査しない |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 閉じるの操作を3回とも渡し、背景では閉じない |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 一覧でこの招待を見るを1回渡す |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 欄に `aria-invalid` と誤りの文言を結び、値が残り、欄へフォーカスを移す |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 招待中の文言と、一覧でこの招待を見るボタンを出す |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[送信中]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ボタンは `aria-disabled`・`aria-busy` で、押しても送信を渡さず、フォーカスが残る |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.2 | └ やめるは disabled で、Escape・閉じるでも閉じない |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5 | **[Modal の中の警告]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 使えない理由の文言を出し、一覧でこの招待を見るボタンを出さない |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.2 | └ 通信の一般の文言を出す |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-6 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 必須の誤りのある状態で axe の違反なし |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InviteDialog#opens with an empty address, the given language and focus on the address` [UI]
- C02: `InviteDialog#checks the language chosen when it opened (English for an English administrator)` [UI]
- C03: `InviteDialog#passes typing, the language and the submit up without validating the format itself` [UI]
- C04: `InviteDialog#ties an error to the address, keeps the value and moves focus to the address` [UI]
- C05: `InviteDialog#keeps the dialog open and the focus while sending` [UI]
- C06: `InviteDialog#closes with Escape, the close button and cancel, but not with the backdrop` [UI]
- C07〜C09: `InviteDialog#shows the pending notice with a way to the row, and the alerts inside the dialog` [UI]（3つの状態を列に分けた）
- C10: `InviteDialog#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 の OU-4.1・OU-4.2 は、`CancelConfirmDialog#keeps the dialog open while revoking ...`（表 7 の C04）と同じ形（ビジーのボタン・やめるの disabled・閉じない）を別の Modal で確かめる。部品が別のため重複ではないが、共通の Modal の振る舞いとして1か所にまとめる余地がある。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C06 は `CancelConfirmDialog#closes with Escape and cancel without revoking, and not with the backdrop`（表 7 の C02）と同じ形。同上。
- 画面の側（表 10〜13）が同じ Modal を通しで動かす列と、開いた時のフォーカス・誤りの表示で重なる（表 11 を参照）。

### 取り消しの確かめ（`CancelConfirmDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 取り消し中でない・日本語 | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ 取り消し中 |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 英語の画面 |  |  |  |  | ◯ |  |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 背景を押し、Escape とやめるを押す |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 取り消すを押す |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 取り消し中のボタン・Escape・閉じるを押す |  |  |  | ◯ |  |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前付きの alertdialog で、対象のメールアドレスと結果を説明に持ち、やめるにフォーカス | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 英語の名前の Modal・閉じる・取り消す・やめるで、やめるにフォーカス |  |  |  |  | ◯ |  |
| OU | OU-2 | **[操作の受け渡し]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ Escape とやめるで閉じるを2回渡し、背景では閉じず、取り消しを渡さない |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 取り消すは危険の見た目で、取り消しを1回渡す |  |  | ◯ |  |  |  |
| OU | OU-3 | **[取り消し中]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ ボタンは `aria-disabled`・`aria-busy` で、押しても渡さず、フォーカスが残る |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ やめるは disabled で、Escape・閉じるでも閉じない |  |  |  | ◯ |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `CancelConfirmDialog#is an alert dialog describing the address, with focus on cancel` [UI]
- C02: `CancelConfirmDialog#closes with Escape and cancel without revoking, and not with the backdrop` [UI]
- C03: `CancelConfirmDialog#revokes with the danger button` [UI]
- C04: `CancelConfirmDialog#keeps the dialog open while revoking, with a loading button and a disabled cancel` [UI]
- C05: `CancelConfirmDialog#names the close button in the screen language` [UI]
- C06: `CancelConfirmDialog#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ層の中ではなし。C02・C04 は `InviteDialog`（表 6 の C05・C06）と同じ形（表 6 を参照）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 画面の側の取り消しの流れ（表 12）と、開いた時のフォーカス・閉じ方で重なる。
- 部品の骨組み（2巡目 段2）: `CancelConfirmDialog` の Modal・ボタンの並び・送信中の扱い（alertdialog・はじめのフォーカスは「やめる」・背景のクリックで閉じない・送信中は閉じず押せない）を、共通の部品 `src/shared/modal/ConfirmDialog` にまとめた。文言・class の名前・data-testid・本文は今のまま渡すため、このテストは変えていない（列・名前・表明は同じ）。骨組みそのものは `docs/pcl/frontend/shared.md` の表 42（`ConfirmDialog`）が確かめる。

### 招待を使えないときの警告（`InvitationUnavailableAlert`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧の状態]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 招待を使えない・SMTP が未設定だけ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 招待を使えない・ベースの URL が未設定だけ |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 招待を使えない・2つの理由 |  |  | ◯ |  |  |  | ◯ |
| IN | IN-1.4 | └ 招待を使えない・知らない理由だけ（英語の画面） |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 招待を使える（理由なし） |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 一覧をまだ読んでいない（null） |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ alert に理由ごとの1つの文を出す | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 見出しの下に、応答の順（URL が先）で2つの理由を出す |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 見出しと一般の文を出し、知らない値を出さない |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 何も描かない（alert なし） |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2 | **[アクセシビリティ]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ axe の違反なし |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `InvitationUnavailableAlert#shows the sentence of each single reason` [UI]（2つの入力を列に分けた）
- C03: `InvitationUnavailableAlert#lists both reasons under the title` [UI]
- C04: `InvitationUnavailableAlert#shows the title and the general sentence, never the unknown value, for unknown reasons only` [UI]
- C05・C06: `InvitationUnavailableAlert#draws nothing when invitations are available or the list is not read yet` [UI]（2つの入力を列に分けた）
- C07: `InvitationUnavailableAlert#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C04 は `unavailableNotice`（表 5 の C01〜C04）と入力と形が同じ。描画の側は文言と順の描き方を見るため層の価値はあるが、純粋な関数の側の C01・C02 と描画の側の C01・C02 は「理由ごとの文」を二重に確かめる。まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 画面の側の招待を使えないときの列（表 10 の C08）とも、警告の表示で重なる。

### 招待中の人の一覧（`InvitationList`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 読み込み済みの見本の3行（言語・招待した管理者の有無・送信の結果・期限の組が混ざる）、1ページ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ トークン・URL を持ち、メールアドレスに `<`・`>`・`&` を含む行 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 読み込み中（一覧なし） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 空（0 件） |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 読み込みの失敗（サーバーの一般の鍵） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 1行を送り直し中 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 招待を使えない |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 2ページ目（全 43 件、20 件の行） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.9 | └ 英語の画面で、2ページ目を読み込み中（前の一覧と全件の数を持つ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.10 | └ 目立たせる行あり・行の見本 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.11 | └ 読み込み中（前の一覧あり） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2 | **[フォーカスの指定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 送り直しのボタン（行あり・押せる） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 送り直しのボタン（招待を使えない） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 送り直しのボタン（行が無い） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 見出し（読み込み中） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 見出し（空の一覧） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ もう一度読み込むを押す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 送り直し中のボタンを押し、別の行の送り直しを押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 期限切れの行の取り消しを押す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 期限切れの行の送り直しを押す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ Tab で行のボタンへ進む |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.6 | └ 次へ・前へを押す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.7 | └ 行のボタンにフォーカスを当てる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.8 | └ メールアドレスの欄にフォーカスを当てる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[表]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前付きの表で、8つの列の見出し | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 言語の名前に `lang`、日時は時差付き、招待した管理者が無いときは不明の印 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 送信の結果と期限を文字のバッジで出す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 行のボタンはメールアドレスを含む名前で、見た目の文字は短い | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[漏えいと差し込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ トークン・URL を描かない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ メールアドレスの記号を文字として描き、要素にしない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[状態の表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 読み込み中の status を出し、表を出さず、見出しは出す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 空の案内を出し、表を出さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 失敗の alert に一覧の失敗と一般の文言を出し、表を出さない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ もう一度読み込むを1回渡す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[行のボタン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 送り直し中のボタンは `aria-disabled`・`aria-busy` で、押しても渡さず、フォーカスが残る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 送り直し中の行の取り消しは disabled、別の行の送り直しは渡す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 招待を使えないときは送り直しだけ disabled、期限切れの行の取り消しは渡す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 期限切れの行の送り直しを渡す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[目立たせとフォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 目立たせる印は指定の行のメールアドレスの欄に1つ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 描いた後に送り直しのボタンへフォーカスを移し、onFocusApplied を1回呼ぶ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.3 | └ メールアドレスの欄へフォーカスを移す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-5.4 | └ 見出しへフォーカスを移す |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5.5 | └ 読み込み中はフォーカスを移さず、onFocusApplied を呼ばない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5.6 | └ 空の案内へフォーカスを移す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-6 | **[操作とページ送り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ Tab で行の送り直し・取り消しの順に進む |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-6.2 | └ ページの状態の文字（範囲・全件・ページ） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-6.3 | └ 1ページだけのときは前へ・次へが disabled |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-6.4 | └ 次へ・前へでページと向きを渡す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-7 | **[英語と読み込み中の表]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ 読み込み中の文言と表・ページ送りの文言が英語で、日本語の文字が残らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-7.2 | └ 読み込み中も表（見出しの行だけ）とページ送りを残し、前へ・次へは押せる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-8 | **[スクロール]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-8.1 | └ フォーカスを当てた要素を表の中で見える所へ寄せる（nearest） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-9 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-9.1 | └ 行と目立たせる行のある状態で axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationList#shows every column with language names, dates, the inviter and text badges` [UI]
- C02: `InvitationList#never shows the token or the URL and draws symbols in an address as text` [UI]
- C03〜C05: `InvitationList#shows the loading, empty and failed states without a table` [UI]（3つの状態を列に分けた）
- C06: `InvitationList#keeps focus on a row being resent, ignores its clicks, and leaves other rows pressable` [UI]
- C07・C08: `InvitationList#disables only resend when invitations are unavailable, and lets expired rows be pressed` [UI]（2つの状態を列に分けた）
- C09〜C13: `InvitationList#marks the highlighted row and moves focus to the requested place after drawing` [UI]（5つの状態を列に分けた）
- C14・C15: `InvitationList#names the table, reaches its buttons with Tab, and shows the pager status and its edges` [UI]（1ページと3ページの2つの状態を列に分けた）
- C16: `InvitationList#uses English Table labels on an English screen and keeps the table and pager while reloading` [UI]
- C17・C18: `InvitationList#scrolls a focused row button or address cell into view inside the table` [UI]（2つの要素を列に分けた）
- C19: `InvitationList#has no accessibility violations with rows` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09〜C11・C13 は、`resolveFocusTarget`（表 2）の C01・C02・C05・C09 の結果を DOM に当てて確かめる。行き先の決め方は純粋な関数が網羅しているため、描画の側は「決めた先へ実際にフォーカスが移る」の代表1〜2件に絞る余地がある（まとめる候補）。C12（読み込み中は移さない）は描画の側にしかない条件のため残す。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。（C09〜C13 は1つの it の中の列でもある）
- C02 は画面の側の漏えいの確かめ（表 13 の C12）とも狙いが重なる。描画の部品の層で innerHTML まで見て、トークン・URL を確かめるのはここだけのため、残す価値がある。
- C06 のビジーのボタンの形（`aria-disabled`・`aria-busy`・フォーカスの保持）は、`InviteDialog` の C05・`CancelConfirmDialog` の C04 と同じ形。部品が別のため重複とはしない。

## 招待の管理の画面（`InvitationAdminPage`・`useInvitationAdmin`）

API の関数を差し替え、答えを返さない約束で途中の表示を見るテストです（時差を固定）。403 と `ACCESS_DENIED` の確かめだけは、骨組みの ShellLayout の中に本物の登録と管理者の提供元で描きます。

### 招待の管理の画面（読み込み）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧の答え]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 1ページ（3 件、招待を使える） | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 3ページ（全 43 件）を次へで順に読む |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 1ページ目の答えが範囲の外（全 25 件で 3 ページ目）、次に最後のページ |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 次へ・前へを続けて押し、遅い答えより後に速い答えを返す（後に押した方が速い） |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 答えの前に画面を外し、外した後に答える |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 1回目が 403 で code なし、2回目は成功 |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 招待を使えない一覧 |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[時間]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 読み込みの後に 10 分たつ |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[開いた時]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出しを出し、読み込むまで招待するは disabled | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 1ページ目を読み、範囲をライブの領域で知らせ、招待するを押せる | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[ページ送り]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 次へで次のページを読み、範囲を知らせ、押したボタンにフォーカスが残る |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 押したボタンが disabled になると見出しへフォーカスを移す |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 範囲の外の答えなら最後のページを読み直して出す |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 最後に頼んだ読み直しの答えだけを使い、古い答えを出さない |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.5 | └ 外した後の答えで console.error を出さない |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[自動の読み直し]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 時間がたっても読み直さない（一覧は1回だけ） |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[読み込みの失敗]** |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 一覧の失敗と 4xx の一般の文言を出し、サーバーの detail を出さない |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.2 | └ 招待するは disabled、もう一度読み込むで表が出て押せる |  |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[招待を使えない]** |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 警告を出し、招待する・送り直しは disabled、取り消しは押せる |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationAdminPage loading#reads the first page on open and announces the range` [UI]
- C02: `InvitationAdminPage loading#moves between pages and focuses the heading when the pressed button becomes disabled` [UI]（一連の流れのため1列にした）
- C03: `InvitationAdminPage loading#reads the last page when the page read is past the end` [UI]
- C04・C05: `InvitationAdminPage loading#uses only the answer of the last reload and ignores answers after leaving` [UI]（独立した2つの流れを列に分けた）
- C06: `InvitationAdminPage loading#never reloads on its own as time passes (NFR6.3)` [UI]
- C07: `InvitationAdminPage loading#shows the failed list with the general message, cannot invite, and loads again` [UI]
- C08: `InvitationAdminPage loading#shows the warning and blocks inviting and resending when invitations are unavailable` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07 は `InvitationList`（表 9 の C05）と失敗の表示・もう一度読み込むで重なる。画面の側は招待するの disabled と読み直しの結果を足して見るため、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C08 は `InvitationList`（表 9 の C07）の「送り直しだけ disabled」と、`InvitationUnavailableAlert`（表 8）の警告の表示と重なる。画面の側は招待するの disabled を足して見る（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C07 の 403 で code なしの一般の文言は、`failureMessageKey`（表 4 の C07）と同じ入力。画面の側は表示の経路を見る。

### 招待の管理の画面（招待する）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧を読んだ後に招待の Modal を開く（日本語の管理者） | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語の管理者 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ メールアドレスを入れて招待するを押す | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 空白（全角・半角）だけを入れて押す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 送信中に Escape を押す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[作成の答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 保留の後に 201（送信の結果 SENT） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 201（送信の結果 SENT） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 201（送信の結果 FAILED） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 400 と `VALIDATION_FAILED` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 409 と `INVITATION_EMAIL_REGISTERED` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 409 と `INVITATION_ALREADY_PENDING`（位置は2ページ目、その行がある） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.7 | └ 409 と `INVITATION_ALREADY_PENDING`（位置は1ページ目） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.8 | └ 409 と `INVITATION_ALREADY_PENDING`（位置は範囲の外のページ、行は無い） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.9 | └ 503 と `INVITATION_NOT_CONFIGURED`（理由は SMTP） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.10 | └ 403 で code なし |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.12 | └ 500 と `INTERNAL_ERROR` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.13 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[その後の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 一覧でこの招待を見るを押す |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-4.2 | └ やめるで閉じる（読み直しの答えは招待を使えない一覧） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[送信中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ボタンは `aria-busy` でフォーカスが残り、Escape でも Modal は閉じない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[成功]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ Modal を閉じ、送った旨の Toast を出し、失敗の知らせを出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 入れたメールアドレスと管理者の言語で作成を送る | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 1ページ目を読み直し、招待するのボタンへフォーカスを戻す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 英語の Toast を出す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[送信の失敗の 201]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ Modal を閉じ、作ったが送れなかった旨を知らせ、1ページ目を読み直す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[欄の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 空の誤りを出し、作成を送らず、欄にフォーカス |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 形の誤りを出し、値が残り、欄にフォーカス |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 登録済みの誤りを出し、欄にフォーカス、サーバーの detail を出さない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5 | **[招待中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ その行のページを読み、行の送り直しへフォーカスを移し、行を目立たせる |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5.2 | └ 読み直しは Modal が閉じ終わってから始まる（背景の inert・dialog が無い） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5.3 | └ 範囲の外なら最初のページを読み直し、見出しへフォーカスを移し、目立たせない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-6 | **[503]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ Modal の中に理由の文を出し、値が残る |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-6.2 | └ 閉じた後に一覧を読み直し、招待を使えない警告を出す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-7 | **[一般の失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ Modal の中に失敗の種類に合う一般の文言を出す |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-7.2 | └ 値が残り、サーバーの detail を出さず、一覧を読み直さない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationAdminPage inviting#invites, keeps the dialog while sending, then closes it with a toast and reads the first page` [UI]（一連の流れのため1列にした）
- C02: `InvitationAdminPage inviting#starts with the language of an English administrator and sends it` [UI]
- C03: `InvitationAdminPage inviting#shows the send failure after a 201 with FAILED and reads the first page` [UI]
- C04〜C06: `InvitationAdminPage inviting#shows input errors under the address, keeps the value and the dialog open` [UI]（同じ Modal で3つの入力・答えを続けて試すが、それぞれ独立した条件のため列に分けた）
- C07: `InvitationAdminPage inviting#moves from the pending notice to the row on its page and highlights it` [UI]
- C08: `InvitationAdminPage inviting#reads the page of the pending row only after the dialog has finished closing (G1)` [UI]
- C09: `InvitationAdminPage inviting#focuses the heading when the pending row is gone, and corrects a page past the end` [UI]
- C10: `InvitationAdminPage inviting#shows the reasons of a 503 inside the dialog and reloads after closing` [UI]
- C11・C13・C14: `InvitationAdminPage inviting#shows the general message inside the dialog for 403, 5xx and network failures` [UI]（3つの答えを列に分けた。OU-7.2 の値の保持・一覧の回数は最後にまとめて確かめる）— 段3で 422 の答え（元の C12）を消し、名前を直した

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C12（422 で code なし。残す側は C11）。どちらも code なしの 4xx で、画面の失敗の扱いの同じ「一般の文言」の分岐を通る。403 の側は「権限が無い」（`ACCESS_DENIED`）でない 403 を骨組みへ渡さない確かめを兼ねるため、C11 を残した。
- C05 は `InviteDialog`（表 6 の C04）と、形の誤りの表示・値の保持・欄へのフォーカスで重なる。画面の側は答えから誤りへの写しを足して見るため、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C07 と C08 は同じ入力の形（招待中の 409 → 一覧でこの招待を見る）で、C08 は読み直しを始める時点の Modal の状態だけを見る。C08 は G1 の不具合の再現のテストのため、消す候補ではなく「まとめる候補」（C07 に始まりの時点の確かめを足せば1件にできる）。 → 残した（まとめない）: G1 の不具合の再現のテスト（回帰）。
- C10 の Modal の中の理由の表示は、`InviteDialog`（表 6 の C08）と重なる。

### 招待の管理の画面（送り直しと取り消し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 行の送り直しを押す | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 行の取り消しを押し、確かめで取り消すを押す |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 行の取り消しを押し、確かめで Escape を押す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 失敗の後に別の行の送り直しを押し、知らせを閉じるを押す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[送り直しの答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 保留の後に成功（SENT） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 成功（送信の結果 FAILED） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 404 と `INVITATION_NOT_FOUND`（読み直すと行が無い） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 503 と `INVITATION_NOT_CONFIGURED`（2つの理由、読み直すと招待を使えない一覧） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 403 で code なし |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 通信の失敗 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 通信の失敗、次に 500 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[取り消しの答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 保留の後に成功（1件だけの一覧で、読み直すと空） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 2ページ目の最後の1行を取り消して成功（読み直すと範囲の外） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 404 と `INVITATION_NOT_FOUND` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 500 と `INTERNAL_ERROR`（404 の後に続けて） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ 成功、次に 404（読み直しの始まりの時点を記録） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[送り直し中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 行のボタンは `aria-busy` でフォーカスが残り、その行の取り消しは disabled、別の行は押せる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[送り直しの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 送り直した旨の Toast を出し、一覧を読み直し、同じ送り直しのボタンへフォーカスを戻す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 送れなかった旨を知らせ、一覧を読み直し、同じボタンへフォーカスを戻す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 見つからない旨を知らせ、一覧を読み直し、見出しへフォーカスを移す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 理由を知らせ、一覧を読み直して警告を出し、行のメールアドレスの欄へフォーカスを移す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 一般の文言を知らせ、知らせは1つ、一覧を読み直さず、送り直しのボタンにフォーカスが残る |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ サーバーの detail を出さない |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[取り消し中と結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 確かめの取り消すは `aria-busy`、やめるは disabled |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 取り消した旨の Toast を出し、確かめを閉じ、空の案内へフォーカスを移す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 前のページを読み直し（ページの順が決まった並び）、見出しへフォーカスを移す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ 見つからない旨を知らせ、一覧を読み直し、見出しへフォーカスを移す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.5 | └ 確かめを開き直すと前の知らせは消える |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.6 | └ 一般の文言を知らせ、確かめを閉じ、行の取り消しへフォーカスを戻し、読み直さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.7 | └ 成功の後も 404 の後も、読み直しは確かめが閉じ終わってから始まる |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[確かめをやめる]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 開くとやめるにフォーカス、Escape で閉じて行の取り消しへフォーカスを戻し、取り消しを送らない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[失敗の知らせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 知らせは1つだけで、次の結果で置き換わる |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-5.2 | └ 知らせを閉じるで消える |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `InvitationAdminPage resending and revoking#resends with a toast or a send failure, reloads and keeps focus on the same resend button` [UI]（成功と送信の失敗の2つの答えを列に分けた）
- C03: `InvitationAdminPage resending and revoking#reloads after a 404 and focuses the heading when the row is gone` [UI]
- C04: `InvitationAdminPage resending and revoking#reloads after a 503, shows the reasons and focuses the address cell of the row` [UI]
- C05・C07: `InvitationAdminPage resending and revoking#does not reload after 403 or network failures and keeps focus on the resend button` [UI]（2つの答えを列に分けた）— 段3で 502 の答え（元の C06）を消し、名前を直した
- C08: `InvitationAdminPage resending and revoking#revokes after confirming, reloads, and focuses the heading or the empty message` [UI]
- C09: `InvitationAdminPage resending and revoking#reads the previous page after revoking the last row of a page` [UI]
- C10・C11: `InvitationAdminPage resending and revoking#reloads after a 404 on revoke, and returns focus to the row after other failures` [UI]（2つの答えを列に分けた）
- C12: `InvitationAdminPage resending and revoking#reloads only after the confirmation has finished closing, after a success and a 404 (G1)` [UI]（一連の流れのため1列にした）
- C13: `InvitationAdminPage resending and revoking#closes the confirmation without revoking and returns focus to the row` [UI]
- C14: `InvitationAdminPage resending and revoking#keeps a single failure notice, replaces it on the next result and closes it` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10 と C12 の後半（取り消しの 404 → 見つからない旨・見出しへフォーカス）は同じ入力と OU で、C12 は読み直しの始まりの時点を足して見る。C12 は G1 の不具合の再現のため「まとめる候補」。 → 残した（まとめない）: G1 の不具合の再現のテスト（回帰）。
- 消した: C06（送り直しの 502。残す側は C05 と C14）。送り直しの失敗は、401 と「権限が無い」のほかは同じ分岐（読み直さず一般の文言を知らせる）で、C05 が読み直さないこととフォーカスを確かめる。送り直しの 5xx の文言は C14 の2回目（500）が確かめる。
- C07 と C14 の1回目（送り直しの通信の失敗）は同じ入力。C14 は置き換えと閉じるを見るのが主のため、価値は別。
- C01 の送り直し中の表示は、`InvitationList`（表 9 の C06）と重なる（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C13 は `CancelConfirmDialog`（表 7 の C01・C02）と、開いた時のフォーカス・Escape で閉じるで重なる。画面の側はフォーカスの戻し先を足して見る。
- C08 の確かめの中の取り消し中の表示は、`CancelConfirmDialog`（表 7 の C04）と重なる。

### 招待の管理の画面（未認証・離れる・権限なし・言語・漏えい・アクセシビリティ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[描き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 画面だけを描く（日本語） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-1.2 | └ 画面だけを描く（英語） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 骨組みの ShellLayout の中に、本物の登録と管理者の提供元で描く |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[401]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 作成が 401 と `AUTHENTICATION_REQUIRED` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 送り直しが 401 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 取り消しが 401 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 一覧が 401 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[離れる]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 作成の答えの前に画面を外し、通信の失敗で答える |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 送り直しの答えの前に画面を外し、成功で答える |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 取り消しの答えの前に画面を外し、通信の失敗で答える |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4 | **[403 と `ACCESS_DENIED`]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 一覧が 403 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.2 | └ 作成が 403 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.3 | └ 送り直しが 403 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-5 | **[言語と漏えい]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 送り直しが 404 と `INVITATION_NOT_FOUND`（英語の画面） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-5.2 | └ このファイルのすべてのテスト（ページ送り・招待（成功・招待中・通信の失敗）・送り直し（送信の失敗・通信の失敗）・取り消し（成功・通信の失敗）を含む）の後 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5.3 | └ 行のある一覧 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[401]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 失敗の知らせ・Modal の中の警告を出さず、ビジーを解き、一覧を読み直さない | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一覧は読み込み中のままで、失敗の表示を出さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[離れる]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 外した後の答えで一覧を読み直さない |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ console.error を出さない |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[権限なし]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 権限なしの表示（見出しは画面の名前）に置き換わり、表・失敗の表示・Modal が残らず、サーバーの detail を出さない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.2 | └ API の呼び出しは1回ずつで、一覧を読み直さない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-4 | **[英語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 見出し・表・招待する・行のボタン・失敗の知らせ・知らせを閉じるが英語で、日時は時差付き |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5 | **[漏えい]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ ブラウザの保存にメールアドレスと氏名が無い |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.2 | └ アドレス・履歴の長さ・画面の中の位置が変わらない（URL に値が入らない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.3 | └ console のどのメソッドも呼ばれない（値も渡らない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-6 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 行のある画面で axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `InvitationAdminPage unauthenticated and leaving#leaves a 401 to the login flow and shows no message` [UI]（作成・送り直し・取り消し・一覧の4つの 401 を列に分けた。C01〜C03 は同じ画面で続けて操作する）
- C05〜C07: `InvitationAdminPage unauthenticated and leaving#ignores the answers of operations that arrive after leaving the screen` [UI]（ループの3件を列に分けた）
- C08: `InvitationAdminPage admin forbidden (U4)#shows the forbidden view when $when 403 ACCESS_DENIED`（the list answers） [UI] — 段4で C09・C10 と it.each の3行にした（元は `#shows the forbidden view when the list answers 403 ACCESS_DENIED`）
- C09: 同上（inviting answers (closing the invite dialog)） [UI] — 元は `#closes the invite dialog and shows the forbidden view when inviting answers 403`
- C10: 同上（resending answers (without reloading)） [UI] — 元は `#shows the forbidden view without reloading when resending answers 403`
- C11: `InvitationAdminPage language, privacy and accessibility#shows every text in English on an English screen` [UI]
- C12: `InvitationAdminPage.test.tsx` のファイルの `afterEach`（すべての it の後に確かめる） [UI] — 2巡目 段3 で、すべての流れを操作する一連の確かめの1件（`InvitationAdminPage language, privacy and accessibility#keeps addresses and names out of storage, the URL and the console in every flow`。時間の上限は 15 秒の特例）から移した
- C13: `InvitationAdminPage language, privacy and accessibility#has no accessibility violations with rows` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08〜C10 は権限なし（403）の確かめで、決まりで必要な認可の失敗の確かめのため「まとめる候補」（`describe.each` で操作だけを変える形）。取り消しの 403 の列は無い。[要確認: 取り消しが 403 と `ACCESS_DENIED` を返したときに権限なしの表示へ置き換わること] → まとめた: C08〜C10 を `InvitationAdminPage admin forbidden (U4)#shows the forbidden view when $when 403 ACCESS_DENIED` の it.each の3行（the list answers・inviting answers (closing the invite dialog)・resending answers (without reloading)）にした。403 を返す API の関数とそこまでの操作だけが違い、確かめ（権限なしの表示・その関数の呼び出しが1回・一覧を読み直さない）は3行とも同じ。取り消しの 403 の行が無いことは変わらない。
- C01〜C04 は認証の失敗の確かめで、決まりで必要なため残す（まとめる候補）。 → 残した（まとめない）: 1つの it の中の一連の流れ（またはループ）を列に分けたもので、it.each に分けるとケースの数が変わる。
- C05〜C07 は、表 10 の C05（一覧の答えを外した後に受ける）と同じ形を操作ごとに見る。まとめる候補。 → 残した（まとめない）: 1つの it の中の一連の流れ（またはループ）を列に分けたもので、it.each に分けるとケースの数が変わる。 表 10 の C05 とは別の it・別の入口。
- C12 の漏えいの確かめと、C11 の英語の確かめは、ほかの列の流れを再び操作する。流れの OU（Toast・フォーカスなど）は確かめておらず、漏えいと言語だけを見るため、重複とはしない。 → 2巡目 段3 で、C12 は流れを再び操作しない形にした（下）。
- まとめた（2巡目 段3）: C12 の確かめを、すべての流れ（ページ送り・招待3回・送り直し2回・取り消し2回）をもう一度操作する1件から、このファイルの `afterEach` へ移した。すべてのテストの後に、console の5つのメソッドが呼ばれていないこと、ブラウザの保存（localStorage・sessionStorage）に見本のメールアドレス（見本のドメイン）と招待した管理者の氏名が無いこと、URL と履歴の長さが変わらないこと、骨組みの道が `/admin/invitations` のままであることを確かめる。元の1件が操作した流れは、同じファイルのほかのテスト（表 10〜12 と、この表の C01〜C11・C13）が1つずつ操作しており（ページ送りは表 10、招待の成功・招待中・通信の失敗は表 11、送り直しの送信の失敗・通信の失敗と取り消しの成功・通信の失敗は表 12）、その各テストの後に同じ確かめが当たる。確かめは `expect.soft` にし、外れても共通の準備の後片付け（描画・保存・差し替えの戻し）が走るようにした。元の1件だけの時間の上限 15 秒の特例（`LEAK_CHECK_TIMEOUT_MS`、Intent 260928-quality-followup の FR3.2）と、失敗したときに時間を出す診断（FR3.3）は、要らなくなったため消した。
- 設計との差（2巡目 段3）: security-design.md の 2.2・3.5 の確かめ方を「流れの再操作」から「ファイルの全テストの後に確かめる」へ変えた。確かめる中身（保存・URL・console）は同じで、履歴の長さを足し、確かめる時点がファイルのすべてのテストの後に広がった。漏えいの確かめ用の専用の値（メールアドレスと氏名）は使わず、見本（`testing/fixtures.ts`）の値で確かめる。

## API

### 招待の管理の API（`invitationApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧（3 ページ目） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 作成（前後に空白のあるメールアドレス、言語 en） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 送り直し |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 取り消し |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 作成に決まった項目のほかの項目（token）を足す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[成功の本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 一覧・作成・送り直しの本文にトークン・URL・知らない項目が混ざる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 一覧の行の送信の結果が知らない値、使えない理由に知らない値が混ざる |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 一覧の 200 が JSON でない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 一覧の全件の数が数でない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 一覧の行の id が文字列 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 作成の 201 の言語が知らない値 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 送り直しの 200 が配列 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 送り直しの 200 の本文が空 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 取り消しの 204 の空の本文 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[失敗の応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 一覧が 400・送り直しが 404・作成が 409・送り直しが 503・取り消しが 500（それぞれ code あり） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 一覧の通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[招待中の位置の読み取り（409 から `readPendingProblem`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `INVITATION_ALREADY_PENDING` と、整数の id と 1 以上のページ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ id が文字列・ページが 0・ページが小数・ページが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ code が `INVITATION_EMAIL_REGISTERED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.4 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5 | **[使えない理由の読み取り（503 から `readUnavailableReasons`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ `INVITATION_NOT_CONFIGURED` と2つの知っている理由 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-5.2 | └ `INVITATION_NOT_CONFIGURED` と1つの知っている理由 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-5.3 | └ `INVITATION_NOT_CONFIGURED` と知らない値の混ざり |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-5.4 | └ `INVITATION_NOT_CONFIGURED` で理由が配列でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5.5 | └ code が別（`SERVICE_UNAVAILABLE`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[要求の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 一覧は GET でページの問い合わせを付ける | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 作成は POST・JSON の Content-Type で、メールアドレスを正規化せずに送る |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 送り直し・取り消しは POST で、道に id を入れ、本文なし |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 作成の本文はメールアドレスと言語の2項目だけ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[成功の本文の読み取り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 決まった項目だけを残し、トークン・URL を含まない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 知らない送信の結果は FAILED、知らない理由は落とす |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 壊れた・読めない本文は通信の失敗（`network`）にする |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 取り消しは undefined で終わる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[失敗の受け渡し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 種類・状態コード・code をそのまま返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 通信の失敗をそのまま返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[招待中の位置]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ id とページを返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ undefined |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-5 | **[使えない理由]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 知っている理由を応答の順で返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-5.2 | └ 知らない値を落として返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.3 | └ 空の一覧 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `invitationApi requests#sends the four requests with the right method, path and body` [UI]（4つの呼び出しを列に分けた）
- C05: `invitationApi requests#sends only the email and the language even when more fields are given` [UI]
- C06: `invitationApi success bodies#keeps only the fixed fields and never the token or the URL (NFR1.1)` [UI]（3つの呼び出しを同じ確かめで見るため1列にした）
- C07: `invitationApi success bodies#treats an unknown send result as FAILED and drops unknown reasons` [UI]
- C08〜C13: `invitationApi success bodies#treats an unreadable or malformed 200 or 201 body as a network failure` [UI]（6つの入力を列に分けた）
- C14: `invitationApi success bodies#treats the empty 204 body of a revoke as a success` [UI]
- C15・C16: `invitationApi failures#passes the kind, status and code of a failure through as they are` [UI]（応答の失敗の5件を C15 にまとめ、通信の失敗を C16 に分けた）
- C17〜C20: `invitationApi failures#reads the pending invitation position only when its types are right` [UI]（型の違う4件を C18 にまとめた）
- C21〜C25: `invitationApi failures#reads only the known unavailable reasons of a 503` [UI]（5つの入力を列に分けた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C14 は、どちらも取り消しの 204 で、C14 は結果が undefined であることを足すだけ。C04 に結果の確かめを足せば C14 は要らなくなる（まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- C23 の「知らない値を落とす」は、`unavailableNotice`・`knownReasons`（表 5 の C05）と、C07 の一覧の理由の読み取りとも重なる。API の読み取りと警告の組み立ての2段で同じ値を落とすため、どちらが落とすかを決めて片方へ寄せる余地がある（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- ApiClient の中（トークン・401 の更新・Accept-Language）は、この表では確かめない（テストの冒頭のとおり）。

