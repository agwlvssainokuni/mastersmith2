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
import cherry.mastersmith.auth.testsupport.MutableClock;
import cherry.mastersmith.auth.testsupport.TestUserSuspension;
import cherry.mastersmith.common.error.domain.CommonProblemTypes;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import cherry.mastersmith.user.domain.UserProblemTypes;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.MeApi;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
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
 *
 * <p>パスワードの変更の API は組 {@link Password}。2巡目 段3（テストの見直し）で、同じ文脈（組み込みの H2・{@link AuthApiTestConfig}）と
 * 同じ準備（自分の API・認証の API・利用者の手伝い）をそれぞれ起こしていた {@code MePasswordApiIT} を、組 {@link Password}（{@link Nested}）
 * としてまとめた。時計はもとの {@code MePasswordApiIT} と同じく、テストごとに基準の時刻へ戻す（もとの {@code MePreferencesApiIT} は時計を
 * 進めず、基準の時刻のままだった）。テストの数と確かめはもとのまま。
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

    @Autowired
    MutableClock clock;

    private MeApi me;

    private AuthApi auth;

    private AdminTestUsers users;

    @BeforeEach
    void setUp() {
        clock.set(AuthApiTestConfig.START);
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

        /**
         * 拒否した表示のタイムゾーン（名前の門を通らない文字と、文字でない値）は ERROR のログにならない（もとは
         * {@code UserSecretLeakIT.DisplayTimeZone} の確かめ。3巡目 伏せ字で移した）。値と氏名がログに出ないことは
         * {@code ApplicationSecretLeakIT} が確かめる。
         */
        @Test
        @ExtendWith(OutputCaptureExtension.class)
        @DisplayName("a rejected zone value is not logged as an ERROR")
        void rejectionIsNotAnError(CapturedOutput output) {
            String token = users.accessToken(users.createNonAdmin());
            int offset = output.getOut().length();

            List<HttpResponse<String>> responses = List.of(
                    me.putPreferencesWithZone(token, "名前", "en", "dark", "lg", "Mars/Olympus"),
                    me.putPreferencesWithZone(token, "名前", "en", "dark", "lg", 424242));

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(400, 400);
            long warnOrAbove400 = output.getOut()
                    .substring(offset)
                    .lines()
                    .filter(line -> line.contains("\"level\":\"ERROR\""))
                    .count();
            assertThat(warnOrAbove400).as("拒否は ERROR にならない").isZero();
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

    /**
     * パスワードの変更の API（もとの {@code MePasswordApiIT}。契約 C4 の POST {@code /api/me/password}、BR4.1〜BR4.5、BR8.2・BR8.3、
     * NFR4.2・NFR4.5・NFR8.1、AC5.1.1〜AC5.1.6）。team.md の必須のテスト（今のパスワードの確かめ、規則の境界、変更の後のトークンの扱い）を
     * 含む。
     */
    @Nested
    @DisplayName("password")
    class Password {

        private static final String NEW_PASSWORD = "新しいパスワード-000001";

        private String hash(long userId) {
            return jdbc.queryForObject("SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"member", "admin"})
        @DisplayName(
                "a member or an admin changes the password with 204, then logs in only with the new password (AC5.1.1)")
        void changes(String role) {
            AdminTestUsers.TestUser member = "admin".equals(role) ? users.createAdmin() : users.createNonAdmin();
            String token = users.accessToken(member);

            HttpResponse<String> response =
                    me.changePassword(token, AdminTestUsers.PASSWORD, NEW_PASSWORD, NEW_PASSWORD);

            assertThat(response.statusCode()).isEqualTo(204);
            assertThat(response.body()).isEmpty();
            assertThat(response.headers().allValues("Set-Cookie"))
                    .as("トークンやクッキーを出し直さない")
                    .isEmpty();
            assertThat(auth.login(member.email(), NEW_PASSWORD).statusCode()).isEqualTo(200);
            assertThat(auth.login(member.email(), AdminTestUsers.PASSWORD).statusCode())
                    .isEqualTo(401);
        }

        @Test
        @DisplayName(
                "a wrong current password is 400 PASSWORD_CURRENT_MISMATCH and the user stays logged in (AC5.1.2, AC5.1.6)")
        void wrongCurrentPassword() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            HttpResponse<String> login = auth.login(member.email(), AdminTestUsers.PASSWORD);
            String token = AuthApi.accessToken(login);
            String before = hash(member.userId());

            HttpResponse<String> response = me.changePassword(token, "まちがったパスワード-9", NEW_PASSWORD, NEW_PASSWORD);

            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(HttpTestClient.json(response))
                    .containsEntry("code", "PASSWORD_CURRENT_MISMATCH")
                    .doesNotContainKey("fieldErrors");
            assertThat(hash(member.userId())).isEqualTo(before);
            assertThat(me.getPreferences(token).statusCode()).as("アクセストークンは使える").isEqualTo(200);
            assertThat(auth.refresh(AuthApi.cookieValue(login), auth.origin()).statusCode())
                    .as("リフレッシュトークンも使える")
                    .isEqualTo(200);
        }

        @ParameterizedTest(name = "[{index}] {3}")
        @CsvSource(
                delimiter = '|',
                value = {
                    "11|a|newPassword|TOO_SHORT",
                    "0|a|newPassword|REQUIRED",
                    "73|a|newPassword|TOO_LONG",
                    "11|😀|newPassword|TOO_SHORT"
                })
        @DisplayName("new passwords breaking the rule are refused with field errors, unchanged and unaudited (AC5.1.3)")
        void ruleBoundariesRejected(int count, String unit, String field, String reason) {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);
            String before = hash(member.userId());
            int audits = auditCount();
            String candidate = unit.repeat(count);

            HttpResponse<String> response = me.changePassword(token, AdminTestUsers.PASSWORD, candidate, candidate);

            assertThat(response.statusCode()).isEqualTo(400);
            Map<String, Object> body = HttpTestClient.json(response);
            assertThat(body).containsEntry("code", "VALIDATION_FAILED");
            assertThat(body.get("fieldErrors"))
                    .asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.LIST)
                    .contains(Map.of("field", field, "reason", reason));
            assertThat(hash(member.userId())).isEqualTo(before);
            assertThat(auditCount()).isEqualTo(audits);
        }

        @ParameterizedTest(name = "[{index}] {0} x {1}")
        @CsvSource(
                delimiter = '|',
                value = {"12|a", "72|a", "12|😀"})
        @DisplayName("new passwords at the accepted boundaries are accepted (AC5.1.3)")
        void ruleBoundariesAccepted(int count, String unit) {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String candidate = unit.repeat(count);

            assertThat(me.changePassword(users.accessToken(member), AdminTestUsers.PASSWORD, candidate, candidate)
                            .statusCode())
                    .isEqualTo(204);
            assertThat(auth.login(member.email(), candidate).statusCode()).isEqualTo(200);
        }

        @Test
        @DisplayName("two different entries of the new password are MISMATCH and nothing changes (AC5.1.3)")
        void confirmationMismatch() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String before = hash(member.userId());

            HttpResponse<String> response = me.changePassword(
                    users.accessToken(member), AdminTestUsers.PASSWORD, NEW_PASSWORD, NEW_PASSWORD + "x");

            assertThat(HttpTestClient.json(response).get("fieldErrors"))
                    .isEqualTo(List.of(Map.of("field", "newPasswordConfirmation", "reason", "MISMATCH")));
            assertThat(hash(member.userId())).isEqualTo(before);
        }

        @Test
        @DisplayName(
                "after changing on device A, both A and another device B can still refresh (AC5.1.4, the decided behavior)")
        void otherDevicesKeepTheirRefreshTokens() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            HttpResponse<String> deviceA = auth.login(member.email(), AdminTestUsers.PASSWORD);
            HttpResponse<String> deviceB = auth.login(member.email(), AdminTestUsers.PASSWORD);

            assertThat(me.changePassword(
                                    AuthApi.accessToken(deviceA), AdminTestUsers.PASSWORD, NEW_PASSWORD, NEW_PASSWORD)
                            .statusCode())
                    .isEqualTo(204);

            assertThat(auth.refresh(AuthApi.cookieValue(deviceA), auth.origin()).statusCode())
                    .isEqualTo(200);
            assertThat(auth.refresh(AuthApi.cookieValue(deviceB), auth.origin()).statusCode())
                    .isEqualTo(200);
        }

        @Test
        @DisplayName(
                "an access token issued before the change keeps working until it expires (AC5.1.5, the decided behavior)")
        void issuedAccessTokenWorksUntilExpiry() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String before = users.accessToken(member);

            assertThat(me.changePassword(before, AdminTestUsers.PASSWORD, NEW_PASSWORD, NEW_PASSWORD)
                            .statusCode())
                    .isEqualTo(204);

            assertThat(me.getPreferences(before).statusCode()).isEqualTo(200);
            clock.advance(Duration.ofSeconds(299));
            assertThat(me.getPreferences(before).statusCode()).as("有効期限の直前").isEqualTo(200);
            clock.advance(Duration.ofSeconds(1));
            assertThat(me.getPreferences(before).statusCode()).as("有効期限の時点").isEqualTo(401);
        }

        @Test
        @DisplayName(
                "six wrong current passwords do not block the seventh correct one and never touch the login lock (NFR4.5)")
        void mismatchesAreNotLimited() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);

            for (int i = 0; i < 6; i++) {
                assertThat(me.changePassword(token, "まちがい-" + i + "-パスワード", NEW_PASSWORD, NEW_PASSWORD)
                                .statusCode())
                        .isEqualTo(400);
            }
            HttpResponse<String> seventh =
                    me.changePassword(token, AdminTestUsers.PASSWORD, NEW_PASSWORD, NEW_PASSWORD);

            assertThat(seventh.statusCode()).isEqualTo(204);
            Map<String, Object> lock = jdbc.queryForMap(
                    "SELECT consecutive_failures, locked_until FROM login_attempt_states WHERE subject_id = ?",
                    member.userId());
            assertThat(lock.get("CONSECUTIVE_FAILURES")).isEqualTo(0);
            assertThat(lock.get("LOCKED_UNTIL")).isNull();
            assertThat(auth.login(member.email(), NEW_PASSWORD).statusCode()).isEqualTo(200);
        }

        @Test
        @DisplayName("the error texts follow Accept-Language for the mismatch and the validation failure (NFR8.1)")
        void errorTextsFollowAcceptLanguage() {
            String token = users.accessToken(users.createNonAdmin());

            Map<String, Object> mismatchJa = HttpTestClient.json(
                    me.changePassword(token, "まちがったパスワード-9", NEW_PASSWORD, NEW_PASSWORD, "Accept-Language", "ja"));
            Map<String, Object> mismatchEn = HttpTestClient.json(
                    me.changePassword(token, "まちがったパスワード-9", NEW_PASSWORD, NEW_PASSWORD, "Accept-Language", "en"));
            Map<String, Object> invalidJa = HttpTestClient.json(
                    me.changePassword(token, "", NEW_PASSWORD, NEW_PASSWORD, "Accept-Language", "ja"));
            Map<String, Object> invalidEn = HttpTestClient.json(
                    me.changePassword(token, "", NEW_PASSWORD, NEW_PASSWORD, "Accept-Language", "en"));

            assertThat(mismatchJa)
                    .containsEntry(
                            "title",
                            UserProblemTypes.PASSWORD_CURRENT_MISMATCH.title().ja());
            assertThat(mismatchEn)
                    .containsEntry(
                            "title",
                            UserProblemTypes.PASSWORD_CURRENT_MISMATCH.title().en());
            assertThat(invalidJa)
                    .containsEntry(
                            "title",
                            CommonProblemTypes.VALIDATION_FAILED.title().ja());
            assertThat(invalidEn)
                    .containsEntry(
                            "title",
                            CommonProblemTypes.VALIDATION_FAILED.title().en());
            assertThat(mismatchJa.get("detail")).isNotEqualTo(mismatchEn.get("detail"));
            assertThat(invalidJa.get("detail")).isNotEqualTo(invalidEn.get("detail"));
        }

        private boolean suspended(long userId) {
            return Boolean.TRUE.equals(
                    jdbc.queryForObject("SELECT suspended FROM users WHERE user_id = ?", Boolean.class, userId));
        }

        private boolean admin(long userId) {
            return Boolean.TRUE.equals(
                    jdbc.queryForObject("SELECT admin_flag FROM users WHERE user_id = ?", Boolean.class, userId));
        }

        /** パスワードの変更に、項目を足した本文をそのまま送る。 */
        private HttpResponse<String> changePasswordWith(String token, Map<String, Object> extra) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("currentPassword", AdminTestUsers.PASSWORD);
            body.put("newPassword", NEW_PASSWORD);
            body.put("newPasswordConfirmation", NEW_PASSWORD);
            body.putAll(extra);
            HttpTestClient client = new HttpTestClient(port);
            return client.send(client.request(MeApi.PASSWORD)
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            JsonMapper.builder().build().writeValueAsString(body)))
                    .build());
        }

        @Test
        @DisplayName(
                "suspended and admin in the body are ignored: the state does not change and the next request still passes")
        void suspensionAndAdminCannotBeSetThroughPasswordChange() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);

            HttpResponse<String> response = changePasswordWith(token, Map.of("suspended", true, "admin", true));

            assertThat(response.statusCode()).isEqualTo(204);
            assertThat(suspended(member.userId())).isFalse();
            assertThat(admin(member.userId())).isFalse();
            assertThat(me.getPreferences(token).statusCode()).isEqualTo(200);
            assertThat(auth.login(member.email(), NEW_PASSWORD).statusCode()).isEqualTo(200);
        }

        @Test
        @DisplayName("a suspended user sending suspended false stays 401, keeps the password and stays suspended")
        void suspendedUserCannotResumeThroughPasswordChange() {
            AdminTestUsers.TestUser member = users.createNonAdmin();
            String token = users.accessToken(member);
            new TestUserSuspension(new TransactionTemplate(transactionManager), userAccountService, revocationService)
                    .suspend(member.userId());
            String hashBefore = hash(member.userId());

            HttpResponse<String> response = changePasswordWith(token, Map.of("suspended", false));

            assertThat(response.statusCode()).isEqualTo(401);
            assertThat(HttpTestClient.json(response)).containsEntry("code", "AUTHENTICATION_REQUIRED");
            assertThat(suspended(member.userId())).isTrue();
            assertThat(hash(member.userId())).isEqualTo(hashBefore);
            assertThat(me.getPreferences(token).statusCode()).isEqualTo(401);
        }
    }
}
