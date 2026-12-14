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
| `backend/src/test/java/cherry/mastersmith/access/service/AccessProblemTypeCatalogTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessDeniedEventsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessProblemTypesIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessRequestRejectedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessSecretLeakIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessDeniedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthenticationEntryPointTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthorizationManagerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminPathBoundaryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/ApiDefaultAccessIT.java` | [IT] |

## 表の目次

1. AccessProblemTypes・AccessProblemTypeCatalog（入口の制御の問題の種類）（9 列）
2. AccessDeniedReason（拒否の理由への写し）（14 列）
3. AdminAccessDeniedEvent（管理の API のアクセスの拒否の出来事）（8 列）
4. AdminPaths（管理だけの道の判定）（14 列）
5. AccessDeniedEventPublisher（拒否の出来事の発行）（5 列）
6. 管理者の判定（AdminAuthorizationManager・管理の API の 401・403・204）（18 列）
7. AdminAccessDeniedHandler（管理者でない要求の 403 の応答と出来事）（9 列）
8. AdminAuthenticationEntryPoint（管理の API の 401 と拒否の出来事）（16 列）
9. 正規化されていないパスの拒否（AccessRequestRejectedHandler・400 REQUEST_REJECTED）（13 列）
10. /api の既定のアクセス（ApiDefaultAccessIT）（5 列）
11. 入口の制御でログに秘密が出ないこと（AccessSecretLeakIT）（1 列）
12. 構造の決まり（access の境界）（3 列）

## 重複候補の要約

この PCL 全体（12 枚の表・115 列）で、変換メモに「重複候補」として挙げた組は 34 件です。目立つものは次のとおりです。

1. 同じクラスの中の二重の規則（いちばんはっきりした重複）: `AccessBoundaryArchitectureTest#noUserDependency` は `#allowedDependencies` の禁止の一覧（`user..` を含む）と同じ規則。消す候補（消すには team.md の決まりにより計画での承認が要る）。
2. 同じ層で同じ組: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（全理由の引数化）と `#expiredProducesNoReason`・`#suspendedProducesNoReason`・`#otherFailuresMap`、`#noReasonForSuspension` と `#reasonsMatchTheAuditLog`。
3. 同じ層で同じ組: `AdminAccessIT#checkApiByRole`（一般の利用者で 403）と `#directCallsAreJudgedTheSameWay`（テストの呼び出しはもともと画面を通さない）。
4. 同じ層で同じ組: `AccessProblemTypeCatalogTest#offersBothProblemTypes` と `#sameAsHolder`。`AdminAuthorizationManagerTest#administratorIsGranted` と `#decisionUsesOnlyThePrincipal`。
5. 同じ準備で観点だけを分けたテストの群: `AccessRequestRejectedHandlerTest` の6つ、`AdminAccessDeniedHandlerTest` の3つ、`AccessDeniedEventPublisherTest` の3つ（まとめる候補）。
6. 3層で重なる確認: 「出来事の受け手の失敗で応答が変わらない」（`AccessDeniedEventPublisherTest`・ハンドラーと入口の単体テスト・`AccessDeniedEventsIT#aFailingListenerDoesNotChangeTheResponse`）。

## 表

### AccessProblemTypes・AccessProblemTypeCatalog（入口の制御の問題の種類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ AccessProblemTypes.all() の一覧 | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |
| IN | IN-1.2 | └ 各種類の slug |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ カタログ（AccessProblemTypeCatalog） |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-1.4 | └ 説明ページの API（`GET /api/problems/<slug>`） |   |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2 | **[slug（IT の引数）]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ access-denied |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.2 | └ request-rejected |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[言語]** |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 既定（日本語）と英語 |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1 | **[code と状態コード]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 2種類が決まった順で、ACCESS_DENIED・403 と REQUEST_REJECTED・400 | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 説明ページの応答が 200 で、code と status が定義どおり |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-2 | **[文言]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ すべての種類が日英の title・description・resolution を持つ |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ title・description にパス（/api/）を含めない |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ 説明ページの title が日英の決まった文言で、日本語の description にパスが無く、英語に resolution がある |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-3 | **[slug・カタログ]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ slug が code に従う（access-denied・request-rejected） |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ code が共通と認証の種類と重ならない |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.3 | └ カタログが2種類の code を決まった順で返す |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.4 | └ カタログが AccessProblemTypes.all() と同じ定義を返す |   |   |   |   |   |   | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `AccessProblemTypesTest#codesAndStatuses` [Unit]
- C02: `AccessProblemTypesTest#bilingual` [Unit]
- C03: `AccessProblemTypesTest#noInternalDetails` [Unit]
- C04: `AccessProblemTypesTest#slugs` [Unit]
- C05: `AccessProblemTypesTest#noClashWithOtherUnits` [Unit]
- C06: `AccessProblemTypeCatalogTest#offersBothProblemTypes` [Unit]
- C07: `AccessProblemTypeCatalogTest#sameAsHolder` [Unit]
- C08: `AccessProblemTypesIT#published`（access-denied） [IT]
- C09: `AccessProblemTypesIT#published`（request-rejected） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C07 は、C07（all() と同じ定義）が通れば C06（code の並び）は C01 から導ける。同じ層のため、C06 は消す候補。
- 重複候補: C01（Unit）と C08・C09（IT）は code と状態コードが重なる。C03（パスを含めない）と C08・C09 の description の確かめも重なる。IT は説明ページの配線と実際の文言を見るため価値がある。
- 重複候補: C04 の slug は C08・C09（slug で引ける）からも裏付けられる。まとめる候補。
- auth.md の AuthProblemTypes の表と同じ形。機能ごとのカタログは決まりで必要。


### AccessDeniedReason（拒否の理由への写し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ TokenFailureReason の TOKEN_EXPIRED（値と例外の両方） | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ TokenFailureReason の USER_SUSPENDED（値と例外の両方） |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.3 | └ TokenFailureReason の TOKEN_MALFORMED |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ TokenFailureReason の TOKEN_INVALID |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.5 | └ TokenFailureReason の USER_NOT_FOUND |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.6 | └ トークンの失敗でない認証の例外 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.7 | └ 例外なし（null） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.8 | └ 列挙の値の一覧 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 空（出来事を出さない） | ◯ | ◯ |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |
| OU | OU-1.2 | └ 同じ名前の理由 |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ TOKEN_MISSING |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-2 | **[列挙]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ USER_SUSPENDED を持たない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 監査が記録する5つの値（NOT_ADMIN・TOKEN_MISSING・TOKEN_MALFORMED・TOKEN_INVALID・USER_NOT_FOUND）が決まった順 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AccessDeniedReasonTest#expiredProducesNoReason` [Unit]
- C02: `AccessDeniedReasonTest#suspendedProducesNoReason` [Unit]
- C03: `AccessDeniedReasonTest#noReasonForSuspension` [Unit]
- C04: `AccessDeniedReasonTest#otherFailuresMap`（TOKEN_MALFORMED） [Unit]
- C05: `AccessDeniedReasonTest#otherFailuresMap`（TOKEN_INVALID） [Unit]
- C06: `AccessDeniedReasonTest#otherFailuresMap`（USER_NOT_FOUND） [Unit]
- C07: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（TOKEN_MALFORMED） [Unit]
- C08: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（TOKEN_INVALID） [Unit]
- C09: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（TOKEN_EXPIRED） [Unit]
- C10: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（USER_NOT_FOUND） [Unit]
- C11: `AccessDeniedReasonTest#everyTokenFailureReasonIsCovered`（USER_SUSPENDED） [Unit]
- C12: `AccessDeniedReasonTest#otherExceptionsAreMissingToken` [Unit]
- C13: `AccessDeniedReasonTest#noExceptionIsMissingToken` [Unit]
- C14: `AccessDeniedReasonTest#reasonsMatchTheAuditLog` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07〜C11（全理由の引数化）は、C01・C02（期限切れ・停止）と C04〜C06（ほかの3つ）とまったく同じ組（同じ層）。C07〜C11 は理由の追加にも追従するため残し、C01（値の部分）・C02（値の部分）・C04〜C06 は消す候補。ただし C01・C02 は例外を渡す形（`of(TokenAuthenticationException)`）も見るため、その部分は残す。
- 重複候補: C03（USER_SUSPENDED を持たない）は C14（5つの値が決まった順）に含まれる。同じ層のため C03 は消す候補。


### AdminAccessDeniedEvent（管理の API のアクセスの拒否の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ すべての項目（メールアドレス・User-Agent・追跡の ID あり） | ◯ |   |   |   |   |   | ◯ |   |
| IN | IN-1.2 | └ メールアドレス・User-Agent・追跡の ID なし |   | ◯ |   |   |   |   |   | ◯ |
| IN | IN-1.3 | └ User-Agent とパスが 600 文字 |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.4 | └ パスに問い合わせの部分（?…）がある |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.5 | └ パスが null（normalizeRequestPath） |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.6 | └ 記録の項目の名前（型の定義） |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[項目]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 種類 ACCESS_DENIED・結果 FAILURE・時刻・理由・メールアドレス・送り元・User-Agent・パス・追跡の ID がそろう | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ メールアドレス・User-Agent・追跡の ID が null で、理由は入る |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ User-Agent とパスが 512 文字に切り詰められ、パスは元の先頭と一致 |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ 問い合わせの部分が除かれる |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.5 | └ null のまま |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.6 | └ トークン・パスワード・秘密・Authorization・ハッシュの名前の項目が無い |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[文字列の形]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ メールアドレスが伏せ字（***）で、理由とパスは出る |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.2 | └ メールアドレスが無いときは null と出る |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AdminAccessDeniedEventTest#everyFieldIsPresent` [Unit]
- C02: `AdminAccessDeniedEventTest#optionalFieldsMayBeMissing` [Unit]
- C03: `AdminAccessDeniedEventTest#longValuesAreCut` [Unit]
- C04: `AdminAccessDeniedEventTest#queryIsRemoved`（問い合わせあり） [Unit]
- C05: `AdminAccessDeniedEventTest#queryIsRemoved`（null） [Unit]
- C06: `AdminAccessDeniedEventTest#noSecretFields` [Unit]
- C07: `AdminAccessDeniedEventTest#textFormHidesTheEmail`（メールアドレスあり） [Unit]
- C08: `AdminAccessDeniedEventTest#textFormHidesTheEmail`（メールアドレスなし） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 の User-Agent の切り詰めは `ClientInfoTest#truncatesUserAgent`（auth の表）と同じ長さの決まり。出来事の側でも切ることを見るため、別の層の確認として残す。
- 出来事が監査の行になることは AccessDeniedEventsIT（別の表）で確かめる。


### AdminPaths（管理だけの道の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[isAdminOnly のパス]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `/api/admin/` に任意の文字列が続く（ランダム） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ `/api/` に英字＋x が続く（ランダム） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ `/api/admin` |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ `/api/admin/` |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ `/api/admin/check` |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ `/api/admin/nothing` |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ 大文字の違い（`/API/admin/…`・`/api/Admin/…`） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ 長い名前（`/api/administrators`・`/api/adminx`） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.9 | └ ほかの領域（`/api/auth/login`・`/actuator/health`・`/`） |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.10 | └ null |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2 | **[relativePath]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 文脈のパスが先頭にある |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ 文脈のパスが空・null・一致しない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ 要求の URI が null |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[adminPatterns]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 規則に渡す形 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[判定]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 管理だけ | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 管理だけでない |   | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-2 | **[relativePath の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 文脈のパスを除く |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ そのまま返す |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.3 | └ null |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[adminPatterns の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ `/api/admin` と `/api/admin/**` の2つで、内部の定数の写し |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AdminPathsTest#anythingUnderAdminIsAdminOnly` [Prop]
- C02: `AdminPathsTest#otherPrefixesAreNotAdminOnly` [Prop]
- C03: `AdminPathsTest#adminOnlyPaths`（`/api/admin`） [Unit]
- C04: `AdminPathsTest#adminOnlyPaths`（`/api/admin/`） [Unit]
- C05: `AdminPathsTest#adminOnlyPaths`（`/api/admin/check`） [Unit]
- C06: `AdminPathsTest#adminOnlyPaths`（`/api/admin/nothing`） [Unit]
- C07: `AdminPathsTest#notAdminOnlyPaths`（大文字の違い2つ） [Unit]
- C08: `AdminPathsTest#notAdminOnlyPaths`（長い名前2つ） [Unit]
- C09: `AdminPathsTest#notAdminOnlyPaths`（ほかの領域3つ） [Unit]
- C10: `AdminPathsTest#nullIsNotAdminOnly` [Unit]
- C11: `AdminPathsTest#relativePathRemovesContextPath`（先頭にある） [Unit]
- C12: `AdminPathsTest#relativePathRemovesContextPath`（空・null・一致しない） [Unit]
- C13: `AdminPathsTest#relativePathRemovesContextPath`（URI が null） [Unit]
- C14: `AdminPathsTest#patterns` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04・C05・C06（`/api/admin/` の下）は C01（Prop）に含まれる。性質ベースのテストは決まりで必要なため、Unit 側の C06（`nothing`。C05 と同じ形）を消す候補、C04・C05 は代表例として残す。
- 重複候補: C08 の `/api/adminx` は C02（Prop。英字＋x）と形が近いが、C02 は `/api/` の直下に admin で始まらない文字も含む。C02 は admin で始まる場合を必ずは作らないため、C08 は残す価値がある。
- C07・C08・C09 は引数ごとに列を分けず、同じ観点の値をまとめた。
- 実際の道の振り分けは AdminPathBoundaryIT（別の表）で確かめる。


### AccessDeniedEventPublisher（拒否の出来事の発行）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[受け手]** |   |   |   |   |   |
| IN | IN-1.1 | └ 成功する | ◯ |   |   |   | ◯ |
| IN | IN-1.2 | └ 例外を投げる |   | ◯ | ◯ | ◯ |   |
| OU | OU-1 | **[発行]** |   |   |   |   |   |
| OU | OU-1.1 | └ 出来事を1回だけ発行する | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 呼び出し元へ例外を伝えない |   | ◯ |   |   |   |
| OU | OU-2 | **[ログ]** |   |   |   |   |   |
| OU | OU-2.1 | └ WARN を1件、例外の型の名前だけ |   |   | ◯ |   |   |
| OU | OU-2.2 | └ WARN に例外のメッセージもスタックトレースも出ない |   |   |   | ◯ |   |
| OU | OU-2.3 | └ 何も出さない |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AccessDeniedEventPublisherTest#publishesOnce` [Unit]
- C02: `AccessDeniedEventPublisherTest#listenerFailureIsNotPropagated` [Unit]
- C03: `AccessDeniedEventPublisherTest#listenerFailureIsWarnedOnce` [Unit]
- C04: `AccessDeniedEventPublisherTest#warningHidesTheExceptionMessage` [Unit]
- C05: `AccessDeniedEventPublisherTest#successWritesNoWarning` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C03・C04 は同じ IN（受け手が例外）で OU を分けて確かめる。同じ準備の3つのテストのため、1つにまとめる候補（観点は残す）。C01 と C05 も同じ IN で、まとめる候補。
- 重複候補: C02 と `AdminAccessDeniedHandlerTest#listenerFailureDoesNotChangeTheResponse`・`AdminAuthenticationEntryPointTest#responseIsWrittenEvenWhenAListenerFails`（別の表）は、本物の発行役を通して同じ「例外を伝えない」を確かめる。呼び出し側の応答が変わらないことの確認として価値があり、まとめる候補にとどめる。

### 管理者の判定（AdminAuthorizationManager・管理の API の 401・403・204）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AdminAuthorizationManager） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（管理の API を呼ぶ） |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[認証]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 管理者（検証済みの利用者） | ◯ |   |   |   |   |   | ◯ |   |   | ◯ |   |   | ◯ |   | ◯ |   |   | ◯ |
| IN | IN-2.2 | └ 管理者の印の無い利用者 |   | ◯ |   |   |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2.3 | └ 認証なし |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 匿名の認証 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 検証済みの利用者でない主体（管理者らしい役割の名前を持つ） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 認証済みでない認証 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ ログインしていない（トークンなし） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.8 | └ 管理者でトークンを受けた後に、DB で管理者の印を外した |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3 | **[道]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 確認の API（`/api/admin/check`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ | ◯ |   |   |   |
| IN | IN-3.2 | └ 存在しない管理の API（`/api/admin/nothing`） |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-3.3 | └ 管理の根（`/api/admin`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.4 | └ 管理の根（`/api/admin/`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.5 | └ 大文字の道（`/API/admin/check`） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4 | **[呼び方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 画面を通さず、Accept の有無を変えて直接呼ぶ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1 | **[判定（単体）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 許可 | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 拒否 |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 主体だけで判定し、権限の一覧（authorities）を使わない |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 204・本文なし |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ | ◯ |   |   |   |
| OU | OU-2.2 | └ 403 ACCESS_DENIED |   |   |   |   |   |   |   |   | ◯ |   | ◯ | ◯ |   | ◯ |   | ◯ | ◯ |   |
| OU | OU-2.3 | └ 401 AUTHENTICATION_REQUIRED |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 404 NOT_FOUND |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.5 | └ 画面の配信（200・text/html）で、管理の API に届かない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[問い合わせ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 利用者の読み取り1回だけ（入口の制御で問い合わせが増えない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C01: `AdminAuthorizationManagerTest#administratorIsGranted` [Unit]
- C02: `AdminAuthorizationManagerTest#nonAdministratorIsDenied` [Unit]
- C03: `AdminAuthorizationManagerTest#noAuthenticationIsDenied` [Unit]
- C04: `AdminAuthorizationManagerTest#anonymousIsDenied` [Unit]
- C05: `AdminAuthorizationManagerTest#otherPrincipalIsDenied` [Unit]
- C06: `AdminAuthorizationManagerTest#notAuthenticatedIsDenied` [Unit]
- C07: `AdminAuthorizationManagerTest#decisionUsesOnlyThePrincipal` [Unit]
- C08: `AdminAccessIT#checkApiByRole`（ログインなし） [IT]
- C09: `AdminAccessIT#checkApiByRole`（一般の利用者） [IT]
- C10: `AdminAccessIT#checkApiByRole`（管理者） [IT]
- C11: `AdminAccessIT#directCallsAreJudgedTheSameWay` [IT]
- C12: `AdminAccessIT#missingAdminApiHidesItsExistence`（一般の利用者） [IT]
- C13: `AdminAccessIT#missingAdminApiHidesItsExistence`（管理者） [IT]
- C14: `AdminAccessIT#theFlagIsReadFromTheDatabaseOnEveryRequest` [IT] — 外す前の 204 と外した後の 403 を1列にした
- C15: `AdminAccessIT#theCheckApiAddsNoDatabaseQuery` [IT]
- C16: `AdminPathBoundaryIT#theAdminRootIsAdminOnly`（`/api/admin`） [IT]
- C17: `AdminPathBoundaryIT#theAdminRootIsAdminOnly`（`/api/admin/`） [IT]
- C18: `AdminPathBoundaryIT#upperCasePathIsNotAdminOnly` [IT] — 3つの認証の状態を1列にした（同じ OU）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C07 は同じ IN（管理者）で、C07 は権限の一覧を見る点だけを足す。同じ層のため、C01 を C07 にまとめる候補（消す候補）。
- 重複候補: C08・C09・C10（AdminAccessIT#checkApiByRole）は、401・403・200（204）の権限の表で決まりで必要。C10 と C15（同じ管理者で 204）は同じ組で、C15 は問い合わせの数を足す。同じ層のためまとめる候補。
- 重複候補: C09（一般の利用者で 403）と C11（直接呼んでも 403）は、HttpTestClient の get がそもそも画面を通さない直接の呼び出しのため、同じ IN・OU の組に近い。C11 は Accept の見出しを足した要求も送るだけで、C09 と同じ層・同じ結果。消す候補。
- 重複候補: C02（Unit）と C09（IT）は層が違う同じ組。IT は DB の印を毎回読む配線（C14）まで見るため価値がある。
- 重複候補: C16・C17（管理の根）は `AdminPathsTest#adminOnlyPaths`（Unit の C03・C04）と同じ道の判定で、IT は実際の Spring Security の規則を通す。価値がある。
- 重複候補: C18 の大文字の道は `AdminPathsTest#notAdminOnlyPaths`（Unit の C07）と同じ判定。IT は画面の配信に回ることまで見る。
- 停止中の管理者の 401 は auth.md の SuspendedUserAuthenticationIT#suspendedAdministrator と、AccessDeniedEventsIT#suspendedUserProducesNoEvent（拒否の出来事の表）で確かめる。


### AdminAccessDeniedHandler（管理者でない要求の 403 の応答と出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AdminAccessDeniedHandler） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.2 | └ H2（管理の API を呼ぶ） |   |   |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[認証]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 検証済みの一般の利用者 | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 認証の文脈が空 |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3 | **[道]** |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 管理だけの道（`/api/admin/check`） | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 管理だけでない道（テスト用の業務の API） |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4 | **[出来事の受け手]** |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 成功する | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ |   |
| IN | IN-4.2 | └ 例外を投げる（本物の発行役を通す） |   |   |   |   |   | ◯ |   |   | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 共通の書き手で 403 ACCESS_DENIED を書く | ◯ |   |   | ◯ |   | ◯ |   |   |   |
| OU | OU-1.2 | └ 本文が共通の形（type・code・title・status・traceId）で、type が access-denied の説明ページ、status 403 |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.3 | └ 本文にメールアドレス・トークン・例外のクラスの名前・パッケージの名前が出ない |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.4 | └ 応答が変わらず、例外も出ない |   |   |   |   |   | ◯ |   |   | ◯ |
| OU | OU-2 | **[出来事]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 理由 NOT_ADMIN・ログインした利用者のメールアドレス・道・時刻の出来事を1回発行する |   | ◯ |   |   |   |   |   | ◯ |   |
| OU | OU-2.2 | └ メールアドレスが空の出来事 |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ 発行しない |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ WARN を1件、キーは code（ACCESS_DENIED）だけで、メールアドレス・道・Bearer を含まない |   |   |   |   | ◯ |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `AdminAccessDeniedHandlerTest#responseIsWrittenByU1` [Unit]
- C02: `AdminAccessDeniedHandlerTest#eventCarriesNotAdminAndTheEmail` [Unit]
- C03: `AdminAccessDeniedHandlerTest#withoutAUserTheEmailIsEmpty` [Unit]
- C04: `AdminAccessDeniedHandlerTest#otherPathPublishesNoEvent` [Unit]
- C05: `AdminAccessDeniedHandlerTest#warningCarriesTheCodeOnly` [Unit]
- C06: `AdminAccessDeniedHandlerTest#listenerFailureDoesNotChangeTheResponse` [Unit]
- C07: `AdminAccessIT#theDeniedBodyHasTheCommonShape` [IT]
- C08: `AccessDeniedEventsIT#deniedMemberProducesAnEvent` [IT]
- C09: `AccessDeniedEventsIT#aFailingListenerDoesNotChangeTheResponse`（403 の部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02・C05 は同じ IN（一般の利用者・管理だけの道・受け手は成功）で、確かめる OU を分けている。同じ準備のため、1つにまとめる候補（観点は残す）。
- 重複候補: C02（Unit）と C08（IT）は出来事の項目の同じ組。IT は送り元・追跡の ID を実際の要求から取ることを見るため価値がある。Unit 側はまとめる候補。
- 重複候補: C06（Unit）と C09（IT）は「受け手の失敗で応答が変わらない」の同じ組で層が違う。さらに `AccessDeniedEventPublisherTest#listenerFailureIsNotPropagated` とも重なる（3層）。まとめる候補。


### AdminAuthenticationEntryPoint（管理の API の 401 と拒否の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AdminAuthenticationEntryPoint） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（管理の API を呼ぶ） |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[認証の失敗]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ トークンなし（トークンの失敗でない認証の例外） |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2.2 | └ TOKEN_MALFORMED（壊れた値） |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   | ◯ |   |
| IN | IN-2.3 | └ TOKEN_INVALID（書き換え・別の鍵） | ◯ |   | ◯ |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ TOKEN_INVALID（alg none） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.5 | └ USER_NOT_FOUND（正しい署名で DB に無い利用者） |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.6 | └ TOKEN_EXPIRED |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.7 | └ USER_SUSPENDED（停止中の管理者） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3 | **[道]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 管理だけの道 | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-3.2 | └ 管理だけでない道 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4 | **[出来事の受け手]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 成功する | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-4.2 | └ 例外を投げる |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[出来事]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 理由・道・時刻・送り元・追跡の ID を持ち、メールアドレスが空の出来事を1回発行する | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 理由 TOKEN_MISSING の出来事 |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 理由 TOKEN_MALFORMED の出来事 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 理由 TOKEN_INVALID の出来事 | ◯ |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| OU | OU-1.5 | └ 理由 USER_NOT_FOUND の出来事 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.6 | └ 発行しない |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |
| OU | OU-1.7 | └ 発行しない（送り手の情報も読まない） |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.8 | └ 出来事の発行が応答の前 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 本文と DEBUG のログは auth の入口に任せる（自分では書かない） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 受け手が失敗しても例外が出ず、auth の入口で応答を書く |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 401 |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |
| OU | OU-2.4 | └ 401 AUTHENTICATION_REQUIRED |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AdminAuthenticationEntryPointTest#adminPathPublishesEvent` [Unit]
- C02: `AdminAuthenticationEntryPointTest#expiredTokenPublishesNoEvent` [Unit]
- C03: `AdminAuthenticationEntryPointTest#otherPathPublishesNoEvent` [Unit]
- C04: `AdminAuthenticationEntryPointTest#otherExceptionIsMissingToken` [Unit]
- C05: `AdminAuthenticationEntryPointTest#responseIsDelegated` [Unit]
- C06: `AdminAuthenticationEntryPointTest#responseIsWrittenEvenWhenAListenerFails` [Unit]
- C07: `AdminAuthenticationEntryPointTest#eventIsPublishedBeforeTheResponse` [Unit]
- C08: `AccessDeniedEventsIT#missingTokenProducesAnEvent` [IT]
- C09: `AccessDeniedEventsIT#malformedTokenProducesAnEvent` [IT]
- C10: `AccessDeniedEventsIT#tamperedTokenProducesAnEvent` [IT]
- C11: `AccessDeniedEventsIT#algNoneProducesAnEvent` [IT]
- C12: `AccessDeniedEventsIT#unknownUserProducesAnEvent` [IT]
- C13: `AccessDeniedEventsIT#expiredTokenProducesNoEvent` [IT]
- C14: `AccessDeniedEventsIT#suspendedUserProducesNoEvent` [IT]
- C15: `AccessDeniedEventsIT#otherAreaProducesNoEvent` [IT] — トークンなしと壊れた値の2つの要求を1列にした
- C16: `AccessDeniedEventsIT#aFailingListenerDoesNotChangeTheResponse`（401 の部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10（書き換え）と C11（alg none）は同じ OU（TOKEN_INVALID の出来事）。どちらも auth の検証で TOKEN_INVALID に写る点は `AccessTokenServiceTest`（auth の表）で確かめ済みで、access の側は写しだけを見る。同じ層だが認証の失敗の場合として決まりで必要なため、引数化でまとめる候補にとどめる。
- 重複候補: C08〜C12（IT の理由ごとの出来事）は `AccessDeniedReasonTest`（理由の写しの表）と C01・C04（Unit）と同じ写しを確かめる。IT は実際のフィルターの並びで管理の道の 401 に出来事が付くことを見るため価値があり、Unit の理由ごとの網羅とは役目が違う。まとめる候補にとどめる。
- 重複候補: C02（Unit）と C13（IT）は期限切れで出来事を出さない同じ組。C14 の停止中も同じ OU で、理由の写しの表の C02 と3層で重なる。
- 重複候補: C06（Unit）と C16（IT）は「受け手の失敗で応答が変わらない」の同じ組で層が違う。
- 出来事が監査の行になることは audit の側のテストで確かめる [要確認: audit の IT が ACCESS_DENIED の行の項目を見ているか]。


### 正規化されていないパスの拒否（AccessRequestRejectedHandler・400 REQUEST_REJECTED）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 単体（AccessRequestRejectedHandler） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2（実際の要求） |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[道]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ `..;` を含む | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   | ◯ | ◯ |   |
| IN | IN-2.2 | └ `./` を含む |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.3 | └ `//` を含む |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.4 | └ `;` の引数を含む |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.5 | └ 符号化した区切り（`%2F`）。ログインなしと一般の利用者 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 共通の書き手で 400 REQUEST_REJECTED を書く（1回） | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 400 で、本文に code・status・type・title・traceId があり、type が request-rejected の説明ページ |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.3 | └ 400 で、本文に ACCESS_DENIED もパッケージの名前も出ない（コンテナが先に拒む） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[見出し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ CSP・X-Content-Type-Options・X-Frame-Options・Referrer-Policy を共通の設定の値で書く |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.2 | └ Cache-Control は書かない（共通のフィルターに任せる） |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 実際の応答に Cache-Control: no-store がある |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ WARN を1件、キーは code だけ |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.2 | └ 拒否した道と拒否の文を出さず、スタックトレースも出さない |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.3 | └ ログの追跡の ID が応答の traceId と同じ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4 | **[出来事]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 拒否の出来事を発行しない |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `AccessRequestRejectedHandlerTest#responseIsWrittenByU1` [Unit]
- C02: `AccessRequestRejectedHandlerTest#securityHeadersUseTheConfigurationOfU1` [Unit]
- C03: `AccessRequestRejectedHandlerTest#cacheControlIsLeftToU1` [Unit]
- C04: `AccessRequestRejectedHandlerTest#warningCarriesTheCodeOnly` [Unit]
- C05: `AccessRequestRejectedHandlerTest#warningHidesTheRejectedPath` [Unit]
- C06: `AccessRequestRejectedHandlerTest#noEventIsPublished` [Unit]
- C07: `AdminPathBoundaryIT#craftedPathsAreRejected`（`..;`） [IT]
- C08: `AdminPathBoundaryIT#craftedPathsAreRejected`（`./`） [IT]
- C09: `AdminPathBoundaryIT#craftedPathsAreRejected`（`//`） [IT]
- C10: `AdminPathBoundaryIT#craftedPathsAreRejected`（`;`） [IT]
- C11: `AdminPathBoundaryIT#theRejectionCarriesTheHeadersOfU1` [IT]
- C12: `AdminPathBoundaryIT#theRejectionLogSharesTheTraceIdAndHidesThePath` [IT]
- C13: `AdminPathBoundaryIT#encodedSeparatorIsRejected` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C06 は同じ IN（`..;` の道）で OU を分けた6つのテスト。同じ準備のため1つにまとめる候補（観点は残す）。C01 と C06 は「書き手を1回呼ぶ」の確認が重なる。
- 重複候補: C02（Unit）と C11（IT）は4つの見出しの同じ組。IT は実際の応答の値と no-store まで見るため価値がある。Unit 側はまとめる候補。
- 重複候補: C04・C05（Unit）と C12（IT）はログの同じ組。IT は追跡の ID が応答と同じことを足す。Unit 側はまとめる候補。拒否の道がログに出ないことは AccessSecretLeakIT（別の表）でも見る（3つ目）。
- 重複候補: C07〜C10 は道の形だけが違い、同じ OU（同じ層の引数化）。形ごとに拒否の仕組みが違いうるため残す。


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
- 重複候補: C01 の説明ページの公開は、AuthProblemTypesIT・AccessProblemTypesIT（問題の種類の表）がログインなしで 200 を受けることからも裏付けられる。まとめる候補。
- 重複候補: C04 の画面の公開は `AdminPathBoundaryIT#upperCasePathIsNotAdminOnly`（画面の配信で 200）と重なる。


### 入口の制御でログに秘密が出ないこと（AccessSecretLeakIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[操作（TRACE を有効）]** |   |
| IN | IN-1.1 | └ 一般の利用者の管理の API（403）・ログインなし（401）・正規化されていない道（400） | ◯ |
| OU | OU-1 | **[応答]** |   |
| OU | OU-1.1 | └ 403・401・400 | ◯ |
| OU | OU-1.2 | └ 応答の本文にトークン・メールアドレス・Bearer が出ない | ◯ |
| OU | OU-2 | **[ログ]** |   |
| OU | OU-2.1 | └ 拒否した道（`..;`）が出ない | ◯ |
| OU | OU-2.2 | └ すべての行が JSON で、トークン・メールアドレス・パスワード・Bearer が出ない | ◯ |
| OU | OU-2.3 | └ code ACCESS_DENIED の行があり、どれも追跡の ID を持つ | ◯ |

#### 2. 列とテストの対応表
- C01: `AccessSecretLeakIT#noSecretsInLog` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: OU-2.1 は `AccessRequestRejectedHandlerTest#warningHidesTheRejectedPath`・`AdminPathBoundaryIT#theRejectionLogSharesTheTraceIdAndHidesThePath`（拒否の表）と重なる。機能ごとの SecretLeakIT は決まりで必要なため、まとめる候補にもしない。
- 重複候補: OU-1.2 は `AdminAccessIT#theDeniedBodyHasTheCommonShape`（403 の表 C07）と重なる。


### 構造の決まり（access の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[規則]** |   |   |   |
| IN | IN-1.1 | └ access から、許した4つ（auth.domain・auth.web・common・config）以外の機能への依存 | ◯ |   |   |
| IN | IN-1.2 | └ audit・useradmin 以外から access への依存 |   | ◯ |   |
| IN | IN-1.3 | └ access から user への依存 |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |
| OU | OU-1.1 | └ 無い（違反なし） | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 規則が依存を見分けている（実際に使う依存が見つかる） | ◯ | ◯ |   |

#### 2. 列とテストの対応表
- C01: `AccessBoundaryArchitectureTest#allowedDependencies` [Arch]
- C02: `AccessBoundaryArchitectureTest#onlyAuditAndUserAdminDependOnAccess` [Arch]
- C03: `AccessBoundaryArchitectureTest#noUserDependency` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03（access から user への依存なし）は、C01 の禁止の一覧に `cherry.mastersmith.user..` が入っており、同じ規則を同じクラスの中で二重に確かめている。この表でいちばんはっきりした重複で、消す候補。ただし team.md の Code Style により、既存の ArchUnit の境界テストを消すにはコード生成の計画に明記して依頼者の承認が要る。
- 重複候補: C02 の「access に依存してよいのは audit・useradmin だけ」は、ほかの機能の境界テスト（例: UserBoundaryArchitectureTest の禁止の一覧に access がある）と一部が重なる [要確認: ほかの機能の境界テストが access への依存を禁じている範囲]。

| `backend/src/test/java/cherry/mastersmith/access/AccessBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AccessDeniedReasonTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AccessProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AdminAccessDeniedEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/domain/AdminPathsTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/access/service/AccessDeniedEventPublisherTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/service/AccessProblemTypeCatalogTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessDeniedEventsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessProblemTypesIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessRequestRejectedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AccessSecretLeakIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessDeniedHandlerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAccessIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthenticationEntryPointTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminAuthorizationManagerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/access/web/AdminPathBoundaryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/access/web/ApiDefaultAccessIT.java` | [IT] |
