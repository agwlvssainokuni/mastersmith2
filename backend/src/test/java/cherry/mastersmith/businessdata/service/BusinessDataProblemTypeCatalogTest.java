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
package cherry.mastersmith.businessdata.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.error.domain.ProblemType;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 業務データの問題の種類（BR1.9）の単体テスト。
 *
 * <p>日英の文言（解決の手順を持たないのは {@code BUSINESS_ROW_OPERATION_NOT_ALLOWED} だけ）・一覧が定義をそのまま返すこと・共通の code を
 * 重ねて定義しないこと（ほかの一覧と code・slug が重ならないこと）は、機能をまたぐ表 {@code ProblemTypeCatalogsTest}（ルートのパッケージ）
 * が確かめる（段4でまとめた）。
 */
class BusinessDataProblemTypeCatalogTest {

    private final List<ProblemType> types = new BusinessDataProblemTypeCatalog().problemTypes();

    @Test
    @DisplayName("the catalog has the eight read codes and the five write codes with one status each")
    void codesAndStatuses() {
        // Intent 261029-reference-lookup-cleanup の U1 は新しい code を作らず、参照先の失敗を既存の code に写す（BR1.5・BR1.6、T-C3、NFR6.1）。
        Map<String, Integer> statuses =
                types.stream().collect(Collectors.toMap(ProblemType::code, ProblemType::status));

        assertThat(statuses)
                .containsExactlyInAnyOrderEntriesOf(Map.ofEntries(
                        Map.entry("BUSINESS_DSL_NOT_APPLIED", 404),
                        Map.entry("BUSINESS_TABLE_NOT_FOUND", 404),
                        Map.entry("BUSINESS_ROW_NOT_FOUND", 404),
                        Map.entry("BUSINESS_ROW_OPERATION_NOT_ALLOWED", 409),
                        Map.entry("BUSINESS_ROW_NOT_UNIQUE", 409),
                        Map.entry("BUSINESS_TARGET_DB_MISMATCH", 409),
                        Map.entry("BUSINESS_TARGET_DB_UNAVAILABLE", 503),
                        Map.entry("BUSINESS_TARGET_DB_TIMEOUT", 503),
                        // U2（Intent 261016-business-data-views の B4、BR1.9）が足した書き込みの code（どれも 409）
                        Map.entry("BUSINESS_DEFINITION_CHANGED", 409),
                        Map.entry("BUSINESS_WRITE_NOT_CONFIGURED", 409),
                        Map.entry("BUSINESS_DUPLICATE_VALUE", 409),
                        Map.entry("BUSINESS_REFERENCE_NOT_FOUND", 409),
                        Map.entry("BUSINESS_SAVE_REJECTED", 409)));
    }

    @Test
    @DisplayName("the codes do not repeat")
    void noDuplicates() {
        assertThat(types).extracting(ProblemType::code).doesNotHaveDuplicates();
        assertThat(types).extracting(ProblemType::slug).doesNotHaveDuplicates();
    }
}
