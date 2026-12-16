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

import static cherry.mastersmith.common.testsupport.ProblemAssertions.assertCode;
import static cherry.mastersmith.role.testsupport.RoleApi.entry;
import static cherry.mastersmith.role.testsupport.RoleApi.saveBody;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.common.testsupport.ConnectionHoldRecorder;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Gate;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Point;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.dsl.service.ActiveDslModelHolder;
import cherry.mastersmith.group.testsupport.GroupFixtures;
import cherry.mastersmith.role.domain.RoleOperation;
import cherry.mastersmith.role.service.RoleTransferSlot;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.role.testsupport.RoleApi;
import cherry.mastersmith.role.testsupport.RoleDslFixture;
import cherry.mastersmith.role.testsupport.RoleFixtures;
import cherry.mastersmith.role.testsupport.TestRoleBarrier;
import cherry.mastersmith.user.repository.UserRepository;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * 待ちの上限切れ（{@code reliability-design.md} 4.2 の #3・#5、BR8.3・BR8.4・BR11.3・BR12.3、NFR3.3）と、そのログ（{@code
 * observability-design.md} 3節、NFR5.3）・接続の数（{@code scalability-design.md} 2.2）の結合テスト。先の側を放さずに、後の側を H2 の上限
 * （名前の鍵 約 2 秒、ロールの行 3 秒）まで待たせて切らせる。合否は時間ではなく、{@code ROLE_BUSY}・監査の行が無いこと・状態と、応答の
 * {@code traceId} ごとに排他の種類と例外のクラスの名前だけを持つ WARN がちょうど1行あること（名前・例外の文・スタックトレースが無いこと）で
 * 決める。
 *
 * <p>2巡目 段3（テストの見直し）で、同じ待ちの上限切れを別のクラスで起こしてログ・監査・接続の数を分けて確かめていた
 * {@code RoleBusyLogTraceIT}（別の接続が行・名前の鍵を持つ形）と、{@code RoleAuditIT}・{@code RoleConnectionUsageIT} の行を持たれた
 * 削除を、入力ごとに1つのテストにまとめた。行・名前の鍵の上限切れは、持ち方（アプリの要求か別の接続か）によらず、本体の同じ排他・書き込み
 * （{@code RoleStore#lockRole}・{@code #insertRole}）の上限切れの分岐を通る。接続を貸す部品の包み（{@link ConnectionHoldRecorder}）は数える
 * ほかは何もせずに通す。
 */
@AuthApiSpringBootTest
@Import({TestRoleBarrier.Config.class, ConnectionHoldRecorder.Config.class})
@ExtendWith(OutputCaptureExtension.class)
class RoleBusyApiIT {

    /** 排他の失敗の WARN の決まった文（{@code RowLockFailures.WARN_MESSAGE}）。 */
    private static final String LOCK_WARN_MESSAGE = "行の排他を取れませんでした";

    /** WARN に出てよい項目（ログの共通の項目と、排他の種類・例外のクラスの名前）。 */
    private static final Set<String> ALLOWED_KEYS = Set.of(
            "timestamp", "level", "logger", "thread", "message", "traceId", "spanId", "lockKind", "exceptionClass");

    @LocalServerPort
    int port;

    @Value("${spring.datasource.url}")
    String databaseUrl;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    ActiveDslModelHolder holder;

    @Autowired
    TestRoleBarrier barrier;

    @Autowired
    ConnectionHoldRecorder recorder;

    @Autowired
    RoleTransferSlot slot;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    UserRepository users;

    private final ExecutorService executor = Executors.newCachedThreadPool();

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
        executor.shutdownNow();
    }

    private CompletableFuture<HttpResponse<String>> async(Supplier<HttpResponse<String>> call) {
        return CompletableFuture.supplyAsync(call, executor);
    }

    private static HttpResponse<String> result(CompletableFuture<HttpResponse<String>> future) throws Exception {
        return future.get(TestRoleBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS);
    }

    private int auditRows(String eventType, String result) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM audit_events WHERE event_type = ? AND result = ?",
                Integer.class,
                eventType,
                result);
        return count == null ? 0 : count;
    }

    private long lastAuditId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
    }

    /**
     * 捕まえたログのうち、応答の {@code traceId} の排他の WARN がちょうど1行で、排他の種類が期待どおり、例外のクラスの名前があり、項目は
     * 決まったものだけであることを確かめる。
     */
    private static void assertOneLockWarning(String logs, HttpResponse<String> response, String lockKind) {
        String traceId = String.valueOf(HttpTestClient.json(response).get("traceId"));
        List<Map<String, Object>> warnings = JsonLogRecords.parse(logs).stream()
                .filter(record -> LOCK_WARN_MESSAGE.equals(record.get("message")))
                .filter(record -> traceId.equals(record.get("traceId")))
                .toList();
        assertThat(warnings).as("応答の traceId の排他の WARN がちょうど1行").hasSize(1);
        Map<String, Object> warning = warnings.getFirst();
        assertThat(warning)
                .containsEntry("level", "WARN")
                .containsEntry("lockKind", lockKind)
                .containsKey("exceptionClass");
        assertThat(ALLOWED_KEYS).as("WARN の項目").containsAll(warning.keySet());
    }

    @Test
    @DisplayName("#3 a creation waiting for an uncommitted same name key is ROLE_BUSY without audit with exactly one"
            + " ROLE_NAME_KEY warning, the first one wins")
    void nameKeyTimeout(CapturedOutput output) throws Exception {
        String name = RoleFixtures.uniqueName("鍵の待ち");
        String key = RoleFixtures.name(name).key();
        Gate first = barrier.hold(Point.AFTER_WRITE, RoleOperation.CREATE, key);
        int failuresBefore = auditRows("ROLE_CREATED", "FAILURE");
        int offset = output.getOut().length();

        CompletableFuture<HttpResponse<String>> a = async(() -> api.create(admin.token(), name));
        first.awaitArrival();
        HttpResponse<String> b = api.create(admin.token(), name);
        assertThat(a).as("先の側は放すまで終わらない").isNotDone();
        first.release();

        assertCode(b, 409, "ROLE_BUSY");
        assertThat(result(a).statusCode()).isEqualTo(201);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM roles WHERE name_key = ?", Integer.class, key))
                .isEqualTo(1);
        assertThat(auditRows("ROLE_CREATED", "FAILURE")).as("BUSY は監査に残さない").isEqualTo(failuresBefore);
        String logs = output.getOut().substring(offset) + output.getErr();
        assertOneLockWarning(logs, b, "ROLE_NAME_KEY");
        assertThat(logs)
                .doesNotContain(key)
                .doesNotContain("Timeout trying to lock")
                .doesNotContain("Unique index or primary key violation");
    }

    @Test
    @DisplayName(
            "#5 a role row held past the 3 second limit makes a save and a rename ROLE_BUSY without audit, the save"
                    + " with exactly one ROLE_ROW warning")
    void rowLockTimeout(CapturedOutput output) throws Exception {
        String roleName = RoleFixtures.uniqueName("行の待ち");
        long roleId = fixtures.role(roleName);
        Gate holding = barrier.hold(Point.AFTER_LOCK, RoleOperation.DELETE, String.valueOf(roleId));
        int changedBefore =
                auditRows("ROLE_PERMISSION_CHANGED", "FAILURE") + auditRows("ROLE_PERMISSION_CHANGED", "SUCCESS");
        int offset = output.getOut().length();

        CompletableFuture<HttpResponse<String>> delete = async(() -> api.delete(admin.token(), roleId));
        holding.awaitArrival();
        HttpResponse<String> save = api.save(
                admin.token(),
                roleId,
                saveBody("SALES", null, List.of(entry("SALES", null, null, "READ", null, null))));
        HttpResponse<String> rename = api.rename(admin.token(), roleId, RoleFixtures.uniqueName("待ち 改名"));
        assertThat(delete).as("先の側は放すまで終わらない").isNotDone();
        holding.release();

        assertCode(save, 409, "ROLE_BUSY");
        assertCode(rename, 409, "ROLE_BUSY");
        assertThat(result(delete).statusCode()).isEqualTo(204);
        assertThat(auditRows("ROLE_PERMISSION_CHANGED", "FAILURE") + auditRows("ROLE_PERMISSION_CHANGED", "SUCCESS"))
                .isEqualTo(changedBefore);
        assertThat(jdbc.queryForObject(
                        "SELECT COUNT(*) FROM audit_events WHERE event_type = 'ROLE_RENAMED' AND target_role_id = ?",
                        Integer.class,
                        roleId))
                .isZero();
        String logs = output.getOut().substring(offset) + output.getErr();
        assertOneLockWarning(logs, save, "ROLE_ROW");
        assertThat(logs)
                .doesNotContain(roleName)
                .doesNotContain("Timeout trying to lock")
                .doesNotContain("Unique index or primary key violation");
    }

    @Test
    @DisplayName(
            "#5 a role row held past the limit makes an assignment and an unassignment ROLE_BUSY without audit (B5)")
    void assignmentRowLockTimeout() throws Exception {
        long roleId = fixtures.role(RoleFixtures.uniqueName("割り当ての待ち"));
        long userId = new RoleActors(userAccountService, revocationService, transactionManager, port)
                .user("割り当ての待ち 一郎")
                .userId();
        Gate holding = barrier.hold(Point.AFTER_LOCK, RoleOperation.RENAME, String.valueOf(roleId));
        int before = auditRows("ROLE_ASSIGNED", "FAILURE") + auditRows("ROLE_UNASSIGNED", "FAILURE");

        CompletableFuture<HttpResponse<String>> rename =
                async(() -> api.rename(admin.token(), roleId, RoleFixtures.uniqueName("待ち 改名")));
        holding.awaitArrival();
        HttpResponse<String> assign = api.assignUser(admin.token(), roleId, userId);
        HttpResponse<String> unassign = api.unassignUser(admin.token(), roleId, userId);
        assertThat(rename).as("先の側は放すまで終わらない").isNotDone();
        holding.release();

        assertCode(assign, 409, "ROLE_BUSY");
        assertCode(unassign, 409, "ROLE_BUSY");
        assertThat(result(rename).statusCode()).isEqualTo(204);
        assertThat(fixtures.assignmentRows(roleId)).isZero();
        assertThat(auditRows("ROLE_ASSIGNED", "FAILURE") + auditRows("ROLE_UNASSIGNED", "FAILURE"))
                .isEqualTo(before);
    }

    @Test
    @DisplayName("a deletion of a role row held by another connection is ROLE_BUSY, holds one connection and leaves no"
            + " audit row")
    void deleteWhileRowHeld() throws Exception {
        long roleId = fixtures.role(RoleFixtures.uniqueName("記録なし"));
        long before = lastAuditId();

        try (RowLockHolder held =
                RowLockHolder.hold(databaseUrl, "SELECT role_id FROM roles WHERE role_id = ? FOR UPDATE", roleId)) {
            assertThat(held.lockedRows()).isEqualTo(1);
            recorder.reset();
            HttpResponse<String> response = api.delete(admin.token(), roleId);
            assertThat(response.statusCode()).as(response.body()).isEqualTo(409);
            assertThat(recorder.maxHeldByOneThread()).isEqualTo(1);
            assertThat(HttpTestClient.json(response)).containsEntry("code", "ROLE_BUSY");
        }

        assertThat(lastAuditId()).as("BUSY は監査に残さない").isEqualTo(before);
    }

    @Test
    @DisplayName("a check refused at the transfer slot has one warning with its trace id and only the lock kind (R-12)")
    void slotWarning(CapturedOutput output) {
        int offset = output.getOut().length();
        HttpResponse<String> response;
        assertThat(slot.tryAcquire()).isTrue();
        try {
            response = api.check(admin.token(), "version: 1\nroles:\n  LEAKCHECK_ROLE_7f3a: {}\n");
        } finally {
            slot.release();
        }

        assertThat(response.statusCode()).as(response.body()).isEqualTo(409);
        Map<String, Object> body = HttpTestClient.json(response);
        assertThat(body).containsEntry("code", "ROLE_BUSY");
        String logs = output.getOut().substring(offset) + output.getErr();
        List<Map<String, Object>> warnings = JsonLogRecords.parse(logs).stream()
                .filter(record -> "権限の受け渡しの入口を取れませんでした".equals(record.get("message")))
                .filter(record -> String.valueOf(body.get("traceId")).equals(record.get("traceId")))
                .toList();
        assertThat(warnings).hasSize(1);
        assertThat(warnings.getFirst())
                .containsEntry("level", "WARN")
                .containsEntry("lockKind", "ROLE_TRANSFER_SLOT")
                .doesNotContainKey("exceptionClass");
        assertThat(ALLOWED_KEYS).containsAll(warnings.getFirst().keySet());
        assertThat(logs).doesNotContain("LEAKCHECK_ROLE_7f3a");
    }

    @Test
    @DisplayName(
            "a role assignment that waits too long for the group row is GROUP_BUSY with exactly one GROUP_ROW warning"
                    + " carrying its trace id (FR10)")
    void groupBusyOnAssignment(CapturedOutput output) throws Exception {
        long roleId = fixtures.role(RoleFixtures.uniqueName("ログ 割り当て"));
        String groupName = GroupFixtures.uniqueName("ログ グループ");
        long groupId = new GroupFixtures(users, jdbc).group(groupName);

        int offset = output.getOut().length();
        HttpResponse<String> response;
        try (RowLockHolder held =
                RowLockHolder.hold(databaseUrl, "SELECT group_id FROM groups WHERE group_id = ? FOR UPDATE", groupId)) {
            assertThat(held.lockedRows()).isEqualTo(1);
            response = api.assignGroup(admin.token(), roleId, groupId);
        }

        assertThat(response.statusCode()).as(response.body()).isEqualTo(409);
        assertThat(HttpTestClient.json(response)).containsEntry("code", "GROUP_BUSY");
        String logs = output.getOut().substring(offset) + output.getErr();
        assertOneLockWarning(logs, response, "GROUP_ROW");
        assertThat(logs).doesNotContain(groupName).doesNotContain("Timeout trying to lock");
        assertThat(fixtures.assignmentRows(roleId)).isZero();
    }
}
