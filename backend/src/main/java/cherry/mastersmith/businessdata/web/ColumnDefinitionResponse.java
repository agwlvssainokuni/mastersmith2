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
package cherry.mastersmith.businessdata.web;

import cherry.mastersmith.businessdata.domain.ColumnAccess;
import cherry.mastersmith.businessdata.domain.ColumnValidation;
import cherry.mastersmith.businessdata.domain.DefinitionPurpose;
import cherry.mastersmith.businessdata.domain.ReferenceField;
import cherry.mastersmith.businessdata.domain.ValueType;
import cherry.mastersmith.dsl.domain.DisplayName;
import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.dsl.domain.ListFormat;
import cherry.mastersmith.dsl.domain.OptionSourceKind;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Optional;

/**
 * 定義の応答のカラムの項目（契約 C2 の {@code ColumnDefinition}、BR2.8）。U1 の読み取りの項目に、U2（Intent 261016-business-data-views の
 * B4、BR14.1・BR14.2）が検証の材料（{@code formPart} から {@code hasPattern} まで）を、すべてのカラムで省かずに足す。{@code required}・
 * {@code nullable} は必ず値を持ち、型に当たらない項目は {@code null} で出す（機能設計の承認の場の U2 R-07・U3 R-09 の決定）。値はサーバーの
 * 検証と同じ材料（{@link ColumnAccess#validation()}）から写すだけで、別に計算しない。
 */
public record ColumnDefinitionResponse(
        String column,
        DisplayName displayName,
        ValueType valueType,
        ListFormat listFormat,
        Integer width,
        boolean editableOnCreate,
        boolean editableOnUpdate,
        boolean masked,
        @JsonInclude(JsonInclude.Include.ALWAYS) String formPart,
        boolean required,
        boolean nullable,
        @JsonInclude(JsonInclude.Include.ALWAYS) Integer minLength,
        @JsonInclude(JsonInclude.Include.ALWAYS) Integer maxLength,
        @JsonInclude(JsonInclude.Include.ALWAYS) Integer precision,
        @JsonInclude(JsonInclude.Include.ALWAYS) Integer scale,
        @JsonInclude(JsonInclude.Include.ALWAYS) String min,
        @JsonInclude(JsonInclude.Include.ALWAYS) String max,
        List<OptionResponse> choices,
        boolean hasPattern,
        @JsonInclude(JsonInclude.Include.ALWAYS) ReferenceFieldResponse reference) {

    /** カラムの見せ方から作る（用途が VIEW の形。{@code reference} は {@code null}）。 */
    static ColumnDefinitionResponse from(ColumnAccess column) {
        return from(column, DefinitionPurpose.VIEW, null);
    }

    /** カラムの見せ方と参照の項目から作る。検証の材料が無いカラムは、真偽の項目を偽、ほかを {@code null}・空にする。 */
    static ColumnDefinitionResponse from(ColumnAccess column, DefinitionPurpose purpose, ReferenceField reference) {
        Optional<ColumnValidation> v = Optional.ofNullable(column.validation());
        return new ColumnDefinitionResponse(
                column.column(),
                column.displayName(),
                column.valueType(),
                column.listFormat(),
                column.width(),
                column.editableOnCreate(),
                column.editableOnUpdate(),
                column.masked(),
                v.map(validation -> formPart(validation, purpose, reference)).orElse(null),
                v.map(ColumnValidation::required).orElse(false),
                v.map(ColumnValidation::nullable).orElse(false),
                v.map(ColumnValidation::minLength).orElse(null),
                v.map(ColumnValidation::maxLength).orElse(null),
                v.map(ColumnValidation::precision).orElse(null),
                v.map(ColumnValidation::scale).orElse(null),
                v.map(ColumnValidation::min).orElse(null),
                v.map(ColumnValidation::max).orElse(null),
                v.map(validation -> validation.choices().stream()
                                .map(OptionResponse::from)
                                .toList())
                        .orElse(List.of()),
                v.map(ColumnValidation::hasPattern).orElse(false),
                reference == null ? null : ReferenceFieldResponse.from(reference));
    }

    /**
     * 作成・更新の定義では、LOOKUP の参照のカラムの formPart を DSL の値の lookup で返す（DSL の検証で lookup の部品と LOOKUP の
     * 出どころは対になる）。VIEW では今のまま text。
     */
    private static String formPart(ColumnValidation validation, DefinitionPurpose purpose, ReferenceField reference) {
        if (purpose.readsReferences() && reference != null && reference.kind() == OptionSourceKind.LOOKUP) {
            return FormPart.LOOKUP.dslName();
        }
        return validation.formPart().dslName();
    }
}
