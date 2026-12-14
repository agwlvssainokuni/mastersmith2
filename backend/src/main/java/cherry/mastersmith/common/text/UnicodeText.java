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
package cherry.mastersmith.common.text;

/**
 * 利用者が入れた名前の文字の判定（前後の空白の取り除き・使えない文字・目に見えない文字）。氏名（{@code user.domain.DisplayName}）、
 * ロールの名前（{@code role.domain.RoleName}）、グループの名前（{@code group.domain.GroupName}）が使う。名前の値の型は機能ごとに
 * 持ち（role の計画の D-30）、文字の判定だけをここで共通にする。
 */
public final class UnicodeText {

    private UnicodeText() {}

    /**
     * 前後から Unicode の White_Space の文字を取り除く。
     *
     * @param raw 入力された値（null でもよい）
     * @return 取り除いた値（null は null のまま）
     */
    public static String strip(String raw) {
        if (raw == null) {
            return null;
        }
        int start = 0;
        int end = raw.length();
        while (start < end && isWhiteSpace(raw.codePointAt(start))) {
            start += Character.charCount(raw.codePointAt(start));
        }
        while (end > start && isWhiteSpace(raw.codePointBefore(end))) {
            end -= Character.charCount(raw.codePointBefore(end));
        }
        return raw.substring(start, end);
    }

    /**
     * Unicode の White_Space の性質を持つ文字かを返す（{@link Character#isWhitespace(int)} とは範囲が違うため自前で持つ）。
     *
     * @param codePoint コードポイント
     * @return White_Space の文字なら true
     */
    public static boolean isWhiteSpace(int codePoint) {
        return (codePoint >= 0x0009 && codePoint <= 0x000D)
                || codePoint == 0x0020
                || codePoint == 0x0085
                || codePoint == 0x00A0
                || codePoint == 0x1680
                || (codePoint >= 0x2000 && codePoint <= 0x200A)
                || codePoint == 0x2028
                || codePoint == 0x2029
                || codePoint == 0x202F
                || codePoint == 0x205F
                || codePoint == 0x3000;
    }

    /**
     * 名前に使えない文字（制御文字 Cc と、行・段落の区切りの文字 Zl・Zp）かを返す（ロール・グループの名前の BR1.3）。
     *
     * @param codePoint コードポイント
     * @return 使えない文字なら true
     */
    public static boolean isNameControl(int codePoint) {
        int type = Character.getType(codePoint);
        return type == Character.CONTROL || type == Character.LINE_SEPARATOR || type == Character.PARAGRAPH_SEPARATOR;
    }

    /**
     * 目に見えない文字（Unicode の White_Space の文字と、書式文字 Cf）かを返す。これだけでできた名前は空とみなす（Build and Test の
     * Q3 B）。画面の側の {@code validateAdminName} と同じ判定にする。
     *
     * @param codePoint コードポイント
     * @return 目に見えない文字なら true
     */
    public static boolean isInvisible(int codePoint) {
        return isWhiteSpace(codePoint) || Character.getType(codePoint) == Character.FORMAT;
    }
}
