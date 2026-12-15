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
package cherry.mastersmith.targetdb.domain;

import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;

/**
 * 対象DB の SQL の失敗の連なりを、例外の型と SQLState だけで見分ける（例外の文言は読まない）。対象DB への書き込み
 * （{@code JdbcTargetWriteAccess}）と業務データの行の SQL の区分（{@code RowSqlFailureClassifier}）が使う。連なりが自分自身を
 * 原因に持つときは、そこでたどるのをやめる。
 */
public final class SqlFailures {

    /** PostgreSQL の、問い合わせの取り消し（待ちの上限による打ち切りを含む）の SQLState。 */
    public static final String QUERY_CANCELED = "57014";

    /** MySQL・MariaDB の、問い合わせの中断（待ちの上限による打ち切り）の SQLState。 */
    public static final String QUERY_INTERRUPTED = "70100";

    /** 通信の失敗の SQLState の頭（クラス 08）。 */
    private static final String CONNECTION_CLASS = "08";

    private SqlFailures() {}

    /**
     * 連なりで最初の {@link SQLException} を返す。
     *
     * @param failure 失敗
     * @return 最初の SQL の例外（無ければ null）
     */
    public static SQLException firstSql(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException e) {
                return e;
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return null;
    }

    /**
     * 時間切れか（{@link SQLTimeoutException}・{@link SocketTimeoutException}・SQLState {@value #QUERY_CANCELED}・
     * {@value #QUERY_INTERRUPTED} が連なりにある）。
     *
     * @param failure 失敗
     * @return 時間切れなら真
     */
    public static boolean timedOut(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLTimeoutException || cause instanceof SocketTimeoutException) {
                return true;
            }
            if (cause instanceof SQLException e
                    && (QUERY_CANCELED.equals(e.getSQLState()) || QUERY_INTERRUPTED.equals(e.getSQLState()))) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return false;
    }

    /**
     * 通信の失敗か（SQLState がクラス 08 の SQL の例外が連なりにある）。
     *
     * @param failure 失敗
     * @return 通信の失敗なら真
     */
    public static boolean connectionFailed(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException e
                    && e.getSQLState() != null
                    && e.getSQLState().startsWith(CONNECTION_CLASS)) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
        }
        return false;
    }
}
