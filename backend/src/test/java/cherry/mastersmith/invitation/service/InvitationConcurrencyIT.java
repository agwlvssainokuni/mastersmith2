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
package cherry.mastersmith.invitation.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.testsupport.AuthApiTestConfig;
import cherry.mastersmith.common.request.domain.RequestOrigin;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.invitation.testsupport.InvitationTestProperties;
import cherry.mastersmith.invitation.testsupport.TestInvitationBarrier;
import cherry.mastersmith.mail.testsupport.SmtpTestServer;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 同じメールアドレスへの同時の招待の結合テスト（BR2.5、NFR9.8、AC1.1.13、{@code reliability-design.md} 2.2・2.3）。待ち合わせの口で
 * 2つの要求を招待の追記の直前にそろえ、生成列の一意の制約の上で1件だけ作られることを確かめる。
 *
 * <p>3巡目 伏せ字で、機能ごとの漏えいのテストを1つにまとめたとき、もとの {@code InvitationSecretLeakIT.UniqueViolation}（同じ重なりで
 * 招待中の一意の制約の違反が起きても、メールアドレスと違反の文がログと監査の行に出ないこと）を、同じ待ち合わせを使うこのクラスへ移した
 * （{@link #overlapLeaksNothing}）。このクラスの内部DB は2つのテストで共有するため、監査の行は各テストの始めの番号より後を数える。
 */
@SpringBootTest
@Import({AuthApiTestConfig.class, TestInvitationBarrier.Config.class})
class InvitationConcurrencyIT {

    private static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.1", "agent", null);

    /** メソッドの呼び出しの追跡を TRACE にするロガー。 */
    private static final String ROOT_LOGGER = "cherry.mastersmith";

    /** H2 の違反の文の目印（招待中の一意の制約の索引の名前。もとの {@code InvitationSecretLeakIT.UniqueViolation} と同じ）。 */
    private static final String VIOLATION_MARKER = "PUBLIC.UK_INVITATIONS_PENDING_EMAIL";

    private static final SmtpTestServer RECEIVER = SmtpTestServer.builder().start();

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        InvitationTestProperties.register(registry, tempDir, RECEIVER.port(), "http://localhost:8080");
    }

    @AfterAll
    static void stop() {
        RECEIVER.close();
    }

    @Autowired
    InvitationService service;

    @Autowired
    TestInvitationBarrier barrier;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    LoggingSystem loggingSystem;

    @AfterEach
    void tearDown() {
        barrier.reset();
    }

    private long lastAuditEventId() {
        Long id = jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
        return id == null ? 0 : id;
    }

    @Test
    @DisplayName("two simultaneous invitations to the same email create one, the other is AlreadyPending with its id")
    void onlyOneIsCreated() throws Exception {
        long admin = TestUserAccounts.create(
                userAccountService, "admin-" + UUID.randomUUID() + "@example.com", "テスト用パスワード-0000", true);
        String email = "invitee-" + UUID.randomUUID() + "@example.com";
        int mailsBefore = RECEIVER.messages().size();
        long auditBefore = lastAuditEventId();
        barrier.insertTogether(2);

        CompletableFuture<InviteResult> first =
                CompletableFuture.supplyAsync(() -> service.invite(admin, ORIGIN, new InviteCommand(email, "ja")));
        CompletableFuture<InviteResult> second =
                CompletableFuture.supplyAsync(() -> service.invite(admin, ORIGIN, new InviteCommand(email, "en")));
        List<InviteResult> results = List.of(
                first.get(TestInvitationBarrier.TIMEOUT_SECONDS, TimeUnit.SECONDS),
                second.get(TestInvitationBarrier.TIMEOUT_SECONDS, TimeUnit.SECONDS));

        InviteResult.Invited invited = results.stream()
                .filter(InviteResult.Invited.class::isInstance)
                .map(InviteResult.Invited.class::cast)
                .findFirst()
                .orElseThrow();
        assertThat(results)
                .filteredOn(InviteResult.AlreadyPending.class::isInstance)
                .singleElement()
                .isEqualTo(new InviteResult.AlreadyPending(invited.summary().invitationId(), 1));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM invitations WHERE email = ?", Integer.class, email))
                .isEqualTo(1);
        assertThat(RECEIVER.messages().size() - mailsBefore).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                        "SELECT COUNT(*) FROM audit_events WHERE event_type = 'INVITATION_ISSUED' AND target_invitation_id = ?",
                        Integer.class,
                        invited.summary().invitationId()))
                .isEqualTo(1);
        // 3巡目 伏せ字で同じクラスに招待を作るテスト（overlapLeaksNothing）を足したため、このテストの始めの番号より後に絞る。
        assertThat(jdbc.queryForObject(
                        "SELECT COUNT(*) FROM audit_events WHERE event_type = 'INVITATION_ISSUED' AND audit_event_id > ?",
                        Integer.class,
                        auditBefore))
                .isEqualTo(1);
    }

    /**
     * 同じメールアドレスへの招待の重なりで招待中の一意の制約（{@code uk_invitations_pending_email}）の違反が起きても、重なったメール
     * アドレスと H2 の違反の文がアプリのログと監査の行に出ないこと（もとは {@code InvitationSecretLeakIT.UniqueViolation#traceLevel}。
     * Intent 261003-user-admin-followup の FR8.1・FR8.2。3巡目 伏せ字で移した）。
     *
     * <p>重なりは {@link #onlyOneIsCreated} と同じ待ち合わせ（{@link TestInvitationBarrier#insertTogether(int)}）で確実に作り、
     * {@code cherry.mastersmith} のロガーを重なりの間だけ TRACE にして確かめる（もとはクラスの全体の設定で TRACE にしていた。確かめる
     * 間の水準は同じ）。TRACE の出力は既定の INFO で出る行をすべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に
     * 流さない（Hibernate のロガーの水準は変えない）。業務処理と Hibernate は差し替えない。ログは重なりの前の位置から、監査の行は
     * 重なりの前の番号より後を見る。
     */
    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("with TRACE, overlapping invitations leak neither the email nor the violation text")
    void overlapLeaksNothing(CapturedOutput output) throws Exception {
        long admin = TestUserAccounts.create(
                userAccountService,
                "uniq-leak-admin-" + UUID.randomUUID() + "@example.com",
                TestDatabase.randomSecret(),
                true);
        String email = "uniq-leak-invitee-" + UUID.randomUUID() + "@example.com";
        long auditBefore = lastAuditEventId();
        int offset = output.getOut().length();
        loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
        List<InviteResult> results;
        try {
            barrier.insertTogether(2);
            CompletableFuture<InviteResult> first =
                    CompletableFuture.supplyAsync(() -> service.invite(admin, ORIGIN, new InviteCommand(email, "ja")));
            CompletableFuture<InviteResult> second =
                    CompletableFuture.supplyAsync(() -> service.invite(admin, ORIGIN, new InviteCommand(email, "en")));
            results = List.of(
                    first.get(TestInvitationBarrier.TIMEOUT_SECONDS, TimeUnit.SECONDS),
                    second.get(TestInvitationBarrier.TIMEOUT_SECONDS, TimeUnit.SECONDS));
        } finally {
            loggingSystem.setLogLevel(ROOT_LOGGER, null);
        }
        String logs = output.getOut().substring(offset) + output.getErr();
        List<Map<String, Object>> auditRows =
                jdbc.queryForList("SELECT * FROM audit_events WHERE audit_event_id > ?", auditBefore);

        assertThat(results)
                .as("重なりは1件の招待と1件の招待中になる（違反が起きたことの確かめ）")
                .filteredOn(InviteResult.Invited.class::isInstance)
                .hasSize(1);
        assertThat(results)
                .filteredOn(InviteResult.AlreadyPending.class::isInstance)
                .hasSize(1);
        String[] secrets = {email, email.toUpperCase(Locale.ROOT), VIOLATION_MARKER};
        JsonLogRecords.assertContainsNoSecret(logs, secrets);
        assertThat(logs).doesNotContainIgnoringCase(email);
        assertThat(auditRows).as("勝った側の招待の監査の行がある").isNotEmpty();
        for (Map<String, Object> row : auditRows) {
            assertThat(String.valueOf(row.values()))
                    .doesNotContainIgnoringCase(email)
                    .doesNotContain(VIOLATION_MARKER);
        }
        assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("ENTER InvitationService#invite");
    }
}
