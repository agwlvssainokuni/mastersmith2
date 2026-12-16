# 利用者の管理（useradmin）のテストの PCL

`backend/src/test/java/cherry/mastersmith/useradmin/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/useradmin/UserAdminBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/useradmin/domain/RejectionPolicyTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/useradmin/domain/UserAdminAuditEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/useradmin/domain/UserAdminProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/useradmin/postgres/PgUserAdminFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/service/ResetLoginConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/service/SuspendWhileLoginIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/service/UserAdminConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/service/UserAdminOperationsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/service/UserAdminProblemTypeCatalogTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/ProblemTypeCatalogsTest.java` | [Unit]（段4で作った、機能をまたぐ問題の種類の表。もとの `UserAdminProblemTypesTest#bilingualWithoutUserValues`・`UserAdminProblemTypeCatalogTest#returnsAll`・`#registryAcceptsItWithUserAccount` をまとめた。useradmin の行だけをこの PCL に置く） |
| `backend/src/test/java/cherry/mastersmith/useradmin/service/UserAdminServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/SearchTextConverterTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminAuthorizationApiIT.java` | [IT]（段4で、`UserAdminListApiIT`・`UserAdminProfileApiIT`・`UserAdminOperationsApiIT` の `authorization` を、7つの口 × 4つの主体の表（`@MethodSource`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminListApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminListQueryCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminMassAssignmentIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminOperationsApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminProfileApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminRequestContextResolverTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminResetLoginFailuresApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminSecretLeakIT.java` | [IT]（2巡目 段1で、同じ6つの上限切れを起こしていた `UserAdminBusyApiIT` の確かめを `#operationsTraceLevel` にまとめた） |
| `backend/src/test/java/cherry/mastersmith/useradmin/web/UserAdminWebTypesTest.java` | [Unit] |

## 表の目次

1. RejectionPolicy（5つの操作の拒否の判定）（29 列）
2. UserAdminAuditEvent（管理の操作の監査の出来事）と理由の写し（7 列）
3. UserAdminProblemTypes・UserAdminProblemTypeCatalog（問題の種類）（6 列）
4. 要求の値の型（SearchTextConverter・UserAdminWebTypes）（7 列）
5. UserAdminRequestContextResolver（要求の文脈の読み取り）（8 列）
6. 利用者の一覧：ページ・検索の文字の誤り・空のページ・認可（24 列）
7. 利用者の一覧：行の中身・並び・ロックの見え方・問い合わせの数（18 列）
8. 表示名と言語の変更（21 列）
9. 一括代入の防止（自分の設定・パスワードの API）（3 列）
10. 5つの管理の操作：成功と効果（UserAdminService・`POST /api/admin/users/{userId}/...`）（27 列）
11. 5つの管理の操作：拒否（業務の拒否・対象がいない・ID の形）（32 列）
12. 5つの管理の操作：認可と操作する人の確かめ直し（9 列）
13. 5つの管理の操作：混み合い（行の排他の上限切れ）と途中の失敗（14 列）
14. 5つの管理の操作：同時の重なり（UserAdminConcurrencyIT・ResetLoginConcurrencyIT・SuspendWhileLoginIT）（10 列）
15. 利用者の管理の秘密の漏れ（UserAdminSecretLeakIT）（2 列）
16. 利用者の管理の機能の境界（UserAdminBoundaryArchitectureTest）（8 列）

## 重複候補の要約

この PCL 全体（16 枚の表・225 列）で、変換メモに「重複候補」として挙げた組は 31 件です（「重複ではない」と判断したものを除く）。段3（重複を消す）で、下の 1. の `UserAdminBusyLogTraceIT` と、7. の `UserAdminSecretLeakIT` の INFO の2つを消しました（合わせて 4 列）。段4（重複をまとめる）で、3つのクラスに散っていた管理の API の認可の確かめ（未認証の 401・管理者でない利用者の 403・停止中の管理者の 401・管理者の成功）を、`team.md` の「権限ごとの API の認可のテストの共通の形」に沿って1つの表（`UserAdminAuthorizationApiIT#authorization`、7つの口 × 4つの主体 = 28 行）にまとめた。403 を確かめる利用者は、業務データの権限をすべて持ち管理者の印だけを欠く利用者にした（もとは権限の無い一般の利用者。判定は管理者の印だけで決まり、同じ分岐を通る）。もとの行（主体と口の組）は全部残し、もとは一部の口だけで見ていた監査の行と状態の確かめを、すべての口で行う。停止中の管理者の行は、`SuspendedUserAuthenticationIT#suspendedAdministrator`（別の口）に任せず表に残した（その確かめは利用者の管理の口の対象の行が変わらないことを見ないため）。あわせて、`UserAdminMassAssignmentIT` の自分の設定の API の2つ（ロックの無い利用者とロック中の利用者）を、データだけが違う同じ形のため1つの表（`#preferences`、2つの行）にした。そのほかのまとめる候補は、片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）・層が違う組・性質ベースのテストとの重なりのため、各表の変換メモに「残した（まとめない）」と理由を書きました。目立つものは次のとおりです。

2巡目 段1（テストの時間）で、`UserAdminBusyApiIT`（クラスごと）の確かめを `UserAdminSecretLeakIT#operationsTraceLevel` に移した（同じ6つの上限切れを2つのクラスで起こしていた）。混み合いの表の C09〜C14 は、移した先のメソッドの名前に書き換えた（列は消していない）。

1. 消した: `UserAdminBusyLogTraceIT`（クラスごと）。`UserAdminBusyApiIT#grantAdmin`・`#suspendWhileRefreshTokensAreHeld` と同じ行を持ち続けて同じ 409 を起こしてログの結び付きを見ていたが、`UserAdminSecretLeakIT#operationsTraceLevel` が同じ2つの経路を含む6つの上限切れで、同じ traceId のアプリの WARN が2行（排他の失敗と変換の境界が1行ずつ）であることを確かめる（残す側）。
2. 同じ層で同じ組（まとめる候補として残した）: `UserAdminOperationsApiIT#rejections` の戻すものが無い利用者の回と `UserAdminResetLoginFailuresApiIT#nothingToReset`（失敗0回）。`UserAdminOperationsApiIT#successes` の戻すの回と `UserAdminResetLoginFailuresApiIT#lockedUserLogsInAfterReset`。 段4でも残した（まとめない）: 片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
3. 同じ層で同じ組: `UserAdminListQueryCountIT#fullPage`（検索あり）と `#doesNotGrowWithRows`（20 件の回を含む）。`UserAdminOperationsApiIT#flagChangeTakesEffectOnTheNextRequest` と `#revokeThenForbiddenIsAudited`（外した直後の 403）。
4. 同じ値を2つの層で繰り返す: `UserAdminServiceTest#invalidPage` と `UserAdminListApiIT#inputErrors` の同じ4つのページの値。`UserAdminProblemTypesTest#codeAndStatus` と `UserAdminProblemTypeCatalogTest#userNotFoundIsNotCollectedHere` の5つの code の並び。段4で、問題の種類の表の機能をまたいで同じ形の3列（文言・一覧が all() と同じ・登録簿に重ならずに集まる）を、ルートのパッケージの `ProblemTypeCatalogsTest` の useradmin の行にまとめた（問題の種類の表の変換メモを参照）。
5. 例の列と性質ベースのテストの重なり: `RejectionPolicyTest` の例の 24 列と3つの性質ベースのテスト（性質ベースは決まりで必要なため残し、単純な「拒否なし」の例をまとめる候補）。 段4でも残した（まとめない）: 例の列を外す・絞る形は共通の決まりの 4 に当たるため。
6. 層の違う同じ組（価値ありと判断）: `UserAdminServiceTest` と `UserAdminOperationsApiIT`・`UserAdminOperationsIT` の多く。IT は実際の DB・応答の code・監査を見る。
7. 決まりで必要なため消さない組: `PgUserAdminFlowIT`（[Pg-IT]）と H2 の同じ組、`UserAdminSecretLeakIT` の TRACE の2つ、各 API の 401・403 の表（段4で `UserAdminAuthorizationApiIT` の1つの表にまとめた）。`UserAdminSecretLeakIT` の INFO の2つ（`#infoLevel`・`#operationsInfoLevel`）は消した（本体にログの水準で分かれる経路は無く、TRACE の出力は INFO の行をすべて含む）。
8. 残した: `UserAdminBoundaryArchitectureTest#userDoesNotDependOnAuth`（`UserBoundaryArchitectureTest` と同じ規則）と `#transactionsOnlyInService`（全体の `ArchitectureTest` より厳しい）。全体の `ArchitectureTest` の規則に含まれないため。

## 表

## domain

### RejectionPolicy（5つの操作の拒否の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ GRANT_ADMIN | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ REVOKE_ADMIN |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ SUSPEND |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ RESUME |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ RESET_LOGIN_FAILURES |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 5つの操作それぞれ（すべての理由について当てはまるかを問う） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 任意の操作と、6つの事実の任意の組（性質ベース） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[事実の組（印の付いた事実が成り立つ）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 対象がいる |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 対象は操作する人自身 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 対象は停止中 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 対象は管理者 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 対象はロックの解除ができる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 操作で有効な管理者が 0 人になる | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 事実の組が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[decide の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ USER_NOT_FOUND | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ SELF_OPERATION |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ TARGET_SUSPENDED |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ NO_CHANGE |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ LAST_ACTIVE_ADMIN |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 拒否しない（空） |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[当てはまる理由（applies）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 付ける: 4つ（最後の管理者を除く）・外す: 5つすべて・停止: 4つ（停止中を除く）・解く: 3つ・ロックの解除: 2つ（いない・変化なし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 返した理由はその操作に当てはまり、条件が成り立つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 返した理由より前の当てはまる理由は成り立たない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ 当てはまる理由がどれも成り立たないときに限り拒否しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RejectionPolicyTest#missingTargetComesFirst`（GRANT_ADMIN。対象のいない事実の組2つを1列） [Unit]
- C02: `RejectionPolicyTest#missingTargetComesFirst`（REVOKE_ADMIN。対象のいない事実の組2つを1列） [Unit]
- C03: `RejectionPolicyTest#missingTargetComesFirst`（SUSPEND。対象のいない事実の組2つを1列） [Unit]
- C04: `RejectionPolicyTest#missingTargetComesFirst`（RESUME。対象のいない事実の組2つを1列） [Unit]
- C05: `RejectionPolicyTest#missingTargetComesFirst`（RESET_LOGIN_FAILURES。対象のいない事実の組2つを1列） [Unit]
- C06: `RejectionPolicyTest#grantAdmin`（自分自身） [Unit]
- C07: `RejectionPolicyTest#grantAdmin`（停止中） [Unit]
- C08: `RejectionPolicyTest#grantAdmin`（もう管理者） [Unit]
- C09: `RejectionPolicyTest#grantAdmin`（拒否なし） [Unit]
- C10: `RejectionPolicyTest#grantAdmin`（0 人になる事実でも拒否なし） [Unit]
- C11: `RejectionPolicyTest#revokeAdmin`（停止中） [Unit]
- C12: `RejectionPolicyTest#revokeAdmin`（管理者でない） [Unit]
- C13: `RejectionPolicyTest#revokeAdmin`（最後の管理者） [Unit]
- C14: `RejectionPolicyTest#revokeAdmin`（拒否なし） [Unit]
- C15: `RejectionPolicyTest#suspend`（自分自身） [Unit]
- C16: `RejectionPolicyTest#suspend`（もう停止中） [Unit]
- C17: `RejectionPolicyTest#suspend`（最後の管理者） [Unit]
- C18: `RejectionPolicyTest#suspend`（拒否なし） [Unit]
- C19: `RejectionPolicyTest#resume`（自分自身） [Unit]
- C20: `RejectionPolicyTest#resume`（停止していない） [Unit]
- C21: `RejectionPolicyTest#resume`（拒否なし） [Unit]
- C22: `RejectionPolicyTest#resume`（0 人になる事実でも拒否なし） [Unit]
- C23: `RejectionPolicyTest#resetLoginFailures`（自分自身・停止中でも拒否なし） [Unit]
- C24: `RejectionPolicyTest#resetLoginFailures`（解除できない） [Unit]
- C25: `RejectionPolicyTest#nullInputs`（2つの null を1列） [Unit]
- C26: `RejectionPolicyTest#applicability` [Unit]
- C27: `RejectionPolicyTest#returnedReasonAppliesAndHolds` [Prop]
- C28: `RejectionPolicyTest#earlierReasonsDoNotHold` [Prop]
- C29: `RejectionPolicyTest#notRejectedWhenNothingHolds` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C24（例の列）と C27〜C29（性質ベース）は、判定の順と結果が重なる。性質ベースのテストは 6 つの真偽の全組（64 通り×5 操作）を乱数で通るが、例の列は BR2.1 の順を読み手に示す見本として残す価値あり。性質ベースのテストは決まりで必要なため消す候補にしない。例の列のうち、性質ベースでも必ず通る単純な組（C09・C14・C18 の「拒否なし」）はまとめる候補（小さい）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01〜C05 は、操作だけが違う同じ組（`@EnumSource` の5回）。理由の順の決まり（いない対象は最初）を全操作で見るため、重複ではない。
- 操作ごとの拒否の応答（409 の code・監査）は、下の各操作の表（`UserAdminServiceTest`・`UserAdminOperationsApiIT`・`UserAdminResetLoginFailuresApiIT`）で見る。
### UserAdminAuditEvent（管理の操作の監査の出来事）と理由の写し

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** | | | | | | | |
| IN | IN-1.1 | └ 失敗（外す・最後の管理者）で作る | ◯ | | | | | | |
| IN | IN-1.2 | └ 成功（停止）で作る | | ◯ | | | | | |
| IN | IN-1.3 | └ 成功なのに失敗の理由を持たせて直接作る | | | ◯ | | | | |
| IN | IN-1.4 | └ 失敗なのに理由なしで直接作る | | | | ◯ | | | |
| IN | IN-1.5 | └ 失敗の作り方に理由 null を渡す | | | | | ◯ | | |
| IN | IN-1.6 | └ 失敗（付ける・対象がいない）で、要求の対象の ID が負の値 | | | | | | ◯ | |
| IN | IN-1.7 | └ 拒否の理由（USER_NOT_FOUND・SELF_OPERATION・TARGET_SUSPENDED・NO_CHANGE・LAST_ACTIVE_ADMIN）から監査の失敗の理由へ写す | | | | | | | ◯ |
| OU | OU-1 | **[項目]** | | | | | | | |
| OU | OU-1.1 | └ 項目は操作・操作した人・対象・成否・失敗・時刻・IP・UA・トレースの9つだけ（アドレス・名前・検索の文字・失敗の回数・トークンを持たない） | ◯ | | | | | | |
| OU | OU-1.2 | └ toString に @・email・displayName が出ない | ◯ | | | | | | |
| OU | OU-1.3 | └ 成功は失敗の理由なし、送り手の IP・UA・トレースを持つ | | ◯ | | | | | |
| OU | OU-1.4 | └ IllegalArgumentException | | | ◯ | ◯ | | | |
| OU | OU-1.5 | └ NullPointerException | | | | | ◯ | | |
| OU | OU-1.6 | └ 対象は要求どおりの値（いなくても）、操作した人も持つ | | | | | | ◯ | |
| OU | OU-2 | **[理由の写し]** | | | | | | | |
| OU | OU-2.1 | └ 同じ名前の監査の失敗の理由になる | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminAuditEventTest#noPersonalValues` [Unit]
- C02: `UserAdminAuditEventTest#successAndFailure`（成功） [Unit]
- C03: `UserAdminAuditEventTest#successAndFailure`（成功なのに理由あり） [Unit]
- C04: `UserAdminAuditEventTest#successAndFailure`（失敗なのに理由なし） [Unit]
- C05: `UserAdminAuditEventTest#successAndFailure`（理由 null） [Unit]
- C06: `UserAdminAuditEventTest#keepsRequestedTarget` [Unit]
- C07: `UserAdminAuditEventTest#reasonsMapByName`（`@EnumSource` の5回。どの値も同じ IN 区分・同じ OU のため1列にした） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- 監査の行に実際に書かれる値は、下の監査の表（`UserAdminOperationsIT`・`UserAdminOperationsApiIT`）で見る。

### UserAdminProblemTypes・UserAdminProblemTypeCatalog（問題の種類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** | | | | | | |
| IN | IN-1.1 | └ UserAdminProblemTypes.all() | ◯ | | ◯ | | | |
| IN | IN-1.2 | └ 拒否の理由（全値と null）から問題の種類を引く | | ◯ | | | | |
| IN | IN-1.3 | └ UserAdminProblemTypeCatalog | | | | ◯ | ◯ | |
| IN | IN-1.4 | └ 共通とすべての機能の一覧（アプリの起動時と同じ。利用者・利用者の管理を含む）で作った登録簿 | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | |
| OU | OU-1.1 | └ 5つの code（自分自身・停止中・変化なし・最後の管理者・混み合い）がこの順で、すべて 409 | ◯ | | | | ◯ | |
| OU | OU-1.2 | └ USER_NOT_FOUND は利用者の機能の問題の種類を返し、この一覧に入らない | | ◯ | | | ◯ | ◯ |
| OU | OU-1.3 | └ 理由ごとに別の問題の種類で、BUSY は理由から引かれない、null は NullPointerException | | ◯ | | | | |
| OU | OU-1.4 | └ 題名・説明・直し方が ja・en で空でなく、差し込みの印（{・%s）と @ を含まない | | | ◯ | | | |
| OU | OU-1.5 | └ 一覧は all() と同じ要素 | | | | ◯ | | |
| OU | OU-1.6 | └ 登録簿は USER_NOT_FOUND を重ねずに受け付け（重なりで例外にならない）、利用者の管理の5種類（USER_ADMIN_BUSY を含む）を code と slug で引ける（USER_NOT_FOUND は同じ登録簿で user の行が引く） | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminProblemTypesTest#codeAndStatus` [Unit]
- C02: `UserAdminProblemTypesTest#reasonToProblemType` [Unit]
- C03: `ProblemTypeCatalogsTest#textsInBothLanguages`（useradmin） [Unit]
- C04: `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（useradmin） [Unit]
- C05: `UserAdminProblemTypeCatalogTest#userNotFoundIsNotCollectedHere` [Unit]
- C06: `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（useradmin） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と C05 は「5つの code がこの順」が同じ組（C05 は一覧を通して同じ並びを見る）。C04 が「一覧は all() と同じ」を見ているため、C05 の並びの確かめは C01 と C04 の組で言い切れる。同じ Unit の層で、C05 は USER_NOT_FOUND を含まないことだけを残してまとめる候補。 段4の理由: C05 の並びの確かめを外して絞る形は確かめる中身が減り（共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではない）、C05 は useradmin に固有の確かめ（USER_NOT_FOUND をこの一覧で集めない）のため、機能をまたぐ表にも入れなかった。
- 重複候補: C02 の「USER_NOT_FOUND は利用者の機能の種類」と C05・C06 は重なる。C06 は登録簿での重なりの無さを見るため価値あり。
- まとめた: 段4で、機能ごとに同じ形だった C03（文言）・C04（一覧が all() と同じ）・C06（登録簿に重ならずに集まる）を、ルートのパッケージの `ProblemTypeCatalogsTest` の3つの表（`@ParameterizedTest`。access・auth・businessdata・group・role・user・useradmin の一覧を引数の組にした）の useradmin の行にまとめた。C06 は共通・利用者・利用者の管理の3つの一覧ではなく、アプリの起動時と同じすべての一覧を集めた登録簿で、利用者の管理の5種類を code と slug で引ける形になった（USER_NOT_FOUND を引くのは同じ表の user の行）。流れるケースの数は変わらない。code と状態コードの組（C01）・理由の写し（C02）・この一覧で USER_NOT_FOUND を集めないこと（C05）は useradmin に固有の確かめとして残した。

### 要求の値の型（SearchTextConverter・UserAdminWebTypes）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** | | | | | | | |
| IN | IN-1.1 | └ 検索の文字の変換（前後の空白・英字・漢字を含む値） | ◯ | | | | | | |
| IN | IN-1.2 | └ 検索の文字の変換（空・空白だけ） | | ◯ | | | | | |
| IN | IN-1.3 | └ 検索の文字の変換（上限 + 1 コードポイント） | | | ◯ | | | | |
| IN | IN-1.4 | └ 利用者の行（ロック中・解除できる・自分自身） | | | | ◯ | | | |
| IN | IN-1.5 | └ ロックしていない行のページ・空のページ | | | | | ◯ | | |
| IN | IN-1.6 | └ 表示名の変更の要求（前後の空白付きの名前と言語） | | | | | | ◯ | |
| IN | IN-1.7 | └ 表示名の変更の要求（どちらも null） | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | |
| OU | OU-1.1 | └ 値をそのまま包み（取り除きも確かめもしない）、toString に値が出ない | ◯ | | | | | | |
| OU | OU-1.2 | └ 例外を出さず、空白だけは「検索なし」 | | ◯ | | | | | |
| OU | OU-1.3 | └ 例外を出さず、長すぎることは後で判定する（isTooLong）、toString に値が出ない | | | ◯ | | | | |
| OU | OU-1.4 | └ 11 の値を写し、toString にアドレスと名前が出ず ID は出る | | | | ◯ | | | |
| OU | OU-1.5 | └ ロックしていない行は解除の時刻なし・解除できない・自分でない、ページの値を写し、toString に行の値が出ず件数は出る、空のページは空 | | | | | ◯ | | |
| OU | OU-1.6 | └ toString に名前が出ず言語は出る、命令には生の値のまま渡す | | | | | | ◯ | |
| OU | OU-1.7 | └ null のまま命令に渡す | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `SearchTextConverterTest#wrapsTheRawValue` [Unit]
- C02: `SearchTextConverterTest#emptyAndBlank` [Unit]
- C03: `SearchTextConverterTest#tooLongIsNotRejectedHere` [Unit]
- C04: `UserAdminWebTypesTest#adminUser` [Unit]
- C05: `UserAdminWebTypesTest#notLockedAndPage` [Unit]
- C06: `UserAdminWebTypesTest#profileRequest`（値あり） [Unit]
- C07: `UserAdminWebTypesTest#profileRequest`（null） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。検索の文字の長さの判定（400）は一覧の表で、表示名の検証は表示名の変更の表で見る。
- `SearchText` そのもの（`isTooLong`・`isBlank` の判定）のテストはこの機能の下に無い。[要確認: `docs/pcl/backend/user.md` に SearchText の表があるか]

### UserAdminRequestContextResolver（要求の文脈の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[認証]** | | | | | | | | |
| IN | IN-1.1 | └ 認証済みで名前が数（利用者の ID） | ◯ | | | | | | | |
| IN | IN-1.2 | └ 認証が無い | | ◯ | | | | | | |
| IN | IN-1.3 | └ 認証済みでない形のトークン | | | ◯ | | | | | |
| IN | IN-1.4 | └ 匿名 | | | | ◯ | | | | |
| IN | IN-1.5 | └ 名前が数でない | | | | | ◯ | | | |
| IN | IN-2 | **[要求]** | | | | | | | | |
| IN | IN-2.1 | └ 送り元のアドレス・513 文字の User-Agent・トレースの ID あり | | | | | | ◯ | | |
| IN | IN-2.2 | └ User-Agent もトレースの ID も無い | | | | | | | ◯ | |
| IN | IN-3 | **[問題の種類の登録簿]** | | | | | | | | |
| IN | IN-3.1 | └ AUTHENTICATION_REQUIRED が無い | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | |
| OU | OU-1.1 | └ 利用者の ID を返す | ◯ | | | | | | | |
| OU | OU-1.2 | └ BusinessException の AUTHENTICATION_REQUIRED（401） | | ◯ | ◯ | ◯ | ◯ | | | |
| OU | OU-1.3 | └ 送り元のアドレス、512 文字に切った User-Agent、トレースの ID | | | | | | ◯ | | |
| OU | OU-1.4 | └ User-Agent とトレースの ID は null | | | | | | | ◯ | |
| OU | OU-1.5 | └ 起動が IllegalStateException で、文に AUTHENTICATION_REQUIRED を含む | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminRequestContextResolverTest#readsUserId` [Unit]
- C02〜C04: `UserAdminRequestContextResolverTest#missingOrAnonymous`（3つの状態） [Unit]
- C05: `UserAdminRequestContextResolverTest#nonNumericName` [Unit]
- C06: `UserAdminRequestContextResolverTest#origin`（値あり） [Unit]
- C07: `UserAdminRequestContextResolverTest#origin`（値なし） [Unit]
- C08: `UserAdminRequestContextResolverTest#startupFailsWithoutTheProblemType` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 の User-Agent を 512 文字に切ることは、招待の監査（`docs/pcl/backend/invitation.md` の `InvitationAuditIT#adminEvents`）や他の機能の文脈の読み取りのテストと同じ決まり。機能ごとの読み取りの部品のテストのため、消す候補にしない。
- 認証の失敗の場合は決まりで必要なため、C02〜C05 は消す候補にしない。

## 利用者の一覧（UserAdminService.list・`GET /api/admin/users`）

### 利用者の一覧：ページ・検索の文字の誤り・空のページ・認可

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理（DB は差し替え） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ API（管理者） | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | |
| IN | IN-1.3 | └ API（トークン無し） | | | | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-1.4 | └ API（管理者の印だけを欠く利用者。業務データの権限はすべて持つ） | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-1.5 | └ API（ログインの後に停止された管理者のトークン） | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[ページ]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 0 | ◯ | | | | | ◯ | | ◯ | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.2 | └ 数でない | | ◯ | | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 空 | | | ◯ | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ 10 桁（上限を超える） | | | | ◯ | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.5 | └ 負 | | | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.6 | └ 指定なし | | | | | ◯ | | ◯ | | | | | | ◯ | ◯ | | | | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.7 | └ 最後のページより後（2・9 桁の大きな数） | | | | | | | | | | | | | | | | ◯ | ◯ | | | | | | | |
| IN | IN-2.8 | └ 8KB を超える要求の行になる長さ | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3 | **[検索の文字]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 無し | ◯ | ◯ | ◯ | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | | ◯ | | | | | |
| IN | IN-3.2 | └ 255 コードポイント | | | | | ◯ | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 空白だけ | | | | | | | ◯ | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-3.4 | └ 前後に空白を付けた 254 コードポイント（サロゲートの文字を含む） | | | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.5 | └ 255 コードポイント（サロゲートの文字を含む） | | | | | | | | | | | | | | ◯ | ◯ | | | | | | | | | |
| IN | IN-3.6 | └ 1件だけ当たる印 | | | | | | | | | | | | | | | | ◯ | | | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.7 | └ 何にも当たらない印 | | | | | | | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1 | **[業務処理の結果]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ InvalidPage で、何も読まない（トランザクションも始めない） | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ Invalid（q: TOO_LONG）で、利用者もロックも読まない | | | | | ◯ | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ InvalidPage（ページの誤りが先） | | | | | | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ 検索の文字をそのまま渡し、ページは 1（読み出しは 0 番目から 20 件） | | | | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2 | **[応答]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 400 VALIDATION_FAILED で fieldErrors を持たない | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | | | | | | | | | |
| OU | OU-2.2 | └ 200 | | | | | | | | | | | | | ◯ | | | | | | | | | | ◯ | |
| OU | OU-2.3 | └ 400 VALIDATION_FAILED と q: TOO_LONG、本文に検索の文字が出ない | | | | | | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.4 | └ 200 で行は空、件数と指定したページを返す | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | | | | | | |
| OU | OU-2.5 | └ 400 の text/html（Tomcat が返し、アプリに届かない。VALIDATION_FAILED を含まない） | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-2.6 | └ 空白だけの検索は検索なしと同じ行・同じ件数 | | | | | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-2.7 | └ 401 AUTHENTICATION_REQUIRED | | | | | | | | | | | | | | | | | | | | | ◯ | | | ◯ |
| OU | OU-2.8 | └ 403 ACCESS_DENIED で、本文に検索の印が出ない | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-2.9 | └ 401 の本文に検索の印が出ない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |
| OU | OU-3 | **[監査]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 監査の行が増えない | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-3.2 | └ トークン無しは TOKEN_MISSING、管理者でない利用者は NOT_ADMIN の既存のアクセスの拒否がちょうど1行で、パスに q が無い。停止中の管理者と管理者は監査の行を増やさない | | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `UserAdminServiceTest#invalidPage`（"0"・"abc"・""・"1234567890"。ループの1回ごとに列を分けた） [Unit]
- C05: `UserAdminServiceTest#searchTooLong` [Unit]
- C06: `UserAdminServiceTest#pageErrorWins` [Unit]
- C07: `UserAdminServiceTest#passesSearch` [Unit]
- C08〜C12: `UserAdminListApiIT#inputErrors`（ページの5つ） [IT]
- C13: `UserAdminListApiIT#inputErrors`（254 コードポイントは 200） [IT]
- C14: `UserAdminListApiIT#inputErrors`（255 コードポイント） [IT]
- C15: `UserAdminListApiIT#inputErrors`（ページ 0 と 255 コードポイント） [IT]
- C16: `UserAdminListApiIT#emptyPages`（印の検索の2ページ目） [IT]
- C17: `UserAdminListApiIT#emptyPages`（大きなページ） [IT]
- C18: `UserAdminListApiIT#emptyPages`（当たらない検索） [IT]
- C19: `UserAdminListApiIT#oversizedRequestLine` [IT]
- C20: `UserAdminListApiIT#wholeList`（空白だけの検索の部分） [IT]
- C21: `UserAdminAuthorizationApiIT#authorization（LIST by ANONYMOUS）` [IT]
- C22: `UserAdminAuthorizationApiIT#authorization（LIST by FULL_ROLE_WITHOUT_ADMIN_FLAG）` [IT]
- C23: `UserAdminAuthorizationApiIT#authorization（LIST by ADMIN）` [IT]
- C24: `UserAdminAuthorizationApiIT#authorization（LIST by SUSPENDED_ADMIN）` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C04（Unit）と C08〜C11（IT）は、同じ4つのページの値で同じ組（誤りのページは拒否）。IT は応答の形（400・fieldErrors なし）を見るため価値あり。同じ値を両方の層で繰り返しているため、Unit の側は代表1つ（例: "0"）にまとめる候補（小さい）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C05（Unit）と C14（IT）は「255 コードポイントは q: TOO_LONG」が同じ組。C14 はサロゲートの文字を含む数え方と応答に値が出ないことを見るため価値あり。
- 残した（まとめない）: C06（Unit）と C15（IT）は「ページと q の両方の誤りではページが先」が同じ組。C15 は応答で fieldErrors が無いことまで見るため価値あり。同じ順の確かめのため、片方にまとめる候補（小さい）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C07（Unit）と C20（IT）は「空白だけの検索は検索なし」が重なる。C07 は値をそのまま渡すこと、C20 は結果が検索なしと同じことを見るため、通る所が違う（価値あり）。
- 認可（C21〜C24）は決まりで必要な 401・403・200 の確かめ。管理者の判定は管理者の印による。段4で、`team.md` の「要る権限だけを欠く利用者で 403」の形にそろえ、`UserAdminAuthorizationApiIT` の1つの表の行にした（もとは `UserAdminListApiIT#authorization` の4つの要求の流れで、監査の行は4つの要求の後にまとめて数えていた。表では行ごとに数える）。

### 利用者の一覧：行の中身・並び・ロックの見え方・問い合わせの数

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理（DB は差し替え） | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ API（管理者） | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[行]** | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 2ページ目の2件（1件はロック中、1件は操作する人自身） | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ ロックの見え方の一覧に無い利用者 | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 1件（一覧の読み取りと表示名の変更を続けて行う） | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ アドレスと氏名を持つ行のページの値の型 | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.5 | └ 検索で1件だけ当たる管理者でない利用者 | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.6 | └ 登録の時刻が2件ずつ同じ 21 件 | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.7 | └ 検索なしの全体（初期管理者・停止中の管理者を含む） | | | | | | | ◯ | ◯ | | | | | | | | | | |
| IN | IN-2.8 | └ ロックの解除が 10 分後の利用者 | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.9 | └ ロックの解除がちょうど今の利用者 | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.10 | └ ロックの解除が過ぎた利用者 | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.11 | └ ロックの状態の行が無い利用者 | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.12 | └ 失敗が1回だけの利用者 | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.13 | └ 20 件（半分はロックの状態の行あり） | | | | | | | | | | | | | | ◯ | ◯ | | | |
| IN | IN-2.14 | └ 2件と 20 件 | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2.15 | └ 1件の2ページ目、当たらない検索 | | | | | | | | | | | | | | | | | ◯ | ◯ |
| IN | IN-3 | **[検索]** | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 印で検索 | | | | | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | |
| IN | IN-3.2 | └ 検索なし | ◯ | ◯ | ◯ | | | | ◯ | | | | | | | | ◯ | | | |
| IN | IN-3.3 | └ 当たらない印 | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[ページと行]** | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ ページ・大きさ 20・件数を返し、行は各利用者のロックの見え方と自分自身の印を持つ | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 読み取りだけのトランザクション1つで読む | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ ロックの見え方の一覧に無い利用者はロックしていない | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ 出来事・待ち合わせ・トークンの取り消しを呼ばない（監査しない） | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.5 | └ toString にアドレスと氏名が出ず、自分自身の印は出る | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.6 | └ 応答は items・page・size・total の4つ、行は 11 の項目で値が正しく時刻は ISO 8601 の UTC | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.7 | └ 本文にパスワードのハッシュ・password・failure・hash が出ない | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.8 | └ 登録の古い順、同じ時刻は ID の順、20 件ずつで件数は全体 | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-1.9 | └ 先頭は初期管理者、1ページは 20 件以下、登録の時刻の順 | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.10 | └ 停止中の利用者も載り、自分自身の印は自分の行だけ | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2 | **[ロックの見え方]** | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ ロック中・解除の時刻あり・解除できる | | | | | | | | | ◯ | | | | | | | | | |
| OU | OU-2.2 | └ ロックしていない・解除の時刻なし・解除できる | | | | | | | | | | ◯ | ◯ | | ◯ | | | | | |
| OU | OU-2.3 | └ ロックしていない・解除できない | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-3 | **[問い合わせの数（入口の分を除く）]** | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 3回（件数・行・ロックの状態） | | | | | | | | | | | | | | ◯ | ◯ | ◯ | | |
| OU | OU-3.2 | └ ロックの状態は排他なしの1回で読む | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-3.3 | └ 行の数で増えない | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-3.4 | └ 1回（件数だけ） | | | | | | | | | | | | | | | | | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminServiceTest#listsPage` [Unit]
- C02: `UserAdminServiceTest#missingLockView` [Unit]
- C03: `UserAdminServiceTest#noAuditEvents`（一覧と表示名の変更を続けて行う1列。表示名の変更の表でも再掲） [Unit]
- C04: `UserAdminServiceTest#stringsHideValues` [Unit]
- C05: `UserAdminListApiIT#rowShape` [IT]
- C06: `UserAdminListApiIT#orderingAndPaging` [IT]
- C07: `UserAdminListApiIT#wholeList`（全体の並び） [IT]
- C08: `UserAdminListApiIT#wholeList`（停止中と自分自身の印） [IT]
- C09〜C13: `UserAdminListApiIT#lockView`（5つの利用者。1回の要求の行ごとに列を分けた） [IT]
- C14: `UserAdminListQueryCountIT#fullPage`（検索あり） [IT]
- C15: `UserAdminListQueryCountIT#fullPage`（検索なし） [IT]
- C16: `UserAdminListQueryCountIT#doesNotGrowWithRows` [IT]
- C17: `UserAdminListQueryCountIT#beyondLastPage`（2ページ目） [IT]
- C18: `UserAdminListQueryCountIT#beyondLastPage`（当たらない検索） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C14 と C16 は「20 件で3回」が重なる（C16 は 2 件と 20 件で同じ回数）。C16 が 20 件の回も含むため、C14 の検索ありの回数の確かめは C16 にまとめる候補（同じ IT の層。C14 の排他なしの確かめは残す）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01（Unit）と C08・C09（IT）は「自分自身の印・ロックの見え方を行に載せる」が重なる。IT は時計と実際のロックの状態の表から見え方を作ることを見るため価値あり。
- 重複候補: C04 と `UserAdminWebTypesTest#adminUser`・`#notLockedAndPage`（要求の値の型の表の C04・C05）は「toString にアドレスと氏名が出ない」が重なる。対象の型が業務処理の型と API の型で違うため、重複ではない。
- C10 と C11 は同じ OU で、解除の時刻ちょうどと過ぎた後の境界の両側。重複ではない。
- ロックの見え方の判定そのものは auth の機能のテスト（`docs/pcl/backend/auth.md`）にある可能性がある。[要確認: ロックの解除の時刻ちょうどの判定の表があるか]

## 表示名と言語の変更（UserAdminService.updateProfile・`PUT /api/admin/users/{userId}/profile`）と一括代入の防止

### 表示名と言語の変更

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理（DB は差し替え） | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ API（管理者） | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-1.3 | └ API（トークン無し） | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-1.4 | └ API（管理者の印だけを欠く利用者。業務データの権限はすべて持つ） | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-1.5 | └ API（ログインの後に停止された管理者のトークン） | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[対象]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ いる利用者 | ◯ | | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ いない利用者（業務処理の結果が NotFound） | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 自分自身 | | | | | ◯ | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ いない ID（long の最大値） | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ いない ID（0） | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.6 | └ 負の ID | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.7 | └ 数でない ID | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.8 | └ long を超える ID | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-3 | **[本文]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 正しい名前と言語 | ◯ | ◯ | ◯ | | ◯ | | | | | | | | ◯ | ◯ | | ◯ | ◯ | | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 前後に空白（全角を含む）を付けた名前と en | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 前の要求と同じ値 | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.4 | └ 名前が空白だけ | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.5 | └ 名前が 255 文字 | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3.6 | └ 名前に制御文字・言語が大文字の JA | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.7 | └ 対応しない言語 | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.8 | └ 空のオブジェクト | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-3.9 | └ 名前が 254 文字 | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.10 | └ 名前が空 | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3.11 | └ 管理者の印・停止・アドレス・テーマ・文字の大きさ・失敗の回数・利用者の ID を足した本文 | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-4 | **[Accept-Language]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ en | | | | | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-1 | **[業務処理の結果]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 利用者の機能の結果（Updated・NotFound）をそのまま返し、読み書きのトランザクションで行う | ◯ | ◯ | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 出来事・待ち合わせ・トークンの取り消しを呼ばない（監査しない） | | | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2 | **[応答]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 204 で本文は空 | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ 204 | | | | | ◯ | ◯ | | | | | | ◯ | | | | | | ◯ | | | |
| OU | OU-2.3 | └ 400 VALIDATION_FAILED と displayName: REQUIRED | | | | | | | ◯ | | | | | | | | ◯ | | | | | | |
| OU | OU-2.4 | └ 400 VALIDATION_FAILED と displayName: TOO_LONG | | | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-2.5 | └ 400 VALIDATION_FAILED と displayName: INVALID_CHARACTER・language: INVALID_VALUE | | | | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.6 | └ 400 VALIDATION_FAILED と language: INVALID_VALUE | | | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.7 | └ 400 VALIDATION_FAILED と displayName・language の REQUIRED | | | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.8 | └ 本文に入力の値が出ない | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | |
| OU | OU-2.9 | └ 404 USER_NOT_FOUND で題名は日本語、題名と説明に対象の ID が出ない | | | | | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.10 | └ 404 USER_NOT_FOUND で題名は英語 | | | | | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-2.11 | └ 400 VALIDATION_FAILED（ID の形の誤り） | | | | | | | | | | | | | | | | ◯ | ◯ | | | | |
| OU | OU-2.12 | └ 401 AUTHENTICATION_REQUIRED | | | | | | | | | | | | | | | | | | | ◯ | | ◯ |
| OU | OU-2.13 | └ 403 ACCESS_DENIED | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-2.14 | └ 拒否の本文に対象の利用者のメールアドレスの印が出ない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |
| OU | OU-3 | **[DB と監査]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 名前（前後の空白を除く）と言語だけが変わり、ほかの列（アドレス・テーマ・ハッシュ・管理者の印・停止・作成の時刻）は同じ | | | | ◯ | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-3.2 | └ 自分自身の名前と言語が変わる | | | | | ◯ | ◯ | | | | | | | | | | | | | | | |
| OU | OU-3.3 | └ 入力の誤りでは何も変わらない（後の 254 文字の 204 の名前を除く） | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | |
| OU | OU-3.4 | └ 操作した管理者の名前は変わらない | | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-3.5 | └ 行は変わらない | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ |
| OU | OU-3.6 | └ 監査の行が増えない | | | | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | |
| OU | OU-3.7 | └ トークン無しは TOKEN_MISSING、管理者でない利用者は NOT_ADMIN の既存のアクセスの拒否がちょうど1行で残る（停止中は残らない） | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminServiceTest#updateProfile`（Updated） [Unit]
- C02: `UserAdminServiceTest#updateProfile`（NotFound） [Unit]
- C03: `UserAdminServiceTest#noAuditEvents`（一覧の表の C03 と同じテスト） [Unit]
- C04: `UserAdminProfileApiIT#updatesNameAndLanguage` [IT]
- C05: `UserAdminProfileApiIT#selfAndSameValues`（1回目） [IT]
- C06: `UserAdminProfileApiIT#selfAndSameValues`（同じ値の2回目） [IT]
- C07〜C11: `UserAdminProfileApiIT#inputErrors`（5つの誤り） [IT]
- C12: `UserAdminProfileApiIT#inputErrors`（254 文字は 204） [IT]
- C13〜C17: `UserAdminProfileApiIT#unknownUser`（long の最大値・0 と en・負と空の名前・数でない・long を超える） [IT]
- C18: `UserAdminProfileApiIT#ignoresExtraFields` [IT]
- C19: `UserAdminAuthorizationApiIT#authorization（PROFILE by ANONYMOUS）` [IT]
- C20: `UserAdminAuthorizationApiIT#authorization（PROFILE by FULL_ROLE_WITHOUT_ADMIN_FLAG）` [IT]
- C21: `UserAdminAuthorizationApiIT#authorization（PROFILE by SUSPENDED_ADMIN）` [IT]（管理者で 204 になることは、もとは同じ流れの最後に見ていた。段4で同じ表の `（PROFILE by ADMIN）` の行になった。その行は監査の行が増えないことも見る）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C05 と C06 は同じ IN（自分自身・正しい値）で、C06 は同じ値の繰り返し。同じテストの中の2回で、OU も同じ（204）。「同じ値でも 204」を見るため意味は違うが、まとめる候補（小さい）。 段4の理由: 同じテストの中の続けた2回の要求（同じ値の繰り返しを見る一連の流れ）で、2回目を外すと確かめる中身が減る。
- 残した（まとめない）: C07〜C12 の名前の境界（空白・255・254・制御文字）は、利用者の機能の表示名の検証（`docs/pcl/backend/user.md`）と同じ規則を API で繰り返している可能性がある。API の配線の確かめとして1〜2件に絞る候補。[要確認: user の表と同じ組か] 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C15（負の ID と空の名前）は「入力の誤りが先（404 より 400）」の順の確かめで、C07 と OU が同じ（displayName: REQUIRED）。順の確かめのため価値あり。
- 重複候補: C18 と下の一括代入の防止の表は「余分な項目を無視する」が同じ見方で、対象の API が違う（管理の API と自分の設定の API）。重複ではない。
- C19〜C21 は決まりで必要な認可の確かめ。段4で `UserAdminAuthorizationApiIT` の1つの表の行にした（一覧の表の C21〜C24 と同じ）。

### 一括代入の防止（自分の設定・パスワードの API）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[要求（管理者でない利用者）]** | | | |
| IN | IN-1.1 | └ `PUT /api/me/preferences` | ◯ | | ◯ |
| IN | IN-1.2 | └ `POST /api/me/password` | | ◯ | |
| IN | IN-2 | **[利用者の状態]** | | | |
| IN | IN-2.1 | └ 失敗が3回 | ◯ | ◯ | |
| IN | IN-2.2 | └ 失敗が5回でロック中 | | | ◯ |
| IN | IN-3 | **[本文に足す項目]** | | | |
| IN | IN-3.1 | └ 管理者の印（3つの名前）・停止・失敗の回数・ロックの解除の時刻・利用者の ID | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** | | | |
| OU | OU-1.1 | └ 200 で、応答に管理者の印・停止の項目が無い | ◯ | | ◯ |
| OU | OU-1.2 | └ 204 | | ◯ | |
| OU | OU-2 | **[DB]** | | | |
| OU | OU-2.1 | └ 名前と言語は変わる | ◯ | | ◯ |
| OU | OU-2.2 | └ 管理者の印は false・停止は false のまま、ロックの状態の列は前と同じ | ◯ | ◯ | ◯ |
| OU | OU-2.3 | └ 失敗の回数は前のまま（3回・5回） | ◯ | | ◯ |
| OU | OU-3 | **[権限]** | | | |
| OU | OU-3.1 | └ 管理の一覧の API は 403 のまま | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminMassAssignmentIT#preferences（three failures without a lock）` [IT]
- C02: `UserAdminMassAssignmentIT#password` [IT]
- C03: `UserAdminMassAssignmentIT#preferences（locked with five failures）` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01 と C03 は同じ API と同じ足す項目で、ロックの状態（失敗3回・失敗5回でロック中）だけが違う同じ形のテストだった。段4で1つの表（`UserAdminMassAssignmentIT#preferences`、`@MethodSource` の2つの行）にした。2つの行のどちらでも、200 で応答に管理者の印・停止の項目が無いこと、名前と言語が変わること、管理者の印・停止・ロックの状態の列が前と同じこと、失敗の回数が前のままであること、管理の一覧の API が 403 のままであることを確かめる（もとは C03 が OU-1.1・OU-2.1 を、C01 が OU-2.3 を見ていなかった）。要求の改ざんの必須のテストの行は全部残した。
- 自分の設定の API の一括代入の防止は、利用者の機能のテスト（`docs/pcl/backend/user.md` の「PUT /api/me/preferences（4項目の保存の API）」の表の C07・C12 と「表示のタイムゾーンの項目」の表の C19。段4で `MePreferencesApiIT#extraFieldsAreIgnored` の表にした）にもある。足す項目（こちらは失敗の回数・ロックの解除の時刻と3つの名前の管理者の印、利用者の機能は他の利用者の ID とアドレス）と確かめ（こちらはロックの状態の列と管理の API の 403）が違うため、残した（まとめない）。

## 5つの管理の操作（UserAdminService・`POST /api/admin/users/{userId}/{操作}`）

### 5つの管理の操作：成功と効果（UserAdminService・`POST /api/admin/users/{userId}/...`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 業務処理（DB・トークン・ロックは差し替え） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 業務処理（実際の DB） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ API（H2） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.4 | └ API（内部DB が PostgreSQL） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理者の印を付ける | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 管理者の印を外す |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 利用を止める |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.4 | └ 止めたのを解く |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.5 | └ ログインの失敗回数を戻す |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 管理者でない利用者 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 管理者 |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 停止中 |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.4 | └ 失敗5回でロック中 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |
| IN | IN-3.5 | └ 失敗5回でロックが既に切れた |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.6 | └ 失敗0回で解除の時刻がちょうど今 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.7 | └ 操作する人自身 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.8 | └ ログインしてリフレッシュトークンを持つ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-3.9 | └ ほかに有効な管理者がいない管理者（操作する人はロック中の管理者） |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[操作する人]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 有効な管理者 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ ロック中の管理者 |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Done | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 204 で本文は空 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 204 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[呼び出し（業務処理の単体）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 管理者の行の排他 → 待ち合わせの口 → 印の書き換え → 出来事 の順 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 印の書き換え（付けるは true・外すは false）を呼び、停止とトークンに触れない（確定は2回） |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 停止 → 全リフレッシュトークンの取り消し → 出来事 の順で、成功の出来事が1件、印なしで確定 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 対象の行だけを排他して停止を解き、管理者の行の排他・待ち合わせ・トークンを呼ばない、出来事の操作は RESUME |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 対象を読み → 準備 → 操作した人を読み直し → 戻す の順で、停止は変えず、待ち合わせ・トークンを呼ばない |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 管理者の印が変わる |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ その操作の列だけが変わり、ほかの列は前と同じ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 停止になる |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 停止が解け、失敗の回数は残る |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 失敗0回・解除の時刻なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-3.6 | └ 停止のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.7 | └ リフレッシュトークンがすべて無効になる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ 印の操作でリフレッシュトークンの数は変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.9 | └ 有効な管理者は操作した人だけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[その後の要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 印を付けた直後の次の管理の要求は 200、外すと 403 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 外す前のアクセストークンは自分の設定の API で 200、リフレッシュも 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 自分の印を外すのは 409 USER_ADMIN_SELF_OPERATION で、自分は管理の API を使える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 止めると前のリフレッシュトークンは 401 REFRESH_FAILED、解いても戻らず、ログインし直せる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ ロック中は正しいパスワードでも 401、戻した直後に 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.6 | └ 戻した後はしきい値−1 の失敗でロックせず、しきい値でロックする |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.7 | └ 止めるとログイン 401・リフレッシュ 401、解くとログイン 200、5回の失敗でロックし、戻すとログイン 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.8 | └ 外した直後の次の管理の要求は 403 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 外す操作の成功の行（操作した人・対象）と、続く 403 の拒否の行（NOT_ADMIN・道）が順に2行だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 止める・解く・戻すの成功の監査がそれぞれ1件増える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminServiceTest#barrierAfterLock` [Unit]
- C02: `UserAdminServiceTest#grantAndRevoke`（付ける） [Unit]
- C03: `UserAdminServiceTest#grantAndRevoke`（外す） [Unit]
- C04: `UserAdminServiceTest#suspendSucceeds` [Unit]
- C05: `UserAdminServiceTest#resumeSucceeds` [Unit]
- C06: `UserAdminServiceTest#resetSucceeds`（停止中の対象） [Unit]
- C07: `UserAdminServiceTest#resetSucceeds`（自分自身） [Unit]
- C08: `UserAdminOperationsIT#lockedOperatorIsCounted`（外す） [IT]
- C09: `UserAdminOperationsIT#lockedOperatorIsCounted`（止める） [IT]
- C10: `UserAdminOperationsIT#suspendKeepsOtherColumns` [IT]
- C11: `UserAdminOperationsIT#resumeAndReset`（解く） [IT]
- C12: `UserAdminOperationsIT#resumeAndReset`（戻す） [IT]
- C13: `UserAdminOperationsApiIT#successes`（付ける） [IT]
- C14: `UserAdminOperationsApiIT#successes`（外す） [IT]
- C15: `UserAdminOperationsApiIT#successes`（止める） [IT]
- C16: `UserAdminOperationsApiIT#successes`（解く） [IT]
- C17: `UserAdminOperationsApiIT#successes`（戻す） [IT]
- C18: `UserAdminOperationsApiIT#flagChangeTakesEffectOnTheNextRequest`（付ける→外すの一連を1列） [IT]
- C19: `UserAdminOperationsApiIT#revokeThenForbiddenIsAudited` [IT]
- C20: `UserAdminOperationsApiIT#suspendRevokesRefreshTokens`（止める→解くの一連を1列） [IT]
- C21: `UserAdminResetLoginFailuresApiIT#lockedUserLogsInAfterReset` [IT]
- C22: `UserAdminResetLoginFailuresApiIT#countsFromZeroAfterReset` [IT]
- C23: `UserAdminResetLoginFailuresApiIT#expiredLockIsResettable`（切れたロック） [IT]
- C24: `UserAdminResetLoginFailuresApiIT#expiredLockIsResettable`（ちょうど今） [IT]
- C25: `UserAdminResetLoginFailuresApiIT#selfAndSuspendedUsers`（自分自身） [IT]
- C26: `UserAdminResetLoginFailuresApiIT#selfAndSuspendedUsers`（停止中） [IT]
- C27: `PgUserAdminFlowIT#suspendResumeAndReset`（一連の流れを1列） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C17（`successes` の戻す）と C21（`lockedUserLogsInAfterReset`）は、同じ IN（API・ロック中の利用者の失敗回数を戻す）と OU（失敗0回・解除の時刻なし）を持つ。C21 はログインできることまで見るため、C17 の戻すの回は C21 にまとめる候補（同じ IT の層。`successes` は5つの操作の 204 と本文が空の確かめとして残す）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C18 と C19 は「外した直後の次の管理の要求は 403」が重なる。C19 は監査の行の順を見て、C18 はトークンが取り消されないことを見る。同じ IT の層のため、C18 の 403 の確かめを C19 に寄せる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C10（業務処理・実際の DB）と C20（API）は「止めるとリフレッシュトークンがすべて無効」が重なる。C10 はほかの列が変わらないこと、C20 はリフレッシュの 401 と解いても戻らないことを見る。トークンの数の確かめは C20 にまとめる候補（小さい）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C11（業務処理・実際の DB）と C16（API）は「解く」の成功で重なる。C11 は失敗の回数が残ることを見るため価値あり。
- 重複候補: C07（Unit）と C25（API）、C06（Unit）と C26（API）は、自分自身・停止中の利用者の失敗回数を戻せる組が同じ。API は実際の DB の値を見るため価値あり。
- 重複候補: C02・C03（Unit）と C13・C14（API）は付ける・外すの成功が同じ組。Unit は呼び出し（トークンに触れない）、API は DB の列を見るため価値あり。
- C27（Pg-IT）は C15・C16・C21 と同じ組を PostgreSQL の内部DB で通す代表の流れで、決まりで必要なため消す候補にしない。
- C23 と C24 は同じ OU で、ロックが切れた後とちょうど今の境界の組。重複ではない。
### 5つの管理の操作：拒否（業務の拒否・対象がいない・ID の形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 業務処理（DB・トークン・ロックは差し替え） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 業務処理（実際の DB） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ API（H2） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ API（内部DB が PostgreSQL） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 付ける | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 外す |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 止める |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.4 | └ 解く |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.5 | └ 失敗回数を戻す |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.6 | └ 付ける・外す・止める・解くの4つ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 5つすべて |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ いない（無い ID・long の最大値・0・負） | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ 操作する人自身 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-3.3 | └ 有効な管理者 |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 管理者でない（停止していない） |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-3.5 | └ 停止中の管理者 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 停止中の管理者でない利用者 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ ロックの状態の行が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.8 | └ 戻すものが無い（失敗0回） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-3.9 | └ ID が数でない・long を超える・小数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.10 | └ ほかに有効な管理者がいない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[操作する人と要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 有効な管理者 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 停止中の管理者 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 排他した有効な管理者の一覧にいない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 送り元の情報が null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ Accept-Language が en（と既定の ja） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[業務処理の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Rejected（USER_NOT_FOUND） | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Rejected（SELF_OPERATION） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Rejected（TARGET_SUSPENDED） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Rejected（NO_CHANGE） |  | ◯ |  | ◯ | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ Rejected（LAST_ACTIVE_ADMIN） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ NullPointerException で、トランザクションを始めない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 404 USER_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 409 USER_ADMIN_SELF_OPERATION |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 409 USER_ADMIN_TARGET_SUSPENDED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 409 USER_ADMIN_NO_CHANGE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  | ◯ |
| OU | OU-2.5 | └ 400 VALIDATION_FAILED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ 題名が言語に従う（見つからない・自分自身の操作） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.7 | └ 本文に対象のアドレス・氏名が出ず、題名と説明に対象の ID が出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[副作用]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 書き換えの口（印・停止・戻す・トークン）を呼ばない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 巻き戻しの印なしで確定する | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 失敗の出来事が1件（操作・理由・操作した人・対象・時刻・送り元の IP） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ DB の行は変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 有効な管理者は対象だけのまま |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ ロックの状態の行は作られず、失敗0回のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3.7 | └ 失敗の監査が2件増える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3.8 | └ 準備（1段目）を呼ばない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.9 | └ 操作した人を読み直さない |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.10 | └ 失敗の出来事の理由は LAST_ACTIVE_ADMIN |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserAdminServiceTest#businessRejection`（付ける・いない） [Unit]
- C02: `UserAdminServiceTest#businessRejection`（付ける・もう管理者） [Unit]
- C03: `UserAdminServiceTest#businessRejection`（外す・停止中の管理者） [Unit]
- C04: `UserAdminServiceTest#businessRejection`（外す・管理者でない） [Unit]
- C05: `UserAdminServiceTest#businessRejection`（止める・もう停止中） [Unit]
- C06: `UserAdminServiceTest#businessRejection`（止める・いない） [Unit]
- C07: `UserAdminServiceTest#selfOperation`（4つの操作を1列） [Unit]
- C08: `UserAdminServiceTest#lastActiveAdmin` [Unit]
- C09: `UserAdminServiceTest#resumeRejections`（停止していない） [Unit]
- C10: `UserAdminServiceTest#resumeRejections`（いない） [Unit]
- C11: `UserAdminServiceTest#resetRejections`（いない・負の ID の2つを1列） [Unit]
- C12: `UserAdminServiceTest#resetRejections`（戻すものが無い） [Unit]
- C13: `UserAdminServiceTest#originIsRequired`（3つの操作を1列） [Unit]
- C14: `UserAdminOperationsIT#suspendedOperatorHitsLastAdmin`（外す） [IT]
- C15: `UserAdminOperationsIT#suspendedOperatorHitsLastAdmin`（止める） [IT]
- C16: `UserAdminOperationsIT#resumeAndReset`（戻した後にもう一度戻す） [IT]
- C17: `UserAdminOperationsApiIT#rejections`（自分自身への4つの操作を1列） [IT]
- C18: `UserAdminOperationsApiIT#rejections`（自分自身の失敗回数を戻す） [IT]
- C19: `UserAdminOperationsApiIT#rejections`（停止中の利用者に付ける） [IT]
- C20: `UserAdminOperationsApiIT#rejections`（停止中の管理者から外す） [IT]
- C21: `UserAdminOperationsApiIT#rejections`（管理者に付ける） [IT]
- C22: `UserAdminOperationsApiIT#rejections`（管理者でない利用者から外す。本文の確かめもこの組で行う） [IT]
- C23: `UserAdminOperationsApiIT#rejections`（停止中の利用者を止める） [IT]
- C24: `UserAdminOperationsApiIT#rejections`（停止していない利用者を解く） [IT]
- C25: `UserAdminOperationsApiIT#rejections`（戻すものが無い利用者を戻す） [IT]
- C26: `UserAdminOperationsApiIT#unknownAndMalformedUsers`（5つの操作×3つの無い ID を1列） [IT]
- C27: `UserAdminOperationsApiIT#unknownAndMalformedUsers`（5つの操作×3つの形の誤りを1列） [IT]
- C28: `UserAdminOperationsApiIT#unknownAndMalformedUsers`（題名の言語） [IT]
- C29: `UserAdminResetLoginFailuresApiIT#nothingToReset`（行が無い） [IT]
- C30: `UserAdminResetLoginFailuresApiIT#nothingToReset`（失敗0回。監査の件数は2つの要求の合計） [IT]
- C31: `PgUserAdminFlowIT#failures`（自分自身を止める） [Pg-IT]
- C32: `PgUserAdminFlowIT#failures`（停止していない利用者を解く） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C25（`UserAdminOperationsApiIT#rejections` の戻すものが無い利用者）と C30（`UserAdminResetLoginFailuresApiIT#nothingToReset` の失敗0回）は、同じ IN（API・失敗0回の利用者の失敗回数を戻す）と OU（409 NO_CHANGE・失敗0回のまま）を持つ。C30 は監査の件数まで見るため、C25 は C30 にまとめる候補（同じ IT の層）。[要確認: C25 の利用者にロックの状態の行があるか（作る部品の振る舞いによる）。行が無いなら C29 と同じ組] 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C17（API・自分自身への4つの操作）と C31（Pg-IT・自分自身を止める）は同じ組（層が違う）。Pg-IT は決まりで必要なため残す。C24 と C32 も同じ関係。
- 重複候補: C07（Unit）と C17（API）は「自分自身への4つの操作は SELF_OPERATION」が同じ組。API は 409 の応答と行が変わらないことを見るため価値あり。
- 残した（まとめない）: C02〜C05（Unit）と C21・C20・C22・C23（API）は、それぞれ同じ操作と対象の組。Unit は判定の順・確定・出来事、API は応答の code と DB を見るため価値あり。判定の順の網羅は `RejectionPolicyTest`（性質ベース）が受け持つため、Unit の6列は代表に絞る候補（小さい）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C14・C15（IT）と C08（Unit）は「最後の有効な管理者」の拒否で重なる。C14・C15 は操作する人が停止中という実際の DB の状態で数え方を確かめるため価値あり。
- 重複候補: C12（Unit）と C16（IT）は「戻すものが無ければ NO_CHANGE」が同じ組。C16 は戻した直後の2回目で実際の DB の状態を通すため価値あり。
- C18 の自分自身の失敗回数を戻す拒否は、管理者の自分自身に戻すものが無いため NO_CHANGE になる。[要確認: 自分自身の行にロックの状態の行があるか]
### 5つの管理の操作：認可と操作する人の確かめ直し

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 業務処理（差し替え） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ API（H2） |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ API（内部DB が PostgreSQL） |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 付ける・外す・止めるの3つ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 解く |  | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 失敗回数を戻す |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 5つすべて |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.5 | └ 止める |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[操作する人]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 排他した有効な管理者の一覧にいない | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 読み直すと停止中の管理者 |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 読み直すと管理者でない |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 読み直すといない |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.5 | └ トークン無し |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-3.6 | └ 管理者でない利用者（C06 は管理者の印だけを欠き、業務データの権限はすべて持つ利用者） |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-3.7 | └ ログインの後に停止された管理者のトークン |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ OperatorNotAdmin | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 401 AUTHENTICATION_REQUIRED |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-1.3 | └ 403 ACCESS_DENIED |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-1.4 | └ 401 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[副作用]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 書き換えの口を呼ばず、印なしで確定し、失敗の出来事の理由は NOT_ADMIN | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 書き換えの口を呼ばず、出来事を出す（3回の呼び出しで合わせて3件） |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 対象の行とロックの状態は変わらず、管理の操作の監査は増えない |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-2.4 | └ トークン無しは TOKEN_MISSING、管理者でない利用者は NOT_ADMIN の既存のアクセスの拒否がちょうど1行（要求のパス）で、停止中の管理者は監査の行を増やさない |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-2.5 | └ 拒否の本文に対象の利用者のメールアドレスの印が出ない |  |  |  |  | ◯ | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `UserAdminServiceTest#operatorNotAdminForAdminRows`（`@EnumSource` の3つの操作を1列） [Unit]
- C02: `UserAdminServiceTest#operatorNotAdminForResumeAndReset`（解く・停止中の管理者） [Unit]
- C03: `UserAdminServiceTest#operatorNotAdminForResumeAndReset`（戻す・管理者でない） [Unit]
- C04: `UserAdminServiceTest#operatorNotAdminForResumeAndReset`（解く・いない） [Unit]
- C05: `UserAdminAuthorizationApiIT#authorization（GRANT_ADMIN〜RESET_LOGIN_FAILURES by ANONYMOUS）` [IT]（5つの操作の5行を1列）
- C06: `UserAdminAuthorizationApiIT#authorization（GRANT_ADMIN〜RESET_LOGIN_FAILURES by FULL_ROLE_WITHOUT_ADMIN_FLAG）` [IT]（5行を1列）
- C07: `UserAdminAuthorizationApiIT#authorization（GRANT_ADMIN〜RESET_LOGIN_FAILURES by SUSPENDED_ADMIN）` [IT]（5行を1列。管理者の操作が 204 で監査が1件増えることは、もとはこの流れの最後に付ける操作だけで見ていた。段4で同じ表の `（… by ADMIN）` の5行になり、5つの操作のすべてで、管理の操作の監査がちょうど1行増え、ほかの監査の行が増えないことを見る）
- C08: `PgUserAdminFlowIT#failures`（管理者でない利用者が止める） [Pg-IT]
- C09: `PgUserAdminFlowIT#failures`（トークン無しで止める） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06（IT）と C08（Pg-IT）、C05 と C09 は同じ組（層が違う）。Pg-IT は決まりで必要なため残す（C06 は段4で、管理者の印だけを欠く利用者にした）。
- 認可の 401・403 は決まりで必要。一覧の表の C21〜C24、表示名の変更の表の C19〜C21 と同じ形を、操作の API ごとに確かめている（API が違うため重複ではない）。段4で、3つのクラスに散っていたこれらを `UserAdminAuthorizationApiIT` の1つの表（7つの口 × 4つの主体）にまとめた。表は口ごとに、管理者なら成功する状態の対象を作る（外すは管理者、解くは停止中、戻すは失敗5回でロック中）。
- C01〜C04 は、入口の認可を通った後に業務処理の中で操作する人を確かめ直す（BR2.5）経路。同時に起きる場合は下の同時の操作の表で見る。

### 5つの管理の操作：混み合い（行の排他の上限切れ）と途中の失敗

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 業務処理（差し替え） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 業務処理（実際の DB） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ API（H2。別の接続が行を FOR UPDATE で持ち続ける） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 付ける | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 外す |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 止める |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |
| IN | IN-2.4 | └ 解く |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 失敗回数を戻す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[排他できない所・失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 管理者の行の排他が Busy | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 対象の行の排他が Busy |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ ロックの状態の行の準備が Busy |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 止めた後のトークンの取り消しが排他の上限切れ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 止めた後のトークンの取り消しがほかの失敗（一意の違反） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 止めた後のトークンの取り消しが例外（試しの失敗） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.7 | └ 対象の利用者の行を持たれている |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |
| IN | IN-3.8 | └ 対象のロックの状態の行を持たれている |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.9 | └ 対象はログイン済み（リフレッシュトークンを1件持つ） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-3.10 | └ 対象のリフレッシュトークンの行を持たれている |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Busy | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 同じ例外をそのまま投げる |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 409 USER_ADMIN_BUSY（500 にならない） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.4 | └ 排他の読み取りの上限（3000 ミリ秒）以上待つ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-1.5 | └ 書き込みの待ち（1000 ミリ秒以上）を待つ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[トランザクションと呼び出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 巻き戻しの印を1回付けて巻き戻し、確定しない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 排他の口だけを呼び、待ち合わせ・出来事・トークンを呼ばない | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 停止 → トークンの取り消しの順に呼び、出来事を出さない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 印を付けずに例外で巻き戻し、出来事を出さない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[DB]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 停止とトークンの取り消しが一緒に巻き戻る（停止なし・トークンは前の数） |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 利用者の列とロックの状態は変わらず、監査も増えない |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.3 | └ リフレッシュトークンは無効にならない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ 行を放した後は 204 で止められる |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[応答の本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 対象のアドレス・氏名・H2 の例外名・Timeout の文字が出ず、題名と説明に対象の ID が出ない |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-5 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ WARN が1件（スタックトレースなし、キーは排他の種類 REFRESH_TOKEN_ROWS と例外のクラスの名前だけ、文に行の値なし） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ ログなし |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserAdminServiceTest#busyMarksRollbackOnly`（GRANT_ADMIN） [Unit]
- C02: `UserAdminServiceTest#busyMarksRollbackOnly`（REVOKE_ADMIN） [Unit]
- C03: `UserAdminServiceTest#busyMarksRollbackOnly`（SUSPEND） [Unit]
- C04: `UserAdminServiceTest#busyMarksRollbackOnly`（RESUME） [Unit]
- C05: `UserAdminServiceTest#busyMarksRollbackOnly`（RESET_LOGIN_FAILURES） [Unit]
- C06: `UserAdminServiceTest#suspendRevocationLockTimeoutIsBusy` [Unit]
- C07: `UserAdminServiceTest#suspendRevocationOtherFailureIsThrown` [Unit]
- C08: `UserAdminOperationsIT#suspendRollsBackAsOne` [IT]
- C09: `UserAdminSecretLeakIT#operationsTraceLevel`（付ける。利用者の行を持たれる） [IT]（2巡目 段1で `UserAdminBusyApiIT#grantAdmin` から移した。C10〜C14 も同じ）
- C10: `UserAdminSecretLeakIT#operationsTraceLevel`（外す。利用者の行を持たれる） [IT]
- C11: `UserAdminSecretLeakIT#operationsTraceLevel`（止める。ログイン済みの対象の利用者の行を持たれる） [IT]
- C12: `UserAdminSecretLeakIT#operationsTraceLevel`（止める。ログイン済みの対象のリフレッシュトークンの行を持たれる。放した後に止める） [IT]
- C13: `UserAdminSecretLeakIT#operationsTraceLevel`（解く。利用者の行を持たれる） [IT]
- C14: `UserAdminSecretLeakIT#operationsTraceLevel`（失敗回数を戻す。ロックの状態の行を持たれる） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C15・C16（`UserAdminBusyLogTraceIT#eachBusyWarningHasOneLockWarningWithSameTraceId`。クラスごと消した）と、その2行（OU-4.2 応答の traceId は空でない・OU-5.3 変換の境界の WARN ごとに同じ traceId の排他の失敗の WARN がちょうど1行）（残す側は漏れの表の C03 `UserAdminSecretLeakIT#operationsTraceLevel` の OU-3.5、409 の本文の code は C09・C12）。C03 は同じ2つの経路（付けるで利用者の行を持つ ADMIN_ROWS・止めるでリフレッシュトークンの行を持つ REFRESH_TOKEN_ROWS）を含む6つの上限切れで、応答の traceId ごとにアプリの WARN がちょうど2行あり、1行が排他の種類と例外のクラスの名前（排他の失敗の WARN）、1行が code USER_ADMIN_BUSY（変換の境界の WARN）を持つことを確かめる。本体では、変換の境界の WARN は code を持ち排他の種類を持たず、排他の失敗の WARN は排他の種類を持ち code を持たないため、2行の内訳は1行ずつに決まる。応答の traceId が空でないことは、C03 が traceId で2行を引けることと、共通の `TracingAndLoggingIT`（traceId が 32 桁の16進）が受け持つ。
- まとめた（2巡目 段1）: C09〜C14 は、もとの `UserAdminBusyApiIT` の6つのテストで、漏れの表の C03（`UserAdminSecretLeakIT#operationsTraceLevel`）が同じ6つの上限切れ（同じ持ち方の SQL・同じ操作・同じ種類の対象）を TRACE で起こしていたため、`UserAdminBusyApiIT` の確かめ（OU-1.3〜OU-1.5・OU-3.1〜OU-3.4・OU-4.1）を C03 の上限切れの補助 `busy()` と流れの中に移し、クラスを消した（Spring の文脈の起動が1回と、3 秒の待ちが6回減った）。列は消していない。止める操作の利用者の行の上限切れ（C11）は、成功の操作に使う利用者ではなく、ログインしてトークンを持たせた別の利用者を対象にした（もとの C11 と同じ準備）。行を放した後に止める要求（C12 の OU-3.4）は、漏れの確かめの区間の外で送る。もとの C14 は失敗5回の対象、移した先は失敗4回で解除の時刻を持つ対象（ロックの状態の行の排他で止まり、値を読む前に Busy になる同じ分岐）。
- 重複候補: C03（Unit・止めるの Busy）と C11（API）は同じ組。API は実際の上限の待ちと監査が増えないことを見るため価値あり。C01〜C05 と C09〜C14 も同じ関係。
- 重複候補: C07（Unit）と C08（IT）は「トークンの取り消しの失敗はそのまま投げて巻き戻す」が重なる。C08 は実際の DB で停止とトークンが一緒に巻き戻ることを見るため価値あり。
- C06 と C12 は「トークンの取り消しの上限切れは Busy（409）」の Unit と IT の組。IT は実際の書き込みの待ちを起こすため価値あり。
### 5つの管理の操作：同時の重なり（UserAdminConcurrencyIT・ResetLoginConcurrencyIT・SuspendWhileLoginIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[先の操作（行の排他を得た所で待ち合わせの口に止める）]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 管理者 A が管理者 B の印を外す | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 管理者 A が管理者 B を止める |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 管理者 A が利用者 C に印を付ける |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 管理者 A が管理者 X の印を外す |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 管理者 X が利用者 T の失敗回数を戻す（ロックの状態の行を排他） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 管理者がしきい値−1 の利用者の失敗回数を戻す |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ しきい値−1 の利用者の誤ったパスワードのログイン（ロックの状態の行を排他） |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 管理者が利用者を止める（数える直前で止める） |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[後の操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ B が A の印を外す | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ B が A を止める |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ C が A の印を外す |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ X が利用者 T に印を付ける |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ X が停止中の T を解く |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ A が X の印を外す |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 同じ利用者の誤ったパスワードのログイン |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 管理者が同じ利用者の失敗回数を戻す |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 同じ利用者の正しいパスワードのログイン |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[有効な管理者]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ A と B の2人 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ A の1人 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ A と X（ほかにもいうる） |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1 | **[待ち]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 後の操作は、先の操作を進めた時点でまだ終わっていない（行の排他を待った） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |
| OU | OU-1.2 | └ 後の操作は、先の操作を進めた時点で終わっていた（待たなかった） |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 先は Done、後は LAST_ACTIVE_ADMIN | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 先も後も Done |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 先は Done、後は OperatorNotAdmin |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 後は Done、先は OperatorNotAdmin |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ 戻すは Done、ログインの失敗は AUTHENTICATION_FAILED（5xx にならない） |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.6 | └ 止めるは Done、ログインは対象の利用者のトークンを得る |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[DB]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 有効な管理者は A だけ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 有効な管理者は C だけ |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ A は止まっていない |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ T に印は付かない |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.5 | └ T は停止のまま |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.6 | └ 失敗の回数は3のまま |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.7 | └ 失敗1回・ロックなし（戻した後から数える） |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.8 | └ 失敗0回・ロックなし |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.9 | └ 停止になり、ログインで作られたリフレッシュトークン（1件）も無効 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[監査]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 成功1件と LAST_ACTIVE_ADMIN の失敗1件（種類はそれぞれの操作） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 対象の行は NOT_ADMIN の失敗1件だけ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `UserAdminConcurrencyIT#mutualRevoke` [IT]
- C02: `UserAdminConcurrencyIT#revokeAgainstSuspend` [IT]
- C03: `UserAdminConcurrencyIT#mutualSuspend` [IT]
- C04: `UserAdminConcurrencyIT#grantedWhileWaitingIsCounted` [IT]
- C05: `UserAdminConcurrencyIT#operatorRevokedWhileWaitingOnFlagOperation` [IT]
- C06: `UserAdminConcurrencyIT#operatorRevokedWhileWaitingOnResume` [IT]
- C07: `UserAdminConcurrencyIT#operatorRevokedWhileResetting` [IT]
- C08: `ResetLoginConcurrencyIT#resetFirst` [IT]
- C09: `ResetLoginConcurrencyIT#loginFirst` [IT]
- C10: `SuspendWhileLoginIT#loginPassesWhileSuspendWaits` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02・C03 は OU（先は成功・後は LAST_ACTIVE_ADMIN・有効な管理者は A だけ）が同じで、外す・止めるの組み合わせが違う。最後の管理者の保護の組の網羅（外す×外す・外す×止める・止める×止める）のため重複ではないが、止める×外す（先が止める、後が外す）の組は無い。[要確認: 足りない組を足すか、3つで足りるとするか]
- 重複候補: C05 と C06 は同じ先の操作で、後の操作（付ける・解く）の経路（管理者の行の排他・対象の行の排他）が違う。重複ではない。
- 同時に起きない場合の同じ理由の拒否は、拒否の表（`UserAdminServiceTest`・`UserAdminOperationsIT`）と認可の表で見る。

## 漏れと構造

### 利用者の管理の秘密の漏れ（UserAdminSecretLeakIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[要求の一連]** |  |  |
| IN | IN-1.1 | └ 一覧の検索（印・大文字の氏名・長すぎる文字）と表示名の変更（成功・制御文字・いない ID） | ◯ |  |
| IN | IN-1.2 | └ 5つの操作の成功、拒否（管理者に付ける・自分の印を外す）、いない ID、6つの行の排他の上限切れ |  | ◯ |
| IN | IN-2 | **[ログの水準]** |  |  |
| IN | IN-2.1 | └ `cherry.mastersmith` と Spring Data の追跡のロガーを TRACE | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |
| OU | OU-1.1 | └ 200・200・400・204・400・404 | ◯ |  |
| OU | OU-1.2 | └ 一覧の応答にハッシュ・失敗の回数が出ない | ◯ |  |
| OU | OU-1.3 | └ 誤り・変更の応答にアドレス・氏名・検索の文字・変更した名前が出ない | ◯ |  |
| OU | OU-1.4 | └ 204×5・409・409・404、上限切れはすべて 409 |  | ◯ |
| OU | OU-1.5 | └ すべての応答に秘密・ハッシュの印・失敗の回数・H2 の例外名が出ない |  | ◯ |
| OU | OU-2 | **[監査]** |  |  |
| OU | OU-2.1 | └ 一覧と表示名の変更は監査に残らない | ◯ |  |
| OU | OU-3 | **[ログ]** |  |  |
| OU | OU-3.1 | └ アドレス・氏名・検索の文字・変更した名前・パスワードのハッシュ・管理者のアドレスが出ない | ◯ |  |
| OU | OU-3.2 | └ 追跡が controller・service・利用者の機能・repository の各層に出て、引数は *** に伏せる | ◯ |  |
| OU | OU-3.4 | └ 対象のアドレス・氏名・ハッシュ・リフレッシュトークンのハッシュ・解除の予定の時刻・H2 の例外名が出ない |  | ◯ |
| OU | OU-3.5 | └ 上限切れごとにアプリの WARN が2行（排他の種類と例外のクラスの名前・code）で同じ traceId、アプリの外の WARN は Hibernate の誤りのロガーだけ、アプリの ERROR なし |  | ◯ |
| OU | OU-3.6 | └ 追跡が操作の各層（排他の口・ロックの準備を含む）に出る |  | ◯ |
| OU | OU-3.7 | └ すべての行が JSON | ◯ |  |

#### 2. 列とテストの対応表
- C01: `UserAdminSecretLeakIT#traceLevel` [IT]
- C03: `UserAdminSecretLeakIT#operationsTraceLevel` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- C03 の OU-3.5（上限切れの WARN が2行で同じ traceId）は、混み合いの表から消した `UserAdminBusyLogTraceIT`（C15・C16）のログの結び付き（Intent 261004-safety-carryover の FR3.1）も受け持つ。
- 2巡目 段1で、C03 の6つの上限切れに、もとの `UserAdminBusyApiIT` の確かめ（409 の code・待った時間・利用者の行とロックの状態の行と監査が変わらない・応答に Timeout の文字と対象の ID が無い・トークンが無効にならない・放した後は止められる）を足した。その確かめは混み合いの表の C09〜C14 に置く（この表には写さない）。止める操作の利用者の行の上限切れの対象を、ログインしてトークンを持たせた別の利用者にしたため、その利用者のアドレス・氏名・ハッシュ・リフレッシュトークンのハッシュも漏れを探す値に足した。
- 消した: C02（`#infoLevel`）と C04（`#operationsInfoLevel`）。既定の INFO で同じ要求の一連を流す組（残す側は C01・C03）。本体にログの水準で分かれる経路は無く、水準で変わるのは追跡の部品（`TraceAspect`）が TRACE のときに呼び出しを包んでログを足すことだけ（同じ例外をそのまま投げ直す）。C01・C03 は INFO で出る行をすべて含む出力に同じ確かめをする。C02・C04 だけが見ていた「追跡の行が出ない」（OU-3.3）は既定の水準の確かめで、漏れの確かめではない。機能ごとの SecretLeakIT は TRACE の C01・C03 で残る。
- C01 の OU-2.1（一覧と変更は監査に残らない）は、一覧の表の C03・表示名の変更の表の C04 と重なる（小さい）。

### 利用者の管理の機能の境界（UserAdminBoundaryArchitectureTest）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象のクラス]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 利用者の管理の機能のクラス（テストを除く） | ◯ | ◯ | ◯ |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 利用者の管理の機能の web の外のクラス |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 利用者の機能のクラス |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 利用者の管理の機能と監査の外のクラス |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ すべてのクラスの書き換えの口の呼び出し |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 監査の機能のクラス |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[決まり]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ user・auth は service と domain だけを使い、invitation・dsl・dslmanage・targetdb・mail・appearance・audit に依存しない（user.service・auth.service への依存が実際にあることも確かめる） | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ JPA のエンティティに依存しない |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ access に依存せず、web は access.domain.AccessProblemTypes だけを使う |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ auth に依存しない |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 利用者の管理の機能に依存するのは監査だけ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ トランザクションの注釈を使わず、TransactionTemplate への依存は service の中だけ |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 管理者の印・停止・トークン・失敗回数を書き換える口は、持ち主のクラスの中と useradmin.service からだけ呼ばれ、5つの口はどれも useradmin.service から呼ばれている |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 監査は useradmin.domain だけに依存する（実際に依存していること、web が access.domain を実際に使っていることも確かめる） |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `UserAdminBoundaryArchitectureTest#allowedFeatures` [Arch]
- C02: `UserAdminBoundaryArchitectureTest#noEntities` [Arch]
- C03: `UserAdminBoundaryArchitectureTest#accessOnlyForTheProblemType` [Arch]
- C04: `UserAdminBoundaryArchitectureTest#userDoesNotDependOnAuth` [Arch]
- C05: `UserAdminBoundaryArchitectureTest#onlyAuditDependsOnUserAdmin` [Arch]
- C06: `UserAdminBoundaryArchitectureTest#transactionsOnlyInService` [Arch]
- C07: `UserAdminBoundaryArchitectureTest#writePortsOnlyFromUserAdminService` [Arch]
- C08: `UserAdminBoundaryArchitectureTest#auditUsesOnlyUserAdminDomain` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の「audit に依存しない」と C05・C08 は向きの違う組で、重複ではない。C01 と C02 は対象が違う（パッケージとエンティティ）。
- 残した: C04（user は auth に依存しない）は、利用者の機能の境界テスト（`UserBoundaryArchitectureTest#dependsOnlyOnCommon` の禁止の一覧に auth がある）と同じ規則。消してよい ArchUnit の規則は全体の `ArchitectureTest` の規則に完全に含まれるものに限り、全体の `ArchitectureTest` にこの規則は無いため残した。C06（トランザクションの境界）も、全体の `ArchitectureTest#transactionsOnlyInService`（service の外の注釈だけを禁じる）より厳しい（useradmin の中では service の中の注釈も禁じ、`TransactionTemplate` を service に限る）ため残した。
- 重複候補: C06 のトランザクションの決まりは、招待の機能の `InvitationBoundaryArchitectureTest#transactionsOnlyInService` と同じ形（機能ごとに足す決まりのため重複ではない）。
