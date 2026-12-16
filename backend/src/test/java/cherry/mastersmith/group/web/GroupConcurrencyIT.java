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
package cherry.mastersmith.group.web;

import static cherry.mastersmith.common.testsupport.ProblemAssertions.assertCode;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.common.testsupport.CommittableWrite;
import cherry.mastersmith.common.testsupport.ConnectionHoldRecorder;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Gate;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Point;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Signal;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.group.domain.GroupOperation;
import cherry.mastersmith.group.testsupport.GroupApi;
import cherry.mastersmith.group.testsupport.GroupFixtures;
import cherry.mastersmith.group.testsupport.TestGroupBarrier;
import cherry.mastersmith.group.testsupport.TestGroupDeletionGuard;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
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
 * グループの行の排他による同時の重なり（{@code reliability-design.md} 4.2 の #1・#5・#6、BR5.1〜BR5.3、NFR3.1・NFR3.3、AC2.1.5）の
 * 結合テスト。重なりはスレッドの数に頼らず、待ち合わせの口（{@link TestGroupBarrier}）で作る。合否は経過の時間ではなく、状態コードと
 * code・状態・監査の行で決める。
 *
 * <p>#1・#5 では、後の側が排他の待ちに入る前に先の側が放されうる（後の側が {@code beforeLock} を通った後、排他を取りに行く前に先の側が
 * 確定することがある）。どちらの順でも期待（最新の状態での判定）は同じで合否は決定的だが、「後の側が排他の待ちを通った」ことまでは保証
 * しない。待つ経路の確かめは #6（先の側を放さずに行の上限切れまで待たせる）が受け持つ（NFR 設計の読み直しの R-02 の残り）。
 *
 * <p>2巡目 段3（テストの見直し）で、別の接続が行・メンバーの主キーを持ち続ける形の {@code GROUP_BUSY} を、ログ（もとの
 * {@code GroupBusyLogIT}。{@code observability-design.md} 3節、NFR5.3、BR5.2・BR9.3）と接続の数（もとの {@code GroupConnectionUsageIT}。
 * {@code scalability-design.md} 2.2）に分けて別のクラスで起こしていた形をやめ、入力ごとに1つのテストでこのクラスに置いた。応答の
 * {@code traceId} ごとに、排他の種類と例外のクラスの名前だけを持つ WARN がちょうど1行あること、名前・例外の文が無いことを確かめる。接続を
 * 貸す部品の包み（{@link ConnectionHoldRecorder}）は数えるほかは何もせずに通す。
 */
@AuthApiSpringBootTest
@Import({TestGroupBarrier.Config.class, TestGroupDeletionGuard.Config.class, ConnectionHoldRecorder.Config.class})
@ExtendWith(OutputCaptureExtension.class)
class GroupConcurrencyIT {

    /** 排他の失敗の WARN の決まった文（{@code RowLockFailures.WARN_MESSAGE}）。 */
    private static final String LOCK_WARN_MESSAGE = "行の排他を取れませんでした";

    /** WARN に出てよい項目（ログの共通の項目と、排他の種類・例外のクラスの名前）。 */
    private static final Set<String> ALLOWED_KEYS = Set.of(
            "timestamp", "level", "logger", "thread", "message", "traceId", "spanId", "lockKind", "exceptionClass");

    @Value("${spring.datasource.url}")
    String databaseUrl;

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    TestGroupBarrier barrier;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ConnectionHoldRecorder recorder;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    private GroupApi api;

    private RoleActors actors;

    private Actor admin;

    @BeforeEach
    void setUp() {
        api = new GroupApi(port);
        actors = new RoleActors(userAccountService, revocationService, transactionManager, port);
        admin = actors.admin();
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
        return future.get(TestGroupBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS);
    }

    private long group() {
        HttpResponse<String> created = api.create(admin.token(), GroupFixtures.uniqueName("重なり"));
        return ((Number) HttpTestClient.json(created).get("groupId")).longValue();
    }

    private int groupRows(long groupId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM groups WHERE group_id = ?", Integer.class, groupId);
    }

    private int memberRows(long groupId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM group_members WHERE group_id = ?", Integer.class, groupId);
    }

    /**
     * 捕まえたログのうち、応答の {@code traceId} の排他の WARN がちょうど1行で、排他の種類が期待どおり、例外のクラスの名前があり、項目は
     * 決まったものだけであることを確かめる。
     */
    private static void assertOneLockWarning(String logs, HttpResponse<String> response, String lockKind) {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(409);
        Map<String, Object> body = HttpTestClient.json(response);
        assertThat(body).containsEntry("code", "GROUP_BUSY");
        String traceId = String.valueOf(body.get("traceId"));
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

    private int auditRows(String eventType, long groupId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM audit_events WHERE event_type = ? AND target_group_id = ?",
                Integer.class,
                eventType,
                groupId);
    }

    @Test
    @DisplayName("#1 a deletion held after its lock wins: the member addition then finds no group, nothing is left")
    void deleteThenAdd() throws Exception {
        long groupId = group();
        Actor user = actors.user("見本 重なり");
        String key = String.valueOf(groupId);
        Gate deleting = barrier.hold(Point.AFTER_LOCK, GroupOperation.DELETE, key);
        Signal adding = barrier.signal(Point.BEFORE_LOCK, GroupOperation.ADD_MEMBER, key);

        CompletableFuture<HttpResponse<String>> delete = async(() -> api.delete(admin.token(), groupId));
        deleting.awaitArrival();
        CompletableFuture<HttpResponse<String>> add = async(() -> api.addMember(admin.token(), groupId, user.userId()));
        adding.awaitPassed();
        deleting.release();

        assertThat(result(delete).statusCode()).isEqualTo(204);
        assertCode(result(add), 404, "GROUP_NOT_FOUND");
        assertThat(groupRows(groupId)).isZero();
        assertThat(memberRows(groupId)).as("グループが無ければメンバーは 0").isZero();
    }

    @Test
    @DisplayName("#1 a member addition held after its lock wins: the deletion then sees the member and is in use")
    void addThenDelete() throws Exception {
        long groupId = group();
        Actor user = actors.user("見本 重なり");
        String key = String.valueOf(groupId);
        Gate adding = barrier.hold(Point.AFTER_LOCK, GroupOperation.ADD_MEMBER, key);
        Signal deleting = barrier.signal(Point.BEFORE_LOCK, GroupOperation.DELETE, key);

        CompletableFuture<HttpResponse<String>> add = async(() -> api.addMember(admin.token(), groupId, user.userId()));
        adding.awaitArrival();
        CompletableFuture<HttpResponse<String>> delete = async(() -> api.delete(admin.token(), groupId));
        deleting.awaitPassed();
        adding.release();

        assertThat(result(add).statusCode()).isEqualTo(204);
        HttpResponse<String> refused = result(delete);
        assertCode(refused, 409, "GROUP_IN_USE");
        assertThat(HttpTestClient.json(refused)).containsEntry("members", 1);
        assertThat(groupRows(groupId)).as("メンバーが残ればグループは残る").isEqualTo(1);
        assertThat(memberRows(groupId)).isEqualTo(1);
    }

    @Test
    @DisplayName(
            "#5 the same member added twice: the later one sees the committed member and is no change, audited once")
    void sameMemberTwice() throws Exception {
        long groupId = group();
        Actor user = actors.user("見本 二重");
        String memberKey = groupId + ":" + user.userId();
        Gate first = barrier.hold(Point.AFTER_WRITE, GroupOperation.ADD_MEMBER, memberKey);
        Signal second = barrier.signal(Point.BEFORE_LOCK, GroupOperation.ADD_MEMBER, String.valueOf(groupId));

        CompletableFuture<HttpResponse<String>> a = async(() -> api.addMember(admin.token(), groupId, user.userId()));
        first.awaitArrival();
        CompletableFuture<HttpResponse<String>> b = async(() -> api.addMember(admin.token(), groupId, user.userId()));
        second.awaitPassed();
        first.release();

        assertThat(result(a).statusCode()).isEqualTo(204);
        assertCode(result(b), 409, "GROUP_NO_CHANGE");
        assertThat(memberRows(groupId)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                        "SELECT COUNT(*) FROM audit_events WHERE event_type = 'GROUP_MEMBER_ADDED'"
                                + " AND target_group_id = ? AND result = 'FAILURE' AND failure_reason = 'NO_CHANGE'",
                        Integer.class,
                        groupId))
                .isEqualTo(1);
    }

    @Test
    @DisplayName("#6 a group row held past the 3 second limit makes the other operations GROUP_BUSY without audit")
    void rowLockTimeout() throws Exception {
        long groupId = group();
        Actor user = actors.user("見本 待ち");
        String originalName = jdbc.queryForObject("SELECT name FROM groups WHERE group_id = ?", String.class, groupId);
        Gate holding = barrier.hold(Point.AFTER_LOCK, GroupOperation.RENAME, String.valueOf(groupId));
        String renamed = GroupFixtures.uniqueName("待ち 改名");

        CompletableFuture<HttpResponse<String>> rename = async(() -> api.rename(admin.token(), groupId, renamed));
        holding.awaitArrival();
        HttpResponse<String> delete = api.delete(admin.token(), groupId);
        HttpResponse<String> add = api.addMember(admin.token(), groupId, user.userId());
        assertThat(rename).as("先の側は放すまで終わらない").isNotDone();
        holding.release();

        assertCode(delete, 409, "GROUP_BUSY");
        assertCode(add, 409, "GROUP_BUSY");
        assertThat(result(rename).statusCode()).isEqualTo(204);
        assertThat(groupRows(groupId)).isEqualTo(1);
        assertThat(memberRows(groupId)).isZero();
        assertThat(auditRows("GROUP_DELETED", groupId)).as("BUSY は監査に残さない").isZero();
        assertThat(auditRows("GROUP_MEMBER_ADDED", groupId)).isZero();
        assertThat(jdbc.queryForObject("SELECT name FROM groups WHERE group_id = ?", String.class, groupId))
                .isEqualTo(renamed)
                .isNotEqualTo(originalName);
    }

    @Test
    @DisplayName("a deletion of a group row held by another connection is GROUP_BUSY with exactly one GROUP_ROW warning"
            + " carrying its trace id and holds one connection")
    void deleteWhileRowHeld(CapturedOutput output) throws Exception {
        String rowName = GroupFixtures.uniqueName("ログ 行");
        HttpResponse<String> created = api.create(admin.token(), rowName);
        long rowGroup = ((Number) HttpTestClient.json(created).get("groupId")).longValue();

        int offset = output.getOut().length();
        HttpResponse<String> response;
        try (RowLockHolder held = RowLockHolder.hold(
                databaseUrl, "SELECT group_id FROM groups WHERE group_id = ? FOR UPDATE", rowGroup)) {
            assertThat(held.lockedRows()).isEqualTo(1);
            recorder.reset();
            response = api.delete(admin.token(), rowGroup);
            assertThat(response.statusCode()).as(response.body()).isEqualTo(409);
            assertThat(recorder.maxHeldByOneThread()).isEqualTo(1);
        }

        String logs = output.getOut().substring(offset) + output.getErr();
        assertOneLockWarning(logs, response, "GROUP_ROW");
        assertThat(logs)
                .doesNotContain(rowName)
                .doesNotContain("Timeout trying to lock")
                .doesNotContain("Unique index or primary key violation");
    }

    @Test
    @DisplayName("a member addition waiting on an uncommitted same member key is GROUP_BUSY with exactly one"
            + " GROUP_MEMBER_KEY warning carrying its trace id")
    void memberKeyTimeout(CapturedOutput output) throws Exception {
        long memberGroup = group();
        Actor user = actors.user("見本 ログ");
        OffsetDateTime now = OffsetDateTime.parse("2026-10-08T00:00:00Z");

        int offset = output.getOut().length();
        HttpResponse<String> response;
        try (CommittableWrite held = CommittableWrite.hold(
                databaseUrl,
                "INSERT INTO group_members (group_id, user_id, added_at) VALUES (?, ?, ?)",
                memberGroup,
                user.userId(),
                now)) {
            response = api.addMember(admin.token(), memberGroup, user.userId());
        }

        String logs = output.getOut().substring(offset) + output.getErr();
        assertOneLockWarning(logs, response, "GROUP_MEMBER_KEY");
        assertThat(logs)
                .doesNotContain("Timeout trying to lock")
                .doesNotContain("Unique index or primary key violation");
    }
}
