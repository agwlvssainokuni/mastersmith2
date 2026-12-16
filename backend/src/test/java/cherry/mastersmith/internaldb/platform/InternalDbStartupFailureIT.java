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
package cherry.mastersmith.internaldb.platform;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.internaldb.testsupport.InternalDbStartupProbe;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * 内部DB の起動の失敗の結合テスト（FR1.2・FR1.3・FR3.10・NFR2.6・NFR4.4・T2・T3）。起動が止まり、ERROR がちょうど 1 件
 * （{@code Internal DB startup failed}）になる。
 *
 * <p>対応しない種類の URL と、閉じたポートの PostgreSQL の URL の場合（起動の失敗の種類・ERROR・接続先・利用者名・パスワードが出ない
 * こと）は、同じ入力を TRACE で試みる {@link InternalDbSecretLeakIT} が確かめる（2巡目 段1でまとめた）。
 */
@ExtendWith(OutputCaptureExtension.class)
class InternalDbStartupFailureIT {

    @Test
    @DisplayName("an empty URL stops the start with EMPTY_URL")
    void emptyUrlStops(CapturedOutput output) {
        Throwable failure = InternalDbStartupProbe.startExpectingFailure("--spring.datasource.url=");

        assertThat(InternalDbStartupProbe.findStartupException(failure))
                .get()
                .satisfies(e -> assertThat(e.failureKind()).isEqualTo(StartupFailureKind.EMPTY_URL));
        List<Map<String, Object>> errors = InternalDbStartupProbe.startupErrors(output);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0))
                .containsEntry("failureKind", "EMPTY_URL")
                .containsEntry("settingName", "spring.datasource.url");
    }
}
