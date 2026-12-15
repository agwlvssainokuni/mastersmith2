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

import io.opentelemetry.context.Context;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.ReadWriteSpan;
import io.opentelemetry.sdk.trace.ReadableSpan;
import io.opentelemetry.sdk.trace.SpanProcessor;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 終わったスパンの名前と属性をすべて集めるテストだけの設定（外へ送る直前と同じ属性。トレースへの露出を確かめる結合テストが、アプリの
 * 起動の部品として足す）。集めたものは JVM の中で1つのため、確かめる要求を送る前に {@link #clear()} を呼ぶ。
 *
 * <p>段4（テストの見直し）で、業務データのトレースへの露出の4つのクラスが持っていた写し（{@code businessdata/testsupport} にまとめて
 * いたもの）と、{@code NavigationQueryExposureIT} の中の写しを、ここの1つにした。
 */
@TestConfiguration(proxyBeanMethods = false)
public class SpanCollector {

    private static final List<String> ATTRIBUTES = new CopyOnWriteArrayList<>();

    private static final List<String> NAMES = new CopyOnWriteArrayList<>();

    /** 集めたものを消す。 */
    public static void clear() {
        ATTRIBUTES.clear();
        NAMES.clear();
    }

    /**
     * 集めた属性（{@code キー=値}）を返す。
     *
     * @return 属性の写し
     */
    public static List<String> attributes() {
        return List.copyOf(ATTRIBUTES);
    }

    /**
     * 集めたスパンの名前を返す。
     *
     * @return 名前の写し
     */
    public static List<String> names() {
        return List.copyOf(NAMES);
    }

    /**
     * 終わったスパンを集める部品。
     *
     * @return 部品
     */
    @Bean
    SpanProcessor collectingSpanProcessor() {
        return new SpanProcessor() {
            @Override
            public void onStart(Context parentContext, ReadWriteSpan span) {
                // 始まりでは集めない。
            }

            @Override
            public boolean isStartRequired() {
                return false;
            }

            @Override
            public void onEnd(ReadableSpan span) {
                NAMES.add(span.getName());
                span.toSpanData().getAttributes().forEach((key, value) -> ATTRIBUTES.add(key.getKey() + "=" + value));
            }

            @Override
            public boolean isEndRequired() {
                return true;
            }

            @Override
            public CompletableResultCode shutdown() {
                return CompletableResultCode.ofSuccess();
            }
        };
    }
}
