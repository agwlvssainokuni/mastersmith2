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

import java.sql.SQLException;
import org.slf4j.spi.LoggingEventBuilder;

/**
 * 対象DB の SQL の失敗の手がかり（SQLState・業者のエラーの番号・例外のクラスの名前）。例外のメッセージ・原因・行の値・識別子の名前を
 * 持たない（例外の文には入力の値が入りうるため）。失敗の値（{@code RowQueryFailure}・{@code RowWriteFailure}・
 * {@link TargetWriteFailure} など）と、それを出す診断の WARN が使う。
 *
 * <p>どの値も個人に関する値・秘密ではないため、{@code toString} は既定のまま（値をそのまま出す）。
 *
 * @param sqlState SQLState（無ければ null）
 * @param vendorCode 業者のエラーの番号（無ければ null）
 * @param exceptionClass 例外のクラスの名前（無ければ null）
 */
public record SqlDiagnosis(String sqlState, Integer vendorCode, String exceptionClass) {

    /** 手がかりが何も無い。 */
    public static final SqlDiagnosis NONE = new SqlDiagnosis(null, null, null);

    /**
     * JDBC の例外から作る。JDBC の例外が無ければ、SQLState と業者の番号を null にし、クラスの名前を代わりの例外から取る。
     *
     * @param sql JDBC の例外（無ければ null）
     * @param fallback JDBC の例外が無いときにクラスの名前を取る例外
     * @return 手がかり（クラスの名前は {@link Class#getName()}）
     */
    public static SqlDiagnosis of(SQLException sql, Throwable fallback) {
        return sql == null
                ? new SqlDiagnosis(null, null, fallback.getClass().getName())
                : new SqlDiagnosis(
                        sql.getSQLState(), sql.getErrorCode(), sql.getClass().getName());
    }

    /**
     * 3つのキー（{@code sqlState}・{@code vendorCode}・{@code exceptionClass}）を、値が null でもこの順に足す。
     *
     * @param log ログの組み立て
     * @return キーを足したログの組み立て
     */
    public LoggingEventBuilder addTo(LoggingEventBuilder log) {
        return log.addKeyValue("sqlState", sqlState)
                .addKeyValue("vendorCode", vendorCode)
                .addKeyValue("exceptionClass", exceptionClass);
    }

    /**
     * 3つのキー（{@code sqlState}・{@code vendorCode}・{@code exceptionClass}）のうち、値が null でないものだけをこの順に足す。
     *
     * @param log ログの組み立て
     * @return キーを足したログの組み立て
     */
    public LoggingEventBuilder addPresentTo(LoggingEventBuilder log) {
        LoggingEventBuilder result = log;
        if (sqlState != null) {
            result = result.addKeyValue("sqlState", sqlState);
        }
        if (vendorCode != null) {
            result = result.addKeyValue("vendorCode", vendorCode);
        }
        if (exceptionClass != null) {
            result = result.addKeyValue("exceptionClass", exceptionClass);
        }
        return result;
    }
}
