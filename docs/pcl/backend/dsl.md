# DSL（dsl）のテストの PCL

`backend/src/test/java/cherry/mastersmith/dsl/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません。`validate/ValidationTestSupport.java` もテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/dsl/DslBoundaryArchitectureTest.java` | [Arch] |
| `backend/src/test/java/cherry/mastersmith/config/ExposureIT.java`（組 `DslSchemaPublication`） | [IT]（2巡目 段1で、もとの `DslSchemaPublicationIT` を、同じ RANDOM_PORT の文脈の `ExposureIT` の組にした） |
| `backend/src/test/java/cherry/mastersmith/dsl/domain/DslErrorTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/domain/DslModelTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/domain/DslModelToStringTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/domain/DslResultTypesTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/domain/MenuDepthTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/domain/MenuDepthPropertyTest.java` | [Prop] |
| `backend/src/test/java/cherry/mastersmith/dsl/parse/SafeYamlParserTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/parse/SafeYamlParserPropertyTest.java` | [Prop] |
| `backend/src/test/java/cherry/mastersmith/dsl/parse/YamlTreeConverterTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/validate/PatternCheckerTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/validate/DslSchemaValidatorTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/validate/DslSemanticValidatorTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/service/DefaultDslReaderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/service/SafeYamlReaderTest.java` | [Unit] |
| `backend/src/test/java/cherry/mastersmith/dsl/service/SafeYamlReaderSecretLeakIT.java` | [IT] |
| `backend/src/test/java/cherry/mastersmith/dsl/service/ActiveDslModelStoreTest.java` | [Unit] |

`validate/ValidationTestSupport.java` はテストの補助（YAML の読み込みと、部品の文言が出ないことの確かめ）のため表にしない。補助の確かめは DslSchemaValidator・DslSemanticValidator の表の OU（部品の文言が出ない）に含めた。

## 表の目次

- domain
  - DslError（誤り1つの値の検証と文字列化）
  - 結果の型（DslReadResult・DslStartupReadResult・ActiveDsl）
  - DslModel と部品の値（生成の検証・不変・表の探し方・文字列化）
  - DslMessageKeys・DslFormat（文言の鍵と書式の定数）
  - MenuDepth（メニューの深さの数え方と枝の落とし方）
- parse
  - SafeYamlParser（上限: 深さ・別名・展開の節・1行の長さ）
  - SafeYamlParser（タグ・重複キー・構文・文字コード・空の文書）
  - YamlTreeConverter・JsonPointers（JSON の形と位置の対応表）
- validate
  - PatternChecker（正規表現の確かめ）
  - DslSchemaValidator（同梱の JSON Schema による構文の検証）
  - DslSemanticValidator（参照・値の検証）
  - DslSemanticValidator（メニューとスキーマの数）
- service
  - DefaultDslReader（投稿の読み込み: 上限・版・誤りの段の順・ハッシュ）
  - DefaultDslReader（投稿の読み込み: DSL の内容の誤り）
  - DefaultDslReader（起動時の読み込み: `readAtStartup`）
  - SafeYamlReader（上限つきの安全な YAML の読み込みの口）
  - ActiveDslModelStore（適用中のモデルの保持と提供）
- dsl 直下（公開と構造）
  - DSL の JSON Schema の公開（`GET /dsl/dsl-schema-v2.json`）
  - 構造の決まり（dsl の境界）

## 重複候補の要約

- 表は 19 枚、列は 230 列（段3と段4で1列ずつを消した）。`重複候補` の記述は 35 件（「なし」とした 5 件を含む）。dsl のテストはほとんどが Unit で、重複の多くは「部品のテスト」と「部品をつないだ口のテスト」（`DefaultDslReaderTest`・`SafeYamlReaderTest`）が同じ入力を確かめ直す形。
- 同じ層で IN・OU がほぼ同じで、整理の効果がはっきりしているもの:
  1. `SafeYamlReaderTest#aliasExplosionWithDslLimits` と `#aliasExplosionWithSmallLimits`（SafeYamlReader の C14・C15）。同じ入力・同じ OU（種類と 5 秒）で上限の値だけが違い、どの上限で止まったかを確かめない → 片方は消す候補。段3で C15 を消した（どちらも展開の節の数の上限の同じ枝で止まる）。
  2. `DslSemanticValidatorTest#depthCheckCanBeLeftOut`（指定なしの部分）と `#menuDepthBoundary`（深さ 6）（DslSemanticValidator（メニューとスキーマの数）の C12・C08）→ まとめる候補。段4: 残した（まとめない。下の「段4の扱い」）。
  3. `DefaultDslReaderTest` の内容の誤りの列（`#schemaCountZeroOneTwo`・`#duplicateSchemaAndTableNames`・`#menuPairToMissingTarget`・`#menuDepthBoundary`）と、部品の `DslSemanticValidatorTest#schemaCount`・`#menuUnknownSchema`・`#menuUnknownTable`・`#menuDepthBoundary`、`SafeYamlParserTest#duplicateSchemaIsRejected`。口のテストを代表の1件に絞る候補。段4: 残した（まとめない。下の「段4の扱い」）。
  4. `SafeYamlParserTest#recursiveAliasIsRejected`・`#aliasExplosionStopsQuickly`・`#tagsAreRejected`・`#malformedYamlIsSyntaxError` と、`SafeYamlReaderTest#recursiveAlias`・`#aliasExplosionWithDslLimits`・`#tagIsRejected`・`#rejectionHasNoComponentText`。入力が同じで、口の側は種類の写しが加わるだけ → まとめる候補。段4: 残した（まとめない。下の「段4の扱い」）。
  5. `SafeYamlReaderTest#syntaxErrors`（YAML の誤りの部分）と `#rejectionHasNoComponentText`（同じ入力を含む）→ まとめる候補。段4: 残した（まとめない。下の「段4の扱い」）。
- そのほかの小さいもの: `DslSchemaValidatorTest#validSamplePasses` と `#unsignedTypeNamesPass`（後者が見本そのままも確かめる）、`DslModelToStringTest#modelWithoutMenus` と `#toStringHidesNamesAndLabels`、`PatternCheckerTest` と `DslSemanticValidatorTest#patterns`（同じ長さの境界）。段4: `validSamplePasses` は消した。ほかは残した（まとめない。下の「段4の扱い」）。
- 段3の扱い: 1 の C15 だけを消した。2〜5 とそのほかの小さいものは、PCL が「まとめる候補」とした組のため残した（段4で扱う）。`DslSchemaValidatorTest#validSamplePasses` は `#unsignedTypeNamesPass` の最後の確かめに完全に含まれ、確かめを足さずに消せる。
- 性質ベースのテストと Unit の同じ組（まとめる候補にとどめる）: MenuDepth（上限内はそのまま・空のまとまりを上へ落とす）、SafeYamlParser（1行の長さの上限内・上限超え）。
- 段4の扱い（確かめる中身を減らさずに、同じ形のテストをまとめた）:
  - 消した: `DslSchemaValidatorTest#validSamplePasses`（`#unsignedTypeNamesPass` が同じ見本を同じ部品に通し、誤り0件を確かめるため完全に含む）。
  - まとめた: `SafeYamlParserTest#duplicateKeyIsRejected`・`#duplicateSchemaIsRejected`・`#duplicateColumnIsRejected` → `#duplicateKeyIsRejected`（`@MethodSource` の3行。重複キーの確かめ（`project.md` の Mandated）は3行とも残し、文言の鍵と埋める値を3行とも確かめる）。
  - 残した（まとめない）: 2〜5 とそのほかの小さいもの、性質ベースのテストと Unit の組。どれも、テストのクラス・対象（部品と口）・層が違うか、片方の確かめを消す・移す形で、段4のまとめ方（データだけが違う同じ形・同じ文脈のクラス・補助の写し）に当たらない。DSL の上限・タグ・重複キーの確かめ（`project.md` の Mandated）は減らさない。理由は各表の変換メモに書いた。
- `SafeYamlReaderSecretLeakIT` は機能ごとの SecretLeakIT の決まりで必要なため、Unit の `#toStringHasNoContent` と同じ入力でも整理の対象にしない。

---

## domain

### DslError（誤り1つの値の検証と文字列化）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[位置（行・桁）]** | | | | | | | | | | |
| IN | IN-1.1 | └ 行と桁の両方あり（1 以上） | ◯ | | ◯ | | | | | | | |
| IN | IN-1.2 | └ 行と桁の両方なし | | ◯ | | | | ◯ | ◯ | | | |
| IN | IN-1.3 | └ 行だけあり（桁が null） | | | | ◯ | | | | | | |
| IN | IN-1.4 | └ 行が 0 | | | | | ◯ | | | | | |
| IN | IN-2 | **[その他の値]** | | | | | | | | | | |
| IN | IN-2.1 | └ path と埋める値に利用者が書いた名前を含む | ◯ | | | | | | | | | |
| IN | IN-2.2 | └ 埋める値なし・path なし | | ◯ | | | | | | | | |
| IN | IN-2.3 | └ path が空文字 | | | | | | ◯ | | | | |
| IN | IN-2.4 | └ 種類（kind）が null | | | | | | | ◯ | | | |
| IN | IN-3 | **[excerpt に渡す値]** | | | | | | | | | | |
| IN | IN-3.1 | └ null | | | | | | | | ◯ | | |
| IN | IN-3.2 | └ 100 文字ちょうど（日本語）・101 文字（ASCII） | | | | | | | | | ◯ | |
| IN | IN-3.3 | └ サロゲートペアの文字 101 個 | | | | | | | | | | ◯ |
| OU | OU-1 | **[生成]** | | | | | | | | | | |
| OU | OU-1.1 | └ 作れて、行・path・埋める値をそのまま持つ | ◯ | | ◯ | | | | | | | |
| OU | OU-1.2 | └ IllegalArgumentException | | | | ◯ | ◯ | ◯ | | | | |
| OU | OU-1.3 | └ NullPointerException | | | | | | | ◯ | | | |
| OU | OU-2 | **[toString]** | | | | | | | | | | |
| OU | OU-2.1 | └ 種類・行・桁・文言の鍵・埋める値の件数だけが決まった形で出る | ◯ | ◯ | | | | | | | | |
| OU | OU-2.2 | └ path と埋める値（利用者が書いた値）が出ない | ◯ | | | | | | | | | |
| OU | OU-2.3 | └ 位置なしは null、件数は 0 と出る | | ◯ | | | | | | | | |
| OU | OU-3 | **[excerpt の結果]** | | | | | | | | | | |
| OU | OU-3.1 | └ 空文字 | | | | | | | | ◯ | | |
| OU | OU-3.2 | └ 先頭の 100 文字に切る（100 以下はそのまま） | | | | | | | | | ◯ | |
| OU | OU-3.3 | └ サロゲートペアを1文字と数えて 100 コードポイントに切る | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `DslErrorTest#toStringHidesUserValues` [Unit]
- C02: `DslErrorTest#toStringWithoutPosition` [Unit]
- C03: `DslResultTypesTest#errorPosition`（行・桁・path・埋める値のある誤り） [Unit]
- C04: `DslResultTypesTest#errorPosition`（行だけ） [Unit]
- C05: `DslResultTypesTest#errorPosition`（行が 0） [Unit]
- C06: `DslResultTypesTest#errorPosition`（path が空文字） [Unit]
- C07: `DslResultTypesTest#errorPosition`（種類が null） [Unit]
- C08: `DslResultTypesTest#excerptCutsTo100Characters`（null） [Unit]
- C09: `DslResultTypesTest#excerptCutsTo100Characters`（100 文字・101 文字の2件） [Unit] — 境界の両側を1列にまとめた
- C10: `DslResultTypesTest#excerptCutsTo100Characters`（サロゲートペア） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C03 は「位置と値のある誤りを作れる」が重なる（OU-1.1）。C01 は文字列化で値が伏せられることも確かめるため、C03 の生成の確かめは C01 にまとめる候補（小さい）。 残した（まとめない）: テストのクラスと確かめ（文字列化で伏せる・位置の検証）が違い、C03 の生成の確かめを消す形は段4のまとめ方に当たらない。
- 値を伏せる確かめ（C01・C02）は、個人に関する値・利用者の値を `TraceAspect` のログに出さない決まり（Code Style）の裏付けのため、消す候補にしない。
- 桁だけあり（行が null）の組は確かめていない（`[要確認: 桁だけの誤りも拒否されるか]`）。

### 結果の型（DslReadResult・DslStartupReadResult・ActiveDsl）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の型]** | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ DslReadResult | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | ◯ | ◯ | |
| IN | IN-1.2 | └ DslStartupReadResult | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | ◯ |
| IN | IN-1.3 | └ ActiveDsl | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | ◯ | |
| IN | IN-2 | **[与える値]** | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ モデル（ハッシュと一致） | ◯ | | | | | ◯ | | | | | ◯ | | | | | ◯ | ◯ |
| IN | IN-2.2 | └ 誤り1件以上 | | ◯ | | | ◯ | | ◯ | | | | | | | | ◯ | | |
| IN | IN-2.3 | └ 誤り0件 | | | ◯ | | | | | | | ◯ | | | | | | | |
| IN | IN-2.4 | └ モデルのハッシュと違うハッシュ | | | | ◯ | | | | | | | | | ◯ | | | | |
| IN | IN-2.5 | └ モデルが null | | | | | | | | | ◯ | | | ◯ | | ◯ | | | |
| IN | IN-2.6 | └ 落とした件数が負 | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.7 | └ 渡した誤りの一覧を後から変える | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.8 | └ 名前・表示名に印の値を持つモデル | | | | | | | | | | | | | | | | ◯ | ◯ |
| IN | IN-2.9 | └ 利用者が書いた名前を path・埋める値に持つ誤り | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-1 | **[生成と場合分け]** | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ Valid / Present になり、モデルのハッシュを持つ | ◯ | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1.2 | └ Invalid になり、誤りを持つ | | ◯ | | | | | ◯ | | | | | | | | | | |
| OU | OU-1.3 | └ Valid が落とした件数を持つ | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.4 | └ Absent になる | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-1.5 | └ IllegalArgumentException | | | ◯ | ◯ | | | | ◯ | | ◯ | | | ◯ | | | | |
| OU | OU-1.6 | └ NullPointerException | | | | | | | | | ◯ | | | | | ◯ | | | |
| OU | OU-1.7 | └ 誤りの一覧は写しで、元を変えても変わらない | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2 | **[toString]** | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 誤りの種類と位置は出て、path と利用者の値は出ない | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-2.2 | └ モデルの識別の先頭は出て、名前・表示名は出ない | | | | | | | | | | | | | | | | ◯ | ◯ |
| OU | OU-2.3 | └ 落とした件数が出る | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `DslResultTypesTest#readResultVariants`（valid） [Unit]
- C02: `DslResultTypesTest#readResultVariants`（invalid 1件） [Unit]
- C03: `DslResultTypesTest#readResultVariants`（invalid 0件） [Unit]
- C04: `DslResultTypesTest#readResultVariants`（ハッシュの食い違い） [Unit]
- C05: `DslResultTypesTest#readResultVariants`（一覧の写し） [Unit]
- C06: `DslResultTypesTest#startupReadResultVariants`（Valid と件数） [Unit]
- C07: `DslResultTypesTest#startupReadResultVariants`（Invalid） [Unit]
- C08: `DslResultTypesTest#startupReadResultVariants`（件数が負） [Unit]
- C09: `DslResultTypesTest#startupReadResultVariants`（モデルが null） [Unit]
- C10: `DslResultTypesTest#startupReadResultVariants`（誤り0件） [Unit]
- C11: `DslResultTypesTest#activeDslVariants`（モデルあり） [Unit]
- C12: `DslResultTypesTest#activeDslVariants`（`of(null)`） [Unit]
- C13: `DslResultTypesTest#activeDslVariants`（ハッシュの食い違い） [Unit]
- C14: `DslResultTypesTest#activeDslVariants`（Present にモデル null） [Unit]
- C15: `DslErrorTest#invalidResultHidesUserValues` [Unit]
- C16: `DslModelToStringTest#wrappingResultsHideNamesAndLabels`（ActiveDsl と DslReadResult の2件） [Unit] — 同じ OU のため1列にした
- C17: `DslModelToStringTest#wrappingResultsHideNamesAndLabels`（DslStartupReadResult.Valid） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C10（誤り0件の Invalid を拒否）は型が違う同じ決まり。どちらも型ごとの検証のため重複ではない。
- 重複候補: C04 と C13（ハッシュの食い違いを拒否）も型が違う同じ決まり。重複ではない。
- 重複候補: C16・C17 は、`DslModelToStringTest#toStringHidesNamesAndLabels`（DslModel の表の C14）の結果が包む型にも及ぶことを確かめる。包む型の toString が record の既定でモデルの toString に任せる限り同じ結果になるため、まとめる候補（小さい）。 残した（まとめない）: 包む型ごとに文字列化を確かめるもので、対象の型が違う。片方を消す形は段4のまとめ方に当たらない。
- C12（`ActiveDsl.of(null)` → Absent）と C14（`new ActiveDsl.Present(null, …)` → NullPointerException）は、同じ「モデルが null」でも入口が違う。

### DslModel と部品の値（生成の検証・不変・表の探し方・文字列化）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DslModel の生成の値]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 正しいハッシュ・版 2・スキーマ1つ | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | | | | | | |
| IN | IN-1.2 | └ ハッシュが大文字・短い・null | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 版 1 | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 同じ名前のスキーマが2つ | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ スキーマ0個 | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-1.6 | └ スキーマ2個（名前は別） | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-1.7 | └ メニューなし | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2 | **[部品の生成の値]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ スキーマの表の鍵と表の名前が違う | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ TableRef・DslSchema の名前が空・null、表示名が null | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.3 | └ 各部品の必須の値の欠け・範囲外（メニューの表と子の両方なし・表の主キーとカラムなし・DbType の負の長さと空の型・検索の演算子なし・一覧の表示に順なし・順と幅の 0・外部キーの列なし・LOOKUP の一覧の順 0・検索の演算子 null・選択肢の値 null・表示名の ja null） | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.4 | └ 一覧に表示しない ListSetting に順を与えない | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ Validation の種類と値の組（PATTERN に文字、REQUIRED に値なし） | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.6 | └ Validation の種類と値の食い違い（MIN に値なし・PATTERN に数・UNIQUE に数） | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.7 | └ DSL の名前と列挙の写し（正しい名前・大文字・無い名前） | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-2.8 | └ 選択肢の元（OptionSource）の種類ごとの必須の値が揃う（FIXED・LOOKUP） | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2.9 | └ 選択肢の元の種類ごとの必須の値の欠け（FIXED の項目0・REFERENCE の表示の列なし・LOOKUP の一覧なし・REFERENCE の表なし） | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-3 | **[読み方]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 生成の後に元の一覧・地図を変える | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.2 | └ 返った一覧・地図を変える | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ findTable（あるスキーマと表・無い表・無いスキーマ・大文字小文字違い） | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.4 | └ findTable に null | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3.5 | └ schema() | | | | | | | | | ◯ | ◯ | ◯ | | | | | | | | | | |
| IN | IN-3.6 | └ toString（名前・表示名に印の値） | | | | | | | | | | | | | | ◯ | ◯ | | | | | | |
| IN | IN-3.7 | └ TableRef の同値 | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[生成]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ IllegalArgumentException | | ◯ | ◯ | ◯ | ◯ | | | | | | | ◯ | ◯ | | | | ◯ | ◯ | | ◯ | |
| OU | OU-1.2 | └ NullPointerException（必須の値が null の部品） | | | | | | | | | | | | ◯ | ◯ | | | | | | | | |
| OU | OU-1.3 | └ 作れて、種類に合う値を持つ（合わない値は null） | | | | | | | | | | | | | ◯ | | | ◯ | | ◯ | ◯ | | |
| OU | OU-2 | **[不変と順]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 元を変えても中身は変わらず、DSL の順（表・カラム）を保つ | | | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ 返った一覧・地図の変更は UnsupportedOperationException | | | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-3 | **[読み方の結果]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 名前の組が大文字小文字まで一致した表だけを返し、ほかは空 | | | | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-3.2 | └ NullPointerException | | | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-3.3 | └ ただ1つのスキーマを返す（表0個のスキーマも可） | | | | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-3.4 | └ IllegalStateException | | | | | | | | | | ◯ | ◯ | | | | | | | | | | |
| OU | OU-3.5 | └ ハッシュの先頭・版・件数だけが出て、名前・表示名が出ない | | | | | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-3.6 | └ メニュー0件と出る | | | | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-3.7 | └ 同じ名前の組は等しい | | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `DslModelTest#immutableAndOrdered`（版の値） [Unit] — 正しい値で作れることの確かめ。OU は C06 にまとめて書いた
- C02: `DslModelTest#rejectsInvalidModel`（ハッシュの3件） [Unit] — 書式の誤りの3件を1列にまとめた
- C03: `DslModelTest#rejectsInvalidModel`（版 1） [Unit]
- C04: `DslModelTest#rejectsInvalidModel`（スキーマ名の重複） [Unit]
- C05: `DslModelTest#rejectsInvalidModel`（鍵と名前の食い違い） [Unit]
- C06: `DslModelTest#immutableAndOrdered` [Unit]
- C07: `DslModelTest#findTableByRef`（5件の探し方） [Unit] — 見つかる1件と見つからない4件を1列にまとめた
- C08: `DslModelTest#findTableByRef`（null） [Unit]
- C09: `DslModelTest#onlySchema`（1つ） [Unit]
- C10: `DslModelTest#onlySchema`（0個） [Unit]
- C11: `DslModelTest#onlySchema`（2個） [Unit]
- C12: `DslModelTest#tableRefAndSchemaRequireValues`（拒否の5件） [Unit]
- C13: `DslModelTest#rejectsMissingValues` [Unit] — 部品ごとの必須の値の欠けを1列にまとめた（14 件の拒否と1件の受理）
- C14: `DslModelToStringTest#toStringHidesNamesAndLabels` [Unit]
- C15: `DslModelToStringTest#modelWithoutMenus` [Unit]
- C16: `DslModelTest#validationValueMatchesType`（受理の2件） [Unit]
- C17: `DslModelTest#validationValueMatchesType`（拒否の3件） [Unit]
- C18: `DslModelTest#validationValueMatchesType`（列挙の DSL の名前の写し） [Unit]
- C19: `DslModelTest#optionSourceRequiresValuesOfItsKind`（受理の2件） [Unit]
- C20: `DslModelTest#optionSourceRequiresValuesOfItsKind`（拒否の4件） [Unit]
- C21: `DslModelTest#tableRefAndSchemaRequireValues`（同値） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（同じ IN・OU の組の列は無い）。C14 と C15 はどちらも toString だが、C15 はメニュー0件の数え方だけを見る。C15 は C14 にまとめる候補（小さい）。 残した（まとめない）: C15 はメニュー0件の数え方だけ、C14 は名前と表示名を伏せることを見る別の確かめで、データだけが違う同じ形ではない。
- C13 は1つのメソッドで十数個の部品を確かめる。部品ごとに列を分けると 15 列になり、すべて「必須の欠け → 例外」の同じ OU のため1列にした。部品ごとの決まりの抜けを探すときはテストのコードを見る。
- 名前と表示名を伏せる確かめ（C14）は、TraceAspect のログに名前を出さない決まりの裏付け。

### DslMessageKeys・DslFormat（文言の鍵と書式の定数）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[対象]** | | |
| IN | IN-1.1 | └ `DslMessageKeys.all()` | ◯ | |
| IN | IN-1.2 | └ `DslFormat` の定数 | | ◯ |
| OU | OU-1 | **[結果]** | | |
| OU | OU-1.1 | └ 空でなく、すべて `dsl.` で始まり、重複がなく、変更できない | ◯ | |
| OU | OU-1.2 | └ 版 2・メニューの深さ 5・スキーマの置き場と公開の道・大きさ 10MiB・深さ 50・別名 100・展開の節 100 万・正規表現の長さ 1000・確かめの時間 100ms・埋める値 100 文字 | | ◯ |

#### 2. 列とテストの対応表
- C01: `DslResultTypesTest#messageKeysAreUnique` [Unit]
- C02: `DslResultTypesTest#formatLimits` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 の上限の値は、`SafeYamlParserTest`（大きさ・深さ・別名の上限）と `PatternCheckerTest`（長さ・時間）で振る舞いとしても確かめている。C02 は定数の値の固定で、振る舞いのテストとは別の価値（決めた値を変えたら気づく）。
- 文言の鍵が画面の文言の資源にすべてあるかは、ここでは確かめない（`[要確認: 文言の資源との突き合わせのテストの場所]`）。

### MenuDepth（メニューの深さの数え方と枝の落とし方）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[木の形]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ 空 | ◯ | | | | | | | | | | | |
| IN | IN-1.2 | └ 1段（表を指す項目） | ◯ | | | | | | | | | | | |
| IN | IN-1.3 | └ 5段ちょうどの1本の枝 | ◯ | ◯ | | ◯ | | | | | | | | |
| IN | IN-1.4 | └ 表を指し、かつ子を持つ項目 | ◯ | | | | ◯ | | | | | | | |
| IN | IN-1.5 | └ 6段目以降に兄弟が並ぶ木 | | | ◯ | | | | | | | | | |
| IN | IN-1.6 | └ 5段目が表を指し、6・7段目の子を持つ | | | | | ◯ | | | | | | | |
| IN | IN-1.7 | └ 落とすと子を失うまとまりが上へ続く木（7段の枝・兄弟が残るまとまり） | | | | | | ◯ | | | | | | |
| IN | IN-1.8 | └ ランダムな木（8段まで・各段2つまで・まとまりは表ありなし） | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[上限]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ 5 | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 0（prune・overDepth）、Pruned の件数が負 | | | | | | | ◯ | | | | | |
| IN | IN-3 | **[操作]** | | | | | | | | | | | | |
| IN | IN-3.1 | └ depth | ◯ | | | | ◯ | | | ◯ | | | | ◯ |
| IN | IN-3.2 | └ overDepth | | ◯ | ◯ | | | | ◯ | ◯ | | | | ◯ |
| IN | IN-3.3 | └ prune | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[深さ]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ まとまりも表を指す項目も1段と数える（空は 0） | ◯ | | | | | | | | | | | |
| OU | OU-2 | **[上限を超えた道]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ 上限内なら空 | | ◯ | | | | | | ◯ | | | | |
| OU | OU-2.2 | └ 上限を超えた最初の段の道だけを DSL の順に並べる | | | ◯ | | | | | | | | | |
| OU | OU-2.3 | └ 道があるのは深さが上限を超えるときに限る | | | | | | | | | | | | ◯ |
| OU | OU-3 | **[落とした結果]** | | | | | | | | | | | | |
| OU | OU-3.1 | └ 上限内の木はそのまま、落とした件数 0 | | | | ◯ | | | | | | | | ◯ |
| OU | OU-3.2 | └ 6段目以降を子ごと落とし、すべて数える | | | | | ◯ | | | | | | | |
| OU | OU-3.3 | └ 5段目は表を残し、子が無くなる | | | | | ◯ | | | | | | | |
| OU | OU-3.4 | └ 表も子も無くなったまとまりを上へ落とし、数える（兄弟の残るまとまりは残る） | | | | | | ◯ | | | | | ◯ | |
| OU | OU-3.5 | └ 落とした後の深さは上限以下で、超えた道が無い | | | | | ◯ | | | ◯ | | | | |
| OU | OU-3.6 | └ 残った項目は元の親の下に元の順で並ぶ | | | | | | | | | ◯ | | | |
| OU | OU-3.7 | └ 落とした件数＋残った件数＝元の件数 | | | | | | | | | | ◯ | | |
| OU | OU-3.8 | └ 何かを落とすのは上限を超えた項目があるときに限る | | | | | | | | | | | | ◯ |
| OU | OU-4 | **[誤った呼び方]** | | | | | | | | | | | | |
| OU | OU-4.1 | └ IllegalArgumentException | | | | | | | ◯ | | | | | |

#### 2. 列とテストの対応表
- C01: `MenuDepthTest#depthCountsEveryItem` [Unit]
- C02: `MenuDepthTest#overDepthListsFirstLevelOnly`（5段の枝） [Unit]
- C03: `MenuDepthTest#overDepthListsFirstLevelOnly`（6段目以降の兄弟） [Unit]
- C04: `MenuDepthTest#withinLimitIsUnchanged` [Unit]
- C05: `MenuDepthTest#sixthLevelIsPrunedWithChildren` [Unit]
- C06: `MenuDepthTest#emptyGroupsArePrunedUpwards` [Unit] — 落とした件数の具体の数（7＋6）を確かめる
- C07: `MenuDepthTest#limitBelowOne` [Unit]
- C08: `MenuDepthPropertyTest#prunedTreeIsWithinLimit` [Prop]
- C09: `MenuDepthPropertyTest#remainingItemsKeepParentsAndOrder` [Prop]
- C10: `MenuDepthPropertyTest#countsAddUp` [Prop]
- C11: `MenuDepthPropertyTest#noGroupWithoutTableOrChildren` [Prop]
- C12: `MenuDepthPropertyTest#withinLimitIsUnchanged` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04（Unit）と C12（Prop）は「上限内の木はそのまま・件数 0」の同じ組。性質ベースのテストは決まりで必要なため、まとめる候補（Unit は具体例として残してよい）。 残した（まとめない）: 層（Unit と Prop）が違い、性質ベースのテストは決まりで必要。Unit は具体例として残す。
- 重複候補: C05 の OU-3.5 と C08（Prop）は「落とした後は上限以下」で重なる。C05 は5段目の表が残ることも確かめるため価値の差がある。
- 重複候補: C06 と C11（Prop）は「空のまとまりを上へ落とす」で重なる。C06 は件数の具体の値を確かめる。まとめる候補（消す候補ではない）。 残した（まとめない）: 層（Unit と Prop）が違い、C06 は件数の具体の値を確かめる。
- C08 は OU-2.1（落とした後の overDepth が空）も確かめる。

---

## parse

### SafeYamlParser（上限: 深さ・別名・展開の節・1行の長さ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[上限の値]** | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ DSL の上限（深さ 50・別名 100・節 100 万・1行 65536） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| IN | IN-1.2 | └ 1行の長さだけを小さくした上限 | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[入れ子の深さ]** | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 上限ちょうど | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 上限＋1 | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3 | **[別名]** | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ コレクションを指す別名が上限ちょうど | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3.2 | └ コレクションを指す別名が上限＋1 | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.3 | └ 展開が爆発する別名（10 段×10 個） | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.4 | └ 自分を含む別名 | | | | | | ◯ | | | | | | | | | | |
| IN | IN-4 | **[1行の長さ（コードポイント数）]** | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 上限ちょうど | | | | | | | ◯ | | | | ◯ | | | | | |
| IN | IN-4.2 | └ 上限＋1 以上 | | | | | | | | ◯ | | ◯ | | ◯ | ◯ | | | ◯ |
| IN | IN-4.3 | └ 改行が LF・CRLF・CR だけの混在 | | | | | | | | | ◯ | ◯ | | | | | ◯ | ◯ |
| IN | IN-4.4 | └ 全角の文字・サロゲートペアを含む | | | | | | | | | | | ◯ | ◯ | | | | |
| IN | IN-4.5 | └ 長い行がコメントの行で、後にも長い行がある | | | | | | | | | | | | | ◯ | | | |
| IN | IN-4.6 | └ 先頭に BOM があり、BOM を除けば上限ちょうど | | | | | | | | | | | | | | ◯ | | |
| IN | IN-4.7 | └ 上限超えの値の行に印の文字列を含む | | | | | | | | ◯ | | | | | | | | |
| IN | IN-4.8 | └ すべての行が上限内（ランダムな文字・行数） | | | | | | | | | | | | | | | ◯ | |
| IN | IN-4.9 | └ 上限内の行の後に、上限を 1〜50 超える行が1つ（ランダム） | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 読める（Parsed） | ◯ | | ◯ | | | | ◯ | | ◯ | | ◯ | | | ◯ | | |
| OU | OU-1.2 | └ 拒否（Rejected） | | ◯ | | ◯ | ◯ | ◯ | | ◯ | | ◯ | | ◯ | ◯ | | | ◯ |
| OU | OU-1.3 | └ 拒否されても1行の長さの理由ではない | | | | | | | | | | | | | | | ◯ | |
| OU | OU-2 | **[誤りの種類と文言の鍵]** | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ DEPTH_LIMIT・上限の値を埋める | | ◯ | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ ALIAS_LIMIT（別名の数） | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.3 | └ ALIAS_LIMIT（展開の節の上限・上限の値を埋める） | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.4 | └ ALIAS_LIMIT（再帰の別名） | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.5 | └ SIZE_LIMIT（1行の長さ・上限の値を埋める） | | | | | | | | ◯ | | ◯ | | ◯ | ◯ | | | ◯ |
| OU | OU-3 | **[位置]** | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 深すぎる段が始まる行と桁、path なし | | ◯ | | | | | | | | | | | | | | |
| OU | OU-3.2 | └ 上限を超えた別名の行と桁 | | | | ◯ | | ◯ | | | | | | | | | | |
| OU | OU-3.3 | └ 行がある | | | | | ◯ | | | | | | | | | | | |
| OU | OU-3.4 | └ 最初の長すぎる行と、上限＋1 の桁（改行は数えない）、path なし | | | | | | | | ◯ | | ◯ | | ◯ | ◯ | | | ◯ |
| OU | OU-4 | **[その他]** | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 1秒未満で止まる | | | | | ◯ | | | | | | | | | | | |
| OU | OU-4.2 | └ 誤りの文字列に行の中身が出ない | | | | | | | | ◯ | | | | | | | | |
| OU | OU-4.3 | └ 読む前に（構文の誤りより先に）拒否する | | | | | | | | | | | | | ◯ | | | |

#### 2. 列とテストの対応表
- C01: `SafeYamlParserTest#depthLimitBoundary`（50） [Unit]
- C02: `SafeYamlParserTest#depthLimitBoundary`（51） [Unit]
- C03: `SafeYamlParserTest#aliasLimitBoundary`（100） [Unit]
- C04: `SafeYamlParserTest#aliasLimitBoundary`（101） [Unit]
- C05: `SafeYamlParserTest#aliasExplosionStopsQuickly` [Unit]
- C06: `SafeYamlParserTest#recursiveAliasIsRejected` [Unit]
- C07: `SafeYamlParserTest#lineLengthBoundary`（65536） [Unit]
- C08: `SafeYamlParserTest#lineLengthBoundary`（65537） [Unit]
- C09: `SafeYamlParserTest#lineBreaksAreNotCounted`（上限内） [Unit]
- C10: `SafeYamlParserTest#lineBreaksAreNotCounted`（上限超え） [Unit]
- C11: `SafeYamlParserTest#lineLengthCountsCodePoints`（上限内） [Unit]
- C12: `SafeYamlParserTest#lineLengthCountsCodePoints`（上限超え） [Unit]
- C13: `SafeYamlParserTest#longCommentLineIsRejectedBeforeReading` [Unit]
- C14: `SafeYamlParserTest#byteOrderMarkIsNotCounted` [Unit]
- C15: `SafeYamlParserPropertyTest#linesWithinTheLimitAreNotRejectedForLength` [Prop]
- C16: `SafeYamlParserPropertyTest#oneLineOverTheLimitIsAlwaysRejected` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09・C11（上限内は読める）と C15（Prop）は「上限内の行は長さで拒否しない」で重なる。C10・C12（上限超え）と C16（Prop）も「上限超えの行は SIZE_LIMIT・その行」で重なる。性質ベースのテストは決まりで必要なため、まとめる候補にとどめる（Unit は桁の具体の値も確かめる）。 残した（まとめない）: 層（Unit と Prop）が違い、性質ベースのテストは決まりで必要（`project.md` の Mandated の上限の確かめ）。
- 重複候補（表をまたぐ）: この表の C01〜C08 は、上の口 `SafeYamlReader` の表（service）の深さ・別名・展開・再帰・1行の長さの列と同じ入力の形。SafeYamlReader は上限の値を小さく与え、拒否の種類を `SafeYamlRejectionKind` に写すことを確かめるため、層は同じ Unit でも対象が違う。`SafeYamlParserTest#recursiveAliasIsRejected` と `SafeYamlReaderTest#recursiveAlias`、`#aliasExplosionStopsQuickly` と `SafeYamlReaderTest#aliasExplosionWithDslLimits` は入力がほぼ同じで、写しの確かめ以外は重なる → まとめる候補。 残した（まとめない）: テストのクラスと対象（部品 `SafeYamlParser` と口 `SafeYamlReader`）が違い、口の側は上限の値の渡し方と種類の写しを確かめる。DSL の上限の確かめ（`project.md` の Mandated）のため減らさない。
- 大きさ（バイト数）の上限は、この表のテストでは確かめていない（SafeYamlReader の表で確かめる）。

### SafeYamlParser（タグ・重複キー・構文・文字コード・空の文書）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[タグ]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ テスト用のクラスを作るグローバルタグ | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 外部へつなぐ部品を作るガジェットの形のタグ | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ ローカルタグ（`!custom`） | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 標準のタグ（`!!str`） | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ 特定しないタグ（`!`） | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.6 | └ 逐語のタグ（`!<...>`） | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2 | **[重複キー]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 表の名前の重複 | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ スキーマの名前の重複 | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.3 | └ カラムの名前の重複（間に別のカラム） | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3 | **[YAML として読めない]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 閉じていない流れの並び | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.2 | └ 字下げの誤り | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-3.3 | └ 閉じていない引用 | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.4 | └ 文書が2つ | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.5 | └ 定義の無い別名 | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-3.6 | └ UTF-8 でないバイト | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3.7 | └ コレクションの対応表のキー | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-4 | **[空・BOM]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 空の文書 | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-4.2 | └ コメントだけの文書 | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-4.3 | └ 先頭に BOM | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-5 | **[ランダムな入力]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ 任意のバイト（300 まで） | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-5.2 | └ YAML の記号を多く含む任意の文字（200 まで） | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 拒否 FORBIDDEN_TAG（1行目の値の桁）、オブジェクトは作られない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 拒否 DUPLICATE_KEY（2つ目のキーの行・桁と path、埋める値はキーの名前） | | | | | | | ◯ | ◯ | ◯ | | | | | | | | | | | | |
| OU | OU-1.3 | └ 拒否 SYNTAX（YAML_MALFORMED、埋める値なし、行あり） | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | |
| OU | OU-1.4 | └ 拒否 SYNTAX（YAML_ENCODING、位置なし） | | | | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-1.5 | └ 拒否 SYNTAX（YAML_KEY_NOT_SCALAR） | | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-1.6 | └ 読めて、JSON は null | | | | | | | | | | | | | | | | | ◯ | ◯ | | | |
| OU | OU-1.7 | └ 読めて、BOM の後の値を持つ | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-1.8 | └ 想定外の例外を出さず、結果を返す | | | | | | | | | | | | | | | | | | | | ◯ | ◯ |
| OU | OU-2 | **[部品の文の漏れ]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 誤りの文字列に部品の例外の文が出ない | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | |
| OU | OU-2.2 | └ 誤りの文言の鍵は `dsl.` で始まり、埋める値に例外の名前が無い | | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C06: `SafeYamlParserTest#tagsAreRejected`（引数の6件） [Unit]
- C07: `SafeYamlParserTest#duplicateKeyIsRejected`（`@MethodSource` の行「a table of the tables map」） [Unit]
- C08: `SafeYamlParserTest#duplicateKeyIsRejected`（同じく「a schema of the schemas map」。もとの `duplicateSchemaIsRejected`） [Unit]
- C09: `SafeYamlParserTest#duplicateKeyIsRejected`（同じく「a column of the columns map」。もとの `duplicateColumnIsRejected`） [Unit]
- C10〜C14: `SafeYamlParserTest#malformedYamlIsSyntaxError`（引数の5件） [Unit]
- C15: `SafeYamlParserTest#invalidEncodingIsSyntaxError` [Unit]
- C16: `SafeYamlParserTest#collectionKeyIsSyntaxError` [Unit]
- C17: `SafeYamlParserTest#emptyDocumentAndByteOrderMark`（空） [Unit]
- C18: `SafeYamlParserTest#emptyDocumentAndByteOrderMark`（コメントだけ） [Unit]
- C19: `SafeYamlParserTest#emptyDocumentAndByteOrderMark`（BOM） [Unit]
- C20: `SafeYamlParserPropertyTest#arbitraryBytes` [Prop]
- C21: `SafeYamlParserPropertyTest#arbitraryYamlLikeText` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C06 は同じ OU で、タグの形だけが違う。どれも別の読み方の経路（グローバル・ローカル・特定しない・逐語）のため、引数として残す価値がある。
- まとめた: C07・C08・C09 は同じ OU（DUPLICATE_KEY）で対応表の段だけが違う同じ形のため、`@MethodSource` の3行の `#duplicateKeyIsRejected` にまとめた（段4）。path の作り方は段ごとの行で確かめる。もと C07 だけが見ていた文言の鍵と埋める値（キーの名前）は、3行とも確かめる。
- 重複候補（表をまたぐ）: C04（`!!str`）・C03（`!custom`）は `SafeYamlReaderTest#tagIsRejected` の引数と同じ入力。C10・C12・C13・C14 は `SafeYamlReaderTest#rejectionHasNoComponentText` の入力と同じ。C15 は `SafeYamlReaderTest#syntaxErrors`（UTF-8 でない）と同じ入力。SafeYamlReader は種類の写しを確かめる差があり、まとめる候補。 残した（まとめない）: テストのクラスと対象が違い、口の側は種類の写しを確かめる。タグの拒否（`project.md` の Mandated）の確かめのため減らさない。
- 利用者が投入する DSL を信頼できない入力として扱う決まり（タグと任意の型の拒否・重複キーの誤り）の裏付けのため、C01〜C09 は消す候補にしない。

### YamlTreeConverter・JsonPointers（JSON の形と位置の対応表）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** | | | | | | | |
| IN | IN-1.1 | └ 対応表・並び・入れ子の DSL の文書 | ◯ | | | | | | |
| IN | IN-1.2 | └ 対応表を指す別名を対応表の値に使う | | ◯ | | | | | |
| IN | IN-1.3 | └ 対応表を指す別名を並びの要素に使う | | | ◯ | | | | |
| IN | IN-1.4 | └ 暗黙の型の値（文字・引用の数・整数・大きな整数・16進・8進・2進・区切り・負・小数・.inf・yes/off・true・null・~・空・日付・60進） | | | | ◯ | | | |
| IN | IN-1.5 | └ 読めない数の形（`0xZZ`・`-.NaN`・`1.2.3`・`1:30.5`）と符号つき・0 | | | | | ◯ | | |
| IN | IN-1.6 | └ `/` と `~` を含むキーと番号 | | | | | | ◯ | |
| IN | IN-1.7 | └ 空・null の指し示し | | | | | | | ◯ |
| OU | OU-1 | **[位置]** | | | | | | | |
| OU | OU-1.1 | └ キーはキーの位置、並びの要素は要素の始まりの位置、無い道は空 | ◯ | | | | | | |
| OU | OU-1.2 | └ 別名で届く値は、別名を書いたキーの位置 | | ◯ | ◯ | | | | |
| OU | OU-2 | **[値]** | | | | | | | |
| OU | OU-2.1 | └ 別名の先の値が展開される | | ◯ | | | | | |
| OU | OU-2.2 | └ YAML 1.1 の暗黙の型どおりの JSON の値（.inf・日付・60進は文字のまま） | | | | ◯ | | | |
| OU | OU-2.3 | └ 読めない数は null（文字のまま扱う）、符号つき・0 は数 | | | | | ◯ | | |
| OU | OU-3 | **[道の表記]** | | | | | | | |
| OU | OU-3.1 | └ JSON Pointer で `~1`・`~0` に逃がし、ドットの道に戻せる | | | | | | ◯ | |
| OU | OU-3.2 | └ ドットの道は null | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `YamlTreeConverterTest#positionsOfKeysAndItems` [Unit]
- C02: `YamlTreeConverterTest#aliasValuesUseTheReferencePosition` [Unit]
- C03: `YamlTreeConverterTest#aliasListItemUsesAliasPosition` [Unit]
- C04: `YamlTreeConverterTest#scalarTypes` [Unit] — 19 の値を1列にまとめた（どれも「暗黙の型どおりの値」）
- C05: `YamlTreeConverterTest#unreadableNumbersStayText` [Unit]
- C06: `YamlTreeConverterTest#jsonPointers`（逃がしと戻し） [Unit]
- C07: `YamlTreeConverterTest#jsonPointers`（空・null） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。位置の探し方は `SafeYamlReaderTest#positionsLookup`（SafeYamlReader の表）でも確かめるが、そちらは口の型（`YamlPositions.Location`）への写しを見る。

---

## validate

### PatternChecker（正規表現の確かめ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[正規表現]** | | | | | | | |
| IN | IN-1.1 | └ 正しい形 | ◯ | | | | | | |
| IN | IN-1.2 | └ 閉じていない括弧・逆の範囲の回数 | | ◯ | | | | | |
| IN | IN-1.3 | └ 1000 コードポイントちょうど（ASCII・サロゲートペア） | | | ◯ | | | | |
| IN | IN-1.4 | └ 1001 文字 | | | | ◯ | | | |
| IN | IN-2 | **[確かめの実行]** | | | | | | | |
| IN | IN-2.1 | └ 既定の実行 | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-2.2 | └ コンパイルが時間の上限内に終わらない | | | | | ◯ | | |
| IN | IN-2.3 | └ 実行器が受け付けない（停止済み） | | | | | | ◯ | |
| IN | IN-2.4 | └ 待つ間にスレッドが割り込まれている | | | | | | | ◯ |
| OU | OU-1 | **[判定]** | | | | | | | |
| OU | OU-1.1 | └ VALID | ◯ | | ◯ | | | | |
| OU | OU-1.2 | └ INVALID | | ◯ | | | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ TOO_LONG | | | | ◯ | | | |
| OU | OU-2 | **[後の状態]** | | | | | | | |
| OU | OU-2.1 | └ コンパイルは始まっていた（あきらめた）、閉じると実行器が止まる | | | | | ◯ | | |
| OU | OU-2.2 | └ 割り込みの印が残る | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `PatternCheckerTest#validAndInvalid`（正しい形） [Unit]
- C02: `PatternCheckerTest#validAndInvalid`（誤りの2件） [Unit]
- C03: `PatternCheckerTest#lengthBoundary`（1000 の2件） [Unit]
- C04: `PatternCheckerTest#lengthBoundary`（1001） [Unit]
- C05: `PatternCheckerTest#timeoutIsInvalid` [Unit]
- C06: `PatternCheckerTest#rejectedIsInvalid` [Unit]
- C07: `PatternCheckerTest#interruptedIsInvalid` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ）: C02・C03・C04 は `DslSemanticValidatorTest#patterns`（DslSemanticValidator（参照・値）の C09〜C11）と同じ入力の形。意味の検証の側は、判定を誤りの文言の鍵と path に写すことを確かめるため、まとめる候補（消す候補ではない）。 残した（まとめない）: テストのクラスと対象（判定の部品と意味の検証の写し）が違う。
- 時間の上限の値（100ms）は `DslResultTypesTest#formatLimits` で固定している。

### DslSchemaValidator（同梱の JSON Schema による構文の検証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL の文書]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 正しい見本 | ◯ | | | | | | | | | | | | |
| IN | IN-1.2 | └ 型の名前に `int unsigned` などの符号なし | ◯ | | | | | | | | | | | | |
| IN | IN-1.3 | └ 必須の項目の欠けと型の誤り（2件） | | ◯ | | | | | | | | | | | |
| IN | IN-1.4 | └ 接続の項目（url・username・password）を根と表に書く | | | ◯ | | | | | | | | | | |
| IN | IN-1.5 | └ 列挙の値に 150 文字の値 | | | | ◯ | | | | | | | | | |
| IN | IN-1.6 | └ 数の下限・上限、並びの最小の個数、文字の最小の長さ、許さない組の違反 | | | | | ◯ | | | | | | | | |
| IN | IN-1.7 | └ DSL の中の `$ref`（外部の URL を指す） | | | | | | ◯ | | | | | | | |
| IN | IN-1.8 | └ 版 1 の形（平らな tables） | | | | | | | | ◯ | | | | | |
| IN | IN-1.9 | └ スキーマの表示名の欠けと未知の項目 | | | | | | | | | ◯ | | | | |
| IN | IN-1.10 | └ メニューの表が名前だけ | | | | | | | | | | ◯ | | | |
| IN | IN-1.11 | └ メニューの表に余分な項目 | | | | | | | | | | | ◯ | | |
| IN | IN-1.12 | └ メニューの表にスキーマの欠け | | | | | | | | | | | | ◯ | |
| IN | IN-2 | **[検証の部品]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 外部の URL を参照する JSON Schema で作る | | | | | | | ◯ | | | | | | |
| IN | IN-2.2 | └ networknt の道が null | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 誤り0件 | ◯ | | | | | | | | | | | | |
| OU | OU-1.2 | └ 誤りがすべて SYNTAX で、行・桁・path を持つ | | ◯ | ◯ | | | | | | | | | | |
| OU | OU-1.3 | └ SYNTAX_TYPE（期待の型と書いた値を埋める） | | ◯ | | | | | | | | ◯ | | | |
| OU | OU-1.4 | └ SYNTAX_REQUIRED（欠けた項目の名前を埋める、親の path） | | ◯ | | | | | | ◯ | ◯ | | | ◯ | |
| OU | OU-1.5 | └ SYNTAX_UNKNOWN_PROPERTY（項目の path） | | | ◯ | | | ◯ | | ◯ | ◯ | | ◯ | | |
| OU | OU-1.6 | └ SYNTAX_ENUM、書いた値は先頭の 100 文字だけを埋める | | | | ◯ | | | | | | | | | |
| OU | OU-1.7 | └ SYNTAX_MINIMUM・MAXIMUM・MIN_ITEMS・MIN_LENGTH・INVALID がそれぞれの鍵になる（下限の値と書いた値を埋める） | | | | | ◯ | | | | | | | | |
| OU | OU-1.8 | └ 部品を作るときに例外 | | | | | | | ◯ | | | | | | |
| OU | OU-1.9 | └ 空の指し示し | | | | | | | | | | | | | ◯ |
| OU | OU-2 | **[漏れと外部への接続]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 接続の項目の値が誤りに出ない | | | ◯ | | | | | | | | | | |
| OU | OU-2.2 | └ URL を読みに行かない（要求 0 件）、誤りに URL が出ない | | | | | | ◯ | ◯ | | | | | | |
| OU | OU-2.3 | └ 部品の文言（例外の名前・networknt・英語の説明）が出ない | | ◯ | ◯ | | ◯ | | | ◯ | | | | | |

#### 2. 列とテストの対応表
- C02: `DslSchemaValidatorTest#unsignedTypeNamesPass` [Unit] — 見本そのままも通ることを同じメソッドで確かめる
- C03: `DslSchemaValidatorTest#twoSyntaxErrorsWithPositions` [Unit]
- C04: `DslSchemaValidatorTest#connectionItemsAreUnknownWithoutValues` [Unit]
- C05: `DslSchemaValidatorTest#userValueIsCut` [Unit]
- C06: `DslSchemaValidatorTest#otherKeywords` [Unit]
- C07: `DslSchemaValidatorTest#refInDslIsUnknownAndNotFetched` [Unit]
- C08: `DslSchemaValidatorTest#externalReferenceInSchemaIsNotFetched` [Unit]
- C09: `DslSchemaValidatorTest#flatTablesIsUnknownInVersion2` [Unit]
- C10: `DslSchemaValidatorTest#schemaShape` [Unit]
- C11: `DslSchemaValidatorTest#menuTableMustBeAPair`（名前だけ） [Unit]
- C12: `DslSchemaValidatorTest#menuTableMustBeAPair`（余分な項目） [Unit]
- C13: `DslSchemaValidatorTest#menuTableMustBeAPair`（スキーマの欠け） [Unit]
- C14: `DslSchemaValidatorTest#pointerOfNullPath` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01（`validSamplePasses`。残す側は C02）。C02 は最後に同じ正しい見本をそのまま同じ検証の部品に通し、誤り0件を確かめるため、C01 の入力と確かめを完全に含む（段4）。
- 重複候補（表をまたぐ）: C02 の見本そのままの確かめは `DslSemanticValidatorTest#validSamplePasses` とその補助（どの列も構文の検証が通ることを先に確かめる）とも重なる。対象が違うため重複ではない。
- C04（対象DB の接続情報を DSL から受け取らない）・C07・C08（外部の URL を読まない）は Forbidden の決まりの裏付けのため、消す候補にしない。
- メソッド名の `pointerOfNullPath` は表示名（「networknt の道が JSON Pointer になる」）より狭く、null の場合だけを確かめる（`[要確認: null 以外の道の写しを確かめるテストの場所]`）。

### DslSemanticValidator（参照・値の検証）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 構文の検証は通る | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[DSL の文書]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 正しい見本 | ◯ | | | | | | | | | | | | |
| IN | IN-2.2 | └ 外部キー・REFERENCE・LOOKUP が無い表を指す | | ◯ | | | | | | | | | | | |
| IN | IN-2.3 | └ 主キー・外部キー（自分の列・相手の列）・表示の列・LOOKUP の検索と一覧の列が無い列を指す | | | ◯ | | | | | | | | | | |
| IN | IN-2.4 | └ 一覧の順が表の中で重なる | | | | ◯ | | | | | | | | | |
| IN | IN-2.5 | └ 入力の部品と選択肢の元の食い違い（text に FIXED・lookup に REFERENCE・radio に選択肢なし） | | | | | ◯ | | | | | | | | |
| IN | IN-2.6 | └ 部品と元の組の判定（select と REFERENCE・radio と LOOKUP・checkbox と元なし） | | | | | | ◯ | | | | | | | |
| IN | IN-2.7 | └ FIXED の値が重なる | | | | | | | ◯ | | | | | | |
| IN | IN-2.8 | └ min が max より大きい・minLength が maxLength より大きい | | | | | | | | ◯ | | | | | |
| IN | IN-2.9 | └ 正規表現が誤り | | | | | | | | | ◯ | | | | |
| IN | IN-2.10 | └ 正規表現が 1000 文字ちょうど | | | | | | | | | | ◯ | | | |
| IN | IN-2.11 | └ 正規表現が 1001 文字 | | | | | | | | | | | ◯ | | |
| IN | IN-2.12 | └ 種類の違う意味の誤りが4つ | | | | | | | | | | | | ◯ | |
| IN | IN-2.13 | └ 外部キーが別のスキーマの表を指す（スキーマ2つ） | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[誤り]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 0件 | ◯ | | | | | | | | | ◯ | | | |
| OU | OU-1.2 | └ SEMANTIC_UNKNOWN_TABLE（参照の path、表の名前を埋める） | | ◯ | | | | | | | | | | | ◯ |
| OU | OU-1.3 | └ 無い列の誤り（参照の path、表と列の名前を埋める） | | | ◯ | | | | | | | | | | |
| OU | OU-1.4 | └ SEMANTIC_DUPLICATE_ORDER（後の列の path と行、順の値を埋める） | | | | ◯ | | | | | | | | | |
| OU | OU-1.5 | └ 部品と元の食い違い（options または formPart の path、部品と元の名前を埋める） | | | | | ◯ | | | | | | | | |
| OU | OU-1.6 | └ 組の判定が真・偽で返る | | | | | | ◯ | | | | | | | |
| OU | OU-1.7 | └ SEMANTIC_OPTIONS_DUPLICATE_VALUE（後の値の path） | | | | | | | ◯ | | | | | | |
| OU | OU-1.8 | └ SEMANTIC_MIN_LENGTH_GREATER_THAN_MAX_LENGTH・MIN_GREATER_THAN_MAX（後の検証の path、両方の値を埋める） | | | | | | | | ◯ | | | | | |
| OU | OU-1.9 | └ SEMANTIC_INVALID_PATTERN（値の path） | | | | | | | | | ◯ | | | | |
| OU | OU-1.10 | └ SEMANTIC_PATTERN_TOO_LONG（上限の値を埋める） | | | | | | | | | | | ◯ | | |
| OU | OU-1.11 | └ 見つけた誤りをすべてまとめて返す（4件） | | | | | | | | | | | | ◯ | |
| OU | OU-1.12 | └ SEMANTIC_SCHEMA_COUNT も出る | | | | | | | | | | | | | ◯ |
| OU | OU-2 | **[誤りの共通の形]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ すべて SEMANTIC で、文言の鍵は一覧の中、部品の文言を含まない | | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `DslSemanticValidatorTest#validSamplePasses` [Unit]
- C02: `DslSemanticValidatorTest#unknownReferencedTables` [Unit] — 3件の参照を1列にした（同じ OU）
- C03: `DslSemanticValidatorTest#unknownColumns` [Unit] — 6件の参照を1列にした（同じ OU）
- C04: `DslSemanticValidatorTest#duplicateListOrder` [Unit]
- C05: `DslSemanticValidatorTest#formPartAndOptions`（検証の3件） [Unit]
- C06: `DslSemanticValidatorTest#formPartAndOptions`（`matches` の3件） [Unit]
- C07: `DslSemanticValidatorTest#duplicateFixedValue` [Unit]
- C08: `DslSemanticValidatorTest#contradictingBounds` [Unit]
- C09: `DslSemanticValidatorTest#patterns`（誤り） [Unit]
- C10: `DslSemanticValidatorTest#patterns`（1000） [Unit]
- C11: `DslSemanticValidatorTest#patterns`（1001） [Unit]
- C12: `DslSemanticValidatorTest#allErrorsAreReturned` [Unit]
- C13: `DslSemanticValidatorTest#referencesStayInsideTheSchema` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12（4件まとめて返す）は C02・C04・C09 と、下の表の C01（メニューの無い表）の入力を組み合わせたもの。件数だけを見るため、個々の列とは OU が違う（重複ではない）。
- 重複候補（表をまたぐ）: C09〜C11 と PatternChecker の C02〜C04。まとめる候補。 残した（まとめない）: PatternChecker の表の同じ組と同じ理由（対象が違う）。
- C02 と C13 は同じ OU-1.2。C13 はスキーマの外の表を指す場合で、IN が違う。

### DslSemanticValidator（メニューとスキーマの数）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[メニュー]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ 項目が DSL に無い表を指す | ◯ | | | | | | | | | | | |
| IN | IN-1.2 | └ 項目が DSL に無いスキーマを指す | | ◯ | | | | | | | | | | |
| IN | IN-1.3 | └ 表も子も無い項目（根と入れ子、`[]` と null） | | | ◯ | | | | | | | | | |
| IN | IN-1.4 | └ 深さ 5 の1本の枝 | | | | | | | ◯ | | | | | |
| IN | IN-1.5 | └ 深さ 6 の1本の枝 | | | | | | | | ◯ | | | ◯ | ◯ |
| IN | IN-1.6 | └ 深さ 8 の1本の枝 | | | | | | | | | ◯ | | | |
| IN | IN-1.7 | └ 6 段目に項目が2つ | | | | | | | | | | ◯ | | |
| IN | IN-2 | **[スキーマ]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ 0個 | | | | ◯ | | | | | | | | |
| IN | IN-2.2 | └ 2個 | | | | | ◯ | | | | | | | |
| IN | IN-2.3 | └ 1個（任意の名前） | | | | | | ◯ | | | | | | |
| IN | IN-3 | **[深さの検証]** | | | | | | | | | | | | |
| IN | IN-3.1 | └ 外すと指定（起動時の読み込み） | | | | | | | | | | | ◯ | |
| IN | IN-3.2 | └ 行うと指定・指定なし | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[誤り]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ 0件 | | | | | | ◯ | ◯ | | | | ◯ | |
| OU | OU-1.2 | └ SEMANTIC_MENU_UNKNOWN_TABLE（項目の table の path、スキーマと表の名前を埋める） | ◯ | ◯ | | | | | | | | | | |
| OU | OU-1.3 | └ 位置（行・桁）を持つ | ◯ | | | | ◯ | | | ◯ | | | | |
| OU | OU-1.4 | └ SEMANTIC_MENU_EMPTY（項目の path、DSL の順） | | | ◯ | | | | | | | | | |
| OU | OU-1.5 | └ SEMANTIC_SCHEMA_COUNT（`schemas`、個数を埋める） | | | | ◯ | ◯ | | | | | | | |
| OU | OU-1.6 | └ SEMANTIC_MENU_DEPTH 1件（6 段目の path、上限の値を埋める） | | | | | | | | ◯ | | | | ◯ |
| OU | OU-1.7 | └ 深すぎる項目の子孫は重ねて出さず、6 段目の項目ごとに1件 | | | | | | | | | ◯ | ◯ | | |
| OU | OU-2 | **[誤りの共通の形]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ すべて SEMANTIC で、部品の文言を含まない | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | | |

#### 2. 列とテストの対応表
- C01: `DslSemanticValidatorTest#menuUnknownTable` [Unit]
- C02: `DslSemanticValidatorTest#menuUnknownSchema` [Unit]
- C03: `DslSemanticValidatorTest#menuWithoutTableOrItems` [Unit]
- C04: `DslSemanticValidatorTest#schemaCount`（0個） [Unit]
- C05: `DslSemanticValidatorTest#schemaCount`（2個） [Unit]
- C06: `DslSemanticValidatorTest#schemaCount`（任意の名前の1個） [Unit]
- C07: `DslSemanticValidatorTest#menuDepthBoundary`（5） [Unit]
- C08: `DslSemanticValidatorTest#menuDepthBoundary`（6） [Unit]
- C09: `DslSemanticValidatorTest#menuDepthReportsFirstLevelOnly`（8） [Unit]
- C10: `DslSemanticValidatorTest#menuDepthReportsFirstLevelOnly`（6 段目に2つ） [Unit]
- C11: `DslSemanticValidatorTest#depthCheckCanBeLeftOut`（外す） [Unit]
- C12: `DslSemanticValidatorTest#depthCheckCanBeLeftOut`（行う・指定なし） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08 と C12 は「深さ 6 → 誤り1件」で同じ組（C12 は件数だけ、C08 は path・位置・埋める値まで見る）。同じ層・同じ入力のため、C12 の「指定なし」の部分は C08 と重なる → C12 は「行うと明示した場合」だけを残してまとめる候補。 残した（まとめない）: C12 の「指定なし」の確かめを外す形は確かめを消す形で、依頼の個別の候補でもないため、段4のまとめ方に当たらない。C12 は外す・行う・指定なしの3つを並べて比べる1本として読みやすい。
- 重複候補（表をまたぐ）: C07〜C10 は MenuDepth の表の `overDepth`（C02・C03）と同じ判定を、意味の検証の誤りへ写して確かめる。層は同じ Unit だが対象が違う。C09・C10 は MenuDepth の C03（最初の段だけを並べる）と考え方が同じで、まとめる候補（小さい）。 残した（まとめない）: テストのクラスと対象（深さの数え方と意味の検証の誤りへの写し）が違う。
- C11 の「起動時に深さの検証を外す」は、起動時の読み込みでは深すぎる枝を落とす（`DefaultDslReader#readAtStartup`）ことの前提。

---

## service

### DefaultDslReader（投稿の読み込み: 上限・版・誤りの段の順・ハッシュ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[本文の大きさ・1行の長さ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 大きさが 10MiB ちょうど（正しい見本＋コメント） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 大きさが 10MiB＋1 バイト |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 末尾のコメントの行が 1行の上限ちょうど |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 末尾のコメントの行が 1行の上限＋1 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[版]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 版 2（正しい見本） | ◯ | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.2 | └ 版の項目が無い（ほかに構文と意味の誤りもある） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 版が 1 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 版が 3 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 版が文字の "2" |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 版が 2.0 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 版が非常に大きな整数 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 版が並び |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 版が対応表 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 空の本文 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ コメントだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 根が並び |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 根がただの文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.14 | └ 版が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[誤りの重なり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 版の誤りに加えて未知の項目（構文の誤り）もある |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 構文の誤りと意味の誤りの両方 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ 読み込みの誤り（版のキーの重複）と版・構文の誤り |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.4 | └ 読み込みの誤り（タグ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.5 | └ 意味の誤りだけ（構文は正しい） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[その他の呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ hash に同じバイト・1バイト違い・空 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ read・hash に null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Valid | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Invalid（誤り1件だけ） |  |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.3 | └ NullPointerException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[誤りの中身]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ SIZE_LIMIT（SIZE_LIMIT の鍵、上限のバイト数を埋める、位置・path なし） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ SIZE_LIMIT（LINE_LIMIT の鍵、その行と上限＋1 の桁、path なし） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ UNSUPPORTED_VERSION（VERSION_MISSING、path は version、位置なし） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ UNSUPPORTED_VERSION（VERSION_UNSUPPORTED、埋める値2つで後ろが 2、版の行の1桁目） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ UNSUPPORTED_VERSION（VERSION_MISSING） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ SYNTAX だけ（意味の誤りは出ない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.7 | └ DUPLICATE_KEY（path は version）だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.8 | └ FORBIDDEN_TAG だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.9 | └ SEMANTIC だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.10 | └ 文言の鍵は一覧の中で、埋める値に部品の文言が無い |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-3 | **[モデルとハッシュ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ モデルが DSL と同じ中身（メニュー・スキーマ・表・カラム・検証・選択肢・外部キー・一覧の書式） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ ハッシュは本文の SHA-256（同じなら同じ、1バイト違えば違う、64 桁の小文字の16進） | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `DefaultDslReaderTest#validSampleBecomesModel` [Unit]
- C02: `DefaultDslReaderTest#sizeLimitBoundary`（10MiB ちょうど） [Unit]
- C03: `DefaultDslReaderTest#sizeLimitBoundary`（＋1 バイト） [Unit]
- C04: `DefaultDslReaderTest#lineLengthLimitOnSubmit`（上限ちょうど） [Unit]
- C05: `DefaultDslReaderTest#lineLengthLimitOnSubmit`（上限＋1） [Unit]
- C06: `DefaultDslReaderTest#hashOfBytes` [Unit]
- C07: `DefaultDslReaderTest#missingVersion` [Unit]
- C08〜C14: `DefaultDslReaderTest#unsupportedVersion`（引数の7件: 1・3・"2"・2.0・大きな整数・並び・対応表） [Unit]
- C15〜C19: `DefaultDslReaderTest#emptyBody`（引数の5件: 空・コメントだけ・並び・文字・null の版） [Unit]
- C20: `DefaultDslReaderTest#syntaxBeforeSemantic` [Unit]
- C21: `DefaultDslReaderTest#readingErrorStopsEarly`（版のキーの重複） [Unit]
- C22: `DefaultDslReaderTest#readingErrorStopsEarly`（タグ） [Unit]
- C23: `DefaultDslReaderTest#semanticErrors` [Unit]
- C24: `DefaultDslReaderTest#nullBodyIsProgrammingError` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08〜C14 は同じ OU で版の書き方だけが違う。版の型の読み違い（文字の "2"・2.0）を確かめるため、引数として残す価値がある。C15〜C19 も同じ。
- 重複候補（表をまたぐ）: C05 は `SafeYamlParserTest#lineLengthBoundary`（SafeYamlParser（上限）の C08）と同じ判定を、読み込みの口で確かめる（どちらも Unit）。C21・C22 は SafeYamlParser の重複キー・タグの列と同じ誤りを口から確かめ、「読み込みの誤りで止まり、版・構文・意味へ進まない」ことが加わる。C23 は DslSemanticValidator の列と重なるが、段の順の確かめとして価値がある。いずれもまとめる候補（小さい）。 残した（まとめない）: どれも部品と口で対象が違い、口の側は段の順（読み込みの誤りで止まる）を確かめる。DSL の上限・重複キー・タグの確かめ（`project.md` の Mandated）のため減らさない。
- 重複候補: C03（大きさの上限）は `SafeYamlReaderTest#sizeLimitBoundary`（SafeYamlReader の C02）と同じ考え方だが、上限の値と口が違う。

### DefaultDslReader（投稿の読み込み: DSL の内容の誤り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL の文書（版 2・構文は正しい）]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ スキーマ0個 | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ スキーマ2個 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ スキーマ1個（正しい見本） |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 同じ名前のスキーマを2回書く |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ スキーマの中で同じ名前の表を2回書く |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ メニューの項目が無いスキーマを指す |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ メニューの項目が無い表を指す |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ メニューの深さ 5 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ メニューの深さ 6 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ 根と表に外部の URL を指す `$ref` |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Valid（スキーマ1個・メニュー1件のモデル） |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ Invalid（誤り1件だけ） | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-2 | **[誤りの中身]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ SEMANTIC_SCHEMA_COUNT（SEMANTIC、path は schemas） | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ DUPLICATE_KEY（重なった名前の path） |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ SEMANTIC_MENU_UNKNOWN_TABLE（menus の table の path、スキーマと表の名前を埋める） |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2.4 | └ SEMANTIC_MENU_DEPTH（6 段目の path と行、上限の値を埋める） |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.5 | └ SYNTAX_UNKNOWN_PROPERTY、URL を読みに行かない（要求 0 件） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.6 | └ 文言の鍵は一覧の中で、埋める値に部品の文言が無い | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `DefaultDslReaderTest#schemaCountZeroOneTwo`（0個） [Unit]
- C02: `DefaultDslReaderTest#schemaCountZeroOneTwo`（2個） [Unit]
- C03: `DefaultDslReaderTest#schemaCountZeroOneTwo`（1個） [Unit]
- C04: `DefaultDslReaderTest#duplicateSchemaAndTableNames`（スキーマ） [Unit]
- C05: `DefaultDslReaderTest#duplicateSchemaAndTableNames`（表） [Unit]
- C06: `DefaultDslReaderTest#menuPairToMissingTarget`（スキーマ） [Unit]
- C07: `DefaultDslReaderTest#menuPairToMissingTarget`（表） [Unit]
- C08: `DefaultDslReaderTest#menuDepthBoundary`（5） [Unit]
- C09: `DefaultDslReaderTest#menuDepthBoundary`（6） [Unit]
- C10: `DefaultDslReaderTest#externalRefIsNotFetched` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（表をまたぐ・同じ層 Unit）: この表の列は、部品ごとのテストとほぼ同じ入力と OU を、読み込みの口を通して確かめ直している。
  - C01・C02・C03 と `DslSemanticValidatorTest#schemaCount`（DslSemanticValidator（メニューとスキーマの数）の C04〜C06）
  - C04 と `SafeYamlParserTest#duplicateSchemaIsRejected`（SafeYamlParser（タグ・重複キー…）の C08）
  - C06 と `DslSemanticValidatorTest#menuUnknownSchema`、C07 と `#menuUnknownTable`
  - C08・C09 と `DslSemanticValidatorTest#menuDepthBoundary`（同じ表の C07・C08）
  - C10 と `DslSchemaValidatorTest#refInDslIsUnknownAndNotFetched`（DslSchemaValidator の C07）
  口のテストは「部品が正しくつながっていること」を見る価値があるが、OU まで同じ粒度で確かめる必要は薄い。部品の側を正とし、口の側は代表の1件（例: スキーマの数は C02 だけ）にまとめる候補。C10 は外部の URL を読まない決まりの裏付けのため、まとめる候補にとどめる。 残した（まとめない）: 口の側を代表の1件に絞る形は確かめを消す形で、依頼の個別の候補でもないため、段4のまとめ方に当たらない。

### DefaultDslReader（起動時の読み込み: `readAtStartup`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL の文書]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 末尾のコメントの行が 1行の上限ちょうど | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 末尾のコメントの行が 1行の上限＋1 |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ メニューの深さ 7（ほかは正しい） |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 正しい見本（上限内のメニュー） |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 版 1 |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ メニューの深さ 6 に加え、スキーマ2個（メニューの無い表も） |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ null |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Valid | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ Invalid（誤り1件） |  | ◯ |  |  | ◯ | ◯ |  |
| OU | OU-1.3 | └ NullPointerException |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[中身]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ LINE_LIMIT の誤り（適用済みの DSL も読めなくなる） |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 深すぎる枝を落とし、子を失ったまとまりもさかのぼって落とし、落とした件数を返す（メニュー0件、表は残る） |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ ハッシュは本文のハッシュ（落とした後もそのまま） |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 落とした件数 0、投稿の読み込みと同じモデル |  |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ UNSUPPORTED_VERSION |  |  |  |  | ◯ |  |  |
| OU | OU-2.6 | └ 深さ以外の意味の誤り（SEMANTIC_SCHEMA_COUNT）だけが出て、深さの誤りは出ない |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `DefaultDslReaderTest#lineLengthLimitAtStartup`（上限ちょうど） [Unit]
- C02: `DefaultDslReaderTest#lineLengthLimitAtStartup`（上限＋1） [Unit]
- C03: `DefaultDslReaderTest#readAtStartupPrunes`（深さ 7） [Unit]
- C04: `DefaultDslReaderTest#readAtStartupPrunes`（正しい見本） [Unit]
- C05: `DefaultDslReaderTest#readAtStartupRejectsOtherErrors`（版 1） [Unit]
- C06: `DefaultDslReaderTest#readAtStartupRejectsOtherErrors`（深さ 6 とスキーマ2個） [Unit]
- C07: `DefaultDslReaderTest#readAtStartupRejectsOtherErrors`（null） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 は投稿の読み込みの表の C04・C05 と同じ入力で、口だけが違う（起動時も1行の上限を当てる決まりの確かめ）。重複ではない。
- 重複候補（表をまたぐ）: C03 の落とした件数（7）は `MenuDepthTest#emptyGroupsArePrunedUpwards` の 7 段の枝と同じ計算。口が `MenuDepth.prune` を使うことの確かめとして価値がある。

### SafeYamlReader（上限つきの安全な YAML の読み込みの口）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[上限の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 小さな上限（大きさ・深さ・別名・展開の節・1行のどれかを境界に合わせる） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ DSL の上限 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ TRACE を有効にした本物の Spring の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.4 | └ 上限の値が範囲外（大きさ 0・深さ 0・別名が負・節 0・1行 0） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[本文の大きさ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 上限ちょうど | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 上限＋1 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 上限を超え、かつ UTF-8 でない |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[1行の長さ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 上限ちょうど |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 上限超え（値に読まれたくない数を含む） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[入れ子の深さ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 上限ちょうど |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 上限＋1 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[別名]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ コレクションを指す別名が上限ちょうど |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ コレクションを指す別名が上限＋1 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.3 | └ 別名の上限 0 で対応表を指す別名 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ 別名の上限 0 でただの値を指す別名 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ 展開の節が上限ちょうど |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.6 | └ 展開の節が上限＋1 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.7 | └ 展開が爆発する別名（9 段×9 個） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.8 | └ 自分を含む別名 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6 | **[タグ・重複キー・構文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 標準のタグ（`!!str`） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.2 | └ ローカルタグ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.3 | └ 外部へつなぐ部品のタグ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.4 | └ 重複キー |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-6.5 | └ 閉じていない流れの並び |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-6.6 | └ UTF-8 でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-6.7 | └ 閉じていない引用・文書が2つ・定義の無い別名 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-7 | **[読めた結果の使い方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-7.1 | └ 位置を JSON Pointer で探す（ある道・無い道） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-7.2 | └ 読めた結果と拒否の文字列化（キー・値に印の文字列） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-7.3 | └ 読めた結果（値に印の文字列）を TRACE で読む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Parsed（中身を読める） | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ Rejected |  | ◯ |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |
| OU | OU-1.3 | └ IllegalArgumentException（上限 0 の別名は受ける） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[拒否の種類と位置]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ TOO_LARGE、位置・path なし（読む前に拒否） |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ TOO_LARGE、その行と上限＋1 の桁、path なし |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ TOO_DEEP、深すぎる段の行と桁（位置なしの SYNTAX ではない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ TOO_MANY_ALIASES、別名の行と桁 |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ TOO_MANY_ALIASES（展開の節・爆発・再帰） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 5秒未満で止まる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ TAG_NOT_ALLOWED、1行目の値の桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ DUPLICATE_KEY、2つ目のキーの行・桁と path |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.9 | └ SYNTAX（行あり、UTF-8 でないときも SYNTAX） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[漏れ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 拒否の文字列に部品の例外の文・行の中身が出ず、path なし |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.2 | └ 位置を探せて、口の型（Location）で返り、件数がある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 読めた結果は節の数だけ、位置の対応表の文字列にも中身が出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ 拒否の文字列は種類と位置だけで、path（キーの名前）は出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.5 | └ TRACE のログに呼び出しの追跡は出て、本文・結果の木・拒否した所のキーの名前は出ない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `SafeYamlReaderTest#sizeLimitBoundary`（ちょうど） [Unit]
- C02: `SafeYamlReaderTest#sizeLimitBoundary`（＋1） [Unit]
- C03: `SafeYamlReaderTest#lineLengthLimit`（ちょうど） [Unit]
- C04: `SafeYamlReaderTest#lineLengthLimit`（超え） [Unit]
- C05: `SafeYamlReaderTest#sizeIsCheckedBeforeReading` [Unit]
- C06: `SafeYamlReaderTest#depthLimitBoundary`（N） [Unit]
- C07: `SafeYamlReaderTest#depthLimitBoundary`（N＋1） [Unit]
- C08: `SafeYamlReaderTest#aliasLimitBoundary`（N） [Unit]
- C09: `SafeYamlReaderTest#aliasLimitBoundary`（N＋1） [Unit]
- C10: `SafeYamlReaderTest#zeroAliasLimit`（対応表を指す別名） [Unit]
- C11: `SafeYamlReaderTest#zeroAliasLimit`（ただの値を指す別名） [Unit]
- C12: `SafeYamlReaderTest#expandedNodeLimitBoundary`（ちょうど） [Unit]
- C13: `SafeYamlReaderTest#expandedNodeLimitBoundary`（＋1） [Unit]
- C14: `SafeYamlReaderTest#aliasExplosionWithDslLimits` [Unit]
- C16: `SafeYamlReaderTest#recursiveAlias` [Unit]
- C17〜C19: `SafeYamlReaderTest#tagIsRejected`（引数の3件） [Unit]
- C20: `SafeYamlReaderTest#duplicateKeyIsRejected` [Unit]
- C21: `SafeYamlReaderTest#syntaxErrors`（YAML の誤り） [Unit]
- C22: `SafeYamlReaderTest#syntaxErrors`（UTF-8 でない） [Unit]
- C23: `SafeYamlReaderTest#rejectionHasNoComponentText` [Unit] — 4件の入力をループで確かめる。同じ OU のため1列にした
- C24: `SafeYamlReaderTest#limitsOutOfRange` [Unit]
- C25: `SafeYamlReaderTest#positionsLookup` [Unit]
- C26: `SafeYamlReaderTest#toStringHasNoContent`（読めた結果） [Unit]
- C27: `SafeYamlReaderTest#toStringHasNoContent`（拒否） [Unit]
- C28: `SafeYamlReaderSecretLeakIT#parsedResultLeaksNothing` [IT]
- C29: `SafeYamlReaderSecretLeakIT#rejectedResultLeaksNothing` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C15（`aliasExplosionWithSmallLimits`。残す側は C14）。爆発する別名の別名の数は 72 で、どちらの上限（別名 100）にも届かず、どちらも `YamlTreeConverter` の展開の節の数の上限（DSL の 100 万・小さな上限の 1,000）を超える同じ枝で止まり、同じ種類と 5 秒の確かめになる。本番と同じ上限で止まることを見る C14 を残した。
- 重複候補: C21 と C23 は「閉じていない流れの並び → SYNTAX」の入力が重なる（C23 はさらに部品の文が出ないことを確かめる）→ C21 の YAML の誤りの部分は C23 にまとめる候補。 残した（まとめない）: C21 の YAML の誤りの部分を外して C23 に寄せる形は、確かめ（行がある）を移して消す形で、依頼の個別の候補でもないため、段4のまとめ方に当たらない。C23 のループを `@ParameterizedTest` にするとケースの数が変わるため、形も変えない。
- 重複候補（Unit と IT）: C27（拒否の文字列に path が出ない）と C29（TRACE のログに出ない）は同じ入力。C29 は TraceAspect と Spring の配線を通した実際のログを見るため価値がある。`SafeYamlReaderSecretLeakIT` は機能ごとの SecretLeakIT の決まりで必要なため、まとめる候補にとどめる。 残した（まとめない）: 層（Unit と IT）が違い、`SafeYamlReaderSecretLeakIT` は機能ごとの SecretLeakIT の決まりで必要。
- 重複候補（表をまたぐ）: SafeYamlParser の2つの表の列と入力が重なるものは、そちらの変換メモに書いた（深さ・別名・爆発・再帰・タグ・構文・UTF-8）。

### ActiveDslModelStore（適用中のモデルの保持と提供）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |
| IN | IN-1.1 | └ 空 → M1 → M2 → null の順に入れ替える | ◯ |  |  |
| IN | IN-1.2 | └ 取り出した後に入れ替える |  | ◯ |  |
| IN | IN-1.3 | └ 4 つの読み手が読む間に、書き手が M1 と M2 を 2 万回入れ替える |  |  | ◯ |
| OU | OU-1 | **[読める値]** |  |  |  |
| OU | OU-1.1 | └ Absent → Present（M1）→ Present（M2）→ Absent | ◯ |  |  |
| OU | OU-1.2 | └ 取り出した値は後の入れ替えで変わらない |  | ◯ |  |
| OU | OU-1.3 | └ 読み手は常に M1 か M2 のどちらか一方の Present を見て、ハッシュとモデルが食い違わない |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ActiveDslModelStoreTest#replaceSequence` [Unit] — 前の段の状態を引き継ぐ一連の流れのため1列にした
- C02: `ActiveDslModelStoreTest#takenModelIsStable` [Unit]
- C03: `ActiveDslModelStoreTest#replacementIsAtomicForReaders` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

---

## dsl 直下（公開と構造）

### DSL の JSON Schema の公開（`GET /dsl/dsl-schema-v2.json`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[要求]** |  |  |  |
| IN | IN-1.1 | └ ログインなしで JSON Schema の公開の道を GET | ◯ | ◯ | ◯ |
| OU | OU-1 | **[応答]** |  |  |  |
| OU | OU-1.1 | └ 200、application/json | ◯ |  |  |
| OU | OU-1.2 | └ 本文が同梱の正本と同じ（2020-12 の $schema） | ◯ |  |  |
| OU | OU-1.3 | └ dbType と name に説明があり、符号なしの型の名前と PostgreSQL に触れる |  | ◯ |  |
| OU | OU-1.4 | └ nosniff の見出しがあり、Cookie を設定しない |  |  | ◯ |
| OU | OU-2 | **[成果物]** |  |  |  |
| OU | OU-2.1 | └ 配信用の写し（static）が正本と同じ |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `config.ExposureIT.DslSchemaPublication#schemaIsPublic` [IT]（2巡目 段1で、もとの `DslSchemaPublicationIT` から移した。文脈の違いは公開の試しの API の設定だけで、JSON Schema の配信に関わらない）
- C02: `config.ExposureIT.DslSchemaPublication#schemaDescribesUnsignedNames` [IT]（同上）
- C03: `config.ExposureIT.DslSchemaPublication#schemaHeadersAndCopy` [IT]（同上）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。3列とも同じ要求を送るが、OU は重ならない。
- 公開の道の値は `DslResultTypesTest#formatLimits`（DslMessageKeys・DslFormat の C02）でも固定している。

### 構造の決まり（dsl の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[決まり]** |  |  |  |  |
| IN | IN-1.1 | └ dsl は targetdb・dslmanage・web・repository に依存せず、決めた下位パッケージだけを持つ | ◯ |  |  |  |
| IN | IN-1.2 | └ parse と validate は dsl の外から使われない |  | ◯ |  |  |
| IN | IN-1.3 | └ Jackson と snakeyaml-engine の YAML の読み手を使わない |  |  | ◯ |  |
| IN | IN-1.4 | └ SnakeYAML のオブジェクトの生成（constructor・Yaml.load）を使わず、節の木の部品だけを使う |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ 違反なし | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 規則が SnakeYAML の使い方を見分けている（Composer への依存がある） |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DslBoundaryArchitectureTest#dslStaysIndependent` [Arch]
- C02: `DslBoundaryArchitectureTest#parseAndValidateStayInside` [Arch]
- C03: `DslBoundaryArchitectureTest#noOtherYamlReaders` [Arch]
- C04: `DslBoundaryArchitectureTest#noObjectConstruction` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C04 は `SafeYamlParserTest#tagsAreRejected`（タグでオブジェクトが作られない）を構造の面から裏付ける。振る舞いと構造の両面のため重複ではない。
