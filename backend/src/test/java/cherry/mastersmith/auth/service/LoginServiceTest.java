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
package cherry.mastersmith.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import cherry.mastersmith.auth.domain.AuthProblemTypes;
import cherry.mastersmith.auth.domain.AuthenticationEvent;
import cherry.mastersmith.auth.domain.AuthenticationEventType;
import cherry.mastersmith.auth.domain.ClientInfo;
import cherry.mastersmith.auth.domain.LoginAttemptState;
import cherry.mastersmith.auth.domain.LoginFailureReason;
import cherry.mastersmith.auth.repository.LoginAttemptStateRepository;
import cherry.mastersmith.auth.repository.RefreshTokenRepository;
import cherry.mastersmith.auth.testsupport.TestSigningKeyEnvironmentPostProcessor;
import cherry.mastersmith.common.error.domain.BusinessException;
import cherry.mastersmith.common.testsupport.LogEvents;
import cherry.mastersmith.user.domain.Password;
import cherry.mastersmith.user.domain.RedactedText;
import cherry.mastersmith.user.service.PasswordVerification;
import cherry.mastersmith.user.service.UserAccountService;
import cherry.mastersmith.user.service.UserSummary;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

class LoginServiceTest {

    private static final Instant NOW = Instant.parse("2026-09-22T00:00:00Z");

    private static final ClientInfo CLIENT = new ClientInfo("192.0.2.1", "テスト用のブラウザ", "trace-1");

    private static final UserSummary USER =
            new UserSummary(7, "user@example.com", false, "テスト 利用者", "ja", "system", "md", false);

    private static final UserSummary SUSPENDED =
            new UserSummary(7, "user@example.com", false, "テスト 利用者", "ja", "system", "md", true);

    private final UserAccountService userAccountService = mock(UserAccountService.class);

    private final LoginAttemptStateRepository attempts = mock(LoginAttemptStateRepository.class);

    private final RefreshTokenRepository refreshTokens = mock(RefreshTokenRepository.class);

    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

    private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);

    private final LoginAttemptBarrier barrier = mock(LoginAttemptBarrier.class);

    private LoginService service;

    @BeforeEach
    void setUp() {
        String key = TestSigningKeyEnvironmentPostProcessor.randomKey(32);
        AuthProperties properties = SigningKeyProviderTest.properties(key);
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        service = new LoginService(
                userAccountService,
                attempts,
                refreshTokens,
                new AccessTokenService(new SigningKeyProvider(properties), properties, clock),
                publisher,
                properties,
                clock,
                transactionManager,
                barrier);
    }

    private void givenVerification(UserSummary user, boolean matched) {
        when(userAccountService.verifyPassword(eq(new RedactedText("user@example.com")), any(Password.class)))
                .thenReturn(new PasswordVerification("user@example.com", user, matched));
    }

    private void givenState(int failures, Instant lockedUntil) {
        when(attempts.lockForUpdate(7)).thenReturn(Optional.of(new LoginAttemptState(7, failures, lockedUntil)));
    }

    private BusinessException fail() {
        try {
            service.login(new LoginCommand("user@example.com", new Password("パスワード")), CLIENT);
        } catch (BusinessException e) {
            return e;
        }
        throw new AssertionError("ログインが成功してしまった");
    }

    private AuthenticationEvent event() {
        ArgumentCaptor<AuthenticationEvent> captor = ArgumentCaptor.forClass(AuthenticationEvent.class);
        verify(publisher).publishEvent(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("the failure that reaches the threshold locks and logs only the user id at INFO")
    void locks() {
        givenVerification(USER, false);
        givenState(4, null);

        try (LogEvents events = LogEvents.capture(LoginService.class)) {
            fail();
            assertThat(events.list()).singleElement().satisfies(log -> {
                assertThat(log.getLevel()).isEqualTo(Level.INFO);
                assertThat(log.getKeyValuePairs().toString()).contains("userId").doesNotContain("user@example.com");
            });
        }
        verify(attempts).update(7, 5, NOW.plus(Duration.ofMinutes(30)));
    }

    @Test
    @DisplayName("a row created at the same time by another login is treated as existing")
    void duplicateRowIsExisting() {
        givenVerification(USER, true);
        when(attempts.lockForUpdate(7))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(new LoginAttemptState(7, 0, null)));
        doThrow(new DuplicateKeyException("重複")).when(attempts).createIfAbsent(7);

        Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(LoginService.class);
        Level before = logger.getLevel();
        logger.setLevel(Level.DEBUG);
        try (LogEvents events = LogEvents.capture(LoginService.class)) {
            IssuedTokens tokens = service.login(new LoginCommand("user@example.com", new Password("パスワード")), CLIENT);

            assertThat(tokens.user()).isEqualTo(USER);
            assertThat(events.list()).singleElement().satisfies(log -> {
                assertThat(log.getLevel()).isEqualTo(Level.DEBUG);
                assertThat(log.getKeyValuePairs().toString()).contains("userId");
            });
        } finally {
            logger.setLevel(before);
        }
        verify(attempts).update(7, 0, null);
        assertThat(event().eventType()).isEqualTo(AuthenticationEventType.LOGIN_SUCCEEDED);
    }

    @Test
    @DisplayName("a row still missing after creating it fails loudly")
    void rowStillMissing() {
        givenVerification(USER, true);
        when(attempts.lockForUpdate(7)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginCommand("user@example.com", new Password("パスワード")), CLIENT))
                .isInstanceOf(IllegalStateException.class);

        verify(attempts).createIfAbsent(7);
        verify(attempts, never()).update(anyLong(), anyInt(), any());
        verifyNoInteractions(publisher, refreshTokens);
    }

    /** 停止中の失敗に共通の確かめ（出来事は理由 ACCOUNT_SUSPENDED の1件、トークンは発行も保存もしない）。 */
    private void assertSuspendedFailure(BusinessException failure) {
        assertThat(failure.getProblemType()).isEqualTo(AuthProblemTypes.AUTHENTICATION_FAILED);
        AuthenticationEvent event = event();
        assertThat(event.eventType()).isEqualTo(AuthenticationEventType.LOGIN_FAILED);
        assertThat(event.failureReason()).isEqualTo(LoginFailureReason.ACCOUNT_SUSPENDED);
        assertThat(event.userId()).isEqualTo(7L);
        assertThat(event.enteredEmail()).isEqualTo("user@example.com");
        verify(refreshTokens, never()).save(any());
    }

    /**
     * 停止中の利用者の表の1行（パスワードの一致とロックの状態の行の組）。
     *
     * @param name 行の名前
     * @param matched パスワードが一致するか
     * @param failures 失敗の数
     * @param lockedUntil 解除の時刻（ロックしていなければ null）
     */
    record SuspendedCase(String name, boolean matched, int failures, Instant lockedUntil) {

        @Override
        public String toString() {
            return name;
        }
    }

    static Stream<SuspendedCase> suspendedCases() {
        return Stream.of(
                new SuspendedCase("correct password", true, 2, null),
                new SuspendedCase("wrong password", false, 0, null),
                new SuspendedCase("correct password while locked", true, 5, NOW.plusSeconds(60)),
                // しきい値（5）−1 の状態で誤ったパスワードを送っても、数えずロックもしない。
                new SuspendedCase("wrong password one below the threshold", false, 4, null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("suspendedCases")
    @DisplayName(
            "a suspended user is rejected with ACCOUNT_SUSPENDED, not PASSWORD_MISMATCH, the read values are written"
                    + " once without counting or locking, and nothing is logged")
    void suspendedUserIsRejected(SuspendedCase suspendedCase) {
        givenVerification(SUSPENDED, suspendedCase.matched());
        givenState(suspendedCase.failures(), suspendedCase.lockedUntil());

        try (LogEvents events = LogEvents.capture(LoginService.class)) {
            assertSuspendedFailure(fail());
            // ロックのログも、停止で拒否したことのログも出さない。
            assertThat(events.list()).isEmpty();
        }

        verify(attempts, times(1)).update(anyLong(), anyInt(), any());
        verify(attempts).update(7, suspendedCase.failures(), suspendedCase.lockedUntil());
    }

    @Test
    @DisplayName("the waiting point is not passed for a dummy row or a missing row (U3 B4)")
    void noBarrierForDummyOrMissingRow() {
        givenVerification(null, false);
        when(attempts.lockDummyForUpdate()).thenReturn(new LoginAttemptState(-2, 0, null));
        fail();

        givenVerification(USER, true);
        when(attempts.lockForUpdate(7)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.login(new LoginCommand("user@example.com", new Password("パスワード")), CLIENT))
                .isInstanceOf(IllegalStateException.class);

        verifyNoInteractions(barrier);
    }
}
