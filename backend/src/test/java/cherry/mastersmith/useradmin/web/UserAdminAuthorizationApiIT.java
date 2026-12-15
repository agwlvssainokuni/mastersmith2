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
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.auth.testsupport.MutableClock;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleFixtures;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.useradmin.testsupport.UserAdminApi;
import cherry.mastersmith.useradmin.testsupport.UserAdminFixtures;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * 利用者の管理の7つの口の認可の表（7つの口 × 4つの主体 = 28 行。Intent 260930-user-admin の U2・U3、契約 C2・C3、BR1.1・BR4.1、
 * NFR1.1〜NFR1.3）の結合テスト。{@code team.md} の必須のテスト（権限ごとの API の認可のテストの共通の形）。
 *
 * <p>段4（テストの見直し）で、一覧（{@code UserAdminListApiIT}）・氏名と言語の変更（{@code UserAdminProfileApiIT}）・5つの管理の操作
 * （{@code UserAdminOperationsApiIT}）の3つのクラスに散っていた認可の確かめ（未認証の 401・管理者でない利用者の 403・停止中の管理者の
 * 401・管理者の成功）を、この1つの表にまとめた。
 *
 * <p>主体は未認証・要る権限だけを欠く利用者・管理者・停止中の管理者。403 を確かめる利用者は、テストの DSL のすべてのスキーマに FULL・
 * CREATE と DELETE を可にしたロールを作業ロールに持ち、管理者の印だけを欠く利用者（{@code GroupAdminAuthorizationApiIT} と同じ形）。
 * 停止中の管理者は、既存のアクセストークンの認証の入口で拒否されるため 401（{@code AUTHENTICATION_REQUIRED}）になる。
 *
 * <p>拒否の後は、対象の利用者の行とロックの状態の行を読み直し、変わっていないことを確かめる。監査の行は、未認証が既存のアクセスの拒否
 * （{@code ACCESS_DENIED TOKEN_MISSING}）、管理者でない利用者が {@code ACCESS_DENIED NOT_ADMIN} のちょうど1件で、要求のパスに検索の
 * 文字（{@code q}）を含まない。停止中の管理者の拒否は監査に残らない。管理者の成功では、管理の操作の監査がちょうど1行増え、ほかの
 * 監査の行は増えない（一覧と氏名と言語の変更は監査の行を増やさない）。拒否の応答には、検索の文字と対象の利用者のメールアドレスに
 * 入れた印を含まない。
 */
@AuthApiSpringBootTest
class UserAdminAuthorizationApiIT {

    private static final String USER_ADMIN_EVENTS = "SELECT COUNT(*) FROM audit_events WHERE event_type IN"
            + " ('USER_ADMIN_GRANTED', 'USER_ADMIN_REVOKED', 'USER_SUSPENDED', 'USER_RESUMED', 'LOGIN_FAILURES_RESET')";

    /** 7つの口と、管理者のときの成功の状態コード、管理の操作の監査の数の増え方。 */
    enum Endpoint {
        LIST(200, 0),
        PROFILE(204, 0),
        GRANT_ADMIN(204, 1),
        REVOKE_ADMIN(204, 1),
        SUSPEND(204, 1),
        RESUME(204, 1),
        RESET_LOGIN_FAILURES(204, 1);

        private final int success;

        private final int auditedOperations;

        Endpoint(int success, int auditedOperations) {
            this.success = success;
            this.auditedOperations = auditedOperations;
        }

        /** 管理の操作の口の名前（{@code grant-admin} など）。 */
        String action() {
            return name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }

    /** 主体。 */
    enum Subject {
        ANONYMOUS,
        FULL_ROLE_WITHOUT_ADMIN_FLAG,
        ADMIN,
        SUSPENDED_ADMIN
    }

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

    private UserAdminApi api;

    private UserAdminFixtures fixtures;

    private RoleActors actors;

    private RoleFixtures roleFixtures;

    @BeforeEach
    void setUp() {
        api = new UserAdminApi(port);
        fixtures = new UserAdminFixtures(userAccountService, revocationService, transactionManager, jdbc, port);
        actors = new RoleActors(userAccountService, revocationService, transactionManager, port);
        roleFixtures = new RoleFixtures(jdbc);
    }

    static Stream<Arguments> table() {
        List<Arguments> rows = new ArrayList<>();
        for (Endpoint endpoint : Endpoint.values()) {
            for (Subject subject : Subject.values()) {
                rows.add(Arguments.of(endpoint, subject));
            }
        }
        return rows.stream();
    }

    private String tokenOf(Subject subject) {
        return switch (subject) {
            case ANONYMOUS -> null;
            case FULL_ROLE_WITHOUT_ADMIN_FLAG ->
                actors.adminFlagMissingFullRole(roleFixtures).token();
            case ADMIN -> actors.admin().token();
            case SUSPENDED_ADMIN -> actors.suspendedAdmin().token();
        };
    }

    /** 口ごとに、管理者なら成功する状態の対象の利用者を作る。 */
    private long target(Endpoint endpoint, String mark) {
        long target = fixtures.create("target-" + mark + "@example.com", "対象 利用者", endpoint == Endpoint.REVOKE_ADMIN);
        fixtures.lockState(target, 5, clock.instant().plus(Duration.ofMinutes(15)));
        if (endpoint == Endpoint.RESUME) {
            fixtures.suspend(target);
        }
        return target;
    }

    private Map<String, Object> state(long target) {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put(
                "user",
                jdbc.queryForMap(
                        "SELECT email, display_name, language, theme, font_size, password_hash, admin_flag, suspended,"
                                + " created_at FROM users WHERE user_id = ?",
                        target));
        state.put("lock", fixtures.lockColumns(target));
        return state;
    }

    private long lastAuditEventId() {
        Long id = jdbc.queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
        return id == null ? 0 : id;
    }

    private List<String> auditAddedAfter(long auditBefore) {
        return jdbc.queryForList(
                "SELECT event_type || ' ' || COALESCE(failure_reason, '-') || ' ' || COALESCE(request_path, '-')"
                        + " FROM audit_events WHERE audit_event_id > ? ORDER BY audit_event_id",
                String.class,
                auditBefore);
    }

    private int userAdminEvents() {
        Integer count = jdbc.queryForObject(USER_ADMIN_EVENTS, Integer.class);
        return count == null ? 0 : count;
    }

    private static String path(Endpoint endpoint, long target) {
        return switch (endpoint) {
            case LIST -> UserAdminApi.PATH;
            case PROFILE -> UserAdminApi.PATH + "/" + target + "/profile";
            default -> UserAdminApi.PATH + "/" + target + "/" + endpoint.action();
        };
    }

    @ParameterizedTest(name = "{0} by {1}")
    @MethodSource("table")
    void authorization(Endpoint endpoint, Subject subject) {
        String mark = UserAdminFixtures.marker();
        long target = target(endpoint, mark);
        String token = tokenOf(subject);
        Map<String, Object> before = state(target);
        int operationsBefore = userAdminEvents();
        long auditBefore = lastAuditEventId();

        HttpResponse<String> response = switch (endpoint) {
            case LIST -> api.list(token, "?q=" + mark);
            case PROFILE -> api.putProfile(token, String.valueOf(target), "変える", "en");
            default -> api.operate(token, target, endpoint.action());
        };

        if (subject == Subject.ADMIN) {
            assertThat(response.statusCode()).as(response.body()).isEqualTo(endpoint.success);
            assertThat(userAdminEvents()).isEqualTo(operationsBefore + endpoint.auditedOperations);
            assertThat(auditAddedAfter(auditBefore))
                    .as("管理者の成功で増える監査の行は管理の操作の1行だけ（一覧と氏名と言語の変更は増えない）")
                    .hasSize(endpoint.auditedOperations);
            return;
        }
        switch (subject) {
            case ANONYMOUS, SUSPENDED_ADMIN -> {
                assertThat(response.statusCode()).isEqualTo(401);
                assertThat(json(response)).containsEntry("code", "AUTHENTICATION_REQUIRED");
            }
            default -> {
                assertThat(response.statusCode()).isEqualTo(403);
                assertThat(json(response)).containsEntry("code", "ACCESS_DENIED");
            }
        }
        assertThat(response.body()).as("拒否の応答に検索の文字が無い").doesNotContain(mark);
        assertThat(state(target)).as("拒否の後に状態は変わらない").isEqualTo(before);
        List<String> expectedAudit = switch (subject) {
            case ANONYMOUS -> List.of("ACCESS_DENIED TOKEN_MISSING " + path(endpoint, target));
            case FULL_ROLE_WITHOUT_ADMIN_FLAG -> List.of("ACCESS_DENIED NOT_ADMIN " + path(endpoint, target));
            default -> List.of();
        };
        assertThat(auditAddedAfter(auditBefore))
                .as("既存のアクセスの拒否（トークンなし・管理者でない）だけが残り、停止中は残らず、パスに q が無い")
                .containsExactlyElementsOf(expectedAudit);
    }
}
