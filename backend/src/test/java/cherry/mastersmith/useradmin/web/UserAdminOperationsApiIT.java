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
package cherry.mastersmith.useradmin.web;

import static cherry.mastersmith.common.testsupport.HttpTestClient.json;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.auth.testsupport.MutableClock;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.MeApi;
import cherry.mastersmith.useradmin.testsupport.UserAdminApi;
import cherry.mastersmith.useradmin.testsupport.UserAdminFixtures;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * 5つの管理の操作の API（{@code POST /api/admin/users/{userId}/grant-admin}・{@code revoke-admin}・{@code suspend}・{@code resume}・
 * {@code reset-login-failures}、Intent 260930-user-admin の U3、契約 C3、BR2.3・BR2.7・BR4.1〜BR4.6・BR7.1、NFR1.1〜NFR1.3・
 * NFR3.3・NFR8.1）の結合テスト。team.md の必須のテスト（管理者の印の変更）を含む。管理の API の認可（team.md の必須のテスト）は、
 * 段4（テストの見直し）で {@link UserAdminAuthorizationApiIT} の表へ移した。
 *
 * <p>API の1件ずつの操作では、操作する管理者自身が有効な管理者のため、最後の有効な管理者の拒否は起きない（業務処理を直接呼ぶ
 * {@code UserAdminOperationsIT}・同時の重なりの {@code UserAdminConcurrencyIT} で確かめる）。
 */
@AuthApiSpringBootTest
class UserAdminOperationsApiIT {

    private static final List<String> ACTIONS =
            List.of("grant-admin", "revoke-admin", "suspend", "resume", "reset-login-failures");

    private static final String USER_ADMIN_EVENTS = "SELECT COUNT(*) FROM audit_events WHERE event_type IN"
            + " ('USER_ADMIN_GRANTED', 'USER_ADMIN_REVOKED', 'USER_SUSPENDED', 'USER_RESUMED', 'LOGIN_FAILURES_RESET')";

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    MutableClock clock;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    LoggingSystem loggingSystem;

    @Value("${spring.datasource.url}")
    String databaseUrl;

    private UserAdminApi api;

    private AuthApi auth;

    private UserAdminFixtures fixtures;

    private long adminId;

    private String admin;

    @BeforeEach
    void setUp() {
        api = new UserAdminApi(port);
        auth = new AuthApi(port);
        fixtures = new UserAdminFixtures(userAccountService, revocationService, transactionManager, jdbc, port);
        String email = email("admin");
        adminId = fixtures.create(email, "操作 管理者", true);
        admin = fixtures.login(email);
    }

    private static String email(String label) {
        return label + "-" + UserAdminFixtures.marker() + "@example.com";
    }

    private long user(String label, boolean isAdmin) {
        return fixtures.create(email(label), "対象 " + label, isAdmin);
    }

    private String emailOf(long userId) {
        return jdbc.queryForObject("SELECT email FROM users WHERE user_id = ?", String.class, userId);
    }

    private int userAdminEvents() {
        Integer count = jdbc.queryForObject(USER_ADMIN_EVENTS, Integer.class);
        return count == null ? 0 : count;
    }

    private static void assertCode(HttpResponse<String> response, int status, String code) {
        assertThat(response.statusCode()).as(response.uri().getPath()).isEqualTo(status);
        assertThat(json(response)).as(response.uri().getPath()).containsEntry("code", code);
    }

    @Test
    @DisplayName("each of the five operations answers 204 without a body and changes only its own column")
    void successes() {
        long target = user("target", false);
        int tokens = fixtures.activeRefreshTokens(target);
        Map<String, Object> before = fixtures.userColumns(target);

        HttpResponse<String> grant = api.operate(admin, target, "grant-admin");
        assertThat(fixtures.userColumns(target)).containsEntry("ADMIN_FLAG", true);
        HttpResponse<String> revoke = api.operate(admin, target, "revoke-admin");
        assertThat(fixtures.userColumns(target)).isEqualTo(before);
        assertThat(fixtures.activeRefreshTokens(target))
                .as("印の操作はトークンに触れない（AC2.1.2）")
                .isEqualTo(tokens);
        HttpResponse<String> suspend = api.operate(admin, target, "suspend");
        assertThat(fixtures.userColumns(target)).containsEntry("SUSPENDED", true);
        HttpResponse<String> resume = api.operate(admin, target, "resume");
        assertThat(fixtures.userColumns(target)).isEqualTo(before);
        fixtures.lockState(target, 5, clock.instant().plus(Duration.ofMinutes(15)));
        HttpResponse<String> reset = api.operate(admin, target, "reset-login-failures");

        for (HttpResponse<String> response : List.of(grant, revoke, suspend, resume, reset)) {
            assertThat(response.statusCode()).as(response.uri().getPath()).isEqualTo(204);
            assertThat(response.body()).isEmpty();
        }
        assertThat(fixtures.lockColumns(target))
                .containsEntry("CONSECUTIVE_FAILURES", 0)
                .containsEntry("LOCKED_UNTIL", null);
        assertThat(fixtures.userColumns(target)).isEqualTo(before);
    }

    @Test
    @DisplayName("business rejections answer the code of the reason, change nothing and carry no user values")
    void rejections() {
        String self = String.valueOf(adminId);
        long suspendedMember = user("suspended-member", false);
        long suspendedAdmin = user("suspended-admin", true);
        fixtures.suspend(suspendedMember);
        fixtures.suspend(suspendedAdmin);
        long member = user("member", false);
        long otherAdmin = user("other-admin", true);
        Map<String, Object> memberBefore = fixtures.userColumns(member);
        Map<String, Object> adminBefore = fixtures.userColumns(otherAdmin);
        Map<String, Object> suspendedBefore = fixtures.userColumns(suspendedMember);

        for (String action : List.of("grant-admin", "revoke-admin", "suspend", "resume")) {
            assertCode(api.operate(admin, self, action), 409, "USER_ADMIN_SELF_OPERATION");
        }
        assertCode(api.operate(admin, self, "reset-login-failures"), 409, "USER_ADMIN_NO_CHANGE");
        assertCode(api.operate(admin, suspendedMember, "grant-admin"), 409, "USER_ADMIN_TARGET_SUSPENDED");
        assertCode(api.operate(admin, suspendedAdmin, "revoke-admin"), 409, "USER_ADMIN_TARGET_SUSPENDED");
        assertCode(api.operate(admin, otherAdmin, "grant-admin"), 409, "USER_ADMIN_NO_CHANGE");
        assertCode(api.operate(admin, member, "revoke-admin"), 409, "USER_ADMIN_NO_CHANGE");
        assertCode(api.operate(admin, suspendedMember, "suspend"), 409, "USER_ADMIN_NO_CHANGE");
        assertCode(api.operate(admin, member, "resume"), 409, "USER_ADMIN_NO_CHANGE");
        assertCode(api.operate(admin, member, "reset-login-failures"), 409, "USER_ADMIN_NO_CHANGE");
        assertThat(fixtures.lockColumns(member))
                .containsEntry("CONSECUTIVE_FAILURES", 0)
                .containsEntry("LOCKED_UNTIL", null);

        assertThat(fixtures.userColumns(member)).isEqualTo(memberBefore);
        assertThat(fixtures.userColumns(otherAdmin)).isEqualTo(adminBefore);
        assertThat(fixtures.userColumns(suspendedMember)).isEqualTo(suspendedBefore);
        assertThat(fixtures.userColumns(adminId))
                .containsEntry("ADMIN_FLAG", true)
                .containsEntry("SUSPENDED", false);

        HttpResponse<String> named = api.operate(admin, member, "revoke-admin");
        assertThat(named.body()).doesNotContain(emailOf(member)).doesNotContain("対象 member");
        for (String key : new String[] {"title", "detail"}) {
            assertThat((String) json(named).get(key)).doesNotContain(String.valueOf(member));
        }
    }

    @Test
    @DisplayName("an unknown user is 404 USER_NOT_FOUND for every operation, a non number is 400, in ja and en")
    void unknownAndMalformedUsers() {
        for (String action : ACTIONS) {
            for (String userId : List.of(String.valueOf(Long.MAX_VALUE), "0", "-5")) {
                assertCode(api.operate(admin, userId, action), 404, "USER_NOT_FOUND");
            }
            for (String userId : List.of("abc", "99999999999999999999", "1.5")) {
                assertCode(api.operate(admin, userId, action), 400, "VALIDATION_FAILED");
            }
        }

        HttpResponse<String> ja = api.operate(admin, Long.MAX_VALUE, "suspend");
        HttpResponse<String> en = api.operate(admin, Long.MAX_VALUE, "suspend", "Accept-Language", "en-US,en;q=0.9");
        HttpResponse<String> conflictEn = api.operate(admin, adminId, "suspend", "Accept-Language", "en-US,en;q=0.9");
        assertThat(json(ja)).containsEntry("title", "利用者が見つかりません");
        assertThat(json(en)).containsEntry("title", "User not found");
        assertThat(json(conflictEn)).containsEntry("title", "This operation cannot be applied to yourself");
        assertThat(json(api.operate(admin, adminId, "suspend"))).containsEntry("title", "自分自身には行えない操作です");
    }

    @Test
    @DisplayName("granting and revoking switch the next admin request between 200 and 403 without revoking tokens")
    void flagChangeTakesEffectOnTheNextRequest() {
        String targetEmail = email("promoted");
        long target = fixtures.create(targetEmail, "昇格 花子", false);
        HttpResponse<String> login = auth.login(targetEmail, UserAdminFixtures.PASSWORD);
        String token = AuthApi.accessToken(login);
        String cookie = AuthApi.cookieValue(login);
        MeApi me = new MeApi(port);

        assertCode(api.list(token, ""), 403, "ACCESS_DENIED");
        assertThat(api.operate(admin, target, "grant-admin").statusCode()).isEqualTo(204);
        assertThat(api.list(token, "").statusCode()).as("印を付けた直後の次の要求").isEqualTo(200);
        assertThat(api.operate(admin, target, "revoke-admin").statusCode()).isEqualTo(204);
        assertCode(api.list(token, ""), 403, "ACCESS_DENIED");

        assertThat(me.getPreferences(token).statusCode())
                .as("外す前に出したアクセストークンは無効にならない（管理の API だけが 403）")
                .isEqualTo(200);
        assertThat(fixtures.activeRefreshTokens(target)).isEqualTo(1);
        assertThat(auth.refresh(cookie, auth.origin()).statusCode()).isEqualTo(200);
        assertCode(api.operate(admin, adminId, "revoke-admin"), 409, "USER_ADMIN_SELF_OPERATION");
        assertThat(api.list(admin, "").statusCode()).isEqualTo(200);
    }

    @Test
    @DisplayName(
            "right after revoking, the next admin request of that user is 403 and both are audited in order (FR5.1)")
    void revokeThenForbiddenIsAudited() {
        String targetEmail = email("revoked");
        long target = fixtures.create(targetEmail, "降格 太郎", true);
        String token = fixtures.login(targetEmail);
        assertThat(api.list(token, "").statusCode()).as("印がある間は管理の API を使える").isEqualTo(200);
        Integer before = jdbc.queryForObject("SELECT COUNT(*) FROM audit_events", Integer.class);

        assertThat(api.operate(admin, target, "revoke-admin").statusCode()).isEqualTo(204);
        assertCode(api.list(token, ""), 403, "ACCESS_DENIED");

        List<Map<String, Object>> added = jdbc.queryForList(
                "SELECT event_type, result, failure_reason, actor_user_id, target_user_id, request_path"
                        + " FROM audit_events ORDER BY audit_event_id OFFSET ? ROWS",
                before);
        assertThat(added).as("印を外した操作の行と、続く 403 の行だけが順に残る").hasSize(2);
        assertThat(added.get(0))
                .containsEntry("EVENT_TYPE", "USER_ADMIN_REVOKED")
                .containsEntry("RESULT", "SUCCESS")
                .containsEntry("FAILURE_REASON", null)
                .containsEntry("ACTOR_USER_ID", adminId)
                .containsEntry("TARGET_USER_ID", target);
        assertThat(added.get(1).get("EVENT_TYPE") + " " + added.get(1).get("FAILURE_REASON") + " "
                        + added.get(1).get("REQUEST_PATH"))
                .isEqualTo("ACCESS_DENIED NOT_ADMIN " + UserAdminApi.PATH);
        assertThat(added.get(1)).containsEntry("RESULT", "FAILURE");
    }

    @Test
    @DisplayName("suspending revokes every refresh token of the user and resuming does not bring them back")
    void suspendRevokesRefreshTokens() {
        String targetEmail = email("suspended");
        long target = fixtures.create(targetEmail, "停止 次郎", false);
        String first = AuthApi.cookieValue(auth.login(targetEmail, UserAdminFixtures.PASSWORD));
        String second = AuthApi.cookieValue(auth.login(targetEmail, UserAdminFixtures.PASSWORD));
        assertThat(fixtures.activeRefreshTokens(target)).isEqualTo(2);

        assertThat(api.operate(admin, target, "suspend").statusCode()).isEqualTo(204);
        assertThat(fixtures.activeRefreshTokens(target)).isZero();
        for (String cookie : List.of(first, second)) {
            assertCode(auth.refresh(cookie, auth.origin()), 401, "REFRESH_FAILED");
        }

        assertThat(api.operate(admin, target, "resume").statusCode()).isEqualTo(204);
        assertThat(fixtures.activeRefreshTokens(target)).isZero();
        for (String cookie : List.of(first, second)) {
            assertCode(auth.refresh(cookie, auth.origin()), 401, "REFRESH_FAILED");
        }
        assertThat(auth.login(targetEmail, UserAdminFixtures.PASSWORD).statusCode())
                .as("停止を解いた後はログインし直せる")
                .isEqualTo(200);
    }

    /**
     * 5つの操作のそれぞれの行の排他の待ちの上限切れ（別の接続で行を持ち続ける。もとは {@code UserAdminSecretLeakIT#operationsTraceLevel}
     * の上限切れの確かめで、その前は {@code UserAdminBusyApiIT}。3巡目 伏せ字で移した。Intent 260930-user-admin の U3、BR3.5、
     * AC4.1.11、NFR4.3・NFR4.4、コード生成のレビューの R-01、SD-5、Intent 261004-safety-carryover の FR3.1）。
     *
     * <p>上限切れのそれぞれで、409 {@code USER_ADMIN_BUSY}（500 にならない）、かかった時間が上限 3000 ミリ秒以上（リフレッシュトークンの
     * 書き込みの待ちは H2 の既定の約 2 秒のため、待ったことだけを 1000 ミリ秒以上で見る）、利用者の行・ロックの状態の行・監査が変わらない
     * こと、応答の本文に例外の名前と対象の ID が無いことを確かめる。止める操作では、ログイン済みの対象のリフレッシュトークンが無効に
     * ならないこと（利用者の行を持たれた場合とトークンの行を持たれた場合）と、行を放した後は止められることも確かめる。ログは
     * {@code cherry.mastersmith} と Spring Data の repository のロガーを TRACE にして取り込み、上限切れの WARN が2行（排他の種類と
     * クラスの名前、code）で同じトレースID になり、アプリの外の WARN は Hibernate の誤りのロガーの行だけで、アプリの ERROR が無いこと、
     * 排他されていた行の値（解除の予定の時刻・トークンのハッシュ）と個人に関する値が出力と応答に無いことを確かめる。
     */
    @Nested
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("lock timeouts")
    class Busy {

        private static final String ROOT_LOGGER = "cherry.mastersmith";

        /** Spring Data の repository の追跡のロガー（追跡は対象の実体のクラスの名前のロガーで出るため）。 */
        private static final String SPRING_DATA_LOGGER = "org.springframework.data.jpa.repository.support";

        /** Hibernate の誤りのロガー（Hibernate 7.4。誤りの番号と SQLState、値の無い SQL の文を WARN に出す）。 */
        private static final String HIBERNATE_ERROR_LOGGER = "org.hibernate.orm.jdbc.error";

        private static final String HOLD_USER = "SELECT user_id FROM users WHERE user_id = ? FOR UPDATE";

        private static final String HOLD_REFRESH_TOKENS =
                "SELECT token_id FROM refresh_tokens WHERE user_id = ? FOR UPDATE";

        private static final String HOLD_LOCK_STATE =
                "SELECT subject_id FROM login_attempt_states WHERE subject_id = ? FOR UPDATE";

        /** 排他されていた行の値に見立てた、見分けやすい解除の予定の時刻。 */
        private static final Instant LOCKED_UNTIL = Instant.parse("2031-07-13T05:43:21Z");

        private static final String LOCKED_UNTIL_TEXT = "2031-07-13";

        /** 行の排他の読み取りの待ちの上限（ミリ秒。NFR4.4。待ちの上限は変えない）。 */
        private static final long LOCK_TIMEOUT_MILLIS = 3000;

        /**
         * 書き込みの問い合わせ（リフレッシュトークンの無効化の更新）の待ちの下限の確かめに使う値。待ちの上限は H2 の既定（設定ではない。
         * B4 の Step 25 の実測で約 2 秒）で、行の排他の読み取りの 3000 ミリ秒より短いため、待ったことだけを確かめる。
         */
        private static final long WRITE_WAIT_MIN_MILLIS = 1000;

        private int auditCount() {
            Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM audit_events", Integer.class);
            return count == null ? 0 : count;
        }

        private String hashOf(long userId) {
            return jdbc.queryForObject("SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
        }

        /**
         * 別の接続で対象の行を持ち続けたまま操作を送り、409 {@code USER_ADMIN_BUSY} と、待った時間・状態・監査が変わらないことを確かめる。
         */
        private HttpResponse<String> busy(long target, String action, String holdSql, long minWaitMillis)
                throws SQLException {
            Map<String, Object> before = fixtures.userColumns(target);
            Map<String, Object> lockBefore = fixtures.lockColumns(target);
            int audit = auditCount();
            HttpResponse<String> response;
            long elapsedMillis;
            try (RowLockHolder holder = RowLockHolder.hold(databaseUrl, holdSql, target)) {
                assertThat(holder.lockedRows()).isEqualTo(1);
                long start = System.nanoTime();
                response = api.operate(admin, target, action);
                elapsedMillis = Duration.ofNanos(System.nanoTime() - start).toMillis();
            }

            assertThat(response.statusCode()).as(action).isEqualTo(409);
            Map<String, Object> body = json(response);
            assertThat(body).as(action).containsEntry("code", "USER_ADMIN_BUSY");
            assertThat(elapsedMillis).as(action + " は上限まで待つ").isGreaterThanOrEqualTo(minWaitMillis);
            assertThat(response.body()).as(action).doesNotContain("Timeout");
            for (String key : new String[] {"title", "detail"}) {
                assertThat((String) body.get(key)).as(action).doesNotContain(String.valueOf(target));
            }
            assertThat(fixtures.userColumns(target)).as(action).isEqualTo(before);
            assertThat(fixtures.lockColumns(target)).as(action).isEqualTo(lockBefore);
            assertThat(auditCount()).as(action + " は監査を残さない").isEqualTo(audit);
            return response;
        }

        @Test
        @DisplayName("with TRACE each operation waits for a held row, answers 409 USER_ADMIN_BUSY, changes nothing and"
                + " logs two linked warnings without a row value")
        void lockTimeouts(CapturedOutput output) throws SQLException {
            String[] emails = new String[6];
            String[] names = new String[6];
            for (int i = 0; i < emails.length; i++) {
                emails[i] = "leak-op-" + TestDatabase.randomSecret() + "@example.com";
                names[i] = "Op " + TestDatabase.randomSecret();
            }
            long member = fixtures.create(emails[0], names[0], false);
            long adminTarget = fixtures.create(emails[1], names[1], true);
            long suspended = fixtures.create(emails[2], names[2], false);
            fixtures.suspend(suspended);
            long locked = fixtures.create(emails[3], names[3], false);
            // 止める操作のリフレッシュトークンの書き込みの上限切れ（コード生成のレビューの R-01）の対象。ログインしてトークンを1件持たせる。
            long tokenOwner = fixtures.create(emails[4], names[4], false);
            fixtures.login(emails[4]);
            // 利用者の行を持たれた止める操作の対象。ログインしてトークンを1件持たせ、上限切れで無効にならないことを確かめる。
            long suspendTarget = fixtures.create(emails[5], names[5], false);
            fixtures.login(emails[5]);
            assertThat(fixtures.activeRefreshTokens(tokenOwner)).isEqualTo(1);
            assertThat(fixtures.activeRefreshTokens(suspendTarget)).isEqualTo(1);
            fixtures.lockState(member, 4, LOCKED_UNTIL);
            fixtures.lockState(locked, 4, LOCKED_UNTIL);
            List<String> secrets = new ArrayList<>(List.of(emails));
            secrets.addAll(List.of(names));
            for (long userId : new long[] {member, adminTarget, suspended, locked, tokenOwner, suspendTarget}) {
                secrets.add(hashOf(userId));
            }
            for (long owner : new long[] {tokenOwner, suspendTarget}) {
                for (byte[] tokenHash : jdbc.queryForList(
                        "SELECT token_hash FROM refresh_tokens WHERE user_id = ?", byte[].class, owner)) {
                    String hex = HexFormat.of().formatHex(tokenHash);
                    secrets.add(hex);
                    secrets.add(hex.toUpperCase(Locale.ROOT));
                }
            }
            secrets.add(emailOf(adminId));
            secrets.add(LOCKED_UNTIL_TEXT);
            int offset = output.getOut().length();
            int errOffset = output.getErr().length();

            List<HttpResponse<String>> busy = new ArrayList<>();
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            loggingSystem.setLogLevel(SPRING_DATA_LOGGER, LogLevel.TRACE);
            try {
                busy.add(busy(member, "grant-admin", HOLD_USER, LOCK_TIMEOUT_MILLIS));
                busy.add(busy(adminTarget, "revoke-admin", HOLD_USER, LOCK_TIMEOUT_MILLIS));
                busy.add(busy(suspendTarget, "suspend", HOLD_USER, LOCK_TIMEOUT_MILLIS));
                busy.add(busy(suspended, "resume", HOLD_USER, LOCK_TIMEOUT_MILLIS));
                busy.add(busy(locked, "reset-login-failures", HOLD_LOCK_STATE, LOCK_TIMEOUT_MILLIS));
                busy.add(busy(tokenOwner, "suspend", HOLD_REFRESH_TOKENS, WRITE_WAIT_MIN_MILLIS));
            } finally {
                loggingSystem.setLogLevel(ROOT_LOGGER, null);
                loggingSystem.setLogLevel(SPRING_DATA_LOGGER, null);
            }
            assertThat(fixtures.activeRefreshTokens(suspendTarget))
                    .as("利用者の行を持たれた止める操作はトークンを無効にしない")
                    .isEqualTo(1);
            assertThat(fixtures.activeRefreshTokens(tokenOwner))
                    .as("停止の書き換えとトークンの無効化のどちらも巻き戻る")
                    .isEqualTo(1);
            assertThat(busy).extracting(HttpResponse::statusCode).containsOnly(409);
            String logs = output.getOut().substring(offset) + output.getErr().substring(errOffset);

            // 行を放した後は止められる（R-01。確かめの範囲の外の要求）。
            assertThat(api.operate(admin, tokenOwner, "suspend").statusCode())
                    .as("行を放した後は止められる")
                    .isEqualTo(204);
            assertThat(fixtures.activeRefreshTokens(tokenOwner)).isZero();

            String[] secretValues = secrets.toArray(String[]::new);
            JsonLogRecords.assertContainsNoSecret(logs, secretValues);
            assertThat(logs).doesNotContain("$2a$").doesNotContain("MVStoreException");
            for (HttpResponse<String> response : busy) {
                assertThat(response.body())
                        .doesNotContain(secretValues)
                        .doesNotContain("$2a$")
                        .doesNotContainIgnoringCase("hash")
                        .doesNotContainIgnoringCase("consecutive")
                        .doesNotContain("MVStoreException");
            }
            List<Map<String, Object>> records = JsonLogRecords.parse(logs);
            List<String> lockKinds = List.of(
                    "ADMIN_ROWS", "ADMIN_ROWS", "ADMIN_ROWS", "USER_ROW", "LOGIN_ATTEMPT_ROW", "REFRESH_TOKEN_ROWS");
            for (int i = 0; i < busy.size(); i++) {
                Object traceId = json(busy.get(i)).get("traceId");
                List<Map<String, Object>> warns = records.stream()
                        .filter(record -> "WARN".equals(record.get("level")))
                        .filter(record -> traceId.equals(record.get("traceId")))
                        .toList();
                String lockKind = lockKinds.get(i);
                List<Map<String, Object>> appWarns = warns.stream()
                        .filter(record -> String.valueOf(record.get("logger")).startsWith(ROOT_LOGGER + "."))
                        .toList();
                assertThat(warns)
                        .as("アプリの外の WARN は Hibernate の誤りのロガーの行（誤りの番号と値の無い SQL の文）だけ")
                        .filteredOn(record -> !appWarns.contains(record))
                        .allSatisfy(record -> assertThat(record).containsEntry("logger", HIBERNATE_ERROR_LOGGER));
                assertThat(records)
                        .as("上限切れは想定外の誤り（500）にならず、アプリの ERROR が無い（レビューの R-01）")
                        .filteredOn(record -> "ERROR".equals(record.get("level")))
                        .filteredOn(record -> traceId.equals(record.get("traceId")))
                        .noneMatch(
                                record -> String.valueOf(record.get("logger")).startsWith(ROOT_LOGGER + "."));
                assertThat(appWarns).as("上限切れのアプリの WARN が2行で同じトレースID（SD-5）").hasSize(2);
                assertThat(appWarns)
                        .anySatisfy(record -> assertThat(record)
                                .containsEntry("lockKind", lockKind)
                                .containsKey("exceptionClass"))
                        .anySatisfy(record -> assertThat(record).containsEntry("code", "USER_ADMIN_BUSY"));
            }
        }
    }
}
