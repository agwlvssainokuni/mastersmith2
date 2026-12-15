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

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.LoggerFactory;
import org.slf4j.event.KeyValuePair;

/**
 * 1つのロガーのログの出来事を捕まえるテストの補助（Spring を起動しない単体テストで使う）。
 *
 * <p>{@code try (LogEvents events = LogEvents.capture(Target.class)) { ... events.list() ... }} の形で使う。
 *
 * <p>1件の出来事のキーと値（SLF4J のキー・値 API で渡したもの）を対応表にする口も置く（{@link #keyValues(ILoggingEvent)}・
 * {@link #keyValueObjects(ILoggingEvent)}）。もとは多くのテストのクラスに同じ形で写していたもの。
 */
public final class LogEvents implements AutoCloseable {

    private final Logger logger;

    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    private LogEvents(Class<?> type) {
        this.logger = (Logger) LoggerFactory.getLogger(type);
        appender.start();
        logger.addAppender(appender);
    }

    /**
     * 指定したクラスのロガーのログを捕まえ始める。
     *
     * @param type ロガーの名前のクラス
     * @return 捕まえたログ
     */
    public static LogEvents capture(Class<?> type) {
        return new LogEvents(type);
    }

    /**
     * 捕まえたログの出来事を返す。
     *
     * @return ログの出来事
     */
    public List<ILoggingEvent> list() {
        return List.copyOf(appender.list);
    }

    /**
     * 1件の出来事のキーと値を、値を文字列（{@link String#valueOf(Object)}）にした対応表にする。キーと値が無ければ空の対応表。
     *
     * @param event ログの出来事
     * @return キーと値の対応表（同じキーが2回あれば {@link IllegalStateException}）
     */
    public static Map<String, String> keyValues(ILoggingEvent event) {
        List<KeyValuePair> pairs = event.getKeyValuePairs();
        return pairs == null
                ? Map.of()
                : pairs.stream().collect(Collectors.toMap(pair -> pair.key, pair -> String.valueOf(pair.value)));
    }

    /**
     * 1件の出来事のキーと値を、値を渡したままの型（数・真偽など）で持つ対応表にする。キーと値が無ければ空の対応表。
     *
     * @param event ログの出来事
     * @return キーと値の対応表（渡した順。同じキーが2回あれば後の値）
     */
    public static Map<String, Object> keyValueObjects(ILoggingEvent event) {
        Map<String, Object> values = new LinkedHashMap<>();
        List<KeyValuePair> pairs = event.getKeyValuePairs();
        if (pairs != null) {
            pairs.forEach(pair -> values.put(pair.key, pair.value));
        }
        return values;
    }

    @Override
    public void close() {
        logger.detachAppender(appender);
        appender.stop();
    }
}
