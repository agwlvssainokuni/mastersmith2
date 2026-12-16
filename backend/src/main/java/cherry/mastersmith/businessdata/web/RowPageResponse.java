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

import cherry.mastersmith.businessdata.service.SearchResult;
import java.util.List;

/** 一覧と検索の API の応答（契約 C2 の {@code RowPage}）。 */
public record RowPageResponse(
        DefinitionIdBody definitionId,
        boolean definitionChanged,
        List<RowItemResponse> items,
        long page,
        int size,
        long total) {

    /** 一覧と検索の結果から作る。 */
    static RowPageResponse from(SearchResult.Found found) {
        return new RowPageResponse(
                DefinitionIdBody.from(found.view().definitionId()),
                found.definitionChanged(),
                found.items().stream().map(RowItemResponse::from).toList(),
                found.page(),
                found.size(),
                found.total());
    }
}
