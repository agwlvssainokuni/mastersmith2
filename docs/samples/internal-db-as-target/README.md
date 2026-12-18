# 内部DB を対象DB にする見本

手元の配備で、アプリ自身の内部DB（PostgreSQL）の表を、業務データの画面で見る・直すための設定の見本です。管理用の手元の環境だけを想定しています。利用者の業務データの DB を対象DB にする普段の使い方（`docs/target-db.md`）とは別の形です。

| ファイル | 中身 |
|---|---|
| `dsl.yaml` | DSL。「スキーマを読み込む」で作った既定の DSL に、表示名（日本語・英語）・メニューの階層・アイコンを足したもの |
| `roles.yaml` | ロール「内部DB の管理」と権限（「権限の受け渡し」で読み込む） |
| `accounts.sql` | 対象DB の読み取りと書き込みのアカウントを作る SQL（DB の上の権限を `roles.yaml` と同じ範囲に絞る） |

見本は内部DB の移行（Flyway）の版 14 の表に合わせてあります。

## 前提

- 内部DB を PostgreSQL にしていること（`docs/internal-db.md` の「内部DB を PostgreSQL にする」）。H2 の内部DB は対象DB にできません。
- compose のコマンドには `--profile internal-db-postgres` を付けます。見本の対象DB（`targetdb-postgres`）は使いません。

## 手順

1. `.env` の対象DB の項目を、内部DB に向けます（`docs/configuration.md`）。値はコミットしません。

   | 変数 | 値 |
   |---|---|
   | `MASTERSMITH_TARGET_DB_TYPE` | `postgresql` |
   | `MASTERSMITH_TARGET_DB_HOST` | `internal-db-postgres` |
   | `MASTERSMITH_TARGET_DB_PORT` | `5432` |
   | `MASTERSMITH_TARGET_DB_DATABASE` | 内部DB のデータベース名（`MASTERSMITH_INTERNAL_DB_POSTGRES_DATABASE` と同じ） |
   | `MASTERSMITH_TARGET_DB_SCHEMA` | `public` |
   | `MASTERSMITH_TARGET_DB_USERNAME`・`MASTERSMITH_TARGET_DB_PASSWORD` | 読み取りのアカウント（内部DB の所有者とは別の名前。パスワードは乱数を勧めます） |
   | `MASTERSMITH_TARGET_DB_WRITE_USERNAME`・`MASTERSMITH_TARGET_DB_WRITE_PASSWORD` | 書き込みのアカウント。書き込みを使わないときは2行とも書きません（書き込みの API は 409 `BUSINESS_WRITE_NOT_CONFIGURED`） |

2. アプリを作り直します: `docker compose --profile internal-db-postgres up -d --wait`
3. アカウントを作ります。名前とパスワードはアプリのコンテナの環境から psql の変数へ渡し、画面に出しません。移行で表を足した後も、同じコマンドで流し直します。

   ```bash
   { docker compose --profile internal-db-postgres exec -T app sh -c \
       'printf "%s\n%s\n%s\n%s\n" "$MASTERSMITH_TARGET_DB_USERNAME" "$MASTERSMITH_TARGET_DB_PASSWORD" "$MASTERSMITH_TARGET_DB_WRITE_USERNAME" "$MASTERSMITH_TARGET_DB_WRITE_PASSWORD"'
     cat docs/samples/internal-db-as-target/accounts.sql; } \
     | docker compose --profile internal-db-postgres exec -T internal-db-postgres sh -c \
       'read -r r; read -r rp; read -r w; read -r wp; set -- -v reader="$r" -v reader_password="$rp"
        if [ -n "$w" ]; then set -- "$@" -v writer="$w" -v writer_password="$wp"; fi
        psql -q "$@" --username "$POSTGRES_USER" --dbname "$POSTGRES_DB"'
   ```

4. 管理者でログインし、DSL の管理画面の「投入」で `dsl.yaml` を送り、プレビューのメニューの木を確かめて「適用する」を押します。
5. 「権限の受け渡し」で `roles.yaml` を選び、「確かめる」「適用する」の順に押します（ロール「内部DB の管理」ができます）。
6. 「ロール」で「内部DB の管理」を開き、「割り当て」で使う人（またはグループ）を足します。画面を読み込み直すと、サイドバーの「業務」にメニューが出ます。

## 守り方の分担

内部DB には、パスワードやトークンのハッシュ値・監査の記録・管理者の印があります。次の2段で守ります。

| 守るもの | アプリの権限（`roles.yaml`） | DB の権限（`accounts.sql`） |
|---|---|---|
| ハッシュ値（`users.password_hash`・`invitations.token_hash`・`refresh_tokens.token_hash`） | `NONE`。業務データの API の応答に含めない。DSL でも一覧・詳細・検索に出さない | 読み取りのアカウントは DB の上では読める（応答から外すのはアプリの権限） |
| 監査・移行の履歴・DSL の表 | `READ`（作成・削除なし） | 書き込みのアカウントは `SELECT` だけ |
| 利用者の行・管理者の印・利用停止 | `users` は作成・削除なし、`admin_flag`・`suspended` は `READ` | 書き込みのアカウントは `users` の行の追加・削除、`admin_flag`・`suspended`・`password_hash` の更新ができない |
| そのほかの表（ロール・グループ・招待など） | `FULL` | 行の操作（`INSERT`・`UPDATE`・`DELETE`）。DDL・`TRUNCATE` は無い |

- 業務データの画面での書き換えは、管理の画面（利用者・ロール・グループ）の守り（重なりの確かめ・最後の管理者の守り・管理の操作ごとの監査）を通りません。監査には業務データの書き込みとして残ります。
- 業務データの API の認可は、作業ロールの権限で決まります。`roles.yaml` のロールを持つ人だけが見られるよう、割り当てを絞ってください。

## 移行（Flyway）で表やカラムが変わったとき

1. DSL の管理画面で「スキーマを読み込む」を押し、プレビューをダウンロードします。
2. 今の `dsl.yaml` を手本に、表示名・メニュー・アイコンと、ハッシュ値のカラムの隠し方を足して、`dsl.yaml` を置き換えます。
3. 足した表の権限を `roles.yaml` と `accounts.sql` に足し、上の手順 3 で流し直します。

見本が内部DB の表と合っていること（表の一覧）と、アプリの検証を通ることは、`backend/src/test/java/cherry/mastersmith/InternalDbAsTargetSampleTest.java` で確かめます。カラムの増減までは見ないため、移行でカラムが変わったときも上の手順で作り直します。
