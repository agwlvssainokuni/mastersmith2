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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.CountingDataSource;
import cherry.mastersmith.businessdata.testsupport.CountingDataSourceConfig;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * 適用中の DSL に無い名前（スキーマ・テーブル・並べ替えの列・検索の列・主キーの列）を送った読み取りの要求は、対象DB に一度も届かずに
 * 拒否される（Intent 261025-deps-perf-carryover の FR3.7 R-02。前の Intent のコードのレビューで「認可の表に、DSL に無い名前の確かめが
 * 無い」と指摘された欠けを足す。本番のコードは変えず、既に正しい動作を確かめる）。名前の照合と DSL の有無の判定は対象DB の接続を借りる前
 * （SQL を組み立てる前）に終わり、製品に依らないため PostgreSQL だけで流す。
 *
 * <ul>
 *   <li>DSL に無いスキーマ・テーブル: 404 {@code BUSINESS_TABLE_NOT_FOUND}（3本の API のすべて）
 *   <li>DSL が適用されていない: 404 {@code BUSINESS_DSL_NOT_APPLIED}（3本の API のすべて）
 *   <li>DSL に無い並べ替えの列・検索の列・主キーの列: 400 {@code VALIDATION_FAILED}
 * </ul>
 *
 * <p>名前には {@code '}・{@code ;}・{@code "}・バッククォート・改行・{@code --} を含める。「対象DB に問い合わせが出ない」は、対象DB の
 * 接続を貸す部品（{@link CountingDataSource}）が借りた回数 0 で確かめる（文を作る部品は接続を借りてからしか文を作れないため、借りない
 * ことは文を出さないことと同じ）。最後に、正しい要求で借りた回数が 1 になる（数える部品が働いている）ことも確かめる。
 *
 * <p>長い名前・変わった名前が 400 の応答に写らず、ログにも出ないこと（{@link #longOrOddNamesLeaveNoTrace(CapturedOutput)}）は、もとは
 * {@code BusinessDataSecretLeakIT.Reads#unknownNamesLeaveNoTrace} で確かめていたもの（3巡目 伏せ字で移した）。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
// 拡張の登録の順は、ログの取り込みを先、コンテナの実行環境の確かめを後にする（ExtensionOrderArchitectureTest）。
@ExtendWith({OutputCaptureExtension.class, ContainerRuntimeCheck.class})
class BusinessDataUnknownNamesIT {

    /** メソッドの呼び出しの追跡（TRACE）を切り替えるロガー。 */
    private static final String ROOT_LOGGER = "cherry.mastersmith";

    /** 要求のカラムの名前の目印（DSL に無い名前。応答にもログにも出ない）。 */
    private static final String NAME_MARK = "zz-leak-name-3c9d";

    /** 引用符・{@code ;}・{@code --}・バッククォート・改行を含む、DSL に無い名前。 */
    private static final List<String> NAMES = List.of(
            "no_such",
            "no'such",
            "no;such",
            "no\"such",
            "no`such",
            "no\nsuch",
            "no--such",
            "x'; DROP TABLE item; --",
            "../item",
            "ITEM ");

    /** 環境（DSL を適用したアプリと、適用していないアプリ）。 */
    private record Env(
            BusinessDataSampleSchema sample,
            BusinessDataTestApp app,
            Actor member,
            BusinessDataTestApp noDslApp,
            Actor noDslMember) {}

    private Env env;

    @BeforeAll
    void start(@TempDir Path dir) {
        BusinessDataSampleSchema sample = new BusinessDataSampleSchema(DatabaseProduct.POSTGRESQL);
        sample.start();
        BusinessDataTestApp app = BusinessDataTestApp.start(
                dir.resolve("main"), sample.target(), new Class<?>[] {CountingDataSourceConfig.class});
        app.installDsl(sample.model());
        BusinessDataTestApp noDslApp = BusinessDataTestApp.start(dir.resolve("nodsl"), sample.target());
        env = new Env(
                sample,
                app,
                app.reader(sample.settings(MainPermission.READ)),
                noDslApp,
                noDslApp.reader(sample.settings(MainPermission.READ)));
    }

    @AfterAll
    void stop() {
        if (env == null) {
            return;
        }
        try {
            env.noDslApp().close();
            env.app().close();
        } finally {
            env.sample().stop();
        }
    }

    private static CountingDataSource target(BusinessDataTestApp app) {
        return (CountingDataSource) app.bean("targetDataSource", DataSource.class);
    }

    private static Map<String, Object> body(String schema, String table, Object... extra) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("schema", schema);
        body.put("table", table);
        for (int i = 0; i < extra.length; i += 2) {
            body.put((String) extra[i], extra[i + 1]);
        }
        return body;
    }

    /** 3本の API に同じ表・スキーマの名前で送る。 */
    private static List<HttpResponse<String>> threeApis(
            BusinessDataTestApp app, Actor member, String schema, String table) {
        return List.of(
                app.post(BusinessDataPaths.DEFINITION, member.token(), body(schema, table)),
                app.post(BusinessDataPaths.SEARCH, member.token(), body(schema, table, "page", 1, "size", 20)),
                app.post(BusinessDataPaths.GET, member.token(), body(schema, table, "key", Map.of("id", "1"))));
    }

    private static void assertProblems(List<HttpResponse<String>> responses, int status, String code) {
        for (HttpResponse<String> response : responses) {
            assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
            assertThat(HttpTestClient.json(response)).containsEntry("code", code);
        }
    }

    @Test
    @DisplayName("names outside the applied DSL are 404 or 400 and never reach the target database: a schema, a table,"
            + " a sort column, a search column and a key column")
    void unknownNamesAreRejectedBeforeTheTargetDatabase() {
        String schema = env.sample().schema();
        CountingDataSource counter = target(env.app());
        counter.reset();

        for (String name : NAMES) {
            assertProblems(
                    threeApis(env.app(), env.member(), name, BusinessDataSampleSchema.ITEM),
                    404,
                    "BUSINESS_TABLE_NOT_FOUND");
            assertProblems(threeApis(env.app(), env.member(), schema, name), 404, "BUSINESS_TABLE_NOT_FOUND");
            HttpResponse<String> sort = env.app()
                    .post(
                            BusinessDataPaths.SEARCH,
                            env.member().token(),
                            body(
                                    schema,
                                    BusinessDataSampleSchema.ITEM,
                                    "sort",
                                    Map.of("column", name, "direction", "ASC")));
            HttpResponse<String> search = env.app()
                    .post(
                            BusinessDataPaths.SEARCH,
                            env.member().token(),
                            body(
                                    schema,
                                    BusinessDataSampleSchema.ITEM,
                                    "conditions",
                                    List.of(Map.of("column", name, "value", "x"))));
            HttpResponse<String> key = env.app()
                    .post(
                            BusinessDataPaths.GET,
                            env.member().token(),
                            body(schema, BusinessDataSampleSchema.ITEM, "key", Map.of("id", "1", name, "1")));
            assertProblems(List.of(sort, search, key), 400, "VALIDATION_FAILED");
        }
        assertThat(counter.borrows()).as("対象DB の接続を一度も借りていない（文を出していない）").isZero();

        HttpResponse<String> valid = env.app()
                .post(
                        BusinessDataPaths.SEARCH,
                        env.member().token(),
                        body(schema, BusinessDataSampleSchema.ITEM, "page", 1, "size", 20));
        assertThat(valid.statusCode()).as(valid.body()).isEqualTo(200);
        assertThat(counter.borrows()).as("正しい要求では借りる（数える部品が働いている）").isEqualTo(1);
    }

    @Test
    @DisplayName("without an applied DSL every read API is 404 DSL_NOT_APPLIED whatever the names are")
    void noDslIsRejected() {
        for (String name : List.of(BusinessDataSampleSchema.ITEM, "no'such;table")) {
            assertProblems(
                    threeApis(env.noDslApp(), env.noDslMember(), env.sample().schema(), name),
                    404,
                    "BUSINESS_DSL_NOT_APPLIED");
        }
    }

    /**
     * もとは {@code BusinessDataSecretLeakIT.Reads#unknownNamesLeaveNoTrace}（R-07。3巡目 伏せ字で移した）。メソッドの呼び出しの追跡
     * （TRACE）を有効にして、長い名前（6万字）・変わった名前を検索の列・並べ替えの列・主キーの列に入れた要求が、どれも 400 で、応答に名前が
     * 写らず（応答は 4,000 字未満で {@code fieldErrors} を持つ）、ログにも名前が出ない。移すときに、アプリを DSL を適用したこのクラスの
     * アプリに替えた（見本のスキーマの {@code item} は同じ）。
     */
    @Test
    @DisplayName("with TRACE, a long or odd name of a condition, a sort column or a key column is not echoed in the 400"
            + " nor written to the logs (R-07)")
    void longOrOddNamesLeaveNoTrace(CapturedOutput output) {
        BusinessDataSampleSchema sample = env.sample();
        BusinessDataTestApp app = env.app();
        Actor member = env.member();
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
}
