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
package cherry.mastersmith.useradmin;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 利用者の管理（{@code useradmin}）の中の構造の検査（エンティティを持たないこと、トランザクションの境界、状態を書き換える口の呼び出し元）。
 *
 * <p>useradmin が user と auth を service と domain だけで使い、access は web が {@code AccessProblemTypes} だけを使うことと、
 * useradmin に依存してよいのは audit（useradmin.domain だけ）だけであることは、機能の間の依存の表
 * （{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class UserAdminBoundaryArchitectureTest {

    private static final String USERADMIN = "cherry.mastersmith.useradmin..";

    private static final JavaClasses CLASSES = ArchClasses.production();

    /** JPA のエンティティ。 */
    private static final DescribedPredicate<JavaClass> ENTITY = DescribedPredicate.describe(
            "JPA entities", javaClass -> javaClass.isAnnotatedWith("jakarta.persistence.Entity"));

    /** 状態を書き換える口（持ち主のクラスの名前と、メソッドの名前）。BR7.3・NFR11.2。 */
    private static final Map<String, List<String>> WRITE_PORTS = Map.of(
            "cherry.mastersmith.user.service.UserAccountService", List.of("setAdmin", "setSuspended"),
            "cherry.mastersmith.auth.service.RefreshTokenRevocationService", List.of("revokeAllRefreshTokens"),
            "cherry.mastersmith.auth.service.LockAdministrationService",
                    List.of("completeFailureReset", "prepareFailureReset"));

    private static boolean isWritePort(JavaMethodCall call) {
        List<String> names = WRITE_PORTS.get(call.getTargetOwner().getName());
        return names != null && names.contains(call.getName());
    }

    @Test
    @DisplayName("useradmin depends on no JPA entity (it holds only projected values)")
    void noEntities() {
        noClasses()
                .that()
                .resideInAPackage(USERADMIN)
                .should()
                .dependOnClassesThat(ENTITY)
                .check(CLASSES);
    }

    @Test
    @DisplayName("transaction boundaries of useradmin are only TransactionTemplate in useradmin.service")
    void transactionsOnlyInService() {
        for (String annotation : new String[] {
            "org.springframework.transaction.annotation.Transactional", "jakarta.transaction.Transactional"
        }) {
            noClasses()
                    .that()
                    .resideInAPackage(USERADMIN)
                    .should()
                    .beAnnotatedWith(annotation)
                    .check(CLASSES);
            methods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAPackage(USERADMIN)
                    .should()
                    .notBeAnnotatedWith(annotation)
                    .check(CLASSES);
        }
        noClasses()
                .that()
                .resideInAPackage(USERADMIN)
                .and()
                .resideOutsideOfPackage("cherry.mastersmith.useradmin.service..")
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.transaction.support.TransactionTemplate")
                .check(CLASSES);
    }

    @Test
    @DisplayName("only useradmin.service calls the ports that change the admin flag, suspension, tokens or failures")
    void writePortsOnlyFromUserAdminService() {
        List<JavaMethodCall> calls = CLASSES.stream()
                .flatMap(javaClass -> javaClass.getMethodCallsFromSelf().stream())
                .filter(UserAdminBoundaryArchitectureTest::isWritePort)
                .toList();

        assertThat(calls)
                .as("持ち主のクラスの中と useradmin.service の外から書き換えの口を呼ばない")
                .allSatisfy(call -> assertThat(call.getOriginOwner()
                                        .getName()
                                        .equals(call.getTargetOwner().getName())
                                || call.getOriginOwner()
                                        .getPackageName()
                                        .equals("cherry.mastersmith.useradmin.service"))
                        .as(call.getDescription())
                        .isTrue());
        assertThat(calls)
                .as("規則が呼び出しを見分けている（5つの口はどれも useradmin.service から呼ばれている）")
                .filteredOn(
                        call -> call.getOriginOwner().getPackageName().equals("cherry.mastersmith.useradmin.service"))
                .extracting(JavaMethodCall::getName)
                .contains(
                        "setAdmin",
                        "setSuspended",
                        "revokeAllRefreshTokens",
                        "completeFailureReset",
                        "prepareFailureReset");
    }
}
