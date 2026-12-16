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
package cherry.mastersmith.internaldb.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.internaldb.testsupport.InternalDbPostgresIT;
import cherry.mastersmith.internaldb.testsupport.PgApp;
import cherry.mastersmith.internaldb.testsupport.PgSharedApp;
import cherry.mastersmith.internaldb.testsupport.PortableFixture;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * 一意の判定の大文字と小文字の扱い（BR2.2）。期待は、H2 と PostgreSQL の両方で実測した表（{@code code-summary.md} の Step 2 の 3）:
 * 大文字と小文字だけが違うロール・グループの名前は、後の作成が 409 の重なり。メールアドレスは小文字にそろえて照らす（ログインは大文字の
 * メールアドレスでも 200）。同じ名前の2回目と、大文字にした登録済みのメールアドレスの招待の 409 は {@link PgViolationClassificationIT}
 * が確かめる。
 *
 * <p>2巡目 段1で、クラスごとのアプリから JVM で共有のアプリ（{@link PgSharedApp}）
 * に替えた（作る名前は実行ごとの乱数の接尾辞、利用者は乱数のメールアドレスで、ほかのクラスの行と重ならない）。
 */
@InternalDbPostgresIT
class PgCaseSensitivityIT {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static PgApp app;

    private static PortableFixture fixture;

    @BeforeAll
    static void start() {
        app = PgSharedApp.get();
        fixture = new PortableFixture(app);
    }

    private static String suffix() {
        byte[] bytes = new byte[6];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    /** 先に作る名前と、後に作る名前（大文字と小文字だけが違う）。 */
    private static String[][] pairs(String h) {
        return new String[][] {
            {"Alpha-" + h, "alpha-" + h},
            {"BETA-" + h, "beta-" + h},
            {"gamma-" + h, "GAMMA-" + h}
        };
    }

    /** 段4で、作る先と code だけが違った役割（もとの roleNames）とグループ（もとの groupNames）の2本をまとめた。 */
    @ParameterizedTest(name = "{0}")
    @CsvSource({"/api/admin/roles, ROLE_NAME_DUPLICATE", "/api/admin/groups, GROUP_NAME_DUPLICATE"})
    @DisplayName("role and group names that differ only in case are 409 duplicates for the second one")
    void namesDifferingOnlyInCase(String path, String code) {
        for (String[] pair : pairs(suffix())) {
            HttpResponse<String> first = fixture.adminCall("POST", path, PortableFixture.json(Map.of("name", pair[0])));
            HttpResponse<String> second =
                    fixture.adminCall("POST", path, PortableFixture.json(Map.of("name", pair[1])));

            assertThat(first.statusCode()).isEqualTo(201);
            PortableFixture.assertProblem(second, 409, code);
        }
    }

    @Test
    @DisplayName("an upper case email logs in with 200")
    void emailAddresses() {
        PortableFixture.Account member = fixture.createUser(false);
        String upper = member.email().toUpperCase(Locale.ROOT);

        HttpResponse<String> login = fixture.loginResponse(upper, member.password());

        assertThat(login.statusCode()).isEqualTo(200);
    }
}
