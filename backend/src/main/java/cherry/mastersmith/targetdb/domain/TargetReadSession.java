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
package cherry.mastersmith.targetdb.domain;

import java.sql.Connection;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 業務データの読み取りの口（{@code TargetReadAccess}）が貸している間だけ使える、対象DB の接続と DB の種類の組（Intent
 * 261016-business-data-views の U1、BR8.1・BR10.1、entities.md の TargetReadSession）。
 *
 * <p>貸し出しの処理が戻ったら使えない。保存しない・戻り値にしない・口の外へ持ち出さない。接続を閉じるのは貸した口だけで、文を
 * 作るのは {@code businessdata.repository} の {@code RowSqlExecutor} だけ。
 */
public record TargetReadSession(
        DatabaseProduct product, Connection connection, int queryTimeoutSeconds, AtomicBoolean brokenMark) {

    /** 印が立っていない状態で作る。 */
    public TargetReadSession(DatabaseProduct product, Connection connection, int queryTimeoutSeconds) {
        this(product, connection, queryTimeoutSeconds, new AtomicBoolean());
    }

    /** 必須の値と、上限の秒が 1 以上であることを確かめる。 */
    public TargetReadSession {
        Objects.requireNonNull(product, "product は必須です");
        Objects.requireNonNull(connection, "connection は必須です");
        Objects.requireNonNull(brokenMark, "brokenMark は必須です");
        if (queryTimeoutSeconds < 1) {
            throw new IllegalArgumentException("queryTimeoutSeconds は 1 以上です");
        }
    }

    /** 時間切れ・断絶の後に、この接続を壊れたとみなす印を立てる（貸した口が返すときにプールから捨てる）。 */
    public void markBroken() {
        brokenMark.set(true);
    }

    /** 壊れたとみなす印が立っているかを返す。 */
    public boolean isBroken() {
        return brokenMark.get();
    }
}
