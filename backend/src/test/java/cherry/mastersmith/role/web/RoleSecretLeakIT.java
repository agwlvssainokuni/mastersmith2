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
package cherry.mastersmith.role.web;

import static cherry.mastersmith.role.testsupport.RoleApi.entry;
import static cherry.mastersmith.role.testsupport.RoleApi.saveBody;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Gate;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Point;
import cherry.mastersmith.dsl.service.ActiveDslModelHolder;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.RoleOperation;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.role.testsupport.RoleApi;
import cherry.mastersmith.role.testsupport.RoleDslFixture;
import cherry.mastersmith.role.testsupport.RoleFixtures;
import cherry.mastersmith.role.testsupport.TestRoleBarrier;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * ロールと権限の機能の漏えいの防止（機能ごとの {@code SecretLeakIT}。team.md の秘密情報の漏えい、project.md の Forbidden）の結合テスト。
 * {@code cherry.mastersmith} のロガーをテストの間だけ TRACE にしてメソッドの呼び出しの追跡を有効にし、操作した人と割り当てた利用者の
 * 個人に関する値・パスワード・YAML の名前・H2 の一意の違反の文が、アプリのログ・監査の行・応答に出ないことを確かめる（既存の
 * {@code *SecretLeakIT} と同じ形）。
 *
 * <p>段4（テストの見直し）で、Spring のテストの文脈をそれぞれ起こしていた2つのクラスを、このクラスの組（{@link Nested}）にまとめた。
 * 文脈は1つで、待ち合わせの口（{@link TestRoleBarrier}）を取り込む（もとの {@code RoleSecretLeakIT} は取り込んでいなかった。
 * 待ち合わせの口は、止める点を決めない限り何もせずに通し、テストの部品のパッケージに置くため追跡の対象にもならない。もとの
 * {@code RoleSecretLeakIT} の確かめの区間で変わるのは、本番の何もしない待ち合わせの口の呼び出しの追跡の行が出なくなることだけで、
 * その行は確かめの対象ではない）。
 *
 * <ul>
 *   <li>{@link Operations}（もとの {@code RoleSecretLeakIT}。BR12.2・BR12.3、NFR1.7・NFR1.9、計画の D-5・R-13、
 *       {@code security-design.md} 4節）: ロールの管理と権限の設定（B4）、割り当てと作業ロール（B5）、権限の受け渡し（B6）の口。
 *   <li>{@link UniqueViolation}（もとの {@code RoleUniqueViolationSecretLeakIT}。BR12.3、NFR1.8、{@code security-design.md} 4.1）:
 *       同じ名前の作成の重なりによる名前の鍵の一意の制約（{@code uk_roles_name_key}）の違反。
 * </ul>
 */
@AuthApiSpringBootTest
@Import(TestRoleBarrier.Config.class)
@ExtendWith(OutputCaptureExtension.class)
class RoleSecretLeakIT {

    private static final String ROOT_LOGGER = "cherry.mastersmith";

    @Autowired
    LoggingSystem loggingSystem;

    @Autowired
    TestRoleBarrier barrier;

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    ActiveDslModelHolder holder;

    @Autowired
    JdbcTemplate jdbc;

    private RoleApi api;

    private RoleFixtures fixtures;

    private Actor admin;

    @BeforeEach
    void setUp() {
        api = new RoleApi(port);
        fixtures = new RoleFixtures(jdbc);
        admin = new RoleActors(userAccountService, revocationService, transactionManager, port).admin();
        RoleDslFixture.install(holder, RoleDslFixture.sample());
    }

    @AfterEach
    void tearDown() {
        barrier.reset();
        loggingSystem.setLogLevel(ROOT_LOGGER, null);
    }

    /**
     * ロールの管理・割り当て・権限の受け渡しの口（もとの {@code RoleSecretLeakIT}）。TRACE で各口を流し、操作した管理者のメール
     * アドレス・パスワードがアプリのログに出ないこと、store の結果の型（{@code RoleStoreOutcome}）と1つ目の結果（{@code RoleFirstStep}）が
     * 種類だけで文字列にされ、値（エンティティ・名前の組）が出ないこと、応答と監査の行にパスワードのハッシュ値などが無いことを確かめる。
     */
    @Nested
    @DisplayName("role operations")
    class Operations {

        /** 対象の名前の目印（消す操作と木の読み取りに使う）。 */
        private static final String MARKER = "LEAKCHECK_ROLE_7f3a";

        @Test
        @DisplayName("with TRACE, the role APIs leak no actor email or password, and outcomes print only their kind")
        void noSecretsInTheLog(CapturedOutput output) {
            String name = RoleFixtures.uniqueName("漏えい");
            long existing = fixtures.role(name);
            fixtures.setting(existing, PermissionTarget.table("SALES", MARKER), MainPermission.READ);

            int offset = output.getOut().length();
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            List<HttpResponse<String>> responses;
            try {
                HttpResponse<String> created = api.create(admin.token(), RoleFixtures.uniqueName("漏えい 作成"));
                long roleId = ((Number) HttpTestClient.json(created).get("roleId")).longValue();
                responses = List.of(
                        created,
                        api.create(admin.token(), name),
                        api.save(
                                admin.token(),
                                roleId,
                                saveBody("SALES", null, List.of(entry("SALES", null, null, "READ", true, null)))),
                        api.tables(admin.token(), existing, "SALES"),
                        api.clear(
                                admin.token(),
                                existing,
                                HttpTestClient.toJson(Map.of(
                                        "targets", List.of(Map.of("schemaName", "SALES", "tableName", MARKER))))),
                        api.list(admin.token(), ""),
                        api.detail(admin.token(), roleId),
                        api.delete(admin.token(), roleId));
            } finally {
                loggingSystem.setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(responses)
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(201, 409, 204, 200, 204, 200, 200, 204);
            assertThat(logs)
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("ENTER RoleAdminService#savePermissions")
                    .contains("RoleStoreTransactions#inFirst");
            JsonLogRecords.assertContainsNoSecret(
                    logs,
                    admin.email(),
                    RoleActors.PASSWORD,
                    "Done[value",
                    "RoleDetail[roleId=" + Long.MAX_VALUE,
                    "PermissionSetting[roleId=" + existing + ", schemaName");
            assertThat(logs)
                    .as("store と1つ目の結果は種類だけ（値を持つ Done も値を出さない）")
                    .contains("EXIT  RoleStoreTransactions#inFirst(): Done")
                    .contains("EXIT  RoleStoreTransactions#inFirst(): Rejected[NAME_DUPLICATE]")
                    .doesNotContain("Done[value=")
                    .doesNotContain("Found[nodes=[");
            for (HttpResponse<String> response : responses) {
                assertThat(response.body())
                        .doesNotContain("$2a$")
                        .doesNotContainIgnoringCase("passwordHash")
                        .doesNotContainIgnoringCase("tokenHash")
                        .doesNotContainIgnoringCase("nameKey");
            }
            for (var row : jdbc.queryForList("SELECT * FROM audit_events WHERE event_type LIKE 'ROLE_%'")) {
                assertThat(String.valueOf(row.values()))
                        .doesNotContain(admin.email())
                        .doesNotContain("$2a$");
            }
        }

        @Test
        @DisplayName(
                "with TRACE, the assignment list and the user roles leak no email or display name of the users (B5)")
        void noPersonalValuesOfAssignedUsers(CapturedOutput output) {
            String displayName = "漏えい確かめ 太郎" + MARKER;
            RoleActors actors = new RoleActors(userAccountService, revocationService, transactionManager, port);
            Actor member = actors.member(displayName);
            long roleId = fixtures.role(RoleFixtures.uniqueName("漏えい 割り当て"));
            int offset = output.getOut().length();
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            List<HttpResponse<String>> responses;
            try {
                responses = List.of(
                        api.assignUser(admin.token(), roleId, member.userId()),
                        api.assignments(admin.token(), roleId),
                        api.userRoles(admin.token(), member.userId()),
                        api.workRole(member.token()),
                        api.switchWorkRole(member.token(), roleId),
                        api.mySchemas(member.token()),
                        api.unassignUser(admin.token(), roleId, member.userId()));
            } finally {
                loggingSystem.setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(responses)
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(204, 200, 200, 200, 204, 200, 204);
            assertThat(responses.get(1).body()).as("応答には載る（画面に出す値）").contains(member.email());
            assertThat(logs)
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("ENTER RoleAssignmentService#assignments")
                    .contains("EXIT  RoleAssignmentService#assignments(): Found[users=1, groups=0]");
            JsonLogRecords.assertContainsNoSecret(
                    logs, member.email(), displayName, MARKER, admin.email(), RoleActors.PASSWORD);
            for (HttpResponse<String> response : responses) {
                assertThat(response.body()).doesNotContain("$2a$").doesNotContainIgnoringCase("passwordHash");
            }
            for (var row : jdbc.queryForList("SELECT * FROM audit_events WHERE event_type IN"
                    + " ('ROLE_ASSIGNED', 'ROLE_UNASSIGNED', 'WORK_ROLE_SWITCHED')")) {
                assertThat(String.valueOf(row.values()))
                        .doesNotContain(member.email())
                        .doesNotContain(displayName);
            }
        }

        @Test
        @DisplayName(
                "with TRACE on the application and Spring JDBC, the YAML role and target names never reach the log (B6)")
        void noYamlContentInTheLog(CapturedOutput output) {
            String yaml = "version: 1\nroles:\n  " + MARKER + ":\n    schemas:\n      " + MARKER + "_SCHEMA:\n"
                    + "        main: READ\n        tables:\n          T:\n            columns:\n              " + MARKER
                    + "_COLUMN: FULL\n";
            int offset = output.getOut().length();
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            loggingSystem.setLogLevel("org.springframework.jdbc", LogLevel.TRACE);
            List<HttpResponse<String>> responses;
            try {
                HttpResponse<String> checked = api.check(admin.token(), yaml);
                responses = List.of(
                        checked,
                        api.apply(admin.token(), yaml, RoleApi.fingerprintOf(checked)),
                        api.check(admin.token(), yaml.replace("FULL", "wrong")),
                        api.export(admin.token()));
            } finally {
                loggingSystem.setLogLevel(ROOT_LOGGER, null);
                loggingSystem.setLogLevel("org.springframework.jdbc", null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(200, 200, 400, 200);
            assertThat(logs)
                    .as("メソッドの呼び出しの追跡と JDBC の部品のログが有効")
                    .contains("ENTER RoleTransferService#apply")
                    .contains("EXIT  RoleTransferService#check(): Checked[plan=TransferPlan[roles=1");
            JsonLogRecords.assertContainsNoSecret(logs, MARKER, admin.email(), RoleActors.PASSWORD);
            assertThat(responses.get(3).body()).as("書き出しの本文には載る").contains(MARKER);
        }
    }

    /**
     * 同じ名前の作成の重なりによる名前の鍵の一意の制約の違反（もとの {@code RoleUniqueViolationSecretLeakIT}）。H2 の違反の文（鍵の
     * 値を含む）が、応答・アプリのログ・監査の行に出ないことを確かめる。
     *
     * <p>{@code application.yaml} の {@code org.hibernate.orm.jdbc.error: OFF} が消されると落ちる。{@code cherry.mastersmith} を TRACE に
     * して確かめる（group の {@code GroupSecretLeakIT.UniqueViolation} と同じ形。TRACE の出力は既定の INFO で出る行をすべて含み、本体に
     * ログの水準で分かれる経路は無いため、INFO の場合は別に流さない。Hibernate のロガーの水準は変えない）。ロールの名前は個人に関する値
     * として扱わないため、TRACE の引数に名前が出ることは確かめの対象にしない。
     */
    @Nested
    @DisplayName("unique violations")
    class UniqueViolation {

        /** H2 の違反の文の目印。 */
        private static final String[] VIOLATION_MARKERS = {
            "UK_ROLES_NAME_KEY", "Unique index or primary key violation", "could not execute statement"
        };

        private void overlap(CapturedOutput output) throws Exception {
            String name = RoleFixtures.uniqueName("違反 漏えい");
            long before = jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
            int offset = output.getOut().length();
            Gate later = barrier.hold(
                    Point.AFTER_CHECK,
                    RoleOperation.CREATE,
                    RoleFixtures.name(name).key());

            CompletableFuture<HttpResponse<String>> b =
                    CompletableFuture.supplyAsync(() -> api.create(admin.token(), name));
            later.awaitArrival();
            HttpResponse<String> a = api.create(admin.token(), name);
            later.release();
            HttpResponse<String> lost = b.get(TestRoleBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS);

            assertThat(a.statusCode()).isEqualTo(201);
            assertThat(lost.statusCode()).as("違反が起きたことの確かめ").isEqualTo(409);
            String logs = output.getOut().substring(offset) + output.getErr();
            JsonLogRecords.assertContainsNoSecret(logs, VIOLATION_MARKERS);
            for (String marker : VIOLATION_MARKERS) {
                assertThat(lost.body()).doesNotContainIgnoringCase(marker);
            }
            List<Map<String, Object>> rows =
                    jdbc.queryForList("SELECT * FROM audit_events WHERE audit_event_id > ?", before);
            assertThat(rows).isNotEmpty();
            for (Map<String, Object> row : rows) {
                for (String marker : VIOLATION_MARKERS) {
                    assertThat(String.valueOf(row.values())).doesNotContainIgnoringCase(marker);
                }
            }
        }

        @Test
        @DisplayName("with TRACE, an overlapping creation leaks no violation text")
        void traceLevel(CapturedOutput output) throws Exception {
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            int offset = output.getOut().length();

            overlap(output);

            assertThat(output.getOut().substring(offset))
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("ENTER RoleAdminService#create");
        }
    }
}
