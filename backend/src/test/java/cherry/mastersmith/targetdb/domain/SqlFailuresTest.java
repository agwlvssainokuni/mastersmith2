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

import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SqlFailuresTest {

    /** 自分自身を原因に持つ例外（たどるのが止まることを確かめる）。 */
    private static RuntimeException selfCaused() {
        return new RuntimeException("x") {
            @Override
            public synchronized Throwable getCause() {
                return this;
            }
        };
    }

    @Test
    @DisplayName("finds the first SQLException in the cause chain")
    void firstSql() {
        SQLException inner = new SQLException("inner", "23505");
        SQLException outer = new SQLException("outer", "HY000", inner);

        assertThat((Object) SqlFailures.firstSql(new RuntimeException(outer))).isSameAs(outer);
        assertThat((Object) SqlFailures.firstSql(new RuntimeException("plain"))).isNull();
        assertThat((Object) SqlFailures.firstSql(selfCaused())).isNull();
        assertThat((Object) SqlFailures.firstSql(null)).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {SqlFailures.QUERY_CANCELED, SqlFailures.QUERY_INTERRUPTED})
    @DisplayName("query cancel and interrupt SQLStates are timeouts")
    void sqlStateTimeouts(String sqlState) {
        assertThat(SqlFailures.timedOut(new RuntimeException(new SQLException("m", sqlState))))
                .isTrue();
    }

    @Test
    @DisplayName("SQLTimeoutException and SocketTimeoutException are timeouts; others are not")
    void typeTimeouts() {
        assertThat(SqlFailures.timedOut(new SQLTimeoutException())).isTrue();
        assertThat(SqlFailures.timedOut(new SQLException("m", "08S01", new SocketTimeoutException())))
                .isTrue();
        assertThat(SqlFailures.timedOut(new SQLException("m", "23505"))).isFalse();
        assertThat(SqlFailures.timedOut(selfCaused())).isFalse();
    }

    @Test
    @DisplayName("SQLState class 08 anywhere in the chain is a connection failure")
    void connectionFailed() {
        assertThat(SqlFailures.connectionFailed(new RuntimeException(new SQLException("m", "08001"))))
                .isTrue();
        assertThat(SqlFailures.connectionFailed(new SQLException("m", "57014"))).isFalse();
        assertThat(SqlFailures.connectionFailed(new SQLException("m", (String) null)))
                .isFalse();
        assertThat(SqlFailures.connectionFailed(selfCaused())).isFalse();
    }
}
