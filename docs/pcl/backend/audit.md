# 監査（audit）のテストの PCL

`backend/src/test/java/cherry/mastersmith/audit/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/audit/AuditBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditTextTest.java` | [Unit]・[Prop] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditEventTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditEventGroupTargetTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditEventFactoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditRoleEventFactoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditRoleDetailJsonTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditGroupEventFactoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditDslEventFactoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditBusinessDataEventFactoryTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditSchemaIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/domain/AuditMigrationCompatibilityIT.java` | [IT]（Spring を起動しない組み込みの H2） |
| `backend/src/test/java/cherry/mastersmith/audit/repository/AuditEventRepositoryIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/postgres/PgAuditFlowIT.java` | [Pg-IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditEventRecorderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditEventListenerTest.java` | [Unit]（段4で、もとの `AuditDslEventListenerTest`・`AuditGroupEventListenerTest`・`AuditRoleEventListenerTest`・`AuditBusinessDataEventListenerTest` を組 `Dsl`・`Group`・`Role`・`GroupAndRole`・`BusinessData`（`@Nested`）にまとめた） |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditAuthenticationEventsIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditRollbackIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditAccessDeniedIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditWriteFailureIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditWriteTimingIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditNotInAppLogIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditTraceIdIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/AuditSecretLeakIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/UserAdminAuditIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/UserAdminAuditWriteFailureIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/GroupAuditIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/GroupAuditWriteFailureIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/audit/service/PasswordChangedAuditIT.java` | [IT] |

## 表の目次

- domain
  - AuditText（記録する文字の切り詰め）
  - AuditEvent（監査イベントの形）
  - AuditEventFactory（認証・アクセス拒否の写し取り）
  - AuditEventFactory（パスワード変更・招待・登録の写し取り）
  - AuditEventFactory（利用者の管理・起動時の写し取り）
  - AuditEventFactory（ロールの操作の写し取り）
  - AuditDetailJson（ロールの操作の detail の JSON）
  - AuditEventFactory・AuditDetailJson（グループの操作の写し取りと detail）
  - AuditEventFactory（DSL の操作の写し取り）
  - AuditEventFactory（業務データの操作の写し取り）
  - 監査の表（`audit_events`）の定義と保存（AuditEvent の永続化・AuditEventRepository）
  - 監査の移行の前の版との互換（Flyway の V1〜V9 と今の版）
  - 監査の記録の代表の流れ（内部DB を PostgreSQL にした結合テスト）
- service（単体テスト）
  - AuditEventRecorder（追記の部品）
  - AuditEventListener（認証・アクセス拒否の受け取り）
  - AuditEventListener（パスワード変更の受け取り）
  - AuditEventListener（招待・登録・利用者の管理・初期管理者の受け取り）
  - AuditEventListener（DSL・グループ・ロール・業務データの受け取り）
- service（結合テスト）
  - 認証の出来事の監査の行（`POST /api/auth/login`・`POST /api/auth/logout` から `audit_events` まで）
  - アクセス拒否の監査の行（管理の API から `audit_events` まで）
  - 監査の書き込みの失敗と遅れ（元の操作への影響）
  - 監査とアプリのログ（記録の代用・追跡 ID・秘密情報）
  - 利用者の管理の操作の監査の行（`POST /api/admin/users/{id}/<操作>` から `audit_events` まで）
  - グループの操作の監査の行（グループの管理の API から `audit_events` まで）
  - パスワード変更の監査の行（`POST /api/me/password` から `audit_events` まで）
- 構造の決まり
  - 構造の決まり（audit の境界）

## 重複候補の要約

- 表は 26 枚、列は 296 列（段3で構造の決まり（audit の境界）の1列を消した。前は 297 列）。段3では、ほかに名前の長さの確かめ（2か所）を列の中から消した。`重複候補` の記述は 71 件（「なし」とした 2 件を含む）。監査は「写し取り（AuditEventFactory）の Unit」「受け取り（AuditEventListener）の Unit」「API から行までの IT」の3段で同じ出来事を確かめるため、層をまたぐ重なりが多い。IT は Spring の出来事の配線・トランザクション・実際の行とログを見るため、多くは価値の差がある。
- 同じ層で IN・OU が同じで、整理の効果がはっきりしているもの:
  1. `AuditBusinessDataEventListenerTest#mappingIsCompleteAndShort`（段4の後は `AuditEventListenerTest.BusinessData#mappingIsComplete`）の後半（すべての種類と理由の名前が 32 文字以下）と `AuditEventTest#namesFitIntoTheColumns`。Unit どうしで完全に同じ → 前者の後半は消す候補。段3で後半を消し、テストの名前を `mappingIsComplete` に変えた。
  2. `AuditRoleEventFactoryTest#namesFitTheColumns` は `AuditEventTest#namesFitIntoTheColumns` に含まれる（Unit どうし）→ 消す候補（ROLE_ の数の確かめだけを残すならまとめる）。段3で名前の長さの確かめを消し、ROLE_ の数の確かめだけを `sevenRoleEventTypes` として残した。
  3. `AuditSchemaIT#savedAndReadBack` と `AuditEventRepositoryIT#appendedEventIsReadBack`（H2 の IT どうし、保存して読み直す）。前者が後者を含む → 後者は消す候補。段3では残した（入口が EntityManager とリポジトリで違い、リポジトリの `findById` を通るのは後者だけ）。
  4. `AuditNotInAppLogIT#theTableIsTheOnlyStore` と `AuditAuthenticationEventsIT#loginSucceededIsRecorded`・`#failureReasonsAreRecorded`（同じ要求で行が増える）→ 前者は消す候補。段3では残した（1つのテストで前者の IN・OU を含むものが無い）。
  5. `AuditAuthenticationEventsIT#everyRowCarriesATraceId` は `AuditTraceIdIT#newTraceIsCarriedIntoTheAuditRow`・`#differentRequestsGetDifferentTraceIds` に含まれる → 消す候補。段3では残した（前者は表のすべての行を見るが、後者は自分で足した最後の行だけを見る）。
- そのほかの目立つもの: `AuditSchemaIT#previousVersionInsertLeavesNewColumnsEmpty` と `AuditMigrationCompatibilityIT#previousVersionAppendsAfterTheMigration`（前の版の列だけの追記）、`AuditAuthenticationEventsIT#auditInsertRunsOnTheRequestThread` と `#suspendedLoginsAreRecorded`（同じスレッドの insert 1文）、`AuditWriteTimingIT#slowWriteLogsOneWarning` と `#eachSlowWriteLogsItsOwnWarning`、`AuditNotInAppLogIT#successfulRecordIsOnlyInTheTable` と `#otherEventsAreOnlyInTheTable`、受け手の宣言（`receivesAfterCommit`）を確かめる3つのテスト（グループ・ロール・業務データ）、null の出来事の扱い（`AuditGroupEventListenerTest#missingEventIsLoggedWithEmptyFields` と `AuditRoleEventListenerTest#missingEventIsLoggedWithEmptyFields`）、detail が長すぎる出来事（`AuditGroupEventListenerTest#tooLongDetailOfMemberEventFallsBackToEventFields` と `AuditRoleEventListenerTest#buildFailureFallsBackToEventFields`）、User-Agent の切り詰めを出来事の種類ごとに確かめる `AuditEventFactoryTest` の3つのテスト。段4で、受け手の宣言・null の出来事・detail が長すぎる出来事・User-Agent の切り詰めの4つは、それぞれ1つの表（`@ParameterizedTest`）にまとめた。ほかは残した（各表の変換メモを参照）。
- 段4（重複をまとめる）で、受け取りの単体テストの5つのクラスを `AuditEventListenerTest` の1つ（組は `@Nested`）にまとめ、3つのクラスに写しがあった受け手の宣言（AFTER_COMMIT・fallbackExecution）の確かめを、メソッドの名前と出来事の型の一覧をリフレクションで回す1つの表（`#receivesAfterCommit`）にした。グループとロールで同じ形だった null の出来事の扱いと detail が長すぎる出来事の扱いも、それぞれ1つの表（`GroupAndRole#missingEventIsLoggedWithEmptyFields`・`#tooLongDetailFallsBackToEventFields`）にした。`AuditEventFactoryTest` の User-Agent の切り詰めの3つ（パスワード変更・招待・利用者の管理）も、出来事だけが違う同じ形のため1つの表（`#userAgentIsTruncated`）にした。監査の失敗の場合のテストの中身は減らしていない。流れるケースの数は変わらない（列は消していない）。結合テスト（`AuditNotInAppLogIT`・`AuditWriteTimingIT` など）は、クラスごとに取り込む部品か設定が違い（同じ文脈のクラスが audit の中に無い）、同じクラスの中のメソッドの重なりは入力と確認事項が違うため、まとめなかった。ほかの「まとめる候補」は、片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）・同じ入力で別の確認事項を見るテスト・層が違う組・性質ベースのテストとの重なり・決まりで要るテスト・Pg-IT のため、各表の変換メモに「残した（まとめない）」と理由を書いた。
- 書き込みの失敗の扱い（`AuditWriteFailureIT`・`UserAdminAuditWriteFailureIT`・`GroupAuditWriteFailureIT`、`PasswordChangedAuditIT#failingWriteKeepsTheResponses`）は同じ形を出来事の種類ごとに IT で確かめる。受け手の共通の経路は Unit で確かめているため、IT は代表に絞る候補（応答と状態の確かめは操作ごとに意味がある）。段4でも残した（まとめない）: 4つのクラスは取り込む部品（失敗させる保存のほかに、待ち合わせの口・取り消しの役など）と起動の構成が違い、文脈が違う。代表に絞る形は流れる確かめが減り、監査の失敗の場合の確かめは決まりで要るため。
- 決まりで必要なテスト（認証の失敗の場合、管理の操作の監査、`AuditSecretLeakIT`、性質ベースのテスト、`PgAuditFlowIT`）は、重なっても「まとめる候補」までにとどめ、Pg-IT は整理の対象にしない。

---

## domain

### AuditText（記録する文字の切り詰め）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `truncate`（上限を与える） | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ `enteredEmail`（上限 254） |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ `requestPath`（上限 512） |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ `userAgent`（上限 512） |  |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 任意の文字（200 まで）と上限 1〜64（ランダム） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ サロゲートペアの間に日本語1文字（ランダムな個数と上限） |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 上限以下の任意の文字（ランダム） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 上限を超える長さ（日本語のメールアドレス・ASCII の道） |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 上限の位置にサロゲートペアがかかる |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.6 | └ null |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 空文字 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 前後の空白と改行・タブなどの制御文字を含む |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 上限が 0 |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ コードポイント数が上限以下 | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 元の値の先頭の部分 |  | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 対になっていないサロゲートを残さない |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 上限以内ならそのまま |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 上限のコードポイント数ちょうどに切る（サロゲートペアは1文字と数え、char の数は上限を超えうる） |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ サロゲートペアがはみ出すときは、その手前で切る |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ null は null、空は空のまま |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.8 | └ 空白・制御文字を書き換えない |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditTextTest#neverExceedsTheLimit` [Prop]
- C02: `AuditTextTest#isAPrefixOfTheOriginal` [Prop]
- C03: `AuditTextTest#neverBreaksASurrogatePair` [Prop]
- C04: `AuditTextTest#shortValuesAreUnchanged` [Prop]
- C05: `AuditTextTest#longEmailKeepsTheFirst254` [Unit]
- C06: `AuditTextTest#longRequestPathKeepsTheFirst512` [Unit]
- C07: `AuditTextTest#userAgentCutBeforeASurrogatePair`（上限 512） [Unit]
- C08: `AuditTextTest#userAgentCutBeforeASurrogatePair`（上限 511） [Unit]
- C09: `AuditTextTest#nullBlankAndControlCharacters`（null の3件） [Unit]
- C10: `AuditTextTest#nullBlankAndControlCharacters`（空文字） [Unit]
- C11: `AuditTextTest#nullBlankAndControlCharacters`（制御文字） [Unit]
- C12: `AuditTextTest#limitMustBePositive` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08（Unit）と C03（Prop）は「サロゲートペアを壊さない」で同じ OU。C08 は上限の位置にかかる具体例。性質ベースのテストは決まりで必要なため、まとめる候補にとどめる。 段4でも残した（まとめない）: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表をまたぐ）: C05・C06 は AuditEventFactory（認証・アクセス拒否）の C12（長い値を切り詰める）と同じ上限の値を見る。写し取りが切り詰めを呼ぶことの確かめとして価値がある。`AuditEventFactoryTest` の User-Agent の切り詰め（パスワード変更・招待・利用者の管理の3件）も同じ考え方で、まとめる候補（下の各表に書いた）。 段4でも残した（まとめない）: C05・C06 は AuditText の部品を、AuditEventFactory の C12 は写し取りを入口にする別の層の確かめで、どちらも他方に含まれない。User-Agent の切り詰めの3件は、段4で1つの表にまとめた（パスワード変更・招待・登録の表の C04・C13 と、利用者の管理の表の C14 を参照）。

### AuditEvent（監査イベントの形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 認証・アクセス拒否の形（コンストラクタ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ ロール・グループを対象に持つ形（`withRoleGroupTarget`） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ すべての項目に値（任意の項目の一部は null） | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.2 | └ 任意の項目（メール・理由・User-Agent・道・追跡 ID）が null |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 必須の発生時刻が null |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 必須の種類が null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 必須の結果が null |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 必須の接続元が null |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ メールアドレスを持つ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ detail が UTF-16 で 16384 ちょうど（サロゲートペアだけ） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.9 | └ detail が 16385（1つ超え） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.10 | └ detail がサロゲートペアで 16386（ペア1つ分超え） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.11 | └ detail・ロール・グループ・対象の利用者が null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[型の性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 種類と失敗の理由の列挙の名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 実体のメソッドと項目 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[値の取り出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 与えた値をそのまま返し、ID は null | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 任意の項目は null のまま |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 実行者・対象の利用者・ロール・グループ・detail を持ち、ほかの任意の列は空 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ NullPointerException |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[detail の長さ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 受け付けてそのまま持つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ IllegalArgumentException（長さを示し、値は出さない。切り詰めない） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3 | **[文字列化]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ メールアドレスを伏せ、ハッシュ・Bearer を含まない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ ロール・グループの対象と detail の長さだけを出し、detail の中身は出さない（null は null） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-4 | **[型の性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 列挙の名前は 32 文字以下（列の幅に収まる） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ set で始まるメソッドを持たず、パスワード・トークン・ハッシュの項目を持たない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `AuditEventTest#everyFieldIsAvailable` [Unit]
- C02: `AuditEventTest#optionalFieldsMayBeEmpty` [Unit]
- C03〜C06: `AuditEventTest#requiredFieldsAreRejected`（発生時刻・種類・結果・接続元の4件） [Unit]
- C07: `AuditEventTest#stringFormMasksTheEmail` [Unit]
- C08: `AuditEventTest#namesFitIntoTheColumns` [Unit]
- C09: `AuditEventTest#noSecretFieldsAndNoSetters` [Unit]
- C10: `AuditEventGroupTargetTest#factoryFillsTheTargets` [Unit]
- C11: `AuditEventGroupTargetTest#detailLimitCountsUtf16Units`（ちょうど） [Unit]
- C12: `AuditEventGroupTargetTest#detailLimitCountsUtf16Units`（1つ超え） [Unit]
- C13: `AuditEventGroupTargetTest#overLimitIsNotTruncated` [Unit]
- C14: `AuditEventGroupTargetTest#emptyDetailAndTargets` [Unit]
- C15: `AuditEventGroupTargetTest#stringFormShowsOnlyTheDetailLength` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12 と C13 は同じ OU（超えたら拒否・切り詰めない）。C13 はサロゲートペアの途中で切って縮めないことを見るため、境界の別の面。C12 の「切り詰めない」の部分は C13 と重なり、まとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表をまたぐ）: detail の上限は、`AuditRoleDetailJsonTest`（AuditRoleDetailJson の表）の長さの確かめと考え方が重なる。直近のコミット（AuditEvent の detail の長さの確かめの重複を直す）の後の形を写した。
- C08 の列の幅（32）は `AuditSchemaIT`（監査の表の定義）の列の型の確かめと重なる。こちらは列挙の側、IT は表の側を見る。

### AuditEventFactory（認証・アクセス拒否の写し取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ログインの成功 | ◯ |  |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |
| IN | IN-1.2 | └ ログインの失敗 |  | ◯ |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ ログアウト |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 管理の API へのアクセスの拒否 |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 失敗の理由がすべての列挙の値 |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 失敗の理由が利用停止 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 失敗の理由が利用者なし（日本語を含む未登録のメールアドレス） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 要求の道に問い合わせの部分（秘密を含む）がある |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ メールアドレス・User-Agent・道が上限を超える |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 出来事が利用者 ID を持つ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[種類と結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ LOGIN_SUCCEEDED・SUCCESS | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ LOGIN_FAILED・FAILURE |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ LOGGED_OUT・SUCCESS |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ ACCESS_DENIED・FAILURE |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[写す値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 失敗の理由を同じ名前で写す |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 入れたメールアドレスを写し、実行者・対象の利用者は空 |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 発生時刻・接続元・User-Agent・追跡 ID を写し、理由は空、利用者 ID は持たない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 要求の道は問い合わせを除いて写す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.5 | └ ログインでは要求の道は空 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.6 | └ 長い値を上限で切り詰め、メールアドレスは伏せ字の文字列ではなく値そのものから取る |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.7 | └ 対象の利用者と招待は空 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `AuditEventFactoryTest#authenticationTypesAndResults`（引数の3件） [Unit]
- C04: `AuditEventFactoryTest#accessDenialTypeAndResult` [Unit]
- C05: `AuditEventFactoryTest#everyLoginFailureReasonIsCopied`（`LoginFailureReason` のすべての値） [Unit] — 値ごとに同じ IN・OU の行のため1列にした
- C06: `AuditEventFactoryTest#suspendedLogin` [Unit]
- C07: `AuditEventFactoryTest#everyAccessDeniedReasonIsCopied`（`AccessDeniedReason` のすべての値） [Unit] — 同上
- C08: `AuditEventFactoryTest#occurredAtAndNoUserId` [Unit]
- C09: `AuditEventFactoryTest#unknownEmailIsRecordedAsEntered` [Unit]
- C10: `AuditEventFactoryTest#requestPathOnlyForAccessDenial`（拒否） [Unit]
- C11: `AuditEventFactoryTest#requestPathOnlyForAccessDenial`（ログイン） [Unit]
- C12: `AuditEventFactoryTest#longValuesAreTruncatedAndEmailIsTakenFromTheAccessor` [Unit]
- C13: `AuditEventFactoryTest#existingEventsHaveNoTarget`（ログイン） [Unit]
- C14: `AuditEventFactoryTest#existingEventsHaveNoTarget`（拒否） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06（利用停止）は C05（すべての理由）の1つの値と C02（LOGIN_FAILED・FAILURE）を組み合わせたもの。C06 はメールアドレスを写し利用者 ID を写さないことも確かめるため価値の差がある。C09 と C06 は OU-2.2 で重なる → C09 は C06 にまとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C11 と C13 はどちらも「ログインの成功では対象の列（道・利用者・招待）が空」。まとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（Unit と IT）: C01〜C03 は `AuditAuthenticationEventsIT`（認証の出来事の記録の表）で実際の行として確かめる。IT は Spring の出来事の配線と DB の行を見るため価値がある。

### AuditEventFactory（パスワード変更・招待・登録の写し取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ パスワード変更の成功 | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ パスワード変更の失敗（現在のパスワードの食い違い） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 招待の発行・再送・取り消し |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ 登録の完了 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 登録の失敗（期限切れ・使用済み・取り消し済み・登録済みのメールアドレス） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.6 | └ 登録の失敗（トークンの招待なし） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ 種類だけから結果を決める（`resultOf`） |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ User-Agent が上限を超える |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ User-Agent・追跡 ID が null |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 種類が PASSWORD_CHANGED |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 種類が招待と登録の5つ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[種類と結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ PASSWORD_CHANGED・SUCCESS、理由は空 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ PASSWORD_CHANGED・FAILURE・CURRENT_PASSWORD_MISMATCH |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 招待の3つの種類・SUCCESS、理由は空 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ REGISTRATION_COMPLETED・SUCCESS |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ REGISTRATION_FAILED・FAILURE と同じ名前の理由 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.6 | └ IllegalArgumentException（結果は出来事から取る） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 招待・登録の完了は SUCCESS、登録の失敗は FAILURE |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[実行者と対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 実行者と対象の利用者がどちらも本人 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 実行者は管理者、対象は招待、対象の利用者は空 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 実行者は空、対象は招待と作った利用者 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 実行者・対象の利用者は空、対象は見つけた招待 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.5 | └ 対象の招待も空 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[ほかの列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 発生時刻・接続元・User-Agent・追跡 ID を写し、メール・道・招待・DSL・拒否の区分の列は空 | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ User-Agent は null のまま |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ User-Agent を上限（512 コードポイント）以下に切り詰める |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditEventFactoryTest#passwordChangeSuccess` [Unit]
- C02: `AuditEventFactoryTest#passwordChangeFailure` [Unit]
- C03: `AuditEventFactoryTest#passwordChangedResultComesFromTheEvent` [Unit]
- C04: `AuditEventFactoryTest#userAgentIsTruncated`（password change） [Unit]
- C05: `AuditEventFactoryTest#invitationAdminEvents` [Unit] — 3つの出来事を同じ OU でループして確かめるため1列にした
- C06: `AuditEventFactoryTest#registrationCompleted` [Unit]
- C07〜C10: `AuditEventFactoryTest#registrationFailed`（引数の4件） [Unit]
- C11: `AuditEventFactoryTest#registrationFailedNotFound` [Unit]
- C12: `AuditEventFactoryTest#invitationTypeResults` [Unit]
- C13: `AuditEventFactoryTest#userAgentIsTruncated`（invitation） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C13（と、利用者の管理の表の C14）は「User-Agent を切り詰める」を出来事の種類ごとに確かめる。写し取りの中で同じ切り詰めの関数を通るなら同じ組で、AuditText の表の C07 と重なる → 1件にまとめる候補。`[要確認: 出来事の種類ごとに別の写し取りの経路か]` まとめた: 段4で、C04・C13・利用者の管理の表の C14 を、出来事の作り方だけを引数の組にした1つの表（`AuditEventFactoryTest#userAgentIsTruncated`、3つの行）にした（流れるケースの数は変わらない）。確かめは3行とも「User-Agent のコードポイントの数が上限（512）以下」で、招待の行（もとは文字の数で確かめていた）は ASCII の 512 文字のため同じ結果になる。AuditText の表の C07 とは入口（写し取りと切り詰めの部品）が違うため残した。
- 重複候補（Unit と IT）: C01・C02 は `PasswordChangedAuditIT`（パスワード変更の監査の表）で実際の行として確かめる。IT は API からの配線と DB の行を見るため価値がある。

### AuditEventFactory（利用者の管理・起動時の写し取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 利用者の管理の成功（管理者の付与・外し・停止・再開・ロックの解除） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 利用者の管理の拒否（利用者なし・自分自身・対象が停止中・変化なし・最後の管理者・管理者でない） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 利用者の管理の拒否（無い利用者 ID のロックの解除） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 初期管理者の作成 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 初期管理者の救済（2つの条件） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 初期管理者の救済（3つの条件すべて） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 種類だけから結果を決める（`resultOf`） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ User-Agent が上限を超える |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 種類が利用者の管理の5つ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 種類が起動時の2つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[種類と結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 操作ごとの種類・SUCCESS、理由は空 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 操作の種類（USER_ADMIN_REVOKED）・FAILURE と写した理由 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ LOGIN_FAILURES_RESET・USER_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException（結果は出来事から取る） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ INITIAL_ADMIN_CREATED・SUCCESS |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ INITIAL_ADMIN_RESCUED・SUCCESS |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 起動時の種類は SUCCESS |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[実行者と対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 実行者と対象の利用者を写し、招待・メール・道・DSL の列は空 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ メールアドレスは空 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 対象は求めた利用者 ID（存在しなくても） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 実行者は空、対象の利用者だけを持ち、接続元は「system」 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3 | **[ほかの列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 発生時刻・接続元・User-Agent・追跡 ID を写す | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ User-Agent を上限以下に切り詰める |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 拒否の区分を含むほかの任意の列はすべて空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ 拒否の区分の列に条件を決めた順に「+」でつないで入れ、ほかの任意の列は空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3.5 | └ 3つの条件でも 32 文字以下 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.6 | └ 「system」は接続元の列の幅（45）以下 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `AuditEventFactoryTest#userAdminSuccess`（引数の5件） [Unit]
- C06〜C11: `AuditEventFactoryTest#userAdminFailure`（引数の6件） [Unit]
- C12: `AuditEventFactoryTest#userAdminMissingTarget` [Unit]
- C13: `AuditEventFactoryTest#userAdminResultComesFromTheEvent`（列挙の5つの値） [Unit] — 値ごとに同じ IN・OU の行のため1列にした
- C14: `AuditEventFactoryTest#userAgentIsTruncated`（user admin） [Unit]
- C15: `AuditEventFactoryTest#initialAdminCreated` [Unit]
- C16: `AuditEventFactoryTest#initialAdminRescued` [Unit]
- C17: `AuditEventFactoryTest#initialAdminRescuedAllConditions` [Unit]
- C18: `AuditEventFactoryTest#startupTypeResults` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12 は C06（USER_NOT_FOUND の写し）と理由が同じで、操作の種類と「無い ID も対象に残す」ことが加わる。C06 は C12 にまとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C14 は上の表の C04・C13 と同じ（User-Agent の切り詰め）。まとめる候補。まとめた: 段4で、上の表の C04・C13 とあわせて1つの表（`AuditEventFactoryTest#userAgentIsTruncated`）の行にした（上の表の変換メモを参照）。
- 重複候補（Unit と IT）: C01〜C11 は `UserAdminAuditIT`（利用者の管理の監査の表）で実際の行として確かめる。IT は API からの配線と DB の行を見るため価値がある。
- 管理の操作を監査に残す決まり（Mandated）の裏付けのため、C01〜C12 は消す候補にしない。

### AuditEventFactory（ロールの操作の写し取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 操作から種類を引く（8つの操作と null） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 拒否の理由を写す（すべての値と null） |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ROLE_ の種類の数 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 種類だけから結果を決める（ロールの8つの種類） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 出来事を写す（`from`） |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 名前の変更の成功（名前の前後の detail） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 削除の拒否（無いロール ID・detail なし） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ グループへの割り当ての成功 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 利用者からの外しの拒否（変化なし・無い利用者 ID） |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 作業ロールの切り替えの成功 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 作業ロールの切り替えの拒否（割り当てのないロール） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ 一括の反映の成功 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ 一括の反映の拒否（古い） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[対応づけ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 操作ごとに決まった種類、null は null | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 拒否ごとに決まった理由（宣言の順）、null は null |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ ROLE_ の種類は7つ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ IllegalArgumentException（結果は出来事から取る） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[結果と理由]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ SUCCESS・理由なし |  |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-2.2 | └ FAILURE と写した理由 |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ |
| OU | OU-3 | **[実行者と対象]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 実行者と対象のロールを持ち、利用者・グループ・メールは空、接続元・追跡 ID を写す |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 求めた ID（無くても）を対象に残す |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |
| OU | OU-3.3 | └ 対象のロールとグループを持ち、利用者は空 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ 実行者と対象の利用者がどちらも本人 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.5 | └ 実行者だけを持ち、対象の列はすべて空 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[detail]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 操作ごとに決めたキーの JSON |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-4.2 | └ detail なし |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-4.3 | └ グループの名前は null のまま JSON に入る |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.4 | └ 指紋と反映したロールの一覧を持つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `AuditRoleEventFactoryTest#typesAndReasons`（種類） [Unit]
- C02: `AuditRoleEventFactoryTest#typesAndReasons`（理由） [Unit]
- C03: `AuditRoleEventFactoryTest#sevenRoleEventTypes` [Unit] — 段3で名前の長さの確かめを外し、種類の数だけを残した
- C04: `AuditRoleEventFactoryTest#rename` [Unit]
- C05: `AuditRoleEventFactoryTest#missingRole` [Unit]
- C06: `AuditRoleEventFactoryTest#resultComesFromTheEvent` [Unit] — 8つの種類をループで確かめるため1列にした
- C07: `AuditRoleEventFactoryTest#groupAssignment` [Unit]
- C08: `AuditRoleEventFactoryTest#userUnassignmentRejected` [Unit]
- C09: `AuditRoleEventFactoryTest#workRoleSwitch`（成功） [Unit]
- C10: `AuditRoleEventFactoryTest#workRoleSwitch`（拒否） [Unit]
- C11: `AuditRoleEventFactoryTest#transferApplied`（成功） [Unit]
- C12: `AuditRoleEventFactoryTest#transferApplied`（古い） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C03 の名前の長さの確かめ（ROLE_ の種類・作業ロールの切り替え・3つの理由の名前が 32 文字以下）（残す側は `AuditEventTest#namesFitIntoTheColumns`（AuditEvent の C08））。C08 はすべての種類と理由の名前を同じ物差し（32 文字以下）で見る。ROLE_ の種類が7つという数は C08 に無いため残し、テストの名前を `namesFitTheColumns` から `sevenRoleEventTypes` に変えた（C08 にまとめるかは段4で扱う）。
- 重複候補（表をまたぐ）: OU-4.1 の JSON の形は AuditDetailJson（ロールの detail）の表の C02・C11・C14 と重なる。こちらは写し取りが detail を作ることの確かめで、形の細部は AuditDetailJson の側を正とする → まとめる候補（小さい）。 段4でも残した（まとめない）: 入口（写し取りと detail の JSON の部品）が違い、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（Unit と Unit）: C04〜C12 の写し取りの結果は `AuditRoleEventListenerTest`（段4の後は `AuditEventListenerTest.Role`。ロールの出来事の受け手の表）でも保存の前の値として確かめる。受け手の表は受け手の配線を見るため、写しの細部まで重ねて確かめる必要は薄い（その表に書いた）。

### AuditDetailJson（ロールの操作の detail の JSON）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[detail の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 名前 | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 名前の変更 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 使用中（割り当ての数） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 権限の変更の一覧 |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 割り当て |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ 作業ロールの切り替え |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.8 | └ 一括の反映 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 変更の前が未設定、後に一部の値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 全体の長さがちょうど 16384 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 全体の長さが 16385 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 変更が 500 件 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 長い名前（サロゲートペア）の変更が 100 件 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 引用符・マークアップを含む名前 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ グループあり |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ グループなし |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 前のロールなし（値の多くが null） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.10 | └ すべての値あり |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.11 | └ 作ったロール（ID なし）1件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.12 | └ ファイルのハッシュなし・ロール0件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.13 | └ ロール 1000 件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.14 | └ 長い名前（サロゲートペア）のロール 100 件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[JSON]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 決めたキーだけを持つ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ null を返す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 未設定は null、対象・前・後の決まった並びの JSON 文字列 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 無い値は null として入る |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |
| OU | OU-1.5 | └ 読み戻すと同じ名前（JSON の文字として逃がす） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ ファイルのハッシュ・指紋・ロールごとの件数を決まった並びで持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[上限と要約]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ すべての変更を持ち、長さちょうど |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 要約（件数と先頭の一部）に切り替わり、上限以下 |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2.3 | └ 先頭の変更は 20 件（上限に収まらないときはそれより少ない） |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 先頭のロールは 50 件（上限に収まらないときはそれより少ない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `AuditRoleDetailJsonTest#simpleShapes`（名前・名前の変更・使用中・null の4件） [Unit]
- C05: `AuditRoleDetailJsonTest#permissionChanges` [Unit]
- C06: `AuditRoleDetailJsonTest#boundary`（ちょうど） [Unit]
- C07: `AuditRoleDetailJsonTest#boundary`（＋1） [Unit]
- C08: `AuditRoleDetailJsonTest#summaryFitsTheLimit`（500 件） [Unit]
- C09: `AuditRoleDetailJsonTest#summaryFitsTheLimit`（長い名前） [Unit]
- C10: `AuditRoleDetailJsonTest#escaping` [Unit]
- C11・C12: `AuditRoleDetailJsonTest#shapesOfB5`（割り当て: グループあり・なし） [Unit]
- C13・C14: `AuditRoleDetailJsonTest#shapesOfB5`（作業ロールの切り替え: null の多い形・値のある形） [Unit]
- C15: `AuditRoleDetailJsonTest#transfer`（作ったロール） [Unit]
- C16: `AuditRoleDetailJsonTest#transfer`（ハッシュなし・0件） [Unit]
- C17: `AuditRoleDetailJsonTest#transferSummary`（1000 件） [Unit]
- C18: `AuditRoleDetailJsonTest#transferSummary`（長い名前） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C03・C10 と、グループの表の C04〜C06・C08（`AuditGroupEventFactoryTest#detailKeys`・`#escaping`）は、名前・名前の変更・使用中・逃がしの同じ形を、ロール用（`ofRole`）とグループ用（`of`）で確かめる。入口が別のため重複ではないが、逃がしの確かめ（C10 とグループの C08）は同じ JSON の書き手を通るなら1件にまとめる候補。`[要確認: ofRole と of が同じ JSON の書き手か]` 段4でも残した（まとめない）: 入口（`ofRole` と `of`）が違い、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C12（割り当てのグループなし）と AuditEventFactory（ロール）の C08 は同じ JSON の文字列を確かめる。まとめる候補（小さい）。 段4でも残した（まとめない）: 表（入口）が違う。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### AuditEventFactory・AuditDetailJson（グループの操作の写し取りと detail）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 操作から種類を引く（5つの操作と null） | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 拒否の理由を写す（5つと null） |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 出来事を写す（`from`） |  |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.4 | └ detail の JSON を作る（`AuditDetailJson.of`） |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ メンバーの追加の成功 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ detail が名前 |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ detail が名前の変更 |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ detail が使用中（メンバーとロールの数） |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ detail が null |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 引用符・マークアップを含む名前 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 削除の拒否（無いグループ ID・detail なし） |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ メンバーの追加の拒否（無い利用者 ID・detail なし） |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 作成の拒否（名前の重複・detail は名前） |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[対応づけ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 操作ごとに決まった種類、null は null | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 拒否ごとに決まった理由、null は null |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[写した値]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ GROUP_MEMBER_ADDED・SUCCESS・理由なし、実行者・グループ・利用者を持ち、ロール・メール・招待は空、接続元・追跡 ID を写す |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ FAILURE と写した理由、求めた ID（無くても）を対象に残し、detail なし |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.3 | └ 対象のグループは空、detail は名前の JSON |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[detail の JSON]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 決めたキーだけを持つ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ null を返す |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ JSON の文字として逃がし、読み戻すと同じ名前 |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `AuditGroupEventFactoryTest#typesAndReasons`（種類） [Unit]
- C02: `AuditGroupEventFactoryTest#typesAndReasons`（理由） [Unit]
- C03: `AuditGroupEventFactoryTest#memberAddition` [Unit]
- C04〜C07: `AuditGroupEventFactoryTest#detailKeys`（名前・名前の変更・使用中・null の4件） [Unit]
- C08: `AuditGroupEventFactoryTest#escaping` [Unit]
- C09: `AuditGroupEventFactoryTest#missingTargets`（グループなし） [Unit]
- C10: `AuditGroupEventFactoryTest#missingTargets`（利用者なし） [Unit]
- C11: `AuditGroupEventFactoryTest#missingTargets`（名前の重複） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 と C10 は同じ OU（求めた ID を残し detail なし）で、対象の列だけが違う。どちらも残す価値がある（重複ではない）。
- 重複候補（表をまたぐ）: AuditDetailJson（ロールの detail）の変換メモに書いた（逃がしと簡単な形）。`AuditEventGroupTargetTest`（AuditEvent の C10）も同じグループの対象の列を見るが、こちらは実体の作り方、AuditEvent の側は実体の口の確かめ。

### AuditEventFactory（DSL の操作の写し取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |
| IN | IN-1.1 | └ 取り込みの拒否以外のすべての種類（拒否の区分なし・長い User-Agent） | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 取り込みの拒否（拒否の区分あり・長い User-Agent） |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 大きすぎる取り込みの拒否（ハッシュ・取り込みの元なし） |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 反映に拒否の区分を与える |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 取り込みの拒否に拒否の区分を与えない |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |
| OU | OU-1.1 | └ 同じ名前の種類・SUCCESS | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 同じ名前の種類・FAILURE |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 実行者・DSL のハッシュ・取り込みの元・発生時刻・接続元・追跡 ID を写し、メール・道は空 | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ User-Agent を 512 に切り詰める | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ 拒否の区分は拒否だけが持つ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.6 | └ ハッシュと取り込みの元は空 |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 文字列化に実行者と拒否の区分が出る | ◯ | ◯ |  |  |  |
| OU | OU-1.8 | └ IllegalArgumentException（出来事を作るときに拒否） |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditDslEventFactoryTest#everyTypeIsMapped`（`DslOperationType` の拒否以外の値） [Unit] — 値ごとに同じ IN・OU の行のため1列にした
- C02: `AuditDslEventFactoryTest#everyTypeIsMapped`（`DSL_SUBMISSION_REJECTED`） [Unit]
- C03: `AuditDslEventFactoryTest#oversizedSubmissionAndRejectionKindRule`（大きすぎる取り込み） [Unit]
- C04: `AuditDslEventFactoryTest#oversizedSubmissionAndRejectionKindRule`（反映に区分） [Unit]
- C05: `AuditDslEventFactoryTest#oversizedSubmissionAndRejectionKindRule`（拒否に区分なし） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C04・C05 は監査ではなく DSL の出来事（`DslOperationEvent`）の作り方の決まりを確かめる（対象は dslmanage の側の型）。
- 重複候補（Unit と Unit）: C01・C02 は `AuditDslEventListenerTest`（段4の後は `AuditEventListenerTest.Dsl`。DSL の出来事の受け手の表）と考え方が重なる。そちらの変換メモに書いた。

### AuditEventFactory（業務データの操作の写し取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 更新 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 削除 |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ 更新の失敗（対象DB の時間切れ） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 更新の失敗（時間切れ以外の8つの理由） |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 結果の3つの値から結果を引く |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 主キーの無い作成・作業ロールなし |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 実体に上限を超える detail を直接与える |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[種類と結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 操作ごとの種類 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ SUCCESS・理由なし |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 同じ名前の理由・UNKNOWN |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 同じ名前の理由・FAILURE |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ SUCCESS・FAILURE・UNKNOWN に1対1で写す |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[写した値]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 実行者・対象のスキーマと表・作業ロール・鍵の detail・接続元・道・追跡 ID を写し、メール・利用者・ロール・DSL は空 |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ detail は空、作業ロールは空 |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.3 | └ IllegalArgumentException |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.4 | └ 文字列化に対象のスキーマ・表・作業ロールが出て、鍵の値は出ない |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `AuditBusinessDataEventFactoryTest#eventTypes`（作成・更新・削除） [Unit]
- C04: `AuditBusinessDataEventFactoryTest#success` [Unit]
- C05: `AuditBusinessDataEventFactoryTest#reasonsAndUnknown`（時間切れ） [Unit]
- C06: `AuditBusinessDataEventFactoryTest#reasonsAndUnknown`（ほかの8つの理由） [Unit] — 値ごとに同じ IN・OU の行のため1列にした
- C07: `AuditBusinessDataEventFactoryTest#reasonsAndUnknown`（結果の写し） [Unit]
- C08: `AuditBusinessDataEventFactoryTest#noKeyAndNoWorkRole` [Unit]
- C09: `AuditBusinessDataEventFactoryTest#detailLimitAndStringForm`（上限超え） [Unit]
- C10: `AuditBusinessDataEventFactoryTest#detailLimitAndStringForm`（文字列化） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 は AuditEvent の表の C12（detail の上限超えの拒否）と同じ OU で、実体の作り方（`forBusinessData` と `withRoleGroupTarget`）だけが違う。同じ確かめの関数を通るなら1件にまとめる候補（直近のコミットで detail の長さの確かめの重複を直した後の形のため、テストの側も揃える余地がある）。 段4でも残した（まとめない）: 実体の作り方（入口）が違い、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 業務データの行の値をログ・エラー応答に出さない決まりの裏付けのため、C10 の「鍵の値は出ない」は消す候補にしない。
- 重複候補（Unit と Unit）: C01〜C08 は `AuditBusinessDataEventListenerTest`（段4の後は `AuditEventListenerTest.BusinessData`。業務データの出来事の受け手の表）と重なる。そちらの変換メモに書いた。

### 監査の表（`audit_events`）の定義と保存（AuditEvent の永続化・AuditEventRepository）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ JPA の実体を保存して読み直す（EntityManager） |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ リポジトリで追記・読み直す |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ SQL を直接流す・表の定義を読む | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2 | **[行の中身]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ アクセス拒否の行（すべての列に値） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 任意の列が空の行 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ V7 の対象の列（実行者・対象の利用者）を持つ行と、既存の種類の行 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ V10 のロール・グループ・detail（UTF-16 で 16384 のサロゲートペア） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ V13 の業務データの列（長いスキーマ名・結果 UNKNOWN） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 前の版の列だけの INSERT |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 必須の接続元が NULL の INSERT |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ JVM のタイムゾーンが Asia/Tokyo で、時刻を保存 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 切り詰めの上限ちょうどの値（サロゲートペア）と IPv6 の長い接続元 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.10 | └ ログインの成功・失敗・ログアウトの行（発生時刻を前後させる） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.11 | └ 1件を追記（SQL を数える） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.12 | └ 追記した行をもう一度保存（SQL を数える） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[表の定義]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 移行の履歴（V4） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 索引 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[保存と読み直し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ID が振られ、読み直すと与えた値どおり |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 任意の列は空のまま |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 既存の種類の行は対象の列が空 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ ロールの列は空、グループと 16384 の detail を保つ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ UNKNOWN は移行なしで結果の列に入り、スキーマ・表・作業ロール・道を保つ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 足した3列（ロール・グループ・detail）は NULL のまま読める |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ DataIntegrityViolationException |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 保存した時点は時差でずれず、読み直しても同じ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.9 | └ 上限の値（UTF-16 で 508・1024）が列に収まり、読み直しても同じ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.10 | └ 発生時刻の順に読める |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[表の定義]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ V4 の移行が成功している | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ V7 の2列は NULL 可の BIGINT |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ V10 の3列は NULL 可・既定値なし、detail は 16384 の文字、ほかは BIGINT |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ V13 の3列は NULL 可・既定値なし、スキーマと表は 255 の文字、作業ロールは BIGINT |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 索引は発生時刻の1つだけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[SQL]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 1つのスレッドで `insert audit_events` の1文だけ（ほかの表を読まない） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.2 | └ 更新の SQL は出ない（追記だけ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditSchemaIT#migrationApplied` [IT]
- C02: `AuditSchemaIT#savedAndReadBack` [IT]
- C03: `AuditSchemaIT#optionalColumnsMayStayEmpty` [IT]
- C04: `AuditSchemaIT#targetColumns` [IT]
- C05: `AuditSchemaIT#roleGroupColumns` [IT]
- C06: `AuditSchemaIT#businessDataColumns` [IT]
- C07: `AuditSchemaIT#previousVersionInsertLeavesNewColumnsEmpty` [IT]
- C08: `AuditSchemaIT#requiredColumnsAreRejected` [IT]
- C09: `AuditSchemaIT#occurredAtIsAnInstant` [IT]
- C10: `AuditSchemaIT#oneIndexOnOccurredAt` [IT]
- C11: `AuditSchemaIT#truncatedValuesFitIntoTheColumns` [IT]
- C12: `AuditEventRepositoryIT#appendedEventIsReadBack` [IT]
- C13: `AuditEventRepositoryIT#eventsAreReadInTimeOrder` [IT]
- C14: `AuditEventRepositoryIT#appendIssuesOneInsertOnly` [IT]
- C15: `AuditEventRepositoryIT#savedRowIsNeverUpdated` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02（`AuditSchemaIT#savedAndReadBack`）と C12（`AuditEventRepositoryIT#appendedEventIsReadBack`）は同じ層（H2 の IT）で「保存して ID が振られ、読み直すと同じ」。C02 はすべての列を見るため C12 を含む → C12 は消す候補（リポジトリの口の確かめは C13〜C15 に残る）。
- 残した: C12。入口が違う（C02 は EntityManager で保存して読み直し、C12 はリポジトリの `save` と `findById`）。リポジトリが宣言する `findById` を通るテストは C12 だけで、C13〜C15 は `save` と `findAllByOrderByOccurredAtAsc` しか通らない。
- 重複候補: C07 は監査の移行の互換の表の C03（`AuditMigrationCompatibilityIT#previousVersionAppendsAfterTheMigration`）と同じ「前の版の列だけの INSERT → 足した列は NULL」。C07 は Spring を起動した内部DB、互換の表は Flyway だけで V13 の列も見る → C07 の確かめは互換の表にまとめる候補。 段4でも残した（まとめない）: 文脈が違い（Spring を起動した内部DB と、Flyway だけを動かす組み込みの H2）、1つのクラスにしても起動は減らない。C07 の確かめを互換の表に寄せて消す形は片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表をまたぐ）: C05 の 16384 の detail は AuditEvent の表の C11（実体が受け付ける）と同じ値で、こちらは列の幅を見る。重複ではない。
- C09 は JVM のタイムゾーンが Asia/Tokyo であることを前提にする（テストの JVM の設定）。

### 監査の移行の前の版との互換（Flyway の V1〜V9 と今の版）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[内部DB の状態]** |  |  |  |  |
| IN | IN-1.1 | └ 今の版の移行をすべて当てた後、前の版（V1〜V9 だけ）の Flyway で検証・移行 | ◯ |  |  |  |
| IN | IN-1.2 | └ 前の版で移行して監査の行を書き、その後に今の版で移行 |  | ◯ |  |  |
| IN | IN-1.3 | └ 今の版で移行した後、前の版の列だけで追記 |  |  | ◯ |  |
| IN | IN-1.4 | └ 今の版で移行して、グループの表の定義を読む |  |  |  | ◯ |
| OU | OU-1 | **[Flyway]** |  |  |  |  |
| OU | OU-1.1 | └ 検証が通り、移行は0件で成功し、最後の版は今の版のまま | ◯ |  |  |  |
| OU | OU-1.2 | └ 今の版は前の版の後の移行をすべて当てる |  | ◯ |  |  |
| OU | OU-2 | **[行]** |  |  |  |  |
| OU | OU-2.1 | └ 前の版が書いた行が読め、後から足した列（ロール・グループ・detail・業務データの3列）は空 |  | ◯ |  |  |
| OU | OU-2.2 | └ 1行を追記でき、後から足した列は空 |  |  | ◯ |  |
| OU | OU-3 | **[グループの表]** |  |  |  |  |
| OU | OU-3.1 | └ 名前のついた制約・利用者の索引・名前とキーの長さ（128・256）、行は0件 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditMigrationCompatibilityIT#previousFlywayIgnoresTheFutureMigration` [IT]
- C02: `AuditMigrationCompatibilityIT#existingRowsSurviveTheMigration` [IT]
- C03: `AuditMigrationCompatibilityIT#previousVersionAppendsAfterTheMigration` [IT]
- C04: `AuditMigrationCompatibilityIT#groupTablesAreCreated` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と監査の表の C07（上の表に書いた）。
- 広げてから縮める二段の決まり（Deployment）の、前の版が読める・書けることの結合テストの裏付けのため、C01〜C03 は消す候補にしない。
- C04 は監査ではなくグループの表の定義を確かめる（V10 で同時に足した表のため、この置き場にある）。グループの機能の PCL と重なるかは `[要確認: group の PCL の表の定義の確かめ]`。

### 監査の記録の代表の流れ（内部DB を PostgreSQL にした結合テスト）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |
| IN | IN-1.1 | └ ログインの失敗・成功・ロールの作成と割り当て・グループの作成とメンバーの追加・ログアウト | ◯ |  |
| IN | IN-1.2 | └ 変化のない割り当て（409）と、管理の権限のない利用者の管理の API（403） |  | ◯ |
| OU | OU-1 | **[監査の行の数]** |  |  |
| OU | OU-1.1 | └ 操作ごとにその種類と結果の行が1件ずつ増える（ログインの失敗は FAILURE） | ◯ |  |
| OU | OU-1.2 | └ 変化のない割り当ては SUCCESS の行を増やさない |  | ◯ |
| OU | OU-1.3 | └ アクセスの拒否の行が1件増える |  | ◯ |
| OU | OU-2 | **[応答]** |  |  |
| OU | OU-2.1 | └ 409・ROLE_NO_CHANGE、403・ACCESS_DENIED |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PgAuditFlowIT#successfulOperationsAreAudited` [Pg-IT] — 一連の流れのため1列にした
- C02: `PgAuditFlowIT#rejectedOperationsAreAudited` [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 のログインの失敗・成功・ログアウトは認証の出来事の監査の表（`AuditAuthenticationEventsIT`）、C02 のアクセスの拒否は `AuditAccessDeniedIT` と同じ組。H2 の IT と同じ組だが、Pg-IT は内部DB を PostgreSQL にした決まりで必要なため整理の対象にしない（まとめる候補にもしない）。 段4でも残した（まとめない）: Pg-IT は内部DB の種類が違い、1つの文脈にできないため。
- クラスの説明にある期待の元（`RoleAuditIT`・`UserAdminAuditIT`・`AuthEventsIT`）のうち、`RoleAuditIT`・`AuthEventsIT` はこのパッケージの外にある。

---

## service（単体テスト）

### AuditEventRecorder（追記の部品）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[確かめ]** |  |  |  |
| IN | IN-1.1 | └ `record` の宣言（トランザクションの伝わり方） | ◯ |  |  |
| IN | IN-1.2 | └ 保存が成功する |  | ◯ |  |
| IN | IN-1.3 | └ 保存が例外を投げる |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ 新しいトランザクション（REQUIRES_NEW）で動く | ◯ |  |  |
| OU | OU-1.2 | └ リポジトリの保存を1回だけ呼ぶ |  | ◯ |  |
| OU | OU-1.3 | └ 例外をそのまま投げ直す（受け手が捕まえる） |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditEventRecorderTest#appendRunsInANewTransaction` [Unit]
- C02: `AuditEventRecorderTest#appendCallsTheRepositoryOnce` [Unit]
- C03: `AuditEventRecorderTest#repositoryFailureIsRethrown` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（Unit と IT）: C01 の「新しいトランザクション」の効き目は `AuditWriteFailureIT`・`AuditRollbackIT`（書き込みの失敗と取り消しの表）で実際の動きとして確かめる。宣言の確かめは安く、IT は実際の振る舞いを見るため両方に価値がある。

### AuditEventListener（認証・アクセス拒否の受け取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ログインの失敗 | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| IN | IN-1.2 | └ アクセスの拒否 |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ null（両方の入口） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 写し取りが受け付けない形の認証の出来事（必須の値なし） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 写し取りが受け付けない形のアクセス拒否の出来事 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[追記]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功（速い） | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 例外を投げる |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 例外を投げ、例外の文に SQL と値を含む |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 例外を投げ、例外の文にパスワードとトークンを含む |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 成功（しきい値＋50ms） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 成功（しきい値ちょうど） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[追記]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 1回だけ記録し、種類・結果・理由・メール・道が写る | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 呼び手に例外を出さず、やり直さない（追記は出来事ごとに1回） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 追記の部品を呼ばない |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| OU | OU-2 | **[アプリのログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ERROR を1件ずつ |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| OU | OU-2.2 | └ 記録するはずだったすべての項目（メールアドレスを含む）と例外の型をキーと値で出す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 文は決まった文で、例外の文を使わない（原因は付く） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ パスワード・トークン・ハッシュが出ない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ WARN を1件（遅い書き込みの文と経過のミリ秒） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.6 | └ 何も出ない | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.7 | └ 値が取れなくても、キーを欠かさず出す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.8 | └ 対象の列のキー（実行者・対象の利用者・招待）を出さない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.9 | └ 出来事が持つ値（メール・接続元・道）は出す |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditEventListenerTest#authenticationEventIsAppendedOnce` [Unit]
- C02: `AuditEventListenerTest#accessDeniedEventIsAppendedOnce` [Unit]
- C03: `AuditEventListenerTest#failingAppendIsContainedAndNotRetried` [Unit] — 2つの入口を同じ OU で確かめるため1列にした
- C04: `AuditEventListenerTest#errorLogCarriesEveryField` [Unit]
- C05: `AuditEventListenerTest#errorMessageIsFixed` [Unit]
- C06: `AuditEventListenerTest#logsCarryNoSecret` [Unit]
- C07: `AuditEventListenerTest#slowWriteIsWarnedOnce`（しきい値超え） [Unit]
- C08: `AuditEventListenerTest#slowWriteIsWarnedOnce`（しきい値ちょうど） [Unit]
- C09: `AuditEventListenerTest#successfulAppendIsNotLogged` [Unit]
- C10: `AuditEventListenerTest#nullEventIsContained` [Unit]
- C11: `AuditEventListenerTest#existingEventsCarryNoTargetKeys` [Unit]
- C12: `AuditEventListenerTest#unbuildableEventsLogTheirFields`（認証） [Unit]
- C13: `AuditEventListenerTest#unbuildableEventsLogTheirFields`（アクセス拒否） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C04 は「追記の失敗 → ERROR・呼び手に出さない」で重なる（C04 は項目、C03 はやり直さないことを見る）。C05・C06 も同じ IN（追記の失敗）で OU-2.3・2.4 だけが違う。4列を1つのテストにまとめる候補（同じ層・同じ準備）。 段4でも残した（まとめない）: 同じ入力で別の確認事項を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減るため（データだけが違う同じ形のテストでもない）。
- 重複候補: C09 は C01・C02 の「成功ではログに出さない」（C01 は確かめていない）を足すもの。C01・C02 に吸収できる → まとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（Unit と IT）: C09（成功はアプリのログに出ない）は `AuditNotInAppLogIT`（監査の記録の代用の表）で実際のログとして確かめる。IT は出力の全体を見るため価値がある。C04〜C06 は `AuditWriteFailureIT`・`AuditSecretLeakIT` と重なる（その表に書いた）。

### AuditEventListener（パスワード変更の受け取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |
| IN | IN-1.1 | └ パスワード変更の失敗（現在のパスワードの食い違い） | ◯ |  |  |  |  |
| IN | IN-1.2 | └ パスワード変更の成功 |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ null |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 写し取りが受け付けない形（利用者 ID と接続元だけ） |  |  |  |  | ◯ |
| IN | IN-2 | **[追記]** |  |  |  |  |  |
| IN | IN-2.1 | └ 成功（速い） | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 例外を投げ、例外の文にパスワード |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 成功（しきい値＋1ms） |  |  | ◯ |  |  |
| OU | OU-1 | **[追記]** |  |  |  |  |  |
| OU | OU-1.1 | └ 1回だけ記録し、PASSWORD_CHANGED・FAILURE・理由・実行者と対象が本人 | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 呼び手に例外を出さず、追記は1回 |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 追記の部品を呼ばない |  |  |  | ◯ | ◯ |
| OU | OU-2 | **[アプリのログ]** |  |  |  |  |  |
| OU | OU-2.1 | └ 何も出ない | ◯ |  |  |  |  |
| OU | OU-2.2 | └ ERROR を1件、決まった文、種類・結果・実行者・対象・接続元・追跡 ID、DSL のキーは無い |  | ◯ |  |  |  |
| OU | OU-2.3 | └ password を含むキーが無く、パスワードとメールアドレス（@）が出ない |  | ◯ |  |  |  |
| OU | OU-2.4 | └ WARN を1件（種類を出す） |  |  | ◯ |  |  |
| OU | OU-2.5 | └ ERROR を1件、種類・実行者・対象・招待・例外の型のキーを出す |  |  |  | ◯ |  |
| OU | OU-2.6 | └ ERROR、出来事が持つ値（種類・実行者・対象・接続元）を出し、メールは null |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditEventListenerTest#passwordChangedEventIsAppendedOnce` [Unit]
- C02: `AuditEventListenerTest#passwordChangedFailureLogsTargets` [Unit]
- C03: `AuditEventListenerTest#slowPasswordChangedWriteIsWarned` [Unit]
- C04: `AuditEventListenerTest#nullPasswordChangedEventIsContained` [Unit]
- C05: `AuditEventListenerTest#unbuildableEventsLogTheirFields`（パスワード変更） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 は認証の表の C07 と同じ「遅い書き込み → WARN 1件」で、出来事の種類だけが違う。遅さの判定が受け手の共通の経路なら1件にまとめる候補。`[要確認: 出来事の種類ごとに経路が分かれるか]` 段4でも残した（まとめない）: 本体では、認証とパスワード変更の受け取りは同じ `record` の経路で遅さを判定する（要確認は解けた）。ただし C03 は WARN の監査の種類（PASSWORD_CHANGED）を、認証の表の C07 は WARN の文・経過の値と速い書き込みでログが出ないことを見て、確かめる中身が違い、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。
- 重複候補: C04 は認証の表の C10、グループ・ロールの表の null の列と同じ形（null → ERROR・追記なし）。入口ごとに分かれた受け手のため、入口ごとの確かめは残す価値があるが、パラメーターを使う1つのテストにまとめる候補。 段4でも残した（まとめない）: 入口ごとに出す項目（キー）が違い、認証・アクセス拒否の null は1つのテストで2つの入口を見るため、データだけが違う同じ形のテストではない。表にすると流れるケースの数も変わる（グループとロールの null の扱いは、同じ項目を出すため段4で1つの表にした。DSL・グループ・ロール・業務データの受け取りの表を参照）。

### AuditEventListener（招待・登録・利用者の管理・初期管理者の受け取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 招待の発行・再送・取り消し・登録の完了・登録の失敗の5つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 招待の発行 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 登録の失敗（登録済みのメールアドレス）と登録の完了 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 招待・登録の5つの入口に null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 利用者の管理の拒否（最後の管理者の停止） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 利用者の管理の成功（管理者の付与・User-Agent なし） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 利用者の管理に null |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.8 | └ 写し取りが受け付けない形の利用者の管理（操作の区分なし） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.9 | └ 写し取りが受け付けない形の利用者の管理（日時なし・失敗） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.10 | └ 写し取りが受け付けない形の利用者の管理（日時なし・成功） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.11 | └ 初期管理者の作成と救済 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.12 | └ 初期管理者の2つの入口に null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[追記]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功 | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 例外を投げる |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[追記]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 出来事ごとに1回、種類どおり、対象の招待を持つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 1回だけ記録し、種類・FAILURE・理由・実行者・対象を持ち、メールは空 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 2件を記録し、作成は対象と「system」・拒否の区分なし、救済は SUCCESS・対象・実行者なし・条件を拒否の区分に |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 呼び手に例外を出さない |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-1.5 | └ 追記の部品を呼ばない |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |
| OU | OU-2 | **[アプリのログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ERROR を1件、種類・結果・実行者・対象の利用者（null）・招待、メールは null、DSL のキーは無い、@・token が出ない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ ERROR を出来事ごとに、失敗は理由と見つけた招待（実行者のキーなし）、完了は対象の利用者と招待 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ ERROR を入口ごとに、種類を出し、対象の招待は null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ ERROR、種類・実行者・対象を出し、メールは null |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ ERROR、実行者は null |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.6 | └ ERROR、決まった文、出来事が持つ値（実行者・対象・理由・接続元・追跡 ID）、メールは null、DSL のキーは無い |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.7 | └ ERROR、種類・結果・理由を監査の列挙の値（文字にしない）で出す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ ERROR、種類と SUCCESS を出し、理由は null |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.9 | └ ERROR を出来事ごとに、決まった文、接続元は「system」、メールは null、実行者のキーなし、種類と対象 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.10 | └ ERROR を入口ごとに、種類・対象（null）・例外の型のキーだけ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditEventListenerTest#invitationEventsAreAppended` [Unit] — 5つの入口を続けて呼び、まとめて確かめるため1列にした
- C02: `AuditEventListenerTest#invitationFailureLogsTargets` [Unit]
- C03: `AuditEventListenerTest#registrationFailureLogsReason` [Unit]
- C04: `AuditEventListenerTest#nullInvitationEventsAreContained` [Unit]
- C05: `AuditEventListenerTest#userAdminEventIsAppendedOnce` [Unit]
- C06: `AuditEventListenerTest#userAdminEventFailureIsContained`（成功の出来事の追記の失敗） [Unit]
- C07: `AuditEventListenerTest#userAdminEventFailureIsContained`（null） [Unit]
- C08: `AuditEventListenerTest#unbuildableUserAdminEventLogsItsFields` [Unit]
- C09: `AuditEventListenerTest#unbuildableFailedUserAdminEventLogsAuditValues` [Unit]
- C10: `AuditEventListenerTest#unbuildableSucceededUserAdminEventLogsAuditValues` [Unit]
- C11: `AuditEventListenerTest#initialAdminEventsAreAppended` [Unit]
- C12: `AuditEventListenerTest#initialAdminFailureIsContained` [Unit]
- C13: `AuditEventListenerTest#nullInitialAdminEventsAreContained` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08・C09・C10 は「写し取りが受け付けない利用者の管理の出来事 → ERROR に出来事の値」で、C09 と C10 は成功・失敗の別だけが違う。C08 は文字列の値、C09・C10 は列挙の値の型を見るため、C08 と C09 は1つにまとめる候補（同じ層・同じ準備の形）。 段4でも残した（まとめない）: 同じ入力で別の確認事項を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減るため（データだけが違う同じ形のテストでもない）。
- 重複候補（表をまたぐ）: C05 の写しは AuditEventFactory（利用者の管理）の C06〜C11 と重なる（受け手が写し取りを呼ぶことの確かめとしては1件で足りる）。C11 の写しは同じ表の C15・C16 と重なる。
- 重複候補（Unit と IT）: C05・C06 は `UserAdminAuditIT`・`UserAdminAuditWriteFailureIT`（利用者の管理の監査の表）と重なる。IT は API からの配線と実際の行・ログを見るため価値がある。

### AuditEventListener（DSL・グループ・ロール・業務データの受け取り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ DSL の操作 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ グループの操作 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ロールの操作 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 業務データの操作 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 受け手の宣言（確定の後・トランザクションなしでも） |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 拒否の出来事（理由と detail あり） |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 成功の出来事（detail あり） | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ 拒否の出来事で、対象と detail の一部が空 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ null |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.6 | └ detail が上限を超える成功の出来事 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ detail が上限を超える拒否の出来事 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 理由の列挙のすべての値と null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[追記]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 成功 | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 例外を投げる |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 例外を投げ、例外の文に鍵の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[宣言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ AFTER_COMMIT・fallbackExecution |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[追記]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 1回だけ記録し、種類・結果・理由・対象・detail が写る | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 呼び手に例外を出さない |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| OU | OU-2.3 | └ 追記の部品を呼ばない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[アプリのログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ERROR を1件 |  | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| OU | OU-3.2 | └ DSL の項目（実行者・取り込みの元・ハッシュ）を出す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 種類・結果・実行者・対象（グループ・利用者またはロール）・detail を出し、使わない対象のキーは無い |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.4 | └ 空の対象と detail のキーは出さない（理由と detail は出す） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 実行者・種類は null、対象と detail のキーは無い |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 出来事が持つ値（種類・結果・実行者・対象・例外の型）と上限を超えた detail を出す |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ 理由を出し、メンバーの対象のキーは無い |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ 原因（例外）を載せず、detail と鍵の値を出さず、鍵の列の数と切り詰めの印・スキーマ・表・作業ロールを出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.9 | └ 原因（例外）を載せない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[対応づけ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 業務データの理由はすべて監査の理由に写り、null は null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `AuditEventListenerTest.Dsl#recorded` [Unit]
- C02: `AuditEventListenerTest.Dsl#writeFailure` [Unit]
- C03: `AuditEventListenerTest.Dsl#buildFailure` [Unit]
- C04: `AuditEventListenerTest#receivesAfterCommit`（onGroupAuditEvent） [Unit]
- C05: `AuditEventListenerTest.Group#appendedOnce` [Unit]
- C06: `AuditEventListenerTest.Group#writeFailureCarriesGroupFields` [Unit]
- C07: `AuditEventListenerTest.Group#emptyGroupFieldsAreLeftOut` [Unit]
- C08: `AuditEventListenerTest.GroupAndRole#missingEventIsLoggedWithEmptyFields`（group） [Unit]
- C09: `AuditEventListenerTest.GroupAndRole#tooLongDetailFallsBackToEventFields`（group member event） [Unit]
- C10: `AuditEventListenerTest.Group#tooLongDetailOfRejectedEventFallsBackToEventFields` [Unit]
- C11: `AuditEventListenerTest#receivesAfterCommit`（onRoleAuditEvent） [Unit]
- C12: `AuditEventListenerTest.Role#appendedOnce` [Unit]
- C13: `AuditEventListenerTest.Role#writeFailureCarriesRoleFields` [Unit]
- C14: `AuditEventListenerTest.GroupAndRole#tooLongDetailFallsBackToEventFields`（role event (B3 hand-over)） [Unit]
- C15: `AuditEventListenerTest.GroupAndRole#missingEventIsLoggedWithEmptyFields`（role） [Unit]
- C16: `AuditEventListenerTest.Role#writeFailureOfASwitchCarriesTheUser` [Unit]
- C17: `AuditEventListenerTest.Role#groupAssignmentAppended` [Unit]
- C18: `AuditEventListenerTest#receivesAfterCommit`（onBusinessDataChanged） [Unit]
- C19: `AuditEventListenerTest.BusinessData#appendedOnce` [Unit]
- C20: `AuditEventListenerTest.BusinessData#mappingIsComplete` [Unit] — 段3で名前の長さの確かめを外し、テストの名前を `mappingIsCompleteAndShort` から変えた
- C21: `AuditEventListenerTest.BusinessData#writeFailureHidesTheKey` [Unit]
- C22: `AuditEventListenerTest.BusinessData#missingEvent` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C20 の後半（すべての種類と理由の名前が 32 文字以下）（残す側は `AuditEventTest#namesFitIntoTheColumns`（AuditEvent の C08））。同じ層で、同じ列挙のすべての値を同じ物差しで見る。前半の理由の写しは残した。あわせて `AuditRoleEventFactoryTest` の名前の長さの確かめも消した（AuditEventFactory（ロール）の表に書いた）。
- まとめた: C04・C11・C18 は受け手の宣言（AFTER_COMMIT・fallbackExecution）を入口ごとに確かめる。同じ層・同じ OU で入口のメソッドだけが違う → パラメーターを使う1つのテストにまとめる候補。DSL・認証などほかの入口の宣言は確かめていない（`[要確認: ほかの入口の宣言の確かめの場所]`）。段4で、3つのクラスの写しを、メソッドの名前と出来事の型の一覧をリフレクションで回す1つの表（`AuditEventListenerTest#receivesAfterCommit`、3つの行）にした。本体では受け手のメソッド（15）のすべてに同じ宣言が付くが、表の行は段4の前と同じ3つの入口に限った（テストは足していない）。
- まとめた: C08 と C15 は null の扱いで、入口だけが違い OU（実行者・種類が null、対象と detail のキーなし）が同じ → まとめる候補。C03・C22 も null の扱いだが、確かめる OU が少ない。段4で、C08 と C15 を受け取りの口を引数の組にした1つの表（`GroupAndRole#missingEventIsLoggedWithEmptyFields`、2つの行）にした。C03・C22 は残した（まとめない）: 出す項目が違い（DSL は1件の ERROR だけ、業務データは原因を載せないことを見る）、同じ表の行にすると確かめる中身が行ごとに違う形になるため。
- まとめた: C09 と C14 は「detail が上限を超え、追記せず出来事の値を ERROR に出す」で、グループとロールの別だけが違う → まとめる候補（入口ごとの経路が違うなら残す。`[要確認]`）。段4で、本体のコードで経路を確かめた（どちらも共通の `record` の経路で、組み立てに失敗したときの項目をグループ用とロール用の写しで作る。違いは出す対象のキーだけ）。受け取りの口・期待の項目・出さないキーを引数の組にした1つの表（`GroupAndRole#tooLongDetailFallsBackToEventFields`、2つの行）にした。確かめの中身は変えていない。
- 重複候補（表をまたぐ）: C05・C12・C17・C19 の写しは、AuditEventFactory のグループ・ロール・業務データの表と重なる。受け手の確かめとしては1件で足りる → 小さいまとめる候補。 段4でも残した（まとめない）: 入口（受け手と写し取り）が違い、どちらも他方に含まれない。片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（Unit と IT）: C05・C06 は `GroupAuditIT`・`GroupAuditWriteFailureIT`（グループの監査の表）と重なる。IT は API と実際の行・ログを見るため価値がある。段4でも残した（まとめない）: 層が違い（Unit と、出来事の配線・トランザクション・実際の行やログを見る IT）、どちらも他方に含まれない。
- 業務データの行の値をログに出さない決まりの裏付けのため、C21 は消す候補にしない。

---

## service（結合テスト）

### 認証の出来事の監査の行（`POST /api/auth/login`・`POST /api/auth/logout` から `audit_events` まで）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 正しいパスワードでログイン | ◯ |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ 登録の無いメールアドレスでログイン |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 誤ったパスワードでログイン |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 誤りが上限に達してロックされた後、正しいパスワードでログイン |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 利用停止中の利用者が正しいパスワードでログイン |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 利用停止中の利用者が誤ったパスワードでログイン |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ ログアウト（有効な Cookie） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ ログアウト（知らない Cookie） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.9 | └ 正しいログインと誤ったログインを続けて送る |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-2 | **[元の操作の確定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 確定の直前に例外を投げて取り消す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ 取り消しをやめて同じログインを送り直す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 401 |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 204 |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[監査の行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 1行増える | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 増えない |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |
| OU | OU-2.3 | └ LOGIN_SUCCEEDED・SUCCESS・発生時刻・メール・接続元・User-Agent・追跡 ID、理由と要求の道は空 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ LOGIN_FAILED・FAILURE・USER_NOT_FOUND と入れたメールアドレス |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 理由 PASSWORD_MISMATCH |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 理由 ACCOUNT_LOCKED |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ LOGIN_FAILED・FAILURE・ACCOUNT_SUSPENDED、メールあり、ほかの項目は成功と同じ形、要求の道は空 |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ 実行者と対象の利用者は空（パスワードの誤りと同じ形） |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ LOGGED_OUT・SUCCESS・メール |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 種類が LOGIN_SUCCEEDED |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.11 | └ どの行も追跡 ID を持つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.12 | └ 2行が LOGIN_SUCCEEDED・LOGIN_FAILED の順に増える |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[SQL]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 要求と同じスレッドで、監査の表への SQL は `insert audit_events` の1文だけ |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `AuditAuthenticationEventsIT#loginSucceededIsRecorded` [IT]
- C02: `AuditAuthenticationEventsIT#unknownEmailIsRecorded` [IT]
- C03: `AuditAuthenticationEventsIT#failureReasonsAreRecorded`（誤ったパスワード） [IT]
- C04: `AuditAuthenticationEventsIT#failureReasonsAreRecorded`（ロック） [IT] — 前の段（4回の誤り）を引き継ぐ流れ
- C05: `AuditAuthenticationEventsIT#suspendedLoginsAreRecorded`（正しいパスワード） [IT]
- C06: `AuditAuthenticationEventsIT#suspendedLoginsAreRecorded`（誤ったパスワード） [IT]
- C07: `AuditAuthenticationEventsIT#suspendedLoginsAreRecorded`（停止していない利用者の誤り） [IT]
- C08: `AuditAuthenticationEventsIT#logoutIsRecorded`（有効な Cookie） [IT]
- C09: `AuditAuthenticationEventsIT#logoutIsRecorded`（知らない Cookie） [IT]
- C10: `AuditAuthenticationEventsIT#auditInsertRunsOnTheRequestThread` [IT]
- C11: `AuditAuthenticationEventsIT#everyRowCarriesATraceId` [IT]
- C12: `AuditRollbackIT#rolledBackLoginRecordsNothing` [IT]
- C13: `AuditRollbackIT#committedLoginRecordsAgain` [IT]
- C14: `AuditRollbackIT#rolledBackFailedLoginRecordsNothing` [IT]
- C15: `AuditNotInAppLogIT#theTableIsTheOnlyStore` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C15（`AuditNotInAppLogIT#theTableIsTheOnlyStore`）は C01・C03 と同じ要求で、行が2件増えて順に並ぶことだけを見る。同じ層で C01・C03 が個別に確かめる → C15 は消す候補（名前の意図の「ログではなく表」は、監査とアプリのログの表の C01・C02 が確かめる）。
- 残した: C15。1つのテストで C15 の IN（正しいログインの後に誤ったログイン）と OU（2行が LOGIN_SUCCEEDED・LOGIN_FAILED の順に増える）を含むものが無い。C03 は誤ったログインの後の最後の行の理由だけを見て、行が1行増えることを確かめない。C01・C03 を合わせて初めて近くなるため、片方がもう片方を含むものだけを消す段3では消さない（まとめる候補として段4で扱う）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C10 は C05・C06 の SQL の確かめ（同じスレッドで insert の1文）に含まれる。C10 は停止していない利用者の成功のログインで見る点だけが違う → まとめる候補（小さい）。リポジトリの表（監査の表の定義と保存の C14）の「insert の1文」とも重なる。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C11（どの行も追跡 ID を持つ）は、監査とアプリのログの表の C04・C05（追跡 ID の値まで確かめる）に含まれる → C11 は消す候補。
- 残した: C11。C11 は表のすべての行（同じ起動の文脈でこのクラスのほかのテストが先に足した、ログアウト・ロック・登録の無いメールアドレスの行を含みうる）を見るが、C04・C05 は自分で足した最後の行だけを見る。C05 は1行目の追跡 ID が空でないことも確かめない（2行目と違うことだけ）。1つのテストで C11 を含むものが無いため残した。
- 重複候補（Unit と IT）: C01〜C06・C08 は AuditEventFactory（認証・アクセス拒否）の写しと重なる。IT は出来事の配線と実際の行を見るため価値がある。認証の失敗の場合の監査は決まり（Mandated）で必要なため、まとめる候補にとどめる。 段4でも残した（まとめない）: 層が違い（Unit と、出来事の配線・トランザクション・実際の行やログを見る IT）、どちらも他方に含まれない。認証の失敗の場合の監査は決まりで要る。
- 重複候補（Pg-IT）: C01・C03・C08 は `PgAuditFlowIT#successfulOperationsAreAudited` と同じ組（整理の対象にしない）。

### アクセス拒否の監査の行（管理の API から `audit_events` まで）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求の資格]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 管理の権限のない利用者の有効なトークン | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ トークンなし |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ トークンなし、要求の道に問い合わせ（秘密の形） |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ JWT の形でないトークン |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 別の鍵で署名したトークン |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 署名なし（alg none）のトークン |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ DB に無い利用者の有効なトークン |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 期限切れのトークン |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 管理者の有効なトークン |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 403 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 401 |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.3 | └ 204 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[監査の行]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 応答が返った時点で1行増える | ◯ | ◯ |  |  |  | ◯ |  | ◯ |  |
| OU | OU-2.2 | └ ACCESS_DENIED・FAILURE・NOT_ADMIN・メール・発生時刻・要求の道・接続元・追跡 ID | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 理由 TOKEN_MISSING、メールは空、要求の道 |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 理由 TOKEN_MALFORMED |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ 理由 TOKEN_INVALID（401 ではメールを記録しない） |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.6 | └ 理由 USER_NOT_FOUND、メールは空 |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.7 | └ 増えない（出来事を出さない） |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-2.8 | └ 要求の道は正規化され、問い合わせを含まない |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `AuditAccessDeniedIT#deniedMemberIsRecorded` [IT]
- C02: `AuditAccessDeniedIT#missingTokenIsRecorded` [IT]
- C03: `AuditAccessDeniedIT#brokenTokensAreRecorded`（JWT の形でない） [IT]
- C04: `AuditAccessDeniedIT#brokenTokensAreRecorded`（別の鍵） [IT]
- C05: `AuditAccessDeniedIT#brokenTokensAreRecorded`（署名なし） [IT]
- C06: `AuditAccessDeniedIT#unknownUserIsRecorded` [IT]
- C07: `AuditAccessDeniedIT#expiredTokenIsNotRecorded` [IT]
- C08: `AuditAccessDeniedIT#requestPathIsNormalizedWithoutItsQuery` [IT]
- C09: `AuditAccessDeniedIT#successfulAdminRequestIsNotRecorded` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C08 はどちらもトークンなし → TOKEN_MISSING・1行。C08 は問い合わせを落とすことを見る差がある → C02 の「要求の道」の確かめは C08 にまとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C04 と C05 は同じ OU（TOKEN_INVALID）。署名の偽造の別の形で、認証の失敗の場合として必要なため、まとめる候補にとどめる。 段4でも残した（まとめない）: 認証の失敗の場合の確かめは決まりで要り、署名の偽造の形ごとに中身を全部残すため。
- 重複候補（Unit と IT）: C08 は `AuditEventFactoryTest#requestPathOnlyForAccessDenial`（Unit）と同じ OU。Unit は写し、IT は実際の要求の道の正規化までを見るため価値がある。C01 の写しも AuditEventFactory の C04 と重なる。
- 重複候補（Pg-IT）: C01 は `PgAuditFlowIT#rejectedOperationsAreAudited` と同じ組（整理の対象にしない）。
- 認証の失敗の場合（拒否・無効なトークン）のテストは決まり（Mandated）で必要なため、C02〜C07 は消す候補にしない。

### 監査の書き込みの失敗と遅れ（元の操作への影響）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[書き込みの状態]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 追記の失敗 | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 接続の失敗 |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 遅い（しきい値を超える） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログインの成功・失敗・ログアウト（失敗の前と後で比べる） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 利用停止中の利用者のログイン（正しい・誤ったパスワード） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 管理の API への 403 と 401（前と後で比べる） |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ ログインの成功1回 |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-2.5 | └ 管理の権限のない利用者の管理の API |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ ログイン・ログアウト・誤ったログイン |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.7 | └ ログインの成功と誤りの2回 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 書き込みが正常なときと同じ応答（状態コードと本文） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 401・AUTHENTICATION_FAILED のまま |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 403 |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 200・204・401 のまま |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2 | **[書き込みの回数]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 1回ずつ試みて失敗し、やり直さない |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2.2 | └ 遅れても行は1行増える |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[アプリのログ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ERROR を1件、決まった文、種類・結果・メールアドレス・例外の型とすべての項目のキー、原因あり |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ ERROR を1件、種類・要求の道・例外の型 |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ WARN を1件、遅い書き込みの文と経過のミリ秒 |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.4 | └ 書き込みごとに WARN を1件ずつ |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `AuditWriteFailureIT#authenticationResponsesAreUnchanged`（追記の失敗・接続の失敗） [IT]
- C03・C04: `AuditWriteFailureIT#suspendedLoginResponseIsUnchanged`（同上） [IT]
- C05・C06: `AuditWriteFailureIT#accessDeniedResponsesAreUnchanged`（同上） [IT]
- C07: `AuditWriteFailureIT#oneFailureLogsOneErrorWithEveryField` [IT]
- C08: `AuditWriteFailureIT#accessDenialFailureLogsOneError` [IT]
- C09: `AuditWriteTimingIT#slowWriteLogsOneWarning` [IT]
- C10: `AuditWriteTimingIT#slowWriteDoesNotChangeTheResponses` [IT]
- C11: `AuditWriteTimingIT#eachSlowWriteLogsItsOwnWarning` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 と C11 は「遅い書き込み → WARN」で重なる（C11 は2回で2件、C09 は1回で文・経過・行を見る）。C11 を C09 に足して1つにまとめる候補（同じ層・同じ準備）。 段4でも残した（まとめない）: 段4の依頼で挙げられた AuditWriteTimingIT の重なりとして確かめた。C09 と C11 は入力（1回と2回のログイン）と確認事項（WARN の文・経過・行の数と、2回で2件）が違い、どちらも他方に含まれず、C11 を C09 に足して1つにすると流れるケースの数が減る。クラスは1つで、同じ文脈と準備を既に共有している。
- 重複候補: C10 は応答の状態コードだけを見る。C09 が 200 を確かめ、ログアウトと誤りのログインの応答が遅れに左右されないことだけが加わる → まとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（段3）: C09・C10・C11 は、どれもほかの IN・OU を含まない（C11 は WARN の件数と水準だけで文・経過・行を見ない。C09 は1回のログインだけ。C10 はログアウトと誤りのログインの応答を見る）。IT は本物の配線（遅い書き込みの部品の差し替えと要求のスレッドでの記録）を通るため、単体の `AuditEventListenerTest` とも両方残した。
- 重複候補（Unit と IT）: C07 は `AuditEventListenerTest#errorLogCarriesEveryField`（認証・アクセス拒否の受け取りの C04）と、C09 は同じ表の C07 と同じ OU。IT は実際のトランザクションと保存の失敗の例外の型（DataIntegrityViolationException・CannotCreateTransactionException）を見るため価値がある。
- 重複候補: C03・C04 は認証の失敗（利用停止）の場合として必要（Mandated）なため、まとめる候補にとどめる。 段4でも残した（まとめない）: 認証の失敗（利用停止）の場合の確かめは決まりで要るため。

### 監査とアプリのログ（記録の代用・追跡 ID・秘密情報）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 正しいログイン | ◯ |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 誤ったログイン・正しいログイン・ログアウト |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ traceparent を付けた正しいログイン |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 正しいログインと誤ったログインを続けて送る |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ ログイン・誤り・管理の API への拒否・ログアウト・追記を失敗させたログイン（TRACE を有効） |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ ログイン・誤り・管理の API への拒否・ログアウト |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ グループの作成・メンバーの追加（2回目は変化なし）・名前の変更・削除（使用中で拒否）・メンバーの外し・削除（TRACE を有効） |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[ログの設定]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 監査のロガーを TRACE にする |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[監査の行]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 1行（または3行）増える | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 行の追跡 ID が traceparent の値 |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 行の追跡 ID は新しい 32 桁の16進で、traceparent の値ではない |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 要求ごとに違う追跡 ID |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 行にパスワード・トークン・ハッシュ・Bearer が出ない |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 4つの種類の行があり、表の列は決めた列だけ（パスワード・トークンの列が無い） |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ グループの行は7件で detail を含み、メール・氏名・パスワード・トークン・ハッシュが出ない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[アプリのログ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 受け手のログは何も出ず、ログの出力に監査の種類の文が無い | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 監査のロガーの行に同じ追跡 ID がある |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ パスワード・トークン（・ハッシュ）が出ない |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ メール・氏名・パスワード・トークンが出ない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.5 | └ どの行も1つの JSON で、監査のロガーの行は 32 桁の追跡 ID を持つ |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditNotInAppLogIT#successfulRecordIsOnlyInTheTable` [IT]
- C02: `AuditNotInAppLogIT#otherEventsAreOnlyInTheTable` [IT]
- C03: `AuditTraceIdIT#traceparentIsCarriedIntoTheAuditRow` [IT]
- C04: `AuditTraceIdIT#newTraceIsCarriedIntoTheAuditRow` [IT]
- C05: `AuditTraceIdIT#differentRequestsGetDifferentTraceIds` [IT]
- C06: `AuditSecretLeakIT#noSecretInTheRowsOrTheLog` [IT] — 一連の要求を送ってから行とログをまとめて確かめるため1列にした
- C07: `AuditSecretLeakIT#recordedTypesAndColumns` [IT]
- C08: `AuditSecretLeakIT#groupRowsCarryNoPersonalValues` [IT]
- C09: `AuditSecretLeakIT#everyLineIsJsonAndTheAuditLinesCarryATraceId` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C02 は同じ OU（表には増え、ログには出ない）で、要求の種類だけが違う → 1つにまとめる候補（同じ層・同じ準備）。 段4でも残した（まとめない）: 段4の依頼で挙げられた AuditNotInAppLogIT の重なりとして確かめた。C01 と C02 は要求の並び（成功のログイン1つと、失敗・成功・ログアウトの3つ）と確認事項（C01 だけが状態コードと最後の行の種類を見る、C02 は3行とログアウトの文）が違い、表（`@ParameterizedTest`）にすると行ごとに確かめる中身を差し替える形になり読みにくくなる。クラスは1つで、同じ文脈と準備を既に共有している。
- 残した（段3）: C01・C02 と `theTableIsTheOnlyStore`（認証の出来事の表の C15）の3つは、どれもほかの2つの IN・OU を含まない（C02 は正しいログインを含むが、行の種類と LOGIN_SUCCEEDED の文が無いことを見ない。C15 はログを見ない）。まとめる候補として段4で扱う。 段4でも残した（まとめない）: C01・C02・C15 のどれもほかの2つを含まず、片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。C15 のクラス（`AuditAuthenticationEventsIT`）は文の数を数える部品を取り込み、文脈も違う。
- 重複候補: C09 の「監査のロガーの行が追跡 ID を持つ」は C04（行と同じ追跡 ID がログにある）に含まれる。C09 はすべての行が JSON であることも見るため、追跡 ID の部分だけが重なる → まとめる候補（小さい）。 段4でも残した（まとめない）: C04 と C09 のクラス（`AuditTraceIdIT`・`AuditSecretLeakIT`）は、取り込む部品と設定が違い、文脈が違う。C09 の追跡 ID の部分を外して絞る形は片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表をまたぐ）: C07 の表の列の確かめは、監査の表の定義と保存の表（`AuditSchemaIT`）の列ごとの確かめと重なる（こちらは秘密の列が無いことを一覧で見る）。
- 重複候補（Unit と IT）: C01・C02 は `AuditEventListenerTest#successfulAppendIsNotLogged`（Unit）、C06 は `#logsCarryNoSecret` と同じ OU。IT は実際の出力の全体を見るため価値がある。
- `AuditSecretLeakIT` は機能ごとの SecretLeakIT の決まりで必要なため、C06〜C09 は消す候補にしない。

### 利用者の管理の操作の監査の行（`POST /api/admin/users/{id}/<操作>` から `audit_events` まで）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ API（管理者のトークン） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 業務処理を直接呼ぶ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ API（トークンなし・管理の権限のない利用者のトークン） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2 | **[操作と対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理者の付与・外し・停止・再開・ロックの解除を同じ対象へ順に（traceparent・User-Agent つき） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 無い利用者 ID の停止 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 自分自身の管理者の外し |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 停止中の利用者への管理者の付与 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 停止していない利用者の再開 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 最後の有効な管理者の外し（実行者は停止中の管理者） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 管理の権限のない実行者の付与 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 一覧の取得 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 氏名と言語の変更 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 数でない ID（入力の誤り） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 対象の行の排他を別の接続が持つ（BUSY） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.12 | └ 認証なし・認可の入口の拒否 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.13 | └ 停止（成功する操作） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.14 | └ 既に管理者の利用者への付与（変化なし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[監査の書き込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正常 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-3.2 | └ 追記の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-3.3 | └ 接続の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204 | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ 200 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 409（USER_ADMIN_NO_CHANGE を含む） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |
| OU | OU-1.5 | └ 401・403 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 業務処理の結果が拒否・実行者が管理者でない |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[監査の行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 操作ごとに1行、種類・SUCCESS・実行者・対象、招待・メール・道は空、接続元・User-Agent・追跡 ID（traceparent）・発生時刻 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 1行、種類・FAILURE・理由・実行者・求めた対象（無い ID も） |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 行の追跡 ID がエラー応答の追跡 ID と一致 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 直接呼んだ接続元・User-Agent が写る |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 管理の操作の行が増えない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.6 | └ 増えた行はアクセスの拒否（TOKEN_MISSING・NOT_ADMIN）だけ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 利用者が停止になる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3.2 | └ 利用者の状態は変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-4 | **[アプリのログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ERROR を1件、種類・結果・実行者・対象、メールアドレス・氏名が出ない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-4.2 | └ 書き込みは1回でやり直さない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `UserAdminAuditIT#successes` [IT] — 同じ対象へ5つの操作を順に行う流れのため1列にした
- C02: `UserAdminAuditIT#businessRejections`（USER_NOT_FOUND） [IT]
- C03: `UserAdminAuditIT#businessRejections`（SELF_OPERATION） [IT]
- C04: `UserAdminAuditIT#businessRejections`（TARGET_SUSPENDED） [IT]
- C05: `UserAdminAuditIT#businessRejections`（NO_CHANGE） [IT]
- C06: `UserAdminAuditIT#lastAdminAndNotAdmin`（LAST_ACTIVE_ADMIN） [IT]
- C07: `UserAdminAuditIT#lastAdminAndNotAdmin`（NOT_ADMIN） [IT]
- C08〜C13: `UserAdminAuditIT#notRecorded`（一覧・氏名と言語・入力の誤り・BUSY・401・403） [IT] — 最後にまとめて行の数を確かめるため、OU-2.5 は6つの入力の合計の確かめ
- C14・C15: `UserAdminAuditWriteFailureIT#successIsKept`（追記の失敗・接続の失敗） [IT]
- C16・C17: `UserAdminAuditWriteFailureIT#rejectionIsKept`（同上） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（Unit と IT）: C01〜C07 は AuditEventFactory（利用者の管理）の C01〜C11 と同じ写し。IT は API・業務処理から行までの配線を見る。管理の操作の監査は決まり（Mandated）で必要なため、まとめる候補にとどめる。 段4でも残した（まとめない）: 層が違い（Unit と、出来事の配線・トランザクション・実際の行やログを見る IT）、どちらも他方に含まれない。管理の操作の監査は決まりで要る。
- 重複候補（Unit と IT）: C14〜C17 は `AuditEventListenerTest#userAdminEventFailureIsContained`（受け取りの C06）と重なる。IT は応答と利用者の状態が変わらないことを見るため価値がある。
- 重複候補（表をまたぐ・IT）: C14・C15 と C16・C17 は、監査の書き込みの失敗の表（`AuditWriteFailureIT`）と同じ形を操作の種類ごとに確かめる。グループの表の C15〜C18 も同じ形。書き込みの失敗の扱いは受け手の共通の経路のため、種類ごとの IT を代表に絞る候補（ただし応答と状態の確かめは操作ごとに意味がある）。
- C12・C13 は認可の入口の拒否で、アクセス拒否の監査の表（`AuditAccessDeniedIT`）の C01・C02 と同じ行が増える。こちらは「管理の操作の行は増えない」ことが主。

### グループの操作の監査の行（グループの管理の API から `audit_events` まで）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成の成功 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 名前の変更の成功 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ メンバーの追加の成功 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ メンバーの外しの成功 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 削除の成功 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 同じ名前での作成（重複） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.7 | └ 同じ名前への変更（変化なし） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ メンバーのいるグループの削除（使用中） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 既にメンバーの利用者の追加（変化なし） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 無い利用者の追加 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 無いグループからの外し |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 入力の誤り（空白の名前・長すぎる名前・空の本文） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.13 | └ 読み取り（一覧・詳細・無いグループの詳細） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.14 | └ 別の接続が行の排他を持つ間の削除（BUSY） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[監査の書き込み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正常 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 追記の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.3 | └ 接続の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-1 | **[応答と状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 204、メンバーが追加されている |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ 409・GROUP_NAME_DUPLICATE、グループは1件のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1.3 | └ GROUP_BUSY |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[監査の行]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 1行、種類・SUCCESS・理由なし・実行者・対象のグループ、ロールは空、接続元・追跡 ID、メールは空、detail は名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 1行、GROUP_RENAMED、detail は前後の名前 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 1行、GROUP_MEMBER_ADDED、対象の利用者とグループ、detail はグループの名前 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 1行、GROUP_MEMBER_REMOVED |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 1行、GROUP_DELETED、削除の後も対象のグループ ID が残り、detail は名前 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 1行、種類・FAILURE・理由・実行者・対象（グループ・利用者は求めた ID、無ければ空）・detail（無い対象は空） |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 行が増えない |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-3 | **[アプリのログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ERROR を1件、種類・SUCCESS・実行者・対象の利用者とグループ・detail、メンバーのメールと氏名が出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3.2 | └ 書き込みは1回でやり直さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3.3 | └ ERROR を1件、種類・FAILURE・理由、対象のグループのキーは無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `GroupAuditIT#successes`（作成・名前の変更・追加・外し・削除） [IT] — 同じグループへの一連の流れだが、操作ごとに行を確かめるため列を分けた
- C06〜C11: `GroupAuditIT#rejections`（6つの場合） [IT]
- C12: `GroupAuditIT#notAudited`（入力の誤りの3件） [IT]
- C13: `GroupAuditIT#notAudited`（読み取りの4件） [IT]
- C14: `GroupAuditIT#notAudited`（BUSY） [IT] — C12〜C14 の OU-2.7 は最後にまとめて確かめる
- C15・C16: `GroupAuditWriteFailureIT#successIsKept`（追記の失敗・接続の失敗） [IT]
- C17・C18: `GroupAuditWriteFailureIT#rejectionIsKept`（同上） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（Unit と IT）: C03・C06・C10・C11 は AuditEventFactory・AuditDetailJson（グループ）の C03・C09〜C11 と同じ写し、C15〜C18 は AuditEventListener（DSL・グループ…）の C06・C07 と同じ形。IT は API と実際の行・応答・状態を見るため価値がある。
- 重複候補（IT と IT）: C01〜C08 と `AuditSecretLeakIT#groupRowsCarryNoPersonalValues`（監査とアプリのログの C08）は、同じグループの操作の流れで行を作る。SecretLeakIT は値が出ないことを見る別の OU のため重複ではない。
- 重複候補（Pg-IT）: C01・C03 は `PgAuditFlowIT#successfulOperationsAreAudited` と同じ組（整理の対象にしない）。
- 重複候補: C15〜C18 は利用者の管理の表の C14〜C17 と同じ形（その表に書いた）。

### パスワード変更の監査の行（`POST /api/me/password` から `audit_events` まで）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 現在のパスワードが誤り（長い User-Agent） | ◯ |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 正しい変更（長い User-Agent） |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 入力の誤り（現在が空・新しいのが短い・確認と食い違う） |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 現在のパスワードが誤り |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 正しい変更 |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.6 | └ 長い User-Agent でログインした後に変更 |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[監査の書き込み・元の操作]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正常 | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 追記の失敗 |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.3 | └ 変更の確定の直前に例外を投げて取り消す |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[応答と状態]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 400・PASSWORD_CURRENT_MISMATCH |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 204 |  |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 500、パスワードのハッシュは変わらない |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[監査の行]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 1行、FAILURE・CURRENT_PASSWORD_MISMATCH | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 1行、SUCCESS・理由なし |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 実行者と対象が本人、招待・メール・道・DSL は空、接続元、User-Agent は 512 に切り詰め、32 桁の追跡 ID、発生時刻 | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 接続元と User-Agent はログインの監査と同じ取り方、追跡 ID はログインと別 |  |  | ◯ |  |  |  |  |
| OU | OU-2.5 | └ 行が増えない |  |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3 | **[アプリのログ]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ERROR を1件ずつ、決まった文、パスワード（今と新しい）・メールアドレスが出ない |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `PasswordChangedAuditIT#recordsSuccessAndMismatch`（誤り） [IT]
- C02: `PasswordChangedAuditIT#recordsSuccessAndMismatch`（成功） [IT]
- C03: `PasswordChangedAuditIT#originIsTakenLikeTheLoginAudit` [IT]
- C04: `PasswordChangedAuditIT#inputErrorsAreNotRecorded` [IT] — 3つの入力の誤りを最後にまとめて確かめるため1列にした
- C05: `PasswordChangedAuditIT#failingWriteKeepsTheResponses`（誤り） [IT]
- C06: `PasswordChangedAuditIT#failingWriteKeepsTheResponses`（成功） [IT]
- C07: `PasswordChangedAuditIT#rolledBackChangeIsNotRecorded` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 と C03 は同じ要求（現在のパスワードの誤り・長い User-Agent）で、C03 はログインの行との一致だけを見る。C01 の行で接続元・User-Agent を確かめているため、C03 は C01 にまとめる候補（小さい）。 段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（Unit と IT）: C01・C02 は AuditEventFactory（パスワード変更…）の C01・C02、C05・C06 は AuditEventListener（パスワード変更）の C02 と同じ組。IT は API・トランザクション・実際の行を見るため価値がある。
- 重複候補（IT と IT）: C07 は認証の出来事の監査の行の表の C12（`AuditRollbackIT`）と同じ「確定の前に取り消すと記録しない」で、出来事の種類だけが違う。どちらも受け手が確定の後に動く（AFTER_COMMIT）ことの確かめのため、1つを代表にまとめる候補（ただし C07 はパスワードが変わらないことも見る）。 段4でも残した（まとめない）: C07 と C12 のクラス（`PasswordChangedAuditIT`・`AuditRollbackIT`）は、取り込む部品（取り消しの役・失敗させる保存）が違い、文脈が違う。C07 はパスワードが変わらないことも見るため、どちらも他方に含まれない。
- 認証に関わる変更の失敗の場合として必要（Mandated）なため、C01・C05 は消す候補にしない。

---

## 構造の決まり

### 構造の決まり（audit の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[決まり]** |  |  |  |  |  |
| IN | IN-1.1 | └ 監査のリポジトリは削除・更新の名前のメソッドを宣言しない | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 監査のリポジトリは変更の問い合わせ（@Modifying）を持たない |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 監査のリポジトリは CrudRepository（削除の操作）を継がない |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 監査のリポジトリは audit の外から使われない |  |  |  | ◯ |  |
| IN | IN-1.6 | └ audit は決めた下位パッケージだけを持ち、コントローラーを持たない（API なし） |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |
| OU | OU-1.1 | └ 違反なし | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AuditBoundaryArchitectureTest#repositoryHasNoUpdateOrDelete` [Arch]
- C02: `AuditBoundaryArchitectureTest#repositoryHasNoModifyingQuery` [Arch]
- C03: `AuditBoundaryArchitectureTest#repositoryDoesNotExtendCrudRepository` [Arch]
- C04: `AuditBoundaryArchitectureTest#onlyAuditUsesTheAuditRepository` [Arch]
- C06: `AuditBoundaryArchitectureTest#auditHasNoWebLayer` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05（`AuditBoundaryArchitectureTest#transactionsOnlyInAuditService`）（残す側は全体の `ArchitectureTest#transactionsOnlyInService`。architecture.md の構造の決まりの表の C02）。C06 が audit のクラスを audit・audit.domain・audit.repository・audit.service の4つのパッケージに限るため、「audit.service の外」は「`..service..` の外」に含まれる（依頼者の承認による）。
- 重複候補: なし（C05 を除く）。C01〜C03 は「追記だけの表」を構造の面から確かめ、監査の表の定義と保存の表の C15（`AuditEventRepositoryIT#savedRowIsNeverUpdated`、更新の SQL が出ない）が振る舞いの面から確かめる。両面のため重複ではない。
