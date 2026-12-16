# 04 利用者・招待・メール（USR）

利用者の属性と状態、管理者による招待と、招待された人による登録の完了、アプリが送るメール、管理者による利用者の管理、ログインした利用者の自分の設定とパスワードの変更を決めます。

- 規範は「振る舞いと外から見える口」（API・状態コード・エラーの `code`・監査の種類・設定の名前）です。現行のクラスの名前や層の分け方は「参考」として書くことがありますが、規範ではありません。
- 担当の外（参照だけ）: 設定（環境変数）の一覧と既定値の全体は `01-platform.md`、エラー応答の形（Problem Details）と共通の `code`（`VALIDATION_FAILED`・`MALFORMED_REQUEST`・`AUTHENTICATION_REQUIRED`・`ACCESS_DENIED` など）・監査の共通の形は `02-errors-security.md`、ログイン・トークン・ロックの判定・管理の領域（`/api/admin/**`）の判定は `03-auth.md`、利用者のロール（`/api/admin/users/{userId}/roles`）は `05-roles.md`、画面の見た目と画面ごとの仕様は `08-ui.md`、内部DB の表・列は `09-internal-db.md` です。SMTP の環境変数は `01-platform.md` と重ねて書きますが、その意味の正はこの文書です。
- 日時は、応答では ISO 8601 の UTC（例 `2026-12-01T03:04:05Z`）で返します。
- 例のメールアドレスは `example.com` だけを使います。

## 1. 利用者の属性

### USR-001 利用者の属性

利用者は内部DB の利用者の表の1行です（列の定義は `09-internal-db.md`）。外から見える属性は次のとおりです。

| 属性 | API での名前 | 型・値 | 決まり |
|---|---|---|---|
| 利用者 ID | `userId` | 整数（正） | 内部DB が採番する。変わらない |
| メールアドレス | `email` | 文字列（最大 254 文字） | 正規化した値（USR-005）で保存し、利用者の間で一意。作成の後は変えられない（変える API が無い） |
| 氏名 | `displayName` | 文字列（1〜254 コードポイント） | USR-006 の決まり。前後の空白を除いた値を保存する |
| 言語 | `language` | `ja`・`en` | 画面の言語と、その利用者へ送るメールの言語の既定。既定 `ja` |
| テーマ | `theme` | `light`・`dark`・`system` | `system` はサーバーで解決せず、そのまま保存・返却する。既定 `system` |
| 文字の大きさ | `fontSize` | `sm`・`md`・`lg` | 既定 `md` |
| 表示のタイムゾーン | `displayTimeZone` | IANA の地域の名前（最大 64 文字）か `null` | USR-047 の決まり。`null` は「ブラウザに合わせる」。既定 `null` |
| 管理者の印 | `admin` | 真偽値 | 管理の領域（`/api/admin/**`）を使えるかの判定に使う（判定は `03-auth.md`）。既定 偽 |
| 停止 | `suspended` | 真偽値 | 真の利用者はログイン・トークンの更新・アクセストークンの認証のすべてで拒否される（判定は `03-auth.md`）。既定 偽 |
| 登録した日時 | `registeredAt` | 日時（UTC） | 作成の時点。変わらない |
| パスワード | （API に出さない） | bcrypt のハッシュだけを保存 | 平文もハッシュも、どの API の応答・ログ・監査にも出さない（USR-049） |

- ログインの失敗回数・ロックの解除の予定の時刻は、利用者の表とは別の「ロックの状態」として `03-auth.md` が持ちます。この文書では、利用者の管理の一覧での見せ方（USR-034）と、失敗回数を戻す操作（USR-042）だけを決めます。
- 利用者を消す API はありません。

### USR-002 利用者が作られる経路

利用者が作られるのは次の2つだけです。管理者が利用者を直接作る API はありません。

1. 招待から登録を完了したとき（USR-021〜USR-025）。管理者の印は偽で作る。
2. 起動のときの初期管理者の自動作成（USR-003）。

### USR-003 初期管理者の自動作成と救済

- 設定 `MASTERSMITH_AUTH_INITIAL_ADMIN_EMAIL`・`MASTERSMITH_AUTH_INITIAL_ADMIN_PASSWORD`（既定はどちらも空。値は環境変数だけで渡す）が両方そろい、メールアドレスが USR-005 の形に合い、パスワードが USR-008 の作成時の決まりに合うときだけ動きます。足りない・合わないときは作らず救わず、項目の名前と直し方だけを WARN で出して起動を続けます（値は出しません）。
- 動くのは、内部DB の移行（Flyway）の後、HTTP の要求の受け付けを始める前です。
- 設定のメールアドレス（正規化した値）の利用者が**いない**ときは作ります: 管理者の印 真、氏名＝正規化したメールアドレス、言語 `ja`、テーマ `system`、文字の大きさ `md`。監査 `INITIAL_ADMIN_CREATED`（操作した人は空、対象の利用者に作った利用者、接続元 `system`）を1件残します。
- **いる**ときは、次の条件を調べます: 停止中（`SUSPENDED`）・管理者の印が無い（`NO_ADMIN`）・設定のパスワードと一致しない（`PASSWORD`。72 バイトを超えるときは照合せずに不一致）。1つも当たらなければ何もしません（INFO）。1つでも当たれば、1つのトランザクションで停止を解き、管理者の印を付け、パスワードのハッシュを設定の値で作り直し（`PASSWORD` に当たらなくても作り直す）、そのうえで `03-auth.md` の失敗回数とリフレッシュトークンの扱いを行い、監査 `INITIAL_ADMIN_RESCUED`（接続元 `system`、`rejection_kind` に当たった条件を `SUSPENDED`・`NO_ADMIN`・`PASSWORD` の順に `+` でつないだ値、例 `SUSPENDED+PASSWORD`）を1件残します。途中で失敗したらすべて巻き戻し、監査も残さず、ERROR を1件出して起動を続けます。
- ログにはメールアドレスそのものを出さず、伏せ字（ローカル部の先頭の1文字＋`***`＋`@`＋ドメイン。例 `a***@example.com`）だけを出します。パスワードはどのログにも出しません。

AC（USR-003）:

| Given | When | Then |
|---|---|---|
| 設定が正しく、そのメールアドレスの利用者がいない | 起動する | 管理者の印が真の利用者が1人でき、`INITIAL_ADMIN_CREATED` が1件 |
| 同じ設定で利用者がいて、条件に当たらない | 2回目の起動 | 利用者は増えず、監査も増えない |
| その利用者が停止中で印が無い | 起動する | 停止が解け、印が付き、`INITIAL_ADMIN_RESCUED` の `rejection_kind` が `SUSPENDED+NO_ADMIN` |
| パスワードが 11 文字 | 起動する | 作らず、WARN（項目の名前だけ）。起動は続く |

## 2. 状態と遷移

### USR-004 利用者の状態

利用者の状態は、次の2つの独立した軸で決まります。「招待中」は利用者の状態ではなく、招待（USR-011）の状態です。招待中の人は利用者の表にいないため、ログインもトークンの更新もできません。

| 軸 | 値 | 変える操作 |
|---|---|---|
| 停止 | 有効（`suspended` 偽）・停止（`suspended` 真） | 止める（USR-040）・停止を解く（USR-041）・初期管理者の救済（USR-003） |
| ロック | ロックなし・ロック中 | ログインの失敗（`03-auth.md`）・失敗回数を戻す（USR-042）・解除の予定の時刻の経過 |

```mermaid
stateDiagram-v2
    [*] --> Invited: 招待（USR-012）
    Invited --> Active: 登録の完了（USR-022）
    Invited --> [*]: 取り消し・置き換え・期限切れ
    Active --> Suspended: 止める（USR-040）
    Suspended --> Active: 停止を解く（USR-041）
    Active --> Locked: ログインの失敗がしきい値に届く（03-auth.md）
    Locked --> Active: 失敗回数を戻す（USR-042）・解除の予定の時刻を過ぎる
```

文での説明（図の代わり）: 招待（Invited、利用者の表にはまだいない）→ 登録の完了で有効（Active）。有効 → 止めると停止（Suspended）、停止を解くと有効。有効 → ログインの失敗でロック中（Locked）、失敗回数を戻すか解除の予定の時刻を過ぎると有効。停止とロックは同時に成り立ちうる（停止中のロックも戻せる）。

## 3. 共通の入力の決まり

### USR-005 メールアドレスの正規化と形

- 正規化: 前後の空白を除き（除くのは U+0020 以下の文字だけ。全角の空白 U+3000 は除かない）、`Locale.ROOT` で小文字にそろえる。
- 形: 正規化した後が 1〜254 文字で、正規表現 `^[^\s@]+@[^\s@]+\.[^\s@]+$` に合うこと。
- 招待の `email` の検証は次の順で、最初に当たった理由を1つ返します: 値が無い（`null`・空）→ `REQUIRED`、正規化の前に CR か LF を1つでも含む → `INVALID_CHARACTER`、正規化の後が空 → `REQUIRED`、正規化の後が 254 文字を超える → `TOO_LONG`、形に合わない → `INVALID_VALUE`。

AC（USR-005）:

| 入力 | 結果 |
|---|---|
| `" User@Example.COM "` | 受け付け、`user@example.com` として扱う |
| ローカル部を伸ばして正規化の後がちょうど 254 文字 | 受け付け |
| 正規化の後が 255 文字 | `TOO_LONG` |
| `"user@example.com\n"`（末尾の LF） | `INVALID_CHARACTER`（正規化で除かれて通ることはない） |
| `"user@example"` | `INVALID_VALUE` |
| `"   "` | `REQUIRED` |

### USR-006 氏名の決まり

- 前後から Unicode の White_Space の文字（U+0009〜U+000D・U+0020・U+0085・U+00A0・U+1680・U+2000〜U+200A・U+2028・U+2029・U+202F・U+205F・U+3000）を除いてから判定し、除いた値を保存します。内側の空白は除かず、まとめもしません。Unicode の正規化・大文字小文字の変換はしません。
- 判定の順: 除いた後が空（または値が無い）→ `REQUIRED`、コードポイントの数が 254 を超える → `TOO_LONG`、制御文字（一般カテゴリ Cc）か見えない書式の文字（Cf。例 U+200B）を含む → `INVALID_CHARACTER`。

AC（USR-006）:

| 入力 | 結果 |
|---|---|
| `"　山田 太郎\t"` | 受け付け、`山田 太郎` を保存 |
| 絵文字を含めてちょうど 254 コードポイント | 受け付け |
| 255 コードポイント | `TOO_LONG` |
| `"山田​太郎"` | `INVALID_CHARACTER` |
| `"山田\n太郎"`（内側の改行） | `INVALID_CHARACTER` |
| `"　"` だけ | `REQUIRED` |

### USR-007 言語・テーマ・文字の大きさの決まり

- 値は USR-001 の小文字の文字列との完全一致だけを受け付けます。大文字・前後の空白を含む値はそろえずに拒否します。
- 値が無い（項目が無い・`null`・空の文字列）→ `REQUIRED`、決めた値のどれでもない → `INVALID_VALUE`。

AC（USR-007）: `language` が `"ja"` は受け付け、`"JA"`・`" ja"`・`"fr"` は `INVALID_VALUE`、`""` は `REQUIRED`。`theme` が `"system"` は受け付け、`"auto"` は `INVALID_VALUE`。

### USR-008 パスワードの決まり（作成時）

- 新しく設定するパスワード（登録の完了・パスワードの変更・初期管理者）は、12 コードポイント以上、かつ UTF-8 で 72 バイト以内。
- 判定の順: 値が無い（`null`・空）→ `REQUIRED`、12 コードポイント未満 → `TOO_SHORT`、UTF-8 で 72 バイトを超える → `TOO_LONG`。
- 文字の種類（英大文字・数字など）の決まりはありません。前後の空白は除かず、そのまま使います。
- 確かめの値は、空なら `REQUIRED`、パスワードと文字の並びとして完全に一致しなければ `MISMATCH`（正規化・空白の除去をしない）。
- 保存は bcrypt のハッシュだけです（cost の設定は `01-platform.md`）。

AC（USR-008）:

| 入力 | 結果 |
|---|---|
| ASCII 11 文字 | `TOO_SHORT` |
| ASCII 12 文字 | 受け付け |
| ASCII 72 文字（72 バイト） | 受け付け |
| ASCII 73 文字 | `TOO_LONG` |
| ひらがな 24 文字（72 バイト） | 受け付け |
| ひらがな 25 文字（75 バイト） | `TOO_LONG` |
| 確かめが末尾に空白を1つ足した値 | `MISMATCH` |

### USR-009 項目ごとの誤り（fieldErrors）

- 入力の誤りは 400 `VALIDATION_FAILED` に、追加の項目 `fieldErrors`（`[{"field": "<要求の項目名>", "reason": "<理由>"}]`）を付けて返します。
- `reason` は `REQUIRED`・`TOO_SHORT`・`TOO_LONG`・`INVALID_CHARACTER`・`INVALID_VALUE`・`MISMATCH` のどれかです（値を足すのは互換の変更。受け側は知らない値を一般の文言で出す）。
- すべての項目を検証し、誤りのある項目を**要求の項目の順**にすべて並べます。1つの項目には最初に当たった理由を1つだけ載せます。入れた値は載せません。
- 1つでも誤りがあれば、内部DB には何も書きません。入力の誤りは、対象の有無・設定の有無・リンクの正しさの判定より先に返します。
- 本文が JSON として読めないときは 400 `MALFORMED_REQUEST`（`fieldErrors` なし）、`Content-Type` が JSON でないときは 415 `UNSUPPORTED_MEDIA_TYPE` です（`02-errors-security.md`）。
- 要求の本文の、決めた項目のほかの項目（`userId`・`email`・`admin`・`suspended` など）は読み捨てます。本文で利用者の属性を余分に変えることはできません。

### USR-010 一覧のページ送り

招待の一覧（USR-013）と利用者の一覧（USR-033）で共通です。

- 1ページは 20 件で、応答の `size` は常に `20` です。
- 問い合わせ `page` が無ければ 1。あれば、1〜9 桁の数字だけ（`[0-9]{1,9}`。先頭の 0 は許す）で、値が 1 以上のときだけ受け付けます。それ以外（`0`・負・数字でない・空の文字列・10 桁以上）は 400 `VALIDATION_FAILED`（`fieldErrors` なし）。
- 最後のページより後の `page` は、`items` が空の配列で `total` を持つ 200 です。

AC（USR-010）:

| `page` | 結果 |
|---|---|
| （無し） | 1ページ目 |
| `1`・`0001` | 1ページ目 |
| `999999999` | 200（`items` は空） |
| `0`・`-1`・`a`・`` （空）・`1234567890` | 400 `VALIDATION_FAILED`、`fieldErrors` なし |

## 4. 招待

招待は、管理者が新しい利用者をメールで招く仕組みです。招待は利用者の表とは別に持ち、登録の完了（USR-022）まで利用者は作りません。

### USR-011 招待の属性と状態

| 属性 | API での名前 | 決まり |
|---|---|---|
| 招待の ID | `invitationId` | 整数（正）。内部DB が採番する |
| 招待先のメールアドレス | `email` | 正規化した値（USR-005）。作成の後は変わらない |
| 言語 | `language` | `ja`・`en`。招待メールの言語と、登録の画面の初めの言語。作成の後は変わらない（送り直しでも変わらない） |
| 招待した管理者 | `invitedBy` | 応答では招待を作った管理者の**氏名**だけ。その利用者の行が無ければ空の文字列（メールアドレスへ切り替えない） |
| 招待した日時 | `invitedAt` | 作成の時点。送り直しでも変わらない |
| 有効期限 | `expiresAt` | 作成・送り直しの時点 ＋ 有効期限の長さ（USR-020） |
| 送信の結果 | `sendResult` | `SENT`・`FAILED`（USR-019） |
| 期限切れ | `expired` | 状態が招待中で、今の時刻が有効期限**以後**なら真 |
| トークンのハッシュ | （API に出さない） | USR-017 |

状態は次の4つで、保存します。「期限切れ」は保存せず、招待中のうち今の時刻が有効期限以後のものとして読むたびに決めます。

| 状態 | 意味 | 移り先 |
|---|---|---|
| `PENDING`（招待中） | 期限切れを含む | `COMPLETED`・`CANCELLED`・`REPLACED` |
| `COMPLETED` | 登録を完了した（作った利用者の ID を持つ） | なし |
| `CANCELLED` | 取り消した | なし |
| `REPLACED` | 期限切れのまま同じメールアドレスへ新しく招待され、置き換わった | なし |

- 同じメールアドレスの `PENDING` は、同時に1件だけです（内部DB の一意の制約で守る。`09-internal-db.md`）。
- 有効は「状態が `PENDING` かつ 今 < 有効期限」だけです。有効期限の時刻ちょうどは無効です。

AC（USR-011）: 有効期限が `2026-12-01T00:00:00Z` の招待中は、`2026-11-30T23:59:59.999Z` では有効（`expired` 偽）、`2026-12-01T00:00:00Z` ちょうどでは無効（`expired` 真）。

### USR-012 招待する `POST /api/admin/invitations`

- 認可: 管理者だけ（`/api/admin/**` の決まり。未認証・停止中は 401 `AUTHENTICATION_REQUIRED`、管理者でない利用者は 403 `ACCESS_DENIED`。`03-auth.md`）。
- 要求（`application/json`）:

  | 項目 | 型 | 決まり |
  |---|---|---|
  | `email` | 文字列 | USR-005 |
  | `language` | 文字列 | USR-007（`ja`・`en`） |

- 判定の順（最初に当たったものを返す）:

  | 順 | 条件 | 応答 | 監査 |
  |---|---|---|---|
  | 1 | 入力の誤り | 400 `VALIDATION_FAILED`（`fieldErrors`。項目の順は `email`・`language`） | なし |
  | 2 | 招待を使える設定でない（USR-016） | 503 `INVITATION_NOT_CONFIGURED`、追加の項目 `unavailableReasons`（文字列の配列） | なし |
  | 3 | そのメールアドレスの利用者がすでにいる | 409 `INVITATION_EMAIL_REGISTERED` | なし |
  | 4 | 同じメールアドレスの**有効な**招待中がある | 409 `INVITATION_ALREADY_PENDING`、追加の項目 `invitationId`（整数）・`page`（その招待が載る一覧のページ。USR-013 の並びでの位置 ÷ 20 の切り上げ） | なし |
  | 5 | 同じメールアドレスの**期限切れの**招待中がある | 古い招待を `REPLACED` にしてから、6 へ進む（古いリンクは使えなくなる） | — |
  | 6 | それ以外 | 新しい招待を作り（`PENDING`）、新しいトークンを作り、招待メールを1回送る（USR-019）。201 と招待（USR-012 の応答） | `INVITATION_ISSUED`（SUCCESS） |

- 応答（201、招待。一覧の1行と同じ形）:

  | 項目 | 型 |
  |---|---|
  | `invitationId` | 整数 |
  | `email` | 文字列 |
  | `language` | 文字列 |
  | `invitedBy` | 文字列（操作した管理者の氏名） |
  | `invitedAt` | 日時 |
  | `expiresAt` | 日時 |
  | `sendResult` | `SENT`・`FAILED` |
  | `expired` | 真偽値 |

  トークン・トークンのハッシュ・招待の URL は応答に含めません。
- メールの送信に失敗しても、招待は作られたまま（取り消さない）で 201 を返し、`sendResult` が `FAILED` になります。一覧から送り直せます。
- 同時に同じメールアドレスへ招待したときは、一方だけが作られ、もう一方は 4 の 409 `INVITATION_ALREADY_PENDING`（勝った側の `invitationId`・`page`）になります。
- 回数の制限はありません。

AC（USR-012）:

| Given | When | Then |
|---|---|---|
| 設定がそろい、`new@example.com` の利用者も招待も無い | `{"email":"New@Example.com","language":"en"}` を送る | 201、`email` は `new@example.com`、`sendResult` は `SENT`、英語の招待メールが1通届く、監査 `INVITATION_ISSUED` が1件 |
| 同上 | `{"email":"","language":"fr"}` | 400、`fieldErrors` が `[{"field":"email","reason":"REQUIRED"},{"field":"language","reason":"INVALID_VALUE"}]`。招待は増えない |
| 設定がそろわない（ベース URL もメールも無い） | 正しい本文を送る | 503 `INVITATION_NOT_CONFIGURED`、`unavailableReasons` が `["BASE_URL_NOT_CONFIGURED","SMTP_NOT_CONFIGURED"]` |
| 設定がそろわず、本文も誤り | 誤った本文を送る | 400（入力の誤りが先） |
| `user@example.com` の利用者がいる | そのメールアドレスへ招待 | 409 `INVITATION_EMAIL_REGISTERED`、招待は増えない、監査なし |
| 同じメールアドレスの有効な招待中（一覧の 21 件目） | 招待 | 409 `INVITATION_ALREADY_PENDING`、`invitationId` はその招待、`page` は 2 |
| 同じメールアドレスの期限切れの招待中 | 招待 | 201。古い招待は `REPLACED`、古いリンクは USR-023 で拒否される |
| SMTP の受け手が接続を拒む | 招待 | 201、`sendResult` は `FAILED`、招待は一覧に出る |
| 管理者でない利用者 | 招待 | 403 `ACCESS_DENIED` |
| ログインしていない | 招待 | 401 `AUTHENTICATION_REQUIRED` |

### USR-013 招待の一覧 `GET /api/admin/invitations?page=`

- 認可: 管理者だけ。
- `page`: USR-010。誤りは 400 `VALIDATION_FAILED`（`fieldErrors` なし）。
- 対象: 状態が `PENDING` の招待だけ（期限切れを含む。完了・取り消し・置き換え済みは含めない）。
- 並び: 招待した日時の新しい順、同じ日時なら招待の ID の大きい順。
- 応答（200）:

  | 項目 | 型 | 内容 |
  |---|---|---|
  | `items` | 配列 | 招待（USR-012 の応答と同じ形）。最大 20 件 |
  | `page` | 整数 | 要求のページ |
  | `size` | 整数 | `20` |
  | `total` | 整数 | 招待中の件数の合計 |
  | `invitationEnabled` | 真偽値 | 招待を使える設定か（USR-016） |
  | `unavailableReasons` | 文字列の配列 | 使えない理由（使えるときは空の配列） |

- 一覧は設定の有無にかかわらず 200 で読めます（取り消しは設定によらず行えるため）。
- 監査は残しません。

AC（USR-013）: 招待中が 21 件・完了が 3 件あるとき、`page=1` は 20 件で `total` 21、`page=2` は 1 件、`page=3` は `items` が空で `total` 21。招待を使える設定が無いときも 200 で、`invitationEnabled` は偽。

### USR-014 送り直す `POST /api/admin/invitations/{invitationId}/resend`

- 認可: 管理者だけ。本文は読みません。
- 判定の順:

  | 順 | 条件 | 応答 | 監査 |
  |---|---|---|---|
  | 0 | `invitationId` が整数でない | 400 `VALIDATION_FAILED` | なし |
  | 1 | 招待を使える設定でない | 503 `INVITATION_NOT_CONFIGURED`（`unavailableReasons`） | なし |
  | 2 | その ID の招待が無い、または `PENDING` でない（完了・取り消し・置き換え済み） | 404 `INVITATION_NOT_FOUND` | なし |
  | 3 | それ以外（期限切れの招待中も含む） | 新しいトークンを作って置き換え、有効期限を「今 ＋ 有効期限の長さ」に置き換え、`sendResult` を送信中にして、招待メールを1回送る。200 と招待 | `INVITATION_RESENT`（SUCCESS、操作した人は送り直した管理者） |

- 送り直すと、前のトークン（前の招待メールのリンク）は使えなくなります（USR-023 の `INVITATION_NOT_FOUND` 扱い）。
- メールアドレス・言語・招待した日時・招待した管理者は変わりません。応答の `invitedBy` は、送り直した管理者ではなく**招待を作った管理者**の氏名です。
- 送信に失敗しても 200 で `sendResult` が `FAILED` です。

AC（USR-014）:

| Given | When | Then |
|---|---|---|
| 招待中（有効期限 24 時間後、トークン T1） | 送り直す | 200、`expiresAt` が「今＋有効期限の長さ」、T1 のリンクで verify すると 404 `REGISTRATION_LINK_INVALID`、新しいメールのリンクは使える |
| 期限切れの招待中 | 送り直す | 200、`expired` が偽になる |
| 取り消した招待 | 送り直す | 404 `INVITATION_NOT_FOUND` |
| 存在しない ID `999999` | 送り直す | 404 `INVITATION_NOT_FOUND` |
| 設定が無い、ID も存在しない | 送り直す | 503 `INVITATION_NOT_CONFIGURED`（設定の判定が先） |
| `invitationId` が `abc` | 送り直す | 400 `VALIDATION_FAILED` |

### USR-015 取り消す `POST /api/admin/invitations/{invitationId}/cancel`

- 認可: 管理者だけ。本文は読みません。招待を使える設定かは確かめません（設定が無くても取り消せる）。
- その ID の招待が `PENDING`（期限切れを含む）なら `CANCELLED` にして 204（本文なし）。監査 `INVITATION_CANCELLED`（SUCCESS）。
- 無い・`PENDING` でないときは 404 `INVITATION_NOT_FOUND`（監査なし）。`invitationId` が整数でないときは 400 `VALIDATION_FAILED`。
- 取り消した招待のリンクは使えません（USR-023 の `INVITATION_CANCELLED`）。

AC（USR-015）: 招待中を取り消すと 204、一覧から消え、そのリンクの complete は 404 `REGISTRATION_LINK_INVALID`（監査の `failure_reason` は `INVITATION_CANCELLED`）。同じ招待をもう一度取り消すと 404 `INVITATION_NOT_FOUND`。設定が無い状態でも取り消しは 204。

### USR-016 招待を使える設定

- 招待を使えるのは、次の2つが両方そろうときだけです。判定は起動のときに1回だけ行い、動いている間は変わりません。
  1. 招待のリンクのベース URL `MASTERSMITH_WEB_BASE_URL`（設定の名前 `mastersmith.web.base-url`。エラー応答の `type` の URL と共用。`01-platform.md`）が「使える値」であること。
  2. メールの送信の設定が「使える」こと（USR-027 の `CONFIGURED`）。
- 使えないときの理由は、次の順で並べます: `BASE_URL_NOT_CONFIGURED`（ベース URL が無い・使える値でない）、`SMTP_NOT_CONFIGURED`（メールの送信の設定が `NOT_CONFIGURED` か `INVALID`）。
- 使えないとき、招待（USR-012）と送り直し（USR-014）だけが 503 になります。一覧・取り消し・リンクの確かめ・登録の完了は使えます（すでに送ったリンクからの登録は続けられる）。起動は止めません。
- ベース URL の「使える値」の決まり:
  - 無い・空白だけ: 使える値が無い（警告は出さない）。
  - 前後の空白を除いた値が、`?` か `#` を含む、URL として解釈できない、スキームが `http`・`https`（大文字小文字を区別しない）でない、ホストが無い、利用者情報（`user@`）を含む: 使える値が無い。項目の名前 `mastersmith.web.base-url` だけを載せた WARN を1件出す（値は出さない）。
  - それ以外: 使える値。パスを含んでよく、末尾の `/` はすべて除く。
- 起動のときに INFO を1件出します（`enabled` と `unavailableReasons` だけ）。

AC（USR-016）:

| ベース URL | 使える値 |
|---|---|
| `https://app.example.com/` | `https://app.example.com` |
| `https://example.com/mastersmith//` | `https://example.com/mastersmith` |
| `ftp://example.com` | 無し（WARN） |
| `https://example.com/?a=1` | 無し（WARN） |
| `https://user@example.com` | 無し（WARN） |
| （空） | 無し（WARN なし） |

### USR-017 招待のトークン

- 招待の作成と送り直しのたびに、暗号学的に安全な乱数 32 バイト（256 ビット）を作り、URL で使える Base64（`A-Z a-z 0-9 - _`、埋め草なし）にした 43 文字の文字列をトークンとします。
- 内部DB には、トークンの UTF-8 のバイト列の SHA-256（32 バイト）だけを保存します。トークンそのもの・招待の URL は保存しません。
- トークンは招待メールの本文（招待の URL）にだけ載ります。API へは要求の本文の `token` でだけ受け取ります（URL の問い合わせ・ヘッダーでは受け取らない）。
- 受け取ったトークンは、まず形（`[A-Za-z0-9_-]{43}`）を確かめ、合わなければ内部DB を引かずに「見つからない」とします。ハッシュの照合は一定時間の比較で行います。
- トークンは1回だけ有効です: 登録を完了した招待（`COMPLETED`）のトークンは二度と使えません。有効期限を過ぎたもの・取り消したもの・置き換えたもの・送り直しで古くなったものも使えません。

### USR-018 招待の URL

- 招待の URL は「ベース URL（USR-016 の使える値）＋ `/register#token=` ＋ トークン」です。例: `https://app.example.com/register#token=<43 文字>`。
- 要求の `Host`・`X-Forwarded-*`・`Forwarded` ヘッダーからは組み立てません（ベース URL の設定が無ければ、招待そのものが 503 になり、URL は作らない）。
- トークンは URL のフラグメント（`#` の後）にだけ載せます（サーバーのアクセスログ・`Referer` に載らないため）。画面は開いた直後にフラグメントをアドレス欄から消します（`08-ui.md`）。

AC（USR-018）: ベース URL が `https://app.example.com` のとき、`Host: evil.example.com` を付けて招待しても、届いたメールの URL は `https://app.example.com/register#token=` で始まる。

### USR-019 送信の結果

- 招待（USR-012）と送り直し（USR-014）は、「招待の確定（短いトランザクション）→ トランザクションの外でメールを1回送る → 送信の結果を記録（別の短いトランザクション）」の順に行います。送信の間は内部DB の接続を持ちません。
- 内部では、確定の時点で送信の結果を「送信中」（`PENDING`）とし、送信の後に `SENT` か `FAILED` に書き換えます。書き換えは、そのときのトークンのハッシュが送ったものと同じで、まだ送信中のときだけ行います（同時の送り直しの結果を上書きしない）。
- API では `SENT`・`FAILED` の2つだけを返し、送信中（送信の途中でアプリが止まって残ったものを含む）は `FAILED` として返します。
- 送信に失敗したときは、メールの部品の WARN（USR-030）とは別に、INFO を1件出します（キーは `invitationId`・`operation`（`INVITE`・`RESEND`）・`failureKind` だけ）。成功のときは招待の側ではログを出しません。
- メールの送信の想定外の失敗（分類できない例外）は 500 になります（招待は確定済みで、送信の結果は送信中のまま残り、一覧では `FAILED` と見える）。

### USR-020 招待の設定と保存の長さ

| 環境変数 | 既定 | 決まり |
|---|---|---|
| `MASTERSMITH_INVITATION_VALIDITY` | `24h` | 招待の有効期限の長さ。1 時間以上で、1 時間で割り切れる長さ（例 `24h`・`48h`）。0 以下・割り切れない値（例 `90m`）は起動を止める（例外のメッセージには項目の名前だけ） |
| `MASTERSMITH_INVITATION_RETENTION` | `90d` | 終わった招待（完了・取り消し・置き換え）は終わった日時から、期限切れの招待中は有効期限から、この長さを過ぎたら消す。1 日以上で、1 日で割り切れる長さ。合わなければ起動を止める |
| `MASTERSMITH_INVITATION_CLEANUP_CRON` | `0 45 3 * * *` | 定期の削除の時刻（Spring の cron。秒 分 時 日 月 曜日） |

- 定期の削除: 境目を「今 − 保存の長さ」とし、終わった招待（終わった日時が境目**以前**）と期限切れの招待中（有効期限が境目**以前**）を、1,000 行ずつ別のトランザクションで、1回の削除が 1,000 行に届かなくなるまで消します。消した件数（`deleted`・`ended`・`expiredPending`）を INFO で出します。失敗は ERROR（スタックトレース付き）で出し、次の回に任せます（例外を外へ出さない）。監査の記録は消しません。
- 消した招待のトークンは「見つからない」（`INVITATION_NOT_FOUND`）として拒否されます。

AC（USR-020）: 保存の長さ 90 日で、`2026-09-01T00:00:00Z` に取り消した招待は、今が `2026-11-30T00:00:00Z`（ちょうど 90 日後）の削除で消え、`2026-11-29T23:59:59Z` の削除では残る。`MASTERSMITH_INVITATION_VALIDITY=90m` では起動しない。

## 5. 登録の完了

### USR-021 リンクを確かめる `POST /api/registration/verify`

- 認可: ログインなし（公開）。公開にするのは、メソッド `POST` で道が `/api/registration/verify` と `/api/registration/complete` の2つだけです。`/api/registration/` のほかの道・ほかのメソッドは `/api/**` の既定（ログインが必要）のままです。壊れたアクセストークンを付けて呼ぶと、ほかの道と同じく 401 です（`03-auth.md`）。
- 要求: `{"token": "<文字列>"}`。
- トークンの招待が**有効**（USR-011）で、かつそのメールアドレスの利用者がまだいないときだけ、200 と次を返します。内部DB は変えません（招待を消費しない）。何度呼んでもかまいません。

  | 項目 | 型 | 内容 |
  |---|---|---|
  | `email` | 文字列 | 招待先のメールアドレス |
  | `language` | 文字列 | 招待の言語 |

- それ以外（形の誤り・見つからない・期限切れ・使用済み・取り消し・置き換え・同じメールアドレスの利用者がいる）は、理由によらず同じ 404 `REGISTRATION_LINK_INVALID`（追加の項目なし）です。
- 監査は、成功も失敗も残しません。

### USR-022 登録を完了する `POST /api/registration/complete`

- 認可: ログインなし（公開）。
- 要求:

  | 項目 | 型 | 決まり |
  |---|---|---|
  | `token` | 文字列 | USR-017。入力の誤り（`fieldErrors`）の対象にしない |
  | `displayName` | 文字列 | USR-006 |
  | `password` | 文字列 | USR-008 |
  | `passwordConfirmation` | 文字列 | USR-008 の確かめ |
  | `language` | 文字列 | USR-007（`ja`・`en`） |
  | `theme` | 文字列 | USR-007（`light`・`dark`・`system`） |
  | `fontSize` | 文字列 | USR-007（`sm`・`md`・`lg`） |

- 判定の順:

  | 順 | 条件 | 応答 | 監査 |
  |---|---|---|---|
  | 1 | 入力の誤り | 400 `VALIDATION_FAILED`（`fieldErrors`。項目の順は `displayName`・`password`・`passwordConfirmation`・`language`・`theme`・`fontSize`） | なし |
  | 2 | トークンの形が合わない | 404 `REGISTRATION_LINK_INVALID` | `REGISTRATION_FAILED`（`INVITATION_NOT_FOUND`、対象の招待は空） |
  | 3 | トークンのハッシュの招待が無い | 同上 | 同上 |
  | 4 | 招待が有効でない | 404 `REGISTRATION_LINK_INVALID` | `REGISTRATION_FAILED`（理由は USR-023、対象の招待に ID） |
  | 5 | 招待のメールアドレスの利用者がすでにいる | 404 `REGISTRATION_LINK_INVALID` | `REGISTRATION_FAILED`（`EMAIL_ALREADY_REGISTERED`、対象の招待に ID） |
  | 6 | それ以外 | 利用者を作り、招待を `COMPLETED` にして、204（本文なし） | `REGISTRATION_COMPLETED`（SUCCESS） |

- 作る利用者: メールアドレス＝招待のメールアドレス、氏名＝前後の空白を除いた `displayName`、パスワード＝`password` の bcrypt のハッシュ、言語・テーマ・文字の大きさ＝要求の値、表示のタイムゾーン＝`null`、管理者の印＝偽、停止＝偽、登録した日時＝今。
- 3〜6 は1つのトランザクションで、招待の行を排他して行います。拒否のときは利用者も招待の変更も残しません。
- 完了しても自動ではログインしません（トークンを発行しない）。応答に本文はありません。
- 入力の誤り（1）は監査に残しません。

AC（USR-022）:

| Given | When | Then |
|---|---|---|
| 有効な招待（`new@example.com`） | 正しい本文で complete | 204。`new@example.com`・管理者でない・停止でない利用者ができ、そのパスワードでログインできる。招待は一覧から消える。監査 `REGISTRATION_COMPLETED`（操作した人は空、対象の利用者は作った利用者、対象の招待はその招待） |
| 同じトークン | もう一度 complete | 404 `REGISTRATION_LINK_INVALID`、監査 `REGISTRATION_FAILED`・`INVITATION_ALREADY_USED`。利用者は増えない |
| 有効期限ちょうどを過ぎた招待 | complete | 404、`failure_reason` は `INVITATION_EXPIRED` |
| 改ざんしたトークン（43 文字で形は合う） | complete | 404、`failure_reason` は `INVITATION_NOT_FOUND`、`target_invitation_id` は空 |
| 42 文字のトークン | complete | 404、`INVITATION_NOT_FOUND`（内部DB を引かない） |
| 有効な招待 | `password` 11 文字・`passwordConfirmation` 不一致・`theme` `auto` | 400、`fieldErrors` が `password`/`TOO_SHORT`・`passwordConfirmation`/`MISMATCH`・`theme`/`INVALID_VALUE` の順。招待は有効なまま、監査なし |
| 無効なトークンで、本文も誤り | complete | 400（入力の誤りが先） |
| 招待の後に同じメールアドレスの利用者ができた（初期管理者など） | complete | 404、`failure_reason` は `EMAIL_ALREADY_REGISTERED`。利用者は増えず、招待は招待中のまま |
| 有効な招待 | verify を2回呼ぶ | どちらも 200 で同じ `email`・`language`。招待は消費されない |

### USR-023 リンクの拒否の理由

拒否の応答は理由によらず同じ 404 `REGISTRATION_LINK_INVALID`（同じ本文）で、理由は登録の完了の監査の `failure_reason` にだけ残します。応答からは、招待や利用者の有無を推し量れません。

| 理由（監査の `failure_reason`） | 当たる場合 |
|---|---|
| `INVITATION_NOT_FOUND` | トークンの形が合わない、ハッシュが無い（送り直しで古くなった・改ざん・定期の削除で消えたを含む） |
| `INVITATION_ALREADY_USED` | 招待が `COMPLETED` |
| `INVITATION_CANCELLED` | 招待が `CANCELLED` |
| `INVITATION_EXPIRED` | 招待が `REPLACED`、または `PENDING` で今が有効期限以後 |
| `EMAIL_ALREADY_REGISTERED` | 招待は有効だが、完了の時点で同じメールアドレスの利用者がいる |

### USR-024 同時の操作

- 送り直しと登録の完了が重なったとき: 完了は招待の行を排他してからハッシュを照らし直します。排他を待つ間に送り直されたときは、前のトークンは「見つからない」（`INVITATION_NOT_FOUND`）になります。
- 同じトークンで2つの完了が重なったとき: 一方だけが 204 で利用者を作り、もう一方は 404（`INVITATION_ALREADY_USED`）です。
- 取り消しと完了が重なったとき: 先に排他を得た方だけが成り立ちます（取り消しが先なら完了は `INVITATION_CANCELLED`、完了が先なら取り消しは 404 `INVITATION_NOT_FOUND`）。

AC（USR-024）: 同じ有効なトークンで complete を同時に2回送ると、204 が1回・404 が1回で、利用者は1人だけ増える。

### USR-025 招待と登録の監査

| 監査の種類 | 結果 | 操作した人 | 対象の利用者 | 対象の招待 | 失敗の理由 | 残す時点 |
|---|---|---|---|---|---|---|
| `INVITATION_ISSUED` | SUCCESS | 招待した管理者 | 空 | 作った招待 | 空 | 確定の後（送信の成否によらない） |
| `INVITATION_RESENT` | SUCCESS | 送り直した管理者 | 空 | その招待 | 空 | 確定の後 |
| `INVITATION_CANCELLED` | SUCCESS | 取り消した管理者 | 空 | その招待 | 空 | 確定の後 |
| `REGISTRATION_COMPLETED` | SUCCESS | 空 | 作った利用者 | その招待 | 空 | 確定の後（巻き戻ったら残さない） |
| `REGISTRATION_FAILED` | FAILURE | 空 | 空 | 見つかったときだけ ID | USR-023 | 拒否の直後 |

- どの行にも、接続元の IP・User-Agent（上限まで切り詰める。`02-errors-security.md`）・トレース ID を載せます。
- メールアドレス・トークン・トークンのハッシュ・招待の URL・パスワードは監査に載せません。
- 招待・送り直し・取り消しの拒否（400・404・409・503）、リンクの確かめ（verify）、登録の完了の入力の誤りは、監査に残しません。

## 6. メール

アプリが送るメールは、今は招待メール（USR-012・USR-014）だけです。

### USR-026 SMTP の設定は環境変数だけから受け取る

- SMTP の接続先・ポート・資格情報・暗号化の方式・時間切れは Spring Boot の `spring.mail.*`（環境変数 `SPRING_MAIL_*`）で、差出人は `MASTERSMITH_MAIL_*` で受け取ります。値は環境変数（`.env`）だけから渡し、設定ファイルに値を書きません。接続先の既定の値は置きません（空の既定を置くと、接続先が無くても送信の部品ができてしまうため）。
- 配備先が決まるまで、実在の宛先・外部の SMTP へは送りません。手元では、受けたメールを画面で見せるだけの受け手（Mailpit。compose の profile `mail`。`01-platform.md`）へ送ります。

| 環境変数 | 既定 | 意味 |
|---|---|---|
| `SPRING_MAIL_HOST` | （無し） | SMTP の接続先。無ければメールを送らない |
| `SPRING_MAIL_PORT` | 方式ごとの既定（NONE・STARTTLS は 25、SMTPS は 465） | 1〜65535。STARTTLS では `587` を明示する |
| `SPRING_MAIL_USERNAME`・`SPRING_MAIL_PASSWORD` | （無し） | SMTP の資格情報。両方そろえるか、両方無しにする |
| `SPRING_MAIL_PROTOCOL` | `smtp` | `smtp`・`smtps` のどちらか |
| `SPRING_MAIL_SSL_ENABLED` | `false` | `true` で SMTPS |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE`・`SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_REQUIRED` | （無し） | 両方 `true` で STARTTLS（必須） |
| `SPRING_MAIL_PROPERTIES_MAIL_SMTP_CONNECTIONTIMEOUT`・`…_TIMEOUT`・`…_WRITETIMEOUT`（SMTPS は `MAIL_SMTPS_…`） | `3000`（ミリ秒） | 接続・応答の待ち・書き込みの時間切れ。1 以上の整数（int の範囲） |
| `MASTERSMITH_MAIL_FROM` | （無し） | 差出人のメールアドレス（小文字・前後の空白なし・USR-005 の形） |
| `MASTERSMITH_MAIL_FROM_NAME` | （無し。使うときは `MasterSmith`） | 差出人の表示名。UTF-8 で規格どおりに符号化する |

### USR-027 設定の状態の判定

起動のときに1回だけ判定し、動いている間は変えません。起動のときに SMTP へは接続しません。SMTP の状態はヘルスチェックに含めません。

| 状態 | 条件 | 動作 |
|---|---|---|
| `NOT_CONFIGURED` | 接続先も差出人も無い | 送らない。警告も出さない |
| `INVALID` | 次のどれか1つでも当たる: 接続先が無い・空白だけ／差出人が無い・改行を含む・形が合わない／表示名が改行を含む／ユーザー名だけ・パスワードだけ／ポートが 1〜65535 の外／方式が `smtp`・`smtps` 以外（空の文字列を含む）／使う方式の時間切れの3つのどれかが 1 以上の整数でない／資格情報があるのに暗号化の方式が NONE | 送らない。問題のある項目の名前だけ（例 `spring.mail.username`）をすべて並べた WARN を1件出す（値は出さない）。起動は続く |
| `CONFIGURED` | それ以外 | 送る |

- 暗号化の方式の分類（この順）: (1) 方式が `smtps`、または使う方式の `ssl.enable` が `true` → SMTPS、(2) `mail.smtp.starttls.enable` と `mail.smtp.starttls.required` が両方 `true` → STARTTLS（必須）、(3) それ以外（`starttls.enable` だけの組を含む）→ NONE。
- TLS では相手の名前を確かめ（`checkserveridentity` を真）、TLS 1.2 以上（`TLSv1.3 TLSv1.2`）だけを使います。証明書は JVM の既定の信頼できる一覧で確かめます。
- 数として読めないポート（例 `abc`）は、設定の結び付けで起動が止まります。
- 起動のときに INFO を2件出します: 設定の状態と暗号化の方式（`state`・`encryption`）、準備したテンプレートの件数と名前（`count`・`templates`）。接続先・差出人・資格情報の値は出しません。

AC（USR-027）:

| 設定 | 状態 |
|---|---|
| 何も無い | `NOT_CONFIGURED`（WARN なし） |
| `SPRING_MAIL_HOST=mailpit`・`SPRING_MAIL_PORT=1025`・`MASTERSMITH_MAIL_FROM=noreply@example.com` | `CONFIGURED`（NONE） |
| 上に `SPRING_MAIL_USERNAME` だけを足す | `INVALID`（WARN の項目 `spring.mail.password`） |
| 資格情報の両方を足し、暗号化なし | `INVALID`（項目 `spring.mail.username`） |
| `MASTERSMITH_MAIL_FROM=NoReply@example.com`（大文字） | `INVALID`（項目 `mastersmith.mail.from`） |
| 接続先だけ（差出人なし） | `INVALID`（項目 `mastersmith.mail.from`） |
| `SPRING_MAIL_PORT=70000` | `INVALID`（項目 `spring.mail.port`） |
| `…_CONNECTIONTIMEOUT=0` | `INVALID`（項目 `spring.mail.properties.mail.smtp.connectiontimeout`） |

### USR-028 テンプレート

- テンプレートエンジンは java-mustache-processor（必須。README の「技術の前提」）を使います。
- 置き場は `backend/src/main/resources/mail/templates/`（クラスパス `mail/templates/`）で、ファイル名は `<templateId>_<language>.html`（`templateId` は `[a-z][a-z0-9-]*`、`language` は `ja`・`en`）です。テンプレートごとに `ja` と `en` の両方を置きます。
- テンプレートの一覧（規範）:

  | `templateId` | ファイル | 差し込む値 | 使う場面 |
  |---|---|---|---|
  | `invitation` | `invitation_ja.html`・`invitation_en.html` | `registrationUrl`（招待の URL、USR-018）・`validityHours`（有効期限の長さの時間の数。符号と先頭の 0 の無い 10 進の文字列。例 `24`） | 招待・送り直し |

- 本文の文面（規範。差し込みの位置を含めて同じにする）:

  | 言語 | 件名（`<title>`） | 本文の段落（順に） |
  |---|---|---|
  | `ja` | `MasterSmith への招待` | 「MasterSmith の利用者として招待されました。」／「次のリンクから登録を完了すると、MasterSmith にログインできます。」／リンク「登録を完了する」（`href` は `registrationUrl`）／「リンクを開けないときは、次の URL をブラウザーに貼り付けてください。」／`registrationUrl` の文字列／「このリンクは {{validityHours}} 時間有効です。」／「このメールに心当たりが無いときは、何もしなくてかまいません。」 |
  | `en` | `Invitation to MasterSmith` | 「You have been invited to MasterSmith as a user.」／「Complete your registration from the link below, and then you can log in to MasterSmith.」／リンク「Complete your registration」／「If you cannot open the link, paste the following URL into your browser.」／`registrationUrl` の文字列／「This link is valid for {{validityHours}} hours.」／「If you did not expect this email, you do not need to do anything.」 |

- 起動のときにすべてのテンプレートを読み込んで準備します。一覧のテンプレートの `ja`・`en` のどちらかが無い・構文の誤り、置き場に名前の形に合わない `.html` がある、一覧に無い `templateId` のファイルがある、のどれでも起動を止めます。部分テンプレートは使いません。
- 差し込みは、HTML としてエスケープされる `{{ }}` だけを使います。エスケープしない差し込み（`{{{ }}}`・`{{& }}`）は使いません。属性の値は二重引用符で囲みます（`{{ }}` は `'` を置き換えないため）。
- ライセンスヘッダーは、送るメールに出ない Mustache のコメント（`{{! ... }}`）で書きます。HTML のコメントは使いません。
- 件名は、描いた本文の最初の `<title>` の文面から作ります（文字参照を戻し、空白・改行を1つの空白にまとめ、前後を除く）。描いた本文の `<html>` の `lang` 属性が依頼の言語と一致しないとき、または件名が空のときは、送らずに `TEMPLATE_ERROR` とします。

AC（USR-028）: `ja`・`en` のどちらの招待メールも、件名が上の表のとおりで、本文に `{{` が残らず、ライセンスヘッダーの文が出ず、`registrationUrl` が `<a href="…">` と本文の両方に1回ずつ出る。差し込む値に `<`・`>`・`&`・`"` を含めても、タグ・属性としてそのまま出ない。

### USR-029 メールの組み立てと言語

- メールは HTML だけ（`text/html`、UTF-8）の1通で、宛先は1人です。差出人・宛先・件名はメールの部品の API で入れ、ヘッダーを文字列で直接足しません（件名と表示名は RFC 2047 で符号化される）。
- 招待メールの言語は招待の `language`（USR-011）で、送り直しでも同じ言語です。依頼の言語のテンプレートだけで描き、ほかの言語へ切り替えません。
- 送る前に依頼を次の順に確かめ、当たれば接続せずに失敗とします: 言語が `ja`・`en` でない → `INVALID_INPUT`、`templateId` が一覧に無い → `TEMPLATE_ERROR`、宛先か差し込む値が CR・LF を含む → `INVALID_INPUT`、宛先が USR-005 の正規化済みの形でない → `INVALID_INPUT`、差し込みの名前の集合が一覧と完全に一致しない・値が `null`・空・空白だけ → `INVALID_INPUT`。

AC（USR-029）: 宛先に CR・LF を含む依頼は、SMTP に接続せず `INVALID_INPUT` になり、メールのヘッダーは増えない。

### USR-030 送信の失敗の扱い

- 送信は1回だけで、自動でやり直しません。失敗しても例外にせず、結果（送れた・送れなかったと失敗の種類）を返します。招待の側の扱いは USR-019 です。
- 失敗の種類:

  | 種類 | 当たる場合 |
  |---|---|
  | `NOT_CONFIGURED` | 設定の状態が `CONFIGURED` でない（接続しない） |
  | `CONNECTION_FAILED` | 接続できない・暗号化を確立できない・途中で接続が切れた |
  | `TIMEOUT` | 接続か応答の待ちが時間切れ（既定 3 秒） |
  | `REJECTED` | 受け手が拒否の応答を返した（認証・差出人・宛先・本文） |
  | `INVALID_INPUT` | 依頼の誤り（USR-029。接続しない） |
  | `TEMPLATE_ERROR` | テンプレートの誤り（接続しない） |

- 分類は例外の原因の連なりの**型**だけで行い、文言は見ません（時間切れの型 → `TIMEOUT`、認証の失敗・送信の拒否の型 → `REJECTED`、そのほかの送信の例外 → `CONNECTION_FAILED`）。どれにも当たらない例外は想定外の失敗として 500 にします（`02-errors-security.md`）。
- 送信ごとにログを1件出します: 成功は INFO（`templateId`・`language`）、失敗は WARN（`templateId`・`language`・`failureKind`、あれば `exceptionType`（例外の型の名前））。知らない `templateId`・`language` は `unknown` と出します。宛先・差し込んだ値・件名・本文・SMTP の応答・資格情報はログに出しません。送信の時間の指標 `mastersmith.mail.send` を1つ記録します（`01-platform.md`）。
- メールの送信は監査に書きません。

AC（USR-030）: SMTP の受け手が接続を拒むとき、招待は 201 で `sendResult` が `FAILED`、ログの WARN の `failureKind` が `CONNECTION_FAILED` で、応答とログに宛先のメールアドレスが含まれない。受け手が応答しないとき、約 3 秒で `TIMEOUT` になる。

### USR-031 メールの部品のログとデバッグ

- `mail.debug` は `false` に固定し、有効にしません（宛先・本文・資格情報が標準出力に出るため）。`SPRING_MAIL_PROPERTIES_MAIL_DEBUG` も設定しません。
- メールの部品のロガー（`org.eclipse.angus`・`jakarta.mail`）は OFF にします。
- 起動のときに SMTP へ接続を試す設定（`SPRING_MAIL_TEST_CONNECTION`）と、メールのヘルスチェック（`MANAGEMENT_HEALTH_MAIL_ENABLED`）は使いません（既定で無効）。
- 運用で設定してはならない値: `mail.smtp(s).ssl.trust`、`mail.smtp(s).ssl.checkserveridentity` の `false`、TLS 1.2 より古い `ssl.protocols`、`mail.smtp.starttls.required` の `false`。
- `starttls.enable` だけ（`required` なし）は NONE と扱います。資格情報があれば送らず（USR-027 の `INVALID`）、資格情報が無ければ平文で送りうるため、配備では STARTTLS（必須）か SMTPS を使います。

## 7. 利用者の管理

管理者が利用者を一覧で見て探し、氏名と言語を直し、管理者の印の付け外し・利用の停止と再開・ログインの失敗回数の取り消しを行う API です。利用者のロールの割り当ては `05-roles.md` です。

### USR-032 利用者の管理の API の一覧と認可

| API | 成功 | 監査 |
|---|---|---|
| `GET /api/admin/users?page=&q=` | 200 と1ページ（USR-033） | 残さない |
| `PUT /api/admin/users/{userId}/profile` | 204（本文なし） | 残さない |
| `POST /api/admin/users/{userId}/grant-admin` | 204 | `USER_ADMIN_GRANTED` |
| `POST /api/admin/users/{userId}/revoke-admin` | 204 | `USER_ADMIN_REVOKED` |
| `POST /api/admin/users/{userId}/suspend` | 204 | `USER_SUSPENDED` |
| `POST /api/admin/users/{userId}/resume` | 204 | `USER_RESUMED` |
| `POST /api/admin/users/{userId}/reset-login-failures` | 204 | `LOGIN_FAILURES_RESET` |

- 認可: どれも管理者だけ（`/api/admin/**` の決まり。未認証・停止中の利用者は 401 `AUTHENTICATION_REQUIRED`、管理者でない利用者は 403 `ACCESS_DENIED`。管理者でない利用者の 403 は `03-auth.md` の「アクセスの拒否」の監査 `ACCESS_DENIED` として残る）。
- `{userId}` が整数（64 ビット）として読めないときは 400 `VALIDATION_FAILED`（`fieldErrors` なし）です。
- 5つの操作（grant-admin・revoke-admin・suspend・resume・reset-login-failures）は本文を読みません（送っても使わない）。対象は道の `userId` だけで決まり、操作した人はアクセストークンの本人です。

### USR-033 利用者の一覧 `GET /api/admin/users?page=&q=`

- `page`: USR-010。
- `q`（任意）: メールアドレスか氏名の部分一致の検索の文字。
  - 前後の空白（USR-006 と同じ Unicode の White_Space）を除いた後が空なら、絞りません。
  - 除いた後のコードポイントの数が 254 を超えると 400 `VALIDATION_FAILED`、`fieldErrors` は `[{"field":"q","reason":"TOO_LONG"}]`（入れた値は載せない）。
  - `page` と `q` がどちらも誤りなら、`page` の誤り（`fieldErrors` なし）を返します。
  - 比べ方: 除いた後の値を `Locale.ROOT` で小文字にし、メールアドレス・氏名の大文字小文字を区別しない比べ方（`ILIKE` 相当）で部分一致を取ります。`%`・`_`・`\` は文字どおりに扱います（ワイルドカードにしない）。
- 対象: 利用者の表のすべての利用者（停止中・初期管理者を含む。招待中の人は含まない）。
- 並び: 登録した日時の古い順、同じ日時なら利用者 ID の小さい順。
- 応答（200）:

  | 項目 | 型 | 内容 |
  |---|---|---|
  | `items` | 配列 | 利用者の行（USR-034）。最大 20 件 |
  | `page` | 整数 | 要求のページ |
  | `size` | 整数 | `20` |
  | `total` | 整数 | 検索に当たる利用者の数 |

- 全体の件数・行・ロックの判定は、1つの読み取りのトランザクションで読みます。

AC（USR-033）:

| Given | When | Then |
|---|---|---|
| 氏名 `山田 太郎`、メールアドレス `taro@example.com` の利用者がいる | `q=TARO` | その利用者が当たる |
| 同上 | `q=%20%20`（空白だけ） | 絞らずに全員 |
| 氏名に `50%` を含む利用者と含まない利用者 | `q=50%25`（`50%`） | `50%` を含む利用者だけ |
| — | `q` が 254 文字 | 200 |
| — | `q` が 255 文字 | 400、`fieldErrors` は `q`/`TOO_LONG` |
| — | `page=0&q=`（255 文字） | 400、`fieldErrors` なし |
| 利用者が 41 人 | `page=3` | 1 件、`total` 41 |

### USR-034 利用者の行の項目

一覧の1行は次の 11 項目だけです。失敗回数・パスワードのハッシュ値・トークン・ロックの判定の内部の値は載せません。

| 項目 | 型 | 内容 |
|---|---|---|
| `userId` | 整数 | 利用者 ID |
| `email` | 文字列 | メールアドレス |
| `displayName` | 文字列 | 氏名 |
| `language` | 文字列 | `ja`・`en` |
| `admin` | 真偽値 | 管理者の印 |
| `suspended` | 真偽値 | 停止 |
| `locked` | 真偽値 | 今の時刻が解除の予定の時刻より**前**のときだけ真（ちょうどはロック中でない） |
| `lockedUntil` | 日時か `null` | ロック中のときだけ解除の予定の時刻。ほかは `null` |
| `resettable` | 真偽値 | ログインの失敗回数が 1 以上か、解除の予定の時刻があるとき真（失敗回数を戻す操作が 409 `USER_ADMIN_NO_CHANGE` にならないか） |
| `registeredAt` | 日時 | 登録した日時 |
| `self` | 真偽値 | 見ている管理者自身の行だけ真 |

- ロックの状態の行が無い利用者は、`locked` 偽・`lockedUntil` `null`・`resettable` 偽です。

AC（USR-034）: 解除の予定の時刻が `2026-12-01T00:10:00Z` の利用者は、今が `00:09:59Z` なら `locked` 真・`lockedUntil` はその時刻、`00:10:00Z` ちょうどなら `locked` 偽・`lockedUntil` `null`・`resettable` 真。応答の JSON に `passwordHash`・`failureCount` のような項目が無い。

### USR-035 氏名と言語を変える `PUT /api/admin/users/{userId}/profile`

- 要求: `{"displayName": "<文字列>", "language": "<ja|en>"}`。ほかの項目（メールアドレス・管理者の印・停止・テーマなど）は読み捨てます。
- 判定の順: 入力の誤り → 400 `VALIDATION_FAILED`（`fieldErrors`。項目の順は `displayName`・`language`。決まりは USR-006・USR-007）、対象の利用者がいない（0・負の ID を含む）→ 404 `USER_NOT_FOUND`、それ以外 → 氏名（前後の空白を除いた値）と言語の2つだけを書き換えて 204。
- 今と同じ値でも 204 です。自分自身も変えられます。停止中の利用者も変えられます。
- 行の排他・操作した人の確かめ直し・監査は行いません。

AC（USR-035）: `{"displayName":"  新しい名前 ","language":"en","admin":true}` で 204、氏名は `新しい名前`、言語は `en`、管理者の印は変わらない。存在しない `userId` に正しい本文で 404 `USER_NOT_FOUND`、誤った本文では 400（入力の誤りが先）。

### USR-036 5つの操作の拒否の判定

5つの操作は、判定を次の順で行い、最初に当たった1つを返します。どの拒否でも状態は変わりません。

| 順 | 理由 | 応答 | 当たる操作 | 監査 |
|---|---|---|---|---|
| 0 | `userId` が整数でない | 400 `VALIDATION_FAILED` | 5つすべて | なし |
| — | 行の排他の待ちが上限を過ぎた（USR-038） | 409 `USER_ADMIN_BUSY` | 5つすべて | なし |
| 1 | 対象の利用者がいない（0・負の ID を含む） | 404 `USER_NOT_FOUND` | 5つすべて | FAILURE・`USER_NOT_FOUND` |
| 2 | 自分自身への操作 | 409 `USER_ADMIN_SELF_OPERATION` | grant-admin・revoke-admin・suspend・resume（reset-login-failures は自分自身にも許す） | FAILURE・`SELF_OPERATION` |
| 3 | 対象が停止中 | 409 `USER_ADMIN_TARGET_SUSPENDED` | grant-admin・revoke-admin（suspend・resume・reset-login-failures は停止中にも許す） | FAILURE・`TARGET_SUSPENDED` |
| 4 | 変えるものが無い | 409 `USER_ADMIN_NO_CHANGE` | grant-admin（すでに管理者）・revoke-admin（管理者でない）・suspend（すでに停止中）・resume（停止していない）・reset-login-failures（`resettable` が偽） | FAILURE・`NO_CHANGE` |
| 5 | 有効な管理者が 0 人になる（USR-039） | 409 `USER_ADMIN_LAST_ADMIN` | revoke-admin・suspend | FAILURE・`LAST_ACTIVE_ADMIN` |
| 6 | 操作した人が、排他の後の確かめ直しで有効な管理者でなかった（同時に印を外された・止められた） | 403 `ACCESS_DENIED` | 5つすべて | FAILURE・`NOT_ADMIN` |
| — | どれにも当たらない | 204（USR-040〜USR-042） | — | SUCCESS |

- 「有効な管理者」は、管理者の印があり、停止していない利用者です。ロック中の管理者も数えます。
- 拒否の判定は、行の排他を取った後の値で行います（USR-038）。`USER_ADMIN_BUSY` は排他を取る時点で決まるため、grant-admin・revoke-admin・suspend・resume では 1〜6 より先に、reset-login-failures では 1（対象がいない）の後に当たります。

### USR-037 5つの操作の監査

| 項目 | 値 |
|---|---|
| 監査の種類 | 操作ごとに1つ（USR-032 の表）。成功も失敗も同じ種類で、結果（SUCCESS・FAILURE）で分ける |
| 操作した人 | 操作した管理者の利用者 ID |
| 対象の利用者 | 道の `userId`（いない ID もそのまま） |
| 失敗の理由 | USR-036 の表の値（成功は空） |
| 接続元の IP・User-Agent・トレース ID | 載せる |
| メールアドレス・氏名・要求のパス | 空 |

- 監査は業務処理の確定の後に残します（拒否は書き込みなしで確定したあとに残す）。排他の待ちの上限切れ（`USER_ADMIN_BUSY`）は残しません。監査の書き込みに失敗しても応答は変えず、ERROR を1件出します（`02-errors-security.md`）。

### USR-038 行の排他と待ちの上限

- grant-admin・revoke-admin・suspend: 管理者の印を持つすべての利用者の行と対象の行を、利用者 ID の昇順に排他してから、有効な管理者を数えて判定します。
- resume: 対象の行だけを排他します。
- reset-login-failures: 対象の有無を排他なしで確かめた後、ロックの状態の行だけを排他します。
- 行の排他の待ちの上限は 3 秒です。過ぎたら 409 `USER_ADMIN_BUSY`（状態は変わらない。少し待ってやり直す）。suspend でリフレッシュトークンの行の書き込みの待ちが上限（内部DB の既定、約 2 秒）を過ぎたときも、停止を含めて巻き戻して 409 `USER_ADMIN_BUSY` にします（WARN に排他の種類 `REFRESH_TOKEN_ROWS` と例外のクラスの名前だけを出す）。
- 操作した人の確かめ直し（USR-036 の 6）は、grant-admin・revoke-admin・suspend では排他の後の有効な管理者の集合で、resume・reset-login-failures では操作した人の行を読み直して行います。

### USR-039 最後の有効な管理者の保護

- 最後の有効な管理者を無くす操作（その人の管理者の印を外す・利用を止める）は、409 `USER_ADMIN_LAST_ADMIN` で拒否します。画面で操作を隠すことを代わりにしません。
- 2人の管理者が同時に互いの印を外す・互いを止めるときも、有効な管理者は 0 人になりません（後の操作が 409 `USER_ADMIN_LAST_ADMIN`）。
- 自分自身への revoke-admin・suspend は USR-036 の 2（`USER_ADMIN_SELF_OPERATION`）で先に拒否します。

AC（USR-039）:

| Given | When | Then |
|---|---|---|
| 有効な管理者は A と B、B は停止中ではない | A が B を revoke-admin | 204 |
| 有効な管理者は A だけ。C は管理者の印があるが停止中 | A が C を revoke-admin | 409 `USER_ADMIN_TARGET_SUSPENDED`（対象が停止中が先） |
| 有効な管理者は A と B だけ | A が B を revoke-admin した後、B を suspend する | revoke-admin は 204、suspend も 204（B はもう有効な管理者でないため、最後の管理者にならない） |
| 有効な管理者は A と B だけ | A が B を、B が A を、同時に suspend（または revoke-admin） | 先に排他を得た方が 204、後の方が 409 `USER_ADMIN_LAST_ADMIN`。有効な管理者は1人残る |
| 有効な管理者は A だけ | A が A を suspend | 409 `USER_ADMIN_SELF_OPERATION` |

### USR-040 管理者の印を付ける・外す

- grant-admin: 対象の管理者の印を真にします。revoke-admin: 偽にします。どちらもトークンには触れません。
- 印の変更は、変えた直後の次の要求から管理の API の 200／403 に効きます（アクセストークンに印を持たず、要求ごとに内部DB で判定するため。`03-auth.md`）。印を外しても、その利用者のトークンは無効にしません（管理の API だけが 403 になり、ほかの API はそのまま使える）。

AC（USR-040）: A が B の印を外した直後、B が同じアクセストークンで `GET /api/admin/users` を呼ぶと 403 `ACCESS_DENIED`、`GET /api/me/preferences` は 200。

### USR-041 利用を止める・停止を解く

- suspend: 対象を停止にし、同じトランザクションでその利用者のリフレッシュトークンをすべて無効にします。ログインの失敗回数とロックの状態は変えません。止めた直後から、その利用者はログイン・トークンの更新・アクセストークンの認証のすべてで拒否されます（`03-auth.md`）。
- resume: 停止を解きます。無効にしたリフレッシュトークンは戻りません（ログインし直す）。

AC（USR-041）: B を止めると 204、B の既存のアクセストークンでの `GET /api/me/preferences` は 401 `AUTHENTICATION_REQUIRED`、B のリフレッシュトークンでの更新も拒否される。停止を解いた直後、B は正しいパスワードでログインでき、前のリフレッシュトークンは使えないまま。

### USR-042 ログインの失敗回数を戻す

- 対象のロックの状態の失敗回数を 0 にし、解除の予定の時刻を消します（ロック中なら解く）。戻した後は失敗回数を 0 から数え直します（しきい値は `03-auth.md`）。
- 戻すものが無い（`resettable` が偽。ロックの状態の行が無い利用者を含む）ときは 409 `USER_ADMIN_NO_CHANGE` で、行は作りません。
- 自分自身・停止中の利用者にも行えます。

AC（USR-042）: ロック中の利用者に行うと 204、直後に正しいパスワードでログインできる。失敗回数が 0 で解除の予定の時刻も無い利用者に行うと 409 `USER_ADMIN_NO_CHANGE`。

## 8. 自分の設定とパスワード

### USR-043 自分の API の共通の決まり

- `/api/me/**` はログインした利用者なら誰でも使えます（管理者でなくても使え、403 の場面はない）。`/api/` の既定のログイン必須に乗ります。
- 対象はアクセストークンの本人だけで決めます。URL・本文で利用者 ID やメールアドレスを受け取りません（本文に入れても読み捨てる）。
- アクセストークンが無い・無効・停止中の利用者、認証の後に本人の行が無いときは、401 `AUTHENTICATION_REQUIRED` です。

### USR-044 自分の設定を読む `GET /api/me/preferences`

- 応答（200）:

  | 項目 | 型 | 内容 |
  |---|---|---|
  | `displayName` | 文字列 | 氏名 |
  | `language` | 文字列 | `ja`・`en` |
  | `theme` | 文字列 | `light`・`dark`・`system`（`system` は解決せずそのまま） |
  | `fontSize` | 文字列 | `sm`・`md`・`lg` |
  | `displayTimeZone` | 文字列か `null` | 表示のタイムゾーン。未設定でも項目を出し、値は `null` |

- メールアドレス・管理者の印・パスワードのハッシュは返しません。要求ごとに内部DB から読みます。監査は残しません。

### USR-045 自分の設定を保存する `PUT /api/me/preferences`

- 要求:

  | 項目 | 型 | 決まり |
  |---|---|---|
  | `displayName` | 文字列 | USR-006 |
  | `language` | 文字列 | USR-007 |
  | `theme` | 文字列 | USR-007 |
  | `fontSize` | 文字列 | USR-007 |
  | `displayTimeZone` | 文字列か `null`、または項目なし | USR-047 |

- 5つをまとめて検証し、1つでも誤りがあれば何も変えずに 400 `VALIDATION_FAILED`（`fieldErrors`。項目の順は `displayName`・`language`・`theme`・`fontSize`・`displayTimeZone`）。
- 誤りが無ければ、1つの更新で置き換え、200 と保存した値（USR-044 と同じ形）を返します。氏名は前後の空白を除いた値を返します。
- 監査は残しません。

AC（USR-045）:

| 要求 | 結果 |
|---|---|
| `{"displayName":" 花子 ","language":"en","theme":"dark","fontSize":"lg","displayTimeZone":"Asia/Tokyo"}` | 200、`displayName` は `花子`、`displayTimeZone` は `Asia/Tokyo` |
| 上の後に `displayTimeZone` の項目を外して保存 | 200、`displayTimeZone` は `Asia/Tokyo` のまま |
| `"displayTimeZone": null` で保存 | 200、`displayTimeZone` は `null` |
| `{"displayName":"","language":"JA","theme":"dark","fontSize":"xl","displayTimeZone":"+09:00"}` | 400、`fieldErrors` が `displayName`/`REQUIRED`・`language`/`INVALID_VALUE`・`fontSize`/`INVALID_VALUE`・`displayTimeZone`/`INVALID_VALUE` の順。何も変わらない |
| 本文に `"admin": true`・`"email": "x@example.com"` を足す | 管理者の印・メールアドレスは変わらない |
| 本文が JSON でない | 400 `MALFORMED_REQUEST` |

### USR-046 表示の設定の初期値

- 登録の完了で作った利用者: 言語・テーマ・文字の大きさは登録の要求の値、表示のタイムゾーンは `null`。
- 初期管理者: 氏名＝メールアドレス、言語 `ja`、テーマ `system`、文字の大きさ `md`、表示のタイムゾーン `null`。
- ログインとトークンの更新の応答の `user` に、`displayName`・`language`・`theme`・`fontSize` が載ります（形は `03-auth.md`）。

### USR-047 表示のタイムゾーンの値

- 表示のタイムゾーンは、管理の画面と業務データの画面で日時を表示するときの地域です（使い方は `07-business-data.md`・`08-ui.md`）。
- 保存の要求の `displayTimeZone` は次の4つの場合に分けて扱います。

  | 要求の形 | 扱い |
  |---|---|
  | 項目が無い | 保存済みの値を変えない（前の版の画面と互換） |
  | `null` | `null`（ブラウザに合わせる）にする |
  | 文字列 | 長さが 1〜64 文字で、JDK の地域の名前の集合（`ZoneId.getAvailableZoneIds()`）に大文字小文字を区別して**完全一致**するときだけ、そのまま保存する。整形・前後の空白の除去はしない |
  | 文字列でも `null` でもない（数・真偽値・オブジェクト・配列） | 誤り |

- 誤りは `displayTimeZone`・`INVALID_VALUE` です（`REQUIRED` は使わない）。固定の時差（`+09:00`）・`Z`・空の文字列・前後に空白のある名前・集合に無い名前は誤りです。値は応答の誤り・ログに載せません。

AC（USR-047）:

| `displayTimeZone` | 結果 |
|---|---|
| `"Asia/Tokyo"`・`"America/New_York"`・`"Asia/Kathmandu"` | 保存 |
| `"asia/tokyo"` | `INVALID_VALUE` |
| `" Asia/Tokyo"` | `INVALID_VALUE` |
| `"+09:00"`・`"Z"`・`""` | `INVALID_VALUE` |
| 65 文字の文字列 | `INVALID_VALUE` |
| `9`・`true`・`{}` | `INVALID_VALUE` |

### USR-048 パスワードを変える `POST /api/me/password`

- 要求:

  | 項目 | 型 | 決まり |
  |---|---|---|
  | `currentPassword` | 文字列 | 空（`null`・空の文字列）なら `REQUIRED`。長さは入力の誤りにしない |
  | `newPassword` | 文字列 | USR-008 |
  | `newPasswordConfirmation` | 文字列 | USR-008 の確かめ（`newPassword` と完全一致） |

- 判定の順:

  | 順 | 条件 | 応答 | 監査 |
  |---|---|---|---|
  | 1 | 入力の誤り | 400 `VALIDATION_FAILED`（`fieldErrors`。項目の順は `currentPassword`・`newPassword`・`newPasswordConfirmation`） | なし |
  | 2 | 本人の行が無い | 401 `AUTHENTICATION_REQUIRED` | なし |
  | 3 | 今のパスワードが一致しない（UTF-8 で 72 バイトを超える値は照合せずに不一致） | 400 `PASSWORD_CURRENT_MISMATCH` | `PASSWORD_CHANGED`（FAILURE・`CURRENT_PASSWORD_MISMATCH`） |
  | 4 | 照合の後、書き込みまでの間にほかの変更でパスワードが変わっていた | 400 `PASSWORD_CURRENT_MISMATCH`（先に確定した新しいパスワードを上書きしない） | 同上 |
  | 5 | それ以外 | 新しいパスワードの bcrypt のハッシュに置き換えて 204（本文なし） | `PASSWORD_CHANGED`（SUCCESS） |

- 今のパスワードの誤りは、ログインの状態が変わらないため 401 にしません。誤りの回数は制限せず、ログインの失敗回数・ロックにも数えません（受け入れている危険。監査で調べる）。
- 今と同じパスワードへの変更も受け付けます。
- 変えても、発行済みのアクセストークンは有効期限まで使え、ほかの端末を含むリフレッシュトークンもそのまま使えます（ログアウトはしない）。ロックの状態も変えません。
- 監査の `PASSWORD_CHANGED` は、操作した人と対象の利用者の両方に本人を記録します。成功は確定の後に、誤りはその場で残します。
- パスワードの照合とハッシュの計算は、内部DB のトランザクションの外で行います。

AC（USR-048）:

| Given | When | Then |
|---|---|---|
| 今のパスワード P1 | `{"currentPassword":P1,"newPassword":P2,"newPasswordConfirmation":P2}`（P2 は 12 文字） | 204。P2 でログインでき、P1 ではできない。前のアクセストークン・リフレッシュトークンはそのまま使える。監査 `PASSWORD_CHANGED`（SUCCESS） |
| 同上 | 今のパスワードを誤る | 400 `PASSWORD_CURRENT_MISMATCH`、パスワードは変わらない、監査 `PASSWORD_CHANGED`（FAILURE・`CURRENT_PASSWORD_MISMATCH`）、ログインの失敗回数は増えない |
| 同上 | `newPassword` 11 文字・確かめ不一致・`currentPassword` 空 | 400、`fieldErrors` が `currentPassword`/`REQUIRED`・`newPassword`/`TOO_SHORT`・`newPasswordConfirmation`/`MISMATCH` の順。監査なし |
| 同上 | 今のパスワード欄に 73 バイトの値 | 400 `PASSWORD_CURRENT_MISMATCH`（入力の誤りにはならない） |
| 2つの端末が同じ P1 でほぼ同時に P2・P3 へ変える | — | 一方が 204、もう一方は 400 `PASSWORD_CURRENT_MISMATCH`。パスワードは先に確定した方 |

## 9. 秘密と個人情報

### USR-049 応答に載せない値

- どの API の応答（成功の応答を含む）にも、パスワード（平文）・パスワードのハッシュ・招待のトークン・トークンのハッシュ・招待の URL・ロックの判定の内部の値（失敗回数など）を含めません。
- エラー応答の説明文（`detail` など）に、メールアドレス・氏名・トークン・内部の例外の文言・JDBC やメールの部品の例外のメッセージ・SMTP の応答を含めません。
- 管理者だけが見る正常の応答（招待の `email`・`invitedBy`、利用者の一覧の `email`・`displayName`）は例外として値を載せます。登録の完了のリンクの確かめ（USR-021）は、招待された本人に `email` を返します。

### USR-050 ログ・監査・トレースに載せない値

- パスワード（今・新しい・確かめ）・パスワードのハッシュ・招待のトークン・招待の URL・メールアドレス・氏名・利用者の一覧の検索の文字（`q`）・表示のタイムゾーンの入力の値・SMTP の宛先と応答と資格情報は、アプリのログ・監査・トレースの属性・外部へのエクスポートに載せません。メソッドの引数と戻り値をログに出す追跡（TRACE）を有効にしても出ません（追跡は引数と戻り値を宣言の型で一律に伏せる。`01-platform.md` の PLT-064）。
- メールアドレスをログに出す必要があるとき（初期管理者のログ）は、伏せ字（ローカル部の先頭の1文字＋`***`＋`@`＋ドメイン）だけを使います。
- URL の問い合わせの部分（`q`）は、トレースの属性とアクセスの拒否の監査のパスから除きます。
- 内部DB の一意の制約の違反の文（メールアドレスが入る）を、アプリのログに出しません（`01-platform.md` のロガーの設定）。

AC（USR-050）: TRACE を有効にして、招待・登録の完了・パスワードの変更・利用者の一覧の検索を行っても、アプリのログに使ったメールアドレス・トークン・パスワード・検索の文字が1件も出ない。

## 10. 監査の種類の一覧（この文書が残すもの）

| 監査の種類 | 決まり |
|---|---|
| `INITIAL_ADMIN_CREATED`・`INITIAL_ADMIN_RESCUED` | USR-003 |
| `INVITATION_ISSUED`・`INVITATION_RESENT`・`INVITATION_CANCELLED`・`REGISTRATION_COMPLETED`・`REGISTRATION_FAILED` | USR-025 |
| `USER_ADMIN_GRANTED`・`USER_ADMIN_REVOKED`・`USER_SUSPENDED`・`USER_RESUMED`・`LOGIN_FAILURES_RESET` | USR-036・USR-037 |
| `PASSWORD_CHANGED` | USR-048 |

- 監査の行の列（`occurred_at`・`event_type`・`result`・`failure_reason`・`source_ip`・`user_agent`・`trace_id`・`actor_user_id`・`target_user_id`・`target_invitation_id`・`rejection_kind` など）の定義は `09-internal-db.md`、共通の形は `02-errors-security.md` です。
- 利用者の一覧の閲覧・氏名と言語の変更（USR-035）・自分の設定の読み書き（USR-044・USR-045）・リンクの確かめ（USR-021）・メールの送信は、監査に残しません。

## 11. エラーの code の一覧（この文書が使うもの）

| code | 状態 | 使う所 |
|---|---|---|
| `VALIDATION_FAILED` | 400 | 入力の誤り（USR-009・USR-010）。共通の定義（`02-errors-security.md`） |
| `MALFORMED_REQUEST` | 400 | 本文が JSON として読めない。共通の定義 |
| `PASSWORD_CURRENT_MISMATCH` | 400 | USR-048 |
| `AUTHENTICATION_REQUIRED` | 401 | 未認証など。共通の定義（`03-auth.md`） |
| `ACCESS_DENIED` | 403 | 管理者でない・確かめ直しで外れた（USR-036） |
| `USER_NOT_FOUND` | 404 | USR-035・USR-036（グループのメンバーの追加でも使う。`05-roles.md`） |
| `INVITATION_NOT_FOUND` | 404 | USR-014・USR-015 |
| `REGISTRATION_LINK_INVALID` | 404 | USR-021・USR-022 |
| `INVITATION_EMAIL_REGISTERED` | 409 | USR-012 |
| `INVITATION_ALREADY_PENDING` | 409 | USR-012（追加の項目 `invitationId`・`page`） |
| `USER_ADMIN_SELF_OPERATION` | 409 | USR-036 |
| `USER_ADMIN_TARGET_SUSPENDED` | 409 | USR-036 |
| `USER_ADMIN_NO_CHANGE` | 409 | USR-036 |
| `USER_ADMIN_LAST_ADMIN` | 409 | USR-036・USR-039 |
| `USER_ADMIN_BUSY` | 409 | USR-038 |
| `INVITATION_NOT_CONFIGURED` | 503 | USR-012・USR-014（追加の項目 `unavailableReasons`） |

- 説明文（`title`・`detail` など）の日本語と英語の文面、`type` の URL の作り方は `02-errors-security.md` に従います。

## 12. 注（出どころとの食い違い・確かめきれなかった点）

- `PUT /api/me/preferences` の応答: 現行のコードのコメントには「200 と保存した4つ」とある箇所がありますが、実装の応答は `displayTimeZone` を含む5つです。実装を正として USR-045 に5つで書きました。
- 送り直しの応答の `invitedBy`: `docs/users.md` は「招待した管理者」とだけ書いていますが、実装は送り直した管理者ではなく、招待を作った管理者の氏名を返します。実装を正として USR-014 に書きました（監査の操作した人は送り直した管理者）。
- メールアドレスの正規化（USR-005）は前後の U+0020 以下の文字だけを除き、氏名と検索の文字（USR-006・USR-033）は Unicode の White_Space を除きます。範囲が違うのは実装のとおりで、意図した差かは確かめていません。
- 利用者の一覧の検索（USR-033）の大文字小文字を区別しない比べ方は、内部DB の `ILIKE` に預けています。`docs/users.md` には、H2 で `İ`（点つきの大文字の I）を含む検索が同じ文字を含む氏名に当たらない、`ß` と `SS` を別の文字として扱う、という既知の差が書かれています。内部DB を PostgreSQL にしたときに同じ結果になるかは確かめていません。
- JDK の地域の名前の集合（USR-047）は JDK の版で変わりえます。クローンで同じ集合になるかは、使う JDK に依ります。
- 画面の側の入力の確かめ（登録・プリファレンス・パスワードの変更でサーバーと同じ決まりを先に確かめる）と、登録の完了の 400 の `fieldErrors` を画面が読まないことは、`08-ui.md` の担当として書いていません。
