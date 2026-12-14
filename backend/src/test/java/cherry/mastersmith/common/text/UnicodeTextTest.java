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
package cherry.mastersmith.common.text;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UnicodeTextTest {

    @Test
    @DisplayName("strip removes Unicode White_Space at both ends only and keeps null")
    void strip() {
        assertThat(UnicodeText.strip("　 a b  ")).isEqualTo("a b");
        assertThat(UnicodeText.strip("​a​")).isEqualTo("​a​");
        assertThat(UnicodeText.strip(" \t ")).isEmpty();
        assertThat(UnicodeText.strip(null)).isNull();
    }

    @ParameterizedTest
    @ValueSource(ints = {0x09, 0x0D, 0x20, 0x85, 0xA0, 0x1680, 0x2000, 0x200A, 0x2028, 0x2029, 0x202F, 0x205F, 0x3000})
    @DisplayName("every White_Space code point is white space")
    void whiteSpace(int codePoint) {
        assertThat(UnicodeText.isWhiteSpace(codePoint)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(ints = {0x08, 0x0E, 0x41, 0x200B, 0x180E, 0xFEFF})
    @DisplayName("other code points are not white space")
    void notWhiteSpace(int codePoint) {
        assertThat(UnicodeText.isWhiteSpace(codePoint)).isFalse();
    }

    @Test
    @DisplayName("Cc, Zl and Zp are name control characters; Cf and letters are not")
    void nameControl() {
        assertThat(UnicodeText.isNameControl(0x00)).isTrue();
        assertThat(UnicodeText.isNameControl(0x7F)).isTrue();
        assertThat(UnicodeText.isNameControl(0x2028)).isTrue();
        assertThat(UnicodeText.isNameControl(0x2029)).isTrue();
        assertThat(UnicodeText.isNameControl(0x200B)).isFalse();
        assertThat(UnicodeText.isNameControl('a')).isFalse();
    }

    @Test
    @DisplayName("white space and Cf are invisible; letters are not")
    void invisible() {
        assertThat(UnicodeText.isInvisible(0x3000)).isTrue();
        assertThat(UnicodeText.isInvisible(0x200B)).isTrue();
        assertThat(UnicodeText.isInvisible('a')).isFalse();
    }
}
