# 業務データ（domain）のテストの PCL

`backend/src/test/java/cherry/mastersmith/businessdata/domain/` のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

- `backend/src/test/java/cherry/mastersmith/businessdata/domain/AuditDetailBuilderTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/BusinessDataAuditReasonTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ColumnDefinitionWriteItemsConsistencyTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ColumnWriteRulesFactoryTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ContainsPatternPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ContainsPatternTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/DeadlinePatternMatcherPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/DeadlinePatternMatcherTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/DeadlinePatternTimingTest.java` [Unit]（実時間の測り）
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/IdentifierMatchingPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferencePolicyPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferencePolicyTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceReadDeadlinePropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceReadDeadlineTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceReadFailureTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceRowsRequestValidatorPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceRowsRequestValidatorTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceTypesTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceWritePolicyPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceWritePolicyTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ReferenceWriteTypesTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/SearchOperatorPolicyPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/SearchOperatorPolicyTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/SearchRequestValidatorTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/TableAccessPolicyPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/TableAccessPolicyTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/ValueTypesTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/WriteRequestValidatorPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/WriteRequestValidatorTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/domain/WriteValueTypesTest.java` [Unit]

## 表の目次

1. AuditDetailBuilder
2. BusinessDataAuditReason（と BusinessDataAuditResult.failureOf）
3. 定義の検証の材料とサーバーの検証の境界の一致（ColumnValidation × WriteRequestValidator）
4. ColumnWriteRulesFactory（と ColumnValidation.from）
5. ContainsPattern
6. DeadlinePatternMatcher
7. SqlIdentifiers.quoteKnown（識別子の照合と引用）
8. ReferencePolicy（参照の可否 accessOf）
9. ReferencePolicy（ピッカーとラベル: usableSearchFields・labelColumn・labelValueTypeOf・pickerOf）
10. ReferencePolicy（読み取りの仕様: fixedOrder・optionsSpec・pickerSpec・labelSpec・checkSpec）
11. ReferencePolicy（値の比べ方: distinctByValue・sameReferenceValue）
12. ReferenceReadDeadline
13. ReferenceReadFailure
14. ReferenceRowsRequestValidator.validate（参照先の検索 API の本文の形）
15. 参照先の読み取りの結果の型（ReferenceRowsQuery・ReferenceRows・ReferenceRow・ReferenceValue・ReferenceCheckResult・ReferenceCountState）
16. 参照の値の型（DefinitionPurpose・ReferenceTarget・文字列の形）
17. 参照の値の型（ReferenceField・PickerSearchField・ReferenceReadSpec の不変条件）
18. 保存前の参照の段の値の型（ReferenceCheckItem・PreviousReferenceValues・ReferenceStepOutcome・RequiredReferenceState・WriteValidation.Valid）
19. ReferenceWritePolicy（前の値との比べ: unchanged）
20. ReferenceWritePolicy（必須の参照の判定: decide・ofDecision・ofCheck・statusOf）
21. ReferenceWritePolicy（段の結果のまとめと写し: combine・rejectionOf・fieldErrorsOf・監査の理由）
22. SearchOperatorPolicy.rule（検索の演算子と型の表）
23. SearchRequestValidator.validateSearch（一覧と検索の本文）
24. SearchRequestValidator.validateKey（詳細の主キー）
25. TableAccessPolicy.evaluate（出し分けと許す操作）
26. 読み取りの値の型（BoundValue・RowKey・RowValues・RowRecord・SearchCondition・入力の型）
27. 読み取りの値の型（DefinitionId・PageRequest・RowQueryFailure・SearchRule・ColumnKind・ValueType）
28. 書き込みの値の型（WriteValues・WriteRequest・TypedValue・BusinessDataChangedEvent・WriteOrigin・RowWriteFailure・ForeignKeyRef・WriteValidation・WriteOperation）
29. WriteRequestValidator（書けるカラム・必須・鍵・誤りのまとめ）
30. WriteRequestValidator（値の型・長さ・桁・範囲・パターン）
31. WriteRequestValidator（作成の必須の参照の空の誤りの保留: Hold）

## 重複候補の要約

- 表は 31 枚、列は 477 本（段3で 8 本を外し、1 本の中身を減らした。もとは 485 本）。変換メモの「重複候補」の記載は約 50 件で、そのうち同じ層で同じ組（または一方が他方を完全に覆う）として「消す候補」にしたものは 10 組。段3で 9 組を消し、1 組を残した。残りは「まとめる候補」（性質ベースのテストと具体例の重なり、監査・認可などの決まりで必要なテスト、別の部品を通した配線の確かめ）。
- 性質ベースのテスト（[Prop]）は決まりで必要なため、具体例との重なりはすべて「まとめる候補」とした（ContainsPattern・ReferencePolicy・ReferenceReadDeadline・ReferenceWritePolicy・SearchOperatorPolicy・TableAccessPolicy・WriteRequestValidator）。
- 段4の扱い: 「まとめる候補」約 30 件のうち、`ContainsPatternTest` の値だけが違う同じ形の4つのメソッドを1つの `@ParameterizedTest` にまとめた（列も流れるケースの数も変わらない）。ほかは残した（まとめない）。多くは性質ベースのテストと具体例の重なり（性質ベースのテストは決まりで必要）で、ほかは入口の違う配線の確かめ、1つのメソッドの中の表明のまとまり（`@ParameterizedTest` にするとケースの数が変わる）、決まり（監査）で要るテスト。理由は各表の変換メモに「段4の理由」として書いた。
- 「消す候補」の扱い（段3）:
  1. 消した: `WriteValueTypesTest#failuresAndForeignKeys` の `Valid[values=0, key=null]`（残す側は `ReferenceWriteTypesTest#validTextForm`）
  2. 消した: `ReferenceRowsRequestValidatorTest#acceptedPages` の `1000000` の行（残す側は `#lastPageOffset`）
  3. 消した: `SearchRequestValidatorTest#knownNamesAreEchoed` の検索の部分（残す側は `#notAllowedColumns`）
  4. 消した: `WriteRequestValidatorTest#unknownNameIsNotEchoed` の DSL にある書けないカラム（残す側は `#notAllowed`）
  5. 消した: `ReferenceWritePolicyTest#auditReasons` の VALIDATION_FAILED（残す側は `BusinessDataAuditReasonTest#notAuditedRejections`）
  6. 消した: `ReferenceReadFailureTest#allReasonsCovered` の写しの件数の部分（残す側は `#mapsTheReason`。メソッドは `#onlyThreeReasons` に名前を変えた）
  7. 消した: `ReferenceReadDeadlineTest#halfASecondLeft` の 0 秒（0.5 秒を残した）
  8. 消した: `WriteRequestValidatorTest#decimalDigitsAndRange` の `1234.5`（`1000.00` を残した）
  9. 消した: `ReferenceRowsRequestValidatorTest#acceptedPages` の `1` の行（残す側は `#validSearch`）
  10. 残した: `SearchRequestValidatorTest#pageAndSize` の `1, 20` の行（page の下の端を明示して受け付けるのがこの行だけのため）
- 層をまたぐ重なり: このファイルの対象はすべて単体テスト（[Unit]・[Prop]）で、結合テスト（[IT]）との重なりは対象の外。

---

### AuditDetailBuilder

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[主キーの値の組]** | | | | | |
| IN | IN-1.1 | └ 短い2カラム（引用符・バックスラッシュ・改行を含む値） | ◯ | | | | |
| IN | IN-1.2 | └ 1カラムで detail がちょうど上限（MAX_LENGTH）の長さ | | ◯ | | | |
| IN | IN-1.3 | └ 1カラムで detail が上限を1文字超える | | | ◯ | | |
| IN | IN-1.4 | └ 複合キーで、最後のカラムがサロゲートペアの文字だけで上限を大きく超える | | | | ◯ | |
| IN | IN-1.5 | └ 主キーが無い（空の組） | | | | | ◯ |
| OU | OU-1 | **[json]** | | | | | |
| OU | OU-1.1 | └ 値をエスケープした JSON と keyTruncated:false がそのまま書かれる | ◯ | | | | |
| OU | OU-1.2 | └ 長さが上限ちょうどで、値をそのまま含む | | ◯ | | | |
| OU | OU-1.3 | └ 長さが上限以下 | | | ◯ | ◯ | |
| OU | OU-1.4 | └ `,"keyTruncated":true}` で終わる | | | ◯ | | |
| OU | OU-1.5 | └ 前のカラムは切られずに残る（後ろのカラムから切る） | | | | ◯ | |
| OU | OU-1.6 | └ 切った値がサロゲートペアの途中で切れていない | | | | ◯ | |
| OU | OU-1.7 | └ null（detail なし） | | | | | ◯ |
| OU | OU-2 | **[keyTruncated]** | | | | | |
| OU | OU-2.1 | └ false | ◯ | ◯ | | | ◯ |
| OU | OU-2.2 | └ true | | | ◯ | ◯ | |
| OU | OU-3 | **[keyColumnCount]** | | | | | |
| OU | OU-3.1 | └ 主キーのカラムの数 | ◯ | | | ◯ | |
| OU | OU-3.2 | └ 0 | | | | | ◯ |
| OU | OU-4 | **[toString]** | | | | | |
| OU | OU-4.1 | └ 値を含まない（伏せる） | ◯ | | | | |

#### 2. 列とテストの対応表
- C01: `AuditDetailBuilderTest#shortKey` [Unit] — 短いキーを JSON にし、値をエスケープする
- C02: `AuditDetailBuilderTest#exactlyTheLimit` [Unit] — 上限ちょうどは切らない
- C03: `AuditDetailBuilderTest#overTheLimit` [Unit] — 上限を1文字超えると切って印を付ける
- C04: `AuditDetailBuilderTest#compositeKeyFromTheBack` [Unit] — 複合キーは後ろのカラムから切り、サロゲートペアを割らない
- C05: `AuditDetailBuilderTest#noKey` [Unit] — 主キーの無い表は detail なし

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C02 と C03 は境界の両側で、組として別。
- C03 と C04 はどちらも「切る」場合だが、C04 は複合キー・サロゲートペアの観点を足しており、重なりは OU-1.3・OU-2.2 だけ。

---

### BusinessDataAuditReason（と BusinessDataAuditResult.failureOf）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[写しの元]** | | | | | |
| IN | IN-1.1 | └ 監査に残す拒否（WriteRejection の9種）すべて | ◯ | | ◯ | | |
| IN | IN-1.2 | └ 監査に残さない拒否（上の9種の補集合）すべて | | ◯ | | | |
| IN | IN-1.3 | └ ROW_OPERATION_NOT_ALLOWED | | | ◯ | | |
| IN | IN-1.4 | └ BusinessDataAuditReason の値（failureOf の入力）が BUSINESS_TARGET_DB_TIMEOUT | | | | ◯ | |
| IN | IN-1.5 | └ BusinessDataAuditReason の値（failureOf の入力）がそれ以外 | | | | | ◯ |
| OU | OU-1 | **[BusinessDataAuditReason.of]** | | | | | |
| OU | OU-1.1 | └ 理由がある（present） | ◯ | | | | |
| OU | OU-1.2 | └ 理由が無い（empty） | | ◯ | | | |
| OU | OU-1.3 | └ ROW_OPERATION_NOT_ALLOWED は短い名前 BUSINESS_ROW_OP_NOT_ALLOWED になる | | | ◯ | | |
| OU | OU-1.4 | └ 9種の写しが重ならず、理由の値の数と一致する（一対一） | | | ◯ | | |
| OU | OU-2 | **[理由の値の名前]** | | | | | |
| OU | OU-2.1 | └ すべて 32 文字以内 | ◯ | | | | |
| OU | OU-3 | **[BusinessDataAuditResult.failureOf]** | | | | | |
| OU | OU-3.1 | └ UNKNOWN | | | | ◯ | |
| OU | OU-3.2 | └ FAILURE | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataAuditReasonTest#auditedRejectionsHaveShortReasons` [Unit] — 監査に残す拒否には理由があり、理由の名前は 32 文字以内
- C02: `BusinessDataAuditReasonTest#notAuditedRejections` [Unit] — 監査に残さない拒否には理由が無い
- C03: `BusinessDataAuditReasonTest#mappingIsExplicit` [Unit] — 写しが明示で一対一
- C04: `BusinessDataAuditReasonTest#unknownOnlyForTimeout`（BUSINESS_TARGET_DB_TIMEOUT の場合） [Unit]
- C05: `BusinessDataAuditReasonTest#unknownOnlyForTimeout`（それ以外のすべての理由の場合） [Unit] — 1メソッドのループを、期待の違う2つの入力の組に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 弱い重なりとして C01 と C03。C03 の `orElseThrow()` は、C01 の「理由がある」も同時に確かめている（OU-1.1 が C03 の前提として暗に通る）。C01 の残りの価値は OU-2.1（名前の長さ）だけで、まとめる候補。段4の理由: C01 は名前の長さ（OU-2.1）を見て、C03 に含まれない。別の確かめのため、共通の決まりのまとめ方に当たらない。
- 監査の理由の写しは監査の決まり（BR11.3）に当たるため、消す候補にはしない。

---

### 定義の検証の材料とサーバーの検証の境界の一致（ColumnValidation × WriteRequestValidator）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提]** | | | | | | | | | | |
| IN | IN-1.1 | └ 同じ DSL から作った TableAccessView（全カラム FULL）の ColumnValidation の値を境界に使い、UPDATE で1カラムだけ送る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[文字列の長さ]** | | | | | | | | | | |
| IN | IN-2.1 | └ maxLength ちょうど／maxLength+1 | ◯ | | | | | | | | | |
| IN | IN-2.2 | └ minLength ちょうど／minLength-1 | | ◯ | | | | | | | | |
| IN | IN-3 | **[数値]** | | | | | | | | | | |
| IN | IN-3.1 | └ max ちょうど／max に最小の刻みを足した値 | | | ◯ | | | | | | | |
| IN | IN-3.2 | └ min ちょうど／min から最小の刻みを引いた値 | | | | ◯ | | | | | | |
| IN | IN-3.3 | └ 小数の桁が scale ちょうど／scale+1 | | | | | ◯ | | | | | |
| IN | IN-3.4 | └ 項目の precision（値は送らない） | | | | | | ◯ | | | | |
| IN | IN-4 | **[選択肢]** | | | | | | | | | | |
| IN | IN-4.1 | └ choices の値それぞれ | | | | | | | ◯ | | | |
| IN | IN-4.2 | └ choices に無い値 | | | | | | | | ◯ | | |
| IN | IN-5 | **[必須]** | | | | | | | | | | |
| IN | IN-5.1 | └ 手で付けた必須のカラムに空文字 | | | | | | | | | ◯ | |
| IN | IN-5.2 | └ 必須でないカラムに null | | | | | | | | | | ◯ |
| OU | OU-1 | **[サーバーの検証]** | | | | | | | | | | |
| OU | OU-1.1 | └ 境界の内側は Valid、外側は Valid でない（同じ所で分かれる） | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | |
| OU | OU-1.2 | └ Valid | | | | | | | ◯ | | | ◯ |
| OU | OU-1.3 | └ Valid でない | | | | | | | | ◯ | ◯ | |
| OU | OU-2 | **[定義の項目]** | | | | | | | | | | |
| OU | OU-2.1 | └ precision が DSL の桁（6） | | | | | | ◯ | | | | |
| OU | OU-2.2 | └ required が true | | | | | | | | | ◯ | |
| OU | OU-2.3 | └ required が false | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `ColumnDefinitionWriteItemsConsistencyTest#lengths`（maxLength の両側） [Unit]
- C02: `ColumnDefinitionWriteItemsConsistencyTest#lengths`（minLength の両側） [Unit]
- C03: `ColumnDefinitionWriteItemsConsistencyTest#digitsAndRange`（max の両側） [Unit]
- C04: `ColumnDefinitionWriteItemsConsistencyTest#digitsAndRange`（min の両側） [Unit]
- C05: `ColumnDefinitionWriteItemsConsistencyTest#digitsAndRange`（scale の両側） [Unit]
- C06: `ColumnDefinitionWriteItemsConsistencyTest#digitsAndRange`（precision の項目） [Unit]
- C07: `ColumnDefinitionWriteItemsConsistencyTest#choicesAndRequired`（choices の値それぞれ） [Unit]
- C08: `ColumnDefinitionWriteItemsConsistencyTest#choicesAndRequired`（choices に無い値） [Unit]
- C09: `ColumnDefinitionWriteItemsConsistencyTest#choicesAndRequired`（必須のカラムに空） [Unit]
- C10: `ColumnDefinitionWriteItemsConsistencyTest#choicesAndRequired`（必須でないカラムに null） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: 表の中には無い。ただし、境界ごとの受け付け・拒否そのものは `WriteRequestValidatorTest`（下の「WriteRequestValidator」の表）でも確かめている。このテストの価値は「定義の API の項目の値」と「サーバーの判定」が同じ所で分かれること（BR14.2）にあり、`WriteRequestValidatorTest` 側の境界の列とはまとめる候補にとどめる。段4の理由: 観点（定義の API の項目の値とサーバーの判定が同じ所で分かれること）が違う別のクラスのテストで、どちらも他方に含まれない。
- 1メソッドに独立した境界が複数あるため、境界ごとに列を分けた。

---

### ColumnWriteRulesFactory（と ColumnValidation.from）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値の型]** | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 文字列 | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ DECIMAL | | | | | ◯ | | | | | | | | | | | |
| IN | IN-1.3 | └ INTEGER | | | | | | ◯ | | | | | | | ◯ | | | |
| IN | IN-1.4 | └ 時差つきの日時（小数秒の桁を持つ） | | | | | | | ◯ | | | | | | | | | |
| IN | IN-1.5 | └ 日付（種類が小数秒の桁を持つ） | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2 | **[長さの指定]** | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ DSL の MAX_LENGTH が DB の長さより小さい（MIN_LENGTH・数の MIN・パターンも付ける） | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 長さの無い DB の型で DSL の指定なし | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ DB の長さだけ（10,000 未満） | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.4 | └ DSL の MAX_LENGTH が 10,000 を超える | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.5 | └ 数の型に MAX_LENGTH を付ける | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3 | **[数の指定]** | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ precision・scale と MIN・MAX | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.2 | └ 整数に precision（scale 0）だけ | | | | | | ◯ | | | | | | | | | | |
| IN | IN-3.3 | └ 日時の型に DSL の MIN | | | | | | | ◯ | | | | | | | | | |
| IN | IN-4 | **[画面の部品と選択肢]** | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ LOOKUP | | | | | | | | | ◯ | | | | | | | |
| IN | IN-4.2 | └ SELECT と固定の選択肢 | | | | | | | | | | ◯ | | | | | ◯ | ◯ |
| IN | IN-4.3 | └ SELECT と参照の選択肢 | | | | | | | | | | | ◯ | | | | | |
| IN | IN-4.4 | └ TEXT と固定の選択肢 | | | | | | | | | | | | ◯ | | | | |
| IN | IN-4.5 | └ PASSWORD | | | | | | | | | | | | | ◯ | | | |
| IN | IN-5 | **[フラグ]** | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ REQUIRED（DB 由来）・UNIQUE・nullable false | | | | | | | | | | | | | ◯ | | | |
| IN | IN-5.2 | └ REQUIRED の指定なし | | | | | | | | | | | | | | ◯ | | |
| IN | IN-5.3 | └ REQUIRED（手で付けた）・パターン・nullable false | | | | | | | | | | | | | | | ◯ | ◯ |
| IN | IN-6 | **[ColumnValidation.from の書ける印]** | | | | | | | | | | | | | | | | |
| IN | IN-6.1 | └ 書ける（true） | | | | | | | | | | | | | | | ◯ | |
| IN | IN-6.2 | └ 書けない（false） | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[ColumnWriteRules の長さ・パターン]** | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ minLength が DSL の値 | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ maxLength が DSL・DB・10,000 の最小 | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | |
| OU | OU-1.3 | └ maxLength が null（数の型） | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.4 | └ pattern が DSL の値 | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.5 | └ toString にパターンを出さない | ◯ | | | | | | | | | | | | | | | |
| OU | OU-2 | **[ColumnWriteRules の数・日時]** | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ min が null（型に当てない） | ◯ | | | | | | ◯ | | | | | | | | | |
| OU | OU-2.2 | └ precision が null | ◯ | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.3 | └ precision・scale・min・max が DSL の値 | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.4 | └ fractionDigits が種類の桁 | | | | | | | ◯ | | | | | | | | | |
| OU | OU-2.5 | └ fractionDigits が null（日付） | | | | | | | | ◯ | | | | | | | | |
| OU | OU-3 | **[ColumnWriteRules の部品・選択肢]** | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ formPart が TEXT になる | | | | | | | | | ◯ | | | | | | | |
| OU | OU-3.2 | └ choices が固定の選択肢の値を順に持つ | | | | | | | | | | ◯ | | | | | | |
| OU | OU-3.3 | └ choices が空 | | | | | | | | | | | ◯ | ◯ | | | | |
| OU | OU-4 | **[ColumnWriteRules のフラグ]** | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ required・requiredOrigin（DB）・unique・nullable false・masked を写す | | | | | | | | | | | | | ◯ | | | |
| OU | OU-4.2 | └ requiredOrigin が null | | | | | | | | | | | | | | ◯ | | |
| OU | OU-5 | **[ColumnValidation]** | | | | | | | | | | | | | | | | |
| OU | OU-5.1 | └ required・パターンの有無・choices・maxLength を規則から写す | | | | | | | | | | | | | | | ◯ | |
| OU | OU-5.2 | └ formPart と nullable は写し、required・choices・パターン・maxLength は外す | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `ColumnWriteRulesFactoryTest#stringItems` [Unit] — 文字列には長さとパターンを当て、数の項目は当てない
- C02: `ColumnWriteRulesFactoryTest#maxLengthIsTheSmallest`（長さの指定なしの場合） [Unit]
- C03: `ColumnWriteRulesFactoryTest#maxLengthIsTheSmallest`（DB の長さだけの場合） [Unit]
- C04: `ColumnWriteRulesFactoryTest#maxLengthIsTheSmallest`（DSL の上限が 10,000 を超える場合） [Unit]
- C05: `ColumnWriteRulesFactoryTest#numericItems`（DECIMAL の場合） [Unit]
- C06: `ColumnWriteRulesFactoryTest#numericItems`（INTEGER の場合） [Unit]
- C07: `ColumnWriteRulesFactoryTest#temporalItems`（時差つきの日時の場合） [Unit]
- C08: `ColumnWriteRulesFactoryTest#temporalItems`（日付の場合） [Unit]
- C09: `ColumnWriteRulesFactoryTest#formPartsAndChoices`（LOOKUP の場合） [Unit]
- C10: `ColumnWriteRulesFactoryTest#formPartsAndChoices`（SELECT と固定の選択肢の場合） [Unit]
- C11: `ColumnWriteRulesFactoryTest#formPartsAndChoices`（SELECT と参照の場合） [Unit]
- C12: `ColumnWriteRulesFactoryTest#formPartsAndChoices`（TEXT と固定の選択肢の場合） [Unit]
- C13: `ColumnWriteRulesFactoryTest#flagsForEveryType`（フラグを付けた場合） [Unit]
- C14: `ColumnWriteRulesFactoryTest#flagsForEveryType`（REQUIRED なしの場合） [Unit]
- C15: `ColumnWriteRulesFactoryTest#validationCopy`（書けるカラム） [Unit]
- C16: `ColumnWriteRulesFactoryTest#validationCopy`（書けないカラム） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C11 と C12 は OU-3.3 が同じだが、IN（参照の選択肢と TEXT の部品）が違う。
- C15・C16 は同じ規則から2つの ColumnValidation を作るため、入力の組ごとに列を分けた。
- `ColumnValidation.from` の書けるカラムの写しは、上の「定義の検証の材料とサーバーの検証の境界の一致」の表の前提（IN-1.1）でも通っているが、そちらは値を確かめず境界として使うだけで、重複ではない。

---

### ContainsPattern

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検索の値]** | | | | | | | |
| IN | IN-1.1 | └ `%` を含む | ◯ | | | | | | |
| IN | IN-1.2 | └ `_` を含む | | ◯ | | | | | |
| IN | IN-1.3 | └ エスケープの文字 `!` とワイルドカードが続く | | | ◯ | | | | |
| IN | IN-1.4 | └ バックスラッシュ・引用符・セミコロン・`--` | | | | ◯ | | | |
| IN | IN-1.5 | └ 空文字 | | | | | ◯ | | |
| IN | IN-1.6 | └ null | | | | | | ◯ | |
| IN | IN-1.7 | └ ランダム（`%`・`_`・`!`・バックスラッシュ・引用符・`;`・改行・英字・かなから最大 50 文字） | | | | | | | ◯ |
| OU | OU-1 | **[パターン]** | | | | | | | |
| OU | OU-1.1 | └ `%` を `!%` にして前後を `%` で囲む（期待の文字列と一致） | ◯ | | | | | | |
| OU | OU-1.2 | └ `_` を `!_` にする（期待の文字列と一致） | | ◯ | | | | | |
| OU | OU-1.3 | └ `!` を先に `!!` にする（期待の文字列と一致） | | | ◯ | | | | |
| OU | OU-1.4 | └ それ以外の文字はそのまま（期待の文字列と一致） | | | | ◯ | | | |
| OU | OU-1.5 | └ `%%`（すべてに一致） | | | | | ◯ | | |
| OU | OU-1.6 | └ 前後が `%`、前置の無い `%`・`_` が無く、`!` の後は `!`・`%`・`_` だけ、外すと元の値に戻る | | | | | | | ◯ |
| OU | OU-2 | **[例外]** | | | | | | | |
| OU | OU-2.1 | └ NullPointerException | | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `ContainsPatternTest#escapes`（percent signs の行） [Unit]
- C02: `ContainsPatternTest#escapes`（underscores の行） [Unit]
- C03: `ContainsPatternTest#escapes`（the escape character の行） [Unit]
- C04: `ContainsPatternTest#escapes`（backslashes, quotes and semicolons の行） [Unit]
- C05: `ContainsPatternTest#emptyAndNull`（空文字の場合） [Unit]
- C06: `ContainsPatternTest#emptyAndNull`（null の場合） [Unit]
- C07: `ContainsPatternPropertyTest#noBareWildcards` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07（性質ベース）は、C01〜C04 の入力の文字をすべて含む文字の集合から作るため、C01〜C04 の「エスケープされる・そのまま残る」を性質として覆う。ただし C01〜C04 は出力の文字列を言い切っており、具体例として読みやすい。性質ベースのテストは決まりで必要なため、消す候補ではなく「まとめる候補」（C01〜C03 を1つの `@ParameterizedTest` にまとめる程度）とする。
- まとめた: C01〜C04（値だけが違う同じ形の4つのメソッド `#percent`・`#underscore`・`#escapeCharacter`・`#otherCharacters`）を、段4で1つの `@ParameterizedTest`（`ContainsPatternTest#escapes`。`@MethodSource` の4行で、行ごとにもとの説明の名前を付けた）にまとめた。流れるケースの数は4のまま。C05・C06（空の文字と null）は表明の形が違うため `#emptyAndNull` に残した。C07（性質）は決まりで必要なため残した。

---

### DeadlinePatternMatcher

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[時計]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ 進まない時計 | ◯ | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | | |
| IN | IN-1.2 | └ 決めた順の値を返す時計（見張りの1回目は締め切りの前、2回目は締め切りちょうど） | | | | | ◯ | | | | | | | |
| IN | IN-1.3 | └ 決めた順の値を返す時計（1つ目の値で合計の大半を使う） | | | | | | ◯ | | | | | | |
| IN | IN-1.4 | └ 読むたびに進む時計 | | | | | | | ◯ | ◯ | | | ◯ | |
| IN | IN-1.5 | └ 実時刻の時計 | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[式と値]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ 軽い式に全体が一致する値 | ◯ | | | | | | | | | | | |
| IN | IN-2.2 | └ 軽い式に部分だけ一致する値 | | ◯ | | | | | | | | | | |
| IN | IN-2.3 | └ `(a+)+$` と重い入力（JDK 25 では重くない） | | | ◯ | | | | | | | | | |
| IN | IN-2.4 | └ 組み立てられない式 | | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ 重い式 `((a+)+)+c` と重い入力 | | | | | ◯ | | ◯ | | | | | |
| IN | IN-2.6 | └ 重い式 `(.*a){12}` と重い入力 | | | | | | ◯ | | ◯ | | | | |
| IN | IN-2.7 | └ 1回の要求で複数の値を順に照合する | | | | | | ◯ | | | | | ◯ | |
| IN | IN-2.8 | └ ランダムな値の並び（1〜8件）と6種の式から1つ | | | | | | | | | | | ◯ | |
| IN | IN-2.9 | └ 書き込みの検証で、重い式のカラム 100 個に長い値 | | | | | | | | | | | | ◯ |
| IN | IN-3 | **[式のキャッシュ]** | | | | | | | | | | | | |
| IN | IN-3.1 | └ 同じ DSL・同じ式を2回、別の DSL の同じ式を1回 | | | | | | | | | ◯ | | | |
| IN | IN-3.2 | └ 上限より多い種類の式 | | | | | | | | | | ◯ | | |
| OU | OU-1 | **[照合の結果]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ MATCH | ◯ | | | | | ◯ | | | | | | |
| OU | OU-1.2 | └ MISMATCH | | ◯ | ◯ | ◯ | | | | | | | | |
| OU | OU-1.3 | └ TIMEOUT | | | | | ◯ | ◯ | ◯ | ◯ | | | | |
| OU | OU-2 | **[締め切り]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ 値ごとの締め切りちょうどで止める（1 ms 前では止めない。時計を読んだ回数で確かめる） | | | | | ◯ | | | | | | | |
| OU | OU-2.2 | └ 合計の残りが使った分だけ減る | | | | | ◯ | ◯ | | | | | | |
| OU | OU-2.3 | └ 後の値の締め切りが合計の残りで短くなる | | | | | | ◯ | | | | | | |
| OU | OU-2.4 | └ 合計を使い切った後は照合せず TIMEOUT（時計を読まない／時間を使わない） | | | | | | ◯ | | | | | ◯ | |
| OU | OU-2.5 | └ 値ごと・全体の締め切りを、見張り1回分より長く超えない | | | | | | | | | | | ◯ | |
| OU | OU-3 | **[キャッシュ]** | | | | | | | | | | | | |
| OU | OU-3.1 | └ DSL と式の組ごとに1つ持つ（件数 2） | | | | | | | | | ◯ | | | |
| OU | OU-3.2 | └ 件数が上限で止まる | | | | | | | | | | ◯ | | |
| OU | OU-4 | **[書き込みの検証を通した結果]** | | | | | | | | | | | | |
| OU | OU-4.1 | └ Invalid で、誤りはすべて PATTERN_TIMEOUT | | | | | | | | | | | | ◯ |
| OU | OU-4.2 | └ 実時間が 400 ms 以内 | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `DeadlinePatternMatcherTest#wholeValue`（全体が一致） [Unit]
- C02: `DeadlinePatternMatcherTest#wholeValue`（部分一致） [Unit]
- C03: `DeadlinePatternMatcherTest#wholeValue`（`(a+)+$`） [Unit]
- C04: `DeadlinePatternMatcherTest#wholeValue`（組み立てられない式） [Unit]
- C05: `DeadlinePatternMatcherTest#perValueDeadlineBoundary` [Unit]
- C06: `DeadlinePatternMatcherTest#totalBudget` [Unit] — 3つの値を順に照合する一連の流れのため1列にした
- C07: `DeadlinePatternMatcherTest#heavyPatternsStop`（`((a+)+)+c`） [Unit]
- C08: `DeadlinePatternMatcherTest#heavyPatternsStop`（`(.*a){12}`） [Unit]
- C09: `DeadlinePatternMatcherTest#cache`（組ごとに持つ） [Unit]
- C10: `DeadlinePatternMatcherTest#cache`（上限） [Unit] — 同じ部品を使い続けるが、確かめる点が独立しているため分けた
- C11: `DeadlinePatternMatcherPropertyTest#totalDeadlineIsKept` [Prop]
- C12: `DeadlinePatternTimingTest#hundredHeavyColumns` [Unit] — 実時間の測り

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06 の3つ目の値（使い切った後は照合しない）と C11 の「使い切った後は TIMEOUT で時間を使わない」が同じ OU-2.4 を確かめる。C06 は決めた時計の境界の例、C11 は性質で、性質ベースのテストは決まりで必要なため「まとめる候補」にとどめる。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C07・C08 と C05・C06 は、重い式が TIMEOUT になる点（OU-1.3）が重なる。C05・C06 は境界の時刻を言い切り、C07・C08 は進む時計で止まることを確かめる。C07 と C05、C08 と C06 は同じ式で、C07・C08 は「まとめる候補」。段4の理由: C05・C06 は境界の時刻を言い切り、C07・C08 は進む時計で止まることを確かめる。入力（時計）が違い、どちらも他方に含まれないため、データだけが違う同じ形のテストではない。
- C12 は実時間を測るテストで、締め切りの判定そのものは C05〜C11 が受け持つ。CI の揺れで落ちうる点は [要確認: 実時間の線 400 ms の安定性はテストのコードからは言い切れない]。

---

### SqlIdentifiers.quoteKnown（識別子の照合と引用）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[名前]** | | |
| IN | IN-1.1 | └ ランダム（英字・引用符3種・`;`・`-`・改行・空白・かなの 1〜30 文字）で、一覧に無い | ◯ | |
| IN | IN-1.2 | └ 同じ文字の集合のランダムな名前で、一覧にある | | ◯ |
| IN | IN-2 | **[DB の種類]** | | |
| IN | IN-2.1 | └ DatabaseProduct のどれか（ランダム） | ◯ | ◯ |
| OU | OU-1 | **[結果]** | | |
| OU | OU-1.1 | └ IllegalArgumentException | ◯ | |
| OU | OU-1.2 | └ 前後が DB の引用符で、中の引用符は二重にし、1つの識別子として読むと元の名前 | | ◯ |

#### 2. 列とテストの対応表
- C01: `IdentifierMatchingPropertyTest#unknownNamesAreRefused` [Prop]
- C02: `IdentifierMatchingPropertyTest#quotedAsOneIdentifier` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 表の中には無い。SQL の組み立て（`RowDialect`・`RowWriteSqlBuilder`）の具体例のテストは `docs/pcl/backend/businessdata-repository.md` にある。

---

### ReferencePolicy（参照の可否 accessOf）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[参照の種類]** | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ REFERENCE | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | |
| IN | IN-1.2 | └ LOOKUP（検索の条件と一覧の列を持つ） | | | | | | | | | | | ◯ | ◯ | ◯ | |
| IN | IN-1.3 | └ REFERENCE か LOOKUP（ランダム） | | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[参照先の判定の材料]** | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ テーブル・全カラムが読める | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | |
| IN | IN-2.2 | └ 判定の材料が無い | | ◯ | | | | | | | | | | | | |
| IN | IN-2.3 | └ テーブルが NONE | | | ◯ | | | | | | | | | | | |
| IN | IN-2.4 | └ 値のカラムが NONE | | | | ◯ | | | | | | | | | | |
| IN | IN-2.5 | └ ラベルのカラムが NONE | | | | | ◯ | | | | | | | | | |
| IN | IN-2.6 | └ 一覧の列の1つが NONE（使える検索の条件は残る） | | | | | | | | | | | | ◯ | | |
| IN | IN-2.7 | └ ランダムな権限と、それ以上の権限（テーブルは FULL）の2回 | | | | | | | | | | | | | | ◯ |
| IN | IN-3 | **[カラムの指定]** | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 値・ラベルとも普通のカラム | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ | | |
| IN | IN-3.2 | └ 値のカラムが DSL に無い | | | | | | ◯ | | | | | | | | |
| IN | IN-3.3 | └ 値のカラムが password | | | | | | | ◯ | | | | | | | |
| IN | IN-3.4 | └ 値のカラムがバイナリ | | | | | | | | ◯ | | | | | | |
| IN | IN-3.5 | └ ラベルのカラムが password | | | | | | | | | ◯ | | | | | |
| IN | IN-3.6 | └ ラベルのカラムがバイナリ | | | | | | | | | | ◯ | | | | |
| IN | IN-3.7 | └ 検索の条件が使えないもの（小数に CONTAINS・RANGE・password）だけ | | | | | | | | | | | | | ◯ | |
| IN | IN-3.8 | └ ランダムな値・ラベル・検索の条件・一覧の列 | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[ReferenceStatus]** | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ AVAILABLE | ◯ | | | | | | | | ◯ | ◯ | ◯ | | | |
| OU | OU-1.2 | └ NO_PERMISSION | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | ◯ | ◯ | |
| OU | OU-1.3 | └ 権限を足しても AVAILABLE が NO_PERMISSION にならない（単調） | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `ReferencePolicyTest#availableReference` [Unit]
- C02〜C06: `ReferencePolicyTest#eachMissingConditionDenies`（材料が無い／テーブル NONE／値 NONE／ラベル NONE／値が DSL に無い の各場合） [Unit]
- C07: `ReferencePolicyTest#passwordOrBinaryValueColumnDenies`（"secret"） [Unit]
- C08: `ReferencePolicyTest#passwordOrBinaryValueColumnDenies`（"blob"） [Unit]
- C09: `ReferencePolicyTest#passwordOrBinaryLabelColumn`（"secret" の可否の部分） [Unit]
- C10: `ReferencePolicyTest#passwordOrBinaryLabelColumn`（"blob" の可否の部分） [Unit]
- C11: `ReferencePolicyTest#lookupDenials`（標準の LOOKUP が AVAILABLE） [Unit]
- C12: `ReferencePolicyTest#lookupDenials`（一覧の列が NONE） [Unit]
- C13: `ReferencePolicyTest#lookupDenials`（使える検索の条件が残らない） [Unit]
- C14: `ReferencePolicyPropertyTest#morePermissionKeepsAvailable` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C02〜C06 は条件を1つずつ欠く独立の場合で、組はすべて別。
- C09・C10 の読み取りの仕様の部分は「ReferencePolicy（読み取りの仕様）」の表の C06・C07 に書いた。
- C14 は具体例の列（C01・C11）の性質としての一般化で、組は別（単調性）。

---

### ReferencePolicy（ピッカーとラベル: usableSearchFields・labelColumn・labelValueTypeOf・pickerOf）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ usableSearchFields | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ ReferenceTarget.labelColumn（と lookupList） | | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ labelValueTypeOf | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | |
| IN | IN-1.4 | └ pickerOf | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | |
| IN | IN-1.5 | └ PickerInfo のコンストラクター | | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[参照の定義]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ LOOKUP で、検索の条件に演算子・型の混ざったもの（NONE・password・バイナリの列、RANGE・CHOICE・IN、小数に CONTAINS を含む） | ◯ | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ REFERENCE | | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | | ◯ | | | | |
| IN | IN-2.3 | └ LOOKUP で labelColumn なし、一覧の列の order が違う（標準） | | | | ◯ | | | | | | | | | ◯ | | | | | | ◯ | ◯ | | |
| IN | IN-2.4 | └ LOOKUP で labelColumn なし、一覧の列の order が同じ | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-2.5 | └ LOOKUP で labelColumn あり | | | | | | ◯ | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.6 | └ LOOKUP でランダムな検索の条件と一覧の列 | | | ◯ | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-2.7 | └ 参照の定義が null | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3 | **[ラベルのカラムの型]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 時差つきの日時 | | | | | | | | ◯ | | | | | | ◯ | | | | | | | | |
| IN | IN-3.2 | └ 文字列 | | | | | | | | | ◯ | | | | ◯ | | | | | | | | | |
| IN | IN-3.3 | └ 小数 | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.4 | └ 整数 | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.5 | └ バイナリ | | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-4 | **[参照先の判定の材料]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ すべて読める | | ◯ | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | | ◯ | | | |
| IN | IN-4.2 | └ 1つの列が NONE | ◯ | | | | | | | | | | | | | | ◯ | | | | | ◯ | | |
| IN | IN-4.3 | └ ラベルのカラムが DSL に無い | | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-4.4 | └ 判定の材料が null | | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-4.5 | └ ランダムな列の権限 | | | ◯ | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-5 | **[PickerInfo の材料]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ 検索の条件と一覧の列が空 | | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[検索の条件]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 文字列の EQUALS・CONTAINS と数の EQUALS だけを DSL の順に残す（NONE・password・バイナリを外す） | ◯ | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 空 | | ◯ | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ NONE の列が無く、演算子は EQUALS・CONTAINS だけで、バイナリが無い | | | ◯ | | | | | | | | | | | | | | | | | | | |
| OU | OU-2 | **[ラベルのカラム]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 一覧の列の order の最初 | | | | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ lookupList が order の順 | | | | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ order が同じなら DSL の並びの最初 | | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.4 | └ 指定した labelColumn | | | | | | ◯ | ◯ | | | | | | | | | | | | | | | |
| OU | OU-3 | **[ラベルの値の型]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ ラベルのカラムの型 | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| OU | OU-3.2 | └ null | | | | | | | | | | | | | | | ◯ | ◯ | | | | | | |
| OU | OU-3.3 | └ NullPointerException | | | | | | | | | | | | | | | | | ◯ | ◯ | | | | |
| OU | OU-4 | **[PickerInfo]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 一覧の列を order の順に型つきで、検索の条件を順に持つ | | | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-4.2 | └ NONE の列を一覧の列と検索の条件から外す | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | |
| OU | OU-4.3 | └ IllegalArgumentException | | | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `ReferencePolicyTest#usableSearchFields`（LOOKUP の場合） [Unit]
- C02: `ReferencePolicyTest#usableSearchFields`（REFERENCE の場合） [Unit]
- C03: `ReferencePolicyPropertyTest#noneColumnsNeverAppear`（検索の条件の部分） [Prop]
- C04: `ReferencePolicyTest#lookupLabelColumn`（標準の LOOKUP） [Unit]
- C05: `ReferencePolicyTest#lookupLabelColumn`（order が同じ） [Unit]
- C06: `ReferencePolicyTest#lookupLabelColumn`（labelColumn あり） [Unit]
- C07: `ReferencePolicyTest#lookupLabelColumn`（REFERENCE） [Unit]
- C08〜C12: `ReferencePolicyTest#labelValueTypeOfReference`（`occurred`・`name`・`amount`・`id`・`blob` の各行） [Unit]
- C13: `ReferencePolicyTest#labelValueTypeOfLookup`（標準の LOOKUP） [Unit]
- C14: `ReferencePolicyTest#labelValueTypeOfLookup`（labelColumn あり） [Unit]
- C15: `ReferencePolicyTest#labelValueTypeOfMissingColumn`（ラベルのカラムが NONE） [Unit]
- C16: `ReferencePolicyTest#labelValueTypeOfMissingColumn`（ラベルのカラムが DSL に無い） [Unit]
- C17: `ReferencePolicyTest#labelValueTypeOfMissingColumn`（参照の定義が null） [Unit]
- C18: `ReferencePolicyTest#labelValueTypeOfMissingColumn`（判定の材料が null） [Unit]
- C19: `ReferencePolicyTest#pickerOf`（すべて読める） [Unit]
- C20: `ReferencePolicyTest#pickerOf`（code が NONE） [Unit]
- C21: `ReferencePolicyPropertyTest#noneColumnsNeverAppear`（一覧の列の部分、AVAILABLE のとき） [Prop]
- C22: `ReferencePolicyTest#pickerInfoNeedsBoth` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と C03（usableSearchFields で NONE の列・使えない演算子・バイナリを外す）。C01 は具体例で DSL の順と残る型まで言い切り、C03 は性質。性質ベースのテストのため「まとめる候補」。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C20 と C21（pickerOf で NONE の列を外す）。同じく「まとめる候補」。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C04 と C13 は同じ標準の LOOKUP で、C13 は C04 のラベルのカラム（name）の型を読むだけ。C09（REFERENCE で name）とも OU-3.1 が同じ。C13 は labelColumn の決め方と型の読み取りをつなぐ確かめで、まとめる候補。段4の理由: C13 は labelColumn の決め方と型の読み取りをつなぐ確かめで、C04・C09 に含まれない。1つにすると流れるケースの数が減る。
- 重複候補: C06 と C14 は labelColumn を明示した LOOKUP で、確かめる関数が違う（labelColumn と labelValueTypeOf）。重複ではない。

---

### ReferencePolicy（読み取りの仕様: fixedOrder・optionsSpec・pickerSpec・labelSpec・checkSpec）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ fixedOrder | ◯ | ◯ | ◯ | | | | | | | | | |
| IN | IN-1.2 | └ optionsSpec | | | | ◯ | ◯ | ◯ | ◯ | | | | | |
| IN | IN-1.3 | └ pickerSpec（offset を渡す） | | | | | | | | ◯ | ◯ | | | |
| IN | IN-1.4 | └ labelSpec | | | | | | | | | | ◯ | ◯ | |
| IN | IN-1.5 | └ checkSpec | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[カラムの組]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ ラベル・値・主キーがすべて別 | ◯ | | | ◯ | | | | | | ◯ | | ◯ |
| IN | IN-2.2 | └ ラベル・値・主キーが同じカラム | | ◯ | | | | | | | | | | |
| IN | IN-2.3 | └ 主キーの無い参照先 | | | ◯ | | | | | | | | | |
| IN | IN-2.4 | └ 値とラベルが同じカラム（主キーではない） | | | | | ◯ | | | | | | | |
| IN | IN-2.5 | └ ラベルが password | | | | | | ◯ | | | | | ◯ | |
| IN | IN-2.6 | └ ラベルがバイナリ（値は主キー） | | | | | | | ◯ | | | | | |
| IN | IN-2.7 | └ LOOKUP で一覧の列に password・バイナリ・ラベルと同じ列を含む | | | | | | | | ◯ | ◯ | | | |
| IN | IN-3 | **[参照先の判定の材料]** | | | | | | | | | | | | |
| IN | IN-3.1 | └ すべて読める | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 一覧の列の1つが NONE | | | | | | | | | ◯ | | | |
| OU | OU-1 | **[並べ替え]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ ラベル・値・主キーの順に、重ねずに昇順 | ◯ | ◯ | | | | | | | | ◯ | | ◯ |
| OU | OU-1.2 | └ 主キーが無ければラベル・値だけ | | | ◯ | | | | | | | | | |
| OU | OU-1.3 | └ 主キー（値）だけ（ラベルを並べ替えに使わない） | | | | | | ◯ | ◯ | | | | | |
| OU | OU-1.4 | └ ラベル・主キーの順 | | | | | | | | ◯ | | | | |
| OU | OU-2 | **[読む列]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ 値のカラム | | | | ◯ | | | | ◯ | | | | |
| OU | OU-2.2 | └ 表示の列がラベルだけ | | | | ◯ | ◯ | | | | | ◯ | | |
| OU | OU-2.3 | └ 表示の列が空 | | | | | | ◯ | ◯ | | | | ◯ | ◯ |
| OU | OU-2.4 | └ ラベルを先に一覧の列を順に、password・バイナリを外し重ねない | | | | | | | | ◯ | | | | |
| OU | OU-2.5 | └ NONE の列を選ばない | | | | | | | | | ◯ | | | |
| OU | OU-3 | **[行の数・条件]** | | | | | | | | | | | | |
| OU | OU-3.1 | └ 最大 201 行・offset 0・NULL の値を外す・件数を数えない・値の長さ 10,000 | | | | ◯ | | | | | | | | |
| OU | OU-3.2 | └ 最大 21 行・渡した offset・NULL の値を外す・件数を数えない | | | | | | | | ◯ | | | | |
| OU | OU-3.3 | └ 最大 1 行 | | | | | | | | | | ◯ | | |
| OU | OU-3.4 | └ 最大 201 行・NULL の値を外す・比べる行の数の定数が 200 | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `ReferencePolicyTest#fixedOrder`（別々のカラム） [Unit]
- C02: `ReferencePolicyTest#fixedOrder`（同じカラム） [Unit]
- C03: `ReferencePolicyTest#fixedOrder`（主キーなし） [Unit]
- C04: `ReferencePolicyTest#optionsSpec`（標準） [Unit]
- C05: `ReferencePolicyTest#optionsSpec`（値とラベルが同じ） [Unit]
- C06: `ReferencePolicyTest#passwordOrBinaryLabelColumn`（"secret" の仕様の部分） [Unit]
- C07: `ReferencePolicyTest#passwordOrBinaryLabelColumn`（"blob" の仕様の部分） [Unit]
- C08: `ReferencePolicyTest#pickerSpec`（すべて読める） [Unit]
- C09: `ReferencePolicyTest#pickerSpec`（code が NONE） [Unit]
- C10: `ReferencePolicyTest#labelAndCheckSpecs`（labelSpec） [Unit]
- C11: `ReferencePolicyTest#labelAndCheckSpecs`（password のラベルの labelSpec） [Unit]
- C12: `ReferencePolicyTest#labelAndCheckSpecs`（checkSpec） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と C10・C12 の並べ替え（OU-1.1）は同じ組（ラベル・値・主キーが別のカラム）。labelSpec・checkSpec は fixedOrder を使うため、C10・C12 の並べ替えの確かめは C01 と重なる。同じ層（Unit）で、C10・C12 の並べ替えの assert は「まとめる候補」（消しても仕様ごとの行の数・列の確かめは残る）。段4の理由: 表明を外して絞る形で、確かめる中身が減るため、共通の決まりのまとめ方に当たらない。
- 重複候補: C06 と C11 はどちらも password のラベルを読まない（OU-2.3）が、関数が違う（optionsSpec と labelSpec）。重複ではない。

---

### ReferencePolicy（値の比べ方: distinctByValue・sameReferenceValue）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[distinctByValue の行]** | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 文字列の値で、大文字小文字の違い・末尾の空白・同じ値・null の値（2件）を含む | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ ランダムな小数の並び（同じ数で scale の違うものを含む、最大 60 件） | | ◯ | | | | | | | | | | | | | |
| IN | IN-2 | **[sameReferenceValue の2つの値]** | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 同じ文字列 | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.2 | └ 大文字小文字だけが違う文字列 | | | | ◯ | | | | | | | | | | ◯ | |
| IN | IN-2.3 | └ 末尾の空白だけが違う文字列 | | | | | ◯ | | | | | | | | | ◯ | |
| IN | IN-2.4 | └ 末尾の 0 だけが違う小数 | | | | | | ◯ | | | | | | | | | ◯ |
| IN | IN-2.5 | └ 違う小数 | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.6 | └ long を超える BIG_INTEGER で scale だけが違う | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.7 | └ 型が違う（INTEGER と DECIMAL） | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.8 | └ 同じ時点で時差の違う日時 | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.9 | └ 片方が読めない値（null） | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.10 | └ 両方が NULL の値 | | | | | | | | | | | | ◯ | | | |
| IN | IN-2.11 | └ ランダムな2つの文字列 | | | | | | | | | | | | | ◯ | | |
| OU | OU-1 | **[distinctByValue]** | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 厳密に同じ値の最初の行だけを順に残し、null の値はすべて残す | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 最初に現れた順に残し、残りに同じ値が無い | | ◯ | | | | | | | | | | | | | |
| OU | OU-2 | **[sameReferenceValue]** | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ true | | | ◯ | | | ◯ | | ◯ | | ◯ | | | | | ◯ |
| OU | OU-2.2 | └ false | | | | ◯ | ◯ | | ◯ | | ◯ | | ◯ | ◯ | | ◯ | |
| OU | OU-2.3 | └ 反射的・対称的で、文字列の equals と一致する | | | | | | | | | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01: `ReferencePolicyTest#distinctByValue` [Unit]
- C02: `ReferencePolicyPropertyTest#distinctKeepsFirstAppearances` [Prop]
- C03〜C12: `ReferencePolicyTest#sameReferenceValue`（assert ごとの入力の組。IN-2.1〜IN-2.10 の順） [Unit]
- C13: `ReferencePolicyPropertyTest#reflexiveAndSymmetric` [Prop]
- C14: `ReferencePolicyPropertyTest#caseAndTrailingSpacesDoNotMatch` [Prop]
- C15: `ReferencePolicyPropertyTest#trailingZerosMatch` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04・C05 と C14（大文字小文字・末尾の空白は一致しない）、C06 と C15（末尾の 0 は一致する）、C03 と C13（同じ文字列は一致する）。いずれも同じ層（Unit と Prop）で、具体例と性質の組。性質ベースのテストは決まりで必要なため、Unit 側を「まとめる候補」（1つの `@ParameterizedTest` にする程度）とする。段4の理由: 具体例の C03〜C12 は1つのメソッド（`ReferencePolicyTest#sameReferenceValue`）の中の表明で、`@ParameterizedTest` にすると流れるケースの数が変わる（1 から 10）。性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 重複候補: C01 と C02 は distinctByValue の同じ性質（最初を残す）を、文字列と小数で確かめる。C01 は null の値の扱い（OU-1.1）が C02 に無いため残す価値がある。

---

### ReferenceReadDeadline

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[締め切りの始め]** | | | | | | | | | | | |
| IN | IN-1.1 | └ 全体の上限 10 秒で始める（絞らない） | ◯ | | | | | | | | | | |
| IN | IN-2 | **[絞るときの残り時間（全体 10 秒、session の上限 5 秒）]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 0.5 秒 | | ◯ | | | | | | | | | |
| IN | IN-2.2 | └ 0.999 秒 | | | ◯ | | | | | | | | |
| IN | IN-2.4 | └ 締め切りを過ぎた（負） | | | | ◯ | | | | | | | |
| IN | IN-2.5 | └ ちょうど 1 秒 | | | | | ◯ | | | | | | |
| IN | IN-2.6 | └ 2.3 秒 | | | | | | ◯ | | | ◯ | | |
| IN | IN-2.7 | └ 10 秒（session の上限を超える） | | | | | | | ◯ | | | | |
| IN | IN-2.8 | └ 4.001 秒 | | | | | | | | ◯ | | | |
| IN | IN-2.9 | └ 同じ締め切りで時計を進めながら3回絞る | | | | | | | | | | ◯ | |
| IN | IN-2.10 | └ ランダム（全体 1〜60 秒・経過 0〜70 秒・session の上限 1〜30 秒、MySQL） | | | | | | | | | | | ◯ |
| OU | OU-1 | **[締め切り]** | | | | | | | | | | | |
| OU | OU-1.1 | └ 始め＋全体の上限、MIN_REMAINING が 1 秒 | ◯ | | | | | | | | | | |
| OU | OU-2 | **[絞った session]** | | | | | | | | | | | |
| OU | OU-2.1 | └ 空（実行しない） | | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ |
| OU | OU-2.2 | └ 上限が残りの秒の切り上げ | | | | | ◯ | ◯ | | | | ◯ | ◯ |
| OU | OU-2.3 | └ 上限が session の上限を超えない | | | | | | | ◯ | ◯ | | ◯ | ◯ |
| OU | OU-2.4 | └ DB の種類・接続・壊れた印を共有し、印が元の session に見える | | | | | | | | | ◯ | | |
| OU | OU-2.5 | └ 壊れた印を共有する（同じもの） | | | | | | | | | ◯ | | ◯ |

#### 2. 列とテストの対応表
- C01: `ReferenceReadDeadlineTest#startAddsTheTotal` [Unit]
- C02・C03・C05: `ReferenceReadDeadlineTest#halfASecondLeft`（500・999・-2,000 ms の各場合） [Unit]
- C06: `ReferenceReadDeadlineTest#oneSecondLeft` [Unit]
- C07: `ReferenceReadDeadlineTest#twoPointThreeSecondsLeft`（2.3 秒） [Unit]
- C08: `ReferenceReadDeadlineTest#twoPointThreeSecondsLeft`（10 秒） [Unit]
- C09: `ReferenceReadDeadlineTest#twoPointThreeSecondsLeft`（4.001 秒） [Unit]
- C10: `ReferenceReadDeadlineTest#sharesConnectionAndBrokenMark` [Unit]
- C11: `ReferenceReadDeadlineTest#laterStatementsGetLess` [Unit] — 時計を進めながら3回絞る一連の流れのため1列にした
- C12: `ReferenceReadDeadlinePropertyTest#narrowedLimitStaysInRange` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（0 秒。残す側は C02・C03）。0.5 秒・0.999 秒と同じ `remaining < MIN_REMAINING` の枝で、同じ OU。テストの説明に名前の出る 0.5 秒の C02 を残した。
- 残した（まとめない）: C08 と C09（どちらも session の上限 5 秒で頭打ち）。C09 は「切り上げると 5 になる」境界の確かめと読めるが、OU は同じ。まとめる候補。段4の理由: 同じメソッド（`#twoPointThreeSecondsLeft`）の中の2つの表明で、C09 は切り上げると 5 になる境界の確かめ。表明を外すと確かめる中身が減る。
- 重複候補: C11 は C07〜C08・C02 と同じ OU を流れで確かめる。C11 の価値は「絞るたびに時計を読み直す」点で、残す。
- 残した（まとめない）: C12（性質）は OU-2.1〜OU-2.3 と OU-2.5 をすべて覆う。性質ベースのテストは決まりで必要なため、具体例の C02〜C09（C04 は消した）を `@ParameterizedTest` にまとめる候補とする。段4の理由: 具体例の C02〜C09 は3つのメソッドの中の7つの表明で、`@ParameterizedTest` にすると流れるケースの数が変わる（3 から 7）。性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。

---

### ReferenceReadFailure

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ of（行の SQL の失敗から写す） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ |
| IN | IN-1.2 | └ ofBudgetExceeded | | | | | | | | ◯ | | | | |
| IN | IN-1.3 | └ コンストラクターを直接 | | | | | | | | | ◯ | ◯ | ◯ | |
| IN | IN-1.4 | └ 作らずに ReferenceFailureReason の値の一覧を読む | | | | | | | ◯ | | | | | |
| IN | IN-2 | **[元の理由]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ TIMEOUT | ◯ | | | | | | | | | | | ◯ |
| IN | IN-2.2 | └ UNAVAILABLE | | ◯ | | | | | | | | | | |
| IN | IN-2.3 | └ MISMATCH | | | ◯ | | | | | | | | | |
| IN | IN-2.4 | └ READ_CONVERSION | | | | ◯ | | | | | | | | |
| IN | IN-2.5 | └ INVALID_VALUE | | | | | ◯ | | | | | | | |
| IN | IN-2.6 | └ UNEXPECTED | | | | | | ◯ | | | | | | |
| IN | IN-3 | **[コンストラクターの組]** | | | | | | | | | | | | |
| IN | IN-3.1 | └ 予算切れの印あり・理由 UNAVAILABLE・診断なし | | | | | | | | | ◯ | | | |
| IN | IN-3.2 | └ 予算切れの印あり・理由 TIMEOUT・例外のクラスあり | | | | | | | | | | ◯ | | |
| IN | IN-3.3 | └ 予算切れの印なし・理由 TIMEOUT・診断なし | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[写した値]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ 理由が TIMEOUT | ◯ | | | | | | | ◯ | | | | |
| OU | OU-1.2 | └ 理由が UNAVAILABLE | | ◯ | | | | | | | | | | |
| OU | OU-1.3 | └ 理由が MISMATCH | | | ◯ | ◯ | | | | | | | | |
| OU | OU-1.4 | └ 診断の値（SQLState・ベンダーのコード・例外のクラス）を保ち、予算切れの印なし | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| OU | OU-1.5 | └ 予算切れの印ありで、診断の値はすべて null | | | | | | | | ◯ | | | | |
| OU | OU-1.7 | └ ReferenceFailureReason は TIMEOUT・UNAVAILABLE・MISMATCH の3つだけ | | | | | | | ◯ | | | | | |
| OU | OU-2 | **[拒否]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ IllegalArgumentException | | | | | ◯ | ◯ | | | ◯ | ◯ | | |
| OU | OU-2.2 | └ NullPointerException | | | | | | | | | | | ◯ | |
| OU | OU-3 | **[toString]** | | | | | | | | | | | | |
| OU | OU-3.1 | └ 理由と診断の値だけを持ち、例外のメッセージを持たない | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `ReferenceReadFailureTest#mapsTheReason`（`TIMEOUT`・`UNAVAILABLE`・`MISMATCH`・`READ_CONVERSION` の各行） [Unit]
- C05: `ReferenceReadFailureTest#refusesUnexpectedReasons`（INVALID_VALUE） [Unit]
- C06: `ReferenceReadFailureTest#refusesUnexpectedReasons`（UNEXPECTED） [Unit]
- C07: `ReferenceReadFailureTest#onlyThreeReasons` [Unit] — 写しの件数の確かめを外し、理由の列挙の値だけを確かめる
- C08: `ReferenceReadFailureTest#budgetExceeded` [Unit]
- C09〜C11: `ReferenceReadFailureTest#refusesInconsistentValues`（assert ごとの組） [Unit]
- C12: `ReferenceReadFailureTest#toStringHasNoMessage` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C07 の写しの件数の部分（OU-1.6。残す側は C01〜C04）。今の `RowQueryFailureReason` では C01〜C04 と同じ4つの理由を同じ `switch` の枝で写すだけだった。値が増えたときの写しの抜けは、`ReferenceReadFailure.of` の `switch` 式が `default` を持たないため、コンパイルで止まる。OU-1.7 は残し、メソッドの名前を `onlyThreeReasons` に変えた。
- C11 が IllegalArgumentException ではなく NullPointerException になる理由は、テストのコードからは読み取れない。[要確認: 予算切れの印なしで診断なしのときに NPE になる仕組み]

---

### ReferenceRowsRequestValidator.validate（参照先の検索 API の本文の形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[スキーマ・テーブル・カラムの名前]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ すべてある | ◯ | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ |
| IN | IN-1.2 | └ スキーマが無い | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ テーブルが無い | | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ カラムが無い（ラベルの読み取り） | | | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ ランダムな名前（中身を問わない） | | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-2 | **[読み方]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 検索（条件と page） | ◯ | | ◯ | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ ラベル（value だけ） | | ◯ | | | ◯ | | | | | | | | | | | | ◯ | ◯ | | | | | | | | | | | ◯ | ◯ |
| IN | IN-2.3 | └ 条件と value の両方 | | | | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ どちらも無い | | | | | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3 | **[条件の形]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 空でない条件と空の条件が1つずつ | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.2 | └ 空でない条件が1つ | | | ◯ | ◯ | | ◯ | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ |
| IN | IN-3.3 | └ 空のリスト | | | | | | | | ◯ | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.4 | └ 値がすべて空（空文字・null） | | | | | | | | | ◯ | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.5 | └ null の要素がある | | | | | | | | | | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.6 | └ カラムの名前が無い | | | | | | | | | | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.7 | └ 同じカラムが2回 | | | | | | | | | | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-3.8 | └ 空でない条件と、長すぎる値の条件 | | | | | | | | | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.9 | └ ランダムなカラムの名前の条件1つ | | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-4 | **[値の長さ]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 1,000 コードポイント（基本面の文字） | | | | | | | | | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-4.2 | └ 1,001 コードポイント（基本面の文字） | | | | | | | | | | | | | | ◯ | | | | | ◯ | | | | | | | | | | | |
| IN | IN-4.3 | └ 1,000 コードポイント（サロゲートペアの文字） | | | | | | | | | | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-4.4 | └ 1,001 コードポイント（サロゲートペアの文字） | | | | | | | | | | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-4.5 | └ ラベルの value が 1,000 文字 | | | | | | | | | | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-4.6 | └ ラベルの value が 1,001 文字 | | | | | | | | | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-4.7 | └ ランダムな 1〜1,000 文字 | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-5 | **[page]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ 1 | ◯ | | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | | | | | | | | | | ◯ | |
| IN | IN-5.2 | └ 1,000,000 | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-5.3 | └ `1.0`（小数点つきの整数） | | | | | | | | | | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-5.4 | └ `2E+1`（指数表記の整数） | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-5.5 | └ 0 | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-5.6 | └ -1 | | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-5.7 | └ 1,000,001 | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-5.8 | └ 小数（1.5） | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-5.9 | └ `1E+7` | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-5.10 | └ 無い | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-5.11 | └ ラベルの読み取りで負の page | | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.12 | └ ランダムな 1〜1,000,000 | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 受け付ける（present） | ◯ | ◯ | | | | | | | | | | | ◯ | | ◯ | | ◯ | | | ◯ | ◯ | | | | | | | ◯ | | ◯ |
| OU | OU-1.2 | └ 形の誤り（empty） | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | ◯ | | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| OU | OU-1.3 | └ 結果の有無が名前の中身によらず、固定の名前のときと同じ。ラベルの読み取りは名前があれば受け付ける | | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-2 | **[読んだ問い合わせ]** | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ SEARCH で、条件ごとのカラムと空の印、page 1・offset 0・value なし | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ VALUE で、value を保ち、page を捨て、条件は空 | | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ offset が (page-1)×20（最後のページで int に収まる） | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | ◯ |
| OU | OU-2.4 | └ ラベルの value をそのまま保つ | | | | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `ReferenceRowsRequestValidatorTest#validSearch` [Unit]
- C02: `ReferenceRowsRequestValidatorTest#validLabel` [Unit]
- C03〜C05: `ReferenceRowsRequestValidatorTest#missingNames`（スキーマ・テーブル・カラムが無い各場合） [Unit]
- C06・C07: `ReferenceRowsRequestValidatorTest#bothOrNeither`（両方・どちらも無い） [Unit]
- C08〜C12: `ReferenceRowsRequestValidatorTest#conditionShapes`（空のリスト・空の値だけ・null の要素・カラムなし・重複） [Unit]
- C13〜C19: `ReferenceRowsRequestValidatorTest#valueLength`（assert ごとの入力の組） [Unit]
- C22・C23: `ReferenceRowsRequestValidatorTest#acceptedPages`（`1.0`・`2E+1`） [Unit]
- C24〜C28: `ReferenceRowsRequestValidatorTest#rejectedPages`（`0`・`-1`・`1000001`・`1.5`・`1E+7`） [Unit]
- C29: `ReferenceRowsRequestValidatorTest#missingPage` [Unit]
- C30: `ReferenceRowsRequestValidatorTest#lastPageOffset` [Unit]
- C31: `ReferenceRowsRequestValidatorPropertyTest#namesDoNotMatter` [Prop]
- C32: `ReferenceRowsRequestValidatorPropertyTest#valuesWithinTheLimitAreAccepted` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C21（page 1,000,000 を受け付ける。残す側は C30）。同じ入力・同じ枝で、C30 が offset まで確かめる。`@ValueSource` の1行を外した。
- 消した: C20（page 1 を受け付ける。残す側は C01）。C01 も `BigDecimal.ONE` を同じ枝で受け付け、page と offset まで確かめる。`@ValueSource` の1行を外し、テストの説明を残る2行（小数点・指数表記の整数）に合わせた。
- 残した（まとめない）: C13・C17 と C32（1,000 文字以内は受け付ける）。C32 は性質ベースのため、C13・C17 は境界の具体例として残し「まとめる候補」。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 知らない項目を捨てる確かめは、テストの説明のとおり `ReferenceSameResponseIT`（web の層）にあり、この表の対象の外。

---

### 参照先の読み取りの結果の型（ReferenceRowsQuery・ReferenceRows・ReferenceRow・ReferenceValue・ReferenceCheckResult・ReferenceCountState）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値]** | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 検索の問い合わせ（伏せたい値と空の条件、page 2） | ◯ | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ ラベルの問い合わせ（伏せたい値） | | | ◯ | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 行（値・ラベル・セルに伏せたい値と null） | | | | ◯ | | | | | | | | | | | | |
| IN | IN-1.4 | └ 検索の結果（1行・次あり） | | | | | ◯ | | | | | | | | | | | |
| IN | IN-1.5 | └ ReferenceValue（伏せたい値） | | | | | | ◯ | | | | | | | | | | |
| IN | IN-1.6 | └ ラベルもセルも null の行 | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2 | **[組み立て]** | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ ReferenceRows.label（1行） | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.2 | └ ReferenceRows を 0 行・page なしで作る | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.3 | └ ReferenceRows を 21 行で作る | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.4 | └ VALUE の問い合わせに page を付ける | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.5 | └ 検索の問い合わせの条件がすべて空 | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.6 | └ ReferenceCheckResult.Failed に null | | | | | | | | | | | | | ◯ | | | |
| IN | IN-2.7 | └ ReferenceCountState.Failed に null | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2.8 | └ Failed に予算切れの失敗の値 | | | | | | | | | | | | | | | ◯ | |
| IN | IN-2.9 | └ Found 同士、TooMany と Available | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[toString]** | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 値を含まない | ◯ | | ◯ | ◯ | | ◯ | | | | | | | | | | |
| OU | OU-1.2 | └ カラムの名前・条件の数・page を含む | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ 空の条件は empty と出る | | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ セルの数を含む | | | | ◯ | | | ◯ | | | | | | | | | |
| OU | OU-1.5 | └ 行の数と次の有無を含む（値を含まない） | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.6 | └ label=null | | | | | | | ◯ | | | | | | | | | |
| OU | OU-2 | **[組み立ての結果]** | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ page が null | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.2 | └ IllegalArgumentException | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | |
| OU | OU-2.3 | └ NullPointerException | | | | | | | | | | | | | ◯ | ◯ | | |
| OU | OU-2.4 | └ 失敗の値（理由・予算切れの印）を持つ | | | | | | | | | | | | | | | ◯ | |
| OU | OU-2.5 | └ 値の等しさ（同じ種類は等しく、違う種類は等しくない） | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C07: `ReferenceRowsRequestValidatorTest#textHidesValues`（値ごと） [Unit]
- C08〜C14: `ReferenceRowsRequestValidatorTest#inconsistentCombinations`（assert ごとの組） [Unit]
- C15・C16: `ReferenceRowsRequestValidatorTest#failedResults`（失敗の値・等しさ） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- C09 が IllegalArgumentException になる理由（0 行で page なしはラベルの結果として行が要る、など）は、テストのコードからは言い切れない。[要確認: ReferenceRows の不変条件]

---

### 参照の値の型（DefinitionPurpose・ReferenceTarget・文字列の形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DefinitionPurpose]** | | | | | | | | | | | | |
| IN | IN-1.1 | └ VIEW・CREATE・UPDATE それぞれの readsReferences | ◯ | | | | | | | | | | | |
| IN | IN-1.2 | └ 作成のときだけ書けるカラムを VIEW・CREATE・UPDATE で判定 | | ◯ | | | | | | | | | | |
| IN | IN-1.3 | └ 更新のときだけ書けるカラムを UPDATE で判定 | | | ◯ | | | | | | | | | |
| IN | IN-2 | **[ReferenceTarget の作り方]** | | | | | | | | | | | | |
| IN | IN-2.1 | └ from に選択肢の定義が null | | | | ◯ | | | | | | | | |
| IN | IN-2.2 | └ from に固定の選択肢 | | | | | ◯ | | | | | | | |
| IN | IN-2.3 | └ from に REFERENCE | | | | | | ◯ | | | | | | |
| IN | IN-2.4 | └ コンストラクターに FIXED | | | | | | | ◯ | | | | | |
| IN | IN-3 | **[文字列の形の対象（伏せたい値を含む）]** | | | | | | | | | | | | |
| IN | IN-3.1 | └ ReferenceOption（値とラベル） | | | | | | | | ◯ | | | | |
| IN | IN-3.2 | └ ReferenceOption（ラベルが null） | | | | | | | | | ◯ | | | |
| IN | IN-3.3 | └ ReferenceField.choices（2件、ラベルの型あり） | | | | | | | | | | ◯ | | |
| IN | IN-3.4 | └ LOOKUP の ReferenceTarget（スキーマ・カラムの名前に伏せたい文字） | | | | | | | | | | | ◯ | |
| IN | IN-3.5 | └ ReferenceReadSpec.options | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[DefinitionPurpose]** | | | | | | | | | | | | |
| OU | OU-1.1 | └ 参照を読むのは CREATE・UPDATE だけ | ◯ | | | | | | | | | | | |
| OU | OU-1.2 | └ CREATE だけ書ける | | ◯ | | | | | | | | | | |
| OU | OU-1.3 | └ 書ける | | | ◯ | | | | | | | | | |
| OU | OU-2 | **[ReferenceTarget]** | | | | | | | | | | | | |
| OU | OU-2.1 | └ 空 | | | | ◯ | ◯ | | | | | | | |
| OU | OU-2.2 | └ 種類が REFERENCE で、LOOKUP の検索・一覧は空 | | | | | | ◯ | | | | | | |
| OU | OU-2.3 | └ IllegalArgumentException | | | | | | | ◯ | | | | | |
| OU | OU-3 | **[toString]** | | | | | | | | | | | | |
| OU | OU-3.1 | └ 値・ラベルを含まず `***` で伏せる | | | | | | | | ◯ | | | | |
| OU | OU-3.2 | └ label=null と出し、値を含まない | | | | | | | | | ◯ | | | |
| OU | OU-3.3 | └ 値を含まず、選択肢の数とラベルの型を出す | | | | | | | | | | ◯ | | |
| OU | OU-3.4 | └ 種類とテーブルだけ（スキーマ・カラムの名前を出さない） | | | | | | | | | | | ◯ | |
| OU | OU-3.5 | └ maxRows=201 を出す | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `ReferenceTypesTest#definitionPurpose`（assert のまとまりごと） [Unit]
- C04〜C07: `ReferenceTypesTest#targetFromOptions`（assert ごと） [Unit]
- C08〜C12: `ReferenceTypesTest#textFormsHideValues`（対象ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C12 の 201 は下の「ReferenceField・PickerSearchField・ReferenceReadSpec」の表の C24（定数 OPTION_ROWS）と、「ReferencePolicy（読み取りの仕様）」の C04 にも出るが、確かめる対象（文字列の形・定数・組み立て）が違う。

---

### 参照の値の型（ReferenceField・PickerSearchField・ReferenceReadSpec の不変条件）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ReferenceField の作り方]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ noPermission（LOOKUP） | ◯ | | | | | | | | | | | ◯ | ◯ | | | | | | | | | | | |
| IN | IN-1.2 | └ noPermission（REFERENCE） | | | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-1.3 | └ tooMany | | ◯ | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-1.4 | └ lookup（ピッカーとラベルの型） | | | ◯ | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ choices（0件） | | | | ◯ | | | | | ◯ | | ◯ | | | | | | | | | | | | | |
| IN | IN-1.6 | └ choices（200件） | | | | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-1.7 | └ choices（201件） | | | | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-1.8 | └ コンストラクターで NO_PERMISSION に選択肢 | | | | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.9 | └ コンストラクターで NO_PERMISSION にピッカー | | | | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-1.10 | └ コンストラクターで LOOKUP の TOO_MANY | | | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.11 | └ コンストラクターで REFERENCE の AVAILABLE にピッカー | | | | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.12 | └ コンストラクターで NO_PERMISSION にラベルの型 | | | | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-1.13 | └ コンストラクターで TOO_MANY にラベルの型 | | | | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2 | **[ラベルの型]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 型あり | | | | | | | | | ◯ | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 型が null | | | | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3 | **[PickerSearchField]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ RANGE（整数） | | | | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3.2 | └ CONTAINS（整数） | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3.3 | └ EQUALS（整数） | | | | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-4 | **[ReferenceReadSpec]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 最大の行の数 0 | | | | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-4.2 | └ offset が負 | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-4.3 | └ 値の長さの上限 0 | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-4.4 | └ 定数 | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[ReferenceField]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ ピッカーが null | ◯ | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 選択肢が空 | | ◯ | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ AVAILABLE | | | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ 渡したラベルの型を持つ | | | | | | | | | ◯ | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.5 | └ ラベルの型が null | | | | | | | | | | | ◯ | ◯ | | | | | | | | | | | | |
| OU | OU-1.6 | └ toString に labelValueType=null | | | | | | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-1.7 | └ 選択肢が 200 件 | | | | | | | | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-1.8 | └ IllegalArgumentException | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | ◯ | ◯ | | ◯ | | | | | | | |
| OU | OU-2 | **[PickerSearchField]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ IllegalArgumentException | | | | | | | | | | | | | | | | | | ◯ | ◯ | | | | | |
| OU | OU-2.2 | └ 作れて演算子が EQUALS | | | | | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-3 | **[ReferenceReadSpec]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ IllegalArgumentException | | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | |
| OU | OU-3.2 | └ 値の長さの上限が書き込みの上限と同じ、選択肢の行の数が 201 | | | | | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C08: `ReferenceTypesTest#fieldInvariants`（assert ごと） [Unit]
- C09〜C15: `ReferenceTypesTest#labelValueTypeOnlyWhenAvailable`（assert ごと。C12 は noPermission の2種と tooMany をまとめた） [Unit]
- C16・C17: `ReferenceTypesTest#choicesBoundary`（200 件・201 件） [Unit]
- C18〜C20: `ReferenceTypesTest#pickerSearchFieldOperators`（assert ごと） [Unit]
- C21〜C24: `ReferenceTypesTest#readSpecRanges`（assert ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04（choices 0 件が AVAILABLE）と C09・C11（choices 0 件のラベルの型）は同じ入力で別の OU。重なりは無い。
- 重複候補: C19（CONTAINS は文字列だけ）は「ReferencePolicy（ピッカーとラベル）」の C01（小数の CONTAINS を外す）と同じ決まりを別の層の部品（値の型の不変条件と、組み立ての関数）で確かめる。どちらも Unit。組み立ての関数が不変条件に頼っているなら一方でよいが、テストのコードからは言い切れない。[要確認: usableSearchFields が PickerSearchField の不変条件に頼っているか]
- PickerSearchField の EQUALS に整数を許す（C20）のは、`usableSearchFields` で小数の EQUALS を残すこと（「ReferencePolicy（ピッカーとラベル）」の C01）と整合する。

---

### 保存前の参照の段の値の型（ReferenceCheckItem・PreviousReferenceValues・ReferenceStepOutcome・RequiredReferenceState・WriteValidation.Valid）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値]** | | | | | | | | | | |
| IN | IN-1.1 | └ ReferenceCheckItem（伏せたい値とスキーマ） | ◯ | | | | | | | | | |
| IN | IN-1.2 | └ PreviousReferenceValues（伏せたい値） | | ◯ | | ◯ | | | | | | |
| IN | IN-1.3 | └ ReferenceStepOutcome.Invalid（誤り1件） | | | ◯ | | | | | | | |
| IN | IN-1.4 | └ ReferenceStepOutcome.Invalid（誤り0件） | | | | | ◯ | | | | | |
| IN | IN-1.5 | └ ReferenceStepOutcome.Rejected（0件） | | | | | | ◯ | | | | |
| IN | IN-1.6 | └ ReferenceStepOutcome.RowMissing に行の欠けでない拒否 | | | | | | | ◯ | | | |
| IN | IN-1.7 | └ RequiredReferenceState の必須の項目に null | | | | | | | | ◯ | | |
| IN | IN-1.8 | └ WriteValidation.Valid（持ち越しの誤りなし） | | | | | | | | | ◯ | |
| IN | IN-1.9 | └ WriteValidation.Valid（持ち越しの誤り1件） | | | | | | | | | | ◯ |
| OU | OU-1 | **[toString]** | | | | | | | | | | |
| OU | OU-1.1 | └ カラムの名前と由来だけ（値・スキーマを出さない） | ◯ | | | | | | | | | |
| OU | OU-1.2 | └ カラムの名前の一覧だけ | | ◯ | | | | | | | | |
| OU | OU-1.3 | └ 誤りの数だけ | | | ◯ | | | | | | | |
| OU | OU-1.4 | └ 前の形のまま（held を出さない）、held は空 | | | | | | | | | ◯ | |
| OU | OU-1.5 | └ held の数を足す | | | | | | | | | | ◯ |
| OU | OU-2 | **[読み取り]** | | | | | | | | | | |
| OU | OU-2.1 | └ あるカラムは present、無いカラムは empty | | | | ◯ | | | | | | |
| OU | OU-3 | **[拒否]** | | | | | | | | | | |
| OU | OU-3.1 | └ IllegalArgumentException | | | | | ◯ | ◯ | ◯ | | | |
| OU | OU-3.2 | └ NullPointerException | | | | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01〜C04: `ReferenceWriteTypesTest#textFormsHideValues`（値ごと） [Unit]
- C05〜C08: `ReferenceWriteTypesTest#outcomeInvariants`（assert ごと） [Unit]
- C09・C10: `ReferenceWriteTypesTest#validTextForm` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

---

### ReferenceWritePolicy（前の値との比べ: unchanged）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前の値と本文の値]** | | | | | | | | | | | |
| IN | IN-1.1 | └ 整数で、先頭の 0 だけが違う（読み取りの部品で読んだ値） | ◯ | | | | | | | | | | |
| IN | IN-1.2 | └ 小数で、末尾の 0 だけが違う（読み取りの部品で読んだ値） | | ◯ | | | | | | | | | |
| IN | IN-1.3 | └ 同じ文字列 | | | ◯ | | | | | | | | |
| IN | IN-1.4 | └ 大文字小文字だけが違う文字列 | | | | ◯ | | | | | | | |
| IN | IN-1.5 | └ 末尾の空白だけが違う文字列 | | | | | ◯ | | | | | | |
| IN | IN-1.6 | └ 前の値が読めない（null） | | | | | | ◯ | | | | | |
| IN | IN-1.7 | └ 前の値が NULL | | | | | | | ◯ | | | | |
| IN | IN-1.8 | └ 本文の値が NULL | | | | | | | | ◯ | | | |
| IN | IN-1.9 | └ 型が違う（小数と文字列） | | | | | | | | | ◯ | | |
| IN | IN-1.10 | └ ランダム（短い文字列・小さい整数・小さい小数・NULL）の2つ | | | | | | | | | | ◯ | ◯ |
| OU | OU-1 | **[unchanged]** | | | | | | | | | | | |
| OU | OU-1.1 | └ true（同じ） | ◯ | ◯ | ◯ | | | | | | | | |
| OU | OU-1.2 | └ false（違う） | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| OU | OU-1.3 | └ NULL でない値は自分と同じ（反射的）、どの値も対称的 | | | | | | | | | | ◯ | |
| OU | OU-1.4 | └ 確かめる（unchanged でない）のは、本文が NULL でなく、型が同じで値が等しくない（小数は大きさで比べる）ときだけ | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `ReferenceWritePolicyTest#unchangedComparesTypedValues`（assert ごと） [Unit]
- C06〜C09: `ReferenceWritePolicyTest#unreadablePreviousIsDifferent`（assert ごと） [Unit]
- C10: `ReferenceWritePolicyPropertyTest#comparisonIsReflexiveAndSymmetric` [Prop]
- C11: `ReferenceWritePolicyPropertyTest#sameValuesAreNotChecked` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C11（性質）は C02〜C09 の具体例の判定をすべて覆う（同じ型で値が等しいときだけ同じ、NULL は違う、型が違えば違う）。性質ベースのテストは決まりで必要なため、具体例の側を「まとめる候補」とする。C01（読み取りの部品で整数に読んでから比べる）は性質の側に無い入力の作り方で、残す価値がある。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 重複候補: C02〜C05 は「ReferencePolicy（値の比べ方）」の sameReferenceValue の C03〜C06 と同じ入力の組。関数が違う（unchanged と sameReferenceValue）ため重複ではないが、2つの関数の比べ方が一致することを意図しているかは [要確認: unchanged と sameReferenceValue の関係]。

---

### ReferenceWritePolicy（必須の参照の判定: decide・ofDecision・ofCheck・statusOf）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[decide: 参照の状態]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ NO_PERMISSION | ◯ | ◯ | ◯ | | | | | | | ◯ | ◯ | | | | | | | | | | | | | |
| IN | IN-1.2 | └ TOO_MANY | | | | ◯ | ◯ | ◯ | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ AVAILABLE | | | | | | | ◯ | ◯ | ◯ | | ◯ | | | | | | | | | | | | | |
| IN | IN-2 | **[decide: 本文の値]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 値あり | ◯ | | | ◯ | | | ◯ | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 空 | | ◯ | ◯ | | ◯ | ◯ | | ◯ | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ どちらでも（ランダム） | | | | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3 | **[decide: 持ち越しの誤り]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ あり | | ◯ | | | ◯ | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-3.2 | └ なし | ◯ | | ◯ | ◯ | | ◯ | ◯ | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ どちらでも（ランダム） | | | | | | | | | | ◯ | ◯ | | | | | | | | | | | | | |
| IN | IN-3.4 | └ 参照先が見つかるか（ランダム） | | | | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-4 | **[ofDecision の判定]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ REFERENCE_NOT_FOUND | | | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-4.2 | └ NOT_EDITABLE_NOT_NULL | | | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-4.3 | └ RETURN_HELD（持ち越しの誤りあり） | | | | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-4.4 | └ PROCEED | | | | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-4.5 | └ CHECK | | | | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-5 | **[ofCheck の結果]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ Found | | | | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-5.2 | └ NotFoundOrDenied | | | | | | | | | | | | | | | | | | ◯ | | ◯ | | | | |
| IN | IN-5.3 | └ Failed（時間切れ） | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-5.4 | └ ランダムなカラムの名前 | | | | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-6 | **[statusOf の件数の状態]** | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-6.1 | └ Available | | | | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-6.2 | └ TooMany | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-6.3 | └ NoPermission | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-6.4 | └ Failed | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[decide の判定]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ REFERENCE_NOT_FOUND | ◯ | | | ◯ | | | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ NOT_EDITABLE_NOT_NULL | | ◯ | ◯ | | ◯ | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ CHECK | | | | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ RETURN_HELD | | | | | | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.5 | └ PROCEED | | | | | | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.6 | └ 読み取りの権限を足しても保存できる組が減らない（単調） | | | | | | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-2 | **[段の結果]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ Rejected（そのカラムの REFERENCE_NOT_FOUND） | | | | | | | | | | | | ◯ | | | | | | ◯ | | ◯ | | | | |
| OU | OU-2.2 | └ Rejected（そのカラムの NOT_EDITABLE_NOT_NULL） | | | | | | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.3 | └ Invalid（持ち越しの誤りそのまま） | | | | | | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.4 | └ Proceed | | | | | | | | | | | | | | | ◯ | | ◯ | | | | | | | |
| OU | OU-2.5 | └ Failed（CHECK の段） | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-2.6 | └ 拒否が WriteRejection.REFERENCE_NOT_FOUND に写る | | | | | | | | | | ◯ | | | | | | | | | | ◯ | | | | |
| OU | OU-3 | **[参照の状態]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ AVAILABLE | | | | | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-3.2 | └ TOO_MANY | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-3.3 | └ NO_PERMISSION | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-4 | **[拒否]** | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ IllegalArgumentException | | | | | | | | | | | | | | | | ◯ | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C09: `ReferenceWritePolicyTest#requiredGridCells`（`requiredGrid` の9行。機能仕様 4.3 の表のすべてのセル） [Unit]
- C10: `ReferenceWritePolicyPropertyTest#deadEndWithValueIsRejected` [Prop]
- C11: `ReferenceWritePolicyPropertyTest#permissionNeverReducesSaves` [Prop]
- C12〜C16: `ReferenceWritePolicyTest#decisionsMapToOutcomes`（判定ごと） [Unit]
- C17〜C19: `ReferenceWritePolicyTest#checkResults`（結果ごと） [Unit]
- C20: `ReferenceWritePolicyPropertyTest#notFoundIsAlwaysReferenceNotFound` [Prop]
- C21〜C24: `ReferenceWritePolicyTest#countStates`（状態ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C10（性質）は C01・C04（参照できない・多すぎるで値あり → REFERENCE_NOT_FOUND）と同じ組を、持ち越しの誤りの有無を問わず覆う。表のすべてのセルを並べる C01〜C09 は仕様の表との対応のため残し、C10 は性質ベースのテストのため「まとめる候補」。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。具体例の C01〜C09 は仕様の表のすべてのセルとの対応のため残す。
- 残した（まとめない）: C18 と C20（NotFoundOrDenied はそのカラムの REFERENCE_NOT_FOUND）。C20 は性質で、C18 は「まとめる候補」。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C12（ofDecision の REFERENCE_NOT_FOUND）と C10 の後半（ofDecision から rejectionOf）が重なる。まとめる候補。段4の理由: C12 は具体例、C10 は性質で、通す関数の組み合わせ（ofDecision だけか、ofDecision から rejectionOf か）も違い、どちらも他方に含まれない。

---

### ReferenceWritePolicy（段の結果のまとめと写し: combine・rejectionOf・fieldErrorsOf・監査の理由）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[combine の材料]** | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ Rejected・Invalid・RowMissing・Failed（Failed が最後） | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ Rejected・Invalid・RowMissing | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ Rejected・Invalid・Proceed | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ Rejected・Proceed・Rejected | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ Proceed だけ | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.6 | └ 空 | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.7 | └ ランダムな並び（最大6件。Failed は段と予算切れを含む） | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2 | **[rejectionOf の材料]** | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ Invalid | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.2 | └ Rejected | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-2.3 | └ RowMissing（ROW_NOT_UNIQUE） | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-2.4 | └ 失敗の理由 TIMEOUT | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.5 | └ 失敗の理由 UNAVAILABLE | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.6 | └ 失敗の理由 MISMATCH | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.7 | └ 予算切れの Failed | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.8 | └ Proceed | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3 | **[fieldErrorsOf の材料]** | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ Rejected | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-3.2 | └ RowMissing | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-3.3 | └ Proceed | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3.4 | └ Failed（BORROW の段） | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-4 | **[監査の理由の写しの元]** | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ WriteRejection.REFERENCE_NOT_FOUND | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[combine]** | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 位置を問わず Failed を返す | ◯ | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.2 | └ Failed が無ければ RowMissing | | ◯ | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.3 | └ その次に Invalid（400） | | | ◯ | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.4 | └ その次に Rejected（409）で、誤りを順にすべてつなぐ | | | | ◯ | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.5 | └ Proceed | | | | | ◯ | ◯ | ◯ | | | | | | | | | | | | | |
| OU | OU-1.6 | └ Failed の写しが自分の理由の写しと同じ | | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-2 | **[rejectionOf]** | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ VALIDATION_FAILED | | | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.2 | └ REFERENCE_NOT_FOUND | | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.3 | └ RowMissing の持つ拒否 | | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.4 | └ TARGET_DB_TIMEOUT | | | | | | | | | | | ◯ | | | ◯ | | | | | | |
| OU | OU-2.5 | └ TARGET_DB_UNAVAILABLE | | | | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.6 | └ TARGET_DB_MISMATCH | | | | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-2.7 | └ IllegalArgumentException | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-3 | **[fieldErrorsOf]** | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ Rejected の誤りそのまま | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-3.2 | └ 空 | | | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | |
| OU | OU-4 | **[BusinessDataAuditReason.of]** | | | | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ BUSINESS_REFERENCE_NOT_FOUND | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C06: `ReferenceWritePolicyTest#combineOrder`（assert ごと） [Unit]
- C07: `ReferenceWritePolicyPropertyTest#failureWins` [Prop]
- C08〜C19: `ReferenceWritePolicyTest#rejectionsAndFieldErrors`（assert ごと） [Unit]
- C20: `ReferenceWritePolicyTest#auditReasons` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C07（性質）は C01〜C05 の優先の順をすべて覆う。C06（空の並び）も C07 の生成（最大6件、0件を含む）で覆われうる。性質ベースのテストのため、具体例の C01〜C06 を「まとめる候補」とする。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 消した: C21（VALIDATION_FAILED は監査に残さない。残す側は「BusinessDataAuditReason」の表の C02）。C02 は監査に残す拒否の補集合（VALIDATION_FAILED を含む）を同じ写しで確かめる。テストの説明から「400 は監査に残さない」を外した。C20 は理由の名前（BUSINESS_REFERENCE_NOT_FOUND）まで言い切る点で C01・C03 に無い確かめがあり、まとめる候補。段4: C20 は残した（まとめない）。理由の名前（BUSINESS_REFERENCE_NOT_FOUND）まで言い切る確かめで C01・C03 に含まれず、監査の決まり（BR11.3）に当たるため。

---

### SearchOperatorPolicy.rule（検索の演算子と型の表）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検索の設定]** | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 有効 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ |
| IN | IN-1.2 | └ 無効 | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-1.3 | └ null | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-2 | **[演算子]** | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ EQUALS | | | | | | ◯ | ◯ | ◯ | | | | | | | | | | | | ◯ | | | ◯ | | | | |
| IN | IN-2.2 | └ CONTAINS | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ RANGE | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | |
| IN | IN-2.4 | └ CHOICE | | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | ◯ | | | ◯ | | | |
| IN | IN-2.5 | └ IN | ◯ | | | | ◯ | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.6 | └ すべての演算子（ループ・ランダム） | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | ◯ |
| IN | IN-3 | **[値の型]** | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ STRING | ◯ | | | | ◯ | ◯ | | | ◯ | | | | | | | | ◯ | | | | | ◯ | | | ◯ | ◯ | |
| IN | IN-3.2 | └ INTEGER | | ◯ | | ◯ | | | | | | ◯ | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ BIG_INTEGER | | | | | | | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3.4 | └ DECIMAL | | | | | | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.5 | └ DATE | | | | | | | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-3.6 | └ DATETIME_TZ | | | | | | | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.7 | └ TIME_TZ | | | | | | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3.8 | └ BOOLEAN | | | ◯ | | | | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.9 | └ OTHER（等しさの比べができる） | | | | | | | | ◯ | | | | ◯ | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.10 | └ OTHER（等しさの比べができない） | | | | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | | | |
| IN | IN-3.11 | └ BINARY | | | | | | | | | | | | | | | | | | | | ◯ | ◯ | | | | | | |
| IN | IN-3.12 | └ ランダムな型・等しさの比べの可否 | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-4 | **[選択肢の定義]** | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 固定（重複あり） | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.2 | └ 固定 | | ◯ | | | | | | | | | | | | | | | | | | | | ◯ | | ◯ | | | |
| IN | IN-4.3 | └ 参照 | | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.4 | └ なし | | | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | ◯ | ◯ | |
| IN | IN-4.5 | └ ランダム（固定・参照・なし） | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-5 | **[伏せるカラム（password）]** | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ はい | | | | | | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-5.2 | └ ランダム | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[規則]** | | | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 選択肢を重ねずに持つ | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 選択肢が true・false | | | ◯ | | | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ EQUALS | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ CONTAINS | | | | | | | | | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-1.5 | └ RANGE | | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | |
| OU | OU-1.6 | └ 規則なし（検索の項目にならない） | | | | | | | | | | ◯ | ◯ | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| OU | OU-1.7 | └ password・BINARY は規則なし。規則があれば表で許す組で、CONTAINS は文字列だけ、RANGE は範囲で比べられる型だけ、OTHER は等しさの比べができるときだけ、選択肢は重ならない | | | | | | | | | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `SearchOperatorPolicyTest#inIsChoice`（IN と重複のある固定の選択肢） [Unit]
- C02: `SearchOperatorPolicyTest#inIsChoice`（CHOICE と整数の固定の選択肢） [Unit]
- C03: `SearchOperatorPolicyTest#booleanChoices` [Unit]
- C04: `SearchOperatorPolicyTest#choiceBecomesEquals`（参照の選択肢） [Unit]
- C05: `SearchOperatorPolicyTest#choiceBecomesEquals`（選択肢なし） [Unit]
- C06〜C21: `SearchOperatorPolicyTest#theTable`（`@CsvSource` の16行。`EQUALS,STRING`・`EQUALS,DATETIME_TZ`・`EQUALS,OTHER`・`CONTAINS,STRING`・`CONTAINS,INTEGER`・`CONTAINS,DATE`・`CONTAINS,OTHER`・`RANGE,INTEGER`・`RANGE,BIG_INTEGER`・`RANGE,DECIMAL`・`RANGE,TIME_TZ`・`RANGE,STRING`・`RANGE,BOOLEAN`・`RANGE,OTHER`・`EQUALS,BINARY`・`CHOICE,BINARY` の順） [Unit]
- C22: `SearchOperatorPolicyTest#passwordIsNeverSearchable` [Unit]
- C23: `SearchOperatorPolicyTest#otherWithoutEquality`（EQUALS） [Unit]
- C24: `SearchOperatorPolicyTest#otherWithoutEquality`（CHOICE） [Unit]
- C25: `SearchOperatorPolicyTest#disabledSearch`（無効） [Unit]
- C26: `SearchOperatorPolicyTest#disabledSearch`（null） [Unit]
- C27: `SearchOperatorPolicyPropertyTest#rulesAreInTheTable` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C20・C21（BINARY は規則なし）と C22（password は規則なし）は、C27（性質）が同じ OU を覆う。性質ベースのテストは決まりで必要なため、具体例の側を「まとめる候補」とする。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 重複候補: C10〜C12（CONTAINS は文字列だけ）と C17〜C19（RANGE は範囲で比べられる型だけ）も、C27 の「規則があれば表の組」に覆われる。ただし C27 は「規則が無いこと」を確かめないため（規則が無い場合は何も言わない）、NONE の行（C10〜C12・C17〜C19）は C27 では覆えない。残す。
- C01 は IN が CHOICE として読まれることを説明に書くが、assert は選択肢だけで mode を確かめていない。[要確認: IN が CHOICE に読まれることを mode で確かめていない]

---

### SearchRequestValidator.validateSearch（一覧と検索の本文）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[条件のカラム]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ NONE のカラム | ◯ | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ DSL に無いカラム（SQL を含む名前を含む） | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ password のカラム | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 検索の設定の無いカラム | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.5 | └ 同じカラムが2回 | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.6 | └ 64 KB の名前・引用符と改行を含む名前・名前なし | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-2 | **[条件の値]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 型として読めない（整数・日付）、真偽に無い値 | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 範囲の下が上より大きい | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 範囲の下と上が同じ（日付） | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ 選択肢の重複と空、空の値の条件 | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.5 | └ 一覧に無い選択肢 | | | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.6 | └ 1,000 コードポイント（サロゲートペア） | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-2.7 | └ 1,001 コードポイント（サロゲートペア） | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3 | **[並べ替え]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 64 KB の名前 | | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.2 | └ 引用符を含む知らない名前（条件なし） | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 知らない向き | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-3.4 | └ 並べ替えられるカラムで向きなし | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-3.5 | └ password のカラム | | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-4 | **[page・size]** | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 1・20 | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-4.2 | └ 1,000,000・100 | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-4.3 | └ 1,000,001・20 | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-4.4 | └ 0・20 | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-4.5 | └ 1.5・20 | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-4.6 | └ 2.0・50 | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-4.7 | └ 1・30 | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-4.8 | └ 1・とても大きい size | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-4.9 | └ どちらも無い | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-4.10 | └ 3・50 | | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ Valid | | | | | | ◯ | ◯ | | ◯ | ◯ | | | | ◯ | | | ◯ | ◯ | | ◯ | |
| OU | OU-1.2 | └ Invalid | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | | | ◯ | ◯ | ◯ | | ◯ | ◯ | | | ◯ | | ◯ |
| OU | OU-2 | **[誤り]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ NOT_ALLOWED を条件ごとに順に | ◯ | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-2.2 | └ 表に見せないカラムの名前は field を空にする（名前を返さない） | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ 表に見せるカラムの名前は field に返す | ◯ | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.4 | └ 誤りの文字列が短い（名前が入らない） | | ◯ | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-2.5 | └ INVALID_VALUE・NOT_A_CHOICE をまとめて返す | | | | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.6 | └ RANGE_REVERSED | | | | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-2.7 | └ NOT_A_CHOICE | | | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-2.8 | └ 誤りの項目なし（page・size の誤り） | | | | | | | | | | | ◯ | ◯ | ◯ | | ◯ | ◯ | | | | | |
| OU | OU-2.9 | └ INVALID_VALUE | | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-3 | **[読んだ条件・ページ]** | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ RANGE の条件で、値を型（日付）で読む | | | | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-3.2 | └ 選択肢を重ねず空を外し、空の値の条件を作らない | | | | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-3.3 | └ 並べ替えが昇順、offset が (page-1)×size | | | | | | | | | | | | | | | | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `SearchRequestValidatorTest#notAllowedColumns` [Unit] — 1回の要求に7つの条件を入れ、誤りが順にまとまることを確かめるため1列にした
- C02: `SearchRequestValidatorTest#unknownNamesAreNotEchoed`（条件と並べ替えの要求） [Unit]
- C03: `SearchRequestValidatorTest#unknownNamesAreNotEchoed`（並べ替えだけの要求） [Unit]
- C05: `SearchRequestValidatorTest#invalidValues` [Unit]
- C06: `SearchRequestValidatorTest#rangeDirection`（逆の範囲） [Unit]
- C07: `SearchRequestValidatorTest#rangeDirection`（同じ端） [Unit]
- C08: `SearchRequestValidatorTest#choices`（受け付ける） [Unit]
- C09: `SearchRequestValidatorTest#choices`（一覧に無い） [Unit]
- C10〜C18: `SearchRequestValidatorTest#pageAndSize`（`@CsvSource` の9行の順） [Unit]
- C19・C20: `SearchRequestValidatorTest#valueLength` [Unit]
- C21: `SearchRequestValidatorTest#sort`（受け付ける） [Unit]
- C22: `SearchRequestValidatorTest#sort`（password のカラム） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`knownNamesAreEchoed` の検索の部分。残す側は C01）。password のカラムと重ねたカラムは、C01 でも同じ `view.column` の照合と `seen` の枝を通り、field に名前を返すことを `containsExactly` で確かめる。鍵の部分は「SearchRequestValidator.validateKey」の表の C02 として残した。
- 重複候補: C02 と C01 は NONE のカラム（hidden）で field を空にする点が重なる。C02 の価値は 64 KB の名前・名前なし・誤りの文字列の短さにあり、残す。
- 残した: C10（page 1・size 20）。page 1 は受け付ける範囲の下の端で、明示の page 1 を受け付けて Valid になるのはこの列だけ（C18 の既定は `page == null` の別の枝、C16・C17 は size で誤りになり page の判定の結果が見えない）。size 20 を明示して受け付けるのもこの列だけ。

---

### SearchRequestValidator.validateKey（詳細の主キー）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[表]** | | | | | | | |
| IN | IN-1.1 | └ 複合の主キーを持つ表（詳細を見られる） | ◯ | ◯ | ◯ | ◯ | ◯ | | |
| IN | IN-1.2 | └ 主キーの無い表（詳細を見られない） | | | | | | ◯ | |
| IN | IN-2 | **[鍵の項目]** | | | | | | | |
| IN | IN-2.1 | └ 主キーの2カラムがそろい、型として読める（記号を含む文字列） | | | ◯ | | | | |
| IN | IN-2.2 | └ 主キーに加えて、64 KB の名前・引用符を含む名前・NONE のカラム | ◯ | | | | | | |
| IN | IN-2.3 | └ 主キーの1つが欠け、表に見せる主キーでないカラムがある | | ◯ | | | | | |
| IN | IN-2.4 | └ 主キーの1つが欠け、読めない値と知らない名前がある | | | | ◯ | | | |
| IN | IN-2.5 | └ null の値と 1,001 文字の値 | | | | | ◯ | | |
| IN | IN-2.6 | └ 誤りの理由の列挙（読み取りの5つ） | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | |
| OU | OU-1.1 | └ Valid で、値を型（整数）で読み、文字列はそのまま | | | ◯ | | | | |
| OU | OU-1.2 | └ Invalid | ◯ | ◯ | | ◯ | ◯ | | |
| OU | OU-1.3 | └ IllegalStateException | | | | | | ◯ | |
| OU | OU-2 | **[誤り]** | | | | | | | |
| OU | OU-2.1 | └ 知らない名前・NONE の名前は field を空にする | ◯ | | | ◯ | | | |
| OU | OU-2.2 | └ 欠けた主キーと主キーでないカラムは名前を返して KEY_MISMATCH | | ◯ | | ◯ | | | |
| OU | OU-2.3 | └ 読めない値は INVALID_VALUE | | | | ◯ | ◯ | | |
| OU | OU-3 | **[列挙]** | | | | | | | |
| OU | OU-3.1 | └ NOT_ALLOWED〜KEY_MISMATCH の範囲が5つのまま | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `SearchRequestValidatorTest#unknownNamesAreNotEchoed`（鍵の部分） [Unit]
- C02: `SearchRequestValidatorTest#knownNamesAreEchoed`（鍵の部分） [Unit]
- C03〜C05: `SearchRequestValidatorTest#keyValidation`（よい鍵・悪い鍵・null と長すぎる値） [Unit]
- C06: `SearchRequestValidatorTest#keyNeedsDetail`（主キーの無い表） [Unit]
- C07: `SearchRequestValidatorTest#keyNeedsDetail`（列挙の範囲） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 と C04 は「知らない名前の field を空にする」が重なる（C04 の `extra`）。C01 は長い名前・引用符・NONE を、C04 は欠けと読めない値との組み合わせを確かめ、まとめる候補。段4の理由: C01 は長い名前・引用符・NONE を、C04 は欠けと読めない値との組み合わせを確かめる別の組で、どちらも他方に含まれない。1つにすると流れるケースの数が減る。

---

### TableAccessPolicy.evaluate（出し分けと許す操作）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[テーブルの主権限]** | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ NONE | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ READ | ◯ | | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | | |
| IN | IN-1.3 | └ FULL | | | | ◯ | ◯ | ◯ | | | | | | | ◯ | | | | |
| IN | IN-1.4 | └ ランダム（とそれを上げたもの） | | | | | | | | | | | | | | | ◯ | ◯ | ◯ |
| IN | IN-2 | **[カラムの主権限]** | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 一部が NONE（権限の無いカラム） | ◯ | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.2 | └ 主キーのカラムが NONE | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-2.3 | └ すべて READ 以上 | | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | | | |
| IN | IN-3 | **[書き込みの設定と補助権限]** | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ なし | ◯ | | ◯ | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | | |
| IN | IN-3.2 | └ あり（作成・削除の補助権限も可） | | ◯ | | ◯ | ◯ | ◯ | | | | | | | ◯ | | | | |
| IN | IN-4 | **[表の形]** | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 主キーのある表 | ◯ | ◯ | ◯ | ◯ | | | ◯ | | | | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-4.2 | └ ビュー | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-4.3 | └ 主キーの無い表 | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-4.4 | └ 主キーがバイナリ | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-4.5 | └ 主キーが等しさの比べのできない OTHER | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-4.6 | └ 主キーが等しさの比べのできる OTHER | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-4.7 | └ ランダムな表・ビュー・主キー・型・部品・一覧と詳細の出し方 | | | | | | | | | | | | | | | ◯ | ◯ | ◯ |
| IN | IN-5 | **[カラムの設定]** | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ 一覧に出す主キー | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-5.2 | └ 一覧に出さない主キーと、一覧の先頭が password | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-5.3 | └ 主キー・password・バイナリ・OTHER・詳細に出さないカラムと既定の並べ替え | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-5.4 | └ 表示の名前・検索の設定を持つカラム | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-1 | **[見えるカラム]** | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ NONE のカラムを含めない、一覧は order の順で一覧に出すものだけ、詳細は出すものだけ | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ カラム・操作・行のラベルがすべて空 | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ NONE のカラムは見えず、テーブルが NONE なら何も見えない | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-2 | **[許す操作と制限の理由]** | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ LIST・DETAIL | | | ◯ | | ◯ | | | | | ◯ | | | | | | | |
| OU | OU-2.2 | └ LIST・DETAIL・CREATE・UPDATE・DELETE、理由なし | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-2.3 | └ 理由が VIEW | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.4 | └ LIST・CREATE、理由が NO_PRIMARY_KEY、鍵のカラムなし | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.5 | └ LIST だけ、理由が PRIMARY_KEY_HIDDEN | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.6 | └ LIST だけ | | | | | | | | ◯ | ◯ | | | | | | | | |
| OU | OU-2.7 | └ 理由なし | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.8 | └ 権限を上げても見えるカラムと操作が減らない（単調） | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-2.9 | └ 使える主キーが無ければ DETAIL・UPDATE・DELETE なし、ビューと書き込みの設定なしは CREATE・UPDATE・DELETE なし | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-3 | **[並べ替え]** | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 主キーが無ければ順を約束しない（空） | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-3.2 | └ 見えない主キーでも並びの安定に使う | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-3.3 | └ 既定の並べ替えから password・OTHER を外す、選んだ並べ替えの後に主キー | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-4 | **[行のラベル]** | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 一覧に出す主キー | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-4.2 | └ password を飛ばした一覧の最初のカラム | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-5 | **[カラムの印]** | | | | | | | | | | | | | | | | | |
| OU | OU-5.1 | └ 主キーは作成だけ書ける、password は書けるが並べ替えられず伏せる、バイナリ・OTHER・詳細に出さないものは書けない | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-5.2 | └ すべてのカラムが検証の材料を持ち、書けるものは規則を写し、書けないものは既定 | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-5.3 | └ FULL でないカラムは書けない | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-6 | **[識別子と文字列の形]** | | | | | | | | | | | | | | | | | |
| OU | OU-6.1 | └ 種類ごとの名前の一覧（スキーマ・テーブル・カラム） | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-6.2 | └ toString に表示の名前・カラムの名前を出さない | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-6.3 | └ 検索のカラムが設定のあるものだけ | | | | | | | | | | | | | | ◯ | | | |

#### 2. 列とテストの対応表
- C01: `TableAccessPolicyTest#noneColumnsAreLeftOut` [Unit]
- C02: `TableAccessPolicyTest#noneTable` [Unit]
- C03〜C05: `TableAccessPolicyTest#operationsFollowTheTable`（書き込みの設定なし・あり・ビュー） [Unit]
- C06: `TableAccessPolicyTest#noPrimaryKey` [Unit]
- C07: `TableAccessPolicyTest#hiddenPrimaryKey` [Unit]
- C08〜C10: `TableAccessPolicyTest#unusableKeyTypes`（バイナリ・等しさの無い OTHER・等しさのある OTHER） [Unit]
- C11・C12: `TableAccessPolicyTest#rowLabelColumns` [Unit]
- C13: `TableAccessPolicyTest#editableAndSortableFlags` [Unit] — 1つの表の評価の結果を多くの点から確かめるため1列にした
- C14: `TableAccessPolicyTest#identifiersAndStringForm` [Unit]
- C15: `TableAccessPolicyPropertyTest#monotone` [Prop]
- C16: `TableAccessPolicyPropertyTest#noneAndInputs` [Prop]
- C17: `TableAccessPolicyPropertyTest#keysAndViews` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01（NONE のカラムを含めない）・C02（テーブル NONE）と C16（性質）。C03・C05・C06・C07 の「許さない操作」と C17（性質）。性質ベースのテストは決まりで必要なため、具体例の側を「まとめる候補」とする。具体例は理由（VIEW・NO_PRIMARY_KEY・PRIMARY_KEY_HIDDEN）と許す操作の全体を言い切る点で、性質より強い。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C13 の OU-5.2（書けるカラムは規則を写し、書けないカラムは既定）は、「ColumnWriteRulesFactory（と ColumnValidation.from）」の C15・C16 と同じ写しを、評価の関数を通して確かめる。同じ層（Unit）で、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。

---

### 読み取りの値の型（BoundValue・RowKey・RowValues・RowRecord・SearchCondition・入力の型）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[BoundValue]** | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 文字列の値（伏せたい値） | ◯ | | | | | | | | | | | | | |
| IN | IN-1.2 | └ NULL の値 | | ◯ | | | | | | | | | | | | |
| IN | IN-1.3 | └ 型が BINARY | | | ◯ | | | | | | | | | | | |
| IN | IN-1.4 | └ 型が null | | | | ◯ | | | | | | | | | | |
| IN | IN-2 | **[行の値]** | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ RowKey（2カラム、作った後に元の Map を空にする） | | | | | ◯ | | | | | | | | | |
| IN | IN-2.2 | └ RowValues（NULL・空文字・切ったカラム）と RowRecord（鍵あり・なし） | | | | | | ◯ | | | | | | | | |
| IN | IN-3 | **[SearchCondition]** | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ equalTo（文字列） | | | | | | | ◯ | | | | | | | |
| IN | IN-3.2 | └ range（上の端だけ） | | | | | | | | ◯ | | | | | | |
| IN | IN-3.3 | └ contains に小数 | | | | | | | | | ◯ | | | | | |
| IN | IN-3.4 | └ choice に空の一覧 | | | | | | | | | | ◯ | | | | |
| IN | IN-3.5 | └ range の両端が null | | | | | | | | | | | ◯ | | | |
| IN | IN-4 | **[入力の型]** | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ RawCondition | | | | | | | | | | | | ◯ | | |
| IN | IN-4.2 | └ SearchInput | | | | | | | | | | | | | ◯ | |
| IN | IN-4.3 | └ KeyInput（値あり・null） | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[toString]** | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 値を `***` で伏せ、型を出す | ◯ | | | | | | | | | | | | | |
| OU | OU-1.2 | └ value=null と出す | | ◯ | | | | | | | | | | | | |
| OU | OU-1.3 | └ カラムの数だけ（名前・値を出さない） | | | | | ◯ | | | | | | | | | ◯ |
| OU | OU-1.4 | └ カラムの数と切った数だけ、RowRecord は値・名前を出さず鍵なしを key=none | | | | | | ◯ | | | | | | | | |
| OU | OU-1.5 | └ カラム・演算子・値の数だけ | | | | | | | ◯ | ◯ | | | | ◯ | | |
| OU | OU-1.6 | └ 値を出さない | | | | | | | | | | | | | ◯ | |
| OU | OU-2 | **[不変・読み取り]** | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 鍵の順を保ち、元の Map を写し、変えられない | | | | | ◯ | | | | | | | | | |
| OU | OU-2.2 | └ NULL と空文字を分けて保ち、切ったカラムの集合は変えられない | | | | | | ◯ | | | | | | | | |
| OU | OU-2.3 | └ null の KeyInput の値は空 | | | | | | | | | | | | | | ◯ |
| OU | OU-3 | **[拒否]** | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ IllegalArgumentException | | | ◯ | | | | | | ◯ | ◯ | ◯ | | | |
| OU | OU-3.2 | └ NullPointerException | | | | ◯ | | | | | | | | | | |

#### 2. 列とテストの対応表
- C01〜C04: `ValueTypesTest#boundValue`（assert ごと） [Unit]
- C05: `ValueTypesTest#rowKey` [Unit]
- C06: `ValueTypesTest#rowValues` [Unit] — 同じ RowValues から作った RowRecord の確かめも含めて1列にした
- C07〜C11: `ValueTypesTest#searchCondition`（assert ごと） [Unit]
- C12〜C14: `ValueTypesTest#rawInputs`（型ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C01 と「書き込みの値の型」の表の C05（TypedValue の伏せ字）は、TypedValue が BoundValue を持つため伏せ字が重なるが、TypedValue は自分の toString の形（カラムの名前）を確かめており、別の組。

---

### 読み取りの値の型（DefinitionId・PageRequest・RowQueryFailure・SearchRule・ColumnKind・ValueType）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DefinitionId.changedFrom の要求の識別子]** | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ null | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 同じハッシュ・同じ版 | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 同じハッシュ・違う版 | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 違うハッシュ・同じ版 | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-1.5 | └ 形の正しくないハッシュ | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-1.6 | └ ハッシュも版も null | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-2 | **[識別子の作り方]** | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ RequestedDefinitionId の toString | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-2.2 | └ DefinitionId に形の正しくないハッシュ・大文字のハッシュ | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3 | **[PageRequest]** | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 最大の page・size 100 | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.2 | └ 並べ替えあり | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-3.3 | └ page 0 | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3.4 | └ 最大の page+1 | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3.5 | └ 許さない size（10） | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-4 | **[そのほかの型]** | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ RowQueryFailure・SqlDiagnosis の項目 | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-4.2 | └ SearchRule（EQUALS に選択肢、CHOICE に空の選択肢） | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-4.3 | └ ColumnKind の型が null | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-4.4 | └ ValueType の TIME_TZ・OTHER | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[changedFrom]** | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ false（変わっていない） | ◯ | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ true（変わった） | | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | |
| OU | OU-2 | **[識別子]** | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ toString にハッシュを出さない | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-3 | **[PageRequest]** | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ offset があふれずに計算される | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-3.2 | └ 並べ替えを持つ | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-4 | **[そのほか]** | | | | | | | | | | | | | | | | | |
| OU | OU-4.1 | └ 失敗の値はメッセージの項目を持たない（項目の名前が決まった3つ） | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-4.2 | └ TIME_TZ は範囲で比べられ、OTHER は比べられない | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-5 | **[拒否]** | | | | | | | | | | | | | | | | | |
| OU | OU-5.1 | └ IllegalArgumentException | | | | | | | | ◯ | | | ◯ | ◯ | ◯ | | ◯ | | |
| OU | OU-5.2 | └ NullPointerException | | | | | | | | | | | | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01〜C08: `ValueTypesTest#definitionId`（assert ごと。C08 は2つの拒否をまとめた） [Unit]
- C09〜C13: `ValueTypesTest#pageRequest`（assert ごと） [Unit]
- C14〜C17: `ValueTypesTest#failureAndRules`（型ごと。C15 は SearchRule の2つの拒否をまとめた） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。PageRequest の範囲の拒否（C11〜C13）は、`SearchRequestValidator.validateSearch` の page・size の列（C12・C13・C16）と同じ境界を別の部品で確かめる。検証の関数が誤りの項目として返すのに対し、こちらは不変条件で例外にする守りで、層の役割が違うため残す。

---

### 書き込みの値の型（WriteValues・WriteRequest・TypedValue・BusinessDataChangedEvent・WriteOrigin・RowWriteFailure・ForeignKeyRef・WriteValidation・WriteOperation）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[要求と値]** | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ WriteValues（伏せたい値） | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ UPDATE の WriteRequest（鍵と値に伏せたい値） | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ CREATE の WriteRequest で鍵と値が null | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ WriteValues を作った後に元の Map を変える | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2 | **[TypedValue]** | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 文字列の値 | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.2 | └ NULL の値 | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.3 | └ 型が OTHER | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3 | **[変更の出来事]** | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ of で理由なし（DELETE、鍵の detail あり） | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-3.2 | └ of で理由が時間切れ | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.3 | └ コンストラクターで SUCCESS と理由 | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.4 | └ コンストラクターで UNKNOWN と時間切れでない理由 | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-4 | **[WriteOrigin]** | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 600 文字の User-Agent | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-4.2 | └ 送り元のアドレスが null | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-5 | **[そのほか]** | | | | | | | | | | | | | | | | | | |
| IN | IN-5.1 | └ RowWriteFailure（DUPLICATE） | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-5.2 | └ ForeignKeyRef（1カラム） | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-5.3 | └ ForeignKeyRef のカラムの数が参照先と合わない | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-5.4 | └ WriteValidation.Invalid に空の誤り | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-5.6 | └ WriteOperation.UPDATE | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[toString]** | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ カラムの数だけ | ◯ | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-1.2 | └ 操作と鍵・値のカラムの数だけ（値を出さない） | | ◯ | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ カラムの名前と型だけ（値を `***`） | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-1.4 | └ value=null | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-1.5 | └ 値を出さず、鍵のカラムの数を出す | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2 | **[値]** | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ 鍵が空 | | | ◯ | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ 元の Map を写し、変えられない（NULL を保つ） | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ 結果が SUCCESS、detail は値を持つ | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.4 | └ 結果が UNKNOWN | | | | | | | | | ◯ | | | | | | | | | |
| OU | OU-2.5 | └ User-Agent を 512 文字に切る | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-2.6 | └ 理由を保つ | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-2.7 | └ 許す操作の UPDATE に対応する | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-3 | **[拒否]** | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ IllegalArgumentException | | | | | | | ◯ | | | ◯ | ◯ | | | | | ◯ | ◯ | |
| OU | OU-3.2 | └ NullPointerException | | | | | | | | | | | | | ◯ | | | | | |

#### 2. 列とテストの対応表
- C01〜C03: `WriteValueTypesTest#requestHidesValues`（assert のまとまりごと） [Unit]
- C04: `WriteValueTypesTest#valuesAreImmutable` [Unit]
- C05〜C07: `WriteValueTypesTest#typedValue`（assert ごと） [Unit]
- C08〜C11: `WriteValueTypesTest#changeEvent`（assert ごと） [Unit]
- C12・C13: `WriteValueTypesTest#origin` [Unit]
- C14〜C17・C19: `WriteValueTypesTest#failuresAndForeignKeys`（assert ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C18（`Valid[values=0, key=null]`。残す側は「保存前の参照の段の値の型」の表の C09、`ReferenceWriteTypesTest#validTextForm`）。同じ入力・同じ期待の文字列。
- 残した（まとめない）: C09（時間切れの理由なら UNKNOWN）は「BusinessDataAuditReason」の表の C04（failureOf）と同じ写しを、出来事の作り方を通して確かめる。監査の決まりに当たるため「まとめる候補」。段4の理由: 監査の決まりに当たるテストで、出来事の作り方（入口）が違う。中身を全部残す。

---

### WriteRequestValidator（書けるカラム・必須・鍵・誤りのまとめ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ CREATE | ◯ | ◯ | | ◯ | | ◯ | | ◯ | | | | | | | | | | | | |
| IN | IN-1.2 | └ UPDATE | | | ◯ | | ◯ | | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | | | ◯ |
| IN | IN-1.3 | └ DELETE | | | | | | | | | | | | | | | | ◯ | | ◯ | ◯ | |
| IN | IN-2 | **[送る値]** | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 必須の2カラムと、型ごとに読める値（小数・整数・BIGINT の最大・真偽・選択肢・日付・日時・時差つきの日時） | ◯ | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 必須（DB 由来）のカラムが無く、手で付けた必須のカラムが空 | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 必須のカラムが null | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ 書けないカラム（READ）・DSL に無い名前（主キーも送る） | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-2.5 | └ 主キーのカラム | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.6 | └ DSL に無いとても長い名前 | | | | | | ◯ | ◯ | | | | | | | | | | | | | |
| IN | IN-2.7 | └ DSL に無い引用符・改行を含む名前 | | | | | | | | ◯ | ◯ | | | | | | | | | | | |
| IN | IN-2.9 | └ NULL を許す文字列のカラムに null | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-2.10 | └ NULL を許す整数のカラムに null | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.11 | └ NOT NULL のカラムに null | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.12 | └ NOT NULL の文字列のカラムに空文字 | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.13 | └ 値なし | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.14 | └ 読めない値（削除なので見ない） | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.15 | └ 3カラムに誤り（長すぎる・読めない・選択肢に無い） | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-2.16 | └ 書けないカラムにランダムな値 | | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-3 | **[鍵]** | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 主キーと一致 | | | ◯ | | ◯ | | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | | | ◯ |
| IN | IN-3.2 | └ 主キーと違う名前 | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3.3 | └ 文字列の主キーで 1,000 文字 | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3.4 | └ 文字列の主キーで 1,001 文字 | | | | | | | | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ Valid で、鍵なし・値を送った順に型で読む（時差つきは UTC） | ◯ | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ Valid で、値が NULL | | | | | | | | | | ◯ | ◯ | | | | | | | | | |
| OU | OU-1.3 | └ Valid で、値が空文字（NULL ではない） | | | | | | | | | | | | | ◯ | | | | | | | |
| OU | OU-1.4 | └ Valid で、値は空・鍵だけ | | | | | | | | | | | | | | | | ◯ | | | | |
| OU | OU-1.5 | └ Valid | | | | | | | | | | | | | | | | | | ◯ | | |
| OU | OU-2 | **[誤り]** | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ REQUIRED（DB 由来の必須も含む） | | ◯ | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ NOT_ALLOWED で、DSL にあるカラムは名前を返す | | | | ◯ | ◯ | | | | | | | | | | | | | | | ◯ |
| OU | OU-2.3 | └ NOT_ALLOWED で、DSL に無い名前は field を空にする | | | | ◯ | | ◯ | ◯ | ◯ | ◯ | | | | | | | | | | | |
| OU | OU-2.4 | └ NOT_NULL | | | | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.5 | └ NO_CHANGE（field は空） | | | | | | | | | | | | | | ◯ | | | | | | |
| OU | OU-2.6 | └ KEY_MISMATCH（欠けた主キーと、field の空の知らない名前） | | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-2.7 | └ カラムごとに最初の誤りだけを、すべてのカラムについて集める | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-2.8 | └ INVALID_VALUE | | | | | | | | | | | | | | | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `WriteRequestValidatorTest#validCreate` [Unit]
- C02: `WriteRequestValidatorTest#requiredOnCreate`（作成） [Unit]
- C03: `WriteRequestValidatorTest#requiredOnCreate`（更新で null） [Unit]
- C04: `WriteRequestValidatorTest#notAllowed`（作成） [Unit]
- C05: `WriteRequestValidatorTest#notAllowed`（更新で主キー） [Unit]
- C06〜C09: `WriteRequestValidatorTest#unknownNameIsNotEchoed`（長い名前・おかしな名前 × 作成・更新） [Unit]
- C11〜C14: `WriteRequestValidatorTest#nulls`（assert ごと） [Unit]
- C15〜C17: `WriteRequestValidatorTest#updateKeyAndNoChange`（値なし・違う鍵・削除） [Unit]
- C18: `WriteRequestValidatorTest#firstErrorPerColumn` [Unit]
- C19・C20: `WriteRequestValidatorTest#keyLength` [Unit]
- C21: `WriteRequestValidatorPropertyTest#notWritableAlwaysRejected` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C10（作成で書けないカラムを送ると名前つきの NOT_ALLOWED。残す側は C04）。C04 も同じ書けないカラムを作成で送り、同じ枝で名前つきの NOT_ALLOWED を `containsExactly` で言い切る。
- 残した（まとめない）: C21（性質）は C04 の「書けないカラムは NOT_ALLOWED」を値を問わず覆う。性質ベースのテストのため「まとめる候補」。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C02 と「WriteRequestValidator（作成の必須の参照の空の誤りの保留: Hold）」の C11（6引数の作成で必須が無い → REQUIRED）。C11 は保留の引数が無い前の形でも保留しないことを確かめる意図で、C02 と近い組。まとめる候補。段4の理由: C11 は保留の引数が無い前の形でも保留しないことの守りで、C02 と意図が違う。1つにすると流れるケースの数が減り、依頼で個別に挙げた「完全に含まれる」テストでもない。

---

### WriteRequestValidator（値の型・長さ・桁・範囲・パターン）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-0 | **[前提]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-0.1 | └ UPDATE で1カラムだけ送る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1 | **[文字列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ DSL の上限ちょうど | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ DSL の上限+1 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ DSL の上限ちょうど（サロゲートペア） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 10,000 文字（長さの無い型） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 10,001 文字（長さの無い型） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ DSL の下限-1 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 下限のあるカラムに空文字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ ランダムな上限（1〜40）とランダムな文字列（0〜50 文字） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[小数（precision 5・scale 2、範囲 0〜999.99）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 上限ちょうど |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 末尾の 0 だけで scale を超える |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ scale を超える |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 整数部が桁を超える（末尾の 0 つき） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ DSL の下限より小さい |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 指数表記 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ ランダムな precision・scale・値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[整数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ INTEGER の最大 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ INTEGER の範囲外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ BIGINT の最小 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ BIGINT の範囲外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 小数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 空文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[選択肢・真偽・日付]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 選択肢に無い値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 真偽でない値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ `false` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 存在しない日付 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[日時]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 小数秒の桁 0 の型に小数秒なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 小数秒の桁 0 の型に1桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-5.3 | └ 小数秒の桁 6 の型に6桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ 小数秒の桁 6 の型に7桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ 時差つきの型に、時差なし・Z・+09:00 の同じ時点 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-6 | **[パターン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-6.1 | └ 一致する値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-6.2 | └ 一致しない値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-6.3 | └ 空文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-6.4 | └ 重い式と重い値（進む時計） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[受け付ける]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Valid（値を型で読む） | ◯ |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 同じ時点の UTC の値になる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 長さ・桁の内なら Valid、外なら Valid でない（性質） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ TOO_LONG |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ TOO_SHORT |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ TOO_MANY_DIGITS |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ OUT_OF_RANGE |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ INVALID_VALUE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ NOT_A_CHOICE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ PATTERN_MISMATCH と DSL の誤りの文言 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ PATTERN_TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01〜C07: `WriteRequestValidatorTest#stringLength`（assert ごと。IN-1.1〜IN-1.7 の順） [Unit]
- C08〜C11・C13・C14: `WriteRequestValidatorTest#decimalDigitsAndRange`（assert ごと。IN-2.1〜IN-2.4・IN-2.6・IN-2.7 の順） [Unit]
- C15〜C20: `WriteRequestValidatorTest#integerRange`（assert ごと。IN-3.1〜IN-3.6 の順） [Unit]
- C21〜C24: `WriteRequestValidatorTest#choicesBooleansAndDates`（assert ごと） [Unit]
- C25〜C28: `WriteRequestValidatorTest#fractionalSeconds`（assert ごと） [Unit]
- C29: `WriteRequestValidatorTest#timeZoneForms` [Unit]
- C30〜C33: `WriteRequestValidatorTest#patterns`（一致・不一致・空・重い式） [Unit]
- C34: `WriteRequestValidatorPropertyTest#lengthLimits` [Prop]
- C35: `WriteRequestValidatorPropertyTest#decimalDigits` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01・C02 と C34（性質。上限の内外）、C10・C11 と C35（性質。桁の内外）。性質ベースのテストのため、具体例の側を「まとめる候補」とする。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 消した: C12（整数部が桁を超える、小数部あり。残す側は C11）。どちらも `tooManyDigits` の「整数部が p−s を超える」の同じ枝。末尾の 0 を外すと scale が負になる C11 の方が壊れやすい所を突くため、C11 を残した。
- 残した（まとめない）: C02・C06・C08・C10・C21 は「定義の検証の材料とサーバーの検証の境界の一致」の表の C01・C02・C03・C05・C08 と同じ判定（長さ・下限・上限・桁・選択肢）を、別の観点（定義の項目の値と一致するか）から確かめる。どちらも Unit で、まとめる候補。段4の理由: 観点（定義の項目の値と一致するか）が違う別のクラスのテストで、どちらも他方に含まれない。
- 残した（まとめない）: C33（重い式で PATTERN_TIMEOUT）は「DeadlinePatternMatcher」の表の C07（同じ式・同じ進む時計で TIMEOUT）と、検証の関数を通すかどうかだけが違う。C33 は誤りの理由への写しを確かめる点で残す価値がある。「DeadlinePatternMatcher」の C12（100 カラムで PATTERN_TIMEOUT）とも OU-2.8 が重なる。まとめる候補。段4の理由: C33 は誤りの理由への写しを、DeadlinePatternMatcher の表の列は照合の部品そのものを確かめる。入口が違い、どちらも他方に含まれない。

---

### WriteRequestValidator（作成の必須の参照の空の誤りの保留: Hold）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作と呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ CREATE で保留の引数あり | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ UPDATE で保留の引数あり |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ CREATE で保留の引数なし（6引数の前の形） |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[保留するカラムの値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 必須の文字列のカラムが無い | ◯ |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ 必須の文字列のカラムが null |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 必須の文字列のカラムが空文字 |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 整数のカラムが空文字 |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ NOT NULL のカラムが null |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 整数のカラムに読めない空でない値 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ 必須でない NOT NULL の文字列のカラムが空文字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.8 | └ ランダム（空・null・読める値・読めない値） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[ほかの誤りと捨てる印]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ ほかのカラムの誤りなし | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-3.2 | └ ほかのカラムの誤りあり、保留の一部に捨てる印（参照できない） |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ ほかのカラムの誤りあり、捨てる印なし（参照できる） |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Valid で、保留の誤り REQUIRED を持つ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Valid で、保留の誤り INVALID_VALUE を持つ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Valid で、保留の誤り NOT_NULL を持つ |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ Valid で、保留なし・値は空文字 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ Invalid（保留せず INVALID_VALUE） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ Invalid で、捨てる印の保留は消え、捨てない保留（空の整数の INVALID_VALUE）とほかの誤りは元の位置のまま |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ Invalid で、参照できる保留は REQUIRED として後ろに並ぶ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ Invalid で REQUIRED（保留しない） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.9 | └ 保留したカラムの誤りだけが動き、ほかのカラムの誤りは変わらない |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `WriteRequestValidatorTest#holdsEmptyRequired`（無い・null・空文字の各場合） [Unit]
- C04〜C06: `WriteRequestValidatorTest#holdsOnlyEmptyErrors`（空の整数・NOT NULL に null・読めない値） [Unit]
- C07: `WriteRequestValidatorTest#emptyStringIsAValue` [Unit]
- C08: `WriteRequestValidatorTest#otherErrorsDropNoPermissionHolds` [Unit]
- C09: `WriteRequestValidatorTest#otherErrorsKeepAvailableHolds` [Unit]
- C10: `WriteRequestValidatorTest#updateAndOldFormHoldNothing`（更新） [Unit]
- C11: `WriteRequestValidatorTest#updateAndOldFormHoldNothing`（6引数の作成） [Unit]
- C12: `WriteRequestValidatorPropertyTest#holdMovesOnlyHeldColumn` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C12（性質）は C04〜C06・C08 の「保留したカラムの誤りだけが動く」を覆う。性質ベースのテストのため、具体例の側を「まとめる候補」とする。具体例は保留の後の誤りの位置・理由まで言い切る点で、性質より強い。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C11 は「WriteRequestValidator（書けるカラム・必須・鍵・誤りのまとめ）」の C02 と近い組（作成で必須の name が無い → REQUIRED。C02 は手で付けた必須のカラムも空にし、誤りは2件）。どちらも6引数の前の形で、C11 は「保留の引数が無ければ保留しない」守りとして意図されているが、C02 が同じ経路を通るため、まとめる候補（まとめるなら C02 に「保留の引数なし」と明記する）。段4の理由: C11 は保留の引数が無ければ保留しない守りとして意図され、C02 と意図が違う。1つにすると流れるケースの数が減り、依頼で個別に挙げた「完全に含まれる」テストでもない。
- C01〜C03 は1つのループの3つの入力で、独立のため列を分けた。

