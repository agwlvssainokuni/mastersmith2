# ロールの管理の画面（roleadmin）のテストの PCL

`frontend/src/features/roleadmin/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。

一覧の画面・一覧の状態（`RoleListPage`・`useRoleList`）は、roleadmin と groupadmin で共通の `src/shared/named-admin/` の部品に接頭辞などを渡すだけの薄い包みです。名前の Modal・削除の確かめ・行の操作は、一覧の画面の本体（`NamedAdminListPage`）が共通の部品（`NamedAdminNameDialog`・`NamedAdminDeleteDialog`・`NamedAdminRowActions`）を直接描きます（2巡目 段2 で、本番のコードから使われていなかった包み `RoleNameDialog`・`DeleteConfirmDialog`・`RoleRowActions` を消しました）。段4で、groupadmin と同じ形だったテストを共通のテスト（`src/shared/named-admin/testing/` の `namedAdminListTests.tsx`・`namedAdminDialogTests.tsx`・`candidateDialogTests.tsx`）にまとめました。ロールの違い（接頭辞・期待の文言・見本・差し替えた API・部品の包み・使用中の知らせのリンク）は `testing/roleAdminProfile.tsx` が渡し、下の表のテストのファイルが共通のテストの関数を呼びます（groupadmin も同じ関数をグループの違いで呼ぶため、2つの機能に同じテストが流れます）。表の形と列の順は groupadmin とそろえたままで（`docs/pcl/frontend/groupadmin.md`）、対応は末尾の「groupadmin との対応」にまとめます。対応表には、共通のテストが作る `describe`・`it` の名前と、それを作る関数の名前を書きます。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `permissionLabels.test.ts` | [UI] |
| `failureMessage.test.ts` | [UI] |
| `removalImpact.test.ts` | [UI]・[Prop] |
| `permissionDraft.test.ts` | [UI]・[Prop] |
| `api/roleAdminApi.test.ts` | [UI] |
| `RoleListPage.test.tsx` | [UI] |
| `PermissionTable.test.tsx` | [UI] |
| `PermissionPanel.test.tsx` | [UI] |
| `RoleDetailPage.test.tsx` | [UI] |
| `CandidateDialog.test.tsx` | [UI] |
| `AssignmentPanel.test.tsx` | [UI] |
| `RoleAdminForbidden.test.tsx` | [UI] |
| `RoleAdminEnglish.test.tsx` | [UI] |

パスは `frontend/src/features/roleadmin/` からの相対です。`RoleListPage.test.tsx` は共通のテストの関数（`describeNamedAdminListPage`・`describeNamedAdminNameDialog`・`describeNamedAdminDeleteDialog`・`describeNamedAdminRowActions`）を呼ぶだけで、`CandidateDialog.test.tsx`・`RoleAdminForbidden.test.tsx`・`RoleAdminEnglish.test.tsx` は一部を共通のテストの関数（`itBehavesAsUserCandidateDialog`・`itPassesNamedAdminListForbidden`・`itReplacesNamedAdminListWithForbiddenView`・`itShowsNamedAdminListInEnglish`）で流します。

## 表の目次

1. ロールの管理の画面の登録（`registration`）（13 列）
2. 実効の値の文字（`permissionLabels`）（10 列）
3. 失敗の文言の鍵（`failureMessageKey`・`knownCode`）（21 列）
4. 使用中の件数（`inUseCounts`）（5 列）
5. 外したときの影響（`removalImpact`）（6 列）
6. 権限の設定の写し（`permissionDraft`）（17 列）
7. ロールの作成・名前の変更の Modal（`NamedAdminNameDialog`、接頭辞 `roleadmin`）（10 列）
8. ロールの削除の確かめ（`NamedAdminDeleteDialog`、接頭辞 `roleadmin`）（6 列）
9. ロールの一覧の行の操作（`NamedAdminRowActions`、接頭辞 `roleadmin`）（9 列）
10. ロールの一覧（読み込みと表示）（12 列）
11. ロールの一覧（作成・名前の変更・削除）（11 列）
12. ロールの管理の API（要求と応答の写し）（20 列）
13. ロールの管理の API（応答の形の誤り）（8 列）
14. 権限の設定の右の表（`PermissionTable`）（10 列）
15. 権限の設定（`PermissionPanel`）（18 列）
16. ロールの詳細の枠（`RoleDetailPage`）（13 列）
17. 候補の Modal（`NamedAdminCandidateDialog`、接頭辞 `roleadmin`）（8 列）
18. 割り当て（`AssignmentPanel`）（13 列）
19. 一覧・詳細・割り当ての 403 の表（13 列）
20. 英語の表示と漏えいの横断（4 列）

## 重複候補の要約

- 全体で 20 枚の表・227 列（重複を消す前は 231 列）。段3で、機能の中の重複を4列消した（`failureMessage` の C04、`CandidateDialog` の C03 と、groupadmin で消した組と同じ形の `registration` の C13・`RoleNameDialog` の C04）。機能の中で重複が疑われる列の組は 17 組（ほとんどが、純粋な関数・部品・画面の層をまたいで同じ条件を確かめる組）。段4では列を足し引きしていない（227 列のまま）。
- 段4で、groupadmin と同じ形の列を共通のテスト（`src/shared/named-admin/testing/`）にまとめた（列は消していない。両機能に同じテストが流れる）:
  - まとめた: `RoleNameDialog.test.tsx` の全 10 列（`describeNamedAdminNameDialog`）、`DeleteConfirmDialog.test.tsx` の全 6 列（`describeNamedAdminDeleteDialog`）、`RoleRowActions.test.tsx` の全 9 列（`describeNamedAdminRowActions`。英語の名前の2列は `it.each` の2行にした）、`RoleListPage.test.tsx` の全 23 列（`describeNamedAdminListPage`）、`RoleAdminForbidden.test.tsx` の一覧の側の 4 列と骨組みの 1 列（`itPassesNamedAdminListForbidden`・`itReplacesNamedAdminListWithForbiddenView`）、`RoleAdminEnglish.test.tsx` の一覧の側の 1 列（`itShowsNamedAdminListInEnglish`）、`CandidateDialog.test.tsx` の 4 列（検索・上限・閉じる・axe。`itBehavesAsUserCandidateDialog`）。
  - アクセシビリティの検査（部品ごとの axe）と 403 の表は、まとめた後も機能ごとに流れる（共通のテストの1つの `it` が両機能に流れる）。
  - 残した（まとめない）: ロールに固有の部品（権限の設定・詳細の枠・割り当て・純粋な関数・API の包み）の候補。理由は各表の変換メモに書いた。
- 2巡目 段2 で、本番のコードから使われていなかった包み `RoleNameDialog`・`DeleteConfirmDialog`・`RoleRowActions` を消し、そのテストのファイル（`RoleNameDialog.test.tsx`・`DeleteConfirmDialog.test.tsx`・`RoleRowActions.test.tsx`）が呼んでいた共通のテストの関数を `RoleListPage.test.tsx` へ移した。あわせて、候補の Modal（`CandidateDialog`）を共通の部品 `NamedAdminCandidateDialog` へ移し、groupadmin の候補の Modal と1つにした（テストのファイル `CandidateDialog.test.tsx` は残し、描く部品と渡す値だけを替えた）。列・テストの名前・件数は変わらない（227 列のまま）。
- 目立つ重複（同じ IN・OU の組）:
  1. `roleadmin list page (NamedAdminListPage)#keeps the delete confirmation open with the busy message on ROLE_BUSY` と `roleadmin delete dialog (NamedAdminDeleteDialog)#stays open while submitting, ignores a second press and shows the busy message`（重なりの文言を Modal の中に出す）。段4: IN が違う（API の答えの code と親から渡す値）ため残した。
  2. `roleadmin list page (NamedAdminListPage)#keeps the dialog and the input on a duplicate name or BUSY, ...` と `roleadmin name dialog (NamedAdminNameDialog)#shows a server rejection under the field and a busy message inside the dialog, keeping the input`。段4: 層が違うため残した。
  3. `PermissionPanel#keeps the draft on ROLE_BUSY ...`・`#drops the draft and reloads on ROLE_NO_CHANGE`・`#reports a missing role when saving answers ROLE_NOT_FOUND` は、IN（スキーマの主権限を変えて保存）が同じで応答だけが違う（`it.each` にまとめる候補）。段4: 応答ごとに確かめる OU が違うため残した（`PermissionPanel` の表の変換メモ）。
  4. `failureMessage#chooses the message by the code and the scene` の `ROLE_BUSY` と `#does not change the message by the detail or the title of the server`（後者が前者の OU を含む）。→ 前者の `ROLE_BUSY` の確かめを消した。
  5. `PermissionTable#shows the column loading, empty and failed states, and retries` の失敗と `PermissionPanel#shows the column load failure with retry, ...`（部品と画面で同じ組）。
- その他（段4ではどれも残した。理由は各表の変換メモ）: `removalImpact`・`permissionDraft` の例のテストと同じファイルの性質ベースのテスト、`AssignmentPanel` の外したときの影響と `removalImpact`、`CandidateDialog` の済みの印と `AssignmentPanel` の足す、`RoleDetailPage` のタブの守りと `PermissionPanel` の木の守り。

## 表

## 登録・文言・純粋な関数

### ロールの管理の画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 登録の道の一覧と、認証・利用者の管理と合わせたシェルの検査 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | **[道の判定（`decideRoute`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.1 | └ `/admin/roles` |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.2 | └ `/admin/roles/7` |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-1.2.3 | └ `/admin/roles/7/assignments` |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.3 | └ サイドバーの項目 |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-1.4 | └ 登録のすべての文言（ja・en） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[ログインの状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 管理者 |   | ◯ |   |   | ◯ |   |   | ◯ |   |   | ◯ |   |   |
| IN | IN-2.2 | └ 管理者でない利用者 |   |   | ◯ |   |   | ◯ |   |   | ◯ |   |   | ◯ |   |
| IN | IN-2.3 | └ 未ログイン |   |   |   | ◯ |   |   | ◯ |   |   | ◯ |   |   |   |
| OU | OU-1 | **[道]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 機能の id は `roleadmin`、道は3つ、シェルの中・管理者向け・遅延読み込み | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 詳細（S4）と割り当て（S5）の道は同じ画面の部品 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ シェルの登録の検査が例外を出さない | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 画面を描く（`SCREEN`） |   | ◯ |   |   | ◯ |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.5 | └ 権限なし（`ADMIN_FORBIDDEN`） |   |   | ◯ |   |   | ◯ |   |   | ◯ |   |   |   |   |
| OU | OU-1.6 | └ ログインへ（`REDIRECT_TO_LOGIN`） |   |   |   | ◯ |   |   | ◯ |   |   | ◯ |   |   |   |
| OU | OU-2 | **[サイドバー]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 項目の id・文言のキー・道・順の値（240）・管理者向け・管理の区分 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.2 | └ 利用者の管理の後に並ぶ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.3 | └ 項目を出さない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[文言]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ ja と en のキーの組が一致し、すべて `roleadmin.` で始まり、空でない |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3.2 | └ サイドバーの名前が ja・en で決めた値 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3.3 | └ 差し込みの名前（`{{…}}`）の組が ja と en で同じ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3.4 | └ 文言にタグ（`<` と英字など）を含まない |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `roleadmin registration#registers three lazy ADMIN routes in the shell, S4 and S5 sharing one screen` [UI]
- C02〜C10: `roleadmin registration#decides %s by the login state` [UI] — `it.each` の道ごとに、さらに1つのメソッドの中の3つのログインの状態ごとに列を分けた
- C11・C12: `roleadmin registration#shows the sidebar item "ロール" (240) only to an administrator, after the user administration` [UI] — ログインの状態ごとに列を分けた。未ログインで選ぶ確かめ（元の C13）は段3で消した
- C14: `roleadmin registration#has every message in Japanese and English with the same placeholders and no markup` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C13（未ログインでサイドバーを選ぶ。残す側は C12）。`selectAdminSidebarItems` は `!loggedIn || !admin` の1つの分岐で空を返す。groupadmin の登録の表で消す候補とした組（その表の C12）と同じ形のため、共通のテストへまとめる段4のためにそろえて消した。道の判定（C02〜C10）の3つの状態は残した。
- 重複候補: C02〜C14 は groupadmin・roletransfer の登録のテストと同じ形（道 × ログインの状態、サイドバー、文言の検査）。機能をまたいで1つの `describe.each` にまとめる候補（末尾の「groupadmin との対応」を参照）。権限ごとの判定のため、まとめても3つの状態は残す。→ 残した（まとめない）: 道の数・サイドバーの順・並べる相手の機能・検査に渡す登録が機能ごとに違い、同じ形の登録のテストは roletransfer など段4のほかの担当の機能にもあるため、2つの機能だけで共通のテストを決めなかった。

### 実効の値の文字（`permissionLabels`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[主権限（main）]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 明示 | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ スキーマから継承・スキーマの表示名あり |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ スキーマから継承・表示名なし |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ テーブルから継承（カラム）・表示名なし |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.5 | └ テーブルから継承（カラム）・テーブルの表示名あり |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.6 | └ 既定（NONE） |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2 | **[補助権限（create・delete）]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ create を明示で可 |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.2 | └ delete を明示せず不可（create は明示） |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.3 | └ 主権限 FULL をスキーマから継承し、create・delete は明示せず可 |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[名前]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 親の表示名にタグ・`&`・引用符を含む |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[主権限の文字]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 値（明示） | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 値（スキーマ〈表示名〉から継承） |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 値（スキーマ〈物理名〉から継承） |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 値（テーブル〈物理名〉から継承） |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ 値（テーブル〈表示名〉から継承） |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.6 | └ 値（既定） |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2 | **[補助権限の文字]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 可（明示） |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ 不可（明示の印なし） |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.3 | └ 可（主権限の継承の文を使い回さない） |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[名前]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 名前をそのままの値として持つ（エスケープも解釈もしない） |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `permissionLabels#labels an explicit main permission` [UI]
- C02: `permissionLabels#labels a main permission inherited from the schema with its display name` [UI]
- C03・C04: `permissionLabels#falls back to the physical name when the display name of the parent is unknown` [UI] — スキーマ・テーブルの2つの入力に列を分けた
- C05: `permissionLabels#labels a main permission inherited from the table with its display name` [UI]
- C06: `permissionLabels#labels the default main permission` [UI]
- C07・C08: `permissionLabels#labels an auxiliary permission as allowed or denied and adds explicit only when set explicitly` [UI] — create・delete に列を分けた
- C09: `permissionLabels#does not reuse the inheritance of the main permission for the auxiliary permissions` [UI]
- C10: `permissionLabels#keeps names with markup as plain values` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。実効の値の文字が画面に出ることは `PermissionTable` の C02 で確かめる（層は別）。

### 失敗の文言の鍵（`failureMessage` の `failureMessageKey`・`knownCode`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[場面]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 名前（name） | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ 保存（save） |   |   | ◯ |   |   |   |   | ◯ | ◯ |   | ◯ |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 設定なしに戻す（clear） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 割り当て（assign） |   |   |   | ◯ |   | ◯ | ◯ |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ 割り当ての解除（unassign） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 削除（delete） |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |
| IN | IN-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 409 `ROLE_NAME_DUPLICATE` | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 400 `VALIDATION_FAILED` |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 409 `GROUP_BUSY` |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 404 `ROLE_NOT_FOUND` |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 404 `USER_NOT_FOUND` |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 404 `GROUP_NOT_FOUND` |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 409 `PERMISSION_TARGET_NOT_IN_DSL` |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 409 `DSL_NOT_APPLIED` |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ 409 `ROLE_NO_CHANGE` |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.11 | └ 409 `ROLE_BUSY` で detail・title に目印 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.12 | └ 409 の知らない code |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.13 | └ 500（code なし） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.14 | └ 通信の誤り |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.15 | └ 応答でない例外（Error） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.16 | └ 409 `ROLE_IN_USE`（件数なし） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[`knownCode`]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ undefined |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[文言の鍵]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 名前の重複 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 名前の誤り（名前の場面の 400） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 重なり（`roleadmin.busy`。ロール・グループの BUSY、detail・title で変わらない） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ ロール・利用者・グループが無い |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 保存の対象が DSL に無い |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ DSL 未適用 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ 変わらない旨は場面ごとの鍵（名前・保存・戻す・既に割り当て済み・既に外れている） |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.8 | └ 汎用の鍵（保存の場面の 400 を含む） |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.9 | └ 使用中（件数なし） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[`knownCode`]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ undefined を返す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01〜C10（C04 を除く）: `roleadmin failureMessage#chooses the message by the code and the scene` [UI] — code と場面の組ごとに列を分けた。`ROLE_BUSY`・保存の組（元の C04）は段3で消した
- C11〜C15: `roleadmin failureMessage#chooses the no-change message by the scene` [UI] — 場面ごとに列を分けた
- C16: `roleadmin failureMessage#does not change the message by the detail or the title of the server` [UI]
- C17〜C21: `roleadmin failureMessage#uses the general message for unknown codes, responses without a code and network errors` [UI]（C21 は同じメソッドの中の `knownCode` の確かめ）
- C22: `roleadmin failureMessage#reads the counts of ROLE_IN_USE only when both are integers` [UI] の最後の確かめ（件数なしの `ROLE_IN_USE` の鍵）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（`ROLE_BUSY`・保存の場面。残す側は C16 と C05）。`failureMessageKey` は `ROLE_BUSY`・`GROUP_BUSY` の case で場面を見ずに同じ鍵を返すため、場面の違う C16（名前の場面）と C05（`GROUP_BUSY`・割り当ての場面）が同じ分岐を通る。
- groupadmin の `failureMessage` の表（17 列）と、code × 場面の写しの形が同じ（末尾の「groupadmin との対応」）。roletransfer の `failureMessage` も同じ形。

### 使用中の件数（`failureMessage` の `inUseCounts`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答]** |   |   |   |   |   |
| IN | IN-1.1 | **[409 `ROLE_IN_USE`]** |   |   |   |   |   |
| IN | IN-1.1.1 | └ 利用者とグループの件数がどちらも整数 | ◯ |   |   |   |   |
| IN | IN-1.1.2 | └ 利用者の件数が文字列 |   | ◯ |   |   |   |
| IN | IN-1.1.3 | └ 利用者の件数が小数 |   |   | ◯ |   |   |
| IN | IN-1.1.4 | └ 件数の項目なし |   |   |   | ◯ |   |
| IN | IN-1.2 | └ 409 `ROLE_BUSY` で件数あり |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |
| OU | OU-1.1 | └ 利用者・グループの件数を返す | ◯ |   |   |   |   |
| OU | OU-1.2 | └ undefined |   | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01〜C05: `roleadmin failureMessage#reads the counts of ROLE_IN_USE only when both are integers` [UI] — 入力ごとに列を分けた（最後の確かめは `failureMessageKey` の表の C22）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。使用中の件数が画面に出ることは `RoleListPage` の削除の列で確かめる。groupadmin の `failureMessage` の表にも同じ形の件数の読み取りがある。

### 外したときの影響（`removalImpact`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[利用者のロール]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ 外すロールの出どころが直接だけ・ほかのロールあり | ◯ |   |   |   |   |   |
| IN | IN-1.2 | └ 外すロールが直接とグループの両方から来る |   | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 外すロールの出どころが直接だけ・ほかのロールなし |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 外すロールを持っていない（空） |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ 任意のロールの一覧と任意のロールの ID（性質ベース） |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ 任意のロールの一覧のすべてのロール（性質ベース） |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ ロールを失い、残る中で ID が最小のロールを次の作業ロールにする | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ ロールを失わず、次の作業ロールなし |   | ◯ |   | ◯ |   |   |
| OU | OU-1.3 | └ ロールを失い、次の作業ロールなし |   |   | ◯ |   |   |   |
| OU | OU-1.4 | └ 直接以外の出どころがあるか持っていなければ失わず、そうでなければ失う |   |   |   |   | ◯ |   |
| OU | OU-1.5 | └ 失うときの次の作業ロールは、残りの ID の最小（無ければ null） |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `removalImpact#loses the role when the only source is direct and names the smallest remaining role` [UI]
- C02: `removalImpact#keeps the role when it also comes through a group` [UI]
- C03: `removalImpact#gives no next role when nothing remains` [UI]
- C04: `removalImpact#does not lose a role that the user does not have` [UI]
- C05: `removalImpact#never loses the role when a source other than direct exists (property)` [Prop]
- C06: `removalImpact#names the remaining role with the smallest ID as the next working role (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C04 の組は C05・C06 の性質に含まれる。性質ベースのテストは決まりで入れるもののため残し、例のテストは読み手のための代表として残すか、`it.each` にまとめる。→ 残した（まとめない）: 例の 4 件は1つの式の短いテストで、`it.each` の表にすると行が増えた（試して 4 行増えた）ため、元の形に戻した。
- 外したときの影響が画面に出ることは `AssignmentPanel` の列で確かめる。

### 権限の設定の写し（`permissionDraft`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象の鍵（`targetKey`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ スキーマ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ テーブル |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ カラム |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[変更の記録（`applyChange`・`draftExplicit`・`toEntries`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ テーブルの主権限を変え、その後にサーバーの値へ戻す |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ カラムに補助権限つきの値を入れる |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[範囲の判定（`inScope`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ スキーマの範囲 × スキーマの対象 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ スキーマの範囲 × テーブルの対象 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ テーブルの範囲 × 同じテーブル |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ テーブルの範囲 × そのテーブルのカラム |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ テーブルの範囲 × 別のテーブルのカラム |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ テーブルの範囲 × スキーマの対象 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3.7 | └ テーブルの範囲 × 別のスキーマの同じ名前のテーブル |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4 | **[絞り込み（`retainDraft`）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ カラム2つの変更を、片方だけ受ける条件で絞る |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-5 | **[性質ベース]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 空の写し × 任意の範囲 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-5.2 | └ 任意の変更の列（記号・空白・引用符を含む名前）をすべてサーバーの値へ戻す |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-5.3 | └ 任意の変更の列 × 任意の範囲 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-5.4 | └ 任意の2つの対象 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[鍵]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 名前の JSON の配列 | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 違う対象は鍵も違い、同じ対象は鍵も同じ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[写し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 変えた値を記録し、戻すと写しから消え、サーバーの値を返す |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ カラムの entries は補助権限を null にする |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 条件を満たす対象だけが残る |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ すべて戻すと写しは空 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3 | **[範囲]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 範囲の中（true） |   |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 範囲の外（false） |   |   |   |   |   |   | ◯ |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |
| OU | OU-4 | **[entries]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 空 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4.2 | └ すべて範囲の中で、スキーマの範囲ならテーブル・カラムが null、テーブルの範囲ならそのテーブル、対象ごとに1件 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01〜C03: `permissionDraft#keys a target by the JSON array of its names` [UI] — 入力ごとに列を分けた
- C04: `permissionDraft#records a change and removes it when the value returns to the server value` [UI] — 変えてから戻す一連を1列にした
- C05: `permissionDraft#drops the auxiliary values of a column target` [UI]
- C06〜C12: `permissionDraft#limits a schema scope to the schema level and a table scope to the table and its columns` [UI] — 入力ごとに列を分けた
- C13: `permissionDraft#keeps only the targets that the predicate accepts` [UI]
- C14: `permissionDraft#gives empty entries for an empty draft (property)` [Prop]
- C15: `permissionDraft#removes every target from the draft once all values return to the server values (property)` [Prop]
- C16: `permissionDraft#never puts a target outside the scope into the entries and keeps one entry per target (property)` [Prop]
- C17: `permissionDraft#does not let two different targets share a key whatever their names contain (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 の「戻すと消える」は C15 の性質に含まれる。C01〜C03 は C17 の性質（鍵の一意）と別の確かめ（鍵の形）で、重ならない。性質ベースのテストは決まりで入れるもののため残す。
- 重複候補: C06〜C12 は、C16 の性質の中で `inScope` を使って確かめる部分と重なるが、C16 は `inScope` 自身の正しさを前提にしている。例のテストは残す価値がある。

## 共通の部品（`src/shared/named-admin/`）

### ロールの作成・名前の変更の Modal（`NamedAdminNameDialog`、接頭辞 `roleadmin`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[props]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 作成・送信中でない | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |
| IN | IN-1.2 | └ 名前の変更・制御文字を含む始めの名前 |   |   |   |   | ◯ | ◯ |   |   |   |   |
| IN | IN-1.3 | └ 名前の変更・サーバーの拒否（重複）と Modal の中の文言（重なり） |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.4 | └ 送信中・待ちが長い |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.5 | └ 名前の変更・64 文字の始めの名前・サーバーの拒否（変わらない） |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[入れる名前]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ちょうど 64 コードポイント（サロゲートペアを1と数える） | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 65 コードポイント |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 空 |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 前後に空白があり、除くと 64 文字 |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.6 | └ 制御文字を含む（始めの名前のまま送る） |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.7 | └ 幅の無い空白（書式文字 Cf）を含む |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3 | **[操作]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 送る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-3.2 | └ 描いただけ |   |   |   |   |   |   | ◯ |   |   | ◯ |
| IN | IN-3.3 | └ Escape と送るを押す |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.4 | └ やめるを押す |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[送信]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 入れた名前のまま送る（前後の空白も含めて） | ◯ |   |   | ◯ |   | ◯ |   |   |   |   |
| OU | OU-1.2 | └ 送らない |   | ◯ | ◯ |   | ◯ |   |   | ◯ |   |   |
| OU | OU-2 | **[文字数]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 残り 0 文字 | ◯ |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3 | **[入力の誤り]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 長すぎる旨を欄の下に出し、aria-invalid と aria-describedby で結ぶ |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 名前を入れる旨 |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ 制御文字を使えない旨 |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4 | **[サーバーの拒否・知らせ]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ サーバーの拒否を欄の下に出し aria-describedby で結ぶ |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4.2 | └ 重なりの文言を Modal の中の警告に出す |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4.3 | └ 入れた値を保ち、Modal の名前は「名前を変える」 |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4.4 | └ 変わらない旨を出す |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-5 | **[送信中]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ やめるを押せず、待ちの案内を出し、閉じず、2回目を送らない |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-6 | **[やめる・フォーカス]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ はじめのフォーカスは入力の欄、やめるで知らせを1回 |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-7 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-7.1 | └ 誤りと 64 文字の名前で axe の違反が無い |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `roleadmin name dialog (NamedAdminNameDialog)#sends a name of exactly 64 code points, counting a surrogate pair as one` [UI]
- C02: `roleadmin name dialog (NamedAdminNameDialog)#rejects 65 code points with the message under the field and does not send` [UI]
- C03: `roleadmin name dialog (NamedAdminNameDialog)#rejects an empty name` [UI] — 段3で空白だけの確かめ（元の C04）を消し、名前を直した
- C05: `roleadmin name dialog (NamedAdminNameDialog)#counts the length after removing surrounding white space` [UI]
- C06・C07: `roleadmin name dialog (NamedAdminNameDialog)#rejects a control character and accepts a zero width space (Cf)` [UI] — 拒む・受けるに列を分けた
- C08: `roleadmin name dialog (NamedAdminNameDialog)#shows a server rejection under the field and a busy message inside the dialog, keeping the input` [UI]
- C09: `roleadmin name dialog (NamedAdminNameDialog)#keeps the dialog open while submitting and shows the slow notice` [UI]
- C10: `roleadmin name dialog (NamedAdminNameDialog)#calls onCancel from the cancel button and puts the first focus on the input` [UI]
- C11: `roleadmin name dialog (NamedAdminNameDialog)#has no accessibility violations with an error and a 64 character name` [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminNameDialog`（`src/shared/named-admin/testing/namedAdminDialogTests.tsx`）が作る。`RoleListPage.test.tsx` がロールの違い（`testing/roleAdminProfile.tsx`）を渡して呼ぶだけで、groupadmin の `GroupNameDialog.test.tsx` も同じ関数を呼ぶ。部品は共通の部品 `NamedAdminNameDialog` に接頭辞 `roleadmin` を渡して描く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C04（空白だけ。残す側は C03）。`validateAdminName` は前後の空白を除いてから長さ 0 を `required` にする1つの分岐で、空と空白だけは同じ道を通る。空白だけの判定は `shared/validation/validateAdminName.test.ts` が確かめる。groupadmin の名前の Modal の表で消す候補とした組（その表の C04）と同じ形のため、そろえて消した。
- 重複候補: C01 と C05 は「除いた後に 64 文字で送る」組を共有する（C05 は前後の空白、C01 はサロゲートペアの数え方）。IN が違うため残す価値がある。
- まとめた: 部品は `src/shared/named-admin/` の `NamedAdminNameDialog` の薄い包みで、groupadmin の `GroupNameDialog` のテストと同じ IN・OU を同じ順で確かめていたため、共通のテスト `describeNamedAdminNameDialog` に1つにし、ロールの違いを渡して両機能に流す形にした。部品ごとのアクセシビリティの確かめ（C11）も機能ごとに流れる。
- 移した（2巡目 段2）: 本番のコードから使われていなかった包み `RoleNameDialog`（`NamedAdminNameDialog` に接頭辞を渡すだけ）を消し、`RoleNameDialog.test.tsx` の `describeNamedAdminNameDialog` の呼び出しを `RoleListPage.test.tsx` へ移した。本番では一覧の画面の本体が `NamedAdminNameDialog` に接頭辞 `roleadmin` を渡して描くため、テストも同じ形で描く。C01〜C11 の IN・OU と名前は変わらない。

### ロールの削除の確かめ（`NamedAdminDeleteDialog`、接頭辞 `roleadmin`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[props]** |   |   |   |   |   |   |
| IN | IN-1.1 | └ 名前あり・送信中でない | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.2 | └ 送信中・待ちが長い・Modal の中の文言（重なり） |   |   |   | ◯ |   |   |
| IN | IN-1.3 | └ 名前がタグ（script）の形 |   |   |   |   | ◯ |   |
| IN | IN-1.4 | └ 64 文字の名前・Modal の中の文言（汎用） |   |   |   |   |   | ◯ |
| IN | IN-2 | **[操作]** |   |   |   |   |   |   |
| IN | IN-2.1 | └ 描いただけ | ◯ |   |   |   | ◯ | ◯ |
| IN | IN-2.2 | └ やめるを押す |   | ◯ |   |   |   |   |
| IN | IN-2.3 | └ 削除を押す |   |   | ◯ |   |   |   |
| IN | IN-2.4 | └ Escape と削除を押す |   |   |   | ◯ |   |   |
| OU | OU-1 | **[表示]** |   |   |   |   |   |   |
| OU | OU-1.1 | └ alertdialog の名前と、名前を入れた確かめの文 | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ はじめのフォーカスは「やめる」 | ◯ |   |   |   |   |   |
| OU | OU-1.3 | └ 名前を文字のまま出す（script の要素を作らない） |   |   |   |   | ◯ |   |
| OU | OU-2 | **[知らせ]** |   |   |   |   |   |   |
| OU | OU-2.1 | └ やめるの知らせを1回、削除の知らせは無い |   | ◯ |   |   |   |   |
| OU | OU-2.2 | └ 削除の知らせを1回 |   |   | ◯ |   |   |   |
| OU | OU-2.3 | └ 送信中はやめるを押せず、閉じず、2回目を送らない |   |   |   | ◯ |   |   |
| OU | OU-2.4 | └ Modal の中の警告に重なりの文言、待ちの案内を出す |   |   |   | ◯ |   |   |
| OU | OU-3 | **[アクセシビリティ]** |   |   |   |   |   |   |
| OU | OU-3.1 | └ 64 文字の名前と文言で axe の違反が無い |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `roleadmin delete dialog (NamedAdminDeleteDialog)#is an alertdialog with the confirmation text and the first focus on cancel` [UI]
- C02: `roleadmin delete dialog (NamedAdminDeleteDialog)#does not confirm when cancelled` [UI]
- C03: `roleadmin delete dialog (NamedAdminDeleteDialog)#confirms from the delete button` [UI]
- C04: `roleadmin delete dialog (NamedAdminDeleteDialog)#stays open while submitting, ignores a second press and shows the busy message` [UI]
- C05: `roleadmin delete dialog (NamedAdminDeleteDialog)#shows a name that looks like markup as plain text` [UI]
- C06: `roleadmin delete dialog (NamedAdminDeleteDialog)#has no accessibility violations with a 64 character name and a message` [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminDeleteDialog`（`src/shared/named-admin/testing/namedAdminDialogTests.tsx`）が作り、`RoleListPage.test.tsx` が呼ぶ。確かめの文（権限の設定も消える旨）はロールの違い（`deleteConfirmText`）として渡し、部品は共通の部品 `NamedAdminDeleteDialog` に接頭辞 `roleadmin` を渡して描く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: groupadmin の `DeleteConfirmDialog`（6 列）と同じ IN・OU だったため、共通のテスト `describeNamedAdminDeleteDialog` に1つにした。
- 残した（まとめない）: roletransfer の `ApplyConfirmDialog` も、はじめのフォーカス・やめると送らない・送信中は閉じないの組を共有するが、部品が別（共通の部品ではない）で、段4のほかの担当の受け持ちのため。
- C02 と C03 は roletransfer の `ApplyConfirmDialog` では1つのメソッドにまとめている。
- 移した（2巡目 段2）: 本番のコードから使われていなかった包み `DeleteConfirmDialog`（`NamedAdminDeleteDialog` に接頭辞を渡すだけ）を消し、`DeleteConfirmDialog.test.tsx` の `describeNamedAdminDeleteDialog` の呼び出しを `RoleListPage.test.tsx` へ移した。C01〜C06 の IN・OU と名前は変わらない。

### ロールの一覧の行の操作（`NamedAdminRowActions`、接頭辞 `roleadmin`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[props]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 日本語・busy でない・ふつうの名前 | ◯ | ◯ | ◯ |   |   |   | ◯ |   |   |
| IN | IN-1.2 | └ 日本語・busy |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ 英語・busy でない |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ 英語・busy |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ 名前にタグ・`&`・引用符を含む |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.6 | └ 64 文字の名前 |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[操作]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 描いただけ | ◯ |   |   |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2.2 | └ 操作のボタンを押し、削除を選ぶ |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 操作のボタンを押す（配置の矩形を与える） |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ busy の操作のボタンを押す |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.5 | └ 操作のボタンを押してメニューを開く |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[開くのリンク]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 詳細の道へのリンクで、名前は「〈名前〉を開く」、見える文字は「開く」 | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[メニュー]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 名前を変える・削除の2つ、選んだものを知らせる |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ bottom-end（メニューの右端をボタンの右端にそろえる） |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ busy の間は開かず、選んでも知らせない |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3 | **[操作のボタンの名前]** |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 「操作: 〈名前〉（処理中）」 |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ 「Actions: 〈名前〉」 |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.3 | └ 「Actions: 〈名前〉 (processing)」（前の空白を保つ） |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.4 | └ テストの id の中にあり、見える文字は「操作」だけ |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.5 | └ 名前の記号を文字のまま名前に入れ、タグの要素を作らない |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ メニューを開いた状態で WCAG 2.0・2.1 の A・AA の規則の違反が無い（コントラストなどは外す） |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `roleadmin row actions (NamedAdminRowActions)#links "open" to the detail with the name in its accessible name` [UI]
- C02: `roleadmin row actions (NamedAdminRowActions)#opens the menu with rename and delete and reports the choice` [UI]
- C03: `roleadmin row actions (NamedAdminRowActions)#places the menu at bottom-end (its right edge on the trigger right edge)` [UI]
- C04: `roleadmin row actions (NamedAdminRowActions)#marks the trigger busy and does not open the menu while busy` [UI]
- C05・C06: `roleadmin row actions (NamedAdminRowActions)#names the English trigger starting with the visible label ($state)`（idle・busy） [UI] — `it.each` の行ごとに列を分けた（段4で、辞書を引くだけの英語の2つの `it` を `it.each` にまとめた）
- C07: `roleadmin row actions (NamedAdminRowActions)#keeps the test id and the visible text of the trigger` [UI]
- C08: `roleadmin row actions (NamedAdminRowActions)#keeps markup-like characters of the name as plain text in the name` [UI]
- C09: `roleadmin row actions (NamedAdminRowActions)#has no accessibility violations with a 64 character name and the menu open` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: groupadmin の `GroupRowActions`（9 列）と同じ IN・OU を同じ順で確かめていたため、共通のテスト `describeNamedAdminRowActions`（`src/shared/named-admin/testing/namedAdminDialogTests.tsx`）に1つにし、ロールの違い（詳細の道）を渡して両機能に流す形にした。C05・C06 は `it.each` の2行にした。
- 移した（2巡目 段2）: 本番のコードから使われていなかった包み `RoleRowActions`（`NamedAdminRowActions` に接頭辞・ID・名前・詳細の道を渡すだけ）を消し、`RoleRowActions.test.tsx` の `describeNamedAdminRowActions` の呼び出しを `RoleListPage.test.tsx` へ移した。テストの部品は共通の部品 `NamedAdminRowActions` に接頭辞 `roleadmin` と詳細の道（`roleDetailPath`）を渡して描く。C01〜C09 の IN・OU と名前は変わらない。
- C09 の axe は規則を WCAG の A・AA に絞り、`color-contrast`・`link-in-text-block` を外している。テストのコメントでは、jsdom で計算できないため実際のブラウザ（E2E の 140）で確かめるとしている。`project.md` の Forbidden（規則を外して違反を通さない）との関係は、[要確認: 規則の絞り込みが Forbidden の「規則の絞り込み」に当たらないと判断した記録があるか]

### ロールの一覧（`RoleListPage` → `NamedAdminListPage`・`useRoleList` → `useNamedAdminList`）（読み込みと表示）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧の応答]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 3件 | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 見本の7件（64 文字の名前・タグの形の名前・幅の無い空白を含む名前） |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 0件 |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 通信の誤りの後に1件 |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 20件（全 25 件）の後、2ページ目を待たせてから 5 件 |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 20件（全 25 件）の後、2ページ目が空（全 20 件に減った）、その後に1ページ目 |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.7 | └ StrictMode で読み込みが2つ重なり、後の答えが先に返る |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.8 | └ 答えを待つ間に画面を離れる |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.9 | └ 1件を表示した後、10 分たつ |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.10 | └ 答えが来ない（読み込み中） |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.11 | └ 失敗（既定の差し替えの拒否） |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.12 | └ 64 文字の名前を含む見本 |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 描いただけ | ◯ | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 空の案内の作成のボタンを押す |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 「もう一度」を押す |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 読み込み中に「次へ」を2回押す |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 「次へ」を押す |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1 | **[表示]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 行の操作の名前は「操作: 〈名前〉」で行の数だけある | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ サーバーの順で行を出し、数（人）を出す |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ タグの形の名前を文字のまま出す（script・img の要素を作らない） |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 件数の状態の文（何件目 / 全何件） |   | ◯ |   |   | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-1.5 | └ 空の案内を出し、作成の Modal が開く |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 読み込めない旨を出し、もう一度で表を出す |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ 新しい答えだけを描き、古い答えを捨てる |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2 | **[読み込みの回数・ページ]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 一覧を1回だけ読む（1ページ目） | ◯ | ◯ |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ 2回目の「次へ」を捨て、ページ 1・2 だけを読む |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 空になったページの後に最後のページを1回だけ読む |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3 | **[フォーカス]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 見出しへ移る |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-4 | **[画面を離れた後]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ console.error を出さない |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-5 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 読み込み中で axe の違反が無い |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-5.2 | └ 失敗で axe の違反が無い |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-5.3 | └ 表示で axe の違反が無い |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `roleadmin list page (NamedAdminListPage)#names the row actions with the visible label without extra list requests` [UI]
- C02: `roleadmin list page (NamedAdminListPage)#shows the rows in server order with counts, and names that look like markup as text` [UI]
- C03: `roleadmin list page (NamedAdminListPage)#shows the empty guide with a create button when the list is empty` [UI]
- C04: `roleadmin list page (NamedAdminListPage)#shows the load failure and reloads with "retry", moving focus to the heading` [UI] — 失敗から読み直しまでの一連を1列にした
- C05: `roleadmin list page (NamedAdminListPage)#pages forward, drops a second press while reloading, and moves focus when the button disappears` [UI] — 一連を1列にした
- C06: `roleadmin list page (NamedAdminListPage)#reads the last page once when the requested page has become empty` [UI]
- C07: `roleadmin list page (NamedAdminListPage)#draws only the latest answer when two loads answer in reverse order` [UI]
- C08: `roleadmin list page (NamedAdminListPage)#ignores an answer after leaving the screen and never reloads on its own`（離れた後の答え）[UI]
- C09: 同上（自分で読み直さない）[UI] — 1つのメソッドの独立した2つの描画を分けた
- C10〜C12: `roleadmin list page (NamedAdminListPage)#has no accessibility violations in the loading, failed and populated states`（読み込み中・失敗・表示）[UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminListPage`（`src/shared/named-admin/testing/namedAdminListTests.tsx`）が作る。`RoleListPage.test.tsx` はロールの違い（`testing/roleAdminProfile.tsx`）を渡して呼ぶだけで、部品はロールの包み `RoleListPage` を描く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（共通の部品）: C01〜C12 のすべてが `NamedAdminListPage`・`useNamedAdminList` の振る舞いを確かめる。ロールに固有なのは数の列（利用者・グループ）・文言・道だけで、groupadmin の一覧の表（読み込みと表示、12 列）と同じ IN・OU を同じ順で持つ。→ まとめた: 共通のテスト `describeNamedAdminListPage` に1つにし、ロールの違い（数の列の見本・文言の「ロール」・道・code の頭）を渡して両機能に流す形にした。C10〜C12 のアクセシビリティも機能ごとに流れる。
- 重複候補: C01 と C09 は OU-2.1（1回だけ読む）を共有するが、C01 は描画の直後、C09 は 10 分の後で、確かめる性質が違う。
- 重複候補: C02 の OU-1.3（タグの形の名前を文字のまま）は、行の操作の表の C08 と、削除の確かめの表の C05 と同じ性質を別の部品で確かめる。部品ごとに出す場所が違うため、消す要は低い。
- C07（逆の順の答え）は、共通の最新の読み込みの関数（`shared/latest-load`）のテストと同じ性質を画面の配線で確かめる。「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と画面の配線）、画面の側にしかない StrictMode の二重の読み込みを通るため。

### ロールの一覧（`RoleListPage` → `NamedAdminListPage`・`useRoleList` → `useNamedAdminList`）（作成・名前の変更・削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作成]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 名前を入れて送り、成功 | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 送って 409 `ROLE_NAME_DUPLICATE` |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 続けて送って 409 `ROLE_BUSY` |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[名前の変更]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 答えを待つ間に送るを2回押し、その後に成功 |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 送って 409 `ROLE_NO_CHANGE` |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 続けて送って 404 `ROLE_NOT_FOUND` |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3 | **[削除]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 確かめでやめる |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.2 | └ 確かめて削除し、成功 |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.3 | └ 409 `ROLE_IN_USE`（利用者とグループの件数あり） |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.4 | └ 409 `ROLE_IN_USE`（件数を読めない） |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.5 | └ 409 `ROLE_BUSY` |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[送るもの]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 入れた名前で作成を呼ぶ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 名前の変更は1回だけ、ロールの ID と新しい名前で呼ぶ |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 削除を呼ばない |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.4 | └ ロールの ID で削除を呼ぶ |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2 | **[Modal]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 閉じる | ◯ |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.2 | └ 重複の旨を欄の下に出す |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 重なりの旨を Modal の中に出し、入力を残す |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 同じ名前の旨を欄の下に出す |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.5 | └ 削除の確かめが閉じる |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-2.6 | └ 削除の確かめを開いたまま、重なりの旨を中に出す |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[知らせ]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 作った旨 | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 名前を変えた旨 |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ ロールが無い旨 |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.4 | └ 削除した旨 |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.5 | └ 使用中の旨（利用者とグループの件数）と、割り当ての道へのリンク |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.6 | └ 使用中の旨（件数なし）と、割り当ての道へのリンク |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.7 | └ サーバーの文言（detail の目印）を出さない |   | ◯ | ◯ |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-4 | **[読み直し]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 今のページを読み直す | ◯ |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4.2 | └ 読み直さない |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-5 | **[フォーカス]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 行の操作のボタンへ戻る |   |   |   | ◯ |   |   | ◯ |   |   |   |   |
| OU | OU-5.2 | └ 見出しへ移る |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-5.3 | └ 読み直した後も行の操作のメニューを開ける |   |   |   |   |   | ◯ |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `roleadmin list page (NamedAdminListPage)#creates an item, closes the dialog, announces it and reloads the current page` [UI]
- C02: `roleadmin list page (NamedAdminListPage)#keeps the dialog and the input on a duplicate name or BUSY, and never shows the detail`（重複）[UI]
- C03: 同上（BUSY）[UI] — 同じ Modal で続けて送るが、答えごとに OU が独立するため列を分けた
- C04: `roleadmin list page (NamedAdminListPage)#sends only once when submit is pressed twice while the request is in flight` [UI]
- C05: `roleadmin list page (NamedAdminListPage)#shows "no change" under the field, and closes and reloads on ROLE_NOT_FOUND`（同じ名前）[UI]
- C06: 同上（ロールが無い）[UI] — 答えごとに列を分けた
- C07: `roleadmin list page (NamedAdminListPage)#sends nothing when the delete is cancelled, and deletes after confirmation`（やめる）[UI]
- C08: 同上（削除）[UI] — やめる・削除の独立した2つの操作を分けた
- C09: `roleadmin list page (NamedAdminListPage)#explains ROLE_IN_USE with the counts, or without counts when they cannot be read`（件数あり）[UI]
- C10: 同上（件数なし）[UI] — ループの要素ごとに列を分けた
- C11: `roleadmin list page (NamedAdminListPage)#keeps the delete confirmation open with the busy message on ROLE_BUSY` [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminListPage` が作る（前の表と同じ）。テストの名前の code（`ROLE_*`）は、ロールの違い（`codePrefix`）から組む。C09 のテストの名前は groupadmin と同じ形（`explains ROLE_IN_USE with the counts, or without counts when they cannot be read`）にし、割り当てへのリンク（OU-3.5・OU-3.6）はロールの違い（`inUse.linkHref`）があるときに確かめる。

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補（共通の部品）: C01〜C11 のすべてが `useNamedAdminList` の状態の移り変わりと `NamedAdminListPage` の配線を確かめる。groupadmin の一覧の表（作成・名前の変更・削除、11 列）と同じ IN・OU を同じ順で持ち、違いは code の名前（`ROLE_*`）と、使用中の旨に割り当ての画面へのリンクを添えること（ロールだけ）。→ まとめた: 共通のテスト `describeNamedAdminListPage` に1つにした。違い（code の頭 `ROLE`・使用中の断りに添える数と期待の知らせ・割り当てへのリンク）はロールの違いとして渡す。
- 重複候補: C02・C03 は、名前の Modal の表の C08（サーバーの拒否と重なりを親から渡したときの描画）と同じ OU。一覧の側は code から文言への写しを通す価値があるため、Modal の側の C08 を消す候補にするか、片方に寄せる。→ 残した（まとめない）: 層が違い（code からの写しと、親から渡した値の描画）、片方を消すと IN が減るため。
- 重複候補: C09・C10 の文言の選び方は、`inUseCounts` の表の C01・C02 と `failureMessageKey` の表の C22 を画面を通して確かめる。画面の側は文言の差し込みとリンクを確かめる価値があり「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と画面）、画面の側は文言の差し込みとリンクを確かめるため。
- 重複候補: C11 と削除の確かめの表の C04 は、重なりの文言を Modal の中に出す同じ OU（一覧の側は code からの写し、確かめの側は親から渡す描画）。片方に寄せる「まとめる候補」。→ 残した（まとめない）: IN が違う（一覧は API の答えの code、確かめは親から渡す値）ため。
- 重複候補: C07 と削除の確かめの表の C02（やめると送らない）は、部品の層と画面の層で同じ組。画面の側はフォーカスが戻ることを足す。

## API の包み

### ロールの管理の API（`roleAdminApi`）（要求と応答の写し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[ロール]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 一覧の2ページ目を読む（応答に知らない項目） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 1件を読む（応答に知らない項目） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 作る |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 名前を変える |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ 消す |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2 | **[権限の木]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ スキーマの段を読む |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ テーブルの段を読む（スキーマの名前に `/`・`?`・`#`・`%`） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ カラムの段を読む（名前に `&`・`=`） |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 節の応答に知らない項目 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[権限の保存]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 保存（範囲にカラムの名前、entries に知らない項目を混ぜる） |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 設定なしに戻す |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-4 | **[割り当て]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 割り当てを読む（出どころの種類・パスワードのハッシュの項目を含む応答） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-4.2 | └ 利用者を割り当てる |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-4.3 | └ グループを割り当てる |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-4.4 | └ 利用者を外す |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4.5 | └ グループを外す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-5 | **[候補と利用者のロール]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ グループの一覧を読む |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-5.2 | └ 利用者を探す（空白・`&`・`?` を含む検索の文字） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-5.3 | └ 利用者のロールを読む |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-5.4 | └ 利用者を空の文字で探す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[道と方法]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ `GET /api/admin/roles?page=2` | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ `/api/admin/roles/5`（GET） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ `POST /api/admin/roles`、本文は名前だけ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ `PUT /api/admin/roles/5`、本文は名前 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ `DELETE /api/admin/roles/5` |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 権限の木の道、名前は問い合わせの文字に符号化して入れる |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ `PUT …/permissions`、本文は範囲の名前（カラムなし）と entries の決めた項目だけ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.8 | └ `POST …/permissions/clear`、本文は対象の名前だけ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.9 | └ `…/assignments`（読む） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.10 | └ 割り当ての本文は userId か groupId の片方だけ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-1.11 | └ `DELETE …/assignments/users/7`・`…/groups/2` |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |
| OU | OU-1.12 | └ `/api/admin/groups?page=1` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.13 | └ `/api/admin/users?page=1&q=…`（符号化） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.14 | └ `/api/admin/users/7/roles` |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.15 | └ q を付けない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[応答の写し]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 決めた項目だけを写す（知らない項目を落とす） | ◯ | ◯ |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   | ◯ | ◯ |   |   |
| OU | OU-2.2 | └ 作ったロールを返す |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 出どころの種類（`type`）を `kind` に写す |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |

#### 2. 列とテストの対応表
- C01: `roleAdminApi requests#reads a role page and maps only the known fields` [UI]
- C02〜C05: `roleAdminApi requests#reads, creates, renames and deletes a role with only the name in the body` [UI] — 関数ごとに列を分けた
- C06〜C08: `roleAdminApi requests#puts schema and table names into the query of the permission tree paths` [UI] — 関数ごとに列を分けた
- C09: `roleAdminApi requests#maps permission nodes and drops unknown fields` [UI]
- C10: `roleAdminApi requests#saves only the scope names and the entry fields, without columnName in the scope` [UI]
- C11: `roleAdminApi requests#clears targets with only the target names` [UI]
- C12: `roleAdminApi requests#reads assignments and maps the source type to the kind` [UI]
- C13〜C16: `roleAdminApi requests#assigns and unassigns with only one of userId and groupId` [UI] — 関数ごとに列を分けた
- C17〜C19: `roleAdminApi requests#reads candidates and the roles of a user` [UI] — 関数ごとに列を分けた
- C20: `roleAdminApi requests#searches without q when the search text is empty` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C09 はどちらもスキーマの段を読むが、C06 は道、C09 は応答の写しを確かめる。IN を合わせれば1つにまとめられる（同じ層）。
- C12 は利用者の応答からパスワードのハッシュの項目を落とすことを OU-2.1 で確かめる。秘密の値を写さない確かめのため、消す候補にしない。
- 割り当ての読み取り（C12）はメールアドレスを写す。画面はメールアドレスを出す（`AssignmentPanel`）。

### ロールの管理の API（`roleAdminApi`）（応答の形の誤り）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[応答]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | **[権限の節（スキーマの段）]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1.1 | └ 継承の元が知らない値 | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.1.2 | └ 表示名が無い |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.1.3 | └ 一覧の包みが無く配列 |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.2 | **[利用者のロール]** |   |   |   |   |   |   |   |   |
| IN | IN-1.2.1 | └ 出どころの種類が DIRECT・GROUP 以外 |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.2.2 | └ 配列でない |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.3 | └ ロールの一覧で ID が文字列 |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.4 | └ ロールの1件が JSON でない |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.5 | └ 削除が 409 `ROLE_IN_USE`（件数あり） |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 通信の誤りとして退ける | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-1.2 | └ サーバーの誤りを code つきでそのまま渡す |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `roleAdminApi response shapes#rejects a node with an unknown inheritedFrom or a missing field as a network error` [UI] — 応答ごとに列を分けた
- C04: `roleAdminApi response shapes#rejects a source type other than DIRECT and GROUP` [UI]
- C05〜C07: `roleAdminApi response shapes#rejects roles of a user that are not an array and a page with a wrong type` [UI] — 応答ごとに列を分けた
- C08: `roleAdminApi response shapes#passes the error of the server through with its code` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C01〜C07 は OU が同じで、`it.each` の表にまとめられる（列は減らない）。→ 残した（まとめない）: 3つの `it` は応答と呼ぶ関数がそれぞれ違い、表にすると1行ごとに応答と呼び出しを書くため行は減らず、`it` の数だけが増えるため。
- groupadmin の `groupAdminApi`（14 列）も、要求の道・本文と応答の形の誤りを同じ書き方で確かめる。API ごとに道と本文が違うため、共通の `describe.each` にする利点は小さい。

## 権限の設定（ロールに固有の部品）

### 権限の設定の右の表（`PermissionTable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[節]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ スキーマ（表示名あり） | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |   |
| IN | IN-1.2 | └ テーブル（スキーマから継承・スキーマの表示名なし）とカラム（既定） |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ テーブル（カラムの読み込み中） |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.4 | └ テーブル（カラムなし） |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.5 | └ テーブル（カラムの読み込みに失敗） |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.6 | └ テーブルとカラムの名前がタグ（script）の形・カラムが今の DSL に無い |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.7 | └ テーブルとカラム2つ |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[写し・状態]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 写しに主権限の変更あり |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ busy |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3 | **[操作]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ CREATE の Select で不可を選ぶ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 主権限の Select で設定なしを選ぶ |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 「もう一度」を押す |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.4 | └ 「設定を消す」を押す |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.5 | └ 描いただけ |   |   | ◯ | ◯ | ◯ | ◯ |   | ◯ |   | ◯ |
| OU | OU-1 | **[Select]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 名前に対象の表示名が入り、対象・欄・値（不可）を知らせる | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 設定なしは null として知らせ、主権限の選択肢は 設定なし・NONE・READ・FULL |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 写しの値を出し、行に「（未保存）」 |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ すべて押せない |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[実効の値・名前]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 親の表示名が無ければ物理名で継承の元を書き、カラムの既定を書く |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ 名前を文字のまま描く（script の要素を作らない） |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[カラムの状態]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 読み込み中の文 |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ カラムが無い旨 |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.3 | └ もう一度で読み直しを1回知らせる |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.4 | └ 今の DSL に無い印と、設定を消すの知らせ（そのカラム） |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ テーブルとカラムで axe の違反が無い |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01・C02: `PermissionTable#names each select after its target and reports a change with the field and value` [UI] — 2つの Select の操作に列を分けた
- C03: `PermissionTable#shows the draft value in the select and marks the row unsaved` [UI]
- C04: `PermissionTable#uses the physical name when the parent display name is missing, and shows the default source` [UI]
- C05〜C07: `PermissionTable#shows the column loading, empty and failed states, and retries` [UI] — 3つの独立した描画に列を分けた
- C08: `PermissionTable#disables every select while busy` [UI]
- C09: `PermissionTable#draws names that look like markup as text, and offers clear for an orphan column` [UI]
- C10: `PermissionTable#has no accessibility violations for a table with columns` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04 の文字は `permissionLabels` の C03・C06 と同じ組（物理名での継承・既定）を描画の層で確かめる。価値は別。
- 重複候補: C03 は `PermissionPanel` の C04（変えると「（未保存）」）と同じ OU を、写しを渡す部品の層で確かめる。
- 重複候補: C07 は `PermissionPanel` の C15（カラムの読み込みの失敗ともう一度）と同じ組。画面の層は実際に読み直してカラムの表を出す。

### 権限の設定（`PermissionPanel`・`useRolePermissions`・`useUnsavedGuard`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[木の応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ スキーマ1つ（明示）・テーブル1つ（スキーマから継承）・カラム1つ（テーブルから継承） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ テーブルが今の DSL に無く明示あり、カラムも今の DSL に無い（明示ありとなし） |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ スキーマの段が 409 `DSL_NOT_APPLIED` |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ カラムの段が1回目に 500 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ カラムの1つの名前がタグの形で今の DSL に無い |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 開いただけ | ◯ |   | ◯ |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ テーブルを選ぶ |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.3 | └ スキーマの主権限を変え、元の値へ戻す |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ テーブルの DELETE とカラムの主権限を変えて保存 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ スキーマの主権限を変えて保存 |   |   |   |   |   | ◯ | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ テーブルとカラムの主権限を変え、カラムが今の DSL から消えた後に保存 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 今の DSL に無いテーブルで「設定を消す」 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 変えた後に別の節を選び、留まる |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.9 | └ 変えた後に別の節を選び、移る |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.10 | └ 変えた後にブラウザで戻る |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.11 | └ テーブルを選び、もう一度を押す |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.12 | └ カラムの主権限を変えて「変更を捨てる」 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2.13 | └ 保存を待つ間に保存を2回押す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[保存の応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 成功 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 409 `ROLE_BUSY` |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 409 `ROLE_NO_CHANGE` |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ 409 `PERMISSION_TARGET_NOT_IN_DSL` |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ 404 `ROLE_NOT_FOUND` |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ 答えを待つ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[木]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ スキーマが1つなら開いて選び、テーブルの段をスキーマの名前で1回だけ読む | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ テーブルを選ぶと選んだ印（aria-current）・テーブルの設定の見出し・業務のメニューの状態、カラムの段を読む |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ カラムの表は主権限だけ（補助権限の Select なし）で、列は 対象・主権限・実効の値 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ DSL の管理の画面への案内とリンク |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[実効の値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ スキーマ・テーブル・カラムの実効の値を継承の元つきで書き、補助権限の不可には明示の印を付けない |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[保存の前]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 変更が無ければ保存を押せず、理由（変更はありません）を説明に持つ |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 変えると保存を押せ、未保存の件数と印を出し、実効の値の表示は保存まで変えない |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ 元の値へ戻すと写しから消え、保存を押せない |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4 | **[保存]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 選んだ範囲の変えた対象だけを鍵の順で送る |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.2 | └ 保存した旨、木とカラムを読み直し、未保存 0 件、保存にフォーカス、同じテーブルの一覧を二重に読まない |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.3 | └ 重なりの旨を出し、写し（値と件数）を残し、サーバーの文言を出さない |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.4 | └ 変わる点が無い旨を出し、写しを捨てて読み直す |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.5 | └ 対象が今の DSL に無い旨を出し、今の DSL にある対象の写しだけを残し、無い対象に印 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.6 | └ ロールが無いことを親に1回知らせる |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-4.7 | └ 保存は1回だけ送り、送る間は入力を押せない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-5 | **[今の DSL に無い対象]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 使われていない旨を出し、Select を出さず、設定を消すだけを出す |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-5.2 | └ テーブルと、設定のあるカラムだけを消す対象として送り、消した旨 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-6 | **[保存していない変更の守り]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ 確かめの Modal を出し、留まると選んだ節と写しを残す |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-6.2 | └ 移ると別の節へ移り、写しを捨てる |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-6.3 | └ ブラウザの戻りを止め、確かめの Modal を出し、道は変えない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-7 | **[カラムの読み込みと捨てる]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-7.1 | └ 失敗を出し、もう一度でカラムの表を出す |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-7.2 | └ 捨てると Select の値が元に戻る |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-8 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-8.1 | └ 名前を文字のまま出し、テーブル・カラム・印のある状態で axe の違反が無い |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `PermissionPanel#opens and selects the only schema, and loads its tables with the schema as a query value` [UI]
- C02: `PermissionPanel#shows the table settings with the menu state, and columns with the main permission only` [UI]
- C03: `PermissionPanel#describes the effective values with their sources in text` [UI] — スキーマを見てからテーブルを選ぶ一連を1列にした
- C04: `PermissionPanel#enables saving only with changes, explains why it is disabled, and forgets a value set back` [UI] — 変えて戻す一連を1列にした
- C05: `PermissionPanel#saves only the changed targets in the selected scope, then reloads and keeps focus on save` [UI]
- C06: `PermissionPanel#keeps the draft on ROLE_BUSY and shows the busy message without the detail` [UI]
- C07: `PermissionPanel#drops the draft and reloads on ROLE_NO_CHANGE` [UI]
- C08: `PermissionPanel#keeps only the draft of targets still in the DSL on PERMISSION_TARGET_NOT_IN_DSL` [UI]
- C09: `PermissionPanel#shows the guide to the DSL screen when no DSL is applied` [UI]
- C10: `PermissionPanel#reports a missing role when saving answers ROLE_NOT_FOUND` [UI]
- C11: `PermissionPanel#offers only "clear" for an orphan table and clears it with its set columns` [UI]
- C12・C13: `PermissionPanel#asks before selecting another tree node with unsaved changes; stay keeps, leave discards` [UI] — 留まる・移るに列を分けた
- C14: `PermissionPanel#blocks browser back navigation with unsaved changes` [UI]
- C15・C16: `PermissionPanel#shows the column load failure with retry, and discards changes with the discard button` [UI] — 独立した2つの振る舞いに列を分けた
- C17: `PermissionPanel#ignores the save button while saving and shows the inputs as busy` [UI]
- C18: `PermissionPanel#has no accessibility violations with a table, its columns and an orphan mark` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C06 と C07 と C10 は、IN（スキーマの主権限を変えて保存）が同じで、応答だけが違う。`it.each` で応答と OU の組を表にまとめる候補（同じ層）。→ 残した（まとめない）: 応答ごとに確かめる OU が別（知らせと下書きを残す・読み直して下書きを捨てる・`onMissing` を呼ぶ）で、表にすると行ごとに確かめの関数を持つことになり、読みにくくなるため。
- 重複候補: C03 の文字は `permissionLabels` の C01・C02・C05・C08 を画面の層で確かめる。画面の側は表示名を木から集めて渡す配線を確かめる価値がある。
- 重複候補: C15 と `PermissionTable` の C07、C04 と `PermissionTable` の C03（前の表を参照）。
- 重複候補: C12〜C14 の保存していない変更の守りは、`RoleDetailPage` のタブの切り替えと戻るリンクの守り（その表の C11・C12）と同じ仕組み（`useUnsavedGuard`）を使う。

## ロールの詳細と割り当て（ロールに固有の部品）

### ロールの詳細の枠（`RoleDetailPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ `/admin/roles/7` | ◯ |   |   |   |   |   | ◯ | ◯ |   |   | ◯ | ◯ | ◯ |
| IN | IN-1.2 | **[ロールの ID が正の整数でない]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.1 | └ 数でない |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.2 | └ 0 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.3 | └ 負 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.4 | └ 小数 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2.5 | └ 整数の上限を超える桁 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ `/admin/roles/7/assignments` |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ App（本物の登録・管理者）を通して `/admin/roles/7` |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2 | **[ロールの読み込み]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 成功 | ◯ |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2.2 | └ 404 `ROLE_NOT_FOUND` |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.3 | └ 1回目が 500 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.4 | └ 64 文字の名前 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 描いただけ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |   |   |   | ◯ |
| IN | IN-3.2 | └ もう一度を押す |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3.3 | └ 割り当てのタブ、権限の設定のタブの順に押す |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.4 | └ 権限を変えて割り当てのタブを押し、留まる |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.5 | └ 権限を変えて一覧へ戻るリンクを押し、移る |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[枠]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 「ロール: 〈名前〉」の見出し・一覧へ戻るリンク・権限の設定のタブが選ばれた状態、ロールを読む | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 割り当てのタブが選ばれ、割り当てを出し、権限の木は読まない |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2 | **[ロールが無い]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 無い旨と一覧へのリンク |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ ロールも権限の木も読まない |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 権限の木も割り当ても読まない |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3 | **[失敗]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 読み込めない旨を出し、もう一度で見出しを出す |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-4 | **[タブの切り替え]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 道が変わり、選んだタブにフォーカスが残り、ロールの読み込みは1回のまま |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4.2 | └ 確かめの Modal（はじめのフォーカスは留まる）、留まると道は変わらず、選んでいるタブにフォーカスが戻り、写しが残る |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-4.3 | └ 確かめの Modal で移ると一覧へ移り、保存を送らない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-5 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 64 文字の名前で axe の違反が無い |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `RoleDetailPage#shows the role heading, the back link and the permissions tab on /admin/roles/:roleId` [UI]
- C02〜C06: `RoleDetailPage#shows the missing message and reads nothing for the path id %s`（`abc`・`0`・`-1`・`1.5`・20 桁）[UI] — `it.each` の引数ごとに列を分けた
- C07: `RoleDetailPage#shows the missing message on ROLE_NOT_FOUND and does not read the permissions` [UI]
- C08: `RoleDetailPage#shows the load failure with retry` [UI]
- C09: `RoleDetailPage#selects the assignments tab from the path` [UI]
- C10: `RoleDetailPage#keeps the page (one role read, focus on the tab) when switching S4 to S5 through App` [UI] — 往復の一連を1列にした
- C11: `RoleDetailPage#asks before switching tabs with unsaved changes; staying keeps the path and focus on the selected tab` [UI]
- C12: `RoleDetailPage#leaves and discards the changes when the user chooses to leave` [UI]
- C13: `RoleDetailPage#has no accessibility violations with a 64 character role name` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02〜C06 は同じ OU を道の値だけを変えて確かめる。`it.each` で既にまとまっている。groupadmin の詳細の C02〜C04（数でない・0・負）と同じ判定の形で、ロールは小数と桁あふれを足している。
- 重複候補: C11・C12 は `PermissionPanel` の C12〜C14（保存していない変更の守り）と同じ仕組み（`useUnsavedGuard`）を、タブと戻るリンクという別の入口から確かめる。入口が違うため消す要は低い。
- 重複候補: C07 と `PermissionPanel` の C10（保存で `ROLE_NOT_FOUND`）は、ロールが無い場合の扱いを読み込みと保存で分けて確かめる。重複ではない。

### 候補の Modal（`NamedAdminCandidateDialog`、接頭辞 `roleadmin`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[種類]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 利用者（検索。2人のうち1人は割り当て済み、1人は利用停止） | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ |
| IN | IN-1.2 | └ グループ（ページ送り、全 25 件） |   |   |   |   |   | ◯ |   |   |
| IN | IN-2 | **[検索の文字]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 前後に空白のある文字を打ち、Enter | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 255 コードポイントを貼って検索 |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ 1文字で Enter |   |   | ◯ | ◯ | ◯ |   |   | ◯ |
| IN | IN-3 | **[足すの結果]** |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 相手がいない（unavailable） |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.2 | └ 失敗（重なり）の後に成功 |   |   |   |   | ◯ |   |   |   |
| IN | IN-4 | **[操作]** |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 「次へ」を押す |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.2 | └ 閉じるを押す |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[検索]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ はじめのフォーカスは入力の欄、打つだけでは読まず、Enter で前後の空白を除いて読み、件数を status で伝える | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 送らず、上限を超えた旨を出す |   | ◯ |   |   |   |   |   |   |
| OU | OU-2 | **[候補の行]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 済みの候補は押せず、理由を説明に持つ。利用停止を文字で示す |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.2 | └ 相手がいない旨を出し、その候補を押せなくし、Modal は開いたまま |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.3 | └ 失敗の旨を出し、もう一度足せて、足した旨を出す |   |   |   |   | ◯ |   |   |   |
| OU | OU-3 | **[ページ送り]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ ページ 1・2 を読み、最後で「次へ」を押せず、ページの状態の文 |   |   |   |   |   | ◯ |   |   |
| OU | OU-4 | **[閉じる]** |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 閉じるの知らせを1回 |   |   |   |   |   |   | ◯ |   |
| OU | OU-5 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 結果を出した状態で axe の違反が無い |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `CandidateDialog#searches only on Enter, trimmed, and announces the result count` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`
- C02: `CandidateDialog#does not send search text longer than 254 code points` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`。段3で 254 で送る確かめ（元の C03）を消した
- C04: `CandidateDialog#marks taken and suspended candidates in text and disables adding a taken one with a reason` [UI]
- C05: `CandidateDialog#keeps the dialog open after adding, and makes an unavailable candidate unpressable` [UI]
- C06: `CandidateDialog#shows the failure and lets the candidate be added again after a failed add` [UI] — 失敗と再度の追加の一連を1列にした
- C07: `CandidateDialog#pages through groups` [UI]
- C08: `CandidateDialog#closes from the close button` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`
- C09: `CandidateDialog#has no accessibility violations with results` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`（元の名前の「and an error」は中身に誤りの表示が無いため、名前を中身に合わせた）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した: C03（254 コードポイントで送る。残す側は `shared/validation/searchText.test.ts` の境界と、この表の C01）。Modal は `checkSearchInput` の答えで送るかを決めるだけで、上限の内側で送る分岐は C01 が通る。groupadmin の候補の Modal も送らない側の1件だけを持つ。
- 重複候補: C04 は `AssignmentPanel` の C11（済みの印・利用停止・押せない）と同じ OU を部品の層と画面の層で確かめる。画面の側は済みの判定を割り当てから作る配線が主の価値。
- groupadmin にも同じ名前のテストのファイル `CandidateDialog.test.tsx`（7 列）がある。部品は2巡目 段2 で共通の部品 `NamedAdminCandidateDialog` にまとめた（下の「まとめた（2巡目 段2）」）。
- まとめた: 利用者の検索の形（C01 の Enter でだけ検索し件数を伝える・C02 の上限・C08 の閉じる・C09 の axe）は groupadmin の候補の Modal と同じ形だったため、共通のテスト `itBehavesAsUserCandidateDialog`（`src/shared/named-admin/testing/candidateDialogTests.tsx`）にし、`describe` の中から呼ぶ形にした（部品は機能ごとに別のまま。描き方は機能の側から渡す。2巡目 段2 で部品もまとめた）。
- 残した（まとめない）: C04〜C07（済みの印・足した結果ごとの扱い・グループのページ送り）は、groupadmin の候補の Modal と作りと確かめる組が違うため、機能の側に残した。
- まとめた（2巡目 段2）: 部品をまとめた。roleadmin の `CandidateDialog` を接頭辞を受ける形にして `src/shared/named-admin/NamedAdminCandidateDialog.tsx` へ移し、groupadmin の候補の Modal もこれを使う。割り当て（`AssignmentPanel`）は接頭辞 `roleadmin`・題の文言の鍵（`roleadmin.candidate.userTitle`・`groupTitle`）・外枠の `data-testid`（`roleadmin-candidate-user`・`-group`）・補足の文字の class（`roleadmin-physical`）を渡して描く。済みの印の文字は呼ぶ側から受けず、部品が `roleadmin.candidate.taken` を引く（呼ぶ側が渡していた値と同じ鍵）。テストのファイル（`CandidateDialog.test.tsx`）とテストの名前・表明は変えず、描く部品と渡す値だけを替えた（題と済みの印は、テストが書いていた文字の代わりに機能の文言の鍵から引く。出る文字は同じ）。C01〜C09 の IN・OU は変わらない。

### 割り当て（`AssignmentPanel`・`useRoleAssignments`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[割り当ての応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 利用者2人（直接とグループの両方・グループだけで利用停止）とグループ1つ | ◯ |   | ◯ |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-1.2 | └ 1回目が 500、2回目は空 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ 直接だけの利用者1人 |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-1.4 | └ 長いメールアドレスの利用者と、グループだけの利用者 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[外す]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ グループでも持つ利用者を外す |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 直接だけの利用者を外し、確かめでやめる（次の作業ロールあり） |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 同じ利用者を外し、確かめて外す |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 直接だけで、ほかのロールなし |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 直接だけで、利用者のロールを読めない（500） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.6 | └ グループを外して 409 `ROLE_NO_CHANGE` |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.7 | └ グループを外して 409 `GROUP_BUSY` |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.8 | └ 続けて外して 404 `ROLE_NOT_FOUND` |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3 | **[足す]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 利用者を探して、済みでない利用停止の利用者を足し、閉じる |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.2 | └ グループの一覧から済みでないグループを足す |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4 | **[操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 描いただけ | ◯ |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4.2 | └ もう一度を押す |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1 | **[表示]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 利用者の出どころを文字で示し、外すボタンは直接の割り当てにだけ、利用停止の印、グループの行 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 読み込めない旨、もう一度で割り当てが無い旨 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[外す確かめ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 確かめずに外し（利用者とロールの ID）、外した旨、読み直す |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 確かめの Modal に次の作業ロールの名前（残る中で ID が最小のロール）、やめると送らない |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 確かめると外す |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 作業ロールが無くなる旨 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ 「別のロールに変わるか、無くなる」の条件つきの文 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3 | **[外すの失敗]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 既に外れている旨、読み直す、サーバーの文言を出さない |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ 重なりの旨、読み直さない（表を残す） |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.3 | └ ロールが無いことを親に1回知らせる |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-4 | **[足す]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 検索の文字で探し、済みの候補は印と押せないボタン、利用停止の印 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-4.2 | └ 利用者を足し、足した旨、その候補は押せず、閉じると読み直し、足すボタンにフォーカス |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-4.3 | └ グループの済みの印、グループを足し、足した旨 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-5 | **[アクセシビリティ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 利用者・グループ・長いメールアドレスで axe の違反が無い |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `AssignmentPanel#lists users with their sources in text and offers removal only for direct assignments` [UI]
- C02: `AssignmentPanel#shows the empty message when nothing is assigned, and the load failure with retry` [UI] — 失敗から読み直して空になる一連を1列にした
- C03: `AssignmentPanel#removes a direct assignment kept through a group without asking, and reloads` [UI]
- C04・C05: `AssignmentPanel#asks with the next working role when only a direct assignment gives the role` [UI] — やめる・外すの独立した2つの操作に列を分けた
- C06・C07: `AssignmentPanel#asks without a next role when none remains, and with the conditional text when roles cannot be read` [UI] — 利用者のロールの答えごとに列を分けた
- C08: `AssignmentPanel#treats ROLE_NO_CHANGE on removal (including a user who no longer exists) as already removed` [UI]
- C09・C10: `AssignmentPanel#keeps the table on BUSY and reports a missing role on ROLE_NOT_FOUND` [UI] — 答えごとに列を分けた
- C11: `AssignmentPanel#adds a user from the picker, marks taken candidates, keeps it open and reloads after closing` [UI] — 探して足して閉じる一連を1列にした
- C12: `AssignmentPanel#adds a group from the paged picker` [UI]
- C13: `AssignmentPanel#has no accessibility violations with users, groups and a long email address` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03〜C07 の外したときの影響（失うか・次の作業ロール）は、`removalImpact` の C01〜C04 と同じ入力の組を画面を通して確かめる（C04 は `removalImpact` の C01、C03 は C02、C06 は C03）。画面の側は確かめの文の組み立てと、ロールを読めないときの縮退（C07）を確かめる価値があり「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と画面）、画面の側は確かめの文の組み立てを確かめるため。
- 重複候補: C11 の OU-4.1 は `CandidateDialog` の C04 と同じ OU（部品の層）。C12 の済みの印も同じ。
- 重複候補: C08 と C09 は場面（外す）が同じで答えだけが違う。groupadmin の詳細の C04・C05（`GROUP_NO_CHANGE`・`GROUP_BUSY`）と同じ形の確かめ。

## 横断の確かめ

### 一覧・詳細・割り当ての 403 の表（`RoleListPage`・`RoleDetailPage`・`AssignmentPanel` と `useAdminForbidden`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面と操作]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | **[一覧（S3）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1.1 | └ 一覧を読む | ◯ |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-1.1.2 | └ 作る |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1.3 | └ 名前を変える |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1.4 | └ 削除する |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | **[詳細・権限の設定（S4）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2.1 | └ ロールを読む |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.2.2 | └ スキーマの段を読む |   |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |
| IN | IN-1.2.3 | └ テーブルの段を読む |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.2.4 | └ 権限を保存する |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.3 | **[割り当て（S5）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3.1 | └ 利用者を足す |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.3.2 | └ 割り当てを読む |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.3.3 | └ グループを外す |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 403 `ACCESS_DENIED` | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2.2 | └ 403（code なし） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-3 | **[骨組み]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 画面だけ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ |
| IN | IN-3.2 | └ 骨組み（シェル）の中 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[403 の渡し方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 要求の道を添えて1回だけ渡す | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.2 | └ 画面の知らせは空で、汎用の失敗の文言・サーバーの文言を出さない | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 汎用の失敗の文言を出さない |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.4 | └ 読み込めない旨を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-2 | **[骨組みの中]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 権限なしの表示に置き換わり、見出しは画面の名前、一覧を出さない |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3 | **[ACCESS_DENIED でない 403]** |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 権限の設定の一般の失敗として扱う |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01〜C04: `roleadmin 403 table#$name passes the 403 with $path once`（S3 list・S3 create・S3 rename・S3 delete）[UI] — 共通のテスト `itPassesNamedAdminListForbidden`（`src/shared/named-admin/testing/namedAdminListTests.tsx`）の `it.each` の行ごとに列を分けた
- C05〜C08: `roleadmin 403 table#$name passes the 403 with $path once`（S4 role・S4 schemas・S4 tables・S4 save）[UI] — 詳細の側の `it.each` の行ごとに列を分けた
- C09〜C11: `roleadmin 403 table#$name passes the 403 with $path once`（S5 add user・S5 assignments・S5 remove group）[UI] — 割り当ての側の `it.each` の行ごとに列を分けた
- C12: `roleadmin 403 table#replaces the list screen with the forbidden view inside the shell` [UI] — 共通のテスト `itReplacesNamedAdminListWithForbiddenView`
- C13: `roleadmin 403 table#treats a 403 without ACCESS_DENIED as a general failure of the panel` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。決まりで必要な権限ごとの 403 の表のため、消す候補にしない。
- まとめた: C01〜C04（一覧の側）は `useNamedAdminList` の 403 の扱いで、groupadmin の 403 の表の一覧の側と同じ形だったため、共通のテスト `itPassesNamedAdminListForbidden` にし、C12 は共通のテスト `itReplacesNamedAdminListWithForbiddenView` にした（groupadmin にも名前の変更の行を足し、両機能で4行にそろえた）。共通の確かめは両機能の確かめを合わせたもので、C01〜C04 は読み込めない旨を出さないこと（OU-1.4）も確かめるようになった。useAdminForbidden の記録は、`vi.mock` がファイルごとのため、テストのファイルの側に置いて共通のテストへ渡す。
- 詳細（S4）・割り当て（S5）の側と C13 はロールに固有のため、機能の側に残した。
- C07（テーブルの段）は、共有の木が自分の「読み込めませんでした」を出すため OU-1.4 を確かめない（テストのコメントのとおり、骨組みの中では画面全体が置き換わる）。
- 抜け漏れ: 権限の設定の「設定を消す」（clear）、カラムの段、グループを足す、利用者を外すの 403 は、この表に無い。[要確認: 道ごとに要るか]

### 英語の表示と漏えいの横断（`RoleListPage`・`PermissionPanel`・`AssignmentPanel`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[画面]** |   |   |   |   |
| IN | IN-1.1 | └ 一覧（英語、全 25 件、削除が 409 `ROLE_IN_USE`） | ◯ |   |   |   |
| IN | IN-1.2 | └ 権限の設定（英語、カラムが今の DSL に無い） |   | ◯ |   |   |
| IN | IN-1.3 | └ 割り当て（英語、検索で0人） |   |   | ◯ |   |
| IN | IN-1.4 | └ 割り当て（日本語、足すが 409 `ROLE_BUSY`） |   |   |   | ◯ |
| IN | IN-2 | **[操作]** |   |   |   |   |
| IN | IN-2.1 | └ 行の操作のメニュー・削除の確かめ・削除・作成の Modal で空のまま送る | ◯ |   |   |   |
| IN | IN-2.2 | └ テーブルを選び、主権限を変える |   | ◯ |   |   |
| IN | IN-2.3 | └ 足すの Modal で探す |   |   | ◯ |   |
| IN | IN-2.4 | └ 足すの Modal で探して足す |   |   |   | ◯ |
| OU | OU-1 | **[英語]** |   |   |   |   |
| OU | OU-1.1 | └ 見出し・ページ送り・メニュー・確かめ・閉じる・使用中の件数の文が英語で、部品の日本語の既定が出ない（名前を除く） | ◯ |   |   |   |
| OU | OU-1.2 | └ スキーマの設定の見出しと Select の名前が英語で、対象の名前は訳さない |   | ◯ |   |   |
| OU | OU-1.3 | └ 割り当てと候補の Modal の文が英語（見つからない旨を含む） |   |   | ◯ |   |
| OU | OU-1.4 | └ 作成の Modal の名前の誤りの文言が英語（`role="alert"`） | ◯ |   |   |   |
| OU | OU-2 | **[漏えい]** |   |   |   |   |
| OU | OU-2.1 | └ console に何も出さず、ブラウザの保存に書かず、URL に検索の文字が入らない |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `roleadmin in English and without leaks#shows the list, its pager, menu and dialogs in English` [UI] — 一連の操作を1列にした。共通のテスト `itShowsNamedAdminListInEnglish`（`src/shared/named-admin/testing/namedAdminListTests.tsx`）
- C02: `roleadmin in English and without leaks#shows the permission settings in English, keeping the target names` [UI]
- C03: `roleadmin in English and without leaks#shows the assignments and the candidate dialog in English` [UI]
- C04: `roleadmin in English and without leaks#writes nothing to the console or browser storage and keeps search text out of the URL` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01 の一覧の側の英語は `NamedAdminListPage` などの共通の部品の文言で、groupadmin の英語の表の C01 と同じ形だったため、共通のテスト `itShowsNamedAdminListInEnglish` にし、ロールの違い（見出し・使用中の知らせの数の文）を渡して流す形にした。共通の確かめは両機能の確かめを合わせたもの（OU-1.4 の名前の誤りの文言を足した）。行の操作の英語の名前は行の操作の表の C05 とも重なる（部品だけと一覧の中で描く場所が違うため残した）。
- 名前だけを除いて日本語が無いことを確かめる補助（`expectEnglishOnly`）は、groupadmin と同じ写しを持っていたため、共通の補助（`src/shared/named-admin/testing/namedAdminTestProfile.ts`）にまとめた。
- C04 の漏えいの確かめは割り当ての画面にだけあり、一覧・権限の設定の操作の後の console・保存は確かめていない（groupadmin も詳細の画面だけ）。[要確認: 一覧の側にも要るか]

## groupadmin との対応

roleadmin の表のうち、IN・OU の組が groupadmin（`docs/pcl/frontend/groupadmin.md`）の表と同じ形のものを並べます。左の列の表は、共通の部品（`src/shared/named-admin/`）か同じ作りの部品を確かめています。段4で、共通の部品の表と、一覧の側の 403・英語・候補の Modal の検索の形を、共通のテスト（`src/shared/named-admin/testing/`）にまとめました（「段4の結果」の列）。共通のテストは、各機能のテストのファイルが機能の違い（`testing/roleAdminProfile.tsx`・`testing/groupAdminProfile.tsx`）を渡して呼び、両機能に同じテストが流れます。アクセシビリティの確かめと 403 の表は、まとめた後も機能ごとに流れます。

| roleadmin の表（列） | groupadmin の表（列） | 同じ形の列 | 違い | まとめ方の案と段4の結果 |
|---|---|---|---|---|
| ロールの作成・名前の変更の Modal（10 列） | グループの作成・名前の変更の Modal（10 列） | C01〜C11（C04 は両方とも段3で消した）がそれぞれ同じ順で対応 | 文言（「同じ名前のロール」など）と接頭辞だけ | まとめた: `describeNamedAdminNameDialog`。境界（C01〜C07）を Modal で代表に絞る案は、Modal で確かめる IN が減るため残した |
| ロールの削除の確かめ（6 列） | グループの削除の確かめ（6 列） | C01〜C06 が同じ順で対応 | 文言と接頭辞だけ | まとめた: `describeNamedAdminDeleteDialog` |
| ロールの一覧の行の操作（9 列） | グループの一覧の行の操作（9 列） | C01〜C09 が同じ順で対応 | 詳細の道（`/admin/roles/<id>`・`/admin/groups/<id>`）と接頭辞 | まとめた: `describeNamedAdminRowActions`（C05・C06 は `it.each` の2行）。名前の組み立てを関数に任せる案は、部品で確かめる IN が減るため残した |
| ロールの一覧（読み込みと表示）（12 列） | グループの一覧（読み込みと表示）（12 列） | C01〜C12 が同じ順で対応 | 数の列（利用者・グループ／メンバー・ロール）と文言 | まとめた: `describeNamedAdminListPage` |
| ロールの一覧（作成・名前の変更・削除）（11 列） | グループの一覧（作成・名前の変更・削除）（11 列） | C01〜C11 が同じ順で対応 | code の名前（`ROLE_*`・`GROUP_*`）、使用中の旨に割り当てへのリンクを添えるのはロールだけ（C09・C10 の OU-3.5・OU-3.6） | まとめた: `describeNamedAdminListPage`。リンクの有無は機能の違い（`inUse.linkHref`）として渡す |
| 一覧・詳細・割り当ての 403 の表の C01〜C04（一覧の側）と C12 | 一覧と詳細の 403 の表の C01〜C03 と C08 | 一覧を読む・作る・削除する・骨組みの中の置き換え | ロールは一覧からの名前の変更（C03）も持つ。グループは詳細からの名前の変更（C05）を持つ | まとめた: `itPassesNamedAdminListForbidden`・`itReplacesNamedAdminListWithForbiddenView`。名前の変更の行を両方にそろえた（groupadmin に1行足した） |
| 英語の表示と漏えいの横断の C01（一覧の側） | 英語の表示と漏えいの横断の C01 | 一覧・ページ送り・メニュー・削除の確かめ・名前の Modal の英語 | 期待の文言 | まとめた: `itShowsNamedAdminListInEnglish`（両機能の確かめを合わせた） |
| 失敗の文言の鍵（21 列）と使用中の件数（5 列） | 失敗の文言の鍵と使用中の数（17 列） | code × 場面から鍵への写し、detail・title で変わらない、知らない code・通信の誤りは汎用、使用中の件数は整数のときだけ読む | code と場面の組（ロールは保存・戻す・割り当ての場面を持つ）。機能ごとの関数 | 残した: 関数が機能ごとに別で、code と場面の組も違うため（共通のテストにする利点は小さい） |
| 登録（13 列） | 登録（12 列） | 道 × ログインの状態の判定、サイドバー（管理者だけ）、文言の ja・en の一致と差し込みの名前・タグなし | 道の数（ロール 3・グループ 2）、サイドバーの順の値（240・250）。groupadmin は検査の確かめを別の列に分けている | 残した: 道・サイドバーの順・並べる相手が違い、roletransfer など段4のほかの担当の機能と合わせて決めるため |
| 候補の Modal（8 列） | メンバーの候補の Modal（7 列） | Enter で前後の空白を除いて探し件数を伝える（C01）、254 コードポイントの上限（C02）、済みの印（C04）、閉じる（C08）、axe（C09） | 部品は2巡目 段2 で共通の部品 `NamedAdminCandidateDialog` にまとめた。ロールの側のテストはグループのページ送り・相手がいない・失敗からの再試行を持つ | まとめた（一部）: 検索・上限・閉じる・axe を `itBehavesAsUserCandidateDialog` にした。済みの印・足した後・ページ送りは確かめる組が違うため、テストは残した |
| 割り当ての C08・C09（外して `ROLE_NO_CHANGE`・`GROUP_BUSY`） | グループの詳細（メンバーと名前の操作）の C04・C05 | 既に外れている旨・重なりで読み直さない | 部品は別 | 残した: 部品が別で、共通の部品にまとまっていないため |
| ロールの詳細の枠の C02〜C06（道の ID が正の整数でない） | グループの詳細（表示と読み込み）の C02〜C04 | 無い旨を出し、何も読まない | ロールは小数・桁あふれを足している | 残した: 画面ごとに `it.each` で既にまとまっており、境界を関数に任せる案は画面で確かめる IN が減るため [要確認: 判定の関数が共通か] |

- groupadmin の側の対応する列の番号は `docs/pcl/frontend/groupadmin.md` の各表に従います（どちらも同じテストの順に列を振っているため、共通の部品の5つの表は列の番号がそのまま対応します）。
- 共通の部品（`src/shared/named-admin/`）の振る舞いは、段4から共通のテスト（`src/shared/named-admin/testing/`）が確かめます。共通のテストは `src/shared/` の決まり（`src/app/` と機能を読まない）に従い、機能の側（各機能の `testing/` の違いの定義）から描き方・部品の包み・見本・差し替えた API・期待の文言を受け取ります。どちらか一方だけの振る舞い（ロールの使用中のリンクなど）は、違いの値（`inUse.linkHref`）で切り替えます。
