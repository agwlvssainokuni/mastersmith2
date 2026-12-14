# 業務データの画面（tables）のテストの PCL

`frontend/src/features/tables/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数のテストも、画面の側のテストとして `[UI]` にします）。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `BusinessDataDetailPage.test.tsx` | UI |
| `BusinessDataFormPage.test.tsx` | UI |
| `BusinessDataListPage.test.tsx` | UI |
| `BusinessDataListPage.write.test.tsx` | UI |
| `BusinessDataProblemView.test.tsx` | UI |
| `BusinessDataTable.test.tsx` | UI |
| `DateTimeField.test.tsx` | UI |
| `DeleteConfirmModal.test.tsx` | UI |
| `RestrictionNotice.test.tsx` | UI |
| `RowActionsMenu.test.tsx` | UI |
| `SearchPanel.test.tsx` | UI |
| `TimeZoneNotice.test.tsx` | UI |
| `businessDataApi.test.ts` | UI |
| `businessDataParse.test.ts` | UI |
| `businessDataParse.property.test.ts` | Prop |
| `businessDataStore.test.ts` | UI |
| `formDiff.test.ts` | UI |
| `formDiff.property.test.ts` | Prop |
| `formValidation.test.ts` | UI・Prop |
| `listPaging.test.ts` | UI |
| `listState.test.ts` | UI |
| `messages.test.ts` | UI |
| `problemMessage.test.ts` | UI |
| `reconcileForm.test.ts` | UI |
| `registration.test.ts` | UI |
| `resolveDateTimeInput.test.ts` | UI・Prop |
| `rowLabel.test.ts` | UI |
| `rowLabel.property.test.ts` | Prop |
| `searchConditions.test.ts` | UI |
| `useRowDetail.test.tsx` | UI |
| `useRowSearch.test.tsx` | UI |
| `useRowWrite.test.tsx` | UI |
| `useScreenPresence.test.tsx` | UI |
| `useTableDefinition.test.tsx` | UI |
| `useTablesTimeZone.test.tsx` | UI |
| `valueFormat.test.ts` | UI |
| `valueFormat.property.test.ts` | Prop |
| `writeOutcome.test.ts` | UI・Prop |
| `references/LookupField.test.tsx` | UI |
| `references/LookupPickerDialog.test.tsx` | UI |
| `references/ReadonlyReferenceField.test.tsx` | UI |
| `references/ReferenceColumnField.test.tsx` | UI |
| `references/ReferenceSelectField.test.tsx` | UI |
| `references/pickerSearch.test.ts` | UI・Prop |
| `references/referenceField.test.ts` | UI・Prop |
| `references/useReferenceLabels.test.tsx` | UI |

パスは `frontend/src/features/tables/` からの相対です。

## 表の目次

1. 業務データの画面の登録（`registration`）（6 列）
2. 業務データの画面の文言（`tablesMessages`）（6 列）
3. 一覧のページの計算（`listPaging`）（19 列）
4. 一覧の状態の既定と直し（`listState`）（8 列）
5. 検索の条件（`searchConditions`、日時以外）（23 列）
6. 検索の条件（`searchConditions`、日時の条件）（25 列）
7. 日時の入力の判定（`resolveDateTimeInput`・`dateTimeKindOf`）（32 列）
8. 値1つの検証（`validateValue`・`effectiveMaxLength`・`isRequiredInput`）（35 列）
9. フォーム全体の検証（`validateForm`）（18 列）
10. 小数の文字の比べ（`formValidation` の `compareDecimalText`）（10 列）
11. 入力の値と送る本文（`formDiff`、日時以外）（19 列）
12. 入力の値と送る本文（`formDiff`、日時の欄・`dateTimeInputKind`）（21 列）
13. 入力の起点の作り直しの判定（`reconcileForm`）（8 列）
14. 行のラベル（`rowLabel`）（13 列）
15. 値の書式（`formatCell`・`groupDigits`、時点以外の型）（19 列）
16. 値の書式（`formatCell`、時点 DATETIME_TZ）（18 列）
17. テーブルの定義の写し（`parseTableDefinition`）（22 列）
18. 列の定義の写し（`parseColumnDefinition`）（19 列）
19. 行の頁・行の詳細の写し（`parseRowPage`・`parseRowDetail`）（17 列）
20. 問題の応答・作成した行のキーの写し（`parseBusinessProblem`・`parseCreatedKey`）（10 列）
21. 参照の項目の写し（`parseReference`）（29 列）
22. 参照の候補の頁・ラベルの写し（`parseReferenceRowPage`・`parseReferenceLabel`）（21 列）
23. 業務データの記憶（`businessDataStore`）（10 列）
24. 書き込みの失敗の分け方（`classifyWriteFailure`）（28 列）
25. 書き込みの成功の分け方（`classifyWriteSuccess`）（14 列）
26. 業務データの読み取りと参照の API（`getDefinition`・`searchRows`・`getRow`・`postWithinLimit`・`searchReferenceRows`・`getReferenceLabel`）（22 列）
27. 業務データの書き込みの API（`createRow`・`updateRow`・`deleteRow`）（10 列）
28. 読み取りの失敗の種類と文言のキー（`readProblemKind`・`readProblemMessageKey`）（17 列）
29. 書き込みの失敗の種類と文言のキー（`writeProblemKind`・`writeProblemMessageKey`）（19 列）
30. 定義の読み直しの判定（`needsDefinitionReload`）（7 列）
31. 項目の誤りの文言のキー（`fieldErrorMessageKey`・`referenceErrorKey`）（12 列）
32. 送った画面にまだ居るかの確かめ（`useScreenPresence`）（4 列）
33. 行の詳細の状態（`useRowDetail`）（6 列）
34. 行の書き込みの送信（`useRowWrite`）（3 列）
35. 業務データの画面の表示のタイムゾーン（`useTablesTimeZone`・`columnsNeedTimeZone`・`searchFieldsNeedTimeZone`）（17 列）
36. テーブルの定義の状態（`useTableDefinition`）（10 列）
37. 一覧と検索の状態（`useRowSearch`）（10 列）
38. 表示のタイムゾーンの案内（`TimeZoneNotice`）（5 列）
39. 行の「操作」（`RowActionsMenu`・`rowActionItems`）（10 列）
40. 開けない・つながらないときの表示（`BusinessDataProblemView`）（7 列）
41. 行えない操作の理由の表示（`RestrictionNotice`・`canWriteWhenConfigured`）（10 列）
42. 削除の確かめ（`DeleteConfirmModal`・詳細の画面からの削除の流れ）（8 列）
43. 業務データの一覧の表（`BusinessDataTable`）（11 列）
44. 日時の欄（`DateTimeField`・`dateTimeHint`・`isDateTimeUsable`）（21 列）
45. 一覧の検索の領域（`SearchPanel`）（13 列）
46. 入力不可の参照の項目（`ReadonlyReferenceField`）（9 列）
47. 参照ピッカーの検索の欄の選び方（`searchInputFor`）（24 列）
48. 参照ピッカーの検索の条件と頁の表示（`validatePickerInputs`・`buildPickerConditions`・`pickerPaging`）（18 列）
49. 参照の項目の部品の選び方（`chooseFieldKind`・`isBlockedRequired`・`readonlyReason`・`lockedReferenceColumns`）（24 列）
50. 参照の選択肢の文（`optionText`・`formatReferenceText`）（23 列）
51. 参照のラベルの1件読み（`useReferenceLabels`）（11 列）
52. カラムごとの部品の選び分け（`ReferenceColumnField`）（7 列）
53. LOOKUP の項目（`LookupField`）（22 列）
54. REFERENCE の選択（`ReferenceSelectField`）（14 列）
55. 参照ピッカーのダイアログ（`LookupPickerDialog`）（28 列）
56. 一覧・詳細の画面の作成・更新・削除の入口（`BusinessDataListPage` の書き込み・詳細の画面を離れたときの削除）（9 列）
57. 行の詳細の画面（`BusinessDataDetailPage`）（13 列）
58. 業務データの一覧の画面（`BusinessDataListPage`）（23 列）
59. 作成・更新の画面（`BusinessDataFormPage`、作成・更新・離れたとき）（23 列）
60. 作成・更新の画面（`BusinessDataFormPage`、参照の項目）（17 列）
61. 作成・更新の画面（`BusinessDataFormPage`、日時の欄）（9 列）

## 重複候補の要約

- 全体で 61 枚の表・946 列。
- 重複が疑われる列の組（各表の「重複候補」で消す候補・まとめる候補として挙げたもの）は約 110 組。消す候補の記述は 64 か所、まとめる候補の記述は 47 か所。
- いちばんはっきりしたもの:
  - 同じ名前の `compareDecimalText` が `searchConditions.ts` と `formValidation.ts` に別々に実装され、テストも `searchConditions#compares decimal texts without losing digits` と `formValidation#compares decimal texts` で同じ組（-0 と 0、末尾の 0、桁の多い大小）を見る。実装とテストの両方の重複。
  - `LookupField#binds the error only to the field, not to the buttons (R-02)` と `LookupField required mark and field binding#points aria-describedby at the error text and sets aria-invalid on the field only (R-02)` は同じ OU（誤りを欄だけに結び、ボタンに結ばない）で、消せるかどうかだけが違う。
  - `BusinessDataFormPage references#keeps the existing unsaved text for a 503 save` と `BusinessDataFormPage update#shows the text for %d %s and keeps the input`（503）は同じ画面・同じ応答・同じ知らせ。
  - `formValidation#checks required and not null in the server order`（NULL 不可の列に null）と `required reference columns ...#keeps the old result for a NOT NULL column that is not a reference`（null）は同じ IN・OU の組。
  - `useRowSearch#shows a 403 as a problem, reloads the menu and work role, and sends no more searches` と `useTableDefinition#reloads the menu and the work role once after a 403 and does not send the request again` は同じ 403 の扱いを別のフックで見る（共通の補助に任せているなら片方は消す候補）。
  - `tables registration#passes the checks of the shell ...` と `tablesMessages#has the same keys in Japanese and English ...` は同じ ja・en のキーの一致を見る。`listState` の時点の既定の値の3列は `searchConditions for date time conditions#puts the default value in the wall clock ...` と同じ組。
- 同じ判定を多くの層で見ているもの: 日時の隙間・重なり・書式の誤りの判定は、`resolveDateTimeInput`・`searchConditions`（日時の条件）・`pickerSearch`・`validateForm`・`formDiff`（日時の欄）・`DateTimeField`・`SearchPanel`・`LookupPickerDialog`・一覧の画面・入力の画面の 10 の表で見ている。判定そのものは `resolveDateTimeInput`（性質ベースのテストを含む）に集め、ほかは結び付けの確かめ1件ずつに絞れる。
- フックと画面で同じ振る舞いを見ているもの: `useRowSearch`（busy・403・帯を待つ）と一覧の画面、`useRowDetail`（札なし・行なし）と詳細の画面、`useScreenPresence` と入力の画面・一覧の画面の「離れた後の答え」、`reconcileForm` と入力の画面の定義の変更。画面の側は経路の確かめとして価値があるが、フックの側と1件ずつ並ぶ。
- 1つの部品・画面にアクセシビリティの確かめが2件以上あるもの（部品ごとに1件の決まりを超えるため、まとめる候補）: `ReadonlyReferenceField`（4）・`LookupPickerDialog`（5）・`BusinessDataFormPage`（5）・`LookupField`（3）・`ReferenceSelectField`（3）・`BusinessDataListPage`（3）・`BusinessDataDetailPage`（2）・`SearchPanel`（2）・`DateTimeField`（2）。
- 英語の文言だけを見るテスト（分岐はほかの列と同じで、英語の文の固定としてしか価値が無いため消す候補）: `TimeZoneNotice#shows the texts in English`・`LookupPickerDialog#shows English texts`・`DateTimeField#shows the texts in English`・`BusinessDataListPage#uses the English texts`・`BusinessDataFormPage update#shows English text`。
- `it.each` で表の全件をなめるもの（`classifyWriteFailure` の 15 の組、`problemMessage writes` の 15 の組、`searchInputFor` の部分一致の 12 の型）は、性質ベースのテストや同じ分岐に包まれる。代表の数件にまとめる候補。
- 決まりで必要なテスト（アクセシビリティ・性質ベースのテスト）は消す候補にせず、まとめる候補として挙げた。

## 表

## 登録・文言

### 業務データの画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録の道の一覧 | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 登録の文言（ja・en）と認証の機能の登録を合わせた検査 |  |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 未ログインで4つの道（一覧・詳細・作成・更新）を開く |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[道]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 道は一覧・詳細・作成・更新の4つ（この順） | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ どの道もログイン済みの利用者向け・シェルの中に置く | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 画面は遅延読み込みで、一覧・詳細・作成は別の画面、作成と更新は同じ画面 |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ サイドバー・利用者のメニューの項目は登録しない | ◯ |  |  |  |  |  |
| OU | OU-2 | **[文言]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ シェルの登録の検査が例外を出さない |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ ja と en のキーの組が一致し、すべて `tables.` で始まる |  |  |  | ◯ |  |  |
| OU | OU-3 | **[道の判定]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 4つの道のすべてで REDIRECT_TO_LOGIN |  |  |  |  | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `tables registration#registers the list, the detail and the form as separate lazy screens for logged-in users in the shell`（道の一覧・利用者・配置） [UI]
- C02: 同上（遅延の画面の区別） [UI] — 同じメソッドを OU の固まりで分けた
- C03: `tables registration#passes the checks of the shell with every message in both languages`（検査を通る） [UI]
- C04: 同上（ja・en のキーの一致と接頭辞） [UI]
- C05: `tables registration#sends logged-out users to the login screen on every path`（一覧・詳細） [UI]
- C06: 同上（作成・更新） [UI] — 4つの道の繰り返しを、読みの画面と書きの画面で2列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 の「ja と en のキーの一致」は `tablesMessages#has the same keys in Japanese and English without the removed placeholder text`（次の表の C01）と同じ IN・OU の組（同じ層）。登録が同じ `tablesMessages` をそのまま渡しているならどちらかは消す候補 [要確認: `registration.messages` が `tablesMessages` そのものか]。
- C05・C06 は同じ分岐（未ログインで LOGGED_IN の道）を道の数だけ繰り返す。`decideRoute` 自体の確かめは `frontend/src/app/` 側の表に任せ、ここは道の登録の確かめとして1件に絞れる（まとめる候補）。

---

### 業務データの画面の文言（`tablesMessages`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象のキー]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ すべてのキー | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 読みの問題の種類（12 種）の文言のキー |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 項目の誤りの理由（FIELD_ERROR_REASONS）の文言のキー |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ 日時の誤りの理由（DATE_TIME_ERROR_REASONS）の文言のキー |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 消した文言のキー（準備中・UTC の注記） | ◯ |  |  |  |  | ◯ |
| OU | OU-1 | **[キーの組]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ ja と en のキーの組が一致する | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ どの文言も空白だけではない（ja・en） |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ ja にキーがある |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.4 | └ en にキーがある |  |  |  | ◯ | ◯ |  |
| OU | OU-1.5 | └ 消したキーが ja・en に無い | ◯ |  |  |  |  | ◯ |
| OU | OU-2 | **[文言の中身]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ 権限なしの ja の文言が決めた文と一致する |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 日時の隙間の誤りの ja の文言に `{{zone}}` の差し込みがある |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 日時の誤りの理由の文言のキーが `tables.error.<理由>` になる |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `tablesMessages#has the same keys in Japanese and English without the removed placeholder text`（キーの組と準備中の文言の削除） [UI]
- C02: 同上（空でない文言） [UI]
- C03: `tablesMessages#has a text for every problem kind and every field error reason`（読みの問題の種類） [UI]
- C04: 同上（項目の誤りの理由） [UI]
- C05: `tablesMessages#has the date and time error texts and no longer has the UTC hint`（日時の誤りの理由） [UI]
- C06: 同上（UTC の注記の削除） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 は前の表の C04 と同じ組。C01 は空の文言の確かめ（C02）と同じテストにあるため、登録の側（C04）を消す候補。
- C04・C05 の en のキーの確かめは C01（ja と en のキーの一致）から導ける（C01 があれば en 側の確かめは消す候補）。
- C05 の OU-2.3（キーの組み立て）は `problemMessage` の表の `fieldErrorMessageKey` の確かめと重なりうる [要確認: problemMessage.test.ts 側の表を参照]。
- C03 の文言そのものの一致は、文言を変えると落ちる英語/日本語の文の固定の確かめ。仕様の文言の固定として残すかは判断が要る。

---

## 一覧の計算・検索の条件・日時の入力

### 一覧のページの計算（`listPaging`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 既定のページの行数 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `totalPages(件数, 行数)` |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `displayRange(ページ, 行数, その頁の件数)` |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `isPageOverflow(その頁の件数, 全件数)` |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ `previousPageFor(ページ, 全件数, 行数)` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.6 | └ `clampPage(値)` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.7 | └ 上限を超える件数（安全な整数の最大） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 0 件 |  | ◯ |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 端数のある件数（行数で割り切れない） |  |  | ◯ | ◯ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 行数ちょうどの件数（1頁が満杯） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 行数より1多い件数 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ その頁が0件で全件数が1以上（行の数を超えた頁） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ その頁に行がある |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 範囲を超えた頁・最後の頁・1頁目 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 0・小数・上限超え・NaN |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 既定は 20 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 頁の数（少なくとも1、上限 MAX_PAGE で頭打ち） |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 表示の範囲（from・to）。0 件なら null |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 頁の行き過ぎの判定（true・false） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 戻る先の頁（最後の頁・1つ前・1より下げない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 1〜上限に収めた整数（小数は切り捨て、NaN は 1） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `listPaging#uses 20 rows per page as the default` [UI]
- C02: `listPaging#counts pages for each page size and keeps at least one page`（0 件） [UI]
- C03: 同上（45 件・20 行） [UI]
- C04: 同上（45 件・50 行） [UI]
- C05: 同上（101 件・100 行） [UI]
- C06: 同上（安全な整数の最大） [UI]
- C07: `listPaging#shows the displayed range of the current page`（1 頁目・満杯） [UI]
- C08: 同上（3 頁目・5 件） [UI]
- C09: 同上（0 件で null） [UI]
- C10: `listPaging#detects a page beyond the rows and goes back to the last page`（0 件で全 45 件） [UI]
- C11: 同上（0 件で全 0 件） [UI]
- C12: 同上（5 件ある） [UI]
- C13: 同上（previousPageFor・5 頁目から最後の 3 頁目へ） [UI]
- C14: 同上（3 頁目から 2 頁目へ） [UI]
- C15: 同上（1 頁目は 1 のまま） [UI]
- C16: `listPaging#clamps page numbers into 1 to the upper limit`（0） [UI]
- C17: 同上（小数） [UI]
- C18: 同上（上限超え） [UI]
- C19: 同上（NaN） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C04 は同じ分岐（端数の切り上げ）を行数を変えて見る（C04 は「1頁に収まる」の例。消す候補）。
- 一覧の画面のテスト（`BusinessDataListPage`）が頁送り・行き過ぎの戻りを画面から見ていれば、C10・C13 と重なる（後の表で記す）。

---

### 一覧の状態の既定と直し（`listState`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `defaultListState(定義, 表示のタイムゾーン)` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ `sanitizeListState(状態, 定義)` |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[検索の項目の定義]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 既定の値を持つ文字の項目 | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 既定の値を持つ時点（DATETIME_TZ）の範囲の項目 |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.3 | └ すべて畳む指定の項目 |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 畳む項目と畳まない項目の混在 |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.5 | └ 検索の項目なし |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 東の帯（UTC より進む） | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 西の帯（UTC より遅れる） |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 未定（null） |  |  |  | ◯ |  |  |  |  |
| IN | IN-4 | **[直す前の状態]** |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 定義から消えた検索の入力・並べ替えに使えない列・2 頁目以降 |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.2 | └ 直す所が無い（使える並べ替え・3 頁目） |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[既定の状態]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 検索は既定の値、並べ替えはサーバーの順（null）、1 頁目、20 行、検索の欄は開く | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 時点の既定の値を表示のタイムゾーンの壁時計の値に直す |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ タイムゾーンが未定なら時点の既定の値を空にする |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 検索の欄は全項目が畳む指定のときだけ閉じる |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-2 | **[直した状態]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 消えた入力と使えない並べ替えを落とし、1 頁目に戻す（行数・開閉は保つ） |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.2 | └ 直す所が無ければ同じ参照の状態を返す |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `listState#starts with the default search, the server order, page 1 and 20 rows` [UI]
- C02: `listState#puts an instant default into the display time zone only when the zone is known (D28)`（Asia/Tokyo） [UI]
- C03: 同上（America/New_York） [UI]
- C04: 同上（null） [UI]
- C05: `listState#starts with the search closed only when every field is collapsed`（全項目が畳む） [UI]
- C06: 同上（混在・項目なしは開く） [UI]
- C07: `listState#drops removed search inputs and an unusable sort and goes back to page 1` [UI]
- C08: `listState#returns the same state when nothing has to change` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C03 は同じ分岐（既知のタイムゾーンで変換）を帯の向きで分けたもの。変換そのものは `valueFormat`・`resolveDateTimeInput` の表で確かめるため、ここは1件で足りる（消す候補は C03。ただし帯の向きの例として弱い価値あり）。
- C06 の「項目なしは開く」は同じ OU の別の入力で、混在と1列にまとめた。
- 一覧の画面のテストで検索の欄の初期の開閉や DSL の変更後の状態の直しを見ていれば、C05〜C07 と重なる（`BusinessDataListPage` の表で記す）。

---

### 検索の条件（`searchConditions`、日時以外）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `defaultSearchInputs` | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `buildConditions`・`resolveSearch`・`countActiveConditions` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `validateSearchInputs` |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `isReadableAs` |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ `compareDecimalText` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[検索の項目と入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 一致（EQUALS）で既定の値あり | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 範囲（RANGE）で既定の値あり |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 選択（CHOICE）で既定の値あり |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 部分一致（CONTAINS）で既定の値なし |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 部分一致に % と _ を含む値・範囲の片端・選択の2値・空の入力・定義に無い入力 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 整数の項目に小数 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 小数の範囲が逆 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 日付の範囲が逆 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 部分一致の通常の文字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 1,000 コードポイントちょうど（サロゲートペア） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 1,001 コードポイント |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[型と文字（`isReadableAs`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 大きい整数の最小値 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 小数の指数表記 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 日時の T 区切り・秒なし |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 時点の時差付き |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 時刻に 25 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 真偽に yes |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.7 | └ 文字に SQL らしい文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4 | **[比べる小数の文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 20 桁と 21 桁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.2 | └ 負の数どうし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.3 | └ 末尾の 0 の違い・-0 と 0・先頭の 0 の違い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[既定の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 演算子に応じた欄（一致は値・範囲は始め・選択は値の一覧）に既定の値 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 空の入力 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 今の項目の埋まった入力だけで条件を作り、% と _ を文字のまま送る |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ resolveSearch は ok で同じ条件、数は 3 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[検証の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 型で読めない（INVALID_VALUE） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 範囲の逆転（RANGE_REVERSED） |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 誤りなし |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 長すぎる（TOO_LONG） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[読めるか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 読める |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.2 | └ 読めない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-5 | **[比べた結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 桁を失わずに大小を返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-5.2 | └ 等しい（0） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `searchConditions#fills the default values for each operator`（EQUALS） [UI]
- C02: 同上（RANGE） [UI]
- C03: 同上（CHOICE） [UI]
- C04: 同上（既定なし） [UI]
- C05: `searchConditions#builds conditions only for filled inputs of the current fields and keeps % and _ as text` [UI]
- C06: `searchConditions#reports values that cannot be read as the type and reversed ranges`（整数） [UI]
- C07: 同上（小数の範囲） [UI]
- C08: 同上（日付の範囲） [UI]
- C09: 同上（部分一致は誤りなし） [UI]
- C10: `searchConditions#accepts values of exactly 1,000 code points and refuses 1,001`（1,000） [UI]
- C11: 同上（1,001） [UI]
- C12: `searchConditions#reads values by type`（BIG_INTEGER） [UI]
- C13: 同上（DECIMAL） [UI]
- C14: 同上（DATETIME） [UI]
- C15: 同上（DATETIME_TZ） [UI]
- C16: 同上（TIME） [UI]
- C17: 同上（BOOLEAN） [UI]
- C18: 同上（STRING） [UI]
- C19: `searchConditions#compares decimal texts without losing digits`（20 桁と 21 桁） [UI]
- C20: 同上（負の数） [UI]
- C21: 同上（末尾の 0） [UI]
- C22: 同上（-0） [UI]
- C23: 同上（先頭の 0） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07 と C08 は同じ分岐（範囲の逆転）の型違い（小数の比べ方と日付の比べ方は別の分岐の可能性があるため弱い）。
- C02（範囲の既定の値）は `listState` の表の C01（既定の検索）と、`defaultListState` が `defaultSearchInputs` を使う形で重なる（同じ層。`listState` の側は1件で足りる）。
- 検索の欄の画面（`SearchPanel`）・一覧の画面のテストが範囲の逆転・長すぎる・型で読めない誤りを画面から見ていれば、C06〜C11 と重なる（各表で記す）。

---

### 検索の条件（`searchConditions`、日時の条件）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目の型と演算子]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 時点（DATETIME_TZ）の範囲 | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 時点の一致 |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.3 | └ 時差を持たない日時（DATETIME）の範囲 |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.4 | └ 時点の部分一致・選択 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 日付（DATE）の一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[入力・既定の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 範囲の両端（終わりは小数秒 6 桁） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 範囲の終わりだけ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 始めが終わりより後（時点） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 同じ時点を小数秒の書き方を変えて両端に |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 時差を持たない日時の同じ時刻 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 時差を持たない日時の小数秒の桁で逆転（.5 と .10） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 夏時間で飛ぶ時刻 |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 夏時間の終わりで重なる時刻（どちらかの選択なし） |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 重なる時刻で後を選ぶ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ T 区切り・秒なし・SQL らしい後ろ・改行の付いた・引用符で囲んだ日時の文字 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 時点の一致の入力と時差を持たない日時の入力 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 時差を持たない日時の入力だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 部分一致の文字・選択の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.14 | └ 時点の範囲の既定の値（Z 表記） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-2.15 | └ 時差の無い時点の既定の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-2.16 | └ 読めない既定の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-2.17 | └ 時差を持たない日時・日付の既定の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.18 | └ 範囲・一致・時差を持たない日時・文字の4つの埋まった入力 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 東の帯 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-3.2 | └ 夏時間のある西の帯 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 未定（null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 範囲の両端を UTC の時点に変えて送る（入れたとおり両端を含む） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 重なる時刻は始めを早い方・終わりを遅い方にする |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 重なる時刻の一致は選ぶまで条件を作らず、選んだ方の時点で作る |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 読めない文字は条件を作らない |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 時点の条件が空ならタイムゾーンが無くても他の条件で検索できる（時差を持たない日時は変えない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 部分一致・選択は変えずに送る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2 | **[検証の誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 範囲の逆転（時点として比べる・小数秒を数として比べる） |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 誤りなし（同じ時点・同じ時刻） |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 時刻の隙間（DATE_TIME_GAP） |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 時刻の重なり（DATE_TIME_OVERLAP） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 日時の書式の誤り（DATE_TIME_FORMAT） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 時点はタイムゾーンが使えない（TIME_ZONE_UNAVAILABLE）、時差を持たない日時は誤りなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[既定の入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 時点の既定の値を表示の帯の壁時計に（時差なしは UTC とみなす） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 読めない既定の値は元の文字のまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 時差を持たない日時・日付はそのまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3.4 | └ 帯が未定なら時点の既定の値は空 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[変換の呼び出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 部分一致・選択では変換しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.2 | └ 1回の呼び出しで日時の条件ごとに1回（計4回）、数えるだけの関数は変換しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `searchConditions for date time conditions#sends the instants of both ends of a range, both ends included as entered (D23, D24)`（両端） [UI]
- C02: 同上（終わりだけ） [UI]
- C03: `searchConditions for date time conditions#compares the ends of a range as instants and accepts the same instant (D25)`（時点の逆転） [UI]
- C04: 同上（時点の同じ時点） [UI]
- C05: 同上（時差を持たない日時の同じ時刻） [UI]
- C06: 同上（時差を持たない日時の逆転） [UI]
- C07: `searchConditions for date time conditions#rejects a skipped time in a range and in an equals condition (D26)`（範囲） [UI]
- C08: 同上（一致） [UI]
- C09: `searchConditions for date time conditions#takes the earlier time for the start and the later time for the end of a range (D27)` [UI]
- C10: `searchConditions for date time conditions#needs a choice for an overlapping time in an equals condition (D27)`（選択なし） [UI]
- C11: 同上（後を選ぶ） [UI]
- C12: `searchConditions for date time conditions#stops %j as an unreadable value and does not send it (D19, D29)`（T 区切り） [UI]
- C13: 同上（秒なし） [UI]
- C14: 同上（SQL らしい後ろ） [UI]
- C15: 同上（改行） [UI]
- C16: 同上（引用符） [UI]
- C17: `searchConditions for date time conditions#cannot convert an instant without a display time zone but sends the others`（検証） [UI]
- C18: 同上（時点の条件が空で検索） [UI]
- C19: `searchConditions for date time conditions#does not convert CONTAINS and CHOICE conditions of a date time type` [UI]
- C20: `searchConditions for date time conditions#puts the default value in the wall clock of the display time zone once it is known (D28)`（時点の範囲） [UI]
- C21: 同上（時差の無い時点） [UI]
- C22: 同上（読めない既定の値） [UI]
- C23: 同上（時差を持たない日時・日付） [UI]
- C24: 同上（帯が未定） [UI]
- C25: `searchConditions for date time conditions#converts each date time condition once per call and not for paging (NFR2.1.5)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C20 と C24 は `listState` の表の C02・C04（時点の既定の値を表示の帯に・帯が未定なら空）と同じ IN・OU の組（同じ層）。`defaultListState` が `defaultSearchInputs` に任せているなら `listState` の側（C02〜C04）は消す候補。
- C12〜C16 は同じ分岐（日時の書式に合わない）の値違い。SQL らしい後ろ・改行は安全の観点の例として残す価値があるが、C12 と C13 はまとめる候補。
- 時刻の隙間・重なり・書式の誤りの判定そのものは `resolveDateTimeInput` の表と重なる（そちらで記す）。
- 検索の欄の画面（`SearchPanel`・`DateTimeField`）が隙間・重なりの選択を画面から見ていれば、C07〜C11 と重なる（各表で記す）。

---

### 日時の入力の判定（`resolveDateTimeInput`・`dateTimeKindOf`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `dateTimeKindOf`（値の型） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 時点（instant）の判定 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |
| IN | IN-1.3 | └ 時差を持たない日時（local）の判定 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-2 | **[値の型（`dateTimeKindOf`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ DATETIME_TZ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ DATETIME |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ DATE・TIME_TZ・STRING |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[入力の文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 決めた書式の壁時計の時刻 |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-3.2 | └ 小数秒 0・3・6 桁 |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ T 区切り・秒なし・全角の数字・閏年でない 2/29・小数秒 7 桁・SQL らしい後ろ・改行・空 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ T 区切り・存在しない日付・秒なし（local） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ 夏時間で飛ぶ時刻 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 夏時間の終わりで重なる時刻 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 1990〜2099 年の任意の時点（秋の切り替わりの重なる時間帯を含む）を壁時計に直し、小数秒を足したもの（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 東の帯 |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 端数の時差の帯（+05:45・-03:30） |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 夏時間のある西の帯 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-4.4 | └ 未定（null） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.5 | └ 解釈できない名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.6 | └ 東・西・null のすべて |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-4.7 | └ 6 つの帯（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.8 | └ 6 つの帯と null（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-5 | **[用途と重なりの選択]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 入力の欄・範囲の始め・範囲の終わり・一致（飛ぶ時刻、前を選んだ状態） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 入力の欄で、選ばない→前→後 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.3 | └ 一致で、選ばない→前→後 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-5.4 | └ 範囲の始め（選択なし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5.5 | └ 範囲の終わりで前を選んだ状態 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-5.6 | └ 4 つの用途と前・後の選択（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[種類（`dateTimeKindOf`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ instant | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ local |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ null |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ok で UTC の時点を送る（重なりなし） |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 小数秒の桁を入れたとおりに保つ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ invalid |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ gap（選択があっても） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 選ぶまで overlap-pending（2つの時差）、選ぶと選んだ方の時点（小数秒も保つ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 範囲の始めは早い方、終わりは遅い方（選択を使わない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ unavailable |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.8 | └ T を入れて変換せずに送る（帯に依らない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 送った時点を壁時計に戻すと入れた文字になる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 同じ重なる文字の範囲の始めは終わりより後にならない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.3 | └ 時差を持たない日時はどの帯でも同じ値を送る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `dateTimeKindOf#maps only DATETIME_TZ and DATETIME to date time fields`（DATETIME_TZ） [UI]
- C02: 同上（DATETIME） [UI]
- C03: 同上（ほかの型） [UI]
- C04: `resolveDateTimeInput for an instant#turns a wall clock time of the display time zone into a UTC instant (D17)`（Asia/Tokyo） [UI]
- C05: 同上（Asia/Kathmandu） [UI]
- C06: 同上（America/St_Johns） [UI]
- C07: `resolveDateTimeInput for an instant#keeps the fraction digits %s as entered`（なし） [UI]
- C08: 同上（.123） [UI]
- C09: 同上（.123456） [UI]
- C10: `resolveDateTimeInput for an instant#rejects %j as unreadable (D19, D29)`（T 区切り） [UI]
- C11: 同上（秒なし） [UI]
- C12: 同上（全角の数字） [UI]
- C13: 同上（2/29） [UI]
- C14: 同上（小数秒 7 桁） [UI]
- C15: 同上（SQL らしい後ろ） [UI]
- C16: 同上（改行） [UI]
- C17: 同上（空） [UI]
- C18: `resolveDateTimeInput for an instant#rejects a time skipped by daylight saving time for %s (D20, D26)`（form） [UI]
- C19: 同上（range-from） [UI]
- C20: 同上（range-to） [UI]
- C21: 同上（equals） [UI]
- C22: `resolveDateTimeInput for an instant#asks which of the two times for %s until one is chosen (D21, D27)`（form。選ばない→前→後の一連の流れのため1列） [UI]
- C23: 同上（equals。同じく1列） [UI]
- C24: `resolveDateTimeInput for an instant#takes the earlier time for the start and the later time for the end of a range (D27)`（始め） [UI]
- C25: 同上（終わり） [UI]
- C26: `resolveDateTimeInput for an instant#is unavailable without a display time zone or with one that cannot be interpreted (D11)`（null） [UI]
- C27: 同上（解釈できない名前） [UI]
- C28: `resolveDateTimeInput for a date time without a zone#sends the text with T and no conversion, whatever the time zone (D14)` [UI]
- C29: `resolveDateTimeInput for a date time without a zone#rejects a text of another shape with the same rules as an instant` [UI]
- C30: `resolveDateTimeInput properties#returns the wall clock time entered when the sent instant is formatted back` [Prop]
- C31: `resolveDateTimeInput properties#never puts the start of a range after its end for the same overlapping text` [Prop]
- C32: `resolveDateTimeInput properties#sends the same value for a date time without a zone whatever the time zone` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04〜C09 と C22〜C25 の ok の場合は C30 の性質（戻すと入れた文字になる）に包まれる。C24・C25 は C31 にも包まれる。C28 は C32 に包まれる。性質ベースのテストは消す候補にしないため、例の列のうち同じ分岐の値違い（C08・C05 など）が消す候補。
- `searchConditions` の表（日時の条件）の C07・C08（隙間）、C09（範囲の重なり）、C10・C11（一致の重なり）、C12〜C16（書式）、C17（帯なし）は、この表の C18〜C27 と同じ判定を検索の条件の側から見る（同じ層）。検索の側は `resolveDateTimeInput` を呼ぶだけなら、検索の側の書式の値の列（C12〜C16）は消す候補で、「誤りの名前に写す」確かめの1件だけを残せる [要確認: `searchConditions` が `resolveDateTimeInput` を使うか]。
- C18〜C21 は4つの用途で同じ OU（gap）。用途で分岐が無ければまとめる候補。

---

## 入力のフォームの計算

### 値1つの検証（`validateValue`・`effectiveMaxLength`・`isRequiredInput`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 | C30 | C31 | C32 | C33 | C34 | C35 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[列の決まり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 必須・NULL 不可の文字の列 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ NULL 不可だけの文字の列（参照でない） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 決まりの無い文字の列 |  |  |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 整数の列 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ DSL の最大の長さ 20・20,000 |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 最小の長さ 3 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 選択肢のある列 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 精度 5・小数 2 桁・最小と最大のある小数の列 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 最大のある大きい整数の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.10 | └ 日付・時点・真偽の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.11 | └ 必須の決まりの無い NULL 不可の参照（選択）の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.12 | └ 必須の決まりの無い NULL 不可の参照（ルックアップ）の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.13 | └ 必須の決まりの無い NULL 可の参照の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-1.14 | └ NULL 可・必須の真偽と、選択・ルックアップの組（ランダム）の参照の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.15 | └ 任意の最大の長さを持つ文字の列（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 空の文字 | ◯ |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.2 | └ null |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 10,000 コードポイント・10,001 コードポイント |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 最小の長さより短い文字 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 選択肢に無い値 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 小数点の2つある文字 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 最大ちょうど |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 小数の桁が多い・整数の桁が多い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 最小より小さい・最大より大きい |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 型の書式に合わない（日付の / 区切り・真偽の yes） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 時差付きの ISO の時点 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.12 | └ 参照の値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.13 | └ 最大の長さちょうど・1 コードポイント多い（サロゲートペアを含む・ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.14 | └ 値を渡さない（`effectiveMaxLength`・`isRequiredInput` を呼ぶ） |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ REQUIRED | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ NOT_NULL |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 誤りなし |  |  |  | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ INVALID_VALUE |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 実際の最大の長さ（DSL の値と 10,000 の小さい方） |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ TOO_LONG・TOO_SHORT |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ NOT_A_CHOICE |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ TOO_MANY_DIGITS |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ OUT_OF_RANGE（数に変えずに比べる） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 空の値で REQUIRED になるのは `isRequiredColumn` が必須と言うときに限る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.11 | └ 入力が必須（true・false） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1.12 | └ 最大ちょうどは誤りなし、1つ多いと TOO_LONG（実際の最大は DSL の値） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `formValidation#checks required and not null in the server order`（必須・空） [UI]
- C02: 同上（必須・null） [UI]
- C03: 同上（NULL 不可・null） [UI]
- C04: 同上（決まりなし・null） [UI]
- C05: 同上（整数・空） [UI]
- C06: `formValidation#counts code points against the shorter of the DSL maximum and 10,000`（既定の最大） [UI]
- C07: 同上（DSL 20） [UI]
- C08: 同上（DSL 20,000） [UI]
- C09: 同上（10,000） [UI]
- C10: 同上（10,001） [UI]
- C11: 同上（短い） [UI]
- C12: 同上（最小の長さで空） [UI]
- C13: `formValidation#checks choices, types, digits and ranges without converting to numbers`（選択肢） [UI]
- C14: 同上（小数点2つ） [UI]
- C15: 同上（最大ちょうど） [UI]
- C16: 同上（小数の桁） [UI]
- C17: 同上（整数の桁） [UI]
- C18: 同上（最小より小さい） [UI]
- C19: 同上（大きい整数の最大） [UI]
- C20: 同上（大きい整数の最大＋1） [UI]
- C21: 同上（日付） [UI]
- C22: 同上（時点） [UI]
- C23: 同上（真偽） [UI]
- C24: `required reference columns that are NOT NULL without the REQUIRED rule#reports REQUIRED for an empty or null reference value`（空） [UI]
- C25: 同上（null） [UI]
- C26: `required reference columns that are NOT NULL without the REQUIRED rule#accepts a reference value and an update that does not change it`（値） [UI]
- C27: `required reference columns that are NOT NULL without the REQUIRED rule#treats a NOT NULL lookup column the same way`（validateValue の空・null） [UI]
- C28: `required reference columns that are NOT NULL without the REQUIRED rule#keeps the old result for a NOT NULL column that is not a reference`（null） [UI]
- C29: 同上（空） [UI]
- C30: `required reference columns that are NOT NULL without the REQUIRED rule#does not make a nullable reference column without the REQUIRED rule required`（validateValue の空・null） [UI]
- C31: `required reference columns that are NOT NULL without the REQUIRED rule#agrees with isRequiredColumn for every nullable and required pair of a reference column` [Prop]
- C32: `required reference columns that are NOT NULL without the REQUIRED rule#reports REQUIRED on a create that does not send a reference value`（isRequiredInput） [UI]
- C33: `required reference columns that are NOT NULL without the REQUIRED rule#keeps the old result for a NOT NULL column that is not a reference`（isRequiredInput） [UI]
- C34: `required reference columns that are NOT NULL without the REQUIRED rule#does not make a nullable reference column without the REQUIRED rule required`（isRequiredInput） [UI]
- C35: `formValidation properties#accepts exactly the maximum length and refuses one code point more, surrogate pairs included`（formDiff.property.test.ts） [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（長さ）: C07・C09・C10 は C35 の性質（最大ちょうどと1つ多い）に包まれる（C09・C10 の 10,000 は DSL の最大が無い既定の場合で、C35 が既定の上限を含むか [要確認: 生成する最大の長さの範囲]）。C07 は消す候補。
- 重複候補: C28 は C03 と同じ IN・OU の組（NULL 不可の文字の列に null → NOT_NULL。同じ層）。C28 は参照の直しの後も前の結果を保つことの確かめとして置いたもので、消す候補。
- C24・C25・C27・C30 は C31 の性質（空の値で REQUIRED になるのは必須の列のときだけ）に空の値の分が包まれる（null の分は包まれない）。C27 の空・C30 の空は消す候補。
- C09・C10 の長さの境は `searchConditions` の表（日時以外）の C10・C11（1,000 コードポイントの境）と観点が同じで上限の値が違う（重複ではない）。
- 入力の画面（`BusinessDataFormPage`）が必須・長すぎるなどの誤りを画面で見ていれば重なる（その表で記す）。

---

### フォーム全体の検証（`validateForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作成・更新]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 更新 |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 必須の列・決まりの無い列・入力できない列 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 必須の時点の列と時差を持たない日時の列 |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 必須の時点の列だけ |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 参照を読む権限が無い必須の参照の列 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 必須の決まりの無い NULL 不可の参照（選択）の列 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.6 | └ 必須の決まりの無い NULL 不可の参照（ルックアップ）の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ NULL 不可の参照でない列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.8 | └ NULL 可の参照の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[送る値・追加の引数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 何も送らない | ◯ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.2 | └ 長すぎる値を送る |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 時点の欄の書式が合わない（夏時間のある西の帯） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 時点の欄が夏時間で飛ぶ時刻 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 時点の欄が重なる時刻で選択なし |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 表示のタイムゾーンなしで時点の欄に正しい書式、日時の欄に合わない書式 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 重なる時刻で前を選んだ時点の欄（日時の判定の引数あり） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 同じ値で日時の判定の引数なし |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 入力不可の列の一覧の引数にその列を入れる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 入力不可の列の一覧の引数なし |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ 参照に空の値を送る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.12 | └ 参照に値を送る |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 送らない必須の列に REQUIRED | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |
| OU | OU-1.2 | └ 誤りなし |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  | ◯ | ◯ |
| OU | OU-1.3 | └ 送った列だけを確かめる（TOO_LONG） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 日時の理由（書式・隙間・重なり）をサーバーの決まりより先に、送らない必須の列でも REQUIRED ではなく出す |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 時点は TIME_ZONE_UNAVAILABLE、日時は DATE_TIME_FORMAT |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[送る値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 選んだ方の時点（小数秒付き）を送る値にする |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `formValidation#reports required columns that a create does not send, and checks only sent columns on update`（作成） [UI]
- C02: 同上（更新・空） [UI]
- C03: 同上（更新・長すぎる） [UI]
- C04: `formValidation#reports date time fields that cannot be resolved before any server rule`（書式） [UI]
- C05: 同上（隙間） [UI]
- C06: 同上（重なり） [UI]
- C07: 同上（帯なし） [UI]
- C08: `formValidation#accepts a resolved date time and keeps the old result without the date time argument`（引数あり） [UI]
- C09: 同上（引数なし） [UI]
- C10: `validateForm with locked reference columns#does not check a locked column and keeps the old result without the argument`（引数あり） [UI]
- C11: 同上（引数なし） [UI]
- C12: `required reference columns that are NOT NULL without the REQUIRED rule#reports REQUIRED on a create that does not send a reference value` [UI]
- C13: `required reference columns that are NOT NULL without the REQUIRED rule#reports REQUIRED for an empty or null reference value`（validateForm） [UI]
- C14: `required reference columns that are NOT NULL without the REQUIRED rule#accepts a reference value and an update that does not change it`（作成で値） [UI]
- C15: 同上（更新で送らない） [UI]
- C16: `required reference columns that are NOT NULL without the REQUIRED rule#treats a NOT NULL lookup column the same way`（validateForm） [UI]
- C17: `required reference columns that are NOT NULL without the REQUIRED rule#keeps the old result for a NOT NULL column that is not a reference`（validateForm） [UI]
- C18: `required reference columns that are NOT NULL without the REQUIRED rule#does not make a nullable reference column without the REQUIRED rule required`（validateForm） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12 と C16 は選択とルックアップで同じ OU（参照の必須の判定が入力の部品に依らない）。前の表の C31（性質）が両方の部品を含むため、C16 はまとめる候補。
- C04〜C06 の日時の理由の判定は `resolveDateTimeInput` の表（C10〜C23）と同じ判定を、フォームの検証の順（REQUIRED より先）の確かめとして見る。理由ごとの3件は1件にまとめられる（順の確かめは理由に依らない）。
- C08 の送る値は `formDiff` の表で `diffForm` の日時の扱いを見ていれば重なる（そちらで記す）。

---

### 小数の文字の比べ（`formValidation` の `compareDecimalText`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[比べる2つの文字]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ -0 と 0 | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 末尾の 0 の違い（0.10 と 0.1） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 負と正 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 20 桁どうし（最後の桁だけ違う） |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 指数表記 |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 等しい負の数（同じ文字・末尾の 0 の違い） |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.7 | └ 負の数どうしの大小（両方の向き） |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.8 | └ ±10^30 の範囲の任意の整数・小数の組（ランダム） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 0（等しい） | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ -1・1（桁を失わずに大小） |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ |  |
| OU | OU-1.3 | └ undefined（比べられない） |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ -0 ではなく +0 |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.5 | └ 符号が数の大小と一致する |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `formValidation#compares decimal texts`（-0 と 0） [UI]
- C02: 同上（0.10 と 0.1） [UI]
- C03: 同上（-2 と 1） [UI]
- C04: 同上（20 桁） [UI]
- C05: 同上（1e3） [UI]
- C06: `formValidation#returns +0, not -0, for two equal negative decimal texts`（-28 と -28） [UI]
- C07: 同上（-1.50 と -1.5） [UI]
- C08: 同上（-28 と -27） [UI]
- C09: 同上（-27 と -28） [UI]
- C10: `formValidation properties#compares decimal texts like their numeric values without losing digits`（formDiff.property.test.ts） [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（性質）: C01〜C04・C08・C09 は C10 の性質に包まれる（C05 の指数表記と C06・C07 の +0 は包まれない）。C03・C08・C09 は消す候補。
- 重複候補: 同じ名前の関数 `compareDecimalText` が `searchConditions.ts` と `formValidation.ts` に別々に実装されており、テストも両方にある。C01（-0 と 0）は `searchConditions` の表（日時以外）の C22 と、C02（末尾の 0）は同じ表の C21 と、C04（桁の多い大小）は C19 と同じ IN・OU の組（同じ層・別の実装）。実装を1つにまとめれば、テストもまとめる候補（実装の重複の指摘でもある）。
- C08・C09 は同じ分岐の向き違い（C09 は消す候補）。

---

### 入力の値と送る本文（`formDiff`、日時以外）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数・作成と更新]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `initialInputs`（作成） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `initialInputs`（更新） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `diffForm`（作成） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ `diffForm`（更新） |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.5 | └ `hasFormChanges`（更新） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.6 | └ `toInputValue` |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[列と入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ キー・文字・小数・真偽（チェック・スイッチの必須）・伏せ字・時点・日時・入力できない列の一式 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 作成で一部に値（大きい小数・記号を含むキー・日時）を入れる |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 詳細の値（null を含む）から更新の欄を作る |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 更新で文字と小数を空にし、真偽を変える |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 更新で何も触らない（null の真偽・空のパスワード） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 更新でパスワードを打つ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 先頭だけを受けた列を更新で変える |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 変えない・変える・変えて元に戻す |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 伏せ字の列の値 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 任意の列と任意の初めの値・今の値（ランダム） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 任意の桁の大きい整数・小数（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.12 | └ 使える参照と候補が多くて入力不可の参照の列で、両方を変える |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.13 | └ 任意の列と入力不可の列の組（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[入力不可の列の引数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ あり |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ |
| IN | IN-3.2 | └ なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |
| OU | OU-1 | **[初めの入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 作成は空で、必須の真偽だけ false、入力できない列は持たない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 更新は詳細の値（null は空）、キーと読み取りだけの列は持たない、時点は表示の帯の壁時計（小数秒の桁はそのまま） |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 先頭だけを受けた列は持たない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 伏せ字の値は空 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[送る本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 作成は空でない値と必須の真偽だけを送り、日時は帯で変える、桁を保つ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 更新は変えた列だけ、文字の消去は空の文字・ほかは null |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 送らない（空の本文） |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 打ったパスワードを送る |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 変えていない列は更新の本文に入らない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 大きい整数・小数の桁を保つ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.7 | └ 入力不可の列を送らない（作成・更新） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  | ◯ |
| OU | OU-2.8 | └ 引数が無ければ両方を送る（前と同じ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[変わったか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ false |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ true |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `formDiff#starts a create form empty except required booleans, which start false` [UI]
- C02: `formDiff#sends only non empty values on create and converts date times in the form time zone` [UI]
- C03: `formDiff#fills an update form from the detail values and leaves out key and read-only columns` [UI]
- C04: `formDiff#sends only changed columns on update and clears strings with "" and others with null` [UI]
- C05: `formDiff#does not send an untouched null boolean nor an empty password, and sends a typed password`（触らない） [UI]
- C06: 同上（打つ） [UI]
- C07: `formDiff#treats a truncated column as read-only on update` [UI]
- C08: `formDiff#reports changes against the first input values`（変えない） [UI]
- C09: 同上（変える） [UI]
- C10: 同上（戻す） [UI]
- C11: `formDiff#keeps masked values out of the first input value` [UI]
- C12: `formDiff properties#never puts an unchanged column into the update body` [Prop]
- C13: `formDiff properties#keeps every digit of BIGINT and DECIMAL values` [Prop]
- C14: `formDiff with locked reference columns#does not send a locked column and gives the same result without the argument`（更新・引数あり） [UI]
- C15: 同上（更新・引数なし） [UI]
- C16: 同上（作成・引数あり） [UI]
- C17: `formDiff with locked reference columns#does not count a change of a locked column`（引数あり） [UI]
- C18: 同上（引数なし） [UI]
- C19: `formDiff locked columns property#never puts a locked column into the body` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05・C10 は C12 の性質（変えていない列は送らない）に包まれる（C05 は null の真偽・空のパスワードの例）。C14・C16 は C19 に包まれる。性質ベースのテストは消す候補にしないため、C10・C16 が消す候補。
- C02 の大きい小数の桁を保つことは C13 に包まれる（C02 は作成の本文全体を見るため残る）。
- C09 と C18 は同じ OU（変わった）で、C18 は入力不可の列の引数が無い場合の確かめ。
- 入力の画面（`BusinessDataFormPage`）が送る本文（変えた列だけ・パスワード・入力不可の参照）を見ていれば重なる（その表で記す）。

---

### 入力の値と送る本文（`formDiff`、日時の欄・`dateTimeInputKind`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `toInputValue` | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `diffForm`・`resolveFormDateTimes` |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ `dateTimeInputKind` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2 | **[列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 時点の欄 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 時差を持たない日時の欄 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.3 | └ 時点の文字・複数行の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 時差を持たない日時の部品なし・日時の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 日付の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 時点の選択肢・ルックアップ、日時の参照の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2.7 | └ 時点と時差を持たない日時の欄（ランダムな値） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[値・操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 読めない保存済みの時点 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 帯なしで変換 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 重なる時刻の保存済みの時点を触らずに別の欄を変える |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 時点を変えて元の文字に戻す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 作成で重なる時刻を入れる（選ばない→後を選ぶ） |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 更新で飛ぶ時刻・書式の誤り・帯なし |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 更新で時点を空にする |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 判定の結果を渡して送る・渡さずに送る |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.9 | └ 選びの済んでいない判定の結果を渡す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.10 | └ 作成で時差を持たない日時を入れる（西の帯・帯なし） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.11 | └ 更新で選択肢・参照の日時の値を返したまま、一部を変える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.12 | └ 任意の時点・帯で、触らない（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.13 | └ 任意の時点の初めの値を判定し直す（重なりを除く・ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.14 | └ 任意の時差を持たない日時をどの帯でも（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[初めの入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 読めない時点は元の文字・帯なしは変換しない | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 選択肢・参照の日時は返したまま |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[送る本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 触らない・戻した時点は送らず、判定もしない |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ 選ぶまで送らない（判定は overlap-pending）、選ぶと選んだ方の時点 |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 判定できない時点は送らず、理由（gap・invalid・unavailable）を返す |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 空にした日時は null を送り、判定しない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 判定の結果を渡せば変換し直さない（変えた欄の数だけ変換）、渡さなければ変換して同じ本文 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 判定の結果のうち ok のものだけを使い、ほかは送らず、変換しない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 時差を持たない日時は帯に依らず T を入れて送る |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.8 | └ 選択肢・参照の日時は変換せず変えた値だけを送り、判定しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.9 | └ 初めの値を判定すると元の時点に戻る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[日時の欄の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ instant |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ local |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.3 | └ null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `formDiff date time fields#keeps an unreadable instant as the original text and leaves it unconverted without a zone`（読めない） [UI]
- C02: 同上（帯なし） [UI]
- C03: `formDiff date time fields#does not send an untouched instant after another field is changed (D35)` [UI]
- C04: `formDiff date time fields#does not send an instant changed and changed back to the first text (D35)` [UI]
- C05: `formDiff date time fields#sends the chosen time of an overlapping wall clock time and holds it back until chosen (D21)`（選ばない） [UI]
- C06: 同上（後を選ぶ） [UI]
- C07: `formDiff date time fields#does not send an instant that cannot be resolved and reports why`（gap） [UI]
- C08: 同上（invalid） [UI]
- C09: 同上（unavailable） [UI]
- C10: `formDiff date time fields#clears a changed date time with null and does not resolve an empty field` [UI]
- C11: `formDiff date time fields#reuses the resolutions on save so each changed date time field is converted once (NFR2.1.4)`（一連の流れのため1列） [UI]
- C12: `formDiff date time fields#uses only the ok wire of a given resolution and leaves out the others` [UI]
- C13: `formDiff date time fields#sends a date time without a zone with T whatever the form time zone (D14)` [UI]
- C14: `dateTimeInputKind#treats only text parts of instant and local date time columns as date time inputs`（時点） [UI]
- C15: 同上（日時） [UI]
- C16: 同上（日付） [UI]
- C17: 同上（選択肢・参照） [UI]
- C18: `dateTimeInputKind#keeps the values of choice and reference date time columns as returned` [UI]
- C19: `formDiff date time properties#never sends an untouched date time field whatever the time zone` [Prop]
- C20: `formDiff date time properties#returns to the original instant when the first value of an instant is resolved, except for overlaps` [Prop]
- C21: `formDiff date time properties#keeps the first value and the sent value of a date time without a zone in every time zone` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C04 は C19 に、C13 は C21 に包まれる（性質ベースのテストは消す候補にしない）。C04 は消す候補（C03 は重なる時刻の判定をしないことも見るため残る）。
- C07〜C09 の理由の判定は `resolveDateTimeInput` の表（C10〜C27）と同じ判定を、フォームの側から見る。`formValidation` の表（フォーム全体の検証）の C04〜C07 も同じ3つの理由を見る。3つの表で同じ理由の組を3回見ており、フォームの側（この表と `validateForm`）はそれぞれ1件にまとめる候補。
- C06 は `validateForm` の表の C08（前を選んだ時点を送る値にする）と同じ OU を選ぶ方を変えて見る（同じ層）。
- C13 は `resolveDateTimeInput` の表の C28 と同じ OU（帯に依らず T を入れる）。

---

### 入力の起点の作り直しの判定（`reconcileForm`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今の入力の状態]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ まだ開いていない（null） | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 開いて編集した（同じ定義） |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 開いて編集した（帯あり・重なりの選択と判定の結果を持つ） |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 帯なしで開いた |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 開いて、後で編集できなくなる列を変えた |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 開いて何も変えていない |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 帯なしで開いて参照の列を変えた |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[今回の定義・行]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 更新で行の値あり | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 作成で行の値なし |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 同じ定義（帯は別の値） |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 定義が変わった（列は同じ、帯は別の値） |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-2.5 | └ 定義が変わり、ある列が更新で編集できなくなった |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.6 | └ 定義が変わり、参照の列が候補が多くて入力不可になった |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ open（定義のキー・行の値の初めの入力・今の入力は初めと同じ・版 0・帯を固定・選択と判定は空） | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ open（作成は空の入力・帯は null） |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ keep（作り直さない） |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ rebase（新しい定義のキー、編集できる入力は保つ、版を1上げる、開いたときの帯を使い続ける、選択は保ち判定は消す、知らせなし） |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ rebase で帯を今の値に固定する |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 編集できなくなった列の変更を捨て、捨てた知らせ（一覧へ戻らない） |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 変えていない列が外れても知らせない |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 入力不可になった参照の入力を初めの値に戻し、捨てた知らせ |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `reconcileForm#opens the form from the row values and fixes the time zone` [UI]
- C02: `reconcileForm#opens an empty create form without row values` [UI]
- C03: `reconcileForm#keeps the form while the definition is the same` [UI]
- C04: `reconcileForm#rebases on a changed definition, keeps still editable inputs and clears the notice` [UI]
- C05: `reconcileForm#fixes the current time zone when a form without one gains a time column` [UI]
- C06: `reconcileForm#discards changes of columns that are no longer editable and notifies` [UI]
- C07: `reconcileForm#does not notify when a dropped column was not changed` [UI]
- C08: `reconcileForm#discards inputs of reference columns that became locked (D35)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（どの列も別の分岐）。C01・C02 の初めの入力は `formDiff` の表（日時以外）の C01・C03（`initialInputs`）を経由した結果で、初めの値の中身の確かめは `formDiff` の側に任せられる（まとめる候補）。
- 入力の画面（`BusinessDataFormPage`）が定義の変更での作り直し・捨てた知らせを画面で見ていれば、C04・C06・C08 と重なる（その表で記す）。

---

## 値の表示・行のラベル

### 行のラベル（`rowLabel`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `rowLabelParts`・`rowLabelText`・`rowLinkText` | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ `rowLinkColumn` |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2 | **[ラベルの列の値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 文字・数（書式あり）の通常の値 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空白だけ・NULL・伏せ字の列・バイナリの列 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 前後・内側に空白や改行を持つ値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ ラベルの列が無い（部分が0個） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ マークアップを含む値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 時点（DATETIME_TZ）の値 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2.7 | └ 任意の型・任意の値（NULL・空・空白・数・真偽・時点・伏せ字・バイナリ）の 1〜4 列（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 東の帯 | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 西の帯 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ 読み込みの失敗（error） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.4 | └ 東・西・端数の帯・失敗のいずれか（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[行のリンクの列の条件]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 既定の定義（先頭のラベルの列が一覧にあり、詳細が許される） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ ラベルの列なし |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.3 | └ 詳細の操作が許されない（一覧だけ） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-4.4 | └ 先頭のラベルの列が一覧の列に無い |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[ラベル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ rowLabelColumns の順に書式を当てた見える文字の部分 | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ ラベルの文は部分を空白でつなぐ・リンクの文は先頭の部分 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NULL・伏せ字・バイナリの語、空白だけは空の語 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 空白をアクセシブルな名前と同じく詰める |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 部分が無ければラベル・リンクとも空の語 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ マークアップを文字のまま残す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 時点の部分は表示のタイムゾーンで一覧のセルと同じ文字（オフセット付き） |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-1.8 | └ タイムゾーンの失敗では時点の部分が「表示できない」の語 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[リンクの列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 先頭のラベルの列の名前 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ null（リンクを置かない） |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-3 | **[性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ リンクの文は空でなく、「詳細: 表示名 ラベル」と行の操作の名前の両方に含まれる（WCAG 2.5.3） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `rowLabel#builds the label from formatted visible text in the rowLabelColumns order` [UI]
- C02: `rowLabel#uses the NULL, masked and binary words and turns blank parts into the empty word` [UI]
- C03: `rowLabel#collapses white space like an accessible name` [UI]
- C04: `rowLabel#returns the empty word when there are no label columns` [UI]
- C05: `rowLabel#keeps markup in values as text` [UI]
- C06: `rowLabel#puts the row link on the first label column only when it is listed and detail is allowed`（既定） [UI]
- C07: 同上（ラベルの列なし） [UI]
- C08: 同上（一覧だけ） [UI]
- C09: 同上（一覧に無い列） [UI]
- C10: `rowLabel#shows an instant part in the display time zone, the same text as the cell (D6)`（Asia/Tokyo） [UI]
- C11: 同上（America/New_York） [UI]
- C12: 同上（error） [UI]
- C13: `rowLabel properties#always contains the visible link text in the link name and the row actions name` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C04 の個々の値（空・NULL・伏せ字・バイナリ）は C13 の性質（リンクの文が空でない）の入力に含まれる。ただし C13 は語の中身を見ないため、C02・C04 は語の確かめとして残る（重複なし）。
- C10・C11 の時点の書式は `valueFormat` の表の時点のセルの書式と同じ変換を見る（ラベルが同じ関数を使うことの確かめとして C10 の1件で足り、C11 は消す候補）。
- C05 の「マークアップを文字のまま」は描画しない関数の確かめで、React が文字として出すため、画面の側（`BusinessDataTable` など）でも同じ確かめがあれば重なる。

---

### 値の書式（`formatCell`・`groupDigits`、時点以外の型）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 文字の列 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| IN | IN-1.2 | └ 伏せ字の列 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ バイナリの列 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 数（DECIMAL・桁区切りの書式） |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 真偽（はい・いいえの書式） |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 真偽（オン・オフの書式） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 真偽（書式の指定なし） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 時差を持たない日時（DATETIME） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-1.9 | └ 時差付きの時刻（TIME_TZ） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.10 | └ 時刻（TIME）・日付（DATE） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.11 | └ 列なし（`groupDigits` を直接呼ぶ） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ NULL・未定義 | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空の文字 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 負の小数 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 20 桁を超える整数部と 10 桁の小数部 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 3 桁以下の数 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 数でない文字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ true・false |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 真偽でない文字 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 時刻の Z 表記・時差付きの表記 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.10 | └ マークアップ・スクリプトの URL |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.11 | └ 任意の符号・最大 41 桁の整数・最大 12 桁の小数（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.12 | └ 空でない任意の文字（書記素単位・ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.13 | └ 1990〜2100 年の日時（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 東の帯だけ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ 東・西・失敗のすべて |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-3.3 | └ 夏時間・端数の時差を含む 5 つの帯（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[種類と文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ null の種類と「値なし」の語 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ text の種類で空の文字のまま |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ masked の種類と伏せ字 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ binary の種類と「バイナリ」の語 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 3 桁ごとに区切り、桁を失わない |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 区切らない・そのまま返す |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 書式の語（はい・いいえ・オン・オフ）。指定なしは はい・いいえ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 真偽でない文字はそのまま |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 保存した値のまま（日時は T を空白に、Z は +00:00 に）。どの帯でも同じ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ |
| OU | OU-1.10 | └ マークアップを文字のまま text の種類で返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |
| OU | OU-2 | **[時点の整形の呼び出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 時点の整形を呼ばない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `formatCell#shows NULL, an empty string, masked and binary values distinctly`（null・undefined） [UI]
- C02: 同上（空の文字） [UI]
- C03: 同上（伏せ字） [UI]
- C04: 同上（バイナリ） [UI]
- C05: `formatCell#groups digits as text without losing digits`（負の小数） [UI]
- C06: 同上（長い数） [UI]
- C07: 同上（3 桁） [UI]
- C08: 同上（`groupDigits` に数でない文字） [UI]
- C09: `formatCell#shows booleans in the words of the list format`（はい・いいえ） [UI]
- C10: 同上（オン・オフ） [UI]
- C11: 同上（書式なし） [UI]
- C12: 同上（真偽でない値） [UI]
- C13: `formatCell#shows the types without a zone as stored, whatever the display time zone (D3, D4)`（DATETIME） [UI]
- C14: 同上（TIME_TZ） [UI]
- C15: 同上（TIME・DATE） [UI]
- C16: `formatCell#returns markup and script-like values as plain text` [UI]
- C17: `formatCell properties#keeps every digit of a grouped number in order` [Prop]
- C18: `formatCell properties#returns any string of a text column unchanged` [Prop]
- C19: `formatCell properties#shows a value of a type without a zone the same in every display time zone` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05・C06 は C17（性質）に包まれる（同じ OU。例として C06 の長い桁の1件を残し C05 は消す候補。性質ベースのテストは消す候補にしない）。
- C16 は C18 に包まれる（任意の文字がそのまま）。マークアップの明示の例として残すかの判断。消す候補は C16。
- C13 は C19 に包まれる（帯に依らない）。C13 は失敗の帯と整形の呼び出しなしを見るため、価値は C19 に無い分だけ残る。
- C16 の「マークアップを文字のまま」は `rowLabel` の表の C05 と同じ観点（同じ層・別の関数）。

---

### 値の書式（`formatCell`、時点 DATETIME_TZ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日の境目を越える時点（+00:00 表記） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 年の境目を越える時点（Z 表記） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 小数秒の桁が 0・3・6 |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 夏時間に入る前後の時点 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 夏時間が終わる前後（同じ壁時計が2回）の時点 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 時差の分に端数がある帯での時点 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 読めない値（0 の日付・存在しない日付） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ マークアップ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.9 | └ NULL |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.10 | └ 空の文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.11 | └ 時点・NULL・小数秒付き・読めない値の混在（文字の列と並べて書式する） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.12 | └ 1990〜2100 年の時点、小数秒 0・3・6 桁（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 東の帯 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 夏時間のある西の帯 |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 端数の時差の帯（+05:45・+09:30・-03:30） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 読み込みの失敗（error） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.5 | └ 解釈できない名前 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 夏時間・端数を含む 5 つの帯（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[文字]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 表示の帯の日付と時刻と時差（日・年が繰り上がる） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 小数秒の桁を丸めず詰めない |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 夏時間の前後で時差が変わる |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 時差の分の端数を保つ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 読めない値は元の文字のまま（時差なし） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ unavailable の種類と「時刻を表示できません」 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-1.7 | └ NULL は null の種類、空は空の文字のまま |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-1.8 | └ 書式の文字を読み戻すと元の時点と同じで、小数秒の桁も同じ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[時点の整形の呼び出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 呼ばない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.2 | └ 時点の値ごとに1回（NULL では呼ばず、文字の列では呼ばない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `formatCell for an instant#moves the date at the day boundary in the display time zone`（日の境目） [UI]
- C02: 同上（年の境目） [UI]
- C03: `formatCell for an instant#keeps the fraction digits of %s without rounding or padding`（端数なし） [UI]
- C04: 同上（3 桁） [UI]
- C05: 同上（6 桁） [UI]
- C06: `formatCell for an instant#changes the offset around the daylight saving time changes of America/New_York`（3 月） [UI]
- C07: 同上（11 月） [UI]
- C08: `formatCell for an instant#keeps the minute fraction of the offset of %s`（Asia/Kathmandu） [UI]
- C09: 同上（Australia/Darwin） [UI]
- C10: 同上（America/St_Johns） [UI]
- C11: `formatCell for an instant#shows an unreadable value as the original text without an offset (D5)`（読めない日付） [UI]
- C12: 同上（マークアップ） [UI]
- C13: `formatCell for an instant#shows the short text and does not format while the display time zone fails (D11)` [UI]
- C14: `formatCell for an instant#keeps NULL and an empty string as they are even while the display time zone fails (D7)`（NULL） [UI]
- C15: 同上（空の文字） [UI]
- C16: `formatCell for an instant#formats each instant value once and never for the other types (NFR2.1.3)` [UI]
- C17: `formatCell for an instant#treats a display time zone name that cannot be interpreted like a failure` [UI]
- C18: `formatCell properties#shows the same instant with the offset of the display time zone and the fraction as returned` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C05・C08〜C10 は C18 の性質（同じ時点に読み戻せる・小数秒の桁が同じ）に包まれる。例の値（境目・端数の時差）を明示する価値はあるが、C03 と C04・C05 は同じ分岐（端数をそのまま写す）の桁違い → C04 は消す候補。C08〜C10 も同じ分岐の帯違いで、1件（C08）に絞れる（消す候補 C09）。
- C12 のマークアップは C11 と同じ分岐（読めない値）で、`formatCell` の文字の列の C16（前の表）と観点が重なる。
- 時点の書式は `rowLabel` の表の C10〜C12 と同じ変換を見る（前の表に記した）。
- 時差の端数・夏時間の変換そのものは `shared/format/timeZone` の側のテストでも確かめていれば重なる [要確認: frontend/src/shared の PCL を参照]。

---

## 応答の写し（businessDataParse）

### テーブルの定義の写し（`parseTableDefinition`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 見本の定義をもとにした本文 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ null・文字・数・配列・undefined |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 任意の JSON（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[変えた所]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 省ける項目（制限の理由・列の書式・幅・入力の部品）を省き、知らない項目を足す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 求めたのと違うテーブル名 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ スキーマ名の大文字と小文字が違う |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 知らない操作 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 知らない制限の理由 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 表示名の言語が欠ける |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 定義の ID の型が違う |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 真偽の旗が文字 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 並べ替えの向きが知らない値 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 検索の項目の形が欠ける |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[作成で編集できる詳細の列（B6）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 入力の部品・必須・NULL 可がそろう |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 入力の部品が null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 入力の部品が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 入力の部品が lookup で参照なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.5 | └ 知らない入力の部品 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.6 | └ 必須が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.7 | └ NULL 可が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.8 | └ NULL 可が真偽でない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.9 | └ 編集できない列で入力の部品が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 定義を写す（定義の ID・スキーマ・テーブル・主キー・操作・制限の理由・既定の並べ替え・列の型と書式） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 省いた項目は null、入力の部品の項目は持たない、知らない項目は写さない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 受け付ける（undefined でない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ undefined（壊れた形） |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.5 | └ 例外を出さず、undefined かオブジェクトを返す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `parseTableDefinition#copies a well-formed definition including the fields added by U1` [UI]
- C02: `parseTableDefinition#accepts missing nullable fields as null and ignores unknown fields` [UI]
- C03: `parseTableDefinition#rejects a definition of another table than the requested one`（テーブル名） [UI]
- C04: 同上（スキーマ名の大小） [UI]
- C05: `parseTableDefinition#rejects %s`（an unknown operation） [UI]
- C06: 同上（an unknown restriction reason） [UI]
- C07: 同上（a missing display name language） [UI]
- C08: 同上（a broken definition id） [UI]
- C09: 同上（a non boolean flag） [UI]
- C10: 同上（a broken sort key） [UI]
- C11: 同上（a broken search field） [UI]
- C12: `parseTableDefinition#rejects null and non objects`（5 つの値。同じ分岐のため1列） [UI]
- C13: `businessDataParse write material (B6)#accepts an editable column with formPart, required and nullable` [UI]
- C14: `businessDataParse write material (B6)#treats an editable column whose %s as a broken shape`（formPart is null） [UI]
- C15: 同上（formPart is missing） [UI]
- C16: 同上（formPart is lookup without a reference） [UI]
- C17: 同上（formPart is unknown） [UI]
- C18: 同上（required is missing） [UI]
- C19: 同上（nullable is missing） [UI]
- C20: 同上（nullable is not a boolean） [UI]
- C21: `businessDataParse write material (B6)#accepts formPart null for a column that is not editable` [UI]
- C22: `businessDataParse properties#never throws on any JSON and returns undefined or an object`（定義・頁・詳細の3つを同時に見る。頁・詳細の分は次の表で参照する） [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12 は C22（任意の JSON）に OU の一部（undefined を返す）で包まれる。C22 は undefined かオブジェクトかしか見ないため、C12 の「必ず undefined」は残る（重複は弱い）。
- C16 は次の表（`parseColumnDefinition`）の C01（lookup で参照なし）と同じ分岐を定義の側から見る（同じ層）。定義の写しが列の写しを使うことの確かめとして1件で足り、C16 は消す候補。C17 も次の表の C02（知らない入力の部品）と同じ組（消す候補）。

---

### 列の定義の写し（`parseColumnDefinition`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力の部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ lookup で参照なし（既定・null） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 知らない入力の部品 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ text |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ select で REFERENCE の参照 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ lookup で LOOKUP の参照（使える・候補が多くて止められた） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.6 | └ lookup で REFERENCE の参照 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[型・書式]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 知らない値の型 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 知らない一覧の書式 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[検証の材料・幅]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 最大の長さが文字 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 最小が数 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 必須が文字 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 選択肢の値が数 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 幅が 0 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 幅が小数 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[列名・参照]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 列名が __proto__ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 参照が null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.3 | └ 参照の選択肢が壊れた形 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ undefined（壊れた形） | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 入力の部品を写す（text・lookup） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 列名を普通の文字として写す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 参照を写す（null・REFERENCE の種類・止められた状態） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `parseColumnDefinition#rejects the lookup form part without a reference and unknown value types or formats`（lookup で参照なし） [UI]
- C02: 同上（知らない入力の部品） [UI]
- C03: 同上（知らない値の型） [UI]
- C04: 同上（知らない一覧の書式） [UI]
- C05: 同上（text は受け付ける） [UI]
- C06: `parseColumnDefinition#rejects wrongly typed validation materials and widths`（maxLength） [UI]
- C07: 同上（min） [UI]
- C08: 同上（required） [UI]
- C09: 同上（choices） [UI]
- C10: 同上（幅 0） [UI]
- C11: 同上（幅の小数） [UI]
- C12: `parseColumnDefinition#keeps column names such as __proto__ as plain strings` [UI]
- C13: `parseReference#reads reference through parseColumnDefinition, including null and the lookup combinations`（参照が null） [UI]
- C14: 同上（REFERENCE と select） [UI]
- C15: 同上（lookup と LOOKUP） [UI]
- C16: 同上（lookup と止められた LOOKUP） [UI]
- C17: 同上（lookup と参照 null） [UI]
- C18: 同上（lookup と REFERENCE） [UI]
- C19: 同上（壊れた選択肢） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C17 は同じ分岐（lookup の入力の部品に参照が無い）。C01 は見本の既定の参照、C17 は明示の null（同じ層） → C01 か C17 のどちらかが消す候補 [要確認: 見本の列の既定の参照が null か省略か]。
- 前の表の C16・C17 と C01・C02 が重なる（前の表に記した）。
- C19 は `parseReference` の表の壊れた形（C18〜C21 の選択肢の形）と同じ分岐を列の側から見る（消す候補）。

---

### 行の頁・行の詳細の写し（`parseRowPage`・`parseRowDetail`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 行の頁 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ 行の詳細 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 文字と null の値・大きい小数・キーが null の行 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ キーの項目が無い行 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 値が数 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ キーの値が数 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 頁が 0 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 頁が上限を超える |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 知らない行数 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 安全な整数を超える件数 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 負の件数 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 小数の頁 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.11 | └ 行数より多い行 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.12 | └ 整った詳細 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.13 | └ 詳細のキーが null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.14 | └ 切り詰めた列の一覧が配列でない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.15 | └ 整った頁のどれか1つの項目を任意の JSON に変える（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.16 | └ 桁の多い整数・小数の値とキー（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.17 | └ 任意の列名と任意の文字の値（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 値を数に変えず文字と null のまま写す、件数を写す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ キーが null・無いときは null | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ undefined（壊れた形） |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-1.4 | └ 詳細のキーを写す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 例外を出さず、undefined か行の配列を持つ頁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 桁を変えずに写す（頁の値・キー・詳細の値） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.7 | └ 列名と値をそのまま写す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `parseRowPage#copies rows with text and null values without turning them into numbers` [UI]
- C02: `parseRowPage#accepts a missing key as null` [UI]
- C03: `parseRowPage#rejects %s`（a numeric value） [UI]
- C04: 同上（a numeric key） [UI]
- C05: 同上（page 0） [UI]
- C06: 同上（a page beyond the limit） [UI]
- C07: 同上（an unknown size） [UI]
- C08: 同上（an unsafe total） [UI]
- C09: 同上（a negative total） [UI]
- C10: 同上（a fractional page） [UI]
- C11: 同上（more items than the size） [UI]
- C12: `parseRowDetail#copies a detail and rejects a missing key`（整った詳細） [UI]
- C13: 同上（キーが null） [UI]
- C14: 同上（切り詰めた列の一覧が文字） [UI]
- C15: `businessDataParse properties#never throws when any field of a valid page is replaced with any JSON` [Prop]
- C16: `businessDataParse properties#keeps the digits of BIGINT and DECIMAL values exactly` [Prop]
- C17: `businessDataParse properties#keeps any string value and any column name as is` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の大きい小数を文字のまま写すことは C16 に包まれる（同じ OU）。C01 は null の値・null のキー・件数も見るため、残す価値はある（大きい小数の値だけを外せる）。
- C03〜C11 の各項目の壊れた形は C15 の性質（例外を出さない）とは OU が違う（C15 は undefined になるとは言わない）。重複なし。
- 前の表の C22（任意の JSON で例外なし）は頁・詳細にも当たる。
- 頁の上限・件数の安全な整数の扱いは `listPaging` の表の C06（安全な整数の最大で頁の数が上限）と同じ値の境を別の関数で見る（重複ではない）。

---

### 問題の応答・作成した行のキーの写し（`parseBusinessProblem`・`parseCreatedKey`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `parseBusinessProblem` | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ `parseCreatedKey` |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[`parseBusinessProblem` の入力]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 400 の応答で code・定義の変更の印・項目の誤り（壊れた項目を1つ含む・言語ごとの文言付きを含む） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 本文の無い 503 の応答 |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 通信の失敗 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 応答の誤りでない Error |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3 | **[`parseCreatedKey` の入力]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 文字の値のキー（マークアップを含む） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ キーの項目なし |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ キーが null |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.4 | └ キーが空のオブジェクト |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.5 | └ キーの値が数 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.6 | └ 本文が文字 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 状態・code・定義の変更の印・形の正しい項目の誤りだけ（文言付きを保つ） | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 状態だけ・項目の誤りは空・定義の変更なし |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ undefined |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ キーをそのまま写す |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ null |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `parseBusinessProblem#reads the code, field errors and definitionChanged also on a 400` [UI]
- C02: `parseBusinessProblem#treats a missing problem as no field errors and network failures as undefined`（503） [UI]
- C03: 同上（network） [UI]
- C04: 同上（Error） [UI]
- C05: `businessDataParse write material (B6)#reads the key of a created row and returns null for no key or a broken key`（文字の値） [UI]
- C06: 同上（キーなし） [UI]
- C07: 同上（null） [UI]
- C08: 同上（空） [UI]
- C09: 同上（数） [UI]
- C10: 同上（文字の本文） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06〜C10 は同じ OU（null）で、壊れ方の種類ごとの例（同じ層）。C06 と C07（無い・null）は同じ分岐の可能性が高い [要確認: 実装で同じ判定か] → まとめる候補。
- `parseBusinessProblem` の結果を使う `problemMessage`・`writeOutcome`・`businessDataApi` の表が同じ応答の形を見ていれば重なる（各表で記す）。

---

### 参照の項目の写し（`parseReference`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 | C29 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[種類・状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ REFERENCE・使える | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ LOOKUP・使える |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ 止められた（権限なし・候補が多い）REFERENCE・LOOKUP の4組 |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 知らない状態（別の語・小文字） |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 知らない種類（別の語・数） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 止められた項目にラベルの列の型が付く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 本文がオブジェクトでない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.8 | └ 種類を任意に選び、状態を任意の文字・JSON にする（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[本文の欠け・形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ REFERENCE でピッカーの項目が無い | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ LOOKUP で選択肢・一覧の演算子が無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ REFERENCE で選択肢が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ LOOKUP でピッカーが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 選択肢の値が文字でない・ラベルが数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ ピッカーの検索の項目の値の型が無い・知らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ ピッカーの検索の項目の演算子が RANGE |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ ピッカーの一覧の列の値の型が知らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ ピッカーがオブジェクトでない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.10 | └ ピッカーの一覧の列に演算子が付く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3 | **[ラベルの列の型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 無い |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ null |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ DATETIME_TZ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ STRING |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 知らない値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 写す（REFERENCE はピッカー null、LOOKUP は選択肢が空） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 止められた項目は選択肢が空・ピッカー null・ラベルの列の型 null |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 知らない状態は NO_PERMISSION |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 知らない種類は REFERENCE・NO_PERMISSION の入力できない形 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ ラベルの列の型は知っている値だけ写し、ほかは null（本文は拒まない） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ undefined（壊れた形） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.7 | └ 一覧の列の演算子を捨てる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 例外を出さず、undefined か3つの知っている状態のどれか |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `parseReference#copies a REFERENCE field whose picker is missing from the body` [UI]
- C02: `parseReference#copies a LOOKUP field whose options and list operators are missing from the body` [UI]
- C03: `parseReference#reads a blocked %s field (%s) without options or picker`（REFERENCE・NO_PERMISSION） [UI]
- C04: 同上（REFERENCE・TOO_MANY） [UI]
- C05: 同上（LOOKUP・NO_PERMISSION） [UI]
- C06: 同上（LOOKUP・TOO_MANY） [UI]
- C07: `parseReference#turns an unknown status into NO_PERMISSION`（REFERENCE） [UI]
- C08: 同上（LOOKUP の小文字） [UI]
- C09: `parseReference#turns an unknown kind (%s) into an input that cannot be changed`（FIXED） [UI]
- C10: 同上（OTHER） [UI]
- C11: 同上（1） [UI]
- C12: `parseReference#reads labelValueType that is %s without rejecting the body`（missing。REFERENCE・LOOKUP の両方） [UI]
- C13: 同上（null） [UI]
- C14: 同上（DATETIME_TZ） [UI]
- C15: 同上（STRING） [UI]
- C16: 同上（an unknown value） [UI]
- C17: `parseReference#does not keep labelValueType for a blocked field even if the body has one` [UI]
- C18: `parseReference#treats %s as a broken shape`（REFERENCE AVAILABLE without options） [UI]
- C19: 同上（LOOKUP AVAILABLE without picker） [UI]
- C20: 同上（an option value that is not a string） [UI]
- C21: 同上（an option label that is a number） [UI]
- C22: `parseReference#ignores an operator on a list column` [UI]
- C23: `parseReference#treats %s as a broken shape`（a search field without valueType） [UI]
- C24: 同上（a search field with an unknown valueType） [UI]
- C25: 同上（a search field with the RANGE operator） [UI]
- C26: 同上（a list column with an unknown valueType） [UI]
- C27: 同上（a picker that is not an object） [UI]
- C28: 同上（a non object） [UI]
- C29: `businessDataParse properties#never throws on any reference status and keeps the status one of the three known values` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07・C08 は C29 の性質（状態は3つのどれか）に包まれる（C29 は NO_PERMISSION になるとは言わないため、例として1件は残す。C08 は消す候補）。
- C09〜C11 は同じ分岐（知らない種類）の値違い（同じ層）。C11（数）は型の違いの例として残し、C10 は消す候補。
- C03〜C06 は種類と状態の4組で同じ OU。種類と状態の組で分岐が無ければまとめる候補 [要確認: 実装の分岐]。
- C23・C24 は同じ分岐（値の型の検査）の欠けと知らない値。

---

### 参照の候補の頁・ラベルの写し（`parseReferenceRowPage`・`parseReferenceLabel`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 候補の頁 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ ラベル（1行の答え） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[候補の頁の本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ラベルとセルに null を含む行 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 20 行で次あり |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 頁が null・0・小数・上限超え |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 次ありの項目が無い |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 20 行未満で次あり |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 21 行以上 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ セルが数・セルが無い・値が文字でない |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[ラベルの本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 頁 null・次なし・セルが空の成功の本文 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ ラベルが null |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 頁・次あり・セルが壊れた形 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 行が無い・2行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-3.5 | └ 値が文字でない・ラベルが数 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-3.6 | └ 行の項目が無い・本文が null |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 行・頁・次ありを写す | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 値とラベル（null を含む）を写す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 頁・次あり・セルを見ずにラベルを読む |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ undefined（壊れた形） |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `parseReferenceRowPage#copies rows with null labels and null cells` [UI]
- C02: `parseReferenceRowPage#accepts twenty rows with hasNext` [UI]
- C03: `parseReferenceRowPage#treats %s as a broken shape`（page null） [UI]
- C04: 同上（page 0） [UI]
- C05: 同上（page 1.5） [UI]
- C06: 同上（page above the maximum） [UI]
- C07: 同上（hasNext missing） [UI]
- C08: 同上（hasNext with fewer than twenty rows） [UI]
- C09: 同上（more than twenty rows） [UI]
- C10: 同上（a cell that is a number） [UI]
- C11: 同上（cells missing） [UI]
- C12: 同上（a value that is not a string） [UI]
- C13: `parseReferenceLabel (R-01)#reads the label from the U1 success body with page null, no next and empty cells` [UI]
- C14: `parseReferenceLabel (R-01)#reads a null label and does not look at page, hasNext or cells`（null のラベル） [UI]
- C15: 同上（壊れた頁・セル） [UI]
- C16: `parseReferenceLabel (R-01)#fails on %s`（no rows） [UI]
- C17: 同上（two rows） [UI]
- C18: 同上（a value that is not a string） [UI]
- C19: 同上（a label that is a number） [UI]
- C20: 同上（rows missing） [UI]
- C21: 同上（a non object） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03〜C06 は頁の値の検査の同じ分岐の値違い（同じ層）。頁の上限の境は行の頁の表の C05・C06・C10 と同じ考え方を別の関数で見る（重複ではない）。C03 と C04 は消す候補にしにくい（null と 0 は別の分岐の可能性） [要確認]。
- `useReferenceLabels`・`LookupPickerDialog` の表がこの写しの壊れた形の扱いを画面から見ていれば重なる（各表で記す）。

---

## 記憶・書き込みの結果

### 業務データの記憶（`businessDataStore`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[しまうもの]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 行のキー（引き換えの札） | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ テーブルごとの一覧の状態 |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.3 | └ テーブルの定義 |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[操作・状況]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ しまって2回読む・同じキーをもう一度しまう・知らない札（数・文字）で読む | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 札を 101 個しまう |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 100 テーブル分しまい、最初のテーブルを読んでから 101 テーブル目をしまう |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ ログインの範囲の変化の知らせ |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 作業ロールが変わる（数から別の数） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 作業ロールが変わる（数から null） |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.7 | └ 作業ロールが変わる（null から数） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.8 | └ 求めた後に記憶を消し、前の世代の答えをしまう |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.9 | └ 別の作業ロール向けの定義をしまう |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.10 | └ しまった後のブラウザの記憶域 |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[札]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 32 桁の16進の乱数で、キーの値を含まず、しまうたびに違う | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 読んでも消えない・知らない札は undefined | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 101 個目で最も古い札を捨てる |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[テーブルごとの記憶]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 使った順の最も古いテーブルを 101 テーブル目で捨てる（読むと新しくなる） |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ すべて消える（札・定義・一覧の状態） |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.3 | └ 前の世代の答えはしまわない（false）、今の世代はしまえる（true） |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 別の作業ロールの定義は使わない（null） |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[ブラウザの記憶域]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ localStorage・sessionStorage に何も書かない |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `businessDataStore#returns a random 32 hex token unrelated to the key and keeps the key after reading` [UI]
- C02: `businessDataStore#drops the oldest token when the 101st one is put` [UI]
- C03: `businessDataStore#keeps definitions and list states per table and drops the least recently used 101st table`（一連の流れのため1列） [UI]
- C04: `businessDataStore#clears everything on a login scope notification` [UI]
- C05: `businessDataStore#clears everything when the work role changes from %s`（a number to another number） [UI]
- C06: 同上（a number to null） [UI]
- C07: 同上（null to a number） [UI]
- C08: `businessDataStore#does not write back an answer requested before the store was cleared` [UI]
- C09: `businessDataStore#does not use a definition made for another work role` [UI]
- C10: `businessDataStore#never touches the browser storage` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05〜C07 は作業ロールの変化の3つの組で同じ OU。null を含む組は別の分岐の可能性がある [要確認: 実装で null と数を同じく比べるか]。同じ比べ方なら C05 の1件にまとめる候補。
- フック（`useTableDefinition`・`useRowSearch`・`useRowDetail`）の表で作業ロールの変化・ログインの範囲の変化による消去を見ていれば重なる（各表で記す）。

---

### 書き込みの失敗の分け方（`classifyWriteFailure`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態コードと code の組]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 決めた組（保存していないと言える組） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.1.1 | 　└ 503 と対象DB につながらない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.2 | 　└ 409 と各 code（行の操作が許されない・行が1件に決まらない・対象DB の食い違い・定義の変更・書き込みの設定なし・値の重複・参照先なし・保存の拒否） |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.1.3 | 　└ 400 と入力の誤り |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.4 | 　└ 413 と大きすぎる |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.5 | 　└ 403 と権限なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1.6 | 　└ 404 と行・テーブル・DSL が無い |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 503 で確定の段の時間切れ・code なし・知らない code |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 500・本文の無い 502・504 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.5 | └ 更新に失敗した後の 401 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.6 | └ 知っている code で別の状態コード |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.7 | └ 400 で一覧に無い code |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.8 | └ API の誤りでない値 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 100〜599 の任意の状態・任意の code（決めた code を含む）・任意の本文（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 項目の誤りを持つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[分け方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 保存していない（not-saved）で code を写す | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 分からない（unknown） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| OU | OU-1.3 | └ 保存していないときに項目の誤りを保つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ 保存していないと言うのは状態と code が決めた組のときだけで、ほかは unknown |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `classifyWriteFailure#treats %s with status %d as not saved`（BUSINESS_TARGET_DB_UNAVAILABLE・503） [UI]
- C02: 同上（BUSINESS_ROW_OPERATION_NOT_ALLOWED・409） [UI]
- C03: 同上（BUSINESS_ROW_NOT_UNIQUE・409） [UI]
- C04: 同上（BUSINESS_TARGET_DB_MISMATCH・409） [UI]
- C05: 同上（BUSINESS_DEFINITION_CHANGED・409） [UI]
- C06: 同上（BUSINESS_WRITE_NOT_CONFIGURED・409） [UI]
- C07: 同上（BUSINESS_DUPLICATE_VALUE・409） [UI]
- C08: 同上（BUSINESS_REFERENCE_NOT_FOUND・409） [UI]
- C09: 同上（BUSINESS_SAVE_REJECTED・409） [UI]
- C10: 同上（VALIDATION_FAILED・400） [UI]
- C11: 同上（PAYLOAD_TOO_LARGE・413） [UI]
- C12: 同上（ACCESS_DENIED・403） [UI]
- C13: 同上（BUSINESS_ROW_NOT_FOUND・404） [UI]
- C14: 同上（BUSINESS_TABLE_NOT_FOUND・404） [UI]
- C15: 同上（BUSINESS_DSL_NOT_APPLIED・404） [UI]
- C16: `classifyWriteFailure#treats %s as unknown`（a network failure） [UI]
- C17: 同上（503 timeout of the commit step） [UI]
- C18: 同上（503 without a code） [UI]
- C19: 同上（503 with an unknown code） [UI]
- C20: 同上（500） [UI]
- C21: 同上（502 without a body） [UI]
- C22: 同上（504 without a body） [UI]
- C23: 同上（401 after the refresh failed） [UI]
- C24: 同上（a known code with an unexpected status） [UI]
- C25: 同上（400 with an unlisted code） [UI]
- C26: 同上（a value that is not an API error） [UI]
- C27: `classifyWriteFailure#keeps the field errors of a not-saved response` [UI]
- C28: `writeOutcome properties#never says "not saved" unless the status and the code are a known pair` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C15 は表（NOT_SAVED_CODES）の全件をなめる it.each で、どれも同じ分岐（表にある組）。C24・C25・C17〜C19 と合わせて C28 の性質に包まれる。性質ベースのテストは消す候補にしないため、表の全件の it.each を代表の数件にまとめる候補（ただし表の全件を固定する役もある）。
- C17〜C19 は同じ分岐（503 で表に無い code）。C20〜C22 も同じ分岐（表に無い状態）。各組で1件に絞れる（C18・C19・C21・C22 が消す候補）。
- 入力の画面・削除の確かめのテスト（`useRowWrite`・`BusinessDataFormPage`・`DeleteConfirmModal`）が「保存していない／分からない」の表示を状態ごとに見ていれば、この表の分け方と重なる（各表で記す）。

---

### 書き込みの成功の分け方（`classifyWriteSuccess`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作と状態コード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成・201 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.2 | └ 更新・200 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 削除・200 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 作成・200（期待しない 2xx） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 作成・204 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 任意の操作・200〜299・任意の種類・任意の本文（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[内容の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ JSON（charset 付きを含む） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ HTML |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 無い |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ problem+json |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3 | **[本文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 文字の値のキー（記号を含む） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ キーなし |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 本文なし |  |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.4 | └ 配列 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ キーの値が数・空のキー |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 空のオブジェクト |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[分け方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 保存した（saved）でキーを写す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 保存した（saved）でキーは null |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 分からない（unknown） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.4 | └ 例外を出さず、saved か unknown |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `classifyWriteSuccess#reads the key of a created row` [UI]
- C02: `classifyWriteSuccess#returns no key when the created row has none, the body is empty or the shape differs`（キーなし） [UI]
- C03: 同上（本文なし） [UI]
- C04: 同上（配列） [UI]
- C05: 同上（キーの値が数） [UI]
- C06: 同上（空のキー） [UI]
- C07: `classifyWriteSuccess#treats %s with status %d and a JSON body as saved`（update・200） [UI]
- C08: 同上（delete・200） [UI]
- C09: `classifyWriteSuccess#treats %s as unknown`（an HTML body） [UI]
- C10: 同上（no content type） [UI]
- C11: 同上（a problem+json body） [UI]
- C12: 同上（an unexpected 2xx status） [UI]
- C13: 同上（204 without a body） [UI]
- C14: `writeOutcome properties#never throws for any success response` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02〜C06 のキーの壊れ方は `parseCreatedKey` の表（C06〜C10）と同じ分岐を、成功の分け方の側から見る（同じ層）。成功の分け方が `parseCreatedKey` を使うことの確かめとして1件で足り、C04〜C06 は消す候補 [要確認: `classifyWriteSuccess` が `parseCreatedKey` を呼ぶか]。
- C07・C08 は同じ分岐（操作ごとの成功の状態）の操作違い（同じ層。まとめる候補）。

---

## API の呼び出し（businessDataApi）

### 業務データの読み取りと参照の API（`getDefinition`・`searchRows`・`getRow`・`postWithinLimit`・`searchReferenceRows`・`getReferenceLabel`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 定義を読む | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 行を検索する |  | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 1行を読む |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 本文の大きさの上限付きで送る |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 参照の候補を検索する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 参照のラベルを読む |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[渡すもの]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ テーブルの名前だけ | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 定義の ID・% と _ を含む条件・並べ替え・頁・行数 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 並べ替えなし（既定の順） |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 記号を含むキー |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 上限ちょうどと1バイト多い本文（ASCII・サロゲートペア・対のないサロゲート・制御文字） |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 用途（作成）・定義の ID と用途（更新） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ 空の値を含む条件と頁 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 記号を含む値と中断の合図 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.9 | └ 値だけ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-3 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 正しい本文の 200 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 403・503 の問題の応答 |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 別のテーブルの定義・知らない行数の頁・JSON でない本文 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 通信が切れる |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 頁が null の本文（ラベルの形） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.6 | └ 行が0行・2行のラベルの本文 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[送った要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 決めた道に POST・JSON で、名前は本文だけに入れる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 検索の本文に定義の ID・条件・並べ替え・頁・行数 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 既定の順では並べ替えを送らない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ キーを本文に入れる |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 用途は渡したときだけ本文に入れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ 空の値の条件を送らず、道にクエリを付けない、中断の合図を渡さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.7 | └ 道に値を入れず、中断の合図を fetch に渡す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 写した値を返す | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 上限ちょうどは送る、1バイト多いと送らずに 413・PAYLOAD_TOO_LARGE |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ API の誤りのまま投げ、再試行しない |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.4 | └ 通信の失敗として投げる |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `businessDataApi#sends the table names only in the body of the definition request` [UI]
- C02: `businessDataApi#sends the definition id, conditions, sort, page and size in the search body` [UI]
- C03: `businessDataApi#omits the sort when the default order is used and sends the key for a row`（並べ替えなし） [UI]
- C04: 同上（1行を読む） [UI]
- C05: `businessDataApi#sends a body of exactly the limit and refuses one byte more (%s)`（ASCII） [UI]
- C06: 同上（a surrogate pair） [UI]
- C07: 同上（an unpaired surrogate） [UI]
- C08: 同上（a control character） [UI]
- C09: `businessDataApi#passes server errors as API errors and does not retry`（403） [UI]
- C10: 同上（503 と呼び出しの数） [UI]
- C11: `businessDataApi#treats broken bodies, other tables and non JSON as network failures`（別のテーブル） [UI]
- C12: 同上（知らない行数） [UI]
- C13: 同上（JSON でない） [UI]
- C14: 同上（通信が切れる） [UI]
- C15: `businessDataApi reference calls#adds the purpose to the definition body only when given`（作成） [UI]
- C16: 同上（更新） [UI]
- C17: `businessDataApi reference calls#sends the search conditions and page only in the body and skips empty values` [UI]
- C18: `businessDataApi reference calls#treats a search body with page null as a network failure` [UI]
- C19: `businessDataApi reference calls#sends the value only in the body of the label request and passes the signal to fetch` [UI]
- C20: `businessDataApi reference calls#turns a label body with no rows or two rows into a network failure`（0行） [UI]
- C21: 同上（2行） [UI]
- C22: `businessDataApi reference calls#throws the api error of a 403 label request` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C11・C12・C18・C20・C21 は写しの関数の壊れた形（`parseTableDefinition` の表の C03、行の頁の表の C07、候補の頁・ラベルの表の C03・C16・C17）を API の側から見る（同じ層）。API が「写しが undefined なら通信の失敗」の1つの分岐を通るなら、各1件（例えば C11）で足り、C12・C18・C20・C21 は消す候補 [要確認: 各呼び出しが共通の写しの扱いを使うか]。C20 と C21 は特に同じ OU の値違い。
- C05〜C08 は同じ分岐（バイト数の上限）の文字の種類違い。UTF-8 のバイト数の数え方は `shared/validation` の側のテストに任せられる [要確認: frontend/src/shared の PCL]。サロゲートペア・対のないサロゲートは数え方の境として残す価値があり、ASCII と制御文字はまとめる候補。
- C09 と C22 は同じ OU（403 は API の誤りのまま）を別の呼び出しで見る（同じ層）。

---

### 業務データの書き込みの API（`createRow`・`updateRow`・`deleteRow`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び出し]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 更新 |  | ◯ |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 削除 |  |  | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[応答・本文の大きさ]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 201・キー付き | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 200 |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 409 保存の拒否 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 503 確定の段の時間切れ |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 502 で HTML |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 通信が切れる |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 201 で HTML（ログインの画面など） |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 書き込みの上限ちょうどの本文 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 上限を超える本文（サロゲートペア1つ分） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[送った要求]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 行の道に POST で、本文に名前・定義の ID・値（null を含む） | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 行の道に PATCH で、本文にキーと値 |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 削除の道に POST |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 送らない（呼び出しの数が増えない） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[結果（投げない）]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ saved（作成はキー付き、更新・削除はキー null） | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-2.2 | └ not-saved（問題の状態と code） |  |  |  | ◯ |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ unknown |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `businessDataApi writes#creates a row with the definition id and the changed values in the body` [UI]
- C02: `businessDataApi writes#updates with PATCH and deletes with POST to the delete path`（更新） [UI]
- C03: 同上（削除） [UI]
- C04: `businessDataApi writes#splits failures into not saved and unknown without throwing`（409） [UI]
- C05: 同上（503 時間切れ） [UI]
- C06: 同上（502 HTML） [UI]
- C07: 同上（通信が切れる） [UI]
- C08: 同上（201 HTML） [UI]
- C09: `businessDataApi writes#does not send a write body over its limit and reports it as not saved`（ちょうど） [UI]
- C10: 同上（超える） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04〜C08 は `classifyWriteFailure`・`classifyWriteSuccess` の表の分け方（C07・C17・C21・C16 と成功の表の C09）を API の側から見る（同じ層）。API が分け方の関数に任せるだけなら、not-saved と unknown の各1件（C04・C05）と、成功の状態で HTML の C08（成功の側の分け方を通る）を残し、C06・C07 は消す候補。
- C10 は前の表の C05〜C08（読み取りの上限）と同じ観点で、書き込みの側は投げずに not-saved を返す違いがある（重複ではない）。
- `useRowWrite` の表で書き込みの結果の分け方を見ていれば重なる（その表で記す）。

---

## 問題の文・定義の読み直し（problemMessage）

### 読み取りの失敗の種類と文言のキー（`readProblemKind`・`readProblemMessageKey`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状態コード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 403 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.2 | └ 404 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 503 |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 409 |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 413 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 400 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-1.7 | └ 418（4xx のほか） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ 502（5xx のほか） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.9 | └ 問題なし（通信の失敗） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[code]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 状態に合う決めた code | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 知らない code |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ code なし |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.4 | └ オブジェクトの持つ名前と同じ code（toString） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 権限なし | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ テーブルなし・行なし・DSL 未適用 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ つながらない（時間切れも同じ） |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 食い違い |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 1件に決まらない（操作が許されないも同じ） |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 大きすぎる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 要求の誤り |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.8 | └ 知らない 4xx・知らない 5xx |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |
| OU | OU-1.9 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[文言のキー]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 種類に応じたキー（通信の失敗は読み込みの失敗のキー） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `readProblemKind#maps %i %s to %s`（403 ACCESS_DENIED） [UI]
- C02: 同上（404 BUSINESS_TABLE_NOT_FOUND） [UI]
- C03: 同上（404 BUSINESS_ROW_NOT_FOUND） [UI]
- C04: 同上（404 BUSINESS_DSL_NOT_APPLIED） [UI]
- C05: 同上（503 BUSINESS_TARGET_DB_UNAVAILABLE） [UI]
- C06: 同上（503 BUSINESS_TARGET_DB_TIMEOUT） [UI]
- C07: 同上（409 BUSINESS_TARGET_DB_MISMATCH） [UI]
- C08: 同上（409 BUSINESS_ROW_OPERATION_NOT_ALLOWED） [UI]
- C09: 同上（409 BUSINESS_ROW_NOT_UNIQUE） [UI]
- C10: 同上（413 PAYLOAD_TOO_LARGE） [UI]
- C11: 同上（400 VALIDATION_FAILED） [UI]
- C12: `readProblemKind#maps unknown codes by the status class and network failures to the load error`（418） [UI]
- C13: 同上（502・code なし） [UI]
- C14: 同上（403・code なし） [UI]
- C15: 同上（413・code なし） [UI]
- C16: 同上（undefined と文言のキー） [UI]
- C17: 同上（400 toString） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C14 は C01 と、C15 は C10 と同じ種類を code なしで見る（状態だけで決まる分岐の確かめ。重複は弱い）。
- `tablesMessages` の表の C03（12 種の文言のキーが ja にある）は、この表の文言のキーを文言の側から見る（重なりは弱い）。
- 一覧・詳細の画面とフック（`useTableDefinition`・`useRowSearch`・`useRowDetail`）が状態ごとの種類を画面から見ていれば重なる（各表で記す）。

---

### 書き込みの失敗の種類と文言のキー（`writeProblemKind`・`writeProblemMessageKey`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[問題]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 保存していないと言える 15 の組（状態と code） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 403 権限なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 種類を直に渡す（保存の拒否・つながらない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 保存と削除の両方 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 削除 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-2.3 | └ 保存 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 種類が決まり、保存・削除の文言のキーが ja・en の両方にある | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 種類は権限なしで、読みの文ではなく書きの権限なしの文（保存・削除で別） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 削除の拒否は参照されている行の文、保存の拒否は保存の拒否の文 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.4 | └ 削除でつながらないときは「削除していない・もう一度」の文 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `problemMessage writes (B6)#has a kind and messages for %s`（BUSINESS_TARGET_DB_UNAVAILABLE） [UI]
- C02: 同上（BUSINESS_ROW_OPERATION_NOT_ALLOWED） [UI]
- C03: 同上（BUSINESS_ROW_NOT_UNIQUE） [UI]
- C04: 同上（BUSINESS_TARGET_DB_MISMATCH） [UI]
- C05: 同上（BUSINESS_DEFINITION_CHANGED） [UI]
- C06: 同上（BUSINESS_WRITE_NOT_CONFIGURED） [UI]
- C07: 同上（BUSINESS_DUPLICATE_VALUE） [UI]
- C08: 同上（BUSINESS_REFERENCE_NOT_FOUND） [UI]
- C09: 同上（BUSINESS_SAVE_REJECTED） [UI]
- C10: 同上（VALIDATION_FAILED） [UI]
- C11: 同上（PAYLOAD_TOO_LARGE） [UI]
- C12: 同上（ACCESS_DENIED） [UI]
- C13: 同上（BUSINESS_ROW_NOT_FOUND） [UI]
- C14: 同上（BUSINESS_TABLE_NOT_FOUND） [UI]
- C15: 同上（BUSINESS_DSL_NOT_APPLIED） [UI]
- C16: `problemMessage writes (B6)#uses the write forbidden text, not the read text, for a 403 on save and delete` [UI]
- C17: `problemMessage writes (B6)#separates a referenced row on delete from a rejected save`（削除の拒否） [UI]
- C18: 同上（保存の拒否） [UI]
- C19: 同上（削除でつながらない） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12 は C16 と同じ入力（403 権限なし）で、C16 が文言のキーの中身まで見る（同じ層） → C12 は消す候補（ただし表の全件の it.each の一部のため、全件の固定の役を残すなら残す）。
- C01〜C15 は ja・en の両方にキーがあることを見るが、en にあることは `tablesMessages` の表の C01（キーの組の一致）から導ける（en の確かめは消す候補）。
- 削除の確かめ・入力の画面のテスト（`DeleteConfirmModal`・`BusinessDataFormPage`）が文言を画面で見ていれば、C16〜C19 と重なる（各表で記す）。

---

### 定義の読み直しの判定（`needsDefinitionReload`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[問題]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 400 で定義の変更の印あり | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 409 定義の変更 |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 400 で今の定義が知らない項目の誤り |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 400 で知っている項目の誤りだけ |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 400 で項目の名前が空の誤り |  |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 問題なし（undefined） |  |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 409 保存の拒否で項目の名前が空の誤り |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 読み直す（true） | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 読み直さない（false） |  |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `needsDefinitionReload#is true when definitionChanged is set, also on a 400`（400 と印） [UI]
- C02: 同上（409） [UI]
- C03: `needsDefinitionReload#is true when a field error points to a field the current definition does not know` [UI]
- C04: `needsDefinitionReload#is false for field errors of known fields only and for errors with an empty field`（知っている項目） [UI]
- C05: 同上（空の項目） [UI]
- C06: 同上（undefined） [UI]
- C07: `problemMessage writes (B6)#does not reload the definition for write errors whose field is empty` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 と C07 は同じ分岐（項目の名前が空なら知らない項目に数えない）を状態と code を変えて見る（同じ層） → C07 は消す候補（書き込みの側の文脈を示すだけ）。
- 入力の画面・フックのテストで「定義が変わったら読み直す」を見ていれば、C01〜C03 と重なる（各表で記す）。

---

### 項目の誤りの文言のキー（`fieldErrorMessageKey`・`referenceErrorKey`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `fieldErrorMessageKey` | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `referenceErrorKey` |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[理由]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 知っている理由（範囲の逆転・パターンの時間切れ） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 知らない理由 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 必須 |  |  |  | ◯ |  |  |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2.4 | └ 編集できず NULL を許さない |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-2.5 | └ 参照先なし・長すぎる |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3 | **[列と参照（`referenceErrorKey`）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 入力できる列で、参照を読む権限が無い（入力不可の参照） |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 候補が多くて入力不可の参照 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ 作成で入力できない列 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.4 | └ 更新で先頭だけを受けた列 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.5 | └ 使える参照 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.6 | └ 参照なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[作成・更新]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 作成 |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-4.2 | └ 更新 |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[キー]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 理由のキー（`tables.error.<理由>`） | ◯ | ◯ |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 値の誤りのキー |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 必須の参照を入れられない（権限なし）のキー |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 必須の参照を入れられない（候補が多い）のキー |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `fieldErrorMessageKey#uses the reason key for known reasons and the invalid value key otherwise`（RANGE_REVERSED） [UI]
- C02: 同上（PATTERN_TIMEOUT） [UI]
- C03: 同上（知らない理由） [UI]
- C04: `referenceErrorKey#uses the blocked text for %s on a readonly reference (%s)`（REQUIRED・create） [UI]
- C05: 同上（NOT_EDITABLE_NOT_NULL・update） [UI]
- C06: 同上（REFERENCE_NOT_FOUND・create） [UI]
- C07: 同上（TOO_LONG・create） [UI]
- C08: `referenceErrorKey#uses the too-many text for a reference with too many options` [UI]
- C09: `referenceErrorKey#keeps the existing text for columns that cannot be entered and for available references`（作成で入力できない） [UI]
- C10: 同上（先頭だけを受けた列） [UI]
- C11: 同上（使える参照） [UI]
- C12: 同上（参照なし） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C02 は同じ分岐（知っている理由）の値違い（同じ層。消す候補は C02）。C06 と C07 も同じ分岐（入力不可でも必須以外の理由はそのまま）の値違い（消す候補は C07）。
- C11・C12 は同じ OU（理由のキー）で、参照の状態の違い。
- `tablesMessages` の表の C05（日時の誤りの理由のキーの組み立て）と C01〜C03 が同じ関数を見る（同じ層、値が違う）。

---

## フック

### 送った画面にまだ居るかの確かめ（`useScreenPresence`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送った後の変化]** |  |  |  |  |
| IN | IN-1.1 | └ 画面も場所も変わらない | ◯ |  |  |  |
| IN | IN-1.2 | └ 同じ画面で場所（クエリ）が変わる |  | ◯ |  |  |
| IN | IN-1.3 | └ 別の画面へ移る |  |  | ◯ |  |
| IN | IN-1.4 | └ 画面が外される（unmount） |  |  |  | ◯ |
| OU | OU-1 | **[確かめの結果]** |  |  |  |  |
| OU | OU-1.1 | └ true のまま（何度呼んでも） | ◯ |  |  |  |
| OU | OU-1.2 | └ false |  | ◯ | ◯ | ◯ |
| OU | OU-1.3 | └ 変わった後に始め直した確かめは true |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `useScreenPresence#stays true while the screen and the location do not change` [UI]
- C02: `useScreenPresence#becomes false after the location changes even on the same screen` [UI]
- C03: `useScreenPresence#becomes false after leaving to another screen` [UI]
- C04: `useScreenPresence#becomes false after the screen is unmounted` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（4つの入力は別々の分岐）。入力の画面のテスト（`BusinessDataFormPage`）が「保存の後に別の画面へ移っていたら結果を出さない」を見ていれば、C03 と重なる（その表で記す）。

---

### 行の詳細の状態（`useRowDetail`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[札（引き換えの値）]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 記憶に無い32桁の札 | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 札なし（undefined） |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 記憶にある札（記号を含むキー） |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-1.4 | └ 別の作業ロールでしまった札 |  |  |  |  |  | ◯ |
| IN | IN-2 | **[読みの応答]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 行の詳細 |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 定義の変更の印付きの詳細 |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 404 行なし、もう一度で行の詳細 |  |  |  |  | ◯ |  |
| OU | OU-1 | **[状態]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ missing で、読みの要求を出さない | ◯ | ◯ |  |  |  | ◯ |
| OU | OU-1.2 | └ ready で、記憶のキーで読み、行の値を持つ |  |  | ◯ |  |  |  |
| OU | OU-1.3 | └ ready で、定義の読み直しを1回求める |  |  |  | ◯ |  |  |
| OU | OU-1.4 | └ 失敗の種類は行なし、もう一度で ready（読みは2回） |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `useRowDetail#reports missing without a request when the token is not in the store`（知らない札） [UI]
- C02: 同上（札なし） [UI]
- C03: `useRowDetail#reads the row with the key kept in the store` [UI]
- C04: `useRowDetail#asks for a definition reload when the answer says the definition changed` [UI]
- C05: `useRowDetail#shows a missing row and retries once more on request`（一連の流れのため1列） [UI]
- C06: `useRowDetail#treats the key as missing after the store was cleared for another work role` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は `businessDataStore` の表の C05〜C07（作業ロールが変わると札が消える）をフックの側から見る（同じ層）。フックの固有の価値は「missing で要求を出さない」で、C01 と同じ OU（消す候補は C06。ただし作業ロールの経路の確かめとして弱い価値あり）。
- 詳細の画面（`BusinessDataDetailPage`）のテストが札なし・行なし・もう一度・定義の変更を画面から見ていれば、C01〜C05 と重なる（その表で記す）。

---

### 行の書き込みの送信（`useRowWrite`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |
| IN | IN-1.1 | └ 作成の送信中に更新を押す | ◯ |  |  |
| IN | IN-1.2 | └ 削除を送って答えを待つ（5 秒の1ミリ秒前・5 秒・答えの後） |  | ◯ |  |
| IN | IN-1.3 | └ 更新と削除を順に送る |  |  | ◯ |
| OU | OU-1 | **[送信]** |  |  |  |
| OU | OU-1.1 | └ 一度に1つだけ送り、2つ目の押下は無視する（API の呼び出しは作成だけ） | ◯ |  |  |
| OU | OU-1.2 | └ 送信中は saving、答えの後に解く | ◯ |  |  |
| OU | OU-1.3 | └ 5 秒で遅い知らせを出し、答えの後に消す |  | ◯ |  |
| OU | OU-1.4 | └ 更新・削除の引数（テーブル・定義の ID・キー・値）をそのまま API に渡す |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `useRowWrite#sends one write at a time and ignores a second press while saving` [UI]
- C02: `useRowWrite#tells slow after five seconds and stops after the answer`（一連の流れのため1列） [UI]
- C03: `useRowWrite#passes the update and delete arguments` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 入力の画面・一覧の削除のテスト（`BusinessDataFormPage`・`BusinessDataListPage.write`）が「二度押しを無視」「5 秒で遅い知らせ」を画面で見ていれば、C01・C02 と重なる（各表で記す）。遅い知らせの時間の境は `shared/slow-notice` の側でも確かめていれば重なる [要確認: frontend/src/shared の PCL]。

---

### 業務データの画面の表示のタイムゾーン（`useTablesTimeZone`・`columnsNeedTimeZone`・`searchFieldsNeedTimeZone`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `useTablesTimeZone`（画面がタイムゾーンを要るか） | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `toCellTimeZone`・`toFieldTimeZone` |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ `columnsNeedTimeZone` |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.4 | └ `searchFieldsNeedTimeZone` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.5 | └ プリファレンスへのリンクの道 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[表示のタイムゾーンの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 読み込み中で、画面が要る・要らない | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 決まった（ready） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 読み込みの失敗 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 読み込み中を直に変える |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[列・検索の項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 文字・時差を持たない日時の列 |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 時点の列 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ ラベルの列の型が時点の参照 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ ピッカーの一覧・検索が文字だけの参照 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.5 | └ ピッカーの一覧の列が時点の参照 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.6 | └ ピッカーの検索の項目が時点の参照 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.7 | └ 時点の範囲の検索の項目・日付の項目 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 同じ状態で描き直す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[待ち・値]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 待つのは読み込み中で画面が要るときだけ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 決まったタイムゾーンをセル用・欄用に渡す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 同じ状態なら同じオブジェクトを返す |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 失敗はセル用・欄用とも error で、タイムゾーンは null |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 読み込み中はセル用では error、欄用では loading |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[要るか]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 要らない |  |  |  |  |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-2.2 | └ 要る |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-3 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ プリファレンスの機能が登録した道と同じ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `useTablesTimeZone#waits only while loading and only when the screen needs a time zone`（要る） [UI]
- C02: 同上（要らない） [UI]
- C03: 同上（ready） [UI]
- C04: `useTablesTimeZone#returns the same object while the state is the same` [UI]
- C05: `useTablesTimeZone#maps a failed load to an error for cells and fields` [UI]
- C06: 同上（toCellTimeZone） [UI]
- C07: 同上（toFieldTimeZone） [UI]
- C08: `columnsNeedTimeZone#finds instants in columns, reference labels and picker columns and conditions`（文字） [UI]
- C09: 同上（時差を持たない日時） [UI]
- C10: 同上（時点） [UI]
- C11: 同上（ラベルの型） [UI]
- C12: 同上（文字だけのピッカー） [UI]
- C13: 同上（ピッカーの一覧の時点） [UI]
- C14: 同上（ピッカーの検索の時点） [UI]
- C15: `columnsNeedTimeZone#finds instants in search fields`（時点） [UI]
- C16: 同上（日付） [UI]
- C17: `PREFERENCES_LINK_PATH#matches the path registered by the preferences feature` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C17 は `TimeZoneNotice` の表の C01・C05（リンク先がプリファレンスの道）と同じ値を定数の側から見る（同じ層。どちらか1つで足りる → `TimeZoneNotice` の C05 のリンク先の確かめは危険な文字列の観点のため残し、C01 のリンク先は消す候補）。
- 一覧・詳細・入力の画面のテストが「時点の列があるときだけタイムゾーンを待つ」「失敗で時刻を表示できない」を画面で見ていれば、C01〜C05 と重なる（各表で記す）。

---

### テーブルの定義の状態（`useTableDefinition`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[テーブル・作業ロール]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ テーブルあり・作業ロールの答えを待つ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ テーブルあり・作業ロールが1つ |  | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ テーブルなし（null） |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 作業ロールが2つで別のロールを選んでいる |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2 | **[用途]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ なし（見るため） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-2.2 | └ 作成 |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 更新 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[応答・操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 定義を返す。画面を外して開き直す | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 403 |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 定義を返し、読み直しで変わった定義を返す |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.4 | └ 答えの前に画面を外す |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.5 | └ 通信の失敗、もう一度で定義を返す |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.6 | └ 見るための定義を読んでしまう |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.7 | └ 見るための定義をしまった後に、用途付きで2回開く |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.8 | └ 定義を返し、読み直しで通信の失敗、もう一度で変わった定義を返す |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[状態]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 作業ロールが決まるまで loading で要求を出さず、決まると1回読んで ready | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 2回目はしまった定義を使い、要求を出さない |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.10 | └ 見るための定義をしまう |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.3 | └ problem（テーブルなし）で要求を出さない |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ forbidden で、メニューと作業ロールを1回だけ読み直し、要求は出し直さない |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 読み直しは前の定義の ID を付けて読み、定義を差し替える |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 外した後の答えはしまわない |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ network、もう一度で ready、選んだ作業ロールの定義をしまう |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.8 | └ 用途付きは毎回読み、しまった定義を読まず・書かない |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.9 | └ 読み直し・もう一度も同じ用途で、読み直しは最後の定義の ID、もう一度は ID なし、しまった定義は無いまま |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `useTableDefinition#waits for the work role, loads once and then uses the cached definition`（1回目） [UI]
- C02: 同上（2回目） [UI]
- C03: `useTableDefinition#reports a missing table without sending a request` [UI]
- C04: `useTableDefinition#reloads the menu and the work role once after a 403 and does not send the request again` [UI]
- C05: `useTableDefinition#reloads with the previous definition id and replaces the definition (F6)` [UI]
- C06: `useTableDefinition#does not write back an answer that arrives after the screen is left` [UI]
- C07: `useTableDefinition#loads again for another work role and offers a retry after a failure`（一連の流れのため1列） [UI]
- C08: `useTableDefinition#loads with the purpose every time and neither reads nor writes the stored definition`（見るための定義をしまう前段。C09 の前提） [UI]
- C09: 同上（用途付きで2回開く） [UI]
- C10: `useTableDefinition#reloads and retries with the same purpose and the last read definition id`（一連の流れのため1列） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は `businessDataStore` の表の C08（消した後の前の世代の答えをしまわない）を画面を外す経路から見る（同じ層、経路が違う）。
- C02（しまった定義を使う）と C08 の前段（見るための定義をしまう）は同じ OU の確かめを含む（C08 は C09 の前提として置いたもの。重なりは弱い）。
- 一覧・詳細の画面のテストが 403・テーブルなし・もう一度を画面で見ていれば、C03・C04・C07 と重なる（各表で記す）。

---

### 一覧と検索の状態（`useRowSearch`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答の並び]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 毎回正しい頁 | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.2 | └ 2つの要求の答えが逆の順に届く |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 定義の変更の印付きの頁、次に知らない項目の 400 |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 正しい頁、次に知っている項目の誤りの 400、次に項目の誤りの無い 400 |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 403 |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ 通信の失敗、もう一度で正しい頁 |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[状態の変化・操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 既定の状態で開き、頁を変える | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 頁を2回続けて変える |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 行数を変えて画面を外し、開き直す |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 時点の一致の条件を入れて検索し、頁・並べ替え・行数を変える |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.5 | └ 表示のタイムゾーンを待っている |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[検索の要求]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 既定の状態（条件なし・並べ替えなし・1 頁目・20 行）で1回、状態の変化ごとに1回 | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 一覧の状態を記憶にしまう | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 403 の後は検索を出さない |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 時点の条件は1回だけ変換し、頁・並べ替え・行数の変更では変換し直さず同じ条件を送る |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.5 | └ タイムゾーンを待つ間は検索を出さず idle |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[表示の状態]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 読み直しの間は前の表を busy で残し、遅れた古い答えを捨てる |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 定義の読み直しを求める（応答の印・知らない項目の 400 の両方） |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 知らない項目の 400 でも前の表を残す |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 400 の項目の誤りを検索の項目に結び、前の表を残す |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ 項目の誤りの無い 400 は bad-request の知らせで ready のまま |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.6 | └ 403 は forbidden の問題で表なし、メニューと作業ロールを読み直す |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.7 | └ network、もう一度で ready |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.8 | └ 開き直すとしまった一覧の状態（行数）を戻す |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `useRowSearch#sends one search with the default state and one more per state change` [UI]
- C02: `useRowSearch#keeps the previous table busy while reloading and drops a late older answer`（一連の流れのため1列） [UI]
- C03: `useRowSearch#asks for a definition reload when the answer or a 400 says the definition changed`（応答の印） [UI]
- C04: 同上（知らない項目の 400） [UI]
- C05: `useRowSearch#ties field errors of a 400 to the search fields and keeps the previous table`（項目の誤り） [UI]
- C06: 同上（項目の誤りなし） [UI]
- C07: `useRowSearch#shows a 403 as a problem, reloads the menu and work role, and sends no more searches` [UI]
- C08: `useRowSearch#restores the list state kept in the store for the table and retries after a failure`（一連の流れのため1列） [UI]
- C09: `useRowSearch#converts an instant condition once and not again on paging, sorting or resizing`（一連の流れのため1列） [UI]
- C10: `useRowSearch#does not send a search while waiting for the display time zone` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07 は `useTableDefinition` の表の C04（403 でメニューと作業ロールを1回読み直し、要求を出し直さない）と同じ IN・OU の組を検索の側から見る（同じ層・別のフック）。共通の部品（`tableHookSupport`）に任せているなら、片方は消す候補 [要確認: 両方が同じ補助を使うか]。
- C04 の「知らない項目の 400 で読み直す」は `needsDefinitionReload` の表の C03 と同じ判定をフックの側から見る（フックが判定の関数を呼ぶことの確かめとして1件で足りる）。
- C09 の「頁送りでは変換し直さない」は `searchConditions` の表（日時の条件）の C25（数えるだけの関数は変換しない）と目的が同じで、フックの側は条件を持ち回ることの確かめ（重なりは弱い）。
- C01・C08 の記憶へのしまい方は `businessDataStore` の表の C03 と経路が違う（重複ではない）。
- 一覧の画面（`BusinessDataListPage`）のテストが頁送り・項目の誤り・403・もう一度を画面で見ていれば、ほぼ全列と重なる（その表で記す）。

---

## 画面の部品

### 表示のタイムゾーンの案内（`TimeZoneNotice`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[出どころ（source）]** |  |  |  |  |  |
| IN | IN-1.1 | └ 保存したタイムゾーン（saved） | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ ブラウザのタイムゾーン（browser） |  | ◯ |  | ◯ |  |
| IN | IN-1.3 | └ 保存したタイムゾーンが使えない（saved-unresolvable） |  |  | ◯ |  |  |
| IN | IN-2 | **[言語]** |  |  |  |  |  |
| IN | IN-2.1 | └ 日本語 | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ 英語 |  |  |  | ◯ |  |
| IN | IN-3 | **[タイムゾーンの名前]** |  |  |  |  |  |
| IN | IN-3.1 | └ 通常の名前 | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ HTML・スクリプト・javascript: を含む危険な文字列 |  |  |  |  | ◯ |
| OU | OU-1 | **[文言]** |  |  |  |  |  |
| OU | OU-1.1 | └ 出どころに応じた案内の文（タイムゾーンの名前を含む） | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1.2 | └ 危険な文字列を文字のまま出す |  |  |  |  | ◯ |
| OU | OU-2 | **[リンク]** |  |  |  |  |  |
| OU | OU-2.1 | └ プリファレンスの画面への固定のリンク先 | ◯ |  |  |  | ◯ |
| OU | OU-2.2 | └ リンクの名前が表示の言語の文言 | ◯ |  |  | ◯ |  |
| OU | OU-3 | **[安全・アクセシビリティ]** |  |  |  |  |  |
| OU | OU-3.1 | └ script・img の要素が作られない |  |  |  |  | ◯ |
| OU | OU-3.2 | └ axe の違反なし | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `TimeZoneNotice#shows the saved zone with a link to the preferences` [UI]
- C02: `TimeZoneNotice#shows the browser zone text` [UI]
- C03: `TimeZoneNotice#shows the text for a saved zone that cannot be used` [UI]
- C04: `TimeZoneNotice#shows the texts in English` [UI]
- C05: `TimeZoneNotice#renders a dangerous zone name as text and keeps the fixed link target` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 は英語の文言だけを見るテスト（分岐は C02 と同じ browser）。文言の言語の切り替えはシェルの i18n の仕組みで、キーの対は `tablesMessages` の表の C01 で確かめる。英語の文の固定としてしか価値が無く、消す候補。
- アクセシビリティの確かめは C01 の1件（部品ごとに1件の決まりどおり）。
- C02・C03 の文言は、一覧・詳細・入力の画面のテストで案内の1行を見ていれば重なる（各画面の表で記す）。

---

### 行の「操作」（`RowActionsMenu`・`rowActionItems`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[許される操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧・詳細 | ◯ | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ |
| IN | IN-1.2 | └ 一覧・詳細・更新・削除 |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 一覧だけ |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 一覧・更新・削除（詳細なし） |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[状態・操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 描いただけ | ◯ |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.2 | └ ボタンを押して項目を選ぶ |  | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 処理中にボタンを押す |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 描かずに `rowActionItems` だけを呼ぶ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| OU | OU-1 | **[ボタン]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前は「操作: 行のラベル」、見える文字は「操作」、行ごとの test id の中にある | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 処理中は名前に「（処理中）」が付き、押しても開かない |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ ボタンを出さない |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[メニューの項目]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 詳細だけ |  | ◯ |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 詳細・更新・削除の順 |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 項目なし（空の一覧） |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3 | **[選んだ知らせ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 選んだ項目（detail・delete）を知らせる |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 知らせない |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RowActionsMenu#names the trigger with the visible text and the row label` [UI]
- C02: `RowActionsMenu#opens the menu with only the allowed items and tells the choice` [UI]
- C03: `RowActionsMenu#adds edit and delete only when they are allowed (B6)` [UI]
- C04: `RowActionsMenu#adds the processing suffix while busy and does not open` [UI]
- C05: `RowActionsMenu#shows nothing without allowed operations`（描画） [UI]
- C06: 同上（`rowActionItems`・一覧・詳細） [UI]
- C07: 同上（`rowActionItems`・一覧だけ） [UI]
- C08: 同上（`rowActionItems`・詳細なし） [UI]
- C09: 同上（`rowActionItems`・すべて） [UI]
- C10: `RowActionsMenu#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は C02 の項目の一覧を、C09 は C03 の項目の一覧を、描画しない関数で見る（同じ層）。描画の側が `rowActionItems` を使うだけなら、C06・C09 は消す候補。C07・C08 は描画の側に無い入力のため残す。
- アクセシビリティの確かめは C10 の1件。
- 一覧の画面のテスト（`BusinessDataListPage`・`.write`）が行の操作のメニューを開いて詳細・更新・削除を選んでいれば、C02・C03 と重なる（その表で記す）。

---

### 開けない・つながらないときの表示（`BusinessDataProblemView`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[問題の種類]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 権限なし（forbidden） | ◯ | ◯ |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 対象DB につながらない（unavailable） |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 行が無い（row-not-found） |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ テーブルが無い（table-not-found） |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ DSL が未適用（dsl-not-applied） |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[作業ロール]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 2つ以上を持つ | ◯ |  |  |  |  |  |  |
| IN | IN-2.2 | └ 1つだけ |  | ◯ |  |  |  |  | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 「作業ロールを切り替える」を押す | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 「もう一度」を押す |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[見出し・文]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 種類に応じた h1 の見出し | ◯ |  |  |  | ◯ | ◯ |  |
| OU | OU-1.2 | └ 今の作業ロールを示す | ◯ | ◯ |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 作業ロールが1つなら切り替えを出さず、メニューから選び直す案内 |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[行き先・操作]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 切り替えを押すと作業ロールの切り替えのボタンにフォーカスが移る | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ ホームへのリンク | ◯ |  |  |  | ◯ |  |  |
| OU | OU-2.3 | └ 「もう一度」で再試行の知らせを1回 |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 一覧へ戻るリンク（渡した道）・「もう一度」は出さない |  |  |  | ◯ |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataProblemView#shows the forbidden text with the work role and a way to switch it` [UI]
- C02: `BusinessDataProblemView#offers no switch with a single work role` [UI]
- C03: `BusinessDataProblemView#offers a retry for an unreachable database and a way back to the list for a missing row`（unavailable） [UI]
- C04: 同上（row-not-found） [UI]
- C05: `BusinessDataProblemView#shows the home link for a missing table and a missing DSL`（table-not-found） [UI]
- C06: 同上（dsl-not-applied。見出しだけを見る） [UI]
- C07: `BusinessDataProblemView#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07 の入力（権限なし・作業ロール1つ）は C02 と同じで、C02 に axe を足せば足りる（アクセシビリティは部品ごとに1件の決まりのため、まとめる候補）。
- C01 の見出しの文は `tablesMessages` の表の C03（権限なしの ja の文言の一致）と同じ文を固定する（層は同じ、描画の有無が違う）。文言の固定は片方で足りる（消す候補は文言の表の側）。
- 一覧・詳細・入力の画面のテストが問題の表示（見出し・もう一度・一覧へ戻る）を見ていれば重なる（各画面の表で記す）。

---

### 行えない操作の理由の表示（`RestrictionNotice`・`canWriteWhenConfigured`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[理由]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 主キーが無い（NO_PRIMARY_KEY） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 主キーが見えない（PRIMARY_KEY_HIDDEN） |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ ビュー（VIEW） |  |  | ◯ |  |  |  |  |  |  | ◯ |
| IN | IN-1.4 | └ 理由なし |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |
| IN | IN-2 | **[書き込みの設定・権限]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 書き込みの設定あり・書ける | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 書き込みの設定なし・設定があれば書ける |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.3 | └ 書き込みの設定なし・設定があっても書けない |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-3 | **[`canWriteWhenConfigured` の定義]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 更新で編集できる詳細の列があるテーブル |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.2 | └ 編集できる列が無い |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.3 | └ 編集できる列があるがビュー |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 行を1件に決められない旨の文（主キーなし・見えないで同じ文と同じ文言のキー） | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ビューは読み取りだけの文 |  |  | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-1.3 | └ 書き込みの設定が無い旨の案内 |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.4 | └ 何も出さない |  |  |  |  | ◯ |  |  |  | ◯ |  |
| OU | OU-2 | **[書けるかの判定]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ true |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ false |  |  |  |  |  |  | ◯ | ◯ |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `RestrictionNotice#shows the same text for a table without a key and with a hidden key`（NO_PRIMARY_KEY） [UI]
- C02: 同上（PRIMARY_KEY_HIDDEN と文言のキーの一致） [UI]
- C03: `RestrictionNotice#shows the read-only text for a view` [UI]
- C04: `RestrictionNotice#shows the write configuration notice when writing is not configured` [UI]
- C05: `RestrictionNotice#does not show the write configuration notice to someone who could not write anyway (N-5)` [UI]
- C06: `RestrictionNotice#decides who could write from the editable detail columns of a table that is not a view`（編集できる列あり） [UI]
- C07: 同上（列なし） [UI]
- C08: 同上（ビュー） [UI]
- C09: `RestrictionNotice#shows nothing without a reason when writing is configured` [UI]
- C10: `RestrictionNotice#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10 は C03 と同じ表示（ビューの文）を、書き込みの設定なし・書けないの組で見る。IN-2.3 は理由が VIEW のときは表示に響かない [要確認: 理由があるときに書き込みの設定の案内を併せて出すか] → アクセシビリティの1件としてまとめる候補（C03 に axe を足す）。
- C02 の同じ文言のキーの確かめは、C01 と C02 の表示が同じことを描画しない関数で言い直したもの（同じ層。C01・C02 の描画のどちらか1つと文言のキーの一致で足りる → C01 か C02 の描画が消す候補）。
- 一覧・詳細の画面のテストが理由の表示を見ていれば重なる（各画面の表で記す）。

---

### 削除の確かめ（`DeleteConfirmModal`・詳細の画面からの削除の流れ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[描き方]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 詳細の画面から削除を押す（data router・useRowDeleteFlow を通す） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-1.2 | └ 部品だけを、マークアップを含む題で描く |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 確かめを開いて Escape | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 削除を押す |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.3 | └ 分からないの後にもう一度削除を押し、「保存済みかもしれません」でさらに押す |  |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[削除の応答]** |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 200 | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 409 保存の拒否（参照されている） |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 404 行なし |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 503 対象DB につながらない |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ 本文の無い 504、次に 404 |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.6 | └ 403 |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[確かめのダイアログ]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ alertdialog で題に行（表示名とラベル）、元に戻せない旨、最初のフォーカスは取り消し、Escape で閉じる | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 題を文字のまま出し、img を作らない |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ キーと定義の ID を送り、一覧へ戻り、「削除しました」のトースト |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ ダイアログの中に応答ごとの文の alert を出し、ダイアログを残す |  |  | ◯ | ◯ | ◯ |  |  |  |
| OU | OU-2.3 | └ 「削除されたか分かりません」、送り直す前に「保存済みかもしれません」で確かめ、確かめた後にだけ2回目を送る |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 詳細を削除の権限なしの見出しに置き換える |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `DeleteConfirmModal#is an alertdialog with the row in the title and the first focus on cancel` [UI]
- C02: `DeleteConfirmModal#deletes, goes back to the list and tells it by a toast` [UI]
- C03: `DeleteConfirmModal#shows %d %s inside the dialog`（409） [UI]
- C04: 同上（404） [UI]
- C05: 同上（503） [UI]
- C06: `DeleteConfirmModal#says it is unknown and asks again before sending again (D4)`（一連の流れのため1列） [UI]
- C07: `DeleteConfirmModal#replaces the detail with the delete 403 text (D3)` [UI]
- C08: `DeleteConfirmModal#shows the title as text and has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03〜C05 の文は `writeProblemMessageKey` の表の C17〜C19（削除の文言のキー）と、C07 は同じ表の C16（削除の権限なしの文）と同じ選び方を画面から見る（同じ層。画面の側は alert の置き場の確かめとして1件で足り、C04・C05 はまとめる候補）。
- C06 の分け方（504 は分からない）は `classifyWriteFailure` の表の C22 と重なる。
- C01〜C07 は詳細の画面を通すため、詳細の画面のテスト（`BusinessDataDetailPage`）と重なる可能性がある（その表で記す）。一覧の画面からの削除（`BusinessDataListPage.write`）とも流れが似る。

---

### 業務データの一覧の表（`BusinessDataTable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[行と値]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 見本の2行（マークアップの値・大きい数・伏せ字・NULL・切り詰め） | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ スクリプト・img・引用符・javascript: の値の行（5 種） |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 100 文字の切り詰めた値の行 |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.4 | └ 全 45 件の1行の頁 |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[状態・操作]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 描くだけ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |  | ◯ |
| IN | IN-2.2 | └ 行のリンクを押す |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 切り詰めた値に重ねる（hover） |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 並べ替えなしで並べ替えのできる見出しを押す |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 昇順で同じ見出しを押す |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.6 | └ 処理中に「次へ」を押す |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ 処理中でなく「次へ」を押す |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 一覧の列の順の見出し（表示名のマークアップは文字のまま）と操作の列、書式の値、伏せ字、値なしの文 | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ id・test id に列名・キー・値・スキーマ・テーブルの名前を使わない（行の番号だけ） |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ マークアップ・スクリプトの URL を文字のまま出し、script・img を作らず、リンクは詳細の道だけ |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 切り詰めの印を付け、全文を DOM に残す |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ ツールチップに全文 |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[行のリンクと操作]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ リンクの名前は「詳細: 表示名 ラベル」で見える文字はラベル、押すと行の番号とリンクで開く知らせ |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 行の操作のボタンの名前は「操作: ラベル」 |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3 | **[並べ替え・頁]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 並べ替えなし→昇順→降順に回す |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-3.2 | └ 並べ替えできない列はボタンにしない |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 処理中は頁のボタンを無視 |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.4 | └ 次の頁の番号を知らせる |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataTable#shows the list columns in order with formatted values and the NULL text` [UI]
- C02: `BusinessDataTable#never puts column names, keys or values into ids and test ids` [UI]
- C03: `BusinessDataTable#shows markup and script URLs in values as plain text and links only to the detail path` [UI]
- C04: `BusinessDataTable#names the row link and the actions with the visible text and the row label` [UI]
- C05: `BusinessDataTable#marks truncated cells and keeps the full value in the DOM` [UI]
- C06: `BusinessDataTable#keeps the full value of a truncated cell in the tooltip` [UI]
- C07: `BusinessDataTable#cycles the sort of sortable columns and ignores clicks while busy`（並べ替えなしから） [UI]
- C08: 同上（昇順から） [UI]
- C09: `BusinessDataTable#ignores the page buttons while busy and passes the next page otherwise`（処理中） [UI]
- C10: 同上（処理中でない） [UI]
- C11: `BusinessDataTable#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 と C06 は同じ入力（切り詰めた長い値）で、全文が DOM にあるか・ツールチップにあるかの違い（まとめる候補）。
- C01 の書式（桁区切り・伏せ字・値なし）は `formatCell` の表（時点以外）の C01・C03・C05 と同じ変換を画面から見る（画面の側は結び付けの確かめとして1件で足りる）。C03 のマークアップの値は `formatCell` の表の C16 と、`rowLabel` の表の C05 と同じ観点。
- C04 のリンクと操作の名前は `rowLabel` の表の C13（性質）と `RowActionsMenu` の表の C01 と同じ名前の作り方を表の側から見る。
- [要確認: C07・C08 のテスト名は「処理中の押下を無視する」を含むが、処理中の並べ替えの押下を確かめる式は無い。OU に「処理中の並べ替えの無視」の行を立てていない]
- 一覧の画面（`BusinessDataListPage`）のテストが並べ替え・頁送りを画面から見ていれば、C07〜C10 と重なる（その表で記す）。

---

### 日時の欄（`DateTimeField`・`dateTimeHint`・`isDateTimeUsable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 部品を描く | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `dateTimeHint` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-1.3 | └ `isDateTimeUsable` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[種類と用途]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 時点・入力の欄 | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 時差を持たない日時 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |
| IN | IN-2.3 | └ 時点・範囲の始め・一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 時点（用途は問わない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 夏時間のある西の帯（夏・冬の今の時刻） | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 端数の時差の帯 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 東の帯（既定） |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.4 | └ 読み込みの失敗 |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-3.5 | └ 読み込み中 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3.6 | └ 危険な文字列の名前 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[値・誤り・重なり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 重なる時刻と2つの時差、選択なしの誤り | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ 重なる時刻、後を選んだ状態、欄の誤り |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 欄の誤り |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 重なりなし |  |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ 2つの時差あり（読み込み中・選択なし） |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ 危険な文字列の題と値 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4.7 | └ 外の説明の id と誤りの印（案内を出さない） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-5 | **[操作・言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 欄から Tab、空白、下の矢印 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.2 | └ 英語 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1 | **[欄と案内]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 時点の案内（帯と今の時差と例）を出して欄に結び、文字の欄・autocomplete off・誤りなし |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 時差を持たない日時は帯なしの案内で、帯の失敗でも使える |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 帯の失敗・読み込み中の時点は欄を無効にし、短い文を説明にし、2択を出さない |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 誤りは aria-invalid と alert で、案内を出さない |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 外の説明に結び、案内を出さない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 題・値・帯の名前の危険な文字列を文字のまま出し、img・script を作らない |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[重なりの2択]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 帯の名前付きの組の名前で2択を出す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 時差が無ければ出さず、あれば選ばれていない「先・後」を出す |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ キーボードだけで選び、選んだ方を知らせる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 選択なしの誤りを組に結ぶ（aria-invalid と説明） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 選んだ方に印 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[`dateTimeHint`・`isDateTimeUsable`]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 用途と種類で案内の文言のキーを選び、今の時刻の時差を使う |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 帯の失敗の時点はタイムゾーンが使えない旨のキー |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 使える（日時は読み込み中でも、時点は決まったときだけ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-3.4 | └ 使えない（時点で読み込み中） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[言語・アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 英語の案内・2択・組の名前 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ axe の違反なし | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `DateTimeField#has no axe violations with the overlap choice in a separate field and its error shown` [UI]
- C02: `DateTimeField#has no axe violations with a field error and with a chosen overlap option` [UI]
- C03: `DateTimeField#shows the instant hint with the zone and the current offset, linked to the input` [UI]
- C04: `DateTimeField#shows the local hint without a time zone and stays usable while the zone is unavailable` [UI]
- C05: `DateTimeField#disables an instant field with a short text while the zone is loading or failed`（失敗） [UI]
- C06: 同上（読み込み中） [UI]
- C07: `DateTimeField#marks the input invalid and shows the error instead of the hint` [UI]
- C08: `DateTimeField#shows the overlap choice only when offsets are given`（時差なし） [UI]
- C09: 同上（時差あり） [UI]
- C10: `DateTimeField#chooses an overlap option with the keyboard only` [UI]
- C11: `DateTimeField#links the overlap group to its error when nothing is chosen` [UI]
- C12: `DateTimeField#renders dangerous texts in the label, value and zone name as plain text` [UI]
- C13: `DateTimeField#uses an outside description instead of the hint when describedBy is given` [UI]
- C14: `DateTimeField#shows the texts in English` [UI]
- C15: `dateTimeHint#chooses the hint by purpose and kind and uses the offset of the given now`（時点・範囲の始め） [UI]
- C16: 同上（時点・一致・端数の帯） [UI]
- C17: 同上（日時・範囲の終わり） [UI]
- C18: 同上（時点・帯の失敗） [UI]
- C19: `dateTimeHint#tells whether a field is usable`（日時・読み込み中） [UI]
- C20: 同上（時点・読み込み中） [UI]
- C21: 同上（時点・決まった） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C11 は同じ入力（重なりと選択なしの誤り）で、C01 は組の名前と axe、C11 は組への誤りの結び付き → まとめる候補（C11 に axe を足せば C01 は要らない）。
- アクセシビリティの確かめが C01・C02 の2件ある（部品ごとに1件の決まりを超える）。状態が違う（選択なしの誤り・選んだ状態と欄の誤り）ため、まとめる候補。
- C05・C06 は `isDateTimeUsable` の C20 と、C04 は C19 と、同じ判定を描画の側から見る（同じ層。描画の側は無効にすることの確かめとして残る）。C18 の文言のキーは C05 の説明の文と同じ選び方。
- C14 は英語の文言だけを見るテスト（分岐は C03・C09・C01 と同じ）。英語の文の固定としてしか価値が無く、消す候補。
- `LookupPickerDialog` の表の C23（重なりの選択の radio にフォーカス）・C24、`SearchPanel`・入力の画面の日時の欄の確かめと重なりうる（各表で記す）。

---

### 一覧の検索の領域（`SearchPanel`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検索の項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一致・部分一致・小数の範囲・真偽の選択肢 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 時点の範囲・時点の一致・日時の範囲 |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[表示のタイムゾーン・状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 東の帯・開いている | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 閉じていて2件の条件 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 夏時間のある西の帯（冬の今の時刻） |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-2.4 | └ 帯の失敗 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[入力・操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 描くだけ | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ 開閉のボタンを押す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ % と _ を含む部分一致の値で Enter、選択肢を選んでボタン |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 範囲の下限を上限より大きくして検索 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ サーバーの項目の誤りを受け、条件をクリア |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ サーバーの範囲の逆転の誤りを受ける |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 一致に重なる時刻を入れて欄を出て、後を選んで検索 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.8 | └ 一致に重なる時刻を入れて Enter、先を選び、欄を書き換える |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.9 | └ 範囲に飛ぶ時刻、次に SQL らしい後ろの付いた値を入れて検索 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.10 | └ 送った値が今の帯で読めない（T 区切り） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.11 | └ 日時の範囲に値を入れて検索 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.12 | └ 一致に重なる時刻、範囲に読めない値を入れて検索 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[欄]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 欄の名前に演算子、範囲と選択肢は組（fieldset）、autocomplete off、小数は入力モード decimal、真偽は一覧の書式の語 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 日時は文字の欄で、範囲の案内は両端で1つ（帯と時差と両端を含む旨）、一致は端数の注意付きの案内、日時の範囲は帯なしの案内 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 帯の失敗では時点の欄を無効にし、日時の欄は使える |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[開閉]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ aria-expanded と閉じた中身、閉じている間は条件の数を出し、押すと開閉を知らせる |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[検索]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ Enter とボタンで検索を知らせ、% と _ を文字のまま渡す |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 選んだ方を入力に含めて検索を知らせる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 時点の欄を除いて検索を知らせる |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.4 | └ 検索を知らせない |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-4 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 範囲の逆転を欄に結び（aria-invalid と説明）、フォーカスを移し、id に列名を使わない |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ サーバーの誤りを欄に出す |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 条件のクリアを知らせ、欄を空にする |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 重なる時刻は欄を出るまで2択を出さず、出ると選ばれていない2択 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.5 | └ 選ばずに検索すると先の選択にフォーカスし選ぶよう促し、選ぶと消え、書き換えると2択が消える |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.6 | └ 飛ぶ時刻は帯の名前付きの誤りで欄にフォーカス、読めない値は書式の誤り |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.7 | └ 送った値を保ったまま書式の誤り（aria-invalid と alert） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ axe の違反なし |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `SearchPanel#names the fields with the operator and groups ranges and choices in fieldsets` [UI]
- C02: `SearchPanel#opens and closes with aria-expanded and shows the condition count while closed` [UI]
- C03: `SearchPanel#searches with Enter and the button, keeping % and _ as text` [UI]
- C04: `SearchPanel#ties a reversed range to its inputs, moves the focus there and does not search` [UI]
- C05: `SearchPanel#shows the field errors of the server on the field and clears the inputs` [UI]
- C06: `SearchPanel#has no accessibility violations, also with an error` [UI]
- C07: `SearchPanel with date and time conditions#uses text inputs with one hint for a range and the exact match hint with the fraction note` [UI]
- C08: `SearchPanel with date and time conditions#shows the overlap choice after leaving an exact match field and searches with the choice` [UI]
- C09: `SearchPanel with date and time conditions#does not search an unchosen overlap, focuses the first choice and clears the choice on edit`（一連の流れのため1列） [UI]
- C10: `SearchPanel with date and time conditions#rejects a skipped time and an unreadable value with the zone in the text`（一連の流れのため1列） [UI]
- C11: `SearchPanel with date and time conditions#shows an error for a sent value that the current zone cannot read, keeping the value` [UI]
- C12: `SearchPanel with date and time conditions#disables instant fields while the zone failed but still searches without them` [UI]
- C13: `SearchPanel with date and time conditions#has no accessibility violations with a date time error and an overlap choice` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: アクセシビリティの確かめが C06・C13 の2件ある（部品ごとに1件の決まりを超える）。状態が違う（サーバーの範囲の誤り・日時の誤りと2択）ため、まとめる候補。
- C04 の範囲の逆転の判定は `searchConditions` の表（日時以外）の C07、C10 の飛ぶ時刻と書式の誤りは `searchConditions` の表（日時の条件）の C07・C14 と、`resolveDateTimeInput` の表の C18・C15 と同じ判定を画面から見る（同じ層。画面の側は誤りの結び付けとフォーカスの確かめとして価値がある）。
- C08・C09 の2択は `DateTimeField` の表の C08〜C11 と同じ部品の振る舞いを検索の領域の中から見る（2択の出し方の確かめは `DateTimeField` の側で足り、ここは欄を出た時・Enter の時の出し方と検索の止め方に絞れる）。
- C03 の % と _ は `searchConditions` の表（日時以外）の C05 と同じ観点。
- 一覧の画面（`BusinessDataListPage`）が検索の領域を通して検索・誤りを見ていれば重なる（その表で記す）。

---

## 参照の項目（references）

### 入力不可の参照の項目（`ReadonlyReferenceField`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力不可の理由]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 参照先を読む権限が無い（permission） | ◯ | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-1.2 | └ 候補が多い（too-many） |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-1.3 | └ 必須なのに値を入れられない（blockedRequired） |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-2 | **[時点]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 開いた直後（誤りなし） | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 保存を押した後（誤りあり） |  |  |  |  | ◯ |  |  |  | ◯ |
| IN | IN-3 | **[値]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 保存済みの値あり | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  |  |
| IN | IN-3.2 | └ 空 |  |  |  | ◯ | ◯ |  |  | ◯ | ◯ |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ Tab で移る | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[入力欄]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 保存済みの値を出す・readonly と aria-readonly・無効にしない | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ Tab の順に残りフォーカスが当たる | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[説明・誤り]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 理由の説明文をアクセシブルな説明にする（aria-invalid なし） |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 開いた直後は alert を出さない |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 保存の後は aria-invalid と alert、説明に alert の id を含む |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `ReadonlyReferenceField#is a read-only input that stays in the tab order and shows the stored value` [UI]
- C02: `ReadonlyReferenceField#describes the reason %s with the helper text`（permission） [UI]
- C03: 同上（too-many） [UI]
- C04: `ReadonlyReferenceField#shows the blocked required text as a helper without an alert right after opening` [UI]
- C05: `ReadonlyReferenceField#binds the error after saving and marks the input invalid` [UI]
- C06: `ReadonlyReferenceField#has no accessibility violations (%s)`（permission） [UI]
- C07: 同上（too many） [UI]
- C08: 同上（right after opening） [UI]
- C09: 同上（after saving） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06〜C09 は1つの部品に4件のアクセシビリティの確かめ（部品ごとに1件の決まりを超える）。C06・C07 は同じ形（説明文あり・aria-invalid なし）で文だけが違う → まとめる候補。状態で aria の形が変わる C08（説明）と C09（alert）は残す価値がある。
- C06〜C09 の入力の組は C02〜C05 と同じで、各列に axe を足せば別の列は要らない（まとめる候補）。

---

### 参照ピッカーの検索の欄の選び方（`searchInputFor`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[演算子]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一致（EQUALS） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 部分一致（CONTAINS） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値の型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ STRING | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ INTEGER |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ BIG_INTEGER |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ DECIMAL |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ BOOLEAN |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ DATE |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.7 | └ DATETIME |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.8 | └ DATETIME_TZ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.9 | └ TIME |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.10 | └ TIME_TZ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.11 | └ BINARY |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.12 | └ OTHER |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[入力の欄]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 文字の欄（案内なし） | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.2 | └ 数の欄 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 文字の欄・小数の入力モード・数の案内 |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 真偽の欄 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 日付の欄と日付の案内 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 文字の欄で日時の種類（local・instant）を持ち、UTC の案内を出さない |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `searchInputFor (D22)#chooses the input for EQUALS %s`（STRING） [UI]
- C02: `searchInputFor (D22)#chooses the input for EQUALS %s`（INTEGER） [UI]
- C03: `searchInputFor (D22)#chooses the input for EQUALS %s`（BIG_INTEGER） [UI]
- C04: `searchInputFor (D22)#chooses the input for EQUALS %s`（DECIMAL） [UI]
- C05: `searchInputFor (D22)#chooses the input for EQUALS %s`（BOOLEAN） [UI]
- C06: `searchInputFor (D22)#chooses the input for EQUALS %s`（DATE） [UI]
- C07: `searchInputFor (D22)#chooses the input for EQUALS %s`（DATETIME） [UI]
- C08: `searchInputFor (D22)#chooses the input for EQUALS %s`（DATETIME_TZ） [UI]
- C09: `searchInputFor (D22)#chooses the input for EQUALS %s`（TIME） [UI]
- C10: `searchInputFor (D22)#chooses the input for EQUALS %s`（TIME_TZ） [UI]
- C11: `searchInputFor (D22)#chooses the input for EQUALS %s`（BINARY） [UI]
- C12: `searchInputFor (D22)#chooses the input for EQUALS %s`（OTHER） [UI]
- C13: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（STRING） [UI]
- C14: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（INTEGER） [UI]
- C15: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（BIG_INTEGER） [UI]
- C16: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（DECIMAL） [UI]
- C17: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（BOOLEAN） [UI]
- C18: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（DATE） [UI]
- C19: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（DATETIME） [UI]
- C20: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（DATETIME_TZ） [UI]
- C21: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（TIME） [UI]
- C22: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（TIME_TZ） [UI]
- C23: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（BINARY） [UI]
- C24: `searchInputFor (D22)#always uses a text input for CONTAINS %s`（OTHER） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C13〜C24 は12の型で同じ OU（部分一致はいつも文字の欄）で、分岐は演算子だけ（同じ層）。1件（または型の分岐がある型の代表数件）にまとめる候補。C01・C09〜C12 も同じ OU（文字の欄）の型違い。
- 検索の欄の部品（`SearchPanel`・`LookupPickerDialog`）が型ごとの欄を画面で見ていれば重なる（各表で記す）。

---

### 参照ピッカーの検索の条件と頁の表示（`validatePickerInputs`・`buildPickerConditions`・`pickerPaging`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 整数の一致と文字の部分一致 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 時点の一致と日時の一致 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 時点の部分一致 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ `pickerPaging`（頁・行数・次あり） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 何も無い・すべて空 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 空白だけ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 1,000・1,001 コードポイント（サロゲートペア） |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 数として読めない値（一致と部分一致の両方に） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 負の整数 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ % と _ と \ を含む値 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 壁時計の時点と日時 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 書式の合わない時点・日時 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 夏時間で飛ぶ時刻 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.10 | └ 重なる時刻（選ばない・前を選ぶ） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |
| IN | IN-2.11 | └ 帯なしの時点 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.12 | └ 時点の部分一致の文字 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.13 | └ 任意の項目名（知らない名前を含む）と任意の文字（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.14 | └ 1 以上の行がある頁（次あり・なし。ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.15 | └ 0 行で次なしの頁（1 頁目を含む・ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[判定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ empty（送らない） | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ok と条件（空白も値として送る） |  |  | ◯ | ◯ |  |  | ◯ |  | ◯ |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-1.3 | └ 長すぎる（too-long。サロゲートペアは1つと数える） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 一致だけ invalid-value、部分一致は誤りにしない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ % と _ をそのまま条件に入れる |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 時点は UTC の時点、日時は T を入れて送る |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 日時の誤り（書式・隙間・重なりと2つの時差） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.8 | └ 時点はタイムゾーンが使えない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.9 | └ 部分一致は変換しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 空の値と知らない項目を条件に入れない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ Table に渡す件数の総頁が次の頁と合い、案内の文言のキーと表示の範囲が合う |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ 空の頁は Table を使わず1つ前へ戻す（1頁目は戻る先なし） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `validatePickerInputs (D23)#does not send when every condition is empty and treats spaces as a value`（何も無い） [UI]
- C02: 同上（すべて空） [UI]
- C03: 同上（空白） [UI]
- C04: `validatePickerInputs (D23)#accepts 1,000 code points and rejects 1,001, counting a surrogate pair as one`（1,000） [UI]
- C05: 同上（1,001） [UI]
- C06: `validatePickerInputs (D23)#rejects an EQUALS value that cannot be read as its type but not a CONTAINS value`（読めない値） [UI]
- C07: 同上（負の整数） [UI]
- C08: `validatePickerInputs (D23)#keeps % and _ as they are` [UI]
- C09: `validatePickerInputs for date time conditions#sends the instant of the wall clock time of the display time zone` [UI]
- C10: `validatePickerInputs for date time conditions#rejects an unreadable value, a skipped time and an unchosen overlapping time`（書式） [UI]
- C11: 同上（隙間） [UI]
- C12: 同上（重なり・選ばない） [UI]
- C13: 同上（重なり・前を選ぶ） [UI]
- C14: `validatePickerInputs for date time conditions#cannot convert without a display time zone and does not convert CONTAINS`（帯なし） [UI]
- C15: 同上（部分一致） [UI]
- C16: `pickerSearch properties#never puts an empty value into the conditions` [Prop]
- C17: `pickerSearch properties#gives Table a count whose total pages match the next page (1)` [Prop]
- C18: `pickerSearch properties#goes back one page without Table on an empty later page (2) and has no way back on page 1 (3)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10〜C14 の日時の誤りは `resolveDateTimeInput` の表・`searchConditions` の表（日時の条件）・`validateForm` の表と同じ判定（ピッカーの側からの4つ目）。ピッカーの側は誤りの名前に写す確かめの1件で足り、C11・C12 はまとめる候補。
- C04・C05 は `searchConditions` の表（日時以外）の C10・C11 と同じ IN・OU の組（1,000 コードポイントの境。同じ層・別の関数）。上限の数え方を共通の部品に任せていれば、どちらかは消す候補 [要確認: 両方が `shared/validation` の同じ数え方を使うか]。
- C08 は `searchConditions` の表（日時以外）の C05（% と _ をそのまま送る）と同じ観点。
- C01・C02 は C16 の性質（空の値を条件に入れない）と OU が違う（empty の判定）。

---

### 参照の項目の部品の選び方（`chooseFieldKind`・`isBlockedRequired`・`readonlyReason`・`lockedReferenceColumns`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `chooseFieldKind` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-1.2 | └ `isBlockedRequired` |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-1.3 | └ `readonlyReason` |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ `lockedReferenceColumns`・`isReadonlyReference` |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-2 | **[列の入力の可否]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 作成で入力できない | ◯ |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 更新で入力できない |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 更新で先頭だけを受けた |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 入力できる |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.5 | └ 入力の可否と先頭だけの受けを任意に（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[参照]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 参照なし（null・未定義） |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 権限なし | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 候補が多い |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 使える REFERENCE |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.5 | └ 使える LOOKUP |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 種類と状態を任意に（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3.7 | └ 使える参照・候補が多い参照・参照なし・入力できない権限なしの参照を持つ4つの列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-4 | **[必須・NULL 可（`isBlockedRequired`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ NULL 不可 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  | ◯ |  |  |  | ◯ |
| IN | IN-4.2 | └ NULL 可 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.3 | └ NULL 可だが必須 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-5 | **[作成・更新]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-5.1 | └ 作成 | ◯ |  |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-5.2 | └ 更新 |  | ◯ | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |  |
| IN | IN-5.3 | └ どちらか（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[部品の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ hidden | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ locked |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ plain |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ reference-readonly（理由付き） |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ reference-select |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ lookup |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 使えない参照で入力の部品（reference-select・lookup・plain）を選ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 入力できない列は状態に依らず hidden（作成）・locked（更新） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[必須の入れられなさ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ true（作成の画面の必須の入力不可の参照だけ） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ false |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ |
| OU | OU-3 | **[理由・入力不可の列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ too-many・permission |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 入力不可の参照の列だけを集める（候補が多い列） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 入力不可の参照と判定する |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `chooseFieldKind (D5)#chooses the right kind for %s`（create, not editable on create） [UI]
- C02: 同上（update, not editable on update） [UI]
- C03: 同上（update, truncated value） [UI]
- C04: 同上（no reference） [UI]
- C05: 同上（reference missing） [UI]
- C06: 同上（no permission） [UI]
- C07: 同上（too many） [UI]
- C08: 同上（REFERENCE available） [UI]
- C09: 同上（LOOKUP available） [UI]
- C10: `chooseFieldKind (D5)#looks at whether the column can be entered before the reference status (R-05)`（作成） [UI]
- C11: 同上（更新） [UI]
- C12: 同上（isBlockedRequired） [UI]
- C13: `chooseFieldKind (D5)#reads the reason of a readonly reference`（TOO_MANY） [UI]
- C14: 同上（NO_PERMISSION） [UI]
- C15: 同上（chooseFieldKind の理由） [UI]
- C16: `chooseFieldKind (D5)#marks a required readonly reference as blocked only on the create screen (D13, D14)`（作成・NULL 不可） [UI]
- C17: 同上（更新） [UI]
- C18: 同上（NULL 可） [UI]
- C19: 同上（NULL 可・必須） [UI]
- C20: 同上（使える参照） [UI]
- C21: `chooseFieldKind (D5)#collects only readonly references as locked columns`（lockedReferenceColumns） [UI]
- C22: 同上（isReadonlyReference） [UI]
- C23: `referenceField properties#never returns an input part unless the reference is available` [Prop]
- C24: `referenceField properties#shows the existing readonly display for a column that cannot be entered, whatever the status (R-05)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10・C11・C12 は C24 の性質（入力できない列は状態に依らず hidden・locked で、入れられなさは false）に包まれる（性質ベースのテストは消す候補にしない）。C10〜C12 は消す候補。C01・C02 も C24 と同じ OU（参照が使える場合の例）。
- C06・C07 は C23 に一部包まれる（C23 は reference-readonly になるとは言わないため弱い）。
- C15 は C07 と同じ入力の組（候補が多い）で、理由まで見る（C07 は種類だけ）。C07 は消す候補。
- `problemMessage` の表（項目の誤りの文言のキー）の C04〜C10 は、この関数の結果（reference-readonly か）に頼る（入力不可の参照の判定を別の関数から見る）。
- 入力の画面（`BusinessDataFormPage`）・`ReferenceColumnField` が部品の種類を画面から見ていれば重なる（各表で記す）。

---

### 参照の選択肢の文（`optionText`・`formatReferenceText`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ `optionText` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ `formatReferenceText` |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[ラベル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 普通の文字 | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ null |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ スクリプト・img・二重引用符・一重引用符・javascript: の文字（5 種） |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.4 | └ 時点の文字 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ <・"・'・img を末尾に付けた任意の文字（ランダム） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[ラベルの列の型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 文字 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 時点 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.3 | └ 型なし（null） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[値・参照元のカラムの型]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 文字の値（空を含む） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 時点の値 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 時点の型で読めない値 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 時差を持たない日時 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.5 | └ 時点で表示のタイムゾーンの失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.6 | └ 真偽・小数・文字・整数（日時でない型） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[文]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 「ラベル (値)」 | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ラベルが null なら値だけ |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ マークアップ・引用符を文字のまま「ラベル (値)」 |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1.4 | └ 時点の型のラベルを表示の帯で書式する |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 型が無い・文字ならラベルを書式しない |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 値を参照元のカラムの型で書式する（時点・日時） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 読めない値はそのまま |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 「時刻を表示できません」 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 日時でない型は書式しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `optionText (D6)#shows the label and the value, or the value only for a null label`（ラベルと値） [UI]
- C02: 同上（null のラベル） [UI]
- C03: 同上（空の値） [UI]
- C04: `optionText (D6)#keeps %s as plain text`（script） [UI]
- C05: 同上（img） [UI]
- C06: 同上（二重引用符） [UI]
- C07: 同上（一重引用符） [UI]
- C08: 同上（javascript:） [UI]
- C09: `optionText and formatReferenceText for date time types#formats a label of an instant type and keeps the label text without a type (D31, D32)`（時点の型） [UI]
- C10: 同上（型なし） [UI]
- C11: 同上（文字の型） [UI]
- C12: `optionText and formatReferenceText for date time types#formats a value with the type of the source column and shows unreadable values as they are`（null のラベルと時点の値） [UI]
- C13: 同上（ラベルと時点の値） [UI]
- C14: 同上（読めない値） [UI]
- C15: 同上（formatReferenceText の DATETIME） [UI]
- C16: `optionText and formatReferenceText for date time types#shows the short text for an instant while the display time zone fails` [UI]
- C17: `optionText and formatReferenceText for date time types#does not format values of types other than date and time` [UI]
- C18: `optionText and formatReferenceText for date time types#keeps %s as plain text in a label of an instant type`（script） [UI]
- C19: 同上（img） [UI]
- C20: 同上（二重引用符） [UI]
- C21: 同上（一重引用符） [UI]
- C22: 同上（javascript:） [UI]
- C23: `referenceField properties#keeps any label with <, " or ' as text` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04〜C07 は C23 の性質（<・"・'・img を含むラベルを文字のまま）に包まれる（C08 の javascript: は包まれない）。性質ベースのテストは消す候補にしないため、C04〜C07 は消す候補。C18〜C22 は時点の型で読めないラベルとして文字のまま出る分岐で、C14 と同じ分岐（読めない値はそのまま）に当たる → 5件を1件にまとめる候補。
- C10 と C11 は同じ OU（書式しない）の型違い（まとめる候補）。
- 時点の書式・失敗の文は `valueFormat` の表（時点）の C01・C13 と同じ変換（`formatReferenceText` が `formatCell` を使うなら消す候補 [要確認]）。
- 参照の選択の部品（`ReferenceSelectField`）・ラベル（`useReferenceLabels`）の表が選択肢の文を画面で見ていれば重なる（各表で記す）。

---

### 参照のラベルの1件読み（`useReferenceLabels`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目の数・世代のキー]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 3項目 | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 4項目 |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 5項目 |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 2項目で空のキー |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 項目なし |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 4項目（本物の API の呼び出し） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[答え・操作]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 答えを待つ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 1つ答えた後、順不同に答える（ラベル null を含む） |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 1つ目が 403 で失敗 |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 画面を外した後に答える |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 世代のキーを変え、古い世代の答えを後から解く |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ ページ null の成功の本文 |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 403 の応答 |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 503 の応答 |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 行が0の壊れた本文 |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 同時に3つまで送り（上限は 3）、読み中の項目を示す | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 1つの答えの後に4つ目を送る |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 外したら中断して答えを捨て、残りを送らない |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 古い世代を中断し、新しい世代を最初から送り、古い世代の残りは送らない |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 何も送らない |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-2 | **[ラベル]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 答えの順に依らず項目ごとに埋め、読み中が0になる |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 失敗は null で、読み中から外す |  |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-2.3 | └ 古い世代の答えで新しい世代のラベルを変えない |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 本物の API の本文からラベルを読む |  |  |  |  |  |  |  | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `useReferenceLabels#sends three requests at once for three items (1)` [UI]
- C02: `useReferenceLabels#sends the fourth only after one answer (2) and fills labels in any order (3)`（一連の流れのため1列） [UI]
- C03: `useReferenceLabels#records a failure as null and still sends the next (4)` [UI]
- C04: `useReferenceLabels#stops sending and drops answers after the screen is left (5)` [UI]
- C05: `useReferenceLabels#aborts the old generation on reload and never sends its rest (6, R-05)`（一連の流れのため1列） [UI]
- C06: `useReferenceLabels#does not read anything for an empty key or no items`（空のキー） [UI]
- C07: 同上（項目なし） [UI]
- C08: `useReferenceLabels#reads a label from the real call with a page null body and null on 403, 503 and a broken body`（成功） [UI]
- C09: 同上（403） [UI]
- C10: 同上（503） [UI]
- C11: 同上（壊れた本文） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 は C03（403 の失敗は null）と同じ IN・OU の組を本物の API を通して見る（同じ層。C09 は fetch の差し替えで API の写しまで通す価値がある）。C10 は C09 と同じ OU（失敗は null）の状態違い → 消す候補。C11 は `businessDataApi` の表（読み取り）の C20 と同じ壊れた本文を、フックの側から null に写す確かめ。
- C08 の本文の写しは `parseReferenceLabel` の表の C13 と、API の表の C19 と重なる。
- 参照の項目の部品（`LookupField`・`BusinessDataFormPage`）がラベルの読みを画面で見ていれば重なる（各表で記す）。

---

### カラムごとの部品の選び分け（`ReferenceColumnField`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[列と画面]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成の画面で作成時に入力できない列 | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 更新の画面で先頭だけを受けた、権限なしの参照の列 |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 参照なしの列 |  |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 更新の画面で候補が多い参照の列 |  |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ 使える REFERENCE の列 |  |  |  |  | ◯ |  | ◯ |
| IN | IN-1.6 | └ 使える LOOKUP の列（値とラベルあり） |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[描くもの]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 何も描かない（欄も読み取りの表示も無い） | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 既存の読み取りの表示で、入力不可の説明を出さない |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 既存の入力 |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 入力不可の参照（保存済みの値の textbox） |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ 選択の部品（combobox） |  |  |  |  | ◯ |  | ◯ |
| OU | OU-1.6 | └ ルックアップ（「ラベル (値)」の textbox と「選ぶ…」のボタン） |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[アクセシビリティ]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ axe の違反なし |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ReferenceColumnField#renders nothing for a column that cannot be entered on the create screen` [UI]
- C02: `ReferenceColumnField#renders the existing readonly display on the update screen, whatever the status (R-05)` [UI]
- C03: `ReferenceColumnField#renders the existing input for a column without a reference` [UI]
- C04: `ReferenceColumnField#renders the readonly reference with the stored value` [UI]
- C05: `ReferenceColumnField#renders the REFERENCE select and the LOOKUP field`（REFERENCE） [UI]
- C06: 同上（LOOKUP） [UI]
- C07: `ReferenceColumnField#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C06 は `chooseFieldKind` の表の C01〜C09（hidden・locked・plain・reference-readonly・reference-select・lookup）を描画の側から見る（同じ層）。描画の側は選んだ種類で部品を出し分ける確かめとして1件ずつ必要で、重複は弱い。C07 は C05 と同じ入力の組（使える REFERENCE）で、C05 に axe を足せば足りる（アクセシビリティは1件の決まり。まとめる候補）。
- C04 は `ReadonlyReferenceField` の表の C01（保存済みの値の textbox）と同じ OU を親の部品から見る（消す候補は弱い。選び分けの確かめとして残る）。
- C06 の「ラベル (値)」の文は `optionText` の表の C01 と同じ文の形（`LookupField` の表でも記す）。

---

### LOOKUP の項目（`LookupField`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[値とラベル]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空 | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |
| IN | IN-1.2 | └ 値とラベル |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 値だけでラベルの読み中 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 値だけ |  |  |  | ◯ |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ スクリプト・img・引用符・javascript: のラベル（5 種） |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[項目の性質]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 消せる（NULL 可） | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |
| IN | IN-2.2 | └ 消せない（必須） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ |
| IN | IN-2.3 | └ 保存中（無効） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 誤りあり |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ クリアを押す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 「選ぶ…」でピッカーを開き、検索して1行を選ぶ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 値を入れた状態で描き直す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[欄の表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 空の欄に「検索して選びます」の説明 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 「ラベル (値)」 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 値だけで aria-busy |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ ラベルを文字のまま「ラベル (値)」で、script・img の要素を作らない |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[ボタン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 名前が見える文字で始まる（「選ぶ…（項目名）」「クリア（項目名）」） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ クリアで空の値と null のラベルを知らせ、欄にフォーカスを移す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 消せない項目にはクリアを出さない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 保存中は「選ぶ…」とクリアを無効にする |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ ピッカーで選んだ値とラベルを知らせ、閉じて「選ぶ…」にフォーカスを戻す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3 | **[aria の結び付け]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 誤りは欄だけに結び（aria-invalid と説明）、ボタンには結ばない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ id が重ならない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 必須の印（*必須）と aria-required |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| OU | OU-3.4 | └ 消せる項目は印も aria-required も無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.5 | └ ラベルの for で欄に結ぶ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.6 | └ 空の間は説明（案内）に結び、値を入れると外す。ボタンには結ばない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LookupField#shows an empty field with the hint, "label (value)" and the value alone`（空） [UI]
- C02: 同上（ラベルと値） [UI]
- C03: 同上（読み中） [UI]
- C04: `LookupField#names the buttons starting with the visible text (D17)` [UI]
- C05: `LookupField#offers clear only for nullable fields and moves the focus to the field after clearing`（消せる） [UI]
- C06: 同上（消せない） [UI]
- C07: `LookupField#cannot open or clear while saving` [UI]
- C08: `LookupField#binds the error only to the field, not to the buttons (R-02)` [UI]
- C09: `LookupField#opens the picker and puts the chosen value and label`（一連の流れのため1列） [UI]
- C10: `LookupField#shows the label %s as text`（script） [UI]
- C11: 同上（img） [UI]
- C12: 同上（二重引用符） [UI]
- C13: 同上（一重引用符） [UI]
- C14: 同上（javascript:） [UI]
- C15: `LookupField#has no accessibility violations with and without an error`（値あり） [UI]
- C16: 同上（誤りあり） [UI]
- C17: `LookupField required mark and field binding#marks a required field (not clearable) and sets aria-required on the field (R-01)` [UI]
- C18: `LookupField required mark and field binding#has no mark and no aria-required for a clearable field` [UI]
- C19: `LookupField required mark and field binding#returns the field for the label text through the label for attribute (R-02)` [UI]
- C20: `LookupField required mark and field binding#points aria-describedby at the error text and sets aria-invalid on the field only (R-02)` [UI]
- C21: `LookupField required mark and field binding#points aria-describedby at the hint while empty and drops it once a value is set (R-02)`（空→値の2つの描画を1列にした） [UI]
- C22: `LookupField required mark and field binding#has no accessibility violations for a required field with an error` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08 と C20 は同じ OU（誤りを欄だけに結び、ボタンには結ばない）。IN の差は消せるか（C08）・消せないか（C20）だけで、誤りの結び付けに響かない（同じ層） → C20 は消す候補（C08 の id の重なりの確かめは C08 にだけある）。
- C01 と C21 の前半は同じ IN（空）で、空の欄の説明を見る（C01 は説明の文、C21 は説明の id の結び付き。まとめる候補）。
- アクセシビリティの確かめが C15・C16・C22 の3件ある（部品ごとに1件の決まりを超える）。C16 と C22 は誤りありの状態で消せるかだけが違う → まとめる候補。
- C10〜C14 は同じ分岐（ラベルを文字のまま出す）の値違い。`optionText` の表の C04〜C08 と同じ値を描画の側から見る（描画で script・img が作られないことの確かめは描画の側にしか無いため、1件に絞る候補）。
- C09 のピッカーでの選び方は `LookupPickerDialog` の表と重なる（そちらで記す）。

---

### REFERENCE の選択（`ReferenceSelectField`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[入力の部品と選択肢]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 選択で、ラベル null を含む候補 | ◯ |  | ◯ | ◯ |  |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 選択で、時点のラベルと時点の値の候補 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 選択で、候補が0 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 選択で、スクリプト・img・引用符・javascript: のラベルの候補 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ ラジオで、候補が 200 |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-2 | **[列の決まり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ NULL 可・必須の決まりなし | ◯ | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ |  |
| IN | IN-2.2 | └ 必須の決まりあり |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ NULL 不可で必須 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ NULL 不可で必須の決まりなし |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |
| IN | IN-2.5 | └ ラジオの列（決まりは既定） |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-3 | **[値・状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 空 | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ |  |  |
| IN | IN-3.2 | └ 候補にある値 |  |  |  | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-3.3 | └ 更新で候補に無い保存済みの値 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 誤りあり |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 候補を選ぶ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ Tab で入り、下の矢印 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1 | **[選択肢]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ サーバーの順に「ラベル (値)」、ラベル null は値だけ、先頭に「選ばない」 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 時点のラベルと値を表示の帯で書式し、選ぶと元の文字を知らせる |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 選んだ値を知らせる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 候補に無い保存済みの値を値だけで先頭に足し、選んだ状態にする |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 値のある必須の項目では「選ばない」を出さず aria-required |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 値が空なら「選ばない」を残す |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ NULL 可の項目は印も aria-required も無く「選ばない」がある |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 候補が無い旨と必須の旨の説明（選択肢は「選ばない」だけ） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ ラベルを文字のまま出し、script・img を作らず、test id・id に値やラベルを使わない |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[誤り・ラジオ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 誤りを選択に結ぶ（aria-invalid と説明） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 200 のラジオを1つの組にし、矢印で移れ、誤りを組（fieldset）に結ぶ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `ReferenceSelectField#shows "label (value)" and the value alone for a null label, in the server order` [UI]
- C02: `ReferenceSelectField#shows date time labels and values in the display time zone and sends the original text` [UI]
- C03: `ReferenceSelectField#adds the saved value alone at the top when it is not in the options (D8)` [UI]
- C04: `ReferenceSelectField#omits the unselected option for a required field with a value` [UI]
- C05: `ReferenceSelectField#shows the no-options text and the required text for zero options (D9)` [UI]
- C06: `ReferenceSelectField#shows XSS labels as text (AC1.1.10)`（5 種を1つの選択で描くため1列） [UI]
- C07: `ReferenceSelectField#binds the error to the select (R-02)` [UI]
- C08: `ReferenceSelectField#renders 200 radio options in one group reachable by the arrow keys and binds the error to the fieldset` [UI]
- C09: `ReferenceSelectField#has no accessibility violations for select and 200 radios`（選択） [UI]
- C10: 同上（ラジオ） [UI]
- C11: `ReferenceSelectField for a NOT NULL column without the REQUIRED rule#marks the label as required, sets aria-required and omits the unselected option with a value` [UI]
- C12: `ReferenceSelectField for a NOT NULL column without the REQUIRED rule#keeps the unselected option while the value is empty` [UI]
- C13: `ReferenceSelectField for a NOT NULL column without the REQUIRED rule#has no mark, no aria-required and the unselected option for a nullable column` [UI]
- C14: `ReferenceSelectField for a NOT NULL column without the REQUIRED rule#has no accessibility violations in the required form` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 と C11 は同じ OU（「選ばない」を出さず aria-required）で、必須の決まりの有無だけが違う。`formValidation` の表（値1つの検証）の C31（参照の必須の判定の性質）に必須の判定が任されるなら、描画の側は1件で足りる（まとめる候補）。
- C13 は C01 と同じ列の決まり（NULL 可・必須なし）で、印と aria-required が無いことを足して見る（まとめる候補）。
- アクセシビリティの確かめが C09・C10・C14 の3件ある（部品ごとに1件の決まりを超える）。C09 と C14 は選択の部品で必須の印の有無だけが違う → まとめる候補。C10（ラジオ）は別の描き方のため残す価値がある。
- C01・C02 の文は `optionText` の表の C01・C02・C13 と同じ文を描画の側から見る（重なりは弱い）。

---

### 参照ピッカーのダイアログ（`LookupPickerDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検索の項目]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 見本（コードの一致・品名の部分一致） | ◯ | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ コードを整数の一致にした見本 |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 型と演算子を1つずつ（整数の一致・日付の一致・小数の一致・整数の部分一致） |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 真偽の一致 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 時点の一致と時点の一覧の列 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2 | **[入力・操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 開いて背景を押し、Escape で閉じる | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 条件なしで検索 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 1,001 文字を貼る |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 整数の一致に読めない値 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ Enter で検索し、検索中に Enter とボタンを押す |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 次の頁へ（検索中の押下を含む） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 該当なし、次に空の後の頁で「前のページへ」 |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 検索の後に閉じる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ 行の「選ぶ」を押す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-2.10 | └ 夏時間の終わりの重なる時刻を入れて Enter、先を選んで検索 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.11 | └ 夏時間で飛ぶ時刻を入れて検索 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.12 | └ 検索の後に閉じて開き直す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.13 | └ 英語で開いて検索 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.14 | └ 初め・結果あり・該当なし・失敗の順に進める |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[検索の答え]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 20 行で次あり |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 3 行で次なし（2 頁目） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 0 行（1 頁目・2 頁目） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.4 | └ 503・通信の失敗・項目の誤りの無い 400 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.5 | └ 403 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 409 食い違い、次に 400 の値の誤り |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ ラベル null・スクリプト等のラベルとセルを含む行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 時点のラベルとセル・マークアップのセルの行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.9 | └ 長い名前の行 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[開閉・フォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 最初の条件にフォーカス、初めの案内、背景の押下では閉じない、Escape で閉じて開いた元にフォーカスを戻す | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 閉じた後の古い答えを捨てる（表も選びも出さない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 開き直すと空から始まる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[送らない検索]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 「条件を入れてください」 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 1,000 文字以内の誤りの説明 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 検索の要求を出さない | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |
| OU | OU-3 | **[欄の種類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 型と演算子に合う input の type と役割（数・日付・文字） |  |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 真偽は「指定なし・はい・いいえ」の選択 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 時点の一致は文字の欄で、帯と時差と例の説明 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[検索と結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 条件を送り、検索中は2つ目の押下を無視し、検索中の案内 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 結果の表（見出し・領域の名前）と件数の読み上げと頁の案内 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.3 | └ 次の頁は同じ条件で、最後の頁では「次へ」を無効にする |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.4 | └ 1 頁目で該当なしの案内（表なし） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.5 | └ 空の後の頁は「前のページへ」だけで、同じ条件で前の頁を検索 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.6 | └ 時点の条件を UTC の時点で送り、時点のセルとラベルを帯で書式し、マークアップを文字のまま、選ぶと元の行を知らせる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.7 | └ 重なる時刻は「先・後」の選択を出してフォーカスし、選ぶと選んだ時点で送る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.8 | └ 飛ぶ時刻は帯の名前付きの誤りで aria-invalid |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.9 | └ 長い名前を省かずに出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 「検索できませんでした」の alert、条件を保ち、「再度検索」で出し直す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ 「候補を検索できません。開き直して」の alert で再度検索なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.3 | └ 409 は食い違いの文（検索できませんでしたではない） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.4 | └ 400 の値の誤りを条件の欄の説明に結ぶ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-6 | **[選ぶボタンと安全]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-6.1 | └ 選ぶボタンの名前はラベル（null なら値）＋「を選ぶ」、値の無いセルは「値なし」 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-6.2 | └ script・img を作らず、id・test id・題に行の値を使わない、選ぶと行を知らせる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-7 | **[言語・アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-7.1 | └ 英語の文言（題・欄の名前・ボタン・頁の案内） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-7.2 | └ axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LookupPickerDialog#focuses the first condition, keeps open on backdrop click and returns the focus on Escape` [UI]
- C02: `LookupPickerDialog#does not send for empty conditions, 1,001 characters or an unreadable EQUALS value`（条件なし） [UI]
- C03: 同上（1,001 文字） [UI]
- C04: 同上（読めない値） [UI]
- C05: `LookupPickerDialog#uses an input that suits %s %s`（INTEGER EQUALS） [UI]
- C06: 同上（DATE EQUALS） [UI]
- C07: 同上（DECIMAL EQUALS） [UI]
- C08: 同上（INTEGER CONTAINS） [UI]
- C09: `LookupPickerDialog#uses a select of unspecified, yes and no for BOOLEAN` [UI]
- C10: `LookupPickerDialog#searches with Enter, ignores a second press while searching and shows results` [UI]
- C11: `LookupPickerDialog#moves to the next page with the same conditions and drops page presses while searching` [UI]
- C12: `LookupPickerDialog#shows no results on page 1 and only "go to the previous page" on an empty later page`（1 頁目） [UI]
- C13: 同上（空の後の頁） [UI]
- C14: `LookupPickerDialog#shows the failure of %s as an alert and keeps the conditions`（503） [UI]
- C15: 同上（network） [UI]
- C16: 同上（400 without field errors） [UI]
- C17: 同上（403） [UI]
- C18: `LookupPickerDialog#shows the mismatch text for 409 and a condition error for 400 INVALID_VALUE`（409） [UI]
- C19: 同上（400 INVALID_VALUE） [UI]
- C20: `LookupPickerDialog#drops an old answer that arrives after the dialog is closed` [UI]
- C21: `LookupPickerDialog#names the select button with the label or the value and keeps row values out of ids and test ids` [UI]
- C22: `LookupPickerDialog#shows date time cells and labels in the display time zone and selects the original row` [UI]
- C23: `LookupPickerDialog#uses a date time field and asks which time an overlapping exact match means`（一連の流れのため1列） [UI]
- C24: `LookupPickerDialog#shows a skipped time error with the zone name in the picker` [UI]
- C25: `LookupPickerDialog#starts empty again when reopened` [UI]
- C26: `LookupPickerDialog#shows English texts` [UI]
- C27: `LookupPickerDialog#keeps a long name as full text` [UI]
- C28: `LookupPickerDialog#has no accessibility violations in the initial, results, no results and failed states`（4つの状態の一連の流れのため1列。axe は4回） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: アクセシビリティの確かめが C28 の4回と C23 の1回で計5回ある（部品ごとに1件の決まりを超える）。状態ごとに描くものが変わるため価値はあるが、C23 の axe（重なりの選択の状態）と C28 の4つはまとめる候補。
- C02〜C04 の送らない判定は `validatePickerInputs` の表の C01・C02・C05・C06 と、C05〜C08 の欄の種類は `searchInputFor` の表の C02・C06・C04・C14 と、C23・C24 の日時の誤りは `validatePickerInputs` の表の C11〜C13 と同じ判定を画面から見る（同じ層。画面の側は結び付けの確かめとして各1件で足りる）。C05〜C08 は it.each の4件が `searchInputFor` の表の値違いの写しで、まとめる候補。
- C14〜C16 は同じ OU（「検索できませんでした」と再度検索）の失敗の種類違い。読みの問題の種類の判定（`readProblemKind` の表）に任されていれば1件で足りる（C15・C16 は消す候補）。
- C26 は英語の文言だけを見るテスト（分岐は C10・C21 と同じ）。キーの対は `tablesMessages` の表の C01 で確かめるため、英語の文の固定としてしか価値が無く、消す候補。
- C12・C13 の頁の表示は `validatePickerInputs` の表の C18（性質。空の頁は1つ前へ）と同じ判定を画面から見る。
- C21 の XSS の確かめは `LookupField` の表の C10〜C14、`ReferenceSelectField` の表の C06 と同じ観点（部品ごとに必要）。

---

## 画面（ページ）

### 一覧・詳細の画面の作成・更新・削除の入口（`BusinessDataListPage` の書き込み・詳細の画面を離れたときの削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[許される操作・書き込みの設定]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ すべての操作・設定あり | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.2 | └ 一覧・詳細だけ・設定なし・編集できる列なし（読むだけの人） |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 一覧・詳細だけ・設定なし・編集できる列あり（設定があれば書ける人） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 一覧・詳細・削除・設定あり |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[行]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 2行 | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-2.2 | └ 0行 |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 1行 |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 作成を押す | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 描くだけ |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 行の操作で更新を選ぶ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 行の操作で削除を選んで確かめる |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ 行のリンクで詳細を開く |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-3.6 | └ 詳細から削除を確かめ、答えの前に戻る |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[作成の入口]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 作成の画面へ移り、クエリ（スキーマ・テーブル・メニューの項目）を保つ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 作成のボタンを出さない |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 空の表の中にも作成の入口（計2つ） |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[書き込みの設定の案内]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 出さない |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 出す |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[行の操作]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 更新の画面へ移り、道・クエリ・状態にキーを入れない |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 削除のトースト、キーを送り、一覧を読み直す |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4 | **[詳細の画面のボタン]** |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 削除だけを出し、更新を出さない |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.2 | └ 更新を出す |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[離れた後の削除の答え]** |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 画面を移さず、トーストを出さず、一覧を読み直さない |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataListPage writes#shows the create button only when CREATE is allowed and opens the create screen` [UI]
- C02: `BusinessDataListPage writes#hides the create button and the write notice for someone who can only read (N-5)` [UI]
- C03: `BusinessDataListPage writes#shows the write notice to someone who could write when writing is not configured (N-5)` [UI]
- C04: `BusinessDataListPage writes#adds the create entry to an empty table` [UI]
- C05: `BusinessDataListPage writes#opens the edit screen from the row actions without the key in the path` [UI]
- C06: `BusinessDataListPage writes#deletes from the row actions and reads the list again` [UI]
- C07: `BusinessDataListPage writes#shows edit and delete on the detail only when they are allowed`（削除だけ） [UI]
- C08: 同上（すべて） [UI]
- C09: `BusinessDataDetailPage leaving while deleting (R-01)#does not move or show a toast when a delete answer arrives after going back`（一連の流れのため1列） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C03 は `RestrictionNotice` の表の C04・C05（書き込みの設定の案内を書ける人にだけ出す）と同じ IN・OU の組を画面から見る（同じ層）。画面の側は `canWriteWhenConfigured` の結び付けの確かめとして1件で足り、C02 か C03 はまとめる候補。
- C06 の削除の流れは `DeleteConfirmModal` の表の C02（詳細からの削除でトースト）と、入口が一覧の行の操作か詳細かの違い（一覧の読み直しは C06 にしか無い）。
- C05・C06 の行の操作のメニューは `RowActionsMenu` の表の C03（更新・削除を選ぶ）と重なる（画面の側は道と記憶のつながりの確かめ）。
- C09 は `useScreenPresence` の表の C03（別の画面へ移ると false）を画面の流れで見る（同じ層。画面の側は削除の流れが確かめを使うことの確かめで価値あり）。

---

### 行の詳細の画面（`BusinessDataDetailPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[開き方]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧から行のリンクで開く | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 詳細の道を直に開く（記憶に札なし） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2 | **[表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 東の帯（既定） | ◯ |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ ブラウザの西の帯 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 読み込み中 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 読み込みの失敗 |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[詳細の応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ マークアップの値・長い切り詰めた値・伏せ字・時点を持つ行 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ 404 行なし |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.3 | └ 409 食い違い、開き直して 503 でもう一度 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.4 | └ 記号を含む複合キーの行 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.5 | └ 参照の項目を含む定義の行 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 説明の一覧（dl）、見出しにフォーカス、マークアップを文字のまま、時点は表示の帯、伏せ字と伏せた旨 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 見出しの下にタイムゾーンの案内、時点を表示の帯で書式、失敗の帯なし |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 読み込み中で、行も案内も出さない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 読み直しの帯を出し、案内を出さず、時点は「時刻を表示できません」 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 受けた長い値の全文と切り詰めの旨 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 文書の題に行のラベルを入れない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.7 | └ 参照の項目を読み取りの見た目にせず、ラベルの読みも用途付きの定義の読みもしない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[行き先・失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 札が無ければ行を読まずに一覧へ戻す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 行なしの見出しと「一覧へ戻る」で一覧へ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.3 | └ 食い違いの見出し、つながらないは「もう一度」 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ キーは記憶だけを通して送り、道に入れない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataDetailPage#shows the detail columns as a description list and moves the focus to the heading` [UI]
- C02: `BusinessDataDetailPage#shows the time zone notice under the heading and the instant in the display time zone` [UI]
- C03: `BusinessDataDetailPage#waits while the display time zone is loading and does not show the row` [UI]
- C04: `BusinessDataDetailPage#shows the reload bar and a short text for the instant when the zone failed to load` [UI]
- C05: `BusinessDataDetailPage#shows the whole received long value as text with the truncated note` [UI]
- C06: `BusinessDataDetailPage#goes back to the list when the token is not in the store, without asking for a row` [UI]
- C07: `BusinessDataDetailPage#shows a missing row with a way back to the list` [UI]
- C08: `BusinessDataDetailPage#shows the mismatch text for a 409 and offers a retry for an unreachable database`（一連の流れのため1列） [UI]
- C09: `BusinessDataDetailPage#round-trips a composite key with special characters through the store only` [UI]
- C10: `BusinessDataDetailPage#does not put the row label in the document title` [UI]
- C11: `BusinessDataDetailPage#has no accessibility violations` [UI]
- C12: `BusinessDataDetailPage#has no accessibility violations with the reload bar of a failed zone load` [UI]
- C13: `BusinessDataDetailPage with references#shows a definition with reference columns without the readonly look or label requests` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: アクセシビリティの確かめが C11・C12 の2件ある（画面ごとに1件の決まりを超える）。C12 は C04 と同じ入力（帯の失敗）で、C04 に axe を足せば足りる → まとめる候補。
- C06 は `useRowDetail` の表の C01（記憶に無い札は要求を出さない）と同じ IN・OU の組を画面から見る（画面の側は一覧へ戻す確かめが加わる）。C07 は `useRowDetail` の表の C05 と `BusinessDataProblemView` の表の C04 と、C08 は `BusinessDataProblemView` の表の C03 と同じ表示を画面から見る（同じ層。画面の側は道筋の確かめとして1件で足りる）。
- C02 の案内の文は `TimeZoneNotice` の表の C02 と同じ文（同じ層）。C01・C02 の時点の書式は `formatCell` の表（時点）の C01 と同じ変換。
- C03・C04 は `useTablesTimeZone` の表の C01・C05 を画面から見る。
- 一覧の画面のテスト（`BusinessDataListPage`）にも帯の読み込み中・失敗の場合があれば、画面ごとの確かめとして並ぶ（その表で記す）。

---

### 業務データの一覧の画面（`BusinessDataListPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[定義]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 見本の定義（45 件） | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 定義の読みが 403 |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 0 件（検索の既定の値の有無） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 2 頁目が空になる（全 3 件） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 主キーなし・一覧だけ・編集できる列あり・書き込みの設定なし |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 部分一致と小数の範囲の検索の項目 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 長い表示名と3列 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 参照の項目を含む定義 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ 時点の一覧の列と時点の範囲・一致の検索の項目（全 25 件） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[表示のタイムゾーン・作業ロール・言語・記憶]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 東の帯（既定） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  | ◯ |
| IN | IN-2.2 | └ 読み込み中 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 読み込みの失敗 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 西の帯 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.5 | └ 作業ロールが2つ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 英語 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 前の版の形（T 区切り）の検索の条件が記憶にある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 開くだけ | ◯ | ◯ | ◯ | ◯ |  |  |  |  | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-3.2 | └ 次へ、空の頁で「前のページへ」 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 次へ（答えを止めておく） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 2 頁目で記号を含むキーの行を開き、戻る |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 2 頁目へ進み、記憶を消して開き直す |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ % と _ を入れて検索、次に読めない値を入れて検索 |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 2 頁目で作業ロールを切り替える |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 表示のタイムゾーンを切り替える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.9 | └ 重なる時刻の範囲を入れて検索し、次へ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.10 | └ 重なる時刻の一致を入れて検索、後を選んで検索 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ テーブル名の見出し、行、件数と読み上げ（aria-live）、表の領域の名前 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 権限なしの見出しで、テーブル名も行も出さない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 空のテーブル・条件に合う行なし（条件のクリア付き）・頁の行き過ぎを分ける |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 次の頁を読む間は前の表を aria-busy で残す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 行の制限と書き込みの設定の案内、主キーなしでは行のリンクと操作を出さない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 英語の見出し・件数・行のリンク |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 参照の項目を読み取りの見た目にせず、ラベルの読みも用途付きの定義の読みもしない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 時点を表示の帯で小数秒付きで出し、案内とプリファレンスへのリンク |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 時点の列が無ければ案内を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.10 | └ 読み込み中の見出しで、案内を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.11 | └ 読み直しの帯、時点は「時刻を表示できません」、案内なし、時点の検索の欄は無効 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.12 | └ 帯を変えると一覧を読み直さずに時刻の表示を変える |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 定義1回（本文は名前だけ）と検索1回 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 403 の後は検索せず、メニューを読み直す |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 前の頁を同じ条件で検索し直す |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ キーを道・履歴の状態に入れず、本文で送る。戻ると同じ頁を読み、行のリンクにフォーカス |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 記憶が消えたら既定の状態（1 頁目）から |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 条件を送り、読めない値は送らずに誤りの欄にフォーカス |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.7 | └ 作業ロールを変えると定義を読み直し、1 頁目から |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.8 | └ タイムゾーンを待つ間は検索を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.9 | └ 重なる時刻の範囲は始めを先・終わりを後の UTC で送り、次の頁も同じ条件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.10 | └ 重なる時刻の一致は選ぶまで送らず先の選択にフォーカスし、選ぶと選んだ時点で送る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.11 | └ 前の版の形の条件は欄に残して誤りを出し、送らない（他の条件は送る） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessDataListPage#shows the table name, the rows and the count, sending the definition and one search` [UI]
- C02: `BusinessDataListPage#shows the forbidden view without names or rows after a 403 and reloads the menu` [UI]
- C03: `BusinessDataListPage#tells empty search results, an empty table and a page beyond the rows apart`（空のテーブル） [UI]
- C04: 同上（条件に合う行なし） [UI]
- C05: 同上（頁の行き過ぎ） [UI]
- C06: `BusinessDataListPage#keeps the previous table with aria-busy while the next page is loading` [UI]
- C07: `BusinessDataListPage#opens a row without putting the key in the URL or the history state and keeps the list on back`（一連の流れのため1列） [UI]
- C08: `BusinessDataListPage#starts from the default state again after a reload (the store is gone)` [UI]
- C09: `BusinessDataListPage#shows the restriction and write notices and hides row actions for a table without a key` [UI]
- C10: `BusinessDataListPage#sends the search conditions and does not send when the input cannot be read`（送る） [UI]
- C11: 同上（読めない値） [UI]
- C12: `BusinessDataListPage#starts over with a new definition after switching the work role` [UI]
- C13: `BusinessDataListPage#uses the English texts` [UI]
- C14: `BusinessDataListPage#has no accessibility violations with rows, NULL values and long names` [UI]
- C15: `BusinessDataListPage with references#lists a definition with reference columns without the readonly look or label requests` [UI]
- C16: `BusinessDataListPage with the display time zone#shows the notice and the instants in the display time zone with the fraction kept` [UI]
- C17: `BusinessDataListPage with the display time zone#does not show the notice for a list without instant columns` [UI]
- C18: `BusinessDataListPage with the display time zone#waits without sending a search while the display time zone is loading` [UI]
- C19: `BusinessDataListPage with the display time zone#shows the reload bar and short texts for instants when the zone failed to load` [UI]
- C20: `BusinessDataListPage with the display time zone#switches the shown times to a new display time zone without reading the list again` [UI]
- C21: `BusinessDataListPage with the display time zone#sends an instant range in UTC and keeps the same conditions on the next page` [UI]
- C22: `BusinessDataListPage with the display time zone#asks which time an overlapping exact match means and focuses the first choice`（一連の流れのため1列） [UI]
- C23: `BusinessDataListPage with the display time zone#keeps an old T separated condition in the field with an error and does not send it` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: アクセシビリティの確かめが C14・C19・C23 の3件ある（画面ごとに1件の決まりを超える）。状態が違う（行・帯の失敗・誤りのある欄）ため価値はあるが、まとめる候補。
- C02 は `useTableDefinition` の表の C04（403 でメニューを読み直し、要求を出し直さない）と `BusinessDataProblemView` の表の C01 と同じ組を画面から見る（同じ層）。
- C06 は `useRowSearch` の表の C02（前の表を busy で残す）と、C12 は `useTableDefinition` の表の C07（作業ロールを変えて読み直す）と、C18 は `useRowSearch` の表の C10（帯を待つ間は検索しない）と同じ組を画面から見る（同じ層。画面の側は aria-busy などの出し方の確かめとして価値あり、フックの側と1件ずつ並ぶ）。
- C05 の頁の行き過ぎは `listPaging` の表の C10・C13 と同じ判定を画面から見る。
- C09 は `RestrictionNotice` の表の C01・C04 と、`ListPage` の書き込みの表の C03 と同じ表示（書き込みの設定の案内）を見る。C09 と書き込みの表の C03 はどちらも一覧の画面で同じ案内を見る（同じ層・同じ画面） → まとめる候補。
- C11 の読めない値は `SearchPanel` の表の C04（誤りの欄にフォーカスし検索しない）と同じ OU を画面から見る（型で読めない・範囲の逆転の違いはあるが、まとめる候補）。
- C21 は `searchConditions` の表（日時の条件）の C09 と `useRowSearch` の表の C09（頁送りで同じ条件）を、C22 は `SearchPanel` の表の C09 を画面から見る（同じ層）。
- C16 の案内とリンクは `TimeZoneNotice` の表の C01 と同じ文とリンク先（同じ層）。詳細の画面の表の C02 とも並ぶ。
- C13 は英語の文言だけを見るテスト（分岐は C01・C07 と同じ）。英語の文の固定としてしか価値が無く、消す候補。
- C15 は詳細の画面の表の C13 と同じ観点（画面ごとに必要）。

---

### 作成・更新の画面（`BusinessDataFormPage`、作成・更新・離れたとき）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 更新（記憶にある札） |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-1.3 | └ 更新（記憶に無い札） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[入力]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 何も入れない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 必須を空のまま、小数の桁が多い値 |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 必須を入れる（記号・マークアップを含む値） |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ サロゲートペアで最大の長さ＋1、次に最大ちょうど |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 変えてから取り消す |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 1つの欄を空にする |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 1つの欄を変える |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  | ◯ | ◯ |
| IN | IN-3 | **[保存の応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 作成 201・キー付き |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 作成 201・キーなし |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 更新 200 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 409 保存の拒否で項目の誤りと項目の無い誤り |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ 503・409 保存の拒否・409 値の重複・404・413 |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ HTML の 502、次に 200 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.7 | └ 403 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.8 | └ 409 定義の変更（読み直すと備考の列が入力できなくなる） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.9 | └ 答えを止めておく |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 保存 |  | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ 取り消し→とどまる、取り消し→離れる |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ 作業ロールを切り替え→とどまる、切り替え→離れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-4.4 | └ 英語で開く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-4.5 | └ 保存の答えの前にサイドバーで一覧へ移り、離れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.6 | └ 保存の答えの前に戻り、離れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4.7 | └ 保存の答えの前に作業ロールを切り替えて離れる |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[欄]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 作成の見出し、必須の印と aria-required、autocomplete off、長さの案内、入力できない列は出さない、保存は変えるまで無効 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 更新の見出しに行のラベル、今の値を入れ、キーと読み取りだけの列は文字で「変えられません」、id・test id に値を使わない |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 英語の見出し・保存のボタン・変えていない旨 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[誤り]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 保存で検証し、まとめにフォーカス、欄に aria-invalid と説明、入力を保ち、送らない |  | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ サーバーの項目の誤りをまとめと欄に、項目の無い誤りは上の知らせに、入力を保つ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 応答ごとの知らせの文、入力を保つ |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 「保存されたか分かりません」と開き直すリンク、入力を保ち、送り直す前に「保存済みかもしれません」で確かめ（取り消しにフォーカス）、送ると2回目 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ 書きの権限なしの見出しに置き換え、欄を消す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.6 | └ 入力できなくなった欄の変更を捨てた知らせ、その欄を消し、残る欄の入力を保つ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[送る本文・行き先]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 作成は POST で空でない値だけ、詳細へ移り、作成のトースト、離れる確かめなし、クエリを保ち、状態にキーを入れない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ キーの無い作成は一覧へ |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 最大ちょうどなら送る |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 更新は PATCH でキーと変えた列だけ（空は null）、詳細へ、更新のトースト |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 札が無ければ一覧へ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[離れる確かめ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 変更があれば確かめ（とどまるにフォーカス）、とどまると入力を保ち、離れると一覧へ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ 作業ロールの切り替えも確かめ、とどまると切り替えず、離れると切り替えて一覧へ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.3 | └ 離れた後の答えでは画面を移さず、トーストを出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ axe の違反なし（誤りの表示あり） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataFormPage create#shows the editable columns with required marks, aria-required and the length hint` [UI]
- C02: `BusinessDataFormPage create#validates on save, focuses the summary and keeps the input` [UI]
- C03: `BusinessDataFormPage create#creates with only non empty values and moves to the detail without the leave dialog` [UI]
- C04: `BusinessDataFormPage create#goes back to the list when the created row has no key` [UI]
- C05: `BusinessDataFormPage create#does not send one character over the limit, counting a surrogate pair as one`（一連の流れのため1列） [UI]
- C06: `BusinessDataFormPage create#asks before leaving with changes and stays or leaves`（一連の流れのため1列） [UI]
- C07: `BusinessDataFormPage create#has no accessibility violations with errors shown` [UI]
- C08: `BusinessDataFormPage update#reads the current values, shows key and read-only columns as text and sends only changed columns` [UI]
- C09: `BusinessDataFormPage update#shows the server errors on the inputs and at the top for errors without a field` [UI]
- C10: `BusinessDataFormPage update#shows the text for %d %s and keeps the input`（503） [UI]
- C11: 同上（409 BUSINESS_SAVE_REJECTED） [UI]
- C12: 同上（409 BUSINESS_DUPLICATE_VALUE） [UI]
- C13: 同上（404） [UI]
- C14: 同上（413） [UI]
- C15: `BusinessDataFormPage update#says it is unknown, offers to reopen the row and asks before sending again (D4)`（一連の流れのため1列） [UI]
- C16: `BusinessDataFormPage update#replaces the form with the write 403 text and discards the input (D3)` [UI]
- C17: `BusinessDataFormPage update#asks before switching the work role with changes, stays, then leaves and moves to the list (D25a・D2)`（一連の流れのため1列） [UI]
- C18: `BusinessDataFormPage update#moves to the list when the row token is not in the store` [UI]
- C19: `BusinessDataFormPage update#keeps only the inputs that can still be edited when the definition changes (F6)` [UI]
- C20: `BusinessDataFormPage update#shows English text` [UI]
- C21: `BusinessDataFormPage leaving while saving (R-01)#does not move or show a toast when a create answer arrives after leaving by the sidebar` [UI]
- C22: `BusinessDataFormPage leaving while saving (R-01)#does not move or show a toast when an update answer arrives after going back` [UI]
- C23: `BusinessDataFormPage leaving while saving (R-01)#does not move back to the detail when an update answer arrives after switching the work role` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10〜C14 は同じ OU（知らせの文と入力を保つ）の応答違いで、文の選び方は `writeProblemMessageKey` の表の C01〜C15（保存の文言のキー）と `classifyWriteFailure` の表に任されている（同じ層）。画面の側は1件（例えば C10）で足り、C11〜C14 はまとめる候補。C13・C14 の 404・413 は削除の確かめの表の C04 とも観点が並ぶ。
- C15 は `DeleteConfirmModal` の表の C06（分からない→「保存済みかもしれません」→送り直す）と同じ流れを保存の側で見る（部品 `MaybeSavedModal` が同じなら、どちらかは確かめの文言の違いだけ。まとめる候補）。C16 は `DeleteConfirmModal` の表の C07 と同じ観点（保存と削除で文が違う）。
- C21〜C23 は同じ OU（離れた後の答えで画面を移さない）の離れ方違い。`useScreenPresence` の表の C02〜C04（場所が変わる・別の画面・外す）と同じ判定を画面の流れで見る（同じ層）。一覧の画面の書き込みの表の C09（削除の答え）とも同じ観点。C22 と C23 はまとめる候補。
- C05 の長さの境は `formValidation` の表（値1つの検証）の C35（性質。最大ちょうどと1つ多い）と同じ判定を画面から見る（画面の側は送らないことの確かめ）。C02 の検証は同じ表の C16（小数の桁）・C01（必須）と同じ判定。
- C19 は `reconcileForm` の表の C06（編集できなくなった列の変更を捨てて知らせる）と同じ IN・OU の組を画面から見る（同じ層。画面の側は定義の変更の 409 から読み直す経路の確かめが加わる）。
- C08 の「変えた列だけを送る」は `formDiff` の表（日時以外）の C04・C12 と同じ判定を画面から見る。
- C20 は英語の文言だけを見るテスト（分岐は C08・C01 と同じ）。英語の文の固定としてしか価値が無く、消す候補。
- C18 は詳細の画面の表の C06（札が無ければ一覧へ）と同じ観点を更新の画面で見る（画面ごとに必要）。

---

### 作成・更新の画面（`BusinessDataFormPage`、参照の項目）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面と列]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成・参照の見本の列（使える選択・使えるルックアップ・権限なしで NULL 不可・入力できない） | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 更新・参照の見本の列 |  | ◯ |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 作成・定義の読みが 503 |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 更新・候補が多くて入力不可のルックアップ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 作成・NULL 不可で必須なしの参照の選択と NULL 不可の文字の列 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-1.6 | └ 作成・NULL 不可で必須なしのルックアップ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作・応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 開くだけ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ 開いて、必須の他の欄を入れて保存 |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-2.3 | └ 選択を変えて保存（200） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 選択を変えて保存し、409 参照先なし（選択の欄） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 選択を変えて保存し、409 参照先なし（入力不可の参照の欄、編集できず NULL 不可） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ 選択を変えて保存し、400 必須（入力不可の参照の欄） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ 選択を変えて保存し、503 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.8 | └ 保存済みのラベルを読み、ピッカーで選び直して保存 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.9 | └ ラベルの読みが 403 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.10 | └ 選択を変えて保存し、409 定義の変更（読み直すと選択の参照が候補が多くて入力不可） |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.11 | └ 選択に入って何も選ばずに出る |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.12 | └ 選択で値を選んで保存 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[定義の読み]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 作成は CREATE、更新は UPDATE の用途で読む | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 定義の読みの失敗は問題の表示で、フォームを出さない |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[参照の欄]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 入力できない列は既存の読み取りの表示で、権限の説明を重ねない |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 作成で開いた直後は必須の入れられなさを説明で（誤りなし・alert なし） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 更新では入れられなさの文を出さず、権限の説明で保存済みの値 |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 保存済みのラベルを値で読み「ラベル (値)」、ピッカーで選び直すと新しい「ラベル (値)」 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.5 | └ ラベルを読めなければ値だけで alert なし |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.6 | └ 入力不可のルックアップは値だけ・readonly・理由の説明、「選ぶ…」なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.7 | └ 定義の変更で入力不可になった参照の入力を捨てて保存済みの値に戻し、知らせ、定義は UPDATE で2回読む |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.8 | └ NULL 不可の参照は必須の印と aria-required、選ばずに出ると必須の誤り |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.9 | └ NULL 不可のルックアップは必須の印と aria-required、クリアなし |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.10 | └ NULL 不可の文字の列は aria-required にしない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[保存]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 送らずにまとめにフォーカスし、入れられない旨・必須の旨をまとめと欄に |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  | ◯ |
| OU | OU-3.2 | └ 入力不可の参照は送らず、変えた選択だけを送る |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ サーバーの誤りを欄に結んでまとめに出し、フォーカス（参照先なしは選び直し、入力不可の参照は入れられない旨） |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 503 は「保存されていません」の知らせ |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 選んだ値だけを送る（ルックアップ・選択と文字） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-3.6 | └ 必須の誤りのまとめに NULL 不可の文字の列を入れない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし（開いた直後と保存の後） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataFormPage references#reads the definition with CREATE on the create screen and UPDATE on the update screen` [UI]
- C02: `BusinessDataFormPage references#shows a column that cannot be entered as the existing readonly display without the permission text (R-05)` [UI]
- C03: `BusinessDataFormPage references#shows the problem view and no form when the definition fails with 503 (D4)` [UI]
- C04: `BusinessDataFormPage references#shows the blocked required text as a helper on opening, then blocks the save and focuses the summary`（一連の流れのため1列。axe は2回） [UI]
- C05: `BusinessDataFormPage references#does not show the blocked text on the update screen and does not send readonly references` [UI]
- C06: `BusinessDataFormPage references#shows %s bound to the field`（REFERENCE_NOT_FOUND on the select） [UI]
- C07: 同上（NOT_EDITABLE_NOT_NULL on a readonly reference） [UI]
- C08: 同上（REQUIRED on a readonly reference） [UI]
- C09: `BusinessDataFormPage references#keeps the existing unsaved text for a 503 save` [UI]
- C10: `BusinessDataFormPage references#reads the stored lookup label, then picks and clears with the picker and sends the value`（一連の流れのため1列） [UI]
- C11: `BusinessDataFormPage references#shows the value alone when the label cannot be read` [UI]
- C12: `BusinessDataFormPage references#shows a readonly reference with the value alone and the reason (AC2.5.4)` [UI]
- C13: `BusinessDataFormPage references#discards the input of a reference that became readonly after the definition changed (D35)` [UI]
- C14: `BusinessDataFormPage NOT NULL references without the REQUIRED rule#binds REQUIRED to the select when it is left without a choice` [UI]
- C15: `BusinessDataFormPage NOT NULL references without the REQUIRED rule#does not send a create without a choice and focuses the summary` [UI]
- C16: `BusinessDataFormPage NOT NULL references without the REQUIRED rule#sends the chosen value and keeps the old behavior of a NOT NULL column that is not a reference` [UI]
- C17: `BusinessDataFormPage NOT NULL references without the REQUIRED rule#does not send a create without a picked lookup value and focuses the summary` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 は前の表の C10（503 で「保存されていません」の知らせ）と同じ IN・OU の組（同じ層・同じ画面。参照の列があるかだけが違う） → 消す候補。
- C07 と C08 は同じ OU（入力不可の参照の欄に入れられない旨）の誤りの理由違いで、`problemMessage` の表（項目の誤りの文言のキー）の C04・C05 と同じ選び方を画面から見る → まとめる候補。
- C15 と C17 は選択とルックアップで同じ OU（送らずにまとめに必須）を見る。`formValidation` の表（フォーム全体の検証）の C12・C16 と同じ判定を画面から見る（同じ層）→ まとめる候補。
- C11 は `useReferenceLabels` の表の C03・C09（403 のラベルは null）を、C12 は `ReadonlyReferenceField` の表の C01・C03 を、C14 は `ReferenceSelectField` の表の C11 を画面から見る。
- C13 は `reconcileForm` の表の C08 と同じ組を画面から見る（同じ層。画面の側は定義の変更の 409 から読み直す経路の確かめ）。前の表の C19 とも同じ経路（列の入力可否か参照の状態かの違い）。
- C02 は `ReferenceColumnField` の表の C02 と同じ表示を画面から見る。
- C01 は `useTableDefinition` の表の C09 と、`businessDataApi` の読み取りの表の C15・C16 と同じ観点（用途付きの読み）。
- C04 の axe は1つの画面に2回（開いた直後・保存の後）で、前の表の C07 と合わせて入力の画面に3件以上ある（後の表も参照）。まとめる候補。

---

### 作成・更新の画面（`BusinessDataFormPage`、日時の欄）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面と表示のタイムゾーン]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成・東の帯 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 更新・東の帯・冬の今の時刻 |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 作成・読み込み中 |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 作成・読み込みの失敗（もう一度読むと東の帯） |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 更新・開いた後に帯を西に切り替える |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ 更新・西の帯（保存済みの時点が重なる時刻） |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ 作成・西の帯 |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-2 | **[入力・操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 時点と日時を入れて保存 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 時点と日時を変えて保存（変換を数える） |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 開くだけ |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.4 | └ 「もう一度読み込む」を押す |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.5 | └ 時点を変えて保存 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.6 | └ 時点の欄に入って出て、名前だけを変えて保存 |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.7 | └ 飛ぶ時刻を入れて欄を出て、保存 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.8 | └ 重なる時刻を入れて欄を出て、選ばずに保存、まとめから選択へ移り後を選んで保存 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.9 | └ 重なる時刻で後を選び、書き換え、同じ時刻を入れ直す |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[欄]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 文字の欄（datetime-local を使わない）で帯と時差の案内、UTC の案内なし | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 読み込み中の見出しで欄を出さない |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 失敗では欄も保存も出さず、読み直すと案内付きの欄を出し、失敗の帯を消す |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 開いたときの帯を保ち、切り替えても値と案内を変えない |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 保存済みの重なる時刻を壁時計で出し、欄を出ても2択を出さない |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 書き換えると選択を消し、入れ直すと選ばれていない2択 |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[送る本文]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 時点は UTC、日時は T を入れて送る | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 変えた日時の欄ごとに1回だけ変換する |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 開いたときの帯で変換して送る |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 変えていない日時は送らない（名前だけ） |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ 選んだ方の時点で送る |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[誤り]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 欄を出ると飛ぶ時刻の誤り（帯の名前付き）を欄に結び、保存でまとめに出して送らない |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ 重なる時刻は誤りにせず2択を出し、選ばずに保存するとまとめに選ぶよう促して送らない、まとめから選択にフォーカス |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  | ◯ |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `BusinessDataFormPage date and time fields#creates with an instant in UTC and a local date time with T, using text inputs and hints` [UI]
- C02: `BusinessDataFormPage date and time fields#converts each changed date time field once when save is pressed (NFR2.1.4)` [UI]
- C03: `BusinessDataFormPage date and time fields#does not open the form while the zone is loading` [UI]
- C04: `BusinessDataFormPage date and time fields#does not open the form while the zone failed and opens it after a successful reload (Q1: A)`（一連の流れのため1列） [UI]
- C05: `BusinessDataFormPage date and time fields#keeps the zone fixed while the form is open even if the display time zone changes (D12)` [UI]
- C06: `BusinessDataFormPage date and time fields#does not send unchanged date times, nor ask about an unchanged overlapping time (D22・D35)` [UI]
- C07: `BusinessDataFormPage date and time fields#shows a skipped time error when leaving the field and does not save it` [UI]
- C08: `BusinessDataFormPage date and time fields#asks which time an overlapping time means, blocks the save until chosen and sends the choice`（一連の流れのため1列） [UI]
- C09: `BusinessDataFormPage date and time fields#clears the overlap choice when the text is changed again (D21)`（一連の流れのため1列） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C02 は同じ OU（時点は UTC・日時は T）を作成と更新で見る（C02 の固有の価値は変換の回数）。C02 の変換の回数は `formDiff` の表（日時の欄）の C11 と同じ組（同じ層）。
- C05 は `reconcileForm` の表の C01・C04（開いたときの帯を固定し、作り直しでも使い続ける）を画面から見る。C06 は `formDiff` の表（日時の欄）の C03 と同じ組を画面から見る（同じ層）。
- C07・C08 の飛ぶ時刻・重なる時刻は `validateForm` の表の C05・C06、`formDiff` の表（日時の欄）の C05〜C07、`resolveDateTimeInput` の表の C18〜C23、`DateTimeField` の表の C08〜C11 と同じ判定を画面から見る（同じ判定を5つの表で見ている）。画面の側は「欄を出たときに出す」「まとめから選択へ移る」の確かめとして残るが、判定そのものの確かめは `resolveDateTimeInput` の側に集めてよい。
- C09 は `SearchPanel` の表の C09（書き換えると2択が消える）と同じ振る舞いを入力の画面で見る（`DateTimeField` を共有していれば、どちらかはまとめる候補）。
- C03・C04 は一覧の画面の表の C18・C19、詳細の画面の表の C03・C04 と同じ観点を入力の画面で見る（画面ごとに必要）。
- アクセシビリティの確かめは入力の画面全体で、作成の表の C07・参照の表の C04（2回）・この表の C04・C08 の計5回ある（画面ごとに1件の決まりを超える）。状態ごとの確かめとして価値はあるが、まとめる候補。

---
