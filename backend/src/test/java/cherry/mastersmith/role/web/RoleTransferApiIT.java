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

import static cherry.mastersmith.common.testsupport.HttpTestClient.json;
import static cherry.mastersmith.common.testsupport.ProblemAssertions.assertCode;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.common.testsupport.ConnectionHoldRecorder;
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
import cherry.mastersmith.role.transfer.TransferFingerprint;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import tools.jackson.databind.json.JsonMapper;

/**
 * 権限の YAML の受け渡しの3つの口（契約 C7 と FS の 8節の差、FS の 2.13〜2.15、BR9.2・BR9.6〜BR9.15、AC3.1.1〜AC3.1.6・AC3.1.10・
 * AC3.1.14〜AC3.1.17）の結合テスト。書き出しの形と添付、確かめの応答の形、適用の成功と業務の拒否、本文の型の 415、指紋のヘッダーの 400、
 * DSL が無いときの扱いを確かめる。適用の監査は組 {@link Audit}。
 *
 * <p>段4（テストの見直し）で、同じ準備（ロールの API・行の手伝い・管理者・見本の DSL）で Spring のテストの文脈をそれぞれ起こしていた
 * {@code RoleTransferAuditIT} を、組 {@link Audit}（{@link Nested}）としてまとめた。文脈は1つで、待ち合わせの口（{@link TestRoleBarrier}）を
 * 取り込む（もとの {@code RoleTransferAuditIT} は取り込んでいなかった。待ち合わせの口は、止める点を決めない限り何もせずに通す）。テストの数と
 * 確かめはもとのまま。
 *
 * <p>2巡目 段3（テストの見直し）で、同じ入力の接続の数（もとの {@code RoleConnectionUsageIT#transfer}。{@code scalability-design.md}
 * 2.1・2.2、計画の D-9）を組 {@link Audit} の同じテストへ移した。接続を貸す部品の包み（{@link ConnectionHoldRecorder}）は数えるほかは何も
 * せずに通す。
 */
@AuthApiSpringBootTest
@Import({TestRoleBarrier.Config.class, ConnectionHoldRecorder.Config.class})
class RoleTransferApiIT {

    @Autowired
    TestRoleBarrier barrier;

    @Autowired
    ConnectionHoldRecorder recorder;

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
    }

    private static String yaml(String name, String schemaBody) {
        return "version: 1\nroles:\n  \"" + name + "\":\n    schemas:\n" + schemaBody;
    }

    private String fingerprint(String yaml) {
        HttpResponse<String> checked = api.check(admin.token(), yaml);
        assertThat(checked.statusCode()).as(checked.body()).isEqualTo(200);
        return RoleApi.fingerprintOf(checked);
    }

    private long roleIdOf(String name) {
        return jdbc.queryForObject("SELECT role_id FROM roles WHERE name = ?", Long.class, name);
    }

    @Test
    @DisplayName("the export is a YAML attachment with every role and is written even without an applied DSL")
    void export() {
        String name = RoleFixtures.uniqueName("書き出し");
        long roleId = fixtures.role(name);
        fixtures.setting(roleId, PermissionTarget.table("SALES", "ORDER_LINE"), MainPermission.FULL);
        RoleDslFixture.remove(holder);

        HttpResponse<String> response = api.export(admin.token());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type"))
                .hasValueSatisfying(type -> assertThat(type).startsWith("application/yaml"));
        assertThat(response.headers().firstValue("Content-Disposition"))
                .hasValue("attachment; filename=\"role-permissions.yaml\"");
        assertThat(response.headers().firstValue("X-Role-Transfer-Exceeds-Import-Limit"))
                .isEmpty();
        assertThat(response.body())
                .startsWith("version: 1\nroles:\n")
                .contains("  " + name + ":\n    schemas:\n      SALES:\n        tables:\n          ORDER_LINE:\n"
                        + "            main: FULL\n");
    }

    @Test
    @DisplayName(
            "a check returns the plan with role ids, changes and the DSL flag, and an apply creates and replaces roles")
    void checkAndApply() {
        String replaced = RoleFixtures.uniqueName("置き換え");
        long replacedId = fixtures.role(replaced);
        fixtures.setting(replacedId, PermissionTarget.schema("HR"), MainPermission.READ);
        String created = RoleFixtures.uniqueName("作る");
        String body = "version: 1\nroles:\n  \"" + replaced.toUpperCase(Locale.ROOT) + "\":\n    schemas:\n"
                + "      SALES: {main: FULL, create: true}\n      GONE: {main: READ}\n"
                + "  \"" + created + "\":\n    schemas:\n      HR: {main: READ}\n";

        HttpResponse<String> checked = api.check(admin.token(), body);

        assertThat(checked.statusCode()).as(checked.body()).isEqualTo(200);
        Map<String, Object> plan = json(checked);
        assertThat((String) plan.get("fingerprint")).matches("[0-9a-f]{64}");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> roles = (List<Map<String, Object>>) plan.get("roles");
        Map<String, Object> replace = roles.stream()
                .filter(role -> "REPLACE".equals(role.get("action")))
                .findFirst()
                .orElseThrow();
        assertThat(replace)
                .containsEntry("name", replaced)
                .containsEntry("roleId", (int) replacedId)
                .containsEntry("added", 2)
                .containsEntry("cleared", 1)
                .containsEntry("notInDsl", 1);
        assertThat(roles)
                .anySatisfy(role -> assertThat(role)
                        .containsEntry("action", "CREATE")
                        .containsEntry("roleId", null)
                        .containsEntry("name", created));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> changes = (List<Map<String, Object>>) replace.get("changes");
        assertThat(changes).anySatisfy(change -> {
            assertThat(change).containsEntry("reason", "ADDED").containsEntry("inCurrentDsl", false);
            Map<String, Object> target = new java.util.HashMap<>();
            target.put("schemaName", "GONE");
            target.put("tableName", null);
            target.put("columnName", null);
            assertThat(change.get("target")).isEqualTo(target);
            assertThat(((Map<?, ?>) change.get("before")).get("main")).isNull();
            assertThat(((Map<?, ?>) change.get("after")).get("main")).isEqualTo("READ");
        });
        assertThat(roleIdOf(replaced)).as("確かめは何も書かない").isEqualTo(replacedId);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM roles WHERE name = ?", Integer.class, created))
                .isZero();

        HttpResponse<String> applied = api.apply(admin.token(), body, (String) plan.get("fingerprint"));

        assertThat(applied.statusCode()).as(applied.body()).isEqualTo(200);
        assertThat(json(applied)).isEqualTo(Map.of("created", 1, "replaced", 1));
        assertThat(jdbc.queryForList(
                        "SELECT schema_name FROM permission_settings WHERE role_id = ? ORDER BY schema_name",
                        String.class,
                        replacedId))
                .containsExactly("GONE", "SALES");
        assertThat(jdbc.queryForObject("SELECT name FROM roles WHERE role_id = ?", String.class, replacedId))
                .as("置き換えでは名前を変えない")
                .isEqualTo(replaced);
        assertThat(fixtures.settingRows(roleIdOf(created))).isEqualTo(1);
    }

    @Test
    @DisplayName("a body other than application/yaml is 415 for the check and the apply")
    void unsupportedMediaType() {
        byte[] body = "version: 1\nroles: {}\n".getBytes(StandardCharsets.UTF_8);

        HttpResponse<String> check = api.sendYaml("/api/admin/role-transfer/check", admin.token(), body, "text/plain");
        HttpResponse<String> apply = api.sendYaml(
                "/api/admin/role-transfer/apply",
                admin.token(),
                body,
                "application/json",
                "X-Role-Transfer-Fingerprint",
                "a".repeat(64));

        assertCode(check, 415, "UNSUPPORTED_MEDIA_TYPE");
        assertCode(apply, 415, "UNSUPPORTED_MEDIA_TYPE");
    }

    @Test
    @DisplayName(
            "a missing or malformed fingerprint header is 400 with the header in fieldErrors and nothing is audited")
    void fingerprintHeader() {
        String body = yaml(RoleFixtures.uniqueName("指紋"), "      SALES: {main: READ}\n");
        int before = transferAuditRows();

        HttpResponse<String> missing = api.apply(admin.token(), body, null);
        HttpResponse<String> upper = api.apply(admin.token(), body, "A".repeat(64));
        HttpResponse<String> shortOne = api.apply(admin.token(), body, "a".repeat(63));

        assertCode(missing, 400, "VALIDATION_FAILED");
        assertThat(json(missing).get("fieldErrors"))
                .isEqualTo(List.of(Map.of("field", "X-Role-Transfer-Fingerprint", "reason", "REQUIRED")));
        assertCode(upper, 400, "VALIDATION_FAILED");
        assertThat(json(upper).get("fieldErrors"))
                .isEqualTo(List.of(Map.of("field", "X-Role-Transfer-Fingerprint", "reason", "INVALID_VALUE")));
        assertCode(shortOne, 400, "VALIDATION_FAILED");
        assertThat(transferAuditRows()).isEqualTo(before);
    }

    @Test
    @DisplayName("an apply that changes nothing is ROLE_NO_CHANGE and a stale fingerprint is ROLE_TRANSFER_STALE")
    void noChangeAndStale() {
        String name = RoleFixtures.uniqueName("変わらない");
        long roleId = fixtures.role(name);
        fixtures.setting(roleId, PermissionTarget.schema("SALES"), MainPermission.READ);
        String same = yaml(name, "      SALES: {main: READ}\n");
        String changed = yaml(name, "      SALES: {main: FULL}\n");

        assertCode(api.apply(admin.token(), same, fingerprint(same)), 409, "ROLE_NO_CHANGE");
        String fingerprint = fingerprint(changed);
        fixtures.setting(roleId, PermissionTarget.schema("HR"), MainPermission.READ);
        assertCode(api.apply(admin.token(), changed, fingerprint), 409, "ROLE_TRANSFER_STALE");
    }

    @Test
    @DisplayName("without an applied DSL the check and the apply are DSL_NOT_APPLIED")
    void dslAbsent() {
        String body = yaml(RoleFixtures.uniqueName("DSL なし"), "      SALES: {main: READ}\n");
        String fingerprint = fingerprint(body);
        RoleDslFixture.remove(holder);

        assertCode(api.check(admin.token(), body), 409, "DSL_NOT_APPLIED");
        assertCode(api.apply(admin.token(), body, fingerprint), 409, "DSL_NOT_APPLIED");
    }

    @Test
    @DisplayName("a role of the same name held uncommitted by another create makes the apply wait and end as ROLE_BUSY")
    void sameNameRaceIsBusy() throws Exception {
        String name = RoleFixtures.uniqueName("重なり");
        String body = yaml(name, "      SALES: {main: READ}\n");
        String fingerprint = fingerprint(body);
        Gate gate = barrier.hold(
                Point.AFTER_WRITE, RoleOperation.CREATE, RoleFixtures.name(name).key());
        CompletableFuture<HttpResponse<String>> create =
                CompletableFuture.supplyAsync(() -> api.create(admin.token(), name));
        gate.awaitArrival();

        HttpResponse<String> applied;
        try {
            applied = api.apply(admin.token(), body, fingerprint);
        } finally {
            gate.release();
        }

        assertCode(applied, 409, "ROLE_BUSY");
        assertThat(create.get(TestRoleBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS)
                        .statusCode())
                .isEqualTo(201);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM roles WHERE name = ?", Integer.class, name))
                .isEqualTo(1);
    }

    private int transferAuditRows() {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM audit_events WHERE event_type = 'ROLE_TRANSFER_APPLIED'", Integer.class);
    }

    /**
     * 権限の YAML の適用の監査（もとの {@code RoleTransferAuditIT}。BR11.4・BR11.5・BR11.7・BR11.3、NFR5.1・NFR5.5・NFR5.6、AC1.1.16・
     * AC3.1.9）。適用は1回を1行にし、対象の列を空にして detail にファイルの SHA-256・指紋・ロールごとの要約を書く。確かめと書き出しは行を
     * 増やさない。ロールが多く detail が上限を超えるときは要約に切り替わる。同じ入力の接続の数（適用・業務の拒否は 2 本、確かめと書き出しは
     * 1 本）も同じテストで確かめる。
     */
    @Nested
    @DisplayName("audit")
    class Audit {

        private List<Map<String, Object>> transferRows() {
            return jdbc.queryForList(
                    "SELECT * FROM audit_events WHERE event_type = 'ROLE_TRANSFER_APPLIED' ORDER BY audit_event_id");
        }

        @SuppressWarnings("unchecked")
        private static Map<String, Object> detail(Map<String, Object> row) {
            return JsonMapper.shared().readValue((String) row.get("DETAIL"), Map.class);
        }

        @Test
        @DisplayName(
                "one apply is one row with the actor, empty targets and the file hash, fingerprint and per role counts,"
                        + " holding two connections while a check and an export hold one")
        void applyRow() {
            String name = RoleFixtures.uniqueName("監査");
            long roleId = fixtures.role(name);
            fixtures.setting(roleId, PermissionTarget.schema("HR"), MainPermission.READ);
            String yaml = "version: 1\nroles:\n  \"" + name
                    + "\":\n    schemas:\n      SALES: {main: READ}\n      GONE: {main: FULL}\n";
            int before = transferRows().size();

            recorder.reset();
            HttpResponse<String> checked = api.check(admin.token(), yaml);
            assertThat(checked.statusCode()).as(checked.body()).isEqualTo(200);
            assertThat(recorder.maxHeldByOneThread()).as("確かめ").isEqualTo(1);
            assertThat(recorder.held(() -> api.export(admin.token()), 200))
                    .as("書き出し")
                    .isEqualTo(1);
            assertThat(transferRows()).as("確かめと書き出しは監査に残さない").hasSize(before);
            String fingerprint = RoleApi.fingerprintOf(checked);
            assertThat(recorder.held(() -> api.apply(admin.token(), yaml, fingerprint), 200))
                    .as("適用")
                    .isEqualTo(2);

            List<Map<String, Object>> rows = transferRows();
            assertThat(rows).hasSize(before + 1);
            Map<String, Object> row = rows.getLast();
            assertThat(row.get("RESULT")).isEqualTo("SUCCESS");
            assertThat(((Number) row.get("ACTOR_USER_ID")).longValue()).isEqualTo(admin.userId());
            assertThat(row.get("TARGET_ROLE_ID")).isNull();
            assertThat(row.get("TARGET_USER_ID")).isNull();
            assertThat(row.get("TARGET_GROUP_ID")).isNull();
            assertThat(row.get("TRACE_ID")).isNotNull();
            Map<String, Object> detail = detail(row);
            assertThat(detail)
                    .containsEntry("fileSha256", TransferFingerprint.sha256Hex(yaml.getBytes(StandardCharsets.UTF_8)))
                    .containsEntry("fingerprint", fingerprint);
            assertThat(detail.get("roles"))
                    .isEqualTo(List.of(Map.of(
                            "name", name,
                            "roleId", (int) roleId,
                            "action", "REPLACE",
                            "added", 2,
                            "changed", 0,
                            "cleared", 1,
                            "notInDsl", 1)));
        }

        @Test
        @DisplayName("a stale apply is one FAILURE row with the requested fingerprint and an empty target and holds two"
                + " connections")
        void staleRow() {
            String name = RoleFixtures.uniqueName("監査 古い");
            String yaml = "version: 1\nroles:\n  \"" + name + "\":\n    schemas:\n      SALES: {main: READ}\n";
            String requested = "e".repeat(64);

            assertThat(recorder.held(() -> api.apply(admin.token(), yaml, requested), 409))
                    .as("業務の拒否（2つ目のトランザクションで失敗の監査）")
                    .isEqualTo(2);

            Map<String, Object> row = transferRows().getLast();
            assertThat(row.get("RESULT")).isEqualTo("FAILURE");
            assertThat(row.get("FAILURE_REASON")).isEqualTo("ROLE_TRANSFER_STALE");
            assertThat(row.get("TARGET_ROLE_ID")).isNull();
            assertThat(detail(row)).containsEntry("fingerprint", requested);
        }

        @Test
        @DisplayName("a detail over 16,384 characters is a summary of the role count and at most 50 first roles")
        void summary() {
            String yaml = "version: 1\nroles:\n"
                    + IntStream.range(0, 300)
                            .mapToObj(i -> "  \"" + RoleFixtures.uniqueName("監査 要約 " + "x".repeat(20)) + "\": {}\n")
                            .collect(Collectors.joining());
            String fingerprint = RoleApi.fingerprintOf(api.check(admin.token(), yaml));

            assertThat(api.apply(admin.token(), yaml, fingerprint).statusCode()).isEqualTo(200);

            Map<String, Object> row = transferRows().getLast();
            assertThat(((String) row.get("DETAIL")).length()).isLessThanOrEqualTo(16_384);
            Map<String, Object> detail = detail(row);
            assertThat(detail).containsEntry("roleCount", 300).doesNotContainKey("roles");
            assertThat((List<?>) detail.get("firstRoles")).hasSize(50);
        }
    }
}
