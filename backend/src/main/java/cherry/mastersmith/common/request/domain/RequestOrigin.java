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
package cherry.mastersmith.common.request.domain;

import java.util.Objects;

/**
 * 要求の送り手の情報（監査の出来事に載せる。{@code nfr-design/security-design.md} 2節）。パスワードの変更・利用者の管理・招待と登録の
 * 完了・グループ・ロールの出来事が使う。
 *
 * <p>取り方は既存の認証の送り手の情報と同じ（接続元IP、User-Agent を 512 文字で切る、トレースID）。{@code user} は {@code auth} に
 * 依存しないため、同じ形の値を {@code user} の中に持っていた。2巡目 段2 で、要求の文脈の読み取りを {@code common} の1つにまとめた
 * ときに、ここ（{@code common} は {@code user} に依存できない）へ移した。domain・service・web のどの層からも使えるよう、web の外に置く。
 *
 * @param sourceIp 接続元IP
 * @param userAgent User-Agent（512 文字で切る。無ければ null）
 * @param traceId トレースID（無ければ null）
 */
public record RequestOrigin(String sourceIp, String userAgent, String traceId) {

    /** User-Agent の長さの上限（既存の認証の送り手の情報と同じ）。 */
    public static final int MAX_USER_AGENT_LENGTH = 512;

    /** 接続元IPが有ることを確かめ、User-Agent を上限の長さで切る。 */
    public RequestOrigin {
        Objects.requireNonNull(sourceIp, "sourceIp");
        if (userAgent != null && userAgent.length() > MAX_USER_AGENT_LENGTH) {
            userAgent = userAgent.substring(0, MAX_USER_AGENT_LENGTH);
        }
    }
}
