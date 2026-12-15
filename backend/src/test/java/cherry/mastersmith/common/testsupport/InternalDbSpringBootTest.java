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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.annotation.AliasFor;
import org.springframework.test.context.ContextCustomizerFactories;

/**
 * クラスごとに一時ディレクトリの組み込みの H2 を内部DB にして、アプリを起動する結合テストの注釈。
 *
 * <p>{@code @SpringBootTest} と、これまで各クラスに書いていた {@code @TempDir static Path} ＋ {@code @DynamicPropertySource}
 * （{@link TestDatabase#register}）の組をまとめたもの（{@link IsolatedInternalDatabase}）。クラスごとに別の内部DB を使うため、起動の
 * 文脈はクラスの間で使い回されない（これまでと同じ）。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SpringBootTest
@ExtendWith(IsolatedInternalDatabase.Cleanup.class)
@ContextCustomizerFactories(IsolatedInternalDatabase.CustomizerFactory.class)
public @interface InternalDbSpringBootTest {

    /** パスワードのハッシュの計算を軽くする設定（bcrypt の cost 4）。 */
    String FAST_BCRYPT = "mastersmith.auth.password.bcrypt-cost=4";

    /**
     * Web の環境（{@link SpringBootTest#webEnvironment()}）。
     *
     * @return Web の環境
     */
    @AliasFor(annotation = SpringBootTest.class)
    SpringBootTest.WebEnvironment webEnvironment() default SpringBootTest.WebEnvironment.MOCK;

    /**
     * 足す設定（{@link SpringBootTest#properties()}）。
     *
     * @return {@code key=value} の形の設定
     */
    @AliasFor(annotation = SpringBootTest.class)
    String[] properties() default {};
}
