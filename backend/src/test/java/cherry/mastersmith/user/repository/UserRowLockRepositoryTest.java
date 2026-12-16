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
package cherry.mastersmith.user.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 利用者の行の排他の DB アクセスの単体テスト（上限切れを本体の中で受けて Busy にすること。{@code reliability-design.md} 5.2）。 */
class UserRowLockRepositoryTest {

    private EntityManager entityManager;

    private TypedQuery<Long> adminRowsQuery;

    private TypedQuery<Long> userRowQuery;

    private UserRowLockRepository repository;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        entityManager = mock(EntityManager.class);
        adminRowsQuery = mock(TypedQuery.class, RETURNS_SELF);
        userRowQuery = mock(TypedQuery.class, RETURNS_SELF);
        when(entityManager.createQuery(contains("u.adminFlag = true or u.userId = :target"), any()))
                .thenAnswer(invocation -> adminRowsQuery);
        when(entityManager.createQuery(contains("where u.userId = :userId"), any()))
                .thenAnswer(invocation -> userRowQuery);
        repository = new UserRowLockRepository(entityManager);
    }

    @Test
    @DisplayName("other persistence exceptions are thrown as they are")
    void otherExceptionsPassThrough() {
        PersistenceException other = new PersistenceException("other", new IllegalStateException("x"));
        when(adminRowsQuery.getResultList()).thenThrow(other);
        when(userRowQuery.getResultList()).thenThrow(other);

        assertThatThrownBy(() -> repository.lockAdminRowsAndTarget(7L)).isSameAs(other);
        assertThatThrownBy(() -> repository.lockUserRow(7L)).isSameAs(other);
    }
}
