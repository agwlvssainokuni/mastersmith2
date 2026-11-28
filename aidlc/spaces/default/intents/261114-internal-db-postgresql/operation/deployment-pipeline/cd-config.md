# 配備の流れの構成（cd-config）

Intent 261114-internal-db-postgresql の配備の流れです。この Intent は、内部DB を既定の H2 に加えて PostgreSQL でも動かせるようにします。サーバーのソースと Flyway の PostgreSQL の部品が変わり WAR の中身が変わるため、通常どおり配備します。依頼者の動くアプリの内部DB は H2 のままで、PostgreSQL の確かめは使い捨ての別の compose プロジェクトで行います（Q2: A）。

- **配備先**: これまでどおり、開発者の PC 上のコンテナ（`compose.yaml`、プロジェクト名 `mastersmith`）。
- **配備の仕方**: 自動の配備は持たず、依頼者の承認のうえで手で配備する（`team.md`・`project.md` の Deployment）。本番配備の承認者は依頼者。
- **この文書の元**: 前の配備の手順（`aidlc/spaces/default/intents/261110-deps-forks-review/operation/deployment-pipeline/`）と、リポジトリの `Dockerfile`・`compose.yaml`・`docs/deployment.md`・`docs/internal-db.md`・`docs/operations.md` を正とし、今回の差だけを書く（`project.md` の Deployment の学び）。
- **上流**: CI Pipeline（`construction/ci-pipeline/ci-config.md`・`quality-gates.md`）、Build and Test（`construction/build-and-test/`）、u4 の Infrastructure Design（`construction/u4-local-runtime-docs/infrastructure-design/`）。
- **決定**: `deployment-pipeline-questions.md`（Q1〜Q3 すべて A）。

## 1. 配備する版と、今の状態

| 項目 | 値 |
|---|---|
| 今の状態 | アプリ `mastersmith-app-1` は healthy で動いている（約 2 週間）。イメージは前の配備の `mastersmith:local`（`e4eb8ce7de01`、Intent 261110-deps-forks-review で配備）。見本の PostgreSQL `mastersmith-targetdb-postgres-1` は E2E のためにポート 15432 を開けた形で動いている。Mailpit は動いている。lgtm・collector は止まっている。H2 のボリューム `mastersmith_mastersmith-data` は残っている |
| 配備する版 | Q1: A で、配備の前に `develop` を `main` へ fast-forward した後の `main` の先頭（今の `main` は `develop` より 69 コミット遅れ）。取り込みと `origin` へのプッシュは依頼者の操作で、AI は実行しない |
| 変わるもの（配備に入る） | `backend/src/main`: U1（内部DB の種類の判断・PostgreSQL 用の移行 `db/migration-postgresql/V1〜V14`・接続ごとの `lock_timeout`・起動の失敗の記録・Flyway の PostgreSQL の部品 `flyway-database-postgresql` の追加）、U2（`common.persistence` の「あれば更新・無ければ挿入」の手順・`savePreferences`・`RoleStore`・`DslPreviewRepository` の書き直し・`RowLockFailures` の 40P01）。`backend/gradle.lockfile`: `flyway-database-postgresql`（12.4.0）の分 |
| 変わらないもの | H2 の移行（`db/migration/`、版 14）・画面（`frontend/src`）・`Dockerfile`・既定の内部DB（H2）・Spring Boot・H2・JRE のイメージ。内部DB（H2）のスキーマは変更なし。`.env` の変更なし（依頼者の `.env` は読まない・変えない） |
| 配備に入らない変更 | `.env.example`・`compose.yaml`（`internal-db-postgres` の追加）・`.github/`・`docs/`・テスト・`aidlc/` |
| 戻し先 | 入れ替えの前に今の `mastersmith:local` に付けるタグ `mastersmith:pre-internal-db-postgresql`（`e4eb8ce7de01`）。前の戻し先 `mastersmith:pre-deps-forks-review`（`0d4b6e8866a9`）は残っている |
| 片付けの候補 | 7節の手順 |
| Dependabot の PR | この配備に入れない（`origin/dependabot/*`。`team.md` の決まり: 手元で版と lockfile を更新して `verify` を通してから統合する。別の機会） |

## 2. 今回の変更と、配備への影響

| 変更 | 配備への影響 |
|---|---|
| 内部DB の種類の判断（`MASTERSMITH_DB_URL` が `jdbc:postgresql:` なら PostgreSQL、それ以外は H2） | 依頼者の配備（H2）では、PostgreSQL 用の移行は当たらない。S1 で Flyway の `Migrating schema` が 0 件・版 14 のままであることを確かめる |
| PostgreSQL 用の移行（`db/migration-postgresql/V1〜V14`）と `flyway-database-postgresql` 12.4.0 | WAR に入っていることを順 2 と S1 で確かめる（`verifyPostgresMigrationsInWar` と同じ確かめ）。PostgreSQL で起動して初めて使われるため、使い捨ての環境で P1 に確かめる |
| `common.persistence` の「あれば更新・無ければ挿入」・`savePreferences`・`RoleStore`・`DslPreviewRepository` の書き直し | H2 でも通る経路。S2・S3 の API・画面（ログイン・ホーム・DSL の状態・役割の一覧）で触れる。結合テストと E2E で確かめ済み |
| 起動のログに PostgreSQL の接続先の URL が出る（既知の制約。利用者・パスワードは出ない） | H2 の配備には当たらない。P1 で出ること・資格情報が出ないことを確かめる |
| 内部DB 用の PostgreSQL のコンテナ（`mem_limit: 512m`） | 使い捨ての環境の P3 で実メモリを 1 回記録する |
| アプリのコンテナが動いている | 入れ替えの操作（`docker compose up -d --build --no-deps app`）でコンテナが作り直され、約 1 分止まる |

## 3. 流れ

| 順 | 段 | すること | 行う人 | 承認 |
|---|---|---|---|---|
| 1 | 関門と `main` への取り込み（Q1: A） | アプリのソースに未コミットの変更が無いこと（`aidlc/` の下は除く）を確かめる。`git fetch` の後に台本 A2（`node scripts/ci-attempts.mjs`）で、今の `main` の先頭の後のすべてのコミットの CI を試行ごとに確かめ、先頭の CI が通っていることを確かめる（走っている最中なら終わりを待つ）。`verify`・E2E・PostgreSQL の結合テスト・CI の手動の実行は流し直さない（3.1）。**取り込み**（`git switch main && git merge --ff-only develop` の後 `develop` に戻る）は依頼者が行うか、依頼者の承認を得て AI が行う（`origin` へのプッシュは依頼者のみ） | AI と依頼者 | 依頼者の承認（`main` の取り込み） |
| 2 | WAR の作り直し | `./gradlew :backend:bootWar --rerun-tasks` で WAR を作り直し、SHA-256 を記録する。WAR の中の `static/` の画面のファイルの名前が今の `frontend/dist` と同じこと、`WEB-INF/lib` に `flyway-database-postgresql-12.4.0` があること、`WEB-INF/classes/db/migration-postgresql/` に V1〜V14 があること、`WEB-INF/classes/db/migration/` が版 14 のままであること（名前だけを見る。`unzip -Z1`）を確かめる（`Dockerfile` は手元の WAR を写すだけ。`project.md` の学び）。シェルに `MASTERSMITH_IMAGE_TAG` が残っていないこと（`env \| grep -c MASTERSMITH_IMAGE_TAG` が 0）を確かめる | AI | — |
| 3 | 配備の前の環境の確かめ | `docker ps`・`docker images` で今の状態（1節）を確かめる。台本 A1 `node scripts/ops-readonly-check.mjs --war backend/build/libs/mastersmith.war` で、動いているコンテナの版とダイジェストが `compose.yaml` と一致し、WAR の SHA-256 が順 2 と一致することを確かめる。`.env` は項目の名前の数だけ（値は出ない） | AI | — |
| 4 | 戻し先のタグ | `docker tag mastersmith:local mastersmith:pre-internal-db-postgresql`。付けた後に ID が `e4eb8ce7de01` で始まることを確かめる | AI | — |
| 5 | 救済の見込み | 依頼者に、前の配備の後に初期管理者のパスワードを画面で変えた・止めた・印を外したことがあるかを尋ねる。順 6 の複写の数えで裏付ける | AI と依頼者 | — |
| 6 | 配備の前の複写（H2） | T0 を控える。`docker compose stop app` でアプリを止める（動いているため。約 10 秒）。内部DB を `~/.mastersmith-backup/`（権限 700）へ `…-pre-internal-db-postgresql.tgz`（権限 600）として複写する（4節）。台本 A3 で数える（4.1。`.env` を読むため、流す前に依頼者の許しを得る） | AI | 依頼者の承認（アプリを止めて入れ替えるため。順 6〜8 をまとめて承認） |
| 7 | 入れ替え | `docker compose up -d --build --no-deps app`。入れ替えの後に `docker inspect` でコンテナのイメージ ID と `mastersmith:local` の ID が一致するかを確かめ、食い違えば `--force-recreate --no-deps app` で作り直す（`project.md` の学び）。見本の PostgreSQL・Mailpit は作り直さない。`--profile internal-db-postgres` は付けない（H2 のまま） | AI | 順 6 の承認に含む |
| 8 | 健全性（H2） | `deployment-strategy.md` の S1（healthy・`/actuator/health` の 200・移行が当たらないこと・起動のログ・コンテナの中の WAR の SHA-256・WAR の PostgreSQL の部品と移行） | AI | — |
| 9 | 4.1 の結果での合わせ直し | 4.1 の数が前提と違うとき（初期管理者の状態など）は、スモークテストの前に依頼者と合わせ直し、監査の期待を直す | AI と依頼者 | 依頼者の決定 |
| 10 | スモークテスト（H2） | `deployment-strategy.md` の S2〜S4。AI の未認証の確かめとアプリのログを先に行い、依頼者には Chrome でのログインと見るだけの画面だけを頼む（`project.md` の Deployment）。監査に残るのはログイン（とログアウト）だけ。ログインの前に伝える | AI と依頼者 | 監査に残る操作は前もって伝える |
| 11 | 配備の後の複写と環境の確かめ（H2） | 依頼者に伝えてから、アプリを止めて内部DB を `…-after-internal-db-postgresql.tgz`（権限 600）として複写し、すぐ起動し直す（約 10 秒）。起動し直した後も healthy とイメージ ID の一致を確かめる。台本 A3 を `--since <T0> --set basic,audit` で流し、監査の種類と結果ごとの件数を `deployment-strategy.md` の 3.1 と照らす（S5）。台本 A1 を流し直し、アプリのコンテナを含めて版とダイジェストを確かめる | AI | 依頼者に伝えてから |
| 12 | PostgreSQL の内部DB の確かめ（Q2: A・Q3: A） | 使い捨ての別の compose プロジェクト `mastersmith-pgtrial` で、`deployment-strategy.md` の 5節の P1（起動確認）・P2（スモークテスト）・P3（資源）・P4（バックアップと戻しの練習）を行い、P5 で片付ける。順 7 で入れ替えた `mastersmith:local`（`--no-build`）を使う。依頼者の `mastersmith-app-1` と H2 のボリュームには触れない。依頼者は何も操作しない | AI | 依頼者への事前の知らせ（使い捨ての環境を作ること・メモリの上限・終わったら消すこと） |
| 13 | 配備の記録のコミット | Deployment Execution の記録をコミットする | AI | 段の成果物の初稿と段の承認の時は尋ねずに行う（`aidlc/` の下だけ） |
| 14 | 古いイメージの片付け | 7節の手順。片付けの前後の `docker system df` を記録する。消す一覧を示して承認を得てから `docker rmi` で消す。一覧の外のイメージには触れない | AI | 依頼者の承認（消す一覧） |
| 15 | プッシュ | `main`（順 1 の取り込み）と、配備の記録のコミットを積んだ `develop` を `origin` へプッシュするのは依頼者。`main` は順 1 の先頭のまま動かさない（記録のコミットは `develop` だけ） | 依頼者 | — |

- 配備の完了は、H2 の配備の healthy とスモークテスト（順 8・10・11）のすべてが通ったとき（`team.md` の Deployment）。順 12 の PostgreSQL の確かめは、Intent の確かめ（`TC-DEPLOY-PG`・`U4-NFR2.6-ACTUAL`）で、依頼者の配備の完了とは別に記録する。順 12 が通らないときの扱いは `deployment-strategy.md` の 6節。
- アプリは順 6 の停止から順 7〜8 の起動の確かめまで止まる（約 1〜2 分）。順 11 の複写の間にも約 10 秒止まる。
- 開いているタブがあれば、順 8 の後に読み込み直す（画面は変わらないが、API のトークンの状態を揃えるため）。
- H2 側の戻しの練習は行わない。H2 のスキーマと `.env` の変更が無く、戻しはイメージだけのため（`project.md` の Deployment の 2026-11-07 の決まり）。PostgreSQL の戻しの練習は順 12 の P4 で行う（`team.md` の Deployment）。
- 順 14 の片付けは、配備が完了してから行う（戻し先のタグ `mastersmith:pre-internal-db-postgresql` は残す）。
- 監視（lgtm・collector）は配備では起動しない。

### 3.1 配備の前の検査（流し直さないもの）

| 検査 | 結果 | 出典 |
|---|---|---|
| `./gradlew :backend:cleanTest :backend:cleanIntegrationTest verify` | 通過（29分48秒。単体 3,079・結合 1,732〈飛ばし 10〉、失敗 0。72 パッケージが下限以上） | `construction/build-and-test/test-results.md` |
| PostgreSQL の結合テスト（明示して流す `:backend:internalDbPostgresTest`） | 31 クラス・76 件が通過 | 同 |
| E2E | 298 件が通過（実ブラウザ Chromium） | 同 |
| CI（`develop` へのプッシュ） | 成功。検査の job 26分03秒（基準 21分32秒の 1.1 倍を超えたが、手動の実行の測り直しで約 21分14秒に収まり、ランナーのばらつきと判断。約 42 分の線の内） | `construction/ci-pipeline/ci-config.md` |
| CI の手動の実行（`internal_db_postgres=true`） | 成功（PostgreSQL の結合テストを飛ばさずに実行） | 同 |
| 先頭の CI | 順 1 で台本 A2 により試行ごとに確かめる | — |
| k6（負荷の試験） | 流さない。Spring Boot・H2・JRE が変わらず H2 の性能の目標を変えない（Build and Test の NFR1。理由は `deployment-pipeline-questions.md`「k6 を流さない理由」） | `construction/build-and-test/test-results.md` |

## 4. 内部DB（H2）の複写

- H2 のスキーマの移行が無いため、配備の前の複写はバックアップとして取る（戻しの第二の手。`rollback-runbook.md` の 3節）。配備の後の複写は、スモークテストで監査に残る操作（ログイン）を行うため、監査の確かめに使う（`project.md` の Deployment の 2026-11-07 の決まり）。
- 取り方は `docs/internal-db.md` の「内部DBのバックアップと戻し方」のとおり。置き場は `~/.mastersmith-backup/`（権限 700、複写は 600）。`mktemp -d` の macOS の一時ディレクトリは使わない（colima の VM から見えない。`project.md` の学び）。取り方のイメージは `Dockerfile` と同じ JRE のイメージ（`eclipse-temurin:25.0.5_8-jre-noble@sha256:a98128a5…`、`Dockerfile` は変わっていない）。

```bash
date -u +%Y-%m-%dT%H:%M:%SZ          # T0 を控える
docker compose stop app              # アプリを止める（動いているため）
docker ps --filter name=mastersmith-app-1 --format '{{.Names}}'   # 空であること
mkdir -p ~/.mastersmith-backup && chmod 700 ~/.mastersmith-backup
docker run --rm -v mastersmith_mastersmith-data:/data -v "$HOME/.mastersmith-backup":/backup eclipse-temurin:25.0.5_8-jre-noble@sha256:a98128a57de944a72bd31fbc79b898edd5a5864d3652071d5bbd2160ab7d7dce \
  tar czf /backup/mastersmith-data-$(date +%Y%m%d%H%M)-pre-internal-db-postgresql.tgz -C /data .
chmod 600 ~/.mastersmith-backup/*-pre-internal-db-postgresql.tgz
ls -l ~/.mastersmith-backup/          # ファイルができたこと・権限 600（中身は開かない）
node scripts/count-db-copy.mjs --copy ~/.mastersmith-backup/<上の複写> --since <前の配備の後の複写を取り終えた時刻> --set basic,audit
```

- `--since` は前の配備（261110-deps-forks-review）の後の複写を取り終えてアプリを起動し直した時刻（その `deployment-log.md` の順 11）。前の配備の後に監査に残った操作の内訳を出すため。

### 4.1 配備の前の複写で数えるもの（台本 A3、`--set basic,audit`）

台本は複写を `build/count-db-copy/` の下の実行ごとの置き場（権限 700）に展開し、H2 を読み取りで開いて数だけを出し、終わったら置き場を消す（`docs/internal-db.md`）。値（メールアドレス・ロールの名前・DSL の本文）は出さない。流した後に `build/count-db-copy/` に `work-*` が残っていないことを確かめる。

| 数えるもの | 見込み | 違ったとき |
|---|---|---|
| スキーマの版 | 14 | 違えば止めて依頼者に諮る |
| 初期管理者の行・停止・管理者の印（`.env` にあるかの 0・1 を含む） | 行あり・停止していない・印あり | 当たらなければ救済が働く見込み。入れ替えの前に依頼者の了承を得る |
| 利用者の数・管理者・有効な管理者・停止 | — | 配備の後の数え（順 11）と比べる基準 |
| 監査の全体の数と、前の配備の後（`--since`）の種類と結果ごとの件数 | 前の配備の後の数え以上。前の配備の後の件数は、依頼者がアプリを使った分だけ | 当たらない種類があれば依頼者に確かめる |

- PostgreSQL の内部DB の複写（`pg_dump`）は台本 A3 では数えられない（H2 の複写だけを数える）。P4 で `psql` により数える。

## 5. 決まりと上流との差（記録）

- **上流**: この Intent には CI Pipeline（`construction/ci-pipeline/`）と、u4 の Infrastructure Design（`construction/u4-local-runtime-docs/infrastructure-design/`）の記録がある。CI の設定（`.github/workflows/ci.yml`）の変更は、手動の入力 `internal_db_postgres` とその手順だけで、関門の基準と段の並びは変えていない。
- **前の Intent の「次の配備へ引き継ぐこと」**: 前に配備されていない Intent は無い（前の配備は 261110-deps-forks-review）。この Intent の引き継ぎ（PostgreSQL の起動確認・スモークテスト・バックアップと戻しの練習・内部DB 用コンテナの実メモリ）は、順 12 と `deployment-strategy.md` の 5節に入れた。
- **H2 の配備と PostgreSQL の確かめを分けた**: `team.md` の Deployment は、手元の配備は H2 のままにし、PostgreSQL の内部DB は使い捨ての PostgreSQL を相手に確かめるとしている。依頼者の `.env` を変えず、動いているアプリを PostgreSQL に切り替えないために、別の compose プロジェクト（`mastersmith-pgtrial`）を使う（Q2: A）。
- **H2 側の戻しの練習を行わない**: H2 のスキーマと `.env` の変更が無いため（`project.md` の Deployment の 2026-11-07 の決まり）。
- **E2E**: 配備の前の E2E は Build and Test の 298 件で満たす（流し直さない）。
- **既定の内部DB**: H2 のまま（この配備で変えない。`.env`・`compose.yaml` の既定の経路は H2）。

## 6. 成果物と版の識別

- 成果物は順 2 で作り直した実行可能 WAR と、それを写したイメージ `mastersmith:local`。順 12 の使い捨てのアプリも同じイメージ（`--no-build`）を使う。
- 版はコミットのハッシュで識別する。配備する版は順 1 で取り込んだ `main` の先頭。
- どのコミットをリリースしたかは、`main` の先頭と Deployment Execution の記録で追う（`team.md` の Deployment）。

## 7. 古いイメージの片付けの候補

Deployment Execution の直前（順 14 の前）に `docker images` と、`compose.yaml`・`perf/versions.env`・`Dockerfile`・`backend/src/test/java/cherry/mastersmith/targetdb/testsupport/TargetDbImages.java` の固定先とを照らして決める。ここには具体のイメージ ID を書かず、手順だけを書く。

1. `docker images` と `docker system df` を記録する（片付けの前）。
2. 固定先から外れたイメージと、新しい戻し先 `mastersmith:pre-internal-db-postgresql` より古い `mastersmith` のタグ（今は `mastersmith:pre-deps-forks-review`。1つ前の版の戻し先を残すか消すかは一覧で依頼者に諮る）を候補にする。
3. 各候補について `docker ps -a --filter ancestor=<ID>` が 0 件であることを確かめる（止まっているコンテナ・使い捨ての環境のコンテナも含めて 0 件）。
4. 消す一覧（名前・ID・大きさ・理由）を示して承認を得てから `docker rmi` で消す。一覧の外のイメージには触れない。
5. 残すもの: `mastersmith:local`・`mastersmith:pre-internal-db-postgresql`・固定先のイメージ・`testcontainers/ryuk` など。内部DB 用の `postgres` は見本の対象DB と同じ版とダイジェストのため、1つのイメージとして残る。
6. 消した後に `docker system df` を記録する。

## Sources

- 前の手順: `aidlc/spaces/default/intents/261110-deps-forks-review/operation/deployment-pipeline/`（`cd-config.md`・`deployment-strategy.md`・`rollback-runbook.md`・`deployment-pipeline-questions.md`）
- この Intent: `construction/ci-pipeline/`（`ci-config.md`・`quality-gates.md`）、`construction/build-and-test/`（`build-and-test-summary.md`・`test-results.md`）、`construction/u4-local-runtime-docs/infrastructure-design/`（`infrastructure-specification.md`・`cicd-pipeline.md`・`monitoring-design.md`）・`code-generation/code-summary.md`（いずれも `aidlc/spaces/default/intents/261114-internal-db-postgresql/` の下）
- 質問と答え: `deployment-pipeline-questions.md`（Q1〜Q3）
- 手順の続き: `deployment-strategy.md`（起動の確かめ・スモークテスト・PostgreSQL の確かめ）・`rollback-runbook.md`（戻し）
- リポジトリ: `Dockerfile`、`compose.yaml`、`.env.example`、`docs/deployment.md`・`docs/internal-db.md`・`docs/operations.md`、`scripts/ops-readonly-check.mjs`・`scripts/count-db-copy.mjs`・`scripts/ci-attempts.mjs`、`git log main..develop`
- 決まり: `aidlc/spaces/default/memory/team.md`（Deployment・Way of Working）、`project.md`（Deployment・Corrections・Forbidden）、`aidlc/spaces/default/knowledge/aidlc-shared/ops-notes.md`

## Assumptions & Open Questions

- [assumption] 初期管理者の状態は前の配備のまま。救済の見込みは順 5 で依頼者に確かめ、4.1 で裏付ける。
- [assumption] 先頭の CI は通る（配備の前の検査の後の差は記録だけ）。通らなければ順 1 で止め、`team.md` の「不安定なテストと CI の失敗」の決まりで扱う。
- [assumption] 台本 A3 は依頼者の `.env` から初期管理者のメールアドレスを読む（出力は 0・1 だけ）。流す前に、順 6 と順 11 の 2 回分の許しを依頼者に得る。許しが無いときは複写を取るだけで数えない。
- [assumption] 順 12 の使い捨ての環境は、順 7 でイメージ `mastersmith:local` を作り直した後に起動する（`--no-build`）。順 7 の前に起動すると、古いイメージ（PostgreSQL 用の移行を持たない版）を使ってしまうため、順序を守る。
