# グループ（group）のテストの PCL

`backend/src/test/java/cherry/mastersmith/group/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/group/GroupBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/group/domain/GroupNameTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/group/domain/GroupNamePropertyTest.java` | [Prop] |
| `backend/src/test/java/cherry/mastersmith/group/domain/GroupProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/group/domain/GroupAuditEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/group/domain/GroupAuditDetailTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/group/domain/GroupMemberTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/group/repository/GroupRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/store/GroupStoreConstraintIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/store/StoreFailureClassifierTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/ProblemTypeCatalogsTest.java` | [Unit]（段4で作った、機能をまたぐ問題の種類の表。もとの `GroupProblemTypesTest#bilingualWithoutValues` と `GroupProblemTypeCatalogTest` の2つのテストをまとめた。group の行だけをこの PCL に置く） |
| `backend/src/test/java/cherry/mastersmith/group/service/GroupAdminServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/group/service/GroupAdminListQueryCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/service/GroupStoreTransactionsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/service/GroupMembershipQueryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/service/GroupMembershipQueryCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/postgres/PgGroupFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/group/web/GroupAdminApiIT.java` | [IT]（2巡目 段3で、もとの `GroupConnectionUsageIT` の成功・読み取り・同じ名前の接続の数を移した） |
| `backend/src/test/java/cherry/mastersmith/group/web/GroupAdminAuthorizationApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/web/GroupAdminIdorApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/web/GroupAdminMassAssignmentIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/group/web/GroupNameConflictIT.java` | [IT]（段4で、もとの `GroupConflictAuditIT` を組 `Audit`（`@Nested`）にまとめた。2巡目 段3で、もとの `GroupConnectionUsageIT#violation` と `GroupBusyLogIT` の名前の鍵の段を組 `Audit` の同じ入力のテストにまとめた。3巡目 伏せ字で、もとの `GroupSecretLeakIT.UniqueViolation#traceLevel` を `#createViolationLeaksNoViolationText` として移した） |
| `backend/src/test/java/cherry/mastersmith/group/web/GroupConcurrencyIT.java` | [IT]（2巡目 段3で、もとの `GroupBusyLogIT` の行とメンバーの主キーの段と、`GroupConnectionUsageIT` の行を持たれた削除をまとめた） |
| `backend/src/test/java/cherry/mastersmith/group/web/GroupAdminMetricsIT.java` | [IT] |

`testsupport/`（`GroupApi`・`GroupFixtures`・`TestGroupBarrier`・`TestGroupDeletionGuard`）はテストの部品のため表にしない。接続の数を記録する `ConnectionHoldRecorder` は、段4で group と role の両方が使う `common/testsupport` へ移した。

## 表の目次

- domain
  - GroupName（名前の検証: `GroupName.parse`）
  - GroupName（キーと同値: `key`・`sameAs`・`equals`）
  - GroupProblemTypes・GroupProblemTypeCatalog（問題の種類と拒否の理由）
  - GroupAuditEvent（グループの操作の監査の出来事）
  - GroupAuditDetail（監査の detail の型）
  - GroupMember・Group・GroupMembership（詳細のメンバーと表のエンティティ）
- repository
  - GroupRepository・GroupMemberRepository（グループとメンバーの表の読み取り）
- store
  - GroupStore（グループの排他・作成・名前の変更・メンバーの書き込み・削除）
  - StoreFailureClassifier（排他と書き込みの例外の区分）
- service
  - GroupAdminService（作成・名前の変更）
  - GroupAdminService（削除）
  - GroupAdminService（メンバーの追加と外し）
  - GroupAdminService（一覧と詳細の読み取り）
  - GroupStoreTransactions（store を呼ぶ1つ目のトランザクションの入口）
  - GroupMembershipQuery（role へ渡す読み取りと排他の口）
- web（グループの管理の API。`PgGroupFlowIT` の段もここの各表に置いた）
  - グループの作成 `POST /api/admin/groups`
  - グループの一覧と詳細 `GET /api/admin/groups`・`GET /api/admin/groups/{groupId}`
  - グループの名前の変更 `PUT /api/admin/groups/{groupId}`
  - グループの削除 `DELETE /api/admin/groups/{groupId}`
  - メンバーの追加 `POST /api/admin/groups/{groupId}/members`
  - メンバーの外し `DELETE /api/admin/groups/{groupId}/members/{userId}`
  - 管理の口の認可（7つの口 × 4つの主体）
  - 同時の操作の順（グループの行の排他とメンバーの主キー）
  - HTTP の指標のパスの型 `http.server.requests`
- 構造の決まり
  - 構造の決まり（group の境界）
- role との対応（共通のパラメーターのテストにまとめる候補）

## 重複候補の要約

- 表は 26 枚、列は 307 列。`重複候補` の記述は 46 件（「重複ではない」「無し」と判断したものを含む。実際に重なりを挙げたものは 42 件）。決まりで必要なテスト（認可の表・認証の失敗・`SecretLeakIT`・性質ベース・Pg-IT）は「まとめる候補」にとどめた。
- 段3（重複を消す）で、下の 1・2 と、漏れの確かめの INFO の回（`GroupUniqueViolationSecretLeakIT#infoLevel`。残す側は同じクラスの TRACE の回で、本体にログの水準で分かれる経路は無い）を消した。表から外した列は 3 列で、今は 26 枚の表・304 列。列の番号は振り直していない。3・4 は消せる組か（片方がもう片方の IN・OU を含むか）を確かめたが、どちらも含まないため残した（まとめる候補のまま。作成の表と名前の変更の表の変換メモ）。
- 段4（重複をまとめる）で、同じ文脈と同じ準備を持つクラスを1つにした。`GroupSecretLeakIT` と `GroupUniqueViolationSecretLeakIT` を `GroupSecretLeakIT` の組（`Members`・`UniqueViolation`）に、`GroupConflictAuditIT` を `GroupNameConflictIT` の組 `Audit` にまとめ（Spring のテストの文脈の起動が4回から2回になった）、重なりの起こし方を `GroupNameConflictIT` の2つの補助（待たない違反・名前の鍵の待ちの上限切れ）に寄せた。`GroupConnectionUsageIT` は、role と写していた準備（起動の決まり文句と内部DB の一時ディレクトリ・要求を1つ送って最大を返す補助）を `AuthApiSpringBootTest` と `common/testsupport/ConnectionHoldRecorder#held` に寄せた。流れるケースの数と確かめは変えていない（列は消していない）。ほかの「まとめる候補」は、共通の決まりのまとめ方に当たらないため、各表の変換メモに「残した（まとめない）」と理由を書いた。
- 段4で、別の担当が問題の種類の表を扱った。機能をまたいで同じ形の確かめ（文言・一覧が `all()` と同じ・登録の表に重ならずに集まる）の3列をルートのパッケージの `ProblemTypeCatalogsTest` の group の行にまとめ、同じ一覧を2回登録したときの重なりの拒否（`GroupProblemTypeCatalogTest#duplicateIsRefused`）は common の `ProblemTypeRegistryTest` が同じ分岐を確かめるため消した（1 列を外し、今は 26 枚の表・303 列）。3巡目 層の重なりで common の `ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails` を消したため、重なりの拒否は今は `ProblemTypeDuplicateStartupIT` が受け持つ（下の問題の種類の表の変換メモ）。
- 2巡目 段3（テストの見直し）で、同じ入力を応答・監査・接続の数・ログに分けて別のクラスで起こしていた `GroupConnectionUsageIT`・`GroupBusyLogIT` を、入力ごとに1つのテストで確かめる形にした（role の `RoleConnectionUsageIT`・`RoleBusyLogTraceIT` と同じ見直し）。違反の経路と名前の鍵の上限切れは `GroupNameConflictIT.Audit` の同じ入力のテストへ、行を持たれた削除とメンバーの主キーの上限切れは `GroupConcurrencyIT` へ、成功・読み取り・同じ名前の拒否の接続の数は `GroupAdminApiIT` へ移した（Spring のテストの文脈の起動が2回減った）。表から外した列は 4 列で、今は 26 枚の表・299 列。表明は移した先のテストにすべて残した（各表の変換メモの「まとめた（2巡目 段3）」）。あわせて、GroupName の単体テストと性質ベースのテストの確かめを、role と共通の抽象テスト（`role/testsupport/AbstractEntityNameTest`・`AbstractEntityNamePropertyTest`）に寄せた（GroupName の表の変換メモ）。
- 3巡目 伏せ字（本体の型ごとの toString の上書きを外し、追跡の引数と戻り値を宣言の型で一律に伏せる形にした。機能ごとの `*SecretLeakIT` は `ApplicationSecretLeakIT` にまとめた）で、文字列の形（伏せ字）の表明を消した（GroupMember の表の C01 は名前を変え、GroupAdminService（一覧と詳細の読み取り）の表の C05 は OU-1.5 を外した）。`GroupSecretLeakIT` を消し、「ログと応答への個人の値の漏れ（TRACE）」の表（1 列）を外した。その主な流れは `ApplicationSecretLeakIT#groupMembers`（architecture.md の「アプリ全体の漏えいの防止」の表）が受け持つ（もとの組 `Members` にあって移していない確かめは、応答の本文に `consecutiveFailures` が無いことと、監査の行に2人目のメンバーの表示名が無いこと）。組 `UniqueViolation`（作成の表の C21）は `GroupNameConflictIT#createViolationLeaksNoViolationText`（作成の表の C24）へ移した。今は 25 枚の表・298 列。
- 3巡目 層の重なり（結合テストが同じ入力と結果を確かめる単体テストを消す）で、`GroupAdminServiceTest` の4件（`#invalidNames`・`#createDuplicate`・`#busyHasNoEvent`・`#renameViolation`）を消し、GroupAdminService の作成・名前の変更の表から 8 列、削除の表から 1 列、メンバーの追加と外しの表から 2 列を外した。今は 25 枚の表・287 列（前は 25 枚の表・298 列）。調べの報告で消す区分だったほかの7件（`#createSucceeds`・`#rename`・`#deleteInUse`・`#addMemberOrder`・`#removeMember`・`#list`・`#detail`）は、IT が表明しない結果（待ち合わせの口と確かめの順・確かめの順・問う口を必ず呼ぶこと・外しの監査の出来事・読み取りだけのトランザクション・メンバーを足した順）を持つため残した。理由は各表の変換メモの「消した（3巡目 層の重なり）」「残した（3巡目 層の重なり）」に書いた。
- 機能の境界の表にまとめたとき（機能の間の依存の向きの規則を `FeatureDependencyArchitectureTest` の1つの表へ移した）、構造の決まり（group の境界）の表から2列（C01・C02）を外した。今は 25 枚の表・285 列（前は 25 枚の表・287 列）。
- 同じ層で IN・OU が重なり、整理の効果がはっきりしているもの:
  1. `GroupAdminIdorApiIT#missingUsers` と `GroupAdminApiIT#memberRules`（存在しない利用者の追加）（メンバーの追加の表の C10・C04）。C10 が C04 を含む（ID の種類が多く、状態も読み直す） → 段3で C04 を消した。
  2. `GroupAdminIdorApiIT#removingOthers` と `GroupAdminApiIT#memberRules`（存在しない利用者の外し）（メンバーの外しの表の C08・C02）。C08 が C02 を含む → 段3で C02 を消した。
  3. `GroupNameConflictIT#createKeyTimeout` と `GroupConflictAuditIT#busyIsNotAudited`（作成の表の C14・C16）。同じ起こし方（`AFTER_WRITE` で止める）で同じ 409 `GROUP_BUSY` と先の側の 201。片方は行の数、片方は監査を見るだけ → 1つにまとめる候補。段4で、2つのクラスを `GroupNameConflictIT`（`GroupConflictAuditIT#busyIsNotAudited` は組 `GroupNameConflictIT.Audit`）にまとめ、起こし方を補助 `keyTimeout` に寄せた。テストは2つのまま（1つのテストにすると流れるケースの数が減るため）。
  4. `GroupNameConflictIT#renameViolationWithoutWaiting` と `GroupConflictAuditIT#renameViolationIsAuditedOnce`（名前の変更の表の C10・C12）。同じ #4 の違反を同じ起こし方で起こす → 1つにまとめる候補。段4で、2つのクラスを `GroupNameConflictIT`（`GroupConflictAuditIT#renameViolationIsAuditedOnce` は組 `GroupNameConflictIT.Audit`）にまとめ、起こし方を補助 `violation` に寄せた。テストは2つのまま。
  5. `GroupAdminApiIT#problemDetails`（存在しない詳細）と `GroupAdminIdorApiIT#missingGroups`（詳細）（一覧と詳細の表の C06・C07）。同じ 404 `GROUP_NOT_FOUND`。C06 は文言だけを残し、ID の網羅は C07 に寄せる候補。段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- そのほかの目立つもの:
  - 違反の経路 #2（同じ名前の作成の重なり）を `AFTER_CHECK` で起こすテストが4つある（`GroupNameConflictIT#createViolationWithoutWaiting`・`GroupNameConflictIT.Audit#createViolationIsAuditedOnce`・`GroupConnectionUsageIT#violation`・`GroupSecretLeakIT.UniqueViolation#traceLevel`。INFO の回は段3で消した。名前は段4の後）。OU は状態・監査・接続・漏れと分かれるが、起こし方を1つにまとめる候補。段4で、前の2つを同じクラスにまとめ、起こし方を補助 `violation` に寄せた。残りの2つは残した（まとめない）: `GroupConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。`GroupSecretLeakIT` は機能ごとの漏れの確かめのクラス（決まりで要る）で、TRACE と出力の捕まえを使う。どちらも4つのテストを1つにすると流れるケースの数が減る。2巡目 段3で `GroupConnectionUsageIT#violation` を `GroupNameConflictIT.Audit#createViolationIsAuditedOnce` にまとめ、3巡目 伏せ字で `GroupSecretLeakIT.UniqueViolation#traceLevel` を `GroupNameConflictIT#createViolationLeaksNoViolationText` へ移したため、今は `GroupNameConflictIT` の補助 `violation` で起こす3つのテスト（作成の表の C13・C15・C24）になった。3つのテストは確かめる OU（状態・監査と接続・漏れ）が分かれ、どれも相手の OU を含まないため残した。
  - 削除の行を別の接続の FOR UPDATE で持つテストが2つ（`GroupBusyLogIT#oneWarningPerBusy` のグループの行・`GroupConnectionUsageIT#rejectionAndBusy`）。段4でも残した（まとめない）: 削除の表の変換メモのとおり。
  - `StoreFailureClassifierTest#unexpected`（23514 と名前のキーの制約）と `#roleAssignmentForeignKey`（23514 とロールの割り当ての外部キー）は同じ分岐の確かめ。`#uniqueViolations`・`#foreignKeyViolations` と `#outcomes` は `classify` と `toOutcome` で同じ例外の形を2回確かめる。段4でも残した（まとめない）: StoreFailureClassifier の表の変換メモのとおり。
  - `GroupMembershipQueryIT` の有無・要約・所属・メンバーの組は、`GroupRepositoryIT#groupsOfUserAndChecks`・`#memberPairs` と同じ IN・OU をもう一段上の口で確かめる（どちらも H2 の IT）。段4でも残した（まとめない）: GroupMembershipQuery の表の変換メモのとおり。
  - `GroupProblemTypesTest#rejectionToProblemType`（`all()` に USER_NOT_FOUND が無い部分）と `GroupProblemTypeCatalogTest#returnsAll`。段4で、後者を機能をまたぐ表（ルートのパッケージの `ProblemTypeCatalogsTest`）の group の行にまとめた（問題の種類の表の変換メモを参照）。前者は group に固有の写しの確かめとして残した。
- Unit と IT・Prop の同じ組（層の価値があるもの）: GroupName の Unit と Prop、`StoreFailureClassifierTest#lockTimeoutWarnsOnce` と `GroupStoreConstraintIT#primaryKeyWaitTimesOut`、`GroupAdminServiceTest` の「1つ目を巻き戻した後の2つ目」と `GroupStoreTransactionsIT#violationRollsBackQuietly`、`GroupAdminServiceTest#list` と `GroupAdminApiIT#paging`。
- 認可の表（`GroupAdminAuthorizationApiIT` の 28 列）の管理者の列は、各口の表の成功の列と OU が重なるが、決まりで必要なため整理の対象にしない。Pg-IT（`PgGroupFlowIT`）も同じ。
- role のテストとほぼ同じ作りの表が多い（末尾の「role との対応」）。特に GroupName と RoleName は列の並びまで同じで、共通のパラメーターのテストにまとめる最も強い候補。段4でも残した（まとめない）: 名前の値・検証の結果・理由の列挙・道・code・監査の種類が機能ごとに別の型で、共通の型が無い。1つの表にするには、それらを写す部品を挟んだ機能をまたぐ共通のテスト（common に置く大きな部品）が要り、データだけが違う同じ形のテスト（共通の決まりの 1）に当たらない。

---

## domain

### GroupName（名前の検証: `GroupName.parse`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力の構成]** | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ null | | | | | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 空文字 | | | | | | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 空白だけ（半角・全角・タブ・改行） | | | | | | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 書式文字（Cf）と空白だけ | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.4.1 | 　└ 書式文字だけ | | | | | | | | | | | | ◯ | | | ◯ | ◯ | ◯ | | | | | | | | | |
| IN | IN-1.4.2 | 　└ 書式文字と空白（全角・NBSP など）の混在 | | | | | | | | | | | | | ◯ | | | | | | | | | | ◯ | | | |
| IN | IN-1.5 | └ 制御文字だけ（見える文字なし） | | | | | | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-1.6 | └ 見える文字を含む | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | | | | ◯ | | ◯ | | | | ◯ | | ◯ |
| IN | IN-1.7 | └ 材料の文字（ASCII・全角・日本語・サロゲート・小文字化で増える文字・空白・制御文字・書式文字）をランダムに並べたもの | | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | | | ◯ | |
| IN | IN-2 | **[含む文字]** | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ ASCII の文字 | ◯ | ◯ | | | | ◯ | ◯ | | | | | | | ◯ | | | | | | ◯ | | | | | | ◯ |
| IN | IN-2.2 | └ サロゲートペアの文字 | | | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2.3 | └ 日本語の文字 | | | | | ◯ | | ◯ | ◯ | | | | | | ◯ | | | | ◯ | | | | | | ◯ | | ◯ |
| IN | IN-2.4 | └ 見える文字の隣の書式文字（Cf） | | | | | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.5 | └ 内側の空白（連続を含む） | | | | | | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-2.6 | └ 内側・末尾の制御文字（改行・タブ・CR・NUL・BEL・DEL・U+2028） | | | | | | | | | | | | | | | | ◯ | | ◯ | ◯ | ◯ | | | | | | |
| IN | IN-2.7 | └ 前後の空白（半角・全角・タブ・改行） | | | | | | ◯ | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.8 | └ 書式文字と空白の並びのどこかに見える文字を1つ差し込む | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3 | **[トリムの後の長さ（コードポイント数）]** | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 64 ちょうど | ◯ | | ◯ | | ◯ | ◯ | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.2 | └ 64 未満 | | | | | | | ◯ | ◯ | | | | ◯ | ◯ | ◯ | | ◯ | | ◯ | | ◯ | | | | | | |
| IN | IN-3.3 | └ 65 以上 | | ◯ | | ◯ | | | | | | | | | | | ◯ | | | | ◯ | | | | | | | |
| IN | IN-3.4 | └ 1〜64（ランダム） | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[判定]** | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ Valid | ◯ | | ◯ | | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | | | | | | | | | | ◯ | | ◯ |
| OU | OU-1.2 | └ Invalid（INVALID_BLANK） | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | ◯ | | | | | | ◯ | | | |
| OU | OU-1.3 | └ Invalid（INVALID_TOO_LONG） | | ◯ | | ◯ | | | | | | | | | | | ◯ | | | | ◯ | | | | | | | |
| OU | OU-1.4 | └ Invalid（INVALID_CONTROL_CHARACTER） | | | | | | | | | | | | | | | | ◯ | | ◯ | | ◯ | | | | | | |
| OU | OU-2 | **[受理した値]** | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 前後の空白を除いた値になる | | | | | | ◯ | ◯ | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ 内側の空白・書式文字はそのまま残る | | | | | | | | ◯ | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.3 | └ 値の UTF-16 の長さが 128・コードポイント数が 64 | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3 | **[性質（ランダムな入力）]** | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 受理した値は前後に空白がなく、1〜64 コードポイントで、制御文字を含まない | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-3.2 | └ 受理するのは「トリム後が空でない・64 以下・制御文字なし・見えない文字だけでない」のときに限る | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-3.3 | └ 受理した値を再び parse すると同じ値とキーになる | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-3.4 | └ 値は UTF-16 で 128 以下、キーは 256 以下に収まる | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupNameTest#lengthBoundaryInCodePoints`（ASCII 64 文字） [Unit]
- C02: `GroupNameTest#lengthBoundaryInCodePoints`（ASCII 65 文字） [Unit]
- C03: `GroupNameTest#lengthBoundaryInCodePoints`（サロゲートペア 64 文字） [Unit]
- C04: `GroupNameTest#lengthBoundaryInCodePoints`（サロゲートペア 65 文字） [Unit]
- C05: `GroupNameTest#lengthBoundaryInCodePoints`（日本語1文字＋サロゲートペア 63 文字） [Unit]
- C06: `GroupNameTest#lengthAfterTrimming` [Unit] — 前後の空白を除くと 64 になる名前
- C07: `GroupNameTest#trimming`（前後の空白の3件） [Unit]
- C08: `GroupNameTest#trimming`（内側の空白の1件） [Unit]
- C09: `GroupNameTest#blankNames`（null） [Unit]
- C10: `GroupNameTest#blankNames`（空文字） [Unit]
- C11: `GroupNameTest#blankNames`（空白だけの3件） [Unit]
- C12: `GroupNameTest#invisibleOnlyNames`（書式文字だけの4つの引数） [Unit] — 同じ IN の行に当たる引数の組を1列にまとめた
- C13: `GroupNameTest#invisibleOnlyNames`（書式文字と空白の混在の3つの引数） [Unit] — 同上
- C14: `GroupNameTest#formatCharacterWithVisibleCharacter` [Unit]
- C15: `GroupNameTest#invisibleCheckOrder`（書式文字 65 個） [Unit]
- C16: `GroupNameTest#invisibleCheckOrder`（書式文字の間に BEL） [Unit]
- C17: `GroupNameTest#invisibleCheckOrder`（書式文字 64 個） [Unit]
- C18: `GroupNameTest#controlCharacters`（7 つの引数） [Unit] — 制御文字の種類だけが違い、同じ IN・OU の行に当たるため1列にまとめた
- C19: `GroupNameTest#reasonOrder`（BEL 65 個） [Unit]
- C20: `GroupNameTest#reasonOrder`（ASCII＋末尾の BEL） [Unit]
- C21: `GroupNamePropertyTest#acceptedNamesAreNormalized` [Prop]
- C22: `GroupNamePropertyTest#acceptanceMatchesTheRules` [Prop]
- C23: `GroupNamePropertyTest#invisibleOnlyNamesAreBlank`（見えない文字だけの部分） [Prop]
- C24: `GroupNamePropertyTest#invisibleOnlyNamesAreBlank`（見える文字を1つ差し込んだ部分） [Prop]
- C25: `GroupNamePropertyTest#parsingIsIdempotent` [Prop]
- C26: `GroupNamePropertyTest#valuesFitIntoTheColumns` [Prop] — サロゲートペア・ロケールで膨らむ文字・ASCII・日本語の材料

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C12・C13（Unit）と C23（Prop）は「見えない文字だけ → INVALID_BLANK」の同じ組。性質ベースのテストは決まりで必要なため、Unit 側を代表例に絞るかをまとめる候補（消す候補ではない）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C14（Unit）と C24（Prop）は「書式文字に見える文字が並ぶと受理」で同じ OU。C14 は値が保たれることも確かめるため、価値の差がある。
- 重複候補: C03（Unit）と C26（Prop）は「サロゲートペアで 64 のとき UTF-16 で 128 に収まる」が重なる。C26 はキーの長さも確かめる。
- 重複候補: C21・C22（Prop）は C01〜C20 の判定を一般化したもの。Unit 側は境界と理由の順の具体例として価値がある。
- C18 の7つの引数は、引数ごとに列を分けると同じ IN・OU の列が7つ並ぶため1列にした。
- この表は `docs/pcl/backend/role-core.md` の RoleName（名前の検証）と列の並びまで同じ（末尾の「role との対応」を参照）。
- まとめた（2巡目 段3）: `GroupNameTest`（Unit）と `GroupNamePropertyTest`（Prop）の確かめは、role の `RoleNameTest`・`RoleNameKeyPropertyTest` と型の名前のほかは同じ写しだったため、確かめの本体を共通の抽象テスト（`role/testsupport/AbstractEntityNameTest`・`AbstractEntityNamePropertyTest`。型ごとの口は `role/testsupport/EntityNameType`）に寄せ、`GroupNameTest`・`GroupNamePropertyTest` はこのクラスの名前の値の型を渡して同じ確かめを流す形にした。本体の名前の値の型は変えていない。テストのメソッドの名前・説明文・入力の値・表明は抽象テストにそのまま残し、両方の型で流す（性質ベースのテストも両方の型で残す）ため、この表の列と対応表はそのまま。

### GroupName（キーと同値: `key`・`sameAs`・`equals`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[比べる名前の組]** | | | | | | | | | |
| IN | IN-1.1 | └ ASCII の大文字と小文字だけが違う | ◯ | | | | | ◯ | | | |
| IN | IN-1.2 | └ 前後の空白だけが違う | ◯ | | | | ◯ | | ◯ | | |
| IN | IN-1.3 | └ 全角の英字と半角の英字 | | ◯ | | | | | | | |
| IN | IN-1.4 | └ 日本語の名前 | | | ◯ | | | | ◯ | ◯ | |
| IN | IN-1.5 | └ ロケールで小文字が変わる文字（I・İ） | | | | ◯ | | | | | |
| IN | IN-1.6 | └ 中身が違う名前 | | | | | | | | ◯ | |
| IN | IN-1.7 | └ 大文字と小文字だけが違う（全角・日本語・サロゲートを含むランダム） | | | | | | | | | ◯ |
| IN | IN-2 | **[操作]** | | | | | | | | | |
| IN | IN-2.1 | └ `key()` | ◯ | ◯ | ◯ | ◯ | | | | | ◯ |
| IN | IN-2.2 | └ `sameAs(文字列)` | | | | | ◯ | ◯ | | | |
| IN | IN-2.3 | └ `equals`・`hashCode`・`toString` | | | | | | | ◯ | ◯ | |
| OU | OU-1 | **[キー]** | | | | | | | | | |
| OU | OU-1.1 | └ 同じキーになる | ◯ | | | | | | | | ◯ |
| OU | OU-1.2 | └ 違うキーになる（全角の小文字のキー） | | ◯ | | | | | | | |
| OU | OU-1.3 | └ ロケールに依らない小文字になる | | | | ◯ | | | | | |
| OU | OU-1.4 | └ 日本語はそのままキーになる | | | ◯ | | | | | | |
| OU | OU-2 | **[sameAs]** | | | | | | | | | |
| OU | OU-2.1 | └ 文字どおり同じ（前後の空白を除いて）なら true | | | | | ◯ | | | | |
| OU | OU-2.2 | └ 大文字と小文字だけの違いは false（名前の変更として扱う） | | | | | | ◯ | | | |
| OU | OU-3 | **[同値]** | | | | | | | | | |
| OU | OU-3.1 | └ 等しく、hashCode も同じ | | | | | | | ◯ | | |
| OU | OU-3.2 | └ 等しくない | | | | | | | | ◯ | |
| OU | OU-3.3 | └ toString は値 | | | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01: `GroupNameTest#keyIgnoresCaseOnly`（ASCII の大文字・小文字・前後の空白） [Unit]
- C02: `GroupNameTest#keyIgnoresCaseOnly`（全角の英字） [Unit]
- C03: `GroupNameTest#keyIgnoresCaseOnly`（日本語） [Unit]
- C04: `GroupNameTest#keyIsLocaleIndependent` [Unit]
- C05: `GroupNameTest#sameAs`（同じ文字・前後の空白だけ違う） [Unit]
- C06: `GroupNameTest#sameAs`（大文字だけ違う） [Unit]
- C07: `GroupNameTest#valueSemantics`（等しい） [Unit]
- C08: `GroupNameTest#valueSemantics`（等しくない） [Unit]
- C09: `GroupNamePropertyTest#caseOnlyDifferenceSharesTheKey` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01（Unit）と C09（Prop）は「大文字と小文字だけの違いは同じキー」。C09 は日本語・全角・サロゲートも含めて一般化している。性質ベースのテストは決まりで必要なため、まとめる候補（Unit 側を代表例に絞る）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- role の RoleName にある「全角は別のキー」の性質ベースのテスト（`RoleNameKeyPropertyTest#fullWidthIsAnotherKey`）に当たるものは group には無い。C02 の Unit だけで確かめている。
- まとめた（2巡目 段3）: `GroupNameTest`（Unit）と `GroupNamePropertyTest`（Prop）の確かめは、role の `RoleNameTest`・`RoleNameKeyPropertyTest` と型の名前のほかは同じ写しだったため、確かめの本体を共通の抽象テスト（`role/testsupport/AbstractEntityNameTest`・`AbstractEntityNamePropertyTest`。型ごとの口は `role/testsupport/EntityNameType`）に寄せ、`GroupNameTest`・`GroupNamePropertyTest` はこのクラスの名前の値の型を渡して同じ確かめを流す形にした。本体の名前の値の型は変えていない。テストのメソッドの名前・説明文・入力の値・表明は抽象テストにそのまま残し、両方の型で流す（性質ベースのテストも両方の型で残す）ため、この表の列と対応表はそのまま。

### GroupProblemTypes・GroupProblemTypeCatalog（問題の種類と拒否の理由）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | |
| IN | IN-1.1 | └ `GroupProblemTypes.all()` を読む | ◯ | | ◯ | | | ◯ | | |
| IN | IN-1.2 | └ `GroupProblemTypes.of(拒否の理由)` | | ◯ | ◯ | | | | | |
| IN | IN-1.3 | └ `GroupProblemTypes.of(null)` | | | | ◯ | | | | |
| IN | IN-1.4 | └ `GroupRejection#auditFailure()` | | | | | ◯ | | | |
| IN | IN-1.5 | └ `GroupProblemTypeCatalog#problemTypes()`（機能をまたぐ表の group の行） | | | | | | | ◯ | |
| IN | IN-1.6 | └ 共通とすべての機能の一覧（アプリの起動時と同じ。UserAccount・GroupManagement を含む）を登録の表に渡す | | | | | | | | ◯ |
| OU | OU-1 | **[code と状態コード]** | | | | | | | | |
| OU | OU-1.1 | └ GROUP_NOT_FOUND は 404、ほかの4つ（NAME_DUPLICATE・IN_USE・NO_CHANGE・BUSY）は 409、この順 | ◯ | | | | | | | |
| OU | OU-2 | **[拒否の理由から問題の種類]** | | | | | | | | |
| OU | OU-2.1 | └ 理由ごとに1つの種類（USER_NOT_FOUND は UserAccount の定義を使い回す） | | ◯ | | | | | | |
| OU | OU-2.2 | └ 理由と種類が1対1で重ならず、GROUP_BUSY には写らない | | | ◯ | | | | | |
| OU | OU-2.3 | └ `all()`（と一覧）に USER_NOT_FOUND を重ねて持たない | | | ◯ | | | | | ◯ |
| OU | OU-2.4 | └ NullPointerException | | | | ◯ | | | | |
| OU | OU-3 | **[拒否の理由から監査の失敗の理由]** | | | | | | | | |
| OU | OU-3.1 | └ 理由ごとに1つ、監査の失敗の理由のすべてを過不足なく覆う | | | | | ◯ | | | |
| OU | OU-4 | **[文言]** | | | | | | | | |
| OU | OU-4.1 | └ 題・説明・直し方が日本語と英語の両方にあり、値の差し込み（`{`・`%s`・`@`）を含まない | | | | | | ◯ | | |
| OU | OU-5 | **[起動時の一覧]** | | | | | | | | |
| OU | OU-5.1 | └ `all()` と同じ並び | | | | | | | ◯ | |
| OU | OU-5.2 | └ 登録の表が例外にならず（ほかの一覧と code・slug が重ならない）、GroupManagement の5種類（GROUP_BUSY・GROUP_NOT_FOUND を含む）を code と slug で引ける（USER_NOT_FOUND は同じ登録の表で user の行が引く） | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupProblemTypesTest#codeAndStatus` [Unit]
- C02: `GroupProblemTypesTest#rejectionToProblemType`（理由ごとの写し） [Unit]
- C03: `GroupProblemTypesTest#rejectionToProblemType`（重ならない・BUSY に写らない・`all()` に USER_NOT_FOUND が無い） [Unit]
- C04: `GroupProblemTypesTest#rejectionToProblemType`（null） [Unit]
- C05: `GroupProblemTypesTest#rejectionToAuditFailure` [Unit]
- C06: `ProblemTypeCatalogsTest#textsInBothLanguages`（group） [Unit]
- C07: `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（group） [Unit]
- C08: `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（group） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C09（`GroupProblemTypeCatalogTest#duplicateIsRefused`）と、それだけが ◯ を持っていた行 IN-1.7（GroupManagement の一覧を2回登録の表に渡す）・OU-5.3（重なりで IllegalStateException（code を示す））（残す側は `ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails`（common.md の登録簿の表））。本体の `ProblemTypeRegistry` は、どの一覧の種類でも同じ `putIfAbsent` の分岐で code と slug の重なりを集めて IllegalStateException を投げ、重なった値を示す。同じ一覧を2回渡すと code と slug の両方が重なり、残す側も code と slug の両方が重なる入力で同じ分岐を通り、例外の型と重なった値の名指しを確かめる（段4の依頼で「重複の登録を拒む」は common の側が受け持つと挙げられたもの）。3巡目 層の重なりで、残す側だった `ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails` を消した。今は `ProblemTypeDuplicateStartupIT#duplicateCodeStopsStartup`・`#duplicateSlugStopsStartup`（common.md の登録簿の表の C08・C09）が受け持つ。どちらも、起動の時に重なる code（2つの一覧が同じ code を持つときは slug も重なる）で起動が止まり、根の原因が IllegalStateException で、重なった code（と slug）を名指しすることを確かめる。
- まとめた: 段4で、機能ごとに同じ形だった C06（文言）・C07（一覧が `all()` と同じ）・C08（登録の表に重ならずに集まる）を、ルートのパッケージの `ProblemTypeCatalogsTest` の3つの表（`@ParameterizedTest`。access・auth・businessdata・group・role・user・useradmin の一覧を引数の組にした）の group の行にまとめた。C08 は共通・UserAccount・GroupManagement の3つの一覧ではなく、アプリの起動時と同じすべての一覧を集めた登録の表で確かめる形になった。流れるケースの数は、C09 を消した1つのほかは変わらない。code と状態コードの組（C01）と拒否の理由の写し（C02〜C05）は group に固有の確かめとして `GroupProblemTypesTest` に残した。
- 重複候補: C03 と C07 は「一覧に USER_NOT_FOUND を重ねて持たない」が重なっていた（同じ層）。段4の後は、一覧に USER_NOT_FOUND が無いことは C08（すべての一覧を集めた登録の表が重なりで例外にならない）で確かめ、C07 は一覧が `all()` と同じことだけを確かめる。残した（まとめない）: C03 の `all()` の部分は拒否の理由の写しのテストの中の表明で、外して絞る形は確かめる中身が減るため。
- GROUP_BUSY は拒否の理由（GroupRejection）から写らず、排他の待ちの区分から直接使う（C03）。その写しは GroupAdminServiceTest と web の IT で確かめる。3巡目 層の重なりで `GroupAdminServiceTest#busyHasNoEvent` を消したため、今は web の IT（作成の表の C14・C16、削除の表の C07、メンバーの追加の表の C11、同時の操作の順の表の C04・C05）だけが確かめる。

### GroupAuditEvent（グループの操作の監査の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ `succeeded(...)` | ◯ | | | | | | | ◯ | ◯ | ◯ | | ◯ | |
| IN | IN-1.2 | └ `failed(...)` | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | | |
| IN | IN-1.3 | └ コンストラクターで直接（成功なのに失敗の理由を持つ） | | | | | | | ◯ | | | | | | |
| IN | IN-1.4 | └ 型の記録の項目を読む（反射） | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[操作と対象]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 作成（対象のグループあり・利用者なし） | ◯ | | | | | | ◯ | | | | | | |
| IN | IN-2.2 | └ 作成の名前の重なり（対象のグループなし） | | ◯ | | | | | | | | | | | |
| IN | IN-2.3 | └ メンバーの追加（対象の利用者あり） | | | ◯ | | ◯ | | | | | | | | |
| IN | IN-2.4 | └ 削除（C04・C06 は存在しないグループの ID） | | | | ◯ | | ◯ | | | | ◯ | ◯ | | |
| IN | IN-2.5 | └ 名前の変更に対象の利用者を渡す | | | | | | | | ◯ | | | | | |
| IN | IN-2.6 | └ メンバーの外しに対象の利用者を渡さない | | | | | | | | | ◯ | | | | |
| IN | IN-2.7 | └ 操作が null | | | | | | | | | | | | ◯ | |
| IN | IN-3 | **[失敗の理由と detail]** | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 名前の detail | ◯ | ◯ | | | | ◯ | ◯ | ◯ | | | ◯ | ◯ | |
| IN | IN-3.2 | └ メンバーの detail | | | ◯ | | | | | | ◯ | | | | |
| IN | IN-3.3 | └ detail なし | | | | ◯ | ◯ | | | | | ◯ | | | |
| IN | IN-3.4 | └ GROUP_NOT_FOUND に detail を渡す | | | | | | ◯ | | | | | | | |
| IN | IN-3.5 | └ 失敗の理由が null | | | | | | | | | | | ◯ | | |
| OU | OU-1 | **[保つ値]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 操作・操作した人・対象・成功・detail・時刻・送信元・UA・トレースを保ち、失敗の理由は null | ◯ | | | | | | | | | | | | |
| OU | OU-1.2 | └ 失敗・理由を保ち、対象のグループは null | | ◯ | | | | | | | | | | | |
| OU | OU-1.3 | └ 対象の利用者と detail を保つ | | | ◯ | | | | | | | | | | |
| OU | OU-1.4 | └ 要求された ID を保ち、detail は null | | | | ◯ | ◯ | | | | | | | | |
| OU | OU-2 | **[拒否]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ IllegalArgumentException | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| OU | OU-2.2 | └ NullPointerException | | | | | | | | | | | ◯ | ◯ | |
| OU | OU-3 | **[型の形]** | | | | | | | | | | | | | |
| OU | OU-3.1 | └ メールアドレス・表示名・パスワード・トークン・ハッシュの項目を持たない | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupAuditEventTest#success` [Unit]
- C02: `GroupAuditEventTest#rejection`（作成の名前の重なり） [Unit]
- C03: `GroupAuditEventTest#rejection`（メンバーの追加の NO_CHANGE） [Unit]
- C04: `GroupAuditEventTest#missingTargetsHaveNoDetail`（グループが無い） [Unit]
- C05: `GroupAuditEventTest#missingTargetsHaveNoDetail`（利用者が無い） [Unit]
- C06: `GroupAuditEventTest#missingTargetsHaveNoDetail`（無いグループに detail を渡す） [Unit]
- C07: `GroupAuditEventTest#inconsistentCombinations`（成功なのに失敗の理由） [Unit]
- C08: `GroupAuditEventTest#inconsistentCombinations`（名前の変更に対象の利用者） [Unit]
- C09: `GroupAuditEventTest#inconsistentCombinations`（メンバーの外しに対象の利用者なし） [Unit]
- C10: `GroupAuditEventTest#inconsistentCombinations`（成功に detail なし） [Unit]
- C11: `GroupAuditEventTest#inconsistentCombinations`（失敗の理由が null） [Unit]
- C12: `GroupAuditEventTest#inconsistentCombinations`（操作が null） [Unit]
- C13: `GroupAuditEventTest#noPersonalOrSecretComponents` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（どの列も別の組み合わせ）。

### GroupAuditDetail（監査の detail の型）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | |
| IN | IN-1.1 | └ 許された下位の型を読む（反射） | ◯ | ◯ | | | | | | | | |
| IN | IN-1.2 | └ 値を入れて作る | | | ◯ | | | | | | | |
| IN | IN-1.3 | └ 名前が null | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-1.4 | └ 数が負 | | | | | | | | | ◯ | ◯ |
| IN | IN-2 | **[型]** | | | | | | | | | | |
| IN | IN-2.1 | └ Name | | | ◯ | ◯ | | | | | | |
| IN | IN-2.2 | └ Rename（前・後） | | | ◯ | | ◯ | ◯ | | | | |
| IN | IN-2.3 | └ Membership | | | ◯ | | | | ◯ | | | |
| IN | IN-2.4 | └ InUse（メンバーの数・割り当てのロールの数） | | | ◯ | | | | | ◯ | ◯ | ◯ |
| OU | OU-1 | **[型の形]** | | | | | | | | | | |
| OU | OU-1.1 | └ 下位の型は Name・Rename・Membership・InUse の4つだけ | ◯ | | | | | | | | | |
| OU | OU-1.2 | └ 項目は決めたキー（名前と数）だけ | | ◯ | | | | | | | | |
| OU | OU-2 | **[値]** | | | | | | | | | | |
| OU | OU-2.1 | └ 渡した値を保つ（0 の数を含む） | | | ◯ | | | | | | | |
| OU | OU-2.2 | └ NullPointerException | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| OU | OU-2.3 | └ IllegalArgumentException | | | | | | | | | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupAuditDetailTest#fourShapes` [Unit]
- C02: `GroupAuditDetailTest#decidedKeysOnly` [Unit]
- C03: `GroupAuditDetailTest#values` [Unit]
- C04: `GroupAuditDetailTest#invalidValues`（Name の null） [Unit]
- C05: `GroupAuditDetailTest#invalidValues`（Rename の後が null） [Unit]
- C06: `GroupAuditDetailTest#invalidValues`（Rename の前が null） [Unit]
- C07: `GroupAuditDetailTest#invalidValues`（Membership の null） [Unit]
- C08: `GroupAuditDetailTest#invalidValues`（InUse の名前が null） [Unit]
- C09: `GroupAuditDetailTest#invalidValues`（メンバーの数が負） [Unit]
- C10: `GroupAuditDetailTest#invalidValues`（ロールの数が負） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 と C06 は Rename の前と後の null で、同じ層・同じ OU。同じ検査の対称の2件のため、残しても負担は小さい。

### GroupMember・Group・GroupMembership（詳細のメンバーと表のエンティティ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** | | | | | | | |
| IN | IN-1.1 | └ GroupMember（メンバー1人分） | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-1.2 | └ Group（新しいグループ） | | | | | ◯ | | |
| IN | IN-1.3 | └ Group の名前の変更 | | | | | | ◯ | |
| IN | IN-1.4 | └ GroupMembership・GroupMembershipId | | | | | | | ◯ |
| IN | IN-2 | **[入力]** | | | | | | | |
| IN | IN-2.1 | └ すべての値がある（利用停止中） | ◯ | | | | | | |
| IN | IN-2.2 | └ 表示名が null | | ◯ | | | | | |
| IN | IN-2.3 | └ メールアドレスが null | | | ◯ | | | | |
| IN | IN-2.4 | └ 追加の時刻が null | | | | ◯ | | | |
| IN | IN-2.5 | └ 前後に空白のある名前（GroupName 経由） | | | | | ◯ | | |
| IN | IN-2.6 | └ 後の時刻と日本語の名前 | | | | | | ◯ | |
| OU | OU-1 | **[GroupMember]** | | | | | | | |
| OU | OU-1.1 | └ 値を読み出せる（表示名とメールアドレスを保つ） | ◯ | | | | | | |
| OU | OU-1.2 | └ NullPointerException | | ◯ | ◯ | ◯ | | | |
| OU | OU-2 | **[Group]** | | | | | | | |
| OU | OU-2.1 | └ ID は null、名前とキーは GroupName から、作成と更新は同じ時刻 | | | | | ◯ | | |
| OU | OU-2.2 | └ 名前・キー・更新の時刻が変わり、作成の時刻は変わらない | | | | | | ◯ | |
| OU | OU-3 | **[GroupMembership]** | | | | | | | |
| OU | OU-3.1 | └ グループ・利用者・追加の時刻を保ち、ID は値で等しい | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupMemberTest#keepsDisplayNameAndEmail` [Unit]（3巡目 伏せ字で、もとの `#stringFormIsRedacted` の名前を変え、文字列の形の表明を消した。`@DisplayName` は「a member keeps the display name and the email address」）
- C02: `GroupMemberTest#requiredValues`（表示名） [Unit]
- C03: `GroupMemberTest#requiredValues`（メールアドレス） [Unit]
- C04: `GroupMemberTest#requiredValues`（追加の時刻） [Unit]
- C05: `GroupMemberTest#newGroup` [Unit]
- C06: `GroupMemberTest#rename` [Unit]
- C07: `GroupMemberTest#membership` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 直した（3巡目 伏せ字）: 本体の型ごとの toString の上書きを外したため、C01 の文字列の形の表明（利用者の ID と停止の印を出し、表示名とメールアドレスを伏せる）を消した。OU-1.1 は値を読み出せることだけになった。ログに個人の値が出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT#groupMembers`（architecture.md の「アプリ全体の漏えいの防止」の表）が受け持つ。
- 重複候補: 無し（3巡目 伏せ字の前は、C01 の文字列の形の確かめが `GroupSecretLeakIT` と目的が重なっていた。どちらも消した）。
- C05 の名前とキーの正規化は GroupName の表の C07・C01 と重なるが、ここでは GroupName をエンティティへ渡す経路を確かめる。

## repository

### GroupRepository・GroupMemberRepository（グループとメンバーの表の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ `findPage`・`countAll`（一覧の1ページ） | ◯ | ◯ | | | | | | | | | | | |
| IN | IN-1.2 | └ `countByGroups`・`countByGroup`（メンバーの数） | | | ◯ | ◯ | | | | | | | | | |
| IN | IN-1.3 | └ `findMembers`（詳細のメンバー） | | | | | ◯ | | | | | | | | |
| IN | IN-1.4 | └ `findView`（1件の読み取り） | | | | | | ◯ | | | | | | | |
| IN | IN-1.5 | └ `findGroupIdsOfUser`（利用者の所属） | | | | | | | ◯ | | | | | | |
| IN | IN-1.6 | └ `isMember`・`existsGroup`（有無の確かめ） | | | | | | | | ◯ | | | | | |
| IN | IN-1.7 | └ `findViews`（複数の読み取り） | | | | | | | | | ◯ | | | | |
| IN | IN-1.8 | └ `findMemberPairs`（グループと利用者の組） | | | | | | | | | | ◯ | | | |
| IN | IN-1.9 | └ `findIdByNameKey`（名前のキーで引く） | | | | | | | | | | | ◯ | ◯ | |
| IN | IN-1.10 | └ 内部DB の索引の定義を読む | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[データ]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 名前の順と ID の順が違う3つのグループ | ◯ | | | | | | | | | | | | |
| IN | IN-2.2 | └ ページの大きさ 2 | | ◯ | | | | | | | | | | | |
| IN | IN-2.3 | └ メンバー 3 人・1 人・0 人のグループ | | | ◯ | | | | | | | | | | |
| IN | IN-2.4 | └ メンバー 0 人のグループ | | | | ◯ | | | | | | ◯ | | | |
| IN | IN-2.5 | └ 追加の時刻が同じメンバーを含む | | | | | ◯ | | | | | | | | |
| IN | IN-2.6 | └ 存在しない ID（グループ・利用者） | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-2.7 | └ 小文字にしたキー | | | | | | | | | | | ◯ | | |
| IN | IN-2.8 | └ 元の大文字を含む名前（キーでない） | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[一覧]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ ID の順に並び、件数がすべての数と一致 | ◯ | | | | | | | | | | | | |
| OU | OU-1.2 | └ ページの大きさの件数を ID の順で返す | | ◯ | | | | | | | | | | | |
| OU | OU-2 | **[数]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 指定したグループの数を返し、メンバーの無いグループは行が無い | | | ◯ | | | | | | | | | | |
| OU | OU-2.2 | └ 1 つのグループの数（0 を含む） | | | ◯ | ◯ | | | | | | | | | |
| OU | OU-3 | **[詳細]** | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 追加の時刻の順、同じ時刻は利用者の ID の順、時刻を保つ | | | | | ◯ | | | | | | | | |
| OU | OU-3.2 | └ 有れば1件、無ければ空 | | | | | | ◯ | | | | | | | |
| OU | OU-4 | **[所属と有無]** | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 所属するグループの ID を ID の順に返し、無い利用者は空 | | | | | | | ◯ | | | | | | |
| OU | OU-4.2 | └ 有れば true、無ければ false | | | | | | | | ◯ | | | | | |
| OU | OU-4.3 | └ 有るものだけを ID の順に返す | | | | | | | | | ◯ | | | | |
| OU | OU-4.4 | └ 無いグループを除き、メンバーの無いグループは利用者なしの1行、メンバーは利用者の ID の順 | | | | | | | | | | ◯ | | | |
| OU | OU-5 | **[名前のキーと索引]** | | | | | | | | | | | | | |
| OU | OU-5.1 | └ キーが一致するグループの ID を返す | | | | | | | | | | | ◯ | | |
| OU | OU-5.2 | └ 空（名前そのものでは引けない） | | | | | | | | | | | | ◯ | |
| OU | OU-5.3 | └ `group_members.user_id` の索引がある | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupRepositoryIT#pageInIdOrder`（すべての件数のページ） [IT]
- C02: `GroupRepositoryIT#pageInIdOrder`（大きさ 2 のページ） [IT]
- C03: `GroupRepositoryIT#memberCounts`（`countByGroups` と `countByGroup` の 3） [IT]
- C04: `GroupRepositoryIT#memberCounts`（`countByGroup` の 0） [IT]
- C05: `GroupRepositoryIT#detailOrder`（メンバーの順） [IT]
- C06: `GroupRepositoryIT#detailOrder`（`findView` の有る・無い） [IT]
- C07: `GroupRepositoryIT#groupsOfUserAndChecks`（所属） [IT]
- C08: `GroupRepositoryIT#groupsOfUserAndChecks`（`isMember`・`existsGroup`） [IT]
- C09: `GroupRepositoryIT#groupsOfUserAndChecks`（`findViews`） [IT]
- C10: `GroupRepositoryIT#memberPairs` [IT]
- C11: `GroupRepositoryIT#nameKeyAndIndex`（キーで引く） [IT]
- C12: `GroupRepositoryIT#nameKeyAndIndex`（名前そのもので引く） [IT]
- C13: `GroupRepositoryIT#nameKeyAndIndex`（索引） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ表の中では無い。一覧の ID の順（C01）とメンバーの順（C05）は、API の一覧・詳細の表（`GroupAdminApiIT`）でも確かめる。API の側は応答の形まで見るため、層の価値が違う。
- C06・C07・C08・C09・C10 の「存在しない ID」は、それぞれ別の口の確かめで、同じ IN の行を使うが OU は別。

## store

### GroupStore（グループの排他・作成・名前の変更・メンバーの書き込み・削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ口]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ `insertMember`（メンバーの追加） | ◯ | ◯ | | ◯ | | | ◯ | | | | | |
| IN | IN-1.2 | └ `deleteMember`（メンバーの外し） | | | | | | | | ◯ | ◯ | | | |
| IN | IN-1.3 | └ `insertGroup`（作成） | | | | | ◯ | | ◯ | | | | | |
| IN | IN-1.4 | └ `lockGroup` の後に `renameGroup` | | | | | | | | | | ◯ | | |
| IN | IN-1.5 | └ `lockGroup` の後に `deleteGroup` | | | ◯ | | | | | | | | ◯ | ◯ |
| IN | IN-1.6 | └ `lockGroup` だけ | | | | | | ◯ | | | | | | |
| IN | IN-2 | **[先にある状態（グループの行を排他しない書き込み）]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ 同じメンバーが確定済み | ◯ | | | | | | | | | | | |
| IN | IN-2.2 | └ 同じメンバーを別のトランザクションが未確定のまま持つ | | ◯ | | | | | | | | | | |
| IN | IN-2.3 | └ メンバーが確定済み（削除の外部キー） | | | ◯ | | | | | | | | | |
| IN | IN-2.4 | └ グループが確定済みで消えている（追加の外部キー） | | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ 大文字と小文字だけ違う名前のキーが確定済み | | | | | ◯ | | | | | | | |
| IN | IN-2.6 | └ グループが存在しない（最大の ID・0） | | | | | | ◯ | | | | | | |
| IN | IN-2.7 | └ ロールの割り当て（group_role_assignments）が確定済み | | | | | | | | | | | | ◯ |
| IN | IN-2.8 | └ ぶつかる行が無い（通常の経路） | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-2.9 | └ 外すメンバーが既に無い | | | | | | | | | ◯ | | | |
| OU | OU-1 | **[結果の型]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ Done（値・true・false・null を含む） | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | |
| OU | OU-1.2 | └ AlreadyMember | ◯ | | | | | | | | | | | |
| OU | OU-1.3 | └ Busy（GROUP_MEMBER_KEY） | | ◯ | | | | | | | | | | |
| OU | OU-1.4 | └ Referenced | | | ◯ | ◯ | | | | | | | | ◯ |
| OU | OU-1.5 | └ NameTaken | | | | | ◯ | | | | | | | |
| OU | OU-1.6 | └ GroupMissing | | | | | | ◯ | | | | | | |
| OU | OU-2 | **[事後の行]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ メンバーの行が 1 のまま（増えない） | ◯ | | | | | | | | | | | |
| OU | OU-2.2 | └ メンバーの行が 0 | | ◯ | | ◯ | | | | | | | | |
| OU | OU-2.3 | └ グループの行とメンバーの行が残る | | | ◯ | | | | | | | | | |
| OU | OU-2.4 | └ 同じキーのグループの行が 1 のまま | | | | | ◯ | | | | | | | |
| OU | OU-2.5 | └ 名前が変わる | | | | | | | | | | ◯ | | |
| OU | OU-2.6 | └ グループの行が 0 | | | | | | | | | | | ◯ | |
| OU | OU-2.7 | └ グループの行とロールの割り当ての行が残る | | | | | | | | | | | | ◯ |
| OU | OU-3 | **[ログ]** | | | | | | | | | | | | |
| OU | OU-3.1 | └ WARN が1件で、例外を渡さず、`lockKind=GROUP_MEMBER_KEY` を持つ | | ◯ | | | | | | | | | | |

#### 2. 列とテストの対応表
- C01: `GroupStoreConstraintIT#primaryKeyViolationWithoutWaiting` [IT]
- C02: `GroupStoreConstraintIT#primaryKeyWaitTimesOut` [IT] — 別の接続で未確定の挿入を持ち、H2 の待ちの上限で切らせる
- C03: `GroupStoreConstraintIT#foreignKeyOnDelete` [IT]
- C04: `GroupStoreConstraintIT#foreignKeyOnAdd` [IT]
- C05: `GroupStoreConstraintIT#nameKeyViolation` [IT]
- C06: `GroupStoreConstraintIT#normalPath`（存在しないグループの排他の2件） [IT]
- C07: `GroupStoreConstraintIT#normalPath`（作成とメンバーの追加） [IT] — C07〜C11 は前の段の結果を引き継ぐ一連の流れだが、呼ぶ口ごとに確かめが独立するため列を分けた
- C08: `GroupStoreConstraintIT#normalPath`（メンバーの外し: 有る） [IT]
- C09: `GroupStoreConstraintIT#normalPath`（メンバーの外し: もう無い） [IT]
- C10: `GroupStoreConstraintIT#normalPath`（名前の変更） [IT]
- C11: `GroupStoreConstraintIT#normalPath`（削除） [IT]
- C12: `GroupStoreConstraintIT#roleAssignmentForeignKeyOnDelete` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C12 は「削除が外部キーで Referenced になり行が残る」で OU の型が同じ（参照の元がメンバーかロールの割り当てかだけが違う）。外部キーが別の制約のため、どちらも残す価値がある。区分の単体テスト（StoreFailureClassifier の C07・C08 と C14・C15）とも同じ組で、IT は実際の H2 の文の形を確かめる。
- 重複候補: C02 は StoreFailureClassifier の C16（上限切れ → Busy と WARN 1件）と同じ OU。IT は実際の H2 の待ちの上限を確かめるため層の価値がある。
- C07〜C11 の通常の経路は、service と API の IT でも毎回通る経路のため、API の IT と重なる。ただし store の口を直接呼ぶ確かめとしては、この1本だけ。
- この表は role の `RoleStoreConstraintIT`（`docs/pcl/backend/role-core.md` の RoleStore（ロールの排他・作成・名前の変更・権限の書き込み・削除））と同じ作りで、主キー・外部キー・名前のキーの違反を「待たない違反」と「未確定の保持の上限切れ」で作る。

### StoreFailureClassifier（排他と書き込みの例外の区分）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ `classify` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | | | |
| IN | IN-1.2 | └ `toOutcome` | | | | | | | | | | | | | | | | ◯ | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[例外の形]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 排他の上限切れ | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1.1 | 　└ LockTimeoutException（H2 の HYT00・50200） | ◯ | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.1.2 | 　└ PersistenceException に包まれた H2 の上限切れの code だけ | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1.3 | 　└ デッドロック（40001） | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 一意の違反（23505） | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.2.1 | 　└ 名前のキーの制約（名前あり） | | | | ◯ | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-2.2.2 | 　└ 名前のキーの制約（Hibernate が名前を取り出せず、文の中の名前で見分ける） | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-2.2.3 | 　└ メンバーの主キーの制約（名前あり・別名の主キー） | | | | | | ◯ | | | | | | | | | | | | | ◯ | | |
| IN | IN-2.2.4 | 　└ 名前のキーの違反を待った後の flush の失敗で包んだもの | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.2.5 | 　└ ほかの表の一意の制約（利用者のメールアドレス） | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-2.3 | └ 外部キーの違反 | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.3.1 | 　└ メンバーからグループへの外部キー（削除の形 23503） | | | | | | | ◯ | | | | | | | | | | | | | ◯ | |
| IN | IN-2.3.2 | 　└ メンバーからグループへの外部キー（挿入の形 23506） | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.3.3 | 　└ メンバーから利用者への外部キー | | | | | | | | | ◯ | | | | | | | | | | | | ◯ |
| IN | IN-2.3.4 | 　└ ロールの割り当てからグループへの外部キー（名前あり・名前なし） | | | | | | | | | | | | | | ◯ | ◯ | | | | | | |
| IN | IN-2.4 | └ 違反の種類でない SQLState（23514）に制約の名前 | | | | | | | | | | | ◯ | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ ほかの例外 | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3 | **[文に行の値を含む]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 名前のキー・ID を含む | | | | | | | | | | | | | | | | ◯ | | | | | ◯ |
| OU | OU-1 | **[区分]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ LOCK_TIMEOUT | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ NAME_TAKEN | | | | ◯ | ◯ | | | | | | | | | | | | ◯ | | | | |
| OU | OU-1.3 | └ ALREADY_MEMBER | | | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ REFERENCED | | | | | | | ◯ | ◯ | | | | | | ◯ | ◯ | | | | | | |
| OU | OU-1.5 | └ UNEXPECTED | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| OU | OU-2 | **[結果の型]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ NameTaken・AlreadyMember・Referenced | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | |
| OU | OU-2.2 | └ Busy（GROUP_ROW）で Done でない | | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-2.3 | └ GroupStoreUnexpectedException（元の連なりを持たず、クラスの名前だけを持ち、行の値・SQLState・制約・表の名前を含まない） | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-3 | **[ログ]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ WARN が1件で、例外を渡さず、キーは排他の種類と例外のクラスだけ、文に行の値が無い | | | | | | | | | | | | | | | | ◯ | | | | | |

#### 2. 列とテストの対応表
- C01: `StoreFailureClassifierTest#lockTimeout`（LockTimeoutException） [Unit]
- C02: `StoreFailureClassifierTest#lockTimeout`（包まれた H2 の code） [Unit]
- C03: `StoreFailureClassifierTest#lockTimeout`（40001） [Unit]
- C04: `StoreFailureClassifierTest#uniqueViolations`（名前のキー・名前あり） [Unit]
- C05: `StoreFailureClassifierTest#uniqueViolations`（名前のキー・名前なし） [Unit]
- C06: `StoreFailureClassifierTest#uniqueViolations`（メンバーの主キーの2件） [Unit] — 制約の名前の綴りが違う2件で同じ IN・OU の行に当たるため1列にした
- C07: `StoreFailureClassifierTest#foreignKeyViolations`（23503） [Unit]
- C08: `StoreFailureClassifierTest#foreignKeyViolations`（23506） [Unit]
- C09: `StoreFailureClassifierTest#unexpected`（利用者への外部キー） [Unit]
- C10: `StoreFailureClassifierTest#unexpected`（利用者のメールアドレスの一意） [Unit]
- C11: `StoreFailureClassifierTest#unexpected`（23514 に名前のキーの制約） [Unit]
- C12: `StoreFailureClassifierTest#unexpected`（ほかの例外） [Unit]
- C13: `StoreFailureClassifierTest#roleAssignmentForeignKey`（23514） [Unit]
- C14: `StoreFailureClassifierTest#roleAssignmentForeignKey`（名前あり） [Unit]
- C15: `StoreFailureClassifierTest#roleAssignmentForeignKey`（名前なし） [Unit]
- C16: `StoreFailureClassifierTest#lockTimeoutWarnsOnce` [Unit]
- C17: `StoreFailureClassifierTest#violationAfterWaiting` [Unit]
- C18: `StoreFailureClassifierTest#outcomes`（名前のキー） [Unit]
- C19: `StoreFailureClassifierTest#outcomes`（メンバーの主キー・名前なし） [Unit]
- C20: `StoreFailureClassifierTest#outcomes`（グループへの外部キー・名前なし） [Unit]
- C21: `StoreFailureClassifierTest#outcomes`（想定外） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C11 と C13 は「違反の種類でない SQLState では制約の名前があっても UNEXPECTED」で同じ IN・OU（制約が名前のキーかロールの割り当ての外部キーかだけが違う）。同じ層の同じ分岐を2回確かめる形で、片方にまとめる候補。[要確認: 区分の実装で一意と外部キーの分岐が別なら、それぞれの分岐の確かめとして残す価値がある] 段4でも残した（まとめない）: C11 は `#unexpected`、C13 は `#roleAssignmentForeignKey` の中の表明の1つで、1つのメソッドの中の表明のまとまりで、代表の1件に絞る形は共通の決まりの 4 に当たり（段4の依頼で個別に挙げたテストではない）、`@ParameterizedTest` にすると流れるケースの数が変わるため。
- 残した（まとめない）: C04 と C18、C07 と C20 は、`classify` と `toOutcome` で同じ例外の形を確かめる（`toOutcome` は `classify` の上に結果の型を作る）。C18〜C20 が C04・C07 を含む形にまとめる候補。 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C16 は GroupStore の表の C02（IT）と同じ OU（Busy と WARN 1件）。単体は例外の形を作って確かめ、IT は実際の H2 の上限切れで確かめる。
- C14・C15 は GroupStore の表の C12（IT）と同じ組（ロールの割り当ての外部キー → Referenced）。

## service

### GroupAdminService（作成・名前の変更）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | |
| IN | IN-1.1 | └ `create` | ◯ | | | | |
| IN | IN-1.2 | └ `rename` | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[名前]** | | | | | |
| IN | IN-2.4 | └ 前後に空白のある正しい名前 | ◯ | | | | |
| IN | IN-2.5 | └ 正しい名前 | | ◯ | | ◯ | |
| IN | IN-2.6 | └ 今の名前と文字どおり同じ（前後の空白だけ違う） | | | ◯ | | |
| IN | IN-2.7 | └ 今の名前と大文字と小文字だけ違う | | | | | ◯ |
| IN | IN-3 | **[状態]** | | | | | |
| IN | IN-3.1 | └ 名前のキーを持つグループが無い | ◯ | | | | |
| IN | IN-3.2 | └ ほかのグループが同じ名前のキーを持つ | | | | ◯ | |
| IN | IN-3.3 | └ 自分のグループが同じ名前のキーを持つ | | | | | ◯ |
| IN | IN-3.4 | └ グループが無い（排他で GroupMissing） | | ◯ | | | |
| IN | IN-3.5 | └ グループがあり排他できる | | | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** | | | | | |
| OU | OU-1.2 | └ Created（ID・トリムした名前・作成と更新の時刻） | ◯ | | | | |
| OU | OU-1.3 | └ Done | | | | | ◯ |
| OU | OU-1.4 | └ Rejected（NAME_DUPLICATE） | | | | ◯ | |
| OU | OU-1.5 | └ Rejected（NO_CHANGE） | | | ◯ | | |
| OU | OU-1.6 | └ Rejected（GROUP_NOT_FOUND） | | ◯ | | | |
| OU | OU-2 | **[トランザクション]** | | | | | |
| OU | OU-2.2 | └ 1つで確定し、出来事は確定の前に出し、巻き戻しの印は無い | ◯ | | | | |
| OU | OU-2.3 | └ 1つ目を巻き戻し、2つ目のトランザクションで失敗の出来事を出して確定 | | | | ◯ | |
| OU | OU-3 | **[呼ぶ順]** | | | | | |
| OU | OU-3.1 | └ キーの確かめ → 確かめの後の待ち合わせ → 書き込み → 書き込みの後の待ち合わせ | ◯ | | | | |
| OU | OU-3.2 | └ 排他の前の待ち合わせ → 排他 → 排他の後 → 確かめの後 → 書き込み → 書き込みの後（キーで呼ぶ） | | | | | ◯ |
| OU | OU-4 | **[監査の出来事]** | | | | | |
| OU | OU-4.1 | └ 成功が1件（Name の detail） | ◯ | | | | |
| OU | OU-4.2 | └ 成功が1件（Rename の前と後の detail） | | | | | ◯ |
| OU | OU-4.5 | └ 失敗の detail は Rename（今の名前と求めた名前） | | | | ◯ | |
| OU | OU-4.7 | └ 失敗（NO_CHANGE）で detail は今の名前の Name | | | ◯ | | |
| OU | OU-4.8 | └ 失敗（GROUP_NOT_FOUND）で detail は無く、要求された ID を保つ | | ◯ | | | |

#### 2. 列とテストの対応表
- C04: `GroupAdminServiceTest#createSucceeds` [Unit]
- C09: `GroupAdminServiceTest#rename`（グループが無い） [Unit]
- C10: `GroupAdminServiceTest#rename`（同じ名前） [Unit]
- C11: `GroupAdminServiceTest#rename`（ほかのグループのキー） [Unit]
- C12: `GroupAdminServiceTest#rename`（大文字と小文字だけの変更） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 と C06（作成）、C11 と C13（名前の変更）は、同じ NAME_DUPLICATE を「先の確かめ」と「書き込みの一意の違反」の2つの経路で確かめる。経路が別のため重複ではない。
- 残した（まとめない）: C01〜C03 の名前の検証は GroupName の表と同じ理由の判定だが、ここでは「トランザクションを始める前に拒む」ことを確かめる。理由の種類ごとに3件あるのは、作成と名前の変更の両方の入口を通すためで、理由の種類を1つに絞ってまとめる候補（同じ層・同じ OU-2.1）。 段4の理由: 1つのメソッドの中の表明のまとまりで、代表の1件に絞る形は共通の決まりの 4 に当たり（段4の依頼で個別に挙げたテストではない）、`@ParameterizedTest` にすると流れるケースの数が変わるため。
- C07・C08 は `busyHasNoEvent` の5つの操作のうちの2つ。残りは削除とメンバーの表に置いた。合計の巻き戻しの回数（5 回）は5つ全体で確かめている。
- C09・C10 は失敗の出来事を出すが、「1つ目を巻き戻した後の2つ目」の確かめ（OU-2.3）はテストに無い。[要確認: グループが無い・同じ名前の場合の出来事のトランザクションは確かめていない]
- API の表（`GroupAdminApiIT` など）に同じ IN・OU の組がある（作成の重なり・名前の変更の NO_CHANGE など）。API の側は状態コードと code・実際の監査の行を確かめるため、層の価値が違う。
- 消した（3巡目 層の重なり）: C01〜C03（`GroupAdminServiceTest#invalidNames`）と、それだけが ◯ を持っていた行 IN-2.1〜IN-2.3・OU-1.1・OU-2.1 は、作成の表の C03〜C05 と名前の変更の表の C03〜C05（`GroupAdminApiIT#nameErrors`。空白だけ・65 コードポイント・改行の名前を作成と名前の変更の両方で送り、400 VALIDATION_FAILED と name の理由を返し、監査の行が増えない）に含まれる。監査の行が増えないことは `GroupAuditIT#notAudited`（audit.md の表「グループの操作の監査の行」の C12。調べの報告の「同じことを確かめる側」の外）も確かめる。トランザクション・store・待ち合わせの口を呼ばないことは、本体が名前の検証で拒むとトランザクションに入らずに Invalid を返す早い戻りで決まり、外から見える結果は 400 と監査の行が増えないことだけ。
- 消した（3巡目 層の重なり）: C05・C06（`#createDuplicate`）と、それだけが ◯ を持っていた行 OU-3.3・OU-4.3・OU-4.4 は、次に含まれる。C05（先にキーがある）は、作成の表の C08（`GroupAdminApiIT#duplicatesAndNoChange` の小文字にした名前の作成。409 GROUP_NAME_DUPLICATE）・C23（`PgGroupFlowIT#failures`）と、`GroupAuditIT#rejections` の同じ名前の作成（audit.md の表「グループの操作の監査の行」の C06〜C11 の作成の場合。FAILURE・GROUP_NAME_DUPLICATE・操作した人・対象のグループと利用者なし・detail は求めた名前。報告の外）。C06（書き込みで一意の違反）は、作成の表の C13（`GroupNameConflictIT#createViolationWithoutWaiting`。409 GROUP_NAME_DUPLICATE でグループは1つ）と C15（`GroupNameConflictIT.Audit#createViolationIsAuditedOnce`。負けた側の FAILURE の行がちょうど1行で、GROUP_CREATED・GROUP_NAME_DUPLICATE・操作した人・対象のグループなし・detail は求めた名前）。「1つ目を巻き戻した後の2つ目で失敗の出来事を出す」の外から見える結果は、グループが作られず失敗の監査の行だけが残ることで、C13・C15 と上の `GroupAuditIT#rejections` が確かめる（例外なしの巻き戻しは GroupStoreTransactions の表の C01）。書き込み・書き込みの後の待ち合わせを呼ばないことは、拒否と違反で待ち合わせの前に戻る本体の分岐で決まり、外から見える結果を持たない。C13・C15 が違反の経路を通ることは、残した C04 の OU-3.1（キーの確かめの後に待ち合わせがある）が裏付ける。
- 消した（3巡目 層の重なり）: C07・C08（`#busyHasNoEvent` の作成と名前の変更）と、それだけが ◯ を持っていた行 IN-3.6・IN-3.7・OU-1.7・OU-2.4・OU-3.4・OU-3.5・OU-4.9 は、次に含まれる。C07（名前のキーの待ちの上限切れ）は、作成の表の C14（`GroupNameConflictIT#createKeyTimeout`。409 GROUP_BUSY で先の側だけが作られる）と C16（`GroupNameConflictIT.Audit#busyIsNotAudited`。上限切れの側の監査の行が無い）。C08（グループの行の排他の上限切れ）は、同時の操作の順の表の C04・C05（`GroupConcurrencyIT#rowLockTimeout`。行の排他の上限切れで削除と追加が 409 GROUP_BUSY・監査なし・グループとメンバーの行が変わらない）と `GroupAuditIT#notAudited`（audit.md の表「グループの操作の監査の行」の C14。BUSY は監査に残らない。報告の外）。名前の変更の行の排他の上限切れは、削除・追加と同じ本体の排他の分岐（`withLockedGroup` が store の Busy を結果のまま返し、`changeResult` が Busy にする）を通る。排他の後・書き込みの後の待ち合わせを呼ばないことは、store が Busy を返すと待ち合わせの前に戻る分岐で決まり、外から見える結果を持たない。
- 消した（3巡目 層の重なり）: C13（`#renameViolation`）と、それだけが ◯ を持っていた行 IN-3.8・OU-4.6 は、名前の変更の表の C10（`GroupNameConflictIT#renameViolationWithoutWaiting`。409 GROUP_NAME_DUPLICATE で負けた側の名前が変わらない）と C12（`GroupNameConflictIT.Audit#renameViolationIsAuditedOnce`。FAILURE の行がちょうど1行で、GROUP_RENAMED・GROUP_NAME_DUPLICATE・対象のグループ・detail は今の名前と求めた名前）に含まれる。
- 残した（3巡目 層の重なり）: C04（`#createSucceeds`）。OU-3.1 のうち「キーの確かめ → 確かめの後の待ち合わせ」の順を表明する IT が無いため。作成の表の C13・C15 は確かめの後の待ち合わせで止めて違反の経路を起こすが、待ち合わせが確かめの前にあっても後の側は先の確かめで同じ 409 と同じ監査の行になるため、この順を見分けない（待ち合わせが書き込みの前・後にあることは C13・C14 が見分ける）。
- 残した（3巡目 層の重なり）: C09〜C12（`#rename`）。C12 の OU-3.2 のうち「名前の確かめ → 確かめの後の待ち合わせ」の順を表明する IT が無い（C04 と同じ理由。名前の変更の表の C10・C12）。あわせて、C11 の先の確かめで NAME_DUPLICATE になったときの監査の detail（Rename。OU-4.5）を見る IT が無い（名前の変更の表の C06 は 409 だけを見て、監査の行は違反の経路の C12 だけが見る）。メソッドごと残した。

### GroupAdminService（削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** | | | | | |
| IN | IN-1.1 | └ グループがあり排他できる | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[残るもの（問う口の答えとメンバーの数）]** | | | | | |
| IN | IN-2.1 | └ メンバーあり・ロールの割り当てなし（問う口は Allowed） | ◯ | | | | |
| IN | IN-2.2 | └ メンバーなし・ロールの割り当てあり（問う口は Blocked） | | ◯ | | | |
| IN | IN-2.3 | └ メンバーあり・ロールの割り当てあり | | | ◯ | | |
| IN | IN-2.4 | └ メンバーなし・ロールの割り当てなし | | | | ◯ | ◯ |
| IN | IN-3 | **[書き込み]** | | | | | |
| IN | IN-3.1 | └ 削除が成功 | | | | ◯ | |
| IN | IN-3.2 | └ 削除が外部キーの違反（store が Referenced。数え直すとメンバーがいる） | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | |
| OU | OU-1.1 | └ InUse（メンバーの数・ロールの数） | ◯ | ◯ | ◯ | | ◯ |
| OU | OU-1.2 | └ Done | | | | ◯ | |
| OU | OU-2 | **[呼ぶ口]** | | | | | |
| OU | OU-2.1 | └ 問う口を必ず呼ぶ | ◯ | | | | |
| OU | OU-2.2 | └ 削除の書き込みを呼ばない | ◯ | | | | |
| OU | OU-2.3 | └ 書き込みの後の待ち合わせをグループの ID で呼ぶ | | | | ◯ | |
| OU | OU-3 | **[トランザクションと監査]** | | | | | |
| OU | OU-3.1 | └ 1つ目を巻き戻し、2つ目で失敗（GROUP_IN_USE）を出す。detail は InUse（名前と残る数） | ◯ | | | | ◯ |
| OU | OU-3.2 | └ 成功が1件（Name の detail） | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `GroupAdminServiceTest#deleteInUse`（メンバーが残る） [Unit]
- C02: `GroupAdminServiceTest#deleteInUse`（ロールの割り当てが残る） [Unit]
- C03: `GroupAdminServiceTest#deleteInUse`（両方が残る） [Unit]
- C04: `GroupAdminServiceTest#deleteEmptyAndReferenced`（空のグループ） [Unit]
- C05: `GroupAdminServiceTest#deleteEmptyAndReferenced`（外部キーの違反と数え直し） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C05 は結果と監査の形（InUse・GROUP_IN_USE・巻き戻しの後の出来事）が同じで、入る経路（先の数えか、書き込みの外部キーの違反の後の数え直しか）が違う。重複ではない。
- C02・C03 は結果だけを確かめ、監査の形は C01 に任せている。
- グループが無いときの削除（GROUP_NOT_FOUND）は、この単体テストには無い。API の IT（`GroupAdminApiIT`・`GroupAdminIdorApiIT`）で確かめる。
- role の `RoleGroupDeletionGuardTest`・`RoleGroupDeletionGuardIT`（role-core の RoleGroupDeletionGuard の表）は、この問う口の実装側を確かめる。C02・C03 の Blocked は問う口をモックにした形で、実装の数えとは重ならない。3巡目 層の重なりで `RoleGroupDeletionGuardTest#allowed`・`#blocked` を消し（`RoleGroupDeletionGuardIT#countsTheRealTable` に含まれる）、単体には `#countsForEveryId`・`#emptySet` が残る。
- 消した（3巡目 層の重なり）: C06（`#busyHasNoEvent` の削除）と、それだけが ◯ を持っていた行 IN-1.2・OU-1.3・OU-2.4・OU-3.3 は、削除の表の C07（`GroupConcurrencyIT#deleteWhileRowHeld`。別の接続が行を持つと 409 GROUP_BUSY）、同時の操作の順の表の C04（`GroupConcurrencyIT#rowLockTimeout` の削除。409 GROUP_BUSY・監査なし・グループの行が残る）と、`GroupAuditIT#notAudited`（audit.md の表「グループの操作の監査の行」の C14。削除の BUSY は監査に残らない。報告の外）に含まれる。排他の後・書き込みの後の待ち合わせを呼ばないことは、store が Busy を返すと待ち合わせの前に戻る分岐で決まり、外から見える結果を持たない。
- 残した（3巡目 層の重なり）: C01〜C03（`#deleteInUse`）。メンバーが残っていても問う口を必ず呼ぶこと（OU-2.1。BR4.3）と、メンバーとロールの割り当ての両方が残るときに両方の数を返すこと（C03）を確かめる IT が無いため。削除の表の C01 はロールの割り当てが 0、C03 と role の `GroupDeletionWithRoleIT` はメンバーが 0 で、問う口をメンバーが残るときに呼ばなくても同じ応答になる。

### GroupAdminService（メンバーの追加と外し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | |
| IN | IN-1.1 | └ `addMember` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-1.2 | └ `removeMember` | | | | | | | ◯ | ◯ |
| IN | IN-2 | **[状態]** | | | | | | | | |
| IN | IN-2.1 | └ グループが無い | ◯ | | | | | | | |
| IN | IN-2.2 | └ グループがあり、利用者が無い | | ◯ | | | | | | |
| IN | IN-2.3 | └ グループと利用者があり、既にメンバー | | | ◯ | | | | | |
| IN | IN-2.4 | └ グループと利用者があり、メンバーでない | | | | ◯ | ◯ | ◯ | | |
| IN | IN-2.5 | └ グループがあり、外す利用者がメンバーでない（store が false） | | | | | | | ◯ | |
| IN | IN-2.6 | └ グループがあり、外す利用者がメンバー（store が true） | | | | | | | | ◯ |
| IN | IN-3 | **[書き込みの結果]** | | | | | | | | |
| IN | IN-3.1 | └ 成功 | | | | ◯ | | | | ◯ |
| IN | IN-3.2 | └ 主キーの違反（store が AlreadyMember） | | | | | ◯ | | | |
| IN | IN-3.3 | └ 外部キーの違反（store が Referenced） | | | | | | ◯ | | |
| OU | OU-1 | **[結果]** | | | | | | | | |
| OU | OU-1.1 | └ Done | | | | ◯ | | | | ◯ |
| OU | OU-1.2 | └ Rejected（GROUP_NOT_FOUND） | ◯ | | | | | ◯ | | |
| OU | OU-1.3 | └ Rejected（USER_NOT_FOUND） | | ◯ | | | | | | |
| OU | OU-1.4 | └ Rejected（NO_CHANGE） | | | ◯ | | ◯ | | ◯ | |
| OU | OU-2 | **[確かめの順と呼ぶ口]** | | | | | | | | |
| OU | OU-2.1 | └ グループが無ければ利用者を引かない | ◯ | | | | | | | |
| OU | OU-2.2 | └ 利用者が無ければメンバーかを確かめない | | ◯ | | | | | | |
| OU | OU-2.3 | └ 既にメンバーなら書き込みを呼ばない | | | ◯ | | | | | |
| OU | OU-2.4 | └ 確かめの後と書き込みの後の待ち合わせを「グループ:利用者」のキーで呼ぶ | | | | ◯ | | | | |
| OU | OU-2.5 | └ 書き込みの後の待ち合わせを呼ばない | | | | | | | ◯ | |
| OU | OU-2.6 | └ 書き込みの後の待ち合わせを「グループ:利用者」のキーで呼び、1つで確定 | | | | | | | | ◯ |
| OU | OU-3 | **[トランザクションと監査]** | | | | | | | | |
| OU | OU-3.1 | └ 失敗（GROUP_NOT_FOUND）で対象の利用者を保ち、detail は無い | ◯ | | | | | ◯ | | |
| OU | OU-3.2 | └ 失敗（USER_NOT_FOUND）で対象の利用者を保ち、detail は無い | | ◯ | | | | | | |
| OU | OU-3.3 | └ 失敗（NO_CHANGE） | | | ◯ | | ◯ | | ◯ | |
| OU | OU-3.4 | └ 失敗の detail は Membership（グループの名前） | | | ◯ | | | | | |
| OU | OU-3.5 | └ 1つ目を巻き戻し、2つ目で失敗の出来事を出して確定 | | ◯ | | | ◯ | ◯ | ◯ | |
| OU | OU-3.6 | └ 成功が1件（Membership の detail） | | | | ◯ | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupAdminServiceTest#addMemberOrder`（グループが無い） [Unit]
- C02: `GroupAdminServiceTest#addMemberOrder`（利用者が無い） [Unit]
- C03: `GroupAdminServiceTest#addMemberOrder`（既にメンバー） [Unit]
- C04: `GroupAdminServiceTest#addMemberOutcomes`（成功） [Unit]
- C05: `GroupAdminServiceTest#addMemberOutcomes`（主キーの違反） [Unit]
- C06: `GroupAdminServiceTest#addMemberOutcomes`（外部キーの違反） [Unit]
- C07: `GroupAdminServiceTest#removeMember`（メンバーでない） [Unit]
- C08: `GroupAdminServiceTest#removeMember`（メンバー） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C05 は同じ NO_CHANGE を「先の確かめ」と「書き込みの主キーの違反」で確かめる。C01 と C06 は同じ GROUP_NOT_FOUND を「排他」と「書き込みの外部キーの違反」で確かめる。どちらも経路が別のため重複ではない。
- C01・C03 は「1つ目を巻き戻した後の2つ目」の確かめ（OU-3.5）をしていない。[要確認: テストの意図としては C02 などと同じ形を期待しているかもしれない]
- 実際の DB でメンバーを外した後に読み直すことは `GroupMembershipQueryIT#groupsOfUserAfterRemoval`（GroupMembershipQuery の表の C02）で確かめる。
- 消した（3巡目 層の重なり）: C09・C10（`#busyHasNoEvent` のメンバーの追加と外し）と、それだけが ◯ を持っていた行 IN-2.7・OU-1.5・OU-3.7 は、同時の操作の順の表の C05（`GroupConcurrencyIT#rowLockTimeout` の追加。行の排他の上限切れで 409 GROUP_BUSY・監査なし・メンバーが 0）とメンバーの追加の表の C11（`GroupConcurrencyIT#memberKeyTimeout`。409 GROUP_BUSY）に含まれる。メンバーの外しの行の排他の上限切れは、追加・削除と同じ本体の排他の分岐（`withLockedGroup` が store の Busy を結果のまま返す）を通る。書き込みの後の待ち合わせを呼ばないこと（OU-2.5 の C09・C10 の分）は、待ち合わせの前に戻る分岐で決まり、外から見える結果を持たない。
- 残した（3巡目 層の重なり）: C01〜C03（`#addMemberOrder`）。確かめの順（グループの有無 → 利用者の有無 → すでにメンバーか。BR3.5）を表明する IT が無いため。IT（メンバーの追加の表の C08・C10）はグループが無いときに有る利用者を、利用者が無いときに有るグループを送るため、順が違っても同じ応答になる。
- 残した（3巡目 層の重なり）: C07・C08（`#removeMember`）。メンバーでない利用者を外すときに失敗の出来事を出すこと（C07 の OU-3.3・OU-3.5）と、外したときの成功の出来事の detail（Membership）と対象の利用者（C08 の OU-3.6）を確かめる IT が無いため。`GroupAuditIT#successes` は外しの監査の種類だけを見て、`#rejections` に外しの NO_CHANGE は無い。

### GroupAdminService（一覧と詳細の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | |
| IN | IN-1.1 | └ `list(ページ)` | ◯ | ◯ | ◯ | ◯ | | | ◯ | |
| IN | IN-1.2 | └ `detail(グループ)` | | | | | ◯ | ◯ | | ◯ |
| IN | IN-2 | **[ページの指定]** | | | | | | | | |
| IN | IN-2.1 | └ 0 | ◯ | | | | | | | |
| IN | IN-2.2 | └ 数でない文字 | | ◯ | | | | | | |
| IN | IN-2.3 | └ 指定なし（1 ページ目） | | | ◯ | | | | ◯ | |
| IN | IN-2.4 | └ すべての件数を超えるページ | | | | ◯ | | | | |
| IN | IN-3 | **[データ]** | | | | | | | | |
| IN | IN-3.1 | └ 2 つのグループ（片方はメンバーの数の行が無い、もう片方はロールの割り当てあり） | | | ◯ | | | | | |
| IN | IN-3.2 | └ グループが有り、メンバーの追加の時刻の順と ID の順が違う | | | | | ◯ | | | |
| IN | IN-3.3 | └ グループが無い | | | | | | ◯ | | |
| IN | IN-3.4 | └ グループ 1 つとページを超える 26 のグループ（実際の DB） | | | | | | | ◯ | |
| IN | IN-3.5 | └ メンバー 1 人と 50 人のグループ（実際の DB） | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | |
| OU | OU-1.1 | └ InvalidPage | ◯ | ◯ | | | | | | |
| OU | OU-1.2 | └ Listed（名前・メンバーの数（行が無ければ 0）・ロールの数、ページ 1・大きさ 20・すべての件数） | | | ◯ | | | | | |
| OU | OU-1.3 | └ Listed（空のページ）で、ページと問う口を読まない | | | | ◯ | | | | |
| OU | OU-1.4 | └ Found（メンバーは読んだ順、表示名・メールアドレス・停止の印・追加の時刻） | | | | | ◯ | | | |
| OU | OU-1.6 | └ NotFound で、利用者を引かない | | | | | | ◯ | | |
| OU | OU-2 | **[トランザクションと監査]** | | | | | | | | |
| OU | OU-2.1 | └ 読み取りだけのトランザクション1つ | | | ◯ | | | | | |
| OU | OU-2.2 | └ 出来事を出さない | | | ◯ | | ◯ | ◯ | | |
| OU | OU-3 | **[問い合わせの数（実際の DB）]** | | | | | | | | |
| OU | OU-3.1 | └ 一覧は 4 文（件数・ページ・メンバーの数・ロールの割り当ての数）で、グループの数に依らず同じ。1 ページは 20 件 | | | | | | | ◯ | |
| OU | OU-3.2 | └ 詳細は 3 文（グループ・メンバー・利用者）で、メンバーの数に依らず同じ。50 人を返す | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupAdminServiceTest#list`（"0"） [Unit]
- C02: `GroupAdminServiceTest#list`（数でない文字） [Unit]
- C03: `GroupAdminServiceTest#list`（1 ページ目） [Unit]
- C04: `GroupAdminServiceTest#list`（超えるページ） [Unit]
- C05: `GroupAdminServiceTest#detail`（有る） [Unit]（3巡目 伏せ字で、`@DisplayName` を「the detail lists the members in the stored order」に変えた）
- C06: `GroupAdminServiceTest#detail`（無い） [Unit]
- C07: `GroupAdminListQueryCountIT#listStatements` [IT]
- C08: `GroupAdminListQueryCountIT#detailStatements` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C02 は同じ OU（InvalidPage）で、ページの指定の誤りの形だけが違う。API の IT（一覧の表）でも同じ誤りの形を 400 として確かめている。単体の2件は1件にまとめる候補。 段4の理由: 1つのメソッドの中の表明のまとまりで、代表の1件に絞る形は共通の決まりの 4 に当たり（段4の依頼で個別に挙げたテストではない）、`@ParameterizedTest` にすると流れるケースの数が変わるため。
- 消した（3巡目 伏せ字）: C05 の、結果の文字列の形で表示名とメールアドレスを伏せる表明（もとの OU-1.5）。本体の型ごとの toString の上書きを外したため。もとは `GroupMemberTest#stringFormIsRedacted`（GroupMember の表の C01）と目的が重なっていた。
- C07 の件数の上限（20 件）は、API の一覧の IT とも重なる。
- 残した（3巡目 層の重なり）: C01〜C04（`GroupAdminServiceTest#list`）。一覧を読み取りだけの1つのトランザクションで読むこと（OU-2.1）を確かめる IT が無いため（user の `UserAdminServiceTest#listsPage` と同じ扱い）。ページの指定の誤り・行とメンバーとロールの数・超えるページは、一覧と詳細の表の C02〜C05 も確かめる。
- 残した（3巡目 層の重なり）: C05・C06（`#detail`）。メンバーを足した順が ID の順と違うときに足した順で返すこと（IN-3.2・OU-1.4）を確かめる IT が無いため。一覧と詳細の表の C01（`GroupAdminApiIT#lifecycle`）は、足した順と ID の順が同じ2人で確かめる。グループが無いときの NotFound（C06）は同じ表の C06・C07 も確かめるが、メソッドごと残した。

### GroupStoreTransactions（store を呼ぶ1つ目のトランザクションの入口）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** | | | | |
| IN | IN-1.1 | └ `GroupStoreTransactions#inFirst` を通す | ◯ | ◯ | ◯ | |
| IN | IN-1.2 | └ 巻き戻しの印を付けずに、ふつうのトランザクションで store を呼ぶ | | | | ◯ |
| IN | IN-2 | **[1つ目の中身]** | | | | |
| IN | IN-2.1 | └ 確定済みの名前のキーと同じ名前で作る（一意の違反） | ◯ | | | ◯ |
| IN | IN-2.2 | └ 書いた後に拒否を返す | | ◯ | | |
| IN | IN-2.3 | └ 作成が成功 | | | ◯ | |
| OU | OU-1 | **[結果]** | | | | |
| OU | OU-1.1 | └ 例外なく Store（NameTaken）を返し、続く2つ目のトランザクションが確定する。同じキーの行は 1 | ◯ | | | |
| OU | OU-1.2 | └ Rejected を返し、書いたものも巻き戻る（行 0） | | ◯ | | |
| OU | OU-1.3 | └ Done を返し、確定する（行 1） | | | ◯ | |
| OU | OU-1.4 | └ 確定のときに UnexpectedRollbackException | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupStoreTransactionsIT#violationRollsBackQuietly` [IT]
- C02: `GroupStoreTransactionsIT#rejectionAndSuccess`（拒否） [IT]
- C03: `GroupStoreTransactionsIT#rejectionAndSuccess`（成功） [IT] — C02 の後に同じ名前で作り直す一連の流れだが、結果が独立するため列を分けた
- C04: `GroupStoreTransactionsIT#withoutMarkTheCommitFails` [IT] — 比べのための確かめ

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 は GroupStore の表の C05（名前のキーの違反 → NameTaken・行 1）と同じ違反を使う。ここでは入口の巻き戻しの形を確かめるため、OU が違う。
- `GroupAdminServiceTest` の「1つ目を巻き戻した後の2つ目」（作成・名前の変更・削除・メンバーの表の OU）は、記録だけのトランザクションの管理で同じ形を確かめる。C01 は実際の H2 での確かめで、層の価値がある。
- role の `RoleStoreTransactionsIT` と同じ作り（末尾の「role との対応」を参照）。

### GroupMembershipQuery（role へ渡す読み取りと排他の口）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ `groupIdsOfUser` | ◯ | ◯ | ◯ | | | | | | | | | | ◯ | | | |
| IN | IN-1.2 | └ `exists` | | | | ◯ | | | | | | | | | | | ◯ | |
| IN | IN-1.3 | └ `summaries` | | | | | ◯ | ◯ | | | | | | | | | | ◯ |
| IN | IN-1.4 | └ `memberUserIds` | | | | | | | ◯ | ◯ | | | | | | ◯ | | |
| IN | IN-1.5 | └ `lockForAssignment` | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | |
| IN | IN-2 | **[データ]** | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 2 つのグループに所属する利用者 | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 片方のグループから業務処理でメンバーを外した後 | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 存在しない利用者・グループの ID（0・負・最大）を含む | | | ◯ | ◯ | ◯ | | ◯ | | | ◯ | | | | | | |
| IN | IN-2.4 | └ 空の集合 | | | | | | ◯ | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ メンバーのいないグループを含む | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.6 | └ 存在するグループ | | | | ◯ | ◯ | | | | ◯ | | ◯ | | | | | |
| IN | IN-2.7 | └ 別の接続がグループの行を排他して持ち続ける | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.8 | └ 所属・メンバー・グループの数が 1 と 20（または 50） | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[トランザクション]** | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ トランザクションの中 | | | | | | | | | ◯ | ◯ | | ◯ | | | | |
| IN | IN-3.2 | └ トランザクションの外 | | | | | | | | | | | ◯ | | | | | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 所属するグループの ID を返す | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 外したグループは次の読み取りで消える | | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ 空 | | | ◯ | | | ◯ | | ◯ | | | | | | | | |
| OU | OU-1.4 | └ 有れば true、無ければ false | | | | ◯ | | | | | | | | | | | | |
| OU | OU-1.5 | └ 有るものだけを ID の順に、ID と名前の組で返す | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.6 | └ 無いグループを除き、メンバーのいないグループは空の集合で残す | | | | | | | ◯ | | | | | | | | | |
| OU | OU-1.7 | └ Locked（true） | | | | | | | | | ◯ | | | | | | | |
| OU | OU-1.8 | └ Locked（false） | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1.9 | └ IllegalStateException | | | | | | | | | | | ◯ | | | | | |
| OU | OU-1.10 | └ Busy | | | | | | | | | | | | ◯ | | | | |
| OU | OU-2 | **[問い合わせの数]** | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 数に依らず 1 文 | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupMembershipQueryIT#groupsOfUserAfterRemoval`（外す前） [IT]
- C02: `GroupMembershipQueryIT#groupsOfUserAfterRemoval`（外した後） [IT] — 業務処理の `removeMember` を実際の DB で呼ぶ（結果は Done）
- C03: `GroupMembershipQueryIT#groupsOfUserAfterRemoval`（無い利用者） [IT]
- C04: `GroupMembershipQueryIT#existsAndSummaries`（有無） [IT]
- C05: `GroupMembershipQueryIT#existsAndSummaries`（要約） [IT]
- C06: `GroupMembershipQueryIT#existsAndSummaries`（空の集合） [IT]
- C07: `GroupMembershipQueryIT#memberUserIds` [IT]
- C08: `GroupMembershipQueryIT#memberUserIds`（空の集合） [IT]
- C09: `GroupMembershipQueryIT#lockForAssignment`（有る） [IT]
- C10: `GroupMembershipQueryIT#lockForAssignment`（無い） [IT]
- C11: `GroupMembershipQueryIT#lockForAssignment`（トランザクションの外） [IT]
- C12: `GroupMembershipQueryIT#lockForAssignmentBusy` [IT]
- C13: `GroupMembershipQueryCountIT#groupsOfUser` [IT]
- C14: `GroupMembershipQueryCountIT#memberUserIds` [IT]
- C15: `GroupMembershipQueryCountIT#existsAndSummaries`（有無） [IT]
- C16: `GroupMembershipQueryCountIT#existsAndSummaries`（要約） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C03・C04・C05・C07 は、repository の表の C07・C08・C09・C10（`GroupRepositoryIT#groupsOfUserAndChecks`・`#memberPairs`）と同じ IN・OU の組をもう一段上の口で確かめる（どちらも H2 の IT）。口は repository を包むだけに見えるため、repository の側か口の側のどちらかにまとめる候補。[要確認: 口が repository の結果を組み替える部分（組を Map にまとめる・ID の順）は口の側だけで確かめる] 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C12 は GroupStore の表の C02（未確定の保持で Busy）と同じ「上限切れ → Busy」の形だが、口と排他の種類（行の FOR UPDATE）が違う。
- C13〜C16 は問い合わせの数を確かめ、結果の中身は C01〜C08 に任せている。
- role の側でこの口を使うテスト（role-core の RoleAssignmentService・EffectivePermission の表）は、この口をモックにするか、実際の DB で通す。

## web（グループの管理の API）

### グループの作成 `POST /api/admin/groups`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C18 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 有効な名前（前後の空白なし） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 前後に半角・全角の空白を付けた有効な名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空文字 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 空白だけ（半角・全角） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 65 コードポイントの名前 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 改行・タブを含む名前 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 本文に `name` が無い（`{}`） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 64 コードポイントの名前 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 既存のグループと大文字と小文字だけが違う名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 既存のグループと全角・半角が違う名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 既存のグループと同じ名前 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[本文の余分な項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `groupId`・`createdAt`・`nameKey`・`createdBy` を足す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `Accept-Language` なし（既定の日本語） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `Accept-Language` が英語 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[同時の操作・環境]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 同じ名前の鍵の作成が重なり、後の側が確かめの後に止まる間に先の側が確定する（一意の違反の経路 #2） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |
| IN | IN-4.2 | └ 先の側が書いた後、確定させずに止まる（名前の鍵の待ちの上限切れ #3） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-4.5 | └ ログの水準が TRACE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.6 | └ 内部DB が PostgreSQL |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201、項目は `groupId`・`name`・`createdAt`・`updatedAt` だけ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ `name` は前後の空白を除いた値、`createdAt` と `updatedAt` が同じ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 201 |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `REQUIRED` |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `TOO_LONG` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `INVALID_CHARACTER` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 400 `VALIDATION_FAILED`（`fieldErrors` は見ない） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 409 `GROUP_NAME_DUPLICATE` |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ Problem Details（`application/problem+json`、`status`・`code`・`title`・`type`） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ `title` が日本語の決まった文 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ `title` が英語の決まった文 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.12 | └ `title`・`detail` に名前・ID を含まず、本文に `Exception`・`PUBLIC.` を含まない |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.13 | └ 応答の `groupId`・`createdAt` はサーバーが決めた値 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.14 | └ 先の側は 201、後の側は 409 `GROUP_NAME_DUPLICATE` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-1.15 | └ 先の側は放すまで終わらず 201、後の側は 409 `GROUP_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.16 | └ 後の側は 409 `GROUP_BUSY`、先の側は放した後に 201 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.17 | └ 409 `GROUP_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.18 | └ 先の側は 201、後の側は 409（`code` は見ない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.19 | └ 負けた側の応答の本文に一意の違反の文（制約の名前・違反の文・`could not execute statement`）を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 作ったグループが詳細（`members` は空）と一覧（`items`・`page`・`size`=20・`total`）で読める | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `name_key` は小文字にした名前、指定した `groupId` の行は無い |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 同じ名前の鍵の行は1行だけ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 入力の誤りでは GROUP_ の監査の行が増えない |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 成功で GROUP_ の監査の行が1行増える |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ `GROUP_CREATED` の SUCCESS と FAILURE が1行ずつ、FAILURE は理由 `GROUP_NAME_DUPLICATE`・操作した人・対象のグループは空・detail に名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ BUSY の時点で監査の行は増えず、後に先の側の SUCCESS の1行だけが残る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.5 | └ 監査の行に一意の違反の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.6 | └ `GROUP_CREATED` の SUCCESS が1行増える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 応答の `traceId` の排他の WARN（`lockKind` は `GROUP_NAME_KEY`、`exceptionClass` あり）がちょうど1行、項目は決まったものだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ ログに名前の鍵・排他や違反の例外の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.3 | └ ログに一意の違反の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.4 | └ ログにメソッドの呼び出しの追跡（`ENTER GroupAdminService#create`）が出ている |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-5 | **[接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `GroupAdminApiIT#create` [IT] — 作成の応答の形と、詳細・一覧での読み直し
- C02: `GroupAdminApiIT#nameErrors`（空文字・作成） [IT]
- C03: `GroupAdminApiIT#nameErrors`（空白だけ・作成） [IT]
- C04: `GroupAdminApiIT#nameErrors`（65 コードポイント・作成） [IT]
- C05: `GroupAdminApiIT#nameErrors`（改行・タブ・作成） [IT] — 理由が同じ2件を1列にした
- C06: `GroupAdminApiIT#nameErrors`（`{}`） [IT]
- C07: `GroupAdminApiIT#nameErrors`（64 コードポイント） [IT] — 監査の行は C02〜C07 の合計で確かめる
- C08: `GroupAdminApiIT#duplicatesAndNoChange`（小文字にした名前の作成） [IT]
- C09: `GroupAdminApiIT#duplicatesAndNoChange`（全角の名前の作成） [IT]
- C10: `GroupAdminApiIT#problemDetails`（日本語） [IT]
- C11: `GroupAdminApiIT#problemDetails`（英語） [IT] — `code` は見ていない
- C12: `GroupAdminMassAssignmentIT#createIgnoresExtraFields` [IT]
- C13: `GroupNameConflictIT#createViolationWithoutWaiting` [IT]
- C14: `GroupNameConflictIT#createKeyTimeout` [IT]
- C15: `GroupNameConflictIT.Audit#createViolationIsAuditedOnce` [IT] — 段4で `GroupConflictAuditIT` から組 `Audit` へ移した。2巡目 段3で C19 `GroupConnectionUsageIT#violation`（接続の数）をまとめた
- C16: `GroupNameConflictIT.Audit#busyIsNotAudited` [IT] — 段4で `GroupConflictAuditIT` から組 `Audit` へ移した。2巡目 段3で C17 `GroupBusyLogIT#oneWarningPerBusy`（名前の鍵）の WARN とログの確かめをまとめた
- C18: `GroupAdminApiIT#connections`（作成） [IT] — 2巡目 段3で `GroupConnectionUsageIT#successAndReads` から移した
- C22: `PgGroupFlowIT#createMembersAndDelete`（作成の段） [Pg-IT] — 作成・追加・詳細・外し・削除の一連の流れを段ごとに各表へ分けた
- C23: `PgGroupFlowIT#failures`（同じ名前の作成） [Pg-IT]
- C24: `GroupNameConflictIT#createViolationLeaksNoViolationText` [IT]（3巡目 伏せ字で足した。もとの C21 `GroupSecretLeakIT.UniqueViolation#traceLevel` を移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 移した（3巡目 伏せ字）: C21（`GroupSecretLeakIT.UniqueViolation#traceLevel`）は `GroupNameConflictIT#createViolationLeaksNoViolationText`（C24）へ移した。`GroupSecretLeakIT` を消したため。確かめ（201 と 409、負けた側の本文・ログ・重なりの後に足された監査の行に違反の文の目印3つが無い、監査の行が空でない、`ENTER GroupAdminService#create` が出ている）は変えていない。もとはクラス全体の文脈で `cherry.mastersmith` を TRACE にしていたが、C24 は重なりの間だけ TRACE にし、ログは重なりの前の位置から、監査の行は重なりの前の番号より後を見る。重なりは同じクラスの補助 `violation` で起こす（C13・C15 と同じ）。
- 消した: C20（`GroupUniqueViolationSecretLeakIT#infoLevel`。段3）（残す側は C21。3巡目 伏せ字で C24 へ移した）。本体にログの水準で分かれる経路は無く（`isTraceEnabled` などの分岐は無い）、水準で変わるのは追跡の仕組み（`TraceAspect`・`LockFailureSafeTraceInterceptor`）が TRACE のときに呼び出しを包んでログを足し、同じ例外を投げ直すことだけのため、TRACE の出力は INFO の行を含む。C21 は同じ重なりで同じ確かめ（応答・ログ・監査の行）をし、追跡が有効なことも確かめる。
- まとめた（一部）: C13（`GroupNameConflictIT#createViolationWithoutWaiting`）・C15（`GroupNameConflictIT.Audit#createViolationIsAuditedOnce`）・C19（`GroupConnectionUsageIT#violation`）・C21（`GroupSecretLeakIT.UniqueViolation#traceLevel`）は、同じ「違反の経路 #2」を待ち合わせの口の `AFTER_CHECK` で4回起こしている。確かめる OU は状態・監査・接続・漏れと分かれるが、起こし方は同じ → 1つのテストにまとめる候補。C13 と C15 は、C13 だけが名前の鍵の行が1行であること（OU-2.3）、C15 だけが監査の行（OU-3.3）を確かめ、どちらも相手の OU を含まないため、段3では消さなかった。段4で、C13 と C15 のクラスを `GroupNameConflictIT` にまとめ、起こし方を補助 `violation`（後の側を `AFTER_CHECK` で止め、先の側を確定させてから放す）に寄せた。C13 と C15 はテストを2つのまま残した（1つのテストにすると流れるケースの数が減るため）。C19 と C21 は残した（まとめない）: C19 のクラスは接続を貸す部品を包む設定を取り込み、文脈が違う。C21 は機能ごとの漏れの確かめのクラス（決まりで要る）の組で、もう1つの組とまとめて `GroupSecretLeakIT` にした。3巡目 伏せ字で `GroupSecretLeakIT` を消し、C21 を同じ起こし方（補助 `violation`）の C24 へ移した。C13・C15・C24 は確かめる OU（状態・監査と接続・漏れ）が分かれ、どれも相手の OU を含まないため、テストは3つのまま残した。
- まとめた: C14（`GroupNameConflictIT#createKeyTimeout`）と C16（`GroupNameConflictIT.Audit#busyIsNotAudited`）は、同じ「名前の鍵の待ちの上限切れ #3」を `AFTER_WRITE` で起こし、OU-1.15 と OU-1.16 はほぼ同じ（C14 は行の数、C16 は監査を見る）→ 1つにまとめる候補。C14 だけが先の側が放すまで終わらないこと（OU-1.15）と名前の鍵の行が1行であること（OU-2.3）、C16 だけが監査（OU-3.4）を確かめ、どちらも相手の OU を含まないため、段3では消さなかった。段4で、2つのクラスを `GroupNameConflictIT` にまとめ、起こし方を補助 `keyTimeout`（先の側を `AFTER_WRITE` で止め、後の側を上限で切らせ、その時点の先の側の終わりと監査の行の番号を控えてから放す）に寄せた。テストは2つのまま（1つのテストにすると流れるケースの数が減るため）。
- 重複候補: C17（BusyLog）は C14・C16 と同じ 409 `GROUP_BUSY` だが、起こし方（別の接続の未確定の挿入）と OU（ログ）が違う。
- 重複候補: C08（大文字と小文字だけ違う → 409）と C09（全角 → 201）は、名前のキーの決まりの両面で、GroupName の表（キーの C01・C02）と同じ決まりを API で確かめる。層が違う（IT は実際の DB の一意の制約まで通る）。
- 重複候補: C10 と C23（Pg-IT）は「同じ名前 → 409 `GROUP_NAME_DUPLICATE`」の同じ組。Pg-IT は決まりで必要なため、まとめる候補にもしない。C01 と C22 も同じ。
- 名前の入力の誤り（C02〜C06）は、名前の変更の表の C02〜C05 と同じ入力を同じテストのメソッドの中で流す。口ごとに確かめる価値はあるが、理由ごとの網羅は GroupName の単体の表に任せ、API では代表の1件に絞る候補。段4でも残した（まとめない）: 代表の1件に絞る形は流れる確かめが減り、共通の決まりの 4 に当たる（段4の依頼で個別に挙げたテストではない）。
- まとめた（2巡目 段3）: 同じ入力を監査・接続の数・ログに分けて別のクラスで起こしていた列を、入力ごとに1つのテストにした。C15（監査）と C19（接続の数）は同じ名前の作成の「違反の経路 #2」（`AFTER_CHECK`）で、`GroupNameConflictIT.Audit#createViolationIsAuditedOnce` に接続の数を足してまとめた（C19 の列を C15 に寄せた）。C16（`busyIsNotAudited`）と C17（`GroupBusyLogIT` の名前の鍵）は、同じ名前の鍵を確定させずに持つ相手（アプリの作成の要求か別の接続か）を待つ上限切れで、本体の同じ書き込み（`GroupStore#insertGroup` の `flushed(GROUP_NAME_KEY, …)`）の上限切れの分岐（WARN を1行出して `Busy`）を通る。C16 に WARN とログの確かめを足し、C17 の列を C16 に寄せた。C13（大文字にした名前の違反）と C14（大文字にした名前の上限切れ）は入力が違うため残した。C18 は接続の数のテストを `GroupAdminApiIT#connections` へ移した。

### グループの一覧と詳細 `GET /api/admin/groups`・`GET /api/admin/groups/{groupId}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 一覧 | | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | | | |
| IN | IN-1.2 | └ 詳細 | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ |
| IN | IN-2 | **[指定]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ ページの指定なし | | | | | | | | | | ◯ | | | |
| IN | IN-2.2 | └ 最後のページ | | ◯ | | | | | | | | | | | |
| IN | IN-2.3 | └ `page=0` | | | ◯ | | | | | | | | | | |
| IN | IN-2.4 | └ `page=abc` | | | | ◯ | | | | | | | | | |
| IN | IN-2.5 | └ すべての件数を超えるページと `size=1` | | | | | ◯ | | | | | | | | |
| IN | IN-2.6 | └ 存在するグループ | ◯ | | | | | | | | | | ◯ | | ◯ |
| IN | IN-2.7 | └ 存在しない・0・負のグループの ID | | | | | | ◯ | ◯ | | ◯ | | | ◯ | |
| IN | IN-2.8 | └ 数でないグループの ID（文字・桁あふれ・小数） | | | | | | | | ◯ | | | | | |
| IN | IN-3 | **[データ]** | | | | | | | | | | | | | |
| IN | IN-3.1 | └ メンバー2人（1人は利用停止中）を順に足したグループ | ◯ | | | | | | | | | | | | |
| IN | IN-3.2 | └ ロールの割り当てが 2 つでメンバーのいないグループ | | ◯ | | | | | | | | | | | |
| IN | IN-3.3 | └ メンバー1人のグループ | | | | | | | | | | | | | ◯ |
| IN | IN-4 | **[環境]** | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 内部DB が PostgreSQL | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[応答]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 200、メンバーは足した順、項目は `userId`・`displayName`・`email`・`suspended` だけ、停止の印を反映 | ◯ | | | | | | | | | | | | |
| OU | OU-1.2 | └ 200、項目は `groupId`・`name`・`members` だけ、メンバーの項目は4つだけ | | | | | | | | | | | | | ◯ |
| OU | OU-1.3 | └ 一覧の行に `memberCount` 0・`assignedRoleCount` 2 | | ◯ | | | | | | | | | | | |
| OU | OU-1.4 | └ 400 `VALIDATION_FAILED` | | | ◯ | ◯ | | | | | | | | | |
| OU | OU-1.5 | └ 200、`items` は空、`page` は指定の値、`size` は 20（指定を受け取らない）、`total` は正 | | | | | ◯ | | | | | | | | |
| OU | OU-1.6 | └ 404 `GROUP_NOT_FOUND` | | | | | | | ◯ | | | | | ◯ | |
| OU | OU-1.7 | └ 404、`title` が日本語の決まった文、`title`・`detail` に ID を含まない | | | | | | ◯ | | | | | | | |
| OU | OU-1.8 | └ 400 | | | | | | | | ◯ | | | | | |
| OU | OU-1.9 | └ 200 | | | | | | | | | | ◯ | ◯ | | |
| OU | OU-2 | **[監査]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 読み取りの 404 は監査に残さない | | | | | | | | | ◯ | | | | |
| OU | OU-3 | **[接続]** | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 1つのスレッドが同時に持つ接続は 1 | | | | | | | | | | ◯ | ◯ | ◯ | |

#### 2. 列とテストの対応表
- C01: `GroupAdminApiIT#lifecycle`（メンバーを足した後の詳細） [IT] — 追加・詳細・名前の変更・削除・外しの一連の流れを段ごとに各表へ分けた
- C02: `GroupAdminApiIT#assignedRoles`（一覧の段） [IT]
- C03: `GroupAdminApiIT#paging`（`page=0`） [IT]
- C04: `GroupAdminApiIT#paging`（`page=abc`） [IT]
- C05: `GroupAdminApiIT#paging`（超えるページ） [IT]
- C06: `GroupAdminApiIT#problemDetails`（存在しないグループの詳細） [IT]
- C07: `GroupAdminIdorApiIT#missingGroups`（詳細） [IT] — 3 つの ID を1列にした
- C08: `GroupAdminIdorApiIT#malformedGroupIds`（詳細） [IT]
- C09: `GroupAdminIdorApiIT#missingGroupIsAudited`（詳細の段） [IT]
- C10: `GroupAdminApiIT#connections`（一覧） [IT] — 2巡目 段3で `GroupConnectionUsageIT#successAndReads` から移した
- C11: `GroupAdminApiIT#connections`（詳細） [IT] — 同上
- C12: `GroupAdminApiIT#connections`（存在しない詳細） [IT] — 2巡目 段3で `GroupConnectionUsageIT#rejectionAndBusy` から移した
- C13: `PgGroupFlowIT#createMembersAndDelete`（詳細の段） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06 と C07 は「存在しないグループの詳細 → 404 `GROUP_NOT_FOUND`」の同じ組（同じ層 [IT]）。C06 は文言、C07 は 0・負の ID も確かめる → C06 の ID を C07 の一覧に含め、文言の確かめだけを残す形にまとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C03・C04 は、業務処理の単体の表（GroupAdminService（一覧と詳細の読み取り）の C01・C02）と同じ誤りの形。層が違う（IT は 400 への写しまで確かめる）。
- 作成の表の C01 も、作った直後の詳細と一覧を読み直す（そちらに置いた）。
- 詳細の 404 の後の読み直しは、削除の表の C02・C10 に置いた。

### グループの名前の変更 `PUT /api/admin/groups/{groupId}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 有効な名前 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 空文字 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空白だけ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 65 コードポイントの名前 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 改行・タブを含む名前 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ ほかのグループの名前の大文字 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 自分の名前の大文字（大文字と小文字だけの変更） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 今の名前と同じ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2 | **[グループの ID]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 存在するグループ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-2.2 | └ 存在しない・0・負の ID |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 数でない ID |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[本文の余分な項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `groupId`・`createdAt` を足す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4 | **[同時の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 2 つのグループを同じ名前へ変える要求が重なり、後の側が確かめの後に止まる間に先の側が確定する（#4 の違反） |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-4.2 | └ 先の側が書いた後、確定させずに止まる（名前の鍵の待ちの上限切れ #4） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204 | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `REQUIRED` |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `TOO_LONG` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `INVALID_CHARACTER` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 409 `GROUP_NAME_DUPLICATE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 409 `GROUP_NO_CHANGE` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 404 `GROUP_NOT_FOUND` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ 400 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ 先の側は 204、後の側は 409 `GROUP_NAME_DUPLICATE` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.10 | └ 後の側は 409 `GROUP_BUSY`、先の側は放した後に 204 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.11 | └ 先の側は 204、後の側は 409（`code` は見ない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.12 | └ 409（`code` は見ない） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 詳細の名前が変わる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 名前だけが変わり、ID と作成の時刻は変わらない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 先の側は新しい名前、後の側は元の名前のまま |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.4 | └ グループとメンバーの行が変わらない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 入力の誤りでは GROUP_ の監査の行が増えない |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `GROUP_RENAMED` の FAILURE がちょうど1行（理由 `GROUP_NAME_DUPLICATE`、対象は後の側のグループ、detail に前と後の名前） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupAdminApiIT#lifecycle`（名前の変更の段） [IT]
- C02: `GroupAdminApiIT#nameErrors`（空文字・名前の変更） [IT]
- C03: `GroupAdminApiIT#nameErrors`（空白だけ・名前の変更） [IT]
- C04: `GroupAdminApiIT#nameErrors`（65 コードポイント・名前の変更） [IT]
- C05: `GroupAdminApiIT#nameErrors`（改行・タブ・名前の変更） [IT]
- C06: `GroupAdminApiIT#duplicatesAndNoChange`（ほかのグループの名前へ） [IT]
- C07: `GroupAdminApiIT#duplicatesAndNoChange`（大文字と小文字だけの変更） [IT]
- C08: `GroupAdminApiIT#duplicatesAndNoChange`（同じ名前へもう一度） [IT] — C07 の後の状態を使う。2巡目 段3で C16 `GroupConnectionUsageIT#rejectionAndBusy`（同じ名前。接続の数）をまとめた
- C09: `GroupAdminMassAssignmentIT#renameIgnoresExtraFields` [IT]
- C10: `GroupNameConflictIT#renameViolationWithoutWaiting` [IT]
- C11: `GroupNameConflictIT#renameKeyTimeout` [IT]
- C12: `GroupNameConflictIT.Audit#renameViolationIsAuditedOnce` [IT] — 段4で `GroupConflictAuditIT` から組 `Audit` へ移した
- C13: `GroupAdminIdorApiIT#missingGroups`（名前の変更） [IT]
- C14: `GroupAdminIdorApiIT#malformedGroupIds`（名前の変更） [IT]
- C15: `GroupAdminApiIT#connections`（名前の変更） [IT] — 2巡目 段3で `GroupConnectionUsageIT#successAndReads` から移した

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C10（`GroupNameConflictIT#renameViolationWithoutWaiting`）と C12（`GroupNameConflictIT.Audit#renameViolationIsAuditedOnce`）は同じ「#4 の違反」を同じ起こし方で起こす。C10 は名前の状態、C12 は監査を確かめる → 1つにまとめる候補。C10 だけが負けた側の code と両方のグループの名前、C12 だけが監査の FAILURE の行を確かめ、どちらも相手の OU を含まないため、段3では消さなかった。段4で、2つのクラスを `GroupNameConflictIT` にまとめ、起こし方を補助 `violation` に寄せた（C11 `#renameKeyTimeout` も補助 `keyTimeout` を使う）。テストは2つのまま（1つのテストにすると流れるケースの数が減るため）。
- 重複候補: C08 と C16 は「今の名前と同じ → 409」。C16 は接続の数を確かめるため OU が違う。
- 名前の入力の誤り（C02〜C05）は作成の表の C02〜C05 と同じ入力で、同じテストのメソッドの中で流す（作成の表の変換メモを参照）。
- グループの行の排他の上限切れによる `GROUP_BUSY` は、同時の操作の表（`GroupConcurrencyIT#rowLockTimeout`）で名前の変更が先の側になる形だけがあり、名前の変更が後の側で `GROUP_BUSY` になる確かめは API には無い（業務処理の単体の表の C08 にある）。3巡目 層の重なりで、その C08（`GroupAdminServiceTest#busyHasNoEvent` の名前の変更）を消した。名前の変更の行の排他は、削除・メンバーの追加と同じ本体の分岐（`withLockedGroup` が store の Busy を結果のまま返し、`changeResult` が Busy にする）を通り、削除と追加が後の側になる上限切れ（同時の操作の表の C04・C05）が、409 GROUP_BUSY・監査なし・状態が変わらないことを確かめる。
- まとめた（2巡目 段3）: C08（今の名前と同じ → 409 `GROUP_NO_CHANGE`）と C16（同じ → 409 と接続 2）は、本体の名前の変更が排他の後に `GroupName#sameAs` で今の名前と文字どおり同じかを見て `NO_CHANGE` を返す（`GroupAdminService#rename`）同じ分岐を通る。`GroupAdminApiIT#duplicatesAndNoChange` の同じ段に接続の数を足してまとめた（C16 の列を C08 に寄せた）。

### グループの削除 `DELETE /api/admin/groups/{groupId}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[グループの ID]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 存在するグループ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 存在しない・0・負の ID |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 数でない ID |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[残るもの]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ メンバーが 2 人 | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ メンバーなし・ロールの割り当てが 2 つ |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ ロールの割り当てが実際の表にある |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.4 | └ メンバーもロールの割り当ても無い |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3 | **[環境]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 別の接続がグループの行を排他して持ち続ける |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 内部DB が PostgreSQL |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 409 `GROUP_IN_USE`、`members` と `assignedRoles` に残る数 | ◯ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 409 `GROUP_IN_USE`（数は見ない） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 204 |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.4 | └ 404 `GROUP_NOT_FOUND` |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 409 `GROUP_BUSY` |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 409（`code` は見ない） |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 削除の後の詳細が 404 `GROUP_NOT_FOUND` |  | ◯ |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.2 | └ グループとメンバーの行が変わらない |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `GROUP_DELETED` の FAILURE が1行（理由 `GROUP_NOT_FOUND`、対象は要求された ID、detail は空） |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 応答の `traceId` の排他の WARN（`lockKind` は `GROUP_ROW`、`exceptionClass` あり）がちょうど1行、項目は決まったものだけ。ログにグループの名前・例外の文を含まない |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-5 | **[接続]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.2 | └ 1つのスレッドが同時に持つ接続は 1 |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `GroupAdminApiIT#lifecycle`（メンバーが残る削除の段） [IT]
- C02: `GroupAdminApiIT#lifecycle`（メンバーを外した後の削除と詳細の段） [IT]
- C03: `GroupAdminApiIT#assignedRoles`（削除の段） [IT] — ロールの割り当ては問う口のテストの部品で数を返す
- C04: `GroupAdminIdorApiIT#missingGroups`（削除） [IT]
- C05: `GroupAdminIdorApiIT#malformedGroupIds`（削除） [IT]
- C06: `GroupAdminIdorApiIT#missingGroupIsAudited`（削除の段） [IT]
- C07: `GroupConcurrencyIT#deleteWhileRowHeld` [IT] — 2巡目 段3で、もとの `GroupBusyLogIT#oneWarningPerBusy`（グループの行）と C09 `GroupConnectionUsageIT#rejectionAndBusy`（グループの行の排他）を1つのテストにまとめた
- C08: `GroupAdminApiIT#connections`（削除） [IT] — 2巡目 段3で `GroupConnectionUsageIT#successAndReads` から移した
- C10: `PgGroupFlowIT#createMembersAndDelete`（削除の段） [Pg-IT]
- C11: `PgGroupFlowIT#failures`（ロールの割り当てのあるグループの削除） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C10（Pg-IT）は「空のグループの削除 → 204、その後の詳細が 404」の同じ組。Pg-IT は決まりで必要なため整理の対象にしない。
- 残した（まとめない）: C07（BusyLog）と C09（ConnectionUsage）は同じ「別の接続がグループの行を FOR UPDATE で持つ」削除を起こす。OU（ログと接続）は別 → 起こし方を共有する1つのテストにまとめる候補。 段4の理由: 同じ IN で別の確認事項（ログ・接続の数）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスの文脈も違う（`GroupBusyLogIT` は出力を捕まえ、`GroupConnectionUsageIT` は接続を貸す部品を包む設定を取り込む）ため、1つのクラスにしない（共通の決まりの 2）。行を持つ部品は、どちらも既に `common/testsupport/RowLockHolder` を使う。
- 重複候補: C03（テストの部品でロールの数を返す）と C11（実際のロールの割り当ての行）は IN が違う。実際の表での `GROUP_IN_USE` の確かめは H2 の API の IT には無く、Pg-IT だけにある（role の web の PCL の「グループの削除と一覧へのロールの割り当ての反映」の表に H2 の確かめがある）。
- 削除の監査の成功の行（`GROUP_DELETED` の SUCCESS）の API での確かめは、このパッケージには無い。[要確認: 監査の全体のテスト（audit の PCL）にあるか]
- まとめた（2巡目 段3）: C07（WARN のログ）と C09（接続の数）は同じ「別の接続がグループの行を FOR UPDATE で持つ」削除で、`GroupConcurrencyIT#deleteWhileRowHeld` の1つのテストにまとめた（C09 の列を C07 に寄せた）。出力の捕まえと接続を貸す部品の包み（`ConnectionHoldRecorder`）は、捕まえる・数えるほかは何もせずに通す。

### メンバーの追加 `POST /api/admin/groups/{groupId}/members`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[グループの ID]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 存在するグループ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 存在しない・0・負の ID | | | | | | | ◯ | | | | | | |
| IN | IN-1.3 | └ 数でない ID | | | | | | | | ◯ | | | | | |
| IN | IN-2 | **[利用者の ID（本文）]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ ふつうの利用者 | ◯ | | | | | ◯ | | | | | ◯ | ◯ | |
| IN | IN-2.2 | └ 利用停止中の利用者 | | ◯ | | | | | | | | | | | |
| IN | IN-2.3 | └ 既にメンバーの利用者 | | | ◯ | | | | | | | | | | |
| IN | IN-2.4 | └ 存在しない利用者（最大の ID） | | | | | | | | | | | | | ◯ |
| IN | IN-2.5 | └ 0・負・使われていない ID（招待中の人は利用者の行を持たない） | | | | | | | | | ◯ | | | | |
| IN | IN-2.6 | └ `userId` が無い（`{}`） | | | | ◯ | | | | | | | | | |
| IN | IN-2.7 | └ `userId` が数でない | | | | | ◯ | | | | | | | | |
| IN | IN-2.8 | └ メンバーでない利用者 | | | | | | | ◯ | ◯ | | ◯ | | | |
| IN | IN-3 | **[本文の余分な項目]** | | | | | | | | | | | | | |
| IN | IN-3.1 | └ ほかのグループの `groupId`・`addedAt`・`admin` を足す | | | | | | ◯ | | | | | | | |
| IN | IN-4 | **[環境]** | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 別の接続が同じメンバーの行を確定させずに挿入している | | | | | | | | | | ◯ | | | |
| IN | IN-4.2 | └ 内部DB が PostgreSQL | | | | | | | | | | | | ◯ | ◯ |
| OU | OU-1 | **[応答]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 204 | ◯ | ◯ | | | | ◯ | | | | | ◯ | ◯ | |
| OU | OU-1.2 | └ 409 `GROUP_NO_CHANGE` | | | ◯ | | | | | | | | | | |
| OU | OU-1.3 | └ 404 `USER_NOT_FOUND` | | | | | | | | | ◯ | | | | ◯ |
| OU | OU-1.4 | └ 応答に招待中の人のメールアドレスを含まない | | | | | | | | | ◯ | | | | |
| OU | OU-1.5 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `userId` の `REQUIRED` | | | | ◯ | | | | | | | | | |
| OU | OU-1.6 | └ 400 | | | | | ◯ | | | ◯ | | | | | |
| OU | OU-1.7 | └ 404 `GROUP_NOT_FOUND` | | | | | | | ◯ | | | | | | |
| OU | OU-1.8 | └ 409 `GROUP_BUSY` | | | | | | | | | | ◯ | | | |
| OU | OU-2 | **[DB の状態]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 利用者は道のグループだけのメンバーになり、管理者の印は変わらず、追加の時刻はサーバーの時刻 | | | | | | ◯ | | | | | | | |
| OU | OU-2.2 | └ グループとメンバーの行が変わらない | | | | | | | ◯ | | ◯ | | | | |
| OU | OU-3 | **[ログ]** | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 応答の `traceId` の排他の WARN（`lockKind` は `GROUP_MEMBER_KEY`、`exceptionClass` あり）がちょうど1行、項目は決まったものだけ。ログに例外の文を含まない | | | | | | | | | | ◯ | | | |
| OU | OU-4 | **[接続]** | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 1つのスレッドが同時に持つ接続は最大 2 | | | | | | | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01: `GroupAdminApiIT#lifecycle`（1人目の追加） [IT]
- C02: `GroupAdminApiIT#lifecycle`（利用停止中の利用者の追加） [IT]
- C03: `GroupAdminApiIT#memberRules`（もう一度の追加） [IT]
- C05: `GroupAdminApiIT#memberRules`（`{}`） [IT]
- C06: `GroupAdminApiIT#memberRules`（数でない `userId`） [IT]
- C07: `GroupAdminMassAssignmentIT#addMemberIgnoresExtraFields` [IT]
- C08: `GroupAdminIdorApiIT#missingGroups`（メンバーの追加） [IT]
- C09: `GroupAdminIdorApiIT#malformedGroupIds`（メンバーの追加） [IT]
- C10: `GroupAdminIdorApiIT#missingUsers` [IT] — 4 つの ID を1列にした
- C11: `GroupConcurrencyIT#memberKeyTimeout` [IT] — 2巡目 段3で `GroupBusyLogIT#oneWarningPerBusy`（メンバーの主キー）から移した
- C12: `GroupAdminApiIT#connections`（メンバーの追加） [IT] — 2巡目 段3で `GroupConnectionUsageIT#successAndReads` から移した
- C13: `PgGroupFlowIT#createMembersAndDelete`（追加の段） [Pg-IT]
- C14: `PgGroupFlowIT#failures`（存在しない利用者） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`GroupAdminApiIT#memberRules` の存在しない利用者（最大の ID）の追加）（残す側は C10）。`GroupAdminService#addMember` は排他の後に利用者の有無をメンバーかどうかの確かめより先に見るため、グループのメンバーの顔ぶれによらず同じ分岐で `USER_NOT_FOUND` になる。C10（`GroupAdminIdorApiIT#missingUsers`）は最大の ID も回し（表の IN-2.4 に C10 の ◯ が無いのは写しの漏れ）、404 と code に加えて状態が変わらないことも確かめる。C14（Pg-IT）は決まりで必要。
- 重複候補: C08 は削除・名前の変更・外し・詳細の表の `missingGroups` と同じ1つのメソッドで、口ごとに同じ 404 を確かめる（口ごとに価値がある）。
- 監査の行の確かめ（追加の成功・NO_CHANGE）は、同時の操作の表（`GroupConcurrencyIT#sameMemberTwice`）と業務処理の単体の表にある。

### メンバーの外し `DELETE /api/admin/groups/{groupId}/members/{userId}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[グループの ID]** | | | | | | | | | | |
| IN | IN-1.1 | └ 存在するグループ | ◯ | ◯ | ◯ | | | ◯ | ◯ | | ◯ | ◯ |
| IN | IN-1.2 | └ 存在しない・0・負の ID | | | | ◯ | | | | | | |
| IN | IN-1.3 | └ 数でない ID | | | | | ◯ | | | | | |
| IN | IN-1.4 | └ 利用者が属さない、ほかのグループ | | | | | | | | ◯ | | |
| IN | IN-2 | **[利用者の ID（道）]** | | | | | | | | | | |
| IN | IN-2.1 | └ メンバーの利用者 | ◯ | ◯ | | ◯ | ◯ | | | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ メンバーでない利用者（存在する） | | | | | | | ◯ | | | |
| IN | IN-2.3 | └ 存在しない利用者（最大・負） | | | | | | | ◯ | | | |
| IN | IN-2.4 | └ 外した直後の同じ利用者 | | | ◯ | | | | | | | |
| IN | IN-2.5 | └ 数でない ID | | | | | | ◯ | | | | |
| IN | IN-3 | **[環境]** | | | | | | | | | | |
| IN | IN-3.1 | └ 内部DB が PostgreSQL | | | | | | | | | | ◯ |
| OU | OU-1 | **[応答]** | | | | | | | | | | |
| OU | OU-1.1 | └ 204 | ◯ | ◯ | | | | | | | ◯ | ◯ |
| OU | OU-1.2 | └ 409 `GROUP_NO_CHANGE` | | | ◯ | | | | ◯ | ◯ | | |
| OU | OU-1.3 | └ 404 `GROUP_NOT_FOUND` | | | | ◯ | | | | | | |
| OU | OU-1.4 | └ 400 | | | | | ◯ | ◯ | | | | |
| OU | OU-2 | **[DB の状態]** | | | | | | | | | | |
| OU | OU-2.1 | └ グループとメンバーの行が変わらない | | | | ◯ | | | ◯ | ◯ | | |
| OU | OU-3 | **[接続]** | | | | | | | | | | |
| OU | OU-3.1 | └ 1つのスレッドが同時に持つ接続は最大 2 | | | | | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `GroupAdminApiIT#lifecycle`（2人を外す段） [IT]
- C03: `GroupAdminApiIT#memberRules`（メンバーを外す） [IT]
- C04: `GroupAdminApiIT#memberRules`（外した利用者をもう一度外す） [IT]
- C05: `GroupAdminIdorApiIT#missingGroups`（メンバーの外し） [IT]
- C06: `GroupAdminIdorApiIT#malformedGroupIds`（グループの ID） [IT]
- C07: `GroupAdminIdorApiIT#malformedGroupIds`（利用者の ID） [IT]
- C08: `GroupAdminIdorApiIT#removingOthers` [IT] — 3 つの ID を1列にした
- C09: `GroupAdminIdorApiIT#anotherGroupsMember` [IT]
- C10: `GroupAdminApiIT#connections`（メンバーの外し） [IT] — 2巡目 段3で `GroupConnectionUsageIT#successAndReads` から移した
- C11: `PgGroupFlowIT#createMembersAndDelete`（外しの段） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02（`GroupAdminApiIT#memberRules` の存在しない利用者（最大の ID）の外し）（残す側は C08）。`GroupAdminService#removeMember` は排他の後に行を消し、消した行が無ければ `NO_CHANGE` にする1つの分岐で、利用者の有無を別に見ない。C08（`GroupAdminIdorApiIT#removingOthers`）は同じ最大の ID を同じメンバーのいるグループで外し、409 と code に加えて状態が変わらないことも確かめる。
- 重複候補: C01 と C03 は「メンバーを外す → 204」の同じ組（同じテストのクラス）。C01 は一連の流れの中の段で、削除の前の準備を兼ねる → C03 は C04 の前の準備として残るため、どちらも消しにくい。
- 監査の行の確かめ（外しの成功・NO_CHANGE）は API の IT には無く、業務処理の単体の表だけにある。[要確認: 監査の全体のテストにあるか]

### 管理の口の認可（7つの口 × 4つの主体）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 一覧 `GET /api/admin/groups` | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 作成 `POST /api/admin/groups` | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 詳細 `GET /api/admin/groups/{groupId}` | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 名前の変更 `PUT /api/admin/groups/{groupId}` | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | |
| IN | IN-1.5 | └ 削除 `DELETE /api/admin/groups/{groupId}`（メンバーのいないグループ） | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| IN | IN-1.6 | └ メンバーの追加 `POST .../members` | | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | |
| IN | IN-1.7 | └ メンバーの外し `DELETE .../members/{userId}` | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[主体]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 未認証 | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | |
| IN | IN-2.2 | └ 管理者の印だけを欠く利用者（すべてのスキーマに FULL・CREATE・DELETE のロールを作業ロールに持つ） | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | |
| IN | IN-2.3 | └ 管理者 | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | |
| IN | IN-2.4 | └ 停止中の管理者（既存のアクセストークン） | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ |
| OU | OU-1 | **[応答]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 200（一覧・詳細） | | | ◯ | | | | | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 201（作成） | | | | | | | ◯ | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ 204（名前の変更・削除・メンバーの追加と外し） | | | | | | | | | | | | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | |
| OU | OU-1.4 | └ 401 `AUTHENTICATION_REQUIRED` | ◯ | | | ◯ | ◯ | | | ◯ | ◯ | | | ◯ | ◯ | | | ◯ | ◯ | | | ◯ | ◯ | | | ◯ | ◯ | | | ◯ |
| OU | OU-1.5 | └ 403 `ACCESS_DENIED` | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | | | ◯ | | |
| OU | OU-2 | **[DB の状態]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 拒否の後にグループ（名前・キー・更新の時刻）とメンバーの行が変わらない | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupAdminAuthorizationApiIT#authorization`（LIST by ANONYMOUS） [IT]
- C02: `GroupAdminAuthorizationApiIT#authorization`（LIST by FULL_ROLE_WITHOUT_ADMIN_FLAG） [IT]
- C03: `GroupAdminAuthorizationApiIT#authorization`（LIST by ADMIN） [IT]
- C04: `GroupAdminAuthorizationApiIT#authorization`（LIST by SUSPENDED_ADMIN） [IT]
- C05: `GroupAdminAuthorizationApiIT#authorization`（CREATE by ANONYMOUS） [IT]
- C06: `GroupAdminAuthorizationApiIT#authorization`（CREATE by FULL_ROLE_WITHOUT_ADMIN_FLAG） [IT]
- C07: `GroupAdminAuthorizationApiIT#authorization`（CREATE by ADMIN） [IT]
- C08: `GroupAdminAuthorizationApiIT#authorization`（CREATE by SUSPENDED_ADMIN） [IT]
- C09: `GroupAdminAuthorizationApiIT#authorization`（DETAIL by ANONYMOUS） [IT]
- C10: `GroupAdminAuthorizationApiIT#authorization`（DETAIL by FULL_ROLE_WITHOUT_ADMIN_FLAG） [IT]
- C11: `GroupAdminAuthorizationApiIT#authorization`（DETAIL by ADMIN） [IT]
- C12: `GroupAdminAuthorizationApiIT#authorization`（DETAIL by SUSPENDED_ADMIN） [IT]
- C13: `GroupAdminAuthorizationApiIT#authorization`（RENAME by ANONYMOUS） [IT]
- C14: `GroupAdminAuthorizationApiIT#authorization`（RENAME by FULL_ROLE_WITHOUT_ADMIN_FLAG） [IT]
- C15: `GroupAdminAuthorizationApiIT#authorization`（RENAME by ADMIN） [IT]
- C16: `GroupAdminAuthorizationApiIT#authorization`（RENAME by SUSPENDED_ADMIN） [IT]
- C17: `GroupAdminAuthorizationApiIT#authorization`（DELETE by ANONYMOUS） [IT]
- C18: `GroupAdminAuthorizationApiIT#authorization`（DELETE by FULL_ROLE_WITHOUT_ADMIN_FLAG） [IT]
- C19: `GroupAdminAuthorizationApiIT#authorization`（DELETE by ADMIN） [IT]
- C20: `GroupAdminAuthorizationApiIT#authorization`（DELETE by SUSPENDED_ADMIN） [IT]
- C21: `GroupAdminAuthorizationApiIT#authorization`（ADD_MEMBER by ANONYMOUS） [IT]
- C22: `GroupAdminAuthorizationApiIT#authorization`（ADD_MEMBER by FULL_ROLE_WITHOUT_ADMIN_FLAG） [IT]
- C23: `GroupAdminAuthorizationApiIT#authorization`（ADD_MEMBER by ADMIN） [IT]
- C24: `GroupAdminAuthorizationApiIT#authorization`（ADD_MEMBER by SUSPENDED_ADMIN） [IT]
- C25: `GroupAdminAuthorizationApiIT#authorization`（REMOVE_MEMBER by ANONYMOUS） [IT]
- C26: `GroupAdminAuthorizationApiIT#authorization`（REMOVE_MEMBER by FULL_ROLE_WITHOUT_ADMIN_FLAG） [IT]
- C27: `GroupAdminAuthorizationApiIT#authorization`（REMOVE_MEMBER by ADMIN） [IT]
- C28: `GroupAdminAuthorizationApiIT#authorization`（REMOVE_MEMBER by SUSPENDED_ADMIN） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 管理者の列（C03・C07・C11・C15・C19・C23・C27）は、各口の表の成功の列（作成の C01、名前の変更の C01、削除の C02、メンバーの追加の C01 など）と同じ OU（成功の状態コード）を持つ。認可の表は決まり（`team.md` の権限ごとの 401・403・200 の表）で必要なため、まとめる候補にとどめる（各口の表の側の成功の列は応答の形も確かめるため、消す候補にはしない）。 段4の理由: 認可の表は既に口と主体の表（`@ParameterizedTest`）の形で、各口の表の側の列は応答の形も確かめ、どちらも他方に含まれない。
- 重複候補: 未認証と停止中の管理者は、同じ口で同じ OU（401 `AUTHENTICATION_REQUIRED` と状態が変わらない）になる。主体の作り方が違う（トークンなし・停止中の既存のトークン）ため、どちらも認証の失敗の場合として残す（決まりで必要）。
- 管理者の列は拒否の後の状態の確かめ（OU-2.1）をしない。
- role の web の PCL の「管理の口の認可」の4つの表（主体ごと）と同じ作り（末尾の「role との対応」を参照）。

### 同時の操作の順（グループの行の排他とメンバーの主キー）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[先の側（待ち合わせの口で止める）]** | | | | | | |
| IN | IN-1.1 | └ 削除が排他の後で止まる | ◯ | | | | | |
| IN | IN-1.2 | └ メンバーの追加が排他の後で止まる | | ◯ | | | | |
| IN | IN-1.3 | └ 同じメンバーの追加が書いた後で止まる | | | ◯ | | | |
| IN | IN-1.4 | └ 名前の変更が排他の後で止まり、グループの行の排他の上限（3 秒）を過ぎても放さない | | | | ◯ | ◯ | ◯ |
| IN | IN-2 | **[後の側]** | | | | | | |
| IN | IN-2.1 | └ 同じグループへのメンバーの追加（排他の前の口を通った後に先の側を放す） | ◯ | | | | | |
| IN | IN-2.2 | └ 同じグループの削除（排他の前の口を通った後に先の側を放す） | | ◯ | | | | |
| IN | IN-2.3 | └ 同じメンバーの追加（排他の前の口を通った後に先の側を放す） | | | ◯ | | | |
| IN | IN-2.4 | └ 同じグループの削除（先の側を放す前に送る） | | | | ◯ | | |
| IN | IN-2.5 | └ 同じグループへのメンバーの追加（先の側を放す前に送る） | | | | | ◯ | |
| OU | OU-1 | **[応答]** | | | | | | |
| OU | OU-1.1 | └ 先の側の削除は 204、後の側の追加は 404 `GROUP_NOT_FOUND` | ◯ | | | | | |
| OU | OU-1.2 | └ 先の側の追加は 204、後の側の削除は 409 `GROUP_IN_USE`（`members` 1） | | ◯ | | | | |
| OU | OU-1.3 | └ 先の側の追加は 204、後の側の追加は 409 `GROUP_NO_CHANGE` | | | ◯ | | | |
| OU | OU-1.4 | └ 後の側は 409 `GROUP_BUSY` | | | | ◯ | ◯ | |
| OU | OU-1.5 | └ 先の側は放すまで終わらず、放した後に 204 | | | | | | ◯ |
| OU | OU-2 | **[DB の状態]** | | | | | | |
| OU | OU-2.1 | └ グループの行もメンバーの行も 0 | ◯ | | | | | |
| OU | OU-2.2 | └ グループの行もメンバーの行も 1 | | ◯ | | | | |
| OU | OU-2.3 | └ メンバーの行は 1 | | | ◯ | | | |
| OU | OU-2.4 | └ グループの行は残る | | | | ◯ | | |
| OU | OU-2.5 | └ メンバーの行は 0 | | | | | ◯ | |
| OU | OU-2.6 | └ 名前は先の側の新しい名前 | | | | | | ◯ |
| OU | OU-3 | **[監査]** | | | | | | |
| OU | OU-3.1 | └ `GROUP_MEMBER_ADDED` の FAILURE（理由 `NO_CHANGE`）がちょうど1行 | | | ◯ | | | |
| OU | OU-3.2 | └ `GROUP_DELETED` の行が無い（BUSY は残さない） | | | | ◯ | | |
| OU | OU-3.3 | └ `GROUP_MEMBER_ADDED` の行が無い（BUSY は残さない） | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `GroupConcurrencyIT#deleteThenAdd` [IT] — #1
- C02: `GroupConcurrencyIT#addThenDelete` [IT] — #1
- C03: `GroupConcurrencyIT#sameMemberTwice` [IT] — #5
- C04: `GroupConcurrencyIT#rowLockTimeout`（後の側の削除） [IT] — #6。C04〜C06 は1つの流れで、要求ごとに列を分けた
- C05: `GroupConcurrencyIT#rowLockTimeout`（後の側のメンバーの追加） [IT]
- C06: `GroupConcurrencyIT#rowLockTimeout`（先の側の名前の変更） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 は削除の表の C07（BusyLog）・C09（ConnectionUsage）と同じ 409 `GROUP_BUSY` だが、起こし方（待ち合わせの口で止めるか、別の接続の FOR UPDATE か）と OU（監査か、ログ・接続か）が違う。
- 重複候補: C03 は業務処理の単体の表（メンバーの追加と外しの C03・C05）と同じ NO_CHANGE。IT は実際の排他の順で最新の状態を読むことを確かめる。
- テストのクラスの説明のとおり、#1 では後の側が排他の待ちに入る前に先の側が放されうるため、「後の側が排他の待ちを通った」ことまでは保証しない。待つ経路は C04・C05 が受け持つ。
- role の web の PCL の「同時の操作の順（ロールの行・グループの行・作業ロールの保存）」には、ロールの割り当てとグループの削除の重なりがある。グループの行の排他を使う点が共通。

### HTTP の指標のパスの型 `http.server.requests`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[操作]** | |
| IN | IN-1.1 | └ 7つの口をそれぞれ1回以上呼ぶ | ◯ |
| OU | OU-1 | **[指標]** | |
| OU | OU-1.1 | └ `uri` のタグはグループの4つの道の型だけで、数の ID を含まない | ◯ |
| OU | OU-1.2 | └ `POST /api/admin/groups` の 201 の計時が1件以上 | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupAdminMetricsIT#uriTemplates` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し。role の web の PCL の同じ名前の表（`RoleAdminMetricsIT`）と同じ作り（末尾の「role との対応」を参照）。

## 構造の決まり

### 構造の決まり（group の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[規則]** |   |   |   |   |
| IN | IN-1.3 | └ group.store を使うのは group.service だけ | ◯ |   |   |   |
| IN | IN-1.4 | └ group.service は EntityManager を使わない |   | ◯ |   |   |
| IN | IN-1.5 | └ group.repository は書き込みの方法・`@Modifying` を持たず、`CrudRepository`・`ListCrudRepository` を継がない |   |   | ◯ |   |
| IN | IN-1.6 | └ `@Transactional`（Spring・Jakarta）を付けず、`TransactionTemplate` を使うのは group.service だけ |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |
| OU | OU-1.1 | └ 規則に違反するクラス・メソッドが無い | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 規則が空振りしない（比べの依存が実際にある: service → store、store → EntityManager、user.repository の `@Modifying` と CrudRepository、service → TransactionTemplate） | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C03: `GroupBoundaryArchitectureTest#onlyServiceUsesStore` [Arch]
- C04: `GroupBoundaryArchitectureTest#serviceDoesNotUseEntityManager` [Arch]
- C05: `GroupBoundaryArchitectureTest#repositoryIsReadOnly` [Arch]
- C06: `GroupBoundaryArchitectureTest#transactionsOnlyInService` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無し（規則ごとに1列）。全体の層の決まり（`ArchitectureTest`）と重なる規則（トランザクションの境界など）があるかは、common の PCL と見比べる。[要確認]
- role の `RoleBoundaryArchitectureTest`（role の web の PCL の「構造の決まり（role の境界）」）と同じ作りの規則が多い（末尾の「role との対応」を参照）。
- まとめた（機能の境界の表）: C01（`GroupBoundaryArchitectureTest#groupDoesNotDependOnItsUsers`。group は role・audit・useradmin に依存しない）と C02（`#onlyRoleAndAuditDependOnGroup`。group の外で group に依存してよいのは role と audit だけ）を、`FeatureDependencyArchitectureTest` の1つの表（group の行。ほかの行のうち group を書くのは role と audit の行だけ）へ移し、列を外した（依頼者の承認による。`docs/pcl/backend/architecture.md` の依存してよい先の表の C23 と、被依存の表の C10）。OU-1.2 の比べの依存のうち group → user・audit → group・role → group.service は、表の「使う」先の実在の確かめに移った。

## role との対応

role のテストは group のテストをもとに作られたものが多く、下の表は IN・OU の組（と多くはテストのメソッドの名前）が role の表と対応する。共通化するときは、名前の値の型・問題の種類の一覧・API の道・監査の種類などを引数にした1つのパラメーターのテスト（または共通のテストの部品）にまとめる候補になる。role の表は `docs/pcl/backend/role-core.md` と `docs/pcl/backend/role-web.md` にある。

段4でも、下の表の候補はどれも残した（まとめない）。理由: 名前の値・検証の結果・理由の列挙・道・code・監査の種類が機能ごとに別の型で、共通の型が無い。1つの表にするには、それらを写す部品を挟んだ機能をまたぐ共通のテスト（common に置く大きな部品）が要り、データだけが違う同じ形のテスト（共通の決まりの 1）に当たらない。機能ごとの `SecretLeakIT` と認可の表は決まりで要り、機能ごとに残す（3巡目 伏せ字で、機能ごとの `SecretLeakIT` は `ApplicationSecretLeakIT` にまとめて消した）。Pg-IT は内部DB の種類が違うため1つの文脈にできない。段4で group と role の間でまとめたのは、接続の数を記録する部品（`common/testsupport/ConnectionHoldRecorder`）と、それで要求を1つ送って最大を返す補助（`#held`）だけ（「グループの作成」などの表の `GroupConnectionUsageIT` の列）。待ち合わせの口（`TestGroupBarrier`・`TestRoleBarrier`）は、止める・知らせるの中身を段2で `common/testsupport/OperationGateBarrier` に寄せ済みで、残る差は各機能の本番の口（`GroupBarrier`・`RoleBarrier`）の型（操作の列挙・鍵の決まり）に合わせた写しのため、1つにしなかった。

| group の表（このファイル） | role の表 | 対応の度合い | 共通化の候補 |
|---|---|---|---|
| GroupName（名前の検証） | role-core: RoleName（名前の検証） | 列 C01〜C26 の IN・OU とメソッドの名前がすべて同じ（`GroupNameTest`・`GroupNamePropertyTest` と `RoleNameTest`・`RoleNameKeyPropertyTest`） | 最も強い候補。名前の値の型（parse・Valid・Invalid・理由）を引数にした1つの Unit と1つの Prop にまとめられる。2巡目 段3で、確かめの本体を `role/testsupport/AbstractEntityNameTest`・`AbstractEntityNamePropertyTest` に寄せ、型ごとのテストは型の口（`EntityNameType`）を渡す形にまとめた（本体は変えていない） |
| GroupName（キーと同値） | role-core: RoleName（キーと同値） | C01〜C09 が同じ。role には全角が別のキーになる性質ベースのテストが1つ多い | 上と同じ（2巡目 段3でまとめた。全角が別のキーになる性質は role の `RoleNameKeyPropertyTest` に残した） |
| GroupProblemTypes・GroupProblemTypeCatalog | role-core: RoleProblemTypes・RoleProblemTypeCatalog | 9 列のメソッドの名前と OU の形が同じ（code と状態コード・拒否の理由の写し・監査の失敗の理由・二言語・一覧・登録の表・重なりの拒否）。code の値だけが違う | 問題の種類の一覧と写しの表を引数にした共通のテスト。段4で、二言語・一覧・登録の表をルートのパッケージの `ProblemTypeCatalogsTest` の表にまとめ、重なりの拒否（C09）は消した（common の `ProblemTypeRegistryTest` が受け持つ）。code と状態コード・拒否の理由の写し・監査の失敗の理由は、拒否の理由の型が機能ごとに別のため残した |
| GroupAuditEvent | role-core: RoleAuditEvent | 成功・失敗・組み合わせの不整合・個人の値の項目が無いことの形が同じ。role には割り当て・反映などの操作の列が多い | 共通の形（成功・失敗・不整合・項目名）だけを共通にする候補 |
| GroupAuditDetail | role-core: RoleAuditDetail | Name・Rename・InUse の null と負の数の拒否が対応する。role の detail は形が多く、対応は一部 | 弱い |
| GroupStoreTransactions | role-core: RoleStoreTransactions | 4 列が同じ（違反で例外なく巻き戻る・拒否で巻き戻る・成功で確定・印なしでは確定で例外）。メソッドの名前は C01 だけ違う | 強い候補。store と名前の作り方を引数にできる |
| GroupStore（排他・作成・名前の変更・メンバーの書き込み・削除） | role-core: RoleStore（ロールの排他・作成・名前の変更・権限の書き込み・削除） | 名前のキーの違反（待たない）・削除の外部キーの違反・存在しない ID の排他・通常の経路が対応する。group はメンバーの主キーの待ち、role は行の排他の上限切れを持つ | 名前のキーの違反と通常の経路だけを共通にする候補 |
| StoreFailureClassifier | role-core: RoleStoreClassifier | 上限切れ（H2 の code・40001）・名前のキーの一意の違反（名前あり・なし）・待った後の違反・想定外・結果の型への写しと想定外の包み・上限切れの WARN 1件が同じ形 | 強い候補。制約の名前と期待の区分を表にしたパラメーターのテスト |
| GroupAdminService（作成・名前の変更） | role-core: RoleAdminService（作成・名前の変更） | 入力の誤り・作成の成功・作成の重なり（書く前と一意の違反）・Busy・名前の変更（無い・同じ・重なり・大文字と小文字だけ・一意の違反）が1対1で対応する | 中。モックの組み立てが store ごとに違う |
| GroupAdminService（削除） | role-core: RoleAdminService（削除） | 使用中の拒否と、外部キーの違反の後の数え直しが対応する | 中 |
| グループの作成 `POST /api/admin/groups` | role-web: ロールの作成 `POST /api/admin/roles` | 名前の入力の誤り・重なり・全角・Problem Details（日英）・一括代入・違反の経路 #2（監査・接続・漏れの TRACE。INFO の回は段3で両方から消した）・名前の鍵の待ち（BUSY）・BUSY の WARN が対応する | 強い候補。道と code の接頭辞を引数にできる |
| グループの名前の変更 `PUT /api/admin/groups/{groupId}` | role-web: ロールの名前の変更 `PUT /api/admin/roles/{roleId}` | 名前の入力の誤り・ほかの名前の大文字・大文字と小文字だけ・同じ名前・一括代入・違反の監査・接続が対応する | 強い候補 |
| グループの一覧と詳細 | role-web: ロールの一覧と詳細 | `page=0`・`page=abc`・超えるページ・存在しない詳細の Problem Details・接続（一覧・詳細・存在しない詳細）が対応する | 強い候補 |
| グループの削除 | role-web: ロールの削除 | 使用中・存在しない ID・行を持たれた削除の接続が対応する | 中 |
| 一覧・詳細・名前の変更・削除・メンバーの各表の `GroupAdminIdorApiIT#missingGroups`・`#malformedGroupIds` | role-web: ロールの ID の差し替え（IDOR）の `RoleIdorApiIT#missingIds`・`#notAnInteger` | 存在しない・0・負の ID → 404、数でない ID → 400 の組が同じ | 強い候補（道の一覧を引数に） |
| 管理の口の認可（7つの口 × 4つの主体） | role-web: 管理の口の認可（主体ごとの4つの表） | 主体（未認証・管理者の印だけを欠く利用者・管理者・停止中の管理者）と OU（401・403・成功・状態が変わらない）が同じで、口だけが違う | 強い候補。口と成功の状態コードの表を引数にした共通のテストの部品（決まりで必要なため、消さずにまとめる） |
| HTTP の指標のパスの型 | role-web: HTTP の指標のパスの型 | 道の型だけを `uri` に出し数の ID を含まないことが同じ | 強い候補（道の型の一覧を引数に） |
| 構造の決まり（group の境界） | role-web: 構造の決まり（role の境界） | store を使うのは service だけ・repository は読み取りだけ・トランザクションは service の `TransactionTemplate` だけ・service は EntityManager を使わない、の4つが同じ形 | 中。パッケージの名前を引数にした共通の規則の部品 |
| 作成・詳細・追加・外し・削除の各表の `PgGroupFlowIT` | role-core: 内部DB を PostgreSQL にしたロールの管理と割り当ての代表の流れ（`PgRoleFlowIT`） | H2 の API の結合テストと同じ期待を PostgreSQL で流す形が同じ | まとめない（Pg-IT は決まりで必要） |

- 外した（3巡目 伏せ字）: 「ログと応答への個人の値の漏れ（TRACE）」と role-web の「ログと応答への秘密・個人の値の漏れ（TRACE）」の対応の行。`GroupSecretLeakIT`・`RoleSecretLeakIT` を消し、両方の表を外したため（主な流れは `ApplicationSecretLeakIT` の `#groupMembers`・`Roles` の組が受け持つ）。
- 対応が無いもの: GroupMember・Group・GroupMembership、GroupRepository（role の repository は権限の設定の木が主で形が違う）、GroupMembershipQuery（role へ渡す口）、メンバーの追加と外しの API、同時の操作の順（グループの行の排他）。
