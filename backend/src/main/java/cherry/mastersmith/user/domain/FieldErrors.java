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
package cherry.mastersmith.user.domain;

import cherry.mastersmith.common.error.domain.BusinessException;
import cherry.mastersmith.common.error.domain.CommonProblemTypes;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 入力の誤りを、項目ごとの誤り（{@code fieldErrors}）を載せた業務エラー（400 {@code VALIDATION_FAILED}）にする。項目の名前と
 * 理由だけを載せ、入れた値を載せない（{@code security-design.md} 6節、NFR2.3）。自分の設定・招待・利用者の管理・グループと
 * ロールの管理の画面入出力の層が使う。
 */
public final class FieldErrors {

    /** 項目ごとの誤りを載せる追加の項目の名前。 */
    public static final String FIELD_ERRORS = "fieldErrors";

    private FieldErrors() {}

    /**
     * 入力の誤りの業務エラーを作る。
     *
     * @param errors 項目ごとの誤り（並びのまま載せる）
     * @return 業務エラー（400 {@code VALIDATION_FAILED}）
     */
    public static BusinessException validationFailed(List<FieldError> errors) {
        List<Map<String, String>> fieldErrors = errors.stream()
                .map(error -> {
                    Map<String, String> item = new LinkedHashMap<>();
                    item.put("field", error.field());
                    item.put("reason", error.reason().name());
                    return item;
                })
                .toList();
        return new BusinessException(CommonProblemTypes.VALIDATION_FAILED, null, Map.of(FIELD_ERRORS, fieldErrors));
    }

    /**
     * 1つの項目の誤りの業務エラーを作る。
     *
     * @param field 項目の名前
     * @param reason 理由
     * @return 業務エラー（400 {@code VALIDATION_FAILED}）
     */
    public static BusinessException validationFailed(String field, FieldErrorReason reason) {
        return validationFailed(List.of(new FieldError(field, reason)));
    }
}
