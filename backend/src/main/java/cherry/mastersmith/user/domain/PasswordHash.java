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

import java.util.Objects;

/**
 * 保存されたパスワードのハッシュ（bcrypt の形式）を包む型。
 *
 * <p>ハッシュを {@code String} のまま問い合わせの引数に使わない（NFR2.2、BR7.4）。{@code user} パッケージの外へ出さない（ADR-001）。
 *
 * @param value ハッシュの文字列
 */
public record PasswordHash(String value) {

    /** 値が null でないことを確かめる。 */
    public PasswordHash {
        Objects.requireNonNull(value, "value");
    }
}
