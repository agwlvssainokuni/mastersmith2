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
package cherry.mastersmith.user.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.MastersmithApplication;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 初期管理者の自動作成の結合テスト（FR3.1〜FR3.4。組み込みの H2、既定の cost 12）。
 *
 * <p>2巡目 段1で、救済が要らない再起動を確かめていた {@code InitialAdminRescueIT#notNeeded} を {@link #createsOnce} の2回目の起動に
 * まとめ（1回目の起動の後にログインしてリフレッシュトークンを持たせ、2回目の起動で利用者の行とトークンが変わらないことを見る）、
 * 設定なしの起動（もとの {@code #startsWithoutSettings}）を消した。設定なし・設定の誤りのどちらも、設定の検査で止まって同じ WARN を
 * 出す1つの分岐（{@link InitialAdminInitializer} の検査）を通り、検査の理由ごとの確かめは {@code InitialAdminInitializerTest#invalidSettings}、
 * 実際の起動の WARN は {@link #invalidPassword} が確かめる。設定なしで起動できることは、初期管理者の設定を持たないほかの結合テストの
 * 起動のすべてが確かめる。
 */
@ExtendWith(OutputCaptureExtension.class)
class InitialAdminIT {

    @TempDir
    Path tempDir;

    private static ConfigurableApplicationContext start(Path dir, String... args) {
        String[] all = new String[args.length + 2];
        all[0] = "--spring.datasource.url=" + TestDatabase.url(dir);
        all[1] = "--server.port=0";
        System.arraycopy(args, 0, all, 2, args.length);
        return new SpringApplicationBuilder(MastersmithApplication.class).run(all);
    }

    @Test
    @DisplayName(
            "two startups create one lower-cased administrator with a cost-12 hash, a lock row and the initial values,"
                    + " leave it and its refresh token untouched on the second startup and log only the masked email")
    void createsOnce(CapturedOutput output) {
        Path dir = tempDir.resolve("admin");
        String password = "初期管理者-" + TestDatabase.randomSecret();
        String[] args = {
            "--mastersmith.auth.initial-admin.email=Admin@Example.COM",
            "--mastersmith.auth.initial-admin.password=" + password
        };
        int auditRowsAfterFirstStartup;
        String hashAfterFirstStartup;
        try (ConfigurableApplicationContext context = start(dir, args)) {
            assertThat(context.isRunning()).isTrue();
            // 2回目の起動（救済が要らない場合）がリフレッシュトークンを無効にしないことを確かめるため、ログインしてトークンを持たせる。
            AuthApi api = new AuthApi(Integer.parseInt(context.getEnvironment().getProperty("local.server.port")));
            assertThat(api.login("admin@example.com", password).statusCode()).isEqualTo(200);
            JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            auditRowsAfterFirstStartup = jdbc.queryForObject("SELECT COUNT(*) FROM audit_events", Integer.class);
            hashAfterFirstStartup = jdbc.queryForObject(
                    "SELECT password_hash FROM users WHERE email = 'admin@example.com'", String.class);
        }
        try (ConfigurableApplicationContext context = start(dir, args)) {
            JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            // 作成の監査の行がちょうど1行で、2回目の起動では行が増えない（Intent 261004-safety-carryover の FR1.4・FR1.5）
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM audit_events", Integer.class))
                    .isEqualTo(auditRowsAfterFirstStartup);
            assertThat(
                            jdbc.queryForList(
                                    "SELECT event_type, result, target_user_id, actor_user_id, source_ip,"
                                            + " rejection_kind, entered_email FROM audit_events WHERE event_type = 'INITIAL_ADMIN_CREATED'"))
                    .singleElement()
                    .satisfies(audit -> assertThat(audit)
                            .containsEntry("RESULT", "SUCCESS")
                            .containsEntry(
                                    "TARGET_USER_ID",
                                    jdbc.queryForObject(
                                            "SELECT user_id FROM users WHERE email = 'admin@example.com'", Long.class))
                            .containsEntry("ACTOR_USER_ID", null)
                            .containsEntry("SOURCE_IP", "system")
                            .containsEntry("REJECTION_KIND", null)
                            .containsEntry("ENTERED_EMAIL", null));
            Map<String, Object> row = jdbc.queryForMap(
                    "SELECT user_id, email, password_hash, admin_flag FROM users WHERE LOWER(email) = 'admin@example.com'");
            assertThat(row).containsEntry("EMAIL", "admin@example.com").containsEntry("ADMIN_FLAG", true);
            assertThat((String) row.get("PASSWORD_HASH")).startsWith("$2a$12$");
            // 有効で設定のパスワードと一致する管理者の再起動は救済しない（NotNeeded）: 利用者の行もリフレッシュトークンも変えない
            assertThat(jdbc.queryForMap(
                            "SELECT suspended, admin_flag, password_hash FROM users WHERE user_id = ?",
                            row.get("USER_ID")))
                    .containsEntry("SUSPENDED", false)
                    .containsEntry("ADMIN_FLAG", true)
                    .containsEntry("PASSWORD_HASH", hashAfterFirstStartup);
            assertThat(jdbc.queryForObject(
                            "SELECT COUNT(*) FROM refresh_tokens WHERE user_id = ? AND revoked_at IS NULL",
                            Integer.class,
                            row.get("USER_ID")))
                    .as("リフレッシュトークンは無効にしない")
                    .isEqualTo(1);
            assertThat(jdbc.queryForObject(
                            "SELECT consecutive_failures FROM login_attempt_states WHERE subject_id = ?",
                            Integer.class,
                            row.get("USER_ID")))
                    .isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class))
                    .isEqualTo(1);
            // 初期値（BR2.2・BR5.4）: 氏名＝そろえたメールアドレス・ja・system・md
            assertThat(jdbc.queryForMap("SELECT display_name, language, theme, font_size FROM users"))
                    .containsEntry("DISPLAY_NAME", "admin@example.com")
                    .containsEntry("LANGUAGE", "ja")
                    .containsEntry("THEME", "system")
                    .containsEntry("FONT_SIZE", "md");
        }
        assertThat(output.getOut()).contains("初期管理者を作成しました").contains("初期管理者は既にいるため");
        JsonLogRecords.assertContainsNoSecret(output.getAll(), password);
        // メールアドレスそのもの（そろえた値・設定の値）はどのログにも出ない（Intent 260929-log-deps-cleanup の FR1.1・NFR1）
        JsonLogRecords.assertContainsNoSecret(output.getAll(), "admin@example.com", "Admin@Example.COM");
        // 作成（1回目）と既にいる（2回目）の INFO は、キー maskedEmail に伏せ字だけを持ち、キー email を持たない
        List<Map<String, Object>> records = JsonLogRecords.parse(output.getAll()).stream()
                .filter(record -> InitialAdminInitializer.class.getName().equals(record.get("logger")))
                .toList();
        assertThat(records)
                .extracting(record -> record.get("message"))
                .containsExactly("初期管理者を作成しました", "初期管理者は既にいるため、作成しませんでした");
        assertThat(records)
                .allSatisfy(record -> assertThat(record)
                        .containsEntry("level", "INFO")
                        .containsEntry("maskedEmail", "a***@example.com")
                        .doesNotContainKey("email"));
    }

    @Test
    @DisplayName("an invalid password setting creates nobody and never appears in the log")
    void invalidPassword(CapturedOutput output) {
        String shortPassword = "t" + TestDatabase.randomSecret().substring(0, 9);
        try (ConfigurableApplicationContext context = start(
                tempDir.resolve("short"),
                "--mastersmith.auth.initial-admin.email=admin@example.com",
                "--mastersmith.auth.initial-admin.password=" + shortPassword)) {
            JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class))
                    .isZero();
        }
        assertThat(output.getOut()).contains("12 文字未満です");
        // 設定の検査で止まる分岐の WARN がちょうど1行で、救済も作成もしない（設定なしの起動も同じ分岐。R-08）
        List<Map<String, Object>> records = JsonLogRecords.parse(output.getOut()).stream()
                .filter(record -> InitialAdminInitializer.class.getName().equals(record.get("logger")))
                .toList();
        assertThat(records)
                .singleElement()
                .satisfies(record ->
                        assertThat(record).containsEntry("level", "WARN").containsEntry("message", "初期管理者を作成しませんでした"));
        JsonLogRecords.assertContainsNoSecret(output.getAll(), shortPassword);
    }
}
