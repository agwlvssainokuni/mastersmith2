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
package cherry.mastersmith.user.service;

/**
 * 利用者の要約（UserAccount の外へ渡す形。パスワードのハッシュを含まない。ADR-001、BR5.5）。
 *
 * <p>氏名と表示の設定は文字列で持つ（{@code auth} は {@code user.domain} のエンティティに依存しないため。値は小文字の文字列）。
 */
public record UserSummary(
        long userId,
        String email,
        boolean admin,
        String displayName,
        String language,
        String theme,
        String fontSize,
        boolean suspended) {}
