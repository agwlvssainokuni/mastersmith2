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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DSL の誤り1つ（{@link DslError}）の文字列化の単体テスト（Intent 261015-deps-ui-carryover の FR3.1）。利用者が書いた値（{@code path}
 * の中の名前と埋める値）が出ず、種類・位置・文言の鍵・埋める値の件数が出ることを確かめる。
 *
 * <p>2巡目 段3（テストの見直し）で、位置と埋める値の無い誤りの文字列（null と 0 をつなぐだけ）と、読み込みの結果
 * {@code DslReadResult.Invalid}（{@code toString} を上書きしない record）の文字列の確かめを消した。どちらも Java の文字列の連結と record
 * の既定の文字列化だけを見ていた。
 */
class DslErrorTest {

    @Test
    @DisplayName(
            "toString prints the kind, position, message key and the number of arguments but no user-written value")
    void toStringHidesUserValues() {
        DslError error = new DslError(
                DslErrorKind.DUPLICATE_KEY,
                24,
                1,
                "schemas.MARKER_PATH",
                DslMessageKeys.DUPLICATE_KEY,
                List.of("MARKER_ARG_1", "MARKER_ARG_2"));

        assertThat(error.toString())
                .isEqualTo("DslError[kind=DUPLICATE_KEY, line=24, column=1, messageKey=dsl.key.duplicate,"
                        + " messageArgs=2 items]")
                .doesNotContain("MARKER_PATH", "MARKER_ARG_1", "MARKER_ARG_2");
        assertThat(error.path()).isEqualTo("schemas.MARKER_PATH");
        assertThat(error.messageArgs()).containsExactly("MARKER_ARG_1", "MARKER_ARG_2");
    }
}
