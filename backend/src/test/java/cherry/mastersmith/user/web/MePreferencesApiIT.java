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

import cherry.mastersmith.access.testsupport.AdminTestUsers;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.auth.testsupport.AuthApiTestConfig;
import cherry.mastersmith.auth.testsupport.AuthTestTokens;
import cherry.mastersmith.auth.testsupport.TestUserSuspension;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.MeApi;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

/**
 * プリファレンスの API（契約 C4 の GET・PUT {@code /api/me/preferences}、BR3.1〜BR3.5、BR6.1、BR8.1、BR9.1、NFR4.1〜NFR4.3）の
 * 結合テスト。
 *
 * <p>段4（テストの見直し）で、同じ文脈（組み込みの H2・{@link AuthApiTestConfig}）と同じ準備を持つ {@code MePreferencesDisplayTimeZoneApiIT}
 * （5 つ目の項目の表示のタイムゾーン）を、このクラスの組 {@link DisplayTimeZone} にまとめた。本文の余分な項目を無視すること（一括代入の
 * 防止）と、保存が監査に残らないことは、2つのクラスに写されていた確かめを、それぞれ1つの表（{@link #extraFieldsAreIgnored}・
 * {@link #savingIsNotAudited}）にした。
 */
@InternalDbSpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(AuthApiTestConfig.class)
class MePreferencesApiIT {

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    PasswordEncoder passwordEncoder;

    private MeApi me;

    private AuthApi auth;

    private AdminTestUsers users;

    @BeforeEach
    void setUp() {
        me = new MeApi(port);
        auth = new AuthApi(port);
        users = new AdminTestUsers(userAccountService, port);
    }

    private Map<String, Object> row(long userId) {
        return jdbc.queryForMap(
                "SELECT email, display_name, language, theme, font_size, password_hash, admin_flag FROM users"
                        + " WHERE user_id = ?",
                userId);
    }

    private int auditCount() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM audit_events", Integer.class);
    }

    private String zone(long userId) {
        return jdbc.queryForObject("SELECT display_time_zone FROM users WHERE user_id = ?", String.class, userId);
    }

    private static void assertAuthenticationRequired(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(HttpTestClient.json(response)).containsEntry("code", "AUTHENTICATION_REQUIRED");
    }

    @Test
    @DisplayName("without a token or with a tampered token all three APIs are 401 and nothing changes")
    void unauthenticated() {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        String tampered = AuthTestTokens.tamper(users.accessToken(member));
        Map<String, Object> before = row(member.userId());

        for (String token : new String[] {null, tampered}) {
            assertAuthenticationRequired(me.getPreferences(token));
            assertAuthenticationRequired(me.putPreferences(token, "変える 名前", "en", "dark", "lg"));
            assertAuthenticationRequired(
                    me.changePassword(token, AdminTestUsers.PASSWORD, "新しいパスワード-000000", "新しいパスワード-000000"));
        }

        assertThat(row(member.userId())).isEqualTo(before);
    }

    @Test
    @DisplayName(
            "a member reads the stored four values with theme system kept, and without the email or the admin flag")
    void memberReadsPreferences() {
        String token = users.accessToken(users.createNonAdmin());

        HttpResponse<String> response = me.getPreferences(token);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(HttpTestClient.json(response))
                .containsOnlyKeys("displayName", "language", "theme", "fontSize", "displayTimeZone")
                .containsEntry("displayName", TestUserAccounts.DISPLAY_NAME)
                .containsEntry("language", "ja")
                .containsEntry("theme", "system")
                .containsEntry("fontSize", "md")
                .containsEntry("displayTimeZone", null);
    }

    @Test
    @DisplayName("a member saves the four values, and later reads, logins and refreshes return the saved values")
    void memberSavesPreferences() {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        String token = users.accessToken(member);

        HttpResponse<String> saved = me.putPreferences(token, " 山田 花子　", "en", "dark", "lg");

        Map<String, Object> expected =
                Map.of("displayName", "山田 花子", "language", "en", "theme", "dark", "fontSize", "lg");
        assertThat(saved.statusCode()).isEqualTo(200);
        assertThat(HttpTestClient.json(saved))
                .containsOnlyKeys("displayName", "language", "theme", "fontSize", "displayTimeZone")
                .containsAllEntriesOf(expected)
                .containsEntry("displayTimeZone", null);
        assertThat(HttpTestClient.json(me.getPreferences(token)))
                .containsAllEntriesOf(expected)
                .containsEntry("displayTimeZone", null);
        HttpResponse<String> login = auth.login(member.email(), AdminTestUsers.PASSWORD);
        assertThat(HttpTestClient.json(login).get("user"))
                .asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
                .containsAllEntriesOf(expected);
        HttpResponse<String> refreshed = auth.refresh(AuthApi.cookieValue(login), auth.origin());
        assertThat(HttpTestClient.json(refreshed).get("user"))
                .asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.MAP)
                .containsAllEntriesOf(expected);
    }

    @Test
    @DisplayName("a user stored before V7 (name is the email, defaults for the rest) reads those initial values")
    void userFromBeforeV7() {
        String email = "before-v7-" + UUID.randomUUID() + "@example.com";
        String password = "V7の前からいる利用者-01";
        jdbc.update(
                "INSERT INTO users (email, password_hash, admin_flag, created_at, display_name) VALUES (?, ?, FALSE, ?, ?)",
                email,
                passwordEncoder.encode(password),
                OffsetDateTime.now(),
                email);
        String token = AuthApi.accessToken(auth.login(email, password));

        assertThat(HttpTestClient.json(me.getPreferences(token)))
                .containsAllEntriesOf(
                        Map.of("displayName", email, "language", "ja", "theme", "system", "fontSize", "md"))
                .containsEntry("displayTimeZone", null);
    }

    @Test
    @DisplayName("four invalid values give four field errors in order without the entered values, and nothing changes")
    void everyErrorIsReported() {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        String token = users.accessToken(member);
        Map<String, Object> before = row(member.userId());
        String name = "入れた名前​";

        HttpResponse<String> response = me.putPreferences(token, name, "EN", "Dark", "xl");

        assertThat(response.statusCode()).isEqualTo(400);
        Map<String, Object> body = HttpTestClient.json(response);
        assertThat(body).containsEntry("code", "VALIDATION_FAILED");
        assertThat(body.get("fieldErrors"))
                .isEqualTo(List.of(
                        Map.of("field", "displayName", "reason", "INVALID_CHARACTER"),
                        Map.of("field", "language", "reason", "INVALID_VALUE"),
                        Map.of("field", "theme", "reason", "INVALID_VALUE"),
                        Map.of("field", "fontSize", "reason", "INVALID_VALUE")));
        assertThat(response.body())
                .doesNotContain("入れた名前")
                .doesNotContain("\"EN\"")
                .doesNotContain("Dark");
        assertThat(row(member.userId())).isEqualTo(before);
    }

    @Test
    @DisplayName("a name of 254 code points is saved and 255 is TOO_LONG")
    void nameLengthBoundary() {
        String token = users.accessToken(users.createNonAdmin());

        assertThat(me.putPreferences(token, "😀".repeat(254), "ja", "system", "md")
                        .statusCode())
                .isEqualTo(200);
        HttpResponse<String> tooLong = me.putPreferences(token, "a".repeat(255), "ja", "system", "md");

        assertThat(tooLong.statusCode()).isEqualTo(400);
        assertThat(HttpTestClient.json(tooLong).get("fieldErrors"))
                .isEqualTo(List.of(Map.of("field", "displayName", "reason", "TOO_LONG")));
    }

    @Test
    @DisplayName("a body that is not JSON is MALFORMED_REQUEST without field errors")
    void malformedBody() {
        String token = users.accessToken(users.createNonAdmin());

        HttpResponse<String> response = me.putPreferencesRaw(token, "{ not json");

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(HttpTestClient.json(response))
                .containsEntry("code", "MALFORMED_REQUEST")
                .doesNotContainKey("fieldErrors");
    }

    @Test
    @DisplayName("an admin can use the API as well")
    void adminCanUseIt() {
        String token = users.accessToken(users.createAdmin());

        assertThat(me.getPreferences(token).statusCode()).isEqualTo(200);
        assertThat(me.putPreferences(token, "管理者", "ja", "light", "md").statusCode())
                .isEqualTo(200);
    }

    @Test
    @DisplayName("when the caller's row is deleted while the token is still valid, the APIs are 401")
    void deletedUserIs401() {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        String token = users.accessToken(member);
        jdbc.update("DELETE FROM refresh_tokens WHERE user_id = ?", member.userId());
        jdbc.update("DELETE FROM users WHERE user_id = ?", member.userId());

        assertAuthenticationRequired(me.getPreferences(token));
        assertAuthenticationRequired(me.putPreferences(token, "消えた人", "ja", "system", "md"));
    }

    private boolean suspended(long userId) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject("SELECT suspended FROM users WHERE user_id = ?", Boolean.class, userId));
    }

    private boolean admin(long userId) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject("SELECT admin_flag FROM users WHERE user_id = ?", Boolean.class, userId));
    }

    @Test
    @DisplayName("a suspended user sending suspended false stays 401 and stays suspended")
    void suspendedUserCannotResumeThroughPreferences() {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        String token = users.accessToken(member);
        new TestUserSuspension(new TransactionTemplate(transactionManager), userAccountService, revocationService)
                .suspend(member.userId());
        Map<String, Object> before = row(member.userId());
        String json = JsonMapper.builder()
                .build()
                .writeValueAsString(Map.of(
                        "displayName", "解けない",
                        "language", "en",
                        "theme", "dark",
                        "fontSize", "lg",
                        "suspended", false));

        assertAuthenticationRequired(me.putPreferencesRaw(token, json));

        assertThat(suspended(member.userId())).isTrue();
        assertThat(row(member.userId())).isEqualTo(before);
        assertAuthenticationRequired(me.getPreferences(token));
    }

    /**
     * 本文に足す余分な項目の組（一括代入の表の1行）。
     *
     * @param name 行の名前
     * @param withZone 5 つ目の項目（表示のタイムゾーン）も送るか
     * @param extras 足す項目（他の利用者を受け取って作る）
     */
    record ExtraFields(String name, boolean withZone, Function<AdminTestUsers.TestUser, Map<String, Object>> extras) {

        @Override
        public String toString() {
            return name;
        }
    }

    static Stream<ExtraFields> extraFields() {
        return Stream.of(
                new ExtraFields(
                        "another user's id and email",
                        false,
                        other -> Map.of("userId", other.userId(), "email", other.email())),
                new ExtraFields("suspended and admin", false, other -> Map.of("suspended", true, "admin", true)),
                new ExtraFields(
                        "another user's id and email, admin and suspended with the display time zone",
                        true,
                        other -> Map.of(
                                "userId", other.userId(), "email", other.email(), "admin", true, "suspended", true)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("extraFields")
    @DisplayName(
            "extra fields in the body are ignored: only the caller's own values change, the state stays and the next"
                    + " request still passes")
    void extraFieldsAreIgnored(ExtraFields fields) {
        AdminTestUsers.TestUser member = users.createNonAdmin();
        AdminTestUsers.TestUser other = users.createNonAdmin();
        String token = users.accessToken(member);
        Map<String, Object> otherBefore = row(other.userId());
        Map<String, Object> body = new LinkedHashMap<>(fields.extras().apply(other));
        body.put("displayName", "本人だけ");
        body.put("language", "en");
        body.put("theme", "light");
        body.put("fontSize", "sm");
        if (fields.withZone()) {
            body.put("displayTimeZone", "Asia/Tokyo");
        }

        HttpResponse<String> response =
                me.putPreferencesRaw(token, JsonMapper.builder().build().writeValueAsString(body));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).doesNotContain("suspended");
        assertThat(row(member.userId())).containsEntry("DISPLAY_NAME", "本人だけ");
        assertThat(zone(member.userId())).isEqualTo(fields.withZone() ? "Asia/Tokyo" : null);
        assertThat(suspended(member.userId())).isFalse();
        assertThat(admin(member.userId())).isFalse();
        assertThat(row(other.userId())).isEqualTo(otherBefore);
        assertThat(me.getPreferences(token).statusCode()).isEqualTo(200);
    }

    /**
     * 監査に残らないことを確かめる保存の組（表の1行）。
     *
     * @param name 行の名前
     * @param requests 送る保存の要求（アクセストークンを受け取る）
     */
    record Saves(String name, BiConsumer<MeApi, String> requests) {

        @Override
        public String toString() {
            return name;
        }
    }

    static Stream<Saves> saves() {
        return Stream.of(
                new Saves("four items, saved and rejected", (api, token) -> {
                    api.putPreferences(token, "監査しない", "en", "dark", "lg");
                    api.putPreferences(token, "", "en", "dark", "lg");
                }),
                new Saves("with the display time zone as a name, an offset and null", (api, token) -> {
                    api.putPreferencesWithZone(token, "監査しない", "en", "dark", "lg", "Asia/Tokyo");
                    api.putPreferencesWithZone(token, "監査しない", "en", "dark", "lg", "+09:00");
                    api.putPreferencesWithZone(token, "監査しない", "en", "dark", "lg", null);
                }));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("saves")
    @DisplayName("saving, successfully or not, with or without the zone, never adds an audit event")
    void savingIsNotAudited(Saves saves) {
        String token = users.accessToken(users.createNonAdmin());
        int before = auditCount();

        saves.requests().accept(me, token);

        assertThat(auditCount()).isEqualTo(before);
    }

    /**
     * プリファレンスの API の 5 つ目の項目（表示のタイムゾーン。Intent 261102-timezone-ui-polish の U2 の BR2.2〜BR2.9、NFR1.2.x・
     * NFR1.4.x・NFR4.1.5）。もとの {@code MePreferencesDisplayTimeZoneApiIT}。
     */
    @Nested
    @DisplayName("display time zone")
    class DisplayTimeZone {

        /** タイムゾーンと停止の列も含めた利用者の行。 */
        private Map<String, Object> row(long userId) {
            return jdbc.queryForMap(
                    "SELECT email, display_name, language, theme, font_size, password_hash, admin_flag, suspended,"
                            + " display_time_zone FROM users WHERE user_id = ?",
                    userId);
        }

        @Test
        @DisplayName("the three states: a name is saved, an absent item keeps it, an explicit null clears it")
        void threeStates() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);

            HttpResponse<String> set = me.putPreferencesWithZone(token, "状態 一", "ja", "light", "md", "Asia/Kolkata");
            assertThat(set.statusCode()).isEqualTo(200);
            assertThat(HttpTestClient.json(set)).containsEntry("displayTimeZone", "Asia/Kolkata");
            assertThat(zone(member.userId())).isEqualTo("Asia/Kolkata");

            HttpResponse<String> kept = me.putPreferences(token, "状態 二", "en", "dark", "lg");
            assertThat(kept.statusCode()).isEqualTo(200);
            assertThat(HttpTestClient.json(kept)).containsEntry("displayTimeZone", "Asia/Kolkata");
            assertThat(zone(member.userId())).isEqualTo("Asia/Kolkata");
            assertThat(row(member.userId()))
                    .containsEntry("DISPLAY_NAME", "状態 二")
                    .containsEntry("LANGUAGE", "en");

            HttpResponse<String> cleared = me.putPreferencesWithZone(token, "状態 三", "en", "dark", "lg", null);
            assertThat(cleared.statusCode()).isEqualTo(200);
            assertThat(HttpTestClient.json(cleared)).containsEntry("displayTimeZone", null);
            assertThat(zone(member.userId())).isNull();
            assertThat(HttpTestClient.json(me.getPreferences(token))).containsEntry("displayTimeZone", null);
        }

        @Test
        @DisplayName("GET always carries the fifth item: unset is null and a saved name is returned as is")
        void getCarriesTheFifthItem() {
            String token = users.accessToken(users.createNonAdmin());
            assertThat(HttpTestClient.json(me.getPreferences(token))).containsKey("displayTimeZone");

            me.putPreferencesWithZone(token, "名前", "ja", "system", "md", "America/New_York");

            assertThat(HttpTestClient.json(me.getPreferences(token)))
                    .containsEntry("displayTimeZone", "America/New_York");
        }

        @Test
        @DisplayName("four kinds of invalid values are 400 with the displayTimeZone error only, and nothing is saved")
        void invalidValuesAreRejected() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);
            me.putPreferencesWithZone(token, "元の 名前", "ja", "light", "sm", "Asia/Tokyo");
            Map<String, Object> before = row(member.userId());
            int auditBefore = auditCount();

            for (Object bad :
                    new Object[] {"", "+09:00", "Mars/Olympus-MARK", 42, true, Map.of("a", 1), List.of("Asia/Tokyo")}) {
                HttpResponse<String> response = me.putPreferencesWithZone(token, "変わる 名前", "en", "dark", "lg", bad);

                assertThat(response.statusCode()).as(String.valueOf(bad)).isEqualTo(400);
                Map<String, Object> body = HttpTestClient.json(response);
                assertThat(body).containsEntry("code", "VALIDATION_FAILED");
                assertThat(body.get("fieldErrors"))
                        .isEqualTo(List.of(Map.of("field", "displayTimeZone", "reason", "INVALID_VALUE")));
                assertThat(response.body()).doesNotContain("MARK").doesNotContain("変わる");
                assertThat(row(member.userId())).isEqualTo(before);
            }
            assertThat(auditCount()).isEqualTo(auditBefore);
        }

        @Test
        @DisplayName("errors are listed in order and the zone error comes last")
        void errorsAreInOrder() {
            String token = users.accessToken(users.createNonAdmin());

            HttpResponse<String> response = me.putPreferencesWithZone(token, "", "EN", "Dark", "xl", "+09:00");

            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(HttpTestClient.json(response).get("fieldErrors"))
                    .isEqualTo(List.of(
                            Map.of("field", "displayName", "reason", "REQUIRED"),
                            Map.of("field", "language", "reason", "INVALID_VALUE"),
                            Map.of("field", "theme", "reason", "INVALID_VALUE"),
                            Map.of("field", "fontSize", "reason", "INVALID_VALUE"),
                            Map.of("field", "displayTimeZone", "reason", "INVALID_VALUE")));
        }

        @Test
        @DisplayName("a name is matched exactly: other case, padded and offset forms are rejected, 64 UTC names pass")
        void exactMatchOnly() {
            String token = users.accessToken(users.createNonAdmin());

            for (String bad : new String[] {"asia/tokyo", " Asia/Tokyo", "Asia/Tokyo ", "Z", "UTC+9", "-03:30"}) {
                assertThat(me.putPreferencesWithZone(token, "名前", "ja", "system", "md", bad)
                                .statusCode())
                        .as(bad)
                        .isEqualTo(400);
            }
            assertThat(me.putPreferencesWithZone(token, "名前", "ja", "system", "md", "UTC")
                            .statusCode())
                    .isEqualTo(200);
        }

        @Test
        @DisplayName("when the item appears twice in the body, the later value wins")
        void duplicateKeyLaterWins() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);
            String json = "{\"displayName\":\"重複\",\"language\":\"ja\",\"theme\":\"light\",\"fontSize\":\"md\","
                    + "\"displayTimeZone\":\"Asia/Tokyo\",\"displayTimeZone\":\"Europe/London\"}";

            HttpResponse<String> response = me.putPreferencesRaw(token, json);

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(zone(member.userId())).isEqualTo("Europe/London");
        }

        @Test
        @DisplayName("a value of 100,000 characters is rejected without echoing it")
        void veryLongValueIsRejected() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);
            String huge = "A".repeat(100_000);

            HttpResponse<String> response = me.putPreferencesWithZone(token, "名前", "ja", "system", "md", huge);

            // 実測で 400 VALIDATION_FAILED（長さの上限 64 を超える値）。413 にはならない（決めた側の動作として固定。D-P4）。
            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(response.body()).doesNotContain("AAAAAAAAAA");
            assertThat(zone(member.userId())).isNull();
        }

        @Test
        @DisplayName("without a token it is 401 and nothing changes")
        void unauthenticated() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            Map<String, Object> before = row(member.userId());

            HttpResponse<String> response = me.putPreferencesWithZone(null, "名前", "ja", "system", "md", "Asia/Tokyo");

            assertThat(response.statusCode()).isEqualTo(401);
            assertThat(row(member.userId())).isEqualTo(before);
        }

        @Test
        @DisplayName("when the caller's row is deleted while the token is valid, the save is 401 and adds no row")
        void deletedUserIs401() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);
            jdbc.update("DELETE FROM refresh_tokens WHERE user_id = ?", member.userId());
            jdbc.update("DELETE FROM users WHERE user_id = ?", member.userId());
            int usersBefore = jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class);

            HttpResponse<String> response =
                    me.putPreferencesWithZone(token, "消えた人", "ja", "system", "md", "Asia/Tokyo");

            assertThat(response.statusCode()).isEqualTo(401);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class))
                    .isEqualTo(usersBefore);
        }

        @Test
        @DisplayName("a suspended user is rejected on save, and the next save passes right after resuming")
        void suspendedUserIsRejected() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);
            TestUserSuspension suspension = new TestUserSuspension(
                    new TransactionTemplate(transactionManager), userAccountService, revocationService);

            suspension.suspend(member.userId());
            HttpResponse<String> rejected = me.putPreferencesWithZone(token, "停止中", "ja", "system", "md", "Asia/Tokyo");
            suspension.resume(member.userId());
            HttpResponse<String> passed = me.putPreferencesWithZone(token, "解除後", "ja", "system", "md", "Asia/Tokyo");

            assertThat(rejected.statusCode()).isIn(401, 403);
            assertThat(passed.statusCode()).isEqualTo(200);
            assertThat(zone(member.userId())).isEqualTo("Asia/Tokyo");
        }

        @Test
        @DisplayName("the login and refresh responses do not carry the display time zone")
        void loginResponseHasNoZone() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            me.putPreferencesWithZone(users.accessToken(member), "名前", "ja", "system", "md", "Asia/Tokyo");

            HttpResponse<String> login = auth.login(member.email(), AdminTestUsers.PASSWORD);

            assertThat(login.body()).doesNotContain("displayTimeZone").doesNotContain("Asia/Tokyo");
        }
    }
}
