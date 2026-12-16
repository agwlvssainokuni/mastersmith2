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

import cherry.mastersmith.dsl.domain.DisplayName;
import cherry.mastersmith.dsl.domain.ListFormat;
import cherry.mastersmith.dsl.domain.SortDirection;
import cherry.mastersmith.role.domain.MainPermission;
import java.util.Objects;

/**
 * カラム1つの見せ方と入力の可否（契約 C1、entities.md の ColumnAccess、BR2）。主権限が NONE のカラムは作らない。定義の
 * 応答のカラムの項目（契約 C2 の {@code ColumnDefinition}）の元になる。
 */
public record ColumnAccess(
        String column,
        DisplayName displayName,
        MainPermission main,
        ValueType valueType,
        String dbTypeName,
        boolean primaryKey,
        boolean listVisible,
        Integer listOrder,
        Integer width,
        ListFormat listFormat,
        boolean detailVisible,
        SearchRule search,
        String searchDefault,
        boolean searchCollapsed,
        boolean sortable,
        SortDirection defaultSort,
        boolean editableOnCreate,
        boolean editableOnUpdate,
        boolean masked,
        ColumnValidation validation) {

    /** 必須の値を確かめ、NONE のカラムを作らないことを確かめる。 */
    public ColumnAccess {
        Objects.requireNonNull(column, "column は必須です");
        Objects.requireNonNull(displayName, "displayName は必須です");
        Objects.requireNonNull(main, "main は必須です");
        Objects.requireNonNull(valueType, "valueType は必須です");
        Objects.requireNonNull(dbTypeName, "dbTypeName は必須です");
        if (main == MainPermission.NONE) {
            throw new IllegalArgumentException("NONE のカラムは作りません");
        }
    }

    /** 値を対象DB から読むカラムか（password と BINARY は読まない。BR7.4・BR7.5）。 */
    public boolean readsValue() {
        return !masked && valueType != ValueType.BINARY;
    }
}
