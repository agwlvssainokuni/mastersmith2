# 認証の画面（auth）のテストの PCL

`frontend/src/features/auth/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包み・状態のテストも、画面の側のテストとして `[UI]` にします）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `validateLoginInput.test.ts` | [UI]・[Prop] |
| `registration.test.ts` | [UI] |
| `loginStateProvider.test.ts` | [UI] |
| `authSession.test.ts` | [UI] |
| `authApi.test.ts` | [UI] |
| `logoutIntent.test.tsx` | [UI] |
| `LoginForm.test.tsx` | [UI] |
| `LoginPage.test.tsx` | [UI] |
| `LoginLanguageSwitch.test.tsx` | [UI] |
| `LogoutPage.test.tsx` | [UI] |

パスは `frontend/src/features/auth/` からの相対です。

## 表の目次

1. ログインの入力の検査（`validateLoginInput`）（4 列）
2. 認証の機能の登録（`registration`）（6 列）
3. ログイン状態の提供元（`loginStateProvider`）（9 列）
4. 認証の状態（`authSession`）（8 列）
5. 認証の API（`authApi`）（5 列）
6. ログアウトの印（`logoutIntent`）（3 列）
7. ログインのフォーム（`LoginForm`）（11 列）
8. ログイン画面（`LoginPage`）（4 列）
9. ログイン画面の言語の切り替え（`LoginLanguageSwitch`）（5 列）
10. ログアウトの画面（`LogoutPage`）（4 列）

## 重複候補の要約

- 全体で 10 枚の表・59 列（重複を消す前は 65 列）。重複が疑われる列の組は 8 組。段3で消したのは下の1つ目の1組（1列）で、ほかはまとめる候補のため残した。
- 3巡目（層の重なり）の結果: 消した 4 列（2 枚の表）。部品・フックのテストのうち、画面のテストが同じ入力と結果を確かめる件を消した（全体は 64 列から 60 列）。消した列と同じことを確かめる側は、各表の変換メモの「消した（3巡目 層の重なり）」に書いた。
- B3（画面の axe）の結果: 消した 1 列（1 枚の表）。`team.md` の Testing Posture の決まり（アクセシビリティの検査は画面ごとに、その画面が描く状態で行い、部品のテストの axe は同じ状態の axe が画面のテストにあるときだけ消す）に沿って、画面のテストの axe が同じ DOM を見る部品のテストの axe を消した（全体は 60 列から 59 列）。同じ DOM を見る画面のテストは、各表の変換メモの「消した（B3 画面の axe）」に書いた。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - 消した列は無い。テストの件数は 64 のまま（`it.each` の1行を1件と数える）。
  - まとめた: `LoginForm` の認証の失敗の2件（C04・C05）を1つの it.each の2行に、`LoginForm` のアクセシビリティの確かめの2件（C09・C14）を1つの it.each の2行にした。
  - 補助の写しを共通の補助へ寄せた（確かめは変えない）: 手で作った約束（`LoginForm`・`loginStateProvider`）を `src/shared/testing/deferred` の `deferred` に、problem+json の応答（`LoginLanguageSwitch`・`authSession`）を `src/shared/testing/apiResponses` の `problemJsonResponse` に、本文の無い 204（`authApi`）を `noContent` にした。
  - 残した（まとめない）候補: 各表の変換メモの 12 か所（まとめた: 2 か所）。多くは、別の層・別のファイルの表との重なり、性質ベースの例の列、IN が同じで OU の違う it を1つにする案（ケースの数が減る）。
- 目立つもの:
  - `validateLoginInput#accepts a filled form` と `validateLoginInput#never checks the length of the password` は、どちらも「空でないメールアドレスと1文字のパスワード」を入れて通ることを確かめ、IN・OU の組が同じ。さらに性質ベースのテスト（C05）が両方を含む。同じ層で同じ組のため、片方は消す候補。→ 消した（`accepts a filled form`）。
  - `LoginForm#shows one message for every authentication failure ...` と `LoginForm#shows the same message when the account is locked` は、画面から見た入力（401 の `AUTHENTICATION_FAILED`）が同じで、ロックの区別は画面に届かない。認証の失敗の場合のテストのため、消す候補ではなく「まとめる候補」（`it.each` で1つにできる）。 → 段4: `LoginForm#shows one message for $name and empties the password field` の it.each の2行にまとめた。
  - `LoginLanguageSwitch#has no accessibility violations` は `LoginPage` を日本語で描いて axe を流しており、`LoginPage#has no accessibility violations` と同じ描画・同じ確かめ。部品ごとのアクセシビリティの確かめのため「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。 → B3 画面の axe で `LoginLanguageSwitch#has no accessibility violations` を消した（表 9 の変換メモ）。
  - `loginStateProvider#passes the logout of the session ...`（API の失敗）と `authSession#clears the token on logout even when the API call fails` は、提供元が状態の logout をそのまま渡すため、同じ組を2つの層の口から確かめる。`registration#logs out and drops the token through the provider ...` も成功の場合で同じ道をたどる。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
  - `loginStateProvider#answers not logged in when the restore fails` と `#has no display settings while nobody is logged in` は IN が同じで、OU を分けて確かめるだけ（1つにまとめられる）。 → 残した（まとめない）: IN が同じで確かめる OU が違う別々の it。1つにするとケースの数が減り、データだけが違う形でもない。

## 表

### ログインの入力の検査（`validateLoginInput`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[メールアドレス]** |  |  |  |  |
| IN | IN-1.1 | └ 空 | ◯ |  |  |  |
| IN | IN-1.2 | └ 空白だけ |  | ◯ |  |  |
| IN | IN-1.3 | └ 空でない |  |  | ◯ |  |
| IN | IN-1.4 | └ 任意の文字列（性質ベース、100 回） |  |  |  | ◯ |
| IN | IN-2 | **[パスワード]** |  |  |  |  |
| IN | IN-2.1 | └ 空 | ◯ |  |  |  |
| IN | IN-2.2 | └ 1文字 |  |  | ◯ |  |
| IN | IN-2.3 | └ 空でない（日本語） |  | ◯ |  |  |
| IN | IN-2.4 | └ 任意の文字列（性質ベース） |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ メールアドレスの誤り（`auth.login.emailRequired`） | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ パスワードの誤り（`auth.login.passwordRequired`） | ◯ |  |  |  |
| OU | OU-1.3 | └ `isValidLoginInput` が false | ◯ |  |  |  |
| OU | OU-1.4 | └ `isValidLoginInput` が true（パスワードの長さは見ない） |  |  | ◯ |  |
| OU | OU-1.5 | └ メールアドレスの誤りの有無は「前後の空白を除いて空か」と一致し、パスワードの誤りの有無は「空か」と一致する |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `validateLoginInput#rejects an empty email address and an empty password` [UI]
- C02: `validateLoginInput#rejects an email address made of spaces only` [UI]
- C04: `validateLoginInput#never checks the length of the password` [UI]
- C05: `validateLoginInput#accepts every non-blank pair and rejects every blank one` [Prop] — fast-check で任意の組を 100 回

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C03 `validateLoginInput#accepts a filled form`（残す側は C04）。どちらも空でないメールアドレスと1文字のパスワードで、同じ「誤りなし」の分岐を通り `isValidLoginInput` が true。
- 重複候補: C01・C02・C04 の組は、C05 の性質ベースのテストにすべて含まれる。性質ベースのテストは決まりで入れるもののため残し、例のテストは代表（C01・C02）に絞る余地がある。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C01 は `LoginForm` の C01（空のフォームを送らない）と同じ判定を、部品の層で確かめる。画面の側は文言の表示と送らないことを確かめるため価値は別。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。

### 認証の機能の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録をシェルの検査にかける | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 道の一覧 |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ ログイン状態の提供元 |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 文言（ja・en） |  |  |  | ◯ | ◯ |  |
| IN | IN-1.5 | └ 利用者のメニューの先頭の項目と、その移る前の処理 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[検査]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ シェルの登録の検査が例外を出さない | ◯ |  |  |  |  |  |
| OU | OU-2 | **[道]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 道は2つ |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ `/login` はログインの役割・独立した配置・公開 |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ `/logout` は独立した配置・ログイン済み向け |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ ログアウトの画面は遅延読み込み |  | ◯ |  |  |  |  |
| OU | OU-3 | **[提供元]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 状態の提供元（`loginStateProvider`）を登録する |  |  | ◯ |  |  |  |
| OU | OU-4 | **[文言]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ ja と en のキーの組が一致し、すべて `auth.` で始まる |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 登録完了の知らせと言語の切り替えの文言が両言語で空でない |  |  |  |  | ◯ |  |
| OU | OU-4.3 | └ すべての文言が空白だけでない |  |  |  |  | ◯ |  |
| OU | OU-5 | **[ログアウトの項目]** |  |  |  |  |  |  |
| OU | OU-5.1 | └ id・文言のキー・順の値（100）・道は `/logout`・直接の処理を持たない |  |  |  |  |  | ◯ |
| OU | OU-5.2 | └ 移る前の処理でログアウトの印が立つ |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `auth registration#passes the checks of the application shell` [UI]
- C02: `auth registration#registers the login screen as a public standalone login route and the logout screen` [UI]
- C03: `auth registration#registers the login state provider of the session` [UI]
- C04: `auth registration#has the same message keys in Japanese and in English` [UI]
- C05: `auth registration#has the notice and the language switch texts in both languages, not empty` [UI]
- C06: `auth registration#makes the logout menu item a path to /logout that marks the intent before moving` [UI]
- `auth registration#logs out and drops the token through the provider used by the logout screen` は対象が提供元の logout のため、「ログイン状態の提供元」の表の C09 に置いた。

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 機能の中では無し。C01・C04 と同じ形の登録のテストは他の機能（roleadmin・roletransfer・mypermissions など）にもあり、機能をまたいで `describe.each` にまとめる余地がある。 → 残した（まとめない）: 機能をまたぐ重なりで、同じファイルの同じ形のテストではない（機能をまたいではまとめない）。
- C06 の OU-5.2 は `logoutIntent` の C01（印を立てて読む）と道具が重なるが、こちらは「メニューの項目から立つ」ことの確かめで、価値は別。

### ログイン状態の提供元（`loginStateProvider`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[セッションの状態]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 最初の戻し（refresh）が待ちの後に成功する | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 最初の戻しが 401 で失敗する |  | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ だれもログインしていない（戻しの前） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ ログインした（管理者・表示の設定あり） |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `getLoginState` を呼ぶ | ◯ | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ `toLoginState` を呼ぶ |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.3 | └ `subscribe` を見る |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 提供元の `logout` を呼ぶ（ログアウトの API が失敗する） |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 提供元の `logout` を呼ぶ（ログアウトの API が成功する） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[ログインの状態]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 戻しが終わるまで答えを待ち、ログイン済み・管理者・表示名・表示の設定を返す | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ログインしていない・管理者でない |  | ◯ | ◯ |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 表示名はメールアドレスでなく氏名 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 表示の設定の3つ（言語・テーマ・文字の大きさ）を渡す |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 表示の設定と表示名が無い |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[受け渡し]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `subscribe` はセッションのものと同じ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ ログアウトの API を1回呼ぶ |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2.3 | └ 状態が `LoggedOut` になり、アクセストークンが無い |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `loginStateProvider#waits for the first restore before answering` [UI]
- C02: `loginStateProvider#answers not logged in when the restore fails` [UI]
- C03: `loginStateProvider#reports admin as false while nobody is logged in` [UI]
- C04: `loginStateProvider#uses the name, not the email address, as the display name` [UI]
- C05: `loginStateProvider#passes the three display settings of the user after login` [UI]
- C06: `loginStateProvider#has no display settings while nobody is logged in` [UI]
- C07: `loginStateProvider#publishes the same subscribe function as the session` [UI]
- C08: `loginStateProvider#passes the logout of the session, which discards the tokens even when the API fails` [UI] — ログインしたことの確かめ、logout、ログアウト後の状態の一連を1列にした
- C09: `auth registration#logs out and drops the token through the provider used by the logout screen` [UI]（`registration.test.ts` にある）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C06 は IN が同じ（戻しが 401）で、OU を分けて確かめる。同じ層のため1つにまとめられる。 → 残した（まとめない）: IN が同じで確かめる OU が違う別々の it。1つにするとケースの数が減り、データだけが違う形でもない。
- 重複候補: C04 と C05 も IN が同じ（同じ利用者でログイン）で、OU だけが違う。1つにまとめられる。 → 残した（まとめない）: IN が同じで確かめる OU が違う別々の it。1つにするとケースの数が減り、データだけが違う形でもない。
- 重複候補: C08 と C09 は API の成否だけが違う。C08 の組（API の失敗でも捨てる）は `authSession` の C05 と同じ組で、提供元は状態の logout をそのまま渡すだけのため、C08 か `authSession` の C05 のどちらかに寄せられる。C09 はログアウトの画面が使う道の確かめで、登録のテストに置かれている。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。（C09 は登録のテストのファイルにある）

### 認証の状態（`authSession`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[戻し（restore・refresh）]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 最初の戻しが成功する | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 最初の戻しが通信の失敗、もう一度 restore を呼ぶ |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ ログインの後の refresh が 401 |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[ログイン]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功する |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 401（`AUTHENTICATION_FAILED`） |  |  |  | ◯ |  |  |  |  |
| IN | IN-3 | **[ログアウト]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ API が通信の失敗 |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ API が成功（その後にもう一度ログイン） |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[購読]** |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 購読し、ログイン・ログアウトの後に解除してからもう一度ログイン |  |  |  |  |  |  | ◯ |  |
| IN | IN-5 | **[ApiClient の連携]** |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 初期化の後、API が 401（`AUTHENTICATION_REQUIRED`）を返し、refresh も 401 |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[状態]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 始めは `Restoring` | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `LoggedIn` と利用者 | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ `LoggedOut`・利用者なし |  | ◯ |  |  | ◯ | ◯ |  | ◯ |
| OU | OU-1.4 | └ `Restoring` のまま（ログインの失敗で変わらない） |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[トークン]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ アクセストークンを持つ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ アクセストークンが無い |  | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-2.3 | └ localStorage・sessionStorage が空で書き込みの操作も無く、クッキーにトークンが無い |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[呼び出し・知らせ]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ refresh の API は1回だけ呼ぶ |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ ログインの失敗（401）をそのまま投げる |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ `refresh()` が false を返す |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.4 | └ 購読者への知らせは解除までの2回だけ |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `authSession#starts in Restoring and becomes LoggedIn when the refresh succeeds` [UI]
- C02: `authSession#becomes LoggedOut when the refresh fails and tries only once` [UI]
- C03: `authSession#keeps the token in memory only and writes nothing to browser storage` [UI] — node の環境で、`vi.stubGlobal` で置いた書き込みを記録するだけの偽の localStorage・sessionStorage と、cookie だけを持つ偽の document で確かめる
- C04: `authSession#propagates a failed login and stays logged out` [UI]
- C05: `authSession#clears the token on logout even when the API call fails` [UI]
- C06: `authSession#becomes LoggedOut when a later refresh fails` [UI]
- C07: `authSession#notifies subscribers on every change until they unsubscribe` [UI] — ログイン・ログアウト・解除・ログインの一連を1列にした
- C08: `authSession#registers the handlers so that the ApiClient can refresh and be told about logouts` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 は「ログイン状態の提供元」の C08 と同じ組（API の失敗でもトークンを捨てる）。認証の失敗の場合に当たるため、消す候補ではなく「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C04 のテスト名は「stays logged out」だが、確かめているのは `Restoring` のまま変わらないこと（戻しの前のため）。名前と確かめの食い違いは書いたとおり。
- 変えた（2巡目 段1）: このファイルを node の環境で流すようにした（jsdom を使うのは C03 の本物の localStorage・sessionStorage・document.cookie と、後片付けの保存の消去だけだった）。C03 は、本物の代わりに偽の保存・document を置き、空のままであることに加えて書き込みの操作が無いことと、cookie にトークンが無いことを確かめる（確かめは弱めていない）。

### 認証の API（`authApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ API]** |  |  |  |  |  |
| IN | IN-1.1 | └ ログイン | ◯ |  |  | ◯ |  |
| IN | IN-1.2 | └ 更新（refresh） |  | ◯ |  |  | ◯ |
| IN | IN-1.3 | └ ログアウト |  |  | ◯ |  |  |
| IN | IN-2 | **[応答]** |  |  |  |  |  |
| IN | IN-2.1 | └ 200 とトークン | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 204 |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 401（`AUTHENTICATION_FAILED`） |  |  |  | ◯ |  |
| IN | IN-2.4 | └ 接続の失敗 |  |  |  |  | ◯ |
| OU | OU-1 | **[要求]** |  |  |  |  |  |
| OU | OU-1.1 | └ ログインの道へ POST・同じオリジンの資格情報・本文はメールアドレスとパスワード | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 更新の道へ送る |  | ◯ |  |  |  |
| OU | OU-1.3 | └ ログアウトの道へ POST |  |  | ◯ |  |  |
| OU | OU-2 | **[結果]** |  |  |  |  |  |
| OU | OU-2.1 | └ トークンの結果を返す | ◯ | ◯ |  |  |  |
| OU | OU-2.2 | └ 型付きの誤り（応答・401・code） |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 通信の誤り（`network`） |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `authApi#posts the credentials to the login path with same-origin credentials` [UI]
- C02: `authApi#posts to the refresh path and returns the new tokens` [UI]
- C03: `authApi#posts to the logout path` [UI]
- C04: `authApi#turns a failed login into a typed error with the code` [UI]
- C05: `authApi#turns a failed connection into a network error` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- 抜け漏れ: 更新・ログアウトの 4xx の応答、ログインの通信の失敗は、この層では確かめていない（応答の変換は共通の ApiClient の側のテストに任せていると見られる）。[要確認: `shared/api-client` の側のテストで覆われているか]

### ログアウトの印（`logoutIntent`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |
| IN | IN-1.1 | └ 印を立て、2回読み、2回取り出す | ◯ |  |  |
| IN | IN-1.2 | └ 印を立て、提供元の `clearLogoutIntent` を呼ぶ |  | ◯ |  |
| IN | IN-2 | **[シェルの道（AppRouter）]** |  |  |  |
| IN | IN-2.2 | └ `/stay` を描き、最初の効果の後に印を立て、同じ道に留まってから `/other` へ移る |  |  | ◯ |
| OU | OU-1 | **[印]** |  |  |  |
| OU | OU-1.1 | └ 読んでも消えず、取り出しは1回だけ true、その後は false | ◯ |  |  |
| OU | OU-1.2 | └ 印が消える |  | ◯ |  |
| OU | OU-1.4 | └ 同じ道の間は残り、道が変わると消える |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `logoutIntent#marks, peeks without clearing and consumes once` [UI]
- C02: `logoutIntent#is cleared through the provider hook of the shell` [UI]
- C04: `logoutIntent with the router of the shell#leaves the intent while staying on the same path and clears it on the next path change` [UI] — 留まる・移るの一連を1列にした。CI で2度落ちた不安定さの直し（効果を待ってから印を立てる）を含む

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C04 は不安定なテストを直したもので、消す候補にしない。
- 消した（3巡目 層の重なり）: C03（`logoutIntent#keeps the intent on /logout`）は `AppRouter#keeps the intent on /logout and clears it after moving to another path` に含まれる。

### ログインのフォーム（`LoginForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C11 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面の言語]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[入力と送信]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 何も入れずに送る | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ メールアドレスだけ入れて送る |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 両方入れて送る |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 描いただけ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-3 | **[ログインの結果]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 成功 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 401（`AUTHENTICATION_FAILED`、誤ったパスワード） |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 401（`AUTHENTICATION_FAILED`、ロックされた利用者を想定） |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 接続の失敗 |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.5 | └ 応答を待っている間 |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[登録完了からの受け渡し]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 受け渡しなし |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ メールアドレスの受け渡しあり（1回目の表示） |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.3 | └ 受け渡しの後の2回目の表示 |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[入力の誤り]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ メールアドレスの欄の横に誤り | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ パスワードの欄の横に誤り | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ ログインの API を呼ばない | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[ログインの結果の表示]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ホーム（`/`）へ移る |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 認証の失敗は1つの文言（alert）で示す |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ パスワードの欄を空にする |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 接続の失敗は一般の文言 |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ 待つ間はボタンを使えず、終わると使える |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 英語の文言（誤り・ボタン） |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[登録完了の知らせ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 知らせを出さず、メールアドレスは空 |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ axe の違反が無い |  |  |  |  |  |  |  |  | ◯ |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LoginForm#does not submit an empty form and shows a message next to each field` [UI]
- C02: `LoginForm#does not submit when only the password is missing` [UI]
- C03: `LoginForm#moves to the home screen after a successful login` [UI]
- C04: `LoginForm#shows one message for $name and empties the password field`（a wrong password） [UI] — 段4で C05 と it.each の2行にした（元は `#shows one message for every authentication failure and empties the password field`）
- C05: 同上（a locked account） [UI] — 元は `#shows the same message when the account is locked`。段4で確かめを C04 とそろえ、パスワードの欄が空になること（OU-2.3）も確かめる
- C06: `LoginForm#shows a general message when the connection fails` [UI]
- C07: `LoginForm#disables the button while the request is running` [UI]
- C08: `LoginForm#shows the English texts when the browser prefers English` [UI]
- C09: `LoginForm#has no accessibility violations $state`（without a notice） [UI] — 段4で C14 と it.each の2行にした（元は `#has no accessibility violations`）
- C11: `LoginForm after the registration is completed#does not show the notice on the second display or without a hand-off` [UI] — 1回目を描いて外した後の2回目を確かめる。名前にある「受け渡しなし」の場合は、2回目の表示で受け渡しが空になっている状態と同じとして1列にした
- C14: `LoginForm#has no accessibility violations $state`（with the registration notice） [UI] — 元は `LoginForm after the registration is completed#has no accessibility violations with the notice`

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C05 は、画面に届く入力（401 の `AUTHENTICATION_FAILED`）が同じ。ロックの区別はサーバーの側にあり、画面のテストでは入れる値が違うだけ。C04 はパスワードの欄が空になることも確かめるため C05 の OU を含む。認証の失敗の場合のテストのため、消す候補ではなく「まとめる候補」（`it.each` で1つにする）。 → まとめた: C04・C05 を `LoginForm#shows one message for $name and empties the password field` の it.each の2行（a wrong password・a locked account。入れるメールアドレスとパスワードだけが違う）にした。確かめは両方の行で、alert の文言・誤りの Alert・誤りの文・パスワードの欄が空、の4つにそろえた（C05 に OU-2.3 が足された）。
- 重複候補: C01 の判定は `validateLoginInput` の C01 と同じ。画面の層は文言の表示と送らないことを足して確かめるため、価値は別。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C09 は `LoginPage` の C04（フォームを含む画面の axe）に含まれる。部品ごとのアクセシビリティの確かめのため「まとめる候補」。C14 は知らせを出した状態で、描くものが違う。 → C09 と `LoginPage` の C04 は残した（まとめない）。理由: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。同じファイルの C09・C14 は、まとめた: `LoginForm#has no accessibility violations $state` の it.each の2行（without a notice・with the registration notice）にした（部品は同じ `LoginForm` で、受け渡しの有無だけが違う）。
- C09 の IN-4.1（受け渡しなし）は、受け渡しを用意していない描画として付けた。
- 消した（3巡目 層の重なり）: C10（`LoginForm#shows the notice and fills in the handed-off email address`）は `RegistrationPage#saves the choices, hands the email to the login page and does not log in (AC3.2.5, AC3.2.17, AC3.2.18)` に含まれる。
- 消した（3巡目 層の重なり）: C12（`LoginForm#shows the notice in English for the English screen`）は `RegistrationPage#saves the choices, hands the email to the login page and does not log in (AC3.2.5, AC3.2.17, AC3.2.18)` に含まれる。
- 消した（3巡目 層の重なり）: C13（`LoginForm#puts the email address neither in the URL nor in the browser storage`）は `RegistrationPage#saves the choices, hands the email to the login page and does not log in (AC3.2.5, AC3.2.17, AC3.2.18)` に含まれる。

### ログイン画面（`LoginPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[描画]** |  |  |  |  |
| IN | IN-1.1 | └ `/login` で日本語の画面を描く | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[配置]** |  |  |  |  |
| OU | OU-1.1 | └ ログインの配置の本文の中にフォームを置く | ◯ |  |  |  |
| OU | OU-1.2 | └ 見出し（h1）がログイン、アプリの名前を出す |  | ◯ |  |  |
| OU | OU-1.3 | └ 言語の切り替えを右上に置く |  |  | ◯ |  |
| OU | OU-2 | **[アクセシビリティ]** |  |  |  |  |
| OU | OU-2.1 | └ axe の違反が無い |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LoginPage#puts the login form inside the login layout` [UI]
- C02: `LoginPage#shows the application name and the login heading` [UI]
- C03: `LoginPage#puts the language switch at the top right of the login screen` [UI]
- C04: `LoginPage#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 は `LoginLanguageSwitch` の C06 と同じ描画（`LoginPage` を日本語で）・同じ確かめ。部品ごとのアクセシビリティの確かめのため「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。（どちらも部品ごとに1件のアクセシビリティの確かめ） → B3 画面の axe で、`LoginLanguageSwitch` の C06 を消し、この C04 を残した。
- C01〜C03 は IN が同じで OU だけが違う。1つにまとめられるが、確かめが小さいため分けたままでも害は少ない。 → 残した（まとめない）: IN が同じで確かめる OU が違う別々の it。1つにするとケースの数が減り、データだけが違う形でもない。

### ログイン画面の言語の切り替え（`LoginLanguageSwitch`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[始めの言語]** |  |  |  |  |  |
| IN | IN-1.1 | └ 英語 | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 日本語 |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[保存済みの表示の設定]** |  |  |  |  |  |
| IN | IN-2.1 | └ テーマと文字の大きさが保存済み |  |  | ◯ |  |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |
| IN | IN-3.1 | └ 描いただけ | ◯ | ◯ |  |  |  |
| IN | IN-3.2 | └ English を押す |  |  | ◯ |  |  |
| IN | IN-3.3 | └ English を押してから、失敗するログインを送る（401） |  |  |  | ◯ |  |
| IN | IN-3.4 | └ キーボード（Tab・Enter・Shift+Tab・Space）で切り替える |  |  |  |  | ◯ |
| OU | OU-1 | **[選択肢]** |  |  |  |  |  |
| OU | OU-1.1 | └ 英語の画面でも、選択肢はそれぞれの言語の名前で、lang の属性を持つ。組の名前は英語 | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 今の言語が押された状態（aria-pressed）。組の名前は日本語 |  | ◯ |  |  |  |
| OU | OU-2 | **[切り替えの結果]** |  |  |  |  |  |
| OU | OU-2.1 | └ 見出しが英語、`<html lang>` が en、English が押された状態 |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 保存するのは言語だけで、ほかの設定は残る |  |  | ◯ |  |  |
| OU | OU-2.3 | └ ログインの要求の Accept-Language が en で、失敗の文言が英語 |  |  |  | ◯ |  |
| OU | OU-2.4 | └ キーボードで切り替わり、押したボタンにフォーカスが残る |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LoginLanguageSwitch#names the choices in their own languages with lang attributes, even on an English screen` [UI]
- C02: `LoginLanguageSwitch#marks the current language as pressed` [UI]
- C03: `LoginLanguageSwitch#switches the text and <html lang> and saves only the language` [UI]
- C04: `LoginLanguageSwitch#sends a failed login after switching with the switched request language` [UI] — fetch を差し替え、共通の ApiClient を通す
- C05: `LoginLanguageSwitch#switches with the keyboard and keeps the focus on the chosen button` [UI] — 英語へ・日本語へを1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は `LoginPage` の C04 と同じ描画・同じ確かめ（どちらも `LoginPage` を日本語で描いて axe）。部品ごとのアクセシビリティの確かめのため「まとめる候補」。切り替えの部品だけを描いて axe を流す形にすれば、重なりは消える。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。（どちらも部品ごとに1件のアクセシビリティの確かめ） → B3 画面の axe で C06 を消した（下）。
- C04 の失敗の文言（英語）は `LoginForm` の C04 の英語版に当たる。C04 は要求の言語の見出しの確かめが主のため、価値は別。
- 消した（B3 画面の axe）: C06（`LoginLanguageSwitch#has no accessibility violations`）は `LoginPage#has no accessibility violations` の axe が同じ DOM を見る（どちらも `LoginPage` を日本語で描く）。

### ログアウトの画面（`LogoutPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログアウトの印]** |  |  |  |  |
| IN | IN-1.1 | └ 印あり | ◯ |  | ◯ | ◯ |
| IN | IN-1.2 | └ 印なし |  | ◯ |  |  |
| IN | IN-2 | **[描画]** |  |  |  |  |
| IN | IN-2.1 | └ StrictMode で `/logout` を描く（開いた節の保存あり） | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ ログアウトの後に印を立て直し、親を描き直す |  |  | ◯ |  |
| OU | OU-1 | **[ログアウト]** |  |  |  |  |
| OU | OU-1.1 | └ 「ログアウトしています」の状態を出す | ◯ |  |  |  |
| OU | OU-1.2 | └ logout を1回だけ呼ぶ（効果の二度の実行でも） | ◯ |  | ◯ |  |
| OU | OU-1.3 | └ logout を呼ばない |  | ◯ |  |  |
| OU | OU-2 | **[後の状態]** |  |  |  |  |
| OU | OU-2.1 | └ 印が消え、開いた節の保存が消え、道は `/logout` のまま | ◯ |  |  |  |
| OU | OU-2.2 | └ ホーム（`/`）へ置き換えで移り、開いた節の保存は残る |  | ◯ |  |  |
| OU | OU-2.3 | └ 描き直しても何もしない |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |
| OU | OU-3.1 | └ axe の違反が無い |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LogoutPage#logs out once with the intent, clears the intent and the saved expanded ids, and stays` [UI]
- C02: `LogoutPage#goes home with replace and does not log out without the intent` [UI]
- C03: `LogoutPage#does nothing more when it is drawn again` [UI]
- C04: `LogoutPage#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C01 と C03 は「logout が1回」を共有するが、C03 は描き直しの場合で IN が違う。
- C02 の「置き換え（replace）で移る」は、道が `/` になることだけを確かめており、履歴が置き換わったことはテストで確かめていない。[要確認: replace の確かめが要るか]
