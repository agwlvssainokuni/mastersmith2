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
package cherry.mastersmith.role.testsupport;

import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * 名前の値の型（ロールの {@code RoleName}・グループの {@code GroupName}）を、共通の確かめ（{@link AbstractEntityNameTest}・
 * {@link AbstractEntityNamePropertyTest}）から扱うための口。
 *
 * <p>2巡目 段3（テストの見直し）で、2つの型の単体テストと性質ベースのテストが、型の名前と説明文のほかは同じ確かめを写していたため、
 * 確かめを共通の抽象テストに寄せ、型ごとのテストはこの口を渡すだけにした。本体の2つの型は別のまま（同じ決まりを別々に持つ）で、テスト
 * だけで同じ確かめを両方の型に流す。
 *
 * @param parse 名前を検証する（{@code XxxName.parse}）
 * @param validType 正しい結果の型
 * @param invalidType 誤りの結果の型
 * @param nameOf 正しい結果から名前を取り出す
 * @param reasonOf 誤りの結果から理由を取り出す
 * @param validOf 名前から正しい結果を作る
 * @param value 名前の値
 * @param key 名前の鍵
 * @param sameAs 今の名前と文字どおり同じか
 * @param maxCodePoints 名前の長さの上限（コードポイントの数）
 * @param blank 空の理由
 * @param tooLong 長すぎる理由
 * @param controlCharacter 制御文字を含む理由
 * @param <N> 名前の値の型
 * @param <V> 検証の結果の型
 * @param <R> 誤りの理由の型
 */
public record EntityNameType<N, V, R>(
        Function<String, V> parse,
        Class<?> validType,
        Class<?> invalidType,
        Function<V, N> nameOf,
        Function<V, R> reasonOf,
        Function<N, V> validOf,
        Function<N, String> value,
        Function<N, String> key,
        BiPredicate<N, String> sameAs,
        int maxCodePoints,
        R blank,
        R tooLong,
        R controlCharacter) {}
