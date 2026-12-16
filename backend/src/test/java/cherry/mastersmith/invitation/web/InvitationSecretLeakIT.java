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
package cherry.mastersmith.invitation.web;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.common.request.domain.RequestOrigin;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.invitation.domain.InvitationToken;
import cherry.mastersmith.invitation.service.InvitationService;
import cherry.mastersmith.invitation.service.InviteCommand;
import cherry.mastersmith.invitation.service.InviteResult;
import cherry.mastersmith.invitation.testsupport.InvitationApi;
import cherry.mastersmith.invitation.testsupport.InvitationApps;
import cherry.mastersmith.invitation.testsupport.InvitationTestProperties;
import cherry.mastersmith.invitation.testsupport.ReceivedMails;
import cherry.mastersmith.invitation.testsupport.TestInvitationBarrier;
import cherry.mastersmith.mail.testsupport.MailTestApplication;
import cherry.mastersmith.mail.testsupport.SmtpTestServer;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 招待の機能の漏えいの防止（機能ごとの {@code SecretLeakIT}。team.md のトークンと URL の漏えい、project.md の Forbidden）。
 * {@code cherry.mastersmith} のロガーを TRACE にしてメソッドの呼び出しの追跡を有効にし、トークン・ハッシュ・招待の URL・パスワード・
 * メールアドレス・排他されていた行の値・H2 の違反の文が、ログ・監査の行・エラー応答に出ないことの結合テスト。値は ASCII の乱数にして
 * JSON の書き方に左右されずに探せるようにする。
 *
 * <p>段4（テストの見直し）で、Spring のテストの文脈をそれぞれ起こしていた3つのクラスを、このクラスの組（{@link Nested}）にまとめた。
 * 文脈は1つで、TRACE はクラス全体の設定で有効にする（もとの {@link LockTimeout}・{@link UniqueViolation} は、テストの間だけ TRACE に
 * して戻していた。確かめる間の水準は同じ）。同時の招待の待ち合わせ（{@link TestInvitationBarrier}）は、待ち合わせを決めない限り何も
 * しない。SMTP の受け手は JVM の中の1つで、実在の宛先へは送らない。ログは各テストの要求の前の位置から見て、監査の行は各テストの
 * 始めの番号より後を見る。
 *
 * <ul>
 *   <li>{@link Flow}（もとの {@code InvitationSecretLeakIT}。BR3.1・BR8.6・BR9.4、NFR1.5・NFR2.1・NFR2.2、計画の決定 3）: 招待・
 *       送り直し・リンクの確かめ・完了の成功と拒否・送信の失敗。
 *   <li>{@link LockTimeout}（もとの {@code InvitationLockTimeoutLeakIT}。Intent 260930-user-admin の U3、{@code security-design.md}
 *       7.2 の E2〜E4、NFR3.1・NFR3.4）: 招待の行の排他の待ちの上限切れ。
 *   <li>{@link UniqueViolation}（もとの {@code InvitationUniqueViolationSecretLeakIT}。Intent 261003-user-admin-followup の FR8.1・
 *       FR8.2）: 招待中の一意の制約（{@code uk_invitations_pending_email}）の違反。
 * </ul>
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "logging.level.cherry.mastersmith=TRACE")
@Import(TestInvitationBarrier.Config.class)
@ExtendWith(OutputCaptureExtension.class)
class InvitationSecretLeakIT {

    private static final String BASE_URL = "http://leak-base.example.com";

    private static final SmtpTestServer RECEIVER = SmtpTestServer.builder().start();

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        InvitationTestProperties.register(registry, tempDir, RECEIVER.port(), BASE_URL);
    }

    @AfterAll
    static void stop() {
        RECEIVER.close();
    }

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    JdbcTemplate jdbc;

    private long lastAuditEventId() {
        Long id = jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
        return id == null ? 0 : id;
    }

    /** 招待から登録の完了までの流れと送信の失敗（もとの {@code InvitationSecretLeakIT}）。前準備のログインと初期管理者の作成は範囲の外。 */
    @Nested
    @DisplayName("invitation and registration")
    class Flow {

        private static String[] secretsOf(String token, String... others) {
            byte[] hash = new InvitationToken(token).hash();
            List<String> secrets = new ArrayList<>(List.of(others));
            secrets.add(token);
            secrets.add(HexFormat.of().formatHex(hash));
            secrets.add(HexFormat.of().formatHex(hash).toUpperCase(Locale.ROOT));
            secrets.add(BASE_URL + "/register#token=" + token);
            return secrets.toArray(String[]::new);
        }

        @Test
        @DisplayName(
                "invite, resend, verify and complete (success and refusal) leak no secret to logs, audit or errors")
        void noSecretLeaks(CapturedOutput output) {
            String adminEmail = "leak-check-admin-" + UUID.randomUUID() + "@example.com";
            String adminPassword = TestDatabase.randomSecret();
            String invitee = "leak-check-invitee-" + UUID.randomUUID() + "@example.com";
            String password = TestDatabase.randomSecret() + "Aa";
            TestUserAccounts.create(userAccountService, adminEmail, adminPassword, true);
            String admin = AuthApi.accessToken(new AuthApi(port).login(adminEmail, adminPassword));
            InvitationApi api = new InvitationApi(port);
            long auditBefore = lastAuditEventId();
            int offset = output.getOut().length();

            HttpResponse<String> created = api.invite(admin, invitee, "ja");
            String first = ReceivedMails.lastToken(RECEIVER);
            long id = ((Number) HttpTestClient.json(created).get("invitationId")).longValue();
            HttpResponse<String> resent = api.resend(admin, id);
            String token = ReceivedMails.lastToken(RECEIVER);
            List<HttpResponse<String>> errors = new ArrayList<>();
            errors.add(api.invite(admin, invitee, "ja"));
            errors.add(api.invite(admin, invitee + "\r\n", "ja"));
            HttpResponse<String> verified = api.verify(token);
            errors.add(api.verify(first));
            errors.add(api.completeWith(first, "漏れの 確かめ", password, password, "ja"));
            errors.add(api.completeWith(token, "漏れの 確かめ", password, password + "x", "ja"));
            HttpResponse<String> completed = api.completeWith(token, "漏れの 確かめ", password, password, "ja");
            errors.add(api.completeWith(token, "漏れの 確かめ", password, password, "ja"));

            assertThat(List.of(
                            created.statusCode(), resent.statusCode(), verified.statusCode(), completed.statusCode()))
                    .containsExactly(201, 200, 200, 204);
            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(409, 400, 404, 404, 400, 404);
            String logs = output.getOut().substring(offset);
            assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("ENTER InvitationService#invite");
            assertThat(logs)
                    .contains("ENTER UserAccountService#createUser")
                    .contains("ENTER RegistrationService#complete");
            JsonLogRecords.assertAllLinesAreJson(logs);
            String[] secrets = secretsOf(token, password, invitee, adminEmail, adminPassword);
            JsonLogRecords.assertContainsNoSecret(logs, secrets);
            JsonLogRecords.assertContainsNoSecret(logs, secretsOf(first));
            assertThat(logs).doesNotContain("register#token").doesNotContain("$2a$");
            for (HttpResponse<String> response : errors) {
                assertThat(response.body()).doesNotContain(secrets).doesNotContain(first);
            }
            for (HttpResponse<String> response : List.of(created, resent)) {
                assertThat(response.body())
                        .doesNotContain(token)
                        .doesNotContain(first)
                        .doesNotContain("register#token");
            }
            List<Map<String, Object>> auditRows = jdbc.queryForList(
                    "SELECT * FROM audit_events WHERE audit_event_id > ?"
                            + " AND (event_type LIKE 'INVITATION_%' OR event_type LIKE 'REGISTRATION_%')",
                    auditBefore);
            assertThat(auditRows).hasSize(5);
            assertThat(auditRows.toString())
                    .doesNotContain(secrets)
                    .doesNotContain(first)
                    .doesNotContain("$2a$");
        }

        @Test
        @DisplayName("a send failure leaks neither the recipient nor the SMTP reply to logs or responses")
        void sendFailureLeaksNothing(@TempDir Path dir, CapturedOutput output) throws Exception {
            Map<String, String> settings =
                    new LinkedHashMap<>(InvitationApps.mail(MailTestApplication.closedPort(), BASE_URL));
            settings.put("logging.level.cherry.mastersmith", "TRACE");
            try (ConfigurableApplicationContext context = InvitationApps.start(dir, settings)) {
                InvitationApi api = new InvitationApi(InvitationApps.port(context));
                String admin = InvitationApps.adminToken(context);
                String invitee = "leak-check-failure-" + UUID.randomUUID() + "@example.com";
                int offset = output.getOut().length();

                HttpResponse<String> created = api.invite(admin, invitee, "en");

                assertThat(created.statusCode()).isEqualTo(201);
                assertThat(HttpTestClient.json(created)).containsEntry("sendResult", "FAILED");
                String logs = output.getOut().substring(offset);
                assertThat(logs).contains("ENTER InvitationMailDispatcher#dispatch");
                JsonLogRecords.assertContainsNoSecret(logs, invitee, BASE_URL + "/register#token=");
                assertThat(created.body()).doesNotContain("CONNECTION_FAILED").doesNotContain("register#token");
            }
        }
    }

    /**
     * 招待の行の排他の待ちの上限切れ（もとの {@code InvitationLockTimeoutLeakIT}）。
     *
     * <p>別の接続（{@link RowLockHolder}）で招待の行を持ち続けて上限切れを起こし、TRACE で確かめる（TRACE の出力は既定の INFO で出る行を
     * すべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない）。応答は今までどおり 500 {@code INTERNAL_ERROR}。
     * 招待の行の値（メールアドレス・招待のトークンのハッシュ値の16進）と、招待のトークンそのものが出力のどの行にも無いことを確かめる。
     */
    @Nested
    @DisplayName("lock timeouts")
    class LockTimeout {

        /** 1回分の結果。 */
        private record Run(String logs, List<HttpResponse<String>> responses, String[] secrets) {}

        private Run run(CapturedOutput output) throws Exception {
            String adminEmail = "lock-leak-admin-" + UUID.randomUUID() + "@example.com";
            String adminPassword = TestDatabase.randomSecret();
            TestUserAccounts.create(userAccountService, adminEmail, adminPassword, true);
            String admin = AuthApi.accessToken(new AuthApi(port).login(adminEmail, adminPassword));
            InvitationApi api = new InvitationApi(port);
            String invitee = "lock-leak-invitee-" + TestDatabase.randomSecret() + "@example.com";
            HttpResponse<String> created = api.invite(admin, invitee, "ja");
            assertThat(created.statusCode()).isEqualTo(201);
            String token = ReceivedMails.lastToken(RECEIVER);
            long id = ((Number) HttpTestClient.json(created).get("invitationId")).longValue();
            String password = TestDatabase.randomSecret() + "Aa";
            String displayName = "Lock " + TestDatabase.randomSecret();
            int offset = output.getOut().length();

            List<HttpResponse<String>> responses = new ArrayList<>();
            try (RowLockHolder holder = RowLockHolder.hold(
                    TestDatabase.url(tempDir),
                    "SELECT invitation_id FROM invitations WHERE invitation_id = ? FOR UPDATE",
                    id)) {
                assertThat(holder.lockedRows()).isEqualTo(1);
                responses.add(api.invite(admin, invitee, "ja"));
                responses.add(api.resend(admin, id));
                responses.add(api.cancel(admin, id));
                responses.add(api.completeWith(token, displayName, password, password, "ja"));
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            String hash = HexFormat.of().formatHex(new InvitationToken(token).hash());
            String[] secrets = {
                invitee, token, hash, hash.toUpperCase(Locale.ROOT), password, displayName, adminEmail, adminPassword
            };
            return new Run(logs, responses, secrets);
        }

        private static void assertNoLeak(Run run) {
            assertThat(run.responses()).extracting(HttpResponse::statusCode).containsExactly(500, 500, 500, 500);
            for (HttpResponse<String> response : run.responses()) {
                assertThat(HttpTestClient.json(response)).containsEntry("code", "INTERNAL_ERROR");
                assertThat(response.body()).doesNotContain(run.secrets());
            }
            JsonLogRecords.assertContainsNoSecret(run.logs(), run.secrets());
            assertThat(run.logs()).doesNotContain("MVStoreException").doesNotContain("register#token");
            List<Map<String, Object>> records = JsonLogRecords.parse(run.logs());
            assertThat(records)
                    .filteredOn(r -> "WARN".equals(r.get("level")) && "INVITATION_ROW".equals(r.get("lockKind")))
                    .as("招待の行の排他の経路は WARN に排他の種類とクラスの名前を出す")
                    .hasSize(4)
                    .allSatisfy(r -> assertThat(r).containsKey("exceptionClass").doesNotContainKey("exception"));
            List<Map<String, Object>> errors = records.stream()
                    .filter(r -> "ERROR".equals(r.get("level")))
                    .filter(r -> String.valueOf(r.get("logger")).endsWith("GlobalExceptionHandler"))
                    .toList();
            assertThat(errors).as("想定外の誤りの ERROR は要求ごとに1件").hasSize(4);
            assertThat(errors)
                    .allSatisfy(r -> assertThat(String.valueOf(r.get("exception")))
                            .startsWith("cherry.mastersmith.common.persistence.RowLockUnavailableException")
                            .doesNotContain("Caused by"));
        }

        @Test
        @DisplayName(
                "with TRACE, lock timeouts of invite, resend, cancel and registration leak no invitation row value")
        void traceLevel(CapturedOutput output) throws Exception {
            Run run = run(output);

            assertNoLeak(run);
            assertThat(run.logs()).as("メソッドの呼び出しの追跡が有効").contains("ENTER InvitationService#invite");
            assertThat(run.logs())
                    .contains("EXCEPTION InvitationService#invite")
                    .contains("EXCEPTION InvitationService#resend")
                    .contains("EXCEPTION InvitationService#cancel")
                    .contains("EXCEPTION RegistrationService#complete");
            assertThat(run.logs())
                    .as("断片の実装（invitation.lock）は追跡の対象の外で、トークンのハッシュの引数が追跡に出ない")
                    .doesNotContain("InvitationLockQueriesImpl#");
        }
    }

    /**
     * 同じメールアドレスへの招待の重なり（もとの {@code InvitationUniqueViolationSecretLeakIT}）。招待中の一意の制約の違反が起きても、
     * 重なったメールアドレスと H2 の違反の文がアプリのログと監査の行に出ないことを確かめる。
     *
     * <p>重なりは {@code InvitationConcurrencyIT} と同じ待ち合わせ（{@link TestInvitationBarrier#insertTogether(int)}）で確実に作る。
     * TRACE の出力は既定の INFO で出る行をすべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない（Hibernate の
     * ロガーの水準は変えない）。業務処理と Hibernate は差し替えない。
     */
    @Nested
    @DisplayName("unique violations")
    class UniqueViolation {

        /** H2 の違反の文の目印（招待中の一意の制約の索引の名前）。 */
        private static final String VIOLATION_MARKER = "PUBLIC.UK_INVITATIONS_PENDING_EMAIL";

        private static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.1", "agent", null);

        @Autowired
        InvitationService service;

        @Autowired
        TestInvitationBarrier barrier;

        @AfterEach
        void tearDown() {
            barrier.reset();
        }

        /** 1回分の結果。 */
        private record Run(
                String logs, List<InviteResult> results, List<Map<String, Object>> auditRows, String email) {}

        private Run run(CapturedOutput output) throws Exception {
            long admin = TestUserAccounts.create(
                    userAccountService,
                    "uniq-leak-admin-" + UUID.randomUUID() + "@example.com",
                    TestDatabase.randomSecret(),
                    true);
            String email = "uniq-leak-invitee-" + UUID.randomUUID() + "@example.com";
            long auditBefore = lastAuditEventId();
            int offset = output.getOut().length();
            barrier.insertTogether(2);

            CompletableFuture<InviteResult> first =
                    CompletableFuture.supplyAsync(() -> service.invite(admin, ORIGIN, new InviteCommand(email, "ja")));
            CompletableFuture<InviteResult> second =
                    CompletableFuture.supplyAsync(() -> service.invite(admin, ORIGIN, new InviteCommand(email, "en")));
            List<InviteResult> results = List.of(
                    first.get(TestInvitationBarrier.TIMEOUT_SECONDS, TimeUnit.SECONDS),
                    second.get(TestInvitationBarrier.TIMEOUT_SECONDS, TimeUnit.SECONDS));

            String logs = output.getOut().substring(offset) + output.getErr();
            List<Map<String, Object>> auditRows =
                    jdbc.queryForList("SELECT * FROM audit_events WHERE audit_event_id > ?", auditBefore);
            return new Run(logs, results, auditRows, email);
        }

        private static void assertNoLeak(Run run) {
            assertThat(run.results())
                    .as("重なりは1件の招待と1件の招待中になる（違反が起きたことの確かめ）")
                    .filteredOn(InviteResult.Invited.class::isInstance)
                    .hasSize(1);
            assertThat(run.results())
                    .filteredOn(InviteResult.AlreadyPending.class::isInstance)
                    .hasSize(1);
            String[] secrets = {run.email(), run.email().toUpperCase(Locale.ROOT), VIOLATION_MARKER};
            JsonLogRecords.assertContainsNoSecret(run.logs(), secrets);
            assertThat(run.logs()).doesNotContainIgnoringCase(run.email());
            assertThat(run.auditRows()).as("勝った側の招待の監査の行がある").isNotEmpty();
            for (Map<String, Object> row : run.auditRows()) {
                assertThat(String.valueOf(row.values()))
                        .doesNotContainIgnoringCase(run.email())
                        .doesNotContain(VIOLATION_MARKER);
            }
        }

        @Test
        @DisplayName("with TRACE, overlapping invitations leak neither the email nor the violation text")
        void traceLevel(CapturedOutput output) throws Exception {
            Run run = run(output);

            assertNoLeak(run);
            assertThat(run.logs()).as("メソッドの呼び出しの追跡が有効").contains("ENTER InvitationService#invite");
        }
    }
}
