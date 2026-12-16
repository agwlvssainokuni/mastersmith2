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

import cherry.mastersmith.businessdata.service.BusinessDataReadService;
import cherry.mastersmith.businessdata.service.ReferenceLookup;
import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp.Target;
import cherry.mastersmith.businessdata.testsupport.CountingDataSource;
import cherry.mastersmith.businessdata.testsupport.StallStage;
import cherry.mastersmith.businessdata.testsupport.StatementLog;
import cherry.mastersmith.common.error.web.GlobalExceptionHandler;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.dsl.domain.LookupListItem;
import cherry.mastersmith.dsl.domain.LookupSearchItem;
import cherry.mastersmith.dsl.domain.OptionSource;
import cherry.mastersmith.dsl.domain.OptionSourceKind;
import cherry.mastersmith.dsl.domain.SearchOperator;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.testsupport.SilentServer;
import cherry.mastersmith.targetdb.testsupport.StallingRelay;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.test.system.CapturedOutput;

/**
 * 一覧・定義の取得・参照先の検索・ラベルの1件読みで、対象DB とうまくいかないとき（遅い・つないだ後に止まる・応答しない・接続を拒む・
 * 設定が無い・DSL と食い違う）の時間と code を確かめる結合テスト。時間の確かめは、上限に対する上限の側だけを見る（「これより長く
 * かからない」）。どの応答にも、接続先・ユーザー名・例外の文が無い。
 *
 * <p>段4（テストの見直し）で、同じ見本のスキーマ・同じ形のアプリを DB の種類ごとに起こしていた時間切れの4クラスを、読みのこのクラスと
 * 書きの {@link BusinessDataWriteTimeoutIT} の2クラスの組（{@link Nested}）にまとめた。1つのクラスにまとめると、結合テストを並べて
 * 流すとき（{@code -PitForks}）に、クラスを受け持った1つの JVM に時間が偏る（ほかの JVM が先に終わって待つ）ため、読みと書きの2つに
 * 分けた。見本のスキーマの準備と、応答しない対象DB・接続を拒む番号へ向けたアプリは、親の {@link AbstractBusinessDataTimeoutIT} が
 * 起こす。DB の種類ごとに見本のスキーマを1つ作って2つの組の表・ビューを置き、対象DB へ直に向けたアプリと応答しない対象DB へ向けた
 * アプリを2つの組で使い回す。接続を拒む番号へ向けたアプリと、このクラスで起こす設定の無いアプリは {@link Reads} で使う。組ごとに起動の
 * 設定が違うアプリ（中継を通すアプリ・全体の上限を短くしたアプリ）は、その組で起こす。
 *
 * <ul>
 *   <li>{@link Reads}（もとの {@code BusinessDataTimeoutIT}）: 一覧（Step 19、BR1.8・BR5.6・BR8.2、NFR4.4・NFR4.8 の読み替え「25 秒以内に
 *       503」、reliability-design.md の 5節、D3: A）
 *   <li>{@link ReferenceReads}（もとの {@code ReferenceTimeoutIT}）: 定義の取得・参照先の検索・ラベルの1件読み（Intent
 *       261029-reference-lookup-cleanup の U1、B1 の Step 12 と B2 の Step 21、BR1.5・BR8.4・BR8.7・BR10.2、reliability-design.md 2節、
 *       T-T1・T-F1）
 * </ul>
 *
 * <p>ログの取り込みはクラス全体に1つで、ログを見るテストはクラスの始めからのログ（ほかの組のテストのログを含む）を見る。
 */
class BusinessDataReadTimeoutIT extends AbstractBusinessDataTimeoutIT {

    /** 件数で眠るビュー（{@link Reads}）。 */
    private static final String SLOW_COUNT = "slow_count";

    /** ページで眠るビュー（{@link Reads}）。 */
    private static final String SLOW_PAGE = "slow_page";

    /** 眠るビュー（{@link ReferenceReads} の参照先）。 */
    private static final String SLOW_REF = "slow_ref";

    /** 眠るビューを参照する参照元（{@link ReferenceReads}。a → {@link #SLOW_REF}、p → LOOKUP）。 */
    private static final String SRC_SLOW = "src_slow";

    /** 対象DB に無いラベルのカラムを参照する参照元（{@link ReferenceReads}。a → other の ghost）。 */
    private static final String SRC_MISMATCH = "src_mismatch";

    /** 対象DB へ直に向けたアプリ（DB の種類ごと。{@link Reads}・{@link ReferenceReads}）。 */
    private final Map<DatabaseProduct, BusinessDataTestApp> apps = new EnumMap<>(DatabaseProduct.class);

    /** 対象DB の設定の無いアプリ（{@link Reads}）。 */
    private BusinessDataTestApp noTargetApp;

    /** 2つの組の表・ビューを足し、その DSL のテーブルを返す（見本の {@code other} は ghost のカラムつきで置き換える）。 */
    @Override
    DslTable[] prepare(BusinessDataSampleSchema sample) {
        boolean postgres = sample.database().product() == DatabaseProduct.POSTGRESQL;
        String sleep6 = postgres ? "pg_sleep(6)::text = ''" : "SLEEP(6) = 0";
        String sleep6Column = postgres ? "pg_sleep(6)::text" : "SLEEP(6)";
        String sleep8Column = postgres ? "pg_sleep(8)::text" : "CAST(SLEEP(8) AS CHAR)";
        sample.addObjects(
                // Reads
                "CREATE VIEW %s" + SLOW_COUNT + " AS SELECT id FROM %sitem WHERE " + sleep6,
                "CREATE VIEW %s" + SLOW_PAGE + " AS SELECT id, " + sleep6Column + " AS s FROM %sitem",
                // ReferenceReads
                "CREATE VIEW %s" + SLOW_REF + " AS SELECT id, " + sleep8Column + " AS v, title AS l FROM %sother",
                "CREATE TABLE %s" + SRC_SLOW + " (id INTEGER NOT NULL PRIMARY KEY)",
                "CREATE TABLE %s" + SRC_MISMATCH + " (id INTEGER NOT NULL PRIMARY KEY)");
        String integer = integerType(sample);
        return new DslTable[] {
            // Reads
            table(
                    SLOW_COUNT,
                    true,
                    List.of("id"),
                    column("id").dbType(integer).list(true, 1).build()),
            table(
                    SLOW_PAGE,
                    true,
                    List.of("id"),
                    column("id").dbType(integer).list(true, 1).build(),
                    column("s").list(true, 2).build()),
            // ReferenceReads
            table(
                    SLOW_REF,
                    true,
                    List.of("id"),
                    column("id").dbType(integer).build(),
                    column("v").build(),
                    column("l").build()),
            table(
                    SRC_SLOW,
                    false,
                    List.of("id"),
                    column("id").dbType(integer).build(),
                    ref("a", "varchar", SLOW_REF, "v", "l"),
                    // 検索とラベルの1件読みの時間切れ（B2）。定義では LOOKUP は対象DB を読まない。
                    column("p")
                            .form(FormPart.LOOKUP)
                            .options(new OptionSource(
                                    OptionSourceKind.LOOKUP,
                                    List.of(),
                                    SLOW_REF,
                                    "v",
                                    null,
                                    List.of(new LookupSearchItem("l", SearchOperator.CONTAINS)),
                                    List.of(new LookupListItem("l", 1))))
                            .build()),
            table(
                    SRC_MISMATCH,
                    false,
                    List.of("id"),
                    column("id").dbType(integer).build(),
                    // other に ghost のカラムは無い（DSL と対象DB の食い違い）。
                    ref("a", "varchar", BusinessDataSampleSchema.OTHER, "title", "ghost")),
            // DSL の other だけに ghost のカラムを足す（対象DB の other には無い）。
            table(
                    BusinessDataSampleSchema.OTHER,
                    false,
                    List.of("id"),
                    column("id").dbType(integer).build(),
                    column("title").build(),
                    column("ghost").build())
        };
    }

    @BeforeAll
    void startApps() {
        for (DatabaseProduct product : DatabaseProduct.values()) {
            Env env = envs.get(product);
            BusinessDataTestApp app = BusinessDataTestApp.start(
                    dir.resolve(product.name() + "-main"), env.sample().target());
            closeables.add(app);
            app.installDsl(env.model());
            apps.put(product, app);
        }
        noTargetApp = BusinessDataTestApp.start(dir.resolve("none"), null);
        closeables.add(noTargetApp);
        noTargetApp.installDsl(envs.get(DatabaseProduct.POSTGRESQL).model());
    }

    /**
     * アプリのログに、ドライバーの例外の文（PostgreSQL の取り消し・MySQL と MariaDB の中断・無いカラム）と、DSL にだけある
     * カラムの名前と、パスワードが無いこと。ドライバーの文は製品ごとに違うため、3種類の DB で流れる {@link Reads#slowQueries} と
     * {@link ReferenceReads} の食い違いのテストで確かめる（2巡目 段1で {@link ReferenceReads} から移した）。
     */
    private static void assertNoDriverMessages(CapturedOutput output, Target target) {
        assertThat(output.getAll())
                .doesNotContain("canceling statement")
                .doesNotContain("Query execution was interrupted")
                .doesNotContain("Unknown column")
                // 対象DB に無いカラムの名前は、ドライバーの例外の文にだけ入る（Flyway の「does not exist yet」は別の行）。
                .doesNotContain("ghost")
                .doesNotContain(target.password());
    }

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

    /** 状態コード・code・時間（上限の側だけ）と、応答に接続先・ユーザー名・パスワード・例外の文・jdbc が無いこと。 */
    private static void assertProblem(Timed timed, int status, String code, Duration within, Target target) {
        assertThat(timed.response().statusCode()).as(timed.response().body()).isEqualTo(status);
        assertThat(HttpTestClient.json(timed.response())).containsEntry("code", code);
        assertThat(timed.elapsed()).as("上限の側だけを見る").isLessThan(within);
        assertThat(timed.response().body())
                .doesNotContain(target.user())
                .doesNotContain(target.password())
                .doesNotContain(":" + target.port())
                .doesNotContain("Exception")
                .doesNotContain("jdbc:");
    }

    /**
     * 一覧で対象DB とうまくいかないとき（もとの {@code BusinessDataTimeoutIT}）。
     *
     * <ul>
     *   <li>応答しない対象DB（{@link SilentServer}）・接続を拒む番号・設定が無い: 503 {@code BUSINESS_TARGET_DB_UNAVAILABLE}
     *   <li>本物の遅い問い合わせ（3種類の DB の眠る関数を含むビュー）: 件数とページのそれぞれで約 5 秒の 503
     *       {@code BUSINESS_TARGET_DB_TIMEOUT}。ドライバーの例外の文がログに出ない
     *   <li>つないだ後に止まる（{@link StallingRelay}、3種類すべて）: 25 秒以内に 503 {@code BUSINESS_TARGET_DB_TIMEOUT}、止めを
     *       解いた後の次の要求はすぐ成功する
     * </ul>
     */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("list")
    class Reads {

        /** 中継を通して対象DB を読むアプリ（DB の種類ごと）。 */
        private record Relayed(StallingRelay relay, BusinessDataTestApp app, Actor member) {}

        private final Map<DatabaseProduct, Actor> members = new EnumMap<>(DatabaseProduct.class);

        private final Map<DatabaseProduct, Relayed> relayed = new EnumMap<>(DatabaseProduct.class);

        @BeforeAll
        void startRelays() {
            for (DatabaseProduct product : DatabaseProduct.values()) {
                Env env = envs.get(product);
                BusinessDataSampleSchema sample = env.sample();
                members.put(product, apps.get(product).reader(sample.settings(MainPermission.READ)));
                Target direct = sample.target();
                StallingRelay relay = StallingRelay.start(direct.host(), direct.port());
                closeables.add(relay);
                BusinessDataTestApp relayApp = BusinessDataTestApp.start(
                        dir.resolve(product.name() + "-relay"), at(direct, "127.0.0.1", relay.port()));
                closeables.add(relayApp);
                relayApp.installDsl(env.model());
                relayed.put(
                        product, new Relayed(relay, relayApp, relayApp.reader(sample.settings(MainPermission.READ))));
            }
        }

        private HttpResponse<String> search(
                BusinessDataTestApp app, Actor member, BusinessDataSampleSchema sample, String table) {
            return app.post(BusinessDataPaths.SEARCH, member.token(), sample.body(table, "page", 1, "size", 20));
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(DatabaseProduct.class)
        @DisplayName(
                "a slow count fails the whole request and a slow page fails too, each as 503 TIMEOUT in about 5 seconds")
        void slowQueries(DatabaseProduct product, CapturedOutput output) {
            Env env = envs.get(product);
            Actor member = members.get(product);

            Timed count = timed(() -> search(apps.get(product), member, env.sample(), SLOW_COUNT));
            Timed page = timed(() -> search(apps.get(product), member, env.sample(), SLOW_PAGE));

            assertProblem(
                    count,
                    503,
                    "BUSINESS_TARGET_DB_TIMEOUT",
                    Duration.ofSeconds(10),
                    env.sample().target());
            assertProblem(
                    page,
                    503,
                    "BUSINESS_TARGET_DB_TIMEOUT",
                    Duration.ofSeconds(10),
                    env.sample().target());
            assertThat(count.elapsed()).as("件数の上限 5 秒").isGreaterThanOrEqualTo(Duration.ofSeconds(4));
            Timed after = timed(() -> search(apps.get(product), member, env.sample(), BusinessDataSampleSchema.ITEM));
            assertThat(after.response().statusCode()).as("時間切れの後も読める").isEqualTo(200);
            assertNoDriverMessages(output, env.sample().target());
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(DatabaseProduct.class)
        @DisplayName(
                "a target that stops after connecting is 503 TIMEOUT within 25 seconds and the next request succeeds")
        void stallAfterConnecting(DatabaseProduct product) {
            Env env = envs.get(product);
            Relayed r = relayed.get(product);
            assertThat(search(r.app(), r.member(), env.sample(), BusinessDataSampleSchema.ITEM)
                            .statusCode())
                    .as("中継を通して読める（プールに接続ができる）")
                    .isEqualTo(200);

            if (product == DatabaseProduct.POSTGRESQL) {
                r.relay().arm("COUNT(");
            } else {
                // MySQL・MariaDB は目印の文字で止めない（MySQL は既定で TLS）。件数の段の最初のまとまりで止める。U2 で時差の文を接続を
                // 作るときの初期化に移した（D5）ため、貸すたびの SET time_zone は無い。手元の確かめ（DB の general_log）で、1回の一覧は
                // MySQL 9.7（Connector/J）が「SET sql_select_limit=1・件数・SET sql_select_limit=20・ページ」、MariaDB（3.5）が「件数・
                // ページ」のまとまりになった。どちらも最初のまとまり（MySQL は件数の前の SET、MariaDB は件数）で止める（U1 の G23 の続き、
                // U2 の generation-notes.md の N20）。MySQL で件数の問い合わせそのものを止めると、Connector/J の文の上限で 503 TIMEOUT
                // になった後に壊れた接続がプールに戻り、次の1回が 503 UNAVAILABLE になる（U2 の G15）。止めた段が件数の段であることは、
                // 503 TIMEOUT（貸し出しの始めで止めると UNAVAILABLE）で確かめる。
                r.relay().armAfterLargeChunks(0);
            }
            Timed stalled;
            int stalledConnections;
            String report;
            List<String> reached = null;
            if (product == DatabaseProduct.POSTGRESQL) {
                stalled = timed(() -> search(r.app(), r.member(), env.sample(), BusinessDataSampleSchema.ITEM));
                stalledConnections = r.relay().stalledCount();
                report = r.relay().stallReport();
            } else {
                try (StatementLog log = new StatementLog(env.sample().database())) {
                    String mark = log.mark();
                    stalled = timed(() -> search(r.app(), r.member(), env.sample(), BusinessDataSampleSchema.ITEM));
                    stalledConnections = r.relay().stalledCount();
                    report = r.relay().stallReport();
                    reached = log.queriesSince(mark, env.sample().reader());
                }
            }
            r.relay().release();
            Timed next = timed(() -> search(r.app(), r.member(), env.sample(), BusinessDataSampleSchema.ITEM));

            assertThat(stalledConnections).as("中継が問い合わせで止めた " + report).isEqualTo(1);
            if (reached != null) {
                // 貸し出しの後の最初の文のまとまりで止めた（その前に対象DB に届いた文は無い）。MySQL では件数の前の SET
                // sql_select_limit、MariaDB では件数の問い合わせそのもの。暗号化された通信では文字が見えないため、届いた文で確かめる
                // （R-05）。
                StallStage.require(List.of(), reached, report);
            }
            assertThat(stalled.response().statusCode())
                    .as(report + " " + stalled.response().body())
                    .isEqualTo(503);
            assertProblem(
                    stalled,
                    503,
                    "BUSINESS_TARGET_DB_TIMEOUT",
                    Duration.ofSeconds(25),
                    env.sample().target());
            assertThat(next.response().statusCode()).as(next.response().body()).isEqualTo(200);
            assertThat(next.elapsed()).as("壊れた接続はプールが捨て、次はすぐ読める").isLessThan(Duration.ofSeconds(5));
        }

        /**
         * 件数の問い合わせそのものを止める（Intent 261025-deps-perf-carryover の FR3.2）。時間切れの後に壊れた接続をプールへ戻すと、次の
         * 1回が同じ接続を借りて 503 UNAVAILABLE になった（261016-business-data-views の U2 の G15。MySQL の不具合）。直す前はこのテストの
         * 最後の表明が落ちる。
         *
         * <p>2巡目 段1で MariaDB の行を外した。MariaDB では件数の問い合わせが最初の大きなまとまりのため、止める位置（0）・届いた文の
         * 確かめ・表明が {@link #stallAfterConnecting(DatabaseProduct)} の MariaDB の行とまったく同じだった。PostgreSQL も、
         * {@code stallAfterConnecting} が件数の問い合わせ（{@code COUNT(}）で止めて同じことを確かめる。
         */
        @Test
        @DisplayName("a stall inside the count query is 503 TIMEOUT once and the very next request is 200, not 503")
        void nextRequestSucceedsAfterStallInsideCountQuery() {
            DatabaseProduct product = DatabaseProduct.MYSQL;
            Env env = envs.get(product);
            Relayed r = relayed.get(product);
            assertThat(search(r.app(), r.member(), env.sample(), BusinessDataSampleSchema.ITEM)
                            .statusCode())
                    .as("中継を通して読める（プールに接続ができる）")
                    .isEqualTo(200);

            // 暗号化された通信で文の文字が見えないため、大きなまとまりの数で件数の問い合わせを指す。MySQL（Connector/J）は件数の前に
            // SET sql_select_limit のまとまりが1つ先にある。止まった段は診断（stallReport）に残す。
            r.relay().armAfterLargeChunks(1);
            Timed stalled;
            String report;
            int stalledConnections;
            List<String> reached;
            try (StatementLog log = new StatementLog(env.sample().database())) {
                String mark = log.mark();
                stalled = timed(() -> search(r.app(), r.member(), env.sample(), BusinessDataSampleSchema.ITEM));
                report = r.relay().stallReport();
                stalledConnections = r.relay().stalledCount();
                reached = log.queriesSince(mark, env.sample().reader());
            }
            r.relay().release();
            Timed next = timed(() -> search(r.app(), r.member(), env.sample(), BusinessDataSampleSchema.ITEM));

            assertThat(stalledConnections).as("中継が問い合わせで止めた " + report).isEqualTo(1);
            // 止めた段は件数の問い合わせ。MySQL（Connector/J）は件数の前に SET sql_select_limit が先に届く。暗号化された通信では文の
            // 文字が見えないため、止める前に対象DB に届いた文で段を確かめる（R-05）。
            StallStage.require(List.of("SET sql_select_limit=1"), reached, report);
            assertProblem(
                    stalled,
                    503,
                    "BUSINESS_TARGET_DB_TIMEOUT",
                    Duration.ofSeconds(25),
                    env.sample().target());
            assertThat(next.response().statusCode())
                    .as("時間切れの接続は捨てられ、次の1回目から読める " + report + " "
                            + next.response().body())
                    .isEqualTo(200);
            assertThat(next.elapsed()).isLessThan(Duration.ofSeconds(5));
        }

        /**
         * 接続を拒む番号の詳細（{@code GET}）と、接続を拒む番号の一覧と詳細の診断の WARN のキーの限定は、もとは
         * {@code BusinessDataSecretLeakIT.Reads#nothingLeaks} で確かめていたもの（3巡目 伏せ字で移した）。もとは 22P02 と接続を拒む先の
         * 2つで WARN を 3 行以上と数えていたが、22P02 の WARN は {@code AbstractBusinessDataReadIT#unreadableOtherValue} へ分けた（ここは
         * 接続を拒む先の 2 行以上）。WARN を数える区間は、接続を拒む番号への2つの要求の間に限る（応答しない対象DB と設定の無いアプリの
         * WARN を数えない）。
         */
        @Test
        @DisplayName(
                "a silent target, a refused port and a missing setting are 503 UNAVAILABLE, and the refused list and"
                        + " detail log WARNs with only the diagnostic keys")
        void unavailableTargets(CapturedOutput output) {
            BusinessDataSampleSchema sample =
                    envs.get(DatabaseProduct.POSTGRESQL).sample();
            Target base = sample.target();
            Actor silentMember = silentApp.reader(sample.settings(MainPermission.READ));
            Timed borrow = timed(() -> search(silentApp, silentMember, sample, BusinessDataSampleSchema.ITEM));
            assertProblem(borrow, 503, "BUSINESS_TARGET_DB_UNAVAILABLE", Duration.ofSeconds(8), base);
            Actor refusedMember = refusedApp.reader(sample.settings(MainPermission.READ));
            int refusedStart = output.getOut().length();
            assertProblem(
                    timed(() -> search(refusedApp, refusedMember, sample, BusinessDataSampleSchema.ITEM)),
                    503,
                    "BUSINESS_TARGET_DB_UNAVAILABLE",
                    Duration.ofSeconds(8),
                    base);
            assertProblem(
                    timed(() -> refusedApp.post(
                            BusinessDataPaths.GET,
                            refusedMember.token(),
                            sample.body(BusinessDataSampleSchema.ITEM, "key", Map.of("id", "1")))),
                    503,
                    "BUSINESS_TARGET_DB_UNAVAILABLE",
                    Duration.ofSeconds(8),
                    base);
            List<Map<String, Object>> refusedWarns =
                    warns(output.getOut().substring(refusedStart), BusinessDataReadService.class);
            assertThat(refusedWarns).as("接続を拒む先の一覧と詳細で WARN").hasSizeGreaterThanOrEqualTo(2);
            assertThat(refusedWarns).allSatisfy(record -> {
                assertThat(record).doesNotContainKey("exception");
                assertThat(record.keySet())
                        .filteredOn(key -> !COMMON_KEYS.contains(key))
                        .containsOnly("purpose", "reason", "sqlState", "vendorCode", "exceptionClass");
            });
            Actor noTargetMember = noTargetApp.reader(sample.settings(MainPermission.READ));
            assertProblem(
                    timed(() -> search(noTargetApp, noTargetMember, sample, BusinessDataSampleSchema.ITEM)),
                    503,
                    "BUSINESS_TARGET_DB_UNAVAILABLE",
                    Duration.ofSeconds(2),
                    base);
            assertThat(noTargetApp
                            .post(
                                    BusinessDataPaths.DEFINITION,
                                    noTargetMember.token(),
                                    sample.body(BusinessDataSampleSchema.ITEM))
                            .statusCode())
                    .as("定義は対象DB に接続しない")
                    .isEqualTo(200);
        }
    }

    /**
     * 定義の取得・参照先の検索・ラベルの1件読みで参照先を読むときの時間切れ・失敗の code（もとの {@code ReferenceTimeoutIT}）。検索と
     * ラベルの1件読みは文が1つだけのため全体の上限を使わず、文の上限（5 秒）だけで切れる。
     *
     * <ul>
     *   <li>本物の遅い問い合わせ（眠る関数を含むビュー。PostgreSQL）: 文の上限で 503 {@code BUSINESS_TARGET_DB_TIMEOUT}。全体の上限を
     *       2 秒にした起動では、文の上限が残りの時間に絞られ、約 2 秒で切れる。製品ごとのドライバーの文の上限の例外は、同じ形のビューで
     *       {@link Reads#slowQueries} が 3 種類の DB で確かめる（2巡目 段1）
     *   <li>応答しない対象DB（{@link SilentServer}）: 接続を借りる待ちの上限で 503 {@code BUSINESS_TARGET_DB_UNAVAILABLE}（既存の決まり）。
     *       対象DB を待つ間に内部DB を借りていない
     *   <li>DSL と対象DB の食い違い（対象DB に無いラベルのカラム）: 409 {@code BUSINESS_TARGET_DB_MISMATCH}
     * </ul>
     *
     * <p>どれも応答とログに接続先・ユーザー名・例外の文が無い。
     */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("reading reference targets")
    class ReferenceReads {

        private final Map<DatabaseProduct, Actor> members = new EnumMap<>(DatabaseProduct.class);

        /** 参照先を読む全体の上限を 2 秒にしたアプリ（PostgreSQL）。 */
        private BusinessDataTestApp shortApp;

        /** {@link #shortApp} の利用者。 */
        private Actor shortMember;

        @BeforeAll
        void startShortApp() {
            for (DatabaseProduct product : DatabaseProduct.values()) {
                members.put(
                        product,
                        apps.get(product).reader(schemaFull(envs.get(product).sample())));
            }
            Env postgres = envs.get(DatabaseProduct.POSTGRESQL);
            shortApp = BusinessDataTestApp.start(
                    dir.resolve("POSTGRESQL-short"),
                    postgres.sample().target(),
                    "--mastersmith.target-db.reference-read-total=2s");
            closeables.add(shortApp);
            shortApp.installDsl(postgres.model());
            shortMember = shortApp.reader(schemaFull(postgres.sample()));
        }

        private static Timed definition(
                BusinessDataTestApp app, Actor member, BusinessDataSampleSchema sample, String table) {
            return timed(() ->
                    app.post(BusinessDataPaths.DEFINITION, member.token(), sample.body(table, "purpose", "CREATE")));
        }

        /**
         * 1つの失敗の要求の間のログから、参照先の読み取りの診断の WARN（{@link ReferenceLookup}）と変換の WARN
         * （{@link GlobalExceptionHandler}）がちょうど1行ずつで、どちらも例外を持たず、診断の WARN は決めたキーだけを持つことを確かめる。
         * もとは {@code BusinessDataSecretLeakIT.ReferenceReads#assertOneWarningEach}（3巡目 伏せ字で移した）。
         */
        private static void assertOneWarningEach(String segment, String label) {
            List<Map<String, Object>> diagnostics = warns(segment, ReferenceLookup.class);
            List<Map<String, Object>> conversions = warns(segment, GlobalExceptionHandler.class);
            assertThat(diagnostics).as(label + " の診断の WARN").hasSize(1);
            assertThat(conversions).as(label + " の変換の WARN").hasSize(1);
            assertThat(diagnostics.get(0)).doesNotContainKey("exception");
            assertThat(diagnostics.get(0).keySet())
                    .filteredOn(key -> !COMMON_KEYS.contains(key))
                    .containsAnyOf("purpose", "reason")
                    .isSubsetOf("purpose", "reason", "sqlState", "vendorCode", "exceptionClass", "budgetExceeded");
            assertThat(conversions.get(0)).doesNotContainKey("exception");
        }

        /** 要求を送り、その間のログを返す（{@link #assertOneWarningEach(String, String)} の区間）。 */
        private static String segment(CapturedOutput output, Runnable request) {
            int start = output.getOut().length();
            request.run();
            return output.getOut().substring(start);
        }

        /**
         * 2巡目 段1で PostgreSQL だけにした。参照先の読み取りは一覧と同じ {@code RowSqlExecutor#search} と
         * {@code RowSqlFailureClassifier#classify} を通り、製品で違うのはドライバーの文の上限の例外の当たり方だけ（一覧の
         * {@link Reads#slowQueries} が同じ形のビュー（眠る関数を列に置く）で 3 種類の DB を確かめる）。ドライバーの文がログに出ないことも
         * {@link Reads#slowQueries} が 3 種類の DB で確かめる。
         */
        @Test
        @DisplayName("a slow target is 503 TIMEOUT by the 5 second statement limit and the next definition still works")
        void slowTarget(CapturedOutput output) {
            DatabaseProduct product = DatabaseProduct.POSTGRESQL;
            Env env = envs.get(product);

            Timed slow = definition(apps.get(product), members.get(product), env.sample(), SRC_SLOW);

            assertProblem(
                    slow,
                    503,
                    "BUSINESS_TARGET_DB_TIMEOUT",
                    Duration.ofSeconds(10),
                    env.sample().target());
            assertThat(slow.elapsed()).as("文の上限 5 秒").isGreaterThanOrEqualTo(Duration.ofSeconds(4));
            assertThat(output.getAll()).contains("対象DB の参照先を読めませんでした");
            assertNoDriverMessages(output, env.sample().target());
            Timed after = definition(apps.get(product), members.get(product), env.sample(), SRC_MISMATCH);
            assertThat(after.response().statusCode())
                    .as("時間切れの後も読める（409 は読んだ結果）")
                    .isEqualTo(409);
        }

        /** 2巡目 段1で PostgreSQL だけにした（理由は {@link #slowTarget(CapturedOutput)}。残りの時間で絞る計算は製品に依らない）。 */
        @Test
        @DisplayName(
                "with a total limit of 2 seconds the statement limit is narrowed and the definition fails in about 2 s")
        void narrowedByTheTotal() {
            Env env = envs.get(DatabaseProduct.POSTGRESQL);

            Timed slow = definition(shortApp, shortMember, env.sample(), SRC_SLOW);

            assertProblem(
                    slow,
                    503,
                    "BUSINESS_TARGET_DB_TIMEOUT",
                    Duration.ofMillis(4_500),
                    env.sample().target());
            assertThat(slow.elapsed()).isGreaterThanOrEqualTo(Duration.ofMillis(1_500));
        }

        /**
         * もとは {@code BusinessDataSecretLeakIT.ReferenceReads#nothingLeaks} の接続を拒む番号の3つの要求（定義の取得・参照先の検索・ラベルの
         * 1件読み）の 503 {@code BUSINESS_TARGET_DB_UNAVAILABLE} と、失敗ごとの WARN の数（3巡目 伏せ字で移した）。移すときに、参照元を
         * もとの {@code src_api} からこのクラスの {@link #SRC_SLOW}（a → 参照先、p → LOOKUP）に替えた。接続を拒む番号は対象DB を借りる段で
         * 決まり DB の種類に依らないため、PostgreSQL だけで流す（親のクラスの接続を拒む番号へ向けたアプリ）。
         */
        @Test
        @DisplayName("a refused port makes the definition, the search and the label read 503 UNAVAILABLE with one"
                + " diagnostic warning and one conversion warning each")
        void refusedTarget(CapturedOutput output) {
            BusinessDataSampleSchema sample =
                    envs.get(DatabaseProduct.POSTGRESQL).sample();
            Actor member = refusedApp.reader(schemaFull(sample));
            List<HttpResponse<String>> errors = new ArrayList<>();
            List<String> segments = new ArrayList<>();

            segments.add(segment(
                    output,
                    () -> errors.add(refusedApp.post(
                            BusinessDataPaths.DEFINITION,
                            member.token(),
                            sample.body(SRC_SLOW, "purpose", "UPDATE")))));
            segments.add(segment(
                    output,
                    () -> errors.add(
                            rows(refusedApp, member, slowSearch(sample)).response())));
            segments.add(segment(
                    output,
                    () -> errors.add(rows(refusedApp, member, sample.body(SRC_SLOW, "column", "a", "value", "x"))
                            .response())));

            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(503, 503, 503);
            assertThat(errors)
                    .extracting(r -> HttpTestClient.json(r).get("code"))
                    .containsExactly(
                            "BUSINESS_TARGET_DB_UNAVAILABLE",
                            "BUSINESS_TARGET_DB_UNAVAILABLE",
                            "BUSINESS_TARGET_DB_UNAVAILABLE");
            for (int i = 0; i < segments.size(); i++) {
                assertOneWarningEach(segments.get(i), "接続を拒む先の失敗 " + i);
            }
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(DatabaseProduct.class)
        @DisplayName("a label column missing from the target database is 409 MISMATCH")
        void mismatch(DatabaseProduct product, CapturedOutput output) {
            Env env = envs.get(product);

            Timed mismatch = definition(apps.get(product), members.get(product), env.sample(), SRC_MISMATCH);

            assertProblem(
                    mismatch,
                    409,
                    "BUSINESS_TARGET_DB_MISMATCH",
                    Duration.ofSeconds(5),
                    env.sample().target());
            assertNoDriverMessages(output, env.sample().target());
        }

        /**
         * 2巡目 段1で、もとの {@code BusinessDataConnectionUsageIT.References#silentTargetHoldsNoInternalConnection}（同じ要求で、対象DB を
         * 待つ間に内部DB を借りていないことを見ていた）の確かめをここへ足し、そちらを消した。
         */
        @Test
        @DisplayName("a silent target is 503 UNAVAILABLE by the borrow limit, without the internal database involved")
        void silentTarget() {
            BusinessDataSampleSchema sample =
                    envs.get(DatabaseProduct.POSTGRESQL).sample();
            Target base = sample.target();
            Actor member = silentApp.reader(schemaFull(sample));
            CountingDataSource internal = counter(silentApp, "dataSource");
            CountingDataSource target = counter(silentApp, "targetDataSource");
            internal.pairWith(target);
            internal.reset();
            target.reset();

            Timed silentRead = definition(silentApp, member, sample, SRC_SLOW);

            assertProblem(silentRead, 503, "BUSINESS_TARGET_DB_UNAVAILABLE", Duration.ofSeconds(8), base);
            assertThat(target.peerInUseAtBorrow()).as("対象DB を待つ間に内部DB を借りていない").isZero();
            assertThat(internal.inUse()).isZero();
            assertThat(silentApp
                            .post(BusinessDataPaths.DEFINITION, member.token(), sample.body(SRC_SLOW))
                            .statusCode())
                    .as("VIEW は対象DB に接続しない")
                    .isEqualTo(200);
        }

        // ── B2: 検索・ラベルの1件読み ──

        private static Timed rows(BusinessDataTestApp app, Actor member, Map<String, Object> body) {
            return timed(() -> app.post(BusinessDataPaths.REFERENCE_ROWS, member.token(), body));
        }

        private static Map<String, Object> slowSearch(BusinessDataSampleSchema sample) {
            return sample.body(
                    SRC_SLOW, "column", "p", "conditions", List.of(Map.of("column", "l", "value", "見")), "page", 1);
        }

        /**
         * 2巡目 段1で PostgreSQL だけにした（理由は {@link #slowTarget(CapturedOutput)}）。失敗ごとの WARN の数
         * （{@link #assertOneWarningEach(String, String)}）は、もとは {@code BusinessDataSecretLeakIT.ReferenceReads#nothingLeaks} の
         * 時間切れの要求で確かめていたもの（3巡目 伏せ字で移した）。
         */
        @Test
        @DisplayName("a slow target makes the search and the label read 503 TIMEOUT by the 5 second statement limit")
        void slowRows(CapturedOutput output) {
            DatabaseProduct product = DatabaseProduct.POSTGRESQL;
            Env env = envs.get(product);
            Actor member = members.get(product);

            Timed[] sent = new Timed[2];
            String searchLogs =
                    segment(output, () -> sent[0] = rows(apps.get(product), member, slowSearch(env.sample())));
            String labelLogs = segment(
                    output,
                    () -> sent[1] =
                            rows(apps.get(product), member, env.sample().body(SRC_SLOW, "column", "a", "value", "x")));
            Timed search = sent[0];
            Timed label = sent[1];

            assertOneWarningEach(searchLogs, "検索の時間切れ");
            assertOneWarningEach(labelLogs, "ラベルの1件読みの時間切れ");
            for (Timed timed : List.of(search, label)) {
                assertProblem(
                        timed,
                        503,
                        "BUSINESS_TARGET_DB_TIMEOUT",
                        Duration.ofSeconds(10),
                        env.sample().target());
                assertThat(timed.elapsed()).as("文の上限 5 秒").isGreaterThanOrEqualTo(Duration.ofSeconds(4));
            }
            assertNoDriverMessages(output, env.sample().target());
        }

        /**
         * 失敗ごとの WARN の数（{@link #assertOneWarningEach(String, String)}）は、もとは
         * {@code BusinessDataSecretLeakIT.ReferenceReads#nothingLeaks} の食い違いの要求（PostgreSQL の LOOKUP の検索とラベルの1件読み）で
         * 確かめていたもの（3巡目 伏せ字で移した）。検索とラベルの1件読みは同じ読み取りの口（{@code ReferenceLookup} の行の読み取り）を
         * 通るため、ここではこのクラスの REFERENCE のラベルの1件読みの食い違いで、3 種類の DB で確かめる。
         */
        @ParameterizedTest(name = "{0}")
        @EnumSource(DatabaseProduct.class)
        @DisplayName("a label column missing from the target database makes the label read 409 MISMATCH")
        void mismatchRows(DatabaseProduct product, CapturedOutput output) {
            Env env = envs.get(product);

            Timed[] sent = new Timed[1];
            String logs = segment(
                    output,
                    () -> sent[0] = rows(
                            apps.get(product),
                            members.get(product),
                            env.sample().body(SRC_MISMATCH, "column", "a", "value", "見本")));
            Timed label = sent[0];

            assertOneWarningEach(logs, "ラベルの1件読みの食い違い");
            assertProblem(
                    label,
                    409,
                    "BUSINESS_TARGET_DB_MISMATCH",
                    Duration.ofSeconds(5),
                    env.sample().target());
            assertNoDriverMessages(output, env.sample().target());
        }

        /**
         * 2巡目 段1で、もとの {@code BusinessDataConnectionUsageIT.References#silentTargetForRows}（同じ要求で、対象DB を待つ間に内部DB を
         * 借りていないことを見ていた）の確かめをここへ足し、そちらを消した。
         */
        @Test
        @DisplayName("a silent target makes the search and the label read 503 UNAVAILABLE by the borrow limit")
        void silentRows() {
            BusinessDataSampleSchema sample =
                    envs.get(DatabaseProduct.POSTGRESQL).sample();
            Target base = sample.target();
            Actor member = silentApp.reader(schemaFull(sample));
            CountingDataSource internal = counter(silentApp, "dataSource");
            CountingDataSource target = counter(silentApp, "targetDataSource");
            internal.pairWith(target);

            for (Map<String, Object> body :
                    List.of(slowSearch(sample), sample.body(SRC_SLOW, "column", "a", "value", "x"))) {
                internal.reset();
                target.reset();

                Timed timed = rows(silentApp, member, body);

                assertProblem(timed, 503, "BUSINESS_TARGET_DB_UNAVAILABLE", Duration.ofSeconds(8), base);
                assertThat(target.peerInUseAtBorrow())
                        .as("対象DB を待つ間に内部DB を借りていない")
                        .isZero();
                assertThat(internal.inUse()).isZero();
            }
        }
    }
}
