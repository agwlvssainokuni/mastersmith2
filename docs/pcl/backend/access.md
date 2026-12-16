# 管理の API の入口の制御（access）のテストの PCL

`backend/src/test/java/cherry/mastersmith/access/` の下のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。トークンの検証そのものは auth の側（`docs/pcl/backend/auth.md`）にあり、ここでは管理の道の判定・403 と 401 の応答・拒否の出来事・正規化されていない道の拒否を扱います。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/access/AccessBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AccessDeniedReasonTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AccessProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AdminAccessDeniedEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AdminPathsTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/access/service/AccessDeniedEventPublisherTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessDeniedEventsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessRequestRejectedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessDeniedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthenticationEntryPointTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthorizationManagerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminPathBoundaryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/ApiDefaultAccessIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/ProblemTypeCatalogsTest.java` | [Unit]（段4で作った、機能をまたぐ問題の種類の表。もとの `AccessProblemTypeCatalogTest` と `AccessProblemTypesTest` の2つのテストをまとめた。access の行だけをこの PCL に置く） |
| `backend/src/test/java/cherry/mastersmith/common/error/web/ProblemTypePageIT.java` | [IT]（段4で、もとの `AccessProblemTypesIT` を表 `#featureProblemTypesArePublished` にまとめた。access の行だけをこの PCL に置く） |

## 表の目次

1. AccessProblemTypes・AccessProblemTypeCatalog（入口の制御の問題の種類）（8 列）
2. AccessDeniedReason（拒否の理由への写し）（10 列）
3. AdminAccessDeniedEvent（管理の API のアクセスの拒否の出来事）（6 列）
4. AdminPaths（管理だけの道の判定）（13 列）
5. AccessDeniedEventPublisher（拒否の出来事の発行）（3 列）
6. 管理者の判定（AdminAuthorizationManager・管理の API の 401・403・204）（16 列）
7. AdminAccessDeniedHandler（管理者でない要求の 403 の応答と出来事）（7 列）
8. AdminAuthenticationEntryPoint（管理の API の 401 と拒否の出来事）（11 列）
9. 正規化されていないパスの拒否（AccessRequestRejectedHandler・400 REQUEST_REJECTED）（9 列）
10. /api の既定のアクセス（ApiDefaultAccessIT）（5 列）
11. 構造の決まり（access の境界）（2 列）

## 重複候補の要約

この PCL 全体（11 枚の表・90 列。3巡目 層の重なりで、IT が同じ入力と結果を確かめている単体テストの 14 列（`AdminAuthenticationEntryPointTest` の5件・`AdminAccessDeniedHandlerTest` の3件・`AccessRequestRejectedHandlerTest` の4件・`AccessDeniedEventPublisherTest` の2件）を消した。前は 104 列。調べの報告で消す区分だったもののうち、IT が同じ結果を表明していないメソッド（`AdminAccessDeniedEventTest` の3件を含む）は残し、各表の変換メモに「残した（3巡目 層の重なり）」と理由を書いた。3巡目 伏せ字で、本体の型ごとの toString の上書きを外したため AdminAccessDeniedEvent の表から文字列の形の2列を消し、機能ごとの漏えいのテスト（`AccessSecretLeakIT`）を消して `ApplicationSecretLeakIT`（architecture.md の「アプリ全体の漏えいの防止」）に任せたため、その表（1 列）を外し、移した確かめの1列を AdminAccessDeniedHandler の表に足した。前は 12 枚・106 列。2巡目 段3で構造の決まりの1列を消した）で、変換メモに「重複候補」として挙げた組は 34 件です（3巡目 層の重なりの前の数。消した列を含む組は、各表の変換メモの「消した（3巡目 層の重なり）」を参照）。段3（重複を消す）で、下の 2.〜4. の組と `AdminPathsTest#adminOnlyPaths` の `/api/admin/nothing` の回を消しました（合わせて 8 列を外し、2 列の一部を消しました）。段4（重複をまとめる）で、`AccessDeniedEventsIT` の認証を通らないトークンの4つのテスト（形の壊れた値・別の鍵・alg none・内部DB にいない利用者）を、データ（トークンと理由）だけが違う同じ形のため1つの表（`#badTokenProducesAnEvent`、`@EnumSource` の4つの行）にした。流れるケースの数は変わらない。問題の種類の表は、段4の別の担当が、機能をまたいで同じ形の確かめ（日英の文言・一覧が定義をそのまま返すこと・登録簿に重ならずに集まること）を、ルートのパッケージの `ProblemTypeCatalogsTest`（機能ごとの一覧を引数の組にした表）の access の行にまとめ、説明ページの IT（もとの `AccessProblemTypesIT`）を `ProblemTypePageIT#featureProblemTypesArePublished`（common）の表の行にまとめた（列は消していない）。ほかのまとめる候補は、同じ準備で別の確認事項を見る組・層が違う組・片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）のため、各表の変換メモに「残した（まとめない）」と理由を書きました。目立つものは次のとおりです。

1. 残した: 同じクラスの中の二重の規則（いちばんはっきりした重複）: `AccessBoundaryArchitectureTest#noUserDependency` は `#allowedDependencies` の禁止の一覧（`user..` を含む）と同じ規則。消してよい ArchUnit の規則は全体の `ArchitectureTest` の規則に完全に含まれるものに限るため（同じクラスの中の重なりは当たらない）、残した。2巡目 段3で、依頼者の承認を得て消した（構造の決まりの表の変換メモ）。
2. 消した: `AccessDeniedReasonTest#otherFailuresMap`・`#noReasonForSuspension` と、`#expiredProducesNoReason`・`#suspendedProducesNoReason` の値を渡す段（残す側は `#everyTokenFailureReasonIsCovered`（全理由の引数化）と `#reasonsMatchTheAuditLog`）。例外を渡す段は残した。
3. 消した: `AdminAccessIT#directCallsAreJudgedTheSameWay`（残す側は `#checkApiByRole` の一般の利用者で 403。テストの呼び出しはもともと画面を通さず、入口の制御に Accept で分かれる経路は無い）。
4. 消した: `AccessProblemTypeCatalogTest#offersBothProblemTypes`（残す側は `#sameAsHolder` と `AccessProblemTypesTest#codesAndStatuses`）と `AdminAuthorizationManagerTest#administratorIsGranted`（残す側は `#decisionUsesOnlyThePrincipal`）。
5. 同じ準備で観点だけを分けたテストの群: `AccessRequestRejectedHandlerTest` の6つ、`AdminAccessDeniedHandlerTest` の3つ、`AccessDeniedEventPublisherTest` の3つ（まとめる候補）。 段4でも残した（まとめない）: 同じ準備で別の確認事項を見るテストの群で、1つのメソッドにすると流れるケースの数が減る。
6. 3層で重なる確認: 「出来事の受け手の失敗で応答が変わらない」（`AccessDeniedEventPublisherTest`・ハンドラーと入口の単体テスト・`AccessDeniedEventsIT#aFailingListenerDoesNotChangeTheResponse`）。

## 表

### AccessProblemTypes・AccessProblemTypeCatalog（入口の制御の問題の種類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ AccessProblemTypes.all() の一覧 | ◯ | ◯ | ◯ |   | ◯ |   |   |   |
| IN | IN-1.2 | └ 各種類の slug |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ カタログ（AccessProblemTypeCatalog） |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.4 | └ 説明ページの API（`GET /api/problems/<slug>`） |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2 | **[slug（IT の引数）]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ access-denied |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.2 | └ request-rejected |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[言語]** |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 既定（日本語）と英語 |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1 | **[code と状態コード]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 2種類が決まった順で、ACCESS_DENIED・403 と REQUEST_REJECTED・400 | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 説明ページの応答が 200 で、code と status が定義どおり |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-2 | **[文言]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ すべての種類が日英の title・description・resolution を持つ |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.4 | └ どの文言にも値の差し込みの印（`{`・`%s`・`@`）が無い |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ title・description にパス（/api/）を含めない |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ 説明ページの title が日英の決まった文言で、日本語の description にパスが無く、英語に resolution がある |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-3 | **[slug・カタログ]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ slug が code に従う（access-denied・request-rejected） |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.2 | └ code・slug が共通とほかのすべての機能の種類と重ならず（すべての一覧を集めた登録簿が例外にならない）、登録簿で code と slug（code の小文字とハイフン）で引ける |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.4 | └ カタログが AccessProblemTypes.all() と同じ定義を返す |   |   |   |   |   | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `AccessProblemTypesTest#codesAndStatuses` [Unit]
- C02: `ProblemTypeCatalogsTest#textsInBothLanguages`（access） [Unit]
- C03: `AccessProblemTypesTest#noInternalDetails` [Unit]
- C04: `AccessProblemTypesTest#slugs` [Unit]
- C05: `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（access） [Unit]
- C07: `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（access） [Unit]
- C08: `ProblemTypePageIT#featureProblemTypesArePublished`（access-denied） [IT]
- C09: `ProblemTypePageIT#featureProblemTypesArePublished`（request-rejected） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C06（`AccessProblemTypeCatalogTest#offersBothProblemTypes`）と、それだけが ◯ を持っていた行 OU-3.3（カタログが2種類の code を決まった順で返す）（残す側は C07 と C01）。本体のカタログは `AccessProblemTypes.all()` をそのまま返し、C07 がカタログと all() の同じ定義を、C01 が all() の code の並びを確かめるため、2つで言い切れる。
- 重複候補: C01（Unit）と C08・C09（IT）は code と状態コードが重なる。C03（パスを含めない）と C08・C09 の description の確かめも重なる。IT は説明ページの配線と実際の文言を見るため価値がある。
- 残した（まとめない）: C04 の slug は C08・C09（slug で引ける）からも裏付けられる。まとめる候補。 段4の理由: C04 は access の2つの slug の値を書いて確かめるテストで、段4の後は C05（code の小文字とハイフンで引ける）にも含まれるが、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- まとめた: auth.md の AuthProblemTypes の表と同じ形。機能ごとのカタログは決まりで必要。段4で、機能ごとに同じ形だった C02（日英の文言）・C05（ほかの一覧と重ならない）・C07（一覧が定義をそのまま返す）を、ルートのパッケージの `ProblemTypeCatalogsTest` の3つの表（`@ParameterizedTest`。access・auth・businessdata・group・role・user・useradmin の一覧を引数の組にした）の access の行にまとめた。C02 には、ほかの機能が持っていた「値の差し込みの印が無い」の確かめ（OU-2.4）が加わり、C05 は共通と認証の一覧だけでなく、アプリの起動時と同じすべての一覧を集めた登録簿で確かめる形になった。C08・C09 は、同じ起動の構成で auth の4行を確かめていたクラスとあわせて、`ProblemTypePageIT`（common）の表 `#featureProblemTypesArePublished` の行にまとめた（文脈の起動が3回から1回になった。確かめの中身は変えていない）。流れるケースの数は変わらない。code と状態コードの組（C01）・パスを含めない決まり（C03）・slug の値（C04）は access に固有の確かめとして残した。


### AccessDeniedReason（拒否の理由への写し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ TokenFailureReason の TOKEN_EXPIRED（C01 は例外を渡す形、C09 は値） | ◯ |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ TokenFailureReason の USER_SUSPENDED（C02 は例外を渡す形、C11 は値） |   | ◯ |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.3 | └ TokenFailureReason の TOKEN_MALFORMED |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ TokenFailureReason の TOKEN_INVALID |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.5 | └ TokenFailureReason の USER_NOT_FOUND |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.6 | └ トークンの失敗でない認証の例外 |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.7 | └ 例外なし（null） |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.8 | └ 列挙の値の一覧 |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 空（出来事を出さない） | ◯ | ◯ |   |   | ◯ |   | ◯ |   |   |   |
| OU | OU-1.2 | └ 同じ名前の理由 |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ TOKEN_MISSING |   |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-2 | **[列挙]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ USER_SUSPENDED を持たない |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2.2 | └ 監査が記録する5つの値（NOT_ADMIN・TOKEN_MISSING・TOKEN_MALFORMED・TOKEN_INVALID・USER_NOT_FOUND）が決まった順 |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AccessDeniedReasonTest#expiredProducesNoReason` [Unit] — 例外を渡す形だけ（値を渡す段は消した）
- C02: `AccessDeniedReasonTest#suspendedProducesNoReason` [Unit] — 例外を渡す形だけ（値を渡す段は消した）
- C07: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（TOKEN_MALFORMED） [Unit]
- C08: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（TOKEN_INVALID） [Unit]
- C09: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（TOKEN_EXPIRED） [Unit]
- C10: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（USER_NOT_FOUND） [Unit]
- C11: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（USER_SUSPENDED） [Unit]
- C12: `AccessDeniedReasonTest#otherExceptionsAreMissingToken` [Unit]
- C13: `AccessDeniedReasonTest#noExceptionIsMissingToken` [Unit]
- C14: `AccessDeniedReasonTest#reasonsMatchTheAuditLog` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04〜C06（`AccessDeniedReasonTest#otherFailuresMap`）と、C01・C02 の値を渡す段（`of(TokenFailureReason)`）（残す側は C07〜C11）。C07〜C11 は全理由の引数化で、同じ写しの分岐（switch の各 case）を通り、名前が同じ理由になること・期限切れと停止は空になることを確かめる。C01・C02 は例外を渡す形（`of(TokenAuthenticationException)`）の段を残した。
- 消した: C03（`AccessDeniedReasonTest#noReasonForSuspension`）（残す側は C14）。C14 が列挙の値を5つの決まった並びで確かめ、USER_SUSPENDED を持たないことも含むため、C14 に OU-2.1 の ◯ を付けた。


### AdminAccessDeniedEvent（管理の API のアクセスの拒否の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ すべての項目（メールアドレス・User-Agent・追跡の ID あり） | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ メールアドレス・User-Agent・追跡の ID なし |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ User-Agent とパスが 600 文字 |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ パスに問い合わせの部分（?…）がある |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ パスが null（normalizeRequestPath） |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ 記録の項目の名前（型の定義） |   |   |   |   |   | ◯ |
| OU | OU-1 | **[項目]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ 種類 ACCESS_DENIED・結果 FAILURE・時刻・理由・メールアドレス・送り元・User-Agent・パス・追跡の ID がそろう | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ メールアドレス・User-Agent・追跡の ID が null で、理由は入る |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ User-Agent とパスが 512 文字に切り詰められ、パスは元の先頭と一致 |   |   | ◯ |   |   |   |
| OU | OU-1.4 | └ 問い合わせの部分が除かれる |   |   |   | ◯ |   |   |
| OU | OU-1.5 | └ null のまま |   |   |   |   | ◯ |   |
| OU | OU-1.6 | └ トークン・パスワード・秘密・Authorization・ハッシュの名前の項目が無い |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AdminAccessDeniedEventTest#everyFieldIsPresent` [Unit]
- C02: `AdminAccessDeniedEventTest#optionalFieldsMayBeMissing` [Unit]
- C03: `AdminAccessDeniedEventTest#longValuesAreCut` [Unit]
- C04: `AdminAccessDeniedEventTest#queryIsRemoved`（問い合わせあり） [Unit]
- C05: `AdminAccessDeniedEventTest#queryIsRemoved`（null） [Unit]
- C06: `AdminAccessDeniedEventTest#noSecretFields` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（3巡目 伏せ字）: C07・C08（`AdminAccessDeniedEventTest#textFormHidesTheEmail`。文字列の形でメールアドレスが伏せ字（`enteredEmail=***`）になり、無いときは null と出る）。本体の型ごとの toString の上書きを外したため、文字列の形の表明（OU-2.1・2.2）を消した。追跡のログに値が出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT`（architecture.md の「アプリ全体の漏えいの防止」）が受け持つ。
- 重複候補: C03 の User-Agent の切り詰めは `ClientInfoTest#truncatesUserAgent`（auth の表）と同じ長さの決まり。出来事の側でも切ることを見るため、別の層の確認として残す。
- 出来事が監査の行になることは AccessDeniedEventsIT（別の表）で確かめる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01（`#everyFieldIsPresent`）・C02（`#optionalFieldsMayBeMissing`）・C04・C05（`#queryIsRemoved`）は消さなかった。同じことを確かめる側に挙がった `AuditAccessDeniedIT` は、拒否の監査の行の種類・結果・理由・メールアドレス・時刻・道（`#deniedMemberIsRecorded`）と、道から問い合わせの部分を除くこと（`#requestPathIsNormalizedWithoutItsQuery`）を表明するが、C01 の User-Agent を写すこと、C02 の User-Agent と追跡の ID が無い場合（null のまま）、C05 の道が null の場合（`normalizeRequestPath(null)`）を表明する IT は無い（単体テストだけの結果）。C04 は C05 と同じメソッドのため、メソッドごと残した。


### AdminPaths（管理だけの道の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[isAdminOnly のパス]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `/api/admin/` に任意の文字列が続く（ランダム） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ `/api/` に英字＋x が続く（ランダム） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ `/api/admin` |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ `/api/admin/` |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ `/api/admin/check` |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ 大文字の違い（`/API/admin/…`・`/api/Admin/…`） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ 長い名前（`/api/administrators`・`/api/adminx`） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.9 | └ ほかの領域（`/api/auth/login`・`/actuator/health`・`/`） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.10 | └ null |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2 | **[relativePath]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 文脈のパスが先頭にある |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ 文脈のパスが空・null・一致しない |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ 要求の URI が null |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[adminPatterns]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 規則に渡す形 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[判定]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 管理だけ | ◯ |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 管理だけでない |   | ◯ |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-2 | **[relativePath の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 文脈のパスを除く |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ そのまま返す |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.3 | └ null |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[adminPatterns の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ `/api/admin` と `/api/admin/**` の2つで、内部の定数の写し |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AdminPathsTest#anythingUnderAdminIsAdminOnly` [Prop]
- C02: `AdminPathsTest#otherPrefixesAreNotAdminOnly` [Prop]
- C03: `AdminPathsTest#adminOnlyPaths`（`/api/admin`） [Unit]
- C04: `AdminPathsTest#adminOnlyPaths`（`/api/admin/`） [Unit]
- C05: `AdminPathsTest#adminOnlyPaths`（`/api/admin/check`） [Unit]
- C07: `AdminPathsTest#notAdminOnlyPaths`（大文字の違い2つ） [Unit]
- C08: `AdminPathsTest#notAdminOnlyPaths`（長い名前2つ） [Unit]
- C09: `AdminPathsTest#notAdminOnlyPaths`（ほかの領域3つ） [Unit]
- C10: `AdminPathsTest#nullIsNotAdminOnly` [Unit]
- C11: `AdminPathsTest#relativePathRemovesContextPath`（先頭にある） [Unit]
- C12: `AdminPathsTest#relativePathRemovesContextPath`（空・null・一致しない） [Unit]
- C13: `AdminPathsTest#relativePathRemovesContextPath`（URI が null） [Unit]
- C14: `AdminPathsTest#patterns` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C06（`AdminPathsTest#adminOnlyPaths` の `/api/admin/nothing` の回）と、それだけが ◯ を持っていた行 IN-1.6（残す側は C05 と C01（Prop））。C05（`/api/admin/check`）と同じ形（`/api/admin/` に名前が続く）で、本体の判定の同じ分岐を通る。C04・C05 は代表例として残した。
- 重複候補: C08 の `/api/adminx` は C02（Prop。英字＋x）と形が近いが、C02 は `/api/` の直下に admin で始まらない文字も含む。C02 は admin で始まる場合を必ずは作らないため、C08 は残す価値がある。
- C07・C08・C09 は引数ごとに列を分けず、同じ観点の値をまとめた。
- 実際の道の振り分けは AdminPathBoundaryIT（別の表）で確かめる。


### AccessDeniedEventPublisher（拒否の出来事の発行）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[受け手]** |   |   |   |
| IN | IN-1.1 | └ 成功する |   |   | ◯ |
| IN | IN-1.2 | └ 例外を投げる | ◯ | ◯ |   |
| OU | OU-2 | **[ログ]** |   |   |   |
| OU | OU-2.1 | └ WARN を1件、例外の型の名前だけ | ◯ |   |   |
| OU | OU-2.2 | └ WARN に例外のメッセージもスタックトレースも出ない |   | ◯ |   |
| OU | OU-2.3 | └ 何も出さない |   |   | ◯ |

#### 2. 列とテストの対応表
- C03: `AccessDeniedEventPublisherTest#listenerFailureIsWarnedOnce` [Unit]
- C04: `AccessDeniedEventPublisherTest#warningHidesTheExceptionMessage` [Unit]
- C05: `AccessDeniedEventPublisherTest#successWritesNoWarning` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02・C03・C04 は同じ IN（受け手が例外）で OU を分けて確かめる。同じ準備の3つのテストのため、1つにまとめる候補（観点は残す）。C01 と C05 も同じ IN で、まとめる候補。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 残した（まとめない）: C02 と `AdminAccessDeniedHandlerTest#listenerFailureDoesNotChangeTheResponse`・`AdminAuthenticationEntryPointTest#responseIsWrittenEvenWhenAListenerFails`（別の表）は、本物の発行役を通して同じ「例外を伝えない」を確かめる。呼び出し側の応答が変わらないことの確認として価値があり、まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した（3巡目 層の重なり）: C01（`#publishesOnce`）・C02（`#listenerFailureIsNotPropagated`）と、それだけが ◯ を持っていた行 OU-1・OU-1.1・OU-1.2 は、`AccessDeniedEventsIT#deniedMemberProducesAnEvent`・`#missingTokenProducesAnEvent`（出来事がちょうど1件。表「AdminAccessDeniedHandler」の C08、表「AdminAuthenticationEntryPoint」の C08）と `#aFailingListenerDoesNotChangeTheResponse`（受け手が例外を投げても、呼び出し元の 403・401 の応答が変わらない。同じく C09・C16）に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C05（`#successWritesNoWarning`。成功のときに警告を出さない）は消さなかった。`AccessDeniedEventsIT` は発行役のログを見ず、警告が出ないことを表明する IT が無いため。

### 管理者の判定（AdminAuthorizationManager・管理の API の 401・403・204）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AdminAuthorizationManager） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（管理の API を呼ぶ） |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[認証]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 管理者（検証済みの利用者） |   |   |   |   |   | ◯ |   |   | ◯ |   | ◯ |   | ◯ |   |   | ◯ |
| IN | IN-2.2 | └ 管理者の印の無い利用者 | ◯ |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2.3 | └ 認証なし |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 匿名の認証 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 検証済みの利用者でない主体（管理者らしい役割の名前を持つ） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 認証済みでない認証 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ ログインしていない（トークンなし） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.8 | └ 管理者でトークンを受けた後に、DB で管理者の印を外した |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3 | **[道]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 確認の API（`/api/admin/check`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ | ◯ |   |   |   |
| IN | IN-3.2 | └ 存在しない管理の API（`/api/admin/nothing`） |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-3.3 | └ 管理の根（`/api/admin`） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.4 | └ 管理の根（`/api/admin/`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.5 | └ 大文字の道（`/API/admin/check`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[判定（単体）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 許可 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 拒否 | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 主体だけで判定し、権限の一覧（authorities）を使わない |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 204・本文なし |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ | ◯ |   |   |   |
| OU | OU-2.2 | └ 403 ACCESS_DENIED |   |   |   |   |   |   |   | ◯ |   | ◯ |   | ◯ |   | ◯ | ◯ |   |
| OU | OU-2.3 | └ 401 AUTHENTICATION_REQUIRED |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 404 NOT_FOUND |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.5 | └ 画面の配信（200・text/html）で、管理の API に届かない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[問い合わせ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 利用者の読み取り1回だけ（入口の制御で問い合わせが増えない） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C02: `AdminAuthorizationManagerTest#nonAdministratorIsDenied` [Unit]
- C03: `AdminAuthorizationManagerTest#noAuthenticationIsDenied` [Unit]
- C04: `AdminAuthorizationManagerTest#anonymousIsDenied` [Unit]
- C05: `AdminAuthorizationManagerTest#otherPrincipalIsDenied` [Unit]
- C06: `AdminAuthorizationManagerTest#notAuthenticatedIsDenied` [Unit]
- C07: `AdminAuthorizationManagerTest#decisionUsesOnlyThePrincipal` [Unit]
- C08: `AdminAccessIT#checkApiByRole`（ログインなし） [IT]
- C09: `AdminAccessIT#checkApiByRole`（一般の利用者） [IT]
- C10: `AdminAccessIT#checkApiByRole`（管理者） [IT]
- C12: `AdminAccessIT#missingAdminApiHidesItsExistence`（一般の利用者） [IT]
- C13: `AdminAccessIT#missingAdminApiHidesItsExistence`（管理者） [IT]
- C14: `AdminAccessIT#theFlagIsReadFromTheDatabaseOnEveryRequest` [IT] — 外す前の 204 と外した後の 403 を1列にした
- C15: `AdminAccessIT#theCheckApiAddsNoDatabaseQuery` [IT]
- C16: `AdminPathBoundaryIT#theAdminRootIsAdminOnly`（`/api/admin`） [IT]
- C17: `AdminPathBoundaryIT#theAdminRootIsAdminOnly`（`/api/admin/`） [IT]
- C18: `AdminPathBoundaryIT#upperCasePathIsNotAdminOnly` [IT] — 3つの認証の状態を1列にした（同じ OU）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01（`AdminAuthorizationManagerTest#administratorIsGranted`）（残す側は C07）。同じ IN（管理者の印を持つ検証済みの利用者）で、C07 が同じ許可（OU-1.1）に加えて権限の一覧を使わないことも確かめる。
- 残した（まとめない）: C08・C09・C10（AdminAccessIT#checkApiByRole）は、401・403・200（204）の権限の表で決まりで必要。C10 と C15（同じ管理者で 204）は同じ組で、C15 は問い合わせの数を足す。同じ層のためまとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 権限の表（C08〜C10）は決まりで要るため全部残す。
- 消した: C11（`AdminAccessIT#directCallsAreJudgedTheSameWay`）と、それだけが ◯ を持っていた行 IN-4・IN-4.1（残す側は C09）。テストの呼び出しはもともと画面を通さない直接の要求で、1回目は C09 と同じ要求。2回目は Accept の見出しを足すだけで、本体の入口の制御（認可の判定と 403 の応答）に Accept で分かれる経路は無い。一般の利用者の 403 は C09（決まりの 401・403・200 の表）で残る。
- 重複候補: C02（Unit）と C09（IT）は層が違う同じ組。IT は DB の印を毎回読む配線（C14）まで見るため価値がある。
- 重複候補: C16・C17（管理の根）は `AdminPathsTest#adminOnlyPaths`（Unit の C03・C04）と同じ道の判定で、IT は実際の Spring Security の規則を通す。価値がある。
- 重複候補: C18 の大文字の道は `AdminPathsTest#notAdminOnlyPaths`（Unit の C07）と同じ判定。IT は画面の配信に回ることまで見る。
- 停止中の管理者の 401 は auth.md の SuspendedUserAuthenticationIT#suspendedAdministrator と、AccessDeniedEventsIT#suspendedUserProducesNoEvent（拒否の出来事の表）で確かめる。


### AdminAccessDeniedHandler（管理者でない要求の 403 の応答と出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AdminAccessDeniedHandler） | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.2 | └ H2（管理の API を呼ぶ） |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[認証]** |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 検証済みの一般の利用者 |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 認証の文脈が空 | ◯ |   |   |   |   |   |   |
| IN | IN-3 | **[道]** |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 管理だけの道（`/api/admin/check`） | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 管理だけでない道（テスト用の業務の API） |   | ◯ |   |   |   |   |   |
| IN | IN-4 | **[出来事の受け手]** |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 成功する | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-4.2 | └ 例外を投げる（本物の発行役を通す） |   |   |   |   |   | ◯ |   |
| IN | IN-5 | **[同じ流れで続けて送る要求]** |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ ログインなしの管理の API（401）と、正規化されていない道（`..;`。400） |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 共通の書き手で 403 ACCESS_DENIED を書く |   | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 本文が共通の形（type・code・title・status・traceId）で、type が access-denied の説明ページ、status 403 |   |   |   | ◯ |   |   |   |
| OU | OU-1.3 | └ 本文にメールアドレス・トークン・例外のクラスの名前・パッケージの名前が出ない |   |   |   | ◯ |   |   |   |
| OU | OU-1.4 | └ 応答が変わらず、例外も出ない |   |   |   |   |   | ◯ |   |
| OU | OU-1.5 | └ 403（続けて送った要求は 401・400） |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[出来事]** |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 理由 NOT_ADMIN・ログインした利用者のメールアドレス・道・時刻の出来事を1回発行する |   |   |   |   | ◯ |   |   |
| OU | OU-2.2 | └ メールアドレスが空の出来事 | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ 発行しない |   | ◯ |   |   |   |   |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ WARN を1件、キーは code（ACCESS_DENIED）だけで、メールアドレス・道・Bearer を含まない |   |   | ◯ |   |   |   |   |
| OU | OU-3.2 | └ その間のアプリのログの空でない行が、すべて1行1件の JSON |   |   |   |   |   |   | ◯ |
| OU | OU-3.3 | └ code が ACCESS_DENIED の行があり、どれもトレースID を持つ |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C03: `AdminAccessDeniedHandlerTest#withoutAUserTheEmailIsEmpty` [Unit]
- C04: `AdminAccessDeniedHandlerTest#otherPathPublishesNoEvent` [Unit]
- C05: `AdminAccessDeniedHandlerTest#warningCarriesTheCodeOnly` [Unit]
- C07: `AdminAccessIT#theDeniedBodyHasTheCommonShape` [IT]
- C08: `AccessDeniedEventsIT#deniedMemberProducesAnEvent` [IT]
- C09: `AccessDeniedEventsIT#aFailingListenerDoesNotChangeTheResponse`（403 の部分） [IT]
- C10: `AccessDeniedEventsIT#deniedLogLineCarriesTraceId` [IT]（3巡目 伏せ字で足した。もとの `AccessSecretLeakIT#noSecretsInLog` から移した） — 403・401・400 の3つの要求を続けて送り、最後にログをまとめて確かめるため1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 移した（3巡目 伏せ字）: もとの表「入口の制御でログに秘密が出ないこと（AccessSecretLeakIT）」の C01（`AccessSecretLeakIT#noSecretsInLog`）は、クラスを消したため表ごと外した。その確かめのうち「すべての行が JSON」と「code ACCESS_DENIED の行があり、どれも追跡の ID を持つ」は C10（`AccessDeniedEventsIT#deniedLogLineCarriesTraceId`）へ移した（OU-3.2・3.3）。もとはログの水準を TRACE にして流していたが、C10 は既定の水準で流す。トークン・メールアドレス・パスワード・Bearer・拒否した道（`..;`）がログと応答の本文に出ないことは移していない。主な流れは `ApplicationSecretLeakIT.Authentication#loginFlow`（architecture.md の「アプリ全体の漏えいの防止」の表の C03）が root を TRACE にして受け持ち、拒否した道がログに出ないことは「正規化されていないパスの拒否」の表の `AccessRequestRejectedHandlerTest#warningHidesTheRejectedPath`・`AdminPathBoundaryIT#theRejectionLogSharesTheTraceIdAndHidesThePath` も確かめる。
- 重複候補（3巡目 伏せ字）: C10 の OU-3.3（ACCESS_DENIED の行の追跡の ID）は、C05 の WARN（キーは code だけ）と同じ行を実際の要求で見る。C10 は全行が JSON であることと追跡の ID を足す。層が違うため重複ではない。
- 残した（まとめない）: C01・C02・C05 は同じ IN（一般の利用者・管理だけの道・受け手は成功）で、確かめる OU を分けている。同じ準備のため、1つにまとめる候補（観点は残す）。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 残した（まとめない）: C02（Unit）と C08（IT）は出来事の項目の同じ組。IT は送り元・追跡の ID を実際の要求から取ることを見るため価値がある。Unit 側はまとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C06（Unit）と C09（IT）は「受け手の失敗で応答が変わらない」の同じ組で層が違う。さらに `AccessDeniedEventPublisherTest#listenerFailureIsNotPropagated` とも重なる（3層）。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した（3巡目 層の重なり）: C01（`AdminAccessDeniedHandlerTest#responseIsWrittenByU1`）・C02（`#eventCarriesNotAdminAndTheEmail`）・C06（`#listenerFailureDoesNotChangeTheResponse`）は、C07（`AdminAccessIT#theDeniedBodyHasTheCommonShape`。403 の共通の本文で type が access-denied）・C08（`AccessDeniedEventsIT#deniedMemberProducesAnEvent`。理由 NOT_ADMIN・メールアドレス・道・時刻の出来事を1件）・C09（`AccessDeniedEventsIT#aFailingListenerDoesNotChangeTheResponse`。code ACCESS_DENIED と、受け手が例外を投げても応答が変わらないこと）に含まれる。印の無くなった行は無い（OU-1.1 は C04、OU-1.4 は C09、OU-2.1 は C08 が持つ）。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった `AdminAccessDeniedHandlerTest` のうち、C03（`#withoutAUserTheEmailIsEmpty`。認証の文脈が空のときメールアドレスが空の出来事）・C04（`#otherPathPublishesNoEvent`。管理だけでない道の 403 は出来事を出さない）・C05（`#warningCarriesTheCodeOnly`。WARN の水準と、キーが code だけであること）は消さなかった。どれも同じ入力と結果を表明する IT が無いため（C10 は ACCESS_DENIED の行の追跡の ID を見るが、水準とキーが code だけであることは見ない）。


### AdminAuthenticationEntryPoint（管理の API の 401 と拒否の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AdminAuthenticationEntryPoint） | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（管理の API を呼ぶ） |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[認証の失敗]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ トークンなし（トークンの失敗でない認証の例外） |   |   | ◯ |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2.2 | └ TOKEN_MALFORMED（壊れた値） |   |   |   | ◯ |   |   |   |   |   | ◯ |   |
| IN | IN-2.3 | └ TOKEN_INVALID（書き換え・別の鍵） | ◯ |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ TOKEN_INVALID（alg none） |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.5 | └ USER_NOT_FOUND（正しい署名で DB に無い利用者） |   | ◯ |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.6 | └ TOKEN_EXPIRED |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.7 | └ USER_SUSPENDED（停止中の管理者） |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3 | **[道]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 管理だけの道 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-3.2 | └ 管理だけでない道 |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4 | **[出来事の受け手]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 成功する | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-4.2 | └ 例外を投げる |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[出来事]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 理由・道・時刻・送り元・追跡の ID を持ち、メールアドレスが空の出来事を1回発行する | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 理由 TOKEN_MISSING の出来事 |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 理由 TOKEN_MALFORMED の出来事 |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 理由 TOKEN_INVALID の出来事 | ◯ |   |   |   | ◯ | ◯ |   |   |   |   |   |
| OU | OU-1.5 | └ 理由 USER_NOT_FOUND の出来事 |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.6 | └ 発行しない |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |
| OU | OU-1.8 | └ 出来事の発行が応答の前 |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 401 |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |
| OU | OU-2.4 | └ 401 AUTHENTICATION_REQUIRED |   |   |   |   |   |   |   |   | ◯ |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AdminAuthenticationEntryPointTest#adminPathPublishesEvent` [Unit]
- C07: `AdminAuthenticationEntryPointTest#eventIsPublishedBeforeTheResponse` [Unit]
- C08: `AccessDeniedEventsIT#missingTokenProducesAnEvent` [IT]
- C09: `AccessDeniedEventsIT#badTokenProducesAnEvent（MALFORMED）` [IT]
- C10: `AccessDeniedEventsIT#badTokenProducesAnEvent（OTHER_KEY）` [IT]
- C11: `AccessDeniedEventsIT#badTokenProducesAnEvent（ALG_NONE）` [IT]
- C12: `AccessDeniedEventsIT#badTokenProducesAnEvent（UNKNOWN_USER）` [IT]
- C13: `AccessDeniedEventsIT#expiredTokenProducesNoEvent` [IT]
- C14: `AccessDeniedEventsIT#suspendedUserProducesNoEvent` [IT]
- C15: `AccessDeniedEventsIT#otherAreaProducesNoEvent` [IT] — トークンなしと壊れた値の2つの要求を1列にした
- C16: `AccessDeniedEventsIT#aFailingListenerDoesNotChangeTheResponse`（401 の部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C10（書き換え）と C11（alg none）は同じ OU（TOKEN_INVALID の出来事）で、トークンの作り方だけが違う同じ形のテストだった。段4で、同じ形の C09（形の壊れた値）・C12（内部DB にいない利用者）とあわせて1つの表（`AccessDeniedEventsIT#badTokenProducesAnEvent`、`@EnumSource` の4つの行。行ごとにトークンと出来事の理由を決める）にした。4つの行はどれも管理者を作ってから出来事の受け取りを空にする（もとの C09・C12 は管理者を作らなかったが、作っても出来事は出ない）。認証の失敗の場合の行は全部残した。
- 残した（まとめない）: C08〜C12（IT の理由ごとの出来事）は `AccessDeniedReasonTest`（理由の写しの表）と C01・C04（Unit）と同じ写しを確かめる。IT は実際のフィルターの並びで管理の道の 401 に出来事が付くことを見るため価値があり、Unit の理由ごとの網羅とは役目が違う。まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C02（Unit）と C13（IT）は期限切れで出来事を出さない同じ組。C14 の停止中も同じ OU で、理由の写しの表の C02 と3層で重なる。
- 重複候補: C06（Unit）と C16（IT）は「受け手の失敗で応答が変わらない」の同じ組で層が違う。
- 出来事が監査の行になることは audit の側のテストで確かめる [要確認: audit の IT が ACCESS_DENIED の行の項目を見ているか]。
- 消した（3巡目 層の重なり）: C02〜C06（`AdminAuthenticationEntryPointTest` の5件）と、それだけが ◯ を持っていた行 OU-1.7・OU-2.1・OU-2.2 は、次の IT に含まれる。C02（期限切れで出来事を出さない）は C13（`AccessDeniedEventsIT#expiredTokenProducesNoEvent`）、C03（管理だけでない道で出来事を出さない）は C15（`#otherAreaProducesNoEvent`）、C04（トークンの失敗でない認証の例外は TOKEN_MISSING）は C08（`#missingTokenProducesAnEvent`。トークンなしで理由 TOKEN_MISSING・メールアドレスが空・道）、C05（応答の本文を auth の入口に任せる）と C06（受け手が失敗しても例外を出さずに応答を書く）は C16（`#aFailingListenerDoesNotChangeTheResponse`。受け手が例外を投げても 401 AUTHENTICATION_REQUIRED の共通の本文）と C14 に含まれる。C03 の「送り手の情報も読まない」（OU-1.7。モックの呼び出しが無いこと）は、外から見える結果を持たない内部の呼び出しの確かめのため、IT に移さずに外した。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった `AdminAuthenticationEntryPointTest` のうち、C01（`#adminPathPublishesEvent`。401 の出来事の時刻・送り元・追跡の ID）と C07（`#eventIsPublishedBeforeTheResponse`。出来事の発行が応答の前）は消さなかった。IT（C08〜C12 と、`AuditAccessDeniedIT` の 401 の行）は理由・メールアドレス・道を表明するが、401 の出来事の時刻・送り元・追跡の ID と、発行と応答の順は表明しない（`AuditAccessDeniedIT#missingTokenIsRecorded` は応答の後に行の数を数えるが、順を決まって起こす確かめではない）。


### 正規化されていないパスの拒否（AccessRequestRejectedHandler・400 REQUEST_REJECTED）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C05 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AccessRequestRejectedHandler） | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（実際の要求） |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[道]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ `..;` を含む | ◯ | ◯ | ◯ |   |   |   | ◯ | ◯ |   |
| IN | IN-2.2 | └ `./` を含む |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.3 | └ `//` を含む |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.4 | └ `;` の引数を含む |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.5 | └ 符号化した区切り（`%2F`）。ログインなしと一般の利用者 |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 400 で、本文に code・status・type・title・traceId があり、type が request-rejected の説明ページ |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.3 | └ 400 で、本文に ACCESS_DENIED もパッケージの名前も出ない（コンテナが先に拒む） |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[見出し]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ CSP・X-Content-Type-Options・X-Frame-Options・Referrer-Policy を共通の設定の値で書く |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.3 | └ 実際の応答に Cache-Control: no-store がある |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ WARN を1件、キーは code だけ | ◯ |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.2 | └ 拒否した道と拒否の文を出さず、スタックトレースも出さない |   | ◯ |   |   |   |   |   | ◯ |   |
| OU | OU-3.3 | └ ログの追跡の ID が応答の traceId と同じ |   |   |   |   |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C04: `AccessRequestRejectedHandlerTest#warningCarriesTheCodeOnly` [Unit]
- C05: `AccessRequestRejectedHandlerTest#warningHidesTheRejectedPath` [Unit]
- C07: `AdminPathBoundaryIT#craftedPathsAreRejected`（`..;`） [IT]
- C08: `AdminPathBoundaryIT#craftedPathsAreRejected`（`./`） [IT]
- C09: `AdminPathBoundaryIT#craftedPathsAreRejected`（`//`） [IT]
- C10: `AdminPathBoundaryIT#craftedPathsAreRejected`（`;`） [IT]
- C11: `AdminPathBoundaryIT#theRejectionCarriesTheHeadersOfU1` [IT]
- C12: `AdminPathBoundaryIT#theRejectionLogSharesTheTraceIdAndHidesThePath` [IT]
- C13: `AdminPathBoundaryIT#encodedSeparatorIsRejected` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C06 は同じ IN（`..;` の道）で OU を分けた6つのテスト。同じ準備のため1つにまとめる候補（観点は残す）。C01 と C06 は「書き手を1回呼ぶ」の確認が重なる。 段4の理由: 同じ準備で別の確認事項を見るテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 残した（まとめない）: C02（Unit）と C11（IT）は4つの見出しの同じ組。IT は実際の応答の値と no-store まで見るため価値がある。Unit 側はまとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C04・C05（Unit）と C12（IT）はログの同じ組。IT は追跡の ID が応答と同じことを足す。Unit 側はまとめる候補。拒否の道がログに出ないことは AccessSecretLeakIT（別の表）でも見る（3つ目）（3巡目 伏せ字で `AccessSecretLeakIT` を消し、その表を外した。root を TRACE にした流れは `ApplicationSecretLeakIT.Authentication#loginFlow`（architecture.md）が受け持つ）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C07〜C10 は道の形だけが違い、同じ OU（同じ層の引数化）。形ごとに拒否の仕組みが違いうるため残す。
- 消した（3巡目 層の重なり）: C01（`#responseIsWrittenByU1`）・C02（`#securityHeadersUseTheConfigurationOfU1`）・C03（`#cacheControlIsLeftToU1`）・C06（`#noEventIsPublished`）と、それだけが ◯ を持っていた行 OU-1.1・OU-2.2・OU-4・OU-4.1 は、C07〜C10（`AdminPathBoundaryIT#craftedPathsAreRejected`。400 REQUEST_REJECTED の共通の本文）と C11（`#theRejectionCarriesTheHeadersOfU1`。4つの見出しと、Cache-Control がちょうど no-store の1つ）に含まれる。C03 の「Cache-Control を書かない」は、C11 が Cache-Control の値がちょうど no-store だけであることを見るため含まれる。C06 の「出来事を発行しない」は、本体の `AccessRequestRejectedHandler` が発行役を受け取らない（テストは発行役のモックを渡していなかった）ため、効いていた表明は書き手を1回呼ぶことだけで、C07 に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった `AccessRequestRejectedHandlerTest` のうち、C04（`#warningCarriesTheCodeOnly`）と C05（`#warningHidesTheRejectedPath`）は消さなかった。C12 はキーが code だけであることと拒否した道（`..;`）を出さないことを表明するが、C04 の WARN の水準と、C05 の拒否の文（例外のメッセージ）とスタックトレースを出さないことは表明しないため。


### /api の既定のアクセス（ApiDefaultAccessIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |   |   |   |   |   |
| IN | IN-1.1 | └ 共通の公開の道（`/actuator/health`・説明ページ2つ） | ◯ |   |   |   |   |
| IN | IN-1.2 | └ 認証の公開の道（ログイン・更新・ログアウト）を GET で |   | ◯ |   |   |   |
| IN | IN-1.3 | └ そのほかの `/api/` の道（存在しない・利用者・テスト用・`/api/auth`・`/api`） |   |   | ◯ |   |   |
| IN | IN-1.4 | └ 画面の道（`/`・`/admin`） |   |   |   | ◯ |   |
| IN | IN-1.5 | └ health 以外の Actuator（`/actuator`・`/actuator/env`・`/actuator/metrics`） |   |   |   |   | ◯ |
| IN | IN-2 | **[認証]** |   |   |   |   |   |
| IN | IN-2.1 | └ ログインなし | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |
| OU | OU-1.1 | └ 200 | ◯ |   |   | ◯ |   |
| OU | OU-1.2 | └ 405 METHOD_NOT_ALLOWED（ログインを求めない） |   | ◯ |   |   |   |
| OU | OU-1.3 | └ 401 AUTHENTICATION_REQUIRED |   |   | ◯ |   |   |
| OU | OU-1.4 | └ 404 NOT_FOUND |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `ApiDefaultAccessIT#publicListOfU1`（3つの道） [IT]
- C02: `ApiDefaultAccessIT#publicListOfU2`（3つの道） [IT]
- C03: `ApiDefaultAccessIT#everyOtherApiRequiresLogin`（5つの道） [IT]
- C04: `ApiDefaultAccessIT#theScreenStaysPublic` [IT]
- C05: `ApiDefaultAccessIT#onlyHealthIsExposed`（3つの道） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 引数の道ごとに列を分けず、同じ観点の道をまとめた（README の「引数の組ごとに列を分ける」より、同じ IN・OU の列が並ぶのを避けた）。
- 重複候補: C03 の「ログインなしで 401」は、`AdminAccessIT#checkApiByRole`（管理者の判定の表 C08）と同じ OU で道が違う。`/api/test-fixture/number` は AccessDeniedEventsIT#otherAreaProducesNoEvent（拒否の出来事の表 C15）でも 401 を見る。
- 残した（まとめない）: C01 の説明ページの公開は、`ProblemTypePageIT#featureProblemTypesArePublished`（段4でもとの AuthProblemTypesIT・AccessProblemTypesIT をまとめた問題の種類の表）がログインなしで 200 を受けることからも裏付けられる。まとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C04 の画面の公開は `AdminPathBoundaryIT#upperCasePathIsNotAdminOnly`（画面の配信で 200）と重なる。


### 構造の決まり（access の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[規則]** |   |   |
| IN | IN-1.1 | └ access から、許した4つ（auth.domain・auth.web・common・config）以外の機能への依存 | ◯ |   |
| IN | IN-1.2 | └ audit・useradmin 以外から access への依存 |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |
| OU | OU-1.1 | └ 無い（違反なし） | ◯ | ◯ |
| OU | OU-1.2 | └ 規則が依存を見分けている（実際に使う依存が見つかる） | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AccessBoundaryArchitectureTest#allowedDependencies` [Arch]
- C02: `AccessBoundaryArchitectureTest#onlyAuditAndUserAdminDependOnAccess` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3、依頼者の承認による）: C03（`AccessBoundaryArchitectureTest#noUserDependency`。access から user への依存なし）。C01 と規則を当てる元（`access..`）が同じで、C01 の禁止の一覧に `cherry.mastersmith.user..` が入っており、例外の扱いも同じ（どちらも `noClasses`、空を許す指定なし）ため、同じ依存は C01 が禁じる（`docs/pcl/backend/architecture.md` の依存してよい先の表）。
- 重複候補: C02 の「access に依存してよいのは audit・useradmin だけ」は、ほかの機能の境界テスト（例: UserBoundaryArchitectureTest の禁止の一覧に access がある）と一部が重なる [要確認: ほかの機能の境界テストが access への依存を禁じている範囲]。

| `backend/src/test/java/cherry/mastersmith/access/AccessBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AccessDeniedReasonTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AccessProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AdminAccessDeniedEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AdminPathsTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/access/service/AccessDeniedEventPublisherTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessDeniedEventsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessRequestRejectedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessDeniedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthenticationEntryPointTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthorizationManagerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminPathBoundaryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/ApiDefaultAccessIT.java` | [IT] |
