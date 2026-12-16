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
package cherry.mastersmith.role.repository;

import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.PermissionValues;
import java.util.Objects;

/** 設定の1行の射影（エンティティにしない。表に保存した空の文字列のまま持つ）。 */
public record PermissionSettingRow(
        String schemaName, String tableName, String columnName, MainPermission main, Boolean create, Boolean delete) {

    /** 名前が null でないことを確かめる。 */
    public PermissionSettingRow {
        Objects.requireNonNull(schemaName, "schemaName");
        Objects.requireNonNull(tableName, "tableName");
        Objects.requireNonNull(columnName, "columnName");
    }

    /** 対象を返す。 */
    public PermissionTarget target() {
        return PermissionTarget.fromStored(schemaName, tableName, columnName);
    }

    /** 値の組を返す。 */
    public PermissionValues values() {
        return new PermissionValues(main, create, delete);
    }
}
