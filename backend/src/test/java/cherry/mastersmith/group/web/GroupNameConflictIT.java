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
import cherry.mastersmith.common.testsupport.ConnectionHoldRecorder;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Gate;
import cherry.mastersmith.common.testsupport.OperationGateBarrier.Point;
import cherry.mastersmith.group.domain.GroupOperation;
import cherry.mastersmith.group.testsupport.GroupApi;
import cherry.mastersmith.group.testsupport.GroupFixtures;
import cherry.mastersmith.group.testsupport.TestGroupBarrier;
import cherry.mastersmith.group.testsupport.TestGroupDeletionGuard;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Locale;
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
 * 同じ名前の同時の作成と、同じ名前への同時の変更（{@code reliability-design.md} 4.2 の #2〜#4、捨ての試しの T1・T2・T5、BR1.4・
 * BR5.2・BR5.5・BR5.7・BR8.2・BR8.3、NFR3.1・NFR3.3・NFR3.4）の結合テスト。
 *
 * <p>違反は先の側を確定させてから後の側を書かせる「待たない違反」（後の側は書く前の判定の後で止める。{@link #violation}）、上限切れは
 * 先の側を書いた後の未確定のまま放さずに、後の側を名前の鍵の待ちの H2 の上限（約 2 秒）で切らせる形（{@link #keyTimeout}）で作る。
 * 合否は経過の時間に頼らず、409 と code・状態が変わらないこと（このクラスの直下）と、監査の行（{@link Audit}）で決める。
 *
 * <p>段4（テストの見直し）で、同じ文脈と同じ準備で同じ重なりを起こしていた {@code GroupConflictAuditIT} を、組 {@link Audit}（{@link
 * Nested}）としてまとめ、重なりの起こし方を2つの補助に寄せた。テストの数と確かめはもとのまま。
 *
 * <p>2巡目 段3（テストの見直し）で、同じ重なりを別のクラスで起こして接続の数・ログを分けて確かめていた {@code GroupConnectionUsageIT#violation}
 * （違反で負けた側の接続の数）と {@code GroupBusyLogIT#oneWarningPerBusy} の名前の鍵の段（別の接続の未確定の挿入を待つ上限切れの WARN）を、
 * 組 {@link Audit} の同じ入力のテストへ移した。名前の鍵の上限切れは、持ち方（アプリの要求か別の接続か）によらず、本体の同じ書き込み
 * （{@code GroupStore#insertGroup}）の上限切れの分岐を通る。接続を貸す部品の包み（{@link ConnectionHoldRecorder}）は数えるほかは何もせずに
 * 通す。
 *
 * <p>3巡目 伏せ字で、機能ごとの漏えいのテストを1つにまとめたとき、もとの {@code GroupSecretLeakIT.UniqueViolation}（同じ名前の作成の
 * 重なりの違反の文が、応答・ログ・監査の行に出ないこと）を、同じ重なり（{@link #violation}）を起こすこのクラスへ移した
 * （{@link #createViolationLeaksNoViolationText}）。
 */
@AuthApiSpringBootTest
@Import({TestGroupBarrier.Config.class, TestGroupDeletionGuard.Config.class, ConnectionHoldRecorder.Config.class})
@ExtendWith(OutputCaptureExtension.class)
class GroupNameConflictIT {

    /** 排他の失敗の WARN の決まった文（{@code RowLockFailures.WARN_MESSAGE}）。 */
    private static final String LOCK_WARN_MESSAGE = "行の排他を取れませんでした";

    /** WARN に出てよい項目（ログの共通の項目と、排他の種類・例外のクラスの名前）。 */
    private static final Set<String> ALLOWED_KEYS = Set.of(
            "timestamp", "level", "logger", "thread", "message", "traceId", "spanId", "lockKind", "exceptionClass");

    /** メソッドの呼び出しの追跡を TRACE にするロガー。 */
    private static final String ROOT_LOGGER = "cherry.mastersmith";

    /** H2 の名前の鍵の一意の制約の違反の文の目印（もとの {@code GroupSecretLeakIT.UniqueViolation} と同じ）。 */
    private static final String[] VIOLATION_MARKERS = {
        "UK_GROUPS_NAME_KEY", "Unique index or primary key violation", "could not execute statement"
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
    TestGroupBarrier barrier;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ConnectionHoldRecorder recorder;

    @Autowired
    LoggingSystem loggingSystem;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    private GroupApi api;

    private Actor admin;

    @BeforeEach
    void setUp() {
        api = new GroupApi(port);
        admin = new RoleActors(userAccountService, revocationService, transactionManager, port).admin();
    }

    @AfterEach
    void tearDown() {
        barrier.reset();
        executor.shutdownNow();
    }

    private static HttpResponse<String> result(CompletableFuture<HttpResponse<String>> future) throws Exception {
        return future.get(TestGroupBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS);
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private int groupsWithKey(String name) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM groups WHERE name_key = ?", Integer.class, key(name));
    }

    private String nameOf(long groupId) {
        return jdbc.queryForObject("SELECT name FROM groups WHERE group_id = ?", String.class, groupId);
    }

    private long group(String name) {
        HttpResponse<String> created = api.create(admin.token(), name);
        return ((Number) HttpTestClient.json(created).get("groupId")).longValue();
    }

    private long lastAuditId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
    }

    /**
     * 待たない違反（#2・#4）の結果。
     *
     * @param earlier 先に確定させた側の応答
     * @param later 書く前の判定の後で止めた側の応答
     * @param auditBefore 重なりを起こす前の監査の行の番号の最大
     */
    private record Race(HttpResponse<String> earlier, HttpResponse<String> later, long auditBefore) {}

    /**
     * 後の側を書く前の判定の後（{@code AFTER_CHECK}）で止め、その間に先の側を確定させてから後の側を放す。
     *
     * @param operation 止める操作
     * @param name 重なる名前（鍵は小文字にした名前）
     * @param later 止める側の要求（別のスレッドで送る）
     * @param earlier 先に確定させる側の要求
     * @return 結果
     */
    private Race violation(
            GroupOperation operation,
            String name,
            Supplier<HttpResponse<String>> later,
            Supplier<HttpResponse<String>> earlier)
            throws Exception {
        Gate gate = barrier.hold(Point.AFTER_CHECK, operation, key(name));
        long before = lastAuditId();
        CompletableFuture<HttpResponse<String>> b = CompletableFuture.supplyAsync(later, executor);
        gate.awaitArrival();
        HttpResponse<String> a = earlier.get();
        gate.release();
        return new Race(a, result(b), before);
    }

    /**
     * 名前の鍵の待ちの上限切れ（#3・#4）の結果。
     *
     * @param busy 待って上限で切れた側の応答
     * @param firstDoneWhileHeld 上限で切れた時点で、先の側の要求が終わっていたか
     * @param auditAfterBusy 上限で切れた時点（先の側を放す前）の監査の行の番号の最大
     * @param first 先の側の応答（放した後）
     * @param auditBefore 重なりを起こす前の監査の行の番号の最大
     */
    private record Timeout(
            HttpResponse<String> busy,
            boolean firstDoneWhileHeld,
            long auditAfterBusy,
            HttpResponse<String> first,
            long auditBefore) {}

    /**
     * 先の側を書いた後（{@code AFTER_WRITE}）で未確定のまま止め、その間に後の側を名前の鍵の待ちの上限で切らせてから先の側を放す。
     *
     * @param operation 止める操作
     * @param name 重なる名前（鍵は小文字にした名前）
     * @param first 止める先の側の要求（別のスレッドで送る）
     * @param second 待たされる後の側の要求
     * @return 結果
     */
    private Timeout keyTimeout(
            GroupOperation operation,
            String name,
            Supplier<HttpResponse<String>> first,
            Supplier<HttpResponse<String>> second)
            throws Exception {
        Gate gate = barrier.hold(Point.AFTER_WRITE, operation, key(name));
        long before = lastAuditId();
        CompletableFuture<HttpResponse<String>> a = CompletableFuture.supplyAsync(first, executor);
        gate.awaitArrival();
        HttpResponse<String> busy = second.get();
        boolean firstDone = a.isDone();
        long afterBusy = lastAuditId();
        gate.release();
        return new Timeout(busy, firstDone, afterBusy, result(a), before);
    }

    @Test
    @DisplayName(
            "#2 a creation that checked before the other committed hits the unique violation: 409 duplicate, one group")
    void createViolationWithoutWaiting() throws Exception {
        String name = GroupFixtures.uniqueName("Sales");

        Race race = violation(
                GroupOperation.CREATE,
                name,
                () -> api.create(admin.token(), name.toUpperCase(Locale.ROOT)),
                () -> api.create(admin.token(), name));

        assertThat(race.earlier().statusCode()).isEqualTo(201);
        assertCode(race.later(), 409, "GROUP_NAME_DUPLICATE");
        assertThat(groupsWithKey(name)).isEqualTo(1);
    }

    /**
     * 同じ名前の作成の重なりによる名前の鍵の一意の制約（{@code uk_groups_name_key}）の違反で、H2 の違反の文（鍵の値を含む）が、応答・
     * アプリのログ・監査の行に出ないこと（もとは {@code GroupSecretLeakIT.UniqueViolation#traceLevel}。BR9.3、NFR1.8、捨ての試しの T6、
     * {@code security-design.md} 4.1。3巡目 伏せ字で移した）。
     *
     * <p>本番の {@code application.yaml} の {@code org.hibernate.orm.jdbc.error: OFF} が消されると、Hibernate が違反の文を WARN で
     * 出して落ちる（NFR 設計の読み直しの R-09 の守り）。重なりは待ち合わせの口で確実に作り（{@link #violation}。
     * {@code reliability-design.md} 4.2 の #2）、{@code cherry.mastersmith} のロガーを重なりの間だけ TRACE にして確かめる（TRACE の
     * 出力は既定の INFO で出る行をすべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない。Hibernate のロガーの
     * 水準は変えない）。グループの名前は個人に関する値として扱わないため、TRACE の引数に名前が出ることは確かめの対象にしない。ログは重なりの
     * 前の位置から、監査の行は重なりの前の番号より後を見る（同じ文脈のほかのテストの行を混ぜない）。
     */
    @Test
    @DisplayName(
            "with TRACE, an overlapping creation leaks no violation text to the response, the log or the audit rows")
    void createViolationLeaksNoViolationText(CapturedOutput output) throws Exception {
        String name = GroupFixtures.uniqueName("違反 漏えい");
        int offset = output.getOut().length();
        loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
        Race race;
        try {
            race = violation(
                    GroupOperation.CREATE,
                    name,
                    () -> api.create(admin.token(), name),
                    () -> api.create(admin.token(), name));
        } finally {
            loggingSystem.setLogLevel(ROOT_LOGGER, null);
        }

        assertThat(race.earlier().statusCode()).isEqualTo(201);
        HttpResponse<String> lost = race.later();
        assertThat(lost.statusCode()).as("違反が起きたことの確かめ").isEqualTo(409);
        String logs = output.getOut().substring(offset) + output.getErr();
        assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("ENTER GroupAdminService#create");
        JsonLogRecords.assertContainsNoSecret(logs, VIOLATION_MARKERS);
        for (String marker : VIOLATION_MARKERS) {
            assertThat(lost.body()).doesNotContainIgnoringCase(marker);
        }
        List<Map<String, Object>> rows =
                jdbc.queryForList("SELECT * FROM audit_events WHERE audit_event_id > ?", race.auditBefore());
        assertThat(rows).isNotEmpty();
        for (Map<String, Object> row : rows) {
            for (String marker : VIOLATION_MARKERS) {
                assertThat(String.valueOf(row.values())).doesNotContainIgnoringCase(marker);
            }
        }
    }

    @Test
    @DisplayName(
            "#3 a creation that waits on an uncommitted same key past the limit is GROUP_BUSY, the first one is created")
    void createKeyTimeout() throws Exception {
        String name = GroupFixtures.uniqueName("Busy");

        Timeout timeout = keyTimeout(
                GroupOperation.CREATE,
                name,
                () -> api.create(admin.token(), name),
                () -> api.create(admin.token(), name.toUpperCase(Locale.ROOT)));

        assertThat(timeout.firstDoneWhileHeld()).as("先の側は放すまで終わらない").isFalse();
        assertCode(timeout.busy(), 409, "GROUP_BUSY");
        assertThat(timeout.first().statusCode()).isEqualTo(201);
        assertThat(groupsWithKey(name)).isEqualTo(1);
    }

    @Test
    @DisplayName("#4 renaming two groups to the same name: the later checker gets a duplicate and keeps its old name")
    void renameViolationWithoutWaiting() throws Exception {
        long g1 = group(GroupFixtures.uniqueName("改名 一"));
        String g2Name = GroupFixtures.uniqueName("改名 二");
        long g2 = group(g2Name);
        String target = GroupFixtures.uniqueName("改名 先");

        Race race = violation(
                GroupOperation.RENAME,
                target,
                () -> api.rename(admin.token(), g2, target),
                () -> api.rename(admin.token(), g1, target));

        assertThat(race.earlier().statusCode()).isEqualTo(204);
        assertCode(race.later(), 409, "GROUP_NAME_DUPLICATE");
        assertThat(nameOf(g1)).isEqualTo(target);
        assertThat(nameOf(g2)).isEqualTo(g2Name);
    }

    @Test
    @DisplayName("#4 renaming to a name held uncommitted by another rename past the limit is GROUP_BUSY")
    void renameKeyTimeout() throws Exception {
        long g1 = group(GroupFixtures.uniqueName("待ち 一"));
        String g2Name = GroupFixtures.uniqueName("待ち 二");
        long g2 = group(g2Name);
        String target = GroupFixtures.uniqueName("待ち 先");

        Timeout timeout = keyTimeout(
                GroupOperation.RENAME,
                target,
                () -> api.rename(admin.token(), g1, target),
                () -> api.rename(admin.token(), g2, target));

        assertCode(timeout.busy(), 409, "GROUP_BUSY");
        assertThat(timeout.first().statusCode()).isEqualTo(204);
        assertThat(nameOf(g1)).isEqualTo(target);
        assertThat(nameOf(g2)).isEqualTo(g2Name);
    }

    /**
     * 違反を業務の拒否に読み替えたときの監査（もとの {@code GroupConflictAuditIT}。BR5.7・BR8.2・BR8.3、NFR3.4、捨ての試しの T5）。違反で
     * 負けた側は 500 にならず、巻き戻した後の2つ目のトランザクションの失敗の出来事で監査に FAILURE がちょうど1行残り、待ちの上限切れ
     * （{@code GROUP_BUSY}）は監査に残らないことを、監査の行を読んで確かめる。
     */
    @Nested
    @DisplayName("audit")
    class Audit {

        private List<Map<String, Object>> auditSince(long after) {
            return jdbc.queryForList(
                    "SELECT event_type, result, failure_reason, actor_user_id, target_group_id, target_user_id, detail"
                            + " FROM audit_events WHERE audit_event_id > ? ORDER BY audit_event_id",
                    after);
        }

        @Test
        @DisplayName(
                "a creation that loses on the unique violation is 409, leaves exactly one FAILURE row and holds at most"
                        + " two connections in the losing request")
        void createViolationIsAuditedOnce() throws Exception {
            String name = GroupFixtures.uniqueName("監査 作成");
            recorder.reset();

            Race race = violation(
                    GroupOperation.CREATE,
                    name,
                    () -> api.create(admin.token(), name),
                    () -> api.create(admin.token(), name));

            assertThat(race.earlier().statusCode()).isEqualTo(201);
            HttpResponse<String> lost = race.later();
            assertThat(lost.statusCode()).isEqualTo(409);
            assertThat(HttpTestClient.json(lost)).containsEntry("code", "GROUP_NAME_DUPLICATE");
            List<Map<String, Object>> rows = auditSince(race.auditBefore());
            assertThat(rows).extracting(row -> row.get("RESULT")).containsExactlyInAnyOrder("SUCCESS", "FAILURE");
            Map<String, Object> failure = rows.stream()
                    .filter(row -> "FAILURE".equals(row.get("RESULT")))
                    .findFirst()
                    .orElseThrow();
            assertThat(failure)
                    .containsEntry("EVENT_TYPE", "GROUP_CREATED")
                    .containsEntry("FAILURE_REASON", "GROUP_NAME_DUPLICATE")
                    .containsEntry("ACTOR_USER_ID", admin.userId())
                    .containsEntry("TARGET_GROUP_ID", null)
                    .containsEntry("DETAIL", "{\"name\":\"" + name + "\"}");
            assertThat(recorder.maxHeldByOneThread()).isEqualTo(2);
        }

        @Test
        @DisplayName(
                "a rename that loses on the unique violation leaves one FAILURE row with the before and after names")
        void renameViolationIsAuditedOnce() throws Exception {
            long g1 = group(GroupFixtures.uniqueName("監査 一"));
            String g2Name = GroupFixtures.uniqueName("監査 二");
            long g2 = group(g2Name);
            String target = GroupFixtures.uniqueName("監査 先");

            Race race = violation(
                    GroupOperation.RENAME,
                    target,
                    () -> api.rename(admin.token(), g2, target),
                    () -> api.rename(admin.token(), g1, target));

            assertThat(race.earlier().statusCode()).isEqualTo(204);
            assertThat(race.later().statusCode()).isEqualTo(409);
            List<Map<String, Object>> failures = auditSince(race.auditBefore()).stream()
                    .filter(row -> "FAILURE".equals(row.get("RESULT")))
                    .toList();
            assertThat(failures).hasSize(1);
            assertThat(failures.getFirst())
                    .containsEntry("EVENT_TYPE", "GROUP_RENAMED")
                    .containsEntry("FAILURE_REASON", "GROUP_NAME_DUPLICATE")
                    .containsEntry("TARGET_GROUP_ID", g2)
                    .containsEntry("DETAIL", "{\"before\":\"" + g2Name + "\",\"after\":\"" + target + "\"}");
        }

        @Test
        @DisplayName(
                "a creation that times out on the key is GROUP_BUSY, leaves no audit row of its own and has exactly one"
                        + " GROUP_NAME_KEY warning with its trace id")
        void busyIsNotAudited(CapturedOutput output) throws Exception {
            String name = GroupFixtures.uniqueName("監査 待ち");
            int offset = output.getOut().length();

            Timeout timeout = keyTimeout(
                    GroupOperation.CREATE,
                    name,
                    () -> api.create(admin.token(), name),
                    () -> api.create(admin.token(), name));

            HttpResponse<String> busy = timeout.busy();
            assertThat(busy.statusCode()).isEqualTo(409);
            assertThat(HttpTestClient.json(busy)).containsEntry("code", "GROUP_BUSY");
            assertThat(timeout.auditAfterBusy()).as("BUSY の時点で監査の行は増えていない").isEqualTo(timeout.auditBefore());
            assertThat(timeout.first().statusCode()).isEqualTo(201);
            assertThat(auditSince(timeout.auditBefore()))
                    .singleElement()
                    .satisfies(row -> assertThat(row).containsEntry("RESULT", "SUCCESS"));
            String logs = output.getOut().substring(offset) + output.getErr();
            String traceId = String.valueOf(HttpTestClient.json(busy).get("traceId"));
            List<Map<String, Object>> warnings = JsonLogRecords.parse(logs).stream()
                    .filter(record -> LOCK_WARN_MESSAGE.equals(record.get("message")))
                    .filter(record -> traceId.equals(record.get("traceId")))
                    .toList();
            assertThat(warnings).as("応答の traceId の排他の WARN がちょうど1行").hasSize(1);
            Map<String, Object> warning = warnings.getFirst();
            assertThat(warning)
                    .containsEntry("level", "WARN")
                    .containsEntry("lockKind", "GROUP_NAME_KEY")
                    .containsKey("exceptionClass");
            assertThat(ALLOWED_KEYS).as("WARN の項目").containsAll(warning.keySet());
            assertThat(logs)
                    .doesNotContain(key(name))
                    .doesNotContain("Timeout trying to lock")
                    .doesNotContain("Unique index or primary key violation");
        }
    }
}
