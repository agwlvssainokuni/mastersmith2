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

import cherry.mastersmith.targetdb.domain.SqlDiagnosis;
import java.util.Objects;

/**
 * 書き込みの SQL の失敗（Intent 261016-business-data-views の U2、logical-components.md の L7・L10）。理由・段・SQLState・業者のエラーの
 * 番号・例外のクラスの名前だけを持ち、例外のメッセージと原因を持たない（例外の文には入力の値が入るため。BR12.2）。
 *
 * @param reason 理由
 * @param stage 段
 * @param diagnosis 手がかり（SQLState・業者のエラーの番号・例外のクラスの名前。例外のクラスの名前は必須）
 */
public record RowWriteFailure(RowWriteFailureReason reason, RowWriteStage stage, SqlDiagnosis diagnosis) {

    /** 必須の値を確かめる。 */
    public RowWriteFailure {
        Objects.requireNonNull(reason, "reason は必須です");
        Objects.requireNonNull(stage, "stage は必須です");
        Objects.requireNonNull(diagnosis, "diagnosis は必須です");
        Objects.requireNonNull(diagnosis.exceptionClass(), "exceptionClass は必須です");
    }
}
