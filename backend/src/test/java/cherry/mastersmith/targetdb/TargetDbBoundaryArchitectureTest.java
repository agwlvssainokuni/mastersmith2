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
package cherry.mastersmith.targetdb;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClasses;
import java.sql.Statement;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 対象DB の読み取り（{@code targetdb}）の中の構造の検査（下位のパッケージ、書き込みと DDL、トランザクション）。
 *
 * <p>targetdb が DSL・DSL の管理・どの機能の web の層も知らないことと、targetdb.config・targetdb.repository を targetdb の外から
 * 使わないことは、機能の間の依存の表（{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class TargetDbBoundaryArchitectureTest {

    private static final String TARGETDB = "cherry.mastersmith.targetdb..";

    private static final JavaClasses CLASSES = ArchClasses.production();

    /** 書き込み・DDL を発行する JDBC と Spring の JDBC の操作の名前。 */
    private static final Set<String> UPDATE_METHODS = Set.of(
            "execute",
            "executeUpdate",
            "executeLargeUpdate",
            "addBatch",
            "executeBatch",
            "executeLargeBatch",
            "update",
            "batchUpdate");

    private static final DescribedPredicate<JavaCall<?>> UPDATE_CALL = DescribedPredicate.describe(
            "an update or DDL operation of java.sql or Spring JDBC",
            call -> UPDATE_METHODS.contains(call.getName())
                    && (call.getTargetOwner().isAssignableTo(Statement.class)
                            || call.getTargetOwner().getPackageName().startsWith("org.springframework.jdbc")));

    @Test
    @DisplayName("targetdb has only the config, domain, repository and service sub-packages")
    void onlyKnownSubPackages() {
        classes()
                .that()
                .resideInAPackage(TARGETDB)
                .should()
                .resideInAnyPackage(
                        "cherry.mastersmith.targetdb",
                        "cherry.mastersmith.targetdb.config",
                        "cherry.mastersmith.targetdb.domain",
                        "cherry.mastersmith.targetdb.repository",
                        "cherry.mastersmith.targetdb.service")
                .as("targetdb は API を持たないため web 層を持たない")
                .check(CLASSES);
    }

    @Test
    @DisplayName("targetdb never issues writes or DDL through JDBC or Spring JDBC")
    void noUpdateOperations() {
        // 規則が JDBC の呼び出しを見分けていることの確かめ（読み取りの呼び出しは見つかる）。
        assertThat(CLASSES.stream()
                        .filter(javaClass -> javaClass.getPackageName().startsWith("cherry.mastersmith.targetdb"))
                        .flatMap(javaClass -> javaClass.getMethodCallsFromSelf().stream())
                        .anyMatch(call -> call.getName().equals("executeQuery")
                                && call.getTargetOwner().isAssignableTo(Statement.class)))
                .isTrue();
        noClasses()
                .that()
                .resideInAPackage(TARGETDB)
                .should()
                .callMethodWhere(UPDATE_CALL)
                .check(CLASSES);
        noClasses()
                .that()
                .resideInAPackage(TARGETDB)
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.jdbc.core.JdbcTemplate")
                .check(CLASSES);
    }

    @Test
    @DisplayName("targetdb takes no part in transactions of the internal database")
    void noTransactions() {
        noClasses()
                .that()
                .resideInAPackage(TARGETDB)
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.transaction.annotation.Transactional")
                .check(CLASSES);
    }
}
