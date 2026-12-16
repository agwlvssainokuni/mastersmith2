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
package cherry.mastersmith.role.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * 名前の値（ロール・グループの名前。BR1.1〜BR1.5）の単体テストの共通の確かめ。型ごとのテスト（{@code RoleNameTest}・{@code GroupNameTest}）
 * が {@link EntityNameType} を渡して、同じ確かめを両方の型に流す（2巡目 段3でまとめた。もとは型ごとに同じ確かめを写していた）。
 *
 * @param <N> 名前の値の型
 * @param <V> 検証の結果の型
 * @param <R> 誤りの理由の型
 */
public abstract class AbstractEntityNameTest<N, V, R> {

    /** サロゲートペアで表される文字（1 コードポイント、Java の文字列の長さは 2）。 */
    private static final String EMOJI = "😀";

    private final EntityNameType<N, V, R> type;

    /**
     * 名前の値の型を受け取る。
     *
     * @param type 名前の値の型
     */
    protected AbstractEntityNameTest(EntityNameType<N, V, R> type) {
        this.type = type;
    }

    private N valid(String raw) {
        V result = type.parse().apply(raw);
        assertThat(result).isInstanceOf(type.validType());
        return type.nameOf().apply(result);
    }

    private R invalid(String raw) {
        V result = type.parse().apply(raw);
        assertThat(result).isInstanceOf(type.invalidType());
        return type.reasonOf().apply(result);
    }

    private String value(String raw) {
        return type.value().apply(valid(raw));
    }

    private String key(String raw) {
        return type.key().apply(valid(raw));
    }

    @Test
    @DisplayName("64 code points are accepted and 65 are refused, also when every code point is a surrogate pair")
    void lengthBoundaryInCodePoints() {
        assertThat(value("a".repeat(64))).hasSize(64);
        assertThat(invalid("a".repeat(65))).isEqualTo(type.tooLong());
        String surrogates = value(EMOJI.repeat(64));
        assertThat(surrogates).hasSize(128);
        assertThat(surrogates.codePointCount(0, surrogates.length())).isEqualTo(64);
        assertThat(invalid(EMOJI.repeat(65))).isEqualTo(type.tooLong());
        assertThat(value("営" + EMOJI.repeat(63)).codePoints().count()).isEqualTo(64);
    }

    @Test
    @DisplayName("the length is counted after trimming, so surrounding spaces do not make a name too long")
    void lengthAfterTrimming() {
        assertThat(value("  " + "a".repeat(64) + "　")).isEqualTo("a".repeat(64));
    }

    @Test
    @DisplayName("leading and trailing white space including full-width spaces is trimmed and inner spaces are kept")
    void trimming() {
        assertThat(value("  営業部　")).isEqualTo("営業部");
        assertThat(value(" Sales ")).isEqualTo("Sales");
        assertThat(value("営業  第一 部")).isEqualTo("営業  第一 部");
        assertThat(value("\t営業部\n")).isEqualTo("営業部");
    }

    @Test
    @DisplayName("null, empty and white-space-only names including full-width spaces are blank")
    void blankNames() {
        assertThat(invalid(null)).isEqualTo(type.blank());
        assertThat(invalid("")).isEqualTo(type.blank());
        assertThat(invalid("   ")).isEqualTo(type.blank());
        assertThat(invalid("　　")).isEqualTo(type.blank());
        assertThat(invalid(" \t\n ")).isEqualTo(type.blank());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "\u200B",
                "\u200B\u200B",
                "\uFEFF",
                "\u2060",
                "\u200B\u3000\u200B",
                " \u200B ",
                "\u200D\u00A0\u200C"
            })
    @DisplayName("a name made only of format characters (Cf) and white space has no visible character and is blank")
    void invisibleOnlyNames(String raw) {
        assertThat(invalid(raw)).isEqualTo(type.blank());
    }

    @Test
    @DisplayName("a format character next to a visible character is still accepted and kept")
    void formatCharacterWithVisibleCharacter() {
        assertThat(value("営業\u200B部")).isEqualTo("営業\u200B部");
        assertThat(value("\u200Ba")).isEqualTo("\u200Ba");
        assertThat(value("\uFEFF営業")).isEqualTo("\uFEFF営業");
    }

    @Test
    @DisplayName("the invisible-only check comes after the length and control character checks")
    void invisibleCheckOrder() {
        assertThat(invalid("\u200B".repeat(65))).isEqualTo(type.tooLong());
        assertThat(invalid("\u200B\u0007\u200B")).isEqualTo(type.controlCharacter());
        assertThat(invalid("\u200B".repeat(64))).isEqualTo(type.blank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"営業\n部", "営業\t部", "営業\r部", "営業\u0000部", "営業\u0007部", "営業\u007F部", "営業 部"})
    @DisplayName("an inner line break, tab or other control character is refused")
    void controlCharacters(String raw) {
        assertThat(invalid(raw)).isEqualTo(type.controlCharacter());
    }

    @Test
    @DisplayName("the reasons are checked in the order blank, too long, control character")
    void reasonOrder() {
        assertThat(invalid("\u0007".repeat(65))).isEqualTo(type.tooLong());
        assertThat(invalid("a\u0007")).isEqualTo(type.controlCharacter());
    }

    @Test
    @DisplayName("names that differ only in upper and lower case share the key, full-width letters do not")
    void keyIgnoresCaseOnly() {
        String key = key("sales");

        assertThat(key("Sales")).isEqualTo(key);
        assertThat(key("SALES")).isEqualTo(key);
        assertThat(key(" SaLeS ")).isEqualTo(key);
        assertThat(key("Ｓａｌｅｓ")).isNotEqualTo(key).isEqualTo("ｓａｌｅｓ");
        assertThat(key("営業部")).isEqualTo("営業部");
    }

    @Test
    @DisplayName("the key uses the locale-independent lower case")
    void keyIsLocaleIndependent() {
        assertThat(key("TITLE")).isEqualTo("title");
        assertThat(key("İ")).isEqualTo("i̇");
    }

    @Test
    @DisplayName("a rename to the literally same name is no change, a case-only change is a change")
    void sameAs() {
        N name = valid("Sales");

        assertThat(type.sameAs().test(name, "Sales")).isTrue();
        assertThat(type.sameAs().test(name, "SALES")).isFalse();
        assertThat(type.sameAs().test(valid(" Sales "), "Sales")).isTrue();
    }

    @Test
    @DisplayName("equal values are equal names and the string form is the value")
    void valueSemantics() {
        assertThat(valid("営業部")).isEqualTo(valid(" 営業部 ")).hasSameHashCodeAs(valid("営業部"));
        assertThat(valid("営業部")).isNotEqualTo(valid("営業一部"));
        assertThat(valid("営業部").toString()).isEqualTo("営業部");
    }
}
