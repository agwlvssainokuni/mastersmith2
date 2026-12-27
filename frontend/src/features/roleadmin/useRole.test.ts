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
import { act, renderHook, waitFor } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { deferred } from '../../shared/testing/deferred'
import type { RoleAdminApi } from './api/roleAdminApi'
import type { Role } from './api/types'
import { useRole } from './useRole'

/** getRole だけを持つ API。答えは ID ごとに後から返す */
function apiWithPendingRoles() {
  const first = deferred<Role>()
  const second = deferred<Role>()
  const getRole = vi.fn((roleId: number) => (roleId === 1 ? first.promise : second.promise))
  return { api: { getRole } as unknown as RoleAdminApi, getRole, first, second }
}

const role = (roleId: number) => ({ roleId, name: `ロール${roleId}` }) as unknown as Role

describe('useRole', () => {
  it('drops the late answer of the previous role after moving to an unreadable ID', async () => {
    const { api, getRole, first } = apiWithPendingRoles()
    const { result, rerender } = renderHook(
      ({ roleId }: { roleId: number | undefined }) => useRole(api, roleId, () => false),
      { initialProps: { roleId: 1 as number | undefined } },
    )
    await waitFor(() => expect(getRole).toHaveBeenCalledWith(1))
    rerender({ roleId: undefined })
    await waitFor(() => expect(result.current.phase).toBe('missing'))
    await act(async () => first.resolve(role(1)))
    expect(result.current.phase).toBe('missing')
    expect(result.current.role).toBeNull()
  })

  it('shows the last role when the answers arrive out of order', async () => {
    const { api, getRole, first, second } = apiWithPendingRoles()
    const { result, rerender } = renderHook(({ roleId }) => useRole(api, roleId, () => false), {
      initialProps: { roleId: 1 },
    })
    await waitFor(() => expect(getRole).toHaveBeenCalledWith(1))
    rerender({ roleId: 2 })
    await waitFor(() => expect(getRole).toHaveBeenCalledWith(2))
    await act(async () => second.resolve(role(2)))
    await act(async () => first.resolve(role(1)))
    expect(result.current.phase).toBe('ready')
    expect(result.current.role).toEqual(role(2))
  })
})
