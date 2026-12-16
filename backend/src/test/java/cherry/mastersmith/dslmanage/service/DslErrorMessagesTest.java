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
package cherry.mastersmith.dslmanage.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.i18n.domain.DisplayLanguage;
import cherry.mastersmith.dsl.domain.DslError;
import cherry.mastersmith.dsl.domain.DslErrorKind;
import cherry.mastersmith.dsl.domain.DslMessageKeys;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DSL の誤りの文言（{@link DslErrorMessages}）の単体テスト。
 *
 * <p>2巡目 段3（テストの見直し）で、{@code DslLifecycleTest} の中にあった2本（どちらも {@link DslErrorMessages} だけを確かめていた）を、
 * 確かめている対象に合わせてここへ移した。確かめは変えていない。
 */
class DslErrorMessagesTest {

    @Test
    @DisplayName("every U2 message key has Japanese and English texts, and the arguments are filled in")
    void everyMessageKeyHasTexts() {
        assertThat(DslMessageKeys.all())
                .allSatisfy(
                        key -> assertThat(DslErrorMessages.text(key)).as(key).isPresent());
        DslError error = new DslError(
                DslErrorKind.SEMANTIC, 3, 5, "tables.t", DslMessageKeys.SEMANTIC_UNKNOWN_COLUMN, List.of("t", "c"));
        assertThat(DslErrorMessages.message(error, DisplayLanguage.JA)).isEqualTo("テーブル「t」にカラム「c」がありません。");
        assertThat(DslErrorMessages.message(error, DisplayLanguage.EN))
                .isEqualTo("The table \"t\" has no column \"c\".");
        DslError unknown = new DslError(DslErrorKind.SEMANTIC, null, null, null, "dsl.unknown", List.of());
        assertThat(DslErrorMessages.message(unknown, DisplayLanguage.EN)).isEqualTo("The DSL contains an error.");
    }

    @Test
    @DisplayName("the line length message puts the line of the error first and the limit second")
    void lineLimitMessageUsesTheLine() {
        DslError line =
                new DslError(DslErrorKind.SIZE_LIMIT, 7, 65_537, null, DslMessageKeys.LINE_LIMIT, List.of("65536"));

        assertThat(DslErrorMessages.message(line, DisplayLanguage.JA)).isEqualTo("7 行目が1行の長さの上限（65536 文字）を超えています。");
        assertThat(DslErrorMessages.message(line, DisplayLanguage.EN))
                .isEqualTo("Line 7 exceeds the line length limit (65536 characters).");
        assertThat(DslErrorMessages.item(line, DisplayLanguage.EN).line()).isEqualTo(7);
    }
}
