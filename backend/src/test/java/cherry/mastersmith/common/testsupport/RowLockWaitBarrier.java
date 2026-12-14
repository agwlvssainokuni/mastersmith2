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

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 1つ目の操作が行を排他した直後（または排他して数える直前）に、2つ目の操作を別のスレッドで始め、2つ目が行の排他の待ちに入るか終わる
 * まで待ってから1つ目を続ける、テストの待ち合わせの仕組み（Intent 260930-user-admin の U3、BR3.6、{@code reliability-design.md}
 * 3節・6節）。機能ごとの待ち合わせの口（{@code TestLoginAttemptBarrier}・{@code TestUserAdminBarrier}・
 * {@code TestInvitationBarrier}）が、本番の口の差し替えの中から使う。
 *
 * <p>2つ目が待ちに入ったかは、H2 のセッションの一覧で、自分以外のセッションの排他の読み取りの文（{@code statementPattern}）が
 * 実行中になったかで確かめる（{@link H2SessionWaits#otherSessionExecuting}）。1つ目を止めておく時間の上限を過ぎたら、渡した文で
 * 失敗にする。sleep に頼らない。
 *
 * @param <K> 待ち合わせを起こす相手を見分ける鍵の型（利用者 ID、操作の区分と対象など）
 */
public final class RowLockWaitBarrier<K> {

    private final AtomicReference<Armed<K>> armed = new AtomicReference<>();

    private final ExecutorService executor = Executors.newCachedThreadPool();

    private final JdbcTemplate jdbc;

    private final String statementPattern;

    private final Duration holdLimit;

    private volatile Boolean secondDoneAtRelease;

    /**
     * 作る。
     *
     * @param dataSource 内部DB（セッションの一覧を読むため）
     * @param statementPattern 2つ目が待ちに入ったときに実行中になる文の絞り込み（{@code LIKE} の型。小文字で書く）
     * @param holdLimit 1つ目を止めておく時間の上限
     */
    public RowLockWaitBarrier(DataSource dataSource, String statementPattern, Duration holdLimit) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.statementPattern = Objects.requireNonNull(statementPattern, "statementPattern");
        this.holdLimit = Objects.requireNonNull(holdLimit, "holdLimit");
    }

    /**
     * 次に、鍵が等しい1つ目が待ち合わせの点に来たら、別のスレッドで2つ目の操作を始めるように決める。
     *
     * @param <T> 2つ目の結果の型
     * @param key 1つ目の鍵
     * @param second 2つ目の操作
     * @return 2つ目の結果
     */
    public <T> CompletableFuture<T> arm(K key, Callable<T> second) {
        Objects.requireNonNull(key, "key");
        return arm(key::equals, second);
    }

    /**
     * 次に、どの1つ目でも待ち合わせの点に来たら、別のスレッドで2つ目の操作を始めるように決める。
     *
     * @param <T> 2つ目の結果の型
     * @param second 2つ目の操作
     * @return 2つ目の結果
     */
    public <T> CompletableFuture<T> armForAny(Callable<T> second) {
        return arm(key -> true, second);
    }

    private <T> CompletableFuture<T> arm(Predicate<K> matches, Callable<T> second) {
        CompletableFuture<T> result = new CompletableFuture<>();
        secondDoneAtRelease = null;
        armed.set(new Armed<>(matches, () -> {
            try {
                result.complete(second.call());
            } catch (Exception | Error e) {
                result.completeExceptionally(e);
            }
            return null;
        }));
        return result;
    }

    /**
     * 1つ目を続けた時点で、2つ目がもう終わっていたかを返す。
     *
     * @return 終わっていたら真、待ちに入っていたら偽、待ち合わせが起きていなければ null
     */
    public Boolean secondDoneAtRelease() {
        return secondDoneAtRelease;
    }

    /** 待ち合わせの設定を消す。 */
    public void reset() {
        armed.set(null);
        secondDoneAtRelease = null;
    }

    /**
     * 1つ目が待ち合わせの点に来たことを知らせる。決めた鍵に当たれば2つ目を別のスレッドで始め、2つ目が行の排他の待ちに入るか終わる
     * まで待つ。当たらなければ何もしない。
     *
     * @param key 1つ目の鍵
     * @param timeoutMessage 上限の時間のうちに2つ目が待ちに入らなかったときの文（何を待っていたかを書く）
     * @throws IllegalStateException 上限の時間のうちに2つ目が待ちに入らず、終わりもしなかったとき
     */
    public void arrive(K key, Supplier<String> timeoutMessage) {
        Armed<K> current = armed.get();
        if (current == null || !current.matches().test(key)) {
            return;
        }
        if (!armed.compareAndSet(current, null)) {
            return;
        }
        Future<?> future = executor.submit(current.action());
        long deadline = System.nanoTime() + holdLimit.toNanos();
        while (System.nanoTime() < deadline) {
            if (future.isDone()) {
                secondDoneAtRelease = true;
                return;
            }
            if (H2SessionWaits.otherSessionExecuting(jdbc, statementPattern)) {
                secondDoneAtRelease = false;
                return;
            }
            Thread.onSpinWait();
        }
        throw new IllegalStateException(timeoutMessage.get());
    }

    private record Armed<K>(Predicate<K> matches, Callable<?> action) {}
}
