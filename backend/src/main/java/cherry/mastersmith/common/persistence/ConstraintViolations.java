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
package cherry.mastersmith.common.persistence;

import java.sql.SQLException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Set;
import org.hibernate.exception.ConstraintViolationException;

/**
 * 例外の連なりから、制約の違反の手がかり（SQLState と制約の名前）を読み取る。group・role の store の区分と、利用者・招待の
 * メールアドレスの一意の制約の判定が使う。読み取った文（違反の文を含む）はログ・例外の文に出さず、既知の制約の名前と照らすだけに使う。
 */
public final class ConstraintViolations {

    /** 一意・主キーの違反の SQLState。 */
    public static final String UNIQUE_VIOLATION = "23505";

    /** 外部キーの違反の SQLState（子が残る親の削除 23503、親の無い子の追加 23506）。 */
    public static final Set<String> FOREIGN_KEY_VIOLATIONS = Set.of("23503", "23506");

    private ConstraintViolations() {}

    /**
     * 連なりから読み取った手がかり。
     *
     * @param unique 一意・主キーの違反の SQLState があったか
     * @param foreignKey 外部キーの違反の SQLState があったか
     * @param sqlState 連なりで最初に見つかった SQLState（無ければ null）
     * @param text 制約の名前と SQL の例外の文を大文字にしてつないだ文（照らすためだけに使う）
     */
    public record Evidence(boolean unique, boolean foreignKey, String sqlState, String text) {

        /**
         * 名前が文に含まれるかを返す。
         *
         * @param name 大文字の名前
         * @return 含まれれば真
         */
        public boolean mentions(String name) {
            return text.contains(name);
        }

        /** 文には違反の値が入りうるため、SQLState と区分だけを出す。 */
        @Override
        public String toString() {
            return "Evidence[unique=" + unique + ", foreignKey=" + foreignKey + ", sqlState=" + sqlState + "]";
        }
    }

    /**
     * 例外の連なりから手がかりを読み取る（同じ例外を2度たどらない）。
     *
     * @param failure 例外（null なら手がかりなし）
     * @return 手がかり
     */
    public static Evidence evidenceOf(Throwable failure) {
        boolean unique = false;
        boolean foreignKey = false;
        String sqlState = null;
        StringBuilder names = new StringBuilder();
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable current = failure; current != null && seen.add(current); current = current.getCause()) {
            if (current instanceof ConstraintViolationException violation && violation.getConstraintName() != null) {
                names.append(' ').append(violation.getConstraintName());
            }
            if (current instanceof SQLException sql) {
                if (sqlState == null && sql.getSQLState() != null) {
                    sqlState = sql.getSQLState();
                }
                unique |= UNIQUE_VIOLATION.equals(sql.getSQLState());
                foreignKey |= FOREIGN_KEY_VIOLATIONS.contains(sql.getSQLState());
                if (sql.getMessage() != null) {
                    names.append(' ').append(sql.getMessage());
                }
            }
        }
        return new Evidence(unique, foreignKey, sqlState, names.toString().toUpperCase(Locale.ROOT));
    }

    /**
     * 連なりで最初に見つかった Hibernate の制約の違反が、その名前を含む制約の違反かを返す（同じ例外を2度たどらない）。
     *
     * @param failure 例外（null なら偽）
     * @param constraintName 大文字の制約の名前
     * @return 最初の違反の制約の名前が含めば真（違反が無い・名前が無いときは偽）
     */
    public static boolean firstViolationMentions(Throwable failure, String constraintName) {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable current = failure; current != null && seen.add(current); current = current.getCause()) {
            if (current instanceof ConstraintViolationException violation) {
                String name = violation.getConstraintName();
                return name != null && name.toUpperCase(Locale.ROOT).contains(constraintName);
            }
        }
        return false;
    }
}
