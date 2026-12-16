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
package cherry.mastersmith.internaldb.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.MastersmithApplication;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.internaldb.testsupport.InternalDbPostgresDatabase;
import cherry.mastersmith.internaldb.testsupport.InternalDbPostgresIT;
import cherry.mastersmith.internaldb.testsupport.MigrationObjectNames;
import io.micrometer.core.instrument.MeterRegistry;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 内部DB を実際の PostgreSQL（コンテナ）で動かす経路の移行・起動の結合テスト（FR2.1・FR2.3・FR2.5・FR3.2・FR3.3・FR3.6・NFR4.11・
 * BR2.11）。専用の空のデータベースに、本番と同じ設定でアプリを起動する。
 *
 * <p>空の PostgreSQL での起動からヘルスチェックが UP になるまでの時間の基準も、ここで測って出す（NFR1.2・DD-6。合否には使わない）。
 * 2巡目 段1で、同じ場面（空のデータベースに本番と同じ設定で起動する）でアプリを別に起動していた {@code InternalDbPostgresBaselineIT} を
 * ここへ移した（{@link #startsHealthyAndLogsTheMigrationOnce()}）。
 */
@InternalDbPostgresIT
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class InternalDbPostgresMigrationIT {

    private InternalDbPostgresDatabase database;

    private ConfigurableApplicationContext context;

    private JdbcTemplate jdbc;

    /** 起動の直後のヘルスチェックの状態コード。 */
    private int healthStatus;

    /** 起動で出た移行の終わりの INFO（ほかのテストが別のデータベースで起動する分を含めないよう、起動の直後に取り出す）。 */
    private List<Map<String, Object>> migrationFinished;

    @BeforeAll
    void startApplication(CapturedOutput output) {
        database = InternalDbPostgresDatabase.create();
        long start = System.nanoTime();
        context = new SpringApplicationBuilder(MastersmithApplication.class).run(database.applicationArgs());
        healthStatus = new HttpTestClient(
                        Integer.parseInt(context.getEnvironment().getProperty("local.server.port")))
                .get("/actuator/health")
                .statusCode();
        System.out.println("INTERNAL_DB_PG_BASELINE startupToHealthMs=" + (System.nanoTime() - start) / 1_000_000L);
        migrationFinished = JsonLogRecords.parse(output.getOut()).stream()
                .filter(record -> "Internal DB migration finished".equals(record.get("message")))
                .toList();
        jdbc = new JdbcTemplate(context.getBean(DataSource.class));
    }

    /**
     * 空のデータベースでの起動の後、ヘルスチェックが UP（200）で、移行の終わりの INFO が1件（14 件の移行と移行の時間）出る。移行の時間は
     * 基準として出す（もとの {@code InternalDbPostgresBaselineIT}）。
     */
    @Test
    @DisplayName("the start on an empty PostgreSQL reaches a UP health check and logs the finished migration once")
    void startsHealthyAndLogsTheMigrationOnce() {
        assertThat(healthStatus).isEqualTo(200);
        List<Map<String, Object>> finished = migrationFinished;
        assertThat(finished).hasSize(1);
        assertThat(finished.get(0)).containsEntry("migrationCount", 14).containsKey("migrationMillis");
        System.out.println(
                "INTERNAL_DB_PG_BASELINE migrationMillis=" + finished.get(0).get("migrationMillis"));
    }

    @AfterAll
    void stopApplication() {
        try {
            if (context != null) {
                context.close();
            }
        } finally {
            if (database != null) {
                database.close();
            }
        }
    }

    @Test
    @DisplayName("V1 to V14 are recorded as successful in flyway_schema_history")
    void allMigrationsAreRecorded() {
        List<String> versions = jdbc.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success AND version IS NOT NULL"
                        + " ORDER BY installed_rank",
                String.class);

        assertThat(versions).containsExactly("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14");
    }

    @Test
    @DisplayName("every table, constraint and index name written in the H2 migrations exists in the PostgreSQL catalog")
    void namesFromTheH2MigrationsExist() {
        Set<String> expected = new TreeSet<>();
        MigrationObjectNames.load("db/migration")
                .values()
                .forEach(file -> expected.addAll(MigrationObjectNames.objectNames(file.sql())));
        Set<String> actual = new TreeSet<>();
        actual.addAll(jdbc.queryForList(
                "SELECT lower(relname) FROM pg_class WHERE relnamespace = current_schema()::regnamespace",
                String.class));
        actual.addAll(jdbc.queryForList(
                "SELECT lower(conname) FROM pg_constraint WHERE connamespace = current_schema()::regnamespace",
                String.class));

        List<String> missing = new ArrayList<>(expected);
        missing.removeAll(actual);

        assertThat(expected).isNotEmpty();
        assertThat(missing)
                .as("names written in the H2 migrations but missing in PostgreSQL")
                .isEmpty();
    }

    @Test
    @DisplayName("the application starts with ddl-auto validate on the migrated schema")
    void startsWithValidate() {
        assertThat(context.isRunning()).isTrue();
        assertThat(context.getEnvironment().getProperty("spring.jpa.hibernate.ddl-auto"))
                .isEqualTo("validate");
    }

    @Test
    @DisplayName("the four binary columns are bytea")
    void binaryColumnsAreBytea() {
        List<Map<String, Object>> rows =
                jdbc.queryForList("SELECT table_name, column_name, data_type FROM information_schema.columns"
                        + " WHERE table_schema = current_schema() AND ("
                        + "(table_name = 'refresh_tokens' AND column_name = 'token_hash')"
                        + " OR (table_name = 'invitations' AND column_name = 'token_hash')"
                        + " OR (table_name = 'dsl_previews' AND column_name = 'yaml_bytes')"
                        + " OR (table_name = 'dsl_applied_revisions' AND column_name = 'yaml_bytes'))");

        assertThat(rows).hasSize(4);
        assertThat(rows).allSatisfy(row -> assertThat(row).containsEntry("data_type", "bytea"));
    }

    @Test
    @DisplayName("every pooled connection of the internal DB has lock_timeout set to 2 seconds")
    void lockTimeoutIsTwoSeconds() {
        assertThat(jdbc.queryForObject("SHOW lock_timeout", String.class)).isEqualTo("2s");
    }

    @Test
    @DisplayName("the Hikari pool of the internal DB exposes hikaricp.connections with the pool name tag")
    void poolMetricsAreExposed() {
        MeterRegistry registry = context.getBean(MeterRegistry.class);

        assertThat(registry.find("hikaricp.connections")
                        .tag("pool", "mastersmith-db")
                        .meters())
                .isNotEmpty();
    }

    /**
     * 同じデータベースで2回起動しても、初期管理者は1人だけ作られる。
     *
     * <p>2回の起動と初期管理者の最初のログインの出力に、データベースの利用者・パスワードと初期管理者の資格情報（パスワード・メール
     * アドレス）の文字列が無いことは、もとは {@code PgSecretLeakIT#startupOutputHasNoConnectionOrCredential}（NFR 設計 DD-12。計画の
     * Step 9）で確かめていたもの（3巡目 伏せ字で移した）。同じ場面（専用の空のデータベースに初期管理者を設定して起動する）のアプリを使い、
     * 起動を増やさない。移すときに、初期管理者のメールアドレスを固定の値から実行ごとの乱数（予約のドメイン）に替え、1回目の起動のアプリで
     * 初期管理者のログインを足した。資格情報を含まない接続先の URL は Flyway の起動の INFO に出るため（{@code project.md} の Forbidden は
     * 資格情報を含む URL を禁じる）、合否に入れず観測として出す（もとと同じ）。
     */
    @Test
    @DisplayName("the initial administrator is created once, a second startup on the same database adds none, and the"
            + " startups and the first login print no database user, password or initial admin credential")
    void initialAdministratorIsCreatedOnce(CapturedOutput output) {
        int logStart = output.getAll().length();
        String password = "初期管理者-" + TestDatabase.randomSecret();
        String email = "pg-admin-" + TestDatabase.randomSecret() + "@example.com";
        try (InternalDbPostgresDatabase own = InternalDbPostgresDatabase.create()) {
            List<String> args = new ArrayList<>(List.of(own.applicationArgs()));
            args.add("--mastersmith.auth.initial-admin.email=" + email);
            args.add("--mastersmith.auth.initial-admin.password=" + password);
            try (ConfigurableApplicationContext first =
                    new SpringApplicationBuilder(MastersmithApplication.class).run(args.toArray(String[]::new))) {
                assertThat(first.isRunning()).isTrue();
                HttpTestClient client = new HttpTestClient(
                        Integer.parseInt(first.getEnvironment().getProperty("local.server.port")));
                HttpResponse<String> login = client.send(client.request("/api/auth/login")
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(
                                HttpTestClient.toJson(Map.of("email", email, "password", password))))
                        .build());
                assertThat(login.statusCode()).as("初期管理者の最初のログイン").isEqualTo(200);
            }
            try (ConfigurableApplicationContext second =
                    new SpringApplicationBuilder(MastersmithApplication.class).run(args.toArray(String[]::new))) {
                JdbcTemplate secondJdbc = new JdbcTemplate(second.getBean(DataSource.class));
                assertThat(secondJdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class))
                        .isEqualTo(1);
                assertThat(secondJdbc.queryForObject(
                                "SELECT COUNT(*) FROM users WHERE email = ? AND admin_flag", Integer.class, email))
                        .isEqualTo(1);
            }
            assertThat(output.getAll()).doesNotContain(password);
            assertThat(JsonLogRecords.parse(output.getOut()))
                    .filteredOn(record -> "Internal DB kind resolved".equals(record.get("message")))
                    .isNotEmpty()
                    .allSatisfy(record -> assertThat(record).containsEntry("internalDbKind", "POSTGRESQL"));

            String printed = output.getAll().substring(logStart);
            assertThat(printed).as("the startup output is not empty").isNotBlank();
            // 資格情報を含まない接続先の URL は、Flyway の起動の INFO に出る。観測として出す（もとは PgSecretLeakIT）。
            System.out.println(
                    "INTERNAL_DB_PG_OBSERVE startupOutputContainsConnectionUrl=" + printed.contains(own.jdbcUrl()));
            List<String> leaked = new ArrayList<>();
            if (printed.contains(own.user())) {
                leaked.add("database user");
            }
            if (printed.contains(own.password())) {
                leaked.add("database password");
            }
            if (printed.contains(password)) {
                leaked.add("initial admin password");
            }
            if (printed.contains(email)) {
                leaked.add("initial admin email");
            }
            assertThat(leaked).as("values found in the output (names only)").isEmpty();
        }
    }
}
