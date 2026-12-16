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
import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.tableWithForeignKeys;
import static cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema.ITEM;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.CELL_MARK;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.LABEL_MARK;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.SRC_API;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.VALUE_MARK;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_MAIN;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_MM;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_SLOW;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.W_TGT;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.audit.testsupport.FailingAuditEventRepositoryConfig;
import cherry.mastersmith.audit.testsupport.FailingAuditEventRepositoryConfig.FailingAuditEventRepository;
import cherry.mastersmith.businessdata.domain.ReferenceCheckResult;
import cherry.mastersmith.businessdata.domain.ReferenceCountState;
import cherry.mastersmith.businessdata.domain.ReferenceValue;
import cherry.mastersmith.businessdata.domain.TableQuery;
import cherry.mastersmith.businessdata.service.BusinessDataReadService;
import cherry.mastersmith.businessdata.service.BusinessDataWriteService;
import cherry.mastersmith.businessdata.service.ReferenceLookup;
import cherry.mastersmith.businessdata.service.TableAccessResolution;
import cherry.mastersmith.businessdata.service.TableAccessResolver;
import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.RandomFieldMask;
import cherry.mastersmith.businessdata.testsupport.ReferenceTables;
import cherry.mastersmith.common.error.web.GlobalExceptionHandler;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.dsl.domain.DslForeignKey;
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
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 業務データの機能の漏えいの防止（team.md の「漏えい」、project.md の Forbidden。機能ごとの {@code SecretLeakIT}）。PostgreSQL の
 * コンテナ。メソッドの呼び出しの追跡（TRACE）を有効にして、成功と失敗の要求を流し、アプリのログと誤りの応答に、行の値・主キーの値・
 * 検索の値・参照の値・接続先・資格情報・例外のメッセージが無いことを確かめる。{@code TraceAspect} を外さず、本物の Spring の部品で流す
 * （既存の {@code *SecretLeakIT} と同じ形）。
 *
 * <p>段4（テストの見直し）で、見本のスキーマと2つのアプリ（対象DB へ向けたアプリと、接続を拒む番号へ向けたアプリ）をそれぞれ起こして
 * いた4つのクラスを、このクラスの組（{@link Nested}）にまとめた。見本のスキーマを1つ作って4つの組の表・ビュー・行を置き、書き込みの
 * アカウントと監査の保存を失敗させる部品（{@link FailingAuditEventRepositoryConfig}。{@link Writes} の監査の失敗の1要求のときだけ
 * 失敗させ、ほかは本物の保存の部品にそのまま渡す）を渡したアプリと、接続を拒む番号（コンテナの番号を閉じたホストの 1 番）へ向けた
 * アプリを1つずつ起こして、組の間で使い回す（読み取りの組の要求は書き込みの接続を使わない）。DSL は4つの組の表をすべて置いたもの
 * （{@code other} は {@link ReferenceWrites} の食い違いのため DSL だけに ghost のカラムを持つ）。ログの取り込みはクラス全体に1つで、
 * 各テストは自分の要求の前の位置からのログを見る（標準エラーはクラスの始めからのもの）。
 *
 * <ul>
 *   <li>{@link Reads}（もとの {@code BusinessDataSecretLeakIT}）: 読み取り（NFR4.2・NFR8.2、BR10.1〜BR10.3、NFR 設計のレビュー R-02）。
 *       一覧・詳細・400・404・503・PostgreSQL の 22P02 を起こす OTHER の値・不正な数と日付の文字を送る。
 *   <li>{@link Writes}（もとの {@code BusinessDataWriteSecretLeakIT}）: 書き込み（Intent 261016-business-data-views の U2、計画の Step 23、
 *       BR12.1〜BR12.4、NFR4.2・NFR8.4）。作成・更新・削除・一意と外部キーの違反（違反の後の確かめを通る）・CHECK の拒否・接続できない
 *       503・監査の書き込みの失敗・非検査の例外になる値（不正な数・日時の文字）を流し、ログのキーが決めた名前だけであることも確かめる。
 *   <li>{@link ReferenceReads}（もとの {@code ReferenceSecretLeakIT}）: 他テーブル参照の読み取り（Intent 261029-reference-lookup-cleanup
 *       の U1、Step 21、BR8.7・BR10.1・BR10.2・BR10.4・BR1.7、NFR1.5・NFR1.15、observability-design.md 2.1、他テーブル参照の必須の
 *       テスト (d)）。定義の選択肢・検索・ラベルの1件読み・{@code check}・{@code countState} の5つの経路と、接続できない（503
 *       UNAVAILABLE）・DSL と対象DB の食い違い（409 MISMATCH）・問い合わせの時間切れ（503 TIMEOUT）の失敗を流す。失敗の要求ごとに、
 *       {@link ReferenceLookup} のロガーの診断の WARN がちょうど1行、{@link GlobalExceptionHandler} の変換の WARN が1行で、どちらも値・
 *       メッセージを持たないこと、読み取りで監査の行が増えないことも確かめる。
 *   <li>{@link ReferenceWrites}（もとの {@code ReferenceWriteSecretLeakIT}）: 保存前の参照の確かめと診断の WARN の1行（Intent
 *       261029-reference-lookup-cleanup の U2、計画の Step 10、(d)、NFR1.30・NFR1.32、BR7.1、AC3.3.2）。架空の目印を参照の値・参照先の
 *       行・本文に入れ、成功・409・400・TIMEOUT・MISMATCH・UNAVAILABLE を流し、ログ・応答・監査の行に目印が無いことを確かめる。NFR1.32 は
 *       承認の場の読み方（observability-design.md「承認の場の決定」）のとおり、{@link BusinessDataWriteService} のロガーの診断の WARN が
 *       失敗ごとにちょうど1行（{@code purpose=REFERENCE}、{@code WRITE} の行が無い）、{@link GlobalExceptionHandler} のロガーの変換の
 *       WARN は別の1行として数える。拒否と 400 では診断の WARN を出さない。
 * </ul>
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
// 拡張の登録の順は、ログの取り込みを先、コンテナの実行環境の確かめを後にする（ExtensionOrderArchitectureTest）。
@ExtendWith({OutputCaptureExtension.class, ContainerRuntimeCheck.class})
class BusinessDataSecretLeakIT {

    private static final String ROOT_LOGGER = "cherry.mastersmith";

    /** ログの1行に共通のキー（キーと値で出すもの以外）。 */
    private static final List<String> COMMON_KEYS =
            List.of("timestamp", "level", "logger", "thread", "message", "traceId", "spanId");

    private final BusinessDataSampleSchema sample = new BusinessDataSampleSchema(DatabaseProduct.POSTGRESQL);

    private ReferenceTables tables;

    private BusinessDataTestApp app;

    private BusinessDataTestApp refused;

    private FailingAuditEventRepository failing;

    @BeforeAll
    void start(@TempDir Path dir) {
        sample.start();
        tables = new ReferenceTables(sample);
        // Writes: 違反と拒否を起こす表。
        sample.addObjects("CREATE TABLE %s" + Writes.LEAKY + " (id INTEGER NOT NULL PRIMARY KEY,"
                + " code VARCHAR(40) NULL UNIQUE, item_id INTEGER NULL REFERENCES %s" + ITEM + " (id),"
                + " qty INTEGER NULL CHECK (qty >= 0), at TIMESTAMP NULL, v VARCHAR(50) NULL)");
        sample.database()
                .execute("INSERT INTO " + sample.database().q(sample.schema()) + "." + Writes.LEAKY
                        + " (id, code) VALUES (" + Writes.KEY_MARK + ", '" + Writes.UNIQUE_MARK + "')");
        // ReferenceReads: 小さな参照先・参照元と、食い違い・時間切れを起こす表とビュー。
        tables.createApi();
        sample.addObjects(
                "CREATE TABLE %stgtghost (id INTEGER NOT NULL PRIMARY KEY, v VARCHAR(40) NULL)",
                "INSERT INTO %stgtghost (id, v) VALUES (1, '" + VALUE_MARK + "')",
                "CREATE VIEW %sslow_ref AS SELECT id, pg_sleep(8)::text AS v, l FROM %stgt",
                "CREATE TABLE %ssrc_ghost (id INTEGER NOT NULL PRIMARY KEY)",
                "CREATE TABLE %ssrc_slow (id INTEGER NOT NULL PRIMARY KEY)");
        // ReferenceWrites: 書き込みの組と、時間切れ・食い違いを起こす表と、目印の参照先の行。
        tables.createWrite();
        tables.createFailing();
        sample.addObjects("INSERT INTO %s" + W_TGT + " (id, v, l) VALUES (90, '" + ReferenceWrites.TARGET_MARK + "', '"
                + ReferenceWrites.TARGET_MARK + "')");
        DslModel model = model();
        // このクラスは時間を確かめない（漏えいだけを見る）。参照先の文の上限を既定の 5 秒から 1 秒にして、時間切れの失敗を早く起こす
        // （2巡目 段1。既定の上限での時間は BusinessDataReadTimeoutIT・BusinessDataWriteTimeoutIT が確かめる）。
        app = BusinessDataTestApp.start(
                dir.resolve("main"),
                sample.target(),
                sample.writer(),
                new Class<?>[] {FailingAuditEventRepositoryConfig.class},
                "--mastersmith.target-db.query-timeout.reference=1s");
        failing = app.bean(FailingAuditEventRepository.class);
        failing.mode(FailingAuditEventRepositoryConfig.Mode.NONE);
        app.installDsl(model);
        BusinessDataTestApp.Target target = sample.target();
        // 接続を拒む番号（コンテナの番号を閉じたホストの 1 番）へ向けたアプリ（503 の確かめ）。接続の待ちの上限は、設定が受け付ける最小の
        // 250ms にする（既定の 3 秒を待たない。2巡目 段1。既定の上限での時間は時間切れの結合テストが確かめる）。
        refused = BusinessDataTestApp.start(
                dir.resolve("refused"),
                new BusinessDataTestApp.Target(
                        target.product(),
                        target.host(),
                        1,
                        target.database(),
                        target.schema(),
                        target.user(),
                        target.password()),
                sample.writer(),
                new Class<?>[0],
                "--mastersmith.target-db.connect-timeout=250ms");
        refused.installDsl(model);
    }

    @AfterAll
    void stop() {
        try {
            if (refused != null) {
                refused.close();
            }
            if (app != null) {
                app.close();
            }
        } finally {
            sample.stop();
        }
    }

    private static DslTable lookupSource(String name, String column, OptionSource options) {
        return table(
                name,
                false,
                List.of("id"),
                column("id").dbType("int4").build(),
                column(column).form(FormPart.LOOKUP).options(options).build());
    }

    /** 4つの組の表をすべて置いた DSL。 */
    private DslModel model() {
        List<DslTable> extra = new ArrayList<>();
        extra.add(tableWithForeignKeys(
                Writes.LEAKY,
                List.of("id"),
                List.of(new DslForeignKey(List.of("item_id"), ITEM, List.of("id"))),
                column("id").dbType("int4").build(),
                // DSL では unique にしない（DB の制約の違反と、違反の後の確かめの経路を通す）。
                column("code").length(40).build(),
                column("item_id").dbType("int4").build(),
                column("qty").dbType("int4").build(),
                column("at").dbType("timestamp").build(),
                column("v").length(50).build()));
        extra.addAll(List.of(tables.apiTables()));
        extra.add(table(
                "tgtghost",
                false,
                List.of("id"),
                column("id").dbType("int4").build(),
                column("v").build(),
                column(ReferenceReads.GHOST).build()));
        extra.add(table(
                "slow_ref",
                true,
                List.of("id"),
                column("id").dbType("int4").build(),
                column("v").build(),
                column("l").build()));
        extra.add(lookupSource(
                "src_ghost",
                "pick",
                new OptionSource(
                        OptionSourceKind.LOOKUP,
                        List.of(),
                        "tgtghost",
                        "v",
                        null,
                        List.of(new LookupSearchItem("v", SearchOperator.EQUALS)),
                        List.of(new LookupListItem(ReferenceReads.GHOST, 1)))));
        extra.add(lookupSource(
                "src_slow",
                "pick",
                new OptionSource(
                        OptionSourceKind.LOOKUP,
                        List.of(),
                        "slow_ref",
                        "v",
                        null,
                        List.of(new LookupSearchItem("l", SearchOperator.CONTAINS)),
                        List.of(new LookupListItem("l", 1)))));
        extra.addAll(List.of(tables.failingTables()));
        return sample.model(extra.toArray(DslTable[]::new));
    }

    /** 1要求の応答と、その間のログ。 */
    private record Sent(HttpResponse<String> response, String logs) {

        List<Map<String, Object>> warns(Class<?> logger) {
            return JsonLogRecords.parse(logs).stream()
                    .filter(r -> logger.getName().equals(r.get("logger")))
                    .filter(r -> "WARN".equals(r.get("level")))
                    .toList();
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reads")
    class Reads {

        /** 検索の値の目印。 */
        private static final String SEARCH_MARK = "zz-leak-search-5e1f";

        /** 主キーの値の目印。 */
        private static final String KEY_MARK = "98765431";

        /** 要求のカラムの名前の目印（DSL に無い名前。応答にもログにも出ない）。 */
        private static final String NAME_MARK = "zz-leak-name-3c9d";

        /** OTHER の値の目印（uuid として読めない値。PostgreSQL の 22P02 の文に入る）。 */
        private static final String OTHER_MARK = "zz-leak-uuid-77ab";

        private Actor member;

        private Actor refusedMember;

        @BeforeAll
        void members() {
            member = app.reader(sample.settings(MainPermission.READ));
            refusedMember = refused.reader(sample.settings(MainPermission.READ));
        }

        @Test
        @DisplayName(
                "with TRACE, a long or odd name of a condition, a sort column or a key column is not echoed in the 400"
                        + " nor written to the logs (R-07)")
        void unknownNamesLeaveNoTrace(CapturedOutput output) {
            int offset = output.getOut().length();
            String longName = NAME_MARK + "n".repeat(60 * 1000);
            // 対象の名前の長さは Jackson の上限（50,000 文字）に収まる長さにする（主キーの対応表の名前）。
            String keyName = NAME_MARK + "k".repeat(40_000);
            String oddName = NAME_MARK + "'; DROP TABLE item; --";
            List<HttpResponse<String>> responses = new ArrayList<>();
            LoggingSystem logging = app.bean(LoggingSystem.class);
            logging.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            try {
                // 本文の上限は 64 KB のため、長い名前は 1 つの要求に 1 つだけ入れる。
                responses.add(app.post(
                        BusinessDataPaths.SEARCH,
                        member.token(),
                        sample.body("item", "conditions", List.of(Map.of("column", longName, "value", "x")))));
                responses.add(app.post(
                        BusinessDataPaths.SEARCH,
                        member.token(),
                        sample.body(
                                "item",
                                "conditions",
                                List.of(Map.of("column", oddName, "value", "x")),
                                "sort",
                                Map.of("column", oddName, "direction", "ASC"))));
                responses.add(app.post(
                        BusinessDataPaths.SEARCH,
                        member.token(),
                        sample.body("item", "sort", Map.of("column", longName, "direction", "ASC"))));
                responses.add(app.post(
                        BusinessDataPaths.GET,
                        member.token(),
                        sample.body("item", "key", Map.of("id", "1", keyName, "1"))));
                responses.add(app.post(
                        BusinessDataPaths.GET,
                        member.token(),
                        sample.body("item", "key", Map.of("id", "1", oddName, "1"))));
            } finally {
                logging.setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(400, 400, 400, 400, 400);
            for (HttpResponse<String> response : responses) {
                assertThat(response.body()).doesNotContain(NAME_MARK).hasSizeLessThan(4_000);
                assertThat(HttpTestClient.json(response)).containsKey("fieldErrors");
            }
            assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("BusinessDataReadController#");
            assertThat(logs).doesNotContain(NAME_MARK);
        }

        @Test
        @DisplayName("with TRACE, list, detail, 400, 404, 503 and 22P02 leak no value, connection or exception message")
        void nothingLeaks(CapturedOutput output) {
            int offset = output.getOut().length();
            List<HttpResponse<String>> errors = new ArrayList<>();
            HttpResponse<String> list;
            HttpResponse<String> detail;
            LoggingSystem logging = app.bean(LoggingSystem.class);
            logging.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            try {
                list = app.post(
                        BusinessDataPaths.SEARCH,
                        member.token(),
                        sample.body(
                                "item",
                                "conditions",
                                List.of(Map.of("column", "name", "value", SEARCH_MARK)),
                                "page",
                                1,
                                "size",
                                20));
                app.post(BusinessDataPaths.SEARCH, member.token(), sample.body("item", "page", 1, "size", 20));
                detail = app.post(BusinessDataPaths.GET, member.token(), sample.body("item", "key", Map.of("id", "1")));
                errors.add(app.post(
                        BusinessDataPaths.SEARCH,
                        member.token(),
                        sample.body(
                                "item", "conditions", List.of(Map.of("column", "id", "value", SEARCH_MARK + "12a")))));
                errors.add(app.post(
                        BusinessDataPaths.SEARCH,
                        member.token(),
                        sample.body(
                                "item",
                                "conditions",
                                List.of(Map.of("column", "price", "from", "1e5" + SEARCH_MARK, "to", "2026-13-01")))));
                errors.add(app.post(
                        BusinessDataPaths.GET, member.token(), sample.body("item", "key", Map.of("id", KEY_MARK))));
                errors.add(app.post(
                        BusinessDataPaths.SEARCH,
                        member.token(),
                        sample.body("item", "conditions", List.of(Map.of("column", "tag", "value", OTHER_MARK)))));
                errors.add(refused.post(BusinessDataPaths.SEARCH, refusedMember.token(), sample.body("item")));
                errors.add(refused.post(
                        BusinessDataPaths.GET,
                        refusedMember.token(),
                        sample.body("item", "key", Map.of("id", KEY_MARK))));
            } finally {
                logging.setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(list.statusCode()).as(list.body()).isEqualTo(200);
            assertThat(detail.statusCode()).as(detail.body()).isEqualTo(200);
            assertThat(detail.body()).as("応答は値を返す").contains(BusinessDataSampleSchema.SECRET_NAME);
            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(400, 400, 404, 400, 503, 503);
            assertThat(HttpTestClient.json(errors.get(3)))
                    .as("22P02 は値を出さずに 400")
                    .doesNotContainKey("fieldErrors");
            for (HttpResponse<String> error : errors) {
                // 8 桁の数字の目印が乱数のトレースID と type の URL の番号に偶然に当たらないよう、伏せてから確かめる（U3 の B6、N-32）。
                assertThat(RandomFieldMask.mask(error.body()))
                        .doesNotContain(SEARCH_MARK)
                        .doesNotContain(KEY_MARK)
                        .doesNotContain(OTHER_MARK)
                        .doesNotContain(sample.reader())
                        .doesNotContain("jdbc:")
                        .doesNotContain("Exception");
            }
            assertThat(logs)
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("BusinessDataReadService#", "RowSqlExecutor#", "BusinessDataReadController#");
            assertThat(logs).as("Done を通る戻り値は型の名前だけ").contains("Done[valueType=");
            JsonLogRecords.assertContainsNoSecret(
                    RandomFieldMask.mask(logs),
                    BusinessDataSampleSchema.SECRET_NAME,
                    "ノート",
                    SEARCH_MARK,
                    KEY_MARK,
                    OTHER_MARK,
                    sample.reader(),
                    sample.readerPassword(),
                    sample.target().host() + ":" + sample.target().port(),
                    "jdbc:postgresql",
                    "invalid input syntax");
            List<Map<String, Object>> warns = JsonLogRecords.parse(
                            output.getOut().substring(offset))
                    .stream()
                    .filter(r -> BusinessDataReadService.class.getName().equals(r.get("logger")))
                    .filter(r -> "WARN".equals(r.get("level")))
                    .toList();
            assertThat(warns).as("22P02 と 503 の2つで WARN").hasSizeGreaterThanOrEqualTo(3);
            assertThat(warns).allSatisfy(record -> {
                assertThat(record).doesNotContainKey("exception");
                assertThat(record.keySet())
                        .filteredOn(key -> !COMMON_KEYS.contains(key))
                        .containsOnly("purpose", "reason", "sqlState", "vendorCode", "exceptionClass");
            });
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("writes")
    class Writes {

        /** 違反と拒否を起こす表。 */
        static final String LEAKY = "leaky";

        /** 主キーの値の目印。 */
        static final String KEY_MARK = "97531864";

        /** 一意の値の目印（DB の一意の制約にだけ当たる）。 */
        static final String UNIQUE_MARK = "zz-leak-unique-4d70";

        /** 値の目印。 */
        private static final String VALUE_MARK = "zz-leak-value-81c2";

        /** 要求のカラムの名前の目印（DSL に無い名前。応答にもログにも出ない）。 */
        private static final String NAME_MARK = "zz-leak-name-6b14";

        private Actor member;

        private Actor refusedMember;

        @BeforeAll
        void members() {
            member = app.reader(settings());
            refusedMember = refused.reader(settings());
        }

        private Map<PermissionTarget, PermissionValues> settings() {
            Map<PermissionTarget, PermissionValues> settings = new LinkedHashMap<>();
            settings.put(
                    PermissionTarget.schema(sample.schema()), new PermissionValues(MainPermission.FULL, true, true));
            return settings;
        }

        private Map<String, Object> body(BusinessDataTestApp target, Actor actor) {
            Map<String, Object> body = sample.body(LEAKY);
            body.put("definitionId", target.definitionId(actor.token(), sample.schema(), LEAKY));
            return body;
        }

        private HttpResponse<String> create(Map<String, String> values) {
            Map<String, Object> body = body(app, member);
            body.put("values", values);
            return app.post(BusinessDataPaths.ROWS, member.token(), body);
        }

        @Test
        @DisplayName("with TRACE, writes, violations, rejections, 503 and audit failures leak no value, key or message")
        void nothingLeaks(CapturedOutput output) {
            int offset = output.getOut().length();
            List<HttpResponse<String>> successes = new ArrayList<>();
            List<HttpResponse<String>> errors = new ArrayList<>();
            LoggingSystem logging = app.bean(LoggingSystem.class);
            logging.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            refused.bean(LoggingSystem.class).setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            try {
                successes.add(create(Map.of("id", "1" + KEY_MARK.substring(1), "v", VALUE_MARK)));
                Map<String, Object> update = body(app, member);
                update.put("key", Map.of("id", "1" + KEY_MARK.substring(1)));
                update.put("values", Map.of("v", VALUE_MARK + "-u"));
                successes.add(app.patch(BusinessDataPaths.ROWS, member.token(), update));
                Map<String, Object> delete = body(app, member);
                delete.put("key", Map.of("id", "1" + KEY_MARK.substring(1)));
                successes.add(app.post(BusinessDataPaths.DELETE, member.token(), delete));
                // 一意の違反（主キーと DB の一意の制約）。違反の後の確かめを通る。
                errors.add(create(Map.of("id", KEY_MARK, "v", VALUE_MARK)));
                errors.add(create(Map.of("id", "2" + KEY_MARK.substring(1), "code", UNIQUE_MARK)));
                // 外部キーの違反と CHECK の拒否。
                errors.add(create(Map.of("id", "3" + KEY_MARK.substring(1), "item_id", KEY_MARK)));
                errors.add(create(Map.of("id", "4" + KEY_MARK.substring(1), "qty", "-" + KEY_MARK)));
                // 非検査の例外になりうる値（不正な数・日時の文字）。
                errors.add(create(Map.of("id", VALUE_MARK)));
                errors.add(create(Map.of("id", "5" + KEY_MARK.substring(1), "at", "2026-13-45T" + VALUE_MARK)));
                // 接続できない対象DB。
                Map<String, Object> refusedBody = body(refused, refusedMember);
                refusedBody.put("values", Map.of("id", KEY_MARK, "v", VALUE_MARK));
                errors.add(refused.post(BusinessDataPaths.ROWS, refusedMember.token(), refusedBody));
                // 監査の書き込みの失敗（操作は成功）。
                failing.mode(FailingAuditEventRepositoryConfig.Mode.APPEND_FAILURE);
                try {
                    successes.add(create(Map.of("id", "6" + KEY_MARK.substring(1), "v", VALUE_MARK)));
                } finally {
                    failing.mode(FailingAuditEventRepositoryConfig.Mode.NONE);
                }
            } finally {
                logging.setLogLevel(ROOT_LOGGER, null);
                refused.bean(LoggingSystem.class).setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(successes).extracting(HttpResponse::statusCode).containsExactly(201, 200, 200, 201);
            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(409, 409, 409, 409, 400, 400, 503);
            for (HttpResponse<String> error : errors) {
                // 8 桁の数字の目印が乱数のトレースID と type の URL の番号に偶然に当たらないよう、伏せてから確かめる（U3 の B6、N-32）。
                assertThat(RandomFieldMask.mask(error.body()))
                        .doesNotContain(VALUE_MARK)
                        .doesNotContain(KEY_MARK)
                        .doesNotContain(UNIQUE_MARK)
                        .doesNotContain(sample.writer().user())
                        .doesNotContain("jdbc:")
                        .doesNotContain("Exception")
                        .doesNotContain("duplicate key");
            }
            for (HttpResponse<String> success : successes) {
                assertThat(success.body()).doesNotContain(VALUE_MARK);
            }
            assertThat(logs)
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("BusinessDataWriteService#", "RowSqlExecutor#", "BusinessDataWriteController#");
            JsonLogRecords.assertContainsNoSecret(
                    RandomFieldMask.mask(logs),
                    VALUE_MARK,
                    KEY_MARK,
                    KEY_MARK.substring(1),
                    UNIQUE_MARK,
                    sample.writer().user(),
                    sample.writer().password(),
                    sample.readerPassword(),
                    sample.target().host() + ":" + sample.target().port(),
                    "jdbc:postgresql",
                    "duplicate key value",
                    "violates",
                    "Key (");
            List<Map<String, Object>> warns = JsonLogRecords.parse(
                            output.getOut().substring(offset))
                    .stream()
                    .filter(r -> BusinessDataWriteService.class.getName().equals(r.get("logger")))
                    .filter(r -> "WARN".equals(r.get("level")))
                    .toList();
            assertThat(warns).as("CHECK と 503 で WARN").hasSizeGreaterThanOrEqualTo(2);
            assertThat(warns).allSatisfy(record -> {
                assertThat(record).doesNotContainKey("exception");
                assertThat(record.keySet())
                        .filteredOn(key -> !COMMON_KEYS.contains(key))
                        .containsOnly("purpose", "stage", "reason", "sqlState", "vendorCode", "exceptionClass");
            });
        }

        @Test
        @DisplayName("with TRACE, a long or odd name in values that is not in the DSL is not echoed in the 400"
                + " nor written to the logs (decision on B3-first-half item 1)")
        void unknownValueNamesLeaveNoTrace(CapturedOutput output) {
            int offset = output.getOut().length();
            // 値の対応表の名前は Jackson の名前の長さの上限（50,000 文字）に収まる長さにする。
            String longName = NAME_MARK + "n".repeat(40_000);
            String oddName = NAME_MARK + "`; DROP TABLE " + LEAKY + "; --\n";
            List<HttpResponse<String>> responses = new ArrayList<>();
            LoggingSystem logging = app.bean(LoggingSystem.class);
            logging.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            try {
                responses.add(create(Map.of("id", "7" + KEY_MARK.substring(1), longName, "x")));
                responses.add(create(Map.of("id", "8" + KEY_MARK.substring(1), oddName, "x")));
                Map<String, Object> update = body(app, member);
                update.put("key", Map.of("id", KEY_MARK));
                update.put("values", Map.of(longName, "x"));
                responses.add(app.patch(BusinessDataPaths.ROWS, member.token(), update));
            } finally {
                logging.setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(400, 400, 400);
            for (HttpResponse<String> response : responses) {
                assertThat(response.body()).doesNotContain(NAME_MARK).hasSizeLessThan(4_000);
                assertThat(HttpTestClient.json(response)).containsKey("fieldErrors");
            }
            assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("BusinessDataWriteController#");
            assertThat(logs).doesNotContain(NAME_MARK);
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reading reference targets")
    class ReferenceReads {

        /** 対象DB に無い一覧の列（DSL と対象DB の食い違い）。 */
        static final String GHOST = "ghost";

        /** 検索の値の目印（要求に送るだけで、どの行にも当たらない）。 */
        private static final String QUERY_MARK = "zz-ref-query-0d6e";

        private Actor member;

        private Actor refusedMember;

        @BeforeAll
        void members() {
            member = app.reader(tables.apiSettings(Map.of()));
            refusedMember = refused.reader(tables.apiSettings(Map.of()));
        }

        private HttpResponse<String> rows(BusinessDataTestApp target, Actor actor, Map<String, Object> body) {
            return target.post(BusinessDataPaths.REFERENCE_ROWS, actor.token(), body);
        }

        private Map<String, Object> search(String table, String column, String value) {
            return sample.body(
                    table,
                    "column",
                    "pick",
                    "conditions",
                    List.of(Map.of("column", column, "value", value)),
                    "page",
                    1);
        }

        private long auditRows() {
            return app.bean(JdbcTemplate.class).queryForObject("SELECT COUNT(*) FROM audit_events", Long.class);
        }

        /** 1つの失敗の要求の後のログから、2つのロガーの WARN を数える。 */
        private static void assertOneWarningEach(String segment, String label) {
            List<Map<String, Object>> records = JsonLogRecords.parse(segment);
            List<Map<String, Object>> diagnostics = records.stream()
                    .filter(r -> ReferenceLookup.class.getName().equals(r.get("logger")))
                    .filter(r -> "WARN".equals(r.get("level")))
                    .toList();
            List<Map<String, Object>> conversions = records.stream()
                    .filter(r -> GlobalExceptionHandler.class.getName().equals(r.get("logger")))
                    .filter(r -> "WARN".equals(r.get("level")))
                    .toList();
            assertThat(diagnostics).as(label + " の診断の WARN").hasSize(1);
            assertThat(conversions).as(label + " の変換の WARN").hasSize(1);
            assertThat(diagnostics.get(0)).doesNotContainKey("exception");
            assertThat(diagnostics.get(0).keySet())
                    .filteredOn(key -> !COMMON_KEYS.contains(key))
                    .containsAnyOf("purpose", "reason")
                    .isSubsetOf("purpose", "reason", "sqlState", "vendorCode", "exceptionClass", "budgetExceeded");
            assertThat(conversions.get(0)).doesNotContainKey("exception");
        }

        @Test
        @DisplayName("with TRACE, the five read paths and the failures leak no value, label, cell, query or message")
        void nothingLeaks(CapturedOutput output) {
            int offset = output.getOut().length();
            long auditBefore = auditRows();
            List<HttpResponse<String>> successes = new ArrayList<>();
            List<HttpResponse<String>> errors = new ArrayList<>();
            List<String> failureSegments = new ArrayList<>();
            LoggingSystem logging = app.bean(LoggingSystem.class);
            logging.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            refused.bean(LoggingSystem.class).setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            ReferenceCheckResult checked;
            ReferenceCountState counted;
            try {
                successes.add(app.post(
                        BusinessDataPaths.DEFINITION, member.token(), sample.body(SRC_API, "purpose", "CREATE")));
                successes.add(rows(app, member, search(SRC_API, "s", ReferenceTables.SEARCH_MARK)));
                successes.add(rows(app, member, search(SRC_API, "s", QUERY_MARK)));
                successes.add(rows(app, member, sample.body(SRC_API, "column", "ref", "value", VALUE_MARK)));
                TableAccessResolution.Resolved source =
                        (TableAccessResolution.Resolved) app.bean(TableAccessResolver.class)
                                .resolve(member.userId(), new TableQuery(sample.schema(), SRC_API, null));
                ReferenceLookup lookup = app.bean(ReferenceLookup.class);
                TargetReadOutcome<ReferenceCheckResult> check = app.bean(TargetReadAccess.class)
                        .withRead(
                                ReadPurpose.REFERENCE,
                                session -> lookup.check(source, "ref", new ReferenceValue(VALUE_MARK), session));
                TargetReadOutcome<ReferenceCountState> count = app.bean(TargetReadAccess.class)
                        .withRead(ReadPurpose.REFERENCE, session -> lookup.countState(source, "ref", session));
                checked = ((TargetReadOutcome.Done<ReferenceCheckResult>) check).value();
                counted = ((TargetReadOutcome.Done<ReferenceCountState>) count).value();

                List<Runnable> failures = List.of(
                        () -> errors.add(refused.post(
                                BusinessDataPaths.DEFINITION,
                                refusedMember.token(),
                                sample.body(SRC_API, "purpose", "UPDATE"))),
                        () -> errors.add(rows(refused, refusedMember, search(SRC_API, "s", QUERY_MARK))),
                        () -> errors.add(rows(
                                refused, refusedMember, sample.body(SRC_API, "column", "ref", "value", VALUE_MARK))),
                        () -> errors.add(rows(app, member, search("src_ghost", "v", VALUE_MARK))),
                        () -> errors.add(
                                rows(app, member, sample.body("src_ghost", "column", "pick", "value", QUERY_MARK))),
                        () -> errors.add(rows(app, member, search("src_slow", "l", QUERY_MARK))));
                for (Runnable failure : failures) {
                    int start = output.getOut().length();
                    failure.run();
                    failureSegments.add(output.getOut().substring(start));
                }
            } finally {
                logging.setLogLevel(ROOT_LOGGER, null);
                refused.bean(LoggingSystem.class).setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(offset) + output.getErr();

            assertThat(successes).extracting(HttpResponse::statusCode).containsExactly(200, 200, 200, 200);
            assertThat(successes.get(1).body()).contains(VALUE_MARK, LABEL_MARK, CELL_MARK);
            assertThat(checked).isEqualTo(new ReferenceCheckResult.Found());
            assertThat(counted).isEqualTo(new ReferenceCountState.Available());
            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(503, 503, 503, 409, 409, 503);
            assertThat(errors)
                    .extracting(r -> HttpTestClient.json(r).get("code"))
                    .containsExactly(
                            "BUSINESS_TARGET_DB_UNAVAILABLE",
                            "BUSINESS_TARGET_DB_UNAVAILABLE",
                            "BUSINESS_TARGET_DB_UNAVAILABLE",
                            "BUSINESS_TARGET_DB_MISMATCH",
                            "BUSINESS_TARGET_DB_MISMATCH",
                            "BUSINESS_TARGET_DB_TIMEOUT");
            for (HttpResponse<String> error : errors) {
                assertThat(error.body())
                        .doesNotContain(VALUE_MARK)
                        .doesNotContain(QUERY_MARK)
                        .doesNotContain(GHOST)
                        .doesNotContain(sample.reader())
                        .doesNotContain("jdbc:")
                        .doesNotContain("Exception")
                        .doesNotContain("canceling statement");
            }
            assertThat(logs)
                    .as("メソッドの呼び出しの追跡が有効")
                    .contains("ReferenceLookup#", "RowSqlExecutor#", "BusinessDataReadController#");
            JsonLogRecords.assertContainsNoSecret(
                    logs,
                    VALUE_MARK,
                    LABEL_MARK,
                    CELL_MARK,
                    ReferenceTables.SEARCH_MARK,
                    QUERY_MARK,
                    sample.readerPassword(),
                    sample.target().host() + ":" + sample.target().port(),
                    "jdbc:postgresql",
                    "canceling statement",
                    "does not exist\"",
                    "column \"" + GHOST);
            for (int i = 0; i < failureSegments.size(); i++) {
                assertOneWarningEach(failureSegments.get(i), "失敗 " + i);
            }
            assertThat(auditRows()).as("読み取りは監査に残さない（BR1.7）").isEqualTo(auditBefore);
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("checking references before saving")
    class ReferenceWrites {

        /** 参照先の行の値の目印。 */
        static final String TARGET_MARK = "zz-refw-target-3f81";

        /** 本文の参照の値の目印（参照先に無い）。 */
        private static final String BODY_MARK = "zz-refw-body-a24e";

        /** 診断の WARN に出してよいキー。 */
        private static final List<String> DIAGNOSTIC_KEYS =
                List.of("purpose", "stage", "reason", "sqlState", "vendorCode", "exceptionClass", "budgetExceeded");

        private Actor member;

        private Actor refusedMember;

        private int nextId = 5_000;

        @BeforeAll
        void members() {
            member = app.reader(tables.writeSettings(Map.of()));
            refusedMember = refused.reader(tables.writeSettings(Map.of()));
        }

        private HttpResponse<String> create(
                BusinessDataTestApp target, Actor actor, String table, Map<String, String> values) {
            Map<String, Object> body = sample.body(table);
            body.put("definitionId", target.definitionId(actor.token(), sample.schema(), table));
            body.put("values", values);
            return target.post(BusinessDataPaths.ROWS, actor.token(), body);
        }

        private static Map<String, String> values(String... pairs) {
            Map<String, String> values = new LinkedHashMap<>();
            for (int i = 0; i < pairs.length; i += 2) {
                values.put(pairs[i], pairs[i + 1]);
            }
            return values;
        }

        private String id() {
            return Integer.toString(++nextId);
        }

        private static Sent send(CapturedOutput output, Supplier<HttpResponse<String>> request) {
            int offset = output.getOut().length();
            HttpResponse<String> response = request.get();
            return new Sent(response, output.getOut().substring(offset));
        }

        @Test
        @DisplayName("with TRACE, checks leak no reference value and each failure logs exactly one diagnostic warning")
        void nothingLeaksAndOneWarning(CapturedOutput output) {
            LoggingSystem logging = app.bean(LoggingSystem.class);
            LoggingSystem refusedLogging = refused.bean(LoggingSystem.class);
            logging.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            refusedLogging.setLogLevel(ROOT_LOGGER, LogLevel.TRACE);
            int start = output.getOut().length();
            List<Sent> rejections = new ArrayList<>();
            List<Sent> failures = new ArrayList<>();
            Sent success;
            try {
                success = send(output, () -> create(app, member, WS_MAIN, values("id", id(), "ref", TARGET_MARK)));
                rejections.add(send(output, () -> create(app, member, WS_MAIN, values("id", id(), "ref", BODY_MARK))));
                rejections.add(
                        send(output, () -> create(app, member, WS_MAIN, values("id", BODY_MARK, "ref", BODY_MARK))));
                failures.add(send(output, () -> create(app, member, WS_SLOW, values("id", id(), "a", BODY_MARK))));
                failures.add(send(output, () -> create(app, member, WS_MM, values("id", id(), "m", BODY_MARK))));
                failures.add(send(
                        output, () -> create(refused, refusedMember, WS_MAIN, values("id", id(), "ref", BODY_MARK))));
            } finally {
                logging.setLogLevel(ROOT_LOGGER, null);
                refusedLogging.setLogLevel(ROOT_LOGGER, null);
            }
            String logs = output.getOut().substring(start) + output.getErr();

            assertThat(success.response().statusCode())
                    .as(success.response().body())
                    .isEqualTo(201);
            assertThat(rejections).extracting(s -> s.response().statusCode()).containsExactly(409, 400);
            assertThat(failures).extracting(s -> s.response().statusCode()).containsExactly(503, 409, 503);
            assertThat(logs).as("メソッドの呼び出しの追跡が有効").contains("BusinessDataWriteService#", "ReferenceLookup#");
            for (Sent sent : List.of(
                    success, rejections.get(0), rejections.get(1), failures.get(0), failures.get(1), failures.get(2))) {
                assertThat(RandomFieldMask.mask(sent.response().body()))
                        .doesNotContain(TARGET_MARK)
                        .doesNotContain(BODY_MARK)
                        .doesNotContain("Exception")
                        .doesNotContain("jdbc:");
            }
            JsonLogRecords.assertContainsNoSecret(
                    RandomFieldMask.mask(logs),
                    TARGET_MARK,
                    BODY_MARK,
                    sample.writer().user(),
                    sample.writer().password(),
                    sample.readerPassword(),
                    sample.target().host() + ":" + sample.target().port(),
                    "jdbc:postgresql",
                    "canceling statement");
            assertThat(success.warns(BusinessDataWriteService.class)).isEmpty();
            for (Sent sent : rejections) {
                assertThat(sent.warns(BusinessDataWriteService.class))
                        .as("拒否と 400 は診断の WARN を出さない")
                        .isEmpty();
            }
            for (Sent sent : failures) {
                assertThat(sent.warns(BusinessDataWriteService.class))
                        .singleElement()
                        .satisfies(record -> {
                            assertThat(record)
                                    .containsEntry("purpose", "REFERENCE")
                                    .doesNotContainKey("exception");
                            assertThat(record.keySet())
                                    .filteredOn(key -> !COMMON_KEYS.contains(key))
                                    .isSubsetOf(DIAGNOSTIC_KEYS)
                                    .contains("purpose", "stage", "reason", "budgetExceeded");
                        });
                assertThat(sent.warns(GlobalExceptionHandler.class))
                        .as("変換の WARN は既存の別の1行")
                        .hasSize(1);
            }
            assertThat(failures.get(0).warns(BusinessDataWriteService.class).getFirst())
                    .containsEntry("stage", "CHECK")
                    .containsEntry("reason", "TIMEOUT");
            assertThat(failures.get(1).warns(BusinessDataWriteService.class).getFirst())
                    .containsEntry("reason", "MISMATCH");
            assertThat(failures.get(2).warns(BusinessDataWriteService.class).getFirst())
                    .containsEntry("stage", "BORROW")
                    .containsEntry("reason", "UNAVAILABLE");
            JdbcTemplate jdbc = app.bean(JdbcTemplate.class);
            List<Map<String, Object>> audits = jdbc.queryForList("SELECT * FROM audit_events");
            assertThat(audits.toString()).doesNotContain(TARGET_MARK).doesNotContain(BODY_MARK);
        }
    }
}
