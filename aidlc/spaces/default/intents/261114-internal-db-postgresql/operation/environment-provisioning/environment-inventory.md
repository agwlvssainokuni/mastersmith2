# 環境の一覧（environment inventory） — Intent 261114-internal-db-postgresql

この Intent の配備先は、開発者の PC 上のコンテナ（colima）です。クラウドの環境・IaC・検証環境は無い（配備先が決まるまで作らない。`team.md`・`project.md` の Deployment）。ここに書くのは、配備と確かめが使う手元の環境の一覧です（読み取りで確かめた値。2026-11-28）。

## 1. 実行の基盤

| 項目 | 値 |
|---|---|
| コンテナの実行環境 | colima の `default`（Running）、aarch64、CPU 4・メモリ 6GiB・ディスク 100GiB |
| Docker | 29.9.3。Docker Compose 5.8.1 |
| PC のディスク | 460GiB 中の空き約 28GiB |
| Docker の使用量 | イメージ 12 個（約 7.6GB。回収の見込み約 2.4GB）、ボリューム 13 個（約 2.4GB。回収の見込み約 1.4GB）、ビルドキャッシュ約 2.3GB |

## 2. 動いている環境（依頼者の手元。この Intent の配備の対象）

| 名前 | イメージ | 状態 | 資源の上限 | ポート | 内部DB |
|---|---|---|---|---|---|
| `mastersmith-app-1` | `mastersmith:local`（`e4eb8ce7de01`。前の配備の版） | healthy（2 週間） | メモリ 2g・CPU 4 | 127.0.0.1:8080 | H2（ボリューム `mastersmith_mastersmith-data`） |
| `mastersmith-targetdb-postgres-1` | `postgres:18.6`（`sha256:e3d24f69…`） | Up（E2E のために 127.0.0.1:15432 を開けた形で作り直した） | 512m | 127.0.0.1:15432 | 見本の対象DB（内部DB ではない） |
| `mastersmith-mailpit-1` | `axllent/mailpit:v1.33.1` | healthy | 256m | 127.0.0.1:8025・1025 | — |
| `mastersmith-lgtm-1`・`mastersmith-otel-collector-1` | `grafana/otel-lgtm:0.40.0`・`otel/opentelemetry-collector:0.165.0` | 止まっている（起動しない） | — | — | — |

## 3. この配備で作る環境

| 環境 | 作る時期 | 内容 | 後始末 |
|---|---|---|---|
| H2 の配備（`mastersmith` プロジェクト） | Deployment Execution の入れ替え | アプリのコンテナを新しいイメージで作り直す（`docker compose up -d --build --no-deps app`）。戻し先のタグ `mastersmith:pre-internal-db-postgresql`（今の `e4eb8ce7de01`）を入れ替えの前に付ける | 残す |
| 使い捨ての PostgreSQL の確かめ（`mastersmith-pgtrial` プロジェクト） | Deployment Execution の PostgreSQL の確かめ（P1〜P5） | 内部DB 用の PostgreSQL（`internal-db-postgres`。`postgres:18.6` の同じダイジェスト、512m、ポートを開けない、専用のボリューム）と、アプリ（上限 1g、127.0.0.1:18080）。使い捨ての初期管理者・資格情報（乱数。リポジトリの外の一時ファイル、権限 600）。上乗せのファイルもリポジトリの外 | コンテナ・ボリューム・上乗せのファイル・資格情報の一時ファイルをすべて消す。`mastersmith-*` の既存のものが残っていることを確かめる |
| 内部DB の複写 | 配備の前・後と PostgreSQL の練習 | `~/.mastersmith-backup/`（権限 700、複写 600）。PostgreSQL の練習の複写は使い捨て | H2 の複写は残す。PostgreSQL の練習の複写は確かめの後に消す |

## 4. 資源の見積り（同時に動くもの）

| 時期 | 動くもの | 上限の合計 |
|---|---|---|
| 配備（H2） | app（2g）・見本の PostgreSQL（512m）・Mailpit（256m） | 約 2.8GiB |
| PostgreSQL の確かめの間 | 上の 3 つ＋使い捨てのアプリ（1g）＋内部DB 用の PostgreSQL（512m） | 約 4.3GiB（VM の 6GiB の内） |
| 同時に起動しない | 監視（lgtm 1.5g・collector）・負荷の試験の環境 | — |

## 5. 秘密情報の置き場

- 依頼者の実際の資格情報: Git 管理外の `.env`（AI は読まない。例外は台本 A3 の初期管理者のメールアドレスの 0・1 の確かめ。Deployment Execution で許しを得る）。
- 使い捨ての確かめの資格情報: 乱数で作った一時ファイル（リポジトリの外、権限 600）。確かめの後に消す。出力・記録に値を書かない。
- クラウドのシークレットの置き場・パラメーターストアは無い。

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/environment-provisioning/environment-provisioning-questions.md`（読み取りの結果）
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-pipeline/cd-config.md`・`deployment-strategy.md`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/u4-local-runtime-docs/infrastructure-design/infrastructure-specification.md`
- `compose.yaml`・`docs/deployment.md`

## Assumptions & Open Questions

- [assumption] 使い捨てのアプリのポート 127.0.0.1:18080 は、確かめの間も空いている（Deployment Execution の直前に `lsof` で確かめる）。
