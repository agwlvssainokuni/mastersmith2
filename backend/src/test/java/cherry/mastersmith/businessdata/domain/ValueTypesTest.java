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
package cherry.mastersmith.businessdata.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture;
import cherry.mastersmith.dsl.domain.SortDirection;
import cherry.mastersmith.targetdb.domain.SqlDiagnosis;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 値を持つ型（BoundValue・RowKey・RowValues・SearchCondition・入力の型）の不変の単体テスト。 */
class ValueTypesTest {

    private static final String SECRET = "ペン山田 090-0000-0000";

    @Test
    @DisplayName("a bound value rejects the binary type and a missing type")
    void boundValue() {
        assertThatThrownBy(() -> new BoundValue(ValueType.BINARY, "x")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BoundValue(null, "x")).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("a row key keeps the key order and cannot be changed")
    void rowKey() {
        Map<String, BoundValue> source = new LinkedHashMap<>();
        source.put("b", new BoundValue(ValueType.STRING, SECRET));
        source.put("a", new BoundValue(ValueType.INTEGER, 1L));
        RowKey key = new RowKey(source);
        source.clear();

        assertThat(key.values().keySet()).containsExactly("b", "a");
        assertThatThrownBy(() -> key.values().put("c", null)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("row values keep null apart from an empty string and the truncated columns cannot be changed")
    void rowValues() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("name", SECRET);
        source.put("memo", null);
        source.put("note", "");
        RowValues values = new RowValues(source, Set.of("name"));

        assertThat(values.values()).containsEntry("memo", null).containsEntry("note", "");
        assertThatThrownBy(() -> values.truncatedColumns().add("x")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("the shape of a search condition must match the operator")
    void searchCondition() {
        assertThatThrownBy(() -> SearchCondition.contains("price", new BoundValue(ValueType.DECIMAL, BigDecimal.ONE)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SearchCondition.choice("kind", ValueType.STRING, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SearchCondition.range("price", ValueType.DECIMAL, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("a key input without values has an empty map")
    void rawInputs() {
        assertThat(new KeyInput(null).values()).isEmpty();
    }

    @Test
    @DisplayName("the definition id checks the hash and tells a changed definition apart")
    void definitionId() {
        DefinitionId current = BusinessDataDslFixture.DEFINITION;

        assertThat(current.changedFrom(null)).isFalse();
        assertThat(current.changedFrom(new RequestedDefinitionId(BusinessDataDslFixture.HASH, 7L)))
                .isFalse();
        assertThat(current.changedFrom(new RequestedDefinitionId(BusinessDataDslFixture.HASH, 8L)))
                .isTrue();
        assertThat(current.changedFrom(new RequestedDefinitionId(BusinessDataDslFixture.OTHER_HASH, 7L)))
                .isTrue();
        assertThat(current.changedFrom(new RequestedDefinitionId("ABC", 7L)))
                .as("形の正しくない値も違うとする")
                .isTrue();
        assertThat(current.changedFrom(new RequestedDefinitionId(null, null))).isTrue();
        assertThatThrownBy(() -> new DefinitionId("ABC", null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DefinitionId(BusinessDataDslFixture.HASH.toUpperCase(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("the page request keeps its range and computes the offset without overflow")
    void pageRequest() {
        assertThat(new PageRequest(PageRequest.MAX_PAGE, 100, null).offset()).isEqualTo(99_999_900L);
        assertThat(new PageRequest(1, 20, new SortKey("a", SortDirection.DESC)).sortKey())
                .isPresent();
        assertThatThrownBy(() -> new PageRequest(0, 20, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PageRequest(PageRequest.MAX_PAGE + 1, 20, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PageRequest(1, 10, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("the failure keeps no message and the rule and kind types check their arguments")
    void failureAndRules() {
        RowQueryFailure failure = new RowQueryFailure(
                RowQueryFailureReason.TIMEOUT, RowQueryStage.EXECUTE, new SqlDiagnosis("57014", 0, "x.Y"));

        assertThat(List.of(RowQueryFailure.class.getRecordComponents()))
                .extracting(java.lang.reflect.RecordComponent::getName)
                .containsExactly("reason", "stage", "diagnosis");
        assertThat(List.of(SqlDiagnosis.class.getRecordComponents()))
                .extracting(java.lang.reflect.RecordComponent::getName)
                .containsExactly("sqlState", "vendorCode", "exceptionClass");
        assertThat(failure.diagnosis().sqlState()).isEqualTo("57014");
        assertThatThrownBy(() -> new SearchRule(SearchMode.EQUALS, SearchOperatorPolicy.BOOLEAN_CHOICES))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SearchRule(SearchMode.CHOICE, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ColumnKind(null, true)).isInstanceOf(NullPointerException.class);
        assertThat(ValueType.TIME_TZ.rangeComparable()).isTrue();
        assertThat(ValueType.OTHER.rangeComparable()).isFalse();
    }
}
