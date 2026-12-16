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

import cherry.mastersmith.businessdata.domain.RawCondition;
import cherry.mastersmith.businessdata.domain.RawSort;
import cherry.mastersmith.businessdata.domain.SearchInput;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 一覧と検索の API の本文（{@code POST /api/tables/rows/search}、契約 C2 の {@code SearchRequest}）。ページの番号と件数は、整数でない値も
 * 見分けられるよう数のまま受ける。
 */
public record SearchRequest(
        String schema,
        String table,
        DefinitionIdBody definitionId,
        List<SearchConditionRequest> conditions,
        SortKeyBody sort,
        BigDecimal page,
        BigDecimal size) {

    /** 確かめる前の本文にする。 */
    SearchInput toInput() {
        List<RawCondition> raw = new ArrayList<>();
        if (conditions != null) {
            for (SearchConditionRequest condition : conditions) {
                raw.add(condition == null ? null : condition.toRaw());
            }
        }
        return new SearchInput(
                Collections.unmodifiableList(raw),
                sort == null ? null : new RawSort(sort.column(), sort.direction()),
                page,
                size);
    }
}
