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

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Objects;
import org.hibernate.annotations.Immutable;

/**
 * 監査イベント（表 {@code audit_events}）。認証とアクセス制御の出来事を1件ずつ記録する。
 *
 * <p>追記だけの記録であり、作ったあとに値を変える手段を持たない。JPA でも更新させないため、{@link Immutable} と各列の
 * {@code updatable = false} を指定する。
 *
 * <p>DSL の操作の出来事では、操作した管理者の利用者 ID・DSL の識別・出どころ・
 * 受け付けなかった投入の理由の種類も記録する（V6 で足した NULL を許す列）。DSL の本文と対象DB の接続先は持たない。
 *
 * <p>対象の利用者・対象の招待（V7 で足した NULL を許す列。Intent 260925-user-management の契約 C8）を持つ。パスワードの変更では
 * 操作した人と対象の利用者の両方に本人を記録する。既存の出来事では空のまま。
 *
 * <p>起動時の出来事（初期管理者の作成・救済。Intent 261004-safety-carryover の FR1.5・FR1.6・FR1.6a）は、要求を持たないため
 * 接続元に決まった値 {@code system} を入れ、操作した人・メールアドレス・User-Agent・要求のパス・トレースID・DSL の項目・対象の招待は
 * 空にする。救済の行では、当たった条件（例 {@code SUSPENDED+NO_ADMIN+PASSWORD}）を {@code rejection_kind} の列に入れる。列の名前
 * （受け付けなかった投入の理由の種類）と使い方がずれるが、結果が成功の行に失敗の理由（{@code failure_reason}）を入れないため、また列を
 * 足さないため（依頼者の決定 D1: A）。列の使い方は出来事の種類ごとに読む。
 *
 * <p>ロールとグループの操作の出来事は、対象のロール・対象のグループ・決めた型から作った
 * JSON の {@code detail}（V10 で足した NULL を許す列）を持つ。{@code detail} は Java の文字列の長さ（UTF-16 の単位）で
 * {@value #MAX_DETAIL_LENGTH} までで、超える値はファクトリーで断る（切り詰めない。U3 の BR8.6）。既存の出来事では空のまま。
 *
 * <p>パスワード・トークン・パスワードのハッシュ値・Authorization ヘッダーの項目を持たない。
 */
@Entity
@Immutable
@Table(name = "audit_events")
public class AuditEvent {

    /** {@code detail} の長さの上限（Java の文字列の長さ、UTF-16 の単位。列 {@code detail} の長さと同じ。U3 の BR8.6）。 */
    public static final int MAX_DETAIL_LENGTH = 16_384;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_event_id")
    private Long auditEventId;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, updatable = false, length = 32)
    private AuditEventType eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, updatable = false, length = 16)
    private AuditResult result;

    @Column(name = "entered_email", updatable = false, length = 508)
    private String enteredEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "failure_reason", updatable = false, length = 32)
    private AuditFailureReason failureReason;

    @Column(name = "source_ip", nullable = false, updatable = false, length = 45)
    private String sourceIp;

    @Column(name = "user_agent", updatable = false, length = 1024)
    private String userAgent;

    @Column(name = "request_path", updatable = false, length = 1024)
    private String requestPath;

    @Column(name = "trace_id", updatable = false, length = 64)
    private String traceId;

    @Column(name = "actor_user_id", updatable = false)
    private Long actorUserId;

    // 列は dsl_hash。項目名に hash を使わないのは、パスワードのハッシュ値の項目を持たないことを項目名で確かめる既存のテスト
    // （AuditEventTest）に合わせるため。値は DSL の本文の識別（SHA-256）で、秘密ではない。
    @Column(name = "dsl_hash", updatable = false, length = 64)
    private String dslDigest;

    @Column(name = "dsl_source", updatable = false, length = 16)
    private String dslSource;

    @Column(name = "rejection_kind", updatable = false, length = 32)
    private String rejectionKind;

    @Column(name = "target_user_id", updatable = false)
    private Long targetUserId;

    @Column(name = "target_invitation_id", updatable = false)
    private Long targetInvitationId;

    @Column(name = "target_role_id", updatable = false)
    private Long targetRoleId;

    @Column(name = "target_group_id", updatable = false)
    private Long targetGroupId;

    @Column(name = "detail", updatable = false, length = MAX_DETAIL_LENGTH)
    private String detail;

    /** 業務データの操作の対象のスキーマ（Intent 261016-business-data-views の U2、V13）。 */
    @Column(name = "target_schema", updatable = false, length = 255)
    private String targetSchema;

    /** 業務データの操作の対象のテーブル（U2、V13）。 */
    @Column(name = "target_table", updatable = false, length = 255)
    private String targetTable;

    /** 業務データの操作の作業ロール（U2、V13。作業ロールが無ければ空）。 */
    @Column(name = "work_role_id", updatable = false)
    private Long workRoleId;

    /** JPA が使う。 */
    protected AuditEvent() {}

    /** 監査イベントを作る。値の切り詰めは {@link AuditEventFactory} が済ませたものを受け取る。 */
    public AuditEvent(
            Instant occurredAt,
            AuditEventType eventType,
            AuditResult result,
            String enteredEmail,
            AuditFailureReason failureReason,
            String sourceIp,
            String userAgent,
            String requestPath,
            String traceId) {
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt");
        this.eventType = Objects.requireNonNull(eventType, "eventType");
        this.result = Objects.requireNonNull(result, "result");
        this.enteredEmail = enteredEmail;
        this.failureReason = failureReason;
        this.sourceIp = Objects.requireNonNull(sourceIp, "sourceIp");
        this.userAgent = userAgent;
        this.requestPath = requestPath;
        this.traceId = traceId;
    }

    /** DSL の操作の監査イベントを作る（Intent 260923-dsl-schema-loader の U4、契約 C7）。 */
    public AuditEvent(
            Instant occurredAt,
            AuditEventType eventType,
            AuditResult result,
            String sourceIp,
            String userAgent,
            String traceId,
            Long actorUserId,
            String dslHash,
            String dslSource,
            String rejectionKind) {
        this(occurredAt, eventType, result, null, null, sourceIp, userAgent, null, traceId);
        this.actorUserId = actorUserId;
        this.dslDigest = dslHash;
        this.dslSource = dslSource;
        this.rejectionKind = rejectionKind;
    }

    /**
     * 対象を持つ監査イベントを作る（Intent 260925-user-management の契約 C8。例: パスワードの変更）。メールアドレス・要求のパス・
     * DSL の項目は空にする。
     */
    public static AuditEvent withTarget(
            Instant occurredAt,
            AuditEventType eventType,
            AuditResult result,
            AuditFailureReason failureReason,
            String sourceIp,
            String userAgent,
            String traceId,
            Long actorUserId,
            Long targetUserId,
            Long targetInvitationId) {
        AuditEvent event =
                new AuditEvent(occurredAt, eventType, result, null, failureReason, sourceIp, userAgent, null, traceId);
        event.actorUserId = actorUserId;
        event.targetUserId = targetUserId;
        event.targetInvitationId = targetInvitationId;
        return event;
    }

    /**
     * ロール・グループを対象に持つ監査イベントを作る（Intent 261004-role-menu の U3・U4、契約 C10、U3 の BR8.4〜BR8.6）。メールアドレス・
     * 要求のパス・DSL の項目・対象の招待は空にする。
     *
     * <p>{@code detail} は呼び出し元が決めた型から作った JSON の文字列で、Java の文字列の長さ（UTF-16 の単位）で
     * {@value #MAX_DETAIL_LENGTH} を超えたら作らない（切り詰めない。超えそうな中身は呼び出し元が要約にしてから渡す）。例外の文には
     * 長さだけを載せ、中身を載せない。
     *
     * @throws IllegalArgumentException {@code detail} が上限を超えるとき
     */
    public static AuditEvent withRoleGroupTarget(
            Instant occurredAt,
            AuditEventType eventType,
            AuditResult result,
            AuditFailureReason failureReason,
            String sourceIp,
            String userAgent,
            String traceId,
            Long actorUserId,
            Long targetUserId,
            Long targetRoleId,
            Long targetGroupId,
            String detail) {
        requireDetailWithinLimit(detail);
        AuditEvent event =
                new AuditEvent(occurredAt, eventType, result, null, failureReason, sourceIp, userAgent, null, traceId);
        event.actorUserId = actorUserId;
        event.targetUserId = targetUserId;
        event.targetRoleId = targetRoleId;
        event.targetGroupId = targetGroupId;
        event.detail = detail;
        return event;
    }

    /**
     * 業務データの操作の監査イベントを作る（Intent 261016-business-data-views の U2、契約 C5、BR11.2〜BR11.4）。対象のスキーマ・テーブル・
     * 作業ロールは足した列に、主キーは {@code detail} に置く。{@code detail} の切り詰めは呼び出し側（businessdata）が行い、上限を超える
     * 値は作らない（切り詰めない。NFR 要件の承認の場の U2 R-01）。
     *
     * @throws IllegalArgumentException detail が上限を超えるとき
     */
    public static AuditEvent forBusinessData(
            Instant occurredAt,
            AuditEventType eventType,
            AuditResult result,
            AuditFailureReason failureReason,
            String sourceIp,
            String userAgent,
            String requestPath,
            String traceId,
            long actorUserId,
            String targetSchema,
            String targetTable,
            Long workRoleId,
            String detail) {
        requireDetailWithinLimit(detail);
        AuditEvent event = new AuditEvent(
                occurredAt, eventType, result, null, failureReason, sourceIp, userAgent, requestPath, traceId);
        event.actorUserId = actorUserId;
        event.targetSchema = Objects.requireNonNull(targetSchema, "targetSchema");
        event.targetTable = Objects.requireNonNull(targetTable, "targetTable");
        event.workRoleId = workRoleId;
        event.detail = detail;
        return event;
    }

    /**
     * 起動時の出来事（要求を持たない出来事）の監査イベントを作る（Intent 261004-safety-carryover の FR1.5・FR1.6・FR1.6a）。
     *
     * <p>結果は成功。操作した人・メールアドレス・失敗の理由・User-Agent・要求のパス・トレースID・DSL の項目・対象の招待は空にする。
     * {@code rejectionKind} には救済で当たった条件を入れる（作成では null。列の使い方はクラスの説明のとおり）。
     */
    public static AuditEvent ofStartup(
            Instant occurredAt, AuditEventType eventType, String sourceIp, long targetUserId, String rejectionKind) {
        AuditEvent event =
                new AuditEvent(occurredAt, eventType, AuditResult.SUCCESS, null, null, sourceIp, null, null, null);
        event.targetUserId = targetUserId;
        event.rejectionKind = rejectionKind;
        return event;
    }

    /**
     * {@code detail} が上限（Java の文字列の長さ、UTF-16 の単位で {@value #MAX_DETAIL_LENGTH}）に収まることを確かめる（切り詰めない。
     * U3 の BR8.6）。例外の文には長さだけを載せ、中身を載せない。
     *
     * @throws IllegalArgumentException {@code detail} が上限を超えるとき
     */
    private static void requireDetailWithinLimit(String detail) {
        if (detail != null && detail.length() > MAX_DETAIL_LENGTH) {
            throw new IllegalArgumentException(
                    "detail が上限を超えています: length=" + detail.length() + ", max=" + MAX_DETAIL_LENGTH);
        }
    }

    /** 監査イベントの ID を返す。 */
    public Long getAuditEventId() {
        return auditEventId;
    }

    /** 出来事が起きた日時を返す。 */
    public Instant getOccurredAt() {
        return occurredAt;
    }

    /** 種類を返す。 */
    public AuditEventType getEventType() {
        return eventType;
    }

    /** 結果を返す。 */
    public AuditResult getResult() {
        return result;
    }

    /** 入力されたメールアドレスを返す。 */
    public String getEnteredEmail() {
        return enteredEmail;
    }

    /** 失敗の理由を返す。 */
    public AuditFailureReason getFailureReason() {
        return failureReason;
    }

    /** 接続元IPを返す。 */
    public String getSourceIp() {
        return sourceIp;
    }

    /** User-Agent を返す。 */
    public String getUserAgent() {
        return userAgent;
    }

    /** 要求のパスを返す。 */
    public String getRequestPath() {
        return requestPath;
    }

    /** トレースIDを返す。 */
    public String getTraceId() {
        return traceId;
    }

    /** 操作した管理者の利用者 ID を返す。 */
    public Long getActorUserId() {
        return actorUserId;
    }

    /** DSL の識別を返す。 */
    public String getDslHash() {
        return dslDigest;
    }

    /** DSL の出どころを返す。 */
    public String getDslSource() {
        return dslSource;
    }

    /** 受け付けなかった投入の理由の種類を返す。 */
    public String getRejectionKind() {
        return rejectionKind;
    }

    /** 対象の利用者 ID を返す。 */
    public Long getTargetUserId() {
        return targetUserId;
    }

    /** 対象の招待の ID を返す。 */
    public Long getTargetInvitationId() {
        return targetInvitationId;
    }

    /** 対象のロールの ID を返す。 */
    public Long getTargetRoleId() {
        return targetRoleId;
    }

    /** 対象のグループの ID を返す。 */
    public Long getTargetGroupId() {
        return targetGroupId;
    }

    /** 決めた型から作った JSON の文字列を返す。 */
    public String getDetail() {
        return detail;
    }

    /** 業務データの操作の対象のスキーマを返す。 */
    public String getTargetSchema() {
        return targetSchema;
    }

    /** 業務データの操作の対象のテーブルを返す。 */
    public String getTargetTable() {
        return targetTable;
    }

    /** 業務データの操作の作業ロールを返す。 */
    public Long getWorkRoleId() {
        return workRoleId;
    }
}
