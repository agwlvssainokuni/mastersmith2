# 技術の学び

このコードベースの開発と運用で分かった、再び役立つ技術の事実をまとめた文書です。各項目は「事実 → なぜ大事か → どうするか」の順に短く書きます。すでに `docs/`・`perf/README.md`・`.github/dependabot.yml` に詳しく書いてあるものは、場所を示すだけにします。

## 依存の版の組み合わせ

### Jackson と networknt json-schema-validator

- **事実**: アプリの Jackson の版は、Spring Boot の BOM より、networknt json-schema-validator の推移依存が先に決めることがある。networknt 3.0.7・3.0.8 は Jackson 3.2 系を求め、アプリ全体の Jackson を Spring Boot の管理の版から引き上げる（2026-09-23 に 3.0.7 で確かめた）。
- **なぜ大事か**: Spring Boot が前提にしない Jackson の版でアプリ全体が動くことになる。
- **どうするか**: Jackson は個別に上書きせず Spring Boot の BOM の版を使い、networknt は版を固定する（`.github/dependabot.yml` の `ignore` とコメントに経緯と外す時期がある）。Spring Boot を上げるときは、管理の Jackson の版と networknt が求める版を並べて見直す。

### 新しい依存は依存の木で確かめる

- **事実**: 上の networknt のように、足した部品が推移依存で既存の部品の版を引き上げることがある。部品の POM の宣言の版が低い場合（例: SubEtha SMTP の `slf4j-api` 1.7.36）は、アプリの版に合わせて解決され、引き上げない。
- **どうするか**: 依存を足す・上げるときは `./gradlew :backend:dependencies` と lockfile（`backend/gradle.lockfile`）の差で、既存の部品の版が変わっていないかを確かめる。Maven Central で最新の版とその依存を先に見る。

### opentelemetry-logback-appender と Spring Boot の OpenTelemetry

- **事実**: opentelemetry-logback-appender が求める OpenTelemetry の api の版と、Spring Boot が管理する版が食い違うと、外部エクスポートを有効にしたときだけ失敗する。外部エクスポートは既定で無効のため、`./gradlew verify` と E2E では食い違いが現れない。
- **経緯**: Spring Boot 4.1.2（OpenTelemetry 1.62）の間は 2.28.1-alpha に固定していた。2026-12-15 に Spring Boot 4.2.0（OpenTelemetry 1.68.0）で最新の 2.34.0-alpha と揃ったため、固定を外した。
- **どうするか**: この部品か Spring Boot を上げるときは、外部エクスポートを有効にしてアプリを起動し、起動が失敗しないことと手元の受け手（compose の `lgtm`）にログが届くことを確かめる（`docs/operations.md` の外部エクスポートの確かめ方）。

### H2 の `-Dh2.compactThreads=1`

- 詳しくは `docs/internal-db.md`（詰め直しの節）。Dockerfile・テストの JVM（`backend/build.gradle.kts`）・E2E の起動（`frontend/playwright.config.ts`）の3か所と、確かめのテスト `H2CompactThreadsTest` を揃えて扱う。H2 2.5.250 で直しが入ったが、外して CPU 8 の PC で確かめるまでは残す判断にしている。

### Dependabot の癖

- composite build で組むサブモジュールの中の依存は更新できず、Dependabot の gradle の実行が失敗になる。`exclude-paths: vendor/**` で外している。
- `otel/opentelemetry-collector` の `-386` 付きのタグは linux/386 だけの単一のイメージで、arm64・amd64 の PC では動かない。新しい版のたびに提案されうる。
- axe-core は小さな版でも既定で流れる規則が増える（4.14.0 の `label-content-name-mismatch`）。
- いずれも `.github/dependabot.yml` のコメントに、見送りの理由と外す時期がある。

## 手元の環境の癖（macOS・colima・Docker）

### colima では Testcontainers に場所を渡す

- **事実**: colima の PC では、`DOCKER_HOST` と `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE` をシェルに渡さないと、対象DB のコンテナのテストが失敗ではなく SKIPPED になる。
- **なぜ大事か**: 通ったように見えて、DB のテストを流していない。
- **どうするか**: 書き方は `docs/target-db.md`。テストの報告で SKIPPED の件数を見る。

### colima の VM から見えない一時の場所

- **事実**: `mktemp -d` が作る macOS の一時ディレクトリは colima の VM から見えない。コンテナとファイルを受け渡すとマウントが空になる。
- **どうするか**: 受け渡す一時の場所はホームの下（権限 700）に作る。

### colima の VM の時計のずれ

- **事実**: 負荷の間に colima の VM の時計がずれて合わせ直されると、k6 の `http_req_duration` が崩れる。
- **どうするか**: 判定は1回の繰り返しに要求1つの場面の `iteration_duration` で行う。詳しくは `perf/README.md`。

### PC の眠り（caffeinate と DarkWake）

- **事実**: `caffeinate -i` だけでは画面の消灯と DarkWake の Thermal Emergency のスリープを止められず、長い試験が途中で止まる・遅れる。場面ごとに起こし直すと、切れ目で守りが外れる。
- **どうするか**: verify・E2E・k6 の台本の全体を `caffeinate -dims` で包む。流した後に `pmset -g log` で Sleep・DarkWake が無かったかを確かめ、入っていたら結果を使わず流し直す。手順は `perf/README.md`。

### Microsoft Defender の検査の負荷

- **事実**: 2026-12-27 の E2E で、Microsoft Defender の検査のために load average が 8 コアで 50〜85 になり、時間を測るテストと時間切れのあるテストが落ちた（E2E の 150・160・185、verify のテストの DisplayTime・perfEvidenceRedactorCli・eslintImportRules）。2026-10 の負荷の試験でも、Defender などの負荷がある回だけ p95 が 1 秒を超えた（こちらは見立てで、確かめていない）。
- **なぜ大事か**: 負荷の高い回の失敗を、テストやアプリの不具合と取り違える。逆に、本当の競り合いが負荷で表に出ることもある（E2E 150 は読み込み中の押下を捨てる作りとの取り合いで、テストを直した）。
- **どうするか**: 長いテストを流す前に `uptime` で負荷を見る。高ければ待つか、結果を負荷込みで読み、落ちたテストは負荷の低いときに流し直して切り分ける。

### Mailpit の `MP_SMTP_DISABLE_RDNS`

- **事実**: `compose.yaml` の Mailpit には `MP_SMTP_DISABLE_RDNS: "true"` がある。この設定を持たない古いコンテナが残っていると、逆引きの待ちで SMTP のあいさつが 8〜12 秒遅れ、招待メールの送信が時間切れになる（2026-12-15 の E2E で 10 件落ちた）。Mailpit の API（8025）は普通に答えるので気づきにくい。
- **なぜ大事か**: イメージの版とダイジェスト（`RepoDigests`）の確かめでは、環境変数のずれは拾えない。
- **どうするか**: E2E の前に `docker inspect` で Mailpit の env を確かめ、SMTP（1025）のあいさつがすぐ返るかを見る。無ければ `docker compose --profile mail up -d --force-recreate --no-deps mailpit` で作り直す。

### 応答しない SMTP の作り方

- **事実**: Mailpit を `docker pause` で一時停止すると、接続は受け付けて何も返さない受け手になる。コンテナを止めると接続の失敗になり、時間切れの確かめにならない。

### コンテナが作り直されないことがある

- **事実**: `docker compose up -d --build app` は、イメージの ID が変わっても構成が同じだと、コンテナを作り直さずに古いイメージのまま起動し直すことがある。止まっているコンテナも作り直されず、古い版が残ることがある。
- **どうするか**: 入れ替えの後に `docker inspect` でコンテナのイメージ ID と `mastersmith2:local` の ID、`RepoDigests` と `compose.yaml` の記述が一致するかを確かめ、食い違えば `--force-recreate --no-deps` で作り直す（食い違いを示す道具は `docs/operations.md`）。

### Dockerfile は WAR を写すだけ

- **事実**: Dockerfile は手元でビルドした WAR（`backend/build/libs/mastersmith.war`）を写すだけで、イメージを作り直しても WAR は作り直さない。
- **どうするか**: 配備の前に WAR の SHA-256 と中身を確かめる。

### イメージに HEALTHCHECK が無い

- **事実**: アプリのイメージは HEALTHCHECK を持たないため、`docker run` で起動した直後の running は健全を意味しない。
- **どうするか**: compose の健全性の確かめと同じく、bash の `/dev/tcp` で `/actuator/health` の 200 を待つ。

### compose の名前が重なると別のリポジトリのコンテナを消す

- **事実**: 別のディレクトリの compose が同じ `name:` を使うと、`docker compose` の操作が同じコンテナ・ボリュームを止める・消す。2026-12-17 にこれで別の実装の内部DB のボリュームを消した（複写から戻した）。今は `compose.yaml` の名前を `mastersmith2` にしている。
- **どうするか**: コンテナ・ボリュームを止める・消す前に、`docker inspect <コンテナ> --format '{{index .Config.Labels "com.docker.compose.project.working_dir"}}'` で、このリポジトリのものかを確かめる。

### JVM の設定の渡し方

- **事実**: `JAVA_TOOL_OPTIONS` で渡した値は、`ENTRYPOINT` のコマンド行の値（例: `-XX:MaxRAMPercentage`）に負ける。さらに JVM が起動時に `Picked up JAVA_TOOL_OPTIONS: …` の1行を標準エラーに出し、JSON の構造化ログの並びを崩す。
- **どうするか**: そのため独自の `MASTERSMITH_JAVA_OPTIONS` を `ENTRYPOINT` の既定の引数の後ろに置いている（`docs/deployment.md`）。

### 監視の受け手の起動の順

- **事実**: 使い捨てのアプリを手元の `lgtm` に送らせるとき、`lgtm` をネットワークにつなぐ前にアプリを起動すると、ログの送信の失敗の ERROR が出る。
- **どうするか**: `lgtm` を先に起動してからアプリを起動する。

### zsh の変数に入れたコマンド

- **事実**: zsh では、コマンドを文字列の変数に入れて `$CMD` と書いても単語に分かれない（bash と違う）。
- **どうするか**: 手順の中で繰り返すコマンドは関数にする。

## DB の差

### MySQL・MariaDB の DDL は巻き戻せない

- **事実**: MySQL・MariaDB では表を作る・消す操作（DDL）がその場で確定し、トランザクションの巻き戻しで消えない。
- **なぜ大事か**: テストごとに巻き戻す形では、作った表が残り、後のテストや次の実行に響く。
- **どうするか**: 表を作るテストは、テスト（またはテストのクラス）ごとに名前の重ならないスキーマ（MySQL・MariaDB ではデータベース）を作り、終わったら消す。名前には実行ごとに一意の値を入れ、途中で止まった前の実行の残りに頼らない。対象DB へ書き込むテストは、アプリの接続とテストの接続が別のため、書いた値をアプリとは別の接続で読み直して確かめる。

### H2 の書き込みの待ちの上限は約 2 秒

- **事実**: H2 では、行の排他の読み取りの待ちの上限のヒント（`jakarta.persistence.lock.timeout`）は効くが、書き込みの待ち（一意の鍵・主キーの重なりの待ちを含む）には効かず、H2 の既定の約 2 秒で切れる。`SET LOCK_TIMEOUT` で変えると、プールの接続に設定が残り、ほかの機能に響く。
- **どうするか**: 書き込みの待ちは H2 の既定のまま扱う（`docs/spec/09-internal-db.md` の IDB-034）。PostgreSQL では接続ごとの `lock_timeout` 2 秒で同じ形にしている。

### 失敗の後のトランザクションの違い（H2 と PostgreSQL）

- **事実**: PostgreSQL では、トランザクションの中で SQL が失敗すると、その後の SQL がすべて失敗する（SQLState 25P02）。制約の違反だけでなく、排他の待ち切れでも同じ。H2 は待ち切れの後も次の SQL が通る。
- **なぜ大事か**: H2 だけで確かめると、失敗を受けた後に同じトランザクションで SQL を続けるコードの誤りに気づかない。
- **どうするか**: 失敗を受けたら、巻き戻しの印を付けて返すか、新しいトランザクションで続ける。詳しくは `docs/notes/internal-db-postgresql-study.md`。

### タイムゾーンは実行する機械に預けない

- **事実**: 手元のテストの JVM は `Asia/Tokyo`、CI の機械は UTC。対象DB の時差を持たない型（`timestamp` など）の値は、接続のセッションのタイムゾーンに左右されうる。
- **どうするか**: 変換の部品には時差（`ZoneId`）と時計（`Clock`）を注入し、`user.timezone` に頼らない。画面のテスト（Vitest）と E2E（Playwright の `timezoneId`）は時差を固定し、別の時差を確かめるときは明示に指定する。対象DB の接続は3種類ともセッションのタイムゾーンを UTC に明示している。実行時のタイムゾーンの設定は4か所（Dockerfile の `-Duser.timezone`・compose の `TZ`・テストの JVM・E2E の起動）を同じ値に揃える。

### 部分一致の検索は索引を使えない

- `LIKE '%…%'` はどの対象DB でも通常の索引を使えず、1回の検索で表の全部を2回読む。詳しくは `perf/README.md` と `docs/target-db.md`。

## 測り方の注意

### テストの件数とカバレッジ

- **事実**: `./gradlew verify` は、入力が変わっていないとテストのタスクを UP-TO-DATE で飛ばすことがある。`./gradlew verifyQuick` の JaCoCo の値は単体テストだけの参考値。
- **どうするか**: 件数やカバレッジを報告するときは、`:backend:cleanTest :backend:cleanIntegrationTest` を付けた全件の `./gradlew verify` で実行し直し、実測の数字だけを使う。パッケージごとの値だけ欲しいときは `:backend:cleanTest :backend:cleanIntegrationTest :backend:test :backend:integrationTest :backend:jacocoTestReport` で足りる（2026-10 の時点で約 5 分）。

### CI の時間と結果

- **事実**: CI の run は前の run の終わりを待つことがあり、run の始めから終わりの時間には待ちが入る（run 全体 59 分のうち、検査の job は 28 分 37 秒だった例がある）。再実行で通った run は、結論だけ見ると1回目の失敗が見えない。ソースを変えないコミットの CI も、新しく公表された脆弱性で落ちる。
- **どうするか**: 時間は検査の job の始めから終わりで測る。結果は `gh run view --json attempt,jobs` で試行ごとに見る。

### 接続プールの尽き

- **事実**: 数秒ごとに読む使用中の接続の数では、尽きたかどうかが分からない。上限に届かない負荷では、接続の数の見積もりが誤っていても試験に通る。
- **どうするか**: 使い捨てのアプリにだけ `MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE=health,metrics` を渡し、`/actuator/metrics` の hikaricp の「待ちの時間切れの累計」と「借りるまでの待ちの最大」で判断する。見積もりを確かめる試験には、プールの上限を下げた場面など、上限に届く形を含める。

### 数 ms の目標は揺れる

- **事実**: 接続の待ちの最大のような数 ms の値は1回ごとに大きく揺れる（同じ場面で 1 回目 23.55 ms、流し直しで 8.55 ms）。
- **どうするか**: 合否の回を複数回流し、悪い側の値で判定する。

### メモリの測り方

- **事実**: cgroup の `memory.peak` は前の最大を持ち越す。`memory.current`・`memory.peak` には回収できるページキャッシュ（H2 のファイルへの書き込みなど）が入り、止まるかどうかは `memory.stat` の `anon` で決まる。大きな入力（10 MiB の DSL の投入）のヒープは、見積もり（256〜384 MB）を超えて GC の後でも 573〜746 MB あった。
- **どうするか**: `memory.peak` を比べる前はコンテナを作り直す。`anon` を並べて記録する。大きな入力のヒープは設計の前に試しで測る。軽い API の性能は、投入を重ねて内部DB のファイルが膨らんだ状態（悪い側）で測る。

### 監視の式と警報

- **事実**: 95 パーセンタイルの式は、指標に `+Inf` 以外のバケット（`le`）が無いと NaN を返す。以前は `http.server.requests` などにバケットが無く、p95 の警報3件が鳴らない状態だった。式の確かめに待ちの無い負荷を送ると、`lgtm` の中の受け手と Tempo がメモリの上限で止まり、内部DB の監査の行も膨らむ。
- **どうするか**: 式を書く前に、実際に起動して指標・ラベル・バケットの名前を確かめ、書いた後に全部の式を流す。NaN を「要求が無いため」と決めつけず、要求を送ってから流し直す。確かめの要求は、1 VU で繰り返しごとに 1〜2 秒待つ程度の少ない要求を、指標の送信の周期（1 分）を複数またいで送る。

### JVM が止まったとき

- **事実**: `-XX:+ExitOnOutOfMemoryError` で JVM が止まる直前の1行（`Terminating due to java.lang.OutOfMemoryError`）は JSON ではなく Loki に届かない。コンテナは終了コード 3（`Exited (3)`、`OOMKilled` は false）で止まり、`docker compose start` で約 10 秒で戻る。拾える警報は `ms-app-absent` だけで、止めてから Pending まで約 5 分 20 秒、Alerting まで約 10 分 20 秒かかった（2026-10-14 に実測）。
- **どうするか**: OOM の見分けは `docker logs` と終了コードで行う。コンテナの OOMKilled（終了コード 137）とは別物として扱う。

## ログ・応答に値を漏らしやすい所

### 例外の連なりに行の値が入る

- **事実**: 排他の上限切れなどの例外の連なり（H2 の `MVStoreException` の文など）には、行の全部の列の値が入りうる。一意の違反の文には、重なった値（メールアドレスなど）が入る（PostgreSQL は `Key (email)=(...)` の形）。JDBC の例外のメッセージには業務データの行の値が入りうる。
- **なぜ大事か**: 行の排他の読み取り（`FOR UPDATE`・`@Lock`）だけでなく、書き込みの問い合わせ（`@Modifying`）の経路でも出る。例外をそのままログに出すと、個人に関する値や業務データが漏れる。
- **どうするか**: 例外は `TraceAspect` の対象の層の外へ出さず、受けた所でクラスの名前（と SQLState・業者の誤りの番号）だけをログに出す。経路を足したときは、排他・書き込みの両方を洗い出す。

### `TraceAspect` は宣言の型で伏せる

- **事実**: `TraceAspect`（`backend/src/main/java/cherry/mastersmith/common/observability/TraceAspect.java`）は web・service・domain・repository の層の引数と戻り値を TRACE で出すが、プリミティブ・包む型・列挙・null だけをそのまま出し、ほかは `型名[***]` に伏せる。`Object` と宣言した所は中身が数でも伏せる。
- **なぜ大事か**: 業務データの値や個人に関する値を `long`・`Long` などの数の型や列挙で宣言して層をまたいで渡すと、そのまま出る。
- **どうするか**: そうした値は専用の型か文字列の型で渡す。`toString` を上書きして伏せる必要は無い。

### root を TRACE にした漏れの網

- **事実**: `ApplicationSecretLeakIT`（`backend/src/test/java/cherry/mastersmith/ApplicationSecretLeakIT.java`）は、root を TRACE にした本物のアプリで主な流れを通し、ログに秘密や個人に関する値が出ないことを確かめる。Spring が要求と応答の本文・コントローラーの引数を出すロガーや、JDBC のドライバーのロガーは `backend/src/main/resources/application.yaml` で OFF に固定してあり、固定が外れるとこのテストが落ちる。
- **どうするか**: 個人に関する値・秘密を扱う流れを足したら、このテストに流れを足す。

### 起動の失敗のログと接続先

- **事実**: 内部DB の接続に失敗したときの Spring のログの例外の文には、接続先のホストとポート（SQLState 08001）や、利用者名（28P01）が出る（パスワードと資格情報つきの URL は出なかった）。WARN と ERROR の両方に出る。
- **どうするか**: 今は起動の失敗を1件の ERROR にまとめ、例外の文を出さない形にしている（`docs/spec/09-internal-db.md` の IDB-038）。ドライバーのロガーを有効にしない。

### 道具の報告に残る値

- Playwright の `webServer.env` に置いた値は JSON の報告に残る。仮の資格情報はプロセスの環境変数で渡す（`docs/verification.md`）。
- k6 の `--summary-export` の結果には JWT などの認証の値が入る。記録に置く前に `perf/redact-k6-evidence.mjs` を通す（`perf/README.md`）。

### 問い合わせの誤りの表示に値が出る

- **事実**: 内部DB の複写を H2 の JDBC で直接数えるとき、列の名前を誤ると H2 の誤りの表示に値が出うる。
- **どうするか**: 問い合わせの前に列の名前を確かめ、値を表示しない問い合わせ（件数だけ）にする。読み取りだけの接続（`ACCESS_MODE_DATA=r`）で開く。

### Gitleaks は全ブランチの履歴を見る

- **事実**: CI の Gitleaks は全ブランチを取得して履歴全体を見る（`fetch-depth: 0`）。force-push で履歴の秘密を直しても、古いコミットを持つ Dependabot のブランチが公開側に残っている間は、CI が同じ件数で落ち続ける。
- **どうするか**: Dependabot のプルリクエストを閉じてブランチを消し、付け替えを待ってから CI を流し直す。

## 部品と仕組みの癖

### Spring の DataSource を2つ持つとき

- **事実**: 対象DB の接続は `@Bean(defaultCandidate = false)` で足しているため、型で注入される `DataSource` は内部DB のまま。ただし `getBeansOfType(DataSource.class)` のように型ですべてを集めるコードは対象DB の接続も拾う。
- **どうするか**: 接続を型ですべて集めない。

### Spring Security の決まりはテストより先に入れる

- **事実**: `SecurityFilterChain` の決まりが無いと、Spring Security の既定の設定が全要求にログインを求め、関係のないテストが落ちる。
- **どうするか**: 新しい API の道を足すときは、決まり（`SecurityRuleContributor`。`docs/extension-points.md`）を先に入れる。

### DSL の上限は2か所に同じ値で渡す

- **事実**: YAML の入れ子の深さと別名の上限を `LoaderOptions` と `LimitingParser` の両方に同じ値で渡している。`LoaderOptions` の方が小さいと、部品の例外（位置の情報が無い）が先に出て、誤りの区分が SYNTAX に写る。
- **どうするか**: 上限を変えるときは2か所を揃える。

### 画面のテストとアクセシビリティ

- jsdom で動く vitest-axe は色のコントラストと配置を評価できない。色の規則（`color-contrast`・`link-in-text-block`）は実際のブラウザの E2E（axe-core）で確かめる。
- 実際のブラウザの axe で、make-you-chic-ui の Avatar（頭文字が2文字）と dark の FormField の誤りの文字のコントラスト不足が初めて見つかったのは、誤りを出した状態と2語の氏名で流したときだった（それまでは誤りの状態を見ず、氏名が1語だった）。axe は、誤りの状態と現実に近いデータで、ブランドカラーとテーマのすべての組について流す。
- 描画の後（`useEffect` など）に反映される値は、操作の直後に同期で確かめると揺れる。`waitFor` で待って確かめる。
- 木の画面のテストでは、本物と同じ形の応答（子の有無の印を含む）を使い、すべての段の開閉を押す。子の無い見本と「選ぶだけ」の E2E では、開くと自分自身を子に持って固まる不具合を見逃した（2026-10）。
- 開いたメニューやポップアップが画面の右にはみ出す不具合は、画面全体の横のスクロールの確かめでは拾えない。固定で置く部品が画面の中に収まることも確かめる。
- make-you-chic-ui の部品の口は、報告ではなく部品のソースで確かめる（上流は読み取りだけの `git show` で見る）。
