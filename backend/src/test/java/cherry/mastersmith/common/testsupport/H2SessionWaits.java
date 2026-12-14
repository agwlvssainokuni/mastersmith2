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
package cherry.mastersmith.common.testsupport;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 組み込みの H2 で、ある文が実行中のまま（行の排他の確定を待っている）であることや、別の接続の待ち（排他の待ち）が始まったことを、
 * 上限の時間つきで確かめるテストの手伝い。
 *
 * <p>H2 のセッションの一覧（{@code INFORMATION_SCHEMA.SESSIONS}）の実行中の文（{@code EXECUTING_STATEMENT}）と待ちの相手
 * （{@code BLOCKER_ID}）を見回す。合否は経過の時間ではなく、文が実行中になったか・待ちに入ったかで決める。
 *
 * <ul>
 *   <li>{@link #awaitExecuting}・{@link #awaitBlocked(String, String, Duration, BooleanSupplier)}: 別の接続から、絞り込みに合う文を
 *       {@link Thread#onSpinWait()} で見回す（消した V8 の移行のテストにあった待ちの確かめを、引数で渡す形に書き直したもの。もとは
 *       {@code auth/testsupport} に置いていた）
 *   <li>{@link #awaitAnyBlocked(String, Duration)}: 待ちに入った接続が 1 本以上あることを、短い一定の間隔で見回す（Intent
 *       261114-internal-db-postgresql の U2。もとは {@code common/testsupport/H2BlockedSessions} の {@code awaitBlocked}）
 *   <li>{@link #otherSessionExecuting(JdbcTemplate, String)}: アプリの DataSource から、自分以外のセッションで絞り込みに合う文が
 *       実行中かを1回だけ調べる（機能ごとの待ち合わせの口が使う。{@link RowLockWaitBarrier}）
 * </ul>
 *
 * <p>URL を受け取る口の接続の資格情報は、テストの内部DB の既定（利用者 {@code sa}、パスワードは空）を使う。
 */
public final class H2SessionWaits {

    /** テストの内部DB の利用者。 */
    private static final String USER = "sa";

    /** テストの内部DB のパスワード（空）。 */
    private static final String PASSWORD = "";

    private static final String EXECUTING =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.SESSIONS" + " WHERE LOWER(EXECUTING_STATEMENT) LIKE LOWER(?)";

    private static final String BLOCKED = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.SESSIONS"
            + " WHERE LOWER(EXECUTING_STATEMENT) LIKE LOWER(?) AND BLOCKER_ID IS NOT NULL";

    /** 待ちに入った接続の数を数える問い合わせ。 */
    private static final String COUNT_BLOCKED =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.SESSIONS WHERE BLOCKER_ID IS NOT NULL";

    /** 自分以外のセッションで、絞り込みに合う文が実行中の数を数える問い合わせ。 */
    private static final String OTHER_EXECUTING =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.SESSIONS WHERE LOWER(EXECUTING_STATEMENT) LIKE ?"
                    + " AND SESSION_ID <> SESSION_ID()";

    /** {@link #awaitAnyBlocked(String, Duration)} で調べる間隔。 */
    private static final Duration POLL_INTERVAL = Duration.ofMillis(10);

    private H2SessionWaits() {}

    /**
     * 待ちに入った接続が現れるまで、上限つきで待つ（文は絞り込まない）。
     *
     * <p>待つのは「待ちに入った接続が 1 本以上ある」ことだけで、上限を超えても入らなければ {@link AssertionError} にする。調べる
     * 間隔は短い一定の時間で、合否は経過の時間ではなく、待ちに入ったかで決める。
     *
     * @param url 接続の URL（{@code TestDatabase.url(dir)} の値）
     * @param limit 待つ上限
     * @throws SQLException 調べられなかったとき
     * @throws AssertionError 上限までに待ちに入った接続が現れなかったとき
     */
    public static void awaitAnyBlocked(String url, Duration limit) throws SQLException {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(limit, "limit");
        long deadline = System.nanoTime() + limit.toNanos();
        try (Connection connection = DriverManager.getConnection(url, USER, PASSWORD);
                Statement statement = connection.createStatement()) {
            while (true) {
                try (ResultSet rows = statement.executeQuery(COUNT_BLOCKED)) {
                    rows.next();
                    if (rows.getInt(1) > 0) {
                        return;
                    }
                }
                if (System.nanoTime() - deadline > 0) {
                    throw new AssertionError("待ちに入った接続が上限の時間までに現れなかった: " + limit);
                }
                LockSupport.parkNanos(POLL_INTERVAL.toNanos());
            }
        }
    }

    /**
     * 自分以外のセッションで、絞り込みに合う文が実行中かを1回だけ調べる（待たない）。
     *
     * <p>絞り込みは引数で渡す（文の中に書くと、この問い合わせ自身の文が絞り込みに当たってしまうため）。自分のセッションは除く
     * （Intent 260930-user-admin の B4 で直した）。
     *
     * @param jdbc 内部DB（アプリの DataSource）
     * @param statementPattern 実行中の文の絞り込み（{@code LIKE} の型。小文字で書く）
     * @return 1 件以上あれば真
     */
    public static boolean otherSessionExecuting(JdbcTemplate jdbc, String statementPattern) {
        Integer count = jdbc.queryForObject(OTHER_EXECUTING, Integer.class, statementPattern);
        return count != null && count > 0;
    }

    /**
     * 絞り込みに合う文が実行中になるまで、上限の時間つきで待つ。
     *
     * <p>待っている側（排他の確定を待つはずの処理）が先に終わったとき、または上限の時間を過ぎても実行中にならなかったときは、
     * 何を待っていたか（絞り込みの文字だけ）を書いた {@link AssertionError} で失敗にする。
     *
     * @param url 接続の URL（{@code TestDatabase.url(dir)} の値）
     * @param statementPattern 実行中の文の絞り込み（{@code LIKE} の型。大文字・小文字をそろえて比べる）
     * @param timeout 上限の時間
     * @param waiterDone 待っている側が終わったかの判定（例: {@code future::isDone}）
     * @throws SQLException セッションの一覧を読めなかったとき
     */
    public static void awaitExecuting(String url, String statementPattern, Duration timeout, BooleanSupplier waiterDone)
            throws SQLException {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(statementPattern, "statementPattern");
        Objects.requireNonNull(timeout, "timeout");
        Objects.requireNonNull(waiterDone, "waiterDone");
        long deadline = System.nanoTime() + timeout.toNanos();
        try (Connection observer = DriverManager.getConnection(url, USER, PASSWORD);
                PreparedStatement executing = observer.prepareStatement(EXECUTING)) {
            executing.setString(1, statementPattern);
            while (System.nanoTime() < deadline) {
                if (waiterDone.getAsBoolean()) {
                    throw new AssertionError("待っている側が待ちに入らずに終わった（絞り込み: " + statementPattern + "）");
                }
                if (countExecuting(executing) > 0) {
                    return;
                }
                Thread.onSpinWait();
            }
        }
        throw new AssertionError("上限の時間 " + timeout + " のうちに文が実行中にならなかった（絞り込み: " + statementPattern + "）");
    }

    /**
     * 絞り込みに合う文が、ほかのセッションの排他を待って止まるまで（{@code BLOCKER_ID} が入るまで）、上限の時間つきで待つ。
     *
     * <p>{@link #awaitExecuting} は文が実行中になった時点で戻るため、1つの文が行を順に排他していく途中（まだ前の行を取って
     * いない間）にも戻りうる。こちらは、その文が排他を持たれた行に着いて待ちに入った後に戻るため、それより前の行の排他は
     * 取り終えている（Intent 261108-ci-checks-release で、結合テストを並べた CI で {@code UserRowLockRepositoryIT} が
     * 落ちたのを受けて足した）。
     *
     * @param url 接続の URL（{@code TestDatabase.url(dir)} の値）
     * @param statementPattern 実行中の文の絞り込み（{@code LIKE} の型。大文字・小文字をそろえて比べる）
     * @param timeout 上限の時間
     * @param waiterDone 待っている側が終わったかの判定（例: {@code future::isDone}）
     * @throws SQLException セッションの一覧を読めなかったとき
     */
    public static void awaitBlocked(String url, String statementPattern, Duration timeout, BooleanSupplier waiterDone)
            throws SQLException {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(statementPattern, "statementPattern");
        Objects.requireNonNull(timeout, "timeout");
        Objects.requireNonNull(waiterDone, "waiterDone");
        long deadline = System.nanoTime() + timeout.toNanos();
        try (Connection observer = DriverManager.getConnection(url, USER, PASSWORD);
                PreparedStatement blocked = observer.prepareStatement(BLOCKED)) {
            blocked.setString(1, statementPattern);
            while (System.nanoTime() < deadline) {
                if (waiterDone.getAsBoolean()) {
                    throw new AssertionError("待っている側が待ちに入らずに終わった（絞り込み: " + statementPattern + "）");
                }
                if (countExecuting(blocked) > 0) {
                    return;
                }
                Thread.onSpinWait();
            }
        }
        throw new AssertionError("上限の時間 " + timeout + " のうちに文が排他を待って止まらなかった（絞り込み: " + statementPattern + "）");
    }

    private static int countExecuting(PreparedStatement executing) throws SQLException {
        try (ResultSet rows = executing.executeQuery()) {
            rows.next();
            return rows.getInt(1);
        }
    }
}
