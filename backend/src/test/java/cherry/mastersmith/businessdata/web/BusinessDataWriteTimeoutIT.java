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
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.WS_MM;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.W_NUM;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.W_SLOW;
import static cherry.mastersmith.businessdata.testsupport.ReferenceTables.W_TGT;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.businessdata.service.BusinessDataWriteService;
import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp.Target;
import cherry.mastersmith.businessdata.testsupport.CountingDataSource;
import cherry.mastersmith.businessdata.testsupport.CountingDataSourceConfig;
import cherry.mastersmith.businessdata.testsupport.ReferenceTables;
import cherry.mastersmith.businessdata.testsupport.StatementLog;
import cherry.mastersmith.common.error.web.GlobalExceptionHandler;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.dsl.domain.DslForeignKey;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.testsupport.SilentServer;
import cherry.mastersmith.targetdb.testsupport.StallingRelay;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 作成・更新で、対象DB とうまくいかないとき（つないだ後に止まる・応答しない・接続を拒む・保存前の参照の確かめが遅い・DSL と食い違う）の
 * 時間と code と、保存されないこと（確定の段では保存されたか分からないこと）を確かめる結合テスト。時間の確かめは、上限に対する上限の
 * 側だけを見る（「これより長くかからない」）。どの応答にも、接続先・ユーザー名・例外の文が無い。
 *
 * <p>段4（テストの見直し）で、同じ見本のスキーマ・同じ形のアプリを DB の種類ごとに起こしていた時間切れの4クラスを、読みの
 * {@link BusinessDataReadTimeoutIT} と書きのこのクラスの2クラスの組（{@link Nested}）にまとめた。1つのクラスにまとめると、結合テストを
 * 並べて流すとき（{@code -PitForks}）に、クラスを受け持った1つの JVM に時間が偏る（ほかの JVM が先に終わって待つ）ため、読みと書きの
 * 2つに分けた。見本のスキーマの準備と、応答しない対象DB・接続を拒む番号へ向けたアプリは、親の {@link AbstractBusinessDataTimeoutIT}
 * が起こす。DB の種類ごとに見本のスキーマを1つ作って2つの組の表・ビューを置き、接続を拒む番号へ向けたアプリを2つの組で、応答しない
 * 対象DB へ向けたアプリを {@link Writes} で使う。組ごとに起動の設定が違うアプリ（中継を通すアプリ・接続を数えるアプリ）は、その組で
 * 起こす。
 *
 * <ul>
 *   <li>{@link Writes}（段4の前の、作成だけを確かめていた {@code BusinessDataWriteTimeoutIT}）: 作成（Intent
 *       261016-business-data-views の U2、計画の Step 21、BR6.4・BR10.1、D3・D4・D7: A、NFR 設計のレビューの R-05・R-07、
 *       reliability-design.md の 5節）
 *   <li>{@link ReferenceWrites}（もとの {@code ReferenceWriteTimeoutIT}）: 保存前の参照の確かめ（Intent 261029-reference-lookup-cleanup の
 *       U2、計画の Step 10、reliability-design.md 2節・6節の T-T1・T-F1・T-F2、NFR3.24〜NFR3.26、AC3.1.8・AC3.5.3）
 * </ul>
 *
 * <p>ログの取り込みはクラス全体に1つで、ログを見るテストはクラスの始めからのログ（ほかの組のテストのログを含む）を見る。
 */
class BusinessDataWriteTimeoutIT extends AbstractBusinessDataTimeoutIT {

    /** 外部キーで {@code item} を指す表（{@link Writes} の違反の後の確かめの段で止めるため）。 */
    private static final String CHILD = "child";

    /** 参照元（{@link ReferenceWrites}。r1 → 小さな参照先、a → 眠るビュー、r3 → 整数の参照先。DSL の並びはこの順）。 */
    private static final String WS_THREE = "ws_three";

    /** ログの1行に共通のキー（キーと値で出すもの以外）。 */
    private static final List<String> COMMON_KEYS =
            List.of("timestamp", "level", "logger", "thread", "message", "traceId", "spanId");

    /** ログの区間から、指定のロガーの WARN の行を取り出す。 */
    private static List<Map<String, Object>> warns(String segment, Class<?> logger) {
        return JsonLogRecords.parse(segment).stream()
                .filter(r -> logger.getName().equals(r.get("logger")))
                .filter(r -> "WARN".equals(r.get("level")))
                .toList();
    }

    /** 2つの組の表・ビューを足し、その DSL のテーブルを返す（見本の {@code other} は ghost のカラムつきで置き換える）。 */
    @Override
    DslTable[] prepare(BusinessDataSampleSchema sample) {
        // Writes
        sample.addObjects("CREATE TABLE %s" + CHILD
                + " (id INTEGER NOT NULL PRIMARY KEY, item_id INTEGER NULL REFERENCES %s" + ITEM + " (id))");
        // ReferenceWrites（書き込みの組と、眠るビュー・食い違いの参照元）
        ReferenceTables tables = new ReferenceTables(sample);
        tables.createWrite();
        tables.createFailing();
        sample.addObjects("CREATE TABLE %s" + WS_THREE
                + " (id INTEGER NOT NULL PRIMARY KEY, r1 VARCHAR(40) NULL, a VARCHAR(40) NULL, r3 BIGINT NULL)");
        String integer = integerType(sample);
        String bigint = sample.database().product() == DatabaseProduct.POSTGRESQL ? "int8" : "bigint";
        List<DslTable> extra = new ArrayList<>();
        // Writes
        extra.add(tableWithForeignKeys(
                CHILD,
                List.of("id"),
                List.of(new DslForeignKey(List.of("item_id"), ITEM, List.of("id"))),
                column("id").dbType(integer).build(),
                column("item_id").dbType(integer).build()));
        // ReferenceWrites（書き込みの組・眠るビュー・食い違いの参照元・ghost つきの other）
        extra.addAll(List.of(tables.failingTables()));
        extra.add(table(
                WS_THREE,
                false,
                List.of("id"),
                column("id").dbType(integer).build(),
                ref("r1", "varchar", W_TGT, "v", "l"),
                ref("a", "varchar", W_SLOW, "v", "l"),
                ref("r3", bigint, W_NUM, "v", "l")));
        return extra.toArray(DslTable[]::new);
    }

    /**
     * 作成で対象DB とうまくいかないとき（段4の前の、作成だけを確かめていた {@code BusinessDataWriteTimeoutIT}）。
     *
     * <ul>
     *   <li>応答しない対象DB（{@link SilentServer}）・接続を拒む番号: 借りる段の 503 {@code BUSINESS_TARGET_DB_UNAVAILABLE}
     *   <li>つないだ後に止まる（{@link StallingRelay}、3種類すべて）
     *       <ul>
     *         <li>書き込みの文の段: 503 {@code BUSINESS_TARGET_DB_UNAVAILABLE}（保存されない。D3）
     *         <li>確定の段: 503 {@code BUSINESS_TARGET_DB_TIMEOUT}（保存されたか分からない。監査は {@code UNKNOWN}）
     *         <li>違反の後のセーブポイントへの戻しの段: 503 {@code BUSINESS_TARGET_DB_UNAVAILABLE}（保存されない。D4）
     *       </ul>
     *       どれも 25 秒以内に返り、止めを解いた後の次の要求は通る
     * </ul>
     *
     * <p>止める位置: PostgreSQL と MariaDB は平文の通信のため、文の文字（{@code INSERT INTO}・{@code ROLLBACK TO SAVEPOINT}、MariaDB の
     * 確定は問い合わせの種類の 1 バイトを付けた {@code COMMIT}）で止める。PostgreSQL のドライバーは確定の文を名前つきで準備して文字を
     * 送らないため、確定は INSERT の次のまとまりで止める（{@link StallingRelay#armAfter(String)}）。MySQL は既定で TLS のため、手元の
     * 確かめ（DB の general_log と中継のまとまりの大きさ）で、1回の作成が「分離の水準の読み・READ COMMITTED・autocommit=0・SAVEPOINT・
     * INSERT・COMMIT・autocommit=1・REPEATABLE READ」の8つの 40 バイト以上のまとまりになると分かった（Connector/J 9.7）。書き込みの文は
     * 4つ、確定と違反の後の戻しは5つを通した次で止める（U2 の generation-notes.md）。止めた位置は {@link StallingRelay#stallReport()} を
     * 表明の説明に残す（U1 のレビューの R-05）。どの応答とログにも、接続先・ユーザー名・パスワード・例外の文・入れた値が無い。時間は
     * 上限の側だけを見る（実測の時間は generation-notes.md に DB ごとに記録する。NFR 設計のレビューの R-07）。
     */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("create")
    class Writes {

        /** 入れる値（漏えいの確かめに使う架空の値）。 */
        private static final String VALUE = "書き込み架空-5309";

        /** 止める段。 */
        enum Stage {
            WRITE,
            COMMIT,
            INSPECT
        }

        /** 書き込む先（アプリ・利用者・定義の識別）。 */
        private record Client(BusinessDataTestApp app, Actor member, Map<String, Object> definitionId) {

            static Client of(BusinessDataTestApp app, BusinessDataSampleSchema sample) {
                Actor member = app.reader(schemaFull(sample));
                return new Client(app, member, app.definitionId(member.token(), sample.schema(), ITEM));
            }
        }

        /** 中継を通して書くアプリ（DB の種類ごと）。 */
        private record Relayed(StallingRelay relay, Client client) {}

        private final Map<DatabaseProduct, Relayed> relayed = new EnumMap<>(DatabaseProduct.class);

        private final AtomicInteger nextId = new AtomicInteger(1000);

        @BeforeAll
        void startRelays() {
            for (DatabaseProduct product : DatabaseProduct.values()) {
                Env env = envs.get(product);
                BusinessDataSampleSchema sample = env.sample();
                Target direct = sample.target();
                StallingRelay relay = StallingRelay.start(direct.host(), direct.port());
                closeables.add(relay);
                BusinessDataTestApp app = BusinessDataTestApp.start(
                        dir.resolve(product.name() + "-write-relay"),
                        at(direct, "127.0.0.1", relay.port()),
                        sample.writer(),
                        new Class<?>[0]);
                closeables.add(app);
                app.installDsl(env.model());
                relayed.put(product, new Relayed(relay, Client.of(app, sample)));
            }
        }

        private static HttpResponse<String> create(
                Client client, BusinessDataSampleSchema sample, String table, Map<String, String> values) {
            Map<String, Object> body = sample.body(table);
            body.put("definitionId", client.definitionId());
            body.put("values", values);
            return client.app().post(BusinessDataPaths.ROWS, client.member().token(), body);
        }

        private static HttpResponse<String> createItem(Client client, BusinessDataSampleSchema sample, String id) {
            return create(client, sample, ITEM, Map.of("id", id, "name", VALUE));
        }

        private static void assertWriteProblem(Timed timed, int status, String code, Duration within, Target target) {
            assertThat(timed.response().statusCode())
                    .as(timed.response().body())
                    .isEqualTo(status);
            assertThat(HttpTestClient.json(timed.response())).containsEntry("code", code);
            assertThat(timed.elapsed()).as("上限の側だけを見る").isLessThan(within);
            assertNoSecrets(timed.response().body(), target);
        }

        private static void assertNoSecrets(String text, Target target) {
            assertThat(text)
                    .doesNotContain(target.user())
                    .doesNotContain(target.password())
                    .doesNotContain(":" + target.port())
                    .doesNotContain("jdbc:mysql")
                    .doesNotContain("jdbc:mariadb")
                    .doesNotContain("jdbc:postgresql")
                    .doesNotContain(VALUE);
        }

        /** 段ごとに止める位置を置く（PostgreSQL・MariaDB は文の文字、MySQL は通すまとまりの数）。 */
        private static void arm(StallingRelay relay, DatabaseProduct product, Stage stage) {
            if (product == DatabaseProduct.MYSQL) {
                relay.armAfterLargeChunks(
                        switch (stage) {
                            case WRITE -> 4;
                            case COMMIT, INSPECT -> 5;
                        });
                return;
            }
            switch (stage) {
                case WRITE -> relay.arm("INSERT INTO");
                // PostgreSQL のドライバーは COMMIT を名前つきで準備して文の文字を送らないため、INSERT の次のまとまりで止める。
                // MariaDB は READ COMMITTED の文字に当たらないよう、問い合わせの種類の 1 バイト（0x03）を付けた COMMIT で止める。
                case COMMIT -> {
                    if (product == DatabaseProduct.POSTGRESQL) {
                        relay.armAfter("INSERT INTO");
                    } else {
                        relay.arm("\u0003COMMIT");
                    }
                }
                case INSPECT -> relay.arm("ROLLBACK TO SAVEPOINT");
            }
        }

        private static Map<String, Object> lastAudit(BusinessDataTestApp app) {
            return app.bean(JdbcTemplate.class)
                    .queryForMap("SELECT event_type, result, failure_reason FROM audit_events"
                            + " WHERE event_type LIKE 'BUSINESS_%' ORDER BY audit_event_id DESC LIMIT 1");
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(DatabaseProduct.class)
        @DisplayName("stalls in the write, commit and post-violation stages are 503 within 25 seconds and then recover")
        void stallAfterConnecting(DatabaseProduct product, CapturedOutput output) {
            BusinessDataSampleSchema sample = envs.get(product).sample();
            Relayed r = relayed.get(product);
            Client client = r.client();
            Target target = sample.target();
            Map<Stage, Duration> elapsed = new EnumMap<>(Stage.class);
            for (Stage stage : Stage.values()) {
                String warmId = Integer.toString(nextId.getAndIncrement());
                assertThat(createItem(client, sample, warmId).statusCode())
                        .as("中継を通して書ける（プールに接続ができる）")
                        .isEqualTo(201);
                String id = Integer.toString(nextId.getAndIncrement());
                arm(r.relay(), product, stage);

                Timed stalled = timed(() -> stage == Stage.INSPECT
                        ? create(client, sample, CHILD, Map.of("id", id, "item_id", "999999"))
                        : createItem(client, sample, id));
                String report = r.relay().stallReport();
                int stalledConnections = r.relay().stalledCount();
                // 次の要求の監査を数えないよう、止めた要求の監査を先に読む。
                Map<String, Object> audit = lastAudit(client.app());
                r.relay().release();
                Timed next = timed(() -> createItem(client, sample, Integer.toString(nextId.getAndIncrement())));

                assertThat(stalledConnections).as(stage + " " + report).isEqualTo(1);
                switch (stage) {
                    case WRITE, INSPECT ->
                        assertWriteProblem(
                                stalled, 503, "BUSINESS_TARGET_DB_UNAVAILABLE", Duration.ofSeconds(25), target);
                    case COMMIT -> {
                        assertWriteProblem(stalled, 503, "BUSINESS_TARGET_DB_TIMEOUT", Duration.ofSeconds(25), target);
                        assertThat(audit)
                                .as("確定の段は保存されたか分からない")
                                .containsEntry("EVENT_TYPE", "BUSINESS_ROW_CREATED")
                                .containsEntry("RESULT", "UNKNOWN")
                                .containsEntry("FAILURE_REASON", "BUSINESS_TARGET_DB_TIMEOUT");
                    }
                }
                if (stage != Stage.COMMIT) {
                    assertThat(sample.count(stage == Stage.INSPECT ? CHILD : ITEM, "id = " + id))
                            .as("保存されていない（" + stage + "）")
                            .isZero();
                }
                assertThat(next.response().statusCode())
                        .as(stage + " の後: " + next.response().body())
                        .isEqualTo(201);
                assertThat(next.elapsed()).as("壊れた接続はプールが捨て、次はすぐ書ける").isLessThan(Duration.ofSeconds(5));
                elapsed.put(stage, stalled.elapsed());
            }
            // 実測の時間（generation-notes.md に DB ごとに写す）。
            System.out.println("BusinessDataWriteTimeoutIT.Writes " + product + " elapsed=" + elapsed);
            // アプリのログだけを見る（Testcontainers の準備のログには、テストの DB の接続先が出る）。
            String appLogs = JsonLogRecords.parse(output.getAll()).stream()
                    .filter(rec -> !String.valueOf(rec.get("logger")).startsWith("tc.")
                            && !String.valueOf(rec.get("logger")).startsWith("org.testcontainers"))
                    .toList()
                    .toString();
            assertNoSecrets(appLogs, target);
            assertThat(appLogs)
                    .doesNotContain(":" + r.relay().port())
                    .doesNotContain("jdbc:" + product.name().toLowerCase(Locale.ROOT));
        }

        /**
         * 接続を拒む番号への作成の診断の WARN のキーの限定は、もとは {@code BusinessDataSecretLeakIT.Writes#nothingLeaks} で確かめていたもの
         * （3巡目 伏せ字で移した）。もとは CHECK の拒否と接続を拒む先の2つで WARN を 2 行以上と数えていたが、CHECK の拒否の WARN は
         * {@code BusinessDataWriteAuditIT#recordedFailures} へ分けた（ここは接続を拒む先の 1 行以上）。WARN を数える区間は、接続を拒む番号への
         * 要求の間に限る。
         */
        @Test
        @DisplayName(
                "a silent target and a refused port are 503 UNAVAILABLE at the borrow stage without writing, and the"
                        + " refused create logs WARNs with only the diagnostic keys")
        void unavailableTargets(CapturedOutput output) {
            BusinessDataSampleSchema sample =
                    envs.get(DatabaseProduct.POSTGRESQL).sample();
            Target base = sample.target();
            Client silentClient = Client.of(silentApp, sample);
            assertWriteProblem(
                    timed(() -> createItem(silentClient, sample, "8001")),
                    503,
                    "BUSINESS_TARGET_DB_UNAVAILABLE",
                    Duration.ofSeconds(8),
                    base);
            Client refusedClient = Client.of(refusedApp, sample);
            int refusedStart = output.getOut().length();
            assertWriteProblem(
                    timed(() -> createItem(refusedClient, sample, "8002")),
                    503,
                    "BUSINESS_TARGET_DB_UNAVAILABLE",
                    Duration.ofSeconds(8),
                    base);
            List<Map<String, Object>> refusedWarns =
                    warns(output.getOut().substring(refusedStart), BusinessDataWriteService.class);
            assertThat(sample.count(ITEM, "id IN (8001, 8002)")).isZero();
            assertThat(refusedWarns).as("接続を拒む先の作成で WARN").hasSizeGreaterThanOrEqualTo(1);
            assertThat(refusedWarns).allSatisfy(record -> {
                assertThat(record).doesNotContainKey("exception");
                assertThat(record.keySet())
                        .filteredOn(key -> !COMMON_KEYS.contains(key))
                        .containsOnly("purpose", "stage", "reason", "sqlState", "vendorCode", "exceptionClass");
            });
        }
    }

    /**
     * 保存前の参照の確かめの時間切れ・失敗（もとの {@code ReferenceWriteTimeoutIT}）。
     *
     * <ul>
     *   <li>T-T1: 眠る関数を含むビューを参照先にした作成・更新は、文の上限で 503 {@code BUSINESS_TARGET_DB_TIMEOUT}（保存しない・
     *       書き込みを借りない）。作成は T-F2 と同じテストで 3 種類の DB、更新は PostgreSQL（2巡目 段1）。U1 のコードのレビュー（Minor）の
     *       とおり、応答しない対象DB は借りる段で止まるため TIMEOUT の確かめには使わない
     *   <li>T-F1: 接続を拒む番号へ向けた対象DB は 503 {@code BUSINESS_TARGET_DB_UNAVAILABLE}（借りる段で決まり DB の種類に依らないため、
     *       段4で PostgreSQL だけにした）、DSL にあり対象DB に無いカラムは 409 {@code BUSINESS_TARGET_DB_MISMATCH}（3種類の DB）
     *   <li>T-F2: 参照 3 つの2つ目が時間切れなら、3つ目の問い合わせを流さない（MySQL・MariaDB は一般ログで確かめる）
     * </ul>
     *
     * <p>どれも応答に接続先・ユーザー名・例外の文が無い。
     */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("checking references before saving")
    class ReferenceWrites {

        /** 書き込むアプリ（接続を数える）と利用者（DB の種類ごと）。 */
        private record Counted(BusinessDataTestApp app, Actor member) {}

        private final Map<DatabaseProduct, Counted> counted = new EnumMap<>(DatabaseProduct.class);

        private final AtomicInteger ids = new AtomicInteger(4_000);

        @BeforeAll
        void startCountingApps() {
            for (DatabaseProduct product : DatabaseProduct.values()) {
                Env env = envs.get(product);
                BusinessDataSampleSchema sample = env.sample();
                BusinessDataTestApp app = BusinessDataTestApp.start(
                        dir.resolve(product.name() + "-counting"), sample.target(), sample.writer(), new Class<?>[] {
                            CountingDataSourceConfig.class
                        });
                closeables.add(app);
                app.installDsl(env.model());
                counted.put(product, new Counted(app, app.reader(new ReferenceTables(sample).writeSettings(Map.of()))));
            }
        }

        private static Map<String, Object> body(
                BusinessDataTestApp app, Actor actor, BusinessDataSampleSchema sample, String table) {
            Map<String, Object> body = sample.body(table);
            body.put("definitionId", app.definitionId(actor.token(), sample.schema(), table));
            return body;
        }

        private static Map<String, String> values(String... pairs) {
            Map<String, String> values = new LinkedHashMap<>();
            for (int i = 0; i < pairs.length; i += 2) {
                values.put(pairs[i], pairs[i + 1]);
            }
            return values;
        }

        private static void assertReferenceProblem(
                HttpResponse<String> response, int status, String code, BusinessDataSampleSchema sample) {
            assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
            assertThat(HttpTestClient.json(response))
                    .containsEntry("code", code)
                    .doesNotContainKey("fieldErrors");
            Target target = sample.target();
            assertThat(response.body())
                    .doesNotContain("Exception")
                    .doesNotContain(target.host() + ":" + target.port())
                    .doesNotContain(target.user())
                    .doesNotContain(sample.writer().user())
                    .doesNotContain("jdbc:");
        }

        private static CountingDataSource writes(BusinessDataTestApp app) {
            return (CountingDataSource) app.bean("targetWriteDataSource", DataSource.class);
        }

        /** 診断の WARN に出してよいキー。 */
        private static final List<String> DIAGNOSTIC_KEYS =
                List.of("purpose", "stage", "reason", "sqlState", "vendorCode", "exceptionClass", "budgetExceeded");

        /**
         * 1つの失敗の要求の間のログで、保存前の参照の確かめの診断の WARN（{@link BusinessDataWriteService} のロガー）がちょうど1行で、
         * {@code purpose=REFERENCE}・例外を持たず・決めたキーだけを持ち、変換の WARN（{@link GlobalExceptionHandler} のロガー）が別の1行で
         * あることを確かめ、診断の WARN を返す（NFR1.32。observability-design.md「承認の場の決定」の数え方）。もとは
         * {@code BusinessDataSecretLeakIT.ReferenceWrites#nothingLeaksAndOneWarning}（3巡目 伏せ字で移した）。
         */
        private static Map<String, Object> assertOneDiagnosticWarning(String segment) {
            List<Map<String, Object>> diagnostics = warns(segment, BusinessDataWriteService.class);
            assertThat(diagnostics).singleElement().satisfies(record -> {
                assertThat(record).containsEntry("purpose", "REFERENCE").doesNotContainKey("exception");
                assertThat(record.keySet())
                        .filteredOn(key -> !COMMON_KEYS.contains(key))
                        .isSubsetOf(DIAGNOSTIC_KEYS)
                        .contains("purpose", "stage", "reason", "budgetExceeded");
            });
            assertThat(warns(segment, GlobalExceptionHandler.class))
                    .as("変換の WARN は既存の別の1行")
                    .hasSize(1);
            return diagnostics.getFirst();
        }

        /**
         * 更新の保存前の確かめの時間切れ（T-T1 の更新）。2巡目 段1で、作成の部分を {@link #timeoutStopsTheRest(DatabaseProduct)}（作成で
         * 2つ目の確かめが時間切れになる同じ枝。書き込みを借りないことの確かめもそちらへ足した）へ寄せ、残る更新を PostgreSQL だけにした。
         * 製品で違うのはドライバーの文の上限の例外の当たり方だけで、{@code timeoutStopsTheRest} が 3 種類の DB で確かめる。
         *
         * <p>時間切れの診断の WARN が1行（{@code stage=CHECK}・{@code reason=TIMEOUT}）で、変換の WARN が別の1行であることは、もとは
         * {@code BusinessDataSecretLeakIT.ReferenceWrites#nothingLeaksAndOneWarning} の作成の時間切れで確かめていたもの（3巡目 伏せ字で
         * 移した。同じ PostgreSQL の時間切れを、ここでは更新で確かめる）。
         */
        @Test
        @DisplayName("T-T1: a statement timeout while checking an update is 503 TIMEOUT and saves nothing")
        void timeoutSavesNothing(CapturedOutput output) {
            DatabaseProduct product = DatabaseProduct.POSTGRESQL;
            BusinessDataSampleSchema sample = envs.get(product).sample();
            Counted c = counted.get(product);
            writes(c.app()).reset();

            String base = Integer.toString(ids.incrementAndGet());
            sample.addObjects("INSERT INTO %s" + WS_THREE + " (id, a) VALUES (" + base + ", 'old')");
            Map<String, Object> update = body(c.app(), c.member(), sample, WS_THREE);
            update.put("key", Map.of("id", base));
            update.put("values", values("a", "new"));
            int start = output.getOut().length();
            HttpResponse<String> response =
                    c.app().patch(BusinessDataPaths.ROWS, c.member().token(), update);
            String logs = output.getOut().substring(start);
            assertReferenceProblem(response, 503, "BUSINESS_TARGET_DB_TIMEOUT", sample);
            assertThat(sample.count(WS_THREE, "id = " + base + " AND a = 'old'"))
                    .isEqualTo(1);
            assertThat(writes(c.app()).borrows()).as("書き込みを借りない").isZero();
            assertThat(assertOneDiagnosticWarning(logs))
                    .containsEntry("stage", "CHECK")
                    .containsEntry("reason", "TIMEOUT");
        }

        /**
         * 2つ目の確かめが時間切れなら3つ目を流さない（T-F2）。作成の時間切れ（T-T1 の作成）の確かめ（503 TIMEOUT・保存しない・書き込みを
         * 借りない）も、ここで 3 種類の DB で確かめる（2巡目 段1で {@link #timeoutSavesNothing()} から寄せた）。
         */
        @ParameterizedTest(name = "{0}")
        @EnumSource(DatabaseProduct.class)
        @DisplayName("T-T1 and T-F2: a timeout of the second check is 503 TIMEOUT, stops before the third statement and"
                + " saves nothing without borrowing a write connection")
        void timeoutStopsTheRest(DatabaseProduct product) {
            BusinessDataSampleSchema sample = envs.get(product).sample();
            Counted c = counted.get(product);
            String id = Integer.toString(ids.incrementAndGet());
            writes(c.app()).reset();
            Map<String, Object> create = body(c.app(), c.member(), sample, WS_THREE);
            create.put("values", values("id", id, "r1", "V1", "a", "x", "r3", "7"));
            StatementLog log = product == DatabaseProduct.POSTGRESQL ? null : new StatementLog(sample.database());
            try {
                String mark = log == null ? null : log.mark();

                assertReferenceProblem(
                        c.app().post(BusinessDataPaths.ROWS, c.member().token(), create),
                        503,
                        "BUSINESS_TARGET_DB_TIMEOUT",
                        sample);

                if (log != null) {
                    List<String> queries = log.queriesSince(mark, sample.reader());
                    assertThat(queries).as("1つ目と2つ目は流れた").anyMatch(q -> q.contains(W_TGT));
                    assertThat(queries).anyMatch(q -> q.contains(W_SLOW));
                    assertThat(queries).as("3つ目は流れない").noneMatch(q -> q.contains(W_NUM));
                }
            } finally {
                if (log != null) {
                    log.close();
                }
            }
            assertThat(sample.count(WS_THREE, "id = " + id)).isZero();
            assertThat(writes(c.app()).borrows()).as("書き込みを借りない").isZero();
        }

        /**
         * 接続を拒む番号への接続の失敗は、対象DB を借りる段で決まり（{@code JdbcTargetReadAccess}）、DB の種類に依らないため PostgreSQL だけで
         * 流す。
         *
         * <p>診断の WARN が1行（{@code stage=BORROW}・{@code reason=UNAVAILABLE}）で、変換の WARN が別の1行であることは、もとは
         * {@code BusinessDataSecretLeakIT.ReferenceWrites#nothingLeaksAndOneWarning} の接続を拒む先の作成で確かめていたもの（3巡目 伏せ字で
         * 移した。参照元を {@code ws_main} からこのクラスの {@link #WS_THREE} に替えた）。
         */
        @Test
        @DisplayName("T-F1: a refused connection is 503 UNAVAILABLE")
        void refusedConnection(CapturedOutput output) {
            BusinessDataSampleSchema sample =
                    envs.get(DatabaseProduct.POSTGRESQL).sample();
            Actor member = refusedApp.reader(new ReferenceTables(sample).writeSettings(Map.of()));
            Map<String, Object> refused = body(refusedApp, member, sample, WS_THREE);
            refused.put("values", values("id", Integer.toString(ids.incrementAndGet()), "r1", "V1"));

            int start = output.getOut().length();
            HttpResponse<String> response = refusedApp.post(BusinessDataPaths.ROWS, member.token(), refused);
            String logs = output.getOut().substring(start);
            assertReferenceProblem(response, 503, "BUSINESS_TARGET_DB_UNAVAILABLE", sample);
            assertThat(assertOneDiagnosticWarning(logs))
                    .containsEntry("stage", "BORROW")
                    .containsEntry("reason", "UNAVAILABLE");
        }

        /**
         * 診断の WARN が1行（{@code reason=MISMATCH}）で、変換の WARN が別の1行であることは、もとは
         * {@code BusinessDataSecretLeakIT.ReferenceWrites#nothingLeaksAndOneWarning} の食い違いの作成（PostgreSQL）で確かめていたもの
         * （3巡目 伏せ字で移した）。WARN を出す口は DB の種類に依らないため、このテストの 3 種類の DB で確かめる。
         */
        @ParameterizedTest(name = "{0}")
        @EnumSource(DatabaseProduct.class)
        @DisplayName("T-F1: a missing column is 409 MISMATCH")
        void mismatch(DatabaseProduct product, CapturedOutput output) {
            BusinessDataSampleSchema sample = envs.get(product).sample();
            Counted c = counted.get(product);
            String id = Integer.toString(ids.incrementAndGet());
            Map<String, Object> mismatch = body(c.app(), c.member(), sample, WS_MM);
            mismatch.put("values", values("id", id, "m", "見本"));

            int start = output.getOut().length();
            HttpResponse<String> response =
                    c.app().post(BusinessDataPaths.ROWS, c.member().token(), mismatch);
            String logs = output.getOut().substring(start);
            assertReferenceProblem(response, 409, "BUSINESS_TARGET_DB_MISMATCH", sample);
            assertThat(sample.count(WS_MM, "id = " + id)).isZero();
            assertThat(assertOneDiagnosticWarning(logs)).containsEntry("reason", "MISMATCH");
        }
    }
}
