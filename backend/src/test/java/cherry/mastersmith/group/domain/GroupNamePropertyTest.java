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

import cherry.mastersmith.role.testsupport.AbstractEntityNamePropertyTest;

/**
 * グループの名前の正規化と検証の性質ベースのテスト（jqwik。BR1.1〜BR1.4、NFR1.11・NFR6.5、Infrastructure Design の承認の場の決定 (2)）。
 *
 * <p>名前は {@code Properties} で終わらせない（{@code *Test}・{@code *IT} のどちらにも当たらず {@code verify} で動かないため。計画の
 * D-12）。失敗のときの乱数の種は、既存のテストの出力の設定（{@code exceptionFormat = FULL}）で残る。
 *
 * <p>2巡目 段3（テストの見直し）で、ロールの名前（{@code RoleNameKeyPropertyTest}）と同じ性質を共通の抽象テスト（{@link
 * AbstractEntityNamePropertyTest}）に寄せ、両方の型で流す。
 */
class GroupNamePropertyTest
        extends AbstractEntityNamePropertyTest<GroupName, GroupNameValidation, GroupNameValidation.Reason> {

    GroupNamePropertyTest() {
        super(GroupNameTest.GROUP_NAMES);
    }
}
