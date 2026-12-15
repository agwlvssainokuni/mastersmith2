# PCL: user（利用者の機能）のバックエンドのテスト

`backend/src/test/java/cherry/mastersmith/user/` のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。テストの部品（`testsupport/`）は表にしていません。食い違ったときは、テストのコードを正とします。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/user/UserBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/user/domain/DisplayNameTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/DisplayTimeZoneInputTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/EmailAddressTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/FieldErrorsTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/InitialAdminRescueConditionTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/PasswordChangeValidationTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/PasswordChangedEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/PasswordPolicyTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/PasswordTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/PreferenceValuesTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/PreferencesValidationTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/ProfileValidationTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/RedactedTextTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/RequestOriginTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/SearchTextTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/TimeZoneNamePropertyTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/user/domain/TimeZoneNameTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/domain/UserProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/postgres/PgPasswordFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/user/postgres/PgPreferencesFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/user/repository/DisplayTimeZoneMigrationCompatibilityIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/repository/SavePreferencesStatementCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/repository/UserAdminQueriesIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/repository/UserRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/repository/UserRowLockRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/repository/UserRowLockRepositoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/repository/UserSchemaIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/DisplayTimeZoneKeptByOtherUpdatesIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/DummyPasswordHashTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/service/InitialAdminIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/InitialAdminInitializerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/service/InitialAdminPropertiesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/service/InitialAdminRescueIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/PasswordChangeConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/PreferencesPartialUpdateIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/UserAccountServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/service/UserAdminAccountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/UserAdminLockPortsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/UserCreationIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/UserPreferencesServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/ProblemTypeCatalogsTest.java` | [Unit]（段4で作った、機能をまたぐ問題の種類の表。もとの `UserProblemTypesTest#bilingual` と `UserProblemTypeCatalogTest` をまとめた。user の行だけをこの PCL に置く） |
| `backend/src/test/java/cherry/mastersmith/user/service/UserSummariesByIdsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/service/UserSuspensionIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/web/MePasswordApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/web/MePreferencesApiIT.java` | [IT]（段4で、もとの `MePreferencesDisplayTimeZoneApiIT` を組 `DisplayTimeZone`（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/user/web/MePreferencesQueryCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/web/MeRequestContextResolverTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/web/PreferencesRequestTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/user/web/PreferencesTraceExposureIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/user/web/UserSecretLeakIT.java` | [IT]（段4で、もとの `MeSecretLeakIT`・`PreferencesSecretLeakIT`・`MePreferencesLockTimeoutLeakIT`・`UserUniqueViolationSecretLeakIT`・`InitialAdminSecretLeakIT` の5クラスを、`PasswordAndPreferences`・`DisplayTimeZone`・`LockTimeout`・`UniqueViolation`・`InitialAdmin` の組（`@Nested`）にまとめた） |
内部DB を PostgreSQL にした結合テスト（`[Pg-IT]`）は `@InternalDbPostgresIT` の付いた2つで、明示の指定を付けたときだけ流れます。Testcontainers の対象DB を使うテスト（`[IT-TC]`）はこの機能にはありません。

## 表の目次

1. DisplayName（氏名の決まり）（26 列）
2. DisplayTimeZoneInput（表示のタイムゾーンの保存の入力）（2 列）
3. EmailAddress（メールアドレスの正規化・形の判定・伏せ字）（24 列）
4. FieldErrors（入力の誤りの業務エラーの組み立て）（2 列）
5. InitialAdminRescueCondition.code（救済の条件のつなぎ方）（10 列）
6. InitialAdminRescuedEvent・InitialAdminCreatedEvent（初期管理者の出来事）（7 列）
7. PasswordChangeValidation（パスワードの変更の入力の検証）（17 列）
8. PasswordChangedEvent（パスワードの変更の出来事）（9 列）
9. PasswordPolicy（パスワードの長さの決まり）（12 列）
10. Password（パスワードの値）（2 列）
11. Language・Theme・FontSize（言語・テーマ・文字の大きさの値の決まり）（20 列）
12. PreferencesValidation・Preferences（プリファレンスの保存の入力の検証と値）（17 列）
13. ProfileValidation・ProfileUpdate（管理者による氏名と言語の変更の検証）（13 列）
14. RedactedText（伏せ字の文字列）（2 列）
15. RequestOrigin（要求の送り手の情報）（4 列）
16. SearchText（一覧の検索の文字）（15 列）
17. TimeZoneName（表示のタイムゾーンの名前の門）（28 列）
18. UserProblemTypes・UserProblemTypeCatalog（利用者の問題の種類）（4 列）
19. 構造の決まり（user の境界）（3 列）
20. UserRepository（読み取り: findByEmail・findById・existsByRedactedEmail）（8 列）
21. UserRepository.savePreferences（プリファレンスの保存の1文）（12 列）
22. UserRepository.updatePasswordHashIfUnchanged（読んだハッシュが今の値のときだけ書く）（5 列）
23. UserRepository.updateSuspended（停止の列の更新）（4 列）
24. 利用者の表（users）のスキーマと移行（18 列）
25. UserRepository（管理の一覧の問い合わせと検索）（17 列）
26. UserRepository（管理の更新と1件の読み: updateProfile・updateAdminFlag・findAdminRow・findActiveAdminIds）（9 列）
27. UserRowLockRepository（利用者の行の排他）（18 列）
28. UserAccountService.verifyPassword（パスワードの照合）（10 列）
29. UserAccountService.createUser（利用者の作成）（22 列）
30. UserAccountService（読み取りの口: findById・findDisplayName・findLanguage・existsByEmail・findSummariesByIds）（16 列）
31. UserAccountService（停止・再開: isSuspended・setSuspended）（11 列）
32. UserAccountService（管理の一覧と氏名・言語の変更: findAdminPage・updateProfile）（14 列）
33. UserAccountService（排他の口と管理の印: lockAdminRowsInIdOrder・lockUserRow・findAdminSummary・setAdmin）（13 列）
34. UserAccountService.rescueInitialAdmin（初期管理者の救済）（15 列）
35. InitialAdminInitializer（起動のときの初期管理者の作成と救済）（24 列）
36. InitialAdminProperties（初期管理者の設定の文字列化）（3 列）
37. DummyPasswordHash（未登録のときに照合するダミーのハッシュ）（6 列）
38. UserPreferencesService（プリファレンスの読み書き: getPreferences・savePreferences）（13 列）
39. UserPreferencesService.changePassword（パスワードの変更）（12 列）
40. 表示のタイムゾーンの列がほかの更新で消えないこと（3 列）
41. POST /api/me/password（パスワードの変更の API）（23 列）
42. GET /api/me/preferences（プリファレンスの読み取りの API）（9 列）
43. PUT /api/me/preferences（4項目の保存の API）（15 列）
44. PUT /api/me/preferences（表示のタイムゾーンの項目）（24 列）
45. MeRequestContextResolver（要求の文脈の読み取り）（8 列）
46. PreferencesRequest・PreferencesResponse（プリファレンスの要求・応答の変換）（14 列）
47. 自分の設定の API（/api/me/）の秘密の漏れ（4 列）
48. GET・PUT /api/me/preferences の文の数と接続の数（2 列）

## 重複候補の要約

表ごとの「3. 変換メモ」に、重複が疑われる列の組を約 50 組挙げました（同じ層で完全に同じ組、一方が他方に含まれる組、層だけが違う組を含みます）。目立つものを、判断の強さの順に並べます。段3（重複を消す）で、下の「消した」の表の 6 組と、漏れの確かめの INFO の回 3 つ（`UserUniqueViolationSecretLeakIT#infoLevel`・`InitialAdminSecretLeakIT` の INFO の回・`MePreferencesLockTimeoutLeakIT#infoLevel`。残す側は同じクラスの TRACE の回で、本体にログの水準で分かれる経路は無い）を消しました（合わせて 14 列を外しました）。段4（重複をまとめる）で、5つの SecretLeakIT を `UserSecretLeakIT` の組（`@Nested`）にまとめ（Spring のテストの文脈の起動が4回から1回になった。初期管理者の組は、もとどおり自分でアプリを2回起こす。TRACE の確かめは全部残した）、同じ文脈と同じ準備の `MePreferencesDisplayTimeZoneApiIT` を `MePreferencesApiIT` の組 `DisplayTimeZone` にまとめ、`PUT /api/me/preferences` の一括代入の防止の3つの確かめと、保存が監査に残らない2つの確かめを、それぞれ1つの表（`#extraFieldsAreIgnored`・`#savingIsNotAudited`）にした。`MePasswordApiIT#changes` と `#adminCanChange` も、利用者の種類だけが違う同じ形のため1つの表にした。流れるケースの数は変わらない。そのほかのまとめる候補は、片方を消して他方に任せる形・代表の1件に絞る形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）・層が違う組・同じ準備で別の確認事項を見る組・性質ベースのテストとの重なり・Pg-IT のため、各表の変換メモに「残した（まとめない）」と理由を書きました。問題の種類の表は、段4の別の担当が、機能をまたいで同じ形の確かめ（文言・一覧が定義をそのまま返す・登録簿に重ならずに集まる）をルートのパッケージの `ProblemTypeCatalogsTest` の user の行にまとめ、同じカタログを2回登録したときの重なりの拒否（`UserProblemTypeCatalogTest#duplicateIsRefused`）は common の `ProblemTypeRegistryTest` が同じ分岐を確かめるため消しました（1 列を外した）。

### 同じ層で IN・OU の組が完全に同じ（段3で消した）

| 表 | 列の組 | 判断 |
|---|---|---|
| UserRepository.savePreferences | `UserRepositoryIT#keepLeavesTheZone` と `SavePreferencesStatementCountIT#zoneKeptWhenNotChanging` | 消した: 後者（残す側は前者） |
| UserRepository.savePreferences | `UserRepositoryIT#clearAndSet`（消す段）と `SavePreferencesStatementCountIT#nullZoneClearsTheColumn` | 消した: 後者（残す側は前者） |
| UserAccountService（読み取りの口） | `UserAccountServiceTest#findById`（ある）と `#summaryCarriesSuspension`（停止していない） | 消した: 後者の停止していない段（前者の要約の比較が停止の値も含む） |
| UserProblemTypes・UserProblemTypeCatalog | `UserProblemTypesTest#codeAndStatus` と `UserProblemTypeCatalogTest#catalog` | 消した: 前者（カタログは all() をそのまま返すことを本体で確かめた。残す側は後者）。段4で、後者を `UserProblemTypesTest#codesAndStatuses`（定義の code と状態コード）と機能をまたぐ表の `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（user。一覧が定義をそのまま返す）の2つに分けた（問題の種類の表の変換メモを参照） |
| UserAccountService（停止・再開） | `UserAccountServiceTest#isSuspended`（無い）と `UserSuspensionIT#unknownUser`（isSuspended の段） | 消した: 後者の isSuspended の段（IT の側は例外の種類だけを見ていた。残す側は前者） |
| TimeZoneName | `TimeZoneNameTest#everyJdkNamePasses` と `TimeZoneNamePropertyTest#p1EveryMemberPasses`、`#setMembersPass` の6件 | 消した: `#setMembersPass` の6件（全件を回すテストに含まれる）。性質の P1 は決まりで要るため、まとめる候補のまま（段4でも残した（まとめない）: 性質ベースのテストと全件を回す例は形が違い、片方を消す形は共通の決まりの 4 に当たる） |

### 一方が他方に含まれる・同じ準備で確かめる点だけが違う（まとめる候補）

- `SavePreferencesStatementCountIT#unknownUserReturnsEmpty`・`#oneStatementOneConnection` と `UserRepositoryIT#unknownUser`・`#clearAndSet`（書く段）: 数えるクラスの側に列の確かめを足せば、`UserRepositoryIT` の側は消せる。 段4でも残した（まとめない）: 片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- `UserRepositoryIT#updateSuspendedTouchesOnlyTheSuspendedColumn`・`#readAfterUpdateSuspendedSeesNewValue` と `UserSchemaIT#suspendedIsWrittenAndReadBack`: 後者の固有の価値は「次のトランザクションで読める」ことだけ。 段4でも残した（まとめない）: 片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- `UserPreferencesServiceTest#changes` と `#bcryptRunsOutsideTransactions`、`PasswordChangeValidationTest#collectsEveryError` と `#errorsCarryNoPassword`、`UserAccountServiceTest#summaryStringShowsSuspension` と `#stringFormsMaskSecrets`: 同じ入力で見る点だけが違う。1つのメソッドにできる。 段4でも残した（まとめない）: 同じ入力で別の確認事項を見るテストで、1つのメソッドにすると流れるケースの数が減るため。
- `PreferencesValidationTest#collectsEveryErrorInOrder` と `#displayTimeZoneErrorComesLast`、`MePreferencesApiIT#everyErrorIsReported` と `MePreferencesApiIT.DisplayTimeZone#errorsAreInOrder`: 4項目の誤りの順に5つ目を足した形。 段4でも残した（まとめない）: 入力（4つと5つの誤り、氏名の理由）と確かめ（値を返さないこと・行が変わらないこと）が違い、どちらも他方に含まれないため（`MePreferencesDisplayTimeZoneApiIT` は段4で `MePreferencesApiIT.DisplayTimeZone` にまとめた）。
- まとめた: もとの `MePreferencesApiIT#savingIsNotAudited` と `MePreferencesDisplayTimeZoneApiIT#savingIsNotAudited`、`MePreferencesApiIT#onlyTheCallerChanges`・`#suspensionAndAdminCannotBeSetThroughPreferences` と `MePreferencesDisplayTimeZoneApiIT#onlyTheCallerChanges`: 同じ決まりを別のクラスで2回確かめていた。段4で、2つのクラスを `MePreferencesApiIT` にまとめ（組 `DisplayTimeZone`）、それぞれを1つの表（`#savingIsNotAudited` の2行・`#extraFieldsAreIgnored` の3行）にした。一括代入の表は、3つの行のすべてで、応答に停止の項目が無いこと・本人の値だけが変わること・停止と管理の印が変わらないこと・他の利用者の行が同じこと・次の要求も通ることを確かめる。
- `MePreferencesApiIT#memberReadsPreferences` と `MePreferencesApiIT.DisplayTimeZone#getCarriesTheFifthItem`（前半）。 段4でも残した（まとめない）: 片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- `UserCreationIT#overlappingCreations` と `UserUniqueViolationSecretLeakIT#traceLevel`（段4で `UserSecretLeakIT.UniqueViolation`）、`InitialAdminIT#createsOnce` と `InitialAdminSecretLeakIT`（段4で `UserSecretLeakIT.InitialAdmin`）: 同じ重なり・同じ起動を2つのクラスで作る（SecretLeakIT の INFO の回は段3で消した）。漏れの確かめは決まりで要るため、通常のクラスの側の確かめを SecretLeakIT に寄せる形でまとめる候補。 段4でも残した（まとめない）: 通常のクラスの側の確かめを SecretLeakIT に寄せて消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。待ち合わせの部品（ハッシュの計算の待ち合わせ）は、段4で `UserCreationIT` の中から `user/testsupport/TestHashingBarrier` に移し、2つのクラスで使う。
- まとめた: `MeSecretLeakIT#noSecretLeaks` と `PreferencesSecretLeakIT#rejectedValueDoesNotLeak`（同じ API の漏れの確かめを、確かめる値を変えて2つのクラスで行っていた）。段4で、`MePreferencesLockTimeoutLeakIT`・`UserUniqueViolationSecretLeakIT`・`InitialAdminSecretLeakIT` とあわせて `UserSecretLeakIT` の組にまとめた。

### 同じ決まりを層ごとに繰り返す（境目は値の型の単体テストに寄せて、上の層は代表の1件に絞れる）

- パスワードの長さの境目（12 文字・72 バイト）: `PasswordPolicyTest`、`PasswordChangeValidationTest#newPasswordBoundaries`（6件）、`MePasswordApiIT#ruleBoundariesRejected`・`#ruleBoundariesAccepted`（7件）。API の側は1件の起動ごとに利用者を作るため重い。 段4でも残した（まとめない）: 代表の1件に絞る形は流れるケースの数が減り、共通の決まりの 4 に当たるため。
- 表示のタイムゾーンの名前の拒否: `TimeZoneNameTest#invalidNamesAreRejected`（17件）と性質の P2〜P5、`MePreferencesApiIT.DisplayTimeZone#exactMatchOnly`（6件）・`#invalidValuesAreRejected`（7件。段4で `MePreferencesApiIT.DisplayTimeZone`）。 段4でも残した（まとめない）: 代表の1件に絞る形は流れるケースの数が減り、共通の決まりの 4 に当たるため。
- 氏名の決まり（REQUIRED・TOO_LONG・INVALID_CHARACTER）: `DisplayNameTest`、`ProfileValidationTest`、`PreferencesValidationTest`、`UserAccountServiceTest#createUserRefusesInvalidValues`、`MePreferencesApiIT#nameLengthBoundary`。 段4でも残した（まとめない）: 代表の1件に絞る形は流れるケースの数が減り、共通の決まりの 4 に当たるため。
- 表示のタイムゾーンの3つの状態（保つ・消す・書く）: `UserRepositoryIT`・`SavePreferencesStatementCountIT`（リポジトリ）、`UserPreferencesServiceTest`（サービス）、`MePreferencesApiIT.DisplayTimeZone#threeStates`（段4で `MePreferencesApiIT.DisplayTimeZone`）・`PreferencesRequestTest`（API）。 段4でも残した（まとめない）: 代表の1件に絞る形は流れるケースの数が減り、共通の決まりの 4 に当たるため。

### 内部DB だけが違う（決まりで要る Pg-IT のため、まとめる候補にとどめる）

- `MePasswordApiIT#changes`・`#wrongCurrentPassword`・`#ruleBoundariesRejected` と `PgPasswordFlowIT#changes`・`#failures`。段4でも残した（まとめない）: Pg-IT は内部DB の種類が違うため1つの文脈にできない。
- `MePreferencesApiIT#memberReadsPreferences`・`#memberSavesPreferences`・`#unauthenticated` と `PgPreferencesFlowIT#readsAndSaves`・`#failures`。段4でも残した（まとめない）: 同じ理由。

認証の失敗の場合（401）・機能ごとの SecretLeakIT・性質ベースのテスト・不具合の再現のテストは決まりで要るため、どれも消す候補にしていません。

## 表

### DisplayName（氏名の決まり）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ null |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 空の文字列 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空白（半角・全角・タブ・改行）だけ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 前後に空白（半角・全角・タブ・改行）がある | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 内側に空白（連続の半角・全角）がある |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[長さ（前後の空白を除いた後のコードポイントの数）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 254（1文字が BMP） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 255（1文字が BMP） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 254（1文字がサロゲートペア） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 255（1文字がサロゲートペア） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 前後に空白を足して 254 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[内側の文字の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ **制御文字（Cc）** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.1 | 　└ 改行 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.2 | 　└ タブ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.3 | 　└ NUL |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1.4 | 　└ NEL（U+0085） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ **書式文字（Cf）** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2.1 | 　└ ゼロ幅スペース（U+200B） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.2.2 | 　└ ゼロ幅接合子（U+200D） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2.3 | 　└ 右から左への上書き（U+202E） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2.4 | 　└ BOM（U+FEFF） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ NFC に正規化されていない合成の文字の並び |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4 | **[規則の重なり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 254 コードポイントに書式文字を足して長さも超える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-5 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ strip | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5.2 | └ check | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-5.3 | └ requireValid | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |
| IN | IN-5.4 | └ UnicodeText.isWhiteSpace（全コードポイントを順に） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6 | **[ランダムな入力（性質）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 300 文字までの任意の文字列の前後に 0〜3 個の空白 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-6.2 | └ 任意の文字列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-6.3 | └ 1〜254 文字の任意の文字列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[strip の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 前後の空白を除いた値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 内側の空白をそのまま保つ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ null は null のまま |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 除いた値をもう一度除いても同じ（冪等） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[check の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 合格（空の Optional） | ◯ |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ REQUIRED |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ TOO_LONG |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ INVALID_CHARACTER |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 同じ入力で同じ結果、除いた値でも同じ結果 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[requireValid の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 前後の空白を除いた値を返す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 正規化せず入力のまま返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 例外の文に理由（code）を含み、入力の値を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.5 | └ 合格した値をもう一度通しても同じ値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 合格した値は 1〜254 コードポイント・前後に空白なし・Cc/Cf なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ isWhiteSpace が Unicode の White_Space の性質と一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `DisplayNameTest#stripsSurroundingWhiteSpace` [Unit] — 前後の空白を除いて合格し、requireValid も除いた値を返す
- C02: `DisplayNameTest#keepsInnerSpaces` [Unit] — 内側の空白を詰めない
- C03: `DisplayNameTest#emptyIsRequired（null）` [Unit] — null は REQUIRED、strip は null を返す
- C04: `DisplayNameTest#emptyIsRequired（空の文字列）` [Unit]
- C05: `DisplayNameTest#emptyIsRequired（空白だけ）` [Unit]
- C06: `DisplayNameTest#lengthBoundary（254・BMP）` [Unit]
- C07: `DisplayNameTest#lengthBoundary（255・BMP）` [Unit]
- C08: `DisplayNameTest#lengthBoundary（254・サロゲートペア）` [Unit]
- C09: `DisplayNameTest#lengthBoundary（255・サロゲートペア）` [Unit]
- C10: `DisplayNameTest#lengthBoundary（空白を除いた後で数える）` [Unit]
- C11: `DisplayNameTest#innerControlOrFormatIsRejected（改行）` [Unit]
- C12: `DisplayNameTest#innerControlOrFormatIsRejected（タブ）` [Unit]
- C13: `DisplayNameTest#innerControlOrFormatIsRejected（NUL）` [Unit]
- C14: `DisplayNameTest#innerControlOrFormatIsRejected（NEL）` [Unit]
- C15: `DisplayNameTest#innerControlOrFormatIsRejected（U+200B）` [Unit]
- C16: `DisplayNameTest#innerControlOrFormatIsRejected（U+200D）` [Unit]
- C17: `DisplayNameTest#innerControlOrFormatIsRejected（U+202E）` [Unit]
- C18: `DisplayNameTest#innerControlOrFormatIsRejected（U+FEFF）` [Unit]
- C19: `DisplayNameTest#firstRuleWins` [Unit] — 長さの超過が文字の誤りより先
- C20: `DisplayNameTest#noNormalization` [Unit]
- C21: `DisplayNameTest#requireValidRejects（不正な文字）` [Unit] — 値を例外の文に出さない
- C22: `DisplayNameTest#requireValidRejects（null）` [Unit]
- C23: `DisplayNameTest#whiteSpaceAgreesWithUnicode` [Unit] — U+0000〜U+10FFFF のすべて
- C24: `DisplayNameTest#acceptedNamesSatisfyTheRules` [Prop]
- C25: `DisplayNameTest#judgingIsIdempotent` [Prop]
- C26: `DisplayNameTest#acceptedValueIsStable` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: この表の中には同じ IN・OU の組の列は無い。C06〜C09 の長さの境目と C24（性質）は、合格の上限を両方から確かめる関係で、性質のテストは決まりで要るため「まとめる候補」にもしない。
- 重複候補（表の外）: 氏名の REQUIRED・TOO_LONG・INVALID_CHARACTER は `ProfileValidationTest`・`UserCreationIT` などでも再び確かめている（「ProfileValidation」の表を参照）。対象の層が違う（入力のまとめ・作成の口）ため、どれも消す候補ではない。

### DisplayTimeZoneInput（表示のタイムゾーンの保存の入力）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[入力の種類]** |  |  |
| IN | IN-1.1 | └ Text（文字列の値） | ◯ |  |
| IN | IN-1.2 | └ NotText（文字列でない値の種類） |  | ◯ |
| OU | OU-1 | **[toString]** |  |  |
| OU | OU-1.1 | └ 値を含まない | ◯ |  |
| OU | OU-1.2 | └ 値の種類（例: NUMBER）だけを含む |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DisplayTimeZoneInputTest#textHidesValue` [Unit]
- C02: `DisplayTimeZoneInputTest#notTextShowsOnlyKind` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。TRACE のログに値が出ないことは `PreferencesTraceExposureIT` が結合で確かめる（「設定の API の秘密の漏れ」の表）。層と確かめ方が違うため重複とはしない。

### EmailAddress（メールアドレスの正規化・形の判定・伏せ字）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ normalize | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ isValid |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ mask |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 空の文字列 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ U+0020 以下の空白だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 前後に U+0020 以下の空白があり大文字を含む |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 先頭に全角空白 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ @ が無い |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.7 | └ @ の後が無い |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ @ の前（ローカル部）が無い |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ ローカル部に空白 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ ドメインにドットが無い |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 非 ASCII のローカル部で正しい形 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 全体が 254 文字を超える |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ ローカル部が2文字以上の通常の形 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ ローカル部が1文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ ローカル部の先頭がサロゲートペア |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.16 | └ @ が2つある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[ランダムな入力（性質）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 任意の文字列 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 1〜20 の英数字のローカル部と予約のドメイン、前後の空白と大文字化を足す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 2〜30 の英数字のローカル部と英小文字のドメイン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[normalize の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 小文字にして前後の空白を除く |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ null は null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 全角空白は除かない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空白だけは空の文字列 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 二度しても一度と同じ（冪等） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 前後の空白と大小の差が結果を変えない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[isValid の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ false |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ true |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[mask の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ローカル部の先頭の1文字（コードポイント）と *** と @ドメイン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-3.2 | └ *** だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-3.3 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3.4 | └ 最後の @ で分ける |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.5 | └ ローカル部の2文字目以降を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `EmailAddressTest#idempotent` [Prop]
- C02: `EmailAddressTest#spacesAndCaseIgnored` [Prop]
- C03: `EmailAddressTest#normalizesExample（大文字と前後の空白）` [Unit]
- C04: `EmailAddressTest#normalizesExample（null）` [Unit]
- C05: `EmailAddressTest#fullWidthSpaceKept（先頭の全角空白）` [Unit]
- C06: `EmailAddressTest#fullWidthSpaceKept（空白だけ）` [Unit]
- C07: `EmailAddressTest#rejectsMalformed（空の文字列）` [Unit]
- C08: `EmailAddressTest#rejectsMalformed（@ が無い）` [Unit]
- C09: `EmailAddressTest#rejectsMalformed（@ の後が無い）` [Unit]
- C10: `EmailAddressTest#rejectsMalformed（ローカル部が無い）` [Unit]
- C11: `EmailAddressTest#rejectsMalformed（ローカル部に空白）` [Unit]
- C12: `EmailAddressTest#rejectsMalformed（ドメインにドットが無い）` [Unit]
- C13: `EmailAddressTest#acceptsWellFormed（非 ASCII のローカル部）` [Unit]
- C14: `EmailAddressTest#acceptsWellFormed（null）` [Unit]
- C15: `EmailAddressTest#acceptsWellFormed（254 文字を超える）` [Unit]
- C16: `EmailAddressTest#masks（通常の形）` [Unit]
- C17: `EmailAddressTest#masks（ローカル部が1文字）` [Unit] — ローカル部が全部見える今の形の固定
- C18: `EmailAddressTest#masks（先頭がサロゲートペア）` [Unit]
- C19: `EmailAddressTest#masks（@ が2つ）` [Unit]
- C20: `EmailAddressTest#masks（@ が無い）` [Unit]
- C21: `EmailAddressTest#masks（ローカル部が無い）` [Unit]
- C22: `EmailAddressTest#masksNullAndEmpty（null）` [Unit]
- C23: `EmailAddressTest#masksNullAndEmpty（空の文字列）` [Unit]
- C24: `EmailAddressTest#maskHidesLocalPart` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 同じ IN・OU の組の列は無い。C16（通常の形の伏せ字）は C24（性質）が同じ形の入力を広く確かめるため、例として残すか「まとめる候補」。性質のテストは決まりで要るため C24 は残す。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C02 の大文字化は Locale.ROOT。トルコ語の I などロケールに依る文字の扱いは確かめていない。

### FieldErrors（入力の誤りの業務エラーの組み立て）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[呼び出し方]** |  |  |
| IN | IN-1.1 | └ 誤りの一覧（2件）を渡す | ◯ |  |
| IN | IN-1.2 | └ フィールドと理由を1組渡す |  | ◯ |
| OU | OU-1 | **[組み立てた例外]** |  |  |
| OU | OU-1.1 | └ 問題の種類が VALIDATION_FAILED | ◯ | ◯ |
| OU | OU-1.2 | └ fieldErrors に field と reason を渡した順に入れる | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `FieldErrorsTest#buildsValidationFailedInOrder` [Unit]
- C02: `FieldErrorsTest#buildsValidationFailedForSingleField` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。API の応答の fieldErrors の形は `MePasswordApiIT`・`MePreferencesApiIT` などが結合で確かめる（層が違う）。

### InitialAdminRescueCondition.code（救済の条件のつなぎ方）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[条件の集合]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 3つすべて（宣言の順） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ SUSPENDED だけ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ NO_ADMIN だけ |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ PASSWORD だけ |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 3つを逆の順 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 2つ（PASSWORD・SUSPENDED）を逆の順 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 空の集合 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ null |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ null を含む集合 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ ランダムな空でない部分集合（宣言の順か逆の順） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ SUSPENDED+NO_ADMIN+PASSWORD | ◯ |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 条件の名前そのもの |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ SUSPENDED+PASSWORD |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ NullPointerException |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.6 | └ 32 文字以内・宣言の順・重複なし・分けると元の集合に戻る |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InitialAdminRescueConditionTest#allThree` [Unit]
- C02: `InitialAdminRescueConditionTest#single（SUSPENDED）` [Unit]
- C03: `InitialAdminRescueConditionTest#single（NO_ADMIN）` [Unit]
- C04: `InitialAdminRescueConditionTest#single（PASSWORD）` [Unit]
- C05: `InitialAdminRescueConditionTest#orderOfTheGivenSetDoesNotMatter（3つ）` [Unit]
- C06: `InitialAdminRescueConditionTest#orderOfTheGivenSetDoesNotMatter（2つ）` [Unit]
- C07: `InitialAdminRescueConditionTest#emptyOrNullIsRejected（空）` [Unit]
- C08: `InitialAdminRescueConditionTest#emptyOrNullIsRejected（null）` [Unit]
- C09: `InitialAdminRescueConditionTest#emptyOrNullIsRejected（null を含む）` [Unit]
- C10: `InitialAdminRescueConditionTest#everyNonEmptySubset` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C06 の例は、C10（性質）が空でない部分集合の7通りを順と逆の両方で確かめるため、範囲が重なる（まとめる候補）。ただし C10 は「宣言の順・元に戻る」を確かめ、文字列の期待値（`+` でつなぐ形）そのものは C01・C06 だけが固定するため、C01 と C06 は残す価値がある。C02〜C05 は C10 に含まれる。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 監査の detail に入る値としての形は `InitialAdminRescueIT` が結合で確かめる（「InitialAdminInitializer」の表）。

### InitialAdminRescuedEvent・InitialAdminCreatedEvent（初期管理者の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ InitialAdminRescuedEvent | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ InitialAdminCreatedEvent |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい値（救済は条件を宣言の順と違う順で渡す） | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 作った後に渡した集合へ条件を足す | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 条件が空の集合 |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 条件が null |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 条件に null を含む |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 時刻が null |  |  |  |  | ◯ |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ userId と時刻をそのまま持つ | ◯ |  |  |  |  | ◯ |  |
| OU | OU-1.2 | └ 条件を宣言の順で写し、元の集合の変更が響かない | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 条件の集合を変えられない（UnsupportedOperationException） | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ NullPointerException |  |  | ◯ | ◯ | ◯ |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InitialAdminRescueConditionTest#rescuedEventCopiesTheConditions` [Unit]
- C02: `InitialAdminRescueConditionTest#rescuedEventRejectsInvalidValues（条件が空）` [Unit]
- C03: `InitialAdminRescueConditionTest#rescuedEventRejectsInvalidValues（条件が null）` [Unit]
- C04: `InitialAdminRescueConditionTest#rescuedEventRejectsInvalidValues（null を含む）` [Unit]
- C05: `InitialAdminRescueConditionTest#rescuedEventRejectsInvalidValues（時刻が null）` [Unit]
- C06: `InitialAdminRescueConditionTest#createdEvent（正しい値）` [Unit]
- C07: `InitialAdminRescueConditionTest#createdEvent（時刻が null）` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。C02〜C04 は「InitialAdminRescueCondition.code」の表の C07〜C09 と同じ形の入力（空・null・null を含む）を、出来事の作成という別の口で確かめる。出来事が code を呼ぶかは [要確認: 出来事の作成が code の検査を使い回しているか]。使い回しているなら、まとめる候補。 段4でも残した（まとめない）: 使い回しを確かめられても、片方を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### PasswordChangeValidation（パスワードの変更の入力の検証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今のパスワード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 正しい値 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 空の文字列 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 73 バイト |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[新しいパスワード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 11 コードポイント（1バイト文字） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 12 コードポイント（1バイト文字） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 72 バイト（1バイト文字） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 73 バイト（1バイト文字） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 11 コードポイント（サロゲートペア） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 12 コードポイント（サロゲートペア） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 空の文字列 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ null |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 12 文字未満 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.10 | └ 正しい値 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.11 | └ 任意の文字列（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[確認の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 新しいパスワードと同じ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-3.2 | └ 空の文字列 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ null |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 末尾に1文字多い |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 先頭に空白がある |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 違う値 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-4 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ validate | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-4.2 | └ checkNewPassword |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[誤りの一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 誤りなし |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ newPassword の TOO_SHORT だけ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ newPassword の TOO_LONG だけ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ newPassword と newPasswordConfirmation の REQUIRED |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 誤りが2件 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ newPasswordConfirmation の MISMATCH だけ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ currentPassword の REQUIRED だけ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ currentPassword REQUIRED・newPassword TOO_SHORT・newPasswordConfirmation MISMATCH を要求の項目の順に |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.9 | └ MISMATCH を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[秘密]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 誤りの文字列にパスワードを含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ checkNewPassword の合否が「空でなく PasswordPolicy.isAcceptableForCreation」と一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `PasswordChangeValidationTest#newPasswordBoundaries（11・1バイト文字）` [Unit]
- C02: `PasswordChangeValidationTest#newPasswordBoundaries（12・1バイト文字）` [Unit]
- C03: `PasswordChangeValidationTest#newPasswordBoundaries（72）` [Unit]
- C04: `PasswordChangeValidationTest#newPasswordBoundaries（73）` [Unit]
- C05: `PasswordChangeValidationTest#newPasswordBoundaries（11・サロゲートペア）` [Unit]
- C06: `PasswordChangeValidationTest#newPasswordBoundaries（12・サロゲートペア）` [Unit]
- C07: `PasswordChangeValidationTest#emptyNewPasswordIsRequired（空の文字列）` [Unit]
- C08: `PasswordChangeValidationTest#emptyNewPasswordIsRequired（null）` [Unit] — 件数だけを確かめる
- C09: `PasswordChangeValidationTest#mismatch（末尾に1文字）` [Unit]
- C10: `PasswordChangeValidationTest#mismatch（先頭に空白）` [Unit]
- C11: `PasswordChangeValidationTest#currentPassword（空の文字列）` [Unit]
- C12: `PasswordChangeValidationTest#currentPassword（null）` [Unit]
- C13: `PasswordChangeValidationTest#currentPassword（73 バイト）` [Unit] — 入力の誤りにしない
- C14: `PasswordChangeValidationTest#collectsEveryError` [Unit]
- C15: `PasswordChangeValidationTest#errorsCarryNoPassword` [Unit]
- C16: `PasswordChangeValidationTest#agreesWithPasswordPolicy` [Prop]
- C17: `PasswordChangeValidationTest#equalConfirmationIsNeverMismatch` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C06 の長さの境目は、`PasswordPolicyTest` の C01〜C06（「PasswordPolicy」の表）と同じ境目（12 文字・72 バイト）を、変更の検証の口から確かめる。C16（性質）が PasswordPolicy との一致を確かめるため、C01〜C06 は「まとめる候補」（境目の例を 11/12 と 72/73 の2組に絞る）。C16 は性質のテストのため残す。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C14 と C15 は同じ入力で、確かめる結果（誤りの順と、誤りの文字列にパスワードが出ないこと）が違う。1つのメソッドにまとめられる（まとめる候補）。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- API の層での同じ誤り（REQUIRED・TOO_SHORT・MISMATCH）は `MePasswordApiIT` が確かめる（「PUT /api/me/password」の表）。

### PasswordChangedEvent（パスワードの変更の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ succeeded | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ failed（理由あり） |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ コンストラクターで直接作る |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ record の項目の定義（反映で読む） |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[値の組]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ SUCCESS で失敗の理由あり |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ FAILURE で失敗の理由なし |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 結果が null |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 時刻が null |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 送信元の IP が null |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ failed に理由 null |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 結果 SUCCESS・失敗の理由 null | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ userId・時刻・送信元（IP・User-Agent・トレース ID）を写す | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 結果 FAILURE・理由 CURRENT_PASSWORD_MISMATCH |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ NullPointerException |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2 | **[秘密]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 項目の名前に password・hash・email を含まない |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ toString にハッシュの形と @ を含まない |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PasswordChangedEventTest#success` [Unit]
- C02: `PasswordChangedEventTest#failure` [Unit]
- C03: `PasswordChangedEventTest#invalidCombinations（SUCCESS で理由あり）` [Unit]
- C04: `PasswordChangedEventTest#invalidCombinations（FAILURE で理由なし）` [Unit]
- C05: `PasswordChangedEventTest#invalidCombinations（結果が null）` [Unit]
- C06: `PasswordChangedEventTest#invalidCombinations（時刻が null）` [Unit]
- C07: `PasswordChangedEventTest#invalidCombinations（IP が null）` [Unit]
- C08: `PasswordChangedEventTest#invalidCombinations（failed に理由 null）` [Unit]
- C09: `PasswordChangedEventTest#noSecret` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。監査の行としての形（result・failure_reason）は `MePasswordApiIT` と `PgPasswordFlowIT` が確かめる。

### PasswordPolicy（パスワードの長さの決まり）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ hasMinimumLength | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ fitsMaxBytes |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.3 | └ isAcceptableForCreation |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-1.4 | └ utf8Bytes |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 11 コードポイント（1バイト文字） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 12 コードポイント（1バイト文字） |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 12 コードポイント（サロゲートペア） |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 11 コードポイント（サロゲートペア） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 72 バイト（1バイト文字） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 73 バイト（1バイト文字） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ 72 バイト（3バイト文字 24 個） |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.8 | └ 3バイト文字 24 個と1バイト文字（73 バイト） |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.9 | └ 12 文字以上・72 バイト以内の日本語 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.10 | └ 12 文字未満 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.11 | └ 12 文字以上で 72 バイトを超える（3バイト文字 25 個） |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.12 | └ 任意の文字列（性質） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ true |  | ◯ | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  |  |
| OU | OU-1.2 | └ false | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  | ◯ | ◯ |  |
| OU | OU-1.3 | └ utf8Bytes が UTF-8 のバイト数と一致し、fitsMaxBytes が「72 以下」と一致 |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PasswordPolicyTest#minimumLength（11）` [Unit]
- C02: `PasswordPolicyTest#minimumLength（12）` [Unit]
- C03: `PasswordPolicyTest#codePoints（12）` [Unit]
- C04: `PasswordPolicyTest#codePoints（11）` [Unit]
- C05: `PasswordPolicyTest#byteBoundary（72）` [Unit]
- C06: `PasswordPolicyTest#byteBoundary（73）` [Unit]
- C07: `PasswordPolicyTest#multiByteBoundary（72）` [Unit]
- C08: `PasswordPolicyTest#multiByteBoundary（73）` [Unit]
- C09: `PasswordPolicyTest#creationRule（合格）` [Unit]
- C10: `PasswordPolicyTest#creationRule（短い）` [Unit]
- C11: `PasswordPolicyTest#creationRule（バイトの超過）` [Unit]
- C12: `PasswordPolicyTest#agreesWithUtf8` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C05・C06（1バイト文字の 72/73 バイト）と C07・C08（3バイト文字の 72/73 バイト）は同じ口の同じ境目を文字の幅を変えて確かめる。C12（性質）が UTF-8 のバイト数との一致を確かめるため、C05〜C08 は「まとめる候補」（1組を残す）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表の外）: 同じ境目を `PasswordChangeValidationTest#newPasswordBoundaries` でも確かめる（「PasswordChangeValidation」の表の C01〜C06）。

### Password（パスワードの値）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[値]** |  |  |
| IN | IN-1.1 | └ パスワードの文字列 | ◯ |  |
| IN | IN-1.2 | └ null |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.1 | └ toString は *** で値を含まない | ◯ |  |
| OU | OU-1.2 | └ value は元の値を返す | ◯ |  |
| OU | OU-1.3 | └ NullPointerException |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PasswordTest#hidden` [Unit]
- C02: `PasswordTest#rejectsNull` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。

### Language・Theme・FontSize（言語・テーマ・文字の大きさの値の決まり）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ Language | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ Theme | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ FontSize | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-2 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ check | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ fromValue | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ value | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ PreferenceValueRules.fromColumn（DB の列の値から） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-3 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 決めた値のすべて | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ すべて大文字 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 先頭だけ大文字 |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 前に空白 |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 後に空白 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ どの項目にも無い値 |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ ほかの項目で決めた値 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 空白だけ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |
| IN | IN-3.10 | └ 空の文字列 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-3.11 | └ 列に大文字の値（想定外の保存値） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.12 | └ 決めた値以外の任意の文字列（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 合格 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ fromValue が同じ列挙を返す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ value が小文字の文字列 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ INVALID_VALUE（正規化しない） |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ fromValue が空 |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ REQUIRED |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.7 | └ fromColumn が列挙を返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ fromColumn が null を返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ IllegalStateException（すぐに失敗） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 3つの項目のどれでも拒否 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PreferenceValuesTest#decidedValuesAreAccepted` [Unit] — 3つの項目の全値を回す
- C02: `PreferenceValuesTest#invalidValues（すべて大文字）` [Unit]
- C03: `PreferenceValuesTest#invalidValues（先頭だけ大文字）` [Unit]
- C04: `PreferenceValuesTest#invalidValues（前に空白）` [Unit]
- C05: `PreferenceValuesTest#invalidValues（後に空白）` [Unit]
- C06: `PreferenceValuesTest#invalidValues（未知の値）` [Unit]
- C07: `PreferenceValuesTest#invalidValues（文字の大きさの値）` [Unit]
- C08: `PreferenceValuesTest#invalidThemeAndFontSize（テーマ・先頭だけ大文字）` [Unit]
- C09: `PreferenceValuesTest#invalidThemeAndFontSize（テーマ・前に空白）` [Unit]
- C10: `PreferenceValuesTest#invalidThemeAndFontSize（文字の大きさ・前に空白）` [Unit]
- C11: `PreferenceValuesTest#invalidThemeAndFontSize（文字の大きさ・未知の値）` [Unit]
- C12: `PreferenceValuesTest#invalidThemeAndFontSize（文字の大きさ・空白だけ）` [Unit] — REQUIRED ではなく INVALID_VALUE
- C13: `PreferenceValuesTest#missingIsRequired（言語・null）` [Unit]
- C14: `PreferenceValuesTest#missingIsRequired（言語・空）` [Unit]
- C15: `PreferenceValuesTest#missingIsRequired（テーマ・null）` [Unit] — fromValue(null) も空
- C16: `PreferenceValuesTest#missingIsRequired（文字の大きさ・空）` [Unit]
- C17: `PreferenceValuesTest#columnValues（決めた値）` [Unit]
- C18: `PreferenceValuesTest#columnValues（null）` [Unit]
- C19: `PreferenceValuesTest#columnValues（大文字）` [Unit]
- C20: `PreferenceValuesTest#otherStringsAreRejected` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 同じ IN・OU の組の列は無い。ただし C02〜C12 の「決めた値以外は拒否」は C20（性質）が3つの項目で広く確かめるため、範囲が重なる（まとめる候補: 理由が INVALID_VALUE であることと、空白だけが REQUIRED にならないこと（C12）は性質では確かめていないため、代表の例を残す）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- API の層での同じ誤りは `MePreferencesApiIT` が確かめる（「PUT /api/me/preferences」の表）。

### PreferencesValidation・Preferences（プリファレンスの保存の入力の検証と値）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ validate（4項目） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ validate（表示のタイムゾーンを含む5項目） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ toPreferences |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ Preferences の作成 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ Preferences の toString |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[氏名]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい値 |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 前後に空白のある正しい値 |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 空白だけ・空の文字列 |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 255 コードポイント | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.5 | └ 書式文字を含む |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ メールアドレスの形 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正しい値 |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ 大文字 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 未知の値 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ null |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[テーマ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 正しい値 |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-4.2 | └ 空の文字列 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.3 | └ null |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[文字の大きさ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 正しい値 |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-5.2 | └ null | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-5.3 | └ 未知の値 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ Keep（触れない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-6.2 | └ Clear（消す） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-6.3 | └ Text（正しい地域の名前） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6.4 | └ Text（時差の形） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-6.5 | └ NotText（文字列でない値） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-6.6 | └ Text（空の文字列） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[誤りの一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 誤りなし |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ displayName TOO_LONG・language INVALID_VALUE・theme REQUIRED・fontSize REQUIRED を要求の項目の順に | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ displayName REQUIRED と fontSize INVALID_VALUE だけ（1項目に1つの理由、正しい項目は載せない） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ displayTimeZone INVALID_VALUE だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.5 | └ 5項目の誤りの順で displayTimeZone が最後 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[値の作成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 前後の空白を除いた氏名と列挙の Preferences |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ IllegalArgumentException |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ NullPointerException |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[秘密]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 誤りの文字列に入力の値を含まない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ toString は氏名を *** にし、言語は出す |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `PreferencesValidationTest#collectsEveryErrorInOrder` [Unit]
- C02: `PreferencesValidationTest#oneReasonPerField` [Unit]
- C03: `PreferencesValidationTest#validValues` [Unit]
- C04: `PreferencesValidationTest#errorsCarryNoValue` [Unit]
- C05: `PreferencesValidationTest#toPreferences（正しい値）` [Unit]
- C06: `PreferencesValidationTest#toPreferences（氏名が空）` [Unit]
- C07: `PreferencesValidationTest#preferencesInvariants（氏名の前に空白）` [Unit]
- C08: `PreferencesValidationTest#preferencesInvariants（言語が null）` [Unit]
- C09: `PreferencesValidationTest#preferencesInvariants（テーマが null）` [Unit]
- C10: `PreferencesValidationTest#preferencesInvariants（文字の大きさが null）` [Unit]
- C11: `PreferencesValidationTest#stringFormMasksTheName` [Unit]
- C12: `PreferencesValidationTest#displayTimeZoneIsTheFifthField（Keep）` [Unit]
- C13: `PreferencesValidationTest#displayTimeZoneIsTheFifthField（Clear）` [Unit]
- C14: `PreferencesValidationTest#displayTimeZoneIsTheFifthField（正しい名前）` [Unit]
- C15: `PreferencesValidationTest#displayTimeZoneIsTheFifthField（時差の形）` [Unit]
- C16: `PreferencesValidationTest#displayTimeZoneIsTheFifthField（文字列でない値）` [Unit]
- C17: `PreferencesValidationTest#displayTimeZoneErrorComesLast` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C12（Keep）と C13（Clear）は IN が違う（タイムゾーンの種類）ため重複ではない。C01 と C17 は IN-6 の有無だけが違い、C17 は C01 の4項目の順に5つめを足したもの（まとめる候補: C17 が C01 の順も含めて確かめるなら C01 は不要。ただし C17 は field の名前だけを見て reason を見ないため、そのままでは置き換えられない）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表の外）: 氏名・言語の各誤りは DisplayName・PreferenceValues・ProfileValidation の表と重なる。ここでは「項目の順に集める」「1項目に1つの理由」の組み立てを確かめる点が固有。

### ProfileValidation・ProfileUpdate（管理者による氏名と言語の変更の検証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ validate | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ toProfileUpdate | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ ProfileUpdate の作成 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ ProfileUpdate の toString |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[氏名]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 前後に空白のある正しい値 | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 正しい値 |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.3 | └ 空白（全角と半角）だけ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 空の文字列 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ null |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 254 コードポイント（3バイト文字） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 255 コードポイント（3バイト文字） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 制御文字（BEL）を含む |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正しい値（ja・en） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 大文字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 未知の値 |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-3.4 | └ null |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[誤りの一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 誤りなし | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ displayName REQUIRED だけ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ displayName TOO_LONG だけ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ displayName INVALID_CHARACTER だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ language INVALID_VALUE だけ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ language REQUIRED だけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ displayName REQUIRED・language INVALID_VALUE の順 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[更新の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 前後の空白を除いた氏名と列挙の言語 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.3 | └ 例外の文に氏名を含まない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[toString]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 氏名を含まず、言語を含む |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ProfileValidationTest#valid` [Unit] — validate と toProfileUpdate の両方
- C02: `ProfileValidationTest#nameRequired（空白だけ）` [Unit]
- C03: `ProfileValidationTest#nameRequired（null）` [Unit]
- C04: `ProfileValidationTest#nameLength（254）` [Unit]
- C05: `ProfileValidationTest#nameLength（255）` [Unit]
- C06: `ProfileValidationTest#nameControlCharacter` [Unit]
- C07: `ProfileValidationTest#language（大文字）` [Unit]
- C08: `ProfileValidationTest#language（未知の値）` [Unit]
- C09: `ProfileValidationTest#language（null）` [Unit]
- C10: `ProfileValidationTest#bothErrorsInOrder` [Unit]
- C11: `ProfileValidationTest#toProfileUpdateRejectsInvalid（制御文字）` [Unit]
- C12: `ProfileValidationTest#toProfileUpdateRejectsInvalid（前後に空白で直接作る）` [Unit]
- C13: `ProfileValidationTest#updateRedacted` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: この表の中には無い。C02〜C06 は DisplayName の表の C05・C03・C06（相当）・C07（相当）・C11〜C14（制御文字）と同じ決まりを、validate の口から確かめる。氏名の決まりの細部は `DisplayNameTest` が持つため、C04・C05 の長さの境目は「まとめる候補」（ProfileValidation では1つの誤りが displayName の項目名で返ることを1件確かめれば足りる）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C07〜C09 も PreferenceValues の表の C02・C06・C13 と同じ決まり（まとめる候補）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 管理の API の口（氏名と言語の変更）のテストは、この機能のテストのフォルダには無い（`admin` 機能の側）。[要確認: admin の PCL と合わせて読む]

### RedactedText（伏せ字の文字列）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[値]** |  |  |
| IN | IN-1.1 | └ メールアドレスの形の値 | ◯ |  |
| IN | IN-1.2 | └ null |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.1 | └ value は元の値を返す | ◯ |  |
| OU | OU-1.2 | └ toString は *** | ◯ |  |
| OU | OU-1.3 | └ Optional で包んだ toString にも値が出ない | ◯ |  |
| OU | OU-1.4 | └ NullPointerException |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RedactedTextTest#hidesValue` [Unit]
- C02: `RedactedTextTest#rejectsNull` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。`PasswordTest` と同じ形の確かめ（別の型）。

### RequestOrigin（要求の送り手の情報）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[User-Agent]** |  |  |  |  |
| IN | IN-1.1 | └ 513 文字 | ◯ |  |  |  |
| IN | IN-1.2 | └ 512 文字 |  | ◯ |  |  |
| IN | IN-1.3 | └ null |  |  | ◯ |  |
| IN | IN-1.4 | └ 短い値 |  |  |  | ◯ |
| IN | IN-2 | **[トレース ID]** |  |  |  |  |
| IN | IN-2.1 | └ null | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 値あり |  |  |  | ◯ |
| IN | IN-3 | **[送信元の IP]** |  |  |  |  |
| IN | IN-3.1 | └ 値あり | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ null |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ User-Agent を 512 文字に切る | ◯ |  |  |  |
| OU | OU-1.2 | └ User-Agent を 512 文字のまま保つ |  | ◯ |  |  |
| OU | OU-1.3 | └ User-Agent とトレース ID は null のまま |  |  | ◯ |  |
| OU | OU-1.4 | └ NullPointerException |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RequestOriginTest#userAgentIsCut（513）` [Unit]
- C02: `RequestOriginTest#userAgentIsCut（512）` [Unit]
- C03: `RequestOriginTest#optionalValues` [Unit]
- C04: `RequestOriginTest#sourceIpIsRequired` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。要求から作る側は `MeRequestContextResolverTest` が確かめる。

### SearchText（一覧の検索の文字）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 前後に半角・全角空白とタブ、内側に空白、大文字を含む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 空の文字列 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空白だけ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 前後に空白のある1文字 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 前後の空白を除いて 254 コードポイント（サロゲートペア） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 255 コードポイント（サロゲートペア） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 254 コードポイント（1バイト文字） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 255 コードポイント（1バイト文字） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ %・_・\ を含む |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.10 | └ 大文字（既定のロケールがトルコ語） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.11 | └ 全角英字とアクセント付きの大文字 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.12 | └ メールアドレスの形 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.13 | └ null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.14 | └ 任意の文字列（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ isBlank | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ isTooLong |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ likePattern | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-2.4 | └ toString（SearchText と LikePattern） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[isBlank]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ true（検索しない） |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ false | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[isTooLong]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ false |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ true |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[likePattern]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 前後に % を付け、前後の空白を除き内側の空白を保って小文字にする | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ %・_・\ を \ でエスケープする |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ Locale.ROOT で小文字にする |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ 全角英字とアクセント付きも小文字にする |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.5 | └ 前後の % の内側にエスケープされない % と _ が無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.6 | └ エスケープを戻すと「前後の空白を除いて Locale.ROOT で小文字にした値」になる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[秘密・例外]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ toString に値が出ず、パターンの toString は *** |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.2 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `SearchTextTest#stripsOuterSpaces` [Unit]
- C02: `SearchTextTest#blank（空の文字列）` [Unit]
- C03: `SearchTextTest#blank（空白だけ）` [Unit]
- C04: `SearchTextTest#blank（前後に空白のある1文字）` [Unit]
- C05: `SearchTextTest#lengthBoundary（254・サロゲートペア）` [Unit]
- C06: `SearchTextTest#lengthBoundary（255・サロゲートペア）` [Unit]
- C07: `SearchTextTest#lengthBoundary（254・1バイト文字）` [Unit]
- C08: `SearchTextTest#lengthBoundary（255・1バイト文字）` [Unit]
- C09: `SearchTextTest#escapesWildcards` [Unit]
- C10: `SearchTextTest#rootLocale` [Unit]
- C11: `SearchTextTest#unicodeLowerCase` [Unit]
- C12: `SearchTextTest#redacted` [Unit]
- C13: `SearchTextTest#nullRejected` [Unit]
- C14: `SearchTextTest#noUnescapedWildcards` [Prop]
- C15: `SearchTextTest#roundTrip` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 同じ IN・OU の組は無い。C09（エスケープの例）は C14・C15（性質）が任意の文字列で確かめる範囲に含まれる（まとめる候補。期待の文字列を文字どおりに固定する例として残す価値はある）。C01・C10・C11 の小文字化も C15 に含まれる（C10 は既定のロケールを変える条件が性質に無いため固有）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 実際の DB での LIKE の当たり方（エスケープが効くか）は `UserAdminQueriesIT` が確かめる（「UserAdminQueries」の表）。

### TimeZoneName（表示のタイムゾーンの名前の門）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ check | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ names |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[集合にある名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ JDK の地域の名前のすべて |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 集合から無作為に選んだ名前（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[形の違い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 空の文字列 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 前に空白 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 後に空白 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 末尾に改行 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 末尾に NUL |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 内側に制御文字（BEL） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ すべて小文字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ すべて大文字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 集合の名前の前か後に空白・制御文字・全角空白・NBSP を足す（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.11 | └ 集合の名前に1文字足す・先頭か末尾を削る・小文字にする（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[時差の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ +hh:mm |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ -hh:mm |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ +hhmm |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ +hh |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ Z |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ UTC+n |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.7 | └ GMT+n |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.8 | └ 符号と2桁の時と分を組み合わせた3つの形（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-5 | **[未知の名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 綴りの違う地域の名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 架空の地域の名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6 | **[長さ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 65 文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-6.2 | └ 64 文字（集合に無い） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-6.3 | └ 65〜300 文字（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-7 | 任意の文字列（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-8 | **[集合の扱い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-8.1 | └ 2回取り出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-8.2 | └ 名前を足す・消す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[check の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 合格 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ INVALID_VALUE | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 不合格（理由は問わない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.4 | └ 変えた値が集合に残るときだけ合格 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 同じ入力で同じ結果 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[集合]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 同じインスタンスで、UTC と代表の地域を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ UnsupportedOperationException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ JDK の地域の名前はすべて 64 文字以内 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C07: `TimeZoneNameTest#invalidNamesAreRejected（空）` [Unit]
- C08: `TimeZoneNameTest#invalidNamesAreRejected（前に空白）` [Unit]
- C09: `TimeZoneNameTest#invalidNamesAreRejected（後に空白）` [Unit]
- C10: `TimeZoneNameTest#invalidNamesAreRejected（末尾に改行）` [Unit]
- C11: `TimeZoneNameTest#invalidNamesAreRejected（末尾に NUL）` [Unit]
- C12: `TimeZoneNameTest#invalidNamesAreRejected（内側に BEL）` [Unit]
- C13: `TimeZoneNameTest#invalidNamesAreRejected（小文字）` [Unit]
- C14: `TimeZoneNameTest#invalidNamesAreRejected（大文字）` [Unit]
- C15: `TimeZoneNameTest#invalidNamesAreRejected（+hh:mm）` [Unit]
- C16: `TimeZoneNameTest#invalidNamesAreRejected（-hh:mm）` [Unit]
- C17: `TimeZoneNameTest#invalidNamesAreRejected（+hhmm）` [Unit]
- C18: `TimeZoneNameTest#invalidNamesAreRejected（+hh）` [Unit]
- C19: `TimeZoneNameTest#invalidNamesAreRejected（Z）` [Unit]
- C20: `TimeZoneNameTest#invalidNamesAreRejected（UTC+n）` [Unit]
- C21: `TimeZoneNameTest#invalidNamesAreRejected（GMT+n）` [Unit]
- C22: `TimeZoneNameTest#invalidNamesAreRejected（綴り違い）` [Unit]
- C23: `TimeZoneNameTest#invalidNamesAreRejected（架空の地域）` [Unit]
- C24: `TimeZoneNameTest#nullIsRejected` [Unit]
- C25: `TimeZoneNameTest#lengthBoundary（65 文字）` [Unit]
- C26: `TimeZoneNameTest#lengthBoundary（64 文字）` [Unit] — JDK の名前が 64 文字以内であることも確かめる
- C27: `TimeZoneNameTest#everyJdkNamePasses` [Unit]
- C28: `TimeZoneNameTest#setIsPrebuiltAndImmutable` [Unit]
- C29: `TimeZoneNamePropertyTest#p1EveryMemberPasses` [Prop]
- C30: `TimeZoneNamePropertyTest#p2ChangedMembersThatLeaveTheSetFail` [Prop]
- C31: `TimeZoneNamePropertyTest#p3FixedOffsetsNeverPass` [Prop]
- C32: `TimeZoneNamePropertyTest#p4LongValuesNeverPass` [Prop]
- C33: `TimeZoneNamePropertyTest#p5PaddedOrControlMembersFail` [Prop]
- C34: `TimeZoneNamePropertyTest#p6TheSameInputGivesTheSameResult` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01〜C06（`TimeZoneNameTest#setMembersPass` の6件。集合にある名前の例）（残す側は C27）。6つの名前はどれも JDK の地域の名前で、`check` は長さの判定の後に同じ集合の `contains` の分岐を通るため、C27（JDK の地域の名前のすべてが合格）に含まれる。
- 残した（まとめない）: C27 と C29（性質の P1）は「集合の名前はすべて合格」という同じ OU を、全件と無作為の2つの形で確かめる重複（C29 は性質のテストのため「まとめる候補」。C27 が全件を回すため、C29 を消しても失うものは乱数の種の記録だけ）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C15〜C21（時差の形）と C31（P3）、C25（65 文字）と C32（P4）、C08〜C11（前後の空白・制御文字）と C33（P5）は、それぞれ例と性質の組。性質は理由を問わない（OU-1.3）ため、INVALID_VALUE を固定する例は残す価値がある（まとめる候補）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- API の層での同じ拒否は `MePreferencesApiIT.DisplayTimeZone`（段4で `MePreferencesDisplayTimeZoneApiIT` をまとめた）が確かめる（「PUT /api/me/preferences（表示のタイムゾーン）」の表）。

### UserProblemTypes・UserProblemTypeCatalog（利用者の問題の種類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |
| IN | IN-1.2 | └ USER_NOT_FOUND | ◯ |  |  |  |
| IN | IN-1.3 | └ PASSWORD_CURRENT_MISMATCH（段4の後は USER_NOT_FOUND を含む `UserProblemTypes.all()` の全件） |  | ◯ |  |  |
| IN | IN-1.4 | └ UserProblemTypes.all() と UserProblemTypeCatalog.problemTypes |  |  | ◯ |  |
| IN | IN-1.5 | └ ProblemTypeRegistry に共通とすべての機能のカタログ（アプリの起動時と同じ。認証を含む）と一緒に登録する |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ code と状態コードが PASSWORD_CURRENT_MISMATCH 400・USER_NOT_FOUND 404 の順で、一覧が定義をそのまま返す |  |  | ◯ |  |
| OU | OU-1.2 | └ 日英の題・説明・解決が前の機能（useradmin）の文言のまま、slug が決めた値 | ◯ |  |  |  |
| OU | OU-1.3 | └ 日英の題・説明・解決が空でなく、値の差し込みの印（`{`・`%s`・`@`）が無く、slug が code の小文字とハイフン（password-current-mismatch）で引ける |  | ◯ |  |  |
| OU | OU-1.4 | └ 登録簿が重なりで例外にならず、利用者の種類を code と slug で引け、共通の種類（認証の種類は auth の行）も集まる |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C02: `UserProblemTypesTest#userNotFoundKeepsItsTexts` [Unit]
- C03: `ProblemTypeCatalogsTest#textsInBothLanguages`（user） [Unit] と、slug の部分は `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（user） [Unit]
- C04: `UserProblemTypesTest#codesAndStatuses` [Unit] と `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（user） [Unit] — 段4で1つのテストを2つに分けた（2つで1列）
- C05: `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（user） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01（`UserProblemTypesTest#codeAndStatus`）（残す側は C04）。本体の `UserProblemTypeCatalog#problemTypes` は `UserProblemTypes.all()` をそのまま返すため、C04 が同じ一覧の code と状態コードの組と順を確かめる（要確認は本体のコードで解いた）。
- 消した: C06（`UserProblemTypeCatalogTest#duplicateIsRefused`）と、それだけが ◯ を持っていた行 IN-1.6（同じカタログを2回登録する）・OU-1.5（IllegalStateException で重なった code を示す）（残す側は `ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails`（common.md の登録簿の表））。本体の `ProblemTypeRegistry` は、どの一覧の種類でも同じ `putIfAbsent` の分岐で code と slug の重なりを集めて IllegalStateException を投げ、重なった値を示す。同じカタログを2回渡すと code と slug の両方が重なり、残す側も code と slug の両方が重なる入力で同じ分岐を通り、例外の型と重なった値の名指しを確かめる（段4の依頼で「重複の登録を拒む」は common の側が受け持つと挙げられたもの）。
- まとめた: 段4で、機能ごとに同じ形だった C03（文言）・C05（登録簿に重ならずに集まる）と、C04 のうち一覧が定義をそのまま返す部分を、ルートのパッケージの `ProblemTypeCatalogsTest` の3つの表（`@ParameterizedTest`。access・auth・businessdata・group・role・user・useradmin の一覧を引数の組にした）の user の行にまとめた。C03 は PASSWORD_CURRENT_MISMATCH の1種類から USER_NOT_FOUND を含む2種類に広がり、値の差し込みの印の確かめが加わった（slug の値は、登録簿を code の小文字とハイフンで引く形で確かめる）。C04 は、カタログの code と状態コードを見ていた1つのテスト（もとの `UserProblemTypeCatalogTest#catalog`）を、定義の側の `UserProblemTypesTest#codesAndStatuses` と、一覧が定義をそのまま返すことの表の行に分けた（そのため user の流れるケースは1つ増え、C06 を消した1つと合わせて前と同じ数）。C05 は共通・認証のカタログだけでなく、アプリの起動時と同じすべての一覧を集めた登録簿で確かめる形になった。USER_NOT_FOUND の文言（C02）は user に固有の確かめとして残した。

### 構造の決まり（user の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[規則]** |  |  |  |
| IN | IN-1.1 | └ user がアプリの中で依存してよいのは common だけ | ◯ |  |  |
| IN | IN-1.2 | └ user に依存してよいのは audit・auth・dslmanage・group・invitation・role・useradmin だけ |  | ◯ |  |
| IN | IN-1.3 | └ common は user に依存しない |  |  | ◯ |
| IN | IN-2 | **[規則が働く確かめ]** |  |  |  |
| IN | IN-2.1 | └ user から common への依存が実際にある | ◯ |  |  |
| IN | IN-2.2 | └ invitation から user への依存が実際にある |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ 違反が無い（ArchUnit の check が通る） | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 規則が依存を見分けている（実際の依存が見つかる） | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `UserBoundaryArchitectureTest#dependsOnlyOnCommon` [Arch]
- C02: `UserBoundaryArchitectureTest#onlyKnownFeaturesDependOnUser` [Arch]
- C03: `UserBoundaryArchitectureTest#commonDoesNotDependOnUser` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。C03（common は user に依存しない）は、全体の `ArchitectureTest`（web と repository の依存・トランザクションの注釈・エンティティを返さない・コンストラクターの注入・Lombok）に同じ規則が無いことを確かめたため、残した。

### UserRepository（読み取り: findByEmail・findById・existsByRedactedEmail）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ findByEmail | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ findById |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.3 | └ existsByRedactedEmail（伏せ字の型で渡す） |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[探す値]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 保存した正規化済みのメールアドレス | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 無いメールアドレス |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 保存したメールアドレスを大文字にした値 |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.4 | └ 保存した利用者の id |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 無い id |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見つかる（id と管理者の印が保存したとおり） | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 見つかる |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 空 |  | ◯ | ◯ |  | ◯ |  |  |  |
| OU | OU-1.4 | └ true |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.5 | └ false |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `UserRepositoryIT#findByEmail` [IT]
- C02: `UserRepositoryIT#unknownEmail` [IT]
- C03: `UserRepositoryIT#caseSensitiveLookup` [IT] — 大小を区別する（呼び手が正規化して渡す）
- C04: `UserRepositoryIT#findById（ある id）` [IT]
- C05: `UserRepositoryIT#findById（無い id）` [IT]
- C06: `UserRepositoryIT#existsByRedactedEmail（ある）` [IT]
- C07: `UserRepositoryIT#existsByRedactedEmail（無い）` [IT]
- C08: `UserRepositoryIT#existsByRedactedEmailIsCaseSensitive` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ IN・OU の組は無い。C01〜C03 と C06〜C08 は、口だけが違う同じ3つの場合（ある・無い・大文字）の組。
- findByEmail の H2 と PostgreSQL での違いは `PgPasswordFlowIT`・`PgPreferencesFlowIT` では直接は確かめていない。[要確認: 内部DB を PostgreSQL にしたときの大小の区別（照合順序）をどこで確かめているか]

### UserRepository.savePreferences（プリファレンスの保存の1文）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の利用者]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ある | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 無い id |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[保存する4項目]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 前と違う値 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 氏名に引用符・セミコロン・注釈の印を含む |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3 | **[表示のタイムゾーンの扱い]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 変えない（変える印が false、別の名前を渡す） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 変えない（変える印が false、null を渡す） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 名前を書く |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.4 | └ null を書く（消す） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4 | **[前の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ タイムゾーンが入っている |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.2 | └ タイムゾーンが空（作ったまま） | ◯ |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-5 | **[同じトランザクションの前の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 先にエンティティを読んである |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-5.2 | └ 先に読んだエンティティの別の列を変えたまま（まだ送っていない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-6 | **[読み直し]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 次のトランザクションでエンティティを読む |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6.2 | └ 同じトランザクションで列を読む |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[戻り値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 空でない（1行を更新） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ id と書いたタイムゾーン |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.3 | └ id と元のタイムゾーン |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ タイムゾーンが null |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 空 |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[行]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 4項目が新しい値 | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ タイムゾーンの列が書いた値 |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |
| OU | OU-2.3 | └ タイムゾーンの列が元の値のまま |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ タイムゾーンの列が null |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ メール・ハッシュ・管理者の印・停止・作成の時刻が元のまま | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ 氏名が文字どおりに保存され、行は1件のまま |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.7 | └ 先の変更（停止の列）が送られ、氏名が元の値に戻されない |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[読み直し]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 次のトランザクションのエンティティの4項目が新しい値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 次のトランザクションのエンティティのタイムゾーンが新しい値 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 同じトランザクションで列を読むと新しい値 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[文と接続の数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 文1本・接続を借りるのは1回 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 文1本 |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `UserRepositoryIT#updatePreferencesTouchesOnlyFourColumns` [IT]
- C02: `UserRepositoryIT#unknownUser（プリファレンス）` [IT]
- C03: `UserRepositoryIT#readAfterUpdateSeesNewValues（プリファレンス）` [IT]
- C04: `UserRepositoryIT#keepLeavesTheZone` [IT]
- C05: `UserRepositoryIT#clearAndSet（書く）` [IT]
- C06: `UserRepositoryIT#clearAndSet（消す）` [IT] — 前の段で書いた値を消す
- C07: `UserRepositoryIT#fiveValuesInOneStatement` [IT]
- C08: `UserRepositoryIT#specialCharactersAreBound` [IT]
- C09: `UserRepositoryIT#entityReadableAfterSave` [IT]
- C10: `SavePreferencesStatementCountIT#oneStatementOneConnection` [IT]
- C11: `SavePreferencesStatementCountIT#unknownUserReturnsEmpty` [IT]
- C14: `SavePreferencesStatementCountIT#pendingEntityChangeIsFlushedFirst` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C12（`SavePreferencesStatementCountIT#zoneKeptWhenNotChanging`）（残す側は C04）。同じ前の状態（タイムゾーンを書いた後）で、変える印が false の同じ分岐を通り、C04 が戻り値と列のタイムゾーンが元のままであることに加えて利用者の ID も確かめる。
- 消した: C13（`SavePreferencesStatementCountIT#nullZoneClearsTheColumn`）（残す側は C06）。タイムゾーンを書いた後に、変える印が true で null を渡す同じ分岐を通り、C06 が戻り値と列の null を同じく確かめる。
- 残した（まとめない）: C02 と C11 は、C11 が文の数（OU-4.2）を足しただけ。C05 と C10 も、C10 が文と接続の数を足し、C05 は列の値（OU-2.2）を足す。どちらも「まとめる候補」（数えるクラスの側に列の確かめを足せば C02・C05 は消せる）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01 と C07 は、タイムゾーンの扱い（変えない／書く）だけが違う。C07 が C01 の確かめ（4項目と他の列）を含むため、C01 の固有の価値は「変えないときに 4 列だけを書く」ことで、タイムゾーンの列を見ていない（[要確認: C01 は列の名前のとおり「4 列だけ」を確かめるなら、タイムゾーンの列が変わらないことも確かめるべき]）。
- 残した（まとめない）: C03 と C09 は同じ流れ（同じトランザクションで先に読み、保存し、次で読む）で、見る項目（4項目／タイムゾーン）が違う。まとめる候補。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 内部DB を PostgreSQL にしたときの同じ保存は `PgPreferencesFlowIT` が API から確かめる（「PUT /api/me/preferences」の表）。

### UserRepository.updatePasswordHashIfUnchanged（読んだハッシュが今の値のときだけ書く）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の利用者]** |  |  |  |  |  |
| IN | IN-1.1 | └ ある | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 無い id |  |  |  | ◯ |  |
| IN | IN-2 | **[読んだハッシュ]** |  |  |  |  |  |
| IN | IN-2.1 | └ 今の値と違う（古い） | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 今の値と同じ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[前の状態]** |  |  |  |  |  |
| IN | IN-3.1 | └ 4項目のプリファレンスを変えてある |  |  | ◯ |  |  |
| IN | IN-4 | 同じトランザクションで先に読み、更新の後にもう一度読む |  |  |  |  | ◯ |
| OU | OU-1 | **[戻り値（更新した行の数）]** |  |  |  |  |  |
| OU | OU-1.1 | └ 0 | ◯ |  |  | ◯ |  |
| OU | OU-1.2 | └ 1 |  | ◯ |  |  |  |
| OU | OU-2 | **[行]** |  |  |  |  |  |
| OU | OU-2.1 | └ ハッシュが元のまま | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 新しいハッシュ |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 4項目のプリファレンスが元のまま |  |  | ◯ |  |  |
| OU | OU-3 | **[読み直し]** |  |  |  |  |  |
| OU | OU-3.1 | └ 同じトランザクションの読み直しが新しいハッシュ |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserRepositoryIT#conditionalHashUpdate（古いハッシュ）` [IT]
- C02: `UserRepositoryIT#conditionalHashUpdate（今のハッシュ）` [IT] — 前の段の続き
- C03: `UserRepositoryIT#hashUpdateKeepsPreferences` [IT]
- C04: `UserRepositoryIT#unknownUser（ハッシュ）` [IT]
- C05: `UserRepositoryIT#readAfterUpdateSeesNewValues（ハッシュ）` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。同時の変更での条件付きの更新の効きは `PasswordChangeConcurrencyIT` がサービスから確かめる（「UserAccountService.changePassword」の表）。

### UserRepository.updateSuspended（停止の列の更新）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の利用者]** |  |  |  |  |
| IN | IN-1.1 | └ ある | ◯ |  | ◯ | ◯ |
| IN | IN-1.2 | └ 無い id（別の利用者がいる） |  | ◯ |  |  |
| IN | IN-2 | **[値]** |  |  |  |  |
| IN | IN-2.1 | └ 停止して再開する | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ 停止する |  | ◯ |  |  |
| IN | IN-3 | **[読み直し]** |  |  |  |  |
| IN | IN-3.1 | └ 列を JDBC で読む | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ 同じトランザクションでエンティティを読む |  |  | ◯ |  |
| IN | IN-3.3 | └ 次のトランザクションでエンティティを読む |  |  |  | ◯ |
| OU | OU-1 | **[戻り値]** |  |  |  |  |
| OU | OU-1.1 | └ 1 | ◯ |  |  |  |
| OU | OU-1.2 | └ 0 |  | ◯ |  |  |
| OU | OU-2 | **[列]** |  |  |  |  |
| OU | OU-2.1 | └ 停止の列が false → true → false | ◯ |  |  |  |
| OU | OU-2.2 | └ ほかの列（メール・ハッシュ・管理者の印・4項目・作成の時刻）が元のまま | ◯ |  |  |  |
| OU | OU-2.3 | └ 別の利用者の行が変わらない |  | ◯ |  |  |
| OU | OU-3 | **[エンティティ]** |  |  |  |  |
| OU | OU-3.1 | └ false → true → false（同じトランザクション） |  |  | ◯ |  |
| OU | OU-3.2 | └ true → false（次のトランザクション） |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserRepositoryIT#updateSuspendedTouchesOnlyTheSuspendedColumn` [IT]
- C02: `UserRepositoryIT#updateSuspendedOfUnknownUser` [IT]
- C03: `UserRepositoryIT#readAfterUpdateSuspendedSeesNewValue` [IT]
- C04: `UserSchemaIT#suspendedIsWrittenAndReadBack` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03 と C04 は同じ「停止して再開してエンティティで読む」を、トランザクションの境の内と外で確かめる（同じ層）。C01 が列の値を、C03 が同じトランザクションの読みを確かめるため、C04 の固有の価値は「次のトランザクションで読める」ことだけで、ほぼ C01 に含まれる（まとめる候補・消す候補に近い）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- サービスからの停止・再開は `UserSuspensionIT` が確かめる（「UserAccountService（停止・再開）」の表）。

### 利用者の表（users）のスキーマと移行

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[移行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 起動のときに V2・V3 を当てた | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ V7（氏名と3つの表示の値の列） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ V9（停止の列） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ V14（表示のタイムゾーンの列） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-1.5 | └ V14 の移行のファイルの中身 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ V14 まで当てた DB に、前の版（V1〜V13）の Flyway を当てる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 前の版で V13 まで当てて行を書き、今の版で V14 を当てる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[書き込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ エンティティで保存する |  | ◯ |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 同じメールアドレスを2回保存する |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ password_hash を NULL で追記する |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ email を NULL で追記する |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 254 コードポイント（サロゲートペア）の氏名と3つの表示の値をエンティティで保存する |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ display_name を省いて追記する |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ language・theme・font_size を省いて追記する |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ テーマの列に想定外の大文字の値を追記する |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 停止の列を省いて追記する（V9 の前の形） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 前の版の列だけで追記する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.11 | └ タイムゾーンが入っている行の、前の版の4列だけを更新する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.12 | └ JVM のタイムゾーンが Asia/Tokyo で UTC の時刻を保存する |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[移行の記録]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 成功として記録される | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 前の版の検証と移行が成功し、何も当てず、最後の版は 14 のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 今の版は V14 の1つだけを当てる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[列の定義]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ VARCHAR(64)・NULL を許す・既定の値なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 移行は ADD COLUMN の1文だけで、drop・index・constraint・default を含まない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[保存と読み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ id が振られ、読み直しで同じ値 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ ConstraintViolationException |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ DataIntegrityViolationException（列の名前を含む） |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ DataIntegrityViolationException |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ エンティティの読み直しが同じ値、列は小文字の値、氏名は UTF-16 で 508 文字 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 既定の ja・system・md が入る |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ 読むときに IllegalStateException（根本の原因）ですぐに失敗する |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ 停止が false（保存した値と読み直し） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.9 | └ 停止の列が既定の false |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.10 | └ タイムゾーンの列が null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-3.11 | └ エンティティのタイムゾーンが null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.12 | └ 前の版の行が読め、足した列が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.13 | └ タイムゾーンの列が元の値のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.14 | └ 列とエンティティの時刻が保存した瞬間と同じ（JVM のタイムゾーンでずれない） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserSchemaIT#migrationsApplied` [IT]
- C02: `UserSchemaIT#entityMatchesSchema` [IT]
- C03: `UserSchemaIT#emailIsUnique` [IT]
- C04: `UserSchemaIT#requiredColumns（password_hash）` [IT]
- C05: `UserSchemaIT#requiredColumns（email）` [IT]
- C06: `UserSchemaIT#preferencesColumns` [IT]
- C07: `UserSchemaIT#preferencesColumnsRequiredAndDefaults（display_name）` [IT]
- C08: `UserSchemaIT#preferencesColumnsRequiredAndDefaults（既定の値）` [IT]
- C09: `UserSchemaIT#unexpectedStoredValueFailsFast` [IT]
- C10: `UserSchemaIT#suspendedDefaultsToFalse（エンティティ）` [IT]
- C11: `UserSchemaIT#suspendedDefaultsToFalse（列を省いた追記）` [IT]
- C12: `UserSchemaIT#displayTimeZoneColumn` [IT]
- C13: `UserSchemaIT#displayTimeZoneMigrationIsOneStatement` [IT]
- C14: `UserSchemaIT#createdAtIsInstant` [IT]
- C15: `DisplayTimeZoneMigrationCompatibilityIT#previousFlywayIgnoresTheFutureMigration` [IT] — Spring を起動せず Flyway だけ
- C16: `DisplayTimeZoneMigrationCompatibilityIT#existingRowsSurviveTheMigration` [IT]
- C17: `DisplayTimeZoneMigrationCompatibilityIT#previousVersionAddsAfterTheMigration` [IT]
- C18: `DisplayTimeZoneMigrationCompatibilityIT#previousColumnsUpdateDoesNotTouchTheNewColumn` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ IN・OU の組は無い。C12（新しい行のタイムゾーンが null）と C17（前の版の形の追記でタイムゾーンが null）は、書き込みの形が違うため別の条件。C09 の「想定外の保存値ですぐに失敗」は `PreferenceValuesTest#columnValues`（大文字）と同じ決まりを、実際のエンティティの読みで確かめる（層の違いに価値あり）。
- 残した（まとめない）: C01・C06・C10・C12 の「移行が成功で記録される」は、同じ形の確かめが版ごとに散らばる。移行の記録の確かめを1つにまとめる候補（版ごとの列の確かめは残す）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 版ごとの確かめは同じテストの中で列の確かめと続けて行っており、データだけが違う同じ形のテストではない。
- C14 は JVM のタイムゾーンが Asia/Tokyo であることを前提として確かめる（テストの JVM の設定に依る）。

### UserRepository（管理の一覧の問い合わせと検索）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ countBySearch | ◯ |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ findAdminRowsBySearch | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ findAdminRows（検索なし） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ count |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[データ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ メールアドレスに当たる行と、氏名（大文字）に当たる行 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 登録の日時が前後し、同じ日時の行が2つある |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 当たる行が 21 件 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 全角英字の氏名 |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ アクセント付きの大文字の氏名 |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ メールアドレスで探す行 |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ %・_・\ を含む氏名と、その位置が別の文字の似た氏名 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 点付きの大文字 I の氏名 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ ß の氏名と SS の氏名 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.10 | └ 氏名に印を持つ行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[検索の文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 印（小文字） | ◯ | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 全角の小文字で |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ ASCII の大文字で |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ アクセント付きの小文字で |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ メールアドレスを大文字で |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 氏名そのまま（記号を含む） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ % を含む一部 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.8 | └ _ を含む一部 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.9 | └ \ を含む一部 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.10 | └ 点付きの I をそのまま |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.11 | └ ß を含む小文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.12 | └ ss の小文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[ページ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 1ページ目（20 件） | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 2ページ目 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 3ページ目（範囲の外） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 十分に大きいページ |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1 | **[件数と行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 数と行がメールと氏名の両方に当たる（2件） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 登録の日時の昇順、同じ日時は id の昇順 |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 総数 21・1ページ目 20 件で先頭が最初の行・2ページ目 1 件・3ページ目は空 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 検索なしの1ページは 20 件以内、全体の数は 21 以上 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ その行だけに当たる |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 記号は文字どおりに当たり、似た行に当たらない |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 点付きの I が自分自身に当たらない（今の違いの固定） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ ß と SS は別々に当たる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.9 | └ 印で数えると3件（全角・アクセント・メール） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[流れた SQL]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ILIKE と ESCAPE を使い、検索の値を SQL に埋め込まない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 3つの問い合わせのどれも password_hash を読まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminQueriesIT#ilikeQueryIsAccepted` [IT]
- C02: `UserAdminQueriesIT#ordering（検索あり）` [IT]
- C03: `UserAdminQueriesIT#ordering（検索なし）` [IT]
- C04: `UserAdminQueriesIT#paging` [IT] — 1つの流れで3ページと総数を見る
- C05: `UserAdminQueriesIT#caseInsensitive（全角）` [IT]
- C06: `UserAdminQueriesIT#caseInsensitive（ASCII の大文字）` [IT]
- C07: `UserAdminQueriesIT#caseInsensitive（アクセント付き）` [IT]
- C08: `UserAdminQueriesIT#caseInsensitive（メールアドレス）` [IT]
- C09: `UserAdminQueriesIT#caseInsensitive（印で数える）` [IT]
- C10: `UserAdminQueriesIT#wildcardsAreLiteral（氏名そのまま）` [IT] — 件数1も確かめる
- C11: `UserAdminQueriesIT#wildcardsAreLiteral（%）` [IT]
- C12: `UserAdminQueriesIT#wildcardsAreLiteral（_）` [IT]
- C13: `UserAdminQueriesIT#wildcardsAreLiteral（\）` [IT]
- C14: `UserAdminQueriesIT#knownDifferences（点付きの I）` [IT]
- C15: `UserAdminQueriesIT#knownDifferences（ß）` [IT]
- C16: `UserAdminQueriesIT#knownDifferences（ss）` [IT]
- C17: `UserAdminQueriesIT#doesNotReadPasswordHash` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と C09 は、メールと氏名の両方に当たる数を確かめる点が重なる（C01 は SQL の形も、C09 は大小・全角・アクセントの違う行を数える）。まとめる候補。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 重複候補（表の外）: エスケープと小文字化の決まりは `SearchTextTest`（「SearchText」の表の C09〜C11・C14・C15）と重なる。こちらは実際の DB（H2）の ILIKE で当たり方を確かめる点に価値があり、消す候補ではない。
- 内部DB を PostgreSQL にしたときの ILIKE の当たり方（点付き I・ß の違い）は、この機能のテストのフォルダでは確かめていない。[要確認: Pg-IT で一覧の検索を確かめているか（useradmin の側か）]

### UserRepository（管理の更新と1件の読み: updateProfile・updateAdminFlag・findAdminRow・findActiveAdminIds）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ updateProfile | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ findActiveAdminIds |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ findAdminRow |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ updateAdminFlag |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[対象の利用者]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ある | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |
| IN | IN-2.2 | └ 無い id |  | ◯ |  |  |  | ◯ |  | ◯ |  |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 今と違う氏名と言語 | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 今と同じ氏名と言語 |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 管理の印を付ける |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3.4 | └ 管理の印を外す |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[利用者の組]** |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 停止していない管理者・ロック中の管理者・停止した管理者・管理者でない利用者 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[戻り値（更新した行の数）]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 1 | ◯ |  | ◯ |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 0 |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[列]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 氏名と言語だけが変わり、ほかの列は同じ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 管理の印の列だけが変わり、ほかの列は同じ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[読み直し]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 同じトランザクションの findAdminRow が新しい印 |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 後の findAdminRow が外した印 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[管理者の一覧]** |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ id の昇順で、停止していない管理者（ロック中を含む）だけ |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5 | **[1件の読み]** |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ id・管理の印・停止・言語を返し、password_hash を読まない |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-5.2 | └ 空 |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserAdminQueriesIT#updateProfileChangesTwoColumns` [IT]
- C02: `UserAdminQueriesIT#updateProfileUnknownAndSame（無い id）` [IT]
- C03: `UserAdminQueriesIT#updateProfileUnknownAndSame（同じ値）` [IT]
- C04: `UserAdminQueriesIT#activeAdminIds` [IT]
- C05: `UserAdminQueriesIT#findAdminRow（ある）` [IT]
- C06: `UserAdminQueriesIT#findAdminRow（無い id）` [IT]
- C07: `UserAdminQueriesIT#updateAdminFlag（付ける）` [IT]
- C08: `UserAdminQueriesIT#updateAdminFlag（無い id）` [IT]
- C09: `UserAdminQueriesIT#updateAdminFlag（外す）` [IT] — 前の段の続き

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。サービスの口（管理の印・停止）からの確かめは `UserAdminAccountIT`・`UserSuspensionIT`（「UserAccountService（管理の口）」の表）。

### UserRowLockRepository（利用者の行の排他）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ lockAdminRowsAndTarget（管理者の行と対象の行） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ lockUserRow（対象の行だけ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[DB の振る舞い（モック）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ LockTimeoutException | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ PessimisticLockException |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ QueryTimeoutException |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 原因が SQLState HYT00・コード 50200 の PersistenceException |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 原因が SQLState 40001 の PersistenceException |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ ほかの PersistenceException |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 行を返す |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[実際の DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 管理者・対象・ほかの利用者があり、id の順と登録の日時の順が逆で、途中の管理者の行を別の接続が持つ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 停止した管理者がいて、対象が無い |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 対象の行を別の接続が持つ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-3.4 | └ 管理者の行を別の接続が持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ 何も持たない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-4 | **[対象の利用者]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ ある |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-4.2 | └ 無い |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Busy（例外を外へ出さない） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |
| OU | OU-1.2 | └ 同じ例外をそのまま投げる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Acquired（排他した id の一覧） |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ Acquired(true) |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ Acquired(false) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[排他]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ id の昇順に1行ずつ排他する（待つ間、小さい id は排他済み、大きい id はまだ） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 排他した id は昇順で、管理者と対象を含み、ほかを含まない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 停止した管理者も含み、無い対象を含まない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 3000 ms 以上待って Busy（9000 ms 以内） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-2.5 | └ 対象の行だけを排他し、ほかの行を待たない（2000 ms 未満） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ PESSIMISTIC_WRITE・3000 ms のヒント・名前付きの引数 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ SQL が ORDER BY と FOR UPDATE WAIT 3 で、実行計画が主キーの順 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ WARN を1回ずつ、スタックトレースなし、行の値を含まず、lockKind と exceptionClass だけ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserRowLockRepositoryTest#lockFailuresBecomeBusy（LockTimeoutException）` [Unit]
- C02: `UserRowLockRepositoryTest#lockFailuresBecomeBusy（PessimisticLockException）` [Unit]
- C03: `UserRowLockRepositoryTest#lockFailuresBecomeBusy（QueryTimeoutException）` [Unit]
- C04: `UserRowLockRepositoryTest#lockFailuresBecomeBusy（HYT00）` [Unit]
- C05: `UserRowLockRepositoryTest#lockFailuresBecomeBusy（40001）` [Unit]
- C06: `UserRowLockRepositoryTest#otherExceptionsPassThrough` [Unit]
- C07: `UserRowLockRepositoryTest#acquired（管理者の行）` [Unit]
- C08: `UserRowLockRepositoryTest#acquired（対象がある）` [Unit]
- C09: `UserRowLockRepositoryTest#acquired（対象が無い）` [Unit]
- C10: `UserRowLockRepositoryTest#lockSettings` [Unit]
- C11: `UserRowLockRepositoryTest#lockFailureIsLoggedWithoutValues` [Unit]
- C12: `UserRowLockRepositoryIT#locksInAscendingIdOrder` [IT]
- C13: `UserRowLockRepositoryIT#suspendedAdminsAndMissingTarget` [IT]
- C14: `UserRowLockRepositoryIT#adminRowsBusy` [IT]
- C15: `UserRowLockRepositoryIT#userRowOnly（管理者の行が持たれている）` [IT]
- C16: `UserRowLockRepositoryIT#userRowOnly（対象が無い）` [IT]
- C17: `UserRowLockRepositoryIT#userRowOnly（対象の行が持たれている）` [IT]
- C18: `UserRowLockRepositoryIT#explainUsesPrimaryKey` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09（Unit の対象が無い）と C16（IT の対象が無い）は同じ OU を別の層で確かめる。IT は実際の問い合わせが空を返すことを確かめるため価値あり（まとめる候補にもしない）。
- 残した（まとめない）: C01〜C05 と C11 は、C11 が C01・C02 の例外で Busy になることも確かめる（OU-1.1 の重なり）。C11 の主目的はログのため、重なりは小さい。C10（Unit で設定を確かめる）と C18（IT で SQL と実行計画を確かめる）は、上限の値を両方で見る（まとめる候補。IT の方が実際の SQL の形を見るため強い）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C14 と C17 は同じ「対象の行を持たれて 3000 ms 以上で Busy」を、2つの口で確かめる（口が違うため重複ではない）。時間を測る IT は実行に3秒以上かかる（C14・C17 で計6秒以上）。

### UserAccountService.verifyPassword（パスワードの照合）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[メールアドレス]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録済み（前後の空白と大文字を含む） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 登録済み（正規化済み） |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 未登録 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ null |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[パスワード]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい | ◯ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 違う |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 72 バイトを超える |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[利用者の状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 停止していない | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 停止中 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[型の定義]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 公開の口（verifyPassword・existsByEmail）の引数 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.2 | └ PasswordVerification と UserSummary の record の項目 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.3 | └ PasswordVerification の toString（利用者が見つかった） |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.4 | └ PasswordVerification の toString（見つからない） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 一致 | ◯ |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 不一致 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 正規化したメールアドレスを持つ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 4つの表示の値を持つ要約あり | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 要約なし |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 要約の停止が true（停止の判定は呼び出し元が行う） |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[照合と検索]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 照合は1回だけ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ ダミーのハッシュと1回だけ照合する |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 入力のパスワードを照合に渡さず、ダミーの代わりの入力で1回照合する |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 検索も照合もしない（NullPointerException） |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ メールアドレスの検索は1回 |  |  | ◯ |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[型]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ メールアドレスは RedactedText だけで受け、String で受けない |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ PasswordVerification にハッシュの項目が無く、UserSummary の項目が決めた順 |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ toString にメールと氏名を出さず、結果と id を出す |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ toString にメールを出さず、user=null と結果を出す |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAccountServiceTest#matches` [Unit]
- C02: `UserAccountServiceTest#mismatch` [Unit]
- C03: `UserAccountServiceTest#unknownUser` [Unit]
- C04: `UserAccountServiceTest#tooLong` [Unit]
- C05: `UserAccountServiceTest#verifyPasswordRejectsNullEmail` [Unit]
- C06: `UserAccountServiceTest#summaryCarriesSuspension（照合）` [Unit]
- C07: `UserAccountServiceTest#emailLookupsTakeNoString` [Unit]
- C08: `UserAccountServiceTest#summaryFields` [Unit]
- C09: `UserAccountServiceTest#passwordVerificationStringHidesEmail（見つかった）` [Unit]
- C10: `UserAccountServiceTest#passwordVerificationStringHidesEmail（見つからない）` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。C01 と C06 は利用者の停止の有無が違う。ログインの API からの照合は auth の機能のテスト（この PCL の外）。
- C03・C04 の「ダミーと1回照合」は、時間の差で登録の有無を推測させないための決まり（認証の失敗の場合のため、決まりで要るテスト）。

### UserAccountService.createUser（利用者の作成）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[メールアドレス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 未登録（前後の空白と大文字を含む） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 未登録 |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-1.3 | └ 登録済み（大小が違う） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 登録済み（同じ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ メールアドレスの形でない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[ほかの値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい値（氏名の前後に空白） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 正しい値 |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.3 | └ 氏名が空白だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 氏名が 255 コードポイント |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 氏名に書式文字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ パスワードが短い |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ パスワードが null |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 言語が null |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ テーマが null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 文字の大きさが null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | NewUser が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4 | **[保存の結果（モック）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ メールアドレスの一意の制約の違反 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ ほかの制約の違反 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 原因の無い DataIntegrityViolationException |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[トランザクション]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 呼び出し元のトランザクションの中で、後で巻き戻す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5.2 | └ 自分のトランザクション |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-5.3 | └ 呼び出し元のトランザクションの中で、登録済みの後に確定しようとする |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-6 | 同じメールアドレスの2つの作成がハッシュの計算で重なる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-7 | **[ログの水準]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-7.2 | └ cherry.mastersmith を TRACE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-8 | NewUser の toString |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Created(id) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ EmailAlreadyUsed |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ DataIntegrityViolationException をそのまま投げる |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException（例外の文にメールアドレスとパスワードを含まない） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ UnexpectedRollbackException（呼び出し元は巻き戻す必要がある） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ Created 1件と EmailAlreadyUsed 1件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2 | **[保存]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 正規化したメール・ハッシュ・管理の印なし・時計の時刻・除いた氏名と値で保存する | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ ハッシュの計算も保存もしない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ DB を触らない |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 行に氏名・言語・テーマ・文字の大きさ・管理の印なしが入る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.5 | └ ロックの状態の行が1件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-2.6 | └ 利用者の行もロックの状態の行も残らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.7 | └ 利用者の行は1件のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-3 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ UserCreatedEvent を1回出す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 出さない |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[漏れ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ログと監査の行に、メールアドレス（大小とも）と一意の違反の文が出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.2 | └ TRACE の呼び出しの追跡が出る（ENTER） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.4 | └ toString にメール・氏名・パスワードを出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserAccountServiceTest#createUser` [Unit]
- C02: `UserAccountServiceTest#createUserWithRegisteredEmail` [Unit]
- C03: `UserAccountServiceTest#createUserUniqueViolation（メールの一意の違反）` [Unit]
- C04: `UserAccountServiceTest#createUserUniqueViolation（ほかの違反）` [Unit]
- C05: `UserAccountServiceTest#createUserUniqueViolation（原因なし）` [Unit]
- C06: `UserAccountServiceTest#createUserRefusesInvalidValues（氏名が空白）` [Unit]
- C07: `UserAccountServiceTest#createUserRefusesInvalidValues（氏名が長い）` [Unit]
- C08: `UserAccountServiceTest#createUserRefusesInvalidValues（書式文字）` [Unit]
- C09: `UserAccountServiceTest#createUserRefusesInvalidValues（短いパスワード）` [Unit]
- C10: `UserAccountServiceTest#createUserRefusesInvalidValues（パスワードが null）` [Unit]
- C11: `UserAccountServiceTest#createUserRefusesInvalidValues（言語が null）` [Unit]
- C12: `UserAccountServiceTest#createUserRefusesInvalidValues（テーマが null）` [Unit]
- C13: `UserAccountServiceTest#createUserRefusesInvalidValues（文字の大きさが null）` [Unit]
- C14: `UserAccountServiceTest#createUserRefusesInvalidValues（メールの形でない）` [Unit]
- C15: `UserAccountServiceTest#createUserRefusesInvalidValues（null）` [Unit]
- C16: `UserAccountServiceTest#stringFormsMaskSecrets（NewUser）` [Unit]
- C17: `UserCreationIT#joinsCallerTransaction` [IT]
- C18: `UserCreationIT#createsWithValues` [IT]
- C19: `UserCreationIT#ownTransactionEmailAlreadyUsed` [IT]
- C20: `UserCreationIT#callerMustRollBack` [IT]
- C21: `UserCreationIT#overlappingCreations` [IT]
- C23: `UserSecretLeakIT.UniqueViolation#traceLevel` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C22（もとの `UserUniqueViolationSecretLeakIT#infoLevel`。既定の INFO で同じ重なりを作る）（残す側は C23）。本体にログの水準で分かれる経路は無く、`cherry.mastersmith` を TRACE にしても Hibernate のロガーの水準は変わらないため、C23 の出力は INFO で出る行をすべて含み、同じ確かめ（OU-1.7・OU-4.1）をする。C22 だけが見ていた「追跡の行が出ない」は既定の水準の確かめで、漏れの確かめではない。
- 残した（まとめない）: C21（`UserCreationIT#overlappingCreations`）と C23（`UserUniqueViolationSecretLeakIT#traceLevel`）は同じ重なりを同じ待ち合わせで作り、OU-1.7 を共に確かめる。漏れの検査は決まりで要るため「まとめる候補」（C21 の行の数の確かめを C23 に足せば C21 は消せる）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 C23 は段4で `UserSecretLeakIT.UniqueViolation#traceLevel` にまとめ、TRACE の確かめは残した。
- 残した（まとめない）: C02（Unit の登録済み）と C19（IT の登録済み）は、IT が自分のトランザクションで UnexpectedRollback にならないことも確かめるため、層の価値が違う。C03（Unit の一意の違反）は C21 の IT で実際に起こす違反と同じ場合を、モックで作る（まとめる候補: 違反の名前の見分けは Unit でしか細かく見ていない）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C06〜C13 の不正な値は、DisplayName・PasswordPolicy・PreferenceValues の各表の決まりを作成の口で再び確かめる。ここでは「想定外の誤りとして拒否し DB に触れない」ことが固有で、1件ずつの決まりの細部は値の型のテストに任せられる（まとめる候補: 代表の数件に絞れる）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### UserAccountService（読み取りの口: findById・findDisplayName・findLanguage・existsByEmail・findSummariesByIds）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ findById | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ findDisplayName |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ findLanguage |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ existsByEmail |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ findSummariesByIds |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.6 | └ UserSummary の toString |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ある利用者（停止していない） | ◯ |  | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ 停止中の利用者 |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 無い id |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 登録済みのメールアドレス（前後の空白と大文字を含む） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 未登録のメールアドレス |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ null |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ ID の集合（3人を順不同で、1人は停止中） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ 無い ID（0・負・最大値）を含む集合 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.9 | └ 空の集合 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 4つの表示の値を持つ要約 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 空 |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 伏せ字の型の氏名（toString は値を出さない） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 保存した言語 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ true（伏せ字の検索を使い、文字列の検索を使わない） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ false |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ NullPointerException |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 要約の停止が false | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 要約の停止が true |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[まとめて読む]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ id の昇順で、氏名と停止を持つ要約 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 問い合わせは1文 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 無い ID を除く |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 空で、文を流さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[文字列の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ toString に停止と id を出し、メールと氏名を出さない |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ toString に表示の値を出し、メールと氏名を出さない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ UserAdminSummary の toString に id を出し、メール・氏名・ハッシュを出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAccountServiceTest#findById（ある）` [Unit]
- C02: `UserAccountServiceTest#findById（無い）` [Unit]
- C03: `UserAccountServiceTest#findDisplayNameAndLanguage（氏名）` [Unit]
- C04: `UserAccountServiceTest#findDisplayNameAndLanguage（言語）` [Unit]
- C05: `UserAccountServiceTest#findDisplayNameAndLanguage（無い）` [Unit]
- C06: `UserAccountServiceTest#existsByRedactedEmail（登録済み）` [Unit]
- C07: `UserAccountServiceTest#existsByRedactedEmail（未登録）` [Unit]
- C08: `UserAccountServiceTest#existsByRedactedEmail（null）` [Unit]
- C10: `UserAccountServiceTest#summaryCarriesSuspension（停止中）` [Unit] — 停止していない段は消した（C09）
- C11: `UserAccountServiceTest#summaryStringShowsSuspension（停止中）` [Unit]
- C12: `UserAccountServiceTest#summaryStringShowsSuspension（停止していない）` [Unit]
- C13: `UserAccountServiceTest#stringFormsMaskSecrets（UserSummary）` [Unit]
- C14: `UserSummariesByIdsIT#readsManyWithOneStatement` [IT]
- C15: `UserSummariesByIdsIT#missingIdsAndEmptySet（無い ID）` [IT]
- C16: `UserSummariesByIdsIT#missingIdsAndEmptySet（空の集合）` [IT]
- C17: `UserSummariesByIdsIT#stringFormIsRedacted` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C09（`UserAccountServiceTest#summaryCarriesSuspension` の停止していない利用者の段）（残す側は C01）。同じ入力（停止していない利用者の findById）で、C01 の要約の比較（record の全部の項目の一致）が停止の値（false）も含むため、C01 に OU-1.8 の ◯ を付けた。停止中の段（C10）と照合の段は残した。
- 残した（まとめない）: C12 と C13 は同じ要約の toString を、別のメソッドで別の文字を見て確かめる（まとめる候補）。C11 も同じ形。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 停止中の利用者の読みは `UserSuspensionIT`（「UserAccountService（停止・再開）」の表）でも確かめる。

### UserAccountService（停止・再開: isSuspended・setSuspended）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ isSuspended | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ setSuspended |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ findById（要約の停止） |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ある（停止していない） | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ 停止中 |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 無い id |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 停止する |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 再開する |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |
| IN | IN-4 | **[トランザクション]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 単体（モック） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-4.2 | └ 呼び出し元のトランザクションの外 |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.3 | └ 呼び出し元のトランザクションの中で巻き戻す |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.4 | └ 呼び出し元のトランザクションの中で確定する |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-4.5 | └ 同じトランザクションで先に読み、書いてから読み直す |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.6 | └ 同じトランザクションで先に別の利用者を止めた後 |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5 | **[前の状態]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ ロックの状態の行に失敗の回数とロックの期限がある管理者 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ false | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ true |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ IllegalStateException（id だけを示す） |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ IllegalTransactionStateException |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 停止の更新の口だけで書き、保存・出来事・ハッシュを使わない |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 停止の列は false のまま |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 停止の列が true |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ 同じトランザクションの isSuspended と findById が書いた値（false → true → false） |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ 先に止めた利用者も呼び出し元ごと巻き戻る |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.6 | └ 管理の印・氏名・表示の値・ロックの状態の行が変わらない |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAccountServiceTest#isSuspended（停止していない）` [Unit]
- C02: `UserAccountServiceTest#isSuspended（停止中）` [Unit]
- C03: `UserAccountServiceTest#isSuspended（無い）` [Unit]
- C04: `UserAccountServiceTest#setSuspended（ある）` [Unit]
- C05: `UserAccountServiceTest#setSuspended（無い）` [Unit]
- C06: `UserSuspensionIT#requiresTransaction` [IT]
- C07: `UserSuspensionIT#followsTheCallerTransaction（巻き戻す）` [IT]
- C08: `UserSuspensionIT#followsTheCallerTransaction（確定する）` [IT] — 前の段の続き
- C09: `UserSuspensionIT#readAfterWriteInTheSameTransaction` [IT]
- C10: `UserSuspensionIT#unknownUser（setSuspended）` [IT]
- C12: `UserSuspensionIT#otherStateIsUnchanged` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C11（`UserSuspensionIT#unknownUser` の isSuspended の段）（残す側は C03）。本体の isSuspended は利用者の行を読み、無ければ IllegalStateException を投げる同じ分岐を通る。IT の段は例外の種類だけを見ており、C03 が種類と文（id だけを示し、メールアドレスを出さない）まで確かめる。isSuspended が実際の DB から読む配線は C07〜C09 が受け持つ。
- 重複候補: C05（Unit）と C10（IT）は同じ失敗を、IT が巻き戻しの範囲まで確かめる（層の価値あり）。
- 残した（まとめない）: リポジトリの層の同じ停止の更新は「UserRepository.updateSuspended」の表。C12 は「UserRepository.updateSuspended」の表の C01（ほかの列が変わらない）とほぼ同じ確かめを、ロックの状態の行まで広げてサービスから行う（まとめる候補）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### UserAccountService（管理の一覧と氏名・言語の変更: findAdminPage・updateProfile）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ findAdminPage | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.2 | └ updateProfile |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ 管理の型（UserAdminSummary・UserAdminSlice・ProfileCommand・UserAdminRow）の toString |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[検索]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ なし（null） | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空白だけ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 記号と大文字と前後の空白を含む |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 2人に当たる印 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[ページ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 2ページ目（offset 20・size 20）で総数より小さい | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ offset が総数以上 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ offset がページの大きさの倍数でない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ size が 0 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 1ページ目（offset 0・size 20） |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4 | **[プロフィールの入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 正しい（氏名の前後に空白） |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-4.2 | └ 氏名が空白か空で、言語が不正 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-5 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ ある |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-5.2 | └ 無い |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-6 | **[トランザクション]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 単体（モック） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-6.2 | └ 読み取り専用の1つのトランザクション |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6.3 | └ 呼び出し元のトランザクションの外 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-6.4 | └ 呼び出し元のトランザクションの中 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 全体の数と検索なしの行を読み、offset と size を渡す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 検索の数と行に、同じエスケープ済みの小文字のパターンを渡す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 検索の口を使わない | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 行を読まず空、総数は返す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ IllegalArgumentException で DB を触らない |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 1つのトランザクションで数と行の2文 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 総数と行が検索に当たる2件（登録の順） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[更新]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ Invalid（displayName REQUIRED・language INVALID_VALUE） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ DB を触らない（SQL を流さない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ 除いた氏名と言語を書いて Updated |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-2.4 | └ NotFound |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ IllegalTransactionStateException で書かない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.6 | └ Invalid（種類だけを確かめる） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[文字列の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ toString にメールと氏名を出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserAccountServiceTest#adminPageWithoutSearch` [Unit]
- C02: `UserAccountServiceTest#adminPageBlankSearch` [Unit]
- C03: `UserAccountServiceTest#adminPageWithSearch` [Unit]
- C04: `UserAccountServiceTest#adminPageBeyondTotal` [Unit]
- C05: `UserAccountServiceTest#adminPageRejectsOddOffset（倍数でない）` [Unit]
- C06: `UserAccountServiceTest#adminPageRejectsOddOffset（size 0）` [Unit]
- C07: `UserAccountServiceTest#updateProfileInvalid` [Unit]
- C08: `UserAccountServiceTest#updateProfileWritesStrippedValue（ある）` [Unit]
- C09: `UserAccountServiceTest#updateProfileWritesStrippedValue（無い）` [Unit]
- C10: `UserAccountServiceTest#adminTypesHideValues` [Unit]
- C11: `UserAdminAccountIT#countAndRowsInOneRead` [IT]
- C12: `UserAdminAccountIT#updateProfileNeedsTransaction` [IT]
- C13: `UserAdminAccountIT#updateProfileInTransaction（正しい）` [IT]
- C14: `UserAdminAccountIT#updateProfileInTransaction（不正）` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C08（Unit）と C13（IT）は同じ入力と同じ OU-2.3（IT は実際の列の値を読む）。C07（Unit）と C14（IT）も同じ（IT は SQL を数えて DB に触れないことを確かめる）。どちらも層の価値があるが、Unit の側は IT に含まれる（まとめる候補）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 管理の API からの一覧と変更は useradmin の機能のテスト（この PCL の外）。リポジトリの層は「UserRepository（管理の一覧の問い合わせと検索）」の表。

### UserAccountService（排他の口と管理の印: lockAdminRowsInIdOrder・lockUserRow・findAdminSummary・setAdmin）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ lockAdminRowsInIdOrder | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.2 | └ lockUserRow |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ findAdminSummary |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ setAdmin |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-2 | **[排他の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ Busy（モック） | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 取れた・対象あり（モック） |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 取れた・対象なし（モック） |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 実際の DB で対象の行を別の接続が持つ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.5 | └ 実際の DB で何も持たれていない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ ある | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 無い |  |  | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-4 | 同じトランザクションで先に別の利用者の氏名を書き、Busy なら巻き戻しの印を付ける |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[排他の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ AdminRowsLock.Busy | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ Locked（対象の要約と有効な管理者の id）、排他の後に要約と管理者を読む順 |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ Locked（対象なしと有効な管理者の id） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ UserRowLock.Locked（対象の要約） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ UserRowLock.Locked（空） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ UserRowLock.Busy |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-1.7 | └ Busy のときに対象と管理者を読まない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 要約は対象があるときだけ読む |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[排他なしの要約]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 管理の印を持つ要約で、toString にメールを出さず、排他を使わない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 空 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[管理の印]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 管理の印の更新の口だけで書く |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ IllegalStateException（id を示す文） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 印が確定する |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[巻き戻し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 例外なく、先に書いた氏名が元に戻る |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `UserAccountServiceTest#lockAdminRowsBusy` [Unit]
- C02: `UserAccountServiceTest#lockAdminRowsAcquired` [Unit]
- C03: `UserAccountServiceTest#lockAdminRowsMissingTarget` [Unit]
- C04: `UserAccountServiceTest#lockUserRow（対象あり）` [Unit] — 要約の読みが1回であることはメソッド全体で確かめる
- C05: `UserAccountServiceTest#lockUserRow（対象なし）` [Unit]
- C06: `UserAccountServiceTest#lockUserRow（Busy）` [Unit]
- C07: `UserAccountServiceTest#findAdminSummary（ある）` [Unit]
- C08: `UserAccountServiceTest#findAdminSummary（無い）` [Unit]
- C09: `UserAccountServiceTest#setAdmin（ある）` [Unit]
- C10: `UserAccountServiceTest#setAdmin（無い）` [Unit]
- C11: `UserAdminLockPortsIT#adminRowsBusyRollsBack` [IT]
- C12: `UserAdminLockPortsIT#userRowBusyRollsBack` [IT]
- C13: `UserAdminLockPortsIT#acquiredAndSetAdmin` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ IN・OU の組は無い。C01・C06（Unit の Busy）と C11・C12（IT の Busy）は、IT が実際の排他の上限切れと巻き戻しを確かめるため層の価値あり。

### UserAccountService.rescueInitialAdmin（初期管理者の救済）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[初期管理者]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ある | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 無い |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 停止中 | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 停止していない |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 管理者でない | ◯ |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 管理者 |  | ◯ |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[設定のパスワード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 保存したハッシュと一致 |  | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |
| IN | IN-3.2 | └ 保存したハッシュと違う | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 72 バイトを超える |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[メールアドレス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 前後の空白と大文字を含む | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.2 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5 | **[書き込みの結果（モック）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ パスワードの更新が 0 行 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 停止の解除が 0 行 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-5.3 | └ 管理の印の更新が 0 行 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-6 | **[結果の型を直接作る]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 条件が空 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-6.2 | └ 条件が null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6.3 | └ 条件が1つ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Rescued（3つの条件） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Rescued（SUSPENDED） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Rescued（NO_ADMIN） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Rescued（PASSWORD） |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ NotNeeded |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ NotFound |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ IllegalStateException（id を含み、メールとハッシュを含まない） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ IllegalStateException |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.9 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.10 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| OU | OU-2 | **[書き込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 停止の解除 → 管理の印 → 読んだハッシュを条件にパスワードの更新 → 出来事 の順 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 一致していてもパスワードを書き直す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 何も書かない |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[照合]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 照合は1回だけ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 照合しない |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ InitialAdminRescuedEvent（条件と時計の時刻）を出す | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 出さない |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-5 | **[型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 条件を変えられず、toString に @ が無い |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `UserAccountServiceTest#rescueAllThreeConditions` [Unit]
- C02: `UserAccountServiceTest#rescueSingleConditions（SUSPENDED）` [Unit]
- C03: `UserAccountServiceTest#rescueSingleConditions（NO_ADMIN）` [Unit]
- C04: `UserAccountServiceTest#rescueSingleConditions（PASSWORD）` [Unit]
- C05: `UserAccountServiceTest#rescueNotNeeded` [Unit]
- C06: `UserAccountServiceTest#rescueNotFound` [Unit]
- C07: `UserAccountServiceTest#rescueOverlongPasswordIsMismatch` [Unit]
- C08: `UserAccountServiceTest#rescueWriteMismatchFails` [Unit]
- C09: `UserAccountServiceTest#rescueOtherWritesMustHitOneRow（停止の解除）` [Unit]
- C10: `UserAccountServiceTest#rescueOtherWritesMustHitOneRow（管理の印）` [Unit]
- C11: `UserAccountServiceTest#rescuedResultShape（空）` [Unit]
- C12: `UserAccountServiceTest#rescuedResultShape（null）` [Unit]
- C13: `UserAccountServiceTest#rescuedResultShape（1つ）` [Unit]
- C14: `UserAccountServiceTest#rescueRejectsMissingArguments（メールが null）` [Unit]
- C15: `UserAccountServiceTest#rescueRejectsMissingArguments（パスワードが null）` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: この表の中には無い。C01〜C04 は「InitialAdminInitializer」の表の C15〜C18（実際の起動で同じ条件を救済する IT）と対になる。IT は監査の行・トークン・ログインまで確かめるため層の価値あり。
- 重複候補: C11・C13 は「InitialAdminRescuedEvent」の表の C02・C01（出来事の型の同じ形の決まり）と同じ形を、結果の型で確かめる（別の型のため重複ではない）。

### InitialAdminInitializer（起動のときの初期管理者の作成と救済）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ メールアドレスが無い | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ パスワードが無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ メールアドレスの形でない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ パスワードが 12 文字未満 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ パスワードが 72 バイトを超える |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 正しい（メールアドレスに前後の空白と大文字） |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.7 | └ 正しい |  |  |  |  |  | ◯ |  | ◯ |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.8 | └ 設定が無い（起動） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[救済の結果（モック）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ NotNeeded |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ NotFound で、作成が Created |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ NotFound で、作成が EmailAlreadyUsed（同時の作成） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ Rescued（2つの条件） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 例外（例外の文にメールとパスワードを含む） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[既にいる初期管理者の状態（実際の起動）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ いない（初めての起動） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 有効な管理者で、パスワードが一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 停止・管理の印なし・パスワード違い・ロック中・有効なリフレッシュトークンあり |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 停止だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-3.5 | └ 管理の印なしだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ パスワード違いだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.7 | └ 停止と管理の印なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.8 | └ 停止・管理の印なし・パスワード違い（ロックなし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[起動の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 単体（createIfNeeded を直接） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 単体（afterSingletonsInstantiated） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 実際の起動（2回） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |
| IN | IN-4.4 | └ 救済の途中で失敗させる差し替え |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.5 | └ 監査の書き込みを失敗させる差し替え |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-5 | **[ログの水準]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ cherry.mastersmith を TRACE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[作成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 作らない（救済も作成も呼ばない場合を含む） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 管理者として、正規化したメール・氏名はそのメール・ja・system・md で作る |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ InitialAdminCreatedEvent を出す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 出来事を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 2回の起動で利用者は1人、cost 12 のハッシュ・ロックの状態の行・初期値を持つ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 作成の監査の行がちょうど1行（SUCCESS・system・操作した人は null）で、2回目の起動で増えない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[救済]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 停止を解き、管理の印を付ける |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ ロックを解く（失敗の回数 0・期限なし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ リフレッシュトークンを無効にする |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 設定のパスワードでログインできる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ 救済の監査の行が1行（条件のコード・system・ほかの列は null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.6 | └ 何も変えず、トークンも残し、監査の行を足さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |
| OU | OU-2.7 | └ すべて巻き戻り、監査の行が無く、アプリは動き続ける |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ 救済は確定し、救済の監査の行は無く、監査の ERROR を1回出して動き続ける |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.9 | └ 救済の口を呼ぶ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ パスワードのハッシュが設定のパスワードのものに変わる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ 前のリフレッシュトークンでの更新が 401 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.12 | └ 前のパスワードでのログインが 401 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ WARN を1回、理由と直し方（再起動）を示し、パスワードを出さない | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ INFO「既にいる」を1回、伏せ字のメールだけ（キー email なし） |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ INFO「作成しました」を1回、伏せ字のメールだけ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.4 | └ WARN「救済しました」を1回、伏せ字のメールと条件だけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-3.5 | └ ERROR「救済に失敗しました」を1回、伏せ字のメールと例外のクラスの名前だけ、スタックトレースなし |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.6 | └ ログにパスワード・メールアドレス（設定・正規化・大文字）・トークン・ハッシュが出ない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  | ◯ |
| OU | OU-3.7 | └ 監査の行にも同じ値が出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.8 | └ TRACE の呼び出しの追跡が出る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.9 | └ 「作成しませんでした」が出る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `InitialAdminInitializerTest#invalidSettings（メールが無い）` [Unit]
- C02: `InitialAdminInitializerTest#invalidSettings（パスワードが無い）` [Unit]
- C03: `InitialAdminInitializerTest#invalidSettings（メールの形でない）` [Unit]
- C04: `InitialAdminInitializerTest#invalidSettings（12 文字未満）` [Unit]
- C05: `InitialAdminInitializerTest#invalidSettings（72 バイト超）` [Unit]
- C06: `InitialAdminInitializerTest#existing` [Unit]
- C07: `InitialAdminInitializerTest#creates` [Unit]
- C08: `InitialAdminInitializerTest#duplicate` [Unit]
- C09: `InitialAdminInitializerTest#rescued` [Unit]
- C10: `InitialAdminInitializerTest#rescueFails` [Unit]
- C11: `InitialAdminInitializerTest#startupHook` [Unit]
- C12: `InitialAdminIT#createsOnce` [IT] — 2回の起動を1つの流れで見る
- C13: `InitialAdminIT#startsWithoutSettings` [IT]
- C14: `InitialAdminIT#invalidPassword` [IT]
- C15: `InitialAdminRescueIT#rescuesAllThreeConditions` [IT]
- C16: `InitialAdminRescueIT#rescuesSingleCondition（SUSPENDED）` [IT]
- C17: `InitialAdminRescueIT#rescuesSingleCondition（NO_ADMIN）` [IT]
- C18: `InitialAdminRescueIT#rescuesSingleCondition（PASSWORD）` [IT]
- C19: `InitialAdminRescueIT#notNeeded` [IT]
- C20: `InitialAdminRescueIT#failureRollsBack` [IT]
- C21: `InitialAdminRescueIT#auditFailureKeepsTheRescue` [IT]
- C22: `InitialAdminRescueIT#invalidPasswordRescuesNobody` [IT]
- C23: `InitialAdminRescueIT#withoutSettingsNothingHappens` [IT]
- C25: `UserSecretLeakIT.InitialAdmin#creationAndRescueLeakNoSecret`（TRACE） [IT] — 作成と救済の2回の起動を1つの流れで見る

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C24（もとの `InitialAdminSecretLeakIT#creationAndRescueLeakNoSecret` の INFO の回）（残す側は C25。引数化をやめて TRACE の1回の `@Test` にした）。本体にログの水準で分かれる経路は無く、TRACE で起動した出力は INFO で出る行をすべて含むため、C25 が同じ確かめ（作成と救済の INFO の行・ログと監査の行に秘密が出ない）をする。
- 残した（まとめない）: C12（`InitialAdminIT#createsOnce`）と C25（`InitialAdminSecretLeakIT`）は、ともに実際の起動で作成し、ログにパスワードとメールが出ないことを確かめる（OU-3.3・OU-3.6 が重なる）。SecretLeakIT は決まりで要るため「まとめる候補」（C12 のログの確かめを SecretLeakIT に寄せられる）。C15・C20 の OU-3.6 も同じ確かめの重なり。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 C25 は段4で `UserSecretLeakIT.InitialAdmin` にまとめ、TRACE の確かめは残した。
- 残した（まとめない）: C04（Unit の 12 文字未満）と C14（IT の 12 文字未満、利用者なし）と C22（IT の 12 文字未満、既存の利用者あり）は、設定の誤りで何もしないことを3か所で確かめる。C14 と C22 は利用者の有無が違う。C04 は単体で理由の文を、IT は実際の起動を確かめる（まとめる候補: C14 は C22 と C04 に含まれる部分が大きい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C13（設定なし、利用者なし）と C23（設定なし、停止中の利用者あり）は前の状態が違う。
- C15〜C18 は「UserAccountService.rescueInitialAdmin」の表の C01〜C04 と同じ条件を実際の起動で確かめる（層の価値あり）。救済の監査の行の形は「InitialAdminRescueCondition.code」の表の値を使う。
- 実際の起動を何度も行うため、これらの IT は重い（1列に2回の起動）。C16〜C18 の単独の条件を1回の起動にまとめられるかは [要確認: 状態を整えるのに起動が要るため、まとめられない可能性が高い]。 段4でも残した（まとめない）: 条件ごとに起動の前の状態を整える必要があり、1回の起動にまとめられない。

### InitialAdminProperties（初期管理者の設定の文字列化）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[設定の値]** |  |  |  |
| IN | IN-1.1 | └ メールアドレスとパスワードあり | ◯ |  |  |
| IN | IN-1.2 | └ 両方 null |  | ◯ |  |
| IN | IN-1.3 | └ @ の無い値 |  |  | ◯ |
| OU | OU-1 | **[toString]** |  |  |  |
| OU | OU-1.1 | └ メールは伏せ字（先頭の1文字とドメイン）、パスワードは *** | ◯ |  |  |
| OU | OU-1.2 | └ email=null と password=*** を例外なく出す |  | ◯ |  |
| OU | OU-1.3 | └ メールの値を全部伏せる（email=***） |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InitialAdminPropertiesTest#stringFormMasksEmailAndPassword` [Unit]
- C02: `InitialAdminPropertiesTest#missingValues` [Unit]
- C03: `InitialAdminPropertiesTest#valueWithoutAtSign` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C03 の伏せ字の形は `EmailAddressTest#masks`（「EmailAddress」の表の C16・C20）と同じ決まり。設定の型が mask を使うかを確かめる配線として残す価値あり（まとめる候補）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### DummyPasswordHash（未登録のときに照合するダミーのハッシュ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作るときに測ったハッシュの計算の時間]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 250 ms | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 100 ms（下限） |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 500 ms（上限） |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 99 ms |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 501 ms |  |  |  |  | ◯ |  |
| IN | IN-2 | 設定の cost が 4 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[ログ]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ INFO で cost と時間のキーを持つ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ INFO |  | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ WARN |  |  |  | ◯ | ◯ |  |
| OU | OU-2 | **[ハッシュ]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 設定の cost の bcrypt のハッシュで、代わりの入力と一致し、toString にハッシュを出さない |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DummyPasswordHashTest#withinRange（250）` [Unit]
- C02: `DummyPasswordHashTest#withinRange（100）` [Unit]
- C03: `DummyPasswordHashTest#withinRange（500）` [Unit]
- C04: `DummyPasswordHashTest#outOfRange（99）` [Unit]
- C05: `DummyPasswordHashTest#outOfRange（501）` [Unit]
- C06: `DummyPasswordHashTest#configuredCost` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し（境目の両側を1つずつ）。照合の口での使われ方は「UserAccountService.verifyPassword」の表の C03・C04。

### UserPreferencesService（プリファレンスの読み書き: getPreferences・savePreferences）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出す口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ getPreferences | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.2 | └ savePreferences |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ PreferencesCommand の toString |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ある | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 無い |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3 | **[4項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正しい（氏名の前後に空白） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 正しい |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-3.3 | └ 氏名が空、言語が大文字 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 言語が未知 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.5 | └ 文字の大きさが未知 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ Keep |  |  | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ | ◯ |  |
| IN | IN-4.2 | └ Clear |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ Text（正しい名前） |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |
| IN | IN-4.4 | └ Text（時差の形） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.5 | └ NotText |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5 | **[流れ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 1回の呼び出し（単体・モック） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-5.2 | └ 1回の呼び出し（実際の DB） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-5.3 | └ 2回続けて保存する（実際の DB） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-5.4 | └ 2つの保存を同時に（10 回繰り返す） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Ok（保存した4項目、タイムゾーンなし） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ UserNotFound |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ Invalid（displayName REQUIRED・language INVALID_VALUE） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Ok（除いた4項目と、保存済みのタイムゾーン） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ Ok（タイムゾーンが null） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ Ok（書いたタイムゾーン） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ Invalid（language・displayTimeZone の順） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.8 | └ Invalid（displayTimeZone だけ） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.9 | └ Invalid（種類だけを確かめる） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ DB に触れない |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 保存の1文を「タイムゾーンを変えない」で呼び、読み直さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 4つの列が元のまま |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 後の保存の値が残り、読み直しも後の値 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.5 | └ 5項目が片方の要求の値でそろう（混ざらない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 出さない | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-4 | **[文字列の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ toString に氏名（メールアドレスの形）とタイムゾーンを出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserPreferencesServiceTest#getPreferences（ある）` [Unit]
- C02: `UserPreferencesServiceTest#getPreferences（無い）` [Unit]
- C03: `UserPreferencesServiceTest#saveInvalid` [Unit]
- C04: `UserPreferencesServiceTest#saveValid` [Unit]
- C05: `UserPreferencesServiceTest#saveClearAndSet（Clear）` [Unit]
- C06: `UserPreferencesServiceTest#saveClearAndSet（Text）` [Unit]
- C07: `UserPreferencesServiceTest#saveInvalidZone（時差の形）` [Unit]
- C08: `UserPreferencesServiceTest#saveInvalidZone（文字列でない値）` [Unit]
- C09: `UserPreferencesServiceTest#saveForMissingUser` [Unit]
- C10: `UserPreferencesServiceTest#inputsMaskSecrets（PreferencesCommand）` [Unit]
- C11: `PreferencesPartialUpdateIT#oneErrorChangesNothing` [IT]
- C12: `PreferencesPartialUpdateIT#laterSaveWins` [IT]
- C13: `DisplayTimeZoneKeptByOtherUpdatesIT#overlappingSavesLeaveOneRequestsValues` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 同じ IN・OU の組は無い。C03（Unit の不正な値で DB に触れない）と C11（IT の不正な値で列が変わらない）は同じ決まりを別の層で確かめる（IT は実際の列を読むため価値あり、まとめる候補）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表の外）: 保存の1文の振る舞い（Keep・Clear・Text）は「UserRepository.savePreferences」の表の C04〜C06 と、API の層の「PUT /api/me/preferences」の表でも確かめる。サービスの層では、入力の種類からリポジトリの引数への写し方だけが固有。

### UserPreferencesService.changePassword（パスワードの変更）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 今が空・新しいが短い・確認が違う | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 今が 73 バイト |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 今が違う |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 今が正しく、新しいと確認が同じ |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.5 | └ 新しいが今と同じ |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ある | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-2.2 | └ 読む前に無い |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 書く前に無くなる |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[照合と書き込みの間]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 何も起きない |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 別の変更が確定している（モック: 条件付きの更新が 0 行） |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-3.3 | └ 別のスレッドで同じ利用者のパスワードの変更が確定する（実際の DB） |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.4 | └ 別のスレッドでプリファレンスの保存が確定する（実際の DB） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | PasswordChangeCommand の toString |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Invalid（currentPassword REQUIRED・newPassword TOO_SHORT・newPasswordConfirmation MISMATCH） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ CurrentMismatch |  | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-1.3 | └ Changed |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ | ◯ |
| OU | OU-1.4 | └ UserNotFound |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[照合とハッシュの計算]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 照合しない | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 照合とハッシュの計算を1回ずつ、トランザクションの外で行う（接続を持たない） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ ハッシュを計算しない |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[書き込み]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 更新しない | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 読んだハッシュを条件に新しいパスワードのハッシュを書き、待ち合わせの口の後に書く |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 先に確定したパスワードだけが使え、後の要求と元のパスワードは使えない |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 重なった保存の4項目と新しいハッシュの両方が残る |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[出来事と監査]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 出さない | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.2 | └ FAILURE（CURRENT_PASSWORD_MISMATCH）を1回 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ FAILURE を1回、利用者・時刻・送信元を持ち、トランザクションの外で出す |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ SUCCESS を1回、トランザクションの中で出す |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ 監査の行が SUCCESS と FAILURE:CURRENT_PASSWORD_MISMATCH の2行 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.6 | └ FAILURE をトランザクションの外で出す |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5 | **[文字列の形]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ toString にパスワードを出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `UserPreferencesServiceTest#passwordInputError` [Unit]
- C02: `UserPreferencesServiceTest#tooLongCurrentPassword` [Unit]
- C03: `UserPreferencesServiceTest#wrongCurrentPassword` [Unit]
- C04: `UserPreferencesServiceTest#changes` [Unit]
- C05: `UserPreferencesServiceTest#bcryptRunsOutsideTransactions` [Unit]
- C06: `UserPreferencesServiceTest#samePassword` [Unit]
- C07: `UserPreferencesServiceTest#changedByOther` [Unit]
- C08: `UserPreferencesServiceTest#userGone（読む前）` [Unit]
- C09: `UserPreferencesServiceTest#userGone（書く前）` [Unit]
- C10: `UserPreferencesServiceTest#inputsMaskSecrets（PasswordChangeCommand）` [Unit]
- C11: `PasswordChangeConcurrencyIT#laterRequestLoses` [IT]
- C12: `PreferencesPartialUpdateIT#overlappingSaveAndPasswordChangeKeepBoth` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04 と C05 は同じ入力と準備で、確かめる OU（書き込みと出来事／照合の回数とトランザクションの外）が違う。1つのメソッドにまとめられる（まとめる候補）。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 重複候補: C07（Unit で別の変更が先に確定）と C11（IT で実際に重ねる）は同じ場合を別の層で確かめる。IT は待ち合わせで実際に重ね、監査の行まで見るため価値あり。
- 重複候補（表の外）: C01 の入力の誤りは「PasswordChangeValidation」の表の C14 と同じ入力で、サービスが DB・照合・出来事に触れないことが固有。API の層は「PUT /api/me/password」の表。

### 表示のタイムゾーンの列がほかの更新で消えないこと

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[前の状態]** |  |  |  |
| IN | IN-1.1 | └ 表示のタイムゾーンを保存済み | ◯ | ◯ | ◯ |
| IN | IN-2 | **[ほかの更新]** |  |  |  |
| IN | IN-2.1 | └ パスワードの変更 | ◯ |  |  |
| IN | IN-2.2 | └ 停止と再開 |  | ◯ |  |
| IN | IN-2.3 | └ 管理の印を付けて外す |  | ◯ |  |
| IN | IN-2.4 | └ 管理者による氏名と言語の変更 |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ パスワードの変更が Changed | ◯ |  |  |
| OU | OU-1.2 | └ タイムゾーンの列が元の値のまま | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 氏名が変わる |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DisplayTimeZoneKeptByOtherUpdatesIT#passwordChange` [IT]
- C02: `DisplayTimeZoneKeptByOtherUpdatesIT#suspensionAndAdminMark` [IT] — 4つの更新を順に行う一連の流れを1列にまとめた
- C03: `DisplayTimeZoneKeptByOtherUpdatesIT#profileUpdateByAdmin` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。リポジトリの層の「ほかの列が変わらない」確かめ（「UserRepository.updateSuspended」の表の C01、「UserRepository（管理の更新と1件の読み）」の表の C01・C07）は、タイムゾーンの列を列の一覧に入れていない。[要確認: リポジトリの層の確かめにタイムゾーンの列を足せば、この表の C02・C03 は不要になるか]

### POST /api/me/password（パスワードの変更の API）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一般の利用者のアクセストークン | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 管理者のアクセストークン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 停止された利用者の（停止の前に出た）アクセストークン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ トークンなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 改ざんしたトークン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[今のパスワード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ 違う |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[新しいパスワード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正しい値 | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ 11 コードポイント（1バイト文字） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 空 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 73 バイト |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 11 コードポイント（サロゲートペア） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 12 コードポイント（1バイト文字） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 72 バイト |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 12 コードポイント（サロゲートペア） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[確認の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 新しいパスワードと同じ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 違う |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[本文の余分な項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ suspended と admin を true |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-5.2 | └ suspended を false |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-6 | **[前後の状況]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 別の端末でもログインしている |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.2 | └ 時計を進める（アクセストークンの期限の直前と時点） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.3 | └ 6回続けて今のパスワードを誤った後に正しく送る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.4 | └ Accept-Language が ja と en |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-7 | **[内部DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-7.1 | └ H2 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-7.2 | └ PostgreSQL |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204・本文なし・Set-Cookie なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 400 PASSWORD_CURRENT_MISMATCH で fieldErrors なし |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED で fieldErrors に項目と理由 |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ fieldErrors が newPasswordConfirmation の MISMATCH の1件だけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 401 AUTHENTICATION_REQUIRED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.6 | └ title が言語ごとの文言で、detail が言語で違う |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 204 |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |   | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 新しいパスワードでログインでき、前のパスワードは 401 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ ハッシュが変わらない |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 監査の行が増えない |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ そのパスワードでログインできる |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ 前のパスワードでのログインが 200 のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2.6 | └ 停止と管理の印が変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.7 | └ 停止のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.8 | └ 利用者の行が変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-3 | **[トークン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ アクセストークンもリフレッシュトークンも使える |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 両方の端末のリフレッシュが 200 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 前のアクセストークンは期限の直前まで 200、期限の時点で 401 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 次の要求も通る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.5 | └ アクセストークンが 401 になる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[ロック]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ログインのロックの状態の行に触れない（失敗の回数 0・期限なし） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `MePasswordApiIT#changes（member）` [IT]
- C02: `MePasswordApiIT#wrongCurrentPassword` [IT]
- C03: `MePasswordApiIT#ruleBoundariesRejected（11・1バイト文字）` [IT]
- C04: `MePasswordApiIT#ruleBoundariesRejected（空）` [IT]
- C05: `MePasswordApiIT#ruleBoundariesRejected（73 バイト）` [IT]
- C06: `MePasswordApiIT#ruleBoundariesRejected（11・サロゲートペア）` [IT]
- C07: `MePasswordApiIT#ruleBoundariesAccepted（12・1バイト文字）` [IT]
- C08: `MePasswordApiIT#ruleBoundariesAccepted（72 バイト）` [IT]
- C09: `MePasswordApiIT#ruleBoundariesAccepted（12・サロゲートペア）` [IT]
- C10: `MePasswordApiIT#confirmationMismatch` [IT]
- C11: `MePasswordApiIT#otherDevicesKeepTheirRefreshTokens` [IT]
- C12: `MePasswordApiIT#issuedAccessTokenWorksUntilExpiry` [IT]
- C13: `MePasswordApiIT#mismatchesAreNotLimited` [IT] — 7回の要求を1つの流れで見る
- C14: `MePasswordApiIT#errorTextsFollowAcceptLanguage（不一致）` [IT]
- C15: `MePasswordApiIT#errorTextsFollowAcceptLanguage（入力の誤り）` [IT]
- C16: `MePasswordApiIT#changes（admin）` [IT]
- C17: `MePasswordApiIT#suspensionAndAdminCannotBeSetThroughPasswordChange` [IT]
- C18: `MePasswordApiIT#suspendedUserCannotResumeThroughPasswordChange` [IT]
- C19: `MePreferencesApiIT#unauthenticated（パスワード・トークンなし）` [IT]
- C20: `MePreferencesApiIT#unauthenticated（パスワード・改ざん）` [IT]
- C21: `PgPasswordFlowIT#changes` [Pg-IT]
- C22: `PgPasswordFlowIT#failures（不一致）` [Pg-IT]
- C23: `PgPasswordFlowIT#failures（短い）` [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01（H2）と C21（PostgreSQL）は内部DB だけが違う同じ組。C02 と C22、C03 と C23 も同じ関係（Pg 側は「前のパスワードでログインできる」で変わらないことを見る）。Pg-IT は決まりで要る組のため「まとめる候補」にとどめる。 段4の理由: 内部DB を PostgreSQL にした経路の決まりで要るテスト（Pg-IT）で、内部DB の種類が違うため1つの文脈にできず、1クラスにしても起動は減らない。
- まとめた: C16（管理者）は C01 の利用者の種類を変えただけの同じ形のテストだった（OU は 204 だけ）。段4で1つの表（`MePasswordApiIT#changes`、`@ValueSource` の member・admin の2行）にした。管理者の行も、204 で本文と Set-Cookie が無いこと、新しいパスワードでだけログインできることを確かめる（C16 に OU-1.1・OU-2.1 の ◯ を付け、OU-1.7 から外した）。
- 残した（まとめない）: C03〜C09 の境目は「PasswordChangeValidation」の表の C01〜C06 と「PasswordPolicy」の表と同じ境目を API の口から確かめる（API の側は 400 の形・ハッシュと監査が変わらないこと・実際のログインが固有）。値の型のテストで境目は十分なため、API の側は誤りと合格の代表の1件ずつに絞れる（まとめる候補）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C19・C20 は「GET /api/me/preferences」と「PUT /api/me/preferences（4項目）」の表の C01・C02 と同じテストのメソッドの中の別の口（認証の失敗の場合で決まりで要るため、まとめる候補にもしない）。
- 秘密の漏れは「自分の設定の API の秘密の漏れ」の表の `UserSecretLeakIT.PasswordAndPreferences`（段4でもとの `MeSecretLeakIT` をまとめた）が、この API を含む一連の流れで確かめる。

### GET /api/me/preferences（プリファレンスの読み取りの API）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ トークンなし | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 改ざんしたトークン |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 一般の利用者 |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-1.4 | └ 管理者 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 利用者の行を消した後の有効なトークン |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[保存の状態]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 作ったまま |  |  | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ V7 の前の形の行（氏名はメールアドレス、ほかは既定） |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 表示のタイムゾーンを保存した後 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[内部DB]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ H2 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ PostgreSQL |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 401 AUTHENTICATION_REQUIRED | ◯ | ◯ |  |  |  | ◯ |  |  | ◯ |
| OU | OU-1.2 | └ 200 で5つの項目だけ（メールと管理の印なし）、保存した値・theme system・タイムゾーン null |  |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 200 で初期値（氏名はメールアドレス・ja・system・md・タイムゾーン null） |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 200 |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ タイムゾーンの項目がいつもあり、保存後はその名前を返す |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 利用者の行が変わらない | ◯ | ◯ |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `MePreferencesApiIT#unauthenticated（読み取り・トークンなし）` [IT]
- C02: `MePreferencesApiIT#unauthenticated（読み取り・改ざん）` [IT]
- C03: `MePreferencesApiIT#memberReadsPreferences` [IT]
- C04: `MePreferencesApiIT#userFromBeforeV7` [IT]
- C05: `MePreferencesApiIT#adminCanUseIt（読み取り）` [IT]
- C06: `MePreferencesApiIT#deletedUserIs401（読み取り）` [IT]
- C07: `MePreferencesApiIT.DisplayTimeZone#getCarriesTheFifthItem` [IT] — 保存の前と後を1つの流れで見る
- C08: `PgPreferencesFlowIT#readsAndSaves（読み取り）` [Pg-IT]
- C09: `PgPreferencesFlowIT#failures（トークンなし）` [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03（H2）と C08（PostgreSQL）、C01 と C09 は内部DB だけが違う（Pg-IT は決まりで要るため、まとめる候補）。C09 は行が変わらないことを見ていない。 段4の理由: 内部DB を PostgreSQL にした経路の決まりで要るテスト（Pg-IT）で、内部DB の種類が違うため1つの文脈にできず、1クラスにしても起動は減らない。
- 残した（まとめない）: C03 と C07 の前半（作ったままでタイムゾーンの項目がある）は重なる。C03 は containsOnlyKeys でタイムゾーンの項目も見るため、C07 の前半は C03 に含まれる（まとめる候補）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 認証の失敗の場合（C01・C02・C06・C09）は決まりで要るテスト。

### PUT /api/me/preferences（4項目の保存の API）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ トークンなし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 改ざんしたトークン |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 一般の利用者 |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ |
| IN | IN-1.4 | └ 管理者 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 利用者の行を消した後の有効なトークン |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 停止された利用者の（停止の前に出た）トークン |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[4項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい（氏名の前後に空白） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 正しい | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.3 | └ 書式文字の氏名・大文字の言語・先頭だけ大文字のテーマ・未知の文字の大きさ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 氏名が 254 コードポイント（サロゲートペア） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 氏名が 255 コードポイント |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 氏名が空 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 言語が未知 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ JSON でない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 他の利用者の id とメールアドレスを含む |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ suspended と admin を true |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.4 | └ suspended を false |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4 | **[内部DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ H2 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-4.2 | └ PostgreSQL |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 401 AUTHENTICATION_REQUIRED | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-1.2 | └ 200 で除いた値とタイムゾーン null（5つの項目だけ） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED で4つの誤りを項目の順に、入力の値を返さない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 200 |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-1.5 | └ 400 で displayName の TOO_LONG だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400 MALFORMED_REQUEST で fieldErrors なし |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ 応答に suspended を含まない |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 400 VALIDATION_FAILED |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 利用者の行が変わらない | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 後の GET・ログイン・トークンの更新の応答の user が保存した値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 呼んだ本人の行だけが変わり、他の利用者の行は同じ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ 監査の行が増えない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 停止と管理の印が変わらず、次の要求も通る |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.6 | └ 停止のままで、次の GET も 401 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.7 | └ 後の GET・ログインの応答の user が保存した値 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.8 | └ 言語が元の値のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `MePreferencesApiIT#unauthenticated（保存・トークンなし）` [IT]
- C02: `MePreferencesApiIT#unauthenticated（保存・改ざん）` [IT]
- C03: `MePreferencesApiIT#memberSavesPreferences` [IT]
- C04: `MePreferencesApiIT#everyErrorIsReported` [IT]
- C05: `MePreferencesApiIT#nameLengthBoundary（254）` [IT]
- C06: `MePreferencesApiIT#nameLengthBoundary（255）` [IT]
- C07: `MePreferencesApiIT#extraFieldsAreIgnored（another user's id and email）` [IT]
- C08: `MePreferencesApiIT#savingIsNotAudited（four items, saved and rejected）` [IT] — 成功と失敗の2回の後に数える
- C09: `MePreferencesApiIT#malformedBody` [IT]
- C10: `MePreferencesApiIT#adminCanUseIt（保存）` [IT]
- C11: `MePreferencesApiIT#deletedUserIs401（保存）` [IT]
- C12: `MePreferencesApiIT#extraFieldsAreIgnored（suspended and admin）` [IT]
- C13: `MePreferencesApiIT#suspendedUserCannotResumeThroughPreferences` [IT]
- C14: `PgPreferencesFlowIT#readsAndSaves（保存）` [Pg-IT]
- C15: `PgPreferencesFlowIT#failures（不正な言語）` [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03（H2）と C14（PostgreSQL）は内部DB だけが違い、C14 はトークンの更新を見ない。Pg-IT は決まりで要るため「まとめる候補」。 段4の理由: 内部DB を PostgreSQL にした経路の決まりで要るテスト（Pg-IT）で、内部DB の種類が違うため1つの文脈にできず、1クラスにしても起動は減らない。
- まとめた: C07（他の利用者の id とメール）と C12（停止と管理の印）は、本文の余分な項目を無視する同じ決まりを別の項目で確かめていた。「PUT /api/me/preferences（表示のタイムゾーン）」の表の C19 も、両方の項目を1つの本文で確かめる。段4で、3つを1つの表（`MePreferencesApiIT#extraFieldsAreIgnored`、`@MethodSource` の3行）にした。3つの行のすべてで、200・応答に停止の項目が無いこと・本人の氏名とタイムゾーン（送らないときは null のまま）だけが変わること・停止と管理の印が false のままであること・他の利用者の行が同じこと・次の GET も 200 であることを確かめる（C07 に OU-1.7・OU-2.5、C12 に OU-2.3 の ◯ を付けた）。停止中の利用者が停止を解こうとする C13（認証の失敗の場合で、401 になる）は形が違うため、表に入れずに残した。
- 残した（まとめない）: C04（4つの誤り）は「PUT /api/me/preferences（表示のタイムゾーン）」の表の C09（5つの誤り）とほぼ同じで、C09 は4つの誤りに5つ目を足した形（氏名の理由は REQUIRED と INVALID_CHARACTER で違う）。C04 は値を返さないことと行が変わらないことも見る（まとめる候補）。 段4の理由: 入力（4つと5つの誤り、氏名の理由）と確かめ（C04 は値を返さないことと行が変わらないこと）が違い、どちらも他方に含まれない。データだけが違う同じ形のテストではない。
- まとめた: C08 と「表示のタイムゾーン」の表の C24 は、保存が監査に残らないことを別の入力で確かめる同じ形のテストだった。段4で1つの表（`MePreferencesApiIT#savingIsNotAudited`、`@MethodSource` の2行）にした。
- 重複候補（表の外）: C05・C06 の氏名の長さの境目は「DisplayName」の表の C06〜C09 と同じ（API の側は 400 の形が固有）。

### PUT /api/me/preferences（表示のタイムゾーンの項目）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一般の利用者 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-1.2 | └ トークンなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 利用者の行を消した後の有効なトークン |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 停止中、その後に再開 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[タイムゾーンの項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 項目なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ null | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.4 | └ 空の文字列 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ +hh:mm |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.6 | └ 未知の名前 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 数 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 真偽値 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ オブジェクト |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 配列 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 小文字 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 前に空白 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 後に空白 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ Z |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ UTC+n |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.16 | └ -hh:mm |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.17 | └ UTC |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.18 | └ 項目が本文に2回現れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.19 | └ 10 万文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[ほかの4項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正しい | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 4つとも不正 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | 本文に他の利用者・メール・管理の印・停止を含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5 | 保存の後にログインする |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 で応答にその名前、列に保存 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 200 で応答に前の名前、列はそのまま、ほかの4項目は変わる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 200 で応答は null、列は null、後の GET も null | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400 VALIDATION_FAILED で displayTimeZone の誤りだけ、値を返さない |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 で5つの誤りを項目の順に、タイムゾーンが最後 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ 後の値が保存される |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 400 で値を返さず、列は null のまま（413 にはならない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.10 | └ 401 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.11 | └ 401 か 403 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.12 | └ ログインの応答にタイムゾーンを含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 利用者の行が変わらない |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 監査の行が増えない |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ 本人の列だけが変わり、他の利用者の行は同じ、管理の印と停止は false |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 利用者の行の数が増えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ 再開の直後の保存は 200 で保存される |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.6 | └ 応答に停止の項目が無く、次の GET も 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `MePreferencesApiIT.DisplayTimeZone#threeStates` [IT] — 名前を書く・項目なしで保つ・null で消すの一連の流れを1列にまとめた
- C02: `MePreferencesApiIT.DisplayTimeZone#invalidValuesAreRejected（空）` [IT]
- C03: `MePreferencesApiIT.DisplayTimeZone#invalidValuesAreRejected（+hh:mm）` [IT]
- C04: `MePreferencesApiIT.DisplayTimeZone#invalidValuesAreRejected（未知の名前）` [IT]
- C05: `MePreferencesApiIT.DisplayTimeZone#invalidValuesAreRejected（数）` [IT]
- C06: `MePreferencesApiIT.DisplayTimeZone#invalidValuesAreRejected（真偽値）` [IT]
- C07: `MePreferencesApiIT.DisplayTimeZone#invalidValuesAreRejected（オブジェクト）` [IT]
- C08: `MePreferencesApiIT.DisplayTimeZone#invalidValuesAreRejected（配列）` [IT]
- C09: `MePreferencesApiIT.DisplayTimeZone#errorsAreInOrder` [IT]
- C10: `MePreferencesApiIT.DisplayTimeZone#exactMatchOnly（小文字）` [IT]
- C11: `MePreferencesApiIT.DisplayTimeZone#exactMatchOnly（前に空白）` [IT]
- C12: `MePreferencesApiIT.DisplayTimeZone#exactMatchOnly（後に空白）` [IT]
- C13: `MePreferencesApiIT.DisplayTimeZone#exactMatchOnly（Z）` [IT]
- C14: `MePreferencesApiIT.DisplayTimeZone#exactMatchOnly（UTC+n）` [IT]
- C15: `MePreferencesApiIT.DisplayTimeZone#exactMatchOnly（-hh:mm）` [IT]
- C16: `MePreferencesApiIT.DisplayTimeZone#exactMatchOnly（UTC）` [IT]
- C17: `MePreferencesApiIT.DisplayTimeZone#duplicateKeyLaterWins` [IT]
- C18: `MePreferencesApiIT.DisplayTimeZone#veryLongValueIsRejected` [IT]
- C19: `MePreferencesApiIT#extraFieldsAreIgnored（another user's id and email, admin and suspended with the display time zone）` [IT]
- C20: `MePreferencesApiIT.DisplayTimeZone#unauthenticated` [IT]
- C21: `MePreferencesApiIT.DisplayTimeZone#deletedUserIs401` [IT]
- C22: `MePreferencesApiIT.DisplayTimeZone#suspendedUserIsRejected` [IT] — 停止中の拒否と再開の後の保存を1つの流れで見る
- C23: `MePreferencesApiIT.DisplayTimeZone#loginResponseHasNoZone` [IT]
- C24: `MePreferencesApiIT#savingIsNotAudited（with the display time zone as a name, an offset and null）` [IT] — 正しい名前・不正な値・null の3回の後に数える

#### 3. 変換メモ・抜け漏れ/要確認事項
- invalidValuesAreRejected の監査の行の数は7つの値の後にまとめて1回確かめる（C02〜C08 の OU-2.2 は共通の1回の確かめ）。
- 残した（まとめない）: C10〜C15 は「TimeZoneName」の表の C07〜C21 と同じ値の拒否を API の口から確かめる（API の側は 400 の状態コードだけを見る）。値の型のテストで十分なため、API の側は代表の1件に絞れる（まとめる候補）。C03（+hh:mm）と C09 は同じ値の誤りを違う形で見る。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C20（トークンなし）・C21（行を消した）は「PUT /api/me/preferences（4項目）」の表の C01・C11 と、タイムゾーンの項目の有無だけが違う同じ確かめ（認証の失敗の場合で決まりで要るため、まとめる候補）。C21 は利用者の行が増えないことを見る点が固有。 段4の理由: 認証の失敗の場合で決まりで要る。もとのメソッドは GET・パスワードの口も同じ流れで確かめ（C01・C11 の側）、C21 は利用者の行が増えないことも見るため、形が違い1つの表にできない。
- まとめた: C24 は「PUT /api/me/preferences（4項目）」の表の C08 と同じ決まりで、段4で1つの表（`MePreferencesApiIT#savingIsNotAudited`）の行にした。C02〜C08 の OU-2.2 との重なりは残した（まとめない）: 同じテストの中で拒否の確かめと続けて数える形で、片方を外すと確かめる中身が減る。
- 重複候補（表の外）: C01 の3つの状態は「UserRepository.savePreferences」の表の C04〜C06、「UserPreferencesService」の表の C04〜C06 と同じ決まりを、層を変えて3回確かめる（Unit・IT のリポジトリ・API）。API の側は JSON の「項目なし」と「null」の見分けが固有。

### MeRequestContextResolver（要求の文脈の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証の状態]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 認証済みで、名前が数字 | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 認証なし |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 認証済みの印の無いトークン |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 匿名の認証 |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 名前が数字でない |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 送信元・513 文字の User-Agent・トレース ID あり |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ User-Agent とトレース ID なし |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | 起動のときに AUTHENTICATION_REQUIRED を登録していない |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[利用者の id]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前の数字を id として返す | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ authenticationRequired の状態コードは 401 | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ BusinessException（AUTHENTICATION_REQUIRED） |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[送り手の情報]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 送信元・512 文字に切った User-Agent・トレース ID |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ User-Agent とトレース ID が null |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[起動]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ IllegalStateException で AUTHENTICATION_REQUIRED を示す |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `MeRequestContextResolverTest#readsUserId` [Unit]
- C02: `MeRequestContextResolverTest#missingAuthentication（認証なし）` [Unit]
- C03: `MeRequestContextResolverTest#missingAuthentication（認証済みの印なし）` [Unit]
- C04: `MeRequestContextResolverTest#anonymous` [Unit]
- C05: `MeRequestContextResolverTest#nonNumericName` [Unit]
- C06: `MeRequestContextResolverTest#origin` [Unit]
- C07: `MeRequestContextResolverTest#originWithoutOptionalValues` [Unit]
- C08: `MeRequestContextResolverTest#startupFailsWithoutTheProblemType` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06・C07 の User-Agent の切り詰めと空の値は「RequestOrigin」の表の C01・C03 と同じ決まり（切るのは RequestOrigin）。ここでは要求から値を写す配線が固有（まとめる候補: 切り詰めの長さは RequestOrigin の側だけで足りる）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 認証の失敗の場合（C02〜C05）は決まりで要るテスト。API の層では「GET /api/me/preferences」などの表の 401 が対応する。

### PreferencesRequest・PreferencesResponse（プリファレンスの要求・応答の変換）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求の JSON の displayTimeZone]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 項目なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ null |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 正しい名前の文字列 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 空の文字列 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 前後に空白のある文字列 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 整数 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 真偽値 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ オブジェクト |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.9 | └ 配列 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.10 | └ 小数 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[文字列にする]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 氏名とタイムゾーンに目印を持つ要求の toString |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 空の要求の toString |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ タイムゾーンが未設定 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ タイムゾーンが設定済み（氏名に目印） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[入力の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Keep | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Clear |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Text（送ったままの値） |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ NotText（値の種類だけ） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2 | **[文字列の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 氏名とタイムゾーンの値を出さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 項目なし（absent）と示す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ JSON に displayTimeZone: null がある |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ JSON に設定した名前があり、toString は氏名を出さずタイムゾーンを出す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PreferencesRequestTest#absentIsKeep` [Unit]
- C02: `PreferencesRequestTest#nullIsClear` [Unit]
- C03: `PreferencesRequestTest#stringIsText（正しい名前）` [Unit]
- C04: `PreferencesRequestTest#stringIsText（空）` [Unit]
- C05: `PreferencesRequestTest#stringIsText（前後に空白）` [Unit]
- C06: `PreferencesRequestTest#otherTypesAreNotText（整数）` [Unit]
- C07: `PreferencesRequestTest#otherTypesAreNotText（真偽値）` [Unit]
- C08: `PreferencesRequestTest#otherTypesAreNotText（オブジェクト）` [Unit]
- C09: `PreferencesRequestTest#otherTypesAreNotText（配列）` [Unit]
- C10: `PreferencesRequestTest#otherTypesAreNotText（小数）` [Unit]
- C11: `PreferencesRequestTest#toStringHidesValues（目印）` [Unit]
- C12: `PreferencesRequestTest#toStringHidesValues（空）` [Unit]
- C13: `PreferencesRequestTest#responseCarriesTheFifthItem（未設定）` [Unit]
- C14: `PreferencesRequestTest#responseCarriesTheFifthItem（設定済み）` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ IN・OU の組は無い。C06〜C09 は「PUT /api/me/preferences（表示のタイムゾーン）」の表の C05〜C08（数・真偽値・オブジェクト・配列が 400）と、変換と API の層で対になる（層の価値あり）。C10（小数）は API の層に無い。
- 残した（まとめない）: C13 は「GET /api/me/preferences」の表の C03（応答に null のタイムゾーン）と同じ結果を、変換の単体で確かめる（まとめる候補）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### 自分の設定の API（/api/me/）の秘密の漏れ

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作の並び]** |  |  |  |  |
| IN | IN-1.1 | └ パスワードの変更（確認の違い・今が違う・成功）、プリファレンスの保存（成功・氏名にメールアドレスで言語が不正）、読み取り | ◯ |  |  |  |
| IN | IN-1.2 | └ タイムゾーンの保存（目印の不正な名前・数・正しい名前、氏名に目印）と読み取り |  | ◯ |  |  |
| IN | IN-1.3 | └ タイムゾーンの保存（目印の不正な名前・正しい名前、氏名に目印） |  |  | ◯ |  |
| IN | IN-1.4 | └ 別の接続が利用者の行を持つ間のプリファレンスの保存（排他の上限切れ） |  |  |  | ◯ |
| IN | IN-2 | **[ログ]** |  |  |  |  |
| IN | IN-2.1 | └ cherry.mastersmith を TRACE | ◯ | ◯ |  | ◯ |
| IN | IN-2.3 | └ 外へ送る設定を有効 |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |
| OU | OU-1.1 | └ 状態コードが期待の並び | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ 本文に秘密・目印・行の値が出ない | ◯ | ◯ |  | ◯ |
| OU | OU-1.3 | └ 500 INTERNAL_ERROR |  |  |  | ◯ |
| OU | OU-2 | **[ログ]** |  |  |  |  |
| OU | OU-2.1 | └ すべての行が JSON | ◯ | ◯ |  |  |
| OU | OU-2.2 | └ パスワード・ハッシュ・トークン・メールアドレスが出ない | ◯ |  |  |  |
| OU | OU-2.3 | └ 目印のタイムゾーン・氏名・数・メールアドレスが出ない |  | ◯ |  |  |
| OU | OU-2.4 | └ 呼び出しの追跡（ENTER）が出る | ◯ | ◯ |  | ◯ |
| OU | OU-2.5 | └ 拒否は ERROR にならない |  | ◯ |  |  |
| OU | OU-2.6 | └ 行の値・保存しようとした氏名・H2 の内部の例外の文・ハッシュの形が出ない |  |  |  | ◯ |
| OU | OU-2.7 | └ 想定外の誤りの ERROR が1件で、クラスの名前だけを持つ |  |  |  | ◯ |
| OU | OU-2.9 | └ 例外の追跡（EXCEPTION）が出る |  |  |  | ◯ |
| OU | OU-3 | **[監査]** |  |  |  |  |
| OU | OU-3.1 | └ パスワードの変更の監査の行が2行で、秘密を含まない | ◯ |  |  |  |
| OU | OU-4 | **[外へ送るもの]** |  |  |  |  |
| OU | OU-4.1 | └ 送ったスパンとログに目印のタイムゾーンと氏名が無い |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `UserSecretLeakIT.PasswordAndPreferences#noSecretLeaks` [IT] — 6つの要求の一連の流れを1列にまとめた
- C02: `UserSecretLeakIT.DisplayTimeZone#rejectedValueDoesNotLeak` [IT] — 4つの要求の一連の流れを1列にまとめた
- C03: `PreferencesTraceExposureIT#notExported` [IT]
- C04: `UserSecretLeakIT.LockTimeout#traceLevel` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01 と C02 は同じ「TRACE で /api/me/ の操作をしてログと応答に値が出ない」決まりを、確かめる値を変えて2つのクラスで確かめていた。段4で、C04（もとの `MePreferencesLockTimeoutLeakIT`）と、作成の重なり（もとの `UserUniqueViolationSecretLeakIT`）・初期管理者（もとの `InitialAdminSecretLeakIT`）とあわせて `UserSecretLeakIT` の組にまとめた。Spring のテストの文脈は1つで、TRACE はクラス全体の設定で有効にする（もとの C04 と作成の重なりは、テストの間だけ TRACE にしていた。確かめる間の水準は同じ）。同じ文脈を使い回すため、C01 の監査の行の数え（2行）は、このテストの始めの番号より後の行に絞った（数える行は同じ）。C03（`PreferencesTraceExposureIT`）は、外へ送る設定を有効にした別の文脈のため、まとめない。
- 消した: C05（もとの `MePreferencesLockTimeoutLeakIT#infoLevel`。既定の INFO で同じ上限切れを起こす）（残す側は C04）。本体にログの水準で分かれる経路は無く、水準で変わるのは追跡の部品（`TraceAspect`）が TRACE のときに呼び出しを包んでログを足すことだけ（同じ例外をそのまま投げ直す）。C04 は INFO で出る行をすべて含む出力に同じ確かめ（OU-1.2・1.3・2.6・2.7）をする。C05 だけが見ていた「追跡の行が出ない」は既定の水準の確かめで、漏れの確かめではない。
- 作成の重なりと初期管理者の漏れは「UserAccountService.createUser」の表の C23 と「InitialAdminInitializer」の表の C25（INFO の回の C22・C24 は消した）。

### GET・PUT /api/me/preferences の文の数と接続の数

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |
| IN | IN-1.1 | └ GET | ◯ |  |
| IN | IN-1.2 | └ PUT（4項目） |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.1 | └ 200 | ◯ | ◯ |
| OU | OU-1.2 | └ 文の数が変更の前の基準（2）以下 | ◯ | ◯ |
| OU | OU-1.3 | └ 内部DB の接続を同時に借りるのは1本 | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `MePreferencesQueryCountIT#getStatements` [IT]
- C02: `MePreferencesQueryCountIT#putStatements` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 は「UserRepository.savePreferences」の表の C10（保存の1文・接続1回）を、認証の入口の文を含む API の要求の全体で確かめる（層の価値あり）。段4の理由: 2つは同じ要求を数えていない。C02 は HTTP の要求の全体（認証の入口の文を含む）の文の数の上限と、同時に借りる接続の数（1本）を数え、C10 はリポジトリの1回の保存の文の数（ちょうど1）と接続を借りた回数（1回）を数える。C10 の表の C11（いない利用者）・C14（先に変えたエンティティを先に送る）は API の側に無い。文の数え方も違い、C02 は Hibernate が出す文だけを数える部品（`SqlStatementCounter`）、C10 は内部DB の接続を包んで JDBC の文をすべて数える部品（`StatementCounter`）を使う。文脈（`RANDOM_PORT` と時計・照合の回数の部品、数える部品の差し込み）も違い、1クラスにしても起動は減らない。
