# 06 DSL（YAML）の書式・検証・管理

この文書は、MasterSmith の DSL（利用者が書く YAML。業務データの画面の定義）の**書式**、**信頼できない入力としての読み込み**、**意味の検証**、**DSL の管理の API**（生成・投入・プレビュー・適用・履歴・復元・ダウンロード）、**起動時の読み込み**を定めます。ID の頭は `DSL` です。

- 規範は「振る舞いと外から見える口」です。現行のクラス名（`DslSemanticValidator` など）は、出どころを示すための参考として書きます。
- DSL の各項目が一覧・詳細・入力の画面でどう働くかの**実施**は `07-business-data.md` が定めます。この文書は**意味の定義**までです。
- 担当の外（参照だけ）: エラー応答の形と共通の `code`・共通の監査の列（`02-errors-security.md`）、管理の領域の判定（`03-auth.md`）、メニューの木の作り方と権限（`05-roles.md`）、対象DB の接続とスキーマの写し・値の検査（`07-business-data.md`）、画面の見た目（`08-ui.md`）、内部DB の表（`09-internal-db.md`）。

## 目次

1. 用語
2. 書式（DSL-001〜DSL-016）
3. 読み込みの段と信頼できない入力の上限（DSL-020〜DSL-034）
4. 誤りの形と文言の鍵（DSL-035〜DSL-038）
5. 意味の検証（DSL-039〜DSL-054）
6. 識別・適用中のモデル・起動時の読み込み（DSL-060〜DSL-066）
7. DSL の管理の API（DSL-070〜DSL-089）
8. 既定の DSL の生成（DSL-100〜DSL-112）
9. 監査・指標・ログ（DSL-120〜DSL-124）
10. 実装との食い違いの注・確かめきれなかった点

## 1. 用語

| 用語 | 意味 |
|---|---|
| DSL | 業務データの画面の定義を書いた YAML の文書（UTF-8）。書式の版は 2 |
| 書式の版 | DSL の根の `version`。今のアプリが受け付けるのは `2` だけ |
| 対象DB | 業務データを持つ外部の DB（MySQL・MariaDB・PostgreSQL）。`07-business-data.md` |
| 内部DB | アプリ自身の DB（H2・PostgreSQL）。プレビューと適用の履歴を置く。`09-internal-db.md` |
| プレビュー | 投入・生成・復元で置いた、まだ適用していない DSL。アプリ全体で最大1件 |
| 適用中の DSL | 適用の履歴のうち最も新しい版。権限・メニュー・業務データの画面が使う |
| 識別（`dslHash`） | DSL の本文のバイト列の SHA-256 を 16 進数の小文字 64 文字にしたもの |
| 場所（`path`） | 誤りや警告が指す DSL の中の場所。キーを `.` でつないだ形（例 `schemas.sales.tables.dept_mst.columns.dept_code.list.order`）。並びの要素は 0 から数えた番号 |
| 位置（`line`・`column`） | YAML の本文の行と列（どちらも 1 から数える） |
| 重い処理 | 生成・投入・プレビューの表示・履歴からの戻し。アプリ全体で同時に1つ |

## 2. 書式

### DSL-001 JSON Schema を規範の付録とする

- DSL の構文の規範は、JSON Schema（draft 2020-12）の `backend/src/main/resources/dsl/dsl-schema-v2.json` です。この文書の付録として扱い、全文はここに写しません。
- クローンは、**この JSON Schema を同じ内容（バイト列として同じ）で持ち**、サーバー側の構文の検証に使います（DSL-031）。
- 同じ内容を、ログインなしで `GET /dsl/dsl-schema-v2.json` から返します（画面の静的なファイルとして配る。秘密は含みません）。
  - 応答は 200、`Content-Type` は `application/json` で始まり、`X-Content-Type-Options: nosniff` を付け、`Set-Cookie` を付けません。
  - 本文は正本と文字単位で同じです（ビルドのときに静的なファイルの置き場へ写す場合は、写しが正本と同じことをビルドで確かめます）。
- 書式の版 1 の JSON Schema（`/dsl/dsl-schema-v1.json`）は配りません。

**AC（DSL-001）**

| Given | When | Then |
|---|---|---|
| ログインしていない | `GET /dsl/dsl-schema-v2.json` | 200、`Content-Type: application/json…`、`X-Content-Type-Options: nosniff`、`Set-Cookie` なし、本文が正本と同じで `$schema` が `https://json-schema.org/draft/2020-12/schema` |
| 正本の `$defs.dbType.properties.name` | 読む | `$ref` が `#/$defs/name`、`description` に `int unsigned`・`bigint unsigned`・`PostgreSQL` を含む |

### DSL-002 根の構造

DSL の根は対応表（YAML の mapping）で、次の3つの項目だけを持ちます。ここに無い項目は構文の誤りです（JSON Schema の `additionalProperties: false`。どの対応表も同じ）。

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `version` | 整数 | 必須 | 書式の版。`2` だけ（DSL-030） |
| `menus` | メニューの項目の並び | 必須 | 最上位のメニュー（N 階層。DSL-004）。0 件を許す |
| `schemas` | 対応表（キーはスキーマ名） | 必須 | スキーマ。キーは 1 文字以上。中身は**ちょうど1つ**（意味の検証 DSL-040） |

- DSL に接続先・ユーザー名・パスワード・JDBC の URL など**対象DB の接続情報を書く項目はありません**。書けば書式に無い項目として構文の誤りになり、その値は誤りの埋める値にも入りません（DSL-036）。対象DB の接続情報は設定（環境変数）だけから受け取ります（`07-business-data.md`）。
- DSL の中の `$ref` も書式に無い項目として構文の誤りになり、その URL を取りに行きません（DSL-031）。

見本（`backend/src/test/resources/cherry/mastersmith/dsl/valid-sample.yaml` から抜粋。検証を通る形）:

```yaml
version: 2
menus:
  - label: { ja: 基本マスタ, en: Basic masters }
    icon: folder
    items:
      - label: { ja: 組織, en: Organization }
        items:
          - label: { ja: 部署, en: Departments }
            table: { schema: sales, name: dept_mst }
          - label: { ja: 社員, en: Employees }
            table: { schema: sales, name: emp_mst }
  - label: { ja: 社員の一覧, en: Employee list }
    table: { schema: sales, name: emp_view }
schemas:
  sales:
    label: { ja: 販売, en: Sales }
    tables:
      dept_mst:
        label: { ja: 部署, en: dept_mst }
        view: false
        primaryKey: [dept_code]
        foreignKeys: []
        columns:
          dept_code:
            label: { ja: 部署コード, en: dept_code }
            dbType: { name: VARCHAR, length: 10, precision: null, scale: null, nullable: false }
            formPart: text
            search: { enabled: true, operator: EQUALS, default: null, collapsed: false }
            list: { visible: true, order: 1, width: null, sortable: true, defaultSort: ASC, format: null }
            detail: { visible: true }
            validations:
              - { type: required, origin: DB }
              - { type: maxLength, value: 10, origin: DB }
              - { type: pattern, value: "^[A-Z0-9]+$", origin: MANUAL, message: { ja: 英大文字と数字, en: Upper case and digits } }
            options: null
          kind:
            label: { ja: 区分, en: kind }
            dbType: { name: CHAR, length: 1, nullable: false }
            formPart: select
            search: { enabled: true, operator: CHOICE, collapsed: true }
            list: { visible: false, sortable: false }
            detail: { visible: true }
            validations: []
            options:
              source: FIXED
              items:
                - { value: "1", label: { ja: 本社, en: Head office } }
                - { value: "2", label: { ja: 支社, en: Branch } }
      emp_mst:
        label: { ja: 社員, en: emp_mst }
        view: false
        primaryKey: [emp_no]
        foreignKeys:
          - { columns: [dept_code], referencedTable: dept_mst, referencedColumns: [dept_code] }
        columns:
          # … emp_no（number）・dept_code（select / REFERENCE）・boss_dept（lookup / LOOKUP）・joined_on（date）
      emp_view:
        label: { ja: 社員の一覧, en: emp_view }
        view: true
        primaryKey: []
        foreignKeys: []
        columns:
          # …
```

### DSL-003 表示名（`displayName`）

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `ja` | 文字列 | 必須 | 日本語の表示名 |
| `en` | 文字列 | 必須 | 英語の表示名 |

- `ja`・`en` とも項目は必須ですが、**空の文字列を許します**。空の文字列（と空白だけの文字列）は「未設定」として扱います。
  - プレビューの要約で、未設定の場所を言語ごとに1件として数えます（DSL-085）。
  - 画面での表示は、表示の言語の名前 → もう一方の言語の名前 → 物理名 の順に、空でない最初のものを使います（実施は `07-business-data.md`・`05-roles.md`・`08-ui.md`）。
- 表示名を使う場所: スキーマの `label`、メニューの項目の `label`、テーブルの `label`、カラムの `label`、固定の選択肢の `label`、バリデーションの `message`（`message` は対応表か `null`。対応表なら `ja`・`en` とも必須）。

**AC（DSL-003）**

| 入力 | 期待 |
|---|---|
| `label: { ja: 部署, en: "" }` | 検証を通る。要約の `missingDisplayNames` に `{path: "….label", language: "en"}` が1件 |
| `label: { ja: "  ", en: dept }` | 検証を通る。`ja` が未設定として1件 |
| `label: { ja: 部署 }` | 構文の誤り `dsl.syntax.required`（埋める値 `en`） |

### DSL-004 メニューの項目（`menus[]`・`items[]`）

| 項目 | 型 | 必須 | 既定 | 意味 |
|---|---|---|---|---|
| `label` | 表示名 | 必須 | — | メニューに出す名前 |
| `icon` | 文字列か `null` | 任意 | `null` | アイコンの名前。許した名前の一覧にあり `list` でなければその名前を使い、それ以外は種類ごとの既定のアイコン（実施は `05-roles.md`・`08-ui.md`） |
| `table` | `{schema, name}` か `null` | 任意 | `null` | 紐付くテーブル（スキーマ名とテーブル名の組。どちらも 1 文字以上の文字列で、ほかの項目を持てない） |
| `items` | メニューの項目の並びか `null` | 任意 | `null` | 子の項目（まとまり） |

- 項目は「テーブルを指す項目」か「子を持つまとまり」か、その両方です。どちらも持たない項目は意味の誤り（DSL-042）。
- 深さは `menus` の直下を 1 段目とし、項目1つを1段と数えて **5 段まで**（DSL-043）。
- 版 1 の形（`table: dept_mst` のような名前だけ）は構文の誤りです。

### DSL-005 スキーマとテーブル

スキーマ（`schemas.<スキーマ名>`）:

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `label` | 表示名 | 必須 | スキーマの表示名 |
| `tables` | 対応表（キーはテーブルの物理名、1 文字以上） | 必須 | テーブル・ビュー。0 件を許す |

- スキーマ名は対象DB の設定のスキーマ名（MySQL・MariaDB ではデータベース名）と同じにします。違う名前でも検証は通り、照合の警告 `SCHEMA_MISMATCH` が1件出ます（DSL-087）。

テーブル（`schemas.<s>.tables.<テーブル名>`）:

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `label` | 表示名 | 必須 | テーブルの表示名 |
| `view` | 真偽値 | 必須 | ビューなら `true` |
| `primaryKey` | 名前（1 文字以上）の並び | 必須 | 主キーのカラム（0 件を許す。0 件のテーブル・ビューの行の更新・削除はサーバー側で拒否する。`07-business-data.md`） |
| `foreignKeys` | 外部キーの並び | 必須 | 外部キー（DSL-006）。0 件を許す |
| `columns` | 対応表（キーはカラムの物理名、1 文字以上） | 必須 | カラム（DSL-007）。**1 件以上** |

- 名前（スキーマ名・テーブル名・カラム名）は大文字・小文字を区別して照らします。

### DSL-006 外部キー（`foreignKeys[]`）

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `columns` | 名前の並び（1 件以上） | 必須 | このテーブルのカラム |
| `referencedTable` | 名前 | 必須 | 参照の先のテーブル名（**同じスキーマの中**） |
| `referencedColumns` | 名前の並び（1 件以上） | 必須 | 参照の先のカラム |

- 参照の先のテーブル・カラムが DSL に無ければ意味の誤り（DSL-044・DSL-045）。

### DSL-007 カラム（`columns.<カラム名>`）

| 項目 | 型 | 必須 | 既定 | 意味 |
|---|---|---|---|---|
| `label` | 表示名 | 必須 | — | カラムの表示名（一覧の見出し・詳細と入力の項目名） |
| `dbType` | DSL-008 | 必須 | — | DB 上の型 |
| `formPart` | 列挙 | 必須 | — | 入力の部品（下の表） |
| `search` | DSL-010 | 必須 | — | 検索の項目の設定 |
| `list` | DSL-011 | 必須 | — | 一覧の列の設定 |
| `detail` | DSL-012 | 必須 | — | 詳細の設定 |
| `validations` | DSL-013 の並び | 必須 | — | バリデーション（0 件を許す） |
| `options` | DSL-014 か `null` | 任意 | `null` | 選択肢の出どころ |

`formPart` の値（11 種）:

| 値 | 意味（画面の入力の部品） | 選択肢（`options.source`） |
|---|---|---|
| `text` | 1行の文字の入力 | 無し |
| `textarea` | 複数行の文字の入力 | 無し |
| `checkbox` | チェックボックス（真偽値） | 無し |
| `switch` | スイッチ（真偽値） | 無し |
| `radio` | ラジオボタン | `FIXED` か `REFERENCE` |
| `select` | 選択の一覧 | `FIXED` か `REFERENCE` |
| `date` | 日付の入力 | 無し |
| `datetime` | 日時の入力（画面は `YYYY-MM-DD HH:mm:ss` の文字の入力。`07-business-data.md`） | 無し |
| `number` | 数の入力 | 無し |
| `password` | 伏せた文字の入力 | 無し |
| `lookup` | 参照ピッカー（別のテーブルを検索して選ぶ） | `LOOKUP` |

- `formPart` と `options` の組が上の表に合わなければ意味の誤り（DSL-048）。

### DSL-008 DB 上の型（`dbType`）

| 項目 | 型 | 必須 | 既定 | 意味 |
|---|---|---|---|---|
| `name` | 名前（1 文字以上） | 必須 | — | DB 上の型の名前（例 `varchar`・`int4`・`decimal`・`int unsigned`）。大文字・小文字は問わない |
| `length` | 0〜2147483647 の整数か `null` | 任意 | `null` | 長さ |
| `precision` | 0〜2147483647 の整数か `null` | 任意 | `null` | 精度（数）。日時・時刻では秒の端数の桁 |
| `scale` | 0〜2147483647 の整数か `null` | 任意 | `null` | 小数の桁 |
| `nullable` | 真偽値 | 必須 | — | NULL を許すなら `true` |

- 書き込みの値の型と範囲の判定（`07-business-data.md`）は `dbType.name`（と `precision`）を読みます。
- 照合の警告（DSL-087）は、`name` を大文字・小文字を区別せずに比べ、`length`・`precision`・`scale` は DSL に書いたもの（`null` でないもの）だけを比べます。

### DSL-009 整数の型の名前と符号（`unsigned`）

- MySQL・MariaDB の符号なしの整数は、`dbType.name` に `unsigned` を付けて `tinyint unsigned`・`smallint unsigned`・`mediumint unsigned`・`int unsigned`・`bigint unsigned` のように書きます。`int(10) unsigned` のように括弧の後ろに書いた形も同じ意味に読みます。`unsigned` は語として（前後が空白か端）含まれていれば印とみなします。
- 名前に `unsigned` を含む整数の列は、**0 以上、その型の符号なしの上限まで**を受け付けます。
- 名前に `unsigned` を含まない整数の列は、**符号つきの下限から符号なしの上限まで**を受け付けます（符号なしの列の名前を `int` のままにした既存の DSL を壊さないため）。ただし PostgreSQL の型（`int2`・`int4`・`int8`）は符号つきの範囲だけです。
- PostgreSQL には符号なしの型が無く、`unsigned` を付けません。
- 範囲の外は 400 `VALIDATION_FAILED`（理由 `OUT_OF_RANGE`）。範囲の判定の実施と表は `07-business-data.md` です。参考として範囲を示します。

| 型の名前（`unsigned` なし） | 受け付ける範囲 | 型の名前（`unsigned` あり） | 受け付ける範囲 |
|---|---|---|---|
| `tinyint` | -128〜255 | `tinyint unsigned` | 0〜255 |
| `smallint` | -32768〜65535 | `smallint unsigned` | 0〜65535 |
| `mediumint` | -8388608〜16777215 | `mediumint unsigned` | 0〜16777215 |
| `int`・`integer` | -2147483648〜4294967295 | `int unsigned`・`integer unsigned` | 0〜4294967295 |
| `bigint` | -9223372036854775808〜18446744073709551615 | `bigint unsigned` | 0〜18446744073709551615 |
| `int2` | -32768〜32767 | — | — |
| `int4` | -2147483648〜2147483647 | — | — |
| `int8` | -9223372036854775808〜9223372036854775807 | — | — |

**AC（DSL-009）**

| `dbType.name` | 書き込む値 | 期待 |
|---|---|---|
| `int unsigned` | `0`・`4294967295` | 受け付ける |
| `int unsigned` | `-1`・`4294967296` | 400 `VALIDATION_FAILED`（`OUT_OF_RANGE`） |
| `int(10) unsigned` | `-1` | 400 `VALIDATION_FAILED`（`OUT_OF_RANGE`） |
| `int` | `-2147483648`・`4294967295` | 受け付ける（対象DB が拒めば 409 `BUSINESS_SAVE_REJECTED`。`07-business-data.md`） |
| `tinyint unsigned` | `255` / `256` | 受け付ける / 400 |

### DSL-010 検索の設定（`search`）

| 項目 | 型 | 必須 | 既定 | 意味 |
|---|---|---|---|---|
| `enabled` | 真偽値 | 必須 | — | 検索の項目に出すか |
| `operator` | `EQUALS`・`CONTAINS`・`RANGE`・`CHOICE`・`IN` か `null` | `enabled: true` なら必須（`null` 不可） | `null` | 比べ方 |
| `default` | 文字列か `null` | 任意 | `null` | 検索の項目の初期値 |
| `collapsed` | 真偽値 | 必須 | — | 折りたたみの欄に置くか（検索の項目がすべて `collapsed` なら検索の欄を閉じて始める。`08-ui.md`） |

比べ方の意味（実施は `07-business-data.md`）:

| 値 | 意味 |
|---|---|
| `EQUALS` | 完全一致 |
| `CONTAINS` | 部分一致（`LIKE '%…%'`。索引が効かず表の全部を読むため、行の多い表の文字のカラムでは `EQUALS` にするか `enabled: false` にする。JSON Schema の説明にも同じ注意がある） |
| `RANGE` | 範囲（下限と上限） |
| `CHOICE` | 選択肢から1つ |
| `IN` | 選択肢から複数 |

**AC（DSL-010）**: `search: { enabled: true, collapsed: false }`（`operator` なし）→ 構文の誤り `dsl.syntax.required`（埋める値 `operator`）。`search: { enabled: true, operator: null, collapsed: false }` → 構文の誤り（`operator` が列挙の外）。`search: { enabled: false, collapsed: false }` → 通る。

### DSL-011 一覧の設定（`list`）

| 項目 | 型 | 必須 | 既定 | 意味 |
|---|---|---|---|---|
| `visible` | 真偽値 | 必須 | — | 一覧の列に出すか |
| `order` | 1〜2147483647 の整数か `null` | `visible: true` なら必須（1 以上の整数） | `null` | 列の並び順（小さい順）。テーブルの中で重ならない（DSL-047） |
| `width` | 1〜2147483647 の整数か `null` | 任意 | `null` | 列の幅（現行の画面は表の部品の列の幅に数のまま渡す。`null` は部品の既定） |
| `sortable` | 真偽値 | 必須 | — | 列の見出しで並べ替えできるか |
| `defaultSort` | `ASC`・`DESC` か `null` | 任意 | `null` | 一覧の既定の並べ替え |
| `format` | `DATE`・`DATETIME`・`TIME`・`NUMBER_GROUPED`・`BOOLEAN_YES_NO`・`BOOLEAN_ON_OFF` か `null` | 任意 | `null` | 一覧の値の書式（日付・日時・時刻・桁区切り・はい/いいえ・オン/オフ） |

**AC（DSL-011）**: `list: { visible: true, sortable: true }` → `dsl.syntax.required`（`order`）。`list: { visible: true, order: 0, sortable: true }` → `dsl.syntax.minimum`（埋める値 `1`、`0`）。`list: { visible: false, sortable: false }` → 通る。`width: 0` → `dsl.syntax.minimum`。

### DSL-012 詳細の設定（`detail`）

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `visible` | 真偽値 | 必須 | 詳細の画面に出すか |

### DSL-013 バリデーション（`validations[]`）

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `type` | `required`・`minLength`・`maxLength`・`min`・`max`・`pattern`・`unique` | 必須 | 種類 |
| `value` | 種類による（下の表） | 種類による | 値 |
| `origin` | `DB`・`MANUAL` | 必須 | 出どころ（DB から導いた／人が足した） |
| `message` | 表示名か `null` | 任意 | 誤りのときの文言（言語ごと） |

| `type` | `value` | 意味（実施は `07-business-data.md`） |
|---|---|---|
| `required` | 書けない | 必須 |
| `unique` | 書けない | 一意 |
| `minLength`・`maxLength` | 必須。0〜2147483647 の整数 | 文字の長さの下限・上限 |
| `min`・`max` | 必須。数（整数か小数） | 値の下限・上限 |
| `pattern` | 必須。文字列 | 正規表現（1,000 文字まで、正しい正規表現。DSL-051） |

- `min` ≦ `max`、`minLength` ≦ `maxLength` でなければ意味の誤り（DSL-050）。

**AC（DSL-013）**: `{ type: required, value: 1, origin: DB }` → 構文の誤り（`value` を書けない。`dsl.syntax.invalid`、埋める値 `not`）。`{ type: maxLength, origin: DB }` → `dsl.syntax.required`（`value`）。`{ type: minLength, value: -1, origin: MANUAL }` → `dsl.syntax.minimum`。`{ type: min, value: "a", origin: MANUAL }` → `dsl.syntax.type`。

### DSL-014 選択肢の出どころ（`options`）

`options` は対応表か `null`（`null` と書かないことは同じ意味で「無い」）。

| 項目 | 型 | 必須 | 意味 |
|---|---|---|---|
| `source` | `FIXED`・`REFERENCE`・`LOOKUP` | 必須 | 出どころ |
| `items` | `{value: 文字列, label: 表示名}` の並び（1 件以上） | `FIXED` で必須 | 固定の選択肢。`value` は重ならない（DSL-049） |
| `table` | 名前 | `REFERENCE`・`LOOKUP` で必須 | 参照の先のテーブル（**同じスキーマの中**） |
| `valueColumn` | 名前 | `REFERENCE`・`LOOKUP` で必須 | 値にするカラム（参照の先） |
| `labelColumn` | 名前 | `REFERENCE` で必須（`LOOKUP` では任意） | 表示にするカラム（参照の先） |
| `lookupSearch` | `{column: 名前, operator: 比べ方}` の並び（1 件以上） | `LOOKUP` で必須 | 参照ピッカーの検索の項目 |
| `lookupList` | `{column: 名前, order: 1 以上の整数}` の並び（1 件以上） | `LOOKUP` で必須 | 参照ピッカーの一覧の列 |

- 出どころに要らない項目（例 `FIXED` の `table`）は構文の誤りにはなりません（JSON Schema で禁止していない）。意味の検証も、`FIXED` では `items` だけを確かめます。
- 参照の先のテーブル・カラムが DSL に無ければ意味の誤り（DSL-044・DSL-045）。`REFERENCE`・`LOOKUP` の画面での働き（他テーブル参照）は `07-business-data.md` です。

### DSL-015 YAML の値の読み方（暗黙の型）

- YAML は 1.1 の暗黙の型で読み、JSON の値にしてから JSON Schema で検証します。
  - `null`・`~`・空の値 → `null`
  - `true`・`false`・`yes`・`no`・`on`・`off`（大文字・小文字を問わない。YAML 1.1 の真偽値の書き方）→ 真偽値。`yes`・`on`・`true` が真
  - 整数（符号、`_` の区切り、`0b` の 2 進、`0x` の 16 進、先頭 `0` の 8 進を含む）→ 整数
  - 小数 → 数
  - 60 進の書き方（`1:30` など）・無限大・非数・日付の形 → **文字列**のまま
- そのため、文字として書く `yes`・`no`・`on`・`off` などは `"yes"` のように引用符で囲みます（囲まなければ型の誤り）。
- マージのキー（`<<`）は展開しません（ふつうのキーとして扱うため、書式に無い項目の誤りになります）。

**AC（DSL-015）**: `formPart: on` → `dsl.syntax.enum`（値 `true`）。`value: "yes"`（固定の選択肢）→ 文字列 `yes` として通る。`version: 0x2` → 整数 2 として通る。

### DSL-016 版 1 の扱い

- 書式の版 1（`tables` を根に平らに置く形）は読み替えません。`version: 1` は書式の版の誤り（DSL-030）で、文言は「書式の版 1 は使えません。…既定の DSL を生成し直すと版 2 で得られます。」の専用の文言です（DSL-038）。

## 3. 読み込みの段と信頼できない入力の上限

DSL は、画面から投入されたもの・履歴から戻すもの・内部DB に保存してあるもの・アプリが生成したもののどれも、**信頼できない入力**として同じ段の順で読みます。

### DSL-020 段の順と、誤りを返す単位

段の順は次のとおりです。ある段で誤りが見つかれば、**その段の誤りだけ**を返し、後の段には進みません。

| 順 | 段 | 誤りの数 |
|---|---|---|
| 1 | 大きさ（DSL-021） | 1件 |
| 2 | 読み込み: 文字コード（DSL-023）→ 1行の長さ（DSL-022）→ YAML の構文・入れ子の深さ・別名・タグ（DSL-024〜DSL-028）→ 重複キー・展開後の節の数（DSL-027・DSL-029） | 最初に見つかった1件 |
| 3 | 書式の版（DSL-030） | 1件 |
| 4 | 構文（JSON Schema。DSL-031） | 見つかったものすべて（同じ誤りは1件にまとめる） |
| 5 | 意味（DSL-040〜DSL-052） | 見つかったものすべて（件数の上限なし） |

- 誤りがなければ、本文のバイト列から識別（DSL-060）を求め、変更できないモデルを作ります。
- 上限の値（規範）:

| 上限 | 値 | 数え方 | ちょうど |
|---|---|---|---|
| 本文の大きさ | **10,485,760 バイト**（10MB） | 受け取ったバイト列の長さ | 受け付ける |
| 1行の長さ | **65,536 文字** | UTF-8 を解読した後のコードポイントの数。改行（LF・CR・CRLF は1つ）は数えない。コメントの行も数える | 受け付ける |
| 入れ子の深さ | **50** | 文書の根から数えた対応表と並びの段の数（根の対応表が 1 段目） | 受け付ける |
| コレクションを指す別名の数 | **100** | 対応表・並びを指す別名（`*name`）の出現の数。文字などの単独の値を指す別名は数えない | 受け付ける |
| 別名を展開した後の節の数 | **1,000,000** | 別名を展開した木の、キーと値の節の数 | 受け付ける |
| `pattern` の長さ | **1,000 文字** | コードポイントの数 | 受け付ける |
| `pattern` の確かめの時間 | **100 ミリ秒** | 1件の組み立ての待ち | — |
| 誤りに埋める値の長さ | **100 文字** | コードポイントの数。超えた分は切る | — |

### DSL-021 本文の大きさ

- 本文が 10,485,760 バイトを超えたら、**読まずに**拒否します。種類 `SIZE_LIMIT`、鍵 `dsl.limit.size`、埋める値は上限のバイト数 `10485760`。行・列・場所は無し。
- 投入の API では、この段より先に要求の本文の上限（DSL-072）で 413 になります。

**AC（DSL-021）**

| 本文の大きさ | 期待 |
|---|---|
| 10,485,760 バイト（ほかは正しい DSL） | 大きさの誤りにならない |
| 10,485,761 バイト（読み込みの口に直接渡す。例: 履歴の本文・投入の上限を設定で上げたとき） | `SIZE_LIMIT`・`dsl.limit.size`（`10485760`）の1件、位置なし |

### DSL-022 1行の長さ

- UTF-8 を解読した後、YAML として読む前に、各行のコードポイントの数を数えます。65,536 を超える最初の行で止め、種類 `SIZE_LIMIT`、鍵 `dsl.limit.line`、埋める値は上限 `65536`、位置は**その行**と**列 65,537**、場所は無し。
- 本文の中身は誤りに入れません。

**AC（DSL-022）**

| 入力 | 期待 |
|---|---|
| 3 行目がちょうど 65,536 文字（コメントの行でも） | 1行の長さの誤りにならない |
| 3 行目が 65,537 文字 | `SIZE_LIMIT`・`dsl.limit.line`、`line: 3`・`column: 65537`、`path: null` |
| サロゲートの組の文字（例 U+1F600）を 65,536 個並べた行 | 誤りにならない（1文字を1と数える） |
| 1行目 65,537 文字、2行目も超える | 誤りは1件（1行目） |

### DSL-023 文字コード

- 本文は UTF-8 として厳密に解読します。不正なバイト列があれば、種類 `SYNTAX`、鍵 `dsl.yaml.encoding`、位置・場所は無し。
- 先頭の BOM（U+FEFF）は取り除いてから読みます。

**AC（DSL-023）**: 本文に `0xC3 0x28` を含む → `SYNTAX`・`dsl.yaml.encoding`、位置なし。先頭に BOM のある正しい DSL → 通る。

### DSL-024 YAML として読めない

- 字下げの誤り・閉じていない引用符・**複数の文書**（`---` で区切った2つ目の文書）など、YAML として読めないときは、種類 `SYNTAX`、鍵 `dsl.yaml.malformed`。位置は読み込みの部品が示す位置（得られなければ無し）、場所は無し。
- 対応表のキーが単独の値（文字・数など）でない（並びや対応表をキーにしている）ときは、種類 `SYNTAX`、鍵 `dsl.yaml.keyNotScalar`、位置はそのキーの位置、場所はそのキーを持つ対応表の場所（根なら無し）。
- 空の文書（0 バイト、コメントだけ）は読み込みの段を通り、書式の版の段で `dsl.version.missing`（DSL-030）になります。
- 読み込みには、YAML の木を作る部品だけを使い、**任意の型（言語のクラス）を作る仕組みを使いません**。

**AC（DSL-024）**: `version: 2\n---\nversion: 2\n` → `SYNTAX`・`dsl.yaml.malformed`。`? [a, b]\n: 1\n` → `SYNTAX`・`dsl.yaml.keyNotScalar`。

### DSL-025 入れ子の深さ

- 対応表・並びの開始ごとに段を数え、50 を超えた開始の位置で止めます。種類 `DEPTH_LIMIT`、鍵 `dsl.limit.depth`、埋める値 `50`、位置はその対応表・並びの開始の位置、場所は無し。

**AC（DSL-025）**

| 入力 | 期待 |
|---|---|
| 根を含めて 50 段の入れ子（例 `a: [[[ … ]]]` で合計 50） | 深さの誤りにならない（後の段の誤りになるのは構わない） |
| 51 段 | `DEPTH_LIMIT`・`dsl.limit.depth`（`50`）の1件、位置あり |

### DSL-026 別名（アンカー）の数

- 対応表・並びにつけたアンカー（`&name`）を指す別名（`*name`）の出現を数え、100 を超えた別名の位置で止めます。種類 `ALIAS_LIMIT`、鍵 `dsl.limit.alias`、埋める値 `100`、場所は無し。
- 文字などの単独の値を指す別名は数えません（展開後の節の数 DSL-027 には数えます）。

**AC（DSL-026）**: 並びのアンカー1つをちょうど 100 回参照 → 別名の数の誤りにならない。101 回 → `ALIAS_LIMIT`・`dsl.limit.alias`（`100`）、位置は 101 個目の別名。単独の値のアンカーを 1,000 回参照 → 別名の数の誤りにならない。

### DSL-027 別名を展開した後の節の数・自分自身を含む別名

- 別名を展開して木を作るとき、キーと値の節を数え、1,000,000 を超えた節で止めます（別名の展開の爆発を止める）。種類 `ALIAS_LIMIT`、鍵 `dsl.limit.expandedNodes`、埋める値 `1000000`、位置はその節の位置（別名で参照した中なら、参照を書いた位置）、場所は無し。
- 自分自身を含む別名（展開が終わらない）は、種類 `ALIAS_LIMIT`、鍵 `dsl.limit.recursiveAlias`、埋める値なし。
- どちらも、処理が止まらない・メモリを使い尽くすことなく、誤りを返します。

**AC（DSL-027）**: いわゆる「billion laughs」（10 個の並びをそれぞれ前の並びの別名 10 個で作る 9 段）→ `ALIAS_LIMIT`（`dsl.limit.expandedNodes` か `dsl.limit.alias`）で拒否され、応答が返る。展開した節がちょうど 1,000,000 → この誤りにならない。

### DSL-028 タグ

- 明示のタグは**すべて**拒否します（`!!str`・`!!int`・`!!java…`・`!!python…` などの型の指定、`!custom` のような独自のタグ、`!` だけのもの。対応表・並び・単独の値のどれにつけても）。種類 `FORBIDDEN_TAG`、鍵 `dsl.tag.forbidden`、埋める値は書かれたタグ（先頭 100 文字）、位置はその節の位置、場所は無し。
- タグによって型（言語のオブジェクト）が作られることはありません。

**AC（DSL-028）**: `version: !!int 2` → `FORBIDDEN_TAG`（埋める値 `tag:yaml.org,2002:int`）。`x: !!javax.script.ScriptEngineManager [...]` → `FORBIDDEN_TAG`、クラスは作られない。`label: !custom {ja: a, en: b}` → `FORBIDDEN_TAG`。

### DSL-029 重複キー

- 1つの対応表の中で同じキー（キーの文字として同じもの）が重なれば、**2回目のキー**の位置で止めます。後の値で上書きしません。種類 `DUPLICATE_KEY`、鍵 `dsl.key.duplicate`、埋める値はキー（先頭 100 文字）、場所はそのキーの場所。

**AC（DSL-029）**: `version: 2\nversion: 2\n` → `DUPLICATE_KEY`・`path: version`・`line: 2`・`column: 1`。別名で参照した対応表の中で重なるときも、同じく誤り。

### DSL-030 書式の版

- 根の `version` を、構文の検証の前に確かめます。場所は `version`、位置は `version` のキーの位置（無ければ無し）。
  - 無い（根が対応表でない・空の文書を含む）、または `null` → 種類 `UNSUPPORTED_VERSION`、鍵 `dsl.version.missing`、埋める値 `2`。
  - 整数の `2` 以外（`1`・`3`・`2.0`・`"2"`・並び・対応表など）→ 種類 `UNSUPPORTED_VERSION`、鍵 `dsl.version.unsupported`、埋める値は書かれた値（先頭 100 文字。並びは `array`、対応表は `object`）と `2`。

**AC（DSL-030）**

| 入力の `version` | 期待 |
|---|---|
| `2` | 通る |
| `1` | `dsl.version.unsupported`（`1`,`2`）。文言は版 1 の専用の文言（DSL-038） |
| `2.0` | `dsl.version.unsupported`（`2.0`,`2`） |
| `"2"` | `dsl.version.unsupported`（`2`,`2`） |
| 無し | `dsl.version.missing`（`2`）、`path: version`、位置なし |
| 空の本文 | `dsl.version.missing` |

### DSL-031 構文（JSON Schema）

- 読み込んだ値を、DSL-001 の JSON Schema で検証します。見つかった誤りをすべて返します（種類 `SYNTAX`）。
- 検証器は**同梱の JSON Schema だけ**を起動時に1回読み、組み立てたものを使い回します。**外部の参照（`$ref` の URL）を取りに行かない設定**にします。外部を指す `$ref` を含む JSON Schema は、取りに行かずに組み立ての時点で失敗させます（アプリの起動の失敗）。
- JSON Schema のキーワードから文言の鍵への対応（埋める値の順）:

| キーワード | 鍵 | 場所 | 埋める値 |
|---|---|---|---|
| `required` | `dsl.syntax.required` | 項目を持つべき対応表の場所（根なら無し） | 無い項目の名前 |
| `additionalProperties` | `dsl.syntax.unknownProperty` | その項目の場所 | 項目の名前（先頭 100 文字）。**値は埋めない** |
| `type` | `dsl.syntax.type` | 値の場所 | 求める型（並びは `,` でつなぐ。例 `integer,null`）、書かれた値 |
| `enum`・`const` | `dsl.syntax.enum` | 値の場所 | 書かれた値、許される値（`,` でつなぐ） |
| `minimum` | `dsl.syntax.minimum` | 値の場所 | 下限、書かれた値 |
| `maximum` | `dsl.syntax.maximum` | 値の場所 | 上限、書かれた値 |
| `minLength` | `dsl.syntax.minLength` | 値の場所 | 最小の文字数 |
| `minItems`・`minProperties` | `dsl.syntax.minItems` | 値の場所 | 最小の件数 |
| そのほか（`not` など） | `dsl.syntax.invalid` | 値の場所 | キーワード |

- 「書かれた値」は、文字・数・真偽値・`null` はその値の文字（先頭 100 文字。`null` は `null`）、対応表は `object`、並びは `array` とし、中身を埋めません。
- 位置は、場所の位置（対応表の項目はキーの位置、並びの要素は要素の位置）。別名で参照した値の中の誤りは、参照を書いた位置で示します。

**AC（DSL-031）**

| 入力 | 期待 |
|---|---|
| 正しい見本（`valid-sample.yaml`） | 構文の誤りなし |
| テーブルの `label` が無く、同じテーブルの `view: "no"`（引用符つきの文字） | 2件（`dsl.syntax.required`・`dsl.syntax.type`）を、それぞれ行・列・場所つきで |
| スキーマの下に `url: jdbc:mysql://db.example.com/x`・`password: dummy-value` | `dsl.syntax.unknownProperty` が2件。埋める値は `url`・`password` だけで、値（URL・`dummy-value`）はどの誤りにも入らない |
| 根に `$ref: "http://…/dsl.json"`、カラムに `$ref: "…"` | `dsl.syntax.unknownProperty` が `$ref` と `schemas.sales.tables.emp_mst.columns.joined_on.$ref` の2件。その URL への要求は 0 回 |
| 外部の URL を `$ref` で指す JSON Schema で検証器を組む | 組み立てで失敗し、その URL への要求は 0 回 |
| 200 文字の未知の値の `formPart` | `dsl.syntax.enum` の埋める値は先頭 100 文字 |

### DSL-032 投入の経路によらず同じ検証

- 画面からの投入（アップロード・貼り付け）、履歴からの戻し、プレビューの表示と適用の前の読み直し、生成した DSL の確かめ、起動時の読み込みは、どれもこの段の順（DSL-020）で検証します。起動時の読み込みだけ、意味の検証からメニューの深さを外します（DSL-053）。
- 画面での確かめ（大きさの案内など）はサーバー側の検証の代わりにしません。

### DSL-033 読み込みの上限の値を二重に守る

- 深さ・別名の数・大きさの上限は、YAML の部品の設定にも同じ値で置いて二重に守ります（参考。どちらで止まっても、返す誤りの種類・位置・鍵は DSL-021〜DSL-029 のとおりであること）。

### DSL-034 部品の例外の文言を出さない

- YAML・JSON Schema の部品の例外の文言は、誤りにも応答にもログにも入れません。誤りは「種類・位置・場所・文言の鍵・埋める値」だけで表します（`project.md` の Forbidden: JDBC・YAML・JSON Schema の部品の例外の文言をエラー応答に含めない）。

## 4. 誤りの形と文言の鍵

### DSL-035 誤りの形（`DslError`）

| 項目 | 型 | 意味 |
|---|---|---|
| `kind` | `SIZE_LIMIT`・`DEPTH_LIMIT`・`ALIAS_LIMIT`・`FORBIDDEN_TAG`・`DUPLICATE_KEY`・`UNSUPPORTED_VERSION`・`SYNTAX`・`SEMANTIC` | 誤りの種類（DslErrorKind） |
| `line` | 1 以上の整数か `null` | 行（`line` と `column` は両方あるか両方無いか） |
| `column` | 1 以上の整数か `null` | 列 |
| `path` | 文字列か `null` | 場所（点でつないだ形。根は `null`） |
| 文言の鍵 | 文字列 | `dsl.` で始まる鍵（DSL-037） |
| 埋める値 | 文字列の並び | 文言の `{0}`・`{1}` … に順に埋める値 |

- 場所は内部では JSON Pointer（例 `/schemas/sales/tables/dept_mst`。`~` は `~0`、`/` は `~1`）で持ち、応答では `/` を `.` に替えた形にします（キーに含まれる `/`・`~` は元の文字に戻す）。
- 応答（422 の `errors[]`）では、文言の鍵と埋める値の代わりに、要求の言語の文言 `message` を返します（DSL-077）。

### DSL-036 埋める値に入れてよいもの

- 埋める値は、DSL の中の名前と、利用者が書いた値の先頭 100 文字（コードポイント）だけです。知らない項目の値・対応表と並びの中身・部品の例外の文言は入れません。
- アプリのログ（TRACE を含む）に誤りを文字として出すときは、種類・行・列・鍵・埋める値の件数だけを出し、場所と埋める値は出しません。

### DSL-037 文言の鍵の一覧

文言の鍵は次の 35 個です。クローンは鍵ごとに日本語・英語の文言を持ちます（文言は現行と同じにします）。

| 鍵 | 種類 | 埋める値 | 日本語 | 英語 |
|---|---|---|---|---|
| `dsl.limit.size` | `SIZE_LIMIT` | 上限のバイト数 | 本文が大きさの上限（{0} バイト）を超えています。 | The DSL exceeds the size limit ({0} bytes). |
| `dsl.limit.line` | `SIZE_LIMIT` | 上限の文字数（文言では {0}=行、{1}=上限） | {0} 行目が1行の長さの上限（{1} 文字）を超えています。 | Line {0} exceeds the line length limit ({1} characters). |
| `dsl.limit.depth` | `DEPTH_LIMIT` | 上限の深さ | 入れ子の深さが上限（{0}）を超えています。 | The nesting depth exceeds the limit ({0}). |
| `dsl.limit.alias` | `ALIAS_LIMIT` | 上限の数 | 別名（アンカー）の数が上限（{0}）を超えています。 | The number of aliases exceeds the limit ({0}). |
| `dsl.limit.expandedNodes` | `ALIAS_LIMIT` | 上限の節の数 | 別名を展開した後の要素の数が上限（{0}）を超えています。 | The number of nodes after expanding aliases exceeds the limit ({0}). |
| `dsl.limit.recursiveAlias` | `ALIAS_LIMIT` | なし | 別名が自分自身を含んでいます。 | An alias refers to itself. |
| `dsl.tag.forbidden` | `FORBIDDEN_TAG` | タグ | タグ（{0}）は使えません。 | Tags ({0}) are not allowed. |
| `dsl.key.duplicate` | `DUPLICATE_KEY` | キー | キー「{0}」が重なっています。 | The key "{0}" is duplicated. |
| `dsl.version.missing` | `UNSUPPORTED_VERSION` | 対応する版 | 書式の版（version）がありません。書式の版 {0}（スキーマの階層あり）で書いてください。既定の DSL を生成し直すと版 {0} で得られます。 | The format version (version) is missing. Write the DSL in format version {0} (with the schema level). Generating the default DSL again gives version {0}. |
| `dsl.version.unsupported` | `UNSUPPORTED_VERSION` | 書かれた版、対応する版 | 書式の版 {0} には対応していません。書式の版 {1}（スキーマの階層あり）で書いてください。既定の DSL を生成し直すと版 {1} で得られます。 | The format version {0} is not supported. Write the DSL in format version {1} (with the schema level). Generating the default DSL again gives version {1}. |
| `dsl.yaml.encoding` | `SYNTAX` | なし | 本文を UTF-8 として読めません。 | The DSL cannot be read as UTF-8. |
| `dsl.yaml.malformed` | `SYNTAX` | なし | YAML として読めません（字下げ・引用符・文書の区切りを確かめてください）。 | The DSL cannot be read as YAML (check the indentation, quotes and document separators). |
| `dsl.yaml.keyNotScalar` | `SYNTAX` | なし | 対応表のキーには、文字や数などの単独の値を使ってください。 | Use a single value such as a string or a number as a mapping key. |
| `dsl.syntax.required` | `SYNTAX` | 項目の名前 | 必須の項目「{0}」がありません。 | The required item "{0}" is missing. |
| `dsl.syntax.unknownProperty` | `SYNTAX` | 項目の名前 | 書式に無い項目「{0}」があります。 | The item "{0}" is not part of the format. |
| `dsl.syntax.type` | `SYNTAX` | 求める型、書かれた値 | 値「{1}」の型が違います（求める型: {0}）。 | The value "{1}" has the wrong type (expected: {0}). |
| `dsl.syntax.enum` | `SYNTAX` | 書かれた値、許される値 | 値「{0}」は使えません（使える値: {1}）。 | The value "{0}" is not allowed (allowed values: {1}). |
| `dsl.syntax.minimum` | `SYNTAX` | 下限、書かれた値 | 値「{1}」が下限（{0}）より小さいです。 | The value "{1}" is less than the minimum ({0}). |
| `dsl.syntax.maximum` | `SYNTAX` | 上限、書かれた値 | 値「{1}」が上限（{0}）より大きいです。 | The value "{1}" is greater than the maximum ({0}). |
| `dsl.syntax.minLength` | `SYNTAX` | 最小の文字数 | {0} 文字以上にしてください。 | Use at least {0} characters. |
| `dsl.syntax.minItems` | `SYNTAX` | 最小の件数 | {0} 件以上にしてください。 | Use at least {0} items. |
| `dsl.syntax.invalid` | `SYNTAX` | キーワード | 書式の決まり（{0}）に合っていません。 | The DSL does not meet the format rule ({0}). |
| `dsl.semantic.menu.unknownTable` | `SEMANTIC` | `スキーマ名.テーブル名` | メニューが DSL に無いテーブル「{0}」を指しています。 | The menu refers to the table "{0}", which is not in the DSL. |
| `dsl.semantic.menu.empty` | `SEMANTIC` | なし | メニューの項目に、テーブルも子の項目もありません。 | The menu item has neither a table nor child items. |
| `dsl.semantic.menu.depth` | `SEMANTIC` | 上限の段の数 | メニューの深さが上限（{0} 段）を超えています。 | The menu depth exceeds the limit ({0} levels). |
| `dsl.semantic.schema.count` | `SEMANTIC` | 書かれたスキーマの数 | スキーマはちょうど1つにしてください（書かれたスキーマの数: {0}）。 | Write exactly one schema (number of schemas written: {0}). |
| `dsl.semantic.reference.unknownTable` | `SEMANTIC` | テーブルの名前 | 参照の先のテーブル「{0}」が DSL にありません。 | The referenced table "{0}" is not in the DSL. |
| `dsl.semantic.reference.unknownColumn` | `SEMANTIC` | テーブルの名前、カラムの名前 | テーブル「{0}」にカラム「{1}」がありません。 | The table "{0}" has no column "{1}". |
| `dsl.semantic.list.duplicateOrder` | `SEMANTIC` | 並び順 | 一覧の並び順 {0} がテーブルの中で重なっています。 | The list order {0} is used more than once in the table. |
| `dsl.semantic.options.mismatch` | `SEMANTIC` | フォーム部品、出どころ（無ければ `none`） | フォーム部品「{0}」と選択肢の出どころ「{1}」が合いません。 | The form part "{0}" does not match the option source "{1}". |
| `dsl.semantic.options.duplicateValue` | `SEMANTIC` | 値 | 選択肢の値「{0}」が重なっています。 | The option value "{0}" is duplicated. |
| `dsl.semantic.validation.minGreaterThanMax` | `SEMANTIC` | min、max | min（{0}）が max（{1}）より大きいです。 | min ({0}) is greater than max ({1}). |
| `dsl.semantic.validation.minLengthGreaterThanMaxLength` | `SEMANTIC` | minLength、maxLength | minLength（{0}）が maxLength（{1}）より大きいです。 | minLength ({0}) is greater than maxLength ({1}). |
| `dsl.semantic.validation.invalidPattern` | `SEMANTIC` | なし | pattern が正規表現として正しくありません。 | The pattern is not a valid regular expression. |
| `dsl.semantic.validation.patternTooLong` | `SEMANTIC` | 上限の文字数 | pattern が長さの上限（{0} 文字）を超えています。 | The pattern exceeds the length limit ({0} characters). |

- 名前・値の埋める値は先頭 100 文字（DSL-036）。

### DSL-038 文言の組み立て

- 文言の `{n}` を埋める値で置き換えます。
- `dsl.limit.line` は、`{0}` に誤りの行、`{1}` に上限の値を埋めます。
- `dsl.version.unsupported` で書かれた版が `1` のときは、次の専用の文言にします。
  - 日本語: 書式の版 1 は使えません。書式の版 2（スキーマの階層あり）で書いてください。既定の DSL を生成し直すと版 2 で得られます。
  - 英語: Format version 1 can no longer be used. Write the DSL in format version 2 (with the schema level). Generating the default DSL again gives version 2.
- 知らない鍵は「DSL に誤りがあります。」/「The DSL contains an error.」にします（鍵の抜けはテストで止める）。
- 言語は要求の `Accept-Language` で決めます（日本語・英語。既定は日本語。`02-errors-security.md`）。

## 5. 意味の検証

構文の検証を通った DSL だけを確かめます。誤りは見つかったものをすべて返し（件数の上限なし）、種類はすべて `SEMANTIC`、位置は場所から引きます（DSL-031 と同じ引き方）。

### DSL-039 誤りの並びの順

次の順に確かめ、見つかった順に並べます。

1. スキーマの数（DSL-040）
2. メニュー: `menus` を DSL の順に深さ優先でたどり、項目ごとに「指すテーブル（DSL-041）→ 空（DSL-042）→ 子」
3. メニューの深さ（DSL-043。起動時の読み直しでは確かめない）
4. スキーマごと・テーブルごと（DSL の順）に: 主キー（DSL-045）→ 外部キー（DSL-044・DSL-045）→ カラムごと（DSL の順）に「一覧の並び順（DSL-047）→ 選択肢（DSL-048・DSL-049・DSL-044・DSL-045）→ バリデーション（DSL-051 は並びの順にその場で、DSL-050 はカラムの最後に min/max → minLength/maxLength の順）」

### DSL-040 スキーマはちょうど1つ

- `schemas` の数が 1 でなければ、場所 `schemas` に1件。鍵 `dsl.semantic.schema.count`、埋める値は書かれた数。
- 0 個のときは、テーブルを指すメニューもすべて DSL-041 の誤りになります。

**AC**: `schemas: {}` → `dsl.semantic.schema.count`（`0`）、`path: schemas`。スキーマ2つ → （`2`）。1つ → この誤りなし。

### DSL-041 メニューが指すテーブルがある

- メニューの項目の `table` が対応表なら、`schemas.<table.schema>.tables.<table.name>` が DSL にあること（大文字・小文字を区別する）。無ければ場所 `menus.<i>(.items.<j>…).table` に1件。鍵 `dsl.semantic.menu.unknownTable`、埋める値は `スキーマ名.テーブル名`（全体の先頭 100 文字）。

**AC**: `table: { schema: sales, name: nothing }` → `dsl.semantic.menu.unknownTable`（`sales.nothing`）、`path: menus.0.table`。`table: { schema: SALES, name: dept_mst }`（スキーマは `sales`）→ 同じ誤り。

### DSL-042 メニューの項目は空でない

- `table` が対応表でなく（無い・`null`）、`items` が 0 件（無い・`null`・空の並び）の項目は、その項目の場所に1件。鍵 `dsl.semantic.menu.empty`。

**AC**: `- label: {ja: a, en: a}` だけの項目 → `dsl.semantic.menu.empty`、`path: menus.0`。`items: []` でも同じ。

### DSL-043 メニューの深さは 5 段まで

- `menus` の直下を 1 段目とし、まとまりかテーブルを指す項目かによらず項目1つを1段と数えます。**6 段目の項目ごと**に、その項目の場所に1件。鍵 `dsl.semantic.menu.depth`、埋める値 `5`。6 段目の項目の子孫（7 段目以降）は誤りにしません（重ねない）。

**AC**

| 入力 | 期待 |
|---|---|
| 5 段の入れ子（5 段目がテーブルを指す） | この誤りなし |
| 5 段目のまとまりの下に、テーブルを指す項目が2つ（6 段目） | 2件、`path` は `menus.0.items.0.items.0.items.0.items.0.items.0` と `…items.1` |
| 6 段目の下にさらに 7 段目 | 6 段目の項目の1件だけ |

### DSL-044 参照の先のテーブルがある（同じスキーマの中）

- 次のテーブル名が、**そのテーブルと同じスキーマの** `tables` にあること。無ければその場所に1件。鍵 `dsl.semantic.reference.unknownTable`、埋める値はテーブル名。
  - 外部キーの `referencedTable`（場所 `….foreignKeys.<i>.referencedTable`）
  - 選択肢（`REFERENCE`・`LOOKUP`）の `table`（場所 `….columns.<c>.options.table`）
- テーブルが無いときは、その参照の先のカラム（DSL-045）は確かめません。

### DSL-045 主キー・外部キー・選択肢のカラムがある

- 次のカラム名が、対象のテーブルの `columns` にあること。無ければその場所に1件。鍵 `dsl.semantic.reference.unknownColumn`、埋める値はテーブル名とカラム名。

| 名前 | 照らすテーブル | 場所 |
|---|---|---|
| `primaryKey[i]` | そのテーブル | `….primaryKey.<i>` |
| `foreignKeys[i].columns[j]` | そのテーブル | `….foreignKeys.<i>.columns.<j>` |
| `foreignKeys[i].referencedColumns[j]` | `referencedTable` | `….foreignKeys.<i>.referencedColumns.<j>` |
| `options.valueColumn` | `options.table` | `….options.valueColumn` |
| `options.labelColumn`（書いたとき） | `options.table` | `….options.labelColumn` |
| `options.lookupSearch[i].column` | `options.table` | `….options.lookupSearch.<i>.column` |
| `options.lookupList[i].column` | `options.table` | `….options.lookupList.<i>.column` |

**AC**: `primaryKey: [no_such]` → `dsl.semantic.reference.unknownColumn`（`dept_mst`,`no_such`）、`path: schemas.sales.tables.dept_mst.primaryKey.0`。外部キーの `referencedTable: other_schema_table`（別のスキーマにだけある名前）→ `dsl.semantic.reference.unknownTable`。

### DSL-046 名前の照らし方

- 意味の検証で名前（スキーマ名・テーブル名・カラム名）を照らすときは、大文字・小文字を区別し、前後の空白も含めて文字として同じものだけを同じとみなします。
- 値が文字でない名前（構文の検証で弾かれるため通常は起きない）は照らしません。

**AC**: `primaryKey: [DEPT_CODE]`（カラムは `dept_code`）→ `dsl.semantic.reference.unknownColumn`。

### DSL-047 一覧の並び順はテーブルの中で重ならない

- テーブルの中で、カラムを DSL の順に見て、`list.order` が整数のもの（`list.visible` によらない）が前のカラムと同じ値なら、**後のカラム**の `….columns.<c>.list.order` に1件。鍵 `dsl.semantic.list.duplicateOrder`、埋める値は並び順。

**AC**: `a: list.order 1`、`b: list.order 1` → `b` の場所に1件（`1`）。`c` も `1` → `c` にもう1件。別のテーブルの同じ値 → 誤りなし。`visible: false, order: 1` と `visible: true, order: 1` → 後の方に1件。

### DSL-048 フォーム部品と選択肢の出どころが合う

| `formPart` | 合う `options.source` |
|---|---|
| `select`・`radio` | `FIXED`・`REFERENCE` |
| `lookup` | `LOOKUP` |
| そのほか | 無し（`options` が無い・`null`） |

- 合わなければ1件。場所は `options` が対応表なら `….options`、そうでなければ `….formPart`。鍵 `dsl.semantic.options.mismatch`、埋める値はフォーム部品と出どころ（無ければ `none`）。
- 合わなくても、出どころがあれば DSL-049・DSL-044・DSL-045 も確かめます。

**AC**: `formPart: select`・`options: null` → （`select`,`none`）、`path: ….formPart`。`formPart: text`・`options: {source: FIXED, …}` → （`text`,`FIXED`）、`path: ….options`。`formPart: lookup`・`source: REFERENCE` → 誤り。`formPart: radio`・`source: REFERENCE` → 通る。

### DSL-049 固定の選択肢の値は重ならない

- `FIXED` の `items` を順に見て、前と同じ `value`（文字として同じ）なら、後の要素の `….options.items.<i>.value` に1件。鍵 `dsl.semantic.options.duplicateValue`、埋める値は値。

**AC**: `items: [{value: "1"}, {value: "2"}, {value: "1"}]` → `….options.items.2.value` に1件（`1`）。

### DSL-050 下限と上限が矛盾しない

- カラムの `validations` のうち、種類ごとに**最初の** `min`・`max`・`minLength`・`maxLength` を比べます（2つ目以降の同じ種類は比べず、誤りにもしません）。
- `min` > `max` なら鍵 `dsl.semantic.validation.minGreaterThanMax`、`minLength` > `maxLength` なら鍵 `dsl.semantic.validation.minLengthGreaterThanMaxLength`。場所は2つのうち**並びの後にある方**の `….validations.<i>`、埋める値は下限と上限（指数表記でない十進の文字。例 `10`・`0.5`）。
- 等しいときは誤りにしません。

**AC**

| `validations` | 期待 |
|---|---|
| `min 5`、`max 5` | 通る |
| `min 10`（0 番）、`max 5`（1 番） | `minGreaterThanMax`（`10`,`5`）、`path: ….validations.1` |
| `max 5`（0 番）、`min 10`（1 番） | 同じ鍵、`path: ….validations.1` |
| `minLength 3`、`maxLength 2` | `minLengthGreaterThanMaxLength`（`3`,`2`） |
| `min 1`、`min 100`、`max 50` | 通る（最初の `min` 1 だけを比べる） |

### DSL-051 `pattern` は正しい正規表現で 1,000 文字まで

- `pattern` の値の長さ（コードポイント）が 1,000 を超えれば、鍵 `dsl.semantic.validation.patternTooLong`（埋める値 `1000`）。
- 1,000 以下なら、正規表現として**組み立てられるか**だけを確かめます（DSL の値に当てはめない）。組み立てられない、または組み立てが **100 ミリ秒**で終わらない、または確かめの受付が埋まっている（現行はアプリ全体で同時 2 件・待ち 16 件まで）ときは、鍵 `dsl.semantic.validation.invalidPattern`（埋める値なし）。
- 場所はどちらも `….validations.<i>.value`。
- 正規表現の文法は、現行と同じ Java の `java.util.regex.Pattern` の文法とします（同じ `pattern` を、業務データの値の検査（`07-business-data.md`）でも使うため）。

**AC**: ちょうど 1,000 文字の正しい正規表現 → 通る。1,001 文字 → `patternTooLong`（`1000`）。`"[a-"` → `invalidPattern`。`"^[A-Z0-9]+$"` → 通る。

### DSL-052 意味の検証で誤りにしないもの

現行の実装が確かめていないため、クローンも**誤りにしません**（誤りにすると、現行で適用できた DSL が適用できなくなるため）。

- 表示名の空の文字列（DSL-003。プレビューの要約で数えるだけ）
- `primaryKey` のカラムの重なり、ビューの `primaryKey`・`foreignKeys` の中身（中身のカラムがあるかは DSL-045 で確かめる）
- 外部キーの `columns` と `referencedColumns` の件数の違い
- 出どころに要らない選択肢の項目（`FIXED` の `table` など）、`LOOKUP` の `labelColumn` の有無、`lookupList` の `order` の重なり
- `search.operator`・`list.format`・`formPart` と `dbType` の型の合い方
- `list.defaultSort` を `sortable: false` や `visible: false` のカラムに書くこと、複数のカラムの `defaultSort`
- `icon` の名前（一覧に無ければ画面が既定のアイコンにする）
- 同じテーブルを指すメニューの項目が複数あること
- バリデーションの同じ種類の重なり（DSL-050 は最初のものだけを比べる）、`message` の中身

### DSL-053 起動時の読み直しではメニューの深さだけを外す

- 起動時の読み込み（DSL-064）では、意味の検証から**メニューの深さ（DSL-043）だけ**を外し、ほかの段と決まりはすべて確かめます。
- 通ったら、モデルを作った後に**深すぎる枝を落とします**。
  - 6 段目以降の項目は、その子孫ごと落とします。
  - 落とした結果、テーブルも子も持たなくなったまとまりは、上へさかのぼって落とします。
  - 落とした項目の数（子孫とさかのぼって落としたまとまりを含む）を数えます。
- 落とした数が 1 以上なら、WARN のログを1件（DSL-123）出し、今の状態の `prunedMenuItems` にその数を返します（DSL-071）。
- 投入・復元・プレビューの表示・適用の前の読み直しでは、深さを確かめます（6 段目があれば 422）。

**AC（DSL-053）**

| 適用中の DSL のメニュー | 起動後 |
|---|---|
| 5 段まで | 落とさない。`prunedMenuItems: 0`、WARN なし |
| 5 段目のまとまり A の下に、テーブルを指す 6 段目の項目が2つ（A はテーブルを持たない） | 6 段目の2つと A を落とす（4 段目のまとまりが A だけを子に持ちテーブルを持たなければ、それも落とす）。`prunedMenuItems` は落とした数の合計、WARN 1件 |
| 5 段目の項目 B がテーブルを指し、その下に 6 段目が1つ | 6 段目の1つだけを落とし、B は残す。`prunedMenuItems: 1` |
| 深さ以外の誤り（例 版 1）がある | 読めない扱い（DSL-064） |

### DSL-054 識別に使う本文は受け取ったバイト列

- 検証に使う本文、識別（DSL-060）を求める本文、内部DB に保存する本文、ダウンロードで返す本文は、すべて**受け取ったバイト列のまま**（改行・BOM・コメントを含めて変えない）です。

## 6. 識別・適用中のモデル・起動時の読み込み

### DSL-060 識別（`dslHash`）

- DSL の識別は、本文のバイト列（DSL-054）の SHA-256 を **16 進数の小文字 64 文字**にしたものです。同じバイト列ならいつも同じ識別、1 バイトでも違えば別の識別です。
- ログ・ファイル名・画面の表示には、識別の**先頭 12 文字**を使います。

**AC**: 本文 `version: 2\n…` の識別が `sha256sum` の値（小文字）と一致する。改行を CRLF に変えた本文は別の識別になる。

### DSL-061 適用中の DSL の決め方

- 適用中の DSL は、適用の履歴（DSL-089）のうち**適用した日時が最も新しい版**です（同じ日時なら後に足した版）。
- 適用中の DSL が無い（履歴が空）、または起動時に読めなかった（DSL-064）ときは、「適用中の DSL が無い」状態です。この状態では、権限・メニュー・業務データの画面は DSL が無い扱いです（`05-roles.md`・`07-business-data.md`）。

### DSL-062 適用中のモデルの切り替え

- 適用中のモデル（DSL を解釈した値の木）は、**起動時**（DSL-064）と**適用の確定の後**（DSL-081）にだけ切り替えます。
- 切り替えは、読み手から見て一度に起きます。読み手がすでに取り出したモデルは、切り替えの影響を受けません（1つの要求の処理の中で、古い定義と新しい定義が混ざらない）。
- 適用の内部DB のトランザクションが巻き戻ったときは切り替えません。
- モデルには対象DB の接続情報と権限を持たせません。

### DSL-063 対象DB の接続情報を DSL と応答に含めない

- 生成した DSL、プレビュー・差の表・照合の警告・誤りの応答、監査、ログに、対象DB の接続情報（接続先・ポート・ユーザー名・パスワード・資格情報を含む JDBC の URL・PostgreSQL の database 名の設定）を含めません。DSL・画面・API から接続情報を受け取りません（設定だけから受け取る。`project.md` の Forbidden、`07-business-data.md`）。
- 照合の警告 `SCHEMA_MISMATCH` には DSL のスキーマ名だけを埋め、対象DB の設定のスキーマ名は埋めません（DSL-087）。

### DSL-064 起動時の読み込み

- アプリは、**要求を受け付け始める前に**、適用中の版（DSL-061）の本文を内部DB から読み、起動時の読み方（DSL-053。メニューの深さだけ外す）で読みます。
  - 履歴が空: 適用中の DSL が無い状態で起動します。
  - 読めた: 適用中のモデルに入れます。深すぎる枝を落としたときは WARN を1件（DSL-123）。
  - 読めない（版 1 など、深さ以外の誤り）: ERROR を1件（DSL-123）出し、**適用中の DSL が無い状態で起動を続けます**。履歴とその版の行は消しません。今の状態の `appliedUnreadable` を `true` にします。
  - 内部DB を読めない（想定外）: 起動を止めます。
- `appliedUnreadable` と `prunedMenuItems` は内部DB に保存せず、起動のたびに決め直します。新しい版を適用すると、適用中の版が変わるため `appliedUnreadable: false`・`prunedMenuItems: 0` になります。

**AC（DSL-064）**

| 起動前の内部DB | 起動後の `GET /api/admin/dsl/status` | ログ |
|---|---|---|
| 履歴なし | `applied: null`・`appliedUnreadable: false`・`prunedMenuItems: 0` | なし |
| 最新の版が正しい版 2 | `applied` にその版、`appliedUnreadable: false` | なし |
| 最新の版が版 1 | `applied` にその版（記録は残る）、`appliedUnreadable: true`。業務のメニューは DSL が無い扱い | ERROR 1件（識別の先頭 12 文字・版の ID・誤りの種類だけ） |
| 最新の版のメニューが 6 段 | `appliedUnreadable: false`・`prunedMenuItems` に落とした数 | WARN 1件 |

### DSL-065 書式の版を上げたときの残り物の扱い

版 1 で置いたプレビュー・適用した版が内部DB に残っているときの振る舞いです。

| 操作 | 振る舞い |
|---|---|
| 起動 | DSL-064 の「読めない」 |
| `GET /preview` | 422 `DSL_INVALID`（書式の版の誤り）。プレビューの行は消さない |
| `GET /preview/download` | 200（保存したバイト列のまま） |
| `DELETE /preview` | 204（破棄できる） |
| `POST /apply`（その `previewId`） | 422 `DSL_INVALID`。適用中もプレビューも変わらない |
| `POST /history/{版 1 の版}/restore` | 422 `DSL_INVALID`。プレビューは変わらない |
| `GET /applied/download` | 200（保存したバイト列のまま） |

### DSL-066 プレビューの読み込みの結果の保持

- 同じ `previewId` の間だけ、プレビューを読んだ結果（モデル）をアプリの中に1つ持ってよい（性能のため）。プレビューを置き換え・破棄・適用したら捨てます。持っていないときは、保存した本文を今の検証で読み直します。どちらでも応答は同じであること。

## 7. DSL の管理の API

### DSL-070 共通の決まり

- パスはすべて `/api/admin/dsl/` の下です。**管理者だけ**が使えます（アクセスの水準 ADMIN。判定は `03-auth.md`・`02-errors-security.md`）。
  - ログインしていない → 401。管理者でない → 403 と監査 `ACCESS_DENIED`（`02-errors-security.md`）。
- 成功の応答は JSON（ダウンロードだけ YAML）。日時は ISO 8601 の UTC の文字列、利用者の ID は文字列です。
- 失敗は Problem Details（`code` つき。`02-errors-security.md`）。DSL の管理の `code` は DSL-088。
- 誤りと警告の文言の言語は、要求の `Accept-Language`（日本語・英語、既定は日本語）で決めます。
- 想定内の失敗（4xx・503）のとき、プレビュー・適用中・履歴は変わりません（各 API に書いた例外を除く）。

| メソッドとパス | 内容 | 成功 | 重い処理 |
|---|---|---|---|
| `GET /api/admin/dsl/status` | 今の状態 | 200 | — |
| `GET /api/admin/dsl/preview` | プレビューの中身 | 200 | ○ |
| `POST /api/admin/dsl/preview?source=UPLOAD\|PASTE` | 投入 | 201 | ○ |
| `DELETE /api/admin/dsl/preview` | プレビューの破棄 | 204 | — |
| `POST /api/admin/dsl/preview/generate` | スキーマの読み込み（既定の DSL の生成） | 201 | ○ |
| `GET /api/admin/dsl/preview/download` | プレビュー中の DSL のダウンロード | 200 | — |
| `POST /api/admin/dsl/apply` | 適用 | 200 | — |
| `GET /api/admin/dsl/history` | 適用の履歴 | 200 | — |
| `POST /api/admin/dsl/history/{revisionId}/restore` | 履歴の版をプレビューに戻す | 201 | ○ |
| `GET /api/admin/dsl/applied/download` | 適用中の DSL のダウンロード | 200 | — |

### DSL-071 応答の共通の形

`UserRef`（操作した管理者）:

| 項目 | 型 | 意味 |
|---|---|---|
| `userId` | 文字列 | 利用者 ID（数を文字にしたもの） |
| `email` | 文字列か `null` | メールアドレス（利用者が見つからなければ `null`） |

`AppliedRef`（適用した版）: `revisionId`（UUID の文字列）・`dslHash`・`source`（`GENERATED`・`UPLOAD`・`PASTE`・`RESTORE`）・`by`（`UserRef`）・`at`（適用した日時）。

`PreviewRef`（今のプレビュー）: `previewId`（UUID の文字列。プレビューを置くたびに新しくなる）・`dslHash`・`source`・`by`（置いた管理者）・`at`（置いた日時）。

`DslStatus`（今の状態）:

| 項目 | 型 | 意味 |
|---|---|---|
| `applied` | `AppliedRef` か `null` | 適用中の版（DSL-061）。起動時に読めなかったときも記録があれば返す |
| `preview` | `PreviewRef` か `null` | 今のプレビュー |
| `appliedUnreadable` | 真偽値 | 適用中の版を起動時に今の書式で読めず、使っていないなら `true`（DSL-064） |
| `prunedMenuItems` | 整数 | 適用中の版を起動時に読んだときに落としたメニューの項目の数（DSL-053。無ければ 0） |

`Preview`（プレビューの中身）: `previewId`・`dslHash`・`source`・`by`・`at`（`PreviewRef` と同じ）と、`summary`（DSL-085）・`diff`（DSL-086）・`warnings`（DSL-087）。

`HistoryEntry`: `revisionId`・`dslHash`・`source`・`by`・`at`（`AppliedRef` と同じ）と `current`（真偽値。適用中の版なら `true`）。

例（`GET /status`）:

```json
{
  "applied": {
    "revisionId": "6f1c2a7e-0000-4000-8000-000000000001",
    "dslHash": "3a7bd3e2360a3d29eea436fcfb7e44c735d117c42d1c1835420b6b9942dd4f1b",
    "source": "GENERATED",
    "by": { "userId": "1", "email": "admin@example.com" },
    "at": "2026-12-01T03:04:05.678Z"
  },
  "preview": null,
  "appliedUnreadable": false,
  "prunedMenuItems": 0
}
```

### DSL-072 要求の本文の大きさの上限

- 投入の API（`POST /api/admin/dsl/preview`）だけ、本文の上限は設定 `MASTERSMITH_DSL_MAX_SUBMIT_SIZE`（既定 `10MB` = 10,485,760 バイト）で、超えたら **413 `DSL_TOO_LARGE`**。ほかの DSL の API は共通の上限 `MASTERSMITH_WEB_MAX_REQUEST_BODY_SIZE`（既定 `1MB`）で、超えたら 413 `PAYLOAD_TOO_LARGE`（`01-platform.md`・`02-errors-security.md`）。
  - `MASTERSMITH_DSL_MAX_SUBMIT_SIZE` が 1 バイト未満なら起動を止めます。
- 本文の大きさは、**認証（アクセストークンの確かめ）と認可の後**に確かめます。そのため、ログインしていない大きな要求は 413 ではなく **401**、管理者でない大きな要求は 403 です。
- `Content-Length` が上限を超える要求は、本文を読まずに断ります。`Content-Length` の無い送り方（分割の送信）は、読んだ量を数え、上限を超えた時点で読むのをやめて断ります。
- 投入の API を大きさで断ったときは、受け付けなかった投入の監査（DSL-120。`rejection_kind = SIZE_LIMIT`、`dsl_hash` は空、`dsl_source` は問い合わせの `source` が `UPLOAD`・`PASTE` ならその値、ほかは空）を記録します。本文は読みません。
- 大きさの確かめは重い処理の許可（DSL-073）より前に行います（重い処理の最中でも、大きすぎる投入は 413）。

**AC（DSL-072）**

| 要求 | 期待 |
|---|---|
| 管理者、`POST /preview?source=UPLOAD`、本文 10,485,760 バイト | 413 にならない（検証へ進む） |
| 管理者、同じく 10,485,761 バイト（`Content-Length` あり） | 413 `DSL_TOO_LARGE`。監査 `DSL_SUBMISSION_REJECTED`（`rejection_kind: SIZE_LIMIT`、`dsl_hash: null`、`dsl_source: UPLOAD`） |
| 管理者、10,485,761 バイトを分割の送信で | 413 `DSL_TOO_LARGE` |
| ログインなし、10,485,761 バイト | 401（413 ではない） |
| 管理者、`POST /apply` の本文 1MB 超 | 413 `PAYLOAD_TOO_LARGE` |

### DSL-073 重い処理は同時に1つ

- 重い処理（`GET /preview`・`POST /preview`・`POST /preview/generate`・`POST /history/{revisionId}/restore`）は、**アプリ全体で同時に1つ**だけ処理します。
- 許可は、本文を読む前に**待たずに**取ります。取れなければ **503 `DSL_BUSY`** で断り、状態を変えず、**監査を記録しません**（指標の `outcome=busy` だけ。DSL-122）。
- 許可は、応答を返し終えたとき（失敗のときも）に必ず返します。
- 重くない API（`status`・`DELETE /preview`・ダウンロード・`apply`・`history`）は許可を取りません。

**AC（DSL-073）**: 生成が対象DB の応答待ちの間に、別の管理者が `POST /preview` → 即座に 503 `DSL_BUSY`、プレビューは変わらず、`audit_events` に行が増えない。その間の `GET /status`・`POST /apply` → 待たずに処理される。生成が 503 `TARGET_DB_UNAVAILABLE` で終わった後の次の重い処理 → 許可を取れる。

### DSL-074 `GET /api/admin/dsl/status`

- 200 と `DslStatus`（DSL-071）。プレビューが読めない状態（版 1 など）でも `preview` を返します。

### DSL-075 `GET /api/admin/dsl/preview`

- 200 と `Preview`（DSL-071）。要約・差の表・照合の警告は**表示のたびに求め**、保存しません。照合のため対象DB のスキーマを読みます（照合できなくても失敗にせず、警告にする。DSL-087）。
- 失敗:
  - プレビューが無い → 404 `DSL_PREVIEW_NOT_FOUND`
  - 保存した本文が今の検証を通らない → 422 `DSL_INVALID`（DSL-077）。プレビューの行は消さない
  - 重い処理が進んでいる → 503 `DSL_BUSY`
- 監査は記録しません。

### DSL-076 `POST /api/admin/dsl/preview?source=UPLOAD|PASTE`（投入）

- 要求: 問い合わせ `source` は `UPLOAD`（ファイルのアップロード）か `PASTE`（貼り付け）。`Content-Type: application/yaml`、本文は DSL のバイト列。
  - `Content-Type` が `application/yaml` でない → 415 `UNSUPPORTED_MEDIA_TYPE`
  - `source` が無い・`UPLOAD`・`PASTE` 以外 → 400 `VALIDATION_FAILED`
  - 本文が空 → 空の DSL として検証（422、`dsl.version.missing`）
- 本文を DSL-020 の段で検証します。
  - 通った: 今のプレビューを**置き換え**（新しい `previewId`）、201 と `Preview`（照合の警告つき）を返します。監査 `DSL_SUBMITTED`（`dsl_hash`、`dsl_source` = `UPLOAD`・`PASTE`）。
  - 通らない: 422 `DSL_INVALID`（DSL-077）。**保存しません**（今のプレビューは変わらない）。監査 `DSL_SUBMISSION_REJECTED`（`dsl_hash` = 本文の識別、`dsl_source`、`rejection_kind` = **最初の誤りの種類**。例 `SYNTAX`・`SEMANTIC`・`DEPTH_LIMIT`）。
- 適用中と同じ内容の DSL も受け付けます。

**AC（DSL-076）**

| 要求 | 期待 |
|---|---|
| 正しい DSL、`source=PASTE` | 201。`GET /status` の `preview.previewId` が応答の `previewId` と同じ、`source: PASTE`。監査 `DSL_SUBMITTED` 1件 |
| 意味の誤り3件の DSL | 422 `DSL_INVALID`、`total: 3`、`errors` 3件。プレビューは前のまま。監査 `DSL_SUBMISSION_REJECTED`（`rejection_kind: SEMANTIC`） |
| `Content-Type: text/plain` | 415 `UNSUPPORTED_MEDIA_TYPE` |
| `source=RESTORE` | 400 `VALIDATION_FAILED` |

### DSL-077 422 `DSL_INVALID` の応答

- Problem Details（`code: DSL_INVALID`、状態 422）に、次の項目を足します。

| 項目 | 型 | 意味 |
|---|---|---|
| `total` | 整数 | 誤りの総数 |
| `errors` | 配列 | 誤りの**先頭 100 件**（DSL-020 の順） |
| `errors[].kind` | 文字列 | 誤りの種類（DSL-035） |
| `errors[].line`・`errors[].column` | 整数か `null` | 位置 |
| `errors[].path` | 文字列か `null` | 場所 |
| `errors[].message` | 文字列 | 要求の言語の文言（DSL-037・DSL-038） |

- 文言の鍵と埋める値そのものは応答に載せません。部品の例外の文言、DSL の本文、知らない項目の値は載せません。

**AC（DSL-077）**: 意味の誤りが 150 件の DSL → `total: 150`、`errors` 100 件。`Accept-Language: en` → `message` が英語。`Accept-Language` なし → 日本語。

例:

```json
{
  "type": "http://localhost:8080/api/problems/dsl-invalid",
  "title": "DSL が検証を通りません",
  "status": 422,
  "code": "DSL_INVALID",
  "total": 1,
  "errors": [
    {
      "kind": "SEMANTIC",
      "line": 42,
      "column": 15,
      "path": "schemas.sales.tables.emp_mst.columns.dept_code.list.order",
      "message": "一覧の並び順 2 がテーブルの中で重なっています。"
    }
  ]
}
```

（`type` はアプリのベース URL に `/api/problems/<slug>` を付けた URL。`type`・`title`・`detail`・`instance` などの共通の項目の決まりは `02-errors-security.md`。例の `detail` などは省略した。）

### DSL-078 `DELETE /api/admin/dsl/preview`

- 今のプレビューを消し、204 を返します。監査 `DSL_PREVIEW_DISCARDED`（消したプレビューの `dsl_hash`・`dsl_source`）。
- プレビューが無い（同時の操作で先に置き換え・破棄・適用されたときを含む）→ 404 `DSL_PREVIEW_NOT_FOUND`。
- 今の書式で読めないプレビューも破棄できます。

### DSL-079 `POST /api/admin/dsl/preview/generate`（スキーマの読み込み）

- 本文はありません。対象DB のスキーマを読み、既定の DSL（第 8 節）を作り、検証を通ったものを今のプレビューに**置き換え**ます（出どころ `GENERATED`）。201 と `Preview`（照合の警告つき）。監査 `DSL_GENERATED`（`dsl_hash`、`dsl_source: GENERATED`）。
- 失敗（どれもプレビューは変わらず、監査は記録しない）:
  - 対象DB の設定が無い → 503 `TARGET_DB_UNCONFIGURED`
  - 対象DB に接続できない・時間内に応答しない → 503 `TARGET_DB_UNAVAILABLE`（待ちの上限は `07-business-data.md`）
  - 重い処理が進んでいる → 503 `DSL_BUSY`
  - 生成した DSL が 10,485,760 バイトを超えた、または生成した DSL が検証を通らない（作りの誤り）→ 500（共通の想定外の失敗。`02-errors-security.md`）。部分的な DSL は置かない
- 対象DB の読み取りは、内部DB のトランザクションの外で行います。

### DSL-080 `GET /api/admin/dsl/preview/download`

- 200、`Content-Type: application/yaml`、`Content-Disposition: attachment; filename="dsl-preview-<識別の先頭12文字>.yaml"`、本文は**保存したバイト列のまま**。
- プレビューが無い → 404 `DSL_PREVIEW_NOT_FOUND`。今の書式で読めないプレビューもダウンロードできます。

### DSL-081 `POST /api/admin/dsl/apply`（適用）

- 要求: `Content-Type: application/json`、本文 `{"previewId": "<UUID>"}`（画面で見たプレビューの識別）。
  - `previewId` が無い・空・UUID の形（8-4-4-4-12 の 16 進数。大文字・小文字を問わない）でない → 400 `VALIDATION_FAILED`
  - JSON として読めない → 400 `MALFORMED_REQUEST`
  - `Content-Type` が JSON でない → 415 `UNSUPPORTED_MEDIA_TYPE`
- 手順:
  1. 見たプレビューの本文が今の検証を通るかを確かめます（今のプレビューの識別が要求の `previewId` と同じときだけ）。通らなければ 422 `DSL_INVALID`（内部DB を変えない）。
  2. **1つのトランザクション**で、(a) 今のプレビューの `previewId` が要求と同じことを確かめ、(b) そのプレビューの本文・識別・出どころを履歴に新しい版（新しい `revisionId`、適用した日時、適用した管理者）として足し、(c) プレビューを消し、(d) 件数の上限（DSL-089）を超えた古い版を消します。どこかで失敗すれば全部を巻き戻します。
  3. 確定の後にだけ、適用中のモデルを切り替え（DSL-062）、監査 `DSL_APPLIED`（足した版の `dsl_hash`・`dsl_source` = プレビューの出どころ）を記録します。
  4. 200 と、適用した後の `DslStatus`（DSL-071。`preview: null`、`appliedUnreadable: false`、`prunedMenuItems: 0`）。
- プレビューが無い・`previewId` が違う（置き換え・破棄された）・同時の適用に負けた → **409 `DSL_PREVIEW_CHANGED`**（適用中もプレビューも変わらない。監査なし）。
- 適用は対象DB に接続しません。
- 適用中と同じ内容でも、履歴に1件足します。

**AC（DSL-081）**

| Given | When | Then |
|---|---|---|
| プレビュー P1 がある | `apply {previewId: P1}` | 200。`applied.dslHash` = P1 の識別、`preview: null`。履歴の先頭が `current: true`。監査 `DSL_APPLIED` 1件。直後の業務のメニューが新しい DSL に従う |
| P1 を見た後、別の管理者が投入して P2 に置き換えた | `apply {previewId: P1}` | 409 `DSL_PREVIEW_CHANGED`。適用中は前のまま、プレビューは P2 のまま |
| 2人が同時に `apply {previewId: P1}` | 同時に送る | 1つが 200、もう1つが 409。履歴は1件だけ増える |
| `previewId: "abc"` | 送る | 400 `VALIDATION_FAILED` |
| 履歴が上限 20 件、P1 がある | 適用 | 履歴は 20 件のまま、最も古い1件が消える |

### DSL-082 `GET /api/admin/dsl/history`

- 200 と `HistoryEntry` の配列。**足した順の新しい順**に、最大で件数の上限（DSL-089）の数まで。適用中の版（DSL-061）にだけ `current: true`。
- 履歴が空なら `[]`。

### DSL-083 `POST /api/admin/dsl/history/{revisionId}/restore`（履歴からの戻し）

- 本文はありません。`revisionId` の版の本文を、**今の検証**（DSL-020。深さも確かめる）にかけ直します。
  - 通った: 今のプレビューを置き換え（新しい `previewId`、出どころ `RESTORE`）、201 と `Preview`（照合の警告つき）。監査 `DSL_SUBMITTED`（`dsl_source: RESTORE`）。
  - 通らない: 422 `DSL_INVALID`（DSL-077）。プレビューは変わらず、**監査は記録しません**（`DSL_SUBMISSION_REJECTED` も記録しない）。
- 失敗:
  - `revisionId` が UUID の形でない → 400 `VALIDATION_FAILED`
  - 版が無い（件数の上限で消えた版を含む）→ 404 `DSL_REVISION_NOT_FOUND`
  - 重い処理が進んでいる → 503 `DSL_BUSY`
- 今適用中の版も戻せます。戻したプレビューを適用すると、履歴には出どころ `RESTORE` の新しい版として足されます。

### DSL-084 `GET /api/admin/dsl/applied/download`

- 適用中の版（`GET /status` の `applied` と同じ版）の本文を、200、`Content-Type: application/yaml`、`Content-Disposition: attachment; filename="dsl-applied-<識別の先頭12文字>.yaml"`、**保存したバイト列のまま**で返します。
- 適用中の版が無い → 404 `DSL_APPLIED_NOT_FOUND`。起動時に読めなかった版（`appliedUnreadable: true`）もダウンロードできます。

### DSL-085 要約（`summary`）

| 項目 | 型 | 意味 |
|---|---|---|
| `schemaCount` | 整数 | スキーマの数 |
| `tableCount` | 整数 | テーブルの数（`view: false`） |
| `viewCount` | 整数 | ビューの数（`view: true`） |
| `columnCount` | 整数 | カラムの数（テーブルとビューの合計） |
| `menuTree` | `MenuNode` の配列 | メニューの木（DSL の順）。`MenuNode` は `label`（`{ja, en}`）・`table`（`{schema, name}` か `null`）・`children`（`MenuNode` の配列） |
| `missingDisplayNames` | `{path, language}` の配列 | 表示名が未設定の場所の**先頭 100 件** |
| `missingDisplayNameTotal` | 整数 | 未設定の場所の総数 |

- 未設定は、空の文字列か空白（全角の空白を含む）だけの文字列です。1つの表示名の `ja`・`en` を別々に数えます（`language` は `ja` か `en`）。
- 数える順と場所:
  1. スキーマの表示名: `schemas.<s>.label`
  2. メニューの項目（DSL の順に深さ優先）: `menus.<i>.label`、`menus.<i>.items.<j>.label` …
  3. スキーマごとにテーブル（DSL の順）: `schemas.<s>.tables.<t>.label`、続けてカラムごと（DSL の順）に `schemas.<s>.tables.<t>.columns.<c>.label` と、固定の選択肢の `schemas.<s>.tables.<t>.columns.<c>.options.items.<k>.label`
- バリデーションの `message` は数えません。

**AC（DSL-085）**: `valid-sample.yaml` → `schemaCount: 1`・`tableCount: 2`・`viewCount: 1`・`columnCount` = 全カラムの数、`missingDisplayNames` に `{path: "schemas.sales.tables.emp_mst.columns.joined_on.label", language: "en"}` を含む。未設定が 150 か所 → 一覧 100 件・`missingDisplayNameTotal: 150`。

### DSL-086 差の表（`diff`：プレビューと適用中の差）

- 比べる相手は、アプリが今使っている適用中のモデル（DSL-061。起動時に読めなかったときは「無い」）です。

`diff` の形:

| 項目 | 型 | 意味 |
|---|---|---|
| `appliedExists` | 真偽値 | 適用中の DSL があるか（無ければすべて `ADDED`） |
| `schemas[]` | `SchemaDiff` | スキーマの差（変わらないものも含めてすべて） |
| `schemas[].name` | 文字列 | スキーマ名 |
| `schemas[].label` | `{ja, en}` | 表示名（プレビューの表示名。減ったスキーマは適用中の表示名） |
| `schemas[].change` | `ADDED`・`REMOVED`・`CHANGED`・`UNCHANGED` | 区分 |
| `schemas[].tables[]` | `TableDiff` | テーブルの差（変わらないものも含めてすべて） |
| `tables[].name` | 文字列 | テーブルの物理名 |
| `tables[].change` | `ADDED`・`REMOVED`・`CHANGED`・`UNCHANGED` | 区分 |
| `tables[].columns[]` | `ColumnDiff` | カラムの差（増えた・減った・変わったものだけ） |
| `columns[].name` | 文字列 | カラムの物理名 |
| `columns[].change` | `ADDED`・`REMOVED`・`CHANGED` | 区分（`UNCHANGED` は使わない） |
| `columns[].changedItems` | 文字列の配列 | 変わった項目の名前（増えた・減ったときは空） |

決まり:

- スキーマは名前で突き合わせます。片方にだけあるスキーマは `ADDED`・`REMOVED` で、その下のテーブルもすべて同じ区分、各テーブルの `columns` はそのテーブルの全カラムを同じ区分で並べます。両方にあるスキーマは、**表示名が違えば `CHANGED`、同じなら `UNCHANGED`**（テーブルの差はテーブルの行で示し、スキーマの区分には影響しない）。
- テーブルは同じスキーマの中で名前で突き合わせます。両方にあるテーブルは、カラムの差が1つでもあるか、`label`・`view`・`primaryKey`（順を含む）・`foreignKeys`（順と中身を含む）のどれかが違えば `CHANGED`、そうでなければ `UNCHANGED`。
- カラムは名前で突き合わせ、次の 21 項目を**この順**に比べ、違う項目の名前を `changedItems` に並べます: `label.ja`・`label.en`・`dbType.name`・`dbType.length`・`dbType.precision`・`dbType.scale`・`dbType.nullable`・`formPart`・`search.enabled`・`search.operator`・`search.default`・`search.collapsed`・`list.visible`・`list.order`・`list.width`・`list.sortable`・`list.defaultSort`・`list.format`・`detail.visible`・`validations`・`options`。
  - `validations` と `options` は並び・対応表の**全体**を1つの項目として比べます（順・`origin`・`message` を含む）。
  - 書かなかった項目と `null` は同じです。
- 並びの順: プレビューの DSL の順、続けて減ったもの（スキーマ・テーブル・カラム）を適用中の DSL の順。
- メニューの差は表に出しません（メニューの木は要約で示す）。

**AC（DSL-086）**

| 適用中 → プレビュー | 期待 |
|---|---|
| 適用中なし | `appliedExists: false`、すべて `ADDED` |
| カラム `dept_name` の `list.order` を 2 → 3、`label.ja` を変更 | `dept_mst: CHANGED`、`columns: [{name: dept_name, change: CHANGED, changedItems: ["label.ja", "list.order"]}]`。スキーマは `UNCHANGED` |
| テーブル `emp_view` を消した | `emp_view: REMOVED`（並びの最後）、その全カラムが `REMOVED` |
| 同じ DSL | すべて `UNCHANGED`、`columns` は空 |
| スキーマ名を `sales` → `sales2` | `sales2: ADDED`（全テーブル ADDED）、続けて `sales: REMOVED` |

### DSL-087 照合の警告（`warnings`）

- プレビューのモデルを、対象DB のスキーマの写し（`07-business-data.md`。照合用の待ちの上限）と比べ、食い違いを警告にします。**警告は失敗にしません**（照合できないときも）。

| `kind` | `path` | 出る条件 | 日本語の文言 | 英語の文言 |
|---|---|---|---|---|
| `TARGET_UNCONFIGURED` | `null` | 対象DB の設定が無い（この1件だけ） | 対象DB の接続先が設定されていないため、照合できませんでした。 | The DSL could not be compared because the target database is not configured. |
| `TARGET_UNAVAILABLE` | `null` | 時間内に応答しない（この1件だけ） | 対象DB が時間内に応答しなかったため、照合できませんでした。 | The DSL could not be compared because the target database did not respond in time. |
| `TARGET_UNAVAILABLE` | `null` | 接続できない（この1件だけ） | 対象DB に接続できなかったため、照合できませんでした。 | The DSL could not be compared because the target database could not be connected. |
| `SCHEMA_MISMATCH` | `schemas.<s>` | DSL のスキーマ名が対象DB の設定のスキーマ名と違う（大文字・小文字を区別）。そのスキーマのテーブルは比べない | DSL のスキーマ「{0}」は対象DB の設定のスキーマと違うため、テーブルを照合できませんでした。 | The tables could not be compared because the DSL schema "{0}" differs from the schema configured for the target database. |
| `TABLE_MISSING` | `schemas.<s>.tables.<t>` | 対象DB にテーブルが無い（そのカラムは比べない） | 対象DB にテーブル「{0}」がありません。 | The table "{0}" does not exist in the target database. |
| `COLUMN_MISSING` | `schemas.<s>.tables.<t>.columns.<c>` | 対象DB にカラムが無い | 対象DB のテーブル「{0}」にカラム「{1}」がありません。 | The column "{1}" does not exist in the table "{0}" of the target database. |
| `TYPE_MISMATCH` | `schemas.<s>.tables.<t>.columns.<c>` | 型が違う（下の比べ方） | カラム「{0}.{1}」の型が対象DB と違います（DSL: {2}、対象DB: {3}）。 | The type of the column "{0}.{1}" differs from the target database (DSL: {2}, target database: {3}). |

- 名前（テーブル・カラム）は大文字・小文字を区別して比べます。並びは DSL の順です。
- 型の比べ方: 型の名前を大文字・小文字を区別せずに比べ、`length`・`precision`・`scale` は **DSL に書いたもの（`null` でないもの）だけ**を比べます。対象DB の長さが 2147483647 を超えるときは長さを無しとみなします。
- 型の書き表し（`{2}`・`{3}`）: 長さがあれば `名前(長さ)`、無くて精度があれば `名前(精度)` か `名前(精度,桁)`、どちらも無ければ `名前`。
- 対象DB の写しのスキーマ名・接続先・部品の例外の文言は警告に入れません。
- 照合の時間は、プレビューの表示（DSL-075）のときだけ指標 `compare` に記録します。

**AC（DSL-087）**: 対象DB の設定なしでプレビューを表示 → 200、`warnings` が `TARGET_UNCONFIGURED` の1件だけ。DSL の `dbType: {name: VARCHAR, length: 10}`・対象DB が `varchar(20)` → `TYPE_MISMATCH`（`DSL: VARCHAR(10)、対象DB: varchar(20)`）。DSL が `length: null` → 長さは比べない（警告なし）。DSL のスキーマ名 `sales`・設定のスキーマ `SALES` → `SCHEMA_MISMATCH` の1件、テーブルの警告なし。

### DSL-088 DSL の管理の `code` の一覧

| `code` | 状態 | 出る API | 意味 |
|---|---|---|---|
| `DSL_INVALID` | 422 | 投入・プレビューの表示・適用・履歴からの戻し | 検証を通らない（`errors`・`total` つき） |
| `DSL_TOO_LARGE` | 413 | 投入 | 本文が投入の上限を超えた |
| `DSL_PREVIEW_NOT_FOUND` | 404 | プレビューの表示・破棄・ダウンロード | プレビューが無い |
| `DSL_PREVIEW_CHANGED` | 409 | 適用 | 見たプレビューが置き換え・破棄された、同時の適用に負けた |
| `DSL_APPLIED_NOT_FOUND` | 404 | 適用中のダウンロード | 適用中の DSL が無い |
| `DSL_REVISION_NOT_FOUND` | 404 | 履歴からの戻し | 履歴に版が無い |
| `TARGET_DB_UNCONFIGURED` | 503 | 生成 | 対象DB の設定が無い |
| `TARGET_DB_UNAVAILABLE` | 503 | 生成 | 対象DB に接続できない・応答しない |
| `DSL_BUSY` | 503 | 重い処理 | ほかの重い処理が進んでいる |

- 1つの `code` の状態コードは1つに固定します。共通の `code`（`VALIDATION_FAILED`・`MALFORMED_REQUEST`・`UNSUPPORTED_MEDIA_TYPE`・`PAYLOAD_TOO_LARGE`・`AUTHENTICATION_REQUIRED` など）は `02-errors-security.md` の定義を使います。
- 各 `code` の説明（題・説明・対処の日本語と英語）と `/api/problems/<code を小文字とハイフンにしたもの>` での公開は `02-errors-security.md` の決まりに従います。説明に接続先・内部の例外の文言・要求の内容を載せません。

### DSL-089 保存と履歴の件数の上限

- プレビューは内部DB の `dsl_previews`（**最大1行**。置くたびに置き換える）、適用の履歴は `dsl_applied_revisions` に、受け取ったバイト列のまま入れます（表と列は `09-internal-db.md`）。
- 履歴の件数の上限は設定 `MASTERSMITH_DSL_HISTORY_LIMIT`（既定 `20`）。1 未満なら起動を止めます。適用のトランザクションの中で、足した順の新しい方から上限の数だけを残し、それより古い版を消します。
- 上限を超えて消えた版は、`history` に出ず、戻すと 404 `DSL_REVISION_NOT_FOUND` です。

**AC（DSL-089）**: `MASTERSMITH_DSL_HISTORY_LIMIT=2` で3回適用 → `history` は2件（2回目・3回目）。1回目の `revisionId` を戻す → 404 `DSL_REVISION_NOT_FOUND`。`MASTERSMITH_DSL_HISTORY_LIMIT=0` → 起動しない。

## 8. 既定の DSL の生成

`POST /api/admin/dsl/preview/generate`（DSL-079）が作る DSL の決まりです。入力は対象DB のスキーマの写し（設定のスキーマ1つの、テーブル・ビュー・カラム・主キー・外部キー・コメント。読み方は `07-business-data.md`）です。

### DSL-100 生成の出力の形

- 出力は UTF-8 の YAML のバイト列で、先頭に固定のコメント1行 `# generated from the target database schema by MasterSmith` を置き、続けて DSL の本体を書きます。
- 項目の並びは、この節で示す順に固定します（根は `version`・`menus`・`schemas`、カラムは DSL-105 の順）。
- **同じ写しからはいつも同じバイト列**を作ります（日時・乱数・実行の環境の値を入れない）。
- 書き出しの形（現行。推奨）: ブロックの形、字下げ 2、1行の幅は無制限（折り返さない）、改行は LF、別名を作らない、Unicode の文字はそのまま、表せない文字はエスケープ。改行の文字（LF・CR・U+0085・U+2028・U+2029）を含む文字列は二重引用符の形でエスケープして書き、読み直した値が元と同じになるようにします。文字列の連結で YAML を組み立てません。
- 作った DSL は、投入と同じ検証（DSL-020）を通したものだけを返します（通らないのは作りの誤りで 500）。
- 接続先・ポート・ユーザー名・パスワード・JDBC の URL・PostgreSQL の database 名は書きません（DSL-063）。

### DSL-101 根とスキーマ

- `version: 2`。
- `schemas` に、写しのスキーマ名（対象DB の設定のスキーマ名。MySQL・MariaDB ではデータベース名と同じ値）を**1つ**置き、`label` は `ja`・`en` ともスキーマ名にします。テーブルはその `tables` の下に置きます。

### DSL-102 テーブルとメニューの並び

- テーブル（ビューを含む）は、物理名を**大文字・小文字を区別せずに**コードポイントの順で比べ、同じなら元の名前のコードポイントの順で並べます。
- `menus` は**1階層**で、テーブルごとに1項目（`label` はテーブルの表示名と同じ、`table: {schema: <スキーマ名>, name: <テーブル名>}`）を、テーブルと同じ順に並べます。`icon` は書きません。

**AC（DSL-102）**: テーブル `b`・`A`・`a` → 並びは `A`・`a`・`b`（`A` と `a` は大文字・小文字を無視して同じ、元の順で `A`（U+0041）が先）。

### DSL-103 表示名

- `ja` はテーブル・カラムのコメント、コメントが無ければ物理名。`en` はいつも物理名です。スキーマの表示名は DSL-101。
- コメントからは、制御文字（LF とタブを除く U+0000〜U+001F、U+007F、U+0080〜U+009F）を取り除きます。取り除いた後に空か空白だけになったら、コメントが無いものとして物理名にします。
- コメントは先頭から **4,096 文字**（コードポイント）までを使い、それより後は切ります。

**AC（DSL-103）**: コメント `部署\u0007コード` → `ja: 部署コード`。コメント `"  "` → `ja` は物理名。5,000 文字のコメント → `ja` は先頭 4,096 文字。コメントに改行を含む → 二重引用符の形で書かれ、読み直すと同じ値。

### DSL-104 テーブル

- `label`（DSL-103）・`view`（ビューなら `true`）・`primaryKey`・`foreignKeys`・`columns` の順。
- ビューは `primaryKey: []`・`foreignKeys: []`。
- `primaryKey` は主キーのカラムを主キーの順に。
- `foreignKeys` は、**参照の先のテーブルが写しにあり、参照の先のカラムがすべてそのテーブルにある**外部キーだけを、`{columns, referencedTable, referencedColumns}` の形で写します（読める権限が無いなどで参照の先が写しに無い外部キーは書かない）。
- `columns` は対象DB のカラムの定義の順（序数の順）。

### DSL-105 カラムの項目と並び

各カラムは次の順と値で書きます（値の決め方は DSL-106〜DSL-110）。

```yaml
<カラム名>:
  label: { ja: <コメントか物理名>, en: <物理名> }
  dbType: { name: …, length: …, precision: …, scale: …, nullable: … }
  formPart: <分類の初期値、または select>
  search: { enabled: <operator があれば true>, operator: <…か null>, default: null, collapsed: false }
  list: { visible: <listed>, order: <listed なら連番、でなければ null>, width: null, sortable: <listed>, defaultSort: <ASC か null>, format: <分類の初期値か null> }
  detail: { visible: <分類の初期値> }
  validations: [ … ]
  options: <REFERENCE の選択肢か null>
```

- `list.order` は、テーブルの中で `list.visible: true` のカラムに、カラムの順に 1 から連番を振ります。
- `list.defaultSort` は、主キーの**最初の**カラムで、そのカラムを一覧に出すときだけ `ASC`。ほかは `null`。

### DSL-106 型の分類（TypeCategoryMapping）

型の名前（MySQL・MariaDB は情報スキーマの `DATA_TYPE`、PostgreSQL は `udt_name`）を大文字・小文字を区別せずに比べ、**上から順に**最初に当たる分類にします。

| 順 | 分類 | 条件 |
|---|---|---|
| 1 | 短い文字列 | `char`・`varchar`・`nchar`・`nvarchar`・`bpchar` で、長さがあり 255 以下 |
| 1' | 長い文字列 | 同じ型で、長さが 256 以上か長さが無い |
| 2 | 長い文字列 | `tinytext`・`text`・`mediumtext`・`longtext`・`clob` |
| 3 | 真偽値 | `boolean`・`bool`。または `tinyint` で、型の全体の表記（MySQL・MariaDB の `COLUMN_TYPE`。前後の空白を除く）が `tinyint(1)` か `tinyint(1)` の後に空白と何かが続くもの（大文字・小文字を問わない）。または `bit` で精度が 1 |
| 4 | 数値 | `tinyint`・`smallint`・`mediumint`・`int`・`integer`・`bigint`・`decimal`・`numeric`・`float`・`double`・`real`・`int2`・`int4`・`int8`・`float4`・`float8` |
| 5 | 日付 | `date` |
| 6 | 日時 | `datetime`・`timestamp`・`timestamptz` |
| 7 | 時刻 | `time`・`timetz` |
| 8 | 対応外 | 上のどれでもない（`json`・`enum`・`year`・`uuid`・`bytea`、PostgreSQL の `bit`（精度 1 以外）など） |

- MySQL 8.4 は `tinyint(1) unsigned` の幅を落として `tinyint unsigned` と返すため、MySQL では符号なしの `tinyint(1)` は数値になります（MariaDB では真偽値）。
- 分類は DSL に書きません（初期値を決めるためだけに使う）。

### DSL-107 分類ごとの初期値

| 分類 | `formPart` | `search.operator`（`enabled`） | 一覧（`visible`・`sortable`） | `detail.visible` | `list.format` |
|---|---|---|---|---|---|
| 短い文字列 | `text` | `CONTAINS`（`true`） | `true` | `true` | `null` |
| 長い文字列 | `textarea` | `CONTAINS`（`true`） | `false` | `true` | `null` |
| 数値 | `number` | `RANGE`（`true`） | `true` | `true` | `NUMBER_GROUPED` |
| 真偽値 | `checkbox` | `CHOICE`（`true`） | `true` | `true` | `BOOLEAN_YES_NO` |
| 日付 | `date` | `RANGE`（`true`） | `true` | `true` | `DATE` |
| 日時 | `datetime` | `RANGE`（`true`） | `true` | `true` | `DATETIME` |
| 時刻 | `text` | `EQUALS`（`true`） | `true` | `true` | `TIME` |
| 対応外 | `text` | `null`（`false`） | `false` | `false` | `null` |

### DSL-108 主キーと外部キーで変わる初期値

- **1つのカラムだけの外部キー**を持つカラム（1つのカラムに複数あれば最初のもの）は、分類によらず `formPart: select`、`search: {enabled: true, operator: CHOICE}`、`options: {source: REFERENCE, table: <参照の先のテーブル>, valueColumn: <参照の先のカラム>, labelColumn: <参照の先のカラム>}` にします。一覧・詳細・書式は分類の初期値のまま。主キーを兼ねても同じです。
- 複数のカラムの外部キーは `foreignKeys` に写すだけで、カラムの初期値は変えません。
- 主キーのカラムは、検索の比べ方が `null` でなければ `EQUALS` にします（外部キーの `select` を除く）。

### DSL-109 DB 上の型（`dbType`）の書き方

| 項目 | 値 |
|---|---|
| `name` | DB が返した型の名前をそのまま（大文字・小文字も変えない）。ただし型の名前が `tinyint`・`smallint`・`mediumint`・`int`・`integer`・`bigint` で、型の全体の表記（`COLUMN_TYPE`）に語 `unsigned`（大文字・小文字を問わない）を含むときは、`<型の名前> unsigned`（例 `int unsigned`） |
| `length` | DB が返した長さ。無い、または 2147483647 を超える（`longtext` など）ときは `null` |
| `precision` | 日時・時刻の分類: 秒の端数の桁が製品の既定（PostgreSQL 6、MySQL・MariaDB 0）と**違うときだけ**その桁、同じか無ければ `null`。日付の分類と、名前が `interval` で始まる型: `null`。そのほか: DB が返した精度 |
| `scale` | DB が返した小数の桁 |
| `nullable` | NULL を許すなら `true` |

**AC（DSL-109）**

| 対象DB のカラム | `dbType` |
|---|---|
| MySQL `int(10) unsigned NOT NULL` | `name: int unsigned`・`nullable: false` |
| MySQL `datetime(3)` | `name: datetime`・`precision: 3` |
| MySQL `datetime` | `precision: null` |
| PostgreSQL `timestamptz`（桁 6） | `name: timestamptz`・`precision: null` |
| PostgreSQL `timestamp(3)` | `name: timestamp`・`precision: 3` |
| PostgreSQL `date` | `precision: null` |
| MySQL `longtext` | `length: null` |

### DSL-110 バリデーション

- NOT NULL で既定値の無いカラムに `{type: required, origin: DB}`。
- 文字列の分類（短い・長い）で `length` が `null` でないカラムに `{type: maxLength, value: <length>, origin: DB}`。
- 並びは `required` → `maxLength`。数値の範囲・一意・`pattern` は作りません。

### DSL-111 生成の大きさ

- 生成した本文が 10,485,760 バイトを超えたら、検証に渡す前に打ち切り、生成を失敗（500）にします。プレビューは変わりません。
- 目安: 100 テーブル × 100 カラムでコメントが無いとき約 6.7MB（コメントの分だけ増える）。超える規模のスキーマは、スキーマを分けるなどの運用で対応します。

### DSL-112 再生成で変わる点

- 既存の DSL を生成し直すと、符号なしの整数の列の `dbType.name` が `int` → `int unsigned` のように変わり、日時・時刻の列で端数の桁が既定と違うものに `precision` が付きます。どちらも差の表（DSL-086）に `dbType.name`・`dbType.precision` の変更として出ます。

**AC（第 8 節のまとめ）**: MySQL の次のスキーマ `shop` から生成する。

```sql
CREATE TABLE dept (code VARCHAR(10) NOT NULL COMMENT '部署コード', note VARCHAR(300), PRIMARY KEY (code));
CREATE TABLE emp (no INT UNSIGNED NOT NULL, dept_code VARCHAR(10) NOT NULL, active TINYINT(1) NOT NULL DEFAULT 1, meta JSON,
  PRIMARY KEY (no), FOREIGN KEY (dept_code) REFERENCES dept (code));
```

期待（要点）:

- `schemas.shop.label: {ja: shop, en: shop}`、`menus` は `dept`・`emp` の2項目（1階層）。
- `dept.columns.code`: `label: {ja: 部署コード, en: code}`、`formPart: text`、`search: {enabled: true, operator: EQUALS}`、`list: {visible: true, order: 1, sortable: true, defaultSort: ASC}`、`validations: [{type: required, origin: DB}, {type: maxLength, value: 10, origin: DB}]`、`options: null`。
- `dept.columns.note`: `formPart: textarea`、`search: {enabled: true, operator: CONTAINS}`、`list: {visible: false, order: null, sortable: false}`、`detail.visible: true`、`validations: [{type: maxLength, value: 300, origin: DB}]`。
- `emp.columns.no`: `dbType.name: int unsigned`、`formPart: number`、`search.operator: EQUALS`、`list: {order: 1, defaultSort: ASC, format: NUMBER_GROUPED}`、`validations: [{type: required, origin: DB}]`。
- `emp.columns.dept_code`: `formPart: select`、`search.operator: CHOICE`、`list.order: 2`、`options: {source: REFERENCE, table: dept, valueColumn: code, labelColumn: code}`、`validations` は `required` と `maxLength 10`。
- `emp.columns.active`: `formPart: checkbox`、`search.operator: CHOICE`、`list: {order: 3, format: BOOLEAN_YES_NO}`、既定値があるため `required` なし。
- `emp.columns.meta`: `formPart: text`、`search: {enabled: false, operator: null}`、`list.visible: false`、`detail.visible: false`、`validations: []`。
- `emp.foreignKeys: [{columns: [dept_code], referencedTable: dept, referencedColumns: [code]}]`。
- 生成した DSL は DSL-020 の検証を通り、2回生成すると同じ識別になる。

## 9. 監査・指標・ログ

### DSL-120 DSL の操作の監査

DSL の操作を、監査の表 `audit_events`（`09-internal-db.md`。共通の列は `02-errors-security.md`）に1件ずつ記録します。**元の操作の確定の後**に記録します。

| 種類（`event_type`） | 結果 | いつ | `dsl_hash` | `dsl_source` | `rejection_kind` |
|---|---|---|---|---|---|
| `DSL_GENERATED` | `SUCCESS` | 生成でプレビューを置いた | 生成した DSL の識別 | `GENERATED` | 空 |
| `DSL_SUBMITTED` | `SUCCESS` | 投入・履歴からの戻しでプレビューを置いた | 置いた DSL の識別 | `UPLOAD`・`PASTE`・`RESTORE` | 空 |
| `DSL_SUBMISSION_REJECTED` | `FAILURE` | 投入を検証で断った／大きさで断った | 本文の識別／（大きさのときは）空 | `UPLOAD`・`PASTE`（大きさのときは問い合わせから分かれば） | 最初の誤りの種類（DSL-035 の `kind`）／`SIZE_LIMIT` |
| `DSL_APPLIED` | `SUCCESS` | 適用を確定した | 足した版の識別 | 版の出どころ | 空 |
| `DSL_PREVIEW_DISCARDED` | `SUCCESS` | プレビューを破棄した | 破棄したプレビューの識別 | その出どころ | 空 |

- ほかに、操作した管理者の利用者 ID（`actor_user_id`）、日時（UTC）、接続元IP、User-Agent（上限まで切り詰める）、トレースID を記録します（共通の列。`02-errors-security.md`）。
- **DSL の本文と対象DB の接続先は記録しません。**

### DSL-121 監査を記録しないとき

- 503 `DSL_BUSY` で断った要求、巻き戻った適用・409・422 の適用、検証を通らなかった履歴からの戻し（422）、404 の破棄・戻し、生成の 503・500、プレビューの表示、状態・履歴・ダウンロードの読み取り。
- 監査の記録に失敗しても DSL の操作は成功させ、アプリのログに ERROR を1回出します（本文は載せない。`02-errors-security.md` の共通の決まり）。

**AC（DSL-120・DSL-121）**: 投入（成功）→ `DSL_SUBMITTED` 1件（`dsl_source: PASTE`、`rejection_kind` 空）。投入（構文の誤り）→ `DSL_SUBMISSION_REJECTED` 1件（`rejection_kind: SYNTAX`、`dsl_hash` = 本文の SHA-256）。適用の 409 → 行が増えない。`DSL_BUSY` → 行が増えない。どの行にも DSL の本文と対象DB の接続先が入らない。

### DSL-122 指標

- 指標 `mastersmith.dsl.operation`（時間の分布。Prometheus では `mastersmith_dsl_operation_milliseconds_*`。`01-platform.md`）。タグは次の2つだけです。
  - `operation`: `generate`・`submit`・`restore`・`apply`・`discard`・`compare`（`compare` はプレビューの表示の中の照合だけの時間）
  - `outcome`: `success`・`rejected`（想定内の拒否: 422・409・404・大きさ）・`failed`（生成の 503・想定外の失敗、照合できなかった `compare`）・`busy`（503 `DSL_BUSY`）

### DSL-123 ログ

| いつ | レベル | 文言 | キー（値だけ。本文・接続先は出さない） |
|---|---|---|---|
| 操作ごと（指標を記録したとき） | INFO | `DSL の操作を終えました` | `dsl.operation`・`dsl.outcome`・`dsl.durationMs`・`dsl.hash`（先頭 12 文字）・`dsl.source` |
| 起動時に適用中の DSL を読めない | ERROR | `適用中の DSL を読めないため、適用中の DSL が無い状態で起動します` | `dsl.hash`（先頭 12 文字）・`dsl.revisionId`・`dsl.errorKinds`（誤りの種類の重なりを除いた一覧） |
| 起動時に深すぎるメニューの枝を落とした | WARN | `適用中の DSL のメニューの深すぎる枝を落として起動します` | `dsl.hash`（先頭 12 文字）・`dsl.prunedMenuItems`・`dsl.menuDepthLimit`（`5`） |
| `pattern` の確かめを時間で打ち切った／受け付けられなかった | WARN | 現行: `正規表現の確かめを時間の上限で打ち切りました`／`正規表現の確かめを受け付けられませんでした` | `reason`（`timeout`・`rejected`）・`timeoutMillis` |

- 想定内の失敗（413・409・422・503）は WARN 以下でスタックトレースなし、想定外（500）は ERROR でスタックトレースつき（`02-errors-security.md`）。
- 誤り・モデル・誤りの応答の項目を TRACE などのログに文字として出すときは、利用者が書いた値（場所・埋める値・文言・名前・表示名）を出さず、種類・位置・件数・識別の先頭 12 文字だけを出します。

### DSL-124 画面との関係

- DSL の管理画面（`/admin/dsl`。今の状態・プレビュー・投入・履歴のタブ、確かめの表示、失敗の知らせ）は、この節の API だけを使います。見た目と操作の流れは `08-ui.md` が定めます。
- 画面での 10MB の案内などの確かめは補助で、正はサーバー側の検証（DSL-032）です。

## 10. 実装との食い違いの注・確かめきれなかった点

この仕様は現行の実装（`backend/src/main/java/cherry/mastersmith/dsl`・`dslmanage`、`backend/src/main/resources/dsl/dsl-schema-v2.json`）を正として書きました。補いの文書との食い違いは次のとおりです。

| # | 箇所 | 補いの文書の記述 | 実装（この仕様が採ったもの） |
|---|---|---|---|
| 1 | 本文の大きさの上限（DSL-021） | Intent 260923-dsl-schema-loader の要件・機能設計・契約は 5MB | 10MB（10,485,760 バイト）。U3 の NFR 要件の決定で上げた（実装の注にも記録あり） |
| 2 | 表示名の未設定（DSL-003・DSL-085） | JSON Schema の説明は「空の文字列は未設定として扱う」 | 空の文字列に加え、空白だけ（全角の空白を含む）の文字列も未設定として数える |
| 3 | 生成が 10MB を超えたとき（DSL-111） | `docs/dsl.md` は「生成を失敗にします」とだけ書く | 共通の想定外の失敗（500）。専用の `code` は無く、監査も記録しない |
| 4 | 生成の失敗の指標（DSL-122） | `docs/dsl.md` は `outcome` の値を挙げるだけ | 対象DB の設定なし・接続できない（503）の生成も `outcome=failed` |

確かめきれなかった点（テストを流しておらず、ソースを読んだ範囲での判断）:

- DSL-015 のマージのキー（`<<`）: 読み込みの設定でマージを無効にしているため、ふつうのキーとして扱われ構文の誤り（書式に無い項目）になると判断しました。これを直接確かめるテストは見当たりませんでした。
- DSL-024 の `? [a, b]` の形のキーが `dsl.yaml.keyNotScalar` になること、DSL-030 の `version: 0x2` を 2 と読むことは、ソースの読み取りによる判断です。
- DSL-051 の `pattern` の確かめの実行器の大きさ（同時 2 件・待ち 16 件）は現行の値で、埋まったときの判定（`invalidPattern`）が外から見える唯一の効き目です。クローンが同じ値を持つ必要までは無いと考え、「現行は」と書きました。
- DSL-085 の空白の判定は、現行が Java の `String.isBlank`（`Character.isWhitespace`）による点まで確かめました。画面の側（`trim()`）とは、ノーブレークスペースなどの扱いがわずかに違いえます。
- DSL-086 で、バリデーションの `value` の比べ方（`1` と `1.0` を同じとみなすか）は確かめていません（現行は数の表し方まで含めて比べている可能性があります）。
