# 業務データ（repository）のテストの PCL

`backend/src/test/java/cherry/mastersmith/businessdata/repository/` のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

- `backend/src/test/java/cherry/mastersmith/businessdata/repository/ColumnValueCodecTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/RowDialectTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/RowSqlExecutorTest.java` [Unit]（モックの JDBC）
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/RowSqlExecutorWriteTest.java` [Unit]（モックの JDBC）
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/RowSqlFailureClassifierTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/RowWriteSqlBuilderTest.java` [Unit]
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/TemporalCellCostTest.java` [Unit]（実時間の測り）
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/TemporalCellPropertyTest.java` [Prop]
- `backend/src/test/java/cherry/mastersmith/businessdata/repository/TemporalCellsTest.java` [Unit]

## 表の目次

1. TemporalCells（整形: formatDateTime・formatDateTimeTz・formatTime・formatTimeTz・formatDate・clampDigits）
2. TemporalCells（読み取り: readDateText・readDateTimeText・readDateTimeTzText・readTimeText・raw）
3. TemporalCells（変換の費用）
4. ColumnValueCodec（型の対応: valueType）
5. ColumnValueCodec（ColumnKind: 等しさの比べと小数秒の桁）
6. ColumnValueCodec（文字を型で読む: read）
7. ColumnValueCodec（値を結び付ける: bind）
8. ColumnValueCodec（セルを読む: readCell）
9. ColumnValueCodec（長さで切る・値を文字にする: truncate・format）
10. RowDialect（SQL の部品: orderTerm・selectExpression・keyExpression・comparisonTarget・insertWithoutValues・lengthWithin・sortExpression・castToText）
11. RowDialect（判定と読み取り: readsGeneratedKeysByName・readsTemporalAsText・equalsSupported・readDateTimeTz・comparisonValue・isUnreadableSentinel）
12. RowDialect（型の名前と小数秒の桁: baseName・fractionDigits）
13. RowWriteSqlBuilder
14. RowSqlFailureClassifier.classify（読み取りの SQL の失敗の分け方）
15. RowSqlFailureClassifier.classifyWrite（書き込みの文の段の制約の違反と値の拒否）
16. RowSqlFailureClassifier.classifyWrite（競合・食い違い・時間切れ・後の段・そのほか）
17. RowSqlExecutor（一覧の読み取り: search）
18. RowSqlExecutor（詳細の読み取り: detail）
19. RowSqlExecutor（参照先の読み取り: search と ReferenceReadSpec）
20. RowSqlExecutor（書き込み: insert・update・delete）
21. RowSqlExecutor（書き込みの前後の問い: precheckUnique・inspectViolation）

## 重複候補の要約

- 表は 21 枚、列は 399 本（3巡目 層の重なりで、結合テスト（または残る単体テスト）が同じ入力と結果を確かめる単体テストを消し、7 本を外した。`CellValueTest` をクラスごと消して「CellValue」の表（1 本）を表ごと外し、`RowSqlExecutorTest` の 3 件と `RowSqlExecutorWriteTest` の 3 件の 6 本を外した。調べの報告で消す区分だったもののうち、同じ結果を表明する結合テストが無いメソッドは残し、各表の変換メモに「残した（3巡目 層の重なり）」と理由を書いた。前は 22 枚・406 本。3巡目 伏せ字で、本体の型ごとの toString の上書きを外したため、CellValue の表から文字列の形の2本を外し、readCell の C13・書き込みの C01 の文字列の形の表明を消した。前は 408 本。段3で 5 本を外し、1 本を足した。もとは 412 本）。変換メモの「重複候補」の記載は約 48 件で、そのうち同じ層で同じ組として「消す候補」にしたものは 5 組（ほかに、引数に依らない assert の繰り返し1件と、ベンダーのコードの扱いが [要確認] の1組）。段3で 6 件を消し、[要確認] の1組を残した。残りは「まとめる候補」で、多くは `RowSqlExecutor`・`ColumnValueCodec`・`RowWriteSqlBuilder` が、`RowDialect`・`TemporalCells`・`RowSqlFailureClassifier` の判定を通す配線の確かめと、下の部品のテストとの重なり。
- 「消す候補」の扱い（段3）:
  1. 消した: `ColumnValueCodecTest#truncation` の CellValue.Text の toString（残す側は `CellValueTest#textHidesText`。3巡目 伏せ字で残す側も消した）
  2. 消した: `ColumnValueCodecTest#mysqlRawAndUnreadable` の MySQL の DECIMAL の数の形の例外（残す側は `#uncheckedFailuresAreResults`）
  3. 消した: `ColumnValueCodecTest#readNumbers` の `int` で `4294967295`（残す側は `#unsignedFreeNamesKeepTheFormerRange` の `int` の行）
  4. 消した: `RowDialectTest#comparisonValue` の最後の comparisonTarget（残す側は `#comparisonTarget`）
  5. 消した: `ColumnValueCodecTest#readBooleanAsInteger` の -1（5 を残した）
  6. 消した: `ColumnValueCodecTest#unsignedFreeNamesKeepTheFormerRange` の毎行の `bigint` の最小の assert（1回だけ `#readNumbers` に移した）
  7. 残した: `RowSqlFailureClassifierTest#writeTable` の MySQL の `22001` の4行（本体はベンダーのコードを先に見て、表の要素ごとに分けるため）
- 段4の扱い: 「まとめる候補」はすべて残した（まとめない）。多くは `RowSqlExecutor`・`ColumnValueCodec`・`RowWriteSqlBuilder` が下の部品の判定を通す配線の確かめ（入口が違い、どちらも他方に含まれない）で、ほかは1つのメソッドの中の表明のまとまり（`@ParameterizedTest` にするとケースの数が変わる）、既に `@CsvSource` の組の行、性質ベースのテストと具体例の重なり、SQL インジェクションの守り。理由は各表の変換メモに「段4の理由」として書いた。
- 層をまたぐ重なり: このファイルの対象はすべて単体テスト（[Unit]・[Prop]。RowSqlExecutor はモックの JDBC）で、対象DB の結合テスト（[IT-TC]）との重なりは対象の外。

---

### TemporalCells（整形: formatDateTime・formatDateTimeTz・formatTime・formatTimeTz・formatDate・clampDigits）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[整形の関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 4種（日時・時差つきの日時・時刻・時差つきの時刻）すべて | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ formatDateTime |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ formatDateTimeTz |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ formatTimeTz |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ formatDate |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ clampDigits |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2 | **[小数秒の桁の指定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 0 | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 3 |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.3 | └ 6 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ null（値は小数秒あり） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ null（値は小数秒なし） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 範囲より大きい（9・7） |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 負（-3・-1） |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 値の桁より少ない（6桁の値に 3） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ ランダム（0〜6） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 末尾に 0 のある小数秒 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 分の端数のある時差（+05:45・-03:30） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 日付 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ ランダムな日時（マイクロ秒まで） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4 | **[JVM の既定のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 途中で変える |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.2 | └ ランダムな地域に変える |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[整形の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 決めた桁で末尾の 0 を保ち、桁 0 は小数秒なし | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 桁を決めず、値の小数秒のまま |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 小数秒なし |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 桁を 0〜6 に収める |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 丸めずに切り捨てる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 時差をそのまま出す |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ ISO の日付 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.8 | └ 既定のタイムゾーンを変えても同じ文字 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-1.9 | └ 読み直すと同じ時点（往復） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.10 | └ 小数秒がちょうど指定の桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `TemporalCellsTest#fixedDigits`（桁 0・3・6 の行。1行で4つの関数を確かめる） [Unit]
- C04〜C08: `TemporalCellsTest#freeAndClamped`（formatDateTime の assert ごと） [Unit]
- C09: `TemporalCellsTest#freeAndClamped`（clampDigits の2つの assert） [Unit]
- C10・C11: `TemporalCellsTest#minuteOffsets`（+05:45・-03:30） [Unit]
- C12: `TemporalCellsTest#readableText`（formatDate の assert） [Unit]
- C13: `TemporalCellsTest#defaultZoneIsNotUsed`（整形の部分） [Unit]
- C14: `TemporalCellPropertyTest#roundTrip` [Prop]
- C15: `TemporalCellPropertyTest#defaultZoneDoesNotChangeValues` [Prop]
- C16: `TemporalCellPropertyTest#digitsAreKept` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C03 の formatDateTime の部分と C16（性質。小数秒がちょうど指定の桁）。性質ベースのテストのため、C01〜C03 を「まとめる候補」とする。C01〜C03 は時差つき・時刻の関数も同時に確かめ、C16 は formatDateTime だけ。段4の理由: 性質ベースのテストは決まり（team.md の Testing Posture）で必要で、具体例は出力・理由を言い切る。どちらも他方に含まれず、性質と具体例の別の形のテストのため、共通の決まりのまとめ方（データだけが違う同じ形のテスト）に当たらない。
- 残した（まとめない）: C06・C07 と C09 は、桁を収める動き（OU-1.4）を整形を通すか clampDigits を直に呼ぶかで確かめる。同じ層で、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 残した（まとめない）: C10 と C11 は時差の符号だけが違う同じ区分。まとめる候補（符号の違いを確かめる意図なら残す）。段4の理由: 1つのメソッドの中の表明のまとまりで、`@ParameterizedTest` にすると流れるケースの数が変わる（共通の決まりで、ケースの数は前と同じにする）。時差の符号の違いを確かめる意図もある。
- C13（時差つきの日時）と C15（時差なしの日時）は、既定のタイムゾーンによらない点は同じだが関数が違う。重複ではない。

---

### TemporalCells（読み取り: readDateText・readDateTimeText・readDateTimeTzText・readTimeText・raw）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み取りの関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ readDateText | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ readDateTimeText |  | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ readDateTimeTzText |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-1.4 | └ readTimeText |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ raw |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 4つの読み取りの関数すべて |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[DB が送った文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 0 の日付・日時（`0000-00-00` の形） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 24 時間を超える時刻 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 負の時刻 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 日時でない文字 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ null |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ カラムの桁より多い小数秒 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ 小数秒なしでカラムの桁 6 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.8 | └ 小数秒1桁（時差つき） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.9 | └ 桁を決めない時刻 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.10 | └ うるう日 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.11 | └ ランダムな文字（最大 40 文字）と桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[JVM の既定のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 途中で変える |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[セルの値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Raw（送られた文字のまま） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Text の null（NULL のまま） |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Text で、カラムの桁で整形（文字の長さによらない） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.4 | └ Text で、値のまま |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.5 | └ 時差なしの日時は UTC（+00:00）として整形し、既定のタイムゾーンによらない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-1.6 | └ 例外を外に出さず Text か Raw、Raw は元の文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C09: `TemporalCellsTest#unreadableText`（assert ごと） [Unit]
- C10〜C14: `TemporalCellsTest#readableText`（読み取りの assert ごと） [Unit]
- C15: `TemporalCellsTest#defaultZoneIsNotUsed`（読み取りの部分） [Unit]
- C16: `TemporalCellPropertyTest#noExceptionEscapes` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C12 と C15 は、時差なしの文字を UTC として読む点（OU-1.5）が重なる。C15 の価値は既定のタイムゾーンを変えても同じことにあり、残す。まとめる候補。段4の理由: C15 は既定のタイムゾーンを変えても同じことを確かめ、C12 に含まれない。
- C16（性質）は「読めない文字は Raw のまま」を確かめるが、どの文字が読めないかは言わないため、C01〜C06 の具体例（0 の日付・24 時間を超える時刻など）は覆えない。重複ではない。

---

### TemporalCells（変換の費用）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[1万個のセル（暖機の後に5回）]** |  |  |
| IN | IN-1.1 | └ 整形と読み取りを混ぜる（日時・時差つき・時刻・時差つきの時刻・読める文字・0 の日時、桁 0・3・6） | ◯ |  |
| IN | IN-1.2 | └ すべて読めない文字（例外を受ける経路を含む） |  | ◯ |
| OU | OU-1 | **[実時間]** |  |  |
| OU | OU-1.1 | └ 中央値が合計 500 ms 以内で、1つあたり 0.05 ms 以内 | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `TemporalCellCostTest#mixedCells` [Unit] — 実時間の測り
- C02: `TemporalCellCostTest#allUnreadableCells` [Unit] — 実時間の測り

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（入力の組が違う）。
- 実時間の線の安定性はテストのコードからは言い切れない。[要確認: CI での揺れ]

---

### ColumnValueCodec（型の対応: valueType）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ MYSQL | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ MARIADB |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ POSTGRESQL |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.4 | └ 分からない（Optional.empty） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2 | **[DSL の型の名前と部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `tinyint(1)` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ `tinyint` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `bit(1)` |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ `bit(8)` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ `geometry` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ `point` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ `timestamp` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ `datetime` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ `year` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ `int unsigned` |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ BIGINT（大文字） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ `decimal(38,10)` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ `longblob` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.14 | └ `enum` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.15 | └ `timestamptz` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.16 | └ `timetz` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.17 | └ `bool` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.18 | └ `bit` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.19 | └ `bytea` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.20 | └ `bpchar` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.21 | └ `int8` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.22 | └ `uuid` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.23 | └ tinyint と CHECKBOX の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.24 | └ bit で precision 1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.25 | └ bit で precision 16 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.26 | └ timestamp（DB で型が違う） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.27 | └ `varchar` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.28 | └ `timestamp(3) with time zone` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.29 | └ `time(3) with time zone` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.30 | └ `timestamp(3) without time zone` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[ValueType]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ BOOLEAN | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ INTEGER |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ BIG_INTEGER |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ DECIMAL |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ STRING |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ DATETIME |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.7 | └ DATETIME_TZ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ TIME_TZ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ BINARY |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.10 | └ OTHER |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01〜C24: `ColumnValueCodecTest#typeMapping`（`@CsvSource` の24行の順） [Unit]
- C25〜C30: `ColumnValueCodecTest#generatedDslAndUnknownProduct`（valueType の assert ごと） [Unit]
- C31〜C33: `ColumnValueCodecTest#zonedTypeNamesAndFormat`（valueType の assert ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10（`int unsigned` → INTEGER）は、`readUnsignedIntegers` の読み取りの確かめ（「ColumnValueCodec（文字を型で読む: read）」の表）とは関数が違い、重複ではない。
- 重複候補: C07（MySQL の `timestamp` → DATETIME_TZ）・C16（PostgreSQL の `timestamp` → DATETIME）と C29（DB が分からない `timestamp` → OTHER）は同じ型の名前で DB が違う組で、どれも別の価値がある。
- C25〜C30 は1つのメソッドの中の独立の入力のため、列を分けた。

---

### ColumnValueCodec（ColumnKind: 等しさの比べと小数秒の桁）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の種類]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ MYSQL | ◯ |  |  | ◯ | ◯ |  |  |  |  | ◯ |
| IN | IN-1.2 | └ MARIADB |  | ◯ |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ POSTGRESQL |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.4 | └ 分からない |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[DSL の型]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `json` | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 日時・時刻の型で桁の明示なし（`timestamptz`・`datetime`・`time`） |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 型の名前に桁（`datetime(3)`・`timestamptz(3)`） |  |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-2.4 | └ DSL の precision に桁（6・0） |  |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-2.5 | └ `date` |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[ColumnKind]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 等しさの比べができない | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 等しさの比べができる |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 小数秒の桁が null（確かめない） |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ 小数秒の桁が明示の値（0 を含む） |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `ColumnValueCodecTest#generatedDslAndUnknownProduct`（json の equalsSupported） [Unit]
- C03〜C08: `ColumnValueCodecTest#fractionDigits`（assert ごと） [Unit]
- C09・C10: `ColumnValueCodecTest#explicitPrecisionIsChecked`（assert ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03・C04・C07（桁の明示が無ければ null）は同じ区分を DB の種類を変えて確かめる。同じ層で、まとめる候補（DB ごとに型の名前の読み方が違うなら残す価値がある）。段4の理由: 1つのメソッドの中の表明のまとまりで、`@ParameterizedTest` にすると流れるケースの数が変わる（共通の決まりで、ケースの数は前と同じにする）。型の名前の読み方は DB ごとに違う。
- 残した（まとめない）: C05（MySQL の `datetime(3)`）と C09（PostgreSQL の `timestamptz(3)`）は「型の名前の桁」の同じ区分で DB が違う。まとめる候補。段4の理由: 製品ごとに型の名前の読み方が違い、C05 と C09 は別のメソッドの別の製品の入力で、どちらも他方に含まれない。

---

### ColumnValueCodec（文字を型で読む: read）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 | C36 | C37 | C38 | C39 | C40 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値の型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ INTEGER | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ BIG_INTEGER |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ DECIMAL |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ BOOLEAN |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ DATETIME_TZ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ TIME_TZ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ DATE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.8 | └ TIME |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.9 | └ STRING |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[DSL の型の名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 符号なしの指定の無い整数の名前（`int`・`smallint`・`tinyint`・`mediumint`・`int(11)`） | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ `int4` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ unsigned 付きの整数の名前（大文字・桁・空白の違いを含む） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ `bigint` |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.5 | └ `int8`（PostgreSQL） |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ `bigint unsigned`・`bigint(20) unsigned` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ そのほか（`numeric`・`bool`・`timestamptz`・`timetz`・`date`・`time`・`varchar`） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3 | **[文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 型の最大ちょうど |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 型の最大+1 | ◯ | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 型の最小ちょうど |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.4 | └ 型の最小-1 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 負の数（符号なしの型） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 指数表記 |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 型を大きく超える桁 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ とても長い桁の小数（38 桁・1,000 桁） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.10 | └ NaN |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ 大文字の `TRUE` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.12 | └ `false` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.13 | └ 時差なしの日時・時刻 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.14 | └ `Z` つきの日時 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.15 | └ +09:00 つきの日時・時刻 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.16 | └ 存在しない日付 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.17 | └ 0 詰めの無い日付 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.18 | └ 25 時 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.19 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[codec.read の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 読める（値を型で、桁を失わずに持つ） |  |  |  |  | ◯ |  | ◯ |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1.2 | └ 時差なし・Z・+09:00 は UTC の同じ時点 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 時差つきの時刻は時差のまま、時差なしは UTC |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空（読めない） | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C02〜C15: `ColumnValueCodecTest#readNumbers`（assert ごと） [Unit]
- C16〜C22: `ColumnValueCodecTest#readUnsignedIntegers`（`@CsvSource` の7行。1行の4つの assert（最大・0・最大+1・負）は型ごとの範囲の両端の一組として1列にまとめた） [Unit]
- C23: `ColumnValueCodecTest#readUnsignedBigInteger`（`bigint unsigned` の4つの assert） [Unit]
- C24: `ColumnValueCodecTest#readUnsignedBigInteger`（`bigint(20) unsigned` の負） [Unit]
- C25〜C29: `ColumnValueCodecTest#unsignedFreeNamesKeepTheFormerRange`（`@CsvSource` の5行。1行の4つの範囲の assert を1列にまとめた） [Unit]
- C30〜C38: `ColumnValueCodecTest#readZoned`（assert ごと） [Unit]
- C39: `ColumnValueCodecTest#uncheckedFailuresAreResults`（1,000 桁の小数の読み取り） [Unit]
- C40: `ColumnValueCodecTest#readNumbers`（`bigint` の最小。段3で C25〜C29 の毎行の assert から移した） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01（`int` で `4294967295` を読める。残す側は C28）。C28 の `int` の行が同じ型の名前・同じ値を同じ枝で読み、値まで確かめる。
- 消した: C25〜C29 の毎行にあった `bigint` の最小（`-9223372036854775808`）を読める assert（引数に依らず5回同じ入力）。1回だけ `readNumbers` に移し、C40 とした。C10（`int8` の最小）とは型の名前が違うため、C40 は残した。
- 残した（まとめない）: C11（38 桁の小数を桁を失わずに読む）と C39（1,000 桁の小数を読める）は同じ区分（長い桁の小数）。C39 は桁の多さで例外にならないことの確かめで、まとめる候補。段4の理由: C39 は桁の多さで例外にならないことの確かめで、C11 に含まれない。
- 残した（まとめない）: C30〜C32（時差なし・Z・+09:00 は UTC の同じ時点）は、domain の `WriteRequestValidatorTest#timeZoneForms`（`docs/pcl/backend/businessdata-domain.md` の「WriteRequestValidator（値の型・長さ・桁・範囲・パターン）」の C29）と同じ組を、検証の関数を通すか直に読むかで確かめる。層は同じ Unit で、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。

---

### ColumnValueCodec（値を結び付ける: bind）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ PostgreSQL | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ MySQL |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-2 | **[値の型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ STRING | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ INTEGER |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ BIG_INTEGER |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ DECIMAL |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ BOOLEAN |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ DATE |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ OTHER |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.8 | └ DATETIME_TZ |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.9 | └ TIME_TZ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 値あり（文字列は SQL の記号を含む） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |
| IN | IN-3.2 | └ NULL |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-1 | **[PreparedStatement に呼ぶセッター]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ setString | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ setLong |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ setBigDecimal |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ setBoolean |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ setObject（値の型のまま） |  |  |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-1.6 | └ setObject（Types.OTHER） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ setObject（UTC の LocalDateTime に直す） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.8 | └ setNull（Types.BIGINT） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.9 | └ setNull（Types.TIMESTAMP_WITH_TIMEZONE） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C10: `ColumnValueCodecTest#bindSetters`（`verify` ごと） [Unit]
- C11〜C13: `ColumnValueCodecTest#bindForWrite`（`verify` ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10（INTEGER の NULL は BIGINT の型で setNull）と C13（DATETIME_TZ の NULL は TIMESTAMP_WITH_TIMEZONE で setNull）は、値の型が違う別の組。
- C08（PostgreSQL の DATETIME_TZ）と C12（TIME_TZ）は、どちらも setObject で値の型のまま渡す点が同じ区分。値の型が違うため残す。

---

### ColumnValueCodec（セルを読む: readCell）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ PostgreSQL | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ MySQL |  |  | ◯ | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ MariaDB |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[値の型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DECIMAL | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ DATETIME_TZ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.3 | └ DATETIME |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.4 | └ TIME_TZ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ TIME |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ BOOLEAN |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ DATE |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[ドライバーの値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ ドライバーが型の値を返す |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ ドライバーが +09:00 の時点を返す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ ドライバーが小数秒つきの日時の文字を返す |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 指数表記の小数（1E+3） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ NULL |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.6 | └ 整数 0 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 整数 1 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 0・1 以外の整数（5） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 型の値の取り出しで例外（日時の例外）、文字は 0 の日付 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 小数の取り出しで数の形の例外 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ 文字が 0 の日付・日時 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.12 | └ 文字が 24 時間を超える時刻・負の時刻 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.13 | └ 番兵（infinity・-infinity・24:00:00・最大の時差） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.14 | └ 番兵に近い正しい値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.15 | └ 小数秒 .12 の日時 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-4 | **[桁]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ カラムの桁を渡さない（長さの上限だけ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ カラムの桁が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.3 | └ カラムの桁 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4.4 | └ カラムの桁 3 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| IN | IN-4.5 | └ カラムの桁 6 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-5 | **[JVM の既定のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ UTC でない地域に変える | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[セルの値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Text で、桁を失わない普通の表記 | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Text で、時点は UTC の +00:00 |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ Text で、小数秒は値のまま（桁を決めない） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ Text で、時差は DB の値のまま |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ Text で、小数秒をカラムの桁にそろえる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |
| OU | OU-1.6 | └ Text の false |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ Text の true |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ Text の null |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.9 | └ Raw（DB の文字のまま、そのセルだけ） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.10 | └ Unreadable（例外のクラスの名前） |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01〜C07: `ColumnValueCodecTest#readCells`（assert ごと。JVM の既定のタイムゾーンを変えた中で読む） [Unit]
- C08〜C10・C12: `ColumnValueCodecTest#readBooleanAsInteger`（assert ごと） [Unit]
- C13〜C17: `ColumnValueCodecTest#uncheckedFailuresAreResults`（readCell の assert ごと） [Unit]
- C18〜C23: `ColumnValueCodecTest#postgresSentinelsAreRaw`（assert ごと） [Unit]
- C24〜C28: `ColumnValueCodecTest#digitsFixTheFraction`（assert ごと） [Unit]
- C29〜C31: `ColumnValueCodecTest#mysqlRawAndUnreadable`（assert ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C32（MySQL の DECIMAL で小数の取り出しが数の形の例外 → Unreadable。残す側は C14）。C14 も MySQL の方言で DECIMAL を読み、同じ `catch` の枝で例外のクラスの名前まで言い切る。桁の引数（null）は DECIMAL の枝では使わない。テストの説明から「数は読めない」を外した。
- 消した: C11（-1 は Unreadable。残す側は C10 の 5）。`readBooleanAsInteger` は `value != 0L && value != 1L` の1つの枝で負の数を別に扱わない。
- 残した（まとめない）: C24〜C27（桁 0・3・6・null で小数秒をそろえる）は、`TemporalCells` の整形の表（「TemporalCells（整形: …）」の C01〜C04）と同じ組を、readCell を通して確かめる。readCell が桁を渡す配線の確かめとして価値があり、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 残した（まとめない）: C29・C30（MySQL の読めない日時の文字は Raw）と C15・C16（MariaDB）は、`TemporalCells` の読み取りの表（C02・C04・C05）と同じ文字の組を、方言を通して確かめる。まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 消した（3巡目 伏せ字）: C13 の toString の確かめ（読めない日付の Raw の文字列に値が出ない。もとの OU-1.11）。本体の型ごとの toString の上書きを外したため、表明を消した。もとは「CellValue」の表の C01（Raw の伏せ字）と同じ組で、そちらも消した。C13 は Raw（OU-1.9）の確かめが残る。「CellValue」の表は、3巡目 層の重なりで表ごと外した（`CellValueTest` を消した）。
- 消した（3巡目 層の重なり）: `CellValueTest#unreadableHoldsClassNameOnly`（もとの「CellValue」の表の C03。読めないセルの値 Unreadable が例外のクラスの名前を持ち、文字列の形にその名前が出る）は、この表の C10（`ColumnValueCodecTest#readBooleanAsInteger`。tinyint の 5 のセルが `new CellValue.Unreadable("java.lang.IllegalStateException")` と等しい）と C14（`#uncheckedFailuresAreResults`。MySQL の小数の数の形の例外が `new CellValue.Unreadable("java.lang.NumberFormatException")` と等しい）に含まれる。Unreadable は例外のクラスの名前だけを部品に持つ record で、等しさの比べがその名前を確かめ、文字列の形はその部品から自動で作られる。`CellValueTest` をクラスごと消し、「CellValue」の表を表ごと外した（ファイルの一覧と目次からも外した）。調べの報告の「同じことを確かめる側」は結合テスト（IT が同じ行を通る）だったが、同じ結果を表明する残る単体テストを根拠にした。

---

### ColumnValueCodec（長さで切る・値を文字にする: truncate・format）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ truncate（上限 100 コードポイント） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ format |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ちょうど 100 コードポイント（サロゲートペア） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 101 コードポイント（サロゲートペア） |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 空文字 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ null |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ INTEGER |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 末尾に 0 のある DECIMAL |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.8 | └ BOOLEAN |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.9 | └ DATE |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.10 | └ DATETIME |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.11 | └ +09:00 の DATETIME_TZ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.12 | └ +09:00 の TIME_TZ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ そのまま、切った印なし | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 100 コードポイントに切り、切った印あり |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ Text の null |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 読み取りと同じ文字（数・真偽・ISO の日付と日時） |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.6 | └ scale を保つ |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ UTC の +00:00 に直す |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ 時差を保つ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.9 | └ null |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01〜C04: `ColumnValueCodecTest#truncation`（assert ごと） [Unit]
- C06〜C12: `ColumnValueCodecTest#formatTypedValues`（assert ごと） [Unit]
- C13: `ColumnValueCodecTest#zonedTypeNamesAndFormat`（format の assert） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05（CellValue.Text の toString が値を出さない。残す側は「CellValue」の表の C02、`CellValueTest#textHidesText`）。同じ record の toString を確かめる。3巡目 伏せ字で、残す側の C02 も消した（本体の型ごとの toString の上書きを外したため）。「CellValue」の表は、3巡目 層の重なりで表ごと外した（`CellValueTest` を消した）。

---

### RowDialect（SQL の部品: orderTerm・selectExpression・keyExpression・comparisonTarget・insertWithoutValues・lengthWithin・sortExpression・castToText）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ orderTerm | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ selectExpression |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ keyExpression |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ comparisonTarget |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ insertWithoutValues |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ lengthWithin |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ sortExpression |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.8 | └ castToText |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ MySQL |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.3 | └ MariaDB |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 昇順 | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 降順 |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 文字列のカラム |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-3.4 | └ OTHER のカラム |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-3.5 | └ 整数のカラム |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ TIME_TZ のカラム |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ DATETIME_TZ のカラム |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ スキーマつきのテーブル |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 上限 10,000 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.10 | └ 文字列・OTHER 以外の9つの型のカラム |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.11 | └ カラムの式 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ NULLS LAST | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ NULLS FIRST |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ `IS NULL` の並べ替えを先に足す |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ SUBSTRING で上限+1 コードポイント |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 文字に CAST して SUBSTRING で上限+1 |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ カラムのまま |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.7 | └ CAST(… AS TEXT) |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.8 | └ `AT TIME ZONE 'UTC'` で比べる |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ `DEFAULT VALUES` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ `() VALUES ()` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.11 | └ `CHAR_LENGTH(…) <= 上限` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.12 | └ SUBSTRING で 100 文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.13 | └ 文字に CAST して SUBSTRING で 100 文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C01〜C04: `RowDialectTest#nullOrdering`（assert ごと） [Unit]
- C05〜C08: `RowDialectTest#selectExpressions`（assert ごと） [Unit]
- C09・C10: `RowDialectTest#keyExpressions`（assert ごと） [Unit]
- C11〜C13: `RowDialectTest#comparisonTarget`（assert ごと） [Unit]
- C14〜C16: `RowDialectTest#writeForms`（insertWithoutValues の assert ごと） [Unit]
- C17〜C19: `RowDialectTest#lengthWithin`（`@EnumSource` の MYSQL・MARIADB・POSTGRESQL） [Unit]
- C20〜C23: `RowDialectTest#sortExpression`（文字列・OTHER の assert ごと） [Unit]
- C24: `RowDialectTest#sortExpression`（9つの型 × 3つの方言のループ。同じ期待のため1列にまとめた） [Unit]
- C25: `RowDialectTest#baseName`（castToText の assert） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C26（`comparisonValue` の中の PostgreSQL の TIME_TZ の comparisonTarget。残す側は C11）。カラムの式の文字が違うだけで、同じ方言の同じ枝。
- 残した（まとめない）: C10（PostgreSQL の OTHER の鍵は CAST(… AS TEXT)）と C25（castToText）は同じ結果の形を確かめる。C10 は鍵の式が castToText を使うことの確かめで、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 残した（まとめない）: C15 と C16（MySQL と MariaDB の `() VALUES ()`）、C17〜C19（3つの方言で同じ CHAR_LENGTH）は、方言ごとに同じ期待。方言ごとに実装が分かれるなら残す価値がある。まとめる候補。段4の理由: 方言ごとの期待の表明（C15・C16 は1つのメソッドの中、C17〜C19 は既に `@EnumSource` の組）で、まとめると流れるケースの数か確かめる DB の組が減る。

---

### RowDialect（判定と読み取り: readsGeneratedKeysByName・readsTemporalAsText・equalsSupported・readDateTimeTz・comparisonValue・isUnreadableSentinel）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ readsGeneratedKeysByName | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ readsTemporalAsText |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ equalsSupported |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ readDateTimeTz |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ comparisonValue |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.6 | └ isUnreadableSentinel |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ MySQL |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.3 | └ MariaDB |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 分からない（Optional.empty） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ （引数なし） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `JSON`（大文字） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ `jsonb` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ `polygon` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ `json` |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ `uuid` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ +09:00 の時点（PostgreSQL は型で、MySQL は文字で返る） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ NULL（ドライバーが何も返さない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ +09:00 の TIME_TZ の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |
| IN | IN-3.10 | └ 文字列の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.11 | └ 番兵（各日時型の MAX・MIN） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-3.12 | └ 番兵に近い正しい値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.13 | └ 日時でない値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ true | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ false |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ UTC の時点 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ UTC に移した値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 同じ値をそのまま返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01・C02: `RowDialectTest#writeForms`（readsGeneratedKeysByName。C02 は MySQL と MariaDB の2つの assert） [Unit]
- C03・C04: `RowDialectTest#baseName`（readsTemporalAsText。C03 は MySQL と MariaDB の2つの assert） [Unit]
- C05〜C12: `RowDialectTest#equalityLists`（assert ごと） [Unit]
- C13〜C16: `RowDialectTest#readZoned`（assert ごと） [Unit]
- C17〜C20: `RowDialectTest#comparisonValue`（comparisonValue の assert ごと） [Unit]
- C21: `RowDialectTest#sentinels`（PostgreSQL の5つの番兵） [Unit]
- C22: `RowDialectTest#sentinels`（番兵に近い2つの値） [Unit]
- C23: `RowDialectTest#sentinels`（日時でない値） [Unit]
- C24: `RowDialectTest#sentinels`（MySQL） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C12（`RowDialect.equalsSupported(Optional.of(MARIADB), "json")`）は C09（`MARIADB.equalsSupported("json")`）と同じ組を静的な関数を通して確かめる。同じ層で、まとめる候補（静的な関数が方言に任せる配線の確かめとしては1件で足りる）。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 重複候補: C15 と C16（MySQL と PostgreSQL で値が無ければ null）は、方言ごとに読み方が違う（文字と型）ため残す価値がある。
- `ColumnValueCodec` の kind の json の equalsSupported（「ColumnValueCodec（ColumnKind: …）」の表の C01・C02）は、C08・C09 と同じ判定を codec を通して確かめる。まとめる候補。段4: 残した（まとめない）。入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。

---

### RowDialect（型の名前と小数秒の桁: baseName・fractionDigits）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ baseName（静的） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ fractionDigits |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| IN | IN-2.2 | └ MySQL |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.3 | └ MariaDB |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |
| IN | IN-3 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 前後の空白・大文字・長さの括弧 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 整数の型の unsigned（括弧の後ろ・空白・大文字・zerofill を含む） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 整数でない型の unsigned |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ `int(10)` |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 桁つきの with / without time zone |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 桁つきの `timestamptz`・`timetz`・`datetime` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ DATETIME・TIME で getPrecision が桁 0・3・6 に当たる値 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ getScale が 0・3・6 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3.9 | └ 日時でない型（INTEGER） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.10 | └ メタデータが null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.11 | └ メタデータが例外を投げる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 長さを落とした小文字の名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ unsigned の印を残す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ unsigned を落とす |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 時差の有無の語を残す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 桁を落とす |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ getPrecision から求めた桁 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ getScale の値 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C06: `RowDialectTest#baseName`（baseName の assert のまとまりごと。C02 は unsigned を残す4つ、C05 は with / without time zone の3つ、C06 は3つの assert をまとめた） [Unit]
- C07〜C12: `RowDialectTest#mysqlDigitsFromPrecision`（`@CsvSource` の6行） [Unit]
- C13〜C15: `RowDialectTest#scaleDigits`（`@CsvSource` の3行。1行で MariaDB と PostgreSQL の2つを確かめる） [Unit]
- C16〜C20: `RowDialectTest#digitsAreNullWhenUnknown`（assert ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C18〜C20（メタデータが例外を投げると null）は3つの方言で同じ期待。PostgreSQL・MariaDB は getScale、MySQL は getPrecision を読むため、少なくとも MySQL とどちらか1つは残す価値がある。MariaDB と PostgreSQL の片方はまとめる候補。段4の理由: 1つのメソッドの中の表明のまとまりで、`@ParameterizedTest` にすると流れるケースの数が変わる（共通の決まりで、ケースの数は前と同じにする）。PostgreSQL・MariaDB は getScale、MySQL は getPrecision を読むため、方言ごとに残す。
- 残した（まとめない）: C02（unsigned の印を残す）は、「ColumnValueCodec（文字を型で読む: read）」の C16〜C22（`INT(10) UNSIGNED`・`int  unsigned` の読み取り）と同じ名前の正規化を、読み取りの範囲を通して確かめる。まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。

---

### RowWriteSqlBuilder

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ insert | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ update |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ delete |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ uniqueProbe |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ referenceProbe |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.6 | └ missingKeyColumns |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ MySQL |  | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ MariaDB |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[送る値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 普通のカラムと、記号（引用符・セミコロン・改行）を含む名前のカラム | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 値なし |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ NULL を含む値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ TIME_TZ（+09:00）の値 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 一意の2カラム（片方 NULL）と一意でないカラム |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 一意でないカラムだけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 一意の2カラム（NULL なし） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 一意の1カラム |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 1カラムの外部キーと2カラムの外部キーをすべて |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 2カラムの外部キーの一部だけ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ 外部キーの値が NULL |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.12 | └ DSL に無い名前（記号を含む名前を含む） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-3.13 | └ 主キーを含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.14 | └ 主キーを含む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[行の鍵]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ なし（作成） | ◯ | ◯ |  |  |  | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 整数の主キー1つ |  |  | ◯ | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ TIME_TZ（+09:00）の主キー |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 複合の主キー |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[SQL]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 送ったカラムだけを、引用し（中の引用符は二重）、スキーマで修飾して並べる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ `() VALUES ()` |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 送ったカラムだけを SET し、鍵で行を指す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 鍵で行を指す DELETE |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 1つの文で、NULL でない一意のカラムごとに `SELECT 1 … LIMIT 1` を並べる |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 更新では自分の行を `NOT (鍵)` で外す（複合キーは AND でつなぐ） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ すべてそろった外部キーごとに参照先のテーブルを問う |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[バインドする値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 送った順 | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 鍵を最後に（NULL もそのまま） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 鍵の TIME_TZ を UTC に移す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ TIME_TZ の時差をそのまま |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 問いごとに値と鍵を交互に |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[そのほか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 問うたカラムの一覧（probes） |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 文を作らない（空） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ IllegalArgumentException |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-3.4 | └ 足りない主キーのカラムの一覧 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.5 | └ 足りない主キーは無い（空） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `RowWriteSqlBuilderTest#insert`（PostgreSQL の作成・MySQL の値なしの作成） [Unit]
- C03・C04: `RowWriteSqlBuilderTest#update`（MariaDB の更新・値なしの更新） [Unit]
- C05〜C07: `RowWriteSqlBuilderTest#timetzComparisonOnly`（PostgreSQL の削除・PostgreSQL の作成・MySQL の削除） [Unit]
- C08: `RowWriteSqlBuilderTest#delete` [Unit]
- C09・C10: `RowWriteSqlBuilderTest#uniqueProbeOnCreate`（一意のカラムあり・なし） [Unit]
- C11・C12: `RowWriteSqlBuilderTest#uniqueProbeExcludesTheOwnRow`（単一の鍵・複合の鍵） [Unit]
- C13〜C15: `RowWriteSqlBuilderTest#referenceProbe`（assert ごと） [Unit]
- C16〜C19: `RowWriteSqlBuilderTest#unknownNames`（4つの名前のループ） [Unit]
- C20・C21: `RowWriteSqlBuilderTest#unknownNames`（missingKeyColumns の assert ごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C16〜C19（DSL に無い名前は文を作らない）は同じ区分の4つの入力。domain の `IdentifierMatchingPropertyTest#unknownNamesAreRefused`（`docs/pcl/backend/businessdata-domain.md` の「SqlIdentifiers.quoteKnown」の C01。性質）が識別子の照合そのものを覆う。C16〜C19 は組み立ての関数が照合を通すことの配線の確かめとして1件あれば足り、まとめる候補。段4の理由: SQL インジェクションの守りの確かめで、入力を減らすと確かめる中身が減る。
- 残した（まとめない）: C02（MySQL の値なしの作成は `() VALUES ()`）は「RowDialect（SQL の部品）」の C15（insertWithoutValues）と同じ結果を、組み立ての関数を通して確かめる。まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 残した（まとめない）: C05・C07（TIME_TZ の鍵を PostgreSQL では UTC に移し、MySQL ではそのまま）は「RowDialect（判定と読み取り）」の C17・C19（comparisonValue）と同じ組。C06（作成の値は時差のまま）は組み立ての関数にしか無い確かめ。C05・C07 はまとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 重複候補: C14 と C15（一部だけの外部キー・NULL の外部キーは問わない）は区分が違い、重複ではない。

---

### RowSqlFailureClassifier.classify（読み取りの SQL の失敗の分け方）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-2 | **[段]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ BIND |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ EXECUTE | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |
| IN | IN-2.3 | └ READ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-3 | **[SQLException の SQLState / ベンダーのコード（メッセージには値を含む）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `42P01` / 0 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `42703` / 0 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ `42S02` / 1146 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ `42S22` / 1054 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ `22P02` / 0 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ `22003` / 0 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ `22007` / 0 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ `22008` / 0 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ `42883` / 0 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ `22001` / 1406 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ `22018` / 0 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.12 | └ `HY000` / 1366 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.13 | └ `HY000` / 1525 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.14 | └ `HY000` / 1105 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.15 | └ `S1009` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.16 | └ `57014` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.17 | └ `70100` / 1969 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.18 | └ `08S01` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.19 | └ `08006` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.20 | └ `08000` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.21 | └ `42000` / 1064 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4 | **[例外の形・そのほか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ SQLException（状態とコードあり） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-4.2 | └ SQLTimeoutException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.3 | └ 原因の連なりに SocketTimeoutException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.4 | └ 状態の無い外側の例外の原因に 08 の状態の接続の例外 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.5 | └ 非検査の例外（IllegalArgumentException・ArithmeticException） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-4.6 | └ 状態の無い SQLException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[理由]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ MISMATCH | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ INVALID_VALUE |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ READ_CONVERSION |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-1.5 | └ UNAVAILABLE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ UNEXPECTED |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |
| OU | OU-2 | **[診断の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 段・SQLState・ベンダーのコードを保ち、toString にメッセージの値を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ SQLState・コードは null で、例外のクラスの名前だけを持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01〜C24: `RowSqlFailureClassifierTest#table`（`@CsvSource` の24行の順） [Unit]
- C25・C26: `RowSqlFailureClassifierTest#timeoutTypes`（SQLTimeoutException・原因の SocketTimeoutException） [Unit]
- C27: `RowSqlFailureClassifierTest#connectionCause` [Unit]
- C28・C29: `RowSqlFailureClassifierTest#uncheckedExceptions`（BIND・READ） [Unit]
- C30: `RowSqlFailureClassifierTest#noState` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: `@CsvSource` の行は SQLState・コード・段の組がすべて違い、完全に同じ組は無い。ただし C21〜C23（`08S01`・`08006`・`08000` → UNAVAILABLE）は「08 の類」の同じ区分で、どの DB の値かを並べたもの。仕様の表の写しとして残す価値があり、まとめる候補にとどめる。段4の理由: 既に `@CsvSource` の組で、仕様の表の写し。行を減らすと確かめる組が減る。
- 重複候補: C12・C13（`HY000` の 1366・1525 → INVALID_VALUE）と C14（`HY000` の 1105 → UNEXPECTED）は、同じ SQLState でベンダーのコードで分かれる境界の組で、重複ではない。
- 重複候補: C26（原因の SocketTimeoutException で TIMEOUT）は、外側の状態が `08S01`（ふつうは UNAVAILABLE）でも原因が勝つことの確かめで、C21 と対になる。重複ではない。
- 失敗の値（RowQueryFailure）からメッセージを外すことは、domain の `ValueTypesTest#failureAndRules`（`docs/pcl/backend/businessdata-domain.md` の「読み取りの値の型（DefinitionId・…）」の C14）でも項目の名前で確かめている。こちらは toString の中身で確かめ、まとめる候補。段4: 残した（まとめない）。入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。漏えいの決まりの確かめでもある。

---

### RowSqlFailureClassifier.classifyWrite（書き込みの文の段の制約の違反と値の拒否）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ POSTGRESQL | ◯ |  |  | ◯ | ◯ |  |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ MYSQL |  | ◯ |  |  |  | ◯ | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.3 | └ MARIADB |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-2 | **[段]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ WRITE | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[SQLException の SQLState / ベンダーのコード（メッセージには値を含む）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `23505` / 0 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `23000` / 1062 |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ `23503` / 0 |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ `23000` / 1452 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ `23000` / 1451 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ `23502` / 0 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ `23000` / 1048 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ `HY000` / 1364 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ `22001` / 0 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ `22001` / 1406 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ `22003` / 0 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.12 | └ `22001` / 1264 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.13 | └ `23514` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.14 | └ `HY000` / 3819 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.15 | └ `23000` / 4025 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.16 | └ `22008` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.17 | └ `22001` / 1292 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.18 | └ `HY000` / 1366 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.19 | └ `22021` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.20 | └ `55000` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.21 | └ `HY000` / 1471 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.22 | └ `22P02` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.23 | └ `22007` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.24 | └ `22007` / 1525 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.25 | └ `22018` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.26 | └ `22001` / 1644 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[例外の形・そのほか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ SQLException（状態とコードあり） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 削除でない | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.3 | └ 削除 |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[理由]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ DUPLICATE | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ REFERENCE_NOT_FOUND |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NOT_NULL |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ REJECTED |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[診断の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 段・SQLState・ベンダーのコードを保ち、toString にメッセージの値を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C28: `RowSqlFailureClassifierTest#writeTable`（`@CsvSource` の1〜28行目の順） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した: C12・C14・C19・C28（MySQL の `22001` で、コード 1406・1264・1292・1644 → REJECTED）。段3で本体を読んだ。`mysqlWriteReason` は SQLState より先にベンダーのコードを見て、1406・1264・1292 は `MYSQL_REJECTED_VENDOR_CODES` の要素として、1644 はその表に無いため `MYSQL_FORMAT_STATES`（`22001`）で REJECTED になる。C28 は別の枝で、C12・C14・C19 はベンダーのコードの表のそれぞれ別の要素のため、同じ区分とは言い切れない（ほかの HY000 の 3819・1366・1471 と同じく、表の要素ごとの確かめ）。
- 残した（まとめない）: C02 と C03（MySQL と MariaDB の `23000` / 1062 → DUPLICATE）は、DB の種類だけが違う。DB ごとに表を分けているなら残す価値があり、まとめる候補。段4の理由: DB ごとの分け方の表の行で、行を減らすと確かめる組が減る。

---

### RowSqlFailureClassifier.classifyWrite（競合・食い違い・時間切れ・後の段・そのほか）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ POSTGRESQL | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ MYSQL |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.3 | └ MARIADB |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[段]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ BORROW |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ PRECHECK |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ WRITE | ◯ | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-2.4 | └ INSPECT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ ROLLBACK_TO_SAVEPOINT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ ROLLBACK |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ COMMIT |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ READ_RESULT |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[SQLException の SQLState / ベンダーのコード（メッセージには値を含む）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `40001` / 0 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ `40P01` / 0 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ `55P03` / 0 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ `40001` / 1213 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ `HY000` / 1205 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ `42P01` / 0 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ `42703` / 0 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ `42S02` / 1146 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ `42S22` / 1054 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ `57014` / 0 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ `70100` / 1969 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.12 | └ `08S01` / 0 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.13 | └ `08006` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.14 | └ `HY000` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.15 | └ `70100` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.16 | └ `23505` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.17 | └ `42000` / 1305 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.18 | └ `28P01` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.19 | └ `22003` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.20 | └ `42601` / 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.21 | └ `42000` / 1064 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[例外の形・そのほか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ SQLException（状態とコードあり） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-4.2 | └ 削除でない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.3 | └ 状態の無い例外の原因に SocketTimeoutException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.4 | └ SQLTimeoutException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.5 | └ 非検査の例外（NumberFormatException） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.6 | └ 非検査の例外の原因に一意の違反の SQLException |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[理由]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ CONFLICT | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ MISMATCH |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ UNAVAILABLE |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ TIMEOUT |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ REJECTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ UNEXPECTED |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |
| OU | OU-1.7 | └ DUPLICATE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[診断の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 段・SQLState・ベンダーのコードを保ち、toString にメッセージの値を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 例外のクラスの名前を持つ（連なりの中の SQLException ならそのクラス） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C26: `RowSqlFailureClassifierTest#writeTable`（`@CsvSource` の29〜54行目の順） [Unit]
- C27〜C30: `RowSqlFailureClassifierTest#writeTimeoutsAndUnchecked`（assert のまとまりごと） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C11（PostgreSQL の WRITE で `57014` → UNAVAILABLE）と C28（PostgreSQL の WRITE で SQLTimeoutException → UNAVAILABLE）は、時間切れの形が違うだけで同じ区分（書き込みの文までの時間切れは UNAVAILABLE）。まとめる候補。段4の理由: 時間切れの形（SQLSTATE と例外の型）が違う別の入力で、分け方の分岐が違う。どちらも他方に含まれない。
- 残した（まとめない）: C14（COMMIT で `08006` → TIMEOUT）と C27（COMMIT で原因の SocketTimeoutException → TIMEOUT）は、確定の段の時間切れ・断絶の同じ区分。まとめる候補。段4の理由: 断絶の形（SQLSTATE と原因の例外）が違う別の入力で、分け方の分岐が違う。どちらも他方に含まれない。
- C30（非検査の例外の原因の連なりの中の SQLException で分ける）は、読み取りの classify に同じ確かめが無い。[要確認: 読み取りの classify でも原因の連なりの SQLException を見るか]

---

### RowSqlExecutor（一覧の読み取り: search）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ PostgreSQL | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ MySQL |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[表と条件]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 主キーのある表で、部分一致（記号を含む値）と範囲の条件 | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ 主キーのある表で、条件なし |  | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-2.3 | └ 主キーの無い表（一覧の上限を超える長い文字の値） |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ DSL に無い名前（SQL を含む）の条件 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[ページと並べ替え]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 既定の並べ替え（降順の既定と主キー） | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 文字列のカラムで並べ替え |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 総数以上の位置のページ |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4 | **[ドライバーの振る舞い]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 普通に返す | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-4.2 | └ 件数の文が時間切れ（`57014`） |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-4.3 | └ 件数の文が表の無い誤り（`42P01`） |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.4 | └ 値の結び付けで非検査の例外 |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.5 | └ 件数が 0 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[組み立てる文]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 件数の文の後に、主キーを先に読む JOIN のページの文（エスケープした LIKE・範囲・既定の並べ替えと主キーの NULL の順） | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 逆引用符と `IS NULL` の並べ替えの文 |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ JOIN の内と外の両方で先頭 100 文字で並べる |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ JOIN も並べ替えも無い1つの文 |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 2つ目の文を作らない（件数の文だけ） |  |  |  | ◯ |  |  |  |  | ◯ |  | ◯ |
| OU | OU-1.6 | └ 文を1つも作らない |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ セッションの文（createStatement）を流さない | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[結び付けと上限]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 文の時間の上限・最大の行の数（件数は 1、ページは size）・エスケープした値・LIMIT と OFFSET | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ LIMIT と OFFSET（page 1・size 50） |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 総数と行（鍵・値。password とバイナリは値を持たない） | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 総数と空の行 |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 鍵なし、上限で切った値と切った印 |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ Failed（UNEXPECTED・BIND の段） |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.5 | └ Failed（TIMEOUT・EXECUTE の段）で、toString にメッセージの値を出さない |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ Failed（UNEXPECTED、例外のクラスの名前） |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[借りた接続の壊れた印]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 立てる |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.2 | └ 立てない |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `RowSqlExecutorTest#postgresSearchShape` [Unit]（モックの JDBC）
- C02: `RowSqlExecutorTest#mysqlSearchShape` [Unit]
- C03: `RowSqlExecutorTest#stringSortUsesTheLeadingCharacters` [Unit]
- C04: `RowSqlExecutorTest#beyondTheLastPage` [Unit]
- C05: `RowSqlExecutorTest#timeoutMarksTheConnectionBroken`（PostgreSQL の時間切れ） [Unit]
- C06: `RowSqlExecutorTest#timeoutMarksTheConnectionBroken`（表の無い誤り） [Unit]
- C07: `RowSqlExecutorTest#tableWithoutPrimaryKey` [Unit]
- C08: `RowSqlExecutorTest#unknownIdentifier` [Unit]
- C09: `RowSqlExecutorTest#countTimeout` [Unit]
- C10: `RowSqlExecutorTest#sessionAndBindFailures` [Unit]
- C11: `RowSqlExecutorTest#noSpecKeepsTheListStatements` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C05 と C09 は同じ入力（PostgreSQL・同じ条件・page 1・件数の文が `57014` の時間切れ）で、C05 は壊れた印、C09 は結果と文の数を確かめる。同じ層で IN が同じため、1つのテストにまとめる候補。段4の理由: 同じ入力で別の確認事項を見る2つのテストで、どちらも他方に含まれない。1つのメソッドにすると流れるケースの数が減る。
- 残した（まとめない）: C11（件数 0 で2つ目の文を作らない）は C04（総数以上の位置のページで2つ目の文を作らない）と同じ OU を、件数 0 の場合で確かめる。C11 の主な意図は「参照の仕様なしでは一覧の文が前のまま」で、件数の文の形は C01 にも出る。まとめる候補。段4の理由: C11 の主な意図（参照の仕様なしでは一覧の文が前のまま）は C04 に含まれない。
- 失敗の分け方そのもの（`57014` → TIMEOUT など）は「RowSqlFailureClassifier.classify」の表にあり、こちらは executor が分け方と壊れた印をつなぐ配線の確かめ。
- 部分一致のエスケープの値（`%50!%!_!!%`）は domain の `ContainsPatternTest` と同じ規則を、executor が使うことの確かめ。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C05・C06（`RowSqlExecutorTest#timeoutMarksTheConnectionBroken`）と C09（`#countTimeout`）は消さなかった。C05 の時間切れで壊れた印を立てることは、結合テストの `BusinessDataReadTimeoutIT.Reads#nextRequestSucceedsAfterStallInsideCountQuery`（`docs/pcl/backend/businessdata-web.md`）が次の要求が読めることで示すが、同じメソッドの断絶（`08S01`。「詳細の読み取り」の表の C04）で印を立てることと、表の無い誤り（`42P01`。C06）で立てないことを表明する結合テストが無い。C09 の、件数の文の時間切れの後に2つ目の文を作らないこと（文の数）と EXECUTE の段は、結合テスト（`BusinessDataReadTimeoutIT.Reads#slowQueries` は 503 TIMEOUT と時間だけ）が見ない。

---

### RowSqlExecutor（詳細の読み取り: detail）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の方言]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ PostgreSQL | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ MySQL |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[表]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 主キーのある表（詳細に出すカラムを含む） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 日時（桁つきの型）のカラムを持つ表 |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2.3 | └ tinyint と CHECKBOX の真偽のカラムを持つ表 |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[ドライバーの返す行]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 0 行 | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 2 行 |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 接続の断絶（`08S01`） |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.5 | └ 小数の取り出しで数の形の例外 |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.7 | └ 日時の文字（小数秒1桁）で、メタデータの precision が桁 3 に当たる |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.8 | └ 日時の文字（小数秒1桁）で、メタデータなし |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.9 | └ 真偽のカラムが整数 1 |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.10 | └ 真偽のカラムが整数 5 |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[組み立てる文]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 詳細のカラム（文字は上限+1 で SUBSTRING）を、型で結び付けた鍵で LIMIT 2 で読み、最大の行の数 2 | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ NotFound | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ NotUnique |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ Found で、メタデータの桁で整形（メタデータは結果ごとに1回だけ読む） |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.6 | └ Found で、桁を決めずに値のまま |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.7 | └ Found で、真偽の true |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.8 | └ Failed（READ_CONVERSION・READ の段、例外のクラスの名前） |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.9 | └ Failed（READ_CONVERSION、例外のクラスの名前）で、toString に値を出さない |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[借りた接続の壊れた印]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 立てる |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01・C02: `RowSqlExecutorTest#detail`（0 行・2 行） [Unit]
- C04: `RowSqlExecutorTest#timeoutMarksTheConnectionBroken`（MySQL の接続の断絶の詳細） [Unit]
- C05: `RowSqlExecutorTest#unreadableValue` [Unit]
- C07: `RowSqlExecutorTest#metadataIsReadOncePerResult` [Unit]
- C08: `RowSqlExecutorTest#nullMetadataLeavesDigitsFree` [Unit]
- C09・C10: `RowSqlExecutorTest#booleanTinyintOtherThanZeroAndOne`（1・5） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C06（MySQL の 0 の日時は DB の文字のまま）・C10（真偽の 5 は読めない）は、「ColumnValueCodec（セルを読む: readCell）」の C29・C10 と近い組（C29 は時差つきの日時、こちらは時差なしの日時）を、executor を通して確かめる。executor が Raw を行の値に、Unreadable を READ_CONVERSION の失敗に写す配線の確かめとして価値があり、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 残した（まとめない）: C07・C08（メタデータの桁・メタデータなし）は「RowDialect（型の名前と小数秒の桁）」の C08・C17 と、「ColumnValueCodec（セルを読む）」の C25・C27 を組み合わせた配線の確かめ。メタデータを1回だけ読むこと（C07）は executor にしか無い。まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。メタデータを1回だけ読むこと（C07）は executor にしか無い。
- 消した（3巡目 層の重なり）: C03（`RowSqlExecutorTest#detailFound`。1行の詳細で、鍵と詳細のカラムを NULL のまま返す）と C06（`#unreadableDateTimeCellKeepsTheRow`。MySQL の 0 の日時のセルは DB の文字のままで、行は失敗しない）と、それだけが ◯ を持っていた行 IN-3.3・IN-3.6・OU-2.3・OU-2.4 は、対象DB の結合テストに含まれる。C03 は `AbstractBusinessDataReadIT#boundaryValues`（詳細の値。NULL の値を null で返す）と `#oddKeyValues`（詳細の key）、C06 は `#temporalDigitsAndUnreadableCells` の詳細の部分（MySQL・MariaDB の 0 の日時が `0000-00-00` で始まる DB の文字のままで、詳細が 200）に含まれる（どれも `docs/pcl/backend/businessdata-web.md` の「POST /api/tables/rows/get（詳細）」の表）。上の「残した（まとめない）: C06…」の行の C06 は、今は無い。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の列は消さなかった。どれも同じ入力と結果を表明する結合テストが無いため。
  - C01・C02（`#detail`）: 詳細の SQL の形（詳細のカラム、文字の SUBSTRING の上限+1、型で結び付けた鍵、LIMIT 2 と最大の行の数 2。OU-1.1）。結合テストは 0 行の 404 と 2 行の 409 を見るが、文の形は見ない。読み取りの SQL を組む部品には自分のテストが無く、ここが文の形の確かめ（調べの報告で残すとした SQL の形の確かめと同じ種類）。
  - C04（`#timeoutMarksTheConnectionBroken` の MySQL の断絶の詳細）: 断絶（`08S01`）で壊れた印を立てることを表明する結合テストが無い（「一覧の読み取り」の表の変換メモ）。
  - C05（`#unreadableValue`）: 小数の取り出しで数の形の例外（`NumberFormatException`）が起きる結合テストが無く、診断の例外のクラスの名前と READ の段も結合テストは見ない（`AbstractBusinessDataReadIT#booleanTinyint` は 409 と READ_CONVERSION の WARN があることだけを見る）。
  - C09・C10（`#booleanTinyintOtherThanZeroAndOne`）: 結合テストの `AbstractBusinessDataReadIT#booleanTinyint` は 1 が true、5 が 409 と READ_CONVERSION の WARN を見るが、診断の例外のクラスの名前（`IllegalStateException`）と、失敗の値に読んだ値が出ないことは見ない。

---

### RowSqlExecutor（参照先の読み取り: search と ReferenceReadSpec）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ PostgreSQL | ◯ |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ MySQL |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-2 | **[参照の読み取りの仕様]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 選択肢（文字列の値のカラム） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 選択肢（整数の値のカラム） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 主キーの無い表で、表示の列に無い名前と値と同じ列を含み、21 行・offset 40 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 値のカラムが password・DSL に無い名前・引用符・セミコロン・`--`・逆引用符・改行を含む名前 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 並べ替えに SQL を含む名前 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ ピッカー（LOOKUP、一覧の列に password を含む、offset 40）と、記号を含む部分一致と整数の一致の条件 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ ラベル（値の一致の条件） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ 確かめ（値の一致の条件） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[ドライバーの振る舞い]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 普通に返す（NULL のラベルを含む） | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.2 | └ 0 行 |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[組み立てる文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 件数の文なしの1つの文 | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 値のカラムは上限+1、表示の列は一覧の上限+1 で SUBSTRING し、値の NULL を外し、文字の値は CHAR_LENGTH で長さを絞る | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 固定の順（ラベル・値・主キー）を先頭 100 文字で、主キーの JOIN の内と外で並べる | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 逆引用符と `IS NULL` の並べ替え |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1.5 | └ JOIN なしで、表示の列は DSL にあるものを順に |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 条件を結び付け（エスケープした LIKE と型の値）、password の列を選ばない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 表示の列（ラベル）を選ぶ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 値のカラムだけを選ぶ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.9 | └ 文を1つも作らない |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2 | **[上限]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 最大の行の数 201・LIMIT 201・OFFSET 0 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.4 | └ 文の時間の上限（借りた session の値） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 最大の行の数 21・LIMIT 21・OFFSET 40 |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.3 | └ 最大の行の数 1・LIMIT 1・OFFSET 0 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ Rows（鍵は値、値はラベル、NULL のラベルは null） | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ Rows（空） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ Failed（UNEXPECTED・BIND の段） |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-3.4 | └ Failed |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `RowSqlExecutorTest#postgresReferenceShape` [Unit]
- C02: `RowSqlExecutorTest#mysqlReferenceShape` [Unit]
- C03: `RowSqlExecutorTest#referenceWithoutPrimaryKey` [Unit]
- C04〜C11: `RowSqlExecutorTest#referenceUnknownNames`（8つの値のカラムの名前のループ） [Unit]
- C12: `RowSqlExecutorTest#referenceUnknownNames`（並べ替えの名前） [Unit]
- C13: `RowSqlExecutorTest#pickerShape` [Unit]
- C14・C15: `RowSqlExecutorTest#labelAndCheckShapes`（ラベル・確かめ） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C04〜C11 は「文を作らずに UNEXPECTED」の同じ区分の8つの入力で、上の「RowSqlExecutor（一覧の読み取り）」の C08（DSL に無い名前）とも同じ OU。SQL インジェクションの守りの確かめのため消す候補にはせず、「まとめる候補」（代表の数件に絞る）とする。段4の理由: SQL インジェクションの守りの確かめで、代表の数件に絞ると確かめる中身が減る。
- 残した（まとめない）: C16（参照の時間切れで壊れた印・メッセージを出さない）は、一覧の C05・C09 と同じ組を参照の経路で確かめる。経路が違う（件数の文が無い）ため残す価値があり、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 重複候補: C14・C15 の上限（1・201）は、domain の `ReferencePolicyTest#labelAndCheckSpecs`（`docs/pcl/backend/businessdata-domain.md` の「ReferencePolicy（読み取りの仕様）」の C10・C12）が仕様の値を確かめ、こちらはその仕様を SQL と setMaxRows に写す配線の確かめ。重複ではない。
- 消した（3巡目 層の重なり）: C16（`RowSqlExecutorTest#referenceTimeout`。参照の読み取りの時間切れで TIMEOUT、メッセージを残さず、壊れた印を立てる）と、それだけが ◯ を持っていた行 IN-3.3・OU-3.5・OU-4（OU-4.1）は、結合テストに含まれる。TIMEOUT は `BusinessDataReadTimeoutIT.ReferenceReads#slowRows`（参照先の検索とラベルの1件読みで 503 BUSINESS_TARGET_DB_TIMEOUT、応答とログにドライバーの文が無い）、壊れた印は同じクラスの `Reads#nextRequestSucceedsAfterStallInsideCountQuery`（時間切れの接続を捨て、次の要求が読める）が示す。参照の仕様つきの読み取りも、一覧と同じ `RowSqlExecutor#search` の同じ例外の受け口（`classifyAndMark`）を通る。上の「残した（まとめない）: C16…」の行の C16 は、今は無い。

---

### RowSqlExecutor（書き込み: insert・update・delete）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 | C08 | C09 | C10 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ insert | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ update |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ delete |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[DB の方言]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL | ◯ |  |  | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-2.2 | └ MySQL |  | ◯ | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-3 | **[送る値と表]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 主キーを送らない（主キーは1カラム） | ◯ |  |  | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-3.2 | └ 主キーを送る |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 主キーが2カラムの表で値なし |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.5 | └ NULL の文字列の値 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4 | **[ドライバーの振る舞い]** |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 生成された鍵を返す | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 生成された鍵が NULL |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.3 | └ 生成された鍵の取り出しで例外 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.5 | └ セーブポイントを置けない（`08006`） |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.6 | └ 合った行の数を返す |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-4.8 | └ 値の結び付けで非検査の例外 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[手順]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ セーブポイントの後に、鍵の名前を渡して文を作る | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ セーブポイントの後に、鍵の名前を渡さずに文を作る |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 文を作らない |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 削除ではセーブポイントを置かない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 時間の上限と値を結び付ける | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ NULL は文字の型で setNull |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ Inserted で、鍵を名前で読む | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ Inserted で、送った鍵をそのまま返し、生成された鍵を読まない |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ Inserted で、鍵が空（失敗にしない） |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ Changed（合った行の数） |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.6 | └ Failed（UNEXPECTED・READ_RESULT の段） |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ Failed（UNAVAILABLE・PRECHECK の段） |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.10 | └ Failed（UNEXPECTED、例外のクラスの名前） |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RowSqlExecutorWriteTest#insertReadsGeneratedKeysByName` [Unit]（モックの JDBC）
- C02: `RowSqlExecutorWriteTest#insertWithSentKey` [Unit]
- C04: `RowSqlExecutorWriteTest#insertMysqlCompositeKeyUnknown` [Unit]
- C05: `RowSqlExecutorWriteTest#insertGeneratedKeyNotText` [Unit]
- C06: `RowSqlExecutorWriteTest#insertResultReadFailure` [Unit]
- C08: `RowSqlExecutorWriteTest#savepointFailure` [Unit]
- C09・C10: `RowSqlExecutorWriteTest#updateAndDeleteCount`（更新・削除。手順の記録は2つを通して確かめる） [Unit]
- C12: `RowSqlExecutorWriteTest#inspectionAndBindFailures`（作成の値の結び付けの失敗） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 直した（3巡目 伏せ字）: C01 の、作成の結果の文字列に鍵の値が出ないことの表明を消した（本体の型ごとの toString の上書きを外したため）。OU-2.1 から「toString に鍵の値を出さない」を外した。C07 の OU-2.7（失敗の値の文字列にメッセージの値を出さない）は、テストに表明が残るため変えていない。
- 残した（まとめない）: C07（PostgreSQL の作成で `23505` → DUPLICATE・WRITE）と C11（削除で `23503` → REJECTED）は、「RowSqlFailureClassifier.classifyWrite（書き込みの文の段の制約の違反と値の拒否）」の C01・C05 と同じ組を、executor が段と削除の印を渡す配線として確かめる。まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 重複候補: C04（MySQL で2カラムの鍵は読めず空）と C05（生成された鍵が NULL で空）は、結果（OU-2.4）が同じで入力の区分が違う。重複ではない。
- C03 の `MariaDB` の値なしの作成の形は「RowWriteSqlBuilder」の C02（MySQL）・「RowDialect（SQL の部品）」の C16（MariaDB）と同じ結果。executor の確かめの主な点は鍵を位置で読むことで、まとめる候補。段4: 残した（まとめない）。入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 消した（3巡目 層の重なり）: 次の列と、それだけが ◯ を持っていた行 IN-2.3・IN-3.3・IN-4.4・IN-4.7・OU-1.7・OU-2.3・OU-2.7・OU-2.9 は、ほかのテストに含まれる。
  - C03（`RowSqlExecutorWriteTest#insertMysqlGeneratedKeyAndDefaults`。MariaDB で生成された鍵を位置で読み、値なしの作成は方言の既定の形）: 生成された鍵を返すことは `AbstractBusinessDataWriteIT#createSentColumnsOnly`（3種類の DB。応答の鍵が主キーだけで自動の採番）、値なしの作成の文の形は「RowWriteSqlBuilder」の表（`RowWriteSqlBuilderTest` の MySQL の `() VALUES ()`）と「RowDialect（SQL の部品）」の表の C16（MariaDB）に含まれる。単体テストを根拠にした（調べの報告の「同じことを確かめる側」は結合テストだけ）。
  - C07（`#insertViolation`。作成の文の `23505` を DUPLICATE・WRITE の段に分ける）: 結果は `AbstractBusinessDataWriteIT#duplicates`（DB の一意の制約の違反で 409 BUSINESS_DUPLICATE_VALUE）、段と理由の分け方は「RowSqlFailureClassifier.classifyWrite（書き込みの文の段の制約の違反と値の拒否）」の表の C01（`RowSqlFailureClassifierTest#writeTable` の PostgreSQL・WRITE・`23505` → DUPLICATE）に含まれる（上の「残した（まとめない）」の行に挙げた組）。
  - C11（`#deleteForeignKey`。削除の `23503` は REJECTED）: 結果は `AbstractBusinessDataWriteIT#deleteAndReferences`（参照されている行の削除が 409 BUSINESS_SAVE_REJECTED で fieldErrors なし、巻き戻す）、分け方は同じ表の C05（`#writeTable` の PostgreSQL・WRITE・`23503`・削除 → REJECTED）に含まれる。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった次の列は消さなかった。
  - C01（`#insertReadsGeneratedKeysByName`）: 書き込みの文に時間の上限を付けること（`setQueryTimeout`。OU-1.5）を確かめるテストがほかに無い。
  - C02（`#insertWithSentKey`）: 送った主キーをそのまま返すことを表明する結合テストが無い（作成の結合テストは、送った鍵の値と応答の鍵を比べない）。
  - C09・C10（`#updateAndDeleteCount`）: 削除ではセーブポイントを置かないこと（OU-1.4）を表明する結合テストが無い（行の数の 404・409 と NULL の保存は `AbstractBusinessDataWriteIT#rowCounts`・`#emptyAndNull` が見る）。

---

### RowSqlExecutor（書き込みの前後の問い: precheckUnique・inspectViolation）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ precheckUnique | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ inspectViolation（参照の違反として調べる） |  |  |  | ◯ |  | ◯ |  |
| IN | IN-1.3 | └ inspectViolation（一意の違反として調べる） |  |  |  |  | ◯ |  | ◯ |
| IN | IN-2 | **[DB の方言]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ PostgreSQL | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ MySQL |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[送る値と鍵]** |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 一意のカラムを含まない | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 一意のカラム（更新の鍵あり） |  | ◯ |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 一意のカラム（鍵なし） |  |  | ◯ |  | ◯ |  |  |
| IN | IN-3.4 | └ 外部キーのカラム |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ 候補になるカラムを含まない |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[ドライバーの振る舞い]** |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 問いの答えが「ある」 |  | ◯ |  |  |  |  |  |
| IN | IN-4.2 | └ 問いの答えが「ない」（NULL） |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-4.3 | └ 問いの文が時間切れ（SQLTimeoutException） |  |  | ◯ |  |  |  |  |
| IN | IN-4.4 | └ 問いの文が誤り（`42000` / 1064） |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[手順]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 文を作らない | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 参照先のテーブルを問う文を作る |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ Clear | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ Duplicate（重なったカラムの一覧） |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ Failed（UNAVAILABLE。書き込みの文を送る前の時間切れ） |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ Inspected で、候補のカラム（参照先の行が無い外部キー） |  |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ Inspected で、候補なし |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.6 | └ Failed（REJECTED・INSPECT の段） |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `RowSqlExecutorWriteTest#precheck`（一意の値なし・重なり・時間切れ） [Unit]
- C04〜C06: `RowSqlExecutorWriteTest#inspection`（assert ごと） [Unit]
- C07: `RowSqlExecutorWriteTest#inspectionAndBindFailures`（調べる文の失敗） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C03（PRECHECK の時間切れ → UNAVAILABLE）は「RowSqlFailureClassifier.classifyWrite（競合・…）」の C10（PRECHECK の `57014` → UNAVAILABLE）と近い組（時間切れの形が違う）。executor が段を PRECHECK として渡す配線の確かめで、まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- 残した（まとめない）: C07（INSPECT の段の誤り → REJECTED）は「RowSqlFailureClassifier.classifyWrite（競合・…）」の C21（INSPECT の `42P01` → REJECTED）と同じ区分（違反の後の段のほかの失敗）。まとめる候補。段4の理由: 入口（通す部品・関数）が違う配線の確かめで、どちらも他方に含まれない。データだけが違う同じ形のテストではなく、1つにすると流れるケースの数か確かめる中身が減る。
- C05 と C06 は結果（候補なし）が同じで、入力の区分（一意のカラム・候補の無いカラム）が違う。重複ではない。
- 残した（3巡目 層の重なり）: 調べの報告で消す区分だった C01〜C03（`RowSqlExecutorWriteTest#precheck`）と C04〜C06（`#inspection`）は消さなかった。`#precheck` の、一意の値が無いときに文を作らないことと、書き込みの文を送る前の時間切れが UNAVAILABLE になることを表明する結合テストが無い（重なりの 409 と項目は `AbstractBusinessDataWriteIT#duplicates` が見る）。`#inspection` の、外部キーの違反で候補の外部キーのカラムが無いときに field を空にすることを表明する結合テストが無い（外部キーのカラムを示す 409 と、一意の違反の空の field は結合テストが見る）。

