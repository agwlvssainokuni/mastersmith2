# 構造の決まり（ArchUnit）と API の分類の印のテストの PCL

`backend/src/test/java/cherry/mastersmith/` の直下のテスト（`ApiAccessArchitectureTest`・`ApiAccessConsistencyIT`・`ApiAccessRulesTest`・`ArchitectureTest`・`PublicApiInventoryTest`・`ApplicationSecretLeakIT`）と、すべての機能のパッケージの境界の構造の検査（`*BoundaryArchitectureTest`・`PgTestBoundaryArchitectureTest`）を、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。

構造の検査は、機能ごとではなく「構造の決まり」の種類ごとの表にまとめます。全体の `ArchitectureTest` と機能ごとの境界テストの重なりや、「X は Y に依存しない」と「Y に依存してよいのは Z だけ」の両側から同じ向きを確かめている組が見えるようにするためです。各機能の PCL（`docs/pcl/backend/<機能>.md`）には境界テストを置きません。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `ArchitectureTest.java` | Arch |
| `ApiAccessArchitectureTest.java` | Arch |
| `ApiAccessRulesTest.java` | Arch（検査の検査。違反の見本に規則を当てる） |
| `ApiAccessConsistencyIT.java` | IT |
| `PublicApiInventoryTest.java` | Unit（検査の検査） |
| `ApplicationSecretLeakIT.java` | IT-TC PostgreSQL（3巡目 伏せ字で足した、アプリ全体の漏えいの防止。構造の検査ではないが、ルートの直下のテストのためここに置く） |
| `access/AccessBoundaryArchitectureTest.java` | Arch |
| `appearance/AppearanceBoundaryArchitectureTest.java` | Arch |
| `audit/AuditBoundaryArchitectureTest.java` | Arch |
| `auth/AuthBoundaryArchitectureTest.java` | Arch |
| `businessdata/BusinessDataBoundaryArchitectureTest.java` | Arch |
| `common/persistence/CommonPersistenceBoundaryArchitectureTest.java` | Arch |
| `dsl/DslBoundaryArchitectureTest.java` | Arch |
| `dslmanage/DslManageBoundaryArchitectureTest.java` | Arch |
| `dslmanage/DslManageGenerateBoundaryArchitectureTest.java` | Arch |
| `group/GroupBoundaryArchitectureTest.java` | Arch |
| `internaldb/InternalDbBoundaryArchitectureTest.java` | Arch |
| `internaldb/PgTestBoundaryArchitectureTest.java` | Arch（テストのクラスを対象にする） |
| `invitation/InvitationBoundaryArchitectureTest.java` | Arch |
| `mail/MailBoundaryArchitectureTest.java` | Arch |
| `navigation/NavigationBoundaryArchitectureTest.java` | Arch |
| `role/RoleBoundaryArchitectureTest.java` | Arch |
| `targetdb/TargetDbBoundaryArchitectureTest.java` | Arch |
| `user/UserBoundaryArchitectureTest.java` | Arch |
| `useradmin/UserAdminBoundaryArchitectureTest.java` | Arch |

ルートの直下の `ProblemTypeCatalogsTest`（段4で作った、機能をまたぐ問題の種類の表）は構造の検査ではないため、この PCL に置かず、各機能の PCL の問題の種類の表に機能ごとの行を列として置く。

パスは `backend/src/test/java/cherry/mastersmith/` からの相対です。対応表では、境界テストのクラスの名前を短く書きます（例: `Access#allowedDependencies` は `AccessBoundaryArchitectureTest#allowedDependencies`）。

## 読み方

- 構造の検査の「IN」は、規則を当てる元（どのパッケージのクラスか）と規則の形です。「OU」は、規則が禁じること（依存しない先・付けない注釈など）です。
- 「だけに依存してよい」の形の規則（許す先の一覧の外をすべて禁じる）は、禁じる先の行のうち機能の全体の行に ◯ を付けます（下位のパッケージの行は、全体の行に含まれるものとして付けません）。
- 境界テストは、どれも本番のクラス（テストのクラスを除く）を読み込みます。`PgTestBoundaryArchitectureTest` と `InternalDbBoundaryArchitectureTest` の一部だけが、テストのクラスを読み込みます。
- 2巡目 段1で、読み込みを JVM で1回だけにしました（`common/testsupport/ArchClasses` の `production()`・`tests()`）。これまでは、同じ形（本番のクラス、テストのクラスを除く）の読み込みをクラスごとに行っていました（全体の2クラスと機能ごとの境界テストの 18 クラス、テストのクラスの読み込みが3か所）。規則の中身と、どのクラスを読み込むか（`PgTestBoundaryArchitectureTest` はテストのクラスのうち置き場が `/internaldb/` か `/postgres/` の下のものだけ）は変えていません。列は変わりません。

## 表の目次

1. 構造の決まり（層・トランザクション・部品の置き場）（23 列）
2. 構造の決まり（機能の依存の向き。依存してよい先）（30 列）
3. 構造の決まり（機能に依存してよい元。被依存の向き）（15 列）
4. 構造の決まり（データ・秘密・外部の部品の扱い）（18 列）
5. 構造の決まり（内部DB の PostgreSQL の結合テストの部品）（8 列）
6. API の分類の印（ApiAccess。印と道の規則）（15 列）
7. API の分類の印（PUBLIC の口の一覧）（6 列）
8. アプリ全体の漏えいの防止（root の TRACE。ApplicationSecretLeakIT）（22 列）

## 重複候補の要約

- 全体で 8 枚の表・137 列（3巡目 伏せ字で、アプリ全体の漏えいの防止の表（22 列）を足した。2段目で、その表の確かめの範囲（OU-1.1）を直し、C10 に確かめを1つ足した（列の数は変わらない）。前は 7 枚・115 列。2巡目 段3で 10 列を消した。その前は 125 列）。重複が疑われる組は約 30 組（同じ規則・同じ層で包まれるものが多い）。
- 段4（重複をまとめる）では、構造の検査（`ArchitectureTest`・`*BoundaryArchitectureTest`・`ApiAccessArchitectureTest` など）に手を付けないため、この PCL の「まとめる候補」はすべて残した（各表の変換メモに書いた）。ルートの直下の `ApiAccessRulesTest`・`PublicApiInventoryTest`・`ApiAccessConsistencyIT` も変えていない。
- 段3（重複を消す）で、3つを消した: `DslManageBoundaryArchitectureTest#webDoesNotUseRepository` と `AuditBoundaryArchitectureTest#transactionsOnlyInAuditService`（全体の `ArchitectureTest` に完全に含まれる。依頼者の承認による）、`ApiAccessConsistencyIT#evaluatorIsAvailable`（同じクラスの `sameSetAsStaticCheck` に含まれる）。`DslManageBoundaryArchitectureTest#transactionsOnlyInService` は書き方では全体の規則に完全には含まれないため残した。機能の境界テストどうしの包含（下の user → auth など）は、承認の範囲の外のため残した。
- いちばんはっきりしたもの（同じ規則を2つのクラスに書いている）: `AuthBoundaryArchitectureTest#userDoesNotDependOnAuth` と `UserAdminBoundaryArchitectureTest#userDoesNotDependOnAuth` は同じ規則（user は auth に依存しない）。さらに `UserBoundaryArchitectureTest#dependsOnlyOnCommon` の一覧にも auth があり、2つとも包まれる。2巡目 段3で2つとも消した。
- 全体の `ArchitectureTest` に包まれる機能の境界テスト: `DslManageBoundaryArchitectureTest#webDoesNotUseRepository`（全体の web → repository の禁止に包まれる。消した）、`AuditBoundaryArchitectureTest#transactionsOnlyInAuditService`（全体の「service の外に @Transactional を付けない」に包まれる。消した）。`DslManageBoundaryArchitectureTest#transactionsOnlyInService` は、入れ子の `service` のパッケージ（`dslmanage.web.service` など）の分だけ全体の規則より強いため残した。
- 被依存の規則に包まれる依存の規則: `DslManageBoundaryArchitectureTest#onlyPublicPartsOfU1AndU2` は `Dsl#parseAndValidateStayInside` と `TargetDb#configAndRepositoryStayInside` に全体が包まれる。`Invitation#mailOnlyThroughServiceAndDomain` は `Mail#onlyServiceAndDomainAreUsedFromOutside` に包まれる。2巡目 段3で2つとも消した。
- 同じクラスの中で包まれるもの: `Access#noUserDependency` は `Access#allowedDependencies` の一覧に含まれる。`InternalDb#platformDoesNotDependOnFeatures` は `InternalDb#platformDependsOnlyOnAllowedLibraries` に包まれる。`BusinessData#onlyRowSqlExecutorCreatesStatements` の2つ目の規則は `#statementsOnlyInTheAllowedOwners` に包まれる。2巡目 段3で3つとも消した（`#onlyRowSqlExecutorCreatesStatements` は2つ目の規則だけ）。
- 2巡目 段3（重なったテストを消す・まとめる）: 依頼者の承認（BB-25）を得て、ほかの規則に完全に含まれる機能の境界テストの規則を消した（上の3項目の7つ。消す規則が違反とするどのクラスの依存も、残す規則が違反とすることを、規則を当てる元・禁じる先・例外の扱いを並べて確かめた。残す側の規則は変えていない）。対応は各表の変換メモに書いた。あわせて、`PublicApiInventoryTest` の定数の写し（`#holdsNineEntries`）と、行と `Set` の等しさだけを見る3本を消した（表「API の分類の印（PUBLIC の口の一覧）」）。
- 両側から同じ向きを確かめる組（まとめる候補）: role への依存の範囲（`Role#onlyAuditNavigationAndBusinessDataDependOnRole` と `Navigation#dependsOnlyOnAllowedPackages`・`BusinessData#allowedDependencies`）、useradmin への依存（`UserAdmin#onlyAuditDependsOnUserAdmin` と access・user・group の依存の一覧）。被依存の側に寄せる方針を決めると、依存の側の一覧の多くが消す候補になる。 残した（まとめない）: 段4では構造の検査に手を付けないため。
- 境界テストを消す・緩めるには、team.md の Code Style の決まり（既存の ArchUnit の境界テストを緩める・消すときは、コード生成の計画に明記して依頼者の承認を得る）に従う。
- API の分類の印は、静的（`ApiAccessArchitectureTest`）・検査の検査（`ApiAccessRulesTest`・`PublicApiInventoryTest`）・実行時（`ApiAccessConsistencyIT`）の3層で確かめており、重なりは小さい（同じクラスのほかのテストに包まれていた `ApiAccessConsistencyIT#evaluatorIsAvailable` は消した）。

## 表

### 構造の決まり（層・トランザクション・部品の置き場）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[規則を当てる元]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ アプリの全体 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ dslmanage |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ invitation |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ useradmin |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ group |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-1.7 | └ role |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |
| IN | IN-1.8 | └ mail |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ targetdb |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ businessdata の読み取りの側（web・domain・repository と読み取りの業務処理） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ businessdata の書き込みの側（web・domain・repository と書き込みの業務処理） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ appearance |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ common.persistence |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.14 | └ user.repository の独自の部品（UserRepositoryImpl・UserRepositoryCustom） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[規則の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 対象が空でも通す（allowEmptyShould） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 規則が実際の依存を見分けることも確かめる |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[層の依存]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ web が repository を使わない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ web が config を直接使わない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ web と service から使われない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ store は service だけが使う |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ store を項目に持つのは決まった1つのクラスだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ service が EntityManager を使わない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.7 | └ service が JdbcTemplate を使わない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ transfer が DB の部品・repository・store・dsl.parse に依存しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[トランザクション]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ @Transactional（Spring と jakarta）を service の外のクラスとメソッドに付けない |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ @Transactional を機能のどこにも付けない |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ TransactionTemplate は service の中だけが使う |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ トランザクションと JPA の部品に依存しない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ @Transactional に依存しない（内部DB のトランザクションに加わらない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ @Transactional・TransactionTemplate・JdbcTemplate に依存しない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[そのほかの決まり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ コントローラーの公開のメソッドが JPA のエンティティ（入れ子の型を含む）を返さない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ フィールドとメソッドに注入の注釈（Autowired・Inject・Resource・Value）を付けない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ Lombok に依存しない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 追跡の層（web・service・domain・repository）の外に置く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ KeyedUpsertExecutor に Spring の部品の注釈を付けない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `ArchitectureTest#webDoesNotUseRepository` [Arch]
- C02: `ArchitectureTest#transactionsOnlyInService` [Arch]
- C03: `ArchitectureTest#controllersDoNotReturnEntities` [Arch]
- C04: `ArchitectureTest#constructorInjectionOnly` [Arch]
- C05: `ArchitectureTest#noLombok` [Arch]
- C07: `DslManage#transactionsOnlyInService` [Arch]
- C09: `Invitation#transactionsOnlyInService` [Arch]
- C10: `UserAdmin#transactionsOnlyInService` [Arch]
- C11: `Group#transactionsOnlyInService` [Arch]
- C12: `Role#transactionsOnlyInService` [Arch]
- C13: `Mail#noTransactions` [Arch]
- C14: `TargetDb#noTransactions` [Arch]
- C15: `BusinessData#noTransactionsOnTheReadSide` [Arch]
- C16: `BusinessData#noTransactionsOnTheWriteSide` [Arch]
- C17: `Appearance#webDoesNotUseConfig` [Arch]
- C18: `CommonPersistence#staysOutsideTheTracedLayers` [Arch]
- C19: `CommonPersistence#executorIsNotABean` [Arch]
- C20: `CommonPersistence#userRepositoryFragmentStaysInTheRepositoryLayer` [Arch]
- C21: `Group#onlyServiceUsesStore` [Arch]
- C22: `Role#onlyServiceUsesStore` [Arch]
- C23: `Group#serviceDoesNotUseEntityManager` [Arch]
- C24: `Role#serviceDoesNotUseEntityManagerOrJdbc` [Arch]
- C25: `Role#transferIsPure` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C06（`DslManage#webDoesNotUseRepository`）（残す側は C01。dslmanage.web.. は `..web..` に、dslmanage.repository.. は `..repository..` に含まれ、読み込むクラスも条件も同じ）。依頼者の承認（全体の `ArchitectureTest` に完全に含まれる境界テストの規則を消す）による。
- 消した: C08（`Audit#transactionsOnlyInAuditService`）（残す側は C02）。audit のクラスは `Audit#auditHasNoWebLayer` で audit・audit.domain・audit.repository・audit.service の4つのパッケージに限るため、「audit の中で audit.service の外」は `..service..` の外に当たり、C02 に含まれる。
- 残した: C07（`DslManage#transactionsOnlyInService`）。書き方では C02 に完全には含まれない（dslmanage の中に `dslmanage.web.service` のような入れ子の `service` のパッケージを作ると、C02 は service の層として許すが C07 は禁じる）。dslmanage のパッケージの形を限る規則がほかに無いため、承認の範囲（完全に含まれるもの）の外として残す。
- C09〜C12 の「@Transactional をどこにも付けない」は C02 より強い（service の中にも付けない）。C02 との重なりは「service の外」の部分だけで、包まれない。C09〜C12 の4つは機能が違うだけで同じ形のため、全体の規則（例: TransactionTemplate だけを使う機能の一覧）に1つにまとめられる（まとめる候補）。 残した（まとめない）: 段4では構造の検査に手を付けないため。
- C15 と C16 は businessdata の web・domain・repository を両方が対象にし、同じ3つの依存を禁じる。業務処理のクラスが違うだけで、web・domain・repository の部分は重なる（まとめる候補）。 残した（まとめない）: 段4では構造の検査に手を付けないため。
- C23 と C24 の EntityManager の部分は、機能が違うだけで同じ形（group と role）。
- C03・C04・C05 は全体の規則だけにあり、機能の境界テストとは重ならない。


### 構造の決まり（機能の依存の向き。依存してよい先）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C07 | C08 | C10 | C11 | C12 | C13 | C14 | C16 | C17 | C18 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C33 | C34 | C35 | C36 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[依存する元]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ access | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ appearance |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ auth |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ user |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ useradmin |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ invitation |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ mail |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ dsl |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ dslmanage.generate |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ targetdb |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ group |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ role |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ navigation |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.15 | └ navigation の service と domain |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.16 | └ businessdata |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.17 | └ businessdata.repository |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.18 | └ internaldb.platform |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.19 | └ common.persistence |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.20 | └ common.security |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.21 | └ common と config |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.22 | └ common |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[規則の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 禁じる先を並べる | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ 許す先だけにする（一覧の外をすべて禁じる） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  |
| IN | IN-2.3 | └ 規則が実際の依存を見分けることも確かめる | ◯ |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[依存しない先（アプリの機能）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ access |  |  | ◯ |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ appearance | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ audit | ◯ |  | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ auth（全体） |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.5 | └ auth の service と repository | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ auth の repository と web |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ user（全体） | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ |  | ◯ |
| OU | OU-1.8 | └ user の repository |  |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ user の web |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ user の JPA のエンティティ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ useradmin | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.12 | └ invitation | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.13 | └ mail（全体） | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.15 | └ dsl（全体） | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.16 | └ dsl の parse と validate |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.17 | └ dslmanage | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.18 | └ targetdb（全体） | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.19 | └ targetdb の config と repository |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.20 | └ targetdb の service |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.21 | └ group（全体） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.22 | └ group の service の中の、role のための口でないクラス |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.23 | └ group の store と repository |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.24 | └ role（全体） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.25 | └ role の repository・store・transfer・web |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.26 | └ navigation |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.27 | └ businessdata |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.28 | └ internaldb |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.29 | └ common |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.30 | └ config |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.31 | └ 許す先の一覧の外のアプリのクラス |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  |
| OU | OU-1.32 | └ access の AccessProblemTypes 以外（useradmin.web から） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[依存しない先（層・部品）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ どの機能の web の層 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ どの機能の repository の層 |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 内部DB の部品（JDBC・JPA・Spring Data・トランザクション・Hikari など） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ JPA のエンティティ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 許す外部の部品の一覧の外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-2.6 | └ 下位のパッケージが決まった一覧だけ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ コントローラーに ApiAccess の印がある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ 対象が空のときは失敗させる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `Access#allowedDependencies` [Arch]
- C03: `Appearance#noDatabaseAccess` [Arch]
- C04: `Appearance#noOtherFeature` [Arch]
- C05: `Auth#authUsesOnlyUserServiceOperations` [Arch]
- C07: `Auth#noDependencyOnAudit` [Arch]
- C08: `User#dependsOnlyOnCommon` [Arch]
- C10: `UserAdmin#allowedFeatures` [Arch]
- C11: `UserAdmin#noEntities` [Arch]
- C12: `UserAdmin#accessOnlyForTheProblemType` [Arch] — useradmin.web の外の access への依存も禁じる（OU-1.1 には付けず、OU-1.32 に寄せた）
- C13: `Invitation#noAuthOrAudit` [Arch]
- C14: `Invitation#userOnlyThroughServiceAndValues` [Arch]
- C16: `Invitation#unrelatedFeatures` [Arch]
- C17: `Mail#mailStaysIndependent` [Arch]
- C18: `Dsl#dslStaysIndependent` [Arch]
- C20: `DslManageGenerate#onlyServiceAndDomainOfU1AndU2` [Arch]
- C21: `DslManageGenerate#noWebRepositoryOrDatabase` [Arch]
- C22: `TargetDb#targetdbDoesNotKnowTheDsl` [Arch]
- C23: `Group#groupDoesNotDependOnItsUsers` [Arch]
- C24: `Role#dependsOnlyOnAllowedPackages` [Arch]
- C25: `Role#usesOnlyGroupPorts` [Arch]
- C26: `Navigation#dependsOnlyOnAllowedPackages` [Arch]
- C27: `Navigation#subjectIsReadOnlyInWeb` [Arch]
- C28: `Navigation#noRepositoryLayer` [Arch]
- C29: `BusinessData#allowedDependencies` [Arch]
- C30: `BusinessData#repositoryDoesNotUseTheLendingPort` [Arch]
- C31: `InternalDb#platformDependsOnlyOnAllowedLibraries` [Arch]
- C33: `CommonPersistence#dependsOnNoFeaturePackage` [Arch]
- C34: `ApiAccessArchitectureTest#commonSecurityIndependentOfFeatures` [Arch]
- C35: `DslManage#commonWebDoesNotKnowDslManage` [Arch]
- C36: `User#commonDoesNotDependOnUser` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3、依頼者の承認による）: C06 `Auth#userDoesNotDependOnAuth` と C09 `UserAdmin#userDoesNotDependOnAuth`（同じ規則「user は auth に依存しない」を2つのクラスに書いていた）。どちらも元が `user..` で先が `auth..`。C08 `User#dependsOnlyOnCommon` は元が同じ `user..` で、禁じる先の一覧に `auth..` があり、例外の扱いも同じ（どれも `noClasses`、空を許す指定なし）ため、同じ依存は C08 が禁じる。
- 消した（2巡目 段3、依頼者の承認による）: C02 `Access#noUserDependency`（access は user に依存しない）。C01 `Access#allowedDependencies` と元（`access..`）が同じで、C01 の禁じる先の一覧に `user..` があるため、同じ依存は C01 が禁じる。
- 重複候補（同じクラスの中で包まれる）:C24 と C26 と C20 は、「だけに依存する」の規則の後に、同じ先の一部を並べる2つ目の規則を持つ（2つ目は1つ目に包まれる。失敗の文を分かりやすくする役のため、消す利得は小さい）。
- 消した（2巡目 段3、依頼者の承認による）: C32 `InternalDb#platformDoesNotDependOnFeatures`。C31 `InternalDb#platformDependsOnlyOnAllowedLibraries` と元（`internaldb.platform..`）が同じで、C32 が禁じていた先（業務の機能・`targetdb`・`common`・`config`）はどれも C31 の許す先（JDK・Spring・Flyway・Hikari・SLF4J・`internaldb`）の外のため、同じ依存は C31 が禁じる。
- 消した（2巡目 段3、依頼者の承認による）: C19 `DslManage#onlyPublicPartsOfU1AndU2`（dslmanage は targetdb の config・repository と dsl の parse・validate に依存しない）。targetdb の config・repository の部分は `TargetDb#configAndRepositoryStayInside`（被依存の表の C09。元は `targetdb..` の外のすべてのクラス）、dsl の parse・validate の部分は `Dsl#parseAndValidateStayInside`（同じ表の C08。元は `dsl..` の外のすべてのクラスで、`dslmanage` は `dsl..` の外）が禁じる。どちらも空を許す指定は、元が空でないため違反の判定に効かない。
- 消した（2巡目 段3、依頼者の承認による）: C15 `Invitation#mailOnlyThroughServiceAndDomain`（invitation は mail の config・template・transport に依存しない）。`Mail#onlyServiceAndDomainAreUsedFromOutside`（被依存の表の C07。元は `mail..` の外のすべてのクラスで、`invitation` を含む）が同じ3つの先を禁じる。
- 重複候補（別のクラスで包まれる）: C07 の user → audit の部分は C08 に包まれる（auth → audit の部分は残るため、規則は変えていない）。C20 の2つ目の規則と、C24・C26・C29 の dsl.parse・validate の部分も `Dsl#parseAndValidateStayInside` に包まれる（規則の一部のため変えていない）。
- 重複候補（両側から同じ向きを確かめる）: C29 の businessdata → role の service・domain だけ、C26 の navigation → role の service・domain だけは、`Role#onlyAuditNavigationAndBusinessDataDependOnRole`（被依存の表）と同じ向きを反対の側から確かめる。どちらか一方に寄せられる（まとめる候補）。同じく、C01 の access → useradmin・C08 の user → useradmin・C23 の group → useradmin は、`UserAdmin#onlyAuditDependsOnUserAdmin` に包まれる。 残した（まとめない）: 段4では構造の検査に手を付けないため。
- 段3では、上の消す候補（C06・C09・C02・C19・C15・C32）は機能の境界テストどうしの包含で、全体の `ArchitectureTest` には含まれないため、依頼者の承認の範囲の外として残した。2巡目 段3で、依頼者の承認（BB-25）を得て6つとも消した。残す側の規則は変えていない。
- C33・C34・C36 は common の中の別のパッケージ（persistence・security・全体）を元にする。C36 の common → user は C33 と C34 の user の部分を包む（C33・C34 の user の行は C36 と重なる）。
- 規則が依存を見分けることの確かめ（IN-2.3）は、規則が空振りしないための守りで、重複とは扱わない。


### 構造の決まり（機能に依存してよい元。被依存の向き）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[依存される側]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ access | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ appearance |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ user |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ useradmin |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ invitation |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ mail の config・template・transport |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ dsl の parse と validate |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ targetdb の config と repository |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.9 | └ group |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.10 | └ role |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.11 | └ navigation |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.12 | └ businessdata |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.13 | └ internaldb |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.14 | └ audit.repository |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[規則の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 対象が空でも通す（allowEmptyShould） |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-2.2 | └ 規則が実際の依存を見分けることも確かめる | ◯ |  | ◯ |  | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |
| OU | OU-1 | **[外からの依存]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ どこからも依存されない |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-1.2 | └ 決まった機能だけが依存してよい | ◯ |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ | ◯ |  | ◯ |  |  |
| OU | OU-1.3 | └ その機能の外からは使われない |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| OU | OU-2 | **[依存してよい元ごとの範囲]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ audit からは domain（出来事と理由の値）だけ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-2.2 | └ navigation と businessdata からは role の service と domain だけ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 依存される側に部品がある（空でない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `Access#onlyAuditAndUserAdminDependOnAccess` [Arch] — audit と useradmin だけ
- C02: `Appearance#nobodyDependsOnAppearance` [Arch]
- C03: `User#onlyKnownFeaturesDependOnUser` [Arch] — audit・auth・dslmanage・group・invitation・role・useradmin だけ
- C04: `UserAdmin#onlyAuditDependsOnUserAdmin` [Arch] — audit だけ
- C05: `UserAdmin#auditUsesOnlyUserAdminDomain` [Arch]
- C06: `Invitation#onlyAuditDependsOnEvents` [Arch] — audit だけ、invitation.domain の出来事と理由だけ
- C07: `Mail#onlyServiceAndDomainAreUsedFromOutside` [Arch]
- C08: `Dsl#parseAndValidateStayInside` [Arch]
- C09: `TargetDb#configAndRepositoryStayInside` [Arch]
- C10: `Group#onlyRoleAndAuditDependOnGroup` [Arch] — role と audit だけ
- C11: `Role#onlyAuditNavigationAndBusinessDataDependOnRole` [Arch] — audit・navigation・businessdata だけ
- C12: `Navigation#noFeatureDependsOnNavigation` [Arch]
- C13: `BusinessData#nobodyDependsOnBusinessDataButAuditOnTheDomain` [Arch] — audit だけ
- C14: `InternalDb#nothingDependsOnInternalDb` [Arch]
- C15: `Audit#onlyAuditUsesTheAuditRepository` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C11 の「navigation と businessdata からは role の service と domain だけ」は、`Navigation#dependsOnlyOnAllowedPackages`・`BusinessData#allowedDependencies`（依存してよい先の表の C26・C29）と同じ向きを反対の側から確かめる（同じ層。どちらか一方に寄せられる。まとめる候補）。C05 は C04 の後の細かい範囲で、audit → useradmin の範囲を決めるのはこの1つだけ（重複なし）。 残した（まとめない）: 段4では構造の検査に手を付けないため。
- C08 と C09 は、ほかの機能の境界テストの「dsl の parse・validate に依存しない」「targetdb の config・repository に依存しない」の行をすべて包む（全体が包まれていた `DslManage#onlyPublicPartsOfU1AndU2` は、2巡目 段3で消した。依存してよい先の表の変換メモを参照）。C07 は `Invitation#mailOnlyThroughServiceAndDomain` を包んでいた（2巡目 段3で消した）。
- 被依存の規則（「Y に依存してよいのは Z だけ」）と、依存の規則（「X は Y に依存しない」）は、同じ組を両側から確かめることが多い。機能を足すたびに両側の一覧を直す手間がかかるため、決まりとして片側（被依存の側）に寄せる方針を決めれば、依存の側の一覧の多くが消す候補になる [要確認: 寄せる方針は依頼者の判断]。


### 構造の決まり（データ・秘密・外部の部品の扱い）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[規則を当てる元]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ user の外のすべてのクラス | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ audit.repository |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ group.repository |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ role.repository |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ すべてのクラス（書き換えの口の呼び出し） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ targetdb |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ businessdata |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ アプリの全体（決まった持ち主の外） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 違反の見本のクラス |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.11 | └ dsl |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.12 | └ dslmanage.generate |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.13 | └ mail |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.14 | └ NavigationBarrier の実装 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[規則の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 対象が空でも通す（allowEmptyShould） |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 規則が実際の依存・呼び出しを見分けることも確かめる |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ |  |
| OU | OU-1 | **[データの扱い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ パスワードのハッシュ値を読むメソッドを呼ばない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ repository に更新・削除の名前のメソッドが無い |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ repository に変更の問い合わせ（@Modifying）が無い |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ repository が CrudRepository（と ListCrudRepository）を継ぐ形でない |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ web の層とコントローラーが無い |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 管理者の印・利用停止・トークン・失敗の数を変える口を、持ち主と useradmin.service の外から呼ばない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ JDBC と Spring JDBC の書き込みと DDL の呼び出しが無く、JdbcTemplate に依存しない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ JDBC の文を作る・流すのは RowSqlExecutor の決まったメソッドだけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ JDBC の文を作る・流すのは決まった持ち主のクラスだけで、一覧のクラスが実際にある |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 規則が prepareCall と Statement.execute を見つけて失敗する |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[外部の部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ Jackson と snakeyaml-engine の YAML の読み手を使わない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-2.2 | └ SnakeYAML の型の生成（constructor）と Yaml.load を使わない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ SnakeYAML の constructor と、読み込みの口を持つ Yaml を使わない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ 下位のパッケージが決まった一覧だけ（web・repository が無い） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.5 | └ Mustache は template だけ、メールの部品は transport と config だけが使う |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.6 | └ 本番の実装が何もしない実装（NoOpNavigationBarrier）だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `Auth#passwordHashStaysInUser` [Arch]
- C02: `Audit#repositoryHasNoUpdateOrDelete` [Arch]
- C03: `Audit#repositoryHasNoModifyingQuery` [Arch]
- C04: `Audit#repositoryDoesNotExtendCrudRepository` [Arch]
- C05: `Audit#auditHasNoWebLayer` [Arch]
- C06: `Group#repositoryIsReadOnly` [Arch]
- C07: `Role#repositoryIsReadOnly` [Arch]
- C08: `UserAdmin#writePortsOnlyFromUserAdminService` [Arch]
- C09: `TargetDb#noUpdateOperations` [Arch]
- C10: `BusinessData#onlyRowSqlExecutorCreatesStatements` [Arch] — 2巡目 段3で後半の規則を消し、businessdata の中で文を作る・流すメソッドの一覧（すべて RowSqlExecutor のもの）の確かめだけになった
- C11: `BusinessData#statementsOnlyInTheAllowedOwners` [Arch]
- C12: `BusinessData#ruleFindsCallsOutsideTheAllowedOwners` [Arch]
- C13: `Dsl#noOtherYamlReaders` [Arch]
- C14: `Dsl#noObjectConstruction` [Arch]
- C15: `DslManageGenerate#noYamlTypeConstruction` [Arch]
- C16: `Mail#onlyKnownSubPackages` [Arch]
- C17: `Mail#externalComponentsStayInPlace` [Arch]
- C18: `Navigation#onlyNoOpBarrier` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3、依頼者の承認による）: C10 の2つ目の規則（businessdata の中で RowSqlExecutor の外のクラスは JDBC の文を作らない・流さない）。C11 `BusinessData#statementsOnlyInTheAllowedOwners` は、許す一覧の外のすべてのクラスを元にし、同じ呼び出しの条件（同じ `STATEMENT_CALL`）を禁じる。businessdata のクラスで一覧にあるのは RowSqlExecutor だけ（入れ子のクラスも名前が違うため一覧の外）なので、2つ目の規則が違反とする呼び出しはすべて C11 も違反とする。前半（呼び出し元の一覧の確かめ）は変えていない。
- C02・C03・C04（audit）と C06・C07（group・role）は同じ形の決まりを別の repository に当てる。C06・C07 は1つのテストで3つを見るのに対し、audit は3つのテストに分けている（まとめる候補）。 残した（まとめない）: 段4では構造の検査に手を付けないため。
- C12 は「検査の検査」（規則が違反を落とすことの確かめ）で、`ApiAccessRulesTest` と同じ役。重複ではない。
- C13 と C15 は、YAML の読み手の禁止を dsl と dslmanage.generate に当てる（元が違うため重複ではない）。


### 構造の決まり（内部DB の PostgreSQL の結合テストの部品）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み込む対象]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ テストのクラス（@InternalDbPostgresIT の注釈） | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ テストのクラスのすべて |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.3 | └ PostgreSQL の結合テストとその部品（Pg…IT・注釈の付いたクラス・U3 の部品） |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ U3 で足したクラス |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ U3 で足したクラスのソースの文字 |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 注釈が OutputCaptureExtension を実行時の検査より先に登録する | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 実行時の検査を注釈の外で直接登録するクラスが無い |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 対象のクラスが見つかり、Pg…IT の名前のクラスがすべて注釈を持つ |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 注釈の付いたクラスがすべて …IT の名前で、1つ以上ある |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ H2 の型と H2 だけのテストの部品に依存しない |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ TestDatabase の url と register を呼ばない |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 既存のテストの部品は決まった一覧のものだけを使う |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ コンテナのイメージの参照と H2 だけの SQL を書かない |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDb#postgresItAnnotationRegistersOutputCaptureFirst` [Arch]
- C02: `InternalDb#runtimeCheckIsRegisteredOnlyThroughTheAnnotation` [Arch]
- C03: `PgTest#everyPgItCarriesTheAnnotation` [Arch]
- C04: `PgTest#annotatedClassesAreNamedIt` [Arch]
- C05: `PgTest#noH2Dependency` [Arch]
- C06: `PgTest#testDatabaseUrlAndRegisterAreNotCalled` [Arch]
- C07: `PgTest#newClassesUseOnlyAllowedTestHelpers` [Arch]
- C08: `PgTest#sourcesHaveNoImageReferenceNorH2Sql` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C03 と C04 は、名前から注釈（C03）と注釈から名前（C04）の両向きで、Gradle の絞り込みで漏れないことを確かめる（両方要る）。C05 と C07 は、どちらも依存の禁止だが対象（H2 だけの部品と、一覧の外の部品）が違う。内部DB の PostgreSQL の結合テストの組（Pg-IT）を守る決まりのため、消す候補にしない。


### API の分類の印（ApiAccess。印と道の規則）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み込む対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 本番のクラス（静的な検査） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 違反の見本のクラス（検査の検査） |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 正しい見本のクラス（4つの口） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 空のクラスの集まり |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 本番の設定で起動したアプリの口の一覧（実行時の検査） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[見本の違反]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 印が無い口 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ クラスとメソッドの両方に印 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 管理の道の外の ADMIN |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 管理の道の AUTHENTICATED |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 管理の道の PUBLIC |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ /api/ の外の AUTHENTICATED |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[実行時の主体]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 未認証・管理でない利用者・管理者の3つ（口・宣言された方法（無ければ5つ）・道の組ごと） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[静的な規則]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ すべての口に印がちょうど1つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ADMIN の印と管理の道が両向きで一致 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ AUTHENTICATED の口が /api/ の下で、管理の道の外 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 口の数が今ある数の下限以上 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[検査の検査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 規則が見本のクラスと口を名指しして失敗する |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 3つの規則を通り、口が4つ見つかる |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 4つの規則のすべてが空の集まりで失敗する（空振りしない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[実行時の検査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 口がすべて本番のクラスのもの |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ 口の一覧が静的な検査の一覧と同じで、下限以上 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 印の無い口が無く、すべての組の判定が印ごとの期待（PUBLIC は3つとも許す・AUTHENTICATED は未認証だけ拒む・ADMIN は管理者だけ許す）と一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ApiAccessArchitectureTest#everyEndpointMarkedExactlyOnce` [Arch]
- C02: `ApiAccessArchitectureTest#adminMatchesAdminPaths` [Arch]
- C03: `ApiAccessArchitectureTest#authenticatedPathsInsideApi` [Arch]
- C04: `ApiAccessArchitectureTest#seesAllEndpoints` [Arch]
- C05: `ApiAccessRulesTest#rejectsNoMark` [Arch]
- C06: `ApiAccessRulesTest#rejectsDoubleMark` [Arch]
- C07: `ApiAccessRulesTest#rejectsAdminOutsideAdminPaths` [Arch]
- C08: `ApiAccessRulesTest#rejectsNonAdminOnAdminPath`（AUTHENTICATED） [Arch]
- C09: `ApiAccessRulesTest#rejectsNonAdminOnAdminPath`（PUBLIC） [Arch]
- C10: `ApiAccessRulesTest#rejectsAuthenticatedOutsideApi` [Arch]
- C11: `ApiAccessRulesTest#validSamplePasses` [Arch]
- C12: `ApiAccessRulesTest#emptySetFails` [Arch] — 4つの規則のくり返しを1列にした
- C14: `ApiAccessConsistencyIT#onlyProductionClasses` [IT]
- C15: `ApiAccessConsistencyIT#sameSetAsStaticCheck` [IT]
- C16: `ApiAccessConsistencyIT#judgementsMatchMarks` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の「印の無い口が無い」は、C16 の中の「印の無い口を違反に数える」と同じ確かめを静的と実行時で見る。C15 が静的と実行時の口の一覧の一致を確かめるため、C16 の印の有無の確かめは C01 に包まれる（C16 の価値は判定の一致の方。重なりは小さい）。
- C04 と C15 は、どちらも口の数の下限を見る（C15 は一覧の一致も見る）。C15 が成り立てば、C04 の下限は C15 の下限と同じ値で包まれる（ただし C04 は Spring を起動しない速い守り。まとめる候補）。 残した（まとめない）: 段4では構造の検査に手を付けないため。
- 消した: C13（`ApiAccessConsistencyIT#evaluatorIsAvailable`）（残す側は C15）。判定の部品は必須の注入のため、無ければ起動の文脈の作成でクラスのすべてのテストが失敗する。口の一覧が空でないことは、C15 の下限（`ApiEndpointCounts.MIN_ENDPOINTS` 以上）が含む。
- C16 は、権限ごとの 401・403・200 の表の決まり（各機能の API の IT）を、すべての口について判定の部品だけで確かめる。各機能の権限の表の IT と同じ組を、要求を送らずに見る（まとめる候補の関係。各機能の IT は消す候補にしない）。 残した（まとめない）: 段4では構造の検査に手を付けないため。


### API の分類の印（PUBLIC の口の一覧）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[比べる口の集まり]** |  |  |  |  |  |  |
| IN | IN-1.2 | └ 一覧と同じ集まり | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 一覧に無い PUBLIC の口を足した集まり |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 一覧の口を1つ除いた集まり |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 方法を宣言した道の定義 |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 方法を宣言しない道の定義 |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ 本番の設定で起動したアプリの PUBLIC の口 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.2 | └ 差が無い | ◯ |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 足した口が「増えた」に出て、「減った」は空 |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 除いた口が「減った」に出て、「増えた」は空 |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 宣言した方法と道の変数の名前だけを持つ一覧の行になる |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 方法が空の行になり、5つの方法の行とは別のもの |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C02: `PublicApiInventoryTest#unchangedShowsNoDifference` [Unit]
- C03: `PublicApiInventoryTest#addedEndpointIsReported` [Unit]
- C04: `PublicApiInventoryTest#removedEndpointIsReported` [Unit]
- C08: `PublicApiInventoryTest#entryOfKeepsDeclaredMethodsAndVariableNames` [Unit]
- C09: `PublicApiInventoryTest#entryOfWithoutMethods` [Unit]
- C10: `ApiAccessConsistencyIT#publicEndpointsMatchInventory` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C10 は同じ OU（差が無い）を見るが、C02 は一覧を自分と比べる（比べる部品の確かめ）、C10 は実際の口と比べる（本番の確かめ）。C02 は C10 が通れば意味が薄い（比べる部品が「同じなら差なし」を返すことは C10 でも使われる）。同じクラスの検査の検査として残す価値はある（消す候補とまではしない）。
- 消した（2巡目 段3）: C01（`PublicApiInventoryTest#holdsNineEntries`。一覧の件数の定数 9 と 14 を写して比べる）。一覧が実際の PUBLIC の口と一致することは C10 が確かめる。
- 消した（2巡目 段3）: C05・C06・C07（`#renamedPathVariableIsReported`・`#addedErrorMethodIsReported`・`#removedErrorMethodIsReported`）。道の変数の名前や方法の集まりが変わると別の行として扱われることは、一覧の行（record）と `Set` の等しさ（Java の振る舞い）だけを見ていた。比べ（`PublicApiInventory#diff`）の2つの枝（増えた行・減った行）は C03・C04 が確かめ、方法の集まりが違えば別の行になることは C09 も確かめる。
- PUBLIC の口の実際の応答（ログインなしで 200）は、各機能の IT（`ProblemTypePageIT`・`AppearanceApiIT` など）が確かめる。

### アプリ全体の漏えいの防止（root の TRACE。ApplicationSecretLeakIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[起動の構成]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ root のロガーを TRACE にした本物のアプリ1つ（内部DB は組み込みの H2、対象DB は PostgreSQL のコンテナ、メールの受け手は JVM の中の SMTP） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[流す操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 初期管理者を作る起動 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 対象DB のスキーマの読み取り |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ ログイン・失敗・更新・DSL のプレビュー・ログアウト・管理の口の拒否（403・401・細工した道の 400）・停止と停止中の3つの入口 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 監査の書き込みを失敗させたログイン |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ パスワードの変更（失敗2・成功）・表示の設定の保存（成功・拒否・表示のタイムゾーンの拒否2）と読み取り |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 表示の設定の保存の書き込みで利用者の行の排他の上限切れ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 同じメールアドレスの利用者の作成の重なり（一意の違反） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 招待・送り直し・重なり・改行入りの宛先・リンクの確かめ・登録の完了（成功と拒否） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ メールの送信の成功と入力の誤り（本番のテンプレート） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 利用者の一覧の検索（目印・氏名・長すぎる文字）・氏名と言語の変更（成功・拒否・無い利用者） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 利用者の5つの操作・拒否（管理者の重なり・自分）・無い利用者・停止の解除・ロックの解除 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ グループの詳細・一覧・メンバーの足し外し |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ ロールの作成・同じ名前の作成・権限の保存・テーブルの木・消去・一覧・詳細・削除 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ ロールの割り当て・割り当ての一覧・利用者のロール・作業ロールの読み取りと切り替え・自分の木・外し |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ 権限の YAML の確かめ・反映・誤りのある確かめ・書き出し |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.16 | └ メニューの読み取り（表示名に目印） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.17 | └ 誤りのある DSL の投入（意味の誤り・重なったキー） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.18 | └ 上限つきの YAML の読み込み（結果の木・重なったキーの拒否） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.19 | └ 業務データの一覧・詳細・400・404・22P02・DSL に無い名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.20 | └ 業務データの作成・更新・削除・一意と外部キーの違反・CHECK の拒否・不正な値・DSL に無い名前・監査の書き込みの失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.21 | └ 他テーブル参照の定義・検索・ラベル・確かめ・数え・DSL と対象DB の食い違い・時間切れ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.22 | └ 保存の前の参照の確かめ（成功・拒否・時間切れ・食い違い） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ それまでに入れたすべての秘密の値（ほかのテストのものを含む）が、確かめの範囲のロガーの行に出ない。範囲は、名前が `cherry.mastersmith` で始まるロガーと、`application.yaml` で OFF に固定したすべてのロガー（仕様書 PLT-061 の表。その下のロガーを含む）。依存のライブラリの、固定していないロガーは範囲の外 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ メソッドの呼び出しの追跡の行が出ていて、伏せ字（`[***]`）を含む行がある（範囲の外の行も含めて見る） | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ メソッドの呼び出しの追跡の行が出ている（数や列挙だけの引数・例外の行・件数の問い合わせの行。伏せ字の有無は見ない） |  | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[応答・結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 状態コード・結果が期待どおり（確かめになっていること） |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ 応答の本文に秘密の値・パスワードのハッシュ・内部の例外の名前が出ない |  |  | ◯ |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3 | **[監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 監査の行にパスワード・トークン・ハッシュ・個人の値が無い |  |  | ◯ |  | ◯ |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |
| OU | OU-3.2 | └ 監査の行が増えない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `ApplicationSecretLeakIT#startup` [IT-TC PostgreSQL] — もとの `AuthSecretLeakIT.Flow`（起動の分）・`UserSecretLeakIT.InitialAdmin`（作成の分）・`TargetDbSecretLeakIT`（資格情報）
- C02: `ApplicationSecretLeakIT#targetSchemaRead` [IT-TC PostgreSQL] — もとの `TargetDbSecretLeakIT`（読み取りの成功の側）
- C03: `ApplicationSecretLeakIT.Authentication#loginFlow` [IT-TC PostgreSQL] — もとの `AuthSecretLeakIT.Flow`・`.Suspension`・`AccessSecretLeakIT`
- C04: `ApplicationSecretLeakIT.Authentication#auditWriteFailure` [IT-TC PostgreSQL] — もとの `AuditSecretLeakIT#noSecretInTheRowsOrTheLog`（監査の失敗の分）
- C05: `ApplicationSecretLeakIT.Users#passwordAndPreferences` [IT-TC PostgreSQL] — もとの `UserSecretLeakIT.PasswordAndPreferences`・`.DisplayTimeZone`
- C06: `ApplicationSecretLeakIT.Users#preferencesLockTimeout` [IT-TC PostgreSQL] — もとの `UserSecretLeakIT.LockTimeout`
- C07: `ApplicationSecretLeakIT.Users#uniqueViolation` [IT-TC PostgreSQL] — もとの `UserSecretLeakIT.UniqueViolation`
- C08: `ApplicationSecretLeakIT.InvitationsAndMail#invitationFlow` [IT-TC PostgreSQL] — もとの `InvitationSecretLeakIT.Flow#noSecretLeaks`
- C09: `ApplicationSecretLeakIT.InvitationsAndMail#directMail` [IT-TC PostgreSQL] — もとの `MailSecretLeakIT#successLeaksNothing`・`#inputErrorLeaksNothing`
- C10: `ApplicationSecretLeakIT.UserAdministration#listAndProfile` [IT-TC PostgreSQL] — もとの `UserAdminSecretLeakIT#traceLevel`（3巡目 伏せ字の2段目で、件数の問い合わせ（`Repository#countBySearch`）の追跡の行が出ていることの確かめを足した。OU-1.3）
- C11: `ApplicationSecretLeakIT.UserAdministration#operations` [IT-TC PostgreSQL] — もとの `UserAdminSecretLeakIT#operationsTraceLevel`（上限切れの6つを除く）
- C12: `ApplicationSecretLeakIT#groupMembers` [IT-TC PostgreSQL] — もとの `GroupSecretLeakIT.Members`・`AuditSecretLeakIT#groupRowsCarryNoPersonalValues`
- C13: `ApplicationSecretLeakIT.Roles#operations` [IT-TC PostgreSQL] — もとの `RoleSecretLeakIT.Operations#noSecretsInTheLog`
- C14: `ApplicationSecretLeakIT.Roles#assignments` [IT-TC PostgreSQL] — もとの `RoleSecretLeakIT.Operations#noPersonalValuesOfAssignedUsers`
- C15: `ApplicationSecretLeakIT.Roles#transfer` [IT-TC PostgreSQL] — もとの `RoleSecretLeakIT.Operations#noYamlContentInTheLog`
- C16: `ApplicationSecretLeakIT.NavigationAndDsl#navigation` [IT-TC PostgreSQL] — もとの `NavigationSecretLeakIT`
- C17: `ApplicationSecretLeakIT.NavigationAndDsl#dslSubmit` [IT-TC PostgreSQL] — もとの `DslSecretLeakIT`
- C18: `ApplicationSecretLeakIT.NavigationAndDsl#safeYamlRead` [IT-TC PostgreSQL] — もとの `SafeYamlReaderSecretLeakIT`
- C19: `ApplicationSecretLeakIT.BusinessData#reads` [IT-TC PostgreSQL] — もとの `BusinessDataSecretLeakIT.Reads`（接続を拒む先を除く）
- C20: `ApplicationSecretLeakIT.BusinessData#writes` [IT-TC PostgreSQL] — もとの `BusinessDataSecretLeakIT.Writes`（接続を拒む先を除く）
- C21: `ApplicationSecretLeakIT.BusinessData#referenceReads` [IT-TC PostgreSQL] — もとの `BusinessDataSecretLeakIT.ReferenceReads`（接続を拒む先を除く）
- C22: `ApplicationSecretLeakIT.BusinessData#referenceWrites` [IT-TC PostgreSQL] — もとの `BusinessDataSecretLeakIT.ReferenceWrites`（接続を拒む先を除く）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 足した（3巡目 伏せ字の1段目）: 機能ごとの `*SecretLeakIT`（16 クラス）が通していた主な流れを、root を TRACE にした1つのアプリでまとめて通すテスト。2段目で型ごとの `toString` の伏せ字を外した後の安全の網にし、古い 16 クラスを2段目で消した（1段目の時点では、各機能の PCL の SecretLeakIT の表と重複候補だった。各機能の PCL の変換メモに書いた）。1つのテストのメソッドの中の一連の流れ（後の要求が前の結果を使う）は1列にまとめた。
- ログは本番と同じ JSON の書き方でテストの受け手にため（アプリが起きている間は標準出力の受け手を外す）、各テストの終わりに、それまでに入れたすべての秘密の値と照らす（OU-1.1）。見つかったときはロガーの名前と値の種類だけを出す。JVM の中の SMTP の受け手（テストの部品）のロガーは INFO にした。
- 1段目の時点では、root の TRACE で初めて見えた部品のロガー（Hibernate の値の書き出し・Tomcat の要求の生の受け取り・Hikari の設定の書き出し・Spring のトランザクションと Spring Security の DEBUG・TRACE など）から値が出るため、22 列のうち 20 列が OU-1.1 で落ちる（HTTP の要求と内部DB の読み書きを通らない C09・C18 は通る。行を確かめの対象から外さず、失敗のままにした。指揮役の判断を待つ）。それらの部品のロガーを INFO にした試しでは、Spring Data の repository の追跡の例外の行（C07）を除く 21 列が通った。
- もとのクラスにあって、この表に入れていない確かめ（別のアプリの起動・別の受け手・接続を拒む先・決まった形のログの項目など）は、3巡目 伏せ字の報告に「移していないもの」として一覧にした。2段目で、古い 16 クラスを消す前に、それらをもとの機能の結合テストへ移した（移し先と、移さなかった確かめは各機能の PCL の変換メモ）。
- 直した（3巡目 伏せ字の2段目）: 確かめの範囲を変えた（OU-1.1。依頼者の決定（案B）と2段目の指揮役の決定。テストのクラスの説明のとおり）。範囲は、名前が `cherry.mastersmith` で始まるロガーと、`application.yaml` で OFF に固定したすべてのロガー（仕様書 PLT-061 の表。その下のロガーを含む）の行。OFF に固定したロガーを範囲に入れるのは、固定が外されたら値が出て落ちる網にするため（機能ごとの古い `*SecretLeakIT` が見張っていた固定を引き継ぐ）。依存のライブラリの、固定していないロガー（Hibernate・Tomcat・Hikari・Spring のトランザクションと Security・`DispatcherServlet` など）が DEBUG・TRACE で値を出すことは範囲の外とし、追跡の行が出て伏せ字（`[***]`）を含むことの確かめ（OU-1.2）にだけ使う。上の「1段目の時点では」の 20 列の失敗は、この範囲で解いた。
- 確かめた（3巡目 伏せ字の2段目。列ではなく記録として書く）: 本体の型ごとの `toString` の上書きを外した後も、22 列すべてが通る。`application.yaml` の OFF の固定を外すと落ちる: `HandlerMethod` の固定を外すと 22 列のうち 16 列、JDBC のドライバー・メールの部品・Hibernate の SQL の失敗・`StatementCreatorUtils`・Tomcat の固定を外すと 11 列が落ちた。MySQL・MariaDB のドライバーと Tomcat の行は、流れに当たる道が無く出なかった（その固定を外しても落ちない）。
- 足した（3巡目 伏せ字の2段目）: C10 に、件数の問い合わせ（`Repository#countBySearch`）の追跡の行が出ていることの確かめを足した（OU-1.3。もとは `UserAdminSecretLeakIT#traceLevel`）。
- C04 は、監査の書き込みの失敗の ERROR が記録しようとした項目として入力されたメールアドレスを載せる決まった振る舞い（`docs/spec/02-errors-security.md` の注「食い違い」）のため、メールアドレスを秘密の値に入れていない（もとの `AuditSecretLeakIT` と同じ範囲）。
- C03 の監査の行の確かめは、ログインで入れたメールアドレスを `entered_email` に持つ決まった項目のため、パスワード・トークン・ハッシュだけを見る。
