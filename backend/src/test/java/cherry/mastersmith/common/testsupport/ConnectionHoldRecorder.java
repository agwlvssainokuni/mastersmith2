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
package cherry.mastersmith.common.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 内部DB の接続を、スレッドごとに同時に何本借りているかの最大を記録するテストの補助（{@code scalability-design.md} 2.2、計画の
 * D-9。使うのは {@code GroupAdminApiIT}・{@code GroupNameConflictIT}・{@code GroupConcurrencyIT}・{@code RoleAuditIT}・
 * {@code RoleBusyApiIT}・{@code RoleTransferApiIT}。2巡目 段3で、もとの {@code GroupConnectionUsageIT}・
 * {@code RoleConnectionUsageIT} の確かめを、同じ入力のテストへ移した）。本番のコードは変えず、テストだけで接続を貸す部品
 * （{@link DataSource}）を包む（包みの仕組みは {@link ConnectionTrackingDataSource}）。
 *
 * <p>要求は1つのスレッドで処理され、確定の後の監査の記録も同じスレッドで2本目を借りるため、スレッドごとの最大が「1つの要求が同時に
 * 持つ接続の数」になる。{@code appearance/testsupport/ConnectionAcquireCounter} は借りた回数だけで、同時の本数を数えないため足した。
 *
 * <p>段4（テストの見直し）で、group の {@code testsupport} から、group と role の両方が使うこの置き場へ移し、包みの仕組みを
 * {@link ConnectionTrackingDataSource} に寄せ、2つのクラスに写していた「要求を1つ送って最大を返す」補助（{@link #held}）を足した。
 */
public final class ConnectionHoldRecorder {

    private final Map<Long, int[]> perThread = new ConcurrentHashMap<>();

    /** 記録を消す。 */
    public void reset() {
        perThread.clear();
    }

    /**
     * どのスレッドについても、同時に借りていた本数の最大を返す。
     *
     * @return 最大の本数（借りていなければ 0）
     */
    public int maxHeldByOneThread() {
        return perThread.values().stream().mapToInt(counts -> counts[1]).max().orElse(0);
    }

    /**
     * 記録を消してから要求を1つ送り、状態コードを確かめて、その間にどのスレッドも同時に持った接続の数の最大を返す。
     *
     * @param call 要求を送る処理
     * @param expectedStatus 期待する状態コード
     * @return 最大の本数
     */
    public int held(Supplier<HttpResponse<String>> call, int expectedStatus) {
        reset();
        HttpResponse<String> response = call.get();
        assertThat(response.statusCode()).as(response.body()).isEqualTo(expectedStatus);
        return maxHeldByOneThread();
    }

    private Runnable acquired() {
        long threadId = Thread.currentThread().threadId();
        int[] counts = perThread.computeIfAbsent(threadId, id -> new int[2]);
        synchronized (counts) {
            counts[0]++;
            counts[1] = Math.max(counts[1], counts[0]);
        }
        return () -> released(threadId);
    }

    private void released(long threadId) {
        int[] counts = perThread.get(threadId);
        if (counts != null) {
            synchronized (counts) {
                counts[0]--;
            }
        }
    }

    /** 接続を貸す部品を包む。 */
    private final class RecordingDataSource extends ConnectionTrackingDataSource {

        RecordingDataSource(DataSource target) {
            super(target);
        }

        @Override
        protected Runnable borrowed() {
            return acquired();
        }
    }

    /** テストで接続を貸す部品を包む設定。 */
    @TestConfiguration(proxyBeanMethods = false)
    public static class Config {

        /**
         * 記録の部品。
         *
         * @return 記録の部品
         */
        @Bean
        public static ConnectionHoldRecorder connectionHoldRecorder() {
            return new ConnectionHoldRecorder();
        }

        /**
         * 内部DB の接続を貸す部品を包む。
         *
         * @param recorder 記録の部品
         * @return 包む処理
         */
        @Bean
        public static BeanPostProcessor connectionHoldWrapper(ConnectionHoldRecorder recorder) {
            return new BeanPostProcessor() {
                @Override
                public Object postProcessAfterInitialization(Object bean, String beanName) {
                    if (bean instanceof DataSource dataSource && "dataSource".equals(beanName)) {
                        return recorder.new RecordingDataSource(dataSource);
                    }
                    return bean;
                }
            };
        }
    }
}
