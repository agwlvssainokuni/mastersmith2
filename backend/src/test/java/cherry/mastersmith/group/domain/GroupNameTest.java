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
package cherry.mastersmith.group.domain;

import cherry.mastersmith.role.testsupport.AbstractEntityNameTest;
import cherry.mastersmith.role.testsupport.EntityNameType;

/**
 * グループの名前の値（BR1.1〜BR1.5、AC2.1.2、NFR1.11）の単体テスト。
 *
 * <p>2巡目 段3（テストの見直し）で、確かめを共通の抽象テスト（{@link AbstractEntityNameTest}）に寄せた。もとは {@code RoleNameTest} と
 * 型の名前のほかは同じ確かめを写していた。このクラスはグループの名前の値の型を渡して、同じ確かめを流す。
 */
class GroupNameTest extends AbstractEntityNameTest<GroupName, GroupNameValidation, GroupNameValidation.Reason> {

    /** グループの名前の値の型（{@link AbstractEntityNameTest}・{@code AbstractEntityNamePropertyTest} に渡す）。 */
    static final EntityNameType<GroupName, GroupNameValidation, GroupNameValidation.Reason> GROUP_NAMES =
            new EntityNameType<>(
                    GroupName::parse,
                    GroupNameValidation.Valid.class,
                    GroupNameValidation.Invalid.class,
                    result -> ((GroupNameValidation.Valid) result).name(),
                    result -> ((GroupNameValidation.Invalid) result).reason(),
                    GroupNameValidation.Valid::new,
                    GroupName::value,
                    GroupName::key,
                    GroupName::sameAs,
                    GroupName.MAX_CODE_POINTS,
                    GroupNameValidation.Reason.INVALID_BLANK,
                    GroupNameValidation.Reason.INVALID_TOO_LONG,
                    GroupNameValidation.Reason.INVALID_CONTROL_CHARACTER);

    GroupNameTest() {
        super(GROUP_NAMES);
    }
}
