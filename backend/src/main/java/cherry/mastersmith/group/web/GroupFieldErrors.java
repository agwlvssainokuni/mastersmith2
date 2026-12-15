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
package cherry.mastersmith.group.web;

import cherry.mastersmith.common.error.domain.BusinessException;
import cherry.mastersmith.group.domain.GroupNameValidation;
import cherry.mastersmith.user.domain.FieldErrorReason;
import cherry.mastersmith.user.domain.FieldErrors;

/**
 * グループの管理の入力の誤りの応答（400 {@code VALIDATION_FAILED} と {@code fieldErrors}。組み立ては
 * {@link FieldErrors}。BR1.1〜BR1.3・BR2.2）。項目の名前と理由だけを載せ、入れた値を載せない。
 */
final class GroupFieldErrors {

    /** 名前の項目。 */
    static final String NAME = "name";

    /** 利用者 ID の項目。 */
    static final String USER_ID = "userId";

    private GroupFieldErrors() {}

    /**
     * 名前の誤りの業務エラーを作る。理由は既存の入力の誤りの理由に写す（空 → {@code REQUIRED}、長すぎ → {@code TOO_LONG}、使えない
     * 文字 → {@code INVALID_CHARACTER}）。
     *
     * @param reason 名前の誤りの理由
     * @return 業務エラー
     */
    static BusinessException name(GroupNameValidation.Reason reason) {
        FieldErrorReason fieldReason = switch (reason) {
            case INVALID_BLANK -> FieldErrorReason.REQUIRED;
            case INVALID_TOO_LONG -> FieldErrorReason.TOO_LONG;
            case INVALID_CONTROL_CHARACTER -> FieldErrorReason.INVALID_CHARACTER;
        };
        return FieldErrors.validationFailed(NAME, fieldReason);
    }

    /**
     * 項目が無いときの業務エラーを作る。
     *
     * @param field 項目の名前
     * @return 業務エラー
     */
    static BusinessException required(String field) {
        return FieldErrors.validationFailed(field, FieldErrorReason.REQUIRED);
    }
}
