# ロールと権限（role）の画面入出力の層と直下のテストの PCL

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/role/RoleBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/role/RoleMigrationCompatibilityIT.java` | [IT]（Spring を起動しない組み込みの H2 と Flyway） |
| `backend/src/test/java/cherry/mastersmith/role/RoleSchemaIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/GroupDeletionWithRoleIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/GroupRoleAssignmentConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/MyPermissionsApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleAdminApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleAdminAuthorizationApiIT.java` | [IT]（2巡目 段3で、もとの `RoleMeAuthorizationApiIT` を組 `Me`（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleAssignmentApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleAuditIT.java` | [IT]（2巡目 段3で、もとの `RoleConnectionUsageIT`・`RoleConflictAuditIT` をまとめ、入力ごとに応答・監査・接続の数を確かめる形にした） |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleAuditWriteFailureIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleBusyApiIT.java` | [IT]（2巡目 段3で、もとの `RoleBusyLogTraceIT` をまとめ、待ちの上限切れごとに応答・監査・WARN・接続の数を確かめる形にした） |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleChangeVisibilityIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleGrantsNoAdminAccessIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleIdorApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleMassAssignmentApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleMetricsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RolePermissionApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleSecretLeakIT.java` | [IT]（段4で、もとの `RoleSecretLeakIT`・`RoleUniqueViolationSecretLeakIT` の2クラスを、`Operations`・`UniqueViolation` の組（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleSelfOperationIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleTransferApiIT.java` | [IT]（段4で、もとの `RoleTransferAuditIT` を組 `Audit`（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleTransferExportLimitIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleTransferLimitsApiIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/RoleTransferTomcatSwallowIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/WorkRoleConcurrencyIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/role/web/WorkRoleSwitchApiIT.java` | [IT]（段4で、もとの `WorkRoleSwitchAuditIT` を組 `Audit`（`@Nested`）にまとめた） |

（`role/testsupport/` などテストの部品は表にしない。接続の数を記録する部品は、段4で group の `testsupport` から `common/testsupport/ConnectionHoldRecorder` へ移した。`role/` の下位パッケージ `domain`・`postgres`・`repository`・`service`・`store`・`transfer` のテストはほかのファイルで扱う。）

## 表の目次

- ロールの管理の API
  - ロールの作成 `POST /api/admin/roles`（21 列）
  - ロールの一覧と詳細 `GET /api/admin/roles`・`GET /api/admin/roles/{roleId}`（9 列）
  - ロールの名前の変更 `PUT /api/admin/roles/{roleId}`（14 列）
  - ロールの削除 `DELETE /api/admin/roles/{roleId}`（6 列）
  - ロールの ID の差し替え（IDOR）（9 列）
- 権限の設定の API
  - 権限の設定の木 `GET /api/admin/roles/{roleId}/permissions/{schemas,tables,columns}`（14 列）
  - 権限の保存 `PUT /api/admin/roles/{roleId}/permissions`（13 列）
  - 権限の消去 `POST /api/admin/roles/{roleId}/permissions/clear`（4 列）
- 割り当ての API
  - 割り当てと外し `POST /api/admin/roles/{roleId}/assignments`・`DELETE .../assignments/{users,groups}/{id}`（19 列）
  - 割り当ての読み取り `GET /api/admin/roles/{roleId}/assignments`・`GET /api/admin/groups/{groupId}/roles`・`GET /api/admin/users/{userId}/roles`（7 列）
  - グループの削除と一覧へのロールの割り当ての反映（group の API）（3 列）
- 同時の操作
  - 同時の操作の順（ロールの行・グループの行・作業ロールの保存）（9 列）
- 自分の API（作業ロール・自分の権限）
  - 作業ロールの読み取りと切り替え `GET /api/me/work-role`・`PUT /api/me/work-role`（18 列）
  - 自分の権限の木 `GET /api/me/permissions/{schemas,tables,columns}`（16 列）
  - 権限の変更の反映と自分自身への操作（5 列）
- 権限の受け渡しの API
  - 権限の書き出し `GET /api/admin/role-transfer/export`（4 列）
  - 権限の確かめ `POST /api/admin/role-transfer/check`（26 列）
  - 権限の反映 `POST /api/admin/role-transfer/apply`（13 列）
- 認可の表
  - 管理の口の認可（主体: 未認証）（20 列）
  - 管理の口の認可（主体: 管理者の印だけを欠く利用者（すべてのスキーマに FULL・CREATE・DELETE のロールを作業ロールに持つ））（21 列）
  - 管理の口の認可（主体: 管理者）（20 列）
  - 管理の口の認可（主体: 停止中の管理者（既存のアクセストークン））（20 列）
  - 自分の口の認可 `/api/me/work-role`・`/api/me/permissions/*`（15 列）
- ログ・指標
  - ログと応答への秘密・個人の値の漏れ（TRACE）（3 列）
  - HTTP の指標のパスの型 `http.server.requests`（1 列）
- 内部DB の表と構造の決まり
  - ロール・権限の設定・割り当て・作業ロールの保存の表（V11・V12）（17 列）
  - 移行の前の版との互換（V11・V12）（6 列）
  - 構造の決まり（role の境界）（8 列）

## 重複候補の要約

28 枚の表・388 列のうち、同じ表の中で IN と OU の組がまったく同じ列は無かった。重複は「片方の列の IN・OU がもう片方に含まれる」形と、「同じ IN を応答・監査・接続の数に分けて別のクラスで確かめる」形で現れる。重複が疑われる列の組は 25 組（消す候補 10 組、まとめる候補 15 組）。

段3（重複を消す）で、下の消す候補の 10 組をすべて消し、あわせて漏れの確かめの INFO の回（`RoleUniqueViolationSecretLeakIT#infoLevel`。残す側は同じクラスの TRACE の回で、本体にログの水準で分かれる経路は無い）と、権限の設定の木の DSL が無いときのカラムの階層（`RolePermissionApiIT#noDsl` の1件。要確認を本体のコードで解いた）を消した。表から外した列は 13 列で、今は 28 枚の表・375 列。列の番号は振り直していない。

段4（重複をまとめる）で、同じ文脈と同じ準備を持つクラスを1つにした。`RoleSecretLeakIT` と `RoleUniqueViolationSecretLeakIT` を `RoleSecretLeakIT` の組（`Operations`・`UniqueViolation`）に、`RoleTransferAuditIT` を `RoleTransferApiIT` の組 `Audit` に、`WorkRoleSwitchAuditIT` を `WorkRoleSwitchApiIT` の組 `Audit` にまとめた（Spring のテストの文脈の起動が6回から3回になった。もとの `RoleSecretLeakIT` と `RoleTransferAuditIT` は待ち合わせの口を取り込んでいなかったが、待ち合わせの口は止める点を決めない限り何もせずに通すため、確かめは変わらない）。`RoleConnectionUsageIT` は、group と写していた準備（起動の決まり文句と内部DB の一時ディレクトリ・要求を1つ送って最大を返す補助）を `AuthApiSpringBootTest` と `common/testsupport/ConnectionHoldRecorder#held` に寄せた。流れるケースの数と確かめは変えていない（列は消していない）。下のまとめる候補のうち、#17 と #19 の一部はクラスをまとめ、ほかは共通の決まりのまとめ方に当たらないため、各表の変換メモに「残した（まとめない）」と理由を書いた。

2巡目 段3（テストの見直し）で、下のまとめる候補のうち #11〜#16・#18・#19 の「同じ入力を応答・監査・接続の数・WARN に分けて別のクラスで起こす」形を、入力ごとに1つのテストで確かめる形にした。`RoleConnectionUsageIT`・`RoleConflictAuditIT` を `RoleAuditIT` に、`RoleBusyLogTraceIT` を `RoleBusyApiIT` にまとめ、応答の側のクラス（`RoleAdminApiIT`・`RolePermissionApiIT`・`RoleAssignmentApiIT`）の同じ入力の段を `RoleAuditIT` へ移し、監査の側の段を `WorkRoleSwitchApiIT#notAssigned`・`RoleAssignmentApiIT#bodyValidation` へ、接続の数を `RoleTransferApiIT.Audit` へ移した。待ち合わせの口（`TestRoleBarrier`）と接続を貸す部品の包み（`ConnectionHoldRecorder`）は、止める点を決めない限り・数えるほかは何もせずに通すため、取り込むクラスを増やしても確かめは変わらない。あわせて、同じ文脈の `RoleMeAuthorizationApiIT` を `RoleAdminAuthorizationApiIT` の組 `Me` にまとめ、移行の履歴の行だけを見る確かめ（`RoleSchemaIT#migrationApplied` と `#assignmentTablesApplied` の V12 の履歴）を消した。Spring のテストの文脈の起動は 4 回減った。表から外した列は 34 列（まとめた列 33・消した列 1）で、今は 28 枚の表・341 列。表明は、移した先のテストにすべて残した（各表の変換メモの「まとめた（2巡目 段3）」）。

**消す候補（同じ層 [IT] で、片方の IN・OU がもう片方に含まれる。段3ですべて消した）**

| # | 表 | 列の組 | 判断 |
|---|---|---|---|
| 1 | ロールの作成 | C03 `RoleAdminApiIT#nameErrors`（空白だけ）が C15 `RoleAuditIT#notAudited`（空白だけの作成）を含む | 消した: C15 の作成の呼び出し（残す側は C03） |
| 2 | ロールの名前の変更 | C05 `RoleAdminApiIT#nameErrors`（65）が C14 `RoleAuditIT#notAudited`（65 文字の改名）を含む | 消した: C14 の改名の呼び出し（残す側は C05） |
| 3 | 権限の保存 | C07 `RolePermissionApiIT#inputErrors`（`entries` が空）と C16 `RoleAuditIT#notAudited`（`entries` が空） | 消した: C16 の保存の呼び出し（残す側は C07） |
| 4 | 権限の保存 | C10 `RolePermissionApiIT#noDsl`（保存）と C15 `RoleAuditIT#rejections`（DSL なし） | 消した: C10 の監査の数の確かめ（残す側は C15。C10 の 409 の確かめは残した） |
| 5 | 作業ロールの読み取りと切り替え | C12 `WorkRoleSwitchAuditIT#sameStoredRole`（段4で `WorkRoleSwitchApiIT.Audit#sameStoredRole`）が C04 `WorkRoleSwitchApiIT#switches`（2回目）を含む | 消した: C04 の2回目の段（残す側は C12） |
| 6 | 作業ロールの読み取りと切り替え | C12 `WorkRoleSwitchAuditIT#sameStoredRole`（段4で `WorkRoleSwitchApiIT.Audit#sameStoredRole`）が C16 `RoleAuditIT#assignmentRejections`（読み取り）を含む | 消した: C16 の作業ロールの読み取り（残す側は C12） |
| 7 | 割り当ての読み取り と IDOR | IDOR の C05 `RoleIdorApiIT#missingIdsOfB5` が C04〜C06 `RoleAssignmentApiIT#missingReadings` を含む | 消した: C04〜C06（残す側は IDOR の C05。メソッドは `userWithoutRoles` に名前を変えて C07 だけが残る） |
| 8 | 割り当てと外し と IDOR | IDOR の C05 が C06・C07 `RoleAssignmentApiIT#refusalsAndSuspendedUser`（存在しない利用者・グループ）を含む | 消した: C06・C07（残す側は IDOR の C05） |
| 9 | 権限の消去 と IDOR | IDOR の C01 `RoleIdorApiIT#missingIds` が C04 `RolePermissionApiIT#targetsOutsideTheDsl`（存在しないロール）を含む | 消した: C04（残す側は IDOR の C01） |
| 10 | 内部DB の表 | C01 `RoleSchemaIT#migrationApplied` と C12 `#assignmentTablesApplied` の `admin_flag` の確かめ | 消した: C01 の `admin_flag` の行（残す側は C12。V11 の履歴の確かめは残した） |

**まとめる候補（IN が同じで OU が分かれる、または決まりで必要なテスト）**

| # | 表 | 列の組 | 判断 |
|---|---|---|---|
| 11 | ロールの作成 | C16・C17・C19（同じ「一意の違反の経路」を3つのクラスで起こす。INFO の回の C18 は段3で消した） | 1つにまとめる候補（C19 は SecretLeak の決まりで必要）。段4でも残した（まとめない）。C19 は段4で `RoleSecretLeakIT.UniqueViolation` に移した。理由は表の変換メモ |
| 12 | ロールの名前の変更 | C10・C13・C18（同じ名前への改名の応答・監査・接続） | まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 13 | ロールの削除 | C06・C09（行を持たれた削除の監査なし・接続の数） | まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 14 | ロールの削除 と IDOR | C02・C05・C08 と IDOR の C01（存在しないロールの削除） | まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 15 | 権限の保存 | C02・C13（同じ本文）、C09・C14（DSL に無い対象）、C17・C18（行を持たれた保存） | まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 16 | 割り当てと外し | C05・C16・C25（割り当て済み）、C09・C19（本文 `{}`） | まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 17 | 作業ロールの読み取りと切り替え | C08・C13（読み替え先を明示に選ぶ） | まとめる候補。段4でまとめた: 2つのクラスを `WorkRoleSwitchApiIT`（組 `Audit`）にまとめた。テストは2つのまま |
| 18 | 作業ロール と IDOR | C06・C15 と IDOR の C05〜C07（存在しないロールへの切り替え） | まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 19 | 権限の反映 | C12・C15（任意の指紋の監査・接続）、C01・C11・C14（反映の状態・監査・接続） | まとめる候補。段4でまとめた（一部）: `RoleTransferAuditIT` を `RoleTransferApiIT` の組 `Audit` にまとめた。テストは別のまま。接続の数の列は残した。理由は表の変換メモ |
| 20 | 権限の確かめ | C10・C12（別名）、C15・C16（重複キー） | DSL の Mandated に当たるため、まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 21 | 権限の設定の木 と 自分の権限の木 | 木の C08・C09 と自分の木の C11〜C13（引数の誤りの 400）、木の C10 と自分の木の C06・C07（DSL なし。木の C11 は段3で消した） | まとめる候補 [要確認: 検証の部品が共通か]。自分の木の C06・C07 は `PermissionSnapshot` の階層ごとに DSL の無いときの分岐が別のため、片方を消さずに残した。段4でも残した（まとめない）。理由は表の変換メモ |
| 22 | 管理の口の認可（管理者の印だけを欠く利用者） | C01〜C20 と C21 `RoleGrantsNoAdminAccessIT#everyAdminEndpointRefuses` | 必須の認可のテストのため、まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 23 | 管理の口の認可（管理者）・自分の口の認可 | 成功の列と、各 API の表の成功の列 | まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 24 | 移行の前の版との互換 | C04 が C01 を含む（前の版の Flyway が先の版で止まらない） | 戻しの確かめの決まりに当たるため、まとめる候補。段4でも残した（まとめない）。理由は表の変換メモ |
| 25 | ロールの作成・作業ロール | `@EnumSource` の2つの失敗の形（作成の C22・C23 と C24・C25、作業ロールの C17・C18） | 失敗の作り方が違うため残す価値あり、まとめる候補にとどめる。段4でも残した（まとめない）: 既に `@EnumSource` の表の形 |

すべて [IT]（H2）の層の中の重複で、層の違う重複（単体テストと結合テスト）は、このファイルの範囲では見つからない。`role/domain`・`role/service`・`role/transfer` の単体テストとの重なり（名前の鍵の決まり、YAML の安全な読み手の上限など）は [要確認] として各表のメモに書いた。

---

## ロールの管理の API

### ロールの作成 `POST /api/admin/roles`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C16 | C19 | C20 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 有効な名前（前後の空白なし） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ 前後に半角・全角の空白を付けた有効な名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空文字 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 空白だけ（半角・全角） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 65 コードポイントの名前 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 改行を含む名前 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 64 コードポイント（サロゲートペアの文字）の名前 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 本文に `name` が無い（`{}`） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 既存のロールと大文字小文字だけが違う名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 既存のロールと全角・半角が違う名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 既存のロールと同じ名前 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[本文の余分な項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `roleId`・`createdAt`・`nameKey`・`createdBy`・`builtIn` を足す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `Accept-Language` なし（既定の日本語） | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `Accept-Language` が英語 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[同時の操作・環境]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 同じ名前の作成が重なり、後の側が重なりの判定を通った後に先の側が確定する（一意の違反の経路 #2） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-4.2 | └ 同じ名前の鍵を、別の作成の要求が確定させずに持ち続ける（待ちの上限切れ #3） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.4 | └ 監査の書き込みが失敗する（追記の失敗） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-4.5 | └ 監査の書き込みが失敗する（接続の失敗） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-4.7 | └ ログの水準が TRACE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201、項目は `roleId`・`name`・`createdAt`・`updatedAt` だけ、`name` は前後の空白を除いた値、`createdAt` と `updatedAt` が同じ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 201 |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `REQUIRED` |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `TOO_LONG` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `INVALID_CHARACTER` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400 `VALIDATION_FAILED`（`fieldErrors` は見ない） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 409 `ROLE_NAME_DUPLICATE` |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1.8 | └ 409 `ROLE_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.9 | └ Problem Details（`application/problem+json`、`status`・`code`・`title`・`type`） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ `title` が日本語の決まった文 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ `title` が英語の決まった文 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.12 | └ `title`・`detail` に名前・ID を含まず、本文に `Exception`・`PUBLIC.` を含まない |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.13 | └ 応答に `builtIn`・`createdBy`・`nameKey` が無く、`roleId`・`createdAt` はサーバーが決めた値 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.14 | └ 先の側は 201、後の側は 409 `ROLE_NAME_DUPLICATE` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.15 | └ 先の側は放すまで終わらず 201、後の側は 409 `ROLE_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.16 | └ 先の側は 201、後の側は 409（`code` は見ない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.17 | └ 負けた側の応答の本文に一意の違反の文（制約の名前・違反の文・`could not execute statement`）を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 作ったロールが詳細（作成の応答と同じ）と一覧（`items`・`page`・`size`=20・`total`、行は `userCount` 0・`groupCount` 0）で読める | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `name_key` は小文字にした名前、指定した `roleId` の行は無い |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 同じ名前の鍵の行は1行だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ |
| OU | OU-2.4 | └ ロールの行が作られている |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `ROLE_CREATED` の SUCCESS が1行（操作した人・対象のロール・`traceId`、detail に名前、利用者・グループ・入力のメールは空） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `ROLE_CREATED` の FAILURE が1行（理由 `ROLE_NAME_DUPLICATE`、対象のロールは空、detail に名前） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 監査の行が増えない（ROLE_ の行） |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ `ROLE_CREATED` の FAILURE が増えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.5 | └ 監査の行に一意の違反の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ `AuditEventListener` の ERROR が1件（種類・結果・操作した人・対象のロール・detail をキーと値で持ち、メールを含まない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-4.2 | └ 監査の書き込みを再試行しない（保存の呼び出しが1回） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-4.3 | └ 応答の `traceId` の排他の WARN（`lockKind` は `ROLE_NAME_KEY`、`exceptionClass` あり）がちょうど1行、項目は決まったものだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.4 | └ ログに名前の鍵・排他や違反の例外の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.5 | └ ログに一意の違反の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.6 | └ ログにメソッドの呼び出しの追跡（`ENTER RoleAdminService#create`）が出ている |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5 | **[接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAdminApiIT#create` [IT] — 作成の応答の形と、詳細・一覧での読み直し
- C02: `RoleAdminApiIT#nameErrors`（空文字・作成） [IT]
- C03: `RoleAdminApiIT#nameErrors`（空白だけ・作成） [IT]
- C04: `RoleAdminApiIT#nameErrors`（65 コードポイント・作成） [IT]
- C05: `RoleAdminApiIT#nameErrors`（改行・作成） [IT]
- C06: `RoleAdminApiIT#nameErrors`（`{}`） [IT]
- C07: `RoleAdminApiIT#nameErrors`（64 コードポイント） [IT] — 監査の数の確かめより後に流すため OU-3.3 は付けない
- C08: `RoleAdminApiIT#duplicates`（小文字にした名前の作成） [IT]
- C09: `RoleAdminApiIT#duplicates`（全角の名前の作成） [IT]
- C10: `RoleAdminApiIT#problemDetails`（日本語） [IT]
- C11: `RoleAdminApiIT#problemDetails`（英語） [IT] — `code` は見ていない
- C12: `RoleMassAssignmentApiIT#createIgnoresExtraFields` [IT]
- C13: `RoleAuditIT#successes`（作成の段） [IT] — 作成・改名・保存・消去・削除の一連の流れを段ごとに列へ分けた。2巡目 段3で、同じ作成の接続の数（もとの C26 `RoleConnectionUsageIT#successAndReads`（作成））をこの列にまとめた
- C14: `RoleAuditIT#rejections`（同じ名前の作成） [IT] — 2巡目 段3で応答の code と接続の数を足した
- C16: `RoleAuditIT#createViolation` [IT] — 2巡目 段3で、もとの `RoleConflictAuditIT#createViolation` と C17 `RoleConnectionUsageIT#violation`（接続の数）を1つのテストにまとめた
- C19: `RoleSecretLeakIT.UniqueViolation#traceLevel` [IT] — 段4で `RoleUniqueViolationSecretLeakIT` から組 `UniqueViolation` へ移した
- C20: `RoleBusyApiIT#nameKeyTimeout` [IT] — 2巡目 段3で、C21 `RoleBusyLogTraceIT#oneWarningPerBusy`（名前の鍵）の WARN とログの確かめをこの列にまとめた
- C22: `RoleAuditWriteFailureIT#successIsKept`（`APPEND_FAILURE`） [IT]
- C23: `RoleAuditWriteFailureIT#successIsKept`（`CONNECTION_FAILURE`） [IT]
- C24: `RoleAuditWriteFailureIT#rejectionIsKept`（`APPEND_FAILURE`） [IT]
- C25: `RoleAuditWriteFailureIT#rejectionIsKept`（`CONNECTION_FAILURE`） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C15（`RoleAuditIT#notAudited` の空白だけの作成の呼び出し）（残す側は C03）。半角の空白だけ（C15）も半角と全角の空白（C03）も、`RoleName.parse` の前後の空白を除いた後が空の分岐で `INVALID_BLANK` になり、業務処理は監査を書く前に `InvalidName` を返す。C03 は 400 と `fieldErrors` に加えて `ROLE_` の監査の行が増えないことを確かめる。`notAudited` のほかの呼び出しは残した。
- 重複候補: C13（`RoleAuditIT#successes` の作成）と C22・C23（監査の書き込みの失敗）は別の条件。C14（同名の作成の FAILURE の監査）と C16（違反の経路の FAILURE の監査）は OU-3.2 が同じだが IN-4.1 の経路が違う（判定で拒否か、一意の違反で拒否か）→ 両方に価値あり。
- 消した: C18（`RoleUniqueViolationSecretLeakIT#infoLevel`。段3）（残す側は C19）。本体にログの水準で分かれる経路は無く（`isTraceEnabled` などの分岐は無い）、水準で変わるのは追跡の仕組み（`TraceAspect`・`LockFailureSafeTraceInterceptor`）が TRACE のときに呼び出しを包んでログを足し、同じ例外を投げ直すことだけのため、TRACE の出力は INFO の行を含む。C19 は同じ重なりで同じ確かめ（応答・ログ・監査の行）をし、追跡が有効なことも確かめる。
- 残した（まとめない）: C17（`RoleConnectionUsageIT#violation`）・C19（`RoleUniqueViolationSecretLeakIT#traceLevel`。段4で `RoleSecretLeakIT.UniqueViolation#traceLevel`）・C16（`RoleConflictAuditIT#createViolation`）は同じ「違反の経路」を3回起こしている。確かめる OU は接続の数・漏れ・監査と分かれるが、起こし方（`TestRoleBarrier` の `AFTER_CHECK`）は同じ → 1つのテストにまとめる候補。C19 は `SecretLeakIT` の決まりの必要なテストのため、まとめる候補にとどめる。 段4の理由: 同じ IN で別の確認事項（接続の数・漏れ・監査）を見るテストで、どれも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない: C17 の `RoleConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。C19 は機能ごとの漏れの確かめのクラス（決まりで要る）の組で、段4で `RoleSecretLeakIT` にまとめた。C16 の `RoleConflictAuditIT` は段4の後の `RoleSecretLeakIT` と同じ文脈だが、機能ごとの漏れの確かめのクラスに監査の確かめを入れると決まりで要るクラスの役目が混ざるため、別のクラスのまま残した。
- 残した（まとめない）: C22 と C23、C24 と C25 は `@EnumSource` の2つの値（追記の失敗・接続の失敗）で、同じ IN・OU の組を失敗の種類だけ変えて流す。失敗の作り方が違うため、別の列として残す価値はある。 段4の理由: 既に `@EnumSource` の表の形で、行（失敗の作り方）は別の確かめ。
- C08（大文字小文字だけ違う → 409）と C09（全角 → 201）は名前の鍵の決まりの両面。名前の値の決まりの単体テスト（`role.domain`）と重なる可能性がある [要確認: `role/domain` の PCL と見比べる]。
- まとめた（2巡目 段3）: 同じ入力を応答・監査・接続の数・WARN に分けて別のクラスで起こしていた列を、入力ごとに1つのテストにした（role-web の重複候補の要約の #11）。C16（監査）と C17（接続の数）は同じ「違反の経路 #2」（`TestRoleBarrier` の `AFTER_CHECK`）で、`RoleAuditIT#createViolation` の1つのテストにまとめた（C17 の列を C16 に寄せた）。C20（`RoleBusyApiIT#nameKeyTimeout`）と C21（`RoleBusyLogTraceIT` の名前の鍵）は、同じ名前の鍵を確定させずに持つ相手（アプリの作成の要求か別の接続か）を待つ上限切れで、本体の同じ書き込み（`RoleStore#insertRole` の `flushed(ROLE_NAME_KEY, …)`）の上限切れの分岐（`RoleStoreClassifier#toOutcome` で WARN を1行出して `Busy`）を通る。C20 に WARN とログの確かめを足し、C21 の列を C20 に寄せた（IN-4.3 の行は消えた）。C13（`RoleAuditIT#successes` の作成）と C26（`RoleConnectionUsageIT#successAndReads` の作成）は同じ有効な名前の作成で、C26 の列を C13 に寄せた。C14 に応答の code と接続の数を足した（同じ入力の応答は C10 にもあるが、C10 は Problem Details の文言を見る別の確かめのため残す）。C19（`RoleSecretLeakIT.UniqueViolation#traceLevel`）は機能ごとの漏れの確かめのクラス（決まりで要る）に残した。

### ロールの一覧と詳細 `GET /api/admin/roles`・`GET /api/admin/roles/{roleId}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧の引数]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 引数なし |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.2 | └ `page=0` | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ `page` が整数でない |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 受け付けない `size` を指定（21 件以上のロール） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 最後より後の `page`（21 件以上のロール） |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[詳細の `roleId`]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 存在するロール |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 存在しないロール（最大値） |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-1.2 | └ 400 `VALIDATION_FAILED` | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `items` は 20 件で `roleId` の昇順（`size` は効かない） |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ `items` は空、`page` は指定の値、`total` は件数以上 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 404（`code` は見ない） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.6 | └ `title` が日本語の決まった文、`title`・`detail` に ID を含まず、本文に `Exception`・`PUBLIC.` を含まない |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[監査]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 監査の行が増えない |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3 | **[接続]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  |  |  | ◯ |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleAdminApiIT#paging`（`page=0`） [IT]
- C02: `RoleAdminApiIT#paging`（`page=abc`） [IT]
- C03: `RoleAdminApiIT#paging`（`size=5`） [IT]
- C04: `RoleAdminApiIT#paging`（`page=9999`） [IT]
- C05: `RoleAdminApiIT#problemDetails`（存在しないロールの詳細） [IT] — `code` は見ていない
- C06: `RoleAuditIT#reads`（一覧） [IT] — 2巡目 段3で、もとの `RoleAuditIT#notAudited`（一覧）と C10 `RoleConnectionUsageIT#successAndReads`（一覧）をまとめた
- C07: `RoleAuditIT#reads`（`page=0`） [IT]
- C08: `RoleAuditIT#reads`（詳細） [IT] — 2巡目 段3で C11 `RoleConnectionUsageIT#successAndReads`（詳細）をまとめた
- C09: `RoleAuditIT#reads`（存在しないロールの詳細） [IT] — 2巡目 段3で C12 `RoleConnectionUsageIT#rejectionAndBusy`（存在しないロールの詳細）をまとめた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ IN・OU の組の列は無い。C01 と C02 は `page` の誤りの2つの形（0 と整数でない）で、どちらも 400 `VALIDATION_FAILED`。入力の検証の単体テストがあれば片方は消す候補 [要確認: `role/web` に単体テストは無い。ほかの PCL で一覧の引数の検証を確かめているか]。
- 存在しないロールの詳細の 404 `ROLE_NOT_FOUND` は、表「ロールの ID の差し替え（IDOR）」の C01〜C03 でも確かめている（そちらは最大値・0・負の3つ）。C05・C12 の詳細の 404 は IDOR の C01 と IN が同じで OU が違う（title の文・接続の数）→ 残す価値あり。
- `RoleAdminApiIT#create` の一覧の形（`size` 20・行の数の項目）は表「ロールの作成」の OU-2.1 に載せた。
- まとめた（2巡目 段3）: C06 と C10、C08 と C11、C09 と C12 は同じ読み取りを、監査が残らないこと（`RoleAuditIT#notAudited`）と接続の数（`RoleConnectionUsageIT`）に分けて別のクラスで起こしていた。`RoleAuditIT#reads` の1つのテストで、読み取りごとに応答・接続の数を確かめ、最後に監査の行が増えないことを確かめる形にまとめた（C10〜C12 の列を C06・C08・C09 に寄せた）。

### ロールの名前の変更 `PUT /api/admin/roles/{roleId}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C11 | C12 | C13 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 有効な新しい名前 | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ 空文字 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空白だけ（半角・全角） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 65 コードポイントの名前 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 改行を含む名前 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ ほかのロールと大文字小文字だけが違う名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ 自分の名前の大文字小文字だけを変えた名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ 今と同じ名前 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[対象のロール]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 存在するロール | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ 削除済みのロール |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `roleId` が整数でない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3 | **[本文の余分な項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `roleId`・`createdAt` を足す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[同時の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 2つのロールを同じ名前へ変える要求が重なり、後の側が判定を通った後に先の側が確定する（#2） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.2 | └ 別の要求（削除）がロールの行の排他を持ち続ける（#5） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `REQUIRED` |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `TOO_LONG` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `name` の `INVALID_CHARACTER` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400（`code` は見ない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 409 `ROLE_NAME_DUPLICATE` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ 409 `ROLE_NO_CHANGE` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ 404 `ROLE_NOT_FOUND` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 409 `ROLE_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.10 | └ 409（`code` は見ない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.11 | └ 先の側は 204、後の側は 409 `ROLE_NAME_DUPLICATE` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 詳細の `name` が新しい名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ `ROLE_ID`・`CREATED_AT` は変わらず、`NAME` だけが変わる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 先の側のロールが新しい名前になり、後の側のロールは変わらない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `ROLE_RENAMED` の行が1行、detail に前と後の名前 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ `ROLE_RENAMED` の FAILURE が1行（理由 `NO_CHANGE`、操作した人・対象のロール、detail に名前） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ 後の側のロールの `ROLE_RENAMED` の FAILURE（`ROLE_NAME_DUPLICATE`）が1行 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 監査の行が増えない（ROLE_ の行） |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 対象のロールの `ROLE_RENAMED` の行が無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAdminApiIT#lifecycle`（改名） [IT] — 改名・削除・削除の後の操作の一連の流れを段ごとに列へ分けた
- C02: `RoleAdminApiIT#lifecycle`（削除の後の改名） [IT]
- C03: `RoleAdminApiIT#nameErrors`（空文字・改名） [IT]
- C04: `RoleAdminApiIT#nameErrors`（空白だけ・改名） [IT]
- C05: `RoleAdminApiIT#nameErrors`（65 コードポイント・改名） [IT]
- C06: `RoleAdminApiIT#nameErrors`（改行・改名） [IT]
- C07: `RoleAdminApiIT#nameErrors`（`roleId` が `abc`） [IT]
- C08: `RoleAdminApiIT#duplicates`（ほかのロールの名前の大文字） [IT]
- C09: `RoleAdminApiIT#duplicates`（自分の名前の大文字） [IT]
- C11: `RoleMassAssignmentApiIT#renameIgnoresExtraFields` [IT]
- C12: `RoleAuditIT#successes`（改名の段） [IT] — 2巡目 段3で C17 `RoleConnectionUsageIT#successAndReads`（改名）の接続の数をまとめた
- C13: `RoleAuditIT#rejections`（同じ名前への改名） [IT] — 2巡目 段3で、C10 `RoleAdminApiIT#duplicatesAndNoChange`（同じ名前をもう一度。409 `ROLE_NO_CHANGE`）と C18 `RoleConnectionUsageIT#rejectionAndBusy`（同じ名前への改名。接続の数）をまとめた
- C15: `RoleAuditIT#renameViolation` [IT] — 2巡目 段3で `RoleConflictAuditIT` から移した
- C16: `RoleBusyApiIT#rowLockTimeout`（改名） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C14（`RoleAuditIT#notAudited` の 65 文字への改名の呼び出し）（残す側は C05）。同じ入力（65 文字）を同じ `RoleName.parse` の長さの分岐で拒み、業務処理は排他と監査の前に `InvalidName` を返す。C05 は 400 と `fieldErrors` に加えて `ROLE_` の監査の行が増えないことを確かめる。
- 残した（まとめない）: C10（同じ名前 → 409 `ROLE_NO_CHANGE`）・C13（同じ名前 → FAILURE の監査）・C18（同じ名前 → 409 と接続 2）は IN が同じで OU が分かれる。1つのテストで応答・監査・接続をまとめて確かめる形にまとめる候補。 段4の理由: 同じ IN で別の確認事項（応答・監査・接続の数）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない（共通の決まりの 2）: `RoleAuditIT` はロールの操作の監査を口をまたいで確かめるクラスで、準備と対象の口の範囲が応答の側のクラスと違う。`RoleConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。
- 名前の誤り（C03〜C06）は作成（表「ロールの作成」の C02〜C05）と同じ `Map` の値で回している。同じ検証の部品を通るなら作成か改名の片方で足りる可能性がある [要確認: 作成と改名で入力の検証の経路が共通か]。
- まとめた（2巡目 段3）: C10（同じ名前 → 409 `ROLE_NO_CHANGE`）・C13（監査）・C18（接続の数）を `RoleAuditIT#rejections` の同じ名前への改名の段にまとめた（role-web の重複候補の要約の #12）。本体の改名は排他の後に `RoleName#sameAs` で今の名前と文字どおり同じかを見て `NO_CHANGE` を返す（`RoleAdminService#rename`）。C10 の「大文字だけの改名の後にもう一度同じ名前」と C13 の「今の名前と同じ名前」は、どちらもこの同じ分岐を通る。C10・C18 の列を C13 に寄せた。C12 と C17（成功の改名の監査と接続の数）も同じテストにまとめた。

### ロールの削除 `DELETE /api/admin/roles/{roleId}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象のロール]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 割り当てが無いロール（権限の設定あり） | ◯ |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 割り当てが無いロール（権限の設定なし） |  |  |  |  |  | ◯ |
| IN | IN-1.3 | └ 利用者1人とグループ1つが割り当て済み |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 削除済み、または存在しないロール |  | ◯ |  |  | ◯ |  |
| IN | IN-2 | **[同時の操作]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 別の接続がロールの行を `FOR UPDATE` で持つ |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204 | ◯ |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 404 `ROLE_NOT_FOUND` |  | ◯ |  |  | ◯ |  |
| OU | OU-1.3 | └ 409 `ROLE_IN_USE`、`assignedUsers`・`assignedGroups` の数を持ち、本文に利用者の表示名を含まない |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ `code` が `ROLE_BUSY` |  |  |  |  |  | ◯ |
| OU | OU-1.5 | └ 404（`code` は見ない） |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ 409（`code` は見ない） |  |  |  |  |  | ◯ |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 詳細が 404 `ROLE_NOT_FOUND`、権限の設定の行も 0 | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ ロールの行が残る |  |  | ◯ |  |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ `ROLE_DELETED` の行が1行（削除の後も対象のロールの ID を持ち、detail に名前） |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ `ROLE_DELETED` の FAILURE が1行（理由 `ROLE_NOT_FOUND`、対象のロールは要求の ID、detail は空） |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ 監査の行が増えない |  |  |  |  |  | ◯ |
| OU | OU-4 | **[接続]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  | ◯ | ◯ |  |
| OU | OU-4.2 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleAdminApiIT#lifecycle`（削除） [IT]
- C02: `RoleAdminApiIT#lifecycle`（2回目の削除） [IT]
- C03: `RoleAssignmentApiIT#deleteInUse` [IT]
- C04: `RoleAuditIT#successes`（削除の段） [IT] — 2巡目 段3で C07 `RoleConnectionUsageIT#successAndReads`（削除）の接続の数をまとめた
- C05: `RoleAuditIT#rejections`（存在しないロールの削除） [IT] — 2巡目 段3で応答の code と、C08 `RoleConnectionUsageIT#rejectionAndBusy`（存在しないロールの削除）の接続の数をまとめた
- C06: `RoleBusyApiIT#deleteWhileRowHeld` [IT] — 2巡目 段3で、もとの `RoleAuditIT#notAudited`（行を持たれた削除）と C09 `RoleConnectionUsageIT#rejectionAndBusy`（行を持たれた削除）を1つのテストにまとめた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06 と C09 は同じ状況（別の接続が `FOR UPDATE` で持つ）を別のクラスで作り、`ROLE_BUSY` の監査なしと接続の数を分けて確かめる。1つのテストにまとめる候補。 段4の理由: 同じ IN で別の確認事項（応答・監査・接続の数）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない（共通の決まりの 2）: `RoleAuditIT` はロールの操作の監査を口をまたいで確かめるクラスで、準備と対象の口の範囲が応答の側のクラスと違う。`RoleConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。
- 残した（まとめない）: C02・C05・C08 はどれも存在しないロールの削除で、OU が応答・監査・接続に分かれる。表「ロールの ID の差し替え（IDOR）」の C01 も同じ削除を含む → 監査の列（C05）と IDOR の監査の数の確かめが重なる。まとめる候補。 段4の理由: 同じ IN で別の確認事項（応答・監査・接続の数）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない（共通の決まりの 2）: `RoleAuditIT` はロールの操作の監査を口をまたいで確かめるクラスで、準備と対象の口の範囲が応答の側のクラスと違う。`RoleConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。IDOR の表は認可の決まりで要る。
- 同時の削除と割り当ての順（#1）は表「同時の操作の順」に載せた。
- まとめた（2巡目 段3）: C06 と C09（別の接続が `FOR UPDATE` で行を持つ削除。監査なしと接続の数）を `RoleBusyApiIT#deleteWhileRowHeld` の1つのテストにまとめ（role-web の重複候補の要約の #13）、C05 と C08（存在しないロールの削除。監査と接続の数）を `RoleAuditIT#rejections` の同じ段にまとめた（#14。応答の code も足した）。C04 と C07（成功の削除の監査と接続の数）も同じテストにまとめた。C02（`RoleAdminApiIT#lifecycle` の削除済みのロール）と IDOR の C01（認可の決まりで要る）は残した。

### ロールの ID の差し替え（IDOR）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[差し替える口]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ロールの ID を差し替える: 詳細・改名・削除・スキーマ・テーブル・カラム・保存・消去の8つ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ ロールの ID を差し替える: 割り当ての一覧・利用者の割り当て・グループの外し |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 相手の ID を差し替える: 利用者の割り当て・グループの割り当て・利用者の外し・グループの外し |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ 相手の ID を差し替える: グループのロール・利用者のロールの読み取り |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.5 | └ 作業ロールの切り替えのロールの ID を差し替える |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.6 | └ 詳細・削除・スキーマのロールの ID |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.7 | └ ほかのロールの割り当ての組を、別のロールの ID を通して外す |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 自分に割り当てられていないロールへ作業ロールを切り替える |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[差し替える値]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 存在しない ID（最大値） | ◯ |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 0 |  | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 負の値 |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 整数でない値（`abc`・`1.5`・`x`） |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 存在するほかのロールの ID |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 8つすべて 404 `ROLE_NOT_FOUND` | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ ロールの ID の差し替えは 404 `ROLE_NOT_FOUND` |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ 利用者の割り当ては 404 `USER_NOT_FOUND`、グループの割り当ては 404 `GROUP_NOT_FOUND`、外しは 409 `ROLE_NO_CHANGE` |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ グループのロールは 404 `GROUP_NOT_FOUND`、利用者のロールは 404 `USER_NOT_FOUND` |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.5 | └ 409 `ROLE_NOT_ASSIGNED` |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |
| OU | OU-1.6 | └ 400 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ 409 `ROLE_NO_CHANGE` |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[状態と監査]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 要求の ID で `ROLE_NOT_FOUND` の FAILURE の監査が4行増える（変える操作の4つ分。読み取りの4つは残らない） | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ ロール・権限の設定の行が変わらない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-2.3 | └ 割り当て・作業ロールの保存の行も変わらない |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-2.4 | └ 持ち主のロールの割り当てが残る |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.5 | └ 作業ロールの保存が無いまま |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleIdorApiIT#missingIds`（最大値） [IT]
- C02: `RoleIdorApiIT#missingIds`（0） [IT]
- C03: `RoleIdorApiIT#missingIds`（負） [IT]
- C04: `RoleIdorApiIT#notAnInteger` [IT]
- C05: `RoleIdorApiIT#missingIdsOfB5`（最大値） [IT]
- C06: `RoleIdorApiIT#missingIdsOfB5`（0） [IT]
- C07: `RoleIdorApiIT#missingIdsOfB5`（負） [IT]
- C08: `RoleIdorApiIT#otherRolesPair`（ほかのロールの組の外し） [IT]
- C09: `RoleIdorApiIT#otherRolesPair`（割り当てられていないロールへの切り替え） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 同じ IN・OU の組の列は無い（C01〜C03、C05〜C07 は ID の値だけが違う）。0 と負は ID の検証の同じ分岐を通るとみられ、片方は消す候補 [要確認: 0 と負で経路が分かれるか]。ただし IDOR は認可の決まりに当たるため、まとめる候補にとどめる。 段4の理由: 1つのメソッドの中の表明のまとまりで、代表の1件に絞る形は共通の決まりの 4 に当たり（段4の依頼で個別に挙げたテストではない）、`@ParameterizedTest` にすると流れるケースの数が変わるため。IDOR は認可の決まりで要る。
- ほかの表との重なり: 存在しないロールの削除（C01 の一部）は表「ロールの削除」の C02・C05・C08、作業ロールの存在しないロール（C05 の一部）は表「作業ロールの読み取りと切り替え」の C06 と同じ IN。OU も 409 の code で同じ → 作業ロールは `WorkRoleSwitchApiIT#notAssigned` と重なる。存在しない利用者・グループの割り当てと、存在しない ID の割り当ての読み取り、存在しないロールの権限の消去は、`RoleAssignmentApiIT`・`RolePermissionApiIT` の側の狭い確かめを段3で消し、C01・C05 に寄せた（表「割り当てと外し」・「割り当ての読み取り」・「権限の消去」の変換メモ）。
- C01〜C03 の OU-2.1 は口ごとではなく、8つの合計で「4行増える」を確かめている。どの口が残したかは口ごとには確かめていない。

## 権限の設定の API

### 権限の設定の木 `GET /api/admin/roles/{roleId}/permissions/{schemas,tables,columns}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 | C14 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 見本の DSL を適用済み | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 名前に記号（スラッシュ・ドット・セミコロン・パーセント・空白）を含む DSL を適用済み |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ DSL が無い |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[ロールの設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ スキーマに明示の設定（FULL・create 可）と、今の DSL に無いスキーマのカラムの設定 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ スキーマ（FULL・delete 可）・テーブル（READ）・カラム（NONE）・別のテーブル（NONE）の設定 |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 今の DSL に無いテーブルの設定 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-3 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ スキーマの階層 | ◯ |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-3.2 | └ スキーマの階層（`Accept-Language` が英語） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ テーブルの階層 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ カラムの階層 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.5 | └ 記号を含むスキーマ名でテーブルの階層 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 記号を含むスキーマ名・テーブル名でカラムの階層 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 300 文字のスキーマ名でテーブルの階層 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ `schema` の引数なしでテーブルの階層 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.9 | └ `table` が空文字でカラムの階層 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.10 | └ 存在しないロールのスキーマの階層 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.11 | └ 存在しないロールのテーブルの階層 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ スキーマは DSL の順、その後に DSL に無いスキーマ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 項目は決まった 10 個だけ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 表示名が言語ごと（日本語・英語） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 設定なしは `inheritedFrom` が `DEFAULT`、`effective` は NONE と補助権限 false | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 明示の設定は `inheritedFrom` が `EXPLICIT`、`explicit` に設定の値（未設定は null）、`effective` は継承を解いた値 | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ DSL に無い対象は表示名が物理名・`inCurrentDsl` false・`hasChildren` true | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ テーブルの `inMenu` がメニューに出るかを表す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ カラムは DSL の順、上の階層から継いだ値（`inheritedFrom` が `TABLE`）、`inMenu` false・`hasChildren` false |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 記号を含む名前がそのまま読める（`true`・`null`・`123` のカラム名を含む） |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 長さで拒否せず、空の `items` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が `schema` の `REQUIRED` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.12 | └ 400 `VALIDATION_FAILED` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.13 | └ 409 `DSL_NOT_APPLIED` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.14 | └ 404 `ROLE_NOT_FOUND` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.15 | └ 200 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-2 | **[監査・接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 監査の行が増えない |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RolePermissionApiIT#schemaLevel`（日本語） [IT]
- C02: `RolePermissionApiIT#schemaLevel`（英語） [IT]
- C03: `RolePermissionApiIT#inheritanceInTheTree`（テーブル） [IT]
- C04: `RolePermissionApiIT#inheritanceInTheTree`（カラム） [IT]
- C05: `RolePermissionApiIT#namesWithSymbols`（テーブル） [IT]
- C06: `RolePermissionApiIT#namesWithSymbols`（カラム） [IT]
- C07: `RolePermissionApiIT#namesWithSymbols`（300 文字） [IT]
- C08: `RolePermissionApiIT#namesWithSymbols`（`schema` なし） [IT]
- C09: `RolePermissionApiIT#namesWithSymbols`（`table` が空） [IT]
- C10: `RolePermissionApiIT#noDsl`（スキーマ） [IT]
- C12: `RolePermissionApiIT#noDsl`（存在しないロール） [IT]
- C13: `RoleAuditIT#reads`（スキーマ） [IT] — 2巡目 段3で、もとの `RoleAuditIT#notAudited`（スキーマ）と C15 `RoleConnectionUsageIT#successAndReads`（スキーマ）をまとめた
- C14: `RoleAuditIT#reads`（存在しないロールのテーブル） [IT]
- C16: `RoleAuditIT#reads`（カラム） [IT] — 2巡目 段3で `RoleConnectionUsageIT#successAndReads` から移した。監査の行が増えないことも確かめる

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C11（`RolePermissionApiIT#noDsl` のカラムの階層）（残す側は C10）。本体の3つの階層の読み取りは、どれも同じ `RoleAdminService#readTree` でロールの有無の後に DSL の有無を見て `DslNotApplied` を返し、応答への変換も同じ `RolePermissionController#nodes` を通る（要確認は本体のコードで解いた。階層ごとの組み立ては DSL が無いときは呼ばれない）。
- ほかの表との重なり: 記号の名前・300 文字・引数なしの検証（C05〜C09）は、表「自分の権限の木」の C08〜C13 とほぼ同じ形（管理者の木と自分の木で口が違う）。引数の検証の部品が共通なら、片方の口の 400 の列はまとめる候補 [要確認: 引数の検証が共通の部品か]。 段4でも残した（まとめない）: 口（管理者の木・自分の木）と準備（管理者・作業ロールを持つ利用者）が違う配線の確かめで、片方の口の列を外す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 存在しないロールの木の 404 は表「ロールの ID の差し替え（IDOR）」の C01〜C03 と IN が重なる（C12 は DSL が無いときでも 404 が先に返ることを見る点で別）。
- まとめた（2巡目 段3）: C13（監査なし）と C15（接続の数）は同じスキーマの階層の読み取りで、`RoleAuditIT#reads` の1つのテストにまとめた（C15 の列を C13 に寄せた。準備に今の DSL に無いテーブルの設定を置くのは、もとの C15 と同じ）。C16（カラムの階層の接続の数）も同じテストへ移し、監査の行が増えないことも確かめる。

### 権限の保存 `PUT /api/admin/roles/{roleId}/permissions`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C08 | C11 | C12 | C13 | C14 | C15 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 見本の DSL を適用済み | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ DSL が無い |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[今の設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 設定なし |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.2 | └ スキーマに READ（保存と同じ値） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2.3 | └ カラムに NONE | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ スキーマに有効な値 |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-3.2 | └ テーブルの scope で、テーブルとカラムの値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 前回と同じ本文 |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-3.4 | └ カラムの値をすべて設定なしにする |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 主権限に許さない値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ カラムに補助権限 create |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ scope の外の対象 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ `entries` が空 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ `create` が真偽値でない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.10 | └ 今の DSL に無い対象（テーブル）の値 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.11 | └ 余分な項目（ほかのロールの `roleId`・`updatedAt`・`admin`）を本文・scope・entries に足す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4 | **[同時の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 別の要求（削除）がロールの行の排他を持ち続ける（#5） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204 | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 409 `ROLE_NO_CHANGE` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 400 `VALIDATION_FAILED`、`fieldErrors` の field が `entries[0].main` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400 `VALIDATION_FAILED`、field が `entries[0].create` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 `VALIDATION_FAILED`、field が `entries[0]` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400 `VALIDATION_FAILED`、field が `entries` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 400（`code` は見ない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.8 | └ 409 `PERMISSION_TARGET_NOT_IN_DSL` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 409 `DSL_NOT_APPLIED` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 409 `ROLE_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み直すと本文の対象だけが置き換わり、ほかの設定は残る（行は3つ） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ すべて設定なしの行は消える |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ パスのロールの設定だけが変わり、ほかのロールに行は無く、`updated_at` はサーバーの値、操作者の `admin_flag` は変わらない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `ROLE_PERMISSION_CHANGED` の SUCCESS が保存の回数（2行） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ SUCCESS の行が1行、detail にロール名と対象ごとの前後の値（`changes`） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ FAILURE が1行（理由 `NO_CHANGE`、detail に名前） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ FAILURE が1行（理由 `PERMISSION_TARGET_NOT_IN_DSL`） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.5 | └ FAILURE が1行（理由 `DSL_NOT_APPLIED`） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.6 | └ FAILURE が増えない |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.8 | └ `ROLE_PERMISSION_CHANGED` の行（成功・失敗とも）が増えない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[ログ・接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 応答の `traceId` の排他の WARN（`lockKind` は `ROLE_ROW`）がちょうど1行、項目は決まったものだけ、ログにロール名・排他の例外の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.2 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RolePermissionApiIT#saveAndReadBack`（1回目） [IT] — 保存・設定なしへの一連の流れを段ごとに列へ分けた（同じ本文の段は 2巡目 段3で C13 へ移した）
- C03: `RolePermissionApiIT#saveAndReadBack`（設定なしへ） [IT]
- C04: `RolePermissionApiIT#inputErrors`（主権限の値） [IT]
- C05: `RolePermissionApiIT#inputErrors`（カラムの補助権限） [IT]
- C06: `RolePermissionApiIT#inputErrors`（scope の外） [IT]
- C07: `RolePermissionApiIT#inputErrors`（`entries` が空） [IT]
- C08: `RolePermissionApiIT#inputErrors`（`create` が文字列） [IT]
- C11: `RoleMassAssignmentApiIT#saveIgnoresExtraFields` [IT]
- C12: `RoleAuditIT#successes`（保存の段） [IT] — 2巡目 段3で C19 `RoleConnectionUsageIT#successAndReads`（保存）の接続の数をまとめた
- C13: `RoleAuditIT#rejections`（同じ値の保存） [IT] — 2巡目 段3で、C02 `RolePermissionApiIT#saveAndReadBack`（同じ本文。409 `ROLE_NO_CHANGE`）をまとめ、接続の数を足した
- C14: `RoleAuditIT#rejections`（DSL に無い対象の値） [IT] — 2巡目 段3で、C09 `RolePermissionApiIT#targetsOutsideTheDsl`（409 `PERMISSION_TARGET_NOT_IN_DSL`）をまとめ、接続の数を足した
- C15: `RoleAuditIT#rejections`（DSL が無いときの保存） [IT] — 2巡目 段3で、C10 `RolePermissionApiIT#noDsl`（保存。409 `DSL_NOT_APPLIED`）をまとめ、接続の数を足した
- C17: `RoleBusyApiIT#rowLockTimeout`（保存） [IT] — 2巡目 段3で、C18 `RoleBusyLogTraceIT#oneWarningPerBusy`（ロールの行）の WARN とログの確かめをまとめた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C16（`RoleAuditIT#notAudited` の `entries` が空の保存の呼び出し）（残す側は C07）。同じ本文を同じ入力の判定（`PermissionInputs` の `entries` の誤り）で拒み、業務処理に届かないため監査を書く経路が無い。C07 は 400 と field に加えて、そのロールの `ROLE_PERMISSION_CHANGED` の FAILURE が増えないことを確かめる。
- 消した: C10 の監査の数の確かめ（OU-3.5。残す側は C15）。本体の `savePermissions` は排他の直後に DSL の有無を見るため、今の設定（C10 は設定なし、C15 は同じ値）によらず同じ分岐で `DSL_NOT_APPLIED` になる。C15 は追加の行がちょうど1行で理由が `DSL_NOT_APPLIED` であることまで確かめる。C10 の合計には同じテストの木の読み取り2回も入っていたが、木の読み取り（`readTree`）には監査を書く処理が無い。C10 の 409 `DSL_NOT_APPLIED` の応答の確かめは残した。
- 残した（まとめない）: C09（DSL に無い対象 → 409）と C14（同じ条件 → FAILURE の監査）、C02（同じ本文 → 409 `ROLE_NO_CHANGE`）と C13（同じ値 → FAILURE `NO_CHANGE`）は、応答と監査を別のクラスで分けて確かめている。1つの列にまとめる候補。 段4の理由: 同じ IN で別の確認事項（応答・監査）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない（共通の決まりの 2）: `RoleAuditIT` はロールの操作の監査を口をまたいで確かめるクラスで、準備と対象の口の範囲が応答の側のクラスと違う。
- 残した（まとめない）: C17 と C18 はどちらも「ロールの行を持たれた保存は `ROLE_BUSY`」で、持ち方（アプリの削除の要求か、別の接続の `FOR UPDATE` か）と確かめる OU（監査なしか、WARN のログか）が違う → まとめる候補。 段4の理由: IN（持ち方）と OU が違い、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。クラスの文脈も違う（`RoleBusyApiIT` は待ち合わせの口を取り込み、`RoleBusyLogTraceIT` は取り込まない）。
- 表「権限の変更の反映」の C02 も保存（作業ロールの権限を NONE にする）を含む。
- まとめた（2巡目 段3）: 応答（`RolePermissionApiIT`）と監査（`RoleAuditIT#rejections`）を別のクラスで確かめていた同じ入力を、`RoleAuditIT#rejections` の同じ段にまとめた（role-web の重複候補の要約の #15）。本体の `RoleAdminService#savePermissions` は、排他の後に DSL の有無 → 今の DSL に無い対象への値 → 変わる対象の有無の順に見て、今の設定によらず同じ分岐で `DSL_NOT_APPLIED`・`TARGET_NOT_IN_DSL`・`NO_CHANGE` を返す。C02 と C13（同じ値）、C09 と C14（DSL に無い対象）、C10 と C15（DSL が無い）の列を、それぞれ監査の列に寄せ、接続の数（業務の拒否は 2 本）も確かめる。C17（アプリの削除の要求が行を持つ保存。監査なし）と C18（別の接続が行を持つ保存。WARN）は、持ち方によらず本体の同じ排他（`RoleStore#lockRole` の `attempt(ROLE_ROW, …)`）の上限切れの分岐を通るため、C17 に WARN とログの確かめを足し、C18 の列を C17 に寄せた（IN-4.2 の行は消えた）。C12 と C19（成功の保存の監査と接続の数）も同じテストにまとめた。

### 権限の消去 `POST /api/admin/roles/{roleId}/permissions/clear`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[消す対象]** |  |  |  |  |
| IN | IN-1.1 | └ 今の DSL にある対象（テーブル） | ◯ |  |  |  |
| IN | IN-1.2 | └ 今の DSL に無い対象（設定あり） |  | ◯ |  | ◯ |
| IN | IN-1.3 | └ 消した後に同じ対象をもう一度 |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |
| OU | OU-1.1 | └ 204 |  | ◯ |  | ◯ |
| OU | OU-1.2 | └ 400 `VALIDATION_FAILED` | ◯ |  |  |  |
| OU | OU-1.3 | └ 409 `ROLE_NO_CHANGE` |  |  | ◯ |  |
| OU | OU-2 | **[状態・監査・接続]** |  |  |  |  |
| OU | OU-2.1 | └ ロールの設定の行が 0 |  | ◯ |  |  |
| OU | OU-2.2 | └ `ROLE_PERMISSION_CHANGED` の SUCCESS が1行 |  | ◯ |  |  |
| OU | OU-2.3 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RolePermissionApiIT#targetsOutsideTheDsl`（DSL にある対象の消去） [IT]
- C02: `RolePermissionApiIT#targetsOutsideTheDsl`（DSL に無い対象の消去） [IT] — 一連の流れを段ごとに列へ分けた
- C03: `RolePermissionApiIT#targetsOutsideTheDsl`（2回目の消去） [IT]
- C05: `RoleAuditIT#successes`（消去の段） [IT] — 2巡目 段3で `RoleConnectionUsageIT#successAndReads` から移した

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`RolePermissionApiIT#targetsOutsideTheDsl` の存在しないロールの消去）（残す側は表「ロールの ID の差し替え（IDOR）」の C01）。どちらも見本の DSL を適用したまま、今の DSL に無い対象を指して最大値の ID のロールを消そうとし、`clearPermissions` は DSL の対象の判定を通った後の排他で `ROLE_NOT_FOUND` になる。IDOR の C01 は 404 と code に加えて、監査の FAILURE とほかのロールの状態が変わらないことも確かめる。
- まとめた（2巡目 段3）: C05（消去の接続の数）は、`RoleConnectionUsageIT` を `RoleAuditIT` にまとめたときに、成功の操作の一連の流れ（`RoleAuditIT#successes`）の段へ移した。C02 の「DSL に無い対象」の前の段だった `RolePermissionApiIT#targetsOutsideTheDsl` の保存の拒否は、表「権限の保存」の C14 へ移した。

## 割り当ての API

### 割り当てと外し `POST /api/admin/roles/{roleId}/assignments`・`DELETE .../assignments/{users,groups}/{id}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C20 | C21 | C22 | C27 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[相手]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 割り当てていない利用者 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.2 | └ 割り当てていないグループ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 停止中の利用者 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 割り当て済みの利用者（もう一度割り当てる） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 存在しない利用者 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 存在しないグループ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 割り当て済みの利用者を外す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.8 | └ 割り当て済みのグループを外す |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 割り当てていない（外し済みの）利用者を外す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.10 | └ 存在しないグループを外す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `userId` も `groupId` も無い |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ `userId` と `groupId` の両方がある |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `userId` が整数でない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 余分な項目（ほかのロールの `roleId`・`assignedAt`・`admin`・`workRoleId`）を足す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[同時の操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 別の要求（改名）がロールの行の排他を持ち続ける（#5） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ 別の接続がグループの行を `FOR UPDATE` で持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204 | ◯ | ◯ |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 409 `ROLE_NO_CHANGE` |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 `VALIDATION_FAILED`、field `userId` の `REQUIRED` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400 `VALIDATION_FAILED`、field `groupId` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 400（`code` は見ない） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 409 `ROLE_BUSY` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.9 | └ 409 `GROUP_BUSY`、応答の `traceId` の排他の WARN（`lockKind` は `GROUP_ROW`）がちょうど1行・項目は決まったものだけ、ログにグループ名・排他の例外の文を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 409（`code` は見ない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 割り当ての行が 0 |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-2.2 | └ 割り当ての行が 2（既存と停止中の利用者） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ パスのロールと本文の利用者の組だけが書かれ、ほかのロールに行は無く、`assigned_at` はサーバーの値、相手の `admin_flag` と作業ロールの保存は変わらない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `ROLE_ASSIGNED` の SUCCESS が1行（操作した人・対象のロール・対象の利用者、グループは空、detail にロール名と空のグループ名） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ `ROLE_ASSIGNED` の行が1行（対象のグループ、利用者は空、detail にグループ名） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ `ROLE_UNASSIGNED` の SUCCESS が1行（対象のグループ） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ `ROLE_ASSIGNED` の FAILURE が1行（理由 `NO_CHANGE`） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.5 | └ FAILURE が1行（理由 `USER_NOT_FOUND`、対象の利用者は要求の ID） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.6 | └ FAILURE が1行（理由 `GROUP_NOT_FOUND`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.7 | └ 監査の行が増えない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ `ROLE_ASSIGNED`・`ROLE_UNASSIGNED` の FAILURE が増えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-4 | **[接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleAssignmentApiIT#assignAndRead`（割り当ての段） [IT] — 読み取りの段は表「割り当ての読み取り」
- C02: `RoleAssignmentApiIT#unassign`（利用者とグループの外し） [IT]
- C03: `RoleAssignmentApiIT#unassign`（2回目の外し） [IT]
- C04: `RoleAssignmentApiIT#unassign`（存在しないグループの外し） [IT]
- C08: `RoleAssignmentApiIT#suspendedUser`（停止中の利用者） [IT] — 2巡目 段3で名前を `refusalsAndSuspendedUser` から変えた（割り当て済みの段は C16 へ移した）
- C09: `RoleAssignmentApiIT#bodyValidation`（どちらも無い） [IT] — 2巡目 段3で、C19 `RoleAuditIT#assignmentRejections`（本文 `{}`。監査なし）をまとめた
- C10: `RoleAssignmentApiIT#bodyValidation`（両方ある） [IT]
- C11: `RoleAssignmentApiIT#bodyValidation`（整数でない） [IT]
- C12: `RoleMassAssignmentApiIT#assignIgnoresExtraFields` [IT]
- C13: `RoleAuditIT#assignmentsAndSwitches`（利用者の割り当て） [IT] — 割り当て・切り替え・読み取り・外しの一連の流れを段ごとに列へ分けた。2巡目 段3で C23 `RoleConnectionUsageIT#assignmentsAndSwitches`（利用者の割り当て）の接続の数をまとめた
- C14: `RoleAuditIT#assignmentsAndSwitches`（グループの割り当て） [IT] — 2巡目 段3で C24（接続の数）をまとめた
- C15: `RoleAuditIT#assignmentsAndSwitches`（グループの外し） [IT] — 2巡目 段3で C26（接続の数）をまとめた
- C16: `RoleAuditIT#assignmentRejections`（割り当て済み） [IT] — 2巡目 段3で、C05 `RoleAssignmentApiIT#refusalsAndSuspendedUser`（409 `ROLE_NO_CHANGE`）と C25 `RoleConnectionUsageIT#assignmentsAndSwitches`（割り当て済みの拒否。接続の数）をまとめた
- C17: `RoleAuditIT#assignmentRejections`（存在しない利用者） [IT]
- C18: `RoleAuditIT#assignmentRejections`（存在しないグループ） [IT]
- C20: `RoleBusyApiIT#assignmentRowLockTimeout`（割り当て） [IT]
- C21: `RoleBusyApiIT#assignmentRowLockTimeout`（外し） [IT]
- C22: `RoleBusyApiIT#groupBusyOnAssignment` [IT] — 2巡目 段3で `RoleBusyLogTraceIT` から移した
- C27: `RoleAuditIT#assignmentsAndSwitches`（利用者の外し） [IT] — 2巡目 段3で `RoleConnectionUsageIT` から移した

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C06・C07（`RoleAssignmentApiIT#refusalsAndSuspendedUser` の存在しない利用者・グループの割り当て）（残す側は表「ロールの ID の差し替え（IDOR）」の C05）。どちらも最大値の ID を同じ口で割り当て、`assignUser` は排他の後に利用者の有無、`assignGroup` はグループの行の排他で有無を、割り当て済みの確かめより先に見るため、ロールに別の割り当てがあるか（C06・C07）無いか（IDOR）で分岐は変わらない。IDOR の C05 は同じ 404 と code に加えて、割り当て・作業ロールの保存の状態が変わらないことも確かめる。
- 残した（まとめない）: C05・C16・C25（割り当て済みの利用者をもう一度）、C17（存在しない利用者）と IDOR の C05、C18（存在しないグループ）と IDOR の C05 は、同じ IN を `RoleAssignmentApiIT`・`RoleIdorApiIT`・`RoleAuditIT`・`RoleConnectionUsageIT` が応答・監査・接続に分けて確かめる。1つのテストで応答と監査をまとめる候補。 段4の理由: 同じ IN で別の確認事項（応答・監査・接続の数）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない（共通の決まりの 2）: `RoleAuditIT` はロールの操作の監査を口をまたいで確かめるクラスで、準備と対象の口の範囲が応答の側のクラスと違う。`RoleConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。IDOR の表は認可の決まりで要る。
- 残した（まとめない）: C09（本文 `{}` → 400 と行 0）と C19（本文 `{}` → 監査なし）は IN が同じで OU が分かれる → まとめる候補。 段4の理由: 同じ IN で別の確認事項（応答・監査）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない（共通の決まりの 2）: `RoleAuditIT` はロールの操作の監査を口をまたいで確かめるクラスで、準備と対象の口の範囲が応答の側のクラスと違う。
- C01（割り当て 204）と C23・C24（割り当て 204 と接続の数）は IN が同じで、C23・C24 の OU が C01 を含む。C01 は読み取りの前段の準備も兼ねるため、残してよい。
- C22 の `GROUP_BUSY` は group の機能の排他を role の口から確かめる。group 側の `GroupBusyLogIT` と同じ形 [要確認: group の PCL と見比べる]。2巡目 段3で、group 側の確かめは `GroupConcurrencyIT#deleteWhileRowHeld`（行を持たれた削除）へ移した。
- まとめた（2巡目 段3）: C05・C16・C25（割り当て済みの利用者をもう一度）を `RoleAuditIT#assignmentRejections` の同じ段にまとめ、応答の code・監査・接続の数を1つのテストで確かめる（role-web の重複候補の要約の #16。C05・C25 の列を C16 に寄せた）。C09 と C19（本文 `{}`）は、`RoleAssignmentApiIT#bodyValidation` に監査の行が増えないことを足してまとめた（C19 の列を C09 に寄せた）。C13〜C15 と C23・C24・C26（成功の割り当て・外しの監査と接続の数）を同じテストにまとめ、C27（利用者の外しの接続の数）と C22（`GROUP_BUSY` のログ）は移した。C17・C18 と IDOR の C05 は、IDOR が認可の決まりで要るため残した。

### 割り当ての読み取り `GET /api/admin/roles/{roleId}/assignments`・`GET /api/admin/groups/{groupId}/roles`・`GET /api/admin/users/{userId}/roles`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C07 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 直接だけ・直接とグループの両方・グループだけの利用者と、グループ1つがロールに割り当て済み | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ ロールの無い利用者 |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 利用者1人とグループ1つが直接割り当て済み |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ロールの割り当ての一覧 | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ グループのロール |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.3 | └ 利用者のロール |  |  | ◯ | ◯ |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200、利用者は ID の順、表示名・停止の印・出どころ（`DIRECT`・`GROUP` とグループの ID と名前） | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ `groups` にグループの ID と名前 | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 本文にパスワード・ハッシュ・失敗の回数を含まない | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 200、ロールの `roleId` と `name` の一覧 |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 200、ロールの出どころ（直接とグループ） |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 空の一覧 |  |  |  | ◯ |  |  |  |
| OU | OU-1.10 | └ 200 |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2 | **[監査・接続]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 監査の行が増えない |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleAssignmentApiIT#assignAndRead`（一覧） [IT]
- C02: `RoleAssignmentApiIT#assignAndRead`（グループのロール） [IT]
- C03: `RoleAssignmentApiIT#assignAndRead`（利用者のロール） [IT]
- C07: `RoleAssignmentApiIT#userWithoutRoles` [IT] — 段3で存在しない ID の3つの読み取りを消し、メソッドの名前を `missingReadings` から変えた
- C10: `RoleAuditIT#assignmentsAndSwitches`（一覧） [IT] — 2巡目 段3で、もとの `RoleConnectionUsageIT#assignmentsAndSwitches`（一覧。接続の数）と C08 `RoleAuditIT#assignmentRejections`（一覧の読み取り。監査なし）をまとめた
- C11: `RoleAuditIT#assignmentsAndSwitches`（利用者のロール） [IT] — 2巡目 段3で C09（監査なし）をまとめた
- C12: `RoleAuditIT#assignmentsAndSwitches`（グループのロール） [IT] — 2巡目 段3で `RoleConnectionUsageIT` から移した。監査の行が増えないことも確かめる

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04〜C06（`RoleAssignmentApiIT#missingReadings` の存在しないロール・グループ・利用者の読み取り）（残す側は表「ロールの ID の差し替え（IDOR）」の C05）。同じ3つの口を同じ最大値の ID で呼び、同じ 404 と code を確かめる（IDOR の C05 は 0 と負の ID と、状態が変わらないことも確かめる）。
- 重複候補: 同じ表の中で IN・OU の組が同じ列は無い。
- まとめた（2巡目 段3）: C08・C09（読み取りは監査に残らない）と C10・C11（読み取りの接続の数）は、割り当ての数（利用者だけか、利用者とグループか）が違うだけの同じ読み取りで、読み取りの口には監査の出来事を出す処理が無い。`RoleAuditIT#assignmentsAndSwitches` の読み取りの段で、接続の数と監査の行が増えないことを確かめる形にまとめた（C08・C09 の列を C10・C11 に寄せた。IN-1.4 の行は消えた）。

### グループの削除と一覧へのロールの割り当ての反映（group の API）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[グループの状態と操作]** |  |  |  |
| IN | IN-1.1 | └ ロールが割り当て済みのグループを削除する | ◯ |  |  |
| IN | IN-1.2 | └ 割り当てを外した後に、同じグループを削除する |  | ◯ |  |
| IN | IN-1.3 | └ 2つのロールが割り当て済みのグループで、グループの一覧を読む |  |  | ◯ |
| OU | OU-1 | **[応答と状態]** |  |  |  |
| OU | OU-1.1 | └ 409 `GROUP_IN_USE`、`assignedRoles` 1・`members` 0、グループの行が残る | ◯ |  |  |
| OU | OU-1.2 | └ 外しは 204、削除は 204、グループの行が 0 |  | ◯ |  |
| OU | OU-1.3 | └ 一覧の行の `assignedRoleCount` が 2（実際の表の数） |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupDeletionWithRoleIT#deleteBlockedByRole`（削除の拒否） [IT] — 拒否・外し・削除の一連の流れを段ごとに列へ分けた
- C02: `GroupDeletionWithRoleIT#deleteBlockedByRole`（外した後の削除） [IT]
- C03: `GroupDeletionWithRoleIT#listCounts` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 表の中には無い。group の削除の拒否は group の PCL 側にも同じ形のテストがある可能性がある [要確認: group の `GroupDeletion` 系のテストと見比べる]。ロールの割り当てを実際の表で数える点はこのクラスにしか無い。

## 同時の操作

### 同時の操作の順（ロールの行・グループの行・作業ロールの保存）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[重なる操作（先 → 後）]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ロールの削除がロールの行を先に持ち、利用者の割り当てが後（#1） | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 利用者の割り当てがロールの行を先に持ち、ロールの削除が後（#1） |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 同じ組の利用者の割り当てが2つ重なる（#4） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 同じロールの保存が2つ重なり、監査の書き込みは自然の順（#7） |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 同じロールの保存が2つ重なり、監査の書き込みの順を入れ替える（#7） |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ グループの削除がグループの行を先に持ち、グループの割り当てが後（#10） |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ グループの割り当てが先に書き、グループの削除が後（#10） |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 作業ロールの切り替えの判定の後に、そのロールの割り当てが外される（#8） |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.9 | └ 同じ利用者の初めての作業ロールの切り替えが2つ重なる（#9） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 削除は 204、割り当ては 404 `ROLE_NOT_FOUND` か 409 `ROLE_BUSY`、ロールと割り当ての行が 0 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 割り当ては 204、削除は 409 `ROLE_IN_USE` か `ROLE_BUSY`、ロールと割り当ての行が1つずつ残る |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 先の側は 204、後の側は 409、割り当ての行は1つ。`ROLE_NO_CHANGE` なら FAILURE の監査が1行増え、`ROLE_BUSY` なら増えない |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 書き込みの順を作れた（止めた相手が監査の書き込みの直前に来て、上限で放していない）、両方 204、後の値（FULL）が残り、監査の2行が前と後の値をつなぐ |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.5 | └ READ にした行が先に書かれる |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ FULL にした行が先に書かれる |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ グループの削除は 204、割り当ては 404 `GROUP_NOT_FOUND` か 409 `GROUP_BUSY`、グループと割り当ての行が 0 |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 割り当ては 204、グループの削除は 409 `GROUP_IN_USE` か `GROUP_BUSY`、グループと割り当ての行が残る |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 両方とも成功、保存は切り替えたロール、次の読み取りの作業ロールは割り当ての中の最初のロール |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 後の側は 409 `ROLE_BUSY`（先の側は放すまで終わらない）、先の側は 204、保存は先の側のロール、SUCCESS の監査が1行増える |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleConcurrencyIT#deleteBeforeAssign` [IT]
- C02: `RoleConcurrencyIT#assignBeforeDelete` [IT]
- C03: `RoleConcurrencyIT#samePairTwice` [IT]
- C04: `RoleConcurrencyIT#sameRoleSavedTwiceInNaturalAuditOrder` [IT]
- C05: `RoleConcurrencyIT#sameRoleSavedTwiceWithAuditWritesReordered` [IT] — 不安定なテストを直したときの再現の形（回帰のテスト）
- C06: `GroupRoleAssignmentConcurrencyIT#deleteFirst` [IT]
- C07: `GroupRoleAssignmentConcurrencyIT#assignFirst` [IT]
- C08: `WorkRoleConcurrencyIT#switchAndUnassign` [IT]
- C09: `WorkRoleConcurrencyIT#twoFirstSwitches` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無い。C04 と C05 は同じ条件を監査の書き込みの順だけ変えた組で、入れ替えた順は不具合の再現（回帰）のため決まりで必要 → 消す候補にしない。
- C01・C02・C06・C07 は負けた側の code を2つのどちらかで許す（待ちの上限で `*_BUSY` になりうるため）。どちらの経路を通ったかは確かめていない [要確認: 経路を1つに固定する必要があるか]。

## 自分の API（作業ロール・自分の権限）

### 作業ロールの読み取りと切り替え `GET /api/me/work-role`・`PUT /api/me/work-role`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C17 | C18 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[割り当て]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ロールが無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 直接2つとグループ経由（1つは直接と重なる） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 直接2つ |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 直接1つ |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.5 | └ 直接2つで、保存は割り当ての外のロール |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ すべてのスキーマに FULL・CREATE・DELETE のロールが作業ロールで、管理者の印が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[保存]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 保存なし | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 保存のロールが割り当ての外（読み替えられる） |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 保存と同じロール |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 読み取り | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-3.2 | └ 割り当てのロールへの切り替え |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-3.3 | └ 保存と同じロールへの切り替え |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-3.4 | └ 割り当ての外のロールへの切り替え |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 存在しないロールへの切り替え |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 本文に `roleId` が無い |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ `roleId` が整数でない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 本文にほかの利用者の `userId` を足す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 読み替えられた保存のときに、今の作業ロール（読み替え先）を選ぶ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.10 | └ 切り替えの後に、ロールの割り当てを外す・足す |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[環境]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 監査の書き込みが失敗する（追記の失敗） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.2 | └ 監査の書き込みが失敗する（接続の失敗） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `roles` は直接とグループの割り当てを ID の順で重なりなく、`current` は最初のロール | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `roles` は空、`current` は null |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 204 |  |  | ◯ |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ 409 `ROLE_NOT_ASSIGNED`、割り当ての外と存在しないで `title` が同じ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 400 `VALIDATION_FAILED`、field `roleId` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400（`code` は見ない） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 次の読み取りの `current` が切り替えたロール |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 割り当てを外すと `current` は最初のロールへ読み替わり、割り当て直すと保存のロールへ戻る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 作業ロール以外の割り当ての足し外しで `current` が変わらない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 200 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2 | **[保存]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み取りは保存を書かない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 保存が切り替えたロール |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-2.3 | └ 保存が無いまま |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 割り当てを外されても保存はそのロールのまま残る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ ほかの利用者の保存は変わらない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `WORK_ROLE_SWITCHED` の行が1行（操作した人と対象の利用者は自分、対象のロール、detail に前後のロール名と `storedBeforeRoleId` null） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ SUCCESS が1行、detail の `storedBeforeRoleId` は読み替える前の保存のロール |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 保存と同じなら行を足さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 読み取りは行を足さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-3.5 | └ FAILURE が1行（理由 `ROLE_NOT_ASSIGNED`、対象のロールは要求の ID、detail は空） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 読み替えだけでは行を足さない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4 | **[ログ・接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ `AuditEventListener` の ERROR が1件（種類・結果・操作した人・対象の利用者・対象のロール、メールを含まない）、再試行しない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-4.2 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.3 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `WorkRoleSwitchApiIT#readsRolesAndFirstRole` [IT]
- C02: `WorkRoleSwitchApiIT#noRoles` [IT]
- C03: `WorkRoleSwitchApiIT#switches` [IT] — 2回目の段（旧 C04）は段3で消した
- C05: `WorkRoleSwitchApiIT#notAssigned`（割り当ての外） [IT]
- C06: `WorkRoleSwitchApiIT#notAssigned`（存在しない） [IT] — 2巡目 段3で、C15 `RoleAuditIT#assignmentRejections`（存在しないロールへの切り替え。FAILURE の監査）をまとめた
- C07: `WorkRoleSwitchApiIT#readsAgainAfterReassign` [IT] — 切り替え・外し・割り当て直しの一連の流れを1列にした
- C08: `WorkRoleSwitchApiIT#explicitChoiceIsKept` [IT] — 一連の流れを1列にした
- C09: `WorkRoleSwitchApiIT#bodyValidation`（`roleId` なし） [IT]
- C10: `WorkRoleSwitchApiIT#bodyValidation`（整数でない） [IT]
- C11: `RoleMassAssignmentApiIT#switchIgnoresOtherUser` [IT]
- C12: `WorkRoleSwitchApiIT.Audit#sameStoredRole` [IT] — 段4で `WorkRoleSwitchAuditIT` から組 `Audit` へ移した
- C13: `WorkRoleSwitchApiIT.Audit#reinterpretedChoice` [IT] — 段4で `WorkRoleSwitchAuditIT` から組 `Audit` へ移した
- C14: `RoleAuditIT#assignmentsAndSwitches`（切り替え） [IT] — 2巡目 段3で C19 `RoleConnectionUsageIT#assignmentsAndSwitches`（書く切り替え。接続の数）をまとめた
- C17: `RoleAuditWriteFailureIT#switchIsKept`（`APPEND_FAILURE`） [IT]
- C18: `RoleAuditWriteFailureIT#switchIsKept`（`CONNECTION_FAILURE`） [IT]
- C20: `RoleAuditIT#assignmentsAndSwitches`（書かない切り替え） [IT] — 2巡目 段3で `RoleConnectionUsageIT` から移した（割り当ては直接1つ）
- C21: `RoleAuditIT#assignmentsAndSwitches`（読み取り） [IT] — 2巡目 段3で `RoleConnectionUsageIT` から移した。読み取りが監査に残らないことも確かめる
- C22: `RoleGrantsNoAdminAccessIT#ownApisStillWork`（作業ロールの読み取り） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`WorkRoleSwitchApiIT#switches` の2回目の段）（残す側は C12）。`WorkRoleService#switchTo` は割り当ての中にロールがあることを確かめた後、保存が同じロールなら書かずに終える分岐を通り、割り当ての数（C04 は2つ、C12 は1つ）と保存の作り方（API か準備のデータか）で分岐は変わらない。C12 は 204 と、その利用者の `WORK_ROLE_SWITCHED` の行が（成功・失敗とも）無いことを確かめる。
- まとめた: C13（`WorkRoleSwitchApiIT.Audit#reinterpretedChoice`）と C08（`WorkRoleSwitchApiIT#explicitChoiceIsKept`）はどちらも「読み替えられた保存のときに読み替え先を明示に選ぶと保存する」。C13 は監査、C08 は後の足し外しで変わらないことまで見る → まとめる候補。段4で、同じ文脈（`AuthApiSpringBootTest`）と同じ準備（ロールの API・主体・行の手伝い・見本の DSL）を持つ2つのクラスを `WorkRoleSwitchApiIT` にまとめた（もとの `WorkRoleSwitchAuditIT` は組 `Audit`）。テストは2つのまま（どちらも他方に含まれず、1つのテストにすると流れるケースの数が減るため）。
- 残した（まとめない）: C06（存在しないロール → 409 `ROLE_NOT_ASSIGNED`）と C15（同じ → FAILURE の監査）は応答と監査を分けて確かめる。表「ロールの ID の差し替え（IDOR）」の C05〜C07 も同じ切り替えを含む → まとめる候補。 段4の理由: 同じ IN で別の確認事項（応答・監査）を見るテストで、どちらも他方に含まれず、1つのテストにすると流れるケースの数が減る。クラスも1つにしない（共通の決まりの 2）: `RoleAuditIT` はロールの操作の監査を口をまたいで確かめるクラスで、準備と対象の口の範囲が応答の側のクラスと違う。IDOR の表は認可の決まりで要る。
- C17 と C18 は `@EnumSource` の2つの値。表「ロールの作成」の C22・C23 と同じ形。
- 消した: C16（`RoleAuditIT#assignmentRejections` の作業ロールの読み取り）（残す側は C12 の読み取りの段と、C13 の読み替えだけの読み取り）。読み取りの口（`WorkRoleService#read` と `MeWorkRoleController` の GET）には監査の出来事を出す処理がどの分岐にも無い。C12 は 200 と行が増えないことを確かめる。
- まとめた（2巡目 段3）: C06（存在しないロール → 409 `ROLE_NOT_ASSIGNED`）と C15（同じ → FAILURE の監査）を `WorkRoleSwitchApiIT#notAssigned` の同じテストにまとめた（role-web の重複候補の要約の #18。C15 の列を C06 に寄せた。IDOR の C05〜C07 は認可の決まりで要るため残した）。C14 と C19（書く切り替えの監査と接続の数）は、割り当ての数（直接1つか2つか）だけが違う同じ切り替えで、`RoleAuditIT#assignmentsAndSwitches` にまとめた（C19 の列を C14 に寄せた）。C20・C21 は同じテストへ移し、割り当ては直接1つになった。C12（`WorkRoleSwitchApiIT.Audit#sameStoredRole`）と C20 は同じ「保存と同じロールへの切り替え」だが、C12 は段3で消した列の残す側のため、このまま残した。

### 自分の権限の木 `GET /api/me/permissions/{schemas,tables,columns}`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作業ロール]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 設定を持つロールが作業ロール（保存あり） | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ 作業ロールが無い（割り当てなし） |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 作業ロールのほかに、FULL を持つ別のロールも割り当て済み |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ すべてのスキーマに FULL・CREATE・DELETE のロールが作業ロールで、管理者の印が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[DSL]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 見本の DSL | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ DSL が無い |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 名前に記号を含む DSL |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-3 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ スキーマ | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3.2 | └ スキーマ（`Accept-Language` が英語） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ テーブル |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.4 | └ カラム |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 記号の名前でテーブル |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 記号の名前でカラム |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 300 文字のスキーマ名でテーブル |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.8 | └ `schema` なしでテーブル |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.9 | └ `table` なしでカラム |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.10 | └ `schema` が空文字でテーブル |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ `workRole` に作業ロールの ID と名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ スキーマは DSL の順、表示名、`effective` は継承を解いた値、`hasChildren` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ テーブルの `inMenu` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ カラムの `effective` が継承を解いた値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 英語の表示名 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ `workRole` は null、すべての `effective` が NONE |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ `items` が空 |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 記号を含む名前がそのまま読める |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 長さで拒否せず空の `items` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.10 | └ 400 `VALIDATION_FAILED` |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.11 | └ 作業ロール以外のロールの権限を足し合わせない（NONE のまま） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.12 | └ FULL が読める |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.13 | └ 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[監査・接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 監査の行が増えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `MyPermissionsApiIT#treeOfTheWorkRole`（スキーマ） [IT]
- C02: `MyPermissionsApiIT#treeOfTheWorkRole`（テーブル） [IT]
- C03: `MyPermissionsApiIT#treeOfTheWorkRole`（カラム） [IT]
- C04: `MyPermissionsApiIT#treeOfTheWorkRole`（英語） [IT]
- C05: `MyPermissionsApiIT#noWorkRoleOrNoDsl`（作業ロールなし） [IT]
- C06: `MyPermissionsApiIT#noWorkRoleOrNoDsl`（DSL なしのスキーマ） [IT]
- C07: `MyPermissionsApiIT#noWorkRoleOrNoDsl`（DSL なしのテーブル） [IT]
- C08: `MyPermissionsApiIT#symbolsAndParameters`（テーブル） [IT]
- C09: `MyPermissionsApiIT#symbolsAndParameters`（カラム） [IT]
- C10: `MyPermissionsApiIT#symbolsAndParameters`（300 文字） [IT]
- C11: `MyPermissionsApiIT#symbolsAndParameters`（`schema` なし） [IT]
- C12: `MyPermissionsApiIT#symbolsAndParameters`（`table` なし） [IT]
- C13: `MyPermissionsApiIT#symbolsAndParameters`（`schema` が空） [IT]
- C14: `MyPermissionsApiIT#onlyTheWorkRole` [IT]
- C15: `RoleGrantsNoAdminAccessIT#ownApisStillWork`（自分の木） [IT]
- C17: `RoleAuditIT#assignmentsAndSwitches`（自分の木） [IT] — 2巡目 段3で、もとの `RoleConnectionUsageIT#assignmentsAndSwitches`（接続の数）と C16 `RoleAuditIT#assignmentRejections`（自分の木。監査なし）をまとめた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C07（DSL が無いときのスキーマとテーブル）は IN の要求だけが違い OU が同じ → 同じ判定の部品なら片方は消す候補 [要確認: 階層ごとに判定が分かれるか]。
- 残した（まとめない）: C11〜C13 は引数の誤りの3つの形で、OU が同じ 400。表「権限の設定の木」の C08・C09 と同じ検証 → まとめる候補 [要確認: 引数の検証が共通の部品か]。 段4の理由: 口（管理者の木・自分の木）と準備が違う配線の確かめで、片方の口の列を外す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。C11〜C13 は1つのメソッドの中の表明のまとまりで、`@ParameterizedTest` にすると流れるケースの数が変わる。
- C15 は表「作業ロールの読み取りと切り替え」の C22 と同じテストの別の段。表「権限の変更の反映」の C04 も自分の木で FULL を読む（`RoleSelfOperationIT#assignToSelf`）→ C15 と OU が同じで IN（管理者の印の有無）が違う。
- まとめた（2巡目 段3）: C16（監査なし）と C17（接続の数）は同じ自分の木の読み取りで、`RoleAuditIT#assignmentsAndSwitches` の読み取りの段にまとめた（C16 の列を C17 に寄せた。IN-1.5 の行は消えた）。

### 権限の変更の反映と自分自身への操作

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |
| IN | IN-1.1 | └ ロールを割り当て、続けて外す（同じアクセストークンで次の要求） | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 作業ロールを切り替え、続けて作業ロールのロールの権限を保存する |  | ◯ |  |  |  |
| IN | IN-1.3 | └ グループの所属から利用者を外す（グループにロールが割り当て済み） |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 管理者が FULL のロールを保存して自分に割り当て、作業ロールにする |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 管理者が自分の直接の割り当てをすべて外す |  |  |  |  | ◯ |
| OU | OU-1 | **[次の要求での結果]** |  |  |  |  |  |
| OU | OU-1.1 | └ 割り当ての後: 自分の木が READ、作業ロールがそのロール、`EffectivePermissionResolver` の値が READ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 外した後: 自分の木が NONE、作業ロールが無い、解決の値が NONE | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 切り替えの後: 自分の木が FULL |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 保存の後: 自分の木が NONE |  | ◯ |  |  |  |
| OU | OU-1.5 | └ グループから外した後: 自分の木が NONE、作業ロールが無い |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 各操作が 204、自分の木で FULL、管理の API（一覧）が 200 |  |  |  | ◯ |  |
| OU | OU-1.7 | └ 作業ロールが無い、管理の API（一覧・割り当ての一覧）が 200、`admin_flag` は真のまま |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleChangeVisibilityIT#assignAndUnassign` [IT] — 一連の流れを1列にした
- C02: `RoleChangeVisibilityIT#switchAndSave` [IT] — 一連の流れを1列にした
- C03: `RoleChangeVisibilityIT#groupMemberRemoved` [IT]
- C04: `RoleSelfOperationIT#assignToSelf` [IT]
- C05: `RoleSelfOperationIT#removeOwnRoles` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 表の中には無い。C02 の切り替えの反映は表「作業ロールの読み取りと切り替え」の C03（次の読み取りの `current`）と近いが、こちらは権限の木の値で見る → 残す価値あり。
- C01 の外した後の作業ロールなしは、`WorkRoleSwitchApiIT#readsAgainAfterReassign`（ほかのロールが残る場合）の対になる。

## 権限の受け渡しの API

### 権限の書き出し `GET /api/admin/role-transfer/export`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |
| IN | IN-1.1 | └ ロールと設定があり、DSL は無い | ◯ |  |  |  |
| IN | IN-1.2 | └ 書き出しの長さが取り込みの上限ちょうど（上限を小さく設定） |  | ◯ |  |  |
| IN | IN-1.3 | └ 書き出しの長さが上限より 1 バイト多い |  |  | ◯ |  |
| IN | IN-1.4 | └ 見本の DSL でロールと設定がある |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |
| OU | OU-1.1 | └ 200、`application/yaml`、添付のファイル名、上限超えのヘッダーなし、本文にすべてのロールの YAML | ◯ |  |  |  |
| OU | OU-1.2 | └ 長さが上限ちょうどで、上限超えのヘッダーなし |  | ◯ |  |  |
| OU | OU-1.3 | └ 上限超えのヘッダーが `true`、その本文の確かめは 413 `PAYLOAD_TOO_LARGE`、半分ずつに分けると確かめと反映（作成）ができる |  |  | ◯ |  |
| OU | OU-1.4 | └ 200 |  |  |  | ◯ |
| OU | OU-2 | **[監査・接続]** |  |  |  |  |
| OU | OU-2.1 | └ 監査（`ROLE_TRANSFER_APPLIED`）に残らない |  |  |  | ◯ |
| OU | OU-2.2 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleTransferApiIT#export` [IT]
- C02: `RoleTransferExportLimitIT#exportAndSplit`（ちょうど） [IT] — 一連の流れを段ごとに列へ分けた
- C03: `RoleTransferExportLimitIT#exportAndSplit`（1 バイト超えと分割） [IT]
- C04: `RoleTransferApiIT.Audit#applyRow`（書き出し） [IT] — 段4で `RoleTransferAuditIT` から組 `Audit` へ移した。2巡目 段3で C05 `RoleConnectionUsageIT#transfer`（書き出し）の接続の数をまとめた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無い。
- まとめた（2巡目 段3）: C04（監査に残らない）と C05（接続の数）は同じ書き出しで、`RoleTransferApiIT.Audit#applyRow` にまとめた（C05 の列を C04 に寄せた）。

### 権限の確かめ `POST /api/admin/role-transfer/check`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 置き換えるロール（大文字小文字の違う名前）と新しいロール、DSL に無いスキーマを含む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 有効な小さな YAML |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.3 | └ ちょうど 5,242,880 バイト |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 1 バイト超え（`Content-Length` あり） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 1 バイト超え（チャンクで送る） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ ちょうど 65,536 コードポイントの行 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 65,536 コードポイントを超える行（本文は上限よりずっと小さい） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 入れ子の深さ 10 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 入れ子の深さ 11 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 別名なし |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ コレクションへの別名1つ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 値への別名 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ 別名の爆発 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ タグ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.15 | └ ロールの重複キー |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.16 | └ 数値と文字列で同じ見た目の対象のキー |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.17 | └ 大文字小文字だけが違うロール名 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.18 | └ 未知のキー |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.19 | └ 対応しない版 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.20 | └ 誤った値（主権限が小文字） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.21 | └ `Content-Type` が `application/yaml` でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.22 | └ 上限より約 1 KiB 大きい本文を、生の接続で最後まで書く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[環境]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DSL が無い（確かめの後に外す） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 受け渡しの入口（slot）をほかが持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 反映がロールの行と入口を持つ間に、5 MiB の確かめを生の接続で送る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 設定した上限（`RoleTransferLimits`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200、指紋は 64 桁の 16 進、`REPLACE` は既存のロールの ID と `added`・`cleared`・`notInDsl`、`CREATE` は `roleId` が null、`changes` に理由・`inCurrentDsl`・対象・前後の値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 何も書かない（ロールの ID・名前の行が変わらない） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 200 |  | ◯ |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 413 `PAYLOAD_TOO_LARGE` |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 413 `PAYLOAD_TOO_LARGE`、Problem Details、本文に目印・中身・例外の文を含まない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 400 `ROLE_TRANSFER_INVALID`、`errors` は `reason`・`line`・`column`・`path` だけ、本文に部品の例外の文を含まない |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 理由に `TOO_DEEP` を含まない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 理由が `TOO_DEEP` だけ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 理由が `TOO_MANY_ALIASES` だけ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 理由が `TAG_NOT_ALLOWED` だけ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ 理由が `DUPLICATE_KEY` だけ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.12 | └ 理由が `DUPLICATE_ROLE` だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.13 | └ 理由が `UNKNOWN_KEY` だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.14 | └ 理由が `UNSUPPORTED_VERSION` だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.15 | └ 最初の誤りが `INVALID_VALUE`、行と `path` を持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.16 | └ 415 `UNSUPPORTED_MEDIA_TYPE` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.17 | └ 409 `DSL_NOT_APPLIED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.18 | └ 409 `ROLE_BUSY`、応答の `traceId` の WARN（`lockKind` は `ROLE_TRANSFER_SLOT`、`exceptionClass` なし）が1行、ログに YAML の名前を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.19 | └ 本文を読み終えてから 409 `ROLE_BUSY` を Problem Details で返し、反映は 200、次の要求が通る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.20 | └ 本文を読み終えてから 413 を Problem Details で返し、新しい接続の次の要求が通る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.21 | └ 安全な読み手の上限は大きさ 5,242,880・深さ 10・別名 0・展開 500,000・行 65,536 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[監査・接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 監査（`ROLE_TRANSFER_APPLIED`）に残らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ 1つのスレッドが同時に持つ接続は最大 1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleTransferApiIT#checkAndApply`（確かめ） [IT]
- C02: `RoleTransferLimitsApiIT#size`（ちょうど） [IT]
- C03: `RoleTransferLimitsApiIT#size`（1 バイト超え） [IT]
- C04: `RoleTransferLimitsApiIT#size`（チャンク） [IT]
- C05: `RoleTransferLimitsApiIT#lineLength`（ちょうど） [IT]
- C06: `RoleTransferLimitsApiIT#lineLength`（超え） [IT]
- C07: `RoleTransferLimitsApiIT#depth`（10） [IT] — 400 になるのは深さ以外の誤り（未知のキーなど）とみられる [要確認]
- C08: `RoleTransferLimitsApiIT#depth`（11） [IT]
- C09: `RoleTransferLimitsApiIT#aliases`（別名なし） [IT]
- C10: `RoleTransferLimitsApiIT#aliases`（コレクションの別名） [IT]
- C11: `RoleTransferLimitsApiIT#aliases`（値の別名） [IT]
- C12: `RoleTransferLimitsApiIT#aliases`（別名の爆発） [IT]
- C13: `RoleTransferLimitsApiIT#contentRefusals`（タグ） [IT]
- C14: `RoleTransferLimitsApiIT#contentRefusals`（ロールの重複キー） [IT]
- C15: `RoleTransferLimitsApiIT#contentRefusals`（数値と文字列のキー） [IT]
- C16: `RoleTransferLimitsApiIT#contentRefusals`（大文字小文字違いのロール） [IT]
- C17: `RoleTransferLimitsApiIT#contentRefusals`（未知のキー） [IT]
- C18: `RoleTransferLimitsApiIT#contentRefusals`（版） [IT]
- C19: `RoleTransferLimitsApiIT#contentRefusals`（誤った値） [IT]
- C20: `RoleTransferApiIT#unsupportedMediaType`（確かめ） [IT]
- C21: `RoleTransferApiIT#dslAbsent`（確かめ） [IT]
- C22: `RoleBusyApiIT#slotWarning` [IT] — 2巡目 段3で `RoleBusyLogTraceIT` から移した
- C23: `RoleTransferTomcatSwallowIT#busyAfterTheWholeBody` [IT]
- C24: `RoleTransferTomcatSwallowIT#tooLargeAfterTheWholeBody` [IT]
- C25: `RoleTransferLimitsApiIT#expandedNodeLimit` [IT] — 設定の部品の値だけを見る（境界は単体テスト）
- C26: `RoleTransferApiIT.Audit#applyRow`（確かめ） [IT] — 段4で `RoleTransferAuditIT` から組 `Audit` へ移した。2巡目 段3で C27 `RoleConnectionUsageIT#transfer`（確かめ）の接続の数をまとめた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03（1 バイト超え）と C04（チャンク）は OU が同じで送り方が違う。送り方ごとに上限の判定の入口が違うため、残す価値あり。C03 と C24（約 1 KiB 超えを生の接続で最後まで書く）も、Tomcat が本文を読み捨てる経路を確かめる点で別。
- 残した（まとめない）: C10 と C12（別名の2つの形）、C15 と C16（重複キーの2つの形）は OU が同じで IN が違う。DSL の読み込みの決まり（`project.md` の Mandated: 信頼できない YAML の上限）の確かめで、まとめる候補にとどめる。YAML の安全な読み手の単体テスト（`role/transfer` や `common` の側）と重なる可能性が高い [要確認: `role/transfer` の PCL と見比べ、API の層では代表の1件ずつに絞れるか]。 段4の理由: 1つのメソッドの中の表明のまとまりで、代表の1件に絞る形は共通の決まりの 4 に当たり（段4の依頼で個別に挙げたテストではない）、`@ParameterizedTest` にすると流れるケースの数が変わるため。DSL の読み込みの決まり（project.md の Mandated）で要る確かめ。
- 重複候補: C02（ちょうど 5 MiB → 200）と C23（5 MiB を入口を持たれた間に送る）は本文が同じで環境が違う。
- 表「権限の書き出し」の C03 も 413 `PAYLOAD_TOO_LARGE` を確かめる（上限を小さく設定した場合）。
- まとめた（2巡目 段3）: C26（監査に残らない）と C27（接続の数）は同じ確かめで、`RoleTransferApiIT.Audit#applyRow` にまとめた（C27 の列を C26 に寄せた）。C22 は `RoleBusyLogTraceIT` を `RoleBusyApiIT` にまとめたときに移した。

### 権限の反映 `POST /api/admin/role-transfer/apply`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[本文と指紋]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 確かめと同じ本文と指紋（置き換えと作成） | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.2 | └ 指紋のヘッダーなし |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 大文字の指紋 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 63 桁の指紋 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 今と同じ内容（変化なし）で正しい指紋 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 確かめの後に設定が変わった（古い指紋） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 確かめていない任意の指紋 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ タグを含む本文と任意の指紋 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.9 | └ `Content-Type` が `application/json` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.10 | └ 300 ロールの本文 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.11 | └ DSL に無いスキーマを含む置き換え |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[環境]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DSL が無い（確かめの後に外す） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 同じ名前のロールを別の作成が確定させずに持つ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[応答と状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200、`created`・`replaced` の数、置き換えのロールの設定が本文どおり、名前は変えない、作ったロールの設定が書かれる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が指紋のヘッダーの `REQUIRED` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 `VALIDATION_FAILED`、`fieldErrors` が指紋のヘッダーの `INVALID_VALUE` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 400 `VALIDATION_FAILED` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 409 `ROLE_NO_CHANGE` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 409 `ROLE_TRANSFER_STALE` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 409（`code` は見ない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 400 `ROLE_TRANSFER_INVALID` の `TAG_NOT_ALLOWED`（指紋の比べより前に止める） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.9 | └ 415 `UNSUPPORTED_MEDIA_TYPE` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.10 | └ 409 `DSL_NOT_APPLIED` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.11 | └ 409 `ROLE_BUSY`、作成は 201、同じ名前の行は1つ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.12 | └ 200 |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-2 | **[監査・接続]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ `ROLE_TRANSFER_APPLIED` の行が増えない |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ SUCCESS が1行（操作した人、対象は空、`traceId`、detail にファイルの SHA-256・指紋・ロールごとの数） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.3 | └ FAILURE が1行（理由 `ROLE_TRANSFER_STALE`、対象は空、detail に要求の指紋） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.4 | └ detail は 16,384 文字以内の要約（`roleCount` と先頭の 50 ロール） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.5 | └ 1つのスレッドが同時に持つ接続は最大 2 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RoleTransferApiIT#checkAndApply`（反映） [IT]
- C02: `RoleTransferApiIT#fingerprintHeader`（なし） [IT]
- C03: `RoleTransferApiIT#fingerprintHeader`（大文字） [IT]
- C04: `RoleTransferApiIT#fingerprintHeader`（63 桁） [IT]
- C05: `RoleTransferApiIT#noChangeAndStale`（変化なし） [IT]
- C06: `RoleTransferApiIT#noChangeAndStale`（古い指紋） [IT]
- C07: `RoleTransferApiIT#dslAbsent`（反映） [IT]
- C08: `RoleTransferApiIT#sameNameRaceIsBusy` [IT]
- C09: `RoleTransferApiIT#unsupportedMediaType`（反映） [IT]
- C10: `RoleTransferLimitsApiIT#applyGuarded` [IT]
- C11: `RoleTransferApiIT.Audit#applyRow`（反映） [IT] — 段4で `RoleTransferAuditIT` から組 `Audit` へ移した（C12・C13 も同じ）
- C12: `RoleTransferApiIT.Audit#staleRow` [IT] — 2巡目 段3で C15 `RoleConnectionUsageIT#transfer`（任意の指紋。接続の数）をまとめた
- C13: `RoleTransferApiIT.Audit#summary` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06（古い指紋 → 409 `ROLE_TRANSFER_STALE`）と C12（任意の指紋 → 409 と FAILURE の監査）と C15（任意の指紋 → 409 と接続 2）は、同じ「指紋が合わない」を3つのクラスで確かめる。C12 と C15 は IN が同じ → まとめる候補。 段4の理由: C06 と C12 は段4で同じクラス（`RoleTransferApiIT`。C12 は組 `Audit`）になったが、IN（古い指紋・任意の指紋）と OU（応答・監査）が違い、どちらも他方に含まれない。C12 と C15 は同じ IN で別の確認事項（監査・接続の数）を見るテストで、1つのテストにすると流れるケースの数が減り、C15 の `RoleConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。
- まとめた（一部）: C01（反映 200 と状態）・C11（反映と監査）・C14（反映と接続）は IN がほぼ同じで OU が分かれる → まとめる候補。段4で、同じ準備（ロールの API・行の手伝い・管理者・見本の DSL）の C01 と C11 のクラスを `RoleTransferApiIT` にまとめた（もとの `RoleTransferAuditIT` は組 `Audit`）。テストは別のまま（どちらも他方に含まれず、1つのテストにすると流れるケースの数が減るため）。C14 は残した（まとめない）: `RoleConnectionUsageIT` は接続を貸す部品を包む設定を取り込み、文脈が違う。
- C08（作成の要求が同じ名前の鍵を持つ間の反映 → `ROLE_BUSY`）は表「ロールの作成」の C20（作成どうしの `ROLE_BUSY`）と同じ待ちの経路を反映の側から確かめる。
- まとめた（2巡目 段3）: C12 と C15（確かめていない任意の指紋）を `RoleTransferApiIT.Audit#staleRow` に、C11 と C14（反映の監査と接続の数）を `RoleTransferApiIT.Audit#applyRow` にまとめた（role-web の重複候補の要約の #19。C14・C15 の列を C11・C12 に寄せた）。適用は1つ目のトランザクションでロールと設定を書き、確定の後に監査を2本目の接続で書くため、置き換えか作成か（C11 と C14 の違い）によらず同じ本数になる。C01・C06 は別の確かめのため残した。

## 認可の表

### 管理の口の認可（主体: 未認証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧 `GET /api/admin/roles` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 作成 `POST /api/admin/roles` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 詳細 `GET /api/admin/roles/{roleId}` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 改名 `PUT /api/admin/roles/{roleId}` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 削除 `DELETE /api/admin/roles/{roleId}`（割り当てなしのロール） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 権限の木のスキーマ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 権限の木のテーブル |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 権限の木のカラム |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 権限の保存 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 権限の消去（DSL に無い対象） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 割り当ての一覧 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 利用者の割り当て |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ グループの割り当て |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ 利用者の外し |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.15 | └ グループの外し |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.16 | └ グループのロール `GET /api/admin/groups/{groupId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.17 | └ 利用者のロール `GET /api/admin/users/{userId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.18 | └ 受け渡しの書き出し |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.19 | └ 受け渡しの確かめ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.20 | └ 受け渡しの反映 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[主体]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 未認証（`ANONYMOUS`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 成功の状態コード（口ごとの 200・201・204） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 401 `AUTHENTICATION_REQUIRED` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 403 `ACCESS_DENIED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 拒否の後にロール・権限の設定・割り当て・作業ロールの保存の行が変わらない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ 利用者の `admin_flag` は偽のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAdminAuthorizationApiIT#authorization`（`LIST` by `ANONYMOUS`） [IT]
- C02: `RoleAdminAuthorizationApiIT#authorization`（`CREATE` by `ANONYMOUS`） [IT]
- C03: `RoleAdminAuthorizationApiIT#authorization`（`DETAIL` by `ANONYMOUS`） [IT]
- C04: `RoleAdminAuthorizationApiIT#authorization`（`RENAME` by `ANONYMOUS`） [IT]
- C05: `RoleAdminAuthorizationApiIT#authorization`（`DELETE` by `ANONYMOUS`） [IT]
- C06: `RoleAdminAuthorizationApiIT#authorization`（`SCHEMAS` by `ANONYMOUS`） [IT]
- C07: `RoleAdminAuthorizationApiIT#authorization`（`TABLES` by `ANONYMOUS`） [IT]
- C08: `RoleAdminAuthorizationApiIT#authorization`（`COLUMNS` by `ANONYMOUS`） [IT]
- C09: `RoleAdminAuthorizationApiIT#authorization`（`SAVE` by `ANONYMOUS`） [IT]
- C10: `RoleAdminAuthorizationApiIT#authorization`（`CLEAR` by `ANONYMOUS`） [IT]
- C11: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGNMENTS` by `ANONYMOUS`） [IT]
- C12: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_USER` by `ANONYMOUS`） [IT]
- C13: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_GROUP` by `ANONYMOUS`） [IT]
- C14: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_USER` by `ANONYMOUS`） [IT]
- C15: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_GROUP` by `ANONYMOUS`） [IT]
- C16: `RoleAdminAuthorizationApiIT#authorization`（`GROUP_ROLES` by `ANONYMOUS`） [IT]
- C17: `RoleAdminAuthorizationApiIT#authorization`（`USER_ROLES` by `ANONYMOUS`） [IT]
- C18: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_EXPORT` by `ANONYMOUS`） [IT]
- C19: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_CHECK` by `ANONYMOUS`） [IT]
- C20: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_APPLY` by `ANONYMOUS`） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 表の中には無い（20 列は口だけが違う）。`team.md` の必須のテスト（権限ごとの API の認可の共通の形）のため、消す候補にしない。
- この表から4枚は `@ParameterizedTest` の 20 の口 × 4つの主体 = 80 の組を主体ごとに分けた（主体ごとに 20 列）。

### 管理の口の認可（主体: 管理者の印だけを欠く利用者（すべてのスキーマに FULL・CREATE・DELETE のロールを作業ロールに持つ））

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧 `GET /api/admin/roles` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 作成 `POST /api/admin/roles` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 詳細 `GET /api/admin/roles/{roleId}` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 改名 `PUT /api/admin/roles/{roleId}` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 削除 `DELETE /api/admin/roles/{roleId}`（割り当てなしのロール） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 権限の木のスキーマ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 権限の木のテーブル |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 権限の木のカラム |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 権限の保存 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 権限の消去（DSL に無い対象） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 割り当ての一覧 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 利用者の割り当て |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ グループの割り当て |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ 利用者の外し |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.15 | └ グループの外し |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.16 | └ グループのロール `GET /api/admin/groups/{groupId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.17 | └ 利用者のロール `GET /api/admin/users/{userId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.18 | └ 受け渡しの書き出し |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.19 | └ 受け渡しの確かめ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.20 | └ 受け渡しの反映 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.21 | └ 管理の口のすべて（`@ApiAccess(ADMIN)` の口。ロール・グループ・利用者・招待・DSL の管理を含む 30 以上。パスの変数は 1、本文は `{}`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[主体]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理者の印だけを欠く利用者（すべてのスキーマに FULL・CREATE・DELETE のロールを作業ロールに持つ）（`FULL_ROLE_WITHOUT_ADMIN_FLAG`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 成功の状態コード（口ごとの 200・201・204） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 401 `AUTHENTICATION_REQUIRED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 403 `ACCESS_DENIED` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 拒否の後にロール・権限の設定・割り当て・作業ロールの保存の行が変わらない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2.2 | └ 利用者の `admin_flag` は偽のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleAdminAuthorizationApiIT#authorization`（`LIST` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C02: `RoleAdminAuthorizationApiIT#authorization`（`CREATE` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C03: `RoleAdminAuthorizationApiIT#authorization`（`DETAIL` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C04: `RoleAdminAuthorizationApiIT#authorization`（`RENAME` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C05: `RoleAdminAuthorizationApiIT#authorization`（`DELETE` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C06: `RoleAdminAuthorizationApiIT#authorization`（`SCHEMAS` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C07: `RoleAdminAuthorizationApiIT#authorization`（`TABLES` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C08: `RoleAdminAuthorizationApiIT#authorization`（`COLUMNS` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C09: `RoleAdminAuthorizationApiIT#authorization`（`SAVE` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C10: `RoleAdminAuthorizationApiIT#authorization`（`CLEAR` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C11: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGNMENTS` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C12: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_USER` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C13: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_GROUP` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C14: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_USER` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C15: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_GROUP` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C16: `RoleAdminAuthorizationApiIT#authorization`（`GROUP_ROLES` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C17: `RoleAdminAuthorizationApiIT#authorization`（`USER_ROLES` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C18: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_EXPORT` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C19: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_CHECK` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C20: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_APPLY` by `FULL_ROLE_WITHOUT_ADMIN_FLAG`） [IT]
- C21: `RoleGrantsNoAdminAccessIT#everyAdminEndpointRefuses` [IT] — 口を数えて回す1つのテスト

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C20（口ごとの 403）と C21（`RoleGrantsNoAdminAccessIT` が管理の口をすべて回す 403）は、同じ主体と同じ OU-1.3 を確かめ、C21 の口は C01〜C20 の口を含む（同じ層 [IT]）。C01〜C20 は拒否の後の状態まで読み直し、C21 は口の取りこぼしを防ぐ → 決まりで必要なテストのため、まとめる候補にとどめる。 段4の理由: 認可の表（決まりで要る）は既に口と主体の表（`@ParameterizedTest`）の形で、各 API の表の側の列は応答の形や拒否の後の状態も確かめ、どちらも他方に含まれない。片方を消す形は共通の決まりの 4 に当たる。

### 管理の口の認可（主体: 管理者）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧 `GET /api/admin/roles` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 作成 `POST /api/admin/roles` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 詳細 `GET /api/admin/roles/{roleId}` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 改名 `PUT /api/admin/roles/{roleId}` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 削除 `DELETE /api/admin/roles/{roleId}`（割り当てなしのロール） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 権限の木のスキーマ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 権限の木のテーブル |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 権限の木のカラム |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 権限の保存 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 権限の消去（DSL に無い対象） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 割り当ての一覧 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 利用者の割り当て |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ グループの割り当て |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ 利用者の外し |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.15 | └ グループの外し |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.16 | └ グループのロール `GET /api/admin/groups/{groupId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.17 | └ 利用者のロール `GET /api/admin/users/{userId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.18 | └ 受け渡しの書き出し |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.19 | └ 受け渡しの確かめ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.20 | └ 受け渡しの反映 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[主体]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理者（`ADMIN`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 成功の状態コード（口ごとの 200・201・204） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 401 `AUTHENTICATION_REQUIRED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 403 `ACCESS_DENIED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 拒否の後にロール・権限の設定・割り当て・作業ロールの保存の行が変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 利用者の `admin_flag` は偽のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAdminAuthorizationApiIT#authorization`（`LIST` by `ADMIN`） [IT]
- C02: `RoleAdminAuthorizationApiIT#authorization`（`CREATE` by `ADMIN`） [IT]
- C03: `RoleAdminAuthorizationApiIT#authorization`（`DETAIL` by `ADMIN`） [IT]
- C04: `RoleAdminAuthorizationApiIT#authorization`（`RENAME` by `ADMIN`） [IT]
- C05: `RoleAdminAuthorizationApiIT#authorization`（`DELETE` by `ADMIN`） [IT]
- C06: `RoleAdminAuthorizationApiIT#authorization`（`SCHEMAS` by `ADMIN`） [IT]
- C07: `RoleAdminAuthorizationApiIT#authorization`（`TABLES` by `ADMIN`） [IT]
- C08: `RoleAdminAuthorizationApiIT#authorization`（`COLUMNS` by `ADMIN`） [IT]
- C09: `RoleAdminAuthorizationApiIT#authorization`（`SAVE` by `ADMIN`） [IT]
- C10: `RoleAdminAuthorizationApiIT#authorization`（`CLEAR` by `ADMIN`） [IT]
- C11: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGNMENTS` by `ADMIN`） [IT]
- C12: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_USER` by `ADMIN`） [IT]
- C13: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_GROUP` by `ADMIN`） [IT]
- C14: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_USER` by `ADMIN`） [IT]
- C15: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_GROUP` by `ADMIN`） [IT]
- C16: `RoleAdminAuthorizationApiIT#authorization`（`GROUP_ROLES` by `ADMIN`） [IT]
- C17: `RoleAdminAuthorizationApiIT#authorization`（`USER_ROLES` by `ADMIN`） [IT]
- C18: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_EXPORT` by `ADMIN`） [IT]
- C19: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_CHECK` by `ADMIN`） [IT]
- C20: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_APPLY` by `ADMIN`） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 管理者の成功の列は、各 API の表の成功の列（例: 表「ロールの作成」の C26、表「割り当ての読み取り」の C10〜C12）と IN・OU が重なる。認可の表の行として必要なため、まとめる候補にとどめる。 段4の理由: 認可の表（決まりで要る）は既に口と主体の表（`@ParameterizedTest`）の形で、各 API の表の側の列は応答の形や拒否の後の状態も確かめ、どちらも他方に含まれない。片方を消す形は共通の決まりの 4 に当たる。

### 管理の口の認可（主体: 停止中の管理者（既存のアクセストークン））

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧 `GET /api/admin/roles` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 作成 `POST /api/admin/roles` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 詳細 `GET /api/admin/roles/{roleId}` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 改名 `PUT /api/admin/roles/{roleId}` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 削除 `DELETE /api/admin/roles/{roleId}`（割り当てなしのロール） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 権限の木のスキーマ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 権限の木のテーブル |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 権限の木のカラム |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 権限の保存 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 権限の消去（DSL に無い対象） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 割り当ての一覧 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 利用者の割り当て |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ グループの割り当て |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ 利用者の外し |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.15 | └ グループの外し |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.16 | └ グループのロール `GET /api/admin/groups/{groupId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.17 | └ 利用者のロール `GET /api/admin/users/{userId}/roles` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.18 | └ 受け渡しの書き出し |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.19 | └ 受け渡しの確かめ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.20 | └ 受け渡しの反映 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[主体]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 停止中の管理者（既存のアクセストークン）（`SUSPENDED_ADMIN`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 成功の状態コード（口ごとの 200・201・204） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 401 `AUTHENTICATION_REQUIRED` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 403 `ACCESS_DENIED` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 拒否の後にロール・権限の設定・割り当て・作業ロールの保存の行が変わらない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ 利用者の `admin_flag` は偽のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RoleAdminAuthorizationApiIT#authorization`（`LIST` by `SUSPENDED_ADMIN`） [IT]
- C02: `RoleAdminAuthorizationApiIT#authorization`（`CREATE` by `SUSPENDED_ADMIN`） [IT]
- C03: `RoleAdminAuthorizationApiIT#authorization`（`DETAIL` by `SUSPENDED_ADMIN`） [IT]
- C04: `RoleAdminAuthorizationApiIT#authorization`（`RENAME` by `SUSPENDED_ADMIN`） [IT]
- C05: `RoleAdminAuthorizationApiIT#authorization`（`DELETE` by `SUSPENDED_ADMIN`） [IT]
- C06: `RoleAdminAuthorizationApiIT#authorization`（`SCHEMAS` by `SUSPENDED_ADMIN`） [IT]
- C07: `RoleAdminAuthorizationApiIT#authorization`（`TABLES` by `SUSPENDED_ADMIN`） [IT]
- C08: `RoleAdminAuthorizationApiIT#authorization`（`COLUMNS` by `SUSPENDED_ADMIN`） [IT]
- C09: `RoleAdminAuthorizationApiIT#authorization`（`SAVE` by `SUSPENDED_ADMIN`） [IT]
- C10: `RoleAdminAuthorizationApiIT#authorization`（`CLEAR` by `SUSPENDED_ADMIN`） [IT]
- C11: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGNMENTS` by `SUSPENDED_ADMIN`） [IT]
- C12: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_USER` by `SUSPENDED_ADMIN`） [IT]
- C13: `RoleAdminAuthorizationApiIT#authorization`（`ASSIGN_GROUP` by `SUSPENDED_ADMIN`） [IT]
- C14: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_USER` by `SUSPENDED_ADMIN`） [IT]
- C15: `RoleAdminAuthorizationApiIT#authorization`（`UNASSIGN_GROUP` by `SUSPENDED_ADMIN`） [IT]
- C16: `RoleAdminAuthorizationApiIT#authorization`（`GROUP_ROLES` by `SUSPENDED_ADMIN`） [IT]
- C17: `RoleAdminAuthorizationApiIT#authorization`（`USER_ROLES` by `SUSPENDED_ADMIN`） [IT]
- C18: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_EXPORT` by `SUSPENDED_ADMIN`） [IT]
- C19: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_CHECK` by `SUSPENDED_ADMIN`） [IT]
- C20: `RoleAdminAuthorizationApiIT#authorization`（`TRANSFER_APPLY` by `SUSPENDED_ADMIN`） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 未認証の表と OU が同じで、主体だけが違う。停止中の管理者を認証の入口で拒否することは auth の機能の確かめと重なる可能性がある [要確認: auth の PCL]。決まりで必要なテストのため、まとめる候補にとどめる。 段4の理由: 認証の失敗の場合（決まりで要る）で、主体の作り方（トークンなし・停止中の既存のトークン）が違い、どちらも他方に含まれない。認可の表（決まりで要る）は既に口と主体の表（`@ParameterizedTest`）の形で、各 API の表の側の列は応答の形や拒否の後の状態も確かめ、どちらも他方に含まれない。片方を消す形は共通の決まりの 4 に当たる。

### 自分の口の認可 `/api/me/work-role`・`/api/me/permissions/*`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作業ロールの読み取り | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 作業ロールの切り替え |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 自分の権限の木のスキーマ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 自分の権限の木のテーブル |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.5 | └ 自分の権限の木のカラム |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[主体]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 未認証（`ANONYMOUS`） | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 停止中の利用者（既存のアクセストークン）（`SUSPENDED`） |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.3 | └ ログインした利用者（ロール1つが割り当て済み）（`SIGNED_IN`） |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 成功の状態コード（読み取りは 200、切り替えは 204） |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  | ◯ |
| OU | OU-1.2 | └ 401 `AUTHENTICATION_REQUIRED` | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 拒否の後に作業ロールの保存が無いまま | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RoleAdminAuthorizationApiIT.Me#authorization`（`WORK_ROLE_READ` by `ANONYMOUS`） [IT]
- C02: `RoleAdminAuthorizationApiIT.Me#authorization`（`WORK_ROLE_READ` by `SUSPENDED`） [IT]
- C03: `RoleAdminAuthorizationApiIT.Me#authorization`（`WORK_ROLE_READ` by `SIGNED_IN`） [IT]
- C04: `RoleAdminAuthorizationApiIT.Me#authorization`（`WORK_ROLE_SWITCH` by `ANONYMOUS`） [IT]
- C05: `RoleAdminAuthorizationApiIT.Me#authorization`（`WORK_ROLE_SWITCH` by `SUSPENDED`） [IT]
- C06: `RoleAdminAuthorizationApiIT.Me#authorization`（`WORK_ROLE_SWITCH` by `SIGNED_IN`） [IT]
- C07: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_SCHEMAS` by `ANONYMOUS`） [IT]
- C08: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_SCHEMAS` by `SUSPENDED`） [IT]
- C09: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_SCHEMAS` by `SIGNED_IN`） [IT]
- C10: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_TABLES` by `ANONYMOUS`） [IT]
- C11: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_TABLES` by `SUSPENDED`） [IT]
- C12: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_TABLES` by `SIGNED_IN`） [IT]
- C13: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_COLUMNS` by `ANONYMOUS`） [IT]
- C14: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_COLUMNS` by `SUSPENDED`） [IT]
- C15: `RoleAdminAuthorizationApiIT.Me#authorization`（`MY_COLUMNS` by `SIGNED_IN`） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 表の中には無い（`@ParameterizedTest` の 5 の口 × 3つの主体 = 15 列）。必須の認可のテストのため、消す候補にしない。ログインした利用者の成功の列は、表「作業ロールの読み取りと切り替え」「自分の権限の木」の成功の列と重なる → まとめる候補にとどめる。 段4でも残した（まとめない）: 認可の表（決まりで要る）は既に口と主体の表（`@ParameterizedTest`）の形で、各 API の表の側の列は応答の形や拒否の後の状態も確かめ、どちらも他方に含まれない。片方を消す形は共通の決まりの 4 に当たる。
- 自分の口には「要る権限だけを欠く利用者（403）」の主体が無い。自分の口はログインしていれば使えるため（`team.md` の共通の形の 403 の行は当たらない）。
- まとめた（2巡目 段3）: 同じ文脈（`AuthApiSpringBootTest`）と同じ準備（ロールの API・主体・行の手伝い・見本の DSL）をそれぞれ起こしていた `RoleMeAuthorizationApiIT` を、`RoleAdminAuthorizationApiIT` の組 `Me`（`@Nested`）にまとめた（Spring のテストの文脈の起動が2回から1回）。表の 15 行（401・200・204）と確かめはもとのまま。

## ログ・指標

### ログと応答への秘密・個人の値の漏れ（TRACE）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[流す操作（ログの水準を TRACE にして）]** |  |  |  |
| IN | IN-1.1 | └ ロールの作成・同じ名前の作成・権限の保存・テーブルの木（目印の名前のテーブルの設定あり）・消去・一覧・詳細・削除 | ◯ |  |  |
| IN | IN-1.2 | └ 表示名に目印を入れた利用者で、割り当て・割り当ての一覧・利用者のロール・作業ロールの読み取り・切り替え・自分の木・外し |  | ◯ |  |
| IN | IN-1.3 | └ 目印の名前のロールと対象を持つ YAML で、確かめ・反映・誤りのある確かめ・書き出し（Spring JDBC も TRACE） |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |
| OU | OU-1.1 | └ 状態コードが期待どおり（201・409・204・200・204・200・200・204） | ◯ |  |  |
| OU | OU-1.2 | └ 状態コードが期待どおり（204・200・200・200・204・200・204） |  | ◯ |  |
| OU | OU-1.3 | └ 状態コードが期待どおり（200・200・400・200） |  |  | ◯ |
| OU | OU-1.4 | └ 応答にパスワードのハッシュ・トークンのハッシュ・`nameKey` を含まない | ◯ | ◯ |  |
| OU | OU-1.5 | └ 割り当ての一覧の応答には利用者のメールが載る（画面に出す値） |  | ◯ |  |
| OU | OU-1.6 | └ 書き出しの本文には目印が載る |  |  | ◯ |
| OU | OU-2 | **[ログ]** |  |  |  |
| OU | OU-2.1 | └ メソッドの呼び出しの追跡が出ている | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ ログに操作した人のメール・パスワード・値を持つ結果の文字列（値を持つ `Done`・`RoleDetail`・`PermissionSetting`）を含まない | ◯ |  |  |
| OU | OU-2.3 | └ store の結果は種類だけ（`Done`・`Rejected[NAME_DUPLICATE]`） | ◯ |  |  |
| OU | OU-2.4 | └ ログに利用者のメール・表示名・目印・管理者のメール・パスワードを含まない（結果は件数だけ） |  | ◯ |  |
| OU | OU-2.5 | └ ログに YAML のロール名・対象の名前（目印）・メール・パスワードを含まない |  |  | ◯ |
| OU | OU-3 | **[監査]** |  |  |  |
| OU | OU-3.1 | └ ROLE_ の監査の行に操作した人のメール・ハッシュを含まない | ◯ |  |  |
| OU | OU-3.2 | └ 割り当て・外し・切り替えの監査の行に利用者のメール・表示名を含まない |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RoleSecretLeakIT.Operations#noSecretsInTheLog` [IT] — 段4で、もとのクラスの3つのテストを組 `Operations` へ移した
- C02: `RoleSecretLeakIT.Operations#noPersonalValuesOfAssignedUsers` [IT]
- C03: `RoleSecretLeakIT.Operations#noYamlContentInTheLog` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無い。機能ごとの `SecretLeakIT` は `team.md` の決まりで必要なテストのため、消す候補にしない。
- ほかの表との重なり: 一意の違反の文の漏れは `RoleSecretLeakIT.UniqueViolation`（段4でもとの `RoleUniqueViolationSecretLeakIT` をまとめた。表「ロールの作成」の C19。INFO の回の C18 は段3で消した）、`ROLE_BUSY` のログの項目は `RoleBusyLogTraceIT`（表「ロールの作成」の C21、表「権限の保存」の C18、表「割り当てと外し」の C22、表「権限の確かめ」の C22）に載せた。違反の文の確かめは `RoleSecretLeakIT` に足してまとめる候補。→ まとめた: 段4で、同じ文脈（待ち合わせの口を取り込む）の1つのクラス `RoleSecretLeakIT` の組 `UniqueViolation` にした。表の列は「ロールの作成」の C19 のまま。`ROLE_BUSY` のログの項目の `RoleBusyLogTraceIT` は残した（まとめない）: 漏れの確かめではなく WARN の項目の確かめで、文脈も違う（待ち合わせの口を取り込まない）。2巡目 段3で、`RoleBusyLogTraceIT` は `RoleBusyApiIT` にまとめた（表「ロールの作成」の C21 と表「権限の保存」の C18 は C20・C17 に寄せ、表「割り当てと外し」の C22 と表「権限の確かめ」の C22 は `RoleBusyApiIT` へ移した）。

### HTTP の指標のパスの型 `http.server.requests`

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[流す操作]** |  |
| IN | IN-1.1 | └ ロールの管理（B4）と割り当て・作業ロール・自分の木（B5）の口を一通り呼ぶ | ◯ |
| OU | OU-1 | **[指標]** |  |
| OU | OU-1.1 | └ ロールの口の `uri` はパスの型の9つちょうどで、ID・スキーマ名を含まない | ◯ |
| OU | OU-1.2 | └ 自分の口と利用者のロールの読み取りもパスの型で、数字を含まない | ◯ |
| OU | OU-1.3 | └ `POST /api/admin/roles` の 201 のタイマーがあり、数が正 | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleMetricsIT#uriTemplates` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 無い。受け渡しの口（B6）は呼んでいない [要確認: 受け渡しの口の指標を確かめるテストがほかにあるか]。

## 内部DB の表と構造の決まり

### ロール・権限の設定・割り当て・作業ロールの保存の表（V11・V12）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 情報スキーマで roles・permission_settings の制約と列の長さを読む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 3つの値がすべて設定なしの設定の行を足す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ テーブルの無いカラムの設定の行を足す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ カラムに補助権限を持つ行を足す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 許さない主権限の値の行を足す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 補助権限だけの行と、カラムの NONE の行を足す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 大文字小文字だけが違う名前の鍵のロールを足す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 設定を持つロールを削除する |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 存在しないロールの設定を足す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ `Role`・`PermissionSetting` を JPA で書き、JPQL と主キーで読む |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 割り当て・作業ロールの保存の表の制約・索引・`users` の列を読む |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.13 | └ 同じ割り当ての2行目を足す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.14 | └ 存在しないロール・利用者・グループへの割り当てを足す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.15 | └ 割り当てを持つロール・グループを削除する |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.16 | └ 存在しないロールの作業ロールの保存を足す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.17 | └ 同じ利用者の作業ロールの保存の2行目、存在しない利用者の保存を足す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.18 | └ 割り当てと作業ロールの保存のエンティティを JPA で書き、JPQL と主キーで読む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 名前の付いた制約（検査・外部キー・主キー・一意）と列の長さ（128・256・8） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `CK_PERMISSION_SETTINGS_ANY` の違反 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `CK_PERMISSION_SETTINGS_LEVEL` の違反 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ `CK_PERMISSION_SETTINGS_COLUMN_AUX` の違反 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ `CK_PERMISSION_SETTINGS_MAIN` の違反 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 1行ずつ足せる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ `UK_ROLES_NAME_KEY` の違反 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ `FK_PERMISSION_SETTINGS_ROLE` の違反 |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ JPQL で名前と件数が読め、主キーで設定が読め、`toString` に対象の名前を含まず、表の列の値（空文字のカラム名など）が決まりどおり |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ 名前の付いた外部キー・主キー・索引があり、`users.admin_flag` が残る |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.12 | └ 割り当ての主キーの違反 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.13 | └ 割り当ての外部キー（ロール・利用者・グループ）の違反 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.14 | └ ロール・グループの削除が割り当ての外部キーの違反 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.15 | └ 足せる（ロールへの外部キーが無い） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.16 | └ 主キー（利用者ごと1行）の違反と、利用者の外部キーの違反 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.17 | └ エンティティが JPQL・主キーで読め、割り当ての `toString` は ID だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C02: `RoleSchemaIT#constraintsAndLengths` [IT]
- C03: `RoleSchemaIT#checkConstraints`（すべて設定なし） [IT]
- C04: `RoleSchemaIT#checkConstraints`（テーブルの無いカラム） [IT]
- C05: `RoleSchemaIT#checkConstraints`（カラムの補助権限） [IT]
- C06: `RoleSchemaIT#checkConstraints`（主権限の値） [IT]
- C07: `RoleSchemaIT#checkConstraints`（通る行） [IT]
- C08: `RoleSchemaIT#uniqueAndForeignKey`（名前の鍵） [IT]
- C09: `RoleSchemaIT#uniqueAndForeignKey`（設定を持つロールの削除） [IT]
- C10: `RoleSchemaIT#uniqueAndForeignKey`（存在しないロールの設定） [IT]
- C11: `RoleSchemaIT#entitiesRoundTrip` [IT]
- C12: `RoleSchemaIT#assignmentTablesApplied` [IT]
- C13: `RoleSchemaIT#assignmentKeysAndForeignKeys`（2行目） [IT]
- C14: `RoleSchemaIT#assignmentKeysAndForeignKeys`（存在しない相手） [IT]
- C15: `RoleSchemaIT#assignmentKeysAndForeignKeys`（削除） [IT]
- C16: `RoleSchemaIT#workRoleSelectionKeys`（存在しないロール） [IT]
- C17: `RoleSchemaIT#workRoleSelectionKeys`（2行目・存在しない利用者） [IT]
- C18: `RoleSchemaIT#assignmentEntitiesRoundTrip` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01 の `users.admin_flag` が残ることの確かめ（残す側は C12）。どちらも同じ起動の後の同じ `users` の列を読み、C12 の確かめ（`TABLE_SCHEMA` を `PUBLIC` に絞る）が同じ OU を持つ。V11 の履歴の確かめ（C01）は残した。広げてから縮める二段の決まりの `admin_flag` の確かめは C12 と、表「移行の前の版との互換」の C02・C05 に残る。
- C08（名前の鍵の一意）は、表「ロールの作成」の C08・C16 が API の層で同じ制約に当たる。DB の制約の名前（store が読み替え先を決めるのに使う）を確かめる点はこの表にしか無い → 残す価値あり。
- PostgreSQL の内部DB での同じ表の確かめは `role/postgres` の Pg-IT にある（このファイルの対象外）。
- 消した（2巡目 段3）: C01（`RoleSchemaIT#migrationApplied`。V11 の移行の履歴の行）と、C12（`RoleSchemaIT#assignmentTablesApplied`）の V12 の移行の履歴の行の確かめ。残す側は、すべての結合テストの起動（Flyway の移行と Hibernate の `validate`。`application.yaml` の `ddl-auto: validate`）と、同じ表の C02〜C18（V11・V12 の表・列・制約・索引）。移行が失敗すれば Flyway が起動を止め、移行が当たらなければ `validate` が表と列の不足で起動を止める。

### 移行の前の版との互換（V11・V12）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[移行と書き込み]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ V11 まで当てた DB に、前の版（V1〜V10）の Flyway で検証と移行をする | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ V12 まで当てた DB に、V1〜V10 と V1〜V11 の Flyway で検証と移行をする |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 前の版（V1〜V10）で利用者と監査の行を書いた後に V11 を当てる |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ V11 の後に、前の版の列だけで利用者と監査の行を書く |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ V11 の版で利用者・ロール・監査の行を書いた後に V12 を当てる |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ V12 の後に、前の版の列だけで利用者と監査の行を書く |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 検証が成功し、移行は 0 件、版は当てた版のまま | ◯ |  |  | ◯ |  |  |
| OU | OU-1.2 | └ V11 が1件当たり、利用者の `admin_flag` と監査の行が変わらず、ロールと設定の表は空 |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 書けて読める（`admin_flag` と監査の対象の列） |  |  | ◯ |  |  | ◯ |
| OU | OU-1.4 | └ V12 が1件当たり、利用者・ロール・監査の行が変わらず、割り当て・作業ロールの保存の表は空 |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `RoleMigrationCompatibilityIT#previousFlywayIgnoresTheFutureMigration` [IT]
- C02: `RoleMigrationCompatibilityIT#existingRowsSurviveTheMigration` [IT]
- C03: `RoleMigrationCompatibilityIT#previousVersionWritesAfterTheMigration` [IT]
- C04: `RoleMigrationCompatibilityIT#olderFlywaysIgnoreV12` [IT]
- C05: `RoleMigrationCompatibilityIT#existingRowsSurviveV12` [IT]
- C06: `RoleMigrationCompatibilityIT#previousVersionWritesAfterV12` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C04、C03 と C06 は OU が同じで、当てた版（V11・V12）が違う。C04 は V1〜V10 の Flyway も回すため、C01 の確かめを含む → C01 は消す候補。ただし `team.md` の Deployment（広げてから縮める二段・戻しの確かめ）の決まりに当たるテストのため、まとめる候補にとどめる。 段4でも残した（まとめない）: 移行の互換のテスト（決まりで要る）で、片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- ほかの機能の `*MigrationCompatibilityIT`（`AuditMigrationCompatibilityIT` など）と同じ形 [要確認: audit の PCL と見比べる]。

### 構造の決まり（role の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査するクラスの範囲]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `role` の全クラス（テストを除く本体） | ◯ |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ `role` の外のクラス（audit・navigation・businessdata を含む） |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ `role.store`・`role.service` と、その外の `role` のクラス |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ `role.service` |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ `role.repository` の Spring Data の口 |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ `role.transfer` |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[決まり]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 依存先は自分・group と user と dsl の service・domain・common だけで、dsl の parse・validate、group の store・repository、user の repository に依存しない | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ role に依存するのは audit（`role.domain` だけ）・navigation と businessdata（`role.service`・`role.domain` だけ）だけ |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ `role.store` を使うのは `role.service` だけ、`RoleStore` を持つのは `RoleStoreTransactions` だけ |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ `EntityManager`・`JdbcTemplate` を使わない |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 書き込みの方法（`@Modifying`・save などの名前）を持たず、`CrudRepository`・`ListCrudRepository` を継がない |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ `@Transactional` を付けず、`TransactionTemplate` を使うのは `role.service` だけ |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ group.service のうち使うのは role に出す口とその型だけ |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ DB の部品（`EntityManager`・`JdbcTemplate`・`role.repository`・`role.store`）と `dsl.parse` に依存しない |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[規則の空振りでないことの確かめ]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 規則が見分ける依存が実際にある（例: role → group.service、audit → role.domain、store → EntityManager） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleBoundaryArchitectureTest#dependsOnlyOnAllowedPackages` [Arch]
- C02: `RoleBoundaryArchitectureTest#onlyAuditNavigationAndBusinessDataDependOnRole` [Arch]
- C03: `RoleBoundaryArchitectureTest#onlyServiceUsesStore` [Arch]
- C04: `RoleBoundaryArchitectureTest#serviceDoesNotUseEntityManagerOrJdbc` [Arch]
- C05: `RoleBoundaryArchitectureTest#repositoryIsReadOnly` [Arch]
- C06: `RoleBoundaryArchitectureTest#transactionsOnlyInService` [Arch]
- C07: `RoleBoundaryArchitectureTest#usesOnlyGroupPorts` [Arch]
- C08: `RoleBoundaryArchitectureTest#transferIsPure` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04（service は `EntityManager`・`JdbcTemplate` を使わない）と C08（transfer は DB の部品を使わない）は対象のパッケージが違う。C01 の許す依存の一覧は C07 の group の口の絞り込みを含まない（C07 の方が細かい）→ 重ならない。
- 全体の層の決まり（`ArchitectureTest`）と businessdata の境界（`BusinessDataBoundaryArchitectureTest`）にも role への依存の決まりがあり、C02 の businessdata の行と重なる可能性がある [要確認: `docs/pcl/backend/businessdata-service.md` の構造の表と見比べる]。
