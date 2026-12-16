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
package cherry.mastersmith.user.web;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.MastersmithApplication;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.user.domain.FontSize;
import cherry.mastersmith.user.domain.Language;
import cherry.mastersmith.user.domain.Password;
import cherry.mastersmith.user.domain.Theme;
import cherry.mastersmith.user.service.CreateUserResult;
import cherry.mastersmith.user.service.InitialAdminInitializer;
import cherry.mastersmith.user.service.NewUser;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.MeApi;
import cherry.mastersmith.user.testsupport.TestHashingBarrier;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 利用者の機能の漏えいの防止（機能ごとの {@code SecretLeakIT}。team.md の秘密情報の漏えい、project.md の Forbidden）。
 * {@code cherry.mastersmith} のロガーを TRACE にしてメソッドの呼び出しの追跡を有効にし、パスワード・ハッシュ・トークン・メールアドレス・
 * 氏名・拒否した値・排他されていた行の値・H2 の違反の文が、ログ・監査の行・応答に出ないことの結合テスト。値は ASCII の乱数にして、
 * JSON の書き方に左右されずに探せるようにする。
 *
 * <p>段4（テストの見直し）で、Spring のテストの文脈をそれぞれ起こしていた4つのクラスと、アプリを自分で起こす1つのクラスを、このクラスの
 * 組（{@link Nested}）にまとめた。文脈は1つで、TRACE はクラス全体の設定で有効にする（もとの {@link LockTimeout}・{@link UniqueViolation}
 * は、テストの間だけ TRACE にして戻していた。確かめる間の水準は同じ）。ハッシュの計算の待ち合わせ（{@link TestHashingBarrier}）は、
 * 待ち合わせを決めない限りハッシュの計算をそのまま渡す。ログは各テストの要求の前の位置から見て、監査の行は各テストの始めの番号より後を
 * 見る。{@link InitialAdmin} は、初期管理者の作成と救済の起動を確かめるため、もとどおり自分でアプリを2回起こす（このクラスの文脈は
 * 使わない）。
 *
 * <ul>
 *   <li>{@link PasswordAndPreferences}（もとの {@code MeSecretLeakIT}。NFR2.1〜NFR2.3、BR7.4・BR8.4）: パスワードの変更と表示の設定の
 *       保存。
 *   <li>{@link DisplayTimeZone}（もとの {@code PreferencesSecretLeakIT}。Intent 261102-timezone-ui-polish の U2、SD2・SD3、NFR2.3.3）:
 *       表示のタイムゾーンの保存で拒否された値（目印つき）と氏名。
 *   <li>{@link LockTimeout}（もとの {@code MePreferencesLockTimeoutLeakIT}。Intent 260930-user-admin の U3、
 *       {@code infrastructure-specification.md} 6.2 の書き込みの問い合わせの中央の手当て、NFR3.1・NFR3.4）: 表示の設定の保存の書き込みで
 *       利用者の行の排他の待ちの上限切れ。
 *   <li>{@link UniqueViolation}（もとの {@code UserUniqueViolationSecretLeakIT}。Intent 261003-user-admin-followup の FR8.1・FR8.2）:
 *       同じメールアドレスの利用者の作成の重なりによる一意の制約（{@code uk_users_email}）の違反。
 *   <li>{@link InitialAdmin}（もとの {@code InitialAdminSecretLeakIT}。Intent 261004-safety-carryover の FR1.5・FR1.7・NFR1）: 初期
 *       管理者の作成と救済。2巡目 段1で、同じ準備で救済の結果を確かめていた {@code InitialAdminRescueIT#rescuesAllThreeConditions}
 *       （FR1.1〜FR1.3・FR1.6）をまとめた。
 * </ul>
 */
@InternalDbSpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {InternalDbSpringBootTest.FAST_BCRYPT, "logging.level.cherry.mastersmith=TRACE"})
@Import(TestHashingBarrier.Config.class)
@ExtendWith(OutputCaptureExtension.class)
class UserSecretLeakIT {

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

    /** パスワードの変更と表示の設定の保存（もとの {@code MeSecretLeakIT}）。前準備のログインのログは範囲の外（計画の unit-test-instructions 5節）。 */
    @Nested
    @DisplayName("password change and preferences")
    class PasswordAndPreferences {

        @Test
        @DisplayName(
                "password changes and preference saves write no password, hash, token or email to logs, audit rows or"
                        + " responses")
        void noSecretLeaks(CapturedOutput output) {
            String email = "leak-" + UUID.randomUUID() + "@example.com";
            String current = TestDatabase.randomSecret();
            String next = TestDatabase.randomSecret();
            String confirmation = TestDatabase.randomSecret();
            long userId = TestUserAccounts.create(userAccountService, email, current, false);
            AuthApi auth = new AuthApi(port);
            HttpResponse<String> login = auth.login(email, current);
            String accessToken = AuthApi.accessToken(login);
            String refreshToken = AuthApi.cookieValue(login);
            MeApi me = new MeApi(port);
            long auditBefore = lastAuditEventId();
            int offset = output.getOut().length();

            List<HttpResponse<String>> responses = new ArrayList<>();
            responses.add(me.changePassword(accessToken, current, next, confirmation));
            responses.add(me.changePassword(accessToken, confirmation, next, next));
            responses.add(me.changePassword(accessToken, current, next, next));
            responses.add(me.putPreferences(accessToken, "漏れの 確かめ", "en", "dark", "lg"));
            responses.add(me.putPreferences(accessToken, email, "EN", "system", "md"));
            responses.add(me.getPreferences(accessToken));

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(400, 400, 204, 200, 400, 200);
            String hash =
                    jdbc.queryForObject("SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
            String logs = output.getOut().substring(offset);
            assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("ENTER UserPreferencesService#changePassword");
            JsonLogRecords.assertAllLinesAreJson(logs);
            String[] secrets = {current, next, confirmation, hash, accessToken, refreshToken, email};
            JsonLogRecords.assertContainsNoSecret(logs, secrets);
            assertThat(logs).doesNotContain("$2a$");
            for (HttpResponse<String> response : responses) {
                assertThat(response.body())
                        .doesNotContain(current, next, confirmation, hash, accessToken, refreshToken, email);
            }
            List<Map<String, Object>> auditRows = jdbc.queryForList(
                    "SELECT * FROM audit_events WHERE audit_event_id > ? AND event_type = 'PASSWORD_CHANGED'",
                    auditBefore);
            assertThat(auditRows).hasSize(2);
            assertThat(auditRows.toString())
                    .doesNotContain(current, next, confirmation, hash, accessToken, refreshToken, email)
                    .doesNotContain("$2a$");
        }
    }

    /** 表示のタイムゾーンの保存（もとの {@code PreferencesSecretLeakIT}）。400 のログは WARN 以下で、同じ要求について 1 回だけ出る。 */
    @Nested
    @DisplayName("display time zone")
    class DisplayTimeZone {

        @Test
        @DisplayName("a rejected zone value and the name never reach the logs or the responses")
        void rejectedValueDoesNotLeak(CapturedOutput output) {
            String email = "zone-leak-" + UUID.randomUUID() + "@example.com";
            String password = TestDatabase.randomSecret();
            TestUserAccounts.create(userAccountService, email, password, false);
            String accessToken = AuthApi.accessToken(new AuthApi(port).login(email, password));
            MeApi me = new MeApi(port);
            String markZone = "ZONEMARK" + UUID.randomUUID().toString().replace("-", "");
            String markName = "NAMEMARK" + UUID.randomUUID().toString().replace("-", "");
            int offset = output.getOut().length();

            List<HttpResponse<String>> responses = new ArrayList<>();
            responses.add(me.putPreferencesWithZone(accessToken, markName, "en", "dark", "lg", markZone));
            responses.add(me.putPreferencesWithZone(accessToken, markName, "en", "dark", "lg", 424242));
            responses.add(me.putPreferencesWithZone(accessToken, markName, "en", "dark", "lg", "Asia/Tokyo"));
            responses.add(me.getPreferences(accessToken));

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(400, 400, 200, 200);
            String logs = output.getOut().substring(offset);
            assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("ENTER UserPreferencesService#savePreferences");
            JsonLogRecords.assertAllLinesAreJson(logs);
            JsonLogRecords.assertContainsNoSecret(logs, markZone, markName, "424242", email);
            for (HttpResponse<String> response : responses.subList(0, 2)) {
                assertThat(response.body()).doesNotContain(markZone, markName, "424242");
            }
            long warnOrAbove400 = logs.lines()
                    .filter(line -> line.contains("\"level\":\"ERROR\""))
                    .count();
            assertThat(warnOrAbove400).as("拒否は ERROR にならない").isZero();
        }
    }

    /**
     * 表示の設定の保存の書き込み（{@code UserRepository#updatePreferences}）の排他の待ちの上限切れ（もとの
     * {@code MePreferencesLockTimeoutLeakIT}）。
     *
     * <p>別の接続（{@link RowLockHolder}）で利用者の行を持ち続けて上限切れを起こし、TRACE で確かめる（TRACE の出力は既定の INFO で出る行を
     * すべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない）。応答は今までどおり 500 {@code INTERNAL_ERROR}。
     * 利用者の行の値（メールアドレス・氏名・パスワードのハッシュ値）と、保存しようとした氏名が出力のどの行にも無いことを確かめる。
     */
    @Nested
    @DisplayName("lock timeouts")
    class LockTimeout {

        @Value("${spring.datasource.url}")
        String databaseUrl;

        /** 1回分の結果。 */
        private record Run(String logs, HttpResponse<String> response, String[] secrets) {}

        private Run run(CapturedOutput output) throws Exception {
            String email = "lock-leak-me-" + TestDatabase.randomSecret() + "@example.com";
            String password = TestDatabase.randomSecret();
            long userId = TestUserAccounts.create(userAccountService, email, password, false);
            String displayName = "Held " + TestDatabase.randomSecret();
            jdbc.update("UPDATE users SET display_name = ? WHERE user_id = ?", displayName, userId);
            String hash =
                    jdbc.queryForObject("SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
            String token = AuthApi.accessToken(new AuthApi(port).login(email, password));
            String newName = "Saving " + TestDatabase.randomSecret();
            int offset = output.getOut().length();

            HttpResponse<String> response;
            try (RowLockHolder holder =
                    RowLockHolder.hold(databaseUrl, "SELECT user_id FROM users WHERE user_id = ? FOR UPDATE", userId)) {
                assertThat(holder.lockedRows()).isEqualTo(1);
                response = new MeApi(port).putPreferences(token, newName, "en", "dark", "lg");
            }
            String logs = output.getOut().substring(offset) + output.getErr();
            return new Run(logs, response, new String[] {email, displayName, hash, newName, password});
        }

        private static void assertNoLeak(Run run) {
            assertThat(run.response().statusCode()).isEqualTo(500);
            assertThat(HttpTestClient.json(run.response())).containsEntry("code", "INTERNAL_ERROR");
            assertThat(run.response().body()).doesNotContain(run.secrets());
            JsonLogRecords.assertContainsNoSecret(run.logs(), run.secrets());
            assertThat(run.logs()).doesNotContain("MVStoreException").doesNotContain("$2a$");
            List<Map<String, Object>> errors = JsonLogRecords.parse(run.logs()).stream()
                    .filter(r -> "ERROR".equals(r.get("level")))
                    .filter(r -> String.valueOf(r.get("logger")).endsWith("GlobalExceptionHandler"))
                    .toList();
            assertThat(errors)
                    .as("想定外の誤りの ERROR は1件で、原因をつながずクラスの名前だけ")
                    .singleElement()
                    .satisfies(r -> assertThat(r).containsKey("exceptionClass").doesNotContainKey("exception"));
        }

        @Test
        @DisplayName("with TRACE, a lock timeout of the preferences update leaks no user row value")
        void traceLevel(CapturedOutput output) throws Exception {
            Run run = run(output);

            assertNoLeak(run);
            assertThat(run.logs()).as("メソッドの呼び出しの追跡が有効").contains("ENTER UserPreferencesService#");
            assertThat(run.logs()).contains("EXCEPTION UserPreferencesService#");
        }
    }

    /**
     * 同じメールアドレスの利用者の作成の重なり（もとの {@code UserUniqueViolationSecretLeakIT}）。一意の制約の違反が起きても、重なった
     * メールアドレスと H2 の違反の文がアプリのログと監査の行に出ないことを確かめる。
     *
     * <p>重なりは {@code UserCreationIT} と同じ待ち合わせ（パスワードのハッシュの計算で {@link CyclicBarrier}）で確実に作る。TRACE の
     * 出力は既定の INFO で出る行をすべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない（Hibernate のロガーの
     * 水準は変えない）。業務処理と Hibernate は差し替えない（漏えいは Hibernate の既定のログで起きるため）。
     */
    @Nested
    @DisplayName("unique violations")
    class UniqueViolation {

        /** H2 の違反の文の目印（一意の制約の索引の名前）。 */
        private static final String VIOLATION_MARKER = "PUBLIC.UK_USERS_EMAIL";

        @Autowired
        TestHashingBarrier encoder;

        private final ExecutorService executor = Executors.newFixedThreadPool(2);

        @AfterEach
        void tearDown() {
            encoder.barrier(null);
            executor.shutdownNow();
        }

        /** 1回分の結果。 */
        private record Run(
                String logs, List<CreateUserResult> results, List<Map<String, Object>> auditRows, String email) {}

        private Run run(CapturedOutput output) throws Exception {
            String email = "uniq-leak-" + UUID.randomUUID() + "@example.com";
            long auditBefore = lastAuditEventId();
            int offset = output.getOut().length();
            encoder.barrier(new CyclicBarrier(2));

            Future<CreateUserResult> first = executor.submit(() -> userAccountService.createUser(newUser(email)));
            Future<CreateUserResult> second = executor.submit(() -> userAccountService.createUser(newUser(email)));
            List<CreateUserResult> results = List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));

            String logs = output.getOut().substring(offset) + output.getErr();
            List<Map<String, Object>> auditRows =
                    jdbc.queryForList("SELECT * FROM audit_events WHERE audit_event_id > ?", auditBefore);
            return new Run(logs, results, auditRows, email);
        }

        private static NewUser newUser(String email) {
            return new NewUser(
                    email,
                    "重なり の 確かめ",
                    new Password(TestDatabase.randomSecret()),
                    Language.JA,
                    Theme.LIGHT,
                    FontSize.MD,
                    false);
        }

        private static void assertNoLeak(Run run) {
            assertThat(run.results())
                    .as("重なりは1件の作成と1件の登録済みになる（違反が起きたことの確かめ）")
                    .filteredOn(CreateUserResult.Created.class::isInstance)
                    .hasSize(1);
            assertThat(run.results())
                    .filteredOn(CreateUserResult.EmailAlreadyUsed.class::isInstance)
                    .hasSize(1);
            String[] secrets = {run.email(), run.email().toUpperCase(Locale.ROOT), VIOLATION_MARKER};
            JsonLogRecords.assertContainsNoSecret(run.logs(), secrets);
            assertThat(run.logs()).doesNotContainIgnoringCase(run.email());
            for (Map<String, Object> row : run.auditRows()) {
                assertThat(String.valueOf(row.values()))
                        .doesNotContainIgnoringCase(run.email())
                        .doesNotContain(VIOLATION_MARKER);
            }
        }

        @Test
        @DisplayName("with TRACE, overlapping creations leak neither the email nor the violation text")
        void traceLevel(CapturedOutput output) throws Exception {
            Run run = run(output);

            assertNoLeak(run);
            assertThat(run.logs()).as("メソッドの呼び出しの追跡が有効").contains("ENTER UserAccountService#createUser");
        }
    }

    /**
     * 初期管理者の作成と救済（もとの {@code InitialAdminSecretLeakIT}）。ログ（TRACE）と監査の行に、メールアドレス・パスワード・
     * リフレッシュトークン・パスワードのハッシュが出ないことを確かめる。
     *
     * <p>{@code cherry.mastersmith} のロガーを TRACE にして起動する。TRACE の出力は既定の INFO で出る行をすべて含み、本体にログの水準で
     * 分かれる経路は無いため、INFO の場合は別に流さない。確かめる区間は、1回目の起動（作成）と2回目の起動（3つの条件の救済）のログ。
     * 1回目の起動の後のログイン（リフレッシュトークンを得るための準備）と、2回目の起動の後のログインとトークンの更新の区間は、この
     * Intent の変更の外のため数えない（その区間を含む出力の全体に、設定のメールアドレスとパスワードが無いことは別に確かめる）。
     *
     * <p>2巡目 段1で、同じ準備（作成 → ログイン → 3つの条件とロック → 救済の起動）で救済の結果を確かめていた
     * {@code InitialAdminRescueIT#rescuesAllThreeConditions}（INFO で起動）をこの組にまとめた（アプリの起動が4回から2回になった）。
     * 救済の後の利用者の行・失敗回数とロック・リフレッシュトークン・救済の監査の行の全項目・ログインと更新の応答・救済の WARN の項目を、
     * TRACE の起動で同じように確かめる。
     */
    @Nested
    @DisplayName("initial admin")
    class InitialAdmin {

        private static final String CONFIGURED_EMAIL = "Leak.Rescue@Example.com";

        private static final String NORMALIZED_EMAIL = "leak.rescue@example.com";

        private static final String INITIALIZER = InitialAdminInitializer.class.getName();

        private static ConfigurableApplicationContext start(Path dir, String password) {
            return new SpringApplicationBuilder(MastersmithApplication.class)
                    .run(
                            "--spring.datasource.url=" + TestDatabase.url(dir),
                            "--server.port=0",
                            "--mastersmith.auth.password.bcrypt-cost=4",
                            "--mastersmith.auth.initial-admin.email=" + CONFIGURED_EMAIL,
                            "--mastersmith.auth.initial-admin.password=" + password,
                            "--logging.level.cherry.mastersmith=TRACE");
        }

        private static AuthApi api(ConfigurableApplicationContext context) {
            return new AuthApi(Integer.parseInt(context.getEnvironment().getProperty("local.server.port")));
        }

        @Test
        @DisplayName("a suspended, non-admin, locked initial admin with another password and a live refresh token is"
                + " rescued, and with TRACE creation and rescue write no email, password, refresh token or hash to the"
                + " log or the audit rows")
        void creationAndRescueLeakNoSecret(@TempDir Path dir, CapturedOutput output) {
            String password = "初期管理者-" + TestDatabase.randomSecret();
            String previousPassword = "起動の前のパスワード-" + TestDatabase.randomSecret();
            int origin = output.getOut().length();
            String cookie;
            String creationLog;
            long userId;
            String previousHash;
            try (ConfigurableApplicationContext context = start(dir, password)) {
                creationLog = output.getOut().substring(origin);
                JdbcTemplate appJdbc = new JdbcTemplate(context.getBean(DataSource.class));
                userId = appJdbc.queryForObject(
                        "SELECT user_id FROM users WHERE email = ?", Long.class, NORMALIZED_EMAIL);
                HttpResponse<String> login = api(context).login(NORMALIZED_EMAIL, password);
                assertThat(login.statusCode()).isEqualTo(200);
                cookie = AuthApi.cookieValue(login);
                appJdbc.update(
                        "UPDATE users SET suspended = TRUE, admin_flag = FALSE, password_hash = ? WHERE email = ?",
                        new BCryptPasswordEncoder(4).encode(previousPassword),
                        NORMALIZED_EMAIL);
                appJdbc.update(
                        "UPDATE login_attempt_states SET consecutive_failures = 5, locked_until = ? WHERE subject_id = ?",
                        OffsetDateTime.ofInstant(Instant.now().plus(1, ChronoUnit.HOURS), ZoneOffset.UTC),
                        userId);
                previousHash = appJdbc.queryForObject(
                        "SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
            }
            int before = output.getOut().length();
            List<Map<String, Object>> auditRows;
            int apiStart;
            int apiEnd;
            try (ConfigurableApplicationContext context = start(dir, password)) {
                JdbcTemplate appJdbc = new JdbcTemplate(context.getBean(DataSource.class));
                Map<String, Object> user = appJdbc.queryForMap(
                        "SELECT suspended, admin_flag, password_hash FROM users WHERE user_id = ?", userId);
                assertThat(user)
                        .as("救済が動いたこと（確かめになっていること）")
                        .containsEntry("SUSPENDED", false)
                        .containsEntry("ADMIN_FLAG", true);
                assertThat((String) user.get("PASSWORD_HASH")).isNotEqualTo(previousHash);
                assertThat(new BCryptPasswordEncoder().matches(password, (String) user.get("PASSWORD_HASH")))
                        .isTrue();
                assertThat(appJdbc.queryForMap(
                                "SELECT consecutive_failures, locked_until FROM login_attempt_states WHERE subject_id = ?",
                                userId))
                        .containsEntry("CONSECUTIVE_FAILURES", 0)
                        .containsEntry("LOCKED_UNTIL", null);
                assertThat(appJdbc.queryForObject(
                                "SELECT COUNT(*) FROM refresh_tokens WHERE user_id = ? AND revoked_at IS NULL",
                                Integer.class,
                                userId))
                        .as("起動の前のリフレッシュトークンはすべて無効")
                        .isZero();
                assertThat(appJdbc.queryForList("SELECT event_type, result, target_user_id, actor_user_id, source_ip,"
                                + " rejection_kind, entered_email, failure_reason, user_agent, request_path, trace_id,"
                                + " dsl_hash, dsl_source, target_invitation_id FROM audit_events"
                                + " WHERE event_type = 'INITIAL_ADMIN_RESCUED'"))
                        .singleElement()
                        .satisfies(row -> assertThat(row)
                                .containsEntry("EVENT_TYPE", "INITIAL_ADMIN_RESCUED")
                                .containsEntry("RESULT", "SUCCESS")
                                .containsEntry("TARGET_USER_ID", userId)
                                .containsEntry("ACTOR_USER_ID", null)
                                .containsEntry("SOURCE_IP", "system")
                                .containsEntry("REJECTION_KIND", "SUSPENDED+NO_ADMIN+PASSWORD")
                                .containsEntry("ENTERED_EMAIL", null)
                                .containsEntry("FAILURE_REASON", null)
                                .containsEntry("USER_AGENT", null)
                                .containsEntry("REQUEST_PATH", null)
                                .containsEntry("TRACE_ID", null)
                                .containsEntry("DSL_HASH", null)
                                .containsEntry("DSL_SOURCE", null)
                                .containsEntry("TARGET_INVITATION_ID", null));
                auditRows = appJdbc.queryForList("SELECT * FROM audit_events WHERE event_type IN"
                        + " ('INITIAL_ADMIN_CREATED', 'INITIAL_ADMIN_RESCUED')");

                apiStart = output.getOut().length();
                AuthApi api = api(context);
                assertThat(api.refresh(cookie, api.origin()).statusCode())
                        .as("起動の前のリフレッシュトークンは更新に使えない")
                        .isEqualTo(401);
                assertThat(api.login(NORMALIZED_EMAIL, password).statusCode())
                        .as("設定のパスワードでログインできる")
                        .isEqualTo(200);
                assertThat(api.login(NORMALIZED_EMAIL, previousPassword).statusCode())
                        .isEqualTo(401);
                apiEnd = output.getOut().length();
            }
            String out = output.getOut();
            String rescueLog = out.substring(before, apiStart) + out.substring(apiEnd);
            String checked = creationLog + rescueLog;

            assertThat(checked).contains("初期管理者を作成しました").contains("初期管理者を救済しました");
            assertThat(JsonLogRecords.parse(rescueLog).stream()
                            .filter(record -> INITIALIZER.equals(record.get("logger")))
                            .filter(record -> "WARN".equals(record.get("level")))
                            .filter(record -> "初期管理者を救済しました".equals(record.get("message"))))
                    .singleElement()
                    .satisfies(record -> assertThat(record)
                            .containsEntry("maskedEmail", "l***@example.com")
                            .containsEntry("conditions", "SUSPENDED+NO_ADMIN+PASSWORD")
                            .doesNotContainKey("email"));
            assertThat(rescueLog)
                    .as("TRACE の追跡の行が出ている（確かめになっている）")
                    .contains("ENTER UserAccountService#rescueInitialAdmin")
                    .contains("ENTER InitialAdminRescueListener#onInitialAdminRescued");
            String[] secrets = {
                CONFIGURED_EMAIL,
                NORMALIZED_EMAIL,
                NORMALIZED_EMAIL.toUpperCase(Locale.ROOT),
                password,
                previousPassword,
                cookie,
                "$2a$"
            };
            JsonLogRecords.assertContainsNoSecret(checked, secrets);
            assertThat(auditRows).hasSize(2);
            String auditText = auditRows.stream()
                    .flatMap(row -> row.values().stream())
                    .map(Objects::toString)
                    .reduce("", (left, right) -> left + "|" + right);
            JsonLogRecords.assertContainsNoSecret(auditText, secrets);
            JsonLogRecords.assertContainsNoSecret(
                    output.getAll(), password, previousPassword, CONFIGURED_EMAIL, NORMALIZED_EMAIL);
        }
    }
}
