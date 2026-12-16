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
package cherry.mastersmith.audit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cherry.mastersmith.audit.repository.AuditEventRepository;
import cherry.mastersmith.auth.testsupport.SqlStatementCounter;
import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 監査イベントの表（V4）の結合テスト（組み込みの H2）。Intent 261004-role-menu の U3 で、V10 で足したロール・グループの対象と detail の
 * 3列（NULL 可・既定値なし）と、前の版の列だけの追記を足した（基盤の設計の読み直しの R-02）。
 *
 * <p>2巡目 段1で、監査イベントの保存の部品（{@link AuditEventRepository}。BR4.1、NFR1.3、NFR3.2）の追記の SQL の確かめ2つを、もとの
 * {@code AuditEventRepositoryIT} からここへ移した（文脈を1つ減らすため。発行した SQL を数える {@link SqlStatementCounter} を足した）。
 * もとのクラスの ID・発生の日時の順での読み取りの確かめ2つは、本体が使わない読み取りのメソッド（{@code findById}・
 * {@code findAllByOrderByOccurredAtAsc}）の確かめだったため消した（保存して読み直すことは {@link #savedAndReadBack()} が確かめる）。
 *
 * <p>2巡目 段3（テストの見直し）で、前の版の列だけの追記で V10 の3列が空になることの確かめ（{@code previousVersionInsertLeavesNewColumnsEmpty}）
 * を消した。すべての移行の後に前の版の列だけを追記し、V10 の3列を含む新しい6列が空になることは、移行の互換の
 * {@code AuditMigrationCompatibilityIT#previousVersionAppendsAfterTheMigration} が確かめる。空の列を読んだときに詳細が null になることは、
 * {@link #optionalColumnsMayStayEmpty()} に確かめを足した（ロール・グループの対象が空で読めることは {@link #roleGroupColumns()}、
 * 対象の利用者を読めることは {@link #targetColumns()} が確かめる）。
 */
@InternalDbSpringBootTest(
        properties = "spring.jpa.properties.hibernate.session_factory.statement_inspector="
                + "cherry.mastersmith.auth.testsupport.SqlStatementCounter")
class AuditSchemaIT {

    /** サロゲートペアで表される文字（絵文字）。 */
    private static final String EMOJI = "😀";

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    TransactionTemplate tx;

    @Autowired
    EntityManager entityManager;

    @Autowired
    AuditEventRepository repository;

    private AuditEvent persist(AuditEvent event) {
        return tx.execute(status -> {
            entityManager.persist(event);
            return event;
        });
    }

    private AuditEvent find(Long id) {
        return tx.execute(status -> entityManager.find(AuditEvent.class, id));
    }

    @Test
    @DisplayName("the U4 migration is applied successfully at startup")
    void migrationApplied() {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT \"version\", \"success\" FROM \"flyway_schema_history\" WHERE \"version\" = '4'");

        assertThat(rows).hasSize(1).allSatisfy(row -> assertThat(row).containsEntry("success", true));
    }

    @Test
    @DisplayName("an audit event is saved and read back with every column")
    void savedAndReadBack() {
        AuditEvent saved = persist(new AuditEvent(
                Instant.parse("2026-09-22T01:02:03Z"),
                AuditEventType.ACCESS_DENIED,
                AuditResult.FAILURE,
                "member@example.com",
                AuditFailureReason.NOT_ADMIN,
                "192.0.2.10",
                "Mozilla/5.0",
                "/api/admin/check",
                "0123456789abcdef"));

        AuditEvent found = find(saved.getAuditEventId());

        assertThat(saved.getAuditEventId()).isPositive();
        assertThat(found.getEventType()).isEqualTo(AuditEventType.ACCESS_DENIED);
        assertThat(found.getResult()).isEqualTo(AuditResult.FAILURE);
        assertThat(found.getEnteredEmail()).isEqualTo("member@example.com");
        assertThat(found.getFailureReason()).isEqualTo(AuditFailureReason.NOT_ADMIN);
        assertThat(found.getSourceIp()).isEqualTo("192.0.2.10");
        assertThat(found.getUserAgent()).isEqualTo("Mozilla/5.0");
        assertThat(found.getRequestPath()).isEqualTo("/api/admin/check");
        assertThat(found.getTraceId()).isEqualTo("0123456789abcdef");
    }

    @Test
    @DisplayName("the optional columns may stay empty")
    void optionalColumnsMayStayEmpty() {
        AuditEvent saved = persist(new AuditEvent(
                Instant.parse("2026-09-22T02:00:00Z"),
                AuditEventType.LOGIN_SUCCEEDED,
                AuditResult.SUCCESS,
                null,
                null,
                "192.0.2.11",
                null,
                null,
                null));

        AuditEvent found = find(saved.getAuditEventId());

        assertThat(found.getEnteredEmail()).isNull();
        assertThat(found.getFailureReason()).isNull();
        assertThat(found.getUserAgent()).isNull();
        assertThat(found.getRequestPath()).isNull();
        assertThat(found.getTraceId()).isNull();
        assertThat(found.getDetail()).isNull();
    }

    @Test
    @DisplayName("the V7 target columns are saved and read back, and stay empty for existing kinds of events")
    void targetColumns() {
        AuditEvent saved = persist(AuditEvent.withTarget(
                Instant.parse("2026-09-27T01:00:00Z"),
                AuditEventType.PASSWORD_CHANGED,
                AuditResult.FAILURE,
                AuditFailureReason.CURRENT_PASSWORD_MISMATCH,
                "192.0.2.20",
                "Mozilla/5.0",
                "trace-0020",
                21L,
                21L,
                null));
        AuditEvent existing = persist(new AuditEvent(
                Instant.parse("2026-09-27T01:00:01Z"),
                AuditEventType.LOGIN_SUCCEEDED,
                AuditResult.SUCCESS,
                null,
                null,
                "192.0.2.21",
                null,
                null,
                null));

        AuditEvent found = find(saved.getAuditEventId());

        assertThat(found.getEventType()).isEqualTo(AuditEventType.PASSWORD_CHANGED);
        assertThat(found.getFailureReason()).isEqualTo(AuditFailureReason.CURRENT_PASSWORD_MISMATCH);
        assertThat(found.getActorUserId()).isEqualTo(21L);
        assertThat(found.getTargetUserId()).isEqualTo(21L);
        assertThat(found.getTargetInvitationId()).isNull();
        assertThat(find(existing.getAuditEventId()).getTargetUserId()).isNull();
        assertThat(find(existing.getAuditEventId()).getTargetInvitationId()).isNull();
        List<Map<String, Object>> columns = jdbc.queryForList("SELECT COLUMN_NAME, IS_NULLABLE, DATA_TYPE"
                + " FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'AUDIT_EVENTS'"
                + " AND COLUMN_NAME IN ('TARGET_USER_ID', 'TARGET_INVITATION_ID')");
        assertThat(columns)
                .hasSize(2)
                .allSatisfy(column ->
                        assertThat(column).containsEntry("IS_NULLABLE", "YES").containsEntry("DATA_TYPE", "BIGINT"));
    }

    @Test
    @DisplayName("the V10 role, group and detail columns are nullable without defaults and keep a 16384-unit detail")
    void roleGroupColumns() {
        String detail = EMOJI.repeat(AuditEvent.MAX_DETAIL_LENGTH / 2);
        AuditEvent saved = persist(AuditEvent.withRoleGroupTarget(
                Instant.parse("2026-10-08T01:00:00Z"),
                AuditEventType.GROUP_RENAMED,
                AuditResult.SUCCESS,
                null,
                "192.0.2.40",
                "Mozilla/5.0",
                "trace-0040",
                41L,
                null,
                null,
                43L,
                detail));

        AuditEvent found = find(saved.getAuditEventId());

        assertThat(found.getEventType()).isEqualTo(AuditEventType.GROUP_RENAMED);
        assertThat(found.getActorUserId()).isEqualTo(41L);
        assertThat(found.getTargetRoleId()).isNull();
        assertThat(found.getTargetGroupId()).isEqualTo(43L);
        assertThat(found.getDetail()).isEqualTo(detail);
        List<Map<String, Object>> columns =
                jdbc.queryForList("SELECT COLUMN_NAME, IS_NULLABLE, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, COLUMN_DEFAULT"
                        + " FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'AUDIT_EVENTS'"
                        + " AND COLUMN_NAME IN ('TARGET_ROLE_ID', 'TARGET_GROUP_ID', 'DETAIL') ORDER BY COLUMN_NAME");
        assertThat(columns)
                .hasSize(3)
                .allSatisfy(column ->
                        assertThat(column).containsEntry("IS_NULLABLE", "YES").containsEntry("COLUMN_DEFAULT", null));
        assertThat(columns.get(0))
                .containsEntry("COLUMN_NAME", "DETAIL")
                .containsEntry("DATA_TYPE", "CHARACTER VARYING")
                .containsEntry("CHARACTER_MAXIMUM_LENGTH", 16_384L);
        assertThat(columns.get(1))
                .containsEntry("COLUMN_NAME", "TARGET_GROUP_ID")
                .containsEntry("DATA_TYPE", "BIGINT");
        assertThat(columns.get(2))
                .containsEntry("COLUMN_NAME", "TARGET_ROLE_ID")
                .containsEntry("DATA_TYPE", "BIGINT");
    }

    @Test
    @DisplayName("the V13 business data columns are nullable without defaults and keep the schema, table and work role")
    void businessDataColumns() {
        String name = EMOJI.repeat(127) + "x";
        AuditEvent saved = persist(AuditEvent.forBusinessData(
                Instant.parse("2026-10-20T01:00:00Z"),
                AuditEventType.BUSINESS_ROW_UPDATED,
                AuditResult.UNKNOWN,
                AuditFailureReason.BUSINESS_TARGET_DB_TIMEOUT,
                "192.0.2.42",
                "Mozilla/5.0",
                "/api/tables/rows",
                "trace-0042",
                44L,
                name,
                "item",
                45L,
                "{\"key\":{\"id\":\"1\"},\"keyTruncated\":false}"));

        AuditEvent found = find(saved.getAuditEventId());

        assertThat(found.getResult()).as("UNKNOWN は移行なしで result に入る").isEqualTo(AuditResult.UNKNOWN);
        assertThat(found.getFailureReason()).isEqualTo(AuditFailureReason.BUSINESS_TARGET_DB_TIMEOUT);
        assertThat(found.getTargetSchema()).isEqualTo(name);
        assertThat(found.getTargetTable()).isEqualTo("item");
        assertThat(found.getWorkRoleId()).isEqualTo(45L);
        assertThat(found.getRequestPath()).isEqualTo("/api/tables/rows");
        List<Map<String, Object>> columns =
                jdbc.queryForList("SELECT COLUMN_NAME, IS_NULLABLE, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, COLUMN_DEFAULT"
                        + " FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'AUDIT_EVENTS'"
                        + " AND COLUMN_NAME IN ('TARGET_SCHEMA', 'TARGET_TABLE', 'WORK_ROLE_ID') ORDER BY COLUMN_NAME");
        assertThat(columns)
                .hasSize(3)
                .allSatisfy(column ->
                        assertThat(column).containsEntry("IS_NULLABLE", "YES").containsEntry("COLUMN_DEFAULT", null));
        assertThat(columns.get(0))
                .containsEntry("COLUMN_NAME", "TARGET_SCHEMA")
                .containsEntry("DATA_TYPE", "CHARACTER VARYING")
                .containsEntry("CHARACTER_MAXIMUM_LENGTH", 255L);
        assertThat(columns.get(1))
                .containsEntry("COLUMN_NAME", "TARGET_TABLE")
                .containsEntry("CHARACTER_MAXIMUM_LENGTH", 255L);
        assertThat(columns.get(2)).containsEntry("COLUMN_NAME", "WORK_ROLE_ID").containsEntry("DATA_TYPE", "BIGINT");
    }

    @Test
    @DisplayName("the required columns are rejected when missing")
    void requiredColumnsAreRejected() {
        assertThatThrownBy(() -> jdbc.update(
                        "INSERT INTO audit_events (occurred_at, event_type, result, source_ip)"
                                + " VALUES (?, 'LOGIN_FAILED', 'FAILURE', NULL)",
                        OffsetDateTime.now()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("occurred_at is stored as an instant and does not shift with the JVM time zone")
    void occurredAtIsAnInstant() {
        assertThat(TimeZone.getDefault().toZoneId()).isEqualTo(ZoneId.of("Asia/Tokyo"));
        Instant occurredAt = Instant.parse("2026-09-22T15:30:00Z");

        AuditEvent saved = persist(new AuditEvent(
                occurredAt,
                AuditEventType.LOGGED_OUT,
                AuditResult.SUCCESS,
                "user@example.com",
                null,
                "192.0.2.12",
                null,
                null,
                null));

        OffsetDateTime stored = jdbc.queryForObject(
                "SELECT occurred_at FROM audit_events WHERE audit_event_id = ?",
                OffsetDateTime.class,
                saved.getAuditEventId());

        assertThat(stored.toInstant()).isEqualTo(occurredAt);
        assertThat(find(saved.getAuditEventId()).getOccurredAt()).isEqualTo(occurredAt);
    }

    @Test
    @DisplayName("the table carries exactly one index on the time of the event")
    void oneIndexOnOccurredAt() {
        List<String> columns = jdbc.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.INDEX_COLUMNS"
                        + " WHERE TABLE_NAME = 'AUDIT_EVENTS' AND INDEX_NAME = 'IX_AUDIT_EVENTS_OCCURRED_AT'",
                String.class);

        assertThat(columns).containsExactly("OCCURRED_AT");
    }

    @Test
    @DisplayName("values at the truncation limit, including surrogate pairs, fit into the columns")
    void truncatedValuesFitIntoTheColumns() {
        String email = AuditText.enteredEmail(EMOJI.repeat(400));
        String userAgent = AuditText.userAgent(EMOJI.repeat(700));
        String requestPath = AuditText.requestPath(EMOJI.repeat(700));

        AuditEvent saved = persist(new AuditEvent(
                Instant.parse("2026-09-22T03:00:00Z"),
                AuditEventType.ACCESS_DENIED,
                AuditResult.FAILURE,
                email,
                AuditFailureReason.TOKEN_INVALID,
                "2001:db8:0000:0000:0000:0000:0000:0001",
                userAgent,
                requestPath,
                null));

        AuditEvent found = find(saved.getAuditEventId());

        assertThat(email).hasSize(508);
        assertThat(userAgent).hasSize(1024);
        assertThat(found.getEnteredEmail()).isEqualTo(email);
        assertThat(found.getUserAgent()).isEqualTo(userAgent);
        assertThat(found.getRequestPath()).isEqualTo(requestPath);
    }

    private AuditEvent appendedEvent(Instant occurredAt, AuditEventType eventType) {
        return new AuditEvent(
                occurredAt,
                eventType,
                eventType == AuditEventType.LOGIN_FAILED ? AuditResult.FAILURE : AuditResult.SUCCESS,
                "user@example.com",
                eventType == AuditEventType.LOGIN_FAILED ? AuditFailureReason.PASSWORD_MISMATCH : null,
                "192.0.2.10",
                "Mozilla/5.0",
                null,
                "trace-0001");
    }

    private AuditEvent append(AuditEvent auditEvent) {
        return tx.execute(status -> repository.save(auditEvent));
    }

    @Test
    @DisplayName("appending one audit event issues exactly one insert and reads no other table")
    void appendIssuesOneInsertOnly() {
        SqlStatementCounter.start();
        append(appendedEvent(Instant.parse("2026-09-22T07:00:00Z"), AuditEventType.LOGIN_FAILED));
        Map<String, List<String>> byThread = SqlStatementCounter.stop();

        assertThat(byThread).hasSize(1);
        assertThat(byThread.values().iterator().next()).containsExactly("insert audit_events");
    }

    @Test
    @DisplayName("saving the same audit event again never issues an update")
    void savedRowIsNeverUpdated() {
        AuditEvent saved = append(appendedEvent(Instant.parse("2026-09-22T08:00:00Z"), AuditEventType.LOGGED_OUT));

        SqlStatementCounter.start();
        tx.execute(status -> repository.save(saved));
        Map<String, List<String>> byThread = SqlStatementCounter.stop();

        assertThat(byThread.values().stream().flatMap(List::stream))
                .as("追記だけの表であり、更新の SQL は出ない")
                .noneMatch(kind -> kind.startsWith("update"));
    }

    /**
     * 監査の表は、記録の項目の列だけを持つ（パスワード・トークン・ハッシュ・Authorization ヘッダーの列を持たない。もとは
     * {@code AuditSecretLeakIT#recordedTypesAndColumns} の列の一覧の確かめ。3巡目 伏せ字で移した。BR2.3、NFR3.1）。
     */
    @Test
    @DisplayName("the audit table has no column beyond the recorded fields")
    void noColumnBeyondTheRecordedFields() {
        List<String> columns = jdbc.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'AUDIT_EVENTS'", String.class);
        assertThat(columns)
                .containsExactlyInAnyOrder(
                        "AUDIT_EVENT_ID",
                        "OCCURRED_AT",
                        "EVENT_TYPE",
                        "RESULT",
                        "ENTERED_EMAIL",
                        "FAILURE_REASON",
                        "SOURCE_IP",
                        "USER_AGENT",
                        "REQUEST_PATH",
                        "TRACE_ID",
                        // Intent 260923-dsl-schema-loader の U4 の V6 で足した、DSL の操作の列（契約 C7。本文・接続先は持たない）
                        "ACTOR_USER_ID",
                        "DSL_HASH",
                        "DSL_SOURCE",
                        "REJECTION_KIND",
                        // Intent 260925-user-management の U2 の V7 で足した、対象の列（契約 C8。パスワード・トークンは持たない）
                        "TARGET_USER_ID",
                        "TARGET_INVITATION_ID",
                        // Intent 261004-role-menu の U3 の V10 で足した、ロール・グループの対象と detail の列（契約 C10。detail は
                        // 決めた型からの JSON で、メールアドレス・氏名・パスワード・トークンを持たない）
                        "TARGET_ROLE_ID",
                        "TARGET_GROUP_ID",
                        "DETAIL",
                        // Intent 261016-business-data-views の U2 の V13 で足した、業務データの操作の対象の列（契約 C5。スキーマ・テーブルは
                        // 写しの DSL の名前、作業ロールは ID で、行の値・接続先を持たない。主キーは detail）
                        "TARGET_SCHEMA",
                        "TARGET_TABLE",
                        "WORK_ROLE_ID");
    }
}
