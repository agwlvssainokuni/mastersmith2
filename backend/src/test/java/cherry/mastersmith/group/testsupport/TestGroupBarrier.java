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
package cherry.mastersmith.group.testsupport;

import cherry.mastersmith.common.testsupport.OperationGateBarrier;
import cherry.mastersmith.group.domain.GroupOperation;
import cherry.mastersmith.group.service.GroupBarrier;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * グループの操作の待ち合わせの口のテスト用の部品（{@code reliability-design.md} 2.1 の4つの点・4.2、{@code team.md} の「重なりは
 * スレッドの数に頼らず待ち合わせで確実に作る」）。止める・知らせるの仕組みは {@link OperationGateBarrier} に置く。
 *
 * <ul>
 *   <li>{@link #hold(Point, Object, String)}: 点に最初に来た1件を止め、{@link Gate#release()} まで放さない
 *   <li>{@link #signal(Point, Object, String)}: 点を通ったことを知らせる（止めない）
 * </ul>
 *
 * <p>どの待ちにも上限 {@link #WAIT_LIMIT} を置き、上限に届いたらテストの作りの誤りとして例外にする。排他の前後の点の鍵はグループの ID
 * の文字列、ほかの点の鍵は {@link GroupBarrier} の決まり（名前の鍵、{@code <グループの ID>:<利用者 ID>}）。
 */
public class TestGroupBarrier extends OperationGateBarrier<GroupOperation> implements GroupBarrier {

    @Override
    public void beforeLock(GroupOperation operation, long groupId) {
        pass(Point.BEFORE_LOCK, operation, String.valueOf(groupId));
    }

    @Override
    public void afterLock(GroupOperation operation, long groupId) {
        pass(Point.AFTER_LOCK, operation, String.valueOf(groupId));
    }

    @Override
    public void afterCheck(GroupOperation operation, String key) {
        pass(Point.AFTER_CHECK, operation, key);
    }

    @Override
    public void afterWrite(GroupOperation operation, String key) {
        pass(Point.AFTER_WRITE, operation, key);
    }

    /** テストで差し替える設定。 */
    @TestConfiguration(proxyBeanMethods = false)
    public static class Config {

        /**
         * 本番の何もしない待ち合わせの口の代わりに使う。
         *
         * @return 待ち合わせの口
         */
        @Bean
        @Primary
        public TestGroupBarrier testGroupBarrier() {
            return new TestGroupBarrier();
        }
    }
}
