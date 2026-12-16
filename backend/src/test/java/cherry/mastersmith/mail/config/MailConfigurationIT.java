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
package cherry.mastersmith.mail.config;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import cherry.mastersmith.MastersmithApplication;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * メールの設定と起動の結合テスト（BR1.2〜BR1.4・BR1.8、NFR2.2・NFR2.3・NFR2.5・NFR6.2・NFR6.4・NFR9.4、計画の 9節の決定 3）。
 *
 * <p>アプリ全体を起動する。内部DB は組み込みの H2 を使い、コンテナは使わない。SMTP の受け手は起動せず、届かない先（手元の閉じた
 * 番号）を設定する（起動のときに SMTP へ接続しないことも合わせて確かめる）。
 *
 * <p>2巡目 段1で、設定の誤りの5行を、値の漏れを確かめられる1行（資格情報あり・暗号化なし）に絞り、設定なしの起動（もとの
 * {@code #startsWithoutSetting}）を消した（アプリの起動が7回から2回になった）。点検の表の各行は {@code MailSettingsTest#invalidRows}
 * （空白のホスト・差出人なし・時間切れ 0・範囲外の番号を含む）、誤りの WARN が1行で項目の名前だけを持つことは
 * {@code MailConfigTest#invalidSettingLogsOneWarning}、設定なしで送信の部品を作らず WARN を出さないことは
 * {@code MailConfigTest#noHostNoSender}、設定なしの送信が NOT_CONFIGURED になることは {@code SmtpMailSenderTest} が確かめる。
 * 設定なしの実際の起動は、メールの設定を持たないほかの結合テストの起動のすべて（招待の SMTP の設定なしの 503 を含む）が通る。
 */
@ExtendWith(OutputCaptureExtension.class)
class MailConfigurationIT {

    private static final String CONFIG_LOGGER = MailConfig.class.getName();

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    @TempDir
    Path tempDir;

    /** 指定した設定で起動する。 */
    static ConfigurableApplicationContext start(Path dir, Map<String, String> settings) {
        List<String> args = new ArrayList<>();
        args.add("--spring.datasource.url=" + TestDatabase.url(dir));
        args.add("--server.port=0");
        args.add("--mastersmith.auth.password.bcrypt-cost=4");
        settings.forEach((key, value) -> args.add("--" + key + "=" + value));
        return new SpringApplicationBuilder(MastersmithApplication.class).run(args.toArray(String[]::new));
    }

    /** 閉じた（何も待ち受けていない）手元の番号を返す。 */
    static int closedPort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    /** 起動の前に覚えておく、出力の位置とテストのスレッドの名前（確かめる行の範囲を絞るため。FR6.1）。 */
    private record Mark(int offset, String thread) {

        static Mark of(CapturedOutput output) {
            return new Mark(output.getOut().length(), Thread.currentThread().getName());
        }
    }

    /**
     * 起動の後にテストのスレッドが出した {@link MailConfig} のロガーの行だけを読む。ほかのスレッド（前のテストの後始末など）の出力が
     * 混ざって JSON として読めない行は飛ばす。
     */
    private static List<Map<String, Object>> configRecords(CapturedOutput output, Mark mark, String level) {
        List<Map<String, Object>> records = new ArrayList<>();
        for (String line : output.getOut().substring(mark.offset()).split("\n", -1)) {
            String trimmed = line.strip();
            if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) {
                continue;
            }
            Map<String, Object> record;
            try {
                record = MAPPER.readValue(trimmed, new TypeReference<Map<String, Object>>() {});
            } catch (JacksonException e) {
                continue;
            }
            if (mark.thread().equals(record.get("thread"))
                    && CONFIG_LOGGER.equals(record.get("logger"))
                    && level.equals(record.get("level"))
                    && !record.containsKey("count")) {
                records.add(record);
            }
        }
        return records;
    }

    @Test
    @DisplayName("an invalid mail setting keeps the application running with exactly one warning of item names only")
    void invalidSettingWarnsOnce(CapturedOutput output) throws IOException {
        // 資格情報があり暗号化が無い設定（値の漏れを確かめられる行）。点検の表のほかの行は MailSettingsTest#invalidRows が受け持つ。
        // 接続先は、ほかのログと重ならない値にする（使えない予約の名前。この設定では接続しない）。127.0.0.1 にすると、同じ JVM の
        // ほかのアプリのログ（送り先の URL など）に偶然出た 127.0.0.1 を、秘密の値の漏れと取り違える（CI で一度落ちた）。
        String port = Integer.toString(closedPort());
        Map<String, String> settings = Map.of(
                "spring.mail.host",
                "smtp-" + port + ".invalid",
                "spring.mail.port",
                port,
                "spring.mail.username",
                "secret-user-" + port,
                "spring.mail.password",
                TestDatabase.randomSecret(),
                "mastersmith.mail.from",
                "noreply@example.com");
        Mark mark = Mark.of(output);
        try (ConfigurableApplicationContext context = start(tempDir, settings)) {
            assertThat(context.getBean(MailSettings.class)).isInstanceOf(MailSettings.Invalid.class);
        }
        assertThat(configRecords(output, mark, "WARN"))
                .singleElement()
                .satisfies(record -> assertThat(record).containsEntry("items", MailSettings.USERNAME));
        List<String> values = settings.entrySet().stream()
                .filter(entry ->
                        !entry.getKey().endsWith(".port") && !entry.getValue().isBlank())
                .filter(entry -> !entry.getKey().endsWith(".timeout"))
                .map(Map.Entry::getValue)
                .toList();
        JsonLogRecords.assertContainsNoSecret(output.getAll(), values.toArray(String[]::new));
    }

    @Test
    @DisplayName("a usable setting does not connect at startup, keeps health UP and uses the safe defaults")
    void usableSettingUsesSafeDefaults(CapturedOutput output) throws IOException {
        int port = closedPort();
        Mark mark = Mark.of(output);
        try (ConfigurableApplicationContext context = start(
                tempDir,
                Map.of(
                        "spring.mail.host", "127.0.0.1",
                        "spring.mail.port", Integer.toString(port),
                        "mastersmith.mail.from", "noreply@example.com",
                        "mastersmith.mail.from-name", "表示名の値"))) {
            assertThat(context.getBean(MailSettings.class)).isInstanceOf(MailSettings.Usable.class);

            HttpResponse<String> health = new HttpTestClient(port(context)).get("/actuator/health");
            assertThat(health.statusCode()).isEqualTo(200);
            assertThat(HttpTestClient.json(health)).containsOnlyKeys("status").containsEntry("status", "UP");
            assertThat(context.containsBean("mailHealthContributor")).isFalse();
            assertThat(context.containsBean("mailHealthIndicator")).isFalse();

            JavaMailSenderImpl sender = context.getBean(JavaMailSenderImpl.class);
            assertThat(sender.getSession().getDebug()).isFalse();
            assertThat(sender.getJavaMailProperties())
                    .containsEntry("mail.debug", "false")
                    .containsEntry("mail.smtp.connectiontimeout", "3000")
                    .containsEntry("mail.smtp.timeout", "3000")
                    .containsEntry("mail.smtp.writetimeout", "3000")
                    .containsEntry("mail.smtps.connectiontimeout", "3000")
                    .containsEntry("mail.smtps.timeout", "3000")
                    .containsEntry("mail.smtps.writetimeout", "3000")
                    .containsEntry("mail.smtp.ssl.checkserveridentity", "true")
                    .containsEntry("mail.smtps.ssl.checkserveridentity", "true")
                    .containsEntry("mail.smtp.ssl.protocols", "TLSv1.3 TLSv1.2");
            for (String logger : List.of("org.eclipse.angus", "jakarta.mail")) {
                assertThat(((ch.qos.logback.classic.Logger) LoggerFactory.getLogger(logger)).getLevel())
                        .isEqualTo(Level.OFF);
            }
        }
        assertThat(configRecords(output, mark, "WARN")).isEmpty();
        assertThat(configRecords(output, mark, "INFO"))
                .singleElement()
                .satisfies(record ->
                        assertThat(record).containsEntry("state", "CONFIGURED").containsEntry("encryption", "NONE"));
        JsonLogRecords.assertContainsNoSecret(output.getAll(), "noreply@example.com", "表示名の値", "127.0.0.1:" + port);
    }

    private static int port(ConfigurableApplicationContext context) {
        return Integer.parseInt(context.getEnvironment().getRequiredProperty("local.server.port"));
    }
}
