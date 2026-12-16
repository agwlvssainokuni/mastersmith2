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
package cherry.mastersmith.auth.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.user.service.PasswordProperties;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

/**
 * 認証の設定の既定値と、範囲外の値で起動が止まることの単体テスト（NFR6.3、BR3.7）。
 *
 * <p>2巡目 段1で、アプリ全体を起動していた {@code AuthSettingsIT#defaults}・{@code #outOfRange} をここへ移した。判定は設定の型
 * （{@link AuthProperties}・{@link PasswordProperties}）の {@code @DefaultValue} と Bean Validation だけで決まり、内部DB・Web は
 * 関わらないため、アプリと同じ {@code application.yaml} を読ませた {@link ApplicationContextRunner} で設定の束ねだけを行う。範囲外の
 * 値は、アプリの起動と同じく設定の束ねの失敗で文脈が作れないこと（{@code hasFailed()}）で確かめる。変えた設定が効くこと（ロック）は
 * 内部DB を使うため {@code AuthSettingsIT} に残した。
 */
class AuthSettingsBindingTest {

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties({AuthProperties.class, PasswordProperties.class})
    static class PropertiesConfig {}

    /** アプリと同じ {@code application.yaml}（{@code ${環境変数:既定値}} の形）を、いちばん弱い設定として読む。 */
    private static PropertySource<?> applicationYaml() {
        try {
            return new YamlPropertySourceLoader()
                    .load("application", new ClassPathResource("application.yaml"))
                    .getFirst();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static ApplicationContextRunner runner() {
        return new ApplicationContextRunner()
                .withUserConfiguration(PropertiesConfig.class)
                .withInitializer(
                        context -> context.getEnvironment().getPropertySources().addLast(applicationYaml()));
    }

    @Test
    @DisplayName("the default settings are applied when nothing is configured")
    void defaults() {
        runner().run(context -> {
            assertThat(context).hasNotFailed();
            AuthProperties properties = context.getBean(AuthProperties.class);
            assertThat(properties.accessTokenTtl()).isEqualTo(Duration.ofMinutes(5));
            assertThat(properties.refreshTokenTtl()).isEqualTo(Duration.ofHours(24));
            assertThat(properties.lock().threshold()).isEqualTo(5);
            assertThat(properties.lock().duration()).isEqualTo(Duration.ofMinutes(30));
            assertThat(properties.refreshTokenCleanup().retention()).isEqualTo(Duration.ofDays(7));
        });
    }

    @ParameterizedTest
    @DisplayName("out-of-range values stop the startup")
    @ValueSource(
            strings = {
                "mastersmith.auth.lock.threshold=0",
                "mastersmith.auth.lock.duration=0s",
                "mastersmith.auth.access-token-ttl=0s",
                "mastersmith.auth.password.bcrypt-cost=32"
            })
    void outOfRange(String setting) {
        runner().withPropertyValues(setting).run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(BindValidationException.class);
        });
    }
}
