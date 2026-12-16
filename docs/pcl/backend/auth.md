# 認証（auth）のテストの PCL

`backend/src/test/java/cherry/mastersmith/auth/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。ログイン・トークン・停止の確かめは、サービスの単体テストと API の結合テストを同じ表に並べています。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/auth/AuthBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/AuthProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/LockPolicyTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/LockViewTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/RefreshTokenValuesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/SecretTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/TokenAuthenticationExceptionTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/TokenExpiryTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/auth/postgres/PgAuthFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/AuthSchemaIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/LoginAttemptStateRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/LoginAttemptStateRepositoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/RefreshTokenRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/AccessTokenServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/AuthPropertiesDefaultsTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/AuthSettingsBindingTest.java` | [Unit]（2巡目 段1で、`AuthSettingsIT#defaults`・`#outOfRange` を、`application.yaml` を読ませた `ApplicationContextRunner` の設定の束ねに移した） |
| `backend/src/test/java/cherry/mastersmith/auth/service/AuthSettingsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/FailureResetPortIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/InitialAdminRescueListenerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LockAdministrationServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LoginCommandTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LoginConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LoginServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LogoutServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshTokenCleanupJobTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshTokenRevocationServiceIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshTokenRevocationServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/SigningKeyProviderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/SigningKeyStartupIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/TokenRefreshServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/AccessTokenApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/AccessTokenAuthenticationProviderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/AuthEventsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/ClientInfoTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/ConcurrentLoginAuditIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/LoginApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/LoginResponsePreferencesIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/LogoutApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/OriginVerifierTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/RefreshCookiesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/SuspendedUserAuthenticationIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/TokenApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/TokenAuthenticationEntryPointTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/WebSecretTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/ProblemTypeCatalogsTest.java` | [Unit]（段4で作った、機能をまたぐ問題の種類の表。もとの `AuthProblemTypesTest#bilingual` と `AuthProblemTypeCatalogTest` をまとめた。auth の行だけをこの PCL に置く） |
| `backend/src/test/java/cherry/mastersmith/common/error/web/ProblemTypePageIT.java` | [IT]（段4で、もとの `AuthProblemTypesIT` を表 `#featureProblemTypesArePublished` にまとめた。auth の行だけをこの PCL に置く） |

## 表の目次

1. AuthProblemTypes・AuthProblemTypeCatalog（認証の問題の種類）（9 列）
2. LockPolicy（ログインの失敗の数とロックの判定）（12 列）
3. LockView（一覧のロックの見え方）（12 列）
4. RefreshTokenValues（リフレッシュトークンの値の生成とハッシュ）（5 列）
5. 秘密・個人の値を持つ型（値の読み出しと null の拒否）（8 列）
6. TokenAuthenticationException・TokenFailureReason（トークンの認証の失敗）（9 列）
7. TokenExpiry（トークンの有効期限の判定）（6 列）
8. ClientInfoResolver（要求の送り手の情報）（4 列）
9. 認証の表（login_attempt_states・refresh_tokens）のスキーマ（5 列）
10. LoginAttemptStateRepository（行の排他の読み取り: lockForUpdate・tryLockForUpdate）（18 列）
11. LoginAttemptStateRepository（ダミーの行・明示の更新・作成・まとめての読み取り）（8 列）
12. RefreshTokenRepository（ハッシュでの探索・無効化・削除）（8 列）
13. LoginService（ログインの判定）（27 列）
14. ログインの API（POST /api/auth/login）（14 列）
15. トークンの更新（TokenRefreshService・POST /api/auth/session/refresh）（19 列）
16. ログアウト（LogoutService・POST /api/auth/session/logout）（14 列）
17. アクセストークンの発行と検証（AccessTokenService・保護された API の 401）（18 列）
18. アクセストークンの認証（AccessTokenAuthenticationProvider・保護された API の利用者）（11 列）
19. TokenAuthenticationEntryPoint（認証が要る要求の 401 の応答とログ）（8 列）
20. OriginVerifier（送り元の確かめ）（4 列）
21. RefreshCookies（リフレッシュトークンの Cookie）（6 列）
22. 利用停止中の利用者の認証の3つの入口（SuspendedUserAuthenticationIT）（7 列）
23. RefreshTokenRevocationService（利用者のリフレッシュトークンのまとめての無効化）（12 列）
24. RefreshTokenCleanupJob（期限切れのリフレッシュトークンの定期の削除）（3 列）
25. LockAdministrationService（利用者の管理に向けたロックの見え方と失敗の数の戻し）（20 列）
26. 署名鍵（SigningKeyProvider と起動）（9 列）
27. 認証の設定（AuthProperties の既定値と起動）（10 列）
28. InitialAdminRescueListener（初期管理者の救済の知らせの受け手）（3 列）
29. 認証の出来事（AuthenticationEvent の発行と監査の記録）（9 列）
30. 構造の決まり（auth の境界）（3 列）

## 重複候補の要約

この PCL 全体（30 枚の表・301 列。3巡目 伏せ字で、本体の型ごとの toString の上書きを外したため、秘密・個人の値を持つ型の表から文字列の形の3列を消し（表の名前を変えた）、機能ごとの漏えいのテスト `AuthSecretLeakIT` を消して `ApplicationSecretLeakIT`（architecture.md の「アプリ全体の漏えいの防止」）に任せたため、その表（3 列）を外し、移した確かめの2列をログインの API の表（C14）と RefreshTokenRevocationService の表（C12）に足した。前は 31 枚・305 列。2巡目 段3で構造の決まりの1列を消した）で、変換メモに「重複候補」として挙げた組は 68 件です（重複の無い表は 4 枚）。段3（重複を消す）で、そのうち 2 件の列を消し、2 件の列の一部（ログインの段）を消しました（下の「消した・残した」）。多くは「単体テストと結合テストで同じ組を見るが、結合テストに固有の価値がある」もので、決まりで必要なテスト（認証の失敗の場合・SecretLeakIT・性質ベースのテスト・Pg-IT・不具合の回帰）はまとめる候補にとどめています。段4（重複をまとめる）で、アプリをそれぞれ起こしていた3つの SecretLeakIT を `AuthSecretLeakIT` の組（`@Nested`）にまとめ（アプリの起動が3回から1回になった）、データだけが違う同じ形のテスト（`TokenAuthenticationExceptionTest` の2つ・`TokenExpiryTest` の2つ・`LoginServiceTest` の停止の4つ）を、それぞれ引数の組の表（`@ParameterizedTest`）にした。流れるケースの数は変わらない。問題の種類の表は、段4の別の担当が、機能をまたいで同じ形の確かめ（日英の文言・一覧が定義をそのまま返すこと・登録簿に重ならずに集まること）をルートのパッケージの `ProblemTypeCatalogsTest` の auth の行に、説明ページの IT（もとの `AuthProblemTypesIT`）を `ProblemTypePageIT#featureProblemTypesArePublished`（common）の行にまとめた（列は消していない。表の変換メモを参照）。各表の変換メモの「まとめる候補」40 件のうち 6 件をまとめ、ほかの 34 件は、片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）・層が違う組・同じ準備で別の確認事項を見る組・構造の検査・回帰のテストのため、各表の変換メモに「残した（まとめない）」と理由を書きました。目立つものは次のとおりです。

1. 消した: `LoginAttemptStateRepositoryIT#lockTimeout`（残す側は `#heldByAnotherConnectionThrowsValueFreeException`。どちらも行を持たれて約 3 秒で値を含まない例外になる同じ経路で、残す側は文言も見る）。
2. 同じ層・同じ準備: `LoginServiceTest#locks` と `#countsOnAfterResume`（有効な利用者・失敗 4・不一致でロック。後者は停止を経ていない）。`#mismatch`・`#eventFields`・`#barrierAfterRealUserLock` も同じ準備で、観点だけが違う。
3. 同じ規則の二重の構造の検査: `AuthBoundaryArchitectureTest#userDoesNotDependOnAuth`（と `#noDependencyOnAudit` の user の側）は `UserBoundaryArchitectureTest#dependsOnlyOnCommon` と同じ規則（境界のテストは決まりで足す方針のため、まとめる候補）。 段4でも残した（まとめない）: 段4では構造の検査（ArchUnit）に手を付けない。2巡目 段3で、依頼者の承認を得て `#userDoesNotDependOnAuth` を消した（`#noDependencyOnAudit` は変えていない）。
4. 3層で重なる確認: アクセストークンの期限の境界（`TokenExpiryTest`・`AccessTokenServiceTest`・`AccessTokenApiIT`）、リフレッシュトークンの同時の更新（`RefreshTokenRepositoryIT#concurrentRevoke`・`TokenRefreshServiceTest#lostRace`・`RefreshConcurrencyIT`）。
5. まとめた: 同じ流れの確かめが2つの SecretLeakIT にあった（もとの `AuthSecretLeakIT` と `AuthSuspensionSecretLeakIT`。ログイン・失敗・更新でログに秘密が出ない）。段4で、もとの `AuthLockTimeoutLeakIT` とあわせて `AuthSecretLeakIT` の組（`Flow`・`Suspension`・`LockTimeout`）にまとめ、初期管理者と TRACE を付けたアプリをクラスの始めに1つ起こして使い回す。TRACE の確かめは3つとも残した。 3巡目 伏せ字で `AuthSecretLeakIT` を消した。`Flow`・`Suspension` の主な流れは `ApplicationSecretLeakIT`（architecture.md）が root を TRACE にして受け持ち、移していなかった確かめは、`Suspension` の確かめ3（まとめての無効化の DEBUG の行のキー）を `RefreshTokenRevocationServiceIT#debugLineKeys` へ、`LockTimeout#traceLevel` を `LoginApiIT.LockTimeout#traceLevel` へ移した。
6. ログインの応答の user の6項目: `LoginApiIT#success` と `LoginResponsePreferencesIT#responsesCarryTheFourValues`（同じ層）。
7. 停止中の利用者の拒否: `SuspendedUserAuthenticationIT` の2つ（`#everyEntryRejects`（今は `#tokenEntriesRejectWithoutAudit`）と `#responsesAreIndistinguishable`）のログインの段を消した（残す側は `LoginApiIT#suspendedLoginsAreIndistinguishable` と `SuspendedUserAuthenticationIT#resumeAcceptsAgain`）。トークンの更新とアクセストークンの認証の段は、停止の判定の決まりの裏付けのため残した。残る2つと `LoginServiceTest` の停止の4列はまとめる候補。 段4で、`LoginServiceTest` の停止の4列（C13〜C15・C17）は、データ（パスワードの一致・失敗の数・ロック）だけが違う同じ形のため1つの表（`#suspendedUserIsRejected`）にまとめた。`SuspendedUserAuthenticationIT` の残る2つは残した（まとめない）: 同じ準備で別の確認事項を見るテストで、1つのメソッドにすると流れるケースの数が減るため。
8. 消した: `AuthLockTimeoutLeakIT#infoLevel`（残す側は同じクラスの `#traceLevel`。段4で `AuthSecretLeakIT.LockTimeout#traceLevel` にまとめた。本体にログの水準で分かれる経路は無く、TRACE の出力は INFO の行をすべて含む）（3巡目 伏せ字で `LoginApiIT.LockTimeout#traceLevel` へ移した）。
9. 残した: `LoginApiIT#success` の user の確かめ（`LoginResponsePreferencesIT#responsesCarryTheFourValues` と管理者の印の値が違う）。境界のテストの二重の規則（3.）は、全体の `ArchitectureTest` の規則に含まれないため残した。 段4でも残した（まとめない）: 管理者と一般の利用者で IN が違い、どちらも他方に含まれない。境界のテストは段4では手を付けない。
10. 移した（2巡目 段1）: 認証の設定の表の C05・C07〜C10（`AuthSettingsIT#defaults`・`#outOfRange`。アプリの起動5回）を、設定の束ねだけを行う単体テスト `AuthSettingsBindingTest` へ移した（列は消していない。起動が止まることは `hasFailed()` で見る）。

## 表

### AuthProblemTypes・AuthProblemTypeCatalog（認証の問題の種類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ AuthProblemTypes.all() の一覧 | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ AUTHENTICATION_FAILED の説明（英語） |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ カタログ（AuthProblemTypeCatalog）単独 |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.4 | └ 共通とすべての機能のカタログを並べた登録簿（ProblemTypeRegistry。アプリの起動時と同じ一覧） |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.5 | └ 説明ページの API（`GET /api/problems/<slug>`） |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[slug（IT の引数）]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ authentication-failed |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ authentication-required |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ refresh-failed |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.4 | └ origin-not-allowed |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[言語]** |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 既定（日本語） |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ Accept-Language が英語 |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[code と状態コード]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 4種類が決まった順で、code と状態コード（401・401・401・403）の組になる | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 説明ページの応答が 200 で、code と status が定義どおり |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[文言]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ すべての種類が日英の title・description・resolution を持つ |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ ログインの失敗の説明に、理由（ロック・存在しない）を含めない |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ 説明ページの title が日本語の決まった文言 |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.4 | └ 説明ページの title が英語の決まった文言 |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.5 | └ 説明ページの日本語の description にパス（/api/）が無く、英語に resolution がある |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.6 | └ どの文言にも値の差し込みの印（`{`・`%s`・`@`）が無い |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3 | **[カタログと登録簿]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ カタログが AuthProblemTypes.all() と同じ並びを返す |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ 登録簿が例外にならず（code・slug が共通とほかの機能の種類と重ならない）、共通の種類と auth の4種類（登録の順）をすべて持つ |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.3 | └ 4種類とも code と slug（code の小文字とハイフン。ORIGIN_NOT_ALLOWED の origin-not-allowed を含む）で引ける |   |   |   |   | ◯ |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `AuthProblemTypesTest#codesAndStatuses` [Unit]
- C02: `ProblemTypeCatalogsTest#textsInBothLanguages`（auth） [Unit]
- C03: `AuthProblemTypesTest#noReasonInFailure` [Unit]
- C04: `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（auth） [Unit]
- C05: `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（auth） [Unit]
- C06: `ProblemTypePageIT#featureProblemTypesArePublished`（authentication-failed） [IT] — 日本語と英語の2回の要求を1列にした
- C07: `ProblemTypePageIT#featureProblemTypesArePublished`（authentication-required） [IT]
- C08: `ProblemTypePageIT#featureProblemTypesArePublished`（refresh-failed） [IT]
- C09: `ProblemTypePageIT#featureProblemTypesArePublished`（origin-not-allowed） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01（Unit）と C06〜C09（IT）は code と状態コードの組が重なる。IT は説明ページの配線と日英の文言の中身まで確かめるため価値の差がある。C01 を残して IT の code・status の確認を外す必要はない（安い確認のため）。
- 残した（まとめない）: C02（全種類が日英の文言を持つ）と C06〜C09（日英の title の実際の文言）は一部が重なる。C02 は description・resolution も見るため、まとめる候補にとどめる。 段4の理由: 層が違い（Unit と IT）、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。それぞれは、機能をまたぐ同じ形の表にまとめた（下の「まとめた」）。
- C05 の「重ならない」は、段4の前は登録簿の件数（共通＋4）から読んでいた。段4の後は、すべての一覧を集めた登録簿が例外にならないことで確かめる（`ProblemTypeRegistry` は code・slug の重なりで IllegalStateException を投げる。`ProblemTypeRegistryTest`（common.md）が確かめる）。
- まとめた: 同じ形の「問題の種類」の表は access.md にもある（AccessProblemTypes）。機能ごとのカタログは決まり（team.md の Code Style）で必要なため、まとめる候補にもしない。段4で、機能ごとのカタログとその確かめは残したまま、機能ごとに同じ形だった C02（日英の文言）・C04（一覧が定義をそのまま返す）・C05（ほかの一覧と重ならない）を、ルートのパッケージの `ProblemTypeCatalogsTest` の3つの表（`@ParameterizedTest`。access・auth・businessdata・group・role・user・useradmin の一覧を引数の組にした）の auth の行にまとめた。C02 には、ほかの機能が持っていた確かめ（英語の description・resolution の日英・値の差し込みの印が無い（OU-2.6））が加わった。C06〜C09 は、同じ起動の構成で access の2行を確かめていたクラスとあわせて、`ProblemTypePageIT`（common）の表 `#featureProblemTypesArePublished` の行にまとめた（文脈の起動が3回から1回になった）。access の行と同じ確かめ（OU-2.5）が加わった。流れるケースの数は変わらない。code と状態コードの組（C01）と、ログインの失敗の説明に理由を含めない決まり（C03）は auth に固有の確かめとして `AuthProblemTypesTest` に残した。


### LockPolicy（ログインの失敗の数とロックの判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ロックなし・失敗の数が「しきい値−1」未満 | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ ロックなし・失敗の数が「しきい値−1」 |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ ロック中（解除の時刻の前） |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ 解除の時刻ちょうど・以後 |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-1.5 | └ ロックなし・失敗の数は任意 |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2 | **[今回のパスワード]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 一致する |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ 一致しない | ◯ | ◯ |   |   |   | ◯ | ◯ | ◯ |   | ◯ |   |   |
| IN | IN-2.3 | └ 一致・不一致の両方（ランダム） |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[しきい値・数]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ しきい値が 0 |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.2 | └ 失敗の数が負 |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3.3 | └ 具体例（しきい値 5、4回目と5回目） |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-3.4 | └ 具体例（解除の1秒前・ちょうど） |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-1 | **[結果（LoginOutcome）]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ PASSWORD_MISMATCH | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ ACCOUNT_LOCKED |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ SUCCEEDED |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |
| OU | OU-2 | **[次の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 失敗の数が1つ増え、ロックしない（lockedNow が false） | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ 失敗の数がしきい値になり、今＋ロックの長さまでロックする（lockedNow が true） |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ 状態は変わらない（同じオブジェクト） |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 0 から数え直す（一致なら CLEAR、不一致なら失敗1） |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.5 | └ CLEAR に戻る |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3 | **[例外]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ IllegalArgumentException |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `LockPolicyTest#belowThreshold` [Prop]
- C02: `LockPolicyTest#reachingThresholdLocks` [Prop]
- C03: `LockPolicyTest#lockedRejects` [Prop]
- C04: `LockPolicyTest#unlockResets` [Prop]
- C05: `LockPolicyTest#successResets` [Prop]
- C06: `LockPolicyTest#thresholdExamples`（4回目） [Unit]
- C07: `LockPolicyTest#thresholdExamples`（5回目） [Unit]
- C08: `LockPolicyTest#unlockExamples`（解除の1秒前・不一致） [Unit]
- C09: `LockPolicyTest#unlockExamples`（解除ちょうど・一致） [Unit]
- C10: `LockPolicyTest#unlockExamples`（解除ちょうど・不一致） [Unit]
- C11: `LockPolicyTest#rejectsInvalid`（しきい値 0） [Unit]
- C12: `LockPolicyTest#rejectsInvalid`（失敗の数が負） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06 と C01、C07 と C02、C08 と C03、C09・C10 と C04 は、性質ベースのテストの具体例。性質ベースのテストは決まりで必要なため、Unit 側の具体例をまとめる候補（消す候補ではない）。具体例は「解除ちょうど」の境界を名指しで残す価値がある。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 同じ判定はサービスの単体テスト（LoginServiceTest）と結合テスト（LoginApiIT・LoginAttemptStateRepositoryIT）でも通る。そちらの表を参照。


### LockView（一覧のロックの見え方）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの試みの行]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 行が無い | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 失敗 0・解除の時刻なし |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 失敗あり・解除の時刻なし |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 失敗あり・解除の時刻が今より後 |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 失敗あり・解除の時刻が今ちょうど |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 失敗あり・解除の時刻が今より前 |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.7 | └ 失敗 0・解除の時刻が今より後（壊れた行） |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.8 | └ 失敗 0・解除の時刻が今ちょうど（壊れた行） |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.9 | └ 失敗の数・解除の時刻の有無と前後がランダム |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[LockView を直接作る]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ locked が true で解除の時刻なし |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ locked が false で解除の時刻あり |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ locked が true で resettable が false |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[見え方]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ ロックなし・解除の時刻なし・解除の操作の対象でない | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ ロックなし・解除の時刻なし・解除の操作の対象 |   |   | ◯ |   | ◯ | ◯ |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ ロック中・解除の時刻あり・解除の操作の対象 |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ 性質: ロック中なら解除の時刻が今より後で解除の対象、ロックなしなら解除の時刻なし、対象は「失敗が1以上か解除の時刻あり」と一致 |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[例外]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ IllegalArgumentException |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |

#### 2. 列とテストの対応表
- C01: `LockViewTest#noRow` [Unit]
- C02: `LockViewTest#clear` [Unit]
- C03: `LockViewTest#failuresOnly` [Unit]
- C04: `LockViewTest#locked` [Unit]
- C05: `LockViewTest#exactlyAtUnlock` [Unit]
- C06: `LockViewTest#afterUnlock` [Unit]
- C07: `LockViewTest#brokenRowIsResettable`（解除の時刻が後） [Unit]
- C08: `LockViewTest#brokenRowIsResettable`（解除の時刻ちょうど） [Unit]
- C09: `LockViewTest#invariants`（1つ目） [Unit]
- C10: `LockViewTest#invariants`（2つ目） [Unit]
- C11: `LockViewTest#invariants`（3つ目） [Unit]
- C12: `LockViewTest#properties` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C02 は IN が違う（行なし・失敗 0 の行）が OU が同じ。入力の場合分けとしては別のため、消す候補にはしない。
- 残した（まとめない）: C05 と C06 は「解除の時刻ちょうど」と「より前」で同じ OU。境界の確認として C05 は残す価値があり、C06 は C12（Prop）に含まれる。C06 はまとめる候補。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C12（Prop）は C02〜C08 の一般化。性質ベースのテストは決まりで必要なため、Unit 側を境界の代表例に絞るまとめる候補。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。


### RefreshTokenValues（リフレッシュトークンの値の生成とハッシュ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |
| IN | IN-1.1 | └ generate を1回 | ◯ |   |   |   |   |
| IN | IN-1.2 | └ generate を 100 回 |   | ◯ |   |   |   |
| IN | IN-1.3 | └ 同じ値を2回 hash |   |   | ◯ |   |   |
| IN | IN-1.4 | └ 違う2つの値を hash |   |   |   | ◯ |   |
| IN | IN-1.5 | └ 既知の値を hash |   |   |   |   | ◯ |
| OU | OU-1 | **[生成した値]** |   |   |   |   |   |
| OU | OU-1.1 | └ 43 文字の URL 安全な Base64（詰め物なし）で、元が 32 バイト | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 100 個がすべて違う |   | ◯ |   |   |   |
| OU | OU-2 | **[ハッシュ]** |   |   |   |   |   |
| OU | OU-2.1 | └ 32 バイトで、同じ値から同じハッシュ |   |   | ◯ |   |   |
| OU | OU-2.2 | └ 違う値から違うハッシュ |   |   |   | ◯ |   |
| OU | OU-2.3 | └ 既知の SHA-256 の値と一致 |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `RefreshTokenValuesTest#lengthAndAlphabet` [Unit]
- C02: `RefreshTokenValuesTest#unique` [Unit]
- C03: `RefreshTokenValuesTest#deterministicHash` [Unit]
- C04: `RefreshTokenValuesTest#differentHashes` [Unit]
- C05: `RefreshTokenValuesTest#knownHash` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03・C04 は C05（既知の SHA-256 との一致）から導ける性質で、まとめる候補（C05 が通れば決定性と32バイトは保証される。違う値で違うハッシュは SHA-256 の性質）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。


### 秘密・個人の値を持つ型（値の読み出しと null の拒否）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C06 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[型]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ RefreshTokenValue | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ AccessTokenValue |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.4 | └ AuthenticationEvent（入力されたメールアドレスあり） |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.6 | └ AuthenticatedUser |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.8 | └ LoginCommand（サービスの入力） |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.9 | └ LoginRequest（API の要求） |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.10 | └ TokenResponse（API の応答） |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.11 | └ CurrentUserResponse |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[値]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 秘密・個人の値を入れる | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ null を入れる |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[値の読み出し]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ アクセサーでは元の値が読める | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3 | **[例外]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ NullPointerException |   | ◯ |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `SecretTypesTest#tokenValues` [Unit]（3巡目 伏せ字で、2つの型の伏せ字の表明を消し、RefreshTokenValue の値の読み出しだけになった。`@DisplayName` を「a token value type keeps its value」に変えた）
- C02: `SecretTypesTest#rejectsNull` [Unit]
- C04: `SecretTypesTest#authenticationEventKeepsEmail` [Unit]（3巡目 伏せ字で、もとの `#authenticationEventHidesEmail` の名前を変え、文字列の形の表明を消した）
- C06: `SecretTypesTest#authenticatedUserKeepsEmail` [Unit]（3巡目 伏せ字で、もとの `#authenticatedUserHidesEmail` の名前を変え、文字列の形の表明を消した）
- C08: `LoginCommandTest#valuesStayReadable` [Unit]（3巡目 伏せ字で、もとの `#stringFormHidesEmailAndPassword` の名前を変え、文字列の形の表明を消した）
- C09: `WebSecretTypesTest#loginRequest` [Unit]（3巡目 伏せ字で、文字列の形の表明を消し、`@DisplayName` を「the login request keeps the email and the password」に変えた）
- C10: `WebSecretTypesTest#tokenResponse` [Unit]（同上。`@DisplayName` は「the token response keeps the access token」）
- C11: `WebSecretTypesTest#currentUserResponse` [Unit]（同上。`@DisplayName` は「the current user response keeps the email and the display name」）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した・直した（3巡目 伏せ字）: 本体の型ごとの toString の上書きを外し、追跡の引数と戻り値を宣言の型で一律に伏せる形にしたため、文字列の形（伏せ字）の表明をすべて消した（もとの OU-1 の4行）。表の名前を「秘密・個人の値を持つ型の文字列の形（toString）」から変えた。
  - メソッドごと消した: C03（`SecretTypesTest#authProperties`。署名鍵の伏せ字）・C05（`#authenticationEventWithoutEmail`。メールアドレスが無い出来事も伏せ字）・C07（`#initialAdminProperties`。初期管理者のパスワードとメールアドレスの伏せ字）。
  - 表明だけを消した: C01（AccessTokenValue の伏せ字を消し、IN-1.2 の印を外した。AccessTokenValue は C02 の null の拒否だけが見る）・C04・C06・C08・C09・C10・C11（どれも値の読み出し（OU-2.1）が残る）。C10 は入れ子の CurrentUserResponse の伏せ字の表明が無くなったため、IN-1.11 の印を外した。
  - ログに秘密・個人の値が出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT`（architecture.md の「アプリ全体の漏えいの防止」）が受け持つ。
- 重複候補: 型ごとに対象が違うため、同じ IN・OU の組は無い（3巡目 伏せ字の後も、C10 と C11 は CurrentUserResponse を含むが、C10 はアクセストークンだけ、C11 は単独の CurrentUserResponse の値を見る）。


### TokenAuthenticationException・TokenFailureReason（トークンの認証の失敗）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[理由]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ TOKEN_MALFORMED | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ TOKEN_INVALID |   | ◯ |   |   |   |   | ◯ |   |   |
| IN | IN-1.3 | └ TOKEN_EXPIRED |   |   | ◯ |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ USER_NOT_FOUND |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.5 | └ USER_SUSPENDED |   |   |   |   | ◯ |   |   | ◯ |   |
| IN | IN-1.6 | └ 列挙の値の一覧 |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[例外の中身]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ reason と getMessage が理由の名前 | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-1.2 | └ Spring の AuthenticationException の一種 |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.3 | └ OAuth2 の誤りの code が invalid_token、説明が理由の名前、uri なし |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-2 | **[列挙]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 5つの理由が決まった順で並ぶ |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `TokenAuthenticationExceptionTest#carriesReason`（TOKEN_MALFORMED） [Unit]
- C02: `TokenAuthenticationExceptionTest#carriesReason`（TOKEN_INVALID） [Unit]
- C03: `TokenAuthenticationExceptionTest#carriesReason`（TOKEN_EXPIRED） [Unit]
- C04: `TokenAuthenticationExceptionTest#carriesReason`（USER_NOT_FOUND） [Unit]
- C05: `TokenAuthenticationExceptionTest#carriesReason`（USER_SUSPENDED） [Unit]
- C06: `TokenAuthenticationExceptionTest#isAuthenticationException` [Unit]
- C07: `TokenAuthenticationExceptionTest#errorContents（TOKEN_INVALID）` [Unit]
- C08: `TokenAuthenticationExceptionTest#errorContents（USER_SUSPENDED）` [Unit]
- C09: `TokenAuthenticationExceptionTest#fiveReasons` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C07（TOKEN_INVALID）と C08（USER_SUSPENDED）は理由だけが違う同じ形のため、段4で1つの表（`#errorContents`、`@EnumSource` の2つの理由）にした。C08 も uri が無いことを見るようになったため、OU-1.4 の行（uri を見ない形）を外し、C08 の ◯ を OU-1.3 に移した。停止の理由（決まりに関わる失敗の場合）の行は残した。
- まとめた: C08 と C07 は上のとおり1つの表にした。C05 の getMessage の確かめ（`#carriesReason`）とは確かめる口（getMessage と OAuth2 の誤り）が違うため、残した（まとめない）。


### TokenExpiry（トークンの有効期限の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今と有効期限の関係]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ ランダム（前後の両方） | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ アクセストークン: 発行から 4分59秒 |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ アクセストークン: 発行からちょうど 5分 |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ リフレッシュトークン: 期限の1秒前（23:59:59） |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ リフレッシュトークン: 期限ちょうど（24時間） |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ 期限の1秒後 |   |   |   |   |   | ◯ |
| OU | OU-1 | **[判定]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ 今が期限より前のときだけ有効（isBefore と同値） | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 有効 |   | ◯ |   | ◯ |   |   |
| OU | OU-1.3 | └ 無効 |   |   | ◯ |   | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `TokenExpiryTest#equivalentToIsBefore` [Prop]
- C02: `TokenExpiryTest#expiryBoundary（access token, 5 minutes）`（4分59秒） [Unit]
- C03: `TokenExpiryTest#expiryBoundary（access token, 5 minutes）`（5分ちょうど） [Unit]
- C04: `TokenExpiryTest#expiryBoundary（refresh token, 24 hours）`（1秒前） [Unit]
- C05: `TokenExpiryTest#expiryBoundary（refresh token, 24 hours）`（ちょうど） [Unit]
- C06: `TokenExpiryTest#afterExpiry` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C02・C03（アクセストークン）と C04・C05（リフレッシュトークン）は、期限の長さだけが違う同じ形のため、段4で1つの表（`#expiryBoundary`、`@MethodSource` の2つの行。期限の1秒前と期限ちょうど）にした。残した（まとめない）: C06 は C01（Prop）に含まれるが、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C01 は性質ベースのテストで決まりで必要。


### ClientInfoResolver（要求の送り手の情報）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[User-Agent]** |   |   |   |   |
| IN | IN-1.1 | └ ある（512 文字以内） | ◯ |   |   |   |
| IN | IN-1.2 | └ 600 文字 |   | ◯ |   |   |
| IN | IN-1.3 | └ ちょうど 512 文字 |   |   | ◯ |   |
| IN | IN-1.4 | └ 無い |   |   |   | ◯ |
| IN | IN-2 | **[追跡の ID]** |   |   |   |   |
| IN | IN-2.1 | └ ある | ◯ |   |   |   |
| IN | IN-2.2 | └ 無い |   | ◯ | ◯ | ◯ |
| OU | OU-1 | **[送り手の情報]** |   |   |   |   |
| OU | OU-1.1 | └ 送り元の IP・User-Agent・追跡の ID がそのまま入る | ◯ |   |   |   |
| OU | OU-1.2 | └ User-Agent が 512 文字に切り詰められる |   | ◯ |   |   |
| OU | OU-1.3 | └ User-Agent が 512 文字のまま |   |   | ◯ |   |
| OU | OU-1.4 | └ User-Agent と追跡の ID が null、送り元の IP は入る |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `ClientInfoTest#takesFields` [Unit]
- C02: `ClientInfoTest#truncatesUserAgent` [Unit]
- C03: `ClientInfoTest#keepsBoundary` [Unit]
- C04: `ClientInfoTest#missingFields` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。513 文字（境界の1つ上）は確かめていない [要確認: 境界の上側を 600 で代えている]。

### 認証の表（login_attempt_states・refresh_tokens）のスキーマ

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |
| IN | IN-1.1 | └ 移行の後のダミーの行を読む | ◯ |   |   |   |   |
| IN | IN-1.2 | └ 失敗の数が負の行を入れる |   | ◯ |   |   |   |
| IN | IN-1.3 | └ 同じハッシュのリフレッシュトークンを2回保存する |   |   | ◯ |   |   |
| IN | IN-1.4 | └ 存在しない利用者のリフレッシュトークンを保存する |   |   |   | ◯ |   |
| IN | IN-1.5 | └ トークンの時刻とロックの時刻を保存して読み直す |   |   |   |   | ◯ |
| OU | OU-1 | **[ダミーの行]** |   |   |   |   |   |
| OU | OU-1.1 | └ ID が −1〜−8 の8行があり、利用者の ID（正）と重ならない | ◯ |   |   |   |   |
| OU | OU-1.2 | └ ダミーの行は失敗 0・解除の時刻なし | ◯ |   |   |   |   |
| OU | OU-2 | **[制約]** |   |   |   |   |   |
| OU | OU-2.1 | └ チェック制約で拒否（DataIntegrityViolationException） |   | ◯ |   |   |   |
| OU | OU-2.2 | └ 一意の制約で拒否（ConstraintViolationException） |   |   | ◯ |   |   |
| OU | OU-2.3 | └ 外部キーで拒否（ConstraintViolationException） |   |   |   | ◯ |   |
| OU | OU-3 | **[時刻]** |   |   |   |   |   |
| OU | OU-3.1 | └ 発行・期限・ロックの時刻が JVM のタイムゾーンによらず同じ時点で読める（素の SQL でも同じ） |   |   |   |   | ◯ |
| OU | OU-3.2 | └ 無効化の時刻は null、ハッシュは 32 バイト、失敗の数が保たれる |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AuthSchemaIT#dummyRows` [IT]
- C02: `AuthSchemaIT#negativeFailuresRejected` [IT]
- C03: `AuthSchemaIT#tokenHashIsUnique` [IT]
- C04: `AuthSchemaIT#tokenRequiresUser` [IT]
- C05: `AuthSchemaIT#timesAreInstants` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 の負の数の拒否は、ドメイン側の `LockPolicyTest#rejectsInvalid`（LockState の負の数）と目的が近いが、層（DB の制約とドメインの不変条件）が違い、守りを二重にする意図のため重複とはしない。
- PostgreSQL の内部DB でのスキーマの確かめは、このディレクトリの Pg-IT には無い（流れの確かめだけ）[要確認: 別の機能の Pg-IT でスキーマを確かめているか]。


### LoginAttemptStateRepository（行の排他の読み取り: lockForUpdate・tryLockForUpdate）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[行の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 行があり、ほかに持たれていない |   |   |   |   |   |   | ◯ |   | ◯ |   | ◯ |   |   |   |   |   | ◯ |   |
| IN | IN-1.2 | └ 行が無い |   |   |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |   | ◯ |
| IN | IN-1.3 | └ 同じ行を別のトランザクションが排他で持ち、後で確定する |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.4 | └ 同じ行を別のトランザクション（別の接続）が持ち続ける |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-1.5 | └ 別の利用者の行が持たれている |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2 | **[DB の例外（単体: 置き換え）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ LockTimeoutException | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ PessimisticLockException |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ QueryTimeoutException |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ SQLState HYT00 を原因に持つ PersistenceException |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ SQLState 40001 を原因に持つ PersistenceException |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ そのほかの PersistenceException |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[呼ぶメソッド]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ lockForUpdate | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-3.2 | └ tryLockForUpdate | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |
| OU | OU-1 | **[戻り値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 行が返る（Optional の中身） |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 空の Optional |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ Acquired（行あり） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.4 | └ Acquired（空） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.5 | └ Busy | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ 先のトランザクションが確定した値が読める（待ってから読む） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[例外]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 値を含まない RowLockUnavailableException（原因なし・メッセージに行の値なし・排他の種類が LOGIN_ATTEMPT_ROW） | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ 元の例外がそのまま出る |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[時間]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 約 3 秒（2.5〜9 秒）で失敗する |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-3.2 | └ 待たずに読める |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ WARN を1件、スタックトレースなし、キーは排他の種類と例外のクラスの名前だけで、行の値を含まない |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-5 | **[問い合わせの設定]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 悲観の書き込みの排他・待ちの上限のヒント・ID のパラメーターを付け、文字列の問い合わせを作らない |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `LoginAttemptStateRepositoryTest#lockFailuresAreReplaced`（LockTimeoutException） [Unit] — 2つのメソッドを1列にした
- C02: `LoginAttemptStateRepositoryTest#lockFailuresAreReplaced`（PessimisticLockException） [Unit]
- C03: `LoginAttemptStateRepositoryTest#lockFailuresAreReplaced`（QueryTimeoutException） [Unit]
- C04: `LoginAttemptStateRepositoryTest#lockFailuresAreReplaced`（HYT00） [Unit]
- C05: `LoginAttemptStateRepositoryTest#lockFailuresAreReplaced`（40001） [Unit]
- C06: `LoginAttemptStateRepositoryTest#otherExceptionsPassThrough` [Unit]
- C07: `LoginAttemptStateRepositoryTest#acquiredRows`（行あり・try） [Unit]
- C08: `LoginAttemptStateRepositoryTest#acquiredRows`（行なし・try） [Unit]
- C09: `LoginAttemptStateRepositoryTest#acquiredRows`（行あり・lock） [Unit]
- C10: `LoginAttemptStateRepositoryTest#lockFailureIsLoggedWithoutValues` [Unit]
- C11: `LoginAttemptStateRepositoryTest#lockQuerySettings` [Unit]
- C12: `LoginAttemptStateRepositoryIT#secondReadWaitsForCommit` [IT]
- C14: `LoginAttemptStateRepositoryIT#otherRowsDoNotWait` [IT]
- C15: `LoginAttemptStateRepositoryIT#missingRow` [IT]
- C16: `LoginAttemptStateRepositoryIT#heldByAnotherConnectionThrowsValueFreeException`（別の接続が持つ。メッセージも確かめる） [IT]
- C17: `LoginAttemptStateRepositoryIT#heldByAnotherConnectionReturnsBusy` [IT]
- C18: `LoginAttemptStateRepositoryIT#tryLockForUpdateAcquires`（行あり） [IT]
- C19: `LoginAttemptStateRepositoryIT#tryLockForUpdateAcquires`（行なし） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C13（`LoginAttemptStateRepositoryIT#lockTimeout`。同じプールの別のトランザクションが行を持つ）（残す側は C16）。排他を持つ側が違っても、本体は同じ経路（`tryLockForUpdate` が排他の失敗を受けて Busy にし、`lockForUpdate` が値を含まない例外にする）を通り、C16 が同じ例外の種類・原因なし・約 3 秒に加えて文言も確かめる。
- 残した（まとめない）: C07・C08（Unit）と C18・C19（IT）は同じ組。IT は実際の H2 の FOR UPDATE を通すため価値がある。Unit 側はモックの戻り値をそのまま返すことの確認で、まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01〜C05 は例外の種類ごとの引数化で、同じ OU。種類ごとの写しの確かめのため残してよい。
- 残した（まとめない）: C10 のログの確かめは、AuthLockTimeoutLeakIT（実際の上限切れでログに値が出ない）と目的が重なる。SecretLeak 系は決まりで必要なため、まとめる候補にとどめる。 段4の理由: 層（Unit のログの部品と、実際の上限切れの IT）が違い、SecretLeakIT は決まりで要る。（AuthLockTimeoutLeakIT は段4で `AuthSecretLeakIT.LockTimeout` にまとめた。）（3巡目 伏せ字で `AuthSecretLeakIT` を消し、`LockTimeout#traceLevel` を `LoginApiIT.LockTimeout#traceLevel`（ログインの API の表の C14）へ移した。）


### LoginAttemptStateRepository（ダミーの行・明示の更新・作成・まとめての読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ lockDummyForUpdate | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ update（値が変わらない） |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ createIfAbsent（行が既にある） |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ findBySubjectIds |   |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[前提]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ダミーの行の1つが別のトランザクションに持たれている | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ ダミーの行がすべて持たれている（待った行が後で空く） |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ ダミーの行がすべて持たれ、待った行が上限切れ（単体） |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 失敗 5・解除の時刻ありの行がある |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.5 | └ 対象に、持たれた行・持たれていない行・行の無い利用者を混ぜる |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.6 | └ 対象の ID の一覧が空 |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.7 | └ 対象の ID が1件（ダミーの行も DB にある） |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 待たずに（2.5 秒未満）、先の行と違う負の ID の行が返る | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 乱数で選んだダミーの行を待ち、−8〜−1 の行が返る |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 値を含まない RowLockUnavailableException（原因なし） |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ 更新の行数が 1 で、発行した文が「排他の読み取り」と「更新」の2つ |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.5 | └ 既存の行の失敗の数と解除の時刻が変わらず、行の数が 1 |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.6 | └ 行のある利用者の行だけが、待たずに（2.5 秒未満）、排他なしの読み取り1回で返る |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.7 | └ 問い合わせを発行せず空を返す |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.8 | └ 指定した利用者の行だけが返り、ダミーの行（負の ID）は返らない |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `LoginAttemptStateRepositoryIT#dummyRowsDoNotWait` [IT]
- C02: `LoginAttemptStateRepositoryIT#allDummyRowsHeld` [IT]
- C03: `LoginAttemptStateRepositoryTest#dummyFallbackTimesOut` [Unit]
- C04: `LoginAttemptStateRepositoryIT#explicitUpdateAlwaysIssued` [IT]
- C05: `LoginAttemptStateRepositoryIT#createIfAbsentIsIdempotent` [IT]
- C06: `LoginAttemptStateRepositoryIT#findBySubjectIdsDoesNotWait` [IT]
- C07: `LoginAttemptStateRepositoryIT#findBySubjectIdsSkipsDummyAndEmpty`（空の一覧） [IT]
- C08: `LoginAttemptStateRepositoryIT#findBySubjectIdsSkipsDummyAndEmpty`（1件） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（操作と前提の組がすべて違う）。
- C08 の「ダミーの行は返らない」は、ダミーの ID を対象に入れていないため、渡した ID だけを返すことの確認に近い [要確認: ダミーの ID を対象に入れた場合に返さないことは確かめていない]。


### RefreshTokenRepository（ハッシュでの探索・無効化・削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ findByTokenHash | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ revokeIfActive |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ deleteExpiredBefore |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ DELETE_BATCH_SIZE（定数） |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ revokeAllActiveByUserId |   |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[前提]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 保存したハッシュと、別のハッシュ | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 同じトークンを2回続けて無効化 |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 同じトークンを2つのスレッドで同時に無効化 |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 区切りの前に期限切れの5行・区切りの後の行・有効な行、上限 2 で繰り返す |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.5 | └ 利用者の無効化されていない 100 行（期限切れと期限内を混ぜる）・無効化済みの3行・別の利用者の行 |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.6 | └ 利用者に無効化されていない行が無い・存在しない利用者 |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.7 | └ 全部の無効化の後に新しい行を足し、もう一度全部を無効化 |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[探索]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 保存した行が見つかり、別のハッシュでは空 | ◯ |   |   |   |   |   |   |   |
| OU | OU-2 | **[無効化]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 1回目は 1 行、2回目は 0 行で、無効化の時刻は1回目のまま |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ 成功は合わせて1回だけ |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ 100 行を指定の時刻で無効化、無効化済みの行の時刻は変わらず、別の利用者の行は無効化されない |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.4 | └ 0 行で、既存の時刻と別の利用者の行は変わらない |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.5 | └ 2回目は新しい行の1行だけを、その時刻で無効化する |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[削除]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 1回の削除が上限の数まで（2・2・1・0）で、区切りの前に期限が切れた行だけが消える |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.2 | └ 上限が 1000 |   |   |   |   | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C01: `RefreshTokenRepositoryIT#findByHash` [IT]
- C02: `RefreshTokenRepositoryIT#revokeOnce` [IT]
- C03: `RefreshTokenRepositoryIT#concurrentRevoke` [IT]
- C04: `RefreshTokenRepositoryIT#deleteInBatches` [IT]
- C05: `RefreshTokenRepositoryIT#batchLimit` [IT]
- C06: `RefreshTokenRepositoryIT#revokeAllActiveByUser` [IT]
- C07: `RefreshTokenRepositoryIT#revokeAllActiveWithoutActiveRows` [IT]
- C08: `RefreshTokenRepositoryIT#revokeAllTwice` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02（続けての無効化）と C03（同時の無効化）は、条件付きの更新が1回だけ効くという同じ性質を確かめる。C03 は同時性を見るため価値がある。C02 は時刻が1回目のままであることも見るため、両方残してよい。
- 残した（まとめない）: C06 と C08 は「全部の無効化」の性質が一部重なる（C08 は2回目の差分だけ）。C08 は C06 の部分集合に近く、まとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C05 は定数の値を見るだけで、`RefreshTokenCleanupJobTest`（別の表）が上限を使うかどうかとは別。DB を起動する必要がない確認を IT に置いている [要確認: Unit に移せる]。
- 同じ無効化の流れは RefreshTokenRevocationServiceIT・RefreshConcurrencyIT（別の表）でも通る。

### LoginService（ログインの判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 存在し、停止していない | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 存在しない（入力のメールアドレスに当たる利用者なし） |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 停止中 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[パスワード]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 一致する | ◯ |   |   | ◯ |   |   |   |   | ◯ | ◯ |   | ◯ | ◯ |   | ◯ | ◯ |   |   |   | ◯ |   |   | ◯ | ◯ | ◯ |   |   |
| IN | IN-2.2 | └ 一致しない |   | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   | ◯ |   |   | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   | ◯ | ◯ |
| IN | IN-3 | **[ロックの状態の行]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 行あり・失敗が「しきい値−2」以下・ロックなし | ◯ | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 行あり・失敗が「しきい値−1」・ロックなし |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 行あり・ロック中（解除の時刻の前） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ 行あり・解除の時刻ちょうど |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ 行なし（作った後の読み直しで行あり） |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ 行なし・作るときに別のログインが同時に作っていた（重複キー） |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.7 | └ 行なし・作った後も読めない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-4 | **[同時の要求（結合テスト）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 同じ利用者へ5本同時に誤ったパスワード |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-4.2 | └ 同じ利用者へ4本同時に誤ったパスワード |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4.3 | └ 別の利用者の行が排他で持たれている間に正しいパスワード |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-4.4 | └ 行なしの利用者へ 10 本同時に正しいパスワード |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4.5 | └ 別のトランザクションが行を作って確定していない間に正しいパスワード |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.6 | └ 行なしの利用者へ4本同時に誤ったパスワード |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4.7 | └ 行なしの利用者へ5本同時に誤ったパスワードの後、正しいパスワード |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ アクセストークン（期限5分）とリフレッシュトークン（43文字・期限24時間で保存）を発行し、利用者の要約を返す | ◯ |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.2 | └ AUTHENTICATION_FAILED の業務例外 |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ | ◯ |   |   |   | ◯ | ◯ |
| OU | OU-1.3 | └ 理由（存在しない・不一致）によらず同じ問題の種類で、detail が無い |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ IllegalStateException |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ リフレッシュトークンを保存しない |   | ◯ |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[ロックの状態の行への書き込み]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 失敗 0・解除の時刻なしにする | ◯ |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 失敗を1つ増やす（ロックしない） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 失敗がしきい値になり、今＋30分までロックする |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 読んだ値をそのまま1回だけ書く（数えない・ロックしない） |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ 0 から数え直して失敗 1 |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ ダミーの行を読み書きし、利用者の行は読まない |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.7 | └ 別のトランザクションで行を作ってから、改めて読んで判定する（書き込みは1回） |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.8 | └ 書かない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[認証の出来事]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ LOGIN_SUCCEEDED | ◯ |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ LOGIN_FAILED・理由 PASSWORD_MISMATCH |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ LOGIN_FAILED・理由 ACCOUNT_LOCKED |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.4 | └ LOGIN_FAILED・理由 USER_NOT_FOUND・利用者の ID なし |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.5 | └ LOGIN_FAILED・理由 ACCOUNT_SUSPENDED・利用者の ID と入力のメールアドレスあり |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.6 | └ 時刻・入力のメールアドレス・利用者の ID・理由・送り元・User-Agent・追跡の ID がすべて入る |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.7 | └ 出さない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ ロックしたときに INFO を1件、利用者の ID だけでメールアドレスを含まない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.2 | └ 重複キーのときに DEBUG を1件（利用者の ID） |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.3 | └ 何も出さない |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5 | **[待ち合わせの点（LoginAttemptBarrier）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 本物の利用者の行の排他の直後、書き込みの前に1回通る |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-5.2 | └ ダミーの行・行なしでは通らない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-6 | **[事後の DB（結合テスト）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ 失敗の数が 5 で、解除の時刻あり |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |
| OU | OU-6.2 | └ 失敗の数が 4 で、解除の時刻なし |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |
| OU | OU-6.3 | └ 待たずに（2.5秒未満）ログインできる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-6.4 | └ すべて成功し、行が1つ・失敗 0・監査の LOGIN_SUCCEEDED が本数どおり・LOGIN_FAILED が 0 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-6.5 | └ DB の中で待ってから成功し、行が1つ・失敗 0・監査の LOGIN_SUCCEEDED が 1 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-6.6 | └ 行が1つで、監査の LOGIN_FAILED が本数どおり |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-6.7 | └ その後の正しいパスワードも AUTHENTICATION_FAILED で、監査の LOGIN_FAILED が1つ増える |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `LoginServiceTest#success` [Unit]
- C02: `LoginServiceTest#mismatch` [Unit]
- C03: `LoginServiceTest#locks` [Unit]
- C04: `LoginServiceTest#locked` [Unit]
- C05: `LoginServiceTest#afterUnlock` [Unit]
- C06: `LoginServiceTest#unknownUser` [Unit]
- C07: `LoginServiceTest#eventFields` [Unit]
- C08: `LoginServiceTest#sameFailure` [Unit] — 存在しない場合と不一致の場合を比べる1列
- C09: `LoginServiceTest#createsMissingRow` [Unit]
- C10: `LoginServiceTest#duplicateRowIsExisting` [Unit]
- C11: `LoginServiceTest#missingRowFirstFailure` [Unit]
- C12: `LoginServiceTest#rowStillMissing` [Unit]
- C13: `LoginServiceTest#suspendedUserIsRejected（correct password）` [Unit]
- C14: `LoginServiceTest#suspendedUserIsRejected（wrong password）` [Unit]
- C15: `LoginServiceTest#suspendedUserIsRejected（correct password while locked）` [Unit]
- C16: `LoginServiceTest#suspendedWithoutRow` [Unit]
- C17: `LoginServiceTest#suspendedUserIsRejected（wrong password one below the threshold）` [Unit]
- C18: `LoginServiceTest#countsOnAfterResume` [Unit] — 停止を解いた後の状態を「失敗 4 の行」で表す
- C19: `LoginServiceTest#barrierAfterRealUserLock` [Unit]
- C20: `LoginServiceTest#noBarrierForDummyOrMissingRow` [Unit] — 存在しない利用者と行なしの2つの場合を1列にした
- C21: `LoginConcurrencyIT#fiveLock` [IT]
- C22: `LoginConcurrencyIT#fourDoNotLock` [IT]
- C23: `LoginConcurrencyIT#otherUserDoesNotWait` [IT]
- C24: `LoginConcurrencyIT#simultaneousFirstLogins` [IT]
- C25: `LoginConcurrencyIT#waitsForRowBeingCreated` [IT]
- C26: `LoginConcurrencyIT#fourFirstFailuresDoNotLock` [IT]
- C27: `LoginConcurrencyIT#fiveFirstFailuresLock` [IT] — 5本の失敗とその後の正しいパスワードの一連の流れを1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03（locks）と C18（countsOnAfterResume）は同じ IN（有効・不一致・失敗 4）で、OU も「しきい値でロック」が重なる。違いは C03 がログ、C18 が出来事の理由を見る点だけ。C18 は「停止を解いた後」を名前にしているが、テストの準備は停止していない利用者の失敗 4 の行で、C03 と同じ。片方にまとめる候補（同じ層・同じ準備）。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。 片方を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではない。
- 残した（まとめない）: C02（mismatch）・C07（eventFields）・C19（barrierAfterRealUserLock）は同じ IN（有効・不一致・失敗が少ない行あり）で、確かめる OU だけが違う。同じ準備を3回しているため、1つのテストにまとめる候補（確かめる観点は残す）。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- まとめた: C13・C14・C15 は停止中の利用者で、パスワードの一致・不一致・ロックの組を変えても OU が同じ（ACCOUNT_SUSPENDED・読んだ値をそのまま書く）。段4で、C17 とあわせて1つの表（`#suspendedUserIsRejected`、`@MethodSource` の4つの行）にした。4つの行のすべてで、書き込みが読んだ値の1回だけであることと、ログを出さないこと（もとは C17 だけが見ていた OU-4.3）を確かめる。停止の判定の優先を確かめる組合せ（認証の失敗の場合）は全部残した。
- まとめた: C17（停止中・失敗 4・不一致）は C14 と OU がほぼ同じで、しきい値の手前でもロックしないことを足す。段4で、C13〜C15 と同じ表の1行にした（書き込みが読んだ値の1回だけであることで、ロックの値を書かないことを確かめる）。
- 残した（まとめない）: C21（5本同時でロック）と C27（行なしで5本同時でロック）、C22 と C26（4本同時でロックしない）は、行の有無だけが違う。行の作り直しの同時性を確かめる別の場合のため、消す候補にはしない。C21・C22 は C26・C27 に含まれると見て、まとめる候補。 段4の理由: 行の無い場合（C24・C26・C27）は Intent 260924-followup-fixes の FR2（行の無い利用者の同時の初めてのログインが内部の失敗になった不具合の直し）の確かめで、回帰のテストに当たるため、行のある場合と1つの表にしない。片方を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではない。
- 重複候補: C01（Unit）と、ログインの API の表の成功の列（LoginApiIT）は、トークンの発行と LOGIN_SUCCEEDED が重なる。層が違い、IT は Cookie と応答の形まで見るため価値がある。
- 停止中の利用者のログインは、API の層（SuspendedUserAuthenticationIT）でも確かめる。別の表を参照。

### ログインの API（POST /api/auth/login）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[内部DB]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ H2 | ◯ |   | ◯ | ◯ |   | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ PostgreSQL |   | ◯ |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2 | **[入力]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 正しいメールアドレスとパスワード | ◯ | ◯ |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |
| IN | IN-2.2 | └ メールアドレスが空 |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ パスワードが空 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 存在しない利用者 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 誤ったパスワード |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.6 | └ ロック中の利用者に正しいパスワード |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 誤ったパスワード（長いマルチバイトの文字） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 停止中の利用者（正しい・誤ったパスワード、ロック中、ロックの行なし） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3 | **[流れ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 4回の失敗・成功・5回の失敗・正しいパスワード |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3.2 | └ 5回の失敗の後に 30 分進めて正しいパスワード |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.3 | └ プリファレンスを保存した後の更新（refresh） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4 | **[行の排他の待ちの上限切れ（別の接続が行を持ち続ける）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 実在の利用者のログイン（ロックの状態の行を持つ）・ダミーの行の8つをすべて持ったときの存在しないメールアドレスのログイン・リフレッシュトークンの行を持ったときのトークンの更新（行には見分けやすい解除の時刻を入れる） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4.2 | └ `cherry.mastersmith` のロガーを TRACE にする（メソッドの呼び出しの追跡あり） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[成功の応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 200 で、本文の項目が accessToken・expiresAt・user だけ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ user が email・admin・displayName・language・theme・fontSize の6項目で、既定の値（ja・system・md） | ◯ | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.3 | └ expiresAt が今＋5分 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 本文にパスワードが出ない | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ リフレッシュの Cookie が Path=/api/auth/session・HttpOnly・Secure・SameSite=Strict・Max-Age=86400 | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 受け取ったアクセストークンで保護された API を開ける | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ 更新の応答の user も同じ6項目で、保存した新しい値が返る |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-2 | **[失敗の応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 400 VALIDATION_FAILED |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 401 AUTHENTICATION_FAILED |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ 失敗の経路のあいだで、本文（traceId・instance を除く）が同じ |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.4 | └ 本文に停止の印（SUSPENDED）が出ない |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3 | **[処理の形]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 失敗の経路のあいだで発行した SQL の並びが同じ（利用者の読み取り・行の排他の読み取り・行の更新・監査の追記） |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |
| OU | OU-3.2 | └ パスワードの照合がどの経路でも1回 |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |
| OU | OU-3.3 | └ 行なしの停止中と、行なしの誤ったパスワードで、SQL の並びが同じ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3.4 | └ 成功のログインの SQL が5つの決まった並び（利用者の読み取りは1回） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.5 | └ 更新（refresh）の SQL が4つの決まった並び（利用者の読み取りは1回） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4 | **[ロックの事後の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 4回の失敗ではロックせず（失敗 4）、成功で 0 に戻る |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4.2 | └ 5回の失敗でロックし（失敗 5）、正しいパスワードも 401 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4.3 | └ 30 分の後は正しいパスワードで 200、失敗 0 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-5 | **[行の排他の上限切れ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 3つとも 500 INTERNAL_ERROR で、本文に行の値（解除の時刻・トークンのハッシュ）・メールアドレス・Cookie の値が出ない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5.2 | └ ログ（標準出力と標準エラー）に行の値・メールアドレス・Cookie の値と、H2 の内部の例外の名前（MVStoreException）が出ない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5.3 | └ ログインの行の排他の WARN が2件で、排他の種類と例外のクラスの名前を持ち、例外の連なりを持たない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5.4 | └ 想定外の誤りの ERROR が要求ごとに1件（3件）で、原因の連なりを含まない（ログインの2件は値を含まない排他の例外、更新の1件は例外のクラスの名前だけ） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5.5 | └ メソッドの呼び出しの追跡の行（ログインの入口・行の排他の読み取りの例外）が出る |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `LoginApiIT#success` [IT]
- C02: `PgAuthFlowIT#loginRefreshAndLogout`（ログインの部分） [Pg-IT]
- C03: `LoginApiIT#validation`（メールアドレスが空） [IT]
- C04: `LoginApiIT#validation`（パスワードが空） [IT] — OU-1.4 は「失敗の本文にもパスワードが出ない」の意味で使う
- C05: `PgAuthFlowIT#failures`（メールアドレスが空） [Pg-IT]
- C06: `LoginApiIT#failuresAreIndistinguishable` [IT] — 4つの経路を比べる1列
- C07: `PgAuthFlowIT#failures`（誤ったパスワード） [Pg-IT]
- C08: `LoginApiIT#suspendedLoginsAreIndistinguishable` [IT] — 停止中の4つの場合と誤ったパスワードを比べる1列
- C09: `LoginApiIT#lockThreshold` [IT] — 一連の流れを1列にした
- C10: `LoginApiIT#unlockAfterDuration` [IT]
- C11: `LoginResponsePreferencesIT#responsesCarryTheFourValues` [IT]
- C12: `LoginResponsePreferencesIT#refreshReturnsSavedValues` [IT]
- C13: `LoginResponsePreferencesIT#statementsAreNotIncreased` [IT]
- C14: `LoginApiIT.LockTimeout#traceLevel` [IT]（3巡目 伏せ字で足した。もとの `AuthSecretLeakIT.LockTimeout#traceLevel` を移した） — 3つの上限切れを順に起こしてから応答とログをまとめて確かめるため1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 移した（3巡目 伏せ字）: もとの表「認証の操作でログに秘密が出ないこと（SecretLeakIT）」の C03（`AuthSecretLeakIT.LockTimeout#traceLevel`）を C14 へ移した（`LoginApiIT` の組 `LockTimeout`）。行の排他の上限切れ（ログイン・ダミーの行のログイン・トークンの更新）の 500、行の値・メールアドレス・Cookie・H2 の内部の例外の名前が出ないこと、WARN の項目、ERROR に原因の連なりが無いこと、追跡の行が出ることの確かめは変えていない（もとの OU-1.6〜1.8・2.4 を OU-5.1〜5.5 にした）。テストの間だけ `cherry.mastersmith` を TRACE にすることも、もとと同じ。既定の INFO で同じ上限切れを起こす確かめ（もとの `AuthLockTimeoutLeakIT#infoLevel`）は前に消している（本体にログの水準で分かれる経路は無く、TRACE の出力は INFO で出る行をすべて含む）。
- 重複候補（3巡目 伏せ字）: C14 の排他の WARN の確かめ（OU-5.3）は `LoginAttemptStateRepositoryTest#lockFailureIsLoggedWithoutValues`（LoginAttemptStateRepository の行の排他の読み取りの表の C10。Unit）と重なる。IT は実際の上限切れで値が出ないことを見るため、層が違う。
- 残した: C01（LoginApiIT#success）と C11（LoginResponsePreferencesIT#responsesCarryTheFourValues）の、ログインの応答の user の6項目の確かめ。C01 は管理者（admin が true）、C11 は一般の利用者（admin が false）で IN が違うため、C01 の user の確かめは C11 に含まれない（まとめる候補として段4へ）。 段4でも残した（まとめない）: IN（管理者と一般の利用者）が違い、どちらも他方に含まれない。
- 重複候補: C01（H2）と C02（PostgreSQL）は同じ IN・OU の組。Pg-IT は内部DB を PostgreSQL にした経路の決まりで必要なため、まとめる候補にもしない。C03 と C05、C06 の一部と C07 も同じ扱い。
- 残した（まとめない）: C06 と C08 は、誤ったパスワードの経路を基準に、応答・SQL・照合の回数が同じことを確かめる同じ形（C08 は停止中の経路を足した版）。認証の失敗の場合として決まりで必要なため、まとめる候補（1つのテストで両方の経路を比べる）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 C08 は C06 の比べ方に停止中の経路を足した形で、C06 を C08 に寄せると C06 の列が消える。
- 残した（まとめない）: C09・C10 のロックの流れは、`LoginServiceTest`（Unit）の C03・C05 と `LoginConcurrencyIT`（IT）と重なる。API の層で Cookie と状態コードまで見る価値があり、決まりで必要な失敗の場合のためまとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C13 の SQL の並びの確かめと C06・C08 の SQL の並びは、成功と失敗で別の経路のため重複ではない。
- C08 は、利用停止の表（`SuspendedUserAuthenticationIT`）の C01・C02 から消したログインの段を受け持つ（停止中のログインの拒否を API で確かめるのはこの列）。


### トークンの更新（TokenRefreshService・POST /api/auth/session/refresh）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[内部DB・層]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（モック） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（API） |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |
| IN | IN-1.3 | └ PostgreSQL（API） |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   | ◯ |   |
| IN | IN-1.4 | └ H2（サービスを直接・同時） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[リフレッシュトークン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 有効（期限の前） | ◯ |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   | ◯ | ◯ | ◯ |   |
| IN | IN-2.2 | └ 期限の1秒前 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.3 | └ 期限ちょうど |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 条件付きの無効化に負ける（ほかが先に使った） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 存在しない |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 使用済み |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ Cookie が無い |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.8 | └ 停止中の利用者のもの |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 削除された利用者のもの |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ 同じトークンで2本同時 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.11 | └ 別のブラウザで先に更新した（別のトークン） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3 | **[Origin]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 同じ送り元 |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-3.2 | └ 無い |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |
| IN | IN-3.3 | └ 別の送り元 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[成功]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 使ったトークンの行を無効にし、今から数えて新しいトークンを発行する | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 200 で、新しいアクセストークン・期限・user と新しい Cookie を返す（前と違う値） |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   | ◯ | ◯ |   |   |   |   |
| OU | OU-1.3 | └ 前の Cookie はその後 401 REFRESH_FAILED |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 新しい Cookie で続けて更新できる |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 2本のうち成功は1本だけ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[失敗]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ REFRESH_FAILED の業務例外（401） |   |   | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |
| OU | OU-2.2 | └ 新しいトークンを発行しない |   |   |   | ◯ |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 行の無効化を指示しない |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 業務例外（種類は見ない） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ Cookie を消す指示（Max-Age=0・Path=/api/auth/session） |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ 403 ORIGIN_NOT_ALLOWED |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |

#### 2. 列とテストの対応表
- C01: `TokenRefreshServiceTest#success` [Unit]
- C02: `TokenRefreshServiceTest#expiryBoundary`（1秒前） [Unit]
- C03: `TokenRefreshServiceTest#expiryBoundary`（ちょうど） [Unit]
- C04: `TokenRefreshServiceTest#lostRace` [Unit]
- C05: `TokenRefreshServiceTest#unknown` [Unit]
- C06: `TokenRefreshServiceTest#used` [Unit]
- C07: `TokenRefreshServiceTest#missing` [Unit]
- C08: `TokenRefreshServiceTest#suspendedUser` [Unit]
- C09: `TokenRefreshServiceTest#missingUser` [Unit]
- C10: `TokenApiIT#refreshRotates` [IT] — 更新・前の Cookie の再使用・新しい Cookie での更新の流れを1列にした
- C11: `PgAuthFlowIT#loginRefreshAndLogout`（更新の部分） [Pg-IT]
- C12: `TokenApiIT#withoutCookie` [IT]
- C13: `PgAuthFlowIT#failures`（Cookie なし） [Pg-IT]
- C14: `TokenApiIT#expiry` [IT] — 1秒前の更新と、更新した Cookie の期限ちょうどの更新を1列にした
- C15: `TokenApiIT#otherBrowserKeepsWorking` [IT]
- C16: `TokenApiIT#originChecked`（Origin なし） [IT]
- C17: `TokenApiIT#originChecked`（別の Origin。拒否の後に同じ Cookie で 200 になることも見る） [IT]
- C18: `PgAuthFlowIT#failures`（Origin なし） [Pg-IT]
- C19: `RefreshConcurrencyIT#onlyOneSucceeds`（3回繰り返す） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02（Unit の1秒前）と C01（Unit の成功）は、期限の前で成功という同じ組。C02 は境界の確認として残し、C01 は無効化の時刻と発行の確認として残す。消す候補は無い。
- 残した（まとめない）: C03（Unit の期限ちょうど）と C14（IT）、C05 と C10 の一部（前の Cookie の再使用は使用済み）、C07 と C12 は、層が違う同じ組。IT は Cookie を消す指示と状態コードまで見るため価値がある。Unit 側はまとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C04（Unit の無効化に負ける）と C19（IT の同時の2本）は同じ性質。IT は実際の DB の条件付きの更新で確かめるため価値がある。`RefreshTokenRepositoryIT#concurrentRevoke`（DB の層）も同じ性質で、3層で重なる。RefreshConcurrencyIT は3回繰り返す分だけ時間がかかるため、DB の層とまとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C10（H2）と C11（PostgreSQL）、C12 と C13、C16 と C18 は、内部DB の種類だけが違う同じ組。Pg-IT は決まりで必要なため、まとめる候補にもしない。
- 重複候補: C16 の Origin の確かめは、OriginVerifierTest（Unit、別の表）と同じ組。IT は更新の API に検査がつながっていることを見るため価値がある。
- C08（停止中）は SuspendedUserAuthenticationIT（別の表）でも API の層で確かめる。


### ログアウト（LogoutService・POST /api/auth/session/logout）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（モック） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（API） |   |   |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ PostgreSQL（API） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2 | **[リフレッシュトークン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 有効 | ◯ |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   | ◯ |
| IN | IN-2.2 | └ Cookie が無い |   | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.3 | └ 存在しない |   |   | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.4 | └ 無効化済み |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 期限切れ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 条件付きの無効化に負ける |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 同じトークンで2回ログアウト |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.8 | └ 別のブラウザのトークンがある |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3 | **[Origin]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 同じ送り元 |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-3.2 | └ 無い |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ true を返し、行を無効にする | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ false を返す（何もしない） |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 204・本文なし |   |   |   |   |   |   | ◯ | ◯ |   | ◯ | ◯ |   | ◯ |   |
| OU | OU-1.4 | └ Cookie を消す指示（Max-Age=0・Path=/api/auth/session） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 403 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[出来事]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ LOGGED_OUT を、持ち主のメールアドレスと利用者の ID 付きで出す | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 出さない |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[事後]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ そのリフレッシュトークンでの更新が 401 |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   | ◯ |   |
| OU | OU-3.2 | └ 発行済みのアクセストークンは期限まで使え（200）、期限で 401 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.3 | └ 別のブラウザのトークンでの更新は 200 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.4 | └ 行の探索・無効化を指示しない |   | ◯ |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `LogoutServiceTest#revokes` [Unit]
- C02: `LogoutServiceTest#noCookie` [Unit]
- C03: `LogoutServiceTest#unknown` [Unit]
- C04: `LogoutServiceTest#revokedOrExpired`（無効化済み） [Unit]
- C05: `LogoutServiceTest#revokedOrExpired`（期限切れ） [Unit]
- C06: `LogoutServiceTest#lostRace` [Unit]
- C07: `LogoutApiIT#logsOut` [IT]
- C08: `PgAuthFlowIT#loginRefreshAndLogout`（ログアウトの部分） [Pg-IT]
- C09: `LogoutApiIT#accessTokenStaysValid` [IT]
- C10: `LogoutApiIT#withoutCookie`（Cookie なし） [IT]
- C11: `LogoutApiIT#withoutCookie`（知らない値） [IT]
- C12: `LogoutApiIT#otherBrowserKeepsWorking` [IT]
- C13: `LogoutApiIT#repeatedLogout` [IT]
- C14: `TokenApiIT#originChecked`（ログアウトで Origin なし） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07（H2）と C08（PostgreSQL）は同じ組。Pg-IT は決まりで必要なため残す。
- 残した（まとめない）: C02（Unit）と C10（IT）、C03 と C11、C04 と C13（2回目のログアウト）は、層が違う同じ組。IT は 204 を返す配線まで見るが、Unit 側の「出来事を出さない」は IT では見ていない。どちらも残す価値があり、まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C12（LogoutApiIT#otherBrowserKeepsWorking）と `TokenApiIT#otherBrowserKeepsWorking`（更新の表 C15）は、名前も形も同じで、操作（ログアウトか更新か）だけが違う。別の操作のため消す候補にはしない。
- ログアウトの出来事が監査の行になることは、AuthEventsIT（別の表）で確かめる。

### アクセストークンの発行と検証（AccessTokenService・保護された API の 401）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AccessTokenService） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（保護された API を呼ぶ） |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[トークン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 発行したばかり | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 発行から 4分59秒 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.3 | └ 発行からちょうど 5分 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.4 | └ 署名を書き換えた |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |
| IN | IN-2.5 | └ 別の鍵で HS256 の署名 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ alg none |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.7 | └ HS512 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.8 | └ RS256 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 壊れた値（空・区切りが足りない・JWT でない・記号だけ） |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.10 | └ 正しい鍵で署名したが期限切れ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.11 | └ トークンが無い |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1 | **[検証の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 利用者の ID に戻る（項目は sub・iat・exp だけ、アルゴリズムは HS256、期限は今＋5分） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 通る（200） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.3 | └ TOKEN_EXPIRED |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.4 | └ TOKEN_INVALID |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.5 | └ TOKEN_MALFORMED |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.6 | └ TOKEN_MISSING |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[応答・メッセージ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 401 AUTHENTICATION_REQUIRED で、本文にトークンの値が出ない（入口の DEBUG のログに理由が1件） |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| OU | OU-2.2 | └ 例外のメッセージにトークンの値と署名の部分が出ない |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `AccessTokenServiceTest#issueAndVerify` [Unit]
- C02: `AccessTokenServiceTest#expiryBoundary`（4分59秒） [Unit]
- C03: `AccessTokenServiceTest#expiryBoundary`（5分） [Unit]
- C04: `AccessTokenServiceTest#tampered`（署名の書き換え） [Unit]
- C05: `AccessTokenServiceTest#tampered`（別の鍵） [Unit]
- C06: `AccessTokenServiceTest#otherAlgorithms`（alg none） [Unit]
- C07: `AccessTokenServiceTest#otherAlgorithms`（HS512） [Unit]
- C08: `AccessTokenServiceTest#otherAlgorithms`（RS256） [Unit]
- C09: `AccessTokenServiceTest#malformed`（5つの値） [Unit] — 5つの引数は同じ IN・OU のため1列にした
- C10: `AccessTokenServiceTest#expiredFromHelper` [Unit]
- C11: `AccessTokenServiceTest#messageHasNoToken` [Unit]
- C12: `AccessTokenApiIT#missingToken` [IT]
- C13: `AccessTokenApiIT#invalidTokens`（JWT でない） [IT]
- C14: `AccessTokenApiIT#invalidTokens`（署名の書き換え） [IT]
- C15: `AccessTokenApiIT#invalidTokens`（alg none） [IT]
- C16: `AccessTokenApiIT#invalidTokens`（HS512） [IT]
- C17: `AccessTokenApiIT#expiryBoundary`（4分59秒） [IT]
- C18: `AccessTokenApiIT#expiryBoundary`（5分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02・C03（Unit）と C17・C18（IT）は同じ期限の境界。さらに `TokenExpiryTest#expiryBoundary（access token, 5 minutes）`（ドメインの表）も同じ境界で、3層で重なる。IT は保護された API の配線と 401 の応答を見るため価値がある。ドメインと Unit の片方はまとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C04・C06・C07（Unit）と C14・C15・C16（IT）、C09 と C13 は、層が違う同じ組。IT は応答に値が出ないことと入口の理由のログも見る。認証の失敗の場合として決まりで必要なため、まとめる候補（Unit 側を絞る）にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C03（期限ちょうど）と C10（正しい鍵の期限切れ）は同じ OU（TOKEN_EXPIRED）。C10 は期限から大きく過ぎた場合で、境界ではない。C10 はまとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- RS256 と別の鍵の HS256 は IT では確かめていない（Unit だけ）。


### アクセストークンの認証（AccessTokenAuthenticationProvider・保護された API の利用者）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AccessTokenAuthenticationProvider） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.2 | └ H2（保護された API） |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[トークンの検証]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 通る | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 通らない（期限切れ） |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3 | **[利用者]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 有効・管理者 | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 有効・一般 |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.3 | └ 停止中・一般 |   | ◯ |   |   |   | ◯ |   |   |   |   | ◯ |
| IN | IN-3.4 | └ 停止中・管理者 |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ 存在しない（削除された） |   |   |   | ◯ |   |   |   |   | ◯ |   |   |
| IN | IN-3.6 | └ トークンの発行の後に DB で管理者の印を付けた |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.7 | └ 停止の後に再開した |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4 | **[認証の種類]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ Bearer トークン | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ ユーザー名とパスワード |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 認証済みの主体（利用者の ID・メールアドレス・DB の管理者の印） | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 200 で、利用者の ID・メールアドレス・管理者の印が DB のとおり |   |   |   |   |   |   |   | ◯ |   |   | ◯ |
| OU | OU-1.3 | └ 管理者の印が DB の今の値（true） |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.4 | └ USER_SUSPENDED |   | ◯ | ◯ |   |   | ◯ |   |   |   |   | ◯ |
| OU | OU-1.5 | └ USER_NOT_FOUND |   |   |   | ◯ |   |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ 検証の理由（TOKEN_EXPIRED）がそのまま出る |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.7 | └ 401 AUTHENTICATION_REQUIRED（入口のログに理由） |   |   |   |   |   |   |   |   | ◯ |   | ◯ |
| OU | OU-2 | **[読み取り]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 利用者を読まない |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ 利用者を1回だけ読み、停止の別の問い合わせをしない |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3 | **[対応]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ Bearer だけを受け持つ |   |   |   |   |   |   | ◯ |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `AccessTokenAuthenticationProviderTest#activeUser` [Unit]
- C02: `AccessTokenAuthenticationProviderTest#suspendedUser` [Unit]
- C03: `AccessTokenAuthenticationProviderTest#suspendedAdministrator` [Unit]
- C04: `AccessTokenAuthenticationProviderTest#missingUser` [Unit]
- C05: `AccessTokenAuthenticationProviderTest#invalidToken` [Unit]
- C06: `AccessTokenAuthenticationProviderTest#readsTheUserOnce` [Unit]
- C07: `AccessTokenAuthenticationProviderTest#supportsOnlyBearer` [Unit]
- C08: `AccessTokenApiIT#validToken` [IT]
- C09: `AccessTokenApiIT#userGone` [IT]
- C10: `AccessTokenApiIT#adminFlagFromDatabase` [IT]
- C11: `AccessTokenApiIT#suspendedUser` [IT] — 停止で 401、再開で 200 の流れを1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 と C06 は同じ IN（停止中の一般の利用者）で、C06 は読み取りの回数を足しただけ。同じ層のため、C02 を C06 にまとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C02（Unit）と C11（IT）、C04 と C09 は、層が違う同じ組。IT は入口の応答と、実際の DB の行を消した場合を見るため価値がある。停止中・存在しない利用者の拒否は決まり（利用者の状態の判定はサーバー側で）で必要なため、まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C03（停止中の管理者・Unit）は、SuspendedUserAuthenticationIT#suspendedAdministrator（停止の表）と同じ組で層が違う。


### TokenAuthenticationEntryPoint（認証が要る要求の 401 の応答とログ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[例外]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ TokenAuthenticationException（TOKEN_MALFORMED） |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ TokenAuthenticationException（TOKEN_INVALID） | ◯ |   | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ TokenAuthenticationException（TOKEN_EXPIRED） |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ TokenAuthenticationException（USER_NOT_FOUND） |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ TokenAuthenticationException（USER_SUSPENDED） |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.6 | └ トークンの無い要求（InsufficientAuthenticationException） |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.7 | └ メッセージにトークンの値を含む InsufficientAuthenticationException |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[ログの水準]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 既定 | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ DEBUG |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 401 AUTHENTICATION_REQUIRED を共通の書き手で書く | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 応答にトークンの値が出ない |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[ログ]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ DEBUG を1件、理由の名前を含む |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-2.2 | └ 理由が TOKEN_MISSING |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.3 | └ ログのキーと文にトークンの値が出ない |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `TokenAuthenticationEntryPointTest#writesUnauthorized` [Unit]
- C02: `TokenAuthenticationEntryPointTest#logsReason`（TOKEN_MALFORMED） [Unit]
- C03: `TokenAuthenticationEntryPointTest#logsReason`（TOKEN_INVALID） [Unit]
- C04: `TokenAuthenticationEntryPointTest#logsReason`（TOKEN_EXPIRED） [Unit]
- C05: `TokenAuthenticationEntryPointTest#logsReason`（USER_NOT_FOUND） [Unit]
- C06: `TokenAuthenticationEntryPointTest#logsReason`（USER_SUSPENDED） [Unit]
- C07: `TokenAuthenticationEntryPointTest#missingToken` [Unit]
- C08: `TokenAuthenticationEntryPointTest#noTokenValue` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02〜C07 の理由のログは、`AccessTokenApiIT`（アクセストークンの発行と検証の表の C12〜C18 など）が入口のログを捕まえて同じ理由を確かめる。IT は実際のフィルターの並びで同じ入口に届くことを見るため価値がある。Unit 側は全理由を網羅する役目があり、まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。


### OriginVerifier（送り元の確かめ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[Origin]** |   |   |   |   |
| IN | IN-1.1 | └ サーバーと同じ（スキーム・ホスト・ポート） | ◯ |   |   |   |
| IN | IN-1.2 | └ 別のホスト |   | ◯ |   |   |
| IN | IN-1.3 | └ 同じホストで別のポート |   |   | ◯ |   |
| IN | IN-1.4 | └ 無い |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |
| OU | OU-1.1 | └ 例外を投げない | ◯ |   |   |   |
| OU | OU-1.2 | └ ORIGIN_NOT_ALLOWED の業務例外 |   | ◯ |   |   |
| OU | OU-1.3 | └ 業務例外（種類は見ない） |   |   | ◯ | ◯ |
| OU | OU-2 | **[ログ]** |   |   |   |   |
| OU | OU-2.1 | └ WARN を1件、Origin の有無（false）だけ |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `OriginVerifierTest#matches` [Unit]
- C02: `OriginVerifierTest#mismatch` [Unit]
- C03: `OriginVerifierTest#differentPort` [Unit]
- C04: `OriginVerifierTest#missingOrigin` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C04 と `TokenApiIT#originChecked`（更新の表 C16・C17）、`PgAuthFlowIT#failures`（同 C18）は同じ組で層が違う。IT は更新とログアウトの API に検査がつながることを見るため価値がある。


### RefreshCookies（リフレッシュトークンの Cookie）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ 発行（24時間） | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ 消す |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 要求から読む |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[要求の Cookie]** |   |   |   |   |   |   |
| IN | IN-2.1 | └ ほかの Cookie と並んで、リフレッシュの Cookie がある |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ Cookie が無い |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ リフレッシュの Cookie が空 |   |   |   |   | ◯ |   |
| IN | IN-2.4 | └ 関係のない Cookie だけ |   |   |   |   |   | ◯ |
| OU | OU-1 | **[Set-Cookie]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ 名前と値・Max-Age=86400・Path=/api/auth/session・HttpOnly・Secure・SameSite=Strict | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 同じ名前とパスで Max-Age=0、属性も同じで値を含まない |   | ◯ |   |   |   |   |
| OU | OU-2 | **[読み取り]** |   |   |   |   |   |   |
| OU | OU-2.1 | └ 値が RefreshTokenValue で返る |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ null |   |   |   | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RefreshCookiesTest#issuedAttributes` [Unit]
- C02: `RefreshCookiesTest#clearMatchesIssue` [Unit]
- C03: `RefreshCookiesTest#reads` [Unit]
- C04: `RefreshCookiesTest#readsNothing`（無い） [Unit]
- C05: `RefreshCookiesTest#readsNothing`（空） [Unit]
- C06: `RefreshCookiesTest#readsNothing`（関係のない Cookie） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と `LoginApiIT#success`・`PgAuthFlowIT#loginRefreshAndLogout`（ログインの表）は同じ Cookie の属性を見る。IT は実際の応答の Set-Cookie を見るため価値があるが、属性の網羅は Unit に任せて IT は Cookie があることだけにまとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C02 と `TokenApiIT#refreshRotates`・`LogoutApiIT#logsOut`（Max-Age=0 とパス）は層が違う同じ組。


### 利用停止中の利用者の認証の3つの入口（SuspendedUserAuthenticationIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者]** |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 一般の利用者 | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-1.2 | └ 管理者 |   |   |   |   |   | ◯ |   |
| IN | IN-2 | **[停止の前の状態]** |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ログイン済み（アクセストークンとリフレッシュトークンあり） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.3 | └ 2回の失敗 |   |   |   | ◯ |   |   |   |
| IN | IN-3 | **[停止の仕方]** |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 停止とまとめての無効化（契約の口） | ◯ | ◯ |   | ◯ | ◯ | ◯ |   |
| IN | IN-3.2 | └ 停止の列だけを確定し、リフレッシュトークンを無効にしない |   |   | ◯ |   |   |   | ◯ |
| IN | IN-3.3 | └ 停止の後に再開 |   |   |   | ◯ | ◯ |   |   |
| IN | IN-4 | **[入口]** |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ アクセストークンで保護された API | ◯ | ◯ |   | ◯ | ◯ |   | ◯ |
| IN | IN-4.2 | └ トークンの更新 | ◯ | ◯ | ◯ | ◯ |   |   | ◯ |
| IN | IN-4.3 | └ ログイン（正しいパスワード・誤ったパスワード。再開の前後の流れの中） |   |   |   | ◯ |   |   |   |
| IN | IN-4.4 | └ 管理の API（確認・一覧・招待の作成） |   |   |   |   |   | ◯ |   |
| IN | IN-5 | **[時刻]** |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ アクセストークンの発行から1分で停止、2分の直前、2分で再開、5分の直前、5分 |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[拒否の応答]** |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 401 で、それぞれの入口の code（AUTHENTICATION_REQUIRED・REFRESH_FAILED） | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |
| OU | OU-1.2 | └ 本文に停止の印・アクセストークン・メールアドレスが出ず、新しいリフレッシュトークンを渡さない | ◯ | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.3 | └ 同じ入口のほかの失敗（無効化済みのトークン・書き換えたトークン）と応答が同じ |   | ◯ |   |   |   |   |   |
| OU | OU-2 | **[事後の状態]** |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 停止中の更新とアクセストークンの認証は監査に残らない | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ ロックの失敗の数は停止の前の値のまま |   |   |   | ◯ |   |   |   |
| OU | OU-2.3 | └ リフレッシュトークンは無効にされないまま（行の数も変わらない） |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ 再開の後、誤ったパスワードは停止の前の数から数え続け、正しいパスワードで 0 に戻る |   |   |   | ◯ |   |   |   |
| OU | OU-2.5 | └ 再開の後、新しいトークンで3つの入口がすべて通り、停止の前のリフレッシュトークンは拒否のまま |   |   |   | ◯ |   |   |   |
| OU | OU-2.6 | └ 停止の前のアクセストークンは停止中は 401、再開の後は期限まで 200、期限ちょうどで 401 |   |   |   |   | ◯ |   |   |
| OU | OU-2.7 | └ 管理の API は 401 で、監査の行・招待の行が増えず、停止と管理者の印は変わらない |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[問い合わせ]** |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 停止の判定のために問い合わせが増えない（アクセストークンの要求と更新で利用者の読み取りが1回） |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `SuspendedUserAuthenticationIT#tokenEntriesRejectWithoutAudit` [IT] — アクセストークンと更新の2つの入口（ログインの段は消した。下の変換メモ）
- C02: `SuspendedUserAuthenticationIT#responsesAreIndistinguishable` [IT] — 更新とアクセストークンの2つの入口（ログインの段は消した）
- C03: `SuspendedUserAuthenticationIT#refreshOfSuspendedUserRollsBack` [IT]
- C04: `SuspendedUserAuthenticationIT#resumeAcceptsAgain` [IT] — 一連の流れを1列にした
- C05: `SuspendedUserAuthenticationIT#accessTokenTimeline` [IT]
- C06: `SuspendedUserAuthenticationIT#suspendedAdministrator` [IT]
- C07: `SuspendedUserAuthenticationIT#noExtraQueries` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と C02 は、停止の後の2つの入口（アクセストークン・更新）の拒否（OU-1.1・1.2）が重なる。C01 は監査、C02 は他の失敗との見分けのつかなさを足す。同じ準備を共有できるため、まとめる候補（決まりで必要な失敗の場合のため消す候補にはしない）。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 残した（まとめない）: C04（再開の後に誤ったパスワードで続けて数える）は、`LoginServiceTest#countsOnAfterResume`（Unit）と目的が同じ。Unit 側は実際には停止を経ていないため、IT が本物の確認になる。Unit 側をまとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C05 の再開の後の期限は、`AccessTokenApiIT#expiryBoundary`（期限の境界）と重なるが、停止と再開を挟む点が違う。
- 消した: C01 のログインの段（ロック中で停止した利用者の正しい・誤ったパスワードのログインが 401 AUTHENTICATION_FAILED・トークンなし・監査に1件ずつ・失敗の数が 5 のまま）と、C02 のログインの段（停止中の正しいパスワードと、別の利用者の誤ったパスワードの応答が同じ）（残す側は `LoginApiIT#suspendedLoginsAreIndistinguishable`（ログインの表 C08）と C04）。本体は停止の判定をロックの判定より前に置き、停止中はロックの有無によらず同じ分岐（失敗回数とロックの期限を読んだ値のまま書き、`ACCOUNT_SUSPENDED` の出来事を出して `AUTHENTICATION_FAILED`）を通る。C08 は停止中・ロック中で停止の両方の応答が誤ったパスワードと同じこと（本文に停止の印もトークンも無い）と、SQL の並び（監査の追記を含む）と照合の回数を確かめ、失敗の数が変わらないことは C04 が確かめる。トークンの更新とアクセストークンの認証の段は、停止の判定の決まり（`project.md`）の裏付けのため残した。
- 重複候補: C03（停止の列だけで更新が拒否）は、`TokenRefreshServiceTest#suspendedUser`（更新の表 C08）の IT 版。
- C06 の管理の API の拒否は access の表（管理の API の入口）とも関わる。

### RefreshTokenRevocationService（利用者のリフレッシュトークンのまとめての無効化）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[無効にできる行]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ある（件数は任意） | ◯ | ◯ |   | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 無い |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ ログインで作った2行（結合テスト） |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-1.4 | └ ログインで作った1行（結合テスト） |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[時計]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 注入した時計を進めた | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[トランザクション]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 呼び出し元のトランザクションの外 |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.2 | └ 停止と一緒に行い、呼び出し元が巻き戻す |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.3 | └ 停止と一緒に行い、確定する（別の利用者もトークンを持つ） |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.4 | └ 停止・再開の後にもう一度停止する |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.5 | └ 停止と一緒に行い、確定する（その利用者だけ） |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4 | **[ログの水準]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ DEBUG |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ |
| IN | IN-4.2 | └ INFO |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-5 | **[結果の型を直接作る]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 負の件数 |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-5.2 | └ 0 件 |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1 | **[戻り値]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 無効にした行の数を返す |   | ◯ |   |   |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-1.2 | └ 0 件でも成功（RevokeAllResult の 0） |   |   | ◯ |   |   |   | ◯ |   |   |   | ◯ |   |
| OU | OU-1.3 | └ IllegalArgumentException |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[DB への指示・事後の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 注入した時計の時刻で1回だけ無効化を指示する | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ IllegalTransactionStateException で、何も無効にしない（有効な行が2つのまま） |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.3 | └ 停止も無効化も巻き戻る（停止していない・有効な行が2つ） |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.4 | └ 停止と無効化が残り（有効な行 0）、別の利用者の行と停止の印は変わらない |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.5 | └ 再開しても無効にした行は戻らず、止め直しの無効化は 0 件 |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ DEBUG を1件、キーは利用者の ID と件数だけで、ハッシュを含まない |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 何も出さない |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ 結合テストの出力の DEBUG の行のキー（ログの1行に共通のキーを除く）が userId・revoked だけで、revoked が 1、userId が止めた利用者 |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `RefreshTokenRevocationServiceTest#usesInjectedClock` [Unit]
- C02: `RefreshTokenRevocationServiceTest#returnsCount` [Unit]
- C03: `RefreshTokenRevocationServiceTest#zeroIsSuccess` [Unit]
- C04: `RefreshTokenRevocationServiceTest#logsOnlyUserIdAndCount` [Unit]
- C05: `RefreshTokenRevocationServiceTest#notLoggedAtInfo` [Unit]
- C06: `RefreshTokenRevocationServiceTest#resultRejectsNegative`（負） [Unit]
- C07: `RefreshTokenRevocationServiceTest#resultRejectsNegative`（0） [Unit]
- C08: `RefreshTokenRevocationServiceIT#requiresTransaction` [IT]
- C09: `RefreshTokenRevocationServiceIT#rollbackUndoesBoth` [IT]
- C10: `RefreshTokenRevocationServiceIT#commitKeepsBoth` [IT]
- C11: `RefreshTokenRevocationServiceIT#resumeDoesNotRestoreTokens` [IT] — 停止・再開・止め直しの一連の流れを1列にした
- C12: `RefreshTokenRevocationServiceIT#debugLineKeys` [IT]（3巡目 伏せ字で足した。もとの `AuthSecretLeakIT.Suspension#noSecretsAndMaskedTypes` の確かめ3を移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 移した（3巡目 伏せ字）: もとの表「認証の操作でログに秘密が出ないこと（SecretLeakIT）」の C02（`AuthSecretLeakIT.Suspension#noSecretsAndMaskedTypes`）の確かめ3（まとめての無効化の DEBUG の行のキーが userId・revoked だけ。もとの OU-1.4）を C12 へ移した。もとはメソッドの呼び出しの追跡の入口の行のキーとの差で見ていたが、C12 は追跡を有効にせず、テストの間だけこの部品のロガーを DEBUG にして、ログの1行に共通のキー（時刻・水準・ロガー・スレッド・文・トレースID・スパンID）との差で見る。
- 重複候補（3巡目 伏せ字）: C12（IT）と C04（Unit。DEBUG を1件、キーは利用者の ID と件数だけ）は同じ OU の組を層を変えて見る。C04 は DEBUG の件数とハッシュが無いことも見て、C12 は実際の JSON の行のキーを見る。まとめる候補（小さい）。
- 残した（まとめない）: C03（Unit の 0 件）と C07（RevokeAllResult の 0）は同じ OU で、C03 は C07 の受け入れに頼る。まとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C03（Unit）と C11 の止め直しの 0 件（IT）は「無効にできる行が無いと 0 件で成功」が重なる。IT は実際の DB の条件付きの更新を通すため価値がある。DB の層の同じ確認は `RefreshTokenRepositoryIT#revokeAllActiveWithoutActiveRows`（別の表）にもある。
- 重複候補: C10（停止とまとめての無効化を確定）は、利用者の管理の停止の API の結合テスト（user の表）と重なる可能性がある [要確認: user・admin の側の停止の IT が同じ事後の状態を見ているか]。


### RefreshTokenCleanupJob（期限切れのリフレッシュトークンの定期の削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[削除の結果]** |   |   |   |
| IN | IN-1.1 | └ 1回で上限未満（3行） | ◯ |   |   |
| IN | IN-1.2 | └ 上限（1000）ちょうどが2回続いた後に5行 |   | ◯ |   |
| IN | IN-1.3 | └ DB の例外 |   |   | ◯ |
| OU | OU-1 | **[戻り値]** |   |   |   |
| OU | OU-1.1 | └ 消した行の合計 | ◯ | ◯ |   |
| OU | OU-1.2 | └ −1 |   |   | ◯ |
| OU | OU-2 | **[削除の指示]** |   |   |   |
| OU | OU-2.1 | └ 区切りが今の7日前・上限が 1000 | ◯ |   |   |
| OU | OU-2.2 | └ 上限ちょうどの間は繰り返す（3回） |   | ◯ |   |
| OU | OU-3 | **[ログ]** |   |   |   |
| OU | OU-3.1 | └ INFO を1件、消した件数を含む | ◯ |   |   |
| OU | OU-3.2 | └ ERROR を1件、スタックトレース付き（例外は投げない） |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `RefreshTokenCleanupJobTest#logsCount` [Unit]
- C02: `RefreshTokenCleanupJobTest#repeatsBatches` [Unit]
- C03: `RefreshTokenCleanupJobTest#failureLogged` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。DB の層の1回あたりの上限の削除は `RefreshTokenRepositoryIT#deleteInBatches`（別の表）が受け持ち、層が違う。
- 定期の実行の設定（cron）が効くかは確かめていない。既定の値は AuthPropertiesDefaultsTest（別の表）で見る。

### LockAdministrationService（利用者の管理に向けたロックの見え方と失敗の数の戻し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ lockViewsOf（一覧の見え方） | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ prepareFailureReset（1段目） |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ |   | ◯ | ◯ | ◯ |   |
| IN | IN-1.3 | └ completeFailureReset（2段目） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-2 | **[lockViewsOf の入力]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ロック中・解除の時刻ちょうど・失敗だけの3人を、決まった順で | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 行の無い利用者 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 空の一覧 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 同じ ID が2つ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 負の ID を含む |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[1段目の行]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 失敗 1 以上 |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.2 | └ 失敗 5・解除の時刻を過ぎた |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 失敗 0・解除の時刻あり |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ 行なし |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.5 | └ 失敗 0・解除の時刻なし |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ 排他を取れない（Busy） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.7 | └ ID が 0 または負 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3.8 | └ 先に別の利用者の2段目を書いた後に Busy（結合テスト・呼び出し元が巻き戻す） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4 | **[2段目の行]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ ある |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |
| IN | IN-4.2 | └ 無い |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |
| IN | IN-4.3 | └ ID が負 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1 | **[lockViewsOf の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 求めた順で、時計の時刻で判定した見え方を返す | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 空の見え方（NONE） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 問い合わせをせず空を返す |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 重なった ID を1回だけ問い合わせる |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ IllegalArgumentException |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[1段目の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ Ready |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.2 | └ NothingToReset（書き込みも行の作成もしない） |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.3 | └ Busy（待ち合わせの点を通らない） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.4 | └ 行の排他の直後に待ち合わせの点を1回通り、行なしでは通らない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ IllegalArgumentException（排他を取りにいかない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.6 | └ 例外は出ず、先に書いた分も巻き戻り、両方の失敗の数が元のまま |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3 | **[2段目の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 失敗 0・解除の時刻なしを1回の明示の更新で書き、行を作らない |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ IllegalStateException |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   | ◯ |
| OU | OU-3.3 | └ IllegalArgumentException |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.4 | └ 失敗の数が 0 になる（結合テスト） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.5 | └ 行の数が 0 のまま（結合テスト） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `LockAdministrationServiceTest#judgesWithClock` [Unit]
- C02: `LockAdministrationServiceTest#missingRow` [Unit]
- C03: `LockAdministrationServiceTest#emptyIds` [Unit]
- C04: `LockAdministrationServiceTest#duplicatesAndDummyIds`（重なり） [Unit]
- C05: `LockAdministrationServiceTest#duplicatesAndDummyIds`（負の ID） [Unit]
- C06: `LockAdministrationServiceTest#prepareReady`（失敗 1） [Unit]
- C07: `LockAdministrationServiceTest#prepareReady`（解除の時刻を過ぎた） [Unit]
- C08: `LockAdministrationServiceTest#prepareReady`（失敗 0・解除の時刻あり） [Unit]
- C09: `LockAdministrationServiceTest#prepareNothingToReset`（行なし） [Unit]
- C10: `LockAdministrationServiceTest#prepareNothingToReset`（失敗 0・解除の時刻なし） [Unit]
- C11: `LockAdministrationServiceTest#prepareBusy` [Unit]
- C12: `LockAdministrationServiceTest#barrierRightAfterLock` [Unit]
- C13: `LockAdministrationServiceTest#complete` [Unit]
- C14: `LockAdministrationServiceTest#unexpectedInputs`（2段目で行なし） [Unit]
- C15: `LockAdministrationServiceTest#unexpectedInputs`（1段目で 0・負） [Unit]
- C16: `LockAdministrationServiceTest#unexpectedInputs`（2段目で負） [Unit]
- C17: `FailureResetPortIT#busyRollsBack` [IT]
- C18: `FailureResetPortIT#readyAndComplete`（行あり） [IT]
- C19: `FailureResetPortIT#readyAndComplete`（行なし） [IT]
- C20: `FailureResetPortIT#completeCreatesNoRow` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 の見え方の判定は `LockViewTest`（ドメインの表）の C03〜C05 と重なる。サービスは時計と順番の受け渡しを見るため、判定の場合分けは LockViewTest に任せ、C01 は1件に絞るまとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C06（Unit）と C18（IT）、C09 と C19、C14 と C20 は層が違う同じ組。IT は実際の行の排他と、行を作らないことを行の数で確かめるため価値がある。Unit 側はまとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C11（Busy）と C17（IT の Busy）は同じ OU を含むが、C17 は巻き戻しの形を見るため別の価値がある。


### 署名鍵（SigningKeyProvider と起動）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（SigningKeyProvider） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.2 | └ アプリの起動（結合テスト） |   |   |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[署名鍵]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 32 バイトの Base64 | ◯ |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.2 | └ 31 バイトの Base64 |   | ◯ |   |   |   |   |   | ◯ |   |
| IN | IN-2.3 | └ null |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ 空の文字列 |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.5 | └ 空白だけ |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.6 | └ Base64 でない値 |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.7 | └ 設定なし（起動） |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ HMAC-SHA256 の 32 バイトの鍵になる | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 起動する |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.3 | └ IllegalStateException（起動が止まる） |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-2 | **[メッセージ]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 設定の名前と「32 バイト」を含み、鍵の値も原因も含まない |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 環境変数の名前を含む |   |   | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-2.3 | └ 鍵の値も原因も含まない |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.4 | └ 設定の名前を含む（根の原因） |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.5 | └ 「32 バイト」を含む（根の原因） |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[出力]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 標準出力のログに鍵の値が出ない |   |   |   |   |   |   |   | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `SigningKeyProviderTest#accepts32Bytes` [Unit]（3巡目 伏せ字で、部品の文字列に鍵が出ないことの表明を消した）
- C02: `SigningKeyProviderTest#rejects31Bytes` [Unit]
- C03: `SigningKeyProviderTest#rejectsMissing`（null） [Unit]
- C04: `SigningKeyProviderTest#rejectsMissing`（空） [Unit]
- C05: `SigningKeyProviderTest#rejectsMissing`（空白） [Unit]
- C06: `SigningKeyProviderTest#rejectsNonBase64` [Unit]
- C07: `SigningKeyStartupIT#missingKey` [IT]
- C08: `SigningKeyStartupIT#shortKey` [IT]
- C09: `SigningKeyStartupIT#validKey` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（3巡目 伏せ字）: C01 の、部品（SigningKeyProvider）の文字列の形に鍵の値が出ないことの表明。本体の型ごとの toString の上書きを外したため。OU-1.1 から「文字列の形に鍵が出ない」を外した（鍵の長さとアルゴリズムの確かめは残る）。起動のログに鍵の値が出ないことは C08・C09（OU-3.1）が確かめる。
- 重複候補: C02（Unit）と C08（IT）は同じ 31 バイトの拒否。IT は起動の全体が止まることと出力に鍵が出ないことを見る（秘密の漏れの確かめ）ため価値がある。C01 と C09 も同じ扱い。
- 重複候補: C03〜C05 と C07 は「鍵が無い」の同じ組で層が違う。IT は起動を1回するため重いが、起動が止まることの本物の確認のため残す価値がある。


### 認証の設定（AuthProperties の既定値と起動）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（application.yaml と Java の既定値を比べる） | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ アプリの起動（結合テスト） |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 設定の束ねだけ（単体。application.yaml を読ませた ApplicationContextRunner で AuthProperties・PasswordProperties を束ねる） |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[設定]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ トークンの有効期間 | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ ロックのしきい値と長さ |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ パスワードのコストと定期の削除（保持の期間・cron） |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 秘密の設定（署名鍵・初期管理者のメールアドレスとパスワード） |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.5 | └ 何も設定しない |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.6 | └ しきい値 3・長さ 10 分・アクセストークン 2 分に変える |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.7 | └ 範囲外の値（しきい値 0） |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.8 | └ 範囲外の値（ロックの長さ 0 秒） |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.9 | └ 範囲外の値（アクセストークン 0 秒） |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.10 | └ 範囲外の値（bcrypt のコスト 32） |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[既定値]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ YAML と Java の既定値が同じ（5m・24h） | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ YAML と Java の既定値が同じ（5・30m） |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ YAML と Java の既定値が同じ（12、保持の期間と cron も一致） |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ YAML の既定値が空 |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ 束ねた値が 5分・24時間・5・30分・7日 |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2 | **[変えた設定]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ アクセストークンが 2 分になり、3回目の失敗でロックする |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.2 | └ 起動が止まる（文脈が作れない。`hasFailed()`） |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.3 | └ 止まった原因が値の検証（`BindValidationException`） |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AuthPropertiesDefaultsTest#tokenLifetimes` [Unit]
- C02: `AuthPropertiesDefaultsTest#lock` [Unit]
- C03: `AuthPropertiesDefaultsTest#passwordAndCleanup` [Unit]
- C04: `AuthPropertiesDefaultsTest#secretsAreEmpty` [Unit]
- C05: `AuthSettingsBindingTest#defaults` [Unit]（2巡目 段1で `AuthSettingsIT#defaults` から移した）
- C06: `AuthSettingsIT#changedSettings` [IT]
- C07: `AuthSettingsBindingTest#outOfRange`（しきい値 0） [Unit]（2巡目 段1で `AuthSettingsIT#outOfRange` から移した。C08〜C10 も同じ）
- C08: `AuthSettingsBindingTest#outOfRange`（長さ 0 秒） [Unit]
- C09: `AuthSettingsBindingTest#outOfRange`（アクセストークン 0 秒） [Unit]
- C10: `AuthSettingsBindingTest#outOfRange`（コスト 32） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C02 と C05 は既定値の値（5分・24時間・5・30分）が重なる。C05 は実際に束ねられた値を見る（YAML の既定値を通る）ため、C01〜C03 と組み合わせると二重。2巡目 段1で C05 を単体（設定の束ねだけ）へ移したため、アプリの起動は要らなくなった。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 移した（2巡目 段1）: C05・C07〜C10 は、アプリ全体を起動していた `AuthSettingsIT#defaults`・`#outOfRange`（起動5回）を、`AuthSettingsBindingTest`（`ApplicationContextRunner` に `application.yaml` を読ませ、`@EnableConfigurationProperties` で `AuthProperties`・`PasswordProperties` を束ねる）へ移した。既定値と範囲は設定の型の `@DefaultValue` と Bean Validation（`@Min`・`@Max`・`@DurationMin`）だけで決まり、内部DB・Web は関わらない。起動が止まることは文脈が作れないこと（`hasFailed()`）で見る。もとの「例外が出る」の確かめに、原因が値の検証（`BindValidationException`）であることを足した（もとの要確認「失敗の原因が狙いの設定か」は、原因の種類までは言えるようになった。どの項目かまでは見ない）。C06 は内部DB とログインを使うため `AuthSettingsIT` に残した。

### InitialAdminRescueListener（初期管理者の救済の知らせの受け手）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[救済の対象の利用者]** |   |   |   |
| IN | IN-1.1 | └ 無効にできるリフレッシュトークンあり | ◯ |   |   |
| IN | IN-1.2 | └ 無効にできるリフレッシュトークンなし（ログは DEBUG） |   | ◯ |   |
| IN | IN-1.3 | └ 受け手のメソッドの宣言 |   |   | ◯ |
| OU | OU-1 | **[処理]** |   |   |   |
| OU | OU-1.1 | └ 行を作ってから失敗 0・解除の時刻なしにし、その後にリフレッシュトークンをすべて無効にする（ほかの操作をしない） | ◯ |   |   |
| OU | OU-1.2 | └ 誤りにならない |   | ◯ |   |
| OU | OU-2 | **[ログ]** |   |   |   |
| OU | OU-2.1 | └ DEBUG を1件、キーは利用者の ID と件数だけ |   | ◯ |   |
| OU | OU-3 | **[宣言]** |   |   |   |
| OU | OU-3.1 | └ 出来事の受け手で、救済のトランザクションに必ず入り（MANDATORY）、順が 0 |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InitialAdminRescueListenerTest#resetsAndRevokes` [Unit]
- C02: `InitialAdminRescueListenerTest#noActiveToken` [Unit]
- C03: `InitialAdminRescueListenerTest#joinsTheRescueTransaction` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。救済の全体の流れの結合テストは user の側にある [要確認: user の救済の IT が、この受け手の事後の状態（失敗の数・トークン）を見ているか]。
- C02 の DEBUG のキーの形は `RefreshTokenRevocationServiceTest#logsOnlyUserIdAndCount` と同じ形で、別のクラスのログ。


### 認証の出来事（AuthenticationEvent の発行と監査の記録）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 成功のログイン | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 存在しないメールアドレスのログイン |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ 5回の失敗の後の正しいパスワード（ロック中） |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 有効な Cookie でログアウト |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.5 | └ 知らない Cookie でログアウト |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.6 | └ 確定の後の受け手が例外を投げる状態でログイン・更新・失敗・ログアウト |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.7 | └ ログインとログアウト（出来事の文字列の形を見る） |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.8 | └ 10 人・20 人の同時の成功のログイン（監査の書き込みの直前でそろえる） |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1 | **[出来事]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ LOGIN_SUCCEEDED が1件で、時刻・入力のメールアドレス・利用者の ID・送り元・User-Agent・追跡の ID がそろい、理由なし | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ LOGIN_FAILED・USER_NOT_FOUND が1件で、入力のメールアドレスあり・利用者の ID なし |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 理由 ACCOUNT_LOCKED が1件 |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ LOGGED_OUT が1件で、利用者のメールアドレスあり |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.5 | └ 出ない |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.6 | └ 出来事の文字列にパスワード・Cookie の値・ハッシュが出ない |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[応答]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ ログイン 200・更新 200・失敗 401・ログアウト 204 で変わらない |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ すべて 200 |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-3 | **[監査の記録]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ LOGIN_SUCCEEDED の監査の行が要求の数だけあり、記録の失敗と接続の待ちの時間切れのログが無い |   |   |   |   |   |   |   | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AuthEventsIT#loginSucceeded` [IT]
- C02: `AuthEventsIT#loginFailed` [IT] — 存在しない・誤りの後のロックの流れを1列にした（確かめるのは最後の1件だけ）
- C03: `AuthEventsIT#unknownEmail` [IT]
- C04: `AuthEventsIT#logout`（有効な Cookie） [IT]
- C05: `AuthEventsIT#logout`（知らない Cookie） [IT]
- C06: `AuthEventsIT#listenerFailureDoesNotChangeResponses` [IT]
- C07: `AuthEventsIT#noSecrets` [IT]
- C08: `ConcurrentLoginAuditIT#simultaneousLoginsAreAllAudited`（10 人） [IT]
- C09: `ConcurrentLoginAuditIT#simultaneousLoginsAreAllAudited`（20 人） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01（IT）と `LoginServiceTest#success`・`#eventFields`（LoginService の表）は出来事の種類と項目が重なる。IT は送り元・追跡の ID を実際の要求から取ることを見るため価値がある。
- 重複候補: C02 は名前（three failure reasons）に対して、確かめているのはロックの1件だけ。USER_NOT_FOUND は C03、PASSWORD_MISMATCH は IT では確かめていない [要確認: テストの名前と中身の差]。C03 と `LoginServiceTest#unknownUser` は層が違う同じ組。
- 残した（まとめない）: C04・C05 と `LogoutServiceTest#revokes`・`#unknown`（ログアウトの表）は層が違う同じ組。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C07 は `SecretTypesTest#authenticationEventHidesEmail`（toString の表）と目的が近いが、C07 はメールアドレスではなくパスワードとトークンを見る。SecretLeak 系の IT とも重なり、まとめる候補。 段4の理由: 見る値（パスワードとトークン、メールアドレス）と層が違い、どちらも他方に含まれない。SecretLeakIT は決まりで要る。 3巡目 伏せ字で `SecretTypesTest` の文字列の形の表明を消した（`#authenticationEventKeepsEmail` に名前を変えた）ため、Unit との目的の重なりは無くなった。C07 は出来事の文字列（本体の上書きを外した後の record の既定の文字列）にパスワード・Cookie の値・ハッシュが出ないことをそのまま見る。
- 残した（まとめない）: C08 と C09 は同じ IN・OU で同時の数だけが違う（同じ層）。20 人はプールの上限に近い数を確かめる回帰のため、不具合の再現テストとして決まりで必要。まとめる候補（10 人を外す）にとどめる。 段4の理由: 不具合の再現のテスト（回帰）のため、まとめない。 10 人と 20 人を1つの表にしても流れるケースの数と行の数はほとんど変わらない。


### 構造の決まり（auth の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[規則]** |   |   |   |
| IN | IN-1.1 | └ auth から user.domain のエンティティと user.repository への依存 | ◯ |   |   |
| IN | IN-1.3 | └ auth・user から audit への依存 |   | ◯ |   |
| IN | IN-1.4 | └ user の外から User のパスワードのハッシュの読み出し |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |
| OU | OU-1.1 | └ 無い（違反なし） | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AuthBoundaryArchitectureTest#authUsesOnlyUserServiceOperations` [Arch]
- C03: `AuthBoundaryArchitectureTest#noDependencyOnAudit` [Arch]
- C04: `AuthBoundaryArchitectureTest#passwordHashStaysInUser` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3、依頼者の承認による）: C02（`AuthBoundaryArchitectureTest#userDoesNotDependOnAuth`。user から auth への依存なし）。`UserBoundaryArchitectureTest#dependsOnlyOnCommon` と規則を当てる元（`user..`）が同じで、その禁止の一覧に `auth..` があり、例外の扱いも同じ（どちらも `noClasses`、空を許す指定なし）ため、同じ依存はその規則が禁じる（`docs/pcl/backend/architecture.md` の依存してよい先の表）。
- 残した（まとめない）: C03 の user の側（user から audit への依存なし）は、`UserBoundaryArchitectureTest#dependsOnlyOnCommon` の禁止の一覧に audit が入っており、同じ規則を二重に確かめている（同じ層 [Arch]）。C03 は auth の側（auth から audit への依存なし）と同じ規則の中にあるため変えていない（2巡目 段3の依頼者の承認の範囲の外）。

| `backend/src/test/java/cherry/mastersmith/auth/AuthBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/AuthProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/LockPolicyTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/LockViewTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/RefreshTokenValuesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/SecretTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/TokenAuthenticationExceptionTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/domain/TokenExpiryTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/auth/postgres/PgAuthFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/AuthSchemaIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/LoginAttemptStateRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/LoginAttemptStateRepositoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/repository/RefreshTokenRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/AccessTokenServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/AuthPropertiesDefaultsTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/AuthSettingsBindingTest.java` | [Unit]（2巡目 段1で、`AuthSettingsIT#defaults`・`#outOfRange` を、`application.yaml` を読ませた `ApplicationContextRunner` の設定の束ねに移した） |
| `backend/src/test/java/cherry/mastersmith/auth/service/AuthSettingsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/FailureResetPortIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/InitialAdminRescueListenerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LockAdministrationServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LoginCommandTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LoginConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LoginServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/LogoutServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshTokenCleanupJobTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshTokenRevocationServiceIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/RefreshTokenRevocationServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/SigningKeyProviderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/service/SigningKeyStartupIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/service/TokenRefreshServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/AccessTokenApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/AccessTokenAuthenticationProviderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/AuthEventsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/ClientInfoTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/ConcurrentLoginAuditIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/LoginApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/LoginResponsePreferencesIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/LogoutApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/OriginVerifierTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/RefreshCookiesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/SuspendedUserAuthenticationIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/TokenApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/auth/web/TokenAuthenticationEntryPointTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/auth/web/WebSecretTypesTest.java` | [Unit] |
