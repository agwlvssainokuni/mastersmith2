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
package cherry.mastersmith.useradmin.service;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.error.domain.ProblemType;
import cherry.mastersmith.user.domain.UserProblemTypes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * UserAdministration の問題の種類の起動時の一覧の単体テスト。
 *
 * <p>一覧が定義をそのまま返すこと・UserAccount の一覧と合わせて登録簿に重ならずに集まることは、機能をまたぐ表
 * {@code ProblemTypeCatalogsTest}（ルートのパッケージ）が確かめる（段4でまとめた）。
 */
class UserAdminProblemTypeCatalogTest {

    @Test
    @DisplayName("USER_NOT_FOUND is collected by the UserAccount catalog, not by this one")
    void userNotFoundIsNotCollectedHere() {
        assertThat(new UserAdminProblemTypeCatalog().problemTypes())
                .extracting(ProblemType::code)
                .doesNotContain("USER_NOT_FOUND")
                .containsExactly(
                        "USER_ADMIN_SELF_OPERATION",
                        "USER_ADMIN_TARGET_SUSPENDED",
                        "USER_ADMIN_NO_CHANGE",
                        "USER_ADMIN_LAST_ADMIN",
                        "USER_ADMIN_BUSY");
        assertThat(new UserAdminProblemTypeCatalog().problemTypes()).doesNotContain(UserProblemTypes.USER_NOT_FOUND);
    }
}
