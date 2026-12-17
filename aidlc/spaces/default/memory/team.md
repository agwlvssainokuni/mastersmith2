# Team-Level Rules

> This team's affirmed practices and corrections. Loaded after `org.md` as
> strict-additive guidance; contradictions with broader policy are rejected.
> Populated by the practices-discovery affirmation gate. Edit at the gate,
> not directly.

## Way of Working

- **Integration branch**: develop
- 私たちは依頼者1名とAIで開発する。レビューと承認は依頼者が行う。
- 日々の統合先は `develop` とする。Construction の Bolt ごとの作業は、同じ作業フォルダの中で `develop` から作る短命のブランチ（`feature/<intent>-<bolt>`・`fix/<intent>` など）で行い、`develop` へ戻す（worktree は使わない）。統合を終えたブランチは、統合の後に消す。
- `main` はリリース版の置き場とする。リリースのときに、依頼者の承認を得て `develop` から `main` へ **fast-forward** で取り込む。長期間生きる機能ブランチやリリースブランチは作らない。
- Bolt の作業ブランチは `develop` へ **squash マージ** で戻す。原則として 1 Bolt が `develop` の1コミットになる。ただし、複数の単位を持つ Bolt では、コード生成の計画の承認で単位ごとの squash（1単位が1コミット）を選んでよい。細かいコミット履歴は作業ブランチと監査ログに残る。統合コミットのメッセージは日本語で、Bolt（または単位）の内容が分かる件名にする。
- 文書・記録・コメントだけを変える小さな変更（コードの振る舞い・設定・テストを変えないもの）は、作業ブランチを作らずに `develop` へ直接コミットしてよい。その場合も、コミットの前に `./gradlew verifyQuick` を流す（依頼者の決定で緩めた）。
- サブモジュール（`vendor/make-you-chic-ui`・`vendor/java-mustache-processor`）の固定先の更新は、ほかの変更と混ぜず、固定先の更新だけの統合のコミットにする（squash で統合してよい。固定先の更新を含む複数のコミットを残したいときは fast-forward で統合してもよい）。どちらの形でも、統合の前に下の1コマンドの検査を通す（依頼者の決定で緩めた）。
- サブモジュールの固定先を上げる前に、新しいコミットが上流の `main` から辿れること（宙に浮いたコミットでないこと）と、`vendor/make-you-chic-ui/package-lock.json` の前後の差（増えた・変わったパッケージと、`hasInstallScript` の付いた項目が増えていないか）を読み取りで確かめ、固定先の前後のコミットハッシュと同じ記録に書く。`hasInstallScript` の付いた項目が増えたときは、取り込む前に依頼者に諮る（vendor の `npm ci` は `ignore-scripts` の守りの外で動くため）。
- make-you-chic-ui に無い部品（入れ子のサイドバーなど）が要るときは、設計の段で足りない点を一覧にし、make-you-chic-ui のリポジトリ側への追加を先に依頼する。取り込みは、その部品を使う Bolt の前に、上の固定先の更新だけの統合で行う。依頼が間に合わないときに frontend の側で自前で作る形へ切り替えるかは、その時点で依頼者に諮る。
- make-you-chic-ui への依頼は、依頼ごとに文面を Intent の記録（`<record>/make-you-chic-ui-request-<n>.md`）に置く。業務データの一覧・詳細のように表や入力の部品を多く使う画面では、足りない点（表の並べ替え・ページ送りの英語の文言・行の操作・Topbar の利用者のメニューの名前など）を画面イメージの段（Refined Mockups）で一覧にし、機能設計の承認の前に依頼を出す。上流の対応は、報告ではなく上流のソース（読み取りだけの `git show` など）で確かめてから固定先を上げる。
- プルリクエストは使わない。統合の前に、ローカルで **1コマンド** の検査を実行し、すべて通ってから統合する。これが統合前の関門であり、同じ検査をプッシュ前に自動実行するフック（pre-push）を置いてもよい。1コマンドの検査は、次の2つの入口を使い分ける。
  - 全件の `./gradlew verify`: CI と同じ検査（フォーマット・リンタ・ライセンスヘッダー・ビルド・全テスト・カバレッジ下限・秘密情報の検出・静的解析・依存関係の脆弱性検査）。次の場面では必ずこれを流す: Build and Test、リリースの前（`develop` から `main` への取り込みの前）、Dependabot の知らせ（依存の版と lockfile の更新）の取り込みの前。
  - `./gradlew verifyQuick`: 上の場面以外の Bolt の統合の前に流す。`verify` から、結合テスト（`:backend:integrationTest`）・バックエンドのカバレッジの下限の判定（`:backend:jacocoTestCoverageVerification`）を外したもの（画面のカバレッジの下限の判定は残る）。変えた所に関わる結合テストは `-PitTests=<テストのクラス名の形>`（カンマ区切り。当たるものが無ければ失敗）で絞って流してよい。外した結合テストとバックエンドのカバレッジの下限は、次の全件の `verify` と CI（統合の後の再確認）で確かめる。
  - `-PitForks=<N>` を付けると、結合テストを N 個の JVM に分けて並べて流せる（手元の `verify`・`-PitTests` を付けた `verifyQuick` に効く）。CI でも使い、N は手動の実行の入力 `it_forks`、無ければ `.github/workflows/ci.yml` の既定の値とする（手順は `docs/verification.md`）。
- 画面からの一連の操作のテスト（E2E、`./gradlew e2eTest`）は、ブランチごとの統合の前には流さず（統合の前は上の1コマンドの検査（`./gradlew verifyQuick` または全件の `./gradlew verify`）で行う）、Intent の最後（Build and Test）とリリースの前に全体を1回流す。
- Dependabot が作る更新のプルリクエスト（向き先は GitHub の既定のブランチの `develop`）は、依存の更新の知らせとして扱い、GitHub の画面でマージしない。手元で版と lockfile をまとめて更新し、全件の1コマンドの検査（`./gradlew verify`。`verifyQuick` では代えない）を通してから `develop` に統合し、プルリクエストは閉じる。重大度 High 以上の知らせは、次の Bolt に入る前に取り込む。
- 依存関係の脆弱性の関門は、1コマンドの検査の中の OSV-Scanner とする（GitHub の Dependabot alerts は使っていない）。OSV-Scanner は `./gradlew verify` と CI を流したときにだけ働き、新しい脆弱性が公表された時点では知らせない。そのため、Dependabot の知らせを見送る依存（`.github/dependabot.yml` の `ignore`）の脆弱性には、次の `./gradlew verify` と CI の OSV-Scanner で気づく。更新を見送る依存を `ignore` に足すときは、見送る理由と外す時期を同じファイルのコメントに書く。
- 統合前の1コマンドの検査（全件の `verify` と、`-PitTests` を付けた `verifyQuick`）と、明示の指定を付けて流す内部DB の PostgreSQL の結合テスト（Testing Posture）は、コンテナの実行環境（colima）が動いていることを前提にする。コンテナの実行環境が無いときは、警告を出してコンテナで動かすテスト（対象DB のテストと、明示して流した内部DB の PostgreSQL のテスト）だけを飛ばす（黙って飛ばさない）。ただし、飛ばした状態では統合しない（`-PitTests` を付けた `verifyQuick` では、バックエンドのカバレッジの下限を判定しないため、飛ばさずに失敗にする。CI と同じ扱い）。警告が出たらコンテナの実行環境を起動して検査をやり直し、コンテナで動かすテストも通ってから統合する。飛ばしてよいのは開発中の途中の実行だけとし、CI では必ず実行する（内部DB の PostgreSQL のテストは、明示の指定を付けて CI で流したときに飛ばさない）。
- CI は統合後の再確認として動かす。CI が失敗したら、次の Bolt に進む前に、Testing Posture の「不安定なテストと CI の失敗」の決まりに従って扱う（原因を直すか、決まりの範囲で再実行して進めるか、依頼者の決定で持ち越すか）。
- `origin` への `git push` は依頼者自身が行う。AI はプッシュしない。
- GitHub のリポジトリは公開（public）である。公開されて困る情報（秘密情報・個人情報）をコミットしない前提で運用する。

- make-you-chic-ui への依頼の対象に、部品だけでなくアイコン（`Icon` の登録の名前）も含める。画面で使うアイコンのうち make-you-chic-ui に無いものは、画面イメージの段（Refined Mockups）で一覧にし、依頼の文面を `<record>/make-you-chic-ui-request-<n>.md` に置く。上流の対応を待つ間は、そのアイコンに頼らない単位を先に進めてよい。待ちが長引いて frontend の側で自前の SVG に代えるかは、その時点で依頼者に諮る。

## Walking Skeleton

- 私たちは walking skeleton の特別な手順を行わない（スコープファイルが `skeleton: on` を宣言していても、この方針が優先する）。アプリの骨格（起動・内部DB・ヘルスチェック・構造化ログ・画面のビルド・1コマンドの検査・カバレッジの下限・コンテナの DB のテスト・共通のエラー応答・CI）は既にあり、各 Bolt はそれが保たれていることを前提に通常どおり進める。

## Testing Posture

- **Methodology**: test-after
- **Methodology evidence**: 今の `team.md` で確定した決まりを引き継いだ。各 Bolt で層ごとに実装を書いてから同じ Bolt の中でその層のテストを書いて流す形で、これまでの Intent もこの形で進めてきた。今回の Intent（内部DB に PostgreSQL を足す）で進め方を変える理由は見つかっていない。
- **Ordering**: 実装を書いた後、同じ Bolt の中で、API の結合テスト（画面は画面の単位のテスト）と、純粋な部品の単体テストを書いて実行し、すべて通ってから次へ進む。
- 振る舞い（入力から応答・DB・監査・ログ、画面では操作に応じた表示・フォーカス・送る要求・失敗の扱い）は、API の結合テスト（`*IT`）と、偽の API で画面全体を描く画面の単位のテストで確かめ、同じ入力と結果を service・controller・domain の単体テストや部品・フックのテストで重ねて確かめない。単体テストは、純粋な関数と分岐の多い部品（入力の検証・字句と構文の解析・SQL の組み立て・値の変換と書式・判定の計算・失敗の分類・方言の差）、性質ベースのテスト、不具合の再現、結合テストや画面のテストでは起こしにくい道（違反の競り合い・外部の失敗・時間・想定外の例外・古い答えを捨てる）に限る。カバレッジの下限を結合テストで満たせないときは、足りない分を単体テストで補う。
- テストは各 Bolt の成果物の一部であり、テストのない機能は完成とみなさない。テスト量はワークフローの Test Strategy に従い、以下の下限はそれに追加される。
- カバレッジの下限は、すべての Intent に共通で **行カバレッジ 80% 以上、分岐カバレッジ 70% 以上** とする。バックエンド・フロントエンドの両方に適用し、下回ったらビルドを失敗させる。道具はバックエンドが JaCoCo、フロントエンドが `@vitest/coverage-v8`（`thresholds` 設定）。
- 統合の前の `./gradlew verifyQuick` は、バックエンドのカバレッジの下限を判定しない（単体テストの記録だけから参考値を `backend/build/reports/jacoco/quick/` に出して表示し、下回っても失敗にしない）。バックエンドの下限は、全件の `./gradlew verify` を流す場面（Way of Working）と CI で判定する。画面のカバレッジの下限は `verifyQuick` でも判定する。
- 下限は、バックエンド・フロントエンドとも全体の合計にだけ当て、パッケージ・フォルダごとには当てない（依頼者の決定で緩めた）。パッケージごとの値は CI の要約に目安として出る。新しい機能のフォルダ（`src/features/<featureId>/`）のカバレッジの値は、Build and Test で記録する。
- カバレッジの計測から外すのは、アプリの起動クラス、設定値だけのクラス、自動生成コード、`vendor/` 配下に限る。除外を後から増やして実質的に下限を下げることはしない。
- DB を使うテストは、本番と同じ種類の DB をコンテナで起動して使う（Testcontainers）。そのため、ローカルと CI にコンテナの実行環境があることを前提条件として文書化する。テストごとにデータを用意して巻き戻し、実行順に依存させない。表を作る・消す操作（DDL）がその場で確定して巻き戻せない DB（MySQL・MariaDB など）で表を作るテストは、巻き戻す代わりに、テスト（またはテストのクラス）ごとに名前の重ならないスキーマ（MySQL・MariaDB ではデータベース）を作り、終わったら消す。対象DB の業務データを読むだけのテストでも表を作るため、この決まりを当てる。作る名前には実行ごとに一意の値を入れ、途中で止まった前の実行の残りに頼らない。
- 対象DB（MySQL・MariaDB・PostgreSQL）の結合テストは、3種類すべてを全件の `./gradlew verify` の中と CI で毎回実行する。統合の前の `./gradlew verifyQuick` では、`-PitTests` で絞ったときに当たるものだけを流す。コンテナの実行環境が無いときの扱いは Way of Working のとおり。
- 検査の時間は、Intent の最後（Build and Test）にだけ、全件の `./gradlew verify` の時間と CI の時間を測って記録する（Bolt ごとの記録は求めない。依頼者の決定で緩めた）。CI の上限（`timeout-minutes: 60`）の7割の約 42 分を超えたら、テストの分け方を依頼者に諮る。
- 画面からの一連の操作を確かめるテスト（E2E）は Playwright（`./gradlew e2eTest`）で書き、`./gradlew verify` と CI の外に置く。本数は代表的な流れに絞り、機能の Intent ごとに代表の流れを1本まで足す。新しく足す流れは、前のテストが作った状態に頼らず、利用者などの前提を自分で作る。複数の機能の Intent を1つに束ねた Intent では、束ねた元の Intent ごとに数える。既存の E2E を新しい形（権限の形など）に合わせて書き換えることは、本数に数えない。利用者の状態を変える操作（利用停止・管理の権限の変更・ロックなど）は、その流れで自分で作った利用者だけを対象にし、初期管理者の状態は変えない。役割・権限を変える操作も、その流れで自分で作った利用者と役割だけを対象にし、初期管理者は変えない（E2E は1つのアプリ・内部DB・初期管理者を全ファイルで共有して順に流すため）。E2E を流す時点は Way of Working のとおり（Intent の最後とリリースの前）とする。
- 入力と出力の性質をランダムな入力で確かめるテスト（性質ベースのテスト）は、純粋な関数（ロック判定の回数計算、有効期限の判定、入力の検証など）に書いてよい（必須ではない。依頼者の決定で緩めた）。書くときは、道具は Java が jqwik、フロントエンドが fast-check とし、失敗時の乱数の種を記録して再現できるようにする。既存の性質ベースのテストは残す。
- テストの説明文（テスト名、`describe` / `it`、`@DisplayName`）は英語で書く。テストデータは日本語でよい。
- リポジトリは公開のため、テストデータのメールアドレスは予約のドメイン（`example.com` など）だけにし、実在しそうな氏名・宛先を置かない。
- フロントエンドのテストは対象と同じ場所に `*.test.ts` / `*.test.tsx` として置き、Vitest ＋ Testing Library（jsdom）＋ user-event ＋ vitest-axe を使う。アクセシビリティの検査（vitest-axe）は画面ごとに、その画面が描く状態（Modal を開いた状態・誤りの表示・知らせ・開いたメニューを含む）で行い、部品ごとの1件は求めない（依頼者の決定で緩めた）。部品のテストの axe を消すのは、同じ状態の axe が画面のテストにあるときだけとする。
- 画面のテストで、描画の後（`useEffect` などの効果）に反映される値は、操作の直後に同期で確かめず、`waitFor` で待って確かめる。テストの時間の上限（Vitest の既定 5 秒など）は、原因を確かめずに延ばさない。
- Java のテストは `src/test/java` に、対象と同じパッケージ構成で置く。単体テストは `XxxTest`、Spring や DB を起動する結合テストは `XxxIT` とし、分けて実行できるようにする。
- 時刻に依存する処理（有効期限、ロックの解除など）は注入可能な時計（`Clock` 等）から現在時刻を取得し、テストで `sleep` や実時刻に依存しない。
- 不安定なテストと CI の失敗は、次の1つの決まりで扱う。
  - 手元で再現した不安定なテストは、原因を直すまで統合しない（次へ進まない）。
  - 手元で再現しないものは、再現の試みに先に時間の上限を決め、見立てと試みの範囲を記録したうえで、CI の再実行で通れば進めてよい（不安定と確かめられていない扱い）。
  - 同じテストが二度目に落ちたら、原因を直すまで次へ進まない。
  - 失敗を直さずに次の Intent へ持ち越すのは、依頼者の決定があるときだけとし、決まりとの差を記録する。
  - 不安定なテストを直したときは、二段で確かめる。疑った競り合い・待ちの抜けを待ち合わせや順の入れ替えで確実に起こせたときは、直す前のテストが落ち、直した後のテストが通ることを記録する。起こせないときは、上の「手元で再現しないもの」と同じく、試みの時間の上限を決めて試み、見立てと試みの範囲を記録する。
- 権限ごとの API の認可のテストの共通の形（下の役割・権限、業務データ、他テーブル参照の一覧から「共通の形」として参照する）: 未認証（401）・要る権限だけを欠く利用者（403。権限が何も無い利用者ではなく、ほかの権限は持つ利用者）・権限を持つ（200）を、サーバー側のテストで確かめる。API と権限の組は、パラメーターを使うテストで表として書く。
- axe-core を上げて新しい規則の違反が出たときは、規則を外して検査を通さず、違反をすべて直してから上げる（固い制約は `project.md` の Forbidden）。違反の要素が make-you-chic-ui の部品のものなら依頼を出し、固定先の更新で取り込んでから上げる。上げたときは、実際のブラウザの axe（E2E）と画面のテストの vitest-axe の両方を流し、E2E の全件の通過と違反 0 件を件数で記録する。あわせて、axe-core の版が lockfile で1つにそろっているかを確かめる。
- 性能・資源の目標の測り方（物差し）を変えるのは、要件定義で依頼者が明示に決めたときだけとし、変える理由を記録する。変えた後も、少なくとも1回は前の物差しの値を並べて記録する。
- 負荷の試験の使い捨ての環境の対象DB の行は、perf の台本（`perf/` の下）で決めた種から作る（行の数は NFR 要件の段で決める）。k6 の場面の setup は、前の場面が残した状態に頼らない。

- 内部DB を使うテストは組み込みの H2 を基本とし、コンテナではなく本番と同じ組み込みの H2 で行う。H2 での結合テストの全件は今のまま残す。内部DB を PostgreSQL で動かす経路に固有の振る舞いを確かめる結合テストは、H2 の全件とは別のバリエーションとして作り、版を固定したイメージのコンテナで起動した実際の PostgreSQL で行う（固い制約は `project.md` の Mandated）。このテストは明示の指定（Gradle の指定。名前は設計で決める）を付けたときだけ流し、通常の `./gradlew verify`・`./gradlew verifyQuick`・CI（`develop` へのプッシュ）では流さない。流す場面は決めず、必要と判断したときに明示して流す（CI で流すときも明示の指定を付けた実行に限る。形は設計で決める）。Testcontainers は、コンテナで動かす対象DB（後続 Intent D・E で扱う業務DB）のテストと、内部DB の PostgreSQL の結合テストに使う。Walking Skeleton の「DB を使うテスト1件以上（本番と同じ種類の DB をコンテナで起動する）」も、内部DBについてはこの読み方とする。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:nfr-requirements:bb1f2f3e98692eeea477da5f229ae3fff34cb064a2feea6ef405a3b7c61b99b7 -->

- 画面を廃止する・移すことで既存の E2E を書き換える・消すときは、本数に数えない。ただし、その画面で確かめていた検査（例: 管理の仮の画面の E2E 030・090・130 の 403 の表示・アクセシビリティ・管理の権限の確認の API）は、別の画面か別のテストへ移して残し、移す前と後の件数を Build and Test で記録する。

## Knowledge Pointers

- 機能・段に当たる決まりの一部は、文を変えずに `aidlc/spaces/default/knowledge/aidlc-shared/` の下のファイルへ移した（2026-11-07）。下の「読む時」に当たる Intent・段では、要件定義・設計の段とコード生成の計画を始める前に、当たるファイルを読む（読んだことを成果物の `## Sources` に書く必要は無い）。担当に任せる段では、担当が始める前に当たるファイルを読ませる。
- AI-DLC の段（要件・設計・コード生成・レビュー・承認の場・配備の段の記録など）を進めるとき: `aidlc/spaces/default/knowledge/aidlc-shared/aidlc-stage-notes.md`（段の進め方と道具の癖の学び）
- 画面・E2E・画面のスモークテストに触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-ui.md`（画面のテスト・E2E・スモークテストの学び）
- 認証・認可・監査・利用者の管理（招待・停止・管理の権限・ロック）に触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-auth-audit.md`（認証・認可・監査・利用者の管理の機能）
- 役割・権限・作業ロール・グループに触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-roles.md`（役割・権限の機能）
- 業務データの画面・API・SQL・対象DB の読み書きに触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-business-data.md`（業務データ（一覧・詳細・作成・更新・削除）の機能）
- 他テーブル参照・参照ピッカーに触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-reference.md`（他テーブル参照（REFERENCE・LOOKUP）の機能）
- 日時・時刻の変換・表示・入力・表示のタイムゾーンに触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-timezone.md`（日時のタイムゾーンの変換の機能）
- メニュー・ナビゲーションの木の画面に触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-nav-menu.md`（N 階層のメニュー（ナビゲーションの木）の画面）
- メールの送信・テンプレート・SMTP に触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-mail.md`（利用者へメールを送る機能）
- DSL（YAML）の投入・読み込み・生成に触れる Intent: `aidlc/spaces/default/knowledge/aidlc-shared/checklist-dsl.md`（利用者が投入する DSL（YAML）を読み込む機能）
- Build and Test の負荷の試験と、Deployment Pipeline 以降の段（配備・環境・監視・障害対応・性能の確かめ・振り返り）: `aidlc/spaces/default/knowledge/aidlc-shared/ops-notes.md`（配備・運用・負荷の試験・監視の細かい学び）

## Change Control

## Deployment

- 当面の配備先は、開発者のPC上のコンテナでの起動・確認だけとする。クラウドなどの配備先は後で決める。配備先が決まったら、org.md の既定（統合時に検証環境へ自動配備、本番環境は手動承認のうえ配備）に沿って配備の流れを作る。本番配備の承認者は依頼者とする。
- 配備先が決まるまでは、実在の宛先・外部の SMTP へメールを送らない。手元でメールを見るときは、メールを受けて画面で見せるだけの受け手を compose の profile で見たいときだけ起動する。SMTP の接続先と資格情報は環境変数（`.env`）だけから受け取り、接続先の設定が無ければ送らない（固い制約は `project.md` の Mandated・Forbidden）。
- CI は GitHub Actions に置く。`develop` への統合後（プッシュ時）に、ローカルの1コマンド検査と同じ検査を実行する。実行順はフォーマット検査 → リンタ → ライセンスヘッダー検査 → ビルド（型検査を含む）→ 単体テスト → 結合テスト（DB コンテナ使用）→ カバレッジ下限の検証 → セキュリティ検査で、1つでも失敗したら全体を失敗とする。画面のテストはカバレッジつきの1回を単体テストの段で流し、画面のカバレッジ下限の検証もそこで行う。
- CI ではサブモジュールを固定先のコミットで取得し、依存関係は lockfile どおりに入れる（`npm ci` など）。`vendor/make-you-chic-ui` のテストはこのリポジトリの CI の対象外とするが、同梱版でフロントエンドのビルドが通ることは CI で確かめる。
- ビルドの成果物は、フロントエンドのビルド結果（`dist`）を同梱した実行可能 WAR とする。
- 成果物の版はコミットのハッシュで識別する。リリースは `develop` から `main` への fast-forward の取り込みで行い、どのコミットをリリースしたかは `main` の先頭と Deployment Execution の記録で追う。`v*` のタグは、プッシュすると CI が公開の GitHub のリリースを作り WAR を添付するため、配備先が決まるまで `main` に付けない。タグと公開のリリースの扱いは、配備先が決まったときに改めて決める。
- 部品表（SBOM）の生成は、配備先が決まってから入れる。
- 配備のたびに起動確認（ヘルスチェック）と最低限の動作確認（スモークテスト）を行い、通るまで配備完了とはみなさない。
- すべての配備に戻し方を用意する。DB スキーマの変更は前進のみとする。配備先が決まるまでは、1つ前の版のアプリが動く後方互換を求めず、戻しは直前の版の成果物と、配備の前の内部DB のバックアップを戻す形で行ってよい（その後のデータと監査の行は失う。失うものを手順に書く）。内部DB の複写はリポジトリの外に置き、コミットしない（依頼者の決定で緩めた）。
- 権限などのデータの形を変えるときの、広げてから縮める二段と、前の版との互換・戻したときの権限のずれを確かめる結合テストは、配備先が決まるまでは求めない。後方互換を保つ形を選んだときは、互換を確かめる結合テストを書く（依頼者の決定で緩めた）。
- コンテナのイメージは版のタグで固定する。複数アーキテクチャの index のダイジェストでも固定するのは、実行のイメージ（`Dockerfile` の基のイメージ）と DB のイメージ（対象DB・内部DB 用の PostgreSQL。`TargetDbImages` を含む）に限り、手元の道具（Mailpit・otel・Grafana・k6・道具に使う JDK など）はタグだけでよい（依頼者の決定で緩めた）。ダイジェストで固定したイメージを上げるときは、Dependabot が見ない固定先も同じ版とダイジェストに揃える。固定先の一覧は `.github/dependabot.yml` に書く。
- 内部DB の PostgreSQL のコンテナのイメージは、対象DB の PostgreSQL と同じ版とダイジェストを使い、上げるときは一緒に上げる。内部DB 用の固定先（テストの定数・compose）を、`.github/dependabot.yml` の固定先の一覧に足す。
- 手元の配備は、これまでどおり内部DB を H2 で行う。内部DB の PostgreSQL は compose の profile などで選べる形にし、Deployment Execution で使い捨ての PostgreSQL の内部DB を相手に、起動確認（ヘルスチェック）とスモークテストを確かめる。PostgreSQL の内部DB のバックアップと戻し（`pg_dump` など）の手順を文書に足し、Deployment Execution で1回練習する。既定の内部DB を H2 から変えるかは要件の段で決める。
- 構造化ログの外部エクスポートは既定で無効とし、配備の設定で環境ごとに有効化を切り替える。

- フロントエンドの依存関係の脆弱性は、実行時に使うもの（dependencies、推移依存を含む）は重大度 High 以上で統合を止める。開発時にだけ使うもの（devDependencies）は警告にとどめる。ただし、悪意のあるパッケージ（OSV の MAL- で始まるもの）と、成果物を作る道具（Vite・Rollup・esbuild・TypeScript など）の High 以上は止める。対象の道具の一覧は config/npm-build-tools.txt に置く。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:code-generation:28ae755ce1652f5d951107b80eaa36eae9ddbf6708f8f0f5b2fcbd0a6f540185 -->

- 実行時のタイムゾーンの設定（Dockerfile の `-Duser.timezone`・compose の `TZ`・テストの JVM の `user.timezone`・E2E の起動）を変えるときは、4か所を同じ値にそろえ、変えたことを配備の記録に書く（`-Dh2.compactThreads=1` と同じ扱い）。

## Code Style

### リポジトリ構成とビルド

- リポジトリのルート直下に `backend/`（Java）と `frontend/`（React + TypeScript）を分けて置く。
- バックエンドのビルドは Gradle（Kotlin DSL）とする。ビルドの成果物は実行可能 WAR で、フロントエンドのビルド結果（`dist`）を WAR に同梱する。
- 開発時はフロントエンドの開発サーバーのプロキシを通してバックエンドの API を呼ぶ。ビルドした成果物では、画面（SPA）は配信元と同じサーバーの API を呼ぶ。同じオリジンのため、CORS の設定は置かない。
- 文字コードは UTF-8、改行コードは LF とし、ルートの `.editorconfig` と `.gitattributes` で統一する。
- フォーマッタ・リンタ・静的検査は `vendor/` を対象から外す。

### 言語と命名

- コード中のコメント（Javadoc・JSDoc を含む）、コミットメッセージ、ドキュメントは日本語で書く。画面の文言は日本語と英語の両方を用意し、既定を日本語とする。テストの説明文は英語（Testing Posture を参照）。
- コメントには、名前と型から分からないこと（理由・制約・仕様の ID（`docs/spec` の PLT-064 など））を書く。Javadoc・JSDoc の `@param`・`@return`（`@returns`）は書かない（どんなときに失敗するかを書く `@throws` は書いてよい）。設計の記録の番号（Intent・U・BR・NFR・計画の番号）と変更の経緯は、コメントに書かない（`aidlc/` の記録と git の履歴に残る）。
- 命名は言語の慣習に従う。Java はクラスが PascalCase、メソッドと変数が camelCase、定数が UPPER_SNAKE_CASE。TypeScript は camelCase、React の部品・画面は PascalCase のファイル名、フックは `useXxx`、Props は `XxxProps`。
- ソースファイルの先頭の Apache License 2.0 ヘッダーは `/* ... */` の形式で書く（`/** ... */` は使わない）。ヘッダーの有無は CI で検査する（Java は Spotless の `licenseHeader`、TypeScript・CSS は検査スクリプト等）。
- 自作の SVG（アプリのアイコン・favicon など）は、先頭に HTML と同じ `<!-- ... -->` の形の Apache License 2.0 ヘッダーを置き、`frontend/scripts/check-license-header.mjs` の対象の拡張子に `.svg` を足す。favicon の `.ico`・`.png` などのバイナリはヘッダーを置けないため検査の対象の外とし、元の SVG から作る手順を README か記録に書く。SVG には `<script>`・イベントの属性（`onload` など）・外部の参照（外部の URL の `href`・読み込み）を入れない（固い制約は `project.md` の Forbidden）。

### バックエンド（Java）

- ルートパッケージは `cherry.mastersmith` とする。
- パッケージは機能ごとに分け（例: `auth`・`user`・`audit`、共通部品は `common`）、各機能の中を画面入出力（`web`）・業務処理（`service`）・ドメイン（`domain`）・DB アクセス（`repository`）の層に分ける。
- Spring の設定は、全体に効くものを `config` に置き、1つの機能だけに効く設定（`@Configuration`・`XxxProperties`）はその機能のパッケージの中に置く。
- 層の境界を次のとおり決め、ArchUnit などの構造検査の道具でテストとして自動確認する。
  - 画面入出力の層は HTTP の受け渡し（入力検証、DTO と業務オブジェクトの変換、状態コード）だけを行い、DB アクセスの層を直接呼ばない。
  - トランザクションの境界は業務処理の層にだけ置く。
  - DB のエンティティを API の応答として直接返さない。要求・応答は `record` の DTO（`XxxRequest` / `XxxResponse`）にする。
  - 依存性の注入はコンストラクター注入のみとする。
- Lombok は使わない。`record` とコンストラクターでの受け渡しで代える。ロガーは SLF4J の `LoggerFactory.getLogger` で宣言する。
- エラー応答は RFC 9457 Problem Details（Spring の `ProblemDetail`）に、画面が分岐に使う安定した `code` 項目を足した形式とする。例外は `@RestControllerAdvice` の1か所でまとめて応答に変換し、個々のコントローラーで応答を組み立てない。応答に内部の例外メッセージやスタックトレースを載せない。
- 例外のログは変換する境界で1回だけ出す。想定内の業務エラー（4xx）は WARN 以下でスタックトレースなし、想定外（5xx）は ERROR でスタックトレース付き。例外を捕捉して何もしないコードは書かない。
- 構造化ログの項目は文字列の連結ではなく、キーと値（SLF4J のキー・値 API や MDC）で渡す。監査ログ（内部DBへの記録）とアプリのログは別の仕組みとし、監査記録をログ出力で代用しない。
- 4つの層に当たらない用途名の下位パッケージ（`dsl/parse`・`dslmanage/generate` など）を機能の中に置いてよい。機能の間の依存の向きは ArchUnit の境界テストで固定し、逆向きの知らせは Spring の出来事で行う。
- 機能ごとに、問題の種類（エラーの code）の定数を `<機能>.domain.XxxProblemTypes` に、起動時に集める一覧 `XxxProblemTypeCatalog` を `<機能>.service` に置く。1つの code に1つの状態コードを固定し、code は一度決めたら変えない。入力の誤り（`VALIDATION_FAILED`）・未認証（`AUTHENTICATION_REQUIRED`）などの共通の code は既存の定義を使い回し、機能の側で重ねて定義しない。
- 業務処理の層の想定内の失敗は、`BusinessException`（問題の種類を持つ）を投げる形でも、結果の型（sealed interface の record）で返して画面入出力の層が `switch` で `BusinessException` に変える形でもよい。失敗ごとに応答や後の処理が変わらないときは、例外の形を選ぶ（コードが少ない）。既存のコードは、このために直さない（依頼者の決定で緩めた）。
- メソッドの呼び出しの追跡（`TraceAspect`）は、引数と戻り値を宣言の型で一律に伏せる（プリミティブ・包む型・列挙・null だけをそのまま出し、ほかは `型名[***]`）。そのため、個人に関する値や秘密を持つ型でも `toString` を上書きして伏せる必要は無い（上書きしない）。Spring が要求と応答の本文・コントローラーの引数をログに出すロガーは `application.yaml` で OFF に固定する。依存のライブラリ（Hibernate・Tomcat・Hikari など）のロガーが DEBUG・TRACE で値を出すことは受け入れ、運用では root を INFO 以上にする。アプリのロガーに、個人に関する値・秘密を持つ型の値をそのまま渡さない（ID か伏せた値を渡す）。認証の主体は引数に出さず、要求の文脈から読む。ログに値が出ないことは、root を TRACE にした本物のアプリで主な流れを通す1つの `ApplicationSecretLeakIT` で確かめ（範囲はアプリのロガーと `application.yaml` で OFF に固定したロガー。固定が外れたら落ちる網にする）、個人に関する値・秘密を扱う流れを足したときは、その流れをこのテストに足す。
- 機能の間の依存の向き（どの機能に依存してよいか）は ArchUnit で確かめる。全体の層の決まり（`ArchitectureTest`）は残し、機能ごとの境界は、機能ごとのテスト（`<機能>BoundaryArchitectureTest`）でも、許す依存を機能ごとに並べた1つの表のテストでもよい。新しく作る機能は、その許す依存を足す。既存の機能に手を入れるときに境界のテストを足す決まりは求めない（依頼者の決定で緩めた）。
- テストの手伝い（テスト用の部品・時計・待ち合わせなど）は、`src/test/java` の `<機能>/testsupport` に置く。
- 既存の ArchUnit の境界テスト（全体の層の決まりと、機能ごとの境界の検査）を緩める・消すときは、コード生成の計画に明記して依頼者の承認を得る。
- フォーマッタは palantir-java-format（インデント4、1行120文字）を Spotless で実行する。

### フロントエンド（React + TypeScript）

- make-you-chic-ui と同じ値の Prettier（セミコロンなし、シングルクォート、末尾カンマ all、1行100文字、インデント2）、oxlint（correctness を error、react / jsx-a11y / typescript 系のルール）、ESLint（react-hooks の推奨ルールと、`export default`・`enum` の禁止、`no-implied-eval`）、Stylelint（stylelint-config-standard）、tsconfig（`strict` 系の設定、`any` の禁止）を使う。設定は make-you-chic-ui を参照せず、`frontend/` 側に複製する。
- 上の設定に、セキュリティ系のルール（画面にHTMLを直接埋め込む `react/no-danger`、`no-eval`・`no-new-func`・`no-script-url` など。oxlint が受け持つ）を追加する。
- エクスポートは名前付きのみとし、`export default` を使わない。`enum` は使わず、文字列リテラルの union で表す。どちらも ESLint で強制する。
- 機能は `src/features/<featureId>/` に置き、`registration.ts` で登録する。機能どうしは直接 import し合わず、複数の機能で共有するものは `src/shared/` へ移す。機能どうしの import は ESLint の `no-restricted-imports` で止める。テストのファイルはこの規則の対象の外とする。
- CSS は部品と同じ場所に素の CSS で置く。

### 静的解析とセキュリティ検査

- 最初の Bolt から次を入れる。
  - 秘密情報の検出（Gitleaks）。コミット前（pre-commit フック）と CI の両方で実行する。あわせて `.gitignore` に `.env`・`.env.*`（`.env.example` を除く）・`*.pem`・`*.key`・`*.p12`・`*.jks` などを追加する。
  - Java の静的解析（SpotBugs ＋ FindSecBugs）をビルドに組み込む。
  - 依存関係の脆弱性検査と更新通知（Dependabot ＋ OSV-Scanner 等）。検査対象には `vendor/make-you-chic-ui` の lockfile を含める。
- pre-commit フックで、秘密情報の検出とフォーマット検査をコミットの直前に自動実行する。
- GitHub の secret scanning と push protection を有効のままにする（Gitleaks の pre-commit・`verify`・CI に加える守り）。
- Gitleaks の誤検知の除外は、秘密情報でないことを確かめたものに限り、`.gitleaks.toml` に理由を書き、対象のパスと値の形の両方で絞る。
- 検査の指摘で統合を止める基準は、重大度 High 以上とする。それ未満は警告として扱う。
- Java の静的解析（SpotBugs ＋ FindSecBugs）では、上の基準（確からしさが最も高い priority 1 の指摘で止める）に加えて、SQL インジェクション系の指摘（パターン名が `SQL_` で始まるもの）は priority にかかわらず統合を止める。誤検知は、除外の設定（`backend/config/spotbugs-exclude.xml`）に理由を書いて外す。
- 同じく、予測できる乱数（`PREDICTABLE_RANDOM`）とメールのヘッダーへの差し込み（`SMTP_HEADER_INJECTION`）の指摘も、priority にかかわらず統合を止める。
- CodeQL などのより広い静的解析、起動したアプリへの動的検査（OWASP ZAP）、コンテナイメージの検査は採用しない。
- 新しい依存を足すときは、採用の前にライセンスを確かめる。Apache License 2.0 と異なるライセンスのものは、README のライセンスの表に、部品・ライセンス・採用の理由を1行で書く（依頼者の決定で緩めた）。
- npm でパッケージを入れるときは、パッケージのスクリプトを動かさない（`frontend/.npmrc` に `ignore-scripts=true`）。悪意のあるパッケージ（OSV の `MAL-`）の判定が、入れてビルドとテストで動かした後の OSV-Scanner になるのを補うため。
- Gradle の依存の取得元は Maven Central だけに固定する（`settings.gradle.kts` の `RepositoriesMode.FAIL_ON_PROJECT_REPOS`）。Maven Central に無い自前の Mustache エンジン java-mustache-processor（Apache License 2.0）は、Git サブモジュールとして `vendor/java-mustache-processor` に取り込み、Gradle の composite build で組む。サブモジュールで取り込む点は make-you-chic-ui と同じだが、make-you-chic-ui は npm の `file:` の依存であり、Gradle の composite build はこのリポジトリで初めての形である。中身はこのリポジトリから直接変更しない（`project.md` の Forbidden）。
- java-mustache-processor の版は、サブモジュールの固定先のコミットで固定する。取り込んでも、取得元を Maven Central だけに固定する決まりは崩さない。部品の推移依存も lockfile（`backend/gradle.lockfile`）と依存関係の脆弱性検査（OSV-Scanner）の対象に含める（部品そのものは lockfile に載らず、版はサブモジュールの固定先で固める）。固定先を更新して推移依存が変わるときは、lockfile と OSV-Scanner の対象に載ることを確かめ直す。
## Forbidden

## Mandated

## Corrections

- 依頼者に選択肢で尋ねるときは、選ぶ前に、推奨する選択肢とその理由を添える（推奨を答えの後に伝えない）。 (learned 2026-10-29) <!-- cid:261029-reference-lookup-cleanup:units-generation:e9ce29f8025edaf74f4c9c01bf6ad16fa14a39d4fd8f381b20d6a7c66ca56baf -->
