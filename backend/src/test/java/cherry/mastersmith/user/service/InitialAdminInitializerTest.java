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
package cherry.mastersmith.user.service;

import static cherry.mastersmith.common.testsupport.LogEvents.keyValues;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import cherry.mastersmith.common.testsupport.LogEvents;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.ApplicationEventPublisher;

class InitialAdminInitializerTest {

    private static final String PASSWORD = "初期管理者のパスワード1";

    private static final Instant NOW = Instant.parse("2026-10-04T00:00:00Z");

    private final UserAccountService service = mock(UserAccountService.class);

    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

    private static String render(ILoggingEvent event) {
        return event.getFormattedMessage() + " " + event.getKeyValuePairs();
    }

    /**
     * INFO のログにメールアドレスそのもの（そろえた値・設定の値）が無く、キー {@code email} が無く、キー {@code maskedEmail}
     * に伏せ字だけが載ることを確かめる（Intent 260929-log-deps-cleanup の FR1.1）。
     */
    private static void assertMaskedEmailOnly(ILoggingEvent event, String... rawEmails) {
        assertThat(event.getLevel()).isEqualTo(Level.INFO);
        for (String raw : rawEmails) {
            assertThat(render(event)).as("メールアドレスそのものがログに出ていない").doesNotContain(raw);
        }
        assertThat(keyValues(event))
                .as("キー maskedEmail に伏せ字だけが載り、キー email が無い")
                .doesNotContainKey("email")
                .containsEntry("maskedEmail", "a***@example.com");
    }

    private List<ILoggingEvent> run(String email, String password, boolean[] created) {
        try (LogEvents events = LogEvents.capture(InitialAdminInitializer.class)) {
            created[0] = new InitialAdminInitializer(
                            new InitialAdminProperties(email, password),
                            service,
                            publisher,
                            Clock.fixed(NOW, ZoneOffset.UTC))
                    .createIfNeeded();
            return events.list();
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @DisplayName("missing or invalid settings create nothing and warn with the reason and the fix")
    @CsvSource(
            delimiter = '|',
            nullValues = "NULL",
            value = {
                "NULL|初期管理者のパスワード1|メールアドレス（email）が設定されていません",
                "admin@example.com|NULL|パスワード（password）が設定されていません",
                "admin-example.com|初期管理者のパスワード1|メールアドレス（email）の形式が正しくありません",
                "admin@example.com|elevenchars|12 文字未満です",
                "admin@example.com|ああああああああああああああああああああああああa|72 バイトを超えています"
            })
    void invalidSettings(String email, String password, String reason) {
        boolean[] created = new boolean[1];

        List<ILoggingEvent> events = run(email, password, created);

        assertThat(created[0]).isFalse();
        assertThat(events).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.WARN);
            assertThat(render(event)).contains(reason).contains("再起動すると");
            if (password != null) {
                assertThat(render(event)).doesNotContain(password);
            }
        });
        verify(service, never()).createUser(any(NewUser.class));
        verify(service, never()).rescueInitialAdmin(any(), any());
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName(
            "a duplicate created concurrently is treated as already existing, logged at INFO with the masked email only")
    void duplicate() {
        when(service.rescueInitialAdmin(any(), any())).thenReturn(new InitialAdminRescueResult.NotFound());
        when(service.createUser(any(NewUser.class))).thenReturn(new CreateUserResult.EmailAlreadyUsed());
        boolean[] created = new boolean[1];

        List<ILoggingEvent> events = run("admin@example.com", PASSWORD, created);

        assertThat(created[0]).isFalse();
        assertThat(events).singleElement().satisfies(event -> {
            assertThat(event.getFormattedMessage()).isEqualTo("初期管理者は既にいるため、作成しませんでした");
            assertThat(render(event)).doesNotContain(PASSWORD);
            assertMaskedEmailOnly(event, "admin@example.com");
        });
        verifyNoInteractions(publisher);
    }
}
