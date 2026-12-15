# 05 ロール・グループ・権限・作業ロール・ナビゲーション

ロール、グループ、ロールの割り当て、ロールごとの権限の設定、作業ロール、業務のメニュー（ナビゲーション）、自分の権限、権限の受け渡し（YAML）の決まりです。ID の頭は `ROLE` です。

- エラー応答の形（Problem Details・`code`・`fieldErrors`・`traceId`）と共通の `code`（`VALIDATION_FAILED`・`MALFORMED_REQUEST`・`AUTHENTICATION_REQUIRED`・`ACCESS_DENIED`・`PAYLOAD_TOO_LARGE`・`UNSUPPORTED_MEDIA_TYPE` など）、API のアクセスの水準、監査の行の共通の形は `02-errors-security.md` にあります。ここでは、この機能が足す `code` と、どの場面でどの `code` を返すかを書きます。
- 認証（ログイン・トークン・停止中の利用者の扱い・管理者の判定）は `03-auth.md`、利用者と利用者 ID は `04-users.md`、DSL の書式（スキーマ・テーブル・カラム・`menus` の書き方と深さの上限）は `06-dsl.md`、業務データの API での権限の実施は `07-business-data.md`、画面の見た目と画面ごとの操作は `08-ui.md`、内部DB の表は `09-internal-db.md` にあります。
- 型の書き方: `long` は 64 ビットの整数、`int` は 32 ビットの整数、`string` は文字列、`boolean` は真偽、`Instant` は UTC の時点を ISO 8601 の文字列で表したもの（例 `2026-11-02T00:30:15.123Z`）、`T|null` は値か `null`。

## 1. 共通の決まり

### ROLE-001 API のアクセスの水準

この文書の API は、次の2つの水準のどちらかに属します（水準の判定そのものは `02-errors-security.md` と `03-auth.md`）。

| 水準 | 道 | 未認証・停止中 | ログイン済みで管理者でない | 管理者 |
|---|---|---|---|---|
| `ADMIN` | `/api/admin/roles/**`・`/api/admin/groups/**`・`/api/admin/users/{userId}/roles`・`/api/admin/role-transfer/**` | 401 `AUTHENTICATION_REQUIRED` | 403 `ACCESS_DENIED` | 各 API の判定へ進む |
| `AUTHENTICATED` | `/api/me/work-role`・`/api/me/permissions/**`・`/api/me/navigation` | 401 `AUTHENTICATION_REQUIRED` | 各 API の判定へ進む | 各 API の判定へ進む |

- 管理者かどうかは利用者の管理者の印（`04-users.md`）だけで決めます。**ロールをいくつ持っても、どんな権限を持っても、`ADMIN` の API は使えません。**
- `AUTHENTICATED` の API の主体は、要求の認証の文脈（アクセストークンの利用者）だけから読みます。要求の本文・問い合わせの引数・道に利用者を指す値（`userId` など）があっても読みません。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | 未認証 | `GET /api/admin/roles` | 401、`code` が `AUTHENTICATION_REQUIRED` |
| AC2 | 管理者でない利用者が、すべてのスキーマに `FULL`・`create: true`・`delete: true` を明示したロールを作業ロールにしている | この文書のすべての `ADMIN` の API（`GET`・`POST`・`PUT`・`DELETE`） | どれも 403、`code` が `ACCESS_DENIED`、状態は変わらない |
| AC3 | 管理者でない利用者 | `GET /api/me/work-role` | 200 |
| AC4 | 停止中の利用者のアクセストークン | `GET /api/me/navigation` | 401、`code` が `AUTHENTICATION_REQUIRED` |
| AC5 | 利用者 A（ID 10）がログイン | `PUT /api/me/work-role` の本文に `{"roleId": 3, "userId": 11}` | 利用者 A の作業ロールだけが変わり、利用者 11 の保存は変わらない |

### ROLE-002 判定はサーバー側で、要求ごとに行う

- 役割・権限による判定（業務のメニューの絞り込み、業務データの API の可否、管理の API の可否）は、**API ごとにサーバー側で**行います。画面がメニューやボタンを隠すことは表示の切り替えにすぎず、判定の代わりにしません。
- 作業ロールと実効の権限は、**要求ごとに内部DB から**求めます。トークンの中身や画面から送られた値を使わず、要求をまたいで写しを持ちません（キャッシュを置かない）。
- そのため、割り当て・外し・作業ロールの切り替え・権限の保存・DSL の適用の結果は、**次の要求から**効きます。アクセストークンを取り直す必要はありません。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | 利用者の作業ロール R の設定でテーブル `S.T` が `READ`。同じアクセストークンを使い続ける | 管理者が R の `S.T` を `NONE` に保存した直後に、利用者が `GET /api/me/navigation` | `S.T` を指す項目が応答に無い |
| AC2 | AC1 の続き | 管理者が `S.T` を `READ` に戻した直後に `GET /api/me/navigation` | `S.T` を指す項目が再び出る |
| AC3 | 利用者がロール R1 だけを持つ | 管理者が R1 の直接の割り当てを外した直後に `GET /api/me/work-role` | `roles` が空、`current` が `null` |

### ROLE-003 要求の本文は決めた項目だけを読む

- 各 API の本文は、その API の表に書いた項目だけを読みます。ほかの項目（ID・日時・作成者・組み込みの印・利用者 ID など）は黙って読み捨て、エラーにも反映にもしません（一括代入の防止）。
- 本文が JSON として読めないときは 400 `MALFORMED_REQUEST` です。整数の項目に整数でない値（文字列・小数など）が来たときも 400 です（`02-errors-security.md` の本文の読み取りの誤り）。
- 道の ID（`{roleId}`・`{groupId}`・`{userId}`）が整数でないときは 400（`02-errors-security.md` の型の誤り）。**0 以下の ID は「存在しない ID」として扱います**（404 か、各 API の決まりの `NO_CHANGE`）。

**AC**

| # | 操作 | 期待 |
|---|---|---|
| AC1 | `POST /api/admin/roles` に `{"name":"営業","roleId":999,"createdAt":"2000-01-01T00:00:00Z"}` | 201。`roleId` はサーバーが採番した値、`createdAt` は今の時刻 |
| AC2 | `POST /api/admin/roles` に `{"name":` （壊れた JSON） | 400、`code` が `MALFORMED_REQUEST` |
| AC3 | `GET /api/admin/roles/0` | 404、`code` が `ROLE_NOT_FOUND` |
| AC4 | `GET /api/admin/roles/abc` | 400 |

### ROLE-004 ロールとグループの名前

ロールの名前とグループの名前は同じ規則です（ロールどうし・グループどうしで別々に一意。ロールとグループの間では重なってよい）。

1. 前後から Unicode の White_Space の文字（U+0009〜U+000D・U+0020・U+0085・U+00A0・U+1680・U+2000〜U+200A・U+2028・U+2029・U+202F・U+205F・U+3000。全角の空白を含む）を取り除きます。内側の空白は取り除かず、まとめません。取り除いた値を保存します。
2. 取り除いた後が空、または White_Space と書式文字（一般の区分 Cf。例 U+200B）だけなら `REQUIRED`。
3. 取り除いた後のコードポイントの数が 64 を超えれば `TOO_LONG`（64 ちょうどは受け付ける）。
4. 制御文字（一般の区分 Cc。改行・タブを含む）か、U+2028・U+2029 を1つでも含めば `INVALID_CHARACTER`。
5. 誤りは 400 `VALIDATION_FAILED`、`fieldErrors` は `[{"field":"name","reason":<上の理由>}]` の1件です。判定は 2 → 3 → 4 の順で、最初に当たった理由だけを返します。`name` が無い・`null` も `REQUIRED` です。
6. 一意の判定の鍵は、取り除いた値を言語に依らない小文字化（Java の `toLowerCase(Locale.ROOT)` 相当）したものです。**大文字と小文字は区別せず、全角と半角は別の文字**として扱います。
7. 名前の変更で「今と同じ名前」とみなすのは、取り除いた値が今の名前と**文字どおり**一致するときだけです。大文字と小文字だけが違う名前への変更は受け付けます（自分自身とは重ならない）。

**AC**

| # | 入力の `name` | 期待 |
|---|---|---|
| AC1 | `"  営業部 "`（前後に半角と全角の空白） | 201、保存した名前は `営業部` |
| AC2 | `"a"` を 64 個つないだ文字列 | 201 |
| AC3 | `"a"` を 65 個つないだ文字列 | 400、`fieldErrors` が `[{"field":"name","reason":"TOO_LONG"}]` |
| AC4 | `"　"`（全角の空白だけ） | 400、`reason` が `REQUIRED` |
| AC5 | `"​"`（幅ゼロの空白だけ） | 400、`reason` が `REQUIRED` |
| AC6 | `"営業\n部"` | 400、`reason` が `INVALID_CHARACTER` |
| AC7 | `"a​b"` | 201（目に見える文字と一緒の Cf は受け付ける） |
| AC8 | 既に `Sales` がある状態で `"sales"` を作る | 409 `ROLE_NAME_DUPLICATE` |
| AC9 | 既に `Ｓａｌｅｓ`（全角）がある状態で `"Sales"` を作る | 201 |
| AC10 | 名前が `Sales` のロールを `"SALES"` に変える | 204、名前は `SALES` |
| AC11 | 名前が `Sales` のロールを `" Sales "` に変える | 409 `ROLE_NO_CHANGE` |

### ROLE-005 一覧のページ送り

ロールの一覧とグループの一覧は、同じページ送りです（利用者の一覧などと同じ。`04-users.md`）。

- 問い合わせの引数 `page`（1 から数える）。無ければ 1。
- `page` は 1〜9 桁の半角数字で、値が 1 以上のときだけ受け付けます。それ以外（空・`0`・負・小数・10 桁以上・数字以外を含む）は 400 `VALIDATION_FAILED`（`fieldErrors` なし）。
- 1ページは 20 件固定です。応答の `size` は常に 20。
- 並びは ID の昇順です。
- 全体の件数を超えるページは、200 で `items` が空です（`total` は全体の件数）。
- ロールとグループの件数の上限はアプリで設けません。

**AC**

| # | 前提 | 要求 | 期待 |
|---|---|---|---|
| AC1 | ロール 21 件 | `GET /api/admin/roles` | 200、`items` 20 件（ID の小さい順）、`page` 1、`size` 20、`total` 21 |
| AC2 | ロール 21 件 | `?page=2` | 200、`items` 1 件 |
| AC3 | ロール 21 件 | `?page=3` | 200、`items` 0 件、`total` 21 |
| AC4 | — | `?page=0`・`?page=-1`・`?page=1.5`・`?page=`・`?page=a`・`?page=1234567890` | どれも 400 `VALIDATION_FAILED` |
| AC5 | — | `?page=000000001` | 200、`page` 1 |

### ROLE-006 同時の操作

- ロールを変える操作（名前の変更・削除・権限の保存・設定を消す・割り当て・外し）は、最初にそのロールの行を排他します。グループを変える操作（名前の変更・削除・メンバーの追加と外し）と、グループへのロールの割り当て・外しは、グループの行も排他します（順はロール → グループ）。
- 行の排他の待ちの上限は 3 秒です。名前の一意の鍵・割り当ての主キー・メンバーの主キー・作業ロールの保存の主キーの待ちは DB の既定（H2 で約 2 秒）に任せます。上限を超えたら巻き戻し、ロールの側は 409 `ROLE_BUSY`、グループの行は 409 `GROUP_BUSY` で断ります。状態は変わらず、監査にも残しません。
- 同じ名前の作成・変更が重なったとき、後の側は、先の側の確定を見れば 409 `*_NAME_DUPLICATE`、先の側が確定しないまま鍵の待ちの上限を過ぎれば 409 `*_BUSY` です。
- 一意の制約の違反の文（鍵の値を含む）は、応答・ログ・監査に出しません。
- 作業ロールの切り替えは、ロール・グループの行を排他しません（ROLE-061）。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | 別の要求がロール R の行を排他したまま 3 秒を超えて保つ | R の名前の変更 | 409 `ROLE_BUSY`、R の名前は変わらない、監査の行は増えない |
| AC2 | 別の要求がグループ G の行を排他したまま 3 秒を超えて保つ | ロール R を G に割り当てる | 409 `GROUP_BUSY`、割り当ては無い、監査の行は増えない |
| AC3 | ロール R の削除と、R の利用者への割り当てが重なる | 両方 | どちらか一方だけが成功する（削除が先なら割り当ては 404 `ROLE_NOT_FOUND`、割り当てが先なら削除は 409 `ROLE_IN_USE`） |

### ROLE-007 監査の共通の決まり

- 監査に残すのは、**成功した変える操作**と、**業務の理由で断った変える操作**（404 と、各 API の表で「監査」に印を付けた 409）です。
- 残さないもの: 入力の誤り（400・413・415）、`ROLE_BUSY`・`GROUP_BUSY`、読み取り（一覧・詳細・木・自分の権限・メニュー・書き出し・確かめ）、今の保存と同じ作業ロールへの切り替え。
- 監査の行の共通の項目（日時・種類・結果・失敗の理由・接続元・User-Agent・トレース ID・操作した人）は `02-errors-security.md` のとおりです。この機能は、対象のロール・対象のグループ・対象の利用者（ID だけ）と、決めたキーだけの JSON の `detail` を足します（11 節）。
- 監査にメールアドレス・氏名・パスワード・トークン・ハッシュ値を入れません。利用者は ID だけで示します。
- 業務の拒否の監査は、操作を巻き戻した後に記録します（断った操作の書き込みは何も残らず、失敗の行だけが残ります）。

## 2. ロールの管理

ロールは、権限の設定の入れ物です。ロールそのものは名前だけを持ち、権限の設定（4・5 節）と割り当て（6 節）がロールに結び付きます。組み込みのロールはありません（初めは 0 件）。

### ROLE-010 ロールの API の一覧

すべて `ADMIN`（ROLE-001）。「監査」は 11 節の種類と、業務の拒否を残すかです。

| メソッドと道 | 要求 | 成功 | 失敗 | 監査 |
|---|---|---|---|---|
| `GET /api/admin/roles?page=` | — | 200 `RolePage` | 400 `VALIDATION_FAILED`（ROLE-005） | 残さない |
| `POST /api/admin/roles` | `{"name": string}` | 201 `Role` | 400 `VALIDATION_FAILED`（ROLE-004）・409 `ROLE_NAME_DUPLICATE`・409 `ROLE_BUSY` | `ROLE_CREATED`（重なりの拒否も残す） |
| `GET /api/admin/roles/{roleId}` | — | 200 `Role` | 404 `ROLE_NOT_FOUND` | 残さない |
| `PUT /api/admin/roles/{roleId}` | `{"name": string}` | 204（本文なし） | 400 `VALIDATION_FAILED`・404 `ROLE_NOT_FOUND`・409 `ROLE_NO_CHANGE`・409 `ROLE_NAME_DUPLICATE`・409 `ROLE_BUSY` | `ROLE_RENAMED`（404・`NO_CHANGE`・重なりの拒否も残す） |
| `DELETE /api/admin/roles/{roleId}` | — | 204 | 404 `ROLE_NOT_FOUND`・409 `ROLE_IN_USE`・409 `ROLE_BUSY` | `ROLE_DELETED`（404・`IN_USE` の拒否も残す） |

応答の型:

| 型 | 項目 |
|---|---|
| `RolePage` | `items: RoleRow[]`・`page: int`・`size: int`（常に 20）・`total: long` |
| `RoleRow` | `roleId: long`・`name: string`・`userCount: long`（利用者への**直接の**割り当ての数）・`groupCount: long`（割り当てたグループの数） |
| `Role` | `roleId: long`・`name: string`・`createdAt: Instant`・`updatedAt: Instant` |

- `userCount` はグループ経由で持つ利用者を数えません。
- 名前の変更の判定の順は、入力（ROLE-004）→ ロールの有無（404）→ 今と同じ名前（`ROLE_NO_CHANGE`）→ ほかのロールとの重なり（`ROLE_NAME_DUPLICATE`）です。

### ROLE-011 ロールの削除

- ロールの行を排他した後に、利用者への直接の割り当ての数とグループへの割り当ての数を数え、どちらかが 1 以上なら 409 `ROLE_IN_USE` で断ります。応答の本文（Problem Details）に、拡張の項目 `assignedUsers: int`・`assignedGroups: int` を載せます（`detail` の文ではなく項目で返す）。
- 割り当てが無ければ、そのロールの権限の設定、そのロールを指す作業ロールの保存（ROLE-060）、ロールそのものを、同じトランザクションで消します。
- 消したロールの ID は再び使いません（採番は増える一方）。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | R を利用者 2 人に直接、グループ 1 つに割り当て済み | `DELETE /api/admin/roles/{R}` | 409、`code` が `ROLE_IN_USE`、本文に `"assignedUsers":2,"assignedGroups":1`。R は残る。監査に `ROLE_DELETED`・失敗・理由 `ROLE_IN_USE` が1行 |
| AC2 | R は割り当て無し、権限の設定 3 行、利用者 U の作業ロールの保存が R | `DELETE` | 204。R・設定 3 行・U の保存が消える。U の次の `GET /api/me/work-role` の `current` は ROLE-060 の決め方の結果 |
| AC3 | R が無い | `DELETE` | 404 `ROLE_NOT_FOUND`。監査に失敗の行（`detail` なし） |

**AC（作成・変更・読み取り）**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC4 | ロール 0 件 | `POST {"name":"営業"}` | 201、本文に `roleId`・`name: "営業"`・`createdAt`・`updatedAt`。監査に `ROLE_CREATED`・成功・`detail` `{"name":"営業"}` |
| AC5 | `営業` がある | `POST {"name":"営業"}` | 409 `ROLE_NAME_DUPLICATE`、監査に `ROLE_CREATED`・失敗・理由 `ROLE_NAME_DUPLICATE` |
| AC6 | — | `POST {"name":""}` | 400、監査の行は増えない |
| AC7 | R（`営業`）がある | `PUT {"name":"営業部"}` | 204。`GET` で `name` が `営業部`、`updatedAt` が変わる。監査の `detail` は `{"before":"営業","after":"営業部"}` |
| AC8 | R（`営業`）と S（`経理`）がある | R を `PUT {"name":"経理"}` | 409 `ROLE_NAME_DUPLICATE`、監査の `detail` は `{"before":"営業","after":"経理"}` |
| AC9 | R に直接の割り当て 2 件、グループ G（メンバー 5 人）への割り当て 1 件 | `GET /api/admin/roles` の R の行 | `userCount` 2、`groupCount` 1 |

## 3. グループの管理

グループは、利用者の集まりです。グループにロールを割り当てると、そのメンバー全員がそのロールを持ちます（6 節）。グループは入れ子にしません。

### ROLE-020 グループの API の一覧

すべて `ADMIN`。

| メソッドと道 | 要求 | 成功 | 失敗 | 監査 |
|---|---|---|---|---|
| `GET /api/admin/groups?page=` | — | 200 `GroupPage` | 400 `VALIDATION_FAILED`（ROLE-005） | 残さない |
| `POST /api/admin/groups` | `{"name": string}` | 201 `Group` | 400 `VALIDATION_FAILED`（ROLE-004）・409 `GROUP_NAME_DUPLICATE`・409 `GROUP_BUSY` | `GROUP_CREATED`（重なりの拒否も残す） |
| `GET /api/admin/groups/{groupId}` | — | 200 `GroupDetail` | 404 `GROUP_NOT_FOUND` | 残さない |
| `PUT /api/admin/groups/{groupId}` | `{"name": string}` | 204 | 400・404 `GROUP_NOT_FOUND`・409 `GROUP_NO_CHANGE`（今と同じ名前）・409 `GROUP_NAME_DUPLICATE`・409 `GROUP_BUSY` | `GROUP_RENAMED`（404・`NO_CHANGE`・重なりも残す） |
| `DELETE /api/admin/groups/{groupId}` | — | 204 | 404 `GROUP_NOT_FOUND`・409 `GROUP_IN_USE`・409 `GROUP_BUSY` | `GROUP_DELETED`（404・`IN_USE` も残す） |
| `POST /api/admin/groups/{groupId}/members` | `{"userId": long}` | 204 | 400 `VALIDATION_FAILED`（`userId` が無い・`null` → `fieldErrors` `[{"field":"userId","reason":"REQUIRED"}]`）・404 `GROUP_NOT_FOUND`・404 `USER_NOT_FOUND`・409 `GROUP_NO_CHANGE`（すでにメンバー）・409 `GROUP_BUSY` | `GROUP_MEMBER_ADDED`（404・`NO_CHANGE` も残す） |
| `DELETE /api/admin/groups/{groupId}/members/{userId}` | — | 204 | 404 `GROUP_NOT_FOUND`・409 `GROUP_NO_CHANGE`（メンバーでない。存在しない利用者も同じ）・409 `GROUP_BUSY` | `GROUP_MEMBER_REMOVED`（404・`NO_CHANGE` も残す） |

応答の型:

| 型 | 項目 |
|---|---|
| `GroupPage` | `items: GroupRow[]`・`page: int`・`size: int`（20）・`total: long` |
| `GroupRow` | `groupId: long`・`name: string`・`memberCount: long`・`assignedRoleCount: int`（このグループに割り当てたロールの数） |
| `Group` | `groupId: long`・`name: string`・`createdAt: Instant`・`updatedAt: Instant` |
| `GroupDetail` | `groupId: long`・`name: string`・`members: GroupMember[]`（足した日時の順、同じなら利用者 ID の順。全件でページ送りなし） |
| `GroupMember` | `userId: long`・`displayName: string`・`email: string`・`suspended: boolean` |

- `GroupDetail` は名前の変更の日時を返しません（作成の応答 `Group` だけが日時を持つ）。

### ROLE-021 メンバー

- メンバーに足せるのは、登録を終えた利用者（利用者 ID を持つ人）だけです。招待中で登録の済んでいない人は利用者 ID を持たないため足せません（404 `USER_NOT_FOUND`）。
- 利用停止中の利用者も足せます。
- 判定の順は、グループの有無（404 `GROUP_NOT_FOUND`）→ 利用者の有無（404 `USER_NOT_FOUND`）→ すでにメンバーか（409 `GROUP_NO_CHANGE`）です。
- 外すときは、グループの有無 → メンバーか、の順で、メンバーでなければ（存在しない利用者 ID・0 以下の ID を含む）409 `GROUP_NO_CHANGE` です。
- メンバーを外すと、そのグループ経由のロールは次の要求から無くなります（作業ロールの扱いは ROLE-060）。

### ROLE-022 グループの削除

- メンバーかロールの割り当てが1つでも残るグループは消せません。409 `GROUP_IN_USE` で、応答の本文に拡張の項目 `members: int`（残りのメンバーの数）・`assignedRoles: int`（残りのロールの割り当ての数）を載せます。
- メンバーも割り当ても無いグループは行ごと消えます。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | グループ G（メンバー 0・割り当て 0） | `DELETE /api/admin/groups/{G}` | 204、`GET` で 404 |
| AC2 | G のメンバー 2・割り当て 1 | `DELETE` | 409 `GROUP_IN_USE`、本文に `"members":2,"assignedRoles":1`、監査に `GROUP_DELETED`・失敗・理由 `GROUP_IN_USE`・`detail` `{"name":…,"members":2,"assignedRoles":1}` |
| AC3 | 利用停止中の利用者 U | `POST /api/admin/groups/{G}/members {"userId":U}` | 204、`GET` の `members` に U（`suspended: true`） |
| AC4 | U は G のメンバー | 同じ `POST` をもう1回 | 409 `GROUP_NO_CHANGE` |
| AC5 | 利用者 ID 999 が無い | `POST … {"userId":999}` | 404 `USER_NOT_FOUND`、監査に `GROUP_MEMBER_ADDED`・失敗・理由 `USER_NOT_FOUND`・対象の利用者 999 |
| AC6 | — | `POST … {}` | 400、`fieldErrors` が `[{"field":"userId","reason":"REQUIRED"}]`、監査なし |
| AC7 | G が無い、利用者 999 も無い | `POST /api/admin/groups/{G}/members {"userId":999}` | 404 `GROUP_NOT_FOUND`（グループを先に判定） |
| AC8 | U は G のメンバーでない | `DELETE /api/admin/groups/{G}/members/{U}` | 409 `GROUP_NO_CHANGE` |
| AC9 | G に U・V の順で足した | `GET /api/admin/groups/{G}` | `members` が U、V の順 |

## 4. 権限のモデル

### ROLE-030 対象の階層

権限の設定の対象は、適用中の DSL（`06-dsl.md`）の名前で決まる3つの階層です。

| 階層 | 対象の組 | 持てる値 |
|---|---|---|
| スキーマ | `(schemaName)` | 主権限 `main`・補助の権限 `create`・`delete` |
| テーブル | `(schemaName, tableName)` | 主権限 `main`・補助の権限 `create`・`delete` |
| カラム | `(schemaName, tableName, columnName)` | 主権限 `main` だけ |

- ビューも、DSL ではテーブルの1つとして扱い、テーブルの階層に当たります。
- 名前は DSL の物理名を**大文字と小文字を区別して完全一致**で照らします。
- 設定を受け付ける名前は、空でなく、1〜128 コードポイントで、制御文字（Cc と U+2028・U+2029）を含まないものです（保存・消す・受け渡しで使う。読み取りの引数には長さの上限を当てない。ROLE-042）。
- 設定はロールごとに、対象1つにつき1行です。行は「明示の設定」で、無い行・すべての値が `null` の行は「設定なし」です。

### ROLE-031 主権限と補助の権限の値

| 値 | 意味 |
|---|---|
| `main = NONE` | 見られない |
| `main = READ` | 見られる・直せない |
| `main = FULL` | 見られる・直せる |
| `create = true` | 行を作れる（テーブルの階層の実効の値で判定） |
| `delete = true` | 行を消せる（テーブルの階層の実効の値で判定） |
| `null`（どれも） | 設定なし（上の階層から受け継ぐ） |

- `main` の文字列は大文字の `NONE`・`READ`・`FULL` だけを受け付けます（`read` などは誤り）。
- 業務データの API がこれらの値をどう使うか（一覧・詳細・作成・更新・削除の可否）は `07-business-data.md` の決まりです。

### ROLE-032 継承（1つのロールの中での実効の値）

1つのロールの明示の設定から、対象の**実効の値**を次の式で求めます（`??` は「左が設定なしなら右」）。

- 主権限: `column.main ?? table.main ?? schema.main ?? NONE`
- 補助の権限（`create`・`delete` を別々に）: `table.x ?? schema.x ?? false`。カラムの補助の権限は、そのテーブルの実効の値です。
- 下の階層の明示の値は、上の階層の値より優先します（`NONE` も明示の値として上を上書きします）。
- 求める対象より下の階層の値は使いません（スキーマの実効の値に、そのテーブルの設定は効かない）。
- 主権限・`create`・`delete` ごとに、値を決めた階層を**継承の元**として返します: 対象自身の明示なら `EXPLICIT`、上ならその階層の `TABLE`・`SCHEMA`、どこにも設定が無ければ `DEFAULT`。

**AC（例。スキーマ S・テーブル T・カラム C）**

| # | S の明示 | T の明示 | C の明示 | 求める対象 | 実効（main / create / delete） | 継承の元（main） |
|---|---|---|---|---|---|---|
| AC1 | なし | なし | なし | `S.T.C` | `NONE` / false / false | `DEFAULT` |
| AC2 | `READ`, create true | なし | なし | `S.T` | `READ` / true / false | `SCHEMA` |
| AC3 | `READ` | `FULL` | なし | `S.T.C` | `FULL` / false / false | `TABLE` |
| AC4 | `FULL` | なし | `NONE` | `S.T.C` | `NONE` / false / false | `EXPLICIT` |
| AC5 | `FULL`, delete true | delete false | なし | `S.T` | `FULL` / false / false | `SCHEMA`（delete の元は `EXPLICIT`） |
| AC6 | なし | `READ` | なし | `S` | `NONE` / false / false | `DEFAULT`（下の値は使わない） |
| AC7 | `NONE` | `READ` | なし | `S.T.C` | `READ` / false / false | `TABLE` |

### ROLE-033 複数のロールの合成（合成しない）

利用者は複数のロールを持てます（直接の割り当てと、メンバーであるグループへの割り当ての和。6 節）。しかし、**実効の権限は、その要求の時点の有効な作業ロール（ROLE-060）1つの設定だけで決めます**。

- ほかのロールの設定を足し合わせません（和も積も取りません）。
- 管理者の印は権限に効きません（管理者でも、作業ロールの設定どおりです）。
- 作業ロールが無い利用者（ロールを1つも持たない）は、すべての対象が `NONE`・`create` false・`delete` false です。
- 適用済みの DSL が無いとき、または対象が今の DSL に無いときは、その対象は `NONE`・不可です（今の DSL に無い対象の設定は残っていても使いません）。

**AC（例。ロール R1: `S` に `READ`、ロール R2: `S` に `FULL`・`S.T.C` に `NONE`）**

| # | 持つロール | 作業ロール | 求める対象 | 実効の main |
|---|---|---|---|---|
| AC1 | R1・R2 | R1 | `S.T` | `READ`（R2 の `FULL` を足さない） |
| AC2 | R1・R2 | R2 | `S.T` | `FULL` |
| AC3 | R1・R2 | R2 | `S.T.C` | `NONE`（R1 の `READ` で補わない） |
| AC4 | R1・R2 | R1 | `S.T.C` | `READ` |
| AC5 | なし（管理者） | なし | `S.T` | `NONE` |
| AC6 | R2、DSL に `S.T.C` が無くなった | R2 | `S.T.C` | `NONE` |

### ROLE-034 業務データへの効き方（規則）

実効の権限は、業務のメニュー（9 節）と業務データの API（`07-business-data.md`）で、要求ごとに次のとおり使います（実施の細部は 07）。

- テーブルの階層の実効の main が `NONE` のテーブルは、業務のメニューに出ず、業務データの API も使えません。
- **カラムの階層の実効の main が `NONE` のカラムは、業務データの API の応答（定義・一覧・詳細・参照の候補などのすべて）に含めません。** 画面で列を隠すことを代わりにしません。
- カラムの実効の main が `READ` のカラムは、見られるが値を変えられません。`FULL` のカラムは変えられます。
- 行の作成・削除の可否は、そのテーブルの実効の `create`・`delete` で決めます。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | 作業ロールで `S.T` が `READ`、`S.T.SECRET` が `NONE` | 業務データの一覧・詳細の API（07） | 応答のどこにも `SECRET` の列の名前と値が無い |
| AC2 | 作業ロールで `S.T` が `NONE` | 業務データの API で `S.T` を読む（07） | 403、`code` が `ACCESS_DENIED`（細部は 07） |

## 5. ロールの権限の設定

### ROLE-040 権限の設定の API の一覧

すべて `ADMIN`。道の頭は `/api/admin/roles/{roleId}/permissions` です。

| メソッドと道 | 要求 | 成功 | 失敗 | 監査 |
|---|---|---|---|---|
| `GET …/schemas` | — | 200 `PermissionNodes`（スキーマの節） | 404 `ROLE_NOT_FOUND`・409 `DSL_NOT_APPLIED` | 残さない |
| `GET …/tables?schema=` | 問い合わせ `schema` | 200 `PermissionNodes`（そのスキーマの下のテーブルの節） | 400 `VALIDATION_FAILED`（`schema` が無い・空 → `fieldErrors` `[{"field":"schema","reason":"REQUIRED"}]`）・404・409 `DSL_NOT_APPLIED` | 残さない |
| `GET …/columns?schema=&table=` | 問い合わせ `schema`・`table` | 200 `PermissionNodes`（そのテーブルの下のカラムの節） | 400（`schema`・`table` が無い・空。`schema` を先に判定）・404・409 `DSL_NOT_APPLIED` | 残さない |
| `PUT …` | `PermissionSave` | 204 | 400 `VALIDATION_FAILED`（ROLE-043）・404 `ROLE_NOT_FOUND`・409 `DSL_NOT_APPLIED`・409 `PERMISSION_TARGET_NOT_IN_DSL`・409 `ROLE_NO_CHANGE`・409 `ROLE_BUSY` | `ROLE_PERMISSION_CHANGED`（404・409 の拒否も残す。`BUSY` を除く） |
| `POST …/clear` | `PermissionClear` | 204 | 400 `VALIDATION_FAILED`（ROLE-044）・404 `ROLE_NOT_FOUND`・409 `ROLE_NO_CHANGE`・409 `ROLE_BUSY` | `ROLE_PERMISSION_CHANGED`（404・`NO_CHANGE` も残す） |

- 読み取りの判定の順は、ロールの有無（404）→ 適用済みの DSL の有無（409 `DSL_NOT_APPLIED`）です。
- ロールの作成・名前の変更・削除と `…/clear` は、適用済みの DSL が無くても行えます。

### ROLE-041 木の節の形

`PermissionNodes` は `{"items": PermissionNode[]}` です。

| 項目 | 型 | 内容 |
|---|---|---|
| `schemaName` | string | スキーマの物理名 |
| `tableName` | string\|null | テーブルの物理名（スキーマの節は `null`） |
| `columnName` | string\|null | カラムの物理名（スキーマ・テーブルの節は `null`） |
| `displayName` | string | DSL の表示名を要求の `Accept-Language` で選んだ文字列（日本語か英語。ROLE-045）。今の DSL に無い節は物理名 |
| `explicit` | `{main: "NONE"\|"READ"\|"FULL"\|null, create: boolean\|null, delete: boolean\|null}` | 明示の設定（設定なしは `null`。カラムの `create`・`delete` は常に `null`） |
| `effective` | `{main: "NONE"\|"READ"\|"FULL", create: boolean, delete: boolean}` | 実効の値（ROLE-032） |
| `inheritedFrom` | `"EXPLICIT"\|"TABLE"\|"SCHEMA"\|"DEFAULT"` | 主権限の継承の元 |
| `inMenu` | boolean | テーブルの節で、実効の main が `NONE` でないとき真（業務のメニューに出うる）。スキーマ・カラムの節は常に偽 |
| `inCurrentDsl` | boolean | 今の DSL にある節なら真 |
| `hasChildren` | boolean | 下の階層の節があるか（DSL にテーブル・カラムがある、または下の階層に設定の行が残る）。カラムの節は常に偽 |

並びと中身:

1. 今の DSL にある節を DSL の書いた順に並べます。
2. その後に、**今の DSL に無いが設定の行が残る節**を、名前のコードポイントの順に並べます（`inCurrentDsl: false`）。
3. 今の DSL に無い節の `effective` は `NONE`・false・false、`inheritedFrom` は `DEFAULT`、`inMenu` は偽です（ROLE-033）。`explicit` は残っている値です。
4. テーブルの節の実効の値はスキーマの明示の値を、カラムの節の実効の値はスキーマとテーブルの明示の値を受け継いで求めます（ROLE-032）。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | DSL にスキーマ `B`・`A` の順、R の設定は `A` に `READ`、DSL に無い `Z`・`OLD` に `FULL` | `GET …/schemas` | `items` が `B`・`A`・`OLD`・`Z` の順。`A` は `explicit.main` `READ`・`inheritedFrom` `EXPLICIT`。`OLD`・`Z` は `inCurrentDsl` false・`effective.main` `NONE`・`displayName` が物理名 |
| AC2 | `Accept-Language: en-US`、DSL の表示名 `{ja:"販売", en:"Sales"}` | `GET …/schemas` | `displayName` が `Sales` |
| AC3 | ヘッダー無し | 同上 | `displayName` が `販売` |
| AC4 | R の設定は `S` に `READ` だけ | `GET …/tables?schema=S` の `T` | `explicit.main` `null`・`effective.main` `READ`・`inheritedFrom` `SCHEMA`・`inMenu` true |
| AC5 | 適用済みの DSL が無い | `GET …/schemas` | 409 `DSL_NOT_APPLIED` |
| AC6 | — | `GET …/tables` （`schema` 無し）・`?schema=` | 400、`fieldErrors` の `field` が `schema` |
| AC7 | DSL に無いスキーマ `X` を指定、設定も無い | `GET …/tables?schema=X` | 200、`items` が空 |

### ROLE-042 木の読み取りの引数

- スキーマ名・テーブル名は道ではなく問い合わせの引数で受けます（名前に `/` などがあっても扱えるように）。
- 無い・空の引数は 400 です。**長さでは拒否しません**（129 コードポイント以上でも 200 で、当たる節が無ければ空）。

### ROLE-043 権限の保存（`PUT …/permissions`）

要求 `PermissionSave`:

```json
{
  "scope": {"schemaName": "SALES", "tableName": "ORDERS"},
  "entries": [
    {"schemaName": "SALES", "tableName": "ORDERS", "columnName": null, "main": "READ", "create": true, "delete": null},
    {"schemaName": "SALES", "tableName": "ORDERS", "columnName": "PRICE", "main": "NONE"}
  ]
}
```

- `scope` は保存の範囲です。スキーマ（`tableName` が `null`）かテーブルで、カラムは指定できません。スキーマの範囲ではそのスキーマの節だけ、テーブルの範囲ではそのテーブルの節とその下のカラムの節だけを `entries` に入れられます（画面の1つの表の分）。
- `entries` の各行は対象1つの**保存後の明示の値**です。`main`・`create`・`delete` の `null`（または省略）は「設定なし」です。3つとも `null` の行は、その対象の明示の設定を消します。
- **差分の保存**です。`entries` に載せた対象だけを置き換え、載せない対象（範囲の中でも）は変えません。今の値と同じ行は書きません。

入力の判定（400 `VALIDATION_FAILED`。`fieldErrors` の1件、最初に当たったもの。入れた値は返さない）:

| 順 | 条件 | `field` | `reason` |
|---|---|---|---|
| 1 | `scope` が無い | `scope` | `REQUIRED` |
| 2 | `scope.columnName` がある | `scope.columnName` | `INVALID_VALUE` |
| 3 | `scope.schemaName` が無い・空 / 128 超 / 制御文字 | `scope.schemaName` | `REQUIRED` / `TOO_LONG` / `INVALID_CHARACTER` |
| 4 | `scope.tableName` が空文字 / 128 超 / 制御文字 | `scope.tableName` | `INVALID_VALUE` / `TOO_LONG` / `INVALID_CHARACTER` |
| 5 | `entries` が無い・空 | `entries` | `REQUIRED` |
| 6 | `entries[i]` が `null` | `entries[i]` | `REQUIRED` |
| 7 | 名前の誤り（3・4 と同じ規則。`columnName` は `tableName` が無いと `INVALID_VALUE`） | `entries[i].schemaName` など | 同上 |
| 8 | `main` が `NONE`・`READ`・`FULL`・`null` 以外 | `entries[i].main` | `INVALID_VALUE` |
| 9 | カラムの行に `create` か `delete` がある | `entries[i].create`（`create` があれば）／`entries[i].delete` | `INVALID_VALUE` |
| 10 | 範囲の外の対象、または同じ対象が2回 | `entries[i]` | `INVALID_VALUE` |

業務の判定（入力が正しいとき。ロールの行を排他してから、この順）:

1. ロールが無い → 404 `ROLE_NOT_FOUND`。
2. 適用済みの DSL が無い → 409 `DSL_NOT_APPLIED`。
3. 値を1つ以上持つ行の対象が今の DSL に無い → 409 `PERMISSION_TARGET_NOT_IN_DSL`。**1行でも当たれば全体を断り、何も保存しません。** （3つとも `null` の行は、今の DSL に無い対象でも受け付けます。）
4. 今の値と違う行が1つも無い → 409 `ROLE_NO_CHANGE`。
5. 違う行だけを書き、204。監査の `detail` に、変わった対象ごとの前後の値を全件残します（11 節）。

**AC**

| # | 前提 | 要求 | 期待 |
|---|---|---|---|
| AC1 | R の `S.T` は設定なし | scope `S.T`、entries `[{S,T,null,"READ",true,null}]` | 204。`GET …/tables?schema=S` の `T` は `explicit` `{READ,true,null}`。監査の `detail.changes` に1件（before すべて `null`、after `{READ,true,null}`） |
| AC2 | AC1 の後 | 同じ要求 | 409 `ROLE_NO_CHANGE`、監査に失敗の行 |
| AC3 | R の `S.T` が `READ` | entries `[{S,T,null,null,null,null}]` | 204、`T` の `explicit` がすべて `null` |
| AC4 | — | scope `S`（スキーマ）、entries に `S.T` | 400、`field` `entries[0]`、`reason` `INVALID_VALUE` |
| AC5 | — | scope `S.T`、entries に `S.T2.C` | 400、`field` `entries[0]` |
| AC6 | — | entries `[{S,T,C,"READ",true,null}]` | 400、`field` `entries[0].create` |
| AC7 | — | entries `[{S,T,null,"read",…}]` | 400、`field` `entries[0].main` |
| AC8 | — | entries に同じ `S.T` を2行 | 400、`field` `entries[1]` |
| AC9 | — | `schemaName` が 128 コードポイント | 受け付ける（業務の判定へ進む） |
| AC10 | — | `schemaName` が 129 コードポイント | 400、`reason` `TOO_LONG` |
| AC11 | DSL に `S.T.C` はあるが `S.T.X` は無い | scope `S.T`、entries `[{S,T,C,"NONE"},{S,T,X,"READ"}]` | 409 `PERMISSION_TARGET_NOT_IN_DSL`、`C` も保存されない |
| AC12 | 適用済みの DSL が無い | 正しい要求 | 409 `DSL_NOT_APPLIED`、監査に失敗の行 |
| AC13 | ロールが無い | 正しい要求 | 404 `ROLE_NOT_FOUND` |
| AC14 | — | `scope` に `columnName` | 400、`field` `scope.columnName` |

### ROLE-044 今の DSL に無い設定を消す（`POST …/clear`）

要求 `PermissionClear`: `{"targets": [{"schemaName": string, "tableName": string|null, "columnName": string|null}, …]}`

- 指定した対象の明示の設定（行）を消します。**今の DSL に無い対象だけ**を消せます（DSL の適用で消えたスキーマ・テーブル・カラムの設定の掃除）。
- 入力の判定（400 `VALIDATION_FAILED`）: `targets` が無い・空 → `targets`・`REQUIRED`。`targets[i]` が `null` → `REQUIRED`。名前の誤りは ROLE-043 の 3・4・7 と同じ（`field` は `targets[i].schemaName` など）。同じ対象が2回 → `targets[i]`・`INVALID_VALUE`。適用済みの DSL があり、その DSL にある対象を指した → `targets[i]`・`INVALID_VALUE`。
- 業務の判定（ロールの行を排他してから）: ロールが無い → 404。指定した対象に消す行が1つも無い → 409 `ROLE_NO_CHANGE`。それ以外は、行のある対象だけを消して 204（行の無い対象は黙って飛ばす）。
- 適用済みの DSL が無いときは、どの対象も「今の DSL に無い」とみなして受け付けます。

**AC**

| # | 前提 | 要求 | 期待 |
|---|---|---|---|
| AC1 | R に DSL に無い `OLD` の設定、`OLD2` は設定なし | `targets` `[OLD, OLD2]` | 204、`OLD` の行が消える。監査の `detail.changes` は `OLD` の1件（after すべて `null`） |
| AC2 | AC1 の後 | `targets` `[OLD]` | 409 `ROLE_NO_CHANGE` |
| AC3 | DSL に `S` がある | `targets` `[S]` | 400、`field` `targets[0]`、`reason` `INVALID_VALUE` |
| AC4 | 適用済みの DSL が無い、R に `S` の設定 | `targets` `[S]` | 204 |

### ROLE-045 表示名の言語

木の節の `displayName`（ROLE-041・ROLE-071）は、要求の `Accept-Language` で選びます。

- 言語の範囲を q 値の大きい順に並べ（q=0 は除く。同じ q 値なら書いた順）、先頭の言語の部分（`ja-JP` なら `ja`）が最初に `ja` か `en` に当たったものを使います。
- ヘッダーが無い・形が正しくない・どれにも当たらないときは日本語です。

| `Accept-Language` | 選ぶ言語 |
|---|---|
| （無し） | 日本語 |
| `en-US,en;q=0.9` | 英語 |
| `fr-FR, en;q=0.5, ja;q=0.8` | 日本語 |
| `en;q=0` | 日本語 |
| `de` | 日本語 |

## 6. ロールの割り当てと参照

### ROLE-050 利用者が持つロール

利用者が持つロールは、次の2つの和（重なりなし）です。

1. 利用者への**直接の割り当て**。
2. 利用者がメンバーであるグループへの割り当て（**グループ経由**）。

- 同じロールを直接とグループ経由の両方で持つことができ、その場合は両方を出どころとして示します。
- 利用停止中の利用者にも割り当てられます（停止中は API そのものを使えない。`03-auth.md`）。
- 割り当てる管理者自身が持つ権限では縛りません（管理者は作業ロールに関わらず、どのロールでも割り当てられる）。

### ROLE-051 割り当ての API の一覧

すべて `ADMIN`。

| メソッドと道 | 要求 | 成功 | 失敗 | 監査 |
|---|---|---|---|---|
| `GET /api/admin/roles/{roleId}/assignments` | — | 200 `RoleAssignments` | 404 `ROLE_NOT_FOUND` | 残さない |
| `POST /api/admin/roles/{roleId}/assignments` | `{"userId": long}` か `{"groupId": long}`（ちょうど一方） | 204 | 400 `VALIDATION_FAILED`・404 `ROLE_NOT_FOUND`・404 `USER_NOT_FOUND`・404 `GROUP_NOT_FOUND`・409 `ROLE_NO_CHANGE`（割り当て済み）・409 `ROLE_BUSY`・409 `GROUP_BUSY` | `ROLE_ASSIGNED`（404・`NO_CHANGE` も残す） |
| `DELETE /api/admin/roles/{roleId}/assignments/users/{userId}` | — | 204 | 404 `ROLE_NOT_FOUND`・409 `ROLE_NO_CHANGE`（割り当てが無い。存在しない利用者も同じ）・409 `ROLE_BUSY` | `ROLE_UNASSIGNED`（404・`NO_CHANGE` も残す） |
| `DELETE /api/admin/roles/{roleId}/assignments/groups/{groupId}` | — | 204 | 404 `ROLE_NOT_FOUND`・409 `ROLE_NO_CHANGE`（割り当てが無い。存在しないグループも同じ）・409 `ROLE_BUSY`・409 `GROUP_BUSY` | `ROLE_UNASSIGNED`（404・`NO_CHANGE` も残す） |
| `GET /api/admin/groups/{groupId}/roles` | — | 200 `RoleRef[]`（本文は JSON の配列。ロールの ID の順） | 404 `GROUP_NOT_FOUND` | 残さない |
| `GET /api/admin/users/{userId}/roles` | — | 200 `UserRole[]`（本文は JSON の配列。ロールの ID の順） | 404 `USER_NOT_FOUND`（招待中で登録の済んでいない人を含む） | 残さない |

型:

| 型 | 項目 |
|---|---|
| `RoleAssignments` | `users: AssignedUser[]`（このロールを直接かグループ経由で持つ利用者。利用者 ID の順）・`groups: AssignedGroup[]`（このロールを割り当てたグループ。グループの ID の順） |
| `AssignedUser` | `userId: long`・`displayName: string`・`email: string`・`suspended: boolean`・`sources: RoleSource[]` |
| `AssignedGroup` | `groupId: long`・`name: string` |
| `RoleSource` | `type: "DIRECT"\|"GROUP"`・`groupId: long\|null`・`name: string\|null`（`GROUP` のときのグループの ID と名前。`DIRECT` では両方 `null`） |
| `RoleRef` | `roleId: long`・`name: string` |
| `UserRole` | `roleId: long`・`name: string`・`sources: RoleSource[]` |

- `sources` は、`DIRECT` を先に、`GROUP` をグループの ID の順に並べます。1件以上です。

### ROLE-052 割り当ての入力と判定の順

- 本文の `userId` と `groupId` は、ちょうど一方だけを受けます。両方とも無い（`null`）→ 400、`fieldErrors` `[{"field":"userId","reason":"REQUIRED"}]`。両方ある → 400、`[{"field":"groupId","reason":"INVALID_VALUE"}]`。
- 利用者への割り当ての判定の順: ロールの行の排他 → ロールの有無（404 `ROLE_NOT_FOUND`）→ 利用者の有無（404 `USER_NOT_FOUND`。招待中の人・0 以下の ID を含む）→ 割り当て済み（409 `ROLE_NO_CHANGE`）→ 書く。
- グループへの割り当ての判定の順: ロールの行の排他 → ロールの有無 → グループの行の排他（上限切れは 409 `GROUP_BUSY`）→ グループの有無（404 `GROUP_NOT_FOUND`）→ 割り当て済み → 書く。
- 外すときは、ロールの有無 → 組の行の有無（無ければ 409 `ROLE_NO_CHANGE`）の順です。外しても、利用者の作業ロールの保存は書き換えません（ROLE-060）。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | ロール R、利用者 U | `POST …/assignments {"userId":U}` | 204。`GET /api/admin/users/{U}/roles` が `[{"roleId":R,"name":…,"sources":[{"type":"DIRECT","groupId":null,"name":null}]}]`。監査に `ROLE_ASSIGNED`・成功・対象のロール R・対象の利用者 U・`detail` `{"roleName":…,"groupName":null}` |
| AC2 | AC1 の後 | 同じ要求 | 409 `ROLE_NO_CHANGE`、監査に失敗の行 |
| AC3 | — | 本文 `{}` | 400、`field` `userId`・`reason` `REQUIRED`、監査なし |
| AC4 | — | 本文 `{"userId":1,"groupId":2}` | 400、`field` `groupId`・`reason` `INVALID_VALUE` |
| AC5 | 利用者 999 が無い | `{"userId":999}` | 404 `USER_NOT_FOUND`、監査に失敗の行（対象の利用者 999） |
| AC6 | グループ G（メンバー U・V）、U には R を直接も割り当て済み | `POST {"groupId":G}` の後に `GET /api/admin/roles/{R}/assignments` | `users` が U（`sources` が `DIRECT`・`GROUP G`）と V（`GROUP G`）、`groups` が G |
| AC7 | R を U に割り当てていない | `DELETE …/assignments/users/{U}` | 409 `ROLE_NO_CHANGE` |
| AC8 | R が無い | `DELETE …/assignments/groups/1` | 404 `ROLE_NOT_FOUND` |
| AC9 | グループ 999 が無い | `DELETE /api/admin/roles/{R}/assignments/groups/999` | 409 `ROLE_NO_CHANGE` |
| AC10 | G に R1・R3 を割り当て | `GET /api/admin/groups/{G}/roles` | `[{"roleId":R1,…},{"roleId":R3,…}]`（R1 < R3） |
| AC11 | 招待中で登録の済んでいない人 | `GET /api/admin/users/{id}/roles` | 404 `USER_NOT_FOUND` |
| AC12 | U はロールを持たない | `GET /api/admin/users/{U}/roles` | 200 `[]` |

## 7. 作業ロール

### ROLE-060 有効な作業ロールの決め方

利用者は、持つロール（ROLE-050）のうち1つを**作業ロール**として使います。実効の権限はこの1つだけで決まります（ROLE-033）。

- 利用者ごとに「作業ロールの保存」（選んだロールの ID）を0か1件持ちます。保存を書くのは `PUT /api/me/work-role` だけです。
- 要求ごとに、次の順で**有効な作業ロール**を決めます。
  1. 持つロールが無い → 作業ロールは無し。
  2. 保存があり、そのロールを今も持つ → 保存のロール。
  3. それ以外（保存が無い・保存のロールを今は持たない）→ 持つロールのうち **ID の最も小さいロール**（自動で選ばれる）。
- 3 の読み替えでは保存を書き換えません。そのため、割り当てが外れて読み替えた後に同じロールが再び割り当てられると、保存のロールに戻ります。
- ロールを消すと、そのロールを指す保存も同じトランザクションで消えます（ROLE-011）。

**AC**

| # | 持つロール | 保存 | 有効な作業ロール |
|---|---|---|---|
| AC1 | なし | なし | なし（`current: null`） |
| AC2 | 5・3・8 | なし | 3 |
| AC3 | 5・3・8 | 8 | 8 |
| AC4 | 5・3（8 の割り当てが外れた） | 8 | 3（保存は 8 のまま） |
| AC5 | AC4 の後に 8 を再び割り当て | 8 | 8 |
| AC6 | 3（グループ経由だけ） | なし | 3 |

### ROLE-061 作業ロールの API

どちらも `AUTHENTICATED`。主体は認証の文脈だけから読みます（ROLE-001）。

| メソッドと道 | 要求 | 成功 | 失敗 | 監査 |
|---|---|---|---|---|
| `GET /api/me/work-role` | — | 200 `{"roles": RoleRef[], "current": RoleRef\|null}` | 401 | 残さない |
| `PUT /api/me/work-role` | `{"roleId": long}` | 204 | 400 `VALIDATION_FAILED`（`roleId` が無い・`null` → `[{"field":"roleId","reason":"REQUIRED"}]`）・409 `ROLE_NOT_ASSIGNED`・409 `ROLE_BUSY` | `WORK_ROLE_SWITCHED`（`NOT_ASSIGNED` の拒否も残す） |

- `roles` は選べる候補で、持つロール（直接とグループ経由の和、重なりなし）をロールの ID の順に並べます。`current` は ROLE-060 の結果です。
- `PUT` の判定の順: 持つロールに `roleId` が無い（存在しないロール・0 以下を含む）→ 409 `ROLE_NOT_ASSIGNED`。保存がすでに `roleId` → 何も書かずに 204（監査に残さない）。それ以外 → 保存を書き（無ければ作り）204。
- 保存とは違うが、読み替えで有効になっているロールを明示で選んだときも、保存を書いて監査に残します（`detail` の `fromRoleId` と選んだロールが同じになり、`storedBeforeRoleId` で書く前の保存が分かる）。
- 切り替えはロール・グループの行を排他せず、保存の1行を書くだけです。同じ利用者の初めての切り替えが重なると、後の側が 409 `ROLE_BUSY` になりえます。
- 切り替えの効果: 次の要求から、業務のメニュー（9 節）・自分の権限（8 節）・業務データの API（07）が新しい作業ロールの設定で判定されます。ログインのやり直しやトークンの取り直しは要りません。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | U はロール 3・5 を持ち、保存なし | `GET /api/me/work-role` | `{"roles":[{"roleId":3,…},{"roleId":5,…}],"current":{"roleId":3,…}}` |
| AC2 | AC1 の続き | `PUT {"roleId":5}` | 204。次の `GET` の `current` が 5。監査に `WORK_ROLE_SWITCHED`・成功・操作した人 U・対象の利用者 U・対象のロール 5・`detail` `{"fromRoleId":3,"fromRoleName":…,"toRoleName":…,"storedBeforeRoleId":null}` |
| AC3 | AC2 の後 | `PUT {"roleId":5}` | 204、監査の行は増えない |
| AC4 | U はロール 7 を持たない（7 は存在する） | `PUT {"roleId":7}` | 409 `ROLE_NOT_ASSIGNED`、監査に失敗の行（理由 `ROLE_NOT_ASSIGNED`、`detail` なし） |
| AC5 | ロール 999 は無い | `PUT {"roleId":999}` | 409 `ROLE_NOT_ASSIGNED` |
| AC6 | — | `PUT {}` | 400、`field` `roleId`、監査なし |
| AC7 | U の作業ロール 3 で `S.T` が `READ`、5 で `NONE` | `PUT {"roleId":5}` の直後に `GET /api/me/navigation` | `S.T` を指す項目が無い |
| AC8 | U はロールを持たない | `GET /api/me/work-role` | `{"roles":[],"current":null}` |

## 8. 自分の権限

### ROLE-070 自分の権限の API

ログインした利用者が、今の作業ロールでの実効の権限を読み取りで見る API です。すべて `AUTHENTICATED`、監査に残しません。

| メソッドと道 | 要求 | 成功 | 失敗 |
|---|---|---|---|
| `GET /api/me/permissions/schemas` | — | 200 `MyPermissionNodes`（スキーマの節） | 401 |
| `GET /api/me/permissions/tables?schema=` | 問い合わせ `schema` | 200 `MyPermissionNodes`（そのスキーマの下のテーブルの節） | 400 `VALIDATION_FAILED`（`schema` が無い・空）・401 |
| `GET /api/me/permissions/columns?schema=&table=` | 問い合わせ `schema`・`table` | 200 `MyPermissionNodes`（そのテーブルの下のカラムの節） | 400（`schema`・`table` が無い・空。`schema` を先に判定）・401 |

### ROLE-071 自分の権限の節の形

`MyPermissionNodes` は `{"workRole": RoleRef|null, "items": MyPermissionNode[]}` です。

| 項目 | 型 | 内容 |
|---|---|---|
| `schemaName`・`tableName`・`columnName` | string・string\|null・string\|null | ROLE-041 と同じ |
| `displayName` | string | DSL の表示名（ROLE-045 の言語） |
| `effective` | `{main, create, delete}` | 有効な作業ロールでの実効の値（ROLE-032・ROLE-033） |
| `inMenu` | boolean | テーブルの節で実効の main が `NONE` でないとき真 |
| `hasChildren` | boolean | DSL にその下の節があるか（カラムの節は常に偽） |

- 今の DSL にある節だけを、DSL の順に返します（今の DSL に無い設定の節は出しません）。明示の値・継承の元・ロールの設定の中身は返しません。
- `workRole` は有効な作業ロール（ROLE-060）。無ければ `null` で、すべての節が `NONE`・false・false です。
- 適用済みの DSL が無いときは `items` が空（200）です。DSL に無いスキーマ・テーブルを指定したときも `items` が空です。
- 引数は長さで拒否しません（ROLE-042）。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | 作業ロール R（`S` に `READ`、`S.T.C` に `NONE`） | `GET /api/me/permissions/columns?schema=S&table=T` | `workRole` が R、`C` の `effective.main` が `NONE`、ほかのカラムは `READ` |
| AC2 | ロールを持たない | `GET /api/me/permissions/schemas` | `workRole` が `null`、すべての節の `effective` が `{NONE,false,false}` |
| AC3 | 適用済みの DSL が無い | `GET /api/me/permissions/schemas` | 200、`items` が `[]` |
| AC4 | — | `GET /api/me/permissions/tables` | 400、`field` `schema` |
| AC5 | U が `?userId=1` を付けて呼ぶ | `GET /api/me/permissions/schemas?userId=1` | U 自身の作業ロールの結果（引数は読まない） |

## 9. 業務のメニュー（ナビゲーション）

### ROLE-080 業務のメニューの API

| メソッドと道 | 水準 | 成功 | 失敗 | 監査 |
|---|---|---|---|---|
| `GET /api/me/navigation` | `AUTHENTICATED` | 200 `Navigation` | 401 `AUTHENTICATION_REQUIRED` | 残さない |

- 適用中の DSL の `menus`（書き方と深さの上限 5 段は `06-dsl.md`）を、有効な作業ロール（ROLE-060）の実効の主権限で絞った木を返します。
- 主体は認証の文脈だけから読み、引数は受け取りません。要求をまたいで写しを持たず、要求ごとに作り直します（ROLE-002）。
- 管理のメニュー（ROLE-084）は含めません。DSL の識別・ロールの ID・権限の値（`navigable` 以外）は載せません。
- テーブルの置き場を問い合わせる別の API は置きません（`GET /api/me/table-access` は 404）。業務データの画面の可否は業務データの API が返します（07）。

型:

| 型 | 項目 |
|---|---|
| `Navigation` | `items: NavNode[]`・`emptyReason: "NOT_CONFIGURED"\|"NOTHING_VISIBLE"\|null` |
| `NavNode` | `id: string`・`label: {ja: string, en: string}`・`icon: string`・`table: {schemaName: string, tableName: string}\|null`・`tableKind: "TABLE"\|"VIEW"\|null`・`navigable: boolean`・`items: NavNode[]` |

### ROLE-081 メニューの木を作る規則

DSL の `menus` の各項目を、深さ優先で、子から先に次のとおり決めます。

1. 項目がテーブルを指し、そのテーブルの階層の実効の main が `READ` か `FULL` なら、**移れる項目**として出します（`navigable: true`・`table` にスキーマ名とテーブル名・`tableKind` に DSL の種類）。子は絞った後の子で、空でもよい。
2. テーブルを指さない、またはテーブルが見えない（実効の main が `NONE`）項目は、絞った後の子が1つ以上なら**移れないまとまり**として出し（`navigable: false`・`table: null`・`tableKind: null`）、0 なら落とします。落とした結果は親でも同じ判定でさかのぼります。
3. 判定はテーブルの階層の実効の主権限だけで行い、カラムの値は見ません。今の DSL に無いテーブルは `NONE` として落ちます。
4. 残った項目の親子と並びは DSL のままです（並べ替え・付け替え・深さの変更をしない）。
5. `id` は**絞る前の** DSL の木での位置の道です。各段の 0 から数えた番号を `.` でつなぎます（例 `2.0`）。落とした項目があっても番号を詰めません。
6. `label` は DSL の `label` の `ja`・`en` をそのまま返します（エスケープ・空白の除去をしない）。画面は文字として出し、HTML として描きません。
7. 子の有無は `items` の配列で表します（専用の印は持ちません。空の配列は子なし）。
8. `icon` は ROLE-083 で照らした名前です。

`emptyReason` は `items` が空のときだけ値を持ちます。

| 状況 | `items` | `emptyReason` |
|---|---|---|
| 適用済みの DSL が無い、または DSL の `menus` が空 | `[]` | `NOT_CONFIGURED` |
| `menus` はあるが、作業ロールが無い・すべて見えないなどで絞った結果が空 | `[]` | `NOTHING_VISIBLE` |
| 1つ以上残った | 木 | `null` |

**AC（例。DSL の `menus`）**

```
0  販売（まとまり）
   0.0  受注（SALES.ORDERS、テーブル）
   0.1  顧客（SALES.CUSTOMERS、テーブル）
1  集計（SALES.SUMMARY_V、ビュー）
   1.0  月次（SALES.MONTHLY、テーブル）
2  経理（まとまり）
   2.0  仕訳（ACC.JOURNAL、テーブル）
```

| # | 作業ロールの実効の main | 期待する木 |
|---|---|---|
| AC1 | すべて `READ` | 6 項目すべて。`0`・`2` は `navigable: false`・`table: null`、`1` は `navigable: true`・`tableKind: "VIEW"`・子 `1.0` |
| AC2 | `SALES.ORDERS` だけ `READ`、ほかは `NONE` | `0`（まとまり）→ `0.0` だけ。`1`・`2` は落ちる。`emptyReason` は `null` |
| AC3 | `SALES.CUSTOMERS` と `ACC.JOURNAL` だけ `FULL` | `0` → `0.1`（`id` は `0.1` のまま）、`2` → `2.0` |
| AC4 | `SALES.SUMMARY_V` は `NONE`、`SALES.MONTHLY` は `READ` | `1` が `navigable: false`・`table: null`・`tableKind: null` のまとまりとして残り、子 `1.0` |
| AC5 | `SALES` スキーマに `READ`、`SALES.ORDERS.PRICE` に `NONE` | `0.0` は移れる項目（カラムの値は見ない） |
| AC6 | 作業ロール無し | `items: []`・`emptyReason: "NOTHING_VISIBLE"` |
| AC7 | 適用済みの DSL が無い | `items: []`・`emptyReason: "NOT_CONFIGURED"` |
| AC8 | `label` が `{"ja":"<b>受注</b> & 発注","en":" Orders "}` | 応答の `label` が同じ文字列のまま |

### ROLE-082 メニューの反映

作業ロールの切り替え・権限の保存・割り当ての変更・グループのメンバーの変更・DSL の適用は、次の `GET /api/me/navigation` の木に効きます（ROLE-002）。画面は、画面の移動・作業ロールの切り替え・ログインのたびにメニューを読み直します（`08-ui.md`）。

### ROLE-083 業務のメニューのアイコン

- 使ってよいアイコンの名前の一覧を `backend/src/main/resources/navigation/allowed-icons.txt` に置きます。1行に1つ、`#` で始まる行と空行は読まず、各行の前後の空白を除いて読みます。
- 一覧の中身（この順）: `menu`・`chevron-down`・`chevron-up`・`close`・`check`・`bell`・`user`・`search`・`edit`・`trash`・`download`・`settings`・`home`・`list`・`info`・`success`・`warning`・`danger`・`mail`・`users`・`shield`・`table`・`view`・`folder`（24 個。make-you-chic-ui の `Icon` の登録の名前の写し）。
- 既定のアイコンは `list` です。DSL の `icon` が無い・空・一覧に無い（**大文字と小文字・前後の空白も区別して**照らす）ときは、応答の `icon` を `list` にします。置き換えのログは出しません。
- 起動時に一覧を1回読みます。ファイルが無い・読めない・名前が0個・`list` が無い・名前が重なるときは、ERROR のログ（理由の種類だけ）を出して**起動を止めます**。
- 画面のアイコンの決め方（同じ規則をサイドバーとホームのカードで使う）:
  1. `icon` が一覧にあり `list` でなければ、その名前。
  2. `tableKind` が `TABLE` なら `table`、`VIEW` なら `view`。
  3. 移れない項目（まとまり）なら `folder`。
  4. それ以外（移れるが種類が分からない）なら `list`。
  - DSL に `icon: list` と書いた項目は、指定なしと同じ扱いになります。

**AC**

| # | DSL の `icon` | 項目 | 応答の `icon` | 画面のアイコン |
|---|---|---|---|---|
| AC1 | `users` | テーブル | `users` | `users` |
| AC2 | （無し） | テーブル | `list` | `table` |
| AC3 | `Users` | ビュー | `list` | `view` |
| AC4 | ` users`（前に空白） | まとまり | `list` | `folder` |
| AC5 | `list` | テーブル | `list` | `table` |
| AC6 | `javascript:alert(1)` | テーブル | `list` | `table` |
| AC7 | 一覧のファイルから `list` の行を消して起動 | — | 起動が失敗する | — |

### ROLE-084 管理のメニュー

- 管理のメニューは `GET /api/me/navigation` に含めず、画面が持つ一覧から、**管理者のときだけ**サイドバーの「管理」の区画（とホームの管理のカード）に出します（見た目は `08-ui.md`）。
- 項目と順（日本語／英語の名前、道、アイコン）:

| 順 | 名前 | 道 | アイコン |
|---|---|---|---|
| 1 | DSL / DSL | `/admin/dsl` | `edit` |
| 2 | 利用者の招待 / User invitations | `/admin/invitations` | `mail` |
| 3 | 利用者の管理 / Users | `/admin/users` | `user` |
| 4 | ロール / Roles | `/admin/roles` | `shield` |
| 5 | グループ / Groups | `/admin/groups` | `users` |
| 6 | 権限の受け渡し / Permission transfer | `/admin/role-transfer` | `download` |

- 隠すのは表示の切り替えで、使えるかどうかはサーバー側（ROLE-001 の 401・403）で決まります。管理者でない利用者がこれらの道を直接開くと、画面は「この画面を使う権限がありません」の表示になります（`08-ui.md`）。
- 自分の権限の画面は `/me/permissions` で、ログインした利用者なら誰でも開けます（ユーザーメニューなどから。`08-ui.md`）。

## 10. 権限の受け渡し（YAML）

ロールと権限の設定を YAML で書き出し、同じ環境や別の環境へ読み込みます。読み込みは「確かめ」と「適用」の2段です。確かめは何も変えずに変わる点の一覧と指紋を返し、適用は同じ YAML と指紋を送って、確かめの後に状態が変わっていなければまとめて確定します。

### ROLE-090 受け渡しの API の一覧

すべて `ADMIN`。

| メソッドと道 | 要求 | 成功 | 失敗 | 監査 |
|---|---|---|---|---|
| `GET /api/admin/role-transfer/export` | — | 200、本文は YAML（ROLE-091）、`Content-Type: application/yaml`、`Content-Disposition: attachment; filename="role-permissions.yaml"`。本文が読み込みの上限（ROLE-094 の大きさ）を超えるときだけ、応答のヘッダー `X-Role-Transfer-Exceeds-Import-Limit: true` | 401・403 | 残さない |
| `POST /api/admin/role-transfer/check` | 本文は YAML、`Content-Type: application/yaml` | 200 `TransferCheck` | 400 `ROLE_TRANSFER_INVALID`・409 `DSL_NOT_APPLIED`・409 `ROLE_BUSY`・413 `PAYLOAD_TOO_LARGE`・415 `UNSUPPORTED_MEDIA_TYPE` | 残さない |
| `POST /api/admin/role-transfer/apply` | 本文は YAML、`Content-Type: application/yaml`、ヘッダー `X-Role-Transfer-Fingerprint: <確かめの指紋>` | 200 `{"created": int, "replaced": int}` | 400 `VALIDATION_FAILED`（指紋のヘッダー）・400 `ROLE_TRANSFER_INVALID`・409 `ROLE_TRANSFER_STALE`・409 `DSL_NOT_APPLIED`・409 `ROLE_NO_CHANGE`・409 `ROLE_NAME_DUPLICATE`・409 `ROLE_BUSY`・413・415 | `ROLE_TRANSFER_APPLIED`（`STALE`・`DSL_NOT_APPLIED`・`NO_CHANGE`・`NAME_DUPLICATE` の拒否も残す） |

- 書き出しは、適用済みの DSL が無くても今ある設定を書きます。書き出しが読み込みの上限を超えても止めません。
- 指紋のヘッダーが無い・空 → 400 `VALIDATION_FAILED`、`fieldErrors` `[{"field":"X-Role-Transfer-Fingerprint","reason":"REQUIRED"}]`。16 進数の小文字 64 文字（`[0-9a-f]{64}`）でない → 同じ `field`・`reason` `INVALID_VALUE`。
- `Content-Type` が `application/yaml` でない → 415。

### ROLE-091 YAML の書式

```yaml
version: 1
roles:
  営業:
    schemas:
      SALES:
        main: READ
        create: false
        tables:
          ORDERS:
            main: FULL
            delete: true
            columns:
              PRICE: NONE
  "true": {}
```

| 場所 | キー | 値 |
|---|---|---|
| 根 | `version`（必須） | 整数の `1` だけ |
| 根 | `roles`（必須） | ロールの名前をキーにした対応表（空の `{}` を許す） |
| ロール | `schemas`（任意） | スキーマ名をキーにした対応表 |
| スキーマ | `main`・`create`・`delete`・`tables`（どれも任意） | `main` は文字列の `NONE`・`READ`・`FULL`、`create`・`delete` は真偽、`tables` はテーブル名をキーにした対応表 |
| テーブル | `main`・`create`・`delete`・`columns`（どれも任意） | 同上、`columns` はカラム名をキーにした対応表 |
| カラム | （カラム名がキー） | 主権限の文字列だけ（`NONE`・`READ`・`FULL`） |

- 書かない項目は「設定なし」です。ロール・スキーマ・テーブルの値は対応表で、空の対応表 `{}` を許します。
- グループ・メンバー・割り当て・作業ロールは書き出さず、読み込みでも変えません。

書き出しの形（規範。読み込みは YAML として同じ意味なら形を問わない）:

1. 1行目は `version: 1`。ロールが0件なら `roles: {}`。
2. ロールはロールの ID の順、スキーマ・テーブル・カラムは名前のコードポイントの順に並べます。
3. 設定のある対象と、その上の階層だけを書きます。設定の無いロールは `名前: {}` です。
4. スキーマ・テーブルの値は `main`・`create`・`delete` の順に、設定のあるものだけを書きます。字下げは半角の空白 2 つです。
5. 別名とタグは作りません。
6. 次の名前は二重引用符で囲みます（中の `"` と `\` は `\` で、制御文字・U+2028・U+2029・U+FEFF は `\uXXXX` でエスケープ）: 空の名前、`true`・`false`・`yes`・`no`・`on`・`off`・`y`・`n`・`null`・`~`（大文字と小文字を区別しない）、先頭か末尾が空白、先頭が数字か `-?[]{},<=~.+` のどれか、どこかに `:#&*!|>'"%@` と `` ` `` と `\` のどれか・エスケープの要る文字・半角の空白以外の空白を含む名前。

### ROLE-092 読み込みの検証（400 `ROLE_TRANSFER_INVALID`）

中身の誤りは 400 `ROLE_TRANSFER_INVALID` で、拡張の項目 `errors` に誤りを見つけた順に最大 100 件並べます（100 件で探すのをやめます）。

`errors` の1件: `{"reason": string, "line": int|null, "column": int|null, "path": string|null}`

- `line`・`column` は 1 から数える位置（得られないときは両方 `null`）。
- `path` はキーを `.` でつないだ場所（例 `roles.営業.schemas.SALES.main`）。文書の根は `null`。
- 入れた値（主権限の文字列・真偽など）と、読み込みの部品の例外の文は載せません。

| `reason` | 条件 |
|---|---|
| `SYNTAX` | YAML として読めない |
| `TOO_DEEP` | 入れ子の深さ（根の対応表を 1 段目とした対応表と並びの段の数）が 10 を超える |
| `TOO_MANY_ALIASES` | コレクションを指す別名がある（0 個まで）、または別名を展開した後の節が 500,000 を超える |
| `TAG_NOT_ALLOWED` | タグ（`!!str` など）を使った |
| `DUPLICATE_KEY` | 1つの対応表の中で同じキーが重なった |
| `UNSUPPORTED_VERSION` | `version` が整数の 1 でない（この誤りのときは、ほかを確かめずにこの1件だけ） |
| `MISSING_KEY` | `version`・`roles` が無い（位置は親の対応表、`path` は無い項目の場所） |
| `UNKNOWN_KEY` | 決めたキー以外がある |
| `INVALID_VALUE` | 値の型・語の誤り（`main` が `NONE`・`READ`・`FULL` の文字列でない、`create`・`delete` が真偽でない（文字列の `'true'`・`null`・数）、入れ子が対応表でない、根が対応表でない） |
| `INVALID_ROLE_NAME` | ロールの名前が ROLE-004 の規則に合わない |
| `DUPLICATE_ROLE` | 名前の鍵（ROLE-004 の 6）が同じロールが重なる（例 `営業` と ` 営業 `、`Sales` と `sales`） |
| `INVALID_TARGET_NAME` | スキーマ・テーブル・カラムの名前が ROLE-030 の規則に合わない |
| `COLUMN_AUX_NOT_ALLOWED` | カラムを対応表で書き、`create` か `delete` を含めた |

- 読み込みの部品の拒否（上の表の `SYNTAX`〜`DUPLICATE_KEY`）は1件だけ返します。
- `yes`・`on`・`no`・`off` は YAML の部品が真偽として読むため、`create`・`delete` の値として受け付けます。
- 名前の誤りがあったロール・対象の下は確かめません（同じ誤りを重ねて出さない）。
- 値を指す別名（スカラーの別名）は受け付けます。

**AC**

| # | 本文 | 期待 |
|---|---|---|
| AC1 | `version: 2\nroles: {}` | 400、`errors` が `[{"reason":"UNSUPPORTED_VERSION",…,"path":"version"}]` の1件 |
| AC2 | `version: 1` だけ | 400、`MISSING_KEY`・`path` `roles` |
| AC3 | `roles.営業.schemas.S.main: read` | 400、`INVALID_VALUE`・`path` `roles.営業.schemas.S.main` |
| AC4 | カラムに `{create: true}` | 400、`COLUMN_AUX_NOT_ALLOWED` |
| AC5 | `roles` に `Sales` と `sales` | 400、`DUPLICATE_ROLE` |
| AC6 | 誤りが 150 個ある本文 | 400、`errors` がちょうど 100 件 |
| AC7 | `!!binary` のタグを使う | 400、`TAG_NOT_ALLOWED` の1件 |
| AC8 | 入れ子の深さ 10（根の対応表を 1 段目とした対応表と並びの段の数。正しい形の最も深い所 `roles.R.schemas.S.tables.T.columns` は 8 段） | 深さでは拒否しない（中身の検証へ） |
| AC9 | 入れ子の深さ 11 | 400、`TOO_DEEP` |
| AC10 | `&a {main: READ}` を `*a` で再利用 | 400、`TOO_MANY_ALIASES` |
| AC11 | 応答のどこにも、本文の `main` に書いた誤った値の文字列が出ない | — |

### ROLE-093 照らし方と変わる点の一覧（確かめ）

- ファイルのロールを、名前の鍵（ROLE-004 の 6）で今のロールと照らします。当たれば**置き換え**（`REPLACE`。名前は今のまま変えない。設定をファイルの状態にそろえ、ファイルに無い対象の設定は消える）、当たらなければ**作成**（`CREATE`。名前はファイルの名前を ROLE-004 の 1 で整えたもの）です。
- ファイルに無い今のロールは変えずに残し、名前を `untouchedRoles` にロールの ID の順で並べます。
- 今の DSL に無い対象の設定も、名前で持つ設定としてそのまま読み込みます（`inCurrentDsl: false`、`notInDsl` に数える）。
- 適用済みの DSL が無いときは、確かめも適用も 409 `DSL_NOT_APPLIED` です。

`TransferCheck`:

| 項目 | 型 | 内容 |
|---|---|---|
| `fingerprint` | string | 指紋（ROLE-095） |
| `roles` | `TransferRole[]` | ファイルのロール。名前の鍵のコードポイントの順 |
| `untouchedRoles` | string[] | ファイルに無い今のロールの名前 |

`TransferRole`: `name: string`（置き換えは今の名前、作成はファイルの名前）・`roleId: long|null`（置き換えのときだけ）・`action: "CREATE"|"REPLACE"`・`added: int`・`changed: int`・`cleared: int`・`notInDsl: int`（変わる対象のうち今の DSL に無いものの数）・`changes: TransferChange[]`（対象の順: スキーマ名 → テーブル名 → カラム名、下位の名前が無いものが先）

`TransferChange`: `target: {schemaName, tableName|null, columnName|null}`・`before: {main: string|null, create: boolean|null, delete: boolean|null}`・`after`（同じ形）・`reason: "ADDED"|"CHANGED"|"CLEARED"`・`inCurrentDsl: boolean`

| `reason` | 条件 |
|---|---|
| `ADDED` | 今は設定なし、ファイルに設定あり（作成のロールはすべて `ADDED`） |
| `CHANGED` | 両方に設定があり、値が違う |
| `CLEARED` | 今は設定あり、ファイルに無い |

**AC**

| # | 今の状態 | ファイル | 期待（`roles` と `untouchedRoles`） |
|---|---|---|---|
| AC1 | `営業`（ID 1、`S` に `READ`）、`経理`（ID 2） | `営業` に `S: {main: FULL}` と `S.T: {main: READ}` | `[{name:"営業",roleId:1,action:"REPLACE",added:1,changed:1,cleared:0,…}]`、`untouchedRoles` `["経理"]` |
| AC2 | 同上 | `営業: {}` | `営業` が `REPLACE`・`cleared: 1` |
| AC3 | ロールなし | キー `" 新規 "`（前後に空白）に `S: {main: READ}` | `[{name:"新規",roleId:null,action:"CREATE",added:1,…}]` |
| AC4 | `Sales`（ID 5） | `SALES: {}` | `name` `Sales`・`roleId` 5・`REPLACE` |
| AC5 | DSL に `OLD` が無い | `OLD: {main: READ}` | `notInDsl: 1`、その変更の `inCurrentDsl: false` |
| AC6 | — | 確かめの後に `GET /api/admin/roles` | 何も変わっていない |

### ROLE-094 大きさと信頼できない入力の守り

| 上限 | 値 | 超えたとき |
|---|---|---|
| 本文の大きさ（確かめ・適用の道ごと） | 5,242,880 バイト（5 MiB）。ちょうどは受け付ける | 413 `PAYLOAD_TOO_LARGE` |
| 1行の長さ | 65,536 コードポイント（改行は数えない。DSL と同じ） | 413 `PAYLOAD_TOO_LARGE`（本文が 5 MiB の内でも） |
| 入れ子の深さ | 10 | 400 `TOO_DEEP` |
| コレクションを指す別名 | 0 | 400 `TOO_MANY_ALIASES` |
| 別名を展開した後の節 | 500,000 | 400 `TOO_MANY_ALIASES` |
| 誤りの件数 | 100 | 101 件目から返さない |

- `Content-Length` の無い分割送信の本文も、上限まで読んで超えたら 413 です。
- タグ・任意の型の生成を拒否し、重複キーを誤りにします（ROLE-092）。
- YAML の中身（ロールの名前・対象の名前・値）はアプリのログに出しません。
- 大きさの上限は設定値 `mastersmith.role-transfer.max-bytes`（既定 5,242,880。1 以上）で変えられますが、配備では既定のまま使います（設定の扱いは `01-platform.md`）。

**AC**

| # | 本文 | 期待 |
|---|---|---|
| AC1 | 5,242,880 バイトちょうどの正しい YAML | 200 |
| AC2 | 5,242,881 バイト | 413 `PAYLOAD_TOO_LARGE`、監査なし |
| AC3 | 65,537 文字の1行を含む 1 MiB の本文 | 413 |
| AC4 | `Content-Type: application/json` | 415 |
| AC5 | 書き出しが 5,242,881 バイト以上になる設定 | 書き出しは 200 で本文を返し、`X-Role-Transfer-Exceeds-Import-Limit: true` が付く |

### ROLE-095 指紋と適用

- 指紋は、作り直した変わる点の一覧（ロールの鍵の順・対象の順。ロールごとに名前・作成か置き換え・置き換えるロールの ID、対象ごとに名前の組・前後の値・`reason`・`inCurrentDsl`）と、適用中の DSL の識別から作る SHA-256 の 16 進数の小文字 64 文字です。項目の区切りで別の並びと同じ文字列にならないように連結します。YAML の対応表の書き順には依りません。サーバーは指紋を保存しません。
- 適用の判定の順:
  1. 本文の型・大きさ（415・413）。
  2. 受け渡しの入口（ROLE-096）。取れなければ 409 `ROLE_BUSY`。
  3. 適用済みの DSL が無い → 409 `DSL_NOT_APPLIED`。
  4. 本文の読み込みと中身の検証 → 413・400 `ROLE_TRANSFER_INVALID`。
  5. 置き換えに当たるロールの行を ID の昇順に排他（上限切れは 409 `ROLE_BUSY`）。
  6. 一覧を作り直し、DSL の有無をもう一度確かめる（無ければ 409 `DSL_NOT_APPLIED`）。
  7. 作り直した指紋がヘッダーの指紋と違う、または確かめの後に置き換えに当たるロールが増えた → 409 `ROLE_TRANSFER_STALE`。
  8. 作るロールが無く、置き換えるロールのどれにも変わる対象が無い → 409 `ROLE_NO_CHANGE`。
  9. 作成と置き換えを1つのトランザクションで書く。作成のロールの名前が同時に作られて一意の制約に当たったら、何も書かずに 409 `ROLE_NAME_DUPLICATE`。
- 途中で失敗すると何も変わらず、成功の監査の行も残りません。
- 応答の `created` は作ったロールの数、`replaced` はファイルで置き換えに当たったロールの数（変わる対象の無いロールも数える）です。
- 確かめの後に別の操作でロールや設定が変わる、同じ名前のロールが作られる、DSL が適用し直されると、指紋が変わって 409 `ROLE_TRANSFER_STALE` になります。確かめからやり直します。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | 確かめで指紋 F を得た | 同じ本文と F で適用 | 200 `{"created":…,"replaced":…}`。監査に `ROLE_TRANSFER_APPLIED`・成功が1行（対象のロール・利用者・グループの列は空） |
| AC2 | 確かめの後に、ファイルにあるロールの権限を管理者が別に保存した | 同じ本文と F で適用 | 409 `ROLE_TRANSFER_STALE`、何も変わらない、監査に失敗の行 |
| AC3 | 確かめの後に DSL を適用し直した（中身が同じでも識別が変わる） | 適用 | 409 `ROLE_TRANSFER_STALE` |
| AC4 | 確かめの後にファイルの作成のロールと同じ名前のロールを作った | 適用 | 409 `ROLE_TRANSFER_STALE` |
| AC5 | ファイルの中身が今の状態と同じ | 確かめ → 適用 | 確かめは 200（各ロール `REPLACE`・変更 0）、適用は 409 `ROLE_NO_CHANGE` |
| AC6 | — | 指紋のヘッダー無し | 400、`field` `X-Role-Transfer-Fingerprint`・`reason` `REQUIRED` |
| AC7 | — | 指紋が大文字の 16 進数 64 文字 | 400、`reason` `INVALID_VALUE` |
| AC8 | 2 ロールを作り 1 ロールを置き換えるファイル | 適用 | 200 `{"created":2,"replaced":1}` |
| AC9 | 書き出した YAML をそのまま確かめる | 確かめ | 200、全ロールが `REPLACE`・変更 0、`untouchedRoles` が空 |

### ROLE-096 同時に1つずつ

- 確かめと適用は、アプリの中で同時に1つずつしか通しません（入口）。2つ目は待たずに 409 `ROLE_BUSY` で断り（監査に残さない）、WARN のログを1回出します（キーは `lockKind=ROLE_TRANSFER_SLOT` だけ）。
- 書き出しは入口に入りません。
- 適用の間、同じロールへのほかの管理の操作は、行の排他の待ちの上限（3 秒）で 409 `ROLE_BUSY` になりえます。

**AC**

| # | 前提 | 操作 | 期待 |
|---|---|---|---|
| AC1 | 確かめ A が入口を持っている（待ち合わせで止めた状態） | 確かめ B | B は 409 `ROLE_BUSY`、監査なし |
| AC2 | AC1 で A が終わった後 | 確かめ B をやり直す | 200 |

## 11. 監査の種類と detail

### ROLE-100 監査の種類の一覧

監査の行の共通の形は `02-errors-security.md`、表の列は `09-internal-db.md` です。この機能の行は、共通の項目に加えて「対象のロール」「対象のグループ」「対象の利用者」（どれも ID）と `detail`（JSON の文字列）を持ちます。

| 種類 | 操作 | 対象の列 | 業務の拒否の理由（結果が失敗のとき） |
|---|---|---|---|
| `ROLE_CREATED` | ロールの作成 | ロール（成功のとき） | `ROLE_NAME_DUPLICATE` |
| `ROLE_RENAMED` | ロールの名前の変更 | ロール | `ROLE_NOT_FOUND`・`NO_CHANGE`・`ROLE_NAME_DUPLICATE` |
| `ROLE_DELETED` | ロールの削除 | ロール | `ROLE_NOT_FOUND`・`ROLE_IN_USE` |
| `ROLE_PERMISSION_CHANGED` | 権限の保存・設定を消す | ロール | `ROLE_NOT_FOUND`・`DSL_NOT_APPLIED`・`PERMISSION_TARGET_NOT_IN_DSL`・`NO_CHANGE` |
| `ROLE_ASSIGNED` | 割り当て | ロール・利用者かグループ | `ROLE_NOT_FOUND`・`USER_NOT_FOUND`・`GROUP_NOT_FOUND`・`NO_CHANGE` |
| `ROLE_UNASSIGNED` | 割り当ての外し | ロール・利用者かグループ | `ROLE_NOT_FOUND`・`NO_CHANGE` |
| `WORK_ROLE_SWITCHED` | 作業ロールの切り替え | ロール（選んだもの）・利用者（本人。操作した人と同じ） | `ROLE_NOT_ASSIGNED` |
| `ROLE_TRANSFER_APPLIED` | 権限の受け渡しの適用 | なし（すべて空。ロールは `detail` に書く） | `ROLE_TRANSFER_STALE`・`DSL_NOT_APPLIED`・`NO_CHANGE`・`ROLE_NAME_DUPLICATE` |
| `GROUP_CREATED` | グループの作成 | グループ（成功のとき） | `GROUP_NAME_DUPLICATE` |
| `GROUP_RENAMED` | グループの名前の変更 | グループ | `GROUP_NOT_FOUND`・`NO_CHANGE`・`GROUP_NAME_DUPLICATE` |
| `GROUP_DELETED` | グループの削除 | グループ | `GROUP_NOT_FOUND`・`GROUP_IN_USE` |
| `GROUP_MEMBER_ADDED` | メンバーの追加 | グループ・利用者 | `GROUP_NOT_FOUND`・`USER_NOT_FOUND`・`NO_CHANGE` |
| `GROUP_MEMBER_REMOVED` | メンバーの外し | グループ・利用者 | `GROUP_NOT_FOUND`・`NO_CHANGE` |

- 対象の列には、要求の ID をそのまま入れます（存在しない ID の拒否でも、その ID）。
- 1回の要求で残す監査の行は多くて1行です。

### ROLE-101 detail の形

`detail` は決めたキーだけの JSON です。メールアドレス・氏名・パスワード・トークン・ハッシュ値は入れません。対象が無いことによる拒否（`ROLE_NOT_FOUND`・`GROUP_NOT_FOUND`（グループの操作）・`USER_NOT_FOUND`（メンバーの追加）・`ROLE_NOT_ASSIGNED`）は `detail` を持ちません（`null`）。

| 場面 | キー |
|---|---|
| ロール・グループの作成、削除の成功、同じ名前への変更の拒否、権限の操作の拒否（`DSL_NOT_APPLIED`・`PERMISSION_TARGET_NOT_IN_DSL`・`NO_CHANGE`） | `name`（ロール・グループの名前。同じ名前への変更では今の名前） |
| 名前の変更の成功と重なりの拒否 | `before`・`after`（重なりの拒否では `after` に要求の名前） |
| ロールの削除の `ROLE_IN_USE` | `name`・`assignedUsers`・`assignedGroups` |
| グループの削除の `GROUP_IN_USE` | `name`・`members`・`assignedRoles` |
| メンバーの追加・外し（成功と `NO_CHANGE`） | `groupName` |
| 権限の保存・設定を消す（成功） | `roleName`・`changes`（変わった対象ごとに `target` `{schemaName, tableName, columnName}`・`before`・`after` `{main, create, delete}`。設定なしは `null`） |
| 同上で JSON が 16,384 文字を超えるとき | `roleName`・`changedCount`・`firstChanges`（先頭 20 件から、16,384 文字に収まるまで件数を減らしたもの。1件を途中で切らない） |
| 割り当て・外し（成功と、`USER_NOT_FOUND`・`GROUP_NOT_FOUND`・`NO_CHANGE` の拒否） | `roleName`・`groupName`（利用者への割り当てでは `null`） |
| 作業ロールの切り替えの成功 | `fromRoleId`・`fromRoleName`（切り替える前の有効な作業ロール。無ければ両方 `null`）・`toRoleName`・`storedBeforeRoleId`（書く前の保存。無ければ `null`） |
| 権限の受け渡しの適用（成功と拒否） | `fileSha256`（本文の SHA-256 の 16 進数の小文字）・`fingerprint`（ヘッダーの指紋）・`roles`（ロールごとに `name`・`roleId`・`action`・`added`・`changed`・`cleared`・`notInDsl`。変わる対象の前後の値は残さない。`DSL_NOT_APPLIED` では空の配列） |
| 同上で JSON が 16,384 文字を超えるとき | `fileSha256`・`fingerprint`・`roleCount`・`firstRoles`（先頭 50 件から、収まるまで減らす） |

**AC**

| # | 操作 | 期待する監査の行 |
|---|---|---|
| AC1 | 1 万カラムに `NONE` を保存 | `ROLE_PERMISSION_CHANGED`・成功、`detail` が 16,384 文字以内で `changedCount` 10000・`firstChanges` が 20 件以下 |
| AC2 | 存在しないロール 999 の削除 | `ROLE_DELETED`・失敗・理由 `ROLE_NOT_FOUND`・対象のロール 999・`detail` `null` |
| AC3 | 入力の誤り（名前が空）のロールの作成 | 行が増えない |
| AC4 | 一覧・詳細・木・自分の権限・メニュー・書き出し・確かめ | 行が増えない |

## 12. 注（現行の実装と補いの資料の食い違い）

実装を正としてこの仕様を書きました。補いの資料（`docs/roles-and-permissions.md` など）との違いは次のとおりです。

- **出どころの種類の値**: `docs/roles-and-permissions.md` は `sources` の `type` を「`USER` は直接の割り当て」と書いていますが、実装の応答は `DIRECT` と `GROUP` です（ROLE-051）。
- **権限の木の読み取りの引数の長さ**: `docs/roles-and-permissions.md` は `…/permissions/tables?schema=` を「128 文字を超えると 400」と書いていますが、実装は長さで拒否しません（無い・空だけが 400。ROLE-042）。128 コードポイントの上限は保存・消す・受け渡しの名前にだけ当てます。
- **メンバーの追加の `userId`**: `docs/roles-and-permissions.md` は「正の整数でない」ときに 400 と書いていますが、実装は `userId` が無い・`null` と整数でない値だけを 400 にし、0 以下の整数は存在しない利用者として 404 `USER_NOT_FOUND` にします（ROLE-003・ROLE-021）。
- **割り当ての照会の応答**: `GET /api/admin/groups/{groupId}/roles` と `GET /api/admin/users/{userId}/roles` の本文は、`items` などで包まない JSON の配列です（ROLE-051）。
- **メニューの「子の有無の印」**: 業務のメニューの項目は子の有無の専用の印を持たず、`items` の配列で表します（ROLE-081）。`hasChildren` を持つのは権限の木の節（ROLE-041・ROLE-071）です。
- **YAML の上限の値**: 設計の途中の記録には本文の上限 10 MiB とあるものがありますが、実装と今の文書は 5 MiB（5,242,880 バイト）です（ROLE-094）。
- **確かめきれなかった点**: カラムの主権限 `READ`・`FULL` と、テーブルの `create`・`delete` が業務データの各操作にどう効くかの細部（参照の候補・ビューの扱いなど）は、この文書では規則だけを書き、実施の細部は `07-business-data.md` に任せました。
