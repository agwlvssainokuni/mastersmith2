# 内部DB（internaldb）のテストの PCL

`backend/src/test/java/cherry/mastersmith/internaldb/` の下のテストを、マトリクス型の PCL に書き起こしたものです。書き方は `docs/pcl/README.md` に従います。テストの部品（`testsupport/`）は表にしていませんが、その中の本物のテスト（`InternalDbPostgresRuntimeCheckTest`）は表にしました。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `internaldb/InternalDbConfigurationFilesTest.java` | [Unit] |
| `internaldb/InternalDbBoundaryArchitectureTest.java` | [Arch] |
| `internaldb/PgTestBoundaryArchitectureTest.java` | [Arch] |
| `internaldb/platform/InternalDbUrlResolverTest.java` | [Unit] |
| `internaldb/platform/InternalDbKindTest.java` | [Unit] |
| `internaldb/platform/StartupFailureReporterTest.java` | [Unit]（実際の Flyway と H2 のメモリを使う列を含む） |
| `internaldb/platform/InternalDbPoolCustomizerTest.java` | [Unit] |
| `internaldb/platform/InternalDbH2PreviousVersionIT.java` | [IT] |
| `internaldb/platform/InternalDbStartupFailureIT.java` | [IT] |
| `internaldb/platform/InternalDbSecretLeakIT.java` | [IT] |
| `internaldb/migration/H2MigrationFilesUnchangedTest.java` | [Unit] |
| `internaldb/migration/MigrationSetsConsistencyTest.java` | [Unit] |
| `internaldb/testsupport/InternalDbPostgresRuntimeCheckTest.java` | [Unit] |
| `internaldb/postgres/InternalDbPostgresMigrationIT.java` | [Pg-IT] |
| `internaldb/postgres/InternalDbPostgresMigrationFailureIT.java` | [Pg-IT] |
| `internaldb/postgres/InternalDbPostgresStartupFailureIT.java` | [Pg-IT] |
| `internaldb/postgres/InternalDbPostgresHealthIT.java` | [Pg-IT] |
| `internaldb/postgres/InternalDbPostgresBaselineIT.java` | [Pg-IT] |
| `internaldb/postgres/PgSecretLeakIT.java` | [Pg-IT] |
| `internaldb/postgres/PgSharedAppSmokeIT.java` | [Pg-IT] |
| `internaldb/postgres/PgRowLockWaitIT.java` | [Pg-IT] |
| `internaldb/postgres/PgWriteWaitIT.java` | [Pg-IT] |
| `internaldb/postgres/PgSkipLockedLoginIT.java` | [Pg-IT] |
| `internaldb/postgres/PgDeadlockIT.java` | [Pg-IT] |
| `internaldb/postgres/PgLockFailureClassificationIT.java` | [Pg-IT] |
| `internaldb/postgres/PgKeyConflictIT.java` | [Pg-IT] |
| `internaldb/postgres/PgViolationClassificationIT.java` | [Pg-IT] |
| `internaldb/postgres/PgCaseSensitivityIT.java` | [Pg-IT] |
| `internaldb/postgres/PgFailureTransactionIT.java` | [Pg-IT] |
| `internaldb/postgres/PgPortableSqlIT.java` | [Pg-IT] |
| `internaldb/postgres/PgUserSearchIT.java` | [Pg-IT] |
| `internaldb/postgres/PgBinaryRoundTripIT.java` | [Pg-IT] |
| `internaldb/postgres/PgTimeRoundTripIT.java` | [Pg-IT] |

パスは `backend/src/test/java/cherry/mastersmith/` からの相対です。

## 表の目次

1. InternalDbUrlResolver・InternalDbSettings（内部DB の種類の判断）（21 列）
2. InternalDbKind・InternalDbFlywayCustomizer（種類ごとの設定と移行の置き場）（5 列）
3. application.yaml の内部DB の値（設定ファイル）（3 列）
4. InternalDbPostgresRuntimeCheck（PostgreSQL のテストのコンテナの実行環境の確かめ）（9 列）
5. StartupFailureReporter・InternalDbStartupException（起動の失敗の分類と記録）（20 列）
6. InternalDbPoolCustomizer・InternalDbPlatformConfiguration（接続プールへの設定）（15 列）
7. アプリの起動の失敗（内部DB の判断・接続・移行の失敗と秘密の伏せ）（10 列）
8. アプリの起動の成功と移行の結果（H2 の前の版・PostgreSQL の新しい DB）（10 列）
9. 移行のファイル（H2 用の不変と、H2 用・PostgreSQL 用の突き合わせ）（27 列）
10. PostgreSQL のテストの共有の部品（PgSharedAppSmokeIT）（2 列）
11. アプリの要求の待ちと行き詰まり（PostgreSQL の待ちの上限）（8 列）
12. 排他の失敗の分類と鍵の重なり（RowLockFailures・RoleStore・DslPreviewRepository）（8 列）
13. 違反の区分・大文字と小文字・失敗の後のトランザクション（PostgreSQL の上の API）（24 列）
14. 書き直した SQL の結果と文の数（PostgreSQL の上のリポジトリ）（10 列）
15. 利用者の検索（PostgreSQL の上の `GET /api/admin/users?q=`）（15 列）
16. 大きなバイナリとハッシュの往復（PostgreSQL の bytea）（7 列）
17. 時刻の往復と期限の境（PostgreSQL の上の時刻）（10 列）
18. 構造の決まり（内部DB の起動の部品と PostgreSQL のテスト）（11 列）

（合計 18 表・215 列）

## 重複候補の要約

重複が疑われる列の組は 35 組です（各表の「3. 変換メモ」の重複候補の数。Pg-IT・SecretLeakIT・境界テストなど決まりで必要なものは「まとめる候補」として数えています）。目立つものは次のとおりです。

1. `PgLockFailureClassificationIT#previewPlaceIsALockFailure` と `PgWriteWaitIT#previewPlaceIsALockFailure`: 同じ行を握り同じ `place` を呼んで排他の失敗の分類を見る。後者が待ちの窓と元の行も見るため前者を包む（表「排他の失敗の分類と鍵の重なり」C03・C05）。
2. `PgCaseSensitivityIT#emailAddresses`（大文字の招待）と `PgViolationClassificationIT#duplicateEmails`（登録済みの宛先）: どちらも大文字にした登録済みのメールアドレスの招待が 409 INVITATION_EMAIL_REGISTERED（表「違反の区分・大文字と小文字・失敗の後のトランザクション」C24・C01）。
3. `PgCaseSensitivityIT#roleNames`・`groupNames` の「同じ名前」の組と `PgViolationClassificationIT#duplicateNames`: 同じ名前の2回目が 409（同表 C18・C03、C22・C04）。
4. `InternalDbPoolCustomizerTest#postgresDataSourceGetsTheStatement` と `#setterWorksBeforeTheFirstConnection`: どちらも始まっていない Hikari に lock_timeout の文が入りプールが始まらないことを見る（表「InternalDbPoolCustomizer」C01・C06）。
5. `MigrationSetsConsistencyTest#foreignKeysKeepTheirNames` の ON DELETE の確かめと `#postgresMigrationsAvoidH2Spellings`（ON DELETE）: 後者がすべてのファイルを見るため前者を包む（表「移行のファイル」C19・C20）。
6. `PgSharedAppSmokeIT#holderMakesAppWriteWait` と `PgWriteWaitIT#workRoleSaveIsBusy`: 行を握られた書き込みが書き込みの窓で切れる同じ形。前者は部品の動作の確かめで、クラスの説明も吸収してよいと書く（表「アプリの要求の待ちと行き詰まり」C04・C03）。
7. `InternalDbStartupFailureIT` と `InternalDbSecretLeakIT`: 対応しない種類と閉じたポートの2つの入力で、秘密が出ないことを重ねて見る（表「アプリの起動の失敗」C01・C04、C03・C05）。SecretLeakIT は決まりで必要なため、秘密の確かめを寄せる「まとめる候補」。

要確認は、`StartupFailureReporterTest#findsSqlStateInsideAChain`（優先の判断を1つの連なりで確かめていない）、`InternalDbKindTest#flywayCustomizerDoesNothingWithoutAKind`（2つの入力を最後にまとめて確かめる）、`PgUserSearchIT`（H2 の側の同じ見本の表との重なり、400 の code を見ていない）などです。

## 表

### InternalDbUrlResolver・InternalDbSettings（内部DB の種類の判断）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ InternalDbUrlResolver.resolve(url) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.2 | └ InternalDbSettings.from(Environment)（`spring.datasource.url` を読む） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[URL の値]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ H2 のファイルの URL（`jdbc:h2:file:`） | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ H2 のメモリの URL（`jdbc:h2:mem:`） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ PostgreSQL の完全な URL（`jdbc:postgresql://…`） |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.4 | └ 接頭辞だけの `jdbc:postgresql:` |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ MySQL の URL |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.6 | └ MariaDB の URL |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 大文字の `jdbc:POSTGRESQL:` |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 大文字の `jdbc:H2:` |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 先頭に空白のある PostgreSQL の URL |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ `jdbc:` だけ |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.11 | └ `jdbc:` の無い `postgresql://…` |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.12 | └ null |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.13 | └ 空文字 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.14 | └ 空白1字 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.15 | └ 空白3字 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.16 | └ タブ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.17 | └ 改行 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.18 | └ プロパティが環境に無い |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[判断の結果（resolve）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ Supported(H2) | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ Supported(POSTGRESQL) |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ Unsupported |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ Empty |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-2 | **[InternalDbSettings]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ resolution が Supported(POSTGRESQL)、kind が POSTGRESQL |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.2 | └ toString に URL の値を含まない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.3 | └ resolution と kind がどちらも空（判断しない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.4 | └ resolution が Empty、kind が空 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.5 | └ resolution が Unsupported、kind が空 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDbUrlResolverTest#resolvesSupportedKinds`（H2 のファイル） [Unit]
- C02: `InternalDbUrlResolverTest#resolvesSupportedKinds`（H2 のメモリ） [Unit]
- C03: `InternalDbUrlResolverTest#resolvesSupportedKinds`（PostgreSQL の完全な URL） [Unit]
- C04: `InternalDbUrlResolverTest#resolvesSupportedKinds`（接頭辞だけ） [Unit]
- C05: `InternalDbUrlResolverTest#resolvesUnsupported`（MySQL） [Unit]
- C06: `InternalDbUrlResolverTest#resolvesUnsupported`（MariaDB） [Unit]
- C07: `InternalDbUrlResolverTest#resolvesUnsupported`（大文字の POSTGRESQL） [Unit]
- C08: `InternalDbUrlResolverTest#resolvesUnsupported`（大文字の H2） [Unit]
- C09: `InternalDbUrlResolverTest#resolvesUnsupported`（先頭の空白） [Unit]
- C10: `InternalDbUrlResolverTest#resolvesUnsupported`（`jdbc:` だけ） [Unit]
- C11: `InternalDbUrlResolverTest#resolvesUnsupported`（`jdbc:` 無し） [Unit]
- C12: `InternalDbUrlResolverTest#resolvesEmpty`（null） [Unit]
- C13: `InternalDbUrlResolverTest#resolvesEmpty`（空文字） [Unit]
- C14: `InternalDbUrlResolverTest#resolvesEmpty`（空白1字） [Unit]
- C15: `InternalDbUrlResolverTest#resolvesEmpty`（空白3字） [Unit]
- C16: `InternalDbUrlResolverTest#resolvesEmpty`（タブ） [Unit]
- C17: `InternalDbUrlResolverTest#resolvesEmpty`（改行） [Unit]
- C18: `InternalDbUrlResolverTest#settingsFromEnvironment` [Unit]
- C19: `InternalDbUrlResolverTest#settingsWithoutProperty` [Unit]
- C20: `InternalDbUrlResolverTest#settingsEmptyAndUnsupported`（空文字） [Unit] — 1つのメソッドの2つの独立した入力を列に分けた
- C21: `InternalDbUrlResolverTest#settingsEmptyAndUnsupported`（MySQL） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C14 と C15（空白1字と3字）は同じ同値クラス（空白だけ）。引数の1行で費用は小さいが、片方は消す候補。
- 重複候補: C05 と C06（MySQL と MariaDB）は「対応しない別の種類」の同じ同値クラス。片方は消す候補（ほかの対象DB の名前を並べる意図なら残してよい）。
- 重複候補: C18 と C03、C20 と C13、C21 と C05 は、resolve の判断を InternalDbSettings 経由でもう一度確かめている。C18 は toString で URL を伏せることも見るため価値あり。C20・C21 は C13・C05 と判断の部分が重なるが、kind が空になることを見るため残してよい（まとめる候補）。

### InternalDbKind・InternalDbFlywayCustomizer（種類ごとの設定と移行の置き場）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |
| IN | IN-1.1 | └ InternalDbKind の値（urlPrefix・migrationLocation・connectionInitSql） | ◯ | ◯ |   |   |   |
| IN | IN-1.2 | └ InternalDbFlywayCustomizer.customize |   |   | ◯ | ◯ | ◯ |
| IN | IN-2 | **[種類（判断の結果）]** |   |   |   |   |   |
| IN | IN-2.1 | └ H2 | ◯ |   |   | ◯ |   |
| IN | IN-2.2 | └ POSTGRESQL |   | ◯ | ◯ |   |   |
| IN | IN-2.3 | └ 判断なし（設定が空） |   |   |   |   | ◯ |
| IN | IN-2.4 | └ Unsupported |   |   |   |   | ◯ |
| OU | OU-1 | **[種類の値]** |   |   |   |   |   |
| OU | OU-1.1 | └ H2: 接頭辞 `jdbc:h2:`・置き場 `classpath:db/migration`・接続ごとの文は無し | ◯ |   |   |   |   |
| OU | OU-1.2 | └ PostgreSQL: 接頭辞 `jdbc:postgresql:`・置き場 `classpath:db/migration-postgresql`・接続ごとに lock_timeout を 2 秒にする文 |   | ◯ |   |   |   |
| OU | OU-2 | **[Flyway の置き場]** |   |   |   |   |   |
| OU | OU-2.1 | └ PostgreSQL の置き場だけになる |   |   | ◯ |   |   |
| OU | OU-2.2 | └ H2 の置き場だけになる |   |   |   | ◯ |   |
| OU | OU-2.3 | └ 置き場を変えない（既定のまま） |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDbKindTest#h2Settings` [Unit]
- C02: `InternalDbKindTest#postgresSettings` [Unit]
- C03: `InternalDbKindTest#flywayCustomizerPicksTheLocation`（PostgreSQL） [Unit]
- C04: `InternalDbKindTest#flywayCustomizerPicksTheLocation`（H2） [Unit] — 1つのメソッドの2つの入力を列に分けた
- C05: `InternalDbKindTest#flywayCustomizerDoesNothingWithoutAKind` [Unit] — 判断なしと Unsupported を同じ設定に続けて当て、最後に1回だけ確かめるため1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C03・C04 の置き場は C01・C02 の migrationLocation と同じ値だが、対象（customize が値を写すか）が違う。
- C05 は2つの入力を同じ設定に続けて当てて最後に1回だけ確かめるため、片方だけで置き場が変わる誤りは見分けられない。[要確認: 入力ごとに確かめる形に分けるか]

### application.yaml の内部DB の値（設定ファイル）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象（コメントの行を除いた application.yaml）]** |   |   |   |
| IN | IN-1.1 | └ ロガーのレベル | ◯ |   |   |
| IN | IN-1.2 | └ `spring.datasource` の環境変数の名前と既定値 |   | ◯ |   |
| IN | IN-1.3 | └ Flyway の置き場の既定 |   |   | ◯ |
| OU | OU-1 | **[設定の値]** |   |   |   |
| OU | OU-1.1 | └ PostgreSQL のドライバーと Hibernate の JDBC の誤りのロガーが OFF | ◯ |   |   |
| OU | OU-1.2 | └ URL・ユーザー名・パスワード・プールの上限・プールの名前の環境変数の名前と既定値が変わっていない |   | ◯ |   |
| OU | OU-1.3 | └ 既定の置き場が H2 の `classpath:db/migration` |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDbConfigurationFilesTest#loggersStayOff` [Unit]
- C02: `InternalDbConfigurationFilesTest#datasourceEnvironmentVariablesAreUnchanged` [Unit]
- C03: `InternalDbConfigurationFilesTest#defaultFlywayLocationIsH2` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 の既定の置き場は、表「InternalDbKind・InternalDbFlywayCustomizer」の C01（H2 の置き場）と値が同じだが、こちらは設定ファイルの既定を見るため対象が違う。重複ではない。
- C01 は、表「アプリの起動の失敗」でログに秘密が出ないことの前提（ロガーを止める）を設定の側から確かめる。

### InternalDbPostgresRuntimeCheck（PostgreSQL のテストのコンテナの実行環境の確かめ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ decide(実行環境の有無, 必須か) | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ |
| IN | IN-1.2 | └ requiresContainerRuntime(CI の値, プロパティの値) |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2 | **[実行環境]** |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ある | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 無い |   |   | ◯ |   |   |   |   |   | ◯ |
| IN | IN-3 | **[必須か（decide の引数）]** |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 必須でない | ◯ |   |   |   |   |   |   |   | ◯ |
| IN | IN-3.2 | └ 必須 |   | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-4 | **[CI・プロパティの値]** |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ CI が true、プロパティ無し |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4.2 | └ CI 無し、プロパティが true |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-4.3 | └ CI が大文字の TRUE、プロパティが false |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4.4 | └ どちらも無し |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.5 | └ CI が false、プロパティが空 |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[判断]** |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 例外を出さない（テストを進める） | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ IllegalStateException（飛ばさずに失敗） |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ TestAbortedException（決まった文言で中断） |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.4 | └ 必須（true） |   |   |   | ◯ | ◯ | ◯ |   |   |   |
| OU | OU-1.5 | └ 必須でない（false） |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-2 | **[ログ]** |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ WARN が1件だけで、統合しないことを伝える文言を含む |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDbPostgresRuntimeCheckTest#available`（必須でない） [Unit]
- C02: `InternalDbPostgresRuntimeCheckTest#available`（必須） [Unit]
- C03: `InternalDbPostgresRuntimeCheckTest#failsWhenRequired` [Unit]
- C04: `InternalDbPostgresRuntimeCheckTest#requiresContainerRuntime`（CI が true） [Unit]
- C05: `InternalDbPostgresRuntimeCheckTest#requiresContainerRuntime`（プロパティが true） [Unit]
- C06: `InternalDbPostgresRuntimeCheckTest#requiresContainerRuntime`（大文字の TRUE） [Unit]
- C07: `InternalDbPostgresRuntimeCheckTest#requiresContainerRuntime`（どちらも無し） [Unit]
- C08: `InternalDbPostgresRuntimeCheckTest#requiresContainerRuntime`（false と空） [Unit]
- C09: `InternalDbPostgresRuntimeCheckTest#abortsWithWarningLocally` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。C07 と C08 は同じ結果（false）だが、値が無い場合と false・空の場合で同値クラスが違う。
- `testsupport/` の下にあるが、本物のテストのため表にした。決まり（コンテナの実行環境が無いときに警告して飛ばす・CI では飛ばさない）を確かめる。

### StartupFailureReporter・InternalDbStartupException（起動の失敗の分類と記録）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ classify(例外) | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.2 | └ forResolution(URL の判断の結果) |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| IN | IN-1.3 | └ log(報告) |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |
| IN | IN-1.4 | └ InternalDbStartupException の生成 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-2 | **[例外の形]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 単独の SQLException（文に接続先・利用者名・パスワードを含む） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ SQLState も Flyway の型も無い例外の連なり |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 包まれた連なりの奥に SQLState のある SQLException |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ SQLException の上に 12 段の包み（深さの上限 10 の先） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 原因が輪になった連なり |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ Flyway の実際の移行の失敗（3 本目の SQL が壊れている、H2 のメモリ） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.7 | └ Flyway の適用済みの移行を書き換えた後の検証の失敗 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.8 | └ Flyway の型ではない例外の文に版の番号らしき数字と秘密 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.9 | └ 包みの奥に SQLState 28P01 の SQLException（文に秘密） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3 | **[SQLState]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 08001 | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ 08006 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ 28P01 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.4 | └ 28000 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ 3D000 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.6 | └ 55P03 |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.7 | └ 42P07 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.8 | └ XX000 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4 | **[URL の判断の結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ Empty |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.2 | └ Unsupported |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-5 | **[例外の種類（生成の引数）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ CONNECTION_FAILED |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[分類（failureKind）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ CONNECTION_FAILED | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   | ◯ |   |   | ◯ |
| OU | OU-1.2 | └ MIGRATION_FAILED |   |   |   |   |   | ◯ |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ MIGRATION_VALIDATION_FAILED |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ UNKNOWN |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   | ◯ |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.5 | └ EMPTY_URL |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-1.6 | └ UNSUPPORTED_KIND |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2 | **[報告の項目]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ sqlState が入力の SQLState | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ sqlState が null |   |   |   |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ migrationVersion が null | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ migrationVersion がファイル名の版の番号（3） |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.5 | └ migrationVersion がファイル名の版の番号（1） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.6 | └ exceptionTypes が型の名前の並び（文を含まない） | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.7 | └ exceptionTypes が深さの上限（10）で止まる |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.8 | └ 輪の連なりで exceptionTypes が2件で止まる |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.9 | └ exceptionTypes が空でない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.10 | └ 報告の toString に秘密を含まない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.11 | └ settingName が `spring.datasource.url`、supportedKinds が H2・POSTGRESQL、exceptionTypes が空 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 起動の失敗の ERROR が1件、スタックトレース無し |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.2 | └ キーが failureKind・exceptionTypes・sqlState だけ、値に分類と SQLState |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.3 | └ 接続先・ポート・DB 名・利用者名・パスワードがどの出力にも無い |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.4 | └ キーが failureKind・settingName・supportedKinds だけ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4 | **[起動の例外]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 原因を持たず、文は「Internal DB startup failed: <種類>」だけ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `StartupFailureReporterTest#classifiesBySqlState`（08001） [Unit]
- C02: `StartupFailureReporterTest#classifiesBySqlState`（08006） [Unit]
- C03: `StartupFailureReporterTest#classifiesBySqlState`（28P01） [Unit]
- C04: `StartupFailureReporterTest#classifiesBySqlState`（28000） [Unit]
- C05: `StartupFailureReporterTest#classifiesBySqlState`（3D000） [Unit]
- C06: `StartupFailureReporterTest#classifiesBySqlState`（55P03） [Unit]
- C07: `StartupFailureReporterTest#classifiesBySqlState`（42P07） [Unit]
- C08: `StartupFailureReporterTest#classifiesBySqlState`（XX000） [Unit]
- C09: `StartupFailureReporterTest#unknownWithoutSqlState` [Unit]
- C10: `StartupFailureReporterTest#findsSqlStateInsideAChain`（2 段の包みの奥の 08001） [Unit]
- C11: `StartupFailureReporterTest#findsSqlStateInsideAChain`（1 段の包みの奥の 55P03） [Unit] — 1つのメソッドの2つの入力を列に分けた
- C12: `StartupFailureReporterTest#depthLimitAndCycle`（深さの上限） [Unit]
- C13: `StartupFailureReporterTest#depthLimitAndCycle`（輪） [Unit]
- C14: `StartupFailureReporterTest#migrationFailureHasAVersion` [Unit]（実際の Flyway と H2 のメモリを使う）
- C15: `StartupFailureReporterTest#validationFailureHasAVersion` [Unit]（同上）
- C16: `StartupFailureReporterTest#onlyDigitsAreTakenFromMessages` [Unit]
- C17: `StartupFailureReporterTest#logOutputHasNoSecrets` [Unit]
- C18: `StartupFailureReporterTest#resolutionReports`（Empty） [Unit]
- C19: `StartupFailureReporterTest#resolutionReports`（Unsupported。ログのキーも見る） [Unit]
- C20: `StartupFailureReporterTest#startupExceptionHasNoCause` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01・C02（08001・08006）、C03・C04（28P01・28000）は、それぞれ接続の失敗の SQLState の別の値で、分類の表を1行ずつ確かめるもの。分類の表の各行を固める意図なら残す。消すなら 08 系と 28 系から1つずつ残す形（まとめる候補）。
- 重複候補: C07 と C08（42P07・XX000）はどちらも「分類に無い SQLState → UNKNOWN」の同じ同値クラス。片方は消す候補。
- 重複候補: C11（包みの奥の 55P03）と C06（単独の 55P03）は分類が同じ。C11 は「接続の失敗を待ちの上限切れより優先する」意図の名前だが、1つの連なりに両方の SQLState を入れていないため、優先の判断そのものは確かめていない。[要確認: 優先の確かめを1つの連なりで行うか]
- C17・C19 のログの秘密の確かめは、ほかの表（InternalDbStartupFailureIT・InternalDbSecretLeakIT）の起動の経路の確かめと重なる。こちらは単体で、出力の形（キーの並び）を見る。

### InternalDbPoolCustomizer・InternalDbPlatformConfiguration（接続プールへの設定）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[`spring.datasource.url` の種類]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ PostgreSQL | ◯ | ◯ | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   | ◯ |   |
| IN | IN-1.2 | └ H2 |   |   |   | ◯ |   |   |   |   | ◯ |   |   |   |   | ◯ | ◯ |
| IN | IN-1.3 | └ プロパティが無い |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.4 | └ 空文字 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.5 | └ 空白だけ |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.6 | └ MySQL（資格情報を含む URL） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2 | **[bean の名前]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ dataSource | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-2.2 | └ targetDataSource・targetWriteDataSource（対象DB のプール） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ ほかの名前 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[bean の形]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 始まっていない HikariDataSource | ◯ | ◯ |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.2 | └ 利用者が connection-init-sql を入れた HikariDataSource |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.3 | └ JDBC の URL を入れたが始まっていない HikariDataSource |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-3.4 | └ 始まった HikariDataSource |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.5 | └ Hikari ではない DataSource |   |   |   |   |   |   | ◯ |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-3.6 | └ DataSource ではないもの |   |   | ◯ |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-4 | **[Spring の構成]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ InternalDbPlatformConfiguration を登録した文脈 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[プールの設定]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ connection-init-sql が lock_timeout を 2 秒にする文になる | ◯ |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ connection-init-sql が null のまま |   | ◯ |   | ◯ |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ プールは始まらない | ◯ |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[戻り値・例外]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 渡した bean をそのまま返す | ◯ |   | ◯ |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |
| OU | OU-2.2 | └ InternalDbStartupException（UNKNOWN） |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ InternalDbStartupException（EMPTY_URL） |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |
| OU | OU-2.4 | └ InternalDbStartupException（UNSUPPORTED_KIND） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.5 | └ 例外は原因を持たない |   |   |   |   |   |   | ◯ |   |   |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 起動の失敗の ERROR が1件で、failureKind を含み接続先を含まない |   |   |   |   |   |   | ◯ |   |   |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-3.2 | └ ERROR に settingName と supportedKinds を含み、資格情報を含まない |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |
| OU | OU-3.3 | └ 種類ごとに「Internal DB kind resolved」の INFO が1件（internalDbKind）、接続先を含まない |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4 | **[Spring の登録]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ プールの設定が最も先の順で登録され、設定・移行の方針・Flyway の設定も bean になる |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDbPoolCustomizerTest#postgresDataSourceGetsTheStatement` [Unit]
- C02: `InternalDbPoolCustomizerTest#otherBeansAreUntouched`（対象DB のプールの名前） [Unit]
- C03: `InternalDbPoolCustomizerTest#otherBeansAreUntouched`（DataSource でないもの） [Unit]
- C04: `InternalDbPoolCustomizerTest#otherBeansAreUntouched`（H2 の dataSource） [Unit] — 1つのメソッドの3つの入力を列に分けた
- C05: `InternalDbPoolCustomizerTest#replacesTheUsersStatement` [Unit]
- C06: `InternalDbPoolCustomizerTest#setterWorksBeforeTheFirstConnection` [Unit]
- C07: `InternalDbPoolCustomizerTest#nonHikariStops` [Unit]
- C08: `InternalDbPoolCustomizerTest#alreadyStartedPoolStops` [Unit]
- C09: `InternalDbPoolCustomizerTest#h2DoesNothing` [Unit]
- C10: `InternalDbPoolCustomizerTest#absentPropertyDoesNothing` [Unit]
- C11: `InternalDbPoolCustomizerTest#emptyAndUnsupportedStop`（空文字） [Unit]
- C12: `InternalDbPoolCustomizerTest#emptyAndUnsupportedStop`（空白だけ） [Unit]
- C13: `InternalDbPoolCustomizerTest#emptyAndUnsupportedStop`（MySQL） [Unit] — ループの各行を列に分けた
- C14: `InternalDbPoolCustomizerTest#logsTheResolvedKind` [Unit] — PostgreSQL と H2 を続けて当て、INFO が2件そろうことをまとめて確かめるため1列にした
- C15: `InternalDbPoolCustomizerTest#configurationRegistersTheProcessor` [Unit]（Spring の文脈を起動する）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C06 は、どちらも始まっていない Hikari に PostgreSQL の文を入れ、プールが始まらないことを見る。C06 は JDBC の URL を入れた状態だが、確かめる OU は C01 と同じ（C01 は戻り値の同一性も見る）。同じ層のため、C06 は消す候補（または C01 に URL を入れてまとめる）。
- 重複候補: C11 と C12（空文字と空白だけ）は同じ分類（EMPTY_URL）と同じログ。表「InternalDbUrlResolver」の C13・C14 で空白の判断を確かめているため、C12 はまとめる候補。
- 重複候補: C09 と C10（H2 と、プロパティ無し）は Hikari でない bean をそのまま返す同じ OU だが、入力の同値クラスが違う。重複ではない。
- C11〜C13 の起動の失敗のログは、表「StartupFailureReporter」の C18・C19 と重なる。こちらは customizer から報告と記録までつながることを見るため、まとめる候補にとどめる。

### アプリの起動の失敗（内部DB の判断・接続・移行の失敗と秘密の伏せ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[内部DB の URL]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 対応しない種類（MySQL）。資格情報は利用者名・パスワードの設定で渡す | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 対応しない種類（MySQL）。URL の中にも資格情報を入れる |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ 空 |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ PostgreSQL の閉じたポート |   |   | ◯ |   | ◯ |   |   |   |   |   |
| IN | IN-1.5 | └ 実際の PostgreSQL（コンテナ）の専用の DB |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[資格情報]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 作った利用者名・パスワードを設定で渡す | ◯ |   | ◯ | ◯ | ◯ |   |   |   |   |   |
| IN | IN-2.2 | └ 誤ったパスワード |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.3 | └ 正しい資格情報 |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-3 | **[DB の前の状態]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ V2 まで当て、V3 が作る表を先に作っておく |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.2 | └ V13 まで当て、ほかの接続が V14 で変える表を排他で握る |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.3 | └ V13 まで当て、ほかの接続が移行の履歴の表を排他で握る |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.4 | └ 空 |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-4 | **[ログのレベル]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 既定 | ◯ | ◯ | ◯ |   |   | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-4.2 | └ アプリのロガーの TRACE を有効にする |   |   |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-5 | **[操作]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-5.1 | └ 起動だけ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| IN | IN-5.2 | └ 起動して初期管理者でログインする |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[起動]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 起動が止まり、例外の連なりに InternalDbStartupException がある | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-1.2 | └ 起動し、ログインが 200 |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[分類（failureKind）]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ UNSUPPORTED_KIND | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ EMPTY_URL |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ CONNECTION_FAILED |   |   | ◯ |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ MIGRATION_FAILED |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |
| OU | OU-3 | **[起動の失敗の ERROR]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ ちょうど1件 | ◯ | ◯ | ◯ |   |   | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-3.2 | └ settingName が `spring.datasource.url` | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3.3 | └ supportedKinds が H2・POSTGRESQL | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-3.4 | └ sqlState が 08001 |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.5 | └ sqlState が 28P01 |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.6 | └ sqlState が 42P07、migrationVersion が 3 |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.7 | └ sqlState が 55P03、migrationVersion が 14 |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.8 | └ sqlState が 55P03、migrationVersion を持たない |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.9 | └ exceptionTypes に PostgreSQL のドライバーの例外の型 |   |   | ◯ |   |   | ◯ |   |   |   |   |
| OU | OU-3.10 | └ settingName・supportedKinds・migrationVersion を持たない |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-4 | **[秘密が出ない]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 接続先（ホスト・ポート）・DB 名・利用者名・パスワードが、すべてのロガーの出力に無い | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-4.2 | └ 同じ値が例外の連なりの文に無い | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |
| OU | OU-4.3 | └ 利用者名・パスワードが出力に無く、URL・DB 名は Flyway の起動の INFO の1行を除いて出力に無い |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |
| OU | OU-4.4 | └ DB の利用者名・パスワード・初期管理者のメールアドレスとパスワードが出力に無い（資格情報の無い URL は観測だけ） |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-4.5 | └ TRACE の出力が空でない（確かめが空回りしない） |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-5 | **[待ち]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-5.1 | └ 接続ごとの lock_timeout（2 秒）で、1.9〜3.9 秒の間に失敗する（ログの時刻で測る） |   |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-6 | **[後の起動]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-6.1 | └ 握りを解くと、次の起動で V14 まで当たる |   |   |   |   |   |   |   | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `InternalDbStartupFailureIT#unsupportedKindStops` [IT]
- C02: `InternalDbStartupFailureIT#emptyUrlStops` [IT]
- C03: `InternalDbStartupFailureIT#closedPortStops` [IT]
- C04: `InternalDbSecretLeakIT#unsupportedUrlLeaksNothingUnderTrace` [IT]
- C05: `InternalDbSecretLeakIT#closedPortLeaksNothingUnderTrace` [IT]
- C06: `InternalDbPostgresStartupFailureIT#wrongPasswordStopsTheStart` [Pg-IT]
- C07: `InternalDbPostgresMigrationFailureIT#existingTableStopsTheMigration` [Pg-IT]
- C08: `InternalDbPostgresMigrationFailureIT#lockedTargetTableFailsTheMigrationStatement` [Pg-IT] — 失敗の後に握りを解いて起動し直す一連の流れのため1列にした
- C09: `InternalDbPostgresMigrationFailureIT#lockedHistoryTableFailsWithoutAVersion` [Pg-IT]
- C10: `PgSecretLeakIT#startupOutputHasNoConnectionOrCredential` [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C04 は、どちらも対応しない種類（MySQL）の URL で起動が止まり、資格情報が出力と例外の連なりに出ないことを見る。C04 は TRACE を有効にし URL の中にも資格情報を入れる点が違い、分類と ERROR の件数は見ない。SecretLeakIT は決まりで必要なため消さず、C01 の秘密の確かめを C04 に寄せる「まとめる候補」。
- 重複候補: C03 と C05 は、どちらも閉じたポートの PostgreSQL の URL で、秘密が出力と例外の連なりに出ないことを見る（C05 は TRACE を有効にする）。C01 と C04 と同じく、まとめる候補（SecretLeakIT は残す）。
- 重複候補: C03（H2 の起動の経路から閉じたポート）と C06（実際の PostgreSQL に誤ったパスワード）は、どちらも CONNECTION_FAILED と PostgreSQL のドライバーの例外の型を見る。SQLState（08001 と 28P01）と、実際の DB の認証の失敗を通る点が違うため、重複ではない。
- 重複候補: 内部DB の機能に SecretLeakIT が2つある（`InternalDbSecretLeakIT`（H2 の経路、起動の失敗）と `PgSecretLeakIT`（PostgreSQL の経路、起動とログインの成功））。入力の経路が違うため重ならないが、機能ごとに1つの決まりの読み方として、1つのクラスにまとめる候補。
- 起動の失敗の分類と記録の形は、表「StartupFailureReporter」と表「InternalDbPoolCustomizer」の単体テストとも重なる。こちらは起動の経路全体（Spring・Hikari・Flyway）の出力を見るため価値がある。
- C08・C09 の待ちの時間の上限（3.9 秒）は、表「アプリの要求の待ちと行き詰まり」の待ちの上限の確かめと同じ lock_timeout の設定に頼る。

### アプリの起動の成功と移行の結果（H2 の前の版・PostgreSQL の新しい DB）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[内部DB]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ H2 のファイル（前の版の移行 V1〜V14 だけで作り、利用者を1人入れたもの） | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 空の PostgreSQL（コンテナ）。クラスで1回起動したアプリを共有 |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |
| IN | IN-1.3 | └ 空の PostgreSQL に、初期管理者の設定を付けて2回起動 |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.4 | └ 空の PostgreSQL に起動 |   |   |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2 | **[確かめの操作]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 移行の履歴を読む | ◯ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ カタログの名前と H2 の移行に書いた名前を突き合わせる |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 設定の値を読む |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-2.4 | └ 列の型を読む |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.5 | └ プールの接続で lock_timeout を読む |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.6 | └ 指標の登録を読む |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.7 | └ 前の版の利用者でログインする | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ ヘルスチェックを呼ぶ |   |   |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2.9 | └ コンテナを一時停止し、再開する |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1 | **[移行]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 成功した版が 14 件のまま（検証が通り、何も足さない） | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ V1〜V14 が順に成功として記録される |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ H2 の移行に書いた表・制約・索引の名前がすべて PostgreSQL にある |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ 移行の終わりの INFO が1件で migrationCount が 0 | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ 移行の終わりの INFO が1件で migrationCount が 14、migrationMillis を持つ |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[起動の状態]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ ddl-auto が validate で起動している |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ 4つのバイナリの列が bytea |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ lock_timeout が 2s |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ hikaricp.connections がプールの名前の札付きで出る |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.5 | └ 起動の失敗の ERROR が無い | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.6 | └ 種類の判断の INFO が1件で H2 | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.7 | └ 種類の判断の INFO がすべて POSTGRESQL |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3 | **[利用者]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 前の版の利用者でログインが 200 | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 初期管理者が1人だけで管理の印を持ち、2回目の起動で増えない |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.3 | └ 初期管理者のパスワードが出力に無い |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-4 | **[ヘルスチェック]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ UP（200） |   |   |   |   |   |   |   |   | ◯ | ◯ |
| OU | OU-4.2 | └ 一時停止の間は DOWN（503）になり、再開すると UP に戻る |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-4.3 | └ 起動から UP までの時間を出す（合否に使わない） |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDbH2PreviousVersionIT#startsOnAnH2FileCreatedByThePreviousVersion` [IT]
- C02: `InternalDbPostgresMigrationIT#allMigrationsAreRecorded` [Pg-IT]
- C03: `InternalDbPostgresMigrationIT#namesFromTheH2MigrationsExist` [Pg-IT]
- C04: `InternalDbPostgresMigrationIT#startsWithValidate` [Pg-IT]
- C05: `InternalDbPostgresMigrationIT#binaryColumnsAreBytea` [Pg-IT]
- C06: `InternalDbPostgresMigrationIT#lockTimeoutIsTwoSeconds` [Pg-IT]
- C07: `InternalDbPostgresMigrationIT#poolMetricsAreExposed` [Pg-IT]
- C08: `InternalDbPostgresMigrationIT#initialAdministratorIsCreatedOnce` [Pg-IT] — 2回の起動を続けて行う一連の流れのため1列にした
- C09: `InternalDbPostgresHealthIT#healthFollowsTheDatabase` [Pg-IT] — UP・DOWN・UP の一連の流れのため1列にした
- C10: `InternalDbPostgresBaselineIT#measuresStartupToHealth` [Pg-IT]（時間の基準を測る。合否は UP と移行の件数だけ）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C10 は、空の PostgreSQL への移行が 14 件当たることを、履歴の表とログの件数の別の形で見る。C10 は時間の基準を測るのが目的のため、移行の件数の確かめは C02 にまとめる候補。
- 重複候補: C09 と C10 はどちらも空の PostgreSQL に起動してヘルスチェックが UP になることを見る。C09 は DOWN と回復も見るため、C10 の UP の確かめは C09 と重なる（C10 は測りが目的のため残してよい）。
- 重複候補: C06（実際の接続の lock_timeout）は、表「InternalDbPoolCustomizer」の C01（Hikari に文を入れる）と表「InternalDbKind」の C02 と同じ値を確かめる。こちらは実際の DB に効いていることを見るため価値がある。
- 表「PostgreSQL のテストの共有の部品」とも、起動と移行の確かめが重なりうる（その表の変換メモを参照）。

### 移行のファイル（H2 用の不変と、H2 用・PostgreSQL 用の突き合わせ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 | C26 | C27 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる対象]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ H2 用の置き場（`db/migration`）のファイル | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ H2 用と PostgreSQL 用（`db/migration-postgresql`）の2つの置き場 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ PostgreSQL 用の置き場だけ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |
| IN | IN-1.4 | └ 名前の取り出し・突き合わせの仕組み（テストの部品 MigrationObjectNames）に作った SQL・欠けた版を与える |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[H2 用の版（SHA-256 の照合）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ V1 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ V2 |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ V3 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ V4 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ V5 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ V6 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ V7 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ V8 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ V9 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ V10 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.11 | └ V11 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.12 | └ V12 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.13 | └ V13 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.14 | └ V14 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3 | **[PostgreSQL 用で探す禁止の書き方（コメントを除く）]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ ON DELETE |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-3.2 | └ BINARY( |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3.3 | └ BINARY LARGE OBJECT |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-4 | **[突き合わせの仕組みに与える入力]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-4.1 | └ 片方に索引の名前を足した SQL |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-4.2 | └ 版を1つ抜いた一覧 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-4.3 | └ 表の名前を変えた SQL |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-4.4 | └ コメントの中に表・制約の書き方がある SQL |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[H2 用の不変]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 版のファイルがあり、SHA-256 が記録した値と一致する | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 再帰に探しても .sql が 14 件だけで、版が 1〜14、名前の重なりが無い（PostgreSQL 用が混ざらない） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[2つの置き場の一致]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 版と説明が同じで、PostgreSQL 用が 14 件、どちらも 1 から欠けなく続く |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ ファイル名の並びが同じ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 版ごとに表・名前付きの制約・索引の名前の集まりが同じ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ V10〜V12 の7つの外部キーの名前が両方にあり、PostgreSQL 用に ON DELETE が無い |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[PostgreSQL 用の書き方]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 禁止の書き方がどのファイルにも無い |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ バイナリの列が BYTEA、生成の列が STORED、招待の宛先の一意の制約がある |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-4 | **[突き合わせの仕組みが差を見つける]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 名前の集まりが変わる |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ |   |
| OU | OU-4.2 | └ 欠けなく続く判定が false になり、版と説明の並びが H2 用と違う |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-4.3 | └ コメントの中の名前を取り出さない |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-4.4 | └ 基の SQL から表と制約の名前を取り出す |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C01: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V1） [Unit]
- C02: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V2） [Unit]
- C03: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V3） [Unit]
- C04: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V4） [Unit]
- C05: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V5） [Unit]
- C06: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V6） [Unit]
- C07: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V7） [Unit]
- C08: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V8） [Unit]
- C09: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V9） [Unit]
- C10: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V10） [Unit]
- C11: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V11） [Unit]
- C12: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V12） [Unit]
- C13: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V13） [Unit]
- C14: `H2MigrationFilesUnchangedTest#h2MigrationKeepsItsHash`（V14） [Unit]
- C15: `H2MigrationFilesUnchangedTest#h2LocationHoldsOnlyTheFourteenH2Files` [Unit]
- C16: `MigrationSetsConsistencyTest#versionsAndDescriptionsAreTheSame` [Unit]
- C17: `MigrationSetsConsistencyTest#fileNamesAreTheSame` [Unit]
- C18: `MigrationSetsConsistencyTest#objectNamesAreTheSamePerVersion` [Unit]
- C19: `MigrationSetsConsistencyTest#foreignKeysKeepTheirNames` [Unit]
- C20: `MigrationSetsConsistencyTest#postgresMigrationsAvoidH2Spellings`（ON DELETE） [Unit]
- C21: `MigrationSetsConsistencyTest#postgresMigrationsAvoidH2Spellings`（BINARY(） [Unit]
- C22: `MigrationSetsConsistencyTest#postgresMigrationsAvoidH2Spellings`（BINARY LARGE OBJECT） [Unit]
- C23: `MigrationSetsConsistencyTest#binaryColumnsAndGeneratedColumn` [Unit]
- C24: `MigrationSetsConsistencyTest#detectsAnAddedName` [Unit]
- C25: `MigrationSetsConsistencyTest#detectsAMissingVersion` [Unit]
- C26: `MigrationSetsConsistencyTest#detectsAChangedFile` [Unit]
- C27: `MigrationSetsConsistencyTest#commentsAreIgnored` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C19 の「PostgreSQL 用に ON DELETE が無い」（V10〜V12 だけ）は、C20（すべてのファイルに ON DELETE が無い）に含まれる。同じ層のため、C19 の ON DELETE の確かめは消す候補（外部キーの名前の確かめは C18 の名前の集まりとも重なる）。
- 重複候補: C17（ファイル名の並び）は、C16（版と説明の並び）とほぼ同じことを見る（Flyway のファイル名は版と説明から成る）。まとめる候補。
- 重複候補: C18（版ごとの名前の一致）は、表「アプリの起動の成功と移行の結果」の C03（H2 の移行の名前が実際の PostgreSQL のカタログにある）と重なる。Pg-IT は実際の DB に作られたことを見るため価値がある。
- C23 の BYTEA は、表「アプリの起動の成功と移行の結果」の C05（実際の列の型が bytea）と重なる。ファイルの書き方と実際の結果で層が違う。まとめる候補。
- C26 は、名前の差を見つけない変更（V9 の書き換え）を作って確かめずに捨てており、実際の確かめは表を作る V4 の名前の変更だけ。C24 と同じ OU のため、C26 は C24 にまとめる候補。
- C01〜C14 は版ごとに別のファイルを照合するため、重複ではない。

### PostgreSQL のテストの共有の部品（PgSharedAppSmokeIT）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 |
| :--- | :--- | :--- | :---: | :---: |
| IN | IN-1 | **[部品]** |   |   |
| IN | IN-1.1 | └ 共有のアプリ（PgSharedApp）を2回取り出し、初期管理者でログインする | ◯ |   |
| IN | IN-1.2 | └ 前提を作る部品（PortableFixture）で利用者・役割・グループ・割り当て・招待・DSL を作る |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |
| OU | OU-1.1 | └ 同じアプリが返り、起動の時間が正、ログインが 200 でアクセストークンを持つ | ◯ |   |
| OU | OU-1.2 | └ 作った利用者でログインでき、招待の確かめが 200、役割の割り当ての一覧が 200 |   | ◯ |

#### 2. 列とテストの対応表
- C01: `PgSharedAppSmokeIT#sharedAppIsReusedAndAdminLogsIn` [Pg-IT]
- C02: `PgSharedAppSmokeIT#fixtureBuildsPrerequisites` [Pg-IT] — 前提を順に作ってから確かめる一連の流れのため1列にした

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の初期管理者のログイン 200 は、表「アプリの起動の失敗」の C10（PgSecretLeakIT のログイン 200）と重なる。クラスの説明に「機能の流れのクラスに吸収してよい」とあり、部品の動作の確かめのため、クラスごとまとめる候補。
- 同じクラスの `holderMakesAppWriteWait` は、待ちの確かめのため表「アプリの要求の待ちと行き詰まり」の C04 に置いた。

### アプリの要求の待ちと行き詰まり（PostgreSQL の待ちの上限）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[外の接続が握るもの]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 停止の対象の利用者の行（FOR UPDATE） | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 作業ロールの選択の行（確定しない UPDATE） |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-1.3 | └ 利用者の行（FOR UPDATE） |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.4 | └ ログインの状態のダミーの行 8 つのうち 7 つ |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.5 | └ ログインの状態のダミーの行 8 つすべて |   |   |   |   |   | ◯ |   |   |
| IN | IN-1.6 | └ グループの行（FOR UPDATE）。アプリが待った後に、外の接続が役割の行を取りに行き輪を作る |   |   |   |   |   |   |   | ◯ |
| IN | IN-1.7 | └ 何も握らない |   |   |   |   |   |   | ◯ |   |
| IN | IN-2 | **[アプリの要求]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 管理者の利用者の停止（行の排他の読み取り、ヒントの 3 秒） | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 作業ロールの保存 |   | ◯ | ◯ |   |   |   |   |   |
| IN | IN-2.3 | └ 自分の表示の設定の保存 |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.4 | └ 存在しないメールアドレスでのログイン |   |   |   |   | ◯ | ◯ |   |   |
| IN | IN-2.5 | └ 役割へのグループの割り当て |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.6 | └ 接続の deadlock_timeout を読む |   |   |   |   |   |   | ◯ |   |
| IN | IN-3 | **[プール]** |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 上限 2 本のうち 1 本をテストが借り切り、アプリに1本だけ残す（同じ接続にヒントの上限が残らないことを見る） | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-3.2 | └ 既定 |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[待ちの時間]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 待ちに入ったことを観測し、3 秒以上 4 秒未満で切れる（行の排他の窓） | ◯ |   |   |   |   | ◯ |   |   |
| OU | OU-1.2 | └ 待ちに入ったことを観測し、2 秒以上 3 秒未満で切れる（書き込みの窓） |   | ◯ | ◯ | ◯ |   |   |   |   |
| OU | OU-1.3 | └ 待たずに 1.5 秒未満で返る |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.4 | └ 行き詰まりが見つかり 10 秒未満で終わる |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.5 | └ deadlock_timeout が 1s |   |   |   |   |   |   | ◯ |   |
| OU | OU-2 | **[応答]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 409 USER_ADMIN_BUSY | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 409 ROLE_BUSY |   | ◯ | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ 500（表示の設定の保存の上限切れ） |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ 401 AUTHENTICATION_FAILED |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.5 | └ 500 INTERNAL_ERROR |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.6 | └ ちょうど一方だけが失敗する（アプリが 409 GROUP_BUSY で外が続くか、アプリが 204 で外が 40P01） |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[後の状態]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 握りを解くと同じ保存が 204 |   |   | ◯ |   |   |   |   |   |
| OU | OU-3.2 | └ 次の要求（初期管理者のログイン）が 200 で、ダミーの行が 8 つのまま |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.3 | └ 利用者のメールアドレスがアプリのログに無い |   |   | ◯ |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `PgRowLockWaitIT#rowLockReadThenWrite`（行の排他の読み取り） [Pg-IT]
- C02: `PgRowLockWaitIT#rowLockReadThenWrite`（続く同じ接続の書き込み） [Pg-IT] — C01 の後に同じ接続で続ける流れ。確かめる組が別のため列を分けた
- C03: `PgWriteWaitIT#workRoleSaveIsBusy` [Pg-IT]
- C04: `PgSharedAppSmokeIT#holderMakesAppWriteWait` [Pg-IT]
- C05: `PgSkipLockedLoginIT#sevenHeldDoNotWait` [Pg-IT]
- C06: `PgSkipLockedLoginIT#allHeldWaitForTheHint` [Pg-IT]
- C07: `PgDeadlockIT#deadlockTimeoutIsOneSecond` [Pg-IT]
- C08: `PgDeadlockIT#exactlyOneSideFails` [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C03 は、どちらも作業ロールの選択の行を握られた作業ロールの保存が書き込みの窓（2〜3 秒）で 409 ROLE_BUSY になることを見る。C02 は「行の排他のヒントの上限が同じ接続に残らない」ことを見るためプールを絞っている点が違う。C03 は握りを解いた後の 204 とログの伏せも見る。目的が違うため残してよいが、C03 の待ちの確かめは C02 と重なる（まとめる候補）。
- 重複候補: C04 は C03 と同じ形（行を握られた書き込みが書き込みの窓で切れる）。応答が 500 になる表示の設定の保存を使う点だけが違う（PgWriteWaitIT の説明は、この 500 の挙動を避けて作業ロールの保存を使うと書いている）。部品の動作の確かめのため、C04 は消す候補。
- C01・C06 の行の排他の窓と C02〜C04 の書き込みの窓は、表「アプリの起動の失敗」の C08・C09（移行の文の lock_timeout）と同じ接続の設定（lock_timeout 2 秒）に頼る。
- 行き詰まりの分類（40P01）は、表「排他の失敗の分類と鍵の重なり」の C04 でリポジトリの層からも確かめる。

### 排他の失敗の分類と鍵の重なり（RowLockFailures・RoleStore・DslPreviewRepository）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[確かめる経路]** |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 別の接続で JDBC の更新の文を流す（lock_timeout 2 秒） | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ RoleStore.saveWorkRoleSelection（作業ロールの保存） |   | ◯ |   | ◯ |   |   | ◯ |   |
| IN | IN-1.3 | └ DslPreviewRepository.place（プレビューを置く） |   |   | ◯ |   | ◯ | ◯ |   | ◯ |
| IN | IN-2 | **[外の接続の状態]** |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 作業ロールの選択の行を確定しない UPDATE で握る | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-2.2 | └ プレビューの行を確定しない UPDATE で握る |   |   | ◯ |   | ◯ |   |   |   |
| IN | IN-2.3 | └ 作業ロールの選択の行を握り、アプリが別の役割の行を先に更新した後で、外が同じ役割の行を取りに行く（行き詰まり） |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.4 | └ 同じ作業ロールの選択の主キーを確定せずに挿入し、アプリが待った後に確定する |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.5 | └ 同じプレビューの主キーを確定せずに挿入し、アプリが待った後に確定する |   |   |   |   |   |   |   | ◯ |
| IN | IN-2.6 | └ 握らない。別のスロットの行が同じ preview_id を持つ（スロットの検査を一時的に外す） |   |   |   |   |   | ◯ |   |   |
| OU | OU-1 | **[分類]** |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 生の SQLException の SQLState が 55P03 で、生・JPA の例外で包んだもの・二重に包んだもののすべてが排他の失敗に当たる | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 結果が Busy（作業ロールの選択の鍵） |   | ◯ |   | ◯ |   |   |   |   |
| OU | OU-1.3 | └ 例外が排他の失敗として分類される |   |   | ◯ |   | ◯ |   |   |   |
| OU | OU-1.4 | └ 一意の違反（23505）が例外として出て、排他の失敗には当たらない |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[鍵の重なり]** |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 結果が Done で、同じトランザクションの中で後の値が読め、2回目の保存も Done |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.2 | └ 置いた件数が1で、同じトランザクションの中で後のプレビューが読める |   |   |   |   |   |   |   | ◯ |
| OU | OU-2.3 | └ 同じトランザクションが続けられる（中断状態の 25P02 にならない） |   |   |   |   |   | ◯ | ◯ | ◯ |
| OU | OU-3 | **[後の状態]** |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 後の値が残る |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.2 | └ プレビューが1行で、後のプレビューとその要約が残る |   |   |   |   |   |   |   | ◯ |
| OU | OU-3.3 | └ 元のプレビューの行が残る |   |   |   |   | ◯ |   |   |   |
| OU | OU-3.4 | └ スロット1の行が無く、スロット2の行が残る |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.5 | └ 利用者のメールアドレスがアプリのログに無い |   |   |   |   |   |   | ◯ |   |
| OU | OU-4 | **[待ちの時間]** |   |   |   |   |   |   |   |   |
| OU | OU-4.1 | └ 待ちに入ったことを観測し、2 秒以上 3 秒未満で切れる |   |   |   |   | ◯ |   |   |   |

#### 2. 列とテストの対応表
- C01: `PgLockFailureClassificationIT#rawAndWrappedAreLockFailures` [Pg-IT]
- C02: `PgLockFailureClassificationIT#workRoleSaveIsBusy` [Pg-IT]
- C03: `PgLockFailureClassificationIT#previewPlaceIsALockFailure` [Pg-IT]
- C04: `PgLockFailureClassificationIT#deadlockInsideTheKeyedUpsertIsBusy` [Pg-IT] — アプリが犠牲になるまで最大5回やり直す流れのため1列にした
- C05: `PgWriteWaitIT#previewPlaceIsALockFailure` [Pg-IT]
- C06: `PgKeyConflictIT#previewIdUniqueIsNotAConflict` [Pg-IT]
- C07: `PgKeyConflictIT#workRoleSelectionPrimaryKey` [Pg-IT]
- C08: `PgKeyConflictIT#previewPrimaryKey` [Pg-IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C05 は、同じプレビューの行を握り同じ `place` を呼んで、例外が排他の失敗に分類されることを見る。C05 は待ちの窓と元の行が残ることを足して見るため、C03 は C05 に含まれる。同じ層で完全に包まれるため、C03 は消す候補（最も明らかな重複）。
- 重複候補: C02（リポジトリの層で Busy）は、表「アプリの要求の待ちと行き詰まり」の C03（API で 409 ROLE_BUSY）と同じ握りの形。層が違い、API は応答への写しも見るため、まとめる候補にとどめる。
- C04 は、アプリが犠牲になるまでやり直す。5回のうちに一度もアプリが犠牲にならないと失敗する。[要確認: やり直しの回数が足りず不安定にならないか]

### 違反の区分・大文字と小文字・失敗の後のトランザクション（PostgreSQL の上の API）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[API]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 招待の作成（実際に受けるだけの SMTP の受け手を使う） | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| IN | IN-1.2 | └ 役割の作成 |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ グループの作成 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |
| IN | IN-1.4 | └ 役割への割り当て |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ グループの構成員の追加 |   |   |   |   |   |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ 役割の削除 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ グループの削除 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ SQL で直に行を消す（API を通さない） |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.9 | └ DSL の適用 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.10 | └ ログイン |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2 | **[入力・前の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 登録済みの利用者のメールアドレスを大文字にしたもの | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |
| IN | IN-2.2 | └ 招待中の宛先へ2回目（1回目は 201） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.3 | └ 既にある名前 |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 存在しない利用者 |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.5 | └ 存在しないグループ |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.6 | └ 存在しない役割 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.7 | └ 利用者に割り当て済みの役割 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.8 | └ 役割を割り当て済みのグループ |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.9 | └ 参照のある利用者・役割・グループの行 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.10 | └ 外の接続が同じ名前を確定せずに挿入し、アプリが待った後に確定する |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.11 | └ 2文目（プレビューの削除）がトリガーで失敗する |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.12 | └ 先に頭文字だけ大文字の名前、後に小文字だけの同じ名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.13 | └ 先に大文字だけの名前、後に小文字だけの同じ名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.14 | └ 先に小文字だけの名前、後に大文字だけの同じ名前 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |   |
| IN | IN-2.15 | └ 先と後がまったく同じ名前（大文字を含む） |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   | ◯ |   |   |
| OU | OU-1 | **[応答]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 409 INVITATION_EMAIL_REGISTERED | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1.2 | └ 409 INVITATION_ALREADY_PENDING で invitationId と page を持つ |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ 409 ROLE_NAME_DUPLICATE |   |   | ◯ |   |   |   |   |   |   |   |   |   | ◯ |   | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ 409 GROUP_NAME_DUPLICATE |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.5 | └ 404 USER_NOT_FOUND（500 にならない） |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.6 | └ 404 GROUP_NOT_FOUND（500 にならない） |   |   |   |   |   | ◯ |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.7 | └ 404 ROLE_NOT_FOUND（500 にならない） |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.8 | └ 409 ROLE_IN_USE |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.9 | └ 409 GROUP_IN_USE |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.10 | └ DB が外部キーの違反（23503）で断る |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.11 | └ 500 |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.12 | └ 先の作成が 201 |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.13 | └ ログインが 200 |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-1.14 | └ invitationId を持たない | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2 | **[後の状態]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 同じ名前の行は外の接続が確定した1行だけ |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 失敗の監査が1件増え、成功の監査は増えない（別のトランザクションで残る） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 次の作成が 201、一覧が 200（中断状態の 25P02 に当たらない） |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.4 | └ 1文目で挿入した版が残らず、プレビューが残る |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.5 | └ トリガーを外すと再試行が 200 で、版が1件増える |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3 | **[ログ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ メールアドレスがアプリのログに無い | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 作った名前がアプリのログに無い |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |

#### 2. 列とテストの対応表
- C01: `PgViolationClassificationIT#duplicateEmails`（登録済みの宛先） [Pg-IT]
- C02: `PgViolationClassificationIT#duplicateEmails`（招待中の宛先） [Pg-IT] — 1回目の 201 の後に2回目を送る流れを1列にした。ログの確かめは C01 と共通
- C03: `PgViolationClassificationIT#duplicateNames`（役割） [Pg-IT]
- C04: `PgViolationClassificationIT#duplicateNames`（グループ） [Pg-IT]
- C05: `PgViolationClassificationIT#childWithoutParent`（役割へ無い利用者） [Pg-IT]
- C06: `PgViolationClassificationIT#childWithoutParent`（役割へ無いグループ） [Pg-IT]
- C07: `PgViolationClassificationIT#childWithoutParent`（無い役割へ） [Pg-IT]
- C08: `PgViolationClassificationIT#childWithoutParent`（グループへ無い利用者） [Pg-IT]
- C09: `PgViolationClassificationIT#childWithoutParent`（無いグループへ） [Pg-IT]
- C10: `PgViolationClassificationIT#referencedRowsAreNotDeleted`（役割の削除） [Pg-IT]
- C11: `PgViolationClassificationIT#referencedRowsAreNotDeleted`（グループの削除） [Pg-IT]
- C12: `PgViolationClassificationIT#referencedRowsAreNotDeleted`（SQL で直に消す。利用者・役割・グループの3行） [Pg-IT]
- C13: `PgFailureTransactionIT#duplicateNameRace` [Pg-IT]
- C14: `PgFailureTransactionIT#secondStatementFailure` [Pg-IT] — 失敗・トリガーを外す・再試行の一連の流れのため1列にした
- C15: `PgCaseSensitivityIT#roleNames`（頭文字だけ大文字 → 小文字） [Pg-IT]
- C16: `PgCaseSensitivityIT#roleNames`（大文字 → 小文字） [Pg-IT]
- C17: `PgCaseSensitivityIT#roleNames`（小文字 → 大文字） [Pg-IT]
- C18: `PgCaseSensitivityIT#roleNames`（同じ名前） [Pg-IT] — ループの各組を列に分けた
- C19: `PgCaseSensitivityIT#groupNames`（頭文字だけ大文字 → 小文字） [Pg-IT]
- C20: `PgCaseSensitivityIT#groupNames`（大文字 → 小文字） [Pg-IT]
- C21: `PgCaseSensitivityIT#groupNames`（小文字 → 大文字） [Pg-IT]
- C22: `PgCaseSensitivityIT#groupNames`（同じ名前） [Pg-IT]
- C23: `PgCaseSensitivityIT#emailAddresses`（大文字のメールアドレスでログイン） [Pg-IT]
- C24: `PgCaseSensitivityIT#emailAddresses`（大文字の登録済みのメールアドレスで招待） [Pg-IT] — 1つのメソッドの2つの入力を列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C24 と C01 は、どちらも登録済みの利用者のメールアドレスを大文字にして招待し、409 INVITATION_EMAIL_REGISTERED を見る（C01 は invitationId が無いこととログの伏せも見る）。同じ層で C24 は C01 に包まれるため、C24 は消す候補（最も明らかな重複の1つ）。
- 重複候補: C18 と C03（同じ役割の名前の2回目）、C22 と C04（同じグループの名前の2回目）は、同じ IN・OU（同じ名前 → 409）。C03・C04 はログの伏せも見るため、C18・C22 は消す候補。
- 重複候補: C15〜C17（役割）と C19〜C21（グループ）は、大文字と小文字の違い方を3通り並べる。名前の一意の判定が小文字にそろえる1つの仕組みなら、1通りずつにまとめる候補。
- 重複候補: C03 と C13 は、どちらも役割の作成が 409 ROLE_NAME_DUPLICATE になる。C13 は確定前の同じ名前との競り合いで、巻き戻し・失敗の監査・次の要求を見るため、IN が違う。重複ではない。
- 重複候補: C05 と C08（USER_NOT_FOUND）、C06 と C09（GROUP_NOT_FOUND）は同じ応答だが、API が違う。重複ではない。
- これらの応答は、H2 の上の各機能の IT（`InvitationAdminApiIT`・`RoleAdminApiIT`・`RoleAssignmentApiIT`・`GroupAdminApiIT`）と同じ IN・OU を持つ（role-web.md・user.md の表を参照）。Pg-IT は PostgreSQL の例外の分類が H2 と同じになることを見るため、層の価値がある（Pg-IT の組は決まりで必要。消す候補にしない）。

### 書き直した SQL の結果と文の数（PostgreSQL の上のリポジトリ）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[処理]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ RoleStore.saveWorkRoleSelection（作業ロールの保存） | ◯ | ◯ | ◯ | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ DslPreviewRepository.place（プレビューを置く） |   |   |   |   | ◯ | ◯ |   |   |   |   |
| IN | IN-1.3 | └ UserRepository.savePreferences（表示の設定の保存） |   |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[前の状態・入力]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 行がまだ無い（1回目） | ◯ |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-2.2 | └ 行があり、別の値で保存する |   | ◯ |   |   |   | ◯ |   |   |   |   |
| IN | IN-2.3 | └ 行があり、同じ値で保存する |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.4 | └ 存在しない利用者 |   |   |   | ◯ |   |   |   | ◯ |   |   |
| IN | IN-2.5 | └ 存在する利用者。タイムゾーンを変える印あり |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-2.6 | └ タイムゾーンを持つ利用者。変える印なしで別のタイムゾーンを渡す |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.7 | └ タイムゾーンを持つ利用者。変える印ありで null を渡す |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[文と接続の数]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 文が2つ（更新と挿入）、接続が1つ | ◯ |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 文が1つ、接続が1つ |   | ◯ | ◯ |   |   | ◯ | ◯ |   |   |   |
| OU | OU-1.3 | └ 文が1つ |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2 | **[結果]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ Done | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ Referenced（利用者） |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.3 | └ 置いた件数が1 |   |   |   |   | ◯ | ◯ |   |   |   |   |
| OU | OU-2.4 | └ 保存した値（利用者の ID とタイムゾーン）を返す |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.5 | └ 空を返す |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.6 | └ 前のタイムゾーンを返す |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.7 | └ タイムゾーンが null の値を返す |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-3 | **[後の状態]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ 作業ロールの選択が後の値 |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-3.2 | └ 作業ロールの選択の行を書かない |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-3.3 | └ プレビューが1行で、後のプレビュー |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3.4 | └ DB のタイムゾーンが前のまま |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-3.5 | └ DB のタイムゾーンが null になり、氏名とテーマは保存される |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `PgPortableSqlIT#workRoleSelectionStatementCounts`（1回目） [Pg-IT]
- C02: `PgPortableSqlIT#workRoleSelectionStatementCounts`（別の値） [Pg-IT]
- C03: `PgPortableSqlIT#workRoleSelectionStatementCounts`（同じ値） [Pg-IT] — 1つのメソッドの続く3回の保存を、文の数が段ごとに違うため列に分けた
- C04: `PgPortableSqlIT#workRoleSelectionForeignKey` [Pg-IT]
- C05: `PgPortableSqlIT#previewPlaceStatementCounts`（1回目） [Pg-IT]
- C06: `PgPortableSqlIT#previewPlaceStatementCounts`（2回目） [Pg-IT]
- C07: `PgPortableSqlIT#savePreferencesStatementCounts`（存在する利用者） [Pg-IT]
- C08: `PgPortableSqlIT#savePreferencesStatementCounts`（存在しない利用者） [Pg-IT]
- C09: `PgPortableSqlIT#savePreferencesZoneRules`（変える印なし） [Pg-IT]
- C10: `PgPortableSqlIT#savePreferencesZoneRules`（null で消す） [Pg-IT] — C09 の後に続ける流れ。確かめる組が別のため列を分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 と C03（別の値・同じ値の保存）は、文の数・接続の数・結果が同じ。同じ値でも更新の1文で済むことを見る意図なら残してよいが、OU が同じため片方はまとめる候補。
- 重複候補: これらは H2 の上の文の数のテスト（`SavePreferencesStatementCountIT`・`WorkRoleSelectionStatementCountIT`・`DslPreviewStatementCountIT`）と同じ IN・OU を持つ（各機能の PCL を参照）。Pg-IT は書き直した SQL が PostgreSQL でも同じ数になることを見るため、層の価値がある（Pg-IT は決まりで必要）。
- C05・C06 と表「排他の失敗の分類と鍵の重なり」C08（プレビューの主キーの重なり）は対象が同じ `place` だが、競り合いの有無が違う。重複ではない。

### 利用者の検索（PostgreSQL の上の `GET /api/admin/users?q=`）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[見本の利用者（21 人。同じ見本の表で H2 でも同じ結果を確かめた値）に対する検索語]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ ASCII の大文字・小文字だけが違う語 | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 漢字の語（氏名の間の空白が半角・全角の利用者がいる） |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.3 | └ カタカナ・ひらがなの語 |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ 全角の英字の語 |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ `%` を含む語 |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.6 | └ `_` を含む語 |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.7 | └ `\` を含む語 |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.8 | └ 空白の数が違う語 |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.9 | └ ß を含む語と ss の語 |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.10 | └ アクセントの付いた文字（合成済み）の大文字・小文字 |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-1.11 | └ 結合文字で書いた語 |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-1.12 | └ 記号の語 |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-1.13 | └ どの利用者にも当たらない語 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-2 | **[検索語の長さ]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ ちょうど 254 コードポイント |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-2.2 | └ 255 コードポイント |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[結果]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ 応答が 200 で、結果の集合が見本の表の期待と同じ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |
| OU | OU-1.2 | └ 大文字と小文字を区別せずに当たる | ◯ |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-1.3 | └ カタカナとひらがな、全角と半角を別のものとして扱う |   |   | ◯ | ◯ |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.4 | └ `%`・`_`・`\` が一致の条件として働かず、文字どおりに当たる |   |   |   |   | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-1.5 | └ ß を ss と同じとみなさない |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.6 | └ 結合文字の語は結合文字の利用者だけに当たる |   |   |   |   |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-1.7 | └ 結果が空 |   |   |   |   |   |   |   |   |   |   |   |   | ◯ | ◯ |   |
| OU | OU-1.8 | └ 400（長すぎる） |   |   |   |   |   |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-2 | **[出力]** |   |   |   |   |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 食い違いの文に氏名を出さず、検索語の番号と件数だけを出す | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |   |   |

#### 2. 列とテストの対応表
- C01: `PgUserSearchIT#queriesReturnTheFixedSets`（ASCII の大文字・小文字） [Pg-IT]
- C02: `PgUserSearchIT#queriesReturnTheFixedSets`（漢字） [Pg-IT]
- C03: `PgUserSearchIT#queriesReturnTheFixedSets`（カタカナ・ひらがな） [Pg-IT]
- C04: `PgUserSearchIT#queriesReturnTheFixedSets`（全角の英字） [Pg-IT]
- C05: `PgUserSearchIT#queriesReturnTheFixedSets`（`%`） [Pg-IT]
- C06: `PgUserSearchIT#queriesReturnTheFixedSets`（`_`） [Pg-IT]
- C07: `PgUserSearchIT#queriesReturnTheFixedSets`（`\`） [Pg-IT]
- C08: `PgUserSearchIT#queriesReturnTheFixedSets`（空白） [Pg-IT]
- C09: `PgUserSearchIT#queriesReturnTheFixedSets`（ß） [Pg-IT]
- C10: `PgUserSearchIT#queriesReturnTheFixedSets`（アクセント） [Pg-IT]
- C11: `PgUserSearchIT#queriesReturnTheFixedSets`（結合文字） [Pg-IT]
- C12: `PgUserSearchIT#queriesReturnTheFixedSets`（記号） [Pg-IT]
- C13: `PgUserSearchIT#queriesReturnTheFixedSets`（当たらない語） [Pg-IT] — 1つのループで見本の表（25 の検索語）を回す。検索語を同値クラスごとにまとめて列にした（検索語ごとの列にはしていない）
- C14: `PgUserSearchIT#lengthLimit`（254） [Pg-IT]
- C15: `PgUserSearchIT#lengthLimit`（255） [Pg-IT] — 1つのメソッドの2つの入力を列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ検索の見本の表を H2 で確かめるテストがあれば同じ IN・OU になる。[要確認: H2 の側の見本の表のテスト（user.md の利用者の検索の表）と、どの検索語が重なるか]。Pg-IT は PostgreSQL の照合の差（ILIKE・照合順序）を見るため、層の価値がある。
- 重複候補: C14・C15 の長さの上限は、H2 の上の利用者の一覧の API の IT と同じ IN・OU のはず。[要確認: user.md の表で同じ境界値の列があるか]。PostgreSQL で長さの数え方（コードポイント）が変わらないことを見るなら残してよい（まとめる候補）。
- C15 は 400 の状態コードだけを見て、code（TOO_LONG）と項目（q）は確かめていない（表示名には書いてある）。[要確認: code の確かめを足すか]

### 大きなバイナリとハッシュの往復（PostgreSQL の bytea）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[経路]** |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ DslPreviewRepository.place と findContent | ◯ |   |   |   |   |   |   |
| IN | IN-1.2 | └ プレビューの API（`POST /api/admin/dsl/preview`） |   | ◯ | ◯ |   |   |   |   |
| IN | IN-1.3 | └ リフレッシュトークンの行をハッシュで入れ、トークンの更新の API を呼ぶ |   |   |   | ◯ |   | ◯ |   |
| IN | IN-1.4 | └ 招待の行をハッシュで入れ、招待の確かめの API を呼ぶ |   |   |   |   | ◯ |   | ◯ |
| IN | IN-2 | **[本文]** |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ 上限ちょうど（10,485,760 バイト）で、全バイト値を含む | ◯ |   |   |   |   |   |   |
| IN | IN-2.2 | └ 上限ちょうどの、検証を通る DSL（コメントの行で埋める） |   | ◯ |   |   |   |   |   |
| IN | IN-2.3 | └ 上限 +1 バイト（Content-Length だけを宣言し、本文は送らない） |   |   | ◯ |   |   |   |   |
| IN | IN-3 | **[32 バイトのハッシュ]** |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ 先頭が 0x00、末尾が 0xFF |   |   |   | ◯ | ◯ |   |   |
| IN | IN-3.2 | └ 先頭が 0xFF、末尾が 0x00 |   |   |   |   |   | ◯ | ◯ |
| OU | OU-1 | **[本文の往復]** |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ DB の長さが上限ちょうどで、DB で計算した SHA-256 が元と同じ | ◯ | ◯ |   |   |   |   |   |
| OU | OU-1.2 | └ 読み戻した長さと SHA-256 が元と同じ | ◯ |   |   |   |   |   |   |
| OU | OU-1.3 | └ 201 で previewId と dslHash を返す |   | ◯ |   |   |   |   |   |
| OU | OU-1.4 | └ 413 DSL_TOO_LARGE |   |   | ◯ |   |   |   |   |
| OU | OU-2 | **[ハッシュの照合]** |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 更新が 200 で、保存したハッシュが 32 バイトのまま変わらない |   |   |   | ◯ |   | ◯ |   |
| OU | OU-2.2 | └ 確かめが 200 で宛先を返し、保存したハッシュが 32 バイトのまま変わらない |   |   |   |   | ◯ |   | ◯ |

#### 2. 列とテストの対応表
- C01: `PgBinaryRoundTripIT#bodyWithEveryByteValueRoundTrips` [Pg-IT]
- C02: `PgBinaryRoundTripIT#apiLimitBoundary`（上限ちょうど） [Pg-IT]
- C03: `PgBinaryRoundTripIT#apiLimitBoundary`（+1 バイト） [Pg-IT] — 1つのメソッドの2つの入力を列に分けた
- C04: `PgBinaryRoundTripIT#thirtyTwoByteHashesMatch`（先頭 0x00、リフレッシュトークン） [Pg-IT]
- C05: `PgBinaryRoundTripIT#thirtyTwoByteHashesMatch`（先頭 0x00、招待） [Pg-IT]
- C06: `PgBinaryRoundTripIT#thirtyTwoByteHashesMatch`（先頭 0xFF、リフレッシュトークン） [Pg-IT]
- C07: `PgBinaryRoundTripIT#thirtyTwoByteHashesMatch`（先頭 0xFF、招待） [Pg-IT] — ループの2つのトークンと、それぞれの2つの経路を列に分けた

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C02 は、どちらも上限ちょうどの本文が DB に長さと SHA-256 を変えずに入ることを見る。C01 は全バイト値と読み戻し、C02 は API の受け付けを見るため、IN が違う。OU-1.1 だけが重なる（まとめる候補ではない）。
- 重複候補: C02・C03 の API の上限の境界は、H2 の上の `DslAdminApiIT` と同じ IN・OU（dsl.md の表を参照）。Pg-IT は bytea に上限の大きさが入ることを見るため層の価値がある（Pg-IT は決まりで必要）。

### 時刻の往復と期限の境（PostgreSQL の上の時刻）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[JVM の既定の時差（アプリの起動の前に変える）]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ UTC | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ Asia/Tokyo |   | ◯ |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.3 | └ America/New_York |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-2 | **[時刻の往復の組（各 JVM の時差の中でまわす）]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-2.1 | └ PostgreSQL のセッションの TimeZone（UTC・Asia/Kolkata・America/New_York）のすべて | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-2.2 | └ 夏時間の境の前後の時刻（春と秋）とマイクロ秒の端数のある時刻のすべて | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| IN | IN-3 | **[注入した時計で確かめる期限]** |   |   |   |   |   |   |   |   |   |   |
| IN | IN-3.1 | └ リフレッシュトークン: ログインから 24 時間の 1 秒前に更新 |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-3.2 | └ リフレッシュトークン: 更新で入れ替えたトークンを、その期限ちょうどに使う |   |   |   |   | ◯ |   |   |   |   |   |
| IN | IN-3.3 | └ 招待: 期限の 1 マイクロ秒前 |   |   |   |   |   | ◯ |   |   |   |   |
| IN | IN-3.4 | └ 招待: 期限ちょうど |   |   |   |   |   |   | ◯ |   |   |   |
| IN | IN-3.5 | └ 招待: 期限の 1 マイクロ秒後 |   |   |   |   |   |   |   | ◯ |   |   |
| IN | IN-3.6 | └ ログイン: 5 回誤った後に正しいパスワード |   |   |   |   |   |   |   |   | ◯ |   |
| IN | IN-3.7 | └ ログイン: ロックの時間（30 分）が過ぎた後に正しいパスワード |   |   |   |   |   |   |   |   |   | ◯ |
| OU | OU-1 | **[時刻の往復]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ アプリが読み出した時点が書いた時点と同じ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ SQL で UTC にして読んだ時点が書いた時点と同じ | ◯ | ◯ | ◯ |   |   |   |   |   |   |   |
| OU | OU-2 | **[期限の結果]** |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 更新が 200 |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-2.2 | └ 401 REFRESH_FAILED |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.3 | └ 確かめが 200、登録の完了が 204 |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-2.4 | └ 確かめが 404、登録の完了が 404 |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-2.5 | └ 登録の完了が 404 |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-2.6 | └ 401 AUTHENTICATION_FAILED |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2.7 | └ ログインが 200 |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `PgTimeRoundTripIT#instantsRoundTripAcrossZones`（JVM が UTC） [Pg-IT]
- C02: `PgTimeRoundTripIT#instantsRoundTripAcrossZones`（JVM が Asia/Tokyo） [Pg-IT]
- C03: `PgTimeRoundTripIT#instantsRoundTripAcrossZones`（JVM が America/New_York） [Pg-IT] — 入れ子のループを JVM の時差ごとの列に分け、セッションの時差と時刻の組（各 15 組）は1列にまとめた
- C04: `PgTimeRoundTripIT#refreshTokenExpiry`（1 秒前） [Pg-IT]
- C05: `PgTimeRoundTripIT#refreshTokenExpiry`（入れ替えたトークンの期限ちょうど） [Pg-IT] — C04 の結果を引き継ぐ流れ。確かめる組が別のため列を分けた
- C06: `PgTimeRoundTripIT#invitationExpiryBoundary`（直前） [Pg-IT]
- C07: `PgTimeRoundTripIT#invitationExpiryBoundary`（ちょうど） [Pg-IT]
- C08: `PgTimeRoundTripIT#invitationExpiryBoundary`（直後） [Pg-IT] — 時計を進める流れの3つの境を列に分けた
- C09: `PgTimeRoundTripIT#loginLockIsReleasedAfterTheDuration`（ロックの間） [Pg-IT]
- C10: `PgTimeRoundTripIT#loginLockIsReleasedAfterTheDuration`（ロックの時間の後） [Pg-IT] — C09 の後に時計を進める流れ

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C04〜C10 は、H2 の上の `TokenApiIT`・`RegistrationApiIT`・`LoginApiIT` の期限・ロックの境と同じ IN・OU（auth.md・user.md の表を参照）。Pg-IT は PostgreSQL の時刻の型（マイクロ秒の精度）で境が同じになることを見るため、層の価値がある（認証の失敗の場合と Pg-IT は決まりで必要。まとめる候補にとどめる）。
- 重複候補: C08（直後の完了が 404）は、C07（ちょうどで 404）が通れば同じ同値クラス（期限の後）。境の両側を見る意図で残してよいが、同じ層で片方は消す候補。
- クラスの終わり（`@AfterAll`）に、JVM の既定の時差を元に戻せたことも確かめる（テストの環境を汚さないための確かめで、列にしていない）。

### 構造の決まり（内部DB の起動の部品と PostgreSQL のテスト）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査の対象]** |   |   |   |   |   |   |   |   |   |   |   |
| IN | IN-1.1 | └ 本体の `internaldb.platform` のクラス | ◯ | ◯ |   |   |   |   |   |   |   |   |   |
| IN | IN-1.2 | └ 本体の `internaldb` の外のクラス |   |   |   |   | ◯ |   |   |   |   |   |   |
| IN | IN-1.3 | └ テストの注釈 `@InternalDbPostgresIT` |   |   | ◯ |   |   |   |   |   |   |   |   |
| IN | IN-1.4 | └ すべてのテストのクラス（注釈の外の `@ExtendWith`） |   |   |   | ◯ |   |   |   |   |   |   |   |
| IN | IN-1.5 | └ `internaldb`・`postgres` の下のテストのクラス（Pg…IT と U3 の部品） |   |   |   |   |   | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[依存の向き]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.1 | └ JDK・Spring・Flyway・Hikari・SLF4J・`internaldb` の中にだけ依存する | ◯ |   |   |   |   |   |   |   |   |   |   |
| OU | OU-1.2 | └ 業務の機能・`targetdb`・`common`・`config` に依存しない |   | ◯ |   |   |   |   |   |   |   |   |   |
| OU | OU-1.3 | └ `internaldb` に依存しない（Spring が自動で組み立てる） |   |   |   |   | ◯ |   |   |   |   |   |   |
| OU | OU-1.4 | └ H2 の型と H2 向けのテストの部品に依存しない |   |   |   |   |   |   |   | ◯ |   |   |   |
| OU | OU-1.5 | └ 既存のテストの部品は決めた一覧のものだけを使う |   |   |   |   |   |   |   |   |   | ◯ |   |
| OU | OU-2 | **[テストの登録の形]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-2.1 | └ 注釈が出力の捕まえを実行環境の確かめより先に登録する |   |   | ◯ |   |   |   |   |   |   |   |   |
| OU | OU-2.2 | └ 実行環境の確かめを注釈の外で直に登録するクラスが無い |   |   |   | ◯ |   |   |   |   |   |   |   |
| OU | OU-2.3 | └ 対象が見つかり、Pg…IT の名前のクラスはすべて注釈を持つ |   |   |   |   |   | ◯ |   |   |   |   |   |
| OU | OU-2.4 | └ 注釈の付いたクラスはすべて …IT の名前で、1つ以上ある（Gradle の絞り込みから漏れない） |   |   |   |   |   |   | ◯ |   |   |   |   |
| OU | OU-3 | **[ソースの書き方]** |   |   |   |   |   |   |   |   |   |   |   |
| OU | OU-3.1 | └ H2 のテストの DB の URL・登録の呼び出し（`TestDatabase.url`・`register`）が無い |   |   |   |   |   |   |   |   | ◯ |   |   |
| OU | OU-3.2 | └ コンテナのイメージの参照と H2 だけの SQL が無い |   |   |   |   |   |   |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C01: `InternalDbBoundaryArchitectureTest#platformDependsOnlyOnAllowedLibraries` [Arch]
- C02: `InternalDbBoundaryArchitectureTest#platformDoesNotDependOnFeatures` [Arch]
- C03: `InternalDbBoundaryArchitectureTest#postgresItAnnotationRegistersOutputCaptureFirst` [Arch]
- C04: `InternalDbBoundaryArchitectureTest#runtimeCheckIsRegisteredOnlyThroughTheAnnotation` [Arch]
- C05: `InternalDbBoundaryArchitectureTest#nothingDependsOnInternalDb` [Arch]
- C06: `PgTestBoundaryArchitectureTest#everyPgItCarriesTheAnnotation` [Arch]
- C07: `PgTestBoundaryArchitectureTest#annotatedClassesAreNamedIt` [Arch]
- C08: `PgTestBoundaryArchitectureTest#noH2Dependency` [Arch]
- C09: `PgTestBoundaryArchitectureTest#testDatabaseUrlAndRegisterAreNotCalled` [Arch]
- C10: `PgTestBoundaryArchitectureTest#newClassesUseOnlyAllowedTestHelpers` [Arch]
- C11: `PgTestBoundaryArchitectureTest#sourcesHaveNoImageReferenceNorH2Sql` [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C02 は C01 に包まれる（C01 の許す先に業務の機能・`targetdb`・`common`・`config` が入っていないため、C01 が通れば C02 も通る）。同じ層のため、C02 は消す候補（ただし、禁じる先を明示する文書の役目を持たせるなら残してよい）。
- 重複候補: C08 の H2 向けのテストの部品の禁止と、C10 の許す一覧は重なる（C10 の一覧に無い部品は C10 で止まる）。C08 は `org.h2` の型と、U1 の注釈の付いたクラス（C10 の対象の外）も見るため、対象が違う。重複ではない。
- 機能の境界テスト（`<機能>BoundaryArchitectureTest`）は決まりで必要なため、消す候補にしない。
