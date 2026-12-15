# CI Pipeline の質問（Intent 261114-internal-db-postgresql）

この Intent で CI の仕組み（`.github/workflows/ci.yml`）は既に実装されていて、この段は「既にあるものの記録」として書く（`project.md` の Deployment）。段の定番の質問は、すべて前の決まりで答えが決まっているため、質問にしない。

## 決まっていること（質問にしない）

| 問い | 答え | 出どころ |
|---|---|---|
| 使う CI の道具 | GitHub Actions（`.github/workflows/ci.yml`） | `team.md` の Deployment |
| 枝の戦略 | 日々の統合先は `develop`。`main` はリリース版。プルリクエストは使わず、統合の前にローカルで 1 コマンドの検査を通す。CI は統合の後の再確認（`develop` へのプッシュで動く） | `team.md` の Way of Working |
| 統合の前の関門 | ローカルの `./gradlew verifyQuick`（全件の `./gradlew verify` は Build and Test・リリースの前・Dependabot の取り込みの前）。CI は `./gradlew verify` | `team.md` の Way of Working・`project.md` の Mandated |
| 成果物の置き場 | GitHub Actions の成果物（WAR を 30 日、カバレッジの HTML を 14 日）。コンテナのレジストリ・CodeArtifact・S3 は使わない（配備先が決まるまで） | `team.md` の Deployment |
| この Intent で足すもの | 手動の実行の入力 `internal_db_postgres`（U1 が足した。`:backend:internalDbPostgresTest` を流す）。ほかの変更なし | U1 の `cicd-pipeline.md` |

## 質問

なし。この段で依頼者の判断を要する点は、承認の場の「確かめたい点」（`quality-gates.md`）に書く。
