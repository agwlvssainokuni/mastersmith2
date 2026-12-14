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
package cherry.mastersmith.targetdb.domain;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.spi.ILoggingEvent;
import cherry.mastersmith.common.testsupport.LogEvents;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.KeyValuePair;

class SqlDiagnosisTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqlDiagnosisTest.class);

    /** キーと値を「キー=値」の並びにする（順を確かめるため）。 */
    private static List<String> pairs(ILoggingEvent event) {
        return event.getKeyValuePairs().stream().map(KeyValuePair::toString).toList();
    }

    @Test
    @DisplayName("of takes all clues from the SQLException when present")
    void ofWithSql() {
        SQLException sql = new SQLException("message", "57014", 1969);

        assertThat(SqlDiagnosis.of(sql, new IllegalStateException("x")))
                .isEqualTo(new SqlDiagnosis("57014", 1969, "java.sql.SQLException"));
    }

    @Test
    @DisplayName("of uses only the fallback class name without an SQLException")
    void ofWithoutSql() {
        assertThat(SqlDiagnosis.of(null, new IllegalStateException("x")))
                .isEqualTo(new SqlDiagnosis(null, null, "java.lang.IllegalStateException"));
    }

    @Test
    @DisplayName("addTo adds all three keys in order even when values are null")
    void addToKeepsNullKeys() {
        try (LogEvents events = LogEvents.capture(SqlDiagnosisTest.class)) {
            new SqlDiagnosis(null, 1205, null)
                    .addTo(LOGGER.atWarn().addKeyValue("purpose", "LIST"))
                    .log("diagnosis");

            assertThat(events.list())
                    .singleElement()
                    .satisfies(event -> assertThat(pairs(event))
                            .containsExactly(
                                    "purpose=\"LIST\"",
                                    "sqlState=\"null\"",
                                    "vendorCode=\"1205\"",
                                    "exceptionClass=\"null\""));
        }
    }

    @Test
    @DisplayName("addPresentTo adds only non-null keys in order")
    void addPresentToOmitsNullKeys() {
        try (LogEvents events = LogEvents.capture(SqlDiagnosisTest.class)) {
            new SqlDiagnosis("57014", null, "java.sql.SQLException")
                    .addPresentTo(LOGGER.atWarn().addKeyValue("purpose", "REFERENCE"))
                    .log("diagnosis");
            SqlDiagnosis.NONE.addPresentTo(LOGGER.atWarn()).log("none");

            assertThat(events.list()).hasSize(2);
            assertThat(pairs(events.list().get(0)))
                    .containsExactly(
                            "purpose=\"REFERENCE\"", "sqlState=\"57014\"", "exceptionClass=\"java.sql.SQLException\"");
            assertThat(events.list().get(1).getKeyValuePairs()).isNullOrEmpty();
        }
    }
}
