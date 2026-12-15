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

import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.column;
import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.table;
import static cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema.ITEM;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_MAIN;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.W_TGT;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.BusinessDataWriteTables;
import cherry.mastersmith.businessdata.testsupport.CountingDataSource;
import cherry.mastersmith.businessdata.testsupport.CountingDataSourceConfig;
import cherry.mastersmith.businessdata.testsupport.ReferenceTables;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.dsl.domain.DslModel;
import cherry.mastersmith.dsl.domain.DslSchema;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.PermissionValues;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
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
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 業務データの書き込みの API（作成・更新・削除）と、保存前の参照の確かめの認可の結合テスト（team.md の「権限ごとの操作の可否」
 * 「IDOR と一括代入」と他テーブル参照の必須のテスト (a)(g) の書き込み側）。PostgreSQL のコンテナ。403 を確かめる利用者は、その操作に
 * 要る権限だけを欠き、ほかの権限は持つ。
 *
 * <p>段4（テストの見直し）で、同じ形のアプリ（対象DB の読み取りと書き込みのアカウントを設定）をそれぞれ起こしていた2つのクラスを、この
 * クラスの組（{@link Nested}）にまとめた。見本のスキーマを1つ作って2つの組の表を置き、書き込みの接続を数える部品
 * （{@link CountingDataSourceConfig}）を足したアプリを組の間で使い回す（{@link ReferenceWrites} は数を使わない）。2つの組は別の表に
 * 書く（{@link Writes} は {@code item} と主キーの無い表、{@link ReferenceWrites} は {@code ws_main}）。
 *
 * <ul>
 *   <li>{@link Writes}（もとの {@code BusinessDataWriteAuthorizationApiIT}）: 書き込みの API 3本の認可の表と、判定の順・IDOR・一括代入
 *       （Intent 261016-business-data-views の U2、計画の Step 19、BR1.1〜BR1.7、AC3.1.1〜AC3.1.4・AC3.1.6・AC3.1.9・AC3.1.10・AC3.5.1・
 *       AC3.5.2）。拒んだ要求で状態が変わらないことは、アプリとは別の接続（管理者）で数え、対象DB に文が出ないことは、書き込みの接続を
 *       借りた回数（{@link CountingDataSource}）が 0 であることで確かめる。
 *   <li>{@link ReferenceWrites}（もとの {@code ReferenceWriteAuthorizationApiIT}）: 保存前の参照の確かめ（Intent
 *       261029-reference-lookup-cleanup の U2、計画の Step 10、AC3.1.3・AC3.1.4・AC3.2.3）。参照元は FULL で、参照先の要る権限だけを欠く
 *       利用者の作成・更新が 409 で状態が変わらないこと、既存の 401・403 が ⑩ より先であることを確かめる。
 * </ul>
 *
 * <p>作業ロールの切り替えと割り当ての変更が次の要求で効くことは、{@link Writes#switchesOnTheNextRequest()} で確かめる。保存前の参照の
 * 確かめ（⑩）も、書き込みの判定と同じ要求の中で {@code TableAccessResolver#resolve} が内部DB から取り直した権限の写し
 * （{@code EffectivePermissionResolver#snapshotFor}）で参照先を判定するため、もとの
 * {@code ReferenceWriteAuthorizationApiIT#switchesOnTheNextRequest} は段4で消した（参照先の権限の欠けの 409 は
 * {@link ReferenceWrites#lackingTargetPermissionIs409} で、権限を持つ利用者の 201 は {@link ReferenceWrites#permittedUserSaves()} で
 * 確かめる）。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ContainerRuntimeCheck.class)
@SuppressWarnings("unchecked")
class BusinessDataWriteAuthorizationApiIT {

    /** 主キーの無いテーブル（{@link Writes} の ⑥ の確かめ）。 */
    private static final String NO_KEY = "nokey";

    private final BusinessDataSampleSchema sample = new BusinessDataSampleSchema(DatabaseProduct.POSTGRESQL);

    private ReferenceTables tables;

    private DslModel model;

    private BusinessDataTestApp app;

    @BeforeAll
    void start(@TempDir Path dir) {
        sample.start();
        sample.addObjects("CREATE TABLE %s" + NO_KEY + " (txt VARCHAR(20) NULL)");
        tables = new ReferenceTables(sample);
        tables.createWrite();
        app = BusinessDataTestApp.start(
                dir.resolve("main"), sample.target(), sample.writer(), new Class<?>[] {CountingDataSourceConfig.class});
        List<DslTable> extra = new ArrayList<>();
        extra.add(table(NO_KEY, false, List.of(), column("txt").build()));
        extra.addAll(List.of(tables.writeTables()));
        model = sample.model(extra.toArray(DslTable[]::new));
        app.installDsl(model);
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

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("writes")
    class Writes {

        private final AtomicInteger nextId = new AtomicInteger(100);

        private CountingDataSource writes;

        @BeforeAll
        void counter() {
            writes = app.bean("targetWriteDataSource", CountingDataSource.class);
        }

        /** API。 */
        enum Endpoint {
            CREATE,
            UPDATE,
            DELETE
        }

        /** 主体。 */
        enum Subject {
            ANONYMOUS,
            SUSPENDED,
            LACKING,
            HOLDING
        }

        static Stream<Arguments> cases() {
            Stream.Builder<Arguments> rows = Stream.builder();
            for (Endpoint endpoint : Endpoint.values()) {
                rows.add(Arguments.of(endpoint, Subject.ANONYMOUS, 401, "AUTHENTICATION_REQUIRED"));
                rows.add(Arguments.of(endpoint, Subject.SUSPENDED, 401, "AUTHENTICATION_REQUIRED"));
                rows.add(Arguments.of(endpoint, Subject.LACKING, 403, "ACCESS_DENIED"));
                rows.add(Arguments.of(endpoint, Subject.HOLDING, endpoint == Endpoint.CREATE ? 201 : 200, null));
            }
            return rows.build();
        }

        /** {@code item} の権限を決めた設定（スキーマは READ）。 */
        private Map<PermissionTarget, PermissionValues> settings(MainPermission main, boolean create, boolean delete) {
            Map<PermissionTarget, PermissionValues> settings = new LinkedHashMap<>();
            settings.put(
                    PermissionTarget.schema(sample.schema()), new PermissionValues(MainPermission.READ, false, false));
            settings.put(PermissionTarget.table(sample.schema(), ITEM), new PermissionValues(main, create, delete));
            return settings;
        }

        /** その操作に要る権限だけを欠く設定（ほかの補助権限と読み取りは持つ）。 */
        private Map<PermissionTarget, PermissionValues> lacking(Endpoint endpoint) {
            return switch (endpoint) {
                case CREATE -> settings(MainPermission.FULL, false, true);
                case UPDATE -> settings(MainPermission.READ, true, true);
                case DELETE -> settings(MainPermission.FULL, true, false);
            };
        }

        private String insertRow() {
            String id = Integer.toString(nextId.getAndIncrement());
            sample.database()
                    .execute("INSERT INTO " + sample.database().q(sample.schema()) + "." + ITEM + " (id, name) VALUES ("
                            + id + ", '認可')");
            return id;
        }

        private Map<String, Object> body(Actor member, String table) {
            Map<String, Object> body = sample.body(table);
            body.put("definitionId", member == null ? Map.of("dslHash", "x") : definitionOf(member));
            return body;
        }

        private Map<String, Object> definitionOf(Actor member) {
            return app.definitionId(member.token(), sample.schema(), ITEM);
        }

        private HttpResponse<String> send(
                Endpoint endpoint, String token, Map<String, Object> definitionId, String id) {
            Map<String, Object> body = sample.body(ITEM);
            body.put("definitionId", definitionId);
            return switch (endpoint) {
                case CREATE -> {
                    body.put("values", Map.of("id", id, "name", "作成"));
                    yield app.post(BusinessDataPaths.ROWS, token, body);
                }
                case UPDATE -> {
                    body.put("key", Map.of("id", id));
                    body.put("values", Map.of("name", "更新"));
                    yield app.patch(BusinessDataPaths.ROWS, token, body);
                }
                case DELETE -> {
                    body.put("key", Map.of("id", id));
                    yield app.post(BusinessDataPaths.DELETE, token, body);
                }
            };
        }

        private long rows(String where) {
            return sample.count(ITEM, where);
        }

        @ParameterizedTest(name = "{0} by {1} gives {2}")
        @MethodSource("cases")
        @DisplayName(
                "each write API is 401 without login or when suspended, 403 without its permission and 2xx with it")
        void authorization(Endpoint endpoint, Subject subject, int status, String code) {
            Actor member = app.reader(subject == Subject.LACKING ? lacking(endpoint) : sample.writeSettings());
            Map<String, Object> definitionId = definitionOf(member);
            if (subject == Subject.SUSPENDED) {
                app.roleActors().suspend(member.userId());
            }
            String token = subject == Subject.ANONYMOUS ? null : member.token();
            String id = endpoint == Endpoint.CREATE ? Integer.toString(nextId.getAndIncrement()) : insertRow();
            writes.reset();

            HttpResponse<String> response = send(endpoint, token, definitionId, id);

            assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
            if (code != null) {
                assertThat(HttpTestClient.json(response)).containsEntry("code", code);
                assertThat(writes.borrows()).as("拒んだ要求は書き込みの接続を借りない").isZero();
            }
            long expected = switch (endpoint) {
                case CREATE -> status == 201 ? 1 : 0;
                case UPDATE -> status == 200 ? 1 : 0;
                case DELETE -> status == 200 ? 0 : 1;
            };
            String where = endpoint == Endpoint.UPDATE ? "id = " + id + " AND name = '更新'" : "id = " + id;
            assertThat(rows(where)).as("別の接続で読み直す").isEqualTo(expected);
        }

        @Test
        @DisplayName("switching the work role and changing the assignment switch 403 and 2xx on the very next request")
        void switchesOnTheNextRequest() {
            long writeRole = app.role(sample.writeSettings());
            long readRole = app.role(settings(MainPermission.READ, false, false));
            Actor member = app.reader(settings(MainPermission.READ, false, false));
            app.fixtures().assignUser(writeRole, member.userId());
            app.fixtures().assignUser(readRole, member.userId());

            app.fixtures().selectWorkRole(member.userId(), writeRole);
            Map<String, Object> writeDefinition = definitionOf(member);
            assertThat(send(Endpoint.UPDATE, member.token(), writeDefinition, insertRow())
                            .statusCode())
                    .isEqualTo(200);
            app.fixtures().selectWorkRole(member.userId(), readRole);
            assertThat(send(Endpoint.UPDATE, member.token(), definitionOf(member), insertRow())
                            .statusCode())
                    .as("作業ロールを切り替えた直後")
                    .isEqualTo(403);
            app.fixtures().selectWorkRole(member.userId(), writeRole);
            assertThat(send(Endpoint.DELETE, member.token(), writeDefinition, insertRow())
                            .statusCode())
                    .isEqualTo(200);

            JdbcTemplate jdbc = app.bean(JdbcTemplate.class);
            jdbc.update(
                    "DELETE FROM user_role_assignments WHERE user_id = ? AND role_id = ?", member.userId(), writeRole);
            // 作業ロールが変わるため、前の定義の識別は ⑤ で 409 になる。読み直した定義の識別で、⑦ の 403 を確かめる。
            assertThat(send(
                                    Endpoint.CREATE,
                                    member.token(),
                                    writeDefinition,
                                    Integer.toString(nextId.getAndIncrement()))
                            .statusCode())
                    .as("割り当てを外した直後（前の定義の識別）")
                    .isEqualTo(409);
            assertThat(send(
                                    Endpoint.CREATE,
                                    member.token(),
                                    definitionOf(member),
                                    Integer.toString(nextId.getAndIncrement()))
                            .statusCode())
                    .as("割り当てを外した直後")
                    .isEqualTo(403);
            app.fixtures().assignUser(writeRole, member.userId());
            app.fixtures().selectWorkRole(member.userId(), writeRole);
            assertThat(send(
                                    Endpoint.CREATE,
                                    member.token(),
                                    writeDefinition,
                                    Integer.toString(nextId.getAndIncrement()))
                            .statusCode())
                    .as("割り当てた直後")
                    .isEqualTo(201);
        }

        @Test
        @DisplayName(
                "the order of checks: NONE is 403 before a missing row, the key rule is 409 before 403, old is 409")
        void orderOfChecks() {
            Actor none = app.reader(settings(MainPermission.NONE, true, true));
            Actor reader = app.reader(settings(MainPermission.READ, false, false));
            Actor writer = app.reader(sample.writeSettings());
            writes.reset();

            HttpResponse<String> noneMissing = send(Endpoint.UPDATE, none.token(), Map.of("dslHash", "x"), "99999");
            Map<String, Object> noKeyBody = body(reader, NO_KEY);
            noKeyBody.put("key", Map.of("txt", "a"));
            noKeyBody.put("values", Map.of("txt", "b"));
            HttpResponse<String> structural = app.patch(BusinessDataPaths.ROWS, reader.token(), noKeyBody);
            Map<String, Object> stale = new LinkedHashMap<>(definitionOf(writer));
            stale.put("dslHash", "f".repeat(64));
            String staleId = insertRow();
            HttpResponse<String> old = send(Endpoint.UPDATE, writer.token(), stale, staleId);
            Map<String, Object> otherRole = new LinkedHashMap<>(definitionOf(writer));
            otherRole.put("workRoleId", 999_999L);
            HttpResponse<String> swappedRole = send(Endpoint.DELETE, writer.token(), otherRole, insertRow());
            HttpResponse<String> missingDefinition = send(Endpoint.CREATE, writer.token(), null, "77777");

            assertProblem(noneMissing, 403, "ACCESS_DENIED");
            assertProblem(structural, 409, "BUSINESS_ROW_OPERATION_NOT_ALLOWED");
            assertProblem(old, 409, "BUSINESS_DEFINITION_CHANGED");
            assertProblem(swappedRole, 409, "BUSINESS_DEFINITION_CHANGED");
            assertProblem(missingDefinition, 409, "BUSINESS_DEFINITION_CHANGED");
            assertThat(writes.borrows()).as("どれも対象DB に触れない").isZero();
            assertThat(rows("id = 77777")).isZero();
            assertThat(rows("id = " + staleId + " AND name = '更新'"))
                    .as("古い定義の更新は反映されない")
                    .isZero();
        }

        @Test
        @DisplayName("unknown schemas and tables are 404, unwritable columns are 400 NOT_ALLOWED and nothing changes")
        void idorAndMassAssignment() {
            Actor writer = app.reader(sample.writeSettings());
            Map<String, Object> definitionId = definitionOf(writer);
            String id = insertRow();
            writes.reset();

            Map<String, Object> otherSchema = new LinkedHashMap<>(body(writer, ITEM));
            otherSchema.put("schema", "public");
            otherSchema.put("values", Map.of("id", "88888", "name", "x"));
            Map<String, Object> otherTable = new LinkedHashMap<>(body(writer, ITEM));
            otherTable.put("table", "users");
            otherTable.put("values", Map.of("id", "88888", "name", "x"));
            Map<String, Object> keyChange = sample.body(ITEM);
            keyChange.put("definitionId", definitionId);
            keyChange.put("key", Map.of("id", id));
            keyChange.put("values", Map.of("id", "88888", "name", "書き換え"));
            Map<String, Object> unknownColumn = sample.body(ITEM);
            unknownColumn.put("definitionId", definitionId);
            unknownColumn.put("key", Map.of("id", id));
            unknownColumn.put("values", Map.of("name", "書き換え", "owner_id", "1"));

            assertProblem(
                    app.post(BusinessDataPaths.ROWS, writer.token(), otherSchema), 404, "BUSINESS_TABLE_NOT_FOUND");
            assertProblem(
                    app.post(BusinessDataPaths.ROWS, writer.token(), otherTable), 404, "BUSINESS_TABLE_NOT_FOUND");
            Map<String, Object> keyProblem = assertProblem(
                    app.patch(BusinessDataPaths.ROWS, writer.token(), keyChange), 400, "VALIDATION_FAILED");
            Map<String, Object> columnProblem = assertProblem(
                    app.patch(BusinessDataPaths.ROWS, writer.token(), unknownColumn), 400, "VALIDATION_FAILED");
            assertThat((List<Map<String, Object>>) keyProblem.get("fieldErrors"))
                    .containsExactly(Map.of("field", "id", "reason", "NOT_ALLOWED"));
            assertThat((List<Map<String, Object>>) columnProblem.get("fieldErrors"))
                    .containsExactly(Map.of("field", "", "reason", "NOT_ALLOWED"));
            assertThat(writes.borrows()).as("対象DB に文を出さない").isZero();
            assertThat(rows("id = 88888")).isZero();
            assertThat(rows("id = " + id + " AND name = '認可'")).as("状態は変わらない").isEqualTo(1);

            assertProblem(send(Endpoint.DELETE, writer.token(), definitionId, "424242"), 404, "BUSINESS_ROW_NOT_FOUND");
            assertProblem(send(Endpoint.UPDATE, writer.token(), definitionId, "424242"), 404, "BUSINESS_ROW_NOT_FOUND");
            assertThat(rows("id = 424242")).isZero();
        }

        private static Map<String, Object> assertProblem(HttpResponse<String> response, int status, String code) {
            assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
            Map<String, Object> json = HttpTestClient.json(response);
            assertThat(json).containsEntry("code", code);
            return json;
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("checking references before saving")
    class ReferenceWrites {

        /** 参照先について欠く権限。 */
        enum Lack {
            /** 参照先の表が NONE。 */
            TARGET_TABLE_NONE,
            /** 参照先の値のカラムが NONE。 */
            VALUE_COLUMN_NONE
        }

        private final AtomicInteger ids = new AtomicInteger(2_000);

        private Map<PermissionTarget, PermissionValues> settings(Lack lack) {
            Map<PermissionTarget, PermissionValues> overrides = new LinkedHashMap<>();
            if (lack == Lack.TARGET_TABLE_NONE) {
                overrides.put(
                        PermissionTarget.table(sample.schema(), W_TGT),
                        new PermissionValues(MainPermission.NONE, null, null));
            } else if (lack == Lack.VALUE_COLUMN_NONE) {
                overrides.put(
                        PermissionTarget.column(sample.schema(), W_TGT, "v"),
                        new PermissionValues(MainPermission.NONE, null, null));
            }
            return tables.writeSettings(overrides);
        }

        private HttpResponse<String> create(Actor actor, Map<String, String> values) {
            Map<String, Object> body = sample.body(WS_MAIN);
            if (actor != null) {
                body.put("definitionId", app.definitionId(actor.token(), sample.schema(), WS_MAIN));
            } else {
                body.put("definitionId", Map.of("dslHash", "x", "workRoleId", 1));
            }
            body.put("values", values);
            return app.post(BusinessDataPaths.ROWS, actor == null ? null : actor.token(), body);
        }

        private HttpResponse<String> update(Actor actor, int id, Map<String, String> values) {
            Map<String, Object> body = sample.body(WS_MAIN);
            body.put("definitionId", app.definitionId(actor.token(), sample.schema(), WS_MAIN));
            body.put("key", Map.of("id", Integer.toString(id)));
            body.put("values", values);
            return app.patch(BusinessDataPaths.ROWS, actor.token(), body);
        }

        private static void rejected(HttpResponse<String> response) {
            assertThat(response.statusCode()).as(response.body()).isEqualTo(409);
            Map<String, Object> json = HttpTestClient.json(response);
            assertThat(json).containsEntry("code", "BUSINESS_REFERENCE_NOT_FOUND");
            assertThat((List<Map<String, Object>>) json.get("fieldErrors"))
                    .containsExactly(Map.of("field", "ref", "reason", "REFERENCE_NOT_FOUND"));
        }

        private Map<String, String> row(int id) {
            return BusinessDataWriteTables.query(
                            sample.database(),
                            "SELECT * FROM " + sample.database().q(sample.schema()) + "." + WS_MAIN + " WHERE id = "
                                    + id)
                    .getFirst();
        }

        private int insertBase(String ref) {
            int id = ids.incrementAndGet();
            sample.addObjects("INSERT INTO %s" + WS_MAIN + " (id, name, ref) VALUES (" + id + ", '前', '" + ref + "')");
            return id;
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(Lack.class)
        @DisplayName(
                "a user who lacks only the target permission gets 409 for create and changed update, nothing changes")
        void lackingTargetPermissionIs409(Lack lack) {
            Actor actor = app.reader(settings(lack));
            int id = ids.incrementAndGet();

            rejected(create(actor, Map.of("id", Integer.toString(id), "ref", "V1")));
            assertThat(sample.count(WS_MAIN, "id = " + id)).isZero();

            int base = insertBase("V2");
            rejected(update(actor, base, Map.of("ref", "V1", "name", "後")));
            assertThat(row(base)).containsEntry("ref", "V2").containsEntry("name", "前");

            HttpResponse<String> unchanged = update(actor, base, Map.of("ref", "V2", "name", "後"));
            assertThat(unchanged.statusCode()).as("値の変わらない参照は確かめない（AC3.2.3）").isEqualTo(200);
        }

        @Test
        @DisplayName("a user with the target permission saves the same request")
        void permittedUserSaves() {
            Actor actor = app.reader(tables.writeSettings(Map.of()));
            int id = ids.incrementAndGet();

            HttpResponse<String> response = create(actor, Map.of("id", Integer.toString(id), "ref", "V1"));

            assertThat(response.statusCode()).as(response.body()).isEqualTo(201);
        }

        @Test
        @DisplayName("a target removed from the DSL is answered like an unreadable one")
        void targetRemovedFromTheDsl() {
            Actor actor = app.reader(tables.writeSettings(Map.of()));
            DslSchema schema = model.schemas().getFirst();
            Map<String, DslTable> withoutTarget = new LinkedHashMap<>(schema.tables());
            withoutTarget.remove(W_TGT);
            app.installDsl(new DslModel(
                    model.dslHash(),
                    model.formatVersion(),
                    List.of(new DslSchema(schema.name(), schema.label(), withoutTarget)),
                    model.menus()));
            try {
                rejected(create(actor, Map.of("id", Integer.toString(ids.incrementAndGet()), "ref", "V1")));
            } finally {
                app.installDsl(model);
            }
        }

        @Test
        @DisplayName("401 without a token and 403 without the CREATE permission come before the reference step")
        void existingOrderIsKept() {
            assertThat(create(null, Map.of("id", "1", "ref", "V9")).statusCode())
                    .isEqualTo(401);
            Map<PermissionTarget, PermissionValues> noCreate = new LinkedHashMap<>();
            noCreate.put(
                    PermissionTarget.schema(sample.schema()), new PermissionValues(MainPermission.FULL, false, false));
            Actor actor = app.reader(noCreate);

            HttpResponse<String> response = create(actor, Map.of("id", "1", "ref", "V9"));

            assertThat(response.statusCode()).as(response.body()).isEqualTo(403);
        }
    }
}
