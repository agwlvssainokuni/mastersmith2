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
package cherry.mastersmith.internaldb.platform;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.internaldb.testsupport.InternalDbStartupProbe;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * 内部DB の起動の失敗の結合テスト（FR1.2・FR1.3・FR3.10・NFR2.6・NFR4.4・T2・T3）。起動が止まり、ERROR がちょうど 1 件
 * （{@code Internal DB startup failed}）になる。
 *
 * <p>対応しない種類の URL と、閉じたポートの PostgreSQL の URL の場合（起動の失敗の種類・ERROR・接続先・利用者名・パスワードが出ない
 * こと）は、2巡目 段1で TRACE で試みる {@code InternalDbSecretLeakIT} へまとめていたものを、3巡目 伏せ字でここへ戻した
 * （{@link #unsupportedUrlLeaksNothingUnderTrace(CapturedOutput)}・{@link #closedPortLeaksNothingUnderTrace(CapturedOutput)}。
 * TRACE の出力は INFO の出力を含むため、TRACE のまま移した）。
 */
@ExtendWith(OutputCaptureExtension.class)
class InternalDbStartupFailureIT {

    @Test
    @DisplayName("an empty URL stops the start with EMPTY_URL")
    void emptyUrlStops(CapturedOutput output) {
        Throwable failure = InternalDbStartupProbe.startExpectingFailure("--spring.datasource.url=");

        assertThat(InternalDbStartupProbe.findStartupException(failure))
                .get()
                .satisfies(e -> assertThat(e.failureKind()).isEqualTo(StartupFailureKind.EMPTY_URL));
        List<Map<String, Object>> errors = InternalDbStartupProbe.startupErrors(output);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0))
                .containsEntry("failureKind", "EMPTY_URL")
                .containsEntry("settingName", "spring.datasource.url");
    }

    /**
     * もとは {@code InternalDbSecretLeakIT#unsupportedUrlLeaksNothingUnderTrace}（NFR4.12。3巡目 伏せ字で移した）。TRACE を有効にして、
     * 資格情報を含む対応しない種類の URL で起動を試みると {@code UNSUPPORTED_KIND} で止まり、ERROR がちょうど1件でその項目を持ち、ログと
     * 例外の連なりのどこにも接続先・利用者名・パスワードが出ない。
     */
    @Test
    @DisplayName("with TRACE enabled, an unsupported URL with credentials stops the start with UNSUPPORTED_KIND and"
            + " leaks none of them to the log")
    void unsupportedUrlLeaksNothingUnderTrace(CapturedOutput output) {
        String user = "u" + TestDatabase.randomSecret();
        String password = "p" + TestDatabase.randomSecret();
        String host = "h" + TestDatabase.randomSecret() + ".example.com";

        Throwable failure = InternalDbStartupProbe.startExpectingFailure(
                "--logging.level.cherry.mastersmith=TRACE",
                "--spring.datasource.url=jdbc:mysql://" + user + ":" + password + "@" + host + ":3306/leakdb" + "?user="
                        + user + "&password=" + password,
                "--spring.datasource.username=" + user,
                "--spring.datasource.password=" + password);

        assertThat(InternalDbStartupProbe.findStartupException(failure))
                .get()
                .satisfies(e -> assertThat(e.failureKind()).isEqualTo(StartupFailureKind.UNSUPPORTED_KIND));
        List<Map<String, Object>> errors = InternalDbStartupProbe.startupErrors(output);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0))
                .containsEntry("failureKind", "UNSUPPORTED_KIND")
                .containsEntry("settingName", "spring.datasource.url")
                .containsEntry("supportedKinds", "H2,POSTGRESQL");
        assertThat(JsonLogRecords.parse(output.getOut()))
                .as("TRACE is on, so the log is not trivially empty")
                .isNotEmpty();
        JsonLogRecords.assertContainsNoSecret(output.getAll(), user, password, host, "leakdb");
        JsonLogRecords.assertContainsNoSecret(
                InternalDbStartupProbe.chainText(failure), user, password, host, "leakdb");
    }

    /**
     * もとは {@code InternalDbSecretLeakIT#closedPortLeaksNothingUnderTrace}（NFR4.12。3巡目 伏せ字で移した）。TRACE を有効にして、
     * 資格情報を渡した閉じたポートの PostgreSQL の URL で起動を試みると {@code CONNECTION_FAILED}（08001）で止まり、ERROR がちょうど1件で
     * その項目を持ち、ログと例外の連なりのどこにも接続先・利用者名・パスワード・データベースの名前が出ない。
     */
    @Test
    @DisplayName("with TRACE enabled, a closed-port PostgreSQL URL with credentials stops the start with"
            + " CONNECTION_FAILED (08001) and leaks none of them to the log")
    void closedPortLeaksNothingUnderTrace(CapturedOutput output) {
        int port = InternalDbStartupProbe.closedPort();
        String user = "u" + TestDatabase.randomSecret();
        String password = "p" + TestDatabase.randomSecret();
        String database = "d" + TestDatabase.randomSecret();

        Throwable failure = InternalDbStartupProbe.startExpectingFailure(
                "--logging.level.cherry.mastersmith=TRACE",
                "--spring.datasource.url=jdbc:postgresql://127.0.0.1:" + port + "/" + database,
                "--spring.datasource.username=" + user,
                "--spring.datasource.password=" + password);

        assertThat(InternalDbStartupProbe.findStartupException(failure))
                .get()
                .satisfies(e -> assertThat(e.failureKind()).isEqualTo(StartupFailureKind.CONNECTION_FAILED));
        List<Map<String, Object>> errors = InternalDbStartupProbe.startupErrors(output);
        assertThat(errors).as("exactly one startup ERROR").hasSize(1);
        assertThat(errors.get(0))
                .containsEntry("failureKind", "CONNECTION_FAILED")
                .containsEntry("sqlState", "08001");
        assertThat((String) errors.get(0).get("exceptionTypes")).contains("org.postgresql.util.PSQLException");
        assertThat(errors.get(0)).doesNotContainKeys("settingName", "supportedKinds", "migrationVersion");
        List<String> secrets = List.of(user, password, database, "127.0.0.1:" + port, ":" + port + "/");
        for (String secret : secrets) {
            assertThat(output.getAll()).doesNotContain(secret);
            assertThat(InternalDbStartupProbe.chainText(failure)).doesNotContain(secret);
        }
    }
}
