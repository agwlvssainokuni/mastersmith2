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

import cherry.mastersmith.audit.testsupport.AuditRows;
import cherry.mastersmith.audit.testsupport.AuditRows.AuditRow;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.common.testsupport.ConnectionHoldRecorder;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Gate;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Point;
import cherry.mastersmith.dsl.service.ActiveDslModelHolder;
import cherry.mastersmith.group.testsupport.GroupFixtures;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.RoleOperation;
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
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * ロールの操作の監査（BR11.1〜BR11.4・BR11.6・BR11.8、契約 C10、NFR5.1・NFR5.6、AC1.1.1・AC1.1.16・AC1.2.5）と、同じ入力の応答・
 * 1つの要求が同時に持つ内部DB の接続の数（{@code scalability-design.md} 2.1・2.2、NFR2.7・NFR2.11、計画の D-9）の結合テスト。B4・B5 の
 * 成功と主な拒否の行の列を監査の表を読んで確かめ、読み取り・木は残らないことを確かめる。接続の見積もりは書き込み（成功・業務の拒否・違反の
 * 読み替え）が 2 本（操作と確定の後の監査）、読み取りが 1 本で、3 本以上は見積もりの誤りとする（{@link ConnectionHoldRecorder}）。
 * 変える操作の入力の誤りが残らないことは、名前は {@code RoleAdminApiIT#nameErrors}、権限の保存は {@code RolePermissionApiIT#inputErrors}、
 * 割り当ての本文は {@code RoleAssignmentApiIT#bodyValidation}、作業ロールの読み取りが残らないことは
 * {@code WorkRoleSwitchApiIT.Audit#sameStoredRole}、存在しないロールへの切り替えは {@code WorkRoleSwitchApiIT#notAssigned}、
 * {@code ROLE_BUSY} は {@code RoleBusyApiIT}、権限の受け渡しは {@code RoleTransferApiIT.Audit} で確かめる。
 *
 * <p>2巡目 段3（テストの見直し）で、同じ入力を応答・監査・接続の数に分けて別のクラスで起こしていた {@code RoleConnectionUsageIT}・
 * {@code RoleConflictAuditIT} と、応答の側のクラスの同じ入力の段（同じ名前への改名・同じ値と DSL に無い対象と DSL が無いときの保存・
 * 割り当て済みの割り当て）を、入力ごとに1つのテストで応答・監査・接続の数を確かめる形にまとめた。待ち合わせの口（{@link TestRoleBarrier}）
 * と接続を貸す部品の包み（{@link ConnectionHoldRecorder}）は、止める点を決めない限り・数えるほかは、何もせずに通す。
 *
 * <p>3巡目 伏せ字で、機能ごとの漏えいのテストを1つにまとめたとき、もとの {@code RoleSecretLeakIT.UniqueViolation}（同じ名前の作成の
 * 重なりの違反の文が、応答・ログ・監査の行に出ないこと）を、同じ重なり（{@link #createViolation}）を起こすこのクラスへ移した
 * （{@link #createViolationLeaksNoViolationText}）。
 */
@AuthApiSpringBootTest
@Import({TestRoleBarrier.Config.class, ConnectionHoldRecorder.Config.class})
class RoleAuditIT {

    /** メソッドの呼び出しの追跡を TRACE にするロガー。 */
    private static final String ROOT_LOGGER = "cherry.mastersmith";

    /** H2 の名前の鍵の一意の制約の違反の文の目印（もとの {@code RoleSecretLeakIT.UniqueViolation} と同じ）。 */
    private static final String[] VIOLATION_MARKERS = {
        "UK_ROLES_NAME_KEY", "Unique index or primary key violation", "could not execute statement"
    };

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

    @Autowired
    UserRepository users;

    @Autowired
    ConnectionHoldRecorder recorder;

    @Autowired
    TestRoleBarrier barrier;

    @Autowired
    LoggingSystem loggingSystem;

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

    private AuditRows rows() {
        return new AuditRows(jdbc);
    }

    private long lastId() {
        AuditRows rows = rows();
        return rows.count() == 0 ? 0 : rows.last().auditEventId();
    }

    private AuditRow onlyRowSince(long id) {
        List<AuditRow> added =
                rows().all().stream().filter(row -> row.auditEventId() > id).toList();
        assertThat(added).hasSize(1);
        return added.getFirst();
    }

    /**
     * 接続の記録を消してから要求を1つ送り、応答を返す（その間に同時に持った接続の数の最大は {@link
     * ConnectionHoldRecorder#maxHeldByOneThread} で読む）。
     */
    private HttpResponse<String> send(Supplier<HttpResponse<String>> call) {
        recorder.reset();
        return call.get();
    }

    private int auditRows(String eventType, String result) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM audit_events WHERE event_type = ? AND result = ?",
                Integer.class,
                eventType,
                result);
        return count == null ? 0 : count;
    }

    @Test
    @DisplayName(
            "each successful operation leaves one SUCCESS row with the actor, the role and the detail and holds at most"
                    + " two connections")
    void successes() {
        String name = RoleFixtures.uniqueName("監査");

        long before = lastId();
        HttpResponse<String> created = send(() -> api.create(admin.token(), name));
        assertThat(created.statusCode()).as(created.body()).isEqualTo(201);
        assertThat(recorder.maxHeldByOneThread()).as("作成").isEqualTo(2);
        long roleId = ((Number) HttpTestClient.json(created).get("roleId")).longValue();
        AuditRow create = onlyRowSince(before);
        assertThat(create.eventType()).isEqualTo("ROLE_CREATED");
        assertThat(create.result()).isEqualTo("SUCCESS");
        assertThat(create.failureReason()).isNull();
        assertThat(create.actorUserId()).isEqualTo(admin.userId());
        assertThat(create.targetRoleId()).isEqualTo(roleId);
        assertThat(create.targetUserId()).isNull();
        assertThat(create.targetGroupId()).isNull();
        assertThat(create.enteredEmail()).isNull();
        assertThat(create.traceId()).isNotBlank();
        assertThat(create.detail()).isEqualTo("{\"name\":\"" + name + "\"}");

        String renamed = RoleFixtures.uniqueName("監査 改名");
        before = lastId();
        assertThat(recorder.held(() -> api.rename(admin.token(), roleId, renamed), 204))
                .as("改名")
                .isEqualTo(2);
        assertThat(onlyRowSince(before).detail())
                .isEqualTo("{\"before\":\"" + name + "\",\"after\":\"" + renamed + "\"}");

        before = lastId();
        assertThat(recorder.held(
                        () -> api.save(
                                admin.token(),
                                roleId,
                                saveBody("SALES", null, List.of(entry("SALES", null, null, "READ", true, null)))),
                        204))
                .as("保存")
                .isEqualTo(2);
        AuditRow save = onlyRowSince(before);
        assertThat(save.eventType()).isEqualTo("ROLE_PERMISSION_CHANGED");
        assertThat(save.detail())
                .isEqualTo("{\"roleName\":\"" + renamed + "\",\"changes\":[{\"target\":{\"schemaName\":\"SALES\","
                        + "\"tableName\":null,\"columnName\":null},\"before\":{\"main\":null,\"create\":null,"
                        + "\"delete\":null},\"after\":{\"main\":\"READ\",\"create\":true,\"delete\":null}}]}");

        fixtures.setting(roleId, PermissionTarget.table("SALES", "GONE"), MainPermission.READ);
        assertThat(recorder.held(
                        () -> api.clear(
                                admin.token(),
                                roleId,
                                HttpTestClient.toJson(Map.of(
                                        "targets", List.of(Map.of("schemaName", "SALES", "tableName", "GONE"))))),
                        204))
                .as("消去")
                .isEqualTo(2);

        before = lastId();
        assertThat(recorder.held(() -> api.delete(admin.token(), roleId), 204))
                .as("削除")
                .isEqualTo(2);
        AuditRow delete = onlyRowSince(before);
        assertThat(delete.eventType()).isEqualTo("ROLE_DELETED");
        assertThat(delete.targetRoleId()).as("削除の後も行は残る").isEqualTo(roleId);
        assertThat(delete.detail()).isEqualTo("{\"name\":\"" + renamed + "\"}");
    }

    @Test
    @DisplayName("each business rejection answers its code, leaves one FAILURE row with its reason and detail and holds"
            + " two connections")
    void rejections() {
        String name = RoleFixtures.uniqueName("拒否");
        long roleId = fixtures.role(name);
        fixtures.setting(roleId, PermissionTarget.schema("SALES"), MainPermission.READ);
        String sameSave = saveBody("SALES", null, List.of(entry("SALES", null, null, "READ", null, null)));
        String goneSave = saveBody("SALES", "GONE", List.of(entry("SALES", "GONE", null, "READ", null, null)));

        record Case(
                Supplier<HttpResponse<String>> call,
                int status,
                String code,
                String type,
                String reason,
                Long role,
                String detail) {}
        List<Case> cases = List.of(
                new Case(
                        () -> api.create(admin.token(), name),
                        409,
                        "ROLE_NAME_DUPLICATE",
                        "ROLE_CREATED",
                        "ROLE_NAME_DUPLICATE",
                        null,
                        "{\"name\":\"" + name + "\"}"),
                new Case(
                        () -> api.rename(admin.token(), roleId, name),
                        409,
                        "ROLE_NO_CHANGE",
                        "ROLE_RENAMED",
                        "NO_CHANGE",
                        roleId,
                        "{\"name\":\"" + name + "\"}"),
                new Case(
                        () -> api.delete(admin.token(), Long.MAX_VALUE),
                        404,
                        "ROLE_NOT_FOUND",
                        "ROLE_DELETED",
                        "ROLE_NOT_FOUND",
                        Long.MAX_VALUE,
                        null),
                new Case(
                        () -> api.save(admin.token(), roleId, sameSave),
                        409,
                        "ROLE_NO_CHANGE",
                        "ROLE_PERMISSION_CHANGED",
                        "NO_CHANGE",
                        roleId,
                        "{\"name\":\"" + name + "\"}"),
                new Case(
                        () -> api.save(admin.token(), roleId, goneSave),
                        409,
                        "PERMISSION_TARGET_NOT_IN_DSL",
                        "ROLE_PERMISSION_CHANGED",
                        "PERMISSION_TARGET_NOT_IN_DSL",
                        roleId,
                        "{\"name\":\"" + name + "\"}"));

        for (Case c : cases) {
            long before = lastId();
            HttpResponse<String> response = send(c.call());
            assertCode(response, c.status(), c.code());
            assertThat(recorder.maxHeldByOneThread()).as(c.reason()).isEqualTo(2);
            AuditRow row = onlyRowSince(before);
            assertThat(row.eventType()).as(c.reason()).isEqualTo(c.type());
            assertThat(row.result()).isEqualTo("FAILURE");
            assertThat(row.failureReason()).isEqualTo(c.reason());
            assertThat(row.actorUserId()).isEqualTo(admin.userId());
            assertThat(row.targetRoleId()).isEqualTo(c.role());
            assertThat(row.detail()).isEqualTo(c.detail());
        }
        RoleDslFixture.remove(holder);
        long before = lastId();
        HttpResponse<String> noDsl = send(() -> api.save(admin.token(), roleId, sameSave));
        assertCode(noDsl, 409, "DSL_NOT_APPLIED");
        assertThat(recorder.maxHeldByOneThread()).as("DSL_NOT_APPLIED").isEqualTo(2);
        assertThat(onlyRowSince(before).failureReason()).isEqualTo("DSL_NOT_APPLIED");
    }

    @Test
    @DisplayName("reads with or without input errors and tree reads hold one connection and leave no audit row")
    void reads() {
        long roleId = fixtures.role(RoleFixtures.uniqueName("記録なし"));
        fixtures.setting(roleId, PermissionTarget.table("SALES", "GONE"), MainPermission.READ);
        long before = lastId();

        assertThat(recorder.held(() -> api.list(admin.token(), ""), 200)).isEqualTo(1);
        api.list(admin.token(), "?page=0");
        assertThat(recorder.held(() -> api.detail(admin.token(), roleId), 200)).isEqualTo(1);
        assertThat(recorder.held(() -> api.detail(admin.token(), Long.MAX_VALUE), 404))
                .isEqualTo(1);
        assertThat(recorder.held(() -> api.schemas(admin.token(), roleId), 200)).isEqualTo(1);
        api.tables(admin.token(), Long.MAX_VALUE, "SALES");
        assertThat(recorder.held(() -> api.columns(admin.token(), roleId, "SALES", "ORDER_LINE"), 200))
                .isEqualTo(1);

        assertThat(rows().all().stream().filter(row -> row.auditEventId() > before))
                .isEmpty();
    }

    @Test
    @DisplayName(
            "assignments, unassignments and a writing switch leave one row each with the targets and the detail and"
                    + " hold two connections, a non-writing switch and the reads hold one and leave no row (B5)")
    void assignmentsAndSwitches() {
        String name = RoleFixtures.uniqueName("割り当ての監査");
        long roleId = fixtures.role(name);
        GroupFixtures groups = new GroupFixtures(users, jdbc);
        Actor member = new RoleActors(userAccountService, revocationService, transactionManager, port).member();
        String groupName = GroupFixtures.uniqueName("割り当ての監査");
        long groupId = groups.group(groupName);

        long before = lastId();
        assertThat(recorder.held(() -> api.assignUser(admin.token(), roleId, member.userId()), 204))
                .isEqualTo(2);
        AuditRow toUser = onlyRowSince(before);
        assertThat(toUser.eventType()).isEqualTo("ROLE_ASSIGNED");
        assertThat(toUser.result()).isEqualTo("SUCCESS");
        assertThat(toUser.actorUserId()).isEqualTo(admin.userId());
        assertThat(toUser.targetRoleId()).isEqualTo(roleId);
        assertThat(toUser.targetUserId()).isEqualTo(member.userId());
        assertThat(toUser.targetGroupId()).isNull();
        assertThat(toUser.detail()).isEqualTo("{\"roleName\":\"" + name + "\",\"groupName\":null}");

        before = lastId();
        assertThat(recorder.held(() -> api.assignGroup(admin.token(), roleId, groupId), 204))
                .isEqualTo(2);
        AuditRow toGroup = onlyRowSince(before);
        assertThat(toGroup.targetGroupId()).isEqualTo(groupId);
        assertThat(toGroup.targetUserId()).isNull();
        assertThat(toGroup.detail()).isEqualTo("{\"roleName\":\"" + name + "\",\"groupName\":\"" + groupName + "\"}");

        before = lastId();
        assertThat(recorder.held(() -> api.switchWorkRole(member.token(), roleId), 204))
                .as("書く切り替え")
                .isEqualTo(2);
        AuditRow switched = onlyRowSince(before);
        assertThat(switched.eventType()).isEqualTo("WORK_ROLE_SWITCHED");
        assertThat(switched.actorUserId()).isEqualTo(member.userId());
        assertThat(switched.targetUserId()).isEqualTo(member.userId());
        assertThat(switched.targetRoleId()).isEqualTo(roleId);
        assertThat(switched.detail())
                .isEqualTo("{\"fromRoleId\":" + roleId + ",\"fromRoleName\":\"" + name + "\",\"toRoleName\":\"" + name
                        + "\",\"storedBeforeRoleId\":null}");
        assertThat(recorder.held(() -> api.switchWorkRole(member.token(), roleId), 204))
                .as("書かない切り替え")
                .isEqualTo(1);

        long readsFrom = lastId();
        assertThat(recorder.held(() -> api.assignments(admin.token(), roleId), 200))
                .isEqualTo(1);
        assertThat(recorder.held(() -> api.userRoles(admin.token(), member.userId()), 200))
                .isEqualTo(1);
        assertThat(recorder.held(() -> api.groupRoles(admin.token(), groupId), 200))
                .isEqualTo(1);
        assertThat(recorder.held(() -> api.workRole(member.token()), 200)).isEqualTo(1);
        assertThat(recorder.held(() -> api.mySchemas(member.token()), 200)).isEqualTo(1);
        assertThat(rows().all().stream().filter(row -> row.auditEventId() > readsFrom))
                .as("割り当ての読み取りは監査に残さない")
                .isEmpty();

        before = lastId();
        assertThat(recorder.held(() -> api.unassignGroup(admin.token(), roleId, groupId), 204))
                .isEqualTo(2);
        AuditRow unassigned = onlyRowSince(before);
        assertThat(unassigned.eventType()).isEqualTo("ROLE_UNASSIGNED");
        assertThat(unassigned.result()).isEqualTo("SUCCESS");
        assertThat(unassigned.targetGroupId()).isEqualTo(groupId);
        assertThat(recorder.held(() -> api.unassignUser(admin.token(), roleId, member.userId()), 204))
                .isEqualTo(2);
    }

    @Test
    @DisplayName("assignment rejections answer their code and leave one FAILURE row, an existing pair holds two (B5)")
    void assignmentRejections() {
        String name = RoleFixtures.uniqueName("割り当ての拒否");
        long roleId = fixtures.role(name);
        Actor member = new RoleActors(userAccountService, revocationService, transactionManager, port).member();
        fixtures.assignUser(roleId, member.userId());

        long before = lastId();
        HttpResponse<String> existing = send(() -> api.assignUser(admin.token(), roleId, member.userId()));
        assertCode(existing, 409, "ROLE_NO_CHANGE");
        assertThat(recorder.maxHeldByOneThread()).as("拒否").isEqualTo(2);
        AuditRow duplicate = onlyRowSince(before);
        assertThat(duplicate.failureReason()).isEqualTo("NO_CHANGE");
        assertThat(duplicate.eventType()).isEqualTo("ROLE_ASSIGNED");

        before = lastId();
        api.assignUser(admin.token(), roleId, Long.MAX_VALUE);
        AuditRow missingUser = onlyRowSince(before);
        assertThat(missingUser.failureReason()).isEqualTo("USER_NOT_FOUND");
        assertThat(missingUser.targetUserId()).isEqualTo(Long.MAX_VALUE);

        before = lastId();
        api.assignGroup(admin.token(), roleId, Long.MAX_VALUE);
        assertThat(onlyRowSince(before).failureReason()).isEqualTo("GROUP_NOT_FOUND");
    }

    @Test
    @DisplayName(
            "#2 a creation that passed the check before the other committed is ROLE_NAME_DUPLICATE with a failure audit"
                    + " and holds at most two connections in the losing request")
    void createViolation() throws Exception {
        String name = RoleFixtures.uniqueName("同名");
        String key = RoleFixtures.name(name).key();
        Gate later = barrier.hold(Point.AFTER_CHECK, RoleOperation.CREATE, key);
        int failuresBefore = auditRows("ROLE_CREATED", "FAILURE");
        recorder.reset();

        CompletableFuture<HttpResponse<String>> b =
                CompletableFuture.supplyAsync(() -> api.create(admin.token(), name), executor);
        later.awaitArrival();
        HttpResponse<String> a = api.create(admin.token(), name);
        assertThat(a.statusCode()).as(a.body()).isEqualTo(201);
        later.release();

        assertCode(b.get(TestRoleBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS), 409, "ROLE_NAME_DUPLICATE");
        assertThat(recorder.maxHeldByOneThread()).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM roles WHERE name_key = ?", Integer.class, key))
                .isEqualTo(1);
        assertThat(auditRows("ROLE_CREATED", "FAILURE")).isEqualTo(failuresBefore + 1);
        assertThat(jdbc.queryForMap(
                        "SELECT failure_reason, target_role_id, detail FROM audit_events WHERE event_type = 'ROLE_CREATED'"
                                + " AND result = 'FAILURE' ORDER BY audit_event_id DESC LIMIT 1"))
                .containsEntry("FAILURE_REASON", "ROLE_NAME_DUPLICATE")
                .containsEntry("TARGET_ROLE_ID", null)
                .containsEntry("DETAIL", "{\"name\":\"" + name + "\"}");
    }

    /**
     * 同じ名前の作成の重なりによる名前の鍵の一意の制約（{@code uk_roles_name_key}）の違反で、H2 の違反の文（鍵の値を含む）が、応答・
     * アプリのログ・監査の行に出ないこと（もとは {@code RoleSecretLeakIT.UniqueViolation#traceLevel}。BR12.3、NFR1.8、
     * {@code security-design.md} 4.1。3巡目 伏せ字で移した）。
     *
     * <p>{@code application.yaml} の {@code org.hibernate.orm.jdbc.error: OFF} が消されると落ちる。重なりは {@link #createViolation} と
     * 同じ待ち合わせの口で作り、{@code cherry.mastersmith} のロガーを重なりの間だけ TRACE にして確かめる（TRACE の出力は既定の INFO で
     * 出る行をすべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない。Hibernate のロガーの水準は変えない）。
     * ロールの名前は個人に関する値として扱わないため、TRACE の引数に名前が出ることは確かめの対象にしない。ログは重なりの前の位置から、
     * 監査の行は重なりの前の番号より後を見る（同じ文脈のほかのテストの行を混ぜない）。
     */
    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName(
            "with TRACE, an overlapping creation leaks no violation text to the response, the log or the audit rows")
    void createViolationLeaksNoViolationText(CapturedOutput output) throws Exception {
        String name = RoleFixtures.uniqueName("違反 漏えい");
        long before = lastId();
        int offset = output.getOut().length();
        loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
        HttpResponse<String> a;
        HttpResponse<String> lost;
        try {
            Gate later = barrier.hold(
                    Point.AFTER_CHECK,
                    RoleOperation.CREATE,
                    RoleFixtures.name(name).key());
            CompletableFuture<HttpResponse<String>> b =
                    CompletableFuture.supplyAsync(() -> api.create(admin.token(), name), executor);
            later.awaitArrival();
            a = api.create(admin.token(), name);
            later.release();
            lost = b.get(TestRoleBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS);
        } finally {
            loggingSystem.setLogLevel(ROOT_LOGGER, null);
        }

        assertThat(a.statusCode()).isEqualTo(201);
        assertThat(lost.statusCode()).as("違反が起きたことの確かめ").isEqualTo(409);
        String logs = output.getOut().substring(offset) + output.getErr();
        assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("ENTER RoleAdminService#create");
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
    @DisplayName("#2 two roles renamed to the same name: the later one is ROLE_NAME_DUPLICATE with a failure audit")
    void renameViolation() throws Exception {
        long first = fixtures.role(RoleFixtures.uniqueName("改名 一"));
        long second = fixtures.role(RoleFixtures.uniqueName("改名 二"));
        String name = RoleFixtures.uniqueName("同じ名前");
        String key = RoleFixtures.name(name).key();
        Gate later = barrier.hold(Point.AFTER_CHECK, RoleOperation.RENAME, key);

        CompletableFuture<HttpResponse<String>> b =
                CompletableFuture.supplyAsync(() -> api.rename(admin.token(), second, name), executor);
        later.awaitArrival();
        assertThat(api.rename(admin.token(), first, name).statusCode()).isEqualTo(204);
        later.release();

        assertCode(b.get(TestRoleBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS), 409, "ROLE_NAME_DUPLICATE");
        assertThat(jdbc.queryForObject("SELECT name FROM roles WHERE role_id = ?", String.class, first))
                .isEqualTo(name);
        assertThat(jdbc.queryForObject("SELECT name FROM roles WHERE role_id = ?", String.class, second))
                .isNotEqualTo(name);
        assertThat(jdbc.queryForObject(
                        "SELECT COUNT(*) FROM audit_events WHERE event_type = 'ROLE_RENAMED' AND result = 'FAILURE'"
                                + " AND failure_reason = 'ROLE_NAME_DUPLICATE' AND target_role_id = ?",
                        Integer.class,
                        second))
                .isEqualTo(1);
    }
}
