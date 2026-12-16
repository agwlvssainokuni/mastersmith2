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
package cherry.mastersmith.common.observability;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApi;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.JsonLogRecords;
import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.group.testsupport.GroupApi;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.testsupport.MeApi;
import cherry.mastersmith.user.testsupport.TestUserAccounts;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring MVC の本文のログをふさいだことの結合テスト（3巡目 伏せ字の決まりの 2）。
 *
 * <p>{@code org.springframework.web} のロガーを DEBUG・TRACE にしても、要求と応答の本文の値（パスワード・メールアドレス・アクセス
 * トークン・氏名・グループの名前）がログに出ないことを確かめる。Spring MVC は、ロガーが DEBUG 以下のとき、本文を {@code toString} で
 * 文字列にして出す（{@code RequestResponseBodyMethodProcessor}・{@code HttpEntityMethodProcessor} の「Read … to [本文]」「Writing [本文]」と、
 * {@code HandlerMethod} のロガーの「Arguments: [...]」）。{@code application.yaml} でそれらのロガーを OFF に固定したため出ない。
 *
 * <p>グループの名前の要求（{@code GroupNameRequest}）は文字列化を上書きしていない record のため、OFF を外すと名前がそのまま出る（この
 * テストが働くことの確かめ）。ほかの本文は型の文字列化の伏せ字に頼らずに確かめる（型ごとの伏せ字を外した後も同じ確かめが効く）。
 */
@AuthApiSpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class SpringWebBodyLogIT {

    private static final String WEB_LOGGER = "org.springframework.web";

    private static final String DISPATCHER_LOGGER = "org.springframework.web.servlet.DispatcherServlet";

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    LoggingSystem loggingSystem;

    @AfterEach
    void restoreLevel() {
        loggingSystem.setLogLevel(WEB_LOGGER, null);
    }

    @ParameterizedTest
    @EnumSource(
            value = LogLevel.class,
            names = {"DEBUG", "TRACE"})
    @DisplayName("with org.springframework.web at DEBUG or TRACE, no request or response body value reaches the log")
    void noBodyValueInTheLog(LogLevel level, CapturedOutput output) {
        RoleActors.Actor admin =
                new RoleActors(userAccountService, revocationService, transactionManager, port).admin();
        String mark = "body-mark-" + UUID.randomUUID().toString().replace("-", "");
        String email = "body-" + mark + "@example.com";
        String password = TestDatabase.randomSecret();
        String groupName = "group-" + mark;
        String displayName = "name-" + mark;
        TestUserAccounts.create(userAccountService, email, password, false);
        GroupApi groups = new GroupApi(port);
        int offset = output.getOut().length();

        loggingSystem.setLogLevel(WEB_LOGGER, level);
        HttpResponse<String> login;
        HttpResponse<String> created;
        HttpResponse<String> detail;
        HttpResponse<String> saved;
        HttpResponse<String> preferences;
        try {
            login = new AuthApi(port).login(email, password);
            String accessToken = AuthApi.accessToken(login);
            created = groups.create(admin.token(), groupName);
            long groupId = ((Number) HttpTestClient.json(created).get("groupId")).longValue();
            detail = groups.detail(admin.token(), groupId);
            MeApi me = new MeApi(port);
            saved = me.putPreferences(accessToken, displayName, "en", "dark", "lg");
            preferences = me.getPreferences(accessToken);
        } finally {
            loggingSystem.setLogLevel(WEB_LOGGER, null);
        }
        String logs = output.getOut().substring(offset) + output.getErr();

        assertThat(List.of(login, created, detail, saved, preferences))
                .extracting(HttpResponse::statusCode)
                .containsExactly(200, 201, 200, 200, 200);
        String accessToken = AuthApi.accessToken(login);
        assertThat(detail.body()).as("応答の本文に名前が載る（本文を通る値の確かめ）").contains(groupName);
        assertThat(preferences.body()).as("応答の本文に氏名が載る").contains(displayName);
        List<Map<String, Object>> records = JsonLogRecords.parse(logs);
        assertThat(records)
                .as("org.springframework.web の %s のログが出ている（確かめになっている）", level)
                .anySatisfy(record -> assertThat(record)
                        .containsEntry("logger", DISPATCHER_LOGGER)
                        .containsEntry("level", level.name()));
        JsonLogRecords.assertContainsNoSecret(logs, mark, password, accessToken);
    }
}
