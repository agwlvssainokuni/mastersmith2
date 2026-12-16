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

import cherry.mastersmith.targetdb.domain.SqlDiagnosis;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 書き込みの値を持つ型の単体テスト（Intent 261016-business-data-views の U2、BR12.1）。値はすべて架空。 */
class WriteValueTypesTest {

    private static final String SECRET = "秘密の値-123";

    private static final WriteOrigin ORIGIN = new WriteOrigin("192.0.2.1", "agent", "/api/tables/rows", null);

    @Test
    @DisplayName("a request without a key has an empty key input")
    void requestWithoutKey() {
        assertThat(new WriteRequest(new TableQuery("s", "t", null), WriteOperation.CREATE, null, null)
                        .key()
                        .values())
                .isEmpty();
    }

    @Test
    @DisplayName("the values are copied and cannot be changed afterwards")
    void valuesAreImmutable() {
        Map<String, String> source = new HashMap<>();
        source.put("a", null);
        WriteValues values = new WriteValues(source);
        source.put("b", "x");

        assertThat(values.values()).containsOnlyKeys("a").containsEntry("a", null);
        assertThatThrownBy(() -> values.values().put("c", "y")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("a typed value rejects OTHER")
    void typedValue() {
        assertThatThrownBy(() -> new TypedValue("x", new BoundValue(ValueType.OTHER, "x")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("the change event keeps the key detail and checks that the result matches the reason")
    void changeEvent() {
        AuditDetailBuilder.AuditDetail detail = AuditDetailBuilder.build(Map.of("id", SECRET));
        BusinessDataChangedEvent event = BusinessDataChangedEvent.of(
                1L, 7L, "sample", "item", WriteOperation.DELETE, null, detail, Instant.EPOCH, ORIGIN);

        assertThat(event.result()).isEqualTo(BusinessDataAuditResult.SUCCESS);
        assertThat(event.detail()).contains(SECRET);
        assertThat(BusinessDataChangedEvent.of(
                                1L,
                                null,
                                "s",
                                "t",
                                WriteOperation.UPDATE,
                                BusinessDataAuditReason.BUSINESS_TARGET_DB_TIMEOUT,
                                detail,
                                Instant.EPOCH,
                                ORIGIN)
                        .result())
                .isEqualTo(BusinessDataAuditResult.UNKNOWN);
        assertThatThrownBy(() -> new BusinessDataChangedEvent(
                        1L,
                        null,
                        "s",
                        "t",
                        WriteOperation.CREATE,
                        BusinessDataAuditResult.SUCCESS,
                        BusinessDataAuditReason.BUSINESS_ROW_NOT_FOUND,
                        null,
                        0,
                        false,
                        Instant.EPOCH,
                        ORIGIN))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BusinessDataChangedEvent(
                        1L,
                        null,
                        "s",
                        "t",
                        WriteOperation.CREATE,
                        BusinessDataAuditResult.UNKNOWN,
                        BusinessDataAuditReason.BUSINESS_ROW_NOT_FOUND,
                        null,
                        0,
                        false,
                        Instant.EPOCH,
                        ORIGIN))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("the origin cuts a long user agent and requires the source address")
    void origin() {
        assertThat(new WriteOrigin("192.0.2.1", "x".repeat(600), null, null).userAgent())
                .hasSize(512);
        assertThatThrownBy(() -> new WriteOrigin(null, null, null, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("a failure keeps its reason and foreign keys and validations check their arguments")
    void failuresAndForeignKeys() {
        RowWriteFailure failure = new RowWriteFailure(
                RowWriteFailureReason.DUPLICATE, RowWriteStage.WRITE, new SqlDiagnosis("23505", 0, "E"));

        assertThat(failure.reason()).isEqualTo(RowWriteFailureReason.DUPLICATE);
        assertThatThrownBy(() -> new ForeignKeyRef(List.of("a", "b"), "ref", List.of("id"), java.util.Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new WriteValidation.Invalid(List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThat(WriteOperation.UPDATE.allowedOperation()).isEqualTo(AllowedOperation.UPDATE);
    }
}
