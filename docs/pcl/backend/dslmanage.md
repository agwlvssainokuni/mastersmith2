# DSL の管理（dslmanage）のテストの PCL

`backend/src/test/java/cherry/mastersmith/dslmanage/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` と `generate/GenerateTestSupport.java` はテストの部品のため表にしません。`AbstractDefaultDslGeneratorIT` の確かめは、3つの子のクラスの列として表にします）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/dslmanage/DslManageBoundaryArchitectureTest.java` | Arch |
| `backend/src/test/java/cherry/mastersmith/dslmanage/DslManageGenerateBoundaryArchitectureTest.java` | Arch |
| `backend/src/test/java/cherry/mastersmith/dslmanage/domain/DslManageDomainTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/AbstractDefaultDslGeneratorIT.java` | IT-TC（抽象。3つの子のクラスで流す） |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/DefaultDslGeneratorMariadbIT.java` | IT-TC |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/DefaultDslGeneratorMysqlIT.java` | IT-TC |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/DefaultDslGeneratorPostgresIT.java` | IT-TC |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/DslGenerationPropertyTest.java` | Prop |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/DslTreeBuilderTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/DslYamlWriterTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/TargetSchemaDslGeneratorTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/generate/TypeCategoryMappingTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/postgres/PgDslFlowIT.java` | Pg-IT |
| `backend/src/test/java/cherry/mastersmith/dslmanage/repository/DslManageRepositoryIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/dslmanage/repository/DslPreviewPlaceConcurrencyIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/dslmanage/repository/DslPreviewStatementCountIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/dslmanage/service/DslErrorMessagesTest.java` | Unit（2巡目 段3で、`DslLifecycleTest` の文言の確かめ2本を移した） |
| `backend/src/test/java/cherry/mastersmith/dslmanage/service/DslLifecycleTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/service/DslReconcilerTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/service/DslStartupIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/dslmanage/service/DslStartupLoaderTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/service/DslSummaryAndDiffTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/service/UnreadableAppliedRevisionTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/web/DslAdminApiIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/dslmanage/web/DslConcurrencyIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/dslmanage/web/DslSubmitRejectionListenerTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/dslmanage/web/DslTargetDbIT.java` | IT-TC |

## 表の目次

- domain
  - DslContent（本文の持ち方と比較）
  - DslDownload（ダウンロードのファイル名）
  - プレビューの値（Summary・ColumnDiff・PreviewView の要素）
  - DslOperationEvent（操作の出来事）
  - DslErrorItem（応答の誤りの項目）
- generate
  - TypeCategoryMapping.categorize（型の分類）：MySQL・MariaDB の型
  - TypeCategoryMapping.categorize（型の分類）：PostgreSQL の型・長さの境界・大文字小文字・知らない型
  - TypeCategoryMapping.defaults（分類ごとの初期値）
  - DslTreeBuilder と DslYamlWriter（生成した DSL の全体の形）
  - DslTreeBuilder と DslYamlWriter（名前と表示名の書き出し：記号・改行・制御文字・長さ）
  - DslTreeBuilder（カラムの設定：検証・型の名前・部品・一覧・キー）
  - DslTreeBuilder（日時の小数の桁）
  - TargetSchemaDslGenerator.generate（既定の DSL の生成の口）
- DSL の操作（DslLifecycle と管理の API）
  - 既定の DSL の生成（generate・POST /preview/generate）
  - DSL の投入（submit・POST /preview）
  - プレビューの表示・ダウンロード・破棄（GET・DELETE /preview、GET /preview/download）
  - DSL の適用（apply・POST /apply）
  - 履歴からの戻し（restore・POST /history/{revisionId}/restore）
  - 状態・履歴・適用中のダウンロード（GET /status・/history・/applied/download）
- 権限（管理の API の 401・403・200）
  - 未認証の要求
  - 管理の権限の無い利用者の要求
  - 管理者の要求
- 文言・ログ・指標・重なり
  - DslErrorMessages（誤りの文言）
  - 操作のログと指標（DslOperationMetrics）
  - 重い処理の重なり（DSL_BUSY）
- プレビューの照合・要約・違い
  - DslReconciler（対象DB との照合の警告）
  - DslSummaryCalculator（プレビューの要約）
  - DslDiffCalculator（適用中との違い）
  - DslPreviewCache（解析したモデルの置き場）
- 起動のときの読み込み
  - DslStartupLoader（起動のときの適用中の DSL の読み込み）
  - UnreadableAppliedRevision（起動のときに読めなかった版の覚え）
- repository
  - DslPreviewRepository（プレビューの保存）
  - DslAppliedRevisionRepository（適用の履歴の保存）
  - 内部DB の移行（版 5・6）
- 内部DB を PostgreSQL にした結合テスト
  - DSL の投入と適用の代表の流れ（内部DB が PostgreSQL）
- 構造の検査
  - 構造の決まり（dslmanage と dslmanage.generate の境界）

## 重複候補の要約

各表の「重複候補」の記述は 66 件です（表をまたぐ組は両方の表から挙げたものを含みます。2巡目 段3で数え直し、3巡目 伏せ字で `DslSecretLeakIT` の表の2件を外した）。表は 36 枚、列は 356 列です（機能の境界の表にまとめたとき、構造の決まり（dslmanage と dslmanage.generate の境界）の表から2列（C01・C07）を外した。前は 358 列。3巡目 伏せ字で1枚と3列を消した。3巡目 層の重なりで 6 列を外した。前は 36 枚・364 列。下の「3巡目 層の重なりの扱い」）。目立つものは次のとおりです。

- `TypeCategoryMappingTest#categoriesOfTheThreeDatabases` の PostgreSQL の varchar・長さ 255 の行と `#boundaryOfTheLength` の 255 は、IN も OU も完全に同じ（同じクラス）。片方は消す候補。段3で `@CsvSource` の行を消した。
- `TargetSchemaDslGeneratorTest#emptySchema` と `DslTreeBuilderTest#emptySchema`、`TargetSchemaDslGeneratorTest#unknownTypes` と `DslTreeBuilderTest#initialSettings` の geometry は、同じ層（Unit）で同じ確かめ。生成の口の側を消す候補。段3で生成の口の側の2本を消した。あわせて、実際の対象DB の `AbstractDefaultDslGeneratorIT#emptySchema`（3つの製品）も消した（空の写しからの生成は製品に依らず、空のスキーマの読み取りは `AbstractSchemaQueriesIT#emptySchema` が製品ごとに確かめる）。
- `DslAdminApiIT#restoreNoLongerValid` と `#versionTwoRulesRejectSubmitAndRestore` の版 1 の戻しは、同じ層・同じクラスで同じ 422 UNSUPPORTED_VERSION。後者の版 1 の行を消す候補。段3では残した（同じ行の投入の側（版 1 の本文を API で投入して 422 UNSUPPORTED_VERSION）はほかの結合テストに無く、戻しの側だけを外すにはメソッドを分ける必要があるため、段4で扱う）。段4: `restoreNoLongerValid` の確かめを表の戻しに移して消した（下の「段4の扱い」）。
- `DslAdminApiIT#accessControl`・`#restoreAndAppliedDownloadAccessControl` の未認証・管理者でない利用者の 10 本は、`DslAccessControlIT` の 10 本の API の表に含まれる。段3で `DslAdminApiIT` の側の2本のメソッドを消した（権限の表の `DslAccessControlIT` は決まりで必要なため残した）。
- `DslLifecycleTest` と `DslAdminApiIT` は、操作ごとに同じ IN・OU の組が多い（例: `#noPreview` と `#discard` の 404、`#generateUnconfigured` と `#generateWithoutTargetDb`、`#applyUnreadablePreviewIs422` と `#unreadablePreviewShowAndApply`、`#restoreUnknownRevision` と `#restoreUnknown`）。IT は例外の変換と内部DB の状態を見るため価値があり、Unit の側を IT にまとめる候補（段3では残した）。段4: 残した（まとめない。下の「段4の扱い」）。2巡目 段3: Unit の側の 10 本を消した（下の「2巡目 段3の扱い」）。
- `DslManageRepositoryIT#deleteOlderThanNewest` と `DslAdminApiIT#historyLimit` は「履歴は 20 件まで」が重なる（どちらも IT）。API の側は 21 回の適用で時間がかかるため、件数の確かめをリポジトリにまとめる候補（段3では残した）。段4: 残した（まとめない。下の「段4の扱い」）。
- そのほか段3で消した小さいもの: `TypeCategoryMappingTest` の `@CsvSource` の tinyint(4) の行（`#tinyintOneNeedsTheFullColumnType` の tinyint(10) と同じ枝）と、`#unknownTypes` の interval（geometry などと同じ最後の枝）。
- 決まりで必要なテスト（3種類の対象DB の生成の IT-TC・権限の 401/403/200 の表・`DslSecretLeakIT`・性質ベースのテスト・Pg-IT・境界の構造の検査）は、消す候補ではなく「まとめる候補」として挙げています（`DslSecretLeakIT` は3巡目 伏せ字で消した。下の「3巡目 伏せ字の扱い」）。

段4の扱い（確かめる中身を減らさずに、同じ形のテストをまとめた）:
- まとめた: 権限の表のクラス `DslAccessControlIT` を、同じ文脈（`@AdminAccessSpringBootTest`）と同じ準備の `DslAdminApiIT` の組 `DslAdminApiIT$AccessControl`（`@Nested`）にまとめた。401・403・200 の行は全部残した。
- 消した: `DslAdminApiIT#restoreNoLongerValid`。言語ごとの文言・total・誤り1件・戻しの監査を出さないことの確かめを `#versionTwoRulesRejectSubmitAndRestore` の戻しの確かめに移した後、その版 1 の行に含まれる（同じ版を戻し、戻しの本体の同じ分岐を通る）。
- 残した: `DslAdminApiIT#otherLimitsAndAnonymous` の未認証の大きな投入（本文を読む前の 401。権限の表の小さな本文の 401 とは入力が違う）。`DslAdminApiIT` の直下に残る 401・403 はこれだけ。
- 残した（まとめない）: 上の `DslLifecycleTest` と `DslAdminApiIT`（Unit と IT）の組、`DslManageRepositoryIT#deleteOlderThanNewest` と `DslAdminApiIT#historyLimit`（どちらも IT だが、API の側の件数の確かめを消す形で、段4のまとめ方に当たらない。クラスの文脈も違う）、そのほかの小さい組。理由は各表の変換メモに書いた。
- 対象DB の3製品の生成（`DefaultDslGenerator*IT`）に、製品に依らないケースは残っていない（段3で空のスキーマの生成を消した。残る2本は製品ごとの問い合わせの順と型の写しを通る）。
- 補助の写しを寄せた: `DslTargetDbIT` の `appLog` を、対象DB の読み取りの口の結合テストと同じ写しだったため `targetdb/testsupport/TargetDbAppLog` に寄せた。
- 内部DB を PostgreSQL にした `PgDslFlowIT` は変えていない。

2巡目 段3の扱い（重なったテストを消す・まとめる）:
- 消した: `DslLifecycleTest` の 10 本（`#generateUnconfigured`・`#noPreview`・`#discard`・`#applyWithOtherPreview`・`#applyUnreadablePreviewIs422`・`#otherPreviewIdIs409BeforeReading`・`#restoreUnknownRevision`・`#restoreNoLongerValid`・`#historyAndStatus`・`#downloadApplied`）。どれも `DslAdminApiIT` の同じ入力のテストが、本物の `DslLifecycle` の同じ枝を通して同じかそれ以上を確かめる。IT の側に無かった確かめ（DSL の監査の行が増えないこと・破棄の出来事が1件だけであること・指標 restore と apply の rejected・断った適用の誤りの一覧）は、同じ入力の IT のテストに足してから消した。含む側は各表の変換メモに書いた。
- 消した: `DslAdminApiIT#errorsAreCutAt100`（`DslLifecycleTest#submitInvalid` と `#invalidSubmission` に含まれる）と `#menuDepthBoundaryOverHttp`（部品の `DslSemanticValidatorTest#menuDepthBoundary` と、版 2 の決まりの表の深さ 6 の行に含まれる）。
- 消した: `DslManageDomainTest#errorItemWithoutPosition`（null をつなぐだけの文字列の連結）。
- まとめた: `DslLifecycleTest#everyMessageKeyHasTexts`・`#lineLimitMessageUsesTheLine` を、確かめている対象に合わせて `DslErrorMessagesTest` へ移した。
- 変えた: `DslAdminApiIT$AccessControl#coversEveryApi` の、一覧の 10 個の名前を写して比べる部分をやめた（10 本で重なりが無いことは残す）。401・403・200 の表の行は変えていない。
- 消した（依頼者の承認による）: 構造の検査の `DslManageBoundaryArchitectureTest#onlyPublicPartsOfU1AndU2`（`TargetDb#configAndRepositoryStayInside` と `Dsl#parseAndValidateStayInside` に含まれる）。

3巡目 伏せ字の扱い（本体の型ごとの `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にした。機能ごとの `*SecretLeakIT` は `ApplicationSecretLeakIT` にまとめた）:
- 消した: `DslSecretLeakIT`（クラスごと）と、その表（DSL の誤りの値がログに出ないこと（DslSecretLeakIT）。C01 `#semanticErrorLeaksNothing`・C02 `#parseRejectionLeaksNothing`）。1段目で、追跡の引数と戻り値を宣言の型で一律に伏せる形にしたため、出口の行の確かめを `Invalid[***]` に変えていた。主な流れ（TRACE で誤りのある DSL を投入して 422 になり、目印の値がログに出ない）は `ApplicationSecretLeakIT.NavigationAndDsl#dslSubmit`（`docs/pcl/backend/architecture.md` の「アプリ全体の漏えいの防止」の C17）が受け持つ。
- 消した: `DslManageDomainTest#entitiesToString`（DslContent の表の C03。本文を読み込まずに作ったエンティティの文字列のバイト数）。
- 表明だけを消した: `DslManageDomainTest#content` の文字列に本文が出ないこと（DslContent の表の C01）、`#errorItemToStringHidesValues` の文字列の形と伏せ字（DslErrorItem の表の C01。名前を `#errorItemKeepsValues` に変えた）、`TargetSchemaDslGeneratorTest#generatedValue` の文字列がバイト数だけで本文が出ないこと（TargetSchemaDslGenerator.generate の表の C18）。

3巡目 層の重なりの扱い（結合テストが同じ入力と結果を確かめる単体テストを消す）:
- 消した: `DslLifecycleTest#generateUnavailable`（生成の表の C03）・`#applyLosingTheRace`（適用の表の C02）、`DslReconcilerTest#unconfigured`（DslReconciler の表の C03）、`TargetSchemaDslGeneratorTest#unconfigured`・`#unavailable`・`#generated`（生成の口の表の C01〜C03）の6件・6列。含む側は各表の変換メモの「消した（3巡目 層の重なり）」に書いた。
- 残した: 調べの報告で消す区分だったほかの 18 件（`DslLifecycleTest` の 10 件・`DslStartupLoaderTest` の4件・`DslReconcilerTest` の4件。`TargetSchemaDslGeneratorTest` は報告の3件をすべて消した）。どれも IT が表明しない結果（適用中が変わらないこと・誤りの 100 件の切り詰め・指標・出来事の元・ログの水準と鍵・スタックトレースが無いこと・前の印を消すこと・照合の文言など）を持つため。理由は各表の変換メモの「残した（3巡目 層の重なり）」に書いた。

---

## domain

### DslContent（本文の持ち方と比較）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[値]** |  |  |
| IN | IN-1.1 | └ 本文のバイト列を渡して作り、渡した配列と返した配列を外で書き換える | ◯ |  |
| IN | IN-1.2 | └ 同じ参照と同じ本文の別の値・本文の違う値・参照の違う値・別の型と比べる |  | ◯ |
| OU | OU-1 | **[本文]** |  |  |
| OU | OU-1.1 | └ 作った時点の写しを持ち、外の書き換えが及ばない | ◯ |  |
| OU | OU-2 | **[比較]** |  |  |
| OU | OU-2.1 | └ 参照と本文が同じなら等しく、ハッシュの値も同じ・どちらかが違えば等しくない |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `DslManageDomainTest#content`（写しと比較） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- 本文を文字列化で出さない確かめ（C01・C03）は、利用者が投入した DSL の中身を `TraceAspect` のログに出さないための裏付け、としていた。
- 消した（3巡目 伏せ字）: C03（`DslManageDomainTest#entitiesToString`）と、C01 の OU-3.1（toString はバイト数だけで本文が出ない）。本体の `DslContent`・`DslAppliedRevisionRecord`・`DslPreviewRecord` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、文字列の形の表明を消した（`#content` の `@DisplayName` から「never prints the body」を外した）。行の IN-1.3・OU-3 を消し、表の名前から「本文を持つエンティティ」と「文字列化」を外した。

### DslDownload（ダウンロードのファイル名）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ダウンロードの種類と値]** |  |  |  |  |  |
| IN | IN-1.1 | └ 下書き（preview）の本文 | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 反映済み（applied）の本文 |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 種類が null |  |  |  |  | ◯ |
| IN | IN-2 | **[ハッシュの頭の取り出し（prefix）]** |  |  |  |  |  |
| IN | IN-2.1 | └ null |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 12 文字より短い |  |  | ◯ |  |  |
| OU | OU-1 | **[ファイル名]** |  |  |  |  |  |
| OU | OU-1.1 | └ dsl-preview- とハッシュの先頭 12 文字の .yaml | ◯ |  |  |  |  |
| OU | OU-1.2 | └ dsl-applied- とハッシュの先頭 12 文字の .yaml で、下書きの名前と違う |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 本文をそのまま持つ |  |  |  | ◯ |  |
| OU | OU-2 | **[prefix の結果]** |  |  |  |  |  |
| OU | OU-2.1 | └ null |  | ◯ |  |  |  |
| OU | OU-2.2 | └ そのまま返す |  |  | ◯ |  |  |
| OU | OU-3 | **[例外]** |  |  |  |  |  |
| OU | OU-3.1 | └ NullPointerException |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `DslManageDomainTest#downloadFileName`（下書きの名前・null・短い値） [Unit]
- C04・C05: `DslManageDomainTest#appliedDownloadFileName`（反映済みの名前・種類が null） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ）: ダウンロードの API の応答のファイル名（`DslAdminApiIT` のダウンロードの列。API の表を参照）は、C01・C04 と同じ名前の規則を応答のヘッダーで確かめる。API の側は Content-Disposition の配線を見るため価値あり。

### プレビューの値（Summary・ColumnDiff・PreviewView の要素）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作る値]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ Summary: 表示名の無い項目の一覧が 100 件を超える | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ Summary: 一覧の件数と数の値が食い違う |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ Summary: 正しい数の値 |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ ColumnDiff: 変化が UNCHANGED |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ MenuNode: 子を null で渡す・表を持つ |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ SchemaDiff: 表示名が null |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ SchemaDiff: UNCHANGED で表の一覧が空 |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ WarningKind: SCHEMA_MISMATCH の名前 |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ IllegalArgumentException | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ NullPointerException |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.3 | └ 値をそのまま持つ（子は空・表の参照・スキーマの数・表の一覧が空） |  |  |  | ◯ | ◯ |  | ◯ |  |
| OU | OU-1.4 | └ 列挙の値がある |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C08: `DslManageDomainTest#previewValueRules`（8つの確かめ。順に対応） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C08 は列挙の値の有無を見るだけで、振る舞いの確かめとしては弱い（`[要確認: WarningKind の使われ方は DslSummaryAndDiffTest で確かめているか]`）。

### DslOperationEvent（操作の出来事）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[操作の種類と拒否の種類]** |  |  |
| IN | IN-1.1 | └ 投入の拒否（DSL_SUBMISSION_REJECTED）と大きさの上限の拒否の種類 | ◯ |  |
| IN | IN-1.2 | └ 生成（DSL_GENERATED）と拒否の種類 |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.1 | └ 拒否の種類を持つ | ◯ |  |
| OU | OU-1.2 | └ IllegalArgumentException |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `DslManageDomainTest#eventRules`（2つの組） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

### DslErrorItem（応答の誤りの項目）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[誤りの項目]** |  |
| IN | IN-1.1 | └ 種類・行・桁・path・文言（どれも目印の値を含む） | ◯ |
| OU | OU-2 | **[値]** |  |
| OU | OU-2.1 | └ path と文言をそのまま持つ | ◯ |

#### 2. 列とテストの対応表
- C01: `DslManageDomainTest#errorItemKeepsValues` [Unit] — path と文言をそのまま持つ（3巡目 伏せ字で、もとの `#errorItemToStringHidesValues` の文字列化の表明を消して名前を変えた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（ファイルをまたぐ）: `docs/pcl/backend/dsl.md` の DslError の表（`DslErrorTest#keepsUserValues`。3巡目 伏せ字の前は `#toStringHidesUserValues`）と同じ形の確かめ（型は別）。型が別のため残してよい。
- 消した（2巡目 段3）: C02（`DslManageDomainTest#errorItemWithoutPosition`。位置の無い誤りの項目の文字列）は、null をつなぐだけの Java の文字列の連結を見ていた。値を伏せることは C01 が確かめる。
- 消した（3巡目 伏せ字）: C01 の OU-1（toString。種類・行・桁だけが決まった形で出て、path と文言が出ない）。本体の `DslErrorItem#toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、文字列の形の表明を消した。TRACE のログに誤りの値が出ないことは `ApplicationSecretLeakIT.NavigationAndDsl#dslSubmit`（architecture.md の C17）が受け持つ。

## generate

### TypeCategoryMapping.categorize（型の分類）：MySQL・MariaDB の型

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[型（情報スキーマの DATA_TYPE と COLUMN_TYPE）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ varchar・長さ 40・表記 varchar(40) | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ char・長さ 10 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ text |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ tinytext |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ mediumtext |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ longtext |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ int |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ bigint unsigned |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ decimal(10,2) |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ double |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ tinyint・表記 tinyint(1) |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ tinyint・表記 tinyint(1) unsigned |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ tinyint・表記 tinyint |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.15 | └ tinyint・表記 tinyint unsigned |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.16 | └ tinyint・表記なし（null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.17 | └ bit(1) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.18 | └ bit(8) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.19 | └ date |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.20 | └ datetime(6) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.21 | └ timestamp |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.22 | └ time |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.23 | └ json |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.24 | └ enum |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.25 | └ year |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.26 | └ tinyint・表記の前後に空白のある tinyint(1) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.27 | └ tinyint・表記 tinyint(10) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.28 | └ smallint・表記 tinyint(1)（型の名前が違う） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.29 | └ bit・精度も表記もなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[分類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ SHORT_TEXT | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ LONG_TEXT |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NUMBER |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.4 | └ BOOLEAN |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ DATE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ DATETIME |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ TIME |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ UNSUPPORTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C13・C15〜C25: `TypeCategoryMappingTest#categoriesOfTheThreeDatabases`（`@CsvSource` の MySQL・MariaDB の 24 行。順に対応） [Unit]
- C26〜C29: `TypeCategoryMappingTest#tinyintOneNeedsTheFullColumnType`（4つの確かめ） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C14（表記 tinyint(4)。残す側は C27 の表記 tinyint(10)）。どちらも型の名前が tinyint で表記がある、表記が tinyint(1) の形に合わない同じ枝で NUMBER になる。C27 は tinyint(1 で始まる表記を真偽値にしない確かめも兼ねるため、C27 を残した。C13（括弧なし）・C15（unsigned）は表記の形が違う例、C16（表記なし）は表記が null の別の枝のため残した。
- 重複候補: C11 と C26 は表記の前後の空白だけが違う（C26 は空白を除いて比べることを見る）。意図は別。
- 重複候補（表をまたぐ）: 実際の対象DB から読んだ型の分類は、`AbstractDefaultDslGeneratorIT` の型の確かめ（実際の対象DB からの生成の表）と重なる。IT は情報スキーマの実際の値を見るため価値あり。

### TypeCategoryMapping.categorize（型の分類）：PostgreSQL の型・長さの境界・大文字小文字・知らない型

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[型（PostgreSQL は udt_name で、型の全体の表記なし）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ varchar・長さなし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ bpchar・長さ 1 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ int2 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ int4 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ int8 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ numeric |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ float4 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ float8 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ bool |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ bit・長さ 1 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ timestamptz |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ timetz |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ uuid |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.15 | └ bytea |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.16 | └ jsonb |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.17 | └ varchar・長さ 255（境界） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.18 | └ varchar・長さ 256 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.19 | └ char・長さ 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.20 | └ 大文字の VARCHAR |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.21 | └ 大文字小文字の混ざった Int4 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.22 | └ 大文字の TINYINT・表記 TINYINT(1) |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.23 | └ 大文字の BOOLEAN |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.24 | └ 大文字小文字の混ざった TimeStampTz |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.25 | └ 知らない型（geometry） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.26 | └ 利用者の定義の型の名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[分類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ SHORT_TEXT |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ LONG_TEXT | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NUMBER |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ BOOLEAN |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ DATE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ DATETIME |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ TIME |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ UNSUPPORTED |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C02〜C16: `TypeCategoryMappingTest#categoriesOfTheThreeDatabases`（`@CsvSource` の PostgreSQL の 15 行。順に対応） [Unit]
- C17〜C19: `TypeCategoryMappingTest#boundaryOfTheLength`（3つの確かめ） [Unit]
- C20〜C24: `TypeCategoryMappingTest#caseInsensitive`（5つの確かめ） [Unit]
- C25・C26: `TypeCategoryMappingTest#unknownTypes`（2つの確かめ） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01（`@CsvSource` の varchar・長さ 255 の行。残す側は C17）。C17 は同じ値を、境目の 256（C18）と対で確かめる。
- 消した: C27（interval。残す側は C25 の geometry と C26 の利用者の定義の型）。どれも、どの分類の名前とも一致しない最後の枝で UNSUPPORTED になる。C14〜C16（uuid・bytea・jsonb）は、`@CsvSource` の PostgreSQL の型の並びの一部として残した。

### TypeCategoryMapping.defaults（分類ごとの初期値）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[分類]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ SHORT_TEXT | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ LONG_TEXT |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ NUMBER |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ BOOLEAN |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ DATE |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ DATETIME |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ TIME |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ UNSUPPORTED |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.9 | └ すべての分類 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.10 | └ null |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[そのほか]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ isText をすべての分類で調べる |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ Defaults の入力の部品が null |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[初期値（入力の部品・検索の演算子・一覧に出す・詳細に出す・一覧の書式）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ TEXT・CONTAINS・出す・出す・なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ TEXTAREA・CONTAINS・出さない・出す・なし |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NUMBER・RANGE・出す・出す・桁区切り |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ CHECKBOX・CHOICE・出す・出す・はい/いいえ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ DATE・RANGE・出す・出す・日付 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ DATETIME・RANGE・出す・出す・日時 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ TEXT・EQUALS・出す・出す・時刻 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ TEXT・検索なし・出さない・出さない・なし |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.9 | └ null でない |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[そのほか]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ SHORT_TEXT と LONG_TEXT だけが文字列 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C09: `TypeCategoryMappingTest#defaultsOfEachCategory`（8つの分類と、すべての分類の null でない確かめ） [Unit]
- C10〜C12: `TypeCategoryMappingTest#textAndRequiredValues`（3つの確かめ） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 は C01〜C08 に含まれる（すべての分類に値があることは、8つの具体の値の確かめで済む。新しい分類を足したときの抜けの検出としての価値はある）。小さい。
- 重複候補（表をまたぐ）: 生成した DSL の列の初期値（DslTreeBuilder の表）は、この初期値の表を通した結果を見る。Builder の側は組み立ての確かめのため別。

### DslTreeBuilder と DslYamlWriter（生成した DSL の全体の形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[写し（TargetSchema）]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 仕様の見本の表（主キー・コメントあり） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 表の無いスキーマ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 2つの表（名前の順が逆） |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 大文字小文字の混ざったスキーマの名前 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ PostgreSQL のスキーマの名前（接続の設定は写しの外） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 大文字小文字だけが違う名前の表が並ぶ |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ ランダムな名前とコメントの写し（同じ写しを2回） |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[直接呼ぶ部品]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 名前の順の比べ方（逆順・同じ名前・サロゲートの組の文字） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 書き出しの設定（DumperOptions） |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 同じ Map を木の中で2回以上使って書き出す |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[本文の形]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 期待のファイルとバイト単位で一致する | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 先頭がヘッダーのコメントと version: 2 で、CR・タグ・アンカー・別名が無い | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 決まった本文（メニューが空・表が空）で、検証を通る |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 同じ写しから同じバイト列 |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[読み戻した形]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 主キーとカラムの順が写しどおり | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ version 2・スキーマ1つで、名前は写しのスキーマの名前・表示名は ja と en ともその名前 |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ メニューは平らで、スキーマと表の組を指す |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ スキーマの名前の大文字小文字を保ち、表を引ける |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ スキーマの名前を書き、接続の設定（jdbc・パスワード・ユーザー・ホスト・製品名）を書かない |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ メニューと表は、大文字小文字を区別せずに比べ、同じなら名前そのもので並ぶ |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[部品の結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 逆順は正・同じ名前は 0・サロゲートの組も1文字として符号の順 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ ブロックの形・字下げ 2・幅の上限なし・LF・別名を展開・Unicode・印字できない文字はエスケープ・文書の開始の印なし |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ アンカー・別名・タグなしで、使った回数だけ書く |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslTreeBuilderTest#exampleOfTheSpec` [Unit]
- C02: `DslTreeBuilderTest#emptySchema` [Unit]
- C03: `DslTreeBuilderTest#versionTwoShape` [Unit]
- C04: `DslTreeBuilderTest#schemaNameKeepsCase` [Unit]
- C05: `DslTreeBuilderTest#schemaNameButNoConnectionSettings` [Unit]
- C06・C07: `DslTreeBuilderTest#orderOfMenusAndTables`（読み戻した順・比べ方の直接の確かめ） [Unit]
- C08: `DslGenerationPropertyTest#sameCopySameBytes` [Prop]
- C09: `DslYamlWriterTest#fixedOptions` [Unit]
- C10: `DslYamlWriterTest#noAliasesForSharedValues` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ）: C02 は `TargetSchemaDslGeneratorTest#emptySchema`（生成の口の表の C05）と、実際の対象DB の `AbstractDefaultDslGeneratorIT#emptySchema`（同 C14〜C16）と「表の無いスキーマは空の DSL で検証を通る」が重なっていた。段3で、C02 を残す側として C05 と C14〜C16 を消した（生成の口の表のメモを参照）。
- 重複候補（表をまたぐ）: C05 は `AbstractDefaultDslGeneratorIT#deterministicAndWithoutConnectionValues`（生成の口の表の C11〜C13）と「接続の値を書かない」が重なる。IT は実際のアカウント・番号・PostgreSQL の database の名前を見るため価値あり。
- 重複候補（表をまたぐ）: C08（同じ写しから同じバイト列）は、`AbstractDefaultDslGeneratorIT#deterministicAndWithoutConnectionValues` の2回の生成の比較と重なる（Prop と IT-TC）。
- 重複候補: C01 の「CR・タグ・アンカーが無い」は C10 と、書き出しの表の C18 と重なる。小さい。

### DslTreeBuilder と DslYamlWriter（名前と表示名の書き出し：記号・改行・制御文字・長さ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[表・カラムのコメント]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 表にコメントが無い | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ カラムにコメントがある |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ カラムにコメントが無い |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 表のコメントに制御文字（NUL・DEL・C1・NEL・CR）と、物理名に制御文字 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ カラムのコメントに LF とタブ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ カラムのコメントが表示名の上限ちょうど |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ カラムのコメントが制御文字だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 表のコメントが上限を大きく超える（漢字） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ カラムのコメントが上限より1多い（サロゲートの組の文字） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 上限ちょうどの長さで、引用符・バックスラッシュ・エスケープの要る文字を含むコメント |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ カラムの名前に CR・NEL・行の区切り・段落の区切り・LF・CRLF |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ スキーマの名前に YAML の記号 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 表・カラムの名前とコメントに YAML の記号・タグ・別名の形・前後の空白・日本語 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ ランダムな名前とコメント（記号・改行・制御文字・日本語・サロゲートの組を含む） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[直接呼ぶ部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 制御文字を除く関数に null |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 制御文字を除く関数に空白と制御文字だけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 制御文字を除く関数に前後の空白のある文字 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 切り詰めの関数に null・短い文字 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.5 | └ 改行を含むかの判定（改行なし・行の区切りあり） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[表示名]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ja と en とも物理名・メニューの表示名も同じ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ja はコメント・en は物理名 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 制御文字を除いたコメントになり、物理名は変えない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ LF とタブを保つ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 上限ちょうどは切らない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ コメントが無いものとして物理名 |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ コードポイントで上限の長さに切り、元の先頭と一致する |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[本文と読み戻し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 本文のすべての行が1行の長さの上限に収まる |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 二重引用符で書き、生の CR が本文に出ない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 読み戻して名前・コメントが元と同じ（タグ・別名にならない） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ |  |
| OU | OU-2.4 | └ メニューの組（スキーマと表）も読み戻して同じ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-2.5 | └ 安全な YAML の読み込みで読め、長い1行（2 万を超える）も上限に収まる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.6 | └ U2 の検証を通り、表示名は ja が制御文字を除いたコメント（無ければ物理名）、en が物理名 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[部品の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ null |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ そのまま返す |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ 改行なしは false・行の区切りは true |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01〜C03: `DslTreeBuilderTest#labels`（表・コメントのあるカラム・無いカラム） [Unit]
- C04〜C07: `DslTreeBuilderTest#controlCharactersInComments`（表と3つのカラム） [Unit]
- C08〜C10: `DslTreeBuilderTest#controlCharactersInComments`（制御文字を除く関数の直接の確かめ3つ） [Unit]
- C11・C12: `DslTreeBuilderTest#longCommentsAreCutAtTheLabelLimit`（表・カラム。行の長さの確かめは両方に当たる） [Unit]
- C13: `DslTreeBuilderTest#longCommentsAreCutAtTheLabelLimit`（切り詰めの関数の直接の確かめ） [Unit]
- C14・C15: `DslYamlWriterTest#lineBreaksInNames`（本文と、判定の関数の直接の確かめ） [Unit]
- C16: `DslYamlWriterTest#schemaNameWithYamlSymbols` [Unit]
- C17: `DslYamlWriterTest#longestEscapedCommentStaysWithinTheLineLimit` [Unit]
- C18: `DslTreeBuilderTest#yamlSymbols` [Unit]
- C19: `DslGenerationPropertyTest#arbitraryTextsRoundTrip` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C07 は同じ OU（物理名）で、C07 は制御文字だけのコメントを無いものとみなす確かめ。意図は別。
- 重複候補: C14・C16・C18 と C19 は「記号・改行を含む名前を読み戻して同じ」が重なる（Unit と Prop）。性質ベースのテストは決まりで必要。Unit の C18（記号の一覧）は代表の回帰として残し、C16 は C19 にまとめる候補（小さい）。 残した（まとめない）: 層（Unit と Prop）が違い、性質ベースのテストは決まりで必要。C16 を消す形は段4のまとめ方に当たらない。
- 重複候補（表をまたぐ）: C18 は `AbstractDefaultDslGeneratorIT#generatesFromTheRealSchema` の記号を含む名前とコメント（生成の口の表の C08〜C10）と重なる。IT は実際の情報スキーマの値を通すため価値あり。
- C04 で、表の物理名の制御文字は変えずに書くことも確かめる（OU-1.3）。

### DslTreeBuilder（カラムの設定：検証・型の名前・部品・一覧・キー）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[カラムの型と制約]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ NOT NULL の文字列・既定値なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ NOT NULL の文字列・既定値あり |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ NULL 可の text |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ NOT NULL の数値 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 長さが DSL の整数の範囲を超える longtext |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ MySQL・MariaDB の符号なしの int（表記に unsigned） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ MySQL・MariaDB の符号なし zerofill の bigint（表記に桁） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 符号なしでない int |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ tinyint(1) |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ PostgreSQL の int4 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 符号なしの decimal |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 対応しない型（geometry・json） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.13 | └ date |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.14 | └ datetime |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.15 | └ time |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.16 | └ NULL 可の varchar（キーでない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[キー・ビュー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ビュー（外部キーの情報あり） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 単一カラムの外部キー（参照先が写しにある） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 複合カラムの外部キー |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 主キーを兼ねる自己参照の外部キー |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 参照先の表が写しに無い外部キー |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 参照先のカラムが写しに無い外部キー |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 主キー（数値・先頭） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 主キーが無い表 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 主キーの先頭が一覧に出ない text |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ 対応しない型の主キー |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.11 | └ 表のすべてのカラム（主キーのある表） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[検証]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ REQUIRED と MAX_LENGTH（DB 由来） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ MAX_LENGTH だけ（既定値のある NOT NULL は REQUIRED にしない） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ MAX_LENGTH が 65535 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ REQUIRED だけ（数値の範囲は作らない） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 長さを無しにし、検証なし |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[型の名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ int unsigned と書く |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ bigint unsigned と書く（zerofill と桁を落とす） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 型の名前のまま（DATA_TYPE・udt_name） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[入力の部品と検索]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 分類どおりの部品 |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ SELECT・CHOICE で、選択肢は REFERENCE（参照先の表・値と表示のカラム） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ SELECT・CHOICE |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 選択肢なし |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 検索は EQUALS |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ TEXT・検索なし・一覧にも詳細にも出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.7 | └ CHECKBOX・CHOICE・はい/いいえの書式で、精度を保つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ DATE・DATETIME の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.9 | └ TEXT・EQUALS・時刻の書式 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.10 | └ CONTAINS |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4 | **[一覧]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 順 1・既定の並べ替え ASC・桁区切りの書式 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 一覧に出さない・順なし・並べ替えできない・詳細に出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 一覧に出すカラムに定義の順で 1 から番号を振る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.4 | └ 既定の並べ替えなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-5 | **[キー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ view で、主キーと外部キーが空 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 参照先が写しにある外部キーだけを写す |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01〜C05: `DslTreeBuilderTest#validationsFromTheDatabase`（1つの表の5つのカラム） [Unit]
- C06: `DslTreeBuilderTest#views` [Unit]
- C07〜C11: `DslTreeBuilderTest#foreignKeys`（5つの外部キー。写す外部キーの件数の確かめは全体で1回） [Unit]
- C12〜C17: `DslTreeBuilderTest#unsignedIntegerNames`（6つのカラム） [Unit]
- C18〜C25: `DslTreeBuilderTest#initialSettings`（7つのカラムと、表全体の順・並べ替えの確かめ） [Unit]
- C26・C27: `DslTreeBuilderTest#noDefaultSort`（主キーなし・text の主キー） [Unit]
- C28・C29: `DslTreeBuilderTest#unsupportedPrimaryKey`（json の主キー・ほかの varchar） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C20（geometry）と C28（json の主キー）は「対応しない型は検索なし・一覧に出さない」が重なる。C28 は主キーでも EQUALS にしない読み方（依頼者の確かめ）の裏付けのため残す。
- 重複候補（表をまたぐ）: C20 は `TargetSchemaDslGeneratorTest#unknownTypes`（生成の口の表の C06）と同じ「知らない型は TEXT で検索なし」だった。段3で、C20 を残す側として生成の口の表の C06 を消した。
- 重複候補（表をまたぐ）: C01・C02・C06・C07・C21・C22〜C24 は、`AbstractDefaultDslGeneratorIT#generatesFromTheRealSchema`（生成の口の表の C08〜C10）の確かめと重なる（3つの対象DB）。IT は実際の情報スキーマの値（DATA_TYPE・udt_name・既定値・コメント）を通すため価値あり。
- 重複候補（表をまたぐ）: 型の分類そのもの（C12・C21 の部品）は TypeCategoryMapping の表と重なる。Builder の側は分類の結果を DSL に書く確かめのため別。

### DslTreeBuilder（日時の小数の桁）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[製品・型・小数の桁]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ PostgreSQL・timestamp・桁 6 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ PostgreSQL・timestamp・桁 3 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ PostgreSQL・timestamp・桁 0 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ PostgreSQL・timestamptz・桁 6 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ PostgreSQL・time・桁 3 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ PostgreSQL・timetz・桁 6 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ MySQL・datetime・桁 0 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ MySQL・datetime・桁 3 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ MySQL・timestamp・桁 6 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.10 | └ MariaDB・time・桁 0 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.11 | └ MariaDB・time・桁 6 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.12 | └ MySQL・datetime・桁 null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.13 | └ PostgreSQL・date・桁 0 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.14 | └ PostgreSQL・interval・桁 6 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.15 | └ PostgreSQL・numeric・桁 10 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[書く精度]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 書かない（製品の既定と同じ・日時の型でない・値なし） | ◯ |  |  | ◯ |  | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.2 | └ その桁を書く |  | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C14: `DslTreeBuilderTest#dateTimePrecision`（`@CsvSource` の 14 行。順に対応） [Unit]
- C15: `DslTreeBuilderTest#numericPrecisionIsKept` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C04・C06（PostgreSQL の既定の桁 6 は書かない）は同じ規則の型違い。C07 と C10（MySQL・MariaDB の既定の桁 0）も同じ。型ごとの既定の表の行の確かめのため残してよい（小さい）。
- interval（C14）のように日時の分類でない型は、桁があっても書かない。

### TargetSchemaDslGenerator.generate（既定の DSL の生成の口）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み取りの口]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 写しを返す（差し替え） | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 実際の対象DB を、読み取りの権限だけのアカウントで情報スキーマから読む |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[写しの中身]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 主キーとコメントのある表1つ |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 本文が上限（10MB）を超える大きさ（書き出しを、上限+1 バイトを返す差し替えにする） | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 見本の表・ビュー・外部キー・コメント・記号を含む名前とコメント（実際の対象DB に作る） |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-3 | **[書き出し]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ U2 の検証を通らない本文を書く（差し替え。本文に値を含む） |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[そのほか]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ ログの DEBUG を有効にする |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ 同じ写しから2回生成する |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-4.3 | └ Generated の値を作り、渡した配列と返した配列を外で書き換え、ほかの値と比べる |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.4 | └ Generated の本文・ハッシュ、TargetUnavailable の理由が null |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Generated |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ IllegalStateException（文言に表の名前・スキーマの名前・本文の値を含まない） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[呼び出し]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み取りの目的は GENERATE |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ U2 の読み込みを呼ばない | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 組み立てと書き出しの結果と同じバイト列で、ハッシュは U2 のハッシュと一致する |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ スキーマの名前を schemas のキーとメニューの組に書く |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.5 | └ 2回の生成で同じバイト列 |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.6 | └ 接続の値（アカウント・パスワード・番号・jdbc・PostgreSQL の database の名前）を書かない |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-4 | **[実際の対象DB からの読み戻し（3つの製品で共通）]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ version 2・スキーマの名前と表示名・メニューと表の順（大文字小文字を区別しない） |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-4.2 | └ 表とカラムの表示名（コメント・記号を含むコメント） |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-4.3 | └ 型の分類と部品・検索・検証（長さ 300 は長い文字列・既定値のある NOT NULL は検証なし・time は EQUALS） |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-4.4 | └ 外部キーは REFERENCE の select・ビューはキーなし・記号を含む名前の表とカラムを読める |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-4.5 | └ 製品ごとの型（MySQL・MariaDB は tinyint(1) と bit(1) が真偽値・tinyint は数値・型の名前は DATA_TYPE / PostgreSQL は bool・timestamptz・bit は分類しない） |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-5 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ WARN に誤りの種類と件数の鍵だけ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ DEBUG に表の数・バイト数・時間の内訳の鍵だけ |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5.3 | └ ログに本文の値・表の名前・コメント・スキーマの名前が出ない |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-6 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 写しを持ち外の書き換えが及ばない・本文とハッシュで比べる |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-6.2 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C04: `TargetSchemaDslGeneratorTest#overTheSizeLimit` [Unit]（2巡目 段1で、220 表 × 100 列の写しを実際に書き出して 10MB を超えさせる形（約 4〜5 秒）から、書き出しを上限+1 バイトを返す差し替えにする形（`#invalidBody` と同じ形）にした。判定は `TargetSchemaDslGenerator#generate` の本文の長さの比べ1つだけで、同じ枝を通る。実際の書き出しが 10MB を超えるかは要件ではない）
- C07: `TargetSchemaDslGeneratorTest#invalidBody` [Unit]
- C08〜C10: `AbstractDefaultDslGeneratorIT#generatesFromTheRealSchema`（`DefaultDslGeneratorMysqlIT`・`DefaultDslGeneratorMariadbIT`・`DefaultDslGeneratorPostgresIT`） [IT-TC]（MySQL・MariaDB・PostgreSQL）
- C11〜C13: `AbstractDefaultDslGeneratorIT#deterministicAndWithoutConnectionValues`（同じ3つの子のクラス。PostgreSQL では database の名前も確かめる） [IT-TC]（MySQL・MariaDB・PostgreSQL）
- C17: `TargetSchemaDslGeneratorTest#breakdownLog` [Unit]
- C18・C19: `TargetSchemaDslGeneratorTest#generatedValue`（値の確かめと、null の拒否） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05（`TargetSchemaDslGeneratorTest#emptySchema`。残す側は全体の形の表の C02 の `DslTreeBuilderTest#emptySchema` と、この表の C03）。生成の口は表の有無で分かれず、写しを返す読み取りの口から組み立て・書き出し・検証へ進む流れは C03 と同じ。表の無い写しの本文と検証は C02 がバイト単位で確かめる。
- 消した: C14〜C16（`AbstractDefaultDslGeneratorIT#emptySchema` の3つの製品）。残す側は C02（`DslTreeBuilderTest#emptySchema`）と、`docs/pcl/backend/targetdb.md` の SchemaQueries の表の空のスキーマの列（`AbstractSchemaQueriesIT#emptySchema`。3つの製品で、表の無いスキーマを空の写しとして読む）。空の写しから空の DSL を作って検証を通ることは製品に依らず、実際の DB から空の写しを読むことは targetdb の側が製品ごとに確かめる。表が無いため、読み取りの権限だけのアカウントで読んでも結果は変わらない。
- 消した: C06（`TargetSchemaDslGeneratorTest#unknownTypes`。残す側はカラムの設定の表の C20 の `DslTreeBuilderTest#initialSettings` の geometry と、この表の C03）。知らない型（geometry・jsonb）はどちらも型の分類の最後の枝で UNSUPPORTED になり、同じ初期値（TEXT・検索なし）を C20 が確かめる。生成の口の流れは C03 と同じ。
- 重複候補: C08〜C10・C11〜C13 は、同じ確かめを製品ごとに流す（抽象クラスの共通の確かめ）。どちらも製品ごとの情報スキーマの読み手を通すため、対象DB の結合テストを実際の3種類の DB で行う決まり（Mandated）に従い、消す候補にしない。
- C03 の「スキーマの名前を schemas とメニューの組に書く」は C11〜C13 と重なる（Unit と IT-TC）。
- C18 は `DslManageDomainTest#content`（DslContent の表の C01・C02）と同じ形の値の確かめ（型は別）。
- 直した（3巡目 伏せ字）: C18 の OU-6.1 から「toString はバイト数だけ」を外した。本体の `DefaultDslResult.Generated#toString` の上書きを外したため、文字列の表明を消し、`@DisplayName` を「…and compares by value」に変えた。
- 対象DB の値を DSL・ログに出さない決まり（Forbidden）の裏付けとして、C04・C07・C11〜C13・C17 は消す候補にしない。
- 消した（3巡目 層の重なり）: C01（`TargetSchemaDslGeneratorTest#unconfigured`）・C02（`#unavailable`）・C03（`#generated`）と、それだけが ◯ を持っていた行 IN-1.1・IN-1.2・OU-1.1・OU-1.2・OU-2.3 は、次に含まれる。C03 は C08〜C10（`AbstractDefaultDslGeneratorIT#generatesFromTheRealSchema`。読み取りの口の中で目的が GENERATE であることを表明し、Generated のハッシュが U2 のハッシュと一致し、検証を通り、設定のスキーマの名前を schemas とメニューの組に書く）と C11〜C13（同じ写しから同じバイト列・スキーマの名前の書き出し）に含まれる。U2 の読み込みを1回だけ呼ぶこと（OU-2.3）は外から見える結果を持たない。C01 は、生成の表の C05（`DslAdminApiIT#generateWithoutTargetDb`。設定なしで本物の生成の口が TargetUnconfigured を返し、503 TARGET_DB_UNCONFIGURED でプレビューを保つ。調べの報告の「同じことを確かめる側」の外）に含まれる。C02 は、生成の表の C07（`DslTargetDbIT#unresponsiveTarget` の生成。応答しない対象DB で本物の生成の口が TargetUnavailable を返し、503 TARGET_DB_UNAVAILABLE）に含まれる。生成の口は読み取りの結果の理由をそのまま渡す1行で理由ごとに分かれず、受け取る `DslLifecycle#generate` も理由を使わない。読み取りの目的は本体の最初の1行で決まり C08〜C10 が確かめる。U2 の読み込みを呼ばないこと（OU-2.2 の C01・C02 の分）は、読み取りの結果で先に戻る本体の分岐で決まり、外から見える結果を持たない（OU-2.2 の行は C04 が残す）。
- 上の C05・C06 の「消した」で残す側に挙げた C03 は、3巡目 層の重なりで消した。写しを返す読み取りの口から組み立て・書き出し・検証へ進む同じ流れは、今は C08〜C10 が受け持つ。

## DSL の操作（DslLifecycle と管理の API）

業務処理の単体テスト（`DslLifecycleTest`）と API の結合テスト（`DslAdminApiIT` ほか）は、同じ操作を確かめるため、操作ごとに同じ表に並べます。

### 既定の DSL の生成（generate・POST /preview/generate）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象DB と生成の口]** |  |  |  |  |  |
| IN | IN-1.1 | └ 生成の口が生成した DSL を返す（差し替え） | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 対象DB の設定が無い |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 生成の口が想定外の失敗を投げる（差し替え） |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 実際の PostgreSQL（読み取りの権限だけのアカウント・見本の表とビュー） |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 接続を受けて応答しない対象DB |  |  |  |  | ◯ |
| IN | IN-2 | **[前の状態]** |  |  |  |  |  |
| IN | IN-2.1 | └ プレビューがある |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |
| OU | OU-1.1 | └ GENERATED のプレビューとして置く（API は 201） | ◯ |  |  | ◯ |  |
| OU | OU-1.2 | └ 503 TARGET_DB_UNCONFIGURED |  |  | ◯ |  |  |
| OU | OU-1.3 | └ 503 TARGET_DB_UNAVAILABLE |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 例外をそのまま投げる |  | ◯ |  |  |  |
| OU | OU-2 | **[プレビュー]** |  |  |  |  |  |
| OU | OU-2.1 | └ 置かない（前のプレビューを保つ） |  | ◯ | ◯ |  |  |
| OU | OU-2.2 | └ 応答に置いた人・まとめ・照合の警告（設定なしは TARGET_UNCONFIGURED） | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 照合の警告なし・差分に見本の表とビュー |  |  |  | ◯ |  |
| OU | OU-3 | **[監査・出来事]** |  |  |  |  |  |
| OU | OU-3.1 | └ DSL_GENERATED（ハッシュ・操作した人・時刻・元 GENERATED） | ◯ |  |  | ◯ |  |
| OU | OU-3.2 | └ 出さない |  |  | ◯ |  |  |
| OU | OU-4 | **[適用中・指標]** |  |  |  |  |  |
| OU | OU-4.1 | └ 適用中は変わらない | ◯ |  |  |  |  |
| OU | OU-4.2 | └ 指標 generate・failed |  | ◯ |  |  |  |
| OU | OU-5 | **[接続の値と対象DB]** |  |  |  |  |  |
| OU | OU-5.1 | └ 応答・表示・ダウンロード・監査・アプリのログに接続先（アカウント・パスワード・ホストと番号・jdbc）が出ない |  |  |  | ◯ | ◯ |
| OU | OU-5.2 | └ 本文に設定のスキーマの名前を書き、PostgreSQL の database の項目を書かない |  |  |  | ◯ |  |
| OU | OU-5.3 | └ 生成・照合・適用で対象DB の表と行の数が変わらない |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `DslLifecycleTest#generatePlacesPreview` [Unit]
- C04: `DslLifecycleTest#generateUnexpectedFailure` [Unit]
- C05: `DslAdminApiIT#generateWithoutTargetDb` [IT]
- C06: `DslTargetDbIT#generate`（生成・表示・ダウンロード・適用を続けて行う一連の流れ。1列にまとめた） [IT-TC]（PostgreSQL）
- C07: `DslTargetDbIT#unresponsiveTarget`（生成の部分） [IT-TC]（PostgreSQL）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C02 `DslLifecycleTest#generateUnconfigured` は C05 `DslAdminApiIT#generateWithoutTargetDb` に含まれる（同じ設定なしで本物の生成の口が `TargetUnconfigured` を返し、`DslLifecycle#generate` の同じ枝を通る。C05 は 503 と code、プレビューの識別が変わらないこと（置かない）、DSL の監査の行が増えないこと（出来事を出さない）を確かめる）。権限の表の管理者の列（`DslAdminApiIT$AccessControl#adminSucceeds` の POST /preview/generate）も同じ 503 を確かめる。
- 重複候補: C03 と C07 は「使えない対象DB は 503 TARGET_DB_UNAVAILABLE」が重なる（Unit と IT-TC）。C07 は実際に応答しない相手での待ちの打ち切りを見るため価値あり。
- 重複候補（表をまたぐ）: C06 の OU-5.1・OU-5.2 は、生成の口の表の `AbstractDefaultDslGeneratorIT#deterministicAndWithoutConnectionValues`（C11〜C13）と重なる。C06 は API の応答・監査・ログまで見るため、まとめる候補にとどめる。 残した（まとめない）: テストのクラスと文脈が違い（API と内部DB を通す IT と、対象DB のコンテナの生成の口）、C06 は応答・監査・ログまで見る。
- 対象DB の接続情報を出さない決まり（Forbidden）の裏付けとして、C06・C07 は消す候補にしない。
- 消した（3巡目 層の重なり）: C03（`DslLifecycleTest#generateUnavailable`）と、それだけが ◯ を持っていた行 IN-1.3 は、C07（`DslTargetDbIT#unresponsiveTarget` の生成。503 TARGET_DB_UNAVAILABLE）に含まれる。`DslLifecycle#generate` は TargetUnavailable の理由を使わず、どの理由も同じ 503 にする1つの case を通る。プレビューを置かないこと（OU-2.1 の C03 の分）は、生成の口の結果の switch で置く前に例外を投げる本体の形で決まり、同じ switch の設定なしの case を通る C05 が、前のプレビューを保つことと監査の行が増えないことを確かめる。
- 残した（3巡目 層の重なり）: C01（`DslLifecycleTest#generatePlacesPreview`）。生成しても適用中が変わらないこと（OU-4.1）と、生成の応答の置いた人・まとめ（OU-2.2）を確かめる IT が無いため。C06 は応答の元・警告・差分と監査の行を見て、そのまま適用へ進む。

### DSL の投入（submit・POST /preview）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 検証を通る |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 書式に無い項目を含む（誤り1件） |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 誤りが 100 件を超える（120 件） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 1行の長さが上限ちょうど |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 1行の長さが上限を1超える（目印の値を含む） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ ちょうど 10MB |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 10MB を1バイト超える（Content-Length だけを送る） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 書式の版 1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.9 | └ メニューの深さ 6 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.11 | └ スキーマが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.12 | └ スキーマが2つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.13 | └ ダウンロードしたプレビューの本文 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ Content-Type が application/yaml でない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 言語 en | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 言語 ja |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 未認証 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3 | **[差し替え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ プレビューを置くときに内部DB が失敗する |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 出来事の受け手が失敗する |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[大きさで断った投入の受け取り（DslSubmitRejectionListener）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 問い合わせの source の値（UPLOAD・PASTE・RESTORE・null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.2 | └ ほかの道の拒否・ログインしていない拒否 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-5 | **[前の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ プレビューがある |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-5.2 | └ 適用中の DSL がある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1 | **[応答・結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 置いたプレビュー（API は 201。ハッシュ・元・置いた人・まとめ・差分・警告） |  | ◯ |  |  | ◯ | ◯ |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 422 DSL_INVALID・total・誤りの一覧（種類・行・桁・path・言語の文言） | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 誤りは先頭の 100 件・total は全件の数 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 422 で種類 SIZE_LIMIT・その行と上限+1 の桁・ja と en の文言 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 413 DSL_TOO_LARGE（本文を送らなくても断る） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 415 UNSUPPORTED_MEDIA_TYPE |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 401（本文を読む前） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 422 DSL_INVALID・誤り1件（total 1）の種類（UNSUPPORTED_VERSION・SEMANTIC） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.10 | └ 投入し直しても同じハッシュ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.11 | └ 例外をそのまま投げる |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[漏れ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 応答に部品の名前・例外・内部の path・本文の値が出ない | ◯ |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 前のプレビューを保つ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 適用中・プレビュー・履歴が変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-3.3 | └ 表示と状態に置いたプレビューが出る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ プレビューを置かない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 次の表示は解析したモデルを使い、本文を読み直さない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[監査・出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ DSL_SUBMITTED・SUCCESS・操作した人・ハッシュ・元（本文を含まない） |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ DSL_SUBMISSION_REJECTED・FAILURE・拒否の種類・ハッシュ・元 | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ DSL_SUBMISSION_REJECTED・SIZE_LIMIT・ハッシュなし・元・操作した人 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 出さない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[指標・ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 指標 submit・failed |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ WARN が1件出て、操作は成功する |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.3 | └ 指標 submit・rejected |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6 | **[受け取りの結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ UPLOAD と PASTE だけを取り、ほかは null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-6.2 | └ 記録しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslLifecycleTest#submitInvalid` [Unit]
- C02: `DslLifecycleTest#submitValidThenShow`（投入と次の表示を続けて行う流れ。1列にまとめた） [Unit]
- C03: `DslLifecycleTest#submitUnexpectedFailure` [Unit]
- C04: `DslLifecycleTest#oversizedAndBusy`（大きさの拒否の記録の部分。重なりの部分は重い処理の重なりの表） [Unit]
- C05: `DslLifecycleTest#failingListener` [Unit]
- C06: `DslAdminApiIT#submitAndShow` [IT]
- C07・C08: `DslAdminApiIT#invalidSubmission`（en・ja） [IT]
- C09〜C11: `DslAdminApiIT#lineLengthLimit`（上限ちょうど・上限+1 の en・ja） [IT]
- C13: `DslAdminApiIT#unsupportedMediaType` [IT]
- C14・C15: `DslAdminApiIT#tenMegabyteBoundary`（ちょうど・1バイト超え） [IT]
- C16: `DslAdminApiIT#otherLimitsAndAnonymous`（未認証の大きな投入） [IT]
- C17〜C20: `DslAdminApiIT#versionTwoRulesRejectSubmitAndRestore`（`@MethodSource` の4行の投入の部分。戻しの部分は戻しの表。段4で誤りの先頭の種類から、誤り1件と total 1 の確かめにした） [IT]
- C23: `DslAdminApiIT#downloadPreview`（投入し直しの部分） [IT]
- C24: `DslSubmitRejectionListenerTest#sourceFromQuery` [Unit]
- C25: `DslSubmitRejectionListenerTest#ignoresOtherRejections` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C12 `DslAdminApiIT#errorsAreCutAt100`（誤り 105 件で先頭 100 件と total）は、C01 `DslLifecycleTest#submitInvalid`（誤り 120 件で先頭 100 件と total。文言と監査の出来事も見る）と C07（応答の形）に含まれる。切り詰めは `DslLifecycle` の誤りの一覧を作る1か所で、応答に載せる形は誤りの数に依らない。
- 重複候補: C02 と C06 は「検証を通る本文を置き、DSL_SUBMITTED を出す」が同じ（Unit と IT）。IT は監査の行と応答の項目まで見るため価値あり。C02 は表示で本文を読み直さないことを見る点に価値がある。
- 重複候補: C04 と C15 は「大きさで断った投入は SIZE_LIMIT・ハッシュなしで記録」が同じ（Unit と IT）。IT は Content-Length だけで断る配線を見るため価値あり。
- 重複候補: C07 と C08、C10 と C11 は、言語だけが違う同じ要求。言語ごとの文言を見るため残してよいが、ja の側は文言だけを見るため1本にまとめる候補（小さい）。 残した（まとめない）: どちらも1つのメソッドの中で en と ja を続けて比べる（文言が違うこと）ため、メソッドは既に1本ずつで、まとめる先が無い。
- 消した（2巡目 段3）: C21・C22 `DslAdminApiIT#menuDepthBoundaryOverHttp`（深さ 5 は 201・深さ 6 は 422 SEMANTIC の path と文言）。深さの境・6段目の path・行と桁は、部品の `DslSemanticValidatorTest#menuDepthBoundary`（構文の検証も通すことを確かめたうえで、深さ 5 は誤りなし・深さ 6 は1件。`docs/pcl/backend/dsl.md`）が確かめ、API の 422 SEMANTIC と英語の文言（メニューの深さが上限の5段を超える文）は C18（版 2 の決まりの表の深さ 6 の行。投入と戻し）が確かめる。
- 重複候補（ファイルをまたぐ）: C09〜C11 の1行の長さの上限は、`docs/pcl/backend/dsl.md` の読み込みの単体テストと重なる。API の側は応答の形・監査・言語を見るため価値あり。
- 重複候補: C16 は権限の表の未認証の列とも重なる（未認証は 401）。C16 は本文を読む前に断ることを見る点に価値がある。
- 残した（3巡目 層の重なり）: C01（`DslLifecycleTest#submitInvalid`）。誤りを先頭の 100 件に切り詰め、total は全件の数にすること（OU-1.3）を確かめるのはこのテストだけのため（2巡目 段3で `DslAdminApiIT#errorsAreCutAt100` を消したときの残す側）。C07・C08 は誤り1件の応答と監査の行を見る。
- 残した（3巡目 層の重なり）: C02（`#submitValidThenShow`）。投入と表示と DSL_SUBMITTED は C06 に含まれるが、次の表示で解析したモデルを使い本文を読み直さないこと（OU-3.5）と、照合の指標 compare・failed を確かめる IT が無いため。
- 残した（3巡目 層の重なり）: C04（`#oversizedAndBusy`）。大きさで断った投入の記録（SIZE_LIMIT・ハッシュなし）は C15 に含まれるが、同じメソッドの指標 submit・rejected（OU-5.3）と generate・busy（重い処理の重なりの表の C01）を確かめる IT が無いため。

### プレビューの表示・ダウンロード・破棄（GET・DELETE /preview、GET /preview/download）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C04 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[プレビュー]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 無い |  |  |  | ◯ |  |  |  |
| IN | IN-1.2 | └ キャッシュに無く、読めるプレビュー | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 保存済みで、今の検証を通らない（書式の版 1） |  | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-1.4 | └ 保存済みで、メニューが深すぎる |  |  |  |  |  |  | ◯ |
| IN | IN-1.5 | └ 置いたプレビュー |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 表示（GET /preview） | ◯ | ◯ |  | ◯ | ◯ |  |  |
| IN | IN-2.2 | └ ダウンロード（GET /preview/download） |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-2.3 | └ 破棄（DELETE /preview） |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.4 | └ 言語 en |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 404 DSL_PREVIEW_NOT_FOUND |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 表示できる（まとめ） | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 本文を読んで解析し、キャッシュに入れる | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 422 DSL_INVALID・UNSUPPORTED_VERSION（文言に本文の値を含まない） |  | ◯ |  |  | ◯ |  |  |
| OU | OU-1.5 | └ ERROR のログを出さず、行を消さず、キャッシュに入れない |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 200 で保存したバイト列そのもの・application/yaml・attachment の決まったファイル名・nosniff |  |  | ◯ |  |  |  | ◯ |
| OU | OU-1.7 | └ 204 で消え、その後の表示・ダウンロード・破棄は 404 |  |  |  | ◯ |  | ◯ |  |
| OU | OU-1.8 | └ DSL_PREVIEW_DISCARDED（プレビューのハッシュ） |  |  |  | ◯ |  |  |  |
| OU | OU-1.9 | └ 出来事を出さない |  |  |  | ◯ |  |  |  |
| OU | OU-1.10 | └ 内部DB の状態が変わらない |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C04: `DslLifecycleTest#showReadsBodyWhenNotCached` [Unit]
- C06: `DslLifecycleTest#storedPreviewNoLongerValid` [Unit]
- C07: `DslAdminApiIT#downloadPreview`（ダウンロードの部分。投入し直しは投入の表の C23） [IT]
- C08: `DslAdminApiIT#discard`（破棄と、その後の3つの 404 を続けて確かめる。2巡目 段3で、破棄の出来事が1件だけであることと、プレビューが無いときの3つの要求が出来事を出さないことの確かめを足した） [IT]
- C09・C10: `DslAdminApiIT#unreadablePreviewShowAndApply`（表示・最後の破棄。適用の部分は適用の表） [IT]
- C11: `DslAdminApiIT#downloadsReturnStoredBytes`（プレビューの部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C01〜C03 `DslLifecycleTest#noPreview` は C08 の後半（破棄の後の表示・ダウンロード・破棄の 404 と code）に含まれる。同じ「プレビューが無い」の枝（`DslLifecycle#showPreview`・`#downloadPreview`・`#discard` の見つからないときの 404）を通る。出来事を出さないことは、C08 に DSL の監査の行が増えないことの確かめを足してから消した。
- 消した（2巡目 段3）: C05 `DslLifecycleTest#discard`（DSL_PREVIEW_DISCARDED が1件・プレビューのハッシュ）は C08 に含まれる。C08 に、破棄で DSL の監査の行が1件だけ増えることの確かめを足してから消した。
- 重複候補: C06 と C09 は「今の検証を通らない保存済みのプレビューの表示は 422」が同じ（Unit と IT）。C06 はログとキャッシュ、C09 は内部DB の状態を見るため、どちらも価値あり。
- 重複候補: C07 と C11 は「保存したバイト列そのものを返す」が重なる。C11 は今の検証を通らない本文でもそのまま返すことを見るため、意図は別。
- 重複候補（表をまたぐ）: C07 のファイル名は DslDownload の表の C01 と重なる（Unit と IT）。
- 残した（3巡目 層の重なり）: C06（`DslLifecycleTest#storedPreviewNoLongerValid`）。C09 は 422・UNSUPPORTED_VERSION と内部DB の状態を見るが、誤りの文言に本文の値を含まないこと（戻しの表の 2巡目 段3の C03 の「消した」で残す側に挙げたもの）、ERROR のログを出さないこと、キャッシュに入れないこと（OU-1.5）を確かめる IT が無いため。

### DSL の適用（apply・POST /apply）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送る previewId]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 今のプレビューと同じ | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 今のプレビューと違う |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ UUID の形でない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ プレビューが無い（適用した後にもう一度） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[プレビューの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 置いた直後（キャッシュにある） | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ キャッシュに無く、読める |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ キャッシュに無く、今の検証を通らない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2.4 | └ 置いた人が見つからない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[保存の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 写した行が 0（差し替え） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 排他の取得に失敗する（差し替え） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ ほかの内部DB の失敗（差し替え） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 履歴を書いた後に失敗する（テストの差し込み口） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[重なり・監査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 2人の管理者が同時に同じプレビューを適用する（差し込み口で確実に重ねる） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ 監査の書き込みが失敗する |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 で状態（適用中が新しい版・プレビューなし・適用した人） | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 409 DSL_PREVIEW_CHANGED |  |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 400 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 422 DSL_INVALID |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 例外（API は 500 INTERNAL_ERROR） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ 同時の2件のうち1件だけ 200・もう1件は 409 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[適用中のモデル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 新しい版に入れ替わる | ◯ | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-2.2 | └ 変わらない |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-3 | **[保存]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 履歴を 20 件に切り詰める | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 写さない・プレビューを消さない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 履歴の本文を読み直さない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 適用した版を読み直してモデルを作る |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 巻き戻り（履歴 0 件・プレビューが残る）、同じプレビューをあらためて適用できる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.7 | └ 履歴が1件だけ増える |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.8 | └ 内部DB の状態が変わらない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-3.9 | └ 対象DB の写しを読み直さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[監査・出来事・ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ DSL_APPLIED（元） | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 出さない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |
| OU | OU-4.3 | └ ERROR のログが1件（種類と操作した人の鍵・本文の値なし）で、操作は成功する |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-5 | **[指標・応答の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 指標 apply・failed |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 指標 apply・rejected |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-5.3 | └ 置いた人が見つからなければメールは null |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.4 | └ 履歴の先頭が current |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C03: `DslLifecycleTest#applySucceeds` [Unit]
- C04: `DslLifecycleTest#applyWithoutCacheAndUnknownUser` [Unit]
- C05・C06: `DslLifecycleTest#applyConflictsAndFailures`（排他の失敗・ほかの失敗） [Unit]
- C07: `DslLifecycleTest#applyWhenCopyFindsNothing` [Unit]
- C10: `DslLifecycleTest#applyChecksBeforeStoreAndDoesNotReadHistory` [Unit]
- C11〜C14: `DslAdminApiIT#applyAndStale`（古い id・成功・もう一度・UUID でない） [IT]
- C15・C16: `DslAdminApiIT#unreadablePreviewShowAndApply`（適用・別の id。2巡目 段3で、断った適用の誤りの一覧があること・出来事を出さないこと・指標 apply・rejected が2回分増えることの確かめを足した） [IT]
- C17: `DslConcurrencyIT#concurrentApply` [IT]
- C18: `DslConcurrencyIT#failureRollsBack`（失敗と、あらためての適用を続けて確かめる） [IT]
- C19: `DslConcurrencyIT#applySucceedsDespiteAuditFailure` [IT]（2巡目 段1で、もとの `DslAuditWriteFailureIT` から移した。文脈の違いは監査の書き込みを失敗させる差し込み口だけで、ほかのテストでは本物の保存に渡すだけにする）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C01 `DslLifecycleTest#applyWithOtherPreview`（違う previewId は 409・写さない・適用中が変わらない・出来事なし）は C16 に含まれる。どちらもキャッシュに無い previewId で、確かめの前の手順が「今のプレビューと違う」として確かめずに進み、確定の手順（`DslRecordStore#apply`）が今のプレビューの識別と比べて写す前に 409 にする同じ枝を通る。C16 は 409 と code、内部DB の状態（写さない）、適用中が変わらないことを確かめ、2巡目 段3で出来事を出さないことの確かめを足した。C11（古い id）も同じ 409 を確かめる。
- 重複候補: C03 と C12 は「適用で入れ替わり、DSL_APPLIED を出す」が同じ（Unit と IT）。C03 は履歴の切り詰めの呼び出し、C12 は履歴の current を見る。
- 消した（2巡目 段3）: C08 `DslLifecycleTest#applyUnreadablePreviewIs422` は C15 に、C09 `DslLifecycleTest#otherPreviewIdIs409BeforeReading` は C16 に含まれる（同じ入力: キャッシュに無い、今の検証を通らないプレビューを、同じ previewId と別の previewId で適用する）。C15 に、誤りの一覧があること・DSL の監査の行が増えないこと・指標 apply・rejected（C15 と C16 の2回分）の確かめを足してから消した。写さない・消さない・切り詰めない・適用中が変わらないことは、C15・C16 が内部DB の状態と適用中のモデルを読み直して確かめる。
- 重複候補: C02（競り負けの差し替え）と C17（実際の同時の適用）は同じ規則（消した行が 0 なら 409）。C17 は実際の H2 の排他で確かめるため価値あり。
- 重複候補: C06 と C18 は「ほかの内部DB の失敗は例外」が重なる。C18 は実際の巻き戻りを見るため価値あり。
- C19 は監査の書き込みの失敗の扱い（監査ログの決まり）の裏付けのため、消す候補にしない。
- 重複候補（表をまたぐ）: 権限の表の管理者の列（`DslAdminApiIT$AccessControl#adminSucceeds` の POST /apply）は C12 と同じ 200 を確かめる。
- 消した（3巡目 層の重なり）: C02（`DslLifecycleTest#applyLosingTheRace`）と、それだけが ◯ を持っていた行 IN-3.2・OU-3.3 は、C17（`DslConcurrencyIT#concurrentApply`）に含まれる。C17 は2人の管理者が同じプレビューを適用し、差し込み口で両方が写しの後にそろってから進めるため、負けた側は写した後にプレビューの行を消せず（先に確定した側が消した）409 になる（行の排他の待ちが上限で切れた場合も、`DslLifecycle#apply` が同じ 409 に読み替えて巻き戻す。C05）。履歴は1件だけ増え（負けた側の写しと切り詰めは巻き戻る）、DSL_APPLIED は1件だけ増える（負けた側は出来事を出さない）。負けた側が適用中を変えないことは、確定の手順（`DslRecordStore#apply`）が 409 を投げると適用中を入れ替える前に戻る本体の形で決まり、同じ手順の 409（別の previewId）で適用中が変わらないことを C16 が確かめる。
- 残した（3巡目 層の重なり）: C03（`DslLifecycleTest#applySucceeds`）。DSL_APPLIED の出来事の元（OU-4.1）と、状態の適用した人のメールアドレス（OU-1.1）を確かめる IT が無いため。C12 は監査の種類だけを、`DslAdminApiIT#restoreAndApply`（戻しの表の C05）は状態の適用中の元だけを見る。履歴の切り詰めは C09（状態の表）、適用中の入れ替えは C12 も確かめる。
- 残した（3巡目 層の重なり）: C07（`#applyWhenCopyFindsNothing`）。確かめの後に写す行が無くなった場合（写した行が 0）を起こす IT が無く、その場合に 409 でプレビューを消さないこと（OU-3.2）を確かめるのはこのテストだけのため。

### 履歴からの戻し（restore・POST /history/{revisionId}/restore）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C04 | C05 | C06 | C07 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[戻す版]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 履歴にある読める版 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 履歴に無い版 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ UUID の形でない |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 今の検証を通らない版（書式の版 1） |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 履歴の上限で消えた版 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.6 | └ 残っている最も古い版 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.7 | └ 書式の版 2 の決まりに反する版（深さ 6・スキーマなし・スキーマ2つ） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2 | **[状態・要求]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 別のプレビューがある | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 適用中の DSL がある |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.3 | └ 言語 en と ja（同じ版を2回戻す） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3 | **[差し替え・対象DB]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ プレビューを置くときに内部DB が失敗する（差し替え） |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 実際の PostgreSQL で、対象DB に無いカラムを持つ版 |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 201 で RESTORE のプレビュー（ハッシュ・まとめ・照合の警告・置いた人）が今のプレビューを置き換え、キャッシュに入る | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 404 DSL_REVISION_NOT_FOUND |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 400 VALIDATION_FAILED |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 422 DSL_INVALID・UNSUPPORTED_VERSION・total・言語の文言（en と ja で違う） |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 422 DSL_INVALID・誤り1件（total 1）の種類（UNSUPPORTED_VERSION・SEMANTIC）・英語の文言（行ごとの一部。en と ja で違う） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.6 | └ 例外をそのまま投げる |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 差分は戻した表が ADDED・今の適用中の表が REMOVED |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 照合の警告 COLUMN_MISSING（応答に接続先が出ない） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 前のプレビューを保つ（置かない） |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2.2 | └ 適用中は変わらない | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 戻したプレビューを適用すると適用中になり、履歴の先頭が current |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 内部DB の適用中・プレビュー・履歴が変わらない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-3 | **[監査・出来事]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ DSL_SUBMITTED・SUCCESS・元 RESTORE・ハッシュ・操作した人・拒否の種類なし | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 出さない |  | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-4 | **[指標・漏れ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 指標 restore・success | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 指標 restore・rejected |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-4.3 | └ 指標 restore・failed |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 応答に部品の名前・例外・本文の値が出ない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `DslLifecycleTest#restoreSucceeds` [Unit]
- C04: `DslLifecycleTest#restoreUnexpectedFailure` [Unit]
- C05: `DslAdminApiIT#restoreAndApply`（3回の適用・戻し・適用を続けて行う一連の流れ。1列にまとめた） [IT]
- C06・C07: `DslAdminApiIT#restoreUnknown`（無い版・UUID でない。2巡目 段3で、無い版の戻しが指標 restore・rejected を1件増やすことの確かめを足した） [IT]
- C09・C10: `DslAdminApiIT#historyLimit`（消えた版・最も古い版の戻しの部分） [IT]
- C11〜C14: `DslAdminApiIT#versionTwoRulesRejectSubmitAndRestore`（`@MethodSource` の4行の戻しの部分。順に版 1・深さ 6・スキーマなし・スキーマ2つ。en と ja の2回の戻しを1列にまとめた。2巡目 段3で、2回の戻しが指標 restore・rejected を2件増やすことの確かめを足した） [IT]
- C15: `DslTargetDbIT#restoreWarnings` [IT-TC]（PostgreSQL）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C02 `DslLifecycleTest#restoreUnknownRevision`（無い版は 404・置かない・出来事なし・指標 restore・rejected）は C06 に含まれる（同じ「版が見つからない」の枝）。C06 は 404 と code、プレビューが変わらないこと、監査の行の数が変わらないことを確かめ、2巡目 段3で指標の確かめを足した。
- 消した（2巡目 段3）: C03 `DslLifecycleTest#restoreNoLongerValid`（書式の版 1 の版は 422・total 1・誤り1件の UNSUPPORTED_VERSION・置かない・出来事なし・指標 restore・rejected）は C11（版 1 の行）に含まれる（戻しの本体の「今の検証を通らない」の同じ枝）。C11 に指標の確かめを足してから消した。誤りの文言に本文の値を含まないことは、同じ誤りの文言を作る表示の `DslLifecycleTest#storedPreviewNoLongerValid`（表示・ダウンロード・破棄の表の C06。同じ版 1 の本文に目印の値を入れる）が確かめる。
- 消した: C08（`DslAdminApiIT#restoreNoLongerValid`。残す側は C11）。段4で、C08 だけが見ていた確かめ（en と ja の2回の戻し・total 1・誤り1件・英語の文言の一部・en と ja で文言が違う・戻しの監査を出さない・前のプレビューを保つ）を、`#versionTwoRulesRejectSubmitAndRestore` の戻しの確かめに移した。C11 は同じ版 1 の版を戻して、C08 の確かめに加え、内部DB の状態と適用中が変わらないことと、部品の文（`org.`）が出ないことも確かめる。C11 には適用中の DSL があるが、戻しの本体（`DslLifecycle#restore`）は版を読んで検証を通らなければ適用中を見ずに 422 にするため、同じ分岐を通る。C11 の版 1 の行は、投入の側（版 1 の本文を API で投入して 422 UNSUPPORTED_VERSION）がほかの結合テストに無いため残した。C03（Unit）とは層が違う。
- 重複候補: C01 と C05 は「戻すと RESTORE のプレビューに置き換わり、DSL_SUBMITTED を出す」が同じ（Unit と IT）。C05 は適用まで続けるため価値あり。
- 重複候補（表をまたぐ）: C09・C10 は状態・履歴の表の C09（履歴の上限）と同じテストのメソッドの一部。
- 残した（3巡目 層の重なり）: C01（`DslLifecycleTest#restoreSucceeds`）。RESTORE のプレビューへの置き換え・監査の行は C05 に含まれるが、戻した時点で適用中が変わらないこと（OU-2.2）と指標 restore・success（OU-4.1）を確かめる IT が無いため（C05 は戻した後にそのまま適用する）。

### 状態・履歴・適用中のダウンロード（GET /status・/history・/applied/download）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 何も置いていない・適用していない |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 今の版が、起動のときに読めなかった版と同じ |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 今の版が読めた版（覚えていない版・新しく適用した版） | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 同じ本文を 19 回・20 回・21 回適用する |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 適用中が無い |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ 適用中があり、別のプレビューもある |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 適用中が書式の版 1（保存したまま） |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 状態（GET /status） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 履歴（GET /history） |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2.3 | └ 適用中のダウンロード（GET /applied/download） |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[状態]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 適用中なし・プレビューなし・読めない印 false・刈り取ったメニュー 0 |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 読めない印 true |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 読めない印 false | ◯ |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[履歴]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 空 |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 同じ本文でも適用ごとに増え、20 件までで古いものから消え、current は先頭の1件 |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[適用中のダウンロード]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 404 DSL_APPLIED_NOT_FOUND |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 適用中の本文そのもの（プレビューではない）・dsl-applied とハッシュの頭のファイル名 |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ application/yaml・attachment・nosniff・状態のハッシュと一致・接続の値を含まない |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 今の検証を通らなくても保存したバイト列そのもの |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C03〜C05: `DslLifecycleTest#appliedUnreadableMark`（覚える前・覚えた後・新しい版） [Unit]
- C08: `DslAdminApiIT#emptyState` [IT]
- C09: `DslAdminApiIT#historyLimit`（19・20・21 回の履歴の部分） [IT]
- C10・C11: `DslAdminApiIT#downloadApplied`（適用前・適用後） [IT]
- C12: `DslAdminApiIT#downloadsReturnStoredBytes`（適用中の部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3）: C01・C02 `DslLifecycleTest#historyAndStatus`。C01（何も無い状態の適用中なし・プレビューなし・読めない印 false・刈り取ったメニュー 0）は C08 に含まれる（C08 は4つの値を応答で確かめ、履歴が空であることも見る）。C02（今の版だけ current）は C09（20 件の履歴で current は先頭の1件だけ）に含まれる。
- 重複候補: C03 と C05 は同じ OU（印 false）。C05 は新しく適用した版で印が消えることを見る流れの一部で、意図は別。
- 消した（2巡目 段3）: C06・C07 `DslLifecycleTest#downloadApplied` は C10・C11 `DslAdminApiIT#downloadApplied` に含まれる（同じ「適用中が無い」の 404 と code、適用中の本文そのものと dsl-applied とハッシュの頭のファイル名。IT は応答のヘッダーまで見る）。
- 重複候補（表をまたぐ）: C09 の履歴の上限は、リポジトリの表（`DslManageRepositoryIT` の履歴の切り詰め）と重なる。API の側は同じ本文でも履歴が増えることと current を見るため価値あり。
- 重複候補（表をまたぐ）: C03〜C05 の読めない印は UnreadableAppliedRevision の表と重なる。
- 残した（3巡目 層の重なり）: C03〜C05（`DslLifecycleTest#appliedUnreadableMark`）。印が立つことは起動のときの読み込みの表の C08（`DslStartupIT#unreadableAppliedDsl`）が状態の応答で確かめ、印が無いことは C08（この表）が確かめるが、新しく適用した版で印が消えること（C05）を確かめる IT が無いため、メソッドごと残した。

## 権限（管理の API の 401・403・200）

### 未認証の要求

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[API]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ GET /status | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ GET /preview |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ POST /preview |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ DELETE /preview |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ POST /preview/generate |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ GET /preview/download |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ POST /apply |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ GET /applied/download |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ GET /history |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ POST /history/{revisionId}/restore |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[前の状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 適用した版1つと別のプレビュー1つ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 401 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 内部DB のプレビューと履歴の中身が変わらない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ DSL の監査の行が増えない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C10: `DslAdminApiIT$AccessControl#anonymousIsRejected`（`@MethodSource("endpoints")` の 10 本。順に対応。もとの `DslAccessControlIT`） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C11〜C15（`DslAdminApiIT#accessControl`・`#restoreAndAppliedDownloadAccessControl` の未認証の5本。残す側は C01・C03・C07・C10・C08）。認証は要求を受ける前に断るため前の状態に依らず、C01〜C10 が同じ API の 401 と、プレビューと履歴の中身が変わらないこと（プレビューの行の数を含む）まで確かめる。権限ごとの表（もとの `DslAccessControlIT`）は決まりで必要なため残した。
- まとめた: 権限の表のクラス `DslAccessControlIT` は、`DslAdminApiIT` と同じ文脈（`@AdminAccessSpringBootTest`）と同じ準備（DSL の行の片付けと管理者）を起こしていたため、組 `DslAdminApiIT$AccessControl`（`@Nested`）にまとめた（段4）。401・403・200 の行（各 10 本）と一覧の確かめはもとのまま。
- 投入の表の C16（`DslAdminApiIT#otherLimitsAndAnonymous` の未認証の大きな投入）も、POST /preview の 401 を本文を読む前に返すことを確かめる。残した（まとめない）: 本文を送らずに Content-Length だけで 10MB を超える要求で、認証が大きさの判定より先に断ることを確かめる。権限の表の POST /preview（小さな本文）とは入力が違い、表に含まれない（段4で確かめた。`DslAdminApiIT` の直下に残る 401・403 の確かめはこの1つだけ）。

### 管理の権限の無い利用者の要求

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[API]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ GET /status | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ GET /preview |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ POST /preview |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ DELETE /preview |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ POST /preview/generate |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ GET /preview/download |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ POST /apply |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ GET /applied/download |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ GET /history |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ POST /history/{revisionId}/restore |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[前の状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 適用した版1つと別のプレビュー1つ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 403 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ code が ACCESS_DENIED | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ アクセス拒否（NOT_ADMIN・要求のパス）の監査が1件増える | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.4 | └ 内部DB のプレビューと履歴の中身が変わらず、DSL の監査の行が増えない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C10: `DslAdminApiIT$AccessControl#memberIsRejectedAndAudited`（`@MethodSource("endpoints")` の 10 本。順に対応。もとの `DslAccessControlIT`） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C11〜C15（`DslAdminApiIT#accessControl`・`#restoreAndAppliedDownloadAccessControl` の管理者でない利用者の5本。残す側は C01・C03・C05・C10・C08）。管理の権限の判定は前の状態に依らず、C01〜C10 が同じ API の 403 と、code・アクセス拒否の監査・状態が変わらないことまで確かめる。
- [要確認: 「要る権限だけを欠く利用者」（Testing Posture の共通の形）として、管理の権限だけを欠き、ほかの権限を持つ利用者を使っているか。`AdminTestUsers#createNonAdmin` の作る利用者の権限による]

### 管理者の要求

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[API]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ GET /status | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ GET /preview |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ POST /preview |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ DELETE /preview |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ POST /preview/generate |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.6 | └ GET /preview/download |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.7 | └ POST /apply |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.8 | └ GET /applied/download |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.9 | └ GET /history |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.10 | └ POST /history/{revisionId}/restore |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[前の状態]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 適用した版1つと別のプレビュー1つ（対象DB は設定しない） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3 | **[一覧の確かめ]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 確かめる API の一覧そのもの |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ 201 |  |  | ◯ |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 204 |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 503 TARGET_DB_UNCONFIGURED（設定が無いときの API 自体の結果） |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[一覧]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 一覧が 10 本で重なりが無い |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C10: `DslAdminApiIT$AccessControl#adminSucceeds`（`@MethodSource("endpoints")` の 10 本。順に対応。もとの `DslAccessControlIT`） [IT]
- C11: `DslAdminApiIT$AccessControl#coversEveryApi` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ）: C01〜C10 の成功は、操作ごとの表の API の成功の列（投入の C06・適用の C12・戻しの C05・生成の C05 など）と重なる。残した（まとめない）: 権限の表は決まりで必要（200 の行は全部残す）。操作ごとの列は応答・監査・状態まで見るため、片方を消す形は段4のまとめ方に当たらない。
- C11 は一覧の抜けを見る確かめで、API の振る舞いは見ない。2巡目 段3で、一覧の 10 個の名前を写して比べる部分（一覧そのものの写しで、口が増えても気づけない）をやめ、10 本で重なりが無いことだけを確かめる形にした。401・403・200 の行（C01〜C10 と、未認証・管理の権限の無い利用者の表）は変えていない。

## 文言・ログ・指標・重なり

### DslErrorMessages（誤りの文言）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[誤り]** |  |  |  |  |
| IN | IN-1.1 | └ U2 のすべての文言の鍵 | ◯ |  |  |  |
| IN | IN-1.2 | └ 引数を持つ誤り（表にカラムが無い） |  | ◯ |  |  |
| IN | IN-1.3 | └ 知らない鍵の誤り |  |  | ◯ |  |
| IN | IN-1.4 | └ 1行の長さの上限の誤り（行と上限の値） |  |  |  | ◯ |
| IN | IN-2 | **[言語]** |  |  |  |  |
| IN | IN-2.1 | └ ja | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ en | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[文言]** |  |  |  |  |
| OU | OU-1.1 | └ 日本語と英語の文がある | ◯ |  |  |  |
| OU | OU-1.2 | └ 引数を埋めた文 |  | ◯ |  |  |
| OU | OU-1.3 | └ 決まった一般の文 |  |  | ◯ |  |
| OU | OU-1.4 | └ その行を先・上限を後に埋めた文で、項目の行もその行 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `DslErrorMessagesTest#everyMessageKeyHasTexts`（すべての鍵・引数・知らない鍵） [Unit]
- C04: `DslErrorMessagesTest#lineLimitMessageUsesTheLine` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ）: C04 は投入の表の C10・C11（`DslAdminApiIT#lineLengthLimit`）の文言の確かめと重なる（Unit と IT）。IT は応答に載ることを見るため価値あり。
- まとめた（2巡目 段3）: C01〜C04 は `DslLifecycleTest` に置かれていたが、対象は DslErrorMessages のため、`DslErrorMessagesTest` へ移した（確かめは変えていない）。

### 操作のログと指標（DslOperationMetrics）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |
| IN | IN-1.1 | └ 検証を通る投入 | ◯ |  |
| IN | IN-1.2 | └ 検証を通る投入と、無いプレビューの適用（想定内の失敗） |  | ◯ |
| IN | IN-1.3 | └ これまでの操作で記録したすべての指標 | ◯ |  |
| OU | OU-1 | **[操作のログ]** |  |  |
| OU | OU-1.1 | └ 操作ごとに INFO が1件で、操作・結果・ハッシュの頭・元・時間の鍵を持つ | ◯ | ◯ |
| OU | OU-1.2 | └ ログに本文の値・表の名前・接続先が出ない | ◯ | ◯ |
| OU | OU-1.3 | └ 想定内の失敗の操作は rejected と出る |  | ◯ |
| OU | OU-1.4 | └ 想定内の失敗の例外のログは WARN でスタックトレースなし |  | ◯ |
| OU | OU-2 | **[指標]** |  |  |
| OU | OU-2.1 | └ タグは operation と outcome だけで、値は決まった語だけ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `DslLifecycleTest#metricsAndLogs` [Unit]
- C02: `DslAdminApiIT#logs` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C02 は「投入の INFO の鍵と、本文を出さない」が同じ（Unit と IT）。C02 は例外の変換の WARN まで見るため価値あり。C01 の INFO の鍵の確かめを C02 にまとめ、C01 は指標のタグの確かめに絞る候補。
- 残した（3巡目 層の重なり）: C01（`DslLifecycleTest#metricsAndLogs`）。INFO の鍵と本文を出さないことは C02 に含まれるが、指標のタグが operation と outcome だけで値が決まった語だけであること（OU-2.1）と、INFO の水準・ハッシュの頭が 12 文字であることを確かめる IT が無いため（C02 はハッシュの鍵があることだけを見る）。

### 重い処理の重なり（DSL_BUSY）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[重なり]** |  |  |
| IN | IN-1.1 | └ 重い処理の重なりを指標だけに記録する（直接呼ぶ） | ◯ |  |
| IN | IN-1.2 | └ 生成の途中（差し込み口で止める）に、別の管理者が投入・表示・生成・戻しを送る |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.1 | └ 指標 generate・busy | ◯ |  |
| OU | OU-1.2 | └ 4つとも 503 DSL_BUSY |  | ◯ |
| OU | OU-1.3 | └ 状態が変わらず、監査の出来事を出さない |  | ◯ |
| OU | OU-1.4 | └ 止めた生成は 201 で終わり、その後の表示は 200（許可を返している） |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslLifecycleTest#oversizedAndBusy`（重なりの部分） [Unit]
- C02: `DslConcurrencyIT#busy`（4つの要求を1列にまとめた） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（Unit は指標の記録、IT は要求の断りを見る）。
- 残した（3巡目 層の重なり）: C01（`DslLifecycleTest#oversizedAndBusy` の重なりの部分）。指標 generate・busy を確かめる IT が無いため（C02 は応答・状態・監査だけを見る）。

## プレビューの照合・要約・違い

### DslReconciler（対象DB との照合の警告）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象DB の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 写しがある（差し替え。PostgreSQL・スキーマ public） | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 設定が無い |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.3 | └ 使えない（すべての理由） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 実際の PostgreSQL（見本の表） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.5 | └ 接続を受けて応答しない実際の相手 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 写しのスキーマの名前が、伏せたい設定の名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[DSL と写しの違い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DSL の表が写しに無い | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ DSL のカラムが写しに無い | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 型の名前が違う | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 長さが違う | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 小数の桁が違う | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 精度だけがあり桁が無い型で、精度が違う |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ longtext の長さが DSL の整数の範囲を超える・型の名前の大文字小文字だけが違う（ほかは一致） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ DSL のスキーマの名前が設定と違う |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  |
| IN | IN-2.9 | └ DSL のスキーマの名前が大文字小文字だけ違う |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[言語・部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ ja | ◯ |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ en |  | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ 文言の差し込みの関数に、埋める値が足りない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[警告]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ DSL の順に、種類（TABLE_MISSING・COLUMN_MISSING・TYPE_MISMATCH）と path | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 言語の文言で、型の違いは DSL と対象DB の両方の表記を含む | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ TARGET_UNCONFIGURED が1件・path なし |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ TARGET_UNAVAILABLE が1件・理由に合う文言（応答なし・接続できない） |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 警告なし |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ SCHEMA_MISMATCH が1件・DSL のスキーマの path・表を照合しない |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 文言に DSL のスキーマの名前だけを含み、設定のスキーマの名前を含まない |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.8 | └ 接続先（ホスト・jdbc・アカウント）を含まない |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.9 | └ 埋める値の無い箇所はそのまま残す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 精度だけの型の表記（桁を付けない） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ 表示は 10 秒未満で返り、状態・ダウンロード・適用・履歴・投入・破棄も使える |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.12 | └ プレビューは置かれる（201） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `DslReconcilerTest#threeKindsOfWarnings`（5つの違いを1つの写しで確かめ、順も見るため1列にまとめた） [Unit]
- C02: `DslReconcilerTest#englishMessages` [Unit]
- C04: `DslReconcilerTest#unavailable`（`@EnumSource` のすべての理由。理由で文言が分かれるが同じ確かめのため1列にまとめた） [Unit]
- C05・C06: `DslReconcilerTest#noWarningsWhenMatching`（一致・差し込みの関数） [Unit]
- C07: `DslReconcilerTest#precisionWithoutScale` [Unit]
- C08: `DslReconcilerTest#schemaMismatchComparesNoTables` [Unit]
- C09・C10: `DslReconcilerTest#schemaMismatchHidesTheConfiguredName`（伏せる・大文字小文字を区別） [Unit]
- C11: `DslTargetDbIT#reconcileWarnings` [IT-TC]（PostgreSQL）
- C12・C13: `DslTargetDbIT#schemaMismatchWarning`（ja の投入・en の表示） [IT-TC]（PostgreSQL）
- C14: `DslTargetDbIT#unresponsiveTarget`（表示とほかの操作の部分） [IT-TC]（PostgreSQL）
- C15: `DslAdminApiIT#submitAndShow`（警告の部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C11 は「欠けた表・欠けたカラム・型の違いが警告になる」が同じ（Unit と IT-TC）。IT は実際の情報スキーマの値で照合するため価値あり。
- 重複候補: C08・C09 と C12・C13 は「スキーマの名前の違いは SCHEMA_MISMATCH 1件で、設定の名前を出さない」が同じ（Unit と IT-TC）。IT は応答の形で確かめるため価値あり。C12 と C13 は言語だけが違う（小さい）。
- 重複候補: C03 と C15 は「設定なしは TARGET_UNCONFIGURED 1件・path なし」が同じ（Unit と IT）。生成の表の C01（`DslLifecycleTest#generatePlacesPreview`）と戻しの表の C01 も同じ警告を見る。
- 重複候補: C04 と C14 は「使えない対象DB は TARGET_UNAVAILABLE」が同じ（Unit と IT-TC）。C14 は待ちの打ち切りと、ほかの操作が使えることを見るため価値あり。
- 対象DB の接続情報を出さない決まり（Forbidden）の裏付けとして、C03・C04・C09・C12〜C14 は消す候補にしない。
- 消した（3巡目 層の重なり）: C03（`DslReconcilerTest#unconfigured`）は C15（`DslAdminApiIT#submitAndShow` の警告。設定なしで TARGET_UNCONFIGURED が1件・path なし。調べの報告の「同じことを確かめる側」の外）に含まれる。C03 の接続先を含まないこと（OU-1.8）は、設定が無い入力では本体に接続先の値が無く（文言は決まった文）、目印の値も入力に入っていなかったため、この入力では意味を持たない。そのため、上の行の「消す候補にしない」から C03 を外した。接続先を含まないことは、接続先のある入力の C04・C12〜C14 が確かめる。
- 残した（3巡目 層の重なり）: C01（`DslReconcilerTest#threeKindsOfWarnings`）。C11 は表とカラムの欠けと長さの違いを DSL の順に見るが、型の名前の違いと小数の桁の違い（IN-2.3・IN-2.5）と、日本語の文言・型の違いの表記（OU-1.2）を確かめる IT が無いため。
- 残した（3巡目 層の重なり）: C04（`#unavailable`）。C14 は応答しない相手（1つの理由）で TARGET_UNAVAILABLE を見るが、理由ごとの文言（応答なし・接続できない）を確かめる IT が無いため。
- 残した（3巡目 層の重なり）: C08（`#schemaMismatchComparesNoTables`）。C12 は SCHEMA_MISMATCH が1件で path とスキーマの名前を含み、表を照合しないことを見るが、日本語の文言の全体を確かめる IT が無いため。
- 残した（3巡目 層の重なり）: C09・C10（`#schemaMismatchHidesTheConfiguredName`）。設定の名前を出さないこと（C09）は C12・C13 も見るが、スキーマの名前を大文字小文字を区別して比べること（C10。IN-2.9）を確かめる IT が無いため、メソッドごと残した。

### DslSummaryCalculator（プレビューの要約）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL]** |  |  |  |  |
| IN | IN-1.1 | └ 見本の DSL（入れ子のメニュー・ビュー・en の表示名が1つ欠ける） | ◯ |  |  |  |
| IN | IN-1.2 | └ 表示名の欠けが 103 件（メニュー・表・101 のカラム） |  | ◯ |  |  |
| IN | IN-1.3 | └ スキーマの ja の表示名とメニューの ja の表示名が欠ける |  |  | ◯ |  |
| IN | IN-1.4 | └ 1つの表と2つのカラム（API で投入） |  |  |  | ◯ |
| OU | OU-1 | **[数]** |  |  |  |  |
| OU | OU-1.1 | └ スキーマ・表・ビュー・カラムの数 | ◯ |  | ◯ | ◯ |
| OU | OU-2 | **[メニューの木]** |  |  |  |  |
| OU | OU-2.1 | └ DSL の順で、末端がスキーマと表の組を指す | ◯ |  | ◯ | ◯ |
| OU | OU-3 | **[表示名の欠け]** |  |  |  |  |
| OU | OU-3.1 | └ 欠けた表示名の path と言語の一覧と total | ◯ |  |  |  |
| OU | OU-3.2 | └ 先頭 100 件に切り、total は全件・メニュー→表→カラムの順 |  | ◯ |  |  |
| OU | OU-3.3 | └ スキーマの表示名の欠けがメニューより先 |  |  | ◯ |  |
| OU | OU-3.4 | └ 欠け 0 件 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslSummaryAndDiffTest#summaryOfTheSample` [Unit]
- C02: `DslSummaryAndDiffTest#missingDisplayNamesAreCutAt100` [Unit]
- C03: `DslSummaryAndDiffTest#summaryCountsSchemasAndTheirLabels` [Unit]
- C04: `DslAdminApiIT#submitAndShow`（要約の部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C04 は「数とメニューの木」が重なる（Unit と IT）。IT は応答の項目の名前を見るため価値あり。
- 100 件で切る値の型の決まりは、プレビューの値の表（`DslManageDomainTest#previewValueRules`）でも確かめる。

### DslDiffCalculator（適用中との違い）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[適用中]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 無い | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-1.2 | └ ある |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2 | **[プレビューとの違い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 表とカラムがすべて新しい | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 表が足される・消える・変わらない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 変わった表の中でカラムが足される・消える・表示名と一覧の順が変わる |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 表の表示名とビューの印だけが変わる |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 型の名前・長さ・精度・桁が変わる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ int が int unsigned になる（生成し直し） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 主キーだけが変わる |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 外部キーだけが変わる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ スキーマ（表示名あり）が新しい |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.10 | └ スキーマの名前が変わる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.11 | └ スキーマの表示名だけが変わる |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.12 | └ スキーマは同じで表だけが変わる |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.13 | └ 3回適用した後に、2つ前の版を戻す（API） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[スキーマ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ appliedExists が false で、スキーマ（表示名つき）とすべての表・カラムが ADDED | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-1.2 | └ 新しい名前のスキーマが ADDED・前のスキーマが自分の表示名と表とともに REMOVED |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ スキーマが CHANGED・表は UNCHANGED |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ スキーマは UNCHANGED・表が CHANGED（表の変化は表の行に出す） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[表]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ADDED・REMOVED・UNCHANGED をすべて並べ、変わらない表のカラムは並べない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ CHANGED で、カラムは並べない |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ CHANGED で、カラムの CHANGED（変わった項目の名前）・ADDED・REMOVED を並べる |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 戻した表が ADDED・今の表が REMOVED |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[カラムの変わった項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ DSL の鍵の名前（dbType.name・length・precision・scale） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ dbType.name だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `DslSummaryAndDiffTest#everythingAddedWithoutApplied` [Unit]
- C02: `DslSummaryAndDiffTest#tableKinds` [Unit]
- C03: `DslSummaryAndDiffTest#columnKinds` [Unit]
- C04: `DslSummaryAndDiffTest#tableItemsOnly` [Unit]
- C05: `DslSummaryAndDiffTest#typeItemNames` [Unit]
- C06: `DslSummaryAndDiffTest#unsignedNameShowsAsTypeDifference` [Unit]
- C07・C08: `DslSummaryAndDiffTest#keysOnly`（主キー・外部キー） [Unit]
- C09: `DslSummaryAndDiffTest#schemaAddedWithoutApplied` [Unit]
- C10: `DslSummaryAndDiffTest#renamedSchemaIsAddedAndRemoved` [Unit]
- C11・C12: `DslSummaryAndDiffTest#schemaChangedOnlyByLabel`（表示名だけ・表だけ） [Unit]
- C13: `DslAdminApiIT#submitAndShow`（違いの部分） [IT]
- C14: `DslAdminApiIT#restoreAndApply`（違いの部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C09・C13 は「適用中が無ければすべて ADDED」が同じ。C01 と C09 は同じ層（Unit）で、C09 はスキーマの表示名を見る点だけが足される。C01 と C09 をまとめる候補。C13 は IT で応答の形を見るため価値あり。 残した（まとめない）: C01 は表とカラムがすべて ADDED になること、C09 はスキーマの名前・表示名と表が ADDED になることを見る別の確かめで、入力（スキーマの表示名の有無）も違うため、データだけが違う同じ形ではない。片方を消す形は段4のまとめ方に当たらない。
- 重複候補: C07 と C08 は同じ OU（表が CHANGED）で、変わる鍵の種類だけが違う。残してよい（小さい）。
- 重複候補: C02 と C14 は「足された表と消えた表」が重なる（Unit と IT）。

### DslPreviewCache（解析したモデルの置き場）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[キャッシュ]** |  |
| IN | IN-1.1 | └ 空・入れた id・別の id・消した後に引く | ◯ |
| OU | OU-1 | **[結果]** |  |
| OU | OU-1.1 | └ 同じ previewId のときだけモデルを返し、ほかと消した後は空 | ◯ |

#### 2. 列とテストの対応表
- C01: `DslSummaryAndDiffTest#cacheMatchesPreviewId` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ）: キャッシュに入れる・読まないことは、投入の表の C02 と表示の表の C04 でも業務処理を通して確かめる。

## 起動のときの読み込み

### DslStartupLoader（起動のときの適用中の DSL の読み込み）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[保存した適用中の版]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 履歴が無い | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 読める最新の版 |  | ◯ |  |  | ◯ |  | ◯ |  |  |
| IN | IN-1.3 | └ 今の検証を通らない版（書式の版 1・本文に目印） |  |  | ◯ |  |  | ◯ |  | ◯ |  |
| IN | IN-1.4 | └ メニューが深すぎる版（深さ 7・6。目印の名前を含む） |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2 | **[前の覚え]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 読めない印を覚えている | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 刈り取った数を覚えている |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3 | **[起動の形]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 起動の後の処理を直接呼ぶ（部品は差し替え） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-3.2 | └ 同じ内部DB でアプリ全体を起動し直す（C08・C09 は、前の状態を Flyway と SQL だけで作ってから起動する） |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[適用中]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 無し | ◯ |  | ◯ |  |  |  | ◯ | ◯ |  |
| OU | OU-1.2 | └ 最新の版のモデル |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.3 | └ 深すぎる枝を刈り取ったモデル（見えるメニューだけが残る） |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-2 | **[覚え]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読めない印を消す | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ その版の読めない印を覚える |  |  | ◯ |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ その版の刈り取った数を覚える |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 刈り取った数を消す |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-3 | **[ログ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ ログを出さない |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ ERROR が1件・決まった文・スタックトレースなし・ハッシュの頭と誤りの種類だけで本文の値なし |  |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ WARN が1件・ハッシュの頭・刈り取った数・上限だけで、表の名前と表示名なし |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-4 | **[起動と状態]** |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ アプリが起動し、ヘルスチェックが 200 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.2 | └ 状態は appliedUnreadable が true・prunedMenuItems が 0 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.3 | └ 状態は appliedUnreadable が false・prunedMenuItems が刈り取った数 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.4 | └ 状態の prunedMenuItems が 0 |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `DslStartupLoaderTest#noHistory` [Unit]
- C02: `DslStartupLoaderTest#latestRevisionIsLoaded` [Unit]
- C03: `DslStartupLoaderTest#unreadableRevision` [Unit]
- C04: `DslStartupLoaderTest#tooDeepMenuIsPrunedWithOneWarning` [Unit]
- C05: `DslStartupLoaderTest#readWithoutPruningClearsTheCount` [Unit]
- C06: `DslStartupLoaderTest#unreadableRevisionClearsTheCount` [Unit]
- C07: `DslStartupIT#restartKeepsTheAppliedDsl`（履歴なしの起動・適用・起動し直しを続けて行う流れ。1列にまとめた） [IT]
- （2巡目 段1）C08・C09 は、移行と1行の追加のためだけにアプリを1回起動して閉じていた前の段を、アプリと同じ設定の Flyway の移行と JDBC の INSERT に代えた（確かめるのは、その後に起動したアプリだけで、確かめは変わらない。DSL の表は利用者の表を参照しない）。アプリの起動が6回から4回になる。
- C08: `DslStartupIT#unreadableAppliedDsl` [IT]
- C09: `DslStartupIT#tooDeepAppliedDsl` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C08 は「読めない版は ERROR 1件で適用中なしで起動する」が同じ（Unit と IT）。C08 はアプリが健全に起動し状態に印が出ることを見るため価値あり。
- 重複候補: C04 と C09 は「深すぎるメニューは刈り取って WARN 1件」が同じ（Unit と IT）。C09 は状態の数まで見るため価値あり。
- 重複候補: C01・C02 と C07 は「履歴なしは適用中なし・最新の版を読む」が同じ（Unit と IT）。C07 は起動し直しで保たれることを見るため価値あり。
- 重複候補: C06 は C03 に「前の刈り取った数を消す」を足しただけ。C03 にまとめる候補（同じ層。小さい）。 残した（まとめない）: C03 は ERROR のログと伏せ字・覚えた版を、C06 は前の刈り取った数を消すことを見る別の確かめで、片方を消す形は段4のまとめ方に当たらない。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01〜C04 は、どれも IT が表明しない結果を持つため消さなかった。
  - C01（`#noHistory`）: 履歴が無いと前に覚えた読めない版の印を消すこと（C07 は新しく起動したアプリで、前の印が無い）。
  - C02（`#latestRevisionIsLoaded`）: 読めた版で前の印を消すことと、ログを出さないこと（C07 はログを見ない）。
  - C03（`#unreadableRevision`）: ERROR にスタックトレースが無いこと（C08 は水準・ハッシュの頭・誤りの種類・本文を出さないことを見るが、スタックトレースを見ない）。
  - C04（`#tooDeepMenuIsPrunedWithOneWarning`）: WARN の鍵がハッシュ・刈り取った数・深さの上限の3つだけであること（C09 は3つの鍵の値があることを見るが、ほかの鍵が無いことを見ない）。

### UnreadableAppliedRevision（起動のときに読めなかった版の覚え）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[覚えている内容]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 何も覚えていない | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ ある版の読めない印を覚えた |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 印を覚えた後に消した |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 2つの版を順に覚えた |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ ある版の刈り取った数を覚えた |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.6 | └ 同じ版で刈り取った数と読めない印を交互に覚え、最後に消す |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[問い合わせ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 別の版 | ◯ |  |  | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ null |  | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 覚えた版（同じ値の別の UUID を含む） |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.4 | └ 刈り取った数に 1 未満を渡す |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[読めない印]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ false | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ true |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 後に覚えた版だけ true |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[刈り取った数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 0 |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-2.2 | └ 覚えた数 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 後に覚えたほうだけが残り、消すと 0 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.4 | └ IllegalArgumentException |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `UnreadableAppliedRevisionTest#emptyAtFirst`（別の版・null） [Unit]
- C03・C04: `UnreadableAppliedRevisionTest#onlyTheRememberedId`（覚えた版・別の版） [Unit]
- C05: `UnreadableAppliedRevisionTest#nullCurrentRevision` [Unit]
- C06・C07: `UnreadableAppliedRevisionTest#clearAndReplace`（消した後・覚え直し） [Unit]
- C08〜C10: `UnreadableAppliedRevisionTest#prunedCountOnlyForTheRememberedRevision`（覚える前・覚えた版・ほかの版と null） [Unit]
- C11: `UnreadableAppliedRevisionTest#unreadableAndPrunedReplaceEachOther`（交互に覚えて消す一連の流れ。1列にまとめた） [Unit]
- C12: `UnreadableAppliedRevisionTest#prunedCountBelowOneIsRefused` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C05 は「null の問い合わせは false」が同じ（覚えたものの有無だけが違う）。同じ層・同じクラスのため、どちらかにまとめる候補（小さい）。 残した（まとめない）: 前提（覚えたものの有無）が違う1行ずつの小さなテストで、表にすると読みにくくなる。片方を消す形は段4のまとめ方に当たらない。
- 重複候補（表をまたぐ）: 状態の表の C03〜C05（`DslLifecycleTest#appliedUnreadableMark`）と起動の表の C01〜C06 は、この覚えを業務処理を通して確かめる。

## repository

### DslPreviewRepository（プレビューの保存）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[内部DB の状態と操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空の表 | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 2回続けて置く（本文・ハッシュ・元・置いた人・時刻が違う） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 固定の鍵でない行を直接足す |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 違う previewId で消す |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 同じ previewId で消す |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ プレビューの参照を読む（文を記録する） |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 10MB のランダムなバイト列を置いて本文を読む |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 別の接続が未確定の行を持つ間に置き、別の接続が確定する |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 別の接続が未確定の行を待ちの上限を超えて持つ間に置く |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ 1回目に置く・2回目に置く（文と接続を数える） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 参照も本文も空 | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 行は1つで、後に置いたものだけが残る |  | ◯ |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ DataIntegrityViolationException |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 消した行が 0 |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 消した行が 1 で、その後の参照は空 |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 本文の列を SELECT しない |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ 本文をバイト単位で同じに読み戻す |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 置いた側が 1 行を書き、後に確定した側（置いた側）が残る |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.9 | └ 排他の上限切れとして分類できる失敗になり、別の接続の行が残る |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.10 | └ 1回目は文 2 つ（更新と追加）・接続 1・2回目は文 1 つ（更新）・接続 1 で、行は1つ |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslManageRepositoryIT#emptyTables`（プレビューの部分） [IT]
- C02: `DslManageRepositoryIT#placeReplacesTheSingleRow` [IT]
- C03: `DslManageRepositoryIT#onlyTheFixedSlot` [IT]
- C04・C05: `DslManageRepositoryIT#deleteByPreviewIdCountsRows`（違う id・同じ id） [IT]
- C06: `DslManageRepositoryIT#projectionsDoNotReadTheBody`（プレビューの部分。文の数の確かめは履歴の分と合わせて1回） [IT]
- C07: `DslManageRepositoryIT#tenMegabytesRoundTrip`（プレビューの部分） [IT]
- C08: `DslPreviewPlaceConcurrencyIT#laterPlaceWinsAfterTheEarlierCommits` [IT]
- C09: `DslPreviewPlaceConcurrencyIT#waitTimeoutIsALockFailure` [IT]
- C10: `DslPreviewStatementCountIT#statementCounts`（1回目と2回目を続けて確かめる） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C10 は「2回置くと行は1つで後のものが残る」が重なる（同じ層・別のクラス）。C10 は文と接続の数を見るため意図は別。C02 は C10 にまとめる候補（小さい）。 残した（まとめない）: テストのクラスと Spring の文脈が違い（`DslManageRepositoryIT` は文の記録の設定、`DslPreviewStatementCountIT` は文の数え）、1クラスにすると文脈が2つ起動するだけで得が無い。
- 重複候補（表をまたぐ）: C07 の 10MB の読み戻しは、投入の表の C14（`DslAdminApiIT#tenMegabyteBoundary` のちょうど 10MB）と重なる。API の側は大きさの判定の境界を見るため意図は別。
- C08・C09 は待ち合わせで重なりを確実に作る確かめで、実時刻の sleep を合否に使わない（Testing Posture）。

### DslAppliedRevisionRepository（適用の履歴の保存）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[内部DB の状態と操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空の表 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 無い previewId から写す・無い版の本文を読む |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ プレビューを写す |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 同じ適用の時刻の版が2つと、それより前の時刻の版を順に足す |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 20 件のときに上限 20 で切り詰める |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 21 件のときに上限 20 で切り詰める |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 上限 0 で切り詰める |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 今の版と履歴の参照を読む（文を記録する） |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.9 | └ 10MB のランダムなバイト列のプレビューを写して本文を読む |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 今の版の参照も本文も空 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 写した行が 0・本文は空 |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 本文・ハッシュ・元を保ち、適用した人と時刻を持つ今の版になる |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 今の版は適用の時刻の新しいもの（同じなら後に足したもの）・一覧は足した順の新しい順 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 消した行が 0 |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 最も古い1件だけを消し、20 件が残る |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ InvalidDataAccessApiUsageException |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ 本文の列を SELECT しない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ 本文をバイト単位で同じに読み戻し、ハッシュを保つ |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslManageRepositoryIT#emptyTables`（履歴の部分） [IT]
- C02・C03: `DslManageRepositoryIT#copyFromPreview`（写さない・写す） [IT]
- C04: `DslManageRepositoryIT#currentAndListOrder` [IT]
- C05〜C07: `DslManageRepositoryIT#deleteOlderThanNewest`（20 件・21 件・上限 0） [IT]
- C08: `DslManageRepositoryIT#projectionsDoNotReadTheBody`（履歴の部分） [IT]
- C09: `DslManageRepositoryIT#tenMegabytesRoundTrip`（履歴の部分） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ）: C05・C06 は状態・履歴の表の C09（`DslAdminApiIT#historyLimit`）と「20 件までで古いものから消える」が重なる（どちらも IT）。API の側は 21 回の適用でアプリを通すため時間がかかる。リポジトリの側は境界を直接見るため、API の側の件数の確かめをリポジトリにまとめ、API は current と戻しの 404 に絞る候補。
- 重複候補（表をまたぐ）: C02 の「写した行が 0」は、適用の表の C07（`DslLifecycleTest#applyWhenCopyFindsNothing`）の差し替えの前提を実際の DB で裏付ける。

### 内部DB の移行（版 5・6）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 |
| :--- | :--- | :--- | :---: |
| IN | IN-1 | **[起動]** |  |
| IN | IN-1.1 | └ アプリの起動のときの移行 | ◯ |
| OU | OU-1 | **[移行の結果]** |  |
| OU | OU-1.1 | └ 版 5 と 6 の移行が成功している | ◯ |
| OU | OU-1.2 | └ 監査の表の4つの列（操作した人・ハッシュ・元・拒否の種類）が NULL を許す | ◯ |
| OU | OU-1.3 | └ プレビューと履歴の本文の列が BLOB | ◯ |

#### 2. 列とテストの対応表
- C01: `DslManageRepositoryIT#migrationsApplied` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

## 内部DB を PostgreSQL にした結合テスト

### DSL の投入と適用の代表の流れ（内部DB が PostgreSQL）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |  |
| IN | IN-1.1 | └ 何も無い状態で状態を読む | ◯ |  |  |  |
| IN | IN-1.2 | └ 管理者が検証を通る本文を投入し、そのプレビューを適用する | ◯ |  |  |  |
| IN | IN-1.3 | └ 管理者が検証を通らない本文を投入する |  | ◯ |  |  |
| IN | IN-1.4 | └ 管理の権限の無い利用者が投入する |  |  | ◯ |  |
| IN | IN-1.5 | └ 未認証で投入する |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ 適用中なし・プレビューなし・読めない印 false | ◯ |  |  |  |
| OU | OU-1.2 | └ 201 のプレビュー（元・ハッシュ・まとめの数）・適用は 200・状態に適用中がありプレビューなし・履歴は 200 | ◯ |  |  |  |
| OU | OU-1.3 | └ DSL_SUBMITTED と DSL_APPLIED の監査が1件ずつ増える | ◯ |  |  |  |
| OU | OU-1.4 | └ 422 DSL_INVALID |  | ◯ |  |  |
| OU | OU-1.5 | └ 403 |  |  | ◯ |  |
| OU | OU-1.6 | └ 401 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PgDslFlowIT#placesAndApplies`（状態・投入・適用・状態・履歴を続けて行う流れ。1列にまとめた） [Pg-IT]
- C02〜C04: `PgDslFlowIT#failures`（3つの要求） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 対象は投入・適用・権限の表と同じ API だが、明示の指定で流す別の組（Pg-IT）のため、ここに分けて置いた。
- 重複候補（表をまたぐ）: C01 は投入の表の C06・適用の表の C12、C02 は投入の表の C07、C03・C04 は権限の表と同じ組を、内部DB を PostgreSQL にして確かめる。内部DB の PostgreSQL の経路を実際の PostgreSQL で確かめる決まり（Mandated）のため、消す候補にしない。

## 構造の検査

### 構造の決まり（dslmanage と dslmanage.generate の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[検査の対象（本体のクラス）]** |   |   |   |
| IN | IN-1.1 | └ dslmanage.generate のクラス | ◯ | ◯ |   |
| IN | IN-1.2 | └ dslmanage のクラス |   |   | ◯ |
| OU | OU-2 | **[層とデータベース]** |   |   |   |
| OU | OU-2.1 | └ generate の下に下位のパッケージが無く（web・repository を持たない）、web・repository の層・JDBC・JPA・トランザクションの部品に依存しない | ◯ |   |   |
| OU | OU-2.2 | └ Transactional（2種類）はクラスにもメソッドにも dslmanage.service の外で付かない |   |   | ◯ |
| OU | OU-3 | **[YAML の部品]** |   |   |   |
| OU | OU-3.1 | └ SnakeYAML の型を作る部品・Jackson の YAML・snakeyaml-engine と、読み込みの口を持つ Yaml を使わない |   | ◯ |   |

#### 2. 列とテストの対応表
- C02: `DslManageGenerateBoundaryArchitectureTest#noWebRepositoryOrDatabase` [Arch]
- C03: `DslManageGenerateBoundaryArchitectureTest#noYamlTypeConstruction` [Arch]
- C05: `DslManageBoundaryArchitectureTest#transactionsOnlyInService` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段3、依頼者の承認による）: C06 `DslManageBoundaryArchitectureTest#onlyPublicPartsOfU1AndU2`（dslmanage は targetdb の config・repository と dsl の parse・validate に依存しない）。同じ先への依存は、`targetdb` の外のすべてのクラスを元にする `TargetDbBoundaryArchitectureTest#configAndRepositoryStayInside` と、`dsl..` の外のすべてのクラス（`dslmanage` は `dsl..` の外）を元にする `DslBoundaryArchitectureTest#parseAndValidateStayInside` が禁じる（`docs/pcl/backend/architecture.md` の被依存の表の C08・C09）。C01 の後半も同じ2つの規則に含まれるが、C01 の前半（使ってよい先を service と domain に限る）と同じ規則の中にあるため変えていない。
- 消した: C04 `DslManageBoundaryArchitectureTest#webDoesNotUseRepository`（段3）。全体の `ArchitectureTest#webDoesNotUseRepository`（`..web..` は `..repository..` に依存しない）に完全に含まれるため（依頼者の承認の範囲。構造の検査の全体は `docs/pcl/backend/architecture.md`）。
- まとめた（機能の境界の表）: C01（`DslManageGenerateBoundaryArchitectureTest#onlyServiceAndDomainOfU1AndU2`。generate は アプリの中では targetdb と dsl の service・domain のパッケージだけに依存する）と、C07（`DslManageBoundaryArchitectureTest#commonWebDoesNotKnowDslManage`。common と config は dslmanage と dsl に依存しない）を、`FeatureDependencyArchitectureTest` の1つの表（dslmanage.generate の行、common の行と config の行）へ移し、列を外した（依頼者の承認による。`docs/pcl/backend/architecture.md` の依存してよい先の表の C20・C35）。上の消したの C01 の後半の扱いは、表の dslmanage.generate の行の1つの規則になった。

