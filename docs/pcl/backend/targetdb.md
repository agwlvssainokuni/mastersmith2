# 対象DB（targetdb）の PCL

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/targetdb/TargetDbBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/targetdb/TargetDbSampleInitScriptIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetDbPropertiesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetDbSettingsTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetDbWriteSettingsTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetDataSourceConfigTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetWriteDataSourceConfigTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetDbStartupIT.java` | [IT]（3巡目 伏せ字で、もとの `TargetDbSecretLeakIT#passwordNeverLogged` の閉じた番号への読み取りの失敗を `#readFromClosedPortFails` として移した） |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetWriteTransactionManagerInjectionIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetDbTimeZoneIT.java` | [IT-TC] MySQL・MariaDB・PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/config/TargetDbInitFailureIT.java` | [IT-TC] PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/TargetSchemaResultTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/SqlDiagnosisTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/SqlFailuresTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/TargetReadOutcomeTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/TargetWriteOutcomeTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/WriteStepTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/TargetReadSessionTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/TargetWriteSessionTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/TargetSchemaTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/domain/SqlIdentifiersTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/targetdb/repository/AbstractSchemaQueriesIT.java`（`MysqlSchemaQueriesIT`・`MariadbSchemaQueriesIT`・`PostgresSchemaQueriesIT` の共通の確かめ） | [IT-TC] MySQL・MariaDB・PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/repository/MysqlSchemaQueriesIT.java` | [IT-TC] MySQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/repository/MariadbSchemaQueriesIT.java` | [IT-TC] MariaDB |
| `backend/src/test/java/cherry/mastersmith/targetdb/repository/PostgresSchemaQueriesIT.java` | [IT-TC] PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/service/JdbcTargetReadAccessTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/service/JdbcTargetWriteAccessTest.java` | [Unit]（H2 のメモリの DB を書き込みの先に見立てる） |
| `backend/src/test/java/cherry/mastersmith/targetdb/service/TargetSchemaReaderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/targetdb/service/AbstractTargetSchemaReaderIT.java`（`Mysql`・`Mariadb`・`Postgres` `TargetSchemaReaderIT` の共通の確かめ） | [IT-TC] MySQL・MariaDB・PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/service/MysqlTargetSchemaReaderIT.java` | [IT-TC] MySQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/service/MariadbTargetSchemaReaderIT.java` | [IT-TC] MariaDB |
| `backend/src/test/java/cherry/mastersmith/targetdb/service/PostgresTargetSchemaReaderIT.java` | [IT-TC] PostgreSQL |
| `backend/src/test/java/cherry/mastersmith/targetdb/testsupport/ExtensionOrderArchitectureTest.java` | [Arch] |

`testsupport/` のほかのファイル（`TargetDbTestDatabase`・`MysqlFamilyTestDatabase`・`PostgresTestDatabase`・`TargetDbImages`・`TargetDbFixture`・`SilentServer`・`StallingRelay`（2巡目 段1で `businessdata/testsupport` から移した）・`ContainerRuntimeCheck`・`TargetDbAppLog`）はテストの部品のため表にしない。`TargetDbAppLog`（アプリのログだけを取り出す補助）は、段4で `AbstractTargetSchemaReaderIT` と `DslTargetDbIT` の同じ写しを寄せたもの。`testsupport/` の中の `ExtensionOrderArchitectureTest` はテストそのもののため表にした。同じく表にしていた `ContainerRuntimeCheckTest` は、2巡目 段3で内部DB の `InternalDbPostgresRuntimeCheckTest` と1つの `common/testsupport/ContainerRuntimeRequirementTest` にまとめ、表を `docs/pcl/backend/common.md` の「ContainerRuntimeRequirement」へ移した。

## 表の目次

1. TargetSchemaResult（スキーマの読み取りの結果の型） — 9 列
2. DatabaseProduct・ReadPurpose（設定の値からの製品の読み取りと読み取りの目的） — 8 列
3. SqlDiagnosis（SQL の失敗の手がかり） — 5 列
4. SqlFailures（例外の連なりの判定） — 14 列
5. TargetReadOutcome・TargetWriteOutcome（読み取り・書き込みの口の結果と想定外の例外） — 8 列
6. WriteStep（書き込みの口に渡す処理の答え） — 2 列
7. TargetReadSession・TargetWriteSession（口が貸す接続の組） — 12 列
8. TargetSchema・TargetTable・TargetColumn・TargetDbType・TargetForeignKey（スキーマの写しの値） — 34 列
9. SqlIdentifiers（識別子の引用符） — 12 列
10. TargetDbProperties（対象DB の設定の型） — 11 列
11. TargetDbSettings（設定の点検: 設定の有無と製品・接続先の値） — 34 列
12. TargetDbSettings・TargetDataSourceConfig#targetDbSettings（設定の点検: 時間とプールの上限とログ） — 18 列
13. TargetDbWriteSettings・TargetDataSourceConfig#targetDbWriteSettings（書き込みの設定の点検） — 12 列
14. TargetDataSourceConfig（読み取りの接続の組み立て） — 20 列
15. TargetWriteDataSourceConfig（書き込みの接続の組み立て） — 10 列
16. 対象DB の設定とアプリの起動（Spring の配線） — 12 列
17. 読み取り・書き込みのプールの接続（実際の対象DB） — 4 列
18. JdbcTargetReadAccess（業務データの読み取りの接続を貸す口） — 18 列
19. JdbcTargetWriteAccess（業務データの書き込みの口） — 10 列
20. JdbcTargetSchemaReader（スキーマの読み取りの口: 設定・上限・成功の読み取り） — 19 列
21. JdbcTargetSchemaReader（スキーマの読み取りの口: 失敗の分類とログ） — 15 列
22. SchemaQueries（情報スキーマの読み手: MysqlSchemaQueries・PostgresSchemaQueries） — 26 列
23. 見本の対象DB の初期化の台本（`docker/targetdb/<種類>/`） — 6 列
24. （2巡目 段3で `docs/pcl/backend/common.md` の「ContainerRuntimeRequirement」へ移した: ContainerRuntimeCheck（コンテナの実行環境の確かめ））
25. 構造の決まり（targetdb の境界と、対象DB のテストの拡張の順） — 8 列

## 重複候補の要約

重複が疑われる列の組は 22 組（うち同じ層で完全に同じか、片方が他方に含まれるもの 10 組、入口・層・製品が違い「まとめる候補」止まりのもの 12 組。3巡目 層の重なりの前の数。消した列を含む組は、各表の変換メモの「消した（3巡目 層の重なり）」を参照）。段3で、同じ層の候補を下のとおり消した・残した。あわせて、製品に依らない結合テスト1件を PostgreSQL だけで流すようにした。

段3の扱い:
- 消した: `JdbcTargetReadAccessTest#unmarkedIsNotEvicted`（`#lendsWithNetworkTimeout` に含まれる）。
- 消した: `TargetSchemaReaderTest#compareTimeout`（`#compareHasNoOverallLimit` に含まれる）。
- 消した: `TargetDataSourceConfigTest#readConnectionInitSql` の MariaDB と PostgreSQL の `hikariConfig` の確かめ（MySQL の配線の確かめと `#connectionInitSqlTable` の表に含まれる）。
- 消した: `TargetDbPropertiesTest#writeDefaults` の中の `new WritePool(null)` の既定（同じメソッドの全体の既定に含まれる）。
- 消した: `TargetDbWriteSettingsTest#oneCredentialOnly` の利用者だけの組（`#oneWarningForIncomplete` に含まれる）。
- 消した: `TargetDbSettingsTest#unsupportedType` の h2・sqlserver、`#referenceLimitsShorterThanOneSecond` の 0.5 秒（同じ枝の別の値が残る）。
- 消した: `TargetWriteDataSourceConfigTest#condition` の成り立たない3つの入力のうち2つ（分類の網羅は `TargetDbWriteSettingsTest` に任せる）。
- 消した: `ContainerRuntimeCheckTest#requiresContainerRuntime` の大文字・小文字の4つの入力のうち2つ（2巡目 段3で、内部DB の側の同じ確かめとまとめたときに、CI だけが true の入力が戻った。`docs/pcl/backend/common.md` の「ContainerRuntimeRequirement」）。
- PostgreSQL だけにした: `AbstractTargetSchemaReaderIT#nothingIsWrittenToTheTarget`（ログインと監査は対象DB に触れず、製品に依らない）。
- 残した: `TargetSchemaReaderTest#generateTimeout` と `#generateHasNoOverallLimit`（どちらも他方を含まない。段4でまとめる候補）。
- 残した: `TargetDbSettingsTest#invalidTimings` と `#listAndDetailLimitBoundary`、`TargetDbPropertiesTest#referenceDefaults` と `#bindsReferenceSettings`、`#longestIgnoresTheWriteLimit` と `#longestIncludesTheReferenceLimit`（まとめる候補、または経路・確かめが違う）。
- まとめる候補のまま: `TargetDbStartupIT#internalDatabaseStaysDefault` と `TargetWriteTransactionManagerInjectionIT#typeInjectionKeepsTheInternalDatabase`。

段4の扱い（確かめる中身を減らさずに、同じ形のテストをまとめた。まとめた 5 組・消した 1 本。残した候補は各表の変換メモに理由を書いた）:
- まとめた: `TargetSchemaReaderTest#compareHasNoOverallLimit` と `#generateHasNoOverallLimit` → `#eachQueryGetsTheFullLimit`（`@MethodSource` の2行）。
- 消した: `TargetSchemaReaderTest#generateTimeout`（確かめを上の生成の行へ移した後、その行に含まれる）。
- まとめた: `TargetDbPropertiesTest#longestIgnoresTheWriteLimit` と `#longestIncludesTheReferenceLimit` → `#longestCoversTheReadPurposesOnly`（`@MethodSource` の2行）。
- まとめた: `TargetDbSettingsTest#oneWarningWithNamesOnly` と `#referenceReadTotalWarningHasNoValue` → `#oneWarningWithNamesOnly`（`@MethodSource` の2行）。
- まとめた: `JdbcTargetReadAccessTest#lendsWithNetworkTimeout` と `#lendsForReference` → `#lendsWithNetworkTimeout`（`@EnumSource` の DETAIL・REFERENCE）。
- まとめた: `TargetWriteTransactionManagerInjectionIT` の同じ起動の設定の3本 → 1回の起動を分け合う組 `$WithWriteSettings`（`@Nested`）。起動は 3 回から 1 回。
- 補助の写しを寄せた: `AbstractTargetSchemaReaderIT` と `DslTargetDbIT`（dslmanage）の同じ `appLog` を `testsupport/TargetDbAppLog` に、`TargetWriteTransactionManagerInjectionIT` の起動と URL の読み取りを `TargetDbStartupIT` の補助（`start`・`jdbcUrl`）に寄せた。
- 残した（まとめない）: そのほかの「まとめる候補」（各表の変換メモに理由を書いた）。多くは、対象・層・入口・起動の設定が違うか、片方の確かめを消す形で、段4のまとめ方に当たらないもの。
- 製品に依らない対象DB のケース: 段3の `nothingIsWrittenToTheTarget` のほかに、受け持ちの3製品のテスト（`AbstractSchemaQueriesIT`・`AbstractTargetSchemaReaderIT`・`TargetDbTimeZoneIT`・`TargetDbSampleInitScriptIT`）に残りは無い（どれも製品ごとの問い合わせ・ドライバー・台本・時差の SQL を通る）。

3種類の対象DB の結合テスト（[IT-TC]）・`TargetDbSecretLeakIT`（3巡目 伏せ字で消した）・性質ベースのテスト（`SqlIdentifiersTest`）・認証の失敗の場合は決まりで必要なため、重なりがあっても「まとめる候補」とした。

2巡目 段3の扱い（重なったテストを消す・まとめる）:
- まとめた: `testsupport/ContainerRuntimeCheckTest` と内部DB の `InternalDbPostgresRuntimeCheckTest` は、どちらも `common/testsupport/ContainerRuntimeRequirement` に判定を任せる薄い拡張を同じ4つの形で確かめていた。包む型を引数にした1つの `common/testsupport/ContainerRuntimeRequirementTest` にまとめ、表「ContainerRuntimeCheck」（8 列）を `docs/pcl/backend/common.md` の「ContainerRuntimeRequirement」へ移した（2つの表の入力を合わせて、どちらの包む型にも当てる。確かめは減らしていない）。表は 24 枚・362 列になった。

3巡目 伏せ字の扱い（本体の型ごとの toString の上書きを外し、追跡の引数と戻り値を宣言の型で一律に伏せる形にした。機能ごとの `*SecretLeakIT` は `ApplicationSecretLeakIT` にまとめた）:
- 消した: 文字列の形（伏せ字）を確かめていた単体テストのメソッド（`TargetReadOutcomeTest#doneHidesTheValue`・`#doneWithNull`、`TargetWriteOutcomeTest#doneHidesTheValue`、`WriteStepTest#stringFormShowsOnlyTheKind`、`TargetReadSessionTest#stringFormHidesTheConnection`、`TargetWriteSessionTest#stringFormHidesTheConnection`、`TargetDbPropertiesTest#toStringMasksConnectionTarget`・`#toStringShowsEmpty`・`#toStringMasksWriteCredentials`）。表 5・6・7・10 から 13 列を外した。
- 表明だけを消した: `TargetReadSessionTest#brokenMark`（表 7 の C03。`@DisplayName` も変えた）、`TargetDbPropertiesTest#referenceDefaults`（表 10 の C13）、`TargetDbSettingsTest#usable`（表 11 の C03）、`TargetDbWriteSettingsTest#bothCredentials`（表 13 の C01）、`JdbcTargetWriteAccessTest#commit`（表 19 の C01）。各表の OU の ◯ を外した（◯ が無くなった行は消した）。
- 消した・移した: `TargetDbSecretLeakIT` を消した。閉じた番号への読み取りの失敗（TRACE、CONNECTION_FAILED、ログに接続先・利用者・パスワードが無い）は `TargetDbStartupIT#readFromClosedPortFails`（表 16 の C13）へ移し、もとの列（C12）を外した。設定の型と点検の結果の文字列化の確かめ（もとの OU-6.4）は、本体の上書きを外したため移していない。読み取りの成功の流れは `ApplicationSecretLeakIT#targetSchemaRead`（architecture.md の「アプリ全体の漏えいの防止」の表）が受け持つ。
- 今は 24 枚の表・349 列（前は 362 列。外した 14 列・足した 1 列）。

3巡目 層の重なりの扱い（結合テストが同じ入力と結果を確かめる単体テストを消した。調べの報告で消す区分だったもののうち、IT が同じ結果を表明していないもの・IT では起こせない入力を含むものは残した）:
- 消した（9 メソッド・20 列）: `WriteStepTest#keepsTheResults`、`TargetSchemaReaderTest#connectionFailures`、`JdbcTargetWriteAccessTest#rollback`・`#borrowFailure`、`TargetDataSourceConfigTest#urlAndDriverByType`・`#condition`・`#readConnectionInitSql`、`TargetWriteDataSourceConfigTest#connectionInitSql`・`#condition`。表 6・14・15・19・21 から外した。
- 残した（11 メソッド）: `WriteStepTest#inspectionFunctionsAreRequired`、`TargetSchemaResultTest#threeKinds`・`#twoReasons`、`TargetSchemaReaderTest#unconfigured`・`#warningCarriesKindOnly`、`JdbcTargetWriteAccessTest#commit`・`#rollbackToSavepointThenInspect`、`TargetDataSourceConfigTest#poolSettings`・`#createDoesNotConnect`、`TargetWriteDataSourceConfigTest#poolSettings`・`#createDoesNotConnect`。理由は各表の変換メモの「残した（3巡目 層の重なり）」。
- 今は 24 枚の表・329 列（前は 349 列）。

機能の境界の表にまとめたとき（機能の間の依存の向きの規則を `FeatureDependencyArchitectureTest` の1つの表へ移した）、構造の決まり（targetdb の境界と、対象DB のテストの拡張の順）の表から2列（C01・C02）を外した。今は 24 枚の表・327 列（前は 329 列）。


---

## TargetSchemaResult（スキーマの読み取りの結果の型）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 型の作り（許す下位の型・列挙・record の項目） | ◯ |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-1.2 | └ `success`（スキーマあり） |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `unconfigured` |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ `unavailable`（理由あり） |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-1.5 | └ `unavailable(null)` |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ `success(null)` |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[型と値]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 結果は Success・Unconfigured・Unavailable のどれか1つ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Success が渡したスキーマをそのまま持つ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Unconfigured の型になる |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ Unavailable が理由を持ち、同じ理由で等しい |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 使えない理由は TIMEOUT と CONNECTION_FAILED の2つだけ |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ `NullPointerException` |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2 | **[秘密の置き場が無い]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 結果とスキーマの写しの record に host・user・password・url・message・exception・cause に当たる項目が無い |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.2 | └ 文字列は理由だけ・空 |  |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01: `TargetSchemaResultTest#threeKinds`（許す下位の型） [Unit]
- C02〜C04: 同上（success・unconfigured・unavailable を作る） [Unit]
- C05: `TargetSchemaResultTest#twoReasons`（列挙） [Unit]
- C06・C07: 同上（null の理由・null のスキーマ） [Unit]
- C08: `TargetSchemaResultTest#noPlaceForSecrets`（項目の名前） [Unit]
- C09: 同上（文字列） [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01〜C04（`#threeKinds`）と C05〜C07（`#twoReasons`）は消さなかった。同じことを確かめる側に挙がっていたのは型の構造だけで、IT は読み取りの結果の値（`AbstractTargetSchemaReaderIT#readsWithReadOnlyAccount` の Success、`TargetDbStartupIT#startsWithoutSetting` の unconfigured、`AbstractTargetSchemaReaderIT#unresponsiveServer` の unavailable(TIMEOUT)、`#wrongPassword` の unavailable(CONNECTION_FAILED)）を表明するが、C01 の許す下位の型が Success・Unconfigured・Unavailable の3つだけであることと、C05 の使えない理由の列挙が TIMEOUT と CONNECTION_FAILED の2つだけであることを表明する IT は無い。C06・C07 の null の理由・null のスキーマでの NullPointerException は、読み取りの口がいつも理由とスキーマを渡すため IT では起こせない。C02〜C04 は C01 と同じメソッドのため、メソッドごと残した。

---

## DatabaseProduct・ReadPurpose（設定の値からの製品の読み取りと読み取りの目的）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定の値 `DatabaseProduct.fromSetting`]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 大文字・小文字の混じる製品名 | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 前後に空白のある製品名 |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ すべて大文字の製品名 |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 製品名の略称（postgres） |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 扱わない製品名 |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 空文字 |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ null |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[`ReadPurpose` の列挙]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ すべての値 |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 当たる製品 | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 空 |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.3 | └ GENERATE・COMPARE・LIST・DETAIL・REFERENCE の順 |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01〜C07: `TargetSchemaResultTest#productFromSetting`（1つのメソッドの中の独立の7つの入力） [Unit]
- C08: 同上（`ReadPurpose.values()`） [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 設定の値の読み取りは、`config` の設定のテスト（`TargetDbSettingsTest` の表）でも製品の名前の扱いを確かめる。そちらの表の重複候補を参照。
- C08 は製品の読み取りと関係のない列挙の確かめで、テストのクラスの置き場が対象と合っていない。

---

## SqlDiagnosis（SQL の失敗の手がかり）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方 `of`]** |  |  |  |  |  |
| IN | IN-1.1 | └ SQLException あり（ほかの例外も渡す） | ◯ |  |  |  |  |
| IN | IN-1.2 | └ SQLException なし |  | ◯ |  |  |  |
| IN | IN-2 | **[ログへの足し方]** |  |  |  |  |  |
| IN | IN-2.1 | └ `addTo` に一部が null の手がかり |  |  | ◯ |  |  |
| IN | IN-2.2 | └ `addPresentTo` に一部が null の手がかり |  |  |  | ◯ |  |
| IN | IN-2.3 | └ `addPresentTo` に `NONE` |  |  |  |  | ◯ |
| OU | OU-1 | **[手がかりの値]** |  |  |  |  |  |
| OU | OU-1.1 | └ SQLSTATE・業者の番号・クラス名をすべて SQLException から取る | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 代わりの例外のクラス名だけ |  | ◯ |  |  |  |
| OU | OU-2 | **[ログのキーと値]** |  |  |  |  |  |
| OU | OU-2.1 | └ 3つのキーを順に、null も文字の null として足す |  |  | ◯ |  |  |
| OU | OU-2.2 | └ null でないキーだけを順に足す |  |  |  | ◯ |  |
| OU | OU-2.3 | └ キーを足さない |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01: `SqlDiagnosisTest#ofWithSql` [Unit]
- C02: `SqlDiagnosisTest#ofWithoutSql` [Unit]
- C03: `SqlDiagnosisTest#addToKeepsNullKeys` [Unit]
- C04・C05: `SqlDiagnosisTest#addPresentToOmitsNullKeys` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

---

## SqlFailures（例外の連なりの判定）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `firstSql` | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `timedOut` |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.3 | └ `connectionFailed` |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[例外]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 原因に SQLException が入れ子になった例外 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ SQLException を含まない例外 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 自分自身を原因に持つ例外 |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-2.4 | └ null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 問い合わせの取り消しの SQLSTATE |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 問い合わせの割り込みの SQLSTATE |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ `SQLTimeoutException` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 原因に `SocketTimeoutException` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 一意の違反の SQLSTATE |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.10 | └ 原因に 08 の級の SQLSTATE |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.11 | └ 08 でない SQLSTATE |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.12 | └ SQLSTATE が null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 最も外の SQLException | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ null（無限にたどらない） |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ true |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ false（無限にたどらない） |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |

### 2. 列とテストの対応表
- C01〜C04: `SqlFailuresTest#firstSql` [Unit]
- C05・C06: `SqlFailuresTest#sqlStateTimeouts`（`@ValueSource` の2つ） [Unit]
- C07〜C10: `SqlFailuresTest#typeTimeouts` [Unit]
- C11〜C14: `SqlFailuresTest#connectionFailed` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C10・C14（自分自身を原因に持つ例外）は3つの判定で同じ入力を使う。残した（まとめない）: 対象の判定（`firstSql`・`timedOut`・`connectionFailed`）が別で、期待する結果も別（null・false）のため、データだけが違う同じ形ではない。[要確認: 3つの判定が同じたどる処理を使うか]


---

## TargetReadOutcome・TargetWriteOutcome（読み取り・書き込みの口の結果と想定外の例外）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `TargetReadOutcome.Done`（値あり） | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `TargetReadOutcome.Unavailable` |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ `TargetReadOutcome.NotConfigured` |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ `TargetReadUnexpectedException` |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ `TargetWriteFailure` と `TargetWriteOutcome.Failed`（段・手がかり・中断の印） |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 段・クラス名・失敗が null |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ `TargetWriteUnexpectedException` |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[文字列]** |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ SQLSTATE とクラス名を出す |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 段・手がかり・中断の印だけを出す |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[値と項目]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 値をそのまま返す | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 項目は手がかりだけ、手がかりは SQLSTATE・業者の番号・クラス名だけ |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 項目なし・等しい |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 失敗をそのまま返す |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ `NullPointerException` |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[想定外の例外]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ メッセージと原因が null、クラス名を持つ |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-3.2 | └ 文字列に「:」を含まない（メッセージなし） |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ スタックトレースを持つ |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C03: `TargetReadOutcomeTest#doneKeepsTheValue` [Unit]
- C04・C05: `TargetReadOutcomeTest#unavailableHasNoMessage`（項目・文字列） [Unit]
- C06: `TargetReadOutcomeTest#notConfiguredCarriesNothing` [Unit]
- C07: `TargetReadOutcomeTest#unexpectedExceptionHasNoMessage` [Unit]
- C10・C11: `TargetWriteOutcomeTest#failureKeepsCodesOnly` [Unit]
- C12: `TargetWriteOutcomeTest#unexpectedExceptionHasNoMessage` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07 と C12 は、読み取りと書き込みの別の型で同じ決まり（想定外の例外にメッセージが無い）を確かめる（3巡目 伏せ字の前は、C01・C02 と C08・C09 の「値を出さない」も同じ組だった）。残した（まとめない）: テストのクラスと対象の型が別で、共通の型（インターフェース）が無いため、表にすると行ごとに型を作り分ける分岐が要り、短くならない。
- C04 の SqlDiagnosis の項目の確かめは `SqlDiagnosis` の型の確かめで、置き場は `SqlDiagnosisTest` が合う。
- 消した（3巡目 伏せ字）: C01・C02（`TargetReadOutcomeTest#doneHidesTheValue`・`#doneWithNull`）と C08・C09（`TargetWriteOutcomeTest#doneHidesTheValue`）。Done の文字列の形が値の型の名前だけ（null のときは null）であることの確かめ。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-1.2・1.6・1.7 と OU-1.1・1.2 を外した）。業務データの行の値がログに出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT.BusinessData`（architecture.md）が受け持つ。

---

## WriteStep（書き込みの口に渡す処理の答え）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[答え]** |  |  |
| IN | IN-1.4 | └ RollbackToSavepointThenInspect（調べが null） | ◯ |  |
| IN | IN-1.5 | └ RollbackToSavepointThenInspect（失敗の答えが null） |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.4 | └ `NullPointerException` | ◯ | ◯ |

### 2. 列とテストの対応表
- C07・C08: `WriteStepTest#inspectionFunctionsAreRequired` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- 消した（3巡目 伏せ字）: C01〜C03（`WriteStepTest#stringFormShowsOnlyTheKind`。答えの文字列が種類の名前だけで結果を出さない）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（OU-1.1 を外した）。
- 消した（3巡目 層の重なり）: C04〜C06（`WriteStepTest#keepsTheResults`）と、それだけが ◯ を持っていた行 IN-1.1〜1.3・OU-1.2・OU-1.3 は、`JdbcTargetWriteAccess` の表の C01（`JdbcTargetWriteAccessTest#commit`。Commit の答えの値が Done の値になる）・C04（`#inspectWithoutSavepoint`。失敗の答えの関数が呼ばれ、その値が Done の値になる）と、業務データの書き込みの結合テスト（businessdata-web.md の `AbstractBusinessDataWriteIT#createSentColumnsOnly`。Commit の答えに入れた作った鍵が 201 の応答に載る。`#rowCounts`。Rollback の答えに入れた拒否が 409 の応答になる）に含まれる。どれも、答えが持つ値と関数を書き込みの口が取り出して返すことを確かめる。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった `WriteStepTest` のうち、C07・C08（`#inspectionFunctionsAreRequired`。調べ・失敗の答えが null のときの NullPointerException）は消さなかった。業務データの書き込みの処理がいつも両方の関数を渡すため、null の関数を渡す答えは IT では起こせない（単体テストだけの確かめ）。

---

## TargetReadSession・TargetWriteSession（口が貸す接続の組）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `TargetReadSession` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ `TargetWriteSession` |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[組み立てと操作]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 正しい値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 壊れた印を付ける |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 製品が null |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 接続が null |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 時間の上限 0 秒 |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.7 | └ 時間の上限 1 秒 |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2.8 | └ セーブポイントの印を2回付ける |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ セーブポイントの印が SQLException で失敗 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.10 | └ セーブポイントの印の部品が null |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 渡した値をそのまま持つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 壊れた印は最初は無く、付けると立つ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `NullPointerException` |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.5 | └ `IllegalArgumentException`（0 秒） |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-1.6 | └ 1 秒を受け付ける |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-1.7 | └ 印の部品を回数どおり呼ぶ |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ 同じ SQLException が呼び出し側へ届く |  |  |  |  |  |  |  | ◯ |  |  |  |  |

### 2. 列とテストの対応表
- C02: `TargetReadSessionTest#keepsTheComponents` [Unit]
- C03: `TargetReadSessionTest#brokenMark` [Unit]（3巡目 伏せ字で、文字列の形の表明を消し、`@DisplayName` を「the broken mark starts down and goes up once marked」に変えた）
- C04: `TargetReadSessionTest#productIsRequired` [Unit]
- C05: `TargetReadSessionTest#connectionIsRequired` [Unit]
- C06・C07: `TargetReadSessionTest#timeoutBoundary` [Unit]
- C09: `TargetWriteSessionTest#markSavepointDelegates` [Unit]
- C10: `TargetWriteSessionTest#markFailurePropagates` [Unit]
- C11〜C14: `TargetWriteSessionTest#requiredValues`（C14 は 0 秒の拒否と 1 秒の受け付けを1列にまとめた） [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04〜C07 と C11・C12・C14 は読み取りと書き込みの組で同じ決まりを確かめる。型が別のため重複ではない（3巡目 伏せ字の前は C01 と C08 も同じ組だった）。
- 消した（3巡目 伏せ字）: C01・C08（`TargetReadSessionTest#stringFormHidesTheConnection`・`TargetWriteSessionTest#stringFormHidesTheConnection`。文字列が製品と秒数だけで接続の文字列を出さない）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-2.1 と OU-1.1 を外した）。C03 は、壊れた印が文字列に出ないことの表明を消した（OU-1.3 を直した）。
- C14 は2つの境目の値（0 秒・1 秒）を含むが、`TargetReadSession` の C06・C07 と対にするため IN-2.6・IN-2.7 の両方に付けた。

---

## TargetSchema・TargetTable・TargetColumn・TargetDbType・TargetForeignKey（スキーマの写しの値）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[正しい写し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ テーブル・カラム・主キー・外部キー・既定値を持つスキーマ（渡したリストを後で消す） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 大文字・小文字だけ違うテーブル名で探す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ テーブルが無いスキーマ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[注釈]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ null |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空文字 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 半角の空白 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ タブと改行 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 全角の空白 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 前後に空白のある空でない注釈 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[名前の重なり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 同じテーブル名 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 同じカラム名 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 大文字・小文字だけ違うテーブル名 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[キーのカラム]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 主キーに無いカラム |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 主キーに同じカラムを2回 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 外部キーに無いカラム |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ ビューが主キーを持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ 外部キーのカラムが0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ 外部キーのカラムと参照先のカラムの数が違う |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.7 | └ 外部キーの参照先のテーブル名が空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.8 | └ 外部キーの名前が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[必須の値と大きさ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 製品が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ スキーマ名が空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.3 | └ カラムの無いテーブル |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ カラム名が空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ カラムの型が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.6 | └ 型の名前が空白 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-5.7 | └ 長さ・精度・桁が負 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5.8 | └ 32 ビットに収まらない長さ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-6 | **[型の表記（MySQL・MariaDB の column_type）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 表記あり |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-6.2 | └ 語の付いた表記 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-6.3 | └ 空白だけの表記 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-6.4 | └ 空の表記 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6.5 | └ 表記を渡さない（PostgreSQL） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 渡した順と値を保ち、元のリストの変更に影響されない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 中のリストを変えられない（`UnsupportedOperationException`） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 見つからない（名前は大文字・小文字を区別する） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空のテーブルの一覧 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.5 | └ 注釈なし（null） |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 注釈を空白ごとそのまま持つ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 別の名前として2つ持つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 外部キーの名前は null を持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 長さをそのまま持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 型の表記をそのまま持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.11 | └ 型の表記なし（null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.12 | └ 表記を渡さない作り方と null を渡す作り方が等しい |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[拒否]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `IllegalArgumentException` |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `NullPointerException` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |

### 2. 列とテストの対応表
- C01: `TargetSchemaTest#keepsValuesAndIsImmutable`（作り・読み・変えられない） [Unit]
- C02: 同上（小文字で探す） [Unit]
- C03〜C07: `TargetSchemaTest#blankCommentIsNoComment`（`@NullSource` と `@ValueSource` の5つ） [Unit]
- C08: `TargetSchemaTest#commentIsKept` [Unit]
- C09〜C11: `TargetSchemaTest#duplicatesAreRejected` [Unit]
- C12〜C15: `TargetSchemaTest#keyColumnsMustExist` [Unit]
- C16〜C19: `TargetSchemaTest#foreignKeyCounts` [Unit]
- C20〜C27: `TargetSchemaTest#requiredValues`（C26 は長さ・精度・桁の3つの負の値を1列にまとめた） [Unit]
- C28〜C33: `TargetSchemaTest#columnType` [Unit]
- C34: `TargetSchemaTest#emptySchema` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02（大文字・小文字の違う名前で探すと無い）と C11（大文字・小文字の違う名前を別として持つ）は同じ「名前は大文字・小文字を区別する」決まりの別の面。重複ではない。
- 重複候補: C30 と C31（空白だけ・空の型の表記）は、注釈の C04・C05 と同じ「空白は無しとして扱う」決まりを別の項目で確かめる。残した（まとめない）: 確かめる項目（型の全体の表記と注釈）と期待（null と Optional の空）が別のため、データだけが違う同じ形ではない。[要確認: 共通の部品か]
- C26 は3つの独立の入力（長さ・精度・桁）を1列にまとめた。どれも同じ OU。

---

## SqlIdentifiers（識別子の引用符）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `quote` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ `quoteKnown`（データベースから読んだ名前の一覧） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[製品と名前]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ MySQL の予約語の名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ MariaDB でバッククォートを含む名前 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ PostgreSQL で空白と大文字を含む名前 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ PostgreSQL で二重引用符と SQL の注入を含む名前 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ MySQL で二重引用符を含む名前 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 空文字 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ null |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.8 | └ NUL を含む名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.9 | └ 一覧にある名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.10 | └ 一覧の名前と大文字・小文字だけ違う名前 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.11 | └ 一覧に無い注入を含む名前 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.12 | └ 引用符・空白・区切り・改行・日本語を多く含む任意の名前（NUL と空を除く）と任意の製品 |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 製品の引用符（MySQL・MariaDB はバッククォート、PostgreSQL は二重引用符）で囲む | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 中の同じ引用符を2つに重ねる |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 別の種類の引用符はそのまま |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `IllegalArgumentException` |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |
| OU | OU-1.5 | └ 引用符の外へ出る文字が無く、外すと元の名前に戻る |  |  |  |  |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01〜C05: `SqlIdentifiersTest#quotesByProduct` [Unit]
- C06〜C08: `SqlIdentifiersTest#rejectsEmptyAndNul` [Unit]
- C09〜C11: `SqlIdentifiersTest#onlyKnownNames` [Unit]
- C12: `SqlIdentifiersTest#quotedIdentifierStaysInside` [Prop]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C04（引用符を重ねる例）は C12 の性質ベースのテストに含まれる。残した（まとめない）: 層（Unit と Prop）が違い、性質ベースのテストは決まりで必要。例の側を消す形は段4のまとめ方に当たらず、例は読み手の手引きとして残す。


---

## TargetDbProperties（対象DB の設定の型）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C09 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ コンストラクターで作る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ 設定のキーから結び付ける（Spring の Binder） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ すべて null・設定なし | ◯ |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |
| IN | IN-2.4 | └ 一覧の上限だけ指定 |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 一覧の上限が最も長い |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 詳細の上限が最も長い |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 書き込みのプールの大きさを指定 |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.11 | └ 書き込みの上限が読み取りの上限より長い |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.12 | └ 参照の上限が読み取りの中で最も長い（書き込みの上限はさらに長い） |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.13 | └ 参照の上限と参照の読みの合計を設定のキーで変える |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[既定の値]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 接続の上限 3 秒・生成 20 秒・比較と一覧と詳細 5 秒・最長 20 秒・プール 10・遊びの上限 60 秒 | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 指定しない上限だけ 5 秒に落ちる |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 書き込みの利用者とパスワードは null・書き込みのプール 5・書き込みの上限 5 秒 |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ 参照の上限 5 秒・参照の読みの合計 10 秒 |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-3 | **[値の扱い]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 最長の上限は、読み取りの目的（生成・比較・一覧・詳細・参照）の最長 |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 最長の上限に書き込みの上限を含めない |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-3.3 | └ 指定した書き込みのプールの大きさを持つ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ 設定のキーの値を持つ |  |  |  |  |  |  |  |  |  | ◯ |  |

### 2. 列とテストの対応表
- C03: `TargetDbPropertiesTest#defaults` [Unit]
- C04〜C06: `TargetDbPropertiesTest#listAndDetailDefaults` [Unit]
- C09・C11: `TargetDbPropertiesTest#writeDefaults` [Unit]
- C12: `TargetDbPropertiesTest#longestCoversTheReadPurposesOnly`（`@MethodSource` の行「generation is the longest read limit」） [Unit]
- C13: `TargetDbPropertiesTest#referenceDefaults` [Unit]（3巡目 伏せ字で、文字列に参照の読みの合計が出ることの表明を消した）
- C14: `TargetDbPropertiesTest#longestCoversTheReadPurposesOnly`（`@MethodSource` の行「the reference limit counts for the longest read limit」。書き込みの上限 60 秒の値も確かめる） [Unit]
- C15・C16: `TargetDbPropertiesTest#bindsReferenceSettings` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C13 と C16。どちらも参照の上限 5 秒と合計 10 秒の既定を確かめる（C16 は Binder を通す違いだけ）。残した（まとめない）: C16 の既定は `@DefaultValue` の注釈の値、C13 はコンストラクターの null の置き換えを通り、作り方（IN-1.1・IN-1.2）と経路が違うため、データだけが違う同じ形ではない（段3・段4）。
- 消した: C10（`writeDefaults` の中の `new WritePool(null)` の既定 5。残す側は C09）。C09 の全体の既定は `Write(null, null, null)` から同じ `WritePool(null)` の既定の枝を通り、同じ 5 を確かめる。
- まとめた: C12 と C14 は、どちらも書き込みの上限（60 秒）を最長に含めないことを確かめる同じ形で、上限の値だけが違うため、`@MethodSource` の2行の `#longestCoversTheReadPurposesOnly` にまとめた（段4）。もと C12 だけが見ていた書き込みの上限の値（60 秒）は、両方の行で確かめる。
- 重複候補: C03 の既定の上限（生成 20 秒・一覧と詳細 5 秒など）は、`TargetDbSettings` の表（設定の有無と値）の C03 の使える設定でも同じ既定を確かめる。残した（まとめない）: 対象が違い（設定の型と点検の結果）、点検の側は目的ごとの上限の写しを見る。片方の確かめを消す形で、段4のまとめ方（形をまとめる）に当たらない。
- 消した（3巡目 伏せ字）: C01・C02（`#toStringMasksConnectionTarget`・`#toStringShowsEmpty`）と C07・C08（`#toStringMasksWriteCredentials`）。設定の型の文字列の形（接続先・ポート・データベース・利用者・パスワード・書き込みの資格情報を *** と出し、空の値は (empty)）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-2.1・2.2・2.7・2.8 と OU-1 を外した）。C13 は、文字列に参照の読みの合計が出ることの表明（もとの OU-1.4）を消した。設定の値がログに出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT#startup`（architecture.md）が受け持つ。


---

## TargetDbSettings（設定の点検: 設定の有無と製品・接続先の値）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 | C36 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定の有無]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ すべて null | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ すべて空文字（環境変数の空） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ すべてそろう |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 一部が欠ける |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[欠ける項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ スキーマが空 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 種類が空 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 接続先が null |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ データベースが空白 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 利用者とパスワードが空 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ スキーマのほかすべて null |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 大文字・小文字の混じる PostgreSQL・小文字の MySQL・大文字の MariaDB |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 扱わない種類（oracle） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 略称（postgres） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[ポート]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 1〜65535 の数（上の端 65535 を含む） |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 数でない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 65536 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ 負 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ 後ろに空白 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.7 | └ 指数の表記 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.8 | └ int に収まらない桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[接続先]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 名前・IPv4・角括弧の IPv6 |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 問い合わせの文字（?）を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.3 | └ 区切り（/）を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ 利用者の区切り（@）を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ ポートの区切り（:）を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.6 | └ 空白を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-5.7 | └ セミコロンを含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5.8 | └ # を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-6 | **[データベース名]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 英数字・下線・日本語 |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.2 | └ ドライバーの設定を足す問い合わせ（?）を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-6.3 | └ & を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-6.4 | └ / を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-6.5 | └ ; を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6.6 | └ 空白を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-6.7 | └ 一重引用符を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-6.8 | └ = を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ NotConfigured | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Usable |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Invalid |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[使える設定の中身]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 製品・ポート・スキーマを設定から読む |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 目的ごとの上限（生成 20 秒・ほか 5 秒）と参照の読みの合計 10 秒 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[問題の項目（設定のキーの名前）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ schema |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ type |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ host |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ database |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.5 | └ username と password |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ type・host・port・database・username・password をこの順にまとめて |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ port |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

### 2. 列とテストの対応表
- C01・C02: `TargetDbSettingsTest#notConfigured` [Unit]
- C03〜C05: `TargetDbSettingsTest#usable` [Unit]（3巡目 伏せ字で、C03 の文字列の形の表明を消した）
- C06〜C11: `TargetDbSettingsTest#missingItems` [Unit]
- C12・C13: `TargetDbSettingsTest#unsupportedType`（`@ValueSource` の2つ） [Unit]
- C16〜C22: `TargetDbSettingsTest#invalidPort`（`@ValueSource` の7つ） [Unit]
- C23〜C29: `TargetDbSettingsTest#invalidHost`（`@ValueSource` の7つ） [Unit]
- C30〜C36: `TargetDbSettingsTest#invalidDatabase`（`@ValueSource` の7つ） [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C14（h2）・C15（sqlserver）の `@ValueSource` の値（残す側は C12 の oracle）。点検は `DatabaseProduct.fromSetting` を使い、扱わない名前はどれも同じ「どの製品の名前とも一致しない」枝で空になり、同じ type の項目になる。C13（略称 postgres）は略称を受け付けないことの確かめとして残した。
- 重複候補: C02 と C01 は値の形（null と空文字）が違うため重複ではない。
- C03 の既定の上限の確かめは `TargetDbProperties` の表の C03 と重なる（そちらのメモを参照）。
- 消した（3巡目 伏せ字）: C03 の、使える設定の文字列にパスワードと接続先を出さないことの表明（もとの OU-2.3）。本体の型ごとの toString の上書きを外したため。

---

## TargetDbSettings・TargetDataSourceConfig#targetDbSettings（設定の点検: 時間とプールの上限とログ）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `TargetDbSettings.inspect` | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ `TargetDataSourceConfig#targetDbSettings`（ログを出す） |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 接続の上限 1 秒未満・生成と一覧と詳細が 1 秒未満・比較が 0・プールの大きさ 0・遊びの上限が短すぎる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 種類が扱わないものでスキーマが空（接続先・利用者は実行ごとに乱数の値） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 設定なし |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 正しい設定 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 一覧と詳細の上限がちょうど 1 秒 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 一覧と詳細の上限が 1 秒未満 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 参照の上限 7 秒・参照の読みの合計 12 秒 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 参照の上限と合計がちょうど 1 秒 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 参照の上限だけ 1 秒未満（0・負・0.999 秒） |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-2.10 | └ 参照の読みの合計だけ 1 秒未満（同じ3つの値） |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  |
| IN | IN-2.11 | └ 両方 1 秒未満（同じ3つの値） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.12 | └ 参照の読みの合計だけ 0.5 秒 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Invalid | ◯ | ◯ |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 使える設定（目的ごとの上限・参照の読みの合計が設定の値） |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[問題の項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ connect-timeout・query-timeout の generate・compare・list・detail・pool の maximum-size・idle-timeout をこの順に | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ query-timeout の list と detail だけ、値を含まない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ query-timeout.reference |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ reference-read-total |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  |
| OU | OU-2.5 | └ reference と reference-read-total の2つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |
| OU | OU-3 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ WARN を1件、キーは items の1つで、値は問題の項目名をカンマでつないだもの |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ ログに接続先・利用者・パスワード・設定の値を含まない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.3 | └ ログを出さない |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

### 2. 列とテストの対応表
- C01: `TargetDbSettingsTest#invalidTimings` [Unit]
- C02: `TargetDbSettingsTest#oneWarningWithNamesOnly`（`@MethodSource` の行「an unsupported type and an empty schema」） [Unit]
- C03・C04: `TargetDbSettingsTest#noWarningOtherwise` [Unit]
- C05・C06: `TargetDbSettingsTest#listAndDetailLimitBoundary` [Unit]
- C07・C08: `TargetDbSettingsTest#referenceLimitsOfOneSecond` [Unit]
- C09〜C14・C18〜C20: `TargetDbSettingsTest#referenceLimitsShorterThanOneSecond`（`@ValueSource` の3つの値 × メソッドの中の3つの組。列は値ごとに、上限だけ・合計だけ・両方の順。C09〜C11 は 0、C12〜C14 は負、C18〜C20 は 0.999 秒） [Unit]
- C21: `TargetDbSettingsTest#oneWarningWithNamesOnly`（`@MethodSource` の行「a too short reference read total」。もとの `referenceReadTotalWarningHasNoValue`） [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C01。C06 の入力（一覧 0.5 秒・詳細 0.999 秒）は C01 の一覧と詳細の部分（一覧 0.999 秒・詳細 0.5 秒）と同じ分類で、結果の項目も同じ。残した（まとめない）: C01 は7つの項目をまとめて、項目の並びの順まで確かめる。C01 の入力から一覧と詳細の値を外す形は確かめを減らす形で、段4のまとめ方（形をまとめる）に当たらない（段3・段4）。
- まとめた: C02 と C21 は、どちらも Invalid のときに WARN を1件、項目名だけで値を出さないことを確かめる同じ形で、設定・項目・出ない値だけが違うため、`@MethodSource` の2行の `#oneWarningWithNamesOnly` にまとめた（段4）。[要確認: 表示名の「起動を止めない」は、テストの中では Invalid の結果とログだけで確かめている。起動が止まらないことは `TargetDbStartupIT`（対象DB の設定とアプリの起動の表）が確かめる]
- 消した: C15〜C17（`@ValueSource` の 0.5 秒。残す側は C18〜C20 の 0.999 秒）。どちらも `getSeconds()` が 0 で、同じ「1 秒未満」の枝を通り、同じ項目になる。境目の 0.999 秒と、0・負の特別な値は残した。3つの組（上限だけ・合計だけ・両方）は別の項目の確かめのため残した。


---

## TargetDbWriteSettings・TargetDataSourceConfig#targetDbWriteSettings（書き込みの設定の点検）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `TargetDbWriteSettings.inspect` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ `TargetDataSourceConfig#targetDbWriteSettings`（ログを出す） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[読み取りの設定]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 使える | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 設定なし |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 扱わない種類で使えない |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[書き込みの資格情報]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 利用者とパスワードの両方 | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |
| IN | IN-3.2 | └ 両方 null |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 空白の利用者と空のパスワード |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 利用者だけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.5 | └ パスワードだけ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[書き込みの上限とプール]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 既定 | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 書き込みの上限 1 秒未満 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ プールの大きさ 0 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.4 | └ 上限ちょうど 1 秒・プール 1 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Usable | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ NotConfigured |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ Incomplete（write.password） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ Incomplete（write.username） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ Incomplete（query-timeout.write） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ Incomplete（write.pool.maximum-size） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[中身と文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 製品・書き込みの上限 5 秒・書き込みの利用者を持つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 文字列にパスワードと利用者を出さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ WARN を1件、キー items、値は項目名だけで利用者を含まない |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ ログを出さない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

### 2. 列とテストの対応表
- C01: `TargetDbWriteSettingsTest#bothCredentials` [Unit]（3巡目 伏せ字で、文字列の形の表明を消した）
- C02・C03: `TargetDbWriteSettingsTest#noCredentials` [Unit]
- C05: `TargetDbWriteSettingsTest#oneCredentialOnly` [Unit]
- C06〜C08: `TargetDbWriteSettingsTest#outOfRangeValues` [Unit]
- C09・C10: `TargetDbWriteSettingsTest#readSettingRequired` [Unit]
- C11: `TargetDbWriteSettingsTest#oneWarningForIncomplete` [Unit]
- C12・C13: `TargetDbWriteSettingsTest#noWarningOtherwise` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`oneCredentialOnly` の中の利用者だけの組。残す側は C11）。C11 は同じ利用者だけの入力で同じ枝を通り、Incomplete の型と、ログの値（`problemItems` をつないだもの）が write.password だけであることを確かめるため、C04 の確かめ（write.password だけの Incomplete）を含む。
- 重複候補: C02 と C13（両方 null）も同じ分類。残した（まとめない）: 対象が違い（C02 は点検の分類、C13 は設定の部品のログ）、確かめも別のため、データだけが違う同じ形ではない。
- 重複候補: C01 と C12（両方そろう）も同じ。C12 はログを見る。残した（まとめない）: C02 と C13 と同じ理由。
- 読み取りの設定の点検（`TargetDbSettings` の表）と同じく、1つの入力の分類を「結果」と「ログ」で2回流す形になっている。
- 消した（3巡目 伏せ字）: C01 の、使える書き込みの設定の文字列にパスワードと利用者を出さないことの表明（OU-2.2 の C01 の ◯）。本体の型ごとの toString の上書きを外したため。C05（`#oneCredentialOnly`）の、足りない設定（Incomplete）の文字列にパスワードを出さないことの表明はテストに残るため、OU-2.2 の行は残した。

---

## TargetDataSourceConfig（読み取りの接続の組み立て）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `hikariConfig` | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `driverProperties` |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.5 | └ `targetDataSource` |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ `connectionInitSql`（製品と目的の表） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-2 | **[製品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL | ◯ |  |  |  | ◯ |  |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ MySQL |  | ◯ | ◯ |  |  | ◯ |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |
| IN | IN-2.3 | └ MariaDB |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-3 | **[設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 既定の上限とプール | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 一覧の上限が最長（30 秒） |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 詳細の上限が最長（21 秒） |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 書き込みの上限だけ長い（90 秒） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3.6 | └ 使えない設定（NotConfigured） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 目的が読み取り |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |
| IN | IN-3.11 | └ 目的が書き込み |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1 | **[プール]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前・読み取り専用・最小 0・最大 10・接続の待ち 3 秒・確かめの待ちは接続の待ち以下・遊びの上限 60 秒・起動時に接続しない・PostgreSQL のドライバー | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ URL に資格情報を含まず、利用者とパスワードを別に渡す（ドライバーの設定にも含めない） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[URL とドライバー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 製品ごとの URL の形 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 製品ごとのドライバーのクラス | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[ドライバーの設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 接続の上限 5 秒（MySQL・MariaDB はミリ秒、PostgreSQL は秒と loginTimeout） |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 手元のファイルの読み込みを止める（MySQL・MariaDB） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ ソケットの上限が 25 秒（既定の最長 20 秒＋5 秒） |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-3.4 | └ ソケットの上限が最長の上限＋5 秒（35・26 秒）、PostgreSQL は秒の単位 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[データソースと条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 作っても接続しない（プールの管理の口が無い） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ `IllegalStateException` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[接続の最初の文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ MySQL・MariaDB の読み取りは時差を UTC にするだけ（定数と同じ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-5.2 | └ PostgreSQL は UTC にする（読み取り・書き込みとも） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-5.4 | └ MySQL・MariaDB の書き込みは UTC に加え STRICT_ALL_TABLES を足す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |

### 2. 列とテストの対応表
- C01: `TargetDataSourceConfigTest#poolSettings` [Unit]
- C02: `TargetDataSourceConfigTest#urlWithoutCredentials` [Unit]
- C07〜C09: `TargetDataSourceConfigTest#driverProperties` [Unit]
- C10〜C14: `TargetDataSourceConfigTest#socketTimeoutFollowsTheLongestLimit` [Unit]
- C15・C16: `TargetDataSourceConfigTest#createDoesNotConnect` [Unit]
- C24〜C29: `TargetDataSourceConfigTest#connectionInitSqlTable`（`@CsvSource` の6組） [Unit]
- C30・C31: `TargetDataSourceConfigTest#readSocketTimeoutIgnoresTheWriteLimit` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C21（MariaDB の `hikariConfig` の最初の文。残す側は C20 と C27）・C22（PostgreSQL の `hikariConfig` の最初の文。残す側は C20 と C24）。`hikariConfig` は製品を分けずに `connectionInitSql(製品, READ)` を引くだけで、その配線は C20 が、製品ごとの値は表の C24・C27 が同じ枝で確かめる。C20 と C26 は、配線の確かめとして C20 を残した。3巡目 層の重なりで C20 も消し、配線は `TargetDbTimeZoneIT#sessionsAreUtc`（表「読み取り・書き込みのプールの接続」の C01〜C03）が受け持つ（下の「消した（3巡目 層の重なり）」）。
- 重複候補: C28・C29（書き込みの最初の文）は `TargetWriteDataSourceConfig` の表の C04・C05 と同じ値を確かめる（あちらは `hikariConfig` 経由。3巡目 層の重なりで、あちらの C04・C05 を消した）。C25（PostgreSQL の書き込み）も `TargetWriteDataSourceConfig` の C01 と重なる。残した（まとめない）: テストのクラスと入口（定数の表と `hikariConfig` の配線）が別で、片方を消す形は段4のまとめ方に当たらない。
- 重複候補: C07・C09 と C30・C31 は、どちらもソケットの上限 25 秒を確かめる。C30・C31 は書き込みの上限を変えても変わらないことが主で、C07・C09 を含む。ただし C07 は接続の上限と手元のファイルの設定も見るため消せない。
- 重複候補: C10〜C14 の最長の上限の選び方は、`TargetDbProperties` の表の C05・C06 と同じ入力（一覧 30 秒・詳細 21 秒）。こちらは＋5 秒と単位の変換を見るため価値がある。
- C17〜C19 の条件は、点検（`TargetDbSettings.inspect`）を環境から呼ぶ形。設定の分類の網羅は `TargetDbSettings` の表に任せている（3巡目 層の重なりで C17〜C19 を消した）。
- 消した（3巡目 層の重なり）: C03〜C06（`#urlAndDriverByType`）・C17〜C19（`#condition`）・C20・C23（`#readConnectionInitSql`）と、それだけが ◯ を持っていた行 IN-1.2・IN-1.3・IN-1.6・IN-1.7・IN-3.2・IN-3.7〜3.9・OU-4.3・OU-4.4・OU-5.3 は、次に含まれる。
  - C03〜C06（製品ごとの URL の形とドライバーのクラス）は、`Mysql`・`Mariadb`・`Postgres` `TargetSchemaReaderIT#readsWithReadOnlyAccount`（表「JdbcTargetSchemaReader（スキーマの読み取りの口: 設定・上限・成功の読み取り）」の C15〜C17。3つの製品で、組み立てた URL とドライバーで実際に接続して読む）と、`TargetDbStartupIT#internalDatabaseStaysDefault`（表「対象DB の設定とアプリの起動」の C05。MariaDB の URL が `jdbc:mariadb://` と設定の接続先で始まる）に含まれる。PostgreSQL の URL の始まりは `TargetWriteTransactionManagerInjectionIT$WithWriteSettings#writeBeansByName`（同じ表の C10。読み取りと同じ組み立ての部品 `poolConfig` を通る書き込みの接続）も確かめる。C03 の角括弧の IPv6 の接続先は、本体が接続先をそのままつなぐだけで分岐が無い。
  - C17〜C19（条件）は、`TargetDbStartupIT#startsWithUnreachableTarget`（同じ表の C02。そろうと読み取りの接続を作る）・`#startsWithoutSetting`（C01。設定なしで作らない）・`#missingItemWarnsOnce`（C03。スキーマが欠けると作らない）に含まれる。C18 の入力（スキーマだけ）と C03 の入力（スキーマだけが欠ける）は違うが、どちらも点検が Usable にならない同じ枝を通る。
  - C20・C23（MySQL の読み取りの `hikariConfig` の最初の文と定数、sql_mode を含まない）は、`TargetDbTimeZoneIT#sessionsAreUtc`（表「読み取り・書き込みのプールの接続」の C01〜C03。`hikariConfig` で作った読み取りのプールで、3つの製品のセッションが UTC になり、最初の文は接続を作るときの1回だけ）と、残る C26・C27（`#connectionInitSqlTable`。MySQL・MariaDB の読み取りの文が時差を UTC にする文そのもので、sql_mode を含まない）に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01（`#poolSettings`）と C15・C16（`#createDoesNotConnect`）は消さなかった。C01: IT（表「JdbcTargetSchemaReader（…成功の読み取り）」の C18〜C20 の読み取り専用・プールの名前・最大 10、表「…失敗の分類とログ」の C12〜C14 の接続の待ち 3 秒、`TargetDbStartupIT#startsWithUnreachableTarget` の起動時に接続しない）は、最小 0・遊びの上限 60 秒・確かめの待ちが接続の待ち以下であることを表明しない（プールの設定の値）。C16（使えない設定で `IllegalStateException`）は、条件が使える設定のときだけ部品を作るため IT では起こせない。C15（作っても接続しない）は `TargetDbStartupIT#startsWithUnreachableTarget`（表「対象DB の設定とアプリの起動」の C02 の OU-4.1）にあるが、C16 と同じメソッドのため、メソッドごと残した。

---

## TargetWriteDataSourceConfig（書き込みの接続の組み立て）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `hikariConfig` | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ `driverProperties` |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ `targetWriteDataSource` と `targetWriteTransactionManager` |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[製品]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.2 | └ MySQL |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ MariaDB |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |
| IN | IN-3 | **[設定]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 既定の書き込みの上限とプール | ◯ |  | ◯ | ◯ |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ 書き込みのプール 2 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 接続の上限 3 秒・書き込みの上限 12 秒 |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 接続の上限 3 秒・書き込みの上限 5 秒 |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-3.5 | └ 使えない書き込みの設定（NotConfigured） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[プール]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 専用の名前・読み取り専用でない・最小 0・最大 5・接続と確かめの待ち 3 秒・遊びの上限 60 秒・起動時に接続しない | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 指定したプールの大きさ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ URL は読み取りと同じ接続先で資格情報を含まず、書き込みの利用者とパスワードを別に渡す・ドライバーのクラス |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[接続の最初の文]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ PostgreSQL は UTC にする | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[ドライバーの設定]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ソケットの上限が書き込みの上限＋5 秒（10 秒・17 秒、PostgreSQL は秒） |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 接続の上限 5 秒（PostgreSQL は loginTimeout も） |  |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 行の数は一致した行（useAffectedRows を false）・手元のファイルの読み込みを止める |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-4 | **[データソースと条件]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 作っても接続せず、トランザクションの管理はそのデータソースだけを使う |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.2 | └ `IllegalStateException` |  |  |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01・C02: `TargetWriteDataSourceConfigTest#poolSettings` [Unit]
- C03: `TargetWriteDataSourceConfigTest#writeCredentialsOutsideTheUrl` [Unit]
- C06〜C08: `TargetWriteDataSourceConfigTest#socketTimeoutFollowsTheWriteLimit` [Unit]
- C09・C10: `TargetWriteDataSourceConfigTest#matchedRowsAndNoLocalFiles` [Unit]
- C11・C12: `TargetWriteDataSourceConfigTest#createDoesNotConnect` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04・C05 と `TargetDataSourceConfig` の表の C28・C29（同じ書き込みの最初の文）。そちらのメモを参照（3巡目 層の重なりで C04・C05 を消した）。
- 消した: C15（書き込みの利用者だけ）・C16（書き込みの資格情報だけ）。残す側は条件の配線の C14 と、分類の網羅の `TargetDbWriteSettings` の表の C11・C09（3巡目 層の重なりで C14 も消した。条件の配線は、表「対象DB の設定とアプリの起動」の C06（利用者だけで作らない）・C08〜C10（両方で作る）・C11（無いと作らない）が受け持つ）。条件は `TargetDbWriteSettings.inspect` の結果が Usable かだけを見るため、成り立たない3つの入力は条件の中で同じ枝を通る。
- 消した（3巡目 層の重なり）: C04・C05（`#connectionInitSql`）・C13・C14（`#condition`）と、それだけが ◯ を持っていた行 IN-1.4・IN-3.6・IN-3.7・OU-2.2・OU-4.3・OU-4.4 は、次に含まれる。
  - C04・C05（MySQL・MariaDB の書き込みの最初の文が UTC と STRICT_ALL_TABLES で、定数と同じ）は、`TargetDbTimeZoneIT#sessionsAreUtc`（表「読み取り・書き込みのプールの接続」の C01〜C03。`hikariConfig` で作った書き込みのプールのセッションが UTC）、`AbstractBusinessDataWriteIT#mysqlRanges`（businessdata-web.md。MySQL・MariaDB の書き込みで、範囲の外の TIMESTAMP と latin1 の外の文字が切り詰められずに 409 `BUSINESS_SAVE_REJECTED` で拒まれ、行が残らない。STRICT_ALL_TABLES が効いていることの確かめ）と、`TargetDataSourceConfig` の表の C28・C29（`#connectionInitSqlTable`。同じ文の値）に含まれる。
  - C13・C14（条件）は、`TargetWriteTransactionManagerInjectionIT$WithWriteSettings`（表「対象DB の設定とアプリの起動」の C08〜C10。読み取りの設定と書き込みの資格情報の両方で、書き込みの部品を作る）・`#noWriteBeansWithoutSettings`（C11。読み取りの設定だけで作らない）と `TargetDbStartupIT#partialWriteSettingWarnsOnce`（C06）に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01・C02（`#poolSettings`）と C11・C12（`#createDoesNotConnect`）は消さなかった。C01・C02: IT（表「対象DB の設定とアプリの起動」の C10 の専用のプール名と読み取り専用でないこと、C09 の書き込みのプールが始まっていないこと、`TargetDbTimeZoneIT` の PostgreSQL の書き込みのセッションが UTC）は、最小 0・最大 5・指定したプールの大きさ・接続と確かめの待ち 3 秒・遊びの上限 60 秒を表明しない（プールの設定の値）。C12（使えない書き込みの設定で `IllegalStateException`）は、条件が使える設定のときだけ部品を作るため IT では起こせない。C11 は C12 と同じメソッドのため、メソッドごと残した。


---

## 対象DB の設定とアプリの起動（Spring の配線）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み取りの設定（起動の引数）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ すべて空 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ そろい、接続先は届かない手元の閉じた番号 |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ スキーマが欠ける |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 扱わない種類 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[書き込みの設定（起動の引数）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 空 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 利用者だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 利用者とパスワードの両方 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 起動して部品を調べる | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ スキーマの読み取りを呼ぶ | ◯ |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 利用者を作ってログインする | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 既存の `@Transactional` の操作（利用者を作る） |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ アプリのロガーを読み取りの間だけ TRACE にする |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[起動と死活]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 起動し、ヘルスチェックが 200 で status UP だけを返す | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ ログインが 200 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[部品]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 対象DB の読み取りの接続を作らない | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 対象DB の読み取りの接続を作る |  | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ |  |
| OU | OU-2.3 | └ 設定の点検が NotConfigured・Usable・Invalid のどれか（入力どおり） | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 書き込みの接続を作らない・書き込みの設定が Incomplete |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ 書き込みの接続とトランザクションの管理を作らない・書き込みの設定が NotConfigured |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.6 | └ 書き込みの設定が Usable |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[内部DB との住み分け]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 型で注入される DataSource・Flyway・JPA のトランザクションの管理が内部DB を使い、移行が当たっている |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 死活の確かめが内部DB を使う |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 型で注入されるトランザクションの管理が JPA のもの |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 既存の操作が内部DB の管理で確定し、行が1件ある |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.5 | └ 書き込みの接続と管理は名前でだけ取れ、既定の候補でなく、対象DB を指す（読み取り専用でない・専用のプール名・JPA でない） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ 対象DB の接続の URL が設定の製品と接続先 |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[接続しない]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 読み取りのプールが始まっていない |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 書き込みのプールが始まっていない |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-5 | **[スキーマの読み取り]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ unconfigured | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ unavailable（CONNECTION_FAILED） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-6 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 設定の部品の WARN を出さない | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-6.2 | └ 設定の部品の WARN を1件、items が欠けた・誤った項目 |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |
| OU | OU-6.3 | └ ログに接続先・利用者・パスワードを出さない |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-6.6 | └ TRACE の追跡が読み取りの入り（`ENTER JdbcTargetSchemaReader#readSchema(GENERATE)`）を出している（漏えいの確かめが空振りしない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01: `TargetDbStartupIT#startsWithoutSetting` [IT]
- C02: `TargetDbStartupIT#startsWithUnreachableTarget` [IT]
- C03: `TargetDbStartupIT#missingItemWarnsOnce` [IT]
- C04: `TargetDbStartupIT#unsupportedTypeWarnsOnce` [IT]
- C05: `TargetDbStartupIT#internalDatabaseStaysDefault` [IT]
- C06: `TargetDbStartupIT#partialWriteSettingWarnsOnce` [IT]
- C07: `TargetDbStartupIT#bothWriteCredentialsStartQuietly` [IT]
- C08: `TargetWriteTransactionManagerInjectionIT$WithWriteSettings#typeInjectionKeepsTheInternalDatabase`（組の1回の起動を分け合う） [IT]
- C09: `TargetWriteTransactionManagerInjectionIT$WithWriteSettings#existingTransactionsUseTheInternalManager`（同上） [IT]
- C10: `TargetWriteTransactionManagerInjectionIT$WithWriteSettings#writeBeansByName`（同上） [IT]
- C11: `TargetWriteTransactionManagerInjectionIT#noWriteBeansWithoutSettings` [IT]
- C13: `TargetDbStartupIT#readFromClosedPortFails` [IT]（3巡目 伏せ字で足した。もとの C12 `TargetDbSecretLeakIT#passwordNeverLogged` の閉じた番号への読み取りの失敗を移した）

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 と C08。どちらも型で注入される DataSource・Flyway・JPA のトランザクションの管理が内部DB を使い、移行が当たっていることを確かめる（C05 は書き込みの設定なしで MariaDB、C08 は書き込みの設定ありで PostgreSQL）。残した（まとめない）: 起動の設定が違い（製品と書き込みの資格情報の有無）、1つの起動にできない。C05 の確かめを削って絞る形は確かめを減らす形で、段4のまとめ方に当たらない。
- まとめた: C08〜C10 は同じ起動の設定（PostgreSQL・書き込みの資格情報の両方）でテストごとにアプリを起動していたため、1回の起動を分け合う組 `TargetWriteTransactionManagerInjectionIT$WithWriteSettings`（`@Nested`・`@TestInstance(PER_CLASS)`）にまとめた（段4）。起動は 3 回から 1 回になり、テストの数と確かめはもとのまま。起動の引数は `TargetDbStartupIT#start` を使う形にそろえた。C07（`TargetDbStartupIT`）は製品（MySQL）と確かめ（起動のログ）が違い、テストごとの起動のため残した（まとめない）。
- 重複候補: C03・C04・C06 のログの確かめは、`TargetDbSettings` の表の C02（ログ）と `TargetDbWriteSettings` の表の C11 と同じ決まりを、起動の配線を通して確かめる。IT は構造化ログ（JSON）の出力と起動が止まらないことを見るため価値がある。残した（まとめない）: 起動の設定がテストごとに違い（欠けた項目・製品・書き込みの資格情報）、どれもテストごとにアプリを起動するため、1クラスにしても起動は減らない。
- C12 は決まりで必要な機能ごとの SecretLeakIT のため、消す候補にはしない、としていた（3巡目 伏せ字で消した。下の「移した」）。
- 直した（3巡目 伏せ字）: 追跡の引数と戻り値を宣言の型で一律に伏せる形にしたため、C12 の出口の行の確かめを `Unavailable[reason=CONNECTION_FAILED]` から `Unavailable[***]` に変えた（入口の行の `GENERATE` は列挙のためそのまま出る。OU-6.5 はそのまま当たる）。読み取りの成功の流れ（実際の PostgreSQL）は、root を TRACE にした `ApplicationSecretLeakIT`（architecture.md の表）でも通す。閉じた番号への読み取りの失敗と、設定の型の文字列化の確かめは、まとめたテストには入れていない。
- 移した（3巡目 伏せ字）: C12（`TargetDbSecretLeakIT#passwordNeverLogged`）を消し、閉じた番号への読み取りの失敗を `TargetDbStartupIT#readFromClosedPortFails`（C13）へ移した。確かめ（CONNECTION_FAILED、TRACE の追跡が読み取りの入りを出している、ログにパスワード・利用者名・接続先が無い）は変えていない。もとはアプリの起動の引数で `cherry.mastersmith` を TRACE にしていたが、C13 は読み取りの間だけ `LoggingSystem` で TRACE にする（IN-3.5 を直した）。C13 は追跡の入りの行（ENTER）だけを見て、出の行（`EXIT … Unavailable[***]`）は見ない（OU-6.6。もとの OU-6.5 は外した）。もとの C12 にあって移していない確かめは、設定の型・点検の結果・書き込みの設定の文字列にパスワードと利用者を出さないこと（もとの OU-6.4。本体の上書きを外したため）と、書き込みの設定が Usable になること（OU-2.6。C07 が同じ書き込みの資格情報の両方で確かめる）。
- 重複候補（3巡目 伏せ字）: C02 と C13 は同じ届かない先（閉じた番号）で起動する。C02 は起動とログの WARN が無いこと、C13 は読み取りの失敗と TRACE の追跡の中の漏えいを見るため、重複ではない。

---

## 読み取り・書き込みのプールの接続（実際の対象DB）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象DB]** |  |  |  |  |
| IN | IN-1.1 | └ PostgreSQL | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ MySQL |  | ◯ |  |  |
| IN | IN-1.3 | └ MariaDB |  |  | ◯ |  |
| IN | IN-2 | **[プールと状態]** |  |  |  |  |
| IN | IN-2.1 | └ 本番の設定の読み取りと書き込みのプールで、JVM の既定のタイムゾーンを3つ替えて、同じ接続を2回借りる | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 本番の設定の読み取りのプールの最初の文を、必ず失敗する文に差し替える |  |  |  | ◯ |
| OU | OU-1 | **[セッション]** |  |  |  |  |
| OU | OU-1.1 | └ 読み取りと書き込みのセッションが UTC（PostgreSQL は UTC、MySQL・MariaDB は +00:00） | ◯ | ◯ | ◯ |  |
| OU | OU-1.2 | └ 2回借りても接続は1つ（最初の文は接続を作るときの1回だけ） | ◯ | ◯ | ◯ |  |
| OU | OU-1.3 | └ 時差つきの日時は同じ時点、時差の無い日時は同じ値、文字列は UTC の表記（JVM の既定に左右されない） | ◯ |  |  |  |
| OU | OU-1.4 | └ 本番の設定の最初の文が UTC にする文 |  |  |  | ◯ |
| OU | OU-2 | **[初期化の失敗]** |  |  |  |  |
| OU | OU-2.1 | └ 借りると `SQLTransientConnectionException` |  |  |  | ◯ |
| OU | OU-2.2 | └ 読み取りの口を通すと Unavailable で、文字列に接続先・利用者・パスワードを出さない |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01〜C03: `TargetDbTimeZoneIT#sessionsAreUtc`（`@EnumSource` の3つの製品。タイムゾーンの3つの値と2回の借り出しはメソッドの中の一連の流れとして1列にまとめた） [IT-TC] PostgreSQL・MySQL・MariaDB
- C04: `TargetDbInitFailureIT#initFailureIsUnavailable` [IT-TC] PostgreSQL

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C03 の最初の文の値の確かめは、`TargetDataSourceConfig` の表の C20〜C29 と同じ文の結果を実物で確かめる（3巡目 層の重なりで、あちらの C20・C23 と `TargetWriteDataSourceConfig` の表の C04・C05 を消し、`hikariConfig` の配線はこの C01〜C03 が受け持つ）。実際の DB がセッションを UTC にすることは単体テストでは分からないため価値がある。決まりで必要な対象DB のコンテナのテストのため、消す候補にはしない。
- 重複候補: C04 の OU-1.4 は `TargetDataSourceConfig` の表の C24 と同じ確かめ（前提の確かめとして置いたもの。表の C22 は段3で消した）。
- C04 の OU-2.2 は `JdbcTargetReadAccess` の借りる失敗の写し替えを実物で確かめる（`JdbcTargetReadAccess` の表を参照）。


---

## JdbcTargetReadAccess（業務データの読み取りの接続を貸す口）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定とデータソース]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 使える設定とデータソース（MySQL） |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ 設定なし | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 使える設定でデータソースなし |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 使えない設定（参照の読みの合計が誤り） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[呼び出しと目的]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `withRead` の一覧 | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ `withRead` の詳細 |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `withRead` の参照 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ `withRead` のスキーマの読み取りの目的（生成） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `withRead` のスキーマの読み取りの目的（比較） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ `product` |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ `referenceReadTotal` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-3 | **[接続と処理の振る舞い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 借りるのが失敗（メッセージに接続先を含む） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 処理が正常に返る |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3.3 | └ 処理が壊れた印を付けて返る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 処理が壊れた印を付けて例外を投げる |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 処理が非検査例外（メッセージに値を含む）を投げる |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ ネットワークの上限を元に戻すのが失敗 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ ネットワークの上限を付けるのが失敗 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 接続を閉じるのが失敗（メッセージに接続先を含む） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ NotConfigured で処理を呼ばない | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 製品が空 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Unavailable（SQLSTATE・業者の番号・クラス名）で処理を呼ばない |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Unavailable の文字列に接続先を出さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ Done（処理の値） |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.6 | └ `TargetReadUnexpectedException` |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 例外にメッセージと原因が無く、クラス名を持つ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ `IllegalArgumentException` |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.9 | └ 製品を設定から返し、接続しない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.10 | └ 参照の読みの合計 10 秒 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.11 | └ `IllegalStateException` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2 | **[貸す組]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 製品・同じ接続・文の上限 5 秒 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[接続の扱い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ネットワークの上限を 10 秒にし、元の値に戻してから閉じる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 元の値に戻す（例外の後も） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ プールから外さずに閉じる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ プールから外してから閉じる |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ プールから外す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 閉じる |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ WARN を1件、例外の添付なし、キーは exceptionClass だけ、接続先を含まない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |

### 2. 列とテストの対応表
- C01〜C03: `JdbcTargetReadAccessTest#notConfigured` [Unit]
- C04: `JdbcTargetReadAccessTest#borrowFailure` [Unit]
- C05: `JdbcTargetReadAccessTest#lendsWithNetworkTimeout`（`@EnumSource` の DETAIL） [Unit]
- C06: `JdbcTargetReadAccessTest#brokenMarkEvicts` [Unit]
- C08: `JdbcTargetReadAccessTest#brokenMarkEvictsOnUnexpectedFailure` [Unit]
- C09: `JdbcTargetReadAccessTest#restoreFailureEvicts` [Unit]
- C10: `JdbcTargetReadAccessTest#uncheckedFailureOfTheWork` [Unit]
- C11: `JdbcTargetReadAccessTest#setTimeoutFailure` [Unit]
- C12〜C14: `JdbcTargetReadAccessTest#purposesAndProduct` [Unit]
- C15: `JdbcTargetReadAccessTest#closeFailure` [Unit]
- C16: `JdbcTargetReadAccessTest#lendsWithNetworkTimeout`（`@EnumSource` の REFERENCE。もとの `lendsForReference`） [Unit]
- C17〜C19: `JdbcTargetReadAccessTest#referenceReadTotal` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C07（`unmarkedIsNotEvicted`。残す側は C05）。C05 は同じ詳細の目的・正常に返る処理で、`never().evictConnection` と閉じることを順まで確かめる。
- まとめた: C16（参照）と C05（詳細）は目的だけが違う同じ形のため、`@EnumSource` の2つの目的の `#lendsWithNetworkTimeout` にまとめた（段4）。もと C05 だけが見ていた製品・元のネットワークの上限に戻す順・プールから外さないこと（OU-3.3）は、参照の行でも確かめる。
- 重複候補: C04 は `TargetDbInitFailureIT`（読み取り・書き込みのプールの接続の表の C04）が実物で同じ写し替え（借りる失敗は Unavailable で接続先を出さない）を確かめる。IT は実際のドライバーの例外を通すため価値がある。


---

## JdbcTargetWriteAccess（業務データの書き込みの口）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定と接続]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 使える書き込みの設定（PostgreSQL・書き込みの上限 4 秒）と H2 のメモリの DB | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 書き込みの設定なし |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[処理の答え]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 行を足して Commit | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ Rollback（行を足さない） |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 行・セーブポイント・行の後に RollbackToSavepointThenInspect |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ セーブポイントなしで RollbackToSavepointThenInspect |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ セーブポイントの後の調べが非検査例外（値を含む） |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ セーブポイントの後の調べが正常で、最後の巻き戻しが失敗 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ 処理が非検査例外（値を含む）を投げる |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.9 | └ `product` を呼ぶ |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-3 | **[トランザクションの管理]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正常 | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 確定が失敗（例外の文に値を含む） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ 巻き戻しが失敗（例外の文に値を含む） |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Done（処理の答えの値） | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ Done（調べの値。セーブポイントの後の行だけが戻っている） |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Done（失敗の答え: 段 ROLLBACK_TO_SAVEPOINT）で調べを呼ばない |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Done（失敗の答え: 段 INSPECT とクラス名） |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ Done（失敗の答え: 段 ROLLBACK・中断あり） |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ NotConfigured で処理を呼ばない・製品が空 |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ 製品を設定から返す |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.9 | └ Failed（段 COMMIT・SQLSTATE・中断あり） |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.10 | └ Failed（段 WORK・クラス名・中断なし） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.11 | └ 文字列に値を出さない（型の名前だけ） |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-2 | **[DB の状態（別の接続で数える）]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 1行が確定している | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 行が無い（巻き戻した） |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| OU | OU-3 | **[貸す組と接続]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 製品・文の上限 4 秒を貸し、返した後に接続が閉じている | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 調べは書き込みと同じ接続 |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 確定に失敗した接続をプールから捨てる |  |  |  |  |  |  | ◯ |  |  |  |

### 2. 列とテストの対応表
- C01: `JdbcTargetWriteAccessTest#commit` [Unit]（H2 のメモリの DB を書き込みの先に見立てる。3巡目 伏せ字で、結果の文字列の形の表明を消した）
- C03: `JdbcTargetWriteAccessTest#rollbackToSavepointThenInspect` [Unit]
- C04: `JdbcTargetWriteAccessTest#inspectWithoutSavepoint` [Unit]
- C05: `JdbcTargetWriteAccessTest#inspectionThrows` [Unit]
- C06・C07: `JdbcTargetWriteAccessTest#notConfigured`（設定なし・使える設定の製品） [Unit]
- C09: `JdbcTargetWriteAccessTest#commitFailure` [Unit]
- C10: `JdbcTargetWriteAccessTest#rollbackFailureKeepsTheAnswer` [Unit]
- C11: `JdbcTargetWriteAccessTest#finalRollbackFailureAfterInspection` [Unit]
- C12: `JdbcTargetWriteAccessTest#workThrows` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ層で同じ組は見つからなかった。
- C08 は Unavailable の中身（手がかり）を確かめていない。[要確認: 借りる失敗の手がかりの中身の確かめが要るか]（3巡目 層の重なりで C08 を消した）
- 3種類の対象DB での書き込みの振る舞いは、このクラスのテストの外（`businessdata.repository` の結合テスト）にある。
- 消した（3巡目 伏せ字）: C01 の、結果の文字列が値の型の名前だけ（`Done[valueType=String]`）であることの表明（OU-1.11 の C01 の ◯）。本体の型ごとの toString の上書きを外したため。C09・C12 の、失敗の結果の文字列に例外の文の値が出ないことの表明はテストに残るため、OU-1.11 の行は残した。
- 消した（3巡目 層の重なり）: C02（`#rollback`）と C08（`#borrowFailure`）と、それだけが ◯ を持っていた行 IN-1.3・IN-2.2・OU-1.8 は、業務データの書き込みの結合テスト（businessdata-web.md）に含まれる。C02（行を足して Rollback の答え → 答えの値の Done、行が残らない）は `AbstractBusinessDataWriteIT#rowCounts`（2行に当たる更新は Rollback の答えになり、答えに入れた拒否の 409 `BUSINESS_ROW_NOT_UNIQUE` が返り、別の接続で数えて変更が残らない。3つの製品）。C08（借りられない接続 → Unavailable で処理を呼ばない）は `BusinessDataWriteTimeoutIT.Writes#unavailableTargets`（応答しない相手と接続を拒む番号への作成が、借りる段の 503 `BUSINESS_TARGET_DB_UNAVAILABLE` になり、処理が書くはずの行が残らない）。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01（`#commit`）と C03（`#rollbackToSavepointThenInspect`）は消さなかった。C01: 確定して行が残り、答えの値が返ることは `AbstractBusinessDataWriteIT#createSentColumnsOnly` が確かめるが、書き込みの設定の文の上限（4 秒）を貸す組に渡すこと（OU-3.1）を表明する IT は無い（書き込みの文の上限を設定で変えて確かめる IT が無い）。C03: 違反の後にセーブポイントへ戻して確かめることは `AbstractBusinessDataWriteIT#duplicateAfterPrecheck`・`#missingReference` と `BusinessDataWriteTimeoutIT.Writes#stallAfterConnecting` の INSPECT の段（`ROLLBACK TO SAVEPOINT` で止める）が通すが、調べが書き込みと同じ接続であること（OU-3.2）と、セーブポイントの前に足した行が調べの間は残り後の行だけが戻ること（OU-1.2）を表明する IT は無い（本番の処理はセーブポイントの前に行を足さない）。


---

## JdbcTargetSchemaReader（スキーマの読み取りの口: 設定・上限・成功の読み取り）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定とデータソース]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 設定なし・データソースなし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 使えない設定・データソースあり |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 使える設定・データソースなし |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 使える設定（既定の上限）とモックの JDBC（空の結果） |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 上限を目的ごとに変えた設定とモックの JDBC |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ アプリを起動し、読み取りの権限だけのアカウントでコンテナの対象DB（標準の見本の表・ビュー・別のスキーマ） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[呼び出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 生成の目的で読む | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 比較の目的で読む |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 生成と比較の両方で読む |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 目的が null |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 上限の秒への変換 `toQueryTimeoutSeconds`（5 秒・5.9 秒・1 秒・int を超える長さ） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 対象DB のプールから接続を借りて調べる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2.7 | └ ログインして監査を残し、対象DB の表を数える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[対象DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ MySQL |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ MariaDB |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |
| IN | IN-3.3 | └ PostgreSQL |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ unconfigured で接続しない | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Success（空の表の一覧） |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Success（製品・設定のスキーマ名・見本の表とビューだけ。別のスキーマの表を含まない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.5 | └ `NullPointerException` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[問い合わせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 問い合わせは4つで、スキーマ名を引数に渡し、接続を閉じる |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 問い合わせごとに生成の上限 20 秒 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 問い合わせごとに比較の上限 5 秒 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 全体の上限は無く、4回とも同じ上限を実行の前に付ける |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 設定した上限（比較 7 秒・生成 30 秒） |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[秒への変換]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 秒の整数（端数は切り捨て、int の最大で止める） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-4 | **[接続と内部DB の住み分け（実物）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 対象DB の接続は読み取り専用、プールの名前は専用、最大 10、内部DB のプールは別の名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-4.2 | └ ログインが 200 で、監査の行は内部DB にある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.3 | └ 対象DB に Flyway の履歴の表もアプリの表も無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01〜C03: `TargetSchemaReaderTest#unconfigured` [Unit]
- C06: `TargetSchemaReaderTest#eachQueryGetsTheFullLimit`（`@MethodSource` の行「COMPARE: 5 seconds」） [Unit]
- C07: `TargetSchemaReaderTest#eachQueryGetsTheFullLimit`（`@MethodSource` の行「GENERATE: 20 seconds」） [Unit]
- C08・C09: `TargetSchemaReaderTest#configuredPerQueryLimits` [Unit]
- C10: `TargetSchemaReaderTest#purposeIsRequired` [Unit]
- C11〜C14: `TargetSchemaReaderTest#toQueryTimeoutSeconds` [Unit]
- C15〜C17: `MysqlTargetSchemaReaderIT`・`MariadbTargetSchemaReaderIT`・`PostgresTargetSchemaReaderIT` の `#readsWithReadOnlyAccount`（共通の確かめは `AbstractTargetSchemaReaderIT`。2つの目的はループの一連の流れとして1列にまとめた） [IT-TC] MySQL・MariaDB・PostgreSQL
- C18〜C20: 同上の `#connectionIsReadOnly` [IT-TC] MySQL・MariaDB・PostgreSQL
- C23: `PostgresTargetSchemaReaderIT#nothingIsWrittenToTheTarget`（共通の確かめは `AbstractTargetSchemaReaderIT`。MySQL・MariaDB の子のクラスでは飛ばす） [IT-TC] PostgreSQL

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05（`compareTimeout`。残す側は C06）。C06 は同じ既定の設定で比較の目的を読み、4回とも 5 秒を実行の前に付けて Success になることを順まで確かめる。
- まとめた: C06（もとの `compareHasNoOverallLimit`）と C07（もとの `generateHasNoOverallLimit`）は、目的と秒だけが違う同じ形のため、`@MethodSource` の2行の `#eachQueryGetsTheFullLimit` にまとめた（段4）。あわせて、もと C04 だけが見ていた問い合わせの数・スキーマ名・閉じること（OU-2.1）と空の表の一覧（OU-1.2）を、両方の行で確かめるようにした。
- 消した: C04（`generateTimeout`。残す側は C07）。段4で C07 に OU-1.2・OU-2.1 の確かめを移した後、C07 は同じ既定の設定・同じモックの JDBC で生成の目的を読み、C04 の確かめ（空の表の一覧・問い合わせ4つ・20 秒・スキーマ名・閉じる）に、実行の前に上限を付ける順を加えて確かめる。読み取りの口の本体は目的に依らず同じ処理を通るため、同じ分岐を通る。
- 重複候補: C18〜C20 の読み取り専用・プール名・最大 10 は、`TargetDataSourceConfig` の表の C01（単体の組み立て）と同じ値。実物の接続が読み取り専用になることは単体では分からないため価値がある。決まりで必要な対象DB のコンテナのテストのため、消す候補にはしない。
- 消した: C21・C22（MySQL・MariaDB の `nothingIsWrittenToTheTarget`。残す側は C23 の PostgreSQL）。ログインと監査は対象DB に触れず、内部DB の部品の配線（対象DB のデータソースを型で注入しない）は製品に依らないため、抽象クラスの中で `assumeTrue` を使い PostgreSQL だけで流す。
- 重複候補: C23 の内部DB の住み分けは、`対象DB の設定とアプリの起動` の表の C05・C08（型で注入される部品が内部DB）と同じ決まりを、対象DB の側に表が無いことから確かめる。見る側が違うため重複ではない。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01〜C03（`TargetSchemaReaderTest#unconfigured`）は消さなかった。C01（設定なし・データソースなし）は `TargetDbStartupIT#startsWithoutSetting`（表「対象DB の設定とアプリの起動」の C01 の OU-5.1）にあるが、C02（使えない設定でデータソースがあり、データソースに触れない）と C03（使える設定でデータソースが無い）は、読み取りの接続が設定の使えるときだけ作られるため IT では起こせない（単体テストだけの確かめ）。同じメソッドのため、メソッドごと残した。

---

## JdbcTargetSchemaReader（スキーマの読み取りの口: 失敗の分類とログ）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ モックの JDBC | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ コンテナの対象DB（MySQL・MariaDB・PostgreSQL の順） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 問い合わせが `SQLTimeoutException` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 問い合わせが取り消しの SQLSTATE |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 接続の途中で応答を待ちきれない（原因に `SocketTimeoutException`） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ プールの待ちの打ち切り（原因に接続の失敗なし） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ プールの待ちの打ち切りの原因が認証の失敗（文言に利用者と接続先を含む場合を含む） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 3つ目の問い合わせで表が無い |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 誤ったパスワードで起動したアプリ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 受け付けるが応答しない相手 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.10 | └ 読み取りの途中で対象DB を止める（アプリと対象DB の間の中継を閉じて見立てる） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ unavailable（TIMEOUT） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ unavailable（CONNECTION_FAILED） |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 途中の写しを返さず、3回で止めて接続を閉じる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 接続の待ち 3 秒で打ち切る（2.9〜8 秒） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[ログと結果の文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ WARN を1件、例外の添付なし、キーは purpose・reason・sqlState だけ、理由と SQLSTATE を含み、文言・接続先・利用者・パスワードを含まない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 読み取りの口の WARN を1件、reason CONNECTION_FAILED、exception の項目なし |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 結果の文字列とアプリのログに接続先・利用者・パスワードが無く、対象DB に関わるログに例外が無い |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.4 | └ アプリのログにドライバーの認証の失敗の文言が無い |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |

### 2. 列とテストの対応表
- C01〜C04: `TargetSchemaReaderTest#timeouts`（4つの独立の入力） [Unit]
- C07: `TargetSchemaReaderTest#failureInTheMiddle` [Unit]
- C08: `TargetSchemaReaderTest#warningCarriesKindOnly` [Unit]
- C09〜C11: `Mysql`・`Mariadb`・`Postgres` `TargetSchemaReaderIT#wrongPassword` [IT-TC] MySQL・MariaDB・PostgreSQL
- C12〜C14: 同上の `#unresponsiveServer` [IT-TC] MySQL・MariaDB・PostgreSQL（応答しない相手は手元の `SilentServer`）
- C15〜C17: 同上の `#stoppedDatabase` [IT-TC] MySQL・MariaDB・PostgreSQL（2巡目 段1で、このクラスだけのコンテナを止める形から、共有のコンテナの前に置いた中継（`StallingRelay`）を閉じる形にした）

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05（モックの認証の失敗）と C09〜C11（実物の誤ったパスワード）。結果は同じ CONNECTION_FAILED（3巡目 層の重なりで C05 を消した。下の「消した（3巡目 層の重なり）」）。残した（まとめない）: 層（Unit と IT-TC）が違い、実物はドライバーごとの例外の形を通す。決まりで必要な認証の失敗・対象DB のコンテナのテスト。
- 重複候補: C08 と C09〜C11 は、どちらも認証の失敗で WARN を1件、例外の添付なしを見る。C08 はキーの並び、IT は実物の文言が出ないことを見る。
- 重複候補: C01〜C04 の打ち切りの分類は、`SqlFailures` の表の C05〜C08 と同じ入力（取り消しの SQLSTATE・`SQLTimeoutException`・`SocketTimeoutException`）。分類を `SqlFailures` に任せているなら、こちらは写し替えの代表1〜2件に減らす候補。C04（プールの打ち切り）はこちらにしかない。[要確認: 読み取りの口が `SqlFailures` を使うか]
- C15〜C17 はクラスの最後（`@Order(6)`）に、アプリが向く中継を閉じる（つないでいた接続が切れ、つなぎ直しも拒まれる）ため、順に頼る一連の流れ。2巡目 段1で、このクラスだけのコンテナ（`TargetDbTestDatabase#dedicated`）を起動して止める形から替えた（コンテナの起動を省くため。Testcontainers の止め方はコンテナを消すもので、アプリからは接続が切れてつなぎ直しが拒まれる点で、中継を閉じるのと同じに見える。分類は `JdbcTargetSchemaReader#classify` の時間切れでない側で決まる）。
- 消した（3巡目 層の重なり）: C05・C06（`#connectionFailures`）と、それだけが ◯ を持っていた行 IN-2.6 は、C09〜C11（`#wrongPassword`。3つの製品の実物の認証の失敗が、プールの待ちの打ち切りの原因として CONNECTION_FAILED になる）と、C15〜C17（`#stoppedDatabase`。つなぎ直しを拒まれて CONNECTION_FAILED）・表「対象DB の設定とアプリの起動」の C13（`TargetDbStartupIT#readFromClosedPortFails`。閉じた番号への接続の拒否で CONNECTION_FAILED）に含まれる。単体はモックで作った例外の形、IT はドライバーが実際に投げる例外の形で、同じ分類の枝を通る。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C08（`#warningCarriesKindOnly`）は消さなかった。C09〜C11 は WARN の水準・reason・例外の添付が無いこと・接続先・利用者・パスワード・ドライバーの文言が出ないことを表明するが、キーが purpose・reason・sqlState だけであることと、SQLSTATE（28P01）を載せることを表明する IT は無い。


---

## SchemaQueries（情報スキーマの読み手: MysqlSchemaQueries・PostgresSchemaQueries）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ MySQL | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ MariaDB |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  | ◯ |  |
| IN | IN-1.3 | └ PostgreSQL |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  | ◯ |
| IN | IN-2 | **[読むスキーマとアカウント]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 標準の見本（表・主キーの順の違う表・記号の名前の表・ビュー。別のスキーマに表と外部キーの先あり）を読み取りの権限だけのアカウントで読む | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.2 | └ 同じスキーマを管理者で読む |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.3 | └ 表の無いスキーマを管理者で読む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 型の表記を確かめる表（tinyint(1)・unsigned・bit、PostgreSQL は boolean と bit）を別のスキーマに作って読む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ シーケンスとシステムで版を持つ表を作って読む（MariaDB） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ マテリアライズドビュー・シーケンス・パーティションの親と子・親への外部キーを作って読む（PostgreSQL） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.7 | └ 読み取りの権限だけのアカウントで行を足す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1 | **[表とビュー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 製品・スキーマ名、設定のスキーマの表とビューだけ（別のスキーマの表を含まない） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ビューの印が立ち主キーが空、表は印なし | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 表の数によらず問い合わせは4回 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 表の無いスキーマは空の写し |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ シーケンスを除き、版を持つ表は表として、隠れたカラムを一覧と主キーから除く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ マテリアライズドビュー・シーケンス・パーティションの子を除き、親を1つの表とし、子への制約は1つの外部キーにまとまる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[カラム]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 定義の順、型の名前（製品ごと）・長さ・精度・桁・NULL の可否・既定値（製品ごとの書き方）・注釈 |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 空白だけの注釈・注釈の無い表は注釈なし |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 型の全体の表記を読む（varchar(40)・tinyint(1)・bit(1)、精度からは見分けられない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ unsigned の付いた tinyint(1) の表記が製品で違う（MySQL は幅を落とす、MariaDB は残す） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ PostgreSQL は型の全体の表記を持たない（null）、boolean の型の名前は bool |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ DB が返す大文字・小文字を保ち、小文字で探すと見つからない |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 引用符・空白・セミコロンを含む名前を読む |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[キー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 主キーは主キーの中の順（定義の順と違う） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 同じスキーマへの外部キーだけを、名前・カラム・参照先の表とカラムつきで読む |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 別のスキーマを見られる管理者でも、別のスキーマへの外部キーを含めない |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[DB を変えない]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 読む前後でスキーマの写しが等しく、行の数が変わらない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 読み取りの権限だけのアカウントの写しが管理者の写しと等しい |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-5.3 | └ 読み取りの権限だけのアカウントは書き込めず（SQLException）、行の数が変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |

### 2. 列とテストの対応表
- C01〜C03: `MysqlSchemaQueriesIT`・`MariadbSchemaQueriesIT`・`PostgresSchemaQueriesIT` の `#tablesAndViewsOfTheSchemaOnly`（共通の確かめは `AbstractSchemaQueriesIT`） [IT-TC] MySQL・MariaDB・PostgreSQL
- C04〜C06: 同上の `#columnsInDefinitionOrder` [IT-TC] MySQL・MariaDB・PostgreSQL
- C07〜C09: 同上の `#namesKeepCase` [IT-TC] MySQL・MariaDB・PostgreSQL
- C10〜C12: 同上の `#keys`（読み取りのアカウントと管理者の2回の読みはループの一連の流れとして1列） [IT-TC] MySQL・MariaDB・PostgreSQL
- C13〜C15: 同上の `#symbolNames` [IT-TC] MySQL・MariaDB・PostgreSQL
- C16〜C18: 同上の `#fullColumnType` [IT-TC] MySQL・MariaDB・PostgreSQL
- C19〜C21: 同上の `#emptySchema` [IT-TC] MySQL・MariaDB・PostgreSQL
- C22〜C24: 同上の `#readOnlyAccount` [IT-TC] MySQL・MariaDB・PostgreSQL
- C25: `MariadbSchemaQueriesIT#mariadbSpecificObjects` [IT-TC] MariaDB
- C26: `PostgresSchemaQueriesIT#postgresSpecificObjects` [IT-TC] PostgreSQL

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07〜C09（名前の大文字・小文字）の主キーの確かめ（OU-4.1）は C10〜C12・C13〜C15 でも見る。小文字で探すと見つからないことは `TargetSchema` の表の C02（値の型の決まり）と同じで、ここで確かめるのは DB が返す大文字・小文字を保つことだけ。残した（まとめない）: C07〜C09 を C01〜C03 に足す形は、メソッドを1つにして流れるケースを製品ごとに1つ減らす形で、段4のまとめ方（データだけが違う同じ形・同じ文脈のクラス）に当たらない。クラスごとに1つのコンテナを共有するため、時間の得も小さい。
- 重複候補: C13〜C15（DB を変えない）と C22〜C24（書き込めない・行の数が変わらない）は、どちらも行の数が 1 のままを確かめる。残した（まとめない）: 見る理由（読みが DDL・DML を流さない／アカウントの権限）と入力（記号の名前の読み取り・書き込みの試み）が違い、同じ形ではない。
- 重複候補: C10〜C12 は読み取りのアカウントと管理者で同じ写しを読むことを確かめており、C22〜C24 の「写しが等しい」と重なる。
- 3種類の DB の結合テストは決まりで必要なため、製品ごとの列は消す候補にしない。
- C19〜C21 は `TargetSchema` の表の C34（表の無い写しが正しい）の実物版。


---

## 見本の対象DB の初期化の台本（`docker/targetdb/<種類>/`）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象DB]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ MySQL | ◯ |  |  | ◯ |  |  |
| IN | IN-1.2 | └ MariaDB |  | ◯ |  |  | ◯ |  |
| IN | IN-1.3 | └ PostgreSQL |  |  | ◯ |  |  | ◯ |
| IN | IN-2 | **[台本の流し方]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 01・02・03 を初期化の場所に置いて起動する | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 01・02 だけの状態（IN-2.1 の後に書き込みのアカウントを消す）で、03 を後から2回流し、新しいパスワードで3回目、空のパスワードで4回目を流す |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[書き込みのアカウント]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見本の表の行の追加・更新・削除が1行ずつ通る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ CREATE TABLE・DROP・ALTER・TRUNCATE・CREATE INDEX・CREATE VIEW・スキーマ（データベース）の作成・一時の表が拒まれる | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 01・02 だけでは書き込みのアカウントで入れない |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.4 | └ 2回流しても正常に終わり、同じ権限になる |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.5 | └ パスワードを替えて流すと新しいパスワードで入れ、古いパスワードでは入れない |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.6 | └ 空のパスワードでは終わりの値 1 で止まる |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.7 | └ 台本の出力にパスワードを出さない |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2 | **[読み取りのアカウント]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 行を足せない | ◯ | ◯ | ◯ |  |  |  |

### 2. 列とテストの対応表
- C01〜C03: `TargetDbSampleInitScriptIT#initScriptsAndRerun`（`@EnumSource` の3つの製品。初期化の場所の台本で作ったアカウントの部分） [IT-TC] MySQL・MariaDB・PostgreSQL
- C04〜C06: `TargetDbSampleInitScriptIT#initScriptsAndRerun`（同じテストの、アカウントを消した後に流し直す部分。一連の流れを1列にまとめた） [IT-TC] MySQL・MariaDB・PostgreSQL

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C03 と C04〜C06 の OU-1.1・OU-1.2（書き込みのアカウントの権限）は同じ確かめの部品（`assertWriterRights`）を通す。C04〜C06 は流し直しの後に2回呼ぶ。台本の流し方が違うため重複ではない。決まりで必要な対象DB のコンテナのテスト（書き込みのアカウントに DDL を与えない決まり）のため、消す候補にはしない。
- まとめた（2巡目 段1）: もとの `#initScripts`（C01〜C03）と `#rerunOnExistingDatabase`（C04〜C06）は、製品ごとに別のコンテナを起動していた。1つのテスト（`#initScriptsAndRerun`）で同じコンテナを続けて使い、(a) の確かめの後に管理者で書き込みのアカウントを消して (b) の前提（01・02 だけの状態）を作る形にした（MySQL・MariaDB は `DROP USER`、PostgreSQL は `DROP OWNED BY` と `DROP ROLE`）。列（IN・OU の組）は変えていない。コンテナの起動が製品ごとに 2 回から 1 回になる。
- OU-2.1 は `SchemaQueries` の表の C22〜C24（読み取りの権限だけのアカウントは書き込めない）と同じ決まりを、テストの部品のアカウントではなく、見本の台本が作るアカウントで確かめる。対象が違うため重複ではない。

---

## 構造の決まり（targetdb の境界と、対象DB のテストの拡張の順）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査するクラスの範囲]** |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ `targetdb` のクラス（本体） | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.3 | └ `cherry.mastersmith` のテストのクラス全体（見本を除く） |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.4 | └ 誤った順と正しい順の見本のクラス |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1 | **[依存とパッケージ]** |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 直下・config・domain・repository・service の5つのパッケージにだけ置く（web 層を持たない） | ◯ |   |   |   |   |   |   |   |
| OU | OU-2 | **[JDBC とトランザクション]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 読み取りの `executeQuery` の呼び出しが実際にある（規則の空振りでない） |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ 書き込み・DDL の JDBC と Spring JDBC の操作を呼ばない |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ `JdbcTemplate` に依存しない |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ `@Transactional` に依存しない |   |   |   |   | ◯ |   |   |   |
| OU | OU-3 | **[拡張の登録の順]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 両方の拡張を登録するクラスが実際にあり、すべてログの取り込みを先に登録している |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.2 | └ 誤った順の見本だけを違反として報告する |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.3 | └ 登録の順のとおりに拡張を読み取る |   |   |   |   |   |   |   | ◯ |

### 2. 列とテストの対応表
- C03: `TargetDbBoundaryArchitectureTest#onlyKnownSubPackages` [Arch] — もとの `#targetdbDoesNotKnowTheDsl` の2つ目の規則（規則の文は変えていない）
- C04〜C06: `TargetDbBoundaryArchitectureTest#noUpdateOperations` [Arch]
- C07: `TargetDbBoundaryArchitectureTest#noTransactions` [Arch]
- C08: `ExtensionOrderArchitectureTest#outputCaptureIsRegisteredFirst` [Arch]
- C09: `ExtensionOrderArchitectureTest#ruleDetectsWrongOrder` [Arch]
- C10: `ExtensionOrderArchitectureTest#readsRegistrationOrder` [Arch]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07（`@Transactional` に依存しない）は、`targetdb` の書き込みの口（`JdbcTargetWriteAccess`）がトランザクションの管理を名前で使う形と両立している。業務データの境界の検査（`docs/pcl/backend/businessdata-service.md` の構造の決まり）にも同じ形の規則があるが、対象のパッケージが違うため重複ではない。
- 重複候補: C05 は書き込みの JDBC の操作を禁じるが、`JdbcTargetWriteAccess` の書き込みは `businessdata.repository` の `RowSqlExecutor` が文を流す形のため成り立つ。業務データの側の「文を作る・実行する所の一覧」（`businessdata-service.md` の構造の決まりの C05）は `targetdb.repository` の3つのクラスを許しており、こちらの規則（書き込みは無し）と合わせて読む。
- `ExtensionOrderArchitectureTest` は `testsupport/` に置かれているが、構造の検査のため表にした。
- まとめた（機能の境界の表）: C01（`#configAndRepositoryStayInside`。targetdb の外から targetdb.config・targetdb.repository に依存しない）と、C02（もとの `#targetdbDoesNotKnowTheDsl` の1つ目の規則。DSL・DSL の管理・web の層に依存しない）を、`FeatureDependencyArchitectureTest` の1つの表（targetdb の行。ほかの行に targetdb の config・repository を書かない）へ移し、列を外した（依頼者の承認による。`docs/pcl/backend/architecture.md` の依存してよい先の表の C22 と、被依存の表の C09）。C03 は、2つ目の規則（下位のパッケージの一覧）だけの `#onlyKnownSubPackages` として残した。

