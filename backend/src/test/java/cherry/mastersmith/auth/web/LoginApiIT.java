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
package cherry.mastersmith.auth.web;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.domain.RefreshTokenValue;
import cherry.mastersmith.auth.domain.RefreshTokenValues;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.auth.testsupport.AuthApiTestConfig;
import cherry.mastersmith.auth.testsupport.CountingPasswordEncoder;
import cherry.mastersmith.auth.testsupport.MutableClock;
import cherry.mastersmith.auth.testsupport.SqlStatementCounter;
import cherry.mastersmith.auth.testsupport.TestUserSuspension;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** ログインの API の結合テスト（FR4.1、FR4.5、FR7.1〜FR7.5、BR2.2〜BR2.8、BR3.1〜BR3.6、NFR4.1、NFR4.2）。 */
@InternalDbSpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "mastersmith.test-fixture.auth-protected=true",
            "spring.jpa.properties.hibernate.session_factory.statement_inspector="
                    + "cherry.mastersmith.auth.testsupport.SqlStatementCounter"
        })
@Import(AuthApiTestConfig.class)
class LoginApiIT {

    private static final String PASSWORD = "正しいパスワード-1234";

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    MutableClock clock;

    @Autowired
    CountingPasswordEncoder encoder;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    LoggingSystem loggingSystem;

    @Value("${spring.datasource.url}")
    String databaseUrl;

    private AuthApi api;

    private String email;

    @BeforeEach
    void setUp() {
        api = new AuthApi(port);
        clock.set(AuthApiTestConfig.START);
        email = "login-" + UUID.randomUUID() + "@example.com";
        TestUserAccounts.create(userAccountService, email, PASSWORD, true);
        encoder.takeMatchCount();
    }

    private int failures() {
        return jdbc.queryForObject(
                "SELECT s.consecutive_failures FROM login_attempt_states s JOIN users u ON u.user_id = s.subject_id"
                        + " WHERE u.email = ?",
                Integer.class,
                email);
    }

    private Map<String, Object> comparable(HttpResponse<String> response) {
        Map<String, Object> body = new HashMap<>(HttpTestClient.json(response));
        body.remove("traceId");
        body.remove("instance");
        body.put("statusCode", response.statusCode());
        return body;
    }

    @Test
    @DisplayName(
            "a successful login returns the token, the user and the refresh cookie and the token opens a protected API")
    void success() {
        HttpResponse<String> response = api.login(email, PASSWORD);

        assertThat(response.statusCode()).isEqualTo(200);
        Map<String, Object> body = HttpTestClient.json(response);
        assertThat(body).containsOnlyKeys("accessToken", "expiresAt", "user");
        assertThat(body)
                .extractingByKey("user")
                .isEqualTo(Map.of(
                        "email",
                        email,
                        "admin",
                        true,
                        "displayName",
                        TestUserAccounts.DISPLAY_NAME,
                        "language",
                        "ja",
                        "theme",
                        "system",
                        "fontSize",
                        "md"));
        assertThat(body.get("expiresAt").toString()).startsWith("2026-09-22T00:05:00");
        assertThat(response.body()).doesNotContain(PASSWORD);
        assertThat(AuthApi.setCookie(response))
                .hasValueSatisfying(cookie -> assertThat(cookie)
                        .contains("Path=/api/auth/session")
                        .contains("HttpOnly")
                        .contains("Secure")
                        .contains("SameSite=Strict")
                        .contains("Max-Age=86400"));
        assertThat(api.me(AuthApi.accessToken(response)).statusCode()).isEqualTo(200);
    }

    @Test
    @DisplayName("an empty email or password is rejected with 400 VALIDATION_FAILED without echoing the password")
    void validation() {
        HttpResponse<String> emptyEmail = api.login("", PASSWORD);
        HttpResponse<String> emptyPassword = api.login(email, "");

        assertThat(emptyEmail.statusCode()).isEqualTo(400);
        assertThat(HttpTestClient.json(emptyEmail)).containsEntry("code", "VALIDATION_FAILED");
        assertThat(emptyPassword.statusCode()).isEqualTo(400);
        assertThat(emptyPassword.body()).doesNotContain(PASSWORD);
    }

    @Test
    @DisplayName("the four failure paths return the same response and use the same statements and password checks")
    void failuresAreIndistinguishable() {
        List<Map<String, Object>> bodies = new ArrayList<>();
        List<List<String>> statements = new ArrayList<>();
        List<Integer> matches = new ArrayList<>();
        String lockedEmail = "locked-" + UUID.randomUUID() + "@example.com";
        TestUserAccounts.create(userAccountService, lockedEmail, PASSWORD, false);
        for (int i = 0; i < 5; i++) {
            api.login(lockedEmail, "まちがい");
        }
        encoder.takeMatchCount();

        List<Runnable> attempts = List.of(
                () -> record(bodies, statements, matches, "nobody-" + UUID.randomUUID() + "@example.com", PASSWORD),
                () -> record(bodies, statements, matches, email, "まちがったパスワード"),
                () -> record(bodies, statements, matches, lockedEmail, PASSWORD),
                () -> record(bodies, statements, matches, email, "あ".repeat(24) + "a"));
        attempts.forEach(Runnable::run);

        assertThat(bodies).allSatisfy(body -> assertThat(body).isEqualTo(bodies.getFirst()));
        assertThat(bodies.getFirst())
                .containsEntry("code", "AUTHENTICATION_FAILED")
                .containsEntry("statusCode", 401);
        assertThat(statements).allSatisfy(kinds -> assertThat(kinds).isEqualTo(statements.getFirst()));
        // 4つの失敗の経路で並びが同じであること（利用者の存在を推測できないこと）を確かめる。
        // 最後の insert audit_events は、確定の後に同じスレッドで行う U4 の監査の追記である。
        assertThat(statements.getFirst())
                .containsExactly(
                        "select users",
                        "select login_attempt_states for update",
                        "update login_attempt_states",
                        "insert audit_events");
        assertThat(matches).containsExactly(1, 1, 1, 1);
    }

    private void record(
            List<Map<String, Object>> bodies,
            List<List<String>> statements,
            List<Integer> matches,
            String loginEmail,
            String password) {
        SqlStatementCounter.start();
        HttpResponse<String> response = api.login(loginEmail, password);
        Map<String, List<String>> byThread = SqlStatementCounter.stop();
        bodies.add(comparable(response));
        assertThat(byThread).hasSize(1);
        statements.add(byThread.values().iterator().next());
        matches.add(encoder.takeMatchCount());
    }

    @Test
    @DisplayName("suspended logins look exactly like a wrong password: same response, statements and password checks")
    void suspendedLoginsAreIndistinguishable() {
        TestUserSuspension suspension = new TestUserSuspension(
                new TransactionTemplate(transactionManager), userAccountService, revocationService);
        String suspendedEmail = "suspended-" + UUID.randomUUID() + "@example.com";
        suspension.suspend(TestUserAccounts.create(userAccountService, suspendedEmail, PASSWORD, false));
        String lockedEmail = "suspended-locked-" + UUID.randomUUID() + "@example.com";
        long lockedId = TestUserAccounts.create(userAccountService, lockedEmail, PASSWORD, false);
        for (int i = 0; i < 5; i++) {
            api.login(lockedEmail, "まちがい");
        }
        suspension.suspend(lockedId);
        String noRowEmail = "suspended-norow-" + UUID.randomUUID() + "@example.com";
        long noRowId = TestUserAccounts.create(userAccountService, noRowEmail, PASSWORD, false);
        jdbc.update("DELETE FROM login_attempt_states WHERE subject_id = ?", noRowId);
        suspension.suspend(noRowId);
        String wrongNoRowEmail = "wrong-norow-" + UUID.randomUUID() + "@example.com";
        long wrongNoRowId = TestUserAccounts.create(userAccountService, wrongNoRowEmail, PASSWORD, false);
        jdbc.update("DELETE FROM login_attempt_states WHERE subject_id = ?", wrongNoRowId);
        encoder.takeMatchCount();

        List<Map<String, Object>> bodies = new ArrayList<>();
        List<List<String>> statements = new ArrayList<>();
        List<Integer> matches = new ArrayList<>();
        record(bodies, statements, matches, email, "まちがったパスワード");
        record(bodies, statements, matches, suspendedEmail, PASSWORD);
        record(bodies, statements, matches, suspendedEmail, "まちがったパスワード");
        record(bodies, statements, matches, lockedEmail, PASSWORD);
        List<Map<String, Object>> noRowBodies = new ArrayList<>();
        List<List<String>> noRowStatements = new ArrayList<>();
        List<Integer> noRowMatches = new ArrayList<>();
        record(noRowBodies, noRowStatements, noRowMatches, wrongNoRowEmail, "まちがったパスワード");
        record(noRowBodies, noRowStatements, noRowMatches, noRowEmail, PASSWORD);

        assertThat(bodies).allSatisfy(body -> assertThat(body).isEqualTo(bodies.getFirst()));
        assertThat(noRowBodies).allSatisfy(body -> assertThat(body).isEqualTo(bodies.getFirst()));
        assertThat(bodies.getFirst())
                .containsEntry("code", "AUTHENTICATION_FAILED")
                .containsEntry("statusCode", 401);
        assertThat(bodies.toString()).doesNotContain("SUSPENDED");
        assertThat(statements).allSatisfy(kinds -> assertThat(kinds).isEqualTo(statements.getFirst()));
        assertThat(statements.getFirst())
                .containsExactly(
                        "select users",
                        "select login_attempt_states for update",
                        "update login_attempt_states",
                        "insert audit_events");
        // 行が無い場合は、行を作ってやり直す文を含めて、パスワードの誤り（行なし）と同じ並びになる。
        assertThat(noRowStatements.getLast()).isEqualTo(noRowStatements.getFirst());
        assertThat(noRowStatements.getFirst()).contains("update login_attempt_states", "insert audit_events");
        assertThat(matches).containsExactly(1, 1, 1, 1);
        assertThat(noRowMatches).containsExactly(1, 1);
    }

    @Test
    @DisplayName("four failures do not lock, the fifth locks, and a correct password is then rejected")
    void lockThreshold() {
        for (int i = 0; i < 4; i++) {
            assertThat(api.login(email, "まちがい").statusCode()).isEqualTo(401);
        }
        assertThat(failures()).isEqualTo(4);
        assertThat(api.login(email, PASSWORD).statusCode()).isEqualTo(200);
        assertThat(failures()).isZero();

        for (int i = 0; i < 5; i++) {
            api.login(email, "まちがい");
        }

        assertThat(failures()).isEqualTo(5);
        assertThat(api.login(email, PASSWORD).statusCode()).isEqualTo(401);
    }

    @Test
    @DisplayName("after the lock duration a correct password succeeds again and resets the failures")
    void unlockAfterDuration() {
        for (int i = 0; i < 5; i++) {
            api.login(email, "まちがい");
        }

        clock.advance(Duration.ofMinutes(30));

        assertThat(api.login(email, PASSWORD).statusCode()).isEqualTo(200);
        assertThat(failures()).isZero();
    }

    /**
     * 行の排他の待ちの上限切れ（もとは {@code AuthSecretLeakIT.LockTimeout}。3巡目 伏せ字で移した。Intent 260930-user-admin の U3、
     * {@code security-design.md} 7.2 の E1、{@code infrastructure-specification.md} 6.2、NFR3.1・NFR3.4）。
     *
     * <p>別の接続（{@link RowLockHolder}）で行を持ち続けて上限切れを起こし、{@code cherry.mastersmith} のロガーを TRACE（メソッドの
     * 呼び出しの追跡が有効）にして確かめる。TRACE の出力は既定の INFO で出る行をすべて含み、本体にログの水準で分かれる経路は無いため、
     * INFO の場合は別に流さない。
     *
     * <ul>
     *   <li>実在の利用者のログイン（ロックの状態の行の排他の読み取り E1）
     *   <li>ダミーの行の8つをすべて持ったときの存在しないメールアドレスのログイン（E1 の代わりの道。計画 9節の Q-G）
     *   <li>トークンの更新の書き込み（リフレッシュトークンの行を持ったとき。書き込みの問い合わせの中央の手当て）
     * </ul>
     *
     * <p>どれも応答は今までどおり 500 {@code INTERNAL_ERROR}。行の値は見分けやすい値（解除の予定の時刻・トークンのハッシュ）で入れ、
     * 出力のどの行にも無いことを確かめる。読み取りの排他の経路は WARN に排他の種類とクラスの名前を出し、想定外の誤りの ERROR は要求ごとに
     * 1件で、原因の連なりを持たない。
     */
    @Nested
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("lock timeouts")
    class LockTimeout {

        private static final String ROOT_LOGGER = "cherry.mastersmith";

        /** 利用者の行に入れる見分けやすい解除の予定の時刻（過去のためロックは効かない）。 */
        private static final Instant USER_LOCKED_UNTIL = Instant.parse("2001-02-03T04:05:06Z");

        /** ダミーの行に入れる見分けやすい解除の予定の時刻。 */
        private static final Instant DUMMY_LOCKED_UNTIL = Instant.parse("2002-03-04T05:06:07Z");

        /** 1回分の結果。 */
        private record Run(String logs, List<HttpResponse<String>> responses, String[] secrets) {}

        private Run run(CapturedOutput output) throws Exception {
            String lockEmail = "lock-leak-" + UUID.randomUUID() + "@example.com";
            long userId = TestUserAccounts.create(userAccountService, lockEmail, PASSWORD, false);
            String cookie = AuthApi.cookieValue(api.login(lockEmail, PASSWORD));
            jdbc.update(
                    "UPDATE login_attempt_states SET consecutive_failures = 3, locked_until = ? WHERE subject_id = ?",
                    Timestamp.from(USER_LOCKED_UNTIL),
                    userId);
            List<Map<String, Object>> dummies =
                    jdbc.queryForList("SELECT subject_id, consecutive_failures, locked_until FROM login_attempt_states"
                            + " WHERE subject_id < 0");
            jdbc.update(
                    "UPDATE login_attempt_states SET locked_until = ? WHERE subject_id < 0",
                    Timestamp.from(DUMMY_LOCKED_UNTIL));
            byte[] tokenHash = RefreshTokenValues.hash(new RefreshTokenValue(cookie));
            int offset = output.getOut().length();

            List<HttpResponse<String>> responses = new ArrayList<>();
            try (RowLockHolder holder = RowLockHolder.hold(
                    databaseUrl,
                    "SELECT subject_id FROM login_attempt_states WHERE subject_id = ? FOR UPDATE",
                    userId)) {
                assertThat(holder.lockedRows()).isEqualTo(1);
                responses.add(api.login(lockEmail, PASSWORD));
            }
            try (RowLockHolder holder = RowLockHolder.hold(
                    databaseUrl, "SELECT subject_id FROM login_attempt_states WHERE subject_id < 0 FOR UPDATE")) {
                assertThat(holder.lockedRows()).isEqualTo(8);
                responses.add(api.login("lock-leak-nobody-" + UUID.randomUUID() + "@example.com", PASSWORD));
            }
            try (RowLockHolder holder = RowLockHolder.hold(
                    databaseUrl, "SELECT token_id FROM refresh_tokens WHERE token_hash = ? FOR UPDATE", tokenHash)) {
                assertThat(holder.lockedRows()).isEqualTo(1);
                responses.add(api.refresh(cookie, api.origin()));
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            for (Map<String, Object> dummy : dummies) {
                jdbc.update(
                        "UPDATE login_attempt_states SET consecutive_failures = ?, locked_until = ? WHERE subject_id = ?",
                        dummy.get("consecutive_failures"),
                        dummy.get("locked_until"),
                        dummy.get("subject_id"));
            }
            String hex = HexFormat.of().formatHex(tokenHash);
            String[] secrets = {"2001-02-03", "2002-03-04", hex, hex.toUpperCase(Locale.ROOT), lockEmail, cookie};
            return new Run(logs, responses, secrets);
        }

        private static void assertNoLeak(Run run) {
            assertThat(run.responses()).extracting(HttpResponse::statusCode).containsExactly(500, 500, 500);
            for (HttpResponse<String> response : run.responses()) {
                assertThat(HttpTestClient.json(response)).containsEntry("code", "INTERNAL_ERROR");
                assertThat(response.body()).doesNotContain(run.secrets());
            }
            JsonLogRecords.assertContainsNoSecret(run.logs(), run.secrets());
            assertThat(run.logs()).doesNotContain("MVStoreException");
            List<Map<String, Object>> records = JsonLogRecords.parse(run.logs());
            assertThat(records)
                    .filteredOn(r -> "WARN".equals(r.get("level")) && "LOGIN_ATTEMPT_ROW".equals(r.get("lockKind")))
                    .as("読み取りの排他の経路は WARN に排他の種類とクラスの名前を出す")
                    .hasSize(2)
                    .allSatisfy(r -> assertThat(r).containsKey("exceptionClass").doesNotContainKey("exception"));
            List<Map<String, Object>> errors = records.stream()
                    .filter(r -> "ERROR".equals(r.get("level")))
                    .filter(r -> String.valueOf(r.get("logger")).endsWith("GlobalExceptionHandler"))
                    .toList();
            assertThat(errors).as("想定外の誤りの ERROR は要求ごとに1件").hasSize(3);
            assertThat(errors)
                    .allSatisfy(
                            r -> assertThat(String.valueOf(r.get("exception"))).doesNotContain("Caused by"));
            assertThat(errors.subList(0, 2))
                    .allSatisfy(r -> assertThat(String.valueOf(r.get("exception")))
                            .startsWith("cherry.mastersmith.common.persistence.RowLockUnavailableException"));
            assertThat(errors.get(2)).containsKey("exceptionClass").doesNotContainKey("exception");
        }

        @Test
        @DisplayName("with TRACE, lock timeouts of login, dummy-row login and token refresh leak no row value")
        void traceLevel(CapturedOutput output) throws Exception {
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            Run run;
            try {
                run = run(output);
            } finally {
                loggingSystem.setLogLevel(ROOT_LOGGER, null);
            }

            assertNoLeak(run);
            assertThat(run.logs()).as("メソッドの呼び出しの追跡が有効").contains("ENTER LoginService#login");
            assertThat(run.logs()).contains("EXCEPTION LoginAttemptStateRepository#lockForUpdate");
        }
    }
}
