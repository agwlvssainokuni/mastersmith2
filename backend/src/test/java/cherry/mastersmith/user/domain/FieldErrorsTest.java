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
package cherry.mastersmith.user.domain;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.error.domain.CommonProblemTypes;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * 入力の誤りの業務エラーの組み立ての単体テスト。
 *
 * <p>このパッケージには氏名の決まり {@link DisplayName} があるため、JUnit の説明の注釈は完全な名前で書く。
 */
class FieldErrorsTest {

    @Test
    @org.junit.jupiter.api.DisplayName("builds VALIDATION_FAILED with the field names and reasons in order")
    void buildsValidationFailedInOrder() {
        var exception = FieldErrors.validationFailed(List.of(
                new FieldError("displayName", FieldErrorReason.REQUIRED),
                new FieldError("language", FieldErrorReason.INVALID_VALUE)));

        assertThat(exception.getProblemType()).isEqualTo(CommonProblemTypes.VALIDATION_FAILED);
        assertThat(exception.getProperties())
                .isEqualTo(Map.of(
                        FieldErrors.FIELD_ERRORS,
                        List.of(
                                Map.of("field", "displayName", "reason", "REQUIRED"),
                                Map.of("field", "language", "reason", "INVALID_VALUE"))));
    }

    @Test
    @org.junit.jupiter.api.DisplayName("builds VALIDATION_FAILED for a single field")
    void buildsValidationFailedForSingleField() {
        var exception = FieldErrors.validationFailed("name", FieldErrorReason.TOO_LONG);

        assertThat(exception.getProblemType()).isEqualTo(CommonProblemTypes.VALIDATION_FAILED);
        assertThat(exception.getProperties())
                .isEqualTo(Map.of(FieldErrors.FIELD_ERRORS, List.of(Map.of("field", "name", "reason", "TOO_LONG"))));
    }
}
