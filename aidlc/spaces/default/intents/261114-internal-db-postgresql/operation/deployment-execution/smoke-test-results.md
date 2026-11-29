# スモークテストの結果（smoke test results） — Intent 261114-internal-db-postgresql

## 1. H2 の配備（依頼者の `mastersmith-app-1`。S2〜S5）

| # | 確かめ | 行う人 | 結果 |
|---|---|---|---|
| S2 | 未認証の要求とログ | AI | `/`・`/favicon.svg`・`/favicon.ico` が 200。`/api/me`（未認証）が 401 の Problem Details（`code` は `AUTHENTICATION_REQUIRED`）。配る画面のファイル（`/assets/index-D55ECMtF.js`・`/assets/useTranslation-DTk7Nmf5.js`）の名前が `frontend/dist` と一致し、200。ERROR・5xx は 0 件 |
| S3 | ログインと、見るだけの画面（Chrome） | 依頼者 | 「S3 済み」の答え。ログインと、ホーム・DSL の状態・業務データの一覧・役割の一覧・利用者の管理の一覧を見た。画面の崩れ・エラーの報告なし。DSL の画面で「生成」と「破棄」のボタンを押した（予定外の操作。S5 で期待に加えた） |
| S4 | 画面の操作の間のログ | AI | ERROR 0 件、5xx 0 件。WARN: 前の版から出ている 2 件（Bean の後処理・Flyway の H2 の版の案内）に加え、業務の 4xx の WARN が 2 件（`REFRESH_FAILED` 401: 読み込み直した古いタブのトークンの更新、`DSL_PREVIEW_NOT_FOUND` 404: プレビューが無いときの DSL の画面の問い合わせ）。いずれも想定内の業務の応答で、不具合ではない |
| S5 | 監査と状態の確かめ | AI | `deployment-log.md` の 3節。スキーマの版 14・初期管理者・利用者・DSL の数は配備の前と同じ。T0 の後の監査は `LOGIN_SUCCEEDED` 1・`LOGGED_OUT` 1・`DSL_GENERATED` 1・`DSL_PREVIEW_DISCARDED` 1（すべて SUCCESS）。予定外の 2 件は依頼者の操作の答えと一致し、ほかの種類・結果は 0 件 |

### 監査の期待の更新

予定は `LOGIN_SUCCEEDED` と `LOGGED_OUT` だけだったが、依頼者が DSL の画面で「生成」と「破棄」を押したと答えたため、`DSL_GENERATED`（SUCCESS 1）・`DSL_PREVIEW_DISCARDED`（SUCCESS 1）を期待に加えた。DSL の適用の版（8）は変わっておらず、プレビューは 0 件のまま（生成したプレビューは破棄された）。

## 2. PostgreSQL の内部DB（使い捨て。P2・P4）

### P2 スモークテスト（AI。使い捨ての初期管理者の資格情報。Q3: A）

| 確かめ | 結果 |
|---|---|
| 未認証 | `/`・`/favicon.svg` が 200。`/api/me`（未認証）が 401（`AUTHENTICATION_REQUIRED`） |
| ログイン | `POST /api/auth/login` が 200（項目 `accessToken`・`expiresAt`・`user`）。Cookie が保存された。使い捨ての値は出力・記録に出していない |
| トークンの更新 | `POST /api/auth/session/refresh`（`Origin` 付き）が 200 |
| 読むだけの API | `/api/me/preferences`・`/api/me/work-role`・`/api/me/navigation`・`/api/admin/roles`・`/api/admin/groups`・`/api/admin/users`・`/api/admin/dsl/status`・`/api/admin/dsl/history` がすべて 200。応答の項目の名前は想定どおり（例: `items`・`page`・`size`・`total`、`applied`・`preview`） |
| ログアウト | `POST /api/auth/session/logout`（`Origin` 付き）が 204 |
| ログ | ERROR 0 件、5xx 0 件。WARN: Bean の後処理の案内 1 件と、最初の試しで私が推測した読むだけの API のパス 4 件が `NOT_FOUND` 404（`/api/me`・`/api/roles`・`/api/dsl/status`・`/api/me/permissions` は存在しないパス。アプリの不具合ではない） |
| 監査 | `INITIAL_ADMIN_CREATED` 1・`LOGIN_SUCCEEDED` 2・`LOGGED_OUT` 2（SUCCESS）。ログインとログアウトが 2 回なのは、パスを直して流し直した 2 回目の流れの分で、期待（各 1 回）との差はこの回数だけ。トークンの更新・読むだけの API・未認証の 401・404 は監査に残らなかった（`ACCESS_DENIED` は 0 件） |

### P4 バックアップと戻しの練習

| 手順 | 結果 |
|---|---|
| 1. 複写の前の件数 | 利用者 1・ロール 0・監査（`INITIAL_ADMIN_CREATED` 1・`LOGIN_SUCCEEDED` 2・`LOGGED_OUT` 2）・`flyway_schema_history` 14 |
| 2. 複写 | アプリを止め、`docker compose exec -T … sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc'` で `~/.mastersmith-backup/` に取った（権限 600、約 36KB、1 秒、15 表のデータ）。パスワードを引数にも手元のシェルにも書いていない |
| 3. 同じ DB に戻す | アプリを起動して使い捨ての管理者でログイン・ログアウトし、監査を増やした（`LOGIN_SUCCEEDED` 3・`LOGGED_OUT` 3）。アプリを止めて `pg_restore --clean --if-exists` で戻すと（0 秒）、件数が複写の前と一致した（`LOGIN_SUCCEEDED` 2・`LOGGED_OUT` 2）。複写の後に増えた行は消えた |
| 4. 完全に戻す | `docker compose rm -sf internal-db-postgres` とボリューム `mastersmith-pgtrial_mastersmith-internal-db-postgres` の削除で作り直した空の PostgreSQL（表 0）に、`--clean` なしで `pg_restore`（8 秒。コンテナの作り直しから戻しの終わりまで） |
| 5. 件数の一致 | 戻した後の件数（利用者・ロール・監査の種類ごと・`flyway_schema_history`）が手順 1 と一致 |
| 6. アプリの起動し直し | healthy。Flyway は「Current version of schema "public": 14」「up to date. No migration necessary.」、`Migrating schema` 0 件。ERROR 0 件 |
| 7. 失うもの・時間 | 失うものは複写の後の記録（今回は、手順 3 で足したログイン・ログアウトの監査）。戻しに要した時間は同じ DB に戻す 0 秒、完全に戻す 8 秒 |

## 3. 判定

H2 の配備のスモークテスト（S2〜S5）と、PostgreSQL の確かめ（P2・P4）は、すべて通った。

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-pipeline/deployment-strategy.md`（3節 S2〜S5・5節 P2・P4）
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-execution/deployment-log.md`・`health-check-report.md`
- `docs/internal-db.md`（PostgreSQL のバックアップと戻しの手順）、`backend/src/main/java/cherry/mastersmith/audit/domain/AuditEventType.java`（監査の種類）

## Assumptions & Open Questions

None.
