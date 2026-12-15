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

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** 部分一致のエスケープ（BR4.3）の単体テスト。 */
class ContainsPatternTest {

    static Stream<Arguments> escapes() {
        // 名前, 値, 部分一致の形
        return Stream.of(
                Arguments.of("percent signs are escaped with an exclamation mark", "50%", "%50!%%"),
                Arguments.of("underscores are escaped with an exclamation mark", "a_b", "%a!_b%"),
                Arguments.of("the escape character itself is doubled first", "!%", "%!!!%%"),
                Arguments.of("backslashes, quotes and semicolons stay as they are", "\\'\";--", "%\\'\";--%"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("escapes")
    @DisplayName("wildcards and the escape character are escaped and other characters stay as they are")
    void escapes(String name, String value, String pattern) {
        assertThat(ContainsPattern.of(value)).isEqualTo(pattern);
    }

    @Test
    @DisplayName("an empty value matches everything and null is rejected")
    void emptyAndNull() {
        assertThat(ContainsPattern.of("")).isEqualTo("%%");
        assertThatThrownBy(() -> ContainsPattern.of(null)).isInstanceOf(NullPointerException.class);
    }
}
