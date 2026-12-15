# 環境の確かめの報告（validation report） — Intent 261114-internal-db-postgresql

読み取りだけで確かめた結果です（2026-11-28）。この段では何も作らず・起動せず・変えていません（環境を作るのは Deployment Execution）。

**判定: 合格** — 設計の値（`docs/deployment.md` の colima の VM が CPU 4・メモリ 6GiB、`compose.yaml` の資源の上限、ポート、イメージ、秘密情報の置き場）を満たせない点は無い。

## 確かめの表

| # | 確かめ | 結果 | 根拠 |
|---|---|---|---|
| E1 | colima の VM が設計の大きさ（CPU 4・メモリ 6GiB）を満たす | 合格 | `colima list`: default が Running、CPU 4・メモリ 6GiB・ディスク 100GiB |
| E2 | 同時に動かす環境の資源の上限の合計が VM の内に収まる | 合格 | 動いているもの約 2.8GiB＋使い捨ての確かめ約 1.5GiB＝約 4.3GiB（6GiB の内）。監視・負荷の試験は同時に起動しない |
| E3 | 使い捨ての確かめが使うポートが空いている | 合格 | 18080 は未使用（8080・15432 は既存のものが使用中で、上乗せで別の番号を使うため重ならない）。内部DB 用の PostgreSQL はポートを開けない |
| E4 | `compose.yaml` の内部DB 用のサービスの設定が設計どおり | 合格 | U4 のコード生成で `docker compose config`（profile あり・なし）の突き合わせを済ませた（`construction/u4-local-runtime-docs/code-generation/code-summary.md`）。`ports` なし・`mem_limit: 512m`・別のボリューム・資格情報は `.env` の変数 |
| E5 | 使うイメージが手元にあり、固定先と一致する | 合格 | `postgres:18.6` のダイジェスト `sha256:e3d24f69…`が手元にあり、`compose.yaml` の `targetdb-postgres` と `internal-db-postgres` の記述と一致 |
| E6 | ディスクの余裕 | 合格 | PC の空き約 28GiB。Docker のイメージ・ボリューム・キャッシュの使用量は約 12GB（回収の見込み約 5GB）。複写は約 1MB |
| E7 | 秘密情報の置き場と渡し方 | 合格 | 実際の資格情報は `.env`（Git 管理外）。使い捨ての確かめは乱数の一時ファイル（リポジトリの外・権限 600）で渡し、後で消す。`.env.example` に値は無い |
| E8 | 環境間の接続・クラウドの設定 | 該当なし | 1 台の PC の compose のネットワークだけ |
| E9 | 既存の環境に触れない形になっているか | 合格（手順の設計） | 使い捨ての確かめは別のプロジェクト名・別のボリューム・別のポートで、依頼者の `mastersmith-app-1` と H2 のボリュームに触れない（Deployment Pipeline の Q2: A） |

## 残る確かめ（Deployment Execution で行う）

| 項目 | 確かめ方 |
|---|---|
| 使い捨てのアプリの `Origin`・`Secure` Cookie が http の手元で使えること、未認証の 401 の形、`docker compose` の `!override` が使えること | P2 の実行で確かめ、差があれば記録する（Deployment Pipeline の Assumptions） |
| 内部DB 用のコンテナの実メモリが 512m の内 | P3（`docker stats --no-stream`） |
| 確かめの後に、使い捨てのコンテナ・ボリューム・一時ファイルが残っていない | P5（後片付けの確認） |

## Sources

- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/environment-provisioning/environment-inventory.md`・`environment-provisioning-questions.md`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/operation/deployment-pipeline/deployment-strategy.md`
- `aidlc/spaces/default/intents/261114-internal-db-postgresql/construction/u4-local-runtime-docs/code-generation/code-summary.md`

## Assumptions & Open Questions

None.
