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

import cherry.mastersmith.common.text.UnicodeText;
import java.util.Locale;
import java.util.Objects;

/**
 * ロールの名前の値（BR1.1〜BR1.4）。作るときに正規化と検証を行い、正しいものだけが作れる。DB を使わない純粋な関数である。
 *
 * <ul>
 *   <li>前後から Unicode の White_Space の文字（全角の空白を含む）を取り除いてから判定し、取り除いた値を保存する。内側の空白は
 *       取り除かない・まとめない（BR1.1）
 *   <li>取り除いた後が空なら {@link RoleNameValidation.Reason#INVALID_BLANK}（BR1.1）
 *   <li>取り除いた後のコードポイントの数が {@value #MAX_CODE_POINTS} を超えれば {@link RoleNameValidation.Reason#INVALID_TOO_LONG}
 *       （BR1.2。ちょうどは受け付ける）
 *   <li>制御文字（一般の区分 Cc。改行・タブを含む）と、行・段落の区切りの文字（Zl・Zp。改行として扱う）が1つでもあれば
 *       {@link RoleNameValidation.Reason#INVALID_CONTROL_CHARACTER}（BR1.3）
 * </ul>
 *
 * <p>理由は上の順で最初に当たったものだけを返す。
 *
 * <p>重なりの判定の鍵（{@link #key()}）は、言語に依らない小文字化（{@link Locale#ROOT}）で作る。全角と半角は変換しない（BR1.4）。
 * 鍵を作るのはこのクラスだけで、書く前の重なりの判定と保存（列 {@code name_key}）の両方がこの値を使う（BR1.4、通常の列に
 * 保存し DB の生成列にしない）。名前の列は UTF-16 の 128 単位、鍵の列は 256 単位で、どちらも上限の名前で収まる（性質ベースのテスト
 * {@code RoleNameKeyPropertyTest} で確かめる）。
 *
 * <p>文字の判定（制御文字は Cc と U+2028・U+2029 の Zl・Zp、目に見える文字と一緒の Cf は拒否しない。Cf と空白だけの名前は空とする）は
 * {@link UnicodeText} を group の {@code GroupName} と共に使う。名前の型は機能ごとに持ち、group.domain の型を使わない（計画の D-30）。
 * ロールの名前は個人に関する値として扱わない。
 */
public final class RoleName {

    /** 名前の長さの上限（前後の空白を取り除いた後のコードポイントの数。BR1.2）。 */
    public static final int MAX_CODE_POINTS = 64;

    private final String value;

    private final String key;

    private RoleName(String value) {
        this.value = value;
        this.key = value.toLowerCase(Locale.ROOT);
    }

    /**
     * 入力された名前を正規化して検証する（BR1.1〜BR1.3）。
     *
     * @param raw 入力された名前（null でもよい）
     * @return 正しければ名前、正しくなければ理由
     */
    public static RoleNameValidation parse(String raw) {
        String stripped = UnicodeText.strip(raw);
        if (stripped == null || stripped.isEmpty()) {
            return new RoleNameValidation.Invalid(RoleNameValidation.Reason.INVALID_BLANK);
        }
        if (stripped.codePointCount(0, stripped.length()) > MAX_CODE_POINTS) {
            return new RoleNameValidation.Invalid(RoleNameValidation.Reason.INVALID_TOO_LONG);
        }
        if (stripped.codePoints().anyMatch(UnicodeText::isNameControl)) {
            return new RoleNameValidation.Invalid(RoleNameValidation.Reason.INVALID_CONTROL_CHARACTER);
        }
        if (stripped.codePoints().allMatch(UnicodeText::isInvisible)) {
            // 書式文字（Cf。幅ゼロの空白 U+200B など）と空白だけで、目に見える文字が無い名前は空として扱う（Build and Test の Q3 B、
            // group の R-03）。目に見える文字と一緒の Cf は今までどおり受け付ける。
            return new RoleNameValidation.Invalid(RoleNameValidation.Reason.INVALID_BLANK);
        }
        return new RoleNameValidation.Valid(new RoleName(stripped));
    }

    /**
     * 名前の値を返す（前後の空白を取り除いた値）。
     *
     * @return 名前
     */
    public String value() {
        return value;
    }

    /**
     * 大文字と小文字を区別しない比べのための鍵を返す（列 {@code name_key} に保存する値。BR1.4）。
     *
     * @return 鍵
     */
    public String key() {
        return key;
    }

    /**
     * 前の名前と文字どおり同じかを返す（BR1.5。大文字と小文字だけが違えば同じではない）。
     *
     * @param current 今の名前（保存されている値）
     * @return 文字どおり同じなら true
     */
    public boolean sameAs(String current) {
        return value.equals(current);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RoleName name && value.equals(name.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
