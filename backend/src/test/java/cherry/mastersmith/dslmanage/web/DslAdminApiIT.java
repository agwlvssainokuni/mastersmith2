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
package cherry.mastersmith.dslmanage.web;

import static cherry.mastersmith.dslmanage.testsupport.DslYaml.column;
import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import cherry.mastersmith.access.testsupport.AdminAccessSpringBootTest;
import cherry.mastersmith.access.testsupport.AdminTestUsers;
import cherry.mastersmith.audit.testsupport.AuditRows;
import cherry.mastersmith.common.error.web.GlobalExceptionHandler;
import cherry.mastersmith.common.testsupport.LogEvents;
import cherry.mastersmith.dsl.domain.ActiveDsl;
import cherry.mastersmith.dsl.domain.DslFormat;
import cherry.mastersmith.dsl.service.ActiveDslModelHolder;
import cherry.mastersmith.dsl.service.ActiveDslModelProvider;
import cherry.mastersmith.dsl.service.DslReader;
import cherry.mastersmith.dslmanage.service.DslOperationMetrics;
import cherry.mastersmith.dslmanage.testsupport.DslApi;
import cherry.mastersmith.dslmanage.testsupport.DslAuditRows;
import cherry.mastersmith.dslmanage.testsupport.DslYaml;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * DSL の管理の API の結合テスト（契約 C6。組み込みの H2、対象DB は設定しない）。投入・表示・破棄・ダウンロード・適用・履歴・本文の
 * 上限・監査・ログと、履歴からの戻し・適用中のダウンロード（B5）を、実際の番号で待ち受けるアプリへ HTTP で送って確かめる。
 * 未認証の 401・管理者でない利用者の 403 は、10 本の API の表として組 {@link AccessControl} が確かめる。
 *
 * <p>段4（テストの見直し）で、同じ文脈（{@link AdminAccessSpringBootTest}）と同じ準備（DSL の行の片付けと管理者）を起こしていた
 * {@code DslAccessControlIT} を、組 {@link AccessControl}（{@link Nested}）としてまとめた。表と確かめはもとのまま。
 */
@AdminAccessSpringBootTest
class DslAdminApiIT {

    /** 投入の上限（10MB = 10,485,760 バイト）。 */
    private static final int TEN_MB = 10 * 1024 * 1024;

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    DslReader dslReader;

    @Autowired
    ActiveDslModelProvider activeDslModelProvider;

    @Autowired
    ActiveDslModelHolder activeDslModelHolder;

    private AdminTestUsers users;

    private AdminTestUsers.TestUser admin;

    private DslApi api;

    private DslAuditRows audit;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM dsl_previews");
        jdbc.update("DELETE FROM dsl_applied_revisions");
        activeDslModelHolder.replace(null);
        users = new AdminTestUsers(userAccountService, port);
        admin = users.createAdmin();
        api = new DslApi(port, users.accessToken(admin));
        audit = new DslAuditRows(jdbc);
    }

    private static byte[] sample(String table) {
        return DslYaml.dsl()
                .menu("表", "Table", table)
                .table(table, column("code"), column("name"))
                .bytes();
    }

    /** 検証を通る DSL を、コメントの行で指定のバイト数ちょうどにする。 */
    private static byte[] padded(byte[] dsl, int size) {
        StringBuilder text = new StringBuilder(new String(dsl, StandardCharsets.UTF_8));
        int remaining = size - dsl.length;
        String line = "#" + "x".repeat(998) + "\n";
        while (remaining >= line.length() + 2) {
            text.append(line);
            remaining -= line.length();
        }
        text.append("#").append("y".repeat(remaining - 2)).append("\n");
        byte[] bytes = text.toString().getBytes(StandardCharsets.UTF_8);
        assertThat(bytes).hasSize(size);
        return bytes;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> list(Object value) {
        return (List<Map<String, Object>>) value;
    }

    @Test
    @DisplayName("status and history are empty before anything is placed or applied")
    void emptyState() {
        HttpResponse<String> status = api.get("/status");
        HttpResponse<String> history = api.get("/history");

        assertThat(status.statusCode()).isEqualTo(200);
        assertThat(DslApi.json(status))
                .containsEntry("applied", null)
                .containsEntry("preview", null)
                .containsEntry("appliedUnreadable", false)
                .containsEntry("prunedMenuItems", 0);
        assertThat(history.statusCode()).isEqualTo(200);
        assertThat(DslApi.jsonList(history)).isEmpty();
    }

    @Test
    @DisplayName("a valid submission becomes the preview with summary, diff and warnings, and is audited")
    void submitAndShow() {
        byte[] body = sample("dept");

        HttpResponse<String> placed = api.submit(body, "UPLOAD");
        HttpResponse<String> shown = api.get("/preview");
        HttpResponse<String> status = api.get("/status");

        assertThat(placed.statusCode()).isEqualTo(201);
        Map<String, Object> preview = DslApi.json(placed);
        assertThat(preview)
                .containsEntry("dslHash", dslReader.hash(body))
                .containsEntry("source", "UPLOAD")
                .containsKeys("previewId", "at");
        assertThat(map(preview.get("by"))).containsEntry("email", admin.email());
        assertThat(map(preview.get("summary")))
                .containsEntry("schemaCount", 1)
                .containsEntry("tableCount", 1)
                .containsEntry("columnCount", 2)
                .containsEntry("missingDisplayNameTotal", 0);
        assertThat(map(preview.get("diff"))).containsEntry("appliedExists", false);
        Map<String, Object> schemaDiff =
                list(map(preview.get("diff")).get("schemas")).getFirst();
        assertThat(schemaDiff).containsEntry("name", DslYaml.DEFAULT_SCHEMA).containsEntry("change", "ADDED");
        assertThat(list(schemaDiff.get("tables")).getFirst()).containsEntry("change", "ADDED");
        assertThat(map(list(map(preview.get("summary")).get("menuTree"))
                        .getFirst()
                        .get("table")))
                .containsEntry("schema", DslYaml.DEFAULT_SCHEMA)
                .containsEntry("name", "dept");
        assertThat(list(preview.get("warnings")))
                .singleElement()
                .satisfies(warning -> assertThat(warning)
                        .containsEntry("kind", "TARGET_UNCONFIGURED")
                        .containsEntry("path", null));
        assertThat(shown.statusCode()).isEqualTo(200);
        assertThat(DslApi.json(shown)).containsEntry("previewId", preview.get("previewId"));
        assertThat(map(DslApi.json(status).get("preview"))).containsEntry("previewId", preview.get("previewId"));
        DslAuditRows.Row row = audit.last();
        assertThat(row.eventType()).isEqualTo("DSL_SUBMITTED");
        assertThat(row.result()).isEqualTo("SUCCESS");
        assertThat(row.actorUserId()).isEqualTo(admin.userId());
        assertThat(row.dslHash()).isEqualTo(dslReader.hash(body));
        assertThat(row.dslSource()).isEqualTo("UPLOAD");
        assertThat(row.all()).doesNotContain("code:").doesNotContain("version");
    }

    @Test
    @DisplayName(
            "an invalid submission is 422 DSL_INVALID with localized errors, is not stored and is audited with its kind")
    void invalidSubmission() {
        String previewBefore = api.submitOk(sample("keep"));
        byte[] invalid = DslYaml.dsl()
                .table("t", column("c"))
                .yaml()
                .replace("formPart: text", "formPart: text\n            jdbcUrl: 1")
                .getBytes(StandardCharsets.UTF_8);

        HttpResponse<String> en = api.withLanguage("en").submit(invalid, "PASTE");
        HttpResponse<String> ja = api.submit(invalid, "PASTE");

        assertThat(en.statusCode()).isEqualTo(422);
        Map<String, Object> problem = DslApi.json(en);
        assertThat(problem)
                .containsEntry("code", "DSL_INVALID")
                .containsEntry("total", 1)
                .containsKey("traceId");
        assertThat(list(problem.get("errors"))).singleElement().satisfies(error -> {
            assertThat(error).containsEntry("kind", "SYNTAX").containsKeys("line", "column", "path");
            assertThat((String) error.get("message")).isEqualTo("The item \"jdbcUrl\" is not part of the format.");
        });
        assertThat(ja.body()).contains("書式に無い項目「jdbcUrl」があります。");
        assertThat(en.body() + ja.body())
                .doesNotContain("Exception")
                .doesNotContain("snakeyaml")
                .doesNotContain("networknt")
                .doesNotContain("$.");
        assertThat(DslApi.json(api.get("/preview"))).containsEntry("previewId", previewBefore);
        DslAuditRows.Row row = audit.last();
        assertThat(row.eventType()).isEqualTo("DSL_SUBMISSION_REJECTED");
        assertThat(row.result()).isEqualTo("FAILURE");
        assertThat(row.rejectionKind()).isEqualTo("SYNTAX");
        assertThat(row.dslHash()).isEqualTo(dslReader.hash(invalid));
        assertThat(row.dslSource()).isEqualTo("PASTE");
    }

    @Test
    @DisplayName("a line over the line limit is 422 DSL_INVALID at that line without the body or component text,"
            + " and a line of exactly the limit is accepted")
    void lineLengthLimit() {
        String marker = "LEAK_MARKER_dsl_line_";
        byte[] base = sample("line");
        int nextLine = (int) new String(base, StandardCharsets.UTF_8).lines().count() + 1;
        byte[] exact = (new String(base, StandardCharsets.UTF_8) + "#" + marker
                        + "x".repeat(DslFormat.MAX_LINE_LENGTH - 1 - marker.length()) + "\n")
                .getBytes(StandardCharsets.UTF_8);
        byte[] over = (new String(base, StandardCharsets.UTF_8) + "#" + marker
                        + "x".repeat(DslFormat.MAX_LINE_LENGTH - marker.length()) + "\n")
                .getBytes(StandardCharsets.UTF_8);

        assertThat(api.submit(exact, "PASTE").statusCode()).isEqualTo(201);
        HttpResponse<String> en = api.withLanguage("en").submit(over, "PASTE");
        HttpResponse<String> ja = api.submit(over, "UPLOAD");

        assertThat(en.statusCode()).isEqualTo(422);
        assertThat(en.headers().firstValue("Content-Type"))
                .hasValueSatisfying(type -> assertThat(type).startsWith("application/problem+json"));
        Map<String, Object> problem = DslApi.json(en);
        assertThat(problem).containsEntry("code", "DSL_INVALID").containsEntry("total", 1);
        assertThat(list(problem.get("errors"))).singleElement().satisfies(error -> {
            assertThat(error)
                    .containsEntry("kind", "SIZE_LIMIT")
                    .containsEntry("line", nextLine)
                    .containsEntry("column", DslFormat.MAX_LINE_LENGTH + 1);
            assertThat((String) error.get("message"))
                    .isEqualTo("Line " + nextLine + " exceeds the line length limit (65536 characters).");
        });
        assertThat(ja.statusCode()).isEqualTo(422);
        assertThat(ja.body()).contains(nextLine + " 行目が1行の長さの上限（65536 文字）を超えています。");
        assertThat(en.body() + ja.body())
                .doesNotContain(marker)
                .doesNotContain("xxxxxxxxxx")
                .doesNotContain("Exception")
                .doesNotContain("snakeyaml");
        DslAuditRows.Row row = audit.last();
        assertThat(row.eventType()).isEqualTo("DSL_SUBMISSION_REJECTED");
        assertThat(row.rejectionKind()).isEqualTo("SIZE_LIMIT");
        assertThat(row.dslHash()).isEqualTo(dslReader.hash(over));
    }

    @Test
    @DisplayName("the first 100 errors and the total are returned when there are more")
    void errorsAreCutAt100() {
        DslYaml.Column[] columns = new DslYaml.Column[105];
        for (int i = 0; i < columns.length; i++) {
            columns[i] = column("c" + i);
        }
        byte[] invalid = DslYaml.dsl()
                .table("t", columns)
                .yaml()
                .replace("formPart: text", "formPart: text\n            extra: 1")
                .getBytes(StandardCharsets.UTF_8);

        Map<String, Object> problem = DslApi.json(api.submit(invalid, "PASTE"));

        assertThat(problem).containsEntry("total", 105);
        assertThat(list(problem.get("errors"))).hasSize(100);
    }

    @Test
    @DisplayName("a body that is not application/yaml is rejected with 415")
    void unsupportedMediaType() {
        HttpResponse<String> response = api.submit(sample("t"), "PASTE", "text/plain");

        assertThat(response.statusCode()).isEqualTo(415);
        assertThat(DslApi.json(response)).containsEntry("code", "UNSUPPORTED_MEDIA_TYPE");
    }

    @Test
    @DisplayName("exactly 10MB is not rejected by size, one byte over is 413 DSL_TOO_LARGE and audited with the actor")
    void tenMegabyteBoundary() {
        byte[] exact = padded(sample("big"), TEN_MB);

        HttpResponse<String> accepted = api.submit(exact, "UPLOAD");
        int rowsBefore = audit.dslRows().size();
        DslApi.RawResponse rejected = api.submitHeadersOnly(TEN_MB + 1L, "PASTE");

        assertThat(accepted.statusCode()).isEqualTo(201);
        assertThat(rejected.status()).as("本文を送らなくても、Content-Length だけで断る").isEqualTo(413);
        assertThat(rejected.body()).contains("\"code\":\"DSL_TOO_LARGE\"");
        assertThat(audit.dslRows()).hasSize(rowsBefore + 1);
        DslAuditRows.Row row = audit.last();
        assertThat(row.eventType()).isEqualTo("DSL_SUBMISSION_REJECTED");
        assertThat(row.rejectionKind()).isEqualTo("SIZE_LIMIT");
        assertThat(row.dslHash()).isNull();
        assertThat(row.dslSource()).isEqualTo("PASTE");
        assertThat(row.actorUserId()).isEqualTo(admin.userId());
    }

    @Test
    @DisplayName("other APIs keep the 1MB limit, and an anonymous oversized submission is 401 before the body is read")
    void otherLimitsAndAnonymous() {
        String bigJson = "{\"previewId\":\"" + "x".repeat(1024 * 1024) + "\"}";

        HttpResponse<String> apply = api.post("/apply", bigJson);
        DslApi.RawResponse anonymous = new DslApi(port, null).submitHeadersOnly(TEN_MB + 1L, "PASTE");

        assertThat(apply.statusCode()).isEqualTo(413);
        assertThat(DslApi.json(apply)).containsEntry("code", "PAYLOAD_TOO_LARGE");
        assertThat(anonymous.status()).isEqualTo(401);
    }

    @Test
    @DisplayName("the downloaded preview is the stored bytes as an attachment and resubmitting it keeps the hash")
    void downloadPreview() {
        byte[] body = sample("dl");
        api.submitOk(body);
        String hash = dslReader.hash(body);

        HttpResponse<byte[]> download = api.getBytes("/preview/download");

        assertThat(download.statusCode()).isEqualTo(200);
        assertThat(download.headers().firstValue("Content-Type"))
                .hasValueSatisfying(type -> assertThat(type).startsWith("application/yaml"));
        assertThat(download.headers().firstValue("Content-Disposition"))
                .hasValue("attachment; filename=\"dsl-preview-" + hash.substring(0, 12) + ".yaml\"");
        assertThat(download.headers().firstValue("X-Content-Type-Options")).hasValue("nosniff");
        assertThat(Arrays.equals(download.body(), body)).isTrue();
        assertThat(DslApi.json(api.submit(download.body(), "UPLOAD"))).containsEntry("dslHash", hash);
    }

    @Test
    @DisplayName("discard removes the preview and is audited; afterwards display, download and discard are 404")
    void discard() {
        api.submitOk(sample("gone"));

        HttpResponse<String> discarded = api.discard();

        assertThat(discarded.statusCode()).isEqualTo(204);
        assertThat(audit.last().eventType()).isEqualTo("DSL_PREVIEW_DISCARDED");
        assertThat(audit.last().dslHash()).isEqualTo(dslReader.hash(sample("gone")));
        for (HttpResponse<String> response :
                List.of(api.discard(), api.get("/preview"), api.get("/preview/download"))) {
            assertThat(response.statusCode()).isEqualTo(404);
            assertThat(DslApi.json(response)).containsEntry("code", "DSL_PREVIEW_NOT_FOUND");
        }
    }

    @Test
    @DisplayName("apply switches the applied DSL, removes the preview, adds history and is audited; a stale id is 409")
    void applyAndStale() {
        String first = api.submitOk(sample("a"));
        String second = api.submitOk(sample("b"));

        HttpResponse<String> stale = api.apply(first);
        HttpResponse<String> applied = api.apply(second);

        assertThat(stale.statusCode()).isEqualTo(409);
        assertThat(DslApi.json(stale)).containsEntry("code", "DSL_PREVIEW_CHANGED");
        assertThat(applied.statusCode()).isEqualTo(200);
        Map<String, Object> status = DslApi.json(applied);
        assertThat(status).containsEntry("preview", null);
        assertThat(map(status.get("applied"))).containsEntry("dslHash", dslReader.hash(sample("b")));
        assertThat(activeDslModelProvider.current())
                .isInstanceOfSatisfying(
                        ActiveDsl.Present.class,
                        present -> assertThat(present.model().schema().tables()).containsOnlyKeys("b"));
        assertThat(DslApi.jsonList(api.get("/history")))
                .singleElement()
                .satisfies(entry -> assertThat(entry).containsEntry("current", true));
        assertThat(audit.last().eventType()).isEqualTo("DSL_APPLIED");
        assertThat(api.apply(second).statusCode()).as("プレビューが無い").isEqualTo(409);
        assertThat(api.apply("not-a-uuid").statusCode()).isEqualTo(400);
    }

    @Test
    @DisplayName("applying the same content again still adds history, the history keeps at most 20 revisions, and a"
            + " trimmed revision cannot be restored (404)")
    void historyLimit() {
        byte[] body = sample("h");
        for (int i = 0; i < 19; i++) {
            api.apply(api.submitOk(body));
        }
        List<Map<String, Object>> nineteen = DslApi.jsonList(api.get("/history"));
        api.apply(api.submitOk(body));
        List<Map<String, Object>> twenty = DslApi.jsonList(api.get("/history"));
        api.apply(api.submitOk(body));
        List<Map<String, Object>> stillTwenty = DslApi.jsonList(api.get("/history"));

        assertThat(nineteen).hasSize(19);
        assertThat(twenty)
                .hasSize(20)
                .extracting(entry -> entry.get("revisionId"))
                .contains(nineteen.getLast().get("revisionId"));
        assertThat(stillTwenty)
                .hasSize(20)
                .extracting(entry -> entry.get("revisionId"))
                .doesNotContain(nineteen.getLast().get("revisionId"));
        assertThat(stillTwenty.stream().filter(entry -> Boolean.TRUE.equals(entry.get("current"))))
                .hasSize(1);
        assertThat(stillTwenty.getFirst()).containsEntry("current", true);
        HttpResponse<String> trimmed = api.restore((String) nineteen.getLast().get("revisionId"));
        assertThat(trimmed.statusCode()).isEqualTo(404);
        assertThat(DslApi.json(trimmed)).containsEntry("code", "DSL_REVISION_NOT_FOUND");
        assertThat(api.restore((String) stillTwenty.getLast().get("revisionId")).statusCode())
                .as("残っている最も古い版は戻せる")
                .isEqualTo(201);
    }

    @Test
    @DisplayName("each operation logs one INFO with the keys, and an expected failure is a WARN without a stack trace")
    void logs() {
        try (LogEvents operations = LogEvents.capture(DslOperationMetrics.class);
                LogEvents errors = LogEvents.capture(GlobalExceptionHandler.class)) {
            api.submitOk(sample("log"));
            api.apply("11111111-1111-1111-1111-111111111111");

            assertThat(operations.list()).hasSize(2);
            Map<String, String> keys = operations.list().getFirst().getKeyValuePairs().stream()
                    .collect(Collectors.toMap(pair -> pair.key, pair -> String.valueOf(pair.value)));
            assertThat(keys)
                    .containsEntry("dsl.operation", "submit")
                    .containsEntry("dsl.outcome", "success")
                    .containsEntry("dsl.source", "PASTE")
                    .containsKeys("dsl.durationMs", "dsl.hash");
            assertThat(operations.list().get(1).getKeyValuePairs().toString())
                    .contains("apply")
                    .contains("rejected");
            ILoggingEvent warn = errors.list().getFirst();
            assertThat(warn.getLevel()).isEqualTo(Level.WARN);
            assertThat(warn.getThrowableProxy()).isNull();
            assertThat(operations.list().toString()).doesNotContain("code:").doesNotContain("version: 2");
        }
    }

    /** 履歴から、指定の識別の DSL を適用した版の識別を返す（新しいもの）。 */
    private String revisionIdOf(String dslHash) {
        return DslApi.jsonList(api.get("/history")).stream()
                .filter(entry -> dslHash.equals(entry.get("dslHash")))
                .map(entry -> (String) entry.get("revisionId"))
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("restoring a revision two back replaces the existing preview with source RESTORE, is audited as a"
            + " submission and applying it makes it the applied DSL")
    void restoreAndApply() {
        api.apply(api.submitOk(sample("a")));
        api.apply(api.submitOk(sample("b")));
        api.apply(api.submitOk(sample("c")));
        String existing = api.submitOk(sample("d"));
        String hashA = dslReader.hash(sample("a"));
        List<Map<String, Object>> history = DslApi.jsonList(api.get("/history"));
        int auditBefore = audit.dslRows().size();

        HttpResponse<String> restored = api.restore(revisionIdOf(hashA));

        assertThat(history)
                .as("3回適用した履歴が新しい順に並ぶ")
                .extracting(entry -> entry.get("dslHash"))
                .containsExactly(dslReader.hash(sample("c")), dslReader.hash(sample("b")), hashA);
        assertThat(restored.statusCode()).isEqualTo(201);
        Map<String, Object> preview = DslApi.json(restored);
        assertThat(preview)
                .containsEntry("dslHash", hashA)
                .containsEntry("source", "RESTORE")
                .containsKeys("summary", "diff", "warnings");
        assertThat(preview.get("previewId")).as("今のプレビューを置き換える").isNotEqualTo(existing);
        assertThat(map(preview.get("by"))).containsEntry("email", admin.email());
        assertThat(list(list(map(preview.get("diff")).get("schemas")).getFirst().get("tables")))
                .extracting(table -> table.get("name") + " " + table.get("change"))
                .contains("a ADDED", "c REMOVED");
        assertThat(map(DslApi.json(api.get("/status")).get("preview"))).containsEntry("source", "RESTORE");
        assertThat(audit.dslRows()).hasSize(auditBefore + 1);
        DslAuditRows.Row row = audit.last();
        assertThat(row.eventType()).isEqualTo("DSL_SUBMITTED");
        assertThat(row.result()).isEqualTo("SUCCESS");
        assertThat(row.dslSource()).isEqualTo("RESTORE");
        assertThat(row.dslHash()).isEqualTo(hashA);
        assertThat(row.actorUserId()).isEqualTo(admin.userId());
        assertThat(row.rejectionKind()).isNull();

        HttpResponse<String> applied = api.apply((String) preview.get("previewId"));

        assertThat(applied.statusCode()).isEqualTo(200);
        assertThat(map(DslApi.json(applied).get("applied")))
                .containsEntry("dslHash", hashA)
                .containsEntry("source", "RESTORE");
        assertThat(activeDslModelProvider.current())
                .isInstanceOfSatisfying(
                        ActiveDsl.Present.class,
                        present -> assertThat(present.model().schema().tables()).containsOnlyKeys("a"));
        assertThat(DslApi.jsonList(api.get("/history")).getFirst())
                .containsEntry("dslHash", hashA)
                .containsEntry("current", true);
    }

    @Test
    @DisplayName("restoring an unknown revision is 404 DSL_REVISION_NOT_FOUND, a malformed id is 400, and neither"
            + " changes the preview or the audit")
    void restoreUnknown() {
        String previewId = api.submitOk(sample("keep"));
        int auditBefore = audit.count();

        HttpResponse<String> unknown = api.restore("22222222-2222-2222-2222-222222222222");
        HttpResponse<String> malformed = api.restore("not-a-uuid");

        assertThat(unknown.statusCode()).isEqualTo(404);
        assertThat(DslApi.json(unknown)).containsEntry("code", "DSL_REVISION_NOT_FOUND");
        assertThat(malformed.statusCode()).isEqualTo(400);
        assertThat(DslApi.json(malformed)).containsEntry("code", "VALIDATION_FAILED");
        assertThat(DslApi.json(api.get("/preview"))).containsEntry("previewId", previewId);
        assertThat(audit.count()).isEqualTo(auditBefore);
    }

    @Test
    @DisplayName("the applied download is 404 DSL_APPLIED_NOT_FOUND before applying, then the stored bytes as an"
            + " attachment named dsl-applied with the applied hash")
    void downloadApplied() {
        HttpResponse<byte[]> none = api.getBytes("/applied/download");
        byte[] body = sample("app");
        api.apply(api.submitOk(body));
        String hash = dslReader.hash(body);
        api.submitOk(sample("other"));

        HttpResponse<byte[]> download = api.getBytes("/applied/download");

        assertThat(none.statusCode()).isEqualTo(404);
        assertThat(new String(none.body(), StandardCharsets.UTF_8)).contains("\"code\":\"DSL_APPLIED_NOT_FOUND\"");
        assertThat(download.statusCode()).isEqualTo(200);
        assertThat(download.headers().firstValue("Content-Type"))
                .hasValueSatisfying(type -> assertThat(type).startsWith("application/yaml"));
        assertThat(download.headers().firstValue("Content-Disposition"))
                .hasValue("attachment; filename=\"dsl-applied-" + hash.substring(0, 12) + ".yaml\"");
        assertThat(download.headers().firstValue("X-Content-Type-Options")).hasValue("nosniff");
        assertThat(Arrays.equals(download.body(), body))
                .as("プレビュー中のものではなく適用中のもの")
                .isTrue();
        assertThat(dslReader.hash(download.body()))
                .isEqualTo(map(DslApi.json(api.get("/status")).get("applied")).get("dslHash"));
        assertThat(new String(download.body(), StandardCharsets.UTF_8)).doesNotContain("jdbc");
    }

    @Test
    @DisplayName(
            "loading the schema without a configured target database is 503 TARGET_DB_UNCONFIGURED and keeps the preview")
    void generateWithoutTargetDb() {
        String previewId = api.submitOk(sample("keep"));
        int auditBefore = audit.dslRows().size();

        HttpResponse<String> response = api.generate();

        assertThat(response.statusCode()).isEqualTo(503);
        assertThat(DslApi.json(response)).containsEntry("code", "TARGET_DB_UNCONFIGURED");
        assertThat(DslApi.json(api.get("/preview"))).containsEntry("previewId", previewId);
        assertThat(audit.dslRows()).hasSize(auditBefore);
    }

    // ---- 書式の版 2（Intent 261004-role-menu の U2 dsl-v2）----

    /** 内部DB の DSL の状態（適用中・プレビュー・履歴）を読み直した写し（拒否の後に変わらないことを確かめる。NFR3.3）。 */
    private List<Map<String, Object>> storedState() {
        return jdbc.queryForList("SELECT 'P' AS kind, preview_id AS id, dsl_hash FROM dsl_previews"
                + " UNION ALL SELECT 'R' AS kind, revision_id AS id, dsl_hash FROM dsl_applied_revisions"
                + " ORDER BY kind, id");
    }

    private void insertPreview(String previewId, byte[] body) {
        jdbc.update(
                "INSERT INTO dsl_previews (preview_slot, preview_id, yaml_bytes, dsl_hash, source, placed_by_user_id,"
                        + " placed_at) VALUES (1, ?, ?, ?, 'UPLOAD', ?, ?)",
                java.util.UUID.fromString(previewId),
                body,
                dslReader.hash(body),
                admin.userId(),
                java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z"));
    }

    private void insertRevision(String revisionId, byte[] body) {
        jdbc.update(
                "INSERT INTO dsl_applied_revisions"
                        + " (revision_id, yaml_bytes, dsl_hash, source, applied_by_user_id, applied_at)"
                        + " VALUES (?, ?, ?, 'UPLOAD', ?, ?)",
                java.util.UUID.fromString(revisionId),
                body,
                dslReader.hash(body),
                admin.userId(),
                java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z"));
    }

    private static byte[] twoSchemas() {
        return (new String(sample("t"), StandardCharsets.UTF_8)
                        + "  hr:\n    label: { ja: 人事, en: HR }\n    tables: {}\n")
                .getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 版 2 の決まりで断る本文の表（名前・本文・誤りの種類・英語の文言の一部）。
     *
     * <p>段4（テストの見直し）で、版 1 の行の戻しと同じ要求だった {@code restoreNoLongerValid}（言語ごとの文言・総数・監査を
     * 出さないこと）を、この表の戻しの確かめに移して消した。
     */
    static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> rejectedVersionTwoBodies() {
        return java.util.stream.Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(
                        "version 1",
                        DslYaml.VERSION_ONE_YAML.getBytes(StandardCharsets.UTF_8),
                        "UNSUPPORTED_VERSION",
                        "version 1"),
                org.junit.jupiter.params.provider.Arguments.of(
                        "menu depth 6",
                        DslYaml.dsl().table("t", column("c")).deepMenu(6, "t").bytes(),
                        "SEMANTIC",
                        "The menu depth exceeds the limit (5 levels)."),
                org.junit.jupiter.params.provider.Arguments.of(
                        "no schema",
                        "version: 2\nmenus: []\nschemas: {}\n".getBytes(StandardCharsets.UTF_8),
                        "SEMANTIC",
                        "(number of schemas written: 0)"),
                org.junit.jupiter.params.provider.Arguments.of(
                        "two schemas", twoSchemas(), "SEMANTIC", "(number of schemas written: 2)"));
    }

    @org.junit.jupiter.params.ParameterizedTest(name = "{0}")
    @org.junit.jupiter.params.provider.MethodSource("rejectedVersionTwoBodies")
    @DisplayName("submitting and restoring a body against the version 2 rules is 422 with one localized error and"
            + " without component text, a rejected restore is not audited, and the applied DSL, the preview and the"
            + " history stay the same")
    void versionTwoRulesRejectSubmitAndRestore(String label, byte[] body, String kind, String englishMessage) {
        api.apply(api.submitOk(sample("applied")));
        String previewId = api.submitOk(sample("keep"));
        String revisionId = "44444444-4444-4444-4444-444444444444";
        insertRevision(revisionId, body);
        List<Map<String, Object>> before = storedState();

        HttpResponse<String> submitted = api.submit(body, "PASTE");
        int auditBeforeRestore = audit.count();
        HttpResponse<String> restoredEn = api.withLanguage("en").restore(revisionId);
        HttpResponse<String> restoredJa = api.restore(revisionId);

        for (HttpResponse<String> response : List.of(submitted, restoredEn, restoredJa)) {
            assertThat(response.statusCode()).isEqualTo(422);
            Map<String, Object> problem = DslApi.json(response);
            assertThat(problem).containsEntry("code", "DSL_INVALID").containsEntry("total", 1);
            assertThat(list(problem.get("errors")))
                    .singleElement()
                    .satisfies(error -> assertThat(error).containsEntry("kind", kind));
            assertThat(response.body())
                    .doesNotContain("Exception")
                    .doesNotContain("snakeyaml")
                    .doesNotContain("networknt")
                    .doesNotContain("org.");
        }
        assertThat((String)
                        list(DslApi.json(restoredEn).get("errors")).getFirst().get("message"))
                .contains(englishMessage);
        assertThat(restoredEn.body()).isNotEqualTo(restoredJa.body());
        assertThat(audit.count()).as("受け付けなかった戻しの出来事を出さない").isEqualTo(auditBeforeRestore);
        assertThat(storedState()).isEqualTo(before);
        assertThat(DslApi.json(api.get("/preview"))).containsEntry("previewId", previewId);
        assertThat(activeDslModelProvider.current())
                .isInstanceOfSatisfying(
                        ActiveDsl.Present.class,
                        present -> assertThat(present.model().schema().tables()).containsOnlyKeys("applied"));
    }

    @Test
    @DisplayName("a menu of depth 6 is reported at the sixth level with the limit, and depth 5 is accepted")
    void menuDepthBoundaryOverHttp() {
        byte[] five = DslYaml.dsl().table("t", column("c")).deepMenu(5, "t").bytes();
        byte[] six = DslYaml.dsl().table("t", column("c")).deepMenu(6, "t").bytes();

        HttpResponse<String> accepted = api.submit(five, "PASTE");
        HttpResponse<String> rejected = api.withLanguage("en").submit(six, "PASTE");

        assertThat(accepted.statusCode()).isEqualTo(201);
        assertThat(rejected.statusCode()).isEqualTo(422);
        assertThat(list(DslApi.json(rejected).get("errors")))
                .singleElement()
                .satisfies(error -> assertThat(error)
                        .containsEntry("kind", "SEMANTIC")
                        .containsEntry("path", "menus.0.items.0.items.0.items.0.items.0.items.0")
                        .containsEntry("message", "The menu depth exceeds the limit (5 levels).")
                        .containsKeys("line", "column"));
    }

    @Test
    @DisplayName("an unreadable stored preview is 422 when shown or applied, 409 comes first for another previewId,"
            + " and nothing in the internal database changes")
    void unreadablePreviewShowAndApply() {
        api.apply(api.submitOk(sample("applied")));
        jdbc.update("DELETE FROM dsl_previews");
        String previewId = "55555555-5555-5555-5555-555555555555";
        insertPreview(previewId, DslYaml.VERSION_ONE_YAML.getBytes(StandardCharsets.UTF_8));
        List<Map<String, Object>> before = storedState();

        HttpResponse<String> shown = api.get("/preview");
        HttpResponse<String> applied = api.apply(previewId);
        HttpResponse<String> other = api.apply("66666666-6666-6666-6666-666666666666");

        assertThat(shown.statusCode()).isEqualTo(422);
        assertThat(DslApi.json(shown)).containsEntry("code", "DSL_INVALID");
        assertThat(list(DslApi.json(shown).get("errors")))
                .singleElement()
                .satisfies(error -> assertThat(error).containsEntry("kind", "UNSUPPORTED_VERSION"));
        assertThat(applied.statusCode()).isEqualTo(422);
        assertThat(DslApi.json(applied)).containsEntry("code", "DSL_INVALID");
        assertThat(other.statusCode()).isEqualTo(409);
        assertThat(DslApi.json(other)).containsEntry("code", "DSL_PREVIEW_CHANGED");
        assertThat(storedState())
                .as("the preview row stays and nothing is applied")
                .isEqualTo(before);
        assertThat(activeDslModelProvider.current())
                .isInstanceOfSatisfying(
                        ActiveDsl.Present.class,
                        present -> assertThat(present.model().schema().tables()).containsOnlyKeys("applied"));
        assertThat(api.discard().statusCode()).isEqualTo(204);
        assertThat(api.get("/preview").statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("downloads of an applied DSL of version 1 and of a too deep preview return the stored bytes as they"
            + " are")
    void downloadsReturnStoredBytes() {
        byte[] versionOne = DslYaml.VERSION_ONE_YAML.getBytes(StandardCharsets.UTF_8);
        byte[] tooDeep = DslYaml.dsl().table("t", column("c")).deepMenu(6, "t").bytes();
        insertRevision("77777777-7777-7777-7777-777777777777", versionOne);
        insertPreview("88888888-8888-8888-8888-888888888888", tooDeep);

        HttpResponse<byte[]> appliedDownload = api.getBytes("/applied/download");
        HttpResponse<byte[]> previewDownload = api.getBytes("/preview/download");

        assertThat(appliedDownload.statusCode()).isEqualTo(200);
        assertThat(appliedDownload.body()).isEqualTo(versionOne);
        assertThat(previewDownload.statusCode()).isEqualTo(200);
        assertThat(previewDownload.body()).isEqualTo(tooDeep);
    }

    /**
     * DSL の管理の API のアクセス制御の一括の確かめ（もとの {@code DslAccessControlIT}。Intent 260923-dsl-schema-loader の U5、
     * BR8.1・BR8.1a・BR8.2、AC6.2.1〜AC6.2.3）。契約 C6 の 10 本の API を1つの一覧にし、未認証 401・管理者でない 403（アクセス
     * 拒否の監査の出来事つき）・管理者の成功を確かめ、401・403 では内部DB のプレビューと履歴が変わらないことを確かめる。各 API の
     * 個別の確かめはこのクラスの直下が持つ。
     *
     * <p>対象DB は設定しないため、スキーマの読み込みの管理者の結果は、401・403 ではなく、設定が無いときの 503
     * {@code TARGET_DB_UNCONFIGURED} で確かめる。画面でサイドバーの項目を隠すことは、この確かめの代わりにしない。
     */
    @Nested
    @DisplayName("access control")
    class AccessControl {

        private DslApi member;

        private DslApi anonymous;

        private Fixture fixture;

        /** 事前に用意したデータ（適用した版が1つと、それとは別のプレビューが1つ）。 */
        private record Fixture(String previewId, String revisionId) {}

        /**
         * 一覧の1本の API。
         *
         * @param name 名前（テストの表示）
         * @param path 監査に記録される要求のパス（問い合わせの部分を除く）
         * @param call 呼び出し
         * @param adminStatus 管理者の成功の状態コード
         * @param adminCode 管理者の結果の code（成功なら null）
         */
        private record Endpoint(
                String name,
                Function<Fixture, String> path,
                BiFunction<DslApi, Fixture, HttpResponse<String>> call,
                int adminStatus,
                String adminCode) {

            @Override
            public String toString() {
                return name;
            }
        }

        /** 契約 C6 の 10 本の API の一覧。 */
        static Stream<Endpoint> endpoints() {
            String root = DslApi.ROOT;
            return Stream.of(
                    new Endpoint("GET /status", f -> root + "/status", (api, f) -> api.get("/status"), 200, null),
                    new Endpoint("GET /preview", f -> root + "/preview", (api, f) -> api.get("/preview"), 200, null),
                    new Endpoint(
                            "POST /preview",
                            f -> root + "/preview",
                            (api, f) -> api.submit(sample("submitted"), "PASTE"),
                            201,
                            null),
                    new Endpoint("DELETE /preview", f -> root + "/preview", (api, f) -> api.discard(), 204, null),
                    new Endpoint(
                            "POST /preview/generate",
                            f -> root + "/preview/generate",
                            (api, f) -> api.generate(),
                            503,
                            "TARGET_DB_UNCONFIGURED"),
                    new Endpoint(
                            "GET /preview/download",
                            f -> root + "/preview/download",
                            (api, f) -> api.get("/preview/download"),
                            200,
                            null),
                    new Endpoint("POST /apply", f -> root + "/apply", (api, f) -> api.apply(f.previewId()), 200, null),
                    new Endpoint(
                            "GET /applied/download",
                            f -> root + "/applied/download",
                            (api, f) -> api.get("/applied/download"),
                            200,
                            null),
                    new Endpoint("GET /history", f -> root + "/history", (api, f) -> api.get("/history"), 200, null),
                    new Endpoint(
                            "POST /history/{revisionId}/restore",
                            f -> root + "/history/" + f.revisionId() + "/restore",
                            (api, f) -> api.restore(f.revisionId()),
                            201,
                            null));
        }

        @BeforeEach
        void setUpUsersAndFixture() {
            member = new DslApi(port, users.accessToken(users.createNonAdmin()));
            anonymous = new DslApi(port, null);

            HttpResponse<String> applied = api.apply(api.submitOk(sample("applied")));
            assertThat(applied.statusCode()).isEqualTo(200);
            String revisionId =
                    (String) DslApi.jsonList(api.get("/history")).getFirst().get("revisionId");
            String previewId = api.submitOk(sample("previewed"));
            fixture = new Fixture(previewId, revisionId);
        }

        /** 内部DB のプレビューと履歴の中身（比べるための写し）。 */
        private List<String> dslState() {
            List<String> previews = jdbc.query(
                    "SELECT preview_id, dsl_hash, source, placed_by_user_id, placed_at FROM dsl_previews",
                    (rs, rowNum) -> "preview|" + rs.getString(1) + "|" + rs.getString(2) + "|" + rs.getString(3) + "|"
                            + rs.getLong(4) + "|" + rs.getString(5));
            List<String> revisions = jdbc.query(
                    "SELECT revision_id, dsl_hash, source, applied_by_user_id, applied_at FROM dsl_applied_revisions"
                            + " ORDER BY sequence_no",
                    (rs, rowNum) -> "revision|" + rs.getString(1) + "|" + rs.getString(2) + "|" + rs.getString(3) + "|"
                            + rs.getLong(4) + "|" + rs.getString(5));
            return Stream.concat(previews.stream(), revisions.stream()).toList();
        }

        private List<AuditRows.AuditRow> notAdminDenials(String path) {
            return new AuditRows(jdbc)
                    .all().stream()
                            .filter(row -> "ACCESS_DENIED".equals(row.eventType()))
                            .filter(row -> "NOT_ADMIN".equals(row.failureReason()))
                            .filter(row -> path.equals(row.requestPath()))
                            .toList();
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("endpoints")
        @DisplayName("an anonymous request gets 401 and changes neither the preview nor the history")
        void anonymousIsRejected(Endpoint endpoint) {
            List<String> before = dslState();
            int dslAuditRows = audit.dslRows().size();

            HttpResponse<String> response = endpoint.call().apply(anonymous, fixture);

            assertThat(response.statusCode()).isEqualTo(401);
            assertThat(dslState()).isEqualTo(before);
            assertThat(audit.dslRows()).hasSize(dslAuditRows);
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("endpoints")
        @DisplayName("a user without the administrator flag gets 403, is audited, and changes nothing")
        void memberIsRejectedAndAudited(Endpoint endpoint) {
            List<String> before = dslState();
            int dslAuditRows = audit.dslRows().size();
            String path = endpoint.path().apply(fixture);
            int denials = notAdminDenials(path).size();

            HttpResponse<String> response = endpoint.call().apply(member, fixture);

            assertThat(response.statusCode()).isEqualTo(403);
            assertThat(DslApi.json(response)).containsEntry("code", "ACCESS_DENIED");
            assertThat(notAdminDenials(path)).hasSize(denials + 1);
            assertThat(dslState()).isEqualTo(before);
            assertThat(audit.dslRows()).hasSize(dslAuditRows);
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("endpoints")
        @DisplayName("an administrator gets the result of the API itself")
        void adminSucceeds(Endpoint endpoint) {
            HttpResponse<String> response = endpoint.call().apply(api, fixture);

            assertThat(response.statusCode()).isEqualTo(endpoint.adminStatus());
            if (endpoint.adminCode() != null) {
                assertThat(DslApi.json(response)).containsEntry("code", endpoint.adminCode());
            }
        }

        @Test
        @DisplayName("the list covers the ten APIs of contract C6")
        void coversEveryApi() {
            assertThat(endpoints().map(Endpoint::name))
                    .hasSize(10)
                    .doesNotHaveDuplicates()
                    .contains(
                            "GET /status",
                            "GET /preview",
                            "POST /preview",
                            "DELETE /preview",
                            "POST /preview/generate",
                            "GET /preview/download",
                            "POST /apply",
                            "GET /applied/download",
                            "GET /history",
                            "POST /history/{revisionId}/restore");
        }
    }
}
