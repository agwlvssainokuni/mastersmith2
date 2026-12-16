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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import cherry.mastersmith.access.domain.AccessDeniedReason;
import cherry.mastersmith.access.domain.AdminAccessDeniedEvent;
import cherry.mastersmith.audit.domain.AuditEvent;
import cherry.mastersmith.audit.domain.AuditEventFactory;
import cherry.mastersmith.audit.domain.AuditEventType;
import cherry.mastersmith.audit.domain.AuditFailureReason;
import cherry.mastersmith.audit.domain.AuditResult;
import cherry.mastersmith.auth.domain.AuthenticationEvent;
import cherry.mastersmith.auth.domain.AuthenticationEventType;
import cherry.mastersmith.auth.domain.ClientInfo;
import cherry.mastersmith.auth.domain.LoginFailureReason;
import cherry.mastersmith.businessdata.domain.AuditDetailBuilder;
import cherry.mastersmith.businessdata.domain.BusinessDataAuditReason;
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
import cherry.mastersmith.invitation.domain.InvitationCancelledEvent;
import cherry.mastersmith.invitation.domain.InvitationIssuedEvent;
import cherry.mastersmith.invitation.domain.InvitationResentEvent;
import cherry.mastersmith.invitation.domain.LinkRejection;
import cherry.mastersmith.invitation.domain.RegistrationCompletedEvent;
import cherry.mastersmith.invitation.domain.RegistrationFailedEvent;
import cherry.mastersmith.role.domain.RoleAuditDetail;
import cherry.mastersmith.role.domain.RoleAuditEvent;
import cherry.mastersmith.role.domain.RoleAuditFailure;
import cherry.mastersmith.role.domain.RoleOperation;
import cherry.mastersmith.user.domain.InitialAdminCreatedEvent;
import cherry.mastersmith.user.domain.InitialAdminRescueCondition;
import cherry.mastersmith.user.domain.InitialAdminRescuedEvent;
import cherry.mastersmith.user.domain.PasswordChangeFailureReason;
import cherry.mastersmith.user.domain.PasswordChangedEvent;
import cherry.mastersmith.useradmin.domain.AdminOperation;
import cherry.mastersmith.useradmin.domain.UserAdminAuditEvent;
import cherry.mastersmith.useradmin.domain.UserAdminAuditFailure;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;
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
 * 組（{@link Dsl}・{@link Group}・{@link Role}・{@link GroupAndRole}・{@link BusinessData}）にまとめた。受け手の宣言の確かめ
 * （{@link #receivesAfterCommit}）は、3つのクラスの写しをメソッドの一覧の表にした。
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

    private static AdminAccessDeniedEvent accessDenied() {
        return AdminAccessDeniedEvent.of(OCCURRED_AT, AccessDeniedReason.NOT_ADMIN, EMAIL, "/api/admin/check", CLIENT);
    }

    private AuditEvent captureRecorded() {
        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(recorder, times(1)).record(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("an authentication event is appended exactly once")
    void authenticationEventIsAppendedOnce() {
        elapsedMillis(1);

        listener().onAuthenticationEvent(loginFailed());

        AuditEvent recorded = captureRecorded();
        assertThat(recorded.getEventType()).isEqualTo(AuditEventType.LOGIN_FAILED);
        assertThat(recorded.getResult()).isEqualTo(AuditResult.FAILURE);
        assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.PASSWORD_MISMATCH);
        assertThat(recorded.getEnteredEmail()).isEqualTo(EMAIL);
        assertThat(recorded.getRequestPath()).isNull();
    }

    @Test
    @DisplayName("an access denied event is appended exactly once with its request path")
    void accessDeniedEventIsAppendedOnce() {
        elapsedMillis(1);

        listener().onAdminAccessDeniedEvent(accessDenied());

        AuditEvent recorded = captureRecorded();
        assertThat(recorded.getEventType()).isEqualTo(AuditEventType.ACCESS_DENIED);
        assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.NOT_ADMIN);
        assertThat(recorded.getRequestPath()).isEqualTo("/api/admin/check");
    }

    @Test
    @DisplayName("a failing append never reaches the caller and is never retried")
    void failingAppendIsContainedAndNotRetried() {
        elapsedMillis(1);
        doThrow(new IllegalStateException("追記に失敗しました")).when(recorder).record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onAuthenticationEvent(loginFailed()))
                    .doesNotThrowAnyException();
            assertThatCode(() -> listener().onAdminAccessDeniedEvent(accessDenied()))
                    .doesNotThrowAnyException();

            assertThat(logs.list())
                    .hasSize(2)
                    .allSatisfy(event -> assertThat(event.getLevel()).isEqualTo(Level.ERROR));
        }
        verify(recorder, times(2)).record(any(AuditEvent.class));
    }

    @Test
    @DisplayName("the error log carries every field that was to be recorded, including the email address")
    void errorLogCarriesEveryField() {
        elapsedMillis(1);
        doThrow(new IllegalStateException("追記に失敗しました")).when(recorder).record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAdminAccessDeniedEvent(accessDenied());

            assertThat(logs.list()).hasSize(1);
            Map<String, String> fields = keyValues(logs.list().getFirst());
            assertThat(fields)
                    .containsEntry("auditEventType", "ACCESS_DENIED")
                    .containsEntry("result", "FAILURE")
                    .containsEntry("occurredAt", OCCURRED_AT.toString())
                    .containsEntry("enteredEmail", EMAIL)
                    .containsEntry("failureReason", "NOT_ADMIN")
                    .containsEntry("sourceIp", "192.0.2.10")
                    .containsEntry("userAgent", "Mozilla/5.0")
                    .containsEntry("requestPath", "/api/admin/check")
                    .containsEntry("auditTraceId", "trace-0001")
                    .containsEntry("exceptionType", "java.lang.IllegalStateException");
        }
    }

    @Test
    @DisplayName("the error message is fixed and never reuses the message of the exception")
    void errorMessageIsFixed() {
        elapsedMillis(1);
        doThrow(new IllegalStateException("INSERT INTO audit_events VALUES ('秘密の値')"))
                .when(recorder)
                .record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAuthenticationEvent(loginFailed());

            ILoggingEvent error = logs.list().getFirst();
            assertThat(error.getMessage()).isEqualTo(AuditEventListener.FAILURE_MESSAGE);
            assertThat(error.getFormattedMessage()).doesNotContain("秘密の値");
            assertThat(error.getThrowableProxy()).isNotNull();
        }
    }

    @Test
    @DisplayName("the fixed message and the key values never carry a password or a token value")
    void logsCarryNoSecret() {
        String password = "正しいパスワード-1234";
        String token = "eyJhbGciOiJIUzI1NiJ9.payload.signature";
        elapsedMillis(1);
        doThrow(new IllegalStateException(password + " " + token))
                .when(recorder)
                .record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAuthenticationEvent(loginFailed());

            String rendered = logs.list().stream()
                    .map(event -> event.getFormattedMessage() + " " + keyValues(event))
                    .collect(Collectors.joining("\n"));
            assertThat(rendered).doesNotContain(password).doesNotContain(token).doesNotContain("$2a$");
        }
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

    @Test
    @DisplayName("a successful append writes nothing to the application log")
    void successfulAppendIsNotLogged() {
        elapsedMillis(1);

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAuthenticationEvent(loginFailed());
            listener().onAdminAccessDeniedEvent(accessDenied());

            assertThat(logs.list()).isEmpty();
        }
    }

    @Test
    @DisplayName("a null event of either path is contained and the repository is never called")
    void nullEventIsContained() {
        elapsedMillis(1);

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onAuthenticationEvent(null)).doesNotThrowAnyException();
            assertThatCode(() -> listener().onAdminAccessDeniedEvent(null)).doesNotThrowAnyException();

            assertThat(logs.list())
                    .hasSize(2)
                    .allSatisfy(event -> assertThat(event.getLevel()).isEqualTo(Level.ERROR));
            // 組み立てに失敗したため項目の値は取れないが、キーは欠かさず出す。
            assertThat(keyValues(logs.list().getFirst()))
                    .containsKeys(
                            "auditEventType",
                            "result",
                            "occurredAt",
                            "enteredEmail",
                            "failureReason",
                            "sourceIp",
                            "userAgent",
                            "requestPath",
                            "auditTraceId",
                            "exceptionType");
        }
        verifyNoInteractions(recorder);
    }

    private static PasswordChangedEvent passwordChanged() {
        return PasswordChangedEvent.succeeded(
                21, OCCURRED_AT, new RequestOrigin("192.0.2.30", "Mozilla/5.0", "trace-0030"));
    }

    private static PasswordChangedEvent passwordMismatch() {
        return PasswordChangedEvent.failed(
                21,
                PasswordChangeFailureReason.CURRENT_PASSWORD_MISMATCH,
                OCCURRED_AT,
                new RequestOrigin("192.0.2.30", "Mozilla/5.0", "trace-0030"));
    }

    @Test
    @DisplayName("a password change event is appended exactly once with the user as actor and target")
    void passwordChangedEventIsAppendedOnce() {
        elapsedMillis(1);

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onPasswordChangedEvent(passwordMismatch());

            assertThat(logs.list()).isEmpty();
        }
        AuditEvent recorded = captureRecorded();
        assertThat(recorded.getEventType()).isEqualTo(AuditEventType.PASSWORD_CHANGED);
        assertThat(recorded.getResult()).isEqualTo(AuditResult.FAILURE);
        assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.CURRENT_PASSWORD_MISMATCH);
        assertThat(recorded.getActorUserId()).isEqualTo(21L);
        assertThat(recorded.getTargetUserId()).isEqualTo(21L);
    }

    @Test
    @DisplayName("a failing append of a password change logs one error with the target fields and no email or password")
    void passwordChangedFailureLogsTargets() {
        String password = "正しいパスワード-1234";
        elapsedMillis(1);
        doThrow(new IllegalStateException(password)).when(recorder).record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onPasswordChangedEvent(passwordChanged()))
                    .doesNotThrowAnyException();

            assertThat(logs.list()).hasSize(1);
            ILoggingEvent error = logs.list().getFirst();
            assertThat(error.getLevel()).isEqualTo(Level.ERROR);
            assertThat(error.getMessage()).isEqualTo(AuditEventListener.FAILURE_MESSAGE);
            Map<String, String> fields = keyValues(error);
            assertThat(fields)
                    .containsEntry("auditEventType", "PASSWORD_CHANGED")
                    .containsEntry("result", "SUCCESS")
                    .containsEntry("actorUserId", "21")
                    .containsEntry("targetUserId", "21")
                    .containsEntry("targetInvitationId", "null")
                    .containsEntry("enteredEmail", "null")
                    .containsEntry("sourceIp", "192.0.2.30")
                    .containsEntry("auditTraceId", "trace-0030")
                    .doesNotContainKeys("dslHash", "dslSource", "rejectionKind");
            assertThat(fields.keySet())
                    .noneMatch(key -> key.toLowerCase(java.util.Locale.ROOT).contains("password"));
            assertThat(error.getFormattedMessage() + " " + fields)
                    .doesNotContain(password)
                    .doesNotContain("@");
        }
        verify(recorder, times(1)).record(any(AuditEvent.class));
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
    @DisplayName("a null password change event is contained and logs every key including the targets")
    void nullPasswordChangedEventIsContained() {
        elapsedMillis(1);

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onPasswordChangedEvent(null)).doesNotThrowAnyException();

            assertThat(logs.list()).singleElement().satisfies(event -> {
                assertThat(event.getLevel()).isEqualTo(Level.ERROR);
                assertThat(keyValues(event))
                        .containsKeys(
                                "auditEventType", "actorUserId", "targetUserId", "targetInvitationId", "exceptionType");
            });
        }
        verifyNoInteractions(recorder);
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

    @Test
    @DisplayName("an event whose audit record cannot be built still logs the fields it carries")
    void unbuildableEventsLogTheirFields() {
        // 組み立ての部品が受け付けない形の出来事（必須の値が無い）を作り、組み立てに失敗した経路の項目の作り方を確かめる。
        AuthenticationEvent authentication = mock(AuthenticationEvent.class);
        when(authentication.enteredEmail()).thenReturn(EMAIL);
        when(authentication.sourceIp()).thenReturn("192.0.2.40");
        AdminAccessDeniedEvent denied = mock(AdminAccessDeniedEvent.class);
        when(denied.requestPath()).thenReturn("/api/admin/check");
        PasswordChangedEvent password = mock(PasswordChangedEvent.class);
        when(password.userId()).thenReturn(21L);
        when(password.sourceIp()).thenReturn("192.0.2.41");

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener().onAuthenticationEvent(authentication);
            listener().onAdminAccessDeniedEvent(denied);
            listener().onPasswordChangedEvent(password);

            assertThat(logs.list())
                    .hasSize(3)
                    .allSatisfy(event -> assertThat(event.getLevel()).isEqualTo(Level.ERROR));
            assertThat(keyValues(logs.list().get(0)))
                    .containsEntry("enteredEmail", EMAIL)
                    .containsEntry("sourceIp", "192.0.2.40");
            assertThat(keyValues(logs.list().get(1))).containsEntry("requestPath", "/api/admin/check");
            assertThat(keyValues(logs.list().get(2)))
                    .containsEntry("auditEventType", "PASSWORD_CHANGED")
                    .containsEntry("actorUserId", "21")
                    .containsEntry("targetUserId", "21")
                    .containsEntry("sourceIp", "192.0.2.41")
                    .containsEntry("enteredEmail", "null");
        }
        verifyNoInteractions(recorder);
    }

    private static final RequestOrigin INVITE_ORIGIN = new RequestOrigin("192.0.2.50", "Agent/2", "trace-0050");

    @Test
    @DisplayName("each of the five invitation events is appended exactly once with its type")
    void invitationEventsAreAppended() {
        when(nanoTime.getAsLong()).thenReturn(0L);
        AuditEventListener listener = listener();

        listener.onInvitationIssuedEvent(InvitationIssuedEvent.of(5, 9, OCCURRED_AT, INVITE_ORIGIN));
        listener.onInvitationResentEvent(InvitationResentEvent.of(5, 9, OCCURRED_AT, INVITE_ORIGIN));
        listener.onInvitationCancelledEvent(InvitationCancelledEvent.of(5, 9, OCCURRED_AT, INVITE_ORIGIN));
        listener.onRegistrationCompletedEvent(RegistrationCompletedEvent.of(5, 31, OCCURRED_AT, INVITE_ORIGIN));
        listener.onRegistrationFailedEvent(
                RegistrationFailedEvent.of(5L, LinkRejection.INVITATION_EXPIRED, OCCURRED_AT, INVITE_ORIGIN));

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(recorder, times(5)).record(captor.capture());
        assertThat(captor.getAllValues())
                .extracting(AuditEvent::getEventType)
                .containsExactly(
                        AuditEventType.INVITATION_ISSUED,
                        AuditEventType.INVITATION_RESENT,
                        AuditEventType.INVITATION_CANCELLED,
                        AuditEventType.REGISTRATION_COMPLETED,
                        AuditEventType.REGISTRATION_FAILED);
        assertThat(captor.getAllValues())
                .allSatisfy(audit -> assertThat(audit.getTargetInvitationId()).isEqualTo(5L));
    }

    @Test
    @DisplayName("a failing append of an invitation event logs one error with the actor and the targets only")
    void invitationFailureLogsTargets() {
        elapsedMillis(1);
        doThrow(new IllegalStateException("追記に失敗しました")).when(recorder).record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener()
                            .onInvitationIssuedEvent(InvitationIssuedEvent.of(5, 9, OCCURRED_AT, INVITE_ORIGIN)))
                    .doesNotThrowAnyException();

            assertThat(logs.list()).singleElement().satisfies(error -> {
                assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                assertThat(keyValues(error))
                        .containsEntry("auditEventType", "INVITATION_ISSUED")
                        .containsEntry("result", "SUCCESS")
                        .containsEntry("actorUserId", "9")
                        .containsEntry("targetUserId", "null")
                        .containsEntry("targetInvitationId", "5")
                        .containsEntry("enteredEmail", "null")
                        .doesNotContainKeys("dslHash", "dslSource", "rejectionKind");
                assertThat(error.getFormattedMessage() + keyValues(error))
                        .doesNotContain("@")
                        .doesNotContain("token");
            });
        }
    }

    @Test
    @DisplayName("a failing append of a failed registration logs the reason and the found invitation")
    void registrationFailureLogsReason() {
        elapsedMillis(1);
        doThrow(new IllegalStateException("追記に失敗しました")).when(recorder).record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            listener()
                    .onRegistrationFailedEvent(RegistrationFailedEvent.of(
                            5L, LinkRejection.EMAIL_ALREADY_REGISTERED, OCCURRED_AT, INVITE_ORIGIN));
            listener().onRegistrationCompletedEvent(RegistrationCompletedEvent.of(6, 31, OCCURRED_AT, INVITE_ORIGIN));

            assertThat(logs.list()).hasSize(2);
            assertThat(keyValues(logs.list().get(0)))
                    .containsEntry("auditEventType", "REGISTRATION_FAILED")
                    .containsEntry("result", "FAILURE")
                    .containsEntry("failureReason", "EMAIL_ALREADY_REGISTERED")
                    .containsEntry("targetInvitationId", "5")
                    .doesNotContainKey("actorUserId");
            assertThat(keyValues(logs.list().get(1)))
                    .containsEntry("auditEventType", "REGISTRATION_COMPLETED")
                    .containsEntry("targetUserId", "31")
                    .containsEntry("targetInvitationId", "6");
        }
    }

    @Test
    @DisplayName("null invitation events are contained and logged with the type and no target")
    void nullInvitationEventsAreContained() {
        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            AuditEventListener listener = listener();
            assertThatCode(() -> {
                        listener.onInvitationIssuedEvent(null);
                        listener.onInvitationResentEvent(null);
                        listener.onInvitationCancelledEvent(null);
                        listener.onRegistrationCompletedEvent(null);
                        listener.onRegistrationFailedEvent(null);
                    })
                    .doesNotThrowAnyException();

            assertThat(logs.list())
                    .hasSize(5)
                    .allSatisfy(error -> assertThat(keyValues(error)).containsEntry("targetInvitationId", "null"));
            assertThat(logs.list())
                    .extracting(error -> keyValues(error).get("auditEventType"))
                    .containsExactly(
                            "INVITATION_ISSUED",
                            "INVITATION_RESENT",
                            "INVITATION_CANCELLED",
                            "REGISTRATION_COMPLETED",
                            "REGISTRATION_FAILED");
        }
        verifyNoInteractions(recorder);
    }

    @Test
    @DisplayName("a user admin event is appended exactly once with the actor, the target and the reason (U3 B4)")
    void userAdminEventIsAppendedOnce() {
        elapsedMillis(1);
        UserAdminAuditEvent event = UserAdminAuditEvent.failed(
                AdminOperation.SUSPEND,
                3,
                44,
                UserAdminAuditFailure.LAST_ACTIVE_ADMIN,
                OCCURRED_AT,
                new RequestOrigin("192.0.2.60", "Agent/60", "trace-0060"));

        listener().onUserAdminAuditEvent(event);

        AuditEvent recorded = captureRecorded();
        assertThat(recorded.getEventType()).isEqualTo(AuditEventType.USER_SUSPENDED);
        assertThat(recorded.getResult()).isEqualTo(AuditResult.FAILURE);
        assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.LAST_ACTIVE_ADMIN);
        assertThat(recorded.getActorUserId()).isEqualTo(3L);
        assertThat(recorded.getTargetUserId()).isEqualTo(44L);
        assertThat(recorded.getEnteredEmail()).isNull();
    }

    @Test
    @DisplayName(
            "a failing append of a user admin event is contained and logs the actor and target without email (U3 B4)")
    void userAdminEventFailureIsContained() {
        elapsedMillis(1);
        doThrow(new IllegalStateException("追記に失敗しました")).when(recorder).record(any(AuditEvent.class));
        UserAdminAuditEvent event = UserAdminAuditEvent.succeeded(
                AdminOperation.GRANT_ADMIN, 3, 44, OCCURRED_AT, new RequestOrigin("192.0.2.60", null, null));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onUserAdminAuditEvent(event)).doesNotThrowAnyException();
            assertThatCode(() -> listener().onUserAdminAuditEvent(null)).doesNotThrowAnyException();

            assertThat(logs.list())
                    .hasSize(2)
                    .allSatisfy(logged -> assertThat(logged.getLevel()).isEqualTo(Level.ERROR));
            Map<String, String> fields = keyValues(logs.list().getFirst());
            assertThat(fields)
                    .containsEntry("auditEventType", "USER_ADMIN_GRANTED")
                    .containsEntry("actorUserId", "3")
                    .containsEntry("targetUserId", "44")
                    .containsEntry("enteredEmail", "null");
            assertThat(keyValues(logs.list().get(1))).containsEntry("actorUserId", "null");
        }
    }

    @Test
    @DisplayName("a user admin event whose audit record cannot be built logs the actor and target it carries (U3 B4)")
    void unbuildableUserAdminEventLogsItsFields() {
        // 組み立ての部品が受け付けない形の出来事（操作の区分が無い）を作り、組み立てに失敗した経路の項目の作り方を確かめる
        // （コード生成のレビューの R-03。出来事の側の確かめで本番では起きない経路）。
        UserAdminAuditEvent event = mock(UserAdminAuditEvent.class);
        when(event.actorUserId()).thenReturn(3L);
        when(event.targetUserId()).thenReturn(44L);
        when(event.failure()).thenReturn(UserAdminAuditFailure.NOT_ADMIN);
        when(event.occurredAt()).thenReturn(OCCURRED_AT);
        when(event.sourceIp()).thenReturn("192.0.2.61");
        when(event.userAgent()).thenReturn("Agent/61");
        when(event.traceId()).thenReturn("trace-0061");

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onUserAdminAuditEvent(event)).doesNotThrowAnyException();

            assertThat(logs.list()).singleElement().satisfies(error -> {
                assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                assertThat(error.getMessage()).isEqualTo(AuditEventListener.FAILURE_MESSAGE);
                assertThat(keyValues(error))
                        .containsEntry("actorUserId", "3")
                        .containsEntry("targetUserId", "44")
                        .containsEntry("targetInvitationId", "null")
                        .containsEntry("failureReason", "NOT_ADMIN")
                        .containsEntry("sourceIp", "192.0.2.61")
                        .containsEntry("auditTraceId", "trace-0061")
                        .containsEntry("enteredEmail", "null")
                        .doesNotContainKeys("dslHash", "dslSource", "rejectionKind");
            });
        }
        verifyNoInteractions(recorder);
    }

    @Test
    @DisplayName("unbuildable failed user-admin event logs audit event type, result and failure reason as audit values")
    void unbuildableFailedUserAdminEventLogsAuditValues() {
        // 組み立ての部品が受け付けない形の出来事（日時が無い）で組み立てを失敗させ、操作の区分を持つ出来事の ERROR の項目が、
        // 組み立てに成功したときと同じ値の形（監査の種類・結果・理由）になることを確かめる。
        UserAdminAuditEvent event = mock(UserAdminAuditEvent.class);
        when(event.operation()).thenReturn(AdminOperation.SUSPEND);
        when(event.succeeded()).thenReturn(false);
        when(event.failure()).thenReturn(UserAdminAuditFailure.LAST_ACTIVE_ADMIN);
        when(event.actorUserId()).thenReturn(3L);
        when(event.targetUserId()).thenReturn(44L);
        when(event.sourceIp()).thenReturn("192.0.2.62");
        when(event.userAgent()).thenReturn("Agent/62");
        when(event.traceId()).thenReturn("trace-0062");

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onUserAdminAuditEvent(event)).doesNotThrowAnyException();

            assertThat(logs.list()).singleElement().satisfies(error -> {
                assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                assertThat(error.getMessage()).isEqualTo(AuditEventListener.FAILURE_MESSAGE);
                Map<String, Object> values = keyValueObjects(error);
                assertThat(values.get("auditEventType")).isEqualTo(AuditEventType.USER_SUSPENDED);
                assertThat(values.get("result")).isEqualTo(AuditResult.FAILURE);
                assertThat(values.get("failureReason")).isEqualTo(AuditFailureReason.LAST_ACTIVE_ADMIN);
                assertThat(values)
                        .containsEntry("actorUserId", 3L)
                        .containsEntry("targetUserId", 44L)
                        .containsEntry("enteredEmail", null)
                        .doesNotContainKeys("dslHash", "dslSource", "rejectionKind");
            });
        }
        verifyNoInteractions(recorder);
    }

    @Test
    @DisplayName("unbuildable succeeded user-admin event logs audit event type and SUCCESS without failure reason")
    void unbuildableSucceededUserAdminEventLogsAuditValues() {
        UserAdminAuditEvent event = mock(UserAdminAuditEvent.class);
        when(event.operation()).thenReturn(AdminOperation.RESET_LOGIN_FAILURES);
        when(event.succeeded()).thenReturn(true);
        when(event.actorUserId()).thenReturn(3L);
        when(event.targetUserId()).thenReturn(45L);
        when(event.sourceIp()).thenReturn("192.0.2.63");

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            assertThatCode(() -> listener().onUserAdminAuditEvent(event)).doesNotThrowAnyException();

            assertThat(logs.list()).singleElement().satisfies(error -> {
                Map<String, Object> values = keyValueObjects(error);
                assertThat(values.get("auditEventType")).isEqualTo(AuditEventType.LOGIN_FAILURES_RESET);
                assertThat(values.get("result")).isEqualTo(AuditResult.SUCCESS);
                assertThat(values).containsEntry("failureReason", null);
            });
        }
        verifyNoInteractions(recorder);
    }

    // ---- 初期管理者の作成と救済（Intent 261004-safety-carryover の FR1.5・FR1.8） ----

    @Test
    @DisplayName("an initial admin creation and a rescue are each appended exactly once as startup rows")
    void initialAdminEventsAreAppended() {
        when(nanoTime.getAsLong()).thenReturn(0L, 1_000_000L, 0L, 1_000_000L);
        AuditEventListener listener = listener();

        listener.onInitialAdminCreated(new InitialAdminCreatedEvent(11L, OCCURRED_AT));
        listener.onInitialAdminRescued(new InitialAdminRescuedEvent(
                12L, Set.of(InitialAdminRescueCondition.NO_ADMIN, InitialAdminRescueCondition.SUSPENDED), OCCURRED_AT));

        ArgumentCaptor<AuditEvent> captor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(recorder, times(2)).record(captor.capture());
        AuditEvent created = captor.getAllValues().get(0);
        AuditEvent rescued = captor.getAllValues().get(1);
        assertThat(created.getEventType()).isEqualTo(AuditEventType.INITIAL_ADMIN_CREATED);
        assertThat(created.getTargetUserId()).isEqualTo(11L);
        assertThat(created.getSourceIp()).isEqualTo("system");
        assertThat(created.getRejectionKind()).isNull();
        assertThat(rescued.getEventType()).isEqualTo(AuditEventType.INITIAL_ADMIN_RESCUED);
        assertThat(rescued.getResult()).isEqualTo(AuditResult.SUCCESS);
        assertThat(rescued.getTargetUserId()).isEqualTo(12L);
        assertThat(rescued.getActorUserId()).isNull();
        assertThat(rescued.getRejectionKind()).isEqualTo("SUSPENDED+NO_ADMIN");
    }

    @Test
    @DisplayName("a failing append of an initial admin event logs one error each and never reaches the caller")
    void initialAdminFailureIsContained() {
        when(nanoTime.getAsLong()).thenReturn(0L);
        doThrow(new IllegalStateException("追記に失敗しました")).when(recorder).record(any(AuditEvent.class));

        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            AuditEventListener listener = listener();
            assertThatCode(() -> {
                        listener.onInitialAdminCreated(new InitialAdminCreatedEvent(11L, OCCURRED_AT));
                        listener.onInitialAdminRescued(new InitialAdminRescuedEvent(
                                12L, Set.of(InitialAdminRescueCondition.PASSWORD), OCCURRED_AT));
                    })
                    .doesNotThrowAnyException();

            assertThat(logs.list()).hasSize(2).allSatisfy(logged -> {
                assertThat(logged.getLevel()).isEqualTo(Level.ERROR);
                assertThat(logged.getFormattedMessage()).isEqualTo(AuditEventListener.FAILURE_MESSAGE);
                assertThat(keyValues(logged))
                        .containsEntry("sourceIp", "system")
                        .containsEntry("enteredEmail", "null")
                        .doesNotContainKey("actorUserId");
            });
            assertThat(keyValues(logs.list().get(0)))
                    .containsEntry("auditEventType", "INITIAL_ADMIN_CREATED")
                    .containsEntry("targetUserId", "11");
            assertThat(keyValues(logs.list().get(1)))
                    .containsEntry("auditEventType", "INITIAL_ADMIN_RESCUED")
                    .containsEntry("targetUserId", "12");
        }
        verify(recorder, times(2)).record(any(AuditEvent.class));
    }

    @Test
    @DisplayName("null initial admin events are contained and logged with only the type and the target user")
    void nullInitialAdminEventsAreContained() {
        try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
            AuditEventListener listener = listener();
            assertThatCode(() -> {
                        listener.onInitialAdminCreated(null);
                        listener.onInitialAdminRescued(null);
                    })
                    .doesNotThrowAnyException();

            assertThat(logs.list()).hasSize(2).allSatisfy(error -> {
                assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                assertThat(keyValues(error))
                        .containsOnlyKeys("auditEventType", "targetUserId", "exceptionType")
                        .containsEntry("targetUserId", "null");
            });
            assertThat(logs.list())
                    .extracting(error -> keyValues(error).get("auditEventType"))
                    .containsExactly("INITIAL_ADMIN_CREATED", "INITIAL_ADMIN_RESCUED");
        }
        verifyNoInteractions(recorder);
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

        @Test
        @DisplayName("an event that cannot be turned into an audit event still logs one error with the known fields")
        void buildFailure() {
            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                listener().onDslOperationEvent(null);

                assertThat(logs.list())
                        .singleElement()
                        .satisfies(error -> assertThat(error.getLevel()).isEqualTo(Level.ERROR));
            }
        }
    }

    /** グループの操作の出来事の受け取り（BR8.1・BR8.2、NFR3.5、計画の D-10）。 */
    @Nested
    class Group {

        static final Instant NOW = Instant.parse("2026-10-08T10:00:00Z");

        static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.95", "Mozilla/5.0", "trace-0095");

        @Test
        @DisplayName("a group event is appended exactly once with its type, result, reason and targets")
        void appendedOnce() {
            timedListener()
                    .onGroupAuditEvent(GroupAuditEvent.failed(
                            GroupOperation.RENAME,
                            1L,
                            70L,
                            null,
                            GroupAuditFailure.GROUP_NAME_DUPLICATE,
                            new GroupAuditDetail.Rename("Sales", "総務部"),
                            NOW,
                            ORIGIN));

            AuditEvent recorded = captureRecorded();
            assertThat(recorded.getEventType()).isEqualTo(AuditEventType.GROUP_RENAMED);
            assertThat(recorded.getResult()).isEqualTo(AuditResult.FAILURE);
            assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.GROUP_NAME_DUPLICATE);
            assertThat(recorded.getTargetGroupId()).isEqualTo(70L);
            assertThat(recorded.getDetail()).isEqualTo("{\"before\":\"Sales\",\"after\":\"総務部\"}");
        }

        @Test
        @DisplayName("a write failure is absorbed and logged once with the group target and the detail")
        void writeFailureCarriesGroupFields() {
            doThrow(new IllegalStateException("write failed")).when(recorder).record(any());

            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> timedListener()
                                .onGroupAuditEvent(GroupAuditEvent.succeeded(
                                        GroupOperation.ADD_MEMBER,
                                        1L,
                                        70L,
                                        80L,
                                        new GroupAuditDetail.Membership("営業部"),
                                        NOW,
                                        ORIGIN)))
                        .doesNotThrowAnyException();

                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(keyValueObjects(error))
                            .containsEntry("auditEventType", AuditEventType.GROUP_MEMBER_ADDED)
                            .containsEntry("result", AuditResult.SUCCESS)
                            .containsEntry("actorUserId", 1L)
                            .containsEntry("targetUserId", 80L)
                            .containsEntry("targetGroupId", 70L)
                            .containsEntry("detail", "{\"groupName\":\"営業部\"}")
                            .doesNotContainKey("targetRoleId");
                });
            }
        }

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

        @Test
        @DisplayName("a rejected event whose detail is too long logs the failure reason and no member target")
        void tooLongDetailOfRejectedEventFallsBackToEventFields() {
            String longName = "a".repeat(AuditEvent.MAX_DETAIL_LENGTH);

            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                timedListener()
                        .onGroupAuditEvent(GroupAuditEvent.failed(
                                GroupOperation.DELETE,
                                1L,
                                70L,
                                null,
                                GroupAuditFailure.GROUP_IN_USE,
                                new GroupAuditDetail.InUse(longName, 2, 0),
                                NOW,
                                ORIGIN));

                verify(recorder, never()).record(any());
                assertThat(logs.list())
                        .singleElement()
                        .satisfies(error -> assertThat(keyValueObjects(error))
                                .containsEntry("auditEventType", AuditEventType.GROUP_DELETED)
                                .containsEntry("result", AuditResult.FAILURE)
                                .containsEntry("failureReason", AuditFailureReason.GROUP_IN_USE)
                                .containsEntry("targetGroupId", 70L)
                                .doesNotContainKeys("targetUserId", "targetRoleId"));
            }
        }
    }

    /** ロールの操作の出来事の受け取り（BR11.1・BR11.2、NFR3.5、計画の D-10、group の B3 からの引き継ぎ）。 */
    @Nested
    class Role {

        static final Instant NOW = Instant.parse("2026-10-08T10:30:00Z");

        static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.96", "Mozilla/5.0", "trace-0096");

        @Test
        @DisplayName("a role event is appended exactly once with its type, result, reason, role and detail")
        void appendedOnce() {
            timedListener()
                    .onRoleAuditEvent(RoleAuditEvent.failed(
                            RoleOperation.RENAME,
                            1L,
                            50L,
                            RoleAuditFailure.ROLE_NAME_DUPLICATE,
                            new RoleAuditDetail.Rename("Sales", "営業"),
                            NOW,
                            ORIGIN));

            AuditEvent recorded = captureRecorded();
            assertThat(recorded.getEventType()).isEqualTo(AuditEventType.ROLE_RENAMED);
            assertThat(recorded.getResult()).isEqualTo(AuditResult.FAILURE);
            assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.ROLE_NAME_DUPLICATE);
            assertThat(recorded.getTargetRoleId()).isEqualTo(50L);
            assertThat(recorded.getDetail()).isEqualTo("{\"before\":\"Sales\",\"after\":\"営業\"}");
        }

        @Test
        @DisplayName("a write failure is absorbed and logged once with the role target and the detail")
        void writeFailureCarriesRoleFields() {
            doThrow(new IllegalStateException("write failed")).when(recorder).record(any());

            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> timedListener()
                                .onRoleAuditEvent(RoleAuditEvent.succeeded(
                                        RoleOperation.CREATE, 1L, 50L, new RoleAuditDetail.Name("営業"), NOW, ORIGIN)))
                        .doesNotThrowAnyException();

                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(keyValueObjects(error))
                            .containsEntry("auditEventType", AuditEventType.ROLE_CREATED)
                            .containsEntry("result", AuditResult.SUCCESS)
                            .containsEntry("actorUserId", 1L)
                            .containsEntry("targetRoleId", 50L)
                            .containsEntry("detail", "{\"name\":\"営業\"}")
                            .doesNotContainKeys("targetGroupId", "targetUserId");
                });
            }
        }

        @Test
        @DisplayName("a write failure of a work role switch is logged once with the user target and the switch detail")
        void writeFailureOfASwitchCarriesTheUser() {
            doThrow(new IllegalStateException("write failed")).when(recorder).record(any());

            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> timedListener()
                                .onRoleAuditEvent(RoleAuditEvent.succeeded(
                                        RoleOperation.SWITCH_WORK_ROLE,
                                        8L,
                                        50L,
                                        8L,
                                        null,
                                        new RoleAuditDetail.WorkRoleSwitch(null, null, "営業", null),
                                        NOW,
                                        ORIGIN)))
                        .doesNotThrowAnyException();

                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(keyValueObjects(error))
                            .containsEntry("auditEventType", AuditEventType.WORK_ROLE_SWITCHED)
                            .containsEntry("actorUserId", 8L)
                            .containsEntry("targetUserId", 8L)
                            .containsEntry("targetRoleId", 50L)
                            .doesNotContainKey("targetGroupId");
                    assertThat((String) keyValueObjects(error).get("detail")).contains("\"toRoleName\":\"営業\"");
                });
            }
        }

        @Test
        @DisplayName("an assignment to a group is appended with the group target and no user target")
        void groupAssignmentAppended() {
            timedListener()
                    .onRoleAuditEvent(RoleAuditEvent.failed(
                            RoleOperation.ASSIGN,
                            1L,
                            50L,
                            null,
                            70L,
                            RoleAuditFailure.GROUP_NOT_FOUND,
                            new RoleAuditDetail.Assignment("営業", null),
                            NOW,
                            ORIGIN));

            AuditEvent recorded = captureRecorded();
            assertThat(recorded.getEventType()).isEqualTo(AuditEventType.ROLE_ASSIGNED);
            assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.GROUP_NOT_FOUND);
            assertThat(recorded.getTargetGroupId()).isEqualTo(70L);
            assertThat(recorded.getTargetUserId()).isNull();
        }
    }

    /**
     * グループとロールで同じ形の受け取り（出来事が無い・detail が長すぎる）。段4で、2つのクラスが同じ形で持っていた確かめを、受け取りの
     * 口と期待の項目を引数の組にした表にした。
     */
    @Nested
    class GroupAndRole {

        static Stream<Arguments> missingEvents() {
            return Stream.of(
                    arguments("group", (Consumer<AuditEventListener>) listener -> listener.onGroupAuditEvent(null)),
                    arguments("role", (Consumer<AuditEventListener>) listener -> listener.onRoleAuditEvent(null)));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("missingEvents")
        @DisplayName("a missing event is absorbed and logged once with empty fields, nothing is appended")
        void missingEventIsLoggedWithEmptyFields(String name, Consumer<AuditEventListener> receive) {
            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> receive.accept(timedListener())).doesNotThrowAnyException();

                verify(recorder, never()).record(any());
                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(keyValueObjects(error))
                            .containsEntry("actorUserId", null)
                            .containsEntry("auditEventType", null)
                            .doesNotContainKeys("targetGroupId", "targetRoleId", "targetUserId", "detail");
                });
            }
        }

        /** 受け取りの口・出来事の種類と対象（期待の項目）・載せない対象のキー。 */
        static Stream<Arguments> tooLongDetails() {
            String longName = "あ".repeat(AuditEvent.MAX_DETAIL_LENGTH);
            return Stream.of(
                    arguments(
                            "group member event",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onGroupAuditEvent(GroupAuditEvent.succeeded(
                                            GroupOperation.REMOVE_MEMBER,
                                            1L,
                                            70L,
                                            80L,
                                            new GroupAuditDetail.Membership(longName),
                                            Group.NOW,
                                            Group.ORIGIN)),
                            Map.<String, Object>of(
                                    "auditEventType",
                                    AuditEventType.GROUP_MEMBER_REMOVED,
                                    "targetUserId",
                                    80L,
                                    "targetGroupId",
                                    70L),
                            List.of("targetRoleId")),
                    arguments(
                            "role event (B3 hand-over)",
                            (Consumer<AuditEventListener>)
                                    listener -> listener.onRoleAuditEvent(RoleAuditEvent.succeeded(
                                            RoleOperation.DELETE,
                                            1L,
                                            51L,
                                            new RoleAuditDetail.Name(longName),
                                            Role.NOW,
                                            Role.ORIGIN)),
                            Map.<String, Object>of("auditEventType", AuditEventType.ROLE_DELETED, "targetRoleId", 51L),
                            List.of("targetGroupId", "targetUserId")));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("tooLongDetails")
        @DisplayName("an event whose detail is too long is not appended and the log carries the event's own fields")
        void tooLongDetailFallsBackToEventFields(
                String name, Consumer<AuditEventListener> receive, Map<String, Object> targets, List<String> absent) {
            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> receive.accept(timedListener())).doesNotThrowAnyException();

                verify(recorder, never()).record(any());
                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(keyValueObjects(error))
                            .containsAllEntriesOf(targets)
                            .containsEntry("result", AuditResult.SUCCESS)
                            .containsEntry("actorUserId", 1L)
                            .containsEntry("exceptionType", IllegalArgumentException.class.getName())
                            .doesNotContainKeys(absent.toArray(String[]::new));
                    assertThat((String) keyValueObjects(error).get("detail"))
                            .hasSizeGreaterThan(AuditEvent.MAX_DETAIL_LENGTH);
                });
            }
        }
    }

    /** 業務データの操作の出来事の受け取り（Intent 261016-business-data-views の U2、BR11.1・BR11.5・BR11.6、NFR8.4）。値はすべて架空。 */
    @Nested
    class BusinessData {

        static final Instant NOW = Instant.parse("2026-10-20T01:02:03Z");

        static final String KEY_VALUE = "主キーの値-秘密";

        static final WriteOrigin ORIGIN =
                new WriteOrigin("192.0.2.41", "Mozilla/5.0", "/api/tables/rows", "trace-0041");

        private static BusinessDataChangedEvent event(BusinessDataAuditReason reason) {
            return BusinessDataChangedEvent.of(
                    3L,
                    7L,
                    "sample",
                    "item",
                    WriteOperation.UPDATE,
                    reason,
                    AuditDetailBuilder.build(Map.of("id", KEY_VALUE)),
                    NOW,
                    ORIGIN);
        }

        @Test
        @DisplayName("a business data event is appended exactly once with its columns and detail")
        void appendedOnce() {
            timedListener().onBusinessDataChanged(event(BusinessDataAuditReason.BUSINESS_DUPLICATE_VALUE));

            AuditEvent recorded = captureRecorded();
            assertThat(recorded.getEventType()).isEqualTo(AuditEventType.BUSINESS_ROW_UPDATED);
            assertThat(recorded.getResult()).isEqualTo(AuditResult.FAILURE);
            assertThat(recorded.getFailureReason()).isEqualTo(AuditFailureReason.BUSINESS_DUPLICATE_VALUE);
            assertThat(recorded.getTargetTable()).isEqualTo("item");
            assertThat(recorded.getDetail()).contains(KEY_VALUE);
        }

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

        @Test
        @DisplayName("a write failure logs once without the detail, the key values or the cause")
        void writeFailureHidesTheKey() {
            doThrow(new IllegalStateException("書き込みに失敗 " + KEY_VALUE))
                    .when(recorder)
                    .record(any());

            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> timedListener().onBusinessDataChanged(event(null)))
                        .doesNotThrowAnyException();

                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(error.getThrowableProxy()).as("原因を載せない").isNull();
                    assertThat(keyValueObjects(error))
                            .containsEntry("auditEventType", AuditEventType.BUSINESS_ROW_UPDATED)
                            .containsEntry("result", AuditResult.SUCCESS)
                            .containsEntry("actorUserId", 3L)
                            .containsEntry("targetSchema", "sample")
                            .containsEntry("targetTable", "item")
                            .containsEntry("workRoleId", 7L)
                            .containsEntry("keyColumnCount", 1)
                            .containsEntry("keyTruncated", false)
                            .containsEntry("exceptionType", IllegalStateException.class.getName())
                            .doesNotContainKey("detail");
                    assertThat(error.getFormattedMessage() + keyValueObjects(error))
                            .doesNotContain(KEY_VALUE);
                });
            }
        }

        @Test
        @DisplayName("a missing event is absorbed and logged once with empty fields, nothing is appended")
        void missingEvent() {
            try (LogEvents logs = LogEvents.capture(AuditEventListener.class)) {
                assertThatCode(() -> timedListener().onBusinessDataChanged(null))
                        .doesNotThrowAnyException();

                verify(recorder, never()).record(any());
                assertThat(logs.list()).singleElement().satisfies(error -> {
                    assertThat(error.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(error.getThrowableProxy()).isNull();
                });
            }
        }
    }
}
