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
package cherry.mastersmith.access.web;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.access.domain.AccessDeniedReason;
import cherry.mastersmith.access.domain.AccessEventType;
import cherry.mastersmith.access.domain.AccessResult;
import cherry.mastersmith.access.domain.AdminAccessDeniedEvent;
import cherry.mastersmith.access.testsupport.AdminAccessSpringBootTest;
import cherry.mastersmith.access.testsupport.AdminAccessTestConfig;
import cherry.mastersmith.access.testsupport.AdminTestUsers;
import cherry.mastersmith.access.testsupport.CapturedAccessDeniedEvents;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthTestTokens;
import cherry.mastersmith.auth.testsupport.MutableClock;
import cherry.mastersmith.auth.testsupport.TestUserSuspension;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** アクセス拒否の出来事の結合テスト（FR9.1、BR3.1〜BR3.6、NFR10.1、NFR10.2）。 */
@AdminAccessSpringBootTest
class AccessDeniedEventsIT {

    @LocalServerPort
    int port;

    @Value("${mastersmith.auth.signing-key}")
    String signingKey;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    MutableClock clock;

    @Autowired
    CapturedAccessDeniedEvents captured;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    private HttpTestClient client;

    private AdminTestUsers users;

    private AuthTestTokens tokens;

    @BeforeEach
    void setUp() {
        client = new HttpTestClient(port);
        users = new AdminTestUsers(userAccountService, port);
        tokens = new AuthTestTokens(signingKey);
        clock.set(AdminAccessTestConfig.START);
        captured.clear();
    }

    private HttpResponse<String> call(String path, String accessToken) {
        return accessToken == null ? client.get(path) : client.get(path, "Authorization", "Bearer " + accessToken);
    }

    private List<AdminAccessDeniedEvent> events() {
        return captured.ofType(AdminAccessDeniedEvent.class);
    }

    @Test
    @DisplayName("a denied member produces one NOT_ADMIN event with every field")
    void deniedMemberProducesAnEvent() {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        String token = users.accessToken(member);
        captured.clear();

        assertThat(call(AdminCheckController.PATH, token).statusCode()).isEqualTo(403);

        assertThat(events()).singleElement().satisfies(event -> {
            assertThat(event.eventType()).isEqualTo(AccessEventType.ACCESS_DENIED);
            assertThat(event.result()).isEqualTo(AccessResult.FAILURE);
            assertThat(event.failureReason()).isEqualTo(AccessDeniedReason.NOT_ADMIN);
            assertThat(event.enteredEmail()).isEqualTo(member.email());
            assertThat(event.occurredAt()).isEqualTo(AdminAccessTestConfig.START);
            assertThat(event.requestPath()).isEqualTo(AdminCheckController.PATH);
            assertThat(event.sourceIp()).isNotBlank();
            assertThat(event.traceId()).isNotBlank();
        });
    }

    @Test
    @DisplayName("a request without a token produces a TOKEN_MISSING event")
    void missingTokenProducesAnEvent() {
        assertThat(call(AdminCheckController.PATH, null).statusCode()).isEqualTo(401);

        assertThat(events()).singleElement().satisfies(event -> {
            assertThat(event.failureReason()).isEqualTo(AccessDeniedReason.TOKEN_MISSING);
            assertThat(event.enteredEmail()).isNull();
            assertThat(event.requestPath()).isEqualTo(AdminCheckController.PATH);
        });
    }

    /** 管理の道へ送る、認証を通らないトークンの種類と、出来事の理由。 */
    enum BadToken {
        /** 形の壊れた値。 */
        MALFORMED(AccessDeniedReason.TOKEN_MALFORMED),
        /** 別の鍵で署名した値。 */
        OTHER_KEY(AccessDeniedReason.TOKEN_INVALID),
        /** アルゴリズムが none の値。 */
        ALG_NONE(AccessDeniedReason.TOKEN_INVALID),
        /** 内部DB にいない利用者の、正しく署名した値。 */
        UNKNOWN_USER(AccessDeniedReason.USER_NOT_FOUND);

        private final AccessDeniedReason reason;

        BadToken(AccessDeniedReason reason) {
            this.reason = reason;
        }
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(BadToken.class)
    @DisplayName("a malformed token, a token signed with another key, a token whose algorithm is none and a valid token"
            + " of a user that is not in the database each produce one event of its reason")
    void badTokenProducesAnEvent(BadToken bad) {
        AdminTestUsers.TestUser admin = users.createAdmin();
        captured.clear();
        Instant issuedAt = AdminAccessTestConfig.START;
        Instant expiresAt = AdminAccessTestConfig.START.plus(Duration.ofMinutes(5));
        String token = switch (bad) {
            case MALFORMED -> "not-a-json-web-token";
            case OTHER_KEY -> tokens.hs256WithOtherKey(admin.userId(), issuedAt, expiresAt);
            case ALG_NONE -> AuthTestTokens.algNone(admin.userId(), issuedAt, expiresAt);
            case UNKNOWN_USER -> tokens.hs256(987_654_321L, issuedAt, expiresAt);
        };

        assertThat(call(AdminCheckController.PATH, token).statusCode()).isEqualTo(401);

        assertThat(events())
                .singleElement()
                .satisfies(event -> assertThat(event.failureReason()).isEqualTo(bad.reason));
    }

    @Test
    @DisplayName("an expired token produces no event because it happens in normal use")
    void expiredTokenProducesNoEvent() {
        String token = users.accessToken(users.createAdmin());
        clock.advance(Duration.ofHours(1));
        captured.clear();

        assertThat(call(AdminCheckController.PATH, token).statusCode()).isEqualTo(401);

        assertThat(events()).isEmpty();
    }

    @Test
    @DisplayName("a valid token of a suspended administrator is 401 and produces no event, like an expired token")
    void suspendedUserProducesNoEvent() {
        AdminTestUsers.TestUser admin = users.createAdmin();
        String token = users.accessToken(admin);
        assertThat(call(AdminCheckController.PATH, token).statusCode()).isEqualTo(204);
        new TestUserSuspension(new TransactionTemplate(transactionManager), userAccountService, revocationService)
                .suspend(admin.userId());
        captured.clear();

        HttpResponse<String> response = call(AdminCheckController.PATH, token);

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(HttpTestClient.json(response)).containsEntry("code", "AUTHENTICATION_REQUIRED");
        assertThat(events()).isEmpty();
    }

    @Test
    @DisplayName("a 401 outside the admin-only area produces no event")
    void otherAreaProducesNoEvent() {
        assertThat(call("/api/no-such-api", null).statusCode()).isEqualTo(401);
        assertThat(call("/api/test-fixture/number", "not-a-json-web-token").statusCode())
                .isEqualTo(401);

        assertThat(events()).isEmpty();
    }

    @Test
    @DisplayName("a failing listener changes neither the 401 nor the 403 response")
    void aFailingListenerDoesNotChangeTheResponse() {
        String memberToken = users.accessToken(users.createNonAdmin());
        HttpResponse<String> deniedBefore = call(AdminCheckController.PATH, memberToken);
        HttpResponse<String> unauthenticatedBefore = call(AdminCheckController.PATH, null);
        captured.failOnNextEvents();

        HttpResponse<String> deniedAfter = call(AdminCheckController.PATH, memberToken);
        HttpResponse<String> unauthenticatedAfter = call(AdminCheckController.PATH, null);

        assertThat(deniedAfter.statusCode())
                .isEqualTo(deniedBefore.statusCode())
                .isEqualTo(403);
        assertThat(HttpTestClient.json(deniedAfter)).containsEntry("code", "ACCESS_DENIED");
        assertThat(unauthenticatedAfter.statusCode())
                .isEqualTo(unauthenticatedBefore.statusCode())
                .isEqualTo(401);
        assertThat(HttpTestClient.json(unauthenticatedAfter)).containsEntry("code", "AUTHENTICATION_REQUIRED");
    }

    /**
     * 拒否の要求のアプリのログは1行ずつの JSON で、{@code ACCESS_DENIED} の行がトレースID を持つ（もとは {@code AccessSecretLeakIT} の
     * 確かめ。3巡目 伏せ字で移した。NFR10.3、NFR10.4）。トークン・メールアドレスがログに出ないことは {@code ApplicationSecretLeakIT} が
     * 確かめる。
     */
    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName(
            "the log of a denied, an unauthenticated and a crafted admin request is JSON and the ACCESS_DENIED line"
                    + " carries a trace id")
    void deniedLogLineCarriesTraceId(CapturedOutput output) {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        String memberToken = users.accessToken(member);

        HttpResponse<String> denied = call(AdminCheckController.PATH, memberToken);
        HttpResponse<String> unauthenticated = call(AdminCheckController.PATH, null);
        HttpResponse<String> rejected = client.get("/api/admin/..;/secret");

        assertThat(denied.statusCode()).isEqualTo(403);
        assertThat(unauthenticated.statusCode()).isEqualTo(401);
        assertThat(rejected.statusCode()).isEqualTo(400);
        JsonLogRecords.assertAllLinesAreJson(output.getOut());
        List<Map<String, Object>> records = JsonLogRecords.parse(output.getOut());
        assertThat(records).anySatisfy(record -> assertThat(record).containsEntry("code", "ACCESS_DENIED"));
        assertThat(records)
                .filteredOn(record -> "ACCESS_DENIED".equals(record.get("code")))
                .allSatisfy(
                        record -> assertThat(record.get("traceId")).asString().isNotBlank());
    }
}
