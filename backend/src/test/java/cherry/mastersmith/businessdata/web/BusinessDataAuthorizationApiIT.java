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
package cherry.mastersmith.businessdata.web;

import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.SRC_API;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.TGT;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.ReferenceTables;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.PermissionValues;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 業務データの読み取りの API（定義・検索・詳細）と、参照先の検索とラベルの1件読みの API の認可の表（team.md の「権限ごとの操作の可否」
 * と他テーブル参照の必須のテスト (a)）。PostgreSQL のコンテナ。403 を確かめる利用者は、要る権限だけを欠き、ほかの権限は持つ。
 *
 * <p>段4（テストの見直し）で、同じ形のアプリ（対象DB の読み取りだけを設定）をそれぞれ起こしていた2つのクラスを、このクラスの組
 * （{@link Nested}）にまとめた。見本のスキーマを1つ作って2つの組の表を置き、アプリを組の間で使い回す（どちらの組も対象DB に書かない）。
 *
 * <ul>
 *   <li>{@link Reads}（もとの {@code BusinessDataAuthorizationApiIT}）: 業務データの読み取りの API 3本（BR1.4・BR11.1、AC1.1.5・
 *       AC3.1.4・AC3.1.5・AC3.5.1・AC3.5.2）。403 を確かめる利用者は、要るテーブルだけ NONE でほかのテーブルは READ の作業ロールを持つ。
 *   <li>{@link ReferenceReads}（もとの {@code ReferenceAuthorizationApiIT}）: 参照先の検索とラベルの1件読み（Intent
 *       261029-reference-lookup-cleanup の U1、Step 21、BR1.3・BR3.1・BR3.3・BR3.4・BR11.1）。403 を確かめる利用者は、スキーマを FULL に
 *       したうえで要る権限を1つだけ欠く（参照元のカラムが FULL でない・参照先の表が NONE・値のカラムが NONE・ラベルのカラムが NONE・一覧の
 *       列が NONE・使える検索の条件が残らない）。値のカラムがバイナリ・password の参照も 403。停止中の利用者は 401。
 * </ul>
 *
 * <p>作業ロールの切り替えと割り当ての変更が次の要求で効くことは、{@link Reads#switchesOnTheNextRequest()} で確かめる。参照先の検索と
 * ラベルの1件読みも、業務データの読み取りと同じく要求ごとに {@code TableAccessResolver#resolve} で権限の写し
 * （{@code EffectivePermissionResolver#snapshotFor}）を内部DB から取り直し、参照先の判定もその写しで行うため、もとの
 * {@code ReferenceAuthorizationApiIT#switchesOnTheNextRequest} は段4で消した（参照先の権限の欠けの 403 は {@link ReferenceReads} の表で
 * 確かめる）。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ContainerRuntimeCheck.class)
class BusinessDataAuthorizationApiIT {

    private final BusinessDataSampleSchema sample = new BusinessDataSampleSchema(DatabaseProduct.POSTGRESQL);

    private ReferenceTables tables;

    private BusinessDataTestApp app;

    @BeforeAll
    void start(@TempDir Path dir) {
        sample.start();
        tables = new ReferenceTables(sample);
        tables.createApi();
        app = BusinessDataTestApp.start(dir.resolve("main"), sample.target());
        app.installDsl(sample.model(tables.apiTables()));
    }

    @AfterAll
    void stop() {
        try {
            if (app != null) {
                app.close();
            }
        } finally {
            sample.stop();
        }
    }

    /** 401・403 の応答の {@code code} を確かめる（200 なら確かめない）。 */
    private static void assertStatus(HttpResponse<String> response, int status, String code) {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
        if (code != null) {
            assertThat(HttpTestClient.json(response)).containsEntry("code", code);
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reads")
    class Reads {

        /** API。 */
        enum Endpoint {
            DEFINITION,
            SEARCH,
            GET
        }

        /** 主体。 */
        enum Subject {
            ANONYMOUS,
            SUSPENDED,
            READ,
            FULL,
            ONLY_THIS_NONE
        }

        static Stream<Arguments> table() {
            Stream.Builder<Arguments> rows = Stream.builder();
            for (Endpoint endpoint : Endpoint.values()) {
                rows.add(Arguments.of(endpoint, Subject.ANONYMOUS, 401, "AUTHENTICATION_REQUIRED"));
                rows.add(Arguments.of(endpoint, Subject.SUSPENDED, 401, "AUTHENTICATION_REQUIRED"));
                rows.add(Arguments.of(endpoint, Subject.READ, 200, null));
                rows.add(Arguments.of(endpoint, Subject.FULL, 200, null));
                rows.add(Arguments.of(endpoint, Subject.ONLY_THIS_NONE, 403, "ACCESS_DENIED"));
            }
            return rows.build();
        }

        @ParameterizedTest(name = "{0} by {1} gives {2}")
        @MethodSource("table")
        @DisplayName("each API is 401 without login or when suspended, 403 without the table and 200 with it")
        void authorization(Endpoint endpoint, Subject subject, int status, String code) {
            MainPermission item = switch (subject) {
                case FULL -> MainPermission.FULL;
                case ONLY_THIS_NONE -> MainPermission.NONE;
                default -> MainPermission.READ;
            };
            Actor member = app.reader(sample.settings(item));
            if (subject == Subject.SUSPENDED) {
                app.roleActors().suspend(member.userId());
            }
            String token = subject == Subject.ANONYMOUS ? null : member.token();

            HttpResponse<String> response = send(endpoint, token);

            assertStatus(response, status, code);
            if (status == 403 && endpoint == Endpoint.GET) {
                assertThat(response.body()).doesNotContain(BusinessDataSampleSchema.SECRET_NAME);
            }
        }

        @Test
        @DisplayName("switching the work role and changing the assignment switch 403 and 200 on the very next request")
        void switchesOnTheNextRequest() {
            long readRole = app.role(sample.settings(MainPermission.READ));
            long noneRole = app.role(sample.settings(MainPermission.NONE));
            Actor member = app.reader(sample.settings(MainPermission.NONE));
            app.fixtures().assignUser(readRole, member.userId());
            app.fixtures().assignUser(noneRole, member.userId());

            app.fixtures().selectWorkRole(member.userId(), readRole);
            assertThat(send(Endpoint.SEARCH, member.token()).statusCode()).isEqualTo(200);
            app.fixtures().selectWorkRole(member.userId(), noneRole);
            assertThat(send(Endpoint.SEARCH, member.token()).statusCode()).isEqualTo(403);
            app.fixtures().selectWorkRole(member.userId(), readRole);
            assertThat(send(Endpoint.GET, member.token()).statusCode()).isEqualTo(200);

            JdbcTemplate jdbc = app.bean(JdbcTemplate.class);
            jdbc.update(
                    "DELETE FROM user_role_assignments WHERE user_id = ? AND role_id = ?", member.userId(), readRole);
            assertThat(send(Endpoint.GET, member.token()).statusCode())
                    .as("割り当てを外した直後")
                    .isEqualTo(403);
            app.fixtures().assignUser(readRole, member.userId());
            app.fixtures().selectWorkRole(member.userId(), readRole);
            assertThat(send(Endpoint.DEFINITION, member.token()).statusCode())
                    .as("割り当てた直後")
                    .isEqualTo(200);
        }

        @Test
        @SuppressWarnings("unchecked")
        @DisplayName("an authorized search returns the rows and an authorized detail returns the row")
        void authorizedContent() {
            Actor member = app.reader(sample.settings(MainPermission.READ));

            Map<String, Object> page = HttpTestClient.json(send(Endpoint.SEARCH, member.token()));
            Map<String, Object> detail = HttpTestClient.json(send(Endpoint.GET, member.token()));

            assertThat(page).containsEntry("total", 3);
            Map<String, Object> values = (Map<String, Object>) detail.get("values");
            assertThat(values)
                    .containsOnlyKeys("id", "name", "price", "tag")
                    .containsEntry("id", "1")
                    .containsEntry("name", BusinessDataSampleSchema.SECRET_NAME)
                    .containsEntry("price", "100.00")
                    .containsEntry("tag", null);
        }

        private HttpResponse<String> send(Endpoint endpoint, String token) {
            String table = BusinessDataSampleSchema.ITEM;
            return switch (endpoint) {
                case DEFINITION -> app.post(BusinessDataPaths.DEFINITION, token, sample.body(table));
                case SEARCH -> app.post(BusinessDataPaths.SEARCH, token, sample.body(table, "page", 1, "size", 20));
                case GET -> app.post(BusinessDataPaths.GET, token, sample.body(table, "key", Map.of("id", "1")));
            };
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reading reference targets")
    class ReferenceReads {

        /** 要求の種類。 */
        enum Mode {
            SEARCH,
            VALUE
        }

        /** 主体（要る権限のどれを欠くか）。 */
        enum Subject {
            ANONYMOUS,
            SUSPENDED,
            FULL,
            SOURCE_COLUMN_READ,
            TARGET_TABLE_NONE,
            VALUE_COLUMN_NONE,
            LABEL_COLUMN_NONE,
            LIST_COLUMN_NONE,
            NO_USABLE_SEARCH,
            BINARY_VALUE,
            PASSWORD_VALUE
        }

        static Stream<Arguments> table() {
            Stream.Builder<Arguments> rows = Stream.builder();
            for (Mode mode : Mode.values()) {
                for (Subject subject : Subject.values()) {
                    int status = switch (subject) {
                        case ANONYMOUS, SUSPENDED -> 401;
                        case FULL -> 200;
                        default -> 403;
                    };
                    String code = switch (status) {
                        case 401 -> "AUTHENTICATION_REQUIRED";
                        case 403 -> "ACCESS_DENIED";
                        default -> null;
                    };
                    rows.add(Arguments.of(mode, subject, status, code));
                }
            }
            return rows.build();
        }

        private Map<PermissionTarget, PermissionValues> settings(Subject subject) {
            String schema = sample.schema();
            PermissionValues none = new PermissionValues(MainPermission.NONE, null, null);
            Map<PermissionTarget, PermissionValues> overrides = switch (subject) {
                case SOURCE_COLUMN_READ ->
                    Map.of(
                            PermissionTarget.column(schema, SRC_API, "pick"),
                            new PermissionValues(MainPermission.READ, null, null),
                            PermissionTarget.column(schema, SRC_API, "pickbin"),
                            new PermissionValues(MainPermission.READ, null, null),
                            PermissionTarget.column(schema, SRC_API, "pickpw"),
                            new PermissionValues(MainPermission.READ, null, null));
                case TARGET_TABLE_NONE -> Map.of(PermissionTarget.table(schema, TGT), none);
                case VALUE_COLUMN_NONE -> Map.of(PermissionTarget.column(schema, TGT, "v"), none);
                case LABEL_COLUMN_NONE -> Map.of(PermissionTarget.column(schema, TGT, "l"), none);
                case LIST_COLUMN_NONE -> Map.of(PermissionTarget.column(schema, TGT, "x"), none);
                case NO_USABLE_SEARCH ->
                    Map.of(
                            PermissionTarget.column(schema, TGT, "s"),
                            none,
                            PermissionTarget.column(schema, TGT, "n"),
                            none);
                default -> Map.of();
            };
            return tables.apiSettings(overrides);
        }

        private HttpResponse<String> send(Mode mode, Subject subject, String token) {
            String column = switch (subject) {
                case BINARY_VALUE -> "pickbin";
                case PASSWORD_VALUE -> "pickpw";
                default -> "pick";
            };
            String searchColumn = column.equals("pick") ? "s" : "l";
            return mode == Mode.SEARCH
                    ? app.post(
                            BusinessDataPaths.REFERENCE_ROWS,
                            token,
                            sample.body(
                                    SRC_API,
                                    "column",
                                    column,
                                    "conditions",
                                    List.of(Map.of("column", searchColumn, "value", "S1")),
                                    "page",
                                    1))
                    : app.post(
                            BusinessDataPaths.REFERENCE_ROWS,
                            token,
                            sample.body(SRC_API, "column", column, "value", "V1"));
        }

        @ParameterizedTest(name = "{0} by {1} gives {2}")
        @MethodSource("table")
        @DisplayName(
                "the API is 401 without login or when suspended, 403 when exactly one permission is missing, 200 with all")
        void authorization(Mode mode, Subject subject, int status, String code) {
            Actor member = app.reader(settings(subject));
            if (subject == Subject.SUSPENDED) {
                app.roleActors().suspend(member.userId());
            }
            String token = subject == Subject.ANONYMOUS ? null : member.token();

            HttpResponse<String> response = send(mode, subject, token);

            assertStatus(response, status, code);
            if (status == 403) {
                assertThat(HttpTestClient.json(response)).doesNotContainKey("fieldErrors");
                assertThat(response.body()).doesNotContain(TGT + "\"").doesNotContain("L1");
            }
            if (status == 200) {
                assertThat(response.body()).contains("\"label\":\"L1\"");
            }
        }

        @Test
        @DisplayName("the definition reports NO_PERMISSION in a 200 for a user who lacks the target (AC1.3.1)")
        @SuppressWarnings("unchecked")
        void definitionStaysAt200() {
            Actor member = app.reader(settings(Subject.TARGET_TABLE_NONE));

            HttpResponse<String> response =
                    app.post(BusinessDataPaths.DEFINITION, member.token(), sample.body(SRC_API, "purpose", "CREATE"));

            assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
            List<Map<String, Object>> columns =
                    (List<Map<String, Object>>) HttpTestClient.json(response).get("detailColumns");
            assertThat(columns)
                    .filteredOn(c -> List.of("pick", "ref").contains(c.get("column")))
                    .allSatisfy(c -> assertThat((Map<String, Object>) c.get("reference"))
                            .containsEntry("status", "NO_PERMISSION"));
        }
    }
}
