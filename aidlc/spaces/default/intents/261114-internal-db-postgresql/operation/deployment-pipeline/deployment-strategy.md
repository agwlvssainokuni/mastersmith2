# 配備の方式とスモークテスト（deployment-strategy）

Intent 261114-internal-db-postgresql の配備の方式とスモークテストです。流れは `cd-config.md` の 3節にあります。依頼者の配備（H2）の方式は前の配備（Intent `261110-deps-forks-review`）と同じです。

前の配備との差は4つです。

- 起動の確かめ（S1）に、WAR の中の PostgreSQL の部品（`flyway-database-postgresql` 12.4.0）と PostgreSQL 用の移行（`db/migration-postgresql/` の V1〜V14）を足した。H2 の配備では PostgreSQL 用の移行は当たらない（Flyway の `Migrating schema` が 0 件・版 14 のまま）。
- 画面（`frontend/src`）が変わらないため、スモークテストの画面は、ログインと見るだけの画面を日本語で回る形に絞った（前の配備の英語への切り替えと日時の欄の確かめは、今回の差に当たらないため外した）。保存・作成・DSL の投入など監査に残る書き込みはしない。
- 内部DB の PostgreSQL の確かめ（起動確認 P1・スモークテスト P2・資源 P3・バックアップと戻しの練習 P4・片付け P5）を、使い捨ての別の compose プロジェクトで行う（5節。Q2: A・Q3: A）。
- アプリのコンテナは動いている（前の配備では止まっていた）。順 6 で止めて入れ替える。

## 1. 方式

- **1 台の置き換え**（recreate）。`docker compose up -d --build --no-deps app` でアプリだけを作り、イメージ ID の一致を `docker inspect` で確かめる（食い違えば `--force-recreate --no-deps app`）。ブルー・グリーンやカナリアは、PC 上の 1 台のコンテナでは意味がないため使わない。
- 環境の段（dev → staging → prod）は持たない。本番配備の承認者は依頼者。承認は、`main` の取り込み（順 1）と、アプリを止めて入れ替える順 6〜8 の前（`cd-config.md`）。
- H2 のスキーマ変更は無い。機能フラグは使わない。内部DB を PostgreSQL にするかどうかは、`.env` の `MASTERSMITH_DB_URL` と compose の profile `internal-db-postgres` で選ぶ設定で、この配備では選ばない。
- 配備の完了は、H2 の配備の healthy とスモークテスト（S1〜S5）のすべてが通ったとき。通るまで完了とはみなさない。

## 2. 起動の確かめ（H2）

| # | 確かめ | 行う人 | 通る条件 |
|---|---|---|---|
| S1 | healthy・移行なし・起動のログ・部品とファイル | AI | 下の5点がすべて通る |

S1 の5点:

1. **健全性**: `mastersmith-app-1` が healthy で、`/actuator/health` が 200（compose と同じ bash の `/dev/tcp` で待つ。イメージに curl が無いため。起動の直後の running を健全と判定しない）。メモリの上限 2 GiB・CPU 4。
2. **イメージ**: コンテナのイメージ ID が `mastersmith:local` の ID と一致し、戻し先 `mastersmith:pre-internal-db-postgresql`（`e4eb8ce7de01`）と違う。コンテナの中の WAR の SHA-256 が `cd-config.md` の順 2 と同じ。
3. **部品と移行のファイル**: コンテナの中の WAR の `WEB-INF/lib` に `flyway-database-postgresql-12.4.0` があり、`WEB-INF/classes/db/migration-postgresql/` に V1〜V14 がある。`WEB-INF/classes/db/migration/` は版 14 のまま（`unzip -Z1` の名前だけを見る）。
4. **移行**: 起動のログで Flyway の `Migrating schema` が 0 件で、版が 14 のまま（版と件数だけを見る）。接続先が H2 であり、PostgreSQL 用の移行が当たっていない。
5. **起動のログ**: JSON として読み、ロガーと項目の名前と件数だけを出す。
   - ERROR 0 件。
   - 救済の WARN 0 件。
   - WARN は前の版から出ているもの（Flyway の H2 の版の案内・Bean の後処理の案内）だけ。
   - 初期管理者の INFO にメールアドレスそのものが出ていない（キー `maskedEmail` の有無と、`.env` の値の件数で見る。値は表示しない）。

## 3. スモークテスト（H2。依頼者の配備）

AI が確かめられる項目を先に行い、依頼者には画面の見た目と、パスワードが要るログインだけを頼む（`project.md` の Deployment）。★は依頼者が行う項目です。

| # | 確かめ | 行う人 | 通る条件 |
|---|---|---|---|
| S2 | 未認証の要求とログ | AI | (1) `/` と `/favicon.svg`・`/favicon.ico` が 200。(2) 認証の要る API（`/api/me` など）が 401 の Problem Details（`code` が `AUTHENTICATION_REQUIRED`。項目の名前と形が前と同じ）。(3) 配る画面のファイル（`/assets/` の JavaScript）の名前が WAR の中と同じ。(4) この間のアプリのログに ERROR 0 件・5xx 0 件 |
| S3 | ★ログインと、見るだけの画面（Chrome） | 依頼者 | 開いているタブを読み込み直し、初期管理者でログインする（`LOGIN_SUCCEEDED` が監査に残ることを前もって伝える）。次の画面を開いて見るだけで、保存・作成・削除・投入・生成はしない: (a) ホーム、(b) DSL の状態の画面（適用中の DSL が出る）、(c) 業務データの一覧（例: `customers`）、(d) 役割の一覧、(e) 利用者の管理の一覧。表示の設定（言語など）を保存する操作は、「あれば更新・無ければ挿入」の経路（`savePreferences`）に当たるが、ブラウザに保存されるだけで監査に残らない。依頼者が日本語・英語の切り替えを行って文言が出る・戻ることを見てもよい（任意）。どの画面も文言の鍵がそのまま出ていない（`tables.search.…` のような表示が無い）こと |
| S4 | 画面の操作の間のログ | AI | S3 の時間の範囲のアプリのログで、ERROR 0 件、API の 5xx 0 件、`WARN` が前の版から出ているものだけ。ロガーと件数だけを出す |
| S5 | 監査と状態の確かめ | AI | 配備の後の複写（`cd-config.md` の順 11）を台本 A3（`--since <T0> --set basic,audit`）で数え、T0 の後の監査の種類と結果ごとの件数を 3.1 と照らす。スキーマの版 14、初期管理者・利用者・DSL の数が配備の前の数え（`cd-config.md` の 4.1）と同じ。流した後に `build/count-db-copy/` に `work-*` が残っていない |

### 3.1 監査の期待（`AuditEventType` で確かめた種類だけ）

`backend/src/main/java/cherry/mastersmith/audit/domain/AuditEventType.java` で確かめた。画面を開いて見るだけの操作（一覧・詳細・検索）と、表示の設定の切り替え（ブラウザに保存）は、どの種類にも当たらず監査に残らない。トークンの更新（`/api/auth/session/refresh`）も、この一覧に当たる種類が無く監査に残らない。

| 種類 | 結果 | 期待の件数 | どの操作 |
|---|---|---|---|
| `LOGIN_SUCCEEDED` | `SUCCESS` | 依頼者がログインした回数（1 の見込み） | S3 |
| `LOGGED_OUT` | `SUCCESS` | 依頼者がログアウトした回数（0 または 1） | S3 の後 |
| 上のほかの結果 `FAILURE`・`UNKNOWN` のすべて | — | 0 | 予定に無い |
| ほかのすべての種類（`DSL_*`・`BUSINESS_ROW_*`・`ACCESS_DENIED`・`INVITATION_*`・`INITIAL_ADMIN_CREATED`・`INITIAL_ADMIN_RESCUED`・`ROLE_*`・`WORK_ROLE_SWITCHED`・`GROUP_*`・`USER_*`・`REGISTRATION_*`・`PASSWORD_CHANGED`・`LOGIN_FAILED`・`LOGIN_FAILURES_RESET` など） | — | 0 | 予定に無い |

- 予定に無い操作をしたとき（パスワードの打ち間違い・作業ロールの切り替えなど）は、その場で依頼者に聞いて期待を合わせ、「済んだ」の答えの後も S5 で数えてから判定する（`project.md` の Deployment）。

## 4. 通らなかったとき（H2 の配備）

- S1 が通らない（healthy にならない・ERROR が出る・移行が当たる・WAR に PostgreSQL の部品や移行が無い）: 配備を止め、`rollback-runbook.md` の 2節で戻すかを依頼者に諮る。
- S2〜S4 で画面が崩れる・文言の鍵が出る・5xx が出る: 原因をログで確かめ、戻すかを依頼者に諮る。直すときは `develop` で直し、Build and Test に当たる検査を通してから配備し直す。
- S5 で期待に無い監査の行がある: 依頼者に操作を聞いて合わせる。合わなければ原因を調べてから判定する。

## 5. PostgreSQL の内部DB の確かめ（使い捨ての別の compose プロジェクト。Q2: A・Q3: A）

`cd-config.md` の順 12 で行う。動いている `mastersmith-app-1` と H2 のボリューム `mastersmith_mastersmith-data` には触れない。依頼者は何も操作しない。

### 5.1 準備（使い捨ての環境の作り方）

- プロジェクト名は `mastersmith-pgtrial`（`docker compose -p mastersmith-pgtrial`）。コンテナ・ネットワーク・ボリュームの名前がすべて `mastersmith-pgtrial` で始まり、`mastersmith` プロジェクトと重ならない。
- **資格情報の一時ファイル**（リポジトリの外の、AI の作業用の一時ディレクトリ。権限 600）に、使い捨ての値を乱数で作って書く（`openssl rand -hex 24` など。値は記録に書かない）。`--env-file` でこのファイルを渡す。依頼者の `.env` は読まない。
  - 内部DB 用の 3 つ（`MASTERSMITH_INTERNAL_DB_POSTGRES_USER`・`MASTERSMITH_INTERNAL_DB_POSTGRES_PASSWORD`・`MASTERSMITH_INTERNAL_DB_POSTGRES_DATABASE`）、アプリの接続の 3 つ（`MASTERSMITH_DB_URL=jdbc:postgresql://internal-db-postgres:5432/<データベース名>`・`MASTERSMITH_DB_USERNAME`・`MASTERSMITH_DB_PASSWORD`。上の 3 つと同じ値）。
  - アプリの起動に要る `MASTERSMITH_AUTH_SIGNING_KEY`（`openssl rand -base64 32`）と、使い捨ての初期管理者 `MASTERSMITH_AUTH_INITIAL_ADMIN_EMAIL`（`example.com` の予約ドメイン）・`MASTERSMITH_AUTH_INITIAL_ADMIN_PASSWORD`（12 文字以上の乱数）。
  - `MASTERSMITH_CONTAINER_MEMORY=1g`（使い捨てのアプリの上限。依頼者のアプリ 2g・見本の PostgreSQL・Mailpit と同時に動かすと colima の VM の 6GiB の近くになるため）。
- **上乗せのファイル**（リポジトリの外。`-f compose.yaml -f <上乗せ>` で渡す）で、次の 2 点を置き換える。
  - `app` の `ports` を `!override` で `127.0.0.1:<別の番号>:8080` に置き換える（既定の `127.0.0.1:8080` は依頼者のアプリが使っているため）。番号は `lsof` などで空いているものを選ぶ（15432 は見本の PostgreSQL が使用中）。
  - `app` の `env_file` を `!override` で、上の一時ファイルだけにする（`compose.yaml` の `env_file: .env`（`required: false`）が依頼者の `.env` を読み込んで、資格情報が混ざることを防ぐ）。
- 起動は `docker compose -p mastersmith-pgtrial --env-file <一時ファイル> -f compose.yaml -f <上乗せ> --profile internal-db-postgres up -d --no-build --no-deps app internal-db-postgres`（`--no-build`: イメージ `mastersmith:local` を作り直さず使う。`mastersmith-app-1` を触らない）。`docker compose config` で、`ports`・`env_file`・ボリュームの名前が意図どおりであることを、起動の前に確かめる。

### 5.2 確かめ

| # | 確かめ | 行う人 | 通る条件 |
|---|---|---|---|
| P1 | 起動確認 | AI | (1) `internal-db-postgres` が healthy（`pg_isready`。`mem_limit: 512m`）。(2) アプリ `mastersmith-pgtrial-app-1` が healthy で、`/actuator/health` が 200。接続先が PostgreSQL。(3) Flyway が V1〜V14 を適用し（`Migrating schema` の件数と、適用後の版が 14）、`flyway_schema_history` の件数が 14（`psql` で件数だけ）。(4) アプリの起動のログで ERROR 0 件。(5) 起動の出力に、資格情報を含まない接続先の URL（ホスト・番号・データベース名）が出る（既知の制約。Flyway の INFO と Hibernate の INFO の 2 か所）。利用者の名前・パスワードが出ていない（値の有無は、使い捨ての値の検索の件数 0 で見る）。(6) 初期管理者が作られ（監査 `INITIAL_ADMIN_CREATED` 1 件）、起動までの時間を控える（U1 の `INTERNAL_DB_PG_BASELINE startupToHealthMs`・`migrationMillis` と並べる。合否には使わない） |
| P2 | スモークテスト | AI | 使い捨ての初期管理者（Q3: A。依頼者の実際のパスワードではない）で、API で次を行う。(1) 未認証の `/`・`/favicon.svg` が 200、認証の要る API（`/api/me` など）が 401 の Problem Details（`AUTHENTICATION_REQUIRED`）。(2) `POST /api/auth/login` が 200 でアクセストークンとリフレッシュトークンの Cookie（Cookie は使い捨ての Cookie の保存先に置く）。(3) `POST /api/auth/session/refresh`（`Origin` に使い捨てのアプリの配信元 `http://127.0.0.1:<番号>` を付ける。付けないと 403 `ORIGIN_NOT_ALLOWED`）が 200。(4) 読むだけの API を数本（`/api/me`・DSL の状態・役割の一覧・利用者の一覧・業務データの一覧など。応答の状態コードと、応答の項目の名前の有無だけを見る）が 200。(5) `POST /api/auth/session/logout`（`Origin` 付き）が 204。(6) この間のアプリのログに ERROR 0 件・API の 5xx 0 件。監査の期待は 5.3 |
| P3 | 資源 | AI | `docker stats --no-stream` で、`internal-db-postgres` の実メモリが `mem_limit: 512m` の内であることを 1 回記録する（P2 の後。`U4-NFR2.6-ACTUAL`）。アプリの実メモリも 1 回記録する。U1 の `INTERNAL_DB_PG_BASELINE` と並べる。合否に使うのは 512m の内かどうかだけ（NFR2.6） |
| P4 | バックアップと戻しの練習 | AI | `docs/internal-db.md` の「PostgreSQL の内部DB のバックアップと戻し」の手順を使い捨てのプロジェクトで 1 回練習する（5.4）。戻した後に、利用者・ロール・監査の種類ごとの件数が複写の前と一致し、アプリを起動し直して Flyway の履歴（版 14 まで）が同じで healthy になる |
| P5 | 片付け | AI | 5.5 のとおり、使い捨てのコンテナ・ボリューム・上乗せのファイル・資格情報の一時ファイル・Cookie の保存先を消し、`mastersmith-*` の既存のものが残っていることを確かめる |

### 5.3 監査の期待（P2。使い捨ての環境）

`AuditEventType` で確かめた種類だけ。使い捨ての内部DB は空から始まる。

| 種類 | 結果 | 期待の件数 | どの操作 |
|---|---|---|---|
| `INITIAL_ADMIN_CREATED` | `SUCCESS` | 1 | 起動のとき（P1。操作した人は空・接続元は `system`） |
| `LOGIN_SUCCEEDED` | `SUCCESS` | P2 でログインした回数（1） | P2 (2) |
| `LOGGED_OUT` | `SUCCESS` | P2 でログアウトした回数（1） | P2 (5) |
| 上のほかのすべての種類・結果 | — | 0 | 予定に無い（トークンの更新・読むだけの API・未認証の要求は監査に残らない。ただし認証の要る API を未認証で呼ぶ 401 は `ACCESS_DENIED` に当たらない見込み。当たったら件数を実際の要求で確かめて記録する） |

### 5.4 バックアップと戻しの練習（P4）の手順

複写は `~/.mastersmith-backup/`（権限 700）に、権限 600 で置く。練習の後に消してよい使い捨て（記録に値を書かない）。プロジェクトとファイルの名前に `pgtrial` を含める。

1. 複写の前の件数（利用者・ロール・監査の種類ごと）を、`docs/internal-db.md` の `psql` の問い合わせで数えて控える。
2. アプリを止める（`docker compose -p mastersmith-pgtrial … stop app`）。`pg_dump -Fc` を `docker compose … exec -T internal-db-postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc'` で `~/.mastersmith-backup/mastersmith-pgtrial-<時刻>.dump`（`umask 077`）に取る。
3. **同じ DB に戻す練習**: 複写を取った後に、使い捨ての DB にだけ変更を 1 つ足す（例: アプリを起動して使い捨ての管理者でログインし、監査が 1 件増える。または `psql` で件数の目印を足す）。アプリを止め、`pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists < <複写>` で戻す。戻した後の件数が複写の前と一致する（足した変更が消える。`--clean --if-exists` は複写にある物だけを消して作り直すため、複写の後に増えた物は残りうる。その差を記録する）。
4. **完全に戻す練習**: `docker compose … rm -sf internal-db-postgres` と `docker volume rm mastersmith-pgtrial_mastersmith-internal-db-postgres` で、使い捨てのコンテナとボリュームを消して作り直し（空の PostgreSQL）、`--clean` なしで `pg_restore` する。アプリは止めたままにする。
5. 戻した後に `psql` で件数（利用者・ロール・監査の種類ごと）を数え、手順 1 と一致することを確かめる。
6. アプリを起動し直して healthy を確かめる。Flyway の履歴が版 14 まで同じ（`flyway_schema_history` の件数 14・適用済みで新しい移行が当たらない。ログの `Migrating schema` が 0 件）ことを確かめる。ERROR 0 件。
7. 失うもの（複写の後の記録）と、戻しに要した時間を記録する。

### 5.5 片付け（P5）

- `docker compose -p mastersmith-pgtrial … down -v`（コンテナ・ネットワーク・ボリュームを消す。プロジェクト名を必ず付ける。付けないと `mastersmith` プロジェクトを消す）。
- 上乗せのファイル・資格情報の一時ファイル・Cookie の保存先を消す。`~/.mastersmith-backup/` の使い捨ての複写（`mastersmith-pgtrial-*.dump`）は消してよい（依頼者の H2 の複写 `…-pre-internal-db-postgresql.tgz` は消さない）。
- `docker ps -a --filter name=mastersmith`・`docker volume ls --filter name=mastersmith` で、`mastersmith-pgtrial` のものが 0 件で、既存の `mastersmith-app-1`・`mastersmith-targetdb-postgres-1`・Mailpit・ボリューム `mastersmith_mastersmith-data` が残っていることを確かめる。

## 6. PostgreSQL の確かめが通らなかったとき

- 依頼者の配備（H2）の完了には影響しない。原因をログで確かめ（値を出さず、ロガーと件数だけ）、直すものがアプリのコードなら `develop` で直す。配備の記録に差と、未確認のまま残る前提（`U4-NFR2.6-ACTUAL`・`TC-DEPLOY-PG`）を書き、依頼者に諮る（`project.md` の Corrections）。
- 使い捨ての環境は、通らなくても P5 で必ず片付ける。

## Sources

- 前の手順: `aidlc/spaces/default/intents/261110-deps-forks-review/operation/deployment-pipeline/deployment-strategy.md`
- 流れ: `cd-config.md`（3節・4節）、質問と答え: `deployment-pipeline-questions.md`（Q1〜Q3）
- この Intent: `construction/u4-local-runtime-docs/infrastructure-design/`（`infrastructure-specification.md`・`monitoring-design.md`）、`construction/u4-local-runtime-docs/nfr-design/security-design.md`（DD-8）、`construction/build-and-test/build-and-test-summary.md`（引き継ぎ）（いずれも `aidlc/spaces/default/intents/261114-internal-db-postgresql/` の下）
- リポジトリ: `compose.yaml`（`app`・`internal-db-postgres`）、`.env.example`、`docs/internal-db.md`（「内部DB を PostgreSQL にする」「PostgreSQL の内部DB のバックアップと戻し」）、`backend/src/main/java/cherry/mastersmith/audit/domain/AuditEventType.java`、`backend/src/main/java/cherry/mastersmith/auth/web/AuthController.java`・`OriginVerifier.java`、`scripts/count-db-copy.mjs`
- 決まり: `aidlc/spaces/default/memory/team.md`（Deployment）、`project.md`（Deployment のスモークテストの分担と監査の期待の決まり・Corrections）

## Assumptions & Open Questions

- [assumption] 配備したアプリで適用中の DSL に `customers` が載り、業務データの一覧が開ける（前の配備のスモークテストで開けた）。載らなければ S3 の (c) を省き、差を Deployment Execution の記録に書く。
- [assumption] 役割・利用者の管理の画面は、初期管理者で開ける（管理の権限を持つ）。
- [assumption] 使い捨ての環境のアプリで、`http://127.0.0.1:<番号>` の `Origin` が `ProblemBaseUrlResolver` の配信元と一致する（リバースプロキシの設定を置かない既定）。一致しなければ `Origin` を実際の配信元に合わせ、差を記録する。
- [assumption] Cookie に `Secure` が付き、`http` の使い捨ての環境で `curl` の Cookie の保存先が使えない場合は、更新の確かめ（P2 (3)）を、`Cookie` ヘッダーを手で付けて行う（値は記録に書かない）。
- [assumption] 認証の要る API を未認証で呼ぶ 401 は監査に残らない（`ACCESS_DENIED` は管理者のみの API へのアクセスの拒否）。P2 の後に監査の件数を実際に数えて確かめる。
- [assumption] 上乗せのファイルの `!override` は、手元の `docker compose` の版（v2.24 以上）で使える。使えないときは、`ports` と `env_file` を置き換える別の形（一時の compose ファイルを `-f` で渡す）に変え、差を記録する。
