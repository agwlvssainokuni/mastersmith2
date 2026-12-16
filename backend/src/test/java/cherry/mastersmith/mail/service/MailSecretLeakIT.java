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
package cherry.mastersmith.mail.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.mail.domain.MailFailureKind;
import cherry.mastersmith.mail.domain.MailRequest;
import cherry.mastersmith.mail.domain.MailSendResult;
import cherry.mastersmith.mail.testsupport.MailTestApplication;
import cherry.mastersmith.mail.testsupport.SilentSmtpServer;
import cherry.mastersmith.mail.testsupport.SmtpTestServer;
import cherry.mastersmith.mail.testsupport.TestCertificates;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * メールの秘密の値がログに出ないことの結合テスト（NFR1.1・NFR2.1、NFR 設計の Q1 A、team.md のメールの必須のテスト。既存の
 * {@code *SecretLeakIT} と同じ形）。
 *
 * <p>{@code cherry.mastersmith} のロガーを TRACE にしてメソッドの呼び出しの追跡（TraceAspect）を有効にし、引数・戻り値まで出る
 * 状態で、成功と、拒む・応答しない・拒否の応答・入力の誤りのそれぞれを確かめる。
 *
 * <p>2巡目 段1で、同じ受け手・同じ設定で同じ失敗を起こしていた {@code MailSendFailureIT} の4つ（閉じた番号・応答しない受け手・認証の
 * 拒否・宛先の拒否。NFR9.2・NFR6.1・NFR6.3、BR1.5・BR5.3）をここにまとめ、失敗の結果に加えて、受け手が受けた接続が1回だけである
 * こと（自動でやり直さない）・メールが届かないこと・待ち続けないことを同じ送信で確かめる。受け手の設定が既定のままの成功と入力の誤りは、
 * クラスで1回起動した TRACE のアプリで送る（テストごとの起動をやめた）。
 */
@ExtendWith(OutputCaptureExtension.class)
class MailSecretLeakIT {

    @TempDir
    static Path sharedDir;

    /** 既定の設定（暗号化なし・認証なし）の受け手。 */
    private static SmtpTestServer server;

    /** {@link #server} へ送る、TRACE のアプリ。 */
    private static ConfigurableApplicationContext context;

    private static Map<String, String> trace(Map<String, String> settings) {
        Map<String, String> all = new HashMap<>(settings);
        all.put("logging.level.cherry.mastersmith", "TRACE");
        return all;
    }

    @BeforeAll
    static void start() {
        server = SmtpTestServer.builder().start();
        context = MailTestApplication.start(sharedDir, server.port(), trace(Map.of()));
    }

    @AfterAll
    static void stop() {
        context.close();
        server.close();
    }

    private static MailRequest request(String recipient, String token) {
        return new MailRequest(
                "sample",
                "ja",
                recipient,
                Map.of("name", "秘密の氏名" + token, "link", "https://example.com/register?t=" + token));
    }

    /** 受け手ごとの設定で TRACE のアプリを起動して1通送る（受け手の番号は起動の設定で決まるため）。 */
    private static MailSendResult send(Path dir, int port, Map<String, String> settings, MailRequest request) {
        try (ConfigurableApplicationContext started = MailTestApplication.start(dir, port, trace(settings))) {
            return started.getBean(MailSender.class).send(request);
        }
    }

    private static void assertNoSecret(CapturedOutput output, String recipient, String token) {
        JsonLogRecords.assertContainsNoSecret(output.getAll(), recipient, token, "秘密の氏名");
    }

    @Test
    @DisplayName(
            "with TRACE enabled a successful send logs neither the recipient, the values, the subject nor the body")
    void successLeaksNothing(CapturedOutput output) {
        String token = TestDatabase.randomSecret();
        String recipient = "r" + token.substring(1, 9) + "@example.com";
        int before = server.messages().size();

        assertThat(context.getBean(MailSender.class).send(request(recipient, token)))
                .isEqualTo(MailSendResult.sent());

        assertThat(server.messages()).hasSize(before + 1);
        assertThat(output.getOut())
                .as("TRACE のメソッドの追跡が送信の入口の出入りを出している")
                .contains("ENTER SmtpMailSender#send(MailRequest[templateId=sample, language=ja])")
                .contains("EXIT  SmtpMailSender#send(): MailSendResult[outcome=SENT, failureKind=null]");
        assertNoSecret(output, recipient, token);
        assertThat(output.getAll()).doesNotContain("さんへのお知らせ").doesNotContain("こんにちは");
    }

    @Test
    @DisplayName("a refused connection and a silent receiver log neither the recipient nor the values,"
            + " are CONNECTION_FAILED and TIMEOUT after one connection and do not wait forever")
    void connectionFailuresLeakNothing(@TempDir Path dir, CapturedOutput output) throws Exception {
        String token = TestDatabase.randomSecret();
        String recipient = "c" + token.substring(1, 9) + "@example.com";
        assertThat(send(dir.resolve("closed"), MailTestApplication.closedPort(), Map.of(), request(recipient, token)))
                .isEqualTo(MailSendResult.failed(MailFailureKind.CONNECTION_FAILED));
        try (SilentSmtpServer silent = new SilentSmtpServer()) {
            long started = System.nanoTime();

            assertThat(send(dir.resolve("silent"), silent.port(), Map.of(), request(recipient, token)))
                    .isEqualTo(MailSendResult.failed(MailFailureKind.TIMEOUT));

            assertThat(silent.connections()).as("自動でやり直さない").isEqualTo(1);
            assertThat(System.nanoTime() - started).as("起動を含めても待ち続けない").isLessThan(60_000_000_000L);
        }
        assertNoSecret(output, recipient, token);
    }

    @Test
    @DisplayName("an authentication refusal and a recipient refusal are REJECTED after one connection with no mail and"
            + " log neither the recipient, the SMTP answer nor the credentials")
    void refusalLeaksNothing(@TempDir Path dir, CapturedOutput output) {
        String token = TestDatabase.randomSecret();
        String recipient = "x" + token.substring(1, 9) + "@example.com";
        String user = "user" + TestDatabase.randomSecret();
        String password = TestDatabase.randomSecret();
        try (TestCertificates certificates = TestCertificates.create();
                SmtpTestServer refusing = SmtpTestServer.builder()
                        .tls(SmtpTestServer.Tls.STARTTLS_REQUIRED, certificates.serverContext(true))
                        .requireAuth(user, TestDatabase.randomSecret())
                        .start()) {
            Map<String, String> settings = new HashMap<>(certificates.clientTrustSettings());
            settings.put("spring.mail.properties.mail.smtp.starttls.enable", "true");
            settings.put("spring.mail.properties.mail.smtp.starttls.required", "true");
            settings.put("spring.mail.username", user);
            settings.put("spring.mail.password", password);
            assertThat(send(dir.resolve("auth"), refusing.port(), settings, request(recipient, token)))
                    .isEqualTo(MailSendResult.failed(MailFailureKind.REJECTED));
            assertThat(refusing.messages()).isEmpty();
            assertThat(refusing.connections()).as("自動でやり直さない").isEqualTo(1);
        }
        try (SmtpTestServer rejecting =
                SmtpTestServer.builder().rejectRecipients().start()) {
            assertThat(send(dir.resolve("recipient"), rejecting.port(), Map.of(), request(recipient, token)))
                    .isEqualTo(MailSendResult.failed(MailFailureKind.REJECTED));
            assertThat(rejecting.messages()).isEmpty();
            assertThat(rejecting.connections()).as("自動でやり直さない").isEqualTo(1);
        }
        assertNoSecret(output, recipient, token);
        JsonLogRecords.assertContainsNoSecret(output.getAll(), password);
        // SMTP の応答の形（3桁の番号と空白）が、U1 とメールの部品のログに出ていない（受け手のテストの部品のログは対象外）。
        assertThat(JsonLogRecords.parse(output.getOut()).stream()
                        .filter(record -> String.valueOf(record.get("logger")).startsWith("cherry.mastersmith.mail")
                                || String.valueOf(record.get("logger")).startsWith("org.springframework.mail")
                                || String.valueOf(record.get("logger")).startsWith("jakarta.mail")
                                || String.valueOf(record.get("logger")).startsWith("org.eclipse.angus"))
                        .map(Object::toString))
                .isNotEmpty()
                .noneMatch(text -> text.matches("(?s).*(?<![0-9a-fA-F])5[0-9]{2}[ -].*"));
    }

    @Test
    @DisplayName("an input error logs only the four keys and neither the recipient nor the values")
    void inputErrorLeaksNothing(CapturedOutput output) {
        String token = TestDatabase.randomSecret();
        String recipient = "Upper" + token.substring(1, 9) + "@example.com";
        int connections = server.connections();

        assertThat(context.getBean(MailSender.class)
                        .send(request(recipient, token))
                        .failureKind())
                .isEqualTo(MailFailureKind.INVALID_INPUT);

        assertThat(server.connections()).isEqualTo(connections);
        assertNoSecret(output, recipient, token);
        assertThat(JsonLogRecords.parse(output.getOut()).stream()
                        .filter(record -> SmtpMailSender.class.getName().equals(record.get("logger")))
                        .filter(record -> !"TRACE".equals(record.get("level"))))
                .singleElement()
                .satisfies(record -> assertThat(record)
                        .containsEntry("level", "WARN")
                        .containsEntry("templateId", "sample")
                        .containsEntry("language", "ja")
                        .containsEntry("failureKind", "INVALID_INPUT")
                        .doesNotContainKey("exceptionType"));
    }
}
