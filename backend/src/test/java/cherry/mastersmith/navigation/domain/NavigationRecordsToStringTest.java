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
package cherry.mastersmith.navigation.domain;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.dsl.domain.DisplayName;
import cherry.mastersmith.navigation.web.DisplayLabelResponse;
import cherry.mastersmith.navigation.web.NavNodeResponse;
import cherry.mastersmith.navigation.web.NavTableRefResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * navigation の6つの record の単体テスト（Intent 261015-deps-ui-carryover の FR4.1）。DSL の表示名とスキーマ・テーブルの名前と表の種類が、
 * 応答の項目から読めることを確かめる。
 *
 * <p>3巡目で、文字列化（{@code toString}）の確かめを消した。値を伏せることは {@code TraceAspect} の側で一律に行う形に変えたため。
 */
class NavigationRecordsToStringTest {

    private static final String SCHEMA = "MARKER_SCHEMA";

    private static final String TABLE = "MARKER_TABLE";

    private static final DisplayName LABEL = new DisplayName("MARKER_JA", "MARKER_EN");

    @Test
    @org.junit.jupiter.api.DisplayName("the display label and its response keep the labels")
    void displayLabels() {
        DisplayLabel label = DisplayLabel.of(LABEL);
        DisplayLabelResponse response = DisplayLabelResponse.from(label);

        assertThat(label.ja()).isEqualTo("MARKER_JA");
        assertThat(response.en()).isEqualTo("MARKER_EN");
    }

    @Test
    @org.junit.jupiter.api.DisplayName("the node response carries the table kind")
    void nodeResponseCarriesTheTableKind() {
        NavNode node = new NavNode(
                "0",
                DisplayLabel.of(LABEL),
                "list",
                new NavTableRef(SCHEMA, TABLE),
                true,
                List.of(),
                NavTableKind.VIEW);
        NavNodeResponse response = NavNodeResponse.from(node);

        assertThat(response.tableKind()).isEqualTo("VIEW");
    }

    @Test
    @org.junit.jupiter.api.DisplayName("the table reference response keeps the schema and table names")
    void tableRefs() {
        NavTableRef ref = new NavTableRef(SCHEMA, TABLE);
        NavTableRefResponse response = NavTableRefResponse.from(ref);

        assertThat(response.schemaName()).isEqualTo(SCHEMA);
        assertThat(response.tableName()).isEqualTo(TABLE);
    }
}
