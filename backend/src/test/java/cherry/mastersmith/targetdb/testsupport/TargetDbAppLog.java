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
package cherry.mastersmith.targetdb.testsupport;

import cherry.mastersmith.common.testsupport.JsonLogRecords;
import java.util.Map;
import org.springframework.boot.test.system.CapturedOutput;

/**
 * 対象DB のコンテナを使う結合テストで、捕まえた出力からアプリのログだけを取り出す補助。段4（テストの見直し）で、読み取りの口の
 * 結合テスト（{@code AbstractTargetSchemaReaderIT}）と DSL の管理の対象DB の結合テスト（{@code DslTargetDbIT}）にあった同じ写しを
 * ここに寄せた。
 */
public final class TargetDbAppLog {

    private TargetDbAppLog() {}

    /**
     * アプリのログ（1行1件の JSON）だけを取り出す。テストの道具（Testcontainers・Docker の部品）のログは、コンテナの接続先を出すため
     * 除く。
     *
     * @param output 捕まえた出力
     * @return アプリのログ（1件ごとに1行）
     */
    public static String of(CapturedOutput output) {
        StringBuilder log = new StringBuilder();
        for (Map<String, Object> record : JsonLogRecords.parse(output.getAll())) {
            String logger = String.valueOf(record.get("logger"));
            if (logger.startsWith("tc.")
                    || logger.startsWith("org.testcontainers")
                    || logger.startsWith("com.github.dockerjava")) {
                continue;
            }
            log.append(record).append('\n');
        }
        return log.toString();
    }
}
