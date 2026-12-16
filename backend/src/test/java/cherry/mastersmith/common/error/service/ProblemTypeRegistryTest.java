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
package cherry.mastersmith.common.error.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.error.domain.CommonProblemTypes;
import cherry.mastersmith.common.error.domain.LocalizedText;
import cherry.mastersmith.common.error.domain.ProblemType;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 問題の種類の登録簿の単体テスト。
 *
 * <p>3巡目 層の重なりで、集めること・code と slug で引くこと・code と slug の重複で止まることの確かめを消した（同じ入力と結果を
 * {@code ProblemTypePageIT}（説明ページを slug で引く）と {@code ProblemTypeDuplicateStartupIT}（起動の成功と重複での失敗）が
 * 確かめる）。ここに残るのは、結合テストが与えない入力（定義の無い code・カタログが無い）と、共通の種類の一覧と文言の確かめ。
 */
class ProblemTypeRegistryTest {

    @Test
    @DisplayName("unknown code or slug returns empty")
    void unknownReturnsEmpty() {
        ProblemTypeRegistry registry = new ProblemTypeRegistry(List.of(new CommonProblemTypeCatalog()));

        assertThat(registry.findBySlug("no-such-problem")).isEmpty();
        assertThat(registry.findByCode("NO_SUCH_PROBLEM")).isEmpty();
    }

    @Test
    @DisplayName("an empty list of catalogs yields an empty registry")
    void emptyCatalogs() {
        ProblemTypeRegistry registry = new ProblemTypeRegistry(List.of());

        assertThat(registry.all()).isEmpty();
        assertThat(registry.findByCode("NOT_FOUND")).isEmpty();
    }

    @Test
    @DisplayName("every U1 problem type has Japanese and English title, description and resolution")
    void u1ProblemTypesAreBilingual() {
        assertThat(CommonProblemTypes.all())
                .extracting(ProblemType::code)
                .containsExactlyInAnyOrder(
                        "VALIDATION_FAILED",
                        "MALFORMED_REQUEST",
                        "NOT_FOUND",
                        "METHOD_NOT_ALLOWED",
                        "NOT_ACCEPTABLE",
                        "PAYLOAD_TOO_LARGE",
                        "UNSUPPORTED_MEDIA_TYPE",
                        "INTERNAL_ERROR");
        for (ProblemType type : CommonProblemTypes.all()) {
            for (LocalizedText text : List.of(type.title(), type.description(), type.resolution())) {
                assertThat(text).as(type.code()).isNotNull();
                assertThat(text.ja()).as(type.code()).isNotBlank();
                assertThat(text.en()).as(type.code()).isNotBlank();
            }
        }
    }
}
