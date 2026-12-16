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
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Level;
import cherry.mastersmith.internaldb.testsupport.InternalDbPostgresRuntimeCheck;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import java.util.function.BiPredicate;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.TestAbortedException;

/**
 * コンテナの実行環境の確かめ（{@link ContainerRuntimeRequirement}）の単体テスト（NFR12.3・BR6.4・T9、team.md の Way of Working）。
 * 対象DB のテストの拡張（{@link ContainerRuntimeCheck}）と、内部DB の PostgreSQL のテストの拡張
 * （{@link InternalDbPostgresRuntimeCheck}）の2つの包む型を、同じ表で確かめる。
 *
 * <p>2巡目 段3（テストの見直し）で、2つの包む型を同じ4つの形で確かめていた {@code targetdb/testsupport/ContainerRuntimeCheckTest} と
 * {@code internaldb/testsupport/InternalDbPostgresRuntimeCheckTest} を、包む型を引数にしたこのクラスにまとめた。必ず求めるかの判定の
 * 入力は、2つのクラスの入力を合わせたもの（CI だけが true の行は、もとは内部DB の側だけにあった）を、どちらの包む型にも当てる。
 */
class ContainerRuntimeRequirementTest {

    /** 判定の口（{@code decide}）。 */
    @FunctionalInterface
    interface Decide {

        void decide(boolean dockerAvailable, boolean required);
    }

    /**
     * 包む型1つ。
     *
     * @param name 名前（テストの表示）
     * @param loggerType 警告を出すロガーの名前のクラス
     * @param skipMessage 開発中にコンテナの実行環境が無いときの警告の文
     * @param decide 進む・失敗・中断を決める口
     * @param requires コンテナの実行環境を必ず求めるかを決める口（環境変数 {@code CI} とシステムプロパティの値）
     */
    record Wrapper(
            String name, Class<?> loggerType, String skipMessage, Decide decide, BiPredicate<String, String> requires) {

        @Override
        public String toString() {
            return name;
        }
    }

    static Stream<Wrapper> wrappers() {
        return Stream.of(
                new Wrapper(
                        "target database",
                        ContainerRuntimeCheck.class,
                        ContainerRuntimeCheck.SKIP_MESSAGE,
                        ContainerRuntimeCheck::decide,
                        ContainerRuntimeCheck::requiresContainerRuntime),
                new Wrapper(
                        "internal database on PostgreSQL",
                        InternalDbPostgresRuntimeCheck.class,
                        InternalDbPostgresRuntimeCheck.SKIP_MESSAGE,
                        InternalDbPostgresRuntimeCheck::decide,
                        InternalDbPostgresRuntimeCheck::requiresContainerRuntime));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wrappers")
    @DisplayName("with a container runtime the tests go ahead whether or not it is required")
    void available(Wrapper wrapper) {
        assertThatCode(() -> wrapper.decide().decide(true, false)).doesNotThrowAnyException();
        assertThatCode(() -> wrapper.decide().decide(true, true)).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wrappers")
    @DisplayName("without a container runtime where it is required (CI) the tests fail instead of being skipped")
    void failsWhenRequired(Wrapper wrapper) {
        assertThatThrownBy(() -> wrapper.decide().decide(false, true)).isInstanceOf(IllegalStateException.class);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wrappers")
    @DisplayName("CI or the narrowed integration test property requires a container runtime, otherwise it is optional")
    void requiresContainerRuntime(Wrapper wrapper) {
        assertThat(wrapper.requires().test("true", null)).isTrue();
        assertThat(wrapper.requires().test(null, "true")).isTrue();
        assertThat(wrapper.requires().test("TRUE", "false")).isTrue();
        assertThat(wrapper.requires().test(null, null)).isFalse();
        assertThat(wrapper.requires().test("false", "")).isFalse();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("wrappers")
    @DisplayName("without a container runtime during development the tests are aborted with one warning")
    void abortsWithWarningLocally(Wrapper wrapper) {
        try (LogEvents events = LogEvents.capture(wrapper.loggerType())) {
            assertThatThrownBy(() -> wrapper.decide().decide(false, false))
                    .isInstanceOf(TestAbortedException.class)
                    .hasMessage(wrapper.skipMessage());

            assertThat(events.list()).singleElement().satisfies(event -> {
                assertThat(event.getLevel()).isEqualTo(Level.WARN);
                assertThat(event.getFormattedMessage()).contains("この状態では統合しない");
            });
        }
    }
}
