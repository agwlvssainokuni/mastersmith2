# 戻しの手順書（rollback-runbook）

Intent 261114-internal-db-postgresql の配備を戻す手順です。`docs/deployment.md` の「戻し方」・`docs/internal-db.md` と、前の手順（`aidlc/spaces/default/intents/261110-deps-forks-review/operation/deployment-pipeline/rollback-runbook.md`）を正とし、差を中心に書きます。

依頼者の配備（H2）には、H2 のスキーマの変更と `.env` の変更が無いため、戻しは**イメージだけ**です。H2 側の戻しの練習は行いません（`project.md` の Deployment の 2026-11-07 の決まり。`cd-config.md` の 5節）。PostgreSQL の内部DB の戻しの練習は、使い捨ての環境で `deployment-strategy.md` の P4 に行います。

## 1. 戻すきっかけ

- 起動が healthy にならない、Flyway の誤りや予定に無い移行が出る（H2 の配備では `Migrating schema` が当たらないはず）、ERROR が出続ける、ログに秘密・メールアドレスそのもの・業務データの値が出る、スモークテスト（`deployment-strategy.md` の S1〜S5）が通らない。
- 利用者の管理・役割・DSL の適用・表示の設定（`savePreferences`）の保存など、書き直した永続化の経路（`common.persistence`・`RoleStore`・`DslPreviewRepository`）に起因する誤り（保存が重複する・保存できない・ロックの待ちで失敗する）が出る。
- 戻すかどうかは依頼者に諮って決める。
- アプリが `ExitOnOutOfMemoryError` で止まっただけのときは、すぐには戻さない（`docker compose start app` で起動し直し、原因をログと終了コードで確かめる）。

## 2. 戻しの形（第一の手）: イメージだけ（H2 の配備）

- 戻し先は、配備の前に付けたタグ `mastersmith:pre-internal-db-postgresql`（イメージ ID `e4eb8ce7de01…`、Intent 261110-deps-forks-review で配備した版）。
- 内部DB（H2）はそのまま使う。スキーマは前の版と同じ（版 14）で、戻しで変わらない。PostgreSQL 用の移行は H2 では当たらないため、前の版に戻しても H2 のデータに影響しない。
- `.env`・`.env.targetdb`・見本の PostgreSQL・Mailpit は戻さない（この配備で変えていない）。
- `main` は戻さない（戻しはイメージで行い、ソースの履歴は動かさない）。戻した版と `main` の先頭が食い違うことを Deployment Execution の記録に書く。

### 2.1 手順

```bash
docker image inspect mastersmith:pre-internal-db-postgresql --format '{{.Id}}'   # sha256:e4eb8ce7de01… であること
docker compose stop app
# 調べるために、今の内部DB を複写する（docs/internal-db.md の「内部DBのバックアップと戻し方」。名前は …-before-rollback.tgz、置き場は ~/.mastersmith-backup/、複写は権限 600）
MASTERSMITH_IMAGE_TAG=pre-internal-db-postgresql docker compose up -d --no-build --no-deps app
MASTERSMITH_IMAGE_TAG=pre-internal-db-postgresql docker compose ps app   # healthy を待つ
docker inspect mastersmith-app-1 --format '{{.Image}}'   # sha256:e4eb8ce7de01… であること。違えば --force-recreate を足して作り直す
unset MASTERSMITH_IMAGE_TAG; env | grep -c MASTERSMITH_IMAGE_TAG   # 0 であること
```

- **戻している間は、アプリを起動・作り直す `docker compose` のコマンドに毎回 `MASTERSMITH_IMAGE_TAG=pre-internal-db-postgresql` を付けます。** 付けずに `docker compose up -d` を行うと、`mastersmith:local`（新しい版）で作り直されます。
- **`--no-build` を必ず付けます**（付けないと、戻し先のイメージが上書きされる）。
- **コマンドの外でこの変数を `export` したままにしないでください。**
- 入れ替えの後は、コンテナのイメージ ID が戻し先の ID と一致することを `docker inspect` で確かめる（構成が同じだと作り直されず古いイメージのまま起動することがある。`project.md` の学び）。
- 戻し先のタグのイメージが無いときは、`docs/deployment.md` の「戻し方」のとおり、前の配備のソース（Intent 261110-deps-forks-review の配備の記録のコミット）を `git worktree add` で取り出して WAR とイメージを作り直す。
- **片付け（`cd-config.md` の順 14・7節）では、戻し先 `mastersmith:pre-internal-db-postgresql` を消さない。**

### 2.2 戻したときに変わること

| 変わること | 内容 |
|---|---|
| サーバーのコード | 内部DB の種類の判断・PostgreSQL 用の移行・`flyway-database-postgresql`・`common.persistence` の書き直しがなくなる。H2 の動作と API の応答の形は同じ（結合テストと E2E で確かめた範囲） |
| 画面のファイル | 変わらない（画面はこの Intent で変えていない） |
| 表示の設定・内部DB（H2）・監査・業務データの行 | 戻しでは変わらない。戻す前に残った行はそのまま残る（監査は追記だけ） |
| 検査・CI・コンテナの版（Mailpit・lgtm・collector・対象DB） | 配備に入らないため、戻しで変わらない |

### 2.3 戻した後の確かめ

| # | 確かめ | 行う人 | 通る条件 |
|---|---|---|---|
| R1 | healthy と起動のログ | AI | `app` が healthy、`/actuator/health` が 200（bash の `/dev/tcp` で待つ）、コンテナのイメージ ID が `e4eb8ce7de01…`。ERROR 0 件。Flyway の `Migrating schema` 0 件で、検証の誤りが無い。救済の WARN 0 件 |
| R2 | 未認証の要求 | AI | `deployment-strategy.md` の S2 の (1)・(2) と同じ |
| R3 | ★ログインと画面 | 依頼者 | 初期管理者でログインし、ホームと業務データの一覧が開ける。`LOGIN_SUCCEEDED` が監査に残る（送る前に伝える） |

### 2.4 新しい版へ上げ直すとき

- 直した WAR で `docker compose up -d --build --no-deps app` を行い（`MASTERSMITH_IMAGE_TAG` を付けない）、イメージ ID の一致を確かめる。H2 では新しく当たる移行は無い。

## 3. 配備の前の複写を戻すとき（第二の手。H2）

- 内部DB（H2）が壊れた・読めないときだけ使う。戻すと、複写の後に増えた行（監査・利用者の操作）を失う。手順は `docs/internal-db.md` の「内部DBのバックアップと戻し方」のとおり。複写は `cd-config.md` の順 6 の `…-pre-internal-db-postgresql.tgz`。
- 戻す前に、今の内部DB を `…-before-restore.tgz` として複写する（調べるため）。戻すかどうかは依頼者が決める。

## 4. PostgreSQL の内部DB を実際に使っているときの戻し

この配備では、依頼者の内部DB は H2 のままで、PostgreSQL の内部DB は使い捨ての環境でだけ動かす（`cd-config.md` の順 12）。使い捨ての環境は P5 で消すため、戻すものは無い。依頼者が配備の後に自分で内部DB を PostgreSQL に切り替えて使っているときだけ、次のどちらかで戻す（戻すかどうかは依頼者が決める）。

| 戻す先 | 手順 | 失うもの |
|---|---|---|
| PostgreSQL の複写の時点 | `docs/internal-db.md` の「PostgreSQL の内部DB のバックアップと戻し」。アプリを止め、`pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists` で戻す。複写を取った時点とまったく同じ状態にしたいときは、PostgreSQL のコンテナとボリュームを消して作り直し、空の PostgreSQL に `--clean` なしで戻す。アプリを起動し直して healthy と Flyway の履歴（版 14）を確かめる | 複写を取った後の記録（利用者・ロール・DSL・監査の行など）。`--clean --if-exists` は複写にある物だけを消して作り直すため、複写の後に足された表は残る |
| H2 | `docs/internal-db.md` の「H2 に戻す」。アプリを止め、`.env` の `MASTERSMITH_DB_URL`・`MASTERSMITH_DB_USERNAME` の行を消し（またはコメントにし）、`MASTERSMITH_DB_PASSWORD` を H2 を作ったときの値に戻し、`--profile internal-db-postgres` を付けずにアプリを作り直す。H2 のデータは別のボリューム（`mastersmith-data`）に残っているため、H2 に切り替えた時点の状態に戻る | PostgreSQL にしていた間の利用者・監査・DSL は H2 には現れない（行き来しない）。PostgreSQL のコンテナとデータは止めただけでは残るため、消すかどうかは依頼者が決める |

- PostgreSQL の内部DB を使っているときに、アプリのイメージだけを前の版（`mastersmith:pre-internal-db-postgresql`）に戻すことはできない（前の版は PostgreSQL に接続できない）。イメージを戻すときは、上の「H2」の戻しを合わせて行う。
- どの戻しでも、先に今の内部DB を複写する（調べるため。`…-before-rollback`）。複写はリポジトリの外のホームの下（権限 700・600）に置き、コミットしない。

## 5. 片付けの後に戻すとき

- 片付け（`cd-config.md` の順 14・7節）で消すのは、一覧で承認を得たものだけで、1つ前の版（戻し先）は残る。2つ前の版へ戻すときは、`docs/deployment.md` の「戻し方」のとおり、その版のソースを `git worktree add` で取り出して WAR とイメージを作り直す。
- 消した外部のイメージは、配備したアプリの戻しには使わない。前の版の `compose.yaml` で動かすときは、ダイジェストで取り直す。

## Sources

- 前の手順: `aidlc/spaces/default/intents/261110-deps-forks-review/operation/deployment-pipeline/rollback-runbook.md`
- 流れ: `cd-config.md`、確かめ: `deployment-strategy.md`、質問と答え: `deployment-pipeline-questions.md`
- リポジトリ: `docs/deployment.md`（「戻し方」）、`docs/internal-db.md`（「内部DBのバックアップと戻し方」「H2 に戻す」「PostgreSQL の内部DB のバックアップと戻し」）、`compose.yaml`（`MASTERSMITH_IMAGE_TAG`・`internal-db-postgres`）
- 決まり: `aidlc/spaces/default/memory/team.md`（Deployment の戻し方）、`project.md`（Deployment の 2026-11-07 の決まりと学び）、`aidlc/spaces/default/knowledge/aidlc-shared/ops-notes.md`

## Assumptions & Open Questions

- [assumption] 戻し先のイメージ `e4eb8ce7de01` は、Intent 261110-deps-forks-review の配備の後に作り直されていない。順 4 でタグを付けるときに ID を確かめる。
- [assumption] 前の版のアプリは、PostgreSQL の内部DB（`jdbc:postgresql:`）に接続できない（PostgreSQL の部品 `flyway-database-postgresql` と PostgreSQL 用の移行を持たない。H2 の移行だけを持つ）。戻し先で確かめる必要が出たときは、使い捨ての環境ではなく書き込みの無い確かめで行う。
