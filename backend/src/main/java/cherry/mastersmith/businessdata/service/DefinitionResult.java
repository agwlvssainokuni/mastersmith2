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
package cherry.mastersmith.businessdata.service;

import cherry.mastersmith.businessdata.domain.DefinitionPurpose;
import cherry.mastersmith.businessdata.domain.ReferenceField;
import cherry.mastersmith.businessdata.domain.TableAccessView;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** 定義の API の結果（functional-spec.md の 3.1節）。 */
public sealed interface DefinitionResult permits DefinitionResult.Found, ReadRejected {

    /** 定義を返す。 */
    record Found(
            TableAccessView view,
            boolean definitionChanged,
            DefinitionPurpose purpose,
            Map<String, ReferenceField> references)
            implements DefinitionResult {

        /** 判定の材料と用途が必須であることを確かめ、対応表を順を保ったまま変更できないものにする。 */
        public Found {
            Objects.requireNonNull(view, "view は必須です");
            Objects.requireNonNull(purpose, "purpose は必須です");
            references = Collections.unmodifiableMap(new LinkedHashMap<>(references));
        }

        /** 用途が VIEW の定義を作る（参照の項目を作らない）。 */
        public Found(TableAccessView view, boolean definitionChanged) {
            this(view, definitionChanged, DefinitionPurpose.VIEW, Map.of());
        }
    }
}
