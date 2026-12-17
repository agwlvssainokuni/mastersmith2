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
package cherry.mastersmith.dslmanage;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * DSL の管理（{@code dslmanage}）の中のトランザクションの境界の構造の検査。
 *
 * <p>dslmanage の web が repository を使わない規則は、全体の {@code ArchitectureTest#webDoesNotUseRepository}（{@code ..web..} から
 * {@code ..repository..} への依存の禁止）に含まれるため、このクラスには置かない。dslmanage が使ってよい先と、common・config が
 * dsl・dslmanage を知らないこと（共通の要求の大きさの上限は DSL の管理を知らない）は、機能の間の依存の表
 * （{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DslManageBoundaryArchitectureTest {

    // 読み込みは JVM で1回だけ（ArchClasses）。ほかの構造の検査と同じ結果を使う。
    private final JavaClasses classes = ArchClasses.production();

    private static final String[] TRANSACTIONAL = {
        "org.springframework.transaction.annotation.Transactional", "jakarta.transaction.Transactional"
    };

    @Test
    @DisplayName("inside dslmanage, transaction boundaries live in dslmanage.service only")
    void transactionsOnlyInService() {
        for (String annotation : TRANSACTIONAL) {
            noMethods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAPackage("cherry.mastersmith.dslmanage..")
                    .and()
                    .areDeclaredInClassesThat()
                    .resideOutsideOfPackage("cherry.mastersmith.dslmanage.service..")
                    .should()
                    .beAnnotatedWith(annotation)
                    .check(classes);
            noClasses()
                    .that()
                    .resideInAPackage("cherry.mastersmith.dslmanage..")
                    .and()
                    .resideOutsideOfPackage("cherry.mastersmith.dslmanage.service..")
                    .should()
                    .beAnnotatedWith(annotation)
                    .check(classes);
        }
    }
}
