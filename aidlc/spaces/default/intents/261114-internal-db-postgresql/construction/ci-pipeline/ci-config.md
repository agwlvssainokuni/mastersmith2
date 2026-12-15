# CI の構成 — Intent 261114-internal-db-postgresql

この段は新しい CI の設計ではなく、既に動いている CI（`.github/workflows/ci.yml`）の記録です。この Intent で CI の流れに足したものは、手動の実行の入力 `internal_db_postgres` と、その入力があるときだけ動く 1 つの手順（U1 の変更）だけで、`.github/dependabot.yml` はコメントの固定先の一覧に 1 行足しました（U4）。

## きっかけと段の並び

| きっかけ | 動き |
|---|---|
| `develop` へのプッシュ | 検査の job `./gradlew verify` が動く（`IT_FORKS_DEFAULT`＝3 で結合テストを 3 つの JVM に分ける） |
| タグ `v*` | 同じ検査の後、`release` の job が WAR を添付する（配備先が決まるまで `main` にタグを付けない決まり） |
| 手動の実行（`workflow_dispatch`） | 入力 `it_forks`（1〜8）、入力 `internal_db_postgres`（真偽。既定は偽） |

検査の job の段（`timeout-minutes: 60`）: 取得（サブモジュールを固定先のコミットで・全履歴）→ JDK 25（Temurin）→ Node.js 26 → Gradle → Gitleaks と OSV-Scanner（版と SHA-256 を固定）→ `./gradlew verify -PitForks=<N>`（フォーマット・リンタ・ライセンスヘッダー・ビルド・単体テスト・結合テスト・カバレッジの下限・秘密情報・静的解析・依存の脆弱性）→ WAR の保存 → **（手動で `internal_db_postgres` が真のときだけ）`./gradlew :backend:internalDbPostgresTest`** → 規模・件数・カバレッジの要約・カバレッジの HTML の保存（報告だけで、失敗にしない）。使う Actions はコミットのハッシュで固定し、秘密情報は使わない。

## この Intent の CI の実測（検査の job の開始から終了）

基準は、この Intent の前の CI の検査の job の時間 21分32秒（`docs/verification.md` の中央値、`it_forks` 3）の 1.1 倍＝約 23分42秒。`team.md` の線は約 42 分。時間は、run の全体ではなく検査の job で測り、再実行の有無を確かめた（`gh run view --json attempt,jobs`）。

| 実行 | コミット | 検査の job | 「1 コマンドの検査」の手順 | 再実行 | 結果 |
|---|---|---|---|---|---|
| push（u2 まで） | 04a61517 | 19分51秒 | 18分56秒 | なし（attempt 1） | 成功 |
| push（u3・u4・Build and Test の記録まで。16 コミット） | 2cc11275 | 26分03秒 | 25分00秒 | なし（attempt 1） | 成功 |
| 手動（`internal_db_postgres=true`、確かめの 2 回目） | 2cc11275 | 22分47秒（うち PostgreSQL の結合テスト 1分33秒） | 20分24秒 | なし（attempt 1） | 成功 |

- 手動の実行から PostgreSQL の結合テストの分を除いた通常の検査の job の時間は約 21分14秒で、基準の 1.1 倍（約 23分42秒）の内、かつ約 42 分の線の内。基準 21分32秒と同じ水準だった。
- push の 26分03秒は、基準の 1.1 倍を超えたが、同じコミットの次の実測（手動の実行）で 21分14秒に収まったことと、19分51秒の前の実測があること、増えた手順が「1 コマンドの検査」だけで、足したテストは構造のテスト 1 クラス（6 件、1 秒未満）と単体テストの 1 行にとどまることから、ランナーのばらつきと判断する（`team.md` の「手元で再現しないものは、再現の試みに先に時間の上限を決め、見立てと試みの範囲を記録したうえで CI の再実行で通れば進めてよい」に沿った扱い。測り直しは 1 回で、同じ問題の再発ではない）。コードの変更で時間が増えたとは見ていない。
- 内部DB の PostgreSQL の結合テストの手動の実行は、CI で成功した（飛ばさずに実行。`INTERNAL_DB_PG_*` の行は実行のログ）。

## 成果物

- WAR: `mastersmith-<コミットのハッシュ>`（30 日）。
- カバレッジの HTML: `coverage-html-<コミットのハッシュ>`（14 日）。
- 実行の要約: `scripts/ci-summary.mjs` が規模・件数・カバレッジを書く。

## 固定先と依存

- この Intent で依存・Actions・コンテナのイメージを CI に足していない。内部DB 用の `postgres`（compose の `internal-db-postgres`）は、`.github/dependabot.yml` の docker-compose の項が見る固定先で、`targetdb-postgres` と `TargetDbImages` と同じ版・ダイジェストに一緒に上げる（コメントに書いた）。

## Sources

- `.github/workflows/ci.yml`・`.github/dependabot.yml`・`docs/verification.md`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/build-and-test/build-and-test-summary.md`・`test-results.md`
- 各単位の `code-summary.md`: `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/u1-internal-db-platform/code-generation/code-summary.md`（手動の入力 `internal_db_postgres` と手順を足した変更）・`u2-portable-sql/code-generation/code-summary.md`・`u3-postgres-behaviour-tests/code-generation/code-summary.md`（PostgreSQL の結合テストの時間の表）・`u4-local-runtime-docs/code-generation/code-summary.md`（`dependabot.yml` のコメントの変更）
- `aidlc/spaces/default/memory/team.md`（Way of Working・Deployment・Testing Posture）・`project.md`（Deployment）
- GitHub Actions の run 46083425595・46136704335・46144375850（`gh run view`）
