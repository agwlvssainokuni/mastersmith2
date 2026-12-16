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
package cherry.mastersmith.invitation.lock;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cherry.mastersmith.invitation.domain.Invitation;
import cherry.mastersmith.invitation.domain.InvitationEmail;
import cherry.mastersmith.invitation.domain.InvitationState;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** 招待の行の排他の読み取りの断片の単体テスト（排他の待ちの上限切れを本体の中で受けること。U3 の E2〜E4）。 */
class InvitationLockQueriesImplTest {

    private static final InvitationEmail EMAIL = new InvitationEmail("hanako@example.com");

    private static final byte[] TOKEN_HASH = new byte[32];

    private EntityManager entityManager;

    private TypedQuery<Invitation> query;

    private InvitationLockQueriesImpl queries;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        entityManager = mock(EntityManager.class);
        query = mock(TypedQuery.class, RETURNS_SELF);
        when(entityManager.createQuery(anyString(), any(Class.class))).thenAnswer(invocation -> query);
        queries = new InvitationLockQueriesImpl(entityManager);
    }

    /** 3つのメソッドの呼び方。 */
    static Stream<Arguments> methods() {
        return Stream.of(
                Arguments.of("findByEmailAndStateForUpdate", (Function<InvitationLockQueries, Optional<Invitation>>)
                        q -> q.findByEmailAndStateForUpdate(EMAIL, InvitationState.PENDING)),
                Arguments.of("findByIdForUpdate", (Function<InvitationLockQueries, Optional<Invitation>>)
                        q -> q.findByIdForUpdate(5L)),
                Arguments.of("findByTokenHashForUpdate", (Function<InvitationLockQueries, Optional<Invitation>>)
                        q -> q.findByTokenHashForUpdate(TOKEN_HASH)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("methods")
    @DisplayName("other persistence exceptions are thrown as they are")
    void otherExceptionsPassThrough(String name, Function<InvitationLockQueries, Optional<Invitation>> call) {
        PersistenceException other = new PersistenceException("other", new SQLException("dup", "23505", 23505));
        when(query.getResultList()).thenThrow(other);

        assertThatThrownBy(() -> call.apply(queries)).isSameAs(other);
    }

    @Test
    @DisplayName("the email is bound as its value only inside the method, together with the state")
    void emailParameter() {
        when(query.getResultList()).thenReturn(List.of());

        queries.findByEmailAndStateForUpdate(EMAIL, InvitationState.PENDING);

        verify(query).setParameter("email", "hanako@example.com");
        verify(query).setParameter("state", InvitationState.PENDING);
    }
}
