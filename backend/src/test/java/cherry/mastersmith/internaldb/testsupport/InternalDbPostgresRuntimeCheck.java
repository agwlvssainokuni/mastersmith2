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
package cherry.mastersmith.internaldb.testsupport;

import cherry.mastersmith.common.testsupport.ContainerRuntimeRequirement;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * 内部DB の PostgreSQL の結合テストのクラスの前に、コンテナの実行環境（Docker）に届くかを確かめる JUnit 5 の拡張（BR6.4）。判定の
 * 仕組みは {@link ContainerRuntimeRequirement} に置き、ここでは内部DB の PostgreSQL のテストの文を渡す。
 *
 * <ul>
 *   <li>届く: そのまま進む。
 *   <li>届かず、CI（環境変数 {@code CI=true}）またはシステムプロパティ {@value #REQUIRE_PROPERTY}{@code =true}: 失敗させる。
 *   <li>届かず、開発中: WARN を出し、そのクラスのテストを中断（飛ばした扱い）にする。黙って飛ばさない。この状態では統合しない。
 * </ul>
 *
 * <p>判定の口（{@link #decide}・{@link #requiresContainerRuntime}）は、2つの包む型を同じ表で確かめる
 * {@code common/testsupport/ContainerRuntimeRequirementTest}（2巡目 段3）から呼ぶため公開にしている。
 */
public class InternalDbPostgresRuntimeCheck implements BeforeAllCallback {

    /** 開発中にコンテナの実行環境が無いときの警告の文。 */
    public static final String SKIP_MESSAGE = "コンテナの実行環境が無いため内部DB の PostgreSQL のテストを飛ばした。この状態では統合しない（colima を起動してやり直す）";

    /** 飛ばさずに失敗させることを求めるシステムプロパティの名前。 */
    public static final String REQUIRE_PROPERTY = ContainerRuntimeRequirement.REQUIRE_PROPERTY;

    private static final ContainerRuntimeRequirement REQUIREMENT = new ContainerRuntimeRequirement(
            InternalDbPostgresRuntimeCheck.class,
            SKIP_MESSAGE,
            "CI ではコンテナの実行環境が必要です。内部DB の PostgreSQL のテストを飛ばさずに失敗させます");

    @Override
    public void beforeAll(ExtensionContext context) {
        REQUIREMENT.check();
    }

    /**
     * 環境変数 {@code CI} とシステムプロパティの値から、コンテナの実行環境を必ず求めるかを決める。
     *
     * @param ciEnv 環境変数 {@code CI} の値（無ければ {@code null}）
     * @param requireProperty システムプロパティ {@value #REQUIRE_PROPERTY} の値（無ければ {@code null}）
     * @return どちらかが {@code true}（大文字と小文字を問わない）なら {@code true}
     */
    public static boolean requiresContainerRuntime(String ciEnv, String requireProperty) {
        return ContainerRuntimeRequirement.requiresContainerRuntime(ciEnv, requireProperty);
    }

    /**
     * 届くかどうかと、必ず求めるかから、進む・失敗・中断を決める。
     *
     * @param dockerAvailable コンテナの実行環境に届くか
     * @param required コンテナの実行環境を必ず求めるか
     */
    public static void decide(boolean dockerAvailable, boolean required) {
        REQUIREMENT.decide(dockerAvailable, required);
    }
}
