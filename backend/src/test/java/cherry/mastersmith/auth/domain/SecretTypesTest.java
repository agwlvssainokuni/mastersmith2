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
package cherry.mastersmith.auth.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SecretTypesTest {

    private static final String SECRET = "tsecret-value-0123456789abcdef";

    @Test
    @DisplayName("a token value type keeps its value")
    void tokenValues() {
        assertThat(new RefreshTokenValue(SECRET).value()).isEqualTo(SECRET);
    }

    @Test
    @DisplayName("token value types reject null")
    void rejectsNull() {
        assertThatThrownBy(() -> new RefreshTokenValue(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new AccessTokenValue(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("an authentication event keeps the entered email")
    void authenticationEventKeepsEmail() {
        String email = "entered-user@example.com";
        AuthenticationEvent event = AuthenticationEvent.of(
                AuthenticationEventType.LOGIN_FAILED,
                Instant.parse("2026-10-02T01:02:03Z"),
                email,
                42L,
                LoginFailureReason.ACCOUNT_SUSPENDED,
                new ClientInfo("192.0.2.10", "Mozilla/5.0", "trace-0001"));

        assertThat(event.enteredEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("an authenticated user keeps the email")
    void authenticatedUserKeepsEmail() {
        String email = "authenticated-user@example.com";
        AuthenticatedUser user = new AuthenticatedUser(7L, email, true);

        assertThat(user.email()).isEqualTo(email);
    }
}
