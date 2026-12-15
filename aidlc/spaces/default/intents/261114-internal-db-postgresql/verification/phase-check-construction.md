# 検証: Construction → Operation の網羅の確かめ（Intent 261114-internal-db-postgresql）

**判定: 条件つきの合格（PASS WITH CONDITIONS）** — 4 つの単位（u1・u2・u3・u4）はすべて作られて承認され、コードの失敗・未解決の審査の指摘（Critical・Major）は 0 件。単位をまたぐ網羅の確認は `fail`（`pass: false`）のままで、残る 4 件（NFR1・NFR2・NFR4・NFR5）は、実装が作られていないことではなく、対象がファイルを持たない枝番（測りの記録・依頼者の受け入れ・CI の時間）が `not_built` と数えられているため。条件と持ち主を下に書く。依頼者が、この条件つきで次の段（Operation）へ進めてよいかを承認の場で決める。

## 読んだもの

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/build-and-test/cross-unit-traceability.md`（`aidlc engine sensor-traceability --stage build-and-test` の出力。2026-11-28）
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/build-and-test/build-and-test-summary.md`・`test-results.md`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/ci-pipeline/ci-config.md`・`quality-gates.md`
- 4 つの単位の `code-generation/code-summary.md`・`traceability.json`・`reviews/review-01.md`

## 確かめた内容

| 確かめ | 結果 |
|---|---|
| すべての単位が作られ、テストされたか | u1・u2・u3・u4 の承認の場を通過。全件の `./gradlew verify`（29分48秒）・内部DB の PostgreSQL の結合テスト 31 クラス・76 件・E2E 298 件がすべて通過 |
| コード生成の表に未解決の指摘が無いか | 各単位の審査は READY。Critical・Major の指摘は、u2（行き詰まり）の 1 件が u3 で見つかり、U2 の小さな直し（40P01）として解決済み。Minor は承認の場へ持ち越した上で、u4 の 2 件は直し、残りは記録に書いてある |
| 単位をまたぐ FR・NFR の網羅の確認 | FR のすべてと NFR3・NFR6・NFR7・NFR8・NFR9 は満たされた。NFR1・NFR2・NFR4・NFR5 の 4 件が `not_built`（下の条件） |
| CI の関門が Build and Test のコマンドを実行しているか | `quality-gates.md` の対応表のとおり。意図して CI の外に置く E2E の代わりの実行の場も明記した |

## 条件（残っている項目と持ち主）

| 要件 | `not_built` の枝番 | 状態 | 持ち主 |
|---|---|---|---|
| NFR1 | u2 NFR1.4 | PostgreSQL のときの書き込みの所要時間は測らない（Build and Test で確かめた記録） | build-and-test（確かめ済み） |
| NFR2 | u3 NFR2.1 | 起動のログに資格情報を含まない接続先の URL が出る。依頼者の決定（2026-11-28）で既知の制約として受け入れ済み | 依頼者の受け入れ済み |
| NFR4 | u2 NFR4.9 | 既存の監査の結合テストが通ることで確かめた | build-and-test（確かめ済み） |
| NFR5 | u1 NFR5.1・5.3・5.4、u2 NFR5.1〜5.3、u3 NFR5.1 | CI の時間・足したテストの増分は、この段で実測した（`ci-config.md`）。基準の内（push の 1 回が基準の 1.1 倍を超え、測り直しで収まったことを記録） | ci-pipeline（確かめ済み） |

Operation の段で確かめる項目（Deployment Execution の持ち物）: `U4-NFR2.6-ACTUAL`（内部DB 用のコンテナの実メモリが 512m の内）、`TC-DEPLOY-PG`（アプリを PostgreSQL の内部DB に接続した起動確認・スモークテスト・バックアップと戻しの練習）。持ち越し（依頼者の決定）: `TC-WAR-NEG`。

## 判断

判定は条件つきで合格。単位の `traceability.json`（承認済み）の書き換えは行わず、`cross-unit-traceability.md` の fail の読み方（上の表）を、この確かめの根拠とする。依頼者が次の段へ進めてよいと承認したときだけ、Construction → Operation に進む。
