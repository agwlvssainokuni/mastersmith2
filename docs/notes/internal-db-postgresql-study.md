# 内部DB の別の DB への対応の下調べ（PostgreSQL・MySQL・MariaDB）

内部DB（既定は組み込みの H2）を PostgreSQL でも動かす対応の前に、2026-11-14 と 2026-11-17 に行った捨ての試しとコードの洗い出しの結果のうち、まだ役に立つ部分を残した文書です。PostgreSQL の対応は実装済みで、今の振る舞いは `docs/internal-db.md` と `docs/spec/09-internal-db.md` が正です。ここでは、そこに書いていない試しの事実と、内部DB を MySQL・MariaDB へ広げるときの差の参考を残します。

確かめた事実と、確かめていない見込みを分けて書きます。見込みには「見込み」と明記します。

## 1. 試しの条件と作り直し方

- DB: H2 2.4.240（比べるための基準）・PostgreSQL 18.6・MySQL 26.10.0・MariaDB 13.0.2。イメージはその時点の `compose.yaml` と同じ版とダイジェスト。今の内部DB の PostgreSQL は 19 系で、ここに書いた PostgreSQL の結果は 18.6 のもの。
- 部品: Hibernate ORM 7.4.13.Final、JDBC ドライバーは postgresql 42.7.14・mysql-connector-j 9.7.0・mariadb-java-client 3.5.10、Flyway 12.4.0。
- 区分の部品は、ビルド済みの本体のクラス（`RowLockFailures`・`RoleStoreClassifier`・`StoreFailureClassifier`）をそのまま呼んで判定した。Hibernate は Spring なしで直接使った（Spring Data のリポジトリの口は通していない）。
- 表は本番の移行（V10〜V12）と同じ制約の名前で、`users`・`roles`・`user_role_assignments`・`work_role_selections`・`groups`・`group_members`・`permission_settings` を作った（列は判定に要るものだけ）。
- 試しのコードは残していない。作り直すときは、上の表を作り、2つのスレッドで排他と書き込みを競わせ、例外の連なりを区分の部品に渡す形で再現できる。
- PostgreSQL の内部DB の結合テストは、今は `./gradlew :backend:internalDbPostgresTest` で流せる（`docs/verification.md`）。MySQL・MariaDB を足すときも、同じ形の組を作るのが近道。

## 2. PostgreSQL で確かめた事実（仕様に書いていないもの）

### 排他と待ち

| 場合 | 設定なし | `lock_timeout` = 2 秒 | H2（基準） |
|---|---|---|---|
| 排他の上限のヒント 3000 ms | 3.0 秒で切れる | 3.0 秒で切れる（ヒントが勝つ） | 3.0 秒で切れる |
| 書き込みの待ち（ネイティブの UPDATE・JPQL の一括更新） | 上限なし（10 秒で打ち切った） | 2.0 秒で切れる | 約 2.0 秒で切れる |
| 確定前の同じ一意の鍵への追加の待ち | 上限なし | 2.0 秒で切れる | 約 2.0 秒で切れる |
| 行き詰まり（デッドロック） | 約 1 秒で検出（`deadlock_timeout`） | 同じ | 検出される |
| 親の行に排他をかけている間の子の追加 | 待たない | 待たない | 待たない |

- `PESSIMISTIC_WRITE` は PostgreSQL では `FOR NO KEY UPDATE` になる（H2 は `FOR UPDATE`）。親の行の排他が子の追加を止めない点は H2 と同じ。
- Hibernate は待ちの上限のヒントを、問い合わせの間だけ `lock_timeout` の上書きで当て、終わると接続の元の値に戻す。ヒント付きの排他の後、`SKIP LOCKED` の後、ヒント付きの排他が待ち切れて失敗した後の同じ接続の次のトランザクションのどれでも、接続の 2 秒のままだった。
- 設定が無いときの問い合わせの上限（JDBC の query timeout）の打ち切りは SQLState 57014 で、例外は `org.hibernate.QueryTimeoutException` になる。`RowLockFailures` は `jakarta.persistence.QueryTimeoutException` を見るため、これは排他の失敗に数えない。
- 接続ごとに `lock_timeout` を 2 秒にしたまま、空の PostgreSQL に V1〜V14 が 365 ms で通った（起動時の移行も 2 秒の上限の下で動く）。外の接続が移行の履歴の表を握っているときの影響は確かめていない。

### 失敗の後のトランザクション

- トランザクションの中で SQL が失敗すると、その後の SQL はすべて失敗する（SQLState 25P02）。制約の違反だけでなく、排他の待ち切れでも同じ。Hibernate はどちらでも巻き戻しの印を付ける。H2 は待ち切れでは印を付けず、次の SQL も通る。
- 2026-11 の時点で、内部DB に触れる例外の catch（対象DB の SQL を除く）を洗い出し、失敗の後に同じトランザクションで SQL を続ける経路は無いことをコードで確かめた（結果を返してその場で止める・巻き戻しの印を付けて返す・例外のまま投げる・トランザクションの外で受けて新しいトランザクションで続ける、のどれか）。経路を足すときは、この形のどれかに当てる。

### 違反と制約

- CHECK の制約の違反は SQLState 23514 で、制約の名前が取れる（H2 は取れない）。区分は H2 と同じく想定外の失敗。
- 違反の文には、H2 と同じく重なった値が入る（`Key (email)=(...)` の形）。
- 標準の `MERGE … USING` は、同時に同じ鍵を入れると、後の側が先の側の確定まで待ってから 23505 で失敗する（H2 側の振る舞いは確かめていない）。

### 型と移行

- `@Lob byte[]` は PostgreSQL の `bytea` に対して `ddl-auto: validate` で失敗する（`oid` を期待する）。H2 の `BINARY LARGE OBJECT` と `bytea` の両方で通ったのは、`@JdbcTypeCode(SqlTypes.LONG32VARBINARY)`（`@Lob` なし）、`@Column(length=10485760)` だけの `byte[]`、`@JdbcTypeCode(VARBINARY)`＋長さ。`@JdbcTypeCode(LONGVARBINARY)` と何も付けない `byte[]` は H2 で失敗する。
- H2 の移行 V1〜V14 をそのまま PostgreSQL に流すと、通らないのは V3（`BINARY(32)`）・V5（`BINARY LARGE OBJECT`）・V8（`BINARY(32)`・`STORED` の無い生成列）の3本だけだった。
- 名前の無い主キーは DB が別名を付ける（H2 は `CONSTRAINT_xx`、PostgreSQL は `<表>_pkey`）。名前で区分する制約には必ず名前を付ける。
- IDENTITY の表に値を指定して行を入れても、PostgreSQL の採番は進まない。移行で固定の行を入れるときは、負の ID など採番と重ならない値にする（今の `login_attempt_states` の -1〜-8 の形）。
- Flyway の置き場は再帰して探される。`db/migration` の下に別の DB の一式を置くと混ざる。兄弟の置き場（`db/migration-postgresql` の形）なら、jar の中でも手元のフォルダでも混ざらない。

## 3. MySQL・MariaDB へ広げるときの差（参考）

内部DB の MySQL・MariaDB への対応は範囲の外にした。今のアプリは `jdbc:h2:` と `jdbc:postgresql:` 以外の接続先で起動を止める（`docs/spec/09-internal-db.md` の IDB-001）。広げるときは、次の差が出発点になる。

### 試しで確かめた差

- **違反の区分**: 一意の制約・外部キーとも SQLState が 23000 にまとまり、今の区分の部品（SQLState で見る）ではすべて想定外の失敗になる。Hibernate の `ConstraintViolationException.getKind()`（UNIQUE・FOREIGN_KEY）と制約の名前は、H2・PostgreSQL・MySQL・MariaDB の4つすべてで取れた。
- **主キーの名前**: MySQL は `表名.PRIMARY`、MariaDB は `PRIMARY` だけで、誤りの文にも表の名前が入らない。主キーの重なりを表の名前で見分ける今のやり方は MariaDB では使えない。
- **排他の上限のヒント**: MariaDB は `FOR UPDATE WAIT 3` になり 3 秒で切れる。MySQL はヒントが効かず、`innodb_lock_wait_timeout` の既定 50 秒まで待った（50.1 秒を測った）。
- **書き込みの待ち**: 両方とも既定 50 秒。
- **親の行の排他と子の追加**: 親の行に排他をかけている間の子の追加は、両方とも待つ（H2・PostgreSQL は待たない）。
- **分離レベル**: 既定は REPEATABLE READ（H2・PostgreSQL は READ COMMITTED）。
- **DDL**: `permission_settings` の主キー（`VARCHAR(256)` ×3）は両方とも作れない（エラー 1071。索引の鍵の上限 3,072 バイトを超える）。MySQL は表の名前 `groups` を引用符で囲まないと作れない（予約語）。DDL はその場で確定し、巻き戻せない。
- **照合順序**: 既定は大文字と小文字を区別しない。MySQL 8 以降の既定（`utf8mb4_0900_ai_ci`）はアクセントも区別しない。

### 差から見える手直し（見込み。確かめていない）

- 違反の区分を SQLState ではなく `getKind()` と制約の名前で見る形にすれば、4つの DB の差をまとめて吸収できる見込み。主キーには名前を付けられないため、主キーの重なりの見分け方は別に要る。
- 待ちの上限は、MySQL では接続ごとに `innodb_lock_wait_timeout` を設定する形になる見込み（秒の単位）。ヒントに頼る排他の読み取りの 3 秒は、MySQL では効かない前提で設計し直す。
- 親の行の排他が子の追加を止めるため、親を排他で読んでから子を足す流れ（ロール・グループの変更など）の待ちと行き詰まりの起こり方が H2・PostgreSQL と変わる。結合テストで確かめる。
- REPEATABLE READ では、排他の後に数える設計（最後の有効な管理者を無くさない判定など）の読み方が変わりうる。分離レベルを READ COMMITTED に揃えるかを決めてから確かめる。
- メールアドレスや名前の一意の判定は、照合順序を明示しないと H2・PostgreSQL と結果が変わる（大文字と小文字・アクセントの違いを同じとみなす）。
- `permission_settings` の主キーは長さか形を変える必要がある。表の名前 `groups` は引用符で囲む。移行は MySQL・MariaDB 用に別の一式を置く（DDL が巻き戻せないため、移行の途中の失敗で表が半端に残る見込み）。
- 待ち切れと行き詰まりの SQLState・業者の誤りの番号は、下調べでは確かめていない。`RowLockFailures` の判定の表（今は H2 と PostgreSQL の値）に足す値は、試しで確かめてから決める。
