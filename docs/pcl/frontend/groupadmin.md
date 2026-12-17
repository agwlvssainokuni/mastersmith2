# グループの管理の画面（groupadmin）のテストの PCL

`frontend/src/features/groupadmin/` の下の画面のテスト（Vitest）を、マトリクス型の PCL に書き起こしたものです（`testing/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。Vitest の `describe`・`it` は JUnit の `@Test`、`it.each` は `@ParameterizedTest` として読みます。層の印は、画面のテストを `[UI]`、fast-check の性質ベースのテストを `[Prop]` とします（描画しない純粋な関数・API の包みのテストも、画面の側のテストとして `[UI]` にします）。

一覧の画面・名前の Modal・一覧の状態（`GroupListPage`・`GroupNameDialog`・`useGroupList`）は、roleadmin と共通の `src/shared/named-admin/` の部品に接頭辞 `groupadmin` などを渡すだけの薄い包みです。削除の確かめと行の操作は、一覧の画面の本体（`NamedAdminListPage`）が共通の部品（`NamedAdminDeleteDialog`・`NamedAdminRowActions`）を直接描きます（2巡目 段2 で、本番のコードから使われていなかった包み `DeleteConfirmDialog`・`GroupRowActions` を消しました）。段4で、その振る舞いのテストを共通のテスト（`src/shared/named-admin/testing/` の `namedAdminListTests.tsx`・`namedAdminDialogTests.tsx`）にまとめました。グループの違い（接頭辞・期待の文言・見本・差し替えた API・部品の包み）は `testing/groupAdminProfile.tsx` が渡し、下の表のテストのファイルが共通のテストの関数を呼びます（roleadmin も同じ関数をロールの違いで呼ぶため、2つの機能に同じテストが流れます）。利用者の候補の Modal の検索の形（`candidateDialogTests.tsx`）、一覧の側の 403 の表と英語の表示（`namedAdminListTests.tsx`）も同じです。表の列は機能ごとのまま残し、対応表には共通のテストが作る `describe`・`it` の名前と、それを作る関数の名前を書きます。

## 対象のテストのファイル

| パス | 層 |
|---|---|
| `registration.test.tsx` | [UI] |
| `failureMessage.test.ts` | [UI] |
| `removedRoles.test.ts` | [UI]・[Prop] |
| `api/groupAdminApi.test.ts` | [UI] |
| `GroupNameDialog.test.tsx` | [UI] |
| `GroupListPage.test.tsx` | [UI] |
| `MemberTable.test.tsx` | [UI] |
| `CandidateDialog.test.tsx` | [UI] |
| `GroupDetailPage.test.tsx` | [UI] |
| `GroupAdminForbidden.test.tsx` | [UI] |
| `GroupAdminEnglish.test.tsx` | [UI] |

パスは `frontend/src/features/groupadmin/` からの相対です。`GroupNameDialog.test.tsx` は共通のテストの関数 `describeNamedAdminNameDialog` を、`GroupListPage.test.tsx` は `describeNamedAdminListPage`・`describeNamedAdminDeleteDialog`・`describeNamedAdminRowActions` を呼ぶだけで、`CandidateDialog.test.tsx`・`GroupAdminForbidden.test.tsx`・`GroupAdminEnglish.test.tsx` は一部を共通のテストの関数（`itBehavesAsUserCandidateDialog`・`itPassesNamedAdminListForbidden`・`itReplacesNamedAdminListWithForbiddenView`・`itShowsNamedAdminListInEnglish`）で流します。

## 表の目次

1. グループの管理の画面の登録（`registration`）（12 列）
2. 失敗の文言の鍵と使用中の数（`failureMessage`）（17 列）
3. 無くなったロール（`removedRoles`）（4 列）
4. グループの管理の API（`groupAdminApi`）（14 列）
5. グループの作成・名前の変更の Modal（`GroupNameDialog` → `NamedAdminNameDialog`）（10 列）
6. グループの削除の確かめ（`NamedAdminDeleteDialog`、接頭辞 `groupadmin`）（6 列）
7. グループの一覧の行の操作（`NamedAdminRowActions`、接頭辞 `groupadmin`）（9 列）
8. グループの一覧（読み込みと表示）（12 列）
9. グループの一覧（作成・名前の変更・削除）（11 列）
10. メンバーの表（`MemberTable`）（4 列）
11. メンバーの候補の Modal（`NamedAdminCandidateDialog`、接頭辞 `groupadmin`）（7 列）
12. グループの詳細（表示と読み込み）（9 列）
13. グループの詳細（メンバーと名前の操作）（11 列）
14. 一覧と詳細の 403 の表（9 列）
15. 英語の表示と漏えいの横断（3 列）

## 重複候補の要約

- 全体で 15 枚の表・138 列（段3の前は 140 列。段3で2列消し、段4で 403 の表に一覧からの名前の変更の1列を足した）。段3で、同じファイルの中の重複を2列消した（`registration` の C12、`GroupNameDialog` の C04）。重複が疑われる列の組は 15 組（同じファイルの中の組と、`shared` の関数のテストとの組を含む）。
- B3（画面の axe）の結果: 消した 1 列（1 枚の表）。`team.md` の Testing Posture の決まり（アクセシビリティの検査は画面ごとに、その画面が描く状態で行い、部品のテストの axe は同じ状態の axe が画面のテストにあるときだけ消す）に沿って、画面のテストの axe が同じ DOM を見る部品のテストの axe を消した（全体は 139 列から 138 列）。同じ DOM を見る画面のテストは、各表の変換メモの「消した（B3 画面の axe）」に書いた。
- 段4で、roleadmin と同じ形の列を共通のテスト（`src/shared/named-admin/testing/`）にまとめた（列は消していない。両機能に同じテストが流れる）:
  - まとめた: `GroupNameDialog.test.tsx` の全 10 列（`describeNamedAdminNameDialog`）、`DeleteConfirmDialog.test.tsx` の全 6 列（`describeNamedAdminDeleteDialog`）、`GroupRowActions.test.tsx` の全 9 列（`describeNamedAdminRowActions`。英語の名前の2列は `it.each` の2行にした）、`GroupListPage.test.tsx` の全 23 列（`describeNamedAdminListPage`）、`GroupAdminForbidden.test.tsx` の一覧の側の 3 列と骨組みの 1 列（`itPassesNamedAdminListForbidden`・`itReplacesNamedAdminListWithForbiddenView`。roleadmin にそろえて一覧からの名前の変更の1列を足した）、`GroupAdminEnglish.test.tsx` の一覧の側の 1 列（`itShowsNamedAdminListInEnglish`）、`CandidateDialog.test.tsx` の 4 列（検索・上限・閉じる・axe。`itBehavesAsUserCandidateDialog`）。
  - アクセシビリティの検査（部品ごとの axe）と 403 の表は、まとめた後も機能ごとに流れる（共通のテストの1つの `it` が両機能に流れる）。
  - 残した（まとめない）: グループに固有の部品（`MemberTable`・`GroupDetailPage`・`removedRoles`・`failureMessage`・`groupAdminApi`）と、`CandidateDialog` の済みの印・足した後・検索の失敗の列（ロールの候補の Modal と作りと確かめが違う）。`registration` は道の数・サイドバーの順・並べる相手の機能が違い、機能をまたぐ登録の共通のテストは roletransfer などほかの機能と合わせて決めるため残した。
- 2巡目 段2 で、本番のコードから使われていなかった包み `DeleteConfirmDialog`・`GroupRowActions` を消し、そのテストのファイル（`DeleteConfirmDialog.test.tsx`・`GroupRowActions.test.tsx`）が呼んでいた共通のテストの関数を `GroupListPage.test.tsx` へ移した。あわせて、メンバーの候補の Modal（`CandidateDialog`）を roleadmin の候補の Modal と1つの共通の部品 `NamedAdminCandidateDialog` にまとめた（テストのファイル `CandidateDialog.test.tsx` は残し、描く部品だけを替えた）。列・テストの名前・件数は変わらない（139 列のまま）。
- 目立つ重複（同じ IN・OU の組）:
  1. `GroupNameDialog#rejects an empty name, spaces only and full-width spaces only`（段3の時点の名前） の空と空白だけ（同じ OU。→ 空白だけの側を消し、名前を `rejects an empty name` に直した）、および名前の境界の C01〜C07 と `shared/validation/validateAdminName.test.ts` の境界の表 — Modal の側は代表に絞り、境界は関数に任せる候補（段4: 層が違うため残した）。
  2. `groupadmin list page (NamedAdminListPage)#keeps the delete confirmation open with the busy message on GROUP_BUSY` と `groupadmin delete dialog (NamedAdminDeleteDialog)#stays open while submitting, ignores a second press and shows the busy message`（BUSY の文言を Modal の中に出す）。
  3. `groupadmin list page (NamedAdminListPage)#keeps the dialog and the input on a duplicate name or BUSY, and never shows the detail` と `groupadmin name dialog (NamedAdminNameDialog)#shows a server rejection under the field and a busy message inside the dialog, keeping the input`、および `GroupDetailPage#renames the group from the detail and shows a duplicate name under the field`（名前の重なりを入力欄の下に出す）。
  4. `groupadmin row actions (NamedAdminRowActions)#names the English trigger starting with the visible label ($state)`（段4で2つの `it` を `it.each` にまとめた）・`#keeps markup-like characters ...` と `shared/row-actions/rowActionsName.test.ts`（「操作」のボタンの名前の組み立て）。
  5. `removedRoles#gives the group roles that the user no longer has` と同じファイルの性質ベースのテスト、および `GroupDetailPage#shows only the first sentence when no role is lost ...` のロールが残る場合と `removedRoles#gives nothing when all the group roles remain`。
- その他: `registration` の管理者でない・未ログインでサイドバーが空（同じ分岐。→ 未ログインの側を消した）、一覧の逆の順の答え（`describeNamedAdminListPage`）と `shared/latest-load`、`CandidateDialog` の 254 コードポイントと `shared/validation/searchText`、`MemberTable` と `GroupDetailPage` の利用停止の印・候補の Modal の済みの印、一覧の使用中の数と `failureMessage#reads the counts of GROUP_IN_USE ...`、英語の行の操作の名前。

## 表

## 登録・文言・純粋な関数・API

### グループの管理の画面の登録（`registration`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C13 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[対象]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 登録の道の一覧 | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 認証・ロールの管理・グループの管理の登録を合わせた検査 |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 一覧の道（`/admin/groups`）の判定 |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 詳細の道（`/admin/groups/<id>`）の判定 |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-1.5 | └ サイドバーの項目の定義 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.6 | └ ロールの管理と合わせてサイドバーの管理の項目を選ぶ |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-1.7 | └ 登録の文言（ja・en） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[ログインの状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 管理者 |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 管理者でない利用者 |  |  |  | ◯ |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-2.3 | └ 未ログイン |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[道]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 機能の ID と、一覧・詳細の2つの道（この順） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ どの道もシェルの中・管理者向けで、遅延読み込み | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ シェルの登録の検査が例外を出さない |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[道の判定]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 画面を描く（SCREEN） |  |  | ◯ |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ ADMIN_FORBIDDEN |  |  |  | ◯ |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ REDIRECT_TO_LOGIN |  |  |  |  | ◯ |  |  | ◯ |  |  |  |  |
| OU | OU-3 | **[サイドバー]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 項目の id・文言のキー・道・順（250）・管理者にだけ・管理の節 |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ ロールの管理の後に並ぶ |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.3 | └ 項目を出さない（空） |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[文言]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ ja と en のキーの組が一致し、すべて `groupadmin.` で始まり、空でない |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.2 | └ サイドバーの文言（ja・en） |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.3 | └ ja と en の差し込み（`{{name}}` の形）の名前の組が一致 |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-4.4 | └ 文言に HTML の印（`<` で始まるタグの形）を含まない |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `groupadmin registration#registers two lazy ADMIN routes in the shell`（道の一覧・配置・遅延） [UI]
- C02: 同上（登録の検査） [UI] — 同じメソッドの独立した確かめを分けた
- C03〜C05: `groupadmin registration#decides %s by the login state`（`/admin/groups`。管理者・管理者でない・未ログイン） [UI] — `it.each` の引数と、メソッドの中の3つの状態ごとに列を分けた
- C06〜C08: 同上（`/admin/groups/3`。管理者・管理者でない・未ログイン） [UI]
- C09: `groupadmin registration#shows the sidebar item "グループ" (250) only to an administrator, after the roles`（定義） [UI]
- C10・C11: 同上（管理者・管理者でないで選ぶ） [UI] — 未ログインで選ぶ確かめ（元の C12）は消した
- C13: `groupadmin registration#has every message in Japanese and English with the same placeholders and no markup` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03〜C05 と C06〜C08 は道だけが違い、同じ判定の表（`access: 'ADMIN'`）を通る。道の判定そのものは `decideRoute` の側のテストの範囲で、ここでは2つの道が登録されていることの確かめになる。`it.each` で既にまとまっているため、これ以上まとめる要は低い。
- 消した: C12（未ログインで選ぶ。残す側は C11）。`selectAdminSidebarItems` は `!loggedIn || !admin` の1つの分岐で空を返す。
- 同じ形の登録のテスト（文言の一致・差し込み・HTML の印）は roleadmin にもあり、`describe.each` で機能をまたいでまとめる余地がある。

### 失敗の文言の鍵と使用中の数（`failureMessage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[失敗]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 409 `GROUP_NAME_DUPLICATE` | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 400 `VALIDATION_FAILED` |  | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 409 `GROUP_BUSY` |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 404 `GROUP_NOT_FOUND` |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 404 `USER_NOT_FOUND` |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 409 `GROUP_NO_CHANGE` |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 他の機能の code（409 `ROLE_BUSY`） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.8 | └ code の無い 500 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.9 | └ 通信の失敗 |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.10 | └ 409 `GROUP_IN_USE` |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[本文の付け足し]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ サーバーの detail・title が付く |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ メンバーの数・ロールの数がともに 0 以上の整数 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ メンバーの数が負 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.4 | └ 数が無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-3 | **[場面]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 名前（作成・名前の変更） | ◯ | ◯ |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.2 | └ メンバーを足す |  |  | ◯ |  |  | ◯ |  | ◯ |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ メンバーを外す |  |  |  | ◯ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ 削除 |  |  |  |  | ◯ |  |  |  |  |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-3.5 | └ 場面なし（`inUseCounts`） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-1 | **[文言の鍵]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 名前の重なり | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 名前の入力の誤り |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 混み合い（BUSY） |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ グループが無い |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ 利用者が無い |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 名前が同じ（変わらない） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 既にメンバー |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 既に外れている |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.9 | └ 一般の失敗の鍵 |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.10 | └ 使用中（数なし）の鍵 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[使用中の数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ メンバーの数とロールの数を返す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ undefined |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |

#### 2. 列とテストの対応表
- C01〜C06: `groupadmin failureMessage#chooses the message by the code and the scene`（`expect` の1行ごと） [UI] — 独立した入力ごとに列を分けた
- C07〜C09: `groupadmin failureMessage#chooses the no-change message by the scene`（名前・足す・外す） [UI]
- C10: `groupadmin failureMessage#does not change the message by the detail or the title of the server` [UI]
- C11〜C13: `groupadmin failureMessage#uses the general message for unknown codes, responses without a code and network errors`（他の code・code なし・通信の失敗） [UI]
- C14〜C17: `groupadmin failureMessage#reads the counts of GROUP_IN_USE only when both are integers`（整数・負・数なし・数なしの鍵） [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C11・C12・C13 は同じ OU（一般の失敗の鍵）で入力の種類が違う（他の code・code なし・通信の失敗）。分岐が別のため重複ではない。C03（入力の誤りを足す場面）も一般の鍵に落ちるが、場面ごとの写し方の確かめのため別。
- 重複候補: C04（BUSY・外す）と C10（BUSY・名前、detail 付き）は同じ OU-1.3 だが、C10 の目的は「detail・title で変わらない」ことで、入力が違う。消す要は低い。
- roleadmin にも同じ形の `failureMessage` のテストがある（code の接頭辞が ROLE_）。関数の形が同じなら `describe.each` でまとめる余地がある。[要確認: roleadmin の `failureMessage` が共通の部品にまとまっているか。今は機能ごとの別の関数]

### 無くなったロール（`removedRoles`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[グループのロール]** |  |  |  |  |
| IN | IN-1.1 | └ 3つで、利用者に残るのはそのうち1つ（直接の割り当て） | ◯ |  |  |  |
| IN | IN-1.2 | └ 1つで、利用者に残る（別のグループからの割り当て） |  | ◯ |  |  |
| IN | IN-1.3 | └ 空 |  |  | ◯ |  |
| IN | IN-1.4 | └ ランダムな id の組（グループのロールと残るロール） |  |  |  | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |
| OU | OU-1.1 | └ 残らないロールだけを、グループのロールの順で返す | ◯ |  |  | ◯ |
| OU | OU-1.2 | └ 空 |  | ◯ | ◯ |  |
| OU | OU-1.3 | └ 返すロールは残るロールに含まれず、グループのロールに含まれる |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `removedRoles#gives the group roles that the user no longer has` [UI]
- C02: `removedRoles#gives nothing when all the group roles remain`（1つが残る） [UI]
- C03: 同上（グループのロールが空） [UI] — 独立した入力ごとに列を分けた
- C04: `removedRoles#never includes a role that remains and covers every group role that is gone (property)` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 は C04（性質ベース）の特定の例で、同じ OU-1.1 を持つ。性質ベースのテストは決まりで必要なため消さない。C01 は読む人への例として残す価値があるが、同じ層で C04 に包まれるため「まとめる候補」。→ 残した（まとめない）: 例のテストと性質ベースのテストは形が違い、`it.each` にまとめられない。例は短く、残しても写しにならない。

### グループの管理の API（`groupAdminApi`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[呼ぶ関数]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧のページ（`listGroups`） | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 作成（`createGroup`） |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 詳細（`getGroup`） |  |  | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ 名前の変更（`renameGroup`） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 削除（`deleteGroup`） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.6 | └ メンバーを足す（`addMember`） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ メンバーを外す（`removeMember`） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ グループのロール（`getGroupRoles`） |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-1.9 | └ 利用者のロール（`getUserRoles`） |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |
| IN | IN-1.10 | └ 候補の検索（`searchUsers`、文字に `/`・`#` を含む） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2 | **[応答]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 知らない項目を含む正しい本文（200・201） | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| IN | IN-2.2 | └ 204 |  |  |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 形の違う本文（停止の印が文字・一覧が配列でない・出どころの種類が知らない値） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| IN | IN-2.4 | └ 409 `GROUP_IN_USE`（数つき） |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 道（ページ・id・問い合わせの符号を含む） | ◯ | ◯ | ◯ | ◯ |  | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.2 | └ 本文は名前だけ |  | ◯ |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 本文は利用者の id だけ |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ メソッド（PUT・DELETE） |  |  |  | ◯ | ◯ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 知っている項目だけを写す | ◯ | ◯ | ◯ |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-2.2 | └ 出どころの種類を `kind` に写す |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.3 | └ 通信の失敗（`kind: 'network'`）で失敗 |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-2.4 | └ サーバーの失敗を状態と code のまま渡す |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `groupAdminApi requests#reads a group page and maps only the known fields` [UI]
- C02〜C05: `groupAdminApi requests#creates, reads, renames and deletes a group with only the name in the body`（作成・詳細・名前の変更・削除） [UI] — 独立した4つの呼び出しを分けた
- C06・C07: `groupAdminApi requests#adds and removes a member with only the userId`（足す・外す） [UI]
- C08・C09: `groupAdminApi requests#reads the roles of a group and of a user as arrays`（グループ・利用者） [UI]
- C10: `groupAdminApi requests#searches candidates with the encoded text` [UI]
- C11〜C13: `groupAdminApi response shapes#rejects wrong shapes as a network error`（詳細・グループのロール・利用者のロール） [UI]
- C14: `groupAdminApi response shapes#passes the error of the server through with its code` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。呼ぶ関数ごとに道と本文の形が違う。C14 の「失敗をそのまま渡す」は共通の API の部品（`shared/api-client`）の振る舞いで、`apiClient.test.ts` と同じ組（`docs/pcl/frontend/shared.md`）。機能の包みが共通の部品を通すことの確かめとして残す価値はある。
- roleadmin の API のテストにも同じ形（知っている項目だけを写す・形の違いを通信の失敗にする）があり、検査の部品が共通なら `describe.each` でまとめる余地がある。

## 共通の部品（`src/shared/named-admin/`）とその包み

### グループの作成・名前の変更の Modal（`GroupNameDialog` → `NamedAdminNameDialog`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[場面]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成（空の入力から） | ◯ | ◯ | ◯ | ◯ |  |  |  | ◯ | ◯ |  |
| IN | IN-1.2 | └ 名前の変更（今の名前あり） |  |  |  |  | ◯ | ◯ | ◯ |  |  | ◯ |
| IN | IN-2 | **[入れる名前]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ちょうど 64 コードポイント（サロゲートペアを含む） | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.2 | └ 65 コードポイント |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 空 |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 前後の空白を除くと 64 コードポイント |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 制御文字を含む（今の名前） |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.7 | └ 幅の無い空白（書式文字 Cf）を含む |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.8 | └ 64 文字の今の名前 |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[親から渡す状態]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ サーバーの拒否（重なり）と Modal の中の文言（BUSY） |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.2 | └ 送信中で 5 秒を過ぎた |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ サーバーの拒否（同じ名前） |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 送る | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |  |  |
| IN | IN-4.2 | └ Escape を押す |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-4.3 | └ 「やめる」を押す |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[送る]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 入れたままの名前で `onSubmit` を呼ぶ | ◯ |  |  | ◯ |  | ◯ |  |  |  |  |
| OU | OU-1.2 | └ `onSubmit` を呼ばない |  | ◯ | ◯ |  |  |  |  | ◯ |  |  |
| OU | OU-2 | **[入力欄の下の文言]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 残り 0 文字 | ◯ |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ 64 文字以内の誤り（`aria-invalid`・`aria-describedby` で結ぶ） |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 名前を入れる旨の誤り |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 制御文字の誤り |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.5 | └ サーバーの拒否（重なり）を `aria-describedby` で結ぶ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.6 | └ サーバーの拒否（同じ名前） |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[Modal]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ Modal の中の Alert に BUSY の文言 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.2 | └ 入力を残す |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.3 | └ 読み上げの名前は「名前を変える」 |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.4 | └ 「やめる」が押せず、遅い旨の文言を出す |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.5 | └ `onCancel` を呼ばない |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ `onCancel` を1回呼ぶ |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.7 | └ はじめのフォーカスは入力欄 |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `groupadmin name dialog (NamedAdminNameDialog)#sends a name of exactly 64 code points, counting a surrogate pair as one` [UI]
- C02: `groupadmin name dialog (NamedAdminNameDialog)#rejects 65 code points with the message under the field and does not send` [UI]
- C03: `groupadmin name dialog (NamedAdminNameDialog)#rejects an empty name` [UI] — 段3で空白だけの確かめ（元の C04）を消し、名前を直した
- C05: `groupadmin name dialog (NamedAdminNameDialog)#counts the length after removing surrounding white space` [UI]
- C06: `groupadmin name dialog (NamedAdminNameDialog)#rejects a control character and accepts a zero width space (Cf)`（制御文字） [UI]
- C07: 同上（幅の無い空白） [UI] — 独立した入力ごとに列を分けた
- C08: `groupadmin name dialog (NamedAdminNameDialog)#shows a server rejection under the field and a busy message inside the dialog, keeping the input` [UI]
- C09: `groupadmin name dialog (NamedAdminNameDialog)#keeps the dialog open while submitting and shows the slow notice` [UI]
- C10: `groupadmin name dialog (NamedAdminNameDialog)#calls onCancel from the cancel button and puts the first focus on the input` [UI]
- C11: `groupadmin name dialog (NamedAdminNameDialog)#has no accessibility violations with an error and a 64 character name` [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminNameDialog`（`src/shared/named-admin/testing/namedAdminDialogTests.tsx`）が作る。`GroupNameDialog.test.tsx` はグループの違い（`testing/groupAdminProfile.tsx`）を渡して呼ぶだけで、roleadmin の `RoleListPage.test.tsx` も同じ関数を呼ぶ（2巡目 段2 で roleadmin の包み `RoleNameDialog` とそのテストのファイルを消し、呼び出しを移した）。部品はグループの包み `GroupNameDialog`（詳細の画面も使う）を描く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01〜C11（C04 は段3で消した）のすべてが `NamedAdminNameDialog` の振る舞いだけを確かめ、roleadmin の `RoleNameDialog` のテストと同じ組だったため、共通のテスト `describeNamedAdminNameDialog` に1つにし、グループとロールの違い（接頭辞・期待の文言の「グループ」・見本の名前）を渡して両機能に流す形にした。アクセシビリティの C11 も機能ごとに流れる。
- 重複候補: C01〜C07 の名前の境界（64・65 コードポイント・空・前後の空白・制御文字・書式文字。空白だけの C04 は段3で消した）は、`shared/validation/validateAdminName.test.ts` の検査の関数の表と同じ IN の組（`docs/pcl/frontend/shared.md`）。Modal の側は「誤りを入力欄の下に出して結ぶ」「送らない」の配線を確かめる価値があるため、Modal では代表の1〜2件（例: C02 の 65 コードポイント、C01 の残り 0 文字）に絞り、境界の網羅は検査の関数に任せる「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と Modal の配線）、Modal の側を代表に絞ると Modal で確かめる IN が減るため。
- 消した: C04（空白だけ。残す側は C03）。`validateAdminName` は前後の空白を除いてから長さ 0 を `required` にする1つの分岐で、空と空白だけは同じ道を通る。空白だけの判定は `shared/validation/validateAdminName.test.ts` が確かめる。

### グループの削除の確かめ（`NamedAdminDeleteDialog`、接頭辞 `groupadmin`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[名前]** |  |  |  |  |  |  |
| IN | IN-1.1 | └ ふつうの名前 | ◯ | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.2 | └ HTML の `<script>` に見える名前 |  |  |  |  | ◯ |  |
| IN | IN-1.3 | └ 64 文字の名前 |  |  |  |  |  | ◯ |
| IN | IN-2 | **[親から渡す状態]** |  |  |  |  |  |  |
| IN | IN-2.1 | └ 送信中で 5 秒を過ぎ、BUSY の文言 |  |  |  | ◯ |  |  |
| IN | IN-2.2 | └ 一般の失敗の文言 |  |  |  |  |  | ◯ |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |
| IN | IN-3.1 | └ 開くだけ | ◯ |  |  |  | ◯ | ◯ |
| IN | IN-3.2 | └ 「やめる」を押す |  | ◯ |  |  |  |  |
| IN | IN-3.3 | └ 「削除」を押す |  |  | ◯ | ◯ |  |  |
| IN | IN-3.4 | └ Escape を押す |  |  |  | ◯ |  |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |
| OU | OU-1.1 | └ alertdialog で、読み上げの名前は「グループを削除する」 | ◯ |  |  |  |  |  |
| OU | OU-1.2 | └ 名前を入れた確かめの文（元に戻せない旨） | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ はじめのフォーカスは「やめる」 | ◯ |  |  |  |  |  |
| OU | OU-1.4 | └ 名前を文字のまま出し、`script` の要素を作らない |  |  |  |  | ◯ |  |
| OU | OU-2 | **[呼び出し]** |  |  |  |  |  |  |
| OU | OU-2.1 | └ `onCancel` を1回呼び、`onConfirm` を呼ばない |  | ◯ |  |  |  |  |
| OU | OU-2.2 | └ `onConfirm` を1回呼ぶ |  |  | ◯ |  |  |  |
| OU | OU-2.3 | └ どちらも呼ばない |  |  |  | ◯ |  |  |
| OU | OU-3 | **[送信中]** |  |  |  |  |  |  |
| OU | OU-3.1 | └ 「やめる」が押せない |  |  |  | ◯ |  |  |
| OU | OU-3.2 | └ Modal の中の Alert に BUSY の文言と、遅い旨の文言 |  |  |  | ◯ |  |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |
| OU | OU-4.1 | └ axe の違反なし |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `groupadmin delete dialog (NamedAdminDeleteDialog)#is an alertdialog with the confirmation text and the first focus on cancel` [UI]
- C02: `groupadmin delete dialog (NamedAdminDeleteDialog)#does not confirm when cancelled` [UI]
- C03: `groupadmin delete dialog (NamedAdminDeleteDialog)#confirms from the delete button` [UI]
- C04: `groupadmin delete dialog (NamedAdminDeleteDialog)#stays open while submitting, ignores a second press and shows the busy message` [UI] — Escape と2度目の押下を合わせた送信中の一連の確かめを1列にした
- C05: `groupadmin delete dialog (NamedAdminDeleteDialog)#shows a name that looks like markup as plain text` [UI]
- C06: `groupadmin delete dialog (NamedAdminDeleteDialog)#has no accessibility violations with a 64 character name and a message` [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminDeleteDialog`（`src/shared/named-admin/testing/namedAdminDialogTests.tsx`）が作り、`GroupListPage.test.tsx` が呼ぶ。確かめの文はグループの違い（`deleteConfirmText`）として渡し、部品は共通の部品 `NamedAdminDeleteDialog` に接頭辞 `groupadmin` を渡して描く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01〜C06 のすべてが `NamedAdminDeleteDialog` の振る舞いだけを確かめ、roleadmin の削除の確かめのテストと同じ組だったため、共通のテスト `describeNamedAdminDeleteDialog` に1つにし、両機能に流す形にした。C06 のアクセシビリティも機能ごとに流れる。
- 重複候補: 送信中に閉じない（C04 の OU-3.1・OU-2.3）は、名前の Modal の C09 と同じ形（部品は別）。→ 残した（まとめない）: 部品が別（削除の確かめと名前の Modal）で、渡す値と確かめる要素が違う。どちらも共通のテスト（`namedAdminDialogTests.tsx`）の中に並んでいる。
- 移した（2巡目 段2）: 本番のコードから使われていなかった包み `DeleteConfirmDialog`（`NamedAdminDeleteDialog` に接頭辞を渡すだけ）を消し、`DeleteConfirmDialog.test.tsx` の `describeNamedAdminDeleteDialog` の呼び出しを `GroupListPage.test.tsx` へ移した。本番では一覧の画面の本体が `NamedAdminDeleteDialog` に接頭辞 `groupadmin` を渡して描くため、テストも同じ形で描く。C01〜C06 の IN・OU と名前は変わらない。

### グループの一覧の行の操作（`NamedAdminRowActions`、接頭辞 `groupadmin`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語・名前]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 日本語・ふつうの名前 | ◯ | ◯ | ◯ | ◯ |  |  | ◯ |  |  |
| IN | IN-1.2 | └ 英語・ふつうの名前 |  |  |  |  | ◯ | ◯ |  |  |  |
| IN | IN-1.3 | └ 日本語・HTML の印と引用符を含む名前 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.4 | └ 日本語・64 文字の名前 |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[処理中]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 処理中でない | ◯ | ◯ | ◯ |  | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 処理中 |  |  |  | ◯ |  | ◯ |  |  |  |
| IN | IN-3 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 何もしない | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ 「操作」を押して「削除」を選ぶ |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 「操作」を押す（矩形を与える） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 「操作」を押す |  |  |  | ◯ |  |  |  |  | ◯ |
| OU | OU-1 | **[開くのリンク]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 詳細の道へのリンクで、読み上げの名前に名前を含み、見える文字は「開く」 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[メニュー]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 項目は「名前を変える」「削除」（この順） |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 選んだ項目で `onSelect` を呼ぶ |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ bottom-end に置く（右の端をそろえる） |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.4 | └ メニューを開かず、`onSelect` を呼ばない |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3 | **[「操作」のボタンの名前]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 「操作: 〔名前〕」 |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-3.2 | └ 「操作: 〔名前〕（処理中）」 |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 英語の「Actions: 〔名前〕」 |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 英語の処理中の後ろ書き（前の空白を保つ） |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.5 | └ data-testid の中にあり、見える文字は「操作」だけ |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ 名前の HTML の印を文字のまま保ち、要素を作らない |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-4 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ メニューを開いた状態で axe の違反なし（WCAG 2.0・2.1 の A・AA に絞り、コントラストの2つの規則を外す） |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `groupadmin row actions (NamedAdminRowActions)#links "open" to the detail with the name in its accessible name` [UI]
- C02: `groupadmin row actions (NamedAdminRowActions)#opens the menu with rename and delete and reports the choice` [UI]
- C03: `groupadmin row actions (NamedAdminRowActions)#places the menu at bottom-end (its right edge on the trigger right edge)` [UI]
- C04: `groupadmin row actions (NamedAdminRowActions)#marks the trigger busy and does not open the menu while busy` [UI]
- C05・C06: `groupadmin row actions (NamedAdminRowActions)#names the English trigger starting with the visible label ($state)`（idle・busy） [UI] — `it.each` の行ごとに列を分けた（段4で、辞書を引くだけの英語の2つの `it` を `it.each` にまとめた）
- C07: `groupadmin row actions (NamedAdminRowActions)#keeps the test id and the visible text of the trigger` [UI]
- C08: `groupadmin row actions (NamedAdminRowActions)#keeps markup-like characters of the name as plain text in the name` [UI]
- C09: `groupadmin row actions (NamedAdminRowActions)#has no accessibility violations with a 64 character name and the menu open` [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminRowActions`（`src/shared/named-admin/testing/namedAdminDialogTests.tsx`）が作り、`GroupListPage.test.tsx` が呼ぶ。期待の詳細の道はグループの違い（`detailHref`）として渡し、部品は共通の部品 `NamedAdminRowActions` に接頭辞 `groupadmin` と詳細の道（`groupDetailPath`）を渡して描く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01〜C09 のすべてが `NamedAdminRowActions` の振る舞いだけを確かめ、roleadmin の行の操作のテストと同じ組だったため、共通のテスト `describeNamedAdminRowActions` に1つにし、両機能に流す形にした。C05・C06（英語の名前、処理中の有無だけが違う）は `it.each` の2行にした。C09 のアクセシビリティも機能ごとに流れる。
- 重複候補: C04・C05・C06・C08 の「操作」のボタンの名前の組み立て（日本語・英語・処理中の後ろ書き・HTML の印）は、`shared/row-actions/rowActionsName.test.ts`・`rowActionsName.property.test.ts` の関数のテストと同じ OU を持つ（`docs/pcl/frontend/shared.md`）。部品の側は配線を確かめる代表の1件（C02 の日本語の名前）に絞り、C05・C06・C08 は関数のテストに任せる「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と部品の配線）、部品の側を絞ると部品で確かめる IN が減るため。C05 と C06 は `it.each` にまとめた。
- 移した（2巡目 段2）: 本番のコードから使われていなかった包み `GroupRowActions`（`NamedAdminRowActions` に接頭辞・ID・名前・詳細の道を渡すだけ）を消し、`GroupRowActions.test.tsx` の `describeNamedAdminRowActions` の呼び出しを `GroupListPage.test.tsx` へ移した。本番では一覧の画面の本体が `NamedAdminRowActions` に接頭辞 `groupadmin` と詳細の道を渡して描くため、テストも同じ形で描く。C01〜C09 の IN・OU と名前は変わらない。
- [要確認: C09 は `rules` で `color-contrast` と `link-in-text-block` を外している。`project.md` の Forbidden（axe の規則を外して違反を通さない）との関係は、テストのコメントでは「jsdom で計算できないため、実際のブラウザで確かめる」と説明している]

### グループの一覧（`GroupListPage` → `NamedAdminListPage`・`useGroupList` → `useNamedAdminList`）（読み込みと表示）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧の答え]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 数行（ふつうの名前） | ◯ |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.2 | └ 見本の7行（HTML の `<script>`・`<img>` に見える名前を含む） |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 0 行 |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 1回目は通信の失敗、2回目は1行 |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 1ページ目は 20 行（全 25 件）、2ページ目は答えを止めてから5行 |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 1ページ目は 20 行（全 25 件）、2ページ目は空（全 20 件）、その後1ページ目 |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.7 | └ 2つの読み込みが逆の順に答える（StrictMode） |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.8 | └ 答えを止めたまま画面を離れる |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.9 | └ 答えない（読み込み中） |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.10 | └ 失敗 |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.11 | └ 64 文字の名前を含む見本の行 |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 何もしない | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 空の案内の「作る」を押す |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 「もう一度」を押す |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 「次へ」を読み込み中に2回押す |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 「次へ」を押す |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.6 | └ 10 分待つ（偽の時計） |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[表と状態]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 各行の「操作: 〔名前〕」のボタン（行の数だけ） | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ サーバーの順で行を出し、メンバーの数を「〜人」で出す |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ HTML に見える名前を文字のまま出し、`script`・`img` の要素を作らない |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ 件数の状態の文（範囲と全件） |  | ◯ |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-1.5 | └ 空の案内（グループがない旨） |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.6 | └ 作成の Modal を開く |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-1.7 | └ 読み込めない旨を出し、読み直すと表を出す |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.8 | └ 新しい答えだけを出し、古い答えを出さない |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 一覧を1回だけ読む（1ページ目） | ◯ | ◯ |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.2 | └ 2回目の押下を捨て、ページ 1・2 の順に読む |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 空になったページの後に最後のページ（1）を1回だけ読む |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[フォーカス]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 一覧の見出しへ移る |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-4 | **[離れた後]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 離れた後の答えで `console.error` を出さない |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ axe の違反なし |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `groupadmin list page (NamedAdminListPage)#names the row actions with the visible label without extra list requests` [UI]
- C02: `groupadmin list page (NamedAdminListPage)#shows the rows in server order with counts, and names that look like markup as text` [UI]
- C03: `groupadmin list page (NamedAdminListPage)#shows the empty guide with a create button when the list is empty` [UI]
- C04: `groupadmin list page (NamedAdminListPage)#shows the load failure and reloads with "retry", moving focus to the heading` [UI] — 失敗から読み直しまでの一連の流れを1列にした
- C05: `groupadmin list page (NamedAdminListPage)#pages forward, drops a second press while reloading, and moves focus when the button disappears` [UI] — 一連の流れを1列にした
- C06: `groupadmin list page (NamedAdminListPage)#reads the last page once when the requested page has become empty` [UI]
- C07: `groupadmin list page (NamedAdminListPage)#draws only the latest answer when two loads answer in reverse order` [UI]
- C08: `groupadmin list page (NamedAdminListPage)#ignores an answer after leaving the screen and never reloads on its own`（離れた後の答え） [UI]
- C09: 同上（自分で読み直さない） [UI] — 1つのメソッドの独立した2つの描画を分けた
- C10〜C12: `groupadmin list page (NamedAdminListPage)#has no accessibility violations in the loading, failed and populated states`（読み込み中・失敗・表示） [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminListPage`（`src/shared/named-admin/testing/namedAdminListTests.tsx`）が作る。`GroupListPage.test.tsx` はグループの違い（`testing/groupAdminProfile.tsx`）を渡して呼ぶだけで、部品はグループの包み `GroupListPage` を描く。

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01〜C12 のすべてが `NamedAdminListPage`・`useNamedAdminList` の振る舞いだけを確かめ、roleadmin の `RoleListPage` のテストと同じ組だったため、共通のテスト `describeNamedAdminListPage` に1つにし、グループとロールの違い（数の列の見本・文言の「グループ」・道・code の頭）を渡して両機能に流す形にした。C10〜C12 のアクセシビリティも機能ごとに流れる。
- 重複候補: C01 と C09 は同じ OU-2.1（一覧を1回だけ読む）を持つが、C01 は描画の直後、C09 は 10 分の後で、確かめる性質が違う。消す要は低い。C01 の「操作: 〔名前〕」は行の操作の表の C02 と同じ名前の組み立てで、一覧の側は「余計な読み込みをしない」ことが主の価値。
- 重複候補: C07（逆の順の答え）は `shared/latest-load/latestLoad.test.ts` の関数のテストと同じ性質（新しい答えだけを使う）を、画面の配線を通して確かめる（`docs/pcl/frontend/shared.md`）。層は同じ [UI] だが、画面の側は StrictMode の二重の読み込みを通る価値があり、「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と画面の配線）、画面の側にしかない StrictMode の二重の読み込みを通るため。
- C03 のテスト名の「no roles」（roleadmin から写した名残り）は、段4で共通のテストにしたときに「when the list is empty」に直した。

### グループの一覧（`GroupListPage` → `NamedAdminListPage`・`useGroupList` → `useNamedAdminList`）（作成・名前の変更・削除）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 作成の Modal で名前を入れて送る | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 名前の変更の Modal で送る |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 名前の変更を答えを止めたまま2回送る |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 削除の確かめで「やめる」 |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.5 | └ 削除の確かめで「削除」 |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[サーバーの答え]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功 | ◯ |  |  | ◯ |  |  |  | ◯ |  |  |  |
| IN | IN-2.2 | └ 409 `GROUP_NAME_DUPLICATE` |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 409 `GROUP_BUSY` |  |  | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.4 | └ 409 `GROUP_NO_CHANGE` |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-2.5 | └ 404 `GROUP_NOT_FOUND` |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2.6 | └ 409 `GROUP_IN_USE`（数を読める） |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.7 | └ 409 `GROUP_IN_USE`（数を読めない） |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 入れた名前で作成を呼ぶ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ 名前の変更を1回だけ、id と新しい名前で呼ぶ |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ 削除を呼ばない |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.4 | └ id で削除を呼ぶ |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.5 | └ 一覧を読み直す（2回目） | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.6 | └ 一覧を読み直さない（1回のまま） |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2 | **[Modal]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 閉じる | ◯ |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-2.2 | └ 名前の重なりを入力欄の下に出す |  | ◯ |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ BUSY を Modal の中の Alert に出し、入力を残す |  |  | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 同じ名前の旨を入力欄の下に出す |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ 削除の確かめを閉じる |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-2.6 | └ 削除の確かめを開いたまま BUSY の文言を出す |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[知らせ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 作った旨（名前入り） | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 名前を変えた旨（新しい名前入り） |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ グループが無い旨 |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.4 | └ 削除した旨（名前入り） |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.5 | └ メンバーとロールの数を入れた使用中の旨 |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ 数の無い使用中の旨 |  |  |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-3.7 | └ 使用中の知らせにリンクを添えない |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-3.8 | └ サーバーの detail を画面に出さない |  |  | ◯ |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-4 | **[フォーカス]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 行の「操作」のボタンへ戻る |  |  |  | ◯ |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ 一覧の見出しへ移る |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-4.3 | └ 読み直しの後も行の操作のメニューを開ける |  |  |  |  |  | ◯ |  |  |  |  |  |

#### 2. 列とテストの対応表
- C01: `groupadmin list page (NamedAdminListPage)#creates an item, closes the dialog, announces it and reloads the current page` [UI]
- C02: `groupadmin list page (NamedAdminListPage)#keeps the dialog and the input on a duplicate name or BUSY, and never shows the detail`（重なり） [UI]
- C03: 同上（BUSY） [UI] — 同じ Modal で続けて送るが、答えごとに OU が独立するため列を分けた
- C04: `groupadmin list page (NamedAdminListPage)#sends only once when submit is pressed twice while the request is in flight` [UI]
- C05: `groupadmin list page (NamedAdminListPage)#shows "no change" under the field, and closes and reloads on GROUP_NOT_FOUND`（同じ名前） [UI]
- C06: 同上（グループが無い） [UI] — 答えごとに列を分けた
- C07: `groupadmin list page (NamedAdminListPage)#sends nothing when the delete is cancelled, and deletes after confirmation`（やめる） [UI]
- C08: 同上（削除） [UI] — やめる・削除の独立した2つの操作を分けた
- C09: `groupadmin list page (NamedAdminListPage)#explains GROUP_IN_USE with the counts, or without counts when they cannot be read`（数を読める） [UI]
- C10: 同上（数を読めない） [UI] — ループの要素ごとに列を分けた
- C11: `groupadmin list page (NamedAdminListPage)#keeps the delete confirmation open with the busy message on GROUP_BUSY` [UI]
- 対応表の `describe` は、共通のテストの関数 `describeNamedAdminListPage` が作る（前の表と同じ）。テストの名前の code（`GROUP_*`）は、グループの違い（`codePrefix`）から組む。

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01〜C11 のすべてが `useNamedAdminList` の状態の移り変わりと `NamedAdminListPage` の配線だけを確かめ、roleadmin の一覧のテストと同じ組だったため、共通のテスト `describeNamedAdminListPage` に1つにした。違い（code の頭 `GROUP`・使用中の断りに添える数と期待の知らせ・割り当てへのリンクを添えないこと）はグループの違いとして渡す。
- 重複候補: C02・C03 は、名前の Modal の表の C08（サーバーの拒否と BUSY を親から渡したときの描画）と同じ OU（入力欄の下・Modal の中の Alert・入力を残す）。一覧の側は「code から Modal の文言への写し」を通す価値があるため、Modal の側の C08 を消す候補にするか、一覧の側を1件にまとめる候補。→ 残した（まとめない）: 層が違い（code からの写しと、親から渡した値の描画）、どちらも共通のテストの中にあり、片方を消すと IN が減るため。
- 重複候補: C05 の OU-2.4 は、名前の Modal の表の C11（同じ名前の拒否を出した状態の axe）と同じ文言の表示を含む。目的が違う（C11 はアクセシビリティ）ため、まとめる要は低い。
- 重複候補: C09・C10 の文言の選び方は、`failureMessage` の表の C14・C17 と同じ入力（数を読める・読めない）を画面を通して確かめる。画面の側は文言の差し込みとリンクを添えないことを確かめる価値があるため「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と画面）、画面の側は文言の差し込みとリンクの有無を確かめるため。
- 重複候補: C11 と削除の確かめの表の C04 は、BUSY の文言を Modal の中に出す同じ OU を持つ（一覧の側は code からの写し、確かめの側は親から渡す描画）。片方に寄せる「まとめる候補」。→ 残した（まとめない）: IN が違う（一覧は API の答えの code、確かめは親から渡す値）ため。
- C01 のテスト名の「creates a role」（roleadmin から写した名残り）は、段4で共通のテストにしたときに「creates an item」に直した。

## グループの詳細（グループに固有の部品）

### メンバーの表（`MemberTable`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[メンバー]** |  |  |  |  |
| IN | IN-1.1 | └ 2人（うち1人は利用停止） | ◯ |  |  |  |
| IN | IN-1.2 | └ 0 人 |  | ◯ |  |  |
| IN | IN-1.3 | └ 2人で、1人を外している途中（送信中） |  |  | ◯ |  |
| IN | IN-1.4 | └ HTML の `<script>` に見える氏名 |  |  |  | ◯ |
| IN | IN-2 | **[操作]** |  |  |  |  |
| IN | IN-2.1 | └ 利用停止の人の「外す」を押す | ◯ |  |  |  |
| OU | OU-1 | **[表]** |  |  |  |  |
| OU | OU-1.1 | └ 列は氏名・メールアドレス・操作 | ◯ |  |  |  |
| OU | OU-1.2 | └ 利用停止の人にだけ「（利用停止）」 | ◯ |  |  |  |
| OU | OU-1.3 | └ 空の文言 |  | ◯ |  |  |
| OU | OU-1.4 | └ ほかの行の「〔氏名〕を外す」が押せない |  |  | ◯ |  |
| OU | OU-1.5 | └ 氏名を文字のまま出し、`script` の要素を作らない |  |  |  | ◯ |
| OU | OU-2 | **[呼び出し]** |  |  |  |  |
| OU | OU-2.1 | └ 選んだメンバーで `onRemove` を呼ぶ | ◯ |  |  |  |

#### 2. 列とテストの対応表
- C01: `MemberTable#lists name, email and the suspended mark, and removes the chosen member` [UI]
- C02: `MemberTable#shows the empty message when there are no members` [UI]
- C03: `MemberTable#disables the other rows while one member is being removed` [UI]
- C04: `MemberTable#draws a name that looks like markup as text` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（同じ IN・OU の組は無い）。グループに固有の部品のため、共通のテストへ移す候補でもない。
- 重複候補: C02（空の文言）と C03（ほかの行を押せない）は、詳細の画面の表でも画面を通して確かめる（詳細の表の重複候補を参照）。
- 消した（B3 画面の axe）: C05（`MemberTable#has no accessibility violations`）は `GroupDetailPage#has no accessibility violations with a 64 character name and two-word member names` の axe が同じ DOM を見る（2人のメンバーの表）。画面の側の見本には利用停止の人がいないが、利用停止の印は文字だけの `span` で、ARIA の属性は変わらない。

### メンバーの候補の Modal（`NamedAdminCandidateDialog`、接頭辞 `groupadmin`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検索の文字・操作]** |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 前後に空白のある文字を打ち、Enter を押す | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 255 コードポイントを貼り、「検索」を押す |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 文字を打ち Enter を押す |  |  | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-1.4 | └ 「閉じる」を押す |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[検索の答え]** |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 2人（1人は既にメンバー、もう1人は利用停止） | ◯ |  | ◯ |  |  |  | ◯ |
| IN | IN-2.2 | └ 0 人 |  |  |  | ◯ |  |  |  |
| IN | IN-2.3 | └ 失敗 |  |  |  |  | ◯ |  |  |
| IN | IN-3 | **[足す]** |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ メンバーでない人の「足す」を押し、足せた |  |  | ◯ |  |  |  |  |
| OU | OU-1 | **[検索]** |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ はじめのフォーカスは入力欄 | ◯ |  |  |  |  |  |  |
| OU | OU-1.2 | └ 打つ間は読まず、Enter で前後の空白を除いた文字で読む | ◯ |  |  |  |  |  |  |
| OU | OU-1.3 | └ 読まず、254 文字以内の旨の誤りを出す |  | ◯ |  |  |  |  |  |
| OU | OU-2 | **[状態の文（`role="status"`）]** |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 見つかった件数 | ◯ |  |  |  |  |  |  |
| OU | OU-2.2 | └ メンバーにした旨（氏名入り） |  |  | ◯ |  |  |  |  |
| OU | OU-2.3 | └ 見つからない旨 |  |  |  | ◯ |  |  |  |
| OU | OU-2.4 | └ 読み込めない旨 |  |  |  |  | ◯ |  |  |
| OU | OU-3 | **[候補の行]** |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 既にメンバーの人は押せず、説明に「メンバー済み」 |  |  | ◯ |  |  |  |  |
| OU | OU-3.2 | └ 利用停止の人に「（利用停止）」 |  |  | ◯ |  |  |  |  |
| OU | OU-3.3 | └ 選んだ人で `onAdd` を呼び、足した後はその人も押せない |  |  | ◯ |  |  |  |  |
| OU | OU-4 | **[閉じる]** |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 足した後も閉じない（`onClose` を呼ばない） |  |  | ◯ |  |  |  |  |
| OU | OU-4.2 | └ `onClose` を1回呼ぶ |  |  |  |  |  | ◯ |  |
| OU | OU-5 | **[アクセシビリティ]** |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 結果を出した状態で axe の違反なし |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `groupadmin CandidateDialog#searches only on Enter, trimmed, and announces the result count` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`
- C02: `groupadmin CandidateDialog#does not send search text longer than 254 code points` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`
- C03: `groupadmin CandidateDialog#marks a member as taken with a reason and keeps the dialog open after adding` [UI] — 足すまでの一連の流れを1列にした
- C04: `groupadmin CandidateDialog#shows nothing found and a failure of the search`（0 人） [UI]
- C05: 同上（失敗） [UI] — 答えごとに列を分けた
- C06: `groupadmin CandidateDialog#closes from the close button` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`
- C07: `groupadmin CandidateDialog#has no accessibility violations with results` [UI] — 共通のテスト `itBehavesAsUserCandidateDialog`

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（同じ IN・OU の組は無い）。
- 重複候補: C02 の検索の文字の上限（254 コードポイント）は、`shared/validation/searchText.test.ts` の検査の関数のテストと同じ境界（`docs/pcl/frontend/shared.md`）。Modal の側は「送らずに誤りを出す」配線の確かめとして1件あれば足り、境界の網羅は関数に任せる。
- 足すことの失敗（`onAdd` が失敗の結果を返す）の表示は、この表では確かめていない（詳細の画面の表で確かめる）。
- まとめた: C01・C02・C06・C07（Enter でだけ検索し件数を伝える・254 コードポイントの上限・閉じる・axe）は、roleadmin の候補の Modal のテストと同じ形だったため、共通のテスト `itBehavesAsUserCandidateDialog`（`src/shared/named-admin/testing/candidateDialogTests.tsx`）にし、`describe` の中から呼ぶ形にした（部品は機能ごとに別のまま。2巡目 段2 で部品もまとめた）。C01 で打つ文字は roleadmin にそろえた（前後に空白のある2文字）。
- 残した（まとめない）: C03〜C05 は、ロールの候補の Modal と確かめる組が違う（グループは済みの印と足した後を1つの流れで、検索の失敗を持つ。ロールは足した結果ごとに分け、グループのページ送りを持つ）ため、機能の側に残した。
- まとめた（2巡目 段2）: 部品をまとめた。groupadmin の `CandidateDialog` は roleadmin の候補の Modal の利用者の検索の形と同じ並びだったため、`src/shared/named-admin/NamedAdminCandidateDialog.tsx` に1つにし、詳細の画面（`GroupDetailPage`）は接頭辞 `groupadmin`・題の文言の鍵・外枠の `data-testid`（`groupadmin-candidate`）・補足の文字の class（`groupadmin-sub`）を渡して描く。テストのファイル（`CandidateDialog.test.tsx`）とテストの名前・表明は変えず、描く部品と渡す値だけを替えた（C01〜C07 の IN・OU は変わらない）。共通の部品の振る舞いは、この表とロールの側の表の2つの接頭辞のテストの和で確かめる。

### グループの詳細（`GroupDetailPage`・`useGroupDetail`）（表示と読み込み）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[道の id]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 正の整数 | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ 数でない |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 0 |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 負 |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-2 | **[グループの答え]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 2人のメンバー（1人は利用停止） | ◯ |  |  |  |  |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ 404 `GROUP_NOT_FOUND` |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-2.3 | └ 1回目は 500、2回目は成功 |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.4 | └ 64 文字の名前と2語の氏名のメンバー |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-3 | **[割り当てたロールの答え]** |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 2つ | ◯ |  |  |  |  |  |  |  | ◯ |
| IN | IN-3.2 | └ 500 |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-3.3 | └ 空 |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-4 | **[操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 「もう一度」を押す |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1 | **[表示]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 見出し（グループ名入り）と一覧への戻りのリンク | ◯ |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.2 | └ 利用停止のメンバーに「（利用停止）」 | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ ロールの名前をそのロールの割り当ての画面へのリンクで出す | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.4 | └ グループが無い旨と一覧へのリンク |  | ◯ | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.5 | └ 読み込めない旨と「もう一度」 |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.6 | └ ロールを読み込めない旨を出し、メンバーは出す |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-1.7 | └ ロールが無い旨 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2 | **[要求]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 道の id でグループとロールを読む | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ グループを読まない |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| OU | OU-3 | **[アクセシビリティ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ axe の違反なし |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `GroupDetailPage#shows the heading, members with the suspended mark, and role links to their assignments` [UI]
- C02〜C04: `GroupDetailPage#shows the missing message and reads nothing for the path id %s`（`x`・`0`・`-3`） [UI] — `it.each` の引数ごとに列を分けた
- C05: `GroupDetailPage#shows the missing message on GROUP_NOT_FOUND, and the load failure with retry`（グループが無い） [UI]
- C06: 同上（失敗から読み直し） [UI] — 1つのメソッドの独立した2つの描画を分けた
- C07: `GroupDetailPage#shows the members even when the assigned roles cannot be read, and "none" when there are none`（ロールの失敗） [UI]
- C08: 同上（ロールが空） [UI] — 独立した2つの描画を分けた
- C09: `GroupDetailPage#has no accessibility violations with a 64 character name and two-word member names` [UI]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02〜C04 は同じ OU の組（無い旨・読まない）を道の id の値だけを変えて確かめる。`it.each` で既にまとまっており、境界（数でない・0・負）はそれぞれ別の入力の型のため残してよい。
- 重複候補: C01 の OU-1.2（利用停止の印）は、メンバーの表の C01 と同じ OU（部品のテストと画面のテスト）。画面の側は詳細の答えから表へ渡す配線の確かめのため、「まとめる候補」（画面の側からは外せる）。→ 残した（まとめない）: 層が違い（部品と画面）、画面の側から外すと配線の IN が減るため。
- `useGroupDetail` は roleadmin と共通の部品にまとまっていない（グループに固有）。

### グループの詳細（`GroupDetailPage`・`useGroupDetail`）（メンバーと名前の操作）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[操作]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ メンバーの「外す」を押す | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-1.2 | └ 候補の Modal で検索して「足す」を押し、閉じる |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.3 | └ 候補の Modal で検索して「足す」を押す |  |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |
| IN | IN-1.4 | └ 詳細から名前の変更の Modal で送る |  |  |  |  |  |  |  |  |  | ◯ | ◯ |
| IN | IN-2 | **[サーバーの答え]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 成功 | ◯ | ◯ | ◯ |  |  | ◯ |  |  |  |  | ◯ |
| IN | IN-2.2 | └ 409 `GROUP_BUSY` |  |  |  | ◯ |  |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ 409 `GROUP_NO_CHANGE` |  |  |  |  | ◯ |  | ◯ |  |  |  |  |
| IN | IN-2.4 | └ 404 `USER_NOT_FOUND` |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-2.5 | └ 409 `GROUP_NAME_DUPLICATE` |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-3 | **[外した後の利用者のロール]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ グループ経由のロールの1つが残らない | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ グループのロールがすべて残る（直接の割り当て） |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 読めない（500） |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-4 | **[候補]** |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ 既にメンバーの人を含む |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1 | **[要求]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ グループの id と利用者の id で外すを呼ぶ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ グループの id と利用者の id で足すを呼ぶ |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-1.3 | └ グループの id と新しい名前で名前の変更を呼ぶ |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-1.4 | └ 詳細を読み直す（2回目） | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |
| OU | OU-1.5 | └ 詳細を読み直さない（1回のまま） |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2 | **[詳細の知らせ]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 外れた旨と、グループ経由で外れるロールの名前 | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 外れた旨の1文だけ（グループ経由の文なし） |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 混み合いの旨 |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.4 | └ 既に外れている旨 |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-2.5 | └ サーバーの detail を画面に出さない |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-2.6 | └ 名前を変えた旨（新しい名前入り） |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[候補の Modal]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 既にメンバーの人に「メンバー済み」 |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.2 | └ メンバーにした旨（状態の文） |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-3.3 | └ 既にメンバーの旨を出し、その人を押せなくする |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-3.4 | └ 利用者が無い旨を出し、その人を押せなくする |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-3.5 | └ 混み合いの旨を出し、その人は押せるまま |  |  |  |  |  |  |  |  | ◯ |  |  |
| OU | OU-3.6 | └ 閉じた後に「メンバーを足す」へフォーカスが戻る |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4 | **[名前の Modal]** |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ 名前の重なりを入力欄の下に出す |  |  |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01: `GroupDetailPage#removes a member and lists the roles lost through the group (D20)` [UI]
- C02: `GroupDetailPage#shows only the first sentence when no role is lost or the roles cannot be read`（ロールが残る） [UI]
- C03: 同上（ロールを読めない） [UI] — 2人を順に外すが、答えごとに OU が独立するため列を分けた
- C04: `GroupDetailPage#treats GROUP_NO_CHANGE as already removed and keeps the table on GROUP_BUSY`（BUSY） [UI]
- C05: 同上（既に外れている） [UI] — 答えごとに列を分けた
- C06: `GroupDetailPage#adds a member from the picker, marks members as taken, and reloads after closing` [UI] — 足して閉じるまでの一連の流れを1列にした
- C07〜C09: `GroupDetailPage#maps add failures: already a member, missing user and busy`（既にメンバー・利用者が無い・混み合い） [UI] — ループの要素ごとに列を分けた
- C10: `GroupDetailPage#renames the group from the detail and shows a duplicate name under the field`（重なり） [UI]
- C11: 同上（成功） [UI] — 答えごとに列を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01〜C03 の「グループ経由で外れるロール」の求め方は、`removedRoles` の表の C01〜C04 と同じ入力（残る・残らない）を画面を通して確かめる。画面の側は知らせの文の組み立てと、利用者のロールを読めないときの縮退（C03）を確かめる価値がある。C02 は `removedRoles` の C02 と同じ OU（無くなるロールなし）で、画面の側は「まとめる候補」。→ 残した（まとめない）: 層が違い（関数と画面）、画面の側は知らせの文の組み立てを確かめるため。
- 重複候補: C06 の OU-3.1・OU-3.2 は、候補の Modal の表の C03（済みの印・メンバーにした旨）と同じ OU を部品の層と画面の層で確かめる。画面の側は `isTaken` を詳細のメンバーから作る配線と、閉じた後の読み直しが主の価値。
- 重複候補: C10 は、一覧の作成・名前の変更の表の C02（重なりを入力欄の下に出す）と同じ OU で、入口（一覧・詳細）が違う。`NamedAdminNameDialog` を同じ形で使うため、片方は「まとめる候補」。→ 残した（まとめない）: 入口（一覧の行のメニュー・詳細の「名前を変える」）と使う状態のフック（`useNamedAdminList`・`useGroupDetail`）が違い、詳細の側の写しを確かめるのはこの列だけのため。
- 重複候補: C04（BUSY で読み直さない）と C09（足すときの BUSY で押せるまま）は、BUSY の写しを場面ごとに確かめる。場面が違うため重複ではない。

## 横断の確かめ

### 一覧と詳細の 403 の表（`GroupListPage`・`GroupDetailPage` と `useAdminForbidden`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[403 `ACCESS_DENIED` を返す API と操作]** |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 一覧の読み込み（開くだけ） | ◯ |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.2 | └ 作成（名前を入れて送る） |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ 削除（行のメニューから確かめて送る） |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.4 | └ 詳細の読み込み（開くだけ） |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.5 | └ 詳細からの名前の変更 |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.6 | └ メンバーを足す（候補から） |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.7 | └ メンバーを外す |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-1.8 | └ 一覧の行のメニューからの名前の変更 |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2 | **[描く場所]** |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 画面だけ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| IN | IN-2.2 | └ 骨組み（シェル）の中 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-1 | **[骨組みへの知らせ]** |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ 要求の道（一覧のページ・グループ・メンバーの道）を添えて1回だけ渡す | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| OU | OU-2 | **[画面]** |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 独自の失敗の文言（操作できない・読み込めない）を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| OU | OU-2.2 | └ サーバーの detail を出さない | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| OU | OU-2.3 | └ 権限なしの表示に置き換わり、見出しにグループの画面の名前 |  |  |  |  |  |  |  | ◯ |  |
| OU | OU-2.4 | └ 一覧の画面の上の知らせの欄が空 | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |
| OU | OU-2.5 | └ 一覧の画面の枠を描かない |  |  |  |  |  |  |  | ◯ |  |

#### 2. 列とテストの対応表
- C01〜C03・C09: `groupadmin 403 table#$name passes the 403 with $path once`（S6 list・S6 create・S6 delete・S6 rename） [UI] — 共通のテスト `itPassesNamedAdminListForbidden`（`src/shared/named-admin/testing/namedAdminListTests.tsx`）の `it.each` の行ごとに列を分けた。行の順は S6 list・S6 create・S6 rename・S6 delete
- C04〜C07: `groupadmin 403 table#$name passes the 403 with $path once`（S6 detail・S6 rename・S6 add member・S6 remove member） [UI] — 詳細の側の `it.each` の行ごとに列を分けた
- C08: `groupadmin 403 table#replaces the list screen with the forbidden view inside the shell` [UI] — 共通のテスト `itReplacesNamedAdminListWithForbiddenView`

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。決まりで必要な権限ごとの 403 の表のため、消す候補にしない。
- まとめた: C01〜C03（一覧の側）と C08（骨組みの中の置き換え）は `useNamedAdminList` の 403 の扱いで、roleadmin の 403 の表と同じ組だったため、共通のテスト `itPassesNamedAdminListForbidden`・`itReplacesNamedAdminListWithForbiddenView` にし、グループの違いを渡して流す形にした。共通の確かめは両機能の確かめを合わせたもの（OU-2.4 の知らせの欄が空・OU-2.5 の一覧の画面の枠を描かない・読み込めないの文言を出さない）で、元の確かめは減らしていない。useAdminForbidden の記録は、`vi.mock` がファイルごとのため、テストのファイルの側に置いて共通のテストへ渡す。
- 段4で足した: C09（一覧の行のメニューからの名前の変更の 403）。roleadmin の表にそろえ、共通の表の行として足した。前の版の要確認（一覧からの名前の変更の 403 がこの表に無い）は、これで解いた。
- 詳細の側（C04〜C07）はグループに固有のため、機能の側に残した。

### 英語の表示と漏えいの横断（`GroupListPage`・`GroupDetailPage`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** |  |  |  |
| IN | IN-1.1 | └ 英語 | ◯ | ◯ | ◯ |
| IN | IN-2 | **[画面と操作]** |  |  |  |
| IN | IN-2.1 | └ 一覧（2ページ以上）で行のメニューから削除の確かめを開き、使用中で断られ、作成の Modal で空のまま送る | ◯ |  |  |
| IN | IN-2.2 | └ 詳細（利用停止のメンバー）で候補の Modal を開き、検索して見つからない |  | ◯ | ◯ |
| OU | OU-1 | **[文言]** |  |  |  |
| OU | OU-1.1 | └ 送り・操作のボタン・メニューの項目が英語 | ◯ |  |  |
| OU | OU-1.2 | └ 使用中の知らせが英語で数入り | ◯ |  |  |
| OU | OU-1.3 | └ 名前の誤りが英語（`role="alert"`） | ◯ |  |  |
| OU | OU-1.4 | └ 詳細の見出しと候補の状態の文が英語 |  | ◯ |  |
| OU | OU-1.5 | └ 名前・氏名を除くと日本語の文字が無い | ◯ | ◯ |  |
| OU | OU-1.6 | └ 一覧の見出しが英語 | ◯ |  |  |
| OU | OU-1.7 | └ 部品の日本語の既定（ページ送りの「前へ」）が出ず、削除の確かめの「閉じる」が英語 | ◯ |  |  |
| OU | OU-2 | **[漏えい]** |  |  |  |
| OU | OU-2.1 | └ console（log・info・warn・error・debug）を呼ばない |  |  | ◯ |
| OU | OU-2.2 | └ ブラウザの保存に書かない |  |  | ◯ |
| OU | OU-2.3 | └ URL・道に検索の文字が入らない |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `groupadmin in English and without leaks#shows the list, its pager, menu and dialogs in English` [UI] — 一連の操作を1列にした。共通のテスト `itShowsNamedAdminListInEnglish`（`src/shared/named-admin/testing/namedAdminListTests.tsx`）
- C02: `groupadmin in English and without leaks#shows the detail and the candidate dialog in English, and leaks nothing`（英語の文言） [UI]
- C03: 同上（漏えい） [UI] — 同じ操作の結果を OU の固まりで分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- まとめた: C01 の一覧の側の英語（ページ送り・メニュー・削除の確かめ・名前の Modal）は `NamedAdminListPage` などの共通の部品の文言で、roleadmin の英語のテストと同じ形だったため、共通のテスト `itShowsNamedAdminListInEnglish` にし、グループの違い（見出し・使用中の知らせの数の文）を渡して流す形にした。共通の確かめは両機能の確かめを合わせたもの（OU-1.6・OU-1.7 を足した）。行の操作の英語の名前は行の操作の表の C05 とも重なる（層は同じだが、部品だけと一覧の中で描く場所が違うため残した）。
- 名前だけを除いて日本語が無いことを確かめる補助（`expectEnglishOnly`）は、roleadmin と同じ写しを持っていたため、共通の補助（`src/shared/named-admin/testing/namedAdminTestProfile.ts`）にまとめた。
- C03 の漏えいの確かめは詳細の画面にだけあり、一覧の画面の操作の後の console・保存は確かめていない。[要確認: 一覧の側にも要るか]
