# 配備の記録（deployment log） — Intent 261114-internal-db-postgresql

配備日: 2026-11-29（JST）。流れは `operation/deployment-pipeline/cd-config.md` の 3節。値（資格情報・メールアドレス・パスワード）は書かない。

## 1. 配備した版

| 項目 | 値 |
|---|---|
| コミット | `main` と `develop` の先頭 `51fc4603`（配備の前に `develop` を `main` へ fast-forward で取り込んだ。コードの差は Build and Test の `2cc11275` と同じで、後の差は `aidlc/` の記録だけ） |
| WAR | `backend/build/libs/mastersmith.war`、SHA-256 `3a7e297a6f5909ddf2fa900621948bf76a953cd92378cb42d126879e4636596c`（`./gradlew :backend:bootWar --rerun-tasks`）。中に `flyway-database-postgresql-12.4.0.jar`、`db/migration-postgresql/V1〜V14`（14 件）、`db/migration/` の V1〜V14（H2。V14 が最後）。`static/` の画面のファイルの名前は `frontend/dist` と同じ |
| 新しいイメージ | `mastersmith:local`（`sha256:0998b9667858…`）。コンテナのイメージ ID と一致（入れ替えの後と、順 11 の起動し直しの後の 2 回）。コンテナの中の WAR の SHA-256 も上と一致 |
| 戻し先 | `mastersmith:pre-internal-db-postgresql`（`e4eb8ce7de01`。前の配備の版） |

## 2. 流れの実行（時刻は UTC。T0 = 2026-11-29T00:14:38Z）

| 順 | すること | 結果 |
|---|---|---|
| 1 | 関門と `main` への取り込み | アプリのソースに未コミットの変更なし。台本 A2: 68 コミットのうち CI の実行があるのは `04a61517`・`2cc11275` の 2 つ（push 2 回と手動 1 回）で、すべて 1 回目で success。再実行で通った実行 0 件、最後の試行が通っていない実行 0 件。依頼者の承認で `main` を fast-forward（`51fc4603`）。`origin` への push は依頼者 |
| 2 | WAR の作り直し | 上の 1 節のとおり。`MASTERSMITH_IMAGE_TAG` はシェルに無い |
| 3 | 配備の前の環境の確かめ（台本 A1） | 動いているコンテナ（見本の PostgreSQL・Mailpit）の版・ダイジェストが `compose.yaml` と一致、食い違い 0 件。WAR の SHA-256 は順 2 と一致 |
| 4 | 戻し先のタグ | `mastersmith:pre-internal-db-postgresql` = `e4eb8ce7de01` |
| 5 | 救済の見込み | 依頼者の答え: 変えていない。複写の数えで裏付けた |
| 6 | 配備の前の複写 | アプリを停止（約 10 秒）。`~/.mastersmith-backup/mastersmith-data-202611290914-pre-internal-db-postgresql.tgz`（権限 600・約 42KB）。台本 A3: スキーマの版 14、初期管理者の行あり・停止 0・管理者の印あり、利用者 3・管理者 1・有効な管理者 1・停止 0、DSL の適用の版 8・プレビュー 0、監査の全体 344、`--since 2026-11-13T07:15:00Z`（前の配備の後）の件数 0。`build/count-db-copy/` に `work-*` は残っていない |
| 7 | 入れ替え | `docker compose up -d --build --no-deps app`。コンテナのイメージ ID と `mastersmith:local` が一致（`0998b9667858`）。`--profile internal-db-postgres` は付けていない（H2 のまま） |
| 8 | 健全性（S1） | `health-check-report.md` |
| 9 | 4.1 の合わせ直し | 不要（数えは前提どおり） |
| 10 | スモークテスト（S2〜S4） | `smoke-test-results.md` |
| 11 | 配備の後の複写と環境の確かめ | アプリを停止して `mastersmith-data-202611290954-after-internal-db-postgresql.tgz`（権限 600・約 43KB）を取り、起動し直し（healthy・イメージ ID の一致を確認）。台本 A3（`--since 2026-11-29T00:14:38Z`）: 下の 3節 |
| 12 | PostgreSQL の内部DB の確かめ | 4節 |
| 13 | 配備の記録のコミット | 段の成果物の初稿として `aidlc/` の下をコミットする |
| 14 | 古いイメージの片付け | 5節 |
| 15 | プッシュ | 依頼者（`main` の取り込みと、記録のコミットを積んだ `develop`） |

## 3. 配備の後の複写の数え（S5）

| 数えるもの | 配備の前 | 配備の後 | 判定 |
|---|---|---|---|
| スキーマの版 | 14 | 14 | 一致 |
| 初期管理者の行・停止・管理者の印 | あり・0・あり | あり・0・あり | 一致 |
| 利用者・管理者・有効な管理者・停止 | 3・1・1・0 | 3・1・1・0 | 一致 |
| DSL の適用の版・プレビュー | 8・0 | 8・0 | 一致 |
| 監査の全体 | 344 | 348（+4） | 下の内訳のとおり |
| T0 の後の監査 | — | `LOGIN_SUCCEEDED` SUCCESS 1・`LOGGED_OUT` SUCCESS 1・`DSL_GENERATED` SUCCESS 1・`DSL_PREVIEW_DISCARDED` SUCCESS 1 | 予定の 2 件（ログイン・ログアウト）と、依頼者が S3 で押した「生成」と「破棄」の 2 件。ほかの種類・結果は 0 件 |

`build/count-db-copy/` に `work-*` は残っていない。台本 A1 を流し直し、アプリのコンテナを含めて版・ダイジェストの食い違い 0 件。

## 4. PostgreSQL の内部DB の確かめ（使い捨て。Q2: A・Q3: A）

詳細は `health-check-report.md`（P1・P3）と `smoke-test-results.md`（P2・P4）。プロジェクト名 `mastersmith-pgtrial`、アプリ 127.0.0.1:18080（上限 1g）、内部DB 用の PostgreSQL（512m・ポートを開けない・専用のボリューム）、使い捨ての資格情報（乱数。リポジトリの外・権限 600）。順 7 で作った `mastersmith:local` を `--no-build` で使った。依頼者の `mastersmith-app-1`・H2 のボリュームには触れていない。

- P1〜P4 はすべて通った。P5 の片付け: `docker compose -p mastersmith-pgtrial … down -v` でコンテナ・ネットワーク・ボリュームを消し、上乗せのファイル・資格情報の一時ファイル・Cookie の保存先・使い捨ての複写（`mastersmith-pgtrial-*.dump`）を消した。`docker ps -a`・`docker volume ls` で `pgtrial` のものが 0 件、既存の `mastersmith-app-1`・見本の PostgreSQL・Mailpit・ボリューム `mastersmith_mastersmith-data` が残っていることを確かめた。依頼者の H2 の複写（`…-pre-…tgz`・`…-after-…tgz`）は残している。

## 5. 古いイメージの片付け（順 14）

| 時点 | `docker system df`（Images） |
|---|---|
| 片付けの前 | 13 個・7.771GB（回収の見込み 2.601GB） |
| 片付けの後 | 12 個・7.566GB（回収の見込み 2.397GB） |

固定先と照らして外れたイメージは無く、候補は `mastersmith:pre-deps-forks-review`（`0d4b6e8866a9`、655MB。使うコンテナ 0 件）だけだった。依頼者の承認で `docker rmi` により消した。ほかのイメージには触れていない。残るもの: `mastersmith:local`・`mastersmith:pre-internal-db-postgresql`・固定先のイメージ。

## 6. 完了の判定

H2 の配備は、healthy・S1〜S5 のすべてが通ったため完了（`team.md` の Deployment）。PostgreSQL の確かめ（P1〜P5）も通り、Build and Test の `TC-DEPLOY-PG`（起動確認・スモークテスト・バックアップと戻しの練習）と `U4-NFR2.6-ACTUAL`（実メモリが 512m の内）は、この記録で確かめた。

## 7. 次の配備へ引き継ぐこと

- `main` の取り込みと記録のコミットの push は依頼者。
- Build and Test の `TC-WAR-NEG`（`verifyPostgresMigrationsInWar` が移行ファイルを欠いたときに失敗する確かめ）は依頼者の決定で持ち越し。
- 前の Intent の戻し先 `mastersmith:pre-deps-forks-review` は消した。今の戻し先は `mastersmith:pre-internal-db-postgresql`。
- Dependabot の PR（`origin/dependabot/*`）はこの配備に入れていない。手元で版と lockfile を更新して `verify` を通してから統合する（別の機会）。

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-pipeline/`・`operation/environment-provisioning/`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/build-and-test/build-and-test-summary.md`・`construction/ci-pipeline/ci-config.md`
- `scripts/ci-attempts.mjs`・`scripts/ops-readonly-check.mjs`・`scripts/count-db-copy.mjs`

## Assumptions & Open Questions

None.
