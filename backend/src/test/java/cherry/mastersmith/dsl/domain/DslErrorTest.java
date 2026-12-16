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
 * DSL の誤り1つ（{@link DslError}）の単体テスト。利用者が書いた値（{@code path} の中の名前と埋める値）を受け取ったまま持つことを確かめる。
 *
 * <p>3巡目で、文字列化（{@code toString}）の確かめを消した。値を伏せることは {@code TraceAspect} の側で一律に行う形に変えたため。
 */
class DslErrorTest {

    @Test
    @DisplayName("the error keeps the path and the arguments as given")
    void keepsUserValues() {
        DslError error = new DslError(
                DslErrorKind.DUPLICATE_KEY,
                24,
                1,
                "schemas.MARKER_PATH",
                DslMessageKeys.DUPLICATE_KEY,
                List.of("MARKER_ARG_1", "MARKER_ARG_2"));

        assertThat(error.path()).isEqualTo("schemas.MARKER_PATH");
        assertThat(error.messageArgs()).containsExactly("MARKER_ARG_1", "MARKER_ARG_2");
    }
}
