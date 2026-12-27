# Project-Level Rules

> Project-specific specialisation and corrections. Loaded after `org.md` and
> `team.md` as strict-additive guidance; contradictions with broader policy
> are rejected. Populated by practices-discovery and the self-learning loop.
>
> Use sparingly: most teams don't need a project layer. Reach for it
> only when this specific project needs stable, durable guidance beyond the
> team practice (for example, package-specific release checks or an additional
> regression suite for a legacy component).

## Way of Working

- ローカルの1コマンドの検査は Gradle のタスクを入口にする。全件の入口は `./gradlew verify`、統合の前の速い入口は `./gradlew verifyQuick`（`verify` の段の表からタスクを外したもの。使い分けは `team.md` の Way of Working）とし、フロントエンドの検査（npm）と外部の道具（Gitleaks・OSV-Scanner）も Gradle から呼ぶ。CI は全件の `./gradlew verify` を呼ぶ。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:infrastructure-design:62d8de5982127d518cdf7b11cd3ae4dbf5764a9bb03b3861724f28dd11b92945 -->

## Walking Skeleton

## Testing Posture

- テストの件数やカバレッジを報告するときは、`./gradlew verify` がテストのタスクを UP-TO-DATE で飛ばすことがあるため、`:backend:cleanTest :backend:cleanIntegrationTest` を付けた全件の `./gradlew verify` で実行し直し、実測の数字だけを報告する。`./gradlew verifyQuick` の JaCoCo の値は単体テストだけの参考値で、カバレッジの報告には使わない。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:build-and-test:0cb06418ec91709472835a5f5f3278309672385a651295cb7d541197c7521196 -->
- 実際のブラウザのアクセシビリティの検査（axe）は、誤りを出した状態と、現実に近いデータ（2語の氏名など）で、ブランドカラーとテーマのすべての組について行う。user-management の U7 の 080 で初めて、make-you-chic-ui の Avatar（頭文字が2文字のとき）と dark の FormField の誤りの文字のコントラスト不足が出た（050〜070 は誤りの状態を見ず、氏名が1語だったため出なかった）。すべての組で行うのは、その Intent で変えた画面だけとし、変えていない画面は E2E の既存の検査に任せる。 (learned 2026-09-28) <!-- cid:260925-user-management:code-generation:bf749cf9922de8af8d667e42afabe703fc4bc49c92098bc0d879bd50e2f3dbc1 -->
- 長いテスト（verify・E2E・k6）は、試験の台本全体を `caffeinate -dims` で包む（場面ごとに起こし直すと切れ目で守りが外れる）。流す前に `pmset -g assertions` で眠らない状態か、流した後に `pmset -g log` で Sleep・DarkWake が無かったかを確かめ、入っていたら結果を使わずに流し直す（DarkWake の Thermal Emergency のスリープは `caffeinate -i` では止められない）。 (merged 2026-11-04)
- colima の PC で `./gradlew verify`、または `-PitTests` を付けた `./gradlew verifyQuick` を流すときは、README の `DOCKER_HOST` と `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE`（書き方は `docs/target-db.md`）をシェルに渡す。渡さないと対象DB のテストが SKIPPED になる（飛ばした状態では統合しない）。`-PitTests` を付けた `verifyQuick` では、バックエンドのカバレッジの下限を判定しないため、飛ばさずに失敗する（CI と同じ扱い）。 (merged 2026-11-04)
- Playwright の `webServer.env` に置いた値は json の報告に残る。E2E の仮の資格情報はプロセスの環境変数で渡し、報告の json の文字列の検索で、パスワード・トークン・メールアドレスが入っていないことを確かめる。 (merged 2026-11-04)

## Change Control

- コミットはこまめに、ファイル変更のまとまりごとに行い、メッセージは日本語で書く。作業ブランチの中のコミット（コード・設定・文書・テストを含む）は、尋ねずに積んでよい。`main` への統合（squash を含む）・`main` への直接のコミット・リリース（`main` のコミットを選んで記録すること）は、提案して依頼者の承認を得る（依頼者の決定で緩めた）。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:intent-capture:822f19c942c585b350586f2ad3ecf1660487d52354264177a5c424103985dc8a -->
- 確定済みの成果物に記録の食い違いが見つかったら、隠さず判定の根拠とともに明記し、直すかどうかを依頼者に確かめる。直したときは、元の状態と直した理由を記録に残す。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:ci-pipeline:fa9b684652e9547fdc00219e301a27d661ffac1f52f9749d17d7bdcac8f883ec -->
- squash の統合の前に、監査ログを含む aidlc/ の未コミットの変更をコミットしておく。user-admin の U3 の小さな直しの統合で git restore --source=HEAD -- aidlc/ を使い、未コミットの監査ログの追記（承認の場の断りと問いと答えの記録）を消して戻せなかった。 (learned 2026-10-03) <!-- cid:260930-user-admin:code-generation:6134b387e5869328fae2d8bafc2131cf7bf2251f06efa3069d5c9bc4c620406e -->
- 段の成果物の初稿ができた時と、段を承認した時は、コミットの可否を尋ねずに、その段の成果物と記録をコミットする（依頼者の指示）。`aidlc/` の下だけを変える記録のコミット（監査ログ・段の記録の追記・承認の場の記録など）も、尋ねずに積む。 (learned 2026-10-29) <!-- cid:261029-reference-lookup-cleanup:functional-design:03f6ea181d8da001a0e79d9eb79d6ade0d3faf856cbd5b89724b71612116b30f -->

## Deployment

- 配備先が決まるまでは、基盤の設計を開発者の PC 上のコンテナの範囲に限り、クラウドの基盤（IaC・検証環境・警報の通知の先）は作らない。配備先が決まったときに置き換える前提で書く。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:infrastructure-design:737809f49e081ec40c56d8179ff3b4129fe694f9d826d020d088e48d06f980a2 -->

## Code Style

- ドキュメントや説明文中でファイル・ディレクトリのパスに言及する際は、絶対パスではなくプロジェクトルートからの相対パスで記述する（例: `aidlc/spaces/default/memory/project.md`）。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:intent-capture:64b945310a4c7f4ef0d40407fd6e745789656be88a6ef14e9a0b837f7f39aba8 -->
- `TraceAspect` は web・service・domain・repository の層の引数と戻り値を TRACE のログに出すが、宣言の型で一律に伏せる（プリミティブ・包む型・列挙・null のほかは `型名[***]`。`Object` と宣言した所は中身が数でも伏せる）。そのため、個人に関する値（検索の文字・メールアドレス・氏名）と秘密（トークン・招待の URL・宛先）を伏せ字の型で包んで渡す必要は無い。伏せずに出るのはプリミティブと包む型と列挙だけなので、業務データの値や個人に関する値を `long`・`Long` などの数の型や列挙で宣言して層をまたいで渡さない。 (merged 2026-11-04)
- 排他の上限切れなどの例外の連なり（H2 の MVStoreException の文など）には、行の全部の列の値が入りうる。行の排他の読み取り（FOR UPDATE・@Lock）だけでなく書き込みの問い合わせ（@Modifying）も含めて経路を洗い出し、例外は `TraceAspect` の対象の層の外へ出さず、受けた所でクラスの名前だけをログに出す。 (merged 2026-11-04)

## Tech Stack

- フロントエンドはデザインシステム make-you-chic-ui（React + TypeScript）を使用する。Gitサブモジュールとして `vendor/make-you-chic-ui` に取り込み、組み込み手順は同リポジトリの `docs/integration-guide.md` に従う (learned 2026-09-22) <!-- cid:260922-auth-audit-base:approval-handoff:7a1d387f49e374e248043714bbcc0610684f5aed20a6ce859ddbffce95ae8cbc -->
- opentelemetry-logback-appender は、求める OpenTelemetry の api の版が Spring Boot の管理の版と同じになる版を使う（版が食い違うと、外部エクスポートの有効時に失敗するため）。Spring Boot を上げるときは、この部品の版も合わせて見直し、外部エクスポートを有効にして確かめる。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:code-generation:a65f53c1e0eafca70f00ce4b9dc6098dc082c5fb53eb56087ea054ce665295c9 -->
- H2 の複数スレッドの詰め直しの競合（JVM の assert で検出）を避けるため、-Dh2.compactThreads=1 を Dockerfile・テストの JVM・E2E の起動でそろえる。H2 を上げるときは、この設定の要否を見直す（2.5.250 で直しが入ったが、外して CPU 8 の PC で確かめるまでは残す）。 (learned 2026-09-28) <!-- cid:260925-user-management:code-generation:6e45dd4524a1ab9eab84a737f001fc25ad31a28d2c9b96a50c12b5ce4442c49b -->
- 対象DB のコンテナの版は長く支援される版に限らず、verify（対象DB の結合テスト）を通った最新の版を使う。compose.yaml・docker/perf/compose.yaml・TargetDbImages の digest を一緒に上げる。 (learned 2026-09-29) <!-- cid:260928-quality-followup:code-generation:c720e9319af164201f7a46bcde302cd8f962359ad94dcfaf9752c3de5d76a917 -->
- Jackson は個別に上書きせず、Spring Boot の BOM の版を使う。ただし networknt json-schema-validator が推移依存で Jackson を引き上げることがあるため、Jackson を 3.2 系に引き上げる networknt の版には上げない（`.github/dependabot.yml` の見送り）。Spring Boot を上げるときは、管理の Jackson の版と networknt が求める版を見直す。 (learned 2026-10-03) <!-- cid:260930-user-admin:code-generation:7230d7ba8d3a9a1dcd450f2fa37c323a71091a36a61422a5c44eaa74245fe919 -->
- 一意の鍵・主キーの待ちの上限を承認済みの「3 秒」ではなく H2 の既定の約 2 秒のままにした。捨ての試しで書き込みの待ちにはヒントが効かず約 2,000 ms で切れ、SET LOCK_TIMEOUT はプールの接続に残ってほかの機能に響くため。差は reliability-design.md 1.3 と logical-components.md 4節に記録した。 (learned 2026-10-06) <!-- cid:261004-role-menu:nfr-design:d71ee16a91a075569bb61cd2f8c0ef27095b1bcca3b4ffb6f44ceb31c47ae532 -->
## Decided

- DECIDED: 監査記録の共通の仕組みはauth-audit-foundation Intentでは作らず、業務データのCRUDを扱う後続Intentで共通化を検討する (Stage scope-definition) (learned 2026-09-22) <!-- cid:260922-auth-audit-base:scope-definition:1052d63284043bef45745f943b9ecbd4368ac39b0f51a2ffda8c8cfd4a919d7a -->
- DECIDED: ログアウトは画面側でのトークン破棄とリフレッシュトークンのサーバー側無効化とし、アクセストークンの失効の仕組みは持たない。そのためアクセストークンの有効期限は短く設定する (Stage scope-definition) (learned 2026-09-22) <!-- cid:260922-auth-audit-base:scope-definition:6f6fc76572cdae83ee921248b14cd67754cd97f0866df35af930691d1f178539 -->
- DECIDED: ログイン後の画面は make-you-chic-ui の AppShell（サイドバー＋トップバー＋コンテンツの3領域）の中に置き、ログイン画面は AppShell の外に独立したレイアウトとして置く (Stage approval-handoff) (learned 2026-09-22) <!-- cid:260922-auth-audit-base:approval-handoff:e0f5bda9a9313505b73c5d90ef95850833f5c172df5799b28890ef44ab51cad2 -->
- 依頼者の判断で、2本使いの解消（接続を返してから記録する・監査専用のプール）ではなく、プールの上限の引き上げを選んだ。コードと既存の監査の決まりは変わらない。その代わりに、同時の数が上限（30）に達すると再び起きうるという危険が残り、要件（FR5）と README に既知の制約として記録する。 (learned 2026-09-23) <!-- cid:260923-audit-pool-exhaustion:requirements-analysis:212bb4696c70283d6edbf364e5565121bf51cabe7f1c875fdf9d296fe94f247a -->
## Scope Overrides

## Forbidden

<!-- Populated by practices-discovery affirmation gate. -->
<!-- Format: NEVER [behavior] (affirmed [date]) -->
<!-- Example: NEVER throw exceptions across service layer boundaries (affirmed 2026-05-17) -->

- NEVER 初期管理者のパスワードやトークンの署名鍵などの秘密情報を、ソースコードや設定ファイルに直接書かない (affirmed 2026-09-22)
- NEVER パスワード（平文・ハッシュ値とも）・アクセストークン・リフレッシュトークン・署名鍵を、ログ・監査ログ・トレースの属性・外部へのエクスポート・エラー応答に含めない (affirmed 2026-09-22)
- NEVER `.env` や鍵ファイルなど秘密情報を含む設定ファイルをコミットしない（見本は値を空にした `.env.example` として置く） (affirmed 2026-09-22)
- NEVER `vendor/make-you-chic-ui` の中身をこのリポジトリから直接変更しない（変更は make-you-chic-ui のリポジトリ側で行う） (affirmed 2026-09-22)
- NEVER 対象DB の接続情報（接続先・ユーザー名・パスワード・資格情報を含む JDBC の URL）を、生成した DSL・プレビューの応答・画面・ログ・監査ログ・エラー応答に含めず、画面・API・DSL から受け取らない（設定だけから受け取る） (affirmed 2026-09-23)
- NEVER JDBC の例外や、YAML・JSON Schema の部品の例外のメッセージを、そのままエラー応答に含めない (affirmed 2026-09-23)
- NEVER 配備先が決まるまで、実在の宛先や外部の SMTP へメールを送らない（手元でメールを見るときは、メールを受けて画面で見せるだけの受け手を compose の profile で起動する） (affirmed 2026-09-25)
- NEVER 招待のトークン（招待の URL に含まれる値を含む）を、ログ・監査ログ・トレースの属性・エラー応答に含めない (affirmed 2026-09-25)
- NEVER メールアドレスをアプリのログとエラー応答に含めず、メールの部品の例外のメッセージと SMTP の応答をそのままエラー応答に含めない (affirmed 2026-09-25)
- NEVER メールの部品のデバッグ出力（`mail.debug`）を有効にしない (affirmed 2026-09-25)
- NEVER メールの本文に差し込む利用者の値を、HTML としてエスケープしない差し込み（Mustache の `{{{ }}}`・`{{& }}`）で入れない（エスケープされる差し込みだけで入れる） (affirmed 2026-09-25)
- NEVER 招待の URL を要求の Host ヘッダーから組み立てない（設定したベース URL だけから組み立てる） (affirmed 2026-09-25)
- NEVER `vendor/java-mustache-processor` の中身をこのリポジトリから直接変更しない（変更は java-mustache-processor のリポジトリ側で行う） (affirmed 2026-09-25)
- NEVER 最後の有効な管理者を無くす操作（管理者の印を外す・利用を止める）を受け付けない (affirmed 2026-09-30)
- NEVER API の応答（成功の応答を含む）に、パスワードのハッシュ値・招待のトークンのハッシュ値・ロックの判定の内部の値を含めない (affirmed 2026-09-30)
- NEVER 業務データの SQL に、利用者の入力（スキーマ名・テーブル名・カラム名・並べ替えの列・検索の値）を文字列のまま組み込まない（識別子は適用中の DSL にある名前と照らしてから引用し、値はバインド変数で渡す） (affirmed 2026-10-18)
- NEVER 業務データの行の値（主キーの値を含む）を、アプリのログ・トレースの属性・エラー応答に含めない (affirmed 2026-10-18)
- NEVER axe の検査で、WCAG 2.x の A・AA のタグの中の規則を外して（`disableRules`・規則の絞り込み・要素の `exclude` など）違反を通さない（検査の範囲を WCAG 2.x の A・AA のタグにすることは、これに当たらない。jsdom で測れない色の規則（`color-contrast`・`link-in-text-block`）は画面のテストでは止め、実際のブラウザの E2E で確かめる） (affirmed 2026-10-18)
- NEVER 認証の値（JWT・リフレッシュトークン・Authorization ヘッダー）を、伏せずに負荷の試験（perf）の記録へ置かない (affirmed 2026-10-29)
- NEVER 自作の SVG（アプリのアイコン・favicon）に、スクリプト・イベントの属性（onload など）・外部の参照（外部の URL の href・読み込み）を入れない (affirmed 2026-11-02)

- NEVER 内部DB の接続情報（パスワード・資格情報を含む JDBC の URL）をログ・監査ログ・エラー応答に含めず、環境変数（.env）以外から受け取らない (affirmed 2026-11-14)

## Mandated

- ユーザー提供の参考資料は `reference/` に置き、Git管理対象外（.gitignore）とする。成果物やコードコメントに `reference/` 配下のファイルパスを書かない。内容は読み込んで理解し、必要な結論・要点を直接ドキュメントへ書き込む。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:intent-capture:602ae1e8f7161f7425d243033ebadc4ff4bfc9635bf7648a8fcd72e58e52d24d -->
- 生成するソースファイルの先頭には、言語のコメント構文に合わせたApache License 2.0の標準ヘッダーを必ず挿入する。年は `2026`、著作権者名は `agwlvssainokuni`。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:intent-capture:7963368b1341ed7275bfc2aa238b7b4892e9bf1121d0d3ce97166a3603529af0 -->

<!-- Populated by practices-discovery affirmation gate. -->
<!-- Format: ALWAYS [behavior] (affirmed [date]) -->
<!-- Example: ALWAYS use Result<T,E> for fallible operations in service layer (affirmed 2026-05-17) -->

- ALWAYS 統合前に、フォーマット・リンタ・ビルド・テスト（結合テストとバックエンドのカバレッジの下限の判定を除く）・秘密情報の検出・依存関係の脆弱性検査（重大度 High 以上）が通っていることを `./gradlew verifyQuick` で確認し、全テスト（結合テストを含む）とバックエンドのカバレッジの下限の判定は、全件の `./gradlew verify` を流す場面（Build and Test・リリースの前・Dependabot の知らせの取り込み。`team.md` の Way of Working）と CI で確認する (affirmed 2026-09-22)
- ALWAYS 認証・認可・監査ログに関わる変更には、失敗の場合（拒否・ロック・無効なトークンなど）のテストを含める (affirmed 2026-09-22)
- ALWAYS 不具合を修正するときは、その不具合を再現するテストを同じコミットに含める (affirmed 2026-09-22)
- ALWAYS サブモジュールの固定先の更新は、承認を得た専用のコミットで行い、更新前後のコミットハッシュを記録する (affirmed 2026-09-22)
- ALWAYS 依存関係は lockfile で版を固定し、CI では lockfile どおりに入れる（`npm ci` など） (affirmed 2026-09-22)
- ALWAYS 秘密情報の検出を、コミット前と CI の両方で実行する (affirmed 2026-09-22)
- ALWAYS 対象DB の結合テストは、版を固定したイメージのコンテナで起動した実際の MySQL・MariaDB・PostgreSQL で行い、H2 などの別の DB やモックで代用しない (affirmed 2026-09-23)
- ALWAYS 利用者が投入する DSL（YAML）は信頼できない入力として扱い、大きさ・入れ子の深さ・別名の数の上限を明示し、タグと任意の型の生成を拒否し、重複キーをエラーにする (affirmed 2026-09-23)
- ALWAYS SMTP の接続先と資格情報は環境変数（`.env`）だけから受け取り、接続先の設定が無ければメールを送らない (affirmed 2026-09-25)
- ALWAYS 招待のトークンは内部DB にハッシュ値だけを保存し、1回だけ有効で有効期限を持たせる (affirmed 2026-09-25)
- ALWAYS 利用者の状態（停止・管理者の印）の判定は、ログインの照合・トークンの更新・アクセストークンの認証のすべてでサーバー側で行い、画面で操作を隠すことを代わりにしない (affirmed 2026-09-30)
- ALWAYS 利用者の権限・状態を変える管理の操作（管理者の印の付け外し・利用停止と再開・ロックの解除）は、操作した人・対象の利用者・結果を監査に残す（拒否した操作を含めるかは要件で決める） (affirmed 2026-09-30)
- ALWAYS 役割・権限による判定は、API ごとにサーバー側で行い、メニュー・画面の出し分けを代わりにしない (affirmed 2026-10-04)
- ALWAYS 主キーの無いテーブルとビューの行の更新・削除は、画面で操作を隠すことに頼らず、サーバー側で拒否する (affirmed 2026-10-18)
- ALWAYS カラムの主権限が NONE（読めない）のカラムは、業務データの API の応答に含めない（画面で隠すことを代わりにしない） (affirmed 2026-10-18)
- ALWAYS 対象DB へ書き込む場合は、書き込みの接続と資格情報を読み取りと分けて環境変数（`.env`）だけから受け取り、書き込みのアカウントには DSL の対象のスキーマの行の操作（`SELECT`・`INSERT`・`UPDATE`・`DELETE`）だけを与え、DDL の権限を与えない (affirmed 2026-10-18)

- ALWAYS 内部DB を PostgreSQL で動かす経路の結合テストは、版を固定したイメージのコンテナで起動した実際の PostgreSQL で行い、H2 で代用しない (affirmed 2026-11-14)

## Corrections

<!-- Project-specific corrections from human feedback. -->
<!-- Format: NEVER/ALWAYS [behavior] (learned [date]) -->
- パスワードなど秘密情報が要る操作（例: 初期管理者でのログイン）は依頼者が行い、AI は監査イベントとログで裏付ける。個人に関する値は表示せず、値の有無だけを確かめる。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:deployment-execution:f8f1f6c69411467ee65e09363c7644e62aa7d351e1373c303c05319b3da7fbb4 -->
- 確認のために送る要求が監査ログに残る（追記だけで消せない）ときは、送る前に依頼者に伝える。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:observability-setup:372ae4e79606cc709aee169b5d5dcc5f8702f2b408f108142e0b99820f40bc80 -->
- 部品の候補は Maven Central で最新の版と依存を確かめてから試した。networknt の最新の版 3.0.7 はアプリ全体の Jackson を Spring Boot の版から引き上げるため、Spring Boot と同じ 3.1 系で動く 3.0.6 を選んだ。新しい依存は、推移依存で既存の部品の版を引き上げないかを依存の木で確かめる。 (learned 2026-09-23) <!-- cid:260923-dsl-schema-loader:nfr-requirements:2b9eaee2db8c2c15c8eb0fb8d39ebfd1a3ce4694b1fba5f199d3e053922d2a28 -->
- 「Gradle の依存の取得元は Maven Central だけ」は依存の解決に当てる決まりで、ビルドのプラグインは Gradle Plugin Portal から取ってよい（java-mustache-processor のプラグインも同じ。user-management の U1 の NFR 要件で依頼者が決めた読み方）。 (learned 2026-09-27) <!-- cid:260925-user-management:nfr-requirements:ed99b4844459fe7dcf025d402a9b76c73f562f463c811b38fb76265c1cdff6d7 -->
- Playwright で行うアクセシビリティの検査や画面の時間の測りは、操作の流れではないため、team.md の「E2E は Intent ごとに代表の流れを1本まで」の本数に数えない（user-management の U4 の NFR 要件で依頼者が受け入れた読み方）。 (learned 2026-09-27) <!-- cid:260925-user-management:nfr-requirements:f356f81be21385b86e602668c00923b24918051ddaa4893207883bf896ba1e51 -->
- E2E の検査で API の答えを差し替えるときは、見本を1つにして画面の側の型を付け、本物の応答と項目の名前・型が一致することを流れの E2E で毎回確かめる。 (learned 2026-09-27) <!-- cid:260925-user-management:nfr-design:fd8fb66e2438a145b302825a2ae3649641ea6e23dacf4b19325f4589d3c1a77b -->
- 起動のログなどを確かめるときは、個人に関する値を出さず、ロガーと項目の名前と件数だけを出す形で見る（初期管理者の INFO にメールアドレスが出るなど、既存のログに値が入っていることがある）。 (merged 2026-11-04)
- 記録の有無（「記録が抜けている」など）は、確かめる前に依頼者に言わない。 (merged 2026-11-04)
## Interpretations

- Forbidden のうち、値を「ログ」に含めないとする決まり（パスワード・トークン・署名鍵・メールアドレス・招待のトークン・業務データの行の値・対象DB と内部DB の接続情報）の「ログ」は、アプリのロガー（`cherry.mastersmith`）と、通常の運用の水準（`root` を INFO 以上）で出るすべてのロガーのログを指す。`root` や依存のライブラリ（Hibernate・Tomcat・Hikari・Hibernate Validator など）のロガーを DEBUG・TRACE にしたときに、依存のライブラリのロガーが出す値は、この範囲の外とする。配備した環境では `root` を INFO 以上にし、依存のライブラリのロガーを DEBUG 以下にしない（仕様書の PLT-061）。（依頼者の決定）

## Deviations

- 手元の管理用に、対象DB を内部DB（PostgreSQL）の表そのもの（スキーマ `public`）にする形を認め、見本を `docs/samples/internal-db-as-target/` に置く。Forbidden の「API の応答にパスワードのハッシュ値・招待のトークンのハッシュ値を含めない」は、見本のロールの権限でハッシュ値のカラムを `NONE` にして守り、監査の記録を書き換えさせないことと最後の有効な管理者の守りは、ロールの権限と書き込みのアカウントの DB の権限（`accounts.sql`）の両方で守る。DB の上では読み取りのアカウントがハッシュ値を読めること、業務データの画面での書き換えが管理の画面の守りを通らないことは受け入れる（依頼者の決定、2026-12-18）。

## Tradeoffs
