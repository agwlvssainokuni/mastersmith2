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
package cherry.mastersmith.businessdata.repository;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DSL の型の名前を1回だけ読んだ値。{@code name} は前後の空白を除いた小文字、{@code base} は {@link RowDialect#baseName} の基の部分
 * （括弧から後を除き、整数の型の {@code unsigned} と時差の有無は残す）。
 */
record DbTypeName(String name, String base) {

    /** 型の名前の中の符号なしの印（{@link RowDialect#baseName} は括弧の後ろの {@code unsigned} も残す）。 */
    private static final Pattern UNSIGNED = Pattern.compile("(?:^|\\s)unsigned(?:\\s|$)");

    private static final Pattern TINYINT_1 = Pattern.compile("tinyint\\s*\\(\\s*1\\s*\\).*");

    private static final Pattern BIT_LENGTH = Pattern.compile("bit\\s*\\(\\s*([0-9]+)\\s*\\).*");

    /** 名前の中の桁（{@code timestamp(3)}・{@code datetime(6)} など）。 */
    private static final Pattern SIZE_IN_NAME = Pattern.compile("\\(\\s*([0-9]+)\\s*\\)");

    /** 型の名前を読む。 */
    static DbTypeName of(String dbTypeName) {
        String name = dbTypeName.strip().toLowerCase(Locale.ROOT);
        return new DbTypeName(name, RowDialect.baseName(name));
    }

    /** 基の部分の最初の語（{@code int unsigned} の {@code int}、{@code double precision} の {@code double}）。 */
    String word() {
        int space = base.indexOf(' ');
        return space < 0 ? base : base.substring(0, space);
    }

    /** 名前に符号なしの印を含むか。 */
    boolean unsigned() {
        return UNSIGNED.matcher(base).find();
    }

    /** MySQL・MariaDB の真偽値の書き方 {@code tinyint(1)} か。 */
    boolean tinyintOne() {
        return TINYINT_1.matcher(name).matches();
    }

    /** {@code bit(n)} の {@code n}。名前に長さが無ければ null。int に収まらない数は {@link Integer#MAX_VALUE}。 */
    Integer bitLength() {
        Matcher matcher = BIT_LENGTH.matcher(name);
        return matcher.matches() ? parseSaturated(matcher.group(1)) : null;
    }

    /** 名前の中の最初の {@code (n)} の {@code n}。無ければ null。int に収まらない数は {@link Integer#MAX_VALUE}。 */
    Integer sizeInName() {
        Matcher matcher = SIZE_IN_NAME.matcher(name);
        return matcher.find() ? parseSaturated(matcher.group(1)) : null;
    }

    /** 数字だけの文字を読む。int に収まらなければ {@link Integer#MAX_VALUE}（大きすぎる桁を 0 と読まない）。 */
    private static int parseSaturated(String digits) {
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }
}
