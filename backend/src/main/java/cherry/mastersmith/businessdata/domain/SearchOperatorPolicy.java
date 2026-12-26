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
package cherry.mastersmith.businessdata.domain;

import cherry.mastersmith.dsl.domain.DisplayName;
import cherry.mastersmith.dsl.domain.OptionItem;
import cherry.mastersmith.dsl.domain.OptionSource;
import cherry.mastersmith.dsl.domain.OptionSourceKind;
import cherry.mastersmith.dsl.domain.SearchSetting;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 検索の演算子と型の表の純粋な関数。DB の種類によらない（BR7.9 の型は {@link ColumnKind#equalsSupported()}
 * で受ける）。
 *
 * <p>手順: (1) 検索の設定が無い・password・BINARY は外す。(2) DSL の {@code IN} を {@code CHOICE} に読み替え、REFERENCE・LOOKUP の
 * 選択肢を持つカラムと、選択肢が無く真偽値でないカラムの {@code CHOICE} を {@code EQUALS} に読み替える。(3) 読み替えた後の
 * 演算子と型の組を表に当て、表に無い組は外す。
 */
public final class SearchOperatorPolicy {

    /** 真偽値の選択肢（選択肢が無い BOOLEAN の CHOICE。BR4.5）。表示名は値のまま（書式は画面が当てる）。 */
    public static final List<OptionItem> BOOLEAN_CHOICES = List.of(
            new OptionItem("true", new DisplayName("true", "true")),
            new OptionItem("false", new DisplayName("false", "false")));

    private SearchOperatorPolicy() {}

    /** カラムの検索の決まりを求める。 */
    public static Optional<SearchRule> rule(
            SearchSetting search, OptionSource options, ColumnKind kind, boolean masked) {
        if (search == null || !search.enabled() || search.operator() == null) {
            return Optional.empty();
        }
        ValueType type = kind.valueType();
        if (masked || type == ValueType.BINARY) {
            return Optional.empty();
        }
        SearchMode mode = switch (search.operator()) {
            case EQUALS -> SearchMode.EQUALS;
            case CONTAINS -> SearchMode.CONTAINS;
            case RANGE -> SearchMode.RANGE;
            case CHOICE, IN -> SearchMode.CHOICE;
        };
        List<OptionItem> choices = List.of();
        if (mode == SearchMode.CHOICE) {
            Optional<List<OptionItem>> found = choices(options, type);
            mode = found.isPresent() ? SearchMode.CHOICE : SearchMode.EQUALS;
            choices = found.orElse(List.of());
        }
        if (!allowed(mode, type, kind.equalsSupported())) {
            return Optional.empty();
        }
        return Optional.of(new SearchRule(mode, choices));
    }

    /**
     * {@code CHOICE} の選択肢。FIXED の選択肢（同じ値の2つ目からを除く）か、選択肢の無い BOOLEAN の真偽値。どちらでもなければ空
     * （{@code EQUALS} に読み替える）。
     */
    private static Optional<List<OptionItem>> choices(OptionSource options, ValueType type) {
        if (options != null && options.source() == OptionSourceKind.FIXED) {
            Set<String> seen = new HashSet<>();
            return Optional.of(options.items().stream()
                    .filter(item -> seen.add(item.value()))
                    .toList());
        }
        if (options == null && type == ValueType.BOOLEAN) {
            return Optional.of(BOOLEAN_CHOICES);
        }
        return Optional.empty();
    }

    /** 読み替えた後の演算子と型の組が表にあるかを返す（BR4.9）。BINARY はどの演算子にも使えない。 */
    public static boolean allowed(SearchMode mode, ValueType type, boolean equalsSupported) {
        return switch (mode) {
            case EQUALS, CHOICE -> type.equalsComparable(equalsSupported);
            case CONTAINS -> type.containsSearchable();
            case RANGE -> type.rangeComparable();
        };
    }
}
