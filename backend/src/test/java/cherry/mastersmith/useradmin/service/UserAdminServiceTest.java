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
package cherry.mastersmith.useradmin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cherry.mastersmith.auth.domain.LockView;
import cherry.mastersmith.auth.service.LockAdministrationService;
import cherry.mastersmith.auth.service.LoginFailureResetPreparation;
import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.common.request.domain.RequestOrigin;
import cherry.mastersmith.common.testsupport.LogEvents;
import cherry.mastersmith.common.testsupport.RecordingTransactionManager;
import cherry.mastersmith.user.domain.Language;
import cherry.mastersmith.user.domain.UserAdminSummary;
import cherry.mastersmith.user.service.AdminRowsLock;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.service.UserAdminSlice;
import cherry.mastersmith.user.service.UserRowLock;
import cherry.mastersmith.useradmin.domain.AdminOperation;
import cherry.mastersmith.useradmin.domain.UserAdminAuditEvent;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

/** 利用者の管理の業務処理（B3 の一覧と氏名・言語の変更、BR1.1〜BR1.9・BR5.1〜BR5.3。B4 の5つの操作）の単体テスト。 */
class UserAdminServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-02T00:00:00Z");

    private final UserAccountService userAccounts = mock(UserAccountService.class);

    private final LockAdministrationService locks = mock(LockAdministrationService.class);

    private final RefreshTokenRevocationService revocations = mock(RefreshTokenRevocationService.class);

    private final UserAdminBarrier barrier = mock(UserAdminBarrier.class);

    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

    private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);

    private UserAdminService service;

    @BeforeEach
    void setUp() {
        when(transactionManager.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        service = new UserAdminService(
                userAccounts,
                locks,
                revocations,
                barrier,
                publisher,
                Clock.fixed(NOW, ZoneOffset.UTC),
                transactionManager);
    }

    private static UserAdminSummary summary(long id) {
        return new UserAdminSummary(id, "user" + id + "@example.com", "利用者 " + id, Language.JA, false, false, NOW);
    }

    @Test
    @DisplayName("a page is read in one read-only transaction with lock views and the self flag")
    void listsPage() {
        when(userAccounts.findAdminPage(null, 20, 20))
                .thenReturn(new UserAdminSlice(List.of(summary(5), summary(6)), 22));
        LockView locked = new LockView(true, NOW.plusSeconds(60), true);
        when(locks.lockViewsOf(List.of(5L, 6L))).thenReturn(Map.of(5L, locked, 6L, LockView.NONE));

        UserAdminListResult result = service.list(6, "2", null);

        assertThat(result).isInstanceOf(UserAdminListResult.Listed.class);
        UserAdminPage page = ((UserAdminListResult.Listed) result).page();
        assertThat(page.page()).isEqualTo(2);
        assertThat(page.size()).isEqualTo(20);
        assertThat(page.total()).isEqualTo(22);
        assertThat(page.items())
                .containsExactly(
                        new UserAdminEntry(summary(5), locked, false),
                        new UserAdminEntry(summary(6), LockView.NONE, true));
        ArgumentCaptor<TransactionDefinition> definition = ArgumentCaptor.forClass(TransactionDefinition.class);
        verify(transactionManager).getTransaction(definition.capture());
        assertThat(definition.getValue().isReadOnly()).isTrue();
    }

    @Test
    @DisplayName("a user missing from the lock views is shown as not locked")
    void missingLockView() {
        when(userAccounts.findAdminPage(null, 0, 20)).thenReturn(new UserAdminSlice(List.of(summary(7)), 1));
        when(locks.lockViewsOf(List.of(7L))).thenReturn(Map.of());

        UserAdminPage page = ((UserAdminListResult.Listed) service.list(1, "1", null)).page();

        assertThat(page.items().getFirst().lock()).isEqualTo(LockView.NONE);
    }

    // --- B4: 5つの操作（FS の 2.2〜2.7、BR2.1〜BR2.6・BR3.5・BR4.1〜BR4.6・BR6.1、reliability-design.md 5.3 の2行目）

    private static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.9", "Agent/9", "trace-9");

    private static final long ACTOR = 1L;

    private static final long TARGET = 50L;

    private final RecordingTransactionManager recording = new RecordingTransactionManager();

    private UserAdminService operations() {
        return new UserAdminService(
                userAccounts, locks, revocations, barrier, publisher, Clock.fixed(NOW, ZoneOffset.UTC), recording);
    }

    private static UserAdminSummary target(boolean admin, boolean suspended) {
        return new UserAdminSummary(TARGET, "target@example.com", "対象 太郎", Language.JA, admin, suspended, NOW);
    }

    private static UserAdminSummary actor(boolean admin, boolean suspended) {
        return new UserAdminSummary(ACTOR, "actor@example.com", "管理 花子", Language.JA, admin, suspended, NOW);
    }

    private void givenAdminRows(UserAdminSummary target, Long... activeAdmins) {
        when(userAccounts.lockAdminRowsInIdOrder(TARGET))
                .thenReturn(new AdminRowsLock.Locked(Optional.ofNullable(target), Set.of(activeAdmins)));
    }

    private OperationResult run(AdminOperation operation) {
        UserAdminService service = operations();
        return switch (operation) {
            case GRANT_ADMIN -> service.grantAdmin(ACTOR, ORIGIN, TARGET);
            case REVOKE_ADMIN -> service.revokeAdmin(ACTOR, ORIGIN, TARGET);
            case SUSPEND -> service.suspend(ACTOR, ORIGIN, TARGET);
            case RESUME -> service.resume(ACTOR, ORIGIN, TARGET);
            case RESET_LOGIN_FAILURES -> service.resetLoginFailures(ACTOR, ORIGIN, TARGET);
        };
    }

    private void assertNoWrite() {
        verify(userAccounts, never()).setAdmin(anyLong(), anyBoolean());
        verify(userAccounts, never()).setSuspended(anyLong(), anyBoolean());
        verify(locks, never()).completeFailureReset(anyLong());
        verifyNoInteractions(revocations);
    }

    @Test
    @DisplayName("resume and reset re-read the actor without a lock and refuse a suspended or non-admin actor")
    void operatorNotAdminForResumeAndReset() {
        when(userAccounts.lockUserRow(TARGET)).thenReturn(new UserRowLock.Locked(Optional.of(target(false, true))));
        when(userAccounts.findAdminSummary(TARGET)).thenReturn(Optional.of(target(false, false)));
        when(locks.prepareFailureReset(TARGET)).thenReturn(new LoginFailureResetPreparation.Ready());
        when(userAccounts.findAdminSummary(ACTOR))
                .thenReturn(Optional.of(actor(true, true)), Optional.of(actor(false, false)), Optional.empty());
        UserAdminService service = operations();

        assertThat(service.resume(ACTOR, ORIGIN, TARGET)).isEqualTo(new OperationResult.OperatorNotAdmin());
        assertThat(service.resetLoginFailures(ACTOR, ORIGIN, TARGET)).isEqualTo(new OperationResult.OperatorNotAdmin());
        assertThat(service.resume(ACTOR, ORIGIN, TARGET)).isEqualTo(new OperationResult.OperatorNotAdmin());
        assertNoWrite();
        verify(publisher, times(3)).publishEvent(any(UserAdminAuditEvent.class));
    }

    @Test
    @DisplayName("a failure while revoking that is not a lock failure is thrown as is and emits no event (R-01)")
    void suspendRevocationOtherFailureIsThrown() {
        givenAdminRows(target(false, false), ACTOR);
        DataIntegrityViolationException failure =
                new DataIntegrityViolationException("other", new SQLException("other", "23505", 23505));
        doThrow(failure).when(revocations).revokeAllRefreshTokens(TARGET);

        try (LogEvents logs = LogEvents.capture(UserAdminService.class)) {
            assertThatThrownBy(() -> run(AdminOperation.SUSPEND)).isSameAs(failure);
            assertThat(logs.list()).isEmpty();
        }
        assertThat(recording.rollbackOnlyMarks()).isZero();
        assertThat(recording.rollbacks()).as("例外で巻き戻る").isEqualTo(1);
        assertThat(recording.commits()).isZero();
        verifyNoInteractions(publisher);
    }

    @Test
    @DisplayName("a missing origin is refused before any transaction starts")
    void originIsRequired() {
        UserAdminService service = operations();

        assertThatThrownBy(() -> service.grantAdmin(ACTOR, null, TARGET)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.resume(ACTOR, null, TARGET)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.resetLoginFailures(ACTOR, null, TARGET))
                .isInstanceOf(NullPointerException.class);
        assertThat(recording.definitions()).isEmpty();
    }
}
