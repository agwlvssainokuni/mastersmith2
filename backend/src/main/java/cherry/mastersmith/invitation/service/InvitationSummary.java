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

import java.time.Instant;

/** 招待の要約（一覧・招待・送り直しの応答に渡す。契約 C5 の Invitation、BR5.3・BR5.4）。トークン・ハッシュ・招待の URL を持たない。 */
public record InvitationSummary(
        long invitationId,
        String email,
        String language,
        String invitedBy,
        Instant invitedAt,
        Instant expiresAt,
        String sendResult,
        boolean expired) {}
