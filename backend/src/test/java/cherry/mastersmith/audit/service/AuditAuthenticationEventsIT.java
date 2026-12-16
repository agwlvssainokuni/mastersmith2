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
package cherry.mastersmith.audit.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.audit.testsupport.AuditRows;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.auth.testsupport.AuthApiTestConfig;
import cherry.mastersmith.auth.testsupport.MutableClock;
import cherry.mastersmith.auth.testsupport.SqlStatementCounter;
import cherry.mastersmith.auth.testsupport.TestUserSuspension;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.LogEvents;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 認証の出来事から監査イベントまでの結合テスト（FR9.1、FR9.2、BR1.1〜BR1.3、BR1.5、BR1.6、NFR1.3、NFR9.1）。監査の記録をアプリの
 * ログで代用していないこと（BR3.2、NFR9.2）も確かめる（2巡目 段1で、もとの {@code AuditNotInAppLogIT} の確かめを
 * {@link #eventsAreOnlyInTheTable(CapturedOutput)} にまとめて移した。文脈の違いは出力の取り込みだけだった）。
 *
 * <p>2巡目 段3（テストの見直し）で、成功のログインの監査の追記が要求と同じスレッドで1回の INSERT だけであることの確かめ
 * （{@code auditInsertRunsOnTheRequestThread}）を、同じ成功のログインを送る {@link #loginSucceededIsRecorded()} に移して消した。
 * 行にトレースIDがあることの確かめ（{@code everyRowCarriesATraceId}。自分の送った成功と誤ったパスワードのログインのほか、同じ
 * 文脈でこのクラスのほかのテストが先に足した行も見ていた）も、このクラスのテストが足すすべての種類の行（成功・登録の無い
 * メールアドレス・パスワードの誤り・ロック・停止中・ログアウト）を確かめるテストに、トレースIDの確かめを足して消した。
 */
@AuthApiSpringBootTest(
        properties = "spring.jpa.properties.hibernate.session_factory.statement_inspector="
                + "cherry.mastersmith.auth.testsupport.SqlStatementCounter")
@ExtendWith(OutputCaptureExtension.class)
class AuditAuthenticationEventsIT {

    private static final String PASSWORD = "正しいパスワード-1234";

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

    private AuthApi api;

    private AuditRows rows;

    private String email;

    @BeforeEach
    void setUp() {
        api = new AuthApi(port);
        rows = new AuditRows(jdbc);
        clock.set(AuthApiTestConfig.START);
        email = "audit-" + UUID.randomUUID() + "@example.com";
        TestUserAccounts.create(userAccountService, email, PASSWORD, false);
    }

    @Test
    @DisplayName("a successful login records LOGIN_SUCCEEDED with every required field, with one insert on the request"
            + " thread")
    void loginSucceededIsRecorded() {
        int before = rows.count();

        SqlStatementCounter.start();
        assertThat(api.login(email, PASSWORD).statusCode()).isEqualTo(200);
        Map<String, List<String>> byThread = SqlStatementCounter.stop();

        assertThat(rows.count()).isEqualTo(before + 1);
        AuditRows.AuditRow row = rows.last();
        assertThat(row.eventType()).isEqualTo("LOGIN_SUCCEEDED");
        assertThat(row.result()).isEqualTo("SUCCESS");
        assertThat(row.occurredAt()).isEqualTo(AuthApiTestConfig.START);
        assertThat(row.enteredEmail()).isEqualTo(email);
        assertThat(row.failureReason()).isNull();
        assertThat(row.sourceIp()).isNotBlank();
        assertThat(row.userAgent()).isNotNull();
        assertThat(row.traceId()).isNotBlank();
        assertThat(row.requestPath()).as("認証の出来事では要求のパスを記録しない").isNull();
        assertThat(byThread).as("記録は要求と同じスレッドで行う").hasSize(1);
        assertThat(byThread.values().iterator().next())
                .filteredOn(kind -> kind.contains("audit_events"))
                .containsExactly("insert audit_events");
    }

    @Test
    @DisplayName("a login with an unknown email records LOGIN_FAILED with USER_NOT_FOUND and the entered address")
    void unknownEmailIsRecorded() {
        String unknown = "nobody-" + UUID.randomUUID() + "@example.com";
        int before = rows.count();

        assertThat(api.login(unknown, PASSWORD).statusCode()).isEqualTo(401);

        assertThat(rows.count()).isEqualTo(before + 1);
        AuditRows.AuditRow row = rows.last();
        assertThat(row.eventType()).isEqualTo("LOGIN_FAILED");
        assertThat(row.result()).isEqualTo("FAILURE");
        assertThat(row.failureReason()).isEqualTo("USER_NOT_FOUND");
        assertThat(row.enteredEmail()).isEqualTo(unknown);
        assertThat(row.traceId()).isNotBlank();
    }

    @Test
    @DisplayName("a wrong password records PASSWORD_MISMATCH and a locked account records ACCOUNT_LOCKED")
    void failureReasonsAreRecorded() {
        assertThat(api.login(email, "まちがい").statusCode()).isEqualTo(401);
        assertThat(rows.last().failureReason()).isEqualTo("PASSWORD_MISMATCH");
        assertThat(rows.last().traceId()).isNotBlank();

        for (int i = 0; i < 4; i++) {
            api.login(email, "まちがい");
        }
        int before = rows.count();

        assertThat(api.login(email, PASSWORD).statusCode()).isEqualTo(401);

        assertThat(rows.count()).isEqualTo(before + 1);
        assertThat(rows.last().failureReason()).isEqualTo("ACCOUNT_LOCKED");
        assertThat(rows.last().traceId()).isNotBlank();
    }

    @Test
    @DisplayName("logins of a suspended user record LOGIN_FAILED with ACCOUNT_SUSPENDED in the same shape as a wrong"
            + " password, one insert on the request thread each")
    void suspendedLoginsAreRecorded() {
        String suspendedEmail = "audit-suspended-" + UUID.randomUUID() + "@example.com";
        long suspendedId = TestUserAccounts.create(userAccountService, suspendedEmail, PASSWORD, false);
        new TestUserSuspension(new TransactionTemplate(transactionManager), userAccountService, revocationService)
                .suspend(suspendedId);

        for (String password : new String[] {PASSWORD, "まちがい"}) {
            int before = rows.count();
            SqlStatementCounter.start();
            assertThat(api.login(suspendedEmail, password).statusCode()).isEqualTo(401);
            Map<String, List<String>> byThread = SqlStatementCounter.stop();

            assertThat(rows.count()).isEqualTo(before + 1);
            AuditRows.AuditRow row = rows.last();
            assertThat(row.eventType()).isEqualTo("LOGIN_FAILED");
            assertThat(row.result()).isEqualTo("FAILURE");
            assertThat(row.failureReason()).isEqualTo("ACCOUNT_SUSPENDED");
            assertThat(row.occurredAt()).isEqualTo(AuthApiTestConfig.START);
            assertThat(row.enteredEmail()).as("停止中だけ空にしない（NFR 設計の R-03）").isEqualTo(suspendedEmail);
            assertThat(row.sourceIp()).isNotBlank();
            assertThat(row.userAgent()).isNotNull();
            assertThat(row.traceId()).isNotBlank();
            assertThat(row.requestPath()).isNull();
            // 操作した人と対象の利用者は、既存のログインの失敗と同じく空（AuditEventFactory を変えない。依頼者の決定 G-1）。
            assertThat(jdbc.queryForMap(
                            "SELECT actor_user_id, target_user_id FROM audit_events WHERE audit_event_id = ?",
                            row.auditEventId()))
                    .containsEntry("ACTOR_USER_ID", null)
                    .containsEntry("TARGET_USER_ID", null);
            assertThat(byThread).as("記録は要求と同じスレッドで行う").hasSize(1);
            assertThat(byThread.values().iterator().next())
                    .filteredOn(kind -> kind.contains("audit_events"))
                    .containsExactly("insert audit_events");
        }

        // パスワードの誤り（停止していない利用者）の行と、理由のほかは同じ形になる。
        assertThat(api.login(email, "まちがい").statusCode()).isEqualTo(401);
        assertThat(jdbc.queryForMap(
                        "SELECT actor_user_id, target_user_id FROM audit_events WHERE audit_event_id = ?",
                        rows.last().auditEventId()))
                .containsEntry("ACTOR_USER_ID", null)
                .containsEntry("TARGET_USER_ID", null);
    }

    @Test
    @DisplayName("a logout records LOGGED_OUT while an unknown cookie records nothing")
    void logoutIsRecorded() {
        String cookie = AuthApi.cookieValue(api.login(email, PASSWORD));
        int before = rows.count();

        assertThat(api.logout(cookie, api.origin()).statusCode()).isEqualTo(204);

        assertThat(rows.count()).isEqualTo(before + 1);
        AuditRows.AuditRow row = rows.last();
        assertThat(row.eventType()).isEqualTo("LOGGED_OUT");
        assertThat(row.result()).isEqualTo("SUCCESS");
        assertThat(row.enteredEmail()).isEqualTo(email);
        assertThat(row.traceId()).isNotBlank();

        int afterLogout = rows.count();
        assertThat(api.logout("unknown-token-value", api.origin()).statusCode()).isEqualTo(204);
        assertThat(rows.count()).isEqualTo(afterLogout);
    }

    /**
     * 監査の記録は表だけにあり、アプリのログに出さない（BR3.2、NFR9.2）。もとの {@code AuditNotInAppLogIT} の3つ（成功のログイン・
     * 失敗のログインとログアウト・表の行の順）を、1つの流れにまとめた。
     */
    @Test
    @DisplayName("a failed login, a successful login and a logout are recorded in the table only, in order,"
            + " and write nothing to the application log")
    void eventsAreOnlyInTheTable(CapturedOutput output) {
        int before = rows.count();

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            api.login(email, "まちがい");
            HttpResponse<String> login = api.login(email, PASSWORD);
            assertThat(login.statusCode()).isEqualTo(200);
            api.logout(AuthApi.cookieValue(login), api.origin());

            assertThat(logs.list()).as("成功した記録はアプリのログに出さない").isEmpty();
        }

        assertThat(rows.count()).isEqualTo(before + 3);
        assertThat(rows.all())
                .extracting(AuditRows.AuditRow::eventType)
                .containsSequence("LOGIN_FAILED", "LOGIN_SUCCEEDED", "LOGGED_OUT");
        assertThat(JsonLogRecords.parse(output.getOut()))
                .noneMatch(record -> String.valueOf(record.get("message")).contains("LOGIN_SUCCEEDED"))
                .noneMatch(record -> String.valueOf(record.get("message")).contains("LOGIN_FAILED"))
                .noneMatch(record -> String.valueOf(record.get("message")).contains("LOGGED_OUT"));
    }
}
