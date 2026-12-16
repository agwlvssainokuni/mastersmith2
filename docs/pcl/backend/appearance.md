# 見た目の設定（appearance）のテストの PCL

`backend/src/test/java/cherry/mastersmith/appearance/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。`AppearanceBoundaryArchitectureTest` は構造の検査のため、`docs/pcl/backend/architecture.md` の「構造の決まり」の表に置きます。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `appearance/config/AppearancePropertiesTest.java` | Unit |
| `appearance/service/AppearanceResolverTest.java` | Unit・Prop |
| `appearance/service/AppearanceServiceTest.java` | Unit |
| `appearance/web/AppearanceApiIT.java` | IT |
| `appearance/web/AppearanceSecurityContributorTest.java` | Unit |
| `appearance/web/AppearanceStartupIT.java` | IT |
| `appearance/AppearanceBoundaryArchitectureTest.java` | Arch（`architecture.md` に置く） |

パスは `backend/src/test/java/cherry/mastersmith/` からの相対です。

## 表の目次

1. AppearanceProperties（見た目の設定の値の結び付け）（5 列）
2. AppearanceResolver（空・許される値）（20 列）
3. AppearanceResolver（許されない値・ロケール・名前と既定）（18 列）
4. AppearanceService・起動したアプリ（見た目の設定の起動時の解決と警告のログ）（11 列）
5. GET /api/appearance（公開の範囲・応答・ヘッダー・監査・接続）（19 列）
6. AppearanceSecurityContributor（公開の決まりの順）（2 列）

## 重複候補の要約

- 全体で 6 枚の表・77 列（段3で 13 列を消した。前は 90 列）。重複が疑われる列の組は 12 組だった。
- 段3（重複を消す）で消したもの: `AppearancePropertiesTest#anyStringIsBound` の引数の5つ、`AppearanceResolverTest` の許される値の表の引数の3つ（`everyBrandColorPasses`・`everyFontFamilyPasses` と同じ文字）と `#itemsAreJudgedSeparately`（3つの呼び出しが、同じクラスのほかの列と同じ文字・同じ結果）、`AppearanceApiIT#healthStaysUnchanged`（`HealthEndpointIT#upWithoutDetails` と同じ組）、`AppearanceSecurityContributorTest#duplicateOrderIsRejected`（`SecurityExtensionValidatorTest#duplicateOrderFails` と同じ分岐）。まとめる候補（`AppearanceServiceTest` の同じ入力の3つなど）は段4で扱うため残した。
- 段4（重複をまとめる）で、`AppearancePropertiesTest#anyStringIsBound`（許されない値 red の1つ）を消した（段4の依頼で個別に挙げたもの。残す側は同じクラスの `#bindsBothItemsAsStrings`。1 列を外し、今は 6 枚の表・76 列）。2巡目 段3で GET /api/appearance の表の1列を消し、6 枚の表・75 列になった。まとめる候補（`AppearanceServiceTest` の同じ入力の3つ、単体と IT の組、認証の失敗の表と `ApiAccessConsistencyIT`）は、同じ入力で別の確認事項を見るテスト（1つのメソッドにすると流れるケースの数が減る）か、層が違う組か、決まりで要る認証の失敗の確かめのため、各表の変換メモに「残した（まとめない）」と理由を書いた。
- いちばんはっきりしたもの: 許されない値（red と mono）で既定に戻り項目ごとに1回警告することを、`AppearanceServiceTest#twoDisallowedValuesWarnTwice`・`#resolvesOnlyOnce`・`AppearanceStartupIT#disallowedValuesWarnOncePerItem` の3つが確かめる。単体の2つは同じ層で、`#resolvesOnlyOnce` が `#twoDisallowedValuesWarnTwice` の件数の確かめを含む（キーと値の中身だけが違う）。
- 値の判定は `AppearanceResolverTest` の値の表（空・大文字と小文字の揺れ・許されない値）が、同じクラスの性質ベースのテスト3本に包まれる。性質ベースのテストは消す候補にしないため、値の表の列が消す候補（例の明示の役があるため弱い）。
- `AppearanceServiceTest#defaultsWithoutSetting`（null）と `#blankValuesDoNotWarn`（空白）は、`AppearanceResolverTest#missingOrBlankTakesDefault` の同じ値と同じ結果を、警告のログまで含めて見る（層は同じ単体、対象のクラスが違う）。
- `AppearanceApiIT#anonymousAnswerCarriesTheCommonHeaders` は `ExposureIT.SecurityHeaders`（config.md。段4で、もとの `SecurityHeadersIT` を組にまとめた）と同じヘッダーの組を、別の道で見る（道ごとの確かめのため重複は弱い）。2巡目 段3で消した（ヘッダーは道によらず付き、Cache-Control の道の判定は同じ `/api` の枝のため、残す側に含まれる）。`#healthStaysUnchanged` は `HealthEndpointIT#upWithoutDetails`（common.md）と同じ IN・OU の組（段3で消した）。

## 表

### AppearanceProperties（見た目の設定の値の結び付け）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定の元]** |  |  |  |  |  |
| IN | IN-1.1 | └ 設定の名前の値 | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ 環境変数の名前の値 |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 設定の型のクラス（注釈） |  |  |  |  | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |
| IN | IN-2.1 | └ 前後に空白のある許される値と許される値 | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 無い |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 空 |  |  | ◯ |  |  |
| IN | IN-2.5 | └ 許される値（環境変数） |  |  |  | ◯ |  |
| OU | OU-1 | **[結び付け]** |  |  |  |  |  |
| OU | OU-1.1 | └ 設定した文字列のまま（前後の空白も残す） | ◯ |  |  | ◯ |  |
| OU | OU-1.2 | └ null で、失敗しない |  | ◯ |  |  |  |
| OU | OU-1.3 | └ null か空で、失敗しない |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 起動を止めうる検証（@Validated）を持たない |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AppearancePropertiesTest#bindsBothItemsAsStrings` [Unit]
- C02: `AppearancePropertiesTest#missingItemsAreNull` [Unit]
- C03: `AppearancePropertiesTest#emptyItemsAreNullOrEmpty` [Unit]
- C10: `AppearancePropertiesTest#bindsFromEnvironmentVariableNames` [Unit]
- C11: `AppearancePropertiesTest#hasNoValidation` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`anyStringIsBound` の red）と、それだけが ◯ を持っていた行 IN-2.4（許されない文字列（red の1個））（残す側は C01）。段4の依頼で、ほかのテストに含まれるかを確かめるよう個別に挙げられたもの。設定の型 `AppearanceProperties` は処理（コンストラクターの中の確かめ）を持たない record で、Spring Boot の Binder は2つの項目の文字列を中身を見ずにそのまま結び付ける。C01 は同じ2つの設定の名前に、許される値に前後の空白と大文字を混ぜた文字と許される値を渡し、同じ経路で、前後の空白も含めて設定した文字列のまま結び付くこと（C04 の OU-1.1 と同じ確認事項）を確かめるため、C04 を含む（値が許されるかどうかは Binder の経路を変えない。許されるかの判定は AppearanceResolver の表が受け持つ）。許されない値で起動が止まらないことは C11 と `AppearanceStartupIT`（起動時の解決の表）が確かめる。
- 消した（段3）: C05〜C09（`anyStringIsBound` の mono・blue-ish・全角・HTML の特別な文字・漏れの目印）（残す側は C04）。設定の型は処理を持たない record で、Binder は文字列を中身を見ずにそのまま結び付けるため、どの値も同じ経路で同じ結果になる。漏れの目印の値がログに出ないことは `AppearanceStartupIT#configuredStringsDoNotLeak` が自分で設定して確かめるため、この列とは独立している。
- 起動したアプリで許されない値でも起動が止まらないことは `AppearanceStartupIT`（起動時の解決の表）が確かめる（C11 の結果の確かめ）。


### AppearanceResolver（空・許される値）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C12 | C13 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ブランドカラーと字体の両方 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ ブランドカラー |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.3 | └ 字体 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 無い・空・空白（null・空・半角の空白1つ・半角の空白3つ・タブ・全角の空白・混ぜた空白の7個、1つずつ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ green の大文字と小文字・前後の空白の揺れ（4個、1つずつ） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ serif の大文字と小文字・前後の空白の揺れ（3個、1つずつ） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 許されるブランドカラーのすべて（blue・green・purple・orange。小文字の値と大文字の名前） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.5 | └ 許される字体のすべて（sans・serif。小文字の値と大文字の名前） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 許される値の大文字と小文字・前後の空白をランダムに揺らした文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 既定（blue・sans）で、警告しない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ green で、警告しない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ serif で、警告しない |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ その値で、警告しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `AppearanceResolverTest#missingOrBlankTakesDefault`（null） [Unit]
- C02: `AppearanceResolverTest#missingOrBlankTakesDefault`（空） [Unit]
- C03: `AppearanceResolverTest#missingOrBlankTakesDefault`（空白1つ） [Unit]
- C04: `AppearanceResolverTest#missingOrBlankTakesDefault`（空白3つ） [Unit]
- C05: `AppearanceResolverTest#missingOrBlankTakesDefault`（タブ） [Unit]
- C06: `AppearanceResolverTest#missingOrBlankTakesDefault`（全角の空白） [Unit]
- C07: `AppearanceResolverTest#missingOrBlankTakesDefault`（混ぜた空白） [Unit]
- C09: `AppearanceResolverTest#allowedBrandColorIgnoresCaseAndSpaces`（Green） [Unit]
- C10: `AppearanceResolverTest#allowedBrandColorIgnoresCaseAndSpaces`（前後に空白） [Unit]
- C12: `AppearanceResolverTest#allowedBrandColorIgnoresCaseAndSpaces`（前後にタブ） [Unit]
- C13: `AppearanceResolverTest#allowedBrandColorIgnoresCaseAndSpaces`（全角の空白と混ぜた大文字） [Unit]
- C15: `AppearanceResolverTest#allowedFontFamilyIgnoresCaseAndSpaces`（Serif） [Unit]
- C16: `AppearanceResolverTest#allowedFontFamilyIgnoresCaseAndSpaces`（前後に空白の SERIF） [Unit]
- C17: `AppearanceResolverTest#allowedFontFamilyIgnoresCaseAndSpaces`（前にタブ） [Unit]
- C18: `AppearanceResolverTest#everyBrandColorPasses`（BLUE） [Unit]
- C19: `AppearanceResolverTest#everyBrandColorPasses`（GREEN） [Unit]
- C20: `AppearanceResolverTest#everyBrandColorPasses`（PURPLE） [Unit]
- C21: `AppearanceResolverTest#everyBrandColorPasses`（ORANGE） [Unit]
- C22: `AppearanceResolverTest#everyFontFamilyPasses`（SANS と SERIF の2つを1列にした） [Unit]
- C23: `AppearanceResolverTest#shakingCaseAndSpacesGivesTheSameValue` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08〜C13 と C18〜C21 は C23（性質ベース）に包まれる。C19 は C08（green）と C11（GREEN）を同じ組で含む（C19 は値と名前の2つ、C08・C11 はそれぞれ1つ）。
- 消した: C08（green）と C11（GREEN）（残す側は C19）。C19 は `resolveBrandColor` に同じ文字（値の green と名前の GREEN）を渡し、同じ結果（GREEN・警告なし）を見る。C10・C12・C13 は空白の種類を示す例として、C09（Green）は大文字と小文字を混ぜた例として残した。
- 消した: C14（serif）（残す側は C22）。C22 は `resolveFontFamily` に同じ文字（値の serif）を渡し、同じ結果を見る。C15（Serif）は名前の SERIF と文字が違うため残した（字体には C23 に当たる性質ベースのテストが無い。ブランドカラーだけ）。


### AppearanceResolver（許されない値・ロケール・名前と既定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ブランドカラー | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ 字体 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 列挙の定義（値・既定・許される値の並び） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 両方 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 許されないブランドカラー（red・blue-ish・全角の blue・中に空白・山括弧つき・漏れの目印の6個、1つずつ） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 許されない字体（mono・monospace・serif-bold・blue の4個、1つずつ） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 既定のロケールがトルコ語・アゼルバイジャン語・リトアニア語で、大文字の許される値（4組、1つずつ） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 任意の文字列と null（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 空白だけでない任意の文字列で、許される値に当たらないもの（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.7 | └ 揺らしたブランドカラー（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ blue で、警告する | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ sans で、警告する |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ ロケールにかかわらず、その値で警告しない。許される値の並びの文字も変わらない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 小文字の値の並び・既定・許される値の並びの文字が契約のとおり |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 例外を投げず、いつも許される値のどれか |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 既定で、警告する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ その値で、警告しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AppearanceResolverTest#disallowedBrandColorWarns`（red） [Unit]
- C02: `AppearanceResolverTest#disallowedBrandColorWarns`（blue-ish） [Unit]
- C03: `AppearanceResolverTest#disallowedBrandColorWarns`（全角） [Unit]
- C04: `AppearanceResolverTest#disallowedBrandColorWarns`（中に空白） [Unit]
- C05: `AppearanceResolverTest#disallowedBrandColorWarns`（山括弧） [Unit]
- C06: `AppearanceResolverTest#disallowedBrandColorWarns`（漏れの目印） [Unit]
- C07: `AppearanceResolverTest#disallowedFontFamilyWarns`（mono） [Unit]
- C08: `AppearanceResolverTest#disallowedFontFamilyWarns`（monospace） [Unit]
- C09: `AppearanceResolverTest#disallowedFontFamilyWarns`（serif-bold） [Unit]
- C10: `AppearanceResolverTest#disallowedFontFamilyWarns`（blue） [Unit]
- C14: `AppearanceResolverTest#independentOfDefaultLocale`（tr-TR・SERIF） [Unit]
- C15: `AppearanceResolverTest#independentOfDefaultLocale`（tr-TR・PURPLE） [Unit] — 字体として判定されない値のため、ブランドカラーの判定に回る
- C16: `AppearanceResolverTest#independentOfDefaultLocale`（az-AZ・SERIF） [Unit]
- C17: `AppearanceResolverTest#independentOfDefaultLocale`（lt-LT・ORANGE） [Unit]
- C18: `AppearanceResolverTest#namesAndDefaults` [Unit]
- C19: `AppearanceResolverTest#anyInputAlwaysGivesAnAllowedValue` [Prop]
- C20: `AppearanceResolverTest#nonMatchingNonEmptyValueTakesDefaultWithWarning` [Prop]
- C21: `AppearanceResolverTest#shakingCaseAndSpacesGivesTheSameValue` [Prop]（空・許される値の表の C23 と同じテスト。ロケールと並べるため再掲）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C11〜C13（`itemsAreJudgedSeparately`）（残す側は C01・C07 と、表「AppearanceResolver（空・許される値）」の C15）。3つの呼び出しは、それぞれ C01（red）・C07（mono）・C15（Serif）と同じ部品に同じ文字を渡して同じ結果を見る。項目を別々に判定することは `AppearanceServiceTest#onlyTheDisallowedItemWarns` が警告の数まで確かめる。
- C01〜C10 は C20（性質ベース）に包まれる。値の表は例の明示の役のため、消す候補とまではしない。
- C15 の列の振り分け: PURPLE は字体の値に無いため、ブランドカラーとして判定される [要確認: 列の IN-1 は C15 をブランドカラー、C14・C16 を字体とした]。
- C18 の許される値の並びの文字は、C14〜C17 でも同じく確かめる（ロケールの影響を受けないことの確かめのため、重複は弱い）。


### AppearanceService・起動したアプリ（見た目の設定の起動時の解決と警告のログ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[層]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 部品を直接作る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ アプリを起動し、GET /api/appearance を呼ぶ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[設定の値（ブランドカラー・字体）]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 両方無い | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 両方空 |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 両方空白 |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 前後に空白のある許される値と、大文字の許される値 |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.5 | └ 両方許されない（漏れの目印つき） |  |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 両方許されない（red・mono） |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-2.7 | └ ブランドカラーだけ許されない |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ current() を何度も呼ぶ・要求を何度も送る |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-1 | **[解決の結果・応答]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ blue と sans | ◯ |  | ◯ |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ green と serif |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ blue と serif |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 毎回同じインスタンス |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 200 で本文が brandColor・fontFamily の2つだけ、blue と sans |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 200 で blue と sans |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.7 | └ 200 で本文が2つだけ、green と serif |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.8 | └ 応答の本文に設定した値が出ない |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2 | **[警告のログ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 警告しない | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ | ◯ |
| OU | OU-2.2 | └ 項目ごとに1回（2回）で、キーと値が設定の名前・既定・許される値の並びだけ |  |  | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 許されない項目だけ1回 |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ スタックトレース・引数が無く、設定した値を含まない |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ 2回の後、呼んでも要求しても増えない |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-2.6 | └ ログの全体に設定した値が出ない |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `AppearanceServiceTest#defaultsWithoutSetting` [Unit]
- C02: `AppearanceServiceTest#allowedValuesAreTaken` [Unit]
- C03: `AppearanceServiceTest#twoDisallowedValuesWarnTwice` [Unit]
- C04: `AppearanceServiceTest#onlyTheDisallowedItemWarns` [Unit]
- C05: `AppearanceServiceTest#warningRevealsNoConfiguredValue` [Unit]
- C06: `AppearanceServiceTest#resolvesOnlyOnce` [Unit]
- C07: `AppearanceServiceTest#blankValuesDoNotWarn` [Unit]
- C08: `AppearanceStartupIT#disallowedValuesWarnOncePerItem` [IT] — 起動・要求のくり返し・停止の後のログの確かめを1列にした
- C09: `AppearanceStartupIT#configuredStringsDoNotLeak` [IT]
- C10: `AppearanceStartupIT#noSettingWarnsNothing` [IT]
- C11: `AppearanceStartupIT#allowedValuesArePassedOn` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C08 は C03・C05・C06 の組（2回の警告・キーと値・値の非表示・くり返しても増えない）を IT で一度に見る。IT は JSON のログと起動の引数の結び付けを確かめるため価値がある。単体の C03・C05・C06 は同じ入力（両方許されない）を3つに分けており、1つにまとめられる（まとめる候補）。 段4の理由: C03・C05・C06 は同じ入力で別の確認事項（警告の数・値の非表示・くり返しの解決）を見るテストで、どれも他方に含まれず、1つのメソッドにすると流れるケースの数が減る。データだけが違う同じ形のテストでもない。C08 は層が違う（IT）。
- 残した（まとめない）: C03 と C05 は同じ入力（漏れの目印つきの許されない値）で、OU だけが違う（同じ層。まとめる候補）。C05 と C09 は設定した値の非表示を単体と IT で見る（秘密の扱いに近い確かめのため、まとめる候補）。 段4の理由: C03 と C05 は同じ入力で別の確認事項を見るテストで、1つのメソッドにすると流れるケースの数が減る。C05 と C09 は層が違い（単体と、起動の引数から JSON のログまでを見る IT）、どちらも他方に含まれない。
- C01（null）と C10（空）、C02 と C11 は単体と IT で近い組（値の形が少し違う）。IT は起動の引数からの結び付けと応答を見るため価値がある。
- C01・C07 は `AppearanceResolverTest#missingOrBlankTakesDefault` の null・空白の列と同じ値（ここは警告のログまで見る）。


### GET /api/appearance（公開の範囲・応答・ヘッダー・監査・接続）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[方法]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ GET | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ POST |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ PUT |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ PATCH |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ DELETE |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ OPTIONS |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ HEAD |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2 | **[トークン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 無し | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ 有効（管理でない利用者） |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.3 | └ 期限切れ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 書き換えた |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 無しと有効の両方 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ /api/appearance | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-3.2 | └ 末尾に斜線 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ 下に別の道 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 200 で JSON、本文が brandColor・fontFamily の2つだけで、blue と sans | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 401 AUTHENTICATION_REQUIRED |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ 401 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 405 METHOD_NOT_ALLOWED で、Allow に GET |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 200 で本文が空 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 200 で本文が2つだけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.8 | └ 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-2 | **[事後の状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 監査の行が増えない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.2 | └ 内部DB の接続を借りた回数が増えない（3回の GET） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AppearanceApiIT#anonymousGetReturnsTheDefaults` [IT]
- C02: `AppearanceApiIT#anonymousPostIsUnauthorized` [IT]
- C03: `AppearanceApiIT#otherMethodsWithValidTokenAreNotAllowed`（POST） [IT]
- C04: `AppearanceApiIT#otherMethodsWithValidTokenAreNotAllowed`（PUT） [IT]
- C05: `AppearanceApiIT#otherMethodsWithValidTokenAreNotAllowed`（PATCH） [IT]
- C06: `AppearanceApiIT#otherMethodsWithValidTokenAreNotAllowed`（DELETE） [IT]
- C07: `AppearanceApiIT#otherMethodsWithoutTokenAreUnauthorized`（PUT） [IT]
- C08: `AppearanceApiIT#otherMethodsWithoutTokenAreUnauthorized`（PATCH） [IT]
- C09: `AppearanceApiIT#otherMethodsWithoutTokenAreUnauthorized`（DELETE） [IT]
- C10: `AppearanceApiIT#otherMethodsWithoutTokenAreUnauthorized`（OPTIONS） [IT]
- C11: `AppearanceApiIT#headIsNotPublic`（トークン無し） [IT]
- C12: `AppearanceApiIT#headIsNotPublic`（有効なトークン） [IT]
- C13: `AppearanceApiIT#tokensAreJudgedByTheExistingAuthentication`（期限切れ） [IT]
- C14: `AppearanceApiIT#tokensAreJudgedByTheExistingAuthentication`（書き換え） [IT]
- C15: `AppearanceApiIT#tokensAreJudgedByTheExistingAuthentication`（有効） [IT]
- C16: `AppearanceApiIT#trailingSlashIsNotPublic`（末尾の斜線） [IT]
- C17: `AppearanceApiIT#trailingSlashIsNotPublic`（下の道） [IT]
- C19: `AppearanceApiIT#noAuditEvent` [IT] — トークン無しと有効の2回の GET を1列にした
- C20: `AppearanceApiIT#anonymousGetBorrowsNoConnection` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C21（`AppearanceApiIT#healthStaysUnchanged`）（残す側は `HealthEndpointIT#upWithoutDetails`（common.md のヘルスチェックの表の C09））。どちらもアプリ全体（この機能の公開の決まりを含む）を起動し、ログインなしの /actuator/health が 200 で本文が status UP だけであることを見る。
- C01 と `AppearanceStartupIT#noSettingWarnsNothing`（起動時の解決の表の C10）は、どちらも空の設定で 200・blue・sans を見る（IT 同士。起動時の表の方は警告のログも見る）。C01 は Content-Type と項目の数も見るため、重複は部分的。
- 残した（まとめない）: C02 と C03 は同じ方法（POST）でトークンの有無が違う。C07〜C11・C13・C14・C16・C17 は認証の失敗の確かめで、決まりで必要なため消す候補にしない（API ごとの 401 の表は `ApiAccessConsistencyIT` にもある。まとめる候補）。 段4の理由: 認証の失敗の確かめは決まりで要り（中身は全部残す）、`ApiAccessConsistencyIT`（architecture.md）は判定の部品だけで全部の口を見る別の入口のテストで、起動の文脈も違う（見た目の設定を空にした構成）ため、1つのクラスにしても起動は減らない。
- 消した（2巡目 段3）: C18（`AppearanceApiIT#anonymousAnswerCarriesTheCommonHeaders`。ログインなしの応答の Cache-Control が no-store だけで、CSP・X-Content-Type-Options・X-Frame-Options・Referrer-Policy を持つ）。残す側は `ExposureIT.SecurityHeaders#headersOnEveryResponse`（config.md）。セキュリティのヘッダーは `SecurityConfig` の headers が道によらずすべての応答に付け、Cache-Control は `CacheControlFilter` が道で決める（`/api` の下は no-store。見た目の設定の口は自分で Cache-Control を付けない）。残す側はログインなしの `/api` の応答（説明ページの 200 と存在しない API の 404）で、同じヘッダーの全体（CSP は決まった値そのもの）と Cache-Control が no-store だけであることを確かめる。


### AppearanceSecurityContributor（公開の決まりの順）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[部品の並び]** |  |  |
| IN | IN-1.1 | └ この部品だけ | ◯ |  |
| IN | IN-1.2 | └ 既存・テスト・予定の順の部品と並べる |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.1 | └ 順が 410 で、400 台にあり、テストの決まりが使う 50 の倍数でない | ◯ |  |
| OU | OU-1.2 | └ 重ならず、最後に並ぶ |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AppearanceSecurityContributorTest#orderIs410` [Unit]
- C02: `AppearanceSecurityContributorTest#sortsAfterEveryOtherContributor` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C03（`AppearanceSecurityContributorTest#duplicateOrderIsRejected`）（残す側は `SecurityExtensionValidatorTest#duplicateOrderFails`（common.md））。同じ部品（`sortedContributors`）の同じ分岐（順の重なりで IllegalStateException と重なった値の名指し）を通る。この部品の順が 410 であることは C01 が確かめる。
