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

import java.util.Objects;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.DockerClientFactory;

/**
 * コンテナを使うテストのクラスの前に、コンテナの実行環境（Docker）に届くかを確かめて、進む・失敗・中断を決める仕組み（NFR12.3・BR6.4、
 * team.md の Way of Working）。対象DB のテストの拡張（{@code targetdb/testsupport/ContainerRuntimeCheck}）と、内部DB の PostgreSQL の
 * テストの拡張（{@code internaldb/testsupport/InternalDbPostgresRuntimeCheck}）が、それぞれの文を渡して使う。もとは両方に、文だけが違う
 * 同じ判定を写していた。
 *
 * <ul>
 *   <li>届く: そのまま進む。
 *   <li>届かず、CI（環境変数 {@code CI=true}。GitHub Actions が設定する）またはシステムプロパティ {@value #REQUIRE_PROPERTY}{@code =true}
 *       （{@code -PitTests} のとき Gradle が渡す）: 失敗させる（飛ばさない）。
 *   <li>届かず、開発中: WARN を出し、そのクラスのテストを中断（飛ばした扱い）にする。黙って飛ばさない。この状態では統合しない。
 * </ul>
 */
public final class ContainerRuntimeRequirement {

    /** 飛ばさずに失敗させることを求めるシステムプロパティの名前（{@code -PitTests} のとき Gradle が渡す）。 */
    public static final String REQUIRE_PROPERTY = "mastersmith.requireContainerRuntime";

    private final Logger logger;

    private final String skipMessage;

    private final String requiredMessage;

    /**
     * 作る。
     *
     * @param loggerType 警告を出すロガーの名前のクラス（拡張のクラス）
     * @param skipMessage 開発中にコンテナの実行環境が無いときの警告の文（中断の理由にも使う）
     * @param requiredMessage コンテナの実行環境を必ず求めるのに無いときの失敗の文
     */
    public ContainerRuntimeRequirement(Class<?> loggerType, String skipMessage, String requiredMessage) {
        this.logger = LoggerFactory.getLogger(Objects.requireNonNull(loggerType, "loggerType"));
        this.skipMessage = Objects.requireNonNull(skipMessage, "skipMessage");
        this.requiredMessage = Objects.requireNonNull(requiredMessage, "requiredMessage");
    }

    /** 今の環境（コンテナの実行環境に届くか、環境変数 {@code CI}、システムプロパティ）から決める。 */
    public void check() {
        decide(
                DockerClientFactory.instance().isDockerAvailable(),
                requiresContainerRuntime(System.getenv("CI"), System.getProperty(REQUIRE_PROPERTY)));
    }

    /**
     * 環境変数 {@code CI} とシステムプロパティ {@value #REQUIRE_PROPERTY} の値から、コンテナの実行環境を必ず求めるかを決める。
     *
     * @param ciEnv 環境変数 {@code CI} の値（無ければ {@code null}）
     * @param requireProperty システムプロパティ {@value #REQUIRE_PROPERTY} の値（無ければ {@code null}）
     * @return どちらかが {@code true}（大文字と小文字を問わない）なら {@code true}
     */
    public static boolean requiresContainerRuntime(String ciEnv, String requireProperty) {
        return "true".equalsIgnoreCase(ciEnv) || "true".equalsIgnoreCase(requireProperty);
    }

    /**
     * 届くかどうかと、コンテナの実行環境を必ず求めるかから、進む・失敗・中断を決める。
     *
     * @param dockerAvailable コンテナの実行環境に届くか
     * @param required コンテナの実行環境を必ず求めるか
     * @throws IllegalStateException 必ず求めるのに届かないとき
     * @throws TestAbortedException 開発中に届かないとき（そのクラスのテストを飛ばした扱いにする）
     */
    public void decide(boolean dockerAvailable, boolean required) {
        if (dockerAvailable) {
            return;
        }
        if (required) {
            throw new IllegalStateException(requiredMessage);
        }
        logger.warn(skipMessage);
        System.err.println("警告: " + skipMessage);
        throw new TestAbortedException(skipMessage);
    }
}
