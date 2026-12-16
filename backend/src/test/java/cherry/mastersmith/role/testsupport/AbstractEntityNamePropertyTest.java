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

import cherry.mastersmith.common.text.UnicodeText;
import java.util.List;
import java.util.Locale;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Label;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;

/**
 * 名前の値（ロール・グループの名前）の正規化と検証の性質ベースのテストの共通の確かめ（jqwik。BR1.1〜BR1.4）。型ごとのテスト
 * （{@code RoleNameKeyPropertyTest}・{@code GroupNamePropertyTest}）が {@link EntityNameType} を渡して、同じ性質を両方の型に流す
 * （2巡目 段3でまとめた。もとは型ごとに同じ性質を写していた。片方の型だけの性質は、その型のテストに置く）。
 *
 * <p>失敗のときの乱数の種は、既存のテストの出力の設定（{@code exceptionFormat = FULL}）で残る。
 *
 * @param <N> 名前の値の型
 * @param <V> 検証の結果の型
 * @param <R> 誤りの理由の型
 */
public abstract class AbstractEntityNamePropertyTest<N, V, R> {

    private final EntityNameType<N, V, R> type;

    /**
     * 名前の値の型を受け取る。
     *
     * @param type 名前の値の型
     */
    protected AbstractEntityNamePropertyTest(EntityNameType<N, V, R> type) {
        this.type = type;
    }

    /** 名前の材料（ASCII・全角・日本語・サロゲートペア・小文字化で文字が増える文字・空白・制御文字・行の区切り）。 */
    private static final List<String> TOKENS = List.of(
            "a", "Z", "s", "S", "営", "業", "Ｓ", "ｓ", "😀", "𐐀", "İ", "ß", "Σ", " ", "　", " ", "\t", "\n", "\u0000",
            "\u007F", " ", "\u200B", "\uFEFF");

    /** 大文字と小文字の行き来で元に戻る材料（大文字と小文字だけの違いの確かめに使う）。 */
    private static final List<String> CASE_TOKENS = List.of("a", "Z", "s", "S", "営", "業", "Ｓ", "ｓ", "𐐀", "𐐨", "部");

    /** 空白・制御文字を含まない、長さを最も膨らませる材料（列の長さに収まることの確かめに使う）。 */
    private static final List<String> WIDE_TOKENS = List.of("😀", "𐐀", "İ", "a", "営");

    @Provide
    Arbitrary<String> anyNames() {
        return Arbitraries.of(TOKENS).list().ofMaxSize(80).map(tokens -> String.join("", tokens));
    }

    @Provide
    Arbitrary<String> caseNames() {
        return Arbitraries.of(CASE_TOKENS).list().ofMinSize(1).ofMaxSize(64).map(tokens -> String.join("", tokens));
    }

    @Provide
    Arbitrary<String> wideNames() {
        return Arbitraries.of(WIDE_TOKENS).list().ofMinSize(1).ofMaxSize(64).map(tokens -> String.join("", tokens));
    }

    @Property
    @Label("an accepted name has no white space at either end, 1 to 64 code points and no control character")
    void acceptedNamesAreNormalized(@ForAll("anyNames") String raw) {
        V result = type.parse().apply(raw);
        if (type.validType().isInstance(result)) {
            String value = type.value().apply(type.nameOf().apply(result));
            assertThat(value).isNotEmpty();
            assertThat(UnicodeText.isWhiteSpace(value.codePointAt(0))).isFalse();
            assertThat(UnicodeText.isWhiteSpace(value.codePointBefore(value.length())))
                    .isFalse();
            assertThat(value.codePointCount(0, value.length())).isBetween(1, type.maxCodePoints());
            assertThat(value.codePoints().noneMatch(UnicodeText::isNameControl)).isTrue();
        }
    }

    @Property
    @Label("a name is accepted exactly when the trimmed value is non-empty, at most 64 code points and has no control")
    void acceptanceMatchesTheRules(@ForAll("anyNames") String raw) {
        String trimmed = UnicodeText.strip(raw);
        boolean expected = !trimmed.isEmpty()
                && trimmed.codePointCount(0, trimmed.length()) <= type.maxCodePoints()
                && trimmed.codePoints().noneMatch(UnicodeText::isNameControl)
                && !trimmed.codePoints().allMatch(UnicodeText::isInvisible);

        assertThat(type.validType().isInstance(type.parse().apply(raw))).isEqualTo(expected);
    }

    /** 目に見えない材料（書式文字 Cf と、制御文字でない空白）。 */
    private static final List<String> INVISIBLE_TOKENS =
            List.of("\u200B", "\u200C", "\u200D", "\u2060", "\uFEFF", "\u00AD", " ", "\u3000", "\u00A0", "\u2003");

    /** 目に見える材料。 */
    private static final List<String> VISIBLE_TOKENS = List.of("a", "営", "😀", "-", "Ｓ");

    @Provide
    Arbitrary<String> invisibleNames() {
        return Arbitraries.of(INVISIBLE_TOKENS)
                .list()
                .ofMinSize(1)
                .ofMaxSize(63)
                .map(tokens -> String.join("", tokens));
    }

    @Provide
    Arbitrary<String> visibleTokens() {
        return Arbitraries.of(VISIBLE_TOKENS);
    }

    @Property
    @Label("a name made only of format characters and white space is blank, and one visible character makes it valid")
    void invisibleOnlyNamesAreBlank(
            @ForAll("invisibleNames") String raw,
            @ForAll("visibleTokens") String visible,
            @ForAll @IntRange(min = 0, max = 63) int at) {
        assertThat(type.reasonOf().apply(type.parse().apply(raw))).isEqualTo(type.blank());
        int index = Math.min(at, raw.length());
        String withVisible = raw.substring(0, index) + visible + raw.substring(index);
        assertThat(type.parse().apply(withVisible)).isInstanceOf(type.validType());
    }

    @Property
    @Label("parsing an accepted name again gives the same value and key")
    void parsingIsIdempotent(@ForAll("anyNames") String raw) {
        V result = type.parse().apply(raw);
        if (type.validType().isInstance(result)) {
            N name = type.nameOf().apply(result);
            V again = type.parse().apply(type.value().apply(name));
            assertThat(again).isEqualTo(type.validOf().apply(name));
            assertThat(type.key().apply(type.nameOf().apply(again)))
                    .isEqualTo(type.key().apply(name));
        }
    }

    @Property
    @Label("names that differ only in upper and lower case have the same key")
    void caseOnlyDifferenceSharesTheKey(@ForAll("caseNames") String raw) {
        V upper = type.parse().apply(raw.toUpperCase(Locale.ROOT));
        V lower = type.parse().apply(raw.toLowerCase(Locale.ROOT));

        assertThat(upper).isInstanceOf(type.validType());
        assertThat(lower).isInstanceOf(type.validType());
        assertThat(type.key().apply(type.nameOf().apply(upper)))
                .isEqualTo(type.key().apply(type.nameOf().apply(lower)));
    }

    @Property
    @Label("an accepted name fits into 128 UTF-16 units and its key into 256")
    void valuesFitIntoTheColumns(@ForAll("wideNames") String raw) {
        V result = type.parse().apply(raw);

        assertThat(result).isInstanceOf(type.validType());
        N name = type.nameOf().apply(result);
        assertThat(type.value().apply(name).length()).isLessThanOrEqualTo(128);
        assertThat(type.key().apply(name).length()).isLessThanOrEqualTo(256);
    }
}
