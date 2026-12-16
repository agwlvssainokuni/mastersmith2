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

import cherry.mastersmith.user.domain.DisplayTimeZoneInput;

/**
 * プリファレンスの保存の入力（検証する前の値。どれも null でもよい）。
 *
 * @param displayName 氏名（前後の空白を除く前の値）
 * @param language 言語
 * @param theme テーマ
 * @param fontSize 文字の大きさ
 * @param displayTimeZone 表示のタイムゾーン（3 状態。検証の前の値）
 */
public record PreferencesCommand(
        String displayName, String language, String theme, String fontSize, DisplayTimeZoneInput displayTimeZone) {}
