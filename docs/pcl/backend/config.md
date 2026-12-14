# 全体の設定（config）のテストの PCL

`backend/src/test/java/cherry/mastersmith/config/` の下のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `config/DataSourcePoolIT.java` | IT |
| `config/ExposureIT.java` | IT |
| `config/H2CompactThreadsTest.java` | Unit |
| `config/H2CompactionByPoolSuspensionIT.java` | IT |
| `config/H2DefragOnCloseTest.java` | Unit（本物の H2 のファイルの DB を使う） |
| `config/HikariJmxSettingsTest.java` | Unit |
| `config/SecurityExtensionIT.java` | IT |
| `config/SecurityHeadersIT.java` | IT |
| `config/StaticIconAssetsIT.java` | IT |

パスは `backend/src/test/java/cherry/mastersmith/` からの相対です。

## 表の目次

1. 公開の範囲と画面の配信（Actuator・H2 の管理の画面・SPA の戻り先・アイコン）（11 列）
2. 要求の本文の上限（起動したアプリ）（4 列）
3. 応答のセキュリティのヘッダーとセッション（11 列）
4. セキュリティの決まりの差し込み口（SecurityRuleContributor・ApiDefaultAccess）（8 列）
5. 内部DB の接続プール（HikariCP の上限と MBean の設定）（7 列）
6. 内部DB（H2）の詰め直し（DEFRAG_ALWAYS・compactThreads・プールの一時停止）（8 列）

## 重複候補の要約

- 全体で 6 枚の表・49 列。重複が疑われる列の組は 10 組。
- いちばんはっきりしたもの: `application.yaml` の既定の接続先に `DEFRAG_ALWAYS=TRUE` が付くことを、`H2DefragOnCloseTest#defaultUrlSetsDefragAlways`・`HikariJmxSettingsTest#poolNameAndDefragAlways`・`DatabasePersistenceIT#defaultDatasourceIsEmbeddedFileDatabase`（common.md）の3つが同じ読み方（設定のファイルを読むだけ）で確かめている。どれか1つに寄せられる（消す候補は2つ）。
- 本文の上限の 413 は、`ExposureIT`（Content-Length・分割の送信）と `SecurityHeadersIT#headersOnPayloadTooLarge` が同じ要求を送り、`RequestSizeLimitFilterTest`（common.md）とも同じ組になる。IT は配線を確かめるため価値があるが、IT の中の2本は1本にまとめられる。
- セキュリティの決まりの差し込み口の起動の失敗（順の重なり・既定のアクセスの2つ）は、`SecurityExtensionValidatorTest`（common.md）と `SecurityExtensionIT` の2組が同じ組。IT は Spring の部品を集める配線の確かめのため、まとめる候補。
- `X-Content-Type-Options`・`Cache-Control` の確かめは `SecurityHeadersIT` と `StaticIconAssetsIT` で重なる（対象の道が違うため、重複は弱い）。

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
- C09: `StaticIconAssetsIT#faviconIcoIsServedAsImage` [IT]
- C10: `StaticIconAssetsIT#faviconSvgIsServedAsSvg` [IT]
- C11: `StaticIconAssetsIT#missingAssetFallsBackToIndexHtml` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 と C10 は、C10 が C09 の確かめ（`assertServedAsImage`）をすべて含み、Content-Type の種類だけを足す。対象のファイルが違う（ico と svg）ため重複ではない。
- C08（存在しない API が 404）は `ErrorResponseIT#unknownApi`（common.md の4xx の表の C13）と同じ組に近い（どちらも存在しない API への要求で 404 NOT_FOUND）。C08 は「index.html に落ちない」ことを確かめる目的のため、OU が1つ違う。
- C06 と C07 と C11 は同じ OU（画面の入口に落ちる）を、道の種類を変えて見る。


### 要求の本文の上限（起動したアプリ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求（ログインなしの /api/anything への POST）]** |  |  |  |  |
| IN | IN-1.1 | └ Content-Length つきで上限＋1 | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ 分割の送信で上限＋1 |  | ◯ |  |  |
| IN | IN-1.3 | └ 上限ちょうど |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |
| OU | OU-1.1 | └ 413 PAYLOAD_TOO_LARGE | ◯ | ◯ |  | ◯ |
| OU | OU-1.2 | └ 413 でない（上限の確かめを通る） |  |  | ◯ |  |
| OU | OU-1.3 | └ セキュリティのヘッダーと Cache-Control の no-store を持つ |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ExposureIT#payloadTooLargeWithContentLength` [IT]
- C02: `ExposureIT#payloadTooLargeChunked` [IT]
- C03: `ExposureIT#bodyAtLimitAccepted` [IT]
- C04: `SecurityHeadersIT#headersOnPayloadTooLarge` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C04 は同じ要求（Content-Length つきの上限＋1）を送り、同じ結果（413 PAYLOAD_TOO_LARGE）を見る。C04 はヘッダーも見るため C01 を包む（同じ層のため C01 は消す候補）。
- C01・C02・C03 は `RequestSizeLimitFilterTest#contentLengthOverLimitRejected`・`#chunkedOverLimitRejected`・`#contentLengthAtLimitPasses`（common.md の本文の上限の表の C02・C04・C01）と同じ組。IT は上限の値（1MiB）の結び付けとフィルターの登録を確かめるため価値がある（まとめる候補）。


### 応答のセキュリティのヘッダーとセッション

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答の種類（ログインなし）]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 説明ページ（/api/problems/not-found） | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ API のエラー応答（/api/no-such-api） |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 画面の入口（/） |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 画面の道（/admin/users） |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ ヘルス（/actuator/health） |  |  |  |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ ハッシュつきの画面のファイル（/assets/...） |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.7 | └ フィルターでの 413 の拒否 |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 決まった状態コード | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ CSP（決まった値）・X-Content-Type-Options・X-Frame-Options・Referrer-Policy を持ち、HSTS を持たない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.3 | └ Set-Cookie を持たない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.4 | └ Cache-Control が no-store だけ | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ Cache-Control が no-cache だけ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ Cache-Control が public・1年・immutable だけ |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `SecurityHeadersIT#headersOnEveryResponse`（説明ページ） [IT]
- C02: `SecurityHeadersIT#headersOnEveryResponse`（API のエラー応答） [IT]
- C03: `SecurityHeadersIT#headersOnEveryResponse`（画面の入口） [IT]
- C04: `SecurityHeadersIT#headersOnEveryResponse`（画面の道） [IT]
- C05: `SecurityHeadersIT#headersOnEveryResponse`（ヘルス） [IT]
- C06: `SecurityHeadersIT#headersOnEveryResponse`（画面のファイル） [IT]
- C07: `SecurityHeadersIT#headersOnPayloadTooLarge` [IT]
- C08: `SecurityHeadersIT#noSessionCookie`（/） [IT]
- C09: `SecurityHeadersIT#noSessionCookie`（/api/no-such-api） [IT]
- C10: `SecurityHeadersIT#noSessionCookie`（/actuator/health） [IT]
- C11: `SecurityHeadersIT#noSessionCookie`（/api/problems/not-found） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08〜C11 は、C03・C02・C05・C01 と同じ道で Set-Cookie が無いことを見る（`assertSecurityHeaders` が Set-Cookie の無いことも確かめる）。C08〜C11 は C01〜C05 に包まれる（同じ層のため `noSessionCookie` は消す候補。名前は「くり返しの要求」だが、テストは1回ずつしか送らない）。
- C05 の Cache-Control は `HealthEndpointIT#noStore`（common.md）と同じ組。C01・C02・C03・C04・C06 の Cache-Control は `CacheControlFilterTest`（common.md）と同じ組を IT で見る（フィルターの登録の確かめの価値がある）。
- C01 の CSP は `ProblemTypePageIT#cspPresent`（common.md の説明ページの表の C17・C18）と同じ道。ここは決まった値の全体を見るため、`cspPresent` は C01 に包まれる（`cspPresent` は消す候補。ただし HTML を求める Accept の場合は C01 に無い）。


### セキュリティの決まりの差し込み口（SecurityRuleContributor・ApiDefaultAccess）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[構成]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ U3 の既定のアクセス（ログイン必須）だけ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 順 100 と 200 の決まりを足す部品 |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 順の重なる部品が2つ |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 既定のアクセスの部品が2つ |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[要求（ログインなし）]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 公開の一覧に無い試しの API（数の値） | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 公開の一覧に無い試しの API（業務） |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 存在しない API |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ ヘルス |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 説明ページ |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 起動するだけ |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 401 | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 部品が順の小さい順に適用され、先の決まり（数の値の API を公開）が勝って 200 |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 200（U1 の公開の決まりが先に効く） |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ 起動が失敗し、根の原因が IllegalStateException で重なった順を名指しする |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 起動が失敗し、根の原因が IllegalStateException で ApiDefaultAccess を名指しする |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `SecurityExtensionIT#apiRequiresLoginWithU3`（数の値の API） [IT]
- C02: `SecurityExtensionIT#apiRequiresLoginWithU3`（業務の API） [IT]
- C03: `SecurityExtensionIT#apiRequiresLoginWithU3`（存在しない API） [IT]
- C04: `SecurityExtensionIT.WithContributors#appliedInOrder` [IT] — 数の値の API の 200 と業務の API の 401 を1列にした
- C05: `SecurityExtensionIT.WithContributors#publicRulesFirst`（ヘルス） [IT]
- C06: `SecurityExtensionIT.WithContributors#publicRulesFirst`（説明ページ） [IT]
- C07: `SecurityExtensionIT#duplicateOrderFails` [IT]
- C08: `SecurityExtensionIT#twoDefaultAccessesFail` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07 は `SecurityExtensionValidatorTest#duplicateOrderFails`（common.md の C02）、C08 は `#twoDefaultAccessesFail`（common.md の C06）と同じ組。IT は Spring の部品を集めて起動を止める配線を確かめるため価値がある。名指しの文言の確かめは単体に任せてまとめられる（まとめる候補）。
- C01〜C03 は認証の失敗（401）の確かめのため、消す候補にしない。API ごとの 401 の表は `ApiAccessConsistencyIT`（architecture.md）が受け持つ。
- C05・C06 の 200 は `HealthEndpointIT`・`ProblemTypePageIT`（common.md）でも見るが、ここは決まりを足した構成での順の確かめのため、別の価値がある。


### 内部DB の接続プール（HikariCP の上限と MBean の設定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み方]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ アプリを起動する | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ application.yaml を読むだけ |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ テスト用の補助（MBean の登録を切る）を通す |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[設定]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 既定（上限の環境変数なし） | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 上限の環境変数の名前で 12 を渡す |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 補助を切る設定 |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[プール]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ プールの名前が mastersmith-db | ◯ |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 上限が 30 | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 接続を借りる待ちの上限が 5 秒 | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 上限が 12 |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 30 本を同時に借りられ、すべて使え、使用中が 30 |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[MBean]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ MBean を登録し、一時停止を許す |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ テストの既定で MBean の登録が無効 |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 補助を切ると、アプリの設定（登録する）のまま |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DataSourcePoolIT#defaultMaximumPoolSizeIs30` [IT]
- C02: `DataSourcePoolIT#maximumPoolSizeCanBeOverridden` [IT]
- C03: `DataSourcePoolIT#defaultPoolHands30ConnectionsAtOnce` [IT]
- C04: `HikariJmxSettingsTest#registersMbeansAndAllowsSuspension` [Unit]
- C05: `HikariJmxSettingsTest#poolNameAndDefragAlways`（プールの名前の部分） [Unit]
- C06: `HikariJmxSettingsTest#testFixtureDisablesMbeansByDefault` [Unit]
- C07: `HikariJmxSettingsTest#testFixtureCanBeSwitchedOff` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C05 は、プールの名前が mastersmith-db であることを、起動したアプリと設定のファイルで見る。C01 は起動した後の実際の値のため C05 を包む（C05 のプールの名前の確かめは消す候補）。C01 と C03 はどちらも既定の上限 30 を見る（C03 は実際に借りる）。C03 が C01 の上限の確かめを包む（まとめる候補）。
- `FilterExceptionErrorLogIT`（common.md）はプールを1本にして尽きた場合を確かめる（設定を変える側の確かめのため、ここの組とは重ならない）。


### 内部DB（H2）の詰め直し（DEFRAG_ALWAYS・compactThreads・プールの一時停止）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み方・層]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ テストの JVM のシステムの値を読む | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ Spring を起動せず、H2 のファイルの DB を直接開く |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ application.yaml を読むだけ |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ アプリを起動し、プールの MBean を操作する |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[条件]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 1本の接続を開いたまま大きな本文の行を足しては古い行を消し、閉じて開き直す（DEFRAG_ALWAYS あり） |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 同じ操作（DEFRAG_ALWAYS なし） |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ DSL の投入と適用を重ね、一時停止・接続の破棄・0本を待つ・再開 |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 一時停止の間に DB を要る処理を呼び、その後に再開 |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 一時停止の前に借りた接続を持ったまま、一時停止と接続の破棄 |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[設定]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 詰め直しのスレッドが1本 | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 既定の接続先に DEFRAG_ALWAYS=TRUE が付く |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ 既定の接続先がファイルの H2（./data/mastersmith） |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ プールの MBean が登録される |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[ファイルの大きさ]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 閉じた後と開き直した後が、残る本文に近い大きさに縮む |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 閉じた後も開き直した後も、消した行の場所を持ったまま |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 接続が開いている間は伸び、CHECKPOINT でも縮まない |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 0本になった後に上限の内まで縮み、残る本文の識別（SHA-256）が一致する |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[プールの振る舞い]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 処理が再開を待ち、再開の後に成功する |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ 借りた接続だけが残って使え、返すと閉じて0本になり、再開の後に読める |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `H2CompactThreadsTest#compactThreadsIsOne` [Unit]
- C02: `H2DefragOnCloseTest#shrinksWithDefragAlways` [Unit]
- C03: `H2DefragOnCloseTest#keepsDeletedSpaceWithoutDefragAlways` [Unit]
- C04: `H2DefragOnCloseTest#defaultUrlSetsDefragAlways` [Unit]
- C05: `HikariJmxSettingsTest#poolNameAndDefragAlways`（DEFRAG_ALWAYS の部分） [Unit]
- C06: `H2CompactionByPoolSuspensionIT#growsWhileOpenAndShrinksAfterPoolCompaction` [IT] — 伸ばす・詰め直す・読み直す一連の流れのため1列にした
- C07: `H2CompactionByPoolSuspensionIT#requestWaitsWhileSuspendedAndSucceedsAfterResume` [IT]
- C08: `H2CompactionByPoolSuspensionIT#borrowedConnectionIsClosedOnReturn` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C05 は、同じ読み方（application.yaml を読むだけ）で同じこと（既定の接続先に DEFRAG_ALWAYS=TRUE）を見る。`DatabasePersistenceIT#defaultDatasourceIsEmbeddedFileDatabase`（common.md の内部DB の表の C01）も接続先の文字の全体を一致で見るため、C04・C05 の両方を包む。3つのうち1つに寄せられる（C05 の DEFRAG_ALWAYS の行と C04 が消す候補）。
- C02 と C06 は、どちらも DEFRAG_ALWAYS で閉じたときに縮むことを見る（C02 は H2 を直接、C06 はアプリとプールの MBean を通す）。C06 は運用の道具と同じ手順の確かめのため価値がある（重複は弱い）。
- C06 は不具合の再現を含むテスト（不具合を直すときの再現テストの決まり）のため、消す候補にしない。
