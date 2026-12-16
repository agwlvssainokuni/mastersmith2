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
package cherry.mastersmith.config;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.TestHikariMbeansEnvironmentPostProcessor;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;

/**
 * アプリを止めずに内部DB を詰め直すための HikariCP の設定の確かめ（Intent 260925-storage-memory-fixes の FR1.1）。
 *
 * <p>運用の道具（{@code docker/hikari-pool.sh}）は、プールの MBean の標準の操作（一時停止・接続の破棄・再開）と、接続先の
 * {@code DEFRAG_ALWAYS=TRUE} に頼る。どれかの設定が消えると詰め直せなくなるため、{@code application.yaml} の値を確かめる。
 * MBean の名前に入るプールの名前（{@code mastersmith-db}）は {@code DataSourcePoolIT#defaultPoolHands30ConnectionsAtOnce} が起動した
 * アプリで、接続先の {@code DEFRAG_ALWAYS=TRUE} は {@code DatabasePersistenceIT#defaultDatasourceIsEmbeddedFileDatabase} が確かめる。
 * あわせて、テストの既定で MBean の登録を無効にする補助（{@link TestHikariMbeansEnvironmentPostProcessor}）の動きと、接続の数の上限の
 * 環境変数での上書き（2巡目 段1で {@code DataSourcePoolIT} から移した）を確かめる。
 */
class HikariJmxSettingsTest {

    private MockEnvironment environment;

    @BeforeEach
    void loadApplicationYaml() throws IOException {
        environment = new MockEnvironment();
        List<PropertySource<?>> sources =
                new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yaml"));
        sources.forEach(source -> environment.getPropertySources().addLast(source));
    }

    @Test
    @DisplayName("application.yaml registers the pool MBeans and allows pool suspension")
    void registersMbeansAndAllowsSuspension() {
        assertThat(environment.getProperty("spring.datasource.hikari.register-mbeans", Boolean.class))
                .isTrue();
        assertThat(environment.getProperty("spring.datasource.hikari.allow-pool-suspension", Boolean.class))
                .isTrue();
    }

    /**
     * 接続の数の上限は {@code ${MASTERSMITH_DB_MAXIMUM_POOL_SIZE:30}} で、同じ名前の値で上書きできる（FR1.1、FR1.2。Spring は環境変数と
     * 起動の引数を同じ名前で引く）。置き換えた値が Hikari に渡ることは、同じ設定の既定の値（30）を {@code DataSourcePoolIT} が起動した
     * アプリで確かめる。
     */
    @Test
    @DisplayName("MASTERSMITH_DB_MAXIMUM_POOL_SIZE overrides the maximum pool size")
    void maximumPoolSizeCanBeOverridden() {
        assertThat(environment.getProperty("spring.datasource.hikari.maximum-pool-size", Integer.class))
                .isEqualTo(30);

        environment.setProperty("MASTERSMITH_DB_MAXIMUM_POOL_SIZE", "12");

        assertThat(environment.getProperty("spring.datasource.hikari.maximum-pool-size", Integer.class))
                .isEqualTo(12);
    }

    @Test
    @DisplayName("the test fixture disables MBean registration by default")
    void testFixtureDisablesMbeansByDefault() {
        new TestHikariMbeansEnvironmentPostProcessor().postProcessEnvironment(environment, null);

        assertThat(environment.getProperty(TestHikariMbeansEnvironmentPostProcessor.REGISTER_MBEANS, Boolean.class))
                .isFalse();
    }

    @Test
    @DisplayName("the test fixture keeps the application setting when it is switched off")
    void testFixtureCanBeSwitchedOff() {
        environment.setProperty(TestHikariMbeansEnvironmentPostProcessor.DISABLE, "false");

        new TestHikariMbeansEnvironmentPostProcessor().postProcessEnvironment(environment, null);

        assertThat(environment.getProperty(TestHikariMbeansEnvironmentPostProcessor.REGISTER_MBEANS, Boolean.class))
                .isTrue();
    }
}
