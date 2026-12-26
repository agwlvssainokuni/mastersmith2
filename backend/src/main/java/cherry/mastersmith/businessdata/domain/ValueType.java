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

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 * 値の受け渡しの型（契約 C2 の {@code valueType}、BR7.1）。DB の型からの対応は {@code ColumnValueCodec} の1か所で決める。
 *
 * <p>型ごとの扱いの違い（書き込めるか・どの検索に使えるかなど）は、各定数の性質の表で決め、使う側は型の名前を並べて比べずに性質を引く。
 */
public enum ValueType {
    /** 文字列。 */
    STRING(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.TEXT, Trait.CONTAINS),
    /** 整数（{@code long} に収まるもの）。 */
    INTEGER(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.NUMBER, Trait.INTEGRAL),
    /** 長い整数（{@code BIGINT} など）。文字で受け渡す。 */
    BIG_INTEGER(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.NUMBER, Trait.INTEGRAL),
    /** 小数。文字で受け渡し、桁を失わない。 */
    DECIMAL(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.NUMBER),
    /** 真偽値。 */
    BOOLEAN(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS),
    /** 日付。 */
    DATE(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.TEMPORAL),
    /** 時差の無い日時。 */
    DATETIME(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.TEMPORAL, Trait.FRACTIONAL_SECONDS),
    /** 時差つきの日時（UTC にそろえて返す）。 */
    DATETIME_TZ(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.TEMPORAL, Trait.FRACTIONAL_SECONDS),
    /** 時差の無い時刻。 */
    TIME(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.TEMPORAL, Trait.FRACTIONAL_SECONDS),
    /** 時差つきの時刻（UTC にそろえて返す）。 */
    TIME_TZ(Trait.WRITABLE, Trait.SORTABLE, Trait.EQUALS, Trait.RANGE, Trait.TEMPORAL, Trait.FRACTIONAL_SECONDS),
    /** バイナリ（とそれと同じ扱いの型）。値を読まず、返さない（BR7.5）。 */
    BINARY(),
    /** 型の分類の外の型。読み取りだけの文字（BR7.7）。完全一致に使えるかは DB の型の名前で決まる。 */
    OTHER(Trait.TEXT, Trait.EQUALS_IF_SUPPORTED);

    private final Set<Trait> traits;

    ValueType(Trait... traits) {
        this.traits = traits.length == 0 ? EnumSet.noneOf(Trait.class) : EnumSet.copyOf(Arrays.asList(traits));
    }

    /** 書き込みに使える型か（BINARY と OTHER は書き込まない。BR2.1）。 */
    public boolean writable() {
        return traits.contains(Trait.WRITABLE);
    }

    /** 並べ替えに使える型か（BINARY と OTHER は並べ替えない）。 */
    public boolean sortable() {
        return traits.contains(Trait.SORTABLE);
    }

    /**
     * 完全一致の検索と主キーの指し方に使える型か（BR7.9）。OTHER は DB の型の名前ごとの可否（{@code equalsSupported}）に従い、BINARY は
     * 使えない。
     */
    public boolean equalsComparable(boolean equalsSupported) {
        return traits.contains(Trait.EQUALS) || (traits.contains(Trait.EQUALS_IF_SUPPORTED) && equalsSupported);
    }

    /** 範囲の検索（RANGE）に使える型か（BR4.9）。 */
    public boolean rangeComparable() {
        return traits.contains(Trait.RANGE);
    }

    /** 部分一致の検索（CONTAINS）に使える型か（STRING だけ）。 */
    public boolean containsSearchable() {
        return traits.contains(Trait.CONTAINS);
    }

    /** 値を文字として選ぶ・並べる型か（STRING と、文字にして読む OTHER）。 */
    public boolean textual() {
        return traits.contains(Trait.TEXT);
    }

    /** 数の型か（桁・最小・最大の決まりを当てる）。 */
    public boolean numeric() {
        return traits.contains(Trait.NUMBER);
    }

    /** 整数の型か（整数の文字の形で読めないときを型の範囲の外と見分ける）。 */
    public boolean integral() {
        return traits.contains(Trait.INTEGRAL);
    }

    /** 日付・日時・時刻の型か。 */
    public boolean temporal() {
        return traits.contains(Trait.TEMPORAL);
    }

    /** 秒の端数の桁を持つ日時・時刻の型か（DATE は持たない）。 */
    public boolean fractionalSeconds() {
        return traits.contains(Trait.FRACTIONAL_SECONDS);
    }

    /** 型の性質。 */
    private enum Trait {
        WRITABLE,
        SORTABLE,
        /** いつも完全一致に使える。 */
        EQUALS,
        /** DB の型の名前が許すときだけ完全一致に使える。 */
        EQUALS_IF_SUPPORTED,
        RANGE,
        CONTAINS,
        TEXT,
        NUMBER,
        INTEGRAL,
        TEMPORAL,
        FRACTIONAL_SECONDS
    }
}
