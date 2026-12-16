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
package cherry.mastersmith.common.error.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import cherry.mastersmith.common.observability.TraceIdProvider;
import cherry.mastersmith.common.testsupport.LogEvents;
import cherry.mastersmith.common.web.MastersmithWebProperties;
import io.micrometer.tracing.Tracer;
import java.sql.SQLException;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.unit.DataSize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 例外の変換の1か所を、Spring を起動しない MockMvc で確かめる。
 *
 * <p>3巡目 層の重なりで、4xx の変換・業務例外・想定外の例外の応答とログ・排他の失敗の連なりの確かめを消した（同じ入力と結果を
 * {@code ErrorResponseIT} と {@code LoginApiIT.LockTimeout} が確かめる）。ここに残るのは、結合テストが通らない入力（一意の違反の
 * 連なり・一意の違反でない SQL の誤り）と、ほかの想定外の例外のログに {@code exceptionClass} の鍵が無いことの確かめ。
 */
class GlobalExceptionHandlerTest {

    /** 排他されていた行の値に見立てた、出力の中で見分けやすい文字。 */
    private static final String ROW_VALUE = "row-value-7f3a@example.com";

    /**
     * テスト用の窓口。MockMvc へ直接渡す。アプリを起動するほかのテストの部品の走査で読み込まれないよう、設定しない値を条件にする。
     */
    @RestController
    @ConditionalOnBooleanProperty("mastersmith.test-fixture.standalone-only")
    static class Endpoints {

        @GetMapping("/api/boom")
        String boom() {
            throw new IllegalStateException("内部の情報 secret-value-123");
        }

        @GetMapping("/api/unique-violation/spring")
        String uniqueViolationSpring() {
            throw new DataIntegrityViolationException(
                    "could not execute statement " + ROW_VALUE,
                    new ConstraintViolationException(
                            ROW_VALUE, new SQLException(ROW_VALUE, "23505", 23505), "PUBLIC.UK_USERS_EMAIL"));
        }

        @GetMapping("/api/unique-violation/hibernate")
        String uniqueViolationHibernate() {
            throw new IllegalStateException(
                    "招待の作成に失敗しました " + ROW_VALUE,
                    new ConstraintViolationException(
                            ROW_VALUE,
                            new SQLException(ROW_VALUE, "23505", 23505),
                            "PUBLIC.UK_INVITATIONS_PENDING_EMAIL"));
        }

        @GetMapping("/api/unique-violation/sql-state")
        String uniqueViolationSqlState() {
            throw new IllegalStateException(ROW_VALUE, new SQLException(ROW_VALUE, "23505", 23505));
        }

        @GetMapping("/api/other-sql-error")
        String otherSqlError() {
            throw new IllegalStateException("内部の情報", new SQLException("内部の情報", "42000", 42000));
        }
    }

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new Endpoints())
            .setControllerAdvice(new GlobalExceptionHandler(new ErrorResponseFactory(
                    new ProblemBaseUrlResolver(new MastersmithWebProperties(null, false, DataSize.ofMegabytes(1))),
                    new TraceIdProvider(mock(Tracer.class)))))
            .build();

    private ResultActions perform(org.springframework.test.web.servlet.RequestBuilder request) throws Exception {
        return mockMvc.perform(request);
    }

    private static void expectProblem(ResultActions result, int status, String code) throws Exception {
        result.andExpect(status().is(status))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.code").value(code));
    }

    @Test
    @DisplayName("other unexpected exceptions keep the cause and get no exceptionClass key (U3)")
    void otherServerErrorsKeepTheCause() throws Exception {
        try (LogEvents events = LogEvents.capture(GlobalExceptionHandler.class)) {
            perform(get("/api/boom"));

            ILoggingEvent event = events.list().getFirst();
            assertThat(event.getThrowableProxy()).isNotNull();
            assertThat(event.getKeyValuePairs()).extracting(pair -> pair.key).containsExactly("code", "status");
        }
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "/api/unique-violation/spring, org.springframework.dao.DataIntegrityViolationException",
        "/api/unique-violation/hibernate, java.lang.IllegalStateException",
        "/api/unique-violation/sql-state, java.lang.IllegalStateException"
    })
    @DisplayName(
            "a unique-violation chain stays 500 INTERNAL_ERROR and is logged once at ERROR with the class name only (FR8.2)")
    void uniqueViolationLoggedWithoutCause(String path, String exceptionClass) throws Exception {
        try (LogEvents events = LogEvents.capture(GlobalExceptionHandler.class)) {
            ResultActions result = perform(get(path));

            expectProblem(result, 500, "INTERNAL_ERROR");
            assertThat(result.andReturn().getResponse().getContentAsString())
                    .doesNotContain(ROW_VALUE)
                    .doesNotContain("UK_");
            List<ILoggingEvent> logged = events.list();
            assertThat(logged).hasSize(1);
            ILoggingEvent event = logged.getFirst();
            assertThat(event.getLevel()).isEqualTo(Level.ERROR);
            assertThat(event.getThrowableProxy()).isNull();
            assertThat(event.getFormattedMessage()).doesNotContain(ROW_VALUE).doesNotContain("UK_");
            assertThat(event.getKeyValuePairs())
                    .extracting(pair -> pair.key + "=" + pair.value)
                    .containsExactly("code=INTERNAL_ERROR", "status=500", "exceptionClass=" + exceptionClass);
        }
    }

    @Test
    @DisplayName("an SQL error that is not a unique violation keeps the cause (FR8.2)")
    void otherSqlErrorKeepsTheCause() throws Exception {
        try (LogEvents events = LogEvents.capture(GlobalExceptionHandler.class)) {
            expectProblem(perform(get("/api/other-sql-error")), 500, "INTERNAL_ERROR");

            ILoggingEvent event = events.list().getFirst();
            assertThat(event.getThrowableProxy()).isNotNull();
            assertThat(event.getKeyValuePairs()).extracting(pair -> pair.key).containsExactly("code", "status");
        }
    }
}
