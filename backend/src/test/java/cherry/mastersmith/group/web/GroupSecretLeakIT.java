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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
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
 * グループの機能の漏えいの防止（機能ごとの {@code SecretLeakIT}。team.md の秘密情報の漏えい、project.md の Forbidden）の結合テスト。
 * {@code cherry.mastersmith} のロガーをテストの間だけ TRACE にしてメソッドの呼び出しの追跡を有効にし、メンバーの個人に関する値と
 * H2 の一意の違反の文が、アプリのログ・監査の行・応答に出ないことを確かめる（既存の {@code *SecretLeakIT} と同じ形）。
 *
 * <p>段4（テストの見直し）で、同じ文脈（{@link AuthApiSpringBootTest} に待ち合わせの口と削除の問い合わせの差し替えを取り込む）を
 * それぞれ起こしていた2つのクラスを、このクラスの組（{@link Nested}）にまとめた。TRACE にする区間と確かめはもとのまま。
 *
 * <ul>
 *   <li>{@link Members}（もとの {@code GroupSecretLeakIT}。BR9.1・BR9.2、NFR1.6、AC2.1.12、{@code security-design.md} 4.2）:
 *       詳細の読み取りとメンバーの足し外し。
 *   <li>{@link UniqueViolation}（もとの {@code GroupUniqueViolationSecretLeakIT}。BR9.3、NFR1.8、捨ての試しの T6、
 *       {@code security-design.md} 4.1）: 同じ名前の作成の重なりによる名前の鍵の一意の制約（{@code uk_groups_name_key}）の違反。
 * </ul>
 */
@AuthApiSpringBootTest
@Import({TestGroupBarrier.Config.class, TestGroupDeletionGuard.Config.class})
@ExtendWith(OutputCaptureExtension.class)
class GroupSecretLeakIT {

    private static final String ROOT_LOGGER = "cherry.mastersmith";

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
    LoggingSystem loggingSystem;

    @Autowired
    JdbcTemplate jdbc;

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
        loggingSystem.setLogLevel(ROOT_LOGGER, null);
    }

    /**
     * メンバーの個人に関する値（もとの {@code GroupSecretLeakIT}）。TRACE で詳細を読み、メンバーを足し外ししても、メンバーの
     * メールアドレス・氏名がアプリのログに出ないこと、応答にパスワードのハッシュ値などが無いことを確かめる。
     */
    @Nested
    @DisplayName("member values")
    class Members {

        @Test
        @DisplayName(
                "with TRACE, reading the detail and adding and removing members leak no member email or display name")
        void noPersonalValuesInTheLog(CapturedOutput output) {
            Actor taro = actors.user("漏えい 確かめ 太郎");
            Actor hanako = actors.user("漏えい 確かめ 花子");
            long groupId = ((Number) HttpTestClient.json(api.create(admin.token(), GroupFixtures.uniqueName("漏えい")))
                            .get("groupId"))
                    .longValue();

            int offset = output.getOut().length();
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            List<HttpResponse<String>> responses;
            try {
                responses = List.of(
                        api.addMember(admin.token(), groupId, taro.userId()),
                        api.addMember(admin.token(), groupId, hanako.userId()),
                        api.detail(admin.token(), groupId),
                        api.list(admin.token(), ""),
                        api.removeMember(admin.token(), groupId, taro.userId()));
            } finally {
                loggingSystem.setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(204, 204, 200, 200, 204);
            assertThat(responses.get(2).body()).contains(taro.email()).contains("漏えい 確かめ 花子");
            assertThat(logs)
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("ENTER GroupAdminService#detail")
                    .contains("ENTER UserAccountService#findSummariesByIds");
            JsonLogRecords.assertContainsNoSecret(
                    logs,
                    taro.email(),
                    hanako.email(),
                    taro.email().toUpperCase(Locale.ROOT),
                    "漏えい 確かめ 太郎",
                    "漏えい 確かめ 花子",
                    RoleActors.PASSWORD);
            for (HttpResponse<String> response : responses) {
                assertThat(response.body())
                        .doesNotContain("$2a$")
                        .doesNotContainIgnoringCase("passwordHash")
                        .doesNotContainIgnoringCase("tokenHash")
                        .doesNotContainIgnoringCase("consecutiveFailures")
                        .doesNotContainIgnoringCase("lockedUntil");
            }
            for (var row : jdbc.queryForList("SELECT * FROM audit_events WHERE event_type LIKE 'GROUP_%'")) {
                assertThat(String.valueOf(row.values()))
                        .doesNotContain(taro.email())
                        .doesNotContain(hanako.email())
                        .doesNotContain("漏えい 確かめ");
            }
        }
    }

    /**
     * 同じ名前の作成の重なりによる名前の鍵の一意の制約の違反（もとの {@code GroupUniqueViolationSecretLeakIT}）。H2 の違反の文
     * （鍵の値を含む）が、応答・アプリのログ・監査の行に出ないことを確かめる。
     *
     * <p>本番の {@code application.yaml} の {@code org.hibernate.orm.jdbc.error: OFF} が消されると、Hibernate が違反の文を WARN で
     * 出して落ちる（NFR 設計の読み直しの R-09 の守り）。重なりは待ち合わせの口で確実に作り（{@code reliability-design.md} 4.2 の
     * #2）、{@code cherry.mastersmith} のロガーを TRACE にして確かめる（{@code UserSecretLeakIT.UniqueViolation} と同じ形。TRACE の
     * 出力は既定の INFO で出る行をすべて含み、本体にログの水準で分かれる経路は無いため、INFO の場合は別に流さない。Hibernate の
     * ロガーの水準は変えない）。グループの名前は個人に関する値として扱わないため、TRACE の引数に名前が出ることは確かめの対象にしない。
     */
    @Nested
    @DisplayName("unique violations")
    class UniqueViolation {

        /** H2 の違反の文の目印。 */
        private static final String[] VIOLATION_MARKERS = {
            "UK_GROUPS_NAME_KEY", "Unique index or primary key violation", "could not execute statement"
        };

        private void overlap(CapturedOutput output) throws Exception {
            String name = GroupFixtures.uniqueName("違反 漏えい");
            long before = jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
            int offset = output.getOut().length();
            Gate later = barrier.hold(Point.AFTER_CHECK, GroupOperation.CREATE, name.toLowerCase(Locale.ROOT));

            CompletableFuture<HttpResponse<String>> b =
                    CompletableFuture.supplyAsync(() -> api.create(admin.token(), name));
            later.awaitArrival();
            HttpResponse<String> a = api.create(admin.token(), name);
            later.release();
            HttpResponse<String> lost = b.get(TestGroupBarrier.WAIT_LIMIT.toSeconds(), TimeUnit.SECONDS);

            assertThat(a.statusCode()).isEqualTo(201);
            assertThat(lost.statusCode()).as("違反が起きたことの確かめ").isEqualTo(409);
            String logs = output.getOut().substring(offset) + output.getErr();
            JsonLogRecords.assertContainsNoSecret(logs, VIOLATION_MARKERS);
            for (String marker : VIOLATION_MARKERS) {
                assertThat(lost.body()).doesNotContainIgnoringCase(marker);
            }
            List<Map<String, Object>> rows =
                    jdbc.queryForList("SELECT * FROM audit_events WHERE audit_event_id > ?", before);
            assertThat(rows).isNotEmpty();
            for (Map<String, Object> row : rows) {
                for (String marker : VIOLATION_MARKERS) {
                    assertThat(String.valueOf(row.values())).doesNotContainIgnoringCase(marker);
                }
            }
        }

        @Test
        @DisplayName("with TRACE, an overlapping creation leaks no violation text")
        void traceLevel(CapturedOutput output) throws Exception {
            loggingSystem.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            int offset = output.getOut().length();

            overlap(output);

            assertThat(output.getOut().substring(offset))
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("ENTER GroupAdminService#create");
        }
    }
}
