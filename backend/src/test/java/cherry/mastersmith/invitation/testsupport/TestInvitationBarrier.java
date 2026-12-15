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
package cherry.mastersmith.invitation.testsupport;

import cherry.mastersmith.common.testsupport.RowLockWaitBarrier;
import cherry.mastersmith.invitation.service.InvitationBarrier;
import java.time.Duration;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * 招待と登録の完了の同時の操作を確実に重ねるテストの待ち合わせの口（{@code reliability-design.md} 2.3・3節）。上限の時間つきで待ち、
 * 実時刻の sleep に頼らない。
 *
 * <ul>
 *   <li>{@link #insertTogether(int)}: 次の招待の追記の直前で、指定した数の要求がそろうまで待たせる（同時の招待）
 *   <li>{@link #whileLocked(Callable)}: 次に行の排他を得た直後に、渡した操作を別のスレッドで始め、その操作が行の排他の待ちに入る
 *       （H2 のセッションの一覧で、自分以外のセッションの排他の読み取りの文が実行中になる）か終わるまで待ってから、元の操作を続ける。
 *       続けた時点で別の操作が待ちに入っていたかは {@link #secondDoneAtRelease()} で確かめる
 * </ul>
 *
 * <p>セッションの一覧の絞り込みは引数で渡し、自分のセッションを除く（Intent 260930-user-admin の B4 で直した）。直す前は絞り込みを
 * 文の中に書いていたため、一覧を読む問い合わせ自身の文が絞り込みに当たり、別の操作が待ちに入る前でも常に真になっていた。行の排他の
 * 待ち合わせの仕組みは {@link RowLockWaitBarrier} に置く。
 */
public class TestInvitationBarrier implements InvitationBarrier {

    /** 待ち合わせの上限（秒）。 */
    public static final long TIMEOUT_SECONDS = 20;

    private final AtomicReference<CyclicBarrier> insertBarrier = new AtomicReference<>();

    private final RowLockWaitBarrier<Long> lockBarrier;

    /**
     * 作る。
     *
     * @param dataSource 内部DB（セッションの一覧を読むため）
     */
    public TestInvitationBarrier(DataSource dataSource) {
        this.lockBarrier = new RowLockWaitBarrier<>(
                dataSource, "%from invitations%for update%", Duration.ofSeconds(TIMEOUT_SECONDS));
    }

    /**
     * 次の招待の追記の直前で、指定した数の要求をそろえる。
     *
     * @param parties そろえる要求の数
     */
    public void insertTogether(int parties) {
        insertBarrier.set(new CyclicBarrier(parties));
    }

    /**
     * 次に行の排他を得た直後に、別のスレッドで行う操作を決める。
     *
     * @param <T> 操作の結果の型
     * @param action 操作
     * @return 操作の結果（元の操作の後に得る）
     */
    public <T> CompletableFuture<T> whileLocked(Callable<T> action) {
        return lockBarrier.armForAny(action);
    }

    /**
     * 元の操作を続けた時点で、別の操作がもう終わっていたかを返す（待ちに入っていたことの確かめに使う）。
     *
     * @return 終わっていたら真、待ちに入っていたら偽、待ち合わせが起きていなければ null
     */
    public Boolean secondDoneAtRelease() {
        return lockBarrier.secondDoneAtRelease();
    }

    /** 待ち合わせの設定を消す。 */
    public void reset() {
        insertBarrier.set(null);
        lockBarrier.reset();
    }

    @Override
    public void beforeInsert() {
        CyclicBarrier barrier = insertBarrier.get();
        if (barrier == null) {
            return;
        }
        try {
            barrier.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (BrokenBarrierException | TimeoutException e) {
            throw new IllegalStateException("同時の招待がそろわなかった", e);
        } finally {
            insertBarrier.compareAndSet(barrier, null);
        }
    }

    @Override
    public void afterLock(long invitationId) {
        lockBarrier.arrive(invitationId, () -> "別の操作が行の排他の待ちに入らなかった");
    }

    /** テストで差し替える設定。 */
    @TestConfiguration(proxyBeanMethods = false)
    public static class Config {

        /**
         * 本番の何もしない待ち合わせの口の代わりに使う。
         *
         * @param dataSource 内部DB
         * @return 待ち合わせの口
         */
        @Bean
        @Primary
        public TestInvitationBarrier testInvitationBarrier(DataSource dataSource) {
            return new TestInvitationBarrier(dataSource);
        }
    }
}
