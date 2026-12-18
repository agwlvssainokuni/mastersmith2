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
package cherry.mastersmith.role.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cherry.mastersmith.common.error.domain.BusinessException;
import cherry.mastersmith.common.request.domain.RequestOrigin;
import cherry.mastersmith.common.testsupport.RecordingTransactionManager;
import cherry.mastersmith.group.service.GroupMembershipQuery;
import cherry.mastersmith.role.domain.RoleAuditEvent;
import cherry.mastersmith.role.domain.RoleAuditFailure;
import cherry.mastersmith.role.domain.RoleProblemTypes;
import cherry.mastersmith.role.repository.AssignedRoleRow;
import cherry.mastersmith.role.repository.GroupAssignedRoleRow;
import cherry.mastersmith.role.repository.RoleAssignmentRepository;
import cherry.mastersmith.role.repository.WorkRoleSelectionRepository;
import cherry.mastersmith.role.store.RoleStore;
import cherry.mastersmith.role.store.RoleStoreOutcome;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 作業ロールの読み取りと切り替えの業務処理（FS の 2.10、BR7.1〜BR7.8・BR11.3・BR11.4、計画の 8.3）の単体テスト。
 */
class WorkRoleServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-09T04:00:00Z");

    private static final long USER = 8L;

    private static final long GROUP = 70L;

    private static final RequestOrigin ORIGIN = new RequestOrigin("192.0.2.80", "Mozilla/5.0", "trace-0080");

    private final RoleStore store = mock(RoleStore.class);

    private final RoleAssignmentRepository assignments = mock(RoleAssignmentRepository.class);

    private final WorkRoleSelectionRepository selections = mock(WorkRoleSelectionRepository.class);

    private final GroupMembershipQuery groups = mock(GroupMembershipQuery.class);

    private final RoleBarrier barrier = mock(RoleBarrier.class);

    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

    private final RecordingTransactionManager recording = new RecordingTransactionManager();

    private final List<RoleAuditEvent> events = new ArrayList<>();

    private final WorkRoleService service = new WorkRoleService(
            new RoleStoreTransactions(store, recording),
            new UserRoleReader(assignments, groups, selections),
            barrier,
            publisher,
            Clock.fixed(NOW, ZoneOffset.UTC),
            recording);

    WorkRoleServiceTest() {
        doAnswer(invocation -> events.add(invocation.getArgument(0)))
                .when(publisher)
                .publishEvent(any(Object.class));
        when(assignments.findDirectRolesOfUser(USER))
                .thenReturn(List.of(new AssignedRoleRow(3L, "経理"), new AssignedRoleRow(9L, "総務")));
        when(groups.groupIdsOfUser(USER)).thenReturn(Set.of(GROUP));
        when(assignments.findRolesOfGroups(Set.of(GROUP)))
                .thenReturn(List.of(new GroupAssignedRoleRow(GROUP, 5L, "営業")));
        when(selections.findRoleIdOfUser(USER)).thenReturn(Optional.empty());
        when(store.saveWorkRoleSelection(anyLong(), anyLong(), any())).thenReturn(new RoleStoreOutcome.Done<>(null));
    }

    @Test
    @DisplayName("switching to the stored role writes nothing and records nothing (BR7.6)")
    void switchToTheStoredRole() {
        when(selections.findRoleIdOfUser(USER)).thenReturn(Optional.of(5L));

        service.switchTo(USER, ORIGIN, 5L);

        verify(store, never()).saveWorkRoleSelection(anyLong(), anyLong(), any());
        assertThat(events).isEmpty();
        assertThat(recording.rollbackOnlyMarks()).isZero();
    }

    @Test
    @DisplayName("a role outside the user's roles and a missing role are refused alike after rolling back (BR7.5)")
    void notAssigned() {
        for (long requested : new long[] {4L, 999_999L, 0L, -1L}) {
            events.clear();
            assertThatThrownBy(() -> service.switchTo(USER, ORIGIN, requested))
                    .isInstanceOfSatisfying(
                            BusinessException.class,
                            e -> assertThat(e.getProblemType()).isEqualTo(RoleProblemTypes.ROLE_NOT_ASSIGNED));
            assertThat(events).singleElement().satisfies(event -> {
                assertThat(event.failure()).isEqualTo(RoleAuditFailure.ROLE_NOT_ASSIGNED);
                assertThat(event.targetRoleId()).isEqualTo(requested);
                assertThat(event.targetUserId()).isEqualTo(USER);
                assertThat(event.actorUserId()).isEqualTo(USER);
                assertThat(event.detail()).isNull();
            });
        }
        verify(store, never()).saveWorkRoleSelection(anyLong(), anyLong(), any());
        verify(barrier, never()).afterCheck(any(), any());
    }

    @Test
    @DisplayName("a busy selection key is ROLE_BUSY without an event")
    void busy() {
        when(store.saveWorkRoleSelection(USER, 9L, NOW))
                .thenReturn(new RoleStoreOutcome.Busy<>(RoleStore.WORK_ROLE_SELECTION_KEY));

        assertThatThrownBy(() -> service.switchTo(USER, ORIGIN, 9L))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        e -> assertThat(e.getProblemType()).isEqualTo(RoleProblemTypes.ROLE_BUSY));

        assertThat(events).isEmpty();
        assertThat(recording.rollbackOnlyMarks()).isEqualTo(1);
        verify(barrier, never()).afterWrite(any(), any());
    }
}
