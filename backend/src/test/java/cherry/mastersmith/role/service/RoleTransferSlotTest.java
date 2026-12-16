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
package cherry.mastersmith.role.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.LogEvents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 確かめと適用の入口（{@code reliability-design.md} 2.6、計画の D-20、NFR 設計の読み直しの R-12）の単体テスト。 */
class RoleTransferSlotTest {

    @Test
    @DisplayName("a successful take writes no log")
    void noLogOnSuccess() {
        try (LogEvents logs = LogEvents.capture(RoleTransferSlot.class)) {
            new RoleTransferSlot().tryAcquire();

            assertThat(logs.list()).isEmpty();
        }
    }
}
