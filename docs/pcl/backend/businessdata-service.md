# 業務データ（businessdata）の業務処理の層と境界の PCL

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/businessdata/BusinessDataBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/businessdata/service/TableAccessResolverTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/businessdata/service/BusinessDataProblemTypeCatalogTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/ProblemTypeCatalogsTest.java` | [Unit]（段4で作った、機能をまたぐ問題の種類の表。もとの `BusinessDataProblemTypeCatalogTest` の3つのテストをまとめた。businessdata の行だけをこの PCL に置く） |
| `backend/src/test/java/cherry/mastersmith/businessdata/service/BusinessDataReadServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/businessdata/service/BusinessDataWriteServiceTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/businessdata/service/ReferenceLookupTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/businessdata/service/BusinessDataWriteReferenceTest.java` | [Unit] |

（`BusinessDataServiceFixture.java` はテストの部品のため表にしない。業務処理の層のテストはすべて偽の口（`FakeBusinessDataPorts`）を使う単体テストで、同じ対象の結合テストは `businessdata/web`・`businessdata/repository` の下にあり、別の PCL で扱う。）

## 表の目次

1. 構造の決まり（businessdata の境界） — 11 列
2. TableAccessResolver（権限の写しと名前の照合） — 19 列
3. BusinessDataProblemTypeCatalog（業務データの問題の種類） — 6 列
4. BusinessDataReadService（業務データの読み取りの判定の順と流れ） — 22 列
5. BusinessDataWriteService（対象DB に触れる前の判定） — 11 列
6. BusinessDataWriteService（対象DB の書き込みの結果） — 17 列
7. ReferenceLookup（定義の参照 `definitionReferences`） — 12 列
8. ReferenceLookup（参照先の検索 `search` とラベルの1件読み `label`） — 28 列
9. ReferenceLookup（保存の前の確かめの口 `check`・`countState`・`writeTargets`・`accessOf`） — 18 列
10. BusinessDataWriteService（保存の前の参照の段） — 25 列

## 重複候補の要約

重複が疑われる列の組は 16 組（うち同じ層で完全に同じか、片方が他方に含まれるもの 7 組、入口や経路が違い「まとめる候補」止まりのもの 9 組）。段3で、同じ層の 7 組のうち 4 組を消し（1 組は繰り返しを1回にした）、3 組を残した。段4で、問題の種類の表の3つのテスト（文言・共通の code を重ねない・ドメインの一覧と同じ）を、機能をまたいで同じ形の確かめとしてルートのパッケージの `ProblemTypeCatalogsTest` の businessdata の行にまとめた（列は消していない。表の変換メモを参照）。

3巡目 伏せ字（本体の型ごとの toString の上書きを外した）で、文字列の形を確かめていた表明を消した。`ReferenceLookupTest#resultTextHidesValues` をメソッドごと消して定義の参照の表から1列を外し、`#resultsHideValues` は `#labelReadIsFound` に名前を変えた。ほかは表明だけを消した（各表の変換メモ）。このときは 10 枚・189 列（前は 190 列。目次の列の数は、表の見出しの行で数え直した）。

3巡目 層の重なり（結合テストが同じ入力と結果を確かめる単体テストを消した）で、14 件・20 列を消した: `TableAccessResolverTest` の3件（`#writeNotConfigured`・`#noDsl`・`#noneTable`）、`BusinessDataWriteServiceTest` の3件（`#structuralRuleBeforePermission`・`#validationFailed`・`#notNull`）、`BusinessDataWriteReferenceTest` の4件（`#listsEveryRejection`・`#tooManyWithValue`・`#updateChecksOnlyChanged`・`#deleteNeverReads`）、`ReferenceLookupTest` の4件（`#viewReadsNothing`・`#readServiceMapsFailures`・`#labelReadIsFound`・`#writeTargetsInOrder`）。調べの報告で消す区分だった 61 件のうち、同じ入力と結果を表明する IT が無い 47 件（報告でクラスごと消す区分だった `TableAccessResolverTest` の7件、`BusinessDataReadServiceTest` の6件のすべて、`BusinessDataWriteServiceTest` の11件、`BusinessDataWriteReferenceTest` の10件、`ReferenceLookupTest` の13件）は残した。対応は各表の変換メモの「消した（3巡目 層の重なり）」「残した（3巡目 層の重なり）」に書いた。今は 10 枚の表・169 列（前は 189 列）。

段3の扱い:
- 消した: `BusinessDataProblemTypeCatalogTest#referencesAddNoCode`（`#codesAndStatuses` に含まれる。意図はコメントに移した）。
- 消した（繰り返しを1回にした）: `TableAccessResolverTest#namesOutsideTheDsl` の改行を含むテーブル名と null の名前の確かめを、別のメソッド `#lineBreakAndMissingNames` に分けた。
- 消した: `ReferenceLookupTest#readServiceMapsFailures` の VIEW の部分（`#viewReadsNothing` と同じ枝）。
- 消した: `ReferenceLookupTest#searchDeniedCasesReadNothing` の中の、READ の参照元カラムの2つの入力のうち REFERENCE の `ro_ref` の検索（LOOKUP の `team_pick` を READ にした方が決まりを見分ける）。
- 残した: `BusinessDataReadServiceTest#definitionChanged`（繋がらない口の場合）と `#unavailable`。後者は前者の確かめ（古い ID で定義の変化を立てない）を含まない。段4でまとめる候補。段4でも残した（まとめない）。IN（定義の識別が古いか、無いか）と OU（定義の変化の印か、503 と WARN か）が別の2つのテストで、どちらも他方に含まれない。データだけが違う同じ形のテストではない。
- 残した: `BusinessDataBoundaryArchitectureTest#onlyRowSqlExecutorCreatesStatements`（後半の規則）と `#statementsOnlyInTheAllowedOwners`、`#noTransactionsOnTheReadSide` と `#noTransactionsOnTheWriteSide`。機能の境界テストの規則で、`ArchitectureTest` の規則に含まれるものではないため（まとめる候補）。段4でも残した（まとめない）。段4では構造の検査（ArchUnit）に手を付けない。2巡目 段3で、依頼者の承認を得て `#onlyRowSqlExecutorCreatesStatements` の後半の規則を消した（`#statementsOnlyInTheAllowedOwners` に含まれる）。`#noTransactionsOnTheReadSide` と `#noTransactionsOnTheWriteSide` は変えていない。
- 残した（まとめない）: `ReferenceLookupTest#labelValueTypeByStatus` と `#boundariesAndDuplicates`（200 行と 201 行の同じ入力で、別の確認事項を見る）。段4の理由: 3つ目の参照先の行（ラベルの型と、重なる値）と確認事項が違い、どちらも他方に含まれない。1つにすると流れるケースの数が減る。

DSL なし・無いテーブル・NONE のテーブル、読み取りの口の状態（設定なし・繋がらない）、200・201 行の境目は、`TableAccessResolver`・`BusinessDataReadService`・`BusinessDataWriteService`・`ReferenceLookup` の入口ごとに繰り返し確かめている。入口ごとの写し替えの違いを見るため、消す候補ではなく、共通の部品の確かめを1か所に寄せる「まとめる候補」とした。

段4の扱い: 「まとめる候補」はすべて残した（まとめない）。入口ごとの確かめは入口が違い、どちらも他方に含まれない（データだけが違う同じ形のテストではない）。同じ入力で別の確認事項を見るテストは、1つにすると流れるケースの数が減る。構造の検査（ArchUnit）は段4では手を付けない。理由は各表の変換メモに「段4の理由」として書いた。

---

## 構造の決まり（businessdata の境界）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査するクラスの範囲]** | | | | | | | | | | | |
| IN | IN-1.1 | └ `businessdata` の全クラス（テストを除く本体） | ◯ | | ◯ | | | | | | | | |
| IN | IN-1.2 | └ `businessdata.repository` | | ◯ | | | | | | | | | |
| IN | IN-1.3 | └ アプリ全体（`cherry.mastersmith`） | | | | ◯ | ◯ | | | | | | |
| IN | IN-1.4 | └ 規則の自己検査用の部品（`StatementCallFixture`。`prepareCall`・`Statement.execute` を呼ぶ） | | | | | | ◯ | | | | | |
| IN | IN-1.5 | └ `businessdata` の web・domain・repository と `BusinessDataReadService`・`TableAccessResolver`（読み取りの側） | | | | | | | ◯ | | | | |
| IN | IN-1.6 | └ `businessdata` の web・domain・repository と `BusinessDataWriteService`（書き込みの側） | | | | | | | | ◯ | | | |
| IN | IN-1.7 | └ `audit` のクラス | | | | | | | | | ◯ | | ◯ |
| IN | IN-1.8 | └ `businessdata`・`audit` の外のクラス | | | | | | | | | | ◯ | |
| OU | OU-1 | **[依存の向き]** | | | | | | | | | | | |
| OU | OU-1.1 | └ 依存先は自分・targetdb の service と domain・role の service と domain・dsl の domain と service・common・許したライブラリだけ | ◯ | | | | | | | | | | |
| OU | OU-1.2 | └ `targetdb.service` に依存しない | | ◯ | | | | | | | | | |
| OU | OU-1.3 | └ `businessdata.domain` への依存が実際にある（規則の空振りでない） | | | | | | | | | ◯ | | |
| OU | OU-1.4 | └ `businessdata` に依存しない | | | | | | | | | | ◯ | |
| OU | OU-1.5 | └ `businessdata` の service・repository・web・直下に依存しない（domain だけ使う） | | | | | | | | | | | ◯ |
| OU | OU-2 | **[JDBC の文を作る・実行する所]** | | | | | | | | | | | |
| OU | OU-2.1 | └ 文を作る呼び出し元は `RowSqlExecutor` の search・detail・precheckUnique・insert・update・delete・inspectViolation の7つちょうど | | | ◯ | | | | | | | | |
| OU | OU-2.3 | └ 許す一覧の外のクラスは文を作らない・実行しない | | | | ◯ | | | | | | | |
| OU | OU-2.4 | └ 許す一覧のクラス名が実在する | | | | | ◯ | | | | | | |
| OU | OU-2.5 | └ 規則が `AssertionError` で失敗し、メッセージに部品の名前・`prepareCall`・`execute` を含む | | | | | | ◯ | | | | | |
| OU | OU-3 | **[トランザクションと JdbcTemplate]** | | | | | | | | | | | |
| OU | OU-3.1 | └ `@Transactional`・`TransactionTemplate`・`JdbcTemplate` に依存しない | | | | | | | ◯ | ◯ | | | |

### 2. 列とテストの対応表
- C01: `BusinessDataBoundaryArchitectureTest#allowedDependencies` [Arch] — 許す依存先だけに依存する
- C02: `BusinessDataBoundaryArchitectureTest#repositoryDoesNotUseTheLendingPort` [Arch] — repository は targetdb の貸し出しの口を使わない
- C03: `BusinessDataBoundaryArchitectureTest#onlyRowSqlExecutorCreatesStatements`（前半の呼び出し元の一覧。2巡目 段3で後半の規則を消し、この確かめだけになった） [Arch] — 規則が呼び出しを見分けていることの確かめ
- C05: `BusinessDataBoundaryArchitectureTest#statementsOnlyInTheAllowedOwners`（規則） [Arch]
- C06: `BusinessDataBoundaryArchitectureTest#statementsOnlyInTheAllowedOwners`（一覧の実在） [Arch]
- C07: `BusinessDataBoundaryArchitectureTest#ruleFindsCallsOutsideTheAllowedOwners` [Arch] — 規則の自己検査
- C08: `BusinessDataBoundaryArchitectureTest#noTransactionsOnTheReadSide` [Arch]
- C09: `BusinessDataBoundaryArchitectureTest#noTransactionsOnTheWriteSide` [Arch]
- C10: `BusinessDataBoundaryArchitectureTest#nobodyDependsOnBusinessDataButAuditOnTheDomain`（前半の依存の実在） [Arch]
- C11: 同上（中ほどの `businessdata`・`audit` の外の規則） [Arch]
- C12: 同上（後半の audit の規則） [Arch]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3、依頼者の承認による）: C04（`#onlyRowSqlExecutorCreatesStatements` の後半の `noClasses` の規則。businessdata の中で `RowSqlExecutor` の外のクラスは文を作らない・実行しない）。C05 は許す一覧の外のすべてのクラス（アプリ全体）を元にして同じ呼び出しの条件を禁じ、許す一覧のうち `businessdata` の中にあるのは `RowSqlExecutor` だけ（入れ子のクラスも名前が違うため一覧の外）のため、C04 が違反とする呼び出しはすべて C05 も違反とする。C04 だけに印のあった OU-2.2 の行は、C05 の OU-2.3 に含まれるため外した。C03（businessdata の中で文を作る呼び出し元が `RowSqlExecutor` の7つちょうど）は前半の確かめとして変えていない（前半の文も変えていない）。
- 残した（まとめない）: C08 と C09。web・domain・repository の3つのパッケージについては同じ規則を2回確かめている（違いは service のクラスだけ）。1つの規則の対象に3つの service のクラスを並べてまとめる候補。段4の理由: 段4では構造の検査（ArchUnit）に手を付けない。
- C03 の一覧は本体の変更（文を作るメソッドの追加）で書き換えが要る。意図した見える変更の仕組み。

---

## TableAccessResolver（権限の写しと名前の照合）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ `resolve`（利用者 ID とスキーマ・テーブル） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | |
| IN | IN-1.2 | └ `referenceView`（`resolve` が返した写しを使う） | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-1.3 | └ `referenceView`（DSL の無い写し） | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[写しと設定]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ DSL あり・スキーマ READ・一部カラムとテーブルが NONE | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-2.2 | └ 適用中の DSL が無い | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2.4 | └ 対象DB の製品が分からない | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3 | **[スキーマ・テーブルの名前]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ DSL にあり、主権限が READ のテーブル | ◯ | ◯ | ◯ | | | | | | | | | | ◯ | ◯ | | | | | |
| IN | IN-3.2 | └ DSL に無いテーブル | | | | ◯ | | | | | | | | | | | | ◯ | | | |
| IN | IN-3.3 | └ DSL に無いスキーマ | | | | | ◯ | | | | | | | | | | | | ◯ | | |
| IN | IN-3.4 | └ 大文字・小文字だけが違うスキーマ | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3.5 | └ 大文字・小文字だけが違うテーブル | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.6 | └ SQL の注入を含むテーブル名（二重引用符と文の区切り） | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.7 | └ SQL の注入を含むテーブル名（一重引用符と注釈） | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-3.8 | └ 引用符と区切りを含むスキーマ名 | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.9 | └ 改行を含むテーブル名 | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.10 | └ スキーマ・テーブルが null | | | | | | | | | | | | ◯ | | | | | | ◯ | |
| IN | IN-3.11 | └ 主権限が NONE のテーブル | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ `Resolved`（見え方を返す） | ◯ | ◯ | ◯ | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1.3 | └ `Rejected(TABLE_NOT_FOUND)` | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | |
| OU | OU-1.5 | └ `referenceView` が見え方を返す（テーブル名が一致） | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-1.6 | └ `referenceView` が空 | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[見え方の中身]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ NONE のカラムを除いたカラムだけを持つ | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ カラムの値の型を DSL の型から決める（製品が分からなくても絞る規則で決める） | ◯ | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-2.3 | └ 許す操作が一覧・詳細だけ（READ） | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.4 | └ 定義の ID（DSL のハッシュと作業ロール） | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.5 | └ 書き込みの設定あり（`writeConfigured` が true） | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.7 | └ 見えるカラムの書き込みの決まりと定義の項目を持ち、NONE のカラムは持たない | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.8 | └ 外部キーが空 | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.9 | └ 引用してよい名前は DSL のスキーマ・テーブル・カラムだけ（種類ごと） | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-3 | **[写しの取り方]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 写しを1回だけ取り、製品を1回問う | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-3.2 | └ `referenceView` は写しを取り直さない（同じ写しの使い回し） | | | | | | | | | | | | | | ◯ | | | | | |

### 2. 列とテストの対応表
- C01: `TableAccessResolverTest#buildsTheView` [Unit]
- C03: `TableAccessResolverTest#writeRulesAndDefinitionItems` [Unit]
- C04: `TableAccessResolverTest#knownIdentifiersByKind` [Unit]
- C06〜C12: `TableAccessResolverTest#namesOutsideTheDsl`（`@CsvSource` の7組。順に、無いテーブル・無いスキーマ・大文字のスキーマ・大文字のテーブル・二重引用符の注入・一重引用符の注入・引用符を含むスキーマ） [Unit]
- C13: `TableAccessResolverTest#lineBreakAndMissingNames`（改行を含むテーブル名） [Unit]
- C14: 同上（null の名前） [Unit]
- C15: `TableAccessResolverTest#unknownDatabase` [Unit]
- C17: `TableAccessResolverTest#referenceViewReusesTheSnapshot`（log の見え方・写しの使い回し） [Unit]（3巡目 伏せ字で、解決の結果の文字列に写しを出さないことの表明を消した）
- C18〜C21: 同上（順に、NONE のテーブル・DSL に無いテーブル・別のスキーマ・null のテーブル） [Unit]
- C22: 同上（DSL の無い写し） [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（3巡目 伏せ字）: C17 の、解決の結果の文字列に写し（`PermissionSnapshot`）を出さないことの表明（もとの OU-3.3）。本体の型ごとの toString の上書きを外したため。C17 は写しの使い回しと見え方（OU-1.5・3.2）が残る。
- 消した: C13・C14 の繰り返し。`namesOutsideTheDsl` の7組の中で毎回（計7回）同じ確かめをしていたため、別のメソッド `lineBreakAndMissingNames` に分けて1回にした（列は残し、確かめの回数を 14 回から 2 回にした。テストの件数は1件増える）。
- 残した（まとめない）: C06（無いテーブル）と C19（`referenceView` の無いテーブル）、C07 と C20（別のスキーマ）、C14 と C21（null）、C05 と C22（DSL が無い）、C16 と C18（NONE）は、入口が `resolve` と `referenceView` で違うため重複ではない（同じ照合の決まりを2つの口で確かめている）。照合の部品が共通なら、片方の口を代表にまとめる候補。[要確認: 2つの口が同じ照合の処理を通るか] 段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 消した（3巡目 層の重なり）: C02（`#writeNotConfigured`。書き込みの設定が無いと `writeConfigured` が false で、作成・更新を許さない）は `BusinessDataWriteNotConfiguredIT#notConfigured`（書き込みの資格情報の無いアプリで、書き込みの権限を持つ人の定義が `writeConfigured: false` で、`operations` に CREATE・UPDATE・DELETE を含まない）に、C05（`#noDsl`。適用中の DSL が無いと DSL_NOT_APPLIED）は `BusinessDataUnknownNamesIT#noDslIsRejected`（DSL を適用していないアプリで、定義・一覧・詳細の3本が 404 `BUSINESS_DSL_NOT_APPLIED`）に、C16（`#noneTable`。主権限 NONE のテーブルは ACCESS_DENIED）は `BusinessDataAuthorizationApiIT.Reads#authorization` の ONLY_THIS_NONE の行（そのテーブルだけ NONE の人の3本の API が 403 `ACCESS_DENIED`）に含まれる。それだけが ◯ を持っていた行 IN-2.3（書き込みの設定が無い）・OU-1.2（DSL_NOT_APPLIED）・OU-1.4（ACCESS_DENIED）・OU-2.6（書き込みの設定なしで作成・更新を許さない）も消した。上の「残した（まとめない）」の C05 と C22、C16 と C18 の組は、`resolve` の側を IT に任せ、`referenceView` の側（C22・C18）だけが単体に残る。
- 残した（3巡目 層の重なり）: 調べの報告でクラスごと消す区分だった `TableAccessResolverTest` のうち、次の7件は消さなかった。どれも、同じ入力と結果を表明する IT が無いため。
  - C01（`#buildsTheView`）: 写しを1回だけ取り、製品を1回だけ問うこと（`snapshotFor`・`product` の順と回数）。IT は内部DB の同時の最大と対象DB の貸し出しを数えるが、写しの回数は数えない。見え方の中身（NONE のカラムを除く・操作・`writeConfigured`）は `AbstractBusinessDataReadIT#definitionShape`・`AbstractBusinessDataWriteIT#definitionForWrites` も確かめる。
  - C03（`#writeRulesAndDefinitionItems`）: NONE のカラムが書き込みの決まりを持たないことと、外部キーが空であること。IT（`AbstractBusinessDataReadIT#definitionValidationItems`）は定義の検証の項目を見るが、この2つは表明しない。
  - C04（`#knownIdentifiersByKind`）: 引用してよい名前の一覧（種類ごと。NONE のテーブル・カラムを含む）。IT からは見えない。
  - C06〜C12（`#namesOutsideTheDsl`）: 大文字だけが違うスキーマ（C08）・テーブル（C09）の入力が IT に無い（`BusinessDataUnknownNamesIT` の大文字の名前は末尾の空白も違う）。
  - C13・C14（`#lineBreakAndMissingNames`）: null のスキーマ・テーブル（C14）を送る IT が無い（改行を含むテーブル名の C13 は `BusinessDataUnknownNamesIT` に同じ形の入力がある）。
  - C15（`#unknownDatabase`）: 対象DB の製品が分からない場合の入力が IT に無い。
  - C17〜C22（`#referenceViewReusesTheSnapshot`）: `referenceView` が写しを取り直さないこと（回数）。IT は写しの回数を数えない。

---

## BusinessDataProblemTypeCatalog（業務データの問題の種類）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** | | | | | | |
| IN | IN-1.1 | └ 一覧 `problemTypes()` の全件 | ◯ | ◯ | ◯ | | ◯ | |
| IN | IN-1.2 | └ `BUSINESS_ROW_OPERATION_NOT_ALLOWED` の定数 | | | | | | ◯ |
| IN | IN-1.3 | └ ドメインの `BusinessDataProblemTypes.all()` の全件 | | | | ◯ | | |
| IN | IN-1.4 | └ 共通とすべての機能のカタログを並べた登録簿（アプリの起動時と同じ一覧） | | ◯ | | | | |
| OU | OU-1 | **[code と状態コード]** | | | | | | |
| OU | OU-1.1 | └ 読み取りの8つ（404 が3つ・409 が3つ・503 が2つ）と書き込みの5つ（409）の code と状態コードの組がちょうど一致 | ◯ | | | | | |
| OU | OU-1.3 | └ 共通の code（`ACCESS_DENIED`・`VALIDATION_FAILED` を含む）とほかの機能の code・slug を重ねて定義しない（登録簿が例外にならず、各種類を code と slug で引ける） | | ◯ | | | | |
| OU | OU-1.4 | └ code と slug が重ならない | | | ◯ | | | |
| OU | OU-2 | **[文言]** | | | | | | |
| OU | OU-2.1 | └ 題と説明が日本語・英語とも空でない | | | | ◯ | | |
| OU | OU-2.2 | └ `BUSINESS_ROW_OPERATION_NOT_ALLOWED` のほかは解決の手引き（resolution）を日英で持ち、どの文言にも値の差し込みの印（`{`・`%s`・`@`）が無い | | | | ◯ | | |
| OU | OU-3 | **[ドメインの一覧との関係]** | | | | | | |
| OU | OU-3.1 | └ ドメインの `BusinessDataProblemTypes.all()` と同じ順・同じ要素 | | | | | ◯ | |
| OU | OU-3.2 | └ 解決の手引き（resolution）が null | | | | | | ◯ |

### 2. 列とテストの対応表
- C01: `BusinessDataProblemTypeCatalogTest#codesAndStatuses` [Unit]
- C02: `ProblemTypeCatalogsTest#registryCollectsItWithEveryOtherCatalog`（businessdata） [Unit]
- C03: `BusinessDataProblemTypeCatalogTest#noDuplicates` [Unit]
- C04: `ProblemTypeCatalogsTest#textsInBothLanguages`（businessdata） [Unit]
- C05: `ProblemTypeCatalogsTest#catalogReturnsTheDefinitions`（businessdata） [Unit]
- C06: `ProblemTypeCatalogsTest#textsInBothLanguages`（businessdata。resolution を持たない種類として渡す `BUSINESS_ROW_OPERATION_NOT_ALLOWED` の resolution） [Unit] — C04 と同じ行

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C07（`referencesAddNoCode`。件数13と状態コードごとの数。残す側は C01）。C01 の `Collectors.toMap`（code が重なると例外）と `containsExactlyInAnyOrderEntriesOf`（13組ちょうど）が成り立てば、C07 も必ず成り立つ。「参照で code を足さない」という意図は、C01 のコメントに移した。
- 残した（まとめない）: C03 の code の重なりは、C01 の `Collectors.toMap`（重なると例外）でも捕まる。slug の重なりは C03 だけのため、C03 は slug の確かめに絞れる（まとめる候補）。段4の理由: 表明を外して絞る形で、確かめる中身が減るため、共通の決まりのまとめ方に当たらない。
- C02 の `"VALIDATION_FAILED"` と `CommonProblemTypes.VALIDATION_FAILED.code()` は同じ値を2回並べている可能性がある。[要確認: 共通の code の値が文字列と同じか] 段4で、C02 は名前を並べる形から、共通とすべての機能の一覧を集めた登録簿が例外にならない形に変わり、この要確認は無くなった。
- まとめた: 段4で、機能ごとに同じ形だった C02（共通の code を重ねない）・C04（文言）・C05（ドメインの一覧と同じ）と C06（resolution が null）を、ルートのパッケージの `ProblemTypeCatalogsTest` の3つの表（`@ParameterizedTest`。access・auth・businessdata・group・role・user・useradmin の一覧を引数の組にした）の businessdata の行にまとめた。C04 と C06 は同じ行（文言の表）で、解決の手引きを持たない種類を引数の組に入れて確かめる。C04 には、ほかの機能が持っていた確かめ（ほかの種類の resolution の日英・値の差し込みの印が無い（OU-2.2））が加わり、C02 は共通の2つの code の名前を並べる形から、アプリの起動時と同じすべての一覧を集めた登録簿で確かめる形になった。流れるケースの数は変わらない（3つのテストが3つの表の行になった）。code と状態コードの組（C01）と、業務データの一覧の中の重なり（C03）は `BusinessDataProblemTypeCatalogTest` に残した。

---

## BusinessDataReadService（業務データの読み取りの判定の順と流れ）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 一覧の検索 `search` | ◯ | ◯ | ◯ | ◯ | | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | |
| IN | IN-1.2 | └ 詳細 `get` | | | | | ◯ | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ 定義 `definition`（見る目的） | | | | | | | ◯ | ◯ | | | | | | | | | | | | | | |
| IN | IN-2 | **[DSL とテーブル]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 適用中の DSL が無い | ◯ | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ DSL に無いテーブル | | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 主権限が NONE のテーブル | | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ 主キーの無いテーブル | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-2.5 | └ 主キーのある見えるテーブル | | | | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[要求の定義の ID]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 指定なし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 今の定義と同じ | | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 古い定義（ハッシュが違う） | | | | | | | ◯ | | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | |
| IN | IN-4 | **[入力]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 型に合う検索の条件 | | | | | | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | |
| IN | IN-4.2 | └ 型に合わない検索の条件（数のカラムに文字） | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-4.3 | └ 型に合う主キー | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-4.4 | └ 型に合わない主キー | | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-4.5 | └ 主キーでない名前のキー | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-5 | **[対象DB の口と行の SQL の結果]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ 読み取りの口の設定が無い | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-5.2 | └ 読み取りの口に繋がらない | | | | | | | | | | ◯ | | ◯ | | | | | | | | | | |
| IN | IN-5.3 | └ 行の SQL が見つかった（検索は総数あり・詳細は1行） | | | | | | ◯ | | | | | | | | | | | | | | | ◯ | |
| IN | IN-5.4 | └ 行の SQL の失敗 TIMEOUT | | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-5.5 | └ 行の SQL の失敗 UNAVAILABLE | | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-5.6 | └ 行の SQL の失敗 MISMATCH | | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-5.7 | └ 行の SQL の失敗 READ_CONVERSION | | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-5.8 | └ 行の SQL の失敗 INVALID_VALUE | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-5.9 | └ 行の SQL の失敗 UNEXPECTED | | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-5.10 | └ 詳細が0行 | | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-5.11 | └ 詳細が複数行 | | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 拒否 DSL_NOT_APPLIED | ◯ | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 拒否 TABLE_NOT_FOUND | | ◯ | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ 拒否 ACCESS_DENIED | | | ◯ | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ 拒否 VALIDATION_FAILED | | | | ◯ | | | | | ◯ | | | | | | | | ◯ | | | | | ◯ |
| OU | OU-1.5 | └ 拒否 ROW_OPERATION_NOT_ALLOWED | | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-1.6 | └ 拒否 TARGET_DB_UNAVAILABLE | | | | | | | | | | ◯ | ◯ | ◯ | | ◯ | | | | | | | | |
| OU | OU-1.7 | └ 拒否 TARGET_DB_TIMEOUT | | | | | | | | | | | | | ◯ | | | | | | | | | |
| OU | OU-1.8 | └ 拒否 TARGET_DB_MISMATCH | | | | | | | | | | | | | | | ◯ | ◯ | | | | | | |
| OU | OU-1.9 | └ 拒否 ROW_NOT_FOUND | | | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-1.10 | └ 拒否 ROW_NOT_UNIQUE | | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-1.11 | └ 検索の結果（総数・1ページ目・20件・定義の変化なし） | | | | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.12 | └ 詳細の結果（見え方・行・定義の変化なし） | | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-1.13 | └ 定義の結果 | | | | | | | ◯ | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.14 | └ `BusinessDataUnexpectedException`（メッセージと原因が null） | | | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-2 | **[定義の変化の印 `definitionChanged`]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ true | | | | | | | ◯ | | ◯ | | | | | | | | ◯ | | | | | |
| OU | OU-2.2 | └ false | | | | | | ◯ | | ◯ | | ◯ | | | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | |
| OU | OU-3 | **[項目の誤り]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 型に合わないカラムに INVALID_VALUE の1件 | | | | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-3.2 | └ 項目の誤りが空 | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | |
| OU | OU-4 | **[対象DB に触れたか・呼び出しの順]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 読み取りの口と行の SQL を呼ばない | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-4.2 | └ 写しを1回・製品・読み取りの口（一覧の目的）・検索の順で呼ぶ | | | | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-4.3 | └ 検索の条件が行の SQL に渡る（カラム1件） | | | | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-4.4 | └ 定義は対象DB を読まない（一連の流れで読み取りの口は1回だけ） | | | | | | | ◯ | ◯ | | | | | | | | | | | | | | |
| OU | OU-4.5 | └ 詳細の目的で読み取りの口と詳細の SQL を呼ぶ | | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-5 | **[ログ]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-5.1 | └ WARN を1件、例外の添付なし、キーは purpose・reason・sqlState・vendorCode・exceptionClass だけ、reason が理由の名前 | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | |
| OU | OU-5.2 | └ ログの文とキー・値に検索の値とテーブル名を含まない | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | |

### 2. 列とテストの対応表
- C01〜C04: `BusinessDataReadServiceTest#judgementOrder`（`@CsvSource` の4組。DSL なし・無いテーブル・NONE のテーブル・入力の誤り） [Unit] — 先に当たる拒否が勝ち、対象DB に触れない
- C05: `BusinessDataReadServiceTest#detailNotAllowedBeforeTheKey` [Unit]
- C06: `BusinessDataReadServiceTest#snapshotOnceAndFirst` [Unit]
- C07〜C10: `BusinessDataReadServiceTest#definitionChanged`（1つのメソッドの中の4つの独立の入力。定義の古い ID・定義の今の ID・検索の入力の誤りと古い ID・検索の繋がらないと古い ID）。OU-4.4 はメソッド全体の流れで確かめているため C07・C08 に付けた [Unit]
- C11・C12: `BusinessDataReadServiceTest#unavailable`（ループの2つの場合。設定なし・繋がらない） [Unit]
- C13〜C17: `BusinessDataReadServiceTest#failures`（`@CsvSource` の5組） [Unit]
- C18: `BusinessDataReadServiceTest#unexpected` [Unit]
- C19〜C22: `BusinessDataReadServiceTest#detailOutcomes`（0行・複数行・見つかった・型に合わない主キー。行の SQL の結果を差し替えながら続けるが、各組は独立） [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 残した: C10 と C12。どちらも検索で読み取りの口に繋がらず TARGET_DB_UNAVAILABLE になるが、C10 は古い定義の ID で `definitionChanged` が false になることを、C12 は ID なしでログを確かめる。C12 は C10 の確かめを含まないため、消すには C10 の確かめを C12 に足す（まとめる）ことが要る。段4で扱う。
- 残した（まとめない）: C04 と C09。どちらも検索の型の誤りで VALIDATION_FAILED。C09 は古い ID と項目の誤りの中身を見るため C04 を含む。C04 は「判定の順」の表の最後の段として意味があるため、まとめる候補止まり。段4の理由: C04 は判定の順の表の最後の段として意味があり、C09 とは IN が違う。1つにすると流れるケースの数が減る。
- 重複候補: C01・C02・C03 は `TableAccessResolver` の表の C05・C06・C16 と同じ判定（DSL なし・無いテーブル・NONE）を業務処理の層から確かめる。こちらは「対象DB に触れない」を加えて確かめるため価値はある。
- 重複候補: C14（行の SQL の失敗 UNAVAILABLE）と C12（口に繋がらない）は結果が同じ 503 だが入力の経路が違うため重複ではない。
- C21 は `service.get` を同じ入力で2回呼び、2回目の結果の見え方で期待の値を組んでいる。見え方の中身そのものは確かめていない。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった `BusinessDataReadServiceTest` の6件（`#failures`・`#unexpected` 以外）は、どれも消さなかった。同じ入力と結果を表明する IT が無いため。
  - C01〜C04（`#judgementOrder`）: 型に合わない検索の値と、DSL なし・無いテーブル・NONE が重なったときに、決めた順で先の拒否が勝つこと。IT（`BusinessDataUnknownNamesIT`・`BusinessDataAuthorizationApiIT`）はそれぞれの拒否を単独で確かめ、重なった入力の順は表明しない。
  - C05（`#detailNotAllowedBeforeTheKey`）: 主キーの無い表に DSL に無いキーの名前を送ると、キーの確かめの前に ROW_OPERATION_NOT_ALLOWED になること。IT（`AbstractBusinessDataReadIT#detailRowCounts`）は表にあるカラムをキーに送る。
  - C06（`#snapshotOnceAndFirst`）: 写し・製品・読み取りの口・検索を呼ぶ順と回数と、page・size を省いたときの既定（1・20）。IT は page と size を必ず送る。
  - C07〜C10（`#definitionChanged`）: `definitionChanged` が false になる場合（今の ID・503）と、定義の API で true になる場合。IT（`BusinessDataRequestLimitIT#valueLength`）は検索の 400 で true になることだけを表明する。
  - C11・C12（`#unavailable`）: 設定なしの WARN（reason が NOT_CONFIGURED）と、1要求で WARN が1件であること。IT（`BusinessDataReadTimeoutIT.Reads#unavailableTargets`）は接続を拒む先の WARN が2件以上でキーが限られることを見るが、reason の値と設定なしの WARN は見ない。
  - C19〜C22（`#detailOutcomes`）: 詳細の読み取りの用途が DETAIL であることと、型に合わない主キーの値が 400 になること。IT は用途を見ず、型に合わない主キーの値の詳細を送らない。
- 上の「重複候補」の `TableAccessResolver` の表の C05・C16 は、3巡目 層の重なりで消した（IT に任せた。その表の変換メモ）。

---

## BusinessDataWriteService（対象DB に触れる前の判定）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | | |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | | | ◯ |
| IN | IN-1.2 | └ 更新 | | | | | | ◯ | ◯ | | | ◯ | |
| IN | IN-1.3 | └ 削除 | | | | | | | | | ◯ | | |
| IN | IN-2 | **[DSL・テーブル・定義の ID]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 適用中の DSL が無い | ◯ | | | | | | | | | | |
| IN | IN-2.2 | └ DSL に無いテーブル | | ◯ | | | | | | | | | |
| IN | IN-2.5 | └ 主キーのあるテーブル | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.6 | └ 要求の定義の ID が古い | | | | ◯ | | | | | | | |
| IN | IN-2.7 | └ 要求の定義の ID が無い | | | | | ◯ | | | | | | |
| IN | IN-3 | **[権限]** | | | | | | | | | | | |
| IN | IN-3.1 | └ 主権限 NONE | | | ◯ | | | | | | | | |
| IN | IN-3.2 | └ 主権限 READ | | | | | | ◯ | | | | ◯ | |
| IN | IN-3.3 | └ 主権限 FULL・作成と削除の権限あり | ◯ | ◯ | | ◯ | ◯ | | ◯ | | | | ◯ |
| IN | IN-3.5 | └ 主権限 FULL・作成と削除の権限なし | | | | | | | | ◯ | ◯ | | |
| IN | IN-3.6 | └ 主キーのカラムが NONE | | | | | | ◯ | ◯ | | | | |
| IN | IN-4 | **[書き込みの設定と入力]** | | | | | | | | | | | |
| IN | IN-4.1 | └ 書き込みの口の設定が無い | | | | | | | | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | |
| OU | OU-1.1 | └ 拒否 DSL_NOT_APPLIED | ◯ | | | | | | | | | | |
| OU | OU-1.2 | └ 拒否 TABLE_NOT_FOUND | | ◯ | | | | | | | | | |
| OU | OU-1.3 | └ 拒否 ACCESS_DENIED | | | ◯ | | | | | ◯ | ◯ | ◯ | |
| OU | OU-1.4 | └ 拒否 DEFINITION_CHANGED | | | | ◯ | ◯ | | | | | | |
| OU | OU-1.5 | └ 拒否 ROW_OPERATION_NOT_ALLOWED | | | | | | ◯ | ◯ | | | | |
| OU | OU-1.6 | └ 拒否 WRITE_NOT_CONFIGURED | | | | | | | | | | | ◯ |
| OU | OU-2 | **[対象DB と監査]** | | | | | | | | | | | |
| OU | OU-2.1 | └ 書き込みの口を借りない | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.2 | └ 出来事（監査）を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2.4 | └ 出来事を1件出し、主キーの detail が null | | | | | | | ◯ | | | | |

### 2. 列とテストの対応表
- C01〜C05: `BusinessDataWriteServiceTest#earlyRejections`（写しを替えながら独立の5つの入力。DSL なし・無いテーブル・NONE・古い ID・ID なし）。OU-2.1・OU-2.2 はメソッドの最後にまとめて確かめるため全列に付けた [Unit]
- C09・C10: `BusinessDataWriteServiceTest#structuralRuleOfUpdate`（READ の人・FULL の人） [Unit]
- C11〜C14: `BusinessDataWriteServiceTest#permissionThenWriteSetting`（作成の権限なし・削除の権限なし・READ の更新・権限ありで書き込みの設定なし）。OU-2.1・OU-2.2 は最後にまとめて確かめる [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C05 は入力が違う（古い ID と ID なし）ため重複ではない。
- 残した（まとめない）: C01〜C03 は `BusinessDataReadService` の表の C01〜C03（読み取りの側）と同じ判定を書き込みの側で確かめる。入口が違うため重複ではないが、共通の判定（`TableAccessResolver`）を通るため、`TableAccessResolver` の表の C05・C06・C16 も含めて3か所で同じ決まりを見ている。業務処理の層の側は「対象DB に触れない・監査しない」を足すため価値がある。まとめる候補止まり。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- C09 は主権限 READ で主キーが NONE のため、ROW_OPERATION_NOT_ALLOWED が ACCESS_DENIED より先に出ることを確かめている。C13（READ の更新で主キーは見える）と対になる。
- C10 では OU-2.1（口を借りない）は確かめていない。
- 消した（3巡目 層の重なり）: C06〜C08（`#structuralRuleBeforePermission`。ビューの作成と主キーの無いテーブルの削除は権限の判定より先に ROW_OPERATION_NOT_ALLOWED で、その操作の権限を持つ人だけ監査に残し、書き込みの口を借りない）は、`BusinessDataWriteAuditIT#keyRuleOnlyForHolders`（ビューの作成と主キーの無い表の更新・削除が 409 で、その操作の補助権限を持つ人だけ BUSINESS_ROW_OP_NOT_ALLOWED を監査に残し、作成・削除の権限を持たない FULL の人のビューの作成と主キーの無い表の削除は残さない）・`BusinessDataWriteAuthorizationApiIT.Writes#orderOfChecks`（構造の決まりの 409 は 403 より先で、書き込みの口を借りない）・`AbstractBusinessDataWriteIT#structural` に含まれる。C07（FULL で作成の権限あり）は IT では READ で作成の権限ありの人だが、監査に残すかは作成の補助権限で決まる。C15（`#validationFailed`。DSL に無いカラムの値は 400 でカラム名なしの NOT_ALLOWED、口を借りず監査しない）は、`AbstractBusinessDataWriteIT#injectionInNames`（作成で DSL に無いカラムの名前が 400 でカラム名なしの NOT_ALLOWED）・`BusinessDataWriteAuthorizationApiIT.Writes#idorAndMassAssignment`（更新で DSL に無いカラムが同じ誤りになり、書き込みの口を借りない）・`BusinessDataWriteAuditIT#notRecorded`（400 は監査に残さない）に含まれる。それだけが ◯ を持っていた行 IN-2.3（ビュー）・IN-2.4（主キーの無いテーブル）・IN-3.4（FULL・作成あり・削除なし）・IN-4.2（DSL に無いカラムの値）・OU-1.7（VALIDATION_FAILED のカラム名なしの NOT_ALLOWED）・OU-2.3（出来事を1件出し、理由が BUSINESS_ROW_OP_NOT_ALLOWED）も消した。消したメソッドだけが使っていたテストの DSL のビュー（`show`）と主キーの無いテーブル（`log`）も外した。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の3件は消さなかった。
  - C01〜C05（`#earlyRejections`）: 書き込みで適用中の DSL が無い場合（C01）を表明する IT が無い（DSL を適用していないアプリの IT は読み取りの3本だけ）。
  - C09・C10（`#structuralRuleOfUpdate`）: 主キーのカラムが NONE の人の更新の入力が IT に無い（IT の構造の決まりは主キーの無いテーブルで確かめる）。
  - C11〜C14（`#permissionThenWriteSetting`）: 主権限 FULL で作成・削除の補助権限が無く書き込みの設定も無い人の 403（C11・C12）と、READ の更新の 403（C13）が、設定なしの 409 より先であること。IT（`BusinessDataWriteNotConfiguredIT#notConfigured`）は READ の人の作成の 403 と、権限を持つ人の作成・削除の 409 を見る。
- 上の「残した（まとめない）」の `TableAccessResolver` の表の C05・C16 は、3巡目 層の重なりで消した（IT に任せた）。

---

## BusinessDataWriteService（対象DB の書き込みの結果）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 作成 | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 更新 | | ◯ | | ◯ | | | | | | | ◯ | ◯ | | ◯ | | | |
| IN | IN-1.3 | └ 削除 | | | ◯ | | | | | | | | | | ◯ | | | | |
| IN | IN-2 | **[権限]** | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 主権限 FULL・作成と削除の権限あり | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-2.2 | └ 同上で主キーのカラムが NONE（詳細を見られない） | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-3 | **[行の SQL の結果]** | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 作成の成功（主キーが返る） | ◯ | | | | | | | | | | | | | | | | ◯ |
| IN | IN-3.2 | └ 更新・削除の行数 0 | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 更新・削除の行数 2 | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.4 | └ 更新の行数 1 | | | | ◯ | | | | | | | ◯ | ◯ | | | | | |
| IN | IN-3.5 | └ 書く前の一意の確かめで重なり | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.6 | └ 挿入が参照の違反・調べると当たるカラムあり | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.7 | └ 挿入が一意の違反・調べても当たるカラムなし | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-3.8 | └ 挿入が一意の違反・調べる SQL が拒否 | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.9 | └ 挿入の違反の後、セーブポイントへの戻しで接続が止まる | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.10 | └ 挿入の違反の後、戻しが失敗（接続は生きている） | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-3.11 | └ 確定（コミット）の失敗（既定の失敗） | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3.12 | └ 確定の失敗が遅延の制約の違反（23503） | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3.13 | └ 書き込みの口に繋がらない（借りる段） | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-3.14 | └ 更新が競り合い（CONFLICT） | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-3.16 | └ 挿入の結果の読み取りで想定外の失敗 | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3.17 | └ 作業の段で想定外の失敗（数の変換など） | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 作成済み（定義の ID と主キー） | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 作成済みだが主キーを返さない | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1.3 | └ 書き込み済み（定義の ID） | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.4 | └ 拒否 ROW_NOT_FOUND | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.5 | └ 拒否 ROW_NOT_UNIQUE | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.6 | └ 拒否 DUPLICATE_VALUE（重なるカラムの名前つき） | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-1.7 | └ 拒否 DUPLICATE_VALUE（カラム名なし） | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-1.8 | └ 拒否 REFERENCE_NOT_FOUND（当たるカラムの名前つき） | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.9 | └ 拒否 SAVE_REJECTED | | | | | | | | ◯ | | ◯ | | ◯ | | | | | |
| OU | OU-1.11 | └ 拒否 TARGET_DB_UNAVAILABLE | | | | | | | | | ◯ | | | | ◯ | ◯ | | | |
| OU | OU-1.12 | └ 拒否 TARGET_DB_TIMEOUT | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1.13 | └ `BusinessDataUnexpectedException`（メッセージなし） | | | | | | | | | | | | | | | ◯ | ◯ | |
| OU | OU-2 | **[呼び出しと確定・戻し]** | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 写し・製品・書き込みの口・一意の確かめ・挿入・出来事の順で呼ぶ | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ 書き込みの口の答えが Commit | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ 書き込みの口の答えが Rollback | | ◯ | ◯ | | | | | | | | | | | ◯ | | | |
| OU | OU-2.4 | └ 削除は事前の問い合わせをせず書き込みの口から削除へ進む | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-2.5 | └ 挿入を呼ばない | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.6 | └ 挿入・違反の調べ・出来事の順で、書き込みの口は1回だけ、答えはセーブポイントへ戻して調べる | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-3 | **[監査の出来事]** | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 1件・結果 SUCCESS | ◯ | | | ◯ | | | | | | | | | | | | | |
| OU | OU-3.2 | └ 作業ロール・主キーの detail・時計の時刻を持つ | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-3.3 | └ 1件・理由 BUSINESS_ROW_NOT_FOUND・detail に主キー | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-3.4 | └ 1件・理由 BUSINESS_DUPLICATE_VALUE・detail が null（作成の失敗は主キーが決まらない） | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-3.5 | └ 1件・結果 UNKNOWN | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-3.6 | └ 1件・結果 FAILURE | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-3.7 | └ 1件・理由 BUSINESS_TARGET_DB_UNAVAILABLE | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-3.8 | └ 出さない | | | | | | | | | | | | | | | ◯ | ◯ | |
| OU | OU-3.9 | └ 1件・detail に主キーを残す | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-4 | **[ログ]** | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 出さない | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-4.2 | └ WARN を1件、例外の添付なし、キーは purpose・stage・reason・sqlState・vendorCode・exceptionClass だけ（WRITE・BORROW・UNAVAILABLE） | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-4.3 | └ reason が CONFLICT | | | | | | | | | | | | | | ◯ | | | |

### 2. 列とテストの対応表
- C01: `BusinessDataWriteServiceTest#createSucceeds` [Unit]
- C02〜C04: `BusinessDataWriteServiceTest#rowCounts`（更新の0行・削除の2行・更新の1行。答えの Rollback の2件と削除の呼び出しの順はメソッドの途中でまとめて確かめるため C02・C03 に付けた） [Unit]
- C05: `BusinessDataWriteServiceTest#precheckDuplicate` [Unit]
- C06・C07: `BusinessDataWriteServiceTest#violationIsInspected`（参照の違反・一意の違反） [Unit]
- C08〜C10: `BusinessDataWriteServiceTest#inspectionFailures`（調べる SQL の拒否・戻しで接続が止まる・戻しの失敗） [Unit]
- C11・C12: `BusinessDataWriteServiceTest#commitFailures` [Unit]
- C13: `BusinessDataWriteServiceTest#unavailableLogsOnce` [Unit]
- C14: `BusinessDataWriteServiceTest#conflict` [Unit]
- C16・C17: `BusinessDataWriteServiceTest#unexpectedFailures`（OU-3.8 は最後にまとめて確かめる） [Unit]
- C18: `BusinessDataWriteServiceTest#createdKeyHiddenWithoutDetail` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ層で完全に同じ IN・OU の組は見つからなかった。C13 と C14 は結果が同じ 503 だが原因（借りる段・競り合い）とログの理由が違う。
- C08〜C10 では監査の出来事を確かめていない。C06・C07・C15 も監査の出来事を確かめていない（C06 は呼び出しの順に「event」を含む）。[要確認: 違反の調べの失敗で監査の結果が何になるか]
- C11 の確定の失敗の既定の値は `FakeBusinessDataPorts` の既定に頼る。[要確認: 既定の失敗の段と診断の値]
- 一意の確かめ（C05）・違反の調べ（C06〜C10）の参照先との組み合わせは `BusinessDataWriteReferenceTest` の表でも扱う。
- 消した（3巡目 層の重なり）: C15（`#notNull`。作成の NOT NULL の違反は SAVE_REJECTED でカラム名なしの NOT_EDITABLE_NOT_NULL）は `AbstractBusinessDataWriteIT#notNull`（入力できないカラムの NOT NULL の作成が 409 `BUSINESS_SAVE_REJECTED` でカラム名なしの NOT_EDITABLE_NOT_NULL、行を足さない）に含まれる。それだけが ◯ を持っていた行 IN-3.15（挿入が NOT NULL の違反）・OU-1.10 も消した。上の「C06・C07・C15 も監査の出来事を確かめていない」の C15 は、この列。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の8件は消さなかった。IT が同じ結果を表明していないため。
  - C01（`#createSucceeds`）: 出来事の時刻が注入した時計の時刻であることと、写し・製品・書き込みの口・一意の確かめ・挿入・出来事を呼ぶ順。IT（`BusinessDataWriteAuditIT#successes`）は結果・作業ロール・主キーの detail を見るが、時刻と順は見ない。
  - C02〜C04（`#rowCounts`）: 行の無い更新の監査の detail に主キーを残すこと。IT（`BusinessDataWriteAuditIT#recordedFailures`）は理由だけを見る。
  - C05（`#precheckDuplicate`）: 書く前の一意の確かめで重なったときに、ログを出さず、挿入を呼ばず、監査の detail が null であること。
  - C06・C07（`#violationIsInspected`）: 調べても当たるカラムが無い一意の違反が、カラム名なしの DUPLICATE になる場合（C07）。IT（`AbstractBusinessDataWriteIT#duplicates`）はカラム名つきだけを見る。
  - C11・C12（`#commitFailures`）: 確定の時の遅延の制約の違反が SAVE_REJECTED で、監査が FAILURE になる場合（C12）の IT が無い（C11 の確定の時間切れと監査の UNKNOWN は `BusinessDataWriteTimeoutIT.Writes` の COMMIT の段が確かめる）。
  - C13（`#unavailableLogsOnce`）: WARN が1件で、purpose・stage・reason の値（WRITE・BORROW・UNAVAILABLE）であることと、監査の理由 BUSINESS_TARGET_DB_UNAVAILABLE。IT（`BusinessDataWriteTimeoutIT.Writes#unavailableTargets`）は WARN が1件以上でキーが限られることだけを見る。
  - C14（`#conflict`）: 競り合いのログの reason が CONFLICT であること。IT（`AbstractBusinessDataWriteIT#conflicts`）は 503 と書かれないことを見る。
  - C18（`#createdKeyHiddenWithoutDetail`）: 主キーのカラムが NONE の人の作成の入力が IT に無い。

---

## ReferenceLookup（定義の参照 `definitionReferences`）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口と目的]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 同 CREATE | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.3 | └ 同 UPDATE |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[参照元と参照先の権限]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 参照元 orders（REFERENCE・LOOKUP・同じ参照先を2つのカラムが参照・NONE の参照先・READ の参照元カラムを含む） | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 参照元 events（ラベルが時差つき日時の REFERENCE と LOOKUP） |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 読める REFERENCE の参照先が1つも無い（参照先のテーブル・値のカラムが NONE） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[参照先の行]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 数行（空の参照先を含む） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 1つ目の参照先が 200 行、2つ目が 201 行 |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 値が大文字・小文字・後ろの空白だけ違う行と、同じ値の行 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4 | **[対象DB の口と行の SQL の失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 1つ目の参照先で TIMEOUT |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.2 | └ 2つ目の読みの後に時間の予算（約10秒）を使い切る |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.3 | └ 参照の読みの合計の上限が 2.3 秒 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.4 | └ 読み取りの口の設定が無い |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.5 | └ 読み取りの口に繋がらない |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.6 | └ 読み取りの変換の失敗（READ_CONVERSION）・MISMATCH |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.7 | └ 想定外の失敗（UNEXPECTED） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 参照の項目を DSL の順に、REFERENCE・LOOKUP のカラムすべてについて作る | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 同じ参照先のカラムは同じ選択肢 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空の参照先は AVAILABLE で選択肢なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ LOOKUP はピッカーを持つ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ NONE の参照先・入力できない（READ）参照元カラムは NO_PERMISSION | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 200 行は AVAILABLE（200 の選択肢）、201 行は TOO_MANY |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 同じ値は最初のラベルだけ残し、大文字・小文字・空白の違いは別の値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ ラベルの値の型: AVAILABLE の REFERENCE と LOOKUP は STRING、TOO_MANY・NO_PERMISSION は null |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ ラベルの値の型: 時差つき日時のラベルは両方の種類で DATETIME_TZ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ 失敗 TIMEOUT |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.12 | └ 失敗 UNAVAILABLE |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.13 | └ 失敗 MISMATCH |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.14 | └ `BusinessDataUnexpectedException` |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[借りる回数と文]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 借りない・行の SQL を流さない |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2.2 | └ 1回だけ借り、参照先ごとに1回だけ読む（同じ参照先は1回） | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 選択肢の読みの行の上限が 201（`OPTION_ROWS`） | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 写しは1回だけ取る | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 失敗の後の残りを読まない |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ 文ごとの時間の上限: 残り時間の切り上げに狭める（5・5、3・3・3） |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3 | **[ログと文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ WARN を1件、例外の添付なし、キーは purpose・reason・sqlState・vendorCode・exceptionClass・budgetExceeded、テーブル名と値を含まない、budgetExceeded が false |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ WARN を1件、budgetExceeded が true、sqlState を含まない |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ ログを1件出す |  |  |  |  |  |  |  |  |  | ◯ |  |  |

### 2. 列とテストの対応表
- C02: `ReferenceLookupTest#createReadsEachTargetOnce` [Unit]
- C03: `ReferenceLookupTest#labelValueTypeByStatus` [Unit]
- C04: `ReferenceLookupTest#timeLabelValueType` [Unit]
- C05: `ReferenceLookupTest#noReferenceNoBorrow` [Unit]
- C06: `ReferenceLookupTest#boundariesAndDuplicates` [Unit]
- C07: `ReferenceLookupTest#failureStopsTheRest` [Unit]
- C08: `ReferenceLookupTest#deadlineStopsTheThirdRead` [Unit] — 注入した時計を読みのたびに進める
- C09: `ReferenceLookupTest#narrowsTheStatementLimit` [Unit]
- C10・C11: `ReferenceLookupTest#unavailable`（設定なし・繋がらない。OU-2.1 は最後にまとめて確かめる） [Unit]
- C12・C13: `ReferenceLookupTest#mismatchAndUnexpected` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C15（`readServiceMapsFailures` の VIEW の部分。残す側は C01 と C19）。VIEW で読まないのは `ReferenceLookup#definitionReferences` の `!purpose.readsReferences()` の枝で、C01 が同じ枝を通り、読まないことと項目なしを確かめる。`BusinessDataReadService#definition` は目的で分けずに `Read` を `Found` に写すだけで、その枝は C19（UPDATE）が通る。読み取りの業務処理の表の C07・C08 も定義の VIEW を確かめる。テストの説明から「VIEW は前のまま」を外した。
- 残した（まとめない）: C03 と C06。どちらも 200 行と 201 行の境目を同じ入力で用意している。C03 はラベルの値の型、C06 は件数と TOO_MANY を見る。1つのテストにまとめる候補。段4の理由: 同じ入力で別の確認事項を見る2つのテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 消した（3巡目 伏せ字）: 本体の型ごとの toString の上書きを外したため、結果の文字列に値を出さないことの確かめ（もとの OU-3.4）を3か所とも消した。C14（`ReferenceLookupTest#resultTextHidesValues`。結果の文字列は項目の数だけでラベルの値を出さない）はメソッドごと消し（IN-3.4 の外に出してはならない値をラベルに含む行も外した）、C04（`#timeLabelValueType`）と C19（`#readServiceMapsFailures` の UPDATE の成功）は表明だけを消した。もとは「C14 を残し、ほかの2か所の文字列の確かめを外すまとめる候補」としていた。結果の値がログに出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT.BusinessData#referenceReads`（architecture.md の「アプリ全体の漏えいの防止」）が受け持つ。
- 重複候補: C10・C11 と `BusinessDataReadService` の表の C11・C12 は、同じ口の状態（設定なし・繋がらない）を、参照の読みと行の検索の別の経路で確かめる。経路が違うため重複ではない。
- C07 と C16 は同じ TIMEOUT の入力だが、C16 は写し替えた後の code を見るため層の役割が違う。
- 消した（3巡目 層の重なり）: C01（`#viewReadsNothing`。VIEW は参照の項目を作らず読まない）は `AbstractReferenceReadIT#viewIsUnchanged`（用途の省略と VIEW の定義で、どの参照の項目も null）と `BusinessDataConnectionUsageIT.References#connectionsPerDefinition` の src5・VIEW の行（対象DB の貸し出し 0・参照先の文 0）に含まれる。C16〜C19（`#readServiceMapsFailures`。読み取りの業務処理が参照の失敗を TIMEOUT・UNAVAILABLE・MISMATCH の code に写し、UPDATE の成功で参照の項目を渡す）は、`BusinessDataReadTimeoutIT.ReferenceReads` の `#slowTarget`（503 `BUSINESS_TARGET_DB_TIMEOUT`）・`#refusedTarget`（503 `BUSINESS_TARGET_DB_UNAVAILABLE`）・`#mismatch`（409 `BUSINESS_TARGET_DB_MISMATCH`）と、`BusinessDataConnectionUsageIT.References#connectionsPerDefinition` の src3・UPDATE の行（200 で参照先を読む）・`AbstractReferenceReadIT#noPermissionAndLookup`（定義に参照の項目が載る）に含まれる。`BusinessDataReadService#definition` は用途で分けずに `Read` を `Found` に写すだけのため、UPDATE と CREATE は同じ枝を通る。それだけが ◯ を持っていた行 IN-1.1・IN-1.5・IN-1.6・OU-1.1・OU-1.15〜OU-1.18 も消した。上の段3の行の「残す側は C01 と C19」の確かめと、「C07 と C16」の C16 の写し替えは、これらの IT が受け持つ。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の6件は消さなかった。
  - C03（`#labelValueTypeByStatus`）: TOO_MANY・NO_PERMISSION の参照の項目が `labelValueType` を持たないこと。IT（`BusinessDataConnectionUsageIT.References#labelValueTypeKeepsTheConnections`）は AVAILABLE の STRING だけを見る。
  - C04（`#timeLabelValueType`）: 時差つきの日時のラベルの列で DATETIME_TZ になること。IT が無い。
  - C05（`#noReferenceNoBorrow`）: 参照の項目がすべて読めないときに対象DB を借りないこと。IT で借りない src0 は参照の無い表。
  - C06（`#boundariesAndDuplicates`）: 末尾の空白だけが違う値を別の選択肢にすること。IT（`AbstractReferenceReadIT#duplicates`）は大文字と小文字の違いだけを見る。
  - C07（`#failureStopsTheRest`）: 失敗の後に残りの参照先を読まないことと、WARN のキーの順と値（budgetExceeded が false）。IT は WARN のキーの範囲だけを見る。
  - C09（`#narrowsTheStatementLimit`）: 残りの時間を切り上げた文の上限（2.3 秒で 3 秒）。IT（`BusinessDataReadTimeoutIT.ReferenceReads#narrowedByTheTotal`）は全体の上限 2 秒で切れることを見るため、切り上げを見分けない。


---

## ReferenceLookup（参照先の検索 `search` とラベルの1件読み `label`）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `search` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-1.2 | └ `label` |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  | ◯ |
| IN | IN-2 | **[DSL と参照元]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 適用中の DSL が無い |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ DSL に無い参照元テーブル | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 別のスキーマ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ DSL に無い参照元カラム |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 参照でないカラム |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ REFERENCE のカラムに検索を求める（検索は LOOKUP だけ） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 参照先のテーブルが NONE |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.8 | └ 参照元カラムが READ（FULL でない） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 読める LOOKUP のカラム |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |
| IN | IN-2.10 | └ 読める REFERENCE のカラム |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-3 | **[検索の条件・値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ LOOKUP の検索の項目に無い名前 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 大文字・小文字だけ違う検索の項目名 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 正しい項目と無い名前の項目の組 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ EQUALS の項目に型に合わない値 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 型に合わない値と、無い名前の項目の組 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 文字の CONTAINS と空の EQUALS（3ページ目） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 整数の EQUALS（1ページ目） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 大きなページ番号 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ ラベルの値が型に合う |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-3.10 | └ ラベルの値が型に合わない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.11 | └ 外に出してはならない値を条件・ラベルに使う |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[対象DB の行・失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 21 行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 20 行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 0 行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 同じ値の2行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ 1 行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.7 | └ READ_CONVERSION |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.8 | └ 読み取りの口に繋がらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.9 | └ 読み取りの口の設定が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.10 | └ UNEXPECTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Denied（403 と同じ応答） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ InvalidValue（項目名つき、400） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Found: 20 行・続きあり・ページ番号・行の値とラベルと一覧の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Found: 20 行・続きなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ Found: 空・続きなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ Found: 最初の1行（値とラベル） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ Failed TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.8 | └ Failed MISMATCH |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.9 | └ Failed UNAVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.10 | └ `BusinessDataUnexpectedException` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[借りる回数と文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 借りない・行の SQL を流さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 問い合わせを流さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 1回だけ借りて文を1つ、行の上限 21・開始の位置 40・件数を数えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 空の条件は使わない（条件1件、CONTAINS） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ EQUALS の値を型に直して渡す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ ラベルの読みは行の上限 1、条件は値のカラム |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[ログと文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ WARN を1件、REFERENCE・TIMEOUT・SQLSTATE を含み、値とテーブル名を含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |

### 2. 列とテストの対応表
- C01〜C06・C08〜C10: `ReferenceLookupTest#searchDeniedCasesReadNothing`（ループの9の問い合わせ。順に IN-2.2〜IN-2.7・IN-3.1〜IN-3.3） [Unit]
- C11・C12: 同上（参照元カラムを READ にした写しで `search` と `label`）。OU-2.1 はメソッドの最後にまとめて確かめる [Unit]
- C13・C14: `ReferenceLookupTest#noDslIsDenied` [Unit]
- C15・C16: `ReferenceLookupTest#equalsValueTypeIs400` [Unit]
- C17〜C19: `ReferenceLookupTest#searchPage`（21 行・20 行・0 行） [Unit]
- C20〜C24: `ReferenceLookupTest#labelRead`（REFERENCE・LOOKUP・行なし・型に合わない・NONE の参照先） [Unit]
- C25〜C29: `ReferenceLookupTest#searchFailures` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C07（orders の READ の参照元カラムで検索。残す側は C11）。どちらも `locateForApi` の「参照元カラムが FULL でない」の枝で Denied になる。C07 の参照元カラムは REFERENCE のため、FULL の判定が無くても「検索は LOOKUP だけ」で Denied になり、READ の決まりを見分けられない。LOOKUP のカラムを写しで READ にした C11 を残した。
- 残した（まとめない）: C28（`search` の設定なし）と C27（`label` の繋がらない）は口の状態が違う。`definitionReferences` の表の C10・C11 と合わせると、口の状態の写し替えを入口ごとに確かめている。写し替えが共通の処理ならまとめる候補。[要確認: 写し替えが共通か] 段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 重複候補: C13・C14（DSL なし）は `TableAccessResolver` の DSL なしと同じ判定を参照の口で確かめ、404 でなく Denied に写すことを見る。写し替えの違いを見るため価値がある。
- C06 と C24 は NONE の参照先を `search` と `label` で確かめる（入口が違う）。
- 直した（3巡目 伏せ字）: C30 は、結果の文字列に値とラベルを出さないことの表明（もとの OU-3.2）を消し、名前を `#labelReadIsFound` に変えた。残る表明は結果が Found であることだけのため、OU-1.6（最初の1行の値とラベル）の印を外して OU-1.11（結果の型だけ）に付け直した（もとの印は値とラベルを確かめていなかった）。IN-3.11（外に出してはならない値をラベルに使う）の印も、漏れの確かめが無くなったため外した（ラベルの値は今も同じ値を使う）。
- 重複候補（3巡目 伏せ字）: C30（REFERENCE のラベルの読みで1行 → Found の型だけ）は、C20（REFERENCE のラベルの読みで同じ値の2行 → 最初の1行の値とラベルまで言い切る）と行の数だけが違い、確かめる中身は C20 に含まれる。まとめる候補（C30 を消して C20 に任せる候補）。
- 消した（3巡目 層の重なり）: C30（`#labelReadIsFound`。REFERENCE のラベルの1件読みで行があれば Found）は `AbstractReferenceReadIT#labelShapes`（REFERENCE のさまざまな形の参照先のラベルの1件読みで、ラベルが返る）に含まれる。上の「重複候補（3巡目 伏せ字）」で C20 に任せる候補としたもの。それだけが ◯ を持っていた行 OU-1.11（Found の型だけ）も消した。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の4件は消さなかった。
  - C01〜C06・C08〜C12（`#searchDeniedCasesReadNothing`）: 大文字だけが違う条件のカラム（`Label`）の入力と、NONE の参照先を指すカラムの検索の入力が IT に無い。ほかの場合は `ReferenceSameResponseIT#every403IsTheSame` が、同じ 403 で対象DB を借りないことを確かめる。
  - C13・C14（`#noDslIsDenied`）: DSL が無いときの検索（C13）が IT に無い（`#every403IsTheSame` はラベルの1件読みだけ）。
  - C15・C16（`#equalsValueTypeIs400`）: 値の型の 400 で読み取りを借りないこと。IT（`ReferenceSameResponseIT#orderOfTheChecks`・`AbstractReferenceReadIT#equalsTypes`）は 400 と 403 の順を見るが、借りた数は見ない。
  - C20〜C24（`#labelRead`）: LOOKUP のラベルの1件読みが Found になる場合（C21）が IT に無い。


---

## ReferenceLookup（保存の前の確かめの口 `check`・`countState`・`writeTargets`・`accessOf`）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `check`（呼び出し側が借りた接続を渡す） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `countState`（呼び出し側が借りた接続を渡す） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ `accessOf` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[参照元カラム]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 参照でないカラム | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 参照先のテーブルが NONE |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2.3 | └ 文字の値の REFERENCE |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.4 | └ 小数の値の REFERENCE |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ LOOKUP |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 型に合わない値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 大文字・小文字・後ろの空白だけ違う行しか無い |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ ちょうど一致する行がある |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 小数の表記が違う同じ数（1.0 と 1） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 一致する行が 201 行目にだけある |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[参照先の行・失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 0 行 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 200 行 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.3 | └ 201 行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.4 | └ TIMEOUT |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ INVALID_VALUE（想定外の扱い） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ UNAVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[`check` の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ NotFoundOrDenied | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Found |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Failed（理由・SQLSTATE・予算を超えていない印を保つ） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ `BusinessDataUnexpectedException` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[`countState` の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ NoPermission |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ Available |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2.3 | └ TooMany |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ Failed（UNAVAILABLE） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[`writeTargets`・`accessOf` の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ AVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ NO_PERMISSION |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[借りる回数と文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 行の SQL を流さない | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |
| OU | OU-4.2 | └ 渡された接続を使う |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 行の上限 201 |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-4.4 | └ 一覧の列を読まない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ 条件を付けない（件数の確かめ） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-4.6 | └ 写しを取り直さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-4.7 | └ 自分では借りない |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-5 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ WARN を出さない（写す側が出す） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |

### 2. 列とテストの対応表
- C01〜C03: `ReferenceLookupTest#checkWithoutQuery`（参照でない・NONE の参照先・型に合わない。OU-4.1 は最後にまとめて確かめる） [Unit]
- C04〜C07: `ReferenceLookupTest#checkIsStrict`（OU-4.2〜OU-4.4・OU-4.7 は最後にまとめて確かめる。OU-4.4 は1つ目の文だけ） [Unit]
- C08〜C10: `ReferenceLookupTest#checkLimitsAndFailures` [Unit]
- C11〜C16: `ReferenceLookupTest#countState`（OU-4.1 は C11〜C13 の後に、OU-4.3・OU-4.5・OU-4.7 は最後にまとめて確かめる） [Unit]
- C18・C19: `ReferenceLookupTest#accessOfReadsNothing` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C14・C15（`countState` の 200・201 行）と `definitionReferences` の表の C03・C06（200・201 行）は同じ境目を別の口で確かめる。上限の判定が共通の部品なら、境目の確かめは1か所にまとめる候補。[要確認: 境目の判定が共通の部品か] 段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 重複候補: C02・C12・C19 は NONE の参照先を3つの口で確かめる。口ごとの写し替えの違いがあるため、消す候補にはしない。
- C08 は 201 行目を比べないことを確かめる（`check` の上限の境目）。
- 消した（3巡目 層の重なり）: C17（`#writeTargetsInOrder`。参照元の REFERENCE・LOOKUP のカラムを DSL の順に、種類と値のカラムつきで返し、読まない）は、保存の前の参照の段の IT に含まれる: `AbstractReferenceWriteIT#allRejections`（拒否した参照を DSL の順に並べる）・`#requiredGrid` の WS_REQ_PICK の行（必須の LOOKUP の値を確かめる）・`#createWithExistingValues`（参照の値を値のカラムで確かめて保存する）・`BusinessDataConnectionUsageIT.ReferenceWrites#createsBorrowAtMostOneRead`（参照の値の無い作成は読み取りを借りない）。それだけが ◯ を持っていた行 IN-1.3（`writeTargets`）・IN-2.6（参照元テーブル全体）・OU-3.1 も消した。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の3件は消さなかった。
  - C01〜C03（`#checkWithoutQuery`）: 参照でないカラム・読めない参照先・型に合わない値の check が、問い合わせずに NotFoundOrDenied になること。IT は check の問い合わせの数をこの入力で見ない。
  - C04〜C07（`#checkIsStrict`）: LOOKUP の check で値が無い場合（C07）が IT に無い（`AbstractReferenceReadIT#checkIsStrict` は REFERENCE だけ）。
  - C18・C19（`#accessOfReadsNothing`）: 写しを取り直さないこと（回数）。IT は写しの回数を数えない。


---

## BusinessDataWriteService（保存の前の参照の段）

### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 | C08 | C09 | C11 | C12 | C13 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 更新 |  |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2 | **[参照元テーブルと権限]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 参照のカラムが無いテーブル |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 同じ参照先を2つの必須カラムが参照し、NULL を許す参照も持つテーブル | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2.3 | └ 必須の LOOKUP と、読めない参照先を指す必須の参照を持つテーブル |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 同上で、参照先がすべて読める写し |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[本文の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 型に合わない値を含む | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 参照の値が無い・null |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 参照の値をすべて持つ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 必須の参照が空 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 読めない参照先の必須の参照に値あり |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 更新で値が変わる |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-3.8 | └ 更新で前の値が切り詰め（読めない印つき） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[参照先と対象DB の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 参照先に値がある（上限未満） |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 一部の値が参照先に無い |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 参照先の行数が上限（`OPTION_ROWS`） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 2つ目の check で TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ 時間の予算を使い切る（読みのたびに時計が進む） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ 読み取りの口に繋がらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.7 | └ 読み取りの口の設定が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.8 | └ check が MISMATCH |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.9 | └ 前の行の読みが UNAVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.10 | └ 前の行の読みが UNEXPECTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.11 | └ check が INVALID_VALUE（写さない理由） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.12 | └ 件数の読み（countState）が UNEXPECTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.13 | └ 読んだ行に値のカラムが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.14 | └ 前の行の読みで段の分からない想定外の例外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.15 | └ 前の行が無い |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.16 | └ 前の行が複数 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 作成済み |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 書き込み済み |  |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 拒否 VALIDATION_FAILED・型の誤り INVALID_VALUE の項目 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 拒否 VALIDATION_FAILED・必須の REQUIRED の項目（ほかの参照の拒否より先） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 項目の誤り: 使える必須の NOT_NULL と型の誤りだけを元の位置に残し、読めない必須の誤りを落とす |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 項目の誤り REFERENCE_NOT_FOUND（拒否された参照をすべて並べる） |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 拒否 REFERENCE_NOT_FOUND |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 項目の誤り NOT_EDITABLE_NOT_NULL（読めない・多すぎる必須の空） |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 拒否 ROW_NOT_FOUND |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 拒否 ROW_NOT_UNIQUE |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ 拒否 TARGET_DB_TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.12 | └ 拒否 TARGET_DB_UNAVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-1.13 | └ 拒否 TARGET_DB_MISMATCH |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.14 | └ `BusinessDataUnexpectedException` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.15 | └ 例外のメッセージと原因が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.16 | └ 項目の誤りが空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[参照の読み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み取りの口を借りない | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 前の行と参照先の SQL を流さない |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 読み取りの口を1回だけ借りる |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 同じ参照先の件数の読みは1回、check は値ごとに DSL の順 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ LOOKUP・読めない参照先の状態は問い合わせない |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.9 | └ 切り詰めた前の値は変わったものとして確かめる |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.10 | └ 前の行が無い・複数なら参照を確かめない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.11 | └ 失敗・予算切れの後の残りを流さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.12 | └ 文ごとの時間の上限が 5・5・4 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.13 | └ 読み取りを返してから書き込みを借りる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[書き込みと監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 書き込みの口を借りない | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.2 | └ 書き込みの口を1回借りる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 監査しない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.6 | └ 監査 BUSINESS_ROW_NOT_FOUND・BUSINESS_ROW_NOT_UNIQUE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ 監査 BUSINESS_TARGET_DB_TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ WARN 1件: 例外の添付なし・キー7つ・purpose REFERENCE・stage CHECK・reason TIMEOUT・budgetExceeded false・値とテーブル名なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ WARN 1件: budgetExceeded true・診断のキーなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ WARN 1件: stage BORROW・sqlState あり |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ WARN 1件: キーは purpose・stage・reason・budgetExceeded だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.6 | └ WARN 1件: stage PREVIOUS_ROW |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-4.7 | └ WARN 1件: reason UNEXPECTED・例外のクラス名あり・sqlState と vendorCode なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.8 | └ WARN 1件の想定外: stage CHECK・診断あり・値と名前なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.9 | └ WARN 1件の想定外: stage COUNT_STATE・診断あり・値と名前なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.10 | └ WARN 1件の想定外: stage CHECK・診断のキーなし・値と名前なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.11 | └ WARN 1件の想定外: stage UNKNOWN・診断のキーなし・値と名前なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

### 2. 列とテストの対応表
- C01: `BusinessDataWriteReferenceTest#inputErrorReadsNothing` [Unit]
- C02〜C04: `BusinessDataWriteReferenceTest#noReferenceNoBorrow`（参照の無いテーブルの作成・参照の無い更新・参照を null にする更新。OU-2.1・OU-2.2 は最後にまとめて確かめる） [Unit]
- C05: `BusinessDataWriteReferenceTest#createChecksInOrder` [Unit]
- C07: `BusinessDataWriteReferenceTest#noPermissionWithValue` [Unit]
- C08・C09: `BusinessDataWriteReferenceTest#deadEndEmpty`（読めない必須の空・多すぎる必須の空） [Unit]
- C11: `BusinessDataWriteReferenceTest#heldErrorBeatsRejection` [Unit]
- C12: `BusinessDataWriteReferenceTest#otherErrorDropsUnreadableHold` [Unit]
- C13: `BusinessDataWriteReferenceTest#requiredLookupBorrows` [Unit]
- C16: `BusinessDataWriteReferenceTest#truncatedPreviousIsChecked` [Unit]
- C17・C18: `BusinessDataWriteReferenceTest#missingRowFirst`（OU-2.10・OU-3.1・OU-3.6 は最後にまとめて確かめる） [Unit]
- C19: `BusinessDataWriteReferenceTest#failureStopsTheRest` [Unit]
- C20: `BusinessDataWriteReferenceTest#deadlineStopsTheThirdCheck` [Unit]
- C21・C22: `BusinessDataWriteReferenceTest#borrowFailures`（OU-2.2・OU-3.1 は最後にまとめて確かめる） [Unit]
- C23・C24: `BusinessDataWriteReferenceTest#mismatchAndPreviousRowFailure` [Unit]
- C25: `BusinessDataWriteReferenceTest#unexpectedPreviousRow` [Unit]
- C26: `BusinessDataWriteReferenceTest#invalidValueCheckFailureWarnsOnce` [Unit]
- C27: `BusinessDataWriteReferenceTest#unexpectedCountStateFailureWarnsOnce` [Unit]
- C28: `BusinessDataWriteReferenceTest#missingValueWarnsWithoutDiagnosis` [Unit]
- C29: `BusinessDataWriteReferenceTest#unexpectedWithoutKnownStageWarnsWithFixedStage` [Unit]

### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ層で完全に同じ IN・OU の組は見つからなかった。近いのは C25 と C29（どちらも前の行の読みの想定外。C25 は段 PREVIOUS_ROW、C29 は段の分からない例外で段 UNKNOWN）で、入力の経路が違う。
- 残した（まとめない）: C19（check の TIMEOUT と打ち切り）・C20（予算切れ）は `ReferenceLookup` の定義の参照の表の C07・C08 と同じ形（失敗で残りを流さない・予算切れで TIMEOUT・budgetExceeded の印）を、保存の前の段で確かめる。口が違い、時間の上限の値（5・5・4 と 5・5）も違うため重複ではないが、予算の計算が共通の部品なら、境目の確かめを1か所にまとめる候補。[要確認: 予算の計算の部品が共通か] 段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 重複候補: C21・C22 と `ReferenceLookup` の定義の参照の表の C10・C11、`BusinessDataReadService` の表の C11・C12 は、読み取りの口の状態（繋がらない・設定なし）を3つの入口で確かめる。書き込みの側では段 BORROW のログのキーの違いを見るため価値がある。
- 重複候補: C17・C18（前の行が無い・複数）は `BusinessDataWriteService` の書き込みの結果の表の C02・C03（更新・削除の行数 0・2）と結果の code と監査の理由が同じだが、前の行の読みと書き込みの行数という別の経路。
- C08・C10・C12・C13・C15 は拒否の code（`rejection()`）を確かめず、項目の誤りだけを見る。
- 消した（3巡目 層の重なり）: 次の4件（5列）と、それだけが ◯ を持っていた行 IN-1.3（削除）・IN-3.6（更新で前の値と同じ）・OU-2.6〜OU-2.8・OU-3.3・OU-3.4・OU-3.8・OU-4.1 を消した。
  - C06（`#listsEveryRejection`）は、`AbstractReferenceWriteIT#allRejections`（拒否した参照を DSL の順にすべて並べ、行を足さない）・`ReferenceWriteAuditIT#createRejection`（監査が1行で FAILURE・BUSINESS_REFERENCE_NOT_FOUND・detail が null で、診断の WARN を出さない）・`BusinessDataConnectionUsageIT.ReferenceWrites#updatesRejectionsAndDeletes`（拒否は書き込みを借りない）に含まれる。
  - C10（`#tooManyWithValue`）は、`AbstractReferenceWriteIT#requiredGrid` の WS_REQ_MANY・M00001 の行（多すぎる必須の参照に、参照先にある値を入れても 409 REFERENCE_NOT_FOUND）と `BusinessDataConnectionUsageIT.ReferenceWrites#sameTargetCountedOnce`（同じ多すぎる参照先を指す2つの必須の参照に値を入れると 409 で、check を流さず countState の文が1つ）に含まれる。
  - C14・C15（`#updateChecksOnlyChanged`）は、`AbstractReferenceWriteIT#updateChecksOnlyChanged`（値の変わらない参照は確かめず、変わった参照だけ確かめる）・`#sameValueOtherForm`（表記の違う同じ数は確かめない）・`ReferenceWriteAuditIT#updateRejection`（更新の拒否の監査の detail は参照元の主キーだけ）に含まれる。
  - C30（`#deleteNeverReads`）は、`BusinessDataConnectionUsageIT.ReferenceWrites#updatesRejectionsAndDeletes` の削除（200 で読み取りを借りない）に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の10件は消さなかった。同じ入力と結果を表明する IT が無いため。
  - C01（`#inputErrorReadsNothing`）: 入力の誤りの 400 で読み取り・書き込みを借りないこと。IT（`ReferenceWriteAuditIT#validationAndMismatch`）は 400 が監査と WARN に残らないことを見るが、借りた数は見ない。
  - C02〜C04（`#noReferenceNoBorrow`）: 参照を null にする更新（C04）で、前の行を読まず読み取りを借りないこと。IT（`#updatesRejectionsAndDeletes`）の参照の無い更新は、参照のカラムを送らない。
  - C05（`#createChecksInOrder`）: 共有の参照先の countState が AVAILABLE のときに1回で、check を DSL の順に3回流すこと（文の数と順）。IT は借りた数（`#createsBorrowAtMostOneRead`）と、TOO_MANY の countState の文の数（`#sameTargetCountedOnce`）だけを見る。
  - C07（`#noPermissionWithValue`）: 読めない必須の参照に値を入れたとき、確かめの問い合わせを流さず、LOOKUP の状態を問わないこと（文の種類と数）。IT（`#requiredGrid` の WS_REQ_HID・H1）は 409 だけを見る。
  - C08・C09（`#deadEndEmpty`）: REQUIRED の無い必須の参照項目が、読めない・多すぎるときの NOT_EDITABLE_NOT_NULL。IT の必須の参照項目（WS_REQ_HID・WS_REQ_MANY）はどれも REQUIRED を持つ。
  - C11（`#heldErrorBeatsRejection`）: 空の使える必須の参照の保留した 400 が、ほかの参照の拒否と重なっても勝つこと。IT の必須の格子は1つの参照だけを送る。
  - C12（`#otherErrorDropsUnreadableHold`）: BR3.6 の IT が無い。
  - C13（`#requiredLookupBorrows`）: 必須の LOOKUP の状態の文を流さないこと（文の種類と数）。
  - C16（`#truncatedPreviousIsChecked`）: BR2.5 の IT が無い。
  - C19（`#failureStopsTheRest`）: 監査の理由が BUSINESS_TARGET_DB_TIMEOUT であることと、WARN の budgetExceeded が false であること。IT（`BusinessDataWriteTimeoutIT.ReferenceWrites#timeoutStopsTheRest`・`#timeoutSavesNothing`）は 503・3つ目を流さないこと・書き込みを借りないこと・WARN の stage と reason を見るが、監査と budgetExceeded の値は見ない。
- 上の「C08・C10・C12・C13・C15 は拒否の code を確かめず」の C10・C15 は、3巡目 層の重なりで消した。

