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
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 操作の区分と鍵で決めた待ち合わせの点で、操作を止める・通ったことを知らせるテスト用の部品の土台（{@code reliability-design.md} 2.1 の
 * 4つの点・4.2、{@code team.md} の「重なりはスレッドの数に頼らず待ち合わせで確実に作る」）。グループ・ロールの待ち合わせの口
 * （{@code TestGroupBarrier}・{@code TestRoleBarrier}）が、本番の口を実装する中から {@link #pass(Point, Object, String)} を呼ぶ。
 *
 * <ul>
 *   <li>{@link #hold(Point, Object, String)}: 点に最初に来た1件を止め、{@link Gate#release()} まで放さない
 *   <li>{@link #signal(Point, Object, String)}: 点を通ったことを知らせる（止めない）
 * </ul>
 *
 * <p>どの待ちにも上限 {@link #WAIT_LIMIT} を置き、上限に届いたらテストの作りの誤りとして例外にする。鍵の決まりは機能ごとの口に書く。
 *
 * @param <O> 操作の区分の型
 */
public abstract class OperationGateBarrier<O> {

    /** 待ちの上限（テストの作りの誤りを見つけるための長めの値）。 */
    public static final Duration WAIT_LIMIT = Duration.ofSeconds(20);

    /** 待ち合わせの点。 */
    public enum Point {
        /** 排他の直前。 */
        BEFORE_LOCK,
        /** 排他の直後。 */
        AFTER_LOCK,
        /** 判定の後、書き込みの前。 */
        AFTER_CHECK,
        /** 書き込みと flush の後、確定の前。 */
        AFTER_WRITE
    }

    /** 止める点（最初に来た1件だけを止める）。 */
    public static final class Gate {

        private final Point point;

        private final Object operation;

        private final String key;

        private final AtomicBoolean taken = new AtomicBoolean();

        private final CountDownLatch arrived = new CountDownLatch(1);

        private final CountDownLatch released = new CountDownLatch(1);

        /** 点に来て止まったスレッド（来る前は null。記録だけで、止める・通すの振る舞いには使わない）。 */
        private volatile Thread arrivedThread;

        private Gate(Point point, Object operation, String key) {
            this.point = point;
            this.operation = operation;
            this.key = key;
        }

        /**
         * 止めた操作が点に来るまで待つ。
         *
         * @throws IllegalStateException 上限までに来なかったとき
         */
        public void awaitArrival() {
            await(arrived, "止める点に操作が来なかった: " + point + " " + operation + " " + key);
        }

        /** 止めた操作を放す。 */
        public void release() {
            released.countDown();
        }

        /**
         * 点に来て止まったスレッドを返す（Intent 261016-business-data-views の U5、{@code logical-components.md} 4.3）。
         *
         * @return 止まったスレッド。まだ来ていなければ null
         */
        public Thread arrivedThread() {
            return arrivedThread;
        }

        private boolean matches(Point point, Object operation, String key) {
            return this.point == point && this.operation == operation && this.key.equals(key);
        }
    }

    /** 通ったことの知らせ。 */
    public static final class Signal {

        private final Point point;

        private final Object operation;

        private final String key;

        private final CountDownLatch passed = new CountDownLatch(1);

        /** 最初に点を通ったスレッド（通る前は null。最初の1回だけを記録する）。 */
        private final AtomicReference<Thread> passedThread = new AtomicReference<>();

        private Signal(Point point, Object operation, String key) {
            this.point = point;
            this.operation = operation;
            this.key = key;
        }

        /**
         * 点を通るまで待つ。
         *
         * @throws IllegalStateException 上限までに通らなかったとき
         */
        public void awaitPassed() {
            await(passed, "点を通らなかった: " + point + " " + operation + " " + key);
        }

        /**
         * 最初に点を通ったスレッドを返す（Intent 261016-business-data-views の U5、{@code logical-components.md} 4.3）。
         *
         * @return 最初に通ったスレッド。まだ通っていなければ null
         */
        public Thread passedThread() {
            return passedThread.get();
        }

        private boolean matches(Point point, Object operation, String key) {
            return this.point == point && this.operation == operation && this.key.equals(key);
        }
    }

    private final List<Gate> gates = new CopyOnWriteArrayList<>();

    private final List<Signal> signals = new CopyOnWriteArrayList<>();

    /**
     * 点に最初に来た1件を止める。
     *
     * @param point 点
     * @param operation 操作の区分
     * @param key 鍵
     * @return 止める点
     */
    public Gate hold(Point point, O operation, String key) {
        Gate gate = new Gate(point, operation, key);
        gates.add(gate);
        return gate;
    }

    /**
     * 点を通ったことを知らせる。
     *
     * @param point 点
     * @param operation 操作の区分
     * @param key 鍵
     * @return 知らせ
     */
    public Signal signal(Point point, O operation, String key) {
        Signal signal = new Signal(point, operation, key);
        signals.add(signal);
        return signal;
    }

    /** すべての止める点を放し、設定を消す。 */
    public void reset() {
        gates.forEach(Gate::release);
        gates.clear();
        signals.clear();
    }

    /**
     * 操作が点に来たことを受ける。当たる知らせをすべて通し、当たる止める点のうち最初の1つで止まる（放されるまで戻らない）。
     *
     * @param point 点
     * @param operation 操作の区分
     * @param key 鍵
     */
    protected final void pass(Point point, O operation, String key) {
        for (Signal signal : signals) {
            if (signal.matches(point, operation, key)) {
                signal.passedThread.compareAndSet(null, Thread.currentThread());
                signal.passed.countDown();
            }
        }
        for (Gate gate : gates) {
            if (gate.matches(point, operation, key) && gate.taken.compareAndSet(false, true)) {
                gate.arrivedThread = Thread.currentThread();
                gate.arrived.countDown();
                await(gate.released, "止めた操作が放されなかった: " + point + " " + operation + " " + key);
                return;
            }
        }
    }

    private static void await(CountDownLatch latch, String message) {
        try {
            if (!latch.await(WAIT_LIMIT.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new IllegalStateException(message);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(message, e);
        }
    }
}
