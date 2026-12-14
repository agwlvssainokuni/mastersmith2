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
package cherry.mastersmith.common.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

/**
 * エラー応答（RFC 9457 Problem Details に、画面が分岐に使う {@code code} を足した形）を確かめるテストの補助。もとは多くの API の
 * 結合テストのクラスに同じ形で写していたもの。
 */
public final class ProblemAssertions {

    private ProblemAssertions() {}

    /**
     * 応答の状態コードと、本文の {@code code} を確かめる。状態コードが違うときは、本文を失敗の説明に出す。
     *
     * @param response 応答
     * @param status 期待する状態コード
     * @param code 期待する {@code code}
     */
    public static void assertCode(HttpResponse<String> response, int status, String code) {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
        assertThat(HttpTestClient.json(response)).containsEntry("code", code);
    }
}
