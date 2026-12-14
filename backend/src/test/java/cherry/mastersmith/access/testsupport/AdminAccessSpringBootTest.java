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
package cherry.mastersmith.access.testsupport;

import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.AliasFor;
import org.springframework.test.context.TestPropertySource;

/**
 * アクセス制御の結合テストの注釈。
 *
 * <p>{@link InternalDbSpringBootTest}（クラスごとの一時の内部DB）を、実際の口（{@code RANDOM_PORT}）で起動し、パスワードのハッシュの
 * 計算を軽くし（{@link InternalDbSpringBootTest#FAST_BCRYPT}）、{@link AdminAccessTestConfig} を取り込む。ほかの設定の取り込みは、クラスに
 * {@code @Import} を足す。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@InternalDbSpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = InternalDbSpringBootTest.FAST_BCRYPT)
@Import(AdminAccessTestConfig.class)
public @interface AdminAccessSpringBootTest {

    /**
     * 足す設定（{@link SpringBootTest#properties()}）。
     *
     * @return {@code key=value} の形の設定
     */
    @AliasFor(annotation = InternalDbSpringBootTest.class)
    String[] properties() default {};
}
