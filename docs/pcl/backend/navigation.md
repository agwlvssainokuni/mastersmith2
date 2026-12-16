# メニュー（navigation）のテストの PCL

`backend/src/test/java/cherry/mastersmith/navigation/` の下のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。テストの部品（`testsupport/`）は表にしていません。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `navigation/NavigationBoundaryArchitectureTest.java` | [Arch] |
| `navigation/domain/NavIconPolicyTest.java` | [Unit] |
| `navigation/domain/NavNodeTest.java` | [Unit] |
| `navigation/domain/NavigationRecordsToStringTest.java` | [Unit]（3巡目 伏せ字で文字列化の表明を消し、応答の項目を読める確かめだけが残る。クラスの名前は変えていない） |
| `navigation/domain/MenuFilterTest.java` | [Unit] |
| `navigation/domain/MenuFilterPropertyTest.java` | [Prop]（2巡目 段1で、性質ごとの試行の数を jqwik の既定の 1,000 から 200 にした。性質の数は変えていない。単体テストの記録（JaCoCo）で、navigation.domain の分岐（60 のうち 56）と行（81 のうち 81）が前後で同じことを確かめた） |
| `navigation/service/AllowedNavIconListTest.java` | [Unit] |
| `navigation/service/NavigationServiceTest.java` | [Unit] |
| `navigation/service/NavigationCallCountTest.java` | [Unit] |
| `navigation/web/NavigationApiIT.java` | [IT]（段4で、同じ起動の構成と準備の4つのクラスを組 `Menu`（もとの `NavigationApiIT`）・`Authorization`（もとの `NavigationAuthorizationApiIT`）・`UntrustedInput`（もとの `NavigationUntrustedInputIT`）・`MenuAccessConsistency`（もとの `NavigationMenuAccessConsistencyIT`）にまとめた。`@Nested`） |
| `navigation/web/NavigationFailureIT.java` | [IT] |
| `navigation/web/NavigationDslSwapIT.java` | [IT] |
| `navigation/web/NavigationConnectionUsageIT.java` | [IT] |
| `navigation/web/NavigationQueryExposureIT.java` | [IT] |
| `navigation/postgres/PgNavigationFlowIT.java` | [Pg-IT] |

パスは `backend/src/test/java/cherry/mastersmith/` からの相対です。

## 表の目次

1. NavIconPolicy（アイコンの照らし合わせ）（12 列）
2. AllowedNavIconList（アイコンの一覧のファイル）（10 列）
3. NavNode・NavTableRef・DisplayLabel・NavigationMenu（値の型の形）（23 列）
4. navigation の record と応答の項目（表示名・スキーマ・テーブルの名前・種類）（3 列）
5. MenuFilter（権限でメニューの木を絞る関数）（28 列）
6. NavigationService（メニューを組み立てる業務処理）（12 列）
7. メニューの API（`GET /api/me/navigation`）の応答の中身（25 列）
8. メニューの API の認可（`GET /api/me/navigation` と削除した置き場の道）（8 列）
9. メニューの API の失敗・DSL の差し替え・接続・記録（6 列）
10. 構造の決まり（navigation の境界）（5 列）

（合計 10 表・132 列。段3で 5 列、3巡目 伏せ字で1列を消した。前は 138 列）

## 重複候補の要約

重複が疑われる列の組は 24 組です（各表の「3. 変換メモ」の重複候補の数。性質ベースのテスト・認可の表・SecretLeakIT・Pg-IT・境界テストなど決まりで必要なものは「まとめる候補」として数えています。3巡目 伏せ字で、下の6と、`NavigationSecretLeakIT` と `NavigationQueryExposureIT` の組の2組が無くなった）。目立つものは次のとおりです。

段3（重複を消す）で消したもの: `NavigationApiIT#tableKindOfAPlainTable`（下の1）、`NavIconPolicyTest` の引数の3つ（下の5と、許す名前の home）、`NavNodeTest#tableKindShape` の種類を null で明示する確かめ。残したもの: `NavigationApiIT#fiveLevels`（段4の後は `NavigationApiIT.Menu#fiveLevels`。`MenuFilterTest#fiveLevels` と同じ組だが、HTTP と応答の型への写しを通る。まとめる候補。段4でも残した）、境界テストの2つ目の規則（全体の `ArchitectureTest` に含まれないため、承認の範囲の外）、まとめる候補と書いたもの（段4で扱う）。

1. `NavigationApiIT#tableKindOfAPlainTable` と `#tableKindInResponse`: 後者が TABLE と VIEW の両方を見るため、前者の OU（TABLE）を包む（表「メニューの API の応答の中身」C03・C02）。段3で C03 を消した。
2. `NavigationCallCountTest#menuWithoutDsl`・`#menuWithoutMenus` と `NavigationServiceTest#notConfigured` の2つの入力: 同じ IN で、結果と呼び出しの回数を別々のテストで見る（表「NavigationService」C11・C01、C12・C02）。
3. `MenuFilterTest` の例と `MenuFilterPropertyTest` の性質: `hiddenTableWithoutChildren` と性質 d、`orderAndParentsAreKept` と性質 c、`emptyGroupsAreDroppedUpwards` と性質 b、`tableKindIsSetOnNavigableItemsOnly` と性質 i（表「MenuFilter」）。性質ベースのテストは決まりで必要なため、例の側をまとめる候補。段4でも残した（まとめない）: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
4. `NavigationApiIT#emptyReasons`（作業ロールが無い）と `#noAdminMenuAndNoAudit`・`NavigationMenuAccessConsistencyIT`（NO_WORK_ROLE）: 同じ IN・OU（項目が空で NOTHING_VISIBLE）（表「メニューの API の応答の中身」C10・C13・C20）。段4で、3つとも `NavigationApiIT` の組（`Menu`・`MenuAccessConsistency`）にまとめた（同じ起動の文脈）。テストは残した（表の変換メモを参照）。
5. `NavIconPolicyTest#otherValuesBecomeList` の大文字の違い方の2行・前の空白とタブの2行: 同じ同値クラス（表「NavIconPolicy」C06・C07、C08・C10）。段3で C07・C10 を消した。
6. `NavNodeTest#navigableItem` の toString と `NavigationRecordsToStringTest#nodesDoNotShowTheTableKind`: 同じ文字列の形を見る（表「NavNode…」C01 と表「navigation の record の文字列化」C02）。3巡目 伏せ字で、どちらの文字列の表明も消したため無くなった（C02 は `#nodeResponseCarriesTheTableKind` に名前を変えた）。

要確認は、メニューの API の認可で 403 の代わりに「項目が落ちる 200」と読み替えている点の記録の有無です（表「メニューの API の認可」）。

段4（重複をまとめる）で、同じ起動の構成（`AuthApiSpringBootTest`）と同じ準備（役割の利用者を作る部品）を持つ4つのクラス（`NavigationApiIT`・`NavigationAuthorizationApiIT`・`NavigationUntrustedInputIT`・`NavigationMenuAccessConsistencyIT`）を、`NavigationApiIT` の組（`@Nested`。`Menu`・`Authorization`・`UntrustedInput`・`MenuAccessConsistency`）にまとめた。各組は確かめの前に自分の DSL を置く（文脈の起動が4回から1回になり、4つの合計の時間は約 6 秒から約 3 秒になった）。`NavigationQueryExposureIT` の中のスパンの集め手の写しは、業務データの写しとあわせて `common/testsupport/SpanCollector` の1つにした（部品のため表にしない）。権限ごとの認可の表（`Authorization`）の行はすべて残し、流れるケースの数は変わらない（列は消していない）。上の 1〜6 と各表の変換メモの「まとめる候補」は、性質ベースのテストとの重なり・片方を消して他方に任せる形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）・同じ入力で別の確認事項を見るテスト・層が違う組・決まりで要る表・Pg-IT のため、各表の変換メモに「残した（まとめない）」と理由を書いた。`NavigationApiIT.Menu#fiveLevels` と `MenuFilterTest#fiveLevels` は、段4の依頼で個別に挙げられたが、どちらも他方を含まないため残した（表「メニューの API の応答の中身」の変換メモ）。`NavigationSecretLeakIT`（機能ごとの漏れの確かめ）と `NavigationQueryExposureIT`（集め手と出力の捕まえを取り込む）は、文脈が違うか決まりで要るクラスのため、1つにしなかった。

3巡目 伏せ字（本体の型ごとの `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にした。機能ごとの `*SecretLeakIT` は `ApplicationSecretLeakIT` にまとめた）で、次を変えた。
- 消した: `NavigationSecretLeakIT`（クラスごと。表「メニューの API の失敗・DSL の差し替え・接続・記録」の C06）。TRACE でメニューを読み、表示名の目印がログに出ないことの主な流れは `ApplicationSecretLeakIT.NavigationAndDsl#navigation`（`docs/pcl/backend/architecture.md` の「アプリ全体の漏えいの防止」の C16）が受け持つ。
- 表明だけを消した: `NavNodeTest#navigableItem`・`#menuEmptyReason` の文字列の形（表「NavNode…」の C01・C22）、`NavigationRecordsToStringTest` の3本の文字列の伏せ字（表「navigation の record と応答の項目」の C01〜C03。`@DisplayName` を変え、`#nodesDoNotShowTheTableKind` を `#nodeResponseCarriesTheTableKind` に名前を変えた）。

## 表

### NavIconPolicy（アイコンの照らし合わせ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C08 | C09 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[許す名前の一覧]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ list を含む3つの名前 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-1.2 | └ list を含まない |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2 | **[iconOf に渡す値]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 許す名前（ハイフンを含む） | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 許す名前（list） |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ null |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 空文字 |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 頭文字だけ大文字 |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 前に空白 |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.9 | └ 後に空白 |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.11 | └ 一覧に無い名前 |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.12 | └ マークアップの文字列 |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.13 | └ スクリプトの URL の文字列 |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 渡した名前をそのまま返す | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ list を返す |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.3 | └ IllegalArgumentException |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.4 | └ allowed() が一覧の3つの名前を返す |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C02: `NavIconPolicyTest#allowedNameIsKept`（chevron-down） [Unit]
- C03: `NavIconPolicyTest#allowedNameIsKept`（list） [Unit]
- C04: `NavIconPolicyTest#otherValuesBecomeList`（null） [Unit]
- C05: `NavIconPolicyTest#otherValuesBecomeList`（空文字） [Unit]
- C06: `NavIconPolicyTest#otherValuesBecomeList`（頭文字だけ大文字） [Unit]
- C08: `NavIconPolicyTest#otherValuesBecomeList`（前に空白） [Unit]
- C09: `NavIconPolicyTest#otherValuesBecomeList`（後に空白） [Unit]
- C11: `NavIconPolicyTest#otherValuesBecomeList`（一覧に無い名前） [Unit]
- C12: `NavIconPolicyTest#otherValuesBecomeList`（マークアップ） [Unit]
- C13: `NavIconPolicyTest#otherValuesBecomeList`（スクリプトの URL） [Unit]
- C14: `NavIconPolicyTest#listIsRequired`（list を含まない一覧） [Unit]
- C15: `NavIconPolicyTest#listIsRequired`（allowed の中身） [Unit] — 1つのメソッドの2つの確かめを列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C07（すべて大文字）（残す側は C06）と C10（前にタブ）（残す側は C08）。`iconOf` は null でなく一覧に無い値を同じ分岐（`allowed.contains` が偽）で list にするため、大文字の違い方・前の空白の種類が違っても同じ経路と同じ結果になる。
- 重複候補: C11〜C13 は「一覧に無い名前」の同じ同値クラス。C12・C13 は危ない文字列を list に写す意図（セキュリティ）を示すため残してよい。
- 消した: C01（home）（残す側は C02）。許す名前は同じ分岐（`allowed.contains` が真）でそのまま返り、C02（ハイフンを含む名前）が同じ経路で同じ結果を見る。C03（list そのもの）は既定の値と同じ名前の場合として残した。
- アイコンの照らし合わせは、表「MenuFilter」・表「メニューの API の応答の中身」のアイコンの列とも重なる（各表の変換メモを参照）。

### AllowedNavIconList（アイコンの一覧のファイル）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ parse(文字列) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.2 | └ load(リソース) |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |
| IN | IN-1.3 | └ 同梱のファイル（既定の生成） |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[中身]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ コメントの行・空の行・字下げしたコメント・前後の空白・CRLF を含む | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ コメントの行だけ |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 空 |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ list を含まない |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.5 | └ 頭文字が大文字の List だけ |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.6 | └ 前後の空白を除くと重なる名前 |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.7 | └ UTF-8 の日本語のコメントと名前 |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.8 | └ ライセンスのヘッダーの付いた同梱のファイル |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[リソースの状態]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 無い |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.2 | └ あるが読めない |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 名前を順に返す（コメント・空の行を飛ばし、前後の空白を除く） | ◯ |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.2 | └ make-you-chic-ui の 24 の名前を許す |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[誤り（InvalidIconListException の理由）]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ EMPTY |   | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ NO_DEFAULT |   |   |   | ◯ | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ DUPLICATE |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ MISSING で、例外の文にファイルの名前を含まない |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.5 | └ UNREADABLE |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ ERROR で、キーと値は理由の1つだけ、スタックトレース無し |   |   |   |   |   |   | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C01: `AllowedNavIconListTest#parsesNames` [Unit]
- C02: `AllowedNavIconListTest#rejectsInvalidContents`（コメントだけ） [Unit]
- C03: `AllowedNavIconListTest#rejectsInvalidContents`（空） [Unit]
- C04: `AllowedNavIconListTest#rejectsInvalidContents`（list を含まない） [Unit]
- C05: `AllowedNavIconListTest#rejectsInvalidContents`（大文字の List） [Unit]
- C06: `AllowedNavIconListTest#rejectsInvalidContents`（重なり） [Unit] — 1つのメソッドの5つの入力を列に分けた
- C07: `AllowedNavIconListTest#missingFile` [Unit]
- C08: `AllowedNavIconListTest#unreadableFile` [Unit]
- C09: `AllowedNavIconListTest#loadsResource` [Unit]
- C10: `AllowedNavIconListTest#bundledFile` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C03（コメントだけと空）は同じ理由（EMPTY）。コメントを飛ばした後に空になる場合と元から空の場合で経路が違うため、残してよい。
- 重複候補: C09（load で UTF-8 を読む）は C01 の parse の確かめと名前の取り出しが重なる。C09 は文字コードとリソースの経路を見るため、重複ではない。

### NavNode・NavTableRef・DisplayLabel・NavigationMenu（値の型の形）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ NavNode | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ NavTableRef |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ DisplayLabel |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.4 | └ NavigationMenu |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[NavNode の形]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 移れる項目（テーブルあり）で、子を持つ（渡した子の一覧を後で空にする） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 移れる項目（テーブルあり）で、子が無い |   | ◯ |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 移れない項目（テーブルなし）で、子が無い |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 移れる項目でテーブルなし |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 移れない項目でテーブルあり |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ id が空 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ アイコンが空 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 表示名が null |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 移れない項目（子あり）にテーブルの種類を付ける |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ 移れる項目（テーブルあり）で、子を持ち種類を付ける |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[テーブルの種類]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ TABLE |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ VIEW |   |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ 指定しない（種類の無い生成） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4 | **[値の型の値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ NavTableRef のスキーマ名が空 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-4.2 | └ NavTableRef のテーブル名が null |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-4.3 | └ DisplayLabel の日英が空文字 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-4.4 | └ DisplayLabel の日本語が null |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-4.5 | └ DSL の表示名（前後に空白、英語が空）から作る |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-5 | **[NavigationMenu の作り方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 設定なし（notConfigured） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-5.2 | └ 絞った結果が空 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-5.3 | └ 絞った結果が1件 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-5.4 | └ 空の一覧で理由が null |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-5.5 | └ 1件の一覧で理由が NOTHING_VISIBLE |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[生成の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 子の一覧が生成の時点の写しで、変えられない（追加で UnsupportedOperationException） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 子の一覧が空 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ IllegalArgumentException |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1.5 | └ NullPointerException |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[テーブルの種類]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ TABLE |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ VIEW |   |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ null |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[値の型]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 空文字の日英を許し、同じ値どうしが等しい |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 前後の空白と空の英語をそのまま保つ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4 | **[空の理由]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ NOT_CONFIGURED |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-4.2 | └ NOTHING_VISIBLE |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4.3 | └ null |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `NavNodeTest#navigableItem`（子を持つ） [Unit]
- C02: `NavNodeTest#navigableItem`（子が無い） [Unit] — 1つのメソッドの2つの入力を列に分けた
- C03: `NavNodeTest#invalidShapes`（子の無いまとまり） [Unit]
- C04: `NavNodeTest#invalidShapes`（テーブルの無い移れる項目） [Unit]
- C05: `NavNodeTest#invalidShapes`（テーブルを持つ移れない項目） [Unit]
- C06: `NavNodeTest#invalidShapes`（空の id） [Unit]
- C07: `NavNodeTest#invalidShapes`（空のアイコン） [Unit]
- C08: `NavNodeTest#invalidShapes`（null の表示名） [Unit] — 1つのメソッドの6つの入力を列に分けた
- C09: `NavNodeTest#tableKindShape`（TABLE） [Unit]
- C10: `NavNodeTest#tableKindShape`（VIEW） [Unit]
- C12: `NavNodeTest#tableKindShape`（指定しない） [Unit]
- C13: `NavNodeTest#tableKindShape`（移れない項目に種類） [Unit]
- C14: `NavNodeTest#tableKindShape`（子を持つ移れる項目に種類） [Unit]
- C15: `NavNodeTest#valueTypes`（空のスキーマ名） [Unit]
- C16: `NavNodeTest#valueTypes`（null のテーブル名） [Unit]
- C17: `NavNodeTest#valueTypes`（空文字の表示名） [Unit]
- C18: `NavNodeTest#valueTypes`（null の日本語） [Unit]
- C19: `NavNodeTest#valueTypes`（DSL の表示名から作る） [Unit]
- C20: `NavNodeTest#menuEmptyReason`（設定なし） [Unit]
- C21: `NavNodeTest#menuEmptyReason`（絞った結果が空） [Unit]
- C22: `NavNodeTest#menuEmptyReason`（1件） [Unit]
- C23: `NavNodeTest#menuEmptyReason`（空で理由なし） [Unit]
- C24: `NavNodeTest#menuEmptyReason`（1件で理由あり） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C11（種類を null で明示）（残す側は C12）。種類の無い生成は `this(..., null)` で正規の生成に null を渡す委譲のため、C12 が C11 の経路をすべて通り、同じ結果（null）を見る。
- 消した（3巡目 伏せ字）: C01 の OU-1.3（toString が id・移れるか・子の数だけ）と、C22 の OU-4.3 の「toString が子の数と理由だけ」の部分（OU-4.3 は「null」だけを残した）。本体の `NavNode`・`NavigationMenu` の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため、文字列の形の表明を消した。前にあった重複候補（C01 の toString と、表「navigation の record と応答の項目」の C02 の同じ文字列の形）は、どちらの表明も消したため無くなった。
- C03 と C13 はどちらも移れない項目の形の誤りだが、子の有無と種類の有無が違う。重複ではない。

### navigation の record と応答の項目（表示名・スキーマ・テーブルの名前・種類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[record]** |   |   |   |
| IN | IN-1.1 | └ DisplayLabel と DisplayLabelResponse | ◯ |   |   |
| IN | IN-1.2 | └ NavNode と NavNodeResponse（移れる項目、種類 VIEW） |   | ◯ |   |
| IN | IN-1.3 | └ NavTableRef と NavTableRefResponse |   |   | ◯ |
| OU | OU-2 | **[項目の値]** |   |   |   |
| OU | OU-2.1 | └ 項目からは元の値が読める | ◯ |   | ◯ |
| OU | OU-2.2 | └ 応答の種類が VIEW |   | ◯ |   |

#### 2. 列とテストの対応表
- C01: `NavigationRecordsToStringTest#displayLabels` [Unit]
- C02: `NavigationRecordsToStringTest#nodeResponseCarriesTheTableKind` [Unit]（3巡目 伏せ字で、もとの `#nodesDoNotShowTheTableKind` から名前を変えた）
- C03: `NavigationRecordsToStringTest#tableRefs` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（3巡目 伏せ字の前は、C02 の NavNode の toString と表「NavNode…」の C01 の組と、この表の伏せ字と `NavigationSecretLeakIT` の組があった）。
- 消した（3巡目 伏せ字）: C01〜C03 の OU-1（toString。日英の表示名・スキーマ名・テーブル名を *** で伏せる、NavNode の形が種類を足しても変わらない）。本体の6つの record（`DisplayLabel`・`DisplayLabelResponse`・`NavNode`・`NavNodeResponse`・`NavTableRef`・`NavTableRefResponse`）の `toString` の上書きを外し、値を伏せることは `TraceAspect` の側で一律に行う形にしたため。残るのは、項目から元の値と種類を読める確かめ（OU-2）。表の名前を「navigation の record の文字列化（表示名・スキーマ・テーブルの名前を伏せる）」から変えた。

### MenuFilter（権限でメニューの木を絞る関数）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL のメニューの木]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ テーブルを指し、子を持つ項目 | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ テーブルを指し、子の無い項目 |   |   |   |   |   | ◯ |   |   |   | ◯ | ◯ |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ テーブルの無いまとまり（入れ子を含む） |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ ちょうど 5 段の木 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ DSL に無いテーブルを指す項目 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 同じテーブルを指す項目が複数 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ 空の一覧 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ null |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.9 | └ ランダムな木（深さ 1〜5 段・子 0〜5、同じテーブルの重なり・DSL に無いテーブル・アイコンの揺れを含む） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[主権限]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 項目のテーブルが READ または FULL | ◯ | ◯ |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 項目のテーブルが NONE で、子のテーブルは見える |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ すべて NONE |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ 一部のテーブルだけが NONE（落ちる項目がある） | ◯ | ◯ |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ ランダムな割り当て |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   | ◯ |   | ◯ | ◯ |   |
| IN | IN-2.6 | └ ランダムな割り当てと、1つのテーブルを NONE から READ に上げた割り当て |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |
| IN | IN-2.7 | └ ランダムな2つの割り当て |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[表示名・アイコン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ マークアップの文字を含む日本語と、空の英語の表示名 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 許すアイコンと、大文字だけが違うアイコン |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4 | **[テーブルの種類を返す操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 無い（2つの引数の入力） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   | ◯ |   | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ TABLE・VIEW を返す |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |
| IN | IN-4.3 | └ null を返す |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.4 | └ 入力の生成に null を渡す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.5 | └ 入力そのものが null |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1 | **[残る項目]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 移れる項目として残り、テーブルを保つ | ◯ | ◯ |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 見える子だけが残る | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 子がすべて落ちても移れる項目として残る |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ テーブルを外したまとまり（移れない）になる |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 結果が空 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.6 | └ 子の無くなったまとまりを上へ向かって落とす |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ DSL に無いテーブルの項目を NONE として落とす（権限は尋ねる） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.8 | └ 移れる項目のテーブルは必ず READ・FULL（性質 a） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.9 | └ 子の無いまとまりが残らない（性質 b） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.10 | └ 権限を上げても、残っていた項目が消えない（性質 e） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2 | **[id・順・親]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ id は絞る前の位置で、落ちた項目で詰めない |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 残った項目の順と親を保つ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 5 段目まで失わず、id が 5 段の位置 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 深さが元の木を超えない（性質 f） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.5 | └ id が応答の中で重ならない（性質 g） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.6 | └ 2つの権限で残った同じ id は、元の同じ位置の表示名・アイコンを持つ（性質 h） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[表示名・アイコン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 表示名をそのまま写す |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 許すアイコンはそのまま、それ以外は list |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-4 | **[テーブルの種類]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 移れる項目（子を持つものを含む）に種類を付け、まとまりは null |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-4.2 | └ 操作が null を返しても項目は残り、種類は null |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.3 | └ 操作は移れる項目に1回ずつだけ呼ばれ、落ちた項目・まとまりには呼ばれない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.4 | └ 種類は null |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.5 | └ 権限を上げても、見えていた項目の種類が変わらない（性質 j） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-5 | **[例外]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ NullPointerException |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `MenuFilterTest#visibleTableWithChildren` [Unit]
- C02: `MenuFilterTest#visibleTableWithoutRemainingChildren` [Unit]
- C03: `MenuFilterTest#hiddenTableWithVisibleChildren` [Unit]
- C04: `MenuFilterTest#hiddenTableWithoutChildren` [Unit]
- C05: `MenuFilterTest#emptyGroupsAreDroppedUpwards` [Unit]
- C06: `MenuFilterTest#tableNotInDslIsDropped` [Unit]
- C07: `MenuFilterTest#idsAreNotCompacted` [Unit]
- C08: `MenuFilterTest#orderAndParentsAreKept` [Unit]
- C09: `MenuFilterTest#fiveLevels` [Unit]
- C10: `MenuFilterTest#labelsAreCopiedAsTheyAre` [Unit]
- C11: `MenuFilterTest#iconsAreChecked` [Unit]
- C12: `MenuFilterTest#tableKindIsSetOnNavigableItemsOnly` [Unit]
- C13: `MenuFilterTest#nullKindDoesNotDropTheItem` [Unit]
- C14: `MenuFilterTest#kindOperationCallCount` [Unit]
- C15: `MenuFilterTest#inputWithoutKindOperation`（2つの引数の入力） [Unit]
- C16: `MenuFilterTest#inputWithoutKindOperation`（null の操作） [Unit] — 1つのメソッドの2つの入力を列に分けた
- C17: `MenuFilterTest#emptyAndRequired`（空の一覧） [Unit]
- C18: `MenuFilterTest#emptyAndRequired`（null の一覧・null の入力） [Unit]
- C19: `MenuFilterPropertyTest#navigableItemsAreVisible`（a） [Prop]
- C20: `MenuFilterPropertyTest#noEmptyGroups`（b） [Prop]
- C21: `MenuFilterPropertyTest#parentsAndOrderAreKept`（c） [Prop]
- C22: `MenuFilterPropertyTest#allNoneIsEmpty`（d） [Prop]
- C23: `MenuFilterPropertyTest#raisingDoesNotRemove`（e） [Prop]
- C24: `MenuFilterPropertyTest#tableKindOnlyOnNavigableItems`（i） [Prop]
- C25: `MenuFilterPropertyTest#raisingDoesNotChangeKinds`（j） [Prop]
- C26: `MenuFilterPropertyTest#depthIsNotExceeded`（f） [Prop]
- C27: `MenuFilterPropertyTest#idsAreUnique`（g） [Prop]
- C28: `MenuFilterPropertyTest#idsAreStableAcrossPermissions`（h） [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04（すべて NONE で空）は C22（性質 d）に包まれる。例のテストは読み手への説明の役目があるが、同じ OU のため C04 はまとめる候補（性質ベースのテストは決まりで必要なため残す）。段4でも残した（まとめない）: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C08（順と親を保つ）は C21（性質 c）に包まれ、C05（空のまとまりを落とす）は C20（性質 b）に包まれ、C12（種類はまとまりに付かない）は C24（性質 i）に包まれる。いずれも例のテストをまとめる候補（例は境界の形を明示する役目があり、消す前に依頼者に諮る）。段4でも残した（まとめない）: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C11 のアイコンの照らし合わせは、表「NavIconPolicy」の C06（大文字の違い）と同じ同値クラス。MenuFilter がポリシーを呼ぶことを見る点が違うため、重複ではない。
- C09（5 段）は C26（深さが元を超えない）では裏付けられない（5 段をすべて保つことの確かめ）。重複ではない。

### NavigationService（メニューを組み立てる業務処理）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 無い | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.2 | └ メニューが空 |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-1.3 | └ まとまり1つと項目1つのメニュー |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.4 | └ 項目1つのメニュー |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ 平らな 1,000 項目のメニュー（半分は見えないテーブル） |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2 | **[権限の解決]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 作業ロールはあるが、すべて NONE |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 作業ロールが無い |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 1つのテーブルが READ |   |   |   |   | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.4 | └ 2つのテーブルが READ。DSL を読んだ直後に、権限の写しが片方のテーブルの無い新しい DSL に差し替わる |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.5 | └ 解決が例外を投げる |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3 | **[待ち合わせの口]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 点を記録する口 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-3.2 | └ 本番の何もしない口 |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[メニュー]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 空の理由が NOT_CONFIGURED | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 項目が空で、空の理由が NOTHING_VISIBLE |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 絞った木（まとまりの下に見える項目）で、空の理由が null |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 新しい写しで絞り、消えたテーブルの項目が落ちる |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ 解決の例外をそのまま投げる |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.6 | └ 最後まで動き、テーブルの参照を持つ項目を返す |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.7 | └ 項目が1件 |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.8 | └ 項目が 500 件 |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[呼び出し・待ち合わせ]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 待ち合わせの口で止まらない | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ DSL を読んだ後の点で1回止まる |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ DSL を読み直さない（1回だけ） |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.4 | └ DSL を1回、権限の写しを1回読み、解決（resolve）を呼ばない |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-2.5 | └ DSL を1回読み、権限の写しも解決も呼ばない |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `NavigationServiceTest#notConfigured`（DSL が無い） [Unit]
- C02: `NavigationServiceTest#notConfigured`（メニューが空） [Unit] — 1つのメソッドの2つの入力を列に分けた（待ち合わせの確かめは両方に共通）
- C03: `NavigationServiceTest#nothingVisible`（すべて NONE） [Unit]
- C04: `NavigationServiceTest#nothingVisible`（作業ロールが無い） [Unit]
- C05: `NavigationServiceTest#filteredTree` [Unit]
- C06: `NavigationServiceTest#dslReplacedDuringMenu` [Unit]
- C07: `NavigationServiceTest#resolverFailure` [Unit]
- C08: `NavigationServiceTest#productionBarrier` [Unit]
- C09: `NavigationCallCountTest#menuWithOneItem` [Unit]
- C10: `NavigationCallCountTest#menuWithThousandItems` [Unit]
- C11: `NavigationCallCountTest#menuWithoutDsl` [Unit]
- C12: `NavigationCallCountTest#menuWithoutMenus` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C11（DSL が無い）、C02 と C12（メニューが空）は同じ IN で、C01・C02 は結果、C11・C12 は呼び出しの回数を見る。同じ層のため、1つのテストで結果と回数を両方見る形にまとめる候補。段4でも残した（まとめない）: 同じ入力で別の確認事項（結果と呼び出しの回数）を見るテストで、1つのテストにすると流れるケースの数が減る。2つのクラスは、数える部品（呼び出しを数える偽の口）を使うかどうかで準備も違う。
- 重複候補: C09 と C10 は同じ OU（DSL と写しを1回ずつ）。C10 は項目の数によって回数が増えないことを見るのが目的で、C09 はその基準。C09 は C10 にまとめる候補。段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C05 と C08 は、同じ DSL と権限（1つの READ）で絞った木を見る。C08 は本番の何もしない口でも最後まで動くことを見る。C08 の木の確かめは C05 と重なる（まとめる候補）。段4でも残した（まとめない）: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。C08 は本番の何もしない口で最後まで動くことも見るため、C05 に含まれない。
- 空の理由・絞った木は、表「メニューの API の応答の中身」の IT とも重なる（その表の変換メモを参照）。

### メニューの API（`GET /api/me/navigation`）の応答の中身

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[DSL]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 見本の木（2つの項目を持つまとまり、子を1つ持つテーブルの項目、テーブルの項目。どの項目も指さないテーブルが1つ） | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ビューを含む木（テーブルとビューを持つまとまり、子を持つビューの項目、見られないテーブルを指す項目） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ ちょうど 5 段の木 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ メニューが空 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ DSL が無い |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |
| IN | IN-1.7 | └ 記号を含むスキーマ名、記号・制御文字・絵文字・300 文字など 23 種のテーブル名、マークアップの表示名、揺れたアイコン |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ 100 テーブル × 100 カラム、1,000 項目・深さ 5 のメニュー（最後の FULL のテーブルはどの項目も指さない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.9 | └ 組ごとの小さな DSL（どの項目も指さない READ 以上のテーブルを置く） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.10 | └ PostgreSQL の内部DB に API で適用した DSL（テーブル1つ） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-2 | **[主体の作業ロールと権限]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 半分のテーブルを NONE にした作業ロール | ◯ |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ テーブル・ビューごとに READ・FULL、見られない項目のテーブルは NONE |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 指すテーブルが READ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.4 | └ 次の要求の前に、別のテーブルが READ の作業ロールへ切り替える |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 次の要求の前に、作業ロールの主権限を NONE に変える |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 次の要求の前に、役割の割り当てを外す |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 作業ロールが無い |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |
| IN | IN-2.8 | └ 作業ロールの無い管理者（と、半分 NONE の利用者） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ スキーマに READ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ テーブルの半分が NONE・残りが READ と FULL、1 万カラムに明示の設定 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.11 | └ スキーマに READ だけ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.12 | └ テーブルごとに READ・FULL・NONE |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.13 | └ スキーマとテーブルの上書き（スキーマ NONE とテーブル READ、スキーマ FULL とテーブル NONE） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.14 | └ カラムだけに READ のテーブルと、テーブルに READ の別のテーブル |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.15 | └ スキーマに FULL（DSL は無い） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3 | **[要求]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 別の利用者の ID を引数に付ける |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1 | **[木の中身]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 200 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 根の id が元の位置で、まとまりは移れず table が null、子は見える項目だけ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 移れる項目のテーブルが見える（READ・FULL）テーブルだけ | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 表示名・アイコン・テーブルの参照を DSL どおり返す | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.5 | └ 項目の鍵が id・label・icon・table・navigable・items・tableKind だけ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ 5 段目まで失わず、id が 5 段の位置で移れる |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ 空の理由が null | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[テーブルの種類]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 移れる項目に TABLE・VIEW、まとまりは null、子を持つビューの項目も VIEW |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 見られない項目は応答に出ず、その表示名も出ない |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 項目ごとに tableKind の鍵が1つで、増える大きさが 22 バイト以内 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[主体・変更の反映]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 引数の利用者 ID を無視し、自分の木を返す |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 次の要求で新しい作業ロールの木になる |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ 次の要求で空の理由が NOTHING_VISIBLE |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4 | **[空の理由]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 項目が空で NOTHING_VISIBLE |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4.2 | └ NOT_CONFIGURED |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.3 | └ 項目が空で NOT_CONFIGURED |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5 | **[信頼できない入力]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ マークアップを含む表示名と空の英語をそのまま返す |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.2 | └ 許すアイコンはそのまま、大文字の違い・空・前後の空白・一覧に無い名前・null は list |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.3 | └ 23 種のテーブル名の項目が、名前を変えずに順に返る |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6 | **[メニューと権限の一致]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ 移れる項目のテーブルの集まりが、「期待の主権限が READ・FULL で、項目が指すテーブル」の集まりと等しい |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-6.2 | └ どの項目も指さない READ 以上のテーブルがある（確かめが空回りしない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   | ◯ | ◯ |   |   |   |   |
| OU | OU-7 | **[監査]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-7.1 | └ 監査の行が増えない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `NavigationApiIT.Menu#filteredTree` [IT]
- C02: `NavigationApiIT.Menu#tableKindInResponse` [IT]
- C04: `NavigationApiIT.Menu#responseSizeGrowthIsSmall` [IT]
- C05: `NavigationApiIT.Menu#idorIsPrevented` [IT]
- C06: `NavigationApiIT.Menu#changesApplyOnTheNextRequest`（作業ロールの切り替え） [IT]
- C07: `NavigationApiIT.Menu#changesApplyOnTheNextRequest`（主権限を NONE に） [IT]
- C08: `NavigationApiIT.Menu#changesApplyOnTheNextRequest`（割り当てを外す） [IT] — 前の段の状態を引き継ぐ流れだが、変える操作ごとに列を分けた
- C09: `NavigationApiIT.Menu#fiveLevels` [IT]
- C10: `NavigationApiIT.Menu#emptyReasons`（作業ロールが無い） [IT]
- C11: `NavigationApiIT.Menu#emptyReasons`（メニューが空） [IT]
- C12: `NavigationApiIT.Menu#emptyReasons`（DSL を外す） [IT] — 1つのメソッドの3つの入力を列に分けた
- C13: `NavigationApiIT.Menu#noAdminMenuAndNoAudit` [IT]
- C14: `NavigationApiIT.UntrustedInput#labelsAndIcons`（表示名） [IT]
- C15: `NavigationApiIT.UntrustedInput#labelsAndIcons`（アイコン） [IT]
- C16: `NavigationApiIT.UntrustedInput#labelsAndIcons`（テーブル名） [IT] — 1つのメソッドの3つの確かめを列に分けた
- C17: `NavigationApiIT.MenuAccessConsistency#menuAndAccessAgree`（WORST） [IT]
- C18: `NavigationApiIT.MenuAccessConsistency#menuAndAccessAgree`（SCHEMA_ONLY） [IT]
- C19: `NavigationApiIT.MenuAccessConsistency#menuAndAccessAgree`（TABLE_ONLY） [IT]
- C20: `NavigationApiIT.MenuAccessConsistency#menuAndAccessAgree`（NO_WORK_ROLE） [IT]
- C21: `NavigationApiIT.MenuAccessConsistency#menuAndAccessAgree`（OVERRIDES） [IT]
- C22: `NavigationApiIT.MenuAccessConsistency#menuAndAccessAgree`（COLUMN_ONLY） [IT]
- C23: `NavigationApiIT.MenuAccessConsistency#menuAndAccessAgree`（NO_DSL） [IT]
- C24: `PgNavigationFlowIT#filteredMenu` [Pg-IT]
- C25: `PgNavigationFlowIT#emptyAndUnauthenticated`（作業ロールが無い） [Pg-IT]
- C26: `PgNavigationFlowIT#emptyAndUnauthenticated`（DSL の適用の前。クラスの用意で呼んだ応答） [Pg-IT] — トークン無しの 401 は表「メニューの API の認可」の C08 に置いた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10・C20 と C13（作業ロールが無い → 項目が空で NOTHING_VISIBLE）は同じ IN・OU。C13 は管理者でも管理のメニューが出ないことと監査を見るため、C10 は C13 か C20 にまとめる候補（同じ IT の層）。段4で、3つのテストのクラスを `NavigationApiIT` の1つにまとめた（C10・C13 は組 `Menu`、C20 は組 `MenuAccessConsistency`）。テストは残した（まとめない）: C10 は `emptyReasons` の3つの入力の流れの1段で、C13・C20 に寄せて消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C12 と C23（DSL が無い → 空）は同じ IN（C23 は作業ロールあり）で、OU も空の木。C23 は空の理由を見ず移れる項目の集まりだけを見るため、C12 が包む。C23 はまとめる候補（組の表を網羅する意図なら残す）。段4でも残した（まとめない）: C23 は7つの組を網羅する表の1行で、片方を消す形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補: C24 は C01 と、C25・C26 は C10・C12 と同じ OU（Pg-IT は H2 の IT の代表の流れを PostgreSQL で流すもの）。Pg-IT は決まりで必要なため、まとめる候補にとどめる。段4でも残した（まとめない）: Pg-IT は内部DB の種類が違い、1つの文脈にできないため。
- 残した（まとめない）: C09（5 段の木）は表「MenuFilter」の C09 と同じ IN・OU（層は Unit と IT）。IT は JSON の入れ子の応答を見るため価値があるが、まとめる候補。 段4の理由: 段4の依頼で個別に挙げられたため、どちらかが他方を完全に含むかを本体のコードで確かめた。`MenuFilter` は深さで分かれる分岐を持たない（深さの上限の確かめは dsl の部品の持ち主）。単体（`MenuFilterTest#fiveLevels`）は5段目の表示名（label）が写ることを見るが、IT は見ない。IT は HTTP と応答の型（JSON の入れ子・`items`）への写しを通って各段が1つずつ・5段目の子が空であることを見るが、単体は見ない。どちらも他方を含まないため、両方を残した（navigation.web は単体の分岐の割合が低く、結合テストに頼るため、IT の側を残す向きでも判断した）。
- 残した: C09。`MenuFilterTest#fiveLevels` が通らない HTTP と応答の型（`NavNodeResponse` の入れ子の写し）を 5 段で通るため（navigation.web の分岐は結合テストで下限を満たしている）。
- 重複候補: C14・C15 は表「MenuFilter」の C10・C11 と、C15 は表「NavIconPolicy」の C04〜C11 と同じ同値クラス。IT は応答の JSON に写ることを見るため層の価値がある。
- 消した: C03（`NavigationApiIT#tableKindOfAPlainTable`）（残す側は C02）。種類は項目ごとに適用中の DSL のテーブルの `view()` で決まり（`NavigationService#menu`）、C02 のテーブル T0 の項目が同じ分岐（TABLE）を通って応答の TABLE を見る。
- C06〜C08 はキャッシュを持たず次の要求で反映されることを見る。表「NavigationService」の単体テストには対応する列が無い。

### メニューの API の認可（`GET /api/me/navigation` と削除した置き場の道）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ メニューの API | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ |
| IN | IN-1.2 | └ 削除した置き場の API（`GET /api/me/table-access`） |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-2 | **[主体]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ トークン無し | ◯ |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2.2 | └ 停止した利用者 |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 指すテーブルがすべて READ の作業ロール |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 1つのテーブルが FULL、ほかが READ の作業ロール |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.5 | └ 1つのテーブルだけ NONE、ほかが READ の作業ロール |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.6 | └ 半分のテーブルを NONE にした作業ロールの利用者 |   |   |   |   |   | ◯ |   |   |
| IN | IN-3 | **[内部DB]** |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ H2 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-3.2 | └ PostgreSQL |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 401 AUTHENTICATION_REQUIRED | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-1.2 | └ 401（code は見ない） |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1.3 | └ 200 で項目が2件 |   |   | ◯ | ◯ |   |   |   |   |
| OU | OU-1.4 | └ 200 で項目が1件（NONE のテーブルの項目が落ちる） |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.5 | └ 404 で、本文にスキーマ名・テーブル名・テーブルの語を含まない |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ 同じ利用者のメニューの API は 200 |   |   |   |   |   | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `NavigationApiIT.Authorization#authorization`（ANONYMOUS） [IT]
- C02: `NavigationApiIT.Authorization#authorization`（SUSPENDED） [IT]
- C03: `NavigationApiIT.Authorization#authorization`（READ） [IT]
- C04: `NavigationApiIT.Authorization#authorization`（FULL） [IT]
- C05: `NavigationApiIT.Authorization#authorization`（ONLY_THIS_NONE） [IT]
- C06: `NavigationApiIT.Menu#tableAccessPathIsGone`（利用者） [IT]
- C07: `NavigationApiIT.Menu#tableAccessPathIsGone`（トークン無し） [IT] — 1つのメソッドの2つの入力を列に分けた
- C08: `PgNavigationFlowIT#emptyAndUnauthenticated`（トークン無し） [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C08（トークン無しのメニューの API が 401）は同じ IN・OU で、内部DB だけが違う。C08 は code を見ない。Pg-IT と認可の表は決まりで必要なため、まとめる候補にとどめる。段4でも残した（まとめない）: Pg-IT は内部DB の種類が違い1つの文脈にできず、権限ごとの認可の表は決まりで要るため。
- 重複候補: C03 と C04（READ と FULL）は同じ OU（200・2件）。権限ごとの表の行として決まりで必要なため、まとめる候補にとどめる。段4でも残した（まとめない）: 権限ごとの認可の表の行は全部残す決まりのため（表は段4で `NavigationApiIT.Authorization` の組に移したが、行は変えていない）。
- メニューの API は、権限が足りない場合に 403 を返さず、項目を落として 200 を返す（C05）。`team.md` の「要る権限だけを欠く利用者（403）」は、この API では「その項目が落ちる 200」に読み替えている。[要確認: この読み替えを記録に残しているか]
- C06・C07 の削除した道は、表「メニューの API の失敗・差し替え・接続・記録」の C07（削除した道の 404 と目印）と重なる。C07 は記録に名前が残らないことを見るため、重複は 404 の確かめだけ（まとめる候補）。段4でも残した（まとめない）: C07 のクラス（`NavigationQueryExposureIT`）はスパンの集め手と出力の捕まえを取り込み、文脈が違う。404 の確かめを外して絞る形は共通の決まりの 4 に当たる。

### メニューの API の失敗・DSL の差し替え・接続・記録

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状況]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ 権限の解決が例外を投げる（例外の文に目印） | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ DSL を読んだ直後で要求を止め、テーブルを1つ除いた DSL に差し替えて放す |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 止める前は1つ目のテーブルがビューの DSL で、止めている間にテーブルの DSL に差し替えて放す |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 止めている間に、権限の無いテーブルを足した DSL に差し替えて放す |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ 1要求の間に同時に持つ接続の数を数える（READ と NONE のテーブル） |   |   |   |   | ◯ |   |
| IN | IN-1.7 | └ 目印の名前のスキーマ・テーブルで、削除した置き場の道（名前を引数に付ける）とメニューを呼ぶ |   |   |   |   |   | ◯ |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ 500 INTERNAL_ERROR で、例外の文・型の名前・items を含まない | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 200 |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 残る項目は1つで、表示名は古い値、テーブルと種類（TABLE）を持つ |   | ◯ |   |   |   |   |
| OU | OU-1.4 | └ 種類が木と同じ古いモデルの値（VIEW・TABLE） |   |   | ◯ |   |   |   |
| OU | OU-1.5 | └ 足したテーブルの項目を出さず、古いメニューと表示名を保つ |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ 削除した道が 404 で、本文に目印が無い |   |   |   |   |   | ◯ |
| OU | OU-2 | **[資源]** |   |   |   |   |   |   |
| OU | OU-2.1 | └ 同時に持つ接続の最大が1（0 は用意の誤り。始まりで借りている数が 0） |   |   |   |   | ◯ |   |
| OU | OU-3 | **[記録]** |   |   |   |   |   |   |
| OU | OU-3.2 | └ スパンの属性・`http.server.requests` のタグ・INFO 以上のログに目印が無い（集め手が働いている） |   |   |   |   |   | ◯ |
| OU | OU-3.3 | └ 監査の行が増えない |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `NavigationFailureIT#unexpectedFailure` [IT]
- C02: `NavigationDslSwapIT#menuWithRemovedTable` [IT]
- C03: `NavigationDslSwapIT#tableKindComesFromTheSameModelAsTheTree` [IT]
- C04: `NavigationDslSwapIT#menuWithAddedTable` [IT]
- C05: `NavigationConnectionUsageIT#oneConnectionPerRequest` [IT]
- C07: `NavigationQueryExposureIT#namesAreNotRecorded` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（3巡目 伏せ字）: C06（`NavigationSecretLeakIT#noDisplayLabelInTheLog`。クラスごと消した）。主な流れ（アプリのロガーを TRACE にしてメニューを読み、200 で表示名をそのまま返し、呼び出しの追跡が働いてログに表示名の目印が無い）は、root を TRACE にした `ApplicationSecretLeakIT.NavigationAndDsl#navigation`（`docs/pcl/backend/architecture.md` の「アプリ全体の漏えいの防止」の C16）が受け持つ。行の IN-1.6・OU-1.7・OU-3.1 を消した。
- 重複候補: C01 は表「NavigationService」の C07（解決の例外をそのまま投げる）と同じ IN。IT は共通の 500 の本文への写しを見るため、層の価値がある。
- 重複候補: C02 は表「NavigationService」の C06（差し替え後の写しで絞る）と同じ IN・OU（層は Unit と IT）。IT は本物の待ち合わせの口と応答を見るため価値があるが、まとめる候補。段4でも残した（まとめない）: 層が違い（Unit と IT）、どちらも他方に含まれない。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C07 は、ログ（INFO 以上）・スパン・指標にスキーマ・テーブルの名前が出ないことを見る。前にあった C06（TRACE で表示名）との重複候補は、C06 を消したため無くなった（TRACE の側は `ApplicationSecretLeakIT` が受け持つ）。
- C07 の監査が増えない確かめは、表「メニューの API の応答の中身」の C13 と重なる（まとめる候補）。段4でも残した（まとめない）: C07 と C13 は入力（削除した道と、管理者のメニュー）が違い、どちらも他方に含まれない。C07 のクラスはスパンの集め手と出力の捕まえを取り込み、文脈も違う。

### 構造の決まり（navigation の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査の対象]** |   |   |   |   |   |
| IN | IN-1.1 | └ `navigation` のクラスの依存先 | ◯ |   |   |   |   |
| IN | IN-1.2 | └ `navigation` の外のクラスの依存先 |   | ◯ |   |   |   |
| IN | IN-1.3 | └ NavigationBarrier の本番の実装 |   |   | ◯ |   |   |
| IN | IN-1.4 | └ `navigation.service`・`navigation.domain` の依存先と、NavigationService の公開の引数 |   |   |   | ◯ |   |
| IN | IN-1.5 | └ `navigation` の層と DB の部品・注釈 |   |   |   |   | ◯ |
| OU | OU-1 | **[決まり]** |   |   |   |   |   |
| OU | OU-1.1 | └ アプリの中では `dsl.service`・`dsl.domain`・`role.service`・`role.domain`・`auth.domain`・`common` だけに依存し、`access`・`dsl.parse`・`dsl.validate`・`role` の repository・store・transfer・web に依存しない | ◯ |   |   |   |   |
| OU | OU-1.2 | └ どの機能も `navigation` に依存しない |   | ◯ |   |   |   |
| OU | OU-1.3 | └ 本番の実装は何もしない口だけ |   |   | ◯ |   |   |
| OU | OU-1.4 | └ 主体と利用者の型は web だけが読み、service の公開の引数に現れない |   |   |   | ◯ |   |
| OU | OU-1.5 | └ 層は domain・service・web だけで、`EntityManager`・`JdbcTemplate`・`@Repository`・`@Transactional` を使わず、コントローラーは `@ApiAccess` を持つ |   |   |   |   | ◯ |
| OU | OU-2 | **[空振りしない確かめ]** |   |   |   |   |   |
| OU | OU-2.1 | └ 実際に `role.service`・`dsl.service` に依存し、`access` に問題の種類の定義がある | ◯ |   |   |   |   |
| OU | OU-2.2 | └ `navigation` に部品がある |   | ◯ |   |   |   |
| OU | OU-2.3 | └ web が実際に主体の型を読んでいる |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01: `NavigationBoundaryArchitectureTest#dependsOnlyOnAllowedPackages` [Arch]
- C02: `NavigationBoundaryArchitectureTest#noFeatureDependsOnNavigation` [Arch]
- C03: `NavigationBoundaryArchitectureTest#onlyNoOpBarrier` [Arch]
- C04: `NavigationBoundaryArchitectureTest#subjectIsReadOnlyInWeb` [Arch]
- C05: `NavigationBoundaryArchitectureTest#noRepositoryLayer` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の2つ目の規則（禁じる先の一覧）は、1つ目の規則（許す先の一覧）に包まれる（禁じる先はどれも許す先に入っていない）。同じ層のため、2つ目の規則は消す候補（禁じる先を明示する文書の役目を持たせるなら残す）。internaldb.md の表「構造の決まり（内部DB の起動の部品と PostgreSQL のテスト）」の C01・C02 と同じ形。
- 残した: C01 の2つ目の規則。同じクラスの中の包含で、全体の `ArchitectureTest` には含まれないため、依頼者の承認（全体の `ArchitectureTest` に完全に含まれる規則だけを消す）の範囲の外。
- 機能の境界テストは決まりで必要なため、消す候補にしない。
