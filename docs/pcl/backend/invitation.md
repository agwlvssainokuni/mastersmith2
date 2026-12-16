# 招待（invitation）のテストの PCL

`backend/src/test/java/cherry/mastersmith/invitation/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/invitation/InvitationBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/invitation/domain/BaseUrlRuleTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/domain/InvitationDomainValuesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/domain/InvitationRequestValidationTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/invitation/domain/InvitationTokenTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/invitation/domain/InvitationValidityTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/invitation/domain/RegistrationUrlTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/domain/RegistrationValidationTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/lock/InvitationLockQueriesImplTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/postgres/PgInvitationFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/repository/InvitationRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/repository/InvitationSchemaIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationCleanupIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationCleanupJobTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationConcurrencyIT.java` | [IT]（3巡目 伏せ字で、もとの `InvitationSecretLeakIT.UniqueViolation#traceLevel` を `#overlapLeaksNothing` として移した） |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationMailDispatcherTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationSendResultIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationServiceSupportTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/InvitationSettingsTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/RegistrationConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/RegistrationRollbackIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/service/RegistrationServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitationAdminApiIT.java` | [IT]（3巡目 伏せ字で、もとの `InvitationSecretLeakIT.LockTimeout#traceLevel` を組 `LockTimeout`（`@Nested`）の `#traceLevel` として移した） |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitationAuditIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitationAuditWriteFailureIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitationFlowIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitationMailIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitationSendConnectionIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitationSendFailureIT.java` | [IT]（3巡目 伏せ字で、もとの `InvitationSecretLeakIT.Flow#sendFailureLeaksNothing` を `#refusedConnectionWithTrace` として移した） |
| `backend/src/test/java/cherry/mastersmith/invitation/web/InvitedPersonAuthenticationIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/RegistrationApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/invitation/web/RegistrationPublicScopeIT.java` | [IT] |

`testsupport/InvitedPersonIdsIT.java` はテストの部品（`InvitedPersonIds`）の不具合の再現のテストで、招待の機能そのものを確かめないため表にしていません。

## 表の目次

1. InvitationToken（招待のトークン）（11 列）
2. InvitationRequestValidation（招待の要求の入力の検証）と InvitationEmail（19 列）
3. InvitationValidity（有効の判定と拒否の理由）（9 列）
4. BaseUrlRule（ベース URL の決まり）（15 列）
5. RegistrationUrl（招待の URL）（1 列）
6. RegistrationValidation（登録の完了の入力の検証）（16 列）
7. InvitationDomainValues（使える設定・問題の種類・出来事・送信の結果・変換）（13 列）
8. InvitationSettings（招待の設定の起動時の確かめ）（13 列）
9. InvitationMailDispatcher と招待メールの送信の失敗（6 列）
10. 送信の結果の記録（recordSendResult と送り直しの追い越し）（6 列）
11. InvitationCleanupJob（招待の定期の削除）と削除の問い合わせ（9 列）
12. 部品（トークンの発行・問題の種類の一覧・操作の名前）（2 列）
13. 招待の発行（InvitationService.invite・`POST /api/admin/invitations`）：入力・設定・登録済み・招待中（17 列）
14. 招待の発行（InvitationService.invite・`POST /api/admin/invitations`）：置き換え・同時の招待・送信の最中の接続（7 列）
15. 招待の一覧（InvitationService.list・`GET /api/admin/invitations`・一覧の問い合わせ）（14 列）
16. 送り直しと取り消し（InvitationService.resend・cancel・`POST .../{id}/resend`・`DELETE .../{id}`）（9 列）
17. 招待の管理の API の認可（4 列）
18. リンクの確かめ（RegistrationService.verify・`POST /api/registration/verify`）（12 列）
19. 登録の完了（RegistrationService.complete・`POST /api/registration/complete`）（19 列）
20. 同じ招待への同時の操作（RegistrationConcurrencyIT）（5 列）
21. 登録の公開の範囲（RegistrationPublicScopeIT）（7 列）
22. 招待中の人の認証（InvitedPersonAuthenticationIT）（4 列）
23. 招待と登録の監査（InvitationAuditIT・InvitationAuditWriteFailureIT）（9 列）
24. 招待の行の排他の読み取り（InvitationLockQueriesImpl と上限切れ）（4 列）
25. 招待の DB アクセスと表（InvitationRepositoryIT#reads・InvitationSchemaIT）（4 列）
26. 招待から登録・ログインまでの代表の流れ（2 列）
27. 招待の機能の境界（InvitationBoundaryArchitectureTest）（5 列）

## 重複候補の要約

この PCL 全体（27 枚の表・242 列。3巡目 層の重なりで 23 列を外した。その前は 27 枚の表・265 列（3巡目 伏せ字で数え直した。さらに前は 28 枚の表・270 列）。下の「3巡目 伏せ字」と「3巡目 層の重なり」の段落）で、変換メモに「重複候補」として挙げた組は 49 件です（「重複ではない」と判断したものを除く）。段3（重複を消す）では、漏れの確かめの INFO の回の2つ（3. と 8.）を消しました（合わせて 2 列）。ほかの候補は、まとめる候補か、層の価値がある組のため残しました。段4（重複をまとめる）で、Spring のテストの文脈をそれぞれ起こしていた3つの SecretLeakIT を `InvitationSecretLeakIT` の組（`@Nested`。`Flow`・`LockTimeout`・`UniqueViolation`）にまとめ（文脈の起動が3回から1回になった。TRACE の確かめは全部残した）、招待の管理の API の認可の確かめを `team.md` の「権限ごとの API の認可のテストの共通の形」の表（`InvitationAdminApiIT#authorization`、4つの口 × 4つの主体 = 16 行）にした。そのほかのまとめる候補は、片方を消して他方に任せる形・表明を外して絞る形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）・層が違う組のため、各表の変換メモに「残した（まとめない）」と理由を書きました。2巡目 段3（テストの見直し）で、移行の履歴の行だけを見る確かめ（`InvitationSchemaIT#migrationApplied`）を消しました（1 列。表 25 の変換メモ。3巡目 伏せ字で表 24 を外す前は表 26）。目立つものは次のとおりです。

2巡目 段1（テストの時間）で、招待の送信の失敗の IT のうち失敗の種類だけが違う2つ（`InvitationSendFailureIT#connectionRefused`・`#silentReceiver`）と、設定が無いときの 503 の SMTP なしの組（`InvitationAdminApiIT#notConfigured` の1つ）を消し、同じ設定で起動していた `InvitationMailIT#noBaseUrlWithHost` を `InvitationAdminApiIT#notConfigured` の起動の中へ移した（アプリの起動が4回減った）。理由はそれぞれの表の変換メモ。

3巡目 伏せ字（本体の型ごとの toString の上書きを外し、追跡の引数と戻り値を宣言の型で一律に伏せる形にした。機能ごとの `*SecretLeakIT` は `ApplicationSecretLeakIT` にまとめた）で、次のとおり直した。文字列の形（伏せ字）を確かめていた単体テストの列を消した（InvitationToken の C11・BaseUrlRule の C16・RegistrationUrl の C02・リンクの確かめの C05 はメソッドごと、または表明のまとまりごと消した）。表明だけを消した列は OU を直した（InvitationEmail の C15 は値を読み出す確かめに変わった。招待の一覧の C01 はページの文字列の OU-2.4 を外した）。`InvitationSecretLeakIT` を消し、表 24「招待と登録の秘密の漏れ（InvitationSecretLeakIT.Flow#noSecretLeaks）」（1 列）を外した。その主な流れは `ApplicationSecretLeakIT.InvitationsAndMail#invitationFlow`（architecture.md の「アプリ全体の漏えいの防止」の表）が受け持つ。表 24 の確かめのうち、すべての行が JSON であること（もとの OU-1.2）、招待と登録の監査の行が5件であること（OU-3.1 の件数。招待の監査の件数は表 23 の `InvitationAuditIT` が別に確かめる）、送り直しの応答に `register#token` が無いこと（OU-2.2 の一部。招待の応答は招待の一覧の表の C13 `InvitationAdminApiIT#createsAndLists` が見る）は移していない。ほかの3つの組は、もとの機能の結合テストへ移した: 送信の失敗（送信の失敗の表の C09 → C10 `InvitationSendFailureIT#refusedConnectionWithTrace`）・排他の上限切れ（排他の表の C11 → C13 `InvitationAdminApiIT.LockTimeout#traceLevel`）・招待中の一意の違反（招待の発行の表（置き換え・同時の招待）の C07 → C09 `InvitationConcurrencyIT#overlapLeaksNothing`）。あわせて `InvitationConcurrencyIT#onlyOneIsCreated`（同じ表の C05）の発行の監査の数えを、このテストの始めの番号より後の行に絞った（同じ内部DB を使う新しいテストが行を足すため。期待の値の 1 は同じ）。表から外した列は 5 列（移した 3 列は外して足した）で、今は 27 枚の表・265 列。目次の番号は、表 24 を外して 25〜28 を 24〜27 に振り直した。あわせて、目次の表 17 の列の数を実際の 4 列に直した（前は 2 列と書いていた）。

3巡目 層の重なり（層ごとに重ねて確かめる単体テストを消す）で、調べの報告の「消す」の区分のうち、同じ入力と結果を結合テスト（一部は残す共通の単体テスト）が確かめると確かめられたものだけを消した。外した列は 23 列（RegistrationUrl の C01、InvitationDomainValues の C07・C12、送信の失敗の C01、定期の削除の C01・C03、部品の C01、招待の発行（入力）の C16、送り直しと取り消しの C02・C03、登録の完了の C01〜C05・C07、排他の C01〜C05・C07・C09）で、今は 27 枚の表・242 列（前は 27 枚の表・265 列）。表ごと外した表は無い。消したメソッドは 8 クラスの 18 メソッド（流れるケースは 34 件）。調べの報告でクラスごと消す区分だった `RegistrationServiceTest`・`InvitationServiceSupportTest`・`RegistrationUrlTest` も、IT が確かめない結果を持つメソッドがあったため、クラスは残した。消さなかった「消す」の件（`RegistrationServiceTest#completes`・`#verifyLink`、`InvitationServiceSupportTest#catalog`・`#operations`、`RegistrationUrlTest#requiresValues`、`InvitationServiceTest#invalidFirst`・`#notConfigured`・`#registered`・`#replacesExpired`・`#listRows`・`#resendAndCancel`、`InvitationMailDispatcherTest#successNoLog`・`#failureLog`、`InvitationCleanupJobTest#repeatsFullBatches`、`InvitationDomainValuesTest#problemTypes`）と理由は、各表の変換メモの「残した（3巡目 層の重なり）」に書いた。

1. 同じ層で一方が他方の一部: `InvitationMailIT#lineBreakRecipient` は `InvitationAdminApiIT#inputErrors` の CRLF の回（400・行もメールも増えない）の一部。まとめる候補（メールが届かない確かめは残す）。 段4でも残した（まとめない）: 片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
2. 同じ層で同じ組の境目: `InvitationCleanupIT#endedBoundary`・`#expiredPendingBoundary`・`#resentRowIsKept` と `InvitationRepositoryIT#deleteEnded`・`#deleteExpiredPending`（境目ちょうど・1 マイクロ秒後・送り直した行）。境目の確かめを片方に寄せる候補。 段4でも残した（まとめない）: 境目の確かめを片方に寄せる形は共通の決まりの 4 に当たるため。
3. 同じ準備の作り直し: `InvitationConcurrencyIT#onlyOneIsCreated` と `InvitationUniqueViolationSecretLeakIT#traceLevel`（段4で `InvitationSecretLeakIT.UniqueViolation#traceLevel` にまとめた。3巡目 伏せ字で同じ `InvitationConcurrencyIT` の `#overlapLeaksNothing` へ移した）（同じアドレスへの同時の招待で1件が招待・1件が招待中）。結果の確かめをどちらかに寄せる候補（SecretLeakIT は決まりで必要なため残す）。段3で、同じクラスの `#infoLevel` を消した（本体にログの水準で分かれる経路は無く、TRACE の出力は INFO の行をすべて含む）。 段4でも残した（まとめない）: 結果の確かめを片方に寄せる形は共通の決まりの 4 に当たり、文脈（待ち合わせの部品と TRACE）も違うため。
4. 同じ層で同じ組: `InvitationSendResultIT#pendingIsShownAsFailed` と `InvitationAdminApiIT#listFlags`（PENDING を FAILED と見せる）。`InvitationServiceTest#listRows`（ページ 3）と `InvitationAdminApiIT#listing`（ページ 3）。`RegistrationApiIT#verifyValid`（一致しない 43 文字）と `RegistrationPublicScopeIT#postsArePublic`。
5. 同じ Unit の層の重なり: `InvitationServiceSupportTest#issuer`・`#catalog` と `InvitationTokenTest#generated`・`#distinctAndStable`、`InvitationDomainValuesTest#problemTypes`。
6. 下の層と同じ境界の繰り返し: `RegistrationApiIT#rejectionsAreIdentical` の 42 文字・44 文字・使えない文字の3回（`InvitationTokenTest` の境界と同じ。API では1回に絞る候補）。 段4でも残した（まとめない）: 回数を絞る形は流れるケースの数が減り、共通の決まりの 4 に当たるため。
7. 層の違う同じ組（価値ありと判断）: `InvitationServiceTest` と `InvitationAdminApiIT`、`RegistrationServiceTest` と `RegistrationApiIT`・`RegistrationRollbackIT` の多く。IT は実際の DB・Spring の配線・応答の形を見る。
8. 決まりで必要なため消さない組: `InvitationFlowIT` と `PgInvitationFlowIT`、`RegistrationPublicScopeIT` と `PgInvitationFlowIT#unknownTokenIsRejected`（[Pg-IT]）、`InvitationLockTimeoutLeakIT` の TRACE（段4で `InvitationSecretLeakIT.LockTimeout` にまとめた。3巡目 伏せ字で `InvitationAdminApiIT.LockTimeout` へ移した）。同じクラスの INFO（`#infoLevel`）は段3で消した（3. と同じ理由）。
9. 残した: `InvitationBoundaryArchitectureTest#transactionsOnlyInService`（全体の `ArchitectureTest` は service の外の `@Transactional` だけを禁じ、招待の機能の中では service の中の注釈も禁じて `TransactionTemplate` を service に限るこちらの方が厳しい。全体の規則に含まれないため）。

## 表

## domain

### InvitationToken（招待のトークン）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** | | | | | | | | | | | |
| IN | IN-1.1 | └ 乱数から生成する | ◯ | ◯ | | | | | | | | | ◯ |
| IN | IN-1.2 | └ 文字列から作る・読む | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-2 | **[文字列の形]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 許す文字だけで 43 文字（英大文字と末尾の `_`） | | | ◯ | ◯ | | | | | | | |
| IN | IN-2.2 | └ `-` だけで 43 文字 | | | | ◯ | | | | | | | |
| IN | IN-2.3 | └ null | | | | | ◯ | | | | | | |
| IN | IN-2.4 | └ 空文字 | | | | | | ◯ | | | | | |
| IN | IN-2.5 | └ 42 文字 | | | | | | | ◯ | | | | |
| IN | IN-2.6 | └ 44 文字 | | | | | | | | ◯ | | | |
| IN | IN-2.7 | └ 43 文字目が URL セーフの Base64 の外の文字（`+`・`/`・`=`・空白・全角・アクセント付き） | | | | | | | | | ◯ | | |
| IN | IN-2.8 | └ 任意の文字列（長さ 50 まで・41〜45 文字の Base64 系の文字） | | | | | | | | | | ◯ | |
| IN | IN-3 | 生成した値を読み直す | | ◯ | | | | | | | | | ◯ |
| OU | OU-1 | **[値とハッシュ]** | | | | | | | | | | | |
| OU | OU-1.1 | └ 値は 43 文字で URL セーフの文字だけ | ◯ | | | | | | | | | | |
| OU | OU-1.2 | └ ハッシュは 32 バイト | ◯ | | | | | | | | | | |
| OU | OU-1.3 | └ 2回の生成の値とハッシュが異なる | | ◯ | | | | | | | | | |
| OU | OU-1.4 | └ 同じ値を読み直すと同じハッシュ・同じトークン | | ◯ | | | | | | | | | ◯ |
| OU | OU-1.5 | └ ハッシュは値の UTF-8 の SHA-256 | | | ◯ | | | | | | | | |
| OU | OU-2 | **[parse]** | | | | | | | | | | | |
| OU | OU-2.1 | └ 読める | | | | ◯ | | | | | | | ◯ |
| OU | OU-2.2 | └ 読めない（空） | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| OU | OU-2.3 | └ 43 文字ですべて許す文字のときに限り読める | | | | | | | | | | ◯ | |
| OU | OU-3 | **[コンストラクター]** | | | | | | | | | | | |
| OU | OU-3.1 | └ IllegalArgumentException で、例外の文に値が出ない | | | | | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01: `InvitationTokenTest#generated` [Unit]
- C02: `InvitationTokenTest#distinctAndStable` [Unit]
- C03: `InvitationTokenTest#hashIsSha256` [Unit]
- C04: `InvitationTokenTest#parsesBoundary`（2つの 43 文字の値を1列にまとめた） [Unit]
- C05: `InvitationTokenTest#rejectsLength`（null） [Unit]
- C06: `InvitationTokenTest#rejectsLength`（空文字） [Unit]
- C07: `InvitationTokenTest#rejectsLength`（42 文字） [Unit]
- C08: `InvitationTokenTest#rejectsLength`（44 文字） [Unit]
- C09: `InvitationTokenTest#rejectsCharacters`（6 文字の `@ValueSource` を1列にまとめた。どの文字も同じ IN・OU の組） [Unit]
- C10: `InvitationTokenTest#parsedOnlyWhenWellFormed` [Prop]
- C12: `InvitationTokenTest#generatedIsAlwaysParsed` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 の「生成した値を読み直すと同じハッシュ」と C12（性質ベース）は、生成→parse の往復が重なる。C12 は 200 回の生成で確かめるため C02 の往復の部分は C12 にまとめる候補（小さい。性質ベースのテストは決まりで必要なため C12 は残す）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C05〜C09 と C10（性質ベース）は「43 文字・許す文字以外は読めない」が重なる。C10 の乱数は境界（42・44・null・空）を必ず通るとは限らないため、例の列は境界の裏付けとして残す価値あり。
- 消した（3巡目 伏せ字）: C11（`InvitationTokenTest#toStringHidesValue`。文字列の形に値とハッシュ（16進）が出ない）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（OU-4 を外した）。追跡のログにトークンが出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT.InvitationsAndMail#invitationFlow`（architecture.md）が受け持つ。

### InvitationRequestValidation（招待の要求の入力の検証）と InvitationEmail

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[メールアドレス]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 正規化の後に 254 文字 | ◯ | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 前後に空白・大文字を含み、正規化の後に 254 文字 | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 255 文字 | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 前後の空白と大文字を含む形のよいアドレス | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ 先頭に CR | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.6 | └ 末尾に LF | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-1.7 | └ 途中に CRLF | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-1.8 | └ null・空文字・空白だけ | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-1.9 | └ @ の無い文字列・途中に空白 | | | | | | | | | ◯ | | | | | | | | | | ◯ |
| IN | IN-1.10 | └ 形のよいアドレス | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | |
| IN | IN-1.11 | └ 任意の文字列の任意の位置に CR または LF | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-1.12 | └ 正規化済みの値で値の型を作る | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-1.13 | └ 大文字を含む値で値の型を作る | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-1.14 | └ @ の無い値で値の型を作る | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2 | **[言語]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ ja | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | | | | | | | | | | | |
| IN | IN-2.2 | └ en（toLanguage） | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 大文字の JA | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.4 | └ 前に空白の付いた ja | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ 対応しない言語 | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.6 | └ 後ろに空白の付いた ja | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.7 | └ 空文字 | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2.8 | └ 大文字の EN（toLanguage） | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[validate の結果]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 誤りなし | ◯ | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ email: TOO_LONG | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ email: INVALID_CHARACTER（正規化の前に判定） | | | | | ◯ | ◯ | ◯ | | | | | | | ◯ | | | | | |
| OU | OU-1.4 | └ email: REQUIRED（checkEmail） | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.5 | └ email: INVALID_VALUE | | | | | | | | | ◯ | | | | | | | | | | ◯ |
| OU | OU-1.6 | └ language: INVALID_VALUE だけ | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | |
| OU | OU-1.7 | └ email・language の順に両方の誤りを集める（language は REQUIRED） | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-2 | **[変換]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ toEmail は前後の空白を除き小文字にする | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ toLanguage("en") は EN | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ toEmail は IllegalArgumentException で、例外の文に値が出ない | | | | | ◯ | ◯ | ◯ | | | | | | | | | | | | |
| OU | OU-2.4 | └ toLanguage は IllegalArgumentException | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-3 | **[InvitationEmail]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 値をそのまま持つ（`value()` が正規化済みの値） | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-3.2 | └ IllegalArgumentException | | | | | | | | | | | | | | | | ◯ | ◯ | | |

#### 2. 列とテストの対応表
- C01: `InvitationRequestValidationTest#lengthBoundary`（254 文字） [Unit]
- C02: `InvitationRequestValidationTest#lengthBoundary`（空白・大文字付きの 254 文字） [Unit]
- C03: `InvitationRequestValidationTest#lengthBoundary`（255 文字） [Unit]
- C04: `InvitationRequestValidationTest#normalizes` [Unit]
- C05: `InvitationRequestValidationTest#lineBreaks`（先頭に CR） [Unit]
- C06: `InvitationRequestValidationTest#lineBreaks`（末尾に LF） [Unit]
- C07: `InvitationRequestValidationTest#lineBreaks`（途中に CRLF） [Unit]
- C08: `InvitationRequestValidationTest#requiredAndFormat`（null・空・空白の3つ。どれも REQUIRED のため1列） [Unit]
- C09: `InvitationRequestValidationTest#requiredAndFormat`（形の誤りの2つ） [Unit]
- C10: `InvitationRequestValidationTest#languageExactMatch`（JA） [Unit]
- C11: `InvitationRequestValidationTest#languageExactMatch`（前に空白） [Unit]
- C12: `InvitationRequestValidationTest#languageExactMatch`（対応しない言語） [Unit]
- C13: `InvitationRequestValidationTest#languageExactMatch`（後ろに空白） [Unit]
- C14: `InvitationRequestValidationTest#lineBreakAlwaysRejected` [Prop]
- C15: `InvitationRequestValidationTest#emailValueType`（正規化済み） [Unit]（3巡目 伏せ字で、文字列の形に値が出ないことの表明を、値をそのまま持つことの表明に変えた。`@DisplayName` を「the invitation email value type accepts only normalized valid values」に変えた）
- C16: `InvitationRequestValidationTest#emailValueType`（大文字を含む） [Unit]
- C17: `InvitationRequestValidationTest#emailValueType`（@ の無い値） [Unit]
- C18: `InvitationRequestValidationTest#collectsBoth`（toLanguage("EN")） [Unit]
- C19: `InvitationRequestValidationTest#collectsBoth`（両方の誤り） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05〜C07 と C14（性質ベース）は「CR・LF を含めば INVALID_CHARACTER」が重なる。C05〜C07 は validate と toEmail の両方を見て、端（先頭・末尾）の場合を確実に通すため残す価値あり。性質ベースのテストは決まりで必要なため C14 は残す。
- 残した（まとめない）: C10〜C13 は同じ OU（language: INVALID_VALUE）で、入力の形だけが違う（大文字・前後の空白・別の言語）。`@ValueSource` の4件で、同じ層の同じ組の言い換えに近いが、前後の空白はそれぞれ別の扱いの抜けを捕まえるため、まとめる候補（小さい）にとどめる。 段4の理由: もとから引数の組の表（`@ValueSource` の4件）で、行を減らすと流れるケースの数が減る。
- 言語の確かめは API の層では `InvitationAdminApiIT` の入力の誤りの列（後述）でも見る。
- 直した（3巡目 伏せ字）: 本体の型ごとの toString の上書きを外したため、C15 の OU-3.1 を「toString に値が出ない」から「値をそのまま持つ（`value()` が正規化済みの値）」に変えた（テストの表明が変わった）。

### InvitationValidity（有効の判定と拒否の理由）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** | | | | | | | | | |
| IN | IN-1.1 | └ PENDING | ◯ | ◯ | | | | | | | |
| IN | IN-1.2 | └ COMPLETED | | | ◯ | | | ◯ | | | |
| IN | IN-1.3 | └ CANCELLED | | | | ◯ | | | ◯ | | |
| IN | IN-1.4 | └ REPLACED | | | | | ◯ | | | ◯ | |
| IN | IN-1.5 | └ 任意の状態 | | | | | | | | | ◯ |
| IN | IN-2 | **[今の時刻と期限]** | | | | | | | | | |
| IN | IN-2.1 | └ 期限の 1 ナノ秒前 | ◯ | | | | | | | | |
| IN | IN-2.2 | └ 期限ちょうど・期限の 1 ナノ秒後 | | ◯ | | | | | | | |
| IN | IN-2.3 | └ 期限の 1 時間前 | | | ◯ | ◯ | ◯ | | | | |
| IN | IN-2.4 | └ 期限の 10 秒前と 10 秒後 | | | | | | ◯ | ◯ | ◯ | |
| IN | IN-2.5 | └ 期限の前後 100 秒以内の任意のミリ秒 | | | | | | | | | ◯ |
| OU | OU-1 | **[isValid]** | | | | | | | | | |
| OU | OU-1.1 | └ true | ◯ | | | | | | | | |
| OU | OU-1.2 | └ false | | ◯ | ◯ | ◯ | ◯ | | | | |
| OU | OU-1.3 | └ PENDING かつ期限の前のときに限り true | | | | | | | | | ◯ |
| OU | OU-2 | **[isExpired]** | | | | | | | | | |
| OU | OU-2.1 | └ true | | ◯ | | | | | | | |
| OU | OU-2.2 | └ false | ◯ | | ◯ | ◯ | ◯ | | | | |
| OU | OU-3 | **[rejectionOf]** | | | | | | | | | |
| OU | OU-3.1 | └ 空 | ◯ | | | | | | | | |
| OU | OU-3.2 | └ INVITATION_EXPIRED | | ◯ | | | | | | ◯ | |
| OU | OU-3.3 | └ INVITATION_ALREADY_USED | | | | | | ◯ | | | |
| OU | OU-3.4 | └ INVITATION_CANCELLED | | | | | | | ◯ | | |
| OU | OU-3.5 | └ 空になるのは有効のときに限る | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationValidityTest#validJustBefore` [Unit]
- C02: `InvitationValidityTest#invalidAtAndAfter`（2つの時刻をループで1列） [Unit]
- C03: `InvitationValidityTest#endedIsNeverValid`（COMPLETED） [Unit]
- C04: `InvitationValidityTest#endedIsNeverValid`（CANCELLED） [Unit]
- C05: `InvitationValidityTest#endedIsNeverValid`（REPLACED） [Unit]
- C06: `InvitationValidityTest#rejectionTable`（COMPLETED） [Unit]
- C07: `InvitationValidityTest#rejectionTable`（CANCELLED） [Unit]
- C08: `InvitationValidityTest#rejectionTable`（REPLACED） [Unit]
- C09: `InvitationValidityTest#validEquivalence` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 と C09（性質ベース）は isValid の判定が重なる。C09 はミリ秒の刻みのため 1 ナノ秒の境界を通らず、C01・C02 は境界の裏付けとして残す価値あり。
- 拒否の理由ごとの API の応答は `RegistrationApiIT`（後述）で見る。

### BaseUrlRule（ベース URL の決まり）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定の値]** | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ http の localhost とポート | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ https のホストだけ | | ◯ | | | | | | | | | | | | | |
| IN | IN-1.3 | └ https のパスの末尾に / | | | ◯ | | | | | | | | | | | | |
| IN | IN-1.4 | └ 前後の空白と末尾の // | | | | ◯ | | | | | | | | | | | |
| IN | IN-1.5 | └ 大文字の HTTPS と末尾の / | | | | | ◯ | | | | | | | | | | |
| IN | IN-1.6 | └ null・空文字・空白だけ・タブだけ | | | | | | ◯ | | | | | | | | | |
| IN | IN-1.7 | └ ftp の URL | | | | | | | ◯ | | | | | | | | |
| IN | IN-1.8 | └ スキームの無い値 | | | | | | | | ◯ | | | | | | | |
| IN | IN-1.9 | └ 相対パス | | | | | | | | | ◯ | | | | | | |
| IN | IN-1.10 | └ ホストの無い http:// | | | | | | | | | | ◯ | | | | | |
| IN | IN-1.11 | └ / が1つだけの http: | | | | | | | | | | | ◯ | | | | |
| IN | IN-1.12 | └ 問い合わせ（?）を含む | | | | | | | | | | | | ◯ | | | |
| IN | IN-1.13 | └ 断片（#）を含む | | | | | | | | | | | | | ◯ | | |
| IN | IN-1.14 | └ 利用者の情報（user@）を含む | | | | | | | | | | | | | | ◯ | |
| IN | IN-1.15 | └ ホストに空白 | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[判定]** | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 使える（末尾の / を除き、前後の空白を除いた値） | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | |
| OU | OU-1.2 | └ 使えない・警告しない（invalid が false） | | | | | | ◯ | | | | | | | | | |
| OU | OU-1.3 | └ 使えない・警告する（invalid が true） | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `BaseUrlRuleTest#usable`（`@CsvSource` の5件） [Unit]
- C06: `BaseUrlRuleTest#missing`（null・空・空白・タブの4件。同じ IN 区分・同じ OU のため1列） [Unit]
- C07〜C15: `BaseUrlRuleTest#invalid`（`@ValueSource` の9件） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C01〜C05・C07〜C15 は形の違う入力ごとに1件で、同じ組は無い。
- 消した（3巡目 伏せ字）: C16（`BaseUrlRuleTest#toStringHidesValue`。判定の結果の文字列の形に値が出ない）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-1.16 と OU-2 を外した）。
- 設定の値から「使えない」理由が利用できるかの API（`GET` の使える設定）は `InvitationAdminApiIT`・`InvitationSettingsTest`（後述）で見る。

### RegistrationUrl（招待の URL）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[ベース URL とトークン]** | |
| IN | IN-1.3 | └ ベース URL かトークンが null | ◯ |
| OU | OU-1 | **[結果]** | |
| OU | OU-1.3 | └ NullPointerException | ◯ |

#### 2. 列とテストの対応表
- C03: `RegistrationUrlTest#requiresValues`（2つの null を1列） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。メールの本文に URL が入ることは `InvitationMailIT`（後述）で見る。
- 消した（3巡目 伏せ字）: C02（`RegistrationUrlTest#toStringHidesValue`。文字列の形に URL とトークンが出ない）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-1.2 と OU-1.2 を外した）。招待の URL がログに出ないことは、送信の失敗の表の C10 と `ApplicationSecretLeakIT.InvitationsAndMail#invitationFlow`（architecture.md）が受け持つ。
- 消した（3巡目 層の重なり）: C01（`RegistrationUrlTest#builds`）と、それだけが ◯ を持っていた行 IN-1.1・OU-1.1 は、`InvitationMailIT#bothLanguages`・`#hostHeaderIsIgnored` に含まれる。どちらもパス付きのベース URL で招待し、届いた本文のリンクがベース URL + `/register#token=` で始まることを確かめる。リンクから取り出したトークンで登録が通ることは、登録の完了の表の C08（`RegistrationApiIT#completes`）など、`ReceivedMails.lastToken` を使う登録の IT が確かめる。この2つの `InvitationMailIT` のメソッドは、今の PCL の表に列が無い（前からの抜け）。
- 残した（3巡目 層の重なり）: C03（`RegistrationUrlTest#requiresValues`）。調べの報告ではクラスごと消す区分だったが、ベース URL かトークンが null のときの NullPointerException は IT では起こせず、単体テストだけが確かめるため。

### RegistrationValidation（登録の完了の入力の検証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[表示名]** | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 正しい | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ |
| IN | IN-1.2 | └ null | | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 空白だけ | | | ◯ | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 254 コードポイント（サロゲートの文字） | | | | | | | | | | | | ◯ | | | | |
| IN | IN-1.5 | └ 255 コードポイント | | | | | | | | | | | | | ◯ | | | |
| IN | IN-1.6 | └ 制御文字（Cc）を含む | | | | | | | | | | | | | | ◯ | | |
| IN | IN-1.7 | └ 書式の文字（Cf）を含む | | | | | | | | | | | | | | | ◯ | |
| IN | IN-2 | **[パスワード]** | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 正しい（確認と同じ） | ◯ | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-2.2 | └ null | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 短すぎる（確認と違う） | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.4 | └ 11 コードポイント（1バイトの文字） | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.5 | └ 12 コードポイント（1バイトの文字） | | | | | ◯ | | | | | | | | | | | |
| IN | IN-2.6 | └ 72 コードポイント（1バイトの文字） | | | | | | ◯ | | | | | | | | | | |
| IN | IN-2.7 | └ 73 コードポイント（1バイトの文字） | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.8 | └ 11 コードポイント（4バイトの絵文字） | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.9 | └ 12 コードポイント（4バイトの絵文字） | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.10 | └ 確認が後ろに空白を足した値 | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.11 | └ 確認が空 | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.12 | └ 秘密に見立てた値で確認だけ違う | | | | | | | | | | | | | | | | ◯ |
| IN | IN-3 | **[言語・テーマ・文字の大きさ]** | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ すべて正しい | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ すべて null | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ すべて一覧に無い値 | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 誤りなし | ◯ | | | | ◯ | ◯ | | | ◯ | | | ◯ | | | | |
| OU | OU-1.2 | └ 契約の項目の順（表示名・パスワード・確認・言語・テーマ・文字の大きさ）で全項目の誤り | | ◯ | ◯ | | | | | | | | | | | | | |
| OU | OU-1.3 | └ 項目ごとに理由は1つ（REQUIRED・TOO_SHORT・MISMATCH・INVALID_VALUE×3） | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.4 | └ password: TOO_SHORT だけ | | | | ◯ | | | | ◯ | | | | | | | | |
| OU | OU-1.5 | └ password: TOO_LONG だけ | | | | | | | ◯ | | | | | | | | | |
| OU | OU-1.6 | └ passwordConfirmation: MISMATCH だけ | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1.7 | └ passwordConfirmation: REQUIRED だけ | | | | | | | | | | | ◯ | | | | | |
| OU | OU-1.8 | └ displayName: TOO_LONG だけ | | | | | | | | | | | | | ◯ | | | |
| OU | OU-1.9 | └ displayName: INVALID_CHARACTER だけ | | | | | | | | | | | | | | ◯ | ◯ | |
| OU | OU-1.10 | └ 誤りの文字列に入力の値が出ない | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationValidationTest#valid` [Unit]
- C02: `RegistrationValidationTest#collectsInOrder`（すべて null） [Unit]
- C03: `RegistrationValidationTest#collectsInOrder`（すべて誤った値） [Unit]
- C04〜C09: `RegistrationValidationTest#passwordBoundaries`（`@CsvSource` の6件） [Unit]
- C10: `RegistrationValidationTest#confirmation`（後ろに空白） [Unit]
- C11: `RegistrationValidationTest#confirmation`（空） [Unit]
- C12: `RegistrationValidationTest#displayName`（254） [Unit]
- C13: `RegistrationValidationTest#displayName`（255） [Unit]
- C14: `RegistrationValidationTest#displayName`（Cc） [Unit]
- C15: `RegistrationValidationTest#displayName`（Cf） [Unit]
- C16: `RegistrationValidationTest#noValues` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C05・C06・C09・C12 は OU が「誤りなし」で同じだが、IN の境界がそれぞれ違うため重複ではない。
- 残した（まとめない）: 表示名の境界（254・255・Cc・Cf）は利用者の機能（U2）の決まりの使い回しで、`docs/pcl/backend/user.md` の表示名の検証の表と重なる可能性がある。[要確認: user の表の表示名の境界の列と同じ組か。同じなら、ここは「U2 の規則を使っている」ことの確かめとして1件にまとめる候補] 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 入力の誤りの API の応答（400）は `RegistrationApiIT`（後述）で見る。

### InvitationDomainValues（使える設定・問題の種類・出来事・送信の結果・変換）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C08 | C09 | C10 | C11 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[InvitationAvailability]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ ベース URL・SMTP ともに設定あり | ◯ | | | | | | | | | | | | |
| IN | IN-1.2 | └ ベース URL なし・SMTP あり | | ◯ | | | | | | | | | | | |
| IN | IN-1.3 | └ ベース URL あり・SMTP なし | | | ◯ | | | | | | | | | | |
| IN | IN-1.4 | └ どちらもなし | | | | ◯ | | | | | | | | | |
| IN | IN-1.5 | └ 使えるのに理由あり／使えないのに理由なし（直接作る） | | | | | ◯ | | | | | | | | |
| IN | IN-2 | InvitationProblemTypes の一覧 | | | | | | ◯ | | | | | | | |
| IN | IN-3 | **[出来事]** | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 登録の失敗で、招待なしなのに ID あり | | | | | | | ◯ | | | | | | |
| IN | IN-3.4 | └ 登録の失敗で、期限切れ（招待あり）なのに ID なし | | | | | | | | ◯ | | | | | |
| IN | IN-3.5 | └ 登録の失敗で、登録済み（招待あり）で ID あり | | | | | | | | | ◯ | | | | |
| IN | IN-3.6 | └ 発行の出来事で時刻が null | | | | | | | | | | ◯ | | | |
| IN | IN-5 | **[変換（状態・送信の結果）]** | | | | | | | | | | | | | |
| IN | IN-5.1 | └ すべての値の往復 | | | | | | | | | | | ◯ | | |
| IN | IN-5.2 | └ null | | | | | | | | | | | | ◯ | |
| IN | IN-5.3 | └ 知らない列の値 | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[使える設定]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 使える・理由なし | ◯ | | | | | | | | | | | | |
| OU | OU-1.2 | └ BASE_URL_NOT_CONFIGURED だけ | | ◯ | | | | | | | | | | | |
| OU | OU-1.3 | └ SMTP_NOT_CONFIGURED だけ | | | ◯ | | | | | | | | | | |
| OU | OU-1.4 | └ BASE_URL・SMTP の順に2つ | | | | ◯ | | | | | | | | | |
| OU | OU-1.5 | └ IllegalArgumentException | | | | | ◯ | | | | | | | | |
| OU | OU-2 | **[問題の種類]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 5つの code と状態コード（409・409・503・404・404）がこの順 | | | | | | ◯ | | | | | | | |
| OU | OU-2.2 | └ 題名と説明の ja・en が空でない | | | | | | ◯ | | | | | | | |
| OU | OU-3 | **[出来事]** | | | | | | | | | | | | | |
| OU | OU-3.3 | └ IllegalArgumentException | | | | | | | ◯ | ◯ | | | | | |
| OU | OU-3.4 | └ 招待の ID を持つ | | | | | | | | | ◯ | | | | |
| OU | OU-3.5 | └ NullPointerException | | | | | | | | | | ◯ | | | |
| OU | OU-5 | **[変換]** | | | | | | | | | | | | | |
| OU | OU-5.1 | └ 元の値に戻る | | | | | | | | | | | ◯ | | |
| OU | OU-5.2 | └ null のまま | | | | | | | | | | | | ◯ | |
| OU | OU-5.3 | └ IllegalStateException | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `InvitationDomainValuesTest#availability`（4つの組） [Unit]
- C05: `InvitationDomainValuesTest#availability`（矛盾する直接の作成の2つ） [Unit]
- C06: `InvitationDomainValuesTest#problemTypes` [Unit]
- C08・C09: `InvitationDomainValuesTest#failedEventConsistency`（矛盾する2つ） [Unit]
- C10: `InvitationDomainValuesTest#failedEventConsistency`（登録済み） [Unit]
- C11: `InvitationDomainValuesTest#failedEventConsistency`（時刻が null） [Unit]
- C13〜C15: `InvitationDomainValuesTest#converters`（往復・null・知らない値） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 の code と状態コードの固定は、機能ごとの問題の種類の一覧（`InvitationProblemTypeCatalog`）を全体で集める共通のテスト（`docs/pcl/backend/common.md`）と重なる可能性がある。[要確認: 共通の一覧のテストが招待の5つの code と状態コードを個別に見ているか]
- C01〜C04 の使える設定の組は、`InvitationSettingsTest` と `InvitationAdminApiIT` の設定の API（後述）で再び見る。
- 消した（3巡目 層の重なり）: C07（`InvitationDomainValuesTest#events`）と、それだけが ◯ を持っていた行 IN-3.1・IN-3.2・OU-3.1・OU-3.2 は、監査の表の C01（`InvitationAuditIT#adminEvents`。発行・送り直し・取り消しの監査の行が、操作した人・送り元の IP・UA・トレースを持ち、入力のメールアドレスを持たない）と C02（`InvitationAuditIT#registrationEvents`。完了の行が登録した利用者を持ち、見つからない招待の失敗の行は対象の招待を持たない）に含まれる。出来事の文字列の形にメールアドレスとトークンが出ないことは、出来事がそれらの項目を持たないことの確かめで、監査の行の入力のメールアドレスが空であることを C01・C02 が、ログに秘密が出ないことを `ApplicationSecretLeakIT.InvitationsAndMail#invitationFlow`（architecture.md）が見る。
- 消した（3巡目 層の重なり）: C12（`InvitationDomainValuesTest#sendResult`）と、それだけが ◯ を持っていた行 IN-4・OU-4.1・OU-4.2 は、`InvitationAdminApiIT#createsAndLists`（送れた招待は SENT。招待の発行の表（入力）の C19・一覧の表の C13）、`InvitationSendFailureIT#rejectedRecipient`（送れなかった招待と送り直しは FAILED で、DB の送信の結果も FAILED。送信の失敗の表の C08）、`InvitationAdminApiIT#listFlags`・`InvitationSendResultIT#pendingIsShownAsFailed`（PENDING を FAILED と見せる。一覧の表の C14・C04）に含まれる。
- 残した（3巡目 層の重なり）: C06（`InvitationDomainValuesTest#problemTypes`）。5つの code と状態コードは招待と登録の API の IT が応答で見るが、5つの種類の題名と説明の ja・en が空でないことは IT で見ない（`ProblemTypeCatalogsTest` の機能ごとの表に招待の行が無い）ため。

## service（設定・送信の入口・定期の削除・部品）

### InvitationSettings（招待の設定の起動時の確かめ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[有効期限の設定]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 1・24・48 時間 | ◯ | | | | | | | | | | | | |
| IN | IN-1.2 | └ 0 秒 | | ◯ | | | | | | | | | | | |
| IN | IN-1.3 | └ 負（-1 時間） | | | ◯ | | | | | | | | | | |
| IN | IN-1.4 | └ 時間の整数倍でない（90 分・30 分） | | | | ◯ | | | | | | | | | |
| IN | IN-1.5 | └ 24 時間（正しい） | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[保存期間の設定]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 90 日（正しい） | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 0 秒 | | | | | ◯ | | | | | | | | |
| IN | IN-2.3 | └ 負（-1 日） | | | | | | ◯ | | | | | | | |
| IN | IN-2.4 | └ 日の整数倍でない（36 時間・1 時間） | | | | | | | ◯ | | | | | | |
| IN | IN-3 | **[ベース URL と SMTP]** | | | | | | | | | | | | | |
| IN | IN-3.1 | └ ベース URL（末尾に /）と SMTP あり | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | |
| IN | IN-3.2 | └ ベース URL なし（null）・SMTP あり | | | | | | | | | ◯ | | | | ◯ |
| IN | IN-3.3 | └ ベース URL あり・SMTP なし | | | | | | | | | | ◯ | | | |
| IN | IN-3.4 | └ ベース URL が空・SMTP なし | | | | | | | | | | | ◯ | | |
| IN | IN-3.5 | └ 形の誤ったベース URL（ftp）・SMTP あり | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[値]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 有効期限の時間数は10進の文字列（1・24・48）、validity・retention はその値 | ◯ | | | | | | | | | | | | |
| OU | OU-2 | **[起動の停止]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ IllegalStateException で項目名 validity を含み、値を含まない | | ◯ | ◯ | ◯ | | | | | | | | | |
| OU | OU-2.2 | └ IllegalStateException で項目名 retention を含む | | | | | ◯ | ◯ | ◯ | | | | | | |
| OU | OU-3 | **[使える設定]** | | | | | | | | | | | | | |
| OU | OU-3.1 | └ enabled が true | | | | | | | | ◯ | | | | | |
| OU | OU-3.2 | └ URL はベース URL（末尾の / を除く）+ `/register#token=` + トークン | | | | | | | | ◯ | | | | | |
| OU | OU-3.3 | └ 理由は BASE_URL_NOT_CONFIGURED だけ | | | | | | | | | ◯ | | | | |
| OU | OU-3.4 | └ 理由は SMTP_NOT_CONFIGURED だけ | | | | | | | | | | ◯ | | | |
| OU | OU-3.5 | └ 理由は BASE_URL・SMTP の2つ | | | | | | | | | | | ◯ | | |
| OU | OU-3.6 | └ URL を作ろうとすると IllegalStateException | | | | | | | | | | | ◯ | | |
| OU | OU-4 | **[ログ]** | | | | | | | | | | | | | |
| OU | OU-4.1 | └ WARN が1件で、キーと値は項目名だけ、文に値が出ない | | | | | | | | | | | | ◯ | |
| OU | OU-4.2 | └ INFO が1件で enabled=false と BASE_URL_NOT_CONFIGURED を含み、値が出ない | | | | | | | | | | | | ◯ | |
| OU | OU-4.3 | └ WARN が出ない | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationSettingsTest#validityHours`（3つの時間を1列） [Unit]
- C02: `InvitationSettingsTest#invalidValidity`（PT0S） [Unit]
- C03: `InvitationSettingsTest#invalidValidity`（PT-1H） [Unit]
- C04: `InvitationSettingsTest#invalidValidity`（PT90M・PT30M。同じ区分のため1列） [Unit]
- C05: `InvitationSettingsTest#invalidRetention`（PT0S） [Unit]
- C06: `InvitationSettingsTest#invalidRetention`（-P1D） [Unit]
- C07: `InvitationSettingsTest#invalidRetention`（PT36H・PT1H。同じ区分のため1列） [Unit]
- C08: `InvitationSettingsTest#enabled` [Unit]
- C09: `InvitationSettingsTest#reasons`（ベース URL なし） [Unit]
- C10: `InvitationSettingsTest#reasons`（SMTP なし） [Unit]
- C11: `InvitationSettingsTest#reasons`（どちらもなし） [Unit]
- C12: `InvitationSettingsTest#logs` [Unit]
- C13: `InvitationSettingsTest#missingGivesNoWarn` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C09〜C11 と `InvitationDomainValuesTest#availability`（domain の表の C02〜C04）は、理由の一覧の順と中身が同じ。こちらは設定の値から使える設定を作る経路を通すため層の意味は違うが、理由の並びの確かめは domain の側にまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C09〜C11 と `InvitationAdminApiIT#notConfigured`（招待の発行の表）は、同じ組で理由の一覧を見る。API の側は 503 と一覧の `invitationEnabled` を Spring の設定の読み込みから確かめるため、価値あり。2巡目 段1で、API の側の SMTP なし（ベース URL あり）の組（招待の発行の表の C10）を消し、その組の理由の一覧はこの表の C10 だけが確かめる。

### InvitationMailDispatcher と招待メールの送信の失敗

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C08 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送信の部品の結果]** | | | | | | |
| IN | IN-1.1 | └ 送れた | ◯ | | | | | |
| IN | IN-1.2 | └ 時間切れ（差し替え） | | ◯ | | | | |
| IN | IN-1.3 | └ 想定外の例外 | | | | ◯ | | |
| IN | IN-1.4 | └ 受け手が接続を拒む（閉じた番号） | | | | | | ◯ |
| IN | IN-1.6 | └ 受け手が宛先を拒む | | | | | ◯ | |
| IN | IN-2 | **[呼び方]** | | | | | | |
| IN | IN-2.1 | └ 送信の入口を直接呼ぶ（トランザクションの外） | ◯ | ◯ | | ◯ | | |
| IN | IN-2.2 | └ トランザクションの中で呼ぶ | | | ◯ | | | |
| IN | IN-2.3 | └ API で招待し、続けて送り直す | | | | | ◯ | |
| IN | IN-2.4 | └ API で招待する（TRACE を有効） | | | | | | ◯ |
| OU | OU-1 | **[送信の依頼]** | | | | | | |
| OU | OU-1.2 | └ 送信しない（IllegalStateException） | | | ◯ | | | |
| OU | OU-2 | **[結果]** | | | | | | |
| OU | OU-2.2 | └ 失敗の種類（TIMEOUT）を返す | | ◯ | | | | |
| OU | OU-2.3 | └ 想定外の例外をそのまま投げる | | | | ◯ | | |
| OU | OU-2.4 | └ 招待は 201・送り直しは 200 で sendResult が FAILED、DB の送信の結果も FAILED | | | | | ◯ | |
| OU | OU-2.5 | └ 招待は 201 で sendResult が FAILED | | | | | | ◯ |
| OU | OU-2.6 | └ 受け手への接続は送信ごとに1回（合わせて2回） | | | | | ◯ | |
| OU | OU-2.7 | └ 受け手にメールが届かない | | | | | ◯ | |
| OU | OU-3 | **[監査]** | | | | | | |
| OU | OU-3.1 | └ 送信の失敗でも INVITATION_ISSUED・INVITATION_RESENT が SUCCESS で残る | | | | | ◯ | |
| OU | OU-4 | **[ログ]** | | | | | | |
| OU | OU-4.1 | └ 送れたときはログなし | ◯ | | | | | |
| OU | OU-4.2 | └ INFO が送信ごとに1件で、キーは招待の ID・操作（INVITE・RESEND）・失敗の種類だけ | | ◯ | | | ◯ | |
| OU | OU-4.3 | └ 招待の機能のロガーに WARN が無い | | ◯ | | | ◯ | |
| OU | OU-4.4 | └ ログに宛先が出ない（トークンも出ない） | | ◯ | | | ◯ | ◯ |
| OU | OU-4.5 | └ ログに SMTP の応答の形（5xx と空白・ハイフン）が出ない | | | | | ◯ | |
| OU | OU-4.6 | └ ログに URL（`/register#token=`）が出ず、送信の入口の追跡（ENTER）が出る | | | | | | ◯ |
| OU | OU-5 | **[応答]** | | | | | | |
| OU | OU-5.1 | └ 応答に失敗の種類と failureKind の項目が出ない | | | | | ◯ | ◯ |

#### 2. 列とテストの対応表
- C02: `InvitationMailDispatcherTest#successNoLog` [Unit]
- C03: `InvitationMailDispatcherTest#failureLog` [Unit]
- C04: `InvitationMailDispatcherTest#insideTransaction` [Unit]
- C05: `InvitationMailDispatcherTest#unexpectedPassesThrough` [Unit]
- C08: `InvitationSendFailureIT#rejectedRecipient`（招待→送り直しの一連の流れを1列） [IT]
- C10: `InvitationSendFailureIT#refusedConnectionWithTrace` [IT]（3巡目 伏せ字で足した。もとの C09 `InvitationSecretLeakIT.Flow#sendFailureLeaksNothing` を移した。`@DisplayName` はもとと同じ）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段1）: C06（`InvitationSendFailureIT#connectionRefused`）・C07（`#silentReceiver`）は C08 に含まれる。招待の側は失敗の種類によらず同じ1つの分岐を通る（`InvitationService` は送れたかどうかだけで送信の結果を FAILED にし、`InvitationMailDispatcher` は送れなかったときに失敗の種類をそのまま INFO の項目に載せる）。C08 が同じ確かめ（201・200 と FAILED・DB の FAILED・監査・INFO が送信ごとに1件・WARN なし・宛先なし・接続が送信ごとに1回・応答に失敗の種類なし）を行う。失敗の種類の分類（接続を拒む・応答しない）はメールの結合テスト（`MailSecretLeakIT`）が、応答しない受け手で招待が FAILED になることは `InvitationSendConnectionIT`（招待の発行の表）が、閉じた番号での招待の FAILED は C09 が確かめる。
- 残した（まとめない）: C03（Unit）と C08（IT）は「失敗で INFO が1件・キーは3つ・WARN なし・宛先なし」が重なる。IT は実際の SMTP の拒否を通し、JSON のログの出力までを見るため価値あり。C03 は IT にまとめる候補（小さい）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- （2巡目 段1で C06 を消す前の記録）残した（まとめない）: C06 と C09 は、閉じた番号への送信の失敗で「201・FAILED・宛先がログに無い・応答に失敗の種類が無い」が重なる。C09 は機能の `SecretLeakIT` で TRACE の追跡の中を見るため、決まりで必要。まとめる候補（C06 の宛先の確かめを C09 に寄せる）にとどめる。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 C09 は機能の SecretLeakIT で決まりで要る（段4で `InvitationSecretLeakIT.Flow#sendFailureLeaksNothing` にまとめた）。
- 送信の最中に DB の接続を持たないことは、下の「招待の発行」の表の `InvitationSendConnectionIT` の列で見る。
- 移した（3巡目 伏せ字）: C09（`InvitationSecretLeakIT.Flow#sendFailureLeaksNothing`）は `InvitationSendFailureIT#refusedConnectionWithTrace`（C10）へ移した。`InvitationSecretLeakIT` を消したため。もとと同じく、`cherry.mastersmith` を TRACE にした設定で閉じた番号の受け手を相手にアプリを起こし、確かめ（201 で FAILED、`ENTER InvitationMailDispatcher#dispatch` が出る、ログに宛先と招待の URL が無い、応答に失敗の種類と `register#token` が無い）は変えていない。止める前に水準を戻すことを足した（同じ JVM の後のテストへ TRACE を残さないため）。上の「消した（2巡目 段1）」と「（2巡目 段1で C06 を消す前の記録）」の C09 は、今は C10。失敗の種類の分類は `MailSendFailureIT`（mail.md。もとの `MailSecretLeakIT` の確かめを3巡目 伏せ字で移した）が確かめる。
- 重複候補（3巡目 伏せ字）: C08 と C10 は同じクラスで、どちらも送信の失敗で宛先がログに出ず応答に失敗の種類が無いことを見る（OU-4.4・OU-5.1）。失敗の作り方（宛先の拒否か、閉じた番号か）と、C10 だけが TRACE の追跡と URL を見るため、重複ではない。
- 消した（3巡目 層の重なり）: C01（`InvitationMailDispatcherTest#request`）と、それだけが ◯ を持っていた行 OU-1.1・OU-2.1 は、`InvitationMailIT#bothLanguages`（ja・en の招待が招待のアドレスに届き、言語ごとの件名・`lang`・本文と、ベース URL からのリンクを持つ）と `InvitationMailIT#validity48Hours`（有効期限 48 時間の設定で、招待と送り直しの本文が 48 を示し 24 を示さない）に含まれる。この2つの `InvitationMailIT` のメソッドは、今の PCL の表に列が無い（前からの抜け）。
- 残した（3巡目 層の重なり）: C02（`InvitationMailDispatcherTest#successNoLog`）。送れたときに送信の入口がログを出さないこと（OU-4.1）を確かめる IT が無いため。
- 残した（3巡目 層の重なり）: C03（`InvitationMailDispatcherTest#failureLog`）。C08 は INFO の3つの項目の値・WARN なし・宛先なしを見るが、INFO の項目がこの3つだけであること（ほかのキーが無いこと）は C03 だけが見るため。

### 送信の結果の記録（recordSendResult と送り直しの追い越し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[記録する行]** | | | | | | |
| IN | IN-1.1 | └ 送ったトークンのハッシュと違う（もう送り直された） | ◯ | | | | ◯ | |
| IN | IN-1.2 | └ 送ったハッシュと同じで、送信の結果がまだ PENDING | | ◯ | | | | |
| IN | IN-1.3 | └ 送ったハッシュと同じで、送信の結果が記録済み | | | ◯ | | | |
| IN | IN-1.4 | └ 無い招待の ID | | | | ◯ | | |
| IN | IN-1.5 | └ 記録の前に止まった行（送信の結果が PENDING のまま） | | | | | | ◯ |
| IN | IN-2 | **[経路]** | | | | | | |
| IN | IN-2.1 | └ DB アクセスを直接呼ぶ | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-2.2 | └ 送り直しの送信の最中に、別のスレッドの送り直しが確定する | | | | | ◯ | |
| IN | IN-2.3 | └ 業務処理の一覧で読む | | | | | | ◯ |
| OU | OU-1 | **[更新の件数]** | | | | | | |
| OU | OU-1.1 | └ 0 件 | ◯ | | ◯ | ◯ | | |
| OU | OU-1.2 | └ 1 件 | | ◯ | | | | |
| OU | OU-2 | **[DB の値]** | | | | | | |
| OU | OU-2.1 | └ 送信の結果は最初の記録の値のまま | | ◯ | ◯ | | | |
| OU | OU-2.2 | └ 新しい送り直しの結果（SENT）が古い結果（FAILED）で上書きされない | | | | | ◯ | |
| OU | OU-2.3 | └ DB の値は PENDING のまま | | | | | | ◯ |
| OU | OU-3 | **[業務処理の結果]** | | | | | | |
| OU | OU-3.1 | └ 外側の送り直しは FAILED、内側の送り直しは SENT | | | | | ◯ | |
| OU | OU-3.2 | └ 一覧の送信の結果は FAILED | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `InvitationRepositoryIT#conditionalSendResult`（4つの呼び方。前の呼び出しの結果を引き継ぐが、条件ごとに列を分けた） [IT]
- C05: `InvitationSendResultIT#olderResultDoesNotOverwrite` [IT]
- C06: `InvitationSendResultIT#pendingIsShownAsFailed` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C05 は「送り直された後の古い記録は書かない」が重なる。C01 は問い合わせの条件、C05 は送信の最中の追い越しを実際に起こして業務処理の全体で見るため、層の意味が違う（価値あり）。
- 重複候補: C06 と `InvitationServiceTest#listRows`・`InvitationAdminApiIT#listFlags`（一覧の表）は「PENDING を FAILED と見せる」が重なる（後述）。

### InvitationCleanupJob（招待の定期の削除）と削除の問い合わせ

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[削除の経路]** | | | | | | | | | |
| IN | IN-1.1 | └ 定期の削除（DB アクセスは差し替え） | ◯ | ◯ | | | | | | | |
| IN | IN-1.2 | └ 定期の削除（実際の DB） | | | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-1.3 | └ 削除の問い合わせを直接呼ぶ | | | | | | | | ◯ | ◯ |
| IN | IN-2 | **[削除の件数の返り]** | | | | | | | | | |
| IN | IN-2.1 | └ 上限（1000）ちょうどが続き、上限未満で終わる | ◯ | | | | | | | | |
| IN | IN-2.3 | └ 削除が例外 | | ◯ | | | | | | | |
| IN | IN-3 | **[行（境目は今から保存期間を引いた時点）]** | | | | | | | | | |
| IN | IN-3.1 | └ 終わった行（COMPLETED・CANCELLED・REPLACED）で、終わった時刻が境目ちょうど・境目より前 | | | ◯ | | | | ◯ | ◯ | |
| IN | IN-3.2 | └ 終わった行で、終わった時刻が境目の 1 マイクロ秒後 | | | ◯ | | | | | ◯ | |
| IN | IN-3.3 | └ 招待中で、期限が境目ちょうど | | | | ◯ | | | | | ◯ |
| IN | IN-3.4 | └ 招待中で、期限が境目の 1 マイクロ秒後 | | | | ◯ | | | | | ◯ |
| IN | IN-3.5 | └ 招待中で、期限が今より後（有効） | | | | ◯ | | | | | |
| IN | IN-3.6 | └ 境目より前の終わった行が 1001 行（上限を超える） | | | | | ◯ | | | | |
| IN | IN-3.7 | └ 期限が境目より前だったが送り直しで期限が後になった招待中の行 | | | | | | ◯ | | | ◯ |
| IN | IN-3.8 | └ 終わった行を指す監査の行がある | | | | | | | ◯ | | |
| IN | IN-3.9 | └ 招待中の行（終わった行の削除の側） | | | | | | | | ◯ | |
| IN | IN-3.10 | └ 終わった時刻が境目より後の取り消し済みの行（期限切れの招待中の削除の側） | | | | | | | | | ◯ |
| IN | IN-4 | **[1回の削除の上限]** | | | | | | | | | |
| IN | IN-4.1 | └ 1・10 | | | | | | | | ◯ | ◯ |
| OU | OU-1 | **[呼び出し]** | | | | | | | | | |
| OU | OU-1.2 | └ 上限ちょうどの間は繰り返し、上限未満で止まる（呼び出しの回数） | ◯ | | | | | | | | |
| OU | OU-2 | **[戻り値]** | | | | | | | | | |
| OU | OU-2.1 | └ 消した件数の合計 | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| OU | OU-2.2 | └ -1 を返し、例外を投げない | | ◯ | | | | | | | |
| OU | OU-2.3 | └ 上限までの件数を返し、残りは次の呼び出しで消える | | | | | | | | ◯ | |
| OU | OU-3 | **[行]** | | | | | | | | | |
| OU | OU-3.1 | └ 境目ちょうど・より前の行は消え、境目より後の行は残る | | | ◯ | ◯ | | | | ◯ | ◯ |
| OU | OU-3.2 | └ 有効な招待中の行は残る | | | | ◯ | | | | ◯ | |
| OU | OU-3.3 | └ すべて消え、表が空になる | | | | | ◯ | | | | |
| OU | OU-3.4 | └ 送り直した行は残る | | | | | | ◯ | | | ◯ |
| OU | OU-3.5 | └ 監査の行は残る | | | | | | | ◯ | | |
| OU | OU-3.6 | └ 消えた招待の ID の取り消しは NotFound | | | | | | | ◯ | | |
| OU | OU-4 | **[ログ]** | | | | | | | | | |
| OU | OU-4.1 | └ INFO が1件で、合計・終わった行・期限切れの招待中の件数 | ◯ | | | | | | | | |
| OU | OU-4.2 | └ ERROR が1件でスタックトレース付き | | ◯ | | | | | | | |

#### 2. 列とテストの対応表
- C02: `InvitationCleanupJobTest#repeatsFullBatches` [Unit]
- C04: `InvitationCleanupJobTest#failure` [Unit]
- C05: `InvitationCleanupIT#endedBoundary` [IT]
- C06: `InvitationCleanupIT#expiredPendingBoundary` [IT]
- C07: `InvitationCleanupIT#moreThanOneBatch` [IT]
- C08: `InvitationCleanupIT#resentRowIsKept` [IT]
- C09: `InvitationCleanupIT#auditIsKept` [IT]
- C10: `InvitationRepositoryIT#deleteEnded` [IT]
- C11: `InvitationRepositoryIT#deleteExpiredPending` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C05（定期の削除）と C10（問い合わせ）は、終わった行の境目（ちょうど・前は消え、1 マイクロ秒後は残る）が同じ組。C05 は保存期間の設定と時計から境目を作る経路まで見るが、境目の比較そのものは C10 と同じ。同じ IT の層のため、境目の確かめは片方にまとめる候補（C10 を残し、C05 は件数だけにする、など）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C06 と C11 は、期限切れの招待中の境目が同じ組（同上）。
- 重複候補: C08 と C11 の「送り直した行は残る」も同じ組（同上）。
- 重複候補: C02・C03（Unit）と C07（IT）は「上限を超える行を繰り返して消す」が重なる。C07 は実際の DB で複数のトランザクションに分けて消すことを見るため価値あり。
- 消した招待を参照する登録のリンクの拒否は、登録の完了の表（`RegistrationApiIT#rejectionsAreIdentical` の消えた招待）で見る。
- 消した（3巡目 層の重なり）: C01（`InvitationCleanupJobTest#cutoff`）と、それだけが ◯ を持っていた行 OU-1.1 は、C05（`InvitationCleanupIT#endedBoundary`）と C06（`#expiredPendingBoundary`）に含まれる。どちらも保存期間（90 日）と時計から作った境目で、終わった行と期限切れの招待中の行のそれぞれの削除を確かめる。1回の削除の上限（1000）は本体の定数で、上限を超える 1001 行がすべて消えることは C07（`#moreThanOneBatch`）が確かめる。
- 消した（3巡目 層の重なり）: C03（`InvitationCleanupJobTest#stopsBelowLimit`）と、それだけが ◯ を持っていた行 IN-2.2 は、C05・C06（1回目から上限未満の削除で止まり、消した件数を返す）に含まれる。
- 残した（3巡目 層の重なり）: C02（`InvitationCleanupJobTest#repeatsFullBatches`）。合計・終わった行・期限切れの招待中の件数を持つ INFO（OU-4.1）を確かめる IT が無いため。

### 部品（トークンの発行・問題の種類の一覧・操作の名前）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[対象]** | | |
| IN | IN-1.2 | └ InvitationProblemTypeCatalog | ◯ | |
| IN | IN-1.3 | └ InvitationOperation の値 | | ◯ |
| OU | OU-1 | **[結果]** | | |
| OU | OU-1.2 | └ 一覧は InvitationProblemTypes.all() と同じ5つ | ◯ | |
| OU | OU-1.3 | └ INVITE・RESEND の順 | | ◯ |

#### 2. 列とテストの対応表
- C02: `InvitationServiceSupportTest#catalog` [Unit]
- C03: `InvitationServiceSupportTest#operations` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と `InvitationTokenTest#generated`・`#distinctAndStable`（domain の表の C01・C02）は「生成したトークンは読める・2回の値が違う」が重なる。発行の部品は生成を呼ぶだけのため、C01 は domain の側にまとめる候補（同じ Unit の層）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C02 の「5つ」と `InvitationDomainValuesTest#problemTypes`（domain の表の C06）は、5つの問題の種類の一覧が重なる。C02 は一覧の部品が同じ集まりを返すことだけを見るため、まとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した（3巡目 層の重なり）: C01（`InvitationServiceSupportTest#issuer`）と、それだけが ◯ を持っていた行 IN-1.1・OU-1.1 は、domain の表の `InvitationTokenTest#generated`・`#distinctAndStable`・`#generatedIsAlwaysParsed`（生成したトークンは読める形で、2回の値が違う）に含まれる。発行の部品は生成を呼ぶだけで、送り直しで新しいトークンになることは登録の完了の表の C16（`RegistrationApiIT#rejectionsAreIdentical` の送り直しの前のトークン）が確かめる。
- 残した（3巡目 層の重なり）: C02（`InvitationServiceSupportTest#catalog`）。調べの報告ではクラスごと消す区分だったが、挙がった側の `ProblemTypeCatalogsTest` は機能ごとの表に招待の行を持たず（全体の登録簿に一緒に集めるだけ）、一覧が `InvitationProblemTypes.all()` と同じ5つであることを確かめないため。
- 残した（3巡目 層の重なり）: C03（`InvitationServiceSupportTest#operations`）。挙がった側（`InvitationTokenTest`・`ProblemTypeCatalogsTest`）が操作の名前を確かめないため。送信の失敗の INFO の `operation` が INVITE・RESEND の順に出ることは `InvitationSendFailureIT#rejectedRecipient`（送信の失敗の表の C08）が見るが、挙がった側でも同じ表の列でもないため、決まりのとおり残した。

## 招待の管理（InvitationService・`/api/admin/invitations`）

### 招待の発行（InvitationService.invite・`POST /api/admin/invitations`）：入力・設定・登録済み・招待中

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C11 | C12 | C13 | C14 | C15 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理を直接呼ぶ（DB・送信は差し替え） | ◯ | | | | | | | ◯ | | | | ◯ | | | | | |
| IN | IN-1.2 | └ API（管理者のアクセストークン） | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[メールアドレス]** | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 形の誤り（@ なし） | ◯ | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.2 | └ 254 文字 | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 255 文字 | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ CRLF と Bcc のヘッダーを含む | | | | ◯ | | | ◯ | | | | | | | | | | |
| IN | IN-2.5 | └ 空 | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-2.6 | └ 形のよいアドレス | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | ◯ | ◯ | ◯ |
| IN | IN-2.7 | └ 利用者として登録済み（前後の空白・大文字で送る） | | | | | | | | | | | | ◯ | ◯ | | | | |
| IN | IN-2.8 | └ 利用停止中の利用者のアドレス | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-3 | **[言語]** | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 大文字の JA | ◯ | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.2 | └ ja・en | | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.3 | └ 空 | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-4 | **[設定]** | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ ベース URL・SMTP ともになし | ◯ | | | | | | | ◯ | | ◯ | | | | | | | |
| IN | IN-4.2 | └ ベース URL なし（SMTP あり） | | | | | | | | | ◯ | | ◯ | | | | | | |
| IN | IN-4.4 | └ どちらもあり | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.5 | └ Host ヘッダーを別のホストに変える | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-5 | **[同じアドレスの招待中]** | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ 有効な招待中がある（一覧の 21 件目の位置） | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-5.2 | └ 有効な招待中がある（Accept-Language が ja・en） | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-5.3 | └ 無い | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[業務処理の結果]** | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ Invalid（email・language の INVALID_VALUE） | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ NotConfigured（BASE_URL・SMTP の2つ） | | | | | | | | ◯ | | | | | | | | | |
| OU | OU-1.3 | └ EmailRegistered | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-2 | **[応答]** | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 201 | | ◯ | | | | | | | | | | | | | | | ◯ |
| OU | OU-2.2 | └ 400 VALIDATION_FAILED と email: TOO_LONG | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ 400 VALIDATION_FAILED と email: INVALID_CHARACTER | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-2.4 | └ 400 VALIDATION_FAILED と email・language の INVALID_VALUE | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.5 | └ 400 と email・language の REQUIRED | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.6 | └ 400 | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.7 | └ 応答の本文に入力の値が出ない | | | ◯ | ◯ | ◯ | | | | | | | | ◯ | ◯ | | | |
| OU | OU-2.8 | └ 503 INVITATION_NOT_CONFIGURED と理由 BASE_URL_NOT_CONFIGURED | | | | | | | | | ◯ | | ◯ | | | | | | |
| OU | OU-2.10 | └ 503 INVITATION_NOT_CONFIGURED と理由2つ | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-2.11 | └ 503 の生の応答に URL（`register#token`）が出ない | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-2.12 | └ 409 INVITATION_EMAIL_REGISTERED で invitationId を持たない | | | | | | | | | | | | | ◯ | ◯ | | | |
| OU | OU-2.13 | └ 応答の本文に利用停止の状態（SUSPENDED）が出ない | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-2.14 | └ 409 INVITATION_ALREADY_PENDING で invitationId と page（2） | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-2.15 | └ 問題の題名が Accept-Language（ja・en）に従い、detail も言語で違う | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-2.16 | └ 応答の項目は8つ（ID・アドレス・言語・招待した人・招待の時刻・期限・送信の結果・期限切れ）で値が正しい | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-2.17 | └ 応答にトークン・`register#token`・Hash が出ない | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-3 | **[副作用]** | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ DB・利用者・送信・出来事のどれも呼ばない | ◯ | | | | | | | ◯ | | | | | | | | | |
| OU | OU-3.2 | └ 招待中の検索を呼ばず、送信・出来事も呼ばない | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-3.4 | └ 行が増えず、メールが届かない | | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | |
| OU | OU-3.5 | └ 利用停止の状態は変わらない | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-3.6 | └ 招待中の行は2ページ目に1件で載る | | | | | | | | | | | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01: `InvitationServiceTest#invalidFirst` [Unit]
- C02: `InvitationAdminApiIT#inputErrors`（254 文字は 201） [IT]
- C03: `InvitationAdminApiIT#inputErrors`（255 文字） [IT]
- C04: `InvitationAdminApiIT#inputErrors`（CRLF） [IT]
- C05: `InvitationAdminApiIT#inputErrors`（形の誤りと JA） [IT]
- C06: `InvitationAdminApiIT#inputErrors`（空と空） [IT]
- C07: `InvitationMailIT#lineBreakRecipient` [IT]
- C08: `InvitationServiceTest#notConfigured`（invite の部分） [Unit]
- C09: `InvitationAdminApiIT#notConfigured`（ベース URL なし） [IT]
- C11: `InvitationAdminApiIT#notConfigured`（どちらもなし） [IT]
- C12: `InvitationAdminApiIT#notConfigured`（ベース URL なしの起動の中で、Host ヘッダーを変えた招待。補助 `changedHostIsStill503`） [IT]（2巡目 段1で `InvitationMailIT#noBaseUrlWithHost` から移した）
- C13: `InvitationServiceTest#registered` [Unit]
- C14: `InvitationAdminApiIT#conflicts`（登録済み） [IT]
- C15: `InvitationAdminApiIT#suspendedUserEmailIsRegistered` [IT]
- C17: `InvitationAdminApiIT#conflicts`（招待中） [IT]
- C18: `InvitationAdminApiIT#localizedTexts` [IT]
- C19: `InvitationAdminApiIT#createsAndLists`（招待の部分。一覧の部分は一覧の表） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04 と C07 は IN（CRLF と Bcc を含む宛先・API）と OU（400・行もメールも増えない）が同じ。C04 は fieldErrors と応答に値が出ないことまで見るため、C07 は C04 にまとめる候補（同じ IT の層で、C07 は C04 の一部）。メールのヘッダーへの差し込みを確かめる決まりのため、まとめる場合も C04 に「メールが届かない」の確かめを残す。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した（2巡目 段1）: C10（`InvitationAdminApiIT#notConfigured` の SMTP なし）は C08・C11 と「InvitationSettings」の表の C09〜C11 に含まれる。理由の組み合わせ（ベース URL があり SMTP が無い → SMTP_NOT_CONFIGURED だけ）は `InvitationAvailability` の判定だけで決まり、「InvitationSettings」の表（`InvitationSettingsTest`）が3通りとも確かめる。SMTP の設定が無い実際の起動（送信の部品の isConfigured が false）と、503・理由の一覧・一覧の `invitationEnabled` の応答の配線は C11 が同じ経路で確かめる。アプリの起動が1回減った。
- まとめた（2巡目 段1）: C12（もとの `InvitationMailIT#noBaseUrlWithHost`）は C09 と同じ設定（SMTP あり・ベース URL なし）でアプリを起動していたため、C09 の起動の中で Host ヘッダーを変えた招待を送るようにした（アプリの起動が1回減った）。列は残した。C09 と C12 は「ベース URL なしで 503・理由 BASE_URL_NOT_CONFIGURED・メールなし」が重なり、C12 は Host ヘッダーを変えても 503 になること（Host から URL を作らない決まり）を見る。
- 重複候補: C01・C05 は、形の誤りと大文字の JA の組で同じ OU（email・language の INVALID_VALUE）。C01 は Unit で「設定が無くても入力の誤りが先」と「何も呼ばない」を見る。C05 は API の応答の形を見る。層の意味が違うため価値あり。
- 重複候補: C08（Unit）と C11（IT）は「設定がどちらも無い→理由2つ」が同じ組。C11 は Spring の設定の読み込みと 503 の応答を見るため価値あり（2巡目 段1の後は、SMTP の設定が無い実際の起動を確かめる唯一の列）。
- 重複候補: C13（Unit）と C14（IT）は「登録済みのアドレスは拒否」が同じ組。C13 は判定の順（招待中を見ない）を見て、C14 は正規化（前後の空白・大文字）と 409 の応答を見るため価値あり。
- 重複候補: C16（Unit）と C17（IT）は「招待中→ID とページ」が同じ組。C17 は実際の一覧の位置から 2 ページ目になることを見るため価値あり。
- 入力の誤りの判定そのものは domain の `InvitationRequestValidation` の表で見る。API の列はその配線と応答の形の確かめ。
- 認可（401・403）は下の「認可」の表で見る。
- 消した（3巡目 層の重なり）: C16（`InvitationServiceTest#alreadyPending`）と、それだけが ◯ を持っていた行 OU-1.4・OU-3.3 は、C17（`InvitationAdminApiIT#conflicts` の招待中。409 で招待の ID と一覧の位置から求めたページ 2、メールが増えず、2ページ目は招待中の1件だけで行が増えない）に含まれる。出来事を呼ばないこと（監査の行が増えないこと）は、監査の表の C03（`InvitationAuditIT#notRecorded` の招待中のアドレスへの招待）が確かめる。
- 残した（3巡目 層の重なり）: C01（`InvitationServiceTest#invalidFirst`）。設定が無いときも入力の誤りが先に返ること（Invalid が NotConfigured より先）を確かめる IT が無い（C05 は設定がある起動で確かめる）ため。
- 残した（3巡目 層の重なり）: C08（`InvitationServiceTest#notConfigured`）。招待の部分は C11 に含まれるが、同じメソッドの送り直しの部分（送り直しの表の C01。理由2つ）は IT が理由の一覧を見ないため、メソッドごと残した。
- 残した（3巡目 層の重なり）: C13（`InvitationServiceTest#registered`）。登録済みの判定が招待中の確かめより先であること（招待中を見ない）を確かめる IT が無い（C14 は招待中の無い登録済みのアドレスで確かめる）ため。

### 招待の発行（InvitationService.invite・`POST /api/admin/invitations`）：置き換え・同時の招待・送信の最中の接続

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | |
| IN | IN-1.1 | └ 業務処理を直接呼ぶ（DB・送信は差し替え） | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-1.2 | └ 業務処理を直接呼ぶ（実際の DB と SMTP の受け手・既定の INFO） | | | | | ◯ | | |
| IN | IN-1.3 | └ API（応答しない SMTP の受け手） | | | | | | ◯ | |
| IN | IN-1.4 | └ 業務処理を直接呼ぶ（実際の DB と SMTP の受け手・TRACE） | | | | | | | ◯ |
| IN | IN-2 | **[同じアドレスの招待中]** | | | | | | | |
| IN | IN-2.1 | └ 期限切れの招待中がある | ◯ | | | | | | |
| IN | IN-2.2 | └ 無い（保存で招待中の一意の違反、勝った行がある） | | ◯ | | | | | |
| IN | IN-2.3 | └ 無い（保存で招待中の一意の違反、勝った行が消えている） | | | ◯ | | | | |
| IN | IN-2.4 | └ 無い（保存でほかの一意の違反） | | | | ◯ | | | |
| IN | IN-2.5 | └ 2つの要求を待ち合わせで同時に追記する | | | | | ◯ | | ◯ |
| IN | IN-2.6 | └ 無い | | | | | | ◯ | |
| IN | IN-3 | **[送信]** | | | | | | | |
| IN | IN-3.1 | └ 送信の部品が REJECTED を返す | ◯ | | | | | | |
| IN | IN-3.2 | └ 受け手が接続を受け付けて応答しない（読み取りの時間切れ 5 秒） | | | | | | ◯ | |
| OU | OU-1 | **[結果]** | | | | | | | |
| OU | OU-1.1 | └ 期限切れの招待中は REPLACED になり、終わった時刻が今 | ◯ | | | | | | |
| OU | OU-1.2 | └ Invited（新しい ID・送信の結果 FAILED・招待した人の名前・期限・期限切れでない） | ◯ | | | | | | |
| OU | OU-1.3 | └ AlreadyPending（勝った行の ID とページ 1） | | ◯ | | | ◯ | | ◯ |
| OU | OU-1.4 | └ 1回だけやり直し、それでも勝った行が無ければ IllegalStateException（保存は合わせて3回） | | | ◯ | | | | |
| OU | OU-1.5 | └ ほかの違反は同じ例外のまま投げる | | | | ◯ | | | |
| OU | OU-1.6 | └ 招待中の違反の見分けは厳密（素の例外は違反と見なさない） | | | | ◯ | | | |
| OU | OU-1.7 | └ 1件は Invited | | | | | ◯ | | ◯ |
| OU | OU-1.8 | └ 201 で sendResult が FAILED | | | | | | ◯ | |
| OU | OU-2 | **[順と副作用]** | | | | | | | |
| OU | OU-2.1 | └ 古い行の保存 → 新しい行の保存 → 発行の出来事 → 送信 → 送信の結果の記録の順 | ◯ | | | | | | |
| OU | OU-2.2 | └ 送信・出来事を呼ばない | | ◯ | ◯ | | | | |
| OU | OU-2.3 | └ 行は1件、メールは1通、発行の監査はテストの始めの番号より後に1件 | | | | | ◯ | | |
| OU | OU-3 | **[接続]** | | | | | | | |
| OU | OU-3.1 | └ 送信の最中に接続プールの使用中の数が 0 | | | | | | ◯ | |
| OU | OU-3.2 | └ 一覧の API が送信の時間切れを待たずに 200 を返す | | | | | | ◯ | |
| OU | OU-3.3 | └ 送信の後も使用中の数が 0 | | | | | | ◯ | |
| OU | OU-4 | **[漏れ]** | | | | | | | |
| OU | OU-4.1 | └ ログにアドレス（大文字・小文字とも）と H2 の違反の文の目印が出ない | | | | | | | ◯ |
| OU | OU-4.2 | └ 監査の行（勝った側）があり、アドレスと違反の文が無い | | | | | | | ◯ |
| OU | OU-4.4 | └ 追跡（ENTER InvitationService#invite）が出る | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationServiceTest#replacesExpired` [Unit]
- C02: `InvitationServiceTest#uniqueViolation`（1回目。勝った行がある） [Unit]
- C03: `InvitationServiceTest#uniqueViolation`（2回目。勝った行が消えている） [Unit]
- C04: `InvitationServiceTest#otherViolations` [Unit]
- C05: `InvitationConcurrencyIT#onlyOneIsCreated` [IT]（3巡目 伏せ字で、発行の監査の数えをこのテストの始めの番号より後の行に絞った。同じクラスに C09 を足したため）
- C08: `InvitationSendConnectionIT#noConnectionDuringSend` [IT]
- C09: `InvitationConcurrencyIT#overlapLeaksNothing` [IT]（3巡目 伏せ字で足した。もとの C07 `InvitationSecretLeakIT.UniqueViolation#traceLevel` を移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C06（もとの `InvitationUniqueViolationSecretLeakIT#infoLevel`。既定の INFO で同じ重なりを作る）（残す側は C07。3巡目 伏せ字で C09 へ移した）。本体にログの水準で分かれる経路は無く、`cherry.mastersmith` を TRACE にしても Hibernate のロガーの水準は変わらないため、C07 の出力は INFO で出る行をすべて含み、同じ確かめ（1件が招待・1件が招待中、ログと監査の行にメールアドレスと違反の文が出ない）をする。C06 だけが見ていた「追跡の行が出ない」は既定の水準の確かめで、漏れの確かめではない。
- 残した（まとめない）: C05・C07 は同じ IN（待ち合わせで同時に同じアドレスを招待する）で、OU-1.3・OU-1.7（1件が招待・1件が招待中）が重なる。C07 は漏れの確かめのために同じ重なりを作り直しており、C05 の結果の確かめは C07 の前置きと同じ。C05 は行・メール・監査の件数を数える点が独自のため、C05 の件数の確かめを C07 に寄せて C05 を消すか、C07 から結果の確かめを外す、のどちらかでまとめる候補（同じ IT の層）。`SecretLeakIT` の類は決まりで必要なため、C07 は残す。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 C07 は段4で `InvitationSecretLeakIT.UniqueViolation#traceLevel` にまとめ、TRACE の確かめは残した。3巡目 伏せ字で、C07 を C05 と同じクラスの C09 へ移した。
- 重複候補: C02（Unit）と C05（IT）は「一意の違反で勝った行の ID を返す」が重なる。C05 は実際の生成列の一意の制約を通すため価値あり。
- 移した（3巡目 伏せ字）: C07（`InvitationSecretLeakIT.UniqueViolation#traceLevel`）は `InvitationConcurrencyIT#overlapLeaksNothing`（C09）へ移した。`InvitationSecretLeakIT` を消したため。確かめ（1件が招待・1件が招待中、ログにアドレス（大文字も）と違反の文の目印が無い、勝った側の監査の行があり、アドレスと違反の文が無い、`ENTER InvitationService#invite` が出る）は変えていない。もとはクラス全体の設定で `cherry.mastersmith` を TRACE にしていたが、C09 は重なりの間だけ TRACE にする（確かめる間の水準は同じ）。
- 重複候補（3巡目 伏せ字）: C05 と C09 は同じクラスで同じ待ち合わせ（`TestInvitationBarrier#insertTogether(2)`）を使い、OU-1.3・OU-1.7 が重なる。C05 は行・メール・監査の件数、C09 は漏れを見るため、どちらも相手の OU を含まない。まとめる候補（1つのテストにすると流れるケースの数が減る）。
- 置き換えのとき監査が新しい招待の1件だけになることは、監査の表（`InvitationAuditIT#notRecorded`）で見る。
- 残した（3巡目 層の重なり）: C01（`InvitationServiceTest#replacesExpired`）。調べの報告では消す区分だったが、期限切れの招待中が REPLACED になり終わった時刻が今になること（OU-1.1）と、古い行の保存・新しい行の保存・発行の出来事・送信・送信の結果の記録の順（OU-2.1）を確かめる IT が無いため。IT は置き換えの後に古い招待で送り直し・取り消しが 404 になること（送り直しの表の C08）と、監査が新しい招待の1件だけであること（監査の表の C04）だけを見る。

### 招待の一覧（InvitationService.list・`GET /api/admin/invitations`・一覧の問い合わせ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理（DB は差し替え） | ◯ | ◯ | ◯ | | | | | | | | | | | |
| IN | IN-1.2 | └ 業務処理（実際の DB） | | | | ◯ | | | | | | | | | | |
| IN | IN-1.3 | └ 一覧の問い合わせ（実際の DB） | | | | | ◯ | | | | | | | | | |
| IN | IN-1.4 | └ API | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[行]** | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 招待中2件（1件は期限切れ、1件は招待した人が見つからない） | ◯ | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 送信の結果が PENDING のまま止まった招待中の行 | | | | ◯ | | | | | | | | | | ◯ |
| IN | IN-2.3 | └ 招待中 21 件（招待の時刻が同じ組を含む）と終わった行 | | | | | ◯ | | | | | | | | | |
| IN | IN-2.4 | └ API で招待した 21 件 | | | | | | ◯ | ◯ | | | | | | | |
| IN | IN-2.5 | └ 招待中1件（送れた） | | | | | | | | | | | | | ◯ | |
| IN | IN-2.6 | └ 24 時間経って期限切れになった招待中の行 | | | | | | | | | | | | | | ◯ |
| IN | IN-3 | **[ページの指定]** | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 無し | ◯ | | | ◯ | | | | | | | | | ◯ | ◯ |
| IN | IN-3.2 | └ 0 | | ◯ | | | | | | ◯ | | | | | | |
| IN | IN-3.3 | └ 最後より後（3） | | | ◯ | | | | ◯ | | | | | | | |
| IN | IN-3.4 | └ 1・2（問い合わせでは 0・1・2 の番目） | | | | | ◯ | ◯ | | | | | | | | |
| IN | IN-3.5 | └ 負（-1） | | | | | | | | | ◯ | | | | | |
| IN | IN-3.6 | └ 小数（1.5） | | | | | | | | | | ◯ | | | | |
| IN | IN-3.7 | └ 数でない | | | | | | | | | | | ◯ | | | |
| IN | IN-3.8 | └ 空 | | | | | | | | | | | | ◯ | | |
| OU | OU-1 | **[ページ]** | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ ページ 1・大きさ 20・件数・使える（invitationEnabled が true） | ◯ | | | | | | | | | | | | ◯ | |
| OU | OU-1.2 | └ 理由の一覧は空 | | | | | | | | | | | | | ◯ | |
| OU | OU-1.3 | └ 1ページ目 20 件、2ページ目 1 件 | | | | | ◯ | ◯ | | | | | | | | |
| OU | OU-1.4 | └ 招待の時刻の新しい順、同じ時刻は ID の大きい順 | | | | | ◯ | | | | | | | | | |
| OU | OU-1.5 | └ 先頭は最後に招待した行、2ページ目は最初の行 | | | | | | ◯ | | | | | | | | |
| OU | OU-1.6 | └ 件数は招待中だけ（21） | | | | | ◯ | | ◯ | | | | | | | |
| OU | OU-1.7 | └ 前にある行の数（countBefore）は 2ページ目の行で 20、先頭で 0 | | | | | ◯ | | | | | | | | | |
| OU | OU-1.8 | └ 最後より後のページは空（API は 200） | | | ◯ | | ◯ | | ◯ | | | | | | | |
| OU | OU-2 | **[行の項目]** | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 送信の結果の PENDING は FAILED に見せる | ◯ | | | ◯ | | | | | | | | | | ◯ |
| OU | OU-2.2 | └ 期限切れは時計で判定する | ◯ | | | | | | | | | | | | | ◯ |
| OU | OU-2.3 | └ 招待した人が見つからなければ名前は空 | ◯ | | | | | | | | | | | | | |
| OU | OU-2.5 | └ 行の ID と送信の結果 SENT | | | | | | | | | | | | | ◯ | |
| OU | OU-2.6 | └ 応答にトークン・`register#token`・Hash が出ない | | | | | | | | | | | | | ◯ | |
| OU | OU-3 | **[誤り]** | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ InvalidPage | | ◯ | | | | | | | | | | | | |
| OU | OU-3.2 | └ 400 VALIDATION_FAILED で fieldErrors を持たない | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | |

#### 2. 列とテストの対応表
- C01: `InvitationServiceTest#listRows`（指定なし） [Unit]
- C02: `InvitationServiceTest#listRows`（"0"） [Unit]
- C03: `InvitationServiceTest#listRows`（"3"） [Unit]
- C04: `InvitationSendResultIT#pendingIsShownAsFailed` [IT]
- C05: `InvitationRepositoryIT#pagingAndOrder` [IT]
- C06: `InvitationAdminApiIT#listing`（1・2ページ） [IT]
- C07: `InvitationAdminApiIT#listing`（3ページ） [IT]
- C08〜C12: `InvitationAdminApiIT#listing`（誤ったページの5つ。ループの1回ごとに列を分けた） [IT]
- C13: `InvitationAdminApiIT#createsAndLists`（一覧の部分） [IT]
- C14: `InvitationAdminApiIT#listFlags` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01（Unit）・C04（IT）・C14（API）は「PENDING を FAILED に見せる」が重なる。C14 は期限切れの判定も API で見るため、C04 は C14 にまとめる候補（どちらも IT で、C04 は業務処理を直接呼ぶだけ）。C01 は Unit で招待した人が見つからない場合も見るため残す価値あり。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C02（Unit）と C08（API）は「ページ 0 は誤り」が同じ組。C08 は応答の形（400・fieldErrors なし）を見るため価値あり。
- 残した（まとめない）: C03（Unit）・C05 の3ページ目（問い合わせ）・C07（API）は「最後より後は空」が重なる。C07 は件数 21 と 200 の応答まで見るため、C03 は C07 にまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C05 と C06 は「20 件ずつ・新しい順」が重なる。C05 は同じ招待の時刻のときの ID の順と countBefore を見るため、C06 の順の確かめは C05 にまとめる候補（同じ IT の層。C06 は API の配線の確かめとして先頭と2ページ目の1件だけでよい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 一覧の `invitationEnabled` が false になることは、招待の発行の表の `InvitationAdminApiIT#notConfigured`（C09・C11）の中で見ている（一覧の側の OU として数えていない）。[要確認: 一覧の表に列を立てるべきか]
- 消した（3巡目 伏せ字）: C01 の、ページの文字列にアドレスと名前が出ないことの表明（もとの OU-2.4）。本体の型ごとの toString の上書きを外したため。C01 のほかの確かめは残る。
- 残した（3巡目 層の重なり）: C01〜C03（`InvitationServiceTest#listRows`）。調べの報告では消す区分だったが、招待した人が見つからないときに名前が空になること（OU-2.3）を確かめる IT が無いため。C14（`InvitationAdminApiIT#listFlags`）の表示名はそう述べるが、名前の表明は無い。

### 送り直しと取り消し（InvitationService.resend・cancel・`POST .../{id}/resend`・`DELETE .../{id}`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理（DB・送信は差し替え） | ◯ | ◯ | ◯ | | | | | | |
| IN | IN-1.2 | └ 業務処理（実際の DB） | | | | ◯ | | | | | |
| IN | IN-1.3 | └ API | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作]** | | | | | | | | | |
| IN | IN-2.1 | └ 送り直し | ◯ | ◯ | | | ◯ | | ◯ | ◯ | |
| IN | IN-2.2 | └ 取り消し | | | ◯ | ◯ | ◯ | | | | ◯ |
| IN | IN-2.3 | └ 送り直しと取り消しの両方 | | | | | | ◯ | | | |
| IN | IN-3 | **[招待]** | | | | | | | | | |
| IN | IN-3.1 | └ 無い ID | | | | | ◯ | ◯ | | | |
| IN | IN-3.2 | └ 取り消し済み | | | | | | ◯ | | | |
| IN | IN-3.3 | └ 置き換え済み | | | | | | ◯ | | | |
| IN | IN-3.4 | └ 登録の完了済み | | | | | | ◯ | | | |
| IN | IN-3.5 | └ 期限切れの招待中 | | ◯ | ◯ | | | | | | |
| IN | IN-3.6 | └ 保存期間を過ぎて定期の削除で消えた | | | | ◯ | | | | | |
| IN | IN-3.7 | └ 有効な招待中（前のリンクのトークンが分かっている） | | | | | | | ◯ | | ◯ |
| IN | IN-3.8 | └ 何か（ID は問わない） | ◯ | | | | | | | | |
| IN | IN-3.9 | └ 有効な招待中 | | | | | | | | ◯ | |
| IN | IN-4 | **[設定]** | | | | | | | | | |
| IN | IN-4.1 | └ ベース URL・SMTP ともになし | ◯ | | | | | | | | |
| IN | IN-4.2 | └ ベース URL なし（SMTP あり） | | | | | | | ◯ | | ◯ |
| IN | IN-4.3 | └ どちらもあり | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | |
| IN | IN-5 | **[要求]** | | | | | | | | | |
| IN | IN-5.1 | └ Accept-Language が en | | | | | ◯ | | | | |
| OU | OU-1 | **[業務処理の結果]** | | | | | | | | | |
| OU | OU-1.1 | └ ResendResult.NotConfigured（理由2つ） | ◯ | | | | | | | | |
| OU | OU-1.2 | └ NotFound | | | | ◯ | | | | | |
| OU | OU-1.3 | └ Resent（招待の時刻はそのまま、期限は今から有効期限、送信の結果 SENT） | | ◯ | | | | | | | |
| OU | OU-1.4 | └ Cancelled で状態 CANCELLED | | | ◯ | | | | | | |
| OU | OU-2 | **[応答]** | | | | | | | | | |
| OU | OU-2.1 | └ 404 INVITATION_NOT_FOUND で、すべての場合の本文が同じ（トレースと instance を除く） | | | | | | ◯ | | | |
| OU | OU-2.2 | └ 404 の題名が en | | | | | ◯ | | | | |
| OU | OU-2.3 | └ 503 | | | | | | | ◯ | | |
| OU | OU-2.4 | └ 200 | | | | | | | | ◯ | |
| OU | OU-2.5 | └ 204（取り消しは設定によらない） | | | | | | | | | ◯ |
| OU | OU-3 | **[副作用]** | | | | | | | | | |
| OU | OU-3.1 | └ DB・利用者・送信・出来事のどれも呼ばない | ◯ | | | | | | | | |
| OU | OU-3.3 | └ トークンのハッシュが変わり、再送の出来事・RESEND の送信・SENT の記録を呼ぶ | | ◯ | | | | | | | |
| OU | OU-3.4 | └ 取り消しの出来事を呼ぶ | | | ◯ | | | | | | |
| OU | OU-3.5 | └ 前のリンクは有効なまま（確かめが 200） | | | | | | | ◯ | | |
| OU | OU-3.6 | └ 消えた招待を指す監査の行は残る | | | | ◯ | | | | | |

#### 2. 列とテストの対応表
- C01: `InvitationServiceTest#notConfigured`（resend の部分） [Unit]
- C04: `InvitationServiceTest#resendAndCancel`（送り直し） [Unit]
- C05: `InvitationServiceTest#resendAndCancel`（続く取り消し。前の段の行を使う一連の流れ） [Unit]
- C06: `InvitationCleanupIT#auditIsKept`（削除の後の取り消し） [IT]
- C07: `InvitationAdminApiIT#localizedTexts`（無い ID の取り消しの en） [IT]
- C08: `InvitationAdminApiIT#notFoundBodiesAreEqual`（4つの招待×2つの操作の8回を1列。応答が同じことの確かめのため1列にした） [IT]
- C09: `InvitationAdminApiIT#notConfigured` の `resendKeepsTheOldLink`（送り直し） [IT]
- C10: `InvitationAuditIT#adminEvents`（送り直しの 200。監査は監査の表） [IT]
- C11: `InvitationAdminApiIT#notConfigured` の `resendKeepsTheOldLink`（取り消し） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C03（Unit）と C08（API）は「無い ID・取り消し済みは NotFound」が同じ組。C08 は置き換え済み・完了済みと、応答の本文が同じことまで見るため価値あり。
- 重複候補: C02 と C06 は「無い ID の取り消しは NotFound」が重なる。C06 は定期の削除の後でも監査の行が残ることが主で、NotFound はその後の確かめ。小さい。
- 送り直しの後に前のトークンで完了できないことは、登録の完了の表（`RegistrationApiIT#rejectionsAreIdentical` の送り直しの前）で見る。
- 送り直しで送信が失敗したときは、送信の失敗の表（`InvitationSendFailureIT`）で見る。
- 消した（3巡目 層の重なり）: C02・C03（`InvitationServiceTest#notFound`）と、それだけが ◯ を持っていた行 OU-3.2 は、C08（`InvitationAdminApiIT#notFoundBodiesAreEqual`。取り消し済み・置き換え済み・完了済み・無い ID の送り直しと取り消しが、すべて 404 INVITATION_NOT_FOUND で同じ本文）に含まれる。保存・送信・出来事を呼ばないことは、本体が招待中の行を見つけられないときに何もせずに NotFound を返す早い戻りで決まり、無い ID の送り直しと取り消しで監査の行が増えないことは、監査の表の C03（`InvitationAuditIT#notRecorded`）が確かめる。
- 残した（3巡目 層の重なり）: C01（`InvitationServiceTest#notConfigured` の送り直しの部分）。C09 は送り直しが 503 になることだけを見て、理由の一覧を見ないため。
- 残した（3巡目 層の重なり）: C04・C05（`InvitationServiceTest#resendAndCancel`）。調べの報告では消す区分だったが、期限切れの招待中を送り直すと招待の時刻はそのままで期限が今からになること（OU-1.3）を確かめる IT が無いため。`InvitationMailIT#validity48Hours` は有効な招待中の送り直しの期限だけを見る。

### 招待の管理の API の認可

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[アクセストークン]** | | | | |
| IN | IN-1.1 | └ 無し | ◯ | | | |
| IN | IN-1.2 | └ 管理者の印だけを欠く利用者（業務データの権限はすべて持つ） | | ◯ | | |
| IN | IN-1.3 | └ 管理者 | | | ◯ | |
| IN | IN-1.4 | └ ログインの後に停止された管理者のトークン | | | | ◯ |
| IN | IN-2 | **[API]** | | | | |
| IN | IN-2.1 | └ 招待・一覧・送り直し・取り消しの4つ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** | | | | |
| OU | OU-1.1 | └ 4つとも 401 AUTHENTICATION_REQUIRED | ◯ | | | ◯ |
| OU | OU-1.2 | └ 4つとも 403 ACCESS_DENIED | | ◯ | | |
| OU | OU-1.3 | └ 招待は 201、一覧と送り直しは 200、取り消しは 204 | | | ◯ | |
| OU | OU-2 | **[副作用]** | | | | |
| OU | OU-2.1 | └ メールが届かず、行の数も招待中の数も変わらない | ◯ | ◯ | | ◯ |
| OU | OU-2.2 | └ トークン無しは TOKEN_MISSING、管理者でない利用者は NOT_ADMIN の既存のアクセスの拒否がちょうど1行（要求のパス）で、停止中の管理者は監査の行を増やさない | ◯ | ◯ | | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationAdminApiIT#authorization（INVITE〜CANCEL by ANONYMOUS）` [IT]（4つの口の4行を1列）
- C02: `InvitationAdminApiIT#authorization（INVITE〜CANCEL by FULL_ROLE_WITHOUT_ADMIN_FLAG）` [IT]（4行を1列）
- C03: `InvitationAdminApiIT#authorization（INVITE〜CANCEL by ADMIN）` [IT]（4行を1列）
- C04: `InvitationAdminApiIT#authorization（INVITE〜CANCEL by SUSPENDED_ADMIN）` [IT]（4行を1列）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。決まりで必要な 401・403 の確かめ。成功（200・201・204）は各操作の表でも見る。
- 段4で、`team.md` の「権限ごとの API の認可のテストの共通の形」にそろえ、もとの1つのメソッド（トークン無しと管理者でない利用者の2つの回をループで流す）を、4つの口 × 4つの主体の表（`@MethodSource`、16 行）にした。もとの2つの回（C01・C02）は全部残し、C02 の利用者を、権限が何も無い利用者から、業務データの権限をすべて持ち管理者の印だけを欠く利用者にした（判定は管理者の印だけで決まり、同じ分岐を通る）。管理者（C03）と停止中の管理者（C04）の行を足した（停止中の管理者の招待の一覧と招待は `SuspendedUserAuthenticationIT#suspendedAdministrator`（auth の表）でも見るが、表の行は全部そろえて残した）。応答の code と監査の行（OU-2.2）も、もとは見ていなかった確かめとして足した。
- 登録した利用者が管理者でない（一覧が 403）ことは、登録の完了の表（`RegistrationApiIT#completes`）で見る。

## 登録（RegistrationService・`/api/registration/**`）

### リンクの確かめ（RegistrationService.verify・`POST /api/registration/verify`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理（DB・利用者は差し替え） | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| IN | IN-1.2 | └ API（H2） | | | | | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | |
| IN | IN-1.3 | └ 業務処理（実際の DB） | | | | | | | | | ◯ | | | |
| IN | IN-1.4 | └ API（内部DB が PostgreSQL） | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[トークン]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ 有効な招待のトークン | ◯ | ◯ | | ◯ | ◯ | | ◯ | ◯ | ◯ | | | |
| IN | IN-2.2 | └ 形の誤り | | | ◯ | | | | | | | | | |
| IN | IN-2.3 | └ 形はよいが一致する招待が無い（43 文字） | | | | | | ◯ | | | | ◯ | | ◯ |
| IN | IN-2.4 | └ 取り消して保存期間を過ぎ、定期の削除で消えた招待のトークン | | | | | | | | | | | ◯ | |
| IN | IN-3 | **[招待と時刻]** | | | | | | | | | | | | |
| IN | IN-3.1 | └ 招待中で期限の前 | ◯ | ◯ | | | ◯ | | | | ◯ | | | |
| IN | IN-3.2 | └ 期限の 1 マイクロ秒前 | | | | | | | ◯ | | | | | |
| IN | IN-3.3 | └ 期限ちょうど | | | | ◯ | | | | ◯ | | | | |
| IN | IN-4 | **[アドレス]** | | | | | | | | | | | | |
| IN | IN-4.1 | └ 利用者として登録済み（招待の後に登録された） | | ◯ | | | | | | | ◯ | | | |
| IN | IN-5 | **[アクセストークン]** | | | | | | | | | | | | |
| IN | IN-5.1 | └ 無し | | | | | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ Valid（アドレスと招待の言語だけ） | ◯ | | | | | | | | | | | |
| OU | OU-1.2 | └ Rejected | | ◯ | ◯ | ◯ | | | | | ◯ | | | |
| OU | OU-1.3 | └ 200 で本文はアドレスと言語だけ | | | | | ◯ | | ◯ | | | | | |
| OU | OU-1.4 | └ 404 | | | | | | ◯ | | ◯ | | | | |
| OU | OU-1.5 | └ 404 REGISTRATION_LINK_INVALID | | | | | | | | | | ◯ | ◯ | ◯ |
| OU | OU-2 | **[副作用]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ 出来事を呼ばない | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| OU | OU-2.2 | └ 監査の行が増えない | | | | | ◯ | ◯ | | | ◯ | | | |
| OU | OU-2.3 | └ 招待は PENDING のまま | | | | | ◯ | | | | | | | |
| OU | OU-2.4 | └ 本文が登録の完了の拒否と同じ（トレースと instance を除く） | | | | | | | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `RegistrationServiceTest#verifyLink`（有効） [Unit]
- C02: `RegistrationServiceTest#verifyLink`（登録済み） [Unit]
- C03: `RegistrationServiceTest#verifyLink`（形の誤り） [Unit]
- C04: `RegistrationServiceTest#verifyLink`（期限ちょうど） [Unit]
- C06: `RegistrationApiIT#verifyValid`（有効） [IT]
- C07: `RegistrationApiIT#verifyValid`（一致しない 43 文字） [IT]
- C08: `RegistrationApiIT#expiryBoundary`（確かめの部分。直前） [IT]
- C09: `RegistrationApiIT#expiryBoundary`（確かめの部分。ちょうど） [IT]
- C10: `RegistrationRollbackIT#verifyAlsoRefuses` [IT]
- C11: `RegistrationPublicScopeIT#postsArePublic`（確かめ） [IT]
- C12: `RegistrationApiIT#rejectionsAreIdentical`（消えた招待の確かめ） [IT]
- C13: `PgInvitationFlowIT#unknownTokenIsRejected`（確かめ） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C07 と C11 は同じ IN（トークン無しの要求で一致しない 43 文字）と、ほぼ同じ OU（404）。C11 は code まで見て公開の範囲を確かめ、C07 は監査が増えないことを見る。同じ IT の層のため、C11 に監査の確かめを足して C07 をまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C11（IT）と C13（Pg-IT）は IN・OU の組が同じ（層が違う）。Pg-IT は内部DB を PostgreSQL にした経路の決まりで必要なため、消す候補にしない。
- 重複候補: C02（Unit）と C10（IT）は「登録済みのアドレスのリンクは Rejected」が同じ組。C10 は実際の DB で監査が増えないことまで見るため価値あり。
- 重複候補: C04（Unit）と C09（IT）は「期限ちょうどは拒否」が同じ組。C09 は時計の 1 マイクロ秒の精度での境界（C08 と組）を見るため価値あり。
- 消した（3巡目 伏せ字）: C05（`RegistrationServiceTest#verifyLink` の、確かめと完了の要求の値の型の文字列の形にトークンとパスワードが出ないことの表明）。本体の型ごとの toString の上書きを外したため、表明のまとまりごと消した（IN-2.5 と OU-1.6 を外した）。同じメソッドの C01〜C04 は残る。
- 残した（3巡目 層の重なり）: C01〜C04（`RegistrationServiceTest#verifyLink`）。調べの報告ではクラスごと消す区分だったが、形の誤りのトークンの確かめが拒否になること（C03）を確かめる IT が無い（IT の確かめは形のよい 43 文字だけ）ため、メソッドごと残した。

### 登録の完了（RegistrationService.complete・`POST /api/registration/complete`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C06 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 業務処理（DB・利用者・トランザクションは差し替え） | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ API（H2） | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | |
| IN | IN-1.3 | └ 業務処理（実際の DB） | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-1.4 | └ API（内部DB が PostgreSQL） | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[入力]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 正しい | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 誤り（表示名が空・パスワードが短い・確認が違う。API では言語も） | | | ◯ | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3 | **[トークン]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 有効な招待のトークン | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ | ◯ | | |
| IN | IN-3.2 | └ 形の誤り（短い） | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 形の誤り（42 文字） | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-3.4 | └ 形の誤り（44 文字） | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3.5 | └ 形の誤り（使えない文字） | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3.6 | └ 形はよいが一致する招待が無い | | | | | | | | | | | | | | | | | | ◯ | ◯ |
| IN | IN-3.7 | └ 使ったトークンの1文字を変えた（改ざん） | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.8 | └ 送り直しの前のトークン | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-4 | **[招待と時刻]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 招待中で期限の前 | ◯ | ◯ | ◯ | | | | | | | | | | | | | | ◯ | | |
| IN | IN-4.2 | └ 期限の 1 マイクロ秒前 | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-4.3 | └ 期限ちょうど | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-4.4 | └ 期限の 1 マイクロ秒後 | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-4.5 | └ 登録の完了済み | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-4.6 | └ 取り消し済み | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-4.7 | └ 同じアドレスの新しい招待で置き換え済み | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-4.8 | └ 取り消して保存期間を過ぎ、定期の削除で消えた | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-5 | **[アドレス]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ 招待の後に同じアドレスの利用者が登録された | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-1 | **[業務処理の結果]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ Rejected | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-1.3 | └ Completed | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ UnexpectedRollbackException を投げない | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-2 | **[応答]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 204 で本文は空、Set-Cookie なし | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ 204 | | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ 400 で4項目の fieldErrors、本文に入力の値が出ない | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-2.4 | └ 400（トークンの誤りより入力の誤りが先） | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-2.5 | └ 404 | | | | | | ◯ | ◯ | | | | | | | | | | | | |
| OU | OU-2.6 | └ 404 REGISTRATION_LINK_INVALID で、拒否の理由によらず本文と項目の順が同じ | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| OU | OU-2.7 | └ 404 REGISTRATION_LINK_INVALID | | | | | | | | | | | | | | | | | | ◯ | ◯ |
| OU | OU-3 | **[監査（出来事）]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 出来事を呼ばない・監査の行が増えない | | | ◯ | ◯ | | | | | | | | | | | | | | | |
| OU | OU-3.2 | └ 失敗 INVITATION_NOT_FOUND（招待の ID なし） | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | | |
| OU | OU-3.3 | └ 失敗 INVITATION_EXPIRED（招待の ID あり） | | | | | | ◯ | ◯ | | | | | | | | ◯ | | | | |
| OU | OU-3.4 | └ 失敗 INVITATION_ALREADY_USED | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-3.5 | └ 失敗 INVITATION_CANCELLED | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-3.6 | └ 失敗 EMAIL_ALREADY_REGISTERED | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-3.7 | └ 失敗の行は FAILURE で、操作した人と対象の利用者を持たない | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-3.8 | └ 完了の出来事を呼び、失敗の出来事を呼ばない | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-3.9 | └ 完了の監査の行が無い | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-4 | **[トランザクション]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-4.3 | └ 巻き戻しの印なしで確定する | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-5 | **[利用者と招待]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-5.1 | └ 利用者を作らない | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-5.2 | └ 招待のアドレス・管理者でない・選んだ言語とテーマと文字の大きさで利用者を作り、招待に完了の利用者を記録する | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-5.3 | └ 新しい利用者でログインでき、招待の一覧は 403（管理者でない） | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-5.4 | └ DB の利用者は表示名・管理者でない・言語が入力どおり、招待は COMPLETED | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-5.5 | └ 招待を消費しない（後で正しい入力で 204） | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-5.6 | └ 利用者の数は変わらず、招待は PENDING のまま完了の利用者なし | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-5.7 | └ 見つからない招待の失敗の監査の行は、対象の招待を持たない（全件で 0 件） | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | | |

#### 2. 列とテストの対応表
- C06: `RegistrationServiceTest#completes` [Unit]
- C08: `RegistrationApiIT#completes` [IT]
- C09: `RegistrationApiIT#inputErrors`（有効なトークンと誤った入力） [IT]
- C10: `RegistrationApiIT#inputErrors`（誤ったトークンと誤った入力） [IT]
- C11: `RegistrationApiIT#expiryBoundary`（直前） [IT]
- C12: `RegistrationApiIT#expiryBoundary`（ちょうど） [IT]
- C13: `RegistrationApiIT#expiryBoundary`（直後） [IT]
- C14〜C22: `RegistrationApiIT#rejectionsAreIdentical`（使用済み・取り消し済み・送り直しの前・改ざん・42 文字・44 文字・使えない文字・置き換え済み・消えた招待の9つ。最後に全件の本文をまとめて比べる一連の流れだが、拒否の理由ごとに列を分けた） [IT]
- C23: `RegistrationRollbackIT#rollsBack` [IT]
- C24: `RegistrationPublicScopeIT#postsArePublic`（完了） [IT]
- C25: `PgInvitationFlowIT#unknownTokenIsRejected`（完了） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07（Unit）と C23（IT）は「途中で同じアドレスが登録された→Rejected・EMAIL_ALREADY_REGISTERED・利用者を作らない」が同じ組。C23 は実際の DB で UnexpectedRollbackException が出ないこと、行の数と監査の行を見るため価値あり。
- 重複候補: C04（Unit）と C12（IT）は「期限ちょうどは EXPIRED」が同じ組。C12 は境界の3点（C11〜C13）の1つとして必要（決まりの有効期限の境界のテスト）。
- 重複候補: C12 と C13 は OU（404・EXPIRED）が同じで、IN が期限ちょうどと直後。境界の両側を見る組のため重複ではない。
- 重複候補: C05（Unit）と C16（IT）は「送り直しの前のトークンは NOT_FOUND」が重なる。C05 は排他の待ちの間に送り直された場合（行は取れたがハッシュが違う）、C16 は送り直しの後に来た場合で、通る分岐が違う。下の同時の操作の表の `RegistrationConcurrencyIT#resendFirst` も同じ OU を持つ（そちらが C05 の IT 版）。
- 重複候補: C03（Unit）・C24（IT）・C25（Pg-IT）は「一致しないトークン→拒否・NOT_FOUND」が重なる。C24 は公開の範囲、C25 は PostgreSQL の経路の確かめで、それぞれ決まりで必要。C24 と下の監査の表の `InvitationAuditIT#registrationEvents`（一致しない 43 文字）も同じ IN を持つ。
- 残した（まとめない）: C18・C19・C20 は OU が同じ（形の誤りの 404・NOT_FOUND）。domain の `InvitationTokenTest#rejectsLength`・`#rejectsCharacters` と同じ境界を API で繰り返している。API での同一の応答の確かめとして1つ（例: 42 文字）に絞り、残りは domain に任せる候補（同じ IT の層の中では C18〜C20 は言い換え）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C06（Unit）と C08（IT）は「完了で非管理者の利用者を作り、招待を完了にする」が同じ組。C08 はログインと 403 まで見るため価値あり。下の代表の流れの表の `InvitationFlowIT#endToEnd` とも重なる。
- 入力の誤りの判定そのものは domain の `RegistrationValidation` の表で見る。
- 消した（3巡目 層の重なり）: C01（`RegistrationServiceTest#invalidInput`）と、それだけが ◯ を持っていた行 OU-1.1 は、C09・C10（`RegistrationApiIT#inputErrors`。同じ3つの誤りの fieldErrors、監査の行が増えず、招待を消費せず、誤ったトークンでも入力の誤りが先）に含まれる。
- 消した（3巡目 層の重なり）: C02（`RegistrationServiceTest#malformedToken`）は、C18〜C20（`RegistrationApiIT#rejectionsAreIdentical` の 42 文字・44 文字・使えない文字。404 で失敗の監査は INVITATION_NOT_FOUND、見つからない招待の失敗の行は対象の招待を持たない）に含まれる。
- 消した（3巡目 層の重なり）: C03（`RegistrationServiceTest#unknownToken`）は、C17（改ざん。形はよいが一致する招待が無いトークンで、404・INVITATION_NOT_FOUND）と C24（`RegistrationPublicScopeIT#postsArePublic`）、監査の表の C02（`InvitationAuditIT#registrationEvents` の一致しない 43 文字。INVITATION_NOT_FOUND で対象の招待なし）に含まれる。
- 消した（3巡目 層の重なり）: C04（`RegistrationServiceTest#expired`）は、C12（`RegistrationApiIT#expiryBoundary` の期限ちょうど。404・INVITATION_EXPIRED）に含まれる。招待の ID を出来事に載せることと利用者を作らないことは、使用済み・取り消し済みと同じ本体の拒否の行（有効の判定で拒否の理由があれば招待の ID を付けて巻き戻し、利用者を作る前に返す）を通るため、監査の表の C02（使用済みの失敗の行が対象の招待を持つ）と同時の操作の表の C02（`RegistrationConcurrencyIT#cancelFirst`。取り消し済みで利用者を作らない）が確かめる。
- 消した（3巡目 層の重なり）: C05（`RegistrationServiceTest#hashChangedWhileWaiting`）は、同時の操作の表の C03（`RegistrationConcurrencyIT#resendFirst`。排他の待ちの間に送り直された招待の前のトークンで、拒否・INVITATION_NOT_FOUND・利用者なし）に含まれる。
- 消した（3巡目 層の重なり）: C07（`RegistrationServiceTest#emailAlreadyUsed`）は、C23（`RegistrationRollbackIT#rollsBack`）に含まれる。
- 消した（3巡目 層の重なり）: 上の列だけが ◯ を持っていた行 OU-4.1（トランザクションを始めず、DB・利用者も呼ばない）と OU-4.2（巻き戻しの印を付けて確定する）は、本体の中の手順の確かめで、外から見える結果（入力の誤りはトークンを読む前に返る C10、形の誤りは 404・NOT_FOUND の C18〜C20、拒否で利用者も招待の変更も残らない C23）を IT が確かめる。
- 残した（3巡目 層の重なり）: C06（`RegistrationServiceTest#completes`）。調べの報告ではクラスごと消す区分だったが、選んだテーマと文字の大きさで利用者を作ることと、招待に完了の利用者を記録すること（OU-5.2 の一部）を確かめる IT が無い（C08 は表示名・管理者でない・言語・招待の COMPLETED を見る）ため。

### 同じ招待への同時の操作（RegistrationConcurrencyIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[先に行の排他を得た操作]** | | | | | |
| IN | IN-1.1 | └ 登録の完了 | ◯ | | | ◯ | ◯ |
| IN | IN-1.2 | └ 取り消し | | ◯ | | | |
| IN | IN-1.3 | └ 送り直し | | | ◯ | | |
| IN | IN-2 | **[排他の待ちに入った後の操作]** | | | | | |
| IN | IN-2.1 | └ 同じトークンでの登録の完了 | ◯ | ◯ | ◯ | | |
| IN | IN-2.2 | └ 取り消し | | | | ◯ | |
| IN | IN-2.3 | └ 送り直し | | | | | ◯ |
| OU | OU-1 | **[待ち]** | | | | | |
| OU | OU-1.1 | └ 先の操作を続けた時点で後の操作はまだ終わっていない | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[先の操作の結果]** | | | | | |
| OU | OU-2.1 | └ Completed | ◯ | | | ◯ | ◯ |
| OU | OU-2.2 | └ Cancelled | | ◯ | | | |
| OU | OU-2.3 | └ Resent | | | ◯ | | |
| OU | OU-3 | **[後の操作の結果]** | | | | | |
| OU | OU-3.1 | └ Rejected で失敗の理由は INVITATION_ALREADY_USED、利用者は1人 | ◯ | | | | |
| OU | OU-3.2 | └ Rejected で INVITATION_CANCELLED、利用者は作られない | | ◯ | | | |
| OU | OU-3.3 | └ Rejected で INVITATION_NOT_FOUND、利用者は作られない | | | ◯ | | |
| OU | OU-3.4 | └ 新しいトークンでは Completed | | | ◯ | | |
| OU | OU-3.5 | └ CancelResult.NotFound | | | | ◯ | |
| OU | OU-3.6 | └ ResendResult.NotFound | | | | | ◯ |
| OU | OU-3.7 | └ 2つの招待で利用者は合わせて2人 | | | | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationConcurrencyIT#twoCompletions` [IT]
- C02: `RegistrationConcurrencyIT#cancelFirst` [IT]
- C03: `RegistrationConcurrencyIT#resendFirst` [IT]
- C04: `RegistrationConcurrencyIT#completionFirst`（取り消しの回） [IT]
- C05: `RegistrationConcurrencyIT#completionFirst`（送り直しの回。利用者の数は2つの回をまとめて確かめる） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。同時に重なる順の組ごとに1列で、同じ組は無い。
- C01〜C03 の後の操作の OU は、順に起きた場合（登録の完了の表の C14〜C16）と同じ理由になる。同時の場合は排他の待ちの後に新しい状態で判定されることを見るため、重複ではない。

### 登録の公開の範囲（RegistrationPublicScopeIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** | | | | | | | |
| IN | IN-1.1 | └ POST の確かめ | ◯ | | ◯ | | | | |
| IN | IN-1.2 | └ POST の完了 | | ◯ | | ◯ | | | |
| IN | IN-1.3 | └ GET の確かめ | | | | | ◯ | | |
| IN | IN-1.4 | └ `/api/registration/` の下のほかの道への POST | | | | | | ◯ | |
| IN | IN-1.5 | └ PUT の完了 | | | | | | | ◯ |
| IN | IN-2 | **[アクセストークン]** | | | | | | | |
| IN | IN-2.1 | └ 無し | ◯ | ◯ | | | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 壊れた値 | | | ◯ | ◯ | | | |
| OU | OU-1 | **[応答]** | | | | | | | |
| OU | OU-1.1 | └ アプリが処理する（一致しないトークンの 404 REGISTRATION_LINK_INVALID） | ◯ | ◯ | | | | | |
| OU | OU-1.2 | └ 401 | | | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RegistrationPublicScopeIT#postsArePublic`（確かめ） [IT]
- C02: `RegistrationPublicScopeIT#postsArePublic`（完了） [IT]
- C03: `RegistrationPublicScopeIT#brokenTokenIs401`（確かめ） [IT]
- C04: `RegistrationPublicScopeIT#brokenTokenIs401`（完了） [IT]
- C05: `RegistrationPublicScopeIT#othersStayProtected`（GET） [IT]
- C06: `RegistrationPublicScopeIT#othersStayProtected`（ほかの道） [IT]
- C07: `RegistrationPublicScopeIT#othersStayProtected`（PUT） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 は、リンクの確かめの表の C11 と登録の完了の表の C24 と同じテスト（ここでは公開の範囲の見方で再掲）。数え上げでは1組として扱う。
- C05〜C07 は同じ OU（401）で、道とメソッドの違いを1つずつ見る。重複ではない。

### 招待中の人の認証（InvitedPersonAuthenticationIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[招待中の人（利用者は作られていない）の資格]** | | | | |
| IN | IN-1.1 | └ 招待のアドレスとパスワードでログイン | ◯ | | | |
| IN | IN-1.2 | └ 招待の ID を主体にした正しい署名のアクセストークン | | ◯ | | |
| IN | IN-1.3 | └ 招待のアドレスを主体にした正しい署名のアクセストークン | | | ◯ | |
| IN | IN-1.4 | └ 作った値のリフレッシュトークン（ベース URL と同じ Origin） | | | | ◯ |
| OU | OU-1 | **[応答]** | | | | |
| OU | OU-1.1 | └ 401 で、知らない利用者のログインと本文が同じ（トレースを除く） | ◯ | | | |
| OU | OU-1.2 | └ 自分の設定の API が 401、招待の一覧の API も 401 | | ◯ | | |
| OU | OU-1.3 | └ 自分の設定の API が 401 | | | ◯ | |
| OU | OU-1.4 | └ 401 | | | | ◯ |
| OU | OU-2 | **[DB]** | | | | |
| OU | OU-2.1 | └ 招待の ID と同じ ID の利用者は無い | | ◯ | | |
| OU | OU-2.2 | └ 招待のアドレスの利用者のリフレッシュトークンは無い | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitedPersonAuthenticationIT#loginIsRefused` [IT]
- C02: `InvitedPersonAuthenticationIT#accessTokensAreRefused`（招待の ID） [IT]
- C03: `InvitedPersonAuthenticationIT#accessTokensAreRefused`（招待のアドレス） [IT]
- C04: `InvitedPersonAuthenticationIT#refreshIsRefused` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。認証の失敗の場合は決まりで必要。
- C01 の「知らない利用者のログインは 401」は auth の機能のテスト（`docs/pcl/backend/auth.md`）と同じ組の可能性がある。ここでは「招待中の人を知らない利用者と区別しない」ことの確かめのため、消す候補にしない。

## 監査・漏れ・排他

### 招待と登録の監査（InvitationAuditIT・InvitationAuditWriteFailureIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | |
| IN | IN-1.1 | └ 招待・送り直し・取り消し（長い User-Agent を付けてログインした管理者） | ◯ | | | | | | | | |
| IN | IN-1.2 | └ 登録の完了（成功）→ 同じトークンでもう一度 → 一致しないトークン | | ◯ | | | | | | | |
| IN | IN-1.3 | └ 拒否・誤り・確かめ（入力の誤りの招待、招待中への招待、無い ID の送り直しと取り消し、ページ 0 の一覧、確かめ、一致しないトークンの確かめ、誤った入力の完了） | | | ◯ | | | | | | |
| IN | IN-1.4 | └ 期限切れの招待中の置き換え（同じアドレスへの招待） | | | | ◯ | | | | | |
| IN | IN-1.5 | └ 招待（監査の追記を失敗させる） | | | | | ◯ | | | | |
| IN | IN-1.6 | └ 送り直し（同上） | | | | | | ◯ | | | |
| IN | IN-1.7 | └ 取り消し（同上） | | | | | | | ◯ | | |
| IN | IN-1.8 | └ 登録の完了（同上） | | | | | | | | ◯ | |
| IN | IN-1.9 | └ 使用済みのトークンでの登録の完了（同上） | | | | | | | | | ◯ |
| OU | OU-1 | **[監査の行]** | | | | | | | | | |
| OU | OU-1.1 | └ INVITATION_ISSUED・RESENT・CANCELLED の順に SUCCESS | ◯ | | | | | | | | |
| OU | OU-1.2 | └ 操作した人はアクセストークンの管理者、対象の利用者・失敗の理由・入力したアドレスは無い | ◯ | | | | | | | | |
| OU | OU-1.3 | └ 送り手の IP と User-Agent はログインの監査と同じ取り方（UA は 512 文字に切る）、トレースの ID は 32 桁の16進、時刻あり | ◯ | ◯ | | | | | | | |
| OU | OU-1.4 | └ ISSUED → REGISTRATION_COMPLETED（SUCCESS）→ REGISTRATION_FAILED（FAILURE・INVITATION_ALREADY_USED）の順 | | ◯ | | | | | | | |
| OU | OU-1.5 | └ 完了の行は操作した人なし・対象の利用者は新しい利用者・入力したアドレスなし | | ◯ | | | | | | | |
| OU | OU-1.6 | └ 失敗の行は操作した人も対象の利用者も無い | | ◯ | | | | | | | |
| OU | OU-1.7 | └ 一致しないトークンの失敗は INVITATION_NOT_FOUND で対象の招待なし | | ◯ | | | | | | | |
| OU | OU-1.8 | └ 監査の行は増えない | | | ◯ | | | | | | |
| OU | OU-1.9 | └ 置き換えでは新しい招待の ISSUED の1件だけ増え、古い招待には REPLACED などの行が足されない | | | | ◯ | | | | | |
| OU | OU-2 | **[追記の失敗]** | | | | | | | | | |
| OU | OU-2.1 | └ 応答は 201 のまま | | | | | ◯ | | | | |
| OU | OU-2.2 | └ 応答は 200 のまま | | | | | | ◯ | | | |
| OU | OU-2.3 | └ 応答は 204 のまま | | | | | | | ◯ | ◯ | |
| OU | OU-2.4 | └ 応答は 404 のまま | | | | | | | | | ◯ |
| OU | OU-2.5 | └ 監査の部品の ERROR が1件で、出来事の種類と対象の招待の ID を持つ | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.6 | └ ログにアドレスが出ない | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.7 | └ ログにトークンが出ない | | | | | | | | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationAuditIT#adminEvents`（一連の3つの操作を1列） [IT]
- C02: `InvitationAuditIT#registrationEvents`（一連の3つの完了を1列） [IT]
- C03: `InvitationAuditIT#notRecorded`（拒否・誤り・確かめ。8つの要求を1列） [IT]
- C04: `InvitationAuditIT#notRecorded`（置き換え） [IT]
- C05〜C09: `InvitationAuditWriteFailureIT#everyEventIsContained`（5つの出来事。ループの1回ごとに列を分けた） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 の「一致しないトークンの失敗は NOT_FOUND で対象の招待なし」と、登録の完了の表の C14〜C22（`RegistrationApiIT#rejectionsAreIdentical` の対象の招待を持たない数え）は重なる。C02 は行の全項目を見るため、片方の数えにまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C03 の「入力の誤りの完了で監査が増えない」は、登録の完了の表の C09 と同じ組。C03 は8つの拒否・誤りをまとめて見るため、C09 の監査の確かめは C03 にまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 決まり（監査ログに関わる変更は失敗の場合を含める）の裏付けのため、C05〜C09 は消す候補にしない。
- 操作した人・対象・結果を残す決まりは C01・C02 が受け持つ。

### 招待の行の排他の読み取り（InvitationLockQueriesImpl と上限切れ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C06 | C08 | C10 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** | | | | |
| IN | IN-1.1 | └ 断片の実装を直接呼ぶ（EntityManager は差し替え。3つのメソッド） | ◯ | | | |
| IN | IN-1.2 | └ 断片の実装（アドレスと状態で読む1つ） | | ◯ | | |
| IN | IN-1.4 | └ DB アクセス（実際の DB。3つの排他つきの読み取り） | | | ◯ | |
| IN | IN-1.5 | └ API の招待・送り直し・取り消し・登録の完了（実際の DB） | | | | ◯ |
| IN | IN-2 | **[読み取りの結果]** | | | | |
| IN | IN-2.6 | └ ほかの例外（一意の違反 23505） | ◯ | | | |
| IN | IN-2.8 | └ 0件 | | ◯ | | |
| IN | IN-2.9 | └ 別の接続が行を FOR UPDATE で持ち続ける | | | ◯ | ◯ |
| IN | IN-3 | **[ログの水準]** | | | | |
| IN | IN-3.1 | └ TRACE | | | | ◯ |
| OU | OU-1 | **[例外]** | | | | |
| OU | OU-1.1 | └ RowLockUnavailableException（原因なし・文に行の値なし・排他の種類 INVITATION_ROW） | | | ◯ | |
| OU | OU-1.2 | └ 同じ例外をそのまま投げる | ◯ | | | |
| OU | OU-1.3 | └ 約 3 秒（2.5〜9 秒）で失敗する | | | ◯ | |
| OU | OU-1.4 | └ 放した後は排他つきで読める | | | ◯ | |
| OU | OU-2 | **[問い合わせ]** | | | | |
| OU | OU-2.2 | └ アドレスは値の文字列で、状態と一緒に渡す | | ◯ | | |
| OU | OU-3 | **[応答]** | | | | |
| OU | OU-3.1 | └ 4つとも 500 INTERNAL_ERROR で、本文に秘密が出ない | | | | ◯ |
| OU | OU-4 | **[ログ]** | | | | |
| OU | OU-4.2 | └ 排他の WARN が4件（例外のクラスの名前だけ）、GlobalExceptionHandler の ERROR が要求ごとに1件で原因の連なりなし | | | | ◯ |
| OU | OU-4.3 | └ アドレス・トークン・ハッシュ・パスワード・表示名・管理者の資格・H2 の内部の例外名・`register#token` が出ない | | | | ◯ |
| OU | OU-4.4 | └ 追跡に業務処理の ENTER と EXCEPTION が出て、断片の実装の追跡は出ない | | | | ◯ |

#### 2. 列とテストの対応表
- C06: `InvitationLockQueriesImplTest#otherExceptionsPassThrough`（3つのメソッドを1列） [Unit]
- C08: `InvitationLockQueriesImplTest#emailParameter` [Unit]
- C10: `InvitationRepositoryIT#lockedReadsTimeOutWithValueFreeException` [IT]
- C13: `InvitationAdminApiIT.LockTimeout#traceLevel` [IT]（3巡目 伏せ字で足した。もとの C11 `InvitationSecretLeakIT.LockTimeout#traceLevel` を移した。C12 はもとの列の番号として変換メモで使っているため、C13 とした）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 と C09 は IN（PessimisticLockException）と OU-1.1 が重なる。C09 はログの確かめが主で、C02 の例外の確かめを含む。同じ Unit の層のため、C02 の ID で読む回は C09 にまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01〜C05（Unit）と C10（IT）は「上限切れで値の無い例外になる」が重なる。C10 は実際の H2 の上限（約 3 秒）で起こすため価値あり。
- 消した: C12（もとの `InvitationLockTimeoutLeakIT#infoLevel`。既定の INFO で同じ上限切れを起こす）（残す側は C11）。本体にログの水準で分かれる経路は無く、水準で変わるのは追跡の部品（`TraceAspect`）が TRACE のときに呼び出しを包んでログを足すことだけ（同じ例外をそのまま投げ直す）。C11 は INFO で出る行をすべて含む出力に同じ確かめ（OU-3.1・OU-4.2・OU-4.3）をする。C12 だけが見ていた「追跡の行が出ない」は既定の水準の確かめで、漏れの確かめではない。機能ごとの漏れの確かめは C11 で残る（3巡目 伏せ字で C13 へ移した）。
- 移した（3巡目 伏せ字）: C11（`InvitationSecretLeakIT.LockTimeout#traceLevel`）は `InvitationAdminApiIT` の組 `LockTimeout` の `#traceLevel`（C13）へ移した。`InvitationSecretLeakIT` を消したため。確かめ（4つとも 500 `INTERNAL_ERROR` で本文に秘密が無い、ログに秘密の値8つ・`MVStoreException`・`register#token` が無い、`INVITATION_ROW` の WARN が4件で `exceptionClass` があり `exception` が無い、`GlobalExceptionHandler` の ERROR が4件で原因の連なりが無い、業務処理の ENTER と EXCEPTION が出て `InvitationLockQueriesImpl#` が出ない）は変えていない。もとはクラス全体の設定で `cherry.mastersmith` を TRACE にしていたが、C13 は要求の間だけ TRACE にする（確かめる間の水準は同じ）。外側の準備（時計を決めた時刻にし、招待の行を消す）が先に走り、時計は `AuthApiTestConfig` の時計を使う（もとと違う。招待は有効期限の内のまま）。
- 消した（3巡目 層の重なり）: C01〜C05（`InvitationLockQueriesImplTest#lockFailuresAreReplaced`。5つの例外の種類×3つのメソッドの 15 件）・C07（`#readsWithLock`。3件）・C09（`#lockFailureIsLoggedWithoutValues`）と、それだけが ◯ を持っていた行 IN-1.3・IN-2.1〜IN-2.5・IN-2.7・IN-4・IN-4.1・OU-2.1・OU-4.1 は、C10（`InvitationRepositoryIT#lockedReadsTimeOutWithValueFreeException`。3つの排他つきの読み取りが、別の接続が行を持つ間は約 3 秒で原因の無い RowLockUnavailableException になり、放した後は読める）と C13（`InvitationAdminApiIT.LockTimeout#traceLevel`。招待・送り直し・取り消し・登録の完了が 500 で、`INVITATION_ROW` の WARN が要求ごとに1件で `exceptionClass` があり `exception` が無く、ログと応答に行の値が無い）に含まれる。例外の種類ごとの見分けは本体が共通の `RowLockFailures.isLockFailure` に任せ、5つの種類は common の `RowLockFailuresTest`（common.md の「RowLockFailures」の表）が確かめる。WARN のキーが排他の種類と例外のクラスの名前だけであることも、本体が共通の `RowLockFailures.warn` に任せ、`RowLockFailuresTest#warnDoesNotPassTheException` が確かめる。0件で空を返すことは、無い ID の送り直しと取り消し（送り直しの表の C08）と、一致しないトークン（登録の完了の表の C17）が確かめる。

### 招待の DB アクセスと表（InvitationRepositoryIT#reads・InvitationSchemaIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |
| IN | IN-1.2 | └ 招待中の行を1つ保存し、アドレス・ID・トークンのハッシュで読む（排他あり・なし） | ◯ |  |  |  |
| IN | IN-1.3 | └ エンティティを保存して読み直す |  | ◯ |  |  |
| IN | IN-1.4 | └ 同じアドレスの招待中を2つ保存し、取り消し・完了と状態を変える |  |  | ◯ |  |
| IN | IN-1.5 | └ 同じアドレスの終わった行3つと招待中1つ、知らない状態の行 |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ どの読み方でも見つかり、違うハッシュ・無い ID は空、取り消した後の招待中の検索は空 | ◯ |  |  |  |
| OU | OU-1.3 | └ 項目の値が保存どおり（状態 PENDING・送信の結果 PENDING・終わった時刻と完了の利用者なし）で、招待中のアドレスの列を DB が計算する |  | ◯ |  |  |
| OU | OU-1.4 | └ 2つ目の招待中は一意の違反（23505・制約の名前） |  |  | ◯ |  |
| OU | OU-1.5 | └ 取り消すと招待中のアドレスの列が空になり、同じアドレスの新しい招待中を保存できる |  |  | ◯ |  |
| OU | OU-1.6 | └ 完了すると COMPLETED と完了の利用者、完了の後の取り消しは IllegalStateException |  |  | ◯ |  |
| OU | OU-1.7 | └ 終わった行は同じアドレスでも並び、招待中のアドレスの列は空（招待中だけが値を持つ） |  |  |  | ◯ |
| OU | OU-1.8 | └ 知らない状態は検査の制約の違反（23513）で行が入らない |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationRepositoryIT#reads` [IT]
- C03: `InvitationSchemaIT#entityMatchesSchema` [IT]
- C04: `InvitationSchemaIT#stateChangesAndUniqueness`（一連の状態の変化を1列） [IT]
- C05: `InvitationSchemaIT#endedRowsMayRepeat` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 の「2つ目の招待中は一意の違反」と、招待の発行の表の同時の招待の列（`InvitationConcurrencyIT`）は同じ制約に頼る。C04 は制約そのもの、同時の招待は業務処理の読み替えを見るため、重複ではない。
- C02 の「移行が成功として記録される」は、ほかの機能の表の移行の確かめ（`docs/pcl/backend/common.md` など）と同じ形の可能性がある。[要確認: 移行の版ごとの確かめを1か所にまとめているテストがあるか]
- 消した（2巡目 段3）: C02（`InvitationSchemaIT#migrationApplied`。V8 の移行の履歴の行）。残す側は、すべての結合テストの起動（Flyway の移行と Hibernate の `validate`。`application.yaml` の `ddl-auto: validate`）と、同じ表の列・制約・エンティティの読み書きの列。移行が失敗すれば Flyway が起動を止め、移行が当たらなければ `validate` が表と列の不足で起動を止める。招待の表の C03〜C05 は残した。

## 代表の流れと構造

### 招待から登録・ログインまでの代表の流れ

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[内部DB]** | | |
| IN | IN-1.1 | └ H2 | ◯ | |
| IN | IN-1.2 | └ PostgreSQL | | ◯ |
| IN | IN-2 | **[流れ]** | | |
| IN | IN-2.1 | └ 管理者が招待 → 受け手でメールを受ける → トークンで確かめ → 完了 → 新しい利用者でログイン → 一覧 | ◯ | ◯ |
| OU | OU-1 | **[結果]** | | |
| OU | OU-1.1 | └ 招待は 201 | ◯ | ◯ |
| OU | OU-1.2 | └ 確かめはアドレスと言語だけ | ◯ | ◯ |
| OU | OU-1.3 | └ 完了は 204 | ◯ | ◯ |
| OU | OU-1.4 | └ ログインは 200 でアクセストークンが空でない | ◯ | ◯ |
| OU | OU-1.5 | └ 一覧の件数は 0（完了した招待は載らない） | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationFlowIT#endToEnd`（一連の流れのため1列） [IT]
- C02: `PgInvitationFlowIT#invitesVerifiesCompletesAndLogsIn`（同上） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01（IT）と C02（Pg-IT）は IN の流れと OU が同じ（層が違う）。Pg-IT は内部DB を PostgreSQL にした経路の決まりで必要なため、消す候補にしない。
- 重複候補: C01 と、登録の完了の表の C08（`RegistrationApiIT#completes`。完了・ログイン）とリンクの確かめの表の C06（`#verifyValid`）は、同じ H2 の IT の層で流れの一部が重なる。C01 は受け手のメールからトークンを取る代表の流れとして残し、C08・C06 は細部（Set-Cookie なし・403・DB の値・監査が増えない）を見るため、どれも残す価値あり。

### 招待の機能の境界（InvitationBoundaryArchitectureTest）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象のクラス]** | | | | | |
| IN | IN-1.1 | └ 招待の機能のクラス（テストを除く） | ◯ | ◯ | ◯ | | ◯ |
| IN | IN-1.2 | └ 招待の機能と監査の外のクラス | | | | ◯ | |
| IN | IN-1.3 | └ 監査の機能のクラス | | | | ◯ | |
| OU | OU-1 | **[決まり]** | | | | | |
| OU | OU-1.1 | └ auth・audit に依存しない | ◯ | | | | |
| OU | OU-1.2 | └ user の repository・web と user のエンティティに依存しない（user.service への依存が実際にあることも確かめる） | | ◯ | | | |
| OU | OU-1.4 | └ dsl・dslmanage・targetdb・access・appearance に依存しない | | | ◯ | | |
| OU | OU-1.5 | └ 招待の機能に依存するのは監査だけで、監査は招待の domain の出来事と LinkRejection だけに依存する | | | | ◯ | |
| OU | OU-1.6 | └ トランザクションの注釈を使わず、TransactionTemplate への依存は service の中だけ | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationBoundaryArchitectureTest#noAuthOrAudit` [Arch]
- C02: `InvitationBoundaryArchitectureTest#userOnlyThroughServiceAndValues` [Arch]
- C04: `InvitationBoundaryArchitectureTest#unrelatedFeatures` [Arch]
- C05: `InvitationBoundaryArchitectureTest#onlyAuditDependsOnEvents` [Arch]
- C06: `InvitationBoundaryArchitectureTest#transactionsOnlyInService` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した: C06 の「トランザクションの境界は service だけ」。全体の `ArchitectureTest#transactionsOnlyInService` は service の外のクラスとメソッドの `@Transactional`（Spring と jakarta）だけを禁じる。C06 は招待の機能の中では service の中の注釈も禁じ、`TransactionTemplate` を service に限るため、全体の規則に含まれない（消してよいのは全体の規則に完全に含まれる規則だけ）。
- C01 と C05 は「招待→audit の依存なし」と「audit→招待の出来事だけ」の向きの組で、重複ではない。
- 消した（2巡目 段3、依頼者の承認による）: C03（`InvitationBoundaryArchitectureTest#mailOnlyThroughServiceAndDomain`。invitation は mail の config・template・transport に依存しない）。`MailBoundaryArchitectureTest#onlyServiceAndDomainAreUsedFromOutside` は、mail の外のすべてのクラス（invitation を含む）を元にして同じ3つの先を禁じる（空を許す指定は、元が空でないため違反の判定に効かない）ため、同じ依存はその規則が禁じる（`docs/pcl/backend/architecture.md` の被依存の表の C07）。
