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
package cherry.mastersmith.role.domain;

import cherry.mastersmith.role.testsupport.AbstractEntityNameTest;
import cherry.mastersmith.role.testsupport.EntityNameType;

/**
 * ロールの名前の値（BR1.1〜BR1.5、AC1.1.9・AC1.1.14、計画の D-30）の単体テスト。
 *
 * <p>2巡目 段3（テストの見直し）で、確かめを共通の抽象テスト（{@link AbstractEntityNameTest}）に寄せた。もとは {@code GroupNameTest} と
 * 型の名前のほかは同じ確かめを写していた。このクラスはロールの名前の値の型を渡して、同じ確かめを流す。
 */
class RoleNameTest extends AbstractEntityNameTest<RoleName, RoleNameValidation, RoleNameValidation.Reason> {

    /** ロールの名前の値の型（{@link AbstractEntityNameTest}・{@code AbstractEntityNamePropertyTest} に渡す）。 */
    static final EntityNameType<RoleName, RoleNameValidation, RoleNameValidation.Reason> ROLE_NAMES =
            new EntityNameType<>(
                    RoleName::parse,
                    RoleNameValidation.Valid.class,
                    RoleNameValidation.Invalid.class,
                    result -> ((RoleNameValidation.Valid) result).name(),
                    result -> ((RoleNameValidation.Invalid) result).reason(),
                    RoleNameValidation.Valid::new,
                    RoleName::value,
                    RoleName::key,
                    RoleName::sameAs,
                    RoleName.MAX_CODE_POINTS,
                    RoleNameValidation.Reason.INVALID_BLANK,
                    RoleNameValidation.Reason.INVALID_TOO_LONG,
                    RoleNameValidation.Reason.INVALID_CONTROL_CHARACTER);

    RoleNameTest() {
        super(ROLE_NAMES);
    }
}
