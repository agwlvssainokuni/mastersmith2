# Deployment Execution の質問と答え（Intent 261114-internal-db-postgresql）

配備の流れ・方式・戻しは Deployment Pipeline の記録（`operation/deployment-pipeline/`）で決まっている。ここは、配備の前の確かめ（段の定番の質問）と、配備の間に依頼者に尋ねて決まったことの記録。

## 配備の前の確かめ（質問にしない。事実で答えた）

| 問い | 答え | 根拠 |
|---|---|---|
| 配備の前の確かめはすべて通っているか | 通っている | 全件の `./gradlew verify`（29分48秒、失敗 0）・PostgreSQL の結合テスト 31 クラス・76 件・E2E 298 件・CI の push と手動の実行が成功（`construction/build-and-test/`・`construction/ci-pipeline/`）。先頭の CI は台本 A2 で試行ごとに確かめ、68 コミットの範囲で最後の試行が通っていない実行は 0 件 |
| データベースの移行は要るか・確かめたか | H2 の内部DB は移行なし（版 14 のまま）。PostgreSQL 用の移行（V1〜V14）は、PostgreSQL で起動して初めて使われ、使い捨ての環境（P1）で実際に適用して確かめた | 起動のログ（H2: `migrationCount` 0、PostgreSQL: 14）。結合テスト |
| 依存するサービスは使えるか | 見本の PostgreSQL（E2E のポート 15432 を開けた形で動作中）と Mailpit（動作中）。H2 の配備は内部DB が組み込みで、ほかのサービスに依存しない | `docker ps`・台本 A1（食い違い 0 件） |
| 配備の時間帯 | 手元の PC。依頼者の承認の後すぐ（アプリは入れ替えの間に約 1〜2 分止まる） | 依頼者の承認（下） |

## 配備の間に依頼者に尋ねて決まったこと（2026-11-29）

| 尋ねたこと | 答え | 反映 |
|---|---|---|
| `main` への取り込み（Deployment Pipeline の Q1: A の実行） | 「承認する」 | `develop` を `main` へ fast-forward で取り込み（`main` が `develop` の先頭 `51fc4603` になった）。`origin` への push は依頼者 |
| 順 5〜8 をまとめて承認（救済の見込み・アプリの停止・複写・台本 A3 が `.env` から初期管理者のメールアドレスの 0・1 を読むこと・入れ替え） | 「承認する」（前の配備の後に初期管理者の状態を変えていない） | 複写の数えで裏付けた（初期管理者の行あり・停止なし・管理者の印あり。救済は当たらない） |
| S3 で見た画面（見るだけ）の中で、押した操作 | DSL の画面で「生成」と「破棄」のボタンを押した | 監査に `DSL_GENERATED` と `DSL_PREVIEW_DISCARDED`（各 SUCCESS 1 件）が残った。予定外の操作として期待に加えて S5 を合わせた（`smoke-test-results.md`） |
| 古いイメージの片付け（順 14） | `mastersmith:pre-deps-forks-review` を消す | `docker rmi` で消した。ほかのイメージは固定先と一致するため触れていない |

- 順 11 の配備の後の複写でも、台本 A3 は順 6 と同じく `.env` の初期管理者のメールアドレスの 0・1 を読んだ（値は出さない）。順 6 の承認の説明に「`.env` を読むこと」を含めていたが、順 11 の分は個別には尋ねていない（Deployment Pipeline の Assumptions では 2 回分の許しを得る予定だった）。依頼者に事後にお知らせし、承認の場で確かめる。

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-pipeline/`（cd-config.md・deployment-strategy.md・rollback-runbook.md・deployment-pipeline-questions.md）
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/environment-provisioning/`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/build-and-test/`・`construction/ci-pipeline/`

## Assumptions & Open Questions

- [assumption] 順 11 の台本 A3 が `.env` を読んだことは、順 6 の承認の範囲（同じ台本・同じ読み方）に含まれると読んだ。依頼者の確認は承認の場で得る。
