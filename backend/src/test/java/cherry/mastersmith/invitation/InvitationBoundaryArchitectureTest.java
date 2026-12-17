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
package cherry.mastersmith.invitation;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 招待と登録の完了（{@code invitation}）の中のトランザクションの境界の構造の検査。
 *
 * <p>invitation が使ってよい先（user は user.service と user.domain の値の型だけ、mail は service と domain だけ）と、invitation に
 * 依存してよいのは audit（出来事と {@code LinkRejection} だけ）だけであることは、機能の間の依存の表
 * （{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class InvitationBoundaryArchitectureTest {

    private static final String INVITATION = "cherry.mastersmith.invitation..";

    private static final JavaClasses CLASSES = ArchClasses.production();

    @Test
    @DisplayName("transaction boundaries of invitation are only in invitation.service")
    void transactionsOnlyInService() {
        for (String annotation : new String[] {
            "org.springframework.transaction.annotation.Transactional", "jakarta.transaction.Transactional"
        }) {
            noClasses()
                    .that()
                    .resideInAPackage(INVITATION)
                    .should()
                    .beAnnotatedWith(annotation)
                    .check(CLASSES);
            methods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAPackage(INVITATION)
                    .should()
                    .notBeAnnotatedWith(annotation)
                    .check(CLASSES);
        }
        noClasses()
                .that()
                .resideInAPackage(INVITATION)
                .and()
                .resideOutsideOfPackage("cherry.mastersmith.invitation.service..")
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.transaction.support.TransactionTemplate")
                .check(CLASSES);
    }
}
