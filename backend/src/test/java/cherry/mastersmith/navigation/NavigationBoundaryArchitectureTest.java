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
package cherry.mastersmith.navigation;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaModifier;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@code navigation}（業務のメニュー）の中の構造の検査。
 *
 * <ul>
 *   <li>{@link cherry.mastersmith.navigation.service.NavigationBarrier} の本番の実装は {@code NoOpNavigationBarrier} だけ
 *   <li>{@code NavigationService} の公開の操作は、auth と user の型を引数に取らない（主体は web で利用者 ID にして渡す）
 *   <li>repository の層を持たず、DB の部品（{@code EntityManager}・{@code JdbcTemplate}）に依存しない（読み取りだけ）
 * </ul>
 *
 * <p>navigation がアプリの中で使ってよい先（dsl と role の service・domain、auth.domain は web だけ、common）と、どの機能も
 * navigation に依存しないことは、機能の間の依存の表（{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class NavigationBoundaryArchitectureTest {

    private static final String NAVIGATION = "cherry.mastersmith.navigation..";

    private static final String BARRIER = "cherry.mastersmith.navigation.service.NavigationBarrier";

    private static final JavaClasses CLASSES = ArchClasses.production();

    @Test
    @DisplayName("the only production implementation of NavigationBarrier is NoOpNavigationBarrier")
    void onlyNoOpBarrier() {
        List<String> implementations = CLASSES.stream()
                .filter(javaClass -> !javaClass.isInterface())
                .filter(javaClass -> javaClass.isAssignableTo(BARRIER))
                .map(JavaClass::getName)
                .toList();

        assertThat(implementations).containsExactly("cherry.mastersmith.navigation.service.NoOpNavigationBarrier");
    }

    @Test
    @DisplayName("the public methods of NavigationService take no auth or user types")
    void serviceTakesNoSubjectTypes() {
        assertThat(CLASSES.get("cherry.mastersmith.navigation.service.NavigationService")
                        .getMethods())
                .filteredOn(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                .allSatisfy(method -> assertThat(method.getRawParameterTypes())
                        .noneMatch(type -> type.getPackageName().startsWith("cherry.mastersmith.auth")
                                || type.getPackageName().startsWith("cherry.mastersmith.user")));
    }

    @Test
    @DisplayName("navigation has no repository layer and uses no database part directly")
    void noRepositoryLayer() {
        assertThat(CLASSES.stream()
                        .filter(javaClass -> javaClass.getPackageName().startsWith("cherry.mastersmith.navigation"))
                        .map(JavaClass::getPackageName)
                        .distinct())
                .as("navigation は domain・service・web の3つの層だけを持つ")
                .containsExactlyInAnyOrder(
                        "cherry.mastersmith.navigation.domain",
                        "cherry.mastersmith.navigation.service",
                        "cherry.mastersmith.navigation.web");
        noClasses()
                .that()
                .resideInAPackage(NAVIGATION)
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("jakarta.persistence.EntityManager")
                .orShould()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.jdbc.core.JdbcTemplate")
                .orShould()
                .beAnnotatedWith("org.springframework.stereotype.Repository")
                .orShould()
                .beAnnotatedWith("org.springframework.transaction.annotation.Transactional")
                .check(CLASSES);
        classes()
                .that()
                .resideInAPackage("cherry.mastersmith.navigation.web..")
                .and()
                .haveSimpleNameEndingWith("Controller")
                .should()
                .beAnnotatedWith("cherry.mastersmith.common.security.ApiAccess")
                .check(CLASSES);
    }
}
