# 09 内部DB（表・列・制約・移行の順）

この文書は、MasterSmith の内部DB（利用者・認証・監査・DSL の管理・ロールとグループを保存する、アプリ専用の DB）の表と列、制約、移行（Flyway）の順、接続とロックの決まりを定めます。業務データを置く対象DB（MySQL・MariaDB・PostgreSQL）は扱いません（`07-business-data.md`）。

**この文書の規範の中心は「クローンが、現行のアプリが作った内部DB をそのまま引き継いで起動できること」です。** そのため、表・列・制約・索引の名前と型、移行の版の番号とファイルの内容は、現行と同じにします。

- 出どころ: `backend/src/main/resources/db/migration`（H2 用）・`backend/src/main/resources/db/migration-postgresql`（PostgreSQL 用）の V1〜V14、`backend/src/main/java/cherry/mastersmith` の各エンティティ・repository・store・`internaldb`・`common/persistence`、`backend/src/main/resources/application.yaml`。補いとして `docs/internal-db.md`・`docs/operations.md`・内部DB を PostgreSQL に対応させたとき（2026-11-14）の設計の記録（今は git の履歴にある）。
- 食い違いは実装を正とし、最後の「注」にまとめます。
- 用語:
  - **H2**: 組み込みの H2 Database（ファイル保存）。既定の内部DB。
  - **PostgreSQL**: 内部DB として選べる PostgreSQL（19 系）。
  - **時刻の型**: `TIMESTAMP WITH TIME ZONE`（PostgreSQL では `timestamptz`）。
  - **UTF-16 単位**: Java の `String.length()` で数える長さ。`VARCHAR(n)` の `n` は、H2・PostgreSQL とも Java の文字数（UTF-16 単位）で収まるかで判断される前提で長さを決めています。

## 1. 全体の決まり

### IDB-001 内部DB の種類と判断

内部DB は **H2（既定）** と **PostgreSQL** の2種類だけに対応します。種類は接続先の URL（設定 `spring.datasource.url`、環境変数 `MASTERSMITH_DB_URL`）の**先頭の文字列だけ**で決めます（前方一致・大文字と小文字を区別・前後の空白を取らない）。

| URL の先頭 | 種類 | 移行の置き場 | 接続のたびに流す文 |
|---|---|---|---|
| `jdbc:h2:` | H2 | `classpath:db/migration` | 無し |
| `jdbc:postgresql:` | PostgreSQL | `classpath:db/migration-postgresql` | `SET lock_timeout = '2s'` |
| 空・空白だけ | （判断できない） | — | 起動を止める（`EMPTY_URL`） |
| 上のどれでもない（例 `jdbc:mysql:`） | （対応しない） | — | 起動を止める（`UNSUPPORTED_KIND`） |

MySQL・MariaDB は内部DB として使えません（対象DB としては使えます）。

- AC-IDB-001-1: Given `MASTERSMITH_DB_URL` が `jdbc:h2:file:./data/mastersmith;DEFRAG_ALWAYS=TRUE`、When 起動する、Then H2 用の移行が当たり、INFO「Internal DB kind resolved」に `internalDbKind=H2` が出る。
- AC-IDB-001-2: Given `jdbc:postgresql://<ホスト>:5432/<DB>`、When 起動する、Then PostgreSQL 用の移行が当たり、`internalDbKind=POSTGRESQL` が出て、内部DB の接続で `SHOW lock_timeout` が `2s` を返す。
- AC-IDB-001-3: Given `jdbc:mysql://…`、When 起動する、Then 起動が止まり、ERROR「Internal DB startup failed」に `failureKind=UNSUPPORTED_KIND`・`settingName=spring.datasource.url`・`supportedKinds=H2,POSTGRESQL` が出て、URL の値は出ない。
- AC-IDB-001-4: Given 値が空白だけ、When 起動する、Then `failureKind=EMPTY_URL` で起動が止まる。

### IDB-002 スキーマの正本は移行

表は Flyway の移行だけで作り、変えます。ORM（現行は Hibernate）に表を作らせず、起動時に**エンティティと表の対応を検証**します（現行は `spring.jpa.hibernate.ddl-auto: validate`）。Flyway は起動時に移行を当て（`spring.flyway.enabled: true`）、適用済みの移行の検証を行います（`validate-on-migrate: true`）。失敗したら起動を止めます（IDB-038）。

- AC-IDB-002-1: Given 空の内部DB（H2・PostgreSQL のそれぞれ）、When 起動する、Then V1〜V14 が順に当たり、エンティティの検証が通ってアプリが起動する。
- AC-IDB-002-2: Given 適用済みの移行のファイルの内容を1文字変えたアプリ、When 既存の内部DB で起動する、Then 検証の失敗（`MIGRATION_VALIDATION_FAILED`）で起動が止まり、ログに版の番号が出る。

### IDB-003 移行のファイルは現行と同じ内容にする（データの引き継ぎの前提）

既存の内部DB には Flyway の履歴の表 `flyway_schema_history` があり、版ごとの**説明・スクリプトの名前・チェックサム**が入っています。クローンがこの内部DB を引き継いで起動するには、適用済みの移行の検証を通る必要があるため、次を規範とします。

1. 移行のファイルの名前は、現行と同じ28本（H2 用14本・PostgreSQL 用14本。5節の表）とする。名前の形は `V<番号>__<単位>_<内容>.sql`。
2. ファイルの中身は、現行のファイルと**同じ内容**にする（Flyway のチェックサムは行の内容から計算するため、コメント1文字の違いでも検証が失敗する。行末の改行の種類は問わないが、リポジトリでは LF にそろえる）。実際には、現行の28本をそのまま写して置く。
3. Flyway の履歴の表の名前は既定の `flyway_schema_history` のままにする。
4. 適用済みの移行は書き換えない。後で表を変えるときは、新しい版（V15 以降）を **H2 用と PostgreSQL 用の両方に、同じ番号・同じ説明で**足す（IDB-028）。

- AC-IDB-003-1: Given 現行のアプリ（V14 まで適用済み）が作った H2 の内部DB の複写、When クローンをその複写を相手に起動する、Then 新しい移行は当たらず（`migrationCount=0`）、検証が通って起動し、既存の利用者でログインできる。
- AC-IDB-003-2: Given 同じく PostgreSQL の内部DB、When クローンを起動する、Then AC-IDB-003-1 と同じ結果になる。
- AC-IDB-003-3: `flyway_schema_history` の版 1〜14 の `description` は、次の値と一致する: `u1 baseline`・`u2 user account`・`u2 authentication`・`u4 audit event`・`u4 dsl management`・`u4 dsl audit columns`・`u2 user preferences`・`u3 invitation`・`u1 user suspension`・`u3 group`・`u4 role`・`u4 role assignment`・`u2 business data audit columns`・`u2 display time zone`。

### IDB-004 名前は現行と同じにし、引用符で囲まない

表・列・名前付きの制約・索引の名前は、3節の表のとおりにします。名前は SQL の引用符で囲まずに作ります（H2 では大文字、PostgreSQL では小文字としてカタログに入る）。

アプリは、一意・外部キー・検査の制約の違反を**制約の名前**で見分けて応答の `code` を決めます（例: `uk_users_email` → メールアドレスの重なり、`uk_invitations_pending_email` → 同じ宛先の招待中、`uk_groups_name_key`・`uk_roles_name_key` → 名前の重なり、割り当ての主キー → 重ねての割り当て）。見分けは違反の文を大文字にして制約の名前（大文字）を含むかで行い、H2 と PostgreSQL の両方で同じ結果になります。応答の `code` は `04-users.md`・`05-roles.md` に従います。

名前の無い主キー（9つの表。3節で「名前なし」と書いたもの）は、DB が自動で付ける名前に任せ、規範にしません。

- AC-IDB-004-1: Given 空の内部DB に移行を当てた後、When カタログ（H2 の `INFORMATION_SCHEMA`、PostgreSQL の `pg_constraint`・`pg_indexes`）を読む、Then 3節の名前付きの制約（主キー・一意・外部キー・検査）と索引がすべて、同じ名前（大文字と小文字を区別しない）である。DB が自動で作るもの（名前の無い主キーの名前、外部キーのために H2 が作る索引、PostgreSQL の NOT NULL の制約など）は比べない。

### IDB-005 時刻は UTC の時点として保存する

時刻の列はすべて時刻の型（`TIMESTAMP WITH TIME ZONE`）で、**タイムゾーンに依存しない時点**（アプリの中では `java.time.Instant` 相当）として読み書きします。

- 実行する機械のタイムゾーン（現行は JVM の `-Duser.timezone=Asia/Tokyo`・compose の `TZ=Asia/Tokyo`）で、保存する時点が変わってはいけません。
- 行に保存される時差（オフセット）の値そのものは規範にしません。比べ・並べ替え・期限の判定は時点で行います。
- 「今」の時刻は注入できる時計から取り、DB の `CURRENT_TIMESTAMP` などを使いません（移行の中を除く。現行の移行は時刻の既定値を持たない）。

- AC-IDB-005-1: Given JVM のタイムゾーンを `Asia/Tokyo` と `UTC` にした2つのアプリが同じ内部DB を使う、When 一方が `2026-01-01T00:00:00Z` を保存し、もう一方が読む、Then 同じ時点 `2026-01-01T00:00:00Z` として読める。
- AC-IDB-005-2: 現行のアプリが保存した時刻の行を、クローンが同じ時点として読む（例: リフレッシュトークンの `expires_at` で有効・期限切れの判定が現行と同じ）。

### IDB-006 文字列の列の長さの考え方

利用者が入れる文字列の上限はアプリが**コードポイント**で数えます（`04-users.md` など）。列の長さは、上限のコードポイントがすべてサロゲートペア（絵文字など）でも収まるように、**上限の2倍の UTF-16 単位**にしています（例: 氏名 254 コードポイント → `VARCHAR(508)`、ロール・グループの名前 64 コードポイント → `VARCHAR(128)`）。名前の鍵（`name_key`）は小文字にして文字が増える分を見込み、さらに2倍（`VARCHAR(256)`）です。

列より長い値をアプリが書くことはありません（切り詰めの上限は各機能の文書）。

### IDB-007 列挙の値は文字列で保存する

列挙の値は、決まった綴りの文字列で保存します（3節の各列の「値」）。大文字・小文字の綴りは現行と同じにします（例: `users.language` は小文字の `ja`、`invitations.state` は大文字の `PENDING`）。DB の CHECK で値を縛っている列と、アプリだけで守る列があります（3節）。

### IDB-008 ID の採番

自動採番の ID（3節で「自動採番」と書いた列）は `BIGINT GENERATED BY DEFAULT AS IDENTITY` で、1 から増えます。アプリは採番した値を受け取って使い、値を自分で決めません。

- データを引き継いだときは、各表の採番が既存の最大値より後から続くこと（H2 のファイル・PostgreSQL の `pg_dump` の複写には採番の状態が入っている）。
- `login_attempt_states` の負の ID（-1〜-8）は採番ではなく、移行で入れる固定の行です（3.2節）。

- AC-IDB-008-1: Given 利用者が3人いる引き継いだ内部DB、When 新しい利用者を作る、Then `user_id` は既存のどの値とも重ならない。

## 2. 表の一覧

内部DB の表は次の14と、Flyway の履歴の表 `flyway_schema_history` です。

| 表 | 意味 | 足した版 | 列を足した版 | 主に使う機能（参照） |
|---|---|---|---|---|
| `users` | 利用者（登録の済んだ人） | V2 | V7・V9・V14 | `03-auth.md`・`04-users.md`・`05-roles.md` |
| `login_attempt_states` | ログインの連続失敗とロック | V3 | — | `03-auth.md` |
| `refresh_tokens` | リフレッシュトークン（ハッシュだけ） | V3 | — | `03-auth.md` |
| `audit_events` | 監査イベント（追記だけ） | V4 | V6・V7・V10・V13 | `02-errors-security.md`（監査の共通の形）と各機能 |
| `dsl_previews` | DSL のプレビュー（最大1行） | V5 | — | `06-dsl.md` |
| `dsl_applied_revisions` | DSL の適用の履歴 | V5 | — | `06-dsl.md`（適用中の DSL は `07-business-data.md` も読む） |
| `invitations` | 招待 | V8 | — | `04-users.md` |
| `groups` | グループ | V10 | — | `05-roles.md` |
| `group_members` | グループのメンバー | V10 | — | `05-roles.md` |
| `roles` | ロール | V11 | — | `05-roles.md` |
| `permission_settings` | ロールの権限の設定 | V11 | — | `05-roles.md`（判定は `07-business-data.md`） |
| `user_role_assignments` | 利用者へのロールの割り当て | V12 | — | `05-roles.md` |
| `group_role_assignments` | グループへのロールの割り当て | V12 | — | `05-roles.md` |
| `work_role_selections` | 利用者が選んだ作業ロール | V12 | — | `05-roles.md`（業務データの操作は `07-business-data.md`） |

## 3. 表ごとの定義

各表の列は、移行で足された順（物理の順）に並べます。「型」は H2 用の移行の書き方で、PostgreSQL で違うものは「PostgreSQL」の欄に書きます（型の対応は4節）。「NULL」は `不可`（NOT NULL）か `可`。「既定値」の `—` は既定値なし。「版」はその列を足した移行の版です。

### IDB-009 `users`（利用者）

登録の済んだ利用者を1人1行で持ちます。行を消す機能はありません（利用停止は `suspended`）。

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `user_id` | `BIGINT` 自動採番 | 同じ | 不可 | 採番 | V2 | 利用者 ID。主キー |
| `email` | `VARCHAR(254)` | 同じ | 不可 | — | V2 | メールアドレス。前後の空白を除き小文字にそろえた値。一意 |
| `password_hash` | `VARCHAR(100)` | 同じ | 不可 | — | V2 | パスワードのハッシュ（bcrypt の形式の文字列）。平文は保存しない |
| `admin_flag` | `BOOLEAN` | 同じ | 不可 | —（既定値なし） | V2 | 管理者の印。管理の領域の可否は今もこの列で決める（IDB-029） |
| `created_at` | 時刻の型 | `timestamptz` | 不可 | — | V2 | 利用者を作った時点 |
| `language` | `VARCHAR(2)` | 同じ | 不可 | `'ja'` | V7 | 表示の言語。値は `ja`・`en`（アプリが守る。CHECK なし） |
| `theme` | `VARCHAR(6)` | 同じ | 不可 | `'system'` | V7 | 外観。値は `light`・`dark`・`system`（アプリが守る） |
| `font_size` | `VARCHAR(2)` | 同じ | 不可 | `'md'` | V7 | 文字の大きさ。値は `sm`・`md`・`lg`（アプリが守る） |
| `display_name` | `VARCHAR(508)` | 同じ | 不可 | —（既定値なし） | V7 | 氏名（254 コードポイントまで）。V7 で既存の行には `email` の値を写した |
| `suspended` | `BOOLEAN` | 同じ | 不可 | `FALSE` | V9 | 利用停止の状態（`TRUE` が停止中） |
| `display_time_zone` | `VARCHAR(64)` | 同じ | 可 | — | V14 | 表示のタイムゾーンの IANA の名前。`NULL` は「ブラウザに合わせる」。名前の検証はアプリ（CHECK なし） |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `user_id` |
| `uk_users_email` | 一意 | `email`（違反はメールアドレスの重なり。`04-users.md`） |

参照される外部キー: `fk_refresh_tokens_user`・`fk_invitations_invited_by`・`fk_invitations_completed_user`・`fk_group_members_user`・`fk_user_role_assignments_user`・`fk_work_role_selections_user`。

- AC-IDB-009-1: Given `email` が `a@example.com` の行がある、When 同じ `email` の行を足す、Then 一意の違反（SQLState `23505`）になり、違反の文に `UK_USERS_EMAIL`（大文字にして比べる）が含まれる。
- AC-IDB-009-2: Given V6 まで当てた内部DB に `email` が `a@example.com` の行がある、When V7 を当てる、Then その行の `display_name` は `a@example.com`、`language`・`theme`・`font_size` は `ja`・`system`・`md` になる。
- AC-IDB-009-3: `language`・`theme`・`font_size`・`suspended` を指定せずに行を足すと、既定値（`ja`・`system`・`md`・`FALSE`）が入る（1つ前の版のアプリが書く行でも入る）。

### IDB-010 `login_attempt_states`（ログインの連続失敗とロック）

利用者ごとのログインの連続失敗の回数とロックの解除の時点を持ちます（判定は `03-auth.md`）。

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `subject_id` | `BIGINT` | 同じ | 不可 | — | V3 | 主キー。正の値は `users.user_id`、負の値（-1〜-8）はダミーの行 |
| `consecutive_failures` | `INT` | `integer` | 不可 | — | V3 | 連続失敗の回数（0 以上） |
| `locked_until` | 時刻の型 | `timestamptz` | 可 | — | V3 | ロックの解除の時点。`NULL` はロックなし |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `subject_id` |
| `ck_login_attempt_states_failures` | 検査 | `consecutive_failures >= 0` |

- **固定の行**: V3 で `subject_id` が -1〜-8 の8行（`consecutive_failures = 0`・`locked_until = NULL`）を入れます。存在しないメールアドレスでのログインの試みは、この8行のどれかに、利用者の行と同じ読み書き（排他つきの読み取りと更新）を行い、回数と種類をそろえます（`03-auth.md`）。ダミーの行は消しません。
- **外部キーなし**: ダミーの行を同じ表に置くため、`users` への外部キーを置きません。利用者の行は、利用者を作るのと同じトランザクションで作ります（無ければ作る形。現行は `MERGE INTO … WHEN NOT MATCHED THEN INSERT`）。

- AC-IDB-010-1: Given 空の内部DB に移行を当てた、When `login_attempt_states` を数える、Then 8行で、`subject_id` は -1〜-8。
- AC-IDB-010-2: `consecutive_failures` に -1 を書くと検査の違反になる。

### IDB-011 `refresh_tokens`（リフレッシュトークン）

ログインのたびに1行作ります。トークンの値は保存せず、SHA-256 のハッシュ（32 バイト）だけを保存します（`03-auth.md`）。

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `token_id` | `BIGINT` 自動採番 | 同じ | 不可 | 採番 | V3 | 主キー |
| `user_id` | `BIGINT` | 同じ | 不可 | — | V3 | 持ち主の利用者 ID |
| `token_hash` | `BINARY(32)` | `BYTEA` | 不可 | — | V3 | トークンの SHA-256（32 バイト。長さはアプリが守る） |
| `issued_at` | 時刻の型 | `timestamptz` | 不可 | — | V3 | 発行の時点 |
| `expires_at` | 時刻の型 | `timestamptz` | 不可 | — | V3 | 有効期限 |
| `revoked_at` | 時刻の型 | `timestamptz` | 可 | — | V3 | 無効にした時点。`NULL` は無効にしていない |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `token_id` |
| `uk_refresh_tokens_token_hash` | 一意 | `token_hash` |
| `fk_refresh_tokens_user` | 外部キー | `user_id` → `users(user_id)`（削除の指定なし） |
| `ix_refresh_tokens_expires_at` | 索引 | `expires_at`（期限での定期の削除） |
| `ix_refresh_tokens_user_id` | 索引 | `user_id`（利用者ごとの無効化） |

- 定期の削除: `expires_at` が「今 − 保存の長さ（既定 7 日、`MASTERSMITH_AUTH_REFRESH_TOKEN_CLEANUP_RETENTION`）」より前の行を、1回 1,000 行ずつ消します（既定は毎日 3:30。`03-auth.md`）。

### IDB-012 `audit_events`（監査イベント）

監査イベントを1件1行で**追記だけ**します。アプリは行を変更・削除しません。書く項目と種類の一覧は `02-errors-security.md`（監査の共通の形）と各機能の文書です。

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `audit_event_id` | `BIGINT` 自動採番 | 同じ | 不可 | 採番 | V4 | 主キー。追記の前に読み取りをしない |
| `occurred_at` | 時刻の型 | `timestamptz` | 不可 | — | V4 | 起きた時点 |
| `event_type` | `VARCHAR(32)` | 同じ | 不可 | — | V4 | 監査の種類（`02-errors-security.md`。どれも 32 字以内） |
| `result` | `VARCHAR(16)` | 同じ | 不可 | — | V4 | 結果。値は `SUCCESS`・`FAILURE`・`UNKNOWN`（業務データの書き込みの確定が分からない）の3つ（`02-errors-security.md`）。CHECK なし |
| `entered_email` | `VARCHAR(508)` | 同じ | 可 | — | V4 | 入力されたメールアドレス（254 コードポイントまで） |
| `failure_reason` | `VARCHAR(32)` | 同じ | 可 | — | V4 | 失敗の理由 |
| `source_ip` | `VARCHAR(45)` | 同じ | 不可 | — | V4 | 要求元の IP（IPv6 の最長の表記まで） |
| `user_agent` | `VARCHAR(1024)` | 同じ | 可 | — | V4 | User-Agent（512 コードポイントまで） |
| `request_path` | `VARCHAR(1024)` | 同じ | 可 | — | V4 | 要求のパス（512 コードポイントまで） |
| `trace_id` | `VARCHAR(64)` | 同じ | 可 | — | V4 | トレース ID |
| `actor_user_id` | `BIGINT` | 同じ | 可 | — | V6 | 操作した利用者 ID |
| `dsl_hash` | `VARCHAR(64)` | 同じ | 可 | — | V6 | DSL の識別（SHA-256 の16進数64文字） |
| `dsl_source` | `VARCHAR(16)` | 同じ | 可 | — | V6 | DSL の出どころ（`GENERATED`・`UPLOAD`・`PASTE`・`RESTORE`） |
| `rejection_kind` | `VARCHAR(32)` | 同じ | 可 | — | V6 | 受け付けなかった投入の理由の種類 |
| `target_user_id` | `BIGINT` | 同じ | 可 | — | V7 | 対象の利用者 ID |
| `target_invitation_id` | `BIGINT` | 同じ | 可 | — | V7 | 対象の招待 ID |
| `target_role_id` | `BIGINT` | 同じ | 可 | — | V10 | 対象のロール ID |
| `target_group_id` | `BIGINT` | 同じ | 可 | — | V10 | 対象のグループ ID |
| `detail` | `VARCHAR(16384)` | 同じ | 可 | — | V10 | 決めた型から作る JSON の文字列（16,384 UTF-16 単位まで。超える値は作らない。切り詰めない） |
| `target_schema` | `VARCHAR(255)` | 同じ | 可 | — | V13 | 業務データの操作の対象のスキーマ（DSL の名前） |
| `target_table` | `VARCHAR(255)` | 同じ | 可 | — | V13 | 業務データの操作の対象のテーブル（DSL の名前） |
| `work_role_id` | `BIGINT` | 同じ | 可 | — | V13 | 業務データの操作の作業ロール（無ければ `NULL`） |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `audit_event_id` |
| `ix_audit_events_occurred_at` | 索引 | `occurred_at`（日時での絞り込みに備える。追記の費用を増やさないため索引はこれだけ） |

- **参照の制約を置かない**: `actor_user_id`・`target_*_id`・`work_role_id` は、指す行（招待・グループ・ロールなど）が消えても監査の行を残すため、外部キー・索引・既定値を置きません。
- **入れないもの**: パスワード（平文・ハッシュ）・トークン・署名鍵・DSL の本文・対象DB の接続情報・業務データの行の値は、どの列にも入れません（`02-errors-security.md`）。業務データの主キーの値を `detail` に置くかどうかと形は `07-business-data.md` に従います。

### IDB-013 `dsl_previews`（DSL のプレビュー）

管理者全員で共有するプレビューを**最大1行**持ちます（`06-dsl.md`）。

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `preview_slot` | `INTEGER` | `integer` | 不可 | — | V5 | 主キー。値は常に `1` |
| `preview_id` | `UUID` | `uuid` | 不可 | — | V5 | プレビューの識別。置くたびに新しく振る。適用の要求はこの値で今のプレビューを指す |
| `yaml_bytes` | `BINARY LARGE OBJECT` | `BYTEA` | 不可 | — | V5 | DSL の本文。受け取ったバイト列のまま（最大 10MB は投入の上限で守る） |
| `dsl_hash` | `VARCHAR(64)` | 同じ | 不可 | — | V5 | 本文の SHA-256（16進数64文字） |
| `source` | `VARCHAR(16)` | 同じ | 不可 | — | V5 | 出どころ |
| `placed_by_user_id` | `BIGINT` | 同じ | 不可 | — | V5 | 置いた管理者の利用者 ID（外部キーなし） |
| `placed_at` | 時刻の型 | `timestamptz` | 不可 | — | V5 | 置いた時点 |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `preview_slot` |
| `ck_dsl_previews_slot` | 検査 | `preview_slot = 1` |
| `ck_dsl_previews_source` | 検査 | `source IN ('GENERATED', 'UPLOAD', 'PASTE', 'RESTORE')` |
| `uk_dsl_previews_preview_id` | 一意 | `preview_id` |

- 置き換えは「あれば更新・無ければ挿入」で行い、2つの要求が同時に最初の行を作ろうとして主キーが重なったときは、更新でやり直します（H2 と PostgreSQL の両方に通る書き方。`MERGE` や `ON CONFLICT` のどちらかの方言に頼らない）。
- 置いた人・適用した人は利用者 ID だけを持ち、`users` への外部キーを置きません（見つからなければ画面で「不明」と示す。`06-dsl.md`）。

- AC-IDB-013-1: `preview_slot = 2` の行を足すと検査の違反になる。
- AC-IDB-013-2: `source = 'OTHER'` の行を足すと検査の違反になる。
- AC-IDB-013-3: 10,485,760 バイトの本文を保存して読むと、バイト列が完全に一致する（H2・PostgreSQL の両方）。

### IDB-014 `dsl_applied_revisions`（DSL の適用の履歴）

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `sequence_no` | `BIGINT` 自動採番 | 同じ | 不可 | 採番 | V5 | 主キー。追加の順 |
| `revision_id` | `UUID` | `uuid` | 不可 | — | V5 | 版の識別 |
| `yaml_bytes` | `BINARY LARGE OBJECT` | `BYTEA` | 不可 | — | V5 | DSL の本文（プレビューの行から写す） |
| `dsl_hash` | `VARCHAR(64)` | 同じ | 不可 | — | V5 | 本文の SHA-256 |
| `source` | `VARCHAR(16)` | 同じ | 不可 | — | V5 | 出どころ |
| `applied_by_user_id` | `BIGINT` | 同じ | 不可 | — | V5 | 適用した管理者の利用者 ID（外部キーなし） |
| `applied_at` | 時刻の型 | `timestamptz` | 不可 | — | V5 | 適用した時点 |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `sequence_no` |
| `ck_dsl_applied_revisions_source` | 検査 | `source IN ('GENERATED', 'UPLOAD', 'PASTE', 'RESTORE')` |
| `uk_dsl_applied_revisions_revision_id` | 一意 | `revision_id` |

- **適用中の DSL**: `applied_at` が最も新しい1行（同じ時点なら `sequence_no` が大きい方）。
- **件数の上限**: 適用のたびに、`sequence_no` の新しい順に上限（既定 20、`MASTERSMITH_DSL_HISTORY_LIMIT`）を残して古い行を消します（`06-dsl.md`）。
- 適用は本文を読み直さず、プレビューの行を1文で写します（`INSERT … SELECT … FROM dsl_previews WHERE preview_id = ?`）。

- AC-IDB-014-1: Given `applied_at` が同じ2行（`sequence_no` が 5 と 6）、When 適用中の DSL を読む、Then `sequence_no = 6` の行になる。

### IDB-015 `invitations`（招待）

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `invitation_id` | `BIGINT` 自動採番 | 同じ | 不可 | 採番 | V8 | 主キー |
| `email` | `VARCHAR(254)` | 同じ | 不可 | — | V8 | 招待先のメールアドレス（前後の空白を除き小文字にそろえた値） |
| `language` | `VARCHAR(2)` | 同じ | 不可 | — | V8 | 招待の言語。値は `ja`・`en`（アプリが守る。CHECK なし） |
| `token_hash` | `BINARY(32)` | `BYTEA` | 不可 | — | V8 | 招待のトークンの SHA-256（32 バイト）。トークンそのものは保存しない |
| `invited_by_user_id` | `BIGINT` | 同じ | 不可 | — | V8 | 招待した管理者の利用者 ID |
| `invited_at` | 時刻の型 | `timestamptz` | 不可 | — | V8 | 招待した時点 |
| `expires_at` | 時刻の型 | `timestamptz` | 不可 | — | V8 | 有効期限（送り直しで新しくなる） |
| `send_result` | `VARCHAR(8)` | 同じ | 不可 | — | V8 | 招待メールの送信の結果。`PENDING`（送信中・結果不明。API では `FAILED` として返す）・`SENT`・`FAILED` |
| `state` | `VARCHAR(16)` | 同じ | 不可 | — | V8 | 招待の状態。`PENDING`・`COMPLETED`・`CANCELLED`・`REPLACED`。期限切れは保存せず時計で決める |
| `ended_at` | 時刻の型 | `timestamptz` | 可 | — | V8 | `PENDING` から終わった状態に移った時点（保存の期間の起点） |
| `completed_user_id` | `BIGINT` | 同じ | 可 | — | V8 | 登録の完了で作った利用者 ID |
| `pending_email` | `VARCHAR(254)` 生成列 | 生成列（`STORED`） | 可 | `CASE WHEN state = 'PENDING' THEN email END` | V8 | `state` が `PENDING` のときだけ `email`、それ以外は `NULL`。アプリは書かず、読みもしない |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `invitation_id` |
| `uk_invitations_token_hash` | 一意 | `token_hash` |
| `uk_invitations_pending_email` | 一意 | `pending_email`（同じメールアドレスの `PENDING` を常に1件に限る。`NULL` は重ねてよいため、終わった招待はいくつでも残る） |
| `ck_invitations_state` | 検査 | `state IN ('PENDING', 'COMPLETED', 'CANCELLED', 'REPLACED')` |
| `ck_invitations_send_result` | 検査 | `send_result IN ('PENDING', 'SENT', 'FAILED')` |
| `fk_invitations_invited_by` | 外部キー | `invited_by_user_id` → `users(user_id)`（削除の指定なし） |
| `fk_invitations_completed_user` | 外部キー | `completed_user_id` → `users(user_id)`（削除の指定なし） |

- H2 は条件つきの一意の索引を持たないため、生成列に一意の制約を付ける形にしています。PostgreSQL でも同じ列・同じ制約の名前にします（生成列は `STORED` だけ）。
- 定期の削除: 終わった招待（`COMPLETED`・`CANCELLED`・`REPLACED`）は `ended_at` から、期限切れの `PENDING` は `expires_at` から、保存の長さ（既定 90 日、`MASTERSMITH_INVITATION_RETENTION`）を過ぎた行を、まとめて消します（既定は毎日 3:45。`04-users.md`）。監査の行は消しません。

- AC-IDB-015-1: Given `email = 'b@example.com'`・`state = 'PENDING'` の行がある、When 同じ `email` の `PENDING` の行を足す、Then 一意の違反になり、違反の文に `UK_INVITATIONS_PENDING_EMAIL` が含まれる。
- AC-IDB-015-2: Given 同じ `email` の行が `CANCELLED` で2行ある、When `PENDING` の行を1行足す、Then 足せる。
- AC-IDB-015-3: `state` を `PENDING` から `COMPLETED` に変えると、その行の `pending_email` は `NULL` になる。

### IDB-016 `groups`（グループ）

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `group_id` | `BIGINT` 自動採番 | 同じ | 不可 | 採番 | V10 | 主キー |
| `name` | `VARCHAR(128)` | 同じ | 不可 | — | V10 | 正規化した名前（前後の空白を除き、1〜64 コードポイント、制御文字なし。`05-roles.md`） |
| `name_key` | `VARCHAR(256)` | 同じ | 不可 | — | V10 | 名前を言語に依らない小文字にした値（大文字と小文字を区別しない比べ用。全角と半角は変換しない）。アプリが作って保存する（生成列にしない） |
| `created_at` | 時刻の型 | `timestamptz` | 不可 | — | V10 | 作った時点 |
| `updated_at` | 時刻の型 | `timestamptz` | 不可 | — | V10 | 名前を変えた時点（メンバーの足し外しでは変えない） |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `group_id` |
| `uk_groups_name_key` | 一意 | `name_key`（大文字と小文字だけが違う名前は同じ名前） |

参照される外部キー: `fk_group_members_group`・`fk_group_role_assignments_group`（どちらも、参照が残るグループの削除を拒む）。

### IDB-017 `group_members`（グループのメンバー）

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `group_id` | `BIGINT` | 同じ | 不可 | — | V10 | グループ ID |
| `user_id` | `BIGINT` | 同じ | 不可 | — | V10 | 利用者 ID |
| `added_at` | 時刻の型 | `timestamptz` | 不可 | — | V10 | 足した時点（詳細のメンバーの並びに使う） |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| `pk_group_members` | 主キー | `(group_id, user_id)`（違反は「すでにメンバー」） |
| `fk_group_members_group` | 外部キー | `group_id` → `groups(group_id)`。削除の制限（H2 は `ON DELETE RESTRICT`、PostgreSQL は指定なし。4節） |
| `fk_group_members_user` | 外部キー | `user_id` → `users(user_id)`（削除の指定なし） |
| `ix_group_members_user_id` | 索引 | `user_id`（利用者が属するグループを1回で読む） |

### IDB-018 `roles`（ロール）

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `role_id` | `BIGINT` 自動採番 | 同じ | 不可 | 採番 | V11 | 主キー |
| `name` | `VARCHAR(128)` | 同じ | 不可 | — | V11 | 正規化した名前（グループと同じ規則。`05-roles.md`） |
| `name_key` | `VARCHAR(256)` | 同じ | 不可 | — | V11 | 名前の鍵（グループと同じ作り方） |
| `created_at` | 時刻の型 | `timestamptz` | 不可 | — | V11 | 作った時点 |
| `updated_at` | 時刻の型 | `timestamptz` | 不可 | — | V11 | 名前の変更・権限の保存・消す・取り込みの置き換えで更新する |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| （名前なし） | 主キー | `role_id` |
| `uk_roles_name_key` | 一意 | `name_key` |

参照される外部キー: `fk_permission_settings_role`・`fk_user_role_assignments_role`・`fk_group_role_assignments_role`。ロールを消すときは、同じトランザクションの中で、先にそのロールの `permission_settings` の行と、そのロールを指す `work_role_selections` の行を消します。割り当てが残っていれば消す前に断ります（`05-roles.md`。外部キーは最後の守り）。

### IDB-019 `permission_settings`（ロールの権限の設定）

ロールの、1つの対象（スキーマ・テーブル・カラム）への明示の設定を1行で持ちます。少なくとも1つの値が設定されている対象だけ行を持ちます（判定と意味は `05-roles.md`・`07-business-data.md`）。

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `role_id` | `BIGINT` | 同じ | 不可 | — | V11 | ロール ID |
| `schema_name` | `VARCHAR(256)` | 同じ | 不可 | — | V11 | 対象のスキーマの名前（DSL の名前。大文字と小文字を区別） |
| `table_name` | `VARCHAR(256)` | 同じ | 不可 | `''` | V11 | 対象のテーブルの名前。スキーマの行は空の文字列 |
| `column_name` | `VARCHAR(256)` | 同じ | 不可 | `''` | V11 | 対象のカラムの名前。スキーマ・テーブルの行は空の文字列 |
| `main_permission` | `VARCHAR(8)` | 同じ | 可 | — | V11 | 主権限。`NONE`・`READ`・`FULL`。`NULL` は「設定なし」 |
| `create_permission` | `BOOLEAN` | 同じ | 可 | — | V11 | 作成の補助権限。`TRUE` 可・`FALSE` 不可・`NULL` 設定なし。カラムの行は必ず `NULL` |
| `delete_permission` | `BOOLEAN` | 同じ | 可 | — | V11 | 削除の補助権限。値の意味は `create_permission` と同じ |
| `updated_at` | 時刻の型 | `timestamptz` | 不可 | — | V11 | 書いた時点 |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| `pk_permission_settings` | 主キー | `(role_id, schema_name, table_name, column_name)`。先頭の3列で木の1階層の範囲を読む |
| `ck_permission_settings_any` | 検査 | `main_permission IS NOT NULL OR create_permission IS NOT NULL OR delete_permission IS NOT NULL` |
| `ck_permission_settings_level` | 検査 | `table_name <> '' OR column_name = ''`（カラムはテーブルの下だけ） |
| `ck_permission_settings_column_aux` | 検査 | `column_name = '' OR (create_permission IS NULL AND delete_permission IS NULL)` |
| `ck_permission_settings_main` | 検査 | `main_permission IS NULL OR main_permission IN ('NONE', 'READ', 'FULL')` |
| `fk_permission_settings_role` | 外部キー | `role_id` → `roles(role_id)`。削除の制限（H2 は `ON DELETE RESTRICT`、PostgreSQL は指定なし） |

- 対象の名前は DSL への参照を持ちません。今の DSL に無い対象の設定も、名前で残ります（`05-roles.md`）。DSL の名前は1文字以上のため、空の文字列は「下の階層なし」を表し、実の名前と重なりません。
- 名前は 1〜128 コードポイントのため、列は 256 UTF-16 単位です。

- AC-IDB-019-1: 3つの値がすべて `NULL` の行を足すと、`ck_permission_settings_any` の違反になる。
- AC-IDB-019-2: `table_name = ''`・`column_name = 'c'` の行を足すと、`ck_permission_settings_level` の違反になる。
- AC-IDB-019-3: `column_name = 'c'`・`create_permission = TRUE` の行を足すと、`ck_permission_settings_column_aux` の違反になる。
- AC-IDB-019-4: `main_permission = 'WRITE'` の行を足すと、`ck_permission_settings_main` の違反になる。

### IDB-020 `user_role_assignments`（利用者へのロールの割り当て）

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `role_id` | `BIGINT` | 同じ | 不可 | — | V12 | ロール ID |
| `user_id` | `BIGINT` | 同じ | 不可 | — | V12 | 利用者 ID |
| `assigned_at` | 時刻の型 | `timestamptz` | 不可 | — | V12 | 割り当てた時点 |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| `pk_user_role_assignments` | 主キー | `(role_id, user_id)`（違反は重ねての割り当て） |
| `fk_user_role_assignments_role` | 外部キー | `role_id` → `roles(role_id)`。削除の制限 |
| `fk_user_role_assignments_user` | 外部キー | `user_id` → `users(user_id)`。削除の制限 |
| `ix_user_role_assignments_user_id` | 索引 | `user_id`（利用者の ID からの読み取り） |

### IDB-021 `group_role_assignments`（グループへのロールの割り当て）

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `role_id` | `BIGINT` | 同じ | 不可 | — | V12 | ロール ID |
| `group_id` | `BIGINT` | 同じ | 不可 | — | V12 | グループ ID |
| `assigned_at` | 時刻の型 | `timestamptz` | 不可 | — | V12 | 割り当てた時点 |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| `pk_group_role_assignments` | 主キー | `(role_id, group_id)` |
| `fk_group_role_assignments_role` | 外部キー | `role_id` → `roles(role_id)`。削除の制限 |
| `fk_group_role_assignments_group` | 外部キー | `group_id` → `groups(group_id)`。削除の制限 |
| `ix_group_role_assignments_group_id` | 索引 | `group_id`（グループの ID からの読み取り） |

### IDB-022 `work_role_selections`（作業ロールの選択）

利用者が選んだ作業ロールを、1人1行で保存します（`05-roles.md`）。

| 列 | 型 | PostgreSQL | NULL | 既定値 | 版 | 意味・値 |
|---|---|---|---|---|---|---|
| `user_id` | `BIGINT` | 同じ | 不可 | — | V12 | 利用者 ID |
| `role_id` | `BIGINT` | 同じ | 不可 | — | V12 | 選んだロールの ID。ロールへの外部キーを置かない（割り当ての外のロール・消えたロールを指しうる。そのときは読むときに最初のロールに読み替える。`05-roles.md`） |
| `updated_at` | 時刻の型 | `timestamptz` | 不可 | — | V12 | 選んだ時点 |

| 制約・索引 | 種類 | 内容 |
|---|---|---|
| `pk_work_role_selections` | 主キー | `user_id`（1人1行。同じ利用者の初めての切り替えが重なったときの最後の守り） |
| `fk_work_role_selections_user` | 外部キー | `user_id` → `users(user_id)`。削除の制限 |

- 書き込みは「あれば更新・無ければ挿入」で、主キーの重なりは更新でやり直します（`dsl_previews` と同じ書き方。IDB-013）。

### IDB-023 外部キーと、外部キーを置かない参照の一覧

| 外部キー | 子 → 親 | H2 の削除の指定 | PostgreSQL の削除の指定 |
|---|---|---|---|
| `fk_refresh_tokens_user` | `refresh_tokens.user_id` → `users` | 無し | 無し |
| `fk_invitations_invited_by` | `invitations.invited_by_user_id` → `users` | 無し | 無し |
| `fk_invitations_completed_user` | `invitations.completed_user_id` → `users` | 無し | 無し |
| `fk_group_members_group` | `group_members.group_id` → `groups` | `ON DELETE RESTRICT` | 無し |
| `fk_group_members_user` | `group_members.user_id` → `users` | 無し | 無し |
| `fk_permission_settings_role` | `permission_settings.role_id` → `roles` | `ON DELETE RESTRICT` | 無し |
| `fk_user_role_assignments_role` | `user_role_assignments.role_id` → `roles` | `ON DELETE RESTRICT` | 無し |
| `fk_user_role_assignments_user` | `user_role_assignments.user_id` → `users` | `ON DELETE RESTRICT` | 無し |
| `fk_group_role_assignments_role` | `group_role_assignments.role_id` → `roles` | `ON DELETE RESTRICT` | 無し |
| `fk_group_role_assignments_group` | `group_role_assignments.group_id` → `groups` | `ON DELETE RESTRICT` | 無し |
| `fk_work_role_selections_user` | `work_role_selections.user_id` → `users` | `ON DELETE RESTRICT` | 無し |

どの外部キーも、参照の残る親の行の削除を拒みます（連鎖の削除・`NULL` にする指定は使わない）。

外部キーを置かない参照（指す行が消えても子の行を残す、または同じ表にダミーの行を置くため）:

| 列 | 指す先 | 理由 |
|---|---|---|
| `login_attempt_states.subject_id` | `users.user_id` | 負の ID のダミーの行を同じ表に置く |
| `audit_events.actor_user_id`・`target_user_id`・`target_invitation_id`・`target_role_id`・`target_group_id`・`work_role_id` | 各表の ID | 追記だけの記録で、指す行が消えても残す |
| `dsl_previews.placed_by_user_id`・`dsl_applied_revisions.applied_by_user_id` | `users.user_id` | 見つからなければ「不明」と示す |
| `work_role_selections.role_id` | `roles.role_id` | 割り当ての外・消えたロールを指しうる |

- AC-IDB-023-1: Given メンバーが1人いるグループ、When そのグループの行を消す、Then 外部キーの違反（SQLState `23503`）になり、違反の文に `FK_GROUP_MEMBERS_GROUP` が含まれる（H2・PostgreSQL とも）。
- AC-IDB-023-2: Given 利用者に割り当てのあるロール、When ロールの行を消す、Then 外部キーの違反（`23503`）になり、違反の文に `FK_USER_ROLE_ASSIGNMENTS_ROLE` が含まれる。

## 4. H2 と PostgreSQL の型の対応と方言の差

### IDB-024 型の対応

| H2 用の移行の書き方 | PostgreSQL 用の移行の書き方 | PostgreSQL のカタログの型 | 使う列 |
|---|---|---|---|
| `BIGINT GENERATED BY DEFAULT AS IDENTITY` | 同じ | `bigint`（identity） | 自動採番の ID |
| `BIGINT`・`INT`・`INTEGER` | 同じ | `bigint`・`integer` | — |
| `VARCHAR(n)` | 同じ | `character varying(n)` | — |
| `BOOLEAN` | 同じ | `boolean` | — |
| `UUID` | 同じ | `uuid` | `dsl_*` の識別 |
| `TIMESTAMP WITH TIME ZONE` | 同じ | `timestamp with time zone` | 時刻の列すべて |
| `BINARY(32)` | `BYTEA` | `bytea` | `refresh_tokens.token_hash`・`invitations.token_hash` |
| `BINARY LARGE OBJECT` | `BYTEA` | `bytea` | `dsl_previews.yaml_bytes`・`dsl_applied_revisions.yaml_bytes` |
| 生成列 `GENERATED ALWAYS AS (…)` | `GENERATED ALWAYS AS (…) STORED` | 生成列（stored） | `invitations.pending_email` |

- バイナリの4列は、H2 と PostgreSQL で**1つの写し方**で読み書きします（DB の種類で分岐しない）。現行は、DSL の本文の2列を `@JdbcTypeCode(SqlTypes.LONG32VARBINARY)`（`@Lob` を使わない。`@Lob` は PostgreSQL で `oid` を期待して検証が失敗する）、ハッシュの2列を `@JdbcTypeCode(SqlTypes.BINARY)`・長さ 32 で写しています（参考。写し方の名前は規範ではない）。
- PostgreSQL の `bytea` に長さの CHECK は足しません（名前付きの制約の集まりを H2 と同じにするため。32 バイトはアプリが守る）。

### IDB-025 PostgreSQL 用の移行の書き換えはこの4つだけ

PostgreSQL 用の移行は、H2 用の文のうち次だけを書き換え、それ以外は H2 用と同じ文にします（コメントは PostgreSQL 用の注を足し、H2 だけに当たる注を除いている。ファイルの内容は IDB-003 のとおり現行と同じにする）。

1. `BINARY(32)` → `BYTEA`（V3・V8）
2. `BINARY LARGE OBJECT` → `BYTEA`（V5）
3. 生成列に `STORED` を付ける（V8。PostgreSQL は `STORED` でないと生成列に一意の制約を付けられない）
4. 外部キーの `ON DELETE RESTRICT` を書かない（V10・V11・V12 の7つ）。理由: PostgreSQL の `ON DELETE RESTRICT` は違反を SQLState `23001` で返し、制約の名前を取れずに想定外の失敗に分かれる。指定なし（`NO ACTION`）なら `23503` で制約の名前が取れ、H2 と同じ応答になる。今のアプリは遅らせた確かめ（`DEFERRABLE`）を使わないため、1文の中の振る舞いは H2 と同じ。

V1・V2・V4・V6・V7・V9・V13・V14 は、PostgreSQL 用も H2 用と同じ内容のファイルです。

- AC-IDB-025-1: PostgreSQL 用の14本の、コメント（`--` の行）を除いた文の中に、`ON DELETE`・`BINARY(`・`BINARY LARGE OBJECT` の文字列が無い。
- AC-IDB-025-2: 同じ版の H2 用と PostgreSQL 用のファイルは、同じ表・名前付きの制約・索引の名前を作る。

### IDB-026 SQL の書き方は両方に通る形にする

内部DB へのアプリの SQL は、H2 と PostgreSQL の**両方にそのまま通る**書き方にし、DB の種類で文を分けません。現行で使っている書き方:

| 用途 | 書き方 |
|---|---|
| 件数を限った削除 | `DELETE FROM t WHERE id IN (SELECT id FROM t WHERE … ORDER BY id FETCH FIRST ? ROWS ONLY)` |
| 無ければ作る（`login_attempt_states`） | `MERGE INTO … USING (VALUES (CAST(? AS BIGINT))) s(id) ON … WHEN NOT MATCHED THEN INSERT …`（PostgreSQL 15 以上） |
| あれば更新・無ければ挿入（`dsl_previews`・`work_role_selections`） | 更新 → 0 行ならセーブポイントを張って挿入 → 一意の違反（SQLState `23505`、違反の文にその表の名前を含む）ならセーブポイントまで戻して更新をやり直す |
| 型の明示 | 位置の引数に `CAST(? AS UUID)`・`CAST(? AS BIGINT)`・`CAST(? AS TIMESTAMP WITH TIME ZONE)` |
| 行の排他の読み取り | `SELECT … FOR UPDATE`（ORM のロックの指定と待ちの上限のヒント。IDB-034） |
| 排他を持つ行を飛ばす | `FOR UPDATE SKIP LOCKED`（ログインのダミーの行。IDB-010） |

利用者の検索（大文字と小文字を区別しない部分一致）は、日常の入力では H2 と PostgreSQL で同じ結果ですが、Unicode の次の3つの端だけが違います（既知の差として認める）: 点付きの大文字の `İ` が検索語 `i` に PostgreSQL では当たる、語末のシグマ `ς` と `σ` を H2 は同じ文字として扱う、`ǅ` が検索語 `ǆ` に PostgreSQL では当たる。

## 5. 移行（Flyway）の順

### IDB-027 版の一覧

置き場は H2 用が `backend/src/main/resources/db/migration`、PostgreSQL 用が `backend/src/main/resources/db/migration-postgresql` で、同じ名前のファイルを1組ずつ持ちます。版の番号は 1 から欠けなく続きます。

| 版 | ファイルの名前 | 足したもの | 既存の行への作用 | PostgreSQL 用の差 |
|---|---|---|---|---|
| V1 | `V1__u1_baseline.sql` | 何も作らない（コメントだけ。移行の流れが当たることを確かめる基準線） | — | 無し |
| V2 | `V2__u2_user_account.sql` | 表 `users`（`user_id`・`email`・`password_hash`・`admin_flag`・`created_at`）、`uk_users_email` | — | 無し |
| V3 | `V3__u2_authentication.sql` | 表 `login_attempt_states`・`ck_login_attempt_states_failures`、ダミーの8行（-1〜-8）、表 `refresh_tokens`・`uk_refresh_tokens_token_hash`・`ix_refresh_tokens_expires_at`・`ix_refresh_tokens_user_id`・`fk_refresh_tokens_user` | 行を8行入れる | `token_hash` が `BYTEA` |
| V4 | `V4__u4_audit_event.sql` | 表 `audit_events`（`audit_event_id`〜`trace_id` の10列）、`ix_audit_events_occurred_at` | — | 無し |
| V5 | `V5__u4_dsl_management.sql` | 表 `dsl_previews`（`ck_dsl_previews_slot`・`ck_dsl_previews_source`・`uk_dsl_previews_preview_id`）、表 `dsl_applied_revisions`（`ck_dsl_applied_revisions_source`・`uk_dsl_applied_revisions_revision_id`） | — | `yaml_bytes` が `BYTEA` |
| V6 | `V6__u4_dsl_audit_columns.sql` | `audit_events` に `actor_user_id`・`dsl_hash`・`dsl_source`・`rejection_kind`（どれも `NULL` 可） | 既存の行は `NULL` | 無し |
| V7 | `V7__u2_user_preferences.sql` | `users` に `language`・`theme`・`font_size`（既定値つき・必須）、`display_name`（必須）。`audit_events` に `target_user_id`・`target_invitation_id` | `users.display_name` に `email` を写してから必須にする | 無し |
| V8 | `V8__u3_invitation.sql` | 表 `invitations`（生成列 `pending_email`、`uk_invitations_token_hash`・`uk_invitations_pending_email`・`ck_invitations_state`・`ck_invitations_send_result`）、`fk_invitations_invited_by`・`fk_invitations_completed_user` | — | `token_hash` が `BYTEA`、生成列に `STORED` |
| V9 | `V9__u1_user_suspension.sql` | `users` に `suspended`（既定 `FALSE`・必須） | 既存の行は `FALSE` | 無し |
| V10 | `V10__u3_group.sql` | 表 `groups`（`uk_groups_name_key`）、表 `group_members`（`pk_group_members`）、`fk_group_members_group`・`fk_group_members_user`・`ix_group_members_user_id`。`audit_events` に `target_role_id`・`target_group_id`・`detail` | 既存の行は `NULL` | `ON DELETE RESTRICT` なし |
| V11 | `V11__u4_role.sql` | 表 `roles`（`uk_roles_name_key`）、表 `permission_settings`（`pk_permission_settings` と検査の4つ）、`fk_permission_settings_role` | — | `ON DELETE RESTRICT` なし |
| V12 | `V12__u4_role_assignment.sql` | 表 `user_role_assignments`・`group_role_assignments`・`work_role_selections` と、その主キー・外部キー5つ・索引2つ | — | `ON DELETE RESTRICT` なし |
| V13 | `V13__u2_business_data_audit_columns.sql` | `audit_events` に `target_schema`・`target_table`・`work_role_id` | 既存の行は `NULL` | 無し |
| V14 | `V14__u2_display_time_zone.sql` | `users` に `display_time_zone`（`NULL` 可） | 既存の行は `NULL`（ブラウザに合わせる） | 無し |

V7 の手順（既存の行を壊さずに必須の列を足す形）: (1) 表示の設定の3列を既定値つき・必須で足す → (2) `display_name` を `NULL` 可で足す → (3) `UPDATE users SET display_name = email` → (4) `display_name` を必須にする → (5) `audit_events` に2列を足す。

- AC-IDB-027-1: Given 空の内部DB、When 移行を当てる、Then `flyway_schema_history` に版 1〜14 の14行が成功（`success = TRUE`）で入り、2節の14の表がある。
- AC-IDB-027-2: Given 版 N（1 ≤ N ≤ 13）まで当てた内部DB に、その版までの表へ行を入れてある、When 残りの版を当てる、Then すべて通り、入れてあった行は消えず、足した列は上の表の「既存の行への作用」のとおりの値になる。
- AC-IDB-027-3: H2 と PostgreSQL のそれぞれに空から V1〜V14 を当てた結果の、表の名前・列の名前・列の NULL の可否・既定値・名前付きの制約と索引は、4節の型の対応を除いて同じになる。

### IDB-028 移行の足し方の決まり

- 前進だけ: 適用済みの移行のファイルを書き換えず、消さず、版を戻す移行（undo）を持ちません。
- 1つ前の版のアプリが動くこと（後方互換）: 新しい移行は、1つ前の版のアプリが新しいスキーマのままで起動・動作できる形にします（表・`NULL` 可の列・既定値つきの必須の列を足す。列の削除・名前の変更・型を狭める変更を同じ版で行わない）。IDB-029 の二段を使います。
- 両方の置き場に同じ版で足す: 1つの変更で、H2 用と PostgreSQL 用の両方に、同じ番号・同じ説明のファイルを足します。片方だけの版を作りません。
- 部分適用の扱い: H2 は DDL を巻き戻せないため、移行が途中で失敗すると一部だけ当たった状態が残りえます。そのときは起動を止め（IDB-038）、配備の前に取った内部DB の複写から戻します（`01-platform.md` の配備と戻し）。

- AC-IDB-028-1: Given V15 を H2 用にだけ足した作り、When ビルドの検査を流す、Then 2つの置き場の版の組の突き合わせが失敗する（クローンも同じ突き合わせの検査を持つ）。

## 6. 広げてから縮める二段と、残している列

### IDB-029 広げてから縮める二段

権限などのデータの形を変えるときは、2つの段に分けます。

1. **広げる**: 新しい表・列を足し、前の版のアプリが使う列は消さずに残す。行を移す移行がある場合は、移行の後も前の版が使う列が一貫して読めること（前の版へ戻したときの権限が、戻す直前の割り当てと一致すること）を確かめる。
2. **縮める**（後の別の版）: 前の版がその列を読まないことを先に配備で確かめ、列を消す移行を別の配備に分ける。縮めた後は1つ前の版のアプリへ戻せないため、戻しは配備の前の内部DB の複写を戻す形とし、失うもの（その後のデータと監査の行）を手順に書く。

現行の V10〜V14 は、どれも「広げる」側だけです。

### IDB-030 `users.admin_flag` は残し、今も使う

V11・V12 でロールと割り当ての表を足しましたが、`users.admin_flag` から行を移していません。**管理の領域（利用者の管理・DSL の管理・ロールとグループの管理など）を使えるかの判断は、今も `users.admin_flag` と `users.suspended` で行います**（`03-auth.md`・`04-users.md`）。ロールは業務データの権限のためのもので、管理の権限ではありません（`05-roles.md`）。

- `admin_flag` を縮める（消す）段は行いません（2026-11 の依頼者の決定）。クローンも `admin_flag` を残し、同じ意味で読み書きします。
- 最後の有効な管理者（`admin_flag = TRUE` かつ `suspended = FALSE` の最後の1人）を無くす操作は受け付けません（`04-users.md`）。

### IDB-031 使い道が限られる・アプリが読まない列と索引

現行の V1〜V14 に、使われずに残っている列はありません（すべての列をアプリが読むか書く）。次は、使い道が限られるものとして扱いを決めておきます。

| 対象 | 扱い |
|---|---|
| `invitations.pending_email`（生成列） | アプリは読み書きしない。一意の制約のためだけの列。クローンも同じ定義で残す |
| `login_attempt_states` の負の ID の8行 | 消さない・増やさない |
| `ix_audit_events_occurred_at` | 監査ログを見る画面は今は無い（`docs/operations.md`）。将来の日時での絞り込みに備えた索引として残す |
| `audit_events` の各列 | 出来事の種類によって使わない列があり、その行では `NULL`。どの種類でどの列を使うかは `02-errors-security.md` と各機能の文書 |
| V1 | 表を作らない版。履歴の版の番号を合わせるため、クローンも同じファイルを持つ |

## 7. 接続・プール・ロック・時間の上限

### IDB-032 H2 のファイルの置き場と設定

| 項目 | 値 |
|---|---|
| 既定の接続先 | `jdbc:h2:file:./data/mastersmith;DEFRAG_ALWAYS=TRUE`（作業ディレクトリの `./data/`。コンテナでは `/app/data`、ボリューム `mastersmith-data`） |
| 既定の利用者・パスワード | `sa`・空（環境変数 `MASTERSMITH_DB_USERNAME`・`MASTERSMITH_DB_PASSWORD` で変える。設定の一覧は `01-platform.md`） |
| `DEFRAG_ALWAYS=TRUE` | DB を閉じるとき（アプリの停止時）にファイルを詰め直す。DSL の本文の履歴を消してもファイルが縮まない問題への手当て。`MASTERSMITH_DB_URL` を上書きするときも H2 なら付ける（PostgreSQL には付けない） |
| JVM の引数 `-Dh2.compactThreads=1` | 詰め直しのスレッドを1本にする（H2 2.4.240 の複数スレッドの詰め直しの競合を避ける）。コンテナの起動・テストの JVM・E2E の起動で同じにそろえる |
| 使わないもの | H2 の TCP サーバー・複数のプロセスからの自動の接続（`AUTO_SERVER`）・H2 のコンソール（`spring.h2.console.enabled: false`） |
| H2 の版 | 現行は 2.5.252。データを引き継ぐクローンは、このファイルを開ける版（同じ 2.5 系を推奨）を使う |
| ファイルの置き場の権限 | コンテナでは専用の利用者（UID 10001）だけが読み書きできる（権限 700） |
| 使うプロセス | 1つのアプリのインスタンスだけ（単一インスタンスの前提。複数のアプリから同じファイルを開かない） |

アプリを止めずにファイルを詰め直す運用（接続プールの一時停止・全接続の破棄・再開。`docker/hikari-pool.sh`）と、ファイルの複写によるバックアップは H2 だけの運用です（`01-platform.md`・`docs/internal-db.md`）。そのため接続プールは、管理の口（JMX の MBean）の登録と一時停止を許します（現行は HikariCP の `register-mbeans: true`・`allow-pool-suspension: true`、プールの名前 `mastersmith-db`。JMX は外へ公開しない）。

### IDB-033 PostgreSQL のときの接続の設定

| 項目 | 値 |
|---|---|
| 対応する版 | PostgreSQL 19 系（現行のイメージは `postgres:19.0`。版とダイジェストは見本の対象DB の PostgreSQL と同じ値にそろえる） |
| 接続先 | `MASTERSMITH_DB_URL=jdbc:postgresql://<ホスト>:5432/<DB 名>`、利用者とパスワードは `MASTERSMITH_DB_USERNAME`・`MASTERSMITH_DB_PASSWORD`（環境変数（`.env`）だけから受け取る） |
| 接続のたびに流す文 | `SET lock_timeout = '2s'`（接続プールの「接続のたびの文」として、種類が決まった後に設定する。プールが既に始まっている・プールの部品が想定と違うときは起動を止める） |
| 移行の置き場 | `classpath:db/migration-postgresql` |
| Flyway の PostgreSQL 対応 | 現行は `org.flywaydb:flyway-database-postgresql` を実行時の依存に足している |
| 接続の中継 | 接続をまとめる中継（PgBouncer の transaction モードなど）を挟まない（行の排他の待ちの上限のヒントが接続の設定を一時的に上書きする前提のため） |
| アカウント | アプリはデータベースの所有者の1アカウントで接続する（手元の単一インスタンスの前提。権限を分ける形は配備先が決まってから） |
| ドライバーのログ | `org.postgresql` のログは OFF（接続の URL・利用者を出すことがあるため） |
| ポート | 手元の配備では PC に開けず、compose の中の名前で接続する |

接続先の URL・利用者名・パスワードは、ログ・監査ログ・エラー応答に入れません（`02-errors-security.md`）。

- AC-IDB-033-1: Given PostgreSQL の内部DB、When アプリの接続で `SHOW lock_timeout` を読む、Then `2s`。
- AC-IDB-033-2: Given PostgreSQL の内部DB、When ほかの接続が `users` の行を排他で持っている間に、アプリがその行の書き込み（排他の読み取りでない更新）を待つ、Then 約 2 秒で SQLState `55P03` で失敗し、排他の失敗として扱われる（IDB-035）。

### IDB-034 行の排他と待ちの上限

| 待ち | H2 | PostgreSQL |
|---|---|---|
| 行の排他の読み取り（`FOR UPDATE`） | 問い合わせごとの待ちの上限のヒント 3,000 ミリ秒（現行は `jakarta.persistence.lock.timeout = 3000`） | 同じヒント 3,000 ミリ秒（問い合わせの間だけ `lock_timeout` を上書きし、終わると接続の 2 秒へ戻る） |
| 書き込み・一意の鍵（主キー）の重なりの待ち | H2 の既定（約 2 秒。`SET LOCK_TIMEOUT` は使わない。接続に残ってほかの機能に響くため） | 接続の `lock_timeout` 2 秒 |
| ダミーの行の排他 | `SKIP LOCKED`（待たない。すべて持たれていれば乱数で選んだ行を 3,000 ミリ秒の上限で待つ） | 同じ |

行の排他の読み取りを使う所（参考。振る舞いは各文書）: `login_attempt_states`（ログイン。`03-auth.md`）、`users`（管理者の印・停止の変更で、管理者の行と対象の行。`04-users.md`）、`invitations`（招待の操作。`04-users.md`）、`groups`・`roles`（変更・削除。`05-roles.md`）。

### IDB-035 排他の失敗と制約の違反の見分け

| 区分 | 見分け方（例外の原因の連なりを最後までたどり、どれか1つに当たれば） |
|---|---|
| 排他の失敗（待ちの上限切れ・行き詰まり） | ORM のロックの時間切れ・悲観ロックの失敗・問い合わせの時間切れの例外、または JDBC の誤りの番号 `50200`（H2 の上限切れ）・`40001`（行き詰まり）、または SQLState `HYT00`・`40001`・`55P03`（PostgreSQL の `lock_not_available`）・`40P01`（PostgreSQL の `deadlock_detected`） |
| 一意の違反 | SQLState `23505`。どの制約かは違反の文を大文字にして制約の名前を含むかで見る（IDB-004） |
| 外部キーの違反 | SQLState `23503`。どの制約かは同じく名前で見る |
| 検査の違反 | 制約の名前で見る（`ck_…`）。アプリが値を先に検証するため、通常は起きない（起きたら想定外の失敗） |

排他の失敗は、ログには排他の種類とクラスの名前だけを WARN「行の排他を取れませんでした」で出し、例外の文（行の全部の列の値が入りうる）を出しません。応答は各機能の「混み合い」の扱いに従います（`02-errors-security.md` と各機能）。

### IDB-036 接続プールと時間の上限

| 項目 | 値 | 設定 |
|---|---|---|
| 接続の数の上限 | 30 | `MASTERSMITH_DB_MAXIMUM_POOL_SIZE`（既定 30） |
| 接続を借りる待ちの上限 | 5,000 ミリ秒 | 固定 |
| 問い合わせの時間の上限 | 10,000 ミリ秒 | 固定（現行は `jakarta.persistence.query.timeout`） |
| ヘルスチェックの内部DB の確かめの上限 | 2 秒 | `MASTERSMITH_HEALTH_DB_TIMEOUT`（`01-platform.md`） |
| 画面の描画まで接続を持ち越すか | 持ち越さない（現行は `spring.jpa.open-in-view: false`） | 固定 |

既知の制約: ログイン・ログアウトでは、確定の後に業務の接続（1本目）を持ったまま、監査の記録のために2本目を借ります。同時の要求の数が上限に達すると、2本目の待ちが 5 秒で切れて監査の記録が欠けることがあります（ログイン自体は成功し、ERROR「監査イベントの記録に失敗しました」が出る。`docs/operations.md`）。クローンはこの欠けを起こさない作りにしてもかまいませんが、上限の既定値 30 と環境変数の名前は同じにします。

- AC-IDB-036-1: `MASTERSMITH_DB_MAXIMUM_POOL_SIZE` を指定しないとき、内部DB の接続の上限は 30。

### IDB-037 定期の削除と件数の上限（行の寿命）

| 表 | 消す行 | 既定 | 参照 |
|---|---|---|---|
| `refresh_tokens` | `expires_at` が保存の長さ（7 日）より前の行。1回 1,000 行ずつ | 毎日 3:30 | `03-auth.md` |
| `invitations` | 終わった招待は `ended_at`、期限切れの招待中は `expires_at` から 90 日を過ぎた行 | 毎日 3:45 | `04-users.md` |
| `dsl_applied_revisions` | 新しい順に 20 件を残して古い行 | 適用のたび | `06-dsl.md` |
| `audit_events` | 消さない | — | `02-errors-security.md` |

## 8. 起動時の失敗の記録

### IDB-038 起動時の失敗は1件の ERROR にして起動を止める

内部DB の起動の失敗（空・対応しない接続先、接続できない、移行の失敗、移行の検証の失敗）は、ERROR「Internal DB startup failed」を**1件だけ**、次のキーと値で出して起動を止めます。接続先・利用者名・パスワード・ホスト・ポート・ドライバーや Flyway の例外の文は、どのキーにも入れません。起動を止める例外にも、元の例外（原因）を連ねません。

| キー | 値 |
|---|---|
| `failureKind` | `EMPTY_URL`・`UNSUPPORTED_KIND`・`CONNECTION_FAILED`・`MIGRATION_FAILED`・`MIGRATION_VALIDATION_FAILED`・`UNKNOWN` |
| `exceptionTypes` | 例外の連なりのクラス名（外側から、深さの上限 10、カンマ区切り） |
| `sqlState` | 連なりで最初に見つかった SQLState |
| `migrationVersion` | 失敗した移行の版の番号（数字だけ。取れなければ出さない） |
| `settingName` | `spring.datasource.url`（`EMPTY_URL`・`UNSUPPORTED_KIND` のときだけ） |
| `supportedKinds` | `H2,POSTGRESQL`（同上） |

分類の順: 最初の SQLState の先頭が `08`・`28`・`3D` なら `CONNECTION_FAILED` → Flyway の移行の文の失敗なら `MIGRATION_FAILED`（版の番号は例外の文の `V<数字>__` から） → SQLState `55P03`（移行の表の待ちの上限）なら `MIGRATION_FAILED`（版の番号なし） → Flyway の検証の失敗なら `MIGRATION_VALIDATION_FAILED`（版の番号は「migration version <数字>」から） → それ以外は `UNKNOWN`。

成功したときは、INFO「Internal DB migration finished」を `migrationMillis`（移行にかかったミリ秒）・`migrationCount`（当てた版の数）で1行出します。

- AC-IDB-038-1: Given 届かないホストを指す PostgreSQL の URL、When 起動する、Then ERROR が1件、`failureKind=CONNECTION_FAILED`・`sqlState` が `08` で始まり、ログのどこにもホスト名・ポート・利用者名・パスワードが出ない。
- AC-IDB-038-2: Given V9 の文が失敗する内部DB、When 起動する、Then `failureKind=MIGRATION_FAILED`・`migrationVersion=9`。
- AC-IDB-038-3: Given 空の内部DB、When 起動する、Then INFO「Internal DB migration finished」に `migrationCount=14` が出る。2回目の起動では `migrationCount=0`。

## 9. データの引き継ぎ

### IDB-039 既存の内部DB を引き継いで起動できること

クローンは、現行のアプリが作った内部DB（H2 のファイル、または PostgreSQL のデータベース）を、移し替えずにそのまま使って起動できなければなりません。そのための条件は IDB-003・IDB-004・IDB-005・IDB-007・IDB-008 で、まとめると次のとおりです。

| 条件 | 確かめる所 |
|---|---|
| `flyway_schema_history` の版 1〜14 の検証が通る（同じファイル名・同じ内容） | IDB-003 |
| 表・列・型・NULL の可否・既定値・名前付きの制約と索引が同じ | 3節・4節 |
| 列挙の値の綴りが同じ（`ja`・`system`・`PENDING`・`READ` など） | 3節 |
| 時刻を同じ時点として読む | IDB-005 |
| ハッシュ（bcrypt の `password_hash`・SHA-256 の `token_hash`・`dsl_hash`）を同じ方式で照らす | `03-auth.md`・`04-users.md`・`06-dsl.md` |
| 採番が既存の最大値の後から続く | IDB-008 |

H2 と PostgreSQL の間でデータを移す道具はありません。H2 から PostgreSQL に切り替えると、PostgreSQL は空から始まります（H2 のデータは別のボリュームに残る）。

- AC-IDB-039-1: Given 現行のアプリで、利用者（管理者1人・一般1人）・招待・グループ・ロール・権限の設定・割り当て・作業ロールの選択・DSL のプレビューと適用の履歴・監査の行を作った内部DB（H2・PostgreSQL のそれぞれ）、When クローンをその内部DB で起動する、Then 移行は当たらずに起動し、(1) 両方の利用者でログインでき、(2) 管理者が管理の領域を使え、(3) 適用中の DSL が起動時に読み込まれ、(4) 利用者の権限の判定が現行と同じになり、(5) 既存の監査の行が消えず、新しい監査の行がその後ろに足される。
- AC-IDB-039-2: Given AC-IDB-039-1 の内部DB に、現行のアプリが発行したリフレッシュトークン（有効期限内）がある、When クローンでそのトークンを使ってトークンを更新する、Then 受け付けられる（ハッシュと時刻の読みが現行と同じ）。

## 10. 注（現行の文書・コメントとの食い違い）

実装を正として、次の食い違いを記録します。

1. **対応しない接続先の扱い**: `docs/internal-db.md` の冒頭は「`jdbc:postgresql:` なら PostgreSQL、それ以外は H2」と書いていますが、実装は `jdbc:h2:` でも `jdbc:postgresql:` でもない URL を「対応しない種類」として起動を止めます（`UNSUPPORTED_KIND`）。この仕様は実装に従います（IDB-001）。
2. **プレビューの置き換えの書き方**: `V5__u4_dsl_management.sql` のコメントは「置き換えは1文の MERGE で行う」と書いていますが、実装は PostgreSQL への対応で「更新 → 無ければ挿入 → 重なりなら更新のやり直し」の手順に変わっています（IDB-013・IDB-026）。適用済みの移行のファイルは書き換えないため、コメントは古いまま残っています。クローンもファイルの内容を変えません（IDB-003）。
3. **`users.admin_flag` の位置づけ**: V11・V12 のコメントは「広げてから縮める二段の『広げる』側」と書き、後で縮める含みがありますが、縮める段は行わないと決まっており、`admin_flag` は今も管理の可否の判断に使う現役の列です（IDB-030）。
4. **H2 の書き込みの待ちの上限**: 設計の記録には一意の鍵・主キーの待ちの上限を「3 秒」とした所がありますが、実装は H2 の既定（約 2 秒）のままです（IDB-034）。

