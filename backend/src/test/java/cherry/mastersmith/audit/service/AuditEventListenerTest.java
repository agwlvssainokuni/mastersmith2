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

import static cherry.mastersmith.common.testsupport.LogEvents.keyValueObjects;
import static cherry.mastersmith.common.testsupport.LogEvents.keyValues;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import cherry.mastersmith.access.domain.AccessEventType;
import cherry.mastersmith.access.domain.AdminAccessDeniedEvent;
import cherry.mastersmith.audit.domain.AuditEvent;
import cherry.mastersmith.audit.domain.AuditEventFactory;
import cherry.mastersmith.audit.domain.AuditEventType;
import cherry.mastersmith.audit.domain.AuditFailureReason;
import cherry.mastersmith.auth.domain.AuthenticationEvent;
import cherry.mastersmith.auth.domain.AuthenticationEventType;
import cherry.mastersmith.auth.domain.ClientInfo;
import cherry.mastersmith.auth.domain.LoginFailureReason;
import cherry.mastersmith.businessdata.domain.BusinessDataAuditReason;
import cherry.mastersmith.businessdata.domain.BusinessDataAuditResult;
import cherry.mastersmith.businessdata.domain.BusinessDataChangedEvent;
import cherry.mastersmith.businessdata.domain.WriteOperation;
import cherry.mastersmith.businessdata.domain.WriteOrigin;
import cherry.mastersmith.common.request.domain.RequestOrigin;
import cherry.mastersmith.common.testsupport.LogEvents;
import cherry.mastersmith.dslmanage.domain.DslOperationEvent;
import cherry.mastersmith.dslmanage.domain.DslOperationType;
import cherry.mastersmith.dslmanage.domain.DslSource;
import cherry.mastersmith.group.domain.GroupAuditDetail;
import cherry.mastersmith.group.domain.GroupAuditEvent;
import cherry.mastersmith.group.domain.GroupAuditFailure;
import cherry.mastersmith.group.domain.GroupOperation;
import cherry.mastersmith.role.domain.RoleAuditDetail;
import cherry.mastersmith.role.domain.RoleAuditEvent;
import cherry.mastersmith.role.domain.RoleOperation;
import cherry.mastersmith.user.domain.PasswordChangedEvent;
import cherry.mastersmith.useradmin.domain.AdminOperation;
import cherry.mastersmith.useradmin.domain.UserAdminAuditEvent;
import cherry.mastersmith.useradmin.domain.UserAdminAuditFailure;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 受け取りと記録の単体テスト（BR1.1〜BR1.3、BR3.1、BR3.2、NFR10.1、NFR10.3）。
 *
 * <p>段4（テストの見直し）で、出来事の種類ごとに分かれていた4つのクラス（もとの {@code AuditDslEventListenerTest}・
 * {@code AuditGroupEventListenerTest}・{@code AuditRoleEventListenerTest}・{@code AuditBusinessDataEventListenerTest}）を、このクラスの
 * 組（{@link Dsl}・{@link Group}・{@link Role}・{@code GroupAndRole}・{@link BusinessData}）にまとめた。受け手の宣言の確かめ
 * （{@link #receivesAfterCommit}）は、3つのクラスの写しをメソッドの一覧の表にした。
 *
 * <p>2巡目 段4（2026-12-16、依頼者の決定）で、組み立てに失敗したときの ERROR を種類と例外のクラスの名前だけにしたため、出来事の種類
 * ごとに分かれていた組み立ての失敗の確かめ（出来事が無い・写し取りが受け付けない形）を、受け取りの口を引数の組にした組
 * {@link BuildFailure} の2つの表に書き換え、組 {@code GroupAndRole} を無くした。
 *
 * <p>3巡目（層の重なり）で、結合テスト（{@code AuditAuthenticationEventsIT}・{@code AuditWriteFailureIT}・
 * {@code PasswordChangedAuditIT}・{@code InvitationAuditWriteFailureIT}・{@code UserAdminAuditWriteFailureIT}・
 * {@code GroupAuditWriteFailureIT}・{@code RoleAuditWriteFailureIT}・{@code BusinessDataWriteAuditIT}・{@code InitialAdminRescueIT}）が
 * 同じ入力と結果を確かめる、記録1回と書き込みの失敗の ERROR の確かめを消した。
 */
class AuditEventListenerTest {

    private static final Instant OCCURRED_AT = Instant.parse("2026-09-22T01:02:03Z");

    private static final String EMAIL = "user@example.com";

    private static final ClientInfo CLIENT = new ClientInfo("192.0.2.10", "Mozilla/5.0", "trace-0001");

    private final AuditEventRecorder recorder = mock(AuditEventRecorder.class);

    private final LongSupplier nanoTime = mock(LongSupplier.class);

    private AuditEventListener listener() {
        return new AuditEventListener(recorder, nanoTime);
    }

    /**
     * 書き込みに 1 ミリ秒かかる受け手（DSL 以外の組が使う。もとの各クラスの準備と同じ）。
     *
     * @return 受け手
     */
    private AuditEventListener timedListener() {
        elapsedMillis(1);
        return listener();
    }

    /** 経過時間を、開始と終了の2回の呼び出しで作る。 */
    private void elapsedMillis(long millis) {
        when(nanoTime.getAsLong()).thenReturn(0L, millis * 1_000_000L);
    }

    private static AuthenticationEvent loginFailed() {
        return AuthenticationEvent.of(
                AuthenticationEventType.LOGIN_FAILED,
                OCCURRED_AT,
                EMAIL,
                7L,
                LoginFailureReason.PASSWORD_MISMATCH,
                CLIENT);
    }

    @Test
    @DisplayName("a write slower than the threshold logs one warning while a fast write logs none")
    void slowWriteIsWarnedOnce() {
        elapsedMillis(AuditEventListener.SLOW_WRITE_THRESHOLD_MILLIS + 50);

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAuthenticationEvent(loginFailed());

            assertThat(logs.list()).hasSize(1).allSatisfy(event -> {
                assertThat(event.getLevel()).isEqualTo(Level.WARN);
                assertThat(event.getMessage()).isEqualTo(AuditEventListener.SLOW_WRITE_MESSAGE);
                assertThat(keyValues(event)).containsEntry("elapsedMs", "250");
            });
        }

        elapsedMillis(AuditEventListener.SLOW_WRITE_THRESHOLD_MILLIS);
        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAuthenticationEvent(loginFailed());

            assertThat(logs.list()).isEmpty();
        }
    }

    private static PasswordChangedEvent passwordChanged() {
        return PasswordChangedEvent.succeeded(
                21, OCCURRED_AT, new RequestOrigin("192.0.2.30", "Mozilla/5.0", "trace-0030"));
    }

    @Test
    @DisplayName("a slow password change write logs one warning")
    void slowPasswordChangedWriteIsWarned() {
        elapsedMillis(AuditEventListener.SLOW_WRITE_THRESHOLD_MILLIS + 1);

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onPasswordChangedEvent(passwordChanged());

            assertThat(logs.list()).singleElement().satisfies(event -> {
                assertThat(event.getLevel()).isEqualTo(Level.WARN);
                assertThat(keyValues(event)).containsEntry("auditEventType", "PASSWORD_CHANGED");
            });
        }
    }

    @Test
    @DisplayName("the error fields of the existing events carry no target keys")
    void existingEventsCarryNoTargetKeys() {
        elapsedMillis(1);
        doThrow(new IllegalStateException("追記に失敗しました")).when(recorder).record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAuthenticationEvent(loginFailed());

            assertThat(keyValues(logs.list().getFirst()))
                    .doesNotContainKeys("targetUserId", "targetInvitationId", "actorUserId");
        }
    }

    /** 受け手の宣言を確かめるメソッドの一覧（メソッドの名前と出来事の型）。 */
    static Stream<Arguments> afterCommitReceivers() {
        return Stream.of(
                arguments("onGroupAuditEvent", GroupAuditEvent.class),
                arguments("onRoleAuditEvent", RoleAuditEvent.class),
                arguments("onBusinessDataChanged", BusinessDataChangedEvent.class));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("afterCommitReceivers")
    @DisplayName("the receiver runs after commit, also without a transaction")
    void receivesAfterCommit(String methodName, Class<?> eventType) throws NoSuchMethodException {
        TransactionalEventListener annotation = AuditEventListener.class
                .getMethod(methodName, eventType)
                .getAnnotation(TransactionalEventListener.class);

        assertThat(annotation.phase()).isEqualTo(TransactionPhase.AFTER_COMMIT);
        assertThat(annotation.fallbackExecution()).isTrue();
    }

    /** DSL の操作の出来事の受け取り（Intent 260923-dsl-schema-loader の U4、契約 C7、BR7.3）。 */
    @Nested
    class Dsl {

        private static DslOperationEvent event() {
            return new DslOperationEvent(
                    DslOperationType.DSL_APPLIED,
                    5L,
                    Instant.parse("2026-09-24T01:00:00Z"),
                    "b".repeat(64),
                    DslSource.PASTE,
                    null,
                    "192.0.2.9",
                    null,
                    "trace-9");
        }

        @Test
        @DisplayName("a DSL event is recorded as its audit event")
        void recorded() {
            listener().onDslOperationEvent(event());

            ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
            verify(recorder).record(captor.capture());
            assertThat(captor.getValue().getEventType()).isEqualTo(AuditEventType.DSL_APPLIED);
            assertThat(captor.getValue().getActorUserId()).isEqualTo(5L);
        }

        @Test
        @DisplayName("a failing write logs one error carrying the DSL fields and nothing escapes")
        void writeFailure() {
            doThrow(new IllegalStateException("書き込みの失敗")).when(recorder).record(any());

            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                listener().onDslOperationEvent(event());

                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(String.valueOf(error.getKeyValuePairs()))
                            .contains("actorUserId=\"5\"")
                            .contains("dslSource=\"PASTE\"")
                            .contains("dslHash=\"" + "b".repeat(64) + "\"");
                });
            }
        }
    }

    /** グループの操作の出来事の受け取り（BR8.1・BR8.2、NFR3.5、計画の D-10）。 */
    @Nested
    class Group {

        static final Instant NOW = Instant.parse("2026-10-08T10:00:00Z");

        static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.95", "Mozilla/5.0", "trace-0095");

        @Test
        @DisplayName("the failure log leaves out the group target and detail when they are empty")
        void emptyGroupFieldsAreLeftOut() {
            doThrow(new IllegalStateException("write failed")).when(recorder).record(any());

            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                timedListener()
                        .onGroupAuditEvent(GroupAuditEvent.failed(
                                GroupOperation.CREATE,
                                1L,
                                null,
                                null,
                                GroupAuditFailure.GROUP_NAME_DUPLICATE,
                                new GroupAuditDetail.Name("Sales"),
                                NOW,
                                ORIGIN));

                assertThat(logs.list())
                        .singleElement()
                        .satisfies(error -> assertThat(keyValueObjects(error))
                                .containsEntry("failureReason", AuditFailureReason.GROUP_NAME_DUPLICATE)
                                .doesNotContainKeys("targetGroupId", "targetRoleId", "targetUserId")
                                .containsEntry("detail", "{\"name\":\"Sales\"}"));
            }
        }
    }

    /**
     * ロールの操作の出来事の値（組み立ての失敗の表 {@link BuildFailure} が使う）。3巡目（層の重なり）で、この組のテスト（記録1回と書き込みの
     * 失敗）を消したため、テストの組ではなく値の置き場にした。
     */
    private static final class Role {

        static final Instant NOW = Instant.parse("2026-10-08T10:30:00Z");

        static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.96", "Mozilla/5.0", "trace-0096");
    }

    /** 業務データの操作の出来事の受け取り（Intent 261016-business-data-views の U2、BR11.1・BR11.5・BR11.6、NFR8.4）。値はすべて架空。 */
    @Nested
    class BusinessData {

        static final Instant NOW = Instant.parse("2026-10-20T01:02:03Z");

        static final String KEY_VALUE = "主キーの値-秘密";

        static final WriteOrigin ORIGIN =
                new WriteOrigin("192.0.2.41", "Mozilla/5.0", "/api/tables/rows", "trace-0041");

        @Test
        @DisplayName("every business data reason maps to an audit reason")
        void mappingIsComplete() {
            for (BusinessDataAuditReason reason : BusinessDataAuditReason.values()) {
                assertThat(AuditEventFactory.businessDataFailureReasonOf(reason))
                        .as(reason.name())
                        .isNotNull();
            }
            assertThat(AuditEventFactory.businessDataFailureReasonOf(null)).isNull();
        }
    }

    /**
     * 組み立ての失敗（2巡目 段4、2026-12-16 の依頼者の決定）。組み立てに失敗したときの ERROR は、どの受け取りの口でも、決まった文で
     * 種類（{@code auditEventType}）と例外のクラスの名前（{@code exceptionType}）だけを載せ、出来事の値を出さず、追記しない。原因を
     * 載せるかは書き込みの失敗と同じ（業務データだけ載せない。BR11.5）。project.md の Mandated（監査に関わる変更には失敗の場合のテストを
     * 含める）の確かめで、受け取りの口ごとに同じ処理を通ることを表で確かめる。
     */
    @Nested
    class BuildFailure {

        /** 受け取りの口・期待の種類・原因を載せるか（出来事は null）。 */
        static Stream<Arguments> missingEvents() {
            return Stream.of(
                    missing("authentication", listener -> listener.onAuthenticationEvent(null), null, true),
                    missing("access denied", listener -> listener.onAdminAccessDeniedEvent(null), null, true),
                    missing("dsl", listener -> listener.onDslOperationEvent(null), null, true),
                    missing(
                            "password change",
                            listener -> listener.onPasswordChangedEvent(null),
                            AuditEventType.PASSWORD_CHANGED,
                            true),
                    missing(
                            "invitation issued",
                            listener -> listener.onInvitationIssuedEvent(null),
                            AuditEventType.INVITATION_ISSUED,
                            true),
                    missing(
                            "invitation resent",
                            listener -> listener.onInvitationResentEvent(null),
                            AuditEventType.INVITATION_RESENT,
                            true),
                    missing(
                            "invitation cancelled",
                            listener -> listener.onInvitationCancelledEvent(null),
                            AuditEventType.INVITATION_CANCELLED,
                            true),
                    missing(
                            "registration completed",
                            listener -> listener.onRegistrationCompletedEvent(null),
                            AuditEventType.REGISTRATION_COMPLETED,
                            true),
                    missing(
                            "registration failed",
                            listener -> listener.onRegistrationFailedEvent(null),
                            AuditEventType.REGISTRATION_FAILED,
                            true),
                    missing("user admin", listener -> listener.onUserAdminAuditEvent(null), null, true),
                    missing("group", listener -> listener.onGroupAuditEvent(null), null, true),
                    missing("role", listener -> listener.onRoleAuditEvent(null), null, true),
                    missing("business data", listener -> listener.onBusinessDataChanged(null), null, false),
                    missing(
                            "initial admin created",
                            listener -> listener.onInitialAdminCreated(null),
                            AuditEventType.INITIAL_ADMIN_CREATED,
                            true),
                    missing(
                            "initial admin rescued",
                            listener -> listener.onInitialAdminRescued(null),
                            AuditEventType.INITIAL_ADMIN_RESCUED,
                            true));
        }

        private static Arguments missing(
                String name, Consumer<AuditEventListener> receive, AuditEventType eventType, boolean withCause) {
            return arguments(name, receive, eventType, withCause);
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("missingEvents")
        @DisplayName("a missing event is absorbed and logged once with only the event type and the exception type")
        void missingEvent(
                String name, Consumer<AuditEventListener> receive, AuditEventType eventType, boolean withCause) {
            assertBuildFailure(receive, eventType, NullPointerException.class, withCause, List.of());
        }

        /** 受け取りの口・期待の種類・例外・原因を載せるか・ログに出ない出来事の値（写し取りが受け付けない形の出来事）。 */
        static Stream<Arguments> unbuildableEvents() {
            String groupName = "部署名-" + "あ".repeat(AuditEvent.MAX_DETAIL_LENGTH);
            String roleName = "ロール名-" + "あ".repeat(AuditEvent.MAX_DETAIL_LENGTH);
            return Stream.of(
                    arguments(
                            "authentication without the time",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onAuthenticationEvent(unbuildableAuthentication()),
                            AuthenticationEventType.LOGIN_FAILED,
                            NullPointerException.class,
                            true,
                            List.of(EMAIL, "192.0.2.40", "trace-0040")),
                    arguments(
                            "access denied without the time",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onAdminAccessDeniedEvent(unbuildableAccessDenied()),
                            AccessEventType.ACCESS_DENIED,
                            NullPointerException.class,
                            true,
                            List.of(EMAIL, "/api/admin/check", "192.0.2.42")),
                    arguments(
                            "dsl without the time",
                            (Consumer<AuditEventListener>) listener -> listener.onDslOperationEvent(unbuildableDsl()),
                            DslOperationType.DSL_APPLIED,
                            NullPointerException.class,
                            true,
                            List.of("b".repeat(64), "192.0.2.9")),
                    arguments(
                            "password change without the time",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onPasswordChangedEvent(unbuildablePasswordChange()),
                            AuditEventType.PASSWORD_CHANGED,
                            NullPointerException.class,
                            true,
                            List.of("192.0.2.41", "trace-0041")),
                    arguments(
                            "user admin without the time",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onUserAdminAuditEvent(unbuildableUserAdmin()),
                            AuditEventType.USER_SUSPENDED,
                            NullPointerException.class,
                            true,
                            List.of("192.0.2.62", "Agent/62", "trace-0062")),
                    arguments(
                            "group event whose detail is too long",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onGroupAuditEvent(GroupAuditEvent.succeeded(
                                            GroupOperation.REMOVE_MEMBER,
                                            1L,
                                            70L,
                                            80L,
                                            new GroupAuditDetail.Membership(groupName),
                                            Group.NOW,
                                            Group.ORIGIN)),
                            AuditEventType.GROUP_MEMBER_REMOVED,
                            IllegalArgumentException.class,
                            true,
                            List.of("部署名-", "192.0.2.95", "trace-0095")),
                    arguments(
                            "role event whose detail is too long",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onRoleAuditEvent(RoleAuditEvent.succeeded(
                                            RoleOperation.DELETE,
                                            1L,
                                            51L,
                                            new RoleAuditDetail.Name(roleName),
                                            Role.NOW,
                                            Role.ORIGIN)),
                            AuditEventType.ROLE_DELETED,
                            IllegalArgumentException.class,
                            true,
                            List.of("ロール名-", "192.0.2.96", "trace-0096")),
                    arguments(
                            "business data event whose detail is too long",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onBusinessDataChanged(unbuildableBusinessData()),
                            AuditEventType.BUSINESS_ROW_UPDATED,
                            IllegalArgumentException.class,
                            false,
                            List.of(BusinessData.KEY_VALUE, "192.0.2.41", "/api/tables/rows", "trace-0041")));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("unbuildableEvents")
        @DisplayName("an event that cannot be built is logged once with only its type and the exception type")
        void unbuildableEvent(
                String name,
                Consumer<AuditEventListener> receive,
                Object eventType,
                Class<? extends RuntimeException> exception,
                boolean withCause,
                List<String> hiddenValues) {
            assertBuildFailure(receive, eventType, exception, withCause, hiddenValues);
        }

        /**
         * 組み立ての失敗を確かめる: 呼び手に例外を出さず、追記せず、決まった文の ERROR を1件だけ出し、項目は種類と例外のクラスの名前
         * だけで、出来事の値は文にも項目にも出ない。原因は載せるときだけ付く。
         */
        private void assertBuildFailure(
                Consumer<AuditEventListener> receive,
                Object eventType,
                Class<? extends RuntimeException> exception,
                boolean withCause,
                List<String> hiddenValues) {
            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> receive.accept(listener())).doesNotThrowAnyException();

                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(error.getMessage()).isEqualTo(AuditEventListener.FAILURE_MESSAGE);
                    Map<String, Object> values = keyValueObjects(error);
                    assertThat(values)
                            .containsOnlyKeys("auditEventType", "exceptionType")
                            .containsEntry("auditEventType", eventType)
                            .containsEntry("exceptionType", exception.getName());
                    assertThat(error.getThrowableProxy() != null).as("原因を載せるか").isEqualTo(withCause);
                    String rendered = error.getFormattedMessage() + " " + values;
                    assertThat(hiddenValues)
                            .allSatisfy(hidden -> assertThat(rendered).doesNotContain(hidden));
                });
            }
            verifyNoInteractions(recorder);
        }

        /** 種類・メールアドレス・接続元を持ち、日時の無い認証の出来事（写し取りが受け付けない形）。 */
        private static AuthenticationEvent unbuildableAuthentication() {
            AuthenticationEvent event = mock(AuthenticationEvent.class);
            when(event.eventType()).thenReturn(AuthenticationEventType.LOGIN_FAILED);
            when(event.enteredEmail()).thenReturn(EMAIL);
            when(event.failureReason()).thenReturn(LoginFailureReason.PASSWORD_MISMATCH);
            when(event.sourceIp()).thenReturn("192.0.2.40");
            when(event.traceId()).thenReturn("trace-0040");
            return event;
        }

        /** 種類・メールアドレス・要求の道・接続元を持ち、日時と結果の無いアクセス拒否の出来事。 */
        private static AdminAccessDeniedEvent unbuildableAccessDenied() {
            AdminAccessDeniedEvent event = mock(AdminAccessDeniedEvent.class);
            when(event.eventType()).thenReturn(AccessEventType.ACCESS_DENIED);
            when(event.enteredEmail()).thenReturn(EMAIL);
            when(event.requestPath()).thenReturn("/api/admin/check");
            when(event.sourceIp()).thenReturn("192.0.2.42");
            return event;
        }

        /** 種類・ハッシュ・取り込みの元・接続元を持ち、日時の無い DSL の操作の出来事。 */
        private static DslOperationEvent unbuildableDsl() {
            DslOperationEvent event = mock(DslOperationEvent.class);
            when(event.type()).thenReturn(DslOperationType.DSL_APPLIED);
            when(event.actorUserId()).thenReturn(5L);
            when(event.dslHash()).thenReturn("b".repeat(64));
            when(event.source()).thenReturn(DslSource.PASTE);
            when(event.sourceIp()).thenReturn("192.0.2.9");
            return event;
        }

        /** 利用者 ID・接続元を持ち、日時と結果の無いパスワードの変更の出来事。 */
        private static PasswordChangedEvent unbuildablePasswordChange() {
            PasswordChangedEvent event = mock(PasswordChangedEvent.class);
            when(event.userId()).thenReturn(21L);
            when(event.sourceIp()).thenReturn("192.0.2.41");
            when(event.traceId()).thenReturn("trace-0041");
            return event;
        }

        /** 操作の区分・実行者・対象・理由・接続元を持ち、日時の無い利用者の管理の操作の出来事。 */
        private static UserAdminAuditEvent unbuildableUserAdmin() {
            UserAdminAuditEvent event = mock(UserAdminAuditEvent.class);
            when(event.operation()).thenReturn(AdminOperation.SUSPEND);
            when(event.succeeded()).thenReturn(false);
            when(event.failure()).thenReturn(UserAdminAuditFailure.LAST_ACTIVE_ADMIN);
            when(event.actorUserId()).thenReturn(3L);
            when(event.targetUserId()).thenReturn(44L);
            when(event.sourceIp()).thenReturn("192.0.2.62");
            when(event.userAgent()).thenReturn("Agent/62");
            when(event.traceId()).thenReturn("trace-0062");
            return event;
        }

        /** 主キーの値を含む detail が上限を超える業務データの操作の出来事（出来事は detail の長さを確かめない）。 */
        private static BusinessDataChangedEvent unbuildableBusinessData() {
            String detail = "{\"key\":{\"id\":\"" + BusinessData.KEY_VALUE + "x".repeat(AuditEvent.MAX_DETAIL_LENGTH)
                    + "\"},\"keyTruncated\":false}";
            return new BusinessDataChangedEvent(
                    3L,
                    7L,
                    "sample",
                    "item",
                    WriteOperation.UPDATE,
                    BusinessDataAuditResult.SUCCESS,
                    null,
                    detail,
                    1,
                    false,
                    BusinessData.NOW,
                    BusinessData.ORIGIN);
        }
    }
}
