# 01 基盤（全体の構成・設定・起動・監視・成果物・検査）

この文書は、MasterSmith の全体を支える基盤の決まりをまとめたものです。ID の頭は `PLT` です。書き方・再現の度合い・技術の前提は [README.md](README.md) に従います。

- 規範は「振る舞いと外から見える口」（URL・状態コード・環境変数の名前と既定値・ログの項目・成果物の形・検査の基準）です。内部のクラスの構成は規範ではなく、「参考」として現行の名前を書くことがあります。
- 担当の外の主題は、次の文書を参照します。エラー応答と `code`・セキュリティのヘッダー・監査の共通の形は [02-errors-security.md](02-errors-security.md)、認証は [03-auth.md](03-auth.md)、利用者とメールは [04-users.md](04-users.md)、ロールは [05-roles.md](05-roles.md)、DSL は [06-dsl.md](06-dsl.md)、業務データと対象DB の接続は [07-business-data.md](07-business-data.md)、画面は [08-ui.md](08-ui.md)、内部DB の表は [09-internal-db.md](09-internal-db.md) です。
- 出どころは、`backend/src/main/resources/application.yaml`・`logback-spring.xml`、`backend/src/main/java/cherry/mastersmith/config`・`common`・`internaldb`、`Dockerfile`・`compose.yaml`・`.env.example`、`build.gradle.kts`・`backend/build.gradle.kts`・`settings.gradle.kts`、`frontend/vite.config.ts`・`frontend/vitest.config.ts`・`frontend/package.json`、`.github/workflows/ci.yml` です。補いとして `docs/` の各文書と `README.md` を読み、食い違いは実装を正として「注」に書きました（末尾の「注（実装と補いの資料の食い違い）」にもまとめています）。

---

## 1. 全体の構成

### PLT-001 リポジトリの構成

リポジトリのルート直下に、バックエンドとフロントエンドを分けて置きます。

| 場所 | 内容 |
|---|---|
| `backend/` | バックエンド（Java。Gradle の Kotlin DSL のサブプロジェクト `:backend`） |
| `frontend/` | 画面（React + TypeScript。npm で扱う。Gradle のルートのビルドから npm を呼ぶ） |
| `vendor/make-you-chic-ui` | 画面のデザインシステム（Git サブモジュール。PLT-011） |
| `vendor/java-mustache-processor` | メールのテンプレートのエンジン（Git サブモジュール。PLT-010） |
| `Dockerfile`・`compose.yaml` | コンテナでの起動（PLT-080〜PLT-083） |
| `.github/workflows/ci.yml` | CI（PLT-094） |

- 文字コードは UTF-8、改行は LF とし、ルートの `.editorconfig` と `.gitattributes` で統一します。
- ルートのプロジェクトの名前は `mastersmith` です（`settings.gradle.kts`）。

AC:

- Given リポジトリをサブモジュールごと取得した、When `./gradlew :backend:bootWar` を流す、Then `backend/build/libs/mastersmith.war` が1つできる。

### PLT-002 1つの成果物で画面と API を配る（同じオリジン）

- バックエンドは、画面のビルドの結果（Vite の出力 `frontend/dist`）を同梱した**実行可能 WAR を1つ**作ります。画面（SPA）と API は同じサーバー・同じオリジンから配ります。
- 画面は、配信元と同じオリジンの API を相対の URL（`/api/...`）で呼びます。**CORS の設定は置きません**（別のオリジンからの要求に `Access-Control-Allow-*` を返さない）。
- 待ち受けの番号は `8080` です（`server.port`。環境変数で変える口は置いていない）。

AC:

| 要求 | 期待 |
|---|---|
| `GET /`（ビルドした WAR） | 200、`index.html`（画面の入口） |
| 別のオリジンを `Origin` に付けた `OPTIONS /api/...`（事前の確かめ） | 応答に `Access-Control-Allow-Origin` が付かない |

### PLT-003 道の振り分け（API・Actuator・画面）

サーバーの道は次のとおりに振り分けます。

| 道 | 扱い |
|---|---|
| `/api/**` | API。見つからない道は **404**（エラー応答の形。`code` は `NOT_FOUND`。ただしログインしていない要求は先に 401 `AUTHENTICATION_REQUIRED`。02-errors-security.md の `ERR-016`） |
| `/actuator/health` | ヘルスチェック（PLT-050） |
| `/actuator/**`（health 以外） | 公開しない。404 |
| 静的なファイル（`index.html`・`assets/**`・`favicon.svg`・`favicon.ico`・`app-icon.svg`・`dsl/dsl-schema-v2.json` など） | そのファイルを返す |
| 上のどれにも当たらない道（例 `/admin/users`・`/login`） | **`index.html`** を返す（画面の URL を直接開く・再読み込みするため。状態コード 200） |

- 判定は、アプリの中のパス（コンテキストパスを除いたもの）の先頭が `api`・`api/`・`actuator`・`actuator/` かで行います（`/apix` は画面の URL として扱い `index.html` を返す）。
- 静的なファイルは、WAR の中の `WEB-INF/classes/static/` に置きます（`frontend/dist` の中身）。Spring Boot の既定の静的なファイルの配り方（`spring.web.resources.add-mappings`）は切り、上の振り分けの1か所で配ります（参考: `config/WebConfig`）。
- 画面の道（URL）の一覧は 08-ui.md、DSL の JSON Schema の公開は 06-dsl.md が持ちます。

AC:

| 要求 | 期待 |
|---|---|
| `GET /admin/users`（ファイルが無い画面の URL） | 200、本文は `index.html` と同じ |
| `GET /api/no-such-api`（ログインなし） | 401（`/api/**` の既定はログイン必須。02-errors-security.md・03-auth.md） |
| `GET /api/no-such-api`（ログイン済み） | 404、`code` が `NOT_FOUND` |
| `GET /actuator/info` | 404 |
| `GET /actuator` | 404（窓口の一覧のページを出さない） |
| `GET /assets/<ハッシュ付きの名前>.js` | 200、そのファイル |

> 注: `/api/**` の見つからない道の状態コードは、アクセスの水準（`ApiDefaultAccess` の既定は「ログイン必須」）の判定の後に決まります。詳しい組は 02-errors-security.md の担当です。

### PLT-004 応答のキャッシュの指定

すべての応答（フィルターの段階で断った 401・403・413 などを含む）に、パスに応じた `Cache-Control` を付けます。

| アプリの中のパス | `Cache-Control` |
|---|---|
| `/api` と `/api/**`、`/actuator` と `/actuator/**` | `no-store` |
| `/assets/**`（名前にハッシュが付く画面のファイル） | `public, max-age=31536000, immutable` |
| それ以外（`index.html`・画面の URL・favicon など） | `no-cache` |

AC:

- Given 要求の本文が上限を超えた `POST /api/...`、When 413 で断られる、Then 応答に `Cache-Control: no-store` が付く。
- Given `GET /login`、Then `Cache-Control: no-cache`。

### PLT-005 応答の圧縮とエラーの詳細を出さない

- 応答の圧縮を有効にします。対象の型は `text/html`・`text/css`・`text/javascript`・`application/javascript`・`application/json`・`application/problem+json` です（大きさのしきい値は Spring Boot の既定 2KB）。
- サーブレットの既定のエラーの画面（whitelabel）は使いません。エラー応答に例外の名前・スタックトレース・メッセージ・検証の詳細を載せません（形は 02-errors-security.md）。
- 本文を読む前に断った要求（413 など）でも、送り手に応答が届くよう、**11MB までの本文は読み捨ててから**応答を返します（Tomcat の `max-swallow-size: 11MB`。ヒープに貯めない）。

### PLT-006 開発時の起動

- バックエンドは `./gradlew :backend:bootRun` で `http://localhost:8080` に起動します。内部DB の既定の置き場は作業ディレクトリの `./data/`（`bootRun` では `backend/data/`）です。
- 画面の開発サーバーは `cd frontend && npm run dev`（Vite、`http://localhost:5173`）です。`/api`・`/actuator`・`/dsl` の3つの道をバックエンド（`http://localhost:8080`）へ転送します。転送では**元の Host を保ちます**（`changeOrigin: false`。エラー応答の `type` の URL が開発サーバーの Host から組み立てられるようにするため）。
- 開発と E2E は `http://localhost` で行います。リフレッシュトークンの Cookie は `Secure` のため、localhost 以外のホスト名・IP への `http` ではログインが働きません（03-auth.md）。

AC:

- Given 開発サーバーとバックエンドが動いている、When 画面から `GET http://localhost:5173/api/appearance` を呼ぶ、Then バックエンドの応答がそのまま返る。

---

## 2. 外部の部品の取り込み

### PLT-010 java-mustache-processor（メールのテンプレートのエンジン。必須）

- メールの本文の描画は、自前の Mustache のエンジン **java-mustache-processor**（Apache License 2.0）で行います。Maven Central に無いため、Git サブモジュール `vendor/java-mustache-processor` として取り込みます。
- Gradle の **composite build**（`settings.gradle.kts` の `includeBuild("vendor/java-mustache-processor")`）で組み、バックエンドの依存 `cherry.mustache:cherry-mustache-core`（版 `0.1.1`。`gradle/libs.versions.toml` の `cherry-mustache`）を、取り込んだビルドの成果物で置き換えます。
- 版はサブモジュールの固定先のコミットで固めます（現行はタグ `0.1.1`）。部品そのものは lockfile に載りませんが、部品の推移依存は `backend/gradle.lockfile` と依存関係の脆弱性の検査（PLT-093）の対象です。
- 依存の取得元は **Maven Central だけ**に固定します（`settings.gradle.kts` の `RepositoriesMode.FAIL_ON_PROJECT_REPOS`）。ビルドのプラグインは Gradle Plugin Portal から取ってよい（部品の側のビルドのプラグインを含む。WAR には入らない）。
- サブモジュールを取得していないと、Gradle の構成の段階で失敗します（`git clone --recurse-submodules`、または `git submodule update --init`）。
- サブモジュールの中身はこのリポジトリから変えません。検査の 0 の段（PLT-090）で、追跡されるファイルが変わっていないこと（`git -C vendor/java-mustache-processor status --porcelain` が空）を確かめ、変わっていれば失敗します。
- テンプレートの置き場・書き方・差し込みの決まりは 04-users.md の担当です。

AC:

- Given サブモジュールを取得していない、When `./gradlew :backend:compileJava`、Then 構成の段階で失敗する。
- Given `vendor/java-mustache-processor` の追跡されるファイルを1つ変えた、When `./gradlew verify`、Then 0 の段（`mustacheVendorUnchanged`）で失敗する。

### PLT-011 make-you-chic-ui（画面の部品。必須）

- 画面の部品は、デザインシステム **make-you-chic-ui**（React + TypeScript）を使います。Git サブモジュール `vendor/make-you-chic-ui` として取り込み、組み込みの手順は同じリポジトリの `docs/integration-guide.md` に従います。
- 画面（`frontend/package.json`）は npm の **`file:` の依存**として参照します: `"make-you-chic-ui": "file:../vendor/make-you-chic-ui/packages/make-you-chic-ui"`。
- 画面のビルド・型の検査・テストの前に、make-you-chic-ui を lockfile どおりに入れて（`npm ci`）ビルドします（`packages/make-you-chic-ui/dist`）。固定先を変えたら、画面のビルドを作り直します（ビルドの入力に make-you-chic-ui の `dist` を含める）。
- `file:` で取り込むと React が二重に読み込まれうるため、Vite の **`resolve.dedupe: ['react', 'react-dom']`** を必ず置きます（画面のテストの設定も同じ設定を引き継ぐ）。
- サブモジュールの中身はこのリポジトリから変えません（PLT-010 と同じく、検査の 0 の段で `git status --porcelain` が空であることを確かめる）。
- make-you-chic-ui の実行時の依存は、画面の実行時の依存と同じ基準で脆弱性を検査します（PLT-093。`vendor/make-you-chic-ui/package-lock.json` を対象に含める）。make-you-chic-ui のテストはこのリポジトリの CI の対象外ですが、同梱の版で画面のビルドが通ることは CI で確かめます。
- 画面の部品・アイコンの使い方は 08-ui.md の担当です。

AC:

- Given `frontend/vite.config.ts` から `resolve.dedupe` を外した、Then 画面で React のフックが二重の React の誤りで失敗しうる（規範として dedupe を置く）。
- Given `vendor/make-you-chic-ui` の追跡されるファイルを変えた、When `./gradlew verify`、Then 0 の段（`vendorUnchanged`）で失敗する。

### PLT-012 npm と Node の前提

- Node.js は **26 系**です（`frontend/package.json` の `engines` が `>=26 <27`、`frontend/.npmrc` の `engine-strict=true`）。検査の入口は Node の版が 26 でないと、入れ方を示して失敗します。
- npm でパッケージを入れるときに、パッケージのスクリプトを動かしません（`frontend/.npmrc` の `ignore-scripts=true`）。
- 依存は lockfile で版を固定し、CI と検査では lockfile どおりに入れます（`npm ci`）。Gradle の依存も lockfile（`backend/gradle.lockfile`。`dependencyLocking { lockAllConfigurations() }`）で固定します。

---

## 3. 設定

### PLT-020 設定の受け取り方の共通の決まり

- アプリの設定は、**環境変数**で上書きできる既定値を `application.yaml` に置く形にします。環境変数の名前は PLT-021 の表のとおりで、変えません。
- 秘密情報（署名鍵・パスワード・資格情報）は、環境変数（コンテナでは Git 管理外の `.env`）**だけ**から受け取り、ソース・設定ファイル・イメージに書きません。見本は、値を空にした `.env.example` としてリポジトリに置きます。`.env`・`.env.*`（`.env.example`・`.env.targetdb.example` を除く）・鍵のファイルは `.gitignore` で外します。
- 値を空にした環境変数は「空の値」として渡ります（既定値にはならない）。既定値を使う項目は `.env` に書かない（`.env.example` ではコメントのまま）とします。
- 設定の誤りの扱いは、項目ごとに次の2つのどちらかに決めます（PLT-024 の表）。
  - **起動を止める**: 配備の誤りで、動かしても正しく動かないもの（署名鍵・範囲の外の値など）。
  - **使わずに起動を続ける**: 任意の機能の設定（対象DB・メール・招待・初期管理者・見た目）。足りない・不正なときは、その機能だけを使わず、**項目の名前だけ**を WARN で出す（値は出さない）。
- 設定の値（とくに秘密情報・接続先・メールアドレス）をログ・エラー応答に出しません（02-errors-security.md の共通の決まり）。

AC:

- Given `.env.example`、Then 秘密情報の項目（`MASTERSMITH_DB_PASSWORD`・`MASTERSMITH_AUTH_SIGNING_KEY`・`MASTERSMITH_AUTH_INITIAL_ADMIN_EMAIL`・`MASTERSMITH_AUTH_INITIAL_ADMIN_PASSWORD`）は値が空で、ほかの項目はコメントの行になっている。
- Given `MASTERSMITH_TARGET_DB_HOST` だけを設定した、When 起動する、Then 起動は続き、対象DB を使わず、WARN に項目の名前だけが出る（値は出ない）。

### PLT-021 アプリが読む環境変数

「必須」は、無いとアプリが起動しないものだけを「必須」とします。「詳細」は、値の検証と振る舞いを決める文書です。期間は Spring の `Duration` の書き方（`5m`・`24h`・`7d`・`2s`）、大きさは `DataSize` の書き方（`1MB`・`10MB`）です。

**Web・ヘルスチェック・内部DB**

| 環境変数 | 既定値 | 必須 | 意味 | 詳細 |
|---|---|---|---|---|
| `MASTERSMITH_WEB_BASE_URL` | なし | 任意（招待には要る） | ベースURL（例 `http://localhost:8080`）。招待のリンクの元・ログイン／更新／ログアウトの `Origin` の確かめ・エラー応答の `type` の URL の元。http か https の絶対 URL で、問い合わせ・`#`・利用者情報を含めない。無ければ `type` は要求から組み立てる | 02・03・04 |
| `MASTERSMITH_WEB_TRUST_FORWARDED_HEADERS` | `false` | 任意 | 転送元のヘッダー（`X-Forwarded-For`・`-Proto`・`-Host`・`-Port`）を信頼するか。`true` のときだけ、要求のスキーム・Host・ポート・接続元にヘッダーの値を使う（標準の `Forwarded` と `X-Forwarded-Prefix` は使わない）。プロキシの内側からだけ受け付ける配備でだけ `true` にする | PLT-025 |
| `MASTERSMITH_WEB_MAX_REQUEST_BODY_SIZE` | `1MB` | 任意 | 要求の本文の大きさの上限（DSL の投入の API を除く）。超えたら 413 | 02 |
| `MASTERSMITH_HEALTH_DB_TIMEOUT` | `2s` | 任意 | ヘルスチェックの内部DB の確認の制限時間 | PLT-050 |
| `MASTERSMITH_DB_URL` | `jdbc:h2:file:./data/mastersmith;DEFRAG_ALWAYS=TRUE` | 任意 | 内部DB の接続先（JDBC の URL）。先頭で種類を決める（PLT-040）。コンテナでは `/app/data/mastersmith` | PLT-040 |
| `MASTERSMITH_DB_USERNAME` | `sa` | 任意 | 内部DB の利用者 | PLT-040 |
| `MASTERSMITH_DB_PASSWORD` | 空 | 任意 | 内部DB のパスワード（秘密情報） | PLT-040 |
| `MASTERSMITH_DB_MAXIMUM_POOL_SIZE` | `30` | 任意 | 内部DB の接続プールの接続の数の上限 | PLT-042 |

**観測性**

| 環境変数 | 既定値 | 必須 | 意味 | 詳細 |
|---|---|---|---|---|
| `MASTERSMITH_OBSERVABILITY_EXPORT_ENABLED` | `false` | 任意 | 外部エクスポート（トレース・ログ・指標の OTLP の送信）をまとめて有効にするか | PLT-063 |
| `MASTERSMITH_OBSERVABILITY_EXPORT_ENDPOINT` | `http://localhost:4318` | 任意 | OTLP の受け手（HTTP）のベースURL | PLT-063 |
| `MASTERSMITH_TRACING_SAMPLING_PROBABILITY` | `1.0` | 任意 | 外部へ送るトレースの割合（0.0〜1.0）。トレースID は割合によらずすべての要求に付く | PLT-062 |
| `MASTERSMITH_TRACE_USE_DYNAMIC_LOGGER` | `true` | 任意 | メソッドの呼び出しの追跡で、対象のクラスの名前のロガーを使うか | PLT-064 |
| `MASTERSMITH_TRACE_HIDE_PROXY_CLASS_NAMES` | `true` | 任意 | 追跡で、代理のクラスの名前を隠すか | PLT-064 |
| `MASTERSMITH_TRACE_LOG_EXCEPTION_STACK_TRACE` | `true` | 任意 | 追跡で、例外のときにスタックトレースを出すか | PLT-064 |
| `MASTERSMITH_TRACE_ENTER_MESSAGE` | `ENTER $[targetClassShortName]#$[methodName]($[arguments])` | 任意 | 追跡の入るときの文言 | PLT-064 |
| `MASTERSMITH_TRACE_EXIT_MESSAGE` | `EXIT  $[targetClassShortName]#$[methodName](): $[returnValue]`（`EXIT` の後は空白2つ） | 任意 | 追跡の出るときの文言 | PLT-064 |
| `MASTERSMITH_TRACE_EXCEPTION_MESSAGE` | `EXCEPTION $[targetClassShortName]#$[methodName](): $[exception]` | 任意 | 追跡の例外のときの文言 | PLT-064 |

**認証・利用者・招待・メール・見た目**

| 環境変数 | 既定値 | 必須 | 意味 | 詳細 |
|---|---|---|---|---|
| `MASTERSMITH_AUTH_SIGNING_KEY` | 空 | **必須** | アクセストークンの署名鍵（Base64。復元して 32 バイト以上。秘密情報）。無い・短いと起動しない | 03 |
| `MASTERSMITH_AUTH_INITIAL_ADMIN_EMAIL` | 空 | 任意 | 初期管理者のメールアドレス。無い・不正なら作らずに WARN | 04 |
| `MASTERSMITH_AUTH_INITIAL_ADMIN_PASSWORD` | 空 | 任意 | 初期管理者のパスワード（秘密情報。12 文字以上、UTF-8 で 72 バイト以内） | 04 |
| `MASTERSMITH_AUTH_ACCESS_TOKEN_TTL` | `5m` | 任意 | アクセストークンの有効期限 | 03 |
| `MASTERSMITH_AUTH_REFRESH_TOKEN_TTL` | `24h` | 任意 | リフレッシュトークンの有効期限（Cookie の寿命も同じ） | 03 |
| `MASTERSMITH_AUTH_LOCK_THRESHOLD` | `5` | 任意 | ロックするまでの連続失敗回数（1 以上） | 03 |
| `MASTERSMITH_AUTH_LOCK_DURATION` | `30m` | 任意 | ロックの時間（正の値） | 03 |
| `MASTERSMITH_AUTH_PASSWORD_BCRYPT_COST` | `12` | 任意 | パスワードのハッシュ（bcrypt）の cost（4〜31） | 03 |
| `MASTERSMITH_AUTH_REFRESH_TOKEN_CLEANUP_RETENTION` | `7d` | 任意 | 無効・期限切れのリフレッシュトークンを期限から残す長さ | 03 |
| `MASTERSMITH_AUTH_REFRESH_TOKEN_CLEANUP_CRON` | `0 30 3 * * *` | 任意 | リフレッシュトークンの定期の削除の時刻（Spring の cron。秒 分 時 日 月 曜日） | 03 |
| `MASTERSMITH_INVITATION_VALIDITY` | `24h` | 任意 | 招待の有効期限の長さ（1 時間以上で 1 時間で割り切れる長さ） | 04 |
| `MASTERSMITH_INVITATION_RETENTION` | `90d` | 任意 | 終わった招待を残す長さ（1 日以上で 1 日で割り切れる長さ） | 04 |
| `MASTERSMITH_INVITATION_CLEANUP_CRON` | `0 45 3 * * *` | 任意 | 招待の定期の削除の時刻（Spring の cron） | 04 |
| `MASTERSMITH_MAIL_FROM` | なし | 任意（メールには要る） | 差出人のメールアドレス（小文字・前後に空白なし）。無ければメールを送らない | 04 |
| `MASTERSMITH_MAIL_FROM_NAME` | `MasterSmith` | 任意 | 差出人の表示名（設定の既定は空で、空のときアプリが `MasterSmith` を使う） | 04 |
| `SPRING_MAIL_HOST` | なし | 任意（メールには要る） | SMTP の接続先。無ければメールを送らない | 04 |
| `SPRING_MAIL_PORT` | 方式の標準 | 任意 | SMTP の番号（1〜65535） | 04 |
| `SPRING_MAIL_PROTOCOL` | `smtp` | 任意 | `smtps` で接続の始めから暗号化 | 04 |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE`・`..._STARTTLS_REQUIRED` | なし | 任意 | 両方 `true` で STARTTLS（必須） | 04 |
| `SPRING_MAIL_USERNAME`・`SPRING_MAIL_PASSWORD` | なし | 任意 | SMTP の資格情報（パスワードは秘密情報） | 04 |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_CONNECTIONTIMEOUT`・`..._TIMEOUT`・`..._WRITETIMEOUT`（SMTPS は `MAIL_SMTPS_`） | `3000` | 任意 | 接続・応答の待ち・書き込みの時間切れ（ミリ秒、1 以上の整数） | 04 |
| `MASTERSMITH_APPEARANCE_BRAND_COLOR` | `blue` | 任意 | インスタンスのブランドカラー（`blue`・`green`・`purple`・`orange`） | 08 |
| `MASTERSMITH_APPEARANCE_FONT_FAMILY` | `sans` | 任意 | インスタンスのフォントファミリー（`sans`・`serif`） | 08 |

**DSL・対象DB**

| 環境変数 | 既定値 | 必須 | 意味 | 詳細 |
|---|---|---|---|---|
| `MASTERSMITH_DSL_MAX_SUBMIT_SIZE` | `10MB` | 任意 | DSL の投入の API だけの要求の本文の上限（10,485,760 バイト） | 06 |
| `MASTERSMITH_DSL_HISTORY_LIMIT` | `20` | 任意 | DSL の適用の履歴の件数の上限（1 以上） | 06 |
| `MASTERSMITH_TARGET_DB_TYPE`・`_HOST`・`_PORT`・`_DATABASE`・`_SCHEMA`・`_USERNAME`・`_PASSWORD` | 空 | 任意（7つそろって使う） | 対象DB の接続（読み取り）。7つがすべて空なら対象DB を使わない | 07 |
| `MASTERSMITH_TARGET_DB_CONNECT_TIMEOUT` | `3s` | 任意 | 対象DB への接続の待ちの上限 | 07 |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_GENERATE` | `20s` | 任意 | 既定の DSL の生成の問い合わせ1回の上限（1 秒以上） | 07 |
| `MASTERSMITH_TARGET_DB_QUERY_TIMEOUT_COMPARE`・`_LIST`・`_DETAIL`・`_REFERENCE`・`_WRITE` | `5s` | 任意 | 照合・一覧・詳細・参照先・書き込みの文1回の上限（1 秒以上） | 07 |
| `MASTERSMITH_TARGET_DB_REFERENCE_READ_TOTAL` | `10s` | 任意 | 定義の取得で参照先の選択肢を読む全体の上限（1 秒以上） | 07 |
| `MASTERSMITH_TARGET_DB_POOL_MAXIMUM_SIZE` | `10` | 任意 | 対象DB の読み取りの接続の数の上限 | 07 |
| `MASTERSMITH_TARGET_DB_POOL_IDLE_TIMEOUT` | `60s` | 任意 | 使っていない対象DB の接続を閉じるまでの時間（10 秒以上） | 07 |
| `MASTERSMITH_TARGET_DB_WRITE_USERNAME`・`_WRITE_PASSWORD` | 空 | 任意（書き込みには両方要る） | 業務データの書き込みのアカウント（パスワードは秘密情報） | 07 |
| `MASTERSMITH_TARGET_DB_WRITE_POOL_MAXIMUM_SIZE` | `5` | 任意 | 対象DB の書き込みの接続の数の上限 | 07 |

**ログのレベル（Spring Boot の標準の口）**

- `LOGGING_LEVEL_<パッケージ>` でロガーごとのレベルを変えられます（既定は `root` が INFO）。メソッドの呼び出しの追跡は、対象のクラスのロガーを TRACE にしたときだけ出ます（例 `LOGGING_LEVEL_CHERRY_MASTERSMITH_COMMON_ERROR=TRACE`。PLT-064）。
- 信号ごとの OTLP の送り先は、Spring Boot の設定で上書きできます（例 `MANAGEMENT_OPENTELEMETRY_TRACING_EXPORT_OTLP_ENDPOINT`）。

AC:

- Given 環境変数を何も設定しない（署名鍵だけを入れる）、When 起動する、Then 内部DB は H2（`./data/mastersmith`）、外部エクスポートは無効、対象DB・メール・招待は使わない状態で起動し、ヘルスチェックが 200 になる。
- Given `MASTERSMITH_AUTH_SIGNING_KEY` が空、When 起動する、Then 起動しない。

### PLT-022 コンテナ（compose）だけが読む環境変数

アプリは読まず、`docker compose` だけが使う項目です。

| 環境変数 | 既定値 | 必須 | 意味 |
|---|---|---|---|
| `MASTERSMITH_HTTP_PORT` | `8080` | 任意 | アプリを開く PC の側の番号（`127.0.0.1` にだけ結ぶ） |
| `MASTERSMITH_CONTAINER_CPUS` | `4` | 任意 | アプリのコンテナの CPU の上限 |
| `MASTERSMITH_CONTAINER_MEMORY` | `2g` | 任意 | アプリのコンテナのメモリの上限（`1g`・`1536m` の形） |
| `MASTERSMITH_JAVA_OPTIONS` | なし | 任意 | JVM に足す引数（空白で区切る。空白を含む値は扱わない）。既定の引数の**後ろ**に置くため、同じ指定は上書きになる（PLT-081） |
| `MASTERSMITH_IMAGE_TAG` | `local` | 任意 | アプリのイメージのタグ（`mastersmith2:<タグ>`） |
| `MASTERSMITH_INTERNAL_DB_POSTGRES_USER` | 空 | PostgreSQL の内部DB を使うとき必須 | 内部DB 用の PostgreSQL のコンテナに渡す利用者（データを作る最初の起動のときだけ効く） |
| `MASTERSMITH_INTERNAL_DB_POSTGRES_PASSWORD` | 空 | 同上 | 同じコンテナのパスワード（秘密情報。空だと PostgreSQL が起動を拒む） |
| `MASTERSMITH_INTERNAL_DB_POSTGRES_DATABASE` | 空 | 同上 | 同じコンテナのデータベース名 |
| `MASTERSMITH_SAMPLE_TARGETDB_ADMIN_PASSWORD` | 空 | 見本の対象DB を使うとき | 手元で試す対象DB の管理者のパスワード（秘密情報。`.env` ではなく `.env.targetdb` に入れる。アプリのコンテナには渡さない） |
| `MASTERSMITH_SAMPLE_TARGETDB_READER_PASSWORD` | 空 | 同上 | 見本の対象DB の読み取りだけのアカウント `mastersmith_reader` のパスワード（`.env.targetdb`） |

AC:

- Given 値の入った `.env` と `.env.targetdb`、When `docker compose up -d` でアプリを起動する、Then アプリのコンテナの環境変数に `MASTERSMITH_SAMPLE_TARGETDB_*` が無い。

### PLT-023 環境変数で変えない固定の設定

次の値は `application.yaml` で固定し、環境変数の口を置きません（変えるときはアプリの版を変える）。

| 項目 | 値 | 意味 |
|---|---|---|
| 待ち受けの番号 | `8080` | PLT-002 |
| 停止 | 穏やかな停止（`server.shutdown: graceful`）、待ちの上限 30 秒 | PLT-084 |
| 転送元のヘッダー | サーバーの既定は使わない（`forward-headers-strategy: none`）。`MASTERSMITH_WEB_TRUST_FORWARDED_HEADERS` だけで切り替える | PLT-025 |
| 本文の読み捨て | 11MB まで | PLT-005 |
| 内部DB の接続を借りる待ち | 5,000 ミリ秒 | PLT-042 |
| 内部DB の問い合わせの上限（JPA） | 10,000 ミリ秒 | PLT-042 |
| スキーマ | Flyway が正本。Hibernate は検証だけ（`ddl-auto: validate`）。画面の描画まで DB の接続を持ち越さない（`open-in-view: false`） | PLT-041 |
| H2 のコンソール | 使わない | PLT-040 |
| 起動の旗（バナー） | 出さない | PLT-060 |
| Spring Security の既定の利用者 | 作らない（生成したパスワードをログに出さないため） | 03 |
| Content-Security-Policy | `mastersmith.security.content-security-policy` の固定の値 | 02 |
| メールの部品のデバッグ出力 | 使わない（`mail.debug: false`） | 04 |

### PLT-024 起動時の設定の確かめ

| 対象 | 誤りのときの扱い | 詳細 |
|---|---|---|
| 署名鍵（無い・Base64 でない・32 バイト未満） | 起動を止める（設定の名前と必要な長さだけを出す） | 03 |
| 認証の値の範囲（ロックの回数・cost など） | 起動を止める | 03 |
| 招待の有効期限・残す長さ（割り切れない・0 以下） | 起動を止める | 04 |
| DSL の上限（1 バイト未満・履歴 1 未満） | 起動を止める | 06 |
| メールのテンプレート（欠け・壊れ） | 起動を止める | 04 |
| 業務のメニューのアイコンの一覧のファイルの誤り | 起動を止める | 05 |
| 問題の種類（`code`）の重複・アクセスの決まりの順の重複 | 起動を止める | 02 |
| 内部DB の接続先（空・対応しない種類）・移行の失敗 | 起動を止める | PLT-040・PLT-041 |
| 初期管理者の設定（無い・不正） | 作らずに WARN、起動を続ける | 04 |
| 対象DB の設定（一部だけ・不正） | 対象DB を使わずに WARN（項目の名前だけ）、起動を続ける | 07 |
| メール・招待の設定（足りない・不正） | 送らない・招待を 503 にする、起動を続ける | 04 |
| 見た目の設定（許されない値） | 既定を使い、項目ごとに WARN を1件、起動を続ける | 08 |

AC:

- Given `MASTERSMITH_INVITATION_VALIDITY=90m`、When 起動する、Then 起動しない。
- Given `MASTERSMITH_APPEARANCE_BRAND_COLOR=pink`、When 起動する、Then 起動し、WARN が1件出て、ブランドカラーは `blue`。

### PLT-025 転送元のヘッダー

- `MASTERSMITH_WEB_TRUST_FORWARDED_HEADERS=true` のときだけ、`X-Forwarded-For`・`X-Forwarded-Proto`・`X-Forwarded-Host`・`X-Forwarded-Port` を、ほかのどのフィルターよりも先に要求へ反映します（スキーム・Host・ポート・接続元の IP）。既定（`false`）では、これらのヘッダーを無視します。
- 標準の `Forwarded` ヘッダーと `X-Forwarded-Prefix` は、`true` のときも使いません（読むヘッダーを1つの系統に決め、プロキシが消し忘れたもう一方の系統の値を信じないため。2026-12-15 に Spring Framework 7.1 で両方を読む形が削除予定になったときに決めた）。
- 接続元の IP（監査・ログに使う）も、この設定に従います。

AC:

| 設定 | 要求 | 期待 |
|---|---|---|
| `false`（既定） | `X-Forwarded-Host: evil.example.com` を付けて誤りを起こす | エラー応答の `type` の URL は要求の Host（または `MASTERSMITH_WEB_BASE_URL`）から作られ、`evil.example.com` を含まない |
| `true` | `X-Forwarded-Proto: https`・`X-Forwarded-Host: app.example.com` | 要求のスキームと Host にその値が使われる |
| `true` | `Forwarded: host=evil.example.com;proto=http` と、`X-Forwarded-Proto: https`・`X-Forwarded-Host: app.example.com` | `Forwarded` は使われず、`X-Forwarded-*` の値が使われる |

---

## 4. 起動と停止

### PLT-030 起動の順

アプリは次の順に起動します。**要求の受け付け（HTTP の待ち受け）は、1〜5 がすべて終わってから始めます**。途中で「起動を止める」誤りが起きたら、待ち受けを始めずにプロセスを終えます。

| 順 | 処理 | 誤りのとき | 詳細 |
|---|---|---|---|
| 1 | 設定の読み込みと確かめ（PLT-024 の「起動を止める」もの） | 起動を止める | PLT-024 |
| 2 | 内部DB の種類の判断と接続プールの用意（PostgreSQL では接続のたびの文を設定） | 空・対応しない種類は起動を止める | PLT-040 |
| 3 | 内部DB の移行（Flyway。種類ごとの移行の置き場から、未適用の版を順に当てる。適用済みの版の検証を含む） | 起動を止める | PLT-041、09-internal-db.md |
| 4 | スキーマの検証（Hibernate の `validate`。表・列がエンティティと合うか） | 起動を止める | PLT-041 |
| 5a | 初期管理者の作成・救済 | 作らずに WARN／救済の失敗は ERROR を1行。どちらも起動を続ける | 04-users.md |
| 5b | 適用中の DSL の読み込み（適用中のモデルに入れる） | 今の検証を通らない DSL は ERROR を1件出し「適用中の DSL が無い」状態で起動を続ける。内部DB を読めないときは起動を止める | 06-dsl.md |
| 5c | 任意の機能の設定の点検（対象DB・メール・招待・見た目） | 使わずに WARN、起動を続ける | 04・07・08 |
| 6 | HTTP の待ち受けの開始（`8080`） | — | — |
| 7 | 定期の処理の開始（リフレッシュトークンの削除 毎日 3:30、招待の削除 毎日 3:45。時刻は JVM のタイムゾーン） | — | 03・04 |

- 5a と 5b の間の順は決めません（どちらも 4 の後、6 の前）。
- 起動のログ（PLT-060 の JSON）は、外部エクスポートには送りません（送信の仕組みができる前のため）。

AC:

- Given 空の内部DB と正しい初期管理者の設定、When 起動する、Then 最初の `GET /actuator/health` が 200 を返す時点で、移行が最後の版まで当たり、初期管理者でログインできる。
- Given 適用中の DSL が今の書式の検証を通らない、When 起動する、Then 起動は続き、ERROR が1件（DSL の本文を含まない）出て、適用中の DSL が無い状態になる。

### PLT-031 起動時の内部DB の失敗の記録

内部DB の種類の判断・移行の失敗は、**ERROR を1件だけ**記録して起動を止めます。文は固定の `Internal DB startup failed` で、次のキーだけを持ちます。接続先・利用者名・パスワード・ホスト・ポート・例外の文は、どのキーにも入れません。

| キー | 値 |
|---|---|
| `failureKind` | `EMPTY_URL`（接続先が空・空白だけ）・`UNSUPPORTED_KIND`（対応しない種類）・`CONNECTION_FAILED`（SQLState の先頭が `08`・`28`・`3D`）・`MIGRATION_FAILED`（移行の文の失敗、または履歴の表の待ちの上限 SQLState `55P03`）・`MIGRATION_VALIDATION_FAILED`（適用済みの移行の検証の失敗）・`UNKNOWN` |
| `exceptionTypes` | 例外の連なりのクラス名（外側から順、深さ 10 まで、カンマ区切り）。あるときだけ |
| `sqlState` | 連なりで最初に見つかった SQLState。あるときだけ |
| `migrationVersion` | 失敗した移行の版の番号（数字だけ）。取れたときだけ |
| `settingName` | 直す設定の名前 `spring.datasource.url`。`EMPTY_URL`・`UNSUPPORTED_KIND` のときだけ |
| `supportedKinds` | `H2,POSTGRESQL`。`EMPTY_URL`・`UNSUPPORTED_KIND` のときだけ |

- 分類の順: 接続の失敗 → 移行の文の失敗（版の番号つき）→ 待ちの上限（版の番号なし）→ 検証の失敗 → それ以外。
- 起動を止める例外の文は `Internal DB startup failed: <failureKind>` だけで、原因の例外を連ねません。
- 移行が成功したときは、INFO `Internal DB migration finished` を1行出します（キー `migrationMillis`・`migrationCount` だけ）。種類を決めたときは INFO `Internal DB kind resolved`（キー `internalDbKind` に `H2` か `POSTGRESQL`）を1行出します。

AC:

| 入力 | 期待 |
|---|---|
| `MASTERSMITH_DB_URL=jdbc:mysql://db:3306/x` | 起動しない。ERROR 1件、`failureKind=UNSUPPORTED_KIND`・`settingName=spring.datasource.url`・`supportedKinds=H2,POSTGRESQL`。URL の文字列はログのどこにも無い |
| `MASTERSMITH_DB_URL=`（空） | 起動しない。`failureKind=EMPTY_URL` |
| PostgreSQL の接続先でパスワードの誤り | 起動しない。`failureKind=CONNECTION_FAILED`・`sqlState` が `28` で始まる。パスワードはログに無い |

### PLT-032 停止

- 停止の合図（SIGTERM）を受けたら、新しい要求の受け付けを止め、処理中の要求を **最大 30 秒**待ってから止めます（穏やかな停止）。
- コンテナでは java をプロセスの番号 1 にし、合図を Java が直接受けます（PLT-081）。compose の停止の待ちは 45 秒（アプリの 30 秒より長く）です。
- 内部DB が H2 で、接続先に `;DEFRAG_ALWAYS=TRUE` があるときは、停止（DB を閉じる）ときにファイルを詰め直します（PLT-040）。

---

## 5. 内部DB の選び方

### PLT-040 内部DB の種類と接続先

- 内部DB は **H2（組み込み・ファイル保存。既定）**と **PostgreSQL**（選べる）の2種類です。MySQL・MariaDB は内部DB として対応しません（対象DB としては使える。07-business-data.md）。
- 種類は、接続先の URL（`MASTERSMITH_DB_URL`。設定の名前は `spring.datasource.url`）の**先頭だけ**で決めます。前方一致・大文字と小文字を区別・前後の空白を取らない、の決まりです。

| URL の先頭 | 種類 | 移行の置き場 | 接続のたびに流す文 |
|---|---|---|---|
| `jdbc:h2:` | H2 | `classpath:db/migration` | なし |
| `jdbc:postgresql:` | PostgreSQL | `classpath:db/migration-postgresql` | `SET lock_timeout = '2s'` |
| 空・空白だけ | — | — | 起動を止める（`EMPTY_URL`） |
| それ以外（`JDBC:H2:` などの大文字を含む） | — | — | 起動を止める（`UNSUPPORTED_KIND`） |

- 接続のたびの文は、内部DB の接続プールにだけ当て、対象DB の接続には当てません。
- H2 の既定の接続先は `jdbc:h2:file:./data/mastersmith;DEFRAG_ALWAYS=TRUE`（コンテナでは作業ディレクトリが `/app` のため `/app/data/mastersmith`）、利用者は `sa`、パスワードは空です。H2 の TCP サーバー・複数のプロセスからの自動の接続（`AUTO_SERVER`）・H2 のコンソールは使いません。
- `;DEFRAG_ALWAYS=TRUE` は H2 だけの指定で、停止時にファイルを詰め直します（付けないと、DSL の履歴の古い行を消してもファイルが縮まない）。H2 のまま接続先を上書きするときも付けます。PostgreSQL の URL には付けません。
- PostgreSQL の対応する版は **19 系**です。PostgreSQL の内部DB を使うときの接続先の形は `jdbc:postgresql://<ホスト>:5432/<データベース名>`（compose では `internal-db-postgres:5432`）で、利用者・パスワードは `MASTERSMITH_DB_USERNAME`・`MASTERSMITH_DB_PASSWORD` で渡します。
- H2 と PostgreSQL のデータは行き来しません（切り替えても、もう一方のデータは移らない）。
- 表・列・制約の中身と、2種類の移行の対応は 09-internal-db.md が持ちます。2つの移行の置き場は**同じ名前のファイルを同じ数**持ちます（成果物の確かめ PLT-090 の 9 の段の `verifyPostgresMigrationsInWar`）。

AC:

| 入力 | 期待 |
|---|---|
| `MASTERSMITH_DB_URL` を設定しない | H2 で起動し、`./data/mastersmith.mv.db` ができる。INFO `internalDbKind=H2` |
| `MASTERSMITH_DB_URL=jdbc:postgresql://internal-db-postgres:5432/<名前>` と利用者・パスワード | PostgreSQL で起動し、`db/migration-postgresql` の移行が当たる。`SHOW lock_timeout` が `2s` |

### PLT-041 移行（Flyway）とスキーマの検証

- 起動のたびに Flyway で移行を当てます（`validate-on-migrate: true`。適用済みの移行のファイルを書き換えると検証で起動が止まる）。
- 移行は前進のみで、適用済みのファイルを書き換えません。1つ前の版のアプリが動く後方互換を保ちます（配備の決まり PLT-085）。
- ファイルの名前は `V<番号>__<単位>_<内容>.sql` です（例 `V2__u2_user_account.sql`）。
- Hibernate はスキーマを作らず、検証だけを行います（合わなければ起動を止める）。

### PLT-042 内部DB の接続プール

| 項目 | 値 |
|---|---|
| プールの名前 | `mastersmith-db` |
| 接続の数の上限 | `MASTERSMITH_DB_MAXIMUM_POOL_SIZE`（既定 30） |
| 接続を借りる待ちの上限 | 5,000 ミリ秒 |
| 問い合わせの上限（JPA） | 10,000 ミリ秒 |
| JMX の登録・一時停止 | 有効（`register-mbeans`・`allow-pool-suspension`）。H2 をアプリを止めずに詰め直す運用の道具が使う。JMX を外へ公開しない（遠隔の接続を有効にしない） |

- 既知の制約: ログインなどでは、確定の後の監査の記録が業務の接続を持ったまま2本目を借りるため、同時の要求の数がこの上限に達すると監査の記録が欠けうる（02-errors-security.md の監査の共通の形）。

---

## 6. ヘルスチェック

### PLT-050 ヘルスチェックの口

- Web に公開する Actuator の窓口は **`/actuator/health` だけ**です。ログインなしで呼べます。窓口の一覧のページ（`/actuator`）は出しません。
- 応答は状態だけです（部品ごとの内訳・詳細・`liveness`・`readiness` のグループを出さない）。

| 状態 | 状態コード | 本文 |
|---|---|---|
| 健全 | 200 | `{"status":"UP"}` |
| 不健全 | 503 | `{"status":"DOWN"}` |

- 健全の判定に使うのは、**制限時間付きの内部DB の確認**だけです（ほかに常に UP の確認を含む）。ディスクの空き・SSL・メール（SMTP）・Spring Boot の既定の DB の確認は使いません（SMTP の状態でヘルスチェックを左右しない）。対象DB の状態もヘルスチェックに含めません。
- 応答の `Cache-Control` は `no-store` です（PLT-004）。

### PLT-051 制限時間付きの内部DB の確認

- 確認は専用のスレッド1本で行い、内部DB の接続プールから接続を1本借りて `SELECT 1` を1回流します。接続を借りる待ちも制限時間に含めます。
- 制限時間（`MASTERSMITH_HEALTH_DB_TIMEOUT`、既定 2 秒）の内に終われば UP、終わらなければ確認を中断して DOWN です。
- 前の確認がまだ終わっていなければ、新しい確認を始めずに DOWN を返します（内部DB が応答しない間に要求が続いても、スレッドや接続を使い果たさない）。
- DOWN にしたときは WARN を1件出します（キー `reason` に `timeout`・`error`・`previous-check-running`・`submit-failed`。`timeout` では `timeoutMillis`、`error`・`submit-failed` では例外の型の名前 `errorType`。値・接続先は出さない）。

AC:

| 状況 | 期待 |
|---|---|
| 内部DB が動いている | 200 `{"status":"UP"}`、2 秒以内 |
| 内部DB の問い合わせが 2 秒を超えて返らない | 約 2 秒で 503 `{"status":"DOWN"}`、WARN `reason=timeout`・`timeoutMillis=2000` |
| 上の確認が返らない間にもう一度呼ぶ | すぐに 503、WARN `reason=previous-check-running` |
| `GET /actuator/health/db` | 404（部品ごとの窓口を出さない） |

---

## 7. ログ・トレース・指標・外部エクスポート

### PLT-060 構造化ログの形式

- アプリのログは**標準出力だけ**に、**1行1件の JSON** で同期して書きます。ファイルへの出力は持ちません。起動の旗（バナー）は出しません。
- 1件の項目は次のとおりで、この並びで出します。

| 項目 | 内容 |
|---|---|
| `timestamp` | ISO 8601、ミリ秒とタイムゾーンの時差つき（`yyyy-MM-dd'T'HH:mm:ss.SSSXXX`。JVM のタイムゾーン。既定の配備では `+09:00`） |
| `level` | `TRACE`・`DEBUG`・`INFO`・`WARN`・`ERROR` |
| `logger` | ロガーの名前 |
| `thread` | スレッドの名前 |
| `message` | 文。中の改行（CRLF・CR・LF の1つ）は ` ⏎ `（前後に空白を置いた U+23CE）1つに置き換え、値に改行を残さない |
| `traceId`・`spanId` | 要求の中のとき（MDC のうちこの2つだけ） |
| 呼び出し側のキーと値 | ログを出す側が渡したキーと値（文字列の連結ではなく、キーと値で渡す） |
| `exception` | 例外があるときのスタックトレース |

- 呼び出し元の場所（クラス・行）とホスト名は出しません。
- 例外のログは、例外を応答に変える境界で1回だけ出します。想定内の業務の誤り（4xx）は WARN 以下でスタックトレースなし、想定外（5xx）は ERROR でスタックトレースつきです（02-errors-security.md）。
- JVM の標準の `JAVA_TOOL_OPTIONS`・`JDK_JAVA_OPTIONS` を使わない（起動のときに JSON でない行を出すため。PLT-081）。

AC:

- Given アプリが動いている、When 標準出力の任意の行を JSON として読む、Then すべての行が1つの JSON の物で、`timestamp`・`level`・`logger`・`thread`・`message` を持つ。
- Given 改行を含む文のログ、Then `message` の値に `\n` が無く、` ⏎ ` が入っている。
- Given 要求の中で出た WARN、Then `traceId` を持ち、その値は同じ要求のエラー応答の `traceId`（02-errors-security.md）と同じ。

### PLT-061 ログに出さないもの（ロガーの止め方）

秘密情報・個人に関する値・接続情報がログに出ないよう、次のロガーを **OFF** に固定します。配備した環境で有効にしません。

| ロガー | 止める理由 |
|---|---|
| `org.mariadb.jdbc`・`org.postgresql`・`com.mysql.cj` | JDBC のドライバーのログが接続先・ユーザー名・例外の文を含むため（`org.postgresql` は内部DB の PostgreSQL にも効く） |
| `org.eclipse.angus`・`jakarta.mail` | メールの部品のログが宛先・SMTP の応答・資格情報を含むため |
| `org.hibernate.orm.jdbc.error` | 一意の制約の違反の文に重なった値（メールアドレス・名前）が入るため |
| `org.apache.catalina.core.ContainerBase.[Tomcat].[localhost].[/].[dispatcherServlet]` | フィルターの中の想定外の例外が、`traceId` を持たない行と `/error` の行の2行の ERROR になるため（`/error` の側の1行だけを残す） |
| `org.springframework.jdbc.core.StatementCreatorUtils` | 文の引数の値（ロールの ID・権限の値など）を TRACE に出すため |
| `org.springframework.web.servlet.mvc.method.annotation.RequestResponseBodyMethodProcessor`・`org.springframework.web.servlet.mvc.method.annotation.HttpEntityMethodProcessor`・`org.springframework.web.method.HandlerMethod` | 要求と応答の本文・コントローラーの引数を、文字列にして DEBUG・TRACE に出すため（本文の型は値を伏せない。PLT-064） |

- 既定のレベルは `root` が INFO です。
- 依存のライブラリのロガー（Hibernate・Tomcat・Hikari・Spring のトランザクションと Security・`DispatcherServlet` など）は、DEBUG・TRACE にすると SQL に渡す値・要求の全文・接続先などを出しえます。これらは止めず、配備した環境では `root` を INFO 以上にして、これらのロガーを DEBUG 以下にしません。
- 何をログに出してはいけないか（パスワード・トークン・メールアドレスなど）の共通の決まりは 02-errors-security.md の担当です。

AC:

- Given 対象DB の認証の失敗、Then アプリのログにユーザー名・接続先が出ない（アプリが出す WARN の理由の区分と `sqlState` だけ）。

### PLT-062 トレース

- すべての要求にトレース（トレースID・スパンID）を割り当てます。トレースID は自前で作らず、分散トレースの仕組み（Micrometer Tracing と OpenTelemetry）が割り当てた値を使います。
- 伝え方は **W3C Trace Context**（`traceparent`）です。バゲージは使いません。
- 外部へ送るトレースの割合は `MASTERSMITH_TRACING_SAMPLING_PROBABILITY`（既定 1.0）です。トレースID は割合によらず、すべての要求のログ・エラー応答・監査の記録に付きます。
- 観測の記録（トレースの属性・指標のタグ）から、要求の URL の**問い合わせの部分（`?` 以降）を取り除きます**。URL を値に持つ属性（`http.url`・`url.full`・`url.path`・`http.target`・`uri`）は `?` の前までにし、問い合わせだけを表す属性（`url.query`・`http.query`）は消します。
- 外部へ送るトレースから、例外のメッセージとスタックトレース（`exception.message`・`exception.stacktrace`）を取り除き、例外の型の名前（`exception.type`）だけを残します。スパンの状態の説明も空にします（状態の ERROR は残す）。

AC:

- Given 外部エクスポートを有効にし、`GET /api/no-such-api?token=x` を送る、Then 受け手に届いたスパンの属性のどこにも `token=x` が無い。
- Given 例外で終わった要求、Then 受け手に届いたスパンの例外の出来事に `exception.type` はあり、`exception.message` は無い。

### PLT-063 外部エクスポート（OpenTelemetry・OTLP）

- 外部エクスポートは**既定で無効**です。`MASTERSMITH_OBSERVABILITY_EXPORT_ENABLED=true` の1つで、トレース・ログ・指標の3つの送信をまとめて有効にします。無効のときは送信の仕組みを作りません。
- 送り先は OTLP の HTTP で、`MASTERSMITH_OBSERVABILITY_EXPORT_ENDPOINT`（既定 `http://localhost:4318`）の下の次の道です。

| 信号 | 道 | 時間切れ | 送り方 |
|---|---|---|---|
| トレース | `<ベース>/v1/traces` | 10 秒 | 上限付きの待ち行列から、要求と切り離して送る |
| ログ | `<ベース>/v1/logs` | 10 秒 | 同上 |
| 指標 | `<ベース>/v1/metrics` | 読みの待ち 10 秒 | 60 秒ごと |

- 送信の失敗は WARN のログになるだけで、要求の処理を止めません。待ち行列があふれたら捨てます。
- 資源の属性 `service.name` は `mastersmith` です。
- ログは、標準出力への出力をそのまま残したうえで、送信の出力を足します。ログのキーと値は、**キーの名前そのもの**の属性として送ります（例 `dsl.operation`・`userId`・`code`）。
- 外部へ送るログのうち、個人に関する値を持つ4つのキー **`email`・`enteredEmail`・`sourceIp`・`userAgent`** は、キーを残して値を `[REDACTED]` に置き換えてから送ります（値の型によらず文字列）。ほかの属性・本文・時刻・重大度・トレースの情報はそのまま送ります。標準出力のログは置き換えません。
- 起動の前半のログ（送信の仕組みができる前）は送りません。

AC:

- Given 外部エクスポートが無効（既定）、Then アプリは OTLP の受け手へ接続しない。
- Given 有効、When キー `email`（または `enteredEmail`・`sourceIp`・`userAgent`）を持つログが出る、Then 受け手に届いたログのその属性の値は `[REDACTED]`、標準出力の同じ行は元の値。
  - 注: 現行のアプリのログは、この4つのキーを使っていません（メールアドレスはログに出さない決まり。初期管理者のログは伏せ字の `maskedEmail` を使う）。置き換えは、キーを使うログが足されたときの守りです。
- Given 有効で受け手が止まっている、When API を呼ぶ、Then 応答は変わらず、送信の失敗の WARN が出る。

### PLT-064 メソッドの呼び出しの追跡（TRACE）

- `web`・`service`・`domain`・`repository` の層の部品のメソッドの入る・出る・例外を、そのクラスの名前のロガーが **TRACE のときだけ**文字列で出します（既定の INFO では出ない）。文言は PLT-021 の `MASTERSMITH_TRACE_*` で変えられます。
- 対象の外: フィルター、設定クラス、設定値の record、起動クラス、追跡の仕組み自身。
- 引数と戻り値は、宣言の型で一律に伏せて出します。そのまま出すのはプリミティブ・その包む型・列挙・`null` だけで、ほかの型（文字列・record・コレクション・`Object` など）は `toString` を呼ばずに `型の単純名[***]` にします（`Object` と宣言した所は、中身が数でも伏せます）。そのため、個人に関する値・秘密を持つ型の `toString` を伏せる形にする必要はありません（02-errors-security.md の SEC-017）。
- 行の排他の失敗（待ちの上限切れ・行き詰まり）の例外は、文言を例外のクラスの名前だけにし、スタックトレースを出しません（例外の文に行の全部の列の値が入りうるため）。
- 現行の作りは Spring の `CustomizableTraceInterceptor` です（参考）。

### PLT-065 指標

- 指標には共通のタグ `application=mastersmith` を付けます。
- 応答時間の指標は、決めた境界だけのバケットを持ちます（既定の数十のバケットは使わない）。

| 指標 | 境界 |
|---|---|
| `http.server.requests` | 100ms・250ms・500ms・1000ms・2000ms・5000ms（と `+Inf`） |
| `mastersmith.mail.send` | 100ms・250ms・500ms・1000ms・2000ms・5000ms・10000ms（と `+Inf`） |

- 指標は外部エクスポート（PLT-063）でだけ外へ出します。Actuator の指標の窓口（`/actuator/metrics`・`/actuator/prometheus`）は公開しません。
- 手元の監視（Grafana のダッシュボードと警報）は運用の補いで、規範ではありません（`docs/operations.md`）。

---

## 8. 成果物と配備

### PLT-080 成果物（実行可能 WAR）

- 成果物は、画面のビルドの結果を同梱した**実行可能 WAR** `mastersmith.war` の1つです（`./gradlew :backend:bootWar` で `backend/build/libs/mastersmith.war`）。`java -jar mastersmith.war` で起動します。
- 画面のビルドの結果（`frontend/dist` の中身）を WAR の `WEB-INF/classes/static/` に入れます。DSL の JSON Schema の正本（`backend/src/main/resources/dsl/dsl-schema-v2.json`）は `static/dsl/` にも写して公開します（06-dsl.md）。
- 組み込みの Tomcat は `providedRuntime` にし、外部のサーブレットの入れ物に置く WAR としても使える形にします。普通の（実行可能でない）WAR のタスクは作りません。
- 成果物の版はコミットのハッシュで識別します。CI は検査を通った WAR を、名前にコミットのハッシュを入れて保存します（`mastersmith-<コミットのハッシュ>`、30 日）。
- 部品表（SBOM）は、配備先が決まるまで作りません。

AC:

- Given `./gradlew :backend:bootWar`、Then WAR の中に `WEB-INF/classes/static/index.html`・`WEB-INF/classes/static/assets/`・`WEB-INF/classes/static/dsl/dsl-schema-v2.json`・`WEB-INF/classes/db/migration/`・`WEB-INF/classes/db/migration-postgresql/` がある。

### PLT-081 コンテナのイメージ（Dockerfile）

- 1段のイメージで、Gradle で作った WAR を写すだけです（イメージの中でビルドしない。イメージを作り直しても WAR は作り直さない）。
- 土台のイメージは Eclipse Temurin の **JRE 25**（Ubuntu noble）で、版の番号のタグと複数アーキテクチャの index のダイジェストで固定します。
- root 以外の専用の利用者（番号 `10001:10001`、名前 `mastersmith`）で動かし、作業ディレクトリは `/app`、内部DB の置き場 `/app/data` はその利用者だけが読み書きできる（`700`）ようにします。
- 公開する番号は `8080` です。
- 起動の命令は、次の **既定の JVM の引数** に `MASTERSMITH_JAVA_OPTIONS`（空白で区切る。ファイル名の展開をしない）を続け、`-jar /app/mastersmith.war` で起動します。`exec` で java をプロセスの番号 1 にします。

| 既定の JVM の引数 | 意味 | 必須 |
|---|---|---|
| `-XX:MaxRAMPercentage=50.0` | 最大ヒープはコンテナのメモリの上限の 50% | 規範（既定値） |
| `-XX:+ExitOnOutOfMemoryError` | ヒープが尽きたら JVM を止める（中途半端に動き続けない） | 規範 |
| `-Duser.timezone=Asia/Tokyo` | JVM のタイムゾーン（ログの時刻・定期の処理の時刻） | **必須**（PLT-083） |
| `-Dh2.compactThreads=1` | H2 の閉じるときの詰め直しを 1 本のスレッドで行う（複数のスレッドでは H2 2.4.240 の中の競合で詰め直しが中断されうる） | **必須**（PLT-083） |

AC:

- Given イメージ、When `docker run --rm --entrypoint id mastersmith2:local`、Then `uid=10001`。
- Given コンテナが動いている、Then コンテナの中のプロセスの番号 1 が java で、引数に `-Duser.timezone=Asia/Tokyo` と `-Dh2.compactThreads=1` がある。
- Given `MASTERSMITH_JAVA_OPTIONS=-XX:MaxRAMPercentage=60.0`、Then 最大ヒープはメモリの上限の 60%（後ろの指定が勝つ）。

### PLT-082 compose（手元の配備）

`compose.yaml`（プロジェクトの名前 `mastersmith2`。コンテナ・ボリュームの名前とアプリのイメージの名前 `mastersmith2:<タグ>` はここから決まり、同じ PC の別のプロジェクトと重ねない）は次のサービスを持ちます。既定の起動（`docker compose up -d --build`）で動くのは `app` だけで、ほかは profile を選んだときだけ動きます。

| サービス | profile | 役目 | 主な決まり |
|---|---|---|---|
| `app` | （既定） | アプリ | 番号は `127.0.0.1` にだけ結ぶ（PC の側の番号は `MASTERSMITH_HTTP_PORT`、既定 8080）。`.env` を読む（無くてもよい）。`TZ=Asia/Tokyo`。ボリューム `mastersmith-data` を `/app/data` に。CPU の上限 `MASTERSMITH_CONTAINER_CPUS`（既定 4）、メモリの上限 `MASTERSMITH_CONTAINER_MEMORY`（既定 2g）。停止の待ち 45 秒。`restart: "no"`。ログは json-file（10m×3） |
| `internal-db-postgres` | `internal-db-postgres` | 内部DB 用の PostgreSQL 19 | 番号を PC に開けない（`internal-db-postgres:5432`）。`MASTERSMITH_INTERNAL_DB_POSTGRES_*` を渡す。健全の判定は `pg_isready -h 127.0.0.1`。メモリ 512m。ボリューム `mastersmith-internal-db-postgres`。`app` はこれが健全になるまで起動を待つ（profile を選ばないときは依存が外れる） |
| `targetdb-postgres`・`targetdb-mysql`・`targetdb-mariadb` | 同じ名前 | 手元で試す対象DB（見本のスキーマ） | 番号を PC に開けない。`.env.targetdb` を読む（アプリのコンテナには渡さない） |
| `mailpit` | `mail` | 手元でメールを受けて見せるだけの受け手（外へ中継しない） | `127.0.0.1:8025`（画面と API）・`127.0.0.1:1025`（SMTP）。ボリュームを置かない |
| `otel-collector` | `observability` | 受け取った信号を標準出力に出すだけの OTLP の受け手 | — |
| `lgtm` | `monitoring` | 手元の監視（受け手・Prometheus・Loki・Tempo・Grafana） | 画面だけ `127.0.0.1:3000` |

- すべてのイメージは、版のタグとダイジェストで固定します。内部DB の PostgreSQL のイメージは、見本の対象DB の PostgreSQL と同じ版・ダイジェストにし、上げるときは一緒に上げます。
- アプリのコンテナの健全の判定は、PLT-084 のとおりです。

AC:

- Given `.env` に署名鍵だけを入れた、When `docker compose up -d --build --wait`、Then `app` が healthy になり、`http://localhost:8080/actuator/health` が 200。PC の他のアドレス（`127.0.0.1` 以外）からは届かない。
- Given `--profile internal-db-postgres` と 6 つの設定（`MASTERSMITH_INTERNAL_DB_POSTGRES_*` の3つと `MASTERSMITH_DB_URL`・`_USERNAME`・`_PASSWORD`）、When 起動する、Then `internal-db-postgres` が healthy になってから `app` が起動し、内部DB は PostgreSQL になる。

### PLT-083 そろえる必須の値（タイムゾーン・H2 の詰め直し）

次の値は、本番の起動・テストの JVM・E2E の起動のすべてで**同じ値**にそろえます。変えるときは、すべての場所を同じ値に変え、変えたことを配備の記録に書きます。

| 値 | そろえる場所 |
|---|---|
| タイムゾーン `Asia/Tokyo` | Dockerfile の `-Duser.timezone`、compose の `app` の `TZ`、テストの JVM の `user.timezone`、E2E の起動 |
| `h2.compactThreads=1` | Dockerfile の起動の命令、テストの JVM、E2E の起動 |

- 保存する時刻は、タイムゾーンに依らない時点（UTC）として扱います。JVM のタイムゾーンは、ログの時刻の表示と定期の処理の時刻にだけ効きます。業務データの日時の受け渡しと画面の時刻は、この値に依りません（07-business-data.md・08-ui.md）。
- 時計（`java.time.Clock`）はアプリで1つを UTC で持ち、各機能はこれを使います（テストで差し替えるため）。

### PLT-084 コンテナの健全の判定

- イメージに curl・wget が無いため、bash だけで `GET /actuator/health` を `127.0.0.1:8080` へ送り、応答の1行目が ` 200 ` を含めば健全とします。
- 間隔 30 秒・待ち 5 秒・3 回・起動の猶予 40 秒（猶予の間は 2 秒ごと）です。

### PLT-085 配備と戻しの決まり

- 配備のたびに、起動の確かめ（ヘルスチェック）と最低限の動作の確かめ（スモークテスト）を行い、通るまで配備の完了とみなしません。
- すべての配備に戻し方（直前の版の成果物での再配備）を用意します。手元の配備では、配備の前に今のイメージに戻し用のタグを付けて残します。
- 内部DB のスキーマの変更は前進のみとし、1つ前の版のアプリが動く後方互換を保ちます。データの形を変えるときは、広げてから縮める二段にします（09-internal-db.md）。
- 当面の配備先は開発者の PC の上のコンテナだけです。クラウドの基盤・HTTPS（`Strict-Transport-Security` を含む）・SBOM・`v*` のタグでの公開のリリースは、配備先が決まったときに決めます。
- 配備先が決まるまで、実在の宛先・外部の SMTP へメールを送りません（04-users.md）。

---

## 9. 品質の関門（検査とテスト）

この節の決まりは、クローンの開発の進め方の規範です（アプリの外から見える振る舞いではありませんが、同じ品質の基準で作るために再現します）。手順の詳細は `docs/verification.md` にあります。

### PLT-090 1コマンドの検査（全件の `./gradlew verify`）

統合の前の関門は、Gradle のタスク1つ `./gradlew verify` です。画面の検査（npm）と外部の道具（Gitleaks・OSV-Scanner）も Gradle から呼びます。次の段を順に流し、1つでも失敗したら後ろの段を流しません。CI も同じタスクを呼びます。

| 順 | 段 | 内容 | 失敗の基準 |
|---|---|---|---|
| 0 | 準備（`verifyPrepare`） | 道具の確認（Node 26・npm・git）、make-you-chic-ui の `npm ci` とビルド、2つのサブモジュールの追跡されるファイルが変わっていないこと、画面の `npm ci` | 道具が無い・版が違う（入れ方を示して失敗。黙って飛ばさない）、サブモジュールが変わっている |
| 1 | フォーマット（`verifyFormat`） | Java: Spotless（palantir-java-format、インデント 4・1行 120 文字）とライセンスヘッダー（Java・Gradle の Kotlin DSL・メールのテンプレート）。画面: Prettier（セミコロンなし・シングルクォート・末尾カンマ all・1行 100 文字・インデント 2） | 差があれば失敗 |
| 2 | リンタ（`verifyLint`） | oxlint・ESLint・Stylelint | 誤りがあれば失敗 |
| 3 | ライセンスヘッダー（`verifyLicense`） | 画面のファイル（`.ts`・`.tsx`・`.js`・`.mjs`・`.cjs`・`.css`・`.html`・`.svg`）と `perf/`・`scripts/` の `.mjs`・`.js` の Apache License 2.0 のヘッダー、自作の SVG の中身の許可リスト | ヘッダーが無い・SVG に許さない中身 |
| 4 | ビルド（`verifyBuild`） | Java のコンパイル、`tsc --noEmit`、Vite のビルド、`dist` の素材の確かめ | 失敗すれば失敗 |
| 5 | 単体テスト（`verifyUnitTest`） | JUnit（名前が `Test` で終わるクラス）、Vitest（カバレッジを測る1回。画面のカバレッジの下限もここで判定する） | 1件でも失敗。画面は PLT-092 の下限を下回っても失敗 |
| 6 | 結合テスト（`verifyIntegrationTest`） | 名前が `IT` で終わるクラス（Spring と組み込みの H2、対象DB の3種類のコンテナ、JVM の中のテスト用の SMTP の受け手） | 1件でも失敗 |
| 7 | カバレッジ（`verifyCoverage`） | JaCoCo（単体＋結合の記録）。画面の `@vitest/coverage-v8` は 5 の段で判定する | PLT-092 の下限を下回る |
| 8 | 安全の検査（`verifySecurity`） | SpotBugs＋FindSecBugs、OSV-Scanner、Gitleaks（履歴全体）、負荷の試験の記録の JWT の形の検査 | PLT-093 |
| 9 | 成果物（`verifyArtifact`） | 実行可能 WAR、WAR の中の DSL の JSON Schema と正本の一致、WAR の中の PostgreSQL 用の移行が H2 用と同じ名前・同じ数であること、WAR の中の素材（アイコン・favicon）と `frontend/public/` の一致、初回の読み込みの JavaScript の量 | 一致しない（量は 500KB を超えても警告だけ） |

- 全件の `verify` はコンテナの実行環境があることを前提にします（対象DB の結合テストを、版を固定したイメージのコンテナで毎回流す）。手元でコンテナの実行環境が無いときは、警告を出して対象DB のテストだけを飛ばします（黙って飛ばさない）。飛ばした状態では統合しません。CI では必ず流します。
- `-PitForks=<N>`（1 以上の整数）で結合テストを N 個の JVM に分けて流せます。

AC:

- Given どれか1つのソースのライセンスヘッダーを消した、When `./gradlew verify`、Then 1 か 3 の段で失敗し、後ろの段は流れない。

### PLT-091 統合の前の速い入口（`./gradlew verifyQuick`）

- `verify` と同じ段と順から、結合テスト・バックエンドのカバレッジの下限の判定を外したものです。バックエンドのカバレッジは、単体テストの記録だけの参考値を `backend/build/reports/jacoco/quick/` に出して表示し、判定しません。画面のカバレッジの下限は判定します。
- `-PitTests=<クラス名の形>`（カンマ区切り）を付けたときだけ、当たる結合テストを 6 の段の位置で流します。当たるものが無い・空の値は失敗にします。付けたときは、コンテナの実行環境が無いと対象DB のテストを飛ばさずに失敗にします。
- `verify` に `-PitTests` を付けると失敗にします（`verify` は全件を流す入口のため）。
- 全件の `verify` を流す場面: Intent の最後の Build and Test、リリースの前（`develop` から `main` への取り込みの前）、依存の更新の取り込みの前。それ以外の統合の前は `verifyQuick` を流します。

### PLT-092 カバレッジの下限

| 対象 | 行 | 分岐 | 範囲 |
|---|---|---|---|
| バックエンド（JaCoCo、単体＋結合） | **80% 以上** | **70% 以上** | 全体の合計（パッケージごとには当てない） |
| 画面（`@vitest/coverage-v8` の `thresholds`） | **80% 以上** | **70% 以上** | 全体の合計 |

- 計測から外すのは、アプリの起動クラス、設定値だけのクラス（名前が `Properties` で終わるもの）、自動生成コード、`vendor/` の下、画面の入口（`src/main.tsx`）と型の宣言だけです。除外を後から増やして実質的に下限を下げることはしません。
- 下回ったらビルドを失敗にします。

AC:

| 値 | 期待 |
|---|---|
| あるパッケージの行 79.9%（全体は 85%） | `verify` が失敗 |
| 全体の分岐 70.0% ちょうど | 通る |

### PLT-093 安全の検査の基準

| 道具 | 対象 | 統合を止める（失敗） | 警告だけ |
|---|---|---|---|
| SpotBugs＋FindSecBugs | バックエンドの本体（テストは対象外） | 確からしさ priority 1（High）の指摘。パターン名が `SQL_` で始まるもの・`PREDICTABLE_RANDOM`・`SMTP_HEADER_INJECTION` は priority によらず失敗 | それ以外。誤検知は `backend/config/spotbugs-exclude.xml` に理由を書いて外す |
| OSV-Scanner | `backend/gradle.lockfile`・`frontend/package-lock.json`・`vendor/make-you-chic-ui/package-lock.json` | バックエンドの High 以上（CVSS 7.0 以上）。画面の実行時の依存（推移を含む。make-you-chic-ui の実行時の依存を含む）の High 以上。開発用の依存のうち成果物を作る道具（`config/npm-build-tools.txt` の一覧。Vite・Rollup・esbuild・TypeScript など）の High 以上。すべての npm の依存の悪意のあるパッケージ（ID が `MAL-` で始まる）は重大度によらず | それ以外。重大度の分からないもの |
| Gitleaks | リポジトリの履歴全体 | 1件でも検出 | — |

- 秘密情報の検出は、コミットの直前（pre-commit のフック。Gitleaks とフォーマットの確かめ）と CI の両方で行います。誤検知の除外は、秘密情報でないと確かめたものに限り、`.gitleaks.toml` に理由を書き、パスと値の形の両方で絞ります。
- 依存の取得元は Maven Central だけです（PLT-010）。

### PLT-094 CI

- GitHub Actions（`.github/workflows/ci.yml`）で、`develop` へのプッシュと `v*` のタグのプッシュと手動の実行のときに、`./gradlew verify -PitForks=<N>` を流します（N は手動の入力 `it_forks`、無ければ既定 3。1〜8 の整数に限る）。上限の時間は 60 分です。
- CI はサブモジュールを固定先のコミットで取り、履歴を全部取得し（Gitleaks のため）、JDK 25（Temurin）・Node 26 を入れ、Gitleaks と OSV-Scanner を版と SHA-256 を固定して入れます。使う Actions はコミットのハッシュで固定します。CI は秘密情報を使いません（権限は `contents: read`）。
- 検査を通った WAR を成果物として保存します（PLT-080）。
- 手動の実行の入力 `internal_db_postgres` が true のときだけ、内部DB の PostgreSQL の結合テスト（PLT-096）も流します。
- 規模・テストの件数・カバレッジを実行の要約に書き、カバレッジの HTML の報告を保存します（成否で CI を失敗にしない）。
- `v*` のタグのときは、検査を通った WAR を添付した GitHub のリリースを作ります（配備先が決まるまでタグを付けない運用。PLT-085）。

### PLT-095 テストの置き方の決まり

- Java: 単体テストは名前が `Test` で終わるクラス、Spring や DB を起動する結合テストは名前が `IT` で終わるクラスとし、分けて流します。テストの JVM には `h2.compactThreads=1`・`user.timezone=Asia/Tokyo` を渡します（PLT-083）。
- 内部DB を使うテストは、組み込みの H2 を基本にします。対象DB（MySQL・MariaDB・PostgreSQL）の結合テストは、版を固定したイメージのコンテナで起動した実際の DB で行い、H2 やモックで代えません。
- 画面のテストは対象と同じ場所の `*.test.ts`・`*.test.tsx` に置き、Vitest＋Testing Library（jsdom）＋user-event＋vitest-axe で書きます。アクセシビリティの検査は画面ごとに、その画面が描く状態（Modal を開いた状態・誤りの表示など）で行います。
- テストの説明文は英語、テストデータのメールアドレスは予約のドメイン（`example.com` など）だけにします。
- 時刻に依る処理は注入できる時計で書き、テストで `sleep`・実時刻に頼りません。

### PLT-096 明示して流すテスト（E2E・内部DB の PostgreSQL）

| テスト | 入口 | 流す場面 |
|---|---|---|
| 画面からの一連の操作（E2E、Playwright） | `./gradlew e2eTest`（ビルドした WAR を起動して流す） | Intent の最後と、リリースの前。`verify`・CI には入れない |
| 内部DB の PostgreSQL の結合テスト（JUnit のタグ `internal-db-postgres`） | `./gradlew :backend:internalDbPostgresTest` | 必要と判断したときに明示して流す。`verify`・`verifyQuick`・CI の通常の実行には入れない（CI では手動の入力でだけ流す）。H2 で代えない |

- `internalDbPostgresTest` は、1件も流れなければ失敗にします。手元でコンテナの実行環境が無いときは警告を出して飛ばし、CI では飛ばさずに失敗にします。

---

## 10. 言語（i18n）の既定

### PLT-100 表示言語

- 表示言語は **日本語（`ja`）と英語（`en`）** の2つで、既定は日本語です。画面の文言は日本語と英語の両方を用意し、鍵の組は2つの言語で同じにします（片方だけの鍵・空の文言を置かない）。
- 画面は、ブラウザの希望の言語（`navigator.languages`）を優先の順に見て、地域を除いた先頭（`en-US` なら `en`）が最初に `ja` か `en` に当たったものを使い、どれにも当たらなければ日本語にします。ログインした利用者の言語の設定がある場合の扱いは 04-users.md・08-ui.md が持ちます。
- サーバーが言語で文を変えるとき（エラーの説明の文など）は、要求の `Accept-Language` を q 値の大きい順（q=0 は除く。同じ q は書かれた順）に見て、先頭の言語部分が最初に `ja` か `en` に当たったものを使います。ヘッダーが無い・形が正しくない・どれにも当たらないときは日本語にします。見る言語の数は 50 個までです。
- コード中のコメント・コミットのメッセージ・文書は日本語で書きます（テストの説明文は英語）。

AC:

| `Accept-Language` | 使う言語 |
|---|---|
| （無し） | `ja` |
| `en-US,en;q=0.9,ja;q=0.8` | `en` |
| `fr-FR,fr;q=0.9` | `ja` |
| `ja;q=0,en;q=0.5` | `en` |
| `de,EN-gb;q=0.7` | `en` |
| `!!!` | `ja` |

---

## 注（実装と補いの資料の食い違い）

実装を正として書いた箇所です。

1. **内部DB の種類の判断**: `docs/internal-db.md` の冒頭は「`jdbc:postgresql:` なら PostgreSQL、それ以外は H2」と書いていますが、実装（`internaldb/platform/InternalDbUrlResolver`）は `jdbc:h2:` なら H2、`jdbc:postgresql:` なら PostgreSQL、空は `EMPTY_URL`、それ以外は `UNSUPPORTED_KIND` で起動を止めます（PLT-040・PLT-031）。
2. **成果物の段の一覧**: `docs/verification.md` の 9 の段の表と `verify`／`verifyQuick` の比べの表は、`verifyPostgresMigrationsInWar`（WAR の中の PostgreSQL 用の移行が H2 用と同じ名前・同数か）を挙げていません。実装（`build.gradle.kts` の `verifyArtifact`）は含みます（PLT-090）。
3. **`.env.example` の JVM の既定の引数の説明**: `.env.example` は既定の引数を「最大ヒープはメモリの上限の 50%、タイムゾーン Asia/Tokyo」とだけ書いていますが、実装（`Dockerfile`）は `-XX:+ExitOnOutOfMemoryError` と `-Dh2.compactThreads=1` も含みます（`docs/configuration.md` は4つとも書いている。PLT-081）。
4. **`.env.example` の節の見出し**: 「内部DB（H2）」の節に `MASTERSMITH_DB_URL` などを置いていますが、同じ項目を PostgreSQL のときにも使います（PLT-040）。
5. **`MASTERSMITH_MAIL_FROM_NAME`・見た目の設定の既定値**: `application.yaml` の既定は空で、空のときにアプリが `MasterSmith`・`blue`・`sans` を使います。`docs/configuration.md` の既定値の列はアプリが使う値を書いており、仕様もそれに合わせました（PLT-021）。
6. **`aidlc/spaces/default/codekb/mastersmith2/technology-stack.md`（11/14 時点）**: 「PostgreSQL の部品 `flyway-database-postgresql` は無い」と書いていますが、今の `backend/build.gradle.kts` は `runtimeOnly(libs.flyway.database.postgresql)` を持ちます。i18next・react-i18next の版も古い値です（今は `^27.1.1`・`^18.0.1`）。版の値は仕様の規範ではないため、本文には書いていません。

## 確かめきれなかった点

- `GET /actuator/health/<部品の名前>` の応答（PLT-051 の AC で 404 とした）は、設定（`show-components: never`）からの読みで、実際の要求では確かめていません。
- `/api/**` の見つからない道の応答の形（PLT-003）は、アクセスの決まりの読みからの推定で、02-errors-security.md の記述と突き合わせてください。
- 圧縮の大きさのしきい値（PLT-005 の 2KB）は Spring Boot の既定の値で、アプリの設定には書かれていません。
