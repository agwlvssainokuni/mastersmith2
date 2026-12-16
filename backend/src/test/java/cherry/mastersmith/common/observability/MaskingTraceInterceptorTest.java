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
package cherry.mastersmith.common.observability;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import cherry.mastersmith.common.testsupport.LogEvents;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.aopalliance.intercept.MethodInvocation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.CustomizableTraceInterceptor;
import org.springframework.dao.CannotAcquireLockException;

/**
 * 追跡の処理が、引数と戻り値を宣言の型で一律に伏せ字にすることの単体テスト（3巡目 伏せ字）。判断の分岐（そのまま出す型・伏せる型・
 * {@code null}・{@code void}・型の名前の選び方・引数の数のずれ）をすべて通し、例外の出し方と行の排他の失敗の扱いが変わらないことも
 * 確かめる。
 */
class MaskingTraceInterceptorTest {

    private static final String ENTER = "ENTER $[targetClassShortName]#$[methodName]($[arguments])";

    private static final String EXIT = "EXIT  $[targetClassShortName]#$[methodName](): $[returnValue]";

    private static final String EXCEPTION = "EXCEPTION $[targetClassShortName]#$[methodName](): $[exception]";

    /** 伏せる値に見立てた、出力の中で見分けやすい文字。 */
    private static final String SECRET = "secret-value-5d2c@example.com";

    /** 文字列化を上書きした列挙（列挙は名前で出し、この文字列を使わない）。 */
    enum Kind {
        FIRST {
            @Override
            public String toString() {
                return "kind-to-string-must-not-appear";
            }
        }
    }

    /** 文字列化が呼ばれたら失敗する record（伏せる値の文字列化を呼ばないことの確かめ）。 */
    record Secret(String value) {

        @Override
        public String toString() {
            throw new AssertionError("toString of a masked value must not be called");
        }
    }

    /** 追跡の対象に見立てたクラス（このクラスの名前のロガーに出る）。 */
    static class Sample {

        String text(String argument) {
            return argument;
        }

        long primitives(int count, boolean flag, char letter, double ratio) {
            return 7L;
        }

        Integer wrappers(Long id, Boolean yes, Character mark, Integer number) {
            return number;
        }

        Kind kinds(Kind kind, Object kindAsObject) {
            return kind;
        }

        Secret records(Secret value) {
            return value;
        }

        Optional<String> containers(List<String> list, Map<String, String> map, Optional<String> optional) {
            return optional;
        }

        void objects(Object number, Object nothing, String[] array, Runnable anonymous) {
            // 何もしない（戻り値の void の確かめ）
        }

        String nothing(String argument) {
            return null;
        }
    }

    private final Logger sampleLogger = (Logger) LoggerFactory.getLogger(Sample.class);

    private Level originalLevel;

    @BeforeEach
    void enableTrace() {
        originalLevel = sampleLogger.getLevel();
        sampleLogger.setLevel(Level.TRACE);
    }

    @AfterEach
    void restoreLevel() {
        sampleLogger.setLevel(originalLevel);
    }

    private static CustomizableTraceInterceptor interceptor(boolean logExceptionStackTrace) {
        return TraceAspect.createInterceptor(
                new TraceProperties(true, true, logExceptionStackTrace, ENTER, EXIT, EXCEPTION));
    }

    private static Method method(String name) {
        for (Method method : Sample.class.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return method;
            }
        }
        throw new IllegalArgumentException(name);
    }

    private static MethodInvocation invocation(String methodName, Object result, Throwable thrown, Object... arguments)
            throws Throwable {
        MethodInvocation invocation = mock(MethodInvocation.class);
        when(invocation.getMethod()).thenReturn(method(methodName));
        when(invocation.getThis()).thenReturn(new Sample());
        when(invocation.getArguments()).thenReturn(arguments);
        if (thrown == null) {
            when(invocation.proceed()).thenReturn(result);
        } else {
            when(invocation.proceed()).thenThrow(thrown);
        }
        return invocation;
    }

    private static List<String> messages(List<ILoggingEvent> events) {
        return events.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    private static List<ILoggingEvent> run(MethodInvocation invocation, Object expected) throws Throwable {
        try (LogEvents events = LogEvents.capture(Sample.class)) {
            assertThat(interceptor(true).invoke(invocation)).isSameAs(expected);
            return events.list();
        }
    }

    @Test
    @DisplayName("the trace aspect builds the masking interceptor on top of the lock-failure-safe one")
    void traceAspectUsesTheMaskingInterceptor() {
        assertThat(interceptor(true))
                .isInstanceOf(MaskingTraceInterceptor.class)
                .isInstanceOf(LockFailureSafeTraceInterceptor.class);
    }

    @Nested
    @DisplayName("values kept as they are")
    class KeptValues {

        @Test
        @DisplayName("primitives and their results are written as they are")
        void primitives() throws Throwable {
            List<ILoggingEvent> logged = run(invocation("primitives", 7L, null, 3, true, 'x', 1.5), 7L);

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#primitives(3,true,x,1.5)",
                            "EXIT  MaskingTraceInterceptorTest.Sample#primitives(): 7");
            assertThat(logged).allSatisfy(event -> assertThat(event.getLevel()).isEqualTo(Level.TRACE));
        }

        @Test
        @DisplayName("wrapper types are written as they are")
        void wrappers() throws Throwable {
            Integer result = 42;

            List<ILoggingEvent> logged = run(invocation("wrappers", result, null, 9L, Boolean.FALSE, 'y', 5), result);

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#wrappers(9,false,y,5)",
                            "EXIT  MaskingTraceInterceptorTest.Sample#wrappers(): 42");
        }

        @Test
        @DisplayName("a declared enum is written by its name and never by its own toString")
        void enums() throws Throwable {
            List<ILoggingEvent> logged = run(invocation("kinds", Kind.FIRST, null, Kind.FIRST, Kind.FIRST), Kind.FIRST);

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#kinds(FIRST,Object[***])",
                            "EXIT  MaskingTraceInterceptorTest.Sample#kinds(): FIRST");
        }

        @Test
        @DisplayName("null arguments and a null result are written as null, and a void result as void")
        void nullAndVoid() throws Throwable {
            List<ILoggingEvent> nothing = run(invocation("nothing", null, null, (Object) null), null);
            List<ILoggingEvent> objects = run(invocation("objects", null, null, null, null, null, null), null);

            assertThat(messages(nothing))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#nothing(null)",
                            "EXIT  MaskingTraceInterceptorTest.Sample#nothing(): null");
            assertThat(messages(objects))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#objects(null,null,null,null)",
                            "EXIT  MaskingTraceInterceptorTest.Sample#objects(): void");
        }
    }

    @Nested
    @DisplayName("masked values")
    class MaskedValues {

        @Test
        @DisplayName("a string argument and result are written as String[***]")
        void strings() throws Throwable {
            List<ILoggingEvent> logged = run(invocation("text", SECRET, null, SECRET), SECRET);

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#text(String[***])",
                            "EXIT  MaskingTraceInterceptorTest.Sample#text(): String[***]");
        }

        @Test
        @DisplayName("a record is written by its type name without calling its toString")
        void records() throws Throwable {
            Secret secret = new Secret(SECRET);

            List<ILoggingEvent> logged = run(invocation("records", secret, null, secret), secret);

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#records(Secret[***])",
                            "EXIT  MaskingTraceInterceptorTest.Sample#records(): Secret[***]");
        }

        @Test
        @DisplayName("a list, a map and an optional are written by the type name of the value")
        void containers() throws Throwable {
            List<String> list = new ArrayList<>(List.of(SECRET));
            Map<String, String> map = new HashMap<>(Map.of("email", SECRET));
            Optional<String> optional = Optional.of(SECRET);

            List<ILoggingEvent> logged = run(invocation("containers", optional, null, list, map, optional), optional);

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#containers(ArrayList[***],HashMap[***],Optional[***])",
                            "EXIT  MaskingTraceInterceptorTest.Sample#containers(): Optional[***]");
        }

        @Test
        @DisplayName("an Object holding an Integer, an array and an anonymous class are masked as well")
        void objects() throws Throwable {
            Runnable anonymous = new Runnable() {
                @Override
                public void run() {
                    // 何もしない（無名のクラスの型の名前の確かめ）
                }
            };

            List<ILoggingEvent> logged =
                    run(invocation("objects", null, null, 12345, null, new String[] {SECRET}, anonymous), null);

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#objects(Integer[***],null,String[][***],Runnable[***])",
                            "EXIT  MaskingTraceInterceptorTest.Sample#objects(): void");
            assertThat(messages(logged)).noneMatch(message -> message.contains("12345"));
        }

        @Test
        @DisplayName("an argument beyond the declared parameters is masked as an Object")
        void extraArgument() throws Throwable {
            List<ILoggingEvent> logged = run(invocation("text", SECRET, null, SECRET, 777), SECRET);

            assertThat(messages(logged).getFirst())
                    .isEqualTo("ENTER MaskingTraceInterceptorTest.Sample#text(String[***],Integer[***])");
        }

        @Test
        @DisplayName("render masks by the declared type and keeps null")
        void render() {
            assertThat(MaskingTraceInterceptor.render(String.class, null)).isEqualTo("null");
            assertThat(MaskingTraceInterceptor.render(Object.class, 5)).isEqualTo("Integer[***]");
            assertThat(MaskingTraceInterceptor.render(int.class, 5)).isEqualTo("5");
            // 本体を持つ列挙の定数は無名のクラスのため、宣言の型の名前になる
            assertThat(MaskingTraceInterceptor.render(Object.class, Kind.FIRST)).isEqualTo("Object[***]");
            assertThat(MaskingTraceInterceptor.render(Enum.class, Kind.FIRST)).isEqualTo("FIRST");
        }
    }

    @Nested
    @DisplayName("exceptions")
    class Exceptions {

        @Test
        @DisplayName("other exceptions keep the exception text and the stack trace, while the arguments are masked")
        void otherExceptionsUnchanged() throws Throwable {
            IllegalStateException other = new IllegalStateException("other-message");
            MethodInvocation invocation = invocation("text", null, other, SECRET);

            List<ILoggingEvent> logged;
            try (LogEvents events = LogEvents.capture(Sample.class)) {
                assertThatThrownBy(() -> interceptor(true).invoke(invocation)).isSameAs(other);
                logged = events.list();
            }

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#text(String[***])",
                            "EXCEPTION MaskingTraceInterceptorTest.Sample#text(): java.lang.IllegalStateException: other-message");
            assertThat(logged.get(1).getThrowableProxy()).isNotNull();
            assertThat(logged.get(1).getThrowableProxy().getClassName())
                    .isEqualTo(IllegalStateException.class.getName());
        }

        @Test
        @DisplayName("a lock failure chain is still traced with only the class name and no stack trace")
        void lockFailureUnchanged() throws Throwable {
            CannotAcquireLockException lockFailure = new CannotAcquireLockException(
                    "could not obtain lock " + SECRET,
                    new RuntimeException(SECRET, new SQLException(SECRET, "HYT00", 50200)));
            MethodInvocation invocation = invocation("text", null, lockFailure, SECRET);

            List<ILoggingEvent> logged;
            try (LogEvents events = LogEvents.capture(Sample.class)) {
                assertThatThrownBy(() -> interceptor(true).invoke(invocation)).isSameAs(lockFailure);
                logged = events.list();
            }

            assertThat(messages(logged))
                    .containsExactly(
                            "ENTER MaskingTraceInterceptorTest.Sample#text(String[***])",
                            "EXCEPTION MaskingTraceInterceptorTest.Sample#text(): "
                                    + CannotAcquireLockException.class.getName());
            assertThat(logged.get(1).getThrowableProxy()).isNull();
            assertThat(messages(logged)).noneMatch(message -> message.contains(SECRET));
        }
    }
}
