# Environment Provisioning の質問（Intent 261114-internal-db-postgresql）

この Intent の配備先は、これまでどおり開発者の PC 上のコンテナ（colima）だけです（`team.md`・`project.md` の Deployment）。クラウドの環境（VPC・サブネット・セキュリティグループ・シークレットの置き場など）は無く、IaC も作っていません（U4 のインフラ設計）。この段の定番の質問は、手元の環境に読み替えて、読み取りだけで確かめた（`project.md` の Corrections: 環境に関わる段では、質問を作る前にその PC の実行環境を読み取りだけで調べ、設計の値を満たせない点を質問にする）。

## 読み取りで確かめたこと（質問にしない）

| 問い | 確かめた事実 | 判定 |
|---|---|---|
| 設計の資源の値を満たせるか（colima の VM は CPU 4・メモリ 6GiB が前提。`docs/deployment.md`） | colima の `default` は Running、aarch64、CPU 4・メモリ 6GiB・ディスク 100GiB。Docker 29.9.3、Docker Compose 5.8.1 | 満たす |
| 使い捨ての確かめ（`mastersmith-pgtrial`）を、動いているものと同時に動かせるか | 動いているもの: `mastersmith-app-1`（上限 2g）・`mastersmith-targetdb-postgres-1`（512m）・`mastersmith-mailpit-1`（256m）。使い捨ての確かめ: アプリ（上限 1g に下げる）・内部DB 用の PostgreSQL（512m）。合計の上限は約 4.3GiB で、VM の 6GiB の内。監視（lgtm 1.5g・collector）は止まったまま起動しない | 満たす（監視と負荷の試験は同時に起動しない） |
| 使うポートが空いているか | 8080（動いているアプリ）・15432（見本の PostgreSQL。E2E の上乗せ）は使用中。使い捨てのアプリには別の番号（`127.0.0.1:18080`）を上乗せのファイルで置き、内部DB 用の PostgreSQL は PC に開けない | 空いている（18080 は未使用） |
| 使うイメージが手元にあるか | `postgres:18.6`（ダイジェスト `sha256:e3d24f69…`、`compose.yaml` と同じ）が手元にある。アプリのイメージは配備の入れ替えで作る | 満たす |
| ディスクの余裕 | PC のディスクは空き約 28GiB（460GiB 中）。Docker の使用量は約 7.6GB（イメージ）・2.4GB（ボリューム）、回収の見込みはイメージ 2.4GB・ボリューム 1.4GB・ビルドキャッシュ 1.4GB。複写の置き場 `~/.mastersmith-backup/` は 30 ファイル・約 1MB | 満たす |
| 秘密情報の置き場 | 依頼者の `.env`（Git 管理外）。使い捨ての確かめの資格情報は、乱数で作った一時ファイル（リポジトリの外・権限 600）で渡し、確かめの後に消す（Q3: A）。クラウドのシークレットの置き場は無い | 該当する形で確かめる |
| 環境間の接続（別のアカウント・別の VPC） | 無い（1 台の PC の中の compose のネットワークだけ） | 該当なし |

## 質問

なし。設計の値を満たせない点は無かった。使い捨ての確かめの形（別のプロジェクト・別のボリューム・別のポート・使い捨ての資格情報）は、Deployment Pipeline の Q2: A・Q3: A で決まっている。

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-pipeline/`（cd-config.md・deployment-strategy.md・deployment-pipeline-questions.md）
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/u4-local-runtime-docs/infrastructure-design/infrastructure-specification.md`・`construction/u4-local-runtime-docs/nfr-requirements/security-requirements.md`
- `docs/deployment.md`・`compose.yaml`・読み取りのコマンド（`colima list`・`docker info`・`docker system df`・`df -h /`・`lsof`・`docker images`）
