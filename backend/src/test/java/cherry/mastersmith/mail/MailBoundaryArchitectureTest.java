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
package cherry.mastersmith.mail;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * メールの描画と送信（{@code mail}）の中の構造の検査（下位のパッケージ、トランザクション、外部の部品の置き場）。
 *
 * <p>mail がほかの機能・config・どの機能の web と repository の層にも依存しないこと（common は使ってよい）と、mail の外から使って
 * よいのは service と domain だけであることは、機能の間の依存の表（{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class MailBoundaryArchitectureTest {

    private static final String MAIL = "cherry.mastersmith.mail..";

    private static final JavaClasses CLASSES = ArchClasses.production();

    @Test
    @DisplayName("mail has only the service, domain, config, template and transport sub-packages")
    void onlyKnownSubPackages() {
        classes()
                .that()
                .resideInAPackage(MAIL)
                .should()
                .resideInAnyPackage(
                        "cherry.mastersmith.mail",
                        "cherry.mastersmith.mail.service",
                        "cherry.mastersmith.mail.domain",
                        "cherry.mastersmith.mail.config",
                        "cherry.mastersmith.mail.template",
                        "cherry.mastersmith.mail.transport")
                .as("mail は API と内部DB を持たないため web 層・repository 層を持たない")
                .check(CLASSES);
    }

    @Test
    @DisplayName("mail never uses transactions")
    void noTransactions() {
        for (String annotation : new String[] {
            "org.springframework.transaction.annotation.Transactional", "jakarta.transaction.Transactional"
        }) {
            noClasses()
                    .that()
                    .resideInAPackage(MAIL)
                    .should()
                    .beAnnotatedWith(annotation)
                    .check(CLASSES);
            methods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAPackage(MAIL)
                    .should()
                    .notBeAnnotatedWith(annotation)
                    .check(CLASSES);
        }
        noClasses()
                .that()
                .resideInAPackage(MAIL)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework.transaction..", "jakarta.transaction..", "jakarta.persistence..")
                .check(CLASSES);
    }

    @Test
    @DisplayName("the Mustache engine is used only in template, and the mail components only in transport and config")
    void externalComponentsStayInPlace() {
        // 規則が依存を見分けていることの確かめ（それぞれの部品は実際に使っている）。
        assertThat(CLASSES.stream()
                        .filter(javaClass -> javaClass.getPackageName().equals("cherry.mastersmith.mail.template"))
                        .flatMap(javaClass -> javaClass.getDirectDependenciesFromSelf().stream())
                        .anyMatch(dependency ->
                                dependency.getTargetClass().getPackageName().equals("cherry.mustache")))
                .isTrue();
        noClasses()
                .that()
                .resideInAPackage(MAIL)
                .and()
                .resideOutsideOfPackage("cherry.mastersmith.mail.template..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("cherry.mustache..")
                .check(CLASSES);
        noClasses()
                .that()
                .resideInAPackage(MAIL)
                .and()
                .resideOutsideOfPackages("cherry.mastersmith.mail.transport..", "cherry.mastersmith.mail.config..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("jakarta.mail..", "org.springframework.mail..")
                .check(CLASSES);
    }
}
