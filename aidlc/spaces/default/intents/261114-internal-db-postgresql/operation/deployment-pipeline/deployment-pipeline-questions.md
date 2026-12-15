# Deployment Pipeline の質問（Intent 261114-internal-db-postgresql）

この Intent は、内部DB を既定の H2 に加えて PostgreSQL でも動かせるようにするものです。サーバーのソース（`backend/src/main`）と Flyway の PostgreSQL の部品が変わり WAR の中身が変わるため、通常どおり配備します。ただし、依頼者の動いているアプリの内部DB は H2 のままで、PostgreSQL の確かめは使い捨ての別環境で行います。

前の配備の記録（Intent `261110-deps-forks-review` の `cd-config.md`・`deployment-strategy.md`・`rollback-runbook.md`・`deployment-log.md`）と、既にある `Dockerfile`・`compose.yaml`・`docs/deployment.md`・`docs/internal-db.md`・`docs/operations.md` を正とします（`project.md` の Deployment の学び）。質問は、今回の差で判断が分かれる点だけです。上流は、この Intent の CI Pipeline（`construction/ci-pipeline/`）・Build and Test（`construction/build-and-test/`）・u4 の Infrastructure Design の記録です。

## 調べて分かったこと（判断の前提）

- **配備に入る変更**: `backend/src/main`（U1: 内部DB の種類の判断・PostgreSQL 用の移行 `db/migration-postgresql/V1〜V14`・接続ごとの `lock_timeout`・起動の失敗の記録・Flyway の PostgreSQL の部品 `flyway-database-postgresql` の追加。U2: `common.persistence` の「あれば更新・無ければ挿入」の手順・`savePreferences`・`RoleStore`・`DslPreviewRepository` の書き直し・`RowLockFailures` の 40P01）と、`backend/gradle.lockfile`（`flyway-database-postgresql` の分）。
- **変わらないもの**: H2 の移行（`db/migration/`、版 14）・画面（`frontend/src`）・`Dockerfile`・既定の内部DB（H2）・`.env`。`.env.example`・`compose.yaml`・`docs/` は変わるが、配備（アプリの実行）には入らない。
- **今の状態**: アプリ `mastersmith-app-1`（イメージ `mastersmith:local`、ID `e4eb8ce7de01`、Intent 261110-deps-forks-review で配備）は healthy で動いている（約 2 週間）。前の戻し先のタグ `mastersmith:pre-deps-forks-review`（`0d4b6e8866a9`）は残っている。見本の PostgreSQL `mastersmith-targetdb-postgres-1` は E2E のためにポート 15432 を開けた形で動いている。Mailpit は動いている。lgtm・collector は止まっている。
- **`main` は `develop` より 69 コミット遅れている**。取り込み（`git merge --ff-only`）と `origin` へのプッシュは依頼者の操作で、AI は実行しない（`team.md` の Way of Working）。
- **配備の前の検査**（流し直さない。出典は `construction/build-and-test/test-results.md`・`construction/ci-pipeline/ci-config.md`）: 全件の `verify` が通過（29分48秒。単体 3,079・結合 1,732〈飛ばし 10〉・失敗 0・72 パッケージが下限以上）、PostgreSQL の結合テスト 31 クラス・76 件が通過、E2E 298 件が通過（Chromium）、CI の push が成功（検査の job 26分03秒。基準の 1.1 倍を超えたが、手動の実行の測り直しで約 21分14秒に収まりランナーのばらつきと判断）、CI の手動の実行 `internal_db_postgres=true` も成功。
- 内部DB のスキーマ（H2）と `.env` の変更は無い。H2 の最後の移行は V14 のまま。
- Dependabot の PR（`origin/dependabot/*`）はこの配備に入れない（`team.md` の決まり: 手元で版と lockfile を更新して `verify` を通してから統合する。別の機会）。
- 前に配備されていない Intent の引き継ぎは、この Intent の `construction/build-and-test/build-and-test-summary.md` の「次の配備へ引き継ぐこと」だけです。Deployment Execution に引き継がれるのは、使い捨ての PostgreSQL の内部DB を相手にした起動確認・スモークテスト・バックアップと戻しの練習（Flyway の履歴まで同じに戻ることをアプリを起動して確かめる）と、内部DB 用コンテナの実メモリ（`U4-NFR2.6-ACTUAL`・`TC-DEPLOY-PG`）です。

## 決まっていること（質問にしない）

| 項目 | 決まっていること | 根拠 |
|---|---|---|
| 配備先と配備の仕方 | 開発者の PC 上のコンテナ（`compose.yaml`、プロジェクト `mastersmith`）。依頼者の承認のうえで手で配備する。1つのコンテナを置き換える形 | `team.md`・`project.md` の Deployment |
| 既定の内部DB | H2 のまま。手元の配備は H2 で行う | `team.md` の Deployment（2026-11-14） |
| WAR | `./gradlew :backend:bootWar --rerun-tasks` で作り直し、SHA-256 と、WAR の中の `flyway-database-postgresql` と PostgreSQL 用の移行（`db/migration-postgresql/`）を確かめる。Dockerfile は手元の WAR を写すだけのため | `project.md` の学び（WAR の確かめ） |
| 戻し先 | 入れ替えの前に今の `mastersmith:local` にタグ `mastersmith:pre-internal-db-postgresql` を付ける | 前の手順 |
| 戻しの形（H2） | イメージだけ。H2 のスキーマ（版 14）と `.env` を変えないため、H2 側の戻しの練習は行わない | `project.md` の Deployment（2026-11-07 の決まり） |
| 内部DB（H2）の複写 | 入れ替えの前に1回（バックアップ）。配備の後の複写と数えは、スモークテストで監査に残る操作（ログイン）を行うため行う | `project.md` の Deployment（2026-11-07 の決まり） |
| 配備の前の検査 | `verify`・E2E・CI は Build and Test と CI Pipeline の結果を正とし、流し直さない | `construction/build-and-test/`、`construction/ci-pipeline/` |
| 配備の前の k6 | 流さない（理由は下の「k6 を流さない理由」） | `construction/build-and-test/test-results.md` の NFR1 |
| 古いイメージの片付け | 配備の完了の後に、固定先と照らして決め、使うコンテナが 0 件であることを確かめ、消す一覧の承認を得てから消す | 前の手順 |
| 秘密・個人に関する値 | 依頼者の `.env` は読まない・変えない（H2 の複写の数えの台本 A3 を流すときだけ、流す前に依頼者の許しを得る）。値・資格情報を記録に書かない。複写はリポジトリの外（`~/.mastersmith-backup/`、置き場 700・ファイル 600） | `project.md` の Forbidden と学び |

### k6 を流さない理由

この Intent は Spring Boot・H2・JRE のイメージを変えず、H2 の性能の目標も変えません（Build and Test の NFR1）。PostgreSQL のときの性能は新しく測らず、起動の時間を基準として記録するだけです（U4 の NFR 設計 DD-8）。前の Intent（B2: A）と同じ理由で、配備の前の k6 を省き、配備の後の healthy とスモークテストで確かめます。

## Q1. [リリースの担当] 配備する版と `main` への取り込みの時機

`main` は `develop` より 69 コミット遅れています。配備する版（`develop` の先頭か `main` の先頭か）と、`main` への取り込みの時機が決まっていません。

**推奨: A。** 理由:

- 配備した版が `main` の先頭になり、どの版をリリースしたかを `main` で追えます（`team.md` の Deployment）。
- 取り込みの前の確かめ（全件の `verify`・E2E・CI の試行ごと）は Build and Test と CI Pipeline で済んでいます。
- 取り込み（`git merge --ff-only`）と `origin` へのプッシュは依頼者の操作で、AI は実行しません。

A. 配備の前に `develop` を `main` へ fast-forward で取り込み、その後の `main` の先頭を配備する
B. 配備とスモークテストが通った後に取り込む。配備するのは `develop` の先頭
X. Other (please specify)

[Answer]: A

## Q2. [リリースの担当] PostgreSQL の内部DB の確かめ（起動確認・スモークテスト・バックアップと戻しの練習）をどこで行うか

`team.md` の Deployment は、Deployment Execution で使い捨ての PostgreSQL の内部DB を相手に、起動確認・スモークテストを行い、バックアップと戻しを 1 回練習するとしています。依頼者の動いている `mastersmith-app-1` と H2 のボリューム `mastersmith_mastersmith-data` は H2 のままにしたいため、その確かめの場所が決まっていません。

**推奨: A。** 理由:

- 動いている H2 のアプリ・ボリュームに触れず、PostgreSQL の確かめが失敗しても依頼者の環境に影響しません。
- プロジェクト名を分けるため、コンテナ・ボリューム・ポートが重ならず、終わったら丸ごと消せます。
- 内部DB を切り替える `.env` の変更（依頼者の実際の資格情報）が要りません。

A. 別の compose プロジェクト（プロジェクト名 `mastersmith-pgtrial`）で使い捨てに行う。別のボリューム・別のポート（アプリは 127.0.0.1 の別の番号。compose の `ports` を、リポジトリの外に置く上乗せのファイルで置き換える）・使い捨ての資格情報で起動し、終わったらコンテナ・ボリューム・一時ファイルをすべて消す
B. 依頼者の `mastersmith` プロジェクトの内部DB を PostgreSQL に切り替えて確かめ、終わったら H2 に戻す
X. Other (please specify)

[Answer]: A

## Q3. [リリースの担当] 使い捨ての PostgreSQL の確かめのログインと監査の数え

PostgreSQL の確かめのスモークテストには、ログインが要ります。パスワードを AI が扱わない決まり（`project.md` の Corrections）は、依頼者の実際のパスワードについての決まりです。使い捨ての環境では、乱数の資格情報を使えます。

**推奨: A。** 理由:

- 使い捨ての環境の初期管理者は、確かめのために作る乱数の資格情報で、依頼者の実際のパスワードではありません。終わったら資格情報を消します。
- 依頼者の操作が要らず、監査の件数も AI が数えるため、期待との照らしが確実です。

A. 使い捨ての初期管理者の資格情報（乱数）で、AI が API でログイン・トークンの更新・読むだけの API・ログアウトを行い、監査の件数も AI が数える。依頼者は何も操作しない
B. 依頼者がブラウザでログインする（使い捨ての資格情報を依頼者に渡す）
X. Other (please specify)

[Answer]: A

## Sources

- `git log --oneline main..develop`・`git status`（今の `main` との差 69 コミット。読み取り）
- 前の手順: `aidlc/spaces/default/intents/261110-deps-forks-review/operation/deployment-pipeline/`（`cd-config.md`・`deployment-strategy.md`・`rollback-runbook.md`・`deployment-pipeline-questions.md`）
- この Intent の記録: `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/ci-pipeline/`（`ci-config.md`・`quality-gates.md`）、`construction/build-and-test/`（`build-and-test-summary.md`・`test-results.md`）、`construction/u4-local-runtime-docs/infrastructure-design/`（`infrastructure-specification.md`・`cicd-pipeline.md`・`monitoring-design.md`）・`code-generation/code-summary.md`、`construction/u4-local-runtime-docs/nfr-design/security-design.md`（DD-8）
- リポジトリ: `compose.yaml`（`internal-db-postgres`・`app` の `depends_on`）、`.env.example`、`docs/internal-db.md`・`docs/deployment.md`・`docs/operations.md`、`Dockerfile`、`scripts/ops-readonly-check.mjs`・`scripts/count-db-copy.mjs`・`scripts/ci-attempts.mjs`、`backend/src/main/java/cherry/mastersmith/audit/domain/AuditEventType.java`、`backend/src/main/java/cherry/mastersmith/auth/web/AuthController.java`・`OriginVerifier.java`
- 決まり: `aidlc/spaces/default/memory/team.md`（Way of Working・Deployment・Testing Posture）、`project.md`（Deployment・Corrections・Forbidden）、`aidlc/spaces/default/knowledge/aidlc-shared/ops-notes.md`

## Assumptions & Open Questions

- [assumption] 動いている `mastersmith-app-1` の状態（healthy・イメージ `e4eb8ce7de01`）と `mastersmith:pre-deps-forks-review`（`0d4b6e8866a9`）の存在は、Deployment Execution の始め（順 3・順 4）の `docker ps`・`docker images` で確かめ直す。
- [assumption] 配備の前の複写の数え（台本 A3）は、初期管理者の状態を数えるために依頼者の `.env` から初期管理者のメールアドレスを読む（出力は 0・1 だけで値は出ない。`docs/internal-db.md`）。Q1〜Q3 の範囲には含まれないため、Deployment Execution で流す前に、配備の前と配備の後の 2 回分の許しを依頼者に得る。許しが得られないときは、複写は取るが数えず、救済の見込みは依頼者の答えだけで決める。
- [assumption] 先頭のコミットの CI は通る（配備の前の検査の後の差は記録だけ）。通らなければ順 1 で止め、`team.md` の「不安定なテストと CI の失敗」の決まりで扱う。
- [open] 使い捨ての環境で動かすアプリと、依頼者のアプリ・見本の PostgreSQL・Mailpit を同時に動かすと、colima の VM（メモリ 6GiB）の近くになる。使い捨てのアプリのメモリの上限は 1g に下げ（`MASTERSMITH_CONTAINER_MEMORY`）、足りなければ Mailpit を止める（`deployment-strategy.md` の 5節）。
