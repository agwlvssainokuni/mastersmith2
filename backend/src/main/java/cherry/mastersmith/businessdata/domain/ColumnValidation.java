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
package cherry.mastersmith.businessdata.domain;

import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.dsl.domain.OptionItem;
import java.util.List;
import java.util.Objects;

/**
 * 入力の検証の材料（契約 C2 の {@code ColumnDefinition} の検証の項目、entities.md の ColumnValidation、BR2.8）。持ち主は U2（Intent
 * 261016-business-data-views の B4、BR14.1・BR14.2）で、すべてのカラムで {@link ColumnWriteRules} から写して入れる
 * （{@link #from}）。{@code nullable} の持ち主も U2 で、DB の値を入れる。
 */
public record ColumnValidation(
        FormPart formPart,
        boolean required,
        boolean nullable,
        Integer minLength,
        Integer maxLength,
        Integer precision,
        Integer scale,
        String min,
        String max,
        List<OptionItem> choices,
        boolean hasPattern) {

    /** フォーム部品が必須で、選択肢の一覧を変更できないものにする。 */
    public ColumnValidation {
        Objects.requireNonNull(formPart, "formPart は必須です");
        choices = List.copyOf(choices == null ? List.of() : choices);
    }

    /**
     * サーバーの検証と同じ材料から写す（BR14.2。別に計算しない）。作成でも更新でも書けないカラムは、フォーム部品と {@code nullable}
     * のほかを既定（{@code null}・偽・空）にし、{@code required} は偽にする（機能設計の承認の場の U2 R-07・U3 R-09 の決定）。
     */
    public static ColumnValidation from(ColumnWriteRules rules, boolean writable) {
        if (!writable) {
            return new ColumnValidation(
                    rules.formPart(), false, rules.nullable(), null, null, null, null, null, null, List.of(), false);
        }
        return new ColumnValidation(
                rules.formPart(),
                rules.required(),
                rules.nullable(),
                rules.minLength(),
                rules.maxLength(),
                rules.precision(),
                rules.scale(),
                rules.min(),
                rules.max(),
                rules.choices(),
                rules.pattern() != null);
    }
}
