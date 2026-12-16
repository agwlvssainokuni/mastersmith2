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

import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.mail.domain.MailFailureKind;
import cherry.mastersmith.mail.domain.MailRequest;
import cherry.mastersmith.mail.domain.MailSendResult;
import cherry.mastersmith.mail.service.MailSender;
import cherry.mastersmith.mail.testsupport.MailTestApplication;
import cherry.mastersmith.mail.testsupport.SmtpTestServer;
import cherry.mastersmith.mail.testsupport.TestCertificates;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 送信の失敗の結合テスト（NFR9.2・NFR6.1・NFR6.3、BR1.5・BR5.3）。受け手の側で失敗を作り、失敗の種類と、受け手が受けた接続が
 * 1回だけであること（自動でやり直さない）を確かめる。時間切れはテストの設定で短い値（1 秒）にする。
 *
 * <p>2巡目 段1で、{@code MailSecretLeakIT} と同じ受け手・同じ設定で同じ失敗を起こしていた4つ（閉じた番号・応答しない受け手・認証の
 * 拒否・宛先の拒否）を {@code MailSecretLeakIT} にまとめた（失敗の種類・接続の数・メールが届かないこと・待ち続けないことは、そちらの
 * TRACE の送信で確かめる）。ここには、STARTTLS を求めて受け手が持たない場合と、正しい資格情報で STARTTLS の上で送れる場合を残す。
 * 後者は {@code MailTlsIT} のもとの {@code #sendsOverStarttls}（名前の合う証明書の STARTTLS で送れる）も受け持つ。
 */
class MailSendFailureIT {

    private static final MailRequest REQUEST =
            new MailRequest("sample", "ja", "taro@example.com", Map.of("name", "太郎", "link", "https://example.com/"));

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
}
