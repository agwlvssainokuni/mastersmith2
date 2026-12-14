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
package cherry.mastersmith.common.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class ConstraintViolationsTest {

    /** 違反の文に入った値に見立てた、出力の中で見分けやすい文字。 */
    private static final String ROW_VALUE = "row-value-7f3a@example.com";

    private static Throwable violation(String sqlState, String message, String constraintName) {
        SQLException sql = new SQLException(message, sqlState);
        return new DataIntegrityViolationException(
                "wrapped", new ConstraintViolationException("violation", sql, constraintName));
    }

    @Test
    @DisplayName("a unique violation collects the SQLState and the upper-cased constraint name and message")
    void collectsUniqueViolation() {
        var evidence =
                ConstraintViolations.evidenceOf(violation("23505", "dup on uk_x " + ROW_VALUE, "uk_groups_name_key"));

        assertThat(evidence.unique()).isTrue();
        assertThat(evidence.foreignKey()).isFalse();
        assertThat(evidence.sqlState()).isEqualTo("23505");
        assertThat(evidence.mentions("UK_GROUPS_NAME_KEY")).isTrue();
        assertThat(evidence.mentions("UK_X")).isTrue();
    }

    @Test
    @DisplayName("foreign key violations 23503 and 23506 are recognized")
    void collectsForeignKeyViolation() {
        assertThat(ConstraintViolations.evidenceOf(violation("23503", "fk", null))
                        .foreignKey())
                .isTrue();
        assertThat(ConstraintViolations.evidenceOf(violation("23506", "fk", null))
                        .foreignKey())
                .isTrue();
    }

    @Test
    @DisplayName("a chain without SQL exceptions gives empty evidence, and a self cause does not loop")
    void emptyEvidence() {
        RuntimeException self = new RuntimeException("x") {
            @Override
            public synchronized Throwable getCause() {
                return this;
            }
        };
        var evidence = ConstraintViolations.evidenceOf(self);

        assertThat(evidence.unique()).isFalse();
        assertThat(evidence.foreignKey()).isFalse();
        assertThat(evidence.sqlState()).isNull();
        assertThat(evidence.text()).isEmpty();
        assertThat(ConstraintViolations.evidenceOf(null).text()).isEmpty();
    }

    @Test
    @DisplayName("the evidence string does not contain the violation message")
    void toStringHidesMessage() {
        var evidence = ConstraintViolations.evidenceOf(violation("23505", ROW_VALUE, "uk_x"));

        assertThat(evidence.toString()).doesNotContain(ROW_VALUE.toUpperCase()).contains("23505");
    }

    @Test
    @DisplayName("the first constraint violation decides whether the named constraint was hit")
    void firstViolationMentions() {
        assertThat(ConstraintViolations.firstViolationMentions(
                        violation("23505", "m", "uk_users_email"), "UK_USERS_EMAIL"))
                .isTrue();
        assertThat(ConstraintViolations.firstViolationMentions(violation("23505", "m", "uk_other"), "UK_USERS_EMAIL"))
                .isFalse();
        assertThat(ConstraintViolations.firstViolationMentions(violation("23505", "m", null), "UK_USERS_EMAIL"))
                .isFalse();
        assertThat(ConstraintViolations.firstViolationMentions(new DataIntegrityViolationException("plain"), "UK"))
                .isFalse();
        assertThat(ConstraintViolations.firstViolationMentions(null, "UK")).isFalse();
    }
}
