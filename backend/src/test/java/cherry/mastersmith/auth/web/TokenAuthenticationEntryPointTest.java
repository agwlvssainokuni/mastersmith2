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
package cherry.mastersmith.auth.web;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import cherry.mastersmith.common.error.domain.ProblemType;
import cherry.mastersmith.common.security.ErrorResponseWriter;
import cherry.mastersmith.common.testsupport.LogEvents;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;

class TokenAuthenticationEntryPointTest {

    private final ErrorResponseWriter writer = new ErrorResponseWriter() {
        @Override
        public void write(HttpServletRequest request, HttpServletResponse response, ProblemType problemType)
                throws IOException {
            response.setStatus(problemType.status());
        }
    };

    private final TokenAuthenticationEntryPoint entryPoint = new TokenAuthenticationEntryPoint(writer);

    private final Logger logger = (Logger) LoggerFactory.getLogger(TokenAuthenticationEntryPoint.class);

    private final Level originalLevel = logger.getLevel();

    @AfterEach
    void restoreLevel() {
        logger.setLevel(originalLevel);
    }

    private MockHttpServletResponse commence(org.springframework.security.core.AuthenticationException exception)
            throws IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        entryPoint.commence(new MockHttpServletRequest(), response, exception);
        return response;
    }

    @Test
    @DisplayName("neither the log nor the response carries the token value")
    void noTokenValue() throws IOException {
        logger.setLevel(Level.DEBUG);
        String token = "header.payload.signature";

        try (LogEvents events = LogEvents.capture(TokenAuthenticationEntryPoint.class)) {
            MockHttpServletResponse response = commence(new InsufficientAuthenticationException("Bearer " + token));

            assertThat(events.list().getFirst().getKeyValuePairs().toString()).doesNotContain(token);
            assertThat(events.list().getFirst().getFormattedMessage()).doesNotContain(token);
            assertThat(response.getContentAsString()).doesNotContain(token);
        }
    }
}
