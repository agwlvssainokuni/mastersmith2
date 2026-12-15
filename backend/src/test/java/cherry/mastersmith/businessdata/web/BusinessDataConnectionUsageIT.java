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
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_FIVE;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_MAIN;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_REQ_TWO;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.W_MANY;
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
import cherry.mastersmith.businessdata.testsupport.ReferenceTables;
import cherry.mastersmith.businessdata.testsupport.StatementLog;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.dsl.domain.DslColumn;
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
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.sql.DataSource;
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

/**
 * 業務データの API が1要求で借りる接続の数を、決定的に確かめる結合テスト（既存の {@code NavigationConnectionUsageIT} と同じ形）。
 * {@link CountingDataSourceConfig} で、内部DB・対象DB の読み取り・対象DB の書き込みの接続を借りた回数・同時の最大と、借りた時点の相手の
 * 使用中（{@code peerInUseAtBorrow}）を数える。
 *
 * <p>段4（テストの見直し）で、同じ形のアプリ（対象DB の読み取りと書き込みの接続を持ち、接続を数える）と同じ見本のスキーマを起こしていた
 * 3つのクラスを、このクラスの組（{@link Nested}）にまとめた。DB の種類ごとに見本のスキーマとアプリを1つずつ起こし、組ごとに別の利用者と
 * 別の表を使う。アプリが同じため、数える組の相手（{@link CountingDataSource#pairWith}）は要求ごとに決め直す。
 *
 * <ul>
 *   <li>{@link Requests}（もとの {@code BusinessDataConnectionUsageIT}）: 定義・一覧・詳細と作成・更新・削除（U1 の Step 18 と U2 の
 *       Step 24（NFR2.6）、BR8.3・BR8.4、NFR2.3、AC3.6.6・AC3.6.7、NFR 設計のレビュー R-03）。PostgreSQL と MySQL（MySQL は貸し出しの
 *       始めの {@code SET time_zone} の文が増えても接続が増えないことを確かめる行）。書き込みは、書き込みの接続を1回だけ借り、借りている
 *       間に内部DB を借りず、読み取りの接続を借りない（scalability-design.md の 8節）
 *   <li>{@link References}（もとの {@code ReferenceConnectionUsageIT}）: 定義の取得・参照先の検索・ラベルの1件読み・保存前の確かめの口で
 *       参照先を読むとき（Intent 261029-reference-lookup-cleanup の U1、B1 の Step 12 と B2 の Step 21、BR8.2・BR8.3・BR4.7・BR9.1・
 *       BR9.7、T-C2、(j)）。PostgreSQL と MySQL。文の数は MySQL の一般ログ（{@link StatementLog}）で数える
 *   <li>{@link ReferenceWrites}（もとの {@code ReferenceWriteConnectionUsageIT}）: 保存前の参照の確かめ（Intent
 *       261029-reference-lookup-cleanup の U2、計画の Step 10、(j)、NFR1.21・NFR1.25・NFR3.21、AC3.2.7・AC3.5.1・AC3.5.2）。
 *       PostgreSQL・MySQL・MariaDB
 * </ul>
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ContainerRuntimeCheck.class)
class BusinessDataConnectionUsageIT {

    /** 見本のスキーマとアプリを起こす DB の種類（MariaDB は {@link ReferenceWrites} だけが使う）。 */
    private static final List<DatabaseProduct> PRODUCTS =
            List.of(DatabaseProduct.POSTGRESQL, DatabaseProduct.MYSQL, DatabaseProduct.MARIADB);

    /** {@link References} の参照先の表の数。 */
    private static final int TARGETS = 5;

    /**
     * DB の種類ごとの環境。
     *
     * @param sample 見本のスキーマ
     * @param app アプリ
     * @param itemWriter {@code item} を書ける利用者（{@link Requests}）
     * @param referenceReader スキーマを FULL にした利用者（{@link References}）
     * @param referenceWriter 書き込みの参照の組の利用者（{@link ReferenceWrites}）
     * @param internal 内部DB の接続
     * @param reads 対象DB の読み取りの接続
     * @param writes 対象DB の書き込みの接続
     */
    private record Env(
            BusinessDataSampleSchema sample,
            BusinessDataTestApp app,
            Actor itemWriter,
            Actor referenceReader,
            Actor referenceWriter,
            CountingDataSource internal,
            CountingDataSource reads,
            CountingDataSource writes) {}

    private final Map<DatabaseProduct, Env> envs = new EnumMap<>(DatabaseProduct.class);

    private final List<AutoCloseable> closeables = new ArrayList<>();

    private Path dir;

    @BeforeAll
    void start(@TempDir Path tempDir) {
        dir = tempDir;
        for (DatabaseProduct product : PRODUCTS) {
            envs.put(product, env(product));
        }
    }

    @AfterAll
    void stop() throws Exception {
        for (int i = closeables.size() - 1; i >= 0; i--) {
            closeables.get(i).close();
        }
    }

    private Env env(DatabaseProduct product) {
        BusinessDataSampleSchema sample = new BusinessDataSampleSchema(product);
        sample.start();
        closeables.add(sample::stop);
        ReferenceTables tables = new ReferenceTables(sample);
        tables.createWrite();
        sample.addObjects(referenceObjects());
        BusinessDataTestApp app = BusinessDataTestApp.start(
                dir.resolve(product.name()), sample.target(), sample.writer(), new Class<?>[] {
                    CountingDataSourceConfig.class
                });
        closeables.add(app);
        List<DslTable> extra = new ArrayList<>(List.of(tables.writeTables()));
        extra.addAll(referenceModel(sample));
        app.installDsl(sample.model(extra.toArray(DslTable[]::new)));
        return new Env(
                sample,
                app,
                app.reader(sample.writeSettings()),
                app.reader(schemaFull(sample)),
                app.reader(tables.writeSettings(Map.of())),
                counter(app, "dataSource"),
                counter(app, "targetDataSource"),
                counter(app, "targetWriteDataSource"));
    }

    private static CountingDataSource counter(BusinessDataTestApp app, String name) {
        return (CountingDataSource) app.bean(name, DataSource.class);
    }

    /** スキーマを FULL（補助権限 CREATE・DELETE あり）にした設定（{@link References} の利用者）。 */
    private static Map<PermissionTarget, PermissionValues> schemaFull(BusinessDataSampleSchema sample) {
        Map<PermissionTarget, PermissionValues> settings = new LinkedHashMap<>();
        settings.put(PermissionTarget.schema(sample.schema()), new PermissionValues(MainPermission.FULL, true, true));
        return settings;
    }

    /** {@link References} の参照先 t1〜t5（行2つずつ）と、参照の数の違う参照元の表を作る文。 */
    private static String[] referenceObjects() {
        List<String> sql = new ArrayList<>();
        for (int i = 1; i <= TARGETS; i++) {
            sql.add("CREATE TABLE %st" + i
                    + " (id INTEGER NOT NULL PRIMARY KEY, v VARCHAR(20) NULL, l VARCHAR(20) NULL)");
            sql.add("INSERT INTO %st" + i + " (id, v, l) VALUES (1, 'v1', 'l1'), (2, 'v2', 'l2')");
        }
        for (String name : List.of("src0", "src1", "src3", "src5", "srcsame", "srclookup")) {
            sql.add("CREATE TABLE %s" + name + " (id INTEGER NOT NULL PRIMARY KEY)");
        }
        return sql.toArray(String[]::new);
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

    /** {@link References} の参照先 t1〜t5 と、参照の数の違う参照元の DSL。 */
    private static List<DslTable> referenceModel(BusinessDataSampleSchema sample) {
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
        return tables;
    }

    /** 定義・一覧・詳細と作成・更新・削除（もとの {@code BusinessDataConnectionUsageIT}）。 */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("definition, list, detail, create, update and delete")
    class Requests {

        /** 作成・削除の行の主キー（呼ぶたびに新しい値）。 */
        private final AtomicInteger nextId = new AtomicInteger(1000);

        static Stream<Arguments> table() {
            // 呼ぶ API, DB, 内部DB の同時の最大, 対象DB を借りた回数, 対象DB の同時の最大
            return Stream.of(
                    Arguments.of(Call.DEFINITION, DatabaseProduct.POSTGRESQL, 1, 0, 0),
                    Arguments.of(Call.SEARCH, DatabaseProduct.POSTGRESQL, 1, 1, 1),
                    Arguments.of(Call.GET, DatabaseProduct.POSTGRESQL, 1, 1, 1),
                    Arguments.of(Call.SEARCH, DatabaseProduct.MYSQL, 1, 1, 1),
                    Arguments.of(Call.GET, DatabaseProduct.MYSQL, 1, 1, 1),
                    // U2 の書き込み（対象DB は書き込みの接続。読み取りの接続は借りない）。
                    Arguments.of(Call.CREATE, DatabaseProduct.POSTGRESQL, 1, 1, 1),
                    Arguments.of(Call.CREATE_VIOLATION, DatabaseProduct.POSTGRESQL, 1, 1, 1),
                    Arguments.of(Call.UPDATE, DatabaseProduct.POSTGRESQL, 1, 1, 1),
                    Arguments.of(Call.DELETE, DatabaseProduct.POSTGRESQL, 1, 1, 1),
                    Arguments.of(Call.CREATE, DatabaseProduct.MYSQL, 1, 1, 1),
                    Arguments.of(Call.CREATE_VIOLATION, DatabaseProduct.MYSQL, 1, 1, 1));
        }

        private static boolean writes(Call call) {
            return call == Call.CREATE || call == Call.CREATE_VIOLATION || call == Call.UPDATE || call == Call.DELETE;
        }

        private Map<String, Object> writeBody(Env env) {
            Map<String, Object> body = env.sample().body("item");
            body.put(
                    "definitionId",
                    env.app()
                            .definitionId(env.itemWriter().token(), env.sample().schema(), "item"));
            return body;
        }

        private HttpResponse<String> write(Env env, Call call, Map<String, Object> prepared) {
            Map<String, Object> body = new LinkedHashMap<>(prepared);
            return switch (call) {
                case CREATE -> {
                    body.put("values", Map.of("id", Integer.toString(nextId.getAndIncrement()), "name", "接続"));
                    yield env.app()
                            .post(BusinessDataPaths.ROWS, env.itemWriter().token(), body);
                }
                case CREATE_VIOLATION -> {
                    body.put("values", Map.of("id", "1", "name", "重なり"));
                    yield env.app()
                            .post(BusinessDataPaths.ROWS, env.itemWriter().token(), body);
                }
                case UPDATE -> {
                    body.put("key", Map.of("id", "2"));
                    body.put("values", Map.of("name", "接続" + nextId.getAndIncrement()));
                    yield env.app()
                            .patch(BusinessDataPaths.ROWS, env.itemWriter().token(), body);
                }
                case DELETE -> {
                    String id = Integer.toString(nextId.getAndIncrement());
                    env.sample()
                            .database()
                            .execute("INSERT INTO "
                                    + env.sample().database().q(env.sample().schema()) + ".item (id, name) VALUES ("
                                    + id + ", '消す')");
                    body.put("key", Map.of("id", id));
                    yield env.app()
                            .post(BusinessDataPaths.DELETE, env.itemWriter().token(), body);
                }
                default -> throw new IllegalArgumentException(call.name());
            };
        }

        @ParameterizedTest(name = "{0} on {1}: internal {2}, target borrows {3}")
        @MethodSource("table")
        void connectionsPerRequest(
                Call call, DatabaseProduct product, int internalPeak, int targetBorrows, int targetPeak) {
            Env env = envs.get(product);
            CountingDataSource internal = env.internal();
            // 読み取りは読み取りの接続、書き込みは書き込みの接続を、内部DB と組にして数える（U2 の NFR2.6）。
            CountingDataSource target = writes(call) ? env.writes() : env.reads();
            CountingDataSource other = writes(call) ? env.reads() : env.writes();
            internal.pairWith(target);
            Function<Call, HttpResponse<String>> send = c -> switch (c) {
                case DEFINITION ->
                    env.app()
                            .post(
                                    BusinessDataPaths.DEFINITION,
                                    env.itemWriter().token(),
                                    env.sample().body("item"));
                case SEARCH ->
                    env.app()
                            .post(
                                    BusinessDataPaths.SEARCH,
                                    env.itemWriter().token(),
                                    env.sample()
                                            .body(
                                                    "item",
                                                    "conditions",
                                                    List.of(Map.of("column", "name", "value", "ノ")),
                                                    "page",
                                                    1,
                                                    "size",
                                                    20));
                case GET ->
                    env.app()
                            .post(
                                    BusinessDataPaths.GET,
                                    env.itemWriter().token(),
                                    env.sample().body("item", "key", Map.of("id", "2")));
                case CREATE, CREATE_VIOLATION, UPDATE, DELETE -> write(env, c, writeBody(env));
            };
            send.apply(call);
            assertThat(internal.inUse()).as("要求の始まりに内部DB を借りていない").isZero();
            assertThat(target.inUse()).isZero();
            // 書き込みの本文の定義の識別は、数える前に読んでおく（定義の API の内部DB の貸し出しを数えない）。
            Map<String, Object> warmDefinition = writes(call) ? writeBody(env) : Map.of();
            internal.reset();
            target.reset();
            other.reset();

            HttpResponse<String> response = writes(call) ? write(env, call, warmDefinition) : send.apply(call);

            int expectedStatus = switch (call) {
                case CREATE -> 201;
                case CREATE_VIOLATION -> 409;
                default -> 200;
            };
            assertThat(response.statusCode()).as(response.body()).isEqualTo(expectedStatus);
            assertThat(other.borrows()).as("もう一方の対象DB の接続は借りない").isZero();
            assertThat(internal.peak()).as("内部DB の同時の最大").isEqualTo(internalPeak);
            assertThat(target.borrows()).as("対象DB の貸し出し（件数とページで1回）").isEqualTo(targetBorrows);
            assertThat(target.peak()).as("対象DB の同時の最大").isEqualTo(targetPeak);
            assertThat(target.peerInUseAtBorrow())
                    .as("対象DB を借りるときに内部DB を借りていない")
                    .isZero();
            assertThat(internal.peerInUseAtBorrow())
                    .as("対象DB を借りている間に内部DB を借りない")
                    .isZero();
            assertThat(internal.inUse()).isZero();
            assertThat(target.inUse()).isZero();
        }
    }

    /** {@link Requests} で測る API。 */
    enum Call {
        DEFINITION,
        SEARCH,
        GET,
        /** 作成（U2）。 */
        CREATE,
        /** 主キーの重なりで違反し、違反の後の確かめを通る作成（U2）。 */
        CREATE_VIOLATION,
        /** 更新（U2）。 */
        UPDATE,
        /** 削除（U2）。 */
        DELETE
    }

    /** 定義の取得・参照先の検索・ラベルの1件読み・保存前の確かめの口で参照先を読むとき（もとの {@code ReferenceConnectionUsageIT}）。 */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reading reference targets")
    @SuppressWarnings("unchecked")
    class References {

        /** 応答しない対象DB（PostgreSQL の見本のスキーマの名前で、接続先だけを応答しないサーバーにする）。 */
        private SilentServer silent;

        /** 応答しない対象DB へ向けたアプリ（応答しない対象DB の2つのテストで使い回す）。 */
        private Env silentEnv;

        @BeforeAll
        void startSilent() {
            BusinessDataSampleSchema sample =
                    envs.get(DatabaseProduct.POSTGRESQL).sample();
            Target base = sample.target();
            silent = SilentServer.start();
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
            app.installDsl(sample.model(referenceModel(sample).toArray(DslTable[]::new)));
            silentEnv = new Env(
                    sample,
                    app,
                    null,
                    app.reader(schemaFull(sample)),
                    null,
                    counter(app, "dataSource"),
                    counter(app, "targetDataSource"),
                    null);
        }

        @AfterAll
        void stopSilent() {
            if (silent != null) {
                silent.close();
            }
        }

        private HttpResponse<String> definition(Env env, String table, String purpose) {
            Map<String, Object> body = env.sample().body(table);
            if (purpose != null) {
                body.put("purpose", purpose);
            }
            return env.app()
                    .post(BusinessDataPaths.DEFINITION, env.referenceReader().token(), body);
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

        static Stream<Arguments> tableOnBoth() {
            return cases().flatMap(arguments -> Stream.of(DatabaseProduct.POSTGRESQL, DatabaseProduct.MYSQL)
                    .map(product -> {
                        Object[] values = arguments.get();
                        return Arguments.of(values[0], values[1], values[2], values[3], product);
                    }));
        }

        @ParameterizedTest(name = "{0} {1} on {4}: borrows {2}, statements {3}")
        @MethodSource("tableOnBoth")
        @DisplayName("the definition borrows the target at most once, after giving back the internal database")
        void connectionsPerDefinition(
                String source, String purpose, int targetBorrows, int statements, DatabaseProduct product) {
            Env env = envs.get(product);
            CountingDataSource internal = env.internal();
            CountingDataSource target = env.reads();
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
            assertThat(target.peerInUseAtBorrow())
                    .as("対象DB を借りるときに内部DB を借りていない")
                    .isZero();
            assertThat(internal.peerInUseAtBorrow())
                    .as("対象DB を借りている間に内部DB を借りない")
                    .isZero();
            assertThat(internal.inUse()).isZero();
            assertThat(target.inUse()).isZero();
            if (reached != null) {
                assertThat(reached.stream().filter(q -> q.startsWith("SELECT")).toList())
                        .as("参照先の文の数 " + reached)
                        .hasSize(statements);
            }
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
        void labelValueTypeKeepsTheConnections(
                String source, int targetBorrows, int statements, DatabaseProduct product) {
            Env env = envs.get(product);
            CountingDataSource internal = env.internal();
            CountingDataSource target = env.reads();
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
            assertThat(target.peerInUseAtBorrow())
                    .as("対象DB を借りるときに内部DB を借りていない")
                    .isZero();
            assertThat(internal.peerInUseAtBorrow())
                    .as("対象DB を借りている間に内部DB を借りない")
                    .isZero();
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
            Env mysql = envs.get(DatabaseProduct.MYSQL);
            try (StatementLog log = new StatementLog(mysql.sample().database())) {
                String mark = log.mark();
                HttpResponse<String> search = mysql.app()
                        .post(
                                BusinessDataPaths.SEARCH,
                                mysql.referenceReader().token(),
                                mysql.sample().body(BusinessDataSampleSchema.ITEM, "page", 1, "size", 20));
                List<String> searchQueries =
                        log.queriesSince(mark, mysql.sample().reader());
                String mark2 = log.mark();
                HttpResponse<String> get = mysql.app()
                        .post(
                                BusinessDataPaths.GET,
                                mysql.referenceReader().token(),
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
        void silentTargetHoldsNoInternalConnection() {
            CountingDataSource internal = silentEnv.internal();
            CountingDataSource target = silentEnv.reads();
            internal.pairWith(target);
            internal.reset();
            target.reset();

            HttpResponse<String> response = definition(silentEnv, "src3", "CREATE");

            assertThat(response.statusCode()).as(response.body()).isEqualTo(503);
            assertThat(HttpTestClient.json(response)).containsEntry("code", "BUSINESS_TARGET_DB_UNAVAILABLE");
            assertThat(target.peerInUseAtBorrow()).as("対象DB を待つ間に内部DB を借りていない").isZero();
            assertThat(internal.inUse()).isZero();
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
        @DisplayName(
                "a search and a label read borrow the target once and run one statement, after the internal database")
        void connectionsPerRowsRequest(String kind, DatabaseProduct product) {
            Env env = envs.get(product);
            CountingDataSource internal = env.internal();
            CountingDataSource target = env.reads();
            internal.pairWith(target);
            env.app()
                    .post(
                            BusinessDataPaths.REFERENCE_ROWS,
                            env.referenceReader().token(),
                            rowsBody(env, kind));
            internal.reset();
            target.reset();

            HttpResponse<String> response;
            List<String> reached = null;
            if (product == DatabaseProduct.MYSQL) {
                try (StatementLog log = new StatementLog(env.sample().database())) {
                    String mark = log.mark();
                    response = env.app()
                            .post(
                                    BusinessDataPaths.REFERENCE_ROWS,
                                    env.referenceReader().token(),
                                    rowsBody(env, kind));
                    reached = log.queriesSince(mark, env.sample().reader());
                }
            } else {
                response = env.app()
                        .post(
                                BusinessDataPaths.REFERENCE_ROWS,
                                env.referenceReader().token(),
                                rowsBody(env, kind));
            }

            assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
            assertThat((List<Object>) HttpTestClient.json(response).get("rows")).isNotEmpty();
            assertThat(internal.peak()).as("内部DB の同時の最大").isEqualTo(1);
            assertThat(target.borrows()).as("対象DB の貸し出し").isEqualTo(1);
            assertThat(target.peerInUseAtBorrow())
                    .as("対象DB を借りるときに内部DB を借りていない")
                    .isZero();
            assertThat(internal.peerInUseAtBorrow())
                    .as("対象DB を借りている間に内部DB を借りない")
                    .isZero();
            assertThat(internal.inUse()).isZero();
            assertThat(target.inUse()).isZero();
            if (reached != null) {
                assertThat(reached.stream().filter(q -> q.startsWith("SELECT")).toList())
                        .as("件数の文を流さず1つだけ " + reached)
                        .hasSize(1);
            }
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(
                value = DatabaseProduct.class,
                names = {"POSTGRESQL", "MYSQL"})
        @DisplayName("check and countState use only the connection they are given and run one statement each")
        void checkAndCountStateUseTheGivenConnection(DatabaseProduct product) {
            Env env = envs.get(product);
            CountingDataSource target = env.reads();
            TableAccessResolution.Resolved source = (TableAccessResolution.Resolved) env.app()
                    .bean(TableAccessResolver.class)
                    .resolve(
                            env.referenceReader().userId(),
                            new TableQuery(env.sample().schema(), "src3", null));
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
        void silentTargetForRows() {
            CountingDataSource internal = silentEnv.internal();
            CountingDataSource target = silentEnv.reads();
            internal.pairWith(target);

            for (String kind : List.of("search", "label")) {
                internal.reset();
                target.reset();
                HttpResponse<String> response = silentEnv
                        .app()
                        .post(
                                BusinessDataPaths.REFERENCE_ROWS,
                                silentEnv.referenceReader().token(),
                                rowsBody(silentEnv, kind));

                assertThat(response.statusCode()).as(response.body()).isEqualTo(503);
                assertThat(HttpTestClient.json(response)).containsEntry("code", "BUSINESS_TARGET_DB_UNAVAILABLE");
                assertThat(target.peerInUseAtBorrow())
                        .as("対象DB を待つ間に内部DB を借りていない")
                        .isZero();
                assertThat(internal.inUse()).isZero();
            }
        }
    }

    /**
     * 保存前の参照の確かめが1要求で借りる接続の数（もとの {@code ReferenceWriteConnectionUsageIT}）。
     *
     * <p>MariaDB と内部DB の借りた回数は Build and Test で足した（U2 のコードのレビューの R-02、team.md の (j)）。ここで流す要求は、どれも
     * 監査に残る結果（作成・更新・削除の成功と、参照の拒否）で、内部DB を借りる回数は参照の数・成功か拒否か・DB の種類によらず 3 回
     * （実測）。監査の書き込みは確定の後の同期の受け取りで要求のスレッドの中で済むため、応答の後に数えれば決まった値になる。内部DB は
     * 同時に1本までしか借りないことと、応答の後に返していることも確かめる。読み取りと書き込みを組にして数えるため（要求ごとに組み直す）、
     * 内部DB の相手は数えない（内部DB と対象DB を同時に借りないことは {@code AbstractReferenceWriteIT} の T-G1・T-G2 が確かめる）。
     */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("checking references before saving")
    class ReferenceWrites {

        /**
         * 1要求の接続の数。
         *
         * @param status 状態コード
         * @param internal 内部DB を借りた回数
         * @param reads 対象DB の読み取りを借りた回数
         * @param writes 対象DB の書き込みを借りた回数
         * @param readInUseAtWrite 書き込みを借りた時点の読み取りの使用中の最大
         */
        private record Usage(int status, int internal, int reads, int writes, int readInUseAtWrite) {}

        private final AtomicInteger ids = new AtomicInteger(3_000);

        private static Map<String, String> values(String... pairs) {
            Map<String, String> values = new LinkedHashMap<>();
            for (int i = 0; i < pairs.length; i += 2) {
                values.put(pairs[i], pairs[i + 1]);
            }
            return values;
        }

        private Map<String, Object> body(Env env, String table) {
            Map<String, Object> body = env.sample().body(table);
            body.put(
                    "definitionId",
                    env.app()
                            .definitionId(
                                    env.referenceWriter().token(), env.sample().schema(), table));
            return body;
        }

        private Usage measure(
                Env env, String table, String method, Map<String, String> key, Map<String, String> values) {
            Map<String, Object> body = body(env, table);
            if (key != null) {
                body.put("key", key);
            }
            if (values != null) {
                body.put("values", values);
            }
            assertThat(env.internal().inUse()).as("要求の始まりに内部DB を借りていない").isZero();
            env.reads().pairWith(env.writes());
            env.internal().reset();
            env.reads().reset();
            env.writes().reset();
            HttpResponse<String> response = switch (method) {
                case "create" ->
                    env.app().post(BusinessDataPaths.ROWS, env.referenceWriter().token(), body);
                case "update" ->
                    env.app()
                            .patch(BusinessDataPaths.ROWS, env.referenceWriter().token(), body);
                default ->
                    env.app()
                            .post(
                                    BusinessDataPaths.DELETE,
                                    env.referenceWriter().token(),
                                    body);
            };
            assertThat(env.internal().peak()).as("内部DB の同時の最大").isLessThanOrEqualTo(1);
            assertThat(env.internal().inUse()).as("応答の後に内部DB を返している").isZero();
            assertThat(env.reads().inUse()).isZero();
            assertThat(env.writes().inUse()).isZero();
            return new Usage(
                    response.statusCode(),
                    env.internal().borrows(),
                    env.reads().borrows(),
                    env.writes().borrows(),
                    env.writes().peerInUseAtBorrow());
        }

        private String id() {
            return Integer.toString(ids.incrementAndGet());
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(
                value = DatabaseProduct.class,
                names = {"POSTGRESQL", "MYSQL", "MARIADB"})
        @DisplayName("0, 1, 3 and 5 references borrow 0 or 1 read and 1 write, never both at once")
        void createsBorrowAtMostOneRead(DatabaseProduct product) {
            Env env = envs.get(product);

            assertThat(measure(env, WS_MAIN, "create", null, values("id", id(), "name", "参照なし")))
                    .isEqualTo(new Usage(201, 3, 0, 1, 0));
            assertThat(measure(env, WS_MAIN, "create", null, values("id", id(), "ref", "V1")))
                    .isEqualTo(new Usage(201, 3, 1, 1, 0));
            assertThat(measure(env, WS_FIVE, "create", null, values("id", id(), "r1", "V1", "r2", "V2", "r3", "V3")))
                    .isEqualTo(new Usage(201, 3, 1, 1, 0));
            assertThat(measure(
                            env,
                            WS_FIVE,
                            "create",
                            null,
                            values("id", id(), "r1", "V1", "r2", "V2", "r3", "V3", "r4", "K1", "r5", "007")))
                    .isEqualTo(new Usage(201, 3, 1, 1, 0));
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(
                value = DatabaseProduct.class,
                names = {"POSTGRESQL", "MYSQL", "MARIADB"})
        @DisplayName("updates borrow one read for the previous row, rejections borrow no write and deletes no read")
        void updatesRejectionsAndDeletes(DatabaseProduct product) {
            Env env = envs.get(product);
            String base = id();
            env.sample().addObjects("INSERT INTO %s" + WS_MAIN + " (id, ref) VALUES (" + base + ", 'V1')");

            assertThat(measure(env, WS_MAIN, "update", Map.of("id", base), values("ref", "V1", "name", "x")))
                    .as("値の変わらない更新")
                    .isEqualTo(new Usage(200, 3, 1, 1, 0));
            assertThat(measure(env, WS_MAIN, "update", Map.of("id", base), values("ref", "V2")))
                    .as("値の変わった更新")
                    .isEqualTo(new Usage(200, 3, 1, 1, 0));
            assertThat(measure(env, WS_MAIN, "update", Map.of("id", base), values("name", "y")))
                    .as("参照の無い更新は今と同じ")
                    .isEqualTo(new Usage(200, 3, 0, 1, 0));
            assertThat(measure(env, WS_MAIN, "create", null, values("id", id(), "ref", "V9")))
                    .as("拒否は書き込みを借りない")
                    .isEqualTo(new Usage(409, 3, 1, 0, 0));
            assertThat(measure(env, WS_MAIN, "delete", Map.of("id", base), null))
                    .as("削除は ⑩ を通らない")
                    .isEqualTo(new Usage(200, 3, 0, 1, 0));
        }

        @Test
        @DisplayName("BR4.7: two required references to the same target count it with one statement (MySQL)")
        void sameTargetCountedOnce() {
            Env env = envs.get(DatabaseProduct.MYSQL);
            try (StatementLog log = new StatementLog(env.sample().database())) {
                String mark = log.mark();

                Usage usage =
                        measure(env, WS_REQ_TWO, "create", null, values("id", id(), "a", "M00001", "b", "M00002"));

                assertThat(usage).isEqualTo(new Usage(409, 3, 1, 0, 0));
                assertThat(log.queriesSince(mark, env.sample().reader()))
                        .filteredOn(q -> q.contains(W_MANY))
                        .as("TOO_MANY のため check を流さず、countState の文は1つ")
                        .hasSize(1);
            }
        }
    }
}
