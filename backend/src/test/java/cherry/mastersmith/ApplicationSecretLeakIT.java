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
package cherry.mastersmith;

import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.table;
import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.tableWithForeignKeys;
import static cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema.ITEM;
import static cherry.mastersmith.role.testsupport.RoleApi.entry;
import static cherry.mastersmith.role.testsupport.RoleApi.saveBody;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import cherry.mastersmith.access.testsupport.AdminTestUsers;
import cherry.mastersmith.access.web.AdminCheckController;
import cherry.mastersmith.audit.testsupport.FailingAuditEventRepositoryConfig;
import cherry.mastersmith.audit.testsupport.FailingAuditEventRepositoryConfig.FailingAuditEventRepository;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.auth.testsupport.TestSigningKeyEnvironmentPostProcessor;
import cherry.mastersmith.auth.testsupport.TestUserSuspension;
import cherry.mastersmith.businessdata.domain.ReferenceCheckResult;
import cherry.mastersmith.businessdata.domain.ReferenceCountState;
import cherry.mastersmith.businessdata.domain.ReferenceValue;
import cherry.mastersmith.businessdata.domain.TableQuery;
import cherry.mastersmith.businessdata.service.ReferenceLookup;
import cherry.mastersmith.businessdata.service.TableAccessResolution;
import cherry.mastersmith.businessdata.service.TableAccessResolver;
import cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture;
import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.RandomFieldMask;
import cherry.mastersmith.businessdata.testsupport.ReferenceTables;
import cherry.mastersmith.businessdata.web.BusinessDataPaths;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.RowLockHolder;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.dsl.domain.DslForeignKey;
import cherry.mastersmith.dsl.domain.DslMenuItem;
import cherry.mastersmith.dsl.domain.DslModel;
import cherry.mastersmith.dsl.domain.DslSchema;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.dsl.domain.LookupListItem;
import cherry.mastersmith.dsl.domain.LookupSearchItem;
import cherry.mastersmith.dsl.domain.OptionSource;
import cherry.mastersmith.dsl.domain.OptionSourceKind;
import cherry.mastersmith.dsl.domain.SearchOperator;
import cherry.mastersmith.dsl.domain.TableRef;
import cherry.mastersmith.dsl.service.ActiveDslModelHolder;
import cherry.mastersmith.dsl.service.SafeYamlLimits;
import cherry.mastersmith.dsl.service.SafeYamlReader;
import cherry.mastersmith.dslmanage.testsupport.DslApi;
import cherry.mastersmith.dslmanage.testsupport.DslYaml;
import cherry.mastersmith.group.testsupport.GroupApi;
import cherry.mastersmith.group.testsupport.GroupFixtures;
import cherry.mastersmith.invitation.domain.InvitationToken;
import cherry.mastersmith.invitation.testsupport.InvitationApi;
import cherry.mastersmith.invitation.testsupport.InvitationTestProperties;
import cherry.mastersmith.invitation.testsupport.ReceivedMails;
import cherry.mastersmith.mail.domain.MailFailureKind;
import cherry.mastersmith.mail.domain.MailRequest;
import cherry.mastersmith.mail.domain.MailSendResult;
import cherry.mastersmith.mail.service.MailSender;
import cherry.mastersmith.mail.testsupport.SmtpTestServer;
import cherry.mastersmith.navigation.testsupport.NavigationActors;
import cherry.mastersmith.navigation.testsupport.NavigationDslFixture;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.PermissionValues;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.role.testsupport.RoleApi;
import cherry.mastersmith.role.testsupport.RoleDslFixture;
import cherry.mastersmith.role.testsupport.RoleFixtures;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.domain.ReadPurpose;
import cherry.mastersmith.targetdb.domain.TargetReadOutcome;
import cherry.mastersmith.targetdb.service.TargetReadAccess;
import cherry.mastersmith.targetdb.service.TargetSchemaReader;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import cherry.mastersmith.user.domain.FontSize;
import cherry.mastersmith.user.domain.Language;
import cherry.mastersmith.user.domain.Password;
import cherry.mastersmith.user.domain.Theme;
import cherry.mastersmith.user.service.CreateUserResult;
import cherry.mastersmith.user.service.NewUser;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.MeApi;
import cherry.mastersmith.user.testsupport.TestHashingBarrier;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import cherry.mastersmith.useradmin.testsupport.UserAdminApi;
import cherry.mastersmith.useradmin.testsupport.UserAdminFixtures;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * アプリ全体の漏えいの防止のまとめた結合テスト（3巡目 伏せ字の決まりの 4。project.md の Forbidden、SEC-016・SEC-017）。
 *
 * <p>root のロガーを TRACE にした本物のアプリ（{@link MastersmithApplication}。内部DB は組み込みの H2、対象DB は PostgreSQL のコンテナ、
 * メールの受け手は JVM の中の SMTP）をクラスで1つ起こし、機能ごとの {@code *SecretLeakIT} が通していた主な流れをまとめて通す。入れた
 * 秘密の値（メールアドレス・氏名・パスワード・トークン・招待の URL・検索の文字・業務データの行の値と主キー・宛先・接続先と資格情報など）
 * が、確かめの範囲のロガーの行に出ないことを確かめる。
 *
 * <p>確かめの範囲は、ロガーの名前が {@code cherry.mastersmith} で始まる行と、{@code application.yaml} で OFF に固定したすべての
 * ロガー（{@link #FIXED_OFF_LOGGERS}。仕様書の PLT-061 の表。その下のロガーを含む）の行に限る（依頼者の決定、2026-12-16 の案B と、
 * 2段目での指揮役の決定）。OFF に固定したロガーは、固定が外されたら値が出て落ちる網にするために入れる（機能ごとの古い
 * {@code *SecretLeakIT} が見張っていた固定を引き継ぐ）。依存のライブラリの、固定していないロガー（Hibernate・Tomcat・Hikari・Spring の
 * トランザクションと Security・{@code DispatcherServlet} など）が DEBUG・TRACE で値を出すことは受け入れる（通常の運用では root を
 * INFO 以上にするため）。メソッドの呼び出しの追跡の行のうち、ロガーの名前が部品のクラスの名前になるもの
 * （dynamic logger のため。例: Spring Data の {@code SimpleJpaRepository}）も、依存のロガーとして範囲の外にする。root を TRACE に
 * するのは、アプリのロガーをすべて TRACE にするため。範囲の外の行も取り込み、追跡の行が実際に出ていて伏せ字（{@code [***]}）を含む
 * ことの確かめ（確かめが空振りしていないこと）には使う。
 *
 * <p>ログは、アプリと同じ JSON の書き方（root の {@code JSON_STDOUT} の書き方）でこのクラスの受け手にためる。root の TRACE は量が多く、
 * 標準出力に出すとテストの報告が大きくなるため、アプリが起きている間は標準出力の受け手を root から外し、終わったら戻す。ためた行は各
 * テストの終わりに取り出し、それまでに入れたすべての秘密の値（ほかのテストのものを含む）と照らす。テストの間に出た行も、次のテストの
 * 取り出しで照らす。行が見つかったときは、ロガーの名前と値の種類（ラベル）を並べて失敗する（値そのものは出さず、行の中の値はラベルに
 * 置き換える）。
 *
 * <p>受け手のテストの部品（JVM の中の SMTP の受け手）のロガーは、アプリではないため INFO にする（受け手は宛先と本文をそのまま出す）。
 *
 * <p>まとめた流れ（もとのクラス）: 起動と初期管理者（{@code AuthSecretLeakIT}・{@code UserSecretLeakIT.InitialAdmin}・
 * {@code TargetDbSecretLeakIT}）、認証・拒否・停止（{@code AuthSecretLeakIT}・{@code AccessSecretLeakIT}）、監査の書き込みの失敗
 * （{@code AuditSecretLeakIT}）、パスワードと表示の設定・排他の上限切れ・一意の違反（{@code UserSecretLeakIT}）、招待と登録
 * （{@code InvitationSecretLeakIT}）、メールの送信（{@code MailSecretLeakIT}）、利用者の管理（{@code UserAdminSecretLeakIT}）、
 * グループ（{@code GroupSecretLeakIT}）、ロールと権限（{@code RoleSecretLeakIT}）、メニュー（{@code NavigationSecretLeakIT}）、DSL
 * （{@code DslSecretLeakIT}・{@code SafeYamlReaderSecretLeakIT}）、対象DB の読み取り（{@code TargetDbSecretLeakIT}）、業務データの
 * 読み書きと他テーブル参照（{@code BusinessDataSecretLeakIT}）。もとのクラスは、型ごとの {@code toString} の上書きを外した後に消した
 * （3巡目 伏せ字の2段目）。このクラスへ移していない確かめ（行の排他の上限切れ・一意の違反の重なり・接続の失敗・ログの項目など）は、
 * もとの機能の結合テストへ移した。
 *
 * <p>OFF に固定したロガーの固定を外すと、このクラスのテストが落ちる（2段目で確かめた。Spring の本文と引数の3つは引数と本文が既定の
 * {@code toString} で出るため、{@code StatementCreatorUtils} はロールの持ち出しの YAML の適用の文の引数が出るため、
 * {@code org.hibernate.orm.jdbc.error} は利用者の一意の違反の文が出るため、JDBC のドライバー・メールの部品は接続先や宛先が出るため）。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ContainerRuntimeCheck.class)
class ApplicationSecretLeakIT {

    /** 招待の URL のベース（更新とログアウトの Origin にもなる）。 */
    private static final String BASE_URL = "http://leak-base.example.com";

    /** ログインで使うまちがったパスワード。 */
    private static final String WRONG = "まちがったパスワード-" + TestDatabase.randomSecret();

    /** 標準出力の受け手の名前（logback-spring.xml）。 */
    private static final String CONSOLE_APPENDER = "JSON_STDOUT";

    /** JVM の中の SMTP の受け手（テストの部品）のロガー。 */
    private static final String SMTP_RECEIVER_LOGGER = "org.subethamail";

    /** 確かめの範囲のアプリのロガーの名前の頭。 */
    private static final String APPLICATION_LOGGER_PREFIX = "cherry.mastersmith";

    /**
     * {@code application.yaml} で OFF に固定したロガー（仕様書の PLT-061 の表。確かめの範囲に入れる）。名前のとおりのロガーと、その下の
     * ロガー（{@code org.postgresql.core.v3} など）を範囲にする。
     */
    static final List<String> FIXED_OFF_LOGGERS = List.of(
            // JDBC のドライバー（接続先・ユーザー名・例外の文）
            "org.mariadb.jdbc",
            "org.postgresql",
            "com.mysql.cj",
            // メールの部品（宛先・SMTP の応答・資格情報）
            "org.eclipse.angus",
            "jakarta.mail",
            // Hibernate の SQL の失敗のログ（一意の制約の違反の文に重なった値）
            "org.hibernate.orm.jdbc.error",
            // Tomcat がサーブレットの外へ出た例外を出す ERROR
            "org.apache.catalina.core.ContainerBase.[Tomcat].[localhost].[/].[dispatcherServlet]",
            // Spring の JDBC の部品の文の引数の値
            "org.springframework.jdbc.core.StatementCreatorUtils",
            // Spring MVC の要求と応答の本文・コントローラーの引数
            "org.springframework.web.servlet.mvc.method.annotation.RequestResponseBodyMethodProcessor",
            "org.springframework.web.servlet.mvc.method.annotation.HttpEntityMethodProcessor",
            "org.springframework.web.method.HandlerMethod");

    private static final Pattern LOGGER_FIELD = Pattern.compile("\"logger\":\"([^\"]*)\"");

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    // 業務データの目印（数の目印は、乱数の数字に偶然に当たらないよう 10 桁にする）。

    /** 違反と拒否を起こす表。 */
    private static final String LEAKY = "leaky";

    /** {@link #LEAKY} に前もって置く行の主キーの値。 */
    private static final String KEY_MARK = "1864297531";

    /** {@link #LEAKY} の一意の値の目印（DB の一意の制約にだけ当たる）。 */
    private static final String UNIQUE_MARK = "zz-asl-unique-4d70";

    /** 対象DB に無い一覧の列（DSL と対象DB の食い違い）。 */
    private static final String GHOST = "ghost";

    /** 参照先の行の値の目印。 */
    private static final String TARGET_MARK = "zz-asl-refw-target-3f81";

    private final BusinessDataSampleSchema sample = new BusinessDataSampleSchema(DatabaseProduct.POSTGRESQL);

    private final LogCapture capture = new LogCapture();

    /** これまでに入れたすべての秘密の値（ラベル → 値）。 */
    private final Map<String, String> allSecrets = new LinkedHashMap<>();

    private final String signingKey = TestSigningKeyEnvironmentPostProcessor.randomKey(32);

    /** 設定の初期管理者のメールアドレス（大文字と小文字を混ぜる。アプリは小文字にそろえて保存する）。 */
    private final String configuredAdminEmail = "Leak.Admin." + TestDatabase.randomSecret() + "@Example.com";

    private final String adminEmail = configuredAdminEmail.toLowerCase(Locale.ROOT);

    private final String adminPassword = "初期管理者-" + TestDatabase.randomSecret();

    private ReferenceTables tables;

    private SmtpTestServer receiver;

    private BusinessDataTestApp app;

    private List<String> startupLines;

    @BeforeAll
    void start(@TempDir Path dir) {
        sample.start();
        tables = new ReferenceTables(sample);
        createBusinessObjects();
        receiver = SmtpTestServer.builder().start();
        List<String> args = new ArrayList<>(List.of(
                "--logging.level.root=TRACE",
                "--logging.level." + SMTP_RECEIVER_LOGGER + "=INFO",
                "--mastersmith.auth.signing-key=" + signingKey,
                "--mastersmith.auth.initial-admin.email=" + configuredAdminEmail,
                "--mastersmith.auth.initial-admin.password=" + adminPassword,
                "--spring.mail.host=localhost",
                "--spring.mail.port=" + receiver.port(),
                "--mastersmith.mail.from=" + InvitationTestProperties.FROM,
                "--mastersmith.web.base-url=" + BASE_URL,
                "--mastersmith.invitation.cleanup.cron=-",
                // 参照先の文の上限を 1 秒にして、時間切れの失敗を早く起こす（BusinessDataSecretLeakIT と同じ）。
                "--mastersmith.target-db.query-timeout.reference=1s"));
        for (String protocol : List.of("smtp", "smtps")) {
            for (String key : List.of("connectiontimeout", "timeout", "writetimeout")) {
                args.add("--spring.mail.properties.mail." + protocol + "." + key + "="
                        + InvitationTestProperties.TIMEOUT_MILLIS);
            }
        }
        app = BusinessDataTestApp.start(
                dir.resolve("app"),
                sample.target(),
                sample.writer(),
                new Class<?>[] {FailingAuditEventRepositoryConfig.class, TestHashingBarrier.Config.class},
                List.of(capture.attacher()),
                args.toArray(String[]::new));
        failing().mode(FailingAuditEventRepositoryConfig.Mode.NONE);
        startupLines = capture.drain();
    }

    @AfterAll
    void stop() {
        try {
            List<String> rest = capture.drain();
            if (app != null) {
                // root の水準を本番の既定（INFO）に戻す（同じ JVM のほかのテストへ TRACE を残さない）。
                app.bean(LoggingSystem.class).setLogLevel(LoggingSystem.ROOT_LOGGER_NAME, LogLevel.INFO);
            }
            capture.detach();
            assertNoLeak("after all", rest, allSecrets);
        } finally {
            try {
                if (app != null) {
                    app.close();
                }
                if (receiver != null) {
                    receiver.close();
                }
            } finally {
                sample.stop();
            }
        }
    }

    /** 業務データの4つの組の表・ビュー・行を置く（BusinessDataSecretLeakIT と同じ形）。 */
    private void createBusinessObjects() {
        sample.addObjects("CREATE TABLE %s" + LEAKY + " (id INTEGER NOT NULL PRIMARY KEY,"
                + " code VARCHAR(40) NULL UNIQUE, item_id INTEGER NULL REFERENCES %s" + ITEM + " (id),"
                + " qty INTEGER NULL CHECK (qty >= 0), at TIMESTAMP NULL, v VARCHAR(50) NULL)");
        sample.database()
                .execute("INSERT INTO " + sample.database().q(sample.schema()) + "." + LEAKY + " (id, code) VALUES ("
                        + KEY_MARK + ", '" + UNIQUE_MARK + "')");
        tables.createApi();
        sample.addObjects(
                "CREATE TABLE %stgtghost (id INTEGER NOT NULL PRIMARY KEY, v VARCHAR(40) NULL)",
                "INSERT INTO %stgtghost (id, v) VALUES (1, '" + ReferenceTables.VALUE_MARK + "')",
                "CREATE VIEW %sslow_ref AS SELECT id, pg_sleep(8)::text AS v, l FROM %stgt",
                "CREATE TABLE %ssrc_ghost (id INTEGER NOT NULL PRIMARY KEY)",
                "CREATE TABLE %ssrc_slow (id INTEGER NOT NULL PRIMARY KEY)");
        tables.createWrite();
        tables.createFailing();
        sample.addObjects("INSERT INTO %s" + ReferenceTables.W_TGT + " (id, v, l) VALUES (90, '" + TARGET_MARK + "', '"
                + TARGET_MARK + "')");
    }

    private static DslTable lookupSource(String name, String column, OptionSource options) {
        return table(
                name,
                false,
                List.of("id"),
                BusinessDataDslFixture.column("id").dbType("int4").build(),
                BusinessDataDslFixture.column(column)
                        .form(FormPart.LOOKUP)
                        .options(options)
                        .build());
    }

    /** 業務データの4つの組の表をすべて置いた DSL（BusinessDataSecretLeakIT と同じ形）。 */
    private DslModel businessModel() {
        List<DslTable> extra = new ArrayList<>();
        extra.add(tableWithForeignKeys(
                LEAKY,
                List.of("id"),
                List.of(new DslForeignKey(List.of("item_id"), ITEM, List.of("id"))),
                BusinessDataDslFixture.column("id").dbType("int4").build(),
                // DSL では unique にしない（DB の制約の違反と、違反の後の確かめの経路を通す）。
                BusinessDataDslFixture.column("code").length(40).build(),
                BusinessDataDslFixture.column("item_id").dbType("int4").build(),
                BusinessDataDslFixture.column("qty").dbType("int4").build(),
                BusinessDataDslFixture.column("at").dbType("timestamp").build(),
                BusinessDataDslFixture.column("v").length(50).build()));
        extra.addAll(List.of(tables.apiTables()));
        extra.add(table(
                "tgtghost",
                false,
                List.of("id"),
                BusinessDataDslFixture.column("id").dbType("int4").build(),
                BusinessDataDslFixture.column("v").build(),
                BusinessDataDslFixture.column(GHOST).build()));
        extra.add(table(
                "slow_ref",
                true,
                List.of("id"),
                BusinessDataDslFixture.column("id").dbType("int4").build(),
                BusinessDataDslFixture.column("v").build(),
                BusinessDataDslFixture.column("l").build()));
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
                        List.of(new LookupListItem(GHOST, 1)))));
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

    // ---- 共通の部品 ----

    private int port() {
        return app.port();
    }

    private JdbcTemplate jdbc() {
        return app.bean(JdbcTemplate.class);
    }

    private UserAccountService users() {
        return app.bean(UserAccountService.class);
    }

    private FailingAuditEventRepository failing() {
        return app.bean(FailingAuditEventRepository.class);
    }

    private RoleActors roleActors() {
        return new RoleActors(
                users(),
                app.bean(RefreshTokenRevocationService.class),
                app.bean(PlatformTransactionManager.class),
                port());
    }

    private long lastAuditEventId() {
        Long id = jdbc().queryForObject("SELECT COALESCE(MAX(audit_event_id), 0) FROM audit_events", Long.class);
        return id == null ? 0 : id;
    }

    private String auditRowsAfter(long auditEventId) {
        return jdbc().queryForList("SELECT * FROM audit_events WHERE audit_event_id > ?", auditEventId).stream()
                .map(row -> String.valueOf(row.values()))
                .reduce("", (left, right) -> left + "\n" + right);
    }

    private String passwordHash(long userId) {
        return jdbc().queryForObject("SELECT password_hash FROM users WHERE user_id = ?", String.class, userId);
    }

    /**
     * テストの終わりに、ためた行を取り出し、このテストの秘密の値を全体に足して、すべての秘密の値と照らす。
     *
     * @param scope 確かめの名前（失敗の文に出す）
     * @param secrets このテストの秘密の値
     * @return 取り出した行
     */
    private List<String> drainAndCheck(String scope, Secrets secrets) {
        List<String> lines = capture.drain();
        secrets.values.forEach((label, value) -> allSecrets.put(scope + ": " + label, value));
        assertNoLeak(scope, lines, allSecrets);
        return lines;
    }

    /**
     * 確かめの範囲の行（{@link #inScope(String)}）の中に秘密の値が無いことを確かめる。見つかったら、ロガーの名前と値の種類を並べて
     * 失敗する（値は出さない）。行は先に乱数の欄（トレースID・スパンID・Problem Details の type の URL の番号）を伏せてから照らす
     * （{@link RandomFieldMask}）。
     *
     * @param scope 確かめの名前
     * @param lines 行
     * @param secrets 秘密の値（ラベル → 値）
     */
    static void assertNoLeak(String scope, List<String> lines, Map<String, String> secrets) {
        secrets.forEach((label, value) ->
                assertThat(value).as("秘密の値が空では確かめられない: %s", label).isNotBlank());
        Map<String, Set<String>> found = new TreeMap<>();
        Map<String, Integer> counts = new TreeMap<>();
        Map<String, String> examples = new TreeMap<>();
        for (String raw : lines) {
            String logger = loggerOf(raw);
            if (!inScope(logger)) {
                continue;
            }
            String line = RandomFieldMask.mask(raw);
            for (Map.Entry<String, String> secret : secrets.entrySet()) {
                if (line.contains(secret.getValue())) {
                    found.computeIfAbsent(logger, key -> new TreeSet<>()).add(secret.getKey());
                    counts.merge(logger, 1, Integer::sum);
                    examples.putIfAbsent(logger, excerpt(line, secrets));
                }
            }
        }
        if (found.isEmpty()) {
            return;
        }
        StringBuilder message = new StringBuilder("[" + scope + "] 秘密の値がログに出た（ロガー: 値の種類、行の数）\n");
        found.forEach((logger, labels) -> message.append("  ")
                .append(logger)
                .append(": ")
                .append(String.join(" | ", labels))
                .append(" (")
                .append(counts.get(logger))
                .append(")\n    例: ")
                .append(examples.get(logger))
                .append('\n'));
        fail(message.toString());
    }

    /** 行のロガーの名前（JSON でない行は {@code <not json>}）。JSON の書き方は message より前に logger を置く。 */
    static String loggerOf(String line) {
        Matcher matcher = LOGGER_FIELD.matcher(line);
        return matcher.find() ? matcher.group(1) : "<not json>";
    }

    /**
     * 確かめの範囲のロガーか。{@code cherry.mastersmith} で始まるロガーと、OFF に固定したロガー（{@link #FIXED_OFF_LOGGERS}）とその
     * 下のロガー。JSON としてロガーの名前が読めない行も、念のため範囲に入れる。
     *
     * @param logger ロガーの名前
     * @return 範囲なら true
     */
    static boolean inScope(String logger) {
        return isOrUnder(logger, APPLICATION_LOGGER_PREFIX)
                || FIXED_OFF_LOGGERS.stream().anyMatch(fixed -> isOrUnder(logger, fixed))
                || logger.equals("<not json>");
    }

    private static boolean isOrUnder(String logger, String name) {
        return logger.equals(name) || logger.startsWith(name + ".");
    }

    /** 行の中の秘密の値をラベルに置き換えて、先頭の 400 文字にする。 */
    private static String excerpt(String line, Map<String, String> secrets) {
        String text = line;
        List<Map.Entry<String, String>> ordered = new ArrayList<>(secrets.entrySet());
        ordered.sort(Comparator.comparingInt(
                        (Map.Entry<String, String> entry) -> entry.getValue().length())
                .reversed());
        for (Map.Entry<String, String> secret : ordered) {
            text = text.replace(secret.getValue(), "<" + secret.getKey() + ">");
        }
        return text.length() > 400 ? text.substring(0, 400) + "…" : text;
    }

    /**
     * 行の中から、メッセージが条件に合うものを取り出す。
     *
     * @param lines 行
     * @param needle 行に含まれる文字（JSON を読む行を絞る）
     * @param condition メッセージの条件
     * @return メッセージ
     */
    static List<String> messages(List<String> lines, String needle, Predicate<String> condition) {
        List<String> messages = new ArrayList<>();
        for (String line : lines) {
            if (!line.contains(needle) || !line.startsWith("{")) {
                continue;
            }
            Map<String, Object> record = MAPPER.readValue(line, new TypeReference<Map<String, Object>>() {});
            String message = String.valueOf(record.get("message"));
            if (condition.test(message)) {
                messages.add(message);
            }
        }
        return messages;
    }

    /**
     * 追跡の行（メッセージが指定の頭で始まるもの）が出ていて、伏せ字を含む行があることを確かめる（引数や戻り値が null の行は伏せ字を
     * 含まないため、すべての行には求めない。値が出ていないことは秘密の値の照らし合わせが確かめる）。
     *
     * @param lines 行
     * @param prefixes メッセージの頭（例 {@code ENTER LoginService#login(}）
     */
    static void assertMaskedTrace(List<String> lines, String... prefixes) {
        for (String prefix : prefixes) {
            assertThat(messages(lines, prefix, message -> message.startsWith(prefix)))
                    .as("追跡の行がある: %s", prefix)
                    .isNotEmpty()
                    .anySatisfy(message -> assertThat(message).contains("[***]"));
        }
    }

    /**
     * 追跡の行（メッセージが指定の頭で始まるもの）が出ていることを確かめる（引数と戻り値が数や列挙だけのメソッドなど、伏せ字を
     * 含まないことがあるもの）。
     *
     * @param lines 行
     * @param prefixes メッセージの頭
     */
    static void assertTrace(List<String> lines, String... prefixes) {
        for (String prefix : prefixes) {
            assertThat(messages(lines, prefix, message -> message.startsWith(prefix)))
                    .as("追跡の行がある: %s", prefix)
                    .isNotEmpty();
        }
    }

    /**
     * Spring Data の repository の入るときの追跡の行（実体のクラスの名前で出る）が出ていて、伏せ字を含むことを確かめる。
     *
     * @param lines 行
     * @param method {@code Repository#メソッドの名前(} の形
     */
    static void assertMaskedRepositoryTrace(List<String> lines, String method) {
        assertThat(messages(lines, method, message -> message.startsWith("ENTER ") && message.contains(method)))
                .as("追跡の行がある: %s", method)
                .isNotEmpty()
                .anySatisfy(message -> assertThat(message).contains("[***]"));
    }

    /** 秘密の値の組（ラベル → 値）。 */
    static final class Secrets {

        private final Map<String, String> values = new LinkedHashMap<>();

        Secrets add(String label, String value) {
            values.put(label, value);
            return this;
        }

        String[] values() {
            return values.values().toArray(String[]::new);
        }
    }

    // ---- 起動 ----

    @Test
    @DisplayName("the startup with the initial admin writes no admin credential, signing key or target-db credential")
    void startup() {
        Secrets secrets = new Secrets()
                .add("initial admin email (configured)", configuredAdminEmail)
                .add("initial admin email", adminEmail)
                .add("initial admin email (upper)", adminEmail.toUpperCase(Locale.ROOT))
                .add("initial admin password", adminPassword)
                .add("signing key", signingKey)
                .add("target-db reader user", sample.reader())
                .add("target-db reader password", sample.readerPassword())
                .add("target-db writer user", sample.writer().user())
                .add("target-db writer password", sample.writer().password())
                .add(
                        "target-db host:port",
                        sample.target().host() + ":" + sample.target().port());
        secrets.values.forEach((label, value) -> allSecrets.put("startup: " + label, value));

        assertThat(startupLines).as("起動の行がたまっている").isNotEmpty();
        assertNoLeak("startup", startupLines, allSecrets);
        assertMaskedTrace(startupLines, "ENTER UserAccountService#rescueInitialAdmin(");
    }

    @Test
    @DisplayName("reading the target schema writes neither the target-db credential nor the connection target")
    void targetSchemaRead() {
        TargetSchemaReader reader = app.bean(TargetSchemaReader.class);

        assertThat(reader.readSchema(ReadPurpose.GENERATE)).isNotNull();

        List<String> lines = drainAndCheck(
                "target schema",
                new Secrets()
                        .add("reader user", sample.reader())
                        .add("reader password", sample.readerPassword())
                        .add("writer user", sample.writer().user())
                        .add("writer password", sample.writer().password())
                        .add(
                                "host:port",
                                sample.target().host() + ":" + sample.target().port()));
        assertTrace(lines, "ENTER JdbcTargetSchemaReader#readSchema(GENERATE)");
        assertMaskedTrace(lines, "EXIT  JdbcTargetSchemaReader#readSchema(");
    }

    // ---- 認証・アクセスの拒否・監査 ----

    @Nested
    @DisplayName("authentication and access")
    class Authentication {

        private static final String CRAFTED_PATH = "/api/admin/..;/secret";

        @Test
        @DisplayName("login, failure, refresh, logout, denial, suspension and the DSL preview leak no credential")
        void loginFlow() {
            AuthApi api = new AuthApi(port());
            HttpTestClient client = new HttpTestClient(port());
            long auditBefore = lastAuditEventId();
            String memberEmail = "leak-member-" + UUID.randomUUID() + "@example.com";
            String memberPassword = "利用者-" + TestDatabase.randomSecret();
            long memberId = TestUserAccounts.create(users(), memberEmail, memberPassword, false);
            TestUserSuspension suspension = new TestUserSuspension(
                    new TransactionTemplate(app.bean(PlatformTransactionManager.class)),
                    users(),
                    app.bean(RefreshTokenRevocationService.class));

            HttpResponse<String> login = api.login(adminEmail, adminPassword);
            String accessToken = AuthApi.accessToken(login);
            String cookie = AuthApi.cookieValue(login);
            HttpResponse<String> failed = api.login(adminEmail, WRONG);
            HttpResponse<String> refreshed = api.refresh(cookie, BASE_URL);
            String newAccessToken = AuthApi.accessToken(refreshed);
            String newCookie = AuthApi.cookieValue(refreshed);
            HttpResponse<String> preview =
                    client.get("/api/admin/dsl/preview", "Authorization", "Bearer " + newAccessToken);
            api.logout(newCookie, BASE_URL);
            HttpResponse<String> memberLogin = api.login(memberEmail, memberPassword);
            String memberToken = AuthApi.accessToken(memberLogin);
            String memberCookie = AuthApi.cookieValue(memberLogin);
            HttpResponse<String> denied =
                    client.get(AdminCheckController.PATH, "Authorization", "Bearer " + memberToken);
            HttpResponse<String> unauthenticated = client.get(AdminCheckController.PATH);
            HttpResponse<String> crafted = client.get(CRAFTED_PATH);
            List<String> tokenHashes = jdbc().queryForList("SELECT token_hash FROM refresh_tokens", String.class);
            assertThat(suspension.suspend(memberId)).isEqualTo(1);
            List<HttpResponse<String>> suspended = List.of(
                    api.login(memberEmail, memberPassword),
                    api.refresh(memberCookie, BASE_URL),
                    client.get("/api/me/preferences", "Authorization", "Bearer " + memberToken));

            assertThat(List.of(login, failed, refreshed, memberLogin, denied, unauthenticated, crafted))
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(200, 401, 200, 200, 403, 401, 400);
            assertThat(preview.statusCode()).isLessThan(500);
            assertThat(suspended).extracting(HttpResponse::statusCode).containsOnly(401);
            Secrets secrets = new Secrets()
                    .add("admin access token", accessToken)
                    .add("admin refresh token", cookie)
                    .add("admin access token (refreshed)", newAccessToken)
                    .add("admin refresh token (refreshed)", newCookie)
                    .add("wrong password", WRONG)
                    .add(
                            "admin password hash",
                            jdbc().queryForObject(
                                            "SELECT password_hash FROM users WHERE email = ?",
                                            String.class,
                                            adminEmail))
                    .add("member email", memberEmail)
                    .add("member password", memberPassword)
                    .add("member password hash", passwordHash(memberId))
                    .add("member access token", memberToken)
                    .add("member refresh token", memberCookie)
                    .add("bcrypt hash prefix", "$2a$")
                    .add("crafted path", "..;");
            for (int i = 0; i < tokenHashes.size(); i++) {
                secrets.add("refresh token hash " + i, tokenHashes.get(i))
                        .add(
                                "refresh token hash (upper) " + i,
                                tokenHashes.get(i).toUpperCase(Locale.ROOT));
            }
            List<String> lines = drainAndCheck("authentication", secrets);

            assertMaskedTrace(lines, "ENTER LoginService#login(", "ENTER AuthController#login(");
            assertThat(failed.body()).doesNotContain(WRONG).doesNotContain("USER_NOT_FOUND");
            for (HttpResponse<String> response : suspended) {
                assertThat(response.body()).doesNotContain(memberEmail).doesNotContain("SUSPENDED");
            }
            // 監査の行は、ログインで入れたメールアドレスを entered_email に持つ（決まった項目）ため、パスワード・トークン・ハッシュを見る。
            assertThat(auditRowsAfter(auditBefore))
                    .doesNotContain(
                            adminPassword, memberPassword, WRONG, accessToken, cookie, newAccessToken, newCookie)
                    .doesNotContain(memberToken, memberCookie, "$2a$");
        }

        /**
         * 監査の書き込みの失敗。記録の失敗の ERROR は、記録しようとした項目として入力されたメールアドレス（{@code enteredEmail}）を
         * 載せる決まった振る舞い（{@code docs/spec/02-errors-security.md} の注「食い違い」。依頼者の判断に残した）のため、メールアドレスは
         * ここでは確かめず、もとの {@code AuditSecretLeakIT} と同じくパスワードとトークンを確かめる。
         */
        @Test
        @DisplayName("a login whose audit write fails leaks no password or token")
        void auditWriteFailure() {
            AuthApi api = new AuthApi(port());
            String email = "leak-audit-" + UUID.randomUUID() + "@example.com";
            String password = "監査-" + TestDatabase.randomSecret();
            TestUserAccounts.create(users(), email, password, false);
            HttpResponse<String> login;
            failing().mode(FailingAuditEventRepositoryConfig.Mode.APPEND_FAILURE);
            try {
                login = api.login(email, password);
            } finally {
                failing().mode(FailingAuditEventRepositoryConfig.Mode.NONE);
            }

            assertThat(login.statusCode()).isEqualTo(200);
            List<String> lines = drainAndCheck(
                    "audit write failure",
                    new Secrets()
                            .add("password", password)
                            .add("access token", AuthApi.accessToken(login))
                            .add("refresh token", AuthApi.cookieValue(login)));
            assertMaskedTrace(lines, "ENTER LoginService#login(");
        }
    }

    // ---- 利用者（パスワード・表示の設定・排他・一意の違反） ----

    @Nested
    @DisplayName("users")
    class Users {

        @Test
        @DisplayName(
                "password changes, preference saves and rejected zones leak no password, hash, token, email or name")
        void passwordAndPreferences() {
            String email = "leak-me-" + UUID.randomUUID() + "@example.com";
            String current = TestDatabase.randomSecret();
            String next = TestDatabase.randomSecret();
            String confirmation = TestDatabase.randomSecret();
            String name = "Leak Name " + TestDatabase.randomSecret();
            String markZone = "ZONEMARK" + UUID.randomUUID().toString().replace("-", "");
            String markName = "NAMEMARK" + UUID.randomUUID().toString().replace("-", "");
            long numericZone = 947_261_835_023L;
            long userId = TestUserAccounts.create(users(), email, current, false);
            HttpResponse<String> login = new AuthApi(port()).login(email, current);
            String accessToken = AuthApi.accessToken(login);
            String refreshToken = AuthApi.cookieValue(login);
            MeApi me = new MeApi(port());
            long auditBefore = lastAuditEventId();

            List<HttpResponse<String>> responses = List.of(
                    me.changePassword(accessToken, current, next, confirmation),
                    me.changePassword(accessToken, confirmation, next, next),
                    me.changePassword(accessToken, current, next, next),
                    me.putPreferences(accessToken, name, "en", "dark", "lg"),
                    me.putPreferences(accessToken, email, "EN", "system", "md"),
                    me.getPreferences(accessToken),
                    me.putPreferencesWithZone(accessToken, markName, "en", "dark", "lg", markZone),
                    me.putPreferencesWithZone(accessToken, markName, "en", "dark", "lg", numericZone),
                    me.putPreferencesWithZone(accessToken, markName, "en", "dark", "lg", "Asia/Tokyo"),
                    me.getPreferences(accessToken));

            assertThat(responses)
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(400, 400, 204, 200, 400, 200, 400, 400, 200, 200);
            Secrets secrets = new Secrets()
                    .add("current password", current)
                    .add("new password", next)
                    .add("confirmation", confirmation)
                    .add("password hash", passwordHash(userId))
                    .add("access token", accessToken)
                    .add("refresh token", refreshToken)
                    .add("email", email)
                    .add("display name", name)
                    .add("rejected zone", markZone)
                    .add("rejected numeric zone", Long.toString(numericZone))
                    .add("display name (zone)", markName);
            List<String> lines = drainAndCheck("password and preferences", secrets);

            assertMaskedTrace(
                    lines,
                    "ENTER UserPreferencesService#changePassword(",
                    "ENTER UserPreferencesService#savePreferences(");
            for (HttpResponse<String> response : List.of(responses.get(0), responses.get(1), responses.get(4))) {
                assertThat(response.body()).doesNotContain(current, next, confirmation, email);
            }
            assertThat(auditRowsAfter(auditBefore)).doesNotContain(current, next, confirmation, email, "$2a$");
        }

        @Test
        @DisplayName("a lock timeout of the preferences update leaks no user row value")
        void preferencesLockTimeout() throws Exception {
            String email = "lock-leak-me-" + TestDatabase.randomSecret() + "@example.com";
            String password = TestDatabase.randomSecret();
            long userId = TestUserAccounts.create(users(), email, password, false);
            String displayName = "Held " + TestDatabase.randomSecret();
            jdbc().update("UPDATE users SET display_name = ? WHERE user_id = ?", displayName, userId);
            String token = AuthApi.accessToken(new AuthApi(port()).login(email, password));
            String newName = "Saving " + TestDatabase.randomSecret();
            String databaseUrl = app.bean(Environment.class).getProperty("spring.datasource.url");

            HttpResponse<String> response;
            try (RowLockHolder holder =
                    RowLockHolder.hold(databaseUrl, "SELECT user_id FROM users WHERE user_id = ? FOR UPDATE", userId)) {
                assertThat(holder.lockedRows()).isEqualTo(1);
                response = new MeApi(port()).putPreferences(token, newName, "en", "dark", "lg");
            }

            assertThat(response.statusCode()).isEqualTo(500);
            assertThat(HttpTestClient.json(response)).containsEntry("code", "INTERNAL_ERROR");
            Secrets secrets = new Secrets()
                    .add("email", email)
                    .add("display name", displayName)
                    .add("password hash", passwordHash(userId))
                    .add("new display name", newName)
                    .add("password", password)
                    .add("H2 internal exception", "MVStoreException");
            List<String> lines = drainAndCheck("preferences lock timeout", secrets);

            assertThat(response.body()).doesNotContain(secrets.values());
            assertTrace(lines, "EXCEPTION UserPreferencesService#");
        }

        @Test
        @DisplayName("overlapping creations of the same email leak neither the email nor the violation text")
        void uniqueViolation() throws Exception {
            String email = "uniq-leak-" + UUID.randomUUID() + "@example.com";
            String password = TestDatabase.randomSecret();
            TestHashingBarrier encoder = app.bean(TestHashingBarrier.class);
            ExecutorService executor = Executors.newFixedThreadPool(2);
            List<CreateUserResult> results;
            try {
                encoder.barrier(new CyclicBarrier(2));
                Future<CreateUserResult> first = executor.submit(() -> users().createUser(newUser(email, password)));
                Future<CreateUserResult> second = executor.submit(() -> users().createUser(newUser(email, password)));
                results = List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));
            } finally {
                encoder.barrier(null);
                executor.shutdownNow();
            }

            assertThat(results)
                    .as("重なりは1件の作成と1件の登録済みになる（違反が起きたことの確かめ）")
                    .filteredOn(CreateUserResult.Created.class::isInstance)
                    .hasSize(1);
            assertThat(results)
                    .filteredOn(CreateUserResult.EmailAlreadyUsed.class::isInstance)
                    .hasSize(1);
            List<String> lines = drainAndCheck(
                    "user unique violation",
                    new Secrets()
                            .add("email", email)
                            .add("email (upper)", email.toUpperCase(Locale.ROOT))
                            .add("password", password)
                            .add("violation text", "PUBLIC.UK_USERS_EMAIL"));
            assertMaskedTrace(lines, "ENTER UserAccountService#createUser(");
        }

        private static NewUser newUser(String email, String password) {
            return new NewUser(
                    email, "重なり の 確かめ", new Password(password), Language.JA, Theme.LIGHT, FontSize.MD, false);
        }
    }

    // ---- 招待と登録・メールの送信 ----

    @Nested
    @DisplayName("invitations and mail")
    class InvitationsAndMail {

        @Test
        @DisplayName(
                "invite, resend, verify and complete (success and refusal) leak no secret to logs, audit or errors")
        void invitationFlow() {
            String inviterEmail = "leak-inviter-" + UUID.randomUUID() + "@example.com";
            String inviterPassword = TestDatabase.randomSecret();
            String invitee = "leak-invitee-" + UUID.randomUUID() + "@example.com";
            String password = TestDatabase.randomSecret() + "Aa";
            String displayName = "Leak Invitee " + TestDatabase.randomSecret();
            TestUserAccounts.create(users(), inviterEmail, inviterPassword, true);
            String inviter = AuthApi.accessToken(new AuthApi(port()).login(inviterEmail, inviterPassword));
            InvitationApi api = new InvitationApi(port());
            long auditBefore = lastAuditEventId();

            HttpResponse<String> created = api.invite(inviter, invitee, "ja");
            String first = ReceivedMails.lastToken(receiver);
            long id = ((Number) HttpTestClient.json(created).get("invitationId")).longValue();
            HttpResponse<String> resent = api.resend(inviter, id);
            String token = ReceivedMails.lastToken(receiver);
            List<HttpResponse<String>> errors = new ArrayList<>();
            errors.add(api.invite(inviter, invitee, "ja"));
            errors.add(api.invite(inviter, invitee + "\r\n", "ja"));
            HttpResponse<String> verified = api.verify(token);
            errors.add(api.verify(first));
            errors.add(api.completeWith(first, displayName, password, password, "ja"));
            errors.add(api.completeWith(token, displayName, password, password + "x", "ja"));
            HttpResponse<String> completed = api.completeWith(token, displayName, password, password, "ja");
            errors.add(api.completeWith(token, displayName, password, password, "ja"));

            assertThat(List.of(created, resent, verified, completed))
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(201, 200, 200, 204);
            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(409, 400, 404, 404, 400, 404);
            Secrets secrets = new Secrets()
                    .add("inviter email", inviterEmail)
                    .add("inviter password", inviterPassword)
                    .add("inviter access token", inviter)
                    .add("invitee email", invitee)
                    .add("registration password", password)
                    .add("registration display name", displayName)
                    .add("registration link", "register#token");
            addInvitationToken(secrets, "first token", first);
            addInvitationToken(secrets, "token", token);
            List<String> lines = drainAndCheck("invitation", secrets);

            assertMaskedTrace(
                    lines,
                    "ENTER InvitationService#invite(",
                    "ENTER UserAccountService#createUser(",
                    "ENTER RegistrationService#complete(");
            for (HttpResponse<String> response : errors) {
                assertThat(response.body()).doesNotContain(secrets.values());
            }
            for (HttpResponse<String> response : List.of(created, resent)) {
                assertThat(response.body()).doesNotContain(token).doesNotContain(first);
            }
            assertThat(auditRowsAfter(auditBefore))
                    .doesNotContain(secrets.values())
                    .doesNotContain("$2a$");
        }

        private static void addInvitationToken(Secrets secrets, String label, String token) {
            String hash = HexFormat.of().formatHex(new InvitationToken(token).hash());
            secrets.add(label, token)
                    .add(label + " hash", hash)
                    .add(label + " hash (upper)", hash.toUpperCase(Locale.ROOT))
                    .add(label + " link", BASE_URL + "/register#token=" + token);
        }

        @Test
        @DisplayName("a sent mail and an input error leak neither the recipient nor the values")
        void directMail() {
            MailSender sender = app.bean(MailSender.class);
            String token = TestDatabase.randomSecret();
            String recipient = "m" + token.substring(1, 9) + "@example.com";
            String upper = "Upper" + token.substring(1, 9) + "@example.com";
            String link = BASE_URL + "/register#token=" + token;
            int before = receiver.messages().size();

            MailSendResult sent = sender.send(new MailRequest(
                    "invitation", "ja", recipient, Map.of("registrationUrl", link, "validityHours", "72")));
            MailSendResult invalid = sender.send(
                    new MailRequest("invitation", "ja", upper, Map.of("registrationUrl", link, "validityHours", "72")));

            assertThat(sent).isEqualTo(MailSendResult.sent());
            assertThat(invalid.failureKind()).isEqualTo(MailFailureKind.INVALID_INPUT);
            assertThat(receiver.messages()).hasSize(before + 1);
            List<String> lines = drainAndCheck(
                    "mail",
                    new Secrets()
                            .add("recipient", recipient)
                            .add("recipient (invalid)", upper)
                            .add("token", token)
                            .add("link", link));
            assertMaskedTrace(lines, "ENTER SmtpMailSender#send(", "EXIT  SmtpMailSender#send(");
        }
    }

    // ---- 利用者の管理 ----

    @Nested
    @DisplayName("user administration")
    class UserAdministration {

        /** 排他されていた行の値に見立てた、見分けやすい解除の予定の時刻。 */
        private static final Instant LOCKED_UNTIL = Instant.parse("2031-07-13T05:43:21Z");

        private UserAdminFixtures fixtures() {
            return new UserAdminFixtures(
                    users(),
                    app.bean(RefreshTokenRevocationService.class),
                    app.bean(PlatformTransactionManager.class),
                    jdbc(),
                    port());
        }

        @Test
        @DisplayName("the list, the search and the profile change leak no email, name, search text or hash")
        void listAndProfile() {
            UserAdminFixtures fixtures = fixtures();
            UserAdminApi api = new UserAdminApi(port());
            String adminMail = "leak-useradmin-" + TestDatabase.randomSecret() + "@example.com";
            fixtures.create(adminMail, "Admin " + TestDatabase.randomSecret(), true);
            String admin = fixtures.login(adminMail);
            String mark = TestDatabase.randomSecret();
            String email = "leak-check-" + mark + "@example.com";
            String name = "Leak " + TestDatabase.randomSecret();
            String newName = "Renamed " + TestDatabase.randomSecret();
            String badName = "Bad " + TestDatabase.randomSecret() + "\u0007";
            String tooLong = mark + "x".repeat(300);
            long userId = fixtures.create(email, name, false);
            long auditBefore = lastAuditEventId();

            List<HttpResponse<String>> responses = List.of(
                    api.search(admin, mark),
                    api.search(admin, name.toUpperCase(Locale.ROOT)),
                    api.search(admin, tooLong),
                    api.putProfile(admin, String.valueOf(userId), newName, "en"),
                    api.putProfile(admin, String.valueOf(userId), badName, "ja"),
                    api.putProfile(admin, "999999999", newName, "ja"));

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(200, 200, 400, 204, 400, 404);
            assertThat(lastAuditEventId()).as("一覧と氏名・言語の変更は監査に残らない").isEqualTo(auditBefore);
            Secrets secrets = new Secrets()
                    .add("admin email", adminMail)
                    .add("admin access token", admin)
                    .add("email", email)
                    .add("name", name)
                    .add("name (upper)", name.toUpperCase(Locale.ROOT))
                    .add("search text", mark)
                    .add("new name", newName)
                    .add("rejected name", badName.strip())
                    .add("password hash", passwordHash(userId))
                    .add("fixtures password", UserAdminFixtures.PASSWORD);
            List<String> lines = drainAndCheck("user administration list", secrets);

            assertMaskedTrace(
                    lines,
                    "ENTER UserAdminController#list(",
                    "ENTER UserAdminService#list(",
                    "ENTER UserAccountService#findAdminPage(",
                    "ENTER UserAdminController#updateProfile(",
                    "ENTER UserAccountService#updateProfile(");
            assertMaskedRepositoryTrace(lines, "Repository#findAdminRowsBySearch(");
            assertMaskedRepositoryTrace(lines, "Repository#updateProfile(");
            // 件数の問い合わせの追跡の行も出ている（もとは UserAdminSecretLeakIT#traceLevel の確かめ。3巡目 伏せ字で移した）。
            assertThat(messages(
                            lines, "Repository#countBySearch", message -> message.contains("Repository#countBySearch")))
                    .as("追跡の行がある: %s", "Repository#countBySearch")
                    .isNotEmpty();
            assertThat(responses.getFirst().body())
                    .doesNotContain("$2a$")
                    .doesNotContainIgnoringCase("hash")
                    .doesNotContainIgnoringCase("failure");
        }

        @Test
        @DisplayName("the five operations and their rejections leak no personal value nor row value")
        void operations() {
            UserAdminFixtures fixtures = fixtures();
            UserAdminApi api = new UserAdminApi(port());
            String adminMail = "leak-opadmin-" + TestDatabase.randomSecret() + "@example.com";
            long adminId = fixtures.create(adminMail, "Admin " + TestDatabase.randomSecret(), true);
            String admin = fixtures.login(adminMail);
            Secrets secrets = new Secrets().add("admin email", adminMail).add("admin access token", admin);
            long[] targets = new long[4];
            for (int i = 0; i < targets.length; i++) {
                String email = "leak-op-" + TestDatabase.randomSecret() + "@example.com";
                String name = "Op " + TestDatabase.randomSecret();
                targets[i] = fixtures.create(email, name, i == 1);
                secrets.add("email " + i, email)
                        .add("name " + i, name)
                        .add("password hash " + i, passwordHash(targets[i]));
            }
            long member = targets[0];
            long adminTarget = targets[1];
            fixtures.suspend(targets[2]);
            fixtures.lockState(member, 4, LOCKED_UNTIL);
            fixtures.lockState(targets[3], 4, LOCKED_UNTIL);

            List<HttpResponse<String>> responses = new ArrayList<>();
            for (String action : List.of("grant-admin", "revoke-admin", "suspend", "resume", "reset-login-failures")) {
                responses.add(api.operate(admin, member, action));
            }
            responses.add(api.operate(admin, adminTarget, "grant-admin"));
            responses.add(api.operate(admin, adminId, "revoke-admin"));
            responses.add(api.operate(admin, Long.MAX_VALUE, "suspend"));
            responses.add(api.operate(admin, targets[2], "resume"));
            responses.add(api.operate(admin, targets[3], "reset-login-failures"));

            assertThat(responses)
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(204, 204, 204, 204, 204, 409, 409, 404, 204, 204);
            secrets.add("locked until", "2031-07-13").add("fixtures password", UserAdminFixtures.PASSWORD);
            List<String> lines = drainAndCheck("user administration operations", secrets);

            assertTrace(
                    lines,
                    "ENTER UserAdminController#grantAdmin(",
                    "ENTER UserAdminService#suspend(",
                    "ENTER UserAccountService#lockAdminRowsInIdOrder(",
                    "ENTER UserRowLockRepository#lockAdminRowsAndTarget(",
                    "ENTER LockAdministrationService#prepareFailureReset(",
                    "ENTER LoginAttemptStateRepository#tryLockForUpdate(");
            for (HttpResponse<String> response : responses) {
                assertThat(response.body())
                        .doesNotContain(secrets.values())
                        .doesNotContainIgnoringCase("hash")
                        .doesNotContainIgnoringCase("consecutive");
            }
        }
    }

    // ---- グループ ----

    @Test
    @DisplayName("reading a group and adding and removing members leak no member email or display name")
    void groupMembers() {
        RoleActors actors = roleActors();
        Actor admin = actors.admin();
        String taroName = "Leak Taro " + TestDatabase.randomSecret();
        String hanakoName = "Leak Hanako " + TestDatabase.randomSecret();
        Actor taro = actors.user(taroName);
        Actor hanako = actors.user(hanakoName);
        GroupApi api = new GroupApi(port());
        long groupId = ((Number) HttpTestClient.json(api.create(admin.token(), GroupFixtures.uniqueName("漏えい")))
                        .get("groupId"))
                .longValue();
        long auditBefore = lastAuditEventId();

        List<HttpResponse<String>> responses = List.of(
                api.addMember(admin.token(), groupId, taro.userId()),
                api.addMember(admin.token(), groupId, hanako.userId()),
                api.detail(admin.token(), groupId),
                api.list(admin.token(), ""),
                api.removeMember(admin.token(), groupId, taro.userId()));

        assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(204, 204, 200, 200, 204);
        assertThat(responses.get(2).body()).contains(taro.email()).contains(hanakoName);
        Secrets secrets = new Secrets()
                .add("admin email", admin.email())
                .add("admin access token", admin.token())
                .add("taro email", taro.email())
                .add("taro email (upper)", taro.email().toUpperCase(Locale.ROOT))
                .add("hanako email", hanako.email())
                .add("taro name", taroName)
                .add("hanako name", hanakoName)
                .add("role actors password", RoleActors.PASSWORD);
        List<String> lines = drainAndCheck("group members", secrets);

        assertTrace(lines, "ENTER GroupAdminService#detail(");
        assertMaskedTrace(lines, "ENTER UserAccountService#findSummariesByIds(");
        for (HttpResponse<String> response : responses) {
            assertThat(response.body())
                    .doesNotContain("$2a$")
                    .doesNotContainIgnoringCase("passwordHash")
                    .doesNotContainIgnoringCase("tokenHash")
                    .doesNotContainIgnoringCase("lockedUntil");
        }
        assertThat(auditRowsAfter(auditBefore))
                .doesNotContain(taro.email())
                .doesNotContain(hanako.email())
                .doesNotContain(taroName);
    }

    // ---- ロールと権限 ----

    @Nested
    @DisplayName("roles")
    class Roles {

        private RoleApi api() {
            RoleDslFixture.install(app.bean(ActiveDslModelHolder.class), RoleDslFixture.sample());
            return new RoleApi(port());
        }

        @Test
        @DisplayName("the role and permission APIs leak no actor email or password")
        void operations() {
            RoleApi api = api();
            RoleFixtures fixtures = new RoleFixtures(jdbc());
            Actor admin = roleActors().admin();
            String marker = "LEAKCHECK_ROLE_" + UUID.randomUUID().toString().substring(0, 8);
            String name = RoleFixtures.uniqueName("漏えい");
            long existing = fixtures.role(name);
            fixtures.setting(existing, PermissionTarget.table("SALES", marker), MainPermission.READ);
            long auditBefore = lastAuditEventId();

            HttpResponse<String> created = api.create(admin.token(), RoleFixtures.uniqueName("漏えい 作成"));
            long roleId = ((Number) HttpTestClient.json(created).get("roleId")).longValue();
            List<HttpResponse<String>> responses = List.of(
                    created,
                    api.create(admin.token(), name),
                    api.save(
                            admin.token(),
                            roleId,
                            saveBody("SALES", null, List.of(entry("SALES", null, null, "READ", true, null)))),
                    api.tables(admin.token(), existing, "SALES"),
                    api.clear(
                            admin.token(),
                            existing,
                            HttpTestClient.toJson(
                                    Map.of("targets", List.of(Map.of("schemaName", "SALES", "tableName", marker))))),
                    api.list(admin.token(), ""),
                    api.detail(admin.token(), roleId),
                    api.delete(admin.token(), roleId));

            assertThat(responses)
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(201, 409, 204, 200, 204, 200, 200, 204);
            List<String> lines = drainAndCheck(
                    "role operations",
                    new Secrets()
                            .add("admin email", admin.email())
                            .add("admin access token", admin.token())
                            .add("role actors password", RoleActors.PASSWORD));
            assertMaskedTrace(lines, "ENTER RoleAdminService#savePermissions(", "EXIT  RoleStoreTransactions#inFirst(");
            for (HttpResponse<String> response : responses) {
                assertThat(response.body())
                        .doesNotContain("$2a$")
                        .doesNotContainIgnoringCase("passwordHash")
                        .doesNotContainIgnoringCase("nameKey");
            }
            assertThat(auditRowsAfter(auditBefore))
                    .doesNotContain(admin.email())
                    .doesNotContain("$2a$");
        }

        @Test
        @DisplayName("the assignment list and the user roles leak no email or display name of the users")
        void assignments() {
            RoleApi api = api();
            RoleFixtures fixtures = new RoleFixtures(jdbc());
            RoleActors actors = roleActors();
            Actor admin = actors.admin();
            String displayName = "漏えい確かめ 太郎 " + TestDatabase.randomSecret();
            Actor member = actors.member(displayName);
            long roleId = fixtures.role(RoleFixtures.uniqueName("漏えい 割り当て"));
            long auditBefore = lastAuditEventId();

            List<HttpResponse<String>> responses = List.of(
                    api.assignUser(admin.token(), roleId, member.userId()),
                    api.assignments(admin.token(), roleId),
                    api.userRoles(admin.token(), member.userId()),
                    api.workRole(member.token()),
                    api.switchWorkRole(member.token(), roleId),
                    api.mySchemas(member.token()),
                    api.unassignUser(admin.token(), roleId, member.userId()));

            assertThat(responses)
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(204, 200, 200, 200, 204, 200, 204);
            assertThat(responses.get(1).body()).as("応答には載る（画面に出す値）").contains(member.email());
            List<String> lines = drainAndCheck(
                    "role assignments",
                    new Secrets()
                            .add("member email", member.email())
                            .add("member display name", displayName)
                            .add("member access token", member.token())
                            .add("admin email", admin.email())
                            .add("admin access token", admin.token())
                            .add("role actors password", RoleActors.PASSWORD));
            assertMaskedTrace(lines, "EXIT  RoleAssignmentService#assignments(");
            assertThat(auditRowsAfter(auditBefore))
                    .doesNotContain(member.email())
                    .doesNotContain(displayName);
        }

        @Test
        @DisplayName("checking, applying and exporting the permission YAML leak no role or target name")
        void transfer() {
            RoleApi api = api();
            Actor admin = roleActors().admin();
            String marker = "LEAKCHECK_YAML_"
                    + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            String yaml = "version: 1\nroles:\n  " + marker + ":\n    schemas:\n      " + marker + "_SCHEMA:\n"
                    + "        main: READ\n        tables:\n          T:\n            columns:\n              " + marker
                    + "_COLUMN: FULL\n";

            HttpResponse<String> checked = api.check(admin.token(), yaml);
            List<HttpResponse<String>> responses = List.of(
                    checked,
                    api.apply(admin.token(), yaml, RoleApi.fingerprintOf(checked)),
                    api.check(admin.token(), yaml.replace("FULL", "wrong")),
                    api.export(admin.token()));

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(200, 200, 400, 200);
            assertThat(responses.get(3).body()).as("書き出しの本文には載る").contains(marker);
            List<String> lines = drainAndCheck(
                    "role transfer",
                    new Secrets()
                            .add("YAML names", marker)
                            .add("admin email", admin.email())
                            .add("admin access token", admin.token())
                            .add("role actors password", RoleActors.PASSWORD));
            assertMaskedTrace(lines, "ENTER RoleTransferService#apply(", "EXIT  RoleTransferService#check(");
        }
    }

    // ---- メニュー・DSL ----

    @Nested
    @DisplayName("navigation and DSL")
    class NavigationAndDsl {

        @Test
        @DisplayName("reading the navigation leaks no display label")
        void navigation() {
            String tableLabel = "LEAK_MARKER_NAV_TABLE_" + TestDatabase.randomSecret();
            String menuLabel = "LEAK_MARKER_NAV_MENU_" + TestDatabase.randomSecret();
            DslTable table = new DslTable(
                    "ORDERS",
                    new cherry.mastersmith.dsl.domain.DisplayName(tableLabel + "_ja", tableLabel + "_en"),
                    false,
                    List.of("ID"),
                    List.of(),
                    Map.of("ID", RoleDslFixture.column("ID")));
            DslSchema schema = new DslSchema(
                    "SALES", new cherry.mastersmith.dsl.domain.DisplayName("販売", "Sales"), Map.of("ORDERS", table));
            DslMenuItem child = new DslMenuItem(
                    new cherry.mastersmith.dsl.domain.DisplayName(menuLabel + "_child_ja", menuLabel + "_child_en"),
                    null,
                    new TableRef("SALES", "ORDERS"),
                    List.of());
            DslMenuItem parent = new DslMenuItem(
                    new cherry.mastersmith.dsl.domain.DisplayName(menuLabel + "_parent_ja", menuLabel + "_parent_en"),
                    null,
                    null,
                    List.of(child));
            NavigationDslFixture.install(app.bean(ActiveDslModelHolder.class), List.of(schema), List.of(parent));
            NavigationActors actors = new NavigationActors(roleActors(), new RoleFixtures(jdbc()), port());
            Actor reader = actors.memberWithWorkRole(actors.schemaRole("SALES", MainPermission.READ));

            HttpResponse<String> navigation = actors.navigation(reader.token());

            assertThat(navigation.statusCode()).as(navigation.body()).isEqualTo(200);
            assertThat(navigation.body()).as("応答は表示名をそのまま返す").contains(menuLabel + "_child_ja");
            List<String> lines = drainAndCheck(
                    "navigation",
                    new Secrets()
                            .add("table label", tableLabel)
                            .add("menu label", menuLabel)
                            .add("reader email", reader.email())
                            .add("reader access token", reader.token()));
            assertMaskedTrace(lines, "EXIT  NavigationService#");
        }

        @Test
        @DisplayName("a semantic error and a duplicate key in a submitted DSL leak neither the name nor the key")
        void dslSubmit() {
            JdbcTemplate jdbc = jdbc();
            jdbc.update("DELETE FROM dsl_previews");
            jdbc.update("DELETE FROM dsl_applied_revisions");
            app.bean(ActiveDslModelHolder.class).replace(null);
            AdminTestUsers users = new AdminTestUsers(users(), port());
            String token = users.accessToken(users.createAdmin());
            DslApi api = new DslApi(port(), token);
            String marker = "LEAK_MARKER_DSL_" + TestDatabase.randomSecret();
            byte[] semantic = DslYaml.dsl()
                    .menu("表", "Table", marker)
                    .table("dept_mst", DslYaml.column("code"))
                    .bytes();
            String duplicate = new String(
                            DslYaml.dsl()
                                    .menu("表", "Table", "dept_mst")
                                    .table("dept_mst", DslYaml.column("code"))
                                    .bytes(),
                            StandardCharsets.UTF_8)
                    + marker + ": 1\n" + marker + ": 2\n";

            List<HttpResponse<String>> responses = List.of(
                    api.submit(semantic, "PASTE"), api.submit(duplicate.getBytes(StandardCharsets.UTF_8), "PASTE"));

            assertThat(responses).extracting(HttpResponse::statusCode).containsExactly(422, 422);
            assertThat(responses)
                    .allSatisfy(response -> assertThat(response.body()).contains("DSL_INVALID"));
            List<String> lines = drainAndCheck(
                    "DSL submit", new Secrets().add("user-written name", marker).add("admin access token", token));
            assertMaskedTrace(lines, "ENTER DefaultDslReader#read(", "EXIT  DefaultDslReader#read(");
        }

        @Test
        @DisplayName("reading a YAML safely leaks neither the input body nor the parsed tree nor the rejected key")
        void safeYamlRead() {
            SafeYamlReader reader = app.bean(SafeYamlReader.class);
            SafeYamlLimits limits = new SafeYamlLimits(1024, 10, 0, 1000, 1024);
            String marker = "LEAK_MARKER_YAML_" + TestDatabase.randomSecret();

            reader.read(
                    ("roles:\n  - name: " + marker + "\n    label: " + marker + "_label\n")
                            .getBytes(StandardCharsets.UTF_8),
                    limits);
            reader.read((marker + ": 1\n" + marker + ": 2\n").getBytes(StandardCharsets.UTF_8), limits);

            List<String> lines = drainAndCheck("safe YAML", new Secrets().add("YAML value", marker));
            assertMaskedTrace(lines, "ENTER DefaultSafeYamlReader#read(", "EXIT  DefaultSafeYamlReader#read(");
        }
    }

    // ---- 業務データ ----

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @DisplayName("business data")
    class BusinessData {

        private Map<PermissionTarget, PermissionValues> fullSchema() {
            Map<PermissionTarget, PermissionValues> settings = new LinkedHashMap<>();
            settings.put(
                    PermissionTarget.schema(sample.schema()), new PermissionValues(MainPermission.FULL, true, true));
            return settings;
        }

        private Map<String, Object> writeBody(Actor actor, String table) {
            Map<String, Object> body = sample.body(table);
            body.put("definitionId", app.definitionId(actor.token(), sample.schema(), table));
            return body;
        }

        private HttpResponse<String> create(Actor actor, String table, Map<String, String> values) {
            Map<String, Object> body = writeBody(actor, table);
            body.put("values", values);
            return app.post(BusinessDataPaths.ROWS, actor.token(), body);
        }

        @Test
        @DisplayName("list, detail, 400, 404 and 22P02 leak no value, key, connection or exception message")
        void reads() {
            app.installDsl(businessModel());
            Actor member = app.reader(sample.settings(MainPermission.READ));
            String searchMark = "zz-asl-search-" + TestDatabase.randomSecret();
            String keyMark = "1975318642";
            String otherMark = "zz-asl-uuid-" + TestDatabase.randomSecret();
            String nameMark = "zz-asl-name-" + TestDatabase.randomSecret();

            HttpResponse<String> list = app.post(
                    BusinessDataPaths.SEARCH,
                    member.token(),
                    sample.body(
                            "item",
                            "conditions",
                            List.of(Map.of("column", "name", "value", searchMark)),
                            "page",
                            1,
                            "size",
                            20));
            HttpResponse<String> detail =
                    app.post(BusinessDataPaths.GET, member.token(), sample.body("item", "key", Map.of("id", "1")));
            List<HttpResponse<String>> errors = List.of(
                    app.post(
                            BusinessDataPaths.SEARCH,
                            member.token(),
                            sample.body(
                                    "item",
                                    "conditions",
                                    List.of(Map.of("column", "id", "value", searchMark + "12a")))),
                    app.post(
                            BusinessDataPaths.SEARCH,
                            member.token(),
                            sample.body(
                                    "item",
                                    "conditions",
                                    List.of(Map.of(
                                            "column", "price", "from", "1e5" + searchMark, "to", "2026-13-01")))),
                    app.post(BusinessDataPaths.GET, member.token(), sample.body("item", "key", Map.of("id", keyMark))),
                    app.post(
                            BusinessDataPaths.SEARCH,
                            member.token(),
                            sample.body("item", "conditions", List.of(Map.of("column", "tag", "value", otherMark)))),
                    app.post(
                            BusinessDataPaths.SEARCH,
                            member.token(),
                            sample.body(
                                    "item",
                                    "conditions",
                                    List.of(Map.of("column", nameMark + "'; DROP TABLE item; --", "value", "x")))),
                    app.post(
                            BusinessDataPaths.GET,
                            member.token(),
                            sample.body("item", "key", Map.of("id", "1", nameMark, "1"))));

            assertThat(List.of(list, detail))
                    .extracting(HttpResponse::statusCode)
                    .containsExactly(200, 200);
            assertThat(detail.body()).as("応答は値を返す").contains(BusinessDataSampleSchema.SECRET_NAME);
            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(400, 400, 404, 400, 400, 400);
            Secrets secrets = new Secrets()
                    .add("row value", BusinessDataSampleSchema.SECRET_NAME)
                    .add("row value 2", "ノート")
                    .add("search value", searchMark)
                    .add("key value", keyMark)
                    .add("OTHER value", otherMark)
                    .add("unknown name", nameMark)
                    .add("member email", member.email())
                    .add("member access token", member.token())
                    .add("22P02 text", "invalid input syntax");
            List<String> lines = drainAndCheck("business data reads", secrets);

            assertMaskedTrace(
                    lines,
                    "ENTER BusinessDataReadController#search(",
                    "ENTER BusinessDataReadService#",
                    "EXIT  BusinessDataReadService#");
            for (HttpResponse<String> error : errors) {
                assertThat(RandomFieldMask.mask(error.body()))
                        .doesNotContain(secrets.values())
                        .doesNotContain("jdbc:")
                        .doesNotContain("Exception");
            }
        }

        @Test
        @DisplayName("writes, violations, rejections and audit failures leak no value, key or message")
        void writes() {
            app.installDsl(businessModel());
            Actor member = app.reader(fullSchema());
            String valueMark = "zz-asl-value-" + TestDatabase.randomSecret();
            String nameMark = "zz-asl-vname-" + TestDatabase.randomSecret();
            String newKey = "1864297541";

            List<HttpResponse<String>> successes = new ArrayList<>();
            List<HttpResponse<String>> errors = new ArrayList<>();
            successes.add(create(member, LEAKY, Map.of("id", newKey, "v", valueMark)));
            Map<String, Object> update = writeBody(member, LEAKY);
            update.put("key", Map.of("id", newKey));
            update.put("values", Map.of("v", valueMark + "-u"));
            successes.add(app.patch(BusinessDataPaths.ROWS, member.token(), update));
            Map<String, Object> delete = writeBody(member, LEAKY);
            delete.put("key", Map.of("id", newKey));
            successes.add(app.post(BusinessDataPaths.DELETE, member.token(), delete));
            // 一意の違反（主キーと DB の一意の制約）。違反の後の確かめを通る。
            errors.add(create(member, LEAKY, Map.of("id", KEY_MARK, "v", valueMark)));
            errors.add(create(member, LEAKY, Map.of("id", "1864297542", "code", UNIQUE_MARK)));
            // 外部キーの違反と CHECK の拒否。
            errors.add(create(member, LEAKY, Map.of("id", "1864297543", "item_id", KEY_MARK)));
            errors.add(create(member, LEAKY, Map.of("id", "1864297544", "qty", "-" + KEY_MARK)));
            // 非検査の例外になりうる値（不正な数・日時の文字）と、DSL に無い名前。
            errors.add(create(member, LEAKY, Map.of("id", valueMark)));
            errors.add(create(member, LEAKY, Map.of("id", "1864297545", "at", "2026-13-45T" + valueMark)));
            errors.add(create(member, LEAKY, Map.of("id", "1864297546", nameMark + "`; DROP TABLE x; --", "x")));
            // 監査の書き込みの失敗（操作は成功）。
            failing().mode(FailingAuditEventRepositoryConfig.Mode.APPEND_FAILURE);
            try {
                successes.add(create(member, LEAKY, Map.of("id", "1864297547", "v", valueMark)));
            } finally {
                failing().mode(FailingAuditEventRepositoryConfig.Mode.NONE);
            }

            assertThat(successes).extracting(HttpResponse::statusCode).containsExactly(201, 200, 200, 201);
            assertThat(errors).extracting(HttpResponse::statusCode).containsExactly(409, 409, 409, 409, 400, 400, 400);
            Secrets secrets = new Secrets()
                    .add("row value", valueMark)
                    .add("existing key", KEY_MARK)
                    .add("new key", newKey)
                    .add("unique value", UNIQUE_MARK)
                    .add("unknown name", nameMark)
                    .add("member email", member.email())
                    .add("member access token", member.token())
                    .add("PostgreSQL violation text", "duplicate key value")
                    .add("PostgreSQL violation detail", "Key (");
            for (String key : List.of("1864297542", "1864297543", "1864297544", "1864297545", "1864297547")) {
                secrets.add("key " + key.substring(8), key);
            }
            List<String> lines = drainAndCheck("business data writes", secrets);

            assertMaskedTrace(
                    lines,
                    "ENTER BusinessDataWriteController#create(",
                    "ENTER BusinessDataWriteService#",
                    "ENTER RowSqlExecutor#");
            for (HttpResponse<String> error : errors) {
                assertThat(RandomFieldMask.mask(error.body()))
                        .doesNotContain(secrets.values())
                        .doesNotContain("jdbc:")
                        .doesNotContain("Exception");
            }
            for (HttpResponse<String> success : successes) {
                assertThat(success.body()).doesNotContain(valueMark);
            }
        }

        @Test
        @DisplayName("the reference read paths, a mismatch and a timeout leak no value, label, cell, query or message")
        void referenceReads() {
            app.installDsl(businessModel());
            Actor member = app.reader(tables.apiSettings(Map.of()));
            String queryMark = "zz-asl-query-" + TestDatabase.randomSecret();
            long auditBefore = lastAuditEventId();

            List<HttpResponse<String>> successes = List.of(
                    app.post(
                            BusinessDataPaths.DEFINITION,
                            member.token(),
                            sample.body(ReferenceTables.SRC_API, "purpose", "CREATE")),
                    referenceRows(member, search(ReferenceTables.SRC_API, "s", ReferenceTables.SEARCH_MARK)),
                    referenceRows(member, search(ReferenceTables.SRC_API, "s", queryMark)),
                    referenceRows(
                            member,
                            sample.body(
                                    ReferenceTables.SRC_API, "column", "ref", "value", ReferenceTables.VALUE_MARK)));
            TableAccessResolution.Resolved source = (TableAccessResolution.Resolved) app.bean(TableAccessResolver.class)
                    .resolve(member.userId(), new TableQuery(sample.schema(), ReferenceTables.SRC_API, null));
            ReferenceLookup lookup = app.bean(ReferenceLookup.class);
            TargetReadOutcome<ReferenceCheckResult> check = app.bean(TargetReadAccess.class)
                    .withRead(
                            ReadPurpose.REFERENCE,
                            session -> lookup.check(
                                    source, "ref", new ReferenceValue(ReferenceTables.VALUE_MARK), session));
            TargetReadOutcome<ReferenceCountState> count = app.bean(TargetReadAccess.class)
                    .withRead(ReadPurpose.REFERENCE, session -> lookup.countState(source, "ref", session));
            List<HttpResponse<String>> errors = List.of(
                    referenceRows(member, search("src_ghost", "v", ReferenceTables.VALUE_MARK)),
                    referenceRows(member, sample.body("src_ghost", "column", "pick", "value", queryMark)),
                    referenceRows(member, search("src_slow", "l", queryMark)));

            assertThat(successes).extracting(HttpResponse::statusCode).containsExactly(200, 200, 200, 200);
            assertThat(successes.get(1).body())
                    .contains(ReferenceTables.VALUE_MARK, ReferenceTables.LABEL_MARK, ReferenceTables.CELL_MARK);
            assertThat(((TargetReadOutcome.Done<ReferenceCheckResult>) check).value())
                    .isEqualTo(new ReferenceCheckResult.Found());
            assertThat(((TargetReadOutcome.Done<ReferenceCountState>) count).value())
                    .isEqualTo(new ReferenceCountState.Available());
            assertThat(errors)
                    .extracting(response -> HttpTestClient.json(response).get("code"))
                    .containsExactly(
                            "BUSINESS_TARGET_DB_MISMATCH", "BUSINESS_TARGET_DB_MISMATCH", "BUSINESS_TARGET_DB_TIMEOUT");
            Secrets secrets = new Secrets()
                    .add("reference value", ReferenceTables.VALUE_MARK)
                    .add("reference label", ReferenceTables.LABEL_MARK)
                    .add("reference cell", ReferenceTables.CELL_MARK)
                    .add("reference search", ReferenceTables.SEARCH_MARK)
                    .add("query value", queryMark)
                    .add("member email", member.email())
                    .add("member access token", member.token())
                    .add("PostgreSQL cancel text", "canceling statement")
                    .add("PostgreSQL missing column text", "column \"" + GHOST);
            List<String> lines = drainAndCheck("reference reads", secrets);

            assertMaskedTrace(lines, "ENTER ReferenceLookup#", "ENTER BusinessDataReadController#");
            for (HttpResponse<String> error : errors) {
                assertThat(error.body())
                        .doesNotContain(secrets.values())
                        .doesNotContain("jdbc:")
                        .doesNotContain("Exception");
            }
            assertThat(lastAuditEventId()).as("読み取りは監査に残さない").isEqualTo(auditBefore);
        }

        private HttpResponse<String> referenceRows(Actor actor, Map<String, Object> body) {
            return app.post(BusinessDataPaths.REFERENCE_ROWS, actor.token(), body);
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

        @Test
        @DisplayName("checks of references before saving leak no reference value, target row or message")
        void referenceWrites() {
            app.installDsl(businessModel());
            Actor member = app.reader(tables.writeSettings(Map.of()));
            String bodyMark = "zz-asl-refw-body-" + TestDatabase.randomSecret();
            long auditBefore = lastAuditEventId();

            HttpResponse<String> success =
                    create(member, ReferenceTables.WS_MAIN, Map.of("id", "5001", "ref", TARGET_MARK));
            List<HttpResponse<String>> rejections = List.of(
                    create(member, ReferenceTables.WS_MAIN, Map.of("id", "5002", "ref", bodyMark)),
                    create(member, ReferenceTables.WS_MAIN, Map.of("id", bodyMark, "ref", bodyMark)));
            List<HttpResponse<String>> failures = List.of(
                    create(member, ReferenceTables.WS_SLOW, Map.of("id", "5003", "a", bodyMark)),
                    create(member, ReferenceTables.WS_MM, Map.of("id", "5004", "m", bodyMark)));

            assertThat(success.statusCode()).as(success.body()).isEqualTo(201);
            assertThat(rejections).extracting(HttpResponse::statusCode).containsExactly(409, 400);
            assertThat(failures).extracting(HttpResponse::statusCode).containsExactly(503, 409);
            Secrets secrets = new Secrets()
                    .add("target row value", TARGET_MARK)
                    .add("body reference value", bodyMark)
                    .add("member email", member.email())
                    .add("member access token", member.token())
                    .add("PostgreSQL cancel text", "canceling statement");
            List<String> lines = drainAndCheck("reference writes", secrets);

            assertMaskedTrace(lines, "ENTER BusinessDataWriteService#", "ENTER ReferenceLookup#");
            for (HttpResponse<String> response :
                    List.of(success, rejections.get(0), rejections.get(1), failures.get(0), failures.get(1))) {
                assertThat(RandomFieldMask.mask(response.body()))
                        .doesNotContain(TARGET_MARK)
                        .doesNotContain(bodyMark)
                        .doesNotContain("Exception")
                        .doesNotContain("jdbc:");
            }
            assertThat(auditRowsAfter(auditBefore)).doesNotContain(TARGET_MARK).doesNotContain(bodyMark);
        }
    }

    // ---- ログの捕まえ方 ----

    /**
     * root のロガーの行を、標準出力と同じ JSON の書き方でためる受け手。ログの初期化の直後（{@link ApplicationEnvironmentPreparedEvent}）
     * に root へ付け、標準出力の受け手を外す。
     */
    static final class LogCapture extends UnsynchronizedAppenderBase<ILoggingEvent> {

        private final List<String> lines = new ArrayList<>();

        private Encoder<ILoggingEvent> encoder;

        private Appender<ILoggingEvent> console;

        private Logger root;

        ApplicationListener<ApplicationEnvironmentPreparedEvent> attacher() {
            return new Attacher(this);
        }

        void attach() {
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            root = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
            console = root.getAppender(CONSOLE_APPENDER);
            encoder = ((OutputStreamAppender<ILoggingEvent>) console).getEncoder();
            setContext(context);
            setName("application-secret-leak-capture");
            start();
            root.addAppender(this);
            root.detachAppender(console);
        }

        void detach() {
            if (root == null) {
                return;
            }
            root.addAppender(console);
            root.detachAppender(this);
            stop();
        }

        @Override
        protected void append(ILoggingEvent event) {
            String line = new String(encoder.encode(event), StandardCharsets.UTF_8).strip();
            synchronized (lines) {
                lines.add(line);
            }
        }

        /**
         * ためた行を取り出して空にする。
         *
         * @return 行
         */
        List<String> drain() {
            synchronized (lines) {
                List<String> drained = new ArrayList<>(lines);
                lines.clear();
                return drained;
            }
        }
    }

    /** ログの初期化の直後に {@link LogCapture} を付ける受け手（順を決めないため、ログの初期化の受け手より後に動く）。 */
    private static final class Attacher implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

        private final LogCapture capture;

        Attacher(LogCapture capture) {
            this.capture = capture;
        }

        @Override
        public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
            capture.attach();
        }
    }
}
