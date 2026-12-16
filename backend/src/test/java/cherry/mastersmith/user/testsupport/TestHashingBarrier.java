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
package cherry.mastersmith.user.testsupport;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * パスワードのハッシュの計算で待ち合わせられるパスワードのハッシュの仕組み（cost 4）。同じメールアドレスの2つの利用者の作成の重なりを、
 * 登録済みの確かめとハッシュの保存の間（ハッシュの計算）で確実に作る（{@code sleep} に頼らない）。
 *
 * <p>段4（テストの見直し）で、{@code UserCreationIT} の中にあった部品を、{@code UserSecretLeakIT} からも使えるようにここへ移した
 * （3巡目 伏せ字で {@code UserSecretLeakIT} を消し、今は {@code ApplicationSecretLeakIT} が使う）。
 * {@link #barrier(CyclicBarrier)} で待ち合わせを決めない限り、ハッシュの計算をそのまま元の仕組みに渡す。
 */
public class TestHashingBarrier implements PasswordEncoder {

    private final PasswordEncoder delegate = new BCryptPasswordEncoder(4);

    private volatile CyclicBarrier barrier;

    /**
     * 次からのハッシュの計算で待ち合わせる相手を決める。
     *
     * @param value 待ち合わせ（null なら待ち合わせない）
     */
    public void barrier(CyclicBarrier value) {
        this.barrier = value;
    }

    @Override
    public String encode(CharSequence rawPassword) {
        CyclicBarrier current = barrier;
        if (current != null) {
            try {
                current.await(20, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            } catch (BrokenBarrierException | TimeoutException e) {
                throw new IllegalStateException("待ち合わせが成り立たなかった", e);
            }
        }
        return delegate.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return delegate.matches(rawPassword, encodedPassword);
    }

    /** テストで差し替える設定。 */
    @TestConfiguration(proxyBeanMethods = false)
    public static class Config {

        /**
         * 本番のパスワードのハッシュの仕組みの代わりに使う。
         *
         * @return 待ち合わせられるハッシュの仕組み
         */
        @Bean
        @Primary
        public TestHashingBarrier testHashingBarrier() {
            return new TestHashingBarrier();
        }
    }
}
