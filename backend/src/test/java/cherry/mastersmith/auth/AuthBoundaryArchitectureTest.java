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
package cherry.mastersmith.auth;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 認証（{@code auth}）と利用者（{@code user}）の間の、パスワードのハッシュの扱いの構造の検査。
 *
 * <p>auth から user への依存の範囲（user.service の操作と、user.domain のエンティティでない値の型だけ）と、auth・user が audit に
 * 依存しないことは、機能の間の依存の表（{@code FeatureDependencyArchitectureTest}）が受け持つ。
 */
class AuthBoundaryArchitectureTest {

    private static final JavaClasses CLASSES = ArchClasses.production();

    @Test
    @DisplayName("only classes inside user read the password hash of User")
    void passwordHashStaysInUser() {
        noClasses()
                .that()
                .resideOutsideOfPackage("cherry.mastersmith.user..")
                .should()
                .callMethod("cherry.mastersmith.user.domain.User", "getPasswordHash")
                .check(CLASSES);
    }
}
