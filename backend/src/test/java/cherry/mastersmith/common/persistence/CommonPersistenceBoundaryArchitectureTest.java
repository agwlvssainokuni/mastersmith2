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
package cherry.mastersmith.common.persistence;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@code common.persistence}（共通の「あれば更新・無ければ挿入」の手順と排他の失敗の判定）の中の構造の検査。
 *
 * <p>部品は {@code TraceAspect} の対象の層（{@code web}・{@code service}・{@code domain}・{@code repository}）の外に置き、Spring の
 * Bean にしない（持ち主がコンストラクターで作って持つ）。手順の部品が機能のパッケージ（{@code role}・{@code dslmanage}・{@code user}
 * など）と config に依存せず、呼ぶ側の機能が {@code common} に依存する向きだけを保つことは、機能の間の依存の表
 * （{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class CommonPersistenceBoundaryArchitectureTest {

    private static final String PERSISTENCE = "cherry.mastersmith.common.persistence..";

    private static final JavaClasses CLASSES = ArchClasses.production();

    @Test
    @DisplayName("common.persistence stays outside the traced layers web, service, domain and repository")
    void staysOutsideTheTracedLayers() {
        noClasses()
                .that()
                .resideInAPackage(PERSISTENCE)
                .should()
                .resideInAnyPackage("..web..", "..service..", "..domain..", "..repository..")
                .check(CLASSES);
    }

    @Test
    @DisplayName("the upsert executor is not a Spring bean and its owners create it themselves")
    void executorIsNotABean() {
        classes()
                .that()
                .haveSimpleName("KeyedUpsertExecutor")
                .should()
                .notBeAnnotatedWith(org.springframework.stereotype.Component.class)
                .andShould()
                .notBeAnnotatedWith(org.springframework.stereotype.Service.class)
                .andShould()
                .notBeAnnotatedWith(org.springframework.stereotype.Repository.class)
                .andShould()
                .notBeAnnotatedWith(org.springframework.context.annotation.Configuration.class)
                .check(CLASSES);
    }

    @Test
    @DisplayName(
            "the custom fragment of the user repository stays in the repository layer and never reaches web or service")
    void userRepositoryFragmentStaysInTheRepositoryLayer() {
        assertThat(CLASSES.stream()
                        .filter(javaClass -> javaClass.getPackageName().equals("cherry.mastersmith.user.repository"))
                        .map(JavaClass::getSimpleName))
                .as("規則が対象のクラスを見分けている")
                .contains("UserRepositoryImpl", "UserRepositoryCustom");
        noClasses()
                .that()
                .haveSimpleNameStartingWith("UserRepositoryImpl")
                .or()
                .haveSimpleName("UserRepositoryCustom")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("cherry.mastersmith..web..", "cherry.mastersmith..service..")
                .check(CLASSES);
    }
}
