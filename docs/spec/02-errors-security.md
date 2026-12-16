# 02 エラー応答・セキュリティの共通の決まり・監査の共通の形

この文書は、すべての機能に共通する次の決まりを書きます。ID の頭は、エラー応答が `ERR`、セキュリティと監査が `SEC` です。

- エラー応答の形（RFC 9457 Problem Details に `code` を足した形）と、問題の種類の説明の API
- すべての `code` の一覧（`code`・状態コード・機能・意味）
- フレームワークの既定のエラー（404・405・406・413・415・想定外の 500 など）の変換
- API のアクセスの水準（`PUBLIC`・`AUTHENTICATED`・`ADMIN`）と、401・403 の形
- セキュリティの共通の決まり（応答のヘッダー、CSRF・CORS、要求の大きさの上限、ログに秘密と個人情報を出さない決まり、接続元 IP）
- 監査の共通の形（記録する項目、種類・結果・失敗の理由の一覧、共通で記録する拒否）

次のことは他の文書に任せ、ここでは参照だけにします。

| 内容 | 文書 |
|---|---|
| 設定（環境変数）の一覧、ログの出力形式、外部への送り出し、ヘルスチェック | `01-platform.md` |
| アクセストークンの中身・検証、ログイン・更新・ログアウト、Origin の確かめ、ロック | `03-auth.md` |
| 各機能の固有の振る舞い（どの操作でどの `code` を返すか、どの監査を残すか） | `03-auth.md`〜`08-ui.md` |
| 監査の表（`audit_events`）の列の型・制約・移行 | `09-internal-db.md` |

> 注: 現行の実装の作り（`common.error`・`common.security`・`access`・`audit` などのパッケージ）は参考です。規範は、外から見える振る舞い（HTTP の応答・状態コード・ヘッダー・監査の行の値）です。

---

## 1. エラー応答の形

### ERR-001 エラー応答の媒体型と項目

API（`/api/**`）とエラーの転送（`/error`）が返すエラー応答は、すべて同じ形にする。

- 媒体型は `application/problem+json`（本文は JSON のオブジェクト）。
- 次の項目を持つ。

| 項目 | 型 | 必ず | 内容 |
|---|---|---|---|
| `type` | 文字列（URI） | 必ず | 問題の種類の説明の URL（`ERR-002`） |
| `title` | 文字列 | 必ず | 問題の種類の名前（表示言語で。`ERR-004`） |
| `status` | 数値 | 必ず | HTTP の状態コード（応答の状態コードと同じ値） |
| `detail` | 文字列 | 必ず | 利用者に見せてよい説明（`ERR-004`） |
| `instance` | 文字列（URI の参照） | 要求のパスが URI として正しいとき | 要求のパス（`ERR-005`） |
| `code` | 文字列 | 必ず | 画面が分岐に使う安定した値（`ERR-012` の一覧のどれか） |
| `traceId` | 文字列 | 要求にトレースIDがあるとき | 分散トレースのトレースID（`ERR-006`） |
| 追加の項目 | 任意 | 機能が決めたとき | 項目ごとの誤りなど（`ERR-007`） |

- `code` と `status` の組は、`ERR-012` の一覧のとおりに固定する（1つの `code` に1つの状態コード）。

**AC**

- Given ログインしていない、When `GET /api/me/preferences`、Then 状態コード 401、`Content-Type` は `application/problem+json`、本文の `status` は `401`、`code` は `AUTHENTICATION_REQUIRED`。
- Given 管理者でない利用者、When `GET /api/admin/check`、Then 状態コード 403、`code` は `ACCESS_DENIED`、`type` は `…/api/problems/access-denied` で終わる。
- 本文に `type`・`title`・`status`・`detail`・`code` が必ずある（どのエラー応答でも）。

### ERR-002 `type` の URL

- `type` は `{ベースURL}/api/problems/{slug}` とする。`slug` は `ERR-003` で決める。
- ベースURL は次の順で決める。
  1. 設定 `MASTERSMITH_WEB_BASE_URL`（`mastersmith.web.base-url`）が空でなければ、その値の前後の空白を除き、末尾の `/` をすべて除いたもの。
  2. 空なら、要求のスキーム（小文字）・ホスト名・ポートから `{scheme}://{host}[:{port}]` を組み立てる。`http` の 80・`https` の 443 はポートを省く。ホスト名が IPv6 のアドレス（`:` を含み `[` で始まらない）なら `[` と `]` で囲む。
- 転送元のヘッダー（`X-Forwarded-Proto`・`X-Forwarded-Host`・`X-Forwarded-Port`）は、`SEC-015` で信頼する設定にしたときだけ、スキーム・ホスト・ポートに反映する。既定では使わない。標準の `Forwarded` ヘッダーは、信頼する設定でも使わない。

**AC**

| 設定 `MASTERSMITH_WEB_BASE_URL` | 要求 | 期待する `type`（`VALIDATION_FAILED` のとき） |
|---|---|---|
| `https://app.example.com/` | 任意 | `https://app.example.com/api/problems/validation-failed` |
| 空 | `http://localhost:8080/api/...` | `http://localhost:8080/api/problems/validation-failed` |
| 空 | `https://app.example.com:443/api/...` | `https://app.example.com/api/problems/validation-failed` |
| 空（転送元のヘッダーを信頼しない） | `X-Forwarded-Host: evil.example.com` を付けた要求 | ホストは要求の Host のまま（`evil.example.com` を使わない） |

### ERR-003 `slug` の導き方

- `slug` は `code` を小文字にし、`_` を `-` に置き換えたもの。例: `VALIDATION_FAILED` → `validation-failed`、`BUSINESS_ROW_NOT_FOUND` → `business-row-not-found`。
- 逆に `slug` から `code` へは、大文字にして `-` を `_` に置き換える。

### ERR-004 `title`・`detail` と表示言語

- 表示言語は要求の `Accept-Language` から決める。
  - 各言語を q 値の大きい順（q 値が同じなら書かれた順）に並べ、q=0 の言語は除く。
  - 先頭の言語部分（`ja-JP` なら `ja`）が最初に `ja` か `en` に当たったものを使う。大文字と小文字は区別しない。
  - ヘッダーが無い・空・形式が正しくない（タグの形の誤り、q の値が 0〜1 の小数 3 桁までの形でない項目）・どれにも当たらないときは日本語（`ja`）。
  - 見るのは先頭から 50 個までの言語。
- `title` は問題の種類の名前を、表示言語で入れる（`ERR-012` の一覧の名前は日本語。英語の名前も各 `code` に必ず1つずつ持つ）。
- `detail` は次のどちらか。
  - 機能が「利用者に見せてよい説明」を決めた場合はその文。
  - 決めていない場合は、問題の種類の説明（どんなときに起きるか）を表示言語で入れる。
- エラー応答には `Content-Language` を付けない（問題の種類の説明の API だけが付ける。`ERR-011`）。

**AC**

| `Accept-Language` | 表示言語 |
|---|---|
| （無し） | ja |
| `en-US,en;q=0.9` | en |
| `fr-FR, en;q=0.5, ja;q=0.8` | ja |
| `fr, de` | ja |
| `en;q=0, ja;q=0.1` | ja |
| `en;q=abc` | ja（その項目は形式の誤りとして捨てる） |

- Given `Accept-Language: en`、When 未認証で `GET /api/me/preferences`、Then `title` は英語の名前（`Authentication required`）。

### ERR-005 `instance`

- `instance` は要求のパス（コンテキストパスを含む URI のパスの部分。問い合わせの部分 `?…` は含めない）。
- パスが URI として正しくない、または空のときは `instance` を載せない。

**AC**: Given 未認証、When `GET /api/me/preferences?x=1`、Then `instance` は `/api/me/preferences`。

### ERR-006 `traceId`

- 要求を処理している分散トレースのトレースID（W3C Trace Context のトレースID、16 進の 32 文字）を `traceId` に入れる。
- 要求にトレースが無いときは項目を載せない。応答の組み立てがトレースの取得の失敗で失敗してはいけない。
- 同じ要求のアプリのログ（`01-platform.md`）と監査の行（`SEC-020`）のトレースIDは、この値と一致する。

### ERR-007 追加の項目

- 機能は、エラー応答に追加の項目を載せられる。追加の項目は `type`・`title`・`status`・`detail`・`instance`・`code`・`traceId` を上書きしない（同じ名前の追加の項目は捨てる）。
- 追加の項目には、利用者が入れた値・内部の情報・秘密情報を入れない。
- 現行の追加の項目は次のとおり（中身の決まりは各機能の文書）。

| 項目 | 付く `code` | 内容 | 詳しい決まり |
|---|---|---|---|
| `fieldErrors` | `VALIDATION_FAILED`、および業務データの 409 の一部（`BUSINESS_DUPLICATE_VALUE`・`BUSINESS_REFERENCE_NOT_FOUND`・`BUSINESS_SAVE_REJECTED`） | 項目ごとの誤り（`ERR-008`） | 各機能の文書、業務データは `07-business-data.md` |
| `definitionChanged` | 業務データの `VALIDATION_FAILED` | 画面を開いた後に定義が変わったか（真偽値。業務データの入力の誤りでは必ず付く） | `07-business-data.md` |
| `errors`・`total` | `DSL_INVALID` | DSL の誤りの一覧と件数 | `06-dsl.md` |
| `errors` | `ROLE_TRANSFER_INVALID` | 権限の YAML の誤りの一覧 | `05-roles.md` |
| `assignedUsers`・`assignedGroups` | `ROLE_IN_USE` | 残っている割り当て | `05-roles.md` |
| `members`・`assignedRoles` | `GROUP_IN_USE` | 残っているメンバーとロールの割り当て | `05-roles.md` |
| `invitationId`・`page` | `INVITATION_ALREADY_PENDING` | 有効な招待の ID と、一覧の中のページ | `04-users.md` |

### ERR-008 項目ごとの誤り（`fieldErrors`）

- `fieldErrors` は配列で、各要素は次の項目を持つ。

| 項目 | 内容 |
|---|---|
| `field` | 誤りのある項目の名前（要求の JSON の項目名。業務データではカラムの名前） |
| `reason` | 誤りの理由（大文字とアンダースコアの値） |
| `message` | 業務データだけ。DSL に書かれた正規表現の説明（`{"ja": …, "en": …}`）。`07-business-data.md` |

- 要素に、利用者が入れた値を載せない。
- 業務データ以外の機能の `reason` は次の共通の値から選ぶ。値を足すのは互換の変更（画面は知らない値を一般の文言で出す）、名前の変更・削除は壊れる変更として扱う。

| `reason` | 意味 |
|---|---|
| `REQUIRED` | 値が無い（項目が無い・null・空の文字列。氏名などは前後の空白を除いた後の空） |
| `TOO_SHORT` | 短すぎる（例: 新しいパスワードが 12 コードポイント未満） |
| `TOO_LONG` | 長すぎる |
| `INVALID_CHARACTER` | 使えない文字（制御文字 Cc・見えない書式の文字 Cf など）がある |
| `INVALID_VALUE` | 決めた値（列挙）のどれにも完全に一致しない |
| `MISMATCH` | 確かめの値が一致しない |

- 各項目の上限の値と、どの項目でどの理由を返すかは各機能の文書に書く。業務データの `reason` の値は `07-business-data.md` に書く。

**AC**: Given 管理者、When `POST /api/admin/roles` に `{"name": ""}`、Then 400、`code` は `VALIDATION_FAILED`、`fieldErrors` は `[{"field": "name", "reason": "REQUIRED"}]`。

### ERR-009 内部の情報を応答に出さない

- エラー応答に、例外のメッセージ・例外のクラスの名前・スタックトレース・SQL の文・JDBC の例外の文・YAML や JSON Schema の部品の例外の文・メールの部品の例外の文・SMTP の応答を載せない。
- `detail` は `ERR-004` のとおり、機能が決めた文か問題の種類の説明だけにする。
- Spring Boot の既定のエラーの本文（`timestamp`・`error`・`exception`・`message`・`trace`・`errors`・`path`）を返さない。

**AC**

- Given 処理の途中で想定外の例外が起きる、When その API を呼ぶ、Then 500、`code` は `INTERNAL_ERROR`、本文に例外のメッセージとクラスの名前が含まれない、本文に `trace`・`exception`・`message` の項目が無い。
- Given 管理者、本文が壊れた JSON（`{"name":`）、When `POST /api/admin/roles`、Then 400、`code` は `MALFORMED_REQUEST`、本文に JSON の部品の例外の文（読み取りの位置など）が含まれない。

### ERR-010 問題の種類の定義の決まり

- すべての `code` は、次の値を持つ「問題の種類」として定義する。
  - `code`: `^[A-Z][A-Z0-9_]*$` に合う値。一度決めたら変えない。
  - 状態コード: 400〜599。
  - 名前・説明（どんなときに起きるか）: 日本語と英語の両方。どちらも空にしない。説明に個々の要求の内容（メールアドレス・ID・入れた値）を入れない。
  - すべきこと: 日本語と英語の両方（無くてもよい）。
- `code` と `slug` はアプリ全体で重ならない。重なる定義があれば起動を失敗させる。
- 状態コードが同じでも、機能が画面で分けたい失敗には別の `code` を割り当てる。
- 入力の誤り（`VALIDATION_FAILED`）・未認証（`AUTHENTICATION_REQUIRED`）・権限不足（`ACCESS_DENIED`）・見つからない API（`NOT_FOUND`）など共通の `code` は、機能の側で重ねて定義せず、共通のものを使う。

### ERR-011 問題の種類の説明の API（`GET /api/problems/{slug}`）

- 水準は `PUBLIC`（ログインを求めない）。
- `slug` に当たる問題の種類が無ければ 404 / `NOT_FOUND` のエラー応答（`ERR-001` の形）。
- 応答の形式は `Accept` で決める。
  - `Accept` を q 値の大きい順（同じ q 値は書かれた順）に見て、q=0 の型を除き、最初に当たったものが
    - `*/*` なら JSON
    - `text/html` と両立する型（`text/html`・`text/*`）なら HTML
    - `application/json` と両立する型（`application/json`・`application/*`）なら JSON
  - `Accept` が無い・空・形式が正しくない・どれにも当たらないときは JSON。
- 表示言語は `Accept-Language` で決め（`ERR-004` と同じ規則）、応答に `Content-Language: ja` または `en` を付ける。
- 状態コードは 200。

JSON のとき（`Content-Type: application/json`）の項目:

| 項目 | 内容 |
|---|---|
| `code` | `code` |
| `status` | 状態コード（数値） |
| `title` | 名前（表示言語） |
| `description` | どんなときに起きるか（表示言語） |
| `resolution` | 利用者がすべきこと（表示言語。無ければ null） |
| `language` | 表示言語（`ja` または `en`） |

HTML のとき（`Content-Type: text/html;charset=UTF-8`）:

- `<html lang="{ja|en}">`、`<title>` と `<h1>` に名前、`<dl>` に次の組を並べる（見出しは表示言語）。

| 見出し（ja） | 見出し（en） | 値 |
|---|---|---|
| コード | Code | `code` |
| 状態コード | HTTP status | 状態コード |
| 起きるとき | When it occurs | 説明 |
| すべきこと | What to do | すべきこと（無ければこの組を出さない） |

- 値はすべて HTML としてエスケープする。要求から受け取った値（`slug` を含む）を HTML に埋め込まない。
- 埋め込みのスクリプト・スタイルを持たない（`SEC-012` の CSP で動く形にする）。

**AC**

| 要求 | 期待 |
|---|---|
| `GET /api/problems/validation-failed`（`Accept` 無し） | 200、JSON、`code` は `VALIDATION_FAILED`、`status` は 400、`language` は `ja`、`Content-Language: ja` |
| 同じ、`Accept: text/html` | 200、`text/html;charset=UTF-8`、`<html lang="ja">` |
| 同じ、`Accept: text/html;q=0.5, application/json` | JSON |
| 同じ、`Accept: */*` | JSON |
| 同じ、`Accept-Language: en` | `title` は `Validation failed`、`Content-Language: en` |
| `GET /api/problems/no-such-problem` | 404、`application/problem+json`、`code` は `NOT_FOUND` |
| `GET /api/problems/validation-failed`（ログインなし） | 200（401 にならない） |

---

## 2. `code` の一覧

### ERR-012 すべての `code`

- アプリが返す `code` は、次の表の 63 件だけとする（共通 8・アクセス 2・認証 4・利用者 2・利用者の管理 5・招待と登録 5・グループ 5・ロールと権限 10・DSL の管理 9・業務データ 13）。
- 状態コードは表のとおりに固定する。名前（日本語・英語）は表のとおりにする。説明（どんなときに起きるか）とすべきことの文は、表の「意味」を保てば文言は自由。
- どの操作でどの `code` を返すかは「詳しい決まり」の文書に書く。

#### 共通（フレームワークの既定のエラーと入力の誤り）

| `code` | 状態 | 名前（ja / en） | 意味 | 詳しい決まり |
|---|---|---|---|---|
| `VALIDATION_FAILED` | 400 | 入力の検証に失敗しました / Validation failed | 要求の入力値が決まりに合わない（必須の値が無い、形式や範囲が正しくないなど） | `ERR-013`、各機能 |
| `MALFORMED_REQUEST` | 400 | 要求の形式が正しくありません / Malformed request | 要求の本文を読み取れない（JSON の形式が正しくないなど） | `ERR-013` |
| `NOT_FOUND` | 404 | 見つかりません / Not found | 指定された API または情報が無い | `ERR-013`・`ERR-011` |
| `METHOD_NOT_ALLOWED` | 405 | 許可されていない操作です / Method not allowed | その URL で要求の HTTP メソッドを使えない | `ERR-013` |
| `NOT_ACCEPTABLE` | 406 | 応答の形式に対応していません / Not acceptable | `Accept` の形式で応答を返せない | `ERR-013` |
| `PAYLOAD_TOO_LARGE` | 413 | 要求が大きすぎます / Payload too large | 要求の本文が大きさの上限を超えた | `SEC-014` |
| `UNSUPPORTED_MEDIA_TYPE` | 415 | 対応していない形式です / Unsupported media type | 要求の本文の形式（`Content-Type`）に対応していない | `ERR-013` |
| `INTERNAL_ERROR` | 500 | サーバーでエラーが起きました / Internal server error | サーバーで想定していないエラーが起きた | `ERR-013`・`ERR-014` |

#### アクセス（認可と要求の検査）

| `code` | 状態 | 名前（ja / en） | 意味 | 詳しい決まり |
|---|---|---|---|---|
| `ACCESS_DENIED` | 403 | この操作を行う権限がありません / Access denied | ログイン中の利用者に、その操作の権限が無い | `SEC-008` |
| `REQUEST_REJECTED` | 400 | 要求を受け付けられません / Request rejected | 要求の URL に安全のために受け付けない書き方が含まれる | `SEC-009` |

> 注（食い違い）: 現行の実装の `ACCESS_DENIED` の説明の文は「この操作には管理者の権限が必要です。…」で、管理者の領域に限った書き方になっている。一方、同じ `code` は業務データの権限の不足（`07-business-data.md`）や、利用者の管理の操作の確かめ直し（`04-users.md`）でも返す。この仕様では意味を「その操作の権限が無い」として書く（状態コードと `code` は同じ）。

#### 認証（`03-auth.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `AUTHENTICATION_FAILED` | 401 | ログインできませんでした / Authentication failed | ログインの照合に失敗した（メールアドレスかパスワードが正しくない、など。理由は応答で区別しない） |
| `AUTHENTICATION_REQUIRED` | 401 | ログインが必要です / Authentication required | ログインが要る API に、有効なアクセストークンが無い（無い・壊れている・期限切れ・利用者がいない・停止中） |
| `REFRESH_FAILED` | 401 | ログインの状態を更新できませんでした / Session refresh failed | リフレッシュトークンが無い・無効・期限切れ |
| `ORIGIN_NOT_ALLOWED` | 403 | 許可されていない送り元です / Origin not allowed | 更新・ログアウトの要求の `Origin` が配信元と一致しない |

#### 利用者（`04-users.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `PASSWORD_CURRENT_MISMATCH` | 400 | 今のパスワードが正しくありません / Current password is incorrect | パスワードの変更で、入力した今のパスワードが正しくない |
| `USER_NOT_FOUND` | 404 | 利用者が見つかりません / User not found | 指定した利用者がいない |

#### 利用者の管理（`04-users.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `USER_ADMIN_SELF_OPERATION` | 409 | 自分自身には行えない操作です / This operation cannot be applied to yourself | 自分自身の管理者の印・利用の停止は変えられない |
| `USER_ADMIN_TARGET_SUSPENDED` | 409 | 対象の利用者は停止中です / The user is suspended | 停止中の利用者の管理者の印は変えられない |
| `USER_ADMIN_NO_CHANGE` | 409 | 変えるものがありません / Nothing to change | 利用者はすでにその状態 |
| `USER_ADMIN_LAST_ADMIN` | 409 | 最後の有効な管理者です / This is the last active administrator | 有効な管理者が 0 人になる操作 |
| `USER_ADMIN_BUSY` | 409 | ほかの操作と重なりました / Another operation is in progress | 同じ利用者へのほかの操作を待てなかった（状態は変わらない） |

#### 招待と登録（`04-users.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `INVITATION_EMAIL_REGISTERED` | 409 | 登録済みのメールアドレスです / Email address already registered | そのメールアドレスの利用者がすでにいる |
| `INVITATION_ALREADY_PENDING` | 409 | 招待中のメールアドレスです / Invitation already pending | そのメールアドレスへの有効な招待がすでにある |
| `INVITATION_NOT_CONFIGURED` | 503 | 招待を使えない設定です / Invitations are not configured | 招待のリンクのベースURL かメールの送信の設定が無い |
| `INVITATION_NOT_FOUND` | 404 | 招待が見つかりません / Invitation not found | 指定した招待が無いか、完了・取り消し済み |
| `REGISTRATION_LINK_INVALID` | 404 | このリンクは使えません / This link cannot be used | 招待のリンクが無効・期限切れ・使用済み |

#### グループ（`05-roles.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `GROUP_NOT_FOUND` | 404 | グループが見つかりません / Group not found | 指定したグループが無い |
| `GROUP_NAME_DUPLICATE` | 409 | 同じ名前のグループがあります / A group with the same name exists | 同じ名前（大文字と小文字の違いを除く）のグループがある |
| `GROUP_IN_USE` | 409 | グループは使用中です / The group is in use | メンバーかロールの割り当てが残っていて削除できない |
| `GROUP_NO_CHANGE` | 409 | 変えるものがありません / Nothing to change | グループはすでにその状態 |
| `GROUP_BUSY` | 409 | ほかの操作と重なりました / Another operation is in progress | 同じグループへのほかの操作を待てなかった（状態は変わらない） |

#### ロールと権限（`05-roles.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `ROLE_NOT_FOUND` | 404 | ロールが見つかりません / Role not found | 指定したロールが無い |
| `ROLE_NAME_DUPLICATE` | 409 | 同じ名前のロールがあります / A role with the same name exists | 同じ名前（大文字と小文字の違いを除く）のロールがある |
| `ROLE_IN_USE` | 409 | ロールは使用中です / The role is in use | 利用者かグループへの割り当てが残っていて削除できない |
| `ROLE_NO_CHANGE` | 409 | 変えるものがありません / Nothing to change | ロールはすでにその状態 |
| `ROLE_BUSY` | 409 | ほかの操作と重なりました / Another operation is in progress | 同じロールへのほかの操作を待てなかった（状態は変わらない） |
| `PERMISSION_TARGET_NOT_IN_DSL` | 409 | 今の DSL に無い対象です / The target is not in the current DSL | 今の DSL に無い対象には権限を設定できない |
| `DSL_NOT_APPLIED` | 409 | DSL が適用されていません / No DSL is applied | 適用済みの DSL が無く、権限を設定する対象が無い |
| `ROLE_NOT_ASSIGNED` | 409 | 割り当てられていないロールです / The role is not assigned | 作業ロールに、自分に割り当てられていないロールを選んだ |
| `ROLE_TRANSFER_INVALID` | 400 | 権限の YAML に誤りがあります / The permission YAML has errors | 権限の YAML を読めないか、中身に誤りがある |
| `ROLE_TRANSFER_STALE` | 409 | 確かめの後に状態が変わりました / The state changed after the check | 確かめの後にロール・権限の設定・DSL が変わった |

#### DSL の管理（`06-dsl.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `DSL_INVALID` | 422 | DSL が検証を通りません / Invalid DSL | DSL の書式・版・内容が決まりに合わない（誤りの一覧を付ける） |
| `DSL_TOO_LARGE` | 413 | DSL が大きすぎます / DSL too large | 投入した DSL の本文が大きさの上限を超えた（`SEC-014`） |
| `DSL_PREVIEW_NOT_FOUND` | 404 | プレビューがありません / No preview | プレビュー中の DSL が無い |
| `DSL_PREVIEW_CHANGED` | 409 | プレビューが変わりました / Preview changed | 適用しようとしたプレビューが置き換えられたか破棄された |
| `DSL_APPLIED_NOT_FOUND` | 404 | 適用中の DSL がありません / No applied DSL | 適用中の DSL がまだ無い |
| `DSL_REVISION_NOT_FOUND` | 404 | 履歴の版がありません / Revision not found | 指定した版が履歴に無い（件数の上限で消えた場合を含む） |
| `TARGET_DB_UNCONFIGURED` | 503 | 対象DB が設定されていません / Target database not configured | 対象DB の接続先が設定されていないため、スキーマを読み込めない |
| `TARGET_DB_UNAVAILABLE` | 503 | 対象DB に接続できません / Target database unavailable | 対象DB に接続できないか時間内に応答が無く、スキーマを読み込めない |
| `DSL_BUSY` | 503 | ほかの処理中です / Busy | DSL のほかの重い処理が進んでいて受け付けない（状態は変わらない） |

#### 業務データ（`07-business-data.md`）

| `code` | 状態 | 名前（ja / en） | 意味 |
|---|---|---|---|
| `BUSINESS_DSL_NOT_APPLIED` | 404 | DSL が適用されていません / No DSL is applied | 業務データの定義（DSL）がまだ適用されていない |
| `BUSINESS_TABLE_NOT_FOUND` | 404 | テーブルが見つかりません / Table not found | 指定したテーブルが適用中の DSL に無い |
| `BUSINESS_ROW_NOT_FOUND` | 404 | 行が見つかりません / Row not found | 指定した行が無い |
| `BUSINESS_ROW_OPERATION_NOT_ALLOWED` | 409 | このテーブルではその操作を行えません / The operation is not allowed for this table | 主キーが無い・主キーを見られない・ビューであるなどで、行を1件に決める操作ができない |
| `BUSINESS_ROW_NOT_UNIQUE` | 409 | 行が1つに決まりません / The row is not unique | 指定した主キーに当たる行が2行以上ある |
| `BUSINESS_TARGET_DB_MISMATCH` | 409 | DSL と対象DB が合いません / The DSL does not match the target database | DSL のテーブル・カラムが対象DB に無いか、値を DSL の型で読めない |
| `BUSINESS_TARGET_DB_UNAVAILABLE` | 503 | 対象DB に接続できません / The target database is unavailable | 対象DB に接続できないか、接続が設定されていない |
| `BUSINESS_TARGET_DB_TIMEOUT` | 503 | 対象DB の問い合わせが時間切れになりました / The target database query timed out | 対象DB の問い合わせが時間の上限までに終わらない |
| `BUSINESS_DEFINITION_CHANGED` | 409 | テーブルの定義が変わりました / The table definition has changed | 画面を開いた後にテーブルの定義（DSL または作業ロール）が変わり、保存しなかった |
| `BUSINESS_WRITE_NOT_CONFIGURED` | 409 | 業務データの書き込みが設定されていません / Writing business data is not configured | 対象DB の書き込みの接続が設定されていない |
| `BUSINESS_DUPLICATE_VALUE` | 409 | 同じ値の行があります / A row with the same value exists | 重ならないように決めた項目に、ほかの行と同じ値が入っている |
| `BUSINESS_REFERENCE_NOT_FOUND` | 409 | 参照先に無い値です / The referenced value does not exist | 参照する項目に、参照先に無い値が入っている |
| `BUSINESS_SAVE_REJECTED` | 409 | 対象DB が保存を受け付けませんでした / The target database rejected the save | 対象DB の決まり（参照されている行・必須・長さ・桁など）に合わない |

**AC**

- 表の 63 件のそれぞれについて、`GET /api/problems/{slug}` が 200 を返し、JSON の `code`・`status` が表と一致する。
- 表に無い `slug`（例: `unknown-code`）は 404 / `NOT_FOUND`。
- どの API のエラー応答の `code` も、表のどれかであり、`status` は表の状態コードと一致する。

---

## 3. フレームワークの既定のエラーの変換

### ERR-013 例外の変換の対応

- API の処理の中で起きた失敗は、1か所でまとめて `ERR-001` の形に変える。個々の API で別の形のエラーの本文を組み立てない。
- 対応は次のとおり。上から順に当て、どれにも当たらないものは 500 / `INTERNAL_ERROR`。

| 失敗の種類 | 状態 | `code` | 補足 |
|---|---|---|---|
| 機能が決めた想定内の失敗（業務エラー） | 機能が決めた `code` の状態 | 機能が決めた `code` | `detail`・追加の項目は機能が決めたもの（`ERR-004`・`ERR-007`） |
| 入力の検証の失敗（本文の項目の検証・引数の検証・制約の違反） | 400 | `VALIDATION_FAILED` | 機能が `fieldErrors` を付けない場合は付かない |
| パスの変数・問い合わせの引数の型の誤り（例: 数の ID に `abc`） | 400 | `VALIDATION_FAILED` | |
| 必須の要求の引数・ヘッダー・Cookie・マルチパートの部分が無い | 400 | `VALIDATION_FAILED` | |
| 本文を読み取れない（壊れた JSON、項目の型が JSON で合わない、必須の本文が空） | 400 | `MALFORMED_REQUEST` | |
| 当たる API・静的なファイルが無い | 404 | `NOT_FOUND` | `ERR-016` |
| その道で使えない HTTP メソッド | 405 | `METHOD_NOT_ALLOWED` | 使えるメソッドを `Allow` ヘッダーで示す |
| `Accept` の形式で返せない | 406 | `NOT_ACCEPTABLE` | 本文は `application/problem+json` で返す |
| 本文の形式（`Content-Type`）に対応していない | 415 | `UNSUPPORTED_MEDIA_TYPE` | |
| マルチパートの上限を超えた | 413 | `PAYLOAD_TOO_LARGE` | 本文の上限は通常 `SEC-014` が先に断る |
| 上のどれでもない例外 | 500 | `INTERNAL_ERROR` | |

**AC**

| 要求（管理者のアクセストークン付き） | 期待 |
|---|---|
| `GET /api/admin/roles/abc` | 400、`VALIDATION_FAILED` |
| `POST /api/admin/roles`、`Content-Type: application/json`、本文 `{"name":` | 400、`MALFORMED_REQUEST` |
| `POST /api/admin/roles`、`Content-Type: text/plain`、本文 `x` | 415、`UNSUPPORTED_MEDIA_TYPE` |
| `PATCH /api/admin/roles` | 405、`METHOD_NOT_ALLOWED`、`Allow` に `GET` と `POST` を含む |
| `GET /api/admin/roles`、`Accept: image/png` | 406、`NOT_ACCEPTABLE`、`Content-Type: application/problem+json` |
| `GET /api/admin/no-such-api` | 404、`NOT_FOUND` |

### ERR-014 アプリの処理の外で起きたエラー（`/error`）

- サーブレットコンテナやフィルターで起きて、エラーの転送（`/error`）に回ったエラーも `ERR-001` の形にする。Spring Boot の既定のエラーの本文・白い既定のエラー画面（whitelabel）は出さない。
- `/error` は `GET`・`HEAD`・`OPTIONS`・`POST`・`PUT`・`PATCH`・`DELETE` のどれで届いても同じ応答を返し、状態を変えない。水準は `PUBLIC`（`SEC-003`）。
- 状態コードから `code` を次のとおり当てる。

| 転送の状態コード | 応答の状態 | `code` |
|---|---|---|
| 400 | 400 | `MALFORMED_REQUEST` |
| 404 | 404 | `NOT_FOUND` |
| 405 | 405 | `METHOD_NOT_ALLOWED` |
| 406 | 406 | `NOT_ACCEPTABLE` |
| 413 | 413 | `PAYLOAD_TOO_LARGE` |
| 415 | 415 | `UNSUPPORTED_MEDIA_TYPE` |
| 上記以外・状態コードが無い | 500 | `INTERNAL_ERROR` |

- この経路の `instance` は、エラーの転送の要求のパス（現行の Tomcat では `/error`）になる。この経路の `instance` の値は規範としない。

**AC**: Given `/error` へ直接 `GET`（転送の状態コードが無い）、Then 500、`code` は `INTERNAL_ERROR`、`application/problem+json`。

### ERR-015 エラー応答に変えたときのログ

- 変えた1か所で、1件だけログを出す（同じ失敗を重ねて出さない）。
  - 想定内（4xx、および業務エラーは 5xx でも）: WARN。キーと値で `code`・`status`・例外のクラスの名前（`exceptionType`）を出す。スタックトレースは出さない。
  - 想定外（業務エラーでない 5xx）: ERROR。`code`・`status` とスタックトレースを出す。
  - 想定外のうち、原因の連なりに「行の排他の失敗（待ちの上限切れ・行き詰まり）」か「一意の制約の違反（SQLState `23505`、またはデータの整合の違反の例外）」があるもの: ERROR に `code`・`status`・例外のクラスの名前（`exceptionClass`）だけを出し、例外の文とスタックトレースを出さない（文に行の値やメールアドレスが入りうるため）。
- `/error` の経路（`ERR-014`）は、5xx を ERROR（原因の例外があればスタックトレース付き）、それ以外を WARN にし、どちらも `code`・`status` を出す。
- ログの形式と送り先は `01-platform.md`。

### ERR-016 見つからない道

- `/api/` と `/actuator/` の下で、当たる API が無い要求は、`ERR-001` の形の 404 / `NOT_FOUND`。
  - ただし `/api/**` は既定でログインが要る（`SEC-002`）ため、ログインしていない要求は 404 の前に 401 / `AUTHENTICATION_REQUIRED` になる。
- それ以外の道（画面の URL）で、静的なファイルが無い要求には、画面の入口（`index.html`）を 200 で返す（画面の URL の直接の表示と再読み込みのため。`08-ui.md`）。

**AC**

| 要求 | 期待 |
|---|---|
| `GET /api/no-such-api`（ログインなし） | 401、`AUTHENTICATION_REQUIRED` |
| `GET /api/no-such-api`（ログイン済み） | 404、`NOT_FOUND` |
| `GET /actuator/env` | 404、`NOT_FOUND`（`01-platform.md` のとおり health 以外は公開しない） |
| `GET /no-such-screen`（`/api/`・`/actuator/` の外） | 200、`index.html`（画面の側の扱いは `08-ui.md`） |

### ERR-017 フィルターの段階のエラー

- API の処理に届く前に断る応答（401・403・400 `REQUEST_REJECTED`・413）も、`ERR-001` と同じ形・同じ項目で返す（`type`・`title`・`detail`・`instance`・`code`・`traceId` の決め方も同じ）。
- これらの応答にも `SEC-012` のヘッダーと `SEC-013` の `Cache-Control` を付ける。

---

## 4. API のアクセスの水準

### SEC-001 3つの水準

API の口（メソッドと道の組）は、次の3つのどれか1つの水準を持つ。

| 水準 | 意味 | 道の決まり |
|---|---|---|
| `PUBLIC` | ログインしなくても届く | `SEC-003` の一覧だけ |
| `AUTHENTICATED` | ログインが要る（有効なアクセストークン） | `/api/` の下で、管理者の領域（`SEC-005`）の外 |
| `ADMIN` | ログインし、かつ管理者である | 管理者の領域（`/api/admin` と `/api/admin/` の下）。管理者の領域の口は必ず `ADMIN` |

- 判定はサーバー側で、要求ごとに行う。画面でメニューやボタンを隠すことを判定の代わりにしない。
- `ADMIN` と `AUTHENTICATED` の口の中で、さらに細かい権限（ロール・作業ロールによる業務データの権限、操作した人の確かめ直しなど）を判定する機能がある。それは各機能の文書に書き、拒否は `SEC-008` の 403 の形で返す。
- 新しい口を足すときは、どの水準かを決めて一覧（`SEC-003`〜`SEC-005`）に足す。

> 参考: 現行の実装は、口の隣に水準の印（注釈 `@ApiAccess(PUBLIC | AUTHENTICATED | ADMIN)`）を付け、印と実際の判定が一致することをテストで確かめている。印は読み手と検査のためのもので、判定そのものは Spring Security の決まりが行う。クローンでは印の仕組みは規範ではない。

### SEC-002 判定の順と既定

要求の道に対して、次の順に最初に当たった決まりを使う。

1. `/actuator/health`・`/api/problems/**` は認証を求めない。
2. `/api/auth/login`・`/api/auth/session/**` は認証を求めない（すべてのメソッド。使えないメソッドは 405 になる）。
3. `/api/admin` と `/api/admin/**` は管理者だけ（`SEC-006`）。
4. `POST /api/registration/verify`・`POST /api/registration/complete` は認証を求めない（このメソッドだけ）。
5. `GET /api/appearance` は認証を求めない（このメソッドだけ）。
6. それ以外の `/api/**` はログインが要る。
7. `/api/**` の外（画面の配信・`/error`・`/actuator/**`）は認証を求めない。

- 上の 4・5 のほかのメソッド（例: `GET /api/registration/verify`、`PUT /api/appearance`）は 6 に当たり、ログインしていなければ 401。
- アクセストークンは `Authorization: Bearer …` のヘッダーからだけ読む。問い合わせの引数・フォームの本文からは読まない。`/api/auth/**` ではヘッダーがあっても読まない（期限切れのトークンが付いていてもログイン・更新・ログアウトを妨げない）。トークンの検証の中身は `03-auth.md`。
- 認証を求めない道でも、`Authorization` ヘッダーに壊れた・無効なアクセストークンが付いていれば 401 / `AUTHENTICATION_REQUIRED` になる（`/api/auth/**` を除く）。

**AC**

| 要求（ログインなし） | 期待 |
|---|---|
| `POST /api/auth/login`（正しい形の本文） | 401 にならない（ログインの判定へ進む。`03-auth.md`） |
| `GET /api/auth/login` | 405、`METHOD_NOT_ALLOWED` |
| `GET /api/appearance` | 200 |
| `PUT /api/appearance` | 401、`AUTHENTICATION_REQUIRED` |
| `GET /api/registration/verify` | 401、`AUTHENTICATION_REQUIRED` |
| `GET /api/me/navigation` | 401、`AUTHENTICATION_REQUIRED` |
| `GET /api/admin/users` | 401、`AUTHENTICATION_REQUIRED` |
| `GET /api/appearance`、`Authorization: Bearer abc`（壊れたトークン） | 401、`AUTHENTICATION_REQUIRED` |
| `GET /actuator/health` | 200 |
| `GET /`（画面） | 200 |

### SEC-003 `PUBLIC` の口の一覧

| メソッド | 道 | 内容 | 詳しい決まり |
|---|---|---|---|
| POST | `/api/auth/login` | ログイン | `03-auth.md` |
| POST | `/api/auth/session/refresh` | トークンの更新（リフレッシュトークンの Cookie と Origin の確かめ） | `03-auth.md` |
| POST | `/api/auth/session/logout` | ログアウト | `03-auth.md` |
| GET | `/api/appearance` | 見た目の設定（アプリの名前・色など） | `08-ui.md` |
| GET | `/api/problems/{slug}` | 問題の種類の説明 | `ERR-011` |
| POST | `/api/registration/verify` | 招待のリンクの確かめ | `04-users.md` |
| POST | `/api/registration/complete` | 招待からの登録の完了 | `04-users.md` |
| GET・HEAD・OPTIONS・POST・PUT・PATCH・DELETE | `/error` | エラーの転送の応答 | `ERR-014` |

- このほか `/actuator/health`（ヘルスチェック。`01-platform.md`）と画面の配信は認証を求めない。
- この一覧に無い `/api/**` の口は、`PUBLIC` にしない。

### SEC-004 `AUTHENTICATED` の口の一覧

| メソッド | 道 | 内容 | 詳しい決まり |
|---|---|---|---|
| GET・PUT | `/api/me/preferences` | 自分の設定（言語・外観など） | `04-users.md` |
| POST | `/api/me/password` | 自分のパスワードの変更 | `04-users.md` |
| GET | `/api/me/navigation` | 自分のナビゲーション（メニュー） | `05-roles.md` |
| GET・PUT | `/api/me/work-role` | 自分の作業ロール | `05-roles.md` |
| GET | `/api/me/permissions/schemas`・`/api/me/permissions/tables`・`/api/me/permissions/columns` | 自分の権限 | `05-roles.md` |
| POST | `/api/tables/definition` | 業務データのテーブルの定義 | `07-business-data.md` |
| POST | `/api/tables/rows/search` | 業務データの検索 | `07-business-data.md` |
| POST | `/api/tables/rows/get` | 業務データの1行 | `07-business-data.md` |
| POST | `/api/tables/reference/rows` | 他テーブル参照の候補 | `07-business-data.md` |
| POST | `/api/tables/rows` | 業務データの作成 | `07-business-data.md` |
| PATCH | `/api/tables/rows` | 業務データの更新 | `07-business-data.md` |
| POST | `/api/tables/rows/delete` | 業務データの削除 | `07-business-data.md` |

- 業務データの口は、ログインに加えて、作業ロールの権限で判定する（`07-business-data.md`）。権限が無いときは 403 / `ACCESS_DENIED`。

### SEC-005 `ADMIN` の口の一覧と管理者の領域

管理者の領域の判定:

- 要求のパス（コンテキストパスを除いたもの）が `/api/admin` と完全に一致するか、`/api/admin/` で始まるとき、管理者の領域とする。
- 大文字と小文字は区別する（`/API/admin/...`・`/api/Admin/...` は管理者の領域ではない。`/api/**` の既定でログインが要り、当たる口が無ければ 404）。
- `/api/admin` と `/api/admin/` は、どちらも管理者の領域（末尾の `/` の有無で判定を変えない）。
- `/api/adminx` のように `/api/admin` で始まるだけの道は管理者の領域ではない。
- 同じ判定を、アクセスの判定と、拒否の監査（`SEC-025`）の両方に使う（判定と記録をずらさない）。

| メソッド | 道 | 内容 | 詳しい決まり |
|---|---|---|---|
| GET | `/api/admin/check` | 管理者の領域を表示してよいかの確かめ（管理者なら 204・本文なし） | `03-auth.md`・`08-ui.md` |
| GET・POST | `/api/admin/users` 以下（`GET /api/admin/users`、`PUT /{userId}/profile`、`POST /{userId}/grant-admin`・`/revoke-admin`・`/suspend`・`/resume`・`/reset-login-failures`） | 利用者の管理 | `04-users.md` |
| GET | `/api/admin/users/{userId}/roles` | 利用者に割り当てたロール | `05-roles.md` |
| POST・GET | `/api/admin/invitations`、`POST /api/admin/invitations/{invitationId}/resend`・`/cancel` | 招待の管理 | `04-users.md` |
| GET・POST | `/api/admin/groups`、`GET・PUT・DELETE /api/admin/groups/{groupId}`、`POST /api/admin/groups/{groupId}/members`、`DELETE /api/admin/groups/{groupId}/members/{userId}` | グループの管理 | `05-roles.md` |
| GET | `/api/admin/groups/{groupId}/roles` | グループに割り当てたロール | `05-roles.md` |
| GET・POST | `/api/admin/roles`、`GET・PUT・DELETE /api/admin/roles/{roleId}` | ロールの管理 | `05-roles.md` |
| GET・POST | `/api/admin/roles/{roleId}/assignments`、`DELETE …/assignments/users/{userId}`・`…/assignments/groups/{groupId}` | ロールの割り当て | `05-roles.md` |
| GET・PUT・POST | `/api/admin/roles/{roleId}/permissions/schemas`・`/tables`・`/columns`（GET）、`/api/admin/roles/{roleId}/permissions`（PUT）、`…/permissions/clear`（POST） | ロールの権限 | `05-roles.md` |
| GET・POST | `/api/admin/role-transfer/export`（GET）・`/check`（POST）・`/apply`（POST） | 権限の受け渡し（YAML） | `05-roles.md` |
| GET・POST・DELETE | `/api/admin/dsl/status`・`/preview`（GET・POST・DELETE）・`/preview/generate`（POST）・`/preview/download`（GET）・`/apply`（POST）・`/history`（GET）・`/history/{revisionId}/restore`（POST）・`/applied/download`（GET） | DSL の管理 | `06-dsl.md` |

### SEC-006 管理者の判定

- 管理者かどうかは、アクセストークンの中身ではなく、要求ごとに内部DB から読んだ利用者の「管理者の印」（`09-internal-db.md` の利用者の表の管理者の列）で決める。画面から送られた値は使わない。
- 停止中の利用者・いない利用者のアクセストークンは、認証の段階で 401 になる（`03-auth.md`）。管理者の判定に届かない。
- 管理者の領域に、ログイン済みで管理者でない利用者が来たら 403 / `ACCESS_DENIED`（`SEC-008`）。

**AC**

| 利用者 | 要求 | 期待 |
|---|---|---|
| 管理者 | `GET /api/admin/check` | 204、本文なし |
| 管理者でない有効な利用者 | `GET /api/admin/check` | 403、`ACCESS_DENIED` |
| 管理者でない有効な利用者 | `GET /api/admin` | 403、`ACCESS_DENIED` |
| 管理者 | `GET /api/admin/` | 404、`NOT_FOUND`（管理者の判定は通り、当たる口が無い） |
| 管理者でない有効な利用者 | `GET /api/Admin/check` | 404、`NOT_FOUND`（管理者の領域ではない。当たる口も無い） |
| アクセストークンの発行の後に管理者の印を外された利用者（トークンは有効期限内） | `GET /api/admin/check` | 403、`ACCESS_DENIED` |

### SEC-007 401 の形

- ログインが要る口に、有効なアクセストークンが無い要求は 401 / `AUTHENTICATION_REQUIRED`。トークンが無い・形が壊れている・署名や方式が合わない・期限切れ・利用者がいない・利用者が停止中、のどれでも同じ `code`（応答で理由を区別しない）。
- 本文は `ERR-001` の形。ログには理由の区分（`TOKEN_MISSING` など）だけを DEBUG で出し、トークンの値を出さない。
- ログイン・更新の失敗の 401（`AUTHENTICATION_FAILED`・`REFRESH_FAILED`）は `03-auth.md`。
- ログインしていない大きな本文の要求は、本文の大きさの確かめ（`SEC-014`）より先に 401 になる。

### SEC-008 403 の形

- 権限が足りない要求は 403 / `ACCESS_DENIED`。本文は `ERR-001` の形で、どの権限が足りないか・対象の情報を載せない。
- 次のどれでも同じ `code` を返す。
  - 管理者の領域への、管理者でない利用者の要求（`SEC-006`）。
  - 業務データの口で、作業ロールの権限が足りない要求（`07-business-data.md`）。
  - 利用者の管理の操作で、操作した人を確かめ直したら有効な管理者でなかった要求（`04-users.md`）。
- 403 のログは WARN で `code` だけを出し、メールアドレス・パス・トークンを出さない。
- 送り元の確かめの失敗は別の `code`（403 / `ORIGIN_NOT_ALLOWED`。`03-auth.md`）。

### SEC-009 正規化されていないパスの拒否

- 要求の URL のパスに次の書き方があるものは、どの道より先に断り、400 / `REQUEST_REJECTED` を `ERR-001` の形で返す。
  - `;`（パスの引数）、`//`、`/./`・`/../` などの正規化されていないもの。
  - このほか、パスの区切りをエンコードしたもの（`%2F` など）・バックスラッシュ・制御文字なども断る（下の参考のとおり断る場所が変わりうるため、状態コードが 400 であることだけを規範とする）。
- 応答にも `SEC-012` のヘッダーと `SEC-013` の `Cache-Control` を付ける。
- ログは WARN で `code` だけを出し、断ったパスを出さない。
- 監査に残さない（`SEC-026`）。

> 参考: 現行の実装は Spring Security の要求の検査（`StrictHttpFirewall`）を既定の設定のまま使っている。断る書き方の全体はその既定に従う。エンコードした区切りなどは、サーブレットコンテナ（Tomcat）が先に断る場合がある。

**AC**

| 要求 | 期待 |
|---|---|
| `GET /api/admin/..;/secret`（ログインなし） | 400、`REQUEST_REJECTED`（401・403 より先）、`type` は `…/api/problems/request-rejected` で終わる、`traceId` あり |
| `GET /api/admin/./check` | 400、`REQUEST_REJECTED` |
| `GET /api//admin/check` | 400、`REQUEST_REJECTED` |
| `GET /api/admin;x/check` | 400、`REQUEST_REJECTED` |
| `GET /api/admin/..;/secret` の応答のヘッダー | `Content-Security-Policy` に `frame-ancestors 'none'` を含む、`X-Content-Type-Options: nosniff`、`X-Frame-Options: DENY`、`Referrer-Policy: same-origin`、`Cache-Control: no-store`（1つだけ） |

---

## 5. セキュリティの共通の決まり

### SEC-010 状態を持たない認証と CSRF

- サーバーは要求の間で状態（HTTP のセッション）を持たない。セッションの Cookie（`JSESSIONID` など）を作らない。
- フォームのログイン・Basic 認証・サーバー側のログアウトの画面（Spring Security の既定のもの）を使わない。
- CSRF のトークンの仕組みは使わない。CSRF への守りは次で行う。
  - API の認証は `Authorization: Bearer` のヘッダーだけで行い、Cookie で認証しない（`SEC-002`）。
  - Cookie（リフレッシュトークン）を使う更新・ログアウトの要求は、`Origin` が配信元と一致することを確かめる（403 / `ORIGIN_NOT_ALLOWED`。`03-auth.md`）。
- 認証の前に元の要求を覚えておいて後で戻す仕組み（要求のキャッシュ）は使わない。

**AC**

- どの API の応答にも `Set-Cookie: JSESSIONID=…` が無い。
- Given ログインなし、When `GET /login`（Spring Security の既定のログイン画面の道）、Then 画面の入口（`index.html`）が返り、既定のログインのフォームは返らない。

### SEC-011 CORS

- 画面（SPA）と API は同じオリジンから配る（`01-platform.md`）。CORS の許可の設定は置かない。
- どの応答にも `Access-Control-Allow-Origin`・`Access-Control-Allow-Credentials` を付けない（ほかのオリジンからの要求をブラウザに許さない）。

**AC**: Given `Origin: https://other.example.com` の `OPTIONS /api/me/preferences`（`Access-Control-Request-Method: GET`）、Then 応答に `Access-Control-Allow-Origin` が無い。

### SEC-012 応答のヘッダー

すべての応答（画面のファイル・API・エラー応答・ヘルスチェック・`SEC-009` の拒否を含む）に次のヘッダーを付ける。

| ヘッダー | 値 |
|---|---|
| `Content-Security-Policy` | 設定 `mastersmith.security.content-security-policy` の値。既定は `default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; font-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'` |
| `X-Content-Type-Options` | `nosniff` |
| `X-Frame-Options` | `DENY` |
| `Referrer-Policy` | `same-origin` |

- `Strict-Transport-Security`（HSTS）は付けない（配備先が決まっていないため。配備先で TLS を終端する所が付ける。`01-platform.md`）。
- 画面は、埋め込みのスクリプト・埋め込みのスタイル・外部のオリジンの読み込みに頼らない（上の CSP で動く形にする。`08-ui.md`）。
- CSP の値の設定は環境変数の口を設けず、アプリの設定ファイルの既定の値を使う。

> 参考: 現行は Spring Security の既定のヘッダーの仕組みを使っているため、上の表のほかに Spring Security の既定のヘッダー（`X-XSS-Protection: 0` など）が付くことがある。規範としない。

**AC**

- `GET /`、`GET /api/appearance`、`GET /api/me/preferences`（未認証の 401）、`GET /actuator/health` のどの応答にも、上の4つのヘッダーが表の値である。
- どの応答にも `Strict-Transport-Security` が無い。

### SEC-013 キャッシュの指定（`Cache-Control`）

| 要求の道（コンテキストパスを除く） | `Cache-Control` |
|---|---|
| `/api` と `/api/` の下、`/actuator` と `/actuator/` の下 | `no-store` |
| `/assets/` の下（名前にハッシュの付いた画面のファイル） | `public, max-age=31536000, immutable` |
| それ以外（`index.html`・画面の URL・`/error` の転送の元の要求など） | `no-cache` |

- エラー応答（401・403・413・`SEC-009` の拒否・`/error` の転送）にも同じ規則で付け、値は1つだけにする（重ねて付けない）。
- `Pragma`・`Expires` など Spring Security の既定のキャッシュのヘッダーは付けない。

**AC**

| 要求 | `Cache-Control` |
|---|---|
| `GET /api/appearance` | `no-store` |
| `GET /api/me/preferences`（未認証の 401） | `no-store`（1つだけ） |
| `GET /` | `no-cache` |
| `GET /assets/{ビルドで作られたファイル}` | `public, max-age=31536000, immutable` |
| `GET /apis`（`/api` で始まるだけの画面の URL） | `no-cache` |

### SEC-014 要求の本文の大きさの上限

- 要求の本文の大きさに上限を設け、超えた要求は本文を処理せずに 413 で断る。
- 上限は既定の値と、道（メソッドとパスの完全一致）ごとの値がある。

| メソッド | 道 | 上限（バイト） | 超えたときの `code` | 設定 |
|---|---|---|---|---|
| （下の道以外のすべて） | | 1,048,576（1MB） | `PAYLOAD_TOO_LARGE` | `MASTERSMITH_WEB_MAX_REQUEST_BODY_SIZE`（既定 `1MB`） |
| POST | `/api/admin/dsl/preview` | 10,485,760（10MB） | `DSL_TOO_LARGE` | `MASTERSMITH_DSL_MAX_SUBMIT_SIZE`（既定 `10MB`） |
| POST | `/api/admin/role-transfer/check` | 5,242,880 | `PAYLOAD_TOO_LARGE` | 固定（環境変数の口なし） |
| POST | `/api/admin/role-transfer/apply` | 5,242,880 | `PAYLOAD_TOO_LARGE` | 固定 |
| POST | `/api/tables/definition`・`/api/tables/rows/search`・`/api/tables/rows/get`・`/api/tables/rows/delete`・`/api/tables/reference/rows` | 65,536 | `PAYLOAD_TOO_LARGE` | 固定 |
| POST・PATCH | `/api/tables/rows` | 4,194,304 | `PAYLOAD_TOO_LARGE` | 固定 |

- 判定の仕方:
  - `Content-Length` が上限を超えていれば、本文を読まずに 413。上限ちょうどは受け付ける。
  - `Content-Length` が無く分割の送り方（`Transfer-Encoding`）のときは、読んだ量を数え、上限を超えた時点で読むのをやめて 413。上限までの本文は後ろの処理へ渡す。
- 判定は、認証と認可の後に行う。ログインしていない要求は 401、管理者の領域に管理者でない利用者の要求は 403 になり、本文の大きさでは断らない（本文を読むのは、その道を使える人の要求だけ）。
- 断ったときのログは WARN で `code`・`status`・`contentLength`（分割の送り方では `-1`）・`maxBytes` を出し、本文の中身を出さない。
- 断ったことを機能に知らせられる（DSL の投入の 413 は `DSL_SUBMISSION_REJECTED` を監査に残す。`06-dsl.md`）。知らせの受け取りが失敗しても応答は変えない。
- 本文を読む前に断った応答でも、本文が 11 MiB（`server.tomcat.max-swallow-size: 11MB`）までなら読み捨ててから応答を返し、送り手に応答が届くようにする。

**AC**

| 要求 | 期待 |
|---|---|
| 管理者、`PUT /api/me/preferences`、本文 1,048,576 バイト | 413 にならない（本文の中身の判定へ進む） |
| 管理者、`PUT /api/me/preferences`、本文 1,048,577 バイト | 413、`PAYLOAD_TOO_LARGE` |
| ログインなし、`PUT /api/me/preferences`、本文 2,000,000 バイト | 401、`AUTHENTICATION_REQUIRED` |
| 管理者、`POST /api/admin/dsl/preview`、本文 10,485,761 バイト | 413、`DSL_TOO_LARGE` |
| 管理者でない利用者、`POST /api/admin/dsl/preview`、本文 10,485,761 バイト | 403、`ACCESS_DENIED` |
| 利用者、`POST /api/tables/rows/search`、本文 65,537 バイト | 413、`PAYLOAD_TOO_LARGE` |
| 利用者、`PATCH /api/tables/rows`、本文 4,194,304 バイト | 413 にならない |
| 利用者、`POST /api/tables/rows/search`、分割の送り方で合計 65,537 バイト | 413、`PAYLOAD_TOO_LARGE` |

### SEC-015 接続元 IP と転送元のヘッダー

- 接続元 IP は、要求の接続元のアドレス（TCP の相手）とする。
- 転送元のヘッダー（`X-Forwarded-For`・`X-Forwarded-Proto`・`X-Forwarded-Host`・`X-Forwarded-Port`）は、設定 `MASTERSMITH_WEB_TRUST_FORWARDED_HEADERS`（`mastersmith.web.trust-forwarded-headers`、既定 `false`）が `true` のときだけ使う。標準の `Forwarded` ヘッダーと `X-Forwarded-Prefix` は、`true` のときも使わない（読むヘッダーを `X-Forwarded-*` の1つの系統に決める）。
  - `true` のときは、すべての処理より先にこれらのヘッダーを要求に反映する（接続元 IP・スキーム・ホスト・ポート）。プロキシの内側からだけ受け付ける配備でだけ `true` にする。
  - `false` のときは、これらのヘッダーを無視する（接続元 IP にも `ERR-002` のベースURL にも使わない）。
- 接続元 IP は、監査の行（`SEC-020`）に記録する。認証の機能での使い方は `03-auth.md`。
- 起動時の出来事など要求の無い監査の行では、接続元 IP の代わりに決まった値 `system` を入れる（`SEC-020`）。

**AC**

| 設定 | 要求 | 監査の行の接続元 IP |
|---|---|---|
| `false` | 接続元 `192.0.2.10`、`X-Forwarded-For: 198.51.100.7` | `192.0.2.10` |
| `true` | 接続元 `192.0.2.10`（プロキシ）、`X-Forwarded-For: 198.51.100.7` | `198.51.100.7` |

### SEC-016 秘密と個人に関する値を出さない場所

次の値を、表の「出さない場所」に出さない。

| 値 | 出さない場所 |
|---|---|
| パスワード（平文・ハッシュ値とも）、アクセストークン、リフレッシュトークン、`Authorization` ヘッダー、トークンの署名鍵 | アプリのログ・監査・トレースの属性・外部への送り出し・エラー応答・API の成功の応答（ハッシュ値） |
| 招待のトークン（招待の URL に含まれる値を含む）とそのハッシュ値 | アプリのログ・監査・トレースの属性・エラー応答・API の応答 |
| 内部DB・対象DB の接続情報（パスワード・資格情報を含む JDBC の URL・接続先・利用者名）、SMTP の資格情報 | アプリのログ・監査・エラー応答・画面・API の応答・生成した DSL |
| メールアドレス | アプリのログ・エラー応答（監査には記録する。`SEC-020`）。例外は `SEC-019` の監査の書き込みの失敗の ERROR |
| 業務データの行の値（主キーの値を含む） | アプリのログ・トレースの属性・エラー応答（監査の `detail` の主キーは `07-business-data.md`） |
| ロックの判定の内部の値（失敗の回数など） | API の応答 |
| 例外の文・スタックトレース | エラー応答（`ERR-009`）。外部へ送るトレース（`SEC-018`） |

- ログに値を出す必要があるときは、値の有無・件数・長さ・ID だけを出す。
- メールの部品のデバッグの出力（`mail.debug`）を有効にしない。
- 要求の URL の問い合わせの部分（`?` 以降）を、トレースの属性と指標のタグに残さない（`SEC-018`）。

### SEC-017 呼び出しの追跡のログでの伏せ字

- アプリは、業務の各層（画面の入出力・業務処理・ドメイン・DB アクセス）のメソッドの呼び出しの入口・出口・例外を、そのクラスのロガーの TRACE で出せる（既定の INFO では出ない。設定は `01-platform.md`）。
- 引数と戻り値は、宣言の型で一律に伏せて出す。そのまま出すのはプリミティブ・その包む型・列挙・`null` だけで、ほかの型は `型の単純名[***]` にする（`toString` を呼ばない。`01-platform.md` の PLT-064）。TRACE を有効にしても `SEC-016` の値がアプリのログに出てはいけない。
- 要求と応答の本文・コントローラーの引数を文字列にして出す Spring のロガーは止める（`01-platform.md` の PLT-061）。依存のライブラリのロガーが DEBUG・TRACE で出す値はこの決まりの外とし、配備した環境では `root` を INFO 以上にする（PLT-061）。
- 認証の主体（ログイン中の利用者）は引数で渡さず、要求の文脈から読む（引数としてログに出さない）。
- 行の排他の失敗（待ちの上限切れ・行き詰まり）の例外は、追跡のログでも例外の文と原因の連なりを出さず、クラスの名前だけを出す（例外の文に排他されていた行の値が入りうるため）。
- フィルター・設定のクラス・設定値の型・起動のクラスは追跡しない。

**AC**

- Given `root` のロガーを TRACE にした、When 招待・ログイン・パスワードの変更・利用者の管理・業務データの作成を一通り行う、Then アプリのロガー（`cherry.mastersmith`）と PLT-061 で止めたロガーの出力に、使ったメールアドレス・パスワード・トークン・招待の URL・業務データの値の文字列が含まれない。
- Given 同じ、When 行の排他の待ちの上限切れが起きる、Then 追跡のログに例外の文が無く、例外のクラスの名前がある。

### SEC-018 外部へ送るトレース・ログの手当て

外部への送り出し（既定では無効。`01-platform.md`）を有効にしたときも、次を守る。

- トレースと指標: URL を値に持つ属性（`http.url`・`url.full`・`url.path`・`http.target`・`uri`）から問い合わせの部分（`?` 以降）を除き、問い合わせだけの属性（`url.query`・`http.query`）は取り除く。
- 外部へ送るトレース: 例外の記録は型の名前（`exception.type`）だけを残し、例外のメッセージとスタックトレースを除く。スパンの状態の説明も空にする。
- 外部へ送るログ: 属性 `email`・`enteredEmail`・`sourceIp`・`userAgent` の値を `[REDACTED]` に置き換える（キーは残す）。本文・時刻・重大度・トレースの情報はそのまま送る。標準出力のログはこの置き換えの対象外。

**AC**: Given 外部への送り出しを有効にした、When キー `email`・`enteredEmail`・`sourceIp`・`userAgent` を持つログが出る、Then 送られたログのその属性の値は `[REDACTED]`。When 問い合わせの付いた URL（`/api/x?q=1`）への要求を処理する、Then 送られたスパンの URL の属性に `?` が無く、`url.query` の属性が無い。

---

## 6. 監査の共通の形

### SEC-019 監査の記録の仕組み

- 監査の行は内部DB の監査の表（`09-internal-db.md`）に1件ずつ追記する。追記の後に値を変えない・消さない（アプリに更新と削除の口を持たない）。
- 監査は、アプリのログとは別の仕組みとする。監査の記録をログの出力で代えない。記録に成功したときは、同じ内容をアプリのログに出さない。
- 記録の時点:
  - 元の操作が内部DB のトランザクションの中で行われるときは、そのトランザクションが確定した後に記録する。元の操作が取り消された（巻き戻った）ときは記録しない。
  - 業務の拒否のうち、書き込みなしで確定する・巻き戻した後に別のトランザクションで確定するものは、その確定の後に記録する。
  - トランザクションの外の出来事（401・403 の拒否、今のパスワードの誤り、登録のリンクの拒否、業務データの操作、起動時の出来事）は、その場で同じスレッドで記録する。401・403 では応答を書く前に記録する。
- 記録は、元の操作とは別の新しいトランザクションで行う。
- 記録の失敗（行の組み立て・トランザクションの開始・書き込み・確定のどれの失敗も）は、元の操作の結果と応答を変えない。再試行しない。ERROR を1件出す。
  - ERROR のメッセージは固定の文（「監査イベントの記録に失敗しました」）で、記録しようとした項目をキーと値で載せ、例外のクラスの名前（`exceptionType`）とスタックトレースを付ける。
  - 業務データの操作の行では、`detail`・主キーの値・例外の原因を載せず、主キーのカラムの数・切り詰めの有無・例外のクラスの名前だけを載せる（`07-business-data.md`）。
  - 行の組み立て（出来事から監査の行を作ること）に失敗したときは、どの種類でも、監査の種類（`auditEventType`）と例外のクラスの名前（`exceptionType`）だけを載せ、出来事の値は載せない。スタックトレースを付けるかは上と同じ（業務データの操作では付けない）。出来事の側が作る時点で値を確かめるため、本番では起きない経路である（2巡目 段4、2026-12-16 の依頼者の決定で、記録しようとした項目を載せる形から変えた）。
- 記録に 200 ミリ秒を超えたときは WARN を1件出す（種類 `auditEventType` と時間 `elapsedMs` だけ）。

> 注（食い違い）: 現行の実装は、記録の失敗（行の組み立ての失敗を除く）の ERROR に、記録しようとした項目として入力されたメールアドレス（`enteredEmail`）・接続元 IP・User-Agent をそのまま載せる（記録の失われた行を後から追えるようにするため。外部への送り出しでは `SEC-018` で伏せる）。`project.md` の決まり「メールアドレスをアプリのログに含めない」と食い違うが、この仕様は実装を正として書く。クローンで伏せる形に変えるかは、依頼者の判断とする。

**AC**

- Given 監査の書き込みが失敗する状態、When ログインに成功する、Then ログインの応答は 200 のまま、ERROR が1件出る。
- Given 元の操作のトランザクションが巻き戻る、Then その操作の監査の行は無い。

### SEC-020 監査の行の項目

1件の行は次の項目を持つ。どの項目を埋めるかは種類ごとに決まる（`SEC-022`、詳しくは各機能の文書）。列の型・名前・制約は `09-internal-db.md`。

| 項目 | 必ず | 内容 | 上限・形 |
|---|---|---|---|
| 監査の ID | 必ず | 追記の順の番号（内部DB が振る） | |
| 日時 | 必ず | 出来事が起きた時点（UTC の時計から得た時点。タイムゾーンに依存しない） | |
| 種類 | 必ず | `SEC-022` の値 | 32 文字まで |
| 結果 | 必ず | `SEC-023` の値 | 16 文字まで |
| 入力されたメールアドレス | | ログインで入力された値（前後の空白を除き小文字にそろえた値）、または管理者の領域の 403 で特定できた利用者のメールアドレス | 254 コードポイントで切る |
| 失敗の理由 | | 結果が `FAILURE`・`UNKNOWN` のときの理由（`SEC-024`）。成功では空 | 32 文字まで |
| 接続元 IP | 必ず | 要求の接続元（`SEC-015`）。要求の無い起動時の出来事は `system` | 45 文字まで |
| User-Agent | | 要求の `User-Agent` | 512 文字で切る |
| 要求のパス | | 管理者の領域の拒否と業務データの操作だけ。問い合わせの部分を除いたパス | 512 コードポイントで切る |
| トレースID | | 要求のトレースID（`ERR-006` と同じ値） | 64 文字まで |
| 操作した人 | | 操作した利用者の ID | |
| 対象の利用者・招待・ロール・グループ | | 操作の対象の ID（いない ID が指定されたときは、その ID のまま） | |
| DSL の識別・出どころ・受け付けなかった理由の種類 | | DSL の操作だけ（`06-dsl.md`）。受け付けなかった理由の種類の列は、初期管理者の救済で当たった条件にも使う（`04-users.md`） | 識別 64 文字・出どころ 16 文字・理由の種類 32 文字まで |
| `detail` | | 決めた型の JSON（ロール・グループ・権限の受け渡し・業務データの主キー） | 16,384 文字（UTF-16 の単位）まで。超える値は切り詰めず、作る側が要約にする |
| 対象のスキーマ・テーブル・作業ロール | | 業務データの操作だけ（`07-business-data.md`） | スキーマ・テーブル 255 文字まで |

- 「切る」項目（メールアドレス・User-Agent・要求のパス）は、攻撃者が長さを決められる値である。上限を超える分だけを捨て、前後の空白の除去・制御文字の置き換えなど、ほかの加工はしない。コードポイントで数える項目は、サロゲートペアを分けない位置で切る。

> 注: 現行の実装は User-Agent を、送り手の情報を作る所で 512 文字（UTF-16 の単位）で切り、監査の行を作る所でさらに 512 コードポイントで切る。そのため、512 文字目の境界でサロゲートペアが分かれることがある。クローンでは 512 コードポイントで切ってよい。

**AC**

| 入力 | 記録 |
|---|---|
| ログインのメールアドレスに 300 文字の値 | 先頭の 254 コードポイント |
| User-Agent に 600 文字（ASCII） | 先頭の 512 文字 |
| 管理者の領域の 403 の要求 `/api/admin/users?q=x` | 要求のパスは `/api/admin/users` |
| 起動時に初期管理者を作った | 接続元 IP は `system`、操作した人・User-Agent・トレースID は空 |

### SEC-021 監査に記録しない値

- パスワード（平文・ハッシュ値）・アクセストークン・リフレッシュトークン・招待のトークン・`Authorization` ヘッダーの値を、どの項目にも記録しない。
- DSL の本文・対象DB の接続先を記録しない（DSL は識別の値だけ）。
- 氏名・検索の文字・失敗の回数を記録しない。
- 業務データの値は、`detail` の主キーだけを記録し、ほかのカラムの値を記録しない（`07-business-data.md`）。

### SEC-022 監査の種類（38 件）

「結果」の列: S＝`SUCCESS` だけ、F＝`FAILURE` だけ、S/F＝成功と失敗を同じ種類で記録し結果で分ける、S/F/U＝さらに `UNKNOWN` がある。

| 種類 | 結果 | いつ記録するか | 主な項目 | 詳しい決まり |
|---|---|---|---|---|
| `LOGIN_SUCCEEDED` | S | ログインに成功した | メールアドレス | `03-auth.md` |
| `LOGIN_FAILED` | F | ログインに失敗した | メールアドレス・失敗の理由 | `03-auth.md` |
| `LOGGED_OUT` | S | ログアウトした | メールアドレス | `03-auth.md` |
| `ACCESS_DENIED` | F | 管理者の領域への要求を拒否した（401・403） | メールアドレス（403 のみ）・失敗の理由・要求のパス | `SEC-025` |
| `DSL_GENERATED` | S | スキーマの読み込みで既定の DSL をプレビューに置いた | 操作した人・DSL の項目 | `06-dsl.md` |
| `DSL_SUBMITTED` | S | DSL を投入した（アップロード・貼り付け・履歴からの戻し） | 操作した人・DSL の項目 | `06-dsl.md` |
| `DSL_SUBMISSION_REJECTED` | F | DSL の投入を受け付けなかった（検証の誤り・大きさの上限など） | 操作した人・DSL の項目・受け付けなかった理由の種類 | `06-dsl.md` |
| `DSL_APPLIED` | S | DSL を適用した | 操作した人・DSL の項目 | `06-dsl.md` |
| `DSL_PREVIEW_DISCARDED` | S | DSL のプレビューを破棄した | 操作した人 | `06-dsl.md` |
| `PASSWORD_CHANGED` | S/F | 自分のパスワードを変えた・今のパスワードの誤りで断った | 操作した人と対象の利用者（どちらも本人）・失敗の理由 | `04-users.md` |
| `INVITATION_ISSUED` | S | 招待した | 操作した人・対象の招待 | `04-users.md` |
| `INVITATION_RESENT` | S | 招待を送り直した | 操作した人・対象の招待 | `04-users.md` |
| `INVITATION_CANCELLED` | S | 招待を取り消した | 操作した人・対象の招待 | `04-users.md` |
| `REGISTRATION_COMPLETED` | S | 招待から登録を完了した | 対象の招待・対象の利用者（作った利用者） | `04-users.md` |
| `REGISTRATION_FAILED` | F | 登録の完了の要求で、招待のリンクを拒否した（リンクの確かめの失敗・入力の誤りは記録しない） | 対象の招待（見つかったとき）・失敗の理由 | `04-users.md` |
| `USER_ADMIN_GRANTED` | S/F | 管理者の印を付けた | 操作した人・対象の利用者・失敗の理由 | `04-users.md` |
| `USER_ADMIN_REVOKED` | S/F | 管理者の印を外した | 同上 | `04-users.md` |
| `USER_SUSPENDED` | S/F | 利用を止めた | 同上 | `04-users.md` |
| `USER_RESUMED` | S/F | 停止を解いた | 同上 | `04-users.md` |
| `LOGIN_FAILURES_RESET` | S/F | ログインの失敗の回数を戻した（ロックの解除） | 同上 | `04-users.md` |
| `INITIAL_ADMIN_CREATED` | S | 起動時に初期管理者を作った | 対象の利用者・接続元 IP は `system` | `04-users.md` |
| `INITIAL_ADMIN_RESCUED` | S | 起動時に初期管理者を救済した | 対象の利用者・当たった条件（受け付けなかった理由の種類の列）・接続元 IP は `system` | `04-users.md` |
| `GROUP_CREATED` | S/F | グループを作った | 操作した人・対象のグループ・`detail`・失敗の理由 | `05-roles.md` |
| `GROUP_RENAMED` | S/F | グループの名前を変えた | 同上 | `05-roles.md` |
| `GROUP_DELETED` | S/F | グループを消した | 同上 | `05-roles.md` |
| `GROUP_MEMBER_ADDED` | S/F | グループにメンバーを足した | 同上・対象の利用者 | `05-roles.md` |
| `GROUP_MEMBER_REMOVED` | S/F | グループからメンバーを外した | 同上・対象の利用者 | `05-roles.md` |
| `ROLE_CREATED` | S/F | ロールを作った | 操作した人・対象のロール・`detail`・失敗の理由 | `05-roles.md` |
| `ROLE_RENAMED` | S/F | ロールの名前を変えた | 同上 | `05-roles.md` |
| `ROLE_DELETED` | S/F | ロールを消した | 同上 | `05-roles.md` |
| `ROLE_PERMISSION_CHANGED` | S/F | ロールの権限の設定を変えた（保存と、今の DSL に無い設定を消す操作） | 同上 | `05-roles.md` |
| `ROLE_ASSIGNED` | S/F | 利用者・グループにロールを割り当てた | 同上・対象の利用者かグループ | `05-roles.md` |
| `ROLE_UNASSIGNED` | S/F | 利用者・グループからロールの割り当てを外した | 同上・対象の利用者かグループ | `05-roles.md` |
| `WORK_ROLE_SWITCHED` | S/F | 自分の作業ロールを切り替えた（何も変えない切り替えは記録しない） | 操作した人・対象のロール・失敗の理由 | `05-roles.md` |
| `ROLE_TRANSFER_APPLIED` | S/F | 権限の YAML を適用した（1回の適用を1行。確かめと書き出しは記録しない） | 操作した人・`detail`（ロールごとの要約）・失敗の理由 | `05-roles.md` |
| `BUSINESS_ROW_CREATED` | S/F/U | 業務データの行を作った | 操作した人・要求のパス・対象のスキーマ・テーブル・作業ロール・`detail`（主キー）・失敗の理由 | `07-business-data.md` |
| `BUSINESS_ROW_UPDATED` | S/F/U | 業務データの行を更新した | 同上 | `07-business-data.md` |
| `BUSINESS_ROW_DELETED` | S/F/U | 業務データの行を削除した | 同上 | `07-business-data.md` |

- 種類の値は表のとおりの英大文字の文字列で記録する。値の名前と意味は変えない。

### SEC-023 監査の結果（3 件）

| 結果 | 意味 |
|---|---|
| `SUCCESS` | 成功 |
| `FAILURE` | 失敗（拒否した・断った） |
| `UNKNOWN` | 確定したか分からない（業務データの書き込みの確定の段の時間切れ。`07-business-data.md`） |

### SEC-024 失敗の理由（37 件）

| 失敗の理由 | 意味 | 使う種類 |
|---|---|---|
| `USER_NOT_FOUND` | 利用者がいない（ログインのメールアドレスの利用者・アクセストークンの利用者・操作の対象の利用者） | `LOGIN_FAILED`・`ACCESS_DENIED`・利用者の管理・グループ・ロールの種類 |
| `PASSWORD_MISMATCH` | パスワードの誤り | `LOGIN_FAILED` |
| `ACCOUNT_LOCKED` | ロック中 | `LOGIN_FAILED` |
| `ACCOUNT_SUSPENDED` | 利用停止中のログイン | `LOGIN_FAILED` |
| `NOT_ADMIN` | 管理者でない利用者の要求（403）・操作した人の確かめ直しで有効な管理者でなかった | `ACCESS_DENIED`・利用者の管理の種類 |
| `TOKEN_MISSING` | アクセストークンが無い（401） | `ACCESS_DENIED` |
| `TOKEN_MALFORMED` | アクセストークンの形式の誤り（401） | `ACCESS_DENIED` |
| `TOKEN_INVALID` | アクセストークンの署名・方式の不一致（401） | `ACCESS_DENIED` |
| `CURRENT_PASSWORD_MISMATCH` | パスワードの変更の今のパスワードの誤り | `PASSWORD_CHANGED` |
| `INVITATION_EXPIRED` | 招待の期限切れ・置き換え済み | `REGISTRATION_FAILED` |
| `INVITATION_ALREADY_USED` | 登録を完了した招待の再使用 | `REGISTRATION_FAILED` |
| `INVITATION_CANCELLED` | 取り消した招待 | `REGISTRATION_FAILED` |
| `INVITATION_NOT_FOUND` | 見つからない招待 | `REGISTRATION_FAILED` |
| `EMAIL_ALREADY_REGISTERED` | 登録の完了の時点で同じメールアドレスの利用者がいる | `REGISTRATION_FAILED` |
| `SELF_OPERATION` | 管理の操作の対象が操作した人自身 | 利用者の管理の種類 |
| `TARGET_SUSPENDED` | 管理の操作の対象が停止中 | 利用者の管理の種類 |
| `NO_CHANGE` | 変えるものが無い | 利用者の管理・グループ・ロールの種類 |
| `LAST_ACTIVE_ADMIN` | 有効な管理者が 0 人になる | 利用者の管理の種類 |
| `GROUP_NOT_FOUND` | 対象のグループがいない | グループ・ロールの割り当ての種類 |
| `GROUP_NAME_DUPLICATE` | グループの名前が重なる（大文字と小文字を区別しない） | グループの種類 |
| `GROUP_IN_USE` | メンバーかロールの割り当てが残るグループの削除 | `GROUP_DELETED` |
| `ROLE_NOT_FOUND` | 対象のロールがいない | ロールの種類 |
| `ROLE_NAME_DUPLICATE` | ロールの名前が重なる（大文字と小文字を区別しない） | ロールの種類 |
| `ROLE_IN_USE` | 割り当てが残るロールの削除 | `ROLE_DELETED` |
| `PERMISSION_TARGET_NOT_IN_DSL` | 今の DSL に無い対象への権限の設定 | `ROLE_PERMISSION_CHANGED` |
| `DSL_NOT_APPLIED` | 適用済みの DSL が無いときの権限の保存 | `ROLE_PERMISSION_CHANGED` |
| `ROLE_NOT_ASSIGNED` | 割り当ての外・存在しないロールへの作業ロールの切り替え | `WORK_ROLE_SWITCHED` |
| `ROLE_TRANSFER_STALE` | 権限の YAML の適用で、確かめの後に状態が変わった | `ROLE_TRANSFER_APPLIED` |
| `BUSINESS_ROW_OP_NOT_ALLOWED` | 主キーとビューの決まりで行えない操作 | 業務データの種類 |
| `BUSINESS_ROW_NOT_FOUND` | 当たった行が 0 | 業務データの種類 |
| `BUSINESS_ROW_NOT_UNIQUE` | 当たった行が 2 以上 | 業務データの種類 |
| `BUSINESS_DUPLICATE_VALUE` | 同じ値の行がある | 業務データの種類 |
| `BUSINESS_REFERENCE_NOT_FOUND` | 参照先に無い値 | 業務データの種類 |
| `BUSINESS_SAVE_REJECTED` | 対象DB が保存を拒んだ・違反の確かめの失敗 | 業務データの種類 |
| `BUSINESS_TARGET_DB_UNAVAILABLE` | 対象DB に接続できない・保存されていない対象DB の失敗 | 業務データの種類 |
| `BUSINESS_TARGET_DB_TIMEOUT` | 確定の段の時間切れ（結果は `UNKNOWN`） | 業務データの種類 |
| `BUSINESS_TARGET_DB_MISMATCH` | 表・カラムが対象DB に無い | 業務データの種類 |

- どの操作のどの失敗でどの理由を記録するか（または記録しないか）は「使う種類」の機能の文書に書く。
- 監査の失敗の理由の値は、応答の `code` と同じ名前でないものがある（例: 応答 `BUSINESS_ROW_OPERATION_NOT_ALLOWED` に対して理由 `BUSINESS_ROW_OP_NOT_ALLOWED`。列の長さ 32 文字に収めるため）。

### SEC-025 管理者の領域の拒否の監査（`ACCESS_DENIED`）

- 管理者の領域（`SEC-005`）への要求を 401・403 で断ったとき、種類 `ACCESS_DENIED`・結果 `FAILURE` の行を1件記録する。

| 断った理由 | 状態 | 記録 | 失敗の理由 | メールアドレス |
|---|---|---|---|---|
| ログイン済みで管理者でない | 403 | する | `NOT_ADMIN` | その利用者のメールアドレス |
| アクセストークンが無い | 401 | する | `TOKEN_MISSING` | 空 |
| アクセストークンの形式の誤り | 401 | する | `TOKEN_MALFORMED` | 空 |
| アクセストークンの署名・方式の不一致 | 401 | する | `TOKEN_INVALID` | 空 |
| アクセストークンの利用者が内部DB にいない | 401 | する | `USER_NOT_FOUND` | 空 |
| アクセストークンの期限切れ | 401 | しない（通常の利用で起きるため） | | |
| 利用者が停止中 | 401 | しない | | |

- 要求のパスは、コンテキストパスを除き、問い合わせの部分を除いたパスを 512 コードポイントで切って記録する。
- 記録の失敗は応答（401・403）を変えない。

**AC**

| 要求 | 応答 | 監査の行 |
|---|---|---|
| 管理者でない利用者、`GET /api/admin/users?q=a` | 403 `ACCESS_DENIED` | 1件: `ACCESS_DENIED`・`FAILURE`・`NOT_ADMIN`・その利用者のメールアドレス・要求のパス `/api/admin/users` |
| トークンなし、`GET /api/admin/check` | 401 | 1件: `TOKEN_MISSING`・メールアドレスは空 |
| `Authorization: Bearer abc`、`GET /api/admin/check` | 401 | 1件: `TOKEN_MALFORMED` |
| 期限切れのトークン、`GET /api/admin/check` | 401 | 0件 |
| トークンなし、`GET /api/me/preferences` | 401 | 0件（管理者の領域の外） |

### SEC-026 監査に記録しない拒否

次の拒否は監査の行を作らない（ログだけ）。

- 管理者の領域の外の 401・403（例: `/api/me/**`・`/api/tables/**` の 401）。
- 業務データの口の 403（作業ロールの権限の不足）と、業務データの 400・定義の変更・設定が無い・DSL とテーブルの 404（`07-business-data.md`）。
- 正規化されていないパスの拒否（400 / `REQUEST_REJECTED`。`SEC-009`）。
- 本文の大きさの上限の 413（DSL の投入の 413 を除く。`06-dsl.md`）。
- 入力の誤り（400 / `VALIDATION_FAILED`・`MALFORMED_REQUEST`）と、フレームワークの既定のエラー（404・405・406・415・500）。ただし機能の文書が記録すると決めた失敗（例: 業務データの 409）は除く。
- 送り元の確かめの失敗（403 / `ORIGIN_NOT_ALLOWED`）・トークンの更新の失敗の扱いは `03-auth.md` に従う。

**AC**: Given 作業ロールで読めないテーブル、When `POST /api/tables/rows/search`、Then 403 `ACCESS_DENIED`、監査の行は増えない。
