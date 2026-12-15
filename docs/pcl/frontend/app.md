# アプリの土台（app）のテストの PCL

`frontend/src/app/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数のテストも、画面の側のテストとして `[UI]` にします）。

## 対象のテストのファイル

パスは `frontend/src/app/` からの相対です。層の印は、fast-check の性質ベースのテストを含むファイルに `[Prop]` を足しています。

| ファイル | 層 |
|---|---|
| `App.test.tsx` | [UI] |
| `layout/StandaloneLayout.test.tsx` | [UI] |
| `layout/LoginLayout.test.tsx` | [UI] |
| `layout/ShellLayout.test.tsx` | [UI] |
| `i18n/I18nProvider.test.tsx` | [UI] |
| `i18n/messages.test.ts` | [UI] |
| `i18n/resolveLanguage.test.ts` | [UI]・[Prop] |
| `login-handoff/loginHandoff.test.ts` | [UI] |
| `registry/loadRegistrations.test.ts` | [UI] |
| `registry/validateRegistrations.test.ts` | [UI]・[Prop] |
| `registry/allowedNavIcons.test.ts` | [UI] |
| `registry/realRegistrations.test.ts` | [UI] |
| `routing/decideRoute.test.ts` | [UI] |
| `routing/AppRouter.test.tsx` | [UI] |
| `routing/DataRouterBlocker.test.tsx` | [UI] |
| `pages/NotFoundPage.test.tsx` | [UI] |
| `pages/HomePage.test.tsx` | [UI] |
| `pages/HomeCard.test.tsx` | [UI] |
| `pages/HomeCardList.test.tsx` | [UI] |
| `pages/homeCards.test.ts` | [UI] |
| `pages/homeCards.property.test.ts` | [Prop] |
| `admin-forbidden/forbiddenHeading.test.ts` | [UI]・[Prop] |
| `admin-forbidden/AdminForbiddenView.test.tsx` | [UI] |
| `admin-forbidden/AdminForbiddenProvider.test.tsx` | [UI] |
| `login-state/loginScope.test.ts` | [UI] |
| `login-state/LoginStateGate.test.tsx` | [UI] |
| `work-role/workRoleApi.test.ts` | [UI] |
| `work-role/WorkRoleProvider.test.tsx` | [UI] |
| `work-role/WorkRoleSwitcher.test.tsx` | [UI] |
| `navigation/navIcon.test.ts` | [UI] |
| `navigation/navIcon.property.test.ts` | [Prop] |
| `navigation/navDestination.test.ts` | [UI] |
| `navigation/navDestination.property.test.ts` | [Prop] |
| `navigation/navigationItems.test.ts` | [UI] |
| `navigation/tablePlaceholderPath.test.ts` | [UI]・[Prop] |
| `navigation/navExpansion.test.ts` | [UI] |
| `navigation/useReloadTriggers.test.tsx` | [UI] |
| `navigation/navigationApi.test.ts` | [UI] |
| `navigation/BusinessNavigationProvider.test.tsx` | [UI] |
| `navigation/buildNavSections.test.ts` | [UI] |
| `navigation/buildNavSections.property.test.ts` | [Prop] |
| `display-settings/colorScheme.test.ts` | [UI] |
| `display-settings/browserTimeZone.test.ts` | [UI] |
| `display-settings/decideDisplayTimeZone.test.ts` | [UI]・[Prop] |
| `display-settings/displayTimeZoneApi.test.ts` | [UI] |
| `display-settings/appearanceLoad.test.ts` | [UI] |
| `display-settings/browserStorage.test.ts` | [UI] |
| `display-settings/displaySettingsStore.test.ts` | [UI] |
| `display-settings/resolveDisplaySettings.test.ts` | [UI]・[Prop] |
| `display-settings/DisplayTime.test.tsx` | [UI] |
| `display-settings/DisplayTimeZoneProvider.test.tsx` | [UI] |
| `display-settings/DisplaySettingsProvider.test.tsx` | [UI] |

`testing/` の下（テストの部品）は表にしていません。`resolveDisplaySettings.test.ts` は5つの関数を確かめるため、関数ごとに表を分けました。

## 表の目次

1. アプリの起動（`App`）（6 列）
2. 単独のレイアウト（`StandaloneLayout`）（3 列）
3. ログインのレイアウト（`LoginLayout`）（8 列）
4. 文言の提供（`I18nProvider`）（7 列）
5. 土台の文言（`messages`・`createI18n`）（6 列）
6. ブラウザの言語の選び方（`resolveLanguage`）（11 列）
7. ログインの画面への受け渡し（`loginHandoff`）（6 列）
8. 登録のファイルの読み込み（`loadRegistrations`）（4 列）
9. 登録の検査（`validateRegistrations`）（基本）（9 列）
10. 登録の検査（`validateRegistrations`）（利用者のメニューの項目）（12 列）
11. 登録の検査（`validateRegistrations`）（サイドバーの区画とアイコン）（7 列）
12. 業務のメニューの許すアイコンの一覧（`allowedNavIcons`）（3 列）
13. 実際に読み込まれる登録（`realRegistrations`）（3 列）
14. 道の振り分け（`decideRoute`・`AppRouter`・data router）（ログインしていない）（12 列）
15. 道の振り分け（`decideRoute`・`AppRouter`・data router）（ログイン済み）（17 列）
16. `AppRouter`（管理の権限が無いとき・ログアウトの印）（5 列）
17. 画面の入口の data router と未保存の変更の見張り（`DataRouterBlocker`）（4 列）
18. 見つからない画面（`NotFoundPage`）（4 列）
19. ホームの画面（`HomePage`）（見出し・案内）（12 列）
20. ホームの画面（`HomePage`）（入口のカード）（9 列）
21. ホームのカードを作る関数（`buildHomeCards`）（21 列）
22. アプリの中の道の判定（`isInAppPath`）（6 列）
23. ホームのカード1枚（`HomeCard`）（3 列）
24. ホームのカードの並び（`HomeCardList`）（3 列）
25. 権限が無い表示の見出しの鍵（`forbiddenHeadingKey`）（6 列）
26. 権限が無いときの表示（`AdminForbiddenView`）（7 列）
27. 権限が無い URL の提供（`AdminForbiddenProvider`）（16 列）
28. ログインの範囲の知らせ（`loginScope`）（3 列）
29. ログインの状態の門（`LoginStateGate`・`normalizeLoginState`）（10 列）
30. ログアウトの口（`useLogout`・`useClearLogoutIntent`）（7 列）
31. 作業ロールの API（`getWorkRole`・`switchWorkRole`・`parseWorkRole`）（13 列）
32. 作業ロールの状態（`WorkRoleProvider`）（18 列）
33. トップバーの作業ロールの切り替え（`WorkRoleSwitcher`）（13 列）
34. 業務の項目のアイコンの決め方（`resolveItemIcon`）（17 列）
35. カードの移り先の道（`firstNavigablePath`）（9 列）
36. サイドバーの管理の項目と利用者のメニュー（`navigationItems`）（7 列）
37. 業務データの道の組み立てと読み取り（`tablePlaceholderPath`）（13 列）
38. 開閉の状態の保存と照らし合わせ（`navExpansion`）（12 列）
39. 読み直しのきっかけ（`useReloadTriggers`）（8 列）
40. 業務のメニューの API（`getNavigation`・`parseNavigation`）（14 列）
41. 業務のメニューの状態（`BusinessNavigationProvider`）（10 列）
42. サイドバーの区画（`buildNavSections`）（区画と項目）（19 列）
43. サイドバーの区画（`buildNavSections`）（今の項目）（18 列）
44. サイドバーの区画（`buildNavSections`）（項目を押したとき）（7 列）
45. OS の配色の購読（`colorScheme`）（5 列）
46. ブラウザのタイムゾーン（`readBrowserTimeZone`）（4 列）
47. 表示のタイムゾーンの決め方（`decideDisplayTimeZone`）（7 列）
48. 表示のタイムゾーンの API（`fetchDisplayTimeZone`）（14 列）
49. 見た目の設定の読み取り（`appearanceLoad`）（9 列）
50. ブラウザの保存（`browserStorage`）（10 列）
51. 表示の設定の置き場（`displaySettingsStore`）（19 列）
52. 保存の値の読み取り（`parseStoredDisplaySettings`）（6 列）
53. テーマの解き方（`resolveTheme`）（3 列）
54. ログインの状態の表示の設定の確かめ（`validateUserDisplaySettings`）（2 列）
55. 画面の設定の決め方（`decideScreenSettings`）（10 列）
56. 見た目の設定の読み取りの形の確かめ（`parseAppearance`）（6 列）
57. 時刻の表示（`DisplayTime`・`TimeValue`・`useDisplayTimeText`）（14 列）
58. 表示のタイムゾーンの誤りの帯（`DisplayTimeZoneErrorBar`）（4 列）
59. 表示のタイムゾーンの提供（`DisplayTimeZoneProvider`）（16 列）
60. 表示の設定の土台（`DisplaySettingsProvider`）（描く前の待ちと見た目の設定）（6 列）
61. 表示の設定の土台（`DisplaySettingsProvider`）（ログインの前後）（6 列）
62. 表示の設定の土台（`DisplaySettingsProvider`）（契約 C9 の関数）（8 列）
63. 表示の設定の土台（`DisplaySettingsProvider`）（自分のプロフィールの反映 `useApplyOwnProfile`）（8 列）
64. アプリのシェル（`ShellLayout`）（ロゴ・サイドバー・利用者のメニュー）（20 列）
65. アプリのシェル（`ShellLayout`）（管理の権限が無いとき）（5 列）
66. アプリのシェル（`ShellLayout`）（業務のメニュー）（28 列）
67. アプリのシェル（`ShellLayout`）（作業ロールの切り替えの置き場）（4 列）

## 重複候補の要約

- 全体で 67 枚の表・623 列（重複を消す前は 634 列）。変換メモの「重複候補」の指摘は約 136 件（同じ層の重なり、層をまたぐ重なり、例と性質ベースの重なりを含む）。うち「消す候補」と書いたものは約 20 件で、残りは「まとめる候補」または層の違いで価値ありとしたもの。
- 重複を消した結果（段3）: 列を丸ごと消したものが 12 列（下の 1〜4・6〜9、5 の C03・C04、`tablePlaceholderPath` の C01、何も確かめていなかった `DisplayTime` の C14）、列の中の一部の確かめを消したものが 4 か所（`messages` の C04、`realRegistrations` の C01、`LoginLayout` の C02、`DisplayTime` の C04）。英語だけの辞書の引き（10 など）は段4で扱うため残した。
- いちばんはっきりした重複（同じ層・同じ入力・同じ結果）:
  1. `navigation/navIcon.test.ts` の `resolveItemIcon#step 2: uses table or view by the kind, even for an item that has children`（VIEW）と `#treats an icon of list as unspecified (D13)`。入力（list・VIEW・移れる）も結果（view）も同じ。→ 消した（後者）。
  2. `routing/decideRoute.test.ts` の `decideRoute#sends logged-out users to the registered login screen`（ADMIN の画面）と `#still sends logged-out users opening an ADMIN screen to the login screen`（ログインの画面あり）。同じ値の同じ呼び出し。→ 消した（前者の ADMIN の画面の確かめ）。
  3. `routing/decideRoute.test.ts` の `decideRoute#shows the forbidden view to logged-in non-admins opening an ADMIN screen and shows it to admins`（管理者でない）と `#shows not found for the abolished /admin path to a member and an administrator alike (U5 D24)` の3つ目の確かめ。違いは判定に効かないログインの画面の登録の有無だけ。→ 消した（後者の3つ目の確かめ）。
  4. `admin-forbidden/forbiddenHeading.test.ts` の `forbiddenHeadingKey#returns the label key of the sidebar item registered for the URL` と `#finds ADMIN items whatever the login state is`。関数はログインの状態を受け取らず、2つは同じ形の確かめ。→ 消した（後者）。
  5. `display-settings/resolveDisplaySettings.test.ts` の `resolveTheme#resolves system with the OS color scheme and keeps light and dark as they are` の4つの例と `#always gives light or dark (property)`。性質ベースが入力のすべての組（6通り）を網羅する。→ light・dark の2つの例だけ消した。性質ベースは system のときに OS の配色に合うかを見ないため、system の2つの例は残した。
  6. `registry/validateRegistrations.test.ts` の `#accepts the sidebar items registered today in the ADMIN section, each with its own icon` と `registry/realRegistrations.test.ts` の `#gives each administration item its own allowed icon (D11)`。後者が前者を含む。→ 消した（前者）。
  7. `work-role/WorkRoleSwitcher.test.tsx` の `WorkRoleSwitcher with a switch guard (D25a)#switches when the guard allows it` と `work-role/WorkRoleProvider.test.tsx` の `WorkRoleProvider switch guard (D25a)#switches when the guard leaves`（部品の側の価値は配線だけで、同じ部品の `#switches with the keyboard…` がより広く確かめる）。→ 消した（前者）。
  8. `display-settings/displaySettingsStore.test.ts` の `#binds saved preferences to the login state, saves them and drops stale ones`（古い結び付きを捨てる）と `applyOwnProfileFor (U4)#is dropped on the next login state so that the server values come back`。同じ `discardStaleBindings` の同じ結果。→ 消した（後者）。
  9. `login-state/LoginStateGate.test.tsx` の `#passes the state of the provider to its children` と `#keeps a provider without display settings working as before`（`normalizeLoginState` の直の呼び出し）。→ 消した（後者）。
  10. `i18n/I18nProvider.test.tsx` の `#has the display theme and font size texts in both languages`。名前と違い英語の1キーを引くだけで、`#shows English text for the English language` と同じ形（英語だけの辞書の引き）。→ 段4で扱うため残した。→ 段4: `I18nProvider#shows %s` の it.each の1行にまとめ、名前を中身に合わせた（`the display theme text in English`）。
- 段4（重複をまとめる）の結果（まとめた・残したの理由は各表の変換メモに書いた）:
  - 消した列は無い。テストの件数は 489 のまま（`it.each` の1行を1件と数える）。
  - まとめた: アクセシビリティの確かめ（`ShellLayout` の5件、`HomePage` の3件）を部品ごとに1つの it.each に、`I18nProvider` の辞書を引く3件を1つの it.each にした。
  - 描く準備・補助の写しをまとめた（確かめは変えない）: `StandaloneLayout` の3つの it の描画（→ `renderLayout`）、`HomePage` の2つの `renderHome`（→ ファイルの先頭の1つと `renderCards`）、`ShellLayout` の業務のメニューのない描画の8か所（→ `renderPlainShell`）、`ShellLayout`・`AppRouter` の中の `switchableProvider` の写し（→ `src/app/testing/frameTestSupport.tsx` の `switchableProvider`）。
  - 残した（まとめない）候補: 各表の変換メモの 63 か所（まとめた: 5 か所）。多くは、別の層・別の関数の表との重なり、性質ベースの例の列、列を減らす案（段4 で消すもの（依頼で個別に挙げたもの）ではない）。
- アクセシビリティの確かめが部品ごとに1件を超えるもの（決まりで必要なため「まとめる候補」）: `ShellLayout`（6件）、`HomePage`（3件）、`DisplayTime`（1つの it で3つの状態）、`WorkRoleSwitcher`（1つの it で2回）。→ 段4: `ShellLayout` は5件を1つの it.each の5行に（今のページの印の流れの途中の1件は残した）、`HomePage` は3件を1つの it.each の3行にまとめた。`DisplayTime`・`WorkRoleSwitcher` は既に1つの it にまとまっているため残した。
- 英語だけの辞書の引き（まとめる候補）: `I18nProvider`・`messages` の英語の値の確かめと、部品ごとの英語の確かめ（`NotFoundPage`・`AdminForbiddenView`・`LoginLayout`・`HomePage`・`WorkRoleSwitcher`・`DisplayTime`・`ShellLayout` の7か所）。ja・en のキーの一致は `messages#has the same set of keys in Japanese and English` が守る。→ 段4: `I18nProvider` の英語・日本語・表示のテーマの3件を1つの it.each にまとめた。`messages` と7つの部品は、ファイルに英語だけの確かめが1件しか無い（`HomePage` は2件だが、描く準備（ホームだけ・作業ロールとカード）と確かめる要素が違う）ため、同じファイルの中でまとめる相手が無く残した。
- 層をまたぐ重なりが多い対象: 道の振り分け（`decideRoute`・`AppRouter`・data router）、表示の設定（`decideScreenSettings`・`displaySettingsStore`・`DisplaySettingsProvider`）、見た目の設定（`parseAppearance`・`appearanceLoad`・`DisplaySettingsProvider`）、サイドバー（`buildNavSections`・`ShellLayout`）。下の層の表で網羅し、上の層は配線の確かめに絞る候補。
- 主な要確認: `WorkRoleSwitcher` と `ShellLayout` の body の axe が規則を絞り `color-contrast` などを外している点と `project.md` の Forbidden の関係。`buildNavSections` の性質7が詳細・作成・更新の道で例のテストと食い違いうる点。`DisplayTime#reads as plain render without a provider placed by the test helper` が対象を描かない点。名前と確かめの食い違い（`AppRouter`・`HomePage`・`DisplayTimeZoneProvider`・`WorkRoleSwitcher`・`ShellLayout` など）。

## 表

## 起動・レイアウト・文言

### アプリの起動（`App`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[登録のファイル]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録が空（U1 だけ） | ◯ |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 2つのファイルが同じ featureId・同じ道を登録 |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ `registration` を出さないファイルがある |  |  | ◯ |  | ◯ |  |
| IN | IN-1.4 | └ 公開の道・文言・ログインの状態の提供を持つ正しい登録 |  |  |  | ◯ |  |  |
| IN | IN-2 | **[表示の設定]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ ブラウザに英語・dark を保存済み |  |  |  |  | ◯ |  |
| OU | OU-1 | **[描画]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ ログインのレイアウトだけを出し、シェルは出さない | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 起動の誤りの画面を出し、ログインのレイアウトを出さない |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 誤りの一覧に重複した道と featureId の重複を書く |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 誤りの一覧に壊れたファイルの道を書く |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ 登録の画面がデザインシステムの提供（toast）を受けて描画される |  |  |  | ◯ |  |  |
| OU | OU-1.6 | └ 起動の誤りの画面が英語の文言・`lang="en"`・`data-theme="dark"` |  |  |  |  | ◯ |  |
| OU | OU-2 | **[アクセシビリティ]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ axe の違反なし |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `App#starts with U1 alone and shows only the login layout` [UI]
- C02: `App#stops starting and names the problem when registrations are duplicated` [UI]
- C03: `App#stops starting when a registration file has no registration export` [UI]
- C04: `App#wires the design system providers and feature registrations` [UI]
- C05: `App#applies the display settings to the startup error page as well` [UI]
- C06: `App#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C03 の登録の検査は「登録の検査（`validateRegistrations`・`loadRegistrations`）」の表と同じ入力の組を App の描画の層で確かめる。App の側は起動の誤りの画面への配線を見るため価値あり（まとめる候補にもしない）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C03 と C05 は同じ入力（壊れたファイル）で、C05 は表示の設定の反映だけを足す。OU が重ならないため重複ではない。

### 単独のレイアウト（`StandaloneLayout`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[子]** |  |  |  |
| IN | IN-1.1 | └ 見出しを1つ子に持つ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[描画]** |  |  |  |
| OU | OU-1.1 | └ 子が main のランドマークの中にある | ◯ |  |  |
| OU | OU-1.2 | └ navigation・banner・シェルを出さない |  | ◯ |  |
| OU | OU-1.3 | └ axe の違反なし |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `StandaloneLayout#shows its children in the main landmark` [UI]
- C02: `StandaloneLayout#has no sidebar or topbar` [UI]
- C03: `StandaloneLayout#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 3つの it が同じ描画の準備を繰り返す（準備のまとめる候補。条件の重複ではない）。→ まとめた: 描く準備をファイルの中の補助 `renderLayout` にした（3つの it と確かめは変えない）。
- `LoginLayout#has no accessibility violations` が `StandaloneLayout` で包んで axe を流すため、この表の C03 と検査の範囲が一部重なる。部品ごとに1件の決まりのため、まとめる候補にとどめる。→ 残した（まとめない）: 別の部品（`LoginLayout`）の検査で、どちらも部品ごとに1件。

### ログインのレイアウト（`LoginLayout`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ブラウザの言語]** |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 既定（日本語） | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 英語 |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[渡すもの]** |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 子も右上も無い | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ 子に入力欄を渡す |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 右上に部品を渡す |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ `StandaloneLayout` で包む |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[見出し・名前]** |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ アプリの名前と日本語の見出し | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 名前の直前に飾りのアイコン（`aria-hidden`、img の役割なし） |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 英語の見出し |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[本体・右上]** |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 渡した入力欄が本体の中にある |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 本体が空で、自前の入力欄・ボタンが無い |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 渡した部品が右上の枠の中にある |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.4 | └ 右上の枠を出さない |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `LoginLayout#shows the application name and the Japanese heading` [UI]
- C02: `LoginLayout#puts a decorative icon right before the application name and hides it from assistive technology` [UI] — 名前の文字の確かめは消した（C01 が確かめる）
- C03: `LoginLayout#shows the English heading for an English browser` [UI]
- C04: `LoginLayout#places the inputs given by U2 in its body` [UI]
- C05: `LoginLayout#has no inputs or buttons of its own and renders without children` [UI]
- C06: `LoginLayout#places what is given at the top right, and nothing when nothing is given`（渡したとき） [UI]
- C07: 同上（渡さないとき） [UI] — 1つの it の2つの入力を列に分けた
- C08: `LoginLayout#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02 の名前の文字の確かめ（`toHaveTextContent` の1行。残す側は C01）。C02 はアイコンが名前の直前にあることと支援技術から隠すことだけを確かめる。
- C03 は英語の見出しを1つ引くだけの確かめ。言語の切り替えは `I18nProvider` の表で確かめるため、英語の見出しの文言の確かめとしては薄い（まとめる候補）。 → 残した（まとめない）: ファイルに英語だけの確かめが1件しか無く、同じファイルにまとめる相手が無い（ファイルをまたいではまとめない）。
- C05 と C07 は同じ入力（何も渡さない）で、OU が別（本体が空・右上が無い）。1つの it にまとめられる（まとめる候補）。 → 残した（まとめない）: 確かめる OU が違う2つの it で、1つにするとケースの数が減る。

### 文言の提供（`I18nProvider`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ en | ◯ |  |  | ◯ |  | ◯ |  |
| IN | IN-1.2 | └ ja |  | ◯ |  |  | ◯ |  | ◯ |
| IN | IN-1.3 | └ ja から en へ描画し直す |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[引くキー・前提]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 土台の文言のキー（ホームの見出し・見つからない画面の見出し） | ◯ | ◯ | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ 機能の文言のキー |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 表示の設定のテーマのキー |  |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ 文書の `lang` が ja |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[文言]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 英語の文言と言語 en を返す | ◯ |  |  |  |  | ◯ |  |
| OU | OU-1.2 | └ 日本語の文言と言語 ja を返す |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 同じ描画の中で英語に切り替わる |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ 機能の文言を引ける |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[副作用]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 文書の `lang` を変えない |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ axe の違反なし |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `I18nProvider#shows %s`（English text for the English language） [UI] — 段4で C02・C06 と it.each の3行にした
- C02: 同上（Japanese text for the Japanese language） [UI]
- C03: `I18nProvider#switches the text in the same render when the language changes` [UI] — 切り替えの前後の流れを1列にした
- C04: `I18nProvider#does not change the lang attribute of the document by itself` [UI]
- C05: `I18nProvider#looks up feature messages by key` [UI]
- C06: 同上（the display theme text in English） [UI] — 段4で名前を中身に合わせ、言語 en を返すことの確かめも足した（元は `#has the display theme and font size texts in both languages`）
- C07: `I18nProvider#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 は英語の1キーを引くだけで、C01 と同じ IN・OU の形（en・土台の文言のキー → 英語の文言）。両方の言語にキーがあることは `messages#has the same set of keys in Japanese and English` と `has no empty text` が確かめるため、C06 は消す候補（英語だけの辞書の引き）。→ まとめた: C01・C02・C06 を `I18nProvider#shows %s` の it.each の3行（言語・キー・文言だけが違う）にした。
- 重複候補: C05 は `messages#resolves flat keys containing dots and feature messages in both languages` と同じ組（機能の文言の ja を引く）。Provider の側は React の文脈を通す価値があるため、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C03 の後半（en で見つからない画面の見出し）は `messages` の表の C05 の最後の確かめと同じ辞書の引き。
- C06 の名前と中身が食い違っていた（font size の文言を確かめていない）。→ 段4で名前を中身に合わせて直した（`shows the display theme text in English`）。

### 土台の文言（`messages`・`createI18n`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ ja・en の辞書の全体 | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ U1 の画面が使うキーの一覧 |  |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 管理の権限が無い画面のキー |  |  |  | ◯ |  |  |
| IN | IN-1.4 | └ ドットを含む機能の文言のキーを ja・en で引く |  |  |  |  | ◯ |  |
| IN | IN-1.5 | └ 土台のキーと重なる機能の文言を登録 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ ja と en のキーの組が一致 | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 空の文言が無い | ◯ | ◯ |  |  |  |  |
| OU | OU-1.3 | └ キーがすべて土台のキーにある |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ ja・en のそれぞれで期待の文言を引ける |  |  |  | ◯ | ◯ |  |
| OU | OU-1.5 | └ 重なったキーの名前を含む例外 |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `messages#has the same set of keys in Japanese and English` [UI]
- C02: `messages#has no empty text` [UI]
- C03: `messages#contains the keys the U1 screens need` [UI]
- C04: `messages#contains the admin forbidden view texts in Japanese and English` [UI] — 3つの鍵の空でない確かめは消した（C02 が全キーで確かめる）
- C05: `messages#resolves flat keys containing dots and feature messages in both languages` [UI]
- C06: `messages#rejects feature message keys that collide with the base messages` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04 の3つの鍵の空でない確かめ（for の繰り返し。残す側は C02）。鍵があることは辞書の型（`ja` の鍵・`Record<MessageKey, string>`）で型の検査が守る。C04 は文言の値の確かめだけを残す。
- C06 は `validateRegistrations` を呼ぶが、土台の文言との重なりを確かめる列は `validateRegistrations` の表には無い（この表だけ）。置き場としては `validateRegistrations.test.ts` へ移す候補（重複ではない）。
- C04 の `createI18n('en').t('adminForbidden.homeLink')` は英語だけの辞書の引き。`AdminForbiddenView#shows the English texts for an English browser` と重なる（英語だけの辞書の引きは段4で扱うため、今回は残した）。

### ブラウザの言語の選び方（`resolveLanguage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ブラウザの言語の一覧]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ en-US | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ja-JP |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 対応外・en・ja の順 |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 対応外・ja・en の順 |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 対応外だけ |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.6 | └ 空 |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.7 | └ 空の文字と `-` |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.8 | └ 大文字の混じった英語 |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.9 | └ 大文字の混じった日本語 |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.10 | └ 頭の文字だけが同じ言語（jam・eng） |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.11 | └ ランダム（候補の言語と任意の文字列の配列） |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ en | ◯ |   | ◯ |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.2 | └ ja |   | ◯ |   | ◯ |   |   |   |   | ◯ |   |   |
| OU | OU-1.3 | └ ja（既定に戻る） |   |   |   |   | ◯ | ◯ | ◯ |   |   | ◯ |   |
| OU | OU-1.4 | └ 必ず ja か en で、最初に当たる項目の言語（無ければ ja） |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `resolveLanguage#returns English for en-US` [UI]
- C02: `resolveLanguage#returns Japanese for ja-JP` [UI]
- C03: `resolveLanguage#uses the first supported language in preference order`（en が先） [UI]
- C04: 同上（ja が先） [UI]
- C05〜C07: `resolveLanguage#falls back to Japanese when nothing matches or the list is empty`（対応外・空・空の文字） [UI]
- C08: `resolveLanguage#ignores letter case`（英語） [UI]
- C09: 同上（日本語） [UI]
- C10: `resolveLanguage#does not treat languages that only start with the same letters as a match` [UI]
- C11: `resolveLanguage#always returns ja or en and picks the first matching entry for any list` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C09 は C11（性質ベース）に含まれる（C11 の候補に en-US・ja-JP・fr などが入っている）。性質ベースは決まりで必要なため、例の側をまとめる候補。C10（頭の文字だけ同じ）は C11 の参照の実装（`-` で区切った先頭）と同じ規則で、ランダムな文字列では出にくいため残す。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C01・C02 は C03・C04・C08・C09 と同じ OU で、入力の分類（単独の言語）が違う。
- `decideScreenSettings` の表の C02（英語のブラウザ → en）と `DisplaySettingsProvider` の表（ログインの前後）の C02 が、この関数を使う側で同じ入力を確かめる。

### ログインの画面への受け渡し（`loginHandoff`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[前の操作]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ 受け渡しをしていない | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ メールアドレスを受け渡した |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ 受け渡しの後に1回読んだ |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 受け渡しの後に消した |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ 受け渡しの後に初期化した |  |  |  |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ 読むと null | ◯ |  |  | ◯ | ◯ |  |
| OU | OU-1.2 | └ 読むと受け渡したメールアドレス |  | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ URL と localStorage・sessionStorage にメールアドレスが無い |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `loginHandoff#has nothing before a hand-off` [UI]
- C02: `loginHandoff#reads the handed-off email address` [UI]
- C03: `loginHandoff#keeps the value when it is only read` [UI]
- C04: `loginHandoff#has nothing after it is cleared or reset`（消したとき） [UI]
- C05: 同上（初期化したとき） [UI]
- C06: `loginHandoff#puts the email address neither in the URL nor in the browser storage` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 は C02 の後に読みを1回足しただけで、C02 の OU を含む。C02 は C03 に含まれるため、まとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- C06 は個人に関する値を外に出さない確かめ（NFR2.1）で、決まりで必要。

## 機能の登録（registry）

### 登録のファイルの読み込み（`loadRegistrations`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[読み込んだモジュール]** |  |  |  |  |
| IN | IN-1.1 | └ 2つの正しい登録（読み込みの順が名前の順と逆） | ◯ |  |  |  |
| IN | IN-1.2 | └ 登録のファイルが無い |  | ◯ |  |  |
| IN | IN-1.3 | └ 正しい登録と、`registration` を出さず `default` だけ出すファイル |  |  | ◯ |  |
| IN | IN-1.4 | └ `registration` が文字列のファイルと、中身が null のファイル |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ 読み込みの順のままの登録の一覧 | ◯ |  |  |  |
| OU | OU-1.2 | └ 空の一覧 |  | ◯ |  |  |
| OU | OU-1.3 | └ `RegistrationError` で、ファイルの道を名指す |  |  | ◯ |  |
| OU | OU-1.4 | └ `RegistrationError` で、問題が2件 |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `loadRegistrations#turns loaded modules into registrations keeping the loaded order` [UI]
- C02: `loadRegistrations#returns an empty list when there are no registration files` [UI]
- C03: `loadRegistrations#fails and names the file without the registration export` [UI]
- C04: `loadRegistrations#fails when the export is not a registration object` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 は `App#stops starting when a registration file has no registration export`（App の表の C03）と同じ入力の形（`registration` を出さないファイル → ファイルの道を名指す）。App の側は起動の誤りの画面への配線を確かめるため、層の役割は別（まとめる候補にとどめる）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。

### 登録の検査（`validateRegistrations`）（基本）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[登録の一覧]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 空 | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 道・サイドバー・利用者のメニュー・文言のそろった正しい登録 |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 2つの機能が同じ道を持ち、ホームの道も重なる |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ featureId・サイドバーの id・利用者のメニューの id が重なる |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ ログインの状態の提供とログインの画面を2つの機能が持つ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ ログインの画面が STANDALONE・PUBLIC でない |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ サイドバーが未登録の道を指し、道が相対、featureId の形が違う |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 文言のキーが機能の名前で始まらず、片方の言語だけのキーがある |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.9 | └ ランダムな道の一覧に、重なる道を1つ足す（足さない組も） |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 問題なし | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 重なる道と持ち主の機能・ホームの道を名指す |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ featureId・サイドバーの id・利用者のメニューの id の重複の3件 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 提供が2つ以上・ログインの画面が2つ以上（機能を名指す） |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.5 | └ STANDALONE・PUBLIC にするよう求める |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ 未登録の道・`/` で始める・featureId の形の3件 |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ 名前の接頭辞・両方の言語の2件 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1.8 | └ 重なりがあれば必ず `RegistrationError`、無ければ通る |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `validateRegistrations#accepts valid registrations and an empty list`（空） [UI]
- C02: 同上（正しい登録） [UI] — 1つの it の2つの入力を列に分けた
- C03: `validateRegistrations#rejects duplicate screen URLs including the home URL and names the owners` [UI]
- C04: `validateRegistrations#rejects duplicate item ids and feature ids` [UI] — 3つの重なりを1つの入力にまとめて渡すため1列
- C05: `validateRegistrations#rejects two login state providers and two login screens` [UI]
- C06: `validateRegistrations#rejects a login screen that is not STANDALONE and PUBLIC` [UI]
- C07: `validateRegistrations#rejects sidebar items pointing to unregistered paths, bad paths and bad feature ids` [UI] — 3つの誤りを1つの登録にまとめて渡すため1列
- C08: `validateRegistrations#rejects feature messages without the namespace or without both languages` [UI] — 同じく1列
- C09: `validateRegistrations#always rejects a set of registrations containing one duplicated screen URL` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C09 はどちらも「道の重なり → 拒否」。C09 は性質ベースで、ランダムな道の組と「重なりが無ければ通る」側も見る（決まりで必要な性質ベースのテストのため、C03 は持ち主の名指しの確かめとして残し、まとめる候補）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C04 の featureId の重複は `App#stops starting and names the problem when registrations are duplicated` と同じ問題の文（層は描画の配線の確かめで別）。
- 土台の文言と重なる機能の文言の拒否は、`messages#rejects feature message keys that collide with the base messages` だけが確かめる（この表に列が無い）。

### 登録の検査（`validateRegistrations`）（利用者のメニューの項目）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目の形]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ path の項目・ホームへの path・action の項目 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ action も path も無い |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ action と path の両方 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 型の違う値（action が文字列・path が数値・関数と数値の path） |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 登録に無い path（末尾の `/`・外部の URL・スクリプトの URL・`//` で始まるものを含む5件） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 道の重なり・id の重なり・未登録の path を一緒に持つ |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2 | **[beforeNavigate]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ path の項目に関数・付けない項目 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.2 | └ action の項目に付ける |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 文字列 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 数値 |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.5 | └ null |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.6 | └ 空のオブジェクト |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 問題なし | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 「action と path のどちらか一方だけ」（項目ごと） |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 「URL は登録されていません」（項目ごと、件数が一致） |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 道の重複・id の重複・未登録の path をまとめて返す |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 「beforeNavigate は path の項目だけ」 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.6 | └ 「beforeNavigate は関数に」 |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `validateRegistrations for user menu items with a path (U7)#accepts path items, a path to home and the existing action items` [UI]
- C02: `…#rejects an item with neither action nor path, and an item with both`（どちらも無い） [UI]
- C03: 同上（両方ある） [UI] — 1回の呼び出しの2項目を列に分けた
- C04: `…#treats values of the wrong type from outside the types as one-of problems` [UI] — 3つの値を1回で渡すため1列
- C05: `…#rejects a path that is not a registered screen, including external URLs` [UI] — 5つの道を1回で渡すため1列
- C06: `…#collects the user menu problems together with the other problems` [UI]
- C07: `validateRegistrations for beforeNavigate of user menu items (U7 L15)#accepts a function on a path item and items without it` [UI]
- C08: `…#rejects beforeNavigate on an action item` [UI]
- C09〜C12: `…#rejects a beforeNavigate that is not a function`（文字列・数値・null・空のオブジェクト） [UI] — for の繰り返しを値ごとに列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C07 はどちらも path の項目と action の項目を混ぜた正しい登録で問題なし（C07 は beforeNavigate を足す）。C07 が C01 の入力をほぼ含むため、C01 のホームへの path の確かめを C07 に寄せればまとめられる（まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C09〜C12 は同じ OU の境界値の繰り返しで、意図した列挙（消す候補ではない）。

### 登録の検査（`validateRegistrations`）（サイドバーの区画とアイコン）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[区画]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 知らない値 | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 無い |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ ADMIN の区画で visibleWhen が LOGGED_IN |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[アイコン]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 許す一覧の名前のすべて |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 一覧に無い名前 |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 空の名前 |  |  |  |  |  | ◯ |  |
| IN | IN-2.4 | └ アイコンなし |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 「区画が正しくありません」の1件 | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 「visibleWhen を ADMIN に」の1件 |  |  | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 許す一覧は 24 件で、すべて問題なし |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 「アイコンは使えません」の1件 |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.5 | └ 問題なし |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `validateRegistrations for the sidebar section and icon#rejects a sidebar item whose section is missing or not a known value`（知らない値） [UI]
- C02: 同上（無い） [UI]
- C03: `…#rejects an item in the ADMIN section that is visible to every logged-in user` [UI]
- C04: `…#accepts every icon name of the allowed list` [UI]
- C05: `…#rejects an icon name outside the allowed list and an empty icon name`（一覧に無い名前） [UI]
- C06: 同上（空の名前） [UI]
- C07: `…#accepts an item without an icon` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C08 `…#accepts the sidebar items registered today in the ADMIN section, each with its own icon`（残す側は `realRegistrations` の表の C02・C03）。3項目が ADMIN の区画にあることは C02 の6項目の一覧、アイコンは C03 が含む。3つの登録が検査を通ることは `features/useradmin/registration.test.tsx#passes the checks of the application shell together with the other features`（auth・dsl・invitation・useradmin を土台の文言の鍵とともに検査）が含む。
- 重複候補: C04 の「24 件」は、`allowedNavIcons` の表の C02（ファイルと `ALLOWED_ICONS` の一致）と組で数を縛る。件数の固定はどちらか1か所でよい（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C04 と「業務のメニューのアイコン（`navIcon`）」の表の許す名前の確かめも近い（`navIcon` の表を参照）。

### 業務のメニューの許すアイコンの一覧（`allowedNavIcons`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |
| IN | IN-1.1 | └ コメントの行・空行・前後の空白・CRLF を含む文字 | ◯ |  |  |
| IN | IN-1.2 | └ サーバーの一覧のファイル（`allowed-icons.txt`） |  | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ コメントと空行を飛ばし、空白を除いた名前の一覧 | ◯ |  |  |
| OU | OU-1.2 | └ `ALLOWED_ICONS` と集まりも件数も一致 |  | ◯ |  |
| OU | OU-1.3 | └ 既定のアイコンを含み、重複が無い |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `allowed icons of the business menu#reads the icon list file with the same rules as the server` [UI]
- C02: `…#has the same set of names as ALLOWED_ICONS of the app registry` [UI]
- C03: `…#contains the default icon list without duplicates` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 の件数の一致と C03 の重複なしは、`ALLOWED_ICONS` が重複を持たなければ C02 から導ける。C03 の重複の確かめはファイルの側の誤りを名指すために残す価値あり（重複とはしない）。

### 実際に読み込まれる登録（`realRegistrations`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |
| IN | IN-1.1 | └ アプリが読み込む実際の登録の全体 | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ 仮の管理の登録・`/admin` の道が無い | ◯ |  |  |
| OU | OU-1.2 | └ 管理の区画はちょうど6項目で、順は 210〜260 |  | ◯ |  |
| OU | OU-1.3 | └ 6項目がそれぞれ別の、許す一覧のアイコンを持つ |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `the registrations loaded by the application#has no registration of the placeholder administration screen and no /admin route` [UI] — 項目 `admin-area` が無い確かめは消した（C02 の一覧が含む）
- C02: `…#lists exactly the six administration items in the order of 210 to 260` [UI]
- C03: `…#gives each administration item its own allowed icon (D11)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C01 の3つ目の確かめ（項目 `admin-area` が無い。残す側は C02）。C02 は管理の区画の項目を `toEqual` で6項目ちょうどと比べるため、`admin-area` が無いことを含む。
- C03 は `validateRegistrations`（サイドバーの区画とアイコン）の表の C08 を含んでいた（C08 は消した。そちらを参照）。

## 道の振り分け（routing）

道の振り分けは、純粋な関数 `decideRoute` と、それを使う `AppRouter`・画面の入口の data router（`DataRouterBlocker.test.tsx`）の3つのファイルが確かめます。同じ条件を層をまたいで並べるため、1つの対象「道の振り分け」として、ログインの状態で2つの表に分けます。

### 道の振り分け（`decideRoute`・`AppRouter`・data router）（ログインしていない）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ ログインしていない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ ログインしていないが admin の印が true |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[登録]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログインの画面を登録している | ◯ | ◯ |  |  | ◯ | ◯ |  | ◯ | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ ログインの画面を登録していない |  |  | ◯ |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ 登録が無い（U1 だけ） |  |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-3 | **[開く道]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ PUBLIC の画面 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ LOGGED_IN の画面 |  | ◯ | ◯ |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3.3 | └ ADMIN の画面 |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-3.4 | └ `/` |  |  |  | ◯ |  |  |  |  |  | ◯ |  | ◯ |
| IN | IN-3.5 | └ ログインの画面そのもの |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.6 | └ 登録に無い道 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[判定（`decideRoute`）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ SCREEN（その画面） | ◯ |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ REDIRECT_TO_LOGIN（`/login` へ） |  | ◯ |  |  |  | ◯ |  | ◯ | ◯ |  |  |  |
| OU | OU-1.3 | └ LOGIN_LAYOUT |  |  | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[描画（`AppRouter`）]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ ログインのレイアウトだけを出し、シェルは出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.2 | └ ログインの画面を単独のレイアウトで出し、場所が `/login` |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.3 | └ axe の違反なし |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `decideRoute#shows PUBLIC screens to everyone` [UI]
- C02: `decideRoute#sends logged-out users to the registered login screen`（LOGGED_IN の画面） [UI]
- C04: `decideRoute#shows only the login layout when no login screen is registered`（LOGGED_IN の画面） [UI]
- C05: 同上（登録が無く `/`） [UI]
- C06: `decideRoute#shows the login screen itself to logged-out users` [UI]
- C07: `decideRoute#still sends logged-out users opening an ADMIN screen to the login screen`（ログインの画面あり） [UI]
- C08: 同上（ログインの画面なし） [UI]
- C09: `decideRoute#treats admin=true without login as logged out` [UI]
- C10: `decideRoute#handles unregistered URLs depending on the login state`（ログインしていない） [UI]
- C11: `AppRouter#shows only the login layout at / with U1 alone` [UI]
- C12: `AppRouter#sends logged-out users opening LOGGED_IN or ADMIN screens to the login screen` [UI] — 名前は ADMIN も含むが、開くのは LOGGED_IN の画面だけ
- C13: `AppRouter#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C03 `decideRoute#sends logged-out users to the registered login screen` の2つ目の確かめ（ADMIN の画面。残す側は C07）。同じ値の同じ呼び出しで、C07 は ADMIN の画面を名指しする。
- 重複候補: C05 と C11 は同じ IN（登録なし・`/`）。C11 は描画の層でシェルを出さないことまで見るため価値あり。さらに `App#starts with U1 alone and shows only the login layout`（App の表の C01）とも同じ IN・OU（App → AppRouter の配線の分だけ違う）。App の C01 と AppRouter の C11 はまとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C02 と C12 は同じ組（描画の層は場所の移動と単独のレイアウトまで見る）。
- C12 の名前は ADMIN の画面も送ると読めるが、ADMIN の画面は開いていない。[要確認: ADMIN の画面の描画の層の確かめを足すか、名前を直すか]

### 道の振り分け（`decideRoute`・`AppRouter`・data router）（ログイン済み）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 管理者でない利用者 | ◯ | ◯ |  | ◯ |  | ◯ |  | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-1.2 | └ 管理者 |  |  | ◯ |  | ◯ |  | ◯ |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-2 | **[登録]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ログインの画面を登録している |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ ログインの画面を登録していない | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[開く道]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ LOGGED_IN の画面（道のパラメーター付き） | ◯ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.2 | └ 登録した ADMIN の画面 |  | ◯ | ◯ |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  | ◯ |
| IN | IN-3.3 | └ 管理の道の下の未登録の道 |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 廃止した `/admin`（未登録） |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ そのほかの未登録の道 |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |  |  | ◯ |  |
| IN | IN-3.6 | └ `/` |  |  |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-4 | **[描画の入口]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `decideRoute` を直に呼ぶ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.2 | └ `AppRouter` を描く |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |
| IN | IN-4.3 | └ main.tsx と同じ形の data router で App を描く |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1 | **[判定（`decideRoute`）]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ SCREEN（その画面） | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ ADMIN_FORBIDDEN |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ NOT_FOUND |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ HOME |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[描画]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 権限が無い表示をシェルの中に出し、管理の画面も見つからない画面も出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 権限が無い表示を出し、管理の画面を出さない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ 管理の画面をシェルの中に出す |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ 道のパラメーターが画面に渡る |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ 見つからない画面をシェルの中に出す |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.6 | └ 見つからない画面を出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.7 | └ ホームの画面を出す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |

#### 2. 列とテストの対応表
- C01: `decideRoute#shows LOGGED_IN screens matching path patterns to logged-in users` [UI]
- C02: `decideRoute#shows the forbidden view to logged-in non-admins opening an ADMIN screen and shows it to admins`（管理者でない） [UI]
- C03: 同上（管理者） [UI]
- C04: `decideRoute#keeps not found for unregistered URLs under the admin area`（管理者でない） [UI]
- C05: 同上（管理者） [UI]
- C06: `decideRoute#shows not found for the abolished /admin path to a member and an administrator alike (U5 D24)`（管理者でない） [UI]
- C07: 同上（管理者） [UI]
- C09: `decideRoute#handles unregistered URLs depending on the login state`（ログイン済み） [UI]
- C10: `decideRoute#shows home at / for logged-in users` [UI]
- C11: `AppRouter#does not show ADMIN screens to logged-in non-admins` [UI]
- C12: `AppRouter#shows ADMIN screens to administrators inside the app shell` [UI]
- C13: `AppRouter#passes URL parameters to SHELL screens` [UI]
- C14: `AppRouter#shows not found inside the shell for unregistered URLs when logged in` [UI]
- C15: `AppRouter#shows home at / when logged in` [UI]
- C16: `data router entry#keeps the routing inside App and shows home at /` [UI]
- C17: `data router entry#shows not found for unregistered paths` [UI]
- C18: `data router entry#shows the admin forbidden view to non-admins opening an admin path directly` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C08 `decideRoute#shows not found for the abolished /admin path ...` の3つ目の確かめ（残す側は C02）。ログイン済みの判定はログインの画面の登録を見ず（`toLogin` はログインしていないときだけ呼ぶ）、同じ ADMIN の分岐の ADMIN_FORBIDDEN。C02 は `toEqual` で道の登録まで比べる。
- 重複候補: C11・C18 と、「`AppRouter`（管理の権限が無いとき・ログアウトの印）」の表の C01・C02 は、同じ IN（管理者でない利用者が登録した管理の画面を開く）で、OU の「権限が無い表示を出し、管理の画面を出さない」が重なる。C18 は data router の入口、C11 は `AppRouter` の入口の確かめ。`AppRouter` の側の3列（C11 とその表の C01・C02）は、OU を1つの it にまとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C10・C15・C16 は同じ IN（ログイン済み・`/`）→ ホーム。層は関数・`AppRouter`・data router。C16 は「data router に差し替えても App の中の振り分けが変わらない」の見張りで価値あり。C15 と C16 はまとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C09・C14・C17 は未登録の道 → 見つからない。C15・C16 と同じ理由で、C14 と C17 はまとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C16・C17 は既定の状態（管理者）で描く。[要確認: 見つからない画面の確かめを管理者で行う意図があるか]

### `AppRouter`（管理の権限が無いとき・ログアウトの印）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの状態と画面]** |  |  |  |  |  |
| IN | IN-1.1 | └ 管理者でない利用者が、開くと管理の API を呼ぶ管理の画面を開く | ◯ |  |  |  |  |
| IN | IN-1.2 | └ 管理者でない利用者が、サイドバーの項目を持つ管理の画面を開く |  | ◯ |  |  |  |
| IN | IN-1.3 | └ 管理者が管理の画面を開き、API の 403 を知らせ、サイドバーを畳み、状態が管理者でなくなる |  |  | ◯ |  |  |
| IN | IN-2 | **[ログアウトの印]** |  |  |  |  |  |
| IN | IN-2.1 | └ `/logout` 以外の道を描く |  |  |  | ◯ |  |
| IN | IN-2.2 | └ `/logout` を描き、ほかの道へ移る |  |  |  |  | ◯ |
| OU | OU-1 | **[管理の画面]** |  |  |  |  |  |
| OU | OU-1.1 | └ 権限が無い表示を出し、管理の画面を出さない | ◯ | ◯ |  |  |  |
| OU | OU-1.2 | └ 管理の API へ要求を送らない | ◯ |  |  |  |  |
| OU | OU-1.3 | └ 見出しがサイドバーの項目の名前で、管理のメニューを出さない |  | ◯ |  |  |  |
| OU | OU-1.4 | └ 見出しに焦点が移り、状態が変わっても同じ見出し・同じシェル・焦点と畳みを保ち、管理のメニューと管理の画面が消える |  |  | ◯ |  |  |
| OU | OU-2 | **[ログアウトの印]** |  |  |  |  |  |
| OU | OU-2.1 | └ 印を消す関数を1回呼ぶ |  |  |  | ◯ | ◯ |
| OU | OU-2.2 | └ 移った先の画面に道のパラメーターが渡る |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `AppRouter > admin forbidden (U4)#never sends a request to the admin API for non-admins opening an admin screen` [UI]
- C02: `AppRouter > admin forbidden (U4)#hides the admin menu and shows the forbidden view when the login state at start is no longer admin` [UI]
- C03: `AppRouter > admin forbidden (U4)#keeps the same shell and view from forbidden by the API to forbidden by the route` [UI] — 前の段を引き継ぐ一連の流れのため1列
- C04: `AppRouter > clearing the logout intent (U7 L15)#clears the intent when a path other than /logout is rendered` [UI]
- C05: `AppRouter > clearing the logout intent (U7 L15)#keeps the intent on /logout and clears it after moving to another path` [UI] — 一連の流れのため1列

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 と、上の表（ログイン済み）の C11・C18 は同じ IN と OU-1.1 を持つ（上の表のメモを参照）。
- C05 は名前で「`/logout` では印を保つ」とうたうが、`/logout` にいる間に呼ばれていないことは確かめていない（移った後の呼び出しが1回であることだけ）。[要確認: `/logout` の間に0回であることを確かめるか]

### 画面の入口の data router と未保存の変更の見張り（`DataRouterBlocker`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面の状態]** |  |  |  |  |
| IN | IN-1.1 | └ 未保存の変更あり（見張りの準備が済んだ） | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 未保存の変更なし |  |  | ◯ |  |
| IN | IN-2 | **[移る操作]** |  |  |  |  |
| IN | IN-2.1 | └ サイドバーの項目 | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ ブラウザの戻る |  | ◯ |  |  |
| IN | IN-2.3 | └ 利用者のメニューのログアウト（path の項目と beforeNavigate） |  |  |  | ◯ |
| IN | IN-3 | **[確かめの答え]** |  |  |  |  |
| IN | IN-3.1 | └ 留まる | ◯ |  |  | ◯ |
| IN | IN-3.2 | └ 離れる |  | ◯ |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ 止められ、場所が元のまま | ◯ | ◯ |  | ◯ |
| OU | OU-1.2 | └ 留まると止めが外れ、場所が元のままで移る先を出さない | ◯ |  |  | ◯ |
| OU | OU-1.3 | └ 離れると移る先の画面と場所になる |  | ◯ |  | ◯ |
| OU | OU-1.4 | └ 止めずに移る |  |  | ◯ |  |
| OU | OU-1.5 | └ ログアウトの印を1回だけ立てる |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `data router entry#blocks a sidebar navigation while the screen has unsaved changes, and stays on reset` [UI] — 一連の流れのため1列
- C02: `data router entry#blocks the browser back navigation and moves after proceed` [UI] — 一連の流れのため1列
- C03: `data router entry#moves without blocking when there are no unsaved changes` [UI]
- C04: `data router entry#asks to confirm the unsaved changes before the logout path, and stays or moves (D27)` [UI] — 留まる・離れるを続けて行う一連の流れのため1列

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 の「留まる」の半分は C01 と同じ OU（OU-1.1・OU-1.2）を、移る操作だけ変えて確かめる。移る操作ごとの見張りの確かめで、重複とはしない。
- 同じファイルの道の振り分けの3つの it は、「道の振り分け（ログイン済み）」の表の C16〜C18 に置いた。
- C04 の印の確かめ（`['marked']`）は、2回目のログアウトの操作の後の印の数を確かめていない。[要確認: 2回目で印が2件になる意図か]

### 見つからない画面（`NotFoundPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ブラウザの言語]** |  |  |  |  |
| IN | IN-1.1 | └ 既定（日本語） | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 英語 |  |  | ◯ |  |
| IN | IN-2 | **[操作・包み]** |  |  |  |  |
| IN | IN-2.1 | └ ホームへのリンクを押す |  | ◯ |  |  |
| IN | IN-2.2 | └ `StandaloneLayout` で包む |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ 日本語の見出し | ◯ |  |  |  |
| OU | OU-1.2 | └ 場所が `/` になる |  | ◯ |  |  |
| OU | OU-1.3 | └ 英語の見出しとリンクの文言 |  |  | ◯ |  |
| OU | OU-1.4 | └ axe の違反なし |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `NotFoundPage#shows the not found message` [UI]
- C02: `NotFoundPage#moves to home when the home link is chosen` [UI]
- C03: `NotFoundPage#shows English text for an English browser` [UI]
- C04: `NotFoundPage#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 は英語だけの辞書の引き。英語の見出しは `I18nProvider` の表の C03 と `messages` の表の C05 でも引いている（同じキー）。部品の側の英語の配線は1件で足りるため残し、`I18nProvider`・`messages` の側の同じキーの引きを消す候補とする。

## ホームの画面（pages）

### ホームの画面（`HomePage`）（見出し・案内）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[描き方]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 部品だけ（作業ロール・業務のメニューの提供なし） | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ `StandaloneLayout` で包む |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 作業ロールと業務のメニューの提供の中（管理者でない利用者） |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[ブラウザの言語]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 英語 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[業務のメニューの答え]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 読み込みの途中 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 空（NOT_CONFIGURED） |  |  |  |  |  | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-3.3 | └ 空（NOTHING_VISIBLE）で作業ロールが無い |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3.4 | └ 空（NOTHING_VISIBLE）で作業ロールがある |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.5 | └ 読み込みの失敗の後、「もう一度」で NOT_CONFIGURED |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.6 | └ 読み込みの失敗 |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[登録]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 自分の権限の画面を登録していない |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.2 | └ 自分の権限の画面を登録している |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| OU | OU-1 | **[見出し]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 日本語の見出しと説明 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 英語の見出しと説明 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 見出しはちょうど1つ |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[案内]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 案内を出さない |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 「業務のメニューが設定されていません」 |  |  |  |  |  | ◯ |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ 「ロールが割り当てられていません」 |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.4 | └ 「表示できる業務のメニューがありません」 |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-2.5 | └ 「読み込めませんでした」と「もう一度」で、メニューと作業ロールを1回ずつ読み直す |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.6 | └ 自分の権限へのリンクを出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-2.7 | └ 自分の権限へのリンクを出す |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `HomePage#shows the heading and a short description in Japanese` [UI]
- C02: `HomePage#shows English text for an English browser` [UI]
- C03: `HomePage#has exactly one top-level heading` [UI]
- C04: `HomePage accessibility#has no accessibility violations%s`（名前の足しなし。単独のレイアウトの中のホーム） [UI] — 段4で C12・「入口のカード」の C09 と it.each の3行にした
- C05: `HomePage notices (Intent 261004-role-menu U7 D19)#shows no notice while loading or when there is a menu` [UI] — 名前は「メニューがあるとき」も含むが、確かめるのは読み込みの途中だけ
- C06: `HomePage notices#tells that no business menu is set up` [UI]
- C07: `HomePage notices#tells that no role is assigned when there is no work role` [UI]
- C08: `HomePage notices#tells that nothing is visible for the work role` [UI]
- C09: `HomePage notices#tells a load failure and reloads the menu and the work role with Try again` [UI] — 一連の流れのため1列
- C10: `HomePage notices#adds the link to my permissions only when that screen is registered`（登録なし） [UI]
- C11: 同上（登録あり） [UI]
- C12: `HomePage accessibility#has no accessibility violations%s`（with the failure notice） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C10 は同じ IN（NOT_CONFIGURED・登録なし）。C10 は案内の文言を確かめず、リンクの無いことだけを見るため、C06 に足してまとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C05 は「入口のカード」の表の C05（読み込みの途中・管理者）と同じく「案内を出さない」を確かめる（管理者かどうかだけ違う）。まとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C06・C09 の案内の文言は「入口のカード」の表の C06・C07 でも確かめる（管理のカードを残す点が足される）。案内の文言の確かめはこの表に寄せ、そちらは管理のカードの確かめに絞る候補。
- アクセシビリティの確かめが、この部品だけで3件（C04・C12・「入口のカード」の C09）ある。部品ごとに1件の決まりを超える分は、状態ごとの描画の違い（失敗の案内・カード）を見る価値はあるが、まとめる候補。→ まとめた: `HomePage accessibility#has no accessibility violations%s` の it.each の3行（見出しと案内・読み込みの失敗の案内・入口のカード）。部品ごとの検査を1か所にし、行は状態ごとに残した。
- C05 の名前の「メニューがあるとき」は確かめていない。[要確認]
- 描画の準備（`renderHome`）が、この describe と「入口のカード」の describe で別々にほぼ同じ形で書かれている（準備のまとめる候補）。→ まとめた: ファイルの先頭の `renderHome`（業務のメニュー・作業ロール・管理者か・言語・登録を受ける）1つにし、「入口のカード」は管理のカードの登録を足す `renderCards` から呼ぶ。作業ロール・自分の権限の登録・管理のカードの登録の見本もファイルの先頭の1か所にした（確かめは変えない）。

### ホームの画面（`HomePage`）（入口のカード）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 管理者 | ◯ | ◯ |  |  | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.2 | └ 管理者でない |  |  | ◯ | ◯ |  |  |  | ◯ |  |
| IN | IN-2 | **[作業ロール]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 選んでいる | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 選んでいない |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[業務のメニュー]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ テーブルとビューの項目 | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ テーブルの項目1つ |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ 読み込みの途中 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.4 | └ 空（NOT_CONFIGURED） |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.5 | └ 読み込みの失敗 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.6 | └ マークアップを含む名前の項目 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[ブラウザの言語]** |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 英語 |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1 | **[作業ロールの行]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 「作業ロール: 名前」 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 英語の「Work role: 名前」 |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 「作業ロール: なし」 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[業務のカード]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 見出し「業務」と、項目の順のリンク・種類のアイコン | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 英語の見出しと英語の名前のリンク |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 業務の区画を出さない |  |  |  |  | ◯ | ◯ |  |  |  |
| OU | OU-2.4 | └ 名前を文字として出し、script・img を作らない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3 | **[管理のカード]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 見出し「管理」と、登録の項目のリンク・アイコン | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 英語の見出しと名前 |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ 管理の区画とカードを出さない |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3.4 | └ 管理の区画を出す |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| OU | OU-4 | **[案内・API]** |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 案内を出さない |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ 「業務のメニューが設定されていません」 |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.3 | └ 「読み込めませんでした」 |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-4.4 | └ メニューと作業ロールを1回ずつしか読まない（新しい API を呼ばない） |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4.5 | └ axe の違反なし |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `HomePage entrance cards (Intent 261102-timezone-ui-polish U5 D14〜D21)#shows the work role line, the business cards and the admin cards with headings` [UI]
- C02: `…#shows English text and uses the English labels for an English browser` [UI]
- C03: `…#shows no admin heading or card to a non-administrator` [UI]
- C04: `…#shows none for the work role when no role is selected` [UI]
- C05: `…#shows neither the business heading nor the work role line while loading` [UI] — 名前は作業ロールの行も出さないとうたうが、確かめていない
- C06: `…#shows the notice instead of the business heading when there is nothing to show, keeping the admin cards` [UI]
- C07: `…#shows the failure notice without a work role line, and keeps the admin cards` [UI] — 名前の「作業ロールの行が無い」は確かめていない
- C08: `…#renders hostile labels as text and does not call any new API` [UI]
- C09: `HomePage accessibility#has no accessibility violations%s`（with the cards） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C08 のマークアップを含む名前の確かめは、`HomeCard` の表の C02 と同じ IN・OU（文字として出し、script・img を作らない）。部品の側で確かめているため、この画面の側はリンクの数と API の回数だけに絞る候補（まとめる候補）。さらに `buildHomeCards` の表の C11（名前を文字列のまま保つ）とも同じ入力。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C03 は `buildHomeCards` の表の C13（管理者でない → 管理のカードなし）と同じ組を描画の層で確かめる。描画の層は区画の見出しごと消えることを見るため価値あり。
- 重複候補: C05・C06・C07 の「管理の区画を出す」は、`buildHomeCards` の表の C15〜C17（業務のメニューの状態に関わらず管理のカード）と同じ組。描画の層の確かめとしては C05〜C07 の1つで足りる（まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- C09 はこの部品の3件目の axe（上の表のメモを参照）。`HomeCardList`・`HomeCard` にもそれぞれ axe があり、カードの部分は重なる。
- C05・C07 の名前と確かめの食い違い。[要確認: 作業ロールの行の有無を確かめるか、名前を直すか]

### ホームのカードを作る関数（`buildHomeCards`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[業務のメニューの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ loaded | ◯ |  |  |  | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ reloading |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ idle |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ loading |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ load-error |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[業務のメニューの中身]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ テーブル・ビュー・入れ子のフォルダ・アイコン付きの項目 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 項目1つ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 応答が null |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 両方の言語の名前・英語だけ・どちらも空の名前 |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 移れる子孫の無いフォルダ |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.6 | └ マークアップを含む名前 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.7 | └ ランダムな木（深さ3まで、道に使えない文字を含むテーブルの名前） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-3 | **[表示の言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ en |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ ja |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[利用者と管理の登録]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 管理者・順の逆な2項目の登録 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-4.2 | └ 管理者でない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4.3 | └ ログインしていない |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-4.4 | └ 管理者・アプリの外の道（`//`・外部の URL・スクリプトの URL・相対）の登録 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4.5 | └ ランダムな管理者の有無・ランダムな管理の登録（外の道を含む） |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1 | **[業務のカード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 最上位の項目ごとに1枚・応答の順・種類のアイコン（指定があればそれ）・フォルダは最初の移れる子孫の道 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 空 |  | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 1枚 |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 英語の名前・無ければもう一方・どちらも無ければテーブルの名前 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 日本語の名前・無ければ英語・どちらも無ければテーブルの名前 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 移れる子孫の無い項目を落とす |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 名前を文字列のまま保つ |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ カードはすべて応答の最上位の項目で、応答の順を保ち、数は項目の数以下 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[管理のカード]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 登録の順（order）で、名前・アイコン・道を持つ |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 空 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  | ◯ |
| OU | OU-2.3 | └ 2枚 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.4 | └ 管理者でなければ空、管理者なら order の順 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[どのカードも]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 道がアプリの中（`/` で始まり `//` でない）で、アイコンが許す一覧にある |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `buildHomeCards business cards#makes one card per top-level item in the order of the response, with kind icons and paths` [UI]
- C02〜C04: `…#shows cards only after the menu is loaded or while it is reloading`（idle・loading・load-error） [UI] — for の繰り返しを状態ごとに列に分けた
- C05: 同上（loaded） [UI]
- C06: 同上（reloading） [UI]
- C07: 同上（loaded で応答が null） [UI]
- C08: `…#names a card in the display language and falls back like the sidebar`（en） [UI]
- C09: 同上（ja） [UI]
- C10: `…#drops an item that has no openable item in it (an unexpected shape)` [UI]
- C11: `…#keeps untrusted labels as plain strings` [UI]
- C12: `buildHomeCards admin cards#makes the admin cards in the order of the registration for an administrator only` [UI]
- C13: `…#makes no admin card for a non-administrator or a logged-out user`（管理者でない） [UI]
- C14: 同上（ログインしていない） [UI]
- C15〜C17: `…#shows the admin cards whatever the business menu state is`（idle・loading・load-error） [UI] — for の繰り返しを状態ごとに列に分けた
- C18: `buildHomeCards properties#never makes a card for an item that is not in the response, and keeps the response order` [Prop]
- C19: `buildHomeCards properties#makes no admin card unless the user is an administrator, and orders them by order` [Prop]
- C20: `buildHomeCards properties#only makes cards whose path stays inside the application and whose icon is allowed` [Prop]
- C21: `buildHomeCards admin cards#does not make a card for a path outside the application` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12・C13・C14 は C19（性質ベース）と同じ性質（管理者でなければ空、管理者なら order の順）を例で確かめる。性質ベースは決まりで必要なため消さないが、例の側の C13・C14 は C19 に含まれる（まとめる候補）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C21 は C20 に含まれる（ランダムな登録に外の道を含む）。例の側は外の道の種類を名指すため価値あり（まとめる候補）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 残した: C08・C09 の言語の名前の選び方は、`buildNavSections` の表の C09・C10 と同じ共通の関数（`resolveNavLabel`）を通る。ただし C08・C09 は `buildHomeCards` が表示の言語をその関数に渡す配線を確かめる唯一の列で、呼ぶ側の経路が違うため消さない。
- C11 は `HomeCard`・`HomePage` の入口のカードの表のマークアップを含む名前の確かめと同じ入力（層が違う）。

### アプリの中の道の判定（`isInAppPath`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ `/` | ◯ |  |  |  |  |  |
| IN | IN-1.2 | └ 問い合わせ付きのアプリの道 |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ `//` で始まる道 |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 外部の URL |  |  |  | ◯ |  |  |
| IN | IN-1.5 | └ スクリプトの URL |  |  |  |  | ◯ |  |
| IN | IN-1.6 | └ 空 |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ true | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ false |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C06: `isInAppPath#accepts a path inside the application only`（6つの値） [UI] — 1つの it の6つの確かめを値ごとに列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03〜C05 は `buildHomeCards` の表の C21（外の道の登録）と同じ値の組を、関数を直に呼んで確かめる。層は同じだが、判定の関数と使う側で役割が違うため重複とはしない。

### ホームのカード1枚（`HomeCard`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[カード]** |  |  |  |
| IN | IN-1.1 | └ 名前・アイコン・道を持つ | ◯ |  | ◯ |
| IN | IN-1.2 | └ マークアップ・スクリプトの URL を含む名前 |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ 名前を名前とする1つのリンクで、道と testId を持ち、アイコンは `aria-hidden` | ◯ |  |  |
| OU | OU-1.2 | └ 名前を文字として出し、script・img を作らず、道は変わらない |  | ◯ |  |
| OU | OU-1.3 | └ axe の違反なし |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `HomeCard#is one link whose name is the label, with a decorative icon` [UI]
- C02: `HomeCard#renders a hostile label as text and does not turn it into markup or a link target` [UI]
- C03: `HomeCard#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 は `HomePage`（入口のカード）の表の C08 と同じ IN・OU（上の表のメモを参照）。部品の側を残す。

### ホームのカードの並び（`HomeCardList`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[入力]** |  |  |  |
| IN | IN-1.1 | └ 見出しの付いた3枚のカード | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ Tab で移り、Enter を押す |  | ◯ |  |
| OU | OU-1 | **[結果]** |  |  |  |
| OU | OU-1.1 | └ 見出しを名前とするリストで、渡した順のリンクが3つ、testId に順の番号 | ◯ |  |  |
| OU | OU-1.2 | └ Tab で順に焦点が移り、焦点のリンクが道を持つ |  | ◯ |  |
| OU | OU-1.3 | └ axe の違反なし |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `HomeCardList#is a list named by its heading with one link per card in the given order` [UI]
- C02: `HomeCardList#reaches every card with Tab and opens one with Enter` [UI]
- C03: `HomeCardList#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- C02 は名前で「Enter で開く」とうたうが、確かめるのはリンクの `href` だけで、移った先は確かめていない。[要確認]
- `HomePage`（入口のカード）の C01 が、同じく見出しの付いた並びとリンクの順を確かめる（描画の層は同じ）。まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。

## 管理の権限が無いとき（admin-forbidden）

### 権限が無い表示の見出しの鍵（`forbiddenHeadingKey`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[URL と登録]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ サイドバーの項目を登録した URL | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 道のパラメーターを持つ項目に当たる URL |  | ◯ |  |  |  |  |
| IN | IN-1.4 | └ 登録に無い URL |  |  | ◯ |  |  |  |
| IN | IN-1.5 | └ パラメーター付きの項目に一部だけ当たる URL |  |  |  | ◯ |  |  |
| IN | IN-1.6 | └ 登録が空 |  |  |  |  | ◯ |  |
| IN | IN-1.7 | └ 登録に当たらないランダムな URL |  |  |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ その項目の文言の鍵 | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 共通の見出しの鍵（`adminForbidden.heading`） |  |  | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `forbiddenHeadingKey#returns the label key of the sidebar item registered for the URL` [UI]
- C03: `forbiddenHeadingKey#matches a path with URL parameters` [UI]
- C04: `forbiddenHeadingKey#falls back to the common heading for unregistered or partially matching URLs`（登録に無い） [UI]
- C05: 同上（一部だけ当たる） [UI]
- C06: 同上（登録が空。共通の鍵の値の確かめを含む） [UI]
- C07: `forbiddenHeadingKey#always returns the common heading for URLs that are not registered (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C02 `forbiddenHeadingKey#finds ADMIN items whatever the login state is`（残す側は C01）。関数はログインの状態を受け取らず、同じ「合う項目の鍵を返す」分岐。
- 重複候補: C04 は C07（性質ベース）に含まれる。性質ベースは決まりで必要なため、例の C04 をまとめる候補。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- C06 の共通の見出しは、`AdminForbiddenView` の表の C03（項目の無い URL で共通の見出し）と同じ組を描画の層で確かめる。

### 権限が無いときの表示（`AdminForbiddenView`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[URL]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ サイドバーの項目を登録した管理の URL | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 項目の無い管理の URL |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[ブラウザの言語・操作]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 日本語 | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 英語 |  | ◯ |  |  |  |  |  |
| IN | IN-2.3 | └ Tab で移って Enter |  |  |  |  | ◯ |  |  |
| OU | OU-1 | **[文言]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出しが項目の名前、案内の文、ホームへのリンク（`/`）、見つからない画面の文言なし | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 英語の見出し・案内・リンク |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ 共通の見出し「管理」 |  |  | ◯ |  |  |  |  |
| OU | OU-2 | **[アクセシビリティ]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 案内が role status で、見出しと表示の名前が項目の名前 |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 焦点が見出しへ移り、Tab でリンク、Enter で `/` へ |  |  |  |  | ◯ |  |  |
| OU | OU-2.3 | └ axe の違反なし |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[漏れ]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ console に何も書かない |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `AdminForbiddenView#shows the Japanese message, the home link and the heading of the sidebar item` [UI]
- C02: `AdminForbiddenView#shows the English texts for an English browser` [UI]
- C03: `AdminForbiddenView#uses the common heading for a URL without a sidebar item` [UI]
- C04: `AdminForbiddenView#announces the message politely with role status` [UI]
- C05: `AdminForbiddenView#moves the focus to the heading and reaches home with the keyboard` [UI]
- C06: `AdminForbiddenView#writes nothing to the console` [UI]
- C07: `AdminForbiddenView#has no accessibility violations` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C04 は同じ IN（日本語・項目のある URL）で、案内の文と見出しの名前を両方で確かめる。C04 の role と表示の名前の確かめだけを残して、文言の確かめは C01 にまとめる候補。 → 残した（まとめない）: 確かめる OU が違う2つの it で、1つにするとケースの数が減る。
- 重複候補: C02 は英語だけの辞書の引き。`messages` の表の C04 が同じキー（ホームへのリンクの英語）を `createI18n` で引く。部品の側の英語の配線の確かめは1件で足りるため、`messages` の側の英語の引きを消す候補。
- 重複候補: C06 は `AdminForbiddenProvider` の表の C16（console に何も書かない）と同じ OU。Provider の側は失敗の詳細を画面に出さない確かめを兼ねる。部品が別のため重複とはしない。
- 重複候補: C05 の焦点の確かめは「`AppRouter`（管理の権限が無いとき・ログアウトの印）」の表の C03（見出しに焦点）と重なる。

### 権限が無い URL の提供（`AdminForbiddenProvider`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[知らせる失敗]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 管理の API の 403・ACCESS_DENIED を今の URL で1回 | ◯ |   |   |   |   |   | ◯ |   |   | ◯ |   | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-1.2 | └ 同じ URL で3回 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 403 だが code が無い |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ ACCESS_DENIED だが管理でない API |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 通信の失敗 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 401・ACCESS_DENIED |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ A を離れた後に A の口で 403 を知らせる |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |
| IN | IN-2 | **[移動・時間・読み直し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 知らせた後に別の URL へ移る |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 知らせた後に A → B → A と戻る |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 読み直しが終わらないうちに離れた口で重ねて知らせ、終わった後にもう1回 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.4 | └ 読み直しが終わっていない |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.5 | └ 10 分の時間が過ぎる |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.6 | └ 失敗に詳細の目印を持たせ、console を見張る |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[口の使い方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 知らせる口を Provider の外で使う |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 権限が無いかを読む口を Provider の外で使う |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 権限が無くなる前後の口の関数を比べる |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[今の URL の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 権限が無い扱いになる（知らせの口は true を返す） | ◯ | ◯ |   |   |   |   | ◯ |   |   | ◯ |   |   | ◯ | ◯ | ◯ |   |
| OU | OU-1.2 | └ 変わらない（口は false） |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 移った先は権限が無い扱いにならない |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ B のどの描画も、戻った A のどの描画も、権限が無い扱いにならない |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ 口は true を返すが、B は権限が無い扱いにならない |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2 | **[読み直し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ ログインの状態の読み直しはちょうど1回 | ◯ | ◯ |   |   |   |   |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |
| OU | OU-2.2 | └ 読み直さない |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 終わる前は1回だけ、終わった後の知らせで2回目 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3 | **[口・漏れ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ Provider の名前を含む例外 |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 口の関数が同じで、それを依存にした効果が動き直さない |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.3 | └ 画面に失敗の詳細が出ず、console に何も書かない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AdminForbiddenProvider#turns the current URL forbidden and rereads the login state once` [UI]
- C02: `AdminForbiddenProvider#does not reread again for 403s repeated on the same URL` [UI]
- C03〜C06: `AdminForbiddenProvider#changes nothing for failures that are not an admin forbidden`（code なしの 403・管理でない API・通信の失敗・401） [UI] — 4つの入力を列に分けた
- C07: `AdminForbiddenProvider#drops the forbidden URL when the URL changes` [UI]
- C08: `AdminForbiddenProvider#throws when the hooks are used outside the provider`（知らせる口） [UI]
- C09: 同上（読む口） [UI]
- C10: `AdminForbiddenProvider#does not show the old forbidden state after A to B and back to A` [UI] — 一連の流れのため1列
- C11: `AdminForbiddenProvider#does not make B forbidden for a 403 handed by A after leaving A, but still rereads` [UI]
- C12: `AdminForbiddenProvider#calls a single reread while it is unfinished even for unbound 403s` [UI] — 一連の流れのため1列
- C13: `AdminForbiddenProvider#shows the forbidden state right after the report while the reread is pending` [UI]
- C14: `AdminForbiddenProvider#never rereads on a timer` [UI]
- C15: `AdminForbiddenProvider#keeps the same function before and after the URL becomes forbidden` [UI]
- C16: `AdminForbiddenProvider#shows no detail of the failure and writes nothing to the console` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C13 は同じ IN（403 を1回）と同じ OU（権限が無い・読み直し1回）。違いは読み直しが終わっていないことだけで、C13 は「終わる前に表示が変わる」を確かめる。C01 の読み直しは即座に終わる偽物のため、C01 は C13 に含まれる（まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C01 と C14 も同じ OU（C14 は時間を進めても増えないことを足す）。C14 が C01 を含む（まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C02 も C01 を含む（同じ URL の2回目・3回目で増えないことを足す）。C01・C13・C14・C02 の4列は、OU-1.1 と OU-2.1 を同じ形で確かめる（まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- C16 と `AdminForbiddenView` の表の C06 の関係は、そちらのメモを参照。

## ログインの状態（login-state）

### ログインの範囲の知らせ（`loginScope`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[聞き手と知らせ]** |   |   |   |
| IN | IN-1.1 | └ 2つの聞き手を登録し、2回知らせる | ◯ |   |   |
| IN | IN-1.2 | └ 登録を外してから知らせる |   | ◯ |   |
| IN | IN-1.3 | └ 知らせの中で自分の登録を外す聞き手と、もう1つの聞き手に2回知らせる |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |
| OU | OU-1.1 | └ どの聞き手も知らせごとに呼ばれる（2回ずつ） | ◯ |   |   |
| OU | OU-1.2 | └ 外した聞き手は呼ばれない |   | ◯ |   |
| OU | OU-1.3 | └ 自分を外した聞き手は1回だけ、ほかの聞き手は飛ばされず2回 |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `loginScope#calls every subscribed listener on each notification` [UI]
- C02: `loginScope#stops calling a listener after unsubscribing` [UI]
- C03: `loginScope#lets a listener unsubscribe itself during a notification without skipping others` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。`LoginStateGate` の表の C10・C11 が、この知らせを Gate から出す側を確かめる（層の役割が別）。

### ログインの状態の門（`LoginStateGate`・`normalizeLoginState`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの状態の提供]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 登録なし | ◯ |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.2 | └ ログイン済み・管理者・名前を返す |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ ログインしていないが admin が true（非同期） |   |   | ◯ |   |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 問い合わせで例外 |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.5 | └ ログインしていない状態から、変化を知らせてログイン済みへ、その後外す |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.6 | └ ログイン済みで表示の設定を持つ |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.7 | └ ログイン済みから、ログアウト・再ログインへ切り替わる |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.8 | └ ログイン済みのまま管理者の印と名前だけが変わる |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[入口]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ Gate を描く | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ `normalizeLoginState` を直に呼ぶ |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1 | **[子が受け取る状態]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ ログインしていない・管理者でない・名前なし | ◯ |   | ◯ | ◯ |   |   | ◯ |   |   |   |
| OU | OU-1.2 | └ 提供の状態がそのまま渡る |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 知らせの後に新しい状態へ変わり、外すと聞き手の登録が残らない |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ 表示の設定が渡る |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.5 | └ 表示の設定と名前を落とす |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2 | **[ログインの範囲の知らせ]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 最初の答えでは知らせず、切り替わるごとに1回ずつ知らせる |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.2 | └ 知らせない |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ axe の違反なし |   |   |   |   |   |   |   | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `LoginStateGate#treats the user as logged out when no provider is registered` [UI]
- C02: `LoginStateGate#passes the state of the provider to its children` [UI]
- C03: `LoginStateGate#never reports admin when the provider says logged out` [UI]
- C04: `LoginStateGate#treats a failing provider as logged out` [UI]
- C05: `LoginStateGate#follows changes announced by the provider and stops listening when unmounted` [UI] — 一連の流れのため1列
- C06: `LoginStateGate#passes the display settings only while logged in` [UI] — 名前は「ログイン中だけ」だが、ログアウトの側は C07 が確かめる
- C07: `LoginStateGate#drops the display settings and the name when logged out` [UI]
- C09: `LoginStateGate#has no accessibility violations` [UI]
- C10: `LoginStateGate login scope notification#notifies on every switch between logged in and logged out, but not on the first answer` [UI] — 一連の流れのため1列
- C11: `LoginStateGate login scope notification#does not notify when the state changes without a login switch` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C07 は同じ IN（ログインしていないが admin が true）と同じ OU（管理者でない扱い）を、Gate の描画と `normalizeLoginState` の直の呼び出しで確かめる。C07 は名前と表示の設定を落とすことまで見る。Gate の側は非同期の答えの配線を見るため、まとめる候補。さらに `decideRoute` の表（ログインしていない）の C09（admin=true でもログインしていない扱い）とも同じ入力の考え方（層が違う）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 消した: C08 `LoginStateGate#keeps a provider without display settings working as before`（残す側は C02）。Gate は最初の答えを `normalizeLoginState` に通して渡すため、C02 が同じ入力（表示の設定なし）で同じ分岐を通る。
- C01 と C09 は同じ描画の準備（準備の重複。axe は部品ごとに1件の決まりのため残す）。

### ログアウトの口（`useLogout`・`useClearLogoutIntent`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[口]** |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `useLogout` | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.2 | └ `useClearLogoutIntent` |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[提供]** |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ログアウト（印を消す）の関数を持つ | ◯ |   |   |   | ◯ |   |   |
| IN | IN-2.2 | └ その関数を持たない |   | ◯ |   |   |   | ◯ |   |
| IN | IN-2.3 | └ ログアウトの関数が失敗する |   |   | ◯ |   |   |   |   |
| IN | IN-2.4 | └ 提供の登録なし（Gate なしを含む） |   |   |   | ◯ |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 提供の関数を1回呼ぶ | ◯ |   | ◯ |   | ◯ |   |   |
| OU | OU-1.2 | └ 答えは true | ◯ |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ 答えは false |   | ◯ |   | ◯ |   |   |   |
| OU | OU-1.4 | └ 何もせず、例外も出さない |   |   |   |   |   | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `useLogout#calls the logout of the provider and answers true` [UI]
- C02: `useLogout#does nothing and answers false when the provider has no logout` [UI]
- C03: `useLogout#keeps a failing logout inside and answers true because it was called` [UI]
- C04: `useLogout#answers false when no provider is registered` [UI]
- C05: `useClearLogoutIntent#calls the clearLogoutIntent of the provider` [UI]
- C06: `useClearLogoutIntent#does nothing when the provider has no clearLogoutIntent or no provider is registered`（関数なし） [UI]
- C07: 同上（Gate も提供も無い） [UI] — 1つの it の2つの入力を列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C04 は同じ OU（false）で、入力が「関数なし」と「提供なし」。入力の分類が違うため重複ではない。
- C06・C07 は「何もしない」を、押した後に例外が出ず部品が残ることでしか確かめていない。[要確認: 呼び出しが起きないことの確かめが要るか]

## 作業ロール（work-role）

### 作業ロールの API（`getWorkRole`・`switchWorkRole`・`parseWorkRole`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 読み出し（`getWorkRole`） | ◯ | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 切り替え（`switchWorkRole`） |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 形の確かめ（`parseWorkRole`）を直に呼ぶ |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 200・ロールの一覧と今のロール（知らない項目を含む） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 200・ロールなし・今のロールが null |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 204 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 409・ROLE_NOT_ASSIGNED（詳細を含む problem） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ roles が配列でない |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ roleId が文字列 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ roleId が整数でない |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.8 | └ name が無い |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.9 | └ current が無い |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.10 | └ current の name が無い |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.11 | └ 本文が配列 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.12 | └ 本文が null |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.13 | └ JSON でない本文 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[要求]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ GET `/api/me/work-role`（定数と一致） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ PUT `/api/me/work-role`、本文は roleId だけ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 知らない項目を落とした写し | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 空の一覧と null |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ code だけの API の失敗（詳細を落とす） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 形の確かめが undefined |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-2.5 | └ 通信の失敗として拒否 |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `workRoleApi#reads the roles and the current work role without parameters, dropping unknown fields` [UI]
- C02: `workRoleApi#accepts no roles and a null current role` [UI]
- C03: `workRoleApi#sends only the role id when switching` [UI]
- C04: `workRoleApi#passes the rejection of a switch as the API error` [UI]
- C05〜C13: `workRoleApi#treats a broken body as a network failure`（壊れた本文8つと JSON でない本文） [UI] — for の繰り返しを本文ごとに列に分けた。C05〜C12 は `parseWorkRole` と `getWorkRole` の両方を、C13 は `getWorkRole` だけを確かめる

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05〜C12 は1つの値で `parseWorkRole`（直の呼び出し）と `getWorkRole`（ApiClient を通す）の両方を確かめる。形の確かめの網羅は `parseWorkRole` の側で足り、`getWorkRole` の側は代表の1つでよい（同じ層での重なり。まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- C04 は「詳細（detail）を落とす」ことを `toEqual` の完全一致で確かめる。

### 作業ロールの状態（`WorkRoleProvider`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[置き方・ログインの状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ Provider を置かない | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-1.2 | └ ログイン済み |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-1.3 | └ ログイン済みからログアウト |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2 | **[読み出しの答え]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 遅れて届く |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ ログインの知らせ・道の移動・`/logout` への移動 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 新しい読み直しの答えが古い答えより先に届く |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 最初の読み出しが失敗、読み直しが成功、もう一度の読み直しが失敗 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[切り替え]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 今のロールを選ぶ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.2 | └ 別のロールを選び、PUT が成功 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   | ◯ |   | ◯ |   |
| IN | IN-3.3 | └ PUT が 409・ROLE_NOT_ASSIGNED |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ PUT が 409・ROLE_BUSY |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ PUT が 400・VALIDATION_FAILED |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ PUT が通信の失敗 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.7 | └ 送っている最中にもう一度 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3.8 | └ Provider なしで切り替える | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4 | **[切り替えの前の確かめ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 確かめを登録し、留まる答え（確かめの最中にもう一度） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-4.2 | └ 確かめを登録し、離れる答え |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4.3 | └ 確かめを登録したまま今のロール |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.4 | └ 確かめを外した後 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4.5 | └ Provider なしで確かめを登録 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[状態と値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ idle で、切り替えは ignored | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ loading の後 ready、一覧と今のロール、GET 1回 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 知らせで reloading の間も値を保ち、答えで新しい値。道の移動で読み直し、`/logout` では読み直さない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 古い答えを捨てる |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ load-error は最初だけ、読み直しの失敗では ready と値を保つ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ idle に戻り、値を落とす |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2 | **[切り替えの結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ unchanged で PUT を送らない |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.2 | └ switched・PUT 1回・読み直し・revision が増える |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ rejected で読み直し、ready に戻る |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ failed で読み直し、ready に戻る |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ 2回目は ignored、1回目は switched で PUT は1回 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.6 | └ switched・PUT 1回 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |
| OU | OU-3 | **[確かめ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 確かめの最中の2回目は ignored、留まると PUT なし・ロールと revision はそのまま |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.2 | └ 外す関数を返す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `WorkRoleProvider#returns idle values without requests when no provider is placed` [UI]
- C02: `WorkRoleProvider#reads the work role after login and shows loading until the answer` [UI]
- C03: `WorkRoleProvider#reloads on a login state notice and on a path change but not on /logout, keeping the values meanwhile` [UI] — 一連の流れのため1列
- C04: `WorkRoleProvider#drops an older answer that arrives after a newer one` [UI]
- C05: `WorkRoleProvider#shows load-error only for the first load and keeps the values when a reload fails` [UI] — 一連の流れのため1列
- C06: `WorkRoleProvider#sends nothing for the current role, and switches with one PUT, a reload and a revision`（今のロール） [UI]
- C07: 同上（別のロール） [UI] — 同じ描画の中で続けて行うが、入力が独立するため列に分けた
- C08〜C11: `WorkRoleProvider#treats ROLE_NOT_ASSIGNED, ROLE_BUSY and VALIDATION_FAILED as rejected and other failures as failed`（3つの code と通信の失敗） [UI] — for の繰り返しを失敗ごとに列に分けた（最後の revision が 3 の確かめは C08〜C10 の合計）
- C12: `WorkRoleProvider#ignores a second switch while the first is being sent` [UI]
- C13: `WorkRoleProvider#drops the values when logged out` [UI]
- C14: `WorkRoleProvider switch guard (D25a)#asks the registered guard first and does not switch when it stays` [UI]
- C15: `WorkRoleProvider switch guard (D25a)#switches when the guard leaves` [UI]
- C16: `WorkRoleProvider switch guard (D25a)#switches without asking after the guard is removed, and asks nothing for the current role`（今のロール） [UI]
- C17: 同上（外した後） [UI]
- C18: `WorkRoleProvider switch guard (D25a)#returns a removal function from the default value without a provider` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C16 は同じ OU（unchanged・PUT なし）。C16 は確かめを登録したまま確かめを呼ばないことの確かめだが、確かめが呼ばれていないことは結果からの間接の確かめ（`never` の約束が解決しないため、呼ばれていれば結果が出ない）。入力が違うため重複ではない。
- 重複候補: C07・C15・C17 は同じ OU（switched・PUT 1回）。C07 だけが読み直しと revision を見る。C15・C17 は確かめの有無の違いの確かめで、重複ではない。
- 重複候補: C14 と `WorkRoleSwitcher` の表の C13、C15 と同じ表の C14 は、同じ IN（確かめが断る・許す）を状態の層と部品の層で確かめる。部品の側は焦点と toast を見るため価値あり。
- C02 の GET の回数と C03 の回数は、読み直しのきっかけの確かめとして `BusinessNavigationProvider`・`useReloadTriggers` の表と同じ考え方（そちらを参照）。

### トップバーの作業ロールの切り替え（`WorkRoleSwitcher`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作業ロールの状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 読み込みの途中 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 最初の読み込みが失敗 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 2つのロールで、1つを使用中 |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ |   |   | ◯ |
| IN | IN-1.4 | └ ロールが1つだけ |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |
| IN | IN-1.5 | └ ロールなし |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.6 | └ 40 文字の名前のロールを含む3つ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 一覧を開く |   |   | ◯ |   |   |   |   | ◯ | ◯ |   | ◯ | ◯ |   |
| IN | IN-2.2 | └ 使用中のロールを選ぶ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ キーボードで別のロールを選ぶ（成功） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 別のロールを選び、切り替えが拒否される |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 別のロールを選び、送っている途中 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.6 | └ 理由付きの選べない項目から矢印キーで移り、選べない項目を押す |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.7 | └ 自分の権限へのリンクを選ぶ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.8 | └ 切り替えの前の確かめが断る |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[登録・言語]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 自分の権限の画面を登録している |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |
| IN | IN-3.2 | └ 英語 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[表示]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 「読み込んでいます」の文字で、ボタンが無い | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 「読み込めませんでした」の文字 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ ボタンの名前が見える文字と同じで、一覧は使用中の印付き |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 理由（説明）付きの選べない項目で、矢印キーで自分の権限のリンクへ届き、押しても送らない |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.5 | └ 選べない項目1つだけで、理由（説明）付き |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.6 | └ 英語のボタンの名前と選べない項目 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[切り替え]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 送らず、toast も出さない |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 切り替えの toast・ボタンの名前が変わる・焦点がボタンに戻る・PUT 1回 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 拒否の toast・作業ロールを読み直す・焦点がボタンに戻る |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 送っている間はボタンを押せず、終わると押せる |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.5 | └ 焦点がボタンに戻り、送らず、名前はそのまま、toast なし |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[移動・アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 自分の権限の画面へ移る |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.2 | └ 部品と body の両方で axe の違反なし（body は WCAG 2.0・2.1 の A・AA に絞り、コントラストの規則を外す） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01: `WorkRoleSwitcher#shows text without a button while loading and after a failed first load`（読み込みの途中） [UI]
- C02: 同上（最初の読み込みの失敗） [UI] — 同じ描画の続きだが、状態ごとに列に分けた
- C03: `WorkRoleSwitcher#names the trigger like the visible text and lists the roles with the one in use marked` [UI]
- C04: `WorkRoleSwitcher#sends nothing when the role in use is chosen` [UI]
- C05: `WorkRoleSwitcher#switches with the keyboard, tells the result by a toast and returns the focus to the trigger` [UI]
- C06: `WorkRoleSwitcher#tells a rejection and reloads the work role` [UI]
- C07: `WorkRoleSwitcher#cannot be pressed while the switch is being sent` [UI]
- C08: `WorkRoleSwitcher#shows a disabled item with a reason for one role and for no role, reachable by arrow keys`（ロール1つ） [UI]
- C09: 同上（ロールなし） [UI] — 1つの it の2つの入力を列に分けた
- C10: `WorkRoleSwitcher#adds the link to my permissions only when that screen is registered` [UI]
- C11: `WorkRoleSwitcher#shows English text` [UI]
- C12: `WorkRoleSwitcher#has no accessibility violations with an open list and a 40-character role name` [UI]
- C13: `WorkRoleSwitcher with a switch guard (D25a)#stays on the role and returns the focus to the trigger when the guard refuses` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 は `WorkRoleProvider` の表の C06 と同じ IN・OU（今のロール → 送らない）。部品の側は toast を出さないことも見るため価値あり（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 消した: C14 `WorkRoleSwitcher with a switch guard (D25a)#switches when the guard allows it`（残す側は C05 と `WorkRoleProvider` の表の C15）。確かめを呼ぶのは Provider の `switchTo` で、許したときは確かめの無いときと同じ送りの分岐に進む。部品は `switched` の結果で同じ toast を出す（C05）。
- 重複候補: C11 は英語だけの辞書の引き（ボタンの名前と選べない項目の英語）。ja・en のキーの一致は文言のテストが確かめるため、部品の英語の配線の確かめとして1件で足りる（残す）。
- C12 は1つの it の中で axe を2回流す（部品の container と、メニューを描く body）。部品ごとに1件の決まりの中で、メニューが body の直下に描かれるための2回目と読める（まとめる候補にとどめる）。 → 残した（まとめない）: 1つの it の中で、部品の container と body の直下のメニューを別の規則で検査する（`runOnly` の絞り込みには手を付けない）。部品ごとに既に1か所。
- [要確認: C12 の2回目の axe は `runOnly` で規則を絞り、`color-contrast`・`link-in-text-block` を外している。`project.md` の Forbidden（「アクセシビリティの検査の規則を外して（`disableRules`・規則の絞り込み…）axe の違反を通さない」）との関係。テストの注記はコントラストを実際のブラウザの E2E で確かめるとしている]
- C10 は名前で「登録したときだけ」とうたうが、登録しないときのリンクの無いことは確かめていない（`HomePage` の表の C10 は両方を確かめる）。[要確認]

## ナビゲーション（navigation）

### 業務の項目のアイコンの決め方（`resolveItemIcon`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[指定のアイコン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 許す一覧の list 以外の名前 | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ list |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 空 |   |   |   |   |   |   | ◯ |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 知らない名前 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 大文字の違う名前 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ スクリプトの URL・外部の URL |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.7 | └ 文字列でない（null・数値） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |
| IN | IN-1.8 | └ ランダム（許す名前・任意の文字列・誤りの値・文字列でない値） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.9 | └ 指定なしの扱いの値（list・空・知らない名前・大文字違い）をランダムに |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.10 | └ list 以外の許す名前をランダムに |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[テーブルの種類と移れるか]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ VIEW・移れる | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 種類なし・移れない |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ TABLE・移れる |   |   | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-2.4 | └ 種類なし（null・undefined）・移れる |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ TABLE か VIEW と、移れるかをランダムに |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.6 | └ 種類（なしを含む）と移れるかをランダムに |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |
| OU | OU-1 | **[決まるアイコン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 指定のアイコンのまま | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.2 | └ table |   |   | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.3 | └ view |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ folder |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ list |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 必ず許す一覧の名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.7 | └ 種類に合う table か view |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01: `resolveItemIcon#step 1: uses an allowed icon other than list as it is, ahead of the table kind`（VIEW・移れる） [UI]
- C02: 同上（種類なし・移れない） [UI]
- C03: `resolveItemIcon#step 2: uses table or view by the kind, even for an item that has children`（TABLE） [UI]
- C04: 同上（VIEW） [UI] — 名前は「子があっても」とうたうが、入力に子は無い（関数が子を受け取らない）
- C06: `resolveItemIcon#step 3: uses folder for an item that cannot be opened and has no kind` [UI]
- C07: `resolveItemIcon#step 4: uses list for an openable item whose kind is unknown`（list・null） [UI]
- C08: 同上（空・undefined） [UI]
- C09〜C15: `resolveItemIcon#treats unknown, empty, wrongly cased and non-string icons as unspecified`（知らない名前・空・大文字違い・スクリプトの URL・外部の URL・null・数値） [UI] — for の繰り返しを値ごとに列に分けた
- C16: `resolveItemIcon properties#always returns a name of the allowed list` [Prop]
- C17: `resolveItemIcon properties#puts the table kind ahead of the default whenever the icon is unspecified` [Prop]
- C18: `resolveItemIcon properties#returns the specified icon as it is when it is allowed and not list` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C05 `resolveItemIcon#treats an icon of list as unspecified (D13)`（残す側は C04）。同じ入力（list・VIEW・移れる）の同じ呼び出し。
- 重複候補: C03・C04・C09〜C15 は C17（性質ベース）に含まれる。C01・C02 は C18 に含まれる。性質ベースは決まりで必要なため、例の側をまとめる候補（ただし C12・C13 のスクリプトの URL・外部の URL は C17 の入力の範囲に無いため残す）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- C09〜C15 の空の名前（C10）は、C08（空・種類なし → list）と対になる確かめ。

### カードの移り先の道（`firstNavigablePath`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[項目の形]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 移れる項目（子なし） | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 子を持つ移れる項目 |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 移れないグループの下に、入れ子の移れる子孫と兄弟 |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.4 | └ 移れない子だけのグループ |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.5 | └ 子の無い移れない項目 |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.6 | └ スキーマ名がスクリプトの URL、テーブル名が `//` と `?`・`#` を含む移れる子 |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.7 | └ ランダムな木（深さ4まで、道に使えない文字を含む名前） |   |   |   |   |   |   | ◯ | ◯ | ◯ |
| OU | OU-1 | **[道]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 自分の道 | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 深さ優先で最初の移れる子孫の道 |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ null |   |   |   | ◯ | ◯ |   |   |   |   |
| OU | OU-1.4 | └ `/tables?` で始まる決まった形で、`//evil` を含まない |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.5 | └ 行きがけの順の最初の移れる道、無ければ null |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ 根が移れれば、子があっても自分の道 |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.7 | └ 子を読む回数が木の項目の数以下 |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `firstNavigablePath#returns the own path of an openable item` [UI]
- C02: `firstNavigablePath#returns the own path of an openable item that has children` [UI]
- C03: `firstNavigablePath#returns the first openable descendant of a group in depth-first order` [UI]
- C04: `firstNavigablePath#returns null when nothing can be opened (an unexpected shape)`（移れない子だけ） [UI]
- C05: 同上（子なし） [UI]
- C06: `firstNavigablePath#builds a path from the encoded fixed form only, whatever the names are` [UI]
- C07: `firstNavigablePath properties#returns the first openable path in pre-order, or null when there is none` [Prop]
- C08: `firstNavigablePath properties#returns the own path for an openable item, even with children` [Prop]
- C09: `firstNavigablePath properties#never visits more items than the tree has` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C05 は C07（性質ベース）に含まれ、C02 は C08 にも含まれる。性質ベースは決まりで必要なため、例の側をまとめる候補。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C03 は `buildHomeCards` の表の C01（フォルダは最初の移れる子孫の道）と同じ入力の形を、使う側で確かめる（層は同じ）。
- C06 の道の形の確かめは `toTablePlaceholderPath` の表と重なる（そちらを参照）。

### サイドバーの管理の項目と利用者のメニュー（`navigationItems`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 管理の区画の項目を選ぶ（`selectAdminSidebarItems`） | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.2 | └ 利用者のメニューを作る（`buildUserMenuItems`） |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[ログインの状態]** |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 管理者 | ◯ |   | ◯ |   |   |   |   |
| IN | IN-2.2 | └ 管理者でない |   | ◯ |   |   | ◯ | ◯ |   |
| IN | IN-2.3 | └ ログインしていない |   |   |   | ◯ |   |   | ◯ |
| IN | IN-3 | **[登録]** |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 順の入り混じった2つの機能の項目 | ◯ | ◯ |   | ◯ | ◯ |   | ◯ |
| IN | IN-3.2 | └ 登録なし |   |   | ◯ |   |   |   |   |
| IN | IN-3.3 | └ path の項目と action の項目が入り混じる |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ order の昇順の管理の項目 | ◯ |   |   |   |   |   |   |
| OU | OU-1.2 | └ 空 |   | ◯ | ◯ | ◯ |   |   | ◯ |
| OU | OU-1.3 | └ order の昇順の利用者のメニュー |   |   |   |   | ◯ |   |   |
| OU | OU-1.4 | └ path と action の項目を一緒に order で並べ、path を保つ |   |   |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01: `navigationItems#selects the ADMIN section items in ascending order for administrators` [UI]
- C02: `navigationItems#selects no items for logged-in non-administrators` [UI]
- C03: `navigationItems#selects nothing when nothing is registered` [UI]
- C04: `navigationItems#shows no items when logged out`（管理の項目） [UI]
- C05: `navigationItems#sorts user menu items by order` [UI]
- C06: `navigationItems#sorts path items and action items together by order` [UI]
- C07: `navigationItems#shows no items when logged out`（利用者のメニュー） [UI] — 1つの it の2つの関数を列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C04 は同じ OU（管理の項目が空）で、入力が管理者でない・ログインしていないの違い。`buildNavSections` の表の管理の区画の確かめ（管理者でない・ログインしていない）とも重なる（そちらを参照）。
- 重複候補: C05 と C06 はどちらも order の昇順の並べ替え。C06 が path の項目を足した形で C05 を含むため、C05 はまとめる候補。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。

### 業務データの道の組み立てと読み取り（`tablePlaceholderPath`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[関数]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 置き場の道を作る（`toTablePlaceholderPath`） | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 問い合わせを読む（`readTablePlaceholderParams`） |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |   |
| IN | IN-1.3 | └ 業務データの4つの道を作る（`toTablePath`） |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-1.4 | └ 業務データの道かを判定する（`isTablePath`） |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[入力]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 普通の名前と項目の ID |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ 項目の ID が無い | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 項目の ID が null |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 項目の ID が空 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 道や問い合わせに使う文字・スクリプトの URL・外部の URL・日本語を含む13の名前 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ ランダムな空でない名前（項目の ID は null も） |   |   |   |   | ◯ |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.7 | └ 先頭に `?` のある問い合わせ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 先頭に `?` が無く、符号にした空白を含む問い合わせ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.9 | └ schema か table が無いか空（5つの問い合わせ） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.10 | └ item が空 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.11 | └ 4つの業務データの道 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.12 | └ 末尾の `/`・似た名前・大文字・`/`・下の道（6つ） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[作った道]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ item を省いた道 | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ `/tables?` で始まり `#` を含まず、読み戻すと同じ名前 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 同じオリジンの `/tables` で、読み戻すと同じ名前 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 一覧・行・作成・更新の4つの道が同じ問い合わせを持ち、一覧で item なしは置き場の道と同じ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.6 | └ 同じオリジンの各画面の道で、業務データの道と判定され、読み戻すと同じ名前 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[読んだ値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 名前と項目の ID をそのまま読む |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 符号を戻した名前と、項目の ID が null |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ テーブルが null |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.4 | └ 項目の ID が null |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3 | **[判定]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ true |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.2 | └ false |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C02〜C04: `toTablePlaceholderPath#omits the item when it is missing or empty`（無い・null・空） [UI]
- C05: `toTablePlaceholderPath#always starts with /tables? and reads back the same names for tricky names` [UI] — 13の名前で同じ OU を繰り返すため1列
- C06: `toTablePlaceholderPath#round-trips any non-empty names (property)` [Prop]
- C07: `readTablePlaceholderParams#reads the names as they are, with or without the leading question mark`（`?` あり） [UI]
- C08: 同上（`?` なし・符号の空白） [UI]
- C09: `readTablePlaceholderParams#returns no table when schema or table is missing or empty`（5つの問い合わせ） [UI] — 同じ OU の繰り返しのため1列
- C10: 同上（item が空） [UI]
- C11: `toTablePath#builds the four business data paths with the same query` [UI]
- C12: `toTablePath#keeps every path inside the app and reads back the names (property)` [Prop]
- C13: `isTablePath#accepts only the four business data paths exactly`（受け付ける4つ） [UI]
- C14: 同上（受け付けない6つ） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C12 は同じ性質（ランダムな名前で道がアプリの中にとどまり、読み戻すと同じ名前）。C12 は `toTablePath` の4つの画面に広げたもので、一覧の画面では `toTablePath('list', …)` が C06 の `toTablePlaceholderPath` と同じ道になる（C11 の最後の確かめ）。性質ベースは決まりで必要なため、C06 を C12 にまとめる候補。 → 残した（まとめない）: どちらも性質ベースのテスト（決まりで必要）で、対象の関数が違う（`toTablePlaceholderPath`・`toTablePath`）。
- 重複候補: C05 は C06 に含まれるが、名指しの13の名前（スクリプトの URL など）は C06 のランダムな文字列では出にくいため残す価値あり。
- 消した: C01 `toTablePlaceholderPath#builds the path with schema, table and item in the query`（残す側は C11）。`toTablePlaceholderPath` は `toTablePath('list', …)` をそのまま呼ぶだけで、C11 が同じ入力で同じ道を確かめ、最後の確かめで2つの関数の道が同じことも見る。
- `firstNavigablePath` の表の C06 も、この関数の道の形（`/tables?` で始まる）を使う側で確かめる。

### 開閉の状態の保存と照らし合わせ（`navExpansion`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[保存と読み出し（sessionStorage）]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ID の集まりを保存して読む | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 保存の後に空の集まりを保存 |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 値が無い |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 壊れた値（JSON でない・文字列・オブジェクト・数値の配列・null を含む配列・null） |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 読み・書き・消しのすべてで例外 |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 保存の後に消す |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2 | **[照らし合わせ（`pruneExpanded`）]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 今の木に無い業務の ID と、業務以外の ID |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.2 | └ 落とすものが無い |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.3 | └ 木が空 |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3 | **[先祖を足す（`addAncestors`）]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 開いていない先祖 |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.2 | └ 先祖がすべて開いている |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.3 | └ 先祖が無い |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[保存と読み出し]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ ID だけの JSON の配列で保存し、同じ集まりを読む | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 鍵を消す（空を書かない） |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 空の集まりを読む |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ 例外を外へ出さない |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2 | **[集まり]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 木に無い業務の ID だけを落とし、ほかは残す |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.2 | └ 同じ集まりのオブジェクトを返す |   |   |   |   |   |   |   | ◯ |   |   | ◯ | ◯ |
| OU | OU-2.3 | └ 業務の ID をすべて落とす |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.4 | └ 先祖を足し、ほかの ID を残す |   |   |   |   |   |   |   |   |   | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `saving and loading the expanded ids#saves only the ids as a JSON array and loads them back` [UI]
- C02: `saving and loading the expanded ids#removes the key instead of writing an empty set` [UI]
- C03: `saving and loading the expanded ids#reads a broken or missing value as empty`（値なし） [UI]
- C04: 同上（壊れた6つの値） [UI] — 同じ OU の繰り返しのため1列
- C05: `saving and loading the expanded ids#ignores storage errors when reading, writing and clearing` [UI]
- C06: `saving and loading the expanded ids#removes the key on clear` [UI]
- C07: `pruneExpanded#drops business ids that are not in the current tree and keeps the others` [UI]
- C08: `pruneExpanded#returns the same set when nothing is dropped` [UI]
- C09: `pruneExpanded#drops every business id for an empty tree` [UI]
- C10: `addAncestors#adds the ancestors and keeps the other ids` [UI]
- C11: `addAncestors#returns the same set when every ancestor is already open, so closed branches stay closed`（すべて開いている） [UI]
- C12: 同上（先祖なし） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C06 は同じ OU（鍵を消す）で、入力が「空を保存」と「消す」。入口の関数が違うため重複ではない。
- 表示の設定の保存（`browserStorage`）の表にも、壊れた値・例外を無視する確かめがある（保存の置き場が別のため重複ではない）。

### 読み直しのきっかけ（`useReloadTriggers`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[きっかけ]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ログインした最初の描画 | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ログインの状態の知らせ |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ 道の移動 |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.4 | └ 問い合わせだけの移動 |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.5 | └ 追加の鍵の変化 |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.6 | └ 道と問い合わせを一度に変える移動 |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.7 | └ 1回の描画で追加の鍵を2回変える |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.8 | └ `/logout` への移動、ログアウト、ログアウト中の道の移動 |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[呼び出し]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 1回増える | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-1.2 | └ 最初の1回から増えない |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `useReloadTriggers#fires once at login and again for a login notice, a path, a query and the extra key`（最初・知らせ・道・問い合わせ・追加の鍵） [UI] — 一連の流れだが、きっかけごとに回数を確かめるため列に分けた
- C06: `useReloadTriggers#merges a path and query change, and two extra changes of one render, into one call each`（道と問い合わせ） [UI]
- C07: 同上（追加の鍵を2回） [UI]
- C08: `useReloadTriggers#does not fire on /logout or while logged out` [UI] — 最後の回数だけを確かめるため1列

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C03 と C08 の `/logout` は、`WorkRoleProvider` の表の C03（ログインの知らせ・道の移動で読み直し、`/logout` では読み直さない）と同じきっかけを、使う側の層で確かめる。`WorkRoleProvider` がこの口を使うなら、そちらは読み直しの間の値を保つ確かめに絞る候補。[要確認: `WorkRoleProvider` がこの口を使っているか]
- `BusinessNavigationProvider` の表の読み直しの確かめとも同じ考え方（そちらを参照）。
- C08 はきっかけ3つを続けて行い最後の回数だけを見るため、どのきっかけで呼ばれなかったかを分けて確かめていない。

### 業務のメニューの API（`getNavigation`・`parseNavigation`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 読み出し（`getNavigation`） | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 形の確かめ（`parseNavigation`）を直に呼ぶ |   |   |   | ◯ | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 200・知らない項目（他の言語・ロール・接続の値など）を含む木 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 200・空で NOT_CONFIGURED |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 200・空で NOTHING_VISIBLE |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ アイコンが null の項目 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 壊れた本文（知らない空の理由・型の違う項目・欠けた項目・子の形の誤り・null など11） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 500・INTERNAL_ERROR |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 通信の例外 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3 | **[テーブルの種類（tableKind）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ TABLE |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3.2 | └ VIEW |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3.3 | └ null |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.4 | └ 知らない値（SYNONYM） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.5 | └ 小文字の table |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.6 | └ 数値 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.7 | └ 項目が無い（古い応答） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[要求]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ GET `/api/me/navigation`（定数と一致） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 知っている項目だけを写し、tableKind は null | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 空の一覧と空の理由 |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ アイコンを空の名前にする |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 形の確かめが undefined で、読み出しは通信の失敗として拒否 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ status を持つ API の失敗 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ 通信の失敗として拒否 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.7 | └ tableKind をそのまま読む |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| OU | OU-2.8 | └ tableKind を null として読み、応答は拒否しない |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `navigationApi#reads the menu without parameters and copies only the known fields` [UI]
- C02: `navigationApi#reads an empty menu with each empty reason`（NOT_CONFIGURED） [UI]
- C03: 同上（NOTHING_VISIBLE） [UI] — for の繰り返しを値ごとに列に分けた
- C04: `navigationApi#reads a null icon as an empty name for the screen to replace` [UI]
- C05: `navigationApi#treats an unknown empty reason and broken nodes as a network failure` [UI] — 11の本文で同じ OU を繰り返すため1列
- C06: `navigationApi#passes a failed response as the API error`（500） [UI]
- C07: 同上（通信の例外） [UI]
- C08〜C13: `navigationApi tableKind (Intent 261102-timezone-ui-polish U5, D9)#reads tableKind %j as %j without rejecting the response`（`it.each` の6組） [UI]
- C14: `navigationApi tableKind#reads an item without tableKind as null (an old response)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 は、`workRoleApi` の表の C05〜C12 と同じく、1つの本文で `parseNavigation` と `getNavigation` の両方を確かめる（同じ層の重なり。まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C14 と C10 は同じ OU（tableKind が null）で、入力が「項目なし」と「null」。古い応答との互換の確かめのため重複ではない。
- C07 の通信の例外は ApiClient の確かめと重なりうる。[要確認: ApiClient の側に同じ確かめがあるか（この PCL の範囲外の `shared/` のテスト）]

### 業務のメニューの状態（`BusinessNavigationProvider`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[置き方・ログインの状態]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ Provider を置かない | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ログイン済み |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-1.3 | └ ログイン済みからログアウト（開閉の記録あり） |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[きっかけ]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ログインした後の最初の読み出し（遅れて届く） |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 道の移動 |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 作業ロールの切り替え |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ 読み直し |   |   |   |   | ◯ |   |   | ◯ | ◯ |   |
| IN | IN-2.5 | └ 切り替えの後の読み直しが失敗し、さらに読み直す |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.6 | └ 切り替えの後、同じ作業ロールでの読み直しが失敗 |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3 | **[答え]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 読み直しが遅れ、その後失敗 |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3.2 | └ 最初の読み出しが失敗 |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.3 | └ 新しい答えが古い答えより先に届く |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[状態と木]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ idle で、要求を送らない | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ loading の後 loaded、作業ロールの GET 1回・メニュー 1回 |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 道の移動ごとに作業ロールとメニューを1回ずつ読む |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ PUT 1回・作業ロールとメニューを1回ずつ読み直し、新しい木 |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ reloading の間も、失敗した後も、前の木を保つ |   |   |   |   | ◯ |   | ◯ |   |   |   |
| OU | OU-1.6 | └ 前のロールの木を落として load-error、読み直しで新しい木 |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.7 | └ load-error から読み直しで loaded |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.8 | └ 古い答えを捨てる |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.9 | └ idle に戻り、木と保存した開閉の記録を消す |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `BusinessNavigationProvider#returns idle values without requests when no provider is placed` [UI]
- C02: `BusinessNavigationProvider#reads after login and sends two requests per path change`（最初の読み出し） [UI]
- C03: 同上（道の移動） [UI] — 同じ描画の続きだが、きっかけごとに列に分けた
- C04: `BusinessNavigationProvider#reloads once more after a switch: one PUT and two reloads` [UI]
- C05: `BusinessNavigationProvider#keeps the previous tree while reloading and when a reload fails` [UI] — 一連の流れのため1列
- C06: `BusinessNavigationProvider#drops the tree of the previous role and shows load-error when the reload after a switch fails` [UI] — 一連の流れのため1列
- C07: `BusinessNavigationProvider#keeps the tree when a later reload with the same work role fails after a switch` [UI]
- C08: `BusinessNavigationProvider#shows load-error for a failed first load and recovers with reload` [UI]
- C09: `BusinessNavigationProvider#drops an older answer that arrives after a newer one` [UI]
- C10: `BusinessNavigationProvider#drops the tree and the saved expanded ids when logged out` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05 と C07 は同じ OU（読み直しが失敗しても前の木を保つ）。C07 は切り替えの後でも同じ作業ロールなら保つ、という C06 との境目の確かめで、入力が違うため重複ではない。
- 重複候補: C08・C09・C10 は、`WorkRoleProvider` の表の C05・C04・C13 と同じ形の確かめ（最初の失敗・古い答え・ログアウト）を別の状態に対して行う。共通の読み込みの仕組みがあるなら、片方へまとめる候補。[要確認: 2つの Provider が読み込みの状態の仕組みを共有しているか] → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C03 の道の移動による読み直しは、`useReloadTriggers` の表の C03 と同じきっかけ（使う側の層）。
- C10 の開閉の記録の消去は、`navExpansion` の表の C06（消す）を使う側で確かめる。

### サイドバーの区画（`buildNavSections`）（区画と項目）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ログインしていない | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 管理者 |   | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ 管理者でない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ ランダム（管理者かどうか。性質6は両方で作り比べる） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[業務のメニュー]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ loaded・入れ子の木（子も道も無い項目を含む） | ◯ | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ loading |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ loaded・空 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ idle |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ load-error |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ reloading・前の木 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ loaded・両方の言語・英語だけ・空白だけ・名前なしのフォルダの項目 |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ loaded・許す名前・知らない名前・空・大文字違いのアイコン |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ loaded・指定のアイコン・TABLE・子のある VIEW・フォルダ・種類なし |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ loaded・ランダムな木（深さ5まで、マークアップやスクリプトの URL を含む名前、道に使えない文字の名前） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[管理の登録・言語]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 順の入り混じった3項目（アイコンの無い項目を含む） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 実際の6項目と同じアイコンの6項目 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3.3 | └ ランダムな管理の登録 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3.4 | └ 表示の言語 ja |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ 表示の言語 en |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1 | **[区画]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 区画なし | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ ホーム・業務・管理の順で、見出しは業務と管理だけ。ホームの項目と、order の順の管理の項目（アイコンなしは list） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ ホームだけ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ ホームと管理だけ（業務の区画なし） |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 管理の区画は管理者だけで、業務の区画は管理者かどうかで変わらない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.6 | └ 項目の無い区画を作らず、子も道も無い項目を作らない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2 | **[業務の項目]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ `biz:` の ID で写し、子も道も無い項目を落とし、道は置き場の道、businessIds は行きがけの順 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 道の無い項目1つ（読み込めない旨） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 前の木を保つ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 日本語・英語・テーブルの名前・「名前なし」の順で名前を選ぶ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ 英語・日本語・テーブルの名前・「名前なし」の順で名前を選ぶ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ 許す名前は残し、ほかは list |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.7 | └ 指定・table・view・folder・list の順で決まり、子は list |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.8 | └ 親子の形と応答の順を保つ（`biz:` の ID） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.9 | └ 業務の道は `/tables?` で、読み戻すと元の名前と ID |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.10 | └ 業務の項目のアイコンは `resolveItemIcon` と同じ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3 | **[管理の項目・全体]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 6項目がそれぞれ登録のアイコンを保つ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3.2 | └ 業務以外の道はホームか登録の道だけで、同じオリジン |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.3 | └ アイコンはすべて許す一覧の名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C01: `buildNavSections#returns no sections when logged out` [UI]
- C02: `buildNavSections#orders home, business and admin sections with headings only on the last two` [UI]
- C03: `buildNavSections#has no admin section for non-admins and no business section while loading or empty`（管理者でない） [UI]
- C04: 同上（空） [UI]
- C05: 同上（idle） [UI] — 1つの it の3つの入力を列に分けた
- C06: `buildNavSections#copies the business tree with the biz: prefix and drops items without children or a link` [UI]
- C07: `buildNavSections#shows one item without a link when the first load failed` [UI]
- C08: `buildNavSections#keeps the previous tree while reloading` [UI]
- C09: `buildNavSections#chooses the label of the display language, then the other language, the table name and untitled`（ja） [UI]
- C10: 同上（en） [UI]
- C11: `buildNavSections#replaces unknown, empty and wrongly cased icons with list` [UI]
- C12: `buildNavSections#decides the business icon in the order of D10: specified icon, table kind, folder, list` [UI]
- C13: `buildNavSections#keeps a different registered icon for each admin item of the real six features` [UI]
- C14: `buildNavSections properties#1. keeps the parent-child structure and the order of the response with biz: ids` [Prop]
- C15: `buildNavSections properties#2. builds only home, /tables or registered links, and /tables links read back the same names` [Prop]
- C16: `buildNavSections properties#3. uses only icons of the allowed list` [Prop]
- C17: `buildNavSections properties#3b. gives every business item the icon decided by resolveItemIcon (D10)` [Prop]
- C18: `buildNavSections properties#5. leaves no item without children and a link, and no headed section without items` [Prop]
- C19: `buildNavSections properties#6. shows the admin section only to admins, and the business section regardless of admin` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C11 と C12 はどちらも業務の項目のアイコンの決め方を、`resolveItemIcon` を通して確かめる。C17（性質ベース）が「業務の項目のアイコンは `resolveItemIcon` と同じ」を確かめ、`resolveItemIcon` の表がその決め方を網羅するため、C11・C12 は配線の確かめとして1つにまとめる候補（C11 は C12 の後にできた古い形の確かめと読める）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C06 は C14（親子の形と順）と C18（子も道も無い項目を落とす）に含まれる。性質ベースは決まりで必要なため、例の C06 をまとめる候補（businessIds の確かめは C06 だけ）。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C03 は C19 に含まれ、`navigationItems` の表の C02（管理者でない → 管理の項目なし）とも同じ組。
- 残した: C09・C10 の名前の選び方は、`buildHomeCards` の表の C08・C09 と同じ共通の関数（`resolveNavLabel`）を通る。C09・C10 は「名前なし」までの順をすべて見る側で、呼ぶ側の経路も違うため消さない。
- 重複候補: C13 は「実際の登録（`realRegistrations`）」の表の C03 とアイコンの組が同じ（実際の登録を使わず、同じアイコンの並びを作って確かめる）。登録の値が変わると食い違うため、まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。

### サイドバーの区画（`buildNavSections`）（今の項目）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[今の場所]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `/` | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 登録に無い道 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 管理の項目の道そのもの |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 管理の項目の道の下の道 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 長い方の管理の項目の道 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 管理の項目の道に文字が続く（区切りでない） |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ `/tables`・item が最上位の移れる項目 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ `/tables`・item が木に無い |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.9 | └ `/tables`・item なし |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.10 | └ `/tables`・item が別のテーブルの項目 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.11 | └ `/tables`・テーブルが木に無い |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.12 | └ `/tables`・問い合わせなし |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.13 | └ `/tables/row` |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.14 | └ `/tables/new` |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.15 | └ `/tables/edit` |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.16 | └ `/tables/other` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.17 | └ ランダムな場所（ホーム・管理の道・`/tables` と問い合わせ・詳細などの道・任意の文字）とランダムな木 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1 | **[今の項目と祖先]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ ホームだけ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 今の項目なし（祖先も空） |   | ◯ |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   | ◯ |   |   |
| OU | OU-1.3 | └ その管理の項目 |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 長い方の管理の項目 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ item の項目で、祖先なし |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ テーブルに当たる行きがけの順で最初の項目と、その祖先 |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ item の項目と、その祖先 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.8 | └ 今の項目は多くて1つで、祖先を開けば届く（無ければ祖先は空） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.9 | └ `/tables` では item の項目か最初の項目、ほかの道では業務の項目は今の項目にならない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `buildNavSections#marks home as current only at /`（`/`） [UI]
- C02: 同上（登録に無い道） [UI]
- C03〜C06: `buildNavSections#marks the admin item with the longest path matching at a path boundary`（4つの道） [UI] — 道ごとに列に分けた
- C07〜C12: `buildNavSections#marks the business item named by item, or the first in pre-order, and returns its ancestors`（6つの問い合わせ） [UI] — 問い合わせごとに列に分けた
- C13〜C15: `buildNavSections#keeps the business item current on the detail, create and update paths (U3 D1, AC1.1.6)`（詳細・作成・更新） [UI] — for の繰り返しを道ごとに列に分けた
- C16: 同上（`/tables/other`） [UI]
- C17: `buildNavSections properties#4. marks at most one current item and opening its ancestors makes it reachable` [Prop]
- C18: `buildNavSections properties#7. chooses the item named by item, otherwise the first in pre-order for the table` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C07〜C12 は C18（性質ベース）に含まれる。性質ベースは決まりで必要なため、例の側をまとめる候補。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C08 と C09 は同じ OU（最初の項目と祖先）で、入力が「item が木に無い」と「item なし」。別の入力の分類のため残す。
- [要確認: C18 の性質7は「`/tables` 以外の道では業務の項目は今の項目にならない」と確かめるが、場所の生成に `/tables/row`・`/tables/new`・`/tables/edit` を含む。C13〜C15 は詳細・作成・更新の道でも業務の項目を今の項目にすると確かめるため、ランダムな名前が木のテーブルに当たった場合は2つの確かめが食い違いうる（場所の生成の名前は4文字までのランダムな文字のため、当たる見込みは小さい）]

### サイドバーの区画（`buildNavSections`）（項目を押したとき）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[押し方]** |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 業務の項目を押す（修飾なし） | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ Ctrl を押しながら |   | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ Cmd を押しながら |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ Shift を押しながら |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ Alt を押しながら |   |   |   |   | ◯ |   |   |
| IN | IN-1.6 | └ 中のボタン |   |   |   |   |   | ◯ |   |
| IN | IN-1.7 | └ ホームの項目を、主のボタンで修飾をすべて off にして押す |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[押す項目]** |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ホーム・業務・管理の3つ |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 既定の動きを止め、その道へ画面の中で移る | ◯ |   |   |   |   |   | ◯ |
| OU | OU-1.2 | └ 既定の動きを止めず、画面の中の移動もしない（ブラウザに任せる） |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |

#### 2. 列とテストの対応表
- C01: `buildNavSections#navigates without reloading when a link is clicked` [UI]
- C02〜C06: `buildNavSections#leaves a click with %s to the browser without preventDefault or navigate`（`it.each` の Ctrl・Cmd・Shift・Alt・中のボタン） [UI]
- C07: `buildNavSections#still navigates for a plain primary-button click with every modifier off` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C07 は同じ OU（既定の動きを止めて画面の中で移る）。C07 は修飾を明示に off にし、ホームの項目で確かめる。C01 は修飾の項目を持たない事象で業務の項目を押す。どちらも「修飾なしの主のボタン」の場合で、同じ層の近い重なり（まとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。

## 表示の設定（display-settings）

### OS の配色の購読（`colorScheme`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[OS の配色・操作]** |   |   |   |   |   |
| IN | IN-1.1 | └ dark で読む | ◯ |   |   |   |   |
| IN | IN-1.2 | └ light に変えてから読む |   | ◯ |   |   |   |
| IN | IN-1.3 | └ 聞き手を登録して dark に変える |   |   | ◯ |   |   |
| IN | IN-1.4 | └ 登録を外してから dark に変える |   |   |   | ◯ |   |
| IN | IN-1.5 | └ matchMedia が無いブラウザで読み、登録して外す |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |
| OU | OU-1.1 | └ dark（true） | ◯ |   |   |   |   |
| OU | OU-1.2 | └ light（false） |   | ◯ |   |   | ◯ |
| OU | OU-1.3 | └ 聞き手を1回呼ぶ |   |   | ◯ |   |   |
| OU | OU-1.4 | └ 聞き手を呼ばず、登録が0件 |   |   |   | ◯ |   |
| OU | OU-1.5 | └ 外す関数が例外を出さない |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `colorScheme#reads the current OS color scheme`（dark） [UI]
- C02: 同上（light に変えた後） [UI] — 同じ it の続きだが、状態ごとに列に分けた
- C03: `colorScheme#announces changes of the OS color scheme` [UI]
- C04: `colorScheme#stops announcing after unsubscribing` [UI]
- C05: `colorScheme#treats a browser without matchMedia as light` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。`DisplaySettingsProvider` の表の OS の配色に従う確かめが、この購読を使う側で確かめる（そちらを参照）。

### ブラウザのタイムゾーン（`readBrowserTimeZone`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ブラウザが返す名前]** |   |   |   |   |
| IN | IN-1.1 | └ 解釈できる名前 | ◯ |   |   |   |
| IN | IN-1.2 | └ 解釈できない名前 |   | ◯ |   |   |
| IN | IN-1.3 | └ 名前なし |   |   | ◯ |   |
| IN | IN-1.4 | └ 処理の既定のタイムゾーン（TZ）を2つの値に変える |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |
| OU | OU-1.1 | └ その名前 | ◯ |   |   |   |
| OU | OU-1.2 | └ UTC |   | ◯ | ◯ |   |
| OU | OU-1.3 | └ TZ に従った名前 |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `readBrowserTimeZone#returns the name the browser reports when it can be interpreted` [UI]
- C02: `readBrowserTimeZone#returns UTC when the browser reports a name that cannot be interpreted` [UI]
- C03: `readBrowserTimeZone#returns UTC when the browser reports no name` [UI]
- C04: `readBrowserTimeZone#follows the machine default time zone of the process` [UI] — 2つの値を続けて読むため1列

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 は `decideDisplayTimeZone` の表の C05（ブラウザの名前が解釈できない → UTC）と同じ扱いを別の関数で確かめる。`decideDisplayTimeZone` がこの関数の答えを受け取る形なら、二重の守り（重複ではない）。

### 表示のタイムゾーンの決め方（`decideDisplayTimeZone`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[保存した名前]** |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 解釈できる名前 | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ 無い |   | ◯ |   |   | ◯ |   |   |
| IN | IN-1.3 | └ 解釈できない地域の名前 |   |   | ◯ |   |   | ◯ |   |
| IN | IN-1.4 | └ 時差の形（`+09:00`） |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ ランダム（null を含む） |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[ブラウザの名前]** |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 解釈できる名前 | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-2.2 | └ 解釈できない名前 |   |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ 空 |   |   |   |   |   | ◯ |   |
| IN | IN-2.4 | └ ランダム |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[決まるタイムゾーンと出どころ]** |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 保存した名前・saved | ◯ |   |   |   |   |   |   |
| OU | OU-1.2 | └ ブラウザの名前・browser |   | ◯ |   |   |   |   |   |
| OU | OU-1.3 | └ ブラウザの名前・saved-unresolvable |   |   | ◯ |   |   |   |   |
| OU | OU-1.4 | └ 出どころが saved-unresolvable |   |   |   | ◯ |   |   |   |
| OU | OU-1.5 | └ UTC・browser |   |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ UTC・saved-unresolvable |   |   |   |   |   | ◯ |   |
| OU | OU-1.7 | └ 必ず解釈できる名前（200 回） |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `decideDisplayTimeZone#uses the saved name when this browser can interpret it` [UI]
- C02: `decideDisplayTimeZone#uses the browser time zone when nothing is saved` [UI]
- C03: `decideDisplayTimeZone#falls back to the browser time zone and says so when the saved name cannot be interpreted`（地域の名前） [UI]
- C04: 同上（時差の形） [UI]
- C05: `decideDisplayTimeZone#falls back to UTC when the browser name cannot be interpreted either`（保存なし） [UI]
- C06: 同上（保存した名前も解釈できない） [UI]
- C07: `decideDisplayTimeZone#always decides a name this browser can interpret` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C05・C06 の「UTC になる」は C07（必ず解釈できる名前）に含まれるが、出どころ（source）の値は C07 が確かめないため残す。
- `DisplayTimeZoneProvider` の表が、この関数の出どころを使う側で確かめる（そちらを参照）。

### 表示のタイムゾーンの API（`fetchDisplayTimeZone`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 表示の設定の全体（displayTimeZone を含む） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ displayTimeZone が null |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 上限ちょうどの長さの名前 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 65 文字の名前 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 項目が無い |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 数値 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ 真偽値 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ オブジェクト |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.9 | └ 配列 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.10 | └ 本文が配列 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.11 | └ 本文が文字列 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.12 | └ 本文が null |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.13 | └ JSON でない本文 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.14 | └ API の口が失敗 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ GET `/api/me/preferences` を呼び、displayTimeZone だけを返す | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ null（未設定） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ その名前 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 形の誤り（`DisplayTimeZoneShapeError`）で拒否 |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-1.5 | └ 口の失敗をそのまま拒否 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `fetchDisplayTimeZone#reads only displayTimeZone from GET /api/me/preferences` [UI]
- C02: `fetchDisplayTimeZone#accepts null as unset` [UI]
- C03: `fetchDisplayTimeZone#accepts a name of exactly the maximum length` [UI]
- C04〜C12: `fetchDisplayTimeZone#rejects %s as a shape error`（`it.each` の9組） [UI]
- C13: `fetchDisplayTimeZone#rejects a body that is not JSON as a shape error` [UI]
- C14: `fetchDisplayTimeZone#passes a failure of the API client through unchanged` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C04 は長さの境界の対（上限ちょうど・上限＋1）で、意図した境界値。C04 は 65 文字を直に書き、C03 は定数を使う。[要確認: 上限の定数が 64 で、C04 の 65 が「上限＋1」と一致すること（定数が変わると C04 の意味がずれる）]

### 見た目の設定の読み取り（`appearanceLoad`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼び方・ログイン]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 2回続けて呼ぶ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ログイン中（アクセストークンあり） |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 答えが届く前と後に、届いたかを尋ねる（解決済みの値でも尋ねる） |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[応答]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 200・許す値の2項目 | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 200・許さない値の項目と知らない項目を含む |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 500 |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 通信の失敗 |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.5 | └ 200・JSON でない本文 |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.6 | └ 200・配列の本文 |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.7 | └ 200・null の本文 |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.8 | └ 200・1項目 |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 同じ約束を返し、`/api/appearance` へ要求は1回 | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ Authorization の見出しを付けない |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 許す項目だけを返す | ◯ |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ 何も当てない（`NO_APPEARANCE`） |   |   |   | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.5 | └ 例外にならず空のオブジェクト |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-1.6 | └ 届く前は undefined、届いた後と解決済みの値はその値 |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `startAppearanceLoad#sends the request only once even when called twice` [UI]
- C02: `startAppearanceLoad#does not send the access token even while logged in` [UI]
- C03: `startAppearanceLoad#applies only the allowed items` [UI]
- C04〜C06: `startAppearanceLoad#applies nothing for a server error, a network failure or a body that is not JSON`（500・通信の失敗・JSON でない） [UI] — 1つの it の3つの入力を列に分けた
- C07: `startAppearanceLoad#never ends with an exception for a body of the wrong shape`（配列） [UI]
- C08: 同上（null） [UI]
- C09: `startAppearanceLoad#tells whether the answer has already come` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04〜C06 と C07・C08 は、どれも「失敗しても例外にならない」を確かめるが、返す値が `NO_APPEARANCE` と `{}` で分かれる。[要確認: 形の誤りと失敗で返す値を分けている意図]
- C02 は認証の値を外へ出さない確かめ（決まりで必要）。

### ブラウザの保存（`browserStorage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 3つの軸を保存して読む | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 3つの軸と知らない項目（トークン）を保存 |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 3つの軸の保存の後に言語だけを保存 |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 一部の項目だけの保存に言語だけを保存 |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.5 | └ 保存した値からデザインシステムの写しを書き直す（写しが古い） |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.6 | └ 保存なし・OS が dark で写しを書き直す |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.7 | └ 壊れた保存・OS が light で写しを書き直す |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.8 | └ テーマが system の保存・OS が dark で写しを書き直す |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.9 | └ 保存・言語の保存・写しの書き直しを続けて行う |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.10 | └ ブラウザの保存が読みも書きも例外 |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[保存の中身]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 同じ3つの軸を読む | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 3つの項目の名前だけで、トークンを含まない |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 言語だけ変わり、ほかの項目は残る（返す値も同じ） |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 言語が足され、無い項目は無いまま |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[デザインシステムの写し]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 保存した値のテーマと文字の大きさ |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.2 | └ OS の配色のテーマと md |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.3 | └ OS の配色のテーマ |   |   |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-2.4 | └ ブランドと書体の鍵は書かない |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[例外]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 例外を外へ出さず、読みは空、言語の保存は言語だけを返す |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `browserStorage#saves the three axes and reads them back` [UI]
- C02: `browserStorage#writes only the three item names of the display settings` [UI]
- C03: `browserStorage#saves only the language, keeping the other items and leaving missing items missing`（3つの軸あり） [UI]
- C04: 同上（一部の項目だけ） [UI]
- C05: `browserStorage#rewrites the design system copies from the U4 key before the first render` [UI]
- C06〜C08: `browserStorage#rewrites the copies with the OS color scheme and md when the U4 key is missing or broken`（保存なし・壊れた保存・system） [UI] — 1つの it の3つの入力を列に分けた
- C09: `browserStorage#never writes the brand and font family keys of the design system` [UI]
- C10: `browserStorage#does not throw when the browser storage throws` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と `displaySettingsStore` の表の C03（言語だけを保存）は、同じ「言語だけを書き、ほかを残す」を下の層（保存）と上の層（置き場）で確かめる。置き場の側は見本の扱いを足すため価値あり。
- C10 は `navExpansion` の表の C05（保存の例外を無視）と同じ考え方（置き場が別）。

### 表示の設定の置き場（`displaySettingsStore`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ブラウザの保存の値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 読んだ後に保存の値が外で変わり、置き場を初期化する | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ほかのタブで文字の大きさが変わった（置き場は知らない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 見本の表示の後に3つの設定を保存（聞き手あり） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ テーマと言語の見本の表示の後に言語だけを保存 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 見本を消した後に言語だけを保存 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ ja・en 以外の言語を保存 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 同じログインの状態で見本の軸を足す |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 別のログインの状態で見本を出す |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ ja・en 以外の言語の見本 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 古いログインの状態の結び付きを捨てる |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ サーバーの設定を結び付ける（知らない文字の大きさを含む） |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ 同じ・別のログインの状態で古い結び付きを捨てる |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.11 | └ 利用者の設定を覚える |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.12 | └ ブラウザの言語・保存の言語・当てた言語を順に変える |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.13 | └ 言語の決め方を ApiClient に入れて要求を送る |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3 | **[自分のプロフィールの反映（`applyOwnProfileFor`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 名前と言語を反映（聞き手あり） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.2 | └ 名前と言語を反映 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.3 | └ テーマ・文字の大きさ・言語の見本がある |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.4 | └ 言語の見本だけがある |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.5 | └ ja・en 以外の言語（言語の見本あり） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[置き場の値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 保存の値は遅れて1回だけ読み、初期化の後に読み直す | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 3つを保存し、見本を消し、聞き手に知らせる |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 言語だけを保存し、言語の見本だけを消す |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 言語の見本も無くなり、見本が null |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 保存を変えない |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 見本の軸を合わせる |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ 見本をやり直す |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.8 | └ 見本を変えない |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.9 | └ 見本が null |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[利用者の設定]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 知らない文字の大きさを md にして保存し、ログインの状態に結び付ける |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 同じ状態では残り、別の状態では消える |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 覚えた設定を保存に書く（無い軸は既定） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3 | **[要求の言語]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ ブラウザ → 保存 → 当てた言語の順で言語が決まる |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3.2 | └ 要求の Accept-Language が当てた言語 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4 | **[自分のプロフィールの反映]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 名前と言語に、当てたテーマと文字の大きさを添えて結び付け、聞き手に知らせる |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-4.2 | └ 保存には言語だけを書き、ほかのタブの文字の大きさを保つ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4.3 | └ 言語の見本だけを消し、テーマと文字の大きさの見本を残す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-4.4 | └ 見本が null |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4.5 | └ 言語と保存を変えず、名前は反映し、言語の見本を残す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `displaySettingsStore#reads the browser storage lazily and again after a reset` [UI] — 一連の流れのため1列
- C02: `displaySettingsStore#saves the three settings at registration and drops the preview` [UI]
- C03: `displaySettingsStore#saves only the language and drops only the language preview`（言語の見本だけを消す） [UI]
- C04: 同上（見本を消した後） [UI]
- C05: 同上（ja・en 以外の言語） [UI] — 1つの it の続きを、確かめの固まりごとに列に分けた
- C06: `displaySettingsStore#merges preview axes for the same login state and starts over for another one`（同じ状態で足す） [UI]
- C07: 同上（別の状態） [UI]
- C08: 同上（ja・en 以外の言語の見本） [UI]
- C09: 同上（古い結び付きを捨てる） [UI] — 1つの it の続きを、確かめの固まりごとに列に分けた
- C10: `displaySettingsStore#binds saved preferences to the login state, saves them and drops stale ones`（結び付けと保存） [UI]
- C11: 同上（古い結び付きを捨てる） [UI]
- C12: 同上（利用者の設定を覚える） [UI]
- C13: `displaySettingsStore#gives the request language from the applied language, or the stored and browser language`（言語の決まり方） [UI]
- C14: 同上（Accept-Language） [UI]
- C15: `displaySettingsStore applyOwnProfileFor (U4)#binds the new name and language with the applied theme and font size` [UI]
- C16: `…#writes only the language to the browser storage and keeps the stored theme and font size` [UI]
- C17: `…#drops only the language preview and keeps the theme and font size preview`（ほかの見本あり） [UI]
- C18: 同上（言語の見本だけ） [UI]
- C19: `…#keeps the language and the storage for a language other than ja and en, and applies the name` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C20 `applyOwnProfileFor (U4)#is dropped on the next login state so that the server values come back`（残す側は C11 と C15）。`discardStaleBindings` は結び付けの値だけを見て同じ分岐を通る。`applyOwnProfileFor` が今のログインの状態に結び付けることは C15 が確かめる。
- 重複候補: C03 と C17 は「言語の見本だけを消し、ほかの見本を残す」を、言語の保存と自分のプロフィールの反映の2つの入口で確かめる（入口が違うため重複とはしない）。C04 と C18 も同じ関係。
- 重複候補: C05・C08・C19 は ja・en 以外の言語を受け付けない確かめで、入口が違う（保存・見本・プロフィール）。
- C13 の言語の決まり方は、`DisplaySettingsProvider`・`resolveDisplaySettings` の表の言語の確かめと重なりうる（そちらを参照）。

### 保存の値の読み取り（`parseStoredDisplaySettings`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[保存の文字]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ 無い・壊れた JSON・JSON でない・配列・数値・null・文字列（7つ） | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ 3つの軸が許す値 |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 3つの軸がどれも知らない値 |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 大文字の違うテーマと正しい文字の大きさ |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ 正しいテーマと知らない項目（トークン） |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ ランダムな文字列・JSON |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ 空（何も保存していない扱い） | ◯ |   | ◯ |   |   |   |
| OU | OU-1.2 | └ 3つの軸をそのまま |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ 正しい軸だけを残す |   |   |   | ◯ | ◯ |   |
| OU | OU-1.4 | └ 例外を出さず、3つの項目の名前と許す値だけ |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `parseStoredDisplaySettings#treats a missing, broken or non-object value as nothing stored` [UI] — 7つの値で同じ OU を繰り返すため1列
- C02〜C05: `parseStoredDisplaySettings#keeps valid items, drops unknown values and ignores unknown items`（4つの入力） [UI] — 入力ごとに列に分けた
- C06: `parseStoredDisplaySettings#never throws and only accepts allowed values for any string (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C03・C04・C05 は C06（性質ベース）に含まれる。性質ベースは決まりで必要なため、例の側をまとめる候補。 → 残した（まとめない）: 性質ベースの例の列で、ランダムでは当たりにくい値を名指しする。列を減らすのは消すことになり、段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C01 の壊れた値は、`browserStorage` の表の C07（壊れた保存の写しの書き直し）が使う側で確かめる。

### テーマの解き方（`resolveTheme`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[選んだテーマと OS の配色]** |   |   |   |
| IN | IN-1.1 | └ system・dark | ◯ |   |   |
| IN | IN-1.2 | └ system・light |   | ◯ |   |
| IN | IN-1.5 | └ ランダム |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |
| OU | OU-1.1 | └ dark | ◯ |   |   |
| OU | OU-1.2 | └ light |   | ◯ |   |
| OU | OU-1.3 | └ 必ず light か dark で、system 以外は選んだまま |   |   | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `resolveTheme#resolves system with the OS color scheme`（2つの組） [UI]
- C05: `resolveTheme#always gives light or dark (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C03・C04（light・dark を選んだまま。残す側は C05）。C05 は system 以外では選んだ値のままであることを確かめる。
- 残した: C01・C02（system を OS の配色で解く）。C05 は system のときは light か dark であることしか確かめず、OS の配色に合うかを見ないため、PCL の「C01〜C04 は C05 に含まれる」は誤り。

### ログインの状態の表示の設定の確かめ（`validateUserDisplaySettings`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[ログインの状態の表示の設定]** |   |   |
| IN | IN-1.1 | └ undefined・null・配列 | ◯ |   |
| IN | IN-1.2 | └ 契約の外の値を1つ含む |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |
| OU | OU-1.1 | └ undefined | ◯ |   |
| OU | OU-1.2 | └ 契約の外の項目だけを落とす |   | ◯ |

#### 2. 列とテストの対応表
- C01: `validateUserDisplaySettings#returns undefined when the login state has no display settings` [UI] — 3つの値で同じ OU を繰り返すため1列
- C02: `validateUserDisplaySettings#drops only the items out of the contract` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

### 画面の設定の決め方（`decideScreenSettings`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログイン]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ログインの前 | ◯ | ◯ |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.2 | └ ログインの後 |   |   | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |   |
| IN | IN-1.3 | └ ランダム |   |   |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2 | **[値の出どころ]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 保存のテーマだけ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 保存なし・英語のブラウザ・OS が dark |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 保存の3つの軸と、利用者の設定のテーマ |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 保存の文字の大きさだけ（利用者の設定なし） |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.5 | └ 今のログインの状態に結び付いた保存済みの利用者の設定 |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.6 | └ 別のログインの状態に結び付いた保存済みの利用者の設定 |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.7 | └ 今の状態に結び付いたテーマの見本と、保存のテーマ・文字の大きさ |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.8 | └ 別の状態に結び付いた見本 |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.9 | └ ランダムな保存・利用者の設定・見本・ブラウザの言語・OS の配色 |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.10 | └ ランダムな保存とブラウザの言語 |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[決まる設定]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 保存の値と、無い軸の既定（ja・md） | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ ブラウザの言語・system・md・OS の配色 |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 利用者の設定を使い、保存の値を使わない（無い軸は既定） |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 保存の値を保つ |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ 保存済みの利用者の設定を使う |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.6 | └ ログインの状態の利用者の設定を使う |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.7 | └ 見本の軸だけを置き換える |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.8 | └ 見本を使わない |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.9 | └ 必ず許す値で、見本の無い軸は見本なしと同じ |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.10 | └ 言語は必ず ja か en |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `decideScreenSettings#uses the stored values before login and the defaults for missing axes`（保存のテーマ） [UI]
- C02: 同上（保存なし） [UI]
- C03: `decideScreenSettings#uses the user settings after login and never the previous stored values` [UI]
- C04: `decideScreenSettings#keeps the stored values after login when the login state has no display settings` [UI]
- C05: `decideScreenSettings#prefers the saved user settings bound to the current login state`（今の状態） [UI]
- C06: 同上（別の状態） [UI]
- C07: `decideScreenSettings#replaces only the axes of a preview bound to the current login state`（今の状態） [UI]
- C08: 同上（別の状態） [UI]
- C09: `decideScreenSettings#always gives allowed values and keeps the applied value on axes without preview (property)` [Prop]
- C10: `decideScreenSettings#always decides the screen language as ja or en (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C10 は C09 の「必ず許す値」に含まれる（C09 も言語が許す値であることを確かめる）。C10 はログインの前に絞り、保存とブラウザの言語だけを変える。同じ層の性質の重なりのため、C10 は C09 にまとめる候補。 → 残した（まとめない）: どちらも性質ベースのテスト（決まりで必要）で、C10 はログインの前に絞った別の入力の範囲を見る。
- 重複候補: C02 の英語のブラウザ → en は、`resolveLanguage` の表（ブラウザの言語の選び方）を使う側の確かめ。
- `DisplaySettingsProvider` の表が、この関数の決め方を描画の層で確かめる（そちらを参照）。

### 見た目の設定の読み取りの形の確かめ（`parseAppearance`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[本文]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ 4つのブランドの色と2つの書体のすべての組 | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ 許さない色と許す書体 |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 大文字の違う色と知らない書体 |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 前に空白のある色 |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ 許す色と知らない項目 |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ 形の違う本文（null・配列・数値・文字列・undefined・オブジェクトの配列） |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ そのまま残す | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 許す項目だけを残す |   | ◯ |   |   | ◯ |   |
| OU | OU-1.3 | └ 空 |   |   | ◯ | ◯ |   | ◯ |

#### 2. 列とテストの対応表
- C01: `parseAppearance#keeps the four brand colors and the two font families` [UI] — 8つの組で同じ OU を繰り返すため1列
- C02〜C05: `parseAppearance#drops disallowed values item by item and ignores extra items`（4つの入力） [UI]
- C06: `parseAppearance#applies nothing for a body of the wrong shape` [UI] — 6つの値で同じ OU を繰り返すため1列

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02・C05 は `appearanceLoad` の表の C03（許さない色と知らない項目 → 許す項目だけ）と同じ入力の値の組。読み取りの側は fetch を通す配線を見るため価値はあるが、形の確かめの網羅はこの表で足りる（`appearanceLoad` の C03 はまとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C06 は `appearanceLoad` の表の C07・C08（配列・null → 空）と同じ入力（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。

### 時刻の表示（`DisplayTime`・`TimeValue`・`useDisplayTimeText`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[表示のタイムゾーンの状態（テストの部品で与える）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ready（時差のある地域） | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ loading |   | ◯ |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ error |   |   | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 既定（テストの部品の既定の ready） |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ ready（夏時間のある地域）で、処理の既定のタイムゾーンを3つに変える |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.6 | └ 本物の Provider・保存なし、その後に保存の名前を知らせる |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.7 | └ 本物の Provider・解釈できない保存の名前 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2 | **[時刻・描き方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 時刻1つ | ◯ | ◯ | ◯ |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2.2 | └ 1つの画面に3つの時刻 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 文字をラベルと共有する行 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ マークアップを含む値 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 英語のブラウザ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 書式の関数を 10,000 回呼ぶ |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[描画]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ time の要素に分までの形と時差、datetime は元の値 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 「読み込み中」の短い注記で、書式にしない |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 「時刻を表示できません」で、time の要素なし、書式にしない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 英語の注記 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 文字としてだけ出し、img を作らない |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 処理の既定に関わらず同じ文字 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.7 | └ ブラウザの時差で出し、保存の名前を知らせると切り替わる |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.8 | └ ブラウザの時差で出す |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2 | **[書式の回数・時間]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 時刻ごとに1回 |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 10,000 回が 500 ms 以内 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ axe の違反なし |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C01: `DisplayTime#draws a time element with the minute form when ready` [UI]
- C02: `DisplayTime#draws a short note and does not format while loading or on error`（loading） [UI]
- C03: 同上（error） [UI] — 1つの it の2つの入力を列に分けた（書式にしない確かめは2つの合計）
- C04: `DisplayTime#formats once per time and no more than the number of times plus one on a page` [UI]
- C05: `DisplayTime#formats once per time when the text is shared with a label` [UI]
- C06: `DisplayTime#shows an English note for an English browser` [UI]
- C07: `DisplayTime#draws a hostile value as text only` [UI]
- C08: `DisplayTime#does not depend on the machine default time zone` [UI] — 3つの既定で同じ OU を確かめるため1列
- C09〜C11: `DisplayTime#has no accessibility violations in the three states`（ready・loading・error） [UI] — for の繰り返しを状態ごとに列に分けた
- C12: `DisplayTime with the real provider#switches an open time when the preferences screen tells the saved name` [UI] — 一連の流れのため1列
- C13: `DisplayTime with the real provider#shows the time with the browser offset when the saved name cannot be interpreted` [UI]
- C15: `DisplayTime cost#formats 10,000 times in 500 ms (0.05 ms each on average)` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09〜C11 は1つの it の中で axe を3回流す。部品ごとに1件の決まりを超える分は、状態ごとの描画の違いを見る価値があるが、まとめる候補。さらに `DisplayTimeZoneErrorBar` の表の C04 も別の部品の axe（部品が別のため決まりの内）。 → 残した（まとめない）: 既に1つの it の中で3つの状態を回している（部品ごとに1か所）。行に分けるとケースの数が変わるだけで、短くならない。
- 消した: C04 の「数＋1回以下」の確かめ（残す側は同じ it の「ちょうど3回」）。
- 重複候補: C13 は `DisplayTimeZoneProvider` の表の C05（解釈できない保存 → ブラウザの名前）と `decideDisplayTimeZone` の表の C03 と同じ入力の考え方を、描画の層で確かめる（3つの層の重なり。描画の層は時差の文字まで見るため価値あり。Provider の C05 をまとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C12 の後半（保存の名前を知らせると切り替わる）は `DisplayTimeZoneProvider` の表の C11 と同じ操作（描画の層で時差の文字の変化を見る）。
- 消した: C14（`#reads as plain render without a provider placed by the test helper`）は対象（`DisplayTime`・Provider）を描かず、`<p>` を描けることだけを確かめていて、何も確かめていなかったため消した（段3）。
- C06 は英語だけの辞書の引き（読み込み中の注記の英語）。部品の英語の配線の確かめとして1件（残す）。
- C15 は時間を測るテストで、機械の負荷で揺れうる。性能の確かめのため決まりの外の扱い。[要確認: 不安定なテストの決まり（Testing Posture）との関係]

### 表示のタイムゾーンの誤りの帯（`DisplayTimeZoneErrorBar`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[表示のタイムゾーンの状態]** |   |   |   |   |
| IN | IN-1.1 | └ loading | ◯ |   |   |   |
| IN | IN-1.2 | └ 既定（ready） |   | ◯ |   |   |
| IN | IN-1.3 | └ error（読み直しの関数あり） |   |   | ◯ | ◯ |
| IN | IN-2 | **[操作]** |   |   |   |   |
| IN | IN-2.1 | └ 「もう一度読み込む」を押す |   |   | ◯ |   |
| OU | OU-1 | **[結果]** |   |   |   |   |
| OU | OU-1.1 | └ 何も描かない | ◯ | ◯ |   |   |
| OU | OU-1.2 | └ alert の案内とボタンを出し、押すと読み直しを1回呼ぶ |   |   | ◯ |   |
| OU | OU-1.3 | └ axe の違反なし |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `DisplayTimeZoneErrorBar#draws nothing unless the state is error`（loading） [UI]
- C02: 同上（既定） [UI] — 1つの it の2つの入力を列に分けた
- C03: `DisplayTimeZoneErrorBar#shows the notice and a reload button on error, and the button calls reload` [UI]
- C04: `DisplayTimeZoneErrorBar#has no accessibility violations on error` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

### 表示のタイムゾーンの提供（`DisplayTimeZoneProvider`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[置き方・ログイン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ Provider の外で状態の口を使う | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ Provider の外で操作の口を使う |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ ログイン済み |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ | ◯ |
| IN | IN-1.4 | └ ログイン済みからログアウトし、別の利用者でログイン |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ ログインしていない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2 | **[読み取りの答え]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 遅れて解釈できる保存の名前 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 保存なし |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 解釈できない保存の名前 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 例外の失敗 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 例外でない値の失敗 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 失敗の後に読み直し、成功 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 成功の後に読み直し、失敗 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 読み直しの答えが先、最初の答えが後 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.9 | └ 答えの前に保存の名前を知らせる（applySaved） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.10 | └ 失敗の後に保存なしを知らせる（applySaved） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.11 | └ 成功の後に描き直し、保存の名前を知らせる |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.12 | └ 成功の後に保存とURLとconsoleを見張る |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ Provider の外で使うと例外 | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ loading の後 ready・保存の名前・saved |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ ready・ブラウザの名前・browser |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ ready・ブラウザの名前・saved-unresolvable |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ error |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 読み直しで loading を経て ready、読み取り2回 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ ready と前の値を保つ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.8 | └ 古い答えを捨てる |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.9 | └ 知らせた名前を使い、遅れた答えを捨てる（saved） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.10 | └ 要求せずに ready・browser |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.11 | └ ログアウトで値を落として loading、遅れた答えを捨て、次の利用者の答えを使う |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.12 | └ 要求を送らず loading のまま |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.13 | └ 読み取りはログインの後の1回だけ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.14 | └ 値をブラウザの保存・URL・console に書かない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `DisplayTimeZoneProvider#throws when used outside the provider`（状態の口） [UI]
- C02: 同上（操作の口） [UI]
- C03: `DisplayTimeZoneProvider#is loading until the answer, then ready with the saved name` [UI]
- C04: `DisplayTimeZoneProvider#uses the browser time zone when nothing is saved` [UI]
- C05: `DisplayTimeZoneProvider#shows the browser time zone with the unresolvable mark when the saved name cannot be interpreted` [UI]
- C06・C07: `DisplayTimeZoneProvider#is error after %s`（`it.each` の2組） [UI]
- C08: `DisplayTimeZoneProvider#recovers from error by reload` [UI] — 一連の流れのため1列
- C09: `DisplayTimeZoneProvider#keeps the previous value when a re-read fails while ready` [UI]
- C10: `DisplayTimeZoneProvider#discards an old answer when a newer request has been made, whatever the order of answers` [UI]
- C11: `DisplayTimeZoneProvider#discards a pending answer when applySaved is called, and recovers from error with it` [UI] — 名前の「誤りから戻る」は確かめていない（C12 が確かめる）
- C12: `DisplayTimeZoneProvider#applySaved recovers from error without a request` [UI]
- C13: `DisplayTimeZoneProvider#drops the value and discards a pending answer when logged out, and keeps nothing for another user` [UI] — 一連の流れのため1列
- C14: `DisplayTimeZoneProvider#does not request anything while logged out` [UI]
- C15: `DisplayTimeZoneProvider#requests once after login and not again on re-render, saving or moving` [UI] — 名前は「移動」も含むが、道の移動はしていない
- C16: `DisplayTimeZoneProvider#never writes the value to the browser storage, the URL or the console` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03・C04・C05 は `decideDisplayTimeZone` の表の C01・C02・C03 と同じ決め方（saved・browser・saved-unresolvable）を、Provider の層で確かめる。Provider の側は読み取りの配線と状態の移り変わりを見るため価値あり（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C06 と C07 は失敗の値の種類だけが違う（意図した列挙）。
- 重複候補: C10 は `WorkRoleProvider`・`BusinessNavigationProvider` の表の「古い答えを捨てる」と同じ形の確かめ（対象が別のため重複ではない）。
- C11 の名前の後半と C15 の名前の「移動」は確かめていない。[要確認: 名前を直すか、確かめを足すか]
- C10・C11 は `setTimeout` で 20 ms 待ってから「変わらない」を確かめる。team.md の waitFor の決まりの外の待ち方（変わらないことの確かめのため）。

### 表示の設定の土台（`DisplaySettingsProvider`）（描く前の待ちと見た目の設定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[答えの順・応答]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ 見た目の設定が先、ログインの復元が後 | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ ログインの復元が先、見た目の設定が後 |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 前の見た目の設定あり・許さない色と書体（とトークン）を返す |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 前の見た目の設定あり・通信の失敗 |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ 許す色と書体を返す |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ StrictMode で App を描き、要求を止めたままにする |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ 片方だけでは何も描かず、両方の答えで描く | ◯ | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 前のブランドの色を保ち、書体は既定 |   |   | ◯ |   |   |   |
| OU | OU-1.3 | └ 前のブランドの色を保つ |   |   |   | ◯ |   |   |
| OU | OU-1.4 | └ その色と書体を当てる（読み取りは合わせて3回） |   |   |   |   | ◯ |   |
| OU | OU-1.5 | └ 見た目の設定と復元の要求を一緒に送り、見た目の設定は1回だけ。ログインのレイアウトはまだ出さない |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `DisplaySettingsProvider gate and appearance#draws nothing until both the appearance and the restore have answered, in either order`（2つの順） [UI] — for の繰り返しを順ごとに列に分けた
- C03〜C05: `DisplaySettingsProvider gate and appearance#applies an allowed appearance and keeps the previous one after a failure or a bad body`（許さない値・通信の失敗・許す値） [UI] — 1つの it の3つの入力を列に分けた
- C06: `DisplaySettingsProvider gate and appearance#sends the appearance and the restore requests together and the appearance only once` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03〜C05 は `appearanceLoad` の表の C03・C05 と `parseAppearance` の表の C02 と同じ入力（許さない色・通信の失敗）を、`<html>` の属性への当て方まで含めて確かめる。描画の層は前の値を保つことを見るため価値あり（3つの層の重なり。`appearanceLoad` の C03 をまとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C06 の「見た目の設定は1回だけ」は `appearanceLoad` の表の C01（2回呼んでも要求は1回）を App の起動で確かめる（StrictMode の二度の描画への備えの確かめで価値あり）。

### 表示の設定の土台（`DisplaySettingsProvider`）（ログインの前後）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインと保存]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ ログインの前・保存の3つの軸 | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ ログインの前・保存なし・英語のブラウザ・OS が dark |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 保存の値があり、ログインして利用者の設定を受け取る |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 保存の値と違う利用者の設定のセッションを復元する |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ ログインの前に保存を消してから、ログイン、ログアウト |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ テーマが system の保存で OS の配色を変え、見本を light・system にする |   |   |   |   |   | ◯ |
| OU | OU-1 | **[画面の設定]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ 保存の値で、文言と `lang` が英語 | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ ブラウザの言語・system・md・OS の配色で、`data-theme` が dark |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ ログインの後の描画で前の利用者の見た目を一度も出さず、新しい設定を保存する |   |   | ◯ |   |   |   |
| OU | OU-1.4 | └ 最初の描画から利用者の設定と名前で、`data-theme`・`data-font-size`・`lang` も合う |   |   |   | ◯ |   |   |
| OU | OU-1.5 | └ 利用者の設定を使って保存し、ログアウトの後もその設定を保つ（名前は消える） |   |   |   |   | ◯ |   |
| OU | OU-1.6 | └ system の間は OS に従い、light の見本の間は購読を外して従わず、system の見本で再び従う |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `DisplaySettingsProvider before and after login#uses the stored values before login, or the browser language and the OS color scheme`（保存あり） [UI]
- C02: 同上（保存なし） [UI] — 1つの it の2つの入力を列に分けた
- C03: `…#never shows the previous user look after login and saves the new user settings` [UI]
- C04: `…#draws the restored session with the user settings from the first render and shows the name` [UI]
- C05: `…#uses the user settings after login even when the browser storage was cleared` [UI] — 一連の流れのため1列
- C06: `…#follows the OS color scheme while the theme is system, also in a preview, and ignores it otherwise` [UI] — 一連の流れのため1列

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 は `decideScreenSettings` の表の C02 と同じ入力（保存なし・英語のブラウザ・OS が dark）と同じ設定（en・system・md・dark）。描画の層は `data-theme` への当て方を足すため価値あり（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C01 は `decideScreenSettings` の表の C01 と同じ考え方（ログインの前は保存の値）。C03・C04 は同じ表の C03（ログインの後は利用者の設定）と同じ考え方。
- 重複候補: C06 の OS の配色の購読は `colorScheme` の表の C03・C04 を使う側で確かめる。
- C01 の英語の文言の確かめ（`Home`）は、`I18nProvider` の表の C01 と同じ英語の辞書の引き（表示の設定の土台を通す配線の確かめとして残す）。

### 表示の設定の土台（`DisplaySettingsProvider`）（契約 C9 の関数）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ログイン中に保存済みの設定を当てる（`applyUserPreferences`） | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ ログインの前に軸ごとの見本・言語を変え、消し、設定を当て、見本のままログイン・ログアウト |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ ログインの前に見本の後で登録の設定を保存 |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.4 | └ ログインの後に登録の設定を保存 |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.5 | └ ほかのタブでデザインシステムのテーマを変える（storage の出来事） |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.6 | └ 言語・3つの設定の保存と、秘密（トークン・メールアドレス）を含む利用者の設定でログインし、当てる |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.7 | └ ブラウザの保存が読みも書きも例外 |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.8 | └ Provider の外で使う |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 文言・`lang`・要求の言語・名前が一度に変わり、保存する | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 見本は保存せず軸ごとに重ね、消すと戻る。ログインの前の当てる操作は効かず、新しいログインの状態で見本を捨てる |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 登録の設定でログインの画面を描く |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ 利用者の設定のままで変わらない |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.5 | └ ほかのタブの変更を元に戻さない |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.6 | └ 保存は3つの項目だけで、どの鍵にもトークン・メールアドレス・名前が無い |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.7 | └ 例外にならず、利用者の設定で描く |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.8 | └ Provider の名前を含む例外 |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `DisplaySettingsProvider functions of contract C9#applies saved preferences at once: text, lang, request language and name` [UI]
- C02: `…#keeps previews unsaved, per axis, and drops them on clear or on a new login state` [UI] — 一連の流れのため1列
- C03: `…#shows the login screen with the settings saved at registration, but not after login`（ログインの前） [UI]
- C04: 同上（ログインの後） [UI] — 同じ描画の続きだが、ログインの前後で列に分けた
- C05: `…#does not undo a change of the design system made in another tab` [UI]
- C06: `…#keeps only the three display settings in the browser storage and no secret` [UI]
- C07: `…#still draws when the browser storage throws` [UI]
- C08: `…#refuses to be used outside the provider` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と「自分のプロフィールの反映」の表の C01 は同じ OU（文言・`lang`・要求の言語・名前が一度に変わる）を、入口（`applyUserPreferences` と `useApplyOwnProfile`）を変えて確かめる。要求の言語（Accept-Language）の確かめは `displaySettingsStore` の表の C14 にもある（3か所。まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C06 は `browserStorage` の表の C02（3つの項目だけ・トークンなし）と、「自分のプロフィールの反映」の表の C08（名前なし）と重なる。描画の層はログインの流れ全体を通すため価値あり（まとめる候補。個人に関する値を出さない確かめのため消さない）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C07 は `browserStorage` の表の C10 を使う側で確かめる。
- 重複候補: C02 の見本の扱いは `displaySettingsStore` の表の C06・C07・C09 と同じ考え方（置き場と描画の層）。

### 表示の設定の土台（`DisplaySettingsProvider`）（自分のプロフィールの反映 `useApplyOwnProfile`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ログインの状態]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ログイン中の管理者 | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ ログインしていない |   |   |   | ◯ |   |   |   |   |
| IN | IN-2 | **[状況と操作]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 名前と言語を反映する | ◯ |   |   | ◯ | ◯ |   |   | ◯ |
| IN | IN-2.2 | └ ほかのタブで保存のテーマと文字の大きさが変わった後に反映する |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ テーマの見本の後に反映し、見本を消す |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 描画の時に取った関数を、ログインの状態の更新の後に呼ぶ |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.5 | └ ログインの状態・見本・言語を変えながら関数を取り続ける |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 名前と言語・文言・`lang`・要求の言語が一度に変わる | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ テーマと文字の大きさを保ち、保存には言語だけを書いてほかのタブの値を保つ |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 見本を保存せず、消すまで見本を保つ |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ 何もしない（画面・`lang`・保存が変わらない） |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.5 | └ 管理者の印を変えない |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.6 | └ 新しいログインの状態に結び付く |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.7 | └ 同じ関数を返し続ける |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.8 | └ どの保存の鍵にも名前が無い |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `DisplaySettingsProvider applyOwnProfile (U4)#applies the name and the language at once: text, lang and request language` [UI]
- C02: `…#keeps the theme and the font size, also a stored value changed in another tab` [UI]
- C03: `…#does not save a theme tried as a preview and keeps the preview until it is cleared` [UI] — 一連の流れのため1列
- C04: `…#does nothing while logged out` [UI]
- C05: `…#never changes the admin flag of the login state` [UI]
- C06: `…#binds to the newest login state when the function taken earlier is called after a refresh` [UI]
- C07: `…#returns the same function while the login state, the theme and the language change` [UI]
- C08: `…#keeps the name out of every browser storage key` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 は `displaySettingsStore` の表の C16（ほかのタブの値を保ち、言語だけを書く）と同じ入力・同じ OU を描画の層で確かめる。描画の層は `<html>` の属性まで見るため価値あり（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C03 は `displaySettingsStore` の表の C17（言語の見本だけを消し、テーマの見本を残す）と同じ考え方。
- 重複候補: C08 は「契約 C9 の関数」の表の C06 と同じ OU（保存に名前が無い）。C06 が C08 の入口を含まないため、入口ごとの確かめとしてまとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- C05 は管理者の印を書き換えない確かめで、権限に関わるため残す。

### アプリのシェル（`ShellLayout`）（ロゴ・サイドバー・利用者のメニュー）

`ShellLayout.test.tsx` は 991 行で、同じ部品を4つの describe で確かめます。表を4つに分けます（同じ対象のため、重複のメモは表をまたいで書きます）。

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 管理者 | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 管理者でない |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[操作・状況]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 描くだけ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   |
| IN | IN-2.2 | └ サイドバーの項目を押す |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ Ctrl を押しながら押す |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ Cmd を押しながら押す |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ Shift を押しながら押す |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 中のボタンで押す |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 利用者のメニューを開き、action の項目を選ぶ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 英語のブラウザ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 名前と表示の設定を持つ利用者で、設定の保存（名前の変更） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.10 | └ 利用者のメニューの path の項目を押す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.11 | └ path の項目で Enter |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.12 | └ path の項目で Space |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.13 | └ action のログアウトの項目を押す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.14 | └ メニューを開いたまま |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[トップバー・サイドバー]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 左端のロゴのアイコンは飾りで、押せない | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ ホーム、管理の項目の順で、中身を描く |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 管理の項目を出さず、ホームは出す |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ その画面へ移る（既定の動きを止める） |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 既定の動きを止めず、画面の中で移らない |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 英語の項目名・ホーム・メニューの名前・管理の見出し |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[利用者のメニュー]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 名前のボタンから選んだ action を1回呼ぶ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 名前を出し、メールアドレスを出さない |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 保存の直後に新しい名前を出す |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.4 | └ path の項目はリンクで、押すと既定の動きを止めて画面の中で移り、メニューを閉じる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.5 | └ キーボードで移る |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-2.6 | └ ログアウトの項目はボタンで、action を1回呼び、移らない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ axe の違反なし |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ body で axe の違反なし（WCAG 2.0・2.1 の A・AA に絞り、コントラストの規則を外す） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `ShellLayout logo (Intent 261102-timezone-ui-polish U5 D27)#shows the application icon at the left end of the top bar as a decorative, non-interactive logo` [UI]
- C02: `ShellLayout#lists home first and then the admin items in order` [UI]
- C03: `ShellLayout#hides the admin section from non-administrators` [UI]
- C04: `ShellLayout#moves to the selected screen when a sidebar item is chosen` [UI]
- C05〜C08: `ShellLayout#leaves a sidebar link clicked with Ctrl, Cmd, Shift or the middle button to the browser`（Ctrl・Cmd・Shift・中のボタン） [UI]
- C09: 同上（修飾なしの最後の押し） [UI] — 1つの it の5つの押し方を列に分けた
- C10: `ShellLayout#shows the display name and runs the chosen user menu action` [UI]
- C11: `ShellLayout#uses English labels for an English browser` [UI]
- C12: `ShellLayout accessibility#has no accessibility violations%s`（名前の足しなし。閉じたシェル） [UI] — 段4で C15・C20・「業務のメニュー」の C28・「作業ロールの切り替えの置き場」の C04 と it.each の5行にした
- C13: `ShellLayout#shows the name of the user, not the email address, in the user menu` [UI]
- C14: `ShellLayout#shows the new name right after the preferences are saved` [UI]
- C15: `ShellLayout accessibility#has no accessibility violations%s`（while showing the name） [UI]
- C16: `ShellLayout > user menu items with a path (U7)#renders a path item as a link menu item and moves without reloading on a click` [UI]
- C17・C18: `ShellLayout > user menu items with a path (U7)#moves with Enter and with Space from the keyboard`（Enter・Space） [UI] — for の繰り返しを鍵ごとに列に分けた
- C19: `ShellLayout > user menu items with a path (U7)#keeps the logout item as a button that runs its action` [UI]
- C20: `ShellLayout accessibility#has no accessibility violations%s`（with the menu open） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: アクセシビリティの確かめが、この部品だけで6件ある（この表の C12・C15・C20、「業務のメニュー」の表の C25（今のページを含む印の中で axe）・C28、「作業ロールの切り替えの置き場」の表の C04）。部品ごとに1件の決まりを超える分は、描画の状態（名前・開いたメニュー・5段の木・狭い幅）ごとの違いを見る価値はあるが、まとめる候補。とくに C12 と C15 はどちらも閉じた状態のシェルで、違いは表示の設定（en・dark・lg）と名前だけ（C15 は C12 にまとめる候補）。 → まとめた: C12・C15・C20・「業務のメニュー」の C28・「作業ロールの切り替えの置き場」の C04 を `ShellLayout accessibility#has no accessibility violations%s` の it.each の5行（閉じたシェル・名前と表示の設定・開いた利用者のメニュー・5 段の木・狭い幅）にした。行は状態ごとに残し、C20 の `runOnly` の絞り込みはそのまま行に持たせた。C25 は今のページを含む印を確かめる流れの途中の検査のため、その it に残した。
- 重複候補: C02・C03 は「業務のメニュー」の表の C01・C02 と同じ確かめ（区画の順・管理者でない人に管理の区画なし）を、業務のメニューの有無だけを変えて行う。`buildNavSections` の表（区画と項目）の C02・C03 とも同じ組（描画の層）。まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C04〜C09 は `buildNavSections` の表（項目を押したとき）の C01〜C07 と同じ組（修飾付きはブラウザに任せる）を描画の層で確かめる。描画の層は実際の click の出来事を通すため価値あり（Alt は関数の側だけ）。まとめる候補。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C11 は「業務のメニュー」の表の C06（メニューの名前 Main menu・業務の見出し）と C18 と英語の確かめが重なる（英語だけの辞書の引き。1件にまとめる候補）。 → 残した（まとめない）: 英語だけを確かめる it はこのファイルに1件（「ロゴ・サイドバー・利用者のメニュー」の表の C11）だけで、ほかの英語の確かめは日本語と英語を並べて見る it の後半。英語の半分を取り出すと描く準備が増え、短くならない。
- 重複候補: C10・C19 はどちらも action の項目（ログアウト）を1回呼ぶ。C19 は path の項目と並べたときにボタンのままであることを足す（C10 は C19 にまとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- 重複候補: C14 は `DisplaySettingsProvider` の表（契約 C9 の関数）の C01（名前が一度に変わる）をシェルの側で確かめる。
- C13 は個人に関する値（メールアドレス）を出さない確かめ（決まりで必要）。
- [要確認: C20 の axe は `runOnly` で規則を絞り、`color-contrast`・`link-in-text-block` を外している（`WorkRoleSwitcher` の表の C12 と同じ形）。`project.md` の Forbidden（規則を外して axe の違反を通さない）との関係。テストの注記は、メニューが body の直下に描かれるため、実際のブラウザの検査と同じ規則にそろえたとしている]

### アプリのシェル（`ShellLayout`）（管理の権限が無いとき）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[状況]** |   |   |   |   |   |
| IN | IN-1.1 | └ 管理者が管理の画面で中身から 403 を知らせる | ◯ | ◯ |   |   | ◯ |
| IN | IN-1.2 | └ 知らせの後の読み直しで管理者でなくなる |   | ◯ |   |   |   |
| IN | IN-1.3 | └ トークンの更新で管理者でなくなる |   |   | ◯ |   |   |
| IN | IN-1.4 | └ ログアウトして、管理者でない利用者でログインし直す |   |   |   | ◯ |   |
| IN | IN-1.5 | └ 権限が無い表示から管理の外の画面へ移る |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |
| OU | OU-1.1 | └ 中身を権限が無い表示に置き換え、サイドバーとトップバーを保つ | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 管理のメニューが消え、読み直しは1回、権限が無い表示のまま |   | ◯ |   |   |   |
| OU | OU-1.3 | └ 管理のメニューが消え、ホームは残る |   |   | ◯ |   |   |
| OU | OU-1.4 | └ 管理のメニューが無い |   |   |   | ◯ |   |
| OU | OU-1.5 | └ 権限が無い表示が消えて中身が戻る |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `ShellLayout > admin forbidden (U4)#replaces the content with the forbidden view and keeps the sidebar and the top bar` [UI]
- C02: `ShellLayout > admin forbidden (U4)#hides the admin menu after the reread that follows a 403` [UI]
- C03: `ShellLayout > admin forbidden (U4)#hides the admin menu when a token refresh answers that the user is no longer an admin` [UI]
- C04: `ShellLayout > admin forbidden (U4)#hides the admin menu when the user signs in again without the admin flag` [UI] — 一連の流れのため1列
- C05: `ShellLayout > admin forbidden (U4)#leaves the forbidden view by moving to a screen outside the admin area` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C04 は同じ OU（管理のメニューが消える）で、管理者でなくなる経路（トークンの更新・ログインし直し）が違う。経路ごとの確かめのため残す。C02 も同じ OU を、403 の後の読み直しの経路で確かめる。
- 重複候補: C01 は「`AppRouter`（管理の権限が無いとき・ログアウトの印）」の表の C03（API の 403 → 見出しに焦点・同じシェル）と同じ入力（管理の API の 403 を知らせる）。`AppRouter` の側は焦点とシェルの同一性まで見る（まとめる候補）。 → 残した（まとめない）: 別の層・別の関数（または別のファイル・別の部品）の表との重なりで、同じファイルの同じ形のテストではない。
- 重複候補: C05 は `AdminForbiddenProvider` の表の C07（URL が変わると権限が無い扱いを外す）を描画の層で確かめる。
- C02 の読み直しの回数は `AdminForbiddenProvider` の表の C01 と同じ OU（描画の層）。

### アプリのシェル（`ShellLayout`）（業務のメニュー）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 | C28 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者・言語]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 管理者（既定） | ◯ |   | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ | ◯ |   | ◯ | ◯ |   | ◯ | ◯ |
| IN | IN-1.2 | └ 管理者でない |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 英語のブラウザ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |   | ◯ |   |   | ◯ |   |   |
| IN | IN-2 | **[業務のメニュー・場所]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 5段の入れ子（末端が移れる）と記号を含む名前の項目（既定） | ◯ | ◯ |   |   | ◯ | ◯ | ◯ |   | ◯ | ◯ |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   | ◯ |   |
| IN | IN-2.2 | └ 読み込みの途中 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 空 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 末端の道を item 付きで直に開く |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-2.5 | └ 末端の道を開き、木が後から届く |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 末端の道を開いて最上位を閉じ、外へ移り、また末端を開く |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 保存した開閉の記録（木に無い ID を含む）があり、読み込みの途中から失敗、その後に別の描画で成功 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 作業ロールを切り替え、新しいメニュー |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 作業ロールを切り替え、読み直しが失敗 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ 末端の道を開く（item なし） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.11 | └ 今のページが木の外 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 開閉のボタンを押す |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ キーボードだけで5段を開いて末端へ移る |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 開いた後に外へ移る |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ path の項目（beforeNavigate 付き）を選ぶ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ トップバーの折り畳みを押す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |
| IN | IN-3.6 | └ 2語の名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   | ◯ |   |   |   |   |
| IN | IN-3.7 | └ 空白だけの名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-3.8 | └ 利用者のメニューを開く |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1 | **[区画]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ ホームと、業務・管理の見出し | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 業務の見出しだけ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 業務の見出しを出さない |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 作業ロールの切り替えで業務の区画が新しい木に置き換わる |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 切り替えの後の読み直しの失敗で、前の木ではなく読み込めない旨の項目 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[開閉と今の項目]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 開閉のボタンが aria-expanded と「開く・閉じる」の名前を持つ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 英語の開閉の名前・メニューの名前・業務の見出し |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ キーボードで開け、移った末端が今のページ |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 5段がすべて開き、長い名前は title で読め、今のページは1つ |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ 開いた枝を移動の後も保ち、保存は ID だけ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ 木が後から届いても祖先を開き、末端が今のページ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.7 | └ 同じ道で閉じた枝を開き直さず、新しく末端を開くと開く |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.8 | └ 読み込みの途中と失敗の間は保存の記録を保ち、成功で木に無い ID を落とす |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.9 | └ 畳んだ最上位のまとまりに「今のページを含む」の印と名前（axe の違反なし） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.10 | └ 英語の「contains the current page」の名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.11 | └ 印を付けない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[名前・アイコン]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 名前を文字として出し、script・img を作らない。知らないアイコンのまとまりは folder、VIEW は view |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 折り畳みのボタンと利用者のメニューの名前（日本語）、押すと名前が変わる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ 同じく英語 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.4 | └ 利用者のメニューの名前は2文字の頭文字で始まる（日本語） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-3.5 | └ 同じく英語 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3.6 | └ 頭文字は見えるアバターと同じ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.7 | └ 頭文字と区切りを省く（日本語） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3.8 | └ 同じく英語 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4 | **[そのほか]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ beforeNavigate を移る前に1回呼ぶ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.2 | └ 利用者のメニューを開いても業務のメニューを読み直さない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-4.3 | └ axe の違反なし（5段・長い名前・今の末端） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `ShellLayout with the business menu (Intent 261004-role-menu U7)#orders the home, business and admin sections and shows no admin section to non-admins`（管理者） [UI]
- C02: 同上（管理者でない） [UI] — 1つの it の2つの入力を列に分けた
- C03: `…#shows no business heading while loading or for an empty menu`（読み込みの途中） [UI]
- C04: 同上（空） [UI]
- C05: `…#names the toggle buttons with aria-expanded in Japanese and in English`（日本語） [UI]
- C06: 同上（英語） [UI]
- C07: `…#opens all five levels and moves to the leaf with the keyboard only` [UI] — 一連の流れのため1列
- C08: `…#renders every level of a tree exactly five levels deep and marks one current item` [UI]
- C09: `…#renders untrusted labels as text and replaces an unknown icon with the default of the item kind` [UI]
- C10: `…#keeps the expanded groups across moves and stores only the ids` [UI]
- C11: `…#opens the ancestors of a directly opened path even when the tree arrives later` [UI]
- C12: `…#does not reopen a branch closed on the same path` [UI] — 一連の流れのため1列
- C13: `…#keeps the saved expanded ids while the tree is loading or failed, and drops unknown ones once loaded` [UI] — 一連の流れのため1列
- C14: `…#replaces the business section after a work role switch` [UI]
- C15: `…#shows the load failure item instead of the previous tree when the reload after a switch fails` [UI]
- C16: `…#calls beforeNavigate of a path item once before moving` [UI]
- C17: `…#names the topbar toggle and the user menu trigger in Japanese and in English (FR2.4)`（日本語） [UI]
- C18: 同上（英語） [UI]
- C19: `…#starts the user menu name with the two-letter initials of a two-word name in Japanese and in English`（日本語） [UI]
- C20: 同上（英語） [UI]
- C21: `…#uses the same initials as the avatar shown in the trigger` [UI]
- C22: `…#omits the initials and the separator when the name is blank`（日本語） [UI]
- C23: 同上（英語） [UI]
- C24: `…#does not read the business menu again until the user menu is opened` [UI] — 名前は「開くまで」とうたうが、開いた後も読み直さないことを確かめる
- C25: `…#marks a collapsed top-level group that contains the current page (FR2.3)`（日本語・axe を含む） [UI]
- C26: 同上（英語） [UI]
- C27: `…#does not mark a collapsed group when the current page is outside it (FR2.3)` [UI]
- C28: `ShellLayout accessibility#has no accessibility violations%s`（with five open levels, long names and the current leaf） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02 は「ロゴ・サイドバー・利用者のメニュー」の表の C02・C03 と同じ確かめ（そちらのメモを参照）。
- 重複候補: C03・C04 は `buildNavSections` の表（区画と項目）の C04・C05（業務の区画なし）を描画の層で確かめる。
- 重複候補: C08 と C11 はどちらも「末端の道を直に開く → 祖先が開き末端が今のページ」。C11 は木が後から届く点を足す。C08 は item 付き・すべての段・title の確かめを足す。近い重なり（まとめる候補）。 → 残した（まとめない）: 確かめる OU が違う2つの it で、1つにするとケースの数が減る。
- 重複候補: C09 は `buildNavSections` の表（区画と項目）の C11・C12 と、`resolveItemIcon` の表のアイコンの決め方を描画の層で確かめる。マークアップを含む名前は `HomeCard` の表の C02 と同じ考え方。
- 重複候補: C10・C13 の開閉の保存は `navExpansion` の表の C01（ID だけ保存）・C07（木に無い ID を落とす）を使う側で確かめる。
- 重複候補: C14・C15 は `BusinessNavigationProvider` の表の C04・C06 を描画の層で確かめる（描画の層は見える項目で確かめるため価値あり）。
- 重複候補: C16 は `DataRouterBlocker` の表の C04（ログアウトの印を1回立てる）と同じ OU（beforeNavigate を1回呼ぶ）。C04 は未保存の変更の見張りと組み合わせる。
- 重複候補: C06・C18・C20・C23・C26 と「ロゴ・サイドバー・利用者のメニュー」の表の C11 は、どれも英語の文言の確かめ。部品ごとの英語の配線は1件で足りるが、それぞれ別の文言（開閉・折り畳み・頭文字・印）を見るため、英語だけの辞書の引きとしてまとめる候補（文言の組は `messages` の ja・en のキーの一致で守られる）。 → 残した（まとめない）: 英語だけを確かめる it はこのファイルに1件（「ロゴ・サイドバー・利用者のメニュー」の表の C11）だけで、ほかの英語の確かめは日本語と英語を並べて見る it の後半。英語の半分を取り出すと描く準備が増え、短くならない。
- 重複候補: C19 と C21 はどちらも2語の名前の頭文字（C21 は見えるアバターとの一致を足す）。C19 の英語の列（C20）と C21 は同じ名前で、C21 が C20 を含む（C20 はまとめる候補）。 → 残した（まとめない）: 列を減らす（片方を消す・片方に寄せる）案で、ケースの数が減る。段4で消すもの（依頼で個別に挙げたもの）ではない。
- C25 は1つの it の中で axe を流す（この部品の axe の一部。「ロゴ・サイドバー・利用者のメニュー」の表のメモを参照）。
- C24 の名前と確かめの食い違い。[要確認: 名前を直すか]

### アプリのシェル（`ShellLayout`）（作業ロールの切り替えの置き場）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面の幅]** |   |   |   |   |
| IN | IN-1.1 | └ 広い（768px 以上） | ◯ |   |   |   |
| IN | IN-1.2 | └ 狭い（768px 未満） |   | ◯ |   | ◯ |
| IN | IN-1.3 | └ 広い → 狭い → 広いと変わる |   |   | ◯ |   |
| OU | OU-1 | **[作業ロールの切り替えの置き場]** |   |   |   |   |
| OU | OU-1.1 | └ トップバーの中で、中身の帯は無い | ◯ |   |   |   |
| OU | OU-1.2 | └ 中身の先頭の帯の中に1つだけで、利用者のメニューはトップバーに残り、切り替えが使える |   | ◯ |   |   |
| OU | OU-1.3 | └ 幅の変化に従って帯に移り、トップバーへ戻る |   |   | ◯ |   |
| OU | OU-1.4 | └ axe の違反なし |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `ShellLayout with the business menu > work role switcher placement by width (G2: A)#puts the switcher in the topbar on a wide screen` [UI]
- C02: `…#moves the switcher to the top of the content area below 768px and keeps its name` [UI]
- C03: `…#follows a change of the width` [UI] — 一連の流れのため1列
- C04: `ShellLayout accessibility#has no accessibility violations%s`（with the switcher in the content area） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 の切り替えの一覧を開く確かめは、`WorkRoleSwitcher` の表の C03 と同じ（置き場を変えても使える配線の確かめとして残す）。
- C04 はこの部品の6件目の axe（「ロゴ・サイドバー・利用者のメニュー」の表のメモを参照）。

