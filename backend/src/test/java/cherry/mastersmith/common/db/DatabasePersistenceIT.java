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
package cherry.mastersmith.common.db;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.MastersmithApplication;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import jakarta.persistence.EntityManagerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;

/** 内部DB（組み込みの H2）の接続とスキーマの変更の結合テスト（FR1.2、BR2.1〜BR2.3）。 */
@ExtendWith(OutputCaptureExtension.class)
class DatabasePersistenceIT {

    @TempDir
    Path tempDir;

    private static ConfigurableApplicationContext start(String url, String... extraArgs) {
        String[] args = new String[extraArgs.length + 2];
        args[0] = "--spring.datasource.url=" + url;
        args[1] = "--server.port=0";
        System.arraycopy(extraArgs, 0, args, 2, extraArgs.length);
        return new SpringApplicationBuilder(MastersmithApplication.class).run(args);
    }

    @Test
    @DisplayName("default datasource is an embedded H2 database stored in a file without network access")
    void defaultDatasourceIsEmbeddedFileDatabase() throws IOException {
        MockEnvironment environment = new MockEnvironment();
        List<PropertySource<?>> sources =
                new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yaml"));
        sources.forEach(source -> environment.getPropertySources().addLast(source));

        String url = environment.getProperty("spring.datasource.url");

        // 停止時の詰め直し（DEFRAG_ALWAYS=TRUE）は Build and Test からの戻し Loop-back 1（U4-STORAGE）で足した。
        assertThat(url).isEqualTo("jdbc:h2:file:./data/mastersmith;DEFRAG_ALWAYS=TRUE");
        assertThat(url).doesNotContainIgnoringCase("AUTO_SERVER").doesNotContainIgnoringCase("tcp");
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
        assertThat(environment.getProperty("spring.jpa.open-in-view")).isEqualTo("false");
        assertThat(environment.getProperty("spring.h2.console.enabled")).isEqualTo("false");
    }

    /**
     * 再起動の後もデータが残る。2巡目 段1で、起動の確かめ3つ（もとの {@code #flywayAppliesBaseline}・
     * {@code #startsWithHibernateValidation}・{@code #connectionSettingSwitchesDatabase}）を、このテストの最初の起動に寄せた（どれも
     * 起動したアプリを1回見るだけの確かめで、アプリを別に起動していた）。接続の設定だけで別の H2 に向くことは、起動ごとに設定した
     * 置き場に H2 のファイルができること（このテストと {@link #passwordIsNotLogged(CapturedOutput)}）で見る。
     */
    @Test
    @DisplayName("data written before a restart is still present after the context is recreated,"
            + " and the first start applies the U1 baseline, validates the schema and uses the configured file")
    void dataSurvivesRestart() {
        Path dir = tempDir.resolve("persist");
        String url = TestDatabase.url(dir);

        try (ConfigurableApplicationContext context = start(url)) {
            JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            // Flyway が U1 の基準線を成功で当てる（後の単位の V2 以降も並ぶため、件数ではなく V1 と失敗の無いことを見る）。
            List<Map<String, Object>> rows = jdbc.queryForList(
                    "SELECT \"version\", \"success\" FROM \"flyway_schema_history\" WHERE \"version\" IS NOT NULL");
            assertThat(rows).contains(Map.of("version", "1", "success", true));
            assertThat(jdbc.queryForObject(
                            "SELECT COUNT(*) FROM \"flyway_schema_history\" WHERE NOT \"success\"", Integer.class))
                    .isZero();
            // スキーマを作らず、Hibernate の検証で起動する。
            assertThat(context.getBean(EntityManagerFactory.class).isOpen()).isTrue();
            assertThat(context.getEnvironment().getProperty("spring.jpa.hibernate.ddl-auto"))
                    .isEqualTo("validate");
            jdbc.execute("CREATE TABLE test_persistence (id INT PRIMARY KEY, label VARCHAR(50))");
            jdbc.update("INSERT INTO test_persistence (id, label) VALUES (?, ?)", 1, "再起動の前に書いた値");
        }
        assertThat(Files.exists(dir.resolve("mastersmith.mv.db")))
                .as("接続の設定の置き場に H2 のファイルができる")
                .isTrue();

        try (ConfigurableApplicationContext context = start(url)) {
            JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            String label = jdbc.queryForObject("SELECT label FROM test_persistence WHERE id = 1", String.class);
            assertThat(label).isEqualTo("再起動の前に書いた値");
            jdbc.execute("DROP TABLE test_persistence");
        }
    }

    @Test
    @DisplayName("configured database password never appears in the log output")
    void passwordIsNotLogged(CapturedOutput output) {
        String password = TestDatabase.randomSecret();

        try (ConfigurableApplicationContext context =
                start(TestDatabase.url(tempDir.resolve("secret")), "--spring.datasource.password=" + password)) {
            JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            assertThat(jdbc.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
        }
        assertThat(Files.exists(tempDir.resolve("secret").resolve("mastersmith.mv.db")))
                .as("接続の設定だけで、別の置き場の H2 に向く")
                .isTrue();

        // 起動の途中（DB の接続の開始）のログまで捕まえたうえで、パスワードが出ていないことを確かめる。
        assertThat(output.getOut()).contains("mastersmith-db - Start completed");
        JsonLogRecords.assertContainsNoSecret(output.getAll(), password);
    }
}
