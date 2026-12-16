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
package cherry.mastersmith.auth.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cherry.mastersmith.auth.domain.LoginAttemptState;
import cherry.mastersmith.common.persistence.RowLockUnavailableException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** ロックの状態の DB アクセスの単体テスト（排他の待ちの上限切れを本体の中で受けること。U3 の E1）。 */
class LoginAttemptStateRepositoryTest {

    /** 行の値に見立てた、出力の中で見分けやすい文字。 */
    private static final String ROW_VALUE = "row-value-locked-until-2026-10-02T09:41:07Z";

    private EntityManager entityManager;

    private TypedQuery<LoginAttemptState> lockQuery;

    private LoginAttemptStateRepository repository;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        entityManager = mock(EntityManager.class);
        lockQuery = mock(TypedQuery.class, RETURNS_SELF);
        when(entityManager.createQuery(eq("select s from LoginAttemptState s where s.subjectId = :id"), any()))
                .thenAnswer(invocation -> lockQuery);
        repository = new LoginAttemptStateRepository(entityManager);
    }

    @Test
    @DisplayName("other persistence exceptions are thrown as they are from both methods")
    void otherExceptionsPassThrough() {
        PersistenceException other = new PersistenceException("other", new IllegalStateException("x"));
        when(lockQuery.getResultList()).thenThrow(other);

        assertThatThrownBy(() -> repository.lockForUpdate(7L)).isSameAs(other);
        assertThatThrownBy(() -> repository.tryLockForUpdate(7L)).isSameAs(other);
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("when every dummy row is held and the waited dummy row times out, the value-free exception is thrown")
    void dummyFallbackTimesOut() {
        TypedQuery<LoginAttemptState> skipQuery = mock(TypedQuery.class, RETURNS_SELF);
        when(entityManager.createQuery(contains("s.subjectId < 0"), any())).thenAnswer(invocation -> skipQuery);
        when(skipQuery.getResultList()).thenReturn(List.of());
        when(lockQuery.getResultList()).thenThrow(new LockTimeoutException(ROW_VALUE));

        assertThatThrownBy(() -> repository.lockDummyForUpdate())
                .isInstanceOf(RowLockUnavailableException.class)
                .hasNoCause();
    }
}
