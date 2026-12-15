# 起動の確かめの報告（health check report） — Intent 261114-internal-db-postgresql

## 1. H2 の配備（S1。依頼者の `mastersmith-app-1`）

| 確かめ | 結果 |
|---|---|
| 健全性 | healthy。コンテナの中の `/actuator/health` が 200（compose と同じ `/dev/tcp` で確かめた）。メモリの上限は 2 GiB |
| イメージ | コンテナのイメージ ID は `0998b9667858`（`mastersmith:local` と一致、戻し先 `e4eb8ce7de01` とは違う）。コンテナの中の WAR の SHA-256 が配備の記録の順 2 と一致 |
| 部品 | WAR の `WEB-INF/lib` に `flyway-database-postgresql-12.4.0.jar`。`WEB-INF/classes/db/migration-postgresql/` に V1〜V14 の 14 件。`WEB-INF/classes/db/migration/`（H2）は V1〜V14 のまま |
| 移行 | 起動のログで内部DB の種類は H2（`internalDbKind`）。Flyway は 14 件を検証し、「Schema "PUBLIC" is up to date. No migration necessary.」、`migrationCount` 0。`Migrating schema` は 0 件 |
| 起動のログ | INFO 39・WARN 2・ERROR 0。WARN は前の版から出ているもの 2 つだけ（Bean の後処理の案内・Flyway の H2 の版の案内）。救済の WARN 0。初期管理者の INFO はメールアドレスをそのまま出さない形（`maskedEmail` のキーあり） |
| 配備の後の起動し直し（順 11） | 起動し直した後も healthy・イメージ ID の一致 |

## 2. PostgreSQL の内部DB（使い捨て。P1・P3）

| 確かめ | 結果 |
|---|---|
| P1(1) 内部DB 用の PostgreSQL | healthy（`pg_isready -h 127.0.0.1`）。`mem_limit` 512m |
| P1(2) アプリ | `mastersmith-pgtrial-app-1` が healthy で 16 秒（コンテナの作成から）。内部DB の種類は `POSTGRESQL` |
| P1(3) 移行 | 空の PostgreSQL に Flyway が V1〜V14 を適用（`Successfully applied 14 migrations … now at version v14`、`migrationCount` 14・`migrationMillis` 360）。`flyway_schema_history` は 14 件。U1 の基準 `INTERNAL_DB_PG_BASELINE`（`migrationMillis` 308・`startupToHealthMs` 1,775）と同じ水準 |
| P1(4) ERROR | 0 件。WARN は Bean の後処理の案内 1 件 |
| P1(5) 接続先の URL と資格情報 | 起動の出力に資格情報を含まない接続先の URL が出た（`jdbc:postgresql://…` を含む行が 2 つ。Flyway の INFO と Hibernate の INFO。既知の制約）。使い捨ての内部DB のパスワード・利用者・初期管理者のパスワード・署名鍵の値は、アプリのログに 0 件 |
| P1(6) 初期管理者 | 監査に `INITIAL_ADMIN_CREATED`（SUCCESS）が 1 件 |
| P3 資源 | `docker stats --no-stream`: 内部DB 用の PostgreSQL は 83.6MiB / 512MiB、使い捨てのアプリは 412.3MiB / 1GiB。512m の内（NFR2.6） |

## 3. 判定

H2 の配備と PostgreSQL の確かめは、いずれも起動の確かめを通った。

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-pipeline/deployment-strategy.md`（2節 S1・5節 P1・P3）
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-execution/deployment-log.md`
- `docker logs`・`docker inspect`・`docker stats`（値は出さず、ロガーと件数だけ）

## Assumptions & Open Questions

None.
