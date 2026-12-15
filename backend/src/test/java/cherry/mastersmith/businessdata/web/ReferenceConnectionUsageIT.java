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
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.businessdata.domain.ReferenceCheckResult;
import cherry.mastersmith.businessdata.domain.ReferenceCountState;
import cherry.mastersmith.businessdata.domain.ReferenceValue;
import cherry.mastersmith.businessdata.domain.TableQuery;
import cherry.mastersmith.businessdata.service.ReferenceLookup;
import cherry.mastersmith.businessdata.service.TableAccessResolution;
import cherry.mastersmith.businessdata.service.TableAccessResolver;
import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp.Target;
import cherry.mastersmith.businessdata.testsupport.CountingDataSource;
import cherry.mastersmith.businessdata.testsupport.CountingDataSourceConfig;
import cherry.mastersmith.businessdata.testsupport.StatementLog;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.dsl.domain.DslColumn;
import cherry.mastersmith.dsl.domain.DslModel;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.dsl.domain.LookupListItem;
import cherry.mastersmith.dsl.domain.LookupSearchItem;
import cherry.mastersmith.dsl.domain.OptionSource;
import cherry.mastersmith.dsl.domain.OptionSourceKind;
import cherry.mastersmith.dsl.domain.SearchOperator;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.PermissionValues;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.domain.ReadPurpose;
import cherry.mastersmith.targetdb.domain.TargetReadOutcome;
import cherry.mastersmith.targetdb.service.TargetReadAccess;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import cherry.mastersmith.targetdb.testsupport.SilentServer;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * 定義の取得・参照先の検索・ラベルの1件読み・保存前の確かめの口で参照先を読むときの接続の数を、決定的に確かめる結合テスト（Intent
 * 261029-reference-lookup-cleanup の U1、B1 の Step 12 と B2 の Step 21、BR8.2・BR8.3・BR4.7・BR9.1・BR9.7、T-C2、(j)。既存の
 * {@code BusinessDataConnectionUsageIT} と同じ形）。PostgreSQL と MySQL のコンテナ。文の数は MySQL の一般ログ（{@link StatementLog}）で
 * 数える。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ContainerRuntimeCheck.class)
@SuppressWarnings("unchecked")
class ReferenceConnectionUsageIT {

    /** 参照先の表の数。 */
    private static final int TARGETS = 5;

    /** DB の種類ごとの環境。 */
    private record Env(BusinessDataSampleSchema sample, BusinessDataTestApp app, Actor member) {}

    private Env postgres;

    private Env mysql;

    private Path dir;

    private final List<AutoCloseable> closeables = new ArrayList<>();

    @BeforeAll
    void start(@TempDir Path tempDir) {
        dir = tempDir;
        postgres = env(DatabaseProduct.POSTGRESQL);
        mysql = env(DatabaseProduct.MYSQL);
    }

    @AfterAll
    void stop() throws Exception {
        for (int i = closeables.size() - 1; i >= 0; i--) {
            closeables.get(i).close();
        }
    }

    private static OptionSource reference(String table) {
        return new OptionSource(OptionSourceKind.REFERENCE, List.of(), table, "v", "l", List.of(), List.of());
    }

    private static DslColumn ref(String name, String table) {
        return column(name).form(FormPart.SELECT).options(reference(table)).build();
    }

    private static DslTable source(String name, String integer, DslColumn... references) {
        List<DslColumn> columns =
                new ArrayList<>(List.of(column("id").dbType(integer).build()));
        columns.addAll(List.of(references));
        return table(name, false, List.of("id"), columns.toArray(DslColumn[]::new));
    }

    /** 参照先 t1〜t5 と、参照の数の違う参照元の DSL。 */
    private static DslModel model(BusinessDataSampleSchema sample) {
        String integer = sample.database().product() == DatabaseProduct.POSTGRESQL ? "int4" : "int";
        List<DslTable> tables = new ArrayList<>();
        for (int i = 1; i <= TARGETS; i++) {
            tables.add(table(
                    "t" + i,
                    false,
                    List.of("id"),
                    column("id").dbType(integer).build(),
                    column("v").build(),
                    column("l").build()));
        }
        tables.add(source("src0", integer));
        tables.add(source("src1", integer, ref("a", "t1")));
        tables.add(source("src3", integer, ref("a", "t1"), ref("b", "t2"), ref("c", "t3")));
        tables.add(source(
                "src5", integer, ref("a", "t1"), ref("b", "t2"), ref("c", "t3"), ref("d", "t4"), ref("e", "t5")));
        tables.add(source("srcsame", integer, ref("a", "t1"), ref("b", "t1")));
        tables.add(source(
                "srclookup",
                integer,
                column("p")
                        .form(FormPart.LOOKUP)
                        .options(new OptionSource(
                                OptionSourceKind.LOOKUP,
                                List.of(),
                                "t1",
                                "v",
                                null,
                                List.of(new LookupSearchItem("l", SearchOperator.CONTAINS)),
                                List.of(new LookupListItem("l", 1))))
                        .build()));
        return sample.model(tables.toArray(DslTable[]::new));
    }

    private static Map<PermissionTarget, PermissionValues> settings(BusinessDataSampleSchema sample) {
        Map<PermissionTarget, PermissionValues> settings = new LinkedHashMap<>();
        settings.put(PermissionTarget.schema(sample.schema()), new PermissionValues(MainPermission.FULL, true, true));
        return settings;
    }

    private Env env(DatabaseProduct product) {
        BusinessDataSampleSchema sample = new BusinessDataSampleSchema(product);
        sample.start();
        closeables.add(sample::stop);
        List<String> sql = new ArrayList<>();
        for (int i = 1; i <= TARGETS; i++) {
            sql.add("CREATE TABLE %st" + i
                    + " (id INTEGER NOT NULL PRIMARY KEY, v VARCHAR(20) NULL, l VARCHAR(20) NULL)");
            sql.add("INSERT INTO %st" + i + " (id, v, l) VALUES (1, 'v1', 'l1'), (2, 'v2', 'l2')");
        }
        for (String name : List.of("src0", "src1", "src3", "src5", "srcsame", "srclookup")) {
            sql.add("CREATE TABLE %s" + name + " (id INTEGER NOT NULL PRIMARY KEY)");
        }
        sample.addObjects(sql.toArray(String[]::new));
        BusinessDataTestApp app = BusinessDataTestApp.start(
                dir.resolve(product.name()), sample.target(), new Class<?>[] {CountingDataSourceConfig.class});
        closeables.add(app);
        app.installDsl(model(sample));
        return new Env(sample, app, app.reader(settings(sample)));
    }

    private static CountingDataSource counter(BusinessDataTestApp app, String name) {
        return (CountingDataSource) app.bean(name, DataSource.class);
    }

    private static HttpResponse<String> definition(Env env, String table, String purpose) {
        Map<String, Object> body = env.sample().body(table);
        if (purpose != null) {
            body.put("purpose", purpose);
        }
        return env.app().post(BusinessDataPaths.DEFINITION, env.member().token(), body);
    }

    static Stream<Arguments> cases() {
        // 参照元, 用途, 対象DB を借りた回数, 参照先の文の数（MySQL の一般ログ）
        return Stream.of(
                // 参照1つの CREATE と LOOKUP だけの CREATE は labelValueTypeKeepsTheConnections が同じ数を確かめる。用途の省略は
                // Controller で VIEW に変わるため、VIEW の行で足りる。
                Arguments.of("src0", "CREATE", 0, 0),
                Arguments.of("src3", "UPDATE", 1, 3),
                Arguments.of("src5", "CREATE", 1, 5),
                Arguments.of("srcsame", "CREATE", 1, 1),
                Arguments.of("src5", "VIEW", 0, 0));
    }

    @ParameterizedTest(name = "{0} {1} on {4}: borrows {2}, statements {3}")
    @MethodSource("tableOnBoth")
    @DisplayName("the definition borrows the target at most once, after giving back the internal database")
    void connectionsPerDefinition(
            String source, String purpose, int targetBorrows, int statements, DatabaseProduct product) {
        Env env = product == DatabaseProduct.POSTGRESQL ? postgres : mysql;
        CountingDataSource internal = counter(env.app(), "dataSource");
        CountingDataSource target = counter(env.app(), "targetDataSource");
        internal.pairWith(target);
        definition(env, source, purpose);
        internal.reset();
        target.reset();

        HttpResponse<String> response;
        List<String> reached = null;
        if (product == DatabaseProduct.MYSQL) {
            try (StatementLog log = new StatementLog(env.sample().database())) {
                String mark = log.mark();
                response = definition(env, source, purpose);
                reached = log.queriesSince(mark, env.sample().reader());
            }
        } else {
            response = definition(env, source, purpose);
        }

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(internal.peak()).as("内部DB の同時の最大").isEqualTo(1);
        assertThat(target.borrows()).as("対象DB の貸し出し").isEqualTo(targetBorrows);
        assertThat(target.peak()).isEqualTo(targetBorrows);
        assertThat(target.peerInUseAtBorrow()).as("対象DB を借りるときに内部DB を借りていない").isZero();
        assertThat(internal.peerInUseAtBorrow()).as("対象DB を借りている間に内部DB を借りない").isZero();
        assertThat(internal.inUse()).isZero();
        assertThat(target.inUse()).isZero();
        if (reached != null) {
            assertThat(reached.stream().filter(q -> q.startsWith("SELECT")).toList())
                    .as("参照先の文の数 " + reached)
                    .hasSize(statements);
        }
    }

    static Stream<Arguments> tableOnBoth() {
        return cases().flatMap(arguments -> Stream.of(DatabaseProduct.POSTGRESQL, DatabaseProduct.MYSQL)
                .map(product -> {
                    Object[] values = arguments.get();
                    return Arguments.of(values[0], values[1], values[2], values[3], product);
                }));
    }

    static Stream<Arguments> labelTypedOnBoth() {
        // 参照元, 対象DB を借りた回数, 参照先の文の数（どちらも CREATE。cases() には置かず、ここで接続と文の数も確かめる）
        return Stream.of(Arguments.of("src1", 1, 1), Arguments.of("srclookup", 0, 0))
                .flatMap(arguments -> Stream.of(DatabaseProduct.POSTGRESQL, DatabaseProduct.MYSQL)
                        .map(product -> {
                            Object[] values = arguments.get();
                            return Arguments.of(values[0], values[1], values[2], product);
                        }));
    }

    /**
     * 定義の応答の参照の項目に {@code labelValueType} が付いても、接続と文の数が今と同じであることを確かめる（Intent
     * 261102-timezone-ui-polish の U4、D30・NFR2.1.1、NFR 設計のレビューの R-04 を計画で1件足す形に決めたもの）。
     */
    @ParameterizedTest(name = "{0} on {3}: borrows {1}, statements {2}")
    @MethodSource("labelTypedOnBoth")
    @DisplayName("a definition whose reference carries labelValueType keeps the same connections and statements")
    void labelValueTypeKeepsTheConnections(String source, int targetBorrows, int statements, DatabaseProduct product) {
        Env env = product == DatabaseProduct.POSTGRESQL ? postgres : mysql;
        CountingDataSource internal = counter(env.app(), "dataSource");
        CountingDataSource target = counter(env.app(), "targetDataSource");
        internal.pairWith(target);
        definition(env, source, "CREATE");
        internal.reset();
        target.reset();

        HttpResponse<String> response;
        List<String> reached = null;
        if (product == DatabaseProduct.MYSQL) {
            try (StatementLog log = new StatementLog(env.sample().database())) {
                String mark = log.mark();
                response = definition(env, source, "CREATE");
                reached = log.queriesSince(mark, env.sample().reader());
            }
        } else {
            response = definition(env, source, "CREATE");
        }

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        List<Map<String, Object>> references = Stream.concat(
                        ((List<Map<String, Object>>)
                                        HttpTestClient.json(response).get("listColumns"))
                                .stream(),
                        ((List<Map<String, Object>>)
                                        HttpTestClient.json(response).get("detailColumns"))
                                .stream())
                .map(c -> (Map<String, Object>) c.get("reference"))
                .filter(java.util.Objects::nonNull)
                .toList();
        assertThat(references)
                .as("参照の項目は AVAILABLE で、ラベルの列（l）の型が付く")
                .isNotEmpty()
                .allSatisfy(r -> {
                    assertThat(r).containsEntry("status", "AVAILABLE");
                    assertThat(r).containsEntry("labelValueType", "STRING");
                });
        assertThat(internal.peak()).as("内部DB の同時の最大").isEqualTo(1);
        assertThat(target.borrows()).as("対象DB の貸し出し").isEqualTo(targetBorrows);
        assertThat(target.peerInUseAtBorrow()).as("対象DB を借りるときに内部DB を借りていない").isZero();
        assertThat(internal.peerInUseAtBorrow()).as("対象DB を借りている間に内部DB を借りない").isZero();
        assertThat(internal.inUse()).isZero();
        assertThat(target.inUse()).isZero();
        if (reached != null) {
            assertThat(reached.stream().filter(q -> q.startsWith("SELECT")).toList())
                    .as("参照先の文の数 " + reached)
                    .hasSize(statements);
        }
    }

    @Test
    @DisplayName("the list and the detail keep their statement counts (T-C2)")
    void listAndDetailStatementsUnchanged() {
        try (StatementLog log = new StatementLog(mysql.sample().database())) {
            String mark = log.mark();
            HttpResponse<String> search = mysql.app()
                    .post(
                            BusinessDataPaths.SEARCH,
                            mysql.member().token(),
                            mysql.sample().body(BusinessDataSampleSchema.ITEM, "page", 1, "size", 20));
            List<String> searchQueries = log.queriesSince(mark, mysql.sample().reader());
            String mark2 = log.mark();
            HttpResponse<String> get = mysql.app()
                    .post(
                            BusinessDataPaths.GET,
                            mysql.member().token(),
                            mysql.sample().body(BusinessDataSampleSchema.ITEM, "key", Map.of("id", "1")));
            List<String> getQueries = log.queriesSince(mark2, mysql.sample().reader());

            assertThat(search.statusCode()).as(search.body()).isEqualTo(200);
            assertThat(get.statusCode()).as(get.body()).isEqualTo(200);
            assertThat(searchQueries.stream().filter(q -> q.startsWith("SELECT")))
                    .as("件数とページ")
                    .hasSize(2);
            assertThat(getQueries.stream().filter(q -> q.startsWith("SELECT")))
                    .as("詳細")
                    .hasSize(1);
        }
    }

    @Test
    @DisplayName("while waiting for a silent target the internal database is not held and the answer is 503")
    void silentTargetHoldsNoInternalConnection() throws Exception {
        Target base = postgres.sample().target();
        try (SilentServer silent = SilentServer.start()) {
            BusinessDataTestApp app = BusinessDataTestApp.start(
                    dir.resolve("silent"),
                    new Target(
                            base.product(),
                            "127.0.0.1",
                            silent.port(),
                            base.database(),
                            base.schema(),
                            base.user(),
                            base.password()),
                    new Class<?>[] {CountingDataSourceConfig.class});
            closeables.add(app);
            app.installDsl(model(postgres.sample()));
            Actor member = app.reader(settings(postgres.sample()));
            CountingDataSource internal = counter(app, "dataSource");
            CountingDataSource target = counter(app, "targetDataSource");
            internal.pairWith(target);
            internal.reset();
            target.reset();

            HttpResponse<String> response = app.post(
                    BusinessDataPaths.DEFINITION,
                    member.token(),
                    postgres.sample().body("src3", "purpose", "CREATE"));

            assertThat(response.statusCode()).as(response.body()).isEqualTo(503);
            assertThat(HttpTestClient.json(response)).containsEntry("code", "BUSINESS_TARGET_DB_UNAVAILABLE");
            assertThat(target.peerInUseAtBorrow()).as("対象DB を待つ間に内部DB を借りていない").isZero();
            assertThat(internal.inUse()).isZero();
        }
    }

    // ── B2: 検索・ラベルの1件読み・確かめの口 ──

    /** 検索・ラベルの1件読みの本文（DB の種類ごとの環境で作る）。 */
    private static Map<String, Object> rowsBody(Env env, String kind) {
        return switch (kind) {
            case "search" ->
                env.sample()
                        .body(
                                "srclookup",
                                "column",
                                "p",
                                "conditions",
                                List.of(Map.of("column", "l", "value", "l")),
                                "page",
                                1);
            case "label" -> env.sample().body("src1", "column", "a", "value", "v1");
            default -> throw new IllegalArgumentException(kind);
        };
    }

    static Stream<Arguments> rowsOnBoth() {
        return Stream.of("search", "label")
                .flatMap(kind -> Stream.of(DatabaseProduct.POSTGRESQL, DatabaseProduct.MYSQL)
                        .map(product -> Arguments.of(kind, product)));
    }

    @ParameterizedTest(name = "{0} on {1}")
    @MethodSource("rowsOnBoth")
    @DisplayName("a search and a label read borrow the target once and run one statement, after the internal database")
    void connectionsPerRowsRequest(String kind, DatabaseProduct product) {
        Env env = product == DatabaseProduct.POSTGRESQL ? postgres : mysql;
        CountingDataSource internal = counter(env.app(), "dataSource");
        CountingDataSource target = counter(env.app(), "targetDataSource");
        internal.pairWith(target);
        env.app().post(BusinessDataPaths.REFERENCE_ROWS, env.member().token(), rowsBody(env, kind));
        internal.reset();
        target.reset();

        HttpResponse<String> response;
        List<String> reached = null;
        if (product == DatabaseProduct.MYSQL) {
            try (StatementLog log = new StatementLog(env.sample().database())) {
                String mark = log.mark();
                response = env.app()
                        .post(BusinessDataPaths.REFERENCE_ROWS, env.member().token(), rowsBody(env, kind));
                reached = log.queriesSince(mark, env.sample().reader());
            }
        } else {
            response = env.app()
                    .post(BusinessDataPaths.REFERENCE_ROWS, env.member().token(), rowsBody(env, kind));
        }

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat((List<Object>) HttpTestClient.json(response).get("rows")).isNotEmpty();
        assertThat(internal.peak()).as("内部DB の同時の最大").isEqualTo(1);
        assertThat(target.borrows()).as("対象DB の貸し出し").isEqualTo(1);
        assertThat(target.peerInUseAtBorrow()).as("対象DB を借りるときに内部DB を借りていない").isZero();
        assertThat(internal.peerInUseAtBorrow()).as("対象DB を借りている間に内部DB を借りない").isZero();
        assertThat(internal.inUse()).isZero();
        assertThat(target.inUse()).isZero();
        if (reached != null) {
            assertThat(reached.stream().filter(q -> q.startsWith("SELECT")).toList())
                    .as("件数の文を流さず1つだけ " + reached)
                    .hasSize(1);
        }
    }

    @ParameterizedTest(name = "{0}")
    @org.junit.jupiter.params.provider.EnumSource(
            value = DatabaseProduct.class,
            names = {"POSTGRESQL", "MYSQL"})
    @DisplayName("check and countState use only the connection they are given and run one statement each")
    void checkAndCountStateUseTheGivenConnection(DatabaseProduct product) {
        Env env = product == DatabaseProduct.POSTGRESQL ? postgres : mysql;
        CountingDataSource target = counter(env.app(), "targetDataSource");
        TableAccessResolution.Resolved source = (TableAccessResolution.Resolved) env.app()
                .bean(TableAccessResolver.class)
                .resolve(env.member().userId(), new TableQuery(env.sample().schema(), "src3", null));
        ReferenceLookup lookup = env.app().bean(ReferenceLookup.class);
        TargetReadAccess readAccess = env.app().bean(TargetReadAccess.class);
        target.reset();

        List<String> reached = null;
        TargetReadOutcome<List<Object>> outcome;
        if (product == DatabaseProduct.MYSQL) {
            try (StatementLog log = new StatementLog(env.sample().database())) {
                String mark = log.mark();
                outcome = readAccess.withRead(
                        ReadPurpose.REFERENCE,
                        session -> List.of(
                                lookup.check(source, "a", new ReferenceValue("v1"), session),
                                lookup.check(source, "b", new ReferenceValue("zz"), session),
                                lookup.countState(source, "c", session)));
                reached = log.queriesSince(mark, env.sample().reader());
            }
        } else {
            outcome = readAccess.withRead(
                    ReadPurpose.REFERENCE,
                    session -> List.of(
                            lookup.check(source, "a", new ReferenceValue("v1"), session),
                            lookup.check(source, "b", new ReferenceValue("zz"), session),
                            lookup.countState(source, "c", session)));
        }

        assertThat(((TargetReadOutcome.Done<List<Object>>) outcome).value())
                .containsExactly(
                        new ReferenceCheckResult.Found(),
                        new ReferenceCheckResult.NotFoundOrDenied(),
                        new ReferenceCountState.Available());
        assertThat(target.borrows()).as("呼び出し側が借りた1回だけ").isEqualTo(1);
        assertThat(target.inUse()).isZero();
        if (reached != null) {
            assertThat(reached.stream().filter(q -> q.startsWith("SELECT")).toList())
                    .as("呼ぶごとに 1 文 " + reached)
                    .hasSize(3);
        }
    }

    @Test
    @DisplayName("a search and a label read on a silent target hold no internal connection and answer 503")
    void silentTargetForRows() throws Exception {
        Target base = postgres.sample().target();
        try (SilentServer silent = SilentServer.start()) {
            BusinessDataTestApp app = BusinessDataTestApp.start(
                    dir.resolve("silent-rows"),
                    new Target(
                            base.product(),
                            "127.0.0.1",
                            silent.port(),
                            base.database(),
                            base.schema(),
                            base.user(),
                            base.password()),
                    new Class<?>[] {CountingDataSourceConfig.class});
            closeables.add(app);
            app.installDsl(model(postgres.sample()));
            Actor member = app.reader(settings(postgres.sample()));
            Env env = new Env(postgres.sample(), app, member);
            CountingDataSource internal = counter(app, "dataSource");
            CountingDataSource target = counter(app, "targetDataSource");
            internal.pairWith(target);

            for (String kind : List.of("search", "label")) {
                internal.reset();
                target.reset();
                HttpResponse<String> response =
                        app.post(BusinessDataPaths.REFERENCE_ROWS, member.token(), rowsBody(env, kind));

                assertThat(response.statusCode()).as(response.body()).isEqualTo(503);
                assertThat(HttpTestClient.json(response)).containsEntry("code", "BUSINESS_TARGET_DB_UNAVAILABLE");
                assertThat(target.peerInUseAtBorrow())
                        .as("対象DB を待つ間に内部DB を借りていない")
                        .isZero();
                assertThat(internal.inUse()).isZero();
            }
        }
    }
}
