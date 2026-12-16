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
package cherry.mastersmith.audit.service;

import cherry.mastersmith.access.domain.AdminAccessDeniedEvent;
import cherry.mastersmith.audit.domain.AuditEvent;
import cherry.mastersmith.audit.domain.AuditEventFactory;
import cherry.mastersmith.audit.domain.AuditEventType;
import cherry.mastersmith.auth.domain.AuthenticationEvent;
import cherry.mastersmith.businessdata.domain.BusinessDataChangedEvent;
import cherry.mastersmith.dslmanage.domain.DslOperationEvent;
import cherry.mastersmith.group.domain.GroupAuditEvent;
import cherry.mastersmith.invitation.domain.InvitationCancelledEvent;
import cherry.mastersmith.invitation.domain.InvitationIssuedEvent;
import cherry.mastersmith.invitation.domain.InvitationResentEvent;
import cherry.mastersmith.invitation.domain.RegistrationCompletedEvent;
import cherry.mastersmith.invitation.domain.RegistrationFailedEvent;
import cherry.mastersmith.role.domain.RoleAuditEvent;
import cherry.mastersmith.user.domain.InitialAdminCreatedEvent;
import cherry.mastersmith.user.domain.InitialAdminRescuedEvent;
import cherry.mastersmith.user.domain.PasswordChangedEvent;
import cherry.mastersmith.useradmin.domain.UserAdminAuditEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.spi.LoggingEventBuilder;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * U2 の認証の出来事と U3 のアクセス拒否の出来事、DSL の操作の出来事（Intent 260923-dsl-schema-loader の U4）、パスワードの変更の
 * 出来事（Intent 260925-user-management の U2）、招待と登録の出来事（同じ Intent の U3）、利用者の管理の操作の出来事（Intent
 * 260930-user-admin の U3）、初期管理者の作成と救済の出来事（Intent 261004-safety-carryover の FR1.5）、グループの操作の出来事
 * （Intent 261004-role-menu の U3）、ロールの操作の出来事（同じ Intent の U4）、業務データの操作の出来事（Intent
 * 261016-business-data-views の U2）を受け取り、監査イベントを1件ずつ追記する（BR1.1〜BR1.6、BR3.1、BR3.2）。
 *
 * <p>どちらの受け取りも {@link TransactionalEventListener} の確定の後（{@link TransactionPhase#AFTER_COMMIT}）で、
 * トランザクションが無いときも受け取る設定（{@code fallbackExecution = true}）にする
 * （{@code nfr-design/reliability-design.md} 1章）。
 *
 * <ul>
 *   <li>U2 の出来事はトランザクションの中で知らされるため、確定の後に同じスレッドで受け取る。取り消されたら受け取りは呼ばれず、
 *       記録もされない（BR1.4）。
 *   <li>U3 の出来事は 401／403 の処理（トランザクションの外）で知らされるため、要求と同じスレッドで、応答を書く前にその場で
 *       受け取る。
 * </ul>
 *
 * <p>ほかの受け取り側の失敗で監査の記録が飛ばないよう、最優先の順番で受け取る。組み立て・トランザクションの開始・追記・確定の
 * すべてを受け止め、呼び出し元へ伝えない。再試行しない（BR3.1、NFR10.1）。
 *
 * <p>組み立て（出来事から監査イベントを作ること）に失敗したときの ERROR には、どの出来事でも、監査の種類（{@code auditEventType}）と
 * 例外のクラスの名前（{@code exceptionType}）だけを載せ、出来事の値は写さない。出来事の側が作る時点で値を確かめている（必須の値・
 * 組み合わせ）ため、本番では起きない経路である（Intent 260930-user-admin の gate-decisions.md も同じ見方）。2巡目のリファクタリング
 * （2026-12-16、依頼者の決定）で、出来事の種類ごとに出来事の値を写し、書き込みの失敗と同じキーで出していた形（Intent
 * 260922-auth-audit-base の u4-audit-log の code-summary.md 3節「組み立てに失敗した場合は元の出来事から同じキーの…」）から、この形に
 * 変えた（設計の記録との差）。原因（例外）を載せるかは、書き込みの失敗と同じ扱いのまま（業務データだけ載せない。BR11.5）。
 */
@Component
public class AuditEventListener {

    /** 遅い書き込みとみなす時間（ミリ秒。設定にはしない。計画の C5）。 */
    static final long SLOW_WRITE_THRESHOLD_MILLIS = 200;

    /** 書き込みの失敗の ERROR のメッセージ（固定の文。例外のメッセージは使わない。NFR10.3）。 */
    static final String FAILURE_MESSAGE = "監査イベントの記録に失敗しました";

    /** 遅い書き込みの WARN のメッセージ。 */
    static final String SLOW_WRITE_MESSAGE = "監査イベントの記録に時間がかかりました";

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditEventListener.class);

    private final AuditEventRecorder recorder;

    private final LongSupplier nanoTime;

    /**
     * 作る。
     *
     * @param recorder 新しいトランザクションでの追記
     * @param nanoTime 書き込みの時間の測り方
     */
    public AuditEventListener(AuditEventRecorder recorder, LongSupplier nanoTime) {
        this.recorder = recorder;
        this.nanoTime = nanoTime;
    }

    /**
     * U2 の認証の出来事を受け取り、監査イベントを追記する。
     *
     * @param event 認証の出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onAuthenticationEvent(AuthenticationEvent event) {
        record(() -> AuditEventFactory.from(event), () -> event == null ? null : event.eventType());
    }

    /**
     * U3 のアクセス拒否の出来事を受け取り、監査イベントを追記する。
     *
     * @param event アクセス拒否の出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onAdminAccessDeniedEvent(AdminAccessDeniedEvent event) {
        record(() -> AuditEventFactory.from(event), () -> event == null ? null : event.eventType());
    }

    /**
     * DSL の操作の出来事を受け取り、監査イベントを追記する（Intent 260923-dsl-schema-loader の U4、契約 C7、BR7.1〜BR7.3）。
     *
     * <p>U4 は出来事を元の操作の確定の後に、トランザクションの外で知らせるため、要求と同じスレッドでその場で受け取る。巻き戻った操作の
     * 出来事は知らされない。
     *
     * @param event DSL の操作の出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onDslOperationEvent(DslOperationEvent event) {
        record(() -> AuditEventFactory.from(event), () -> event == null ? null : event.type());
    }

    /**
     * パスワードの変更の出来事を受け取り、監査イベントを追記する（Intent 260925-user-management の U2、契約 C8、BR7.2・BR7.3）。
     *
     * <ul>
     *   <li>成功は変更のトランザクションの中で知らされるため、確定の後に受け取る。巻き戻った変更の出来事は受け取らない
     *   <li>今のパスワードの誤りはトランザクションの外で知らされるため、要求と同じスレッドでその場で受け取る
     * </ul>
     *
     * @param event パスワードの変更の出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onPasswordChangedEvent(PasswordChangedEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.PASSWORD_CHANGED);
    }

    /**
     * 招待したことの出来事を受け取り、監査イベントを追記する（Intent 260925-user-management の U3、契約 C8、BR8.1・BR8.5）。招待の
     * トランザクションの中で知らされるため、確定の後に受け取る。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onInvitationIssuedEvent(InvitationIssuedEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.INVITATION_ISSUED);
    }

    /**
     * 招待を送り直したことの出来事を受け取り、監査イベントを追記する（U3、BR8.1・BR8.5）。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onInvitationResentEvent(InvitationResentEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.INVITATION_RESENT);
    }

    /**
     * 招待を取り消したことの出来事を受け取り、監査イベントを追記する（U3、BR8.1・BR8.5）。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onInvitationCancelledEvent(InvitationCancelledEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.INVITATION_CANCELLED);
    }

    /**
     * 登録を完了したことの出来事を受け取り、監査イベントを追記する（U3、BR8.2・BR8.5）。巻き戻った完了の出来事は受け取らない。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onRegistrationCompletedEvent(RegistrationCompletedEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.REGISTRATION_COMPLETED);
    }

    /**
     * 登録の完了の要求のリンクの拒否の出来事を受け取り、監査イベントを追記する（U3、BR8.3・BR8.5）。トランザクションの外で知らされる
     * ため、要求と同じスレッドでその場で受け取る。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onRegistrationFailedEvent(RegistrationFailedEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.REGISTRATION_FAILED);
    }

    /**
     * 利用者の管理の操作の出来事を受け取り、監査イベントを追記する（Intent 260930-user-admin の U3、契約 C6、BR6.1〜BR6.3）。
     *
     * <p>成功も業務の拒否も、業務処理のトランザクションの中で知らされ、確定の後に受け取る（拒否は書き込みなしで確定する）。巻き戻った
     * 操作の出来事は受け取らない。書き込みの失敗は応答を変えず、ERROR を1回出す。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onUserAdminAuditEvent(UserAdminAuditEvent event) {
        record(
                () -> AuditEventFactory.from(event),
                () -> event == null ? null : AuditEventFactory.userAdminEventTypeOf(event.operation()));
    }

    /**
     * グループの操作の出来事を受け取り、監査イベントを追記する（Intent 261004-role-menu の U3、契約 C10、BR8.1・BR8.2、NFR3.5）。
     *
     * <p>成功は操作のトランザクションの中で、業務の拒否は1つ目を巻き戻した後の2つ目のトランザクション（書き込みなし）の中で知らされ、
     * どちらも確定の後に受け取る。巻き戻った操作の出来事は受け取らない。書き込みの失敗は応答を変えず、ERROR を1回出す（既存の扱い）。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onGroupAuditEvent(GroupAuditEvent event) {
        record(
                () -> AuditEventFactory.from(event),
                () -> event == null ? null : AuditEventFactory.groupEventTypeOf(event.operation()));
    }

    /**
     * ロールの操作の出来事を受け取り、監査イベントを追記する（Intent 261004-role-menu の U4、契約 C10、BR11.1・BR11.2、NFR3.5）。
     *
     * <p>成功は操作のトランザクションの中で、業務の拒否と違反の読み替えは1つ目を巻き戻した後の2つ目のトランザクション（書き込みなし）の
     * 中で知らされ、どちらも確定の後に受け取る。巻き戻った操作の出来事は受け取らない。書き込みの失敗は応答を変えず、ERROR を1回出す
     * （既存の扱い）。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onRoleAuditEvent(RoleAuditEvent event) {
        record(
                () -> AuditEventFactory.from(event),
                () -> event == null ? null : AuditEventFactory.roleEventTypeOf(event.operation()));
    }

    /**
     * 業務データの操作の出来事を受け取り、監査イベントを追記する（Intent 261016-business-data-views の U2、契約 C5、BR11.1〜BR11.5）。
     *
     * <p>出来事は書き込みの口から戻った後（対象DB の接続を返した後）か、主キー・ビューの決まりで拒んだ直後に、内部DB のトランザクションの
     * 外で知らされるため、要求と同じスレッドでその場で受け取る（{@code fallbackExecution = true}）。書き込みの失敗は応答を変えず、ERROR を
     * 1回出す。ERROR には {@code detail}・主キーの値・例外（原因）を載せず、主キーのカラムの数・{@code keyTruncated}・例外のクラスの
     * 名前だけを載せる（BR11.5、NFR8.4。H2 の例外の文に detail の値が入るため。試しの W11）。ほかの出来事の ERROR は変えない。組み立てに
     * 失敗したときは、ほかの出来事と同じく種類と例外のクラスの名前だけを載せ、例外（原因）は載せない。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onBusinessDataChanged(BusinessDataChangedEvent event) {
        // 書き込みの失敗では出来事から項目を作る。どちらの失敗でも例外（原因）を載せない。
        record(
                () -> AuditEventFactory.from(event),
                () -> event == null ? null : AuditEventFactory.businessDataEventTypeOf(event.operation()),
                auditEvent -> businessDataFields(event),
                false);
    }

    /**
     * 業務データの出来事の書き込みに失敗したときに ERROR に載せる項目（BR11.5）。{@code detail}・主キーの値を載せず、主キーの
     * カラムの数と {@code keyTruncated} だけを載せる。
     */
    private static Map<String, Object> businessDataFields(BusinessDataChangedEvent event) {
        Map<String, Object> fields = fields(
                AuditEventFactory.businessDataEventTypeOf(event.operation()),
                AuditEventFactory.businessDataResultOf(event.result()),
                event.occurredAt(),
                null,
                AuditEventFactory.businessDataFailureReasonOf(event.reason()),
                event.origin().sourceIp(),
                event.origin().userAgent(),
                event.origin().requestPath(),
                event.origin().traceId());
        fields.put("actorUserId", event.actorUserId());
        fields.put("targetSchema", event.schema());
        fields.put("targetTable", event.table());
        fields.put("workRoleId", event.workRoleId());
        fields.put("keyColumnCount", event.keyColumnCount());
        fields.put("keyTruncated", event.keyTruncated());
        return fields;
    }

    /**
     * 初期管理者の作成の出来事を受け取り、監査イベントを追記する（Intent 261004-safety-carryover の FR1.5・FR1.8）。
     *
     * <p>作成の確定の後に、トランザクションの外で知らされるため、起動と同じスレッドでその場で受け取る。書き込みの失敗は起動を止めず、
     * ERROR を1回出す。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onInitialAdminCreated(InitialAdminCreatedEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.INITIAL_ADMIN_CREATED);
    }

    /**
     * 初期管理者の救済の出来事を受け取り、監査イベントを追記する（Intent 261004-safety-carryover の FR1.5・FR1.6a・FR1.8）。
     *
     * <p>救済のトランザクションの中で知らされるため、確定の後に受け取る。巻き戻った救済の出来事は受け取らない（FR1.2a）。書き込みの
     * 失敗は救済を巻き戻さず、起動も止めず、ERROR を1回出す。
     *
     * @param event 出来事
     */
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onInitialAdminRescued(InitialAdminRescuedEvent event) {
        record(() -> AuditEventFactory.from(event), () -> AuditEventType.INITIAL_ADMIN_RESCUED);
    }

    /**
     * 監査イベントを組み立てて追記し、失敗を受け止めて ERROR を1回出す（例外（原因）を載せる）。書き込みに失敗したときは、組み立てた
     * 監査イベントの項目を載せる。
     *
     * @param builder 監査イベントの組み立て
     * @param eventType 組み立てに失敗したときに ERROR に載せる種類（出来事が無いときは null）
     */
    private void record(Supplier<AuditEvent> builder, Supplier<?> eventType) {
        record(builder, eventType, AuditEventListener::fields, true);
    }

    /**
     * 監査イベントを組み立てて追記し、失敗を受け止めて ERROR を1回出す。メッセージは固定の文で、例外のメッセージは使わない。最後に例外の
     * クラスの名前を載せる（NFR10.3）。
     *
     * <ul>
     *   <li>組み立てに失敗したときは、種類だけを載せる（出来事の値は写さない。2巡目のリファクタリング。クラスの説明を参照）
     *   <li>書き込みに失敗したときは、記録しようとした項目（メールアドレスを含む）をキーと値で載せる
     * </ul>
     *
     * @param builder 監査イベントの組み立て
     * @param eventType 組み立てに失敗したときに ERROR に載せる種類（出来事が無いときは null）
     * @param writeFailureFields 書き込みに失敗したときに ERROR に載せる項目（組み立てた監査イベントを受ける）
     * @param withCause ERROR に例外（原因）を載せるか
     */
    private void record(
            Supplier<AuditEvent> builder,
            Supplier<?> eventType,
            Function<AuditEvent, Map<String, Object>> writeFailureFields,
            boolean withCause) {
        AuditEvent auditEvent = null;
        try {
            auditEvent = builder.get();
            long start = nanoTime.getAsLong();
            recorder.record(auditEvent);
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(nanoTime.getAsLong() - start);
            if (elapsedMillis > SLOW_WRITE_THRESHOLD_MILLIS) {
                LOGGER.atWarn()
                        .addKeyValue("auditEventType", auditEvent.getEventType())
                        .addKeyValue("elapsedMs", elapsedMillis)
                        .log(SLOW_WRITE_MESSAGE);
            }
            // 成功したときは、監査の内容をアプリのログに出さない（二重の記録にしない。BR3.2）。
        } catch (RuntimeException e) {
            LoggingEventBuilder error = LOGGER.atError();
            if (auditEvent == null) {
                error = error.addKeyValue("auditEventType", eventType.get());
            } else {
                for (Map.Entry<String, Object> field :
                        writeFailureFields.apply(auditEvent).entrySet()) {
                    error = error.addKeyValue(field.getKey(), field.getValue());
                }
            }
            error = error.addKeyValue("exceptionType", e.getClass().getName());
            if (withCause) {
                error = error.setCause(e);
            }
            error.log(FAILURE_MESSAGE);
        }
    }

    /**
     * 書き込みに失敗したときに ERROR に載せる、記録しようとした監査イベントの項目を並べる。操作した人がいる出来事は操作した人を、DSL の
     * 操作ならさらに DSL の項目（本文と接続先は持たない）を足す。対象（利用者・招待）を持つ出来事は対象の2項目（Intent
     * 260925-user-management の契約 C8）を足す。ロール・グループの対象と detail は値があるときだけ足す（Intent 261004-role-menu の U3、
     * 契約 C10、計画の D-10。既存の出来事の項目は変えない）。
     */
    private static Map<String, Object> fields(AuditEvent auditEvent) {
        Map<String, Object> fields = fields(
                auditEvent.getEventType(),
                auditEvent.getResult(),
                auditEvent.getOccurredAt(),
                auditEvent.getEnteredEmail(),
                auditEvent.getFailureReason(),
                auditEvent.getSourceIp(),
                auditEvent.getUserAgent(),
                auditEvent.getRequestPath(),
                auditEvent.getTraceId());
        if (auditEvent.getActorUserId() != null) {
            fields.put("actorUserId", auditEvent.getActorUserId());
            if (auditEvent.getEventType().isDslOperation()) {
                fields.put("dslHash", auditEvent.getDslHash());
                fields.put("dslSource", auditEvent.getDslSource());
                fields.put("rejectionKind", auditEvent.getRejectionKind());
            }
        }
        if (auditEvent.getTargetUserId() != null || auditEvent.getTargetInvitationId() != null) {
            fields.put("targetUserId", auditEvent.getTargetUserId());
            fields.put("targetInvitationId", auditEvent.getTargetInvitationId());
        }
        if (auditEvent.getTargetRoleId() != null) {
            fields.put("targetRoleId", auditEvent.getTargetRoleId());
        }
        if (auditEvent.getTargetGroupId() != null) {
            fields.put("targetGroupId", auditEvent.getTargetGroupId());
        }
        if (auditEvent.getDetail() != null) {
            fields.put("detail", auditEvent.getDetail());
        }
        return fields;
    }

    private static Map<String, Object> fields(
            Object eventType,
            Object result,
            Object occurredAt,
            String enteredEmail,
            Object failureReason,
            String sourceIp,
            String userAgent,
            String requestPath,
            String traceId) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("auditEventType", eventType);
        fields.put("result", result);
        fields.put("occurredAt", occurredAt);
        fields.put("enteredEmail", enteredEmail);
        fields.put("failureReason", failureReason);
        fields.put("sourceIp", sourceIp);
        fields.put("userAgent", userAgent);
        fields.put("requestPath", requestPath);
        fields.put("auditTraceId", traceId);
        return fields;
    }
}
