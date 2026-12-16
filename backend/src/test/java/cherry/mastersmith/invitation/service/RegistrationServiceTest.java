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
package cherry.mastersmith.invitation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cherry.mastersmith.common.request.domain.RequestOrigin;
import cherry.mastersmith.invitation.domain.Invitation;
import cherry.mastersmith.invitation.domain.InvitationEmail;
import cherry.mastersmith.invitation.domain.InvitationToken;
import cherry.mastersmith.invitation.domain.RegistrationCompletedEvent;
import cherry.mastersmith.invitation.domain.RegistrationFailedEvent;
import cherry.mastersmith.invitation.repository.InvitationRepository;
import cherry.mastersmith.user.domain.FontSize;
import cherry.mastersmith.user.domain.Language;
import cherry.mastersmith.user.domain.RedactedText;
import cherry.mastersmith.user.domain.Theme;
import cherry.mastersmith.user.service.CreateUserResult;
import cherry.mastersmith.user.service.NewUser;
import cherry.mastersmith.user.service.UserAccountService;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

/** リンクの確かめと登録の完了の業務処理の単体テスト（BR3.2・BR7.1〜BR7.6・BR8.2・BR8.3）。 */
class RegistrationServiceTest {

    private static final Instant NOW = Instant.parse("2026-09-22T00:00:00Z");

    private static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.1", "agent", "trace");

    private static final String PASSWORD = "テスト用パスワード-0000";

    private final InvitationRepository repository = mock(InvitationRepository.class);

    private final UserAccountService users = mock(UserAccountService.class);

    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

    private final PlatformTransactionManager manager = mock(PlatformTransactionManager.class);

    private final InvitationToken token = InvitationToken.generate(new SecureRandom());

    private RegistrationService service;

    @BeforeEach
    void setUp() {
        when(manager.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        service = new RegistrationService(
                repository, users, new NoOpInvitationBarrier(), publisher, Clock.fixed(NOW, ZoneOffset.UTC), manager);
    }

    private Invitation invitation(Duration remaining) {
        Invitation invitation = new Invitation(
                new InvitationEmail("hanako@example.com"),
                Language.EN,
                token.hash(),
                9,
                NOW.minus(Duration.ofHours(1)),
                NOW.plus(remaining));
        ReflectionTestUtils.setField(invitation, "invitationId", 5L);
        return invitation;
    }

    private RegistrationCommand command(String tokenValue) {
        return new RegistrationCommand(tokenValue, "山田 花子", PASSWORD, PASSWORD, "ja", "dark", "lg");
    }

    private boolean committedAsRollbackOnly() {
        ArgumentCaptor<TransactionStatus> captor = ArgumentCaptor.forClass(TransactionStatus.class);
        verify(manager).commit(captor.capture());
        return captor.getValue().isRollbackOnly();
    }

    @Test
    @DisplayName("a valid invitation creates a non-admin user with the invitation email and completes the invitation")
    void completes() {
        Invitation invitation = invitation(Duration.ofSeconds(1));
        when(repository.findByTokenHashForUpdate(any())).thenReturn(Optional.of(invitation));
        when(users.createUser(any())).thenReturn(new CreateUserResult.Created(31));

        assertThat(service.complete(ORIGIN, command(token.value()))).isEqualTo(new CompleteResult.Completed());

        ArgumentCaptor<NewUser> created = ArgumentCaptor.forClass(NewUser.class);
        verify(users).createUser(created.capture());
        assertThat(created.getValue().email()).isEqualTo("hanako@example.com");
        assertThat(created.getValue().admin()).isFalse();
        assertThat(created.getValue().language()).isEqualTo(Language.JA);
        assertThat(created.getValue().theme()).isEqualTo(Theme.DARK);
        assertThat(created.getValue().fontSize()).isEqualTo(FontSize.LG);
        assertThat(invitation.getCompletedUserId()).isEqualTo(31L);
        assertThat(committedAsRollbackOnly()).isFalse();
        verify(publisher).publishEvent(any(RegistrationCompletedEvent.class));
        verify(publisher, never()).publishEvent(any(RegistrationFailedEvent.class));
    }

    @Test
    @DisplayName("verify returns the email and language only for a valid invitation of an unregistered email")
    void verifyLink() {
        Invitation invitation = invitation(Duration.ofHours(1));
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(invitation));

        assertThat(service.verify(new TokenCommand(token.value())))
                .isEqualTo(new VerifyResult.Valid(new InvitationView("hanako@example.com", "en")));
        when(users.existsByEmail(new RedactedText("hanako@example.com"))).thenReturn(true);
        assertThat(service.verify(new TokenCommand(token.value()))).isEqualTo(new VerifyResult.Rejected());
        assertThat(service.verify(new TokenCommand("bad"))).isEqualTo(new VerifyResult.Rejected());
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(invitation(Duration.ZERO)));
        assertThat(service.verify(new TokenCommand(token.value()))).isEqualTo(new VerifyResult.Rejected());
        verifyNoInteractions(publisher);
    }
}
