# 共通部品（common）のテストの PCL

`backend/src/test/java/cherry/mastersmith/common/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません。ただし、その中の本物のテスト `ContainerRuntimeRequirementTest`（2巡目 段3）は表にしました）。書き方は `docs/pcl/README.md` に従います。`CommonPersistenceBoundaryArchitectureTest` は構造の検査のため、`docs/pcl/backend/architecture.md` の「構造の決まり」の表に置きます。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `common/db/DatabasePersistenceIT.java` | IT |
| `common/error/domain/ProblemTypeTest.java` | Unit・Prop |
| `common/error/service/ProblemTypeRegistryTest.java` | Unit |
| `common/error/service/ProblemTypeDuplicateStartupIT.java` | IT |
| `common/error/web/BusinessExceptionPropertiesTest.java` | Unit |
| `common/error/web/DefaultErrorResponseWriterTest.java` | Unit |
| `common/error/web/ErrorPathControllerTest.java` | Unit |
| `common/error/web/ErrorResponseFactoryTest.java` | Unit |
| `common/error/web/ErrorResponseIT.java` | IT |
| `common/error/web/FilterExceptionErrorLogIT.java` | IT |
| `common/error/web/GlobalExceptionHandlerTest.java` | Unit |
| `common/error/web/ProblemBaseUrlResolverTest.java` | Unit |
| `common/error/web/ProblemTypeHtmlRendererTest.java` | Unit |
| `common/error/web/ProblemTypePageIT.java` | IT（段4で、もとの `AuthProblemTypesIT`・`AccessProblemTypesIT` を表 `#featureProblemTypesArePublished` にまとめた。その列は auth.md・access.md の問題の種類の表に置く） |
| `common/health/HealthEndpointIT.java` | IT |
| `common/health/TimeBoundedDbHealthIndicatorTest.java` | Unit |
| `common/i18n/domain/AcceptLanguageResolverTest.java` | Unit・Prop |
| `common/observability/ExternalExportIT.java` | IT |
| `common/observability/HistogramBucketsIT.java` | IT |
| `common/observability/JsonLogFormatTest.java` | Unit |
| `common/observability/LockFailureSafeTraceInterceptorTest.java` | Unit |
| `common/observability/MaskingTraceInterceptorTest.java` | Unit（3巡目 伏せ字で足した） |
| `common/observability/OtlpLogExportIT.java` | IT |
| `common/observability/SanitizingLogRecordExporterTest.java` | Unit |
| `common/observability/SanitizingSpanExporterTest.java` | Unit |
| `common/observability/SpringWebBodyLogIT.java` | IT（3巡目 伏せ字で足した） |
| `common/observability/TraceAspectIT.java` | IT |
| `common/observability/TraceIdProviderTest.java` | Unit |
| `common/observability/TracingAndLoggingIT.java` | IT |
| `common/observability/UrlQueryStrippingObservationFilterTest.java` | Unit |
| `common/paging/PagingTest.java` | Unit・Prop |
| `common/persistence/ConstraintViolationsTest.java` | Unit |
| `common/persistence/KeyedUpsertExecutorTest.java` | Unit（本物の H2 のメモリーの DB を使う） |
| `common/persistence/RowLockFailuresTest.java` | Unit |
| `common/persistence/RowLockUnavailableExceptionTest.java` | Unit |
| `common/request/domain/RequestOriginTest.java` | Unit（2巡目 段2で、`user/domain/` から型とともに移した） |
| `common/request/web/RequestContextResolverTest.java` | Unit（2巡目 段2で、もとの `user/web/MeRequestContextResolverTest`・`useradmin/web/UserAdminRequestContextResolverTest` をまとめた） |
| `common/security/ApiAccessTest.java` | Unit |
| `common/security/SecurityExtensionValidatorTest.java` | Unit |
| `common/text/UnicodeTextTest.java` | Unit |
| `common/web/CacheControlFilterTest.java` | Unit |
| `common/web/RequestSizeLimitFilterTest.java` | Unit（段4で、もとの `RequestSizeLimitRoutesTest` を組 `Routes`（`@Nested`）にまとめた） |
| `common/testsupport/ContainerRuntimeRequirementTest.java` | Unit（2巡目 段3で、もとの `targetdb/testsupport/ContainerRuntimeCheckTest`・`internaldb/testsupport/InternalDbPostgresRuntimeCheckTest` をまとめた） |
| `common/persistence/CommonPersistenceBoundaryArchitectureTest.java` | Arch（`architecture.md` に置く） |

パスは `backend/src/test/java/cherry/mastersmith/` からの相対です。

## 表の目次

1. ProblemType・LocalizedText・BusinessException（問題の種類の定義）（17 列）
2. ProblemTypeRegistry・ProblemTypeCatalog（問題の種類の登録簿）（6 列）
3. ErrorResponseFactory（Problem Details の組み立て）（6 列）
4. DefaultErrorResponseWriter（フィルターの中からのエラー応答の書き出し）（5 列）
5. ProblemBaseUrlResolver（説明ページの URL の基点）（12 列）
6. 例外のエラー応答への変換（GlobalExceptionHandler、4xx）（11 列）
7. 例外のエラー応答への変換（GlobalExceptionHandler、5xx とログ）（6 列）
8. ErrorPathController（/error への転送のエラー応答）（11 列）
9. 問題の種類の説明ページ（ProblemTypeHtmlRenderer・GET /api/problems/{slug}）（17 列）
10. 内部DB のヘルスチェック（TimeBoundedDbHealthIndicator・GET /actuator/health）（13 列）
11. AcceptLanguageResolver（表示の言語の判定）（25 列）
12. 内部DB（組み込みの H2）の接続とスキーマの変更（3 列）
13. TraceIdProvider（今のトレースIDの取り出し）（5 列）
14. UrlQueryStrippingObservationFilter（観測の属性から問い合わせの部分を除く）（6 列）
15. SanitizingSpanExporter（外へ送るスパンから秘密を除く）（5 列）
16. SanitizingLogRecordExporter（外へ送るログから個人の値を伏せる）（4 列）
17. メソッドの呼び出しの追跡（TraceAspect・LockFailureSafeTraceInterceptor・MaskingTraceInterceptor）（13 列）
18. JSON のログの形（logback-spring.xml）（10 列）
19. 分散トレースとログの相関（traceparent・トレースID）（9 列）
20. 指標のバケットの境界（management.metrics.distribution.slo）（2 列）
21. 外部エクスポート（OTLP のトレース・ログ・指標）（7 列）
22. Paging（管理の一覧のページ送りの計算）（26 列）
23. UnicodeText（Unicode の空白・制御の文字の判定）（32 列）
24. ApiAccess・ApiAccessLevel（API の分類の印の形）（3 列）
25. SecurityExtensionValidator（セキュリティの決まりを足す部品の検査）（6 列）
26. RowLockFailures（行の排他の失敗の判定とログ）（28 列）
27. RowLockUnavailableException（行の排他を取れなかった例外）（3 列）
28. ConstraintViolations（制約の違反の手がかりの集め方）（10 列）
29. KeyedUpsertExecutor（あれば更新・無ければ挿入。execute）（8 列）
30. KeyedUpsertExecutor（鍵の衝突の判定。isKeyConflict と失った行の例外）（15 列）
31. CacheControlFilter（応答の Cache-Control）（13 列）
32. RequestSizeLimitFilter・RequestBodyLimitRoute（要求の本文の上限）（12 列）
33. RequestOrigin（要求の送り手の情報）（2 列）
34. RequestContextResolver（要求の文脈の読み取り）（8 列）
35. ContainerRuntimeRequirement（コンテナの実行環境の確かめ。対象DB と内部DB の PostgreSQL のテストの拡張）（9 列）
36. MaskingTraceInterceptor（引数と戻り値を宣言の型で一律に伏せる）（15 列）
37. Spring MVC の本文のログ（application.yaml の OFF）（2 列）

## 重複候補の要約

- 全体で 37 枚の表・385 列（3巡目 層の重なりで、同じ入力と結果を結合テストが確かめる単体テストの 20 列を消した。前は 405 列。下の「3巡目 層の重なり」を参照。3巡目 伏せ字の2段目で、本体の型ごとの toString の上書きを外したため、ConstraintViolations の表から文字列の形の1列を消した。前は 406 列。3巡目 伏せ字で、追跡の表に3列を足し、2枚の表（15 列・2 列）を足した。前は 35 枚・386 列。2巡目 段3で、説明ページ・分散トレース・指標のバケットの表から4列を消し、targetdb.md・internaldb.md から ContainerRuntimeRequirement の表（9 列）を移した。段3で 6 列を消した。前は 380 列。2巡目 段1で 6 列を消した。表の見出しの行で数え直すと 375 列から 369 列。2巡目 段2で、user.md・useradmin.md から2枚の表（12 列）をここへ移した・まとめた）。重複が疑われる列の組は約 45 組だった（同じ層で包まれるもの・単体と IT で同じ組のものを含む）。
- 段3（重複を消す）で消したもの: `SanitizingLogRecordExporterTest#nonStringValueMasked`、`RequestSizeLimitFilterTest#chunkedLimitPlusOneRejected`、`HealthEndpointIT#noStore`（config.md の `SecurityHeadersIT#headersOnEveryResponse`（段4の後は `ExposureIT.SecurityHeaders#headersOnEveryResponse`）のヘルスの場合が同じ要求で no-store だけを確かめる）、`ErrorPathControllerTest#mapsKnownStatuses` の 404 と 413 の2行、`KeyedUpsertExecutorTest#noValueIsExposed` の判定の部分、`BusinessExceptionPropertiesTest#noExtraProperties` の detail の1行。
- 段3で残したもの: `ErrorResponseIT` の4xx の種類ごとの列（単体は Spring を起動しない MockMvc で、Spring Boot の設定・セキュリティのフィルター・実際の Tomcat を通る価値が IT の側にだけある）、`TracingAndLoggingIT#newTraceWithoutHeader`（同じ構成で 32 桁の16進の形を見るほかのテストが無い）、`DefaultErrorResponseWriterTest#writesUtf8`（生のバイトが UTF-8 であることはこれだけが見る）、`HistogramBucketsIT#httpServerRequestsBuckets`（表の変換メモはまとめる候補）、`ProblemTypeRegistryTest`・`ProblemTypePageIT` に当たる候補（common.error.service の余裕が小さく、問題の種類の重なりは段4で扱う）。
- いちばん多いのは、例外のエラー応答への変換（4xx）の単体（`GlobalExceptionHandlerTest`）と IT（`ErrorResponseIT`）の7組。405・406・415・壊れた JSON・空の名前・値の欠け・型の誤りを、同じ組で2回ずつ確かめている。IT の価値（実際の Tomcat・トレースID）は代表の数本で足りるため、IT の側の種類ごとの列が消す候補。
- 同じ層で包まれる組（消す候補）の目立つもの:
  - `TracingAndLoggingIT#newTraceWithoutHeader` は `#sameTraceIdWithinRequestOnly` と `NoSampling#traceIdsStillAssigned` に包まれる（段3では残した。2巡目 段3で、`#sameTraceIdWithinRequestOnly` に 32 桁の16進の確かめを足して消した。分散トレースとログの相関の表の変換メモを参照）。
  - `SanitizingLogRecordExporterTest#nonStringValueMasked` は `#personalValuesMasked` に包まれる（段3で消した）。
  - `RequestSizeLimitFilterTest#chunkedLimitPlusOneRejected` は `#chunkedOverLimitRejected` に包まれる（段3で消した）。
  - `HistogramBucketsIT#httpServerRequestsBuckets` の境界の確かめは `#noDefaultHistogram` に包まれる（表の変換メモはまとめる候補のため、段3では残した）。段4でも残した（まとめない。表の変換メモを参照）。2巡目 段3で、`#noDefaultHistogram` に 401 とログインの道の Timer の確かめを足して消した。
  - `DefaultErrorResponseWriterTest#writesUtf8` は `#bodyMatchesFactory` にほぼ包まれる（生のバイトの確かめがあるため、段3では残した）。
- まとめる候補（同じ入力を別のテストで見ている）: `GlobalExceptionHandlerTest#unexpectedException`・`#serverErrorLogging`・`#otherServerErrorsKeepTheCause`、`#businessException`・`#clientErrorLogging`、`OtlpLogExportIT#keyValuesExported`・`#personalValuesMasked`、`JsonLogFormatTest#mandatoryFields`・`#noCallerOrHost`。段4でも残した（まとめない）: どれも同じ入力で別の確認事項を見るテストで、1つのメソッドにすると流れるケースの数が減る（`OtlpLogExportIT#personalValuesMasked` は個人の値の漏れの確かめでもある）。
- 単体と IT で同じ組だが、IT に配線の価値があるもの: 問題の種類の重複（`ProblemTypeRegistryTest` と `ProblemTypeDuplicateStartupIT`）、URL の基点（`ProblemBaseUrlResolverTest` と `ErrorResponseIT` の入れ子）、追跡（`LockFailureSafeTraceInterceptorTest` と `TraceAspectIT`）、ヘルスの時間切れ（`TimeBoundedDbHealthIndicatorTest` と `HealthEndpointIT`）。
- 秘密・個人の値の漏れの確かめ（`OtlpLogExportIT`・`TracingAndLoggingIT#secretsNotLogged`・`DatabasePersistenceIT#passwordIsNotLogged`・行の値を出さない確かめ）と性質ベースのテストは、決まりで必要なため消す候補にしない。
- 2巡目 段1（テストの時間を短くする）: 文脈・起動を減らすため、`ErrorResponseIT` の入れ子 `ConfiguredBaseUrl`（設定の URL が勝つ。単体の `ProblemBaseUrlResolverTest` に含まれる）、`TraceAspectIT#defaultsBound`・`#filtersWork`（入れ子 `TraceEnabled` の実際の出力と `config.ExposureIT.SecurityHeaders` に含まれる。入れ子は実行中に TRACE に切り替える形にした）を消し、`DatabasePersistenceIT` の起動の確かめ3つを `#dataSurvivesRestart` の最初の起動に寄せた。各表の変換メモに書いた。
- 段4（重複をまとめる）でまとめたもの: 同じ起動の構成で U2・U3 の問題の種類の説明ページを確かめていた2つのクラス（もとの `AuthProblemTypesIT`・`AccessProblemTypesIT`）を `ProblemTypePageIT` の1つの表（`#featureProblemTypesArePublished`、6つの行）にした（文脈の起動が3回から1回になった。列は auth.md・access.md に置く）。機能ごとの `XxxProblemTypesTest`・`XxxProblemTypeCatalogTest` が同じ形で持っていた確かめ（文言・一覧・登録簿に重ならずに集まる）は、ルートのパッケージの `ProblemTypeCatalogsTest` にまとめ、同じ一覧を2回登録したときの重なりの拒否（group・role・user の `duplicateIsRefused`）は、同じ分岐を通る登録簿の表の C04・C06（`ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails`）に任せて消した（各機能の PCL を参照）。`ProblemTypeRegistryTest`・`ProblemTypeDuplicateStartupIT` は変えていない（common.error.service のカバレッジは、まとめる前と後で同じ行 28/28・分岐 13/16 を確かめた）。`RequestSizeLimitRoutesTest` は、同じ書き手の役を使う `RequestSizeLimitFilterTest` の組 `Routes` にまとめた。スパンを集めるテストの部品は、業務データと navigation の写しを `testsupport/SpanCollector` の1つにした（部品のため表にしない）。流れるケースの数は変わらない（この PCL の列は消していない）。
- 段4で残した（まとめない）もの: 下の「まとめる候補」と各表の変換メモの候補は、同じ入力で別の確認事項を見るテスト（1つのメソッドにすると流れるケースの数が減る）、層が違う組、片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）、秘密・個人の値の漏れの確かめのいずれかのため、各表の変換メモに理由を書いた。

- 2巡目 段2（本体のコードの整理）: 6つの機能（user・useradmin・invitation・group・role・businessdata）の web の層にあった要求の文脈の読み取りの写しを、`common.request.web.RequestContextResolver` の1つにまとめ、送り手の情報の値 `RequestOrigin` を `user.domain` から `common.request.domain` へ移した。テストは、`user.md` の「RequestOrigin」の表をそのまま「RequestOrigin」の表へ移し、`user.md` の「MeRequestContextResolver」と `useradmin.md` の「UserAdminRequestContextResolver」の2枚の表（同じ IN・OU の組の 8 列ずつ）を「RequestContextResolver」の表の 8 列にまとめた（両方の確かめを全部残した）。
- 2巡目 段3（重なったテストを消す・まとめる）: 消した `TracingAndLoggingIT#newTraceWithoutHeader`（`#sameTraceIdWithinRequestOnly` に含まれる）・`ProblemTypePageIT#cspPresent`（config.md の `ExposureIT.SecurityHeaders` に含まれる）・`HistogramBucketsIT#httpServerRequestsBuckets`（`#noDefaultHistogram` に含まれる）。含む側に無かった確かめは足してから消した（各表の変換メモ）。対象DB と内部DB の PostgreSQL のテストの拡張の確かめ（もとの `ContainerRuntimeCheckTest`・`InternalDbPostgresRuntimeCheckTest`）は、包む型を引数にした `common/testsupport/ContainerRuntimeRequirementTest` にまとめ、表を targetdb.md・internaldb.md からここへ移した（表 35）。

- 3巡目 層の重なり（同じ入力と結果を結合テストが確かめる単体テストを消す）: 次の 20 列を消した（各表の変換メモ）。
  - `GlobalExceptionHandlerTest` の 4xx の5つのメソッド（10 列。`ErrorResponseIT` の種類ごとの列に含まれる）と、5xx の `#unexpectedException`・`#serverErrorLogging`（`ErrorResponseIT#unexpectedException` に含まれる）・`#lockFailureLoggedWithoutCause`（auth.md の `LoginApiIT.LockTimeout#traceLevel` に含まれる）。
  - `ProblemTypeRegistryTest#collectsFromEveryCatalog`・`#findsByCodeAndSlug`・`#duplicateCodeFails`・`#duplicateSlugFails`（`ProblemTypePageIT` と `ProblemTypeDuplicateStartupIT` に含まれる）。
  - `RequestOriginTest#userAgentIsCut`（2 列。`InvitationAuditIT`・`PasswordChangedAuditIT` の 513 文字の User-Agent に含まれる）と `BusinessExceptionPropertiesTest#noExtraProperties`（`InvitationAdminApiIT#conflicts` に含まれる）。
  - 調べの報告で消す区分だったが、挙がった結合テストが同じ入力か結果を確かめていないため残したもの: `GlobalExceptionHandlerTest` の一意の違反の連なり（3件）・`#otherServerErrorsKeepTheCause`・`#otherSqlErrorKeepsTheCause`、`ProblemTypeRegistryTest#unknownReturnsEmpty`・`#emptyCatalogs`・`#u1ProblemTypesAreBilingual`、`RequestOriginTest#optionalValues`・`#sourceIpIsRequired`、`BusinessExceptionPropertiesTest#extraPropertiesAreAdded`、`DefaultErrorResponseWriterTest#writesStatusAndContentType`・`#bodyMatchesFactory`・`#writesUtf8`（挙がった `ErrorResponseIT`・`ProblemTypePageIT` はこの部品を通らない）。

## 表

### ProblemType・LocalizedText・BusinessException（問題の種類の定義）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ProblemType の生成 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ LocalizedText の生成 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ BusinessException の生成 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[code]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 大文字・数字・下線だけで、先頭が英字 | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 小文字を含む |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 先頭が数字 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 空 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 先頭が下線 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ null |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 任意の正しい code（ランダムな入力） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[状態コード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 399（下限の外） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 600（上限の外） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 400 と 599（境界） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 範囲の中 | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-4 | **[文言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 日英の両方がある | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.2 | └ 日本語が空 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 英語が空白だけ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.4 | └ 日本語が null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.5 | └ title が null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.6 | └ description が null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-5 | **[業務例外の引数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 種類と表示してよい説明 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-5.2 | └ 種類だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[生成の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ slug が code から作られる（小文字とハイフン） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ resolution が null のまま | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ title を日本語と英語で引ける | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 境界の値の状態コードで生成できる |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[slug の往復]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ slug が英小文字・数字・ハイフンだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ slug から code へ戻せる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ ProblemType の slug と toSlug が一致する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[業務例外]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 種類を持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ detail が渡した説明 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ メッセージが code だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.4 | └ detail が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `ProblemTypeTest#createsWithDerivedSlug` [Unit]
- C02: `ProblemTypeTest#rejectsMalformedCode`（小文字を含む） [Unit]
- C03: `ProblemTypeTest#rejectsMalformedCode`（先頭が数字） [Unit]
- C04: `ProblemTypeTest#rejectsMalformedCode`（空） [Unit]
- C05: `ProblemTypeTest#rejectsMalformedCode`（先頭が下線） [Unit]
- C06: `ProblemTypeTest#rejectsMalformedCode`（null） [Unit]
- C07: `ProblemTypeTest#rejectsStatusOutOfRange`（399） [Unit]
- C08: `ProblemTypeTest#rejectsStatusOutOfRange`（600） [Unit]
- C09: `ProblemTypeTest#rejectsStatusOutOfRange`（400 と 599） [Unit]
- C10: `ProblemTypeTest#localizedTextRequiresBothLanguages`（日本語が空） [Unit]
- C11: `ProblemTypeTest#localizedTextRequiresBothLanguages`（英語が空白） [Unit]
- C12: `ProblemTypeTest#localizedTextRequiresBothLanguages`（日本語が null） [Unit]
- C13: `ProblemTypeTest#titleAndDescriptionAreMandatory`（title が null） [Unit]
- C14: `ProblemTypeTest#titleAndDescriptionAreMandatory`（description が null） [Unit]
- C15: `ProblemTypeTest#businessExceptionCarriesProblemType`（説明つき） [Unit]
- C16: `ProblemTypeTest#businessExceptionCarriesProblemType`（説明なし） [Unit]
- C17: `ProblemTypeTest#slugRoundTrip` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C15 と C18 は、どちらも「種類と説明を渡した業務例外の detail」を確かめる（C18 は追加の項目が空であることも見る）。同じ層のため、C18 の確かめを C15 に足して1つにまとめられる（消す候補は C18 の detail の確かめの1行だけ）。
- 消した: C18 の detail の確かめの1行（残す側は C15）。同じ生成（種類と説明）と同じ取り出し（`getDetail`）で、説明がそのまま返ることを見る。C18 は追加の項目が空であることだけを見る形になった。
- C01 の slug の確かめは C17（性質ベース）が任意の code で包む。C01 は resolution と日英の title も見るため残す価値がある。C17 は性質ベースのテストのため、消す候補にしない。
- （2巡目 段2）本体の `ProblemType#toCode`（slug から code に戻す）は本体のどこからも使われていなかったため消した。C17 の OU-2.2（slug から code へ戻せる）は、テストの中で同じ逆の写し（大文字にしてハイフンを下線にする）をして確かめる形にした（確かめる中身は変えていない。`toSlug` の写しが元に戻せる＝ code ごとに slug が重ならないことの確かめ）。
- LocalizedText で英語が null の場合と、日本語が空白だけの場合はテストが無い。
- 消した（3巡目 層の重なり）: C18（`BusinessExceptionPropertiesTest#noExtraProperties`）と、それだけが ◯ を持っていた行 IN-5.3（追加の項目を渡さない）・OU-3.5（追加の項目が空）は、`InvitationAdminApiIT#conflicts`（招待の表。登録済みのメールアドレスの 409 は追加の項目なしの業務例外で、応答に `invitationId` が載らない）に含まれる。単体は種類と説明を渡す作り方、IT は種類だけを渡す作り方だが、どちらも追加の項目を渡さない入力で、応答に追加の項目が載らない。


### ProblemTypeRegistry・ProblemTypeCatalog（問題の種類の登録簿）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C05 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録簿を直接作る | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ アプリ全体を起動する（部品のカタログを足す） |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[カタログ]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 共通のカタログだけ | ◯ |  | ◯ |  |  | ◯ |
| IN | IN-2.3 | └ 共通のカタログと、共通の code（NOT_FOUND）を別の状態コードで持つカタログ |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 2つのカタログが同じ code（したがって同じ slug）を持つ |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ カタログが無い |  | ◯ |  |  |  |  |
| IN | IN-3 | **[引く値]** |  |  |  |  |  |  |
| IN | IN-3.2 | └ 定義の無い code と slug | ◯ | ◯ |  |  |  |  |
| OU | OU-1 | **[一覧]** |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一覧が空 |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 共通の種類が決まった8つの code |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 共通の種類のすべてが日英の title・description・resolution を持つ |  |  | ◯ |  |  |  |
| OU | OU-2 | **[引く]** |  |  |  |  |  |  |
| OU | OU-2.2 | └ 空が返る | ◯ | ◯ |  |  |  |  |
| OU | OU-3 | **[重複]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ IllegalStateException で、重なった code を名指しする |  |  |  | ◯ | ◯ |  |
| OU | OU-3.2 | └ 重なった slug も名指しする |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ 起動が失敗する（根の原因が IllegalStateException） |  |  |  | ◯ | ◯ |  |
| OU | OU-3.4 | └ 起動が成功する |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C03: `ProblemTypeRegistryTest#unknownReturnsEmpty` [Unit]
- C05: `ProblemTypeRegistryTest#emptyCatalogs` [Unit]
- C07: `ProblemTypeRegistryTest#u1ProblemTypesAreBilingual` [Unit]
- C08: `ProblemTypeDuplicateStartupIT#duplicateCodeStopsStartup` [IT]
- C09: `ProblemTypeDuplicateStartupIT#duplicateSlugStopsStartup` [IT]
- C10: `ProblemTypeDuplicateStartupIT#startsWithoutDuplicates` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04 と C08、C06 と C09 は同じ入力（重なる code）と同じ結果（IllegalStateException と名指し）を持つ。IT は、Spring がすべての `ProblemTypeCatalog` の部品を集めて登録簿を作り、重複で起動を止める配線を確かめるため、価値がある。ただし、IT の側は「起動が止まる」だけを確かめ、名指しの文言の確かめは単体に任せてまとめられる（まとめる候補）。 段4の理由: 層が違い（単体と、Spring の配線・実際のログや応答を見る IT）、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 common.error.service は分岐の余裕が小さく（あと1つ）、ここの確かめは減らさない。
- C08 の名指しは `NOT_FOUND` を含むことだけを見て、`code=[...]` の形は見ていない。
- C10 は、ほかのアプリを起動する IT が成功していれば同じことを確かめている（ほかの IT と重なる。消す候補。ただし重複の検査が誤って働かないことを明示する役はある）。
- 残した: C10。common.error.service の分岐の余裕が小さく（あと1つ）、問題の種類の重なりは段4で扱うため、段3では消さない。段4でも残した（段4の依頼で、この表の確かめは減らさないとされたため）。
- 段4で、group・role・user の `XxxProblemTypeCatalogTest#duplicateIsRefused`（同じ一覧を2回登録すると IllegalStateException で code を名指しする）を消した（残す側は C04・C06）。どれも同じ `putIfAbsent` の分岐で code と slug の両方が重なる入力で、C04・C06 も code と slug の両方が重なる入力で同じ分岐を通り、例外の型と名指しを確かめる。機能の一覧どうしが重ならないことは、ルートのパッケージの `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（アプリの起動時と同じすべての一覧を集めた登録簿を作る。列は各機能の PCL に置く）が受け持つ。
- C07 は `ProblemTypePageIT#everyU1TypeHasPage`（説明ページの表の C19）と対象の一覧が同じ。単体は文言の有無、IT はページの応答を見るため、重なりは一覧の部分だけ。
- 消した（3巡目 層の重なり）: C04（`ProblemTypeRegistryTest#duplicateCodeFails`）は C08 に、C06（`#duplicateSlugFails`）は C09 に含まれる（同じ重なる code の入力で、IllegalStateException と code・slug の名指し）。C08 は名指しの `code=[...]` の形までは見ない。上の段4の行の「残す側は C04・C06」の確かめは、C08・C09 が受け持つ。
- 消した（3巡目 層の重なり）: C01（`#collectsFromEveryCatalog`）・C02（`#findsByCodeAndSlug`）と、それだけが ◯ を持っていた行 IN-2.2（共通のカタログとほかのカタログ）・IN-3.1（定義のある code と slug）・OU-1.1（件数と足したものが最後）・OU-2.1（code と slug で同じ種類を引ける）は、`ProblemTypePageIT#featureProblemTypesArePublished`・`#jsonInJapaneseByDefault`（説明ページの表。ほかの機能のカタログの種類と共通の種類を slug で引いて同じ code・状態コードを返す）と C10（アプリ全体の起動。`RequestContextResolver` などが起動のときに code で種類を引き、無ければ起動が止まる）に含まれる。一覧の並び（足したものが最後）は IT に無いが、`ProblemTypeRegistry#all` を使う本体のコードは無い（並びを使うのはテストだけ）。
- 残した（3巡目 層の重なり）: C03（定義の無い code で空が返る。IT は定義の無い slug の 404 だけを見る）・C05（カタログが無い入力は IT が与えない）・C07（共通の種類が決まった8つだけで、resolution を持つこと。IT は8つのページが 200 になることだけを見る）。調べの報告では消す区分だったが、単体だけが確かめる入力と結果があるため消さなかった。


### ErrorResponseFactory（Problem Details の組み立て）


### ErrorResponseFactory（Problem Details の組み立て）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[種類]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ NOT_FOUND | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ INTERNAL_ERROR |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ VALIDATION_FAILED |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ PAYLOAD_TOO_LARGE |  |  |  |  |  | ◯ |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ Accept-Language なし | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ Accept-Language が英語 |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 道が URI として正しくない（空白・縦棒を含む） |  |  |  |  | ◯ |  |
| IN | IN-3 | **[呼ぶ側の説明（detail）]** |  |  |  |  |  |  |
| IN | IN-3.1 | └ null | ◯ | ◯ |  | ◯ | ◯ |  |
| IN | IN-3.2 | └ 表示してよい説明 |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ 空白だけ |  |  |  |  |  | ◯ |
| IN | IN-4 | **[トレース]** |  |  |  |  |  |  |
| IN | IN-4.1 | └ 動いているスパンがある | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-4.2 | └ 動いているスパンが無い |  |  |  | ◯ |  |  |
| OU | OU-1 | **[項目]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ type が要求のスキーム・ホスト・番号から作った説明ページの URL | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ title が日本語の文言 | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ title が英語の文言 |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ status が種類の状態コード | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ detail が種類の日本語の説明 | ◯ |  |  |  |  | ◯ |
| OU | OU-1.6 | └ detail が種類の英語の説明 |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ detail が渡した説明 |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ instance が要求の道 | ◯ |  |  |  |  |  |
| OU | OU-1.9 | └ instance が無い |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ code を持つ | ◯ |  |  | ◯ |  |  |
| OU | OU-1.11 | └ traceId を持つ | ◯ |  |  |  |  |  |
| OU | OU-1.12 | └ traceId を持たない（失敗しない） |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `ErrorResponseFactoryTest#fillsAllFields` [Unit]
- C02: `ErrorResponseFactoryTest#followsDisplayLanguage` [Unit]
- C03: `ErrorResponseFactoryTest#usesGivenDetail` [Unit]
- C04: `ErrorResponseFactoryTest#noTraceIdWithoutSpan` [Unit]
- C05: `ErrorResponseFactoryTest#invalidInstanceOmitted` [Unit]
- C06: `ErrorResponseFactoryTest#blankDetailFallsBack` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（どの列も IN か OU が違う）。項目の全体は `DefaultErrorResponseWriterTest#bodyMatchesFactory`（別の表）でも確かめるが、そちらは書き出しの部品を対象にしている。


### DefaultErrorResponseWriter（フィルターの中からのエラー応答の書き出し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[変換器（HttpMessageConverter）の並び]** |  |  |  |  |  |
| IN | IN-1.1 | └ JSON の変換器だけ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ 文字列の変換器、JSON の変換器の順 |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 文字列の変換器だけ |  |  |  |  | ◯ |
| IN | IN-2 | **[種類]** |  |  |  |  |  |
| IN | IN-2.1 | └ PAYLOAD_TOO_LARGE（POST の要求） | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |
| OU | OU-1.1 | └ 状態コード 413 | ◯ |  |  |  |  |
| OU | OU-1.2 | └ Content-Type が problem+json | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 本文の type・title・status・instance・code・traceId・detail が組み立ての部品と同じ |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 日本語が UTF-8 で書かれる |  |  | ◯ |  |  |
| OU | OU-1.5 | └ 書ける最初の変換器が使われ、本文に code が入る |  |  |  | ◯ |  |
| OU | OU-1.6 | └ IllegalStateException |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DefaultErrorResponseWriterTest#writesStatusAndContentType` [Unit]
- C02: `DefaultErrorResponseWriterTest#bodyMatchesFactory` [Unit]
- C03: `DefaultErrorResponseWriterTest#writesUtf8` [Unit]
- C04: `DefaultErrorResponseWriterTest#skipsIncompatibleConverters` [Unit]
- C05: `DefaultErrorResponseWriterTest#failsWithoutConverter` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C02・C03 は同じ入力で、OU だけが違う。同じ層のため、1つのテストにまとめられる（まとめる候補）。C03 の日本語の文言は C02 の title の確かめ（日本語の文言の一致）にも含まれ、C03 は C02 に包まれる（C03 は消す候補。ただし C02 は Map に読み直した後の比べのため、生のバイトが UTF-8 であることは C03 だけが見る点に注意）。
- 残した: C03。生のバイトが UTF-8 であること（OU）は C02 に無いため、C02 は C03 を含まない。
- 段4の理由（C01・C02・C03）: 同じ入力で別の確認事項を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減る（データだけが違う同じ形のテストでもない）。片方の確かめを外して他方に寄せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 起動したアプリでの書き出しは `RequestSizeLimitFilterTest`・`ExposureIT.SecurityHeaders`（段4で、もとの `SecurityHeadersIT` を組にまとめた）などの別の表が受け持つ。
- 残した（3巡目 層の重なり）: C01〜C03。調べの報告では消す区分（同じことを確かめる側は `ErrorResponseIT`・`ProblemTypePageIT`）だったが、どちらもこの部品（フィルターの中の書き出し）を通らない（`GlobalExceptionHandler` と説明ページの controller の応答）。この部品を通る IT（`ExposureIT.RequestBodyLimit#payloadTooLarge`・`RoleTransferLimitsApiIT` の上限を超えた本文の 413 と problem+json、`AdminAccessIT#theDeniedBodyHasTheCommonShape` の 403 の本文の形）は別の表にあり、日本語が UTF-8 で書かれること（C03）を見る IT は無いため、消さなかった。


### ProblemBaseUrlResolver（説明ページの URL の基点）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 部品を直接呼ぶ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 起動したアプリの存在しない API への要求（type の値） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[設定の基点の URL]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 設定あり | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 設定あり（前後の空白と末尾の斜線つき） |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 設定なし（null） |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.4 | └ 設定が空 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[転送のヘッダーを信頼する設定]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 信頼しない（既定） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ 信頼する |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-4 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ http・localhost・8080 | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.2 | └ スキームが大文字の HTTPS・既定でない番号 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ http・80 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ https・443 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.5 | └ http・443 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.6 | └ ホストが IPv6 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.7 | └ X-Forwarded-Host・X-Forwarded-Proto・Forwarded のヘッダーつき |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |
| IN | IN-4.8 | └ Host ヘッダーを指定 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.9 | └ 標準の Forwarded と X-Forwarded-Host・X-Forwarded-Proto の両方つき |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[基点]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 設定の URL | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 前後の空白と末尾の斜線を除いた設定の URL |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 要求のスキーム・ホスト・番号から作る |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-1.4 | └ スキームを小文字にする |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 既定の番号（http の 80・https の 443）を省く |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ 既定でない組（http の 443）は番号を残す |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ IPv6 を角括弧で囲む |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 転送のヘッダーを無視する |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-1.9 | └ 転送のヘッダーのスキームとホストを使う |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1.10 | └ 標準の Forwarded は使わない（X-Forwarded-* の系統だけを読む） |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ProblemBaseUrlResolverTest#configuredBaseUrlWins` [Unit]
- C02: `ProblemBaseUrlResolverTest#trailingSlashRemoved` [Unit]
- C03: `ProblemBaseUrlResolverTest#builtFromRequest`（設定が null） [Unit]
- C04: `ProblemBaseUrlResolverTest#builtFromRequest`（設定が空） [Unit]
- C05: `ProblemBaseUrlResolverTest#defaultPortsOmitted`（http・80） [Unit]
- C06: `ProblemBaseUrlResolverTest#defaultPortsOmitted`（https・443） [Unit]
- C07: `ProblemBaseUrlResolverTest#defaultPortsOmitted`（http・443） [Unit]
- C08: `ProblemBaseUrlResolverTest#forwardedHeadersIgnored` [Unit]
- C09: `ProblemBaseUrlResolverTest#ipv6Host` [Unit]
- C10: `ErrorResponseIT#typeFollowsHostAndIgnoresForwardedHeaders` [IT]
- C12: `ErrorResponseIT.TrustedForwardedHeaders#forwardedHeadersUsed` [IT]
- C13: `ErrorResponseIT.TrustedForwardedHeaders#standardForwardedHeaderIgnored` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08 と C10（転送のヘッダーを無視する）、C01 と C11（設定の URL が勝つ）は同じ IN・OU の組。IT は、Spring の `ForwardedHeaderFilter` を既定で置かないこと・設定の値の結び付けを確かめるため価値がある。単体の C01・C08 と IT の C10・C11 は、どちらかに寄せてまとめられる（まとめる候補）。C12 は IT にしか無い（フィルターを置く設定の確かめ）。C13 は 2026-12-15 に足した（Spring Framework 7.1 で ForwardedHeaderFilter の既定のコンストラクタが削除予定になり、X-Forwarded-* の系統だけを読む形にしたときの確かめ。両方を読む形では Forwarded が先に使われて落ちる）。段4でも残した（まとめない）: 層が違い（単体と、Spring の配線・実際のログや応答を見る IT）、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した（2巡目 段1）: C11（`ErrorResponseIT.ConfiguredBaseUrl#configuredBaseUrlWins`。設定の URL が勝つことを、文脈を1つ別に起動して確かめていた）は C01（`ProblemBaseUrlResolverTest#configuredBaseUrlWins`）と C02 に含まれる。判定は `ProblemBaseUrlResolver` のコンストラクター（設定の値を受け取る）と `#resolve`（設定があればそれを返す）だけで、部品は `MastersmithWebProperties` を受け取って作られる（ほかの作り方は無い）。`mastersmith.web.base-url` の結び付けは、同じ設定から招待の URL を組み立てる招待の結合テストも通る。
- 既定の番号の判定（C05〜C07）と IPv6（C09）は単体にしか無い。


### 例外のエラー応答への変換（GlobalExceptionHandler、4xx）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ Spring を起動しない MockMvc（変換の部品だけ） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 実際の番号で起動したアプリ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[要求・例外]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 本文の検証の失敗（空の名前） |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 必須の要求の値が無い |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.3 | └ 要求の値の型が違う（数の値に文字） |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 業務例外（409、表示してよい説明つき） |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 業務例外（422、追加の項目つき。追加の項目で code・status・traceId の上書きを試みる） | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 業務例外（503、追加の項目なし） |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 受け付けないメソッド（DELETE） |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 受け付けない Content-Type（text/plain） |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.9 | └ 壊れた JSON |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.10 | └ 返せない Accept |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.12 | └ 存在しない API の道 |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[応答の状態と code]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 400 VALIDATION_FAILED |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 409 で業務の code |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 405 METHOD_NOT_ALLOWED と Allow ヘッダー |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 415 UNSUPPORTED_MEDIA_TYPE |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.5 | └ 400 MALFORMED_REQUEST |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ 406 NOT_ACCEPTABLE |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 404 NOT_FOUND |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 422 で業務の code（追加の項目で上書きされない） | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 503 |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ Content-Type が problem+json で、本文の status が状態コードと同じ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[本文の項目]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ detail が表示してよい説明 |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ type が説明ページの URL |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ instance が要求の道 |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ traceId が 32 桁の16進 |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.5 | └ 追加の項目（件数・誤りの一覧）が足される | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 追加の項目で渡した偽の traceId が載らない | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[変換のログ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ WARN で1回、スタックトレースなし |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-3.2 | └ キーと値に code（IT は status も） |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C11: `BusinessExceptionPropertiesTest#extraPropertiesAreAdded` [Unit]
- C12: `BusinessExceptionPropertiesTest#expectedServerStatusIsWarn` [Unit]
- C13: `ErrorResponseIT#unknownApi` [IT]
- C14: `ErrorResponseIT#validationFailure`（空の名前） [IT]
- C15: `ErrorResponseIT#validationFailure`（型が違う） [IT]
- C16: `ErrorResponseIT#businessException` [IT]
- C17: `ErrorResponseIT#frameworkClientErrors`（405） [IT]
- C18: `ErrorResponseIT#frameworkClientErrors`（406） [IT]
- C19: `ErrorResponseIT#frameworkClientErrors`（415） [IT]
- C20: `ErrorResponseIT#frameworkClientErrors`（壊れた JSON。ログの確かめもこの要求で行う） [IT]
- C21: `ErrorResponseIT#missingParameter` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 単体と IT で同じ IN・OU の組が7組ある。C01↔C14、C02↔C21、C03↔C15、C05↔C17、C06↔C19、C07↔C20、C08↔C18。IT は実際の Tomcat と Spring MVC の配線・実際のトレースIDを確かめるが、それは C13 と C16 の2本でも確かめられる。4xx の種類ごとの写しは単体だけに寄せ、IT は代表（C13・C16・C20）に絞れる（IT の側の C14・C15・C17・C18・C19・C21 が消す候補）。
- 残した: C14・C15・C17・C18・C19・C21。単体（C01〜C08）は Spring を起動しない MockMvc（`standaloneSetup`）で、Spring Boot の設定（メッセージの変換の部品・内容の取り決め）・セキュリティのフィルター・実際の Tomcat を通らない。IT は種類ごとに、起動したアプリが同じ例外を出して同じ code の応答になることを確かめるため、結合の側にしかない価値がある（段3の決まりで両方残す）。
- C04 と C10 は同じ入力（409 の業務例外）で、応答とログを別のテストで見る。C16 は1本で両方を見る。単体の C04・C10 は1つにまとめられる（まとめる候補）。段4でも残した（まとめない）: 同じ入力で別の確認事項を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減る（データだけが違う同じ形のテストでもない）。片方の確かめを外して他方に寄せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C12 の 503 の業務例外の WARN は、C10 の 409 の WARN と同じ分岐（業務例外は状態コードにかかわらず WARN）の別の値。境界（5xx でも WARN）を示すため残す価値がある。
- 消した（3巡目 層の重なり）: C01〜C10（`GlobalExceptionHandlerTest` の5つのメソッド・10件）は、C14（C01）・C21（C02）・C15（C03）・C16（C04・C10）・C17（C05）・C19（C06）・C20（C07）・C18（C08）・C13（C09）に含まれる（上の重複候補の7組と、409 の業務例外の応答とログ、404）。C09 は資源が無い例外を投げる窓口、C13 は存在しない API の道（本体の設定 `add-mappings: false` で、道の無い要求の例外になる）と、例外の型は違うが、`GlobalExceptionHandler` の同じ変換（`NoResourceFoundException` と `NoHandlerFoundException` を受ける1つのメソッド）で 404 NOT_FOUND になる。それだけが ◯ を持っていた行 IN-2.11（資源が無い例外）を外した。C10 の WARN の鍵は C16 が code と status の両方で見る。
- 残した（3巡目 層の重なり）: C11（`BusinessExceptionPropertiesTest#extraPropertiesAreAdded`）。調べの報告では消す区分（同じことを確かめる側は `InvitationAdminApiIT#conflicts`）だったが、IT は追加の項目が足されることだけを見て、追加の項目で code・status・traceId を上書きしようとしても載らないこと（OU-1.8・OU-2.6。`ErrorResponseFactory` の予約の名前の除外）を確かめる IT もほかの単体テストも無いため、消さなかった。


### 例外のエラー応答への変換（GlobalExceptionHandler、5xx とログ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ Spring を起動しない MockMvc | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 実際の番号で起動したアプリ |  |  |  |  |  | ◯ |
| IN | IN-2 | **[例外]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 想定外の例外（メッセージに秘密に見立てた値） |  |  |  | ◯ |  | ◯ |
| IN | IN-2.3 | └ **一意の違反の連なり** |  |  |  |  |  |  |
| IN | IN-2.3.1 | 　└ DataIntegrityViolationException の中の ConstraintViolationException | ◯ |  |  |  |  |  |
| IN | IN-2.3.2 | 　└ IllegalStateException の中の ConstraintViolationException |  | ◯ |  |  |  |  |
| IN | IN-2.3.3 | 　└ IllegalStateException の中の SQLState 23505 の SQLException |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 一意の違反ではない SQL の誤り（SQLState 42000） |  |  |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 500 INTERNAL_ERROR（problem+json） | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-1.2 | └ 本文に例外のメッセージとクラスの名前を含まない |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 本文に行の値を含まない | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ 本文に制約の名前（UK_）を含まない | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ 本文にスタックトレースを含まない |  |  |  |  |  | ◯ |
| OU | OU-1.6 | └ traceId が 32 桁の16進 |  |  |  |  |  | ◯ |
| OU | OU-2 | **[変換のログ]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ ERROR で1回 | ◯ | ◯ | ◯ |  |  | ◯ |
| OU | OU-2.2 | └ 例外（スタックトレース）を持つ |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2.4 | └ 例外を持たない | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.5 | └ 文に行の値と制約の名前を含まない | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.6 | └ キーと値が code・status・exceptionClass（元の例外のクラス）の3つ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.7 | └ キーが code・status の2つだけ |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C04: `GlobalExceptionHandlerTest#uniqueViolationLoggedWithoutCause`（Spring の例外） [Unit]
- C05: `GlobalExceptionHandlerTest#uniqueViolationLoggedWithoutCause`（Hibernate の例外を包む） [Unit]
- C06: `GlobalExceptionHandlerTest#uniqueViolationLoggedWithoutCause`（SQLState だけ） [Unit]
- C07: `GlobalExceptionHandlerTest#otherServerErrorsKeepTheCause` [Unit]
- C08: `GlobalExceptionHandlerTest#otherSqlErrorKeepsTheCause` [Unit]
- C09: `ErrorResponseIT#unexpectedException` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02・C07 は同じ入力（想定外の例外）を3つのテストで見ており、OU は重ならないが同じ層のため1つにまとめられる（まとめる候補）。C09 は C01＋C02 の組を IT で確かめる（JSON のログの1行・実際のトレースID）。応答の秘密の非表示は秘密の漏れの確かめのため、単体と IT の両方を残してよい（まとめる候補）。段4でも残した（まとめない）: C01・C02・C07 は同じ入力で別の確認事項を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減る（データだけが違う同じ形のテストでもない）。片方の確かめを外して他方に寄せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。C09 は層が違い、秘密の漏れの確かめでもある。
- C03〜C06 は行の値をログ・応答に出さない決まり（`project.md` の Code Style）の確かめのため、消す候補にしない。
- 消した（3巡目 層の重なり）: C01（`GlobalExceptionHandlerTest#unexpectedException`）・C02（`#serverErrorLogging`）は、C09（`ErrorResponseIT#unexpectedException`。同じ想定外の例外で 500 INTERNAL_ERROR、本文に例外の文言とクラスの名前が無く、変換のログが ERROR で1回、例外を持つ）に含まれる。C02 だけが ◯ を持っていた行 OU-2.3（ログの例外のクラスが元の例外）は C09 が見ないため、確かめが無くなった（C09 は例外を持つことだけを見る）。
- 消した（3巡目 層の重なり）: C03（`#lockFailureLoggedWithoutCause`）と、それだけが ◯ を持っていた行 IN-2.2（排他の取得の失敗の連なり）は、`LoginApiIT.LockTimeout#traceLevel`（auth.md のログインの API の表。トークンの更新の書き込みの排他の上限切れが 500 INTERNAL_ERROR になり、`GlobalExceptionHandler` の ERROR が要求ごとに1件で、`exceptionClass` の鍵を持ち、例外を持たず、行の値が応答とログに出ない）に含まれる。IT は鍵の並び（code・status・exceptionClass の3つだけ）と `exceptionClass` の値までは見ない。
- 残した（3巡目 層の重なり）: C04〜C06（`#uniqueViolationLoggedWithoutCause`）・C07（`#otherServerErrorsKeepTheCause`）・C08（`#otherSqlErrorKeepsTheCause`）。調べの報告では消す区分（同じことを確かめる側は `ErrorResponseIT`・`GroupNameConflictIT`）だったが、`GroupNameConflictIT` の一意の違反は業務の 409（GROUP_NAME_DUPLICATE）になり、この変換の 500 の道を通らない。一意の違反でない SQL の誤りを起こす IT も無い。C07 の「ログに `exceptionClass` の鍵が無い」（OU-2.7）は C09 が見ない。どれも単体だけが確かめる入力か結果があるため、消さなかった。


### ErrorPathController（/error への転送のエラー応答）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる口]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ toProblemType（状態コードの写し） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ error（GET の転送） |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |
| IN | IN-1.3 | └ errorForUpdate（更新の方法の転送） |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 起動したアプリで、認証のフィルターの中で起きた例外 |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[状態コード・原因]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 400 | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 404 |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 405 |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 406 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 413 |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 415 |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 502（写しに無い） |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.8 | └ 418（写しに無い） |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ 500 と、メッセージに秘密に見立てた値を持つ例外 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.10 | └ 状態コードの属性が無い |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.11 | └ 接続のプールが尽きて、利用者の読み込みが例外になる（Bearer つきの要求1本） |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[種類]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ MALFORMED_REQUEST | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ NOT_FOUND |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ METHOD_NOT_ALLOWED |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ NOT_ACCEPTABLE |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ PAYLOAD_TOO_LARGE |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ UNSUPPORTED_MEDIA_TYPE |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ INTERNAL_ERROR |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-2 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 状態コード 404 |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 状態コード 413 |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.3 | └ 状態コード 500 |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| OU | OU-2.4 | └ 本文に例外のメッセージ・クラス・スタックトレース・メールアドレスを含まない |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-2.5 | └ problem+json で traceId が 32 桁の16進 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ application.yaml で Tomcat の dispatcherServlet のロガーが OFF |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ ErrorPathController の ERROR がちょうど1行（文・code・応答と同じ traceId・例外つき） |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.3 | └ Tomcat のロガーの ERROR が0行 |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ErrorPathControllerTest#mapsKnownStatuses`（400） [Unit]
- C03: `ErrorPathControllerTest#mapsKnownStatuses`（405） [Unit]
- C04: `ErrorPathControllerTest#mapsKnownStatuses`（406） [Unit]
- C06: `ErrorPathControllerTest#mapsKnownStatuses`（415） [Unit]
- C07: `ErrorPathControllerTest#unmappedStatuses`（502） [Unit]
- C08: `ErrorPathControllerTest#unmappedStatuses`（418） [Unit]
- C09: `ErrorPathControllerTest#notFoundResponse` [Unit]
- C10: `ErrorPathControllerTest#exceptionResponse` [Unit]
- C11: `ErrorPathControllerTest#updateMethods` [Unit]
- C12: `ErrorPathControllerTest#missingStatus` [Unit]
- C13: `FilterExceptionErrorLogIT#filterExceptionIsLoggedOnce` [IT] — 接続を持ったまま要求を送る一連の流れのため1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02（404 の写し）（残す側は C09）と C05（413 の写し）（残す側は C11）。`mapsKnownStatuses` の2行だけを消した。C09・C11 は同じ `toProblemType` の同じ分岐（404・413）を応答の組み立てを通して通り、状態コードと code の項目まで見る。
- C10 と C13 はどちらも 500 の本文に内部の情報を出さないことを見るが、C13 はフィルターの外へ出た例外の経路とログの数を確かめるため、別の価値がある。


### 問題の種類の説明ページ（ProblemTypeHtmlRenderer・GET /api/problems/{slug}）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 描画の部品の単体 | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 部品の公開のメソッドの形（反映で調べる） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 起動したアプリへの要求（ログインなし） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[定義]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ HTML の特別な文字を含む定義 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 共通の定義（U1） |  |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |
| IN | IN-2.3 | └ すべきこと（resolution）の無い定義 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 定義の無い slug |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ slug に script の文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 日本語（既定） | ◯ |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 英語 |  | ◯ |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 対応しない言語（fr） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 日本語と英語の両方 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[Accept]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 指定なし |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-4.2 | └ ブラウザの値（HTML を優先） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-4.3 | └ */* |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.4 | └ JSON を先、HTML を後 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-5 | **[要求の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 問い合わせの文字に script |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[HTML の中身]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 特別な文字がエスケープされる | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ lang の属性と見出しの文言が言語に従う |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ style・script を含まない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ すべきことの項目が無い |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 要求の値（問い合わせ・slug）が埋め込まれない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2 | **[部品の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 公開のメソッドが1つで、引数が定義と言語だけ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 200 |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ Content-Type が application/json |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3.3 | └ Content-Type が text/html の UTF-8 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.4 | └ Content-Language が ja |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ JSON の code・status・title・language が定義どおり（日本語） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ JSON の title と language が英語 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ JSON の title が日本語に戻る |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ 404 NOT_FOUND で、type が not-found のページ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `ProblemTypeHtmlRendererTest#escapesSpecialCharacters`（日本語） [Unit]
- C02: `ProblemTypeHtmlRendererTest#escapesSpecialCharacters`（英語） [Unit]
- C03: `ProblemTypeHtmlRendererTest#followsLanguage`（日本語） [Unit]
- C04: `ProblemTypeHtmlRendererTest#followsLanguage`（英語） [Unit]
- C05: `ProblemTypeHtmlRendererTest#acceptsOnlyDefinitionAndLanguage` [Unit]
- C06: `ProblemTypeHtmlRendererTest#noInlineStyleOrScript` [Unit]
- C07: `ProblemTypeHtmlRendererTest#withoutResolution` [Unit]
- C08: `ProblemTypePageIT#jsonInJapaneseByDefault` [IT]
- C09: `ProblemTypePageIT#languageSelection`（英語） [IT]
- C10: `ProblemTypePageIT#languageSelection`（fr） [IT]
- C11: `ProblemTypePageIT#htmlWhenPreferred` [IT]
- C12: `ProblemTypePageIT#jsonWhenNotPreferringHtml`（*/*） [IT]
- C13: `ProblemTypePageIT#jsonWhenNotPreferringHtml`（JSON を先） [IT]
- C14: `ProblemTypePageIT#undefinedSlug` [IT]
- C15: `ProblemTypePageIT#requestValuesNotEmbedded`（問い合わせの文字） [IT]
- C16: `ProblemTypePageIT#requestValuesNotEmbedded`（slug） [IT]
- C19: `ProblemTypePageIT#everyU1TypeHasPage` [IT] — 8つの slug と2つの言語の繰り返しを1列にした
- （列を置かない）`ProblemTypePageIT#featureProblemTypesArePublished`（6つの行）は、段4でもとの `AuthProblemTypesIT`・`AccessProblemTypesIT` をまとめた表で、列は auth.md・access.md の問題の種類の表（それぞれ C06〜C09・C08〜C09）に置く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04 と C11 は、英語の HTML の lang の属性と見出しを見る（単体と IT）。IT は Accept の振り分けと Content-Type も見るため価値がある。C04 の lang の確かめは C11 に包まれる（まとめる候補）。 段4の理由: 層が違い（単体と、Spring の配線・実際のログや応答を見る IT）、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C08 の 200 は C19 にも含まれる（C19 が `validation-failed` の日本語を含む）。C08 は Content-Type・Content-Language・項目まで見るため残す。
- C15・C16 と C05 は、要求の値を埋め込まない決まりを、IT（実際の応答）と構造（口の形）で確かめる。別の層の価値がある。
- 消した（2巡目 段3）: C17・C18（`ProblemTypePageIT#cspPresent`。HTML と JSON の説明ページの応答に CSP がある）。CSP はセキュリティの決まり（`SecurityConfig` の headers）が Accept にかかわらずすべての応答に付け、同じ説明ページ（`/api/problems/not-found`）の応答の CSP の全体（決まった値そのもの）を `ExposureIT.SecurityHeaders#headersOnEveryResponse`（config.md）が確かめる。HTML の応答（画面の入口）の CSP も同じ組が確かめる。


### 内部DB のヘルスチェック（TimeBoundedDbHealthIndicator・GET /actuator/health）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 判定の部品の単体 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 起動したアプリへのログインなしの要求 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[接続の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 接続と確かめの問い合わせが成功 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.2 | └ 接続を借りるときに失敗 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 確かめの問い合わせが失敗 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 接続を借りる待ちが時間の上限を超える |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 確かめの問い合わせが時間の上限を超える |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 前の確かめが終わらないうちに次を呼ぶ（その後に前の確かめを終わらせる） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 実行の枠が止まっていて確かめを受け付けない（2回呼ぶ） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.8 | └ 結果を待つ間に割り込まれる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ 接続を借りる待ちが止まったまま、くり返し呼ぶ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ /actuator/health |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |
| IN | IN-3.2 | └ 詳細を求める問い合わせの値（showDetails） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ 部品の名前を付けた道（/actuator/health/timeBoundedDb） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.4 | └ DB が止まっている間の画面と説明ページ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ UP で詳細なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ DOWN で詳細なし |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ DOWN |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 時間の上限の内に返る |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 接続を閉じる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 前の確かめが終わるまで新しい確かめを始めない（接続を借りるのが1回） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 前の確かめが終わった後は UP に戻り、新しい確かめを始める |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 受け付けられなかった後も次の確かめを実行の枠へ渡す（接続は借りない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.9 | └ 割り込みの印が残る |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 200 で本文が status UP だけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 本文に部品（components）や詳細（details）を含まない |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2.4 | └ 503 で本文が status DOWN だけ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.5 | └ 画面（/）と説明ページが 200 のまま |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.6 | └ くり返しても 503 を返し続ける |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `TimeBoundedDbHealthIndicatorTest#upWhenQuerySucceeds` [Unit]
- C02: `TimeBoundedDbHealthIndicatorTest#downWhenConnectionFails` [Unit]
- C03: `TimeBoundedDbHealthIndicatorTest#downWhenQueryFails` [Unit]
- C04: `TimeBoundedDbHealthIndicatorTest#downWhenBorrowingTimesOut` [Unit]
- C05: `TimeBoundedDbHealthIndicatorTest#downWhenQueryTimesOut` [Unit]
- C06: `TimeBoundedDbHealthIndicatorTest#noNewProbeWhilePreviousRuns` [Unit] — 止める・放す・もう一度呼ぶ一連の流れのため1列にした
- C07: `TimeBoundedDbHealthIndicatorTest#downWhenExecutorRejectsProbe` [Unit]
- C08: `TimeBoundedDbHealthIndicatorTest#downWhenWaitingIsInterrupted` [Unit]
- C09: `HealthEndpointIT#upWithoutDetails` [IT]
- C11: `HealthEndpointIT#detailsNotRevealed`（showDetails） [IT]
- C12: `HealthEndpointIT#detailsNotRevealed`（部品の名前の道） [IT]
- C13: `HealthEndpointIT.DatabaseStopsResponding#downWithinTimeLimit` [IT]
- C14: `HealthEndpointIT.DatabaseStopsResponding#repeatedRequestsAnswerDown` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C10（`HealthEndpointIT#noStore`）（残す側は config.md の `SecurityHeadersIT#headersOnEveryResponse`（段4の後は `ExposureIT.SecurityHeaders#headersOnEveryResponse`）のヘルスの場合）。同じ要求（ログインなしの /actuator/health）を送り、残す側は Cache-Control が no-store だけであること（`contains` より強い）を見る。
- 重複候補: C04 と C13 は、どちらも接続を借りる待ちが上限を超えて DOWN を時間内に返すことを見る。C13 は Actuator の応答の形（503・status だけ）とほかの画面が止まらないことも見るため、IT の価値がある。C14 は C06（前の確かめが終わらないうちは新しい確かめを始めず DOWN）を IT で見たもので、C06 の方が細かく確かめる（C14 は消す候補。ただし決まり（ヘルスチェックの起動確認）の IT の一部のため、まとめる候補として C13 に繰り返しの確かめを足す形がよい）。段4でも残した（まとめない）: C04 と C13、C06 と C14 は層が違い、どちらも他方に含まれない。C13 に繰り返しの確かめを足して C14 を消す形は、テストの中身を変えて片方を消す形で、共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではない。
- C01 と C09 は UP の判定を単体と IT で見る。C09 は Walking Skeleton の決まり（ヘルスチェックの起動確認テスト）のため消す候補にしない。


### AcceptLanguageResolver（表示の言語の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[Accept-Language の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ **地域つきの言語の札** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.1 | 　└ en-US | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.2 | 　└ ja-JP |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.3 | 　└ EN-gb（大文字と小文字が混ざる） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.4 | 　└ ja（地域なし） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.5 | 　└ en（地域なし） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ **品質の値（q）の並び** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.1 | 　└ ja-JP、en;q=0.8 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.2 | 　└ ja;q=0.5、en;q=0.9 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.3 | 　└ en と ja が同じ q（書いた順で en が先） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.4 | 　└ 対応しない fr が先、en;q=0.7、ja;q=0.6 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2.5 | 　└ fr;q=1.0、ja;q=0.1 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ **q=0 の言語** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3.1 | 　└ en;q=0、ja;q=0.1 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3.2 | 　└ en;q=0.000 だけ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3.3 | 　└ ja;q=0、en;q=0.2 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ **無い・形が壊れている・当たる言語が無い** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4.1 | 　└ null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4.2 | 　└ 空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4.3 | 　└ fr |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4.4 | 　└ * |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.4.5 | 　└ de-DE、fr;q=0.9 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4.6 | 　└ 区切りの文字だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4.7 | 　└ q が数でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4.8 | 　└ q が 1 を超える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4.9 | 　└ 数字だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4.10 | 　└ 下線で区切った札（en_US） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ **ランダムな入力** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5.1 | 　└ 任意の文字列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.5.2 | 　└ 英語だけで q が 0 より大きい（0.001〜1） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 英語 | ◯ |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 日本語 |  | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ 日本語か英語のどちらかで、例外を投げない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `AcceptLanguageResolverTest#regionalTags`（en-US） [Unit]
- C02: `AcceptLanguageResolverTest#regionalTags`（ja-JP） [Unit]
- C03: `AcceptLanguageResolverTest#regionalTags`（EN-gb） [Unit]
- C04: `AcceptLanguageResolverTest#regionalTags`（ja） [Unit]
- C05: `AcceptLanguageResolverTest#regionalTags`（en） [Unit]
- C06: `AcceptLanguageResolverTest#qualityOrdering`（1件目） [Unit]
- C07: `AcceptLanguageResolverTest#qualityOrdering`（2件目） [Unit]
- C08: `AcceptLanguageResolverTest#qualityOrdering`（3件目） [Unit]
- C09: `AcceptLanguageResolverTest#qualityOrdering`（4件目） [Unit]
- C10: `AcceptLanguageResolverTest#qualityOrdering`（5件目） [Unit]
- C11: `AcceptLanguageResolverTest#zeroQualityExcluded`（1件目） [Unit]
- C12: `AcceptLanguageResolverTest#zeroQualityExcluded`（2件目） [Unit]
- C13: `AcceptLanguageResolverTest#zeroQualityExcluded`（3件目） [Unit]
- C14: `AcceptLanguageResolverTest#fallsBackToJapanese`（null） [Unit]
- C15: `AcceptLanguageResolverTest#fallsBackToJapanese`（空） [Unit]
- C16: `AcceptLanguageResolverTest#fallsBackToJapanese`（fr） [Unit]
- C17: `AcceptLanguageResolverTest#fallsBackToJapanese`（*） [Unit]
- C18: `AcceptLanguageResolverTest#fallsBackToJapanese`（de-DE、fr） [Unit]
- C19: `AcceptLanguageResolverTest#fallsBackToJapanese`（区切りだけ） [Unit]
- C20: `AcceptLanguageResolverTest#fallsBackToJapanese`（q が数でない） [Unit]
- C21: `AcceptLanguageResolverTest#fallsBackToJapanese`（q が 1.5） [Unit]
- C22: `AcceptLanguageResolverTest#fallsBackToJapanese`（数字だけ） [Unit]
- C23: `AcceptLanguageResolverTest#fallsBackToJapanese`（en_US） [Unit]
- C24: `AcceptLanguageResolverTest#anyHeaderResolves` [Prop]
- C25: `AcceptLanguageResolverTest#englishOnlyResolvesToEnglish` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C03（地域つきの en）、C02 と C04（ja）はそれぞれ同じ分岐だが、大文字と小文字・地域の有無という別の条件のため重複ではない。C05（en）は C25 の q=1 の場合に包まれる（C25 は `en;q=1` を作りうる）。値の表の1行のため、消す利得は小さい。
- 言語の判定を使う応答（エラー応答・説明ページの英語）は、それぞれの表の IN の言語として現れる。


### 内部DB（組み込みの H2）の接続とスキーマの変更

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[起動・読み方]** |  |  |  |
| IN | IN-1.1 | └ application.yaml の値を読むだけ | ◯ |  |  |
| IN | IN-1.2 | └ アプリを起動する |  | ◯ | ◯ |
| IN | IN-2 | **[条件]** |  |  |  |
| IN | IN-2.1 | └ 既定の設定 | ◯ |  |  |
| IN | IN-2.2 | └ 同じ接続先で2回起動する（1回目に表を作り行を書く） |  | ◯ |  |
| IN | IN-2.5 | └ DB のパスワードを設定して起動する |  |  | ◯ |
| OU | OU-1 | **[設定]** |  |  |  |
| OU | OU-1.1 | └ 接続先がファイルの組み込みの H2（停止時の詰め直しつき）で、ネットワーク越しの接続（AUTO_SERVER・tcp）を使わない | ◯ |  |  |
| OU | OU-1.2 | └ Hibernate のスキーマの扱いが validate | ◯ | ◯ |  |
| OU | OU-1.3 | └ open-in-view が false | ◯ |  |  |
| OU | OU-1.4 | └ H2 の管理の画面が無効 | ◯ |  |  |
| OU | OU-2 | **[DB の状態]** |  |  |  |
| OU | OU-2.1 | └ 再起動の後も書いた行を読める |  | ◯ |  |
| OU | OU-2.2 | └ 起動ごとに、接続の設定の置き場に DB のファイルができる（接続の設定だけで別の H2 に向く） |  | ◯ | ◯ |
| OU | OU-2.3 | └ Flyway の基準線（版 1）が成功で入り、失敗した行が無い |  | ◯ |  |
| OU | OU-2.4 | └ EntityManagerFactory が開いている |  | ◯ |  |
| OU | OU-2.5 | └ 問い合わせができる |  |  | ◯ |
| OU | OU-3 | **[ログ]** |  |  |  |
| OU | OU-3.1 | └ 接続の開始のログまで捕まえたうえで、パスワードが出ていない |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DatabasePersistenceIT#defaultDatasourceIsEmbeddedFileDatabase` [IT] — 設定のファイルを読むだけで、アプリは起動しない
- C02: `DatabasePersistenceIT#dataSurvivesRestart` [IT] — 書く・起動し直す・読む流れを1列にした（2巡目 段1で、C03〜C05 の確かめを最初の起動に寄せた）
- C06: `DatabasePersistenceIT#passwordIsNotLogged` [IT]（2巡目 段1で、OU-2.2 を足した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた（2巡目 段1）: C03（`#connectionSettingSwitchesDatabase`）・C04（`#flywayAppliesBaseline`）・C05（`#startsWithHibernateValidation`）は、どれも起動したアプリを1回見るだけの確かめで、それぞれアプリを起動していた（C03 は2回）。C04・C05 の確かめ（Flyway の基準線と失敗の無いこと・EntityManagerFactory が開いて validate で起動すること）を C02 の最初の起動に寄せた。C03 の「接続の設定だけで別の H2 に向く」は、C02 と C06 の起動がそれぞれ設定した置き場に DB のファイルを作ることで確かめる（別の置き場の DB に1つ目の表が無いことは、別のファイルである以上 H2 の振る舞いのため、見なくした）。アプリの起動は7回から3回になる。
- 重複候補: C01 と C02 は、どちらも ddl-auto が validate であることを見る（C01 は設定のファイル、C02 は起動した環境）。C02 の価値は起動できること（エンティティとスキーマの一致）。
- C06 は秘密（内部DB の接続情報）をログに出さない決まりの確かめのため、消す候補にしない。


### TraceIdProvider（今のトレースIDの取り出し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今のスパン]** |  |  |  |  |  |
| IN | IN-1.1 | └ トレースIDを持つスパンがある | ◯ |  |  |  |  |
| IN | IN-1.2 | └ スパンが無い |  | ◯ |  |  |  |
| IN | IN-1.3 | └ トレースの仕組みが例外を投げる |  |  | ◯ |  |  |
| IN | IN-1.4 | └ トレースIDが空白 |  |  |  | ◯ |  |
| IN | IN-1.5 | └ トレースIDが null |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |
| OU | OU-1.1 | └ そのトレースIDを返す | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 空を返す（例外にしない） |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `TraceIdProviderTest#returnsCurrentTraceId` [Unit]
- C02: `TraceIdProviderTest#emptyWithoutSpan` [Unit]
- C03: `TraceIdProviderTest#emptyWhenTracerFails` [Unit]
- C04: `TraceIdProviderTest#emptyWhenBlank` [Unit]
- C05: `TraceIdProviderTest#emptyWhenNull` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。スパンが無いときに応答から traceId を省く動きは `ErrorResponseFactoryTest#noTraceIdWithoutSpan`（組み立ての表の C04）が確かめ、C02 の結果を使う側の確かめにあたる（別の対象のため重複にしない）。


### UrlQueryStrippingObservationFilter（観測の属性から問い合わせの部分を除く）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[観測の属性]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ URL の属性（高い基数の http.url）に問い合わせの部分 | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ URL の属性（低い基数の uri）に問い合わせの部分 |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 問い合わせの部分の無い URL（url.full） |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 問い合わせの部分だけを持つ属性（url.query） |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 属性が無い |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ URL でない属性（疑問符を含むものを含む） |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 問い合わせの部分が除かれる | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 変わらない |  |  | ◯ |  |  | ◯ |
| OU | OU-1.3 | └ 属性が消える |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 同じ文脈を返し、属性が空のまま（例外にしない） |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `UrlQueryStrippingObservationFilterTest#queryRemovedFromUrl`（http.url） [Unit]
- C02: `UrlQueryStrippingObservationFilterTest#queryRemovedFromUrl`（uri） [Unit]
- C03: `UrlQueryStrippingObservationFilterTest#urlWithoutQueryUnchanged` [Unit]
- C04: `UrlQueryStrippingObservationFilterTest#queryOnlyAttributesRemoved` [Unit]
- C05: `UrlQueryStrippingObservationFilterTest#noUrlAttributes` [Unit]
- C06: `UrlQueryStrippingObservationFilterTest#otherAttributesUntouched` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。外へ送るスパンの属性に問い合わせが残らないことは `ExternalExportIT`（外部エクスポートの表）が起動したアプリで確かめる。


### SanitizingSpanExporter（外へ送るスパンから秘密を除く）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[スパン]** |  |  |  |  |  |
| IN | IN-1.1 | └ 例外を記録した（メッセージに秘密に見立てた値） | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 状態が ERROR で説明つき |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 例外も誤りの状態も無い |  |  | ◯ |  |  |
| IN | IN-1.4 | └ スパンに直接置いた exception.message の属性 |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 元の送信の仕組みの送信が失敗する（送信・流し出し・停止を呼ぶ） |  |  |  |  | ◯ |
| OU | OU-1 | **[送られるスパン]** |  |  |  |  |  |
| OU | OU-1.1 | └ 例外の出来事は種類を残し、メッセージとスタックトレースを消す | ◯ |  |  |  |  |
| OU | OU-1.2 | └ スパンの文字列に秘密が出ない | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 誤りの状態のコードを残し、説明を消す |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 名前・属性・出来事・状態がそのまま |  |  | ◯ |  |  |
| OU | OU-1.5 | └ その属性が消える |  |  |  | ◯ |  |
| OU | OU-2 | **[委ね]** |  |  |  |  |  |
| OU | OU-2.1 | └ 送信の結果（失敗）・流し出し・停止が元の仕組みに委ねられる |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `SanitizingSpanExporterTest#exceptionMessageAndStackTraceRemoved` [Unit]
- C02: `SanitizingSpanExporterTest#errorStatusDescriptionRemoved` [Unit]
- C03: `SanitizingSpanExporterTest#unchangedWithoutException` [Unit]
- C04: `SanitizingSpanExporterTest#spanLevelExceptionAttributesRemoved` [Unit]
- C05: `SanitizingSpanExporterTest#delegatesLifecycle` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。起動したアプリで外へ送るスパンに秘密が載らないことは `ExternalExportIT` が確かめる（層が違い、配線の確かめの価値がある）。


### SanitizingLogRecordExporter（外へ送るログから個人の値を伏せる）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログの属性]** |  |  |  |  |
| IN | IN-1.1 | └ 伏せる鍵（email・enteredEmail・sourceIp・userAgent）の文字列の値と、userAgent の数の値 | ◯ |  |  |  |
| IN | IN-1.3 | └ 伏せない属性（文字列と数）と伏せる鍵が混ざる |  | ◯ |  |  |
| IN | IN-1.4 | └ 伏せる鍵が無い |  |  | ◯ |  |
| IN | IN-1.5 | └ 元の送信の仕組みの送信が失敗する（送信・流し出し・停止・閉じるを呼ぶ） |  |  |  | ◯ |
| OU | OU-1 | **[送られるログ]** |  |  |  |  |
| OU | OU-1.1 | └ 伏せる鍵の値が文字列の [REDACTED] になり、鍵は残る | ◯ |  |  |  |
| OU | OU-1.2 | └ 文字列でない元の型の属性が消える | ◯ |  |  |  |
| OU | OU-1.3 | └ 属性の数が鍵の数と同じ（二重にならない） | ◯ |  |  |  |
| OU | OU-1.4 | └ 属性の文字列に元の値が出ない | ◯ |  |  |  |
| OU | OU-1.5 | └ 伏せない属性・本文・重大度・時刻・トレースの文脈・計器の名前・属性の総数が残る |  | ◯ |  |  |
| OU | OU-1.6 | └ 同じ記録をそのまま送る |  |  | ◯ |  |
| OU | OU-2 | **[委ね]** |  |  |  |  |
| OU | OU-2.1 | └ 送信の結果（失敗）・流し出し・停止・閉じるが元の仕組みに委ねられる |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `SanitizingLogRecordExporterTest#personalValuesMasked` [Unit]
- C03: `SanitizingLogRecordExporterTest#othersKept` [Unit]
- C04: `SanitizingLogRecordExporterTest#unchangedWithoutMaskedKeys` [Unit]
- C05: `SanitizingLogRecordExporterTest#delegatesLifecycle` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02（`nonStringValueMasked`）（残す側は C01）。`sanitize` は伏せる名前の属性を型にかかわらずすべて外してから文字列の [REDACTED] を入れる1つの経路で、C01 の数の値の userAgent が同じ経路を通り、元の型の属性が消えて文字列になることを見る。
- 送信の部品の委ね（C05）は `SanitizingSpanExporterTest#delegatesLifecycle` と同じ形の確かめ（対象のクラスが違うため重複ではない）。
- 起動したアプリで OTLP のログに個人の値が載らないことは `OtlpLogExportIT`（別の表）が確かめる。


### メソッドの呼び出しの追跡（TraceAspect・LockFailureSafeTraceInterceptor・MaskingTraceInterceptor）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 追跡の部品を直接作って呼ぶ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 起動したアプリ（追跡の対象に見立てた業務処理の部品） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[追跡のログのレベル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ TRACE |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ 既定（INFO） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[スタックトレースを出す設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 出す | ◯ | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 出さない |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[呼び出しの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 正常に返る |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |
| IN | IN-4.2 | └ 排他の取得の失敗の連なり（CannotAcquireLockException、原因に行の値） |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.3 | └ JPA の排他の待ちの時間切れ（LockTimeoutException） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ そのほかの例外 |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-5 | **[起動したアプリの確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 部品が代理（プロキシ）になるか |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[追跡の部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ TraceAspect が排他の失敗に強い部品を作る | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 例外の行がクラスの名前だけで、スタックトレースなし |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 行の値がどの行にも出ない |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 例外の行が例外の文字とスタックトレースを持つ |  |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-1.5 | └ 例外の行が例外の文字を持ち、スタックトレースなし |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 入口と出口の行が決めた形で、レベルが TRACE |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 例外の行が決めた形 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 対象のクラスの名前のロガーに出る |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.9 | └ TraceAspect が一律の伏せ字の部品（MaskingTraceInterceptor）を作る |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.10 | └ 入口と出口の行の文字列の引数と戻り値が伏せ字（`String[***]`）で、値が出ない |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |
| OU | OU-2 | **[起動したアプリ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 追跡の行が出ない（戻り値はそのまま） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 層の部品（業務処理・コントローラー）は代理で、フィルター・設定・トレースIDの部品は代理でない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `LockFailureSafeTraceInterceptorTest#traceAspectUsesTheSafeInterceptor` [Unit]
- C02: `LockFailureSafeTraceInterceptorTest#lockFailureShowsOnlyTheClassName` [Unit]
- C03: `LockFailureSafeTraceInterceptorTest#jpaLockTimeoutShowsOnlyTheClassName` [Unit]
- C04: `LockFailureSafeTraceInterceptorTest#otherExceptionsUnchanged` [Unit]
- C05: `LockFailureSafeTraceInterceptorTest#otherExceptionsWithoutStackTrace` [Unit]
- C06: `LockFailureSafeTraceInterceptorTest#enterAndExitUnchanged` [Unit]（3巡目 伏せ字で、文字列の引数と戻り値の期待を `String[***]` に変えた）
- C07: `TraceAspectIT#silentByDefault` [IT]
- C09: `TraceAspectIT#proxyTargets` [IT]
- C11: `TraceAspectIT.TraceEnabled#enterAndExit` [IT]（2巡目 段1で、TRACE を設定で有効にした別の文脈から、同じ文脈のまま実行中に切り替える形にした。3巡目 伏せ字で、文字列の引数と戻り値の期待を `String[***]` に変え、値が出ないことを足した）
- C12: `TraceAspectIT.TraceEnabled#exception` [IT]（同上）
- C13: `MaskingTraceInterceptorTest#traceAspectUsesTheMaskingInterceptor` [Unit]（3巡目 伏せ字で足した）
- C14: `MaskingTraceInterceptorTest.Exceptions#otherExceptionsUnchanged` [Unit]（同上）
- C15: `MaskingTraceInterceptorTest.Exceptions#lockFailureUnchanged` [Unit]（同上）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 足した・直した（3巡目 伏せ字）: 追跡の引数と戻り値を、宣言の型で一律に伏せる部品（`MaskingTraceInterceptor`。`LockFailureSafeTraceInterceptor` を親に持つ）に替えた。C06・C11 の文字列の引数と戻り値は `String[***]` と出る形に期待を変えた（OU-1.10）。C13〜C15 は新しい部品の単体テストのうち、この表と同じ対象（TraceAspect が作る部品・例外の行）を見るもの。判断の分岐（そのまま出す型・伏せる型・null・void・型の名前）は表「MaskingTraceInterceptor」に置いた。
- 重複候補（3巡目 伏せ字）: C14 は C04 と、C15 は C02 と同じ IN・OU の組（どちらも TraceAspect が作る部品で、伏せ字の部品に替えた後も例外の出し方と排他の失敗の扱いが変わらないことを見る）。C14・C15 は入口の行の伏せ字（OU-1.10）も見る。親のクラスの確かめ（C02・C04）を残すため、まとめる候補にとどめる。
- 重複候補: C06 と C11（入口と出口の行の形）、C04 と C12（そのほかの例外の行とスタックトレース）は同じ IN・OU の組を単体と IT で見る。IT は、設定の値の結び付けと、Spring の代理を通した実際の呼び出し・JSON のログを確かめるため、価値がある。単体の C04・C06 は、排他の失敗の分岐（C02・C03）と比べるための基準の役のため残してよい（まとめる候補）。段4でも残した（まとめない）: 層が違い（単体と、Spring の配線・実際のログや応答を見る IT）、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した（2巡目 段1）: C08（`TraceAspectIT#defaultsBound`。設定の既定値を写して比べる）は C11・C12 に含まれる。既定値の働き（動的なロガー・代理の名前を隠す・スタックトレースを出す・入口・出口・例外の文の形）を、実際の出力で確かめる（ロガーの名前で絞るため、代理の名前を隠さなければ当たらない）。C10（`TraceAspectIT#filtersWork`。画面・説明ページ・ヘルスが 200）は `config.ExposureIT.SecurityHeaders#headersOnEveryResponse` に含まれる（同じ3つの道で 200 を見る。追跡の仕組みは本番の構成で常に効いているため、代理を置いてもフィルターが壊れないことは、そちらでも確かめられる）。


### JSON のログの形（logback-spring.xml）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ Spring を起動せず、設定のファイルからログの仕組みを作る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 起動したアプリの標準出力 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[ログの出来事]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ INFO の文だけ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ MDC のトレースID・スパンID・ほかの値（メールアドレス）の有無 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ キーと値つき |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 文と値に改行（別の記録に見せかける JSON を含む） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 文に改行（\n・\r\n・\r）と改行なし |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 例外つき（文に改行） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 例外なしと例外あり |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 存在しない API への要求 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[記録]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 1つの出来事が1行の JSON で、レベル・ロガー・文・時刻・スレッドを持つ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 時刻が ISO 8601 で時差つき |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ トレースIDとスパンIDは MDC にあるときだけ載り、ほかの MDC の値は載らない |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ キーと値が JSON の値になる |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 改行が1行のまま（文の改行は記号に置き換わり、値は別の記録を作れない） |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 改行の無い文はそのまま |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 例外の項目は改行を保ち、スタックトレースを持つ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 例外の項目は例外があるときだけ |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 呼び出しの場所とホストの名前を載せない（決めた5項目だけ） |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 標準出力のすべての行が JSON の1件 |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `JsonLogFormatTest#mandatoryFields` [Unit]
- C02: `JsonLogFormatTest#timestampHasOffset` [Unit]
- C03: `JsonLogFormatTest#onlyTraceIdsFromMdc` [Unit]
- C04: `JsonLogFormatTest#keyValuePairs` [Unit]
- C05: `JsonLogFormatTest#lineBreaksEscaped` [Unit]
- C06: `JsonLogFormatTest#messageLineBreaksReplaced` [Unit]
- C07: `JsonLogFormatTest#stackTraceKeepsLineBreaks` [Unit]
- C08: `JsonLogFormatTest#exceptionField` [Unit]
- C09: `JsonLogFormatTest#noCallerOrHost` [Unit]
- C10: `TracingAndLoggingIT#outputIsJsonLines` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C09 は同じ入力（INFO の文だけ）で、C09 の「決めた5項目だけ」は C01 の必須の項目の確かめを包む（同じ層のため、C01 の項目の確かめを C09 に寄せてまとめられる。まとめる候補）。C07 と C08 は例外つきの記録の項目を両方で見る（C08 は例外なしの記録と並べる）。まとめる候補。段4でも残した（まとめない）: C01 と C09、C07 と C08 は、同じ入力で別の確認事項を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減る（データだけが違う同じ形のテストでもない）。片方の確かめを外して他方に寄せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C05 と C06 は、文の改行の置き換えを両方で見る（C05 は値の改行も見る）。重なりは文の改行の部分だけ。


### 分散トレースとログの相関（traceparent・トレースID）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[traceparent ヘッダー]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 正しい形（標本を取る印つき） | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 無い |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.3.1 | └ トレースIDが 31 桁 |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3.2 | └ トレースIDに16進でない文字 |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3.3 | └ トレースIDがすべて 0 |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3.4 | └ 親のスパンIDがすべて 0 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3.5 | └ 形を成さない文字 |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 正しい形（標本を取らない印）で、標本の確率が 0 |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 存在しない API への1要求 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-2.2 | └ 説明ページと存在しない API を5回くり返す |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 問い合わせ・Authorization・Cookie・本文にパスワードとトークン |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[トレースID]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ エラー応答の traceId が送ったトレースIDと同じ | ◯ |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 新しい 32 桁の16進のトレースIDが付く |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| OU | OU-1.3 | └ 要求は拒まれない（404 のまま） |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ すべて 0 のトレースIDにならず、送った値を引き継がない |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[ログ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ アプリのログにそのトレースIDの行がある | ◯ |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ スパンIDが 16 桁の16進で、親のスパンIDと違う | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 1要求のトレースIDの行が複数あり、要求ごとにトレースIDが違う |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 変換の WARN の行のトレースIDが、どれかの要求のものだけ（次の要求へ漏れない） |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ パスワードとトークンがログに出ない |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `TracingAndLoggingIT#validTraceparentContinued` [IT]
- C03: `TracingAndLoggingIT#malformedTraceparentStartsNewTrace`（31 桁） [IT]
- C04: `TracingAndLoggingIT#malformedTraceparentStartsNewTrace`（16進でない文字） [IT]
- C05: `TracingAndLoggingIT#malformedTraceparentStartsNewTrace`（すべて 0） [IT]
- C06: `TracingAndLoggingIT#malformedTraceparentStartsNewTrace`（親のスパンIDが 0） [IT]
- C07: `TracingAndLoggingIT#malformedTraceparentStartsNewTrace`（形を成さない） [IT]
- C08: `TracingAndLoggingIT#sameTraceIdWithinRequestOnly` [IT] — 5回のくり返しを1列にした。2巡目 段3で、トレースIDが 32 桁の16進であることの確かめを足した
- C09: `TracingAndLoggingIT#secretsNotLogged` [IT]
- C10: `TracingAndLoggingIT.NoSampling#traceIdsStillAssigned` [IT] — 引き継ぐ要求と新しい要求の2本を1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C02（`TracingAndLoggingIT#newTraceWithoutHeader`。traceparent なしの存在しない API への要求で、新しい 32 桁の16進のトレースIDが付き、ログにその行がある）。同じ構成・同じ要求（traceparent なしの `/api/no-such-api`）を C08 が5回送り、応答のトレースIDのログの行があること（1件より多い）を確かめる。C08 に、トレースIDが 32 桁の16進であることの確かめを足してから消した。
- 応答の traceId の形（32 桁の16進）は `ErrorResponseIT` の4xx・5xx のすべての列でも確かめる（相関まで見るのはこの表だけ）。
- C09 は秘密をログに出さない決まりの確かめのため、消す候補にしない。


### 指標のバケットの境界（management.metrics.distribution.slo）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[指標]** |  |  |
| IN | IN-1.1 | └ ログインの API の http.server.requests（存在しない利用者で失敗するログイン） |  | ◯ |
| IN | IN-1.2 | └ メールの送信の mastersmith.mail.send（SMTP の接続先なし） | ◯ |  |
| IN | IN-1.3 | └ http.server.requests のすべての Timer |  | ◯ |
| OU | OU-1 | **[記録]** |  |  |
| OU | OU-1.1 | └ ログインが 401 |  | ◯ |
| OU | OU-1.2 | └ Timer が記録される | ◯ | ◯ |
| OU | OU-1.3 | └ 境界が決めた6つだけ（既定のバケットが無い） |  | ◯ |
| OU | OU-1.4 | └ 境界が決めた7つだけ（10 秒まで） | ◯ |  |

#### 2. 列とテストの対応表
- C02: `HistogramBucketsIT#mailSendBuckets` [IT]
- C03: `HistogramBucketsIT#noDefaultHistogram` [IT] — 2巡目 段3で、ログインが 401 であることと、ログインの道の Timer が記録されることの確かめを足した

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C01（`HistogramBucketsIT#httpServerRequestsBuckets`）。同じ入力（存在しない利用者で失敗するログイン）の C03 が、すべての Timer の境界を確かめて C01 の境界の確かめを包む。C01 だけが見ていたログインが 401 であることと、ログインの道（uri の札）の Timer が記録されること（件数が正）を C03 に足してから消した。


### 外部エクスポート（OTLP のトレース・ログ・指標）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送り出しの設定]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 既定（無効）で送り先だけ設定 | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 有効で、送り先がテストの受け手 |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ 有効で、送り先に届かない |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[要求・出来事]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 存在しない API への要求 | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 想定外の例外（問い合わせの値に秘密に見立てた値） |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 説明ページとヘルスを5回くり返し、存在しない API を1回 |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 監査の書き込みが失敗する中での成功のログイン（User-Agent つき） |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.5 | └ 起動のときの初期管理者の作成 |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ ログイン・更新・ログアウト・誤ったパスワードのログイン |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[送る仕組み]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ トレース・指標・ログの送り手が作られず、何も届かない | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ トレースの送り手がすべて秘密を除く部品で包まれ、指標とログの送り手がある |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ ログの送り手がすべて個人の値を伏せる部品で包まれる |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[届いたもの]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ トレースとログが届く |  | ◯ |  |  |  |  | ◯ |
| OU | OU-2.2 | └ トレースに例外のメッセージ（秘密）が無い |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ キーと値がログの属性として届く（監査の種類・例外の種類） |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ 伏せるキー（enteredEmail・sourceIp・userAgent）の値がすべて伏せ字で、email のキーは無い |  |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ メールアドレス・User-Agent の値が届かない |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.6 | └ 初期管理者の maskedEmail が伏せ字の値のまま（[REDACTED] にしない）届く |  |  |  |  |  | ◯ |  |
| OU | OU-2.7 | └ パスワード・アクセストークン・リフレッシュトークン・署名鍵が、ログにもトレースにも無い |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[応答]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 応答がふだんどおりで、時間の上限の内 |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `ExternalExportIT#disabledByDefault` [IT]
- C02: `ExternalExportIT.Enabled#tracesAndLogsSent` [IT]
- C03: `ExternalExportIT.Unreachable#requestsUnaffected` [IT] — くり返しの要求を1列にした
- C04: `OtlpLogExportIT#keyValuesExported` [IT]
- C05: `OtlpLogExportIT#personalValuesMasked` [IT]
- C06: `OtlpLogExportIT#maskedEmailExportedAsIs` [IT]
- C07: `OtlpLogExportIT#secretsNeverExported` [IT] — ログインからログアウトまでの一連の流れのため1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C05 は同じ入力（監査の失敗の中の成功のログイン）で、OU だけが違う。同じ層・同じクラスのため、1つのテストにまとめられる（まとめる候補。ただし秘密・個人の値の漏れの確かめのため消す候補にしない）。段4でも残した（まとめない）: 同じ入力で別の確認事項を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減る（データだけが違う同じ形のテストでもない）。片方の確かめを外して他方に寄せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。C05 は個人の値の漏れの確かめのため、形も残した。
- C02 と C07 は、どちらもトレースとログが届くことを見る（C07 は秘密の非表示が主）。C02 の例外のメッセージの除去は単体の `SanitizingSpanExporterTest#exceptionMessageAndStackTraceRemoved` と同じ決まりを起動したアプリで確かめるため、配線の価値がある。
- C05 の伏せ字は単体の `SanitizingLogRecordExporterTest#personalValuesMasked` と同じ決まり（配線の価値がある）。


### Paging（管理の一覧のページ送りの計算）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ pageOf（位置からページ） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ parsePage（ページの文字の読み取り） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.3 | └ offsetOf（ページから先頭の位置） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.4 | └ PAGE_SIZE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 位置 1 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 位置 20 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 位置 21 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 位置 40 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 位置 41 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ ページの文字が null |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ ページの文字 "1" |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ ページの文字 "3" |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ ページの文字 "0" |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 負の数 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 小数 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 数字でない文字 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 空 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ 前に空白 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ 前に + |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.16 | └ 10 桁の数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.17 | └ ページ 1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.18 | └ ページ 2 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.19 | └ ページ Integer.MAX_VALUE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.20 | └ 位置 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.21 | └ ページ 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.22 | └ 位置 1〜1,000,000（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.23 | └ 1〜999,999,999 の10進の文字（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.24 | └ 数字以外を含む文字・10 文字以上の数字・0 だけの数字（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.25 | └ ページ 1〜Integer.MAX_VALUE-1（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ページ 1 | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ページ 2 |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ ページ 3 |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空（受け付けない） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 先頭の位置 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 先頭の位置 20 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 先頭の位置が (MAX-1)×20（あふれない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.9 | └ PAGE_SIZE が 20（画面の値と同じ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.10 | └ ページが (p-1)/20+1 で、位置がそのページの範囲の中 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.11 | └ その値のページとして受け付ける |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.12 | └ 続くページの先頭の位置の差が 20 で、ページの最初の位置のページがそのページ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PagingTest#pageOfPosition`（1） [Unit]
- C02: `PagingTest#pageOfPosition`（20） [Unit]
- C03: `PagingTest#pageOfPosition`（21） [Unit]
- C04: `PagingTest#pageOfPosition`（40） [Unit]
- C05: `PagingTest#pageOfPosition`（41） [Unit]
- C06: `PagingTest#parsesPage`（null） [Unit]
- C07: `PagingTest#parsesPage`（"1"） [Unit]
- C08: `PagingTest#parsesPage`（"3"） [Unit]
- C09: `PagingTest#rejectsPage`（"0"） [Unit]
- C10: `PagingTest#rejectsPage`（"-1"） [Unit]
- C11: `PagingTest#rejectsPage`（"1.5"） [Unit]
- C12: `PagingTest#rejectsPage`（"abc"） [Unit]
- C13: `PagingTest#rejectsPage`（""） [Unit]
- C14: `PagingTest#rejectsPage`（" 1"） [Unit]
- C15: `PagingTest#rejectsPage`（"+1"） [Unit]
- C16: `PagingTest#rejectsPage`（10 桁） [Unit]
- C17: `PagingTest#offsets`（1） [Unit]
- C18: `PagingTest#offsets`（2） [Unit]
- C19: `PagingTest#offsets`（MAX） [Unit]
- C20: `PagingTest#rejectsBelowOne`（pageOf） [Unit]
- C21: `PagingTest#rejectsBelowOne`（offsetOf） [Unit]
- C22: `PagingTest#pageSizeIsTwenty` [Unit]
- C23: `PagingTest#pageContainsPosition` [Prop]
- C24: `PagingTest#acceptsDecimalPages` [Prop]
- C25: `PagingTest#rejectsMalformedPages` [Prop]
- C26: `PagingTest#offsetsAndPagesRoundTrip` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 値の表の列（C01〜C05、C07・C08、C09〜C12・C14〜C16、C17・C18）は、性質ベースのテスト（C23〜C26）の範囲に入る。境界（20・21・40・41）を明示する役があるため、同じ層の重複としては弱い。C07・C08 は C24 に包まれ、C09・C11・C12・C16 は C25 に包まれる（例の表のため、消す候補とまではしない。性質ベースのテストは消す候補にしない）。
- C22 は C23・C26 の確かめ（差が 20）にも含まれるが、画面の値とそろえる番人の役のため残す。
- IN-1.4 の PAGE_SIZE は C23 でも使う（IN-2 と OU の対応は上のとおり）。


### UnicodeText（Unicode の空白・制御の文字の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ strip（両端の空白を除く） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ isWhiteSpace |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ isNameControl（名前に置けない制御の文字） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ isInvisible（見えない文字） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 両端に全角の空白と半角の空白、中に空白 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 両端に幅のない空白（U+200B、White_Space でない） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 空白とタブだけ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ White_Space の文字（U+0009・U+000D・U+0020・U+0085・U+00A0・U+1680・U+2000・U+200A・U+2028・U+2029・U+202F・U+205F・U+3000 の13個、1つずつ） |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ White_Space でない文字（U+0008・U+000E・英字・U+200B・U+180E・U+FEFF の6個、1つずつ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ Cc（U+0000・U+007F） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ Zl・Zp（U+2028・U+2029） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ Cf（U+200B） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.10 | └ 英字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-2.11 | └ 全角の空白（U+3000） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 両端の空白だけを除いた文字 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 変わらない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 空 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ null のまま |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 空白である |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 空白でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 名前の制御の文字である |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ 名前の制御の文字でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.9 | └ 見えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.10 | └ 見える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UnicodeTextTest#strip`（両端の空白） [Unit]
- C02: `UnicodeTextTest#strip`（U+200B） [Unit]
- C03: `UnicodeTextTest#strip`（空白だけ） [Unit]
- C04: `UnicodeTextTest#strip`（null） [Unit]
- C05: `UnicodeTextTest#whiteSpace`（U+0009） [Unit]
- C06: `UnicodeTextTest#whiteSpace`（U+000D） [Unit]
- C07: `UnicodeTextTest#whiteSpace`（U+0020） [Unit]
- C08: `UnicodeTextTest#whiteSpace`（U+0085） [Unit]
- C09: `UnicodeTextTest#whiteSpace`（U+00A0） [Unit]
- C10: `UnicodeTextTest#whiteSpace`（U+1680） [Unit]
- C11: `UnicodeTextTest#whiteSpace`（U+2000） [Unit]
- C12: `UnicodeTextTest#whiteSpace`（U+200A） [Unit]
- C13: `UnicodeTextTest#whiteSpace`（U+2028） [Unit]
- C14: `UnicodeTextTest#whiteSpace`（U+2029） [Unit]
- C15: `UnicodeTextTest#whiteSpace`（U+202F） [Unit]
- C16: `UnicodeTextTest#whiteSpace`（U+205F） [Unit]
- C17: `UnicodeTextTest#whiteSpace`（U+3000） [Unit]
- C18: `UnicodeTextTest#notWhiteSpace`（U+0008） [Unit]
- C19: `UnicodeTextTest#notWhiteSpace`（U+000E） [Unit]
- C20: `UnicodeTextTest#notWhiteSpace`（英字） [Unit]
- C21: `UnicodeTextTest#notWhiteSpace`（U+200B） [Unit]
- C22: `UnicodeTextTest#notWhiteSpace`（U+180E） [Unit]
- C23: `UnicodeTextTest#notWhiteSpace`（U+FEFF） [Unit]
- C24: `UnicodeTextTest#nameControl`（U+0000） [Unit]
- C25: `UnicodeTextTest#nameControl`（U+007F） [Unit]
- C26: `UnicodeTextTest#nameControl`（U+2028） [Unit]
- C27: `UnicodeTextTest#nameControl`（U+2029） [Unit]
- C28: `UnicodeTextTest#nameControl`（U+200B） [Unit]
- C29: `UnicodeTextTest#nameControl`（英字） [Unit]
- C30: `UnicodeTextTest#invisible`（U+3000） [Unit]
- C31: `UnicodeTextTest#invisible`（U+200B） [Unit]
- C32: `UnicodeTextTest#invisible`（英字） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（同じ値でも確かめる口が違う）。C02 と C21 はどちらも U+200B を空白として扱わないことを見る（strip と isWhiteSpace）。strip が isWhiteSpace を使うなら C02 は C21 に包まれる [要確認: strip の実装が isWhiteSpace を使うか]。
- 名前の検証（役割・グループの名前など）でこの判定を使う側のテストは、それぞれの機能の PCL にある。


### ApiAccess・ApiAccessLevel（API の分類の印の形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |  |  |  |
| IN | IN-1.1 | └ ApiAccess の Retention | ◯ |  |  |
| IN | IN-1.2 | └ ApiAccess の Target |  | ◯ |  |
| IN | IN-1.3 | └ ApiAccessLevel の値 |  |  | ◯ |
| OU | OU-1 | **[形]** |  |  |  |
| OU | OU-1.1 | └ 実行時に読める（RUNTIME） | ◯ |  |  |
| OU | OU-1.2 | └ クラスとメソッドにだけ付けられる |  | ◯ |  |
| OU | OU-1.3 | └ PUBLIC・AUTHENTICATED・ADMIN の3つだけで、この順 |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ApiAccessTest#retainedAtRuntime` [Unit]
- C02: `ApiAccessTest#targetsTypeAndMethod` [Unit]
- C03: `ApiAccessTest#exactlyThreeLevels` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。印を使う決まりは `architecture.md` の「API の分類の印」の表（`ApiAccessArchitectureTest`・`ApiAccessRulesTest`・`ApiAccessConsistencyIT`）にある。C01 は、それらの実行時の検査が印を読めることの前提を確かめる。


### SecurityExtensionValidator（セキュリティの決まりを足す部品の検査）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる口]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ sortedContributors（決まりを足す部品の並べ替え） | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ singleDefaultAccess（既定のアクセスの判定の部品） |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[部品]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 順の値が重ならない3つ（並びが逆） | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 順の値が重なる |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 部品が無い |  |  | ◯ | ◯ |  |  |
| IN | IN-2.4 | └ 既定のアクセスの判定が1つ |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 既定のアクセスの判定が2つ |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 順の値の小さい順に並ぶ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ IllegalStateException で、重なった値を名指しする |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 空 |  |  | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ その1つを返す |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ IllegalStateException で、数を名指しする |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `SecurityExtensionValidatorTest#sortsByOrder` [Unit]
- C02: `SecurityExtensionValidatorTest#duplicateOrderFails` [Unit]
- C03: `SecurityExtensionValidatorTest#noContributors` [Unit]
- C04: `SecurityExtensionValidatorTest#zeroOrOneDefaultAccess`（0個） [Unit]
- C05: `SecurityExtensionValidatorTest#zeroOrOneDefaultAccess`（1個） [Unit]
- C06: `SecurityExtensionValidatorTest#twoDefaultAccessesFail` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 起動したアプリでの確かめは `SecurityExtensionIT`（`docs/pcl/backend/config.md` の表）にある。同じ対象のため本来は同じ表に並べるが、ファイルの置き場がパッケージで分かれるため、重なりは config.md の表の変換メモに書く。


### RowLockFailures（行の排他の失敗の判定とログ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ isLockFailure | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ warn（ログ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[例外]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ **JPA の型** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.1 | 　└ LockTimeoutException | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.2 | 　└ PessimisticLockException |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1.3 | 　└ QueryTimeoutException |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ **原因の連なりの奥の SQLException のエラーの番号** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.1 | 　└ 50200 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2.2 | 　└ 40001 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ **SQLException の SQLState** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.1 | 　└ HYT00 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.2 | 　└ 40001 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.3 | 　└ 55P03（PostgreSQL の lock_not_available）を直接 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.4 | 　└ 55P03 を連なりの奥に |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.5 | 　└ 40P01（PostgreSQL の deadlock_detected）を直接 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.6 | 　└ 40P01 を連なりの奥に |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3.7 | 　└ 55P03・40P01 に似た値（40000・40002・40003・40P00・40P02・55000・55P02・55P04・23505 の9個、1つずつ） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ Spring が変換した CannotAcquireLockException（原因に HYT00・50200） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 一意の違反（23505・23505）を包んだ DataIntegrityViolationException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ SQLState もエラーの番号も無い SQLException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ SQLException も排他の型も無い連なり |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 原因が輪になった連なり |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ RowLockUnavailableException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.11 | └ 原因に行の値を持つ LockTimeoutException（排他の種類を添える） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 排他の失敗である | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 排他の失敗でない |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.3 | └ 終わる（無限に回らない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ WARN で1回、例外を渡さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ 文が決まった文で、行の値を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ キーと値が lockKind・exceptionClass だけで、値に行の値を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RowLockFailuresTest#jpaTypesAreLockFailures`（LockTimeoutException） [Unit]
- C02: `RowLockFailuresTest#jpaTypesAreLockFailures`（PessimisticLockException） [Unit]
- C03: `RowLockFailuresTest#jpaTypesAreLockFailures`（QueryTimeoutException） [Unit]
- C04: `RowLockFailuresTest#errorCodesInTheChainAreLockFailures`（50200） [Unit]
- C05: `RowLockFailuresTest#errorCodesInTheChainAreLockFailures`（40001） [Unit]
- C06: `RowLockFailuresTest#sqlStatesAreLockFailures`（HYT00） [Unit]
- C07: `RowLockFailuresTest#sqlStatesAreLockFailures`（40001） [Unit]
- C08: `RowLockFailuresTest#postgresqlLockNotAvailableIsLockFailure`（直接） [Unit]
- C09: `RowLockFailuresTest#postgresqlLockNotAvailableIsLockFailure`（奥） [Unit]
- C10: `RowLockFailuresTest#postgresqlDeadlockDetectedIsLockFailure`（直接） [Unit]
- C11: `RowLockFailuresTest#postgresqlDeadlockDetectedIsLockFailure`（奥） [Unit]
- C12: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（40000） [Unit]
- C13: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（40002） [Unit]
- C14: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（40003） [Unit]
- C15: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（40P00） [Unit]
- C16: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（40P02） [Unit]
- C17: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（55000） [Unit]
- C18: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（55P02） [Unit]
- C19: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（55P04） [Unit]
- C20: `RowLockFailuresTest#similarSqlStatesAreNotLockFailures`（23505） [Unit]
- C21: `RowLockFailuresTest#springTranslatedExceptionsAreLockFailures` [Unit]
- C22: `RowLockFailuresTest#otherErrorCodesAreNotLockFailures`（一意の違反） [Unit]
- C23: `RowLockFailuresTest#otherErrorCodesAreNotLockFailures`（番号なし） [Unit]
- C24: `RowLockFailuresTest#chainsWithoutLockCausesAreNotLockFailures`（連なり） [Unit]
- C25: `RowLockFailuresTest#chainsWithoutLockCausesAreNotLockFailures`（null） [Unit]
- C26: `RowLockFailuresTest#cyclicChainsTerminate` [Unit]
- C27: `RowLockUnavailableExceptionTest#notADataAccessException`（isLockFailure の部分） [Unit]
- C28: `RowLockFailuresTest#warnDoesNotPassTheException` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C20（SQLState 23505 の SQLException を直接）と C22（23505 を包んだ例外）は、どちらも一意の違反を排他の失敗にしないことを見る。C22 はエラーの番号も 23505 で、連なりを辿る点が違う。同じ層のため、片方に寄せられる（C20 は「似た値」の表の1行のため、残すなら C22 を消す候補）。
- 残した: C20・C22。C22 は連なりを辿る経路とエラーの番号（23505）の判定を通り、C20 は通らない。C20 は直接の SQLState だけを見る。どちらももう片方の IN を含まない。
- C05（エラーの番号 40001 を奥に）と C07（SQLState 40001 を直接）は、値は同じだが、番号と SQLState の別の判定のため重複ではない。
- C21 は `GlobalExceptionHandlerTest#lockFailureLoggedWithoutCause`・`LockFailureSafeTraceInterceptorTest#lockFailureShowsOnlyTheClassName` と同じ形の例外を使う（使う側の確かめのため、別の対象）。


### RowLockUnavailableException（行の排他を取れなかった例外）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[例外]** |  |  |  |
| IN | IN-1.1 | └ 排他の種類を渡して作る | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |
| IN | IN-2.1 | └ 何もしない | ◯ |  | ◯ |
| IN | IN-2.2 | └ 後から原因を付ける・抑えた例外を足す（行の値を持つ例外） |  | ◯ |  |
| OU | OU-1 | **[中身]** |  |  |  |
| OU | OU-1.1 | └ 文が決まった文で、排他の種類を持ち、原因が無い | ◯ |  |  |
| OU | OU-1.2 | └ 文字列の形が「クラスの名前: 決まった文」 | ◯ |  |  |
| OU | OU-1.3 | └ 原因を付けると IllegalStateException、抑えた例外は空のまま、原因は null のまま |  | ◯ |  |
| OU | OU-2 | **[型]** |  |  |  |
| OU | OU-2.1 | └ DataAccessException の仲間でなく、RuntimeException |  |  | ◯ |
| OU | OU-2.2 | └ 排他の失敗と判定されない |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RowLockUnavailableExceptionTest#fixedMessageAndNoCause` [Unit]
- C02: `RowLockUnavailableExceptionTest#causeCannotBeAttachedLater` [Unit]
- C03: `RowLockUnavailableExceptionTest#notADataAccessException` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 の判定の部分は、RowLockFailures の表の C27 と同じ確かめ（1つのメソッドを2つの表の列にした）。


### ConstraintViolations（制約の違反の手がかりの集め方）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる口]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ evidenceOf | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ firstViolationMentions |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[例外]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 一意の違反（23505）で、文に行の値、制約の名前が小文字 | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 外部キーの違反（23503） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 外部キーの違反（23506） |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 原因が自分自身を指す連なり（SQLException なし） |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ null |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.7 | └ 一意の違反で、名指しした制約と同じ名前 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 一意の違反で、別の制約の名前 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 一意の違反で、制約の名前が無い |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ SQL の例外を持たない DataIntegrityViolationException |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[手がかり]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 一意の違反で、外部キーの違反でない | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ SQLState を持つ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 大文字にした制約の名前と文を含む | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 外部キーの違反 |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 空の手がかり（違反なし・SQLState なし・文が空）で、輪にならない |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2 | **[名指しの判定]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 当たる |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 当たらない |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `ConstraintViolationsTest#collectsUniqueViolation` [Unit]
- C02: `ConstraintViolationsTest#collectsForeignKeyViolation`（23503） [Unit]
- C03: `ConstraintViolationsTest#collectsForeignKeyViolation`（23506） [Unit]
- C04: `ConstraintViolationsTest#emptyEvidence`（輪の連なり） [Unit]
- C05: `ConstraintViolationsTest#emptyEvidence`（null） [Unit]
- C07: `ConstraintViolationsTest#firstViolationMentions`（同じ名前） [Unit]
- C08: `ConstraintViolationsTest#firstViolationMentions`（別の名前） [Unit]
- C09: `ConstraintViolationsTest#firstViolationMentions`（名前なし） [Unit]
- C10: `ConstraintViolationsTest#firstViolationMentions`（SQL の例外なし） [Unit]
- C11: `ConstraintViolationsTest#firstViolationMentions`（null） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- （2巡目 段2）本体の `ConstraintViolations.Evidence#mentions`（文に名前が含まれるか）は本体のどこからも使われず、group・role の store の区分は `evidence.text().contains` で照らしていたため、`mentions` を消して `text()` に寄せた。C01 の OU-1.3 は、`text()` が名前を含むことを直接確かめる形にした（`mentions` は `text.contains` だけをしていたため、確かめる中身は変えていない）。
- 消した（3巡目 伏せ字）: C06（`ConstraintViolationsTest#toStringHidesMessage`。手がかりの文字列の形に違反の文（行の値）を含まず、SQLState を含む）。本体の型ごとの toString の上書きを外したため、文字列の形の表明を消した（IN-2.6・OU-1.6 を外した）。手がかりの文（`text()`）はもともと行の値を含みうる値で、ログに出ないことは宣言の型で一律に伏せる追跡の部品（表「MaskingTraceInterceptor」）が受け持つ。
- 重複候補: なし。もとは C01 と C06 が同じ形の入力（一意の違反・文に行の値）で手がかりの中身と文字列の形を分けて見ていたが、3巡目 伏せ字で C06 を消した。


### KeyedUpsertExecutor（あれば更新・無ければ挿入。execute）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の表]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作業ロールの選択（work_role_selections） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ DSL のプレビュー（dsl_previews） |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[前の状態・割り込み]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 同じ鍵の行がある | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ 同じ鍵の行が無い |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 更新が0行になった後・挿入の前に、別の接続が同じ鍵の行を確定させる |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.4 | └ さらに、保存点へ戻した後に別の接続がその行を消す |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 存在しない利用者（外部キーの違反）。同じトランザクションで先に別の行を書いている |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 別の行に preview_id が同じ値の行がある（一意の制約の違反） |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ 挿入の後に、別の値で2回目を呼ぶ |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ 別の接続が同じ行を更新したまま確定しない（排他の待ちの上限は短い） |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ UPDATED で、行が新しい値 | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ INSERTED で、行が新しい値 |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ UPDATED_AFTER_CONFLICT で、行が新しい値 |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ KeyedUpsertLostException（PersistenceException の仲間、原因なし） |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ SQLException をそのまま投げる（23505 でない） |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 失敗の後も同じトランザクションで次の文が通り、先に書いた行が残る |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ SQLException（23505）をそのまま投げ、鍵の衝突として扱わない |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ 1回目が INSERTED、2回目が UPDATED で、行が1つだけで中身（バイト列を含む）が2回目の値 |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ 排他の失敗の SQLException をそのまま投げ、やり直しに進まない（時間の上限の内） |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `KeyedUpsertExecutorTest#existingRowIsUpdated` [Unit] — 本物の H2（メモリー）の接続を使う。Spring は起動しない
- C02: `KeyedUpsertExecutorTest#missingRowIsInserted` [Unit]
- C03: `KeyedUpsertExecutorTest#conflictFallsBackToUpdate` [Unit]
- C04: `KeyedUpsertExecutorTest#lostRowAfterConflictIsReported` [Unit]
- C05: `KeyedUpsertExecutorTest#otherFailureIsRethrownAndTransactionStaysUsable` [Unit] — 失敗と、その後の続く1文を1列にした
- C06: `KeyedUpsertExecutorTest#previewIdViolationIsNotAKeyConflict` [Unit]
- C07: `KeyedUpsertExecutorTest#previewInsertThenReplace` [Unit] — 挿入と置き換えの2回を1列にした
- C08: `KeyedUpsertExecutorTest#updateLockTimeoutIsNotAConflict` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C07 の2回目（同じ鍵の行があれば UPDATED）、C02 と C07 の1回目（無ければ INSERTED）は同じ分岐を別の表で見る。C07 は DSL のプレビューの表の列の並び（バイト列を含む）を確かめるため、表ごとの SQL の確かめとして価値がある。
- 内部DB を PostgreSQL にした場合の同じ手順は、`internaldb` の PCL（Pg-IT）の側にある [要確認: Pg-IT の側の列との重なり]。


### KeyedUpsertExecutor（鍵の衝突の判定。isKeyConflict と失った行の例外）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の表]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作業ロールの選択 | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ DSL のプレビュー |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[例外の SQLState]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 23505 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 23503 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3 | **[例外の文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ H2 の主キーの違反の文（表の名前を含む） | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ PostgreSQL の主キーの違反の文（小文字の制約の名前だけ） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ PostgreSQL の文で、Detail に値を含む |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ H2 のスロットの鍵の違反（dsl_previews） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ PostgreSQL の dsl_previews_pkey |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ H2 の preview_id の一意の索引 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ PostgreSQL の uk_dsl_previews_preview_id |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 表の名前を含まない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.9 | └ 別の表の名前 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.10 | └ null |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[連なり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 直接 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-4.2 | └ 2段の奥 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.3 | └ 10段より奥 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.4 | └ 例外が null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5 | 失った行の例外（KeyedUpsertLostException）を作る |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 鍵の衝突である | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 鍵の衝突でない |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |
| OU | OU-2 | **[値の非表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 失った行の例外の文が表の種類を含み、行の値を含まず、原因が無く、PersistenceException の仲間 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `KeyedUpsertExecutorTest#isKeyConflictTable`（H2 の主キー） [Unit]
- C02: `KeyedUpsertExecutorTest#isKeyConflictTable`（PostgreSQL の制約の名前だけ） [Unit]
- C03: `KeyedUpsertExecutorTest#isKeyConflictTable`（PostgreSQL の Detail つき） [Unit]
- C04: `KeyedUpsertExecutorTest#isKeyConflictTable`（H2 のスロット） [Unit]
- C05: `KeyedUpsertExecutorTest#isKeyConflictTable`（PostgreSQL の dsl_previews_pkey） [Unit]
- C06: `KeyedUpsertExecutorTest#isKeyConflictTable`（H2 の preview_id） [Unit]
- C07: `KeyedUpsertExecutorTest#isKeyConflictTable`（PostgreSQL の preview_id） [Unit]
- C08: `KeyedUpsertExecutorTest#isKeyConflictTable`（23503） [Unit]
- C09: `KeyedUpsertExecutorTest#isKeyConflictTable`（表の名前なし） [Unit]
- C10: `KeyedUpsertExecutorTest#isKeyConflictTable`（別の表の名前） [Unit]
- C11: `KeyedUpsertExecutorTest#isKeyConflictTable`（null の文） [Unit]
- C12: `KeyedUpsertExecutorTest#isKeyConflictWalksTheChain`（2段の奥） [Unit]
- C13: `KeyedUpsertExecutorTest#isKeyConflictWalksTheChain`（10段より奥） [Unit]
- C14: `KeyedUpsertExecutorTest#isKeyConflictWalksTheChain`（null） [Unit]
- C16: `KeyedUpsertExecutorTest#noValueIsExposed`（失った行の例外） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C15（`noValueIsExposed` の判定の部分）（残す側は C03）。どちらも SQLState 23505 で、表の目印を含み値を含む文を `isKeyConflict` に渡し、同じ分岐で真を返すことを見る（戻り値の型が真偽のため、「真偽だけを返す」は型が保つ）。`noValueIsExposed` は失った行の例外の確かめ（C16）だけになった。
- C16 の例外の形は、execute の表の C04（失った行で投げる）と同じ型を見る（C04 は投げる場面、C16 は文の中身）。
- C06 は execute の表の C06（本物の H2 で preview_id の違反を衝突にしない）と同じ決まりを判定だけで見る。層は同じだが、本物の H2 の文を使う C06（execute）の方が強い。判定の表の C06 は PostgreSQL の C07 と並べる例として残してよい。


### CacheControlFilter（応答の Cache-Control）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[文脈の道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ なし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ /app |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[要求の道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ API（/api/problems/...） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ /api だけ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ Actuator（/actuator/health） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ /actuator だけ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ ハッシュつきの画面のファイル（/assets/...） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ / |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ /index.html |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.8 | └ 画面の道（/admin/users） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ /api で始まるが API でない道（/apiary） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.10 | └ /assets だけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.11 | └ 文脈の道つきの API |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.12 | └ 文脈の道つきの画面のファイル |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | 部品の設定 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[Cache-Control]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ no-store | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ public・1年・immutable |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ no-cache |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ 要求をそのまま次へ渡す | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2 | **[部品の並び]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ Spring Security のフィルターより先に動き、エラーの転送でも動く |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `CacheControlFilterTest#apiAndActuatorNoStore`（/api/problems/not-found） [Unit]
- C02: `CacheControlFilterTest#apiAndActuatorNoStore`（/api） [Unit]
- C03: `CacheControlFilterTest#apiAndActuatorNoStore`（/actuator/health） [Unit]
- C04: `CacheControlFilterTest#apiAndActuatorNoStore`（/actuator） [Unit]
- C05: `CacheControlFilterTest#assetsImmutable` [Unit]
- C06: `CacheControlFilterTest#screenNoCache`（/） [Unit]
- C07: `CacheControlFilterTest#screenNoCache`（/index.html） [Unit]
- C08: `CacheControlFilterTest#screenNoCache`（/admin/users） [Unit]
- C09: `CacheControlFilterTest#screenNoCache`（/apiary） [Unit]
- C10: `CacheControlFilterTest#screenNoCache`（/assets） [Unit]
- C11: `CacheControlFilterTest#contextPathRemoved`（API） [Unit]
- C12: `CacheControlFilterTest#contextPathRemoved`（画面のファイル） [Unit]
- C13: `CacheControlFilterTest#runsBeforeSecurity` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 は `HealthEndpointIT#noStore`（ヘルスチェックの表の C10）と同じ IN・OU の組（/actuator/health が no-store）。IT は起動したアプリのフィルターの登録を確かめるため価値がある。ほかの道の Cache-Control を起動したアプリで見るテストは `docs/pcl/backend/config.md` の表にある。


### RequestSizeLimitFilter・RequestBodyLimitRoute（要求の本文の上限）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道ごとの上限]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 既定の上限だけ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 道ごとの上限（既定より大きい）と、知らせの受け取り（1つは失敗する） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 道ごとの上限の定義を作る |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ Content-Length が既定の上限ちょうど | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ Content-Length が既定の上限＋1 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 分割の送信で既定の上限ちょうど |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 分割の送信で既定の上限の4倍 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 本文なし（GET） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 道（POST のその道）で道の上限ちょうど |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.8 | └ 道で道の上限＋1 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ その道の別のメソッド（PUT）で既定の上限＋1 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.10 | └ 別の道（同じ POST）で既定の上限＋1 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.11 | └ 文脈の道つきの道で道の上限ちょうど |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.12 | └ 上限が 0 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.13 | └ 状態コードが 413 でない種類 |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 次へ渡し、エラー応答を書かない | ◯ |  | ◯ |  | ◯ | ◯ |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 渡した要求の長さが上限で、本文をくり返し読める |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 要求をそのまま渡す |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 次へ渡さず 413 PAYLOAD_TOO_LARGE を書く |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ 本文を読まない |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 読むのが上限＋1 バイトで止まる |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 次へ渡さず、道の種類のエラー応答を書く |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ 知らせが無い |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.9 | └ 知らせが1つで、道・上限・長さ・道の文字を持つ（受け取りの失敗は無視される） |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.10 | └ 知らせが道なしで2つ |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.11 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RequestSizeLimitFilterTest#contentLengthAtLimitPasses` [Unit]
- C02: `RequestSizeLimitFilterTest#contentLengthOverLimitRejected` [Unit]
- C03: `RequestSizeLimitFilterTest#chunkedAtLimitPasses` [Unit]
- C04: `RequestSizeLimitFilterTest#chunkedOverLimitRejected` [Unit]
- C06: `RequestSizeLimitFilterTest#noBodyPasses` [Unit]
- C07: `RequestSizeLimitFilterTest.Routes#routeLimitAtBoundary` [Unit]
- C08: `RequestSizeLimitFilterTest.Routes#routeLimitExceeded` [Unit]
- C09: `RequestSizeLimitFilterTest.Routes#otherRoutesKeepTheDefault`（PUT） [Unit]
- C10: `RequestSizeLimitFilterTest.Routes#otherRoutesKeepTheDefault`（別の道） [Unit]
- C11: `RequestSizeLimitFilterTest.Routes#contextPathIsIgnored` [Unit]
- C12: `RequestSizeLimitFilterTest.Routes#routeValidation`（上限 0） [Unit]
- C13: `RequestSizeLimitFilterTest.Routes#routeValidation`（413 でない） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05（`chunkedLimitPlusOneRejected`）（残す側は C04）。`readUpToLimit` は上限＋1 バイトまでしか読まないため、本文が上限＋1 でも上限の4倍でも、同じ回数の読み込みで同じ分岐（超えた時点で null）を通る。C04 は 413 に加えて、書いた種類・次へ渡さないこと・読んだのが上限＋1 バイトであることまで見る。
- C09・C10 は C02 と同じ既定の上限の判定を、道ごとの上限がある構成で見る。道に当たらないことの確かめのため重複ではない。
- 起動したアプリでの上限（413 の応答）は `ExposureIT.RequestBodyLimit`（`docs/pcl/backend/config.md` の本文の上限の表）にあり、C01・C02・C04 と同じ組を IT で見る。IT は Tomcat と Spring の配線（フィルターの登録と上限の値の結び付け）を確かめるため価値がある。道ごとの上限は DSL の取り込みの PCL にある。段4でも残した（まとめない）: 層が違い、どちらも他方に含まれない。
- まとめた: 段4で、道ごとの上限の単体テスト（もとの `RequestSizeLimitRoutesTest`。C07〜C13）を、同じ書き手の役と既定の上限（1024）を使う `RequestSizeLimitFilterTest` の組 `Routes`（`@Nested`）にまとめ、書き手の役と書いた種類の控えの写しを1つにした。確かめと流れるケースの数は変えていない。

### RequestOrigin（要求の送り手の情報）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[User-Agent]** |  |  |
| IN | IN-1.3 | └ null | ◯ |  |
| IN | IN-1.4 | └ 短い値 |  | ◯ |
| IN | IN-2 | **[トレース ID]** |  |  |
| IN | IN-2.1 | └ null | ◯ |  |
| IN | IN-2.2 | └ 値あり |  | ◯ |
| IN | IN-3 | **[送信元の IP]** |  |  |
| IN | IN-3.1 | └ 値あり | ◯ |  |
| IN | IN-3.2 | └ null |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.3 | └ User-Agent とトレース ID は null のまま | ◯ |  |
| OU | OU-1.4 | └ NullPointerException |  | ◯ |

#### 2. 列とテストの対応表
- C03: `RequestOriginTest#optionalValues` [Unit]
- C04: `RequestOriginTest#sourceIpIsRequired` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。要求から作る側は「RequestContextResolver」の表（`RequestContextResolverTest`）が確かめる。
- （2巡目 段2）型を `user.domain` から `common.request.domain` へ移したため、テストを `user/domain/` から `common/request/domain/` へ移し、表を `user.md` からここへ移した。列と確かめは変えていない。
- 消した（3巡目 層の重なり）: C01・C02（`RequestOriginTest#userAgentIsCut` の1件）と、それだけが ◯ を持っていた行 IN-1.1（513 文字）・IN-1.2（512 文字）・OU-1.1（512 文字に切る）・OU-1.2（512 文字のまま保つ）は、`InvitationAuditIT#registrationEvents`・`PasswordChangedAuditIT`（監査の行。513 文字の User-Agent を送ると監査の行の User-Agent が 512 文字になる）に含まれる。`RequestOrigin` は要求から `RequestContextResolver#origin` だけが作り、監査の行の User-Agent はこの値から写す。512 文字ちょうどの回は IT に無いが、本体は上限を超えたときだけ先頭の 512 文字に切り、512 文字の値を切っても同じ値になる（この回は「超えたとき」と「超える以上」の取り違えを見分けられない）。
- 残した（3巡目 層の重なり）: C03（User-Agent とトレースID が無い）・C04（送り元の IP が無い）。調べの報告では、クラスごと消す区分（同じことを確かめる側は `AuditAuthenticationEventsIT` など）だったが、これらの入力を与える IT は無いため、消さなかった。

### RequestContextResolver（要求の文脈の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証の状態]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 認証済みで、名前が数字（利用者の ID） | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 認証なし |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 認証済みの印の無いトークン |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 匿名の認証 |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 名前が数字でない |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 送信元・513 文字の User-Agent・トレース ID あり |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ User-Agent とトレース ID なし |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[問題の種類の登録簿]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 起動のときに AUTHENTICATION_REQUIRED を登録していない |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[利用者の id]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前の数字を id として返す | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ authenticationRequired の状態コードは 401 | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ BusinessException（AUTHENTICATION_REQUIRED・401） |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[送り手の情報]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 送信元・512 文字に切った User-Agent・トレース ID |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ User-Agent とトレース ID が null |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[起動]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ IllegalStateException で、文に AUTHENTICATION_REQUIRED を含む |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RequestContextResolverTest#readsUserId` [Unit]
- C02: `RequestContextResolverTest#missingOrAnonymous（認証なし）` [Unit]
- C03: `RequestContextResolverTest#missingOrAnonymous（認証済みの印なし）` [Unit]
- C04: `RequestContextResolverTest#missingOrAnonymous（匿名）` [Unit]
- C05: `RequestContextResolverTest#nonNumericName` [Unit]
- C06: `RequestContextResolverTest#origin` [Unit]
- C07: `RequestContextResolverTest#originWithoutOptionalValues` [Unit]
- C08: `RequestContextResolverTest#startupFailsWithoutTheProblemType` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた（2巡目 段2）: 6つの機能の web の層の写し（`MeRequestContextResolver`・`UserAdminRequestContextResolver`・`InvitationRequestContextResolver`・`GroupRequestContextResolver`・`RoleRequestContextResolver`・`BusinessDataRequestContext`。判定と作り方は同じで、違いはクラス名と説明だけ。`BusinessDataRequestContext` は利用者 ID の読み取りだけを、`MeRequestContextResolver` だけが `authenticationRequired()` を持っていた）を、この1つの部品にまとめた。単体テストがあったのは前の2つだけで、`user.md` の「MeRequestContextResolver」の表（C01〜C08）と `useradmin.md` の「UserAdminRequestContextResolver」の表（C01〜C08）は、同じ IN・OU の組の列を並べていた。両方の確かめの和を、この表の 8 列にした。C01 は利用者の id と `authenticationRequired` の 401（本人の側にだけあった確かめ）、C02〜C05 は code と状態コード 401（管理の側の確かめ。本人の側は code だけを見ていた）、C06 は値ありの送り手の情報、C07 は値なしの送り手の情報（管理の側は C06 と同じメソッドの後半で、本人の側は別のメソッドで、同じ確かめをしていた。同じ確かめのため1列にした）、C08 は起動の失敗。テストのメソッドは 12 から 6 になった。
- 認証の失敗の場合（C02〜C05）は決まりで要るテスト。API の層では、各機能の PCL の 401 の表（例: `user.md` の「GET /api/me/preferences」、`useradmin.md` の認可の表）が対応する。
- 残した（まとめない）: C06・C07 の User-Agent の切り詰めと空の値は「RequestOrigin」の表の C01・C03 と同じ決まり（切るのは RequestOrigin）。ここでは要求から値を写す配線が固有。User-Agent を 512 文字に切ることは、招待の監査（`docs/pcl/backend/invitation.md` の `InvitationAuditIT#adminEvents`）などの監査の IT とも同じ決まり。層が違うため消す候補にしない。

### ContainerRuntimeRequirement（コンテナの実行環境の確かめ。対象DB と内部DB の PostgreSQL のテストの拡張）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[包む型（`@MethodSource` の2つ）]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 対象DB のテストの拡張（`ContainerRuntimeCheck`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 内部DB の PostgreSQL のテストの拡張（`InternalDbPostgresRuntimeCheck`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[確かめる口]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ decide(実行環境の有無, 必須か) | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ requiresContainerRuntime(CI の値, プロパティの値) |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3 | **[実行環境]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ ある | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 無い |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-4 | **[必須か（decide の引数）]** |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 必須でない（開発中） | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.2 | └ 必須（CI・結合テストを絞る指定） |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-5 | **[CI・プロパティの値]** |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ CI が true、プロパティ無し |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5.2 | └ CI 無し、プロパティが true |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-5.3 | └ CI が大文字の TRUE、プロパティが false |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-5.4 | └ どちらも無し |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-5.5 | └ CI が false、プロパティが空 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[判断]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 例外を出さない（テストを進める） | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ IllegalStateException（飛ばさずに失敗） |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ TestAbortedException（包む型ごとの決まった文言で中断） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 必須（true） |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ 必須でない（false） |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2 | **[ログ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 包む型のロガーに WARN が1件だけで、統合しないことを伝える文言を含む |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ContainerRuntimeRequirementTest#available`（必須でない） [Unit] — `@MethodSource` の2つの包む型は同じ確かめのため1列にまとめた（以下の列も同じ）
- C02: `ContainerRuntimeRequirementTest#available`（必須） [Unit]
- C03: `ContainerRuntimeRequirementTest#failsWhenRequired` [Unit]
- C04: `ContainerRuntimeRequirementTest#requiresContainerRuntime`（CI が true） [Unit]
- C05: `ContainerRuntimeRequirementTest#requiresContainerRuntime`（プロパティが true） [Unit]
- C06: `ContainerRuntimeRequirementTest#requiresContainerRuntime`（大文字の TRUE） [Unit]
- C07: `ContainerRuntimeRequirementTest#requiresContainerRuntime`（どちらも無し） [Unit]
- C08: `ContainerRuntimeRequirementTest#requiresContainerRuntime`（false と空） [Unit]
- C09: `ContainerRuntimeRequirementTest#abortsWithWarningLocally` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた（2巡目 段3）: もとの `targetdb/testsupport/ContainerRuntimeCheckTest`（targetdb.md の表「ContainerRuntimeCheck」の8列）と `internaldb/testsupport/InternalDbPostgresRuntimeCheckTest`（internaldb.md の表「InternalDbPostgresRuntimeCheck」の9列）は、どちらも `ContainerRuntimeRequirement` に判定を任せる薄い拡張を、同じ4つの形で確かめていた。包む型を引数にした1つのテストにし、2つの表の入力を合わせたもの（入力の和）を、どちらの包む型にも当てる。CI だけが true の入力（C04）は、もとは内部DB の側だけにあった（対象DB の側は段3で同じ値の読み方の代表に絞って外していた入力が戻る）。包む型ごとの飛ばしたときの文とロガーは C09 が包む型ごとに確かめる。どちらの表の確かめも減らしていない。拡張の判定の口（`decide`・`requiresContainerRuntime`）は、このテストから呼ぶために公開にした（テストの部品の変更。本体は変えていない）。
- 重複候補: なし。C07 と C08 は同じ結果（false）だが、値が無い場合と false・空の場合で同値クラスが違う。
- `testsupport/` の下にあるが、本物のテストのため表にした。決まり（コンテナの実行環境が無いときに警告して飛ばす・CI と結合テストを絞る指定では飛ばさない）を確かめる。

### MaskingTraceInterceptor（引数と戻り値を宣言の型で一律に伏せる）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ TraceAspect が作る追跡の部品で、対象に見立てたクラスのメソッドを呼ぶ（TRACE） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 判断の関数（`render`）を直接呼ぶ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[宣言の型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ プリミティブ（int・boolean・char・double。戻り値は long） | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 包む型（Long・Boolean・Character・Integer） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 列挙（文字列化を上書きした本体つきの定数） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.4 | └ String |  |  |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.5 | └ record（文字列化を呼ぶと失敗する） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ List・Map・Optional |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ Object（中身が Integer・本体つきの列挙の定数） |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |
| IN | IN-2.8 | └ 配列（String[]）・無名のクラス（宣言は Runnable） |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 宣言の数より多い引数（宣言の無い位置） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ null（引数と戻り値） |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ 戻り値が void |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[そのまま出るもの]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ プリミティブと包む型の値が、そのままの文字で出る | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 宣言が列挙なら名前で出て、列挙の文字列化は使わない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ null は null、void の戻り値は void と出る |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[伏せるもの]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 値の実際のクラスの単純名と `[***]` で出る（String・record・ArrayList・HashMap・Optional・Integer・String[]） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 宣言が Object なら、中身が Integer・列挙でも伏せる |  |  | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |
| OU | OU-2.3 | └ 単純名が空（無名のクラス・本体つきの列挙の定数）なら、宣言の型の単純名で出る |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-2.4 | └ 伏せる値の文字列化（toString）を呼ばない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 宣言の無い位置の引数は Object として伏せる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ 値（数の 12345 など）がどの行にも出ない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `MaskingTraceInterceptorTest.KeptValues#primitives` [Unit]
- C02: `MaskingTraceInterceptorTest.KeptValues#wrappers` [Unit]
- C03: `MaskingTraceInterceptorTest.KeptValues#enums` [Unit]
- C04: `MaskingTraceInterceptorTest.KeptValues#nullAndVoid`（null の引数と戻り値） [Unit]
- C05: `MaskingTraceInterceptorTest.KeptValues#nullAndVoid`（すべて null の引数と void の戻り値） [Unit]
- C06: `MaskingTraceInterceptorTest.MaskedValues#strings` [Unit]
- C07: `MaskingTraceInterceptorTest.MaskedValues#records` [Unit]
- C08: `MaskingTraceInterceptorTest.MaskedValues#containers` [Unit]
- C09: `MaskingTraceInterceptorTest.MaskedValues#objects` [Unit]
- C10: `MaskingTraceInterceptorTest.MaskedValues#extraArgument` [Unit]
- C11: `MaskingTraceInterceptorTest.MaskedValues#render`（宣言が String で null） [Unit]
- C12: `MaskingTraceInterceptorTest.MaskedValues#render`（宣言が Object で Integer） [Unit]
- C13: `MaskingTraceInterceptorTest.MaskedValues#render`（宣言が int） [Unit]
- C14: `MaskingTraceInterceptorTest.MaskedValues#render`（宣言が Object で本体つきの列挙の定数） [Unit]
- C15: `MaskingTraceInterceptorTest.MaskedValues#render`（宣言が Enum で本体つきの列挙の定数） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 足した（3巡目 伏せ字）: 追跡の引数と戻り値を宣言の型で一律に伏せる部品の判断の分岐を、すべて通す単体テスト。例外の出し方と行の排他の失敗の扱いが変わらないことは、表「メソッドの呼び出しの追跡」の C14・C15 に置いた。
- 重複候補: C12 は C09 の Integer の場合を、C14 は C03 の Object の場合を、判断の関数で直接見る（部品を通すか、関数を直接呼ぶかの違い）。C11〜C15 は分岐の網羅（JaCoCo の分岐）のための列で、小さいため残してよい。
- 1つのメソッド（`#nullAndVoid`・`#render`）の中の独立した入力の組は、列を分けた。
- 秘密・個人の値の漏れの確かめのため、消す候補にしない。

### Spring MVC の本文のログ（application.yaml の OFF）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[org.springframework.web のロガーの水準]** |  |  |
| IN | IN-1.1 | └ TRACE | ◯ |  |
| IN | IN-1.2 | └ DEBUG |  | ◯ |
| IN | IN-2 | **[流す操作]** |  |  |
| IN | IN-2.1 | └ ログイン（本文にメールアドレスとパスワード）・グループの作成（文字列化を上書きしない record の本文に目印の名前）・詳細・表示の設定の保存と読み取り（本文に目印の氏名） | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |
| OU | OU-1.1 | └ 状態コードが期待どおりで、詳細と表示の設定の応答の本文に目印の名前と氏名が載る（本文を値が通る） | ◯ | ◯ |
| OU | OU-2 | **[ログ]** |  |  |
| OU | OU-2.1 | └ DispatcherServlet のその水準の行が出ている（確かめになっている） | ◯ | ◯ |
| OU | OU-2.2 | └ 目印（メールアドレス・グループの名前・氏名）・パスワード・アクセストークンがログに出ない | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `SpringWebBodyLogIT#noBodyValueInTheLog`（TRACE） [IT]（3巡目 伏せ字で足した）
- C02: `SpringWebBodyLogIT#noBodyValueInTheLog`（DEBUG） [IT]（同上）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 足した（3巡目 伏せ字）: Spring MVC が本文と引数を文字列にして出すロガー（`RequestResponseBodyMethodProcessor`・`HttpEntityMethodProcessor`・`HandlerMethod`）を `application.yaml` で OFF に固定したことの確かめ。OFF を外すと、グループの作成の本文（`Read … to [GroupNameRequest[name=…]]`）・引数（`Arguments: [...]`）・応答（`Writing [GroupResponse[…]]`・`Writing [GroupDetailResponse[…]]`）に目印が出て落ちることを一度試した（試した後に戻した）。
- 要求の道の問い合わせの部分（`?q=` など）は本文ではないため、この表では確かめない（DispatcherServlet の DEBUG・TRACE の行に出る。3巡目 伏せ字の報告を参照）。
- 重複候補: 無い（C01 と C02 は `@EnumSource` の水準だけが違う。DEBUG は本文を 100 文字で切り、TRACE は全部を出すため、別の列として残す）。
