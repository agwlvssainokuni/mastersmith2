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
package cherry.mastersmith.internaldb;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import cherry.mastersmith.internaldb.testsupport.InternalDbPostgresIT;
import cherry.mastersmith.internaldb.testsupport.InternalDbPostgresRuntimeCheck;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * 内部DB の起動の入口の部品（{@code internaldb.platform}）と、内部DB を PostgreSQL にした結合テストの注釈の構造の検査。
 *
 * <p>{@code internaldb.platform} がアプリの外で依存してよいのは JDK・Spring・Flyway・Hikari・SLF4J だけ。アプリの中で
 * {@code internaldb} の外に依存せず、依存もされない（Spring が自動で組み立てる）ことは、機能の間の依存の表
 * （{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class InternalDbBoundaryArchitectureTest {

    private static final String PLATFORM = "cherry.mastersmith.internaldb.platform..";

    // 読み込みは JVM で1回だけ（ArchClasses）。ほかの構造の検査と同じ結果を使う。
    private final JavaClasses classes = ArchClasses.production();

    @Test
    @DisplayName(
            "outside the application, internaldb.platform depends only on the JDK, Spring, Flyway, Hikari and SLF4J")
    void platformDependsOnlyOnAllowedLibraries() {
        classes()
                .that()
                .resideInAPackage(PLATFORM)
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "java..",
                        "javax..",
                        "org.springframework..",
                        "org.flywaydb..",
                        "com.zaxxer.hikari..",
                        "org.slf4j..",
                        "cherry.mastersmith..")
                .check(classes);
    }

    @Test
    @DisplayName("the PostgreSQL IT annotation registers OutputCaptureExtension before the runtime check")
    void postgresItAnnotationRegistersOutputCaptureFirst() {
        JavaClass annotation = ArchClasses.tests().get(InternalDbPostgresIT.class);

        List<String> order = new ArrayList<>();
        annotation
                .tryGetAnnotationOfType("org.junit.jupiter.api.extension.ExtendWith")
                .ifPresent(extend -> {
                    Object value = extend.get("value").orElseThrow();
                    for (Object each : (Object[]) value) {
                        order.add(((JavaClass) each).getName());
                    }
                });

        assertThat(order)
                .containsExactly(
                        OutputCaptureExtension.class.getName(), InternalDbPostgresRuntimeCheck.class.getName());
    }

    @Test
    @DisplayName("no test class registers the PostgreSQL runtime check directly (only through the annotation)")
    void runtimeCheckIsRegisteredOnlyThroughTheAnnotation() {
        JavaClasses testClasses = ArchClasses.tests();

        List<String> direct = new ArrayList<>();
        for (JavaClass javaClass : testClasses) {
            if (javaClass.getName().equals(InternalDbPostgresIT.class.getName())) {
                continue;
            }
            javaClass
                    .tryGetAnnotationOfType("org.junit.jupiter.api.extension.ExtendWith")
                    .ifPresent(extend -> {
                        for (Object each : (Object[]) extend.get("value").orElseThrow()) {
                            if (((JavaClass) each).getName().equals(InternalDbPostgresRuntimeCheck.class.getName())) {
                                direct.add(javaClass.getName());
                            }
                        }
                    });
        }

        assertThat(direct).isEmpty();
    }
}
