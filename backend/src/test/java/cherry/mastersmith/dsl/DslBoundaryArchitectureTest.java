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
package cherry.mastersmith.dsl;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DSL の読み込み（{@code dsl}）の中の構造の検査（下位のパッケージと、YAML の読み手の使い方）。
 *
 * <p>dsl が対象DB・DSL の管理・どの機能の web と repository の層も知らないことと、dsl.parse・dsl.validate を dsl の外から使わない
 * ことは、機能の間の依存の表（{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class DslBoundaryArchitectureTest {

    private static final String DSL = "cherry.mastersmith.dsl..";

    private static final JavaClasses CLASSES = ArchClasses.production();

    private static final DescribedPredicate<JavaCall<?>> YAML_LOAD = DescribedPredicate.describe(
            "a Yaml.load method of SnakeYAML",
            call -> call.getTargetOwner().getFullName().equals("org.yaml.snakeyaml.Yaml")
                    && call.getName().startsWith("load"));

    @Test
    @DisplayName("dsl has only the domain, parse, validate and service sub-packages")
    void onlyKnownSubPackages() {
        classes()
                .that()
                .resideInAPackage(DSL)
                .should()
                .resideInAnyPackage(
                        "cherry.mastersmith.dsl",
                        "cherry.mastersmith.dsl.domain",
                        "cherry.mastersmith.dsl.parse",
                        "cherry.mastersmith.dsl.validate",
                        "cherry.mastersmith.dsl.service")
                .as("dsl は API を持たないため web 層・repository 層を持たない")
                .check(CLASSES);
    }

    @Test
    @DisplayName("dsl never uses the YAML readers of Jackson or snakeyaml-engine")
    void noOtherYamlReaders() {
        noClasses()
                .that()
                .resideInAPackage(DSL)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "tools.jackson.dataformat.yaml..",
                        "com.fasterxml.jackson.dataformat.yaml..",
                        "org.snakeyaml.engine..")
                .check(CLASSES);
    }

    @Test
    @DisplayName("dsl never uses the object construction of SnakeYAML, only the node tree")
    void noObjectConstruction() {
        // 規則が SnakeYAML の使い方を見分けていることの確かめ（節の木を作る部品は使っている）。
        assertThat(CLASSES.stream()
                        .filter(javaClass -> javaClass.getPackageName().startsWith("cherry.mastersmith.dsl"))
                        .flatMap(javaClass -> javaClass.getDirectDependenciesFromSelf().stream())
                        .anyMatch(dependency -> dependency
                                .getTargetClass()
                                .getFullName()
                                .equals("org.yaml.snakeyaml.composer.Composer")))
                .isTrue();
        noClasses()
                .that()
                .resideInAPackage(DSL)
                .should()
                .dependOnClassesThat()
                .resideInAPackage("org.yaml.snakeyaml.constructor..")
                .check(CLASSES);
        noClasses()
                .that()
                .resideInAPackage(DSL)
                .should()
                .callMethodWhere(YAML_LOAD)
                .check(CLASSES);
    }
}
