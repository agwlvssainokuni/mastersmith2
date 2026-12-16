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
package cherry.mastersmith.dsl.service;

/**
 * 上限つきの安全な YAML の読み込みの口（{@link SafeYamlReader}）に呼ぶ側が渡す上限（U2 の機能設計の BR6.1、entities.md の
 * SafeYamlLimits）。作るときに範囲を確かめ、外れたら呼ぶ側の誤りとして例外にする。
 */
public record SafeYamlLimits(int maxBytes, int maxDepth, int maxAliases, int maxExpandedNodes, int maxLineLength) {

    /** 上限の値の範囲を確かめる。 */
    public SafeYamlLimits {
        if (maxBytes < 1) {
            throw new IllegalArgumentException("maxBytes は 1 以上です");
        }
        if (maxDepth < 1) {
            throw new IllegalArgumentException("maxDepth は 1 以上です");
        }
        if (maxAliases < 0) {
            throw new IllegalArgumentException("maxAliases は 0 以上です");
        }
        if (maxExpandedNodes < 1) {
            throw new IllegalArgumentException("maxExpandedNodes は 1 以上です");
        }
        if (maxLineLength < 1) {
            throw new IllegalArgumentException("maxLineLength は 1 以上です");
        }
    }
}
