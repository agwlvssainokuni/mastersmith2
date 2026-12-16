# 全体の設定（config）のテストの PCL

`backend/src/test/java/cherry/mastersmith/config/` の下のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `config/DataSourcePoolIT.java` | IT |
| `config/ExposureIT.java` | IT（段4で、もとの `SecurityHeadersIT`・`StaticIconAssetsIT` を組 `SecurityHeaders`・`StaticIconAssets` に、本文の上限の確かめを組 `RequestBodyLimit` にまとめた。`@Nested`。2巡目 段1で、もとの `dsl.DslSchemaPublicationIT` を組 `DslSchemaPublication` にした。その列は dsl.md の JSON Schema の公開の表に置く） |
| `config/H2CompactThreadsTest.java` | Unit |
| `config/H2CompactionByPoolSuspensionIT.java` | IT |
| `config/H2DefragOnCloseTest.java` | Unit（本物の H2 のファイルの DB を使う） |
| `config/HikariJmxSettingsTest.java` | Unit |
| `config/SecurityExtensionIT.java` | IT |

パスは `backend/src/test/java/cherry/mastersmith/` からの相対です。

## 表の目次

1. 公開の範囲と画面の配信（Actuator・H2 の管理の画面・SPA の戻り先・アイコン）（11 列）
2. 要求の本文の上限（起動したアプリ）（3 列）
3. 応答のセキュリティのヘッダーとセッション（7 列）
4. セキュリティの決まりの差し込み口（SecurityRuleContributor・ApiDefaultAccess）（3 列）
5. 内部DB の接続プール（HikariCP の上限と MBean の設定）（5 列）
6. 内部DB（H2）の詰め直し（DEFRAG_ALWAYS・compactThreads・プールの一時停止）（6 列）

## 重複候補の要約

- 全体で 6 枚の表・41 列（段3で 8 列を消した。前は 49 列）。重複が疑われる列の組は 10 組だった。
- 段3（重複を消す）で消したもの: `H2DefragOnCloseTest#defaultUrlSetsDefragAlways` と `HikariJmxSettingsTest#poolNameAndDefragAlways`（`application.yaml` の既定の接続先の `DEFRAG_ALWAYS=TRUE` は `DatabasePersistenceIT#defaultDatasourceIsEmbeddedFileDatabase`（common.md）が全体の一致で、プールの名前は `DataSourcePoolIT#defaultMaximumPoolSizeIs30` が起動したアプリで確かめる）、`ExposureIT#payloadTooLargeWithContentLength`（`SecurityHeadersIT#headersOnPayloadTooLarge` が同じ要求を送る）、`SecurityHeadersIT#noSessionCookie`（同じクラスの `headersOnEveryResponse` が同じ道で Set-Cookie の無いことを確かめる）。
- 残したもの: 本文の上限の 413 の IT（分割の送信・上限ちょうど・ヘッダーつきの Content-Length）は、`RequestSizeLimitFilterTest`（common.md）と同じ組だが、上限の値（1MiB）の結び付けとフィルターの登録を確かめるため残した（まとめる候補）。段4でも残した（まとめない）: 層が違い（単体と、Tomcat と Spring の配線を通す IT）、どちらも他方に含まれない。config のパッケージは、単体だけでは通らない部品（結合テストでだけ通る）があり、分岐の余裕も小さいため、結合テストを消す・絞る形はとらなかった。
- 段4（重複をまとめる）で、同じ起動の構成（公開の試しの API あり）の3つのクラス（`ExposureIT`・`SecurityHeadersIT`・`StaticIconAssetsIT`）を `ExposureIT` の1つにし、応答のヘッダーとアイコンの素材の確かめを組（`@Nested`）にした（文脈の起動が3回から1回になった）。上限を超えた本文の 413 の2つ（もとの `SecurityHeadersIT#headersOnPayloadTooLarge`（Content-Length つき）と `ExposureIT#payloadTooLargeChunked`（分割の送信））は、送り方だけが違う同じ形のため、組 `RequestBodyLimit` の1つの表（`#payloadTooLarge`、`@MethodSource` の2つの行）にし、分割の送信の行にもセキュリティのヘッダーと no-store の確かめが加わった。流れるケースの数は変わらない（列は消していない）。ほかのまとめる候補は、層が違う組・片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）のため、各表の変換メモに「残した（まとめない）」と理由を書いた。
- セキュリティの決まりの差し込み口の起動の失敗（順の重なり・既定のアクセスの2つ）は、`SecurityExtensionValidatorTest`（common.md）と `SecurityExtensionIT` の2組が同じ組。IT は Spring の部品を集める配線の確かめのため、まとめる候補。段4でも残した（まとめない）: 層が違い、どちらも他方に含まれない（表の変換メモを参照）。2巡目 段1で、IT の側（`SecurityExtensionIT` の起動の失敗の2つと、決まりを足さない構成の 401 の確かめ）を消した（表の変換メモ）。
- `X-Content-Type-Options`・`Cache-Control` の確かめは `SecurityHeadersIT` と `StaticIconAssetsIT`（段4の後は `ExposureIT` の組 `SecurityHeaders`・`StaticIconAssets`）で重なる（対象の道が違うため、重複は弱い）。

## 表

### 公開の範囲と画面の配信（Actuator・H2 の管理の画面・SPA の戻り先・アイコン）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求の道（ログインなし）]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ **health 以外の Actuator** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.1 | 　└ /actuator/env | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.2 | 　└ /actuator/configprops |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.3 | 　└ /actuator/heapdump |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.1.4 | 　└ /actuator/metrics |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.1.5 | 　└ /actuator |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ /h2-console |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 画面の道を直接開く（/admin/users/42） |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 存在しない API の道（/api/users/42） |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ /favicon.ico |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ /favicon.svg |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 無い素材の道（/missing-icon.ico） |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 404 NOT_FOUND のエラー応答 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 画面の入口（index.html）が 200 で返る |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |
| OU | OU-1.3 | └ H2 の管理の画面でない |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ Content-Type が text/html |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-1.5 | └ 本文が index.html でない |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 200 で Content-Type が image/ で、本文が HTML でない |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.7 | └ Content-Type が image/svg+xml |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ X-Content-Type-Options が nosniff で、Cache-Control が no-cache だけ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `ExposureIT#actuatorEndpointsNotExposed`（/actuator/env） [IT]
- C02: `ExposureIT#actuatorEndpointsNotExposed`（/actuator/configprops） [IT]
- C03: `ExposureIT#actuatorEndpointsNotExposed`（/actuator/heapdump） [IT]
- C04: `ExposureIT#actuatorEndpointsNotExposed`（/actuator/metrics） [IT]
- C05: `ExposureIT#actuatorEndpointsNotExposed`（/actuator） [IT]
- C06: `ExposureIT#noH2Console` [IT]
- C07: `ExposureIT#screenUrlsReturnIndex` [IT]
- C08: `ExposureIT#unknownApiIsNotIndex` [IT]
- C09: `ExposureIT.StaticIconAssets#faviconIcoIsServedAsImage` [IT]
- C10: `ExposureIT.StaticIconAssets#faviconSvgIsServedAsSvg` [IT]
- C11: `ExposureIT.StaticIconAssets#missingAssetFallsBackToIndexHtml` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 と C10 は、C10 が C09 の確かめ（`assertServedAsImage`）をすべて含み、Content-Type の種類だけを足す。対象のファイルが違う（ico と svg）ため重複ではない。
- C08（存在しない API が 404）は `ErrorResponseIT#unknownApi`（common.md の4xx の表の C13）と同じ組に近い（どちらも存在しない API への要求で 404 NOT_FOUND）。C08 は「index.html に落ちない」ことを確かめる目的のため、OU が1つ違う。
- C06 と C07 と C11 は同じ OU（画面の入口に落ちる）を、道の種類を変えて見る。


### 要求の本文の上限（起動したアプリ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[要求（ログインなしの /api/anything への POST）]** |  |  |  |
| IN | IN-1.1 | └ Content-Length つきで上限＋1 |  |  | ◯ |
| IN | IN-1.2 | └ 分割の送信で上限＋1 | ◯ |  |  |
| IN | IN-1.3 | └ 上限ちょうど |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |
| OU | OU-1.1 | └ 413 PAYLOAD_TOO_LARGE | ◯ |  | ◯ |
| OU | OU-1.2 | └ 413 でない（上限の確かめを通る） |  | ◯ |  |
| OU | OU-1.3 | └ セキュリティのヘッダーと Cache-Control の no-store を持つ | ◯ |  | ◯ |

#### 2. 列とテストの対応表
- C02: `ExposureIT.RequestBodyLimit#payloadTooLarge`（chunked） [IT]
- C03: `ExposureIT.RequestBodyLimit#bodyAtLimitAccepted` [IT]
- C04: `ExposureIT.RequestBodyLimit#payloadTooLarge`（with Content-Length） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01（`ExposureIT#payloadTooLargeWithContentLength`）（残す側は C04）。同じ起動の構成（公開の試しの API あり）で、同じ要求（ログインなしの /api/anything へ Content-Length つきの上限＋1 の POST）を送り、C04 は 413・code に加えてヘッダーも確かめる。
- 残した（まとめない）: C04・C02・C03 は `RequestSizeLimitFilterTest#contentLengthOverLimitRejected`・`#chunkedOverLimitRejected`・`#contentLengthAtLimitPasses`（common.md の本文の上限の表の C02・C04・C01）と同じ組。IT は上限の値（1MiB）の結び付けとフィルターの登録を確かめるため価値がある（まとめる候補）。 段4の理由: 層が違い（単体と、Tomcat と Spring の配線を通す IT）、どちらも他方に含まれない。config のパッケージは結合テストでだけ通る部品を持つため、IT の側を消す・絞る形はとらなかった。
- まとめた: 段4で、C04（もとの `SecurityHeadersIT#headersOnPayloadTooLarge`。Content-Length つき）と C02（もとの `ExposureIT#payloadTooLargeChunked`。分割の送信）を、送り方だけが違う同じ形のため1つの表（`ExposureIT.RequestBodyLimit#payloadTooLarge`、`@MethodSource` の2つの行）にした。C02 の行にも、C04 が見ていたセキュリティのヘッダーと no-store の確かめ（OU-1.3）が加わった。C03（上限ちょうど）は結果が違う（413 でない）ため、同じ組の別のテストとして残した。


### 応答のセキュリティのヘッダーとセッション

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答の種類（ログインなし）]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 説明ページ（/api/problems/not-found） | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ API のエラー応答（/api/no-such-api） |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 画面の入口（/） |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 画面の道（/admin/users） |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ ヘルス（/actuator/health） |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ ハッシュつきの画面のファイル（/assets/...） |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ フィルターでの 413 の拒否 |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 決まった状態コード | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ CSP（決まった値）・X-Content-Type-Options・X-Frame-Options・Referrer-Policy を持ち、HSTS を持たない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ Set-Cookie を持たない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.4 | └ Cache-Control が no-store だけ | ◯ | ◯ |  |  | ◯ |  | ◯ |
| OU | OU-1.5 | └ Cache-Control が no-cache だけ |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.6 | └ Cache-Control が public・1年・immutable だけ |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `ExposureIT.SecurityHeaders#headersOnEveryResponse`（説明ページ） [IT]
- C02: `ExposureIT.SecurityHeaders#headersOnEveryResponse`（API のエラー応答） [IT]
- C03: `ExposureIT.SecurityHeaders#headersOnEveryResponse`（画面の入口） [IT]
- C04: `ExposureIT.SecurityHeaders#headersOnEveryResponse`（画面の道） [IT]
- C05: `ExposureIT.SecurityHeaders#headersOnEveryResponse`（ヘルス） [IT]
- C06: `ExposureIT.SecurityHeaders#headersOnEveryResponse`（画面のファイル） [IT]
- C07: `ExposureIT.RequestBodyLimit#payloadTooLarge`（with Content-Length） [IT] — 本文の上限の表の C04 と同じ行

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（段3）: C08〜C11（`SecurityHeadersIT#noSessionCookie`）（残す側は C03・C02・C05・C01）。同じ道に同じ GET を送り、`assertSecurityHeaders` が Set-Cookie の無いことも確かめる（`noSessionCookie` は名前は「くり返しの要求」だが、道ごとに1回ずつしか送っていなかった）。
- C05 の Cache-Control は `HealthEndpointIT#noStore`（common.md）と同じ組だった。段3で `noStore` を消した（C05 は同じ要求で no-store だけであることを見るため、`noStore` の `contains` を含む）。C01・C02・C03・C04・C06 の Cache-Control は `CacheControlFilterTest`（common.md）と同じ組を IT で見る（フィルターの登録の確かめの価値がある）。
- C01 の CSP は `ProblemTypePageIT#cspPresent`（common.md の説明ページの表の C17・C18）と同じ道。ここは決まった値の全体を見るため、`cspPresent` は C01 に包まれる（`cspPresent` は消す候補。ただし HTML を求める Accept の場合は C01 に無い）。段3では残した（HTML を求める Accept の場合は C01 に無く、common.md の側の変換メモに [要確認] があり、説明ページの道は common.error.service の登録簿を通るため）。2巡目 段3で `cspPresent` を消した。CSP は `SecurityConfig` の headers が Accept と道によらずすべての応答に付け（説明ページの HTML と JSON は同じ要求の流れで、ヘッダーは登録簿ではなくセキュリティのフィルターが付ける）、HTML の応答の CSP は C03・C04（画面の入口と画面の道）が同じ全体を確かめる。`AppearanceApiIT#anonymousAnswerCarriesTheCommonHeaders`（appearance.md）も、ログインなしの `/api` の応答として C01・C02 に含まれるため消した。


### セキュリティの決まりの差し込み口（SecurityRuleContributor・ApiDefaultAccess）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[構成]** |  |  |  |
| IN | IN-1.2 | └ 順 100 と 200 の決まりを足す部品 | ◯ | ◯ | ◯ |
| IN | IN-2 | **[要求（ログインなし）]** |  |  |  |
| IN | IN-2.1 | └ 公開の一覧に無い試しの API（数の値） | ◯ |  |  |
| IN | IN-2.2 | └ 公開の一覧に無い試しの API（業務） | ◯ |  |  |
| IN | IN-2.4 | └ ヘルス |  | ◯ |  |
| IN | IN-2.5 | └ 説明ページ |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ 401 | ◯ |  |  |
| OU | OU-1.2 | └ 部品が順の小さい順に適用され、先の決まり（数の値の API を公開）が勝って 200 | ◯ |  |  |
| OU | OU-1.3 | └ 200（U1 の公開の決まりが先に効く） |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C04: `SecurityExtensionIT#appliedInOrder` [IT] — 数の値の API の 200 と業務の API の 401 を1列にした（2巡目 段1で、入れ子の組 `WithContributors` をクラスの本体にした）
- C05: `SecurityExtensionIT#publicRulesFirst`（ヘルス） [IT]（同上）
- C06: `SecurityExtensionIT#publicRulesFirst`（説明ページ） [IT]（同上）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段1）: C07（`#duplicateOrderFails`）・C08（`#twoDefaultAccessesFail`）は、`SecurityExtensionValidatorTest#duplicateOrderFails`（common.md の C02）・`#twoDefaultAccessesFail`（common.md の C06）に含まれる。判定は `SecurityExtensionValidator#sortedContributors`・`#singleDefaultAccess` だけで、`SecurityConfig#securityFilterChain` がそれを条件なしで呼び、結果をそのまま使う（呼び出しを外せば、並びの順に頼る C04 などが気づく）。C07・C08 はアプリを起動して失敗させる確かめで、2回の起動をしていた。
- 消した（2巡目 段1）: C01〜C03（`#apiRequiresLoginWithU3`。U3 の既定のアクセスで公開の一覧に無い `/api/**` がログインなしで 401）は、`access.web.ApiDefaultAccessIT#everyOtherApiRequiresLogin`（同じ構成・同じ道の `/api/test-fixture/number`・`/api/no-such-api` などを、401 と `code` まで確かめる）に含まれる。判定は `SecurityConfig#securityFilterChain` の `/api/**` の `authenticated()` の1か所（業務の試しの API も同じ枝）。C01〜C03 のための文脈（決まりを足さない構成）も無くなった。認証の失敗の確かめ（API ごとの 401 の表）は `ApiAccessConsistencyIT`（architecture.md）と `ApiDefaultAccessIT` が受け持つ。
- C05・C06 の 200 は `HealthEndpointIT`・`ProblemTypePageIT`（common.md）でも見るが、ここは決まりを足した構成での順の確かめのため、別の価値がある。


### 内部DB の接続プール（HikariCP の上限と MBean の設定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み方]** |  |  |  |  |  |
| IN | IN-1.1 | └ アプリを起動する |  | ◯ |  |  |  |
| IN | IN-1.2 | └ application.yaml を読むだけ | ◯ |  | ◯ |  |  |
| IN | IN-1.3 | └ テスト用の補助（MBean の登録を切る）を通す |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[設定]** |  |  |  |  |  |
| IN | IN-2.1 | └ 既定（上限の環境変数なし） |  | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 上限の環境変数の名前で 12 を与える | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 補助を切る設定 |  |  |  |  | ◯ |
| OU | OU-1 | **[プール]** |  |  |  |  |  |
| OU | OU-1.1 | └ プールの名前が mastersmith-db |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 上限が 30 |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 接続を借りる待ちの上限が 5 秒 |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 上限が 12 | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 30 本を同時に借りられ、すべて使え、使用中が 30 |  | ◯ |  |  |  |
| OU | OU-2 | **[MBean]** |  |  |  |  |  |
| OU | OU-2.1 | └ MBean を登録し、一時停止を許す |  |  | ◯ |  |  |
| OU | OU-2.2 | └ テストの既定で MBean の登録が無効 |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 補助を切ると、アプリの設定（登録する）のまま |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C02: `HikariJmxSettingsTest#maximumPoolSizeCanBeOverridden` [Unit]（2巡目 段1で、アプリを起動していた `DataSourcePoolIT#maximumPoolSizeCanBeOverridden` を、application.yaml の値の置き換えの確かめにして移した）
- C03: `DataSourcePoolIT#defaultPoolHands30ConnectionsAtOnce` [IT]（2巡目 段1で、C01 の確かめを足した）
- C04: `HikariJmxSettingsTest#registersMbeansAndAllowsSuspension` [Unit]
- C06: `HikariJmxSettingsTest#testFixtureDisablesMbeansByDefault` [Unit]
- C07: `HikariJmxSettingsTest#testFixtureCanBeSwitchedOff` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05（`HikariJmxSettingsTest#poolNameAndDefragAlways` のプールの名前の部分。DEFRAG_ALWAYS の部分は下の詰め直しの表で消した）（残す側は C01）。テストの設定はプールの名前を上書きしないため、C01 の起動した後の名前は application.yaml の値そのもの。C01 と C03 はどちらも既定の上限 30 を見る（C03 は実際に借りる）。C03 が C01 の上限の確かめを包む（まとめる候補）。段4でも残した（まとめない）: C01 はプールの名前と待ちの上限も見るため C03 に含まれず、C01 の上限の確かめだけを外して絞る形は確かめる中身が減る（共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではない）。
- まとめた（2巡目 段1）: C01（`#defaultMaximumPoolSizeIs30`）の確かめ（プールの名前・上限 30・借りる待ち 5 秒）を、同じ入力（既定の起動）の C03 に足して、C01 を消した。C02 は、上限が `application.yaml` の `${MASTERSMITH_DB_MAXIMUM_POOL_SIZE:30}` で決まるため、同じ名前の値を与えたときの置き換え（12）と、与えないときの既定（30）を、アプリを起動せずに確かめる形にした（置き換えた値が Hikari に渡ることは、同じ設定の既定の値を C03 が起動したアプリで確かめる）。アプリの起動が3回から1回になる。
- `FilterExceptionErrorLogIT`（common.md）はプールを1本にして尽きた場合を確かめる（設定を変える側の確かめのため、ここの組とは重ならない）。


### 内部DB（H2）の詰め直し（DEFRAG_ALWAYS・compactThreads・プールの一時停止）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み方・層]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ テストの JVM のシステムの値を読む | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ Spring を起動せず、H2 のファイルの DB を直接開く |  | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ アプリを起動し、プールの MBean を操作する |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[条件]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 1本の接続を開いたまま大きな本文の行を足しては古い行を消し、閉じて開き直す（DEFRAG_ALWAYS あり） |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 同じ操作（DEFRAG_ALWAYS なし） |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ DSL の投入と適用を重ね、一時停止・接続の破棄・0本を待つ・再開 |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 一時停止の間に DB を要る処理を呼び、その後に再開 |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 一時停止の前に借りた接続を持ったまま、一時停止と接続の破棄 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[設定]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 詰め直しのスレッドが1本 | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ プールの MBean が登録される |  |  |  | ◯ |  |  |
| OU | OU-2 | **[ファイルの大きさ]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 閉じた後と開き直した後が、残る本文に近い大きさに縮む |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 閉じた後も開き直した後も、消した行の場所を持ったまま |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 接続が開いている間は伸び、CHECKPOINT でも縮まない |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 0本になった後に上限の内まで縮み、残る本文の識別（SHA-256）が一致する |  |  |  | ◯ |  |  |
| OU | OU-3 | **[プールの振る舞い]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 処理が再開を待ち、再開の後に成功する |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ 借りた接続だけが残って使え、返すと閉じて0本になり、再開の後に読める |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `H2CompactThreadsTest#compactThreadsIsOne` [Unit]
- C02: `H2DefragOnCloseTest#shrinksWithDefragAlways` [Unit]
- C03: `H2DefragOnCloseTest#keepsDeletedSpaceWithoutDefragAlways` [Unit]
- C06: `H2CompactionByPoolSuspensionIT#growsWhileOpenAndShrinksAfterPoolCompaction` [IT] — 伸ばす・詰め直す・読み直す一連の流れのため1列にした
- C07: `H2CompactionByPoolSuspensionIT#requestWaitsWhileSuspendedAndSucceedsAfterResume` [IT]
- C08: `H2CompactionByPoolSuspensionIT#borrowedConnectionIsClosedOnReturn` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`H2DefragOnCloseTest#defaultUrlSetsDefragAlways`）と C05（`HikariJmxSettingsTest#poolNameAndDefragAlways` の DEFRAG_ALWAYS の部分）（残す側は `DatabasePersistenceIT#defaultDatasourceIsEmbeddedFileDatabase`（common.md の内部DB の表の C01））。どれも application.yaml を読むだけで同じ値（spring.datasource.url）を見て、残す側は接続先の全体（ファイルの H2 と DEFRAG_ALWAYS=TRUE）を一致で確かめる。表から「application.yaml を読むだけ」の読み方（IN-1.3）と、既定の接続先の行（OU-1.2・OU-1.3）を外した。
- C02 と C06 は、どちらも DEFRAG_ALWAYS で閉じたときに縮むことを見る（C02 は H2 を直接、C06 はアプリとプールの MBean を通す）。C06 は運用の道具と同じ手順の確かめのため価値がある（重複は弱い）。
- C06 は不具合の再現を含むテスト（不具合を直すときの再現テストの決まり）のため、消す候補にしない。
