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
package cherry.mastersmith.config;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import cherry.mastersmith.common.testsupport.TestSecurityExtensions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * U2・U3 が決まりを足す差し込み口の結合テスト（security-design 3章）。order 100 と 200 の決まりを足したアプリで確かめる。
 *
 * <p>2巡目 段1で、次の3つを消した（入れ子の組だったこのクラスの本体に、決まりを足した構成を置いた）。
 *
 * <ul>
 *   <li>同じ order の決まり・API の既定の扱いが2つあるときに起動が止まること: 判定は {@code SecurityExtensionValidator} で、
 *       {@code SecurityConfig#securityFilterChain} がそれを条件なしで呼ぶ。{@code SecurityExtensionValidatorTest#duplicateOrderFails}・
 *       {@code #twoDefaultAccessesFail} が同じ分岐を確かめる
 *   <li>U3 の API の既定の扱いで {@code /api/**} がログイン必須になること: {@code access.web.ApiDefaultAccessIT#everyOtherApiRequiresLogin}
 *       が同じ道（{@code /api/test-fixture/number}・{@code /api/no-such-api}）を {@code code} まで確かめる
 * </ul>
 */
@InternalDbSpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "mastersmith.test-fixture.error-endpoints=true",
            "mastersmith.test-fixture.security-contributors=true"
        })
class SecurityExtensionIT {

    @LocalServerPort
    int port;

    @Test
    @DisplayName("contributors are applied in ascending order so the earlier rule wins")
    void appliedInOrder() {
        HttpTestClient client = new HttpTestClient(port);

        assertThat(TestSecurityExtensions.CONTRIBUTION_ORDER).containsSubsequence(100, 200);
        assertThat(client.get("/api/test-fixture/number?value=1").statusCode()).isEqualTo(200);
        assertThat(client.get("/api/test-fixture/business").statusCode()).isEqualTo(401);
    }

    @Test
    @DisplayName("U1 public rules still come first")
    void publicRulesFirst() {
        HttpTestClient client = new HttpTestClient(port);

        assertThat(client.get("/actuator/health").statusCode()).isEqualTo(200);
        assertThat(client.get("/api/problems/not-found").statusCode()).isEqualTo(200);
    }
}
