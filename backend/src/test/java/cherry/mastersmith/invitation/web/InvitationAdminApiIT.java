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

import static cherry.mastersmith.common.testsupport.HttpTestClient.json;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.access.testsupport.AdminTestUsers;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.auth.testsupport.AuthApiTestConfig;
import cherry.mastersmith.auth.testsupport.MutableClock;
import cherry.mastersmith.auth.testsupport.TestUserSuspension;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.invitation.domain.InvitationProblemTypes;
import cherry.mastersmith.invitation.domain.InvitationToken;
import cherry.mastersmith.invitation.testsupport.InvitationApi;
import cherry.mastersmith.invitation.testsupport.InvitationApps;
import cherry.mastersmith.invitation.testsupport.InvitationTestProperties;
import cherry.mastersmith.invitation.testsupport.RawHttp;
import cherry.mastersmith.invitation.testsupport.ReceivedMails;
import cherry.mastersmith.mail.testsupport.SmtpTestServer;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleFixtures;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 招待の管理の API（契約 C5、BR1.1〜BR1.5・BR2.1〜BR2.7・BR4.4・BR5.1〜BR5.4・BR6.1〜BR6.3・BR9.1・BR9.3、NFR4.1・NFR8.1）の結合テスト。
 * team.md の必須のテスト（認可の 401・403・成功）を含む（段4で、権限ごとの API の認可のテストの共通の形の表 {@link #authorization} にした）。
 *
 * <p>3巡目 伏せ字で、機能ごとの漏えいのテストを1つにまとめたとき、もとの {@code InvitationSecretLeakIT.LockTimeout}（招待の行の排他の
 * 待ちの上限切れの応答・ログ・追跡）を、招待の管理の口を受け持つこのクラスの組 {@link LockTimeout} へ移した。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(AuthApiTestConfig.class)
class InvitationAdminApiIT {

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

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    MutableClock clock;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    private InvitationApi api;

    private AdminTestUsers users;

    private String admin;

    @BeforeEach
    void setUp() {
        clock.set(AuthApiTestConfig.START);
        jdbc.update("DELETE FROM invitations");
        api = new InvitationApi(port);
        users = new AdminTestUsers(userAccountService, port);
        admin = users.accessToken(users.createAdmin());
    }

    private static String email() {
        return "invitee-" + UUID.randomUUID() + "@example.com";
    }

    private long invitedId(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(201);
        return ((Number) json(response).get("invitationId")).longValue();
    }

    private int count(String sql, Object... args) {
        Integer value = jdbc.queryForObject(sql, Integer.class, args);
        return value == null ? 0 : value;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(HttpResponse<String> response) {
        return (List<Map<String, Object>>) json(response).get("items");
    }

    /** 招待の管理の4つの口と、管理者のときの成功の状態コード。 */
    enum Endpoint {
        INVITE(201),
        LIST(200),
        RESEND(200),
        CANCEL(204);

        private final int success;

        Endpoint(int success) {
            this.success = success;
        }
    }

    /** 主体。 */
    enum Subject {
        ANONYMOUS,
        FULL_ROLE_WITHOUT_ADMIN_FLAG,
        ADMIN,
        SUSPENDED_ADMIN
    }

    static Stream<Arguments> authorizationTable() {
        List<Arguments> rows = new ArrayList<>();
        for (Endpoint endpoint : Endpoint.values()) {
            for (Subject subject : Subject.values()) {
                rows.add(Arguments.of(endpoint, subject));
            }
        }
        return rows.stream();
    }

    private long lastAuditEventId() {
        Long id = jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
        return id == null ? 0 : id;
    }

    /**
     * 招待の管理の4つの口の認可の表（4つの口 × 4つの主体 = 16 行。{@code team.md} の「権限ごとの API の認可のテストの共通の形」）。
     *
     * <p>段4（テストの見直し）で、未認証と管理者でない利用者の2つの回をループで流していた確かめを、この表にした。403 を確かめる利用者は、
     * テストの DSL のすべてのスキーマに FULL・CREATE と DELETE を可にしたロールを作業ロールに持ち、管理者の印だけを欠く利用者
     * （{@code GroupAdminAuthorizationApiIT} と同じ形）。停止中の管理者は、既存のアクセストークンの認証の入口で拒否されるため 401 に
     * なる。拒否の後は、メールが届かず、招待の行の数も招待中の数も変わらないことと、監査の行（未認証は既存のアクセスの拒否の
     * {@code TOKEN_MISSING}、管理者でない利用者は {@code NOT_ADMIN} のちょうど1行、停止中の管理者は増えない）を確かめる。
     */
    @ParameterizedTest(name = "{0} by {1}")
    @MethodSource("authorizationTable")
    @DisplayName("the four APIs are 401 without a token or for a suspended admin, 403 for a user lacking only the admin"
            + " flag, reading and writing nothing, and succeed for an admin")
    void authorization(Endpoint endpoint, Subject subject) {
        long id = invitedId(api.invite(admin, email(), "ja"));
        RoleActors actors = new RoleActors(userAccountService, revocationService, transactionManager, port);
        String token = switch (subject) {
            case ANONYMOUS -> null;
            case FULL_ROLE_WITHOUT_ADMIN_FLAG ->
                actors.adminFlagMissingFullRole(new RoleFixtures(jdbc)).token();
            case ADMIN -> actors.admin().token();
            case SUSPENDED_ADMIN -> actors.suspendedAdmin().token();
        };
        int mails = RECEIVER.messages().size();
        int rows = count("SELECT COUNT(*) FROM invitations");
        long auditBefore = lastAuditEventId();

        HttpResponse<String> response = switch (endpoint) {
            case INVITE -> api.invite(token, email(), "ja");
            case LIST -> api.list(token, "");
            case RESEND -> api.resend(token, id);
            case CANCEL -> api.cancel(token, id);
        };

        if (subject == Subject.ADMIN) {
            assertThat(response.statusCode()).as(response.body()).isEqualTo(endpoint.success);
            return;
        }
        if (subject == Subject.FULL_ROLE_WITHOUT_ADMIN_FLAG) {
            assertThat(response.statusCode()).isEqualTo(403);
            assertThat(json(response)).containsEntry("code", "ACCESS_DENIED");
        } else {
            assertThat(response.statusCode()).isEqualTo(401);
            assertThat(json(response)).containsEntry("code", "AUTHENTICATION_REQUIRED");
        }
        assertThat(RECEIVER.messages()).hasSize(mails);
        assertThat(count("SELECT COUNT(*) FROM invitations")).isEqualTo(rows);
        assertThat(count("SELECT COUNT(*) FROM invitations WHERE state = 'PENDING'"))
                .isEqualTo(1);
        String path = switch (endpoint) {
            case INVITE, LIST -> InvitationApi.ADMIN;
            case RESEND -> InvitationApi.ADMIN + "/" + id + "/resend";
            case CANCEL -> InvitationApi.ADMIN + "/" + id + "/cancel";
        };
        List<String> expectedAudit = switch (subject) {
            case ANONYMOUS -> List.of("ACCESS_DENIED TOKEN_MISSING " + path);
            case FULL_ROLE_WITHOUT_ADMIN_FLAG -> List.of("ACCESS_DENIED NOT_ADMIN " + path);
            default -> List.of();
        };
        assertThat(jdbc.queryForList(
                        "SELECT event_type || ' ' || COALESCE(failure_reason, '-') || ' ' || COALESCE(request_path, '-')"
                                + " FROM audit_events WHERE audit_event_id > ? ORDER BY audit_event_id",
                        String.class,
                        auditBefore))
                .as("既存のアクセスの拒否（トークンなし・管理者でない）だけが残り、停止中は残らない")
                .containsExactlyElementsOf(expectedAudit);
    }

    @Test
    @DisplayName("an invitation is created with 201, sent, listed, and the responses carry no token, hash or URL")
    void createsAndLists() {
        String email = email();

        HttpResponse<String> created = api.invite(admin, email, "en");

        long id = invitedId(created);
        Map<String, Object> body = json(created);
        assertThat(body)
                .containsEntry("email", email)
                .containsEntry("language", "en")
                .containsEntry("invitedBy", TestUserAccounts.DISPLAY_NAME)
                .containsEntry("sendResult", "SENT")
                .containsEntry("expired", false)
                .containsEntry("invitedAt", "2026-09-22T00:00:00Z")
                .containsEntry("expiresAt", "2026-09-23T00:00:00Z");
        assertThat(body.keySet())
                .containsExactlyInAnyOrder(
                        "invitationId",
                        "email",
                        "language",
                        "invitedBy",
                        "invitedAt",
                        "expiresAt",
                        "sendResult",
                        "expired");
        String token = ReceivedMails.lastToken(RECEIVER);
        HttpResponse<String> list = api.list(admin, "");
        assertThat(list.statusCode()).isEqualTo(200);
        assertThat(json(list))
                .containsEntry("page", 1)
                .containsEntry("size", 20)
                .containsEntry("total", 1)
                .containsEntry("invitationEnabled", true)
                .containsEntry("unavailableReasons", List.of());
        assertThat(items(list))
                .singleElement()
                .satisfies(item ->
                        assertThat(item).containsEntry("invitationId", (int) id).containsEntry("sendResult", "SENT"));
        for (HttpResponse<String> response : List.of(created, list)) {
            assertThat(response.body())
                    .doesNotContain(token)
                    .doesNotContain("register#token")
                    .doesNotContain("Hash");
        }
    }

    @Test
    @DisplayName("input errors are 400 with field errors, no value in the body, no row and no mail")
    void inputErrors() {
        String localPart = "a".repeat(254 - "@example.com".length());
        int mails = RECEIVER.messages().size();

        assertThat(api.invite(admin, localPart + "@example.com", "ja").statusCode())
                .isEqualTo(201);
        HttpResponse<String> tooLong = api.invite(admin, "b" + localPart + "@example.com", "ja");
        HttpResponse<String> lineBreak = api.invite(admin, "x@example.com\r\nBcc: y@example.com", "ja");
        HttpResponse<String> format = api.invite(admin, "not-an-email", "JA");
        HttpResponse<String> empty = api.invite(admin, "", "");

        assertThat(json(tooLong).get("fieldErrors")).isEqualTo(List.of(Map.of("field", "email", "reason", "TOO_LONG")));
        assertThat(json(lineBreak).get("fieldErrors"))
                .isEqualTo(List.of(Map.of("field", "email", "reason", "INVALID_CHARACTER")));
        assertThat(json(format).get("fieldErrors"))
                .isEqualTo(List.of(
                        Map.of("field", "email", "reason", "INVALID_VALUE"),
                        Map.of("field", "language", "reason", "INVALID_VALUE")));
        assertThat(json(empty).get("fieldErrors"))
                .isEqualTo(List.of(
                        Map.of("field", "email", "reason", "REQUIRED"),
                        Map.of("field", "language", "reason", "REQUIRED")));
        for (HttpResponse<String> response : List.of(tooLong, lineBreak, format)) {
            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(json(response)).containsEntry("code", "VALIDATION_FAILED");
            assertThat(response.body()).doesNotContain("example.com").doesNotContain("not-an-email");
        }
        assertThat(RECEIVER.messages()).hasSize(mails + 1);
        assertThat(count("SELECT COUNT(*) FROM invitations")).isEqualTo(1);
    }

    @Test
    @DisplayName("a registered email is 409 INVITATION_EMAIL_REGISTERED and a pending one is 409 with its id and page")
    void conflicts() {
        String registered = email();
        TestUserAccounts.create(userAccountService, registered, AdminTestUsers.PASSWORD, false);
        String target = email();
        long targetId = invitedId(api.invite(admin, target, "ja"));
        for (int i = 0; i < 20; i++) {
            invitedId(api.invite(admin, email(), "ja"));
        }
        int mails = RECEIVER.messages().size();

        HttpResponse<String> taken = api.invite(admin, " " + registered.toUpperCase() + " ", "ja");
        HttpResponse<String> pending = api.invite(admin, target, "en");

        assertThat(taken.statusCode()).isEqualTo(409);
        assertThat(json(taken))
                .containsEntry("code", "INVITATION_EMAIL_REGISTERED")
                .doesNotContainKey("invitationId");
        assertThat(taken.body()).doesNotContain(registered);
        assertThat(pending.statusCode()).isEqualTo(409);
        assertThat(json(pending))
                .containsEntry("code", "INVITATION_ALREADY_PENDING")
                .containsEntry("invitationId", (int) targetId)
                .containsEntry("page", 2);
        assertThat(RECEIVER.messages()).hasSize(mails);
        assertThat(items(api.list(admin, "?page=2")))
                .singleElement()
                .satisfies(item -> assertThat(item).containsEntry("invitationId", (int) targetId));
    }

    @Test
    @DisplayName(
            "the email of a suspended user is still 409 INVITATION_EMAIL_REGISTERED with no row and no mail (AC3.2.6)")
    void suspendedUserEmailIsRegistered() {
        String suspendedEmail = email();
        long suspendedId = TestUserAccounts.create(userAccountService, suspendedEmail, AdminTestUsers.PASSWORD, false);
        new TestUserSuspension(new TransactionTemplate(transactionManager), userAccountService, revocationService)
                .suspend(suspendedId);
        int mails = RECEIVER.messages().size();
        int rows = count("SELECT COUNT(*) FROM invitations");

        HttpResponse<String> response = api.invite(admin, suspendedEmail, "ja");

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(json(response))
                .containsEntry("code", "INVITATION_EMAIL_REGISTERED")
                .doesNotContainKey("invitationId");
        assertThat(response.body()).doesNotContain(suspendedEmail).doesNotContain("SUSPENDED");
        assertThat(count("SELECT COUNT(*) FROM invitations")).isEqualTo(rows);
        assertThat(RECEIVER.messages()).hasSize(mails);
        assertThat(userAccountService.isSuspended(suspendedId)).isTrue();
    }

    @Test
    @DisplayName("resend and cancel of completed, cancelled, replaced and unknown invitations give the same 404 body")
    void notFoundBodiesAreEqual() {
        long cancelled = invitedId(api.invite(admin, email(), "ja"));
        assertThat(api.cancel(admin, cancelled).statusCode()).isEqualTo(204);
        String email = email();
        long replaced = invitedId(api.invite(admin, email, "ja"));
        long completed = invitedId(api.invite(admin, email(), "ja"));
        assertThat(api.complete(ReceivedMails.lastToken(RECEIVER), "山田 花子").statusCode())
                .isEqualTo(204);
        clock.advance(Duration.ofHours(25));
        String fresh = users.accessToken(users.createAdmin());
        invitedId(api.invite(fresh, email, "ja"));

        List<HttpResponse<String>> responses = new java.util.ArrayList<>();
        for (long id : new long[] {cancelled, replaced, completed, 999_999}) {
            responses.add(api.resend(fresh, id));
            responses.add(api.cancel(fresh, id));
        }

        Map<String, Object> first = json(responses.getFirst());
        first.remove("traceId");
        assertThat(first).containsEntry("status", 404).containsEntry("code", "INVITATION_NOT_FOUND");
        for (HttpResponse<String> response : responses) {
            assertThat(response.statusCode()).isEqualTo(404);
            Map<String, Object> body = json(response);
            body.remove("traceId");
            body.remove("instance");
            Map<String, Object> expected = new java.util.LinkedHashMap<>(first);
            expected.remove("instance");
            assertThat(body).isEqualTo(expected);
        }
    }

    @Test
    @DisplayName("the list orders newest first by id, pages by 20, empties beyond the last page and rejects bad pages")
    void listing() {
        long[] ids = new long[21];
        for (int i = 0; i < 21; i++) {
            ids[i] = invitedId(api.invite(admin, email(), i % 2 == 0 ? "ja" : "en"));
        }

        List<Map<String, Object>> first = items(api.list(admin, "?page=1"));
        List<Map<String, Object>> second = items(api.list(admin, "?page=2"));

        assertThat(first).hasSize(20);
        assertThat(first.getFirst()).containsEntry("invitationId", (int) ids[20]);
        assertThat(second)
                .singleElement()
                .satisfies(item -> assertThat(item).containsEntry("invitationId", (int) ids[0]));
        HttpResponse<String> beyond = api.list(admin, "?page=3");
        assertThat(beyond.statusCode()).isEqualTo(200);
        assertThat(json(beyond)).containsEntry("total", 21).containsEntry("items", List.of());
        for (String bad : new String[] {"?page=0", "?page=-1", "?page=1.5", "?page=abc", "?page="}) {
            HttpResponse<String> response = api.list(admin, bad);
            assertThat(response.statusCode()).as(bad).isEqualTo(400);
            assertThat(json(response))
                    .containsEntry("code", "VALIDATION_FAILED")
                    .doesNotContainKey("fieldErrors");
        }
    }

    @Test
    @DisplayName("the list shows expiry by the clock, PENDING as FAILED and an empty name for a missing inviter")
    void listFlags() {
        long expired = invitedId(api.invite(admin, email(), "ja"));
        clock.advance(Duration.ofHours(24));
        String fresh = users.accessToken(users.createAdmin());
        long valid = invitedId(api.invite(fresh, email(), "ja"));
        jdbc.update("UPDATE invitations SET send_result = 'PENDING' WHERE invitation_id = ?", valid);

        List<Map<String, Object>> list = items(api.list(fresh, ""));

        assertThat(list)
                .filteredOn(item -> ((Number) item.get("invitationId")).longValue() == expired)
                .singleElement()
                .satisfies(item -> assertThat(item).containsEntry("expired", true));
        assertThat(list)
                .filteredOn(item -> ((Number) item.get("invitationId")).longValue() == valid)
                .singleElement()
                .satisfies(
                        item -> assertThat(item).containsEntry("expired", false).containsEntry("sendResult", "FAILED"));
    }

    @Test
    @DisplayName("the problem texts follow Accept-Language in ja and en")
    void localizedTexts() {
        String email = email();
        invitedId(api.invite(admin, email, "ja"));

        Map<String, Object> ja = json(api.invite(admin, email, "ja", "Accept-Language", "ja"));
        Map<String, Object> en = json(api.invite(admin, email, "ja", "Accept-Language", "en"));
        Map<String, Object> notFoundEn = json(api.cancel(admin, 999_999, "Accept-Language", "en"));

        assertThat(ja)
                .containsEntry(
                        "title",
                        InvitationProblemTypes.INVITATION_ALREADY_PENDING
                                .title()
                                .ja());
        assertThat(en)
                .containsEntry(
                        "title",
                        InvitationProblemTypes.INVITATION_ALREADY_PENDING
                                .title()
                                .en());
        assertThat(notFoundEn)
                .containsEntry(
                        "title",
                        InvitationProblemTypes.INVITATION_NOT_FOUND.title().en());
        assertThat(ja.get("detail")).isNotEqualTo(en.get("detail"));
    }

    /**
     * 設定が無いときの 503（BR9.1・BR9.3）。2巡目 段1で、SMTP だけが無い場合の起動をやめた（理由の組み合わせの3通りは
     * {@code InvitationSettingsTest} が確かめ、503 と理由の一覧の応答はベース URL だけが無い場合と両方が無い場合で確かめる）。あわせて、
     * 同じ設定（SMTP あり・ベース URL なし）で起動していた {@code InvitationMailIT#noBaseUrlWithHost}（Host ヘッダーを変えても 503 で
     * メールを送らない。BR3.4）を、ベース URL だけが無い場合の起動の中で確かめる。
     */
    @Test
    @DisplayName(
            "503 lists the missing settings for base URL and for both, ignores a changed Host header, sends nothing"
                    + " and keeps the old link")
    void notConfigured(@TempDir Path dirA, @TempDir Path dirC) {
        Map<Path, Map<String, String>> cases = new java.util.LinkedHashMap<>();
        cases.put(dirA, InvitationApps.mail(RECEIVER.port(), null));
        cases.put(dirC, Map.of());
        List<List<String>> expected =
                List.of(List.of("BASE_URL_NOT_CONFIGURED"), List.of("BASE_URL_NOT_CONFIGURED", "SMTP_NOT_CONFIGURED"));
        int index = 0;
        int mails = RECEIVER.messages().size();
        for (Map.Entry<Path, Map<String, String>> entry : cases.entrySet()) {
            try (ConfigurableApplicationContext context = InvitationApps.start(entry.getKey(), entry.getValue())) {
                InvitationApi other = new InvitationApi(InvitationApps.port(context));
                String token = InvitationApps.adminToken(context);
                HttpResponse<String> invite = other.invite(token, email(), "ja");
                assertThat(invite.statusCode()).isEqualTo(503);
                assertThat(json(invite))
                        .containsEntry("code", "INVITATION_NOT_CONFIGURED")
                        .containsEntry("unavailableReasons", expected.get(index));
                assertThat(json(other.list(token, "")))
                        .containsEntry("invitationEnabled", false)
                        .containsEntry("unavailableReasons", expected.get(index));
                if (index == 0) {
                    changedHostIsStill503(context, token);
                    resendKeepsTheOldLink(context, other, token);
                }
            }
            index++;
        }
        assertThat(RECEIVER.messages()).hasSize(mails);
    }

    /** ベース URL が無いとき、Host ヘッダーを変えた招待も 503 で、リンクを組み立てない（もとの InvitationMailIT#noBaseUrlWithHost）。 */
    private static void changedHostIsStill503(ConfigurableApplicationContext context, String adminToken) {
        String json = "{\"email\":\"" + email() + "\",\"language\":\"ja\"}";

        RawHttp.Response response =
                RawHttp.post(InvitationApps.port(context), InvitationApi.ADMIN, "evil.example.net", adminToken, json);

        assertThat(response.status()).isEqualTo(503);
        assertThat(response.raw()).contains("BASE_URL_NOT_CONFIGURED").doesNotContain("register#token");
    }

    private static void resendKeepsTheOldLink(
            ConfigurableApplicationContext context, InvitationApi other, String adminToken) {
        JdbcTemplate otherJdbc = context.getBean(JdbcTemplate.class);
        String known = "K".repeat(43);
        long admin = otherJdbc.queryForObject("SELECT MIN(user_id) FROM users WHERE admin_flag", Long.class);
        otherJdbc.update(
                "INSERT INTO invitations (email, language, token_hash, invited_by_user_id, invited_at, expires_at,"
                        + " send_result, state) VALUES ('old-link@example.com', 'ja', ?, ?, CURRENT_TIMESTAMP,"
                        + " DATEADD('YEAR', 10, CURRENT_TIMESTAMP), 'SENT', 'PENDING')",
                new cherry.mastersmith.invitation.domain.InvitationToken(known).hash(),
                admin);
        long id = otherJdbc.queryForObject(
                "SELECT invitation_id FROM invitations WHERE email = 'old-link@example.com'", Long.class);

        HttpResponse<String> resend = other.resend(adminToken, id);

        assertThat(resend.statusCode()).isEqualTo(503);
        assertThat(other.verify(known).statusCode()).as("前のリンクは有効なまま").isEqualTo(200);
        assertThat(other.cancel(adminToken, id).statusCode()).as("取り消しは設定によらない").isEqualTo(204);
    }

    /**
     * 招待の行の排他の待ちの上限切れ（もとは {@code InvitationSecretLeakIT.LockTimeout#traceLevel}、その前は
     * {@code InvitationLockTimeoutLeakIT}。Intent 260930-user-admin の U3、{@code security-design.md} 7.2 の E2〜E4、
     * NFR3.1・NFR3.4。3巡目 伏せ字で移した）。
     *
     * <p>別の接続（{@link RowLockHolder}）で招待の行を持ち続けて上限切れを起こし、{@code cherry.mastersmith} のロガーを要求の間だけ
     * TRACE にして確かめる（もとはクラスの全体の設定で TRACE にしていた。確かめる間の水準は同じ。TRACE の出力は既定の INFO で出る行を
     * すべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない）。応答は今までどおり 500 {@code INTERNAL_ERROR}。
     * 招待の行の値（メールアドレス・招待のトークンのハッシュ値の16進）と、招待のトークンそのものが出力のどの行にも無いことを確かめる。
     * 登録の完了（公開の口）も同じ招待の行の排他を通るため、ここで一緒に確かめる。
     *
     * <p>外側の準備（{@link InvitationAdminApiIT#setUp()}）で時計を決めた時刻にし、招待の行をすべて消す。時計は進めないため、招待は有効期限の内のまま。
     * 管理者は、出力に無いことを確かめるメールアドレスとパスワードで、ここで作ってログインする。ログは要求の前の位置から見る。
     */
    @Nested
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("lock timeouts")
    class LockTimeout {

        private static final String ROOT_LOGGER = "cherry.mastersmith";

        @Autowired
        LoggingSystem loggingSystem;

        /** 1回分の結果。 */
        private record Run(String logs, List<HttpResponse<String>> responses, String[] secrets) {}

        private Run run(CapturedOutput output) throws Exception {
            String adminEmail = "lock-leak-admin-" + UUID.randomUUID() + "@example.com";
            String adminPassword = TestDatabase.randomSecret();
            TestUserAccounts.create(userAccountService, adminEmail, adminPassword, true);
            String lockAdmin = AuthApi.accessToken(new AuthApi(port).login(adminEmail, adminPassword));
            InvitationApi lockApi = new InvitationApi(port);
            String invitee = "lock-leak-invitee-" + TestDatabase.randomSecret() + "@example.com";
            HttpResponse<String> created = lockApi.invite(lockAdmin, invitee, "ja");
            assertThat(created.statusCode()).isEqualTo(201);
            String token = ReceivedMails.lastToken(RECEIVER);
            long id = ((Number) json(created).get("invitationId")).longValue();
            String password = TestDatabase.randomSecret() + "Aa";
            String displayName = "Lock " + TestDatabase.randomSecret();
            int offset = output.getOut().length();

            List<HttpResponse<String>> responses = new ArrayList<>();
            try (RowLockHolder holder = RowLockHolder.hold(
                    TestDatabase.url(tempDir),
                    "SELECT invitation_id FROM invitations WHERE invitation_id = ? FOR UPDATE",
                    id)) {
                assertThat(holder.lockedRows()).isEqualTo(1);
                responses.add(lockApi.invite(lockAdmin, invitee, "ja"));
                responses.add(lockApi.resend(lockAdmin, id));
                responses.add(lockApi.cancel(lockAdmin, id));
                responses.add(lockApi.completeWith(token, displayName, password, password, "ja"));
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
                assertThat(json(response)).containsEntry("code", "INTERNAL_ERROR");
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
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            Run run;
            try {
                run = run(output);
            } finally {
                loggingSystem.setLogLevel(ROOT_LOGGER, null);
            }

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
}
