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
package cherry.mastersmith.mail.transport;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.mail.domain.MailFailureKind;
import cherry.mastersmith.mail.domain.MailRequest;
import cherry.mastersmith.mail.domain.MailSendResult;
import cherry.mastersmith.mail.service.MailSender;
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
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 送信の失敗の結合テスト（NFR9.2・NFR6.1・NFR6.3、BR1.5・BR5.3）。受け手の側で失敗を作り、失敗の種類と、受け手が受けた接続が
 * 1回だけであること（自動でやり直さない）を確かめる。時間切れはテストの設定で短い値（1 秒）にする。
 *
 * <p>2巡目 段1で、{@code MailSecretLeakIT} と同じ受け手・同じ設定で同じ失敗を起こしていた4つ（閉じた番号・応答しない受け手・認証の
 * 拒否・宛先の拒否）を {@code MailSecretLeakIT} にまとめた。ここには、STARTTLS を求めて受け手が持たない場合と、正しい資格情報で
 * STARTTLS の上で送れる場合を残した。後者は {@code MailTlsIT} のもとの {@code #sendsOverStarttls}（名前の合う証明書の STARTTLS で
 * 送れる）も受け持つ。
 *
 * <p>3巡目 伏せ字で、機能ごとの漏えいのテストを1つにまとめたとき、その4つ（もとの {@code MailSecretLeakIT#connectionFailuresLeakNothing}・
 * {@code #refusalLeaksNothing}）をこのクラスへ戻した（{@link #connectionFailuresLeakNothing}・{@link #refusalLeaksNothing}）。もとと
 * 同じく、{@code cherry.mastersmith} のロガーを TRACE にした設定で受け手ごとにアプリを起動して1通送り、失敗の種類・受け手が受けた接続が
 * 1回だけであること（自動でやり直さない）・メールが届かないこと・待ち続けないことと、宛先・値・資格情報・SMTP の応答の形がログに出ない
 * ことを確かめる。
 */
class MailSendFailureIT {

    private static final MailRequest REQUEST =
            new MailRequest("sample", "ja", "taro@example.com", Map.of("name", "太郎", "link", "https://example.com/"));

    /** メソッドの呼び出しの追跡を TRACE にするロガー。 */
    private static final String TRACE_LOGGER = "cherry.mastersmith";

    private static TestCertificates certificates;

    @TempDir
    Path tempDir;

    @BeforeAll
    static void createCertificates() {
        certificates = TestCertificates.create();
    }

    @AfterAll
    static void deleteCertificates() {
        certificates.close();
    }

    private static Map<String, String> trace(Map<String, String> settings) {
        Map<String, String> all = new HashMap<>(settings);
        all.put("logging.level." + TRACE_LOGGER, "TRACE");
        return all;
    }

    private static MailRequest request(String recipient, String token) {
        return new MailRequest(
                "sample",
                "ja",
                recipient,
                Map.of("name", "秘密の氏名" + token, "link", "https://example.com/register?t=" + token));
    }

    /**
     * 受け手ごとの設定で TRACE のアプリを起動して1通送る（受け手の番号は起動の設定で決まるため）。同じ JVM のほかのテストへ TRACE を
     * 残さないよう、水準を戻してからアプリを止める。
     */
    private static MailSendResult sendWithTrace(Path dir, int port, Map<String, String> settings, MailRequest request) {
        try (ConfigurableApplicationContext started = MailTestApplication.start(dir, port, trace(settings))) {
            try {
                return started.getBean(MailSender.class).send(request);
            } finally {
                started.getBean(LoggingSystem.class).setLogLevel(TRACE_LOGGER, null);
            }
        }
    }

    private static void assertNoSecret(CapturedOutput output, String recipient, String token) {
        JsonLogRecords.assertContainsNoSecret(output.getAll(), recipient, token, "秘密の氏名");
    }

    private MailSendResult send(int port, Map<String, String> settings) {
        try (ConfigurableApplicationContext context = MailTestApplication.start(tempDir, port, settings)) {
            return context.getBean(MailSender.class).send(REQUEST);
        }
    }

    private static Map<String, String> starttlsRequired() {
        Map<String, String> settings = new HashMap<>(certificates.clientTrustSettings());
        settings.put("spring.mail.properties.mail.smtp.starttls.enable", "true");
        settings.put("spring.mail.properties.mail.smtp.starttls.required", "true");
        return settings;
    }

    @Test
    @DisplayName(
            "required STARTTLS against a receiver without STARTTLS is CONNECTION_FAILED with no mail and one connection")
    void starttlsNotOffered() {
        try (SmtpTestServer server = SmtpTestServer.builder().start()) {
            assertThat(send(server.port(), starttlsRequired()))
                    .isEqualTo(MailSendResult.failed(MailFailureKind.CONNECTION_FAILED));

            assertThat(server.messages()).isEmpty();
            assertThat(server.connections()).isEqualTo(1);
        }
    }

    @Test
    @DisplayName("correct credentials over required STARTTLS are accepted")
    void authenticationAccepted() {
        String user = "user" + TestDatabase.randomSecret();
        String password = TestDatabase.randomSecret();
        try (SmtpTestServer server = SmtpTestServer.builder()
                .tls(SmtpTestServer.Tls.STARTTLS_REQUIRED, certificates.serverContext(true))
                .requireAuth(user, password)
                .start()) {
            Map<String, String> settings = starttlsRequired();
            settings.put("spring.mail.username", user);
            settings.put("spring.mail.password", password);

            assertThat(send(server.port(), settings)).isEqualTo(MailSendResult.sent());
            assertThat(server.messages()).hasSize(1);
        }
    }

    /**
     * 受け手が接続を拒む（閉じた番号）場合と応答しない場合（もとは {@code MailSecretLeakIT#connectionFailuresLeakNothing}。
     * NFR9.2・NFR6.1・NFR6.3、BR1.5・BR5.3、NFR1.1・NFR2.1。3巡目 伏せ字で移した）。
     */
    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("a refused connection and a silent receiver log neither the recipient nor the values,"
            + " are CONNECTION_FAILED and TIMEOUT after one connection and do not wait forever")
    void connectionFailuresLeakNothing(CapturedOutput output) throws Exception {
        String token = TestDatabase.randomSecret();
        String recipient = "c" + token.substring(1, 9) + "@example.com";
        assertThat(sendWithTrace(
                        tempDir.resolve("closed"),
                        MailTestApplication.closedPort(),
                        Map.of(),
                        request(recipient, token)))
                .isEqualTo(MailSendResult.failed(MailFailureKind.CONNECTION_FAILED));
        try (SilentSmtpServer silent = new SilentSmtpServer()) {
            long started = System.nanoTime();

            assertThat(sendWithTrace(tempDir.resolve("silent"), silent.port(), Map.of(), request(recipient, token)))
                    .isEqualTo(MailSendResult.failed(MailFailureKind.TIMEOUT));

            assertThat(silent.connections()).as("自動でやり直さない").isEqualTo(1);
            assertThat(System.nanoTime() - started).as("起動を含めても待ち続けない").isLessThan(60_000_000_000L);
        }
        assertNoSecret(output, recipient, token);
    }

    /**
     * 認証の拒否と宛先の拒否（もとは {@code MailSecretLeakIT#refusalLeaksNothing}。NFR9.2・NFR6.3、BR1.5・BR5.3、NFR1.1・NFR2.1。
     * 3巡目 伏せ字で移した）。証明書は、このクラスで作ったもの（{@link #certificates}）を使う（もとはテストの中で作っていた）。
     */
    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("an authentication refusal and a recipient refusal are REJECTED after one connection with no mail and"
            + " log neither the recipient, the SMTP answer nor the credentials")
    void refusalLeaksNothing(CapturedOutput output) {
        String token = TestDatabase.randomSecret();
        String recipient = "x" + token.substring(1, 9) + "@example.com";
        String user = "user" + TestDatabase.randomSecret();
        String password = TestDatabase.randomSecret();
        try (SmtpTestServer refusing = SmtpTestServer.builder()
                .tls(SmtpTestServer.Tls.STARTTLS_REQUIRED, certificates.serverContext(true))
                .requireAuth(user, TestDatabase.randomSecret())
                .start()) {
            Map<String, String> settings = starttlsRequired();
            settings.put("spring.mail.username", user);
            settings.put("spring.mail.password", password);
            assertThat(sendWithTrace(tempDir.resolve("auth"), refusing.port(), settings, request(recipient, token)))
                    .isEqualTo(MailSendResult.failed(MailFailureKind.REJECTED));
            assertThat(refusing.messages()).isEmpty();
            assertThat(refusing.connections()).as("自動でやり直さない").isEqualTo(1);
        }
        try (SmtpTestServer rejecting =
                SmtpTestServer.builder().rejectRecipients().start()) {
            assertThat(sendWithTrace(
                            tempDir.resolve("recipient"), rejecting.port(), Map.of(), request(recipient, token)))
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
}
