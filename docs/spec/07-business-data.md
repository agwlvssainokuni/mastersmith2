# 07 業務データ（ID の頭 `BIZ`）

利用者の業務データの DB（対象DB）への接続と、適用中の DSL にあるテーブルの定義・一覧と検索・詳細・作成・更新・削除、他テーブル参照（`REFERENCE`・`LOOKUP`）、値の変換、日時とタイムゾーンの決まりを書きます。

- 規範は「振る舞いと外から見える口」（API の道・本文・応答・状態コード・`code`・監査の項目・設定の名前と既定値・SQL の意味）です。現行のクラスの名前は「参考」として書くことがありますが、規範ではありません。
- 書き方の約束（ID・受け入れの基準 `AC`・パスの書き方）は `README.md` に従います。

## 0. 範囲と用語

### 0.1 担当の外（参照するだけ）

| 内容 | 文書 |
|---|---|
| 全体の構成・設定の一覧・起動・ヘルスチェック・ログと監視 | `01-platform.md` |
| エラー応答の共通の形（Problem Details）・共通の `code`（`ACCESS_DENIED`・`VALIDATION_FAILED`・`PAYLOAD_TOO_LARGE`・`AUTHENTICATION_REQUIRED`）・API のアクセスの水準・監査の共通の形 | `02-errors-security.md` |
| 主権限（`NONE`・`READ`・`FULL`）・補助権限（`CREATE`・`DELETE`）・作業ロール・権限の写しの決め方 | `05-roles.md` |
| DSL の書式（`dbType`・`formPart`・`list`・`detail`・`search`・`options`・`validations`・`primaryKey`・`foreignKeys`・`view`）と DSL の識別（`dslHash`） | `06-dsl.md` |
| 一覧・詳細・作成・更新の画面の構成と見た目、文言 | `08-ui.md` |
| 内部DB の監査の表（列の型と長さ） | `09-internal-db.md` |
| 表示のタイムゾーンの保存（利用者の設定） | `04-users.md` |

### 0.2 用語

| 用語 | 意味 |
|---|---|
| 対象DB | 利用者の業務データの DB。MySQL・MariaDB・PostgreSQL のどれか1つ。アプリは表を作らない |
| 読み取りの接続 | 対象DB の読み取り専用の接続（読み取りのアカウント）。DSL の生成・照合（`06-dsl.md`）と業務データの読み取りが共有する |
| 書き込みの接続 | 業務データの作成・更新・削除だけに使う、読み取りとは別のアカウントの接続 |
| 受け渡しの型（`valueType`） | API で値を受け渡すときの型。`STRING`・`INTEGER`・`BIG_INTEGER`・`DECIMAL`・`BOOLEAN`・`DATE`・`DATETIME`・`DATETIME_TZ`・`TIME`・`TIME_TZ`・`BINARY`・`OTHER` の12個（8節） |
| 定義の識別（`definitionId`） | `{"dslHash": 文字, "workRoleId": 整数か null}`。適用中の DSL の識別（16 進数の小文字 64 文字）と作業ロールの ID の組で、画面が古い定義を使っていないかを見分ける |
| 読めるカラム | 実効の主権限が `READ` か `FULL` のカラム。主権限が `NONE` のカラムと DSL に無い名前は、どの API でも「無いもの」として同じに扱う |
| 文字数 | Unicode のコードポイントの数（サロゲートペアは1文字） |

## 1. 対象DB の接続

### BIZ-001 接続の設定は環境変数だけから受け取る

対象DB の接続先と資格情報は、次の設定（環境変数）だけから受け取ります。画面・API・DSL から接続先・ユーザー名・パスワード・JDBC の URL を受け取る口を持ちません（`project.md` の Forbidden）。

| 環境変数 | 設定の名前（`mastersmith.target-db.` の後） | 既定 | 意味 |
|---|---|---|---|
| `MASTERSMITH_TARGET_DB_TYPE` | `type` | 空 | `mysql`・`mariadb`・`postgresql`（前後の空白を除き、大文字と小文字を区別しない） |
| `MASTERSMITH_TARGET_DB_HOST` | `host` | 空 | 接続先のホスト名 |
| `MASTERSMITH_TARGET_DB_PORT` | `port` | 空 | 接続先の番号（1〜65535） |
| `MASTERSMITH_TARGET_DB_DATABASE` | `database` | 空 | 接続する DB の名前 |
| `MASTERSMITH_TARGET_DB_SCHEMA` | `schema` | 空 | 読み取るスキーマ（MySQL・MariaDB では DB の名前と同じ） |
| `MASTERSMITH_TARGET_DB_USERNAME` | `username` | 空 | 読み取りのアカウント |
| `MASTERSMITH_TARGET_DB_PASSWORD` | `password` | 空 | 読み取りのパスワード（秘密） |
| `MASTERSMITH_TARGET_DB_CONNECT_TIMEOUT` | `connect-timeout` | `3s` | 接続を借りる待ちの上限（読み取り・書き込みで共用） |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_GENERATE` | `query-timeout.generate` | `20s` | 文1回の待ち（DSL の生成。`06-dsl.md`） |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_COMPARE` | `query-timeout.compare` | `5s` | 文1回の待ち（DSL の照合。`06-dsl.md`） |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_LIST` | `query-timeout.list` | `5s` | 文1回の待ち（一覧の件数とページのそれぞれ） |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_DETAIL` | `query-timeout.detail` | `5s` | 文1回の待ち（詳細） |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_REFERENCE` | `query-timeout.reference` | `5s` | 文1回の待ち（参照先の選択肢・検索・ラベル・保存前の確かめ） |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_WRITE` | `query-timeout.write` | `5s` | 文1回の待ち（書き込みの事前の問い合わせ・書き込みの文・違反の後の確かめ） |
| `MASTERSMITH_TARGET_DB_REFERENCE_READ_TOTAL` | `reference-read-total` | `10s` | 参照先を読む全体の締め切り（定義の取得・保存前の確かめ。9節） |
| `MASTERSMITH_TARGET_DB_POOL_MAXIMUM_SIZE` | `pool.maximum-size` | `10` | 読み取りの接続の数の上限 |
| `MASTERSMITH_TARGET_DB_POOL_IDLE_TIMEOUT` | `pool.idle-timeout` | `60s` | 使っていない接続を閉じるまでの時間（書き込みと共用） |
| `MASTERSMITH_TARGET_DB_WRITE_USERNAME` | `write.username` | 空 | 書き込みのアカウント |
| `MASTERSMITH_TARGET_DB_WRITE_PASSWORD` | `write.password` | 空 | 書き込みのパスワード（秘密） |
| `MASTERSMITH_TARGET_DB_WRITE_POOL_MAXIMUM_SIZE` | `write.pool.maximum-size` | `5` | 書き込みの接続の数の上限 |

- 環境変数の値が空の項目は、既定のある項目では既定値として扱います。
- 時間の値は Spring Boot の期間の書き方（`3s`・`500ms` など）で受けます。

### BIZ-002 読み取りの設定の点検（起動時に1回）

起動時に1回だけ設定を点検し、「使わない」「欠け・不正があるため使わない」「使える」のどれかに決めます。動いている間は変わりません（直したら再起動）。どの場合も起動は続けます。

1. `type`・`host`・`port`・`database`・`schema`・`username`・`password` の7つがすべて空（空白だけを含む）なら「使わない」。WARN を出しません。
2. 1つでも値があれば、次をすべて確かめ、外れた項目の名前（例 `mastersmith.target-db.schema`）だけを並べた WARN を1件出して「使わない」にします。値はログに出しません。

| 項目 | 受け付ける値 |
|---|---|
| `type` | `mysql`・`mariadb`・`postgresql`（大文字と小文字を区別しない） |
| `host` | 正規表現 `[A-Za-z0-9._-]+` か `\[[0-9A-Fa-f:.]+\]`（IPv6）の全体一致。URL で意味を持つ記号を受け付けない |
| `port` | 1〜5 桁の数字で、1〜65535 |
| `database` | 空でなく、`/ ? & ; # @ = : \ ' "`・空白・制御文字を含まない |
| `schema`・`username`・`password` | 空白だけでない |
| `connect-timeout` | 250 ミリ秒以上 |
| `query-timeout.generate`・`compare`・`list`・`detail`・`reference` | 1 秒以上（秒に切り捨てた値で判定） |
| `reference-read-total` | 1 秒以上 |
| `pool.maximum-size` | 1 以上 |
| `pool.idle-timeout` | 10 秒以上 |

**AC（BIZ-002）**

| 設定 | 結果 |
|---|---|
| 7つがすべて空 | 対象DB を使わない。WARN なし。起動する |
| `type=postgresql`、ほかの6つも正しい、待ちは既定 | 使える |
| `type=POSTGRESQL`（大文字） | 使える |
| `type=oracle` | 使わない。WARN の項目に `mastersmith.target-db.type` |
| `port=0`・`port=65536`・`port=abc` | 使わない。WARN の項目に `mastersmith.target-db.port` |
| `port=65535` | 使える |
| `host=db.example.com:5432` | 使わない（`:` を受け付けない） |
| `database=app?user=x` | 使わない |
| `connect-timeout=249ms` | 使わない。`connect-timeout=250ms` は使える |
| `query-timeout.list=999ms` | 使わない（1 秒未満） |
| `pool.idle-timeout=9s` | 使わない。`10s` は使える |
| 使わないとき | WARN の本文と項目に、ホスト・ユーザー名・パスワードの値が出ない |

### BIZ-003 書き込みの設定の点検（起動時に1回）

書き込みの設定は、読み取りの点検の結果と合わせて起動時に1回だけ点検します。

| 条件 | 結果 | WARN |
|---|---|---|
| `write.username` と `write.password` がどちらも空 | 書き込みを使わない | 出さない |
| 読み取りが「使える」でない | 書き込みを使わない | 出さない（読み取りの点検が出す） |
| 片方だけ空、`query-timeout.write` が 1 秒未満、`write.pool.maximum-size` が 1 未満 | 書き込みを使わない（読み取りは動く） | 外れた項目の名前だけを1件 |
| 上のどれでもない | 書き込みを使う | 出さない |

- 書き込みの接続先（種類・ホスト・番号・DB の名前）は読み取りの設定をそのまま使い、資格情報とプールだけを書き込みのものにします。
- 書き込みを使わないとき、書き込みの API は 409 `BUSINESS_WRITE_NOT_CONFIGURED` を返し（BIZ-041 の ⑧）、定義の応答の `writeConfigured` は `false` です。

### BIZ-004 接続とプールの作り方

| 決まり | 読み取りの接続 | 書き込みの接続 |
|---|---|---|
| JDBC の URL | `jdbc:<mysql｜mariadb｜postgresql>://<host>:<port>/<database>`。資格情報を URL に入れず、ユーザー名・パスワードの項目で渡す | 同じ URL |
| 読み取り専用 | する | しない |
| 起動時の接続 | しない（初めて借りるときに始める） | しない |
| 待機させる最小の接続の数 | 0 | 0 |
| 接続の数の上限 | `pool.maximum-size`（既定 10） | `write.pool.maximum-size`（既定 5） |
| 借りる待ち・接続の確かめの待ち | `connect-timeout` | `connect-timeout` |
| 使っていない接続を閉じる時間 | `pool.idle-timeout` | `pool.idle-timeout` |
| 接続を作るときに1回だけ流す文 | MySQL・MariaDB `SET time_zone = '+00:00'`、PostgreSQL `SET TIME ZONE 'UTC'` | MySQL・MariaDB `SET time_zone = '+00:00', sql_mode = CONCAT_WS(',', NULLIF(@@sql_mode, ''), 'STRICT_ALL_TABLES')`、PostgreSQL `SET TIME ZONE 'UTC'` |
| ドライバーの接続の待ち | `connect-timeout` + 2 秒 | 同じ |
| ドライバーの通信の待ち | 生成・照合・一覧・詳細・参照先の上限の最大 + 5 秒（既定 25 秒）。さらに貸すたびに、その目的の上限 + 5 秒に付け直す | `query-timeout.write` + 5 秒（既定 10 秒） |
| 手元のファイルを送る機能 | 無効（MySQL `allowLoadLocalInfile=false`・`allowUrlInLocalInfile=false`、MariaDB `allowLocalInfile=false`） | 同じ |
| 更新・削除の件数の数え方 | — | 一致した行の数（MySQL・MariaDB `useAffectedRows=false`） |
| トランザクション | 開かない | 要求1件で1つ、分離の水準は READ COMMITTED |

- 時間切れ・通信の断絶で失敗した接続は、プールへ戻さずに捨てます（次の要求が壊れた接続を借りないため）。
- 初期化の文が失敗した接続は借りられず、借りる失敗と同じ扱い（503 `BUSINESS_TARGET_DB_UNAVAILABLE`）です。
- 内部DB の接続・トランザクション（Flyway・JPA・ヘルスチェック）は対象DB の接続を使いません。ヘルスチェックは対象DB の状態を含みません（`01-platform.md`）。

### BIZ-005 1要求で使う接続の数

- 業務データの API の1要求は、対象DB の接続を同時に1本までしか持ちません。一覧の件数とページは同じ1本で読みます。
- 作成・更新は、保存前の参照の確かめ（BIZ-075）が要るときだけ読み取りの接続を1回借りて返し、その後で書き込みの接続を1回借ります。
- 対象DB の接続を借りている間は、内部DB の接続を持ちません（権限の写しは借りる前に取り終え、監査の行は対象DB の接続を返した後に書きます）。

**AC（BIZ-005）**: 一覧の要求1件の間に、対象DB の読み取りのプールから借りた接続は1本、同時に持った内部DB の接続は 0 本。作成の要求1件（参照のカラムあり）で、読み取りのプールから1本・書き込みのプールから1本を順に借り、同時に2本を持たない。

### BIZ-006 アカウントの権限

- 読み取りのアカウントには、読み取りの権限だけを与えることを勧めます（MySQL・MariaDB `GRANT SELECT, SHOW VIEW ON <DB>.*`、PostgreSQL `GRANT USAGE ON SCHEMA` と `GRANT SELECT ON ALL TABLES IN SCHEMA`）。
- 書き込みのアカウントには、DSL の対象のスキーマの行の操作（`SELECT`・`INSERT`・`UPDATE`・`DELETE`。PostgreSQL は自動の採番の sequence の `USAGE` も）だけを与え、DDL（表・索引・ビュー・スキーマの作成・削除・変更、`TRUNCATE`）・一時の表・`LOCK TABLES` の権限を与えません（`project.md` の Mandated）。
- アプリはアカウントの権限を調べません。アプリが発行する文は、読み取りの接続では `SELECT` だけ、書き込みの接続では `SELECT`・`INSERT`・`UPDATE`・`DELETE` だけです（BIZ-016）。

### BIZ-007 接続情報を外へ出さない

- 接続先（ホスト・番号・DB の名前）・ユーザー名・パスワード・JDBC の URL を、API の応答・画面・生成した DSL・プレビューの応答・アプリのログ・監査・トレースの属性・エラー応答に含めません。
- 設定の値はアプリのログに出しません。メソッドの呼び出しの追跡（TRACE）は、設定の型を含めて引数と戻り値を一律に伏せます（`01-platform.md` の PLT-064）。
- 3つのドライバーのログ（`org.mariadb.jdbc`・`org.postgresql`・`com.mysql.cj`）は止めます（`OFF`）。ドライバーのログは接続先・ユーザー名・例外の文言を含むことがあるためです。

**AC（BIZ-007）**: 認証に失敗する資格情報を設定して一覧の API を呼ぶと 503 `BUSINESS_TARGET_DB_UNAVAILABLE`。その応答の本文とアプリのログ（TRACE を有効にしても）に、設定したホスト名・ユーザー名・パスワードの文字が1つも出ない。

## 2. 業務データの API の共通の決まり

### BIZ-008 道の一覧

| メソッドと道 | すること | 成功 | 本文の上限 |
|---|---|---|---|
| `POST /api/tables/definition` | テーブルの定義（3節） | 200 | 65,536 バイト |
| `POST /api/tables/rows/search` | 一覧と検索（4節） | 200 | 65,536 バイト |
| `POST /api/tables/rows/get` | 1行の詳細（5節） | 200 | 65,536 バイト |
| `POST /api/tables/rows` | 作成（7節） | 201 | 4,194,304 バイト（4 MiB） |
| `PATCH /api/tables/rows` | 更新（7節） | 200 | 4,194,304 バイト |
| `POST /api/tables/rows/delete` | 削除（7節） | 200 | 65,536 バイト |
| `POST /api/tables/reference/rows` | 参照先の検索とラベルの1件読み（9節） | 200 | 65,536 バイト |

- 要求と応答の本文は JSON（`Content-Type: application/json`）です。
- 7本とも、アクセスの水準は「ログインだけ」（`02-errors-security.md`）。管理の権限は要りません。権限は業務処理がテーブル・カラムごとに判定します（6節）。未認証は 401（`02-errors-security.md`）。
- 操作した利用者は、要求の認証（アクセストークン）から決め、本文から受けません。

### BIZ-009 名前と値は本文で運ぶ（読み取りも POST）

スキーマ名・テーブル名・カラム名・主キーの値・検索の値・書き込みの値・定義の識別は、すべて本文で受け、道（URL）と問い合わせの文字列に載せません。読み取りの API も `GET` ではなく `POST` にします。

- 理由: 道と問い合わせの文字列は、アクセスのログ・トレースの道の属性・ブラウザの履歴に残るため。行の値（主キーを含む）を残さない決まり（BIZ-080）を守るためです。
- 画面の道（URL）に乗るのはスキーマ名とテーブル名だけで、主キーの値は画面の状態で持ちます（`08-ui.md`）。

**AC（BIZ-009）**: 7本の API を呼んだとき、アプリのアクセスのログとトレースの属性の道に、主キーの値・検索の値・書き込みの値が出ない。

### BIZ-010 本文の上限

- 本文が BIZ-008 の上限を超えたら 413 `PAYLOAD_TOO_LARGE`（`02-errors-security.md`）。認証と認可（ログインの確かめ）の後、本文の形の確かめ（400）より先に判定します。
- 上限ちょうど（65,536 バイト・4,194,304 バイト）は受け付けます。

**AC（BIZ-010）**

| 道 | 本文の大きさ | 結果 |
|---|---|---|
| `POST /api/tables/rows/search` | 65,536 バイト | 413 にならない（中身で判定） |
| `POST /api/tables/rows/search` | 65,537 バイト | 413 `PAYLOAD_TOO_LARGE` |
| `POST /api/tables/rows` | 4,194,305 バイト | 413 |
| `PATCH /api/tables/rows` | 4,194,304 バイト | 413 にならない |
| 未認証で 65,537 バイト | — | 401（413 より先） |

### BIZ-011 業務データの `code` の一覧

業務データの API が返す Problem Details の `code` と状態コードの組です（1つの `code` に状態コードは1つ。`code` は変えません）。共通の `code` は `02-errors-security.md` のものを使い回します。

| `code` | 状態 | いつ |
|---|---|---|
| `BUSINESS_DSL_NOT_APPLIED` | 404 | DSL が適用されていない |
| `BUSINESS_TABLE_NOT_FOUND` | 404 | 適用中の DSL に無いスキーマかテーブル |
| `BUSINESS_ROW_NOT_FOUND` | 404 | 主キーで指した行が無い（詳細・更新・削除） |
| `BUSINESS_ROW_OPERATION_NOT_ALLOWED` | 409 | 主キー・ビューの決まりで行を1件に決める操作ができない（BIZ-039） |
| `BUSINESS_ROW_NOT_UNIQUE` | 409 | 主キーで2行以上が当たった |
| `BUSINESS_TARGET_DB_MISMATCH` | 409 | DSL のテーブル・カラムが対象DB に無い、保存済みの値を DSL の型で読めない |
| `BUSINESS_TARGET_DB_UNAVAILABLE` | 503 | 対象DB に接続できない・読み取りの設定が無い・借りる待ちを超えた・保存されていない失敗（BIZ-052） |
| `BUSINESS_TARGET_DB_TIMEOUT` | 503 | 問い合わせの時間切れ（読み取り）、確定の段の失敗で保存されたか分からない（書き込み） |
| `BUSINESS_DEFINITION_CHANGED` | 409 | 書き込みで、定義の識別が無い・今と違う |
| `BUSINESS_WRITE_NOT_CONFIGURED` | 409 | 書き込みの接続の設定が無い |
| `BUSINESS_DUPLICATE_VALUE` | 409 | 一意の項目に同じ値の行がある |
| `BUSINESS_REFERENCE_NOT_FOUND` | 409 | 参照の項目・外部キーに参照先に無い値 |
| `BUSINESS_SAVE_REJECTED` | 409 | 対象DB が保存を拒んだ（CHECK・NOT NULL・長さ・桁・範囲・削除の外部キーなど） |
| `ACCESS_DENIED`（共通） | 403 | テーブルの主権限が `NONE`、補助権限・`FULL` のカラムが無い、参照先の API の拒否 |
| `VALIDATION_FAILED`（共通） | 400 | 入力の誤り |
| `PAYLOAD_TOO_LARGE`（共通） | 413 | 本文の上限を超えた |

- 文言（`title`・`detail`）は日本語と英語の両方を持ちます（形は `02-errors-security.md`）。文言にスキーマ・テーブル・カラムの名前と行の値を入れません。

### BIZ-012 誤りの応答の追加の項目

業務データの API の 400 と、カラムを示す 409 は、Problem Details に次の項目を足します。

| 項目 | 型 | 付けるとき |
|---|---|---|
| `fieldErrors` | 配列 | カラムに関わる誤りが1つ以上あるときだけ。無ければ項目ごと出さない |
| `fieldErrors[].field` | 文字 | カラムの名前。このテーブルで読めるカラムに無い名前（DSL に無い名前・`NONE` のカラム・null）は空の文字 `""`（要求の名前をそのまま返さない） |
| `fieldErrors[].reason` | 文字 | BIZ-013 の値 |
| `fieldErrors[].message` | `{"ja": 文字, "en": 文字}` | `reason` が `PATTERN_MISMATCH` で、DSL に正規表現の文があるときだけ |
| `definitionChanged` | 真偽 | 定義・一覧・詳細・作成・更新・削除の 400 には必ず付ける（要求の定義の識別が今と違えば `true`。書き込みの 400 は常に `false`）。参照先の API（`/reference/rows`）の 400 には付けない |

- `fieldErrors` には入力した値を載せません。
- 409 で `fieldErrors` を付けるのは `BUSINESS_DUPLICATE_VALUE`・`BUSINESS_REFERENCE_NOT_FOUND`・`BUSINESS_SAVE_REJECTED` だけです（誤りが無ければ付けない）。

### BIZ-013 `fieldErrors[].reason` の値

| 値 | 意味 |
|---|---|
| `NOT_ALLOWED` | 使えないカラム（`NONE`・DSL に無い・検索や並べ替えに使えない・入力できない・同じカラムを2回指定） |
| `INVALID_VALUE` | 型として読めない、長すぎる（検索・主キーの値が 1,000 文字超）、並べ替えの向きが不正、空でない型に空の文字 |
| `RANGE_REVERSED` | 範囲の下限が上限より大きい |
| `NOT_A_CHOICE` | 選択肢に無い |
| `KEY_MISMATCH` | 主キーのカラムの欠け・余り |
| `REQUIRED` | 必須のカラムが空・欠け |
| `TOO_SHORT` | 文字数が下限に足りない |
| `TOO_LONG` | 文字数が上限を超える |
| `OUT_OF_RANGE` | 数の範囲の外（型の範囲・DSL の `min`・`max`） |
| `TOO_MANY_DIGITS` | 小数の桁が多すぎる、秒の端数の桁が多すぎる |
| `PATTERN_MISMATCH` | 正規表現に合わない |
| `PATTERN_TIMEOUT` | 正規表現の照合が時間の上限を超えた |
| `DUPLICATE` | 同じ値の行がある（409） |
| `REFERENCE_NOT_FOUND` | 参照先に無い値（409） |
| `NOT_NULL` | NULL を許さないカラムに NULL |
| `NOT_EDITABLE_NOT_NULL` | 入力できないカラムの NOT NULL で保存できない（利用者には直せない） |
| `NO_CHANGE` | 変えるカラムが1つも無い更新（`field` は `""`） |

### BIZ-014 定義の識別（`definitionId`）

- 定義・一覧・詳細・作成・更新・削除の応答は、今の定義の識別 `definitionId` を返します。`dslHash` は適用中の DSL の識別（`06-dsl.md`）、`workRoleId` は利用者が今使っている作業ロールの ID（無ければ `null`。`05-roles.md`）です。
- 要求の `definitionId` が「今と違う」とは、要求に `definitionId` があり、`dslHash` か `workRoleId` のどちらかが今と一致しないことです（形の正しくない値も違うものとして扱う）。
- 読み取り（定義・一覧・詳細）では、`definitionId` は任意で、違っても拒否せず、応答の `definitionChanged` を `true` にします（無ければ `false`）。
- 書き込み（作成・更新・削除）では必須で、無い・今と違うときは 409 `BUSINESS_DEFINITION_CHANGED` にし、対象DB に触れません（BIZ-042）。

### BIZ-015 読み取りの API の判定の順

定義・一覧・詳細は次の順で判定し、最初に当たったもので応答します。権限の写し（`05-roles.md`）は要求1件で1回だけ取り、取り終えてから対象DB を読みます。

1. 未認証 → 401
2. 本文の上限 → 413
3. （定義だけ）`purpose` の値が不正 → 400 `VALIDATION_FAILED`（`fieldErrors` なし、`definitionChanged: false`）
4. DSL が適用されていない → 404 `BUSINESS_DSL_NOT_APPLIED`
5. `schema` か `table` が適用中の DSL に無い（null を含む）→ 404 `BUSINESS_TABLE_NOT_FOUND`
6. テーブルの実効の主権限が `NONE` → 403 `ACCESS_DENIED`
7. （詳細だけ）`DETAIL` が許されない → 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED`（主キーの値を照らす前）
8. 入力の誤り → 400 `VALIDATION_FAILED`（誤りはまとめて返す）
9. （詳細だけ）行が無い → 404 `BUSINESS_ROW_NOT_FOUND`、2行以上 → 409 `BUSINESS_ROW_NOT_UNIQUE`
10. 対象DB の失敗 → BIZ-017

- 読み取りの API は監査に残しません。
- 管理者の印（`05-roles.md`）は業務データの判定に使いません。

**AC（BIZ-015）**

| 状況 | 結果 |
|---|---|
| DSL が未適用で、存在しない表を指す | 404 `BUSINESS_DSL_NOT_APPLIED` |
| DSL に無いテーブル名 | 404 `BUSINESS_TABLE_NOT_FOUND`（対象DB に問い合わせない） |
| DSL にあるが主権限 `NONE` のテーブル | 403 `ACCESS_DENIED` |
| 主キーの無いテーブルの詳細で、主キーの値も不正 | 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED`（400 より先） |
| 対象DB の設定が無く、DSL は適用済みで定義（`VIEW`）を読む | 200（定義は対象DB に接続しない） |
| 対象DB の設定が無く、一覧を読む | 503 `BUSINESS_TARGET_DB_UNAVAILABLE` |

### BIZ-016 識別子の照合とバインド（SQL の組み立て）

- SQL に入れる識別子（スキーマ・テーブル・カラム・並べ替えの列・外部キーの参照先）は、適用中の DSL にある名前（スキーマは DSL のすべてのスキーマ、テーブルはそのスキーマのテーブル、カラムはそのテーブルの DSL のカラム）と文字どおり一致するものだけを使い、DB の引用符（MySQL・MariaDB はバッククォート、PostgreSQL は二重引用符。中の引用符は二重にする）で囲みます。一覧に無い名前は SQL を作らずに想定外の失敗（500）にします（入力の確かめで先に 400・404 になるため、通常は来ません）。
- テーブルはスキーマ名で修飾します（`"schema"."table"`）。
- 値（検索・主キー・書き込み・参照の値、ページの件数と読み飛ばす数）はすべてバインド変数で渡し、SQL の文字に組み込みません。SQL のほかの部分は定数の形の文字だけです。
- アプリが組み立てる文の形は、`SELECT`（件数・ページ・詳細・参照・一意と外部キーの確かめ）、`INSERT`、`UPDATE`、`DELETE` だけです。

**AC（BIZ-016）**: スキーマ名・テーブル名・検索のカラム名・並べ替えのカラム名・検索の値に `'`・`"`・`;`・`--`・バッククォート・改行を含めた要求は、名前なら 404・400（`NOT_ALLOWED`）、値なら値として比べた結果になり、SQL の構文として解釈されない（対象DB の表が変わらない）。

### BIZ-017 対象DB の失敗の写し（読み取り）

| 失敗 | 応答 |
|---|---|
| 読み取りの設定が無い・使えない | 503 `BUSINESS_TARGET_DB_UNAVAILABLE` |
| 接続を借りられない（接続できない・認証の失敗・借りる待ちを超えた・初期化の文の失敗） | 503 `BUSINESS_TARGET_DB_UNAVAILABLE` |
| 文の時間切れ（PostgreSQL の SQLState `57014`、MySQL・MariaDB の `70100`、ドライバーの時間切れの例外） | 503 `BUSINESS_TARGET_DB_TIMEOUT` |
| 通信の断絶 | 503 `BUSINESS_TARGET_DB_UNAVAILABLE` |
| 表・カラムが無い（SQLState `42P01`・`42703`・`42S02`・`42S22`） | 409 `BUSINESS_TARGET_DB_MISMATCH` |
| 結果の値を DSL の型で読めない（BIZ-065） | 409 `BUSINESS_TARGET_DB_MISMATCH` |
| 値の型の誤りを対象DB が返した（バインド・実行の段の SQLState `22P02`・`22003`・`22007`・`22008`・`42883`・`22001`・`22018`、MySQL・MariaDB の `HY000` で業者の番号 1366・1525） | 400 `VALIDATION_FAILED`（`fieldErrors` なし） |
| ほか | 500（想定外） |

- 失敗を写す所で、WARN を1行だけ出します。キーは `purpose`（`LIST`・`DETAIL`・`REFERENCE`）・`reason`・`sqlState`・`vendorCode`・`exceptionClass` だけで、名前・値・例外の文言を出しません。

## 3. 定義の API（`POST /api/tables/definition`）

### BIZ-018 要求

```json
{ "schema": "sales", "table": "orders", "definitionId": { "dslHash": "…64 文字…", "workRoleId": 3 }, "purpose": "VIEW" }
```

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `schema` | 文字 | ○ | スキーマ名（DSL の名前） |
| `table` | 文字 | ○ | テーブル名 |
| `definitionId` | オブジェクト | — | 画面が持っている定義の識別（BIZ-014） |
| `purpose` | 文字 | — | `VIEW`・`CREATE`・`UPDATE`（大文字と小文字を区別した完全一致）。無ければ `VIEW` |

- `purpose` が3つのどれとも一致しない（`view`・`EDIT` など）ときは 400 `VALIDATION_FAILED`（`fieldErrors` なし、`definitionChanged: false`）。DSL を見る前に判定します。
- `purpose` が `VIEW` のときは対象DB に接続しません。`CREATE`・`UPDATE` のときは、その用途で入力できる参照の項目のために参照先を読むことがあります（BIZ-068）。

### BIZ-019 応答

| 項目 | 型 | 意味 |
|---|---|---|
| `definitionId` | オブジェクト | 今の定義の識別 |
| `definitionChanged` | 真偽 | 要求の識別が今と違うか |
| `schema`・`table` | 文字 | 名前 |
| `displayName` | `{"ja","en"}` | テーブルの表示名（DSL の `label`） |
| `view` | 真偽 | ビューか |
| `hasPrimaryKey` | 真偽 | DSL の主キー（ビューは主キーの設定）があるか |
| `primaryKeyColumns` | 文字の配列 | 行を指す主キーのカラム（`DETAIL` が許されるときだけ。ほかは空の配列）。DSL の主キーの順 |
| `operations` | 文字の配列 | 許す操作（`LIST`・`DETAIL`・`CREATE`・`UPDATE`・`DELETE`。BIZ-037） |
| `restrictionReason` | 文字か null | `VIEW`・`NO_PRIMARY_KEY`・`PRIMARY_KEY_HIDDEN`・null（BIZ-039） |
| `writeConfigured` | 真偽 | 書き込みの接続の設定があるか（BIZ-003） |
| `rowLabelColumns` | 文字の配列 | 行を見分ける値のカラム（BIZ-023） |
| `listColumns` | 配列 | 一覧の列（BIZ-020 の形）。DSL の `list.visible` のカラムを `list.order` の昇順（順の無いものは後ろ、同じ順は DSL の順） |
| `detailColumns` | 配列 | 詳細の列（BIZ-020 の形）。`detail.visible` のカラムを DSL の順 |
| `searchFields` | 配列 | 検索の項目（BIZ-021）。DSL の順 |
| `sortableColumns` | 文字の配列 | 並べ替えに使えるカラム（BIZ-029）。DSL の順 |
| `defaultSort` | `[{"column","direction"}]` | 既定の並び（BIZ-029） |

- どの配列にも、主権限が `NONE` のカラムは入りません。
- 応答は名前と設定だけで、行の値を含みません（参照の選択肢を除く。BIZ-069）。

### BIZ-020 カラムの項目（`listColumns[]`・`detailColumns[]`）

| 項目 | 型 | 意味 |
|---|---|---|
| `column` | 文字 | カラムの名前 |
| `displayName` | `{"ja","en"}` | 表示名 |
| `valueType` | 文字 | 受け渡しの型（8節） |
| `listFormat` | 文字か null | `DATE`・`DATETIME`・`TIME`・`NUMBER_GROUPED`・`BOOLEAN_YES_NO`・`BOOLEAN_ON_OFF`（`06-dsl.md`） |
| `width` | 整数か null | 一覧の幅 |
| `editableOnCreate`・`editableOnUpdate` | 真偽 | 作成・更新で入力できるか（BIZ-038） |
| `masked` | 真偽 | フォーム部品が `password` か |
| `formPart` | 文字（null を出す） | フォーム部品の DSL の名前。`lookup` は `text` として返す。ただし `purpose` が `CREATE`・`UPDATE` で、そのカラムが `LOOKUP` の参照の項目なら `lookup` のまま |
| `required` | 真偽 | 必須か（作成でも更新でも書けないカラムは `false`） |
| `nullable` | 真偽 | NULL を許すか（DSL の `dbType.nullable`） |
| `minLength`・`maxLength` | 整数か null | 文字数の下限・上限（`STRING` だけ。`maxLength` は BIZ-044） |
| `precision`・`scale` | 整数か null | 全体の桁・小数の桁（`DECIMAL` だけ） |
| `min`・`max` | 文字か null | 値の下限・上限（数の型だけ。10 進の文字） |
| `choices` | `[{"value","label":{"ja","en"}}]` | 固定の選択肢（`select`・`radio` の `FIXED` だけ。ほかは空の配列） |
| `hasPattern` | 真偽 | 正規表現の検証があるか（式そのものは返さない） |
| `reference` | オブジェクトか null | 参照の項目（`purpose` が `CREATE`・`UPDATE` で参照のカラムのときだけ。BIZ-068） |

- `formPart`・`minLength`・`maxLength`・`precision`・`scale`・`min`・`max`・`reference` は、値が無くても項目を `null` で出します。
- 作成でも更新でも書けないカラムは、`formPart` と `nullable` のほかを既定（`required: false`・null・空の配列・`hasPattern: false`）で返します。
- これらの値は、サーバーの入力の検証（BIZ-043・BIZ-044）と同じ材料から写したもので、別に計算しません。

### BIZ-021 検索の項目（`searchFields[]`）

| 項目 | 型 | 意味 |
|---|---|---|
| `column` | 文字 | カラムの名前 |
| `displayName` | `{"ja","en"}` | 表示名 |
| `operator` | 文字 | 読み替えの後の演算子（`EQUALS`・`CONTAINS`・`RANGE`・`CHOICE`。BIZ-027） |
| `valueType` | 文字 | 受け渡しの型 |
| `defaultValue` | 文字か null | DSL の `search.defaultValue` のまま |
| `collapsed` | 真偽 | 折りたたみの欄に置くか（DSL の `search.collapsed`） |
| `options` | `[{"value","label"}]` | `CHOICE` の選択肢（ほかは空の配列） |

- 検索の既定値は、サーバーが条件に当てません。画面が初めの値として入れて送ります（`08-ui.md`）。

### BIZ-022 行えない操作の理由（`restrictionReason`）

次の順で最初に当たるものを返します。

1. ビュー → `VIEW`
2. 主キーが無い → `NO_PRIMARY_KEY`
3. 主キーのカラムのどれかの主権限が `NONE` → `PRIMARY_KEY_HIDDEN`
4. ほか → `null`

> 注: 主キーのカラムが `BINARY`、または完全一致に使えない型（BIZ-063）のため `DETAIL` を許さないときも、理由は `null` のままです（現行の実装。理由の値は設計で決めていない）。

### BIZ-023 行を見分ける値のカラム（`rowLabelColumns`）

- `DETAIL` が許されないときは空の配列。
- 主キーのカラムがすべて一覧の列（`list.visible` で読めるもの）にあれば、主キーのカラム（主キーの順）。
- そうでなければ、一覧の列（BIZ-019 の順）のうち値を読む最初のカラム（`password`・`BINARY` を除く）を1つ。無ければ空の配列。

**AC（BIZ-018〜BIZ-023）**

| 状況 | 期待 |
|---|---|
| 列 `id`（主キー、FULL）・`name`（READ）・`secret`（NONE）の表の定義 | `listColumns` などに `secret` が無い。`operations` に `LIST`・`DETAIL` |
| 同じ表で `purpose` に `"view"` | 400 `VALIDATION_FAILED`、`fieldErrors` なし、`definitionChanged: false` |
| 要求の `definitionId.workRoleId` が今の作業ロールと違う | 200、`definitionChanged: true` |
| `definitionId` を送らない | 200、`definitionChanged: false` |
| `VIEW` で、対象DB が止まっている | 200（対象DB に接続しない） |
| ビュー | `view: true`、`restrictionReason: "VIEW"`、`operations` に `CREATE`・`UPDATE`・`DELETE` が無い |
| 主キーの `id` の主権限が `NONE` | `restrictionReason: "PRIMARY_KEY_HIDDEN"`、`primaryKeyColumns: []`、`operations` は `["LIST"]` だけ（書き込みの設定があり CREATE 権限があれば `CREATE` も） |
| 主キー `id` が一覧に無く、一覧が `name`・`code` の順 | `rowLabelColumns: ["name"]` |

## 4. 一覧と検索の API（`POST /api/tables/rows/search`）

### BIZ-024 要求

```json
{
  "schema": "sales", "table": "orders", "definitionId": { "dslHash": "…", "workRoleId": null },
  "conditions": [
    { "column": "customer_name", "value": "山田" },
    { "column": "ordered_at", "from": "2026-04-01T00:00:00Z", "to": "2026-04-30T23:59:59Z" },
    { "column": "status", "values": ["NEW", "SHIPPED"] }
  ],
  "sort": { "column": "ordered_at", "direction": "DESC" },
  "page": 1, "size": 20
}
```

| 項目 | 型 | 必須 | 既定 | 意味 |
|---|---|---|---|---|
| `schema`・`table` | 文字 | ○ | — | 名前 |
| `definitionId` | オブジェクト | — | — | BIZ-014 |
| `conditions` | 配列 | — | 空 | 条件（すべて AND） |
| `conditions[].column` | 文字 | ○ | — | 検索の項目のカラム |
| `conditions[].value` | 文字 | — | — | `EQUALS`・`CONTAINS` の値 |
| `conditions[].from`・`to` | 文字 | — | — | `RANGE` の下限・上限 |
| `conditions[].values` | 文字の配列 | — | — | `CHOICE` の値 |
| `sort` | `{"column","direction"}` | — | 既定の並び | 並べ替え（1つ） |
| `page` | 数 | — | 1 | ページの番号 |
| `size` | 数 | — | 20 | 1ページの件数 |

### BIZ-025 ページと件数の確かめ

- `page` は整数の値（`1`・`1.0` は可、`1.5` は不可）で 1〜1,000,000。
- `size` は整数の値で `20`・`50`・`100` のどれか。
- 外れたら 400 `VALIDATION_FAILED`（ページ・件数の誤りは `fieldErrors` に入れない。ほかのカラムの誤りがあれば、その分だけ `fieldErrors` に入る）。

**AC（BIZ-025）**

| `page` | `size` | 結果 |
|---|---|---|
| 無い | 無い | page 1・size 20 |
| `1000000` | `100` | 受け付ける（読み飛ばす行は 99,999,900） |
| `1000001` | `20` | 400 |
| `0` | `20` | 400 |
| `2.0` | `50.0` | 受け付ける |
| `1.5` | `20` | 400 |
| `1` | `10`・`30`・`101` | 400 |

### BIZ-026 条件の確かめ

- 条件の要素が null、`column` が null → `NOT_ALLOWED`（`field` は `""`）。
- `column` が検索の項目に無い（DSL に無い・`NONE`・検索に使えない）、または同じカラムの条件が2つ目 → `NOT_ALLOWED`。
- 値が空（null か空の文字）の条件は条件にしません（無視）。`RANGE` は `from`・`to` の両方が空なら無視、`CHOICE` は空でない値が1つも無ければ無視。
- 値（`value`・`from`・`to`・`values[]` の各要素）が 1,000 文字を超える → `INVALID_VALUE`。1,000 文字ちょうどは受け付けます。
- 値を受け渡しの型として読めない（8節）→ `INVALID_VALUE`。
- `RANGE` で `from` が `to` より大きい（型の値として比べる）→ `RANGE_REVERSED`。
- `CHOICE` で、空でない値（重なりを除く）に選択肢に無いものがある → `NOT_A_CHOICE`。
- 誤りはすべてまとめて返し、1つでもあれば対象DB を読みません。

### BIZ-027 演算子の読み替えと、型ごとに使える演算子

DSL の `search`（`enabled`・`operator`）と `options` と受け渡しの型から、API の演算子を次の順で決めます。

1. `search.enabled` が偽、`operator` が無い、フォーム部品が `password`、型が `BINARY` → 検索の項目にしない。
2. DSL の `operator` を読み替える: `EQUALS` → `EQUALS`、`CONTAINS` → `CONTAINS`、`RANGE` → `RANGE`、`CHOICE`・`IN` → `CHOICE`。
3. `CHOICE` のとき: `options` が `FIXED` ならその選択肢（同じ値の2つ目以降を落とす）で `CHOICE`。`options` が無く型が `BOOLEAN` なら選択肢 `true`・`false` で `CHOICE`。それ以外（`REFERENCE`・`LOOKUP` の選択肢、選択肢の無い真偽値以外）は `EQUALS` に読み替える。
4. 次の表に無い組は、検索の項目にしない。

| 演算子 | 使える型 |
|---|---|
| `EQUALS`・`CHOICE` | `BINARY` 以外。`OTHER` は完全一致に使える型（BIZ-063）のときだけ |
| `CONTAINS` | `STRING` だけ |
| `RANGE` | `INTEGER`・`BIG_INTEGER`・`DECIMAL`・`DATE`・`DATETIME`・`DATETIME_TZ`・`TIME`・`TIME_TZ` |

### BIZ-028 演算子の SQL の意味

条件はすべて `AND` でつなぎます。`?` はバインド変数です。

| 演算子 | SQL | 備考 |
|---|---|---|
| `EQUALS` | `列 = ?` | 比べ方（大文字と小文字・末尾の空白・照合順序）は対象DB に従う |
| `CONTAINS` | `列 LIKE ? ESCAPE '!'` | 値の中の `!`・`%`・`_` の前に `!` を置き、前後に `%` を付けた文字を渡す（`\` は文字のまま）。索引が効かないことがある |
| `RANGE` | `列 >= ?`（`from` があるとき）と `列 <= ?`（`to` があるとき） | 両端を含む |
| `CHOICE` | `列 IN (?, ?, …)` | 値の数だけ `?` |

- PostgreSQL の `timetz`（`TIME_TZ`）は、左辺を `(列 AT TIME ZONE 'UTC')`、右辺の値も UTC に直して比べます。主キーの条件・一意の確かめ・参照の確かめでも同じです。

**AC（BIZ-026〜BIZ-028）**

| 条件 | 期待 |
|---|---|
| `CONTAINS` に `50%` | `50%` を含む行だけ（`%` が任意の文字列として働かない） |
| `CONTAINS` に `a_b` | `a_b` を含む行だけ（`axb` は当たらない） |
| `CONTAINS` に `!` | `!` を含む行だけ |
| `RANGE` の `from=10`・`to=20`（`INTEGER`） | 10 と 20 を含む |
| `RANGE` の `from=20`・`to=10` | 400、`RANGE_REVERSED` |
| `RANGE` の `from` だけ | `>=` だけ |
| `CHOICE` の `values: ["", "NEW"]` | `NEW` だけで `IN` |
| `CHOICE` の `values: ["X"]`（選択肢に無い） | 400、`NOT_A_CHOICE` |
| 同じ `column` の条件が2つ | 400、2つ目に `NOT_ALLOWED` |
| `column: "no_such"` | 400、`field: ""`、`NOT_ALLOWED` |
| `INTEGER` の `EQUALS` に `1a` | 400、`INVALID_VALUE` |
| 値が 1,001 文字 | 400、`INVALID_VALUE` |
| DSL の `operator: IN` で `FIXED` の選択肢 | `searchFields[].operator` は `CHOICE` |
| DSL の `operator: CHOICE` で `REFERENCE` の選択肢 | `searchFields[].operator` は `EQUALS` |
| DSL の `operator: CONTAINS` で `INTEGER` の列 | 検索の項目に出ない |

### BIZ-029 並べ替え

- 並べ替えに使えるカラムは、読めるカラムのうち、`password`・`BINARY`・`OTHER` でなく、DSL の `list.sortable` が真のものです。
- `sort.column` が使えないカラム（DSL に無い・`NONE`・使えない）→ 400 `NOT_ALLOWED`（`field` は読めるカラムなら名前、ほかは `""`）。
- `sort.direction` は `ASC`・`DESC`（完全一致）。無ければ `ASC`。ほかの値 → 400 `INVALID_VALUE`。
- 並びのキーは次の順で決めます。
  1. 要求の `sort` があればその1つ。無ければ既定の並び（DSL の `list.defaultSort` を持つカラムを `list.order` の順に並べたもの。並べ替えに使えないカラムは既定の並びにも使わない）。応答の `defaultSort` はこの既定の並び。
  2. 主キーがあれば、まだキーに無い主キーのカラムを主キーの順に `ASC` で足す（同じ値の行の順を決めるため）。
  3. 主キーの無いテーブルでは、順を約束しません。
- NULL は、昇順で最後、降順で最初に並べます（PostgreSQL `NULLS LAST`・`NULLS FIRST`、MySQL・MariaDB は「NULL か」のキーを先に置く）。
- `STRING` の列は、値の先頭の 100 文字で並べます（先頭が同じ値どうしの順は、足した主キーの順で決まる）。

### BIZ-030 ページ送り

- 同じ条件の件数を先に数え（BIZ-031）、読み飛ばす行の数 `(page − 1) × size` が件数以上なら、行を読まずに空の `items` を返します。
- 行は `… ORDER BY … LIMIT ? OFFSET ?` で読みます。主キーのあるテーブルは、主キーだけを並べて `LIMIT`・`OFFSET` で選んだ内側の問い合わせに、外側のテーブルを主キーでつないで読みます（同じ並び）。JDBC の取り出しの上限も `size` にし、`size` を超える行を読みません。

### BIZ-031 件数の数え方

- `SELECT COUNT(*) FROM <表> WHERE <条件>` で、条件に合う全体の件数を数えます（ページによらない）。
- 件数とページは同じ接続で順に読み、それぞれに `query-timeout.list` を付けます。どちらかの時間切れは 503 `BUSINESS_TARGET_DB_TIMEOUT` です。

### BIZ-032 応答

| 項目 | 型 | 意味 |
|---|---|---|
| `definitionId`・`definitionChanged` | — | BIZ-014 |
| `items` | 配列 | ページの行 |
| `items[].key` | `{カラム: 文字か null}` か null | 行を指す主キー（`DETAIL` が許されるときだけ。ほかは `null`）。切らない |
| `items[].values` | `{カラム: 文字か null}` | 一覧の列の値。`password` と `BINARY` のカラムは項目ごと含めない |
| `items[].truncatedColumns` | 文字の配列 | 上限で切ったカラム |
| `page`・`size` | 整数 | 確かめた後の値 |
| `total` | 整数 | 条件に合う全体の件数 |

- `STRING` と `OTHER` の値は、100 文字を超えると先頭の 100 文字にし、カラムを `truncatedColumns` に入れます。100 文字ちょうどは切りません。
- 値の表現は 8節です。

**AC（BIZ-029〜BIZ-032）**

| 状況 | 期待 |
|---|---|
| 主キー `id`、`sort` なし、既定の並びなし | `ORDER BY id ASC` の順 |
| `sort: {"column":"name","direction":"DESC"}` | `name` の降順、同じ値は `id` の昇順。`name` が NULL の行が先頭 |
| `sort` の `direction: "desc"`（小文字） | 400、`INVALID_VALUE` |
| `sort` に `password` のカラム | 400、`NOT_ALLOWED` |
| 25 行の表で `page: 2, size: 20` | `items` 5 件、`total: 25` |
| 25 行の表で `page: 3, size: 20` | `items` 0 件、`total: 25`（行を読まない） |
| 101 文字の `STRING` の値 | 一覧の値は 100 文字、`truncatedColumns` にそのカラム |
| 主キーの無いテーブル | `items[].key` は `null` |

## 5. 詳細の API（`POST /api/tables/rows/get`）

### BIZ-033 要求と主キーの確かめ

```json
{ "schema": "sales", "table": "orders", "definitionId": { "dslHash": "…", "workRoleId": null }, "key": { "order_id": "1001" } }
```

- `DETAIL` が許されないテーブルは、主キーを照らす前に 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED`。
- `key` の確かめ（作成以外の書き込みでも同じ）:
  - 主キーのカラムが `key` に無い → そのカラムに `KEY_MISMATCH`。
  - 主キーでないカラムが `key` にある → `KEY_MISMATCH`（`field` は読めるカラムなら名前、ほかは `""`）。
  - 値が null・1,000 文字超・型として読めない → `INVALID_VALUE`。

### BIZ-034 読み方と応答

- `SELECT <主キーと詳細の列> FROM <表> WHERE 主キー1 = ? AND … LIMIT 2`（JDBC の取り出しの上限も 2）。0 行 → 404 `BUSINESS_ROW_NOT_FOUND`、2 行 → 409 `BUSINESS_ROW_NOT_UNIQUE`。

| 項目 | 型 | 意味 |
|---|---|---|
| `definitionId`・`definitionChanged` | — | BIZ-014 |
| `key` | `{カラム: 文字}` | 行を指す主キー（切らない） |
| `values` | `{カラム: 文字か null}` | 詳細の列の値（`password`・`BINARY` は項目ごと含めない） |
| `truncatedColumns` | 文字の配列 | 上限で切ったカラム |

- `STRING`・`OTHER` の値は 10,000 文字を超えると先頭の 10,000 文字にして `truncatedColumns` に入れます。

**AC（BIZ-033・BIZ-034）**

| 状況 | 期待 |
|---|---|
| 複合の主キー `(a, b)` で `key` に `a` だけ | 400、`b` に `KEY_MISMATCH` |
| `key` に主キーと別のカラム `c` も | 400、`c` に `KEY_MISMATCH` |
| 主キーが `INTEGER` で `key` の値 `"x"` | 400、`INVALID_VALUE` |
| 無い行 | 404 `BUSINESS_ROW_NOT_FOUND` |
| DSL の主キーが一意でなく2行が当たる | 409 `BUSINESS_ROW_NOT_UNIQUE` |
| 10,001 文字の値 | 10,000 文字と `truncatedColumns` |
| ビューの詳細 | 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED` |

## 6. 権限の実施

権限の規則（実効の主権限・補助権限・作業ロールの決め方）は `05-roles.md` です。ここでは、業務データの API がそれをどう当てるかを書きます。判定は要求ごとにサーバー側で行い、画面で操作を隠すことを代わりにしません（`project.md` の Mandated）。

### BIZ-035 テーブルの判定

- 要求1件につき権限の写しを1回だけ取り、その写しの DSL で名前を照らします（DSL の適用・作業ロールの切り替え・割り当ての変更は、次の要求から効く）。
- テーブルの実効の主権限が `NONE` → 403 `ACCESS_DENIED`（7本とも。参照先の API の扱いは BIZ-072）。DSL に無いテーブル → 404 `BUSINESS_TABLE_NOT_FOUND`。

### BIZ-036 主権限 `NONE` のカラムを応答に含めない

- 主権限が `NONE` のカラムは、定義の応答のどの配列にも、一覧・詳細の `values`・`key` にも、参照の選択肢・ピッカーの列・検索の条件にも含めません。対象DB からも値を読みません（SQL の選ぶ列に入れない）。
- 要求で `NONE` のカラムを指したとき（検索・並べ替え・主キー・書き込みの値）は、DSL に無い名前と同じ答え（`NOT_ALLOWED`・`KEY_MISMATCH`、`field` は `""`）にし、カラムがあることを明かしません。

**AC（BIZ-036）**: カラム `salary` の主権限が `NONE` の利用者が、一覧・詳細を読むと、応答の JSON のどこにも `salary` の名前と値が無い。`conditions` に `salary` を入れると 400 で `field: ""`・`NOT_ALLOWED`。同じ要求で DSL に無い `no_such` を入れたときと同じ応答の形。

### BIZ-037 許す操作（`operations`）

| 操作 | 許す条件（すべて満たす） |
|---|---|
| `LIST` | テーブルの主権限が `READ` 以上 |
| `DETAIL` | DSL の主キーがある／主キーのカラムがすべて読める／主キーのカラムの型が `BINARY` でなく、`OTHER` なら完全一致に使える型（BIZ-063） |
| `CREATE` | ビューでない／書き込みの設定がある／テーブルの補助権限 `CREATE` がある |
| `UPDATE` | `DETAIL`／ビューでない／書き込みの設定がある／更新で入力できるカラム（BIZ-038）が1つ以上 |
| `DELETE` | `DETAIL`／ビューでない／書き込みの設定がある／テーブルの補助権限 `DELETE` がある |

- 権限を足しても（主権限を上げても、補助権限を足しても）、出るカラムと許す操作は減りません。

### BIZ-038 入力できるカラム

| | 条件 |
|---|---|
| 作成で入力できる（`editableOnCreate`） | DSL の `detail.visible` が真／主権限が `FULL`／型が `BINARY`・`OTHER` でない |
| 更新で入力できる（`editableOnUpdate`） | 作成で入力できる／主キーのカラムでない |

- 入力できないカラムを書き込みの本文に入れると 400 `NOT_ALLOWED` で、どの値も保存しません（一括代入の防止）。

### BIZ-039 主キーの無いテーブルとビューの拒否

- 主キーの無いテーブル・主キーのカラムを読めないテーブル・主キーが完全一致に使えない型のテーブルでは、`DETAIL`・`UPDATE`・`DELETE` を許しません。ビューでは `CREATE`・`UPDATE`・`DELETE` を許しません。
- サーバーは、詳細・更新・削除・（ビューの）作成の要求を、権限や入力の内容によらず 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED` で拒否します（画面で隠すことに頼らない。`project.md` の Mandated）。書き込みではこの判定を権限の判定（BIZ-041 の ⑦）より先に行い、権限の有無で答えを変えません。

**AC（BIZ-035〜BIZ-039）**

| テーブルと権限 | 要求 | 期待 |
|---|---|---|
| 主キーなし、主権限 `FULL`・補助権限 `CREATE`・`DELETE` | 更新 | 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED` |
| 同じ | 削除 | 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED` |
| 同じ | 作成 | 201（主キーなしでも作成はできる） |
| ビュー、主権限 `FULL`・`CREATE` | 作成 | 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED` |
| ビュー、主権限 `READ` | 作成 | 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED`（403 より先） |
| 主キーあり、主権限 `READ`、補助権限なし | 作成 | 403 `ACCESS_DENIED` |
| 主キーあり、`FULL` のカラムが主キーだけ | 更新 | 403 `ACCESS_DENIED`（更新で入力できるカラムが無い） |
| 主キーあり、主権限 `FULL`、補助権限 `DELETE` なし | 削除 | 403 `ACCESS_DENIED` |
| 複合の主キー `(a, b)` | 詳細・更新・削除 | `a`・`b` の両方で1行を指す |
| 作業ロールを `NONE` のロールに切り替えた直後 | 一覧 | 403 `ACCESS_DENIED` |

## 7. 作成・更新・削除の API

### BIZ-040 要求と応答

| 道 | 本文 | 成功の応答 |
|---|---|---|
| `POST /api/tables/rows` | `{"schema","table","definitionId","values":{カラム: 文字か null}}` | 201 `{"definitionId", "key"?}` |
| `PATCH /api/tables/rows` | `{"schema","table","definitionId","key":{主キー: 文字},"values":{カラム: 文字か null}}` | 200 `{"definitionId"}` |
| `POST /api/tables/rows/delete` | `{"schema","table","definitionId","key":{主キー: 文字}}` | 200 `{"definitionId"}` |

- `values` は、作成では入れたカラムだけ、更新では変えたカラムだけを送ります。値は文字か `null`（NULL にする）で、サーバーがカラムの型として読みます（8節）。
- 作成の応答の `key` は、`DETAIL` が許され、作った行の主キーがすべて分かるときだけ出します（無ければ項目を出さない。BIZ-046）。

### BIZ-041 書き込みの判定の順

次の順で判定し、最初に当たったもので応答します。⑤〜⑨ で拒んだときは対象DB に触れません。

1. ① 未認証 → 401、本文の上限 → 413
2. ② DSL が適用されていない → 404 `BUSINESS_DSL_NOT_APPLIED`
3. ③ DSL に無いスキーマ・テーブル → 404 `BUSINESS_TABLE_NOT_FOUND`
4. ④ テーブルの主権限が `NONE` → 403 `ACCESS_DENIED`
5. ⑤ 定義の識別が無い・今と違う → 409 `BUSINESS_DEFINITION_CHANGED`
6. ⑥ 主キーとビューの決まり（BIZ-039）→ 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED`
7. ⑦ 補助権限・`FULL` のカラム（作成は `CREATE`、削除は `DELETE`、更新は更新で入力できるカラムが1つ以上）→ 403 `ACCESS_DENIED`
8. ⑧ 書き込みの設定が無い → 409 `BUSINESS_WRITE_NOT_CONFIGURED`
9. ⑨ 入力の誤り（BIZ-043）→ 400 `VALIDATION_FAILED`（`definitionChanged: false`）
10. ⑩ 保存前の参照の確かめ（作成・更新。BIZ-075）
11. ⑪ 対象DB への書き込み（BIZ-046〜BIZ-052）

**AC（BIZ-041）**

| 状況 | 期待 |
|---|---|
| `definitionId` を送らない作成 | 409 `BUSINESS_DEFINITION_CHANGED`（値に誤りがあっても） |
| DSL を適用し直した後に、前の `dslHash` で更新 | 409 `BUSINESS_DEFINITION_CHANGED`、対象DB の行は変わらない |
| 書き込みの設定が無く、権限のある利用者が作成 | 409 `BUSINESS_WRITE_NOT_CONFIGURED` |
| 書き込みの設定が無く、`CREATE` の無い利用者が作成 | 403 `ACCESS_DENIED`（⑦ が ⑧ より先） |
| 値の誤りと、書き込みの設定が無いが重なる | 409 `BUSINESS_WRITE_NOT_CONFIGURED`（⑧ が ⑨ より先） |

### BIZ-042 定義が古い書き込みの拒否

書き込みの本文の `definitionId` は必須です。無い・今の識別と違う（DSL の適用し直し・作業ロールの切り替えの後）ときは、409 `BUSINESS_DEFINITION_CHANGED` にし、対象DB に触れず、監査にも残しません。画面は定義を読み直してから保存し直します（`08-ui.md`）。

### BIZ-043 入力の検証（サーバーが正）

画面の検証を通ったかを前提にせず、サーバーが次を確かめます。誤りはカラムごとに最初の1つを、すべてのカラムの分まとめて返します。

1. 本文の主キー（更新・削除）: BIZ-033 と同じ確かめ。
2. 更新で `values` が空 → `NO_CHANGE`（`field` は `""`）。
3. 削除以外で、`values` の各カラム:
   1. このテーブルで読めるカラムに無い名前 → `NOT_ALLOWED`（`field` は `""`）。読めるが、その操作で入力できない（BIZ-038）→ `NOT_ALLOWED`（`field` は名前）。
   2. 以下の順に当て、最初に当たったもの:

| 順 | 確かめ | 誤り |
|---|---|---|
| 1 | 必須（DSL の `required`）で、値が null か空の文字 | `REQUIRED` |
| 2 | 値が null で、`nullable` が偽 | `NOT_NULL`（`nullable` が真なら NULL として受け付けて以降を飛ばす） |
| 3 | 型が `BINARY`・`OTHER` | `NOT_ALLOWED` |
| 4 | 空の文字で、型が `STRING` でない | `INVALID_VALUE` |
| 5 | フォーム部品が `checkbox`・`switch` で、値が `true`・`false` でない | `INVALID_VALUE` |
| 6 | `STRING` で、文字数が上限を超える | `TOO_LONG` |
| 7 | `STRING` で、1 文字以上かつ下限に足りない（空の文字には下限を当てない） | `TOO_SHORT` |
| 8 | 固定の選択肢（BIZ-044）があり、値が選択肢の値のどれとも一致しない | `NOT_A_CHOICE` |
| 9 | `STRING` で正規表現があり、値が空でない: 値の全体が合わない／照合が時間の上限を超えた | `PATTERN_MISMATCH`（`message` 付き）／`PATTERN_TIMEOUT` |
| 10 | 型として読めない（8節）。ただし整数の型で整数の形（`[+-]?[0-9]+`）なのに範囲の外のときは `OUT_OF_RANGE` | `INVALID_VALUE`・`OUT_OF_RANGE` |
| 11 | `DECIMAL` で桁が多すぎる（BIZ-044） | `TOO_MANY_DIGITS` |
| 12 | 数の型で DSL の `min` より小さい・`max` より大きい | `OUT_OF_RANGE` |
| 13 | 日時・時刻の型で、秒の端数の桁（末尾の 0 を数えない）が上限を超える | `TOO_MANY_DIGITS` |

4. 作成で、作成で入力できる必須のカラムが `values` に無い → `REQUIRED`（DB 由来の必須と、人が DSL に足した必須の両方）。

### BIZ-044 型ごとに当てる検証の材料

DSL の `validations`（`06-dsl.md`）と `dbType` から、型に合うものだけを当てます。

| 材料 | 当てる型 | 値 |
|---|---|---|
| `required` | すべて | DSL の `required` の有無 |
| `nullable` | すべて | DSL の `dbType.nullable` |
| `minLength` | `STRING` | DSL の `minLength` |
| `maxLength` | `STRING` | DSL の `maxLength`・DSL の `dbType.length`（正の値のとき）・10,000 のうち最も小さい値。どれも無くても 10,000 |
| `precision`・`scale` | `DECIMAL` | DSL の `dbType.precision`・`scale`。小数の桁が `scale` を超える、または整数部の桁が `precision − scale` を超えると `TOO_MANY_DIGITS`（末尾の 0 は数えない。丸めない）。`precision` が無ければ確かめない。`scale` が無ければ 0 |
| `min`・`max` | `INTEGER`・`BIG_INTEGER`・`DECIMAL` | DSL の `min`・`max`（両端を含む） |
| 秒の端数の桁 | `DATETIME`・`DATETIME_TZ`・`TIME`・`TIME_TZ` | 型の名前の `(n)`、無ければ DSL の `dbType.precision`（結果のセルの書式と同じ 0〜6 に収める。3種類の DB が持てる桁で、int に収まらない桁も 6）。どちらも無ければ確かめない |
| `pattern` | `STRING` | DSL の `pattern`（値の全体に当てる） |
| 固定の選択肢 | フォーム部品が `select`・`radio` で `options` が `FIXED` | 選択肢の値（`REFERENCE`・`LOOKUP` は選択肢と照らさず、BIZ-075 で確かめる） |
| `unique` | すべて | BIZ-049 |

**AC（BIZ-043・BIZ-044）**

| カラムの定義 | 値 | 結果 |
|---|---|---|
| `varchar(10)`、DSL の `maxLength` なし | 10 文字 | 受け付ける |
| 同じ | 11 文字 | `TOO_LONG` |
| 同じ | 絵文字（サロゲートペア）10 個 | 受け付ける（10 文字と数える） |
| `text`、検証なし | 10,001 文字 | `TOO_LONG` |
| `minLength: 3` | 空の文字（必須でない） | 受け付ける |
| `minLength: 3` | `ab` | `TOO_SHORT` |
| `decimal(5,2)` | `999.99` | 受け付ける |
| 同じ | `1000.00` | `TOO_MANY_DIGITS`（整数部 4 桁） |
| 同じ | `1.234` | `TOO_MANY_DIGITS` |
| 同じ | `1.230` | 受け付ける（末尾の 0 を数えない） |
| `int`、`min: 1`・`max: 100` | `100` | 受け付ける |
| 同じ | `101` | `OUT_OF_RANGE` |
| `int` | `1.5` | `INVALID_VALUE` |
| `timestamp(3)` | `2026-01-01T00:00:00.1234Z` | `TOO_MANY_DIGITS` |
| 同じ | `2026-01-01T00:00:00.1230Z` | 受け付ける |
| 必須の `varchar` | 空の文字 | `REQUIRED` |
| `nullable: false` で必須でない | `null` | `NOT_NULL` |
| `nullable: true` | `null` | NULL として保存 |
| `int` | 空の文字 | `INVALID_VALUE` |
| `checkbox` の `tinyint(1)` | `1` | `INVALID_VALUE`（`true`・`false` だけ） |
| `select`（`FIXED` で `A`・`B`） | `C` | `NOT_A_CHOICE` |
| `pattern: "[0-9]{3}"` | `12a` | `PATTERN_MISMATCH`、`message` は DSL の文 |
| 主権限 `READ` のカラム | 任意 | `NOT_ALLOWED`（どの値も保存しない） |
| 更新で主キーのカラム | 任意 | `NOT_ALLOWED` |
| 更新で `values: {}` | — | `NO_CHANGE` |

### BIZ-045 正規表現の照合の上限

- 照合は値の全体一致（Java の正規表現の書き方。DSL の読み込みで式は確かめ済み。`06-dsl.md`）で、値1つあたり 100 ミリ秒、1要求の合計 300 ミリ秒の早い方を締め切りにします。締め切りを過ぎた値と、合計を使い切った後の値は `PATTERN_TIMEOUT` にします（照合を止め、別の処理を残さない）。
- 式を組み立てられないときは、合わないもの（`PATTERN_MISMATCH`）として扱います。

**AC（BIZ-045）**: `pattern: "(a+)+b"` のカラムに `a` を 10,000 個並べた値を送ると、応答は 400 で `PATTERN_TIMEOUT`、応答までの時間は照合の分が 300 ミリ秒程度で済む（際限なく待たない）。

### BIZ-046 作成

- 送ったカラムだけを `INSERT INTO <表> (列, …) VALUES (?, …)` で入れます。送らなかったカラムは DB の既定値に任せます。1つも送らないときは、PostgreSQL `INSERT INTO <表> DEFAULT VALUES`、MySQL・MariaDB `INSERT INTO <表> () VALUES ()`。
- 作った行の主キーの値: 値で送った主キーはその値。送らなかった主キー（自動の採番）は、PostgreSQL では生成された鍵をカラムの名前で読み、MySQL・MariaDB では送らなかった主キーが1つのときだけ自動の採番の値として読みます。読めない（MySQL・MariaDB で送らなかった主キーが2つ以上、鍵が NULL・型として読めない）ときは、行は作ったまま、応答の `key` を出しません（失敗にしない）。
- 応答の `key` は、`DETAIL` が許されるときだけ出します。値の表現は 8節（作成で送った値は、型として読んだ値を同じ形の文字に直したもの）。

**AC（BIZ-046）**

| 状況 | 期待 |
|---|---|
| PostgreSQL、主キー `id`（`serial`）を送らない | 201、`key: {"id": "<作った値>"}` |
| MySQL、主キー `id`（`AUTO_INCREMENT`）を送らない | 201、`key: {"id": "<作った値>"}` |
| MySQL、複合の主キーを2つとも送らない | 201、`key` の項目なし |
| 主キー `code` を送る | 201、`key: {"code": "<送った値>"}` |
| 主キーの無い表 | 201、`key` の項目なし |
| 主キーを読めない利用者 | 201、`key` の項目なし |

### BIZ-047 更新

- 送ったカラムだけを `UPDATE <表> SET 列 = ?, … WHERE 主キー1 = ? AND …` で入れます。主キーのカラムの値は変えません（BIZ-038）。
- 一致した行の数が 1 なら確定、0 なら巻き戻して 404 `BUSINESS_ROW_NOT_FOUND`、2 以上なら巻き戻して 409 `BUSINESS_ROW_NOT_UNIQUE`。件数は「一致した行」で数えます（値が変わらない行も 1 と数える）。

### BIZ-048 削除

- `DELETE FROM <表> WHERE 主キー1 = ? AND …`。一致した行の数の扱いは BIZ-047 と同じ。
- 外部キーの `ON DELETE CASCADE` などは DB に任せます。ほかの行から参照されていて DB が拒んだときは 409 `BUSINESS_SAVE_REJECTED`（`fieldErrors` なし）。

### BIZ-049 一意（`unique`）の確かめ

- 作成・更新で、DSL の `unique` のカラムのうち、送った値が NULL でないものを、書き込みの文の前に同じ書き込みの接続・同じトランザクションで1文にまとめて問い合わせます（`SELECT (SELECT 1 FROM <表> WHERE 列 = ? [AND NOT (主キーの条件)] LIMIT 1) AS c0, …`。更新では自分の行を除く）。当たったカラムがあれば巻き戻し、409 `BUSINESS_DUPLICATE_VALUE` で、当たったカラムをすべて `fieldErrors`（`reason: DUPLICATE`）に並べます。
- 書き込みの文で DB の一意の制約に違反したとき（同時の書き込み・DSL に `unique` の無い制約）は、書き込みの文の直前のセーブポイントへ戻し、同じ1文の確かめで違反のカラムを探します。候補がちょうど1つならそのカラム、0 か 2 以上なら `field` を `""` にして、409 `BUSINESS_DUPLICATE_VALUE`（`reason: DUPLICATE`）で返します。

### BIZ-050 外部キーの違反（作成・更新）

DB の外部キーの制約に違反したときは、セーブポイントへ戻し、送った値を含む外部キー（外部キーのカラムをすべて NULL でない値で送ったもの、参照先が同じスキーマの DSL にあるもの）ごとに参照先の行の有無を1文で確かめ、参照先に無い候補がちょうど1つならそのカラム（外部キーの最初のカラム）、ほかは `""` を `field` にして、409 `BUSINESS_REFERENCE_NOT_FOUND`（`reason: REFERENCE_NOT_FOUND`）で返します。

### BIZ-051 対象DB のエラーの写し（書き込みの文の段）

| 失敗 | PostgreSQL（SQLState） | MySQL・MariaDB（業者の番号・SQLState） | 応答 |
|---|---|---|---|
| 一意の違反 | `23505` | 1062 | 409 `BUSINESS_DUPLICATE_VALUE`（BIZ-049） |
| 外部キーの違反（作成・更新） | `23503` | 1452 | 409 `BUSINESS_REFERENCE_NOT_FOUND`（BIZ-050） |
| 外部キーの違反（削除） | `23503` | 1451・1452 | 409 `BUSINESS_SAVE_REJECTED` |
| NOT NULL の違反 | `23502` | 1048・1364 | 409 `BUSINESS_SAVE_REJECTED`。作成は `fieldErrors: [{"field":"","reason":"NOT_EDITABLE_NOT_NULL"}]`。更新は NULL を送ったカラムがちょうど1つならそのカラム、ほかは `""` で `NOT_NULL` |
| 長さ・桁あふれ・CHECK・日時の範囲・文字集合・形の誤り・更新できないビュー | `22001`・`22003`・`23514`・`22008`・`22021`・`55000`・`22P02`・`22007`・`22018` | 1406・1264・3819・4025・1292・1366・1471、SQLState `22007`・`22018`・`22001` | 409 `BUSINESS_SAVE_REJECTED`（`fieldErrors` なし） |
| 表・カラムが無い | `42P01`・`42703` | 1146・1054、`42S02`・`42S22` | 409 `BUSINESS_TARGET_DB_MISMATCH` |
| 競合（直列化の失敗・デッドロック・ロックの待ち切れ） | `40001`・`40P01`・`55P03` | 1213・1205 | 503 `BUSINESS_TARGET_DB_UNAVAILABLE`（保存されていない） |
| 時間切れ・通信の断絶 | — | — | 503 `BUSINESS_TARGET_DB_UNAVAILABLE`（文の段。保存されていない） |
| ほか | — | — | 500（想定外） |

- JDBC の例外のメッセージは読まず、応答にもログにも出しません（BIZ-081）。

### BIZ-052 503 の出し分け（保存されたか）

| 段 | 失敗 | 応答 | 意味 |
|---|---|---|---|
| 接続を借りる | 借りられない | 503 `BUSINESS_TARGET_DB_UNAVAILABLE` | 保存されていない |
| 事前の問い合わせ・書き込みの文 | 時間切れ・断絶・競合 | 503 `BUSINESS_TARGET_DB_UNAVAILABLE` | 保存されていない |
| セーブポイントへの戻し・違反の後の確かめ・巻き戻し | 時間切れ・断絶 | 503 `BUSINESS_TARGET_DB_UNAVAILABLE` | 保存されていない |
| 同じ段 | ほかの失敗 | 409 `BUSINESS_SAVE_REJECTED` | 保存されていない |
| 確定（commit） | 類 `23`（遅延の制約の違反） | 409 `BUSINESS_SAVE_REJECTED` | 保存されていない |
| 確定（commit） | ほかの失敗（時間切れ・断絶） | 503 `BUSINESS_TARGET_DB_TIMEOUT` | 保存されたか分からない（監査の結果は `UNKNOWN`） |

### BIZ-053 同時の更新（排他）の扱い

- 行ごとの楽観的な排他（読んだときの値・版と照らす）は行いません。同じ行を2人が更新したときは、後から保存した人の値で上書きします（要件で範囲の外と決めた）。
- 衝突として判定するのは次だけです。
  - 画面が使った定義（DSL・作業ロール）が変わった → 409 `BUSINESS_DEFINITION_CHANGED`（BIZ-042）。
  - 更新・削除の時点で主キーの行が無い（ほかの人が先に削除した）→ 404 `BUSINESS_ROW_NOT_FOUND`、2行以上 → 409 `BUSINESS_ROW_NOT_UNIQUE`（BIZ-047）。
  - 一意・外部キーの違反（BIZ-049・BIZ-050）。
  - 対象DB のロックの競合 → 503 `BUSINESS_TARGET_DB_UNAVAILABLE`（BIZ-051）。
- 書き込みのトランザクションは要求1件で1つ（READ COMMITTED）で、事前の問い合わせ・書き込みの文・違反の後の確かめを同じ接続で行います。

**AC（BIZ-046〜BIZ-053）**

| 状況 | 期待 |
|---|---|
| A と B が同じ行を読み、A が `name=X`、続いて B が `name=Y` で更新 | 両方 200、行の `name` は `Y` |
| A が削除した行を B が更新 | 404 `BUSINESS_ROW_NOT_FOUND` |
| `unique` の `email` に、ほかの行と同じ値で作成 | 409 `BUSINESS_DUPLICATE_VALUE`、`fieldErrors: [{"field":"email","reason":"DUPLICATE"}]`、行は増えない |
| 自分の行の `email` を同じ値のまま送る更新 | 200（自分の行を除いて確かめる） |
| 参照されている親の行の削除 | 409 `BUSINESS_SAVE_REJECTED`、行は残る |
| 外部キーの列に親に無い値で作成 | 409 `BUSINESS_REFERENCE_NOT_FOUND`、そのカラムを `fieldErrors` に |
| 入力できない NOT NULL・既定値なしのカラムがある表の作成 | 409 `BUSINESS_SAVE_REJECTED`、`NOT_EDITABLE_NOT_NULL`、`field: ""` |
| CHECK の制約に合わない値 | 409 `BUSINESS_SAVE_REJECTED`、行は変わらない |
| 書き込みの文の段で時間切れ | 503 `BUSINESS_TARGET_DB_UNAVAILABLE`、行は変わらない |
| どの失敗でも | 応答の本文に SQL の文・JDBC の例外の文言・値が無い |

### BIZ-054 監査に残すもの

書き込みの結果を内部DB の監査に残します（共通の形は `02-errors-security.md`、表は `09-internal-db.md`）。監査の行は、対象DB の接続を返した後に書きます。

| 操作 | 監査の種類（`event_type`） |
|---|---|
| 作成 | `BUSINESS_ROW_CREATED` |
| 更新 | `BUSINESS_ROW_UPDATED` |
| 削除 | `BUSINESS_ROW_DELETED` |

| 結果 | 結果（`result`） | 失敗の理由（`failure_reason`） |
|---|---|---|
| 成功 | `SUCCESS` | なし |
| 409 `BUSINESS_ROW_OPERATION_NOT_ALLOWED`（その操作の補助権限を持つ人のときだけ: 作成は `CREATE`、削除は `DELETE`、更新は `FULL` のカラムが1つ以上） | `FAILURE` | `BUSINESS_ROW_OP_NOT_ALLOWED` |
| 404 `BUSINESS_ROW_NOT_FOUND` | `FAILURE` | `BUSINESS_ROW_NOT_FOUND` |
| 409 `BUSINESS_ROW_NOT_UNIQUE` | `FAILURE` | `BUSINESS_ROW_NOT_UNIQUE` |
| 409 `BUSINESS_DUPLICATE_VALUE` | `FAILURE` | `BUSINESS_DUPLICATE_VALUE` |
| 409 `BUSINESS_REFERENCE_NOT_FOUND`（保存前の確かめの拒否を含む） | `FAILURE` | `BUSINESS_REFERENCE_NOT_FOUND` |
| 409 `BUSINESS_SAVE_REJECTED` | `FAILURE` | `BUSINESS_SAVE_REJECTED` |
| 503 `BUSINESS_TARGET_DB_UNAVAILABLE` | `FAILURE` | `BUSINESS_TARGET_DB_UNAVAILABLE` |
| 409 `BUSINESS_TARGET_DB_MISMATCH` | `FAILURE` | `BUSINESS_TARGET_DB_MISMATCH` |
| 503 `BUSINESS_TARGET_DB_TIMEOUT` | `UNKNOWN` | `BUSINESS_TARGET_DB_TIMEOUT` |
| 401・403・400・404（DSL・テーブル）・`BUSINESS_DEFINITION_CHANGED`・`BUSINESS_WRITE_NOT_CONFIGURED`・413・500 | 残さない | — |

監査の行の項目:

| 項目 | 値 |
|---|---|
| 起きた日時 | サーバーの時計の時点 |
| 送り手の IP・User-Agent（上限で切る）・要求の道・トレース ID | 要求から（`02-errors-security.md`） |
| 操作した人（`actor_user_id`） | ログイン中の利用者 |
| 対象のスキーマ・テーブル（`target_schema`・`target_table`） | DSL の名前 |
| 作業ロール（`work_role_id`） | 今の作業ロールの ID（無ければ空） |
| `detail` | 主キーの JSON（BIZ-055）。作成の失敗・主キーの無い表の作成・主キーの決まらない拒否では空 |

- 主キー以外の値・更新の前後の値・JDBC の例外の文言・接続先は監査に残しません。読み取り（定義・一覧・詳細・参照）は監査に残しません。
- 監査の書き込みに失敗しても、操作の応答は変えず、ERROR のログを1行出します（主キーの値・例外の原因は載せない）。

### BIZ-055 監査の `detail` の形

- 形は `{"key":{"<主キー1>":"<値>", …},"keyTruncated":<真偽>}`。主キーの順に並べ、値は応答と同じ文字の形（8節。NULL は `null`）。作成の成功は作った行の主キー（生成された鍵を含む。読めなければ `detail` は空）。
- JSON の文字は、`"`・`\`・改行・タブ・制御文字（`\u00XX`）をエスケープします。
- 全体が 16,384 文字（UTF-16 の単位）を超えるときは、後ろのカラムの値から、値の後ろを削って上限に収め（サロゲートペアの途中で切らない）、`keyTruncated` を `true` にします。黙って切りません。

**AC（BIZ-054・BIZ-055）**

| 状況 | 期待する監査の行 |
|---|---|
| 主キー `id=7` の行の更新に成功 | `BUSINESS_ROW_UPDATED`・`SUCCESS`・`detail` は `{"key":{"id":"7"},"keyTruncated":false}` |
| PostgreSQL で `id` を送らず作成に成功（作った値 42） | `BUSINESS_ROW_CREATED`・`SUCCESS`・`detail` の `id` は `"42"` |
| 無い行の削除 | `BUSINESS_ROW_DELETED`・`FAILURE`・`BUSINESS_ROW_NOT_FOUND`・`detail` に指した主キー |
| 同じ値で作成 | `BUSINESS_ROW_CREATED`・`FAILURE`・`BUSINESS_DUPLICATE_VALUE`・`detail` は空 |
| 確定の段の時間切れ | `result` は `UNKNOWN`、理由は `BUSINESS_TARGET_DB_TIMEOUT` |
| 主キーの無い表の更新（`FULL` のカラムあり） | `FAILURE`・`BUSINESS_ROW_OP_NOT_ALLOWED` |
| 主キーの無い表の更新（`FULL` のカラムなし） | 残さない |
| 400（`TOO_LONG`）・403・定義が古い | 残さない |
| 主キーの値が 20,000 文字 | `detail` の長さが 16,384 以下、`keyTruncated: true` |
| どの行でも | 主キー以外の値（`name` など）が `detail` に無い |

### BIZ-056 書き込みのログ

対象DB の失敗を `code` に写す所で、WARN を1行だけ出します。キーは `purpose`（`WRITE`、保存前の確かめは `REFERENCE`）・`stage`（`BORROW`・`PRECHECK`・`WRITE`・`READ_RESULT`・`ROLLBACK_TO_SAVEPOINT`・`INSPECT`・`ROLLBACK`・`COMMIT` など）・`reason`・`sqlState`・`vendorCode`・`exceptionClass`（保存前の確かめは `budgetExceeded` も）。業務の失敗（同じ値・参照先に無い値・行が無い・2行以上）と 400 は WARN を出しません。名前・値・例外の文言は出しません。

## 8. 値の変換

### BIZ-057 DB の型と受け渡しの型の対応

受け渡しの型は、DSL の `dbType.name`（`06-dsl.md`）と、設定の対象DB の種類から決めます。型の名前は小文字にし、`(`から後ろを除いて比べます（ただし整数の型の `unsigned` と、`timestamp(n)`・`time(n)` の後ろの `with time zone`・`without time zone` は残す）。次の表を上から当て、最初に当たったものにします。

| 受け渡しの型 | MySQL・MariaDB | PostgreSQL |
|---|---|---|
| `BOOLEAN` | `bool`・`boolean`。`tinyint(1)`（型の名前に `(1)`）。`tinyint` でフォーム部品が `checkbox`・`switch`。`bit(1)`（長さは名前の `(n)`、無ければ DSL の `precision`、`length`、どれも無ければ 1） | `bool`・`boolean` |
| `BINARY` | 長さ 2 以上の `bit`。空間の型（`geometry`・`point`・`linestring`・`polygon`・`multipoint`・`multilinestring`・`multipolygon`・`geometrycollection`・`geomcollection`） | — |
| `DATETIME_TZ` | `timestamp` | `timestamptz`・`timestamp with time zone`（桁つき `timestamp(3) with time zone` を含む） |
| `DATETIME` | `datetime` | `timestamp`・`timestamp without time zone` |
| `TIME_TZ` | — | `timetz`・`time with time zone` |
| `TIME` | `time` | `time`・`time without time zone` |
| `STRING` | `char`・`varchar`・`nchar`・`nvarchar`・`text`・`tinytext`・`mediumtext`・`longtext`・`character`・`character varying`・`clob` | 同じ一覧（`bpchar` を含む） |
| `INTEGER` | `tinyint`・`smallint`・`mediumint`・`int`・`integer`（`unsigned` つきを含む） | `smallint`・`integer`・`int`・`int2`・`int4` |
| `BIG_INTEGER` | `bigint`（`unsigned` つきを含む） | `bigint`・`int8` |
| `DECIMAL` | `decimal`・`dec`・`fixed`・`numeric`・`float`・`double`・`double precision`・`real` | `numeric`・`decimal`・`real`・`double precision`・`float4`・`float8` |
| `DATE` | `date` | `date` |
| `BINARY` | `binary`・`varbinary`・`tinyblob`・`blob`・`mediumblob`・`longblob` | `bytea` |
| `OTHER` | 上のどれでもない型（`json`・`enum`・`set`・`year` など） | 上のどれでもない型（`json`・`jsonb`・`uuid`・`xml`・`interval`・配列など） |

- 対象DB の設定が無い・使えないとき（種類が分からないとき）は、3種類のそれぞれで決めた型が1つでも `BINARY` なら `BINARY`、3つとも同じならその型、違えば `OTHER` にします（狭める向き）。

**AC（BIZ-057）**

| DB | `dbType.name` | フォーム部品 | 受け渡しの型 |
|---|---|---|---|
| MySQL | `tinyint(1)` | text | `BOOLEAN` |
| MySQL | `tinyint` | checkbox | `BOOLEAN` |
| MySQL | `tinyint` | text | `INTEGER` |
| MariaDB | `bit(1)` | — | `BOOLEAN` |
| MariaDB | `bit(8)` | — | `BINARY` |
| MySQL | `int(10) unsigned` | — | `INTEGER`（符号なしの範囲） |
| MySQL | `timestamp` | — | `DATETIME_TZ` |
| PostgreSQL | `timestamp` | — | `DATETIME` |
| PostgreSQL | `timestamp(3) with time zone` | — | `DATETIME_TZ` |
| PostgreSQL | `timetz` | — | `TIME_TZ` |
| PostgreSQL | `character varying(20)` | — | `STRING` |
| PostgreSQL | `uuid` | — | `OTHER` |
| 未設定 | `timestamp` | — | `OTHER`（MySQL と PostgreSQL で違う） |
| 未設定 | `varchar(10)` | — | `STRING` |

### BIZ-058 型ごとの扱いのまとめ

| 受け渡しの型 | 値を読む | 一覧・詳細に返す | 検索 | 並べ替え | 入力 | 主キーに使う |
|---|---|---|---|---|---|---|
| `STRING` | ○（一覧 100・詳細 10,000 文字で切る） | ○ | `EQUALS`・`CONTAINS`・`CHOICE` | ○（先頭 100 文字） | ○ | ○ |
| `INTEGER`・`BIG_INTEGER`・`DECIMAL` | ○ | ○ | `EQUALS`・`RANGE`・`CHOICE` | ○ | ○ | ○ |
| `BOOLEAN` | ○ | ○ | `EQUALS`・`CHOICE` | ○ | ○ | ○ |
| `DATE`・`DATETIME`・`DATETIME_TZ`・`TIME`・`TIME_TZ` | ○ | ○ | `EQUALS`・`RANGE`・`CHOICE` | ○ | ○ | ○ |
| `OTHER` | ○（文字にして読み、切る） | ○ | 完全一致に使える型だけ `EQUALS`・`CHOICE` | × | ×（読み取りだけ） | 完全一致に使える型だけ |
| `BINARY` | ×（読まない） | ×（項目ごと出さない） | × | × | × | ×（`DETAIL` を許さない） |
| フォーム部品が `password` | ×（読まない） | ×（項目ごと出さない） | × | × | ○ | — |

### BIZ-059 値の表現（JSON）

要求と応答の値は、型によらず JSON の文字列か `null`（NULL）です。数・真偽値も文字列で受け渡します（`BIGINT`・`DECIMAL` の桁を失わないため）。

| 受け渡しの型 | 応答の形 | 要求で受け付ける形 |
|---|---|---|
| `STRING` | DB の値のまま | 任意の文字 |
| `INTEGER`・`BIG_INTEGER` | 10 進の整数（例 `-12`。先頭の `+`・0 を付けない） | 正規表現 `[+-]?[0-9]+` で、型の範囲内（BIZ-060） |
| `DECIMAL` | 指数を使わない 10 進（例 `1.50`。DB の小数の桁のまま） | 正規表現 `[+-]?([0-9]+(\.[0-9]*)?\|\.[0-9]+)`（指数・`,` は不可。`1.`・`.5` は可） |
| `BOOLEAN` | `true`・`false` | `true`・`false`（小文字の完全一致） |
| `DATE` | `YYYY-MM-DD` | `YYYY-MM-DD` |
| `DATETIME` | `YYYY-MM-DDTHH:mm:ss[.端数]`（DB の値のまま。変換しない） | ISO 8601 の時差の無い日時（`YYYY-MM-DDTHH:mm[:ss[.端数（1〜9 桁）]]`） |
| `DATETIME_TZ` | UTC にそろえた `YYYY-MM-DDTHH:mm:ss[.端数]+00:00` | 末尾が `Z`・`z`・`±hh:mm` の時差つき（UTC の時点に直す）。時差の無い形は UTC とみなす |
| `TIME` | `HH:mm:ss[.端数]` | `HH:mm[:ss[.端数]]` |
| `TIME_TZ` | `HH:mm:ss[.端数]±hh:mm`（DB に入っている時差のまま。UTC にそろえない。時差 0 は `+00:00`） | 時差つきは時差ごと保存する。時差の無い形は `+00:00` を付ける |
| `OTHER` | DB が文字にした値（PostgreSQL `CAST(… AS TEXT)`、MySQL・MariaDB `CAST(… AS CHAR)`） | 検索の値としてだけ受ける（書き込みは `NOT_ALLOWED`） |
| `BINARY` | 返さない | 受けない |

- 秒の端数: 応答の端数は、結果の列情報が示すその列の桁（0〜6）ちょうどで出します（末尾の 0 を落とさない。桁 0 は端数を付けない）。列情報が桁を返さないときは、値の桁のまま（末尾の 0 を出さない）です。端数を丸めません。
- 読んだ値の文字をそのまま更新・検索・主キー・参照の値に送り返しても、対象DB の値と行の特定は変わりません（往復）。

**AC（BIZ-059）**

| DB と型 | DB の値 | 応答の値 |
|---|---|---|
| PostgreSQL `numeric(10,2)` | 1.5 | `"1.50"` |
| MySQL `bigint unsigned` | 18446744073709551615 | `"18446744073709551615"` |
| PostgreSQL `timestamptz(6)` | 2026-01-01 09:00:00+09 | `"2026-01-01T00:00:00.000000+00:00"` |
| MySQL `datetime(3)` | 2026-03-08 02:30:00.120 | `"2026-03-08T02:30:00.120"` |
| MySQL `datetime`（桁 0） | 2026-03-08 02:30:00 | `"2026-03-08T02:30:00"` |
| PostgreSQL `timetz` | 10:00:00+05:45 | `"10:00:00+05:45"`（UTC に直さない） |
| PostgreSQL `boolean` | NULL | `null` |
| 要求 `DATETIME_TZ` | `2026-01-01T09:00:00+09:00` | 保存・比べる時点は `2026-01-01T00:00:00Z` |
| 要求 `DATETIME_TZ` | `2026-01-01T09:00:00`（時差なし） | UTC の 09:00 とみなす |
| 要求 `DECIMAL` | `1e3` | `INVALID_VALUE` |
| 要求 `BOOLEAN` | `TRUE` | `INVALID_VALUE` |

### BIZ-060 整数の範囲

型の名前（BIZ-057 の前処理の後）ごとに、要求の値を次の範囲で確かめます。範囲の外は、書き込みでは `OUT_OF_RANGE`、検索・主キーでは `INVALID_VALUE` です。

| 型の名前 | `unsigned` なし | `unsigned` つき |
|---|---|---|
| `tinyint` | −128〜255 | 0〜255 |
| `smallint` | −32,768〜65,535 | 0〜65,535 |
| `mediumint` | −8,388,608〜16,777,215 | 0〜16,777,215 |
| `int`・`integer` | −2,147,483,648〜4,294,967,295 | 0〜4,294,967,295 |
| `int2` | −32,768〜32,767 | — |
| `int4` | −2,147,483,648〜2,147,483,647 | — |
| `bigint` | −9,223,372,036,854,775,808〜18,446,744,073,709,551,615 | 0〜18,446,744,073,709,551,615 |
| `int8` | −9,223,372,036,854,775,808〜9,223,372,036,854,775,807 | — |

- `unsigned` の無い名前は、符号つきの下限と符号なしの上限を合わせた広い範囲で受けます（DSL の型の名前に符号の情報が無いことがあるため）。この範囲を通っても対象DB が受け付けない値（例 PostgreSQL `smallint` の 40000）は、DB の拒否として 409 `BUSINESS_SAVE_REJECTED`（書き込み）、400 `VALIDATION_FAILED`（`fieldErrors` なし。検索・主キー）になります（BIZ-066）。

**AC（BIZ-060）**

| 型 | 値 | 書き込みの結果 |
|---|---|---|
| `tinyint unsigned` | `255` | 受け付ける |
| `tinyint unsigned` | `256` | `OUT_OF_RANGE` |
| `tinyint unsigned` | `-1` | `OUT_OF_RANGE` |
| `tinyint` | `-128` | 受け付ける |
| `tinyint` | `-129` | `OUT_OF_RANGE` |
| `int4` | `2147483648` | `OUT_OF_RANGE` |
| `int8` | `9223372036854775807` | 受け付ける |
| `int8` | `9223372036854775808` | `OUT_OF_RANGE` |
| `bigint unsigned` | `18446744073709551616` | `OUT_OF_RANGE` |
| `int` | `99999999999999999999` | `OUT_OF_RANGE`（整数の形で範囲の外） |
| `int` | `12.0` | `INVALID_VALUE` |

### BIZ-061 小数

- `DECIMAL` は 10 進のまま扱い、浮動小数に直しません。`float`・`double`・`real` も `DECIMAL` として扱います（DSL に `precision` が無ければ桁を確かめない）。
- 桁の確かめは BIZ-044 です。サーバーは丸めず、DB が丸めたり拒んだりした結果に任せます（拒否は 409 `BUSINESS_SAVE_REJECTED`）。

### BIZ-062 真偽値

- 書き込みでは `true`・`false` だけを受け、DB にはドライバーの真偽値として渡します（MySQL・MariaDB の `tinyint(1)`・`bit(1)` には 1・0 で入る）。
- MySQL・MariaDB の真偽値は整数として読み、0 は `false`、1 は `true`、それ以外の値は「読めない値」（BIZ-065）です。PostgreSQL の `boolean` はそのまま読みます。

**AC（BIZ-062）**: MySQL の `tinyint(1)` の列に 2 が入った行を一覧で読むと 409 `BUSINESS_TARGET_DB_MISMATCH`。0・1・NULL だけなら `"false"`・`"true"`・`null`。

### BIZ-063 文字・`OTHER`・完全一致に使えない型

- `STRING` は文字数（コードポイント）で切ります（一覧 100・詳細 10,000）。切ったかは `truncatedColumns` で示します。主キーの値は切りません。
- `OTHER` は文字にして読み、`STRING` と同じく切ります。入力・並べ替えには使いません。
- 完全一致（`=`）に使えない型: PostgreSQL の `json`・`xml`・`point`・`line`・`lseg`・`box`・`path`・`polygon`・`circle`、MySQL の `json`（MariaDB は無し）。対象DB の種類が分からないときは3種類の一覧の和。これらは検索（`EQUALS`・`CHOICE`）と主キーに使いません。

### BIZ-064 バイナリ

`BINARY` の値は対象DB から読まず（SQL の選ぶ列に入れない）、応答に返しません（項目ごと出さない）。検索・並べ替え・入力・主キーに使いません。フォーム部品が `password` のカラムも、値を読まず返しません（画面は値の有無によらず伏せ字を出す。`08-ui.md`）。

### BIZ-065 読めない値

- 日時・時刻の型で、型として読めない値（MySQL・MariaDB のゼロの日付・日時 `0000-00-00 …`、`time` の 24 時間を超える値・負の値、PostgreSQL の `infinity`・`-infinity` など）は、そのセルだけ DB が送った文字のまま返します。ほかのセル・行は普通に読み、一覧全体を失敗させません。その文字を書き込み・検索・主キーの値として送ると、型として読めないため 400 `INVALID_VALUE` です（主キーの値が読めない行は、一覧には出ても詳細・更新・削除はできない）。
- 日時・時刻以外の型で、保存されている値を DSL の型で読めないとき（真偽値の 2 など）は、その要求全体を 409 `BUSINESS_TARGET_DB_MISMATCH` にします。

### BIZ-066 範囲の外と対象DB の拒否

| 状況 | 結果 |
|---|---|
| 書き込みで、型の範囲（BIZ-060）・DSL の `min`・`max` の外 | 400 `OUT_OF_RANGE` |
| 書き込みで、サーバーの確かめを通ったが対象DB が範囲の外・長さ・桁・日時の範囲（MySQL の `timestamp` の 2038 年の上限など）で拒んだ | 409 `BUSINESS_SAVE_REJECTED`（サーバーは上限の日時を決め打ちして先に断らない） |
| 検索・主キーで、型として読めない・範囲の外 | 400 `INVALID_VALUE` |
| 検索・主キーで、サーバーの確かめを通ったが対象DB が値の型の誤りを返した | 400 `VALIDATION_FAILED`（`fieldErrors` なし） |

## 9. 他テーブル参照（`REFERENCE`・`LOOKUP`）

DSL のカラムの `options` の `source` が `REFERENCE`（選択肢）か `LOOKUP`（参照ピッカー）のとき、そのカラムの値はほかのテーブル（参照先）の値です。DSL の書き方（参照先のテーブル・値のカラム・ラベルのカラム・ピッカーの検索の条件と一覧の列）は `06-dsl.md` です。

### BIZ-067 参照先の決め方

- 参照先は、参照元のカラムの DSL の `options` から引きます。参照先は参照元と同じスキーマのテーブルに限ります。要求で参照先の名前を受け取りません（参照先の API の本文は参照元のスキーマ・テーブル・カラムだけ）。
- 参照先の判定の材料（読めるカラム・型）は、参照元の判定で取った権限の写しから作り、取り直しません。

### BIZ-068 定義の応答の参照の項目（`reference`）

定義の API の `purpose` が `CREATE`・`UPDATE` のとき、`REFERENCE`・`LOOKUP` のカラムの `reference` に次を入れます（`VIEW` と参照でないカラムは `null`）。

| 項目 | 型 | 意味 |
|---|---|---|
| `kind` | 文字 | `REFERENCE`・`LOOKUP` |
| `status` | 文字 | `AVAILABLE`・`NO_PERMISSION`・`TOO_MANY` |
| `options` | `[{"value","label"}]` | `REFERENCE` で `AVAILABLE` のときだけ（ほかは項目を出さない）。0〜200 件 |
| `picker` | `{"searchFields":[…],"listColumns":[…]}` | `LOOKUP` で `AVAILABLE` のときだけ |
| `labelValueType` | 文字 | `AVAILABLE` のときだけ。参照先のラベルのカラムの受け渡しの型（画面が日時のラベルを書式にするのに使う） |

状態の決め方（上から当てる）:

1. 参照元のカラムが、その用途で入力できない（BIZ-038）→ `NO_PERMISSION`（参照先を読まない）。
2. 次のどれかに当たる → `NO_PERMISSION`: 参照先のテーブルが DSL に無い・主権限が `NONE`／値のカラムが読めない・`BINARY`・`password`／ラベルのカラムが読めない／（`LOOKUP`）一覧の列のどれかが読めない・使える検索の条件（BIZ-070）が1つも無い。
3. `LOOKUP` → `AVAILABLE`（対象DB を読まない）。
4. `REFERENCE` → 選択肢を読み（BIZ-069）、201 行目があれば `TOO_MANY`（選択肢を返さない）、無ければ `AVAILABLE`。

- `REFERENCE` を読むときだけ、読み取りの接続を1回借ります。同じ参照先（テーブル・値のカラム・ラベルのカラムの組）は1回だけ読みます。全体の締め切りは `reference-read-total`（既定 10 秒）で、最初の文の前に決め、文ごとの上限を `query-timeout.reference` と締め切りまでの残り（秒に切り上げ）の短い方にします（残りが 1 秒未満なら流さず時間切れ）。
- 読み取りに失敗したら残りを読まず、定義の取得ごと失敗にします（時間切れ・締め切り超え 503 `BUSINESS_TARGET_DB_TIMEOUT`、接続できない 503 `BUSINESS_TARGET_DB_UNAVAILABLE`、表・カラムが無い・読めない値 409 `BUSINESS_TARGET_DB_MISMATCH`）。
- 参照先を読めない利用者に、参照先のカラムの名前・型・値を明かしません（`NO_PERMISSION` の項目は `kind` と `status` だけ）。

### BIZ-069 `REFERENCE` の選択肢の読み方

- SQL: 値のカラムとラベルのカラムを選び、`WHERE 値 IS NOT NULL`（文字の型と `OTHER` は `AND CHAR_LENGTH(値) <= 10000` も）、固定の並び（ラベルの昇順 → 値の昇順 → 参照先の主キーの昇順。NULL は最後。文字の型は先頭 100 文字で並べる。ラベルが `BINARY`・`password` なら並びに使わない）、`LIMIT 201`（JDBC の取り出しの上限も 201）。件数の問い合わせはしません。
- 値は切らずに返し、ラベルは 100 文字で切ります。ラベルのカラムの値が NULL・`BINARY`・`password` のときは `label` を `null` にします。
- 同じ値（型つきの値として厳密に一致: 文字はコードポイントの完全一致で大文字と小文字・末尾の空白を区別、数は数として比べ `1.0` と `1` は同じ、時差つきは同じ時点）の2行目以降を落とし、最初の出現の順を保ちます。
- 201 行目があれば `TOO_MANY` とし、200 行までは返しません（候補の一部だけを見せない）。

### BIZ-070 `LOOKUP` のピッカーの情報

- `searchFields`: DSL のピッカーの検索の条件のうち、参照先で読めるカラムで、`BINARY`・`password` でなく、演算子が `EQUALS`（どの型でも）か `CONTAINS`（`STRING` だけ）のものを DSL の順に。`RANGE`・`CHOICE`・`IN` は使いません。各要素は `{"column","displayName","operator","valueType"}`。
- `listColumns`: DSL のピッカーの一覧の列を DSL の `order` の順に。各要素は `{"column","displayName","valueType"}`（`operator` なし）。
- 参照先のスキーマ名・テーブル名は載せません。

### BIZ-071 参照先の API の要求（`POST /api/tables/reference/rows`）

```json
{ "schema": "sales", "table": "orders", "column": "customer_id", "conditions": [ { "column": "name", "value": "山田" } ], "page": 1 }
```
```json
{ "schema": "sales", "table": "orders", "column": "customer_id", "value": "C-001" }
```

| 項目 | 型 | 意味 |
|---|---|---|
| `schema`・`table`・`column` | 文字 | 参照元のスキーマ・テーブル・カラム（必須） |
| `conditions` | `[{"column","value"}]` | ピッカーの検索の条件（検索のとき） |
| `page` | 数 | 検索のページの番号（検索のとき必須。1 から） |
| `value` | 文字 | ラベルを引く値（ラベルの1件読みのとき） |

次のどれかに当たる本文は、DSL を見る前に 400 `VALIDATION_FAILED`（`fieldErrors`・`definitionChanged` なし）にします。

- `schema`・`table`・`column` のどれかが無い。
- `conditions` と `value` の両方がある、またはどちらも無い。
- 条件の要素が null・`column` が無い・同じ `column` が2回。
- 空でない条件の値が1つも無い（条件の値の null は空として扱う）。
- 条件の値か `value` が 1,000 文字を超える。
- 検索で `page` が無い・整数の値でない・1〜1,000,000 の外（`value` のときは `page` を読まない）。
- 本文の知らない項目は無視します。

### BIZ-072 参照先の API の権限の判定

次のどれかに当たる要求は、すべて同じ 403 `ACCESS_DENIED`（`fieldErrors` なし）にします。名前・権限・DSL のどれが原因かを区別しません。

- DSL が適用されていない、参照元のスキーマ・テーブルが DSL に無い、参照元のテーブルの主権限が `NONE`。
- 参照元のカラムが無い・主権限が `FULL` でない・`REFERENCE`・`LOOKUP` の参照でない。
- 参照先が `AVAILABLE` でない（BIZ-068 の 2）。
- 検索で、参照が `REFERENCE`（検索は `LOOKUP` だけ）、または条件の `column` が使える検索の条件（BIZ-070）に無い（値の型より先に、すべての条件で確かめる）。
- ラベルの1件読みで、`value` を値のカラムの型として読めない、または当たる行が無い。

### BIZ-073 ピッカーの検索

- 値が空の条件は使いません。`EQUALS` の値を型として読めない → 400 `VALIDATION_FAILED`（`fieldErrors: [{"field": 条件のカラム, "reason": "INVALID_VALUE"}]`）。
- SQL: 条件（`EQUALS` は `=`、`CONTAINS` は BIZ-028 のエスケープつき `LIKE`）と、`値 IS NOT NULL`・値の長さ 10,000 文字以下を AND でつなぎ、固定の並び（BIZ-069）で `LIMIT 21 OFFSET (page − 1) × 20`。件数は数えません。
- 応答: `rows` は最大 20 件、`page` は要求の番号、`hasNext` は 21 行目があれば `true`。各行は `{"value": 値（切らない）, "label": ラベル（100 文字で切る。NULL・BINARY・password は null）, "cells": [一覧の列の値を listColumns の順に（null を含む。100 文字で切る）]}`。

### BIZ-074 ラベルの1件読み

- `REFERENCE`・`LOOKUP` の両方で使えます。`value` と一致する行を DB の比べ方（`値 = ?`）で探し、固定の並びの最初の1行のラベルを返します。
- 応答: `rows` はちょうど1件（`cells` は空の配列）、`page` は `null`、`hasNext` は `false`。当たる行が無ければ 403 `ACCESS_DENIED`（BIZ-072）。

**AC（BIZ-071〜BIZ-074）**

| 状況 | 期待 |
|---|---|
| `conditions` と `value` の両方 | 400、`fieldErrors` なし |
| `page: 0` の検索 | 400 |
| 条件の値がすべて空 | 400 |
| 参照元のカラムの主権限が `READ` | 403 `ACCESS_DENIED` |
| DSL が未適用 | 403 `ACCESS_DENIED`（404 にしない） |
| 参照先のテーブルの主権限が `NONE` | 403 `ACCESS_DENIED` |
| `REFERENCE` のカラムに検索 | 403 |
| 検索の条件に `searchFields` に無いカラムと、型の誤りの値が両方 | 403（400 より先） |
| `EQUALS`（`INTEGER`）に `abc` | 400、`fieldErrors: [{"field":"<そのカラム>","reason":"INVALID_VALUE"}]` |
| `CONTAINS` に `%` | `%` を含む行だけ |
| 参照先 45 行、`page: 2` | `rows` 20 件、`hasNext: true`。`page: 3` は 5 件、`hasNext: false` |
| 参照先 40 行ちょうど、`page: 2` | 20 件、`hasNext: false` |
| ラベルの1件読みで無い値 | 403 |
| ラベルの1件読みで `INTEGER` の値のカラムに `abc` | 403（問い合わせない） |
| 定義（`CREATE`）で `REFERENCE` の候補が 200 行 | `AVAILABLE`、`options` 200 件 |
| 同じく 201 行 | `TOO_MANY`、`options` の項目なし |
| 同じ値の行が2行 | `options` に1件 |
| 参照先の主権限が `NONE` | `{"kind":"REFERENCE","status":"NO_PERMISSION"}` だけ（`labelValueType` も無い） |
| 定義（`VIEW`） | `reference` は `null`、対象DB に接続しない |

### BIZ-075 保存前の参照の確かめ（作成・更新の ⑩）

作成・更新では、入力の検証（⑨）の後、書き込みの前に、参照のカラムの値を参照先で確かめます（外部キーの無い参照先も確かめる）。読むものが無ければ接続を借りません。読むものがあれば読み取りの接続を1回借り、全体の締め切り `reference-read-total` の中で、文ごとに `query-timeout.reference` と残りの短い方を上限にして順に読み、返してから書き込みの接続を借ります。

1. 確かめる値:
   - 作成: 本文に NULL でない値がある参照のカラムすべて。
   - 更新: まず同じ接続で更新前の行を主キーで読み（0 行 → 404 `BUSINESS_ROW_NOT_FOUND`、2行以上 → 409 `BUSINESS_ROW_NOT_UNIQUE`。参照の拒否より先）、本文に NULL でない値があり、更新前の値と違う（型つきの値として厳密に比べる。更新前が読めない・切られた値なら違うとみなす）参照のカラムだけ。
2. 確かめ方: 参照先が `AVAILABLE` でない、値を値のカラムの型として読めない → 「無い」。そうでなければ `値 = ?` で 201 行まで読み、最初の 200 行に型つきの値として厳密に一致する行があれば「ある」、無ければ「無い」。
3. 作成の必須の参照項目（作成で入力でき、NOT NULL の参照のカラム）は、先に参照先の状態を決めます（`REFERENCE` は選択肢と同じ読み方で 201 行目があれば `TOO_MANY`、`LOOKUP` は数えず `AVAILABLE`、読めなければ `NO_PERMISSION`）。そのカラムの空の誤り（`REQUIRED`・`NOT_NULL`・`INVALID_VALUE`）は ⑨ で保留し、次の表で決めます。

| 参照先の状態 | 本文の値 | 結果 |
|---|---|---|
| `NO_PERMISSION`・`TOO_MANY` | あり | 409、そのカラムに `REFERENCE_NOT_FOUND`（問い合わせない） |
| `NO_PERMISSION`・`TOO_MANY` | 空 | 409、そのカラムに `NOT_EDITABLE_NOT_NULL`（`field` はカラムの名前） |
| `AVAILABLE` | あり | 2 の確かめ |
| `AVAILABLE` | 空で、保留した誤りあり | 400、保留した誤り |
| `AVAILABLE` | 空で、保留した誤りなし | 確かめずに進む |

   - ⑨ でほかのカラムにも誤りがあれば、⑩ に進まず 400 にします。そのとき、参照先が `NO_PERMISSION` の必須の参照項目の保留した誤りは落とし、ほかの保留した誤りは元の位置で返します。
4. まとめ方（DSL のカラムの順で見る）: 失敗 → 行が無い → 400 → 409 の順に優先し、409 は「無い」と判定したカラムをすべて `fieldErrors`（`REFERENCE_NOT_FOUND`・`NOT_EDITABLE_NOT_NULL`）に並べて 409 `BUSINESS_REFERENCE_NOT_FOUND` にします。どれも無ければ書き込みに進みます。
5. 失敗: 読み取りの失敗・締め切り超えはその場で止め、時間切れ・締め切り超え 503 `BUSINESS_TARGET_DB_TIMEOUT`、接続できない 503 `BUSINESS_TARGET_DB_UNAVAILABLE`、表・カラムが無い 409 `BUSINESS_TARGET_DB_MISMATCH`。どれも保存されていません。
- 409 と ⑩ の失敗は監査に残します（BIZ-054。400 は残さない）。

**AC（BIZ-075）**

| 状況 | 期待 |
|---|---|
| 作成で `REFERENCE` の値が参照先に無い | 409 `BUSINESS_REFERENCE_NOT_FOUND`、そのカラムに `REFERENCE_NOT_FOUND`、行は増えない |
| 作成で参照の2つのカラムがどちらも参照先に無い | 409、2つとも `fieldErrors` に（DSL の順） |
| 作成で参照先を読めない利用者が値を送る | 409、`REFERENCE_NOT_FOUND`（読めない値と無い値を区別しない） |
| 作成で、NOT NULL の参照項目の参照先が 201 行、値は空 | 409 `BUSINESS_REFERENCE_NOT_FOUND`、`{"field":"<カラム>","reason":"NOT_EDITABLE_NOT_NULL"}` |
| 作成で、DSL で必須の参照項目（NOT NULL、参照先は読める）を送らない | 400 `VALIDATION_FAILED`、そのカラムに `REQUIRED` |
| 更新で参照のカラムを前と同じ値のまま送る（DB に外部キーの制約なし） | 確かめない（参照先から消えた値でも 200） |
| 更新で無い行を指す | 404 `BUSINESS_ROW_NOT_FOUND`（参照の拒否より先） |
| 参照先の値が大文字と小文字だけ違う（DB の照合順序は区別しない） | 「無い」として 409（型つきの値で厳密に比べる） |

## 10. 日時とタイムゾーン

### BIZ-076 保存は UTC の時点として扱う

- 時点を表す型（`DATETIME_TZ`: MySQL・MariaDB の `timestamp`、PostgreSQL の `timestamptz`）は、UTC の時点として読み書きします。対象DB の接続は、作るときにセッションのタイムゾーンを UTC にします（BIZ-004）。応答は UTC の `+00:00` の文字、要求の時差つきの値は UTC に直してから渡します。
- サーバーは JVM の既定のタイムゾーン（`user.timezone`）にも、対象DB のサーバーのタイムゾーンにも頼りません。JVM の既定のタイムゾーンを変えても、応答の値は変わりません。
- 時差を持たない日時（`DATETIME`）・日付・時刻は変換しません。`TIME_TZ` は DB に入っている時差のまま返します（UTC にそろえない）。比べるときだけ UTC に直します（BIZ-028）。
- 夏時間で存在しない時刻・2回ある時刻の判定は画面だけで行い、サーバーは時差つき（または UTC とみなした）時点として受けます。

**AC（BIZ-076）**: 3種類の対象DB で、`DATETIME_TZ` の列に `2026-03-31T15:00:00Z` を書き込み、読み直すと `2026-03-31T15:00:00+00:00`（端数の桁は列の桁）。JVM の既定のタイムゾーンを `Asia/Tokyo` と `UTC` にした2つの実行で同じ。`DATETIME` の列に `2026-03-31T15:00:00` を書くと、読み直しても `2026-03-31T15:00:00`。

### BIZ-077 表示のタイムゾーン

- 画面は、利用者の表示のタイムゾーンで `DATETIME_TZ` の値を表示し、入力を受けます。表示のタイムゾーンは、利用者の設定（`04-users.md`。ログイン中になったときに1回読む）に保存された名前を、ブラウザで解釈できればそれを使い、保存が無ければブラウザのタイムゾーン、保存された名前を解釈できなければブラウザのタイムゾーン（解釈できなかった印を付ける）、ブラウザの名前も解釈できなければ `UTC` にします。
- 変換は表示のタイムゾーンの名前を必ず明示に渡して行い、ブラウザの既定のタイムゾーン・ロケールを暗に使いません。
- 表示のタイムゾーンを読み込み中の間は、`DATETIME_TZ` の値（カラム・検索の項目・参照のラベル・ピッカーの列と条件）を持つ画面は表示を待ちます。読み込みに失敗したときは、`DATETIME_TZ` の値の代わりに「表示できない」短い文を出し、`DATETIME_TZ` の欄に入力させません（画面の文言は `08-ui.md`）。

### BIZ-078 画面での表示の形

| 受け渡しの型 | 画面での表示 |
|---|---|
| `DATETIME_TZ` | 表示のタイムゾーンの壁時計と時差 `YYYY-MM-DD HH:mm:ss[.端数] ±HH:mm`（時差に秒があれば `±HH:mm:ss`）。端数はサーバーが返した桁のまま。読めない値（BIZ-065 の DB の文字）と、表示のタイムゾーンに直した年が 0001〜9999 の外になる値は元の文字のまま |
| `DATETIME`・`DATE`・`TIME` | 変換せず、日付と時刻の区切りの `T` を空白にしただけ |
| `TIME_TZ` | 変換せず、末尾の `Z` だけ `+00:00` にする |

**AC（BIZ-078）**

| サーバーの値 | 表示のタイムゾーン | 表示 |
|---|---|---|
| `2026-03-31T15:00:00+00:00` | `Asia/Tokyo` | `2026-04-01 00:00:00 +09:00`（日付が変わる） |
| `2026-12-31T15:00:00.123000+00:00` | `Asia/Tokyo` | `2027-01-01 00:00:00.123000 +09:00` |
| `2028-02-28T18:15:00+00:00` | `Asia/Kathmandu` | `2028-02-29 00:00:00 +05:45` |
| `2026-03-08T10:00:00+00:00` | `America/New_York` | `2026-03-08 06:00:00 -04:00`（夏時間の後） |
| `2026-01-01T00:00:00+00:00` | `America/St_Johns` | `2025-12-31 20:30:00 -03:30` |
| `0000-00-00 00:00:00`（読めない値） | どれでも | `0000-00-00 00:00:00` |
| `2026-03-31T15:00:00`（`DATETIME`） | どれでも | `2026-03-31 15:00:00` |

### BIZ-079 画面での入力と送る値

- `DATETIME_TZ` の欄は、表示のタイムゾーンの壁時計 `YYYY-MM-DD HH:mm:ss[.端数 1〜6 桁]`（区切りは半角の空白1つ、最大 26 文字）を受け、UTC の時点（`…+00:00`）に直して送ります。編集の初めの値は、サーバーの値を表示のタイムゾーンの壁時計にしたもの（時差を除く）です。
  - 書式に合わない・暦に無い日付・UTC に直した年が 0001〜9999 の外 → 画面の誤り（送らない）。
  - 夏時間で存在しない時刻 → 画面の誤り（送らない）。
  - 夏時間で2回ある時刻 → 作成・更新と一致の検索では、2つの時差のどちらかを利用者に選ばせ、選ぶまで送らない。範囲の検索では、始まり（`from`）は先の時点、終わり（`to`）は後の時点に自動で決める。
- `DATETIME` の欄は変換せず、同じ書式と範囲だけを確かめ、区切りの空白を `T` にして送ります。初めの値はサーバーの値の `T` を空白にしたものです。
- 画面の誤りの種類は `DATE_TIME_FORMAT`（書式・範囲）・`DATE_TIME_GAP`（存在しない時刻）・`DATE_TIME_OVERLAP`（2回ある時刻で未選択）・`TIME_ZONE_UNAVAILABLE`（表示のタイムゾーンが無い）です（文言は `08-ui.md`）。誤りに入力の値を入れません。
- 読んだ値を変えずに保存し直しても、対象DB の値（端数の桁を含む）は変わりません。

**AC（BIZ-079）**

| 欄の型 | 表示のタイムゾーン | 入力 | 用途 | 送る値・結果 |
|---|---|---|---|---|
| `DATETIME_TZ` | `Asia/Tokyo` | `2026-04-01 00:00:00` | 作成 | `2026-03-31T15:00:00+00:00` 相当の UTC の時点 |
| `DATETIME_TZ` | `America/New_York` | `2026-03-08 02:30:00` | 作成 | `DATE_TIME_GAP`（送らない） |
| `DATETIME_TZ` | `America/New_York` | `2026-11-01 01:30:00` | 作成、未選択 | `DATE_TIME_OVERLAP`（送らない） |
| 同じ | 同じ | 同じ | 範囲の `from` | 先の時点（`-04:00` の 01:30 = UTC 05:30） |
| 同じ | 同じ | 同じ | 範囲の `to` | 後の時点（`-05:00` の 01:30 = UTC 06:30） |
| `DATETIME_TZ` | 読み込みに失敗 | 任意 | 任意 | `TIME_ZONE_UNAVAILABLE`（送らない） |
| `DATETIME_TZ` | `Asia/Tokyo` | `2026-02-30 00:00:00` | 作成 | `DATE_TIME_FORMAT` |
| `DATETIME_TZ` | `Asia/Tokyo` | `2026-04-01T00:00:00` | 作成 | `DATE_TIME_FORMAT`（区切りは空白） |
| `DATETIME` | どれでも | `2026-03-08 02:30:00.123456` | 作成 | `2026-03-08T02:30:00.123456`（変換しない） |
| `DATETIME_TZ` | `Asia/Tokyo` | 読んだ `…00.120000` の値を変えずに保存 | 更新 | 対象DB の値が変わらない |

## 11. 漏えいの防止

### BIZ-080 行の値を外へ出さない

- 業務データの行の値（主キーの値・参照の値とラベルを含む）を、アプリのログ（TRACE を含む）・トレースの属性・エラー応答に含めません（`project.md` の Forbidden）。監査に残すのは主キーの値（`detail`）だけです（BIZ-055）。
- 行の値・主キー・検索の値・書き込みの値は、メソッドの呼び出しの追跡（TRACE）でも出ません（追跡は引数と戻り値を宣言の型で一律に伏せる。`01-platform.md` の PLT-064）。値を数の型や列挙で宣言して層をまたいで渡しません（そのまま出るため）。
- エラー応答の `fieldErrors` はカラムの名前・理由・DSL の正規表現の文だけで、値を入れません。要求の名前が読めるカラムに無いときは名前も返しません（BIZ-012）。

### BIZ-081 例外の文言を出さない

- JDBC の例外・ドライバーの例外のメッセージ（行の値・接続先が入りうる）を、エラー応答にもアプリのログにも出しません。ログに出すのは段・理由・SQLState・業者のエラーの番号・例外のクラスの名前だけです（BIZ-017・BIZ-056）。
- 想定外の失敗は 500 にし、応答に内部の例外の情報を入れません（形は `02-errors-security.md`）。

**AC（BIZ-080・BIZ-081）**: 主キー `ID-SECRET-123`・カラムの値 `VALUE-SECRET-456` の行を、TRACE を有効にした状態で、詳細・更新・同じ値の作成（409）・無い行の削除（404）・型の誤り（400）・時間切れ（503）の要求に使ったとき、アプリのログ・トレースの属性・応答の本文のどこにも `VALUE-SECRET-456` が出ず、`ID-SECRET-123` は監査の `detail` にだけ出る。

## 12. 注（実装と補いの資料の食い違い・確かめきれなかった点）

- 楽観的な排他: 行ごとの楽観的な排他は実装されていません（要件 `aidlc/spaces/default/intents/261016-business-data-views/inception/requirements-analysis/requirements.md` の FR7.2 で「後から保存した人の値で上書き」と決め、範囲の外）。BIZ-053 は実装どおりに書きました。
- 整数の範囲: PostgreSQL の型の名前が `smallint`・`integer`・`bigint`（`int2`・`int4`・`int8` でない）のとき、サーバーの範囲の確かめは MySQL と同じ広い範囲（符号なしの上限まで）になり、PostgreSQL が受け付けない値は対象DB の拒否（409・400）になります（BIZ-060）。実装を正として書きました。
- `docs/target-db.md` は「待ちの上限は4つの問い合わせ」「通信の待ちは4つの上限の最大 + 5 秒」と書いていますが、実装は参照先（`reference`）を加えた5つの最大 + 5 秒です（BIZ-004）。実装を正としました。
- `restrictionReason`: 主キーの型（`BINARY`・完全一致に使えない型）で `DETAIL` を許さないときの理由の値は決まっておらず、`null` です（BIZ-022）。
- 要求の `DATETIME`・`TIME` の値は、秒を省いた形（`2026-01-01T10:00`）もサーバーが受け付けます（Java の ISO 8601 の読み取りのまま）。画面は秒まで付けて送ります。クローンでも同じ受け付けにするかは、この仕様では「受け付ける」としました（BIZ-059）。
- 確かめきれなかった点: 本文の JSON の形の誤り（JSON でない・`page` に文字・`values` に数）の応答は共通の変換に任せており、この文書では決めていません（`02-errors-security.md` の扱い）。`values` の値に JSON の数を送ったときに文字として受けるかは確かめていません。
