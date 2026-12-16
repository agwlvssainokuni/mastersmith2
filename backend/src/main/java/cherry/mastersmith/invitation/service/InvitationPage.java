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

import cherry.mastersmith.invitation.domain.UnavailableReason;
import java.util.List;

/** 招待の一覧の1ページ（契約 C5 の InvitationPage、BR5.1〜BR5.4）。 */
public record InvitationPage(
        List<InvitationSummary> items,
        int page,
        int size,
        long total,
        boolean invitationEnabled,
        List<UnavailableReason> unavailableReasons) {

    /** 一覧を変えられない写しにする。 */
    public InvitationPage {
        items = List.copyOf(items);
        unavailableReasons = List.copyOf(unavailableReasons);
    }
}
