# 業務データ（businessdata）の画面入出力の層（web）の PCL

`backend/src/test/java/cherry/mastersmith/businessdata/web/` のテストを、API ごとのマトリクス型の PCL に書き起こしたもの。書き方は `docs/pcl/README.md` に従う。テストのコードと食い違ったときは、テストのコードを正とする。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataReadControllerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataWriteControllerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/AbstractBusinessDataReadIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL（`MysqlBusinessDataReadIT`・`MariadbBusinessDataReadIT`・`PostgresBusinessDataReadIT` の子クラスで3回。3巡目 伏せ字で足した `#unreadableOtherValue` は PostgreSQL だけ） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/AbstractBusinessDataWriteIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL（`Mysql`・`Mariadb`・`Postgres` の `BusinessDataWriteIT` の子クラスで3回） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/AbstractDeepPageSortIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL（`Mysql`・`Mariadb`・`Postgres` の `DeepPageSortIT` の子クラスで3回） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/AbstractReferenceReadIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL（`Mysql`・`Mariadb`・`Postgres` の `ReferenceReadIT` の子クラスで3回） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/AbstractReferenceWriteIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL（`Mysql`・`Mariadb`・`Postgres` の `ReferenceWriteIT` の子クラスで3回） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataUnknownNamesIT.java` | [IT-TC] PostgreSQL（段3で3種類の DB から PostgreSQL だけにした。3巡目 伏せ字で、もとの `BusinessDataSecretLeakIT.Reads#unknownNamesLeaveNoTrace` を `#longOrOddNamesLeaveNoTrace` として移した） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataReadTimeoutIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL（`@EnumSource`。一部は PostgreSQL だけ。段4で、もとの `BusinessDataTimeoutIT`・`ReferenceTimeoutIT` の2クラスを、`Reads`・`ReferenceReads` の組（`@Nested`）にまとめた。時間切れの4クラスを1つにすると、結合テストを並べて流すときに1つの JVM に時間が偏るため、読みと書きの2クラスに分けた。見本のスキーマと、応答しない対象DB・接続を拒む番号へ向けたアプリの準備は、テストを持たない親 `AbstractBusinessDataTimeoutIT` に置いた。3巡目 伏せ字で、もとの `BusinessDataSecretLeakIT.Reads`・`ReferenceReads` の接続を拒む先と失敗ごとの WARN の確かめを移した（`ReferenceReads#refusedTarget` を足し、`Reads#unavailableTargets`・`ReferenceReads#slowRows`・`#mismatchRows` に足した）） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataWriteTimeoutIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL（`@EnumSource`。一部は PostgreSQL だけ。段4で、もとの（作成だけを確かめていた）`BusinessDataWriteTimeoutIT`・`ReferenceWriteTimeoutIT` の2クラスを、`Writes`・`ReferenceWrites` の組（`@Nested`）にまとめた。読みの `BusinessDataReadTimeoutIT` と同じ親 `AbstractBusinessDataTimeoutIT` を使う。3巡目 伏せ字で、もとの `BusinessDataSecretLeakIT.Writes`・`ReferenceWrites` の WARN の確かめを `Writes#unavailableTargets`・`ReferenceWrites#refusedConnection`・`#timeoutSavesNothing`・`#mismatch` に足した） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataConnectionUsageIT.java` | [IT-TC] PostgreSQL・MySQL・MariaDB（`@EnumSource`・`@MethodSource`。一部は MySQL だけ。段4で、もとの `BusinessDataConnectionUsageIT`・`ReferenceConnectionUsageIT`・`ReferenceWriteConnectionUsageIT` の3クラスを、`Requests`・`References`・`ReferenceWrites` の組（`@Nested`）にまとめた。MariaDB は `ReferenceWrites` だけ） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataAuthorizationApiIT.java` | [IT-TC] PostgreSQL（段4で、もとの `BusinessDataAuthorizationApiIT`・`ReferenceAuthorizationApiIT` の2クラスを、`Reads`・`ReferenceReads` の組（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataRequestLimitIT.java` | [IT-TC] PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataTraceExposureIT.java` | [IT-TC] PostgreSQL（段4で、もとの `BusinessDataTraceExposureIT`・`BusinessDataWriteTraceExposureIT`・`ReferenceTraceExposureIT`・`ReferenceWriteTraceExposureIT` の4クラスを、`Reads`・`Writes`・`ReferenceReads`・`ReferenceWrites` の組（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataWriteAuditIT.java` | [IT-TC] PostgreSQL（3巡目 伏せ字で、もとの `BusinessDataSecretLeakIT.Writes#nothingLeaks` の CHECK の拒否の WARN の確かめを `#recordedFailures` に足した） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataWriteAuthorizationApiIT.java` | [IT-TC] PostgreSQL（段4で、もとの `BusinessDataWriteAuthorizationApiIT`・`ReferenceWriteAuthorizationApiIT` の2クラスを、`Writes`・`ReferenceWrites` の組（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataWriteNotConfiguredIT.java` | [IT-TC] PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/BusinessDataWriteRequestLimitIT.java` | [IT-TC] PostgreSQL（3巡目 伏せ字で、もとの `BusinessDataSecretLeakIT.Writes#unknownValueNamesLeaveNoTrace` を `#longOrOddValueNamesLeaveNoTrace` として移した） |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/ReferenceRequestLimitIT.java` | [IT-TC] PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/ReferenceSameResponseIT.java` | [IT-TC] PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/businessdata/web/ReferenceWriteAuditIT.java` | [IT-TC] PostgreSQL（3巡目 伏せ字で、もとの `BusinessDataSecretLeakIT.ReferenceWrites#nothingLeaksAndOneWarning` の「成功・参照の拒否・400 は診断の WARN を出さない」を `#createRejection`・`#checksAreNotAudited`・`#validationAndMismatch` に足した） |

`Mysql*IT`・`Mariadb*IT`・`Postgres*IT`（15 ファイル）は、`Abstract*IT` の DB の種類を決めるだけの子クラス。表では `Abstract*IT` のメソッドを1列にし、層の印に流れる DB を書いた（子クラスでの3回の実行を同じ列として扱う）。`@EnumSource` などで DB を引数にしたテストも、DB の組は同じ列にまとめ、対応表に DB を書いた。`assume` で一部の DB を飛ばすテストは、対応表にその旨を書いた。`@Nested` の組のテストは `クラス.組#メソッド` と書いた。

## 表の目次

1. [POST /api/tables/definition（定義の取得: 応答の形と用途）](#post-apitablesdefinition定義の取得-応答の形と用途)（16 列）
2. [POST /api/tables/definition（定義の取得: 参照の選択肢の読み取り）](#post-apitablesdefinition定義の取得-参照の選択肢の読み取り)（17 列）
3. [POST /api/tables/definition（定義の取得: 対象DB の失敗と接続の数）](#post-apitablesdefinition定義の取得-対象db-の失敗と接続の数)（15 列）
4. [POST /api/tables/rows/search（一覧と検索: 値と条件）](#post-apitablesrowssearch一覧と検索-値と条件)（21 列）
5. [POST /api/tables/rows/search（一覧と検索: 並べ替えとページ）](#post-apitablesrowssearch一覧と検索-並べ替えとページ)（10 列）
6. [読み取りの API 3本（定義・検索・詳細）: 入力の誤り・DSL に無い名前・本文の上限](#読み取りの-api-3本定義検索詳細-入力の誤りdsl-に無い名前本文の上限)（21 列）
7. [POST /api/tables/rows/get（詳細）](#post-apitablesrowsget詳細)（13 列）
8. [BusinessDataReadController の拒否の写し（詳細の API で代表して確かめる）](#businessdatareadcontroller-の拒否の写し詳細の-api-で代表して確かめる)（10 列）
9. [読み取りの API 3本（定義・検索・詳細）: 認可（401・403・200）](#読み取りの-api-3本定義検索詳細-認可401403200)（17 列）
10. [読み取りの API 3本: 監査・トレース・ログと応答の漏えい・要求の型](#読み取りの-api-3本-監査トレースログと応答の漏えい要求の型)（6 列）
11. [検索と詳細: 対象DB の失敗・時間切れ・接続と文の数](#検索と詳細-対象db-の失敗時間切れ接続と文の数)（12 列）
12. [POST /api/tables/reference/rows（参照先の検索とラベルの1件読み: 応答の形）](#post-apitablesreferencerows参照先の検索とラベルの1件読み-応答の形)（11 列）
13. [POST /api/tables/reference/rows（参照先の検索とラベルの1件読み: 入力の誤り・上限・判定の順）](#post-apitablesreferencerows参照先の検索とラベルの1件読み-入力の誤り上限判定の順)（25 列）
14. [POST /api/tables/reference/rows（参照先の検索とラベルの1件読み: 認可と同じ 403）](#post-apitablesreferencerows参照先の検索とラベルの1件読み-認可と同じ-403)（28 列）
15. [POST /api/tables/reference/rows（参照先の検索とラベルの1件読み: 対象DB の失敗・接続の数・漏えい・トレース）](#post-apitablesreferencerows参照先の検索とラベルの1件読み-対象db-の失敗接続の数漏えいトレース)（10 列）
16. [ReferenceLookup#check・ReferenceLookup#countState（保存前の確かめの口をアプリの部品として直接呼ぶ）](#referencelookupcheckreferencelookupcountstate保存前の確かめの口をアプリの部品として直接呼ぶ)（17 列）
17. [BusinessDataWriteController（作成・更新・削除の結果から応答・業務エラーへの写し）](#businessdatawritecontroller作成更新削除の結果から応答業務エラーへの写し)（21 列）
18. [POST /api/tables/rows（作成）・PATCH /api/tables/rows（更新）・POST /api/tables/rows/delete（削除）: 正常と値の保存](#post-apitablesrows作成patch-apitablesrows更新post-apitablesrowsdelete削除-正常と値の保存)（19 列）
19. [POST /api/tables/rows（作成）・PATCH /api/tables/rows（更新）・POST /api/tables/rows/delete（削除）: 拒否と巻き戻し](#post-apitablesrows作成patch-apitablesrows更新post-apitablesrowsdelete削除-拒否と巻き戻し)（32 列）
20. [書き込みの API（作成・更新・削除）: 認可（401・403・2xx）と判定の順](#書き込みの-api作成更新削除-認可4014032xxと判定の順)（23 列）
21. [書き込みの API（作成・更新・削除）: 本文と値の上限・書き込みの設定が無いとき・DSL に無い値の名前](#書き込みの-api作成更新削除-本文と値の上限書き込みの設定が無いときdsl-に無い値の名前)（17 列）
22. [書き込みの API（作成・更新・削除）: 対象DB の失敗・接続の数・トレース・漏えい](#書き込みの-api作成更新削除-対象db-の失敗接続の数トレース漏えい)（10 列）
23. [書き込みの API の監査（業務データの作成・更新・削除と、保存前の参照の確かめ）](#書き込みの-api-の監査業務データの作成更新削除と保存前の参照の確かめ)（21 列）
24. [作成・更新の保存前の参照の確かめ（値と結果）](#作成更新の保存前の参照の確かめ値と結果)（25 列）
25. [作成の保存前の参照の確かめ（必須の参照の表: functional-spec 4.3 の全セル）](#作成の保存前の参照の確かめ必須の参照の表-functional-spec-43-の全セル)（20 列）
26. [作成・更新の保存前の参照の確かめ（認可と判定の順）](#作成更新の保存前の参照の確かめ認可と判定の順)（10 列）
27. [作成・更新の保存前の参照の確かめ（対象DB の失敗・接続の数・トレース・漏えい）](#作成更新の保存前の参照の確かめ対象db-の失敗接続の数トレース漏えい)（15 列）

## 重複候補の要約

- 各表の変換メモに挙げた重複候補は 50 組。そのうち、まとめる・消す候補にしたものが 39 組、重なりはあるが層や目的の違いで残す価値があると判断したものが 11 組。段3で、Unit の消す候補2組のうち1組（`unknownPurposeIs400` の小文字の view）を消し、1組（`bodyLimits`）を残した。結合テストでは、製品に依らない確かめ3つを PostgreSQL の1回だけにし、`ReferenceConnectionUsageIT`（段4で `BusinessDataConnectionUsageIT.References` にまとめた）の含まれる3行を消した。段4で、時間切れの4クラスを読みの `BusinessDataReadTimeoutIT` と書きの `BusinessDataWriteTimeoutIT` の2クラスに（1つのクラスにすると、結合テストを並べて流すときに1つの JVM に時間が偏るため、読みと書きに分けた）、接続の使い方の3クラスを `BusinessDataConnectionUsageIT` に、それぞれ `@Nested` の組としてまとめ（見本のスキーマとアプリを組の間で使い回す）、製品に依らない確かめ6つ（`injection` の名前の部分・`oddKeyValues` の主キーの片方だけの部分・`readsLeaveNoAudit` の対象DB を読む前の拒否・`viewIsUnchanged`・`notAllowedAndAllRejections` の余分なカラムの部分・もとの `ReferenceWriteTimeoutIT` の `failures` の接続を拒む部分）を PostgreSQL の1回だけにした。段4で、認可の4クラスを2クラス（読み取りの `BusinessDataAuthorizationApiIT`・書き込みの `BusinessDataWriteAuthorizationApiIT`）に、トレースへの露出の4クラスと漏えいの4クラスをそれぞれ1クラス（`BusinessDataTraceExposureIT`・`BusinessDataSecretLeakIT`）に、`@Nested` の組としてまとめ（見本のスキーマとアプリを組の間で使い回す）、4つのクラスが持っていたスパンの集め手の写しを `businessdata/testsupport/SpanCollector` の1つにした（段4の後の担当が、navigation の写しとあわせて `common/testsupport/SpanCollector` へ移した）。4つの認可のクラスに重なっていた「権限の変更が直後の要求に効く」の確かめは、読みと書きで1つずつ（`BusinessDataAuthorizationApiIT.Reads#switchesOnTheNextRequest`・`BusinessDataWriteAuthorizationApiIT.Writes#switchesOnTheNextRequest`）を残し、参照の側の2つ（もとの `ReferenceAuthorizationApiIT`・`ReferenceWriteAuthorizationApiIT` の `switchesOnTheNextRequest`）を消した。権限ごとの 401・403・200 の表と、TRACE を有効にした漏えいの確かめは、すべて残した。そのほかのまとめる候補 23 組は、片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストに限る）か、流れるケースが減る形のため、各表の変換メモに「残した（まとめない）」と理由を書いた。`fractionBoundary`（7 桁）・`temporalWrites`（読めない形）・`equalsTypes`（読めない値）は、製品ごとの型の写しを通るため3種類の DB に残した。
- このパッケージのテストは、ほとんどが対象DB のコンテナを使う結合テスト（`[IT-TC]`）のため、決まり（`team.md`・`project.md`）に従い「消す候補」ではなく「まとめる候補」として書いた。Unit の側の重複（Unit 同士の重複と、IT の列に含まれる Unit の列）だけを「消す候補」とした。
- 最も多い型は「DB に触れる前に終わる確かめを、3種類の DB で3回流す」こと。次のテストは、結果が DB の種類に依らないのに3回流れる。
  - `BusinessDataUnknownNamesIT`（両メソッド）: 段3で PostgreSQL だけにした。
  - `AbstractBusinessDataWriteIT` の `structural`: 段3で PostgreSQL だけにした（MySQL・MariaDB の子クラスでは assume で飛ばす）。段4で、`injection` の名前の部分を `injectionInNames` に分けて PostgreSQL だけにした。`fractionBoundary`（7 桁）と `temporalWrites`（読めない形）は、秒の端数の桁の上限と受け渡しの型が製品ごとの型の名前の写し（`ColumnValueCodec#kind`）で決まるため、3種類の DB に残した。
  - `AbstractBusinessDataReadIT` の `oddKeyValues`（主キーの片方だけの 400）と `readsLeaveNoAudit` の拒否の部分: `readsLeaveNoAudit` は、同じメソッドの中の成功の読み取りと 404・409 が製品ごとの SQL と例外の写しを通るため、段3では残した。段4で、`oddKeyValues` の主キーの片方だけの部分を `partialKey` に、`readsLeaveNoAudit` の対象DB を読む前の拒否（401・400・403・DSL に無い表の 404・主キーの無い表の 409）を `rejectionsBeforeTheDatabaseLeaveNoAudit` に分けて、PostgreSQL だけにした。
  - `AbstractReferenceReadIT` の `unknownPurpose`: 段3で PostgreSQL だけにした（assume で飛ばす）。段4で `viewIsUnchanged` を PostgreSQL だけにした（VIEW の定義は参照先を読まない）。`equalsTypes`（読めない値の部分）は、カラムの受け渡しの型が製品ごとの型の名前の写しで決まり、その型で値を読めるかが決まるため、3種類の DB に残した。
  - `AbstractReferenceWriteIT#notAllowedAndAllRejections`（余分なカラムの部分）: 段4で `extraColumnIsNotAllowed` に分けて PostgreSQL だけにした（残りは `allRejections`）。もとの `ReferenceWriteTimeoutIT` の `failures`（接続を拒む番号の部分）: 段4で `BusinessDataWriteTimeoutIT.ReferenceWrites#refusedConnection` に分けて PostgreSQL だけにした（食い違いの部分は `#mismatch` として3種類の DB）。
- 目立つ重複（同じ IN と OU の組で、まとめやすいもの）:
  1. `BusinessDataConnectionUsageIT.References#labelValueTypeKeepsTheConnections` と `#connectionsPerDefinition`（参照1つ・LOOKUP だけの CREATE）: 入力が同じで、前者の確かめは後者に labelValueType の表明を足しただけ。段3で後者の2行（と、VIEW と同じ道を通る用途の省略の1行）を消した。
  2. `BusinessDataReadTimeoutIT.ReferenceReads#silentRows` と `BusinessDataConnectionUsageIT.References#silentTargetForRows`（定義の取得でも `BusinessDataReadTimeoutIT.ReferenceReads#silentTarget` と `BusinessDataConnectionUsageIT.References#silentTargetHoldsNoInternalConnection`）: 応答しない対象DB への同じ要求で 503 UNAVAILABLE を見る。段4では、どちらにも他方に無い確かめ（時間と本文の漏えい、内部DB を持たないこと）があるとして残した。2巡目 段1で、内部DB を持たないことの確かめを時間切れの側（`silentTarget`・`silentRows`）に足し、接続の数の側の2つと、そのための応答しない対象DB へ向けたアプリを消した。
  3. `AbstractReferenceReadIT#equalsTypes`（読めない値の部分）と `ReferenceSameResponseIT#orderOfTheChecks`（読めない値だけの部分）: 整数のカラムの等しい条件に読めない値で 400 INVALID_VALUE。前者は3種類の DB で流れる。段4で、前者は製品ごとの型の写しを通るため3種類の DB に残した（「参照先の検索とラベルの1件読み: 入力の誤り・上限・判定の順」の表の変換メモ）。
  4. `BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（無いカラム）・`AbstractBusinessDataWriteIT#injectionInNames`（カラムの名前）・`AbstractReferenceWriteIT#extraColumnIsNotAllowed`（余分なカラム）: どれも DSL に無いカラムで 400 と field が空の NOT_ALLOWED。合わせて7回流れていたが、段4で後の2つを PostgreSQL だけにし、3回になった。残りを1つに寄せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、残した（まとめない）。
  5. `BusinessDataWriteAuditIT#recordedFailures`（食い違い）と `ReferenceWriteAuditIT#validationAndMismatch`（食い違いの部分）: 作成の食い違いで FAILURE と BUSINESS_TARGET_DB_MISMATCH の監査。片方を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、残した（まとめない）。
- そのほかの目立つもの: `AbstractBusinessDataReadIT#temporalDigitsAndUnreadableCells` と `#unreadableStoredValues`（MySQL・MariaDB のゼロ日付と 838 時間を、一覧と詳細の両方で別の表で確かめる）、`BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（無い行）と `AbstractBusinessDataWriteIT#rowCounts`（0行）、`BusinessDataReadControllerTest#bodyLimits` と `BusinessDataRequestLimitIT#bodyBoundary`。どれも各表の変換メモのとおり残した（まとめない）。
- 決まりで必要なテスト（認証の失敗、権限ごとの 401・403・200 の表、機能ごとの `SecretLeakIT`（3巡目 伏せ字で `ApplicationSecretLeakIT` にまとめて消した）、不具合の再現のテスト、対象DB のコンテナのテスト）は、重なりがあっても「まとめる候補」にとどめた。
- 2巡目 段1（テストの時間を短くする）: 時間切れの4組で、(1) `Reads#nextRequestSucceedsAfterStallInsideCountQuery` の MariaDB の組を外した（`stallAfterConnecting` の MariaDB の組と同じ）、(2) `ReferenceWrites#timeoutSavesNothing` の作成の部分を `#timeoutStopsTheRest` に寄せた、(3) 参照先の読み取りと保存前の確かめの文の時間切れ（`ReferenceReads#slowTarget`・`#narrowedByTheTotal`・`#slowRows`・`ReferenceWrites#timeoutSavesNothing`）を PostgreSQL だけにした（製品で違うのはドライバーの文の上限の例外の当たり方で、道ごとの違いではない、という依頼者の受け入れた読み方。ドライバーの文がログに出ない確かめは、3種類の DB で流れる `Reads#slowQueries` に移した）、(4) 応答しない対象DB の重なり（上の 2）をまとめた。`BusinessDataSecretLeakIT` は時間を確かめないため、参照先の文の上限を 1 秒、接続を拒む番号へ向けたアプリの接続の待ちを 250ms にした（列は変えない）。中継（`StallingRelay`）は対象DB のテストの部品として `targetdb/testsupport` へ移した。
- 3巡目 伏せ字（本体の型ごとの toString の上書きを外し、追跡の引数と戻り値を宣言の型で一律に伏せる形にした。機能ごとの `*SecretLeakIT` は `ApplicationSecretLeakIT` にまとめた）:
  - 単体テスト: `BusinessDataReadControllerTest` と `BusinessDataWriteControllerTest` から、要求・応答の型の文字列の形（伏せ字）の表明を消した。メソッドごと消したのは `BusinessDataWriteControllerTest#requestStringForms`（表 17 の C24）。名前を変えたのは `#requestStrings` → `#requestsConvertToInputs`（表 10 の C04）と `#referenceTypesHideValues` → `#referenceRowsBodyLimit`（表 12 の C02）。表明だけを消したのは表 1 の C03・C04、表 4 の C01・C02、表 7 の C01、表 17 の C01（各表の OU を外した）。
  - `BusinessDataSecretLeakIT` を消し、その列（表 6 の C09〜C13、表 10 の C03、表 15 の C13、表 21 の C15〜C17、表 22 の C11、表 27 の C17）を外した。値・主キー・接続先がログ・応答・監査に出ないことの主な流れは `ApplicationSecretLeakIT.BusinessData`（architecture.md の「アプリ全体の漏えいの防止」の表）が root を TRACE にして受け持つ。
  - `ApplicationSecretLeakIT` が通さない確かめは、もとの機能の結合テストへ移した: DSL に無い長い名前・変わった名前（表 6 の C24〜C28 `BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`、表 21 の C18〜C20 `BusinessDataWriteRequestLimitIT#longOrOddValueNamesLeaveNoTrace`）、22P02 の 400 と WARN（表 10 の C07 `AbstractBusinessDataReadIT#unreadableOtherValue`）、接続を拒む先の詳細の 503 と WARN（表 11 の C12 と C06）、参照先の接続を拒む先の3つの要求（表 3 の C22、表 15 の C15・C16 `BusinessDataReadTimeoutIT.ReferenceReads#refusedTarget`）、参照先の時間切れ・食い違いの WARN の数（表 15 の C04〜C06）、書き込みの診断の WARN のキー（表 22 の C05、表 23 の C07）、保存前の参照の確かめの WARN（表 23 の C16・C19・C20、表 27 の C12・C14・C15）。
  - 表は 27 枚・485 列のまま（外した列と足した列が同じ数）。目次の表 1 の列の数を、実際の 20 列に直した（前は 21 列と書いていた）。
- 3巡目 層の重なり（結合テストが同じ入力と結果を確かめる単体テストを消した）: `BusinessDataReadControllerTest` の 11 件（`#fieldErrors`・`#emptyFieldForUnknownNames`・`#rowWithoutKey`・`#purposeIsPassed`・`#viewKeepsTheOldShape`・`#definitionFailures`・`#referenceRowsRouting`・`#referenceDenied`・`#referenceInvalidValue`・`#referenceFailures`・`#referenceRowsBodyLimit`）と `BusinessDataWriteControllerTest` の 3 件（`#createWithoutKeyAndAccessLevel`・`#referenceRejectionBeforeSaving`・`#requiredReferenceDeadEnd`）を消し、その 23 列を外した（表 1・3・4・6・12〜15・17）。調べの報告で `BusinessDataReadControllerTest` はクラスごと消す区分だったが、同じ入力と結果を表明する IT が無いメソッド（`#definition`・`#rejections`・`#pageAndDetail`・`#requestsConvertToInputs`・`#needsAccessDenied`・`#bodyLimits`・`#unknownPurposeIs400`・`#referencesInTheResponse`・`#labelValueTypeInTheJson`・`#referenceFormatErrorComesFirst`）は残した。`BusinessDataWriteControllerTest` の消す区分のうち `#create`・`#updateAndDelete`・`#rejections` も同じ理由で残した。対応と理由は、各表の変換メモの「消した（3巡目 層の重なり）」「残した（3巡目 層の重なり）」に書いた。今は 27 枚の表・462 列（前は 485 列）。

---

### `POST /api/tables/definition`（定義の取得: 応答の形と用途）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C08 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者の権限]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマに READ（書き込みの補助権限なし） | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ スキーマに FULL と作成・削除の補助権限（書き込みの資格情報あり） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 参照先の表だけを NONE にした利用者 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ 参照の結合テストの既定の利用者（参照先の一部の表を読めない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[用途（purpose）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 省略 | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ VIEW |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ CREATE |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2.5 | **[VIEW・CREATE・UPDATE 以外の文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5.1 | 　└ 小文字で書いた用途 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5.2 | 　└ 前に空白の付いた用途 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5.3 | 　└ 空の文字 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5.4 | 　└ 用途に無い語（DELETE） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[表とカラムの形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 一覧・詳細の表示の別、NONE のカラム、password・バイナリ・json・長い文字のカラムを含む表 | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ REFERENCE の参照のカラム |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| IN | IN-3.3 | └ LOOKUP の参照のカラム |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| IN | IN-3.4 | └ 参照でないカラム | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ MySQL・MariaDB の bit(8)・空間の型のカラム |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.6 | └ 主キーの無い表 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.7 | └ ビュー |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ Controller を直接呼ぶ（サービスの結果を差し替える） | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ HTTP で呼ぶ（対象DB のコンテナ） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.3 | └ 参照の項目の応答の型（ReferenceFieldResponse）を JSON に直す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 応答を返す（HTTP では 200） | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-1.2 | └ 400 VALIDATION_FAILED（追加の項目は definitionChanged だけ） |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[応答の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 一覧・詳細のカラムが表示の別のとおりに並び、NONE のカラムが無い | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ password のカラムは masked が真 | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 検索の項目は検索できるカラムだけ（password・バイナリ・長い文字を外し、json は MariaDB だけ含む） | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ valueType（BINARY・BOOLEAN・DATETIME_TZ・OTHER）を付ける |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 主キー・hasPrimaryKey・既定の並べ替え・並べ替えできるカラム・rowLabelColumns | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ writeConfigured が偽 | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ writeConfigured が真 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ operations が LIST・DETAIL だけ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ operations に CREATE・UPDATE・DELETE を含む |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.10 | └ 検証の項目（formPart・required・nullable・choices・maxLength など）がすべてのカラムに付き、真偽値の項目は真偽値 | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ READ の利用者のカラムは入力できない値（required 偽・maxLength なし・choices 空・editableOnCreate 偽） | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.12 | └ 書ける利用者のカラムは required・nullable・maxLength・editableOnCreate が DSL と DB のとおり |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.13 | └ restrictionReason（NO_PRIMARY_KEY・VIEW）と view の印 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.14 | └ bit・空間の型は BINARY で、検索・並べ替えの対象にせず、一覧に値を出さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[参照の項目（reference）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ すべてのカラムの reference が null で、formPart は text |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ REFERENCE は kind REFERENCE と options を持ち、picker は無く、formPart は text |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ LOOKUP は picker（searchFields・listColumns）を持ち、formPart は lookup |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 参照でないカラムの reference は null |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ labelValueType を付ける（型の分からない選択肢では付けない） |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 読めない参照先は 200 の中で status が NO_PERMISSION |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-3.7 | └ NO_PERMISSION・TOO_MANY の JSON は kind と status だけ（options・picker が無い） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.8 | └ 用途を省いた応答は VIEW の応答と同じ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[サービスの呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 利用者の ID・表の問い合わせ・用途をサービスに渡す（省略は VIEW） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ サービスを呼ばない |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[値を伏せる]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 応答に行の値・読めない参照先の名前を出さない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataReadControllerTest#definition` [Unit] — VIEW の定義の応答の項目
- C03: `BusinessDataReadControllerTest#referencesInTheResponse` [Unit] — CREATE の参照の項目の写し（3巡目 伏せ字で、文字列の形の表明を消した）
- C04: `BusinessDataReadControllerTest#labelValueTypeInTheJson` [Unit] — 参照の項目の JSON の形（AVAILABLE・型なし・NO_PERMISSION・TOO_MANY）（3巡目 伏せ字で、文字列の形の表明を消した）
- C05: `BusinessDataReadControllerTest#unknownPurposeIs400`（小文字の create の場合） [Unit]
- C06: `BusinessDataReadControllerTest#unknownPurposeIs400`（DELETE の場合） [Unit]
- C07: `BusinessDataReadControllerTest#unknownPurposeIs400`（空の場合） [Unit]
- C08: `BusinessDataReadControllerTest#unknownPurposeIs400`（前に空白の付いた VIEW の場合） [Unit]
- C13: `AbstractBusinessDataReadIT#definitionShape` [IT-TC MySQL・MariaDB・PostgreSQL] — 表示の別・検索の項目・型（json の扱いは DB で分岐）
- C14: `AbstractBusinessDataReadIT#definitionValidationItems` [IT-TC MySQL・MariaDB・PostgreSQL] — 検証の項目と READ の利用者の値
- C15: `AbstractBusinessDataReadIT#detailRowCounts`（定義の restrictionReason の部分） [IT-TC MySQL・MariaDB・PostgreSQL] — 詳細の部分は詳細の表
- C16: `AbstractBusinessDataReadIT#bitsAndSpatial` [IT-TC MySQL・MariaDB・PostgreSQL]（PostgreSQL は assume で飛ばす。実際に流れるのは MySQL・MariaDB）
- C17: `AbstractBusinessDataWriteIT#definitionForWrites` [IT-TC MySQL・MariaDB・PostgreSQL] — 書ける利用者の定義
- C18: `AbstractReferenceReadIT#viewIsUnchanged` [IT-TC PostgreSQL]（段4で MySQL・MariaDB の子クラスでは assume で飛ばすようにした） — 用途の省略と VIEW の比較
- C19: `AbstractReferenceReadIT#unknownPurpose` [IT-TC MySQL・MariaDB・PostgreSQL]（MySQL・MariaDB は assume で飛ばす） — DELETE は 400
- C20: `AbstractReferenceReadIT#noPermissionAndLookup` [IT-TC MySQL・MariaDB・PostgreSQL] — 読めない REFERENCE と LOOKUP の picker
- C21: `BusinessDataAuthorizationApiIT.ReferenceReads#definitionStaysAt200` [IT-TC PostgreSQL] — 参照先の表を欠く利用者の定義

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C09（小文字の view。残す側は C05 の小文字の create）。`DefinitionRequest#toPurpose` は名前の完全一致で探すだけで、どちらも同じ枝で空になる。`@ValueSource` の値を1つ減らした。
- 重複候補: C06（Unit、Controller で DELETE を 400）と C19（`AbstractReferenceReadIT#unknownPurpose`、HTTP で DELETE を 400）は、入力が同じで層が違う。用途の検査は Controller でサービスを呼ぶ前に終わり、対象DB に依らない。HTTP の配線を確かめる価値は1回分あるため、段3で C19 を PostgreSQL の1回だけにした（MySQL・MariaDB の子クラスでは assume で飛ばす）。
- まとめた: C18（IT の VIEW と省略の比較）を段4で PostgreSQL の1回だけにした。用途の省略は Controller で VIEW に変わり、VIEW の定義は `ReferenceLookup#definitionReferences` が参照先を読まずに返す（対象DB を借りない）ため、製品に依らない。C02（Unit の VIEW の形）とは OU-3.1 が重なるが、層が違い、C18 は省略と VIEW の同一も見るため残した。
- 重複候補: C01 と C14 は OU-2.10・OU-2.11 が重なる（層は Unit と IT-TC）。C14 は実際の DB の型から作る検証の値を見るため IT の価値がある。消す候補ではない。
- 残した（まとめない）: C20 と C21。OU-3.6 が重なる。C21 は「参照先の表を NONE にした利用者」、C20 は既定の利用者で REFERENCE の値を読めない場合。C21 は認可の表の付け足し（AC1.3.1）で、C20 の方が OU が広い。C21 を消して C20 に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない（IN の利用者も違う）。
- DB に依らない確かめが3回流れる: C17（`AbstractBusinessDataWriteIT#definitionForWrites`）と C18・C19 は、定義の組み立ての確かめで、DB の型の写し以外は DB に依らない。C19 は段3で、C18 は段4で PostgreSQL だけにした。
- [要確認: C13 で「長い文字のカラム（memo）」が検索の項目から外れる理由（型か DSL の設定か）はテストのコードからは言い切れない。OU-2.3 の文はテストの表明の範囲で書いた。]
- 消した（3巡目 伏せ字）: C03（`#referencesInTheResponse`）と C04（`#labelValueTypeInTheJson`）の、選択肢・参照の項目の toString に値・ラベルを出さない表明（もとの OU-5.1）。本体の型ごとの toString の上書きを外したため。ほかの確かめは残る。
- [要確認: `BusinessDataWriteNotConfiguredIT` の定義の部分（writeConfigured 偽・operations に書き込みが無い）は、書き込みの設定が無いときの表に置いた。]
- 消した（3巡目 層の重なり）: C02（`BusinessDataReadControllerTest#viewKeepsTheOldShape`。VIEW ではすべてのカラムの reference が null で formPart が text）は C18（`AbstractReferenceReadIT#viewIsUnchanged`。用途の省略と VIEW の応答が同じで、すべての reference が null、参照のカラムの formPart が text）に含まれる。C10〜C12（`#purposeIsPassed`。用途をサービスに渡し、省略は VIEW）と、それだけが ◯ を持っていた行 IN-2.4（UPDATE）は、用途で応答が変わる IT に含まれる。VIEW と省略は C18（省略と VIEW の応答が同じで、参照の項目が無い）、CREATE は C20（`#noPermissionAndLookup`。参照の項目が出る）、UPDATE は「定義の取得: 参照の選択肢の読み取り」の表の C05・C06（`AbstractReferenceReadIT#longValuesAreLeftOut`。UPDATE で参照先の選択肢を読む）。サービスに渡す用途が違えば、これらの応答の参照の項目が変わる。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった `BusinessDataReadControllerTest` のうち、この表の次の列は消さなかった。どれも同じ入力と結果を表明する IT が無いため。
  - C01（`#definition`）: 主キー・hasPrimaryKey・既定の並べ替え・rowLabelColumns（OU-2.5）と、利用者の ID・表の問い合わせ・定義の識別をサービスに渡すこと（OU-4.1）。`primaryKeyColumns`・`hasPrimaryKey`・`defaultSort`・`rowLabelColumns` を見る IT は無い。
  - C03（`#referencesInTheResponse`）: REFERENCE の項目が picker を持たず formPart が text のまま（OU-3.2）、LOOKUP の項目が options を持たず一覧の列の operator が null、時差つき日時の labelValueType。C20 は NO_PERMISSION の REFERENCE と LOOKUP の picker の検索の項目、`BusinessDataConnectionUsageIT.References#labelValueTypeKeepsTheConnections`（「定義の取得: 対象DB の失敗と接続の数」の表の C18・C19）は STRING の labelValueType だけを見る。
  - C04（`#labelValueTypeInTheJson`）: 型の分からない選択肢で labelValueType を出さないことと、NO_PERMISSION・TOO_MANY の JSON が kind と status だけであること（OU-3.5・OU-3.7）。C20 と `AbstractReferenceReadIT#rowCountBoundaries` は options・picker が無いことだけを見る。
  - C05〜C08（`#unknownPurposeIs400`）: 小文字・空・前に空白の用途を送る IT が無く、400 の追加の項目が definitionChanged だけであること（OU-1.2）とサービスを呼ばないこと（OU-4.2）も IT は見ない（C19 は DELETE で 400 VALIDATION_FAILED だけを見る）。

### `POST /api/tables/definition`（定義の取得: 参照の選択肢の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[用途]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ CREATE | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ UPDATE |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[参照先の行の数（値が 10,000 字以下の行）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 199 行 | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 200 行 |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 201 行 |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 10,000 行 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 2,000 行（ラベルの長い行が 200 行） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 少数の行 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  | ◯ |
| IN | IN-3 | **[値とラベルの形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 10,000 字を超える値の行が混じる |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 値が 10,000 字ちょうど（基本面・補助面の文字） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ ラベルが 100 字・101 字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ ラベルが NULL |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ bigint の上下限・桁の長い小数 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 等しい値の重なり（同じ値・表記の違う小数） |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 大文字と小文字だけが違う値 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 引用符を含む値とラベル |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 先頭 100 字が同じラベル |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.10 | └ スクリプトの断片を含む値とラベル |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[参照先の表の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 主キーの1つの表 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 複合主キーの表 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.3 | └ 主キーの無い表 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.4 | └ ビュー |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.5 | └ 自分の表を指す参照（自己参照） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ AVAILABLE で options を返す | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| OU | OU-1.2 | └ TOO_MANY で options が無い |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[選択肢の中身]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 選択肢の数が行の数のとおり | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 並びの最初の値が決まった値 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 長い値の行は数える前に除く |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 10,000 字の値を切らずに返す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ ラベルを 100 字で切る |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.6 | └ NULL のラベルの選択肢は最後 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 数の桁を失わない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ 等しい値は並びの最初のラベルの1つにまとめる |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ 大文字と小文字の違う値は別の選択肢 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 値とラベルを書き換えずに読む |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |
| OU | OU-2.11 | └ 先頭 100 字が同じラベルは値の順 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.12 | └ 参照でないカラムの reference は null | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `AbstractReferenceReadIT#rowCountBoundaries`（199 行の場合。参照でないカラムの null も同じメソッド） [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `AbstractReferenceReadIT#rowCountBoundaries`（200 行の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `AbstractReferenceReadIT#rowCountBoundaries`（201 行の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractReferenceReadIT#rowCountBoundaries`（10,000 行の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractReferenceReadIT#longValuesAreLeftOut`（長い値を除いて 200 行の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractReferenceReadIT#longValuesAreLeftOut`（長い値を除いて 201 行の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `AbstractReferenceReadIT#lengthBoundaries` [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractReferenceReadIT#typedValues` [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `AbstractReferenceReadIT#duplicates` [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractReferenceReadIT#shapes`（引用符の名前と値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractReferenceReadIT#shapes`（複合主キー） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractReferenceReadIT#shapes`（主キーの無い表） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractReferenceReadIT#shapes`（ビュー。199 行） [IT-TC MySQL・MariaDB・PostgreSQL]
- C14: `AbstractReferenceReadIT#shapes`（自己参照） [IT-TC MySQL・MariaDB・PostgreSQL]
- C15: `AbstractReferenceReadIT#samePrefixOrder` [IT-TC MySQL・MariaDB・PostgreSQL]
- C16: `AbstractReferenceReadIT#longLabelsSort` [IT-TC MySQL・MariaDB・PostgreSQL] — メモリ不足にならずに TOO_MANY
- C17: `AbstractReferenceReadIT#untrustedValues` [IT-TC MySQL・MariaDB・PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 と C05。「200 行で AVAILABLE」が重なる。C05 は長い値の行を除いてから数える点を足しているため、C02 の OU は C05 にほぼ含まれる。ただし C02 は並びの最初の値も見る。1つの参照先に長い値の行を混ぜて1列にする形は、入力のデータを変えて流れるケースを減らすもので、データだけが違う同じ形のテストを引数の組にする形（共通の決まりの 1）に当たらない。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない。
- 残した（まとめない）: C03 と C06、C04・C16。「TOO_MANY で options なし」が重なる（入力は 201 行・長い値を除いて 201 行・10,000 行・2,000 行の長いラベル）。C04（10,000 行）は C03（201 行）の境界の外側を太く確かめるだけで、分岐は同じ。C16 は並べ替えのメモリの確かめが目的で、OU に表れない価値がある。C04 を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない。
- 表の外の重なり: `AbstractReferenceReadIT#countStates`（ReferenceLookup の表）は同じ参照先（200・201・199・10,000 行）を確かめの口で数える。定義の取得が同じ数え方を使うかはテストのコードから言い切れない [要確認: 定義の取得と countState が同じ文を使うか]。残した（まとめない）: 同じ文を使うとしても、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- すべて3種類の DB で流れる。照合順序・文字の長さの関数は DB ごとに違うため、DB ごとに流す価値がある（重複ではない）。

### `POST /api/tables/definition`（定義の取得: 対象DB の失敗と接続の数）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C05 | C06 | C07 | C08 | C10 | C12 | C13 | C14 | C16 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[参照元の表の参照の数と種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 参照なし |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ REFERENCE が1つ（LOOKUP があってもよい） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-1.3 | └ REFERENCE が3つ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ REFERENCE が5つ |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 同じ参照先への REFERENCE が2つ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.6 | └ LOOKUP だけ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 業務データの普通の表（参照の数を問わない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[用途]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 省略 |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ VIEW |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ CREATE | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |
| IN | IN-2.4 | └ UPDATE |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[対象DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正常 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ 参照先が遅い（文の上限の 5 秒を超える） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 全体の上限を 2 秒にした起動で、参照先が遅い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 参照先のラベルのカラムが対象DB に無い（DSL との食い違い） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 応答しない対象DB |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 対象DB の設定が無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.7 | └ 接続を拒む番号 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ HTTP で呼ぶ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.2 | └ 503 BUSINESS_TARGET_DB_TIMEOUT | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 409 BUSINESS_TARGET_DB_MISMATCH |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[時間（上限の側だけ）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 約 5 秒（4 秒以上、10 秒未満） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 約 2 秒（1.5 秒以上、4.5 秒未満） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 8 秒未満 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 5 秒未満 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[接続と文の数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 内部DB の同時の最大が 1 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-3.2 | └ 対象DB を借りない（参照先の文が 0） |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  |  |
| OU | OU-3.3 | └ 対象DB を1回だけ借りる |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 対象DB を借りるときと借りている間に内部DB を借りず、応答の後にどちらも返している |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-3.5 | └ 参照先の文の数が参照先の表の数（同じ参照先は1つ。MySQL の一般ログ） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.6 | └ 対象DB を待つ間に内部DB を持たない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ 参照の項目が AVAILABLE で labelValueType が付く |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-4 | **[漏らさない]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 応答に接続先・ユーザー名・パスワード・例外の文が無い | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ ログにドライバーの例外の文・対象DB に無いカラムの名前・パスワードが無い | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 参照先を読めなかったことをログに出す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 参照先の読み取りの診断の WARN と変換の WARN が1行ずつで、どちらも exception を持たず、診断の WARN は決めたキーの中だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-5 | **[その後]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 時間切れの後の次の定義の取得は対象DB を読める | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C04: `BusinessDataReadTimeoutIT.ReferenceReads#slowTarget` [IT-TC PostgreSQL]（2巡目 段1で3種類の DB から PostgreSQL だけにした）
- C05: `BusinessDataReadTimeoutIT.ReferenceReads#narrowedByTheTotal` [IT-TC PostgreSQL]（2巡目 段1で PostgreSQL だけにした）
- C06: `BusinessDataReadTimeoutIT.ReferenceReads#mismatch` [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `BusinessDataReadTimeoutIT.ReferenceReads#silentTarget`（CREATE の部分） [IT-TC PostgreSQL]（2巡目 段1で、C09 の OU-3.6 の確かめを足した）
- C08: `BusinessDataReadTimeoutIT.ReferenceReads#silentTarget`（用途を省いた部分。対象DB に接続しない） [IT-TC PostgreSQL]
- C10: `BusinessDataConnectionUsageIT.References#connectionsPerDefinition`（参照なし・CREATE） [IT-TC PostgreSQL・MySQL]
- C12: `BusinessDataConnectionUsageIT.References#connectionsPerDefinition`（参照3つ・UPDATE） [IT-TC PostgreSQL・MySQL]
- C13: `BusinessDataConnectionUsageIT.References#connectionsPerDefinition`（参照5つ・CREATE） [IT-TC PostgreSQL・MySQL]
- C14: `BusinessDataConnectionUsageIT.References#connectionsPerDefinition`（同じ参照先へ2つ・CREATE） [IT-TC PostgreSQL・MySQL]
- C16: `BusinessDataConnectionUsageIT.References#connectionsPerDefinition`（参照5つ・VIEW） [IT-TC PostgreSQL・MySQL]
- C18: `BusinessDataConnectionUsageIT.References#labelValueTypeKeepsTheConnections`（参照1つ） [IT-TC PostgreSQL・MySQL]
- C19: `BusinessDataConnectionUsageIT.References#labelValueTypeKeepsTheConnections`（LOOKUP だけ） [IT-TC PostgreSQL・MySQL]
- C20: `BusinessDataConnectionUsageIT.Requests#connectionsPerRequest`（DEFINITION・PostgreSQL） [IT-TC PostgreSQL]
- C21: `BusinessDataReadTimeoutIT.Reads#unavailableTargets`（設定の無いアプリで定義を取る部分） [IT-TC PostgreSQL]
- C22: `BusinessDataReadTimeoutIT.ReferenceReads#refusedTarget`（定義の取得の部分。UPDATE） [IT-TC PostgreSQL]（3巡目 伏せ字で足した。もとの `BusinessDataSecretLeakIT.ReferenceReads#nothingLeaks`（参照先の失敗の表の C13）の接続を拒む先の定義の取得を移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C11（参照1つ・CREATE）と C15（LOOKUP だけ・CREATE）。残す側は C18・C19（`labelValueTypeKeepsTheConnections`）。同じ参照元・同じ用途・同じ2つの DB で、C18・C19 は C11・C15 の OU（200・内部DB の同時の最大・対象DB の貸し出しの回数・借りるときと借りている間の内部DB・返したこと・文の数）をすべて確かめ、OU-3.7 を足す。C11・C15 にだけあった対象DB の同時の最大は、貸し出しが 0 回か 1 回のため、貸し出しの回数から決まる。`connectionsPerDefinition` の `cases()` から2行を外した。
- 消した（2巡目 段1）: C09（`BusinessDataConnectionUsageIT.References#silentTargetHoldsNoInternalConnection`）は C07（`BusinessDataReadTimeoutIT.ReferenceReads#silentTarget`）に含まれる。どちらも応答しない対象DB に CREATE の定義を取って 503 UNAVAILABLE になる同じ IN で（参照元の表の参照の数は、対象DB を借りる段で失敗するため結果に効かない）、C09 にだけあった OU-3.6（対象DB を待つ間に内部DB を持たない）を C07 に足した（時間切れの親 `AbstractBusinessDataTimeoutIT` の応答しない対象DB へ向けたアプリに、接続を数える部品を足した）。C09 のための応答しない対象DB へ向けたアプリ（`References` の中で1つ）も無くなった。
- 消した: C17（参照5つ・用途の省略。残す側は C16 の参照5つ・VIEW）。用途の省略は Controller の `DefinitionRequest#toPurpose` で VIEW に変わり、その後は C16 と同じ道を通る。省略を VIEW としてサービスに渡すことは定義の取得（応答の形と用途）の表の C10（Unit）が、HTTP で省略と VIEW の応答が同じことは同じ表の C18（IT）が確かめている。`cases()` から1行を外した。
- 残した（まとめない）: C08（設定のあるアプリで用途を省けば対象DB に接続しない）と C21（設定の無いアプリで定義は 200）。どちらも「定義の VIEW は対象DB に触れない」を別の入口から見る（OU-1.1 だけの確かめで、C16 の接続の数の確かめに近い）が、IN が違う（C08 は応答しない対象DB、C21 は設定の無いアプリ）。どちらも他方に含まれず、1つのメソッドにすると流れるケースの数が減る。段4のクラスのまとめで、どちらも `BusinessDataReadTimeoutIT` の中で使い回すアプリ（応答しない対象DB へ向けたアプリ・設定の無いアプリ）で流すようにした。
- C01〜C03 の Unit と C04〜C06 の IT は、コードの写しの部分（503・409 と code）が重なる。IT は実際の時間切れ・食い違いを起こすため価値がある。C06 は3種類の DB で流れる（食い違いの SQLState・業者の番号の写しは製品ごとに違う）。
- 1つの製品にした（2巡目 段1）: C04・C05 を PostgreSQL だけにした（依頼者の受け入れた読み方: 製品で違うのはドライバーの文の上限の例外の当たり方で、道ごとの違いではない）。参照先の読み取りは一覧と同じ `RowSqlExecutor#search` と `RowSqlFailureClassifier#classify` を通り、ドライバーの文の上限の例外は、同じ形のビュー（眠る関数を列に置く）で一覧の `BusinessDataReadTimeoutIT.Reads#slowQueries`（3種類の DB。「検索と詳細: 対象DB の失敗・時間切れ・接続と文の数」の表の C02）が確かめる。OU-4.2（ドライバーの例外の文がログに出ない）も `Reads#slowQueries` で3種類の DB に移した。残りの時間で文の上限を絞る計算（`ReferenceReadDeadline`）は製品に依らない。
- 足した（3巡目 伏せ字）: C22（`ReferenceReads#refusedTarget` の定義の取得の部分）。もとは `BusinessDataSecretLeakIT.ReferenceReads#nothingLeaks`（参照先の失敗の表の C13）の一連の要求の中で、接続を拒む番号への定義の取得（UPDATE）の 503 UNAVAILABLE と、失敗ごとの診断の WARN と変換の WARN の数を見ていた。移すときに、参照元をもとの `src_api` から時間切れのクラスの参照元（REFERENCE と LOOKUP を1つずつ）に替えた。もとは TRACE を有効にしていたが、C22 は TRACE にせず、応答の本文の漏えい（もとの OU-3.1）は見ない（値と接続先がログ・応答に出ないことは `ApplicationSecretLeakIT.BusinessData`（architecture.md の「アプリ全体の漏えいの防止」の表） が受け持つ）。検索とラベルの1件読みの部分は参照先の失敗の表の C15・C16。
- 重複候補（3巡目 伏せ字）: C22 と C07（応答しない対象DB の CREATE）は、どちらも定義の取得の 503 UNAVAILABLE。対象DB の状態（接続を拒むか、応答しないか）と見る OU（WARN の数か、時間と内部DB か）が違うため、重複ではない。
- 消した（3巡目 層の重なり）: C01〜C03（`BusinessDataReadControllerTest#definitionFailures`。サービスが返す TIMEOUT・UNAVAILABLE・MISMATCH を 503 TIMEOUT・503 UNAVAILABLE・409 MISMATCH の既存の code に写す）と、それだけが ◯ を持っていた行 IN-4.1〜IN-4.3 は、C04（`BusinessDataReadTimeoutIT.ReferenceReads#slowTarget`。503 BUSINESS_TARGET_DB_TIMEOUT）・C07・C22（`#silentTarget`・`#refusedTarget`。503 BUSINESS_TARGET_DB_UNAVAILABLE）・C06（`#mismatch`。409 BUSINESS_TARGET_DB_MISMATCH）に含まれる。Unit の用途は UPDATE で、IT の C04・C06・C07 は CREATE、C22 は UPDATE。Controller の写し（`toException`）は用途に依らない。上の「消した: C17」の行で用途の省略を確かめるとした C10（Unit）も消した。省略と VIEW の応答が同じことは、「定義の取得: 応答の形と用途」の表の C18 が受け持つ。

### `POST /api/tables/rows/search`（一覧と検索: 値と条件）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検索の条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 条件なし | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.2 | └ 部分一致に % ・ _ ・ ! を含む値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 部分一致にバックスラッシュを含む値 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 部分一致に引用符・セミコロン・-- ・改行・バッククォートを含む値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 等しい: 整数のカラム |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 範囲: bigint の下限だけ・上限だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 範囲: decimal(38,10) の上下限に同じ値 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 選択: 真偽値の true・false |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 範囲: 日付・日時（マイクロ秒） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 等しい: OTHER の型（PostgreSQL は uuid、MySQL・MariaDB は enum） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 等しい: 名前に記号を含むカラム |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 等しい: SQL の断片を含む値 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ 等しい: 時差つき日時（時差なし・Z・+09:00 の3つの書き方） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ 等しい: PostgreSQL の timetz |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.15 | └ 等しい: OTHER の型の主キー |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[表と行の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 普通の表 | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 長い文字の値（100 字ちょうど・100 字を超える）を持つ行 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 日時の型の桁（0・3・6 桁）と読めない値（PostgreSQL の infinity・24:00、MySQL・MariaDB のゼロ日付・838 時間）の表 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ MySQL・MariaDB のゼロ日付・838 時間の値の表 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ MySQL・MariaDB の tinyint を真偽値として読む表で、0・1 のほかの値を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 主キーの無い表 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.7 | └ 対象DB に無い表・カラムを DSL に持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ Controller を直接呼ぶ（サービスの結果を差し替える） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ HTTP で呼ぶ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 で、当たる行が決まったとおり |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |
| OU | OU-1.2 | └ 200 で 0 件 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 409 BUSINESS_TARGET_DB_MISMATCH |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-2 | **[行の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 長い文字を 100 コードポイントで切り、truncatedColumns に入れる（ちょうどは入れない） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 時差つきの値を UTC の書き方で返す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ timetz は DB の時差のまま返し、比べるのは UTC にそろえる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 読めない値があっても一覧は失敗しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.5 | └ READ_CONVERSION の警告を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.6 | └ READ_CONVERSION の警告を出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.7 | └ 主キーの無い行の key は null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.8 | └ page・size・total・items（key・truncatedColumns）を写す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 応答の本文に DSL の名前（無いカラム・スキーマ）を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataReadControllerTest#pageAndDetail`（一覧の部分） [Unit]（3巡目 伏せ字で、文字列の形の表明を消した）
- C03: `AbstractBusinessDataReadIT#truncation`（一覧の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractBusinessDataReadIT#containsIsLiteral`（% ・ _ ・ ! の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractBusinessDataReadIT#containsIsLiteral`（バックスラッシュの場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractBusinessDataReadIT#containsIsLiteral`（引用符・改行などの場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `AbstractBusinessDataReadIT#typedConditions`（整数の等しい） [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractBusinessDataReadIT#typedConditions`（bigint の範囲） [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `AbstractBusinessDataReadIT#typedConditions`（decimal の範囲） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractBusinessDataReadIT#typedConditions`（真偽値の選択） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractBusinessDataReadIT#typedConditions`（日付・日時の範囲） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractBusinessDataReadIT#typedConditions`（OTHER の等しい） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractBusinessDataReadIT#typedConditions`（記号の名前のカラム） [IT-TC MySQL・MariaDB・PostgreSQL]
- C14: `AbstractBusinessDataReadIT#typedConditions`（SQL の断片の値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C15: `AbstractBusinessDataReadIT#zonedValues` [IT-TC MySQL・MariaDB・PostgreSQL] — 3つの書き方をループで同じ表明（1列にまとめた）
- C16: `AbstractBusinessDataReadIT#timeWithTimeZone` [IT-TC MySQL・MariaDB・PostgreSQL]（MySQL・MariaDB は assume で飛ばす。実際は PostgreSQL だけ）
- C17: `AbstractBusinessDataReadIT#temporalDigitsAndUnreadableCells`（一覧の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C18: `AbstractBusinessDataReadIT#unreadableStoredValues`（一覧の部分） [IT-TC MySQL・MariaDB]（PostgreSQL は assume で飛ばす）
- C19: `AbstractBusinessDataReadIT#booleanTinyint`（一覧の部分） [IT-TC MySQL・MariaDB]（PostgreSQL は assume で飛ばす）
- C20: `AbstractBusinessDataReadIT#otherKey`（検索の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C21: `AbstractBusinessDataReadIT#detailRowCounts`（主キーの無い表の一覧の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C22: `AbstractBusinessDataReadIT#mismatch` [IT-TC MySQL・MariaDB・PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C17 と C18。MySQL・MariaDB で「ゼロ日付・838 時間の値があっても一覧が失敗しない」を別の表（日時の型の表と古い値の表）で確かめる。C18 は READ_CONVERSION の警告が出ないことも見るため OU が広い。C17 の MySQL・MariaDB の分岐（読めない値の部分）を消して C18 に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない。製品ごとの値の写しを通るため、共通の決まりの 5 にも当たらない。詳細の表でも同じ組が重なる。
- 重複候補: C02（Unit、主キーの無い行の key が null）と C21（IT、主キーの無い表の一覧の key が null）は同じ IN・OU の組（層は Unit と IT-TC）。IT は実際の DB の主キーの無い表から作るため価値がある。Unit の側は toString の形（key=none）も見ていた（3巡目 伏せ字で消した。今は IN・OU の組が同じで、層だけが違う）。消す候補ではない。
- 消した（3巡目 伏せ字）: C01 の、応答と行の toString に値を出さない表明（もとの OU-2.9）と、C02 の、行の toString に `key=none` と出る表明。本体の型ごとの toString の上書きを外したため。
- 重複候補: C14（SQL の断片の値で 0 件）は、書き込みの表の `AbstractBusinessDataWriteIT#injection` と `AbstractReferenceWriteIT#valuesAreNotSql` と同じ「値はバインドする」の確かめで、API が違う。重複ではない。
- C04〜C06 は参照先の検索の `AbstractReferenceReadIT#containsEscapes` と同じ「部分一致の記号を文字として扱う」の確かめ。API が違い、エスケープの部品を共有しているかはテストのコードから言い切れない [要確認: 業務データの検索と参照先の検索が同じエスケープの部品を使うか]。残した（まとめない）: 同じ部品を使うとしても、API が違い、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C15 は書き込みの表の `AbstractBusinessDataWriteIT#zonedValues` と書き方の組が同じ（3つの書き方）。読み取りと書き込みの別の分岐のため重複ではない。
- すべての IT は3種類の DB で流れる。条件の型の束ね方は DB ごとに違うため、DB ごとに流す価値がある。
- 消した（3巡目 層の重なり）: C02（`BusinessDataReadControllerTest#rowWithoutKey`。主キーの無い行の key は null）は C21（`AbstractBusinessDataReadIT#detailRowCounts` の主キーの無い表の一覧。どの行の key も null）に含まれる（上の重複候補に挙げた組）。IN・OU の行は C21 が ◯ を持つため残る。
- 残した（3巡目 層の重なり）: C01（`#pageAndDetail` の一覧の部分。詳細の部分は「POST /api/tables/rows/get（詳細）」の表の C01）。page と size をそのまま写すこと（OU-2.8）と、詳細の 200 の応答が definitionChanged（真）を写すことを表明する IT が無い。definitionChanged を見る IT は `BusinessDataRequestLimitIT#valueLength` の 400 だけで、一覧の page・size の値を見る IT も無い。

### `POST /api/tables/rows/search`（一覧と検索: 並べ替えとページ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[並べ替え]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 指定なし（既定） |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-1.2 | └ 文字のカラムの昇順 | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 文字のカラムの降順 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 名前に記号を含むカラムの降順 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 数のカラムの昇順 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.6 | └ 10,000 字の文字のカラムの昇順 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 10,000 字の文字のカラムの降順 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 先頭 100 字が全行で同じ 10,000 字の値のカラムの昇順 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[行]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ NULL を含む5行 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 複合主キーの25行 |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 10,000 字の漢字の値の 1,000 行 |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.4 | └ 3行 |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[ページ]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 件数 20 の1・2ページ目（2ページ目は端数） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 件数 20 で最後を超えたページ |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 件数 100 の1ページ目 |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |
| IN | IN-3.4 | └ 件数 100 の最後のページ（OFFSET 900） |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-3.5 | └ ページの番号 1,000,000 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.6 | └ ページの番号 1,000,001 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.2 | └ 400 VALIDATION_FAILED（fieldErrors なし） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[並び]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 昇順で NULL は最後 | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 降順で NULL は最初 |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ すべての行を返す |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 並びが並べ替えの値のとおり |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2.5 | └ 先頭 100 字が同じ値は主キーの昇順 |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[ページ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ total と items の数が決まったとおり |  |  |  | ◯ |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-3.2 | └ ページの間で行が重ならない |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 最後を超えたページは items が空で total を返す |  |  |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 読む行は全体の件数を超えない |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `AbstractBusinessDataReadIT#nullOrdering`（昇順） [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `AbstractBusinessDataReadIT#nullOrdering`（降順） [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `AbstractBusinessDataReadIT#nullOrdering`（記号の名前のカラムの降順） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractBusinessDataReadIT#pages`（ページの部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractBusinessDataReadIT#pages`（件数 100 の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractDeepPageSortIT#sortsLongTextAscending` [IT-TC MySQL・MariaDB・PostgreSQL]（`Mysql`・`Mariadb`・`Postgres` の子クラス）
- C07: `AbstractDeepPageSortIT#sortsLongTextDescending` [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractDeepPageSortIT#sharedHeadFallsBackToPrimaryKey` [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `BusinessDataRequestLimitIT#pageBoundary`（1,000,000 の場合） [IT-TC PostgreSQL]
- C10: `BusinessDataRequestLimitIT#pageBoundary`（1,000,001 の場合） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 の「最後を超えたページは空で total を返す」と C09（ページの番号 1,000,000 は空で total を返す）は OU-3.3 が重なる。C09 の目的は番号の上限の境界で、IN が違う。重複ではない。
- 重複候補: C10（1,000,001 は 400）は、読み取りの監査の表の `AbstractBusinessDataReadIT#rejectionsBeforeTheDatabaseLeaveNoAudit` が 400 の引き金として同じ要求を送っている。目的（監査に残らない）が違うため重複ではない。
- `AbstractDeepPageSortIT` は MySQL の並べ替えの領域の不足を直した確かめ（不具合の再現のテスト）で、3種類の DB で流れる。並べ替えの式は DB ごとに違うため、DB ごとに流す価値がある。消す候補ではない。

### 読み取りの API 3本（定義・検索・詳細）: 入力の誤り・DSL に無い名前・本文の上限

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C08 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[API]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 定義 `/api/tables/definition` | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 検索 `/api/tables/rows/search` | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 詳細 `/api/tables/rows/get` | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ DSL に無いスキーマの名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ DSL に無い表の名前 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ DSL に無い並べ替えのカラム |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.6 | └ DSL に無い検索のカラム |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2.7 | └ 主キーに DSL に無いカラムを足す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2.8 | └ 複合主キーのカラムが足りない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ DSL が適用されていない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 検索の値が 1,000 字 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 検索の値・主キーの値が 1,001 字 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.12 | └ 本文がちょうど 64 KB |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 本文が 64 KB と 1 バイト |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ 本文が 64 KB と 1 バイトで、検索の値も型として読めない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ 今と違う定義の識別を付ける |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-3 | **[名前の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 記号（引用符・セミコロン・バッククォート・改行・--）・SQL の断片・相対パス・後ろの空白を含む | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-3.2 | └ 数万字の長い名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |
| IN | IN-3.3 | └ DSL にある普通の名前 |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ HTTP（PostgreSQL の環境1つ。DSL が適用されていないアプリも1つ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ HTTP（3種類の DB の子クラス） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ HTTP（PostgreSQL） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-4.5 | └ HTTP（PostgreSQL）で TRACE のログを有効にする |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.6 | └ 設定の部品（BusinessDataWebConfig）を直接見る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 400 VALIDATION_FAILED と fieldErrors |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400（code は確かめない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 404 BUSINESS_TABLE_NOT_FOUND | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 404 BUSINESS_DSL_NOT_APPLIED |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 413 PAYLOAD_TOO_LARGE |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[誤りの中身]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ fieldErrors は field と reason だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ DSL に無い名前は field を空にするか返さず、本文が小さい |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.3 | └ reason が INVALID_VALUE |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ reason が KEY_MISMATCH |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ definitionChanged を付ける |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 本文に入れた値・名前を返さない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3 | **[対象DB・ログ・設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 対象DB の接続を一度も借りない（正しい要求では1回借りる） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ TRACE の呼び出しの追跡が出ていて、ログに名前が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.3 | └ 定義・検索の道と、詳細の 64 KB の上限を決めている |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C03: `BusinessDataUnknownNamesIT#unknownNamesAreRejectedBeforeTheTargetDatabase`（スキーマの名前） [IT-TC PostgreSQL]（名前10種はループ。段3で3種類の DB から PostgreSQL だけにした）
- C04: `BusinessDataUnknownNamesIT#unknownNamesAreRejectedBeforeTheTargetDatabase`（表の名前） [IT-TC PostgreSQL]
- C05: `BusinessDataUnknownNamesIT#unknownNamesAreRejectedBeforeTheTargetDatabase`（並べ替えのカラム） [IT-TC PostgreSQL]
- C06: `BusinessDataUnknownNamesIT#unknownNamesAreRejectedBeforeTheTargetDatabase`（検索のカラム） [IT-TC PostgreSQL]
- C07: `BusinessDataUnknownNamesIT#unknownNamesAreRejectedBeforeTheTargetDatabase`（主キーのカラム） [IT-TC PostgreSQL]
- C08: `BusinessDataUnknownNamesIT#noDslIsRejected` [IT-TC PostgreSQL]
- C14: `AbstractBusinessDataReadIT#partialKey` [IT-TC PostgreSQL]（段4で `oddKeyValues` から分け、MySQL・MariaDB の子クラスでは assume で飛ばす）
- C15: `BusinessDataRequestLimitIT#bodyBoundary`（検索の 64 KB ちょうど） [IT-TC PostgreSQL]
- C16: `BusinessDataRequestLimitIT#bodyBoundary`（検索の 1 バイト超え） [IT-TC PostgreSQL]
- C17: `BusinessDataRequestLimitIT#bodyBoundary`（定義の 1 バイト超え） [IT-TC PostgreSQL]
- C18: `BusinessDataRequestLimitIT#bodyBoundary`（詳細の 1 バイト超え） [IT-TC PostgreSQL]
- C19: `BusinessDataRequestLimitIT#payloadTooLargeComesFirst` [IT-TC PostgreSQL]
- C20: `BusinessDataRequestLimitIT#valueLength`（検索の値 1,000 字） [IT-TC PostgreSQL]
- C21: `BusinessDataRequestLimitIT#valueLength`（検索の値 1,001 字） [IT-TC PostgreSQL]
- C22: `BusinessDataRequestLimitIT#valueLength`（主キーの値 1,001 字） [IT-TC PostgreSQL]
- C23: `BusinessDataReadControllerTest#bodyLimits` [Unit]
- C24: `BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`（長い名前の検索のカラム） [IT-TC PostgreSQL]（3巡目 伏せ字で足した。C24〜C28 は、もとの C09〜C13 `BusinessDataSecretLeakIT.Reads#unknownNamesLeaveNoTrace` を移したもの）
- C25: `BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`（記号の名前の検索のカラムと並べ替え） [IT-TC PostgreSQL]
- C26: `BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`（長い名前の並べ替え） [IT-TC PostgreSQL]
- C27: `BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`（長い名前の主キーのカラム） [IT-TC PostgreSQL]
- C28: `BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`（記号の名前の主キーのカラム） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（DB に依らない確かめを3回流していた）: C03〜C08 の `BusinessDataUnknownNamesIT` の MySQL・MariaDB の回。DSL に無い名前と DSL の無いことは、`TableAccessResolver` の照合と `SearchRequestValidator` の検証で、対象DB の接続を借りる前（SQL を組み立てる前）に拒む（テスト自身が借りた回数 0 を確かめている）。製品で分かれる方言・SQL・例外の写しを通らないため、段3で PostgreSQL の環境1つだけにした（`@EnumSource` をやめ、アプリは 6 つから 2 つになった）。
- 残した（まとめない）: C05・C06・C07 と C09〜C13。DSL に無い名前の並べ替え・検索・主キーのカラムで 400 になる点が重なる。前者は対象DB に届かないこと、後者は応答とログに名前が出ないことを見る。OU が違い、同じ要求に両方の表明を付けて前者を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない（C09〜C13 は段4で漏えいの4クラスをまとめた `BusinessDataSecretLeakIT` の `Reads` に移した。機能ごとの `SecretLeakIT` の確かめ）。3巡目 伏せ字で、C09〜C13 を C03〜C08 と同じクラスの C24〜C28 へ移した。同じクラスになったが、確かめる OU（対象DB に届かないことと、応答とログに名前が出ないこと）は分かれたまま。
- 移した（3巡目 伏せ字）: C09〜C13 は `BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`（C24〜C28）へ移した。`BusinessDataSecretLeakIT` を消したため。入力（長い名前・記号の名前の検索・並べ替え・主キーのカラムの5つの要求）と確かめ（どれも 400、応答に名前が写らず 4,000 字未満で fieldErrors を持つ、TRACE の追跡が出ていてログに名前が無い）は変えていない。アプリは、DSL を適用したこのクラスのアプリ（見本のスキーマの `item` は同じ）に替えた。TRACE は要求の間だけ有効にする（もとと同じ）。
- 重複候補: C01（Unit）と C02（Unit）は、Controller の写しの確かめ。IT の C09 などが実際の 400 の本文の形を見ているが、Unit の側は fieldErrors の形（field と reason だけ）を直接見る。層が違い、消す候補ではない。
- まとめた: C14（主キーの片方だけで 400 KEY_MISMATCH）を段4で `partialKey` に分け、PostgreSQL の1回だけにした。`BusinessDataReadService#get` は、対象DB を借りる前に `SearchRequestValidator#validateKey` で主キーの名前を DSL の主キーと照らすため、製品に依らない。
- 残した: C23（設定の部品の道と上限）。IT の C16〜C18 は3本の道で 1 バイト超えが 413 になることを確かめ、既定の上限（1MB）より小さい道ごとの上限があることは示すが、詳細の道の上限がちょうど 64 KB であること（64 KB ちょうどを受け付けること）は検索の道（C15）でしか確かめていない。C23 は詳細の道の `maxBytes` が 65,536 であることを言い切るため、IT に含まれない。
- 重複候補: C19（本文の超えと型の誤りが重なれば 413 が先）は、書き込みの上限の表の `BusinessDataWriteRequestLimitIT#createBodyBoundary`（作成の本文の超えと型の誤り）と同じ判定の順の確かめで、道が違う。本文の上限は道ごとに設定するため、重複ではない。
- 消した（3巡目 層の重なり）: C01（`BusinessDataReadControllerTest#fieldErrors`）・C02（`#emptyFieldForUnknownNames`）と、それだけが ◯ を持っていた行 IN-2.1・IN-2.2・IN-4.1 は IT に含まれる。C01（サービスの項目の誤りを field と reason だけの fieldErrors と definitionChanged にし、入れた値を返さない）は C21（`BusinessDataRequestLimitIT#valueLength`。fieldErrors がちょうど field と reason の1件、definitionChanged、本文に値が無い）に含まれる。Controller の `BusinessDataFieldErrors#of` は definitionChanged を真偽に依らずそのまま載せるため、Unit の偽と IT の真は同じ道を通る。C02（DSL に無い長い名前の誤りは field が空で、本文が小さい）は C24〜C28（`BusinessDataUnknownNamesIT#longOrOddNamesLeaveNoTrace`。長い名前・記号の名前で 400、fieldErrors を持ち、本文に名前が無く 4,000 字未満）に含まれる。field を空にするのはサービスの側の判定で、domain の `SearchRequestValidatorTest`（単体テスト）が DSL に無い名前で field が空の NOT_ALLOWED を確かめる。
- 残した（3巡目 層の重なり）: C23（`#bodyLimits`）。定義と詳細の道でちょうど 64 KB を受け付けることを表明する IT が無い（C17・C18 は 1 バイト超えの 413 だけ。上の「残した: C23」の行のとおり）。

### `POST /api/tables/rows/get`（詳細）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[主キー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 整数の主キーで1行に当たる | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 複合主キーで、/ % ? # 空白 引用符を含む値 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ OTHER の型の主キー |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 当たる行の無い主キー（表） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ ビューの主キーで0行 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ ビューの主キーで2行 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ 主キーの無い表 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[行の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ bigint の上下限・decimal(38,10)・真偽値・日付・日時・時差つき日時・OTHER・記号や大文字小文字の混じる名前のカラム |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ NULL と空の文字 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ password・バイナリ・NONE のカラム |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 10,000 字ちょうど・10,000 字を超える長い文字 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 日時の型の桁（0・3・6 桁）と読めない値（PostgreSQL の infinity・24:00、MySQL・MariaDB のゼロ日付・838 時間） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ MySQL・MariaDB のゼロ日付・838 時間（別の古い値の表） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ MySQL・MariaDB の tinyint の 0・1・NULL |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ MySQL・MariaDB の tinyint の 0・1 のほかの値 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 普通の値 | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-3 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ Controller を直接呼ぶ（サービスの結果を差し替える） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ HTTP |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 404 BUSINESS_ROW_NOT_FOUND |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-1.3 | └ 409 BUSINESS_ROW_NOT_UNIQUE |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 409 BUSINESS_ROW_OPERATION_NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.5 | └ 409 BUSINESS_TARGET_DB_MISMATCH |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 値を桁を失わずに文字で返す（時差つきは UTC） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ NULL は null、空の文字は空で返す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ password・バイナリ・NONE のカラムを返さない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 10,000 コードポイントで切り、truncatedColumns に入れる（ちょうどは入れない） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 日時の桁をカラムのとおりに返す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 読めない値はそのセルだけ DB の文字で返す |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ READ_CONVERSION の警告を出さない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ tinyint を false・true・null で返す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ READ_CONVERSION の警告を出す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.10 | └ 送った主キーの値を key に返す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.11 | └ definitionChanged と values を写す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataReadControllerTest#pageAndDetail`（詳細の部分） [Unit]（3巡目 伏せ字で、文字列の形の表明を消した）
- C02: `AbstractBusinessDataReadIT#boundaryValues` [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `AbstractBusinessDataReadIT#truncation`（詳細の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractBusinessDataReadIT#temporalDigitsAndUnreadableCells`（詳細の部分。読めない値は DB で分岐） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractBusinessDataReadIT#unreadableStoredValues`（詳細の部分） [IT-TC MySQL・MariaDB]（PostgreSQL は assume で飛ばす）
- C06: `AbstractBusinessDataReadIT#booleanTinyint`（0・1・NULL の部分） [IT-TC MySQL・MariaDB]
- C07: `AbstractBusinessDataReadIT#booleanTinyint`（ほかの値の部分） [IT-TC MySQL・MariaDB]
- C08: `AbstractBusinessDataReadIT#oddKeyValues` [IT-TC MySQL・MariaDB・PostgreSQL]（段4で主キーの片方だけの部分を `partialKey` に分けた）
- C09: `AbstractBusinessDataReadIT#otherKey`（詳細の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractBusinessDataReadIT#detailRowCounts`（ビューの0行） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractBusinessDataReadIT#detailRowCounts`（ビューの2行） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractBusinessDataReadIT#detailRowCounts`（表の当たらない主キー） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractBusinessDataReadIT#detailRowCounts`（主キーの無い表） [IT-TC MySQL・MariaDB・PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04 の MySQL・MariaDB の分岐（ゼロ日付・838 時間を DB の文字で返す）と C05。同じ種類の読めない値を別の表で確かめる。C05 は警告が出ないことも見る。C04 の MySQL・MariaDB の読めない値の部分を消して C05 に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない（検索の表の同じ組も同じ）。
- 残した（まとめない）: C10（ビューの0行で 404）と C12（表の当たらない主キーで 404）。OU が同じで、IN はビューか表かの違い。行の数の判定は同じ分岐だが、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない。どちらも対象DB を読んだ行の数で決まるため、共通の決まりの 5（PostgreSQL だけにする）にも当たらない。
- 表の外の重なり: 「当たらない主キーで 404」は、`AbstractBusinessDataReadIT#readsLeaveNoAudit`・`BusinessDataTraceExposureIT.Reads`・`BusinessDataSecretLeakIT.Reads#nothingLeaks` でも引き金として送っている。目的（監査・トレース・漏えい）が違うため、重複ではない（`BusinessDataSecretLeakIT` は3巡目 伏せ字で消した）。
- 消した（3巡目 伏せ字）: C01 の、詳細の応答の toString に値・主キーの名前を出さない表明（もとの OU-2.12）。本体の型ごとの toString の上書きを外したため。
- [要確認: 予約語の名前の生成された主キーで詳細を読む確かめ（`AbstractBusinessDataWriteIT#generatedKeyNames` の後半）は、書き込みの表に置いた。]
- 残した（3巡目 層の重なり）: C01（`BusinessDataReadControllerTest#pageAndDetail` の詳細の部分）。詳細の 200 の応答が definitionChanged（真）を写すことを表明する IT が無い（理由は「一覧と検索: 値と条件」の表の変換メモ）。

### `BusinessDataReadController` の拒否の写し（詳細の API で代表して確かめる）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[サービスが返す拒否（ReadRejection）]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ DSL_NOT_APPLIED | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ TABLE_NOT_FOUND |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ACCESS_DENIED |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ ROW_OPERATION_NOT_ALLOWED |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ ROW_NOT_FOUND |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ ROW_NOT_UNIQUE |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ TARGET_DB_UNAVAILABLE |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ TARGET_DB_TIMEOUT |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ TARGET_DB_MISMATCH |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ VALIDATION_FAILED（definitionChanged 真） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[状態コードと code]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 404 BUSINESS_DSL_NOT_APPLIED | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 404 BUSINESS_TABLE_NOT_FOUND |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 403 ACCESS_DENIED |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 409 BUSINESS_ROW_OPERATION_NOT_ALLOWED |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 404 BUSINESS_ROW_NOT_FOUND |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 409 BUSINESS_ROW_NOT_UNIQUE |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 503 BUSINESS_TARGET_DB_TIMEOUT |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 409 BUSINESS_TARGET_DB_MISMATCH |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 400 VALIDATION_FAILED |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[追加の項目]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 追加の項目が無く、detail も無い | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2.2 | └ 追加の項目は definitionChanged（真）だけで、detail が無い |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataReadControllerTest#rejections`（DSL_NOT_APPLIED の場合） [Unit]
- C02: `BusinessDataReadControllerTest#rejections`（TABLE_NOT_FOUND の場合） [Unit]
- C03: `BusinessDataReadControllerTest#rejections`（ACCESS_DENIED の場合） [Unit]
- C04: `BusinessDataReadControllerTest#rejections`（ROW_OPERATION_NOT_ALLOWED の場合） [Unit]
- C05: `BusinessDataReadControllerTest#rejections`（ROW_NOT_FOUND の場合） [Unit]
- C06: `BusinessDataReadControllerTest#rejections`（ROW_NOT_UNIQUE の場合） [Unit]
- C07: `BusinessDataReadControllerTest#rejections`（TARGET_DB_UNAVAILABLE の場合） [Unit]
- C08: `BusinessDataReadControllerTest#rejections`（TARGET_DB_TIMEOUT の場合） [Unit]
- C09: `BusinessDataReadControllerTest#rejections`（TARGET_DB_MISMATCH の場合） [Unit]
- C10: `BusinessDataReadControllerTest#rejections`（VALIDATION_FAILED の場合） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（同じ層の中）。各列は HTTP の結合テストの列と OU が重なる（例: C05 と詳細の表の当たらない主キーの 404、C06 とビューの2行の 409、C07・C08 と対象DB の失敗の表、C09 と食い違いの 409）。Unit は写しの全組を安く確かめ、IT は実際の原因から code に至る道を確かめるため、消す候補ではない。
- 参照先の検索の Controller の失敗の写し（`referenceFailures`）と、定義の失敗の写し（`definitionFailures`）は、同じ写しの表を別の API で確かめる。それぞれの表に置いた。
- 残した（3巡目 層の重なり）: C01〜C10（`BusinessDataReadControllerTest#rejections`）。調べの報告でクラスごと消す区分だった。10 の code の状態コードは読み取りの IT が見る（`BusinessDataUnknownNamesIT`・`AbstractBusinessDataReadIT`・`BusinessDataReadTimeoutIT`・`BusinessDataAuthorizationApiIT`・`BusinessDataRequestLimitIT`）が、400 のほかは追加の項目も detail も無く、400 は definitionChanged だけを持つこと（OU-2.1・OU-2.2）を表明する IT が無い（`AbstractBusinessDataReadIT#assertProblem` などは状態コードと code だけを見る）。1つの `@CsvSource` のため、メソッドごと残した。

### 読み取りの API 3本（定義・検索・詳細）: 認可（401・403・200）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[API]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 定義 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.2 | └ 検索 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.3 | └ 詳細 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[利用者]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログインしていない（トークンなし） | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 利用を停止された利用者 |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 表に READ |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-2.4 | └ 表に FULL |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 要る表だけ NONE（ほかの表は READ） |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ READ と NONE の作業ロールを切り替え、割り当てを外して付け直す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 401 AUTHENTICATION_REQUIRED | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 403 ACCESS_DENIED |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.3 | └ 200 |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-2 | **[確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 403 の詳細の本文に行の値が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 作業ロールの切り替え・割り当ての変更が次の要求で効く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 検索は全行を返し、詳細は許したカラムだけを値つきで返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataAuthorizationApiIT.Reads#authorization`（定義・未ログイン） [IT-TC PostgreSQL]
- C02: `BusinessDataAuthorizationApiIT.Reads#authorization`（定義・停止中） [IT-TC PostgreSQL]
- C03: `BusinessDataAuthorizationApiIT.Reads#authorization`（定義・READ） [IT-TC PostgreSQL]
- C04: `BusinessDataAuthorizationApiIT.Reads#authorization`（定義・FULL） [IT-TC PostgreSQL]
- C05: `BusinessDataAuthorizationApiIT.Reads#authorization`（定義・要る表だけ NONE） [IT-TC PostgreSQL]
- C06: `BusinessDataAuthorizationApiIT.Reads#authorization`（検索・未ログイン） [IT-TC PostgreSQL]
- C07: `BusinessDataAuthorizationApiIT.Reads#authorization`（検索・停止中） [IT-TC PostgreSQL]
- C08: `BusinessDataAuthorizationApiIT.Reads#authorization`（検索・READ） [IT-TC PostgreSQL]
- C09: `BusinessDataAuthorizationApiIT.Reads#authorization`（検索・FULL） [IT-TC PostgreSQL]
- C10: `BusinessDataAuthorizationApiIT.Reads#authorization`（検索・要る表だけ NONE） [IT-TC PostgreSQL]
- C11: `BusinessDataAuthorizationApiIT.Reads#authorization`（詳細・未ログイン） [IT-TC PostgreSQL]
- C12: `BusinessDataAuthorizationApiIT.Reads#authorization`（詳細・停止中） [IT-TC PostgreSQL]
- C13: `BusinessDataAuthorizationApiIT.Reads#authorization`（詳細・READ） [IT-TC PostgreSQL]
- C14: `BusinessDataAuthorizationApiIT.Reads#authorization`（詳細・FULL） [IT-TC PostgreSQL]
- C15: `BusinessDataAuthorizationApiIT.Reads#authorization`（詳細・要る表だけ NONE） [IT-TC PostgreSQL]
- C16: `BusinessDataAuthorizationApiIT.Reads#switchesOnTheNextRequest` [IT-TC PostgreSQL] — 一連の流れのため1列にまとめた（段4で、参照先の検索とラベルの1件読みの同じ確かめ（もとの `ReferenceAuthorizationApiIT#switchesOnTheNextRequest`）を消して、この列に任せた）
- C17: `BusinessDataAuthorizationApiIT.Reads#authorizedContent` [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: 段4で、もとの `BusinessDataAuthorizationApiIT` と、参照先の検索とラベルの1件読みの認可の表（もとの `ReferenceAuthorizationApiIT`）を、同じ形のアプリ（対象DB の読み取りだけを設定）を使い回す `BusinessDataAuthorizationApiIT` の組 `Reads`・`ReferenceReads` にまとめた。見本のスキーマを1つ作って両方の組の表を置く（どちらの組も対象DB に書かない）。表の行（401・403・200）はすべて残した。
- まとめた: C16 に、参照先の検索とラベルの1件読みの「権限の変更が直後の要求に効く」の確かめ（もとの `ReferenceAuthorizationApiIT#switchesOnTheNextRequest`）を任せ、そちらを消した。業務データの読み取り（`BusinessDataReadService`）も参照先の検索とラベルの1件読み（`ReferenceLookup#locateForApi`）も、要求ごとに `TableAccessResolver#resolve` で権限の写し（`EffectivePermissionResolver#snapshotFor`。作業ロールと設定を内部DB から毎回読み、要求をまたいで持たない）を取り直し、参照先の判定もその写し（`TableAccessResolver#referenceView`）で行うため、切り替えが次の要求で効く分岐は同じ。参照先の表が NONE の 403 とすべての権限の 200 は、参照先の認可の表の行で確かめる。
- 残した（まとめない）: C08・C13（READ の利用者の検索・詳細が 200）と C17（同じ利用者の検索・詳細の中身）。IN が同じで、C17 の OU は C08・C13 を含む。C17 の中身の表明を表の 200 の行に寄せて C17 を消すと流れるケースが1つ減り、含まれるテストを消す形（共通の決まりの 4）は段4の依頼で個別に挙げたテストに限るため、まとめない。
- 表の外の重なり: `AbstractBusinessDataReadIT#rejectionsBeforeTheDatabaseLeaveNoAudit` も 401・403 を送るが、目的は監査に残らないことの確かめで、重複ではない。
- 認証の失敗の場合（401）と権限の表は、決まり（`project.md` の Mandated、`team.md` の共通の形）で必要なテスト。消す候補にしない。

### 読み取りの API 3本: 監査・トレース・ログと応答の漏えい・要求の型

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送る要求]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 定義・検索・詳細の成功 | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ ログインしていない（401） |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ ページの番号の超え（400） |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 要る表を欠く利用者（403） |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ DSL に無い表（404） |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 当たらない主キー（404） | ◯ | ◯ |  |  |  |  |
| IN | IN-1.7 | └ ビューの2行・DSL との食い違い（409） | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ 型として読めない値（400。PostgreSQL の 22P02（uuid として読めない値）を含む） |  |  |  |  |  | ◯ |
| IN | IN-1.10 | └ 主キーの無い表の詳細（409） |  |  |  |  | ◯ |  |
| IN | IN-2 | **[条件]** |  |  |  |  |  |  |
| IN | IN-2.2 | └ 終わったスパンの属性をテストの集め手で集める |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 要求の型（SearchRequest・RowGetRequest・DefinitionIdBody）を直接作る |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ ACCESS_DENIED の問題の種類が登録されていない |  |  |  | ◯ |  |  |
| OU | OU-1 | **[監査]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 監査の行が1行も増えない | ◯ |  |  |  | ◯ |  |
| OU | OU-2 | **[トレースと指標]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ スパンの属性に値・主キー・秘密の値・スキーマ・アカウントが無い（スパンは集まっている） |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ スパンの道は3本の決まった道だけ |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 指標の http.server.requests の uri は決まった道で、名前と値が無い |  | ◯ |  |  |  |  |
| OU | OU-3 | **[応答とログ]** |  |  |  |  |  |  |
| OU | OU-3.3 | └ WARN は決めたキー（purpose・reason・sqlState・vendorCode・exceptionClass）だけで、exception を持たない |  |  |  |  |  | ◯ |
| OU | OU-3.4 | └ 22P02 の 400 は fieldErrors を付けない |  |  |  |  |  | ◯ |
| OU | OU-4 | **[要求の型]** |  |  |  |  |  |  |
| OU | OU-4.2 | └ 要求の型を業務処理の入力に直す（検索の条件を写し、主キーの無い詳細の値は空、定義の識別が無ければ null） |  |  | ◯ |  |  |  |
| OU | OU-5 | **[起動]** |  |  |  |  |  |  |
| OU | OU-5.1 | └ Controller と要求の文脈の部品が起動で失敗する（IllegalStateException） |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `AbstractBusinessDataReadIT#readsLeaveNoAudit` [IT-TC MySQL・MariaDB・PostgreSQL] — 一連の要求の後に数えるため1列にまとめた（段4で、対象DB を読む前の拒否を C06 に分けた）
- C02: `BusinessDataTraceExposureIT.Reads#noNamesOrValuesInTraces` [IT-TC PostgreSQL] — 一連の要求の後に集めるため1列
- C04: `BusinessDataReadControllerTest#requestsConvertToInputs` [Unit]（3巡目 伏せ字で、もとの `#requestStrings` の名前を変え、文字列の形の表明を消した。`@DisplayName` は「the request records convert to their inputs and missing parts become empty」）
- C05: `BusinessDataReadControllerTest#needsAccessDenied` [Unit]
- C06: `AbstractBusinessDataReadIT#rejectionsBeforeTheDatabaseLeaveNoAudit` [IT-TC PostgreSQL]（段4で `readsLeaveNoAudit` から分け、MySQL・MariaDB の子クラスでは assume で飛ばす） — 一連の要求の後に数えるため1列
- C07: `AbstractBusinessDataReadIT#unreadableOtherValue` [IT-TC PostgreSQL]（3巡目 伏せ字で足した。MySQL・MariaDB の子クラスでは assume で飛ばす。もとの C03 `BusinessDataSecretLeakIT.Reads#nothingLeaks` の 22P02 の確かめを移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ IN・OU の組は無い。
- まとめた: もとの C01（`readsLeaveNoAudit`）のうち、対象DB を読む前に決まる拒否（未認証の 401、ページの番号の超えの 400、要る表を欠く利用者の 403、DSL に無い表の 404、主キーの無い表の詳細の 409）を、段4で C06（`rejectionsBeforeTheDatabaseLeaveNoAudit`）に分けて PostgreSQL の1回だけにした。どれも認証のフィルター・`SearchRequestValidator`・`TableAccessResolver` の解決・定義の見え方（`TableAccessView#allows`）で、対象DB を借りる前に決まる。成功の読み取りと、対象DB を読んで決まる拒否（当たらない行の 404・重なる行の 409・食い違いの 409）は、製品ごとの方言・SQL・例外の写しを通るため、C01 として3種類の DB に残した。
- まとめた: 段4で、トレースへの露出の4クラス（もとの `BusinessDataTraceExposureIT`・`BusinessDataWriteTraceExposureIT`・`ReferenceTraceExposureIT`・`ReferenceWriteTraceExposureIT`）を `BusinessDataTraceExposureIT` の組（`Reads`・`Writes`・`ReferenceReads`・`ReferenceWrites`）に、漏えいの4クラス（もとの `BusinessDataSecretLeakIT`・`BusinessDataWriteSecretLeakIT`・`ReferenceSecretLeakIT`・`ReferenceWriteSecretLeakIT`）を `BusinessDataSecretLeakIT` の同じ名前の組にまとめた。どちらも見本のスキーマを1つ作って4つの組の表を置き、アプリ（トレースは集め手と書き込みのアカウントを渡したもの、漏えいは書き込みのアカウントと監査の保存を失敗させる部品を渡したものと、接続を拒む番号へ向けたもの）を組の間で使い回す。読み取りの組の要求は書き込みの接続を使わない。各クラスが持っていたスパンの集め手の写しは `businessdata/testsupport/SpanCollector` の1つにし（段4の後の担当が、navigation の写しとあわせて `common/testsupport/SpanCollector` へ移した）、各テストは要求を送る前に集めたものを消す（指標のタグはアプリの起動からのもので、ほかの組の要求のタグを含む）。C02・C03 の確かめの中身は変えていない。
- `BusinessDataSecretLeakIT` は機能ごとの決まりのテスト（`SecretLeakIT`）。段4で業務データの機能の1クラスにまとめ、TRACE を有効にした確かめはすべて残した。消す候補にしない、としていた（3巡目 伏せ字で消した。下の「消した・移した」）。
- 直した（3巡目 伏せ字）: 追跡の引数と戻り値を宣言の型で一律に伏せる形にしたため、C03 の「Done を通る戻り値は型の名前だけ」の確かめを `Done[valueType=` から `Done[***]` に変えた（OU-3.2 はそのまま当たる）。読み取り・書き込み・他テーブル参照の読み書きの主な流れ（接続を拒む先への 503 を除く）は、root を TRACE にした `ApplicationSecretLeakIT`（architecture.md の表）でも通す（重複候補だった。2段目でこのクラスを消し、そちらに任せた。下の「消した・移した」）。
- 消した・移した（3巡目 伏せ字）: `BusinessDataSecretLeakIT` を消し、C03（`Reads#nothingLeaks`）を外した。一覧・詳細・400・404・22P02 の流れで値・接続先・例外の文がログと応答に出ないことは、`ApplicationSecretLeakIT.BusinessData`（architecture.md の「アプリ全体の漏えいの防止」の表） の `#reads` が root を TRACE にして受け持つ。C03 にあった確かめのうち、22P02 の 400 が fieldErrors を持たないこと（OU-3.4）と業務データの読み取りの診断の WARN のキーの限定（OU-3.3）は、`AbstractBusinessDataReadIT#unreadableOtherValue`（C07）へ移した（OTHER の型のカラムを見本の `item.tag` からこのクラスの `other_key.k` に替えた。どちらも uuid の等しいの検索。TRACE にはしない）。接続を拒む先の一覧と詳細の 503 と WARN のキーの限定は、「検索と詳細: 対象DB の失敗」の表の C06・C12（`BusinessDataReadTimeoutIT.Reads#unavailableTargets`）へ移した。もとの WARN の数え（22P02 と接続を拒む先で3行以上）は、C07 で1行以上・C06・C12 で2行以上に分けた。IN-1.9・IN-2.1 と OU-3.1・OU-3.2 を外した。
- 直した（3巡目 伏せ字）: C04 は、要求の型の toString に値と定義の識別のハッシュを出さない表明（もとの OU-4.1）を消し、名前を `#requestsConvertToInputs` に変えた。本体の型ごとの toString の上書きを外したため。メソッドに残る確かめ（要求の型を業務処理の入力に直す）は、前は表に書いていなかったため OU-4.2 に起こした。
- 重複候補（3巡目 伏せ字）: C07（22P02 の 400）は、検索の表の `AbstractBusinessDataReadIT#typedConditions`（OTHER の等しい。C12）と同じ OTHER の型のカラムの検索を通る。C07 は読めない値の 400 と WARN を見るため、重複ではない。
- （2巡目 段2）C05 の「要求の文脈の部品」は、業務データの中の写し（`BusinessDataRequestContext`）から、共通の `common.request.web.RequestContextResolver` に替わった（6つの機能の写しを1つにまとめたため）。C05 は作り方（トレースIDの参照を渡す）だけを合わせ、確かめ（起動で IllegalStateException）は変えていない。共通の部品のテストは `docs/pcl/backend/common.md` の「RequestContextResolver」の表。
- 残した（3巡目 層の重なり）: C04（`BusinessDataReadControllerTest#requestsConvertToInputs`）と C05（`#needsAccessDenied`）。調べの報告でクラスごと消す区分だった。C04 の、主キーを付けない詳細の要求で業務処理の入力の値が空になること（主キーを送らない詳細の IT が無い）と、C05 の、ACCESS_DENIED の問題の種類が無いと Controller と要求の文脈の部品が起動で失敗すること（起動の失敗を確かめる IT が無い）は、単体だけが表明する結果のため。

### 検索と詳細: 対象DB の失敗・時間切れ・接続と文の数

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[API]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 検索 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| IN | IN-1.2 | └ 詳細 |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| IN | IN-2 | **[対象DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正常 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 件数の問い合わせが遅い（ビューで眠る） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ ページの問い合わせが遅い |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ つないだ後に、最初の文のまとまりで止まる |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 件数の問い合わせの中で止まる（MySQL） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 応答しない |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 接続を拒む番号 |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2.8 | └ 対象DB の設定が無い |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.2 | └ 503 BUSINESS_TARGET_DB_TIMEOUT | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-2 | **[時間（上限の側だけ）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 10 秒未満 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 4 秒以上（件数の上限 5 秒） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 25 秒未満 |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 8 秒未満 |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |
| OU | OU-2.5 | └ 2 秒未満 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[漏らさない]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 応答に接続先・ユーザー名・パスワード・例外の文・jdbc が無い | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-3.2 | └ ログにドライバーの例外の文（取り消し・中断・無いカラム）・パスワードが無い | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 業務データの読み取りの診断の WARN が出て、exception を持たず、決めたキー（purpose・reason・sqlState・vendorCode・exceptionClass）だけ（接続を拒む先の一覧と詳細で2行以上） |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-4 | **[その後]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 止めを解いた次の要求は 200 で 5 秒未満（壊れた接続をプールが捨てる） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 時間切れの後の次の要求も 200 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 中継が1本の接続で止め、止めた段が件数の段（対象DB に届いた文で確かめる） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[接続と文の数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 内部DB の同時の最大が 1、対象DB の読み取りを1回だけ借り、同時に借りず、書き込みの接続を借りない |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-5.2 | └ 対象DB の文の数（検索は件数とページの2つ、詳細は1つ。MySQL の一般ログ） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataReadTimeoutIT.Reads#slowQueries`（件数が遅い場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `BusinessDataReadTimeoutIT.Reads#slowQueries`（ページが遅い場合） [IT-TC MySQL・MariaDB・PostgreSQL]（OU-3.2 は件数とページの両方の後に確かめる。2巡目 段1で、参照先の読み取りの時間切れの確かめから移した）
- C03: `BusinessDataReadTimeoutIT.Reads#stallAfterConnecting` [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `BusinessDataReadTimeoutIT.Reads#nextRequestSucceedsAfterStallInsideCountQuery` [IT-TC MySQL] — 不具合の再現のテスト（2巡目 段1で MariaDB の組を外した）
- C05: `BusinessDataReadTimeoutIT.Reads#unavailableTargets`（応答しない） [IT-TC PostgreSQL]（3巡目 伏せ字で、`@DisplayName` を「a silent target, a refused port and a missing setting are 503 UNAVAILABLE, and the refused list and detail log WARNs with only the diagnostic keys」に変えた）
- C06: `BusinessDataReadTimeoutIT.Reads#unavailableTargets`（接続を拒む・一覧） [IT-TC PostgreSQL]（3巡目 伏せ字で、OU-3.3 の WARN の確かめを足した）
- C07: `BusinessDataReadTimeoutIT.Reads#unavailableTargets`（設定が無い） [IT-TC PostgreSQL]
- C08: `BusinessDataConnectionUsageIT.Requests#connectionsPerRequest`（SEARCH） [IT-TC PostgreSQL・MySQL]（PostgreSQL と MySQL の2組）
- C09: `BusinessDataConnectionUsageIT.Requests#connectionsPerRequest`（GET） [IT-TC PostgreSQL・MySQL]（PostgreSQL と MySQL の2組）
- C10: `BusinessDataConnectionUsageIT.References#listAndDetailStatementsUnchanged`（検索の部分） [IT-TC MySQL]
- C11: `BusinessDataConnectionUsageIT.References#listAndDetailStatementsUnchanged`（詳細の部分） [IT-TC MySQL]
- C12: `BusinessDataReadTimeoutIT.Reads#unavailableTargets`（接続を拒む・詳細） [IT-TC PostgreSQL]（3巡目 伏せ字で足した。もとの `BusinessDataSecretLeakIT.Reads#nothingLeaks` の接続を拒む先の詳細を移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 の MySQL の組と C04 は、つないだ後に止まって 503 TIMEOUT、止めを解いた次の要求が 200 を確かめる。止める位置（件数の前のまとまりか、件数の問い合わせの中か）が違い、C04 は不具合の再現のテストのため、消す候補ではない。
- 消した（2巡目 段1）: C04 の MariaDB の組は C03 の MariaDB の組に含まれる。MariaDB では件数の問い合わせが最初の大きなまとまりのため、止める位置（`armAfterLargeChunks(0)`）・届いた文の確かめ（件数の前に届く文が無い）・表明（25 秒未満の 503 TIMEOUT・次の要求が 5 秒未満で 200）がまったく同じだった。不具合（261016-business-data-views の U2 の G15）は MySQL のもので、MySQL の組は残した。PostgreSQL も C03 が件数の問い合わせ（`COUNT(`）で止めて同じことを確かめる。
- 表の外の重なり: 接続を拒む対象DB の 503 は `BusinessDataSecretLeakIT.Reads#nothingLeaks` も引き金として送っている（目的は漏えいの確かめ）。重複ではない。（3巡目 伏せ字で `BusinessDataSecretLeakIT` を消した。下の「移した」）
- 移した（3巡目 伏せ字）: もとの `BusinessDataSecretLeakIT.Reads#nothingLeaks` の、接続を拒む先の詳細（GET）の 503 と、接続を拒む先の一覧と詳細の診断の WARN のキーの限定を、`Reads#unavailableTargets` に足した。詳細は C12 として列を足し、WARN の確かめ（OU-3.3）は C06・C12 に付けた（WARN を数える区間は、接続を拒む番号への2つの要求の間に限る）。一覧の 503 は前から C06 にあった。もとは TRACE を有効にしていたが、ここでは有効にしない。
- 重複候補（3巡目 伏せ字）: C06 と C12 は同じ接続を拒む番号への一覧と詳細で、道だけが違う。どちらも対象DB を借りる段で決まる（読み取りの口が同じ）。同じテストの中の連続した要求のため、まとめる候補（小さい）。
- 時間切れの仕組みは DB ごとに違うため、3種類の DB で流す価値がある。

### `POST /api/tables/reference/rows`（参照先の検索とラベルの1件読み: 応答の形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求の種類]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 検索（条件とページ） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-1.2 | └ ラベルの1件読み（値） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[条件・値]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 部分一致の条件（20・21・40・41 行に当たるグループ、10,000 字を超える値の行が混じる） | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 部分一致に % を含む値 |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 部分一致に _ を含む値 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 部分一致にバックスラッシュを含む値 |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 等しい: bigint の上限の値・先頭が 0 の数・整数 |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 大文字と小文字だけが違う値 |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 複合主キー・主キーの無い表・ビュー・自己参照・bigint・小数・引用符・スクリプトの断片の値 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ 型として読めないラベルの値 |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.9 | └ 当たる行の無いラベルの値 |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.10 | └ 2,000 行の長いラベル |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.11 | └ 本文に知らない項目（参照先の表・値のカラム・ラベルのカラムの偽り）を足す |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[ページ]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 1ページ目 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-3.2 | └ 2ページ目以降と最後を超えたページ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ HTTP（3種類の DB の子クラス） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-4.3 | └ HTTP（PostgreSQL） |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |
| OU | OU-1.2 | └ 403 ACCESS_DENIED |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-2 | **[検索の応答]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 1ページ 20 行で、21 行目があるときだけ hasNext が真 | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.2 | └ 最後を超えたページは空で hasNext が偽 | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 10,000 字を超える値の行は入らない | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 行は value・label・cells を持つ | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-2.5 | └ % ・ _ ・ バックスラッシュを文字として扱う |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 値を型として読んで当てる |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[ラベルの応答]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ page は null、hasNext は偽、cells は空 |  |  |  |  |  | ◯ |  | ◯ |  | ◯ | ◯ |
| OU | OU-3.2 | └ DB の照合のとおりに当たる（PostgreSQL は区別、MySQL・MariaDB は区別しない） |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 形の違う参照先でもラベルを読む |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[そのほか]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 知らない項目を足しても答えが同じ |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C03: `AbstractReferenceReadIT#pickerPages` [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractReferenceReadIT#containsEscapes`（% の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractReferenceReadIT#containsEscapes`（_ の場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractReferenceReadIT#containsEscapes`（バックスラッシュの場合） [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `AbstractReferenceReadIT#equalsTypes`（当たる部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractReferenceReadIT#labelFollowsTheCollation`（当たる部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `AbstractReferenceReadIT#labelFollowsTheCollation`（当たらない値の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractReferenceReadIT#labelShapes`（当たる部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractReferenceReadIT#labelShapes`（型として読めない値の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractReferenceReadIT#longLabelsOnEveryPath`（検索とラベルの部分。確かめの口の部分は ReferenceLookup の表） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `ReferenceSameResponseIT#unknownFieldsAreIgnored` [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C09（当たらないラベルの値で 403）と C11（型として読めないラベルの値で 403）。同じ 403 の表の `ReferenceSameResponseIT#every403IsTheSame` の「行の無いラベル」「型として読めないラベルの値」と同じ IN・OU の組（層はどちらも IT-TC。前者は3種類の DB、後者は PostgreSQL）。`every403IsTheSame` は本文が同じことと接続の数も見るため OU が広い。C09・C11 を消して `every403IsTheSame` に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない。C09 は照合順序、C11 は製品ごとの型の写しを通るため、共通の決まりの 5 にも当たらない。さらに `ReferenceRequestLimitIT#valueLength`（1,000 字のラベルの値が当たらずに 403）と `BusinessDataTraceExposureIT.ReferenceReads`（当たらないラベルで 403。もとの `ReferenceTraceExposureIT`）も同じ 403 を引き金にしているが、目的が違う。
- 表の外の重なり: 部分一致の記号の確かめは、業務データの検索の表の `AbstractBusinessDataReadIT#containsIsLiteral` と同じ形。
- 直した（3巡目 伏せ字）: C02 は、要求・応答の型の toString に値を出さない表明（もとの OU-4.3）を消し、名前を `#referenceRowsBodyLimit` に変えた。本体の型ごとの toString の上書きを外したため。要求と応答の型を作らなくなったため、C02 の IN-1.1・IN-1.2 の ◯ を外し、IN-4.4 を「設定の部品を直接見る」に直した。残る確かめは参照先の検索の道と 64 KB の上限（OU-4.4）。
- 消した（3巡目 層の重なり）: C01（`BusinessDataReadControllerTest#referenceRowsRouting`）・C02（`#referenceRowsBodyLimit`）と、それだけが ◯ を持っていた行 IN-2.12・IN-4.1・IN-4.4・OU-4.1・OU-4.4 は IT に含まれる。C01（検索の要求は検索へ、値の要求はラベルの1件読みへ、要求の文脈の利用者で振り分け、行の value・label・cells とページ・hasNext を写す）は C03（`AbstractReferenceReadIT#pickerPages`。ページの番号・hasNext・行の value・label・cells）と C08・C10・C12・C13（ラベルの1件読みは page が null・hasNext が偽・cells が空）に含まれる。要求の文脈の利用者を渡すことは、権限の違う利用者で 403 と 200 が分かれる認可の表（`BusinessDataAuthorizationApiIT.ReferenceReads#authorization`）が示す。行の写し（`ReferenceRowResponse#from`）は値をそのまま渡すだけで、Unit の NULL のラベルと NULL のセルも同じ道を通る。C02（参照先の検索の道と 64 KB の上限）は「入力の誤り・上限・判定の順」の表の C11・C12（`ReferenceRequestLimitIT#bodyBoundary`。ちょうど 64 KB で 200、1 バイト超えで 413）に含まれる。

### `POST /api/tables/reference/rows`（参照先の検索とラベルの1件読み: 入力の誤り・上限・判定の順）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[形の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマが無い | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 検索の条件とラベルの値の両方を持つ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 検索の条件もラベルの値も無い |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 条件の値が空 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ ページの番号が 0 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ ページの番号が無い |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 条件の値が 1,001 字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ ラベルの値が 1,001 字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ ページの番号が負 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.10 | └ ページの番号が小数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.11 | └ ページの番号が 1,000,001 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.12 | └ 本文が 64 KB と 1 バイト |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[型の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 整数のカラムの等しい条件に、数でない値・小数 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[誤りの重なり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 形の誤り（条件とラベルの値の両方）と DSL に無い表 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 形の誤り（ラベルの値が 1,001 字）と DSL に無い名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ DSL に無い条件のカラムと型として読めない値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[受け付ける境界]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 本文がちょうど 64 KB |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 条件の値が 1,000 字 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ ラベルの値が 1,000 字（当たる行は無い） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ ページの番号が 1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ ページの番号が 1,000,000 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-5 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ Controller を直接呼ぶ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ HTTP（PostgreSQL） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-5.3 | └ HTTP（3種類の DB の子クラス） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 400 VALIDATION_FAILED（fieldErrors なし） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED と fieldErrors（そのカラムと INVALID_VALUE だけ） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 403 ACCESS_DENIED |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 413 PAYLOAD_TOO_LARGE |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 参照先の部品を呼ばない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 本文に入れた値を返さない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ 1,000,000 ページは rows が空・hasNext が偽で、page を返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 形の誤り（400）を名前の誤り（403）より先に返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2.5 | └ 名前の誤り（403）を型の誤り（400）より先に返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（スキーマが無い の場合） [Unit] — ループの8つを列に分けた
- C02: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（条件と値の両方 の場合） [Unit] — ループの8つを列に分けた
- C03: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（どちらも無い の場合） [Unit] — ループの8つを列に分けた
- C04: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（空の値 の場合） [Unit] — ループの8つを列に分けた
- C05: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（ページ 0 の場合） [Unit] — ループの8つを列に分けた
- C06: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（ページなし の場合） [Unit] — ループの8つを列に分けた
- C07: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（条件の値 1,001 字 の場合） [Unit] — ループの8つを列に分けた
- C08: `BusinessDataReadControllerTest#referenceFormatErrorComesFirst`（ラベルの値 1,001 字 の場合） [Unit] — ループの8つを列に分けた
- C10: `AbstractReferenceReadIT#equalsTypes`（読めない値の部分。数でない値と小数の2つ） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `ReferenceRequestLimitIT#bodyBoundary`（ちょうど） [IT-TC PostgreSQL]
- C12: `ReferenceRequestLimitIT#bodyBoundary`（1 バイト超え） [IT-TC PostgreSQL]
- C13: `ReferenceRequestLimitIT#valueLength`（条件の値 1,000 字） [IT-TC PostgreSQL]
- C14: `ReferenceRequestLimitIT#valueLength`（ラベルの値 1,000 字） [IT-TC PostgreSQL]
- C15: `ReferenceRequestLimitIT#valueLength`（条件の値 1,001 字） [IT-TC PostgreSQL]
- C16: `ReferenceRequestLimitIT#valueLength`（ラベルの値 1,001 字） [IT-TC PostgreSQL]
- C17: `ReferenceRequestLimitIT#pageBoundary`（0 の場合） [IT-TC PostgreSQL]
- C18: `ReferenceRequestLimitIT#pageBoundary`（1 の場合） [IT-TC PostgreSQL]
- C19: `ReferenceRequestLimitIT#pageBoundary`（1,000,000 の場合） [IT-TC PostgreSQL]
- C20: `ReferenceRequestLimitIT#pageBoundary`（1,000,001 の場合） [IT-TC PostgreSQL]
- C21: `ReferenceRequestLimitIT#pageBoundary`（-1 の場合） [IT-TC PostgreSQL]
- C22: `ReferenceRequestLimitIT#pageBoundary`（1.5 の場合） [IT-TC PostgreSQL]
- C23: `ReferenceSameResponseIT#orderOfTheChecks`（形の誤りと無い表） [IT-TC PostgreSQL]
- C24: `ReferenceSameResponseIT#orderOfTheChecks`（長いラベルの値と無い名前） [IT-TC PostgreSQL]
- C25: `ReferenceSameResponseIT#orderOfTheChecks`（無い条件のカラムと読めない値） [IT-TC PostgreSQL]
- C26: `ReferenceSameResponseIT#orderOfTheChecks`（読めない値だけ） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C10（`AbstractReferenceReadIT#equalsTypes` の読めない値の部分。3種類の DB）。C09（Unit）・C10・C26（PostgreSQL）は、整数・数値のカラムの等しい条件に読めない値を送って 400 INVALID_VALUE を確かめる。値を読めるかは対象DB を読む前に決まるが、その元になるカラムの受け渡しの型は、製品ごとの型の名前（PostgreSQL の int4・int8 と MySQL・MariaDB の int・bigint）を写す `ColumnValueCodec#valueType` で決まる。小数や数でない値を整数の型として拒むかは製品ごとの型の写しを通るため（共通の決まりの 5 の「数値の小数・製品ごとの違いを通るケース」）、段4では3種類の DB に残した。
- 重複候補: C05（Unit、ページ 0）と C17（IT、ページ 0）、C07 と C15、C08 と C16 は、同じ IN と OU-1.2 の組（層は Unit と IT-TC）。Unit は参照先の部品を呼ばないことを、IT は本文の上限と JSON の読み取りを含む実際の 400 を確かめる。IT の側は値の上限の境界（1,000 字で通る）と組で意味を持つ。残した（まとめない）: Unit の側を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため（層も違う）。
- 消した（3巡目 層の重なり）: C09（`BusinessDataReadControllerTest#referenceInvalidValue`。参照先の部品の InvalidValue を、そのカラムと INVALID_VALUE だけの fieldErrors の 400 VALIDATION_FAILED にし、値を返さない）は C10（`AbstractReferenceReadIT#equalsTypes`。code と、fieldErrors がちょうどそのカラムと INVALID_VALUE の1件）と C26（`ReferenceSameResponseIT#orderOfTheChecks` の読めない値だけの部分。同じ fieldErrors と、本文に値が無いこと）に含まれる。IN・OU の行は C10・C26 が ◯ を持つため残る。上の「残した（まとめない）: C10」の行の C09 は、今は無い。
- 残した（3巡目 層の重なり）: C01〜C08（`#referenceFormatErrorComesFirst`）。調べの報告でクラスごと消す区分だった。スキーマが無い（C01）・条件も値も無い（C03）・空の値（C04）・ページなし（C06）の入力を送る IT が無く、形の誤りで参照先の部品を呼ばないこと（OU-2.1）も IT は見ない（C23・C24 は形の誤りが名前の誤りより先であることだけを見る）。8つの入力は1つのメソッドのループのため、メソッドごと残した。

### `POST /api/tables/reference/rows`（参照先の検索とラベルの1件読み: 認可と同じ 403）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 検索 | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ ラベルの1件読み | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[利用者・権限]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログインしていない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 利用を停止された利用者 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 要る権限をすべて持つ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2.4 | └ 参照元のカラムが READ（FULL でない） | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 参照先の表が NONE | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 参照先の値のカラムが NONE |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 参照先のラベルのカラムが NONE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 参照先の一覧の列が NONE |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 使える検索の条件が残らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[参照の定義・名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 値のカラムがバイナリの参照 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ 値のカラムが password の参照 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ DSL に無いスキーマ・表（記号の名前を含む） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ DSL に無いカラム・参照でないカラム |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ REFERENCE のカラムに検索・searchFields に無い条件のカラム |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 型として読めないラベルの値 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 当たる行の無いラベルの値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ DSL が適用されていない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 普通の参照 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-4 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ HTTP（PostgreSQL） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 401 AUTHENTICATION_REQUIRED |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 403 ACCESS_DENIED（fieldErrors なし） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 200（本文にラベルがある） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 403 の本文に参照先の名前・ラベルが無い |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ すべての場合で状態コード・code・本文・メッセージが同じ（traceId を除く） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 対象DB の接続を借りない | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 行の無いラベルだけは対象DB を1回読んでから 403 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C03: `ReferenceSameResponseIT#every403IsTheSame`（権限の欠け: 参照元のカラムが READ の検索、参照先の表が NONE のラベル） [IT-TC PostgreSQL] — 12の場合を本文の比べでまとめて確かめるため、種類ごとに6列に分けた
- C04: `ReferenceSameResponseIT#every403IsTheSame`（DSL に無い名前） [IT-TC PostgreSQL]
- C05: `ReferenceSameResponseIT#every403IsTheSame`（参照の種類と検索の項目の誤り） [IT-TC PostgreSQL]
- C06: `ReferenceSameResponseIT#every403IsTheSame`（型として読めないラベルの値） [IT-TC PostgreSQL]
- C07: `ReferenceSameResponseIT#every403IsTheSame`（行の無いラベル） [IT-TC PostgreSQL]
- C08: `ReferenceSameResponseIT#every403IsTheSame`（DSL が適用されていない） [IT-TC PostgreSQL]
- C09: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・未ログイン） [IT-TC PostgreSQL]
- C10: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・停止中） [IT-TC PostgreSQL]
- C11: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・すべての権限） [IT-TC PostgreSQL]
- C12: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・参照元のカラムが READ） [IT-TC PostgreSQL]
- C13: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・参照先の表が NONE） [IT-TC PostgreSQL]
- C14: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・値のカラムが NONE） [IT-TC PostgreSQL]
- C15: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・ラベルのカラムが NONE） [IT-TC PostgreSQL]
- C16: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・一覧の列が NONE） [IT-TC PostgreSQL]
- C17: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・使える検索の条件が無い） [IT-TC PostgreSQL]
- C18: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・値のカラムがバイナリ） [IT-TC PostgreSQL]
- C19: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（検索・値のカラムが password） [IT-TC PostgreSQL]
- C20: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・未ログイン） [IT-TC PostgreSQL]
- C21: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・停止中） [IT-TC PostgreSQL]
- C22: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・すべての権限） [IT-TC PostgreSQL]
- C23: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・参照元のカラムが READ） [IT-TC PostgreSQL]
- C24: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・参照先の表が NONE） [IT-TC PostgreSQL]
- C25: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・値のカラムが NONE） [IT-TC PostgreSQL]
- C26: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・ラベルのカラムが NONE） [IT-TC PostgreSQL]
- C27: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・一覧の列が NONE） [IT-TC PostgreSQL]
- C28: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・使える検索の条件が無い） [IT-TC PostgreSQL]
- C29: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・値のカラムがバイナリ） [IT-TC PostgreSQL]
- C30: `BusinessDataAuthorizationApiIT.ReferenceReads#authorization`（ラベル・値のカラムが password） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: 段4で、もとの `ReferenceAuthorizationApiIT` を `BusinessDataAuthorizationApiIT.ReferenceReads` にまとめた（読み取りの API の認可の表の変換メモ）。表の行（401・403・200）はすべて残した。
- 消した: C31（もとの `ReferenceAuthorizationApiIT#switchesOnTheNextRequest`。作業ロールの切り替えと割り当ての変更が次の要求で効く）。段4の依頼で挙げた「権限の変更が直後の要求に効く」の重なりで、読み取りの側は `BusinessDataAuthorizationApiIT.Reads#switchesOnTheNextRequest`（読み取りの API の認可の表の C16）に任せた。参照先の検索とラベルの1件読みも、`ReferenceLookup#locateForApi` が要求ごとに `TableAccessResolver#resolve` で権限の写し（`EffectivePermissionResolver#snapshotFor`）を内部DB から取り直し、参照先の判定もその写し（`TableAccessResolver#referenceView`）で行うため、同じ分岐を通る。C31 の中の 403（参照先の表が NONE）と 200（すべての権限）は、この表の C13・C24 と C11・C22 で確かめる。C31 だけにあった IN-2.10・OU-2.5 の行も外した。
- 残した（まとめない）: C03（`every403IsTheSame` の権限の欠けの2つ）と C12（検索・参照元のカラムが READ）・C24（ラベル・参照先の表が NONE）。同じ要求を送る。OU は、前者が本文の同一と接続を借りないこと、後者が本文に名前とラベルが無いこと。権限の表は決まりで必要なため残し、C03 の権限の2つの場合を表の行の表明に寄せて `every403IsTheSame` から外すと、12 の場合の本文の比べが欠け、含まれる確かめを消す形（共通の決まりの 4）も段4の依頼で個別に挙げたテストに限るため、まとめない。
- 重複候補: C01・C02（Unit）は、IT の 403 の列と OU-1.2 が重なる。Unit は問題の種類が同じ物であることを直接見るため、層の違う確かめとして残す。
- 認証の失敗（401）と権限の表は決まり（他テーブル参照の必須のテスト (a)）で必要なテスト。消す候補にしない。
- 消した（3巡目 層の重なり）: C01・C02（`BusinessDataReadControllerTest#referenceDenied`。検索とラベルの1件読みの Denied を、追加の項目の無い 403 ACCESS_DENIED にする）と、それだけが ◯ を持っていた行 IN-4.1・OU-2.6 は、C03〜C08（`ReferenceSameResponseIT#every403IsTheSame`。検索とラベルの1件読みの 12 の場合が、どれも 403 ACCESS_DENIED で fieldErrors を持たず、traceId を除く本文が同じ）に含まれる。参照先の API の Controller が足す追加の項目は fieldErrors だけ（Denied では足さない）のため、fieldErrors が無いことは追加の項目が無いことと同じ。上の「重複候補: C01・C02（Unit）…」の行の、問題の種類が同じ物であることは、code が ACCESS_DENIED で本文が同じことで IT が受け持つ。

### `POST /api/tables/reference/rows`（参照先の検索とラベルの1件読み: 対象DB の失敗・接続の数・漏えい・トレース）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C05 | C06 | C07 | C08 | C11 | C12 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求の種類]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 検索 | ◯ |  |  | ◯ |  | ◯ |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ ラベルの1件読み |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  | ◯ |
| IN | IN-2 | **[対象DB の状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正常 |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.2 | └ 参照先が遅い（文の上限の 5 秒を超える） | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 参照先のラベルのカラムが対象DB に無い |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 応答しない対象DB |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 接続を拒む番号 |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[呼び方と条件]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ HTTP | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-3.4 | └ HTTP で終わったスパンの属性を集める |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ 503 BUSINESS_TARGET_DB_TIMEOUT | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |
| OU | OU-1.4 | └ 409 BUSINESS_TARGET_DB_MISMATCH |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 403 ACCESS_DENIED |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[時間（上限の側だけ）]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 4 秒以上、10 秒未満 | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 8 秒未満 |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 5 秒未満 |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[漏らさない]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 応答に接続先・アカウント・例外の文・jdbc・入れた値が無い | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ ログにドライバーの文・無いカラムの名前・パスワード・値が無い | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 失敗ごとに診断の WARN と変換の WARN が1行ずつで、どちらも exception を持たず、診断の WARN は決めたキー（purpose・reason・sqlState・vendorCode・exceptionClass・budgetExceeded）の中だけ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |
| OU | OU-3.5 | └ スパンの属性と指標のタグに値・ラベル・セル・検索の値・名前が無く、道は参照先の検索の道だけ |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[接続と文の数]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 内部DB の同時の最大が 1、対象DB を1回だけ借り、同時に借りず、応答の後に返している |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-4.2 | └ 対象DB の文は1つ（件数の文を流さない。MySQL の一般ログ） |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-4.3 | └ 対象DB を待つ間に内部DB を持たない |  |  |  | ◯ | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C04: `BusinessDataReadTimeoutIT.ReferenceReads#slowRows`（検索の部分） [IT-TC PostgreSQL]（2巡目 段1で3種類の DB から PostgreSQL だけにした。3巡目 伏せ字で、OU-3.3 の WARN の確かめを足した）
- C05: `BusinessDataReadTimeoutIT.ReferenceReads#slowRows`（ラベルの部分） [IT-TC PostgreSQL]（同上）
- C06: `BusinessDataReadTimeoutIT.ReferenceReads#mismatchRows` [IT-TC MySQL・MariaDB・PostgreSQL]（3巡目 伏せ字で、OU-3.3 の WARN の確かめを足した）
- C07: `BusinessDataReadTimeoutIT.ReferenceReads#silentRows`（検索の部分） [IT-TC PostgreSQL]（2巡目 段1で、C09 の OU-4.3 の確かめを足した）
- C08: `BusinessDataReadTimeoutIT.ReferenceReads#silentRows`（ラベルの部分） [IT-TC PostgreSQL]（2巡目 段1で、C10 の OU-4.3 の確かめを足した）
- C11: `BusinessDataConnectionUsageIT.References#connectionsPerRowsRequest`（検索） [IT-TC PostgreSQL・MySQL]（PostgreSQL と MySQL の2組）
- C12: `BusinessDataConnectionUsageIT.References#connectionsPerRowsRequest`（ラベル） [IT-TC PostgreSQL・MySQL]（PostgreSQL と MySQL の2組）
- C14: `BusinessDataTraceExposureIT.ReferenceReads#noValuesInTraces` [IT-TC PostgreSQL] — 一連の要求の後に集めるため1列（段4で、もとの `ReferenceTraceExposureIT` を組にまとめた）
- C15: `BusinessDataReadTimeoutIT.ReferenceReads#refusedTarget`（検索の部分） [IT-TC PostgreSQL]（3巡目 伏せ字で足した。もとの C13 の接続を拒む先の検索を移した）
- C16: `BusinessDataReadTimeoutIT.ReferenceReads#refusedTarget`（ラベルの部分） [IT-TC PostgreSQL]（3巡目 伏せ字で足した。もとの C13 の接続を拒む先のラベルの1件読みを移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段1）: C09・C10（`BusinessDataConnectionUsageIT.References#silentTargetForRows`）は C07・C08（`BusinessDataReadTimeoutIT.ReferenceReads#silentRows`）に含まれる。応答しない対象DB に検索・ラベルを送って 503 UNAVAILABLE になる同じ IN（参照元の表の違いは、対象DB を借りる段で失敗するため結果に効かない）で、C09・C10 にだけあった OU-4.3（対象DB を待つ間に内部DB を持たない）を C07・C08 に足した。定義の取得の同じ組（もとの `BusinessDataConnectionUsageIT.References#silentTargetHoldsNoInternalConnection`）も同じ形でまとめた（「定義の取得: 対象DB の失敗と接続の数」の表）。
- 1つの製品にした（2巡目 段1）: C04・C05 を PostgreSQL だけにした。理由は「定義の取得: 対象DB の失敗と接続の数」の表の変換メモと同じ（OU-3.2 のドライバーの文は `Reads#slowQueries` が3種類の DB で確かめる）。
- `BusinessDataSecretLeakIT.ReferenceReads`（もとの `ReferenceSecretLeakIT`）は機能ごとの決まりのテスト（`SecretLeakIT`）。段4で業務データの機能の1クラスにまとめ、TRACE の確かめはすべて残した（読み取りの監査・トレース・漏えいの表の変換メモ）。消す候補にしない、としていた（3巡目 伏せ字で消した）。
- 消した・移した（3巡目 伏せ字）: `BusinessDataSecretLeakIT` を消し、C13（`ReferenceReads#nothingLeaks`）を外した。5つの読み取りの道・失敗で値・ラベル・セル・検索の値・接続先・ドライバーの文がログと応答に出ないこと、監査が増えないことは、`ApplicationSecretLeakIT.BusinessData`（architecture.md の「アプリ全体の漏えいの防止」の表） の `#referenceReads` が root を TRACE にして受け持つ。接続を拒む先の3つの要求（定義の取得・検索・ラベルの1件読み）の 503 UNAVAILABLE と失敗ごとの WARN の数（OU-3.3）は `BusinessDataReadTimeoutIT.ReferenceReads#refusedTarget` へ移した（検索とラベルは C15・C16、定義の取得は「定義の取得: 対象DB の失敗と接続の数」の表の C22）。時間切れと食い違いの WARN の数は、同じクラスの既存の C04・C05（`#slowRows`）と C06（`#mismatchRows`）に足した。もとの C13 は検索の食い違い（一覧の列が対象DB に無い）でも WARN を数えていたが、検索とラベルの1件読みは同じ読み取りの口を通るため、C06 はラベルの1件読みの食い違いで3種類の DB で確かめる（IN-2.6 は外した）。IN-3.3 と OU-3.4 を外した。OU-3.3 に診断の WARN のキーの限定を書き足した（もとからテストが確かめていた）。
- 重複候補（3巡目 伏せ字）: C15・C16 は、参照先の失敗の Unit の C02（UNAVAILABLE の写し）と OU-1.3 が重なる。IT は実際の接続の失敗と WARN の数を見るため、層の価値がある。C04・C05・C06 の OU-3.3 は、同じ失敗の要求の中で見る（要求を足していない）。
- 消した（3巡目 層の重なり）: C01〜C03（`BusinessDataReadControllerTest#referenceFailures`。参照先の部品が返すラベルの1件読みの TIMEOUT・UNAVAILABLE・MISMATCH を既存の code に写す）と、それだけが ◯ を持っていた行 IN-3.1・IN-4（IN-4.1〜IN-4.3）は、C05（`BusinessDataReadTimeoutIT.ReferenceReads#slowRows` のラベルの部分。503 BUSINESS_TARGET_DB_TIMEOUT）・C08・C16（`#silentRows`・`#refusedTarget` のラベルの部分。503 BUSINESS_TARGET_DB_UNAVAILABLE）・C06（`#mismatchRows`。ラベルの1件読みで 409 BUSINESS_TARGET_DB_MISMATCH）に含まれる。上の「重複候補（3巡目 伏せ字）」の行の Unit の C02 は、今は無い。

### `ReferenceLookup#check`・`ReferenceLookup#countState`（保存前の確かめの口をアプリの部品として直接呼ぶ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値・参照先]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 大文字と小文字だけが違う2つの値（参照先に両方ある） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 後ろに空白の付いた値 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 大文字と小文字を区別するカラムの参照で、大文字と小文字の違う値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 表記の違う小数（等しい値）と違う小数 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 型として読めない値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ MariaDB の PAD SPACE の照合で、後ろの空白の数を変えた値 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 10,000 字ちょうど（基本面・補助面） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 10,001 字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 100 字を超える値 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 複合主キー・主キーの無い表・ビュー・自己参照の参照先 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 読めない参照先 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-1.12 | └ 200 行（長い値の行を除いて）・199 行 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.13 | └ 201 行（長い値の行を除いて）・10,000 行 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.14 | └ LOOKUP の参照先 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.15 | └ 2,000 行の長いラベル |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.16 | └ 当たる値・当たらない値・数えの3つの呼び出しを1つの接続で |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[check]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Found | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1.2 | └ NotFoundOrDenied |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-2 | **[countState]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ Available |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |
| OU | OU-2.2 | └ TooMany |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-2.3 | └ NoPermission |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 渡された接続だけを使う（呼び出し側が借りた1回だけ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ 呼ぶごとに文1つ（MySQL の一般ログ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AbstractReferenceReadIT#checkIsStrict`（大文字と小文字の2つの値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `AbstractReferenceReadIT#checkIsStrict`（後ろの空白） [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `AbstractReferenceReadIT#checkIsStrict`（大文字と小文字を区別するカラム） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractReferenceReadIT#checkIsStrict`（小数） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractReferenceReadIT#checkIsStrict`（読めない値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractReferenceReadIT#checkPadSpace` [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `AbstractReferenceReadIT#checkLengths`（10,000 字） [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractReferenceReadIT#checkLengths`（10,001 字） [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `AbstractReferenceReadIT#checkLengths`（100 字を超える値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractReferenceReadIT#checkShapes`（形の違う参照先） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractReferenceReadIT#checkShapes`（読めない参照先） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractReferenceReadIT#countStates`（200 行・199 行） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractReferenceReadIT#countStates`（201 行・10,000 行） [IT-TC MySQL・MariaDB・PostgreSQL]
- C14: `AbstractReferenceReadIT#countStates`（読めない参照先） [IT-TC MySQL・MariaDB・PostgreSQL]
- C15: `AbstractReferenceReadIT#countStates`（LOOKUP の参照先） [IT-TC MySQL・MariaDB・PostgreSQL]
- C16: `AbstractReferenceReadIT#longLabelsOnEveryPath`（確かめの口の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C17: `BusinessDataConnectionUsageIT.References#checkAndCountStateUseTheGivenConnection` [IT-TC PostgreSQL・MySQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02（後ろの空白1つで NotFoundOrDenied）と C06（後ろの空白の数を変えて確かめる、末尾の「x と空白1つ」の場合）。C02 は C06 に含まれるが、C02 を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない。空白の扱い（MariaDB の PAD SPACE）は製品ごとに違うため、共通の決まりの 5 にも当たらない。
- 表の外の重なり（層の違う確かめ）: この口の確かめは、書き込みの参照の確かめの表（`AbstractReferenceWriteIT#comparisonAndTypes`・`targetShapes`・`lengthBoundary`）が HTTP の作成で同じ値の組を確かめている。口の直接の呼び出しは DB ごとの比べ方を細かく、HTTP は 409 の写しと保存されないことを見るため、消す候補ではない。数の境界（200・201 行）は定義の取得の表の `rowCountBoundaries`・`longValuesAreLeftOut` と同じ参照先を数える。残した（まとめない）: 入口（確かめの口と定義の取得）が違い、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- すべて3種類の DB で流れる。照合順序・空白の扱い（MariaDB の PAD SPACE）は DB ごとに違うため、DB ごとに流す価値がある。

### `BusinessDataWriteController`（作成・更新・削除の結果から応答・業務エラーへの写し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成を呼ぶ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 更新を呼ぶ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 削除を呼ぶ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 結果の型を業務エラーに直す（toException） |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[サービスの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 作成し、生成された主キーを返す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 書いた（更新・削除） |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | **[拒否（WriteRejection）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.1 | 　└ DSL_NOT_APPLIED |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.2 | 　└ TABLE_NOT_FOUND |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.3 | 　└ ACCESS_DENIED |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.4 | 　└ DEFINITION_CHANGED |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.5 | 　└ ROW_OPERATION_NOT_ALLOWED |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.6 | 　└ WRITE_NOT_CONFIGURED |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.7 | 　└ VALIDATION_FAILED |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4.8 | 　└ TARGET_DB_UNAVAILABLE |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.9 | 　└ TARGET_DB_MISMATCH |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4.10 | 　└ DUPLICATE_VALUE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.4.11 | 　└ REFERENCE_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4.12 | 　└ SAVE_REJECTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2.4.13 | 　└ ROW_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4.14 | 　└ ROW_NOT_UNIQUE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4.15 | 　└ TARGET_DB_TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[拒否に付く項目の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ VALIDATION_FAILED に PATTERN_MISMATCH（メッセージつき）と NO_CHANGE（field が空） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.2 | └ DUPLICATE_VALUE にそのカラムの DUPLICATE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.3 | └ SAVE_REJECTED に項目の誤りなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[受け渡し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ サービスに利用者・WriteRequest（操作・主キー・値）・WriteOrigin（IP・利用者のエージェント・URI・traceId）を渡す | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 作成の応答は定義の識別と主キー | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 更新・削除の応答は定義の識別だけ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 削除は値を渡さない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[拒否の状態コードと code]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 404 BUSINESS_DSL_NOT_APPLIED |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 404 BUSINESS_TABLE_NOT_FOUND |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 403 ACCESS_DENIED |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 409 BUSINESS_DEFINITION_CHANGED |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 409 BUSINESS_ROW_OPERATION_NOT_ALLOWED |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 409 BUSINESS_WRITE_NOT_CONFIGURED |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ 400 VALIDATION_FAILED |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.8 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.9 | └ 409 BUSINESS_TARGET_DB_MISMATCH |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.10 | └ 409 BUSINESS_DUPLICATE_VALUE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.11 | └ 409 BUSINESS_REFERENCE_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.12 | └ 409 BUSINESS_SAVE_REJECTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.13 | └ 404 BUSINESS_ROW_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.14 | └ 409 BUSINESS_ROW_NOT_UNIQUE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.15 | └ 503 BUSINESS_TARGET_DB_TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[項目の誤りの写し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ field・reason・message（ja・en）だけを写し、definitionChanged は偽 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ DUPLICATE の fieldErrors を写す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.3 | └ カラムを示さない 409 は追加の項目を付けない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataWriteControllerTest#create` [Unit]（3巡目 伏せ字で、応答の文字列の形の表明を消した）
- C04: `BusinessDataWriteControllerTest#updateAndDelete`（更新の部分） [Unit]
- C05: `BusinessDataWriteControllerTest#updateAndDelete`（削除の部分） [Unit]
- C06: `BusinessDataWriteControllerTest#rejections`（DSL_NOT_APPLIED の場合） [Unit]
- C07: `BusinessDataWriteControllerTest#rejections`（TABLE_NOT_FOUND の場合） [Unit]
- C08: `BusinessDataWriteControllerTest#rejections`（ACCESS_DENIED の場合） [Unit]
- C09: `BusinessDataWriteControllerTest#rejections`（DEFINITION_CHANGED の場合） [Unit]
- C10: `BusinessDataWriteControllerTest#rejections`（ROW_OPERATION_NOT_ALLOWED の場合） [Unit]
- C11: `BusinessDataWriteControllerTest#rejections`（WRITE_NOT_CONFIGURED の場合） [Unit]
- C12: `BusinessDataWriteControllerTest#rejections`（VALIDATION_FAILED の場合） [Unit]
- C13: `BusinessDataWriteControllerTest#rejections`（TARGET_DB_UNAVAILABLE の場合） [Unit]
- C14: `BusinessDataWriteControllerTest#rejections`（TARGET_DB_MISMATCH の場合） [Unit]
- C15: `BusinessDataWriteControllerTest#rejections`（DUPLICATE_VALUE の場合） [Unit]
- C16: `BusinessDataWriteControllerTest#rejections`（REFERENCE_NOT_FOUND の場合） [Unit]
- C17: `BusinessDataWriteControllerTest#rejections`（SAVE_REJECTED の場合） [Unit]
- C18: `BusinessDataWriteControllerTest#rejections`（ROW_NOT_FOUND の場合） [Unit]
- C19: `BusinessDataWriteControllerTest#rejections`（ROW_NOT_UNIQUE の場合） [Unit]
- C20: `BusinessDataWriteControllerTest#rejections`（TARGET_DB_TIMEOUT の場合） [Unit]
- C21: `BusinessDataWriteControllerTest#fieldErrors`（VALIDATION_FAILED の部分） [Unit]
- C22: `BusinessDataWriteControllerTest#fieldErrors`（DUPLICATE_VALUE の部分） [Unit]
- C23: `BusinessDataWriteControllerTest#fieldErrors`（SAVE_REJECTED の部分） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C16（REFERENCE_NOT_FOUND を 409 に写す）と C25（REFERENCE_NOT_FOUND に2つのカラムの誤りを付けて 409 と fieldErrors を写す）は、OU-3.11 が重なる。C25 の方が広く、C16 は `@CsvSource` の1行のため、残してもかまわない（写しの全組の表として意味がある）。同じ層の弱い重なり。
- 各列は HTTP の結合テスト（作成・更新・削除の拒否の表）の列と OU が重なる（例: C15・C22 と一意の重なりの 409、C17・C23 と CHECK の 409）。Unit は写しの全組を、IT は原因から code に至る道を確かめるため、消す候補ではない。
- 消した（3巡目 伏せ字）: C24（`BusinessDataWriteControllerTest#requestStringForms`。要求の型の toString は件数だけで、主キーと値を出さない）はメソッドごと消し（IN-1.5 と OU-5 を外した）、C01 の、作成の応答の toString に主キーの値を出さない表明（もとの OU-1.6）を消した。本体の型ごとの toString の上書きを外したため。
- 消した（3巡目 層の重なり）: 次の列と、それだけが ◯ を持っていた行 IN-1.6・IN-2.2・IN-3.4〜IN-3.6・OU-1.3・OU-2（OU-2.1）・OU-4.4・OU-4.5 は IT に含まれる。
  - C02・C03（`BusinessDataWriteControllerTest#createWithoutKeyAndAccessLevel`。主キーを返さない作成の key が null、クラスがログインだけで呼べる、作成が 201）は、`AbstractBusinessDataWriteIT#createWithoutKey`（「作成・更新・削除: 正常と値の保存」の表の C05。主キーの無い表の作成が 201 で、応答に key が無い）と `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（「書き込みの API（作成・更新・削除）: 認可（401・403・2xx）と判定の順」の表の C01・C02・C04・C08・C12。未ログインと停止中は 401、権限を持つ普通の利用者は作成 201・更新と削除 200）に含まれる。`BusinessDataWriteAuthorizationApiIT` は、調べの報告の「同じことを確かめる側」に挙がっていない IT。
  - C25（`#referenceRejectionBeforeSaving`。2つのカラムの REFERENCE_NOT_FOUND を 409 BUSINESS_REFERENCE_NOT_FOUND と、そのままの fieldErrors に写す）は `AbstractReferenceWriteIT#allRejections`（「作成・更新の保存前の参照の確かめ（値と結果）」の表の C06。2つの参照の欠けで 409 と、2つの fieldErrors を DSL の順で）に含まれる。
  - C26・C27（`#requiredReferenceDeadEnd`。参照の行き止まりはカラムつきの NOT_EDITABLE_NOT_NULL で 409 BUSINESS_REFERENCE_NOT_FOUND、DB の NOT NULL の写しは field が空のまま 409 BUSINESS_SAVE_REJECTED）は、`AbstractReferenceWriteIT#requiredGrid`（「作成の保存前の参照の確かめ（必須の参照の表）」の C07〜C09・C11〜C13。入力できない必須の参照の空・NULL・無しが 409 BUSINESS_REFERENCE_NOT_FOUND と、そのカラムの NOT_EDITABLE_NOT_NULL）と `#absentWithoutRequiredUsesTheDatabase`（同じ表の C20。409 BUSINESS_SAVE_REJECTED と、field が空の NOT_EDITABLE_NOT_NULL）に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の列は消さなかった。
  - C01（`#create`）: サービスに渡す WriteOrigin（送り元の IP・利用者のエージェント・道・追跡の ID）を表明する IT が無い（`BusinessDataWriteAuditIT#successes` は監査の行の種類・結果・実行者・作業ロール・表・detail だけを読む）。
  - C04・C05（`#updateAndDelete`）: 更新と削除の応答が定義の識別を返すことを表明する IT が無い（IT は 200 の状態コードだけを見る）。
  - C06〜C20（`#rejections`）: 書き込みの API の DSL 未適用（C06。404 BUSINESS_DSL_NOT_APPLIED）を確かめる IT が無い（調べの報告の「IT が無い単純な業務の道」の 6）。ほかの 14 の code は書き込みの IT が状態コードと code で見るが、1つの `@CsvSource` のため、メソッドごと残した。
  - C21〜C23（`#fieldErrors`）は、調べの報告で要判断（残す）。

### `POST /api/tables/rows`（作成）・`PATCH /api/tables/rows`（更新）・`POST /api/tables/rows/delete`（削除）: 正常と値の保存

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 更新 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 削除 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[表]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 自動で採番する主キーの表 | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ PostgreSQL の serial の主キーの表 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 大文字と小文字の混じる名前の、生成された主キー |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 予約語の名前の、生成された主キー |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 主キーの無い表 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 複合主キーで、/ % ? # 空白 引用符を含む値 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ ON DELETE CASCADE の子を持つ親 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.8 | └ 符号なしの整数の列（MySQL・MariaDB）、PostgreSQL では int4 の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 一部のカラムだけを送る | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 同じ値を2回、違う値で3回目 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 日時（秒の端数 6 桁）と、読んだ文字の送り返し |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 分の端数の時差つき日時と、時差なしの日時 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 空の文字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ null |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ bigint の上下限・decimal(38,10)・NULL |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.8 | └ 時差つき日時の3つの書き方と、JVM の時差を変えた作成 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.9 | └ 日時の秒の端数がちょうど 6 桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.10 | └ 引用符・セミコロン・-- ・バッククォート・改行を含む値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.11 | └ 符号なしの上限と 0（PostgreSQL では負の値） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.12 | └ 普通の値 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 200 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[書いた行（別の接続で読み直す）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 送ったカラムだけを書き、既定の値が入り、送らないカラムは NULL | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 応答の key は生成された主キーだけで、definitionId を返す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 主キーを自動で採番する | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 生成された主キーをその名前で返し、その主キーで詳細を読める |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 主キーの無い表は key を返さない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 変えたカラムだけを書き、ほかのカラムはそのまま、最後の書き込みが残る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 6 桁を保ち、送り返しても変わらない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.8 | └ 時差を UTC にそろえて書き、時差なしは UTC とみなす |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ 空の文字は空、null は NULL で書く |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 1行だけを指して変える・消す |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ 子は DB が消す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.12 | └ 桁を丸めずに書く |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.13 | └ どの書き方でも同じ時点として書く |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.14 | └ 値を文字のまま書く |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.15 | └ 列の範囲いっぱいの値を書く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.16 | └ 書き込みは書き込みのアカウント、読み取りは読み取りのアカウントで接続する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.17 | └ 表が消えていない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `AbstractBusinessDataWriteIT#createSentColumnsOnly` [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `AbstractBusinessDataWriteIT#createSerial` [IT-TC MySQL・MariaDB・PostgreSQL]（MySQL・MariaDB は assume で飛ばす。実際は PostgreSQL だけ）
- C03: `AbstractBusinessDataWriteIT#generatedKeyNames`（大文字と小文字の混じる名前） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractBusinessDataWriteIT#generatedKeyNames`（予約語の名前。詳細で読む部分を含む） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractBusinessDataWriteIT#createWithoutKey` [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractBusinessDataWriteIT#updateChangedColumns` [IT-TC MySQL・MariaDB・PostgreSQL] — 一連の流れのため1列
- C07: `AbstractBusinessDataWriteIT#temporalWrites`（6 桁と送り返しの部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractBusinessDataWriteIT#temporalWrites`（時差の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `AbstractBusinessDataWriteIT#emptyAndNull`（空の文字） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractBusinessDataWriteIT#emptyAndNull`（null） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractBusinessDataWriteIT#compositeKey`（更新の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractBusinessDataWriteIT#compositeKey`（削除の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractBusinessDataWriteIT#deleteAndReferences`（CASCADE の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C14: `AbstractBusinessDataWriteIT#boundaryValues`（書ける部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C15: `AbstractBusinessDataWriteIT#zonedValues` [IT-TC MySQL・MariaDB・PostgreSQL] — 4回の作成の後に比べるため1列
- C16: `AbstractBusinessDataWriteIT#fractionBoundary`（6 桁の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C17: `AbstractBusinessDataWriteIT#injection` [IT-TC MySQL・MariaDB・PostgreSQL]（段4で名前の部分を `injectionInNames` に分け、表が消えていないことの確かめを両方に置いた）
- C18: `AbstractBusinessDataWriteIT#unsignedRanges`（書ける部分。PostgreSQL と MySQL・MariaDB で分岐） [IT-TC MySQL・MariaDB・PostgreSQL]
- C19: `AbstractBusinessDataWriteIT#accounts` [IT-TC MySQL・MariaDB・PostgreSQL]（検索も1回送る）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C16（作成で 6 桁を保つ）と `temporalWrites` の 6 桁の部分（更新で 6 桁を保つ）は、OU-2.7 が重なる。操作（作成と更新）が違うが、日時の束ね方は同じ部品の見込み [要確認: 作成と更新で日時の束ね方の部品が同じか]。残した（まとめない）: 同じ部品だとしても、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。日時の束ね方は製品ごとの型の写しを通るため、共通の決まりの 5 にも当たらない。
- すべて3種類の DB で流れる。値の束ね方・生成された主キーの読み方は DB ごとに違うため、DB ごとに流す価値がある。

### `POST /api/tables/rows`（作成）・`PATCH /api/tables/rows`（更新）・`POST /api/tables/rows/delete`（削除）: 拒否と巻き戻し

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ 更新 |  | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ |  | ◯ | ◯ |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-1.3 | └ 削除 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[原因]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DB で NOT NULL のカラムを送らない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 当たる行が無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 主キーが2行に当たる |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 削除を制限する参照を持つ親 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ DSL と DB の両方で一意のカラムに重なる値 |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ DSL だけで一意のカラムに重なる値 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ DB だけで一意のカラムに重なる値 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 一意の確かめの後に、別のトランザクションが同じ値を確定する |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 外部キーの参照先が無い |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 利用者が入力できないカラムの NOT NULL |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 入力したカラム1つを null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 入力したカラム2つを null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ CHECK の違反 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ 更新できないビューへの作成 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ DB が書式の誤りで拒む値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.16 | └ PostgreSQL の NUL の文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.17 | └ MySQL・MariaDB の TIMESTAMP の範囲の外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.18 | └ MySQL・MariaDB の latin1 の外の文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.19 | └ デッドロック |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.20 | └ 直列化の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.21 | └ 別の接続が行を排他している |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.22 | └ 符号なしの列に負の値・上限を超える値（MySQL・MariaDB）、int4 の範囲を超える値（PostgreSQL） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.23 | └ 符号つきの列に、符号つきの上限を超え符号なしの上限の内の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.24 | └ 符号つきの列に下限を超える値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.25 | └ bigint の上限を超える値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.26 | └ 日時の秒の端数が 7 桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.27 | └ 読めない日時の形（ゼロ日付・24:00・infinity・SQL の断片） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.28 | └ 表の名前に SQL の断片 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.29 | └ カラムの名前に SQL の断片・バッククォート・改行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.30 | └ 主キーの無い表の更新・削除 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 400 VALIDATION_FAILED | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |
| OU | OU-1.2 | └ 404 BUSINESS_ROW_NOT_FOUND |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 404 BUSINESS_TABLE_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 409 BUSINESS_ROW_NOT_UNIQUE |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 409 BUSINESS_SAVE_REJECTED |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 409 BUSINESS_DUPLICATE_VALUE |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 409 BUSINESS_REFERENCE_NOT_FOUND |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 409 BUSINESS_ROW_OPERATION_NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.9 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[fieldErrors]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ そのカラムの REQUIRED | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ そのカラムの DUPLICATE |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ field が空の DUPLICATE（DSL で一意でないカラムは示さない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ そのカラムの REFERENCE_NOT_FOUND |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ field が空の NOT_EDITABLE_NOT_NULL |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ そのカラムの NOT_NULL |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ field が空の NOT_NULL |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ fieldErrors なし |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ そのカラムの OUT_OF_RANGE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.10 | └ そのカラムの TOO_MANY_DIGITS |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.11 | └ field が空の NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 書かない・変えない（巻き戻す） | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 表が消えていない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `AbstractBusinessDataWriteIT#requiredFromDatabase` [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `AbstractBusinessDataWriteIT#rowCounts`（0行の部分。更新と削除） [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `AbstractBusinessDataWriteIT#rowCounts`（2行の部分。更新と削除） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractBusinessDataWriteIT#deleteAndReferences`（制限の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractBusinessDataWriteIT#duplicates`（DSL と DB の一意） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractBusinessDataWriteIT#duplicates`（DSL だけの一意） [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `AbstractBusinessDataWriteIT#duplicates`（DB だけの一意） [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractBusinessDataWriteIT#duplicates`（更新での重なり。同じ行の同じ値は通る部分も含む） [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `AbstractBusinessDataWriteIT#duplicateAfterPrecheck` [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractBusinessDataWriteIT#missingReference`（作成） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractBusinessDataWriteIT#missingReference`（更新） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractBusinessDataWriteIT#notNull`（入力できないカラム） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractBusinessDataWriteIT#notNull`（1つを null） [IT-TC MySQL・MariaDB・PostgreSQL]
- C14: `AbstractBusinessDataWriteIT#notNull`（2つを null） [IT-TC MySQL・MariaDB・PostgreSQL]
- C15: `AbstractBusinessDataWriteIT#databaseRejections`（CHECK） [IT-TC MySQL・MariaDB・PostgreSQL]
- C16: `AbstractBusinessDataWriteIT#databaseRejections`（ビュー） [IT-TC MySQL・MariaDB・PostgreSQL]
- C17: `AbstractBusinessDataWriteIT#databaseRejections`（書式の誤り） [IT-TC MySQL・MariaDB・PostgreSQL]
- C18: `AbstractBusinessDataWriteIT#postgresNul` [IT-TC MySQL・MariaDB・PostgreSQL]（MySQL・MariaDB は assume で飛ばす）
- C19: `AbstractBusinessDataWriteIT#mysqlRanges`（TIMESTAMP） [IT-TC MySQL・MariaDB・PostgreSQL]（PostgreSQL は assume で飛ばす）
- C20: `AbstractBusinessDataWriteIT#mysqlRanges`（latin1） [IT-TC MySQL・MariaDB・PostgreSQL]（PostgreSQL は assume で飛ばす）
- C21: `AbstractBusinessDataWriteIT#conflicts`（デッドロック） [IT-TC MySQL・MariaDB・PostgreSQL]
- C22: `AbstractBusinessDataWriteIT#conflicts`（直列化の失敗） [IT-TC MySQL・MariaDB・PostgreSQL]
- C23: `AbstractBusinessDataWriteIT#conflicts`（排他の待ち） [IT-TC MySQL・MariaDB・PostgreSQL]
- C24: `AbstractBusinessDataWriteIT#unsignedRanges`（範囲の外の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C25: `AbstractBusinessDataWriteIT#unsignedRanges`（符号つきの上限の部分） [IT-TC MySQL・MariaDB・PostgreSQL]（MySQL・MariaDB の分岐だけ）
- C26: `AbstractBusinessDataWriteIT#unsignedRanges`（符号つきの下限の部分） [IT-TC MySQL・MariaDB・PostgreSQL]（MySQL・MariaDB の分岐だけ）
- C27: `AbstractBusinessDataWriteIT#boundaryValues`（上限を超える部分。PostgreSQL は 400 OUT_OF_RANGE、MySQL・MariaDB は 409 SAVE_REJECTED） [IT-TC MySQL・MariaDB・PostgreSQL]
- C28: `AbstractBusinessDataWriteIT#fractionBoundary`（7 桁の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C29: `AbstractBusinessDataWriteIT#temporalWrites`（読めない形の部分） [IT-TC MySQL・MariaDB・PostgreSQL]
- C30: `AbstractBusinessDataWriteIT#injectionInNames`（表の名前の部分） [IT-TC PostgreSQL]（段4で `injection` から分け、MySQL・MariaDB の子クラスでは assume で飛ばす）
- C31: `AbstractBusinessDataWriteIT#injectionInNames`（カラムの名前の部分） [IT-TC PostgreSQL]（同上）
- C32: `AbstractBusinessDataWriteIT#structural` [IT-TC MySQL・MariaDB・PostgreSQL]（MySQL・MariaDB は assume で飛ばす）

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C30・C31（DSL に無い表の名前・カラムの名前）を段4で `injectionInNames` に分け、PostgreSQL の1回だけにした。表の名前は `TableAccessResolver` の解決（⑤ より前）、カラムの名前は `WriteRequestValidator` の確かめ（⑨）で、どちらも書き込みの口と ⑩ の参照の段（対象DB を読む）より前に、適用中の DSL の名前と照らして決まる。C32 は段3で同じ形にした（⑥ の構造の決まり）。
- 残した（まとめない）: C28（`fractionBoundary` の 7 桁）と C29（`temporalWrites` の読めない形）。拒否そのものは対象DB を読む前の検証だが、秒の端数の桁の上限と受け渡しの型（日時かどうか）は、製品ごとの型の名前（PostgreSQL の timestamp・MySQL・MariaDB の datetime など）を写す `ColumnValueCodec#kind`（`valueType`・`fractionDigits`）で決まる。ゼロ日付（MySQL）や infinity（PostgreSQL）のような製品ごとの特別な値を DB へ渡さずに拒めるかは、その製品の型の写しに依るため（共通の決まりの 5 の「日時の型・製品ごとの違いを通るケース」）、3種類の DB に残した。
- 重複候補: C06 と C09 は、どちらも作成で 409 DUPLICATE_VALUE とそのカラムを返す。C09 は確かめの後の競り合いという別の道を通るため、IN が違い重複ではない。
- 表の外の重なり: 書き込みの監査の表の `BusinessDataWriteAuditIT#recordedFailures` は、当たらない行・一意・外部キー・CHECK・食い違いの拒否を PostgreSQL で起こして監査を見る。状態コードの確かめが重なるが、目的（監査の理由）が違う。

### 書き込みの API（作成・更新・削除）: 認可（401・403・2xx）と判定の順

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 更新 |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ 削除 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2 | **[利用者]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログインしていない | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 利用を停止された利用者 |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ その操作の権限だけを欠く（作成は作成の補助権限なし、更新は表が READ、削除は削除の補助権限なし） |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 書ける利用者 |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.5 | └ 表が NONE（補助権限はあり） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 表が READ（補助権限なし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 作業ロールの切り替えと割り当ての変更 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 普通の要求 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 当たる行の無い主キー |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 主キーの無い表の更新 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 古い DSL の定義の識別 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 別の作業ロールの定義の識別 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.6 | └ 定義の識別なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.7 | └ DSL に無いスキーマ（内部DB のスキーマの名前） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.8 | └ DSL に無い表（内部DB の表の名前） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.9 | └ 値で主キーを書き換える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.10 | └ DSL に無いカラムを値に足す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 401 AUTHENTICATION_REQUIRED | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 403 ACCESS_DENIED |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 201 |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 200 |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 409 BUSINESS_ROW_OPERATION_NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 409 BUSINESS_DEFINITION_CHANGED |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ 404 BUSINESS_TABLE_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.8 | └ 400 VALIDATION_FAILED と、主キーのカラムの NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 400 VALIDATION_FAILED と、field が空の NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 404 BUSINESS_ROW_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 書き込みの接続を借りない | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2.2 | └ 別の接続で読み直した行が操作のとおり（拒否では変わらない） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.3 | └ 作業ロールの切り替え・割り当ての変更が次の要求で効く（前の定義の識別は 409） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ NONE は行の有無より先に 403 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 主キーの決まりの 409 は 403 より先 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（作成・未ログイン） [IT-TC PostgreSQL]
- C02: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（作成・停止中） [IT-TC PostgreSQL]
- C03: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（作成・その権限だけを欠く） [IT-TC PostgreSQL]
- C04: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（作成・書ける利用者） [IT-TC PostgreSQL]
- C05: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（更新・未ログイン） [IT-TC PostgreSQL]
- C06: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（更新・停止中） [IT-TC PostgreSQL]
- C07: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（更新・その権限だけを欠く） [IT-TC PostgreSQL]
- C08: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（更新・書ける利用者） [IT-TC PostgreSQL]
- C09: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（削除・未ログイン） [IT-TC PostgreSQL]
- C10: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（削除・停止中） [IT-TC PostgreSQL]
- C11: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（削除・その権限だけを欠く） [IT-TC PostgreSQL]
- C12: `BusinessDataWriteAuthorizationApiIT.Writes#authorization`（削除・書ける利用者） [IT-TC PostgreSQL]
- C13: `BusinessDataWriteAuthorizationApiIT.Writes#switchesOnTheNextRequest` [IT-TC PostgreSQL] — 一連の流れのため1列（段4で、保存前の参照の確かめの同じ確かめ（もとの `ReferenceWriteAuthorizationApiIT#switchesOnTheNextRequest`）を消して、この列に任せた）
- C14: `BusinessDataWriteAuthorizationApiIT.Writes#orderOfChecks`（NONE と無い行） [IT-TC PostgreSQL]
- C15: `BusinessDataWriteAuthorizationApiIT.Writes#orderOfChecks`（主キーの無い表と READ） [IT-TC PostgreSQL]
- C16: `BusinessDataWriteAuthorizationApiIT.Writes#orderOfChecks`（古い定義） [IT-TC PostgreSQL]
- C17: `BusinessDataWriteAuthorizationApiIT.Writes#orderOfChecks`（別の作業ロールの定義） [IT-TC PostgreSQL]
- C18: `BusinessDataWriteAuthorizationApiIT.Writes#orderOfChecks`（定義の識別なし） [IT-TC PostgreSQL]
- C19: `BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（無いスキーマ） [IT-TC PostgreSQL]
- C20: `BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（無い表） [IT-TC PostgreSQL]
- C21: `BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（主キーの書き換え） [IT-TC PostgreSQL]
- C22: `BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（無いカラム） [IT-TC PostgreSQL]
- C23: `BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（無い行の更新と削除） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C22（DSL に無いカラムで 400、field が空の NOT_ALLOWED）は、作成・更新・削除の拒否の表の `AbstractBusinessDataWriteIT#injectionInNames`（カラムの名前の部分）と、参照の確かめの表の `AbstractReferenceWriteIT#extraColumnIsNotAllowed`（余分なカラム）と同じ OU の組（作成か更新かの違いはある）。どれも DB に触れる前の検証で、3つのクラスに分かれて合わせて7回流れていたが、段4で後の2つを PostgreSQL だけにし、3回になった。残した（まとめない）: C22 に寄せてほかの2つの名前の部分を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため（作成か更新かの入口も違う）。
- 残した（まとめない）: C23（無い行の更新と削除で 404）と、作成・更新・削除の拒否の表の `AbstractBusinessDataWriteIT#rowCounts`（0行の部分。3種類の DB）。同じ IN・OU の組。`rowCounts` の側は 2行の 409 と組で意味がある。C23 の部分を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため、まとめない（C23 は team.md の「IDOR と一括代入」の確かめの一部でもある）。
- 重複候補: C15（READ の利用者の主キーの無い表の更新で 409）は、`AbstractBusinessDataWriteIT#structural`（書ける利用者で 409）と `BusinessDataWriteAuditIT#keyRuleOnlyForHolders` と同じ 409 を見る。C15 の目的は 403 より先であることの判定の順で、IN（利用者）が違う。重複ではない。
- C16 は、書き込みの監査の表の `BusinessDataWriteAuditIT#notRecorded`（古い定義の 409 は監査に残らない）と同じ引き金を使う。目的が違う。
- まとめた: 段4で、もとの `BusinessDataWriteAuthorizationApiIT` と、保存前の参照の確かめの認可（もとの `ReferenceWriteAuthorizationApiIT`）を、同じ形のアプリ（対象DB の読み取りと書き込みのアカウントを設定し、接続を数える部品 `CountingDataSourceConfig` を足したもの）を使い回す `BusinessDataWriteAuthorizationApiIT` の組 `Writes`・`ReferenceWrites` にまとめた。見本のスキーマを1つ作って両方の組の表を置き、2つの組は別の表に書く。表の行（401・403・2xx）はすべて残した。もとの `ReferenceWriteAuthorizationApiIT` のアプリは接続を数える部品を持たなかったが、部品は接続を貸す部品を包んで数えるだけで、振る舞いを変えない。
- まとめた: C13 に、保存前の参照の確かめの「権限の変更が直後の要求に効く」の確かめ（もとの `ReferenceWriteAuthorizationApiIT#switchesOnTheNextRequest`）を任せ、そちらを消した（参照の確かめの認可と判定の順の表の変換メモ）。
- 認証の失敗（401）と権限ごとの 401・403・2xx の表は決まりで必要なテスト。消す候補にしない。

### 書き込みの API（作成・更新・削除）: 本文と値の上限・書き込みの設定が無いとき・DSL に無い値の名前

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 更新 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.3 | └ 削除 |  |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[本文の大きさ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 作成の本文がちょうど 4 MiB | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 作成・更新の本文が 4 MiB と 1 バイト |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 作成の本文が 4 MiB と 1 バイトで、値も型として読めない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 削除の本文がちょうど 64 KB（当たる行は無い） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 削除の本文が 64 KB と 1 バイト |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 100 カラムに 4 バイトの文字を 10,000 字ずつ（約 4,000,000 バイト） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[値と主キー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 値が 10,000 字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 値が 10,001 字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 主キーの値が 1,000 字 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 主キーの値が 1,001 字 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.5 | └ 値の名前に DSL に無い数万字の名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-3.6 | └ 値の名前に DSL に無い記号（バッククォート・SQL の断片・改行）の名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[書き込みの資格情報の設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 両方とも無い |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.2 | └ ユーザー名だけ（パスワードが空） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.3 | └ パスワードだけ（ユーザー名が空） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.4 | └ 両方ある | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-5 | **[利用者と条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 書ける利用者 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-5.2 | └ 読むだけの利用者も送る |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-5.3 | └ TRACE のログを有効にする |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 200 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 404（上限ちょうどは受け付ける） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400 VALIDATION_FAILED |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.5 | └ 413 PAYLOAD_TOO_LARGE |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 書ける利用者の作成・削除は 409 BUSINESS_WRITE_NOT_CONFIGURED |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.7 | └ 読むだけの利用者の作成は 403 のまま |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[状態と本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 書いた・消した | ◯ |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 書かない・変えない |  | ◯ |  | ◯ |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.3 | └ 本文に入れた値・主キー・名前を返さない |  |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2.4 | └ fieldErrors にそのカラムの TOO_LONG |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ fieldErrors を付け、本文は 4,000 字未満 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-3 | **[読み取りとログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 検索は 200 のまま |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.2 | └ 定義の writeConfigured が偽で、operations に書き込みの操作が無い |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.3 | └ 書き込みの設定の欠けの WARN を出さない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ 欠けた項目の名前だけの WARN が1行 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-3.5 | └ ログに資格情報が無い |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.6 | └ TRACE の呼び出しの追跡が出ていて、ログに名前が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataWriteRequestLimitIT#createBodyBoundary`（ちょうど） [IT-TC PostgreSQL]
- C02: `BusinessDataWriteRequestLimitIT#createBodyBoundary`（1 バイト超え） [IT-TC PostgreSQL]
- C03: `BusinessDataWriteRequestLimitIT#createBodyBoundary`（超えと型の誤り） [IT-TC PostgreSQL]
- C04: `BusinessDataWriteRequestLimitIT#updateAndDeleteBodyBoundary`（更新の 1 バイト超え） [IT-TC PostgreSQL]
- C05: `BusinessDataWriteRequestLimitIT#updateAndDeleteBodyBoundary`（削除のちょうど） [IT-TC PostgreSQL]
- C06: `BusinessDataWriteRequestLimitIT#updateAndDeleteBodyBoundary`（削除の 1 バイト超え） [IT-TC PostgreSQL]
- C07: `BusinessDataWriteRequestLimitIT#largestBody` [IT-TC PostgreSQL]
- C08: `BusinessDataWriteRequestLimitIT#valueLength`（10,000 字） [IT-TC PostgreSQL]
- C09: `BusinessDataWriteRequestLimitIT#valueLength`（10,001 字） [IT-TC PostgreSQL]
- C10: `BusinessDataWriteRequestLimitIT#keyLength`（1,000 字） [IT-TC PostgreSQL]
- C11: `BusinessDataWriteRequestLimitIT#keyLength`（1,001 字） [IT-TC PostgreSQL]
- C12: `BusinessDataWriteNotConfiguredIT#notConfigured`（両方とも無い） [IT-TC PostgreSQL] — 起動から確かめまでの一連の流れのため1列
- C13: `BusinessDataWriteNotConfiguredIT#notConfigured`（ユーザー名だけ） [IT-TC PostgreSQL]
- C14: `BusinessDataWriteNotConfiguredIT#notConfigured`（パスワードだけ） [IT-TC PostgreSQL]
- C18: `BusinessDataWriteRequestLimitIT#longOrOddValueNamesLeaveNoTrace`（作成・長い名前） [IT-TC PostgreSQL]（3巡目 伏せ字で足した。C18〜C20 は、もとの C15〜C17 `BusinessDataSecretLeakIT.Writes#unknownValueNamesLeaveNoTrace` を移したもの）
- C19: `BusinessDataWriteRequestLimitIT#longOrOddValueNamesLeaveNoTrace`（作成・記号の名前） [IT-TC PostgreSQL]
- C20: `BusinessDataWriteRequestLimitIT#longOrOddValueNamesLeaveNoTrace`（更新・長い名前） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C13 と C14 は同じ OU の組で、IN は欠けた項目が違うだけ（WARN の items の値が違う）。どちらの欠けでも同じ分岐を通るかはテストのコードから言い切れないため、組として残してよい。弱い重複。
- 重複候補: C16（記号の名前で 400。3巡目 伏せ字で C19 へ移した）は、作成・更新・削除の拒否の表の `AbstractBusinessDataWriteIT#injectionInNames`（カラムの名前に SQL の断片で 400 NOT_ALLOWED）と IN がほぼ同じ。C16 は TRACE のログと本文を見る、`injectionInNames` は表が消えていないことと field が空の NOT_ALLOWED を見る。`injectionInNames` は段4で PostgreSQL だけにした（もとは `injection` の名前の部分で3種類の DB）。残した（まとめない）: OU が違い、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 表の外の重なり: 作成の「超えと型の誤りで 413 が先」は、読み取りの API の上限の表の `BusinessDataRequestLimitIT#payloadTooLargeComesFirst` と同じ判定の順（道が違う）。
- 移した（3巡目 伏せ字）: C15〜C17 は `BusinessDataWriteRequestLimitIT#longOrOddValueNamesLeaveNoTrace`（C18〜C20）へ移した。`BusinessDataSecretLeakIT` を消したため。入力（値の対応表の長い名前・記号の名前の作成と、長い名前の更新）と確かめ（どれも 400、応答に名前が写らず 4,000 字未満で fieldErrors を持つ、TRACE の追跡が出ていてログに名前が無い）は変えていない。書き込む表を見本のスキーマの `item`（更新は既にある主キー 1 の行）に替えた。TRACE は要求の間だけ有効にする（もとと同じ）。

### 書き込みの API（作成・更新・削除）: 対象DB の失敗・接続の数・トレース・漏えい

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 作成で主キーが重なり、違反の後の確かめを通る |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 更新 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 削除 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 作成・更新・削除と、一意・外部キー・CHECK の違反と型の誤りの一連 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[対象DB の状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正常 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ つないだ後に、書き込みの文の段で止まる | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ つないだ後に、確定の段で止まる |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ つないだ後に、違反の後のセーブポイントへの戻しの段で止まる |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 応答しない対象DB |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 接続を拒む番号 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[条件]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 終わったスパンの属性を集める |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 |  |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-1.2 | └ 200 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 409 |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-1.4 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 503 BUSINESS_TARGET_DB_TIMEOUT |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[時間（上限の側だけ）]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 25 秒未満 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 8 秒未満 |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3 | **[状態]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 保存されない | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ 監査は BUSINESS_ROW_CREATED・UNKNOWN・BUSINESS_TARGET_DB_TIMEOUT（保存されたか分からない） |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 止めを解いた次の作成は 201 で 5 秒未満 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-4 | **[漏らさない]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 応答とアプリのログに接続先・アカウント・パスワード・jdbc・入れた値が無い | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-4.2 | └ ログの WARN は決めたキー（purpose・stage・reason・sqlState・vendorCode・exceptionClass）だけで exception を持たない |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.3 | └ スパンの属性と指標のタグに値・主キー・スキーマ・アカウントが無く、道は作成・更新の道と削除の道だけ |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-5 | **[接続]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 書き込みの接続を1回だけ借り、内部DB の同時の最大が 1、読み取りの接続を借りず、同時に借りない |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataWriteTimeoutIT.Writes#stallAfterConnecting`（書き込みの文の段） [IT-TC MySQL・MariaDB・PostgreSQL] — 段のループを3列に分けた
- C02: `BusinessDataWriteTimeoutIT.Writes#stallAfterConnecting`（確定の段） [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `BusinessDataWriteTimeoutIT.Writes#stallAfterConnecting`（違反の後の戻しの段） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `BusinessDataWriteTimeoutIT.Writes#unavailableTargets`（応答しない） [IT-TC PostgreSQL]（3巡目 伏せ字で、`@DisplayName` を「a silent target and a refused port are 503 UNAVAILABLE at the borrow stage without writing, and the refused create logs WARNs with only the diagnostic keys」に変えた）
- C05: `BusinessDataWriteTimeoutIT.Writes#unavailableTargets`（接続を拒む） [IT-TC PostgreSQL]（3巡目 伏せ字で、OU-4.2 の WARN の確かめを足した）
- C06: `BusinessDataConnectionUsageIT.Requests#connectionsPerRequest`（CREATE） [IT-TC PostgreSQL・MySQL]（PostgreSQL と MySQL の2組）
- C07: `BusinessDataConnectionUsageIT.Requests#connectionsPerRequest`（CREATE_VIOLATION） [IT-TC PostgreSQL・MySQL]（PostgreSQL と MySQL の2組）
- C08: `BusinessDataConnectionUsageIT.Requests#connectionsPerRequest`（UPDATE） [IT-TC PostgreSQL]
- C09: `BusinessDataConnectionUsageIT.Requests#connectionsPerRequest`（DELETE） [IT-TC PostgreSQL]
- C10: `BusinessDataTraceExposureIT.Writes#noNamesOrValuesInTraces` [IT-TC PostgreSQL] — 一連の要求の後に集めるため1列（段4で、もとの `BusinessDataWriteTraceExposureIT` を組にまとめた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: もとの `ReferenceWriteTimeoutIT` の `failures` の接続を拒む部分を、段4で `BusinessDataWriteTimeoutIT.ReferenceWrites#refusedConnection` に分けて PostgreSQL の1回だけにした（接続を拒む番号への接続の失敗は、`JdbcTargetReadAccess#withRead` が接続を借りる段の `SQLException` を `Unavailable` に写して決まり、DB の種類に依らない）。C05（接続を拒む対象DB への作成で 503 UNAVAILABLE、保存されない）と `refusedConnection` は、同じ接続を拒む番号へ向けたアプリ（`BusinessDataWriteTimeoutIT` で1つ）を使う。C05 は書き込みの接続を借りる段、`refusedConnection` は保存前の参照の段で読み取りの接続を借りる段で失敗し、道が違うため1つにはしない（C11 の中の接続を拒む作成も同じ組で、目的は漏えいの確かめ）。
- `BusinessDataSecretLeakIT.Writes`（もとの `BusinessDataWriteSecretLeakIT`）は機能ごとの決まりのテスト（`SecretLeakIT`）。段4で業務データの機能の1クラスにまとめ、TRACE の確かめはすべて残した（読み取りの監査・トレース・漏えいの表の変換メモ）。消す候補にしない、としていた（3巡目 伏せ字で消した）。
- 消した・移した（3巡目 伏せ字）: `BusinessDataSecretLeakIT` を消し、C11（`Writes#nothingLeaks`）を外した。作成・更新・削除・違反・拒否・監査の失敗の一連で値・主キー・接続先・例外の文がログ・応答・監査に出ないことは、`ApplicationSecretLeakIT.BusinessData`（architecture.md の「アプリ全体の漏えいの防止」の表） の `#writes` が root を TRACE にして受け持つ。C11 にあった業務データの書き込みの診断の WARN のキーの限定（OU-4.2）は、接続を拒む先の作成を C05（`Writes#unavailableTargets`）へ、CHECK の拒否を書き込みの監査の表の C07（`BusinessDataWriteAuditIT#recordedFailures`）へ分けて移した（WARN を数える区間は、それぞれの要求の間に限る。もとは2つで2行以上、今はそれぞれ1行以上）。IN-3.1・IN-3.3 を外した。

### 書き込みの API の監査（業務データの作成・更新・削除と、保存前の参照の確かめ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 更新 |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 削除 |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[結果の原因]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 当たる行が無い |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 一意の重なり |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 外部キーの参照先が無い |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ CHECK の違反 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ DSL と DB の食い違い |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.7 | └ 401・403・400・DSL に無い表・古い定義の識別の一連 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 主キーの決まりの拒否（ビューへの作成・主キーの無い表の更新と削除）で、その操作の権限を持つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 同じ拒否で、その操作の権限を持たない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 保存前の参照の確かめで参照先に無い値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-2.11 | └ 必須の参照の行き止まり |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.12 | └ 参照を含む作成と参照を含まない作成の成功 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.13 | └ 型の誤り（400） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[主キーと値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 監査の detail がちょうど 16,384 字になる長い主キー |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 16,384 字を1字超える主キー |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 主キー以外の値に目印を入れる | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ |
| IN | IN-4 | **[監査の書き込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 監査の書き込みを失敗させる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[監査の行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 操作ごとの種類（CREATED・UPDATED・DELETED）で SUCCESS、利用者・作業ロール・スキーマ・表を残し、detail は主キーだけ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ FAILURE と、その拒否の code の理由 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-1.3 | └ 監査の行が増えない |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ FAILURE と BUSINESS_ROW_OP_NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ FAILURE と BUSINESS_REFERENCE_NOT_FOUND で、作成は detail が空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ FAILURE と BUSINESS_REFERENCE_NOT_FOUND で、更新は detail が主キーだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 確かめの読み取りは監査に残らず、成功の行だけが増える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[detail]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ちょうどの長さを保ち、keyTruncated が偽 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 切って keyTruncated が真 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 主キー以外の値・参照の値を監査に残さない | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[監査の書き込みの失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 操作は 201 のまま行を書く |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ ERROR のログが1行で、件数・切ったか・表・例外の型だけ（detail・例外・スタックなし）、出力に値と主キーが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4 | **[診断の WARN]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ CHECK の拒否の診断の WARN（業務データの書き込みのロガー）が1行以上で、exception を持たず、決めたキー（purpose・stage・reason・sqlState・vendorCode・exceptionClass）だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 保存前の参照の確かめの診断の WARN（業務データの書き込みのロガーの WARN）を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataWriteAuditIT#successes`（作成） [IT-TC PostgreSQL] — 一連の流れを操作ごとに3列に分けた
- C02: `BusinessDataWriteAuditIT#successes`（更新） [IT-TC PostgreSQL]
- C03: `BusinessDataWriteAuditIT#successes`（削除） [IT-TC PostgreSQL]
- C04: `BusinessDataWriteAuditIT#recordedFailures`（更新の当たらない行） [IT-TC PostgreSQL]
- C05: `BusinessDataWriteAuditIT#recordedFailures`（作成の一意） [IT-TC PostgreSQL]
- C06: `BusinessDataWriteAuditIT#recordedFailures`（作成の外部キー） [IT-TC PostgreSQL]
- C07: `BusinessDataWriteAuditIT#recordedFailures`（作成の CHECK） [IT-TC PostgreSQL]（3巡目 伏せ字で、OU-4.1 の WARN の確かめを足した。`@DisplayName` を「the failures of BR11.3 are recorded with their reasons and the CHECK rejection logs WARNs with only the diagnostic keys」に変えた）
- C08: `BusinessDataWriteAuditIT#recordedFailures`（作成の食い違い） [IT-TC PostgreSQL]
- C09: `BusinessDataWriteAuditIT#recordedFailures`（削除の当たらない行） [IT-TC PostgreSQL]
- C10: `BusinessDataWriteAuditIT#notRecorded` [IT-TC PostgreSQL] — 一連の要求の後に数えるため1列
- C11: `BusinessDataWriteAuditIT#keyRuleOnlyForHolders`（権限を持つ人） [IT-TC PostgreSQL]
- C12: `BusinessDataWriteAuditIT#keyRuleOnlyForHolders`（権限を持たない人） [IT-TC PostgreSQL]
- C13: `BusinessDataWriteAuditIT#detailBoundary`（ちょうど） [IT-TC PostgreSQL]
- C14: `BusinessDataWriteAuditIT#detailBoundary`（1字超え） [IT-TC PostgreSQL]
- C15: `BusinessDataWriteAuditIT#auditWriteFailure` [IT-TC PostgreSQL]
- C16: `ReferenceWriteAuditIT#createRejection` [IT-TC PostgreSQL]（3巡目 伏せ字で、OU-4.2 の確かめを足した）
- C17: `ReferenceWriteAuditIT#deadEndRejection` [IT-TC PostgreSQL]
- C18: `ReferenceWriteAuditIT#updateRejection` [IT-TC PostgreSQL]
- C19: `ReferenceWriteAuditIT#checksAreNotAudited` [IT-TC PostgreSQL]（3巡目 伏せ字で、参照を含む成功の作成に OU-4.2 の確かめを足した）
- C20: `ReferenceWriteAuditIT#validationAndMismatch`（400 の部分） [IT-TC PostgreSQL]（3巡目 伏せ字で、OU-4.2 の確かめを足した）
- C21: `ReferenceWriteAuditIT#validationAndMismatch`（食い違いの部分） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08（業務データの作成の食い違いで FAILURE と TARGET_DB_MISMATCH）と C21（参照の表の作成の食い違いで同じ）は、同じ IN・OU の組（どちらも PostgreSQL の IT-TC）。C21 の説明は「既存の写しで残る」ことの確かめで、C08 が既に確かめている。残した（まとめない）: C21 の食い違いの部分を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C10（400 を含む一連が監査に残らない）と C20（400 が監査に残らない）は、400 の部分が重なる。C20 は参照の値を含む本文での 400 だが、型の誤りの検証は参照の確かめより前に終わる。残した（まとめない）: C20 の 400 の部分を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 表の外の重なり: 確定の段で止まったときの UNKNOWN の監査は、書き込みの対象DB の失敗の表の `BusinessDataWriteTimeoutIT.Writes#stallAfterConnecting`（確定の段）が確かめている。
- [要確認: C16 の「作成は detail が空」と、成功の作成の「detail は主キーだけ」の違いは、作成の拒否では主キーが決まらないためと読めるが、テストのコードからは理由を言い切れない。]
- 足した（3巡目 伏せ字）: OU-4（診断の WARN）。C07 の OU-4.1（CHECK の拒否の診断の WARN のキーの限定）は、もとの `BusinessDataSecretLeakIT.Writes#nothingLeaks`（書き込みの対象DB の失敗の表の C11）から移した（接続を拒む先の作成の WARN は同じ表の C05 へ分けた）。C16・C19・C20 の OU-4.2（成功・参照の拒否（409）・400 は保存前の参照の確かめの診断の WARN を出さない）は、もとの `BusinessDataSecretLeakIT.ReferenceWrites#nothingLeaksAndOneWarning`（保存前の参照の確かめの失敗の表の C17）から移した（失敗ごとに診断の WARN が1行であることは、同じ表の C12・C14・C15）。どれも TRACE にはせず、要求の間のログだけを見る。
- 重複候補（3巡目 伏せ字）: C07 の OU-4.1 と、書き込みの対象DB の失敗の表の C05 の OU-4.2 は、同じ診断の WARN のキーの限定を、CHECK の拒否と接続を拒む先の別の失敗で見る。失敗の道が違うため、重複ではない。

### 作成・更新の保存前の参照の確かめ（値と結果）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 更新 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[参照の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 参照先にある値（外部キー・REFERENCE・LOOKUP の3つ） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 外部キーの無い参照先に無い値 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 読めない参照先にある値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 読めない参照先に無い値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 別の表にある値（IDOR） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ DSL に無いカラムを足す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 参照先に無い値を2つのカラムに（ほかに参照先にある値も） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ null を許す参照に null |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 更新で変わらない参照（参照先に無い値・読めない値のまま） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 更新で変わる参照（参照先に無い値） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 更新で変わる参照（参照先にある値） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 当たる行の無い更新で、参照先に無い値 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 同じ値を別の書き方（先頭の 0・小数の末尾の 0）で送る更新 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ 整数の参照に、書き方の違う同じ数 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ 文字の参照に、数字の文字（参照先にある形・無い形） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.16 | └ 大文字と小文字だけが違う値（参照先には一方だけ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.17 | └ 後ろに空白の付いた値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.18 | └ 小数の 1.0・桁の長い小数・bigint の上限 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.19 | └ 空の文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.20 | └ 複合主キー・主キーの無い表・ビュー・一意でない値・自己参照の参照先 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.21 | └ 自己参照で、作っている自分の行を指す（親の行を指す作成も） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.22 | └ 引用符・セミコロン・コメント・バッククォート・改行を含む値（参照先にある）と SQL の断片の値（参照先に無い） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.23 | └ 10,000 字の値（参照先にある） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.24 | └ 参照先の行が 10,001 字になる値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[すき間]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 確かめの後、書き込みの前に参照先の行を消す（作成） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ 確かめの後、書き込みの前に、別の接続が更新前の参照を差し替えて元の参照先を消す（変わらない参照の更新） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ 200 |  |  |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED と NOT_ALLOWED |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 404 BUSINESS_ROW_NOT_FOUND（参照の拒否より先） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 409 BUSINESS_REFERENCE_NOT_FOUND と、そのカラムの REFERENCE_NOT_FOUND |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| OU | OU-1.6 | └ 500 にならない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 書いた（別の接続で読み直す） | ◯ |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 書かない・変えない |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2.3 | └ 参照先の行が消えていない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 読めない値と無い値の答え（status・code・title・detail・fieldErrors）が同じ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 拒否した参照をすべて DSL の順に並べる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ null は確かめない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 変わらない参照は確かめない |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 読み取りの接続を書き込みの前に返し、内部DB の接続を持ったまま待たず、読み取り1回・書き込み0回の時点で止まる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-3.6 | └ 確かめの文を流した（MySQL・MariaDB の一般ログ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.7 | └ 更新の前の行の詳細だけを読み、確かめの文を流さない（MySQL・MariaDB の一般ログ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.8 | └ 外部キーで止め、同じ 409 を返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AbstractReferenceWriteIT#createWithExistingValues` [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `AbstractReferenceWriteIT#createWithMissingValue` [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `AbstractReferenceWriteIT#unreadableIsLikeMissing`（読めない値と無い値の比べ） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractReferenceWriteIT#unreadableIsLikeMissing`（IDOR の値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractReferenceWriteIT#extraColumnIsNotAllowed` [IT-TC PostgreSQL]（段4で `notAllowedAndAllRejections` から分け、MySQL・MariaDB の子クラスでは assume で飛ばす）
- C06: `AbstractReferenceWriteIT#allRejections` [IT-TC MySQL・MariaDB・PostgreSQL]（段4で `notAllowedAndAllRejections` の残りの部分を名前を変えて残した）
- C07: `AbstractReferenceWriteIT#nullIsNotChecked` [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractReferenceWriteIT#updateChecksOnlyChanged`（変わらない参照） [IT-TC MySQL・MariaDB・PostgreSQL] — 一連の流れを3つの場合に分けた
- C09: `AbstractReferenceWriteIT#updateChecksOnlyChanged`（変わる参照・無い値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractReferenceWriteIT#updateChecksOnlyChanged`（変わる参照・ある値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractReferenceWriteIT#missingRowFirst` [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractReferenceWriteIT#sameValueOtherForm` [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractReferenceWriteIT#comparisonAndTypes`（整数の書き方） [IT-TC MySQL・MariaDB・PostgreSQL]
- C14: `AbstractReferenceWriteIT#comparisonAndTypes`（数字の文字） [IT-TC MySQL・MariaDB・PostgreSQL]
- C15: `AbstractReferenceWriteIT#comparisonAndTypes`（大文字と小文字） [IT-TC MySQL・MariaDB・PostgreSQL]
- C16: `AbstractReferenceWriteIT#comparisonAndTypes`（後ろの空白） [IT-TC MySQL・MariaDB・PostgreSQL]
- C17: `AbstractReferenceWriteIT#comparisonAndTypes`（小数と大きな数） [IT-TC MySQL・MariaDB・PostgreSQL]
- C18: `AbstractReferenceWriteIT#comparisonAndTypes`（空の文字） [IT-TC MySQL・MariaDB・PostgreSQL]
- C19: `AbstractReferenceWriteIT#targetShapes`（形の違う参照先） [IT-TC MySQL・MariaDB・PostgreSQL]
- C20: `AbstractReferenceWriteIT#targetShapes`（自己参照） [IT-TC MySQL・MariaDB・PostgreSQL]
- C21: `AbstractReferenceWriteIT#valuesAreNotSql` [IT-TC MySQL・MariaDB・PostgreSQL]
- C22: `AbstractReferenceWriteIT#lengthBoundary`（10,000 字） [IT-TC MySQL・MariaDB・PostgreSQL]
- C23: `AbstractReferenceWriteIT#lengthBoundary`（10,001 字の行） [IT-TC MySQL・MariaDB・PostgreSQL]
- C24: `AbstractReferenceWriteIT#createGap` [IT-TC MySQL・MariaDB・PostgreSQL]
- C25: `AbstractReferenceWriteIT#updateGap` [IT-TC MySQL・MariaDB・PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C05（DSL に無いカラムで 400 NOT_ALLOWED）を段4で `extraColumnIsNotAllowed` に分け、PostgreSQL の1回だけにした。`BusinessDataWriteService#write` の ⑨ の入力の確かめ（`WriteRequestValidator`）で、⑩ の参照の段（対象DB を読む）より前に決まり、製品に依らない。業務データの作成の拒否の表の `AbstractBusinessDataWriteIT#injectionInNames`（カラムの名前の部分）とも同じ分岐。
- 残した（まとめない）: C01（参照先にある値で 201）と、認可の表の `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#permittedUserSaves`（権限を持つ利用者が同じ作成で 201）。同じ IN・OU の組（層はどちらも IT-TC。3種類の DB と PostgreSQL）。権限の表の 200 の行は決まりで必要なため残す。C01 は3種類の DB で参照先の値の比べを通るため、どちらも消さない（共通の決まりの 4 も、段4の依頼で個別に挙げたテストに限る）。
- 重複候補: C08（変わらない参照は確かめずに 200）は、認可の表の `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#lackingTargetPermissionIs409`（変わらない参照の更新が 200）と OU が重なる。IN は「参照先に無い値」と「参照先を読めない利用者」で違う。重複ではない。
- C02 と業務データの外部キーの拒否（`AbstractBusinessDataWriteIT#missingReference`）は、外部キーの無い参照先（アプリの確かめ）と外部キー（DB の制約）で道が違う。重複ではない。

### 作成の保存前の参照の確かめ（必須の参照の表: functional-spec 4.3 の全セル）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[参照先と参照の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 必須の参照で、参照先を読めて数も足りる | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 必須の参照で、参照先が TOO_MANY |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 必須の参照で、参照先を読めない |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 文字の必須の参照（REQUIRED の印なし） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |
| IN | IN-1.5 | └ 整数の必須の参照 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.6 | └ LOOKUP の必須の参照 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 参照先の表にある値 | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.2 | └ 参照先に無い値 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 空の文字 |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ null |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 送らない |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 で行がある | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ 409 BUSINESS_REFERENCE_NOT_FOUND と REFERENCE_NOT_FOUND |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED と REQUIRED |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ 409 BUSINESS_REFERENCE_NOT_FOUND と NOT_EDITABLE_NOT_NULL |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 VALIDATION_FAILED と NOT_NULL |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 400 VALIDATION_FAILED と INVALID_VALUE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 409 BUSINESS_SAVE_REJECTED と field が空の NOT_EDITABLE_NOT_NULL |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 行を書かない |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AbstractReferenceWriteIT#requiredGrid`（読める・ある値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C02: `AbstractReferenceWriteIT#requiredGrid`（読める・無い値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `AbstractReferenceWriteIT#requiredGrid`（読める・空） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `AbstractReferenceWriteIT#requiredGrid`（読める・null） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `AbstractReferenceWriteIT#requiredGrid`（読める・送らない） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `AbstractReferenceWriteIT#requiredGrid`（TOO_MANY・ある値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `AbstractReferenceWriteIT#requiredGrid`（TOO_MANY・空） [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `AbstractReferenceWriteIT#requiredGrid`（TOO_MANY・null） [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `AbstractReferenceWriteIT#requiredGrid`（TOO_MANY・送らない） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `AbstractReferenceWriteIT#requiredGrid`（読めない・ある値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C11: `AbstractReferenceWriteIT#requiredGrid`（読めない・空） [IT-TC MySQL・MariaDB・PostgreSQL]
- C12: `AbstractReferenceWriteIT#requiredGrid`（読めない・null） [IT-TC MySQL・MariaDB・PostgreSQL]
- C13: `AbstractReferenceWriteIT#requiredGrid`（読めない・送らない） [IT-TC MySQL・MariaDB・PostgreSQL]
- C14: `AbstractReferenceWriteIT#requiredGrid`（文字・空） [IT-TC MySQL・MariaDB・PostgreSQL]
- C15: `AbstractReferenceWriteIT#requiredGrid`（文字・null） [IT-TC MySQL・MariaDB・PostgreSQL]
- C16: `AbstractReferenceWriteIT#requiredGrid`（整数・空） [IT-TC MySQL・MariaDB・PostgreSQL]
- C17: `AbstractReferenceWriteIT#requiredGrid`（整数・ある値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C18: `AbstractReferenceWriteIT#requiredGrid`（LOOKUP・ある値） [IT-TC MySQL・MariaDB・PostgreSQL]
- C19: `AbstractReferenceWriteIT#requiredGrid`（LOOKUP・送らない） [IT-TC MySQL・MariaDB・PostgreSQL]
- C20: `AbstractReferenceWriteIT#absentWithoutRequiredUsesTheDatabase` [IT-TC MySQL・MariaDB・PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C04・C05、C07・C08・C09、C11・C12・C13 は、それぞれ OU が同じで、IN は空の値の3つの形（空の文字・null・送らない）の違いだけ。仕様の全セルを確かめる表（AC1.5.2・AC1.5.3）のため意図した組だが、3つの形が同じ分岐に入るなら、参照先の状態ごとに1つの形を残して減らせる。残した（まとめない）: 形を減らすと流れるケースが減り、含まれるテストを消す形（共通の決まりの 4）は段4の依頼で個別に挙げたテストに限るため。
- 表の外の重なり: 必須の参照の行き止まりの監査は書き込みの監査の表（`ReferenceWriteAuditIT#deadEndRejection`）、写しは Controller の表（`BusinessDataWriteControllerTest#requiredReferenceDeadEnd`）が確かめる。3巡目 層の重なりで `#requiredReferenceDeadEnd` を消し、写しは `AbstractReferenceWriteIT#requiredGrid`・`#absentWithoutRequiredUsesTheDatabase`（「作成の保存前の参照の確かめ（必須の参照の表）」）が受け持つ（Controller の表の変換メモの「消した（3巡目 層の重なり）」）。

### 作成・更新の保存前の参照の確かめ（認可と判定の順）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 更新で参照を変える |  | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 更新で参照を変えない |  |  | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[利用者]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 参照元に FULL で、参照先の表が NONE | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 参照元に FULL で、参照先の値のカラムが NONE |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 要る権限をすべて持つ |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 要る権限をすべて持つが、参照先を DSL から外した |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ トークンなし |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.7 | └ 参照元に FULL だが作成の補助権限なし |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 参照先にある値 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ 参照先に無い値 |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 200（変わらない参照は確かめない） |  |  | ◯ |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 409 BUSINESS_REFERENCE_NOT_FOUND とそのカラムの REFERENCE_NOT_FOUND | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 401 |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 403 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[確かめ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 書かない・変えない | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#lackingTargetPermissionIs409`（参照先の表が NONE・作成） [IT-TC PostgreSQL] — 一連の流れを3つの場合に分けた
- C02: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#lackingTargetPermissionIs409`（参照先の表が NONE・参照を変える更新） [IT-TC PostgreSQL]
- C03: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#lackingTargetPermissionIs409`（参照先の表が NONE・参照を変えない更新） [IT-TC PostgreSQL]
- C04: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#lackingTargetPermissionIs409`（値のカラムが NONE・作成） [IT-TC PostgreSQL] — 一連の流れを3つの場合に分けた
- C05: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#lackingTargetPermissionIs409`（値のカラムが NONE・参照を変える更新） [IT-TC PostgreSQL]
- C06: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#lackingTargetPermissionIs409`（値のカラムが NONE・参照を変えない更新） [IT-TC PostgreSQL]
- C07: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#permittedUserSaves` [IT-TC PostgreSQL]
- C08: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#targetRemovedFromTheDsl` [IT-TC PostgreSQL]
- C10: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#existingOrderIsKept`（トークンなし） [IT-TC PostgreSQL]
- C11: `BusinessDataWriteAuthorizationApiIT.ReferenceWrites#existingOrderIsKept`（作成の権限なし） [IT-TC PostgreSQL]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: 段4で、もとの `ReferenceWriteAuthorizationApiIT` を `BusinessDataWriteAuthorizationApiIT.ReferenceWrites` にまとめた（書き込みの API の認可の表の変換メモ）。
- 消した: C09（もとの `ReferenceWriteAuthorizationApiIT#switchesOnTheNextRequest`。作業ロールの切り替えと割り当ての変更が次の要求で効く）。段4の依頼で挙げた「権限の変更が直後の要求に効く」の重なりで、書き込みの側は `BusinessDataWriteAuthorizationApiIT.Writes#switchesOnTheNextRequest`（書き込みの API の認可の表の C13）に任せた。`BusinessDataWriteService#write` は要求ごとに `TableAccessResolver#resolve` で権限の写し（`EffectivePermissionResolver#snapshotFor`）を内部DB から取り直し、⑩ の参照の確かめ（`ReferenceLookup#accessOf`・`#check`）もその写しで参照先を判定するため、同じ分岐を通る。C09 の中の 201（要る権限をすべて持つ）と 409（参照先の表が NONE）は、この表の C07 と C01 で確かめる。C09 だけにあった IN-2.5・OU-2.2 の行も外した。
- 重複候補: C07 は、値と結果の表の `AbstractReferenceWriteIT#createWithExistingValues` と同じ組（前の表のメモを参照）。権限の表の 200 の行として残す。
- 認可の失敗の場合（401・403・参照先の権限の欠け）は決まりで必要なテスト。消す候補にしない。

### 作成・更新の保存前の参照の確かめ（対象DB の失敗・接続の数・トレース・漏えい）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 更新 |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-1.3 | └ 削除 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[参照の数と値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 参照なし | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 参照1つ（参照先にある値） |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-2.3 | └ 参照3つ（参照先にある値） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 参照5つ（参照先にある値。大文字と数字の書き方の違う値を含む） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 変わらない参照 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 変わる参照（参照先にある値） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 参照先に無い値 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.8 | └ TOO_MANY の同じ参照先への必須の参照2つ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ 遅い参照先への参照1つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.10 | └ 参照3つの2つ目が遅い参照先 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[対象DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正常 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-3.2 | └ 接続を拒む番号 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ 参照先のカラムが対象DB に無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 終わったスパンの属性を集め、成功と拒否の一連を送る |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 200 |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 409 BUSINESS_REFERENCE_NOT_FOUND |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 503 BUSINESS_TARGET_DB_TIMEOUT |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ 503 BUSINESS_TARGET_DB_UNAVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 409 BUSINESS_TARGET_DB_MISMATCH |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[接続の数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 内部DB を3回借り、同時の最大が 1 で、応答の後に返している | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 読み取りの接続を借りない | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 読み取りの接続を1回だけ借りる |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 書き込みの接続を1回借り、そのとき読み取りの接続を使っていない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ 書き込みの接続を借りない |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3 | **[文と状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 数えの文は1つ（MySQL の一般ログ） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ 1つ目と2つ目の参照の文は流れ、3つ目は流さない（MySQL・MariaDB の一般ログ） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 保存しない・変えない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |
| OU | OU-4 | **[漏らさない]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 応答に例外の文・接続先・アカウント・jdbc が無く、fieldErrors も無い |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-4.5 | └ スパンの属性に参照の値・スキーマ・アカウントが無く、道は作成・更新の道だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.6 | └ 失敗の診断の WARN（業務データの書き込みのロガー）が1行で、purpose が REFERENCE・exception なし・決めたキーだけで、段と理由は失敗のとおり（時間切れは CHECK・TIMEOUT、接続を拒む先は BORROW・UNAVAILABLE、食い違いは MISMATCH）、変換の WARN が別の1行 |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataConnectionUsageIT.ReferenceWrites#createsBorrowAtMostOneRead`（参照なし） [IT-TC MySQL・MariaDB・PostgreSQL]（`@EnumSource` で DB ごと）
- C02: `BusinessDataConnectionUsageIT.ReferenceWrites#createsBorrowAtMostOneRead`（参照1つ） [IT-TC MySQL・MariaDB・PostgreSQL]
- C03: `BusinessDataConnectionUsageIT.ReferenceWrites#createsBorrowAtMostOneRead`（参照3つ） [IT-TC MySQL・MariaDB・PostgreSQL]
- C04: `BusinessDataConnectionUsageIT.ReferenceWrites#createsBorrowAtMostOneRead`（参照5つ） [IT-TC MySQL・MariaDB・PostgreSQL]
- C05: `BusinessDataConnectionUsageIT.ReferenceWrites#updatesRejectionsAndDeletes`（変わらない参照の更新） [IT-TC MySQL・MariaDB・PostgreSQL]
- C06: `BusinessDataConnectionUsageIT.ReferenceWrites#updatesRejectionsAndDeletes`（変わる参照の更新） [IT-TC MySQL・MariaDB・PostgreSQL]
- C07: `BusinessDataConnectionUsageIT.ReferenceWrites#updatesRejectionsAndDeletes`（参照の無い更新） [IT-TC MySQL・MariaDB・PostgreSQL]
- C08: `BusinessDataConnectionUsageIT.ReferenceWrites#updatesRejectionsAndDeletes`（作成の拒否） [IT-TC MySQL・MariaDB・PostgreSQL]
- C09: `BusinessDataConnectionUsageIT.ReferenceWrites#updatesRejectionsAndDeletes`（削除） [IT-TC MySQL・MariaDB・PostgreSQL]
- C10: `BusinessDataConnectionUsageIT.ReferenceWrites#sameTargetCountedOnce` [IT-TC MySQL]
- C12: `BusinessDataWriteTimeoutIT.ReferenceWrites#timeoutSavesNothing`（更新） [IT-TC PostgreSQL]（2巡目 段1で、作成の部分を C13 へ寄せ、3種類の DB から PostgreSQL だけにした。3巡目 伏せ字で、OU-4.6 の WARN の確かめを足した）
- C13: `BusinessDataWriteTimeoutIT.ReferenceWrites#timeoutStopsTheRest` [IT-TC MySQL・MariaDB・PostgreSQL]（2巡目 段1で、C11 の OU-2.5 の確かめを足した。OU-3.2 は MySQL・MariaDB だけで確かめる）
- C14: `BusinessDataWriteTimeoutIT.ReferenceWrites#refusedConnection` [IT-TC PostgreSQL]（段4で、もとの `ReferenceWriteTimeoutIT` の `failures` の接続を拒む部分を分けた。3巡目 伏せ字で、OU-4.6 の WARN の確かめを足した）
- C15: `BusinessDataWriteTimeoutIT.ReferenceWrites#mismatch` [IT-TC MySQL・MariaDB・PostgreSQL]（段4で、もとの `failures` のカラムの食い違いの部分を分けた。3巡目 伏せ字で、OU-4.6 の WARN の確かめを足した）
- C16: `BusinessDataTraceExposureIT.ReferenceWrites#noValuesInTraces` [IT-TC PostgreSQL] — 一連の要求の後に集めるため1列（段4で、もとの `ReferenceWriteTraceExposureIT` を組にまとめた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02・C03・C04。OU が同じで、IN は参照の数（1・3・5）だけが違う。「参照がいくつでも読み取りは1回」を確かめる組で、C03 を減らすと確かめる IN の組が減る。どれも1つの `@ParameterizedTest` の中の連続した表明（DB の種類ごとに1回）で、データだけが違う別のテストの形ではないため、共通の決まりのまとめ方に当たらない。
- まとめた: C14（接続を拒む番号で 503 UNAVAILABLE）を段4で `BusinessDataWriteTimeoutIT.ReferenceWrites#refusedConnection` に分け、PostgreSQL の1回だけにした。保存前の参照の段で読み取りの接続を借りる `JdbcTargetReadAccess#withRead` が、借りる段の `SQLException` を `Unavailable` に写して決まり、対象DB に問い合わせる前に決まるため製品に依らない。C15（カラムの食い違い）は、対象DB のエラー（SQLSTATE・製品ごとのエラーコード）の写しで決まるため、`#mismatch` として3種類の DB に残した。業務データの書き込みの失敗の表の `BusinessDataWriteTimeoutIT.Writes#unavailableTargets`（接続を拒む・PostgreSQL）とは、借りる接続（読み取りと書き込み）と段が違うため1つにしない。
- 残した（まとめない）: C01〜C10 の3種類の DB（もとの `ReferenceWriteConnectionUsageIT`、段4で `BusinessDataConnectionUsageIT.ReferenceWrites` にまとめた）。数えるのはアプリが接続を借りた回数で、内部DB の 3 回はクラスの説明のとおり DB の種類によらない実測だが、要求は対象DB を読み・書き、文は製品ごとの方言（`RowDialect`）で組み立てる。判定が対象DB に問い合わせる前に決まるものではなく、どの製品でも同じ SQL とは言えないため、共通の決まりの 5 に当たらない（MariaDB はレビューで足した経緯もある）。
- 消した（2巡目 段1）: C11（`BusinessDataWriteTimeoutIT.ReferenceWrites#timeoutSavesNothing` の作成の部分）は C13（`#timeoutStopsTheRest`）に含まれる。どちらも作成で保存前の確かめが時間切れになり、`ReferenceLookup` の確かめの繰り返しが時間切れで止まる同じ枝を通る（C11 は参照1つ、C13 は参照3つの2つ目）。C13 は 503 TIMEOUT・保存しない（OU-1.4・OU-3.3・OU-4.1）を3種類の DB で確かめ、C11 にだけあった OU-2.5（書き込みの接続を借りない）を C13 に足した。
- 1つの製品にした（2巡目 段1）: C12（更新の時間切れ）を PostgreSQL だけにした。製品で違うのはドライバーの文の上限の例外の当たり方だけで、C13 が同じ確かめの口で3種類の DB を確かめる（依頼者の受け入れた読み方。「定義の取得: 対象DB の失敗と接続の数」の表の変換メモ）。
- `BusinessDataSecretLeakIT.ReferenceWrites`（もとの `ReferenceWriteSecretLeakIT`）は機能ごとの決まりのテスト（`SecretLeakIT`）。段4で業務データの機能の1クラスにまとめ、TRACE の確かめはすべて残した（読み取りの監査・トレース・漏えいの表の変換メモ）。消す候補にしない、としていた（3巡目 伏せ字で消した）。
- 消した・移した（3巡目 伏せ字）: `BusinessDataSecretLeakIT` を消し、C17（`ReferenceWrites#nothingLeaksAndOneWarning`）を外した。成功・拒否・400・失敗の一連で参照の値・接続先・ドライバーの文がログ・応答・監査に出ないことは、`ApplicationSecretLeakIT.BusinessData`（architecture.md の「アプリ全体の漏えいの防止」の表） の `#referenceWrites` が root を TRACE にして受け持つ。失敗ごとの診断の WARN 1行（purpose が REFERENCE・決めたキーだけ）と変換の WARN 1行は、同じ表の既存の C12（`#timeoutSavesNothing`。CHECK・TIMEOUT。もとは作成の時間切れで見ていたが、同じ PostgreSQL の時間切れを更新で見る）・C14（`#refusedConnection`。BORROW・UNAVAILABLE。参照元を `ws_main` から `ws_three` に替えた）・C15（`#mismatch`。MISMATCH。もとは PostgreSQL だけで見ていたが、3種類の DB で見る）に足した（OU-4.6）。成功・参照の拒否（409）・400 は診断の WARN を出さないことは、書き込みの監査の表の C16・C19・C20（`ReferenceWriteAuditIT`）へ移した。IN-4.1 と OU-4.2・4.3・4.4 を外した。
- 重複候補（3巡目 伏せ字）: C12・C14・C15 の OU-4.6 は、同じ診断の WARN の形を失敗の種類（時間切れ・接続を拒む・食い違い）ごとに見る。段と理由の値が違うため、重複ではない。
