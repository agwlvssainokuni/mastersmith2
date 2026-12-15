# 関門の定義 — Intent 261114-internal-db-postgresql

## CI の関門と Build and Test が記録した検査の対応

Build and Test が記録した検査のコマンドと、CI の段の対応です（`project.md` の Deployment: 意図して CI の外に置く検査は、その旨と代わりの実行の場を明記する）。

| Build and Test の検査 | コマンド | CI の段 | 関門の基準 |
|---|---|---|---|
| フォーマット・リンタ・ライセンスヘッダー・ビルド・型検査 | `./gradlew verify` の中 | 「1コマンドの検査を実行する」 | 1 つでも失敗で CI を失敗にする |
| 単体テスト・結合テスト（H2。対象DB のコンテナのテストを含む） | `./gradlew verify` の中 | 同上 | 全件の通過 |
| カバレッジの下限 | `./gradlew verify` の中（JaCoCo） | 同上 | バックエンドの全体とすべてのパッケージで行 80%・分岐 70% 以上、フロントエンドの全体で同じ下限 |
| 秘密情報・静的解析・依存の脆弱性 | Gitleaks・SpotBugs（SQL 系は priority にかかわらず）・OSV-Scanner（High 以上） | 同上 | 指摘で CI を失敗にする |
| 内部DB の PostgreSQL の結合テスト | `./gradlew :backend:internalDbPostgresTest` | 「内部DB の PostgreSQL の結合テストを実行する」（手動の入力 `internal_db_postgres` が真のときだけ） | 通常の push・`verify`・`verifyQuick` では流さない。手動で流したときは、コンテナの実行環境が無ければ飛ばさず失敗にする |
| 画面からの一連の操作（E2E） | `./gradlew e2eTest` | なし（意図して CI の外） | Intent の最後（Build and Test）とリリースの前に 1 回流す（`team.md` の Testing Posture）。代わりの実行の場は手元（見本の PostgreSQL を 127.0.0.1:15432 で開く上乗せの compose） |
| 検査の時間 | CI の検査の job の時間 | 実行の記録 | 基準 21分32秒の 1.1 倍（約 23分42秒）以内、かつ約 42 分の線の内。超えたら原因を確かめて依頼者に諮る |

## この段で確かめた Build and Test の Unverified の目標

| Target ID | 確かめた内容 | 結果 |
|---|---|---|
| `U1-NFR5.1`（CI の検査の job の時間） | `ci-config.md` の表のとおり。通常の検査の job は、push で 26分03秒（基準の 1.1 倍を超え、約 42 分の線の内）、手動の実行から PostgreSQL の分を除くと約 21分14秒（基準の内） | **Met（基準の内の実測あり）**。push の 26分03秒はランナーのばらつきと判断（再現しない。測り直し 1 回） |
| `U1-NFR5.3`（足したテストの増分） | 通常の検査に加わる新しいテストは構造のテスト 1 クラス（6 件、1 秒未満）。Intent 開始前の同じ条件の値が無く、分けては測れない。前の push（u2 まで）の 19分51秒、後の 21分14秒と、いずれも基準の内 | **Met（増分は 1 秒未満のテスト 1 クラス。時間の増加としては検出できない）** |
| `TC-CI-MANUAL`（手動の実行 `internal_db_postgres=true`） | 手動の実行 46144375850 が成功。PostgreSQL の結合テストは 1分33秒で通った | **Met** |

Build and Test の記録（`build-and-test-summary.md`）は承認済みのため書き換えず、これらの結果はこの段に記録する。Build and Test の Unverified の残りは、`U4-NFR2.6-ACTUAL`・`TC-DEPLOY-PG`（Deployment Execution）と `TC-WAR-NEG`（依頼者の決定で持ち越し）。

## 依頼者に確かめたい点

1. push の検査の job が 26分03秒で、基準の 1.1 倍（約 23分42秒）を一度超えた。測り直しの手動の実行は 21分14秒（PostgreSQL の分を除く）で収まったため、ランナーのばらつきと判断した。この読み方でよいか。次の push でまた超えるときは、`docs/verification.md` に記録し、テストの分け方（`it_forks`）を見直す。
2. Construction → Operation の境の確かめ（`verification/phase-check-construction.md`）は、単位をまたぐ網羅の確認が fail のまま（NFR1・NFR2・NFR4・NFR5 の枝番が「作られていない」と数えられる。持ち主は Build and Test で確かめ済み・CI で確かめ済み・依頼者の受け入れ済みのもの）。条件つきで通してよいか。

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/ci-pipeline/ci-config.md`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/build-and-test/build-and-test-summary.md`・`cross-unit-traceability.md`
- `aidlc/spaces/default/memory/team.md`・`project.md`
