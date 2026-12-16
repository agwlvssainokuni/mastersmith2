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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.role.testsupport.AbstractEntityNamePropertyTest;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

/**
 * ロールの名前の正規化と検証の性質ベースのテスト（jqwik。BR1.1〜BR1.4、NFR6.2、AC1.1.9・AC1.1.16）。
 *
 * <p>名前は {@code Properties} で終わらせない（{@code *Test}・{@code *IT} のどちらにも当たらず {@code verify} で動かないため。計画の
 * D-12）。失敗のときの乱数の種は、既存のテストの出力の設定（{@code exceptionFormat = FULL}）で残る。
 *
 * <p>2巡目 段3（テストの見直し）で、グループの名前（{@code GroupNamePropertyTest}）と同じ性質を共通の抽象テスト（{@link
 * AbstractEntityNamePropertyTest}）に寄せ、両方の型で流す。ロールだけにある性質（全角は別の鍵）は、このクラスに残す。
 */
class RoleNameKeyPropertyTest
        extends AbstractEntityNamePropertyTest<RoleName, RoleNameValidation, RoleNameValidation.Reason> {

    RoleNameKeyPropertyTest() {
        super(RoleNameTest.ROLE_NAMES);
    }

    @Provide
    Arbitrary<String> asciiLetters() {
        return Arbitraries.strings()
                .withCharRange('A', 'Z')
                .withCharRange('a', 'z')
                .ofMinLength(1)
                .ofMaxLength(64);
    }

    @Property
    @Label("an ASCII name and its full-width form have different keys")
    void fullWidthIsAnotherKey(@ForAll("asciiLetters") String raw) {
        StringBuilder fullWidth = new StringBuilder();
        raw.chars().forEach(c -> fullWidth.append((char) (c - 'A' + 'Ａ')));
        RoleNameValidation half = RoleName.parse(raw);
        RoleNameValidation full = RoleName.parse(fullWidth.toString());

        assertThat(half).isInstanceOf(RoleNameValidation.Valid.class);
        assertThat(full).isInstanceOf(RoleNameValidation.Valid.class);
        assertThat(((RoleNameValidation.Valid) full).name().key())
                .isNotEqualTo(((RoleNameValidation.Valid) half).name().key());
    }
}
