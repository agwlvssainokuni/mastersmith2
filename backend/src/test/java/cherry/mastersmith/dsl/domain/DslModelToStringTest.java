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
package cherry.mastersmith.dsl.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DSL のモデル（{@link DslModel}）の文字列化の単体テスト（Intent 261015-deps-ui-carryover の依頼者の決定 A、FR4.1・NFR4）。名前と
 * 表示名が出ず、識別の先頭と件数だけが出ることを確かめる。
 *
 * <p>2巡目 段3（テストの見直し）で、モデルを包む結果の型（{@code ActiveDsl.Present}・{@code DslReadResult.Valid}・
 * {@code DslStartupReadResult.Valid}。どれも {@code toString} を上書きしない record）の文字列と、メニューが0件のモデルの文字列の
 * 確かめを消した。どちらも Java の record の既定の文字列化と文字列の連結だけを見ていた。値を伏せるのは {@link DslModel#toString()}
 * だけで、それは {@link #toStringHidesNamesAndLabels()} が確かめる。
 */
class DslModelToStringTest {

    private static DslModel model() {
        DslTable table = new DslTable(
                "MARKER_TABLE",
                new cherry.mastersmith.dsl.domain.DisplayName("MARKER_TABLE_JA", "MARKER_TABLE_EN"),
                false,
                List.of("MARKER_COLUMN"),
                List.of(),
                Map.of("MARKER_COLUMN", DslModelTest.column("MARKER_COLUMN")));
        DslSchema schema = new DslSchema(
                "MARKER_SCHEMA",
                new cherry.mastersmith.dsl.domain.DisplayName("MARKER_SCHEMA_JA", "MARKER_SCHEMA_EN"),
                Map.of("MARKER_TABLE", table));
        DslMenuItem menu = new DslMenuItem(
                new cherry.mastersmith.dsl.domain.DisplayName("MARKER_MENU_JA", "MARKER_MENU_EN"),
                null,
                new TableRef("MARKER_SCHEMA", "MARKER_TABLE"),
                List.of());
        return new DslModel(DslModelTest.HASH, DslFormat.CURRENT_VERSION, List.of(schema), List.of(menu, menu));
    }

    @Test
    @DisplayName("toString prints the hash prefix, the version and the counts but no name or label")
    void toStringHidesNamesAndLabels() {
        assertThat(model().toString())
                .isEqualTo("DslModel[dslHash=0123456789ab…, formatVersion=2, schemas=1, menus=2]")
                .doesNotContain("MARKER");
    }
}
