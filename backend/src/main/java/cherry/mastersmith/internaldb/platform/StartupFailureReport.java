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
package cherry.mastersmith.internaldb.platform;

import java.util.List;

/** 起動時の失敗の報告（ENT-005）。接続先・利用者名・パスワード・ホスト・ポート・例外の文を持たない。 */
public record StartupFailureReport(
        StartupFailureKind failureKind,
        List<String> exceptionTypes,
        String sqlState,
        Integer migrationVersion,
        String settingName,
        List<String> supportedKinds) {}
