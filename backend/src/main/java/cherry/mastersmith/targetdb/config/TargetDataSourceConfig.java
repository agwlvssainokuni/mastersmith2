/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package cherry.mastersmith.targetdb.config;

import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

/**
 * 対象DB の設定の点検と、読み取り専用の接続（{@code targetDataSource}）の作成（BR1.2〜BR1.8、NFR4.5・NFR4.6、NFR7.2・
 * NFR7.4〜NFR7.7、ADR-006）。
 *
 * <p>接続は既定の候補にしない（{@code defaultCandidate = false}）。型で注入される {@code DataSource}・Flyway・JPA の
 * トランザクション・ヘルスチェックは内部DB を使い続ける。使うときは名前（{@link #TARGET_DATA_SOURCE}）で指定する。
 */
@Configuration(proxyBeanMethods = false)
public class TargetDataSourceConfig {

    /** 対象DB の接続の Bean の名前。 */
    public static final String TARGET_DATA_SOURCE = "targetDataSource";

    /** 対象DB の接続のプールの名前。 */
    static final String POOL_NAME = "mastersmith-target-db";

    /**
     * ドライバーの接続・通信の待ちを、プールの待ちより長くする分。プールの待ち（接続の待ちの上限）が先に切れるようにして、
     * 応答しない対象DB を TIMEOUT と見分ける。ドライバーの待ちは、止まった通信の後始末のためだけに置く。
     */
    static final Duration DRIVER_TIMEOUT_MARGIN = Duration.ofSeconds(2);

    /** 問い合わせの待ちの上限より、ドライバーの通信の待ちを長くする分。 */
    static final Duration SOCKET_TIMEOUT_MARGIN = Duration.ofSeconds(5);

    /**
     * 読み取りのプールの MySQL・MariaDB で、接続を作るときに1回だけ流す初期化の文（定数。利用者の入力を含まない）。セッションの
     * タイムゾーンを UTC にする（U1 のコード生成のレビュー R-03 の直し、U2 の計画の D5: A）。
     *
     * <p>読み取りのプールは DSL の生成・照合の読み取りと共有する。生成・照合はメタデータ（情報スキーマ・カタログ）だけを読み、時刻の
     * 値を読まないため、セッションのタイムゾーンに依存しない。初期化が失敗すると、借りる失敗（{@code UNAVAILABLE}）になる。
     */
    public static final String READ_CONNECTION_INIT_SQL = "SET time_zone = '+00:00'";

    /**
     * 書き込みのプールの MySQL・MariaDB で、接続を作るときに1回だけ流す初期化の文（定数。U2 の NFR 設計 Q3: A・Q6: A）。セッションの
     * タイムゾーンを UTC にし、{@code sql_mode} に {@code STRICT_ALL_TABLES} を足す。読み取りと同じ置き場にそろえる。
     */
    public static final String WRITE_CONNECTION_INIT_SQL =
            "SET time_zone = '+00:00', sql_mode = CONCAT_WS(',', NULLIF(@@sql_mode, ''), 'STRICT_ALL_TABLES')";

    /** PostgreSQL の読み取り・書き込みのプールで、接続を作るときに1回だけ流す初期化の文（定数。セッションのタイムゾーンを UTC にする）。 */
    public static final String POSTGRES_CONNECTION_INIT_SQL = "SET TIME ZONE 'UTC'";

    /** 接続の用途（初期化の文を引く鍵）。 */
    enum ConnectionPurpose {
        READ,
        WRITE
    }

    /**
     * 種類 × 用途から、接続を作るときに1回だけ流す初期化の文を引く（1か所の対応。BR3.1・BR3.2。文は定数で、利用者の入力・設定の値を
     * 含まない）。
     *
     * @param product DB の種類
     * @param purpose 用途
     * @return 初期化の文
     */
    static String connectionInitSql(DatabaseProduct product, ConnectionPurpose purpose) {
        return switch (product) {
            case POSTGRESQL -> POSTGRES_CONNECTION_INIT_SQL;
            case MYSQL, MARIADB ->
                purpose == ConnectionPurpose.READ ? READ_CONNECTION_INIT_SQL : WRITE_CONNECTION_INIT_SQL;
        };
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(TargetDataSourceConfig.class);

    /**
     * 起動時に1回だけ設定を点検する。欠け・不正があれば、項目の名前だけを WARN で1件出す（値は出さない。BR1.3、NFR4.3）。
     *
     * @param properties 対象DB の設定
     * @return 点検の結果
     */
    @Bean
    public TargetDbSettings targetDbSettings(TargetDbProperties properties) {
        TargetDbSettings settings = TargetDbSettings.inspect(properties);
        if (settings instanceof TargetDbSettings.Invalid invalid) {
            LOGGER.atWarn()
                    .addKeyValue("items", String.join(", ", invalid.problemItems()))
                    .log("対象DB の設定に欠け・不正があるため、対象DB を使いません。項目を直して再起動してください");
        }
        return settings;
    }

    /**
     * 起動時に1回だけ書き込みの設定を点検する（Intent 261016-business-data-views の U2、BR9.1・NFR4.11）。片方だけの資格情報など欠け
     * があれば、項目の名前だけを WARN で1件出す（値は出さない）。どの場合も起動と読み取りは続ける。
     *
     * @param settings 読み取りの設定の点検の結果
     * @param properties 対象DB の設定
     * @return 書き込みの設定の点検の結果
     */
    @Bean
    public TargetDbWriteSettings targetDbWriteSettings(TargetDbSettings settings, TargetDbProperties properties) {
        TargetDbWriteSettings writeSettings = TargetDbWriteSettings.inspect(settings, properties);
        if (writeSettings instanceof TargetDbWriteSettings.Incomplete incomplete) {
            LOGGER.atWarn()
                    .addKeyValue("items", String.join(", ", incomplete.problemItems()))
                    .log("対象DB の書き込みの設定に欠け・不正があるため、業務データの書き込みを使いません。項目を直して再起動してください");
        }
        return writeSettings;
    }

    /**
     * 対象DB の読み取り専用の接続を作る。設定が「使える」ときだけ作り、起動時には接続しない。
     *
     * @param settings 設定の点検の結果
     * @return 対象DB の接続（HikariCP）
     */
    @Bean(name = TARGET_DATA_SOURCE, defaultCandidate = false)
    @Conditional(TargetDbUsableCondition.class)
    public HikariDataSource targetDataSource(TargetDbSettings settings) {
        if (!(settings instanceof TargetDbSettings.Usable usable)) {
            throw new IllegalStateException("対象DB の設定が使える状態ではありません");
        }
        // 設定を渡す作り方はプールをすぐに始めるため、引数なしで作って設定を写す。プールは初めて接続を借りるときに始まる。
        HikariDataSource dataSource = new HikariDataSource();
        hikariConfig(usable).copyStateTo(dataSource);
        return dataSource;
    }

    /**
     * 接続のプールの設定を組み立てる。資格情報は URL に入れず、ユーザー名とパスワードの項目で渡す（NFR4.5）。
     *
     * @param usable 使える設定
     * @return プールの設定
     */
    static HikariConfig hikariConfig(TargetDbSettings.Usable usable) {
        TargetDbProperties properties = usable.properties();
        HikariConfig config = poolConfig(
                POOL_NAME,
                usable.product(),
                properties,
                usable.port(),
                ConnectionPurpose.READ,
                driverProperties(usable.product(), properties));
        config.setUsername(properties.username());
        config.setPassword(properties.password());
        config.setReadOnly(true);
        config.setMaximumPoolSize(properties.pool().maximumSize());
        return config;
    }

    /**
     * 読み取りと書き込みのプールに共通の設定を組み立てる（2巡目 段2で、2つの写しをまとめた）。資格情報・読み取り専用か・プールの
     * 大きさは呼び出し元が足す。接続先・使っていない接続を閉じるまでの時間・接続の待ちは読み取りの設定を使う（書き込みも共用。Q1: A）。
     * 用途（{@code purpose}）は、接続を作るときに流す初期化の文を引く鍵。
     */
    static HikariConfig poolConfig(
            String poolName,
            DatabaseProduct product,
            TargetDbProperties properties,
            int port,
            ConnectionPurpose purpose,
            Map<String, String> driverProperties) {
        HikariConfig config = new HikariConfig();
        config.setPoolName(poolName);
        config.setDriverClassName(driverClassName(product));
        config.setJdbcUrl(jdbcUrl(product, properties.host(), port, properties.database()));
        config.setMinimumIdle(0);
        config.setIdleTimeout(properties.pool().idleTimeout().toMillis());
        config.setConnectionTimeout(properties.connectTimeout().toMillis());
        // 接続の確かめの待ちは、接続の待ちを超えない値にする（超えると HikariCP が警告を出して切り詰める）。
        config.setValidationTimeout(properties.connectTimeout().toMillis());
        // 起動時に接続しない（プールは初めて使うときに始まる。NFR7.2）。
        config.setInitializationFailTimeout(-1);
        // 接続を作るときに1回だけ、セッションのタイムゾーン（書き込みの MySQL・MariaDB は sql_mode も）を付ける（D5: A・Q3: A・Q6: A。
        // 貸すたびには流さない。PostgreSQL も同じ）。
        config.setConnectionInitSql(connectionInitSql(product, purpose));
        driverProperties.forEach(config::addDataSourceProperty);
        return config;
    }

    /**
     * 接続の URL を、種類・ホスト・番号・DB の名前だけから組み立てる（資格情報を含めない。NFR4.5）。
     *
     * @param product DB の種類
     * @param host ホスト
     * @param port 番号
     * @param database DB の名前
     * @return 接続の URL
     */
    static String jdbcUrl(DatabaseProduct product, String host, int port, String database) {
        String scheme = switch (product) {
            case MYSQL -> "mysql";
            case MARIADB -> "mariadb";
            case POSTGRESQL -> "postgresql";
        };
        return "jdbc:" + scheme + "://" + host + ":" + port + "/" + database;
    }

    /**
     * 種類ごとのドライバーのクラスの名前を返す。
     *
     * @param product DB の種類
     * @return ドライバーのクラスの名前
     */
    static String driverClassName(DatabaseProduct product) {
        return switch (product) {
            case MYSQL -> "com.mysql.cj.jdbc.Driver";
            case MARIADB -> "org.mariadb.jdbc.Driver";
            case POSTGRESQL -> "org.postgresql.Driver";
        };
    }

    /**
     * 種類ごとのドライバーの設定（接続・通信の待ちと、手元のファイルを送る機能の無効化）を返す。通信の待ちは、4つの目的の問い合わせの
     * 上限のうち最も長いものに 5 秒を足す（BR8.2）。業務データの読み取りの口は、貸すたびに目的の上限 + 5 秒の通信の待ちを付け直す。
     *
     * @param product DB の種類
     * @param properties 対象DB の設定
     * @return ドライバーの設定の名前と値
     */
    static Map<String, String> driverProperties(DatabaseProduct product, TargetDbProperties properties) {
        // 生成・照合・一覧・詳細の4つの上限の最大 + 5 秒（基盤の設計のレビュー R-01）。既定のままなら 25 秒。
        return driverProperties(
                product, properties.connectTimeout(), properties.queryTimeout().longest(), false);
    }

    /**
     * 種類ごとのドライバーの設定を組み立てる（読み取りと書き込みで共用。2巡目 段2で、2つの写しをまとめた）。接続の待ちは接続の待ちの
     * 上限 + 2 秒、通信の待ちは {@code queryTimeout} + 5 秒で、MySQL・MariaDB はミリ秒、PostgreSQL は秒の単位。手元のファイルを
     * 送る機能はどの用途でも無効にし、{@code matchedRows} のとき（MySQL・MariaDB の書き込み）だけ件数を「一致した行」に固定する
     * （{@code useAffectedRows=false}）。
     */
    static Map<String, String> driverProperties(
            DatabaseProduct product, Duration connectTimeout, Duration queryTimeout, boolean matchedRows) {
        Duration connect = connectTimeout.plus(DRIVER_TIMEOUT_MARGIN);
        Duration socket = queryTimeout.plus(SOCKET_TIMEOUT_MARGIN);
        return switch (product) {
            case MYSQL -> mysqlFamily(connect, socket, matchedRows, "allowLoadLocalInfile", "allowUrlInLocalInfile");
            case MARIADB -> mysqlFamily(connect, socket, matchedRows, "allowLocalInfile");
            case POSTGRESQL ->
                Map.of(
                        "connectTimeout", Long.toString(connect.toSeconds()),
                        "loginTimeout", Long.toString(connect.toSeconds()),
                        "socketTimeout", Long.toString(socket.toSeconds()));
        };
    }

    /** MySQL・MariaDB のドライバーの設定（待ちはミリ秒）。手元のファイルを送る機能の設定の名前は、ドライバーごとに違う。 */
    private static Map<String, String> mysqlFamily(
            Duration connect, Duration socket, boolean matchedRows, String... localFileSettings) {
        Map<String, String> settings = new HashMap<>();
        settings.put("connectTimeout", Long.toString(connect.toMillis()));
        settings.put("socketTimeout", Long.toString(socket.toMillis()));
        if (matchedRows) {
            settings.put("useAffectedRows", "false");
        }
        for (String name : localFileSettings) {
            settings.put(name, "false");
        }
        return Map.copyOf(settings);
    }
}
