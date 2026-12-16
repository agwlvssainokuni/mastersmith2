# 画面の共通の部品（shared）のテストの PCL

`frontend/src/shared/` の下のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数のテストも、画面の側のテストとして `[UI]` にします）。

1つのテストのメソッドの中で、同じ同値の組（例: 空白だけの文字の言い換え）を複数の `expect` で並べているものは、1列にまとめます。境界の値・別の分岐に当たるものは列を分けます。

`src/shared/named-admin/`（グループとロールの管理の共通の部品）には、自分のテストのファイルがありません。その振る舞いは `docs/pcl/frontend/groupadmin.md`（と roleadmin）の表で確かめています。2つの機能に共通のテストは、`src/shared/named-admin/testing/` の補助（`describeNamedAdminListPage` など）にまとめ、各機能のテストのファイルが機能ごとの違いを渡して呼びます（段4）。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `validation/codePoints.test.ts` | [UI]・[Prop] |
| `validation/validateAdminName.test.ts` | [UI]・[Prop] |
| `validation/validateDisplayName.test.ts` | [UI]・[Prop] |
| `validation/validatePassword.test.ts` | [UI]・[Prop] |
| `validation/searchText.test.ts` | [UI]・[Prop] |
| `api-client/apiError.test.ts` | [UI] |
| `api-client/apiError.problem.test.ts` | [UI] |
| `api-client/apiError.matcher.test.ts` | [UI] |
| `api-client/json.test.ts` | [UI] |
| `api-client/fieldErrors.test.ts` | [UI]・[Prop] |
| `api-client/apiClient.test.ts` | [UI]・[Prop] |
| `api-client/apiClient.download.test.ts` | [UI] |
| `api-client/adminForbidden.test.ts` | [UI]・[Prop] |
| `format/dateTimeInput.test.ts` | [UI] |
| `format/formatInstantToMinutes.test.ts` | [UI]・[Prop] |
| `format/timeZone/formatInstant.test.ts` | [UI] |
| `format/timeZone/instantText.test.ts` | [UI] |
| `format/timeZone/parseLocalDateTime.test.ts` | [UI] |
| `format/timeZone/wallClock.test.ts` | [UI] |
| `format/timeZone/timeZoneGate.test.ts` | [UI] |
| `format/timeZone/conversionProperties.test.ts` | [Prop] |
| `format/timeZone/conversionBoundary.test.ts` | [UI] |
| `format/timeZone/conversionPerformance.test.ts` | [UI] |
| `format/timeZone/offsetLabel.test.ts` | [UI]・[Prop] |
| `paging/paging.test.ts` | [UI]・[Prop] |
| `row-actions/rowActionsName.test.ts` | [UI] |
| `row-actions/rowActionsName.property.test.ts` | [Prop] |
| `latest-load/latestLoad.test.ts` | [UI] |
| `slow-notice/useSlowNotice.test.tsx` | [UI] |
| `app-icon/AppIcon.test.tsx` | [UI] |
| `download/saveFile.test.ts` | [UI] |
| `page-size/PageSizeSelect.test.tsx` | [UI] |
| `null-value/NullValue.test.tsx` | [UI] |
| `scroll-region/ScrollRegion.test.tsx` | [UI] |
| `modal/afterModalClosed.test.ts` | [UI] |
| `modal/useAfterModalClosed.test.tsx` | [UI] |
| `modal/ConfirmDialog.test.tsx` | [UI] |
| `unsaved-guard/LeaveConfirmDialog.test.tsx` | [UI] |
| `unsaved-guard/useUnsavedGuard.test.tsx` | [UI] |
| `tree/SharedTreeView.test.tsx` | [UI] |

パスは `frontend/src/shared/` からの相対です。`src/shared/named-admin/` にはテストのファイルがありません（共通のテストの補助は `named-admin/testing/` にあり、各機能のテストのファイルから呼ばれます）。

## 表の目次

1. 文字の数え方（`countCodePoints`・`utf8ByteLength`）（9 列）
2. 前後の空白の除き方（`trimDisplayName`・`isWhiteSpaceCodePoint`）（7 列）
3. 管理の名前の確かめ（`validateAdminName`・`remainingAdminNameLength`）（20 列）
4. 氏名の確かめ（`validateDisplayName`）（10 列）
5. パスワードの確かめ（`validateNewPassword`・`validatePasswordConfirmation`）（13 列）
6. 検索の文字の確かめ（`checkSearchInput`）（11 列）
7. 失敗の応答の変換（`toApiError`・`readErrorCode`・`readProblem`・`networkError`）（10 列）
8. 失敗の状態と code の読み取り（`responseStatus`・`isUnauthorized`・`codeMatcher`）（12 列）
9. 応答の本文の確かめと写し（`json`）（14 列）
10. 項目ごとの誤りの読み取り（`readFieldErrors`）（9 列）
11. API の呼び出し（`apiFetch`・`apiRequest`）（トークンと更新）（14 列）
12. API の呼び出し（`refreshSessionOnce`）（4 列）
13. API の呼び出し（言語の見出し `Accept-Language`）（5 列）
14. ダウンロード（`apiDownload`）（6 列）
15. 管理の API の権限なしの判定（`isAdminForbidden`）（13 列）
16. 日時の入力の初めの値と送る形（`formatInstantForInput`・`formatLocalDateTimeForInput`・`toLocalDateTimeWire`・`isLocalDateTimeText`）（25 列）
17. 分までの時点の書式（`formatInstantToMinutes`）（10 列）
18. 時点の書式（`formatInstant`）（22 列）
19. 時点の文字の読み取り（`parseInstantText`・`formatUtcInstant`）（書式と範囲）（27 列）
20. 時点の文字の読み取り（異常な入力）・保持・比べ（`parseInstantText`・`preserveInstant`・`compareInstants`）（21 列）
21. 時差なしの日時の読み取り（`parseLocalDateTime`）（書式と範囲）（27 列）
22. 時差なしの日時の読み取り（`parseLocalDateTime`）（夏時間・タイムゾーン・年の範囲）（9 列）
23. 壁時計の計算（`wallAt`・`offsetSecondsAt`・`instantCandidates` ほか）（16 列）
24. タイムゾーンの名前の判定と整形器の保持（`canInterpretTimeZone`・`getFormatter`）（25 列）
25. 時点の変換の横断（性質・境界・性能）（`formatInstant`・`parseLocalDateTime`・`compareInstants`・`preserveInstant`・`canInterpretTimeZone`）（12 列）
26. 時差のラベル（`timeZoneOffsetTextWith`・`timeZoneOffsetText`）（ラベルの値）（23 列）
27. 時差のラベル（`timeZoneOffsetTextWith`・`temporalFrom`）（呼び出しの回数・2つの道の一致・Temporal の判定）（12 列）
28. 管理の一覧のページ送りの計算（`pageCount`・`pageRange`・`correctedPage`・`pagerButtonDisabledAfter`）（20 列）
29. 行の「操作」のボタンの名前（`rowActionsName`）（10 列）
30. 最新の読み込みの見分け（`createLatestLoad`）（3 列）
31. 送信の待ちの案内（`useSlowNotice`）（5 列）
32. アプリのアイコン（`AppIcon`）（8 列）
33. ファイルの保存（`saveFile`）（2 列）
34. 1ページの件数の選択（`PageSizeSelect`）（6 列）
35. NULL の表示（`NullValue`）（5 列）
36. 横のスクロールの枠（`ScrollRegion`）（6 列）
37. Modal が閉じ終わった後の処理（`runAfterModalClosed`）（5 列）
38. 未保存の変更の確かめの Modal（`LeaveConfirmDialog`）（6 列）
39. 未保存の変更の確かめの口（`useUnsavedGuard`・`shouldBlockNavigation`）（17 列）
40. 共有の木（`SharedTreeView`）（12 列）
41. Modal が閉じ終わった後の処理を画面の寿命に結ぶフック（`useAfterModalClosed`）（3 列）
42. 確かめの Modal の骨組み（`ConfirmDialog`）（5 列）

## 重複候補の要約

- 全体で 42 枚の表・499 列（2巡目 段2 の前は 40 枚の表・488 列。重複を消す前は 497 列）。段3で、同じ層で包まれる列を 9 列消した（下の1〜5のすべてと、`apiError` の C01、`validatePasswordConfirmation` の後ろの空白、`formatInstant` の純粋さ、`createLatestLoad` の C01）。同じ IN と OU の組（または一方が他方を包む組）として挙げた列の組は 28 組。これとは別に、例の列が同じファイルの性質ベースのテストに包まれる組が多くの表にある（性質ベースは決まりで必要なため消さず、例の列は「まとめる候補」として各表に書いた）。
- 段4（重複をまとめる）の結果: 消した列・まとめた列は無い（テストの件数は 478 のまま）。補助の写しを1つにした（確かめは変えない）: `apiError`・`apiError.problem` の `response` と `apiClient` の `jsonResponse`（どれも problem+json の応答を作る）、`apiClient.download` の中の同じ形の応答を、`src/shared/testing/apiResponses.ts` の `problemJsonResponse` にした。まとめる候補は各表の変換メモに「残した（まとめない）」と理由を書いた（26 か所。多くは性質ベースの例の列と、包みと土台の別の関数の重なり）。`docs/pcl/frontend/tables.md` の `useRowWrite` の2列を、この共通の部品の `useSlowNotice` の表に含まれるとして消した。
- 2巡目 段2（本体のコードの整理）で、機能ごとの写しをまとめた共通の部品のテストを足した（列を11足した。消した列は無い）: `isUnauthorized`（3 列。表 8）、`useAfterModalClosed`（3 列。表 41）、`ConfirmDialog`（5 列。表 42）。それぞれを使う機能の画面のテストは変えていない。
- 目立つもの（同じ層で、消す候補にしてよいもの）:
  1. `apiError#omits the code when the body is not Problem Details` の JSON でない本文と `apiError problem details#has no problem when the body cannot be read as JSON`（同じ入力・同じ失敗の値。後者が包む）。→ 前者の JSON でない本文の確かめを消した。
  2. `reading the body#throws a network error when the body is not JSON`（`readJson`）と `reading the body#reads and converts the body, or throws a network error on a wrong shape` の JSON でない本文（`readBody` は `readJson` を使う）。→ 後者の JSON でない本文の確かめを消した。
  3. `apiClient#throws a typed error for a failed response and for a failed connection` の応答の失敗と `apiClient problem details and download#rejects with the Problem Details body attached to the error`（後者が包む）。→ 前者の応答の失敗の確かめを消し、名前を `throws a typed error for a failed connection` に直した。
  4. `parseLocalDateTime#returns gap for a time skipped by daylight saving time` と `parseLocalDateTime#ignores overlapChoice for a time that is not repeated` の飛ばされる時刻（後者が包む）。→ 前者を消した。
  5. `timeZoneOffsetTextWith call counts#creates at most one formatter and calls formatToParts at most once per name on the intl path` と、すぐ後の `... for each of all the names on the intl path, as the options builder does without Temporal`（後者が包む）。→ 前者を消した。
- 包みの関数と土台の関数で同じ値を重ねて確かめるもの（包みの側を代表に絞る「まとめる候補」）: → 段4: 残した（まとめない）。包みの関数と土台の関数は別の関数の表で、包みの側の行を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
  - `isLocalDateTimeText#rejects %s`（8 値）と `parseLocalDateTime#refuses the format`・`#refuses the range` の同じ値。
  - `formatInstantForInput`・`formatInstantToMinutes` の時差・日付をまたぐ・読めない値と `formatInstant` の同じ組。機械のタイムゾーンで変わらないことも3か所（`formatInstantForInput`・`formatInstantToMinutes`・`conversion boundary`）。
  - `timeZoneOffsetTextWith` の解釈できない名前・文字でない値と `timeZoneGate#rejects` の同じ値。分の時差の地域は `formatInstant`・`wallClock`・`offsetLabel` の3つの層で重なる。
- 他のファイルとの重なり: `validateAdminName`・`checkSearchInput`・`rowActionsName`・`createLatestLoad`・`useSlowNotice` の境界と性質は、`docs/pcl/frontend/groupadmin.md` の名前の Modal・候補の Modal・行の操作・一覧の表が画面を通して重ねて確かめる。境界の網羅はこの共通の部品の側に任せ、画面の側を配線の代表に絞る候補。`SharedTreeView` の子の無い節に開閉を出さないことは `docs/pcl/frontend/mypermissions.md` の不具合の再現と重なる。

## 表

## 入力の確かめ（`validation`）

### 文字の数え方（`countCodePoints`・`utf8ByteLength`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ コードポイントの数（`countCodePoints`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ UTF-8 のバイトの数（`utf8ByteLength`） |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[文字列]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 空 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ ASCII だけ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ サロゲートペア（1つ・2つ） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 組になっていないサロゲート（単独・逆順・前後に ASCII） |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 結合文字（濁点・アクセント） |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 1〜4 バイトの文字 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ ランダムな文字列（組になっていないサロゲートを含む） |  |  |  |  |  | ◯ |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 0 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 文字の数どおり |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ サロゲートペアを1つ、単独のサロゲートも1つと数える |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 結合文字は別のコードポイントとして数える |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ `Array.from` の長さと常に一致 |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 文字ごとに 1〜4 バイト |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 単独のサロゲートは 3 バイト |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ `TextEncoder` の長さと常に一致 |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `countCodePoints#counts a surrogate pair as one and a lone surrogate as one`（空・ASCII・サロゲートペア・単独のサロゲート） [UI]
- C05: `countCodePoints#counts combining characters as separate code points` [UI]
- C06: `countCodePoints#always agrees with the length of Array.from` [Prop]
- C07: `utf8ByteLength#counts bytes like TextEncoder, including lone surrogates as three bytes`（1〜4 バイトの文字） [UI]
- C08: 同上（単独のサロゲート） [UI]
- C09: `utf8ByteLength#always agrees with the length of TextEncoder` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02〜C04 は C06（性質ベース）の特定の例、C07・C08 は C09 の特定の例。性質ベースのテストは決まりで必要なため消さない。例の列は、境界（単独のサロゲート）を読む人に示す価値があるため「まとめる候補」にとどめる。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。

### 前後の空白の除き方（`trimDisplayName`・`isWhiteSpaceCodePoint`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 前後に半角・全角・タブ・U+0085 の空白 | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 内側に全角の空白 |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 空白だけ・空 |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 前後に U+FEFF・U+200B |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ サーバーの White_Space の集合の各文字（`isWhiteSpaceCodePoint`） |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ U+FEFF・U+200B・英字（`isWhiteSpaceCodePoint`） |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ ランダムな文字列の前後にランダムな White_Space |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 前後の空白だけを除く | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 内側の空白を残す |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 空の文字 |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ U+FEFF・U+200B を除かない |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ 空白と判定する |  |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 空白と判定しない |  |  |  |  |  | ◯ |  |
| OU | OU-1.7 | └ 2回かけても同じ・端に空白が残らない・前後を付けない元と同じ結果 |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `trimDisplayName#removes the Unicode White_Space characters at both ends only`（前後・内側・空白だけと空） [UI]
- C04: `trimDisplayName#does not remove U+FEFF and U+200B, which are not White_Space` [UI]
- C05・C06: `trimDisplayName#uses the same set of characters as the server`（空白・空白でない） [UI]
- C07: `trimDisplayName#is idempotent, leaves no White_Space at the ends and keeps the inside` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 は C07（性質ベース）の例。C04 と C06 は同じ文字（U+FEFF・U+200B）を、除く関数と判定の関数の2つで確かめる（関数が別のため重複ではない）。

### 管理の名前の確かめ（`validateAdminName`・`remainingAdminNameLength`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空・空白だけ（半角・全角・タブ・改行） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 64 コードポイント |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 65 コードポイント |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ サロゲートペアで 64・65 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 前後の空白を除くと 64（全角を含む）・65 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 内側に制御文字（Cc）・U+2028・U+2029 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 内側・先頭に書式文字（Cf） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 書式文字と空白だけ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 書式文字だけで 65 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 書式文字と制御文字だけ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 書式文字だけで 64 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.12 | └ 書式文字と空白のランダムな組（見える文字を1つ足す・足さない） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ 内側の空白・記号（HTML の印・引用符） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.14 | └ 65 コードポイントの後ろに改行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.15 | └ 残りの文字数: 空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.16 | └ 残りの文字数: 前後に空白のある 52 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.17 | └ 残りの文字数: 66 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.18 | └ ランダムな文字列の前後にランダムな空白 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.19 | └ 上限の定数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ required | ◯ |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 受け付ける（undefined） |  | ◯ |  | ◯ | ◯ |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ tooLong |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ invalidCharacter |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 残り 64 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 残り 12（前後の空白を除いて数える） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 残り −2 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.8 | └ 前後の空白で結果が変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ 上限は 64 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `validateAdminName#returns required for an empty value and for white space only` [UI] — 空白の言い換えを1列にまとめた
- C02・C03: `validateAdminName#accepts 64 code points and rejects 65 as tooLong`（64・65） [UI]
- C04: `validateAdminName#counts a surrogate pair as one code point` [UI]
- C05: `validateAdminName#judges the length after removing white space at both ends, including the full-width space` [UI]
- C06: `validateAdminName#rejects Cc, U+2028 and U+2029 inside as invalidCharacter` [UI]
- C07: `validateAdminName#accepts format characters (Cf) such as U+200B, unlike the display name rule` [UI]
- C08: `validateAdminName#returns required for a name made only of format characters (Cf) and white space` [UI]
- C09〜C11: `validateAdminName#checks the invisible-only rule after tooLong and invalidCharacter, as the server does`（65・制御文字・64） [UI]
- C12・C13: `validateAdminName#returns required for any mix of format characters and white space, and accepts it with one visible character (property)`（見えない文字だけ・1つ足す） [Prop]
- C14: `validateAdminName#accepts inner spaces and symbols that the server accepts` [UI]
- C15: `validateAdminName#checks in the order of required, tooLong and invalidCharacter` [UI]
- C16〜C18: `validateAdminName#gives the remaining length after removing white space at both ends`（空・52・66） [UI]
- C19: `validateAdminName#does not change the result when white space is added at both ends (property)` [Prop]
- C20: `validateAdminName#accepts 64 code points and rejects 65 as tooLong`（定数） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08（書式文字と空白だけ → required）は C12（性質ベース）の例で、同じ IN・OU の組。性質ベースは消さないため、C08 は「まとめる候補」。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C11（書式文字だけで 64 → required）は C08 と同じ OU で、長さが上限ちょうどの点だけが違う。順の確かめ（C09・C10 と並べる）のため残す価値はある。
- 重複候補: C05 は C19（性質ベース）の例。C15 は C09・C10 と並べて順を確かめる。
- 重複候補（他のファイル）: `docs/pcl/frontend/groupadmin.md` の名前の Modal の C01〜C07（64・65・空・空白だけ・前後の空白・制御文字・書式文字）は、この表の C01〜C07 と同じ境界を画面を通して確かめる。境界の網羅はこの表に任せ、Modal の側は配線の代表に絞る候補。

### 氏名の確かめ（`validateDisplayName`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空・空白だけ（半角・全角・タブ） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 253・254 コードポイント（サロゲートペアの 254 を含む） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 255 コードポイント（サロゲートペアを含む） |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 前後の空白を除くと 254 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 内側に改行・タブ・書式文字（U+200B・U+FEFF） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 内側に半角・全角の空白・記号を含むふつうの氏名 |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 255 に改行（前・後） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 改行だけ |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ Cc・Cf・White_Space を含まない 1〜254 のランダムな氏名 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ 上限の定数 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ required | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 受け付ける |  | ◯ |  | ◯ |  | ◯ |  |  | ◯ |  |
| OU | OU-1.3 | └ tooLong |  |  | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ invalidCharacter（書式文字も拒否） |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 上限は 254 |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `validateDisplayName#returns required for an empty value and for white space only` [UI]
- C02・C03: `validateDisplayName#accepts 253 and 254 code points and rejects 255 as tooLong`（受け付ける・tooLong） [UI]
- C04: `validateDisplayName#judges the length after removing White_Space at both ends` [UI]
- C05: `validateDisplayName#returns invalidCharacter for line breaks, tabs and invisible characters inside` [UI]
- C06: `validateDisplayName#accepts a usual name, including inner spaces` [UI]
- C07・C08: `validateDisplayName#checks in the order of required, tooLong and invalidCharacter`（255 に改行・改行だけ） [UI]
- C09: `validateDisplayName#accepts every name of 1 to 254 code points without Cc, Cf or White_Space` [Prop]
- C10: `validateDisplayName#accepts 253 and 254 code points and rejects 255 as tooLong`（定数） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C06 は C09（性質ベース）の例。C06 は内側の空白を含み、性質ベースの範囲（White_Space を含まない）の外のため、重複ではない。
- `validateAdminName` の表と形が同じ（required・tooLong・invalidCharacter と順）で、上限と書式文字の扱いが違う。上限と許す文字の集合を引数にした `describe.each` にまとめる余地はあるが、関数が別のため優先は低い。

### パスワードの確かめ（`validateNewPassword`・`validatePasswordConfirmation`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[新しいパスワード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 11 コードポイント（ASCII・絵文字） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 12 コードポイント（ASCII・空白だけ・絵文字） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 72 バイト（3 バイトの文字・ASCII） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 73 バイト（3 バイトの文字と ASCII・ASCII・絵文字 19） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 1〜4 バイトの文字で、12 の前後と 72 バイトの前後 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 下限・上限の定数 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[確かめの入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 確かめが空（パスワードあり・なし） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 1文字違う |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 前に空白 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ NFC と NFD |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 同じ文字列 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.7 | └ NFC と NFD が違う文字列であることの前提 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ required | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ tooShort |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 受け付ける（前後の空白を除かない） |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ tooLong |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 下限 12・上限 72 バイト |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ mismatch |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.7 | └ 2つの文字列が違う |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `validateNewPassword#returns required for an empty password` [UI]
- C02・C03: `validateNewPassword#rejects 11 code points as tooShort and accepts 12`（11・12） [UI]、および `validateNewPassword#counts emoji as one character each (AC3.2.4)`（絵文字の 11・12） [UI]
- C04・C05: `validateNewPassword#accepts 72 bytes and rejects 73 bytes as tooLong`（72・73） [UI]、および同上の絵文字 19（73 バイト）
- C06: `validateNewPassword#changes the result exactly at the boundaries of 12 code points and 72 bytes` [Prop]
- C07: `validateNewPassword#rejects 11 code points ...`・`#accepts 72 bytes ...`（定数） [UI]
- C08: `validatePasswordConfirmation#returns required for an empty confirmation` [UI]
- C09・C10: `validatePasswordConfirmation#returns mismatch for one different character and for different spaces`（1文字・前） [UI] — 後ろの空白（元の C11）は段3で消した
- C12: `validatePasswordConfirmation#does not normalize the strings (NFC and NFD differ)`（mismatch） [UI]
- C13: `validatePasswordConfirmation#accepts the same string` [UI]
- C14: `validatePasswordConfirmation#does not normalize the strings (NFC and NFD differ)`（前提の確かめ） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 絵文字の 11・12・19 の例（`counts emoji as one character each`）は、C02・C03・C05 と同じ OU で、C06（性質ベース）にも絵文字が含まれる。`counts emoji ...` のメソッドは C06 に包まれるため「まとめる候補」（AC3.2.4 の名指しの例として残す理由はある）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 消した: C11（後ろに空白。残す側は C10）。`validatePasswordConfirmation` は空でなければ `confirmation !== password` の1つの比べで mismatch を返し、前・後の空白は同じ分岐を通る。後ろの空白の mismatch は `docs/pcl/frontend/preferences.md` の `checkPasswordChangeForm` の表（C13）でも確かめる。

### 検索の文字の確かめ（`checkSearchInput`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 254 コードポイント | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 255 コードポイント |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 前後に半角・全角の空白 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 空・空白だけ（半角・全角・タブ） |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ サロゲートペアで 254・255 |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 前後に空白のある 254 |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 内側に HTML の印・引用符 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ ランダムな文字列の前後にランダムな空白 |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 300 までのランダムな文字列 |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ 上限の定数 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 受け付け、前後の空白を除いた文字を返す | ◯ |  | ◯ |  | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ 受け付け、空の文字（検索なし） |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ tooLong |  | ◯ |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 前後の空白で結果が変わらない |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.5 | └ 受け付けた文字は常に 254 コードポイント以下 |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ 上限は 254 |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `checkSearchInput#accepts exactly 254 code points and rejects 255`（254・255） [UI]
- C03: `checkSearchInput#removes leading and trailing half-width and full-width spaces` [UI]
- C04: `checkSearchInput#treats spaces only as no search` [UI]
- C05・C06: `checkSearchInput#counts a surrogate pair as one code point`（254・255） [UI]
- C07: `checkSearchInput#counts after removing the spaces, so 254 characters with spaces around pass` [UI]
- C08: `checkSearchInput#returns the trimmed value without changing inner characters` [UI]
- C09: `checkSearchInput#gives the same result when spaces are added around` [Prop]
- C10: `checkSearchInput#never returns a value longer than 254 code points` [Prop]
- C11: `checkSearchInput#accepts exactly 254 code points and rejects 255`（定数） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C07 は C09（性質ベース）の例。性質ベースは消さないため「まとめる候補」。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補（他のファイル）: `docs/pcl/frontend/groupadmin.md` の候補の Modal の C02（255 コードポイントで送らない）は、この表の C02 と同じ境界を画面を通して確かめる。画面の側は配線の確かめとして1件あれば足りる。

## API の部品（`api-client`）

### 失敗の応答の変換（`toApiError`・`readErrorCode`・`readProblem`・`networkError`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[失敗の応答の本文]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ code の文字を持つ Problem Details |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ JSON でない（文字・HTML） |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ code の無い Problem Details（title だけ） | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ code が数 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 付け足しの項目（数・誤りの一覧）を持つ Problem Details |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.6 | └ オブジェクトでない JSON（配列・null） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 標準の項目を持たないオブジェクト |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 標準の項目の型が違う（status が文字） |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.9 | └ 標準の項目が status だけ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[関数]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ `toApiError` | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ `readErrorCode` |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ `readProblem` |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.4 | └ `networkError`（つながらない） |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1 | **[失敗の値]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 応答の失敗で、状態と code を持つ |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 応答の失敗で、状態だけ（code なし） | ◯ |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ code は undefined |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 通信の失敗（`kind: 'network'`） |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[Problem Details の本文]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 本文の全体（付け足しの項目を含む）を `problem` で渡す |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 列挙できる項目は kind・status・code だけで、JSON にしても変わらない（`problem` は列挙しない） |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ `problem` は undefined |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-2.4 | └ 標準の項目が1つだけでも Problem Details として読む |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C03: `apiError#omits the code when the body is not Problem Details`（code なし） [UI] — JSON でない本文（元の C02）は段3で消した
- C04: `apiError#omits the code when it is not a string` [UI]
- C05: `apiError#represents a failed connection as a network error` [UI]
- C06: `apiError problem details#passes the whole Problem Details body including the extra members` [UI]
- C07: `apiError problem details#keeps the enumerable shape of the error unchanged` [UI]
- C08: `apiError problem details#has no problem when the body cannot be read as JSON` [UI]
- C09〜C11: `apiError problem details#has no problem when the JSON body is not Problem Details`（配列と null・標準の項目なし・型違い） [UI]
- C12: `apiError problem details#reads a body with only a standard member as Problem Details`（title だけ・status だけ） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02（`apiError.test.ts`、JSON でない 500。残す側は C08）。C08 は HTML の 502 で同じ「JSON として読めない」分岐を通り、状態だけの失敗の値と `problem` が無いことを確かめる。
- 消した: C01 `apiError#reads the code of a Problem Details body`（残す側は C07）。どちらも code を持つ本文で同じ分岐を通り、C07 は `{kind, status, code}` を列挙の形と JSON の両方で確かめる。
- 重複候補: C03（code の無い title だけの本文）と C12 の title だけは、同じ本文を `toApiError` と `readProblem` で読む。関数が別のため重複ではない。

### 失敗の状態と code の読み取り（`responseStatus`・`isUnauthorized`・`codeMatcher`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `responseStatus` | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 2つの code を並べた `codeMatcher` |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.3 | └ `isUnauthorized` |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 応答の失敗（数の状態、並べた code） | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 通信の失敗 |  | ◯ |  |  |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-2.3 | └ 失敗の値でない（undefined・null・文字） |  |  | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |
| IN | IN-2.4 | └ 状態が文字の応答の失敗 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 並べていない code |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ code の無い応答の失敗 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 並べた code を持つ通信の失敗 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 状態 401 の応答の失敗（code の有無） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.9 | └ 状態 403 の応答の失敗 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 状態の数 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 並べた code |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ undefined |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ true |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.5 | └ false |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `responseStatus#returns the status of an error response` [UI]
- C02〜C04: `responseStatus#returns undefined for a network error or a value that is not an error response`（通信の失敗・失敗でない値・状態が文字） [UI]
- C05: `codeMatcher#returns a listed code` [UI]
- C06〜C09: `codeMatcher#returns undefined for unknown, missing or non-response codes`（並べていない・code なし・通信の失敗に code・通信の失敗と null と undefined） [UI]
- C10〜C12: `isUnauthorized#is true only for an error response with the status 401`（401・403・通信の失敗と undefined） [UI] — 同じメソッドの同値の組ごとに列を分けた（401 は code の有無を1列にした）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- 足した（2巡目 段2）: C10〜C12。groupadmin・roleadmin・useradmin・invitation と共通の一覧（named-admin）のフックが写していた `responseStatus(error) === 401` を `isUnauthorized` にまとめたため、その関数のテストを足した。各フックの 401 の扱いは、それぞれの画面のテスト（403 の表・401 で表示を閉じる確かめ）が確かめる（テストは変えていない）。

### 応答の本文の確かめと写し（`json`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `isObject`（オブジェクト・配列・null・文字） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `isInteger`（整数・小数・数の文字） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `isNullableString`・`isNullableBoolean`（null・その型・違う型） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `oneOf`（並べた文字・並べていない文字・数） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ `mapAll` |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ `readJson` |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.7 | └ `required` |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.8 | └ `readBody` |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.9 | └ `jsonInit`（メソッドと本文） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ すべての要素が写せる配列 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 写せない要素を含む配列 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 配列でない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ JSON の本文（正しい形） |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.5 | └ JSON でない本文 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 0（偽になる値） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.7 | └ undefined |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ JSON だが形が違う |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 判定が真・偽のとおり | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 写した値・読んだ値を返す |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  |  |
| OU | OU-1.3 | └ undefined |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 通信の失敗（`kind: 'network'`）を投げる |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  | ◯ |  |
| OU | OU-1.5 | └ メソッド・JSON の Content-Type・JSON の本文の要求 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `json type guards#accepts only non-array objects as objects`・`#accepts only integers`・`#accepts null or the given type for nullable guards`・`#accepts only listed strings` [UI] — 判定の真偽の例を1列にまとめた
- C05: `mapAll#converts every item` [UI]
- C06・C07: `mapAll#returns undefined when any item fails or the value is not an array`（写せない要素・配列でない） [UI]
- C08: `reading the body#reads a JSON body` [UI]
- C09: `reading the body#throws a network error when the body is not JSON` [UI]
- C10・C11: `reading the body#throws a network error when the value is undefined`（0・undefined） [UI]
- C12・C13: `reading the body#reads and converts the body, or throws a network error on a wrong shape`（正しい形・形の違い） [UI] — JSON でない本文（元の C14）は段3で消した
- C15: `jsonInit#builds a JSON request` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C14（`readBody` で JSON でない。残す側は C09）。`readBody` は `readJson` を呼んで結果を写すだけで、JSON でない本文は `readJson` の同じ分岐で通信の失敗を投げる。
- 機能ごとの API の包みのテスト（`groupAdminApi`・`myPermissionsApi` など）の「形の違う本文を通信の失敗にする」は、この表の C13 と同じ OU を機能の変換の関数ごとに確かめる（変換の関数は機能ごとに別のため重複ではない）。

### 項目ごとの誤りの読み取り（`readFieldErrors`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[本文の誤りの一覧]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 知っている項目の誤り2つ（本文に detail あり） | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 壊れた要素（文字・null・配列・型違い・理由なし）と知らない項目を含む |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 同じ項目の誤りが2つ |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 本文が無い・オブジェクトでない・一覧が無い・一覧が配列でない |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 本文と要素に detail・追跡の id |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 小文字の理由 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ ランダムな JSON の値・任意の値 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ ランダムな要素の一覧 |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[画面が知る項目]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 表示の設定の項目 | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ パスワードの項目 |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 知っている項目と理由を順に返す | ◯ |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 壊れた要素と知らない項目を落とす（知らない理由は残す） |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 同じ項目は最初の1つだけ |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 空の一覧 |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ detail・ほかの値を写さない |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 理由をサーバーが送ったままにする |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 例外を出さない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 返す項目は知っている名前だけで、理由は文字 |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `readFieldErrors#returns the known fields with their reasons in order` [UI]
- C02・C03: `readFieldErrors#drops broken items and fields that the screen does not know`（表示の設定・パスワード） [UI]
- C04: `readFieldErrors#keeps only the first error of the same field` [UI]
- C05: `readFieldErrors#returns an empty list when there is no problem or no list` [UI] — ループの値は同じ OU の同値の組として1列にまとめた
- C06: `readFieldErrors#does not copy the detail or any other value of the problem` [UI]
- C07: `readFieldErrors#keeps the reason as the server sent it` [UI]
- C08: `readFieldErrors#never throws for any JSON value or any value (property)` [Prop]
- C09: `readFieldErrors#returns only known field names without duplicates (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の本文にも detail があり、結果の一致で「detail を写さない」も暗に確かめる。C06 はこれを明示に確かめる（要素の detail・追跡の id も）ため、C01 の detail は外しても困らない。重複は弱い。
- 重複候補: C02〜C04 は C09（性質ベース）の例。性質ベースは消さないため「まとめる候補」。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。

### API の呼び出し（`apiFetch`・`apiRequest`）（トークンと更新）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ふつうの API | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 認証の API（ログイン・更新・ログアウト） |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 公開の API（外観・登録の確かめ・登録の完了） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ 公開の API に問い合わせを付けた道 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 公開の API に似た別の道（下位・複数形・大文字・末尾の `/`） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 200 | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ 401 `AUTHENTICATION_REQUIRED` の後に 200 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 401 `AUTHENTICATION_REQUIRED` が続く |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 401 `AUTHENTICATION_REQUIRED`（1回目） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 401 の別の code（`REFRESH_FAILED`） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 403 `ACCESS_DENIED` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ つながらない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.9 | └ 2〜6 件の要求が同時に 401 `AUTHENTICATION_REQUIRED`、その後は 200 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.10 | └ Problem Details（付け足しの項目あり）の 422 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[更新の結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 成功 |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 失敗 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[呼び方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `apiFetch` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-4.2 | └ `apiRequest` |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-1 | **[要求の見出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ Bearer のアクセストークンを付ける | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.2 | └ 同じオリジンの資格情報（`same-origin`） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ トークンを付けない |  | ◯ |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| OU | OU-2 | **[更新と送り直し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 更新しない |  | ◯ |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 1回だけ更新し、元の要求を送り直して 200 を返す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 1回だけ更新し、送り直しも 401 なら 401 を返す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 送り直さない（要求は1回） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 同時の 401 をまとめて更新は1回だけ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.6 | └ 送り直さない（道ごとに1回で 401 のまま） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[未認証の知らせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 知らせない |  |  | ◯ |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 1回知らせる |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[失敗の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 状態と code を持つ応答の失敗で失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.2 | └ 通信の失敗で失敗 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.3 | └ Problem Details の本文の全体を `problem` で渡す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `apiClient#sends the access token and the same-origin credentials` [UI]
- C02: `apiClient#never sends the token to the authentication APIs` [UI]
- C03: `apiClient#refreshes once and retries the original request after AUTHENTICATION_REQUIRED` [UI]
- C04: `apiClient#reports being unauthenticated when the retry is rejected again` [UI]
- C05: `apiClient#reports being unauthenticated when the refresh fails and does not retry` [UI]
- C06・C07: `apiClient#does not refresh on a 401 with another code or on a 403`（401 の別の code・403） [UI]
- C09: `apiClient#throws a typed error for a failed connection`（通信の失敗） [UI] — 段3で応答の失敗（元の C08）を消し、名前を直した
- C10: `apiClient#merges simultaneous 401s into a single refresh whatever their number` [Prop]
- C11: `apiClient tokenless public paths#never sends the token to the public APIs even with an access token` [UI]
- C12: `apiClient tokenless public paths#does not refresh or retry the public APIs on AUTHENTICATION_REQUIRED` [UI]
- C13: `apiClient tokenless public paths#judges a public path with a query string the same way` [UI]
- C14: `apiClient tokenless public paths#sends the token to similar but different paths` [UI]
- C15: `apiClient problem details and download#rejects with the Problem Details body attached to the error`（`apiClient.download.test.ts`） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C08（認証の API の 401 `AUTHENTICATION_FAILED` を `apiRequest` で読む。残す側は C15 と C02）。`apiRequest` は応答が成功でなければ道に関わらず同じ分岐で `toApiError` の値を投げ、C15 がそれを確かめる。認証の API ではトークンを付けない分岐は C02 が確かめる。ログインの失敗の同じ組は `features/auth/authApi.test.ts#turns a failed login into a typed error with the code` にも残る。
- 重複候補: C15 の `problem` の付き方は、「失敗の応答の変換」の表の C06（`toApiError` の単体）と同じ OU。C15 は `apiRequest` が `toApiError` を通すことの配線の確かめのため「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C02（認証の API にトークンを付けない）と C11（公開の API にトークンを付けない）は、同じ OU を別の道の集合で確かめる。道の判定が別の一覧のため重複ではない。
- 決まりで必要な認証の失敗の場合（C04・C05・C06・C07・C12）は消す候補にしない（残した）。

### API の呼び出し（`refreshSessionOnce`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前提]** |  |  |  |  |
| IN | IN-1.1 | └ 更新の口を登録し、更新は成功・失敗を順に返す | ◯ |  |  |  |
| IN | IN-1.2 | └ 401 の更新の途中に呼ぶ |  | ◯ |  |  |
| IN | IN-1.3 | └ 更新の口を登録していない |  |  | ◯ |  |
| IN | IN-1.4 | └ 2回呼ぶ（更新は成功） |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ 更新の結果（真・偽）を返し、呼んだ回数だけ更新する | ◯ |  |  |  |
| OU | OU-1.2 | └ 未認証を知らせない | ◯ |  |  |  |
| OU | OU-1.3 | └ 同時の更新を分け合い、更新は1回で、元の要求は 200 |  | ◯ |  |  |
| OU | OU-1.4 | └ 偽を返し、更新も要求もしない |  |  | ◯ |  |
| OU | OU-1.5 | └ 自分では要求を送らない |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `apiClient refreshSessionOnce#calls the registered refresh once and returns its result` [UI]
- C02: `apiClient refreshSessionOnce#shares the refresh with a simultaneous 401 refresh` [UI]
- C03: `apiClient refreshSessionOnce#returns false without registered handlers` [UI]
- C04: `apiClient refreshSessionOnce#never sends a request by itself` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 の「要求を送らない」は C01 でも暗に成り立つが、C01 は要求の数を見ていない。重複ではない。C02 は前の表の C10（同時の 401 をまとめる）と同じ仕組みを、`refreshSessionOnce` との組で確かめる（入口が違う）。

### API の呼び出し（言語の見出し `Accept-Language`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語を返す口]** |  |  |  |  |  |
| IN | IN-1.1 | └ 許す言語を返す | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ 登録していない |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 許す一覧の外の値（改行と見出しを含む） |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 登録の後に `resetApiClient` |  |  |  |  | ◯ |
| IN | IN-2 | **[要求]** |  |  |  |  |  |
| IN | IN-2.1 | └ 認証・公開・ふつうの API と、ダウンロード | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 呼ぶ側が言語の見出しを渡す |  | ◯ |  |  |  |
| OU | OU-1 | **[言語の見出し]** |  |  |  |  |  |
| OU | OU-1.1 | └ 口が返す言語を付ける | ◯ |  |  |  | ◯ |
| OU | OU-1.2 | └ 呼ぶ側の値を上書きしない |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 付けない |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `apiClient Accept-Language#adds the language of the resolver to every kind of request` [UI]
- C02: `apiClient Accept-Language#does not overwrite an Accept-Language given by the caller` [UI]
- C03・C04: `apiClient Accept-Language#adds nothing without a resolver or for a value out of the allowed list`（登録なし・一覧の外） [UI]
- C05: `apiClient Accept-Language#forgets the resolver on resetApiClient`（登録した後に付け、`resetApiClient` の後は付けない） [UI] — 前後の一連の流れを1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C05 の後半（登録なし・登録を忘れた後）は同じ OU-1.3。C05 は `resetApiClient` で忘れることが主の価値で、重複は弱い。

### ダウンロード（`apiDownload`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 200 で Content-Disposition あり | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 200 で独自の見出しあり |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 200 で見出し（Content-Disposition・独自の見出し）なし |  |  | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ 404 の Problem Details |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 200 だが本文を読めない |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 本文のバイトと Content-Disposition を返す | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 道どおりにアクセストークンを付けて要求する | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 応答の見出しのすべて（独自の見出し・Content-Type）を返し、返す項目は blob・Content-Disposition・見出しの3つ |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 独自の見出しは null |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ Content-Disposition は null |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 状態と code を持つ応答の失敗で失敗 |  |  |  |  | ◯ |  |
| OU | OU-1.7 | └ 通信の失敗で失敗 |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `apiClient problem details and download#receives the bytes and the Content-Disposition of a download with the access token` [UI]
- C02: `apiClient problem details and download#gives all the response headers with a download and keeps the other fields` [UI]
- C03: `apiClient problem details and download#gives headers without the custom header when the server does not send it` [UI]
- C04: `apiClient problem details and download#gives a null Content-Disposition when the header is missing` [UI]
- C05: `apiClient problem details and download#rejects a failed download with the code of the server` [UI]
- C06: `apiClient problem details and download#rejects as a network error when the body of a download cannot be read` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C04 は同じ IN（見出しの無い 200）で、OU が別の見出し（独自・Content-Disposition）。1つのテストにまとめる候補（同じ層・同じ入力）。 → 残した（まとめない）: 同じ入力で別の見出しを確かめる2つの it で、1つにするとケースの数が減る。

### 管理の API の権限なしの判定（`isAdminForbidden`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 管理の API の下 | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 管理の API の外・似た道・接頭辞の `/` の無い道・空 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 道が undefined |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ ランダムな道（管理の下・外） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[失敗の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 403 `ACCESS_DENIED` | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ code の無い 403 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 別の code・小文字の code の 403 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ `ACCESS_DENIED` で状態が 401・404・409・500 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 401 `AUTHENTICATION_REQUIRED` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 状態が文字の 403 `ACCESS_DENIED` |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ 通信の失敗（状態と code を持つものを含む） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.8 | └ 失敗の値でない（null・undefined・文字・数・配列・空のオブジェクト・真偽・シンボル） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.9 | └ ランダムな種類・状態・code |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.10 | └ 任意の値 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[定数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 接頭辞・code・状態の定数 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 真 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 偽 |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| OU | OU-1.3 | └ 例外を出さない |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |
| OU | OU-1.4 | └ 道・種類・状態・code がすべて当たるときだけ真 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 常に真偽の値 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.6 | └ 接頭辞 `/api/admin/`・`ACCESS_DENIED`・403 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `isAdminForbidden#is true only for a 403 ACCESS_DENIED under the admin API`（判定） [UI]
- C02: `isAdminForbidden#is false for a 403 outside the admin API and for similar paths` [UI]
- C03・C04: `isAdminForbidden#is false for a 403 without a code or with another code`（code なし・別の code） [UI]
- C05〜C07: `isAdminForbidden#is false for other statuses even with ACCESS_DENIED`（ほかの状態・401 の認証の code・状態が文字） [UI]
- C08: `isAdminForbidden#is false for a network failure` [UI]
- C09: `isAdminForbidden#is false without throwing for unknown values`（ループの値） [UI]
- C10: `isAdminForbidden#is true only for a 403 ACCESS_DENIED under the admin API`（定数） [UI]
- C11: `isAdminForbidden#is false without throwing for unknown values`（道が undefined） [UI]
- C12: `isAdminForbidden#is true exactly when the path, the status and the code all match (property)` [Prop]
- C13: `isAdminForbidden#returns a boolean without throwing for any value and any path (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C08 は C12（性質ベース）の例、C09 は C13 の例。性質ベースは消さない。例の列は、似た道・小文字の code・状態が文字など、ランダムでは出にくい境界を名指しする価値があり「まとめる候補」にとどめる。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 機能ごとの 403 の表（`docs/pcl/frontend/groupadmin.md` の 403 の表など）は、この判定を画面の配線を通して確かめる。決まりで必要なため消す候補にしない。

## 日時の書式（`format`）

### 日時の入力の初めの値と送る形（`formatInstantForInput`・`formatLocalDateTimeForInput`・`toLocalDateTimeWire`・`isLocalDateTimeText`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 時点を入力の初めの値に（`formatInstantForInput`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 時差なしの日時を入力の値に・送る形に戻す |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 時差なしの日時の文字の判定（`isLocalDateTimeText`） |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 端数 0 桁 | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 端数 3 桁（判定は 1 桁） |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 端数 6 桁 |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 日・月末・年末・うるう日をまたぐ時点（東京・ニューヨーク） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 夏時間の終わりで重なる時刻の2つの時点 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 分の端数のある時差（カトマンズ・セントジョンズ） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 読めない値（ありえない日時・HTML の印・空） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 解釈できないタイムゾーン |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 機械の既定のタイムゾーンを UTC・東京に替える |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 別の形の文字（時差付き・区切りが `T`・`/`・ありえない日時） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 夏時間で飛ばされる時刻 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 区切りが `T` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 秒を省く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.14 | └ 全角の数字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.15 | └ 平年の 2 月 29 日 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.16 | └ 24 時 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.17 | └ 端数 7 桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.18 | └ SQL の差し込みに見える末尾 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.19 | └ 空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 端数の桁を返されたまま保つ（落とさない・丸めない） | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 日付を正しく進める・戻す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 2つの時点が同じ壁時計の文字になる |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 分の端数の時差で正しい壁時計の文字 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 元の文字をそのまま返す |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 機械の既定のタイムゾーンで結果が変わらない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 入力の値と送る形を行き来して元に戻る |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 判定は真 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 判定は偽 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `formatInstantForInput#keeps the fraction digits of %s as returned (0, 3 and 6 digits)`（0・3・6 桁） [UI] — `it.each` の引数ごとに列を分けた
- C04: `formatInstantForInput#moves the date at the day boundary, month end, year end and leap day` [UI] — 日付をまたぐ同じ同値の組の例を1列にまとめた
- C05: `formatInstantForInput#gives the same wall clock text for both instants of an overlapping time` [UI]
- C06: `formatInstantForInput#uses offsets with minute fractions` [UI]
- C07: `formatInstantForInput#returns the original text for an unreadable value or a zone that cannot be interpreted`（読めない値） [UI]
- C08: 同上（解釈できないタイムゾーン） [UI]
- C09: `formatInstantForInput#does not depend on the machine default time zone (UTC on CI, Asia/Tokyo locally)` [UI]（4つの関数をまとめて呼ぶ）
- C10〜C12: `formatLocalDateTimeForInput and toLocalDateTimeWire#turns %s into the input text without losing the fraction`（0・3・6 桁） [UI]
- C13: `formatLocalDateTimeForInput and toLocalDateTimeWire#returns a text of another shape as it is` [UI]
- C14〜C16: `isLocalDateTimeText#accepts %s`（端数 0・1・6 桁） [UI]
- C17: `isLocalDateTimeText#accepts a time that a daylight saving time change skips (no zone for this type)` [UI]
- C18〜C25: `isLocalDateTimeText#rejects %s`（`T`・秒なし・全角・平年の 2/29・24 時・7 桁・差し込み・空） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: `isLocalDateTimeText` は中で `parseLocalDateTime` を固定のタイムゾーンで呼ぶ（`dateTimeInput.ts`）。C18〜C25 の拒否の値（`T`・秒なし・全角・平年の 2/29・24 時・7 桁・空）は、「時差なしの日時の読み取り（書式と範囲）」の表の同じ値の列と同じ IN・OU の組（関数の層が1つ違うだけ）。薄い包みのため、`isLocalDateTimeText` の側は代表の1〜2件に絞る候補。
- 重複候補: C01〜C06 は `formatInstant` の表の端数・日付をまたぐ・重なる時刻・分の時差の列と同じ組を、壁時計の部分だけ切り出して確かめる。`formatInstantForInput` は `formatInstant` の包みのため、代表に絞る候補。
- 重複候補: C09 と `conversion boundary#gives the same results whatever the machine TZ (%s) and browser language`、`formatInstantToMinutes#does not depend on the machine default time zone` は、機械のタイムゾーンで結果が変わらないことを関数ごとに確かめる。土台の関数（`formatInstant`・`parseLocalDateTime`）で確かめていれば包みの側は重なる。決まり（時刻に依存する処理のテスト）に関わるため「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。

### 分までの時点の書式（`formatInstantToMinutes`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[時点とタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 東京 | ◯ |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-1.2 | └ ニューヨーク（端数 6 桁の時点） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ カトマンズ（分の時差） |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ UTC |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 年をまたぐ時点 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 読めない時点（文字・空） |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 解釈できないタイムゾーン（知らない名前・固定の時差） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ 機械の既定のタイムゾーンを3つに替えて、コルカタで書く |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 1990〜2100 年のランダムな時点 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ タイムゾーンを省いた呼び出し（型の検査） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 日付・時・分と時差（秒と端数を落とす） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |
| OU | OU-1.2 | └ 元の文字をそのまま返す |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ 機械の既定のタイムゾーンで結果が変わらない |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 型の検査で止まる（既定のタイムゾーンを持たない） |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `formatInstantToMinutes#keeps the date, hour, minute and offset in the given zone`（東京・ニューヨーク・カトマンズ・UTC） [UI]
- C05: `formatInstantToMinutes#moves the date at the day boundary` [UI]
- C06: `formatInstantToMinutes#returns the original text for an unreadable instant` [UI]
- C07: `formatInstantToMinutes#returns the original text for a zone that cannot be interpreted` [UI]
- C08: `formatInstantToMinutes#does not depend on the machine default time zone` [UI]
- C09: `formatInstantToMinutes#always returns a string of the minute form or the original text` [Prop]
- C10: `formatInstantToMinutes#requires the time zone argument at the type level (no implicit default)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C07 は `formatInstant` の表の同じ組（時差・日付をまたぐ・読めない・解釈できない）を、分までに切った形で確かめる（`formatInstantToMinutes` は `formatInstant` の包み）。切り方（秒と端数を落とす）の確かめは C01・C02 で足り、C03〜C07 は包みの側では代表に絞る候補。
- C09 の性質ベースのテストのテスト名は「元の文字」も含むが、生成する時点はすべて読めるもので、元の文字を返す場合は出ない。

### 時点の書式（`formatInstant`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[時点とタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ UTC の 15 時（東京で翌日） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 月末をまたぐ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 年末をまたぐ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ うるう日に入る |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 真夜中を戻る（ニューヨーク） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 夏時間の始まりの直前・直後と、終わりの重なる時刻の2つ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 分の時差（カトマンズ・アデレード・セントジョンズ）と UTC |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 秒の端数のある昔の時差（1800 年の東京） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 端数 0・3 桁・末尾 0 の 3 桁・6 桁・すべて 0 の 6 桁 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.10 | └ 桁の数を指定（多い・少ない・0・大きすぎる） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.11 | └ 読めない文字（HTML の印・ありえない日付・差し込み・空） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.12 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.13 | └ 解釈できないタイムゾーン（固定の時差・知らない名前で読めない時点・undefined） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.14 | └ 表示の年が 9999 を超える（コルカタ）・超えない（UTC） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.16 | └ ブラウザの言語がほかの数字を使う（アラビア語・エジプト） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[ok の文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 日付を正しく進める・戻す | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 時点ごとの時差を使う |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 時差の分を保つ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 時差の秒は 0 でないときだけ書く |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 端数を落とさず丸めない |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| OU | OU-1.6 | └ 指定の桁が長いときだけ 0 を足す（短い指定で削らない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ UTC の年 9999 は書ける |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ ASCII の数字だけで書く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[ok でない結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ unreadable で、元の文字をそのまま持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-2.2 | └ unreadable で、元の文字は空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ invalid-time-zone（時点を見る前に返す） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01〜C05: `formatInstant#crosses the date line: %s`（翌日・月末・年末・うるう日・真夜中を戻る） [UI]
- C06: `formatInstant#uses the offset of each instant around a daylight saving time change` [UI]
- C07〜C10: `formatInstant#keeps the minutes of the offset of %s`（カトマンズ・アデレード・セントジョンズ・UTC） [UI]
- C11: `formatInstant#shows the seconds of a historical offset only when they are not zero` [UI]
- C12〜C16: `formatInstant#does not drop or round the fraction %j`（0・3・末尾 0 の 3・6・すべて 0 の 6 桁） [UI]
- C17: `formatInstant#pads the fraction with zeros only when the given digits are longer` [UI]
- C18: `formatInstant#returns the unreadable raw text unchanged, even when it looks like markup`（文字） [UI]
- C19: 同上（null） [UI]
- C20: `formatInstant#reports an invalid time zone before looking at the instant` [UI]
- C21: `formatInstant#treats a display year beyond 9999 as unreadable` [UI]
- C23: `conversion boundary#writes ASCII digits even when the browser language uses other digits`（`conversionBoundary.test.ts`） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C22 `formatInstant#is the same on every call (pure)`（残す側は「時点の変換の横断」の表の C02）。性質ベースが任意の時点と名前で `formatInstant` を2回呼び、同じ結果を確かめる。
- 重複候補: C06 の重なる時刻の2つの時点は、「壁時計」の表の重なる時刻の列（`instantCandidates`）と「時差なしの日時の読み取り」の重なりの列の逆の向き。向きが違うため重複ではない。
- 重複候補: C07〜C10 の分の時差は、「壁時計」の表の分の時差（`offsetSecondsAt`）と「時差のラベル」の表の分の時差と同じ地域・同じ時差を層ごとに確かめる。書く層（文字）と求める層（秒）は別の関数のため「まとめる候補」にとどめる。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C12〜C16 の端数を保つことは、「時点の変換の横断」の表の「端数の桁を両方向で保つ」（性質ベース）にも包まれる。例の列は「末尾 0 を落とさない」などの名指しの価値があり「まとめる候補」。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 性能の測り（`conversionPerformance.test.ts`）は「時点の変換の横断」の表に置いた。

### 時点の文字の読み取り（`parseInstantText`・`formatUtcInstant`）（書式と範囲）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[同じ時点の書き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 時差 `+00:00`・`Z`・`z`・正の時差・負の時差 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[端数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 0・1・2・3・6・9 桁 |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[拒む書き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 2 月 30 日・平年の 2 月 29 日・13 月・24 時・60 秒・年 0000 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 時差の時 24・時差の分 60 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 端数 10 桁・区切りが空白・時差なし・全角の数字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-3.4 | └ UTC の年が 0001 より前・9999 より後 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-4 | **[受ける境界]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ うるう年の 2 月 29 日・年の範囲の両端 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.2 | └ 長さの上限ちょうど・上限を1つ超える・書式の最長 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 同じ時点（秒）として読む | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 端数を書かれたまま保ち、UTC の文字に書き戻しても保つ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ null（読まない） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.4 | └ 読める |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 長さを書式より先に確かめる（上限ちょうどは書式で拒み、超えると拒み、最長の書式は読める） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `instantText#reads %s as the same instant (%s)`（`+00:00`・`Z`・`z`・正・負） [UI]
- C06〜C11: `instantText#keeps the fraction %j as written`（0・1・2・3・6・9 桁） [UI]
- C12〜C25: `instantText#refuses %s`（2/30・平年の 2/29・13 月・24 時・60 秒・年 0000・時差の時 24・時差の分 60・10 桁・空白・時差なし・全角・0001 より前・9999 より後） [UI]
- C26: `instantText#accepts February 29 in a leap year and the end of the year range` [UI]
- C27: `instantText#checks the length before the format (40 reaches the format check, 41 does not)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12（2 月 30 日）は、`formatInstant` の表の C18（読めない文字にありえない日付を含む）と同じ値を、読み取りと書式の層で確かめる。`formatInstant` は中で `parseInstantText` を使う（`formatInstant.ts`）ため、`formatInstant` の側のありえない日付は「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C06〜C11 は「時点の変換の横断」の表の「端数の桁を両方向で保つ」（性質ベース、0〜6 桁）に一部が包まれる（9 桁は性質ベースの範囲の外）。
- 重複候補: C12〜C17・C20〜C23 の拒む値は、「時差なしの日時の読み取り（書式と範囲）」の表の拒む値（2/30・平年の 2/29・13 月・24 時・60 秒・年 0000・全角・7 桁）と同じ同値の組だが、読む関数（時差付きの時点と時差なしの日時）が別のため重複ではない。

### 時点の文字の読み取り（異常な入力）・保持・比べ（`parseInstantText`・`preserveInstant`・`compareInstants`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[異常な入力（`parseInstantText`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 10 万文字 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 制御文字・script のタグ・単引用符・二重引用符・改行・サロゲートペア |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ null・数・undefined・オブジェクト |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[保持（`preserveInstant`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 端数付きの時点・時点でない文字・空 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[比べ（`compareInstants`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 時差の違う同じ時点 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 1 秒前・1 秒後 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 秒が同じで、端数の桁だけが違う同じ値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.4 | └ 秒が同じで、端数なしと端数ありの違い・端数の大小 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3.5 | └ 読めないのは左・右（null）・両方 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 例外を出さず null | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 元の文字をそのまま返す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 順は 0（同じ） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 順は −1・1（文字の順ではなく時点の順、端数なしは 0 とみなす） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ unreadable と、読めない側（a・b・both） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C11: `instantText#refuses the abnormal input: %s`（10 万文字・制御文字・script・単引用符・二重引用符・改行・サロゲートペア・null・数・undefined・オブジェクト） [UI]
- C12: `instantText#preserves the raw text as it is` [UI]
- C13〜C15: `instantText#compares instants as points in time, not as text`（同じ・前・後） [UI]
- C16〜C18: `instantText#compares by the fraction when the seconds are equal and treats a missing fraction as zero`（同じ・端数なしが前・端数の大小） [UI]
- C19〜C21: `instantText#reports which side is unreadable`（左・右・両方） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C11 の「例外を出さない」は、「時点の変換の横断」の表の「どんな入力でも例外を出さない」（性質ベース）に包まれる。名指しの値（10 万文字・制御文字など）はランダムで出にくいため「まとめる候補」。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C13 は「時点の変換の横断」の表の「比べの反射律と反対称」（性質ベース）の例の一部。C14・C15 の向きを入れ替えた組は、反対称の性質に包まれる。性質ベースは消さないため、例の列は「まとめる候補」。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。

### 時差なしの日時の読み取り（`parseLocalDateTime`）（書式と範囲）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[受ける書き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 端数なし（東京） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 端数 1〜6 桁 |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ うるう年の 2 月 29 日・30 日の月の末日（UTC） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[書式の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 区切りが `T`・秒を省く・端数 7 桁・空の端数・全角の数字 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 先頭・末尾の空白・空白2つ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 空・長すぎる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 文字でない（null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[範囲の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 平年の 2/29・2/30・30 日の月の 31 日・13 月・24 時・60 秒・60 分・年 0000 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ok で、UTC の `+00:00` の時点 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ ok で、端数を書かれたまま保つ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ invalid（理由は format）で、例外を出さない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ invalid（理由は out-of-range） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `parseLocalDateTime#converts a local time to UTC with +00:00` [UI]
- C02〜C07: `parseLocalDateTime#keeps a fraction of %i digits as written`（1〜6 桁） [UI]
- C08〜C17: `parseLocalDateTime#refuses the format: %s`（`T`・秒なし・7 桁・空の端数・全角・先頭の空白・末尾の空白・空白2つ・空・長すぎる） [UI]
- C18: `parseLocalDateTime#refuses non string input without throwing` [UI]
- C19〜C26: `parseLocalDateTime#refuses the range: %s`（平年の 2/29・2/30・31 日・13 月・24 時・60 秒・60 分・年 0000） [UI]
- C27: `parseLocalDateTime#accepts February 29 in a leap year and the end of a month` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 「日時の入力の初めの値と送る形」の表の C18〜C25（`isLocalDateTimeText` の拒否）は、この表の C08（`T`）・C09（秒なし）・C10（7 桁）・C12（全角）・C16（空）・C19（平年の 2/29）・C23（24 時）と同じ値（`isLocalDateTimeText` は `parseLocalDateTime` の包み）。包みの側を代表に絞る候補。
- 重複候補: C02〜C07 は「時点の変換の横断」の表の「端数の桁を両方向で保つ」（性質ベース）に包まれる。

### 時差なしの日時の読み取り（`parseLocalDateTime`）（夏時間・タイムゾーン・年の範囲）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[日時とタイムゾーン]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 夏時間で飛ばされる時刻 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 夏時間の終わりで重なる時刻 | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 重ならない時刻 |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 解釈できないタイムゾーン（固定の時差・知らない名前で読めない文字・空） |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ UTC にすると年が 9999 を超える・0001 より前 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 年の範囲の端（UTC・東京・ニューヨークの昔の時差） |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[重なりの選び]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 指定なし | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 前 |  | ◯ |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 後 |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 知らない値 |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ gap |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ overlap で、前と後の時点 | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ ok で、選んだ側の時点 |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ ok で、選びを無視した時点 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ invalid-time-zone（文字を見る前に返す） |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ invalid（out-of-range） |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.7 | └ ok で、範囲の端の時点（昔の時差の秒を含む） |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C02: `parseLocalDateTime#returns overlap with the earlier and later instants for a repeated time` [UI]
- C03・C04: `parseLocalDateTime#chooses the %s side of a repeated time`（前・後） [UI]
- C05・C06: `parseLocalDateTime#ignores overlapChoice for a time that is not repeated`（重ならない・飛ばされる） [UI]
- C07: `parseLocalDateTime#does not honor an unknown overlapChoice value` [UI]
- C08: `parseLocalDateTime#returns invalid-time-zone for fixed offsets, unknown names and the like, before the text is checked` [UI]
- C09: `parseLocalDateTime#refuses a UTC year beyond 9999 or before 0001 as out-of-range` [UI]
- C10: `parseLocalDateTime#accepts the boundary of the year range in UTC and across offsets` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01 `parseLocalDateTime#returns gap for a time skipped by daylight saving time`（残す側は C06）。実装は候補の秒が無ければ選びを見る前に gap を返すため、同じ日時の C06 と同じ分岐を通る。
- 重複候補: C06（元は C01。段3で消した）・C02 は「壁時計」の表の飛ばされる時刻・重なる時刻（`instantCandidates`）と同じ日時を、包む関数で確かめる。層（候補の秒と結果の種類）が違うため「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C08 は「時点の変換の横断」の表の「解釈できない名前はすべて invalid-time-zone」（性質ベース）の例。

### 壁時計の計算（`wallAt`・`offsetSecondsAt`・`instantCandidates` ほか）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数と入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 時点から壁時計と時差（東京、UTC の日付をまたぐ） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 昔の時差（1800 年の東京） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 夏時間の切り替えの直前・直後の時差 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 分の時差（カトマンズ・アデレード・セントジョンズ） |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 壁時計から時点の候補: 夏時間で飛ばされる時刻 |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.6 | └ 同: 重なる時刻 |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.7 | └ 同: ふつうの時刻 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 30 分の夏時間（ロードハウ） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.9 | └ 1日まるごと飛ばされた日（アピア） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.10 | └ 最も早い年と 1500 年代（UTC） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.11 | └ 表示の年が 0001〜9999 の外になる時点 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.12 | └ 知らないタイムゾーン・Date の範囲の外の時点 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.13 | └ 暦の計算（うるう年・負の日数・月の日数） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 翌日の壁時計と時差 9 時間 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 秒の端数のある時差 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 切り替えの時点でちょうど時差が替わる |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 分の時差の秒 |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 候補なし |  |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 候補2つ（前が先） |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ 候補1つ |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 壁時計と秒を行き来して元に戻る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.9 | └ 範囲の外の年を隠さずに返し、範囲の判定は偽（0001・9999 は真） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.10 | └ 例外を出さず null |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.11 | └ Date を使わない暦の計算が正しい |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `wallClock#converts an instant to the wall clock of Asia/Tokyo across the date line of UTC` [UI]
- C02: `wallClock#returns the historical offset with seconds for Asia/Tokyo in 1800` [UI]
- C03: `wallClock#switches the offset of America/New_York exactly at the transition` [UI]
- C04〜C06: `wallClock#reads the offset with minutes of %s`（カトマンズ・アデレード・セントジョンズ） [UI]
- C07: `wallClock#finds no instant for a time skipped by daylight saving time` [UI]
- C08: `wallClock#finds two instants, earlier first, for a repeated time` [UI]
- C09: `wallClock#finds one instant for an ordinary time` [UI]
- C10・C11: `wallClock#handles the 30 minute daylight saving time of Australia/Lord_Howe`（飛ばされる・重なる） [UI]
- C12: `wallClock#finds no instant for a day skipped entirely (Pacific/Apia 2011-12-30)` [UI]
- C13: `wallClock#round trips the earliest and the 1500s years in UTC` [UI]
- C14: `wallClock#reports years outside 0001 to 9999 without hiding them` [UI]
- C15: `wallClock#returns null instead of throwing for an unknown time zone or a date outside the Date range` [UI]
- C16: `wallClock#computes the calendar without Date, including leap years and negative days` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02（1800 年の東京の時差の秒）は、`formatInstant` の表の C11 と同じ時点・同じ時差を、秒と文字の層で確かめる。C04〜C06 も `formatInstant` の表の C07〜C09 と同じ地域・時差。層（計算と書式）は別の関数のため「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C03 は `formatInstant` の表の C06（切り替えの前後の時差）と同じ時点を確かめる。同上。
- 重複候補: C07・C08 は「時差なしの日時の読み取り（夏時間）」の表の C01・C02 と同じ日時。同上。

### タイムゾーンの名前の判定と整形器の保持（`canInterpretTimeZone`・`getFormatter`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ IANA の名前（東京・UTC・小文字・3段の古い名前） | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 固定の時差（コロン付き・なし・時だけ）・`Z` |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 空・65 文字 |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 空白・引用符・山かっこ・全角の英字 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 知らない地域 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 文字でない値（null・undefined・数・オブジェクト・配列） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.7 | └ 同じ名前で1万回 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.8 | └ 保持を消す前と後で同じ名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.9 | └ 保持の上限より5つ多い名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ ブラウザが知るすべての名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 受ける | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.2 | └ 拒む |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 整形器は null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 名前の最長は 64 文字以内 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[保持]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 整形器を1回だけ作る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 保持の有無で書いた結果が同じで、消すと数は 0 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 拒んだ名前を保持しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 上限を超えると全体を捨てて続け、数は上限以下で結果は変わらない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01〜C04: `timeZoneGate#accepts the IANA name %s` [UI]
- C05〜C15: `timeZoneGate#rejects %s`（コロン付き・コロンなし・時だけ・`Z`・空・65 文字・空白・引用符・山かっこ・全角・知らない地域） [UI]
- C16〜C20: `timeZoneGate#rejects the non string value %j` [UI]
- C21: `timeZoneGate#creates the formatter once for 10000 calls with the same name` [UI]
- C22: `timeZoneGate#gives the same result with and without the cache` [UI]
- C23: `timeZoneGate#does not cache names that Intl rejects` [UI]
- C24: `timeZoneGate#keeps working past the cache limit by dropping the whole cache` [UI]
- C25: `conversion boundary#accepts every time zone name the browser supports, within the 64 character limit`（`conversionBoundary.test.ts`） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C15（知らない地域を拒む）と C23（知らない地域の整形器は null で保持しない）は同じ名前で、OU が判定と保持に分かれる。重複は弱い。
- 重複候補: C05〜C15 の拒む名前は、「時差のラベル」の表の解釈できない名前（固定の時差・空・65 文字・山かっこなど）と同じ値を、別の関数（ラベル）で確かめる。ラベルは名前の判定（`passesNameCheck`）を使う（`offsetLabel.ts`）ため、ラベルの側の名前の網羅は「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C16〜C20 の文字でない値は、「時差のラベル」の表の文字でない値の列と同じ5つの値。同上。

### 時点の変換の横断（性質・境界・性能）（`formatInstant`・`parseLocalDateTime`・`compareInstants`・`preserveInstant`・`canInterpretTimeZone`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ランダムな文字・バイナリの文字・文字でない値（3つ組） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 表示の年が範囲に収まるランダムな時点・端数 0〜6 桁・ブラウザが知るすべてのタイムゾーン |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 解釈できないランダムな名前 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 正常・異常を混ぜて公開の全関数を呼ぶ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.5 | └ 夏時間の切り替えをまたぐ固定の1万の時点（端数 0・3・6 桁） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[環境]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 機械のタイムゾーンを UTC・東京・ロサンゼルス・キリティマティに替え、ブラウザの言語を3つに替える |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 例外を出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 同じ入力で同じ結果 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 書いた壁時計を読み戻すと元の時点（重なる時刻は前か後のどちらか） |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 端数の桁を両方向で保つ |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ invalid-time-zone を返す（書式・読み取り・選び付きの読み取り） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 比べは反射律と反対称を満たす（同じ時点の反例を毎回流す） |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ console に書かない |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.8 | └ 機械のタイムゾーン・ブラウザの言語で結果が変わらない |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.9 | └ 5回の測りの中央値で合計 500 ミリ秒以下・1つあたり平均 0.05 ミリ秒以下 |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `conversion properties#never throws, whatever the input` [Prop]
- C02: `conversion properties#gives the same result for the same input` [Prop]
- C03: `conversion properties#round trips: formatting an instant and parsing its local part gives the instant back` [Prop]
- C04: `conversion properties#keeps the digits of the fraction in both directions` [Prop]
- C05: `conversion properties#answers invalid-time-zone for every name that cannot be interpreted` [Prop]
- C06: `conversion properties#orders instants consistently (reflexive and antisymmetric)` [Prop]
- C07: `conversion boundary#never writes to the console, for normal and abnormal input` [UI]
- C08〜C11: `conversion boundary#gives the same results whatever the machine TZ (%s) and browser language`（UTC・東京・ロサンゼルス・キリティマティ） [UI]
- C12: `conversion performance#formats 10000 instants within 500 ms and 0.05 ms each (median of 5 runs)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（この表の中では）。各関数の表の例の列の多くが、この表の性質ベースの列に包まれる（各表の重複候補を参照）。性質ベースは決まりで必要なため消さない。
- 重複候補: C08〜C11 は、`formatInstantForInput`・`formatInstantToMinutes` の表の「機械の既定のタイムゾーンで結果が変わらない」と同じ OU を、土台の関数でまとめて確かめる。包みの側は「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- C12 は性能の測り（NFR2.1.1・NFR2.1.2）で、時間に左右される。[要確認: CI の機械での不安定さの記録]

### 時差のラベル（`timeZoneOffsetTextWith`・`timeZoneOffsetText`）（ラベルの値）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ Temporal の道と Intl の道の両方（`describe.each`） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[名前と時点]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 時の時差（UTC・東京） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 分の時差（カトマンズ・アデレードの冬と夏・セントジョンズ） |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 夏時間の始まり・終わりの直前と直後（ニューヨーク） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 秒の端数のある昔の時差（1880 年の東京） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 知らない名前（知らない地域・Etc の知らない名前・Factory） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 固定の時差の形（コロン付き・なし・時だけ・UTC+9） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 末尾の空白・日本語・改行 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 道の上りに見える名前・山かっこ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 空・65 文字・長い地域名 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 文字でない値（null・undefined・数・オブジェクト・配列） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.11 | └ 整数でない時点（NaN・0.5・無限） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.12 | └ 読める範囲の外の時点（下限の1つ前・上限の1つ後） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.13 | └ 表示の年が範囲を出る時点（キリティマティの上限・ニューヨークの下限）と UTC の下限 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.14 | └ ランダムな名前と時点 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.15 | └ 共有の整形器の保持に東京を入れてから4つの名前で呼ぶ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.16 | └ 実行環境の Temporal で東京を呼ぶ（道を選ぶ口を通す） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 時差のラベルで、`formatInstant` から切り出した時差と一致 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.2 | └ null |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ 共有の整形器の保持の数を変えず、東京の整形器はそのまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ Temporal の道を選び、整形器を作らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01〜C11: `timeZoneOffsetTextWith (%s path)#gives %s at %s the offset %s, as formatInstant does`（UTC・東京・カトマンズ・アデレードの冬・夏・セントジョンズ・ニューヨークの4つの時点・1880 年の東京） [UI] — `it.each` の引数ごとに列を分け、2つの道（`describe.each`）は同じ列にまとめた
- C12〜C16: `timeZoneOffsetTextWith (%s path)#gives null for the name %j that cannot be interpreted` [UI] — 15 の名前を種類ごとに5列にまとめた
- C17: `timeZoneOffsetTextWith (%s path)#gives null for the non string value %j` [UI] — 5つの値を1列にまとめた
- C18・C19: `timeZoneOffsetTextWith (%s path)#gives null for the instant %d that formatInstant cannot read`（整数でない・範囲の外） [UI]
- C20: `timeZoneOffsetTextWith (%s path)#gives null when the local year leaves 0001 to 9999, as formatInstant does` [UI]（UTC の下限は +00:00）
- C21: `timeZoneOffsetTextWith (%s path)#has the property: the offset equals the one cut from formatInstant for any name and instant` [Prop]
- C22: `timeZoneOffsetTextWith (%s path)#leaves the shared formatter cache untouched` [UI]
- C23: `timeZoneOffsetTextWith call counts#takes the temporal path when the runtime has Temporal (no formatter is created)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C11 は C21（性質ベース）の例で、同じ OU（`formatInstant` と一致）。性質ベースは消さない。例の列は夏時間の切り替えの直前・直後などランダムで当たりにくい点を名指しするため「まとめる候補」。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C12〜C17 の名前は「タイムゾーンの名前の判定」の表の拒む名前・文字でない値と重なる（ラベルは同じ名前の判定を使う）。ラベルの側は代表に絞る候補。
- 重複候補: C01〜C11 の地域と時差は、`formatInstant` の表（C06〜C11）と「壁時計」の表（C02〜C06）とも重なる（3つの層で同じ地域を確かめる）。
- 2つの道を `describe.each` で回すため、各列は2回流れる（Temporal と Intl の実装が別のため重複ではない）。

### 時差のラベル（`timeZoneOffsetTextWith`・`temporalFrom`）（呼び出しの回数・2つの道の一致・Temporal の判定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ Temporal の道 | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ Intl の道 |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 変わった Temporal（投げる・秒未満の時差・秒の時差） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[名前と時点]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ブラウザが知るすべての名前を1つの時点で | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 名前の判定で落ちる名前（空・固定の時差・山かっこ・65 文字） |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ すべての名前を冬・切り替えの直前・直後・夏の時点で |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3 | **[Temporal の候補（`temporalFrom`）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ `Instant.fromEpochMilliseconds` を持たない値（undefined・null・数・文字・空・Instant が null・空） |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ `Instant.fromEpochMilliseconds` を持つ値 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[呼び出しの回数]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 整形器を作らず `formatToParts` を呼ばない | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 名前ごとに整形器は1つまで・`formatToParts` は1回まで（全体で名前の数以下・1つ以上） |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ すべての名前にラベルが付く |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[2つの道の一致]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 2つの道のラベルが一致し、求まらない名前が無い |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3 | **[Temporal]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ `temporalFrom` は null |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ `temporalFrom` はその値を返し、実行環境は Temporal を持つ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ ラベルは null |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3.4 | └ 秒の時差をラベルに書く |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `timeZoneOffsetTextWith call counts#creates no formatter and calls formatToParts zero times on the temporal path` [UI]
- C03: `timeZoneOffsetTextWith call counts#creates at most one formatter and calls formatToParts at most once for each of all the names on the intl path, as the options builder does without Temporal` [UI]
- C04: `timeZoneOffsetTextWith call counts#does not ask Intl about names that fail the name check on the intl path` [UI]
- C05〜C08: `timeZoneOffsetTextWith agreement between the two paths#gives the same label on both paths for every supported name at %s`（冬・切り替えの直前・直後・夏） [UI]
- C09: `temporalFrom#gives null for %j, which lacks Temporal.Instant.fromEpochMilliseconds` [UI] — 7つの値を1列にまとめた
- C10: `temporalFrom#accepts an object with Instant.fromEpochMilliseconds` [UI]
- C11: `timeZoneOffsetTextWith with an unusual Temporal#gives null when Temporal throws` [UI]
- C12: `timeZoneOffsetTextWith with an unusual Temporal#gives null for an offset with a fraction of a second, which the label cannot show` [UI]
- C13: `timeZoneOffsetTextWith with an unusual Temporal#formats whole-second offsets from Temporal` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02（残す側は C03）。どちらもテストごとに整形器の保持を空にしてから Intl の道ですべての名前を1回ずつ呼ぶ。C03 は全体と名前ごとの回数の上限と、すべての名前にラベルが付くこと（整形器を作ったことを含む）を確かめる。
- 重複候補: C05〜C08 の OU-2.1 の「求まらない名前が無い」は、C03 の OU-1.3（Intl の道ですべての名前にラベル）と一部が重なる（C03 は1つの時点・Intl の道だけ）。
- C04 は前の表の C12〜C16（解釈できない名前は null）と同じ名前の一部を、Intl に問わないことで確かめる（OU が別）。

## 一覧と行の部品（`paging`・`row-actions`・`latest-load`）

### 管理の一覧のページ送りの計算（`pageCount`・`pageRange`・`correctedPage`・`pagerButtonDisabledAfter`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ページの数（`pageCount`） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.2 | └ ページの範囲（`pageRange`） |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.3 | └ ページの直し（`correctedPage`） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-1.4 | └ 押したボタンが押せなくなるか（`pagerButtonDisabledAfter`） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2 | **[全件数とページ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 全件 0 | ◯ |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 全件 20（ちょうど1ページ） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 全件 21・43（端数のページあり） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 全件 43 の最初・中・最後のページ |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 全件 5 の最初のページ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 最後のページを過ぎた空のページ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.7 | └ 行があるページ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ 最後のページを読んで空 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 「前へ」を最初のページ・2ページ目で |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 「次へ」を最後のページ・その前のページで |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ |
| IN | IN-2.11 | └ ランダムな全件数とページ（最後を過ぎたページを含む） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ページの数（0・1・2・3）と1ページの件数 20 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 範囲（何件目から何件目） |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 空の範囲（0〜0） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 最後のページに直す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 直さない（undefined） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ 押せなくなる |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-1.7 | └ 押せるまま |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1.8 | └ 範囲は 1 以上・全件以下・20 件以下で、直したページは 1〜最後 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.9 | └ 隣のページの範囲がすき間なくつながり、和が全件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.10 | └ ページの数は全件を入れるのにちょうど足りる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01〜C03: `paging#counts the pages for 0, 20, 21 and 43 invitations`（0・20・21 と 43） [UI]
- C04〜C06: `paging#gives the range of the first, a middle and the last page`（最初・中・最後と全件 5） [UI]
- C07: `paging#gives an empty range when there are no invitations` [UI]
- C08: `paging#corrects to the last page when the page is past the end` [UI]
- C09〜C11: `paging#does not correct when there are rows, nothing at all, or the last page was already read`（行あり・全件 0・最後のページ） [UI]
- C12〜C15: `paging#tells whether the pressed pager button becomes disabled on the page that was read`（前へ×2・次へ×2） [UI]
- C16: `paging#keeps every range and correction within bounds for any total and valid page` [Prop]
- C17: `paging#joins the ranges of neighboring pages without gaps and sums them up to the total` [Prop]
- C18: `paging#counts just enough pages to hold the total` [Prop]
- C19: `paging#corrects an empty page past the end to the last page, but not when the page has a row` [Prop]
- C20: `paging#keeps the next button enabled before the last page and disables it on and after the last page` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C03 は C18（性質ベース）の例、C04〜C06 は C16・C17 の例、C08・C09・C11 は C19 の例、C14・C15 は C20 の例。性質ベースは消さない。例の列は境目（20・21・0 件）を名指しするため「まとめる候補」。全件 0（C01・C07・C10）は性質ベースの範囲（全件 1 以上）の外のため、例の列だけが確かめる。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 「前へ」（C12・C13）は性質ベースに無い。
- 一覧の画面（`docs/pcl/frontend/groupadmin.md` の一覧の表の C05・C06）は、この計算を画面の配線を通して確かめる。

### 行の「操作」のボタンの名前（`rowActionsName`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[見える文字]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語 | ◯ |  | ◯ |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 英語 |  | ◯ |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.3 | └ 区切りを含まないランダムな文字 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[行の値]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ふつうの値 | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 空白・タブ・改行・全角の空白だけ |  |  |  | ◯ |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ 前後に空白 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ HTML の印・引用符・改行を含む |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 任意の文字 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 空白だけでない任意の文字 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 区切りを含まず空白だけでない任意の文字 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[名前]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 「見える文字: 行の値」 | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 見える文字だけ |  |  | ◯ | ◯ |  |  |  |  | ◯ |  |
| OU | OU-1.3 | └ 行の値の前後の空白を除く |  |  |  |  | ◯ |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 常に見える文字で始まる |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ 区切りはちょうど1回 |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `rowActionsName#starts with the Japanese visible label followed by the row label` [UI]
- C02: `rowActionsName#starts with the English visible label followed by the row label` [UI]
- C03: `rowActionsName#returns only the visible label when the row label is empty` [UI]
- C04: `rowActionsName#returns only the visible label when the row label is whitespace only` [UI]
- C05: `rowActionsName#trims leading and trailing whitespace from the row label` [UI]
- C06: `rowActionsName#keeps markup-like characters and line breaks as plain text` [UI]
- C07: `rowActionsName properties#always starts with the visible label` [Prop]
- C08: `rowActionsName properties#contains the trimmed row label when the row label is not blank` [Prop]
- C09: `rowActionsName properties#equals the visible label when the row label is blank` [Prop]
- C10: `rowActionsName properties#contains the separator exactly once when the row label is not blank` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C04 は C09（性質ベース、空を含む空白だけ）の例で、同じ OU。C05 は C08 の例。性質ベースは消さないため、例の列は「まとめる候補」。C03（空）と C04（空白だけ）は同じ層で同じ OU のため、片方は消す候補。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。C03（空）と C04（空白だけ）の片方を消す案も、段4で消すものではない。
- 重複候補（他のファイル）: `docs/pcl/frontend/groupadmin.md` の行の操作の表の C04〜C06・C08（日本語・英語・処理中の後ろ書き・HTML の印）は、この関数の組み立てを部品を通して確かめる。部品の側は配線の代表1件に絞り、組み立ての網羅はこの表に任せる候補。

### 最新の読み込みの見分け（`createLatestLoad`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |
| IN | IN-1.2 | └ 2回始める | ◯ |  |  |
| IN | IN-1.3 | └ 始めた後に無効にする |  | ◯ |  |
| IN | IN-1.4 | └ 2つの見分けの一方だけを始めて無効にする |  |  | ◯ |
| OU | OU-1 | **[最新か]** |  |  |  |
| OU | OU-1.1 | └ 今始めた世代は最新 | ◯ |  |  |
| OU | OU-1.2 | └ 前の世代は古い | ◯ | ◯ |  |
| OU | OU-1.3 | └ 別の見分けに響かない |  |  | ◯ |

#### 2. 列とテストの対応表
- C02: `createLatestLoad#makes an earlier generation stale once a newer load begins` [UI]
- C03: `createLatestLoad#makes every begun generation stale after invalidate` [UI]
- C04: `createLatestLoad#keeps separate instances independent` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01 `createLatestLoad#treats the generation just begun as the latest`（残す側は C02）。C02 は2回目に始めた世代が最新であることを同じ `isLatest` で確かめる。
- 重複候補（他のファイル）: `docs/pcl/frontend/groupadmin.md` の一覧の表の C07（逆の順の答えで新しい答えだけを出す）は、この見分けを画面の配線を通して確かめる。

### 送信の待ちの案内（`useSlowNotice`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送る仕事]** |  |  |  |  |  |
| IN | IN-1.1 | └ 答えを止めた仕事（偽の時計で 4.9 秒・5 秒進め、その後に答える） | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 1つ目の答えを止めたまま2つ目を呼ぶ |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 非同期に失敗する仕事 |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 同期に投げる仕事の後に次の仕事 |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 答えを止めたまま画面を離れ、時計を進める |  |  |  |  | ◯ |
| OU | OU-1 | **[状態]** |  |  |  |  |  |
| OU | OU-1.1 | └ 送信中になる | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 4.9 秒では遅い旨を出さず、5 秒で出す | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 答えの後は送信中も遅い旨も消える | ◯ |  | ◯ |  |  |
| OU | OU-2 | **[呼び出し]** |  |  |  |  |  |
| OU | OU-2.1 | └ 2つ目を捨て（undefined を返し）、仕事は1回だけ |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 失敗をそのまま投げ直す |  |  | ◯ | ◯ |  |
| OU | OU-2.3 | └ 失敗の後の次の仕事を受ける |  |  |  | ◯ |  |
| OU | OU-2.4 | └ 離れた後に例外を出さず、時計の予定が残らない |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `useSlowNotice#shows the slow notice at 5 seconds but not at 4.9 seconds, and clears it on the answer` [UI] — 時計を進める一連の流れを1列にした
- C02: `useSlowNotice#ignores a second run while the first one is in flight` [UI]
- C03: `useSlowNotice#clears the state and rethrows when the task fails` [UI]
- C04: `useSlowNotice#treats a task that throws synchronously as a failure and accepts the next run` [UI]
- C05: `useSlowNotice#does not update the state after unmount, and advancing the clock calls nothing` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。テストのコメントのとおり、groupadmin・roleadmin・roletransfer の3つの複製のテストを、ここにまとめ済み。
- 重複候補（他のファイル）: `docs/pcl/frontend/groupadmin.md` の一覧の表の B の C04（送信中の2回目を捨てる）と名前の Modal の C09（遅い旨）は、このフックを画面を通して確かめる。画面の側は「まとめる候補」。 → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。なお段4で、`docs/pcl/frontend/tables.md` の `useRowWrite` の C01（二度押しを捨てる）・C02（5 秒の遅い知らせ）は、`useRowWrite` が送信をこのフックの `run` に任せるだけのため、この表の C02・C01 に含まれるとして消した（残す側はこの表）。

## 画面の部品（`app-icon`・`download`・`page-size`・`null-value`・`scroll-region`・`modal`・`unsaved-guard`・`tree`）

### アプリのアイコン（`AppIcon`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[大きさの指定]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 指定なし | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| IN | IN-1.2 | └ 48 |  |  |  |  | ◯ |  | ◯ | ◯ |
| IN | IN-2 | **[比べる相手]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ SVG の許す一覧の検査の道具 | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 公開のアイコンのファイル（`public/app-icon.svg`） |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 本文の中に置く（ランドマークあり） |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[SVG の中身]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 許す一覧の検査を通る（部品の形） | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 属性は許す6つだけで、読み上げから隠し、色は文字の色 |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 危ない属性・イベントの属性・要素（script・外部の参照など）が無い |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 線は公開のファイルと同じ（定数と描いたもの） |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 幅と高さは指定どおり・既定は 24 |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 画像として読み上げの木に出ない |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ axe の違反なし |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[通信]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 描くときに fetch を呼ばない |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `AppIcon#renders markup that passes the svg allow-list check (component form)` [UI]
- C02: `AppIcon#uses only allow-listed attributes and none of the unsafe ones` [UI]
- C03: `AppIcon#is not exposed to the accessibility tree` [UI]
- C04: `AppIcon#draws exactly the paths of public/app-icon.svg` [UI]
- C05・C06: `AppIcon#reflects the size in width and height, and defaults to 24`（48・既定） [UI]
- C07: `AppIcon#does not call fetch while rendering (adds no HTTP request)` [UI]
- C08: `AppIcon#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01（許す一覧の検査の道具）と C02（属性と要素の一覧を直接見る）は、どちらも「危ない属性・要素が無い」を確かめる。C01 は検査の道具（`project.md` の Forbidden の自作の SVG の決まり）を通す価値があり、C02 は期待の属性の組を名指しする。決まりに関わるため「まとめる候補」。 → 残した（まとめない）: 確かめ方が違う2つの it（検査の道具を通す・属性と要素を直接見る）で、1つにするとケースの数が減る。決まり（自作の SVG）に関わる。
- 重複候補: C02 の `aria-hidden` と C03（読み上げの木に出ない）は同じ性質を属性と結果で確かめる。C08 はアクセシビリティの検査で決まりで必要。

### ファイルの保存（`saveFile`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[保存]** |  |  |
| IN | IN-1.1 | └ 成功する | ◯ |  |
| IN | IN-1.2 | └ リンクを押すところで失敗する |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |
| OU | OU-1.1 | └ 一時的な URL を作り、ファイルの名前と URL を付けたリンクを1回押す | ◯ |  |
| OU | OU-1.2 | └ 失敗をそのまま投げる |  | ◯ |
| OU | OU-1.3 | └ 一時的な URL をすぐ捨てる | ◯ | ◯ |
| OU | OU-1.4 | └ ダウンロードのリンクを文書に残さない | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `saveFile#saves the bytes through a temporary URL and revokes it right away` [UI]
- C02: `saveFile#revokes the temporary URL even when the save fails` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

### 1ページの件数の選択（`PageSizeSelect`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今の値・状態]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 20 | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ 50 |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 100 |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 押せない |  |  |  | ◯ |  |  |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 別の件数を選ぶ |  | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 同じ件数を選び直す |  |  | ◯ |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ ラベルの名前の付いた選択で、選択肢を順に出し、今の値を出す | ◯ |  |  |  | ◯ |  |
| OU | OU-1.2 | └ 選んだ件数を数で知らせる |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 知らせない |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 押せない |  |  |  | ◯ |  |  |
| OU | OU-1.5 | └ axe の違反なし |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `PageSizeSelect#is a combobox named by the label with the given options in order` [UI]
- C02: `PageSizeSelect#tells the chosen size as a number` [UI]
- C03: `PageSizeSelect#does not tell when the same size is chosen again` [UI]
- C04: `PageSizeSelect#cannot be changed while disabled` [UI]
- C05: `PageSizeSelect#shows the current value given by the caller` [UI]
- C06: `PageSizeSelect#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C05 は「今の値を出す」を既定の 20 と渡した 100 で確かめる。C05 は C01 の今の値の確かめを包む（渡した値をそのまま出す）ため、C01 の今の値の部分は外せる。重複は弱い。

### NULL の表示（`NullValue`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[置き場と文字]** |  |  |  |  |  |
| IN | IN-1.1 | └ 単独で日本語の文字 | ◯ |  | ◯ |  |  |
| IN | IN-1.2 | └ 表のセルの中で英語の文字 |  | ◯ |  |  |  |
| IN | IN-1.3 | └ HTML の印を含む文字 |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 本文の中（ランドマークあり） |  |  |  |  | ◯ |
| OU | OU-1 | **[表示と読み上げ]** |  |  |  |  |  |
| OU | OU-1.1 | └ 見える文字は読み上げから隠し、読み上げの文字は別に置く | ◯ |  |  |  |  |
| OU | OU-1.2 | └ セルの名前は読み上げの文字 |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 色だけでなく文字で示す（印の class と見える文字） |  |  | ◯ |  |  |
| OU | OU-1.4 | └ HTML の印を文字のまま出す |  |  |  | ◯ |  |
| OU | OU-1.5 | └ axe の違反なし |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `NullValue#shows the visible text and hides it from the reading` [UI]
- C02: `NullValue#reads as the spoken text inside a cell` [UI]
- C03: `NullValue#marks the value with words, not only with a color` [UI]
- C04: `NullValue#shows markup in the text as text` [UI]
- C05: `NullValue#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C03 は同じ IN（単独・日本語の文字）で、見える文字を確かめる点が重なる。OU（読み上げの分け方と印の class）が別のため重複は弱い。

### 横のスクロールの枠（`ScrollRegion`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[props と操作]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ ラベルと表の中身 | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 前のボタンから Tab で進む |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ HTML の印を含むラベル |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ テストの id なし |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ テストの id あり |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 本文の中（ランドマークあり） |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ ラベルの名前の付いた region で中身を包み、枠の class を付ける | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ Tab でフォーカスを受ける（tabindex 0） |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ ラベルを文字のまま名前にする |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ data-testid を付けない |  |  |  | ◯ |  |  |
| OU | OU-1.5 | └ data-testid を付ける |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ axe の違反なし |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ScrollRegion#is a named region that wraps its content` [UI]
- C02: `ScrollRegion#takes the keyboard focus so it can be scrolled with the arrow keys` [UI]
- C03: `ScrollRegion#shows the label as given without interpreting markup` [UI]
- C04・C05: `ScrollRegion#puts the test id only when given`（なし・あり） [UI]
- C06: `ScrollRegion#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

### Modal が閉じ終わった後の処理（`runAfterModalClosed`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[背景の inert]** |  |  |  |  |  |
| IN | IN-1.1 | └ どの背景の要素も inert でない | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 2つの要素が inert で、1つずつ外す |  | ◯ |  |  |  |
| IN | IN-1.3 | └ inert を外した同じ処理の中で開く前の要素へフォーカスを戻す |  |  | ◯ |  |  |
| IN | IN-1.4 | └ inert を外す前に取り消す |  |  |  | ◯ |  |
| IN | IN-1.5 | └ inert の要素そのものを文書から外し、その後に別の要素を inert にする |  |  |  |  | ◯ |
| OU | OU-1 | **[呼び出し]** |  |  |  |  |  |
| OU | OU-1.1 | └ すぐに1回呼び、取り消しても回数は変わらない | ◯ |  |  |  |  |
| OU | OU-1.2 | └ すべての inert が外れるまで呼ばず、外れたら1回呼ぶ |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 戻したフォーカスの後に呼ぶ（呼んだ処理のフォーカスが勝つ） |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 呼ばない |  |  |  | ◯ |  |
| OU | OU-1.5 | └ 1回だけ呼び、後の inert には響かない |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `runAfterModalClosed#runs the callback at once when no background element is inert` [UI]
- C02: `runAfterModalClosed#waits until every background element is no longer inert` [UI]
- C03: `runAfterModalClosed#runs after the focus restored in the same task that lifted inert` [UI]
- C04: `runAfterModalClosed#does not run the callback after it is cancelled` [UI]
- C05: `runAfterModalClosed#runs once when the inert element itself is removed from the document` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- 画面の側の「Modal を閉じた後に見出し・ボタンへフォーカスを移す」（`docs/pcl/frontend/groupadmin.md` の一覧の表の B の C04・C07・C08 など）は、この口を通す配線の確かめ。

### 未保存の変更の確かめの Modal（`LeaveConfirmDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[文言と頭]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語の文言・roleadmin の頭 | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ HTML の印を含む見出しと英語のボタン・tables の頭 |  |  |  |  | ◯ |  |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 開くだけ | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-2.2 | └ 「留まる」を押す |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ Escape を押す |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 「移る」を押す |  |  |  | ◯ |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ alertdialog で、見出しが名前・本文の文言を出す | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ はじめのフォーカスは「留まる」 | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 留まるの口を呼び、移るの口を呼ばない |  | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ 移るの口を1回呼び、留まるの口を呼ばない |  |  |  | ◯ |  |  |
| OU | OU-1.5 | └ 渡した文言を文字のまま使い、渡した頭の data-testid を付ける |  |  |  |  | ◯ |  |
| OU | OU-1.6 | └ axe の違反なし |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LeaveConfirmDialog#is an alertdialog with the message and the first focus on stay` [UI]
- C02・C03: `LeaveConfirmDialog#stays on the stay button and on Escape`（ボタン・Escape） [UI]
- C04: `LeaveConfirmDialog#leaves on the leave button` [UI]
- C05: `LeaveConfirmDialog#uses the given labels and test id prefix as text` [UI]
- C06: `LeaveConfirmDialog#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（この表の中では）。テストのコメントのとおり、roleadmin の文言で描いた振る舞いは roleadmin の `PermissionPanel.test.tsx` が確かめる。そちらに alertdialog・はじめのフォーカス・Escape の確かめが重ねてあれば、このテストと同じ組（「まとめる候補」）。[要確認: roleadmin の表を書く担当が突き合わせる] → 残した（まとめない）: 別の層・別の関数（または別のファイル）の表との重なりで、同じファイルの同じ形のテストではない。
- 削除の確かめ（`NamedAdminDeleteDialog`、`docs/pcl/frontend/groupadmin.md`）も alertdialog・はじめのフォーカスは「やめる」の同じ形。Modal の部品が別のため重複ではないが、共通の確かめの形（`describe.each`）にまとめる余地はある。

### 未保存の変更の確かめの口（`useUnsavedGuard`・`shouldBlockNavigation`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[写しの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 変更あり | ◯ | ◯ | ◯ |  | ◯ |  | ◯ |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 変更なし |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.3 | └ 変更の後に markClean |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ markClean の後にまた変更 |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2 | **[移動と操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 別の道へ移り、「留まる」 | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 別の道へ移り、「移る」 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 問い合わせだけを変える移動 |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 別の道へ移る |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 移動を止めていない間に「移る」「留まる」 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ ページを閉じる（beforeunload） |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ markClean と旗の読み取りを同じ手順で行い、移動の無いまま次のタスクで読む |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3 | **[判定の関数（`shouldBlockNavigation`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 変更あり・飛ばさない・道が違う |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 変更あり・飛ばす・道が違う（2回） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ 変更あり・飛ばさない・道が同じ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.4 | └ 変更なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[移動]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 止める（blocked が真） | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 留まると止めを外し、元の道に留まり、写しを捨てない | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 写しを1回捨ててから移る |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 止めずに移る |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.5 | └ 何もしない（写しを捨てず、道も変わらない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 飛ばすのは1回の移動だけ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.7 | └ 移動が始まらないと飛ばす旗は次のタスクで下りる |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.8 | └ 判定に副作用が無い（同じ入力を2回呼んで同じ結果） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[beforeunload]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 変更がある間だけ張り、ページを閉じるのを止め、変更が無くなると外す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 張らない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ markClean で外して止めず、次の変更でまた張って止める |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `useUnsavedGuard#blocks a navigation to another path while dirty, and stays on reset` [UI]
- C02: `useUnsavedGuard#discards the changes and proceeds on leave` [UI]
- C03: `useUnsavedGuard#does not block when clean or when only the query changes`（問い合わせだけ） [UI]
- C04: 同上（変更なし） [UI] — 独立した2つの描画を分けた
- C05: `useUnsavedGuard#adds the beforeunload listener only while dirty and removes it when clean` [UI]
- C06: `useUnsavedGuard#does not add the beforeunload listener while clean` [UI]
- C07: `useUnsavedGuard#ignores stay and leave when nothing is blocked` [UI]
- C08: `useUnsavedGuard markClean#does not block the navigation right after markClean` [UI]
- C09: `useUnsavedGuard markClean#blocks again when an input changes after markClean` [UI]
- C10: `useUnsavedGuard markClean#still blocks without markClean` [UI]
- C11: `useUnsavedGuard markClean#skips only one navigation even when the blocker function is called many times` [UI] — 一連の流れを1列にした
- C12: `useUnsavedGuard markClean#removes beforeunload on markClean and adds it again after the next change` [UI]
- C13: `useUnsavedGuard markClean#drops the skip flag in the next task when no navigation starts after markClean (R-05)` [UI]
- C14〜C17: `useUnsavedGuard markClean#decides without side effects`（止める・飛ばす×2・道が同じ・変更なし） [UI] — `expect` の行ごとに列を分けた（C15 は同じ入力の2行を1列にした）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10（markClean なしで止める、フォームの部品）と C01 の前半（変更ありで別の道へ移ると止める）は同じ IN・OU（止める）。C10 は C09 と並べて markClean の有無を比べる対照の列のため、残す価値はあるが、同じ層の同じ組として「まとめる候補」。 → 残した（まとめない）: C10 は C09 と並べて markClean の有無を比べる対照の列で、C01 は別の it の流れの前半。1つにするとケースの数が減る。
- 重複候補: C03（問い合わせだけの移動は止めない）と C16（判定の関数で道が同じなら止めない）は、同じ性質を口と判定の関数で確かめる。層は同じ [UI] だが、口の側は道の比べ方の配線の確かめ。
- 重複候補: C04（変更なしで止めない）と C17（判定の関数で変更なし）も同じ関係。

### 共有の木（`SharedTreeView`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[節と初めの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 子のある節と子の無い節（閉じた状態） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 子のある節（閉じた状態、子を表で返す） |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 開いた節（子の読み込みを手で進める） |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 開いた節で子が無い |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ HTML の印を含むラベルとバッジ |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 英語のラベル（開いた2つの節の一方が失敗・一方が空） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.7 | └ 開いた・読み込み中・失敗の節とバッジと子の無い節が混ざる（選んだ節あり） |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 子の無い節を選んだ状態で読み込み中の節がある |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 開閉のボタンを押して開き・閉じる | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 読み込んだ節に無い選びの id から、子の無い節を選ぶ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 同じ節を閉じてまた開く |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 読み込み中に節を差し替え、古い答えが後から届く |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 子の読み込みが失敗し、ほかの節を開き、「再試行」を押す |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ Tab・Enter・Space だけで深い節まで開いて選ぶ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[開閉]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 次の状態を知らせ、`aria-expanded` を開閉の状態から出す | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 子の無い節に開閉のボタンを出さない | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 選んでも開閉は変わらない |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[選び]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 知らない id ではどの節にも `aria-current` を付けない |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 選びを知らせ、選んだ節だけに `aria-current` |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[子の読み込み]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 子は初めて開いたときだけ読む（1回） |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 節の差し替えで開いた節を読み直し、遅れて届いた古い答えを捨てる |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 失敗の文言だけを節の下に出し、理由（例外の文）を出さない |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ ほかの節は使えるまま |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 再試行で読み直し、子を出す |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 子が無い旨 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[読み上げ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 読み込み中は子の場所（節の名前の付いた group）の中の status |  |  |  | ◯ |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-4.2 | └ 失敗は alert で知らせ、alert の中にボタンを置かない（再試行は子の場所に） |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |
| OU | OU-4.3 | └ 再試行の後は子の場所へフォーカスが移り、alert が消える |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5 | **[文言]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ ラベルとバッジを文字のまま出し、要素を作らない |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-5.2 | └ 渡した文言だけを出す（既定の日本語を出さない） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-6 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 開いた・読み込み中・失敗の状態で axe の違反なし |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `SharedTreeView#reports the next state on toggle and shows aria-expanded from expandedIds` [UI]
- C02: `SharedTreeView#reports the selection and marks only the selected node with aria-current` [UI]
- C03: `SharedTreeView#loads the children only the first time a node is opened` [UI]
- C04: `SharedTreeView#reloads the open nodes when the nodes are replaced and drops a result that arrives too late` [UI]
- C05: `SharedTreeView#shows only the failure text under the node, keeps the rest usable and loads again on retry` [UI] — 失敗から再試行までの一連の流れを1列にした
- C06: `SharedTreeView#announces the failure text as an alert and names the focused child area by the node (FR5.1)` [UI] — 同上
- C07: `SharedTreeView#shows the empty text when a node has no children` [UI]
- C08: `SharedTreeView#renders labels and badges containing markup characters as plain text` [UI]
- C09: `SharedTreeView#opens and selects a deep node with Tab, Enter and Space only` [UI]
- C10: `SharedTreeView#shows only the texts handed over in labels` [UI]
- C11: `SharedTreeView#has no accessibility violations while open, loading and failed`（axe と失敗の alert） [UI]
- C12: 同上（読み込み中の status） [UI] — 同じメソッドの前提の確かめを分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 と C06 は同じ IN（開いた節の子の読み込みが失敗して再試行する）で、OU の固まりが違う（C05 は文言・ほかの節・読み直し、C06 は読み上げとフォーカス）。同じ流れを2回描くため、1つのテストにまとめる候補（同じ層）。 → 残した（まとめない）: 同じ流れを描いて別の OU の固まりを確かめる2つの it で、1つにするとケースの数が減る。
- 残した: C11・C12 の status・alert の確かめ（C06 の OU-4.1・OU-4.2 と同じ形）。C12 は axe が読み込み中と失敗の状態で流れることの裏付けで、外すと axe の確かめの前提が崩れるため。axe のテストのまとめは段4で扱う。
- 重複候補: C02 と C09 は同じ OU-2.2（選びを知らせ、選んだ節だけに `aria-current`）を、ポインターとキーボードで確かめる。操作の手段が違うため重複ではない。
- 重複候補（他のファイル）: `docs/pcl/frontend/mypermissions.md` の画面の表の C03（テーブルの節に開閉を出さない）は、この表の C01 の OU-1.2（子の無い節に開閉のボタンを出さない）を、子の有無を画面の側で直す形で確かめる。部品の側の確かめは同じ性質で、画面の側は不具合の再現のため「まとめる候補」。 → 残した（まとめない）: 別のファイル（mypermissions）の不具合の再現のテストとの重なりで、回帰のテストはまとめない。

## 2巡目 段2 で足した共通の部品（`modal`）

### Modal が閉じ終わった後の処理を画面の寿命に結ぶフック（`useAfterModalClosed`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[背景の inert]** |  |  |  |
| IN | IN-1.1 | └ どの背景の要素も inert でない | ◯ |  |  |
| IN | IN-1.2 | └ 背景の要素が inert で、後で外す |  | ◯ | ◯ |
| IN | IN-2 | **[頼み方・画面]** |  |  |  |
| IN | IN-2.1 | └ 1回頼み、描き直す | ◯ |  |  |
| IN | IN-2.2 | └ 外す前に2回続けて頼む |  | ◯ |  |
| IN | IN-2.3 | └ 頼んだ後、外す前に画面を離れる |  |  | ◯ |
| OU | OU-1 | **[呼び出し]** |  |  |  |
| OU | OU-1.1 | └ すぐに1回呼ぶ | ◯ |  |  |
| OU | OU-1.2 | └ 描き直しても同じ関数を返す | ◯ |  |  |
| OU | OU-1.3 | └ 後に頼んだ処理だけを、外れた後に1回呼ぶ（前の処理は呼ばない） |  | ◯ |  |
| OU | OU-1.4 | └ 呼ばない |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `useAfterModalClosed#runs the action at once when no background element is inert, and returns the same function` [UI]
- C02: `useAfterModalClosed#waits for the background, and a second request cancels the first one` [UI]
- C03: `useAfterModalClosed#does not run the action after the component is unmounted` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 足した（2巡目 段2）: groupadmin の `useGroupDetail`・roleadmin の `useRoleAssignments`・invitation の `useInvitationAdmin`・共通の一覧の `useNamedAdminList` が写していた「待ちの参照・前の待ちをやめる・画面を離れたらやめる」をこのフックにまとめたため、テストを足した。待ちそのものの決まり（すべての inert が外れるまで待つ・フォーカスの戻しの後に呼ぶ）は、表 37（`runAfterModalClosed`）が確かめる。
- 重複候補: C01・C03 は、表 37 の C01（すぐに呼ぶ）・C04（取り消すと呼ばない）と同じ OU を、フックの層（画面の寿命との結び）で確かめる。層が違う（関数とフック）ため残す。
- 画面の側の「閉じ終わった後に読み直してフォーカスを移す」は、各機能の画面のテストが確かめる（テストは変えていない）。

### 確かめの Modal の骨組み（`ConfirmDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態]** |  |  |  |  |  |
| IN | IN-1.1 | └ 送信中でない | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.2 | └ 送信中 |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 閉じた後のフォーカスの戻し先を渡す |  |  |  | ◯ |  |
| IN | IN-2 | **[操作]** |  |  |  |  |  |
| IN | IN-2.1 | └ 開くだけ | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ 「やめる」・Escape・実行のボタンを順に押す |  | ◯ |  |  |  |
| IN | IN-2.3 | └ Escape・[×]・実行のボタンを押す |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 開くボタンで開き、実行のボタンで閉じる |  |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |
| OU | OU-1.1 | └ alertdialog で、読み上げの名前は渡した題 | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 外枠に渡した class と data-testid、本文はボタンの並びの前、ボタンの並びに渡した class | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 「やめる」・実行のボタンの文字と [×] の名前は渡した文言 | ◯ |  |  |  |  |
| OU | OU-1.4 | └ はじめのフォーカスは「やめる」 | ◯ |  |  |  |  |
| OU | OU-2 | **[呼び出し]** |  |  |  |  |  |
| OU | OU-2.1 | └ 「やめる」と Escape で `onCancel` を呼び、`onConfirm` を呼ばない |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 実行のボタンで `onConfirm` を1回呼ぶ |  | ◯ |  |  |  |
| OU | OU-3 | **[送信中]** |  |  |  |  |  |
| OU | OU-3.1 | └ 「やめる」が押せず、実行のボタンは `aria-busy` |  |  | ◯ |  |  |
| OU | OU-3.2 | └ どちらの口も呼ばず、開いたまま |  |  | ◯ |  |  |
| OU | OU-4 | **[閉じた後]** |  |  |  |  |  |
| OU | OU-4.1 | └ 渡した戻し先にフォーカスが移る |  |  |  | ◯ |  |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |
| OU | OU-5.1 | └ axe の違反なし |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ConfirmDialog#is an alertdialog with the body before the buttons and the first focus on cancel` [UI]
- C02: `ConfirmDialog#cancels from the cancel button and Escape, and confirms from the confirm button` [UI] — 同じ描画で続けて押し、呼んだ回数を引き継ぐ一連の流れのため1列にした
- C03: `ConfirmDialog#does not close or confirm while busy` [UI]
- C04: `ConfirmDialog#returns the focus to the given element after closing` [UI]
- C05: `ConfirmDialog#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 足した（2巡目 段2）: useradmin の `ConfirmActionDialog`・invitation の `CancelConfirmDialog`・roletransfer の `ApplyConfirmDialog`・tables の `DeleteConfirmModal` が写していた骨組み（alertdialog・はじめのフォーカスは「やめる」・背景のクリックで閉じない・送信中は閉じず押せない）をこの部品にまとめたため、テストを足した（画面の部品ごとにアクセシビリティの検査を1件入れる決まりの C05 を含む）。4つの部品のテスト（`docs/pcl/frontend/useradmin.md`・`invitation.md`・`roletransfer.md`・`tables.md`）は変えていない。
- 重複候補（他のファイル）: C01〜C03 は、4つの部品のテストの「alertdialog・はじめのフォーカス・やめると送らない・送信中は閉じない」の列と同じ OU を、機能の文言で描いた部品の層で確かめる。機能の側は文言・本文・ボタンの見た目の配線を確かめる価値があるため、どちらも残す（「まとめる候補」）。
- 削除の確かめ（`NamedAdminDeleteDialog`、`docs/pcl/frontend/groupadmin.md`）と未保存の変更の確かめ（`LeaveConfirmDialog`、表 38）も同じ形に近いが、この部品は使っていない（本体の整理の範囲の外）。
