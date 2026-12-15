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
package cherry.mastersmith.useradmin.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cherry.mastersmith.common.error.domain.ProblemType;
import cherry.mastersmith.user.domain.UserProblemTypes;
import java.util.Arrays;
import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * UserAdministration の問題の種類（BR2.3・BR7.5・NFR8.1）の単体テスト。
 *
 * <p>日英の文言と値の差し込みの印が無いこと・一覧が定義をそのまま返すこと・ほかの一覧と code・slug が重ならないことは、機能をまたぐ表
 * {@code ProblemTypeCatalogsTest}（ルートのパッケージ）が確かめる（段4でまとめた）。
 */
class UserAdminProblemTypesTest {

    @Test
    @DisplayName("the five operation codes are fixed to 409 and USER_NOT_FOUND is no longer listed here")
    void codeAndStatus() {
        assertThat(UserAdminProblemTypes.all())
                .extracting(ProblemType::code, ProblemType::status)
                .containsExactly(
                        Tuple.tuple("USER_ADMIN_SELF_OPERATION", 409),
                        Tuple.tuple("USER_ADMIN_TARGET_SUSPENDED", 409),
                        Tuple.tuple("USER_ADMIN_NO_CHANGE", 409),
                        Tuple.tuple("USER_ADMIN_LAST_ADMIN", 409),
                        Tuple.tuple("USER_ADMIN_BUSY", 409));
    }

    @Test
    @DisplayName("each rejection reason has exactly one problem type")
    void reasonToProblemType() {
        assertThat(UserAdminProblemTypes.of(RejectionReason.USER_NOT_FOUND)).isSameAs(UserProblemTypes.USER_NOT_FOUND);
        assertThat(UserAdminProblemTypes.of(RejectionReason.SELF_OPERATION))
                .isSameAs(UserAdminProblemTypes.SELF_OPERATION);
        assertThat(UserAdminProblemTypes.of(RejectionReason.TARGET_SUSPENDED))
                .isSameAs(UserAdminProblemTypes.TARGET_SUSPENDED);
        assertThat(UserAdminProblemTypes.of(RejectionReason.NO_CHANGE)).isSameAs(UserAdminProblemTypes.NO_CHANGE);
        assertThat(UserAdminProblemTypes.of(RejectionReason.LAST_ACTIVE_ADMIN))
                .isSameAs(UserAdminProblemTypes.LAST_ADMIN);
        assertThat(Arrays.stream(RejectionReason.values())
                        .map(UserAdminProblemTypes::of)
                        .distinct())
                .hasSize(RejectionReason.values().length)
                .doesNotContain(UserAdminProblemTypes.BUSY);
        assertThatThrownBy(() -> UserAdminProblemTypes.of(null)).isInstanceOf(NullPointerException.class);
    }
}
