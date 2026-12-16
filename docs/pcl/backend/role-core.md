# ロール（role）の中核のテストの PCL

`backend/src/test/java/cherry/mastersmith/role/` の下の `domain/`・`postgres/`・`repository/`・`service/`・`store/`・`transfer/` のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません。`web/` などほかの下位パッケージは別のファイルです）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/role/domain/RoleNameTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/RoleNameKeyPropertyTest.java` | [Prop] |
| `backend/src/test/java/cherry/mastersmith/role/domain/RoleProblemTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/RoleAuditEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/RoleAuditDetailTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/PermissionTargetTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/PermissionTargetNameTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/PermissionTreeBuilderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/PermissionInheritanceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/PermissionInheritancePropertyTest.java` | [Prop] |
| `backend/src/test/java/cherry/mastersmith/role/domain/PermissionSnapshotTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/WorkRoleChooserTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/domain/WorkRoleResolutionPropertyTest.java` | [Prop] |
| `backend/src/test/java/cherry/mastersmith/role/repository/RoleRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/repository/RoleAssignmentRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/postgres/PgRoleFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/role/postgres/PgWorkRoleFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/ProblemTypeCatalogsTest.java` | [Unit]（段4で作った、機能をまたぐ問題の種類の表。もとの `RoleProblemTypesTest#bilingualWithoutValues` と `RoleProblemTypeCatalogTest` の2つのテストをまとめた。role の行だけをこの PCL に置く） |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleAdminServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleAdminQueryCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleDeleteCleanupIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleStoreTransactionsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleAssignmentServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleGroupDeletionGuardTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleGroupDeletionGuardIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/WorkRoleServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/EffectivePermissionResolverImplTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/EffectivePermissionQueryCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/EffectivePermissionConsistencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/PermissionInputsTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleTransferSlotTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleTransferServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleTransferBusyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleTransferStaleIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/service/RoleTransferAtomicityIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/store/RoleStoreConstraintIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/store/RoleStoreKeyGuardIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/store/WorkRoleSelectionMergeIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/store/WorkRoleSelectionStatementCountIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/store/RoleStoreTransferBatchIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/store/RoleStoreClassificationTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/store/WorkRoleSelectionFailureClassificationTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/transfer/TransferPlannerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/transfer/TransferFingerprintTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/transfer/RoleTransferWriterTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/transfer/RoleTransferReaderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/role/transfer/RoleTransferRoundTripPropertyTest.java` | [Prop] |

## 表の目次

- domain
  - RoleName（名前の検証: `RoleName.parse`）
  - RoleName（キーと同値: `key`・`sameAs`・`equals`）
  - RoleProblemTypes・RoleProblemTypeCatalog（問題の種類と拒否の理由）
  - RoleAuditEvent（ロールの操作の監査の出来事）
  - RoleAuditDetail（監査の detail の型）
  - PermissionTarget・PermissionSetting・MainPermission（対象の名前の組と値の組）
  - PermissionTargetName（対象の名前の検証）
  - PermissionTreeBuilder（権限の設定の木の1階層）
  - PermissionInheritance（継承の解決）
  - PermissionSnapshot（作業ロールの設定の写し）
  - WorkRoleChooser（有効な作業ロールの決め方）
- repository
  - RoleRepository・PermissionSettingRepository（ロールと権限の設定の表の読み取り）
  - RoleAssignmentRepository・WorkRoleSelectionRepository（割り当てと作業ロールの保存の読み取り）
- postgres
  - 内部DB を PostgreSQL にしたロールの管理と割り当ての代表の流れ（`/api/admin/roles`・`/api/admin/roles/{id}/assignments`）
  - 内部DB を PostgreSQL にした作業ロールの選択の代表の流れ（`/api/me/work-role`）
- service
  - RoleAdminService（作成・名前の変更）
  - RoleAdminService（削除）
  - RoleAdminService（権限の保存と消去）
  - RoleAdminService（一覧・詳細・木の読み取り）
  - RoleStoreTransactions（store を呼ぶ1つ目のトランザクションの入口）
  - RoleAssignmentService（割り当てと外し）
  - RoleAssignmentService（割り当ての読み取り）
  - RoleGroupDeletionGuard（group の削除を問う口の実装）
  - WorkRoleService（作業ロールの読み取りと切り替え）
  - EffectivePermissionResolverImpl（実効の権限の解決の口）
  - PermissionInputs（権限の保存と消去の入力の判定）
  - RoleTransferSlot（確かめと適用の入口）
  - RoleTransferService（確かめ・書き出し）
  - RoleTransferService（適用）
- store
  - RoleStore（ロールの排他・作成・名前の変更・権限の書き込み・削除）
  - RoleStore（割り当てと外し）
  - RoleStore（作業ロールの保存）
  - RoleStore（一括の反映の書き込み: `applyTransfer`）
  - RoleStoreClassifier（排他と書き込みの例外の区分）
- transfer
  - TransferPlanner・TransferPlan（変わる点の一覧）
  - TransferFingerprint・RoleTransferPayload（指紋と本文のハッシュ）
  - RoleTransferWriter（権限の YAML の書き出し）
  - RoleTransferReader（権限の YAML の木の検証）

## 重複候補の要約

- 表は 38 枚、列は 405 列。`重複候補` の記述は 79 件（「重複ではない」と判断したものを含む）。多くは Unit と IT・Prop の層の違いで、決まりで必要なテスト（性質ベース・Pg-IT・認証の失敗など）は「まとめる候補」にとどめた。
- 段3（重複を消す）で、下の 2 と、RoleTransferService（確かめ・書き出し）の C10（`RoleTransferStaleIT#dslRemovedAfterCheck` の後の確かめの1行）を消した。1 は消せる条件を満たさないため残した（C07 が更新の時刻を確かめない）。表から外した列は 2 列で、今は 38 枚の表・403 列。列の番号は振り直していない。
- 段4（重複をまとめる）で、下の 1 を消した（`WorkRoleSelectionStatementCountIT#statementCounts` に更新の時刻の確かめを足し、`RoleStoreKeyGuardIT#saveSelection` を消した。表から外した列は 1 列で、今は 38 枚の表・402 列）。ほかの「まとめる候補」は、共通の決まりのまとめ方に当たらないため、各表の変換メモに「残した（まとめない）」と理由を書いた（`RoleProblemTypes`・`RoleProblemTypeCatalog` の表と下の 5 は、後の担当が扱う）。
- 段4で、後の担当が問題の種類の表を扱った。機能をまたいで同じ形の確かめ（文言・一覧が `all()` と同じ・登録簿に重ならずに集まる）の3列をルートのパッケージの `ProblemTypeCatalogsTest` の role の行にまとめ、同じ一覧を2回登録したときの重なりの拒否（`RoleProblemTypeCatalogTest#duplicateIsRefused`）は common の `ProblemTypeRegistryTest` が同じ分岐を確かめるため消した（表から外した列は 1 列で、今は 38 枚の表・401 列）。3巡目 層の重なりで common の `ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails` を消したため、重なりの拒否は今は `ProblemTypeDuplicateStartupIT` が受け持つ（下の問題の種類の表の変換メモ）。
- 3巡目 伏せ字（本体の型ごとの `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にした）で、文字列の形・伏せ字の表明を消した。消したメソッドは `TransferPlannerTest#textHidesNames`（TransferPlanner の表の C05。表から外した列は 1 列で、今は 38 枚の表・400 列）。表明だけを消したのは、`AbstractEntityNameTest#valueSemantics`（RoleName の C07）・`PermissionTargetTest#settingValues`・`PermissionSnapshotTest#stringFormHasNoNames`（`#countsSettingRows` に名前を変えた）・`PermissionInputsTest#validTableScope`・`RoleAdminServiceTest#readings`・`RoleAssignmentServiceTest#assignmentList`・`RoleTransferServiceTest#check`・`#export`・`RoleTransferWriterTest#onlyColumns`・`RoleTransferReaderTest#allLevels`・`#positionsWithoutValues`・`#readerRefusals`・`TransferFingerprintTest#payload`。OU の ◯ を外すか、OU の記述から文字列の部分を外した（各表の変換メモ）。あわせて、`RoleStoreTransactionsIT#violationThenFailureEvent`（RoleStoreTransactions の表の C01）と `RoleStoreTransferBatchIT#limitsAndEmpty`（RoleStore（一括の反映の書き込み）の表の C05）の文字列の表明も消した（各表の変換メモ）。この PCL には機能ごとの `*SecretLeakIT` は無い（`RoleSecretLeakIT` は `docs/pcl/backend/role-web.md` の側）。
- 3巡目 層の重なりで、結合テストが同じ入力と結果を確かめている `role/service` の単体テストの 24 メソッド・35 列を消した（`RoleAdminServiceTest` の 10 件・`RoleAssignmentServiceTest` の 3 件・`RoleTransferServiceTest` の 2 件・`WorkRoleServiceTest` の 4 件・`EffectivePermissionResolverImplTest` の 1 件・`RoleGroupDeletionGuardTest` の 2 件・`RoleTransferSlotTest` の 2 件。今は 38 枚の表・365 列で、前は 400 列）。調べの報告で消す区分だったもののうち、結合テストが同じ結果を表明していないメソッド（23 件。監査の行の項目・出来事を出さないこと・待ち合わせの点の位置と通らないこと・読まない問い合わせ・入口を放さないことなど）は残し、調べの報告でクラスごと消す区分だった4つのクラスも一部が残った。対応は各表の変換メモの「消した（3巡目 層の重なり）」「残した（3巡目 層の重なり）」に書いた。上と下の項目の列の番号と件数は、この整理の前のもの。
- 同じ層で IN・OU がほぼ同じで、整理の効果がはっきりしているもの:
  1. `RoleStoreKeyGuardIT#saveSelection` と `WorkRoleSelectionStatementCountIT#statementCounts`（RoleStore（作業ロールの保存）の C01・C07）。C07 が C01 を含む（文の数も確かめる） → C01 は消す候補。段3で確かめたところ、C07 はロールだけを読み直し、2回目の保存で更新の時刻（`updated_at`）が後の値になることを確かめないため、C01 を残した。段4で、C07 に行が1件で後の側のロールと更新の時刻が残ることの確かめを足し、C01 を消した。
  2. `RoleStoreKeyGuardIT#foreignKeys` の作業ロールの保存の1件と `WorkRoleSelectionStatementCountIT#foreignKeyViolationIsReferenced`（同じ表の C03・C08）。どちらも H2 の IT で「無い利用者 → Referenced（USER）」 → 段3で C03 を消した。
  3. `RoleStoreKeyGuardIT#selectionWaitTimesOut` と `WorkRoleSelectionMergeIT#waitTimeoutIsBusyAndTheTransactionStaysUsable`（同じ表の C02・C06）。未確定の挿入を上限まで持たれて Busy・行 0 → 1つにまとめる候補。段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。C02 は WARN を、C06 は同じトランザクションが使い続けられることを確かめ、どちらも他方に含まれない。
  4. `RoleTransferBusyIT#slotIsReleasedAfterAnException` と `RoleTransferAtomicityIT#failureRollsBackEverything`（RoleTransferService（適用）の C16・C22）。同じトリガーで適用を失敗させ、C22 も入口が放されることを確かめる → C16 は C22 にまとめる候補。段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。クラスの文脈も違う（C16 は待ち合わせの口を取り込む）。
  5. `RoleProblemTypesTest#rejectionToProblemType`（使い回す code を重ねない部分）と `RoleProblemTypeCatalogTest#returnsAll`（RoleProblemTypes の C03・C07） → まとめる候補。段4で、後者を機能をまたぐ表（`ProblemTypeCatalogsTest`）の role の行にまとめた（問題の種類の表の変換メモを参照）。前者は role に固有の写しの確かめとして残した。
- そのほかの目立つもの: `RoleTransferWriterTest#longestNamesStayWithinTheLineLimit` と `#longestEscapedNamesAreReadable`（同じ IN・OU で逃がし方だけ違う）、`RoleAdminServiceTest#delete` の外部キーの違反と `#deleteInUseByGroupsAndAfterViolation` の数え直し（後者が前者を含む）、`RoleStoreClassificationTest#lockTimeoutWarnsOnce` と `WorkRoleSelectionFailureClassificationTest#h2TimeoutIsBusy`（同じ例外の形と入口）、`RoleTransferWriterTest#quotedNames`（37 の引数）と `RoleTransferRoundTripPropertyTest#roundTrip`（同じ特別な名前を含む）。段4でも残した（まとめない）: 各表の変換メモのとおり（2つの書き出しのテストは IN と OU が違い、ほかは片方を消す形か性質ベースのテストとの重なりで、共通の決まりの 4 に当たる）。
- Unit と IT の同じ組（IT に実際の DB の価値があるもの）: RoleAdminService の削除（`RoleAdminServiceTest#deleteInUse` と `RoleDeleteCleanupIT#inUse`）、RoleGroupDeletionGuard（`RoleGroupDeletionGuardTest#allowed`・`#blocked` と `RoleGroupDeletionGuardIT#countsTheRealTable`）、実効の権限（`EffectivePermissionResolverImplTest#resolveNone` と `EffectivePermissionConsistencyIT` の (d)(e)(f)）、一括の反映（`RoleTransferServiceTest#busySlot`・`#dslAbsent` と `RoleTransferBusyIT`・`RoleTransferStaleIT`）。段4でも残した（まとめない）: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。3巡目 層の重なりで、このうち `RoleAdminServiceTest#deleteInUse` と `RoleGroupDeletionGuardTest#allowed`・`#blocked` を消した（IT の側に含まれる。各表の変換メモの「消した（3巡目 層の重なり）」）。
- 性質ベースのテストと Unit の同じ組（まとめる候補）: RoleName（見えない文字だけ・大文字と小文字・全角）、PermissionInheritance（補助権限の独立・カラムの補助権限）、WorkRoleChooser（保存か最小の ID）、TransferPlanner（同じ設定は空の計画）。段4でも残した（まとめない）: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- Pg-IT（`PgRoleFlowIT`・`PgWorkRoleFlowIT`）は H2 の API の結合テスト（role の web の PCL）と同じ組だが、決まりで必要なため整理の対象にしない。

---

## domain

### RoleName（名前の検証: `RoleName.parse`）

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
| IN | IN-1.7 | └ 材料の文字（ASCII・全角・日本語・サロゲート・空白・制御文字・書式文字）をランダムに並べたもの | | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | | | ◯ | |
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
- C01: `RoleNameTest#lengthBoundaryInCodePoints`（ASCII 64 文字） [Unit]
- C02: `RoleNameTest#lengthBoundaryInCodePoints`（ASCII 65 文字） [Unit]
- C03: `RoleNameTest#lengthBoundaryInCodePoints`（サロゲートペア 64 文字） [Unit]
- C04: `RoleNameTest#lengthBoundaryInCodePoints`（サロゲートペア 65 文字） [Unit]
- C05: `RoleNameTest#lengthBoundaryInCodePoints`（日本語1文字＋サロゲートペア 63 文字） [Unit]
- C06: `RoleNameTest#lengthAfterTrimming` [Unit] — 前後の空白を除くと 64 になる名前
- C07: `RoleNameTest#trimming`（前後の空白の3件） [Unit]
- C08: `RoleNameTest#trimming`（内側の空白の1件） [Unit]
- C09: `RoleNameTest#blankNames`（null） [Unit]
- C10: `RoleNameTest#blankNames`（空文字） [Unit]
- C11: `RoleNameTest#blankNames`（空白だけの3件） [Unit]
- C12: `RoleNameTest#invisibleOnlyNames`（書式文字だけの4つの引数） [Unit] — 同じ IN の行に当たる引数の組を1列にまとめた
- C13: `RoleNameTest#invisibleOnlyNames`（書式文字と空白の混在の3つの引数） [Unit] — 同上
- C14: `RoleNameTest#formatCharacterWithVisibleCharacter` [Unit]
- C15: `RoleNameTest#invisibleCheckOrder`（書式文字 65 個） [Unit]
- C16: `RoleNameTest#invisibleCheckOrder`（書式文字の間に BEL） [Unit]
- C17: `RoleNameTest#invisibleCheckOrder`（書式文字 64 個） [Unit]
- C18: `RoleNameTest#controlCharacters`（7 つの引数） [Unit] — 制御文字の種類だけが違い、同じ IN・OU の行に当たるため1列にまとめた
- C19: `RoleNameTest#reasonOrder`（BEL 65 個） [Unit]
- C20: `RoleNameTest#reasonOrder`（ASCII＋末尾の BEL） [Unit]
- C21: `RoleNameKeyPropertyTest#acceptedNamesAreNormalized` [Prop]
- C22: `RoleNameKeyPropertyTest#acceptanceMatchesTheRules` [Prop]
- C23: `RoleNameKeyPropertyTest#invisibleOnlyNamesAreBlank`（見えない文字だけの部分） [Prop]
- C24: `RoleNameKeyPropertyTest#invisibleOnlyNamesAreBlank`（見える文字を1つ差し込んだ部分） [Prop]
- C25: `RoleNameKeyPropertyTest#parsingIsIdempotent` [Prop]
- C26: `RoleNameKeyPropertyTest#valuesFitIntoTheColumns` [Prop] — サロゲートペア・ロケールで膨らむ文字・ASCII・日本語の材料

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C12・C13（Unit）と C23（Prop）は「見えない文字だけ → INVALID_BLANK」の同じ組。性質ベースのテストは決まりで必要なため、Unit 側を代表例として残すかをまとめる候補（消す候補ではない）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C14（Unit）と C24（Prop）は「書式文字に見える文字が並ぶと受理」で同じ OU。C14 は値が保たれることも確かめるため、価値の差がある。
- 重複候補: C03（Unit）と C26（Prop）は「サロゲートペアで 64 のとき UTF-16 で 128 に収まる」が重なる。C26 はキーの長さも確かめる。
- 重複候補: C21・C22（Prop）は C01〜C20 の判定を一般化したもの。Unit 側は境界と理由の順の具体例として価値がある。
- C18 の7つの引数（改行・タブ・CR・NUL・BEL・DEL・U+2028）は、引数ごとに列を分けると同じ IN・OU の列が7つ並ぶため1列にした。
- C15・C16・C17・C19・C20 は理由の判定の順（空白 → 長さ → 制御文字 → 見えない文字だけ）を確かめる。C15 と C02 は理由が同じだが入力の種類が違う。
- まとめた（2巡目 段3）: `RoleNameTest`（Unit）と `RoleNameKeyPropertyTest`（Prop）の確かめは、group の `GroupNameTest`・`GroupNamePropertyTest` と型の名前のほかは同じ写しだったため、確かめの本体を共通の抽象テスト（`role/testsupport/AbstractEntityNameTest`・`AbstractEntityNamePropertyTest`。型ごとの口は `role/testsupport/EntityNameType`）に寄せ、`RoleNameTest`・`RoleNameKeyPropertyTest` はこのクラスの名前の値の型を渡して同じ確かめを流す形にした。本体の名前の値の型は変えていない。テストのメソッドの名前・説明文・入力の値・表明は抽象テストにそのまま残し、両方の型で流す（性質ベースのテストも両方の型で残す）ため、この表の列と対応表はそのまま。

### RoleName（キーと同値: `key`・`sameAs`・`equals`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[比べる名前の組]** | | | | | | | | | | |
| IN | IN-1.1 | └ ASCII の大文字と小文字だけが違う | ◯ | | | | | ◯ | | | | |
| IN | IN-1.2 | └ 前後の空白だけが違う | ◯ | | | | ◯ | | ◯ | | | |
| IN | IN-1.3 | └ 全角の英字と半角の英字 | | ◯ | | | | | | | | ◯ |
| IN | IN-1.4 | └ 日本語の名前 | | | ◯ | | | | ◯ | ◯ | | |
| IN | IN-1.5 | └ ロケールで小文字が変わる文字（I・İ） | | | | ◯ | | | | | | |
| IN | IN-1.6 | └ 中身が違う名前 | | | | | | | | ◯ | | |
| IN | IN-1.7 | └ 大文字と小文字だけが違う（全角・日本語・サロゲートを含むランダム） | | | | | | | | | ◯ | |
| IN | IN-2 | **[操作]** | | | | | | | | | | |
| IN | IN-2.1 | └ `key()` | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ |
| IN | IN-2.2 | └ `sameAs(文字列)` | | | | | ◯ | ◯ | | | | |
| IN | IN-2.3 | └ `equals`・`hashCode` | | | | | | | ◯ | ◯ | | |
| OU | OU-1 | **[キー]** | | | | | | | | | | |
| OU | OU-1.1 | └ 同じキーになる | ◯ | | | | | | | | ◯ | |
| OU | OU-1.2 | └ 違うキーになる | | ◯ | | | | | | | | ◯ |
| OU | OU-1.3 | └ ロケールに依らない小文字になる | | | | ◯ | | | | | | |
| OU | OU-1.4 | └ 日本語はそのままキーになる | | | ◯ | | | | | | | |
| OU | OU-2 | **[sameAs]** | | | | | | | | | | |
| OU | OU-2.1 | └ 文字どおり同じ（前後の空白を除いて）なら true | | | | | ◯ | | | | | |
| OU | OU-2.2 | └ 大文字と小文字だけの違いは false（名前の変更として扱う） | | | | | | ◯ | | | | |
| OU | OU-3 | **[同値]** | | | | | | | | | | |
| OU | OU-3.1 | └ 等しく、hashCode も同じ | | | | | | | ◯ | | | |
| OU | OU-3.2 | └ 等しくない | | | | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01: `RoleNameTest#keyIgnoresCaseOnly`（ASCII の大文字・小文字・前後の空白） [Unit]
- C02: `RoleNameTest#keyIgnoresCaseOnly`（全角の英字） [Unit]
- C03: `RoleNameTest#keyIgnoresCaseOnly`（日本語） [Unit]
- C04: `RoleNameTest#keyIsLocaleIndependent` [Unit]
- C05: `RoleNameTest#sameAs`（同じ文字・前後の空白だけ違う） [Unit]
- C06: `RoleNameTest#sameAs`（大文字だけ違う） [Unit]
- C07: `RoleNameTest#valueSemantics`（等しい） [Unit]
- C08: `RoleNameTest#valueSemantics`（等しくない） [Unit]
- C09: `RoleNameKeyPropertyTest#caseOnlyDifferenceSharesTheKey` [Prop]
- C10: `RoleNameKeyPropertyTest#fullWidthIsAnotherKey` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01（Unit）と C09（Prop）は「大文字と小文字だけの違いは同じキー」。C09 は日本語・全角・サロゲートも含めて一般化している。性質ベースのテストは決まりで必要なため、まとめる候補（Unit 側を代表例に絞る）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C02（Unit）と C10（Prop）は「全角と半角は違うキー」で同じ組。上と同じ扱い。
- まとめた（2巡目 段3）: `RoleNameTest`（Unit）と `RoleNameKeyPropertyTest`（Prop）の確かめは、group の `GroupNameTest`・`GroupNamePropertyTest` と型の名前のほかは同じ写しだったため、確かめの本体を共通の抽象テスト（`role/testsupport/AbstractEntityNameTest`・`AbstractEntityNamePropertyTest`。型ごとの口は `role/testsupport/EntityNameType`）に寄せ、`RoleNameTest`・`RoleNameKeyPropertyTest` はこのクラスの名前の値の型を渡して同じ確かめを流す形にした。本体の名前の値の型は変えていない。テストのメソッドの名前・説明文・入力の値・表明は抽象テストにそのまま残し、両方の型で流す（性質ベースのテストも両方の型で残す）ため、この表の列と対応表はそのまま。ロールだけにある性質（全角は別の鍵。C10 `RoleNameKeyPropertyTest#fullWidthIsAnotherKey`）は `RoleNameKeyPropertyTest` に残した。
- 消した（3巡目 伏せ字）: C07 の OU-3.3（toString は値）。本体の `RoleName` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、共通の抽象テスト `role/testsupport/AbstractEntityNameTest#valueSemantics` から文字列の表明を消した（`@DisplayName` から「and the string form is the value」を外した）。IN-2.3 から `toString` を外した。同じ抽象テストを使う group の `GroupNameTest` も同じく変わる（`docs/pcl/backend/group.md` の側）。

### RoleProblemTypes・RoleProblemTypeCatalog（問題の種類と拒否の理由）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `RoleProblemTypes.all()` の一覧 | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `RoleRejection` の各値を `RoleProblemTypes.of` に渡す |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ `RoleProblemTypes.of(null)` |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ `RoleRejection` の各値の `auditFailure()` |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 各問題の種類の文言（タイトル・説明・解決策） |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ `RoleProblemTypeCatalog` の一覧（機能をまたぐ表の role の行） |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 共通とすべての機能の一覧（アプリの起動時と同じ。UserAccount・GroupManagement を含む）と一緒に登録簿へ登録 |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[code と状態コード]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ROLE_NOT_FOUND は 404 | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ROLE_TRANSFER_INVALID は 400 | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ そのほかの 8 種は 409 | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 一覧の並びが固定（10 種） | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[拒否から問題の種類]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 拒否ごとに1つの種類で、重ならない |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 利用者・グループの不在は user・group の定義を使い回し、role の一覧に重ねて定義しない |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ ROLE_BUSY・ROLE_TRANSFER_INVALID は拒否に当たらない |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ NullPointerException |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[監査の失敗の理由]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 拒否ごとに1つの理由に写る |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 監査の失敗の理由の全値と1対1 |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[文言]** |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 日本語と英語があり空でない |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 差し込みの印（`{`・`%s`・`@`）を含まない |  |  |  |  |  | ◯ |  |  |
| OU | OU-5 | **[一覧と登録簿]** |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 一覧は `RoleProblemTypes.all()` と同じ |  |  |  |  |  |  | ◯ |  |
| OU | OU-5.4 | └ 一覧に共通の code やほかの機能の code（VALIDATION_FAILED・USER_NOT_FOUND・GROUP_NOT_FOUND・GROUP_BUSY を含む）が無い（登録簿が重なりで例外にならない） |  |  |  |  |  |  |  | ◯ |
| OU | OU-5.2 | └ 登録簿で role の 10 種（ROLE_BUSY・DSL_NOT_APPLIED を含む）を code と slug から引ける |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleProblemTypesTest#codeAndStatus` [Unit]
- C02: `RoleProblemTypesTest#rejectionToProblemType`（写像と重なりなし） [Unit]
- C03: `RoleProblemTypesTest#rejectionToProblemType`（使い回す code） [Unit]
- C04: `RoleProblemTypesTest#rejectionToProblemType`（null） [Unit]
- C05: `RoleProblemTypesTest#rejectionToAuditFailure` [Unit]
- C06: `ProblemTypeCatalogsTest#textsInBothLanguages`（role） [Unit]
- C07: `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（role） [Unit]
- C08: `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（role） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03（使い回す code を role の一覧に重ねない）と C07（一覧が USER_NOT_FOUND・GROUP_NOT_FOUND を含まない）は、確かめる中身がほぼ同じ。対象のクラスが違う（`RoleProblemTypes.all()` と `RoleProblemTypeCatalog`）ため、C07 が `all()` と同じであることを確かめている限り、C03 の否定の確かめは C07 にまとめられる候補。 段4の理由: C03 は拒否の理由の写しのテストの中の表明で、外して絞る形は確かめる中身が減るため。段4の後は、一覧に共通やほかの機能の code が無いことは C08（OU-5.4）で、一覧が `all()` と同じことは C07 で確かめる。
- 消した: C09（`RoleProblemTypeCatalogTest#duplicateIsRefused`）と、それだけが ◯ を持っていた行 IN-1.8（同じ一覧を2回登録）・OU-5.3（IllegalStateException（重なった code を含む文））（残す側は `ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails`（common.md の登録簿の表））。C09 の重なりの検査は登録簿（common）の振る舞いで、本体の `ProblemTypeRegistry` は、どの一覧の種類でも同じ `putIfAbsent` の分岐で code と slug の重なりを集めて IllegalStateException を投げ、重なった値を示す。同じ一覧を2回渡すと code と slug の両方が重なり、残す側も code と slug の両方が重なる入力で同じ分岐を通り、例外の型と重なった値の名指しを確かめる（段4の依頼で「重複の登録を拒む」は common の側が受け持つと挙げられたもの）。3巡目 層の重なりで、残す側だった `ProblemTypeRegistryTest#duplicateCodeFails`・`#duplicateSlugFails` を消した。今は `ProblemTypeDuplicateStartupIT#duplicateCodeStopsStartup`・`#duplicateSlugStopsStartup`（common.md の登録簿の表の C08・C09）が受け持つ。どちらも、起動の時に重なる code（2つの一覧が同じ code を持つときは slug も重なる）で起動が止まり、根の原因が IllegalStateException で、重なった code（と slug）を名指しすることを確かめる。
- まとめた: 段4で、機能ごとに同じ形だった C06（文言）・C07（一覧が `all()` と同じ）・C08（登録簿に重ならずに集まる）を、ルートのパッケージの `ProblemTypeCatalogsTest` の3つの表（`@ParameterizedTest`。access・auth・businessdata・group・role・user・useradmin の一覧を引数の組にした）の role の行にまとめた。C07 が見ていた「共通の code を含まない」は C08 の行（OU-5.4）に移し、C08 は共通・UserAccount・GroupManagement・RoleManagement の4つの一覧ではなく、アプリの起動時と同じすべての一覧を集めた登録簿で、role の 10 種を code と slug で引ける形になった。流れるケースの数は、C09 を消した1つのほかは変わらない。code と状態コードの組（C01）と拒否の理由の写し（C02〜C05）は role に固有の確かめとして `RoleProblemTypesTest` に残した。

### RoleAuditEvent（ロールの操作の監査の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作と結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成の成功 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 削除の失敗（ロールなし） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 作成の失敗（名前の重なり） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 割り当ての成功（グループへ） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 割り当ての失敗（利用者なし） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 作業ロールの切り替えの成功 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ 作業ロールの切り替えの失敗（割り当て外のロール） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 一括の反映（成功・古い取り込み） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[食い違う組み合わせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功なのに失敗の理由あり |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 成功なのに detail なし |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 成功なのに対象のロールなし |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ ロールなしの失敗に detail あり |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 変更なしの失敗に detail なし |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 一括の反映に対象のロールあり |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.7 | └ 一括の反映に名前の detail |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ 一括の反映に detail なし（null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.9 | └ 割り当て外の切り替えの失敗に detail あり |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[型の項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 出来事の record の項目の名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[出来事の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 成功・失敗の理由が null・対象のロール・要求元（IP・UA・トレース）を持つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 対象の利用者・グループは null | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 失敗で detail は null |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 作成の重なりでは対象のロールの ID が null |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ グループへの割り当てでは対象のグループを持ち、利用者は null |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 利用者なしの失敗で求められた利用者の ID と理由を持つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 切り替えでは操作した人と対象の利用者が同じ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.8 | └ 一括の反映は APPLY_TRANSFER で、対象のロール・利用者・グループなし、detail を持つ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.9 | └ 古い取り込みは失敗で ROLE_TRANSFER_STALE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.10 | └ 割り当て外の切り替えは求められたロールの ID を持ち detail なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[拒否]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ IllegalArgumentException |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |
| OU | OU-2.2 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[個人の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ メールアドレス・表示名・パスワード・トークンの項目を持たない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAuditEventTest#success` [Unit]
- C02: `RoleAuditEventTest#failures`（ロールなし） [Unit]
- C03: `RoleAuditEventTest#failures`（名前の重なり） [Unit]
- C04: `RoleAuditEventTest#invariants`（1件目） [Unit]
- C05: `RoleAuditEventTest#invariants`（2件目） [Unit]
- C06: `RoleAuditEventTest#invariants`（3件目） [Unit]
- C07: `RoleAuditEventTest#invariants`（4件目） [Unit]
- C08: `RoleAuditEventTest#invariants`（5件目） [Unit]
- C09: `RoleAuditEventTest#noPersonalValues` [Unit]
- C10: `RoleAuditEventTest#targetsOfB5`（グループへの割り当て） [Unit]
- C11: `RoleAuditEventTest#targetsOfB5`（利用者なし） [Unit]
- C12: `RoleAuditEventTest#targetsOfB5`（切り替え） [Unit]
- C13: `RoleAuditEventTest#transferApplied`（成功と古い取り込み） [Unit]
- C14: `RoleAuditEventTest#transferApplied`（対象のロールあり） [Unit]
- C15: `RoleAuditEventTest#transferApplied`（名前の detail） [Unit]
- C16: `RoleAuditEventTest#transferApplied`（detail なし） [Unit]
- C17: `RoleAuditEventTest#notAssigned`（正しい形） [Unit]
- C18: `RoleAuditEventTest#notAssigned`（detail あり） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: このファイルの中では同じ IN・OU の組は無い。C07 と C18 は「失敗の理由ごとに detail の有無が決まる」決まりの別の理由の例。
- 監査の出来事が実際に書かれることは service の表（RoleAdminService・RoleAssignmentService など）で確かめる。

### RoleAuditDetail（監査の detail の型）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[detail の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 権限の変更（PermissionChanges・Summary） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 使われているロール（InUse） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 名前の変更（Rename） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 権限の変更の1件（PermissionChange） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 割り当て（Assignment） |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 一括の反映（Transfer・TransferSummary） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 一括の反映の1ロール（TransferRole） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 作業ロールの切り替え（WorkRoleSwitch） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 上限より多い件数で要約（変更 30 件を 20 件・ロール 60 件を 50 件） | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 件数より大きい上限で要約 |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 上限 0 で要約 |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 負の上限で要約 |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 渡した一覧を後で変える |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 件数と一覧の数が食い違う要約を作る |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.7 | └ 負の件数 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 必須の項目が null |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.9 | └ 正しい値（利用者へ・グループへ・作成・読み込み前・初回の切り替え・書き直し） |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.10 | └ 作成なのに ID あり・置き換えなのに ID なし |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 変更なしの置き換えで DSL に無い件数が変更の件数を超える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.12 | └ 前のロールの ID と名前の片方だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 要約は全体の件数と先頭から上限までの件数を順に持つ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一括の反映の要約はファイルのハッシュ・指紋を持つ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 上限が大きいと全件・0 なら空 |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |
| OU | OU-1.5 | └ NullPointerException |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.6 | └ 一覧を写して持ち、元の変更に影響されない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 値を保つ（グループ名はグループのときだけ・作成は ID なし・読み込み前はハッシュなし） |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ record の項目の並びが決まった形（個人の値を持たない） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAuditDetailTest#summarize`（30 件を 20 件） [Unit]
- C02: `RoleAuditDetailTest#summarize`（50・0） [Unit]
- C03: `RoleAuditDetailTest#summarize`（-1） [Unit]
- C04: `RoleAuditDetailTest#invariants`（写し） [Unit]
- C05: `RoleAuditDetailTest#invariants`（件数の食い違い） [Unit]
- C06: `RoleAuditDetailTest#invariants`（InUse の負の件数） [Unit]
- C07: `RoleAuditDetailTest#invariants`（Rename・PermissionChange の null） [Unit]
- C08: `RoleAuditDetailTest#assignment`（正しい形と項目の並び） [Unit]
- C09: `RoleAuditDetailTest#assignment`（ロール名 null） [Unit]
- C10: `RoleAuditDetailTest#transferSummary`（60 件を 50 件） [Unit]
- C11: `RoleAuditDetailTest#transferSummary`（100・0） [Unit]
- C12: `RoleAuditDetailTest#transferSummary`（-1） [Unit]
- C13: `RoleAuditDetailTest#transferInvariants`（作成・読み込み前） [Unit]
- C14: `RoleAuditDetailTest#transferInvariants`（ID の有無） [Unit]
- C15: `RoleAuditDetailTest#transferInvariants`（負の件数） [Unit]
- C16: `RoleAuditDetailTest#transferInvariants`（DSL に無い件数） [Unit]
- C17: `RoleAuditDetailTest#transferInvariants`（名前・指紋の null） [Unit]
- C18: `RoleAuditDetailTest#transferInvariants`（要約の件数の食い違い） [Unit]
- C19: `RoleAuditDetailTest#transferInvariants`（項目の並び） [Unit]
- C20: `RoleAuditDetailTest#workRoleSwitch`（初回・書き直し） [Unit]
- C21: `RoleAuditDetailTest#workRoleSwitch`（片方だけ） [Unit]
- C22: `RoleAuditDetailTest#workRoleSwitch`（すべて null） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C03 と C10〜C12 は、要約の決まり（上限で切る・0 は空・負は拒否）を権限の変更と一括の反映の2つの型で同じ形に確かめている。型が別のため消す候補ではないが、要約の部分が共通の実装ならまとめる候補 [要確認: 2つの summarize が共通の実装か]。 段4の理由: 型の違う2つの detail の要約を確かめるテストで、データだけが違う同じ形のテスト（共通の決まりの 1）に当たらない。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C05 と C18 も同じ形（件数と一覧の数の食い違いの拒否）を2つの要約の型で確かめる。

### PermissionTarget・PermissionSetting・MainPermission（対象の名前の組と値の組）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマ・テーブル・カラムの対象を作る | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 保存の形（空文字）から読み直す | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ スキーマ名が空・null、テーブル名が空、テーブルなしのカラム |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 値の組（何も無い・補助権限だけ） |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 何も無い値で設定を作る |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ カラムの設定に補助権限 |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ テーブルの設定を新しい値で更新 |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 主権限の名前（大文字・小文字・知らない名前・null） |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 階層が名前の数に従う | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 保存の形では無い階層を空文字にし、読み直すと同じ対象 | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ IllegalArgumentException |  | ◯ |  | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ 何も無い値は空・補助権限の有無を判定できる |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 値と更新の時刻が変わる |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ 大文字のちょうどの名前だけ読み、ほかは空 |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PermissionTargetTest#levelsAndStoredForm` [Unit]
- C02: `PermissionTargetTest#invalidShapes`（4件） [Unit]
- C03: `PermissionTargetTest#settingValues`（値の組） [Unit]
- C04: `PermissionTargetTest#settingValues`（何も無い値） [Unit]
- C05: `PermissionTargetTest#settingValues`（カラムに補助権限） [Unit]
- C06: `PermissionTargetTest#settingValues`（更新） [Unit]
- C07: `PermissionTargetTest#mainPermissionNames` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。保存の形の読み書きが DB で成り立つことは repository の表で確かめる。
- 直した（3巡目 伏せ字）: C06 の OU-1.5 から「文字列の形に名前を出さず階層を出す」を外した。本体の `PermissionSetting` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、文字列の表明を消した。

### PermissionTargetName（対象の名前の検証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 128 コードポイント（ASCII・サロゲートペア） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 129 コードポイント（ASCII・サロゲートペア） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ null・空文字 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 空白だけ・前後の空白 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 制御文字・行の区切り（改行・タブ・NUL・DEL・U+2028 など 6 種） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 記号・点・パーセント・書式文字 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[対象（スキーマからカラムの順）]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ すべて正しい |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ スキーマに制御文字 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ テーブルが長すぎる |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ カラムに制御文字 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 問題なし（空） | ◯ |  |  | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ TOO_LONG |  | ◯ |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ BLANK |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ CONTROL_CHARACTER |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |
| OU | OU-1.5 | └ 空白はトリムせず名前として数える |  |  |  | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `PermissionTargetNameTest#lengthBoundary`（128） [Unit]
- C02: `PermissionTargetNameTest#lengthBoundary`（129） [Unit]
- C03: `PermissionTargetNameTest#blankAndSpaces`（null・空） [Unit]
- C04: `PermissionTargetNameTest#blankAndSpaces`（空白） [Unit]
- C05: `PermissionTargetNameTest#controlCharacters`（6つの引数） [Unit] — 同じ IN・OU のため1列にまとめた
- C06: `PermissionTargetNameTest#symbolsAreAccepted` [Unit]
- C07: `PermissionTargetNameTest#targetNames`（正しい） [Unit]
- C08: `PermissionTargetNameTest#targetNames`（スキーマ） [Unit]
- C09: `PermissionTargetNameTest#targetNames`（テーブル） [Unit]
- C10: `PermissionTargetNameTest#targetNames`（カラム） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C08〜C10 は対象の各階層に名前の検証が届くことの確かめで、C02・C05 とは入口（対象の型）が違う。
- RoleName（ロールの名前）とは決まりが違う（トリムしない・上限 128・書式文字だけでも受理）ため、別の表にした。

### PermissionTreeBuilder（権限の設定の木の1階層）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[階層]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマ | ◯ | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ テーブル |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.3 | └ カラム |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[設定と DSL]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DSL にあり設定なし | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ DSL にあり明示の設定あり | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 設定だけにある名前（今の DSL に無い） | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 今の DSL に無い名前の下にさらに設定がある | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 上の階層の値あり（継承） |  |  | ◯ | ◯ |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 明示の NONE |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ DSL に無いスキーマの下のテーブル |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 大文字と小文字だけ違う名前 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[並べ替えと判定の関数]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ コードポイント順の比較（補助平面の文字を含む） |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.2 | └ `inCurrentDsl` の判定（ある・大小違い・別のスキーマ・ない） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[並び]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ DSL の順、その後に設定だけの名前をコードポイント順 | ◯ |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-1.2 | └ 補助平面の文字は最後 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[節の値]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 今の DSL にあるかの印 | ◯ |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ DSL にある節は表示名を持ち、無い節は表示名なし | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 子の有無（DSL にある・下に設定がある） | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 明示の値・実効の値・継承元（DEFAULT・EXPLICIT・SCHEMA・TABLE） |  | ◯ | ◯ |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ 今の DSL に無い節は明示の値を保ちつつ実効は NONE・DEFAULT |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ メニューの印（テーブルで実効の主権限が NONE でないとき） |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.7 | └ スキーマ・カラムはメニューに出ない・カラムは子なし |  | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-2.8 | └ カラムの補助権限はテーブルの値を継ぐ |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.9 | └ 名前は大文字と小文字を区別して照らす |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[判定]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `inCurrentDsl` は大文字と小文字を区別して判定 |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PermissionTreeBuilderTest#schemaOrder` [Unit]
- C02: `PermissionTreeBuilderTest#schemaValues` [Unit]
- C03: `PermissionTreeBuilderTest#tablesAndMenu` [Unit]
- C04: `PermissionTreeBuilderTest#notInCurrentDsl` [Unit]
- C05: `PermissionTreeBuilderTest#tablesOfMissingSchema` [Unit]
- C06: `PermissionTreeBuilderTest#columns` [Unit]
- C07: `PermissionTreeBuilderTest#matchingAndOrder`（大小違いのスキーマ） [Unit]
- C08: `PermissionTreeBuilderTest#matchingAndOrder`（比較の関数） [Unit]
- C09: `PermissionTreeBuilderTest#matchingAndOrder`（`inCurrentDsl`） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06 の「カラムの補助権限はテーブルを継ぐ」は PermissionInheritance の表の C05・C11 と同じ決まり。木の組み立てが継承の関数を呼ぶことの確かめとして価値があり、まとめる候補にとどめる。 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01 と C05 は「設定だけの名前の並び（コードポイント順）」を階層を変えて確かめる。

### PermissionInheritance（継承の解決）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の階層]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマ |  | ◯ |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ テーブル |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  | ◯ |  |
| IN | IN-1.3 | └ カラム | ◯ | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-2 | **[設定]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ どの階層にも無い | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 上の階層だけにある（スキーマ FULL・テーブル READ など） |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 自分の階層に明示の値 |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ CREATE と DELETE を別の階層に置く |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ カラムに補助権限の元がある（テーブル・スキーマ） |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 対象より下の階層に値がある |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ ランダムな値の組（null を含む） |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-2.8 | └ DELETE だけを変える（ランダム） |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[補助の関数]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `main(schema, table, column)` |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ `auxiliary(schema, table)` |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ NONE・不可・継承元 DEFAULT | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 上の階層の値を継ぎ、継承元はその階層 |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 自分の階層は EXPLICIT で、下の値に勝つ |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |
| OU | OU-1.4 | └ CREATE と DELETE は互いに影響しない |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ カラムの補助権限はテーブルの実効の値（自分の値は持たない） |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-1.6 | └ 下の階層の値は使わない |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ 式 column ?? table ?? schema ?? NONE と table ?? schema ?? false に一致 |  |  |  |  |  |  | ◯ | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `PermissionInheritanceTest#defaults` [Unit]
- C02: `PermissionInheritanceTest#exampleOfTheStory`（AC1.2.2 の例） [Unit]
- C03: `PermissionInheritanceTest#tableInheritsSchema` [Unit]
- C04: `PermissionInheritanceTest#auxiliariesAreIndependent` [Unit]
- C05: `PermissionInheritanceTest#columnAuxiliaryIsTheTable` [Unit]
- C06: `PermissionInheritanceTest#lowerLevelsAreIgnored` [Unit]
- C07: `PermissionInheritanceTest#formulas` [Unit]
- C08: `PermissionInheritancePropertyTest#columnFollowsTheFormula` [Prop]
- C09: `PermissionInheritancePropertyTest#lowerExplicitOverrides` [Prop]
- C10: `PermissionInheritancePropertyTest#auxiliariesAreIndependent` [Prop]
- C11: `PermissionInheritancePropertyTest#columnAuxiliaryIsTheTable` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04（Unit）と C10（Prop）は「CREATE と DELETE は独立」、C05（Unit）と C11（Prop）は「カラムの補助権限はテーブル」で同じ組。性質ベースのテストは決まりで必要なため、Unit 側を代表例に絞るまとめる候補。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C07（式の関数の Unit）と C08（Prop）は同じ式を確かめる。C07 は補助の関数、C08 は `resolve` を通すため入口が違う。
- 残した（まとめない）: 同じ決まりは PermissionSnapshot の C01・PermissionTreeBuilder の C06 でも確かめる（入口が違うまとめる候補）。 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### PermissionSnapshot（作業ロールの設定の写し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作業ロールと DSL]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作業ロールあり・DSL あり | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ 作業ロールなし・DSL あり |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 作業ロールあり・DSL なし |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ 食い違う引数（DSL ありでハッシュなし・作業ロールなしで設定あり・設定が null） |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[確かめる対象]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DSL にある対象（明示・継承） | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 設定は残るが今の DSL に無い対象・無いテーブル・大文字と小文字だけ違う名前 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ DSL のモデルの受け渡し |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 設定の行の件数 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 渡した設定の一覧を後で変える |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 各階層の節（スキーマ・テーブル・カラム） |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-2.7 | └ DSL に無い名前の節 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[実効の値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 継承の関数を明示の設定に当てた値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ カラムの補助権限はテーブルの実効の値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NONE・不可 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[写しの中身]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 作業ロールと DSL のハッシュの有無 |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 判定に使う同じ DSL を渡す（作業ロールなしでも） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ DSL なしでは DSL を渡さない |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ settingCount は設定の行の数 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ 写しを持ち元の変更に影響されない |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.6 | └ IllegalArgumentException・NullPointerException |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[節]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ DSL の順・実効の値・テーブルだけメニューの印・子の有無・表示名 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 空 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `PermissionSnapshotTest#valuesFollowTheInheritance` [Unit]
- C02: `PermissionSnapshotTest#targetOutsideTheDsl` [Unit]
- C03: `PermissionSnapshotTest#noWorkRoleOrNoDsl`（作業ロールなし） [Unit]
- C04: `PermissionSnapshotTest#noWorkRoleOrNoDsl`（DSL なし） [Unit]
- C05: `PermissionSnapshotTest#dslOfTheSnapshot` [Unit]
- C06: `PermissionSnapshotTest#noDslOfTheSnapshot` [Unit]
- C07: `PermissionSnapshotTest#countsSettingRows` [Unit]（3巡目 伏せ字で、もとの `#stringFormHasNoNames` から文字列の表明を消して名前を変えた）
- C08: `PermissionSnapshotTest#copiesAndValidates`（写し） [Unit]
- C09: `PermissionSnapshotTest#copiesAndValidates`（食い違う引数） [Unit]
- C10: `PermissionSnapshotTest#nodes` [Unit]
- C11: `PermissionSnapshotTest#noNodes`（DSL に無い名前） [Unit]
- C12: `PermissionSnapshotTest#noNodes`（DSL なし） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 と PermissionTreeBuilder の C04（今の DSL に無い対象は設定があっても NONE）、C10 と PermissionTreeBuilder の C01・C03（DSL の順・テーブルだけメニュー）は同じ決まりを別の入口で確かめる。写しが木の組み立てを使い回しているかで、まとめる候補 [要確認: 写しの節が PermissionTreeBuilder を呼ぶか]。 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C06 と C04 の DSL なしの部分、C12 は同じ前提（DSL なし）で別の口を確かめる。
- 直した（3巡目 伏せ字）: C07 は、文字列の形（作業ロールの ID と件数だけで名前を含まない）の表明を消し、`settingCount` が設定の行の数であることだけを確かめる。本体の `PermissionSnapshot` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため。IN-2.4・OU-2.4 の記述を書き直した。

### WorkRoleChooser（有効な作業ロールの決め方）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者のロール]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 1つ以上 | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 無い |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 同じロールが直接とグループ経由で重なる |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ ランダムな集合（空を含む） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-1.5 | └ 同じ集合を昇順・降順の並びで渡す |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[保存した作業ロール]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 集合の中にある | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 無い（未保存） |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 集合の外にある |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 一度外れた後に再び割り当てられる |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ ランダム（無いを含む） |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-2.6 | └ 明示に選んだ後にほかのロールを足し引きする |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[引数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 集合・保存の値が null |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 保存した作業ロール | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |
| OU | OU-1.2 | └ ID が最も小さいロール |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ |  |  |
| OU | OU-1.3 | └ 無い |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 結果はいつも集合の要素で、無いのは集合が空のときだけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ 並びに依らず同じ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.6 | └ NullPointerException |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `WorkRoleChooserTest#storedRoleInTheSet` [Unit]
- C02: `WorkRoleChooserTest#firstRoleWithoutStored` [Unit]
- C03: `WorkRoleChooserTest#storedRoleOutsideTheSet` [Unit]
- C04: `WorkRoleChooserTest#noRoles`（保存の値あり） [Unit]
- C05: `WorkRoleChooserTest#noRoles`（保存の値なし） [Unit]
- C06: `WorkRoleChooserTest#storedRoleComesBack` [Unit] — 外れた状態と戻った状態の2段を1列にした
- C07: `WorkRoleChooserTest#duplicateRoleIds` [Unit]
- C08: `WorkRoleChooserTest#nullArguments` [Unit]
- C09: `WorkRoleResolutionPropertyTest#resultIsInTheSet` [Prop]
- C10: `WorkRoleResolutionPropertyTest#storedOrSmallest` [Prop]
- C11: `WorkRoleResolutionPropertyTest#explicitChoiceIsStable` [Prop]
- C12: `WorkRoleResolutionPropertyTest#orderDoesNotMatter` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C02・C03（Unit）は C10（Prop）が一般化する同じ組。C04・C05（Unit）は C09（Prop）と同じ組。性質ベースのテストは決まりで必要なため、Unit 側を代表例に絞るまとめる候補。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C06（Unit）は C11（Prop）とほぼ同じ「選んだ後に足し引きしても変わらない」。C06 は「一度外れて戻る」で前提が少し違う。
- 作業ロールの決め方を DB の上で確かめる列は service の WorkRoleService・store の表にある。

## repository

### RoleRepository・PermissionSettingRepository（ロールと権限の設定の表の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み取りの口]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ ロールの一覧のページ（`findPage`・`countAll`） | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ ID・名前のキーでの検索（`findView`・`existsRole`・`findIdByNameKey`） | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ スキーマの階層（`findSchemaLevel`） |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ テーブルの階層（`findTableLevel`） |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ カラムの階層（`findColumnLevel`） |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 範囲（`findInScope`）と1行（`findRow`） |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ ロールのすべての設定（`findAllOfRole`） |  |  |  |  |  | ◯ |
| IN | IN-1.8 | └ 1つの対象の祖先（`findAncestors`） |  |  |  |  |  | ◯ |
| IN | IN-2 | **[データ]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 21 件以上のロール | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 無い ID・無い名前 | ◯ |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 大文字の名前でキーを引く | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 下の階層だけに設定がある名前（スキーマ・テーブル） |  | ◯ | ◯ |  |  |  |
| IN | IN-2.5 | └ ほかのロールの設定がある |  | ◯ |  |  |  | ◯ |
| IN | IN-2.6 | └ 大文字と小文字だけ違う名前で引く |  |  | ◯ |  |  | ◯ |
| IN | IN-2.7 | └ ほかのテーブルのカラムの設定がある |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ ID の順で 20 件ずつ、2ページ目が 21 件目から、件数が増えた分と一致 | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ ID・名前のキーで見つかり、無いものは空・false | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 自分の値と下の行の数を持ち、下だけにある名前は値なしで現れる |  | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ テーブルの階層では空の名前がスキーマの行 |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ そのロールのその範囲の行だけを返す |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.6 | └ 祖先は最大 3 行（スキーマ・テーブル・カラム） |  |  |  |  |  | ◯ |
| OU | OU-1.7 | └ 大文字と小文字を区別して空 |  |  | ◯ |  |  | ◯ |
| OU | OU-1.8 | └ 無い行は空 |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RoleRepositoryIT#rolesByIdAndKey` [IT]
- C02: `RoleRepositoryIT#schemaLevel` [IT]
- C03: `RoleRepositoryIT#tableLevel` [IT]
- C04: `RoleRepositoryIT#columnLevel` [IT]
- C05: `RoleRepositoryIT#scopeAndRow` [IT]
- C06: `RoleAssignmentRepositoryIT#snapshotAndAncestors` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C06 は「大文字と小文字を区別して空」を別の口で確かめる。口ごとの SQL が別のため、消す候補ではない。
- 重複候補: C04（カラムの階層）と C06（祖先）は、スキーマ・テーブル・カラムの行を返す点で似るが、C04 はテーブルのすべてのカラム、C06 は1つのカラムの祖先で範囲が違う。

### RoleAssignmentRepository・WorkRoleSelectionRepository（割り当てと作業ロールの保存の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み取りの口]** |  |  |  |  |
| IN | IN-1.1 | └ 利用者の直接のロール | ◯ |  |  |  |
| IN | IN-1.2 | └ 複数のグループのロール |  | ◯ |  |  |
| IN | IN-1.3 | └ ロールの利用者・グループ・組の有無・数（1件・ロールの集合・グループの集合） |  |  | ◯ |  |
| IN | IN-1.4 | └ 保存した作業ロール |  |  |  | ◯ |
| IN | IN-2 | **[データ]** |  |  |  |  |
| IN | IN-2.1 | └ ID の大きいロールを先に割り当てる | ◯ |  |  |  |
| IN | IN-2.2 | └ ほかの利用者・ほかのグループの割り当てがある | ◯ | ◯ |  |  |
| IN | IN-2.3 | └ 割り当ての無いロール・グループ・利用者 |  |  | ◯ | ◯ |
| IN | IN-2.4 | └ 無い利用者の ID | ◯ |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ ロールの ID の順で名前付き | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ グループの ID・ロールの ID・名前を1回で返す |  | ◯ |  |  |
| OU | OU-1.3 | └ 利用者は ID の順、組の有無と数が正しい |  |  | ◯ |  |
| OU | OU-1.4 | └ 数の無いもの（0 件）は集計の結果に出ない |  |  | ◯ |  |
| OU | OU-1.5 | └ 保存した作業ロールを返し、無い利用者は空 |  |  |  | ◯ |
| OU | OU-1.6 | └ 無い利用者は空の一覧 | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAssignmentRepositoryIT#directRolesOfUser` [IT]
- C02: `RoleAssignmentRepositoryIT#rolesOfGroups` [IT]
- C03: `RoleAssignmentRepositoryIT#membersExistenceAndCounts` [IT]
- C04: `RoleAssignmentRepositoryIT#storedWorkRole` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。数の集計（C03）は RoleAdminService の一覧の数（RoleAdminServiceTest#listCounts・RoleAdminQueryCountIT#listStatements）の下の口で、層が違う。3巡目 層の重なりで `RoleAdminServiceTest#listCounts` を消し、一覧の数は IT が受け持つ（RoleAdminService の一覧の表の変換メモの「消した（3巡目 層の重なり）」）。

## postgres

### 内部DB を PostgreSQL にしたロールの管理と割り当ての代表の流れ（`/api/admin/roles`・`/api/admin/roles/{id}/assignments`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ロールを作る | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 利用者へ割り当てる・割り当ての一覧を読む・外す | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ ロールを消す | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 同じ名前で作る |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 割り当て済みの利用者へもう一度割り当てる |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 無い利用者へ割り当てる |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 無いロールの割り当ての一覧を読む |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 割り当てのあるロールを消す |  |  |  |  |  | ◯ |  |
| IN | IN-1.9 | └ 管理の権限の無い利用者が一覧を読む |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 と決まった項目（roleId・name・createdAt・updatedAt） | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 204・200 | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 409 ROLE_NAME_DUPLICATE |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 409 ROLE_NO_CHANGE |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 404 USER_NOT_FOUND |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 404 ROLE_NOT_FOUND |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 409 ROLE_IN_USE |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 403 ACCESS_DENIED |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[監査]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ROLE_CREATED・ROLE_ASSIGNED の成功が1件ずつ増える | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `PgRoleFlowIT#createAssignAndDelete` [Pg-IT] — 作成から削除までの一連の流れを1列にした
- C02: `PgRoleFlowIT#failures`（名前の重なり） [Pg-IT]
- C03: `PgRoleFlowIT#failures`（変更なし） [Pg-IT]
- C04: `PgRoleFlowIT#failures`（利用者なし） [Pg-IT]
- C05: `PgRoleFlowIT#failures`（ロールなし） [Pg-IT]
- C06: `PgRoleFlowIT#failures`（使われている） [Pg-IT]
- C07: `PgRoleFlowIT#failures`（権限なし） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: どの列も、H2 の API の結合テスト（`RoleAdminApiIT`・`RoleAssignmentApiIT`。role の web の PCL）と同じ IN・OU の組。内部DB を PostgreSQL にした経路の確かめで、決まりで必要なテストのため「まとめる候補」にもしない（Pg-IT の組として残す）。
- 同じ拒否は service の表（RoleAdminService・RoleAssignmentService）でも業務処理の層で確かめる。

### 内部DB を PostgreSQL にした作業ロールの選択の代表の流れ（`/api/me/work-role`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |
| IN | IN-1.1 | └ 2つのロールを割り当てた利用者が作業ロールを読む | ◯ |  |  |
| IN | IN-1.2 | └ 割り当て済みのもう1つのロールへ切り替える | ◯ |  |  |
| IN | IN-1.3 | └ 割り当ての外のロールへ切り替える |  | ◯ |  |
| IN | IN-1.4 | └ roleId なしで切り替える |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |
| OU | OU-1.1 | └ 200 で最初に割り当てたロールが作業ロール | ◯ |  |  |
| OU | OU-1.2 | └ 204 で保存され、読み直すと切り替えたロール | ◯ |  |  |
| OU | OU-1.3 | └ 409 ROLE_NOT_ASSIGNED |  | ◯ |  |
| OU | OU-1.4 | └ 400 VALIDATION_FAILED |  |  | ◯ |
| OU | OU-1.5 | └ 失敗の後も作業ロールは変わらない |  | ◯ | ◯ |
| OU | OU-2 | **[監査]** |  |  |  |
| OU | OU-2.1 | └ WORK_ROLE_SWITCHED の成功が1件増える | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `PgWorkRoleFlowIT#switchesWorkRole` [Pg-IT] — 読む・切り替える・読み直すの流れを1列にした
- C02: `PgWorkRoleFlowIT#failures`（割り当て外） [Pg-IT]
- C03: `PgWorkRoleFlowIT#failures`（roleId なし） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: H2 の `WorkRoleSwitchApiIT`（role の web の PCL）と同じ組。Pg-IT の組として残す。
- 業務処理の層の同じ組は WorkRoleService の表にある。

## service

### RoleAdminService（作成・名前の変更）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C05 | C10 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 名前の変更 |  |  | ◯ |  |
| IN | IN-2 | **[入力と状態]** |  |  |  |  |
| IN | IN-2.3 | └ 書く前の確かめで名前のキーが重なる | ◯ |  |  |  |
| IN | IN-2.4 | └ 書くときにキーの一意の違反 |  | ◯ |  | ◯ |
| IN | IN-2.8 | └ 大文字と小文字だけの変更（自分のキー） |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.2 | └ Created・Done |  |  | ◯ |  |
| OU | OU-1.3 | └ Rejected（NAME_DUPLICATE） | ◯ | ◯ |  |  |
| OU | OU-2 | **[処理の流れ]** |  |  |  |  |
| OU | OU-2.3 | └ 排他の前後を含む 4 つの待ち合わせの点を順に通る |  |  | ◯ |  |
| OU | OU-2.4 | └ 書き込みを呼ばない・書いた後の待ち合わせに来ない | ◯ | ◯ |  |  |
| OU | OU-2.5 | └ 1つ目を巻き戻し、2つ目のトランザクションで失敗の出来事を確定する | ◯ |  |  | ◯ |
| OU | OU-3 | **[監査の出来事]** |  |  |  |  |
| OU | OU-3.1 | └ 成功の出来事1件（名前の detail）を確定の前に知らせ、確定は1回 |  |  | ◯ |  |
| OU | OU-3.2 | └ 失敗の出来事1件（名前・変更前後の名前の detail、ロールなしは detail なし） | ◯ | ◯ |  |  |
| OU | OU-4 | **[事後の DB（実際の H2）]** |  |  |  |  |
| OU | OU-4.1 | └ 名前のキーの行が1件のまま・監査の行が1件 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C04: `RoleAdminServiceTest#createDuplicate`（書く前） [Unit]
- C05: `RoleAdminServiceTest#createDuplicate`（一意の違反） [Unit]
- C10: `RoleAdminServiceTest#renameCaseOnly` [Unit]
- C13: `RoleStoreTransactionsIT#violationThenFailureEvent` [IT] — 入口の `RoleStoreTransactions` を直接呼び、作成の重なりを本物の H2 で起こす

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C05 は同じ OU（NAME_DUPLICATE・失敗の出来事）を、重なりを見つける時点（書く前・書くとき）を変えて確かめる。前提が違うため重複ではない。
- 残した（まとめない）: C05（Unit）と C13（IT）は「一意の違反 → 巻き戻し → 2つ目で失敗の出来事」の同じ組。C13 は本物の H2 の違反と監査の行まで確かめる価値がある（Unit は記録だけのトランザクション管理）。まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C09 と C12 も、重なりを見つける時点の違いだけ。C04・C05 と同じ形を名前の変更で繰り返す。
- 拒否の理由の順（ロールなし → 変更なし → 重なり。BR3.6）は C07〜C09 を1つのメソッドで順に確かめる。
- 同時の作成・変更の競り合いは store の表（RoleStoreKeyGuardIT）にある。
- 消した（3巡目 層の重なり）: C01・C02（`RoleAdminServiceTest#invalidNames`）・C03（`#createSucceeds`）・C06（`#createBusy`）・C07〜C09（`#renameOrder`）・C11・C12（`#renameBusyAndViolation`）と、それだけが ◯ を持っていた行 IN-2.1・IN-2.2・IN-2.5〜IN-2.7・IN-2.9・OU-1.1・OU-1.4〜OU-1.6・OU-2.1・OU-2.2・OU-2.6・OU-3.3 は、次の IT に含まれる。
  - C01・C02: `RoleAdminApiIT#nameErrors`（作成と名前の変更で、空白だけ・65 文字の名前が 400 VALIDATION_FAILED と name の理由になり、監査の行を残さない）。トランザクション・store・待ち合わせの口を呼ばないことは本体の中の手順で、外から見える結果（400・監査なし）を IT が見る。
  - C03: `RoleAdminApiIT#create`（前後の空白を外した名前で 201、詳細と一覧に出る）と `RoleAuditIT#successes`（ROLE_CREATED の SUCCESS の行が1件で、操作した人・ロール・名前の detail）。確かめの後と書いた後の待ち合わせの点の位置は、その点を使う `RoleAuditIT#createViolation`（確かめの後で止め、別の作成が先に確定すると後の側が違反になる）と `RoleBusyApiIT#nameKeyTimeout`（書いた後で止め、キーを持ったまま後の作成を待たせる）が確かめる。
  - C06: `RoleBusyApiIT#nameKeyTimeout`（キーの待ちの上限切れで 409 ROLE_BUSY、ROLE_CREATED の FAILURE の行が増えない）。
  - C07: `RoleIdorApiIT#missingIds`（無い・0・負のロールの名前の変更が 404 ROLE_NOT_FOUND で、要求の ID の ROLE_NOT_FOUND の FAILURE の行が残る）。
  - C08: `RoleAuditIT#rejections`（今と同じ名前への変更が 409 ROLE_NO_CHANGE で、ROLE_RENAMED の FAILURE の行の理由 NO_CHANGE と名前の detail）。
  - C09: `RoleAdminApiIT#duplicates`（大文字と小文字だけ違う、ほかのロールの名前への変更が 409 ROLE_NAME_DUPLICATE）。失敗の行の detail（変更の前後の名前）は、本体が成功と同じ detail を渡す形で、`RoleAuditIT#successes`（名前の変更の before・after の detail）と `RoleAuditIT#renameViolation`（名前の変更の重なりの FAILURE の行の理由と対象のロール）が確かめる。拒否の順（BR3.6）は、無いロール（C07 の IT）と、自分と同じ名前が NO_CHANGE で重なりにならないこと（C08 の IT）で確かめる。
  - C11: `RoleBusyApiIT#rowLockTimeout`（行を持たれたロールの名前の変更が 409 ROLE_BUSY で、そのロールの ROLE_RENAMED の行が増えない）。
  - C12: `RoleAuditIT#renameViolation`（確かめの後に別の変更が同じ名前を確定すると 409 ROLE_NAME_DUPLICATE で、FAILURE の行が1件、名前は変わらない）。
  - 調べの報告の「同じことを確かめる側」に無い IT: C07 の `RoleIdorApiIT#missingIds`。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C04・C05（`#createDuplicate`）と C10（`#renameCaseOnly`）は消さなかった。C05 は、書くときの一意の違反の後に、書いた後の待ち合わせの点（CREATE の AFTER_WRITE）を通らないことを確かめるが、これを確かめる IT が無い（C04 は `RoleAuditIT#rejections` に含まれるが、同じメソッドのため残した）。C10 は、名前の変更が排他の前・排他の後・確かめの後・書いた後の4つの点を順に通ることを確かめるが、IT が使う RENAME の点は排他の後と確かめの後だけで、排他の前と書いた後の位置を確かめる IT が無い。

### RoleAdminService（削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 割り当てなし | ◯ |  |  |  |  | ◯ |  |
| IN | IN-1.2 | └ 利用者・グループへの直接の割り当てが残る |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ グループへの割り当てだけが残る |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 確かめの後に割り当てが入り、外部キーの違反になる |  | ◯ |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 権限の設定と、このロールを指す作業ロールの保存がある |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.6 | └ ほかのロールを指す作業ロールの保存がある |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 最後の割り当てを外した後に消す |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Done | ◯ |  |  |  |  | ◯ | ◯ |
| OU | OU-1.2 | └ InUse（利用者の数・グループの数） |  | ◯ | ◯ |  | ◯ |  | ◯ |
| OU | OU-1.3 | └ 違反の後に2つ目のトランザクションで数え直した数 |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[処理]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 書いた後の待ち合わせに来る | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[監査の出来事]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 成功（名前の detail） | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 失敗 ROLE_IN_USE（名前と数の detail） |  | ◯ |  | ◯ |  |  |  |
| OU | OU-4 | **[事後の DB（実際の H2）]** |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ロール・設定・割り当て・作業ロールの保存の行が残る |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ ロール・権限の設定・このロールを指す保存が消え、ほかのロールの保存と設定は残る |  |  |  |  |  | ◯ | ◯ |
| OU | OU-4.3 | └ 消した後の有効な作業ロールは残るロールに読み替わる |  |  |  |  |  | ◯ |  |
| OU | OU-4.4 | └ 監査の行（ROLE_DELETED の成功・失敗と理由・detail の数） |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RoleAdminServiceTest#delete`（成功） [Unit]
- C02: `RoleAdminServiceTest#delete`（外部キーの違反、数は 0） [Unit]
- C04: `RoleAdminServiceTest#deleteInUseByGroupsAndAfterViolation`（グループだけ） [Unit]
- C05: `RoleAdminServiceTest#deleteInUseByGroupsAndAfterViolation`（違反の後に数え直す） [Unit]
- C06: `RoleDeleteCleanupIT#inUse` [IT]
- C07: `RoleDeleteCleanupIT#cleansUp` [IT]
- C08: `RoleDeleteCleanupIT#afterUnassigning` [IT] — 断られた後に外して消す流れを1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03（Unit）と C06（IT）は「割り当てが残ると InUse で何も消さない」の同じ組。C06 は実際の行が残ることと監査の行の detail まで確かめ、層の価値がある。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01（Unit）と C07（IT）は削除の成功。C07 は後片付け（設定・作業ロールの保存）を確かめるため価値が違う。
- 残した（まとめない）: C02 と C05 は同じ前提（外部キーの違反）。C02 は数え直しの結果が 0、C05 は 1 になる場合で、C05 が C02 を含む。まとめる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C08 は C06 と C07 の組み合わせに近い（割り当て1件で断り、外して消せる）。
- 消した（3巡目 層の重なり）: C03（`RoleAdminServiceTest#deleteInUse`）と、それだけが ◯ を持っていた行 OU-2.2（削除を呼ばない）・OU-2.3（1つ目を巻き戻し、2つ目で失敗の出来事を確定）は、C06（`RoleDeleteCleanupIT#inUse`。利用者2人とグループ1つの割り当てで InUse(2, 1)、ロール・設定・割り当て・作業ロールの保存の行が残り、ROLE_DELETED の FAILURE・ROLE_IN_USE と数の detail の監査の行）に含まれる。削除を呼ばないことと2つのトランザクションは本体の中の手順で、C06 が行が残ることと失敗の監査の行を見る。

### RoleAdminService（権限の保存と消去）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 権限の保存 | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 権限の消去（今の DSL に無い対象の設定を消す） |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[状態と入力]** |  |  |  |  |  |  |
| IN | IN-2.3 | └ 今の値と同じ値を含む保存（一部だけ変わる） | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ すべて今の値と同じ |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 今の DSL に無い対象を未設定へ戻す |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 書き込みの待ちの上限切れ |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 今の DSL にある対象を消去の対象に指定 |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 消去の対象に保存した行が無い |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 消去の対象に保存した行がある |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ Done | ◯ |  |  |  |  | ◯ |
| OU | OU-1.4 | └ Rejected（NO_CHANGE） |  | ◯ |  |  | ◯ |  |
| OU | OU-1.5 | └ Busy |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ InvalidInput（項目の位置と INVALID_VALUE） |  |  |  | ◯ |  |  |
| OU | OU-2 | **[書き込み]** |  |  |  |  |  |  |
| OU | OU-2.2 | └ 変わった対象だけを書く | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 未設定へ戻す値を書きに行く |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ トランザクションを始めない |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ 書いた後の待ち合わせに来る | ◯ |  |  |  |  |  |
| OU | OU-3 | **[監査の出来事]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 成功（変わった対象の前後の値の detail） | ◯ |  |  |  |  | ◯ |
| OU | OU-3.2 | └ 失敗（理由） |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 出来事なし |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C03: `RoleAdminServiceTest#saveDifference`（差分） [Unit]
- C04: `RoleAdminServiceTest#saveDifference`（変更なし） [Unit]
- C05: `RoleAdminServiceTest#saveResetAndBusy` [Unit] — 未設定へ戻す受け付けと待ちの上限切れを同じ呼び出しで確かめる
- C06: `RoleAdminServiceTest#clear`（DSL にある対象） [Unit]
- C07: `RoleAdminServiceTest#clear`（行なし） [Unit]
- C08: `RoleAdminServiceTest#clear`（消す） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。権限の保存の入力の検証は PermissionInputs の表、書き込みの DB の振る舞いは store の表にある。
- C05 は「未設定へ戻すことは DSL に無い対象でも受け付ける」と「Busy」の2つを1回の呼び出しで確かめており、Busy で終わるため受け付けた後の成功の結果は確かめていない。
- 消した（3巡目 層の重なり）: C01・C02（`RoleAdminServiceTest#saveRefusedByTheDsl`）と、それだけが ◯ を持っていた行 IN-2.1・IN-2.2・OU-1.2・OU-1.3・OU-2.1 は、`RoleAuditIT#rejections`（role の web の PCL。DSL が無い保存が 409 DSL_NOT_APPLIED、今の DSL に無い対象への値の保存が 409 PERMISSION_TARGET_NOT_IN_DSL で、どちらも ROLE_PERMISSION_CHANGED の FAILURE の行が1件と理由）に含まれる。書き込みを呼ばないことは本体の中の手順で、拒否は1つ目のトランザクションを巻き戻すため、外から見える結果は同じ。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C03・C04（`#saveDifference`）と C06〜C08（`#clear`）は消さなかった。C03 は、載せた対象のうち今の値と同じ対象を書かず、監査の detail にも入れないこと（一部だけ変わる保存）を確かめるが、これを確かめる IT が無い（`RolePermissionApiIT#saveAndReadBack` と `RoleAuditIT#successes` の保存は、載せた対象がすべて変わる）。C04 は `RoleAuditIT#rejections` に含まれるが、同じメソッドのため残した。C08 は消去の成功の出来事の detail（消した対象の前の値と未設定）を、C06 は誤りの項目の位置（targets[0]）と理由（INVALID_VALUE）を確かめるが、どちらも IT が見ない（`RoleAuditIT#successes` の消去は接続の数だけを、`RolePermissionApiIT#targetsOutsideTheDsl` は 400 VALIDATION_FAILED・行の数・SUCCESS の行の数だけを見る）。C07 は `#targetsOutsideTheDsl` に含まれるが、同じメソッドのため残した。

### RoleAdminService（一覧・詳細・木の読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |
| IN | IN-1.1 | └ 一覧 | ◯ |  |
| IN | IN-1.3 | └ 木（スキーマ・テーブル・カラム） |  | ◯ |
| IN | IN-2 | **[入力と状態]** |  |  |
| IN | IN-2.4 | └ ページのロールに利用者・グループの割り当てがある | ◯ |  |
| IN | IN-2.7 | └ ロールが1件・割り当てのない場合と、25 件以上で割り当てのある場合 | ◯ |  |
| IN | IN-2.8 | └ 設定が1件の場合と、多い（120 件以上）場合 |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.2 | └ 20 件のページ（ID の順） | ◯ |  |
| OU | OU-1.4 | └ 行に直接の利用者の数・グループの数 | ◯ |  |
| OU | OU-2 | **[処理]** |  |  |
| OU | OU-2.3 | └ 一覧の問い合わせは 4 回（roles 2・利用者の割り当て 1・グループの割り当て 1）でロールと割り当ての数に依らない | ◯ |  |
| OU | OU-2.4 | └ 木の1階層の問い合わせは 2 回（roles 1・設定 1）で設定の数に依らない |  | ◯ |

#### 2. 列とテストの対応表
- C09: `RoleAdminQueryCountIT#listStatements` [IT]
- C10: `RoleAdminQueryCountIT#treeStatements` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04（Unit）と C09（IT）は「一覧の行に利用者・グループの数」の同じ OU。C09 は問い合わせの数（NFR2.6）を実際の H2 で数えるため価値が違う。まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C07 の木の節の値は PermissionTreeBuilder の表の C03 と同じ決まりを業務処理の入口から確かめる。
- 直した（3巡目 伏せ字）: C07 の OU-1.7 から「文字列の形は件数だけ」を外した。本体の `PermissionTreeResult` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、木の結果の文字列の表明を消した。
- 消した（3巡目 層の重なり）: C01〜C03（`RoleAdminServiceTest#list`）・C04（`#listCounts`）・C05〜C08（`#readings`）と、それだけが ◯ を持っていた行 IN-1.2・IN-2.1〜IN-2.3・IN-2.5・IN-2.6・IN-2.9・OU-1.1・OU-1.3・OU-1.5〜OU-1.7・OU-2.1・OU-2.2 は、次の IT に含まれる。
  - C01〜C03: `RoleAdminApiIT#paging`（page=0 は 400 VALIDATION_FAILED、size を指定しても 20 件で ID の順、最後より後ろは空のページ）と `RoleAuditIT#reads`（一覧の読み取りは監査の行を残さない）。
  - C04: C09（ロール1件と、割り当てのある 25 件で同じ4つの問い合わせ。行に直接の利用者の数・グループの数）。
  - C05: `RoleAdminApiIT#create`（作ったロールの詳細）と `RoleIdorApiIT#missingIds`（無い・0・負の ID の詳細が 404 ROLE_NOT_FOUND）。
  - C06: `RoleIdorApiIT#missingIds`（無いロールのスキーマ・テーブル・カラムの木が 404 ROLE_NOT_FOUND）と `RolePermissionApiIT#noDsl`。
  - C07: `RolePermissionApiIT#inheritanceInTheTree`（テーブル・カラムの木の継承した値）。
  - C08: `RolePermissionApiIT#noDsl`（DSL が無い木が 409 DSL_NOT_APPLIED）。本体の木の3つの口は同じ読み取り（`readTree`）で DSL の有無を見るため、スキーマの木の確かめがカラムの木と同じ分岐を通る。
  - 読み取り専用のトランザクションと、store・知らせを呼ばないことは本体の中の手順で、`RoleAuditIT#reads`（読み取りは監査の行を残さず、接続を1つだけ持つ）が外から見える結果を確かめる。
  - 調べの報告の「同じことを確かめる側」に無い IT: C05・C06 の `RoleIdorApiIT#missingIds`。

### RoleStoreTransactions（store を呼ぶ1つ目のトランザクションの入口）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[1つ目のトランザクションの中の結果]** |  |  |  |  |
| IN | IN-1.1 | └ 一意の違反（NameTaken） | ◯ |  |  |  |
| IN | IN-1.2 | └ 書いた後に拒否を返す |  | ◯ |  |  |
| IN | IN-1.3 | └ 成功（Done） |  |  | ◯ |  |
| IN | IN-1.4 | └ 巻き戻しの印を付けずに同じ違反を起こす（入口を通さない） |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ Store（NameTaken）を返す | ◯ |  |  |  |
| OU | OU-1.2 | └ 例外なく巻き戻り、続く2つ目で出した失敗の出来事が監査の行になる | ◯ |  |  |  |
| OU | OU-1.3 | └ 書いたものも巻き戻る（行 0 件） |  | ◯ |  |  |
| OU | OU-1.4 | └ 確定して行が1件 |  |  | ◯ |  |
| OU | OU-1.5 | └ 確定のときに UnexpectedRollbackException |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleStoreTransactionsIT#violationThenFailureEvent` [IT]
- C02: `RoleStoreTransactionsIT#rejectionAndSuccess`（拒否） [IT]
- C03: `RoleStoreTransactionsIT#rejectionAndSuccess`（成功） [IT]
- C04: `RoleStoreTransactionsIT#withoutMarkTheCommitFails` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 は RoleAdminService（作成・名前の変更）の表の C13 と同じテストを入口の側から見たもの（同じメソッドを2つの表に載せた）。
- 重複候補: Unit の `RoleAdminServiceTest` の `failurePublishedAfterRollback`（記録だけのトランザクション管理で巻き戻し 1・確定 1）と C01 は同じ決まり。IT は本物の違反で確かめる価値がある。
- 直した（3巡目 伏せ字）: C01 の OU-1.1 から「文字列の形は種類だけ」を外した。本体の `RoleFirstStep.Store` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、結果の文字列が `Store[NameTaken]` と一致することの表明を消した（結果の型と store の結果が NameTaken であることの確かめは残る）。

### RoleAssignmentService（割り当てと外し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 利用者へ割り当てる | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ グループへ割り当てる |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 利用者から外す |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ グループから外す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ロール・相手があり、組が無い（成功） | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.2 | └ ロールが無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 利用者が無い（確かめの時点） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 組が既にある（確かめの時点） |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 書くときに組の主キーの違反 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 書くときに外部キーの違反（利用者側・ロール側） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 組のキーの待ちの上限切れ・ロールの行の排他の上限切れ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ グループの行の排他が上限切れ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.9 | └ グループが無い |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ 外す組が無い（消した行が 0） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Done | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-1.2 | └ Rejected（ROLE_NOT_FOUND） |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Rejected（USER_NOT_FOUND） |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Rejected（GROUP_NOT_FOUND） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ Rejected（NO_CHANGE） |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |
| OU | OU-1.6 | └ Busy |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ GroupBusy |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[処理]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 待ち合わせ（排他の前後・確かめの後・書いた後）とロールの排他・利用者の確かめ・組の確かめ・書き込みの順 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ ロールの排他の後にグループの行を排他する |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 後の確かめ・書き込みを呼ばない（拒否の順: ロール → 相手 → 組） |  | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 1つ目を巻き戻し、2つ目で失敗の出来事を確定 |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 書いた後の待ち合わせに来ない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 利用者の確かめを呼ばない（外すとき） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[監査の出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 成功（対象の利用者またはグループ・ロール名・グループのときはグループ名の detail） | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-3.2 | └ 失敗（理由・対象の利用者またはグループ。ロールなしは detail なし、グループなしはグループ名なし） |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |
| OU | OU-3.3 | └ 出来事なし |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleAssignmentServiceTest#assignUser` [Unit]
- C02: `RoleAssignmentServiceTest#assignUserRefusals`（ロールなし） [Unit]
- C03: `RoleAssignmentServiceTest#assignUserRefusals`（利用者なし） [Unit]
- C04: `RoleAssignmentServiceTest#assignUserRefusals`（組あり） [Unit]
- C05: `RoleAssignmentServiceTest#assignUserViolation` [Unit]
- C06: `RoleAssignmentServiceTest#assignUserStoreOutcomes`（外部キーの違反2件） [Unit]
- C07: `RoleAssignmentServiceTest#assignUserStoreOutcomes`（待ちの上限切れ2件） [Unit]
- C08: `RoleAssignmentServiceTest#assignGroup` [Unit]
- C09: `RoleAssignmentServiceTest#assignGroupRefusals`（グループの排他） [Unit]
- C10: `RoleAssignmentServiceTest#assignGroupRefusals`（グループなし） [Unit]
- C11: `RoleAssignmentServiceTest#assignGroupRefusals`（組あり） [Unit]
- C12: `RoleAssignmentServiceTest#unassignUser`（外す） [Unit]
- C13: `RoleAssignmentServiceTest#unassignUser`（組なし） [Unit]
- C14: `RoleAssignmentServiceTest#unassignGroup`（グループなしでも続けて組なし） [Unit]
- C15: `RoleAssignmentServiceTest#unassignGroup`（外す） [Unit]
- C16: `RoleAssignmentServiceTest#unassignGroup`（グループの排他） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04（確かめで組あり）と C05（主キーの違反）は同じ OU（NO_CHANGE）を見つける時点を変えたもの。前提が違うため重複ではない。
- 重複候補: C11 は C04 をグループで、C09 と C16 は同じ「グループの排他の上限切れ → GroupBusy・出来事なし」を割り当てと外しで確かめる。操作が違うため残す。
- 同じ API の H2 の流れは role の web の PCL、PostgreSQL の流れは本ファイルの postgres の表にある。
- 同時の割り当ての競り合いは store の表（RoleStoreKeyGuardIT・RoleStoreConstraintIT）にある。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01（`RoleAssignmentServiceTest#assignUser`）・C02〜C04（`#assignUserRefusals`）・C08（`#assignGroup`）・C12・C13（`#unassignUser`）は消さなかった（この表から外した列は無い）。C01 と C08 は、確かめの後の待ち合わせの点（ASSIGN の AFTER_CHECK）を確かめの後・書き込みの前に通ることを確かめるが、この点を使う IT が無い（IT が使う ASSIGN の点は排他の前・排他の後・書いた後）。C02 は、ロールが無い割り当ての失敗の出来事（対象の利用者を持ち、detail なし）を確かめるが、`RoleIdorApiIT#missingIdsOfB5` は 404 ROLE_NOT_FOUND だけを見て監査の行を見ない。C03・C04 は `RoleAuditIT#assignmentRejections` に含まれるが、同じメソッドのため残した。C12・C13 は、利用者から外す成功の出来事（対象の利用者とロール名の detail）と、外す組が無いときの NO_CHANGE の失敗の出来事を確かめるが、`RoleAuditIT#assignmentsAndSwitches` は利用者から外したときに接続の数だけを、`RoleAssignmentApiIT#unassign` は 409 ROLE_NO_CHANGE だけを見る。

### RoleAssignmentService（割り当ての読み取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[操作]** |  |
| IN | IN-1.1 | └ ロールの割り当ての一覧 | ◯ |
| IN | IN-2 | **[状態]** |  |
| IN | IN-2.4 | └ 利用者 1 人・グループ 1 つの場合と、利用者 50 人・グループ 10 の場合 | ◯ |
| OU | OU-2 | **[処理]** |  |
| OU | OU-2.3 | └ 問い合わせは 6 回で、利用者とグループの数に依らない | ◯ |

#### 2. 列とテストの対応表
- C04: `RoleAdminQueryCountIT#assignmentListStatements` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01（所属者の読み取りは1回）と C04（問い合わせの数が利用者とグループの数に依らない）は似た性能の決まりを層を変えて確かめる。C04 は実際の SQL の数で、価値がある。まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 利用者のロールの出どころのまとめ方は EffectivePermissionResolver の表とも関わる（`UserRoleReader` を共有）。
- 消した（3巡目 伏せ字）: C01 の OU-1.3（文字列の形は件数だけで、メールアドレス・氏名を含まない）。本体の `RoleAssignmentsResult` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、結果と利用者の行の文字列の表明を消した。
- 消した（3巡目 層の重なり）: C01（`RoleAssignmentServiceTest#assignmentList`）・C02（`#readingsOfMissingTargets`）・C03（`#rolesOfGroupAndUser`）と、それだけが ◯ を持っていた行 IN-1.2・IN-1.3・IN-2.1〜IN-2.3・OU-1（子の OU-1.1・OU-1.2・OU-1.4・OU-1.5 を含む）・OU-2.1・OU-2.2 は、次の IT に含まれる。
  - C01: `RoleAssignmentApiIT#assignAndRead`（直接だけ・両方・グループだけの3人を ID の順に並べ、出どころを DIRECT を先にまとめ、グループを並べる）と C04（`RoleAdminQueryCountIT#assignmentListStatements`。利用者とグループの数に依らず同じ問い合わせで、所属者の読み取りが1回であることを含む）。
  - C02: `RoleIdorApiIT#missingIdsOfB5`（無い・0・負の ID で、割り当ての一覧が 404 ROLE_NOT_FOUND、グループのロールが 404 GROUP_NOT_FOUND、利用者のロールが 404 USER_NOT_FOUND）。
  - C03: `RoleAssignmentApiIT#assignAndRead`（グループのロールと、直接とグループの両方で持つ利用者のロールの出どころが DIRECT の後にグループ）。複数のロールを ID の順に並べることは、同じ読み取りの部品（`UserRoleReader`）を使う `WorkRoleSwitchApiIT#readsRolesAndFirstRole`（直接とグループのロールを ID の順に並べる）と、グループのロールの問い合わせを確かめる `RoleAssignmentRepositoryIT`（the roles of several groups ... in role id order）が確かめる。
  - 読み取り専用のトランザクションと、知らせを呼ばないことは本体の中の手順で、`RoleAuditIT#assignmentsAndSwitches`（割り当ての読み取りは監査の行を残さない）が外から見える結果を確かめる。
  - 調べの報告の「同じことを確かめる側」に無い IT: C01 の `RoleAdminQueryCountIT#assignmentListStatements`、C03 の `WorkRoleSwitchApiIT#readsRolesAndFirstRole` と `RoleAssignmentRepositoryIT`。

### RoleGroupDeletionGuard（group の削除を問う口の実装）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 複数のグループの ID（割り当てのあるものと無いもの・無い ID） | ◯ |  |  |  | ◯ |  |
| IN | IN-1.2 | └ 空の集合 |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ null |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 割り当ての無いグループの削除を問う |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 割り当てのあるグループの削除を問う（1件・2件） |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 割り当てを外した後に問う |  |  |  |  |  | ◯ |
| IN | IN-1.7 | └ Spring の Bean の構成 |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ すべての ID にキーがあり、数えたものはその数、ほかは 0 | ◯ |  |  |  | ◯ |  |
| OU | OU-1.2 | └ 空の Map で問い合わせなし |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ NullPointerException |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ Allowed（数 0） |  |  |  |  | ◯ | ◯ |
| OU | OU-1.5 | └ Blocked（数つき。assignedRoleCounts と同じ数） |  |  |  |  | ◯ | ◯ |
| OU | OU-1.6 | └ GroupDeletionGuard の Bean は role の実装の1つだけ |  |  |  | ◯ |  |  |
| OU | OU-2 | **[処理]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 問い合わせは1回・読み取り専用のトランザクション | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleGroupDeletionGuardTest#countsForEveryId` [Unit]
- C02: `RoleGroupDeletionGuardTest#emptySet`（空） [Unit]
- C03: `RoleGroupDeletionGuardTest#emptySet`（null） [Unit]
- C06: `RoleGroupDeletionGuardIT#productionBean` [IT]
- C07: `RoleGroupDeletionGuardIT#countsTheRealTable` [IT]
- C08: `RoleGroupDeletionGuardIT#afterRemoval` [IT] — 外す前と後を1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C04・C05（Unit）は C07（IT）と同じ IN・OU の組。IT は本番の Bean と本物の表で仮の実装が残っていないことを確かめる価値がある。Unit 側の C04・C05 はまとめる候補（C01 の「問い合わせ1回・読み取り専用」と C02・C03 は Unit にしかない）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C08 は C07 と同じ OU を、外した後の状態で確かめる。
- 消した（3巡目 層の重なり）: C04（`RoleGroupDeletionGuardTest#allowed`）・C05（`#blocked`）は、C07（`RoleGroupDeletionGuardIT#countsTheRealTable`。割り当ての無いグループは Allowed、割り当てが1件・2件のグループは Blocked(1)・Blocked(2) で、assignedRoleCounts も同じ数）と C08 に含まれる。行は消えなかった（C04・C05 の行には C07・C08 の ◯ が残る）。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった C01（`#countsForEveryId`）と C02・C03（`#emptySet`）は消さなかった。C01 は渡した ID の集合を1回の問い合わせで数えることを、C02 は空の集合では問い合わせないこと（本体の空の集合の分岐）を確かめるが、どちらも IT が見ない（C07 は数の結果だけを見る）。C03（null で NullPointerException）は IT から届かない入力で、C02 と同じメソッドのため残した。

### WorkRoleService（作業ロールの読み取りと切り替え）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C05 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |
| IN | IN-1.2 | └ 切り替え | ◯ | ◯ | ◯ |
| IN | IN-2 | **[保存した作業ロールと要求]** |  |  |  |
| IN | IN-2.5 | └ 保存と同じロールへ切り替える | ◯ |  |  |
| IN | IN-2.7 | └ 割り当ての外・無いロール・0・負の ID へ切り替える |  | ◯ |  |
| IN | IN-2.8 | └ 保存のキーの待ちの上限切れ |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.4 | └ Unchanged | ◯ |  |  |
| OU | OU-1.5 | └ NotAssigned |  | ◯ |  |
| OU | OU-1.6 | └ Busy |  |  | ◯ |
| OU | OU-2 | **[処理]** |  |  |  |
| OU | OU-2.3 | └ 保存を書かない | ◯ | ◯ |  |
| OU | OU-2.4 | └ 確かめの後の待ち合わせに来ない |  | ◯ |  |
| OU | OU-2.5 | └ 巻き戻しの印を付ける・書いた後の待ち合わせに来ない |  |  | ◯ |
| OU | OU-3 | **[監査の出来事]** |  |  |  |
| OU | OU-3.3 | └ 失敗 ROLE_NOT_ASSIGNED（求めたロールの ID・対象の利用者は本人・detail なし） |  | ◯ |  |
| OU | OU-3.4 | └ 出来事なし | ◯ |  | ◯ |

#### 2. 列とテストの対応表
- C05: `WorkRoleServiceTest#switchToTheStoredRole` [Unit]
- C07: `WorkRoleServiceTest#notAssigned`（4 つの ID をループで） [Unit] — 同じ IN・OU のため1列にまとめた
- C08: `WorkRoleServiceTest#busy` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C03 の「最初のロールに読み替える」は WorkRoleChooser の表の C02・C03 と同じ決まりを業務処理の入口から確かめる。読み取り専用と書かないことは C01〜C03 にしかない。
- 重複候補: C07 と postgres の作業ロールの表の C02（Pg-IT）は「割り当て外 → ROLE_NOT_ASSIGNED」の同じ組で、層が違う（Pg-IT は API と PostgreSQL）。
- 保存の書き込みの同時実行は store の表（WorkRoleSelectionMergeIT）にある。
- 消した（3巡目 層の重なり）: C01（`WorkRoleServiceTest#readWithoutStored`）・C02・C03（`#readWithStored`）・C04（`#switchWrites`）・C06（`#switchWhileReinterpreted`）と、それだけが ◯ を持っていた行 IN-1.1・IN-2.1〜IN-2.4・IN-2.6・OU-1.1〜OU-1.3・OU-2.1・OU-2.2・OU-3.1・OU-3.2 は、次の IT に含まれる（role の web の PCL の作業ロールの表）。
  - C01: `WorkRoleSwitchApiIT#readsRolesAndFirstRole`（直接とグループのロールを ID の順に並べ、保存が無ければ最初のロールが作業ロールで、読み取りは保存を書かない）。読み取りが監査に残らないことは `RoleAuditIT#assignmentsAndSwitches` と `WorkRoleSwitchApiIT.Audit#sameStoredRole`。読み取り専用のトランザクションは本体の中の手順。
  - C02: `WorkRoleSwitchApiIT#switches`（切り替えた後の読み取りが保存したロールを返す）と `WorkRoleSwitchApiIT.Audit#sameStoredRole`（保存したロールを読んでも行が増えない）。
  - C03: `WorkRoleSwitchApiIT#readsAgainAfterReassign`（割り当てを外した保存は最初のロールに読み替え、保存は書き換えない）と `WorkRoleSwitchApiIT.Audit#reinterpretedChoice`（読み替えだけでは行が増えない）。
  - C04: `WorkRoleSwitchApiIT#switches`（204 で保存が選んだロールになる）と `RoleAuditIT#assignmentsAndSwitches`（書く切り替えの WORK_ROLE_SWITCHED の行が1件で、操作した人と対象の利用者が本人、前のロールと選んだロールの detail）。待ち合わせの点の位置は、その点を使う `WorkRoleConcurrencyIT#switchAndUnassign`（#8。確かめの後で止め、その間に外しが確定しても切り替えは保存を書く。ロールの行を排他しないため、外しは待たずに確定する）と `#twoFirstSwitches`（#9。書いた後で止め、保存のキーを持ったまま後の切り替えを ROLE_BUSY にする）が確かめる。
  - C06: `WorkRoleSwitchApiIT.Audit#reinterpretedChoice`（読み替え中に有効な作業ロールを選ぶと1行増え、detail の storedBeforeRoleId が書く前の保存、保存はそのロールになる）と `#explicitChoiceIsKept`。
  - 調べの報告の「同じことを確かめる側」に無い IT: C04 の `WorkRoleConcurrencyIT#switchAndUnassign`（#8。調べの報告は #9 だけを挙げていた）。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった C05（`#switchToTheStoredRole`）・C07（`#notAssigned`）・C08（`#busy`）は消さなかった。C05 は保存と同じロールへの切り替えで保存を書かないこと（BR7.6）を確かめるが、`WorkRoleSwitchApiIT.Audit#sameStoredRole` は監査の行が増えないことだけを見て、保存の書き込みを見ない。C07 は、失敗の出来事の操作した人・対象の利用者が本人であることと、確かめの後の待ち合わせの点を通らないことを確かめるが、IT が見ない（`WorkRoleSwitchApiIT#notAssigned` は理由・対象のロール・detail なしを、`RoleIdorApiIT#missingIdsOfB5` は 0・負の ID の 409 ROLE_NOT_ASSIGNED だけを見る）。C08 は、Busy で出来事を出さないこと（`WorkRoleConcurrencyIT#twoFirstSwitches` は SUCCESS の行の数だけを見る）と、書いた後の待ち合わせの点を通らないことを確かめるが、IT が見ない。

### EffectivePermissionResolverImpl（実効の権限の解決の口）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 有効な作業ロール（`effectiveWorkRole`） |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 写し（`snapshotFor`） | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ 1つの対象の解決（`resolve`） |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 保存した作業ロールが割り当ての中・グループなし | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 作業ロールに設定がある（明示・継承） | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ DSL が適用されていない |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ ロールが無い |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 対象が今の DSL に無い（無いテーブル・カラム・スキーマ・大文字と小文字だけ違う名前） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| IN | IN-2.6 | └ DB の失敗 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 対象が null |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 直接の割り当て・グループが 1 と 100、設定の行が 1 と 10,000 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 下の階層の明示の値が上を両方向に上書きする |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ カラムだけに明示の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.11 | └ 作業ロールに設定が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.12 | └ DSL を外してから戻す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.13 | └ グループ経由のロールを作業ロールに選び、直接のロールにも設定がある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.14 | └ 保存した作業ロールが割り当ての外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 写しは作業ロールの設定に継承を当てた値・DSL のハッシュを持つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NONE・不可（DSL なしでも作業ロールは持つ・ロールなしは作業ロールなし） |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ 祖先に継承を当てた値 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 例外をそのまま投げる（DB の失敗）・NullPointerException |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ resolve と写しの値がすべての対象（DSL の中と外）で期待の表と一致 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.7 | └ DSL を戻すと設定がまた効く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 作業ロールの設定だけを使い、ほかのロールの設定は使わない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ 割り当て外の保存は最初のロールに読み替え、保存は書き換えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[読み取り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 設定は作業ロールの分だけ1回読む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 設定・祖先を読まない |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 祖先だけを読み、全部の設定は読まない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 作業ロールを決める問い合わせは 4 回で数に依らない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 写しはそれに設定の1回、resolve は祖先の1回で、設定の行の数に依らない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ グループの無い利用者はグループの割り当ての問い合わせを飛ばす（3 回） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C02: `EffectivePermissionResolverImplTest#snapshot` [Unit]
- C03: `EffectivePermissionResolverImplTest#snapshotWithoutRoleOrDsl`（DSL なし） [Unit]
- C04: `EffectivePermissionResolverImplTest#snapshotWithoutRoleOrDsl`（ロールなし） [Unit]
- C05: `EffectivePermissionResolverImplTest#resolve` [Unit]
- C06: `EffectivePermissionResolverImplTest#resolveNone`（DSL に無い対象） [Unit]
- C07: `EffectivePermissionResolverImplTest#resolveNone`（DSL なし） [Unit]
- C08: `EffectivePermissionResolverImplTest#resolveNone`（ロールなし） [Unit]
- C09: `EffectivePermissionResolverImplTest#failureIsThrown`（DB の失敗） [Unit]
- C10: `EffectivePermissionResolverImplTest#failureIsThrown`（null） [Unit]
- C11: `EffectivePermissionQueryCountIT#decideStatements` [IT]
- C12: `EffectivePermissionQueryCountIT#snapshotStatements` [IT]
- C13: `EffectivePermissionQueryCountIT#resolveStatements` [IT]
- C14: `EffectivePermissionQueryCountIT#withoutGroups` [IT]
- C15: `EffectivePermissionConsistencyIT#lowerOverridesUpper`（a） [IT]
- C16: `EffectivePermissionConsistencyIT#columnOnly`（b） [IT]
- C17: `EffectivePermissionConsistencyIT#notSetAndNoWorkRole`（c 設定なし） [IT]
- C18: `EffectivePermissionConsistencyIT#notSetAndNoWorkRole`（d ロールなし） [IT]
- C19: `EffectivePermissionConsistencyIT#noDsl`（e） [IT] — DSL を外して確かめ、戻して確かめる流れを1列にした
- C20: `EffectivePermissionConsistencyIT#namesOutsideTheDsl`（f） [IT]
- C21: `EffectivePermissionConsistencyIT#directAndGroupRoles`（g） [IT]
- C22: `EffectivePermissionConsistencyIT#storedOutsideTheAssignments`（h） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C07（Unit）と C19（IT）は「DSL なし → NONE」、C04・C08（Unit）と C18（IT）は「ロールなし → NONE」、C06（Unit）と C20（IT）は「DSL に無い対象 → NONE」の同じ組。IT は実際の H2 と resolve・写しの一致まで確かめる価値がある。Unit 側の「設定を読まない」（OU-2.3）は IT に無いため、Unit を消す候補にはならない。
- 重複候補: C15〜C22 の8つの組は、domain の PermissionInheritance・PermissionSnapshot・WorkRoleChooser の表と同じ決まりを、resolve と写しの一致として DB の上で確かめる。入口が違うため残す。
- 残した（まとめない）: C01（Unit の「グループが無ければグループの割り当てを読まない」）と C14（IT の問い合わせが 3 回）は同じ決まり。IT は実際の SQL の数で確かめる。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C22 と RoleDeleteCleanupIT#cleansUp の「消した後の作業ロールは残るロールに読み替わる」（RoleAdminService（削除）の表の C07）は似るが、前提（割り当て外の保存・消したロールの保存）が違う。
- 消した（3巡目 層の重なり）: C01（`EffectivePermissionResolverImplTest#effectiveWorkRole`）と、それだけが ◯ を持っていた行 OU-1.1・OU-2.1 は、C15〜C20（`EffectivePermissionConsistencyIT`。割り当ての中のロールを作業ロールに保存した利用者で、`effectiveWorkRole` がそのロールを返す）と C14（`EffectivePermissionQueryCountIT#withoutGroups`。グループの無い利用者はグループの割り当ての問い合わせを飛ばす）に含まれる。読み取り専用のトランザクションは本体の中の手順。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった C02（`#snapshot`）・C03・C04（`#snapshotWithoutRoleOrDsl`）・C05（`#resolve`）・C06〜C08（`#resolveNone`）・C09・C10（`#failureIsThrown`）は消さなかった。C02 は写しが適用中の DSL のハッシュを持つことを確かめるが、IT は DSL が無いときに空になること（C19）だけを見る。C03・C04・C06〜C08 は、DSL・ロールが無いときと DSL に無い対象で設定と祖先を読まないこと（OU-2.3。上の重複候補のメモのとおり）を、C05 は1つの対象では祖先だけを読み、ロールの全部の設定を読まないことを確かめるが、IT の問い合わせの数（C12・C13）は permission_settings の読み取りが1回であることだけを見て、どちらの読み取りかを見ない。C09・C10 は DB の失敗と null の対象で、IT から起こさない入力。

### PermissionInputs（権限の保存と消去の入力の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 保存（`save`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 消去（`clear`） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ テーブルの範囲にテーブルとそのカラム（null の値を含む） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ スキーマの範囲にスキーマ自身 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 範囲の外の対象（スキーマの範囲にテーブル・別のテーブル・別のスキーマ） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 範囲・項目が無い（null・空） |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 主権限が許されない値（知らない名前・小文字） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ カラムに補助権限 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 範囲にカラム |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 同じ対象が重なる |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.9 | └ 名前が空・制御文字・129 文字・テーブルなしのカラム |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-2.10 | └ 前後に空白のある名前 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.11 | └ 正しい消去の対象（カラム・スキーマ） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Valid（順を保ち、null は未設定） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ Invalid（項目の位置と REQUIRED） |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-1.3 | └ Invalid（項目の位置と INVALID_VALUE） |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |
| OU | OU-1.4 | └ Invalid（INVALID_CHARACTER・TOO_LONG） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 前後の空白を取り除かずに受け付ける |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `PermissionInputsTest#validTableScope` [Unit]
- C02: `PermissionInputsTest#schemaScope`（受理） [Unit]
- C03: `PermissionInputsTest#schemaScope`（範囲の外の3件） [Unit]
- C04: `PermissionInputsTest#refusedValues`（範囲・項目なし） [Unit]
- C05: `PermissionInputsTest#refusedValues`（主権限） [Unit]
- C06: `PermissionInputsTest#refusedValues`（カラムの補助権限） [Unit]
- C07: `PermissionInputsTest#refusedValues`（範囲にカラム） [Unit]
- C08: `PermissionInputsTest#refusedValues`（重なり） [Unit]
- C09: `PermissionInputsTest#names`（拒否の5件） [Unit]
- C10: `PermissionInputsTest#names`（前後の空白） [Unit]
- C11: `PermissionInputsTest#clearTargets`（null・空） [Unit]
- C12: `PermissionInputsTest#clearTargets`（重なり） [Unit]
- C13: `PermissionInputsTest#clearTargets`（テーブルなしのカラム） [Unit]
- C14: `PermissionInputsTest#clearTargets`（正しい） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 は domain の PermissionTarget の表の C07（主権限の名前は大文字のちょうどだけ）、C09 は PermissionTargetName の表と同じ決まりを入力の判定の入口で確かめる。項目の位置（`entries[0].main` など）を確かめる価値があり、残す。
- 重複候補: C08 と C12 は「重なりを拒否」を保存と消去で、C04 と C11 は「無い」を保存と消去で確かめる。操作が別のため残す。
- 直した（3巡目 伏せ字）: OU-1.1 から「文字列の形に名前を出さない」を外した（C01 の `#validTableScope` の文字列の表明を消した）。本体の `PermissionInputs` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため。

### RoleTransferSlot（確かめと適用の入口）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[状態]** |  |
| IN | IN-1.1 | └ 空いている | ◯ |
| OU | OU-1 | **[結果]** |  |
| OU | OU-1.1 | └ 取れる（true） | ◯ |
| OU | OU-2 | **[ログ]** |  |
| OU | OU-2.2 | └ ログを出さない | ◯ |

#### 2. 列とテストの対応表
- C03: `RoleTransferSlotTest#noLogOnSuccess` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 と RoleTransferService（確かめ・書き出し）の表の C09（`RoleTransferBusyIT#secondCheckAndApplyAreBusy`）は WARN の形（lockKind だけ・例外なし）を同じように確かめる。IT は実際に適用の最中に断ることまで確かめるため、価値がある。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した（3巡目 層の重なり）: C01（`RoleTransferSlotTest#oneAtATime`）・C02（`#warnWithoutException`）と、それだけが ◯ を持っていた行 IN-1.2・IN-1.3・OU-1.2・OU-2.1 は、RoleTransferService（確かめ・書き出し）の表の C09 と RoleTransferService（適用）の表の C14・C16 に含まれる。C01 は `RoleTransferBusyIT#secondCheckAndApplyAreBusy`（適用が入口を持つ間の確かめと適用は Busy で、先の適用は入口を取れて Applied）と `#slotIsReleasedAfterAnException`（放した後に次の適用が通る）、C02 は同じ `#secondCheckAndApplyAreBusy`（断るたびに WARN が1件で例外を持たず、キーと値が lockKind=ROLE_TRANSFER_SLOT だけ）と `RoleBusyApiIT#slotWarning`（role の web の PCL。決まった文の WARN が1件で、lockKind だけ・exceptionClass なし）に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった C03（`#noLogOnSuccess`）は消さなかった。取れたときにログを出さないことを確かめる IT が無い（`#secondCheckAndApplyAreBusy` は断った2回の間だけのログを捕まえ、`RoleBusyApiIT#slotWarning` は要求の追跡の ID で絞る）。

### RoleTransferService（確かめ・書き出し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 確かめ（`check`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[状態と入力]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい YAML（置き換えと作成を含む） | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 入口がほかに取られている |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ DSL が適用されていない |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 大きさの上限を超える本文 |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 大きさの上限の内でも1行の長さの上限を超える |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ タグを含む YAML |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.7 | └ ちょうど上限の大きさ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ 本文の読み込みが失敗する |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.10 | └ 適用の最中（入口を持たれている） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Checked（ロールの並び・触れないロール・64 桁の指紋） | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Busy |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ DslNotApplied |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ TooLarge |  |  |  | ◯ |  |  | ◯ |  |  |
| OU | OU-1.5 | └ Invalid（TAG_NOT_ALLOWED） |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ TooLarge にならない |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ UncheckedIOException |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[処理]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 書き込み・排他・監査をせず、読み取り専用 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 入口を放す | ◯ |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ DSL と本文を読まない・入口を放さない |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 監査なし |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| OU | OU-2.6 | └ WARN を1件（lockKind だけ・例外なし） |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleTransferServiceTest#check` [Unit]
- C02: `RoleTransferServiceTest#busySlot`（確かめ） [Unit]
- C03: `RoleTransferServiceTest#dslAbsent`（確かめ） [Unit]
- C04: `RoleTransferServiceTest#tooLargeAndInvalid`（大きさ） [Unit]
- C05: `RoleTransferServiceTest#tooLargeAndInvalid`（タグ） [Unit]
- C06: `RoleTransferServiceTest#tooLargeAndInvalid`（ちょうど上限） [Unit]
- C07: `RoleTransferServiceTest#tooLargeAndInvalid`（1行の長さ） [Unit]
- C08: `RoleTransferServiceTest#releaseOnFailure`（読み込みの失敗） [Unit]
- C09: `RoleTransferBusyIT#secondCheckAndApplyAreBusy`（確かめ） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02（Unit。入口がモックで false）と C09（IT。適用の最中の本物の入口）は「入口が取られていれば Busy」の同じ組。IT は実際の重なりと WARN を確かめ、価値がある。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 消した: C10（`RoleTransferStaleIT#dslRemovedAfterCheck` の、DSL を外した後の確かめの1行）（残す側は C03 と、role の web の PCL の表「権限の確かめ」の C21（`RoleTransferApiIT#dslAbsent` の確かめ））。本体の `RoleTransferService#check` は入口を取った直後に DSL の有無を見る1つの分岐で `DslNotApplied` を返し、前に確かめや適用をしたか（C10）どうかで分岐は変わらない。C03 は同じ結果に加えて本文を読まないこと・監査が無いことを、C21 は本物の DSL の提供口を外した状態で API から同じ分岐を通って 409 `DSL_NOT_APPLIED` になることを確かめる。`dslRemovedAfterCheck` の適用の確かめ（RoleTransferService（適用）の表の C21）は残した。
- YAML の読み込みの細かい誤り（版・項目・名前など）は transfer の RoleTransferReader の表にある。
- 直した（3巡目 伏せ字）: C01 の OU-1.1 から「文字列の形に名前を出さない」を外した。`TransferCheckResult` が持つ本体の `TransferPlan` と、書き出しの `TransferExport` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、結果の文字列の表明を消した。C11（`#export`）の書き出しの結果の文字列にロールの名前が出ないことの表明も消した（この表には行を立てていなかった）。
- 消した（3巡目 層の重なり）: C11（`RoleTransferServiceTest#export`）と、それだけが ◯ を持っていた行 IN-1.2・IN-2.9・OU-1.8・OU-2.5 は、`RoleTransferApiIT#export`（設定のあるロールを YAML で書き、取り込みの上限を超えなければ印の見出しが無い）・`RoleTransferExportLimitIT#exportAndSplit`（ちょうど上限で印なし、1 バイト多いと印あり。設定の無いロールを1行で書く）・`RoleTransferApiIT.Audit#applyRow`（書き出しは監査に残さず、接続を1つだけ持つ）に含まれる（role の web の PCL）。入口と store を呼ばないことは本体の中の手順。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01（`#check`）・C02（`#busySlot`）・C03（`#dslAbsent`）は消さなかった。C01 は確かめの結果の触れないロール（ファイルに無い今のロール）を確かめるが、IT が見ない（`RoleTransferApiIT#checkAndApply` は指紋と置き換え・作成の行だけを見る）。C02 は、入口を取れなかった確かめ・適用が入口を放さないこと（持ち主の入口を放さない）と、DSL と本文を読まないことを確かめるが、IT が見ない。C03 は、適用の失敗の出来事の detail（本文を読まずファイルのハッシュが無く、送られた指紋と空のロールの一覧）を確かめるが、IT が見ない（`RoleTransferStaleIT#dslRemovedAfterCheck` は失敗の行の数と設定が変わらないことだけを見る）。C02・C03 の適用の側は RoleTransferService（適用）の表の C02・C03。

### RoleTransferService（適用）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態と入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 確かめた指紋のまま適用（置き換えと作成） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 入口がほかに取られている（モック・本物の適用の最中） |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ DSL が適用されていない（初めから・確かめの後に外す・排他の後に外れる） |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 大きさ・1行の長さの上限を超える |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 版が違う YAML |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 今の設定と同じファイル |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 置き換えるロールが排他の前に消えた |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 書くときに名前のキーの違反 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ ロールの行の排他の待ちの上限切れ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ store が想定しない結果を返す |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 指紋の形が正しくない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ 確かめの後に別の要求で権限を保存 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.14 | └ 確かめの後に置き換えるロールを削除 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.15 | └ 確かめの後に同じ名前のロールを作る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.16 | └ 確かめの後に DSL を差し替える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.17 | └ 書き込みの途中（1,000 件を超えた後）で DB が失敗する |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-1.18 | └ 適用の最中に、そのロールへ割り当てる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Applied（作った数・置き換えた数） | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ Busy |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Rejected（DSL_NOT_APPLIED） |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ TooLarge |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ Invalid（UNSUPPORTED_VERSION） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ Rejected（TRANSFER_STALE） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.7 | └ Rejected（NO_CHANGE） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ Rejected（NAME_DUPLICATE） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ IllegalStateException・IllegalArgumentException |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ RoleStoreUnexpectedException |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[処理]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 待ち合わせ（排他の前後）→ 置き換えるロールの排他 → 計画を作り直して書く → 書いた後の待ち合わせ → 知らせの順 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 書き込み・本文・store を呼ばない |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 入口を放す（例外の後も次の確かめ・適用が通る） |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-2.5 | └ 入口を取る前に断る |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 成功を1件、トランザクションの中で（対象なし・指紋・ファイルのハッシュ・ロールの detail） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 失敗を1件（理由・送られた指紋の detail） |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ 監査なし |  | ◯ |  | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[事後の DB（実際の H2）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 別の要求の後の状態のまま（保存した値・消えたロール・同名のロールに設定なし・前の設定） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-4.2 | └ すべてのロールと設定の行が前と同じ（作るロールも巻き戻る） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.3 | └ 作ったロールと設定の行・成功の監査の行（対象なし・指紋つき）が1件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.4 | └ 割り当ての行は 0、適用の設定は書かれる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ 割り当ての側にロールの行の排他の上限切れのログ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleTransferServiceTest#applySuccess` [Unit]
- C02: `RoleTransferServiceTest#busySlot`（適用） [Unit]
- C03: `RoleTransferServiceTest#dslAbsent`（適用） [Unit]
- C04: `RoleTransferServiceTest#tooLargeAndInvalid`（大きさ・1行の長さ） [Unit]
- C05: `RoleTransferServiceTest#tooLargeAndInvalid`（版） [Unit]
- C07: `RoleTransferServiceTest#noChangeAndVanished`（変更なし） [Unit]
- C08: `RoleTransferServiceTest#noChangeAndVanished`（消えたロール） [Unit]
- C09: `RoleTransferServiceTest#noChangeAndVanished`（排他の後に DSL なし） [Unit]
- C10: `RoleTransferServiceTest#storeOutcomes`（名前の違反） [Unit]
- C11: `RoleTransferServiceTest#storeOutcomes`（排他の上限切れ） [Unit]
- C12: `RoleTransferServiceTest#storeOutcomes`（想定しない結果） [Unit]
- C13: `RoleTransferServiceTest#releaseOnFailure`（指紋の形） [Unit]
- C14: `RoleTransferBusyIT#secondCheckAndApplyAreBusy`（適用） [IT] — 2つ目の適用が Busy で、1つ目が Applied になる
- C15: `RoleTransferBusyIT#assignmentDuringApplyIsBusy` [IT] — 割り当ての側の Busy は RoleAssignmentService の決まり
- C16: `RoleTransferBusyIT#slotIsReleasedAfterAnException` [IT]
- C17: `RoleTransferStaleIT#savedAfterCheck` [IT]
- C18: `RoleTransferStaleIT#deletedAfterCheck` [IT]
- C19: `RoleTransferStaleIT#sameNameCreatedAfterCheck` [IT]
- C20: `RoleTransferStaleIT#dslReappliedAfterCheck` [IT]
- C21: `RoleTransferStaleIT#dslRemovedAfterCheck`（適用） [IT]
- C22: `RoleTransferAtomicityIT#failureRollsBackEverything` [IT]
- C23: `RoleTransferAtomicityIT#successCommits` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02（Unit）と C14（IT）は「入口が取られていれば適用は Busy・監査なし」の同じ組。IT は本物の重なりで確かめ、価値がある。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C03・C09（Unit）と C21（IT）は「DSL なし → DSL_NOT_APPLIED・失敗の監査」の同じ組。C21 は確かめの後に外す流れと状態が変わらないことを確かめる。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C06（Unit の指紋違い）と C17〜C20（IT の確かめの後の変更）は同じ OU（TRANSFER_STALE）。IT は指紋が実際に変わる原因ごとの確かめで、Unit は直接違う指紋を送る。前提が違うため重複ではない。C08（Unit の消えたロール）と C18（IT の削除）は近い。
- 残した（まとめない）: C16 と C22 は同じ失敗のトリガー（FailingSettingTrigger）で適用を例外にする。C16 は入口が放されること、C22 は全部が巻き戻ることを主に確かめるが、C22 も最後に入口が放されることを確かめる（OU-2.4 が重なる）。C16 は C22 にまとめられる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。クラスの文脈も違う（C16 の `RoleTransferBusyIT` は待ち合わせの口を取り込む）。
- 残した（まとめない）: C01（Unit）と C23（IT）は適用の成功と成功の監査1件。C23 は実際の行と監査の行で確かめる。まとめる候補。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C15 の割り当ての Busy は RoleAssignmentService（割り当てと外し）の表の C07（Unit）と同じ OU を本物の排他で確かめる。
- 消した（3巡目 層の重なり）: C06（`RoleTransferServiceTest#stale`）と、それだけが ◯ を持っていた行 IN-1.6・OU-2.3 は、`RoleTransferApiIT#noChangeAndStale`（確かめの後に設定が変わった指紋の適用が 409 ROLE_TRANSFER_STALE）と `RoleTransferApiIT.Audit#staleRow`（違う指紋の適用で、FAILURE の行が1件、理由 ROLE_TRANSFER_STALE、対象なし、detail に送られた指紋。2つ目のトランザクションのため接続を2つ持つ）に含まれる（role の web の PCL）。書き込みをしないことは C17〜C20（確かめの後の変更で STALE になり、別の要求の後の状態のまま）が確かめる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01（`#applySuccess`）・C02（`#busySlot`）・C03（`#dslAbsent`）は消さなかった。C01 は待ち合わせの点を排他の前・排他の後・書いた後の順に通ることを確かめるが、IT が使う APPLY_TRANSFER の点は排他の後だけで、排他の前と書いた後の位置を確かめる IT が無い。C02・C03 は上の RoleTransferService（確かめ・書き出し）の表と同じ理由。

## store

### RoleStore（ロールの排他・作成・名前の変更・権限の書き込み・削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ロールの行の排他（`lockRole`） |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-1.2 | └ ロールの作成（`insertRole`） | ◯ | ◯ |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 権限の書き込み（`writePermissions`） |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-1.4 | └ 名前の変更（`renameRole`） |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 権限の消去（`clearPermissions`） |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ ロールの削除（`deleteRole`） |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[状態]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ほかのトランザクションが確定した同じ名前のキー（大文字と小文字だけ違う） | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ ほかのトランザクションが未確定のまま持つ同じ名前のキー |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ ほかのトランザクションが未確定のままロールの行を持つ |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ ほかのトランザクションで消されたロール |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 無い ID |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 通常（既存の行の上書き・未設定への戻し・行の無い対象の消去を含む） |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ 割り当てと作業ロールの保存が残るロール |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ 割り当てを外した後で、作業ロールの保存だけが残るロール |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ NameTaken（待たない） | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Busy（ROLE_NAME_KEY） |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ Busy（ROLE_ROW） |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ Referenced（ROLE） |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-1.5 | └ RoleMissing |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ Done（消去は消した行の数） |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-2 | **[ログ]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ WARN を1件（lockKind・例外なし） |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3 | **[事後の DB]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 名前のキーの行は1件のまま・未確定の側と重ならない（0 件） | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 設定の行が書かれない |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 設定の行の数と値・ロールの更新の時刻・名前が変わる |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.4 | └ ロールと設定の行が消える |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-3.5 | └ ロールの行が残る |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.6 | └ ロールを指す作業ロールの保存も消える |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleStoreConstraintIT#nameKeyViolationWithoutWaiting` [IT]
- C02: `RoleStoreConstraintIT#nameKeyWaitTimesOut` [IT]
- C03: `RoleStoreConstraintIT#rowLockTimesOut` [IT]
- C04: `RoleStoreConstraintIT#foreignKeyToTheRole` [IT]
- C05: `RoleStoreConstraintIT#normalPath`（無い ID） [IT]
- C06: `RoleStoreConstraintIT#normalPath`（通常の書き込み） [IT] — 作成から削除までの一連の流れを1列にした
- C07: `RoleStoreKeyGuardIT#unassignAndDelete`（割り当てが残る削除） [IT]
- C08: `RoleStoreKeyGuardIT#unassignAndDelete`（外した後の削除） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と RoleStoreTransactions の表の C01（`RoleStoreTransactionsIT#violationThenFailureEvent`）は同じ前提（確定した同じ名前のキー）で NameTaken を確かめる。RoleStoreTransactionsIT は入口と監査まで、C01 は store の結果と行の数を確かめる。まとめる候補。 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C07 と RoleAdminService（削除）の表の C02・C05（Unit。外部キーの違反を store のモックで返す）は、C07 が本物の外部キーで同じ区分になることを確かめる。層の価値がある。
- 残した（まとめない）: C08 の「ロールを指す作業ロールの保存も消える」は RoleAdminService（削除）の表の C07（`RoleDeleteCleanupIT#cleansUp`）と同じ OU。C07 側は業務処理から、C08 は store を直接呼ぶ。まとめる候補。 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C02・C03 の WARN の形は RoleStoreClassifier の表の C11（Unit）と同じ。IT は実際の待ちで確かめる価値がある。

### RoleStore（割り当てと外し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |
| IN | IN-1.1 | └ 利用者への割り当て | ◯ |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ グループへの割り当て |  | ◯ |  | ◯ |  |
| IN | IN-1.3 | └ 利用者・グループからの外し |  |  |  |  | ◯ |
| IN | IN-2 | **[状態（ロールの行を排他せずに store を直接呼ぶ）]** |  |  |  |  |  |
| IN | IN-2.1 | └ 同じ組が確定済み | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 同じ組をほかのトランザクションが未確定のまま持つ |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 無い利用者・無いグループ |  |  |  | ◯ |  |
| IN | IN-2.4 | └ 消えたロール |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 組がある・無い |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |
| OU | OU-1.1 | └ Done | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ AlreadyAssigned（待たない） | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ Busy（ROLE_ASSIGNMENT_KEY）と WARN を1件（lockKind・例外なし） |  |  | ◯ |  |  |
| OU | OU-1.4 | └ Referenced（USER・GROUP・ROLE） |  |  |  | ◯ |  |
| OU | OU-1.5 | └ Done（消したか true・false） |  |  |  |  | ◯ |
| OU | OU-2 | **[事後の DB]** |  |  |  |  |  |
| OU | OU-2.1 | └ 組の行は1件のまま | ◯ | ◯ |  |  |  |
| OU | OU-2.2 | └ 組の行は 0 件 |  |  | ◯ | ◯ |  |
| OU | OU-2.3 | └ 外しても作業ロールの保存は書き換えない |  |  |  |  | ◯ |
| OU | OU-3 | **[入口]** |  |  |  |  |  |
| OU | OU-3.1 | └ 本番の1つ目のトランザクションの入口を通し、UnexpectedRollbackException が出ない | ◯ | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleStoreKeyGuardIT#userAssignmentViolationWithoutWaiting` [IT] — 1回目の成功と2回目の違反を1列にした
- C02: `RoleStoreKeyGuardIT#groupAssignmentViolationWithoutWaiting` [IT] — 同上
- C03: `RoleStoreKeyGuardIT#userAssignmentWaitTimesOut` [IT]
- C04: `RoleStoreKeyGuardIT#foreignKeys`（割り当ての3件） [IT]
- C05: `RoleStoreKeyGuardIT#unassignAndDelete`（外し） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C02 は同じ決まり（確定した組の重なりは待たずに AlreadyAssigned）を利用者とグループで確かめる。表が別で SQL も別のため残す。
- 重複候補: C01・C02 は RoleAssignmentService（割り当てと外し）の表の C05（Unit。AlreadyAssigned をモックで返す）の下の層の確かめ。C04 は同じ表の C06。層が違うため残す。
- グループの側の待ちの上限切れ（Busy）の IT は無い [要確認: 利用者の側の C03 だけで足りるとしたか]。

### RoleStore（作業ロールの保存）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 保存の行が無い（初回） |  |  |  |  | ◯ |  |
| IN | IN-1.2 | └ 保存の行がある |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ ほかのトランザクションが同じ利用者の行を未確定のまま挿入している（上限まで持つ） | ◯ |  |  | ◯ |  |  |
| IN | IN-1.4 | └ ほかのトランザクションの未確定の挿入が待ちの間に確定する |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ ほかのトランザクションの未確定の更新が待ちの間に確定する |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 無い利用者 |  |  |  |  |  | ◯ |
| IN | IN-1.7 | └ 上限切れの後に同じトランザクションで別の利用者を保存する |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ Done |  | ◯ | ◯ |  | ◯ |  |
| OU | OU-1.2 | └ Busy（WORK_ROLE_SELECTION_KEY）と WARN を1件 | ◯ |  |  | ◯ |  |  |
| OU | OU-1.3 | └ Referenced（USER） |  |  |  |  |  | ◯ |
| OU | OU-2 | **[事後の DB]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 行は1件で、後の側の値（ロール・更新の時刻）が残る |  | ◯ | ◯ |  | ◯ |  |
| OU | OU-2.2 | └ 行は 0 件 | ◯ |  |  | ◯ |  | ◯ |
| OU | OU-2.3 | └ 上限切れの後も同じトランザクションの次の保存が通る |  |  |  | ◯ |  |  |
| OU | OU-3 | **[文の数]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 初回は更新と挿入の 2 文、2回目からは更新の 1 文。接続はどちらも 1 本 |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C02: `RoleStoreKeyGuardIT#selectionWaitTimesOut` [IT]
- C04: `WorkRoleSelectionMergeIT#laterWriterWinsAfterTheEarlierInsertCommits` [IT]
- C05: `WorkRoleSelectionMergeIT#existingRowSerializesAndTheLaterValueRemains` [IT]
- C06: `WorkRoleSelectionMergeIT#waitTimeoutIsBusyAndTheTransactionStaysUsable` [IT]
- C07: `WorkRoleSelectionStatementCountIT#statementCounts` [IT] — 初回の挿入と2回目の更新を1列にした。段4で、行が1件で後の側のロールと更新の時刻が残ることの確かめを足した
- C08: `WorkRoleSelectionStatementCountIT#foreignKeyViolationIsReferenced` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02（KeyGuardIT）と C06（MergeIT）は「未確定の挿入を上限まで持たれると Busy・行 0」の同じ組。C06 は同じトランザクションが使い続けられることも確かめ、C02 は WARN を確かめる。同じ層で前提がほぼ同じのため、どちらかにまとめる候補（C06 に WARN の確かめを足して C02 を消す、など）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。C02 は WARN を、C06 は同じトランザクションが使い続けられることを確かめ、どちらも他方に含まれない。
- 消した: C03（`RoleStoreKeyGuardIT#foreignKeys` の作業ロールの保存の1件）（残す側は C08）。どちらも `RoleStore#saveWorkRoleSelection` を無い利用者で呼び、外部キーの違反を同じ区分（`RoleStoreClassifier#toOutcome`）で `Referenced（USER）` にする。C08 は行が書かれないことも確かめる。C03 が通っていた本番の1つ目のトランザクションの入口（`RoleStoreTransactions#inFirst`）で外部キーの違反を例外なく巻き戻すことは、`foreignKeys` に残る割り当ての3件が確かめる。
- 消した: C01（`RoleStoreKeyGuardIT#saveSelection`。段4）（残す側は C07）。段3では、C07 が保存のロールだけを読み直し、更新の時刻（`updated_at`）が後の値になることを確かめなかったため残した（表の OU-2.1 の C07 の ◯ は、更新の時刻の分は写しの誤りだった）。段4で、C07 に行が1件で後の側のロールと更新の時刻が残ることの確かめを足した。どちらも `RoleStore#saveWorkRoleSelection` を同じ利用者で2回呼び、本体の `KeyedUpsertExecutor#upsert` の同じ分岐（初回は更新が 0 行で挿入、2回目は更新が 1 行）を通る（C07 は文の数 2・1 でその分岐を確かめる）。違いは呼び出しを包むトランザクション（C01 は本番の1つ目の入口 `RoleStoreTransactions#inFirst`、C07 は `TransactionTemplate`）だけで、結果が `Done` のときの入口の経路は `RoleStoreKeyGuardIT` に残る割り当ての成功の確かめが通る。今の C07 は C01 の IN・OU（Done・Done、行が1件、後の側のロールと更新の時刻）をすべて確かめる。
- 内部DB を PostgreSQL にしたときの保存の同時実行は Pg-IT に無く、区分だけを RoleStoreClassifier の表で Unit で確かめる。

### RoleStore（一括の反映の書き込み: `applyTransfer`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 置き換えるロール（排他済み）と作るロール（2,499 件のカラムの設定） | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 作るロールの名前のキーが既にある |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 書いた後にトランザクションを巻き戻す（作るロールの設定 1,500 件） |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 何も無い書き込み |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 設定の無い・未設定の値を持つ書き込みの値を作る |  |  |  |  |  | ◯ |
| IN | IN-1.6 | └ 文の時間の上限・バッチの大きさの定数 |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ Done（作った数・置き換えた数・設定の行の数・バッチの数） | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ NameTaken |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ Done（すべて 0） |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ IllegalArgumentException |  |  |  |  |  | ◯ |
| OU | OU-1.5 | └ 文の時間の上限は 10 秒、バッチは 1,000 件 |  |  |  | ◯ |  |  |
| OU | OU-2 | **[事後の DB]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 置き換えたロールは古い行を失い新しい行だけ・更新の時刻が変わる・作ったロールに全件 | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 何も書かれない（既存のロールに設定なし・置き換えるロールの設定はそのまま） |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ JDBC のバッチと Hibernate の作成が一緒に巻き戻る |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleStoreTransferBatchIT#batchesAndReplacement` [IT]
- C02: `RoleStoreTransferBatchIT#nameTaken` [IT]
- C03: `RoleStoreTransferBatchIT#rolledBackTogether` [IT]
- C04: `RoleStoreTransferBatchIT#limitsAndEmpty`（定数） [IT]
- C05: `RoleStoreTransferBatchIT#limitsAndEmpty`（空の書き込み） [IT]
- C06: `RoleStoreTransferBatchIT#limitsAndEmpty`（書き込みの値） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03 と RoleTransferService（適用）の表の C22（`RoleTransferAtomicityIT#failureRollsBackEverything`）は「バッチと作成が一緒に巻き戻る」の同じ OU。C03 は store の層で拒否による巻き戻し、C22 は業務処理の層で DB の失敗による巻き戻しで、前提が違う。まとめる候補。 段4の理由: 入口（通す部品・関数・層）が違う配線の確かめで、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。前提（拒否による巻き戻しと DB の失敗による巻き戻し）も違う。
- 重複候補: C02 と RoleTransferService（適用）の表の C10（Unit。NameTaken をモックで返す）は層が違う。
- C04〜C06 は Spring を起動しなくても確かめられる定数と値の検証で、IT に置く必要は薄い（Unit へ移す候補）。
- 消した（3巡目 伏せ字）: C05 の OU-1.6（書き込みの値の文字列の形は種類と件数だけ）。本体の `TransferWrite` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、`RoleStoreTransferBatchIT#limitsAndEmpty` の文字列の表明を消した。行の OU-1.6 を消した。

### RoleStoreClassifier（排他と書き込みの例外の区分）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[例外]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 排他の上限切れ（LockTimeoutException・H2 の誤りの番号だけの SQLException・デッドロック 40001） | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 名前のキーの一意の違反（制約の名前あり・文だけ） |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ロールへの外部キーの違反（23503・23506） |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 待った後の違反（例外の連なりの奥） |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ ほかの制約・ほかの SQLState・グループの名前のキー・ほかの例外 |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 割り当ての主キーの違反（利用者・グループ） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 作業ロールの保存の主キーの違反（H2 の形・PostgreSQL の形） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 割り当て・保存の表の外部キーの違反（ロール・利用者・グループ） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-1.9 | └ group の表の外部キーの違反 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.10 | └ 作業ロールの保存の待ちの上限切れ（H2 の形・PostgreSQL の lock_not_available） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.11 | └ 保存の手順の取りこぼし（KeyedUpsertLostException） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.12 | └ 行の値を文に含む例外 |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ | ◯ |
| OU | OU-1 | **[区分（`classify`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ LOCK_TIMEOUT | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ NAME_TAKEN |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ REFERENCED_ROLE・REFERENCED_USER・REFERENCED_GROUP |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ UNEXPECTED |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.5 | └ ALREADY_ASSIGNED |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ SELECTION_KEY |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[結果（`toOutcome`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ NameTaken・Referenced・AlreadyAssigned |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ Busy（鍵の種類） |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-2.3 | └ RoleStoreUnexpectedException（元の連なりを持たず、SQLState と知っている制約の名前だけ） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-2.4 | └ 結果・例外の文に行の値を出さない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-3 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ WARN を1件（lockKind と例外のクラス名だけ、例外を渡さない、文に行の値なし） |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4 | **[文字列の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 結果の文字列は種類だけで、持つ値を出さない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleStoreClassificationTest#lockTimeout` [Unit]
- C02: `RoleStoreClassificationTest#nameKey` [Unit]
- C03: `RoleStoreClassificationTest#roleForeignKey` [Unit]
- C04: `RoleStoreClassificationTest#violationAfterWaiting` [Unit]
- C05: `RoleStoreClassificationTest#unexpected` [Unit]
- C06: `RoleStoreClassificationTest#outcomesAndWrapping`（区分できるもの） [Unit]
- C07: `RoleStoreClassificationTest#outcomesAndWrapping`（想定外の3件） [Unit]
- C08: `RoleStoreClassificationTest#lockTimeoutWarnsOnce` [Unit]
- C09: `RoleStoreClassificationTest#toStringHasOnlyTheKind` [Unit]
- C10: `RoleStoreClassificationTest#assignmentPrimaryKeys` [Unit]
- C11: `RoleStoreClassificationTest#selectionPrimaryKey`（H2 の形） [Unit]
- C12: `RoleStoreClassificationTest#assignmentForeignKeys`（role の表） [Unit]
- C13: `RoleStoreClassificationTest#assignmentForeignKeys`（group の表） [Unit]
- C14: `RoleStoreClassificationTest#unexpectedOnAssignmentTables` [Unit]
- C15: `WorkRoleSelectionFailureClassificationTest#h2TimeoutIsBusy` [Unit]
- C16: `WorkRoleSelectionFailureClassificationTest#postgresLockNotAvailableIsBusy` [Unit]
- C17: `WorkRoleSelectionFailureClassificationTest#postgresPrimaryKeyViolationIsBusy` [Unit]
- C18: `WorkRoleSelectionFailureClassificationTest#lostUpsertIsUnexpected` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01（排他の上限切れ → LOCK_TIMEOUT）と C15（H2 の形の上限切れ → 保存の鍵の Busy）は同じ H2 の誤りの番号（HYT00・50200）を使い、区分と結果の層を変えて確かめる。C08 も同じ例外の形で Busy と WARN を確かめる。C15 は鍵の種類が保存のまま届くことの確かめで、C08 と入口（`toOutcome`）も同じため、C08 にまとめられる候補。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C11（H2 の形の保存の主キーの違反）と C17（PostgreSQL の形）は同じ OU で形が違う。内部DB の PostgreSQL の経路の確かめとして両方残す。
- 重複候補: C04 と C10 の後半は「待った後の違反も同じ区分（#14）」を名前のキーと割り当てで確かめる。
- 残した（まとめない）: C07 と C14 は「想定外は SQLState と制約の名前だけ・行の値なし」を表を変えて確かめる。まとめる候補。 段4の理由: C07 は `#outcomesAndWrapping` の中の表明のまとまり（区分できるものの C06 と同じメソッド）で、別のメソッドの C14 と1つの表（`@ParameterizedTest`）にすると流れるケースの数が変わる。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 例外の区分が実際の H2 で同じになることは、store の各表の IT（NameTaken・Busy・Referenced・AlreadyAssigned）で確かめる。

## transfer

### TransferPlanner・TransferPlan（変わる点の一覧）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ファイルと今の設定]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ ファイルのロールが名前のキーで今のロールに当たる（大文字と小文字だけ違う） | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ ファイルにだけあるロール | ◯ | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 今にだけあるロール | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 値が変わる・足される・消える対象と、今の DSL に無い対象 | ◯ | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 今の設定と同じファイル |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 設定の無いロールを作るだけのファイル・空のファイル |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ 書き出した今の設定を読み直したファイル（ランダム） |  |  |  |  |  | ◯ |
| IN | IN-1.9 | └ 食い違う値（変更なのに前後が同じ・消すのに前が未設定・足すのに後が未設定・作るのに ID・指紋の形・未設定の値の設定） |  |  |  |  | ◯ |  |
| OU | OU-1 | **[計画]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 置き換え（今の名前と ID を保つ）と作成（ID なし） | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 変わる点の理由（CLEARED・ADDED・CHANGED）・前後の値・今の DSL にあるかの印 | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 触れないロールの一覧・置き換えるロールの ID | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ ロールは名前のキーの順・監査の要約に数を渡す・変わる点の数 |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 空（変わる点なし） |  |  | ◯ | ◯ |  | ◯ |
| OU | OU-1.6 | └ 作るロールがあれば空でない |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ IllegalArgumentException |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `TransferPlannerTest#replaceAndCreate` [Unit]
- C02: `TransferPlannerTest#countsAndOrder` [Unit]
- C03: `TransferPlannerTest#emptyPlan`（同じ設定） [Unit]
- C04: `TransferPlannerTest#emptyPlan`（作るだけ・空） [Unit]
- C06: `TransferPlannerTest#invariants` [Unit]
- C07: `RoleTransferRoundTripPropertyTest#noChangeAfterRoundTrip` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03（Unit）と C07（Prop）は「今の設定と同じファイル → 空の計画」の同じ OU。C07 は書き出しと読み込みを通した一般化。性質ベースのテストは決まりで必要なため、まとめる候補。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C03 は RoleTransferService（適用）の表の C07（NO_CHANGE）の下の層。
- 消した（3巡目 伏せ字）: C05（`TransferPlannerTest#textHidesNames`。計画と部品の文字列に名前と値を出さない）。本体の `TransferPlan`・`TransferRolePlan`・`TransferChange` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、メソッドごと消した。行の IN-1.8・OU-1.7 を消した。

### TransferFingerprint・RoleTransferPayload（指紋と本文のハッシュ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 同じ中身で Map とロールの並びだけが違う | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ DSL の識別・置き換えるロールの ID・置き換えか作成か・値が違う |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 区切りの文字を含む名前と、分けた名前 |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 指紋の形の判定（小文字 64 桁・大文字・63 桁・null） |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 本文の SHA-256 |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 渡したバイト列を後で変える |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 同じ指紋 | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 違う指紋 |  | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ 小文字 64 桁だけを正しい形とする |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 既知の値と一致 |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 写しを持ち、大きさを返す |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `TransferFingerprintTest#orderIndependent` [Unit]
- C02: `TransferFingerprintTest#sensitive` [Unit]
- C03: `TransferFingerprintTest#noCollisions` [Unit]
- C04: `TransferFingerprintTest#format`（指紋） [Unit]
- C05: `TransferFingerprintTest#format`（SHA-256） [Unit]
- C06: `TransferFingerprintTest#payload` [Unit]（3巡目 伏せ字で、`@DisplayName` を「…and knows its size」に変えた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。指紋が変わる原因を DB の上で確かめる列は RoleTransferService（適用）の表の C17〜C20（`RoleTransferStaleIT`）。C02 はその下の層。
- 直した（3巡目 伏せ字）: C06 の OU-1.5 を「写しを持ち、文字列の形は大きさだけ」から「写しを持ち、大きさを返す」にした。本体の `RoleTransferPayload` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、文字列の表明を消した。

### RoleTransferWriter（権限の YAML の書き出し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 複数のロールと各階層の設定（補助権限だけの対象を含む）・設定の無いロール | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ ロールが無い |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 補助平面の文字・BMP の高い文字・ASCII の名前 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ YAML で別の型・構文に読まれうる名前（真偽・null・数・日付・記号・前後の空白など 37 種） |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ そのまま書ける名前（日本語・下線・空白・記号 7 種） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 引用符と逆斜線を含む名前 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ カラムだけのテーブル・主権限の無いカラム |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 上限の長さの名前（逃がす文字・最も長い逃がし方） |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.9 | └ YAML で特別な意味を持つ語と記号を混ぜたランダムな名前と設定 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[出力]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ロールは渡した順、対象はコードポイント順で決まった形 | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 空の roles |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ コードポイント順（UTF-16 の単位の順と逆になる） |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 二重引用符で書き、読み直すと同じ名前 |  |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 引用符なしで書く |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 逃がして書き、アンカー・別名・タグを書かない |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ カラムだけを書き、主権限の無いカラムは書かない |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 1行の長さの上限の内で、読み直せる |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.9 | └ 読み直すと同じロールの名前と設定 |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleTransferWriterTest#layout`（ロールあり） [Unit]
- C02: `RoleTransferWriterTest#layout`（ロールなし） [Unit]
- C03: `RoleTransferWriterTest#codePointOrder` [Unit]
- C04: `RoleTransferWriterTest#quotedNames`（37 の引数） [Unit] — 同じ IN・OU の行に当たるため1列にまとめた
- C05: `RoleTransferWriterTest#plainNames`（7 つの引数） [Unit] — 同上
- C06: `RoleTransferWriterTest#escapesWithoutAliasesOrTags` [Unit]
- C07: `RoleTransferWriterTest#onlyColumns` [Unit]
- C08: `RoleTransferWriterTest#longestNamesStayWithinTheLineLimit` [Unit]
- C09: `RoleTransferWriterTest#longestEscapedNamesAreReadable` [Unit]
- C10: `RoleTransferRoundTripPropertyTest#roundTrip` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04（37 の具体例）と C10（Prop）は「特別な名前でも読み直すと同じ」の同じ OU。C10 が TRICKY の一覧でほぼ同じ名前を含む。性質ベースのテストは決まりで必要なため、C04 の引数を減らすまとめる候補。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C08 と C09 は同じ IN・OU の組（上限の長さの名前が行の上限に収まり読める）。逃がし方（引用符と逆斜線・U+2028）が違い、C09 は最も長い逃がし方の境界。同じ層のため、どちらかにまとめる候補。 段4の理由: 名前の作り方（引用符と逆斜線の逃がし・U+2028 の逃がし）と確かめる結果（読み直した名前と設定／最も長い行が 700 を超えることと読めること）が違い、データだけが違う同じ形のテスト（共通の決まりの 1）に当たらない。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C01 と RoleTransferService（確かめ・書き出し）の表の C11（`RoleTransferServiceTest#export`）は決まった形の YAML を確かめる点で重なる。C11 は業務処理の入口と取り込みの上限の印を確かめる。3巡目 層の重なりで C11（`RoleTransferServiceTest#export`）を消し、書き出しの YAML と取り込みの上限の印は `RoleTransferApiIT#export`・`RoleTransferExportLimitIT#exportAndSplit` が受け持つ（RoleTransferService（確かめ・書き出し）の表の変換メモ）。
- 直した（3巡目 伏せ字）: C07 の OU-1.7 から「文字列の形に名前を出さない」を外した。本体の `TransferRoleSettings` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、文字列の表明を消した。

### RoleTransferReader（権限の YAML の木の検証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[文書]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ すべての階層を含む正しい文書（前後の空白の名前・空のロール） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 空の roles |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 別の型に見えるキー（true・null・数・~・日付・yes・no）と真偽の値（yes・on・no） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 型は違うが同じ文字列のキー |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 版が違う（2・文字列・小数）とほかの誤りの組 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ version・roles が無く知らないキーがある |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 各階層の知らないキー |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 決まった語・真偽でない値・入れ子が Map でない（11 か所と根・roles・ロール・schemas） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ ロールの名前が空白だけ・65 文字・名前のキーが重なる（大文字と小文字・前後の空白）・64 文字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 対象の名前が 129 文字（各階層）・記号と前後の空白 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ カラムに CREATE・DELETE |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 150 件の誤り |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ 値に秘密の役の文字を書いた誤り |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.14 | └ 誤りの値の食い違い（行なしで桁・行 0・空の位置） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.15 | └ 安全な読み込みの拒否の種類（TOO_LARGE を除く各種） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.16 | └ タグ・集まりの別名・深い入れ子・構文の誤り・1行の上限を超える行（65,536 を超える・ちょうど） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.17 | └ TOO_LARGE を位置なしで写す・空の誤りの一覧 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.18 | └ 展開後の節の数が 500,000 と 500,001 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.19 | └ 書き出した YAML（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[Valid]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ファイルの順のロールと設定（前後の空白を除いた名前） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 空のロール | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ キーを書いたとおりの文字列で読み、真偽の値を読む |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 対象の名前は前後の空白と記号をそのまま |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[Invalid・拒否]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ DUPLICATE_KEY（安全な読み込みの拒否） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ UNSUPPORTED_VERSION だけ（位置つき） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ UNKNOWN_KEY と MISSING_KEY（キーのパス・行） |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ INVALID_VALUE（パスつき） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ INVALID_ROLE_NAME・DUPLICATE_ROLE |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ INVALID_TARGET_NAME で、誤った名前の下は確かめない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ COLUMN_AUX_NOT_ALLOWED |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ 誤りは 100 件まで |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ 誤りは行・桁・パスを持ち、書いた値を持たない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.10 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |
| OU | OU-2.11 | └ 拒否の種類ごとに1件の誤り（位置つき） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.12 | └ TAG_NOT_ALLOWED・TOO_MANY_ALIASES・TOO_DEEP・SYNTAX・TOO_LARGE（行つき） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.13 | └ 上限ちょうどは読める |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.14 | └ 500,000 は中身の確かめに届き、500,001 は TOO_MANY_ALIASES |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RoleTransferReaderTest#allLevels` [Unit]
- C02: `RoleTransferReaderTest#emptyRolesAndTypedKeys`（空の roles） [Unit]
- C03: `RoleTransferReaderTest#emptyRolesAndTypedKeys`（型に見えるキー） [Unit]
- C04: `RoleTransferReaderTest#emptyRolesAndTypedKeys`（同じ文字列のキー） [Unit]
- C05: `RoleTransferReaderTest#unsupportedVersion` [Unit]
- C06: `RoleTransferReaderTest#missingKeys` [Unit]
- C07: `RoleTransferReaderTest#unknownKeys` [Unit]
- C08: `RoleTransferReaderTest#invalidValues` [Unit]
- C09: `RoleTransferReaderTest#roleNames` [Unit]
- C10: `RoleTransferReaderTest#targetNames` [Unit]
- C11: `RoleTransferReaderTest#columnAuxiliary` [Unit]
- C12: `RoleTransferReaderTest#atMostOneHundred` [Unit]
- C13: `RoleTransferReaderTest#positionsWithoutValues`（位置と値なし） [Unit]
- C14: `RoleTransferReaderTest#positionsWithoutValues`（食い違う値） [Unit]
- C15: `RoleTransferReaderTest#readerRefusals`（拒否の種類ごとの引数） [Unit] — 種類の名前が写るだけで IN・OU の行は同じため1列にまとめた
- C16: `RoleTransferReaderTest#realRefusals`（本物の拒否） [Unit]
- C17: `RoleTransferReaderTest#realRefusals`（食い違う値） [Unit]
- C18: `RoleTransferReaderTest#expandedNodeBoundary` [Unit]
- C19: `RoleTransferRoundTripPropertyTest#roundTrip`（読み直しの側） [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C16 のタグ・1行の長さの拒否は RoleTransferService（確かめ・書き出し）の表の C05・C07 と同じ入力（タグ・長い行）を業務処理の入口で確かめる。業務処理側は TooLarge・Invalid への写しを確かめ、層の価値がある。
- 重複候補: C05 と RoleTransferService（適用）の表の C05（版が違う → Invalid）は同じ入力で層が違う。
- 重複候補: C09 のロールの名前の誤りは RoleName の表の判定を読み込みの入口で使い回す確かめ、C10 は PermissionTargetName の表と同じ。パスの付き方を確かめる価値があり、残す。
- 重複候補: C19 は RoleTransferWriter の表の C10 と同じメソッド（往復）を読み込みの側から見たもの。
- 安全な読み込みの部品そのもの（`SafeYamlParser`）のテストは common のパッケージにあり、本ファイルの対象の外。
- 直した（3巡目 伏せ字）: OU-1.1（C01）・OU-2.9（C13）・OU-2.11（C15）から文字列の形の部分（名前と値を出さない・パスも出さない・件数だけ）を外した。本体の `RoleTransferDocument`・`TransferError`・`TransferErrors` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、文字列の表明を消した。C13 の誤りの型が値の欄を持たないこと（record の欄の名前）の確かめは残る。

