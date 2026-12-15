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

import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.CELL_MARK;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.LABEL_MARK;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.SRC_API;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.TGT;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_MAIN;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.W_TGT;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.ReferenceTables;
import cherry.mastersmith.common.testsupport.SpanCollector;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * 業務データの API のトレースと指標に、行の値・主キーの値・参照の値・スキーマ名・テーブル名が残らないことの結合テスト（既存の
 * {@code NavigationQueryExposureIT} と同じ形）。PostgreSQL のコンテナ。終わったスパンの属性をテストだけの集め手（{@link SpanCollector}。
 * 外へ送る直前と同じ属性）で集め、{@code http.server.requests} のタグとあわせて、道が固定の道だけで、名前と値が無いことを確かめる。
 *
 * <p>段4（テストの見直し）で、見本のスキーマとアプリをそれぞれ起こしていた4つのクラスを、このクラスの組（{@link Nested}）にまとめた。
 * 見本のスキーマを1つ作って4つの組の表を置き、集め手を足して書き込みのアカウントも渡したアプリを1つ起こして組の間で使い回す（読み取りの
 * 組の要求は書き込みの接続を使わない）。スパンの集め手は JVM の中で1つのため、各組のテストは要求を送る前に集めたものを消す。指標の
 * タグはアプリの起動からのもの（ほかの組の要求のタグを含む）を見る。
 *
 * <ul>
 *   <li>{@link Reads}（もとの {@code BusinessDataTraceExposureIT}）: 読み取りの3本の道（BR10.4、NFR4.2、observability-design.md）
 *   <li>{@link Writes}（もとの {@code BusinessDataWriteTraceExposureIT}）: 書き込みの2本の道（Intent 261016-business-data-views の U2、
 *       計画の Step 23、BR12.3、NFR4.2）
 *   <li>{@link ReferenceReads}（もとの {@code ReferenceTraceExposureIT}）: 参照先の検索とラベルの1件読み（Intent
 *       261029-reference-lookup-cleanup の U1、Step 21、BR10.3、NFR1.5、observability-design.md 3節）
 *   <li>{@link ReferenceWrites}（もとの {@code ReferenceWriteTraceExposureIT}）: 保存前の参照の確かめ（Intent
 *       261029-reference-lookup-cleanup の U2、計画の Step 10、NFR1.30）
 * </ul>
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ContainerRuntimeCheck.class)
class BusinessDataTraceExposureIT {

    private final BusinessDataSampleSchema sample = new BusinessDataSampleSchema(DatabaseProduct.POSTGRESQL);

    private ReferenceTables tables;

    private BusinessDataTestApp app;

    @BeforeAll
    void start(@TempDir Path dir) {
        sample.start();
        tables = new ReferenceTables(sample);
        tables.createApi();
        tables.createWrite();
        sample.addObjects(
                "INSERT INTO %s" + W_TGT + " (id, v, l) VALUES (91, '" + ReferenceWrites.TARGET_MARK + "', 't')");
        app = BusinessDataTestApp.start(
                dir.resolve("main"), sample.target(), sample.writer(), new Class<?>[] {SpanCollector.class});
        List<DslTable> extra = new ArrayList<>(List.of(tables.apiTables()));
        extra.addAll(List.of(tables.writeTables()));
        app.installDsl(sample.model(extra.toArray(DslTable[]::new)));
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

    /** {@code http.server.requests} のタグ（{@code キー=値}）を、アプリの起動からのものすべてで返す。 */
    private List<String> metricTags() {
        return app.bean(MeterRegistry.class).find("http.server.requests").meters().stream()
                .map(Meter::getId)
                .flatMap(id -> id.getTags().stream())
                .map(tag -> tag.getKey() + "=" + tag.getValue())
                .toList();
    }

    /** 集めた属性のうち、道（{@code http.route}・{@code uri}）で {@code fragment} を含むものを返す。 */
    private static List<String> uris(List<String> attributes, String fragment) {
        return attributes.stream()
                .filter(attribute -> attribute.startsWith("http.route=") || attribute.startsWith("uri="))
                .filter(attribute -> attribute.contains(fragment))
                .distinct()
                .toList();
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reads")
    class Reads {

        /** 検索の値の目印。 */
        private static final String SEARCH_MARK = "zz-trace-search-3c9d";

        /** 主キーの値の目印。 */
        private static final String KEY_MARK = "87654329";

        private Actor member;

        @BeforeAll
        void member() {
            member = app.reader(sample.settings(MainPermission.READ));
        }

        @Test
        @DisplayName("span attributes and metric tags carry only the three fixed paths and no name or value")
        void noNamesOrValuesInTraces() {
            SpanCollector.clear();

            HttpResponse<String> definition =
                    app.post(BusinessDataPaths.DEFINITION, member.token(), sample.body(BusinessDataSampleSchema.ITEM));
            HttpResponse<String> search = app.post(
                    BusinessDataPaths.SEARCH,
                    member.token(),
                    sample.body(
                            BusinessDataSampleSchema.ITEM,
                            "conditions",
                            List.of(Map.of("column", "name", "value", SEARCH_MARK))));
            HttpResponse<String> detail = app.post(
                    BusinessDataPaths.GET,
                    member.token(),
                    sample.body(BusinessDataSampleSchema.ITEM, "key", Map.of("id", "1")));
            HttpResponse<String> missing = app.post(
                    BusinessDataPaths.GET,
                    member.token(),
                    sample.body(BusinessDataSampleSchema.ITEM, "key", Map.of("id", KEY_MARK)));

            assertThat(List.of(definition, search, detail, missing))
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(200, 200, 200, 404);
            List<String> marks = List.of(
                    SEARCH_MARK, KEY_MARK, BusinessDataSampleSchema.SECRET_NAME, sample.schema(), sample.reader());
            List<String> attributes = SpanCollector.attributes();
            assertThat(SpanCollector.names()).as("スパンが集まっている（集め手が働いている）").isNotEmpty();
            assertThat(attributes).allSatisfy(attribute -> assertThat(attribute).doesNotContain(marks));
            assertThat(uris(attributes, "/api/tables"))
                    .allSatisfy(uri -> assertThat(List.of(
                                    "=" + BusinessDataPaths.DEFINITION,
                                    "=" + BusinessDataPaths.SEARCH,
                                    "=" + BusinessDataPaths.GET))
                            .anyMatch(uri::endsWith));
            List<String> tags = metricTags();
            assertThat(tags).contains("uri=" + BusinessDataPaths.SEARCH, "uri=" + BusinessDataPaths.GET);
            assertThat(tags).allSatisfy(tag -> assertThat(tag).doesNotContain(marks));
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("writes")
    class Writes {

        /** 値の目印。 */
        private static final String VALUE_MARK = "zz-trace-value-6a1b";

        /** 主キーの値の目印。 */
        private static final String KEY_MARK = "86420975";

        private Actor member;

        @BeforeAll
        void member() {
            member = app.reader(sample.writeSettings());
        }

        private Map<String, Object> body() {
            Map<String, Object> body = sample.body(BusinessDataSampleSchema.ITEM);
            body.put("definitionId", app.definitionId(member.token(), sample.schema(), BusinessDataSampleSchema.ITEM));
            return body;
        }

        @Test
        @DisplayName("span attributes and metric tags carry only the fixed write paths and no name, key or value")
        void noNamesOrValuesInTraces() {
            SpanCollector.clear();

            Map<String, Object> create = body();
            create.put("values", Map.of("id", KEY_MARK, "name", VALUE_MARK));
            HttpResponse<String> created = app.post(BusinessDataPaths.ROWS, member.token(), create);
            Map<String, Object> update = body();
            update.put("key", Map.of("id", KEY_MARK));
            update.put("values", Map.of("name", VALUE_MARK + "-u"));
            HttpResponse<String> updated = app.patch(BusinessDataPaths.ROWS, member.token(), update);
            HttpResponse<String> duplicate = app.post(BusinessDataPaths.ROWS, member.token(), create);
            Map<String, Object> delete = body();
            delete.put("key", Map.of("id", KEY_MARK));
            HttpResponse<String> deleted = app.post(BusinessDataPaths.DELETE, member.token(), delete);

            assertThat(List.of(created, updated, duplicate, deleted))
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(201, 200, 409, 200);
            List<String> marks = List.of(
                    VALUE_MARK, KEY_MARK, sample.schema(), sample.writer().user());
            List<String> attributes = SpanCollector.attributes();
            assertThat(SpanCollector.names()).as("スパンが集まっている（集め手が働いている）").isNotEmpty();
            assertThat(attributes).allSatisfy(attribute -> assertThat(attribute).doesNotContain(marks));
            List<String> uris = uris(attributes, "/api/tables/rows");
            assertThat(uris).isNotEmpty();
            assertThat(uris)
                    .allSatisfy(uri -> assertThat(List.of("=" + BusinessDataPaths.ROWS, "=" + BusinessDataPaths.DELETE))
                            .anyMatch(uri::endsWith));
            List<String> tags = metricTags();
            assertThat(tags).contains("uri=" + BusinessDataPaths.ROWS, "uri=" + BusinessDataPaths.DELETE);
            assertThat(tags).allSatisfy(tag -> assertThat(tag).doesNotContain(marks));
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reading reference targets")
    class ReferenceReads {

        private Actor member;

        @BeforeAll
        void member() {
            member = app.reader(tables.apiSettings(Map.of()));
        }

        @Test
        @DisplayName("span attributes and metric tags carry only the fixed path and no value, label or name")
        void noValuesInTraces() {
            SpanCollector.clear();

            HttpResponse<String> search = app.post(
                    BusinessDataPaths.REFERENCE_ROWS,
                    member.token(),
                    sample.body(
                            SRC_API,
                            "column",
                            "pick",
                            "conditions",
                            List.of(Map.of("column", "s", "value", ReferenceTables.SEARCH_MARK)),
                            "page",
                            1));
            HttpResponse<String> label = app.post(
                    BusinessDataPaths.REFERENCE_ROWS,
                    member.token(),
                    sample.body(SRC_API, "column", "ref", "value", ReferenceTables.VALUE_MARK));
            HttpResponse<String> missing = app.post(
                    BusinessDataPaths.REFERENCE_ROWS,
                    member.token(),
                    sample.body(SRC_API, "column", "ref", "value", ReferenceTables.VALUE_MARK + "-missing"));

            assertThat(List.of(search, label, missing))
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(200, 200, 403);
            assertThat(search.body()).contains(LABEL_MARK, CELL_MARK);
            List<String> marks = List.of(
                    ReferenceTables.VALUE_MARK,
                    LABEL_MARK,
                    CELL_MARK,
                    ReferenceTables.SEARCH_MARK,
                    TGT + "\"",
                    sample.schema(),
                    sample.reader(),
                    SRC_API);
            List<String> attributes = SpanCollector.attributes();
            assertThat(SpanCollector.names()).as("スパンが集まっている（集め手が働いている）").isNotEmpty();
            assertThat(attributes).allSatisfy(attribute -> assertThat(attribute).doesNotContain(marks));
            assertThat(uris(attributes, "/api/tables"))
                    .isNotEmpty()
                    .allSatisfy(uri -> assertThat(uri).endsWith("=" + BusinessDataPaths.REFERENCE_ROWS));
            List<String> tags = metricTags();
            assertThat(tags).contains("uri=" + BusinessDataPaths.REFERENCE_ROWS);
            assertThat(tags).allSatisfy(tag -> assertThat(tag).doesNotContain(marks));
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("checking references before saving")
    class ReferenceWrites {

        /** 参照先の行の値の目印。 */
        static final String TARGET_MARK = "zz-reft-target-5c02";

        /** 本文の参照の値の目印（参照先に無い）。 */
        private static final String BODY_MARK = "zz-reft-body-91e7";

        private Actor member;

        @BeforeAll
        void member() {
            member = app.reader(tables.writeSettings(Map.of()));
        }

        private Map<String, Object> body() {
            Map<String, Object> body = sample.body(WS_MAIN);
            body.put("definitionId", app.definitionId(member.token(), sample.schema(), WS_MAIN));
            return body;
        }

        @Test
        @DisplayName("span attributes carry only the fixed write path and no reference value or schema name")
        void noValuesInTraces() {
            SpanCollector.clear();

            Map<String, Object> create = body();
            create.put("values", Map.of("id", "7001", "ref", TARGET_MARK));
            HttpResponse<String> created = app.post(BusinessDataPaths.ROWS, member.token(), create);
            Map<String, Object> rejected = body();
            rejected.put("values", Map.of("id", "7002", "ref", BODY_MARK));
            HttpResponse<String> refused = app.post(BusinessDataPaths.ROWS, member.token(), rejected);
            Map<String, Object> update = body();
            update.put("key", Map.of("id", "7001"));
            update.put("values", Map.of("ref", BODY_MARK));
            HttpResponse<String> updated = app.patch(BusinessDataPaths.ROWS, member.token(), update);

            assertThat(List.of(created, refused, updated))
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(201, 409, 409);
            List<String> marks = List.of(
                    TARGET_MARK, BODY_MARK, sample.schema(), sample.writer().user());
            List<String> attributes = SpanCollector.attributes();
            assertThat(SpanCollector.names()).as("スパンが集まっている").isNotEmpty();
            assertThat(attributes).allSatisfy(attribute -> assertThat(attribute).doesNotContain(marks));
            assertThat(uris(attributes, "/api/tables/rows"))
                    .isNotEmpty()
                    .allSatisfy(uri -> assertThat(uri).endsWith("=" + BusinessDataPaths.ROWS));
        }
    }
}
