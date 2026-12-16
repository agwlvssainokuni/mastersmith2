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
package cherry.mastersmith.user.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.MastersmithApplication;
import cherry.mastersmith.audit.testsupport.FailingAuditEventRepositoryConfig;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.user.testsupport.FailingInitialAdminRescueConfig;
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
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 初期管理者の救済の結合テスト（Intent 261004-safety-carryover の FR1.2a・FR1.8・NFR2）。組み込みの H2 で起動を2回行う。1回目の
 * 起動で初期管理者を作り、状態を整えてから閉じ、2回目の起動で3つの条件の救済と、救済の途中の失敗と監査の書き込みの失敗を確かめる。
 *
 * <p>3つの条件の救済（{@link #rescuesAllThreeConditions}）は、2巡目 段1で {@code UserSecretLeakIT.InitialAdmin} にまとめ、3巡目
 * 伏せ字でこのクラスへ戻した。
 *
 * <p>2巡目 段1で、次の確かめをほかのテストへ寄せて消した（アプリの起動が 18 回から 4 回になった）。
 *
 * <ul>
 *   <li>1つの条件だけの救済の3回（{@code #rescuesSingleCondition}）: 書き込みは条件によらず同じ1つの道
 *       （{@link UserAccountService#rescueInitialAdmin}）で、条件の判定は {@code UserAccountServiceTest#rescueSingleConditions}、
 *       監査の値（条件の並び）は {@code InitialAdminRescueConditionTest} が確かめる。
 *   <li>救済が要らない場合（{@code #notNeeded}）: 同じ再起動（有効で設定のパスワードと一致する管理者）を {@code
 *       InitialAdminIT#createsOnce} の2回目の起動で確かめる。
 *   <li>設定の誤り（短いパスワード。R-08）と設定なし（{@code #invalidPasswordRescuesNobody}・{@code #withoutSettingsNothingHappens}）:
 *       設定の検査で止まり救済を呼ばないこと（{@link InitialAdminInitializer} の検査の分岐）は
 *       {@code InitialAdminInitializerTest#invalidSettings}、実際の起動の WARN と値の漏れは {@code InitialAdminIT#invalidPassword}
 *       が確かめる。
 * </ul>
 */
@ExtendWith(OutputCaptureExtension.class)
class InitialAdminRescueIT {

    private static final String EMAIL = "rescue@example.com";

    private static final String INITIALIZER = InitialAdminInitializer.class.getName();

    @TempDir
    Path tempDir;

    /** 1回目の起動で整えた状態。 */
    private record Prepared(long userId, String previousPassword, String previousHash, int auditRows) {}

    private static ConfigurableApplicationContext start(Path dir, List<Class<?>> extraSources, String... args) {
        List<String> all = new ArrayList<>();
        all.add("--spring.datasource.url=" + TestDatabase.url(dir));
        all.add("--server.port=0");
        all.add("--mastersmith.auth.password.bcrypt-cost=4");
        all.addAll(List.of(args));
        List<Class<?>> sources = new ArrayList<>();
        sources.add(MastersmithApplication.class);
        sources.addAll(extraSources);
        return new SpringApplicationBuilder(sources.toArray(Class<?>[]::new)).run(all.toArray(String[]::new));
    }

    private static String[] settings(String password) {
        return new String[] {
            "--mastersmith.auth.initial-admin.email=" + EMAIL, "--mastersmith.auth.initial-admin.password=" + password
        };
    }

    private static JdbcTemplate jdbc(ConfigurableApplicationContext context) {
        return new JdbcTemplate(context.getBean(DataSource.class));
    }

    private static AuthApi api(ConfigurableApplicationContext context) {
        return new AuthApi(Integer.parseInt(context.getEnvironment().getProperty("local.server.port")));
    }

    /**
     * 1回目の起動で初期管理者を作り、ログインしてリフレッシュトークンを得てから、指定の状態に書き換える（テストの準備に限る SQL）。
     */
    private Prepared prepare(
            Path dir, String password, boolean suspend, boolean revokeAdmin, boolean changePassword, boolean lock) {
        try (ConfigurableApplicationContext context = start(dir, List.of(), settings(password))) {
            JdbcTemplate jdbc = jdbc(context);
            long userId = jdbc.queryForObject("SELECT user_id FROM users WHERE email = ?", Long.class, EMAIL);
            HttpResponse<String> login = api(context).login(EMAIL, password);
            assertThat(login.statusCode()).isEqualTo(200);
            String previousPassword = "起動の前のパスワード-" + TestDatabase.randomSecret();
            if (suspend) {
                jdbc.update("UPDATE users SET suspended = TRUE WHERE user_id = ?", userId);
            }
            if (revokeAdmin) {
                jdbc.update("UPDATE users SET admin_flag = FALSE WHERE user_id = ?", userId);
            }
            if (changePassword) {
                jdbc.update(
                        "UPDATE users SET password_hash = ? WHERE user_id = ?",
                        new BCryptPasswordEncoder(4).encode(previousPassword),
                        userId);
            }
            if (lock) {
                jdbc.update(
                        "UPDATE login_attempt_states SET consecutive_failures = 5, locked_until = ? WHERE subject_id = ?",
                        OffsetDateTime.ofInstant(Instant.now().plus(1, ChronoUnit.HOURS), ZoneOffset.UTC),
                        userId);
            }
            String previousHash =
                    jdbc.queryForObject("SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
            return new Prepared(userId, previousPassword, previousHash, auditCount(jdbc));
        }
    }

    private static int auditCount(JdbcTemplate jdbc) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM audit_events", Integer.class);
    }

    private static Map<String, Object> user(JdbcTemplate jdbc, long userId) {
        return jdbc.queryForMap("SELECT suspended, admin_flag, password_hash FROM users WHERE user_id = ?", userId);
    }

    private static Map<String, Object> lockState(JdbcTemplate jdbc, long userId) {
        return jdbc.queryForMap(
                "SELECT consecutive_failures, locked_until FROM login_attempt_states WHERE subject_id = ?", userId);
    }

    private static int activeTokens(JdbcTemplate jdbc, long userId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM refresh_tokens WHERE user_id = ? AND revoked_at IS NULL", Integer.class, userId);
    }

    private static List<Map<String, Object>> rescueRows(JdbcTemplate jdbc) {
        return jdbc.queryForList("SELECT event_type, result, target_user_id, actor_user_id, source_ip, rejection_kind,"
                + " entered_email, failure_reason, user_agent, request_path, trace_id, dsl_hash, dsl_source,"
                + " target_invitation_id FROM audit_events WHERE event_type = 'INITIAL_ADMIN_RESCUED'");
    }

    private static List<Map<String, Object>> initializerLogs(String output, String level, String message) {
        return JsonLogRecords.parse(output).stream()
                .filter(record -> INITIALIZER.equals(record.get("logger")))
                .filter(record -> level.equals(record.get("level")))
                .filter(record -> message.equals(record.get("message")))
                .toList();
    }

    @Test
    @DisplayName("a failure in the middle of the rescue rolls everything back, adds no audit row,"
            + " logs one ERROR and keeps the application running")
    void failureRollsBack(CapturedOutput output) {
        String password = "初期管理者-" + TestDatabase.randomSecret();
        Path dir = tempDir.resolve("failing");
        Prepared prepared = prepare(dir, password, true, true, true, true);
        int before = output.getOut().length();

        try (ConfigurableApplicationContext context =
                start(dir, List.of(FailingInitialAdminRescueConfig.class), settings(password))) {
            assertThat(context.isRunning()).isTrue();
            FailingInitialAdminRescueConfig.Probe probe = context.getBean(FailingInitialAdminRescueConfig.Probe.class);
            assertThat(probe.calls()).isEqualTo(1);
            assertThat(probe.failuresSeen()).as("投げる前は auth の受け手が失敗回数を 0 にしていた").isZero();
            assertThat(probe.activeTokensSeen())
                    .as("投げる前は auth の受け手がトークンを無効にしていた")
                    .isZero();

            JdbcTemplate jdbc = jdbc(context);
            assertThat(user(jdbc, prepared.userId()))
                    .containsEntry("SUSPENDED", true)
                    .containsEntry("ADMIN_FLAG", false)
                    .containsEntry("PASSWORD_HASH", prepared.previousHash());
            assertThat(lockState(jdbc, prepared.userId())).containsEntry("CONSECUTIVE_FAILURES", 5);
            assertThat(lockState(jdbc, prepared.userId()).get("LOCKED_UNTIL")).isNotNull();
            assertThat(activeTokens(jdbc, prepared.userId())).isEqualTo(1);
            assertThat(rescueRows(jdbc)).isEmpty();
            assertThat(auditCount(jdbc)).isEqualTo(prepared.auditRows());
        }
        String startup = output.getOut().substring(before);
        assertThat(initializerLogs(startup, "ERROR", "初期管理者の救済に失敗しました"))
                .singleElement()
                .satisfies(record -> assertThat(record)
                        .containsEntry("maskedEmail", "r***@example.com")
                        .containsEntry("exceptionClass", IllegalStateException.class.getName()));
        assertThat(initializerLogs(startup, "WARN", "初期管理者を救済しました")).isEmpty();
        assertThat(startup).doesNotContain(FailingInitialAdminRescueConfig.FAILURE_MESSAGE);
        JsonLogRecords.assertContainsNoSecret(output.getAll(), password, prepared.previousPassword(), EMAIL);
    }

    @Test
    @DisplayName("a failing audit write keeps the committed rescue, logs one audit ERROR and keeps running")
    void auditFailureKeepsTheRescue(CapturedOutput output) {
        String password = "初期管理者-" + TestDatabase.randomSecret();
        Path dir = tempDir.resolve("audit-failing");
        Prepared prepared = prepare(dir, password, true, false, false, false);
        int before = output.getOut().length();

        try (ConfigurableApplicationContext context =
                start(dir, List.of(FailingAuditEventRepositoryConfig.class), settings(password))) {
            assertThat(context.isRunning()).isTrue();
            JdbcTemplate jdbc = jdbc(context);
            assertThat(user(jdbc, prepared.userId())).containsEntry("SUSPENDED", false);
            assertThat(rescueRows(jdbc)).isEmpty();
        }
        String startup = output.getOut().substring(before);
        List<Map<String, Object>> auditErrors = JsonLogRecords.parse(startup).stream()
                .filter(record -> "cherry.mastersmith.audit.service.AuditEventListener".equals(record.get("logger")))
                .filter(record -> "ERROR".equals(record.get("level")))
                .toList();
        assertThat(auditErrors)
                .singleElement()
                .satisfies(record -> assertThat(record)
                        .containsEntry("auditEventType", "INITIAL_ADMIN_RESCUED")
                        .containsEntry("sourceIp", "system"));
        assertThat(initializerLogs(startup, "WARN", "初期管理者を救済しました")).hasSize(1);
    }

    /** 3つの条件の救済の確かめの、設定のメールアドレス（大文字と小文字を混ぜる）。 */
    private static final String RESCUE_CONFIGURED_EMAIL = "Leak.Rescue@Example.com";

    /** {@link #RESCUE_CONFIGURED_EMAIL} を小文字にそろえた値。 */
    private static final String RESCUE_NORMALIZED_EMAIL = "leak.rescue@example.com";

    /** 3つの条件の救済の確かめの起動（{@code cherry.mastersmith} のロガーを TRACE にする）。 */
    private static ConfigurableApplicationContext startWithTrace(Path dir, String password) {
        return new SpringApplicationBuilder(MastersmithApplication.class)
                .run(
                        "--spring.datasource.url=" + TestDatabase.url(dir),
                        "--server.port=0",
                        "--mastersmith.auth.password.bcrypt-cost=4",
                        "--mastersmith.auth.initial-admin.email=" + RESCUE_CONFIGURED_EMAIL,
                        "--mastersmith.auth.initial-admin.password=" + password,
                        "--logging.level.cherry.mastersmith=TRACE");
    }

    /**
     * 停止・管理者でない・ロック中・別のパスワード・有効なリフレッシュトークンの初期管理者を、2回目の起動で救済する（もとは
     * {@code UserSecretLeakIT.InitialAdmin#creationAndRescueLeakNoSecret} で、その前はこのクラスの {@code #rescuesAllThreeConditions}。
     * 3巡目 伏せ字で戻した。FR1.2a・FR1.8）。救済の後の利用者の行・失敗回数とロック・リフレッシュトークン・救済の監査の行の全項目・
     * ログインと更新の応答・救済の WARN の項目（{@code maskedEmail}・{@code conditions}）を、TRACE の起動で確かめる。作成と救済の
     * ログと監査の行に、メールアドレス・パスワード・リフレッシュトークン・ハッシュが無いことも確かめる。
     */
    @Test
    @DisplayName("a suspended, non-admin, locked initial admin with another password and a live refresh token is"
            + " rescued, and with TRACE creation and rescue write no email, password, refresh token or hash to the"
            + " log or the audit rows")
    void rescuesAllThreeConditions(CapturedOutput output) {
        Path dir = tempDir.resolve("rescue-all");
        String password = "初期管理者-" + TestDatabase.randomSecret();
        String previousPassword = "起動の前のパスワード-" + TestDatabase.randomSecret();
        int origin = output.getOut().length();
        String cookie;
        String creationLog;
        long userId;
        String previousHash;
        try (ConfigurableApplicationContext context = startWithTrace(dir, password)) {
            creationLog = output.getOut().substring(origin);
            JdbcTemplate appJdbc = new JdbcTemplate(context.getBean(DataSource.class));
            userId = appJdbc.queryForObject(
                    "SELECT user_id FROM users WHERE email = ?", Long.class, RESCUE_NORMALIZED_EMAIL);
            HttpResponse<String> login = api(context).login(RESCUE_NORMALIZED_EMAIL, password);
            assertThat(login.statusCode()).isEqualTo(200);
            cookie = AuthApi.cookieValue(login);
            appJdbc.update(
                    "UPDATE users SET suspended = TRUE, admin_flag = FALSE, password_hash = ? WHERE email = ?",
                    new BCryptPasswordEncoder(4).encode(previousPassword),
                    RESCUE_NORMALIZED_EMAIL);
            appJdbc.update(
                    "UPDATE login_attempt_states SET consecutive_failures = 5, locked_until = ? WHERE subject_id = ?",
                    OffsetDateTime.ofInstant(Instant.now().plus(1, ChronoUnit.HOURS), ZoneOffset.UTC),
                    userId);
            previousHash =
                    appJdbc.queryForObject("SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
        }
        int before = output.getOut().length();
        List<Map<String, Object>> auditRows;
        int apiStart;
        int apiEnd;
        try (ConfigurableApplicationContext context = startWithTrace(dir, password)) {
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
            assertThat(api.login(RESCUE_NORMALIZED_EMAIL, password).statusCode())
                    .as("設定のパスワードでログインできる")
                    .isEqualTo(200);
            assertThat(api.login(RESCUE_NORMALIZED_EMAIL, previousPassword).statusCode())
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
            RESCUE_CONFIGURED_EMAIL,
            RESCUE_NORMALIZED_EMAIL,
            RESCUE_NORMALIZED_EMAIL.toUpperCase(Locale.ROOT),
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
                output.getAll(), password, previousPassword, RESCUE_CONFIGURED_EMAIL, RESCUE_NORMALIZED_EMAIL);
    }
}
