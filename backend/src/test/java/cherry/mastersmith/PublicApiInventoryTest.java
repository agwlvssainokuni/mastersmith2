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
package cherry.mastersmith;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.PublicApiInventory;
import cherry.mastersmith.common.testsupport.PublicApiInventory.Diff;
import cherry.mastersmith.common.testsupport.PublicApiInventory.PublicApiEntry;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

/**
 * 検査の検査: PUBLIC の口の一覧の比べ（{@link PublicApiInventory}）が増減を本当に落とすことの確かめ（security-design 4.4.1、
 * 要件 NFR1.6 の境界）。Spring を起動しない。
 *
 * <p>2巡目 段3（テストの見直し）で、一覧の件数の定数を写して比べる確かめ（{@code holdsNineEntries}）と、道の変数の名前の変更・
 * {@code /error} の方法の足し引きで増えた行と減った行が出る確かめ（{@code renamedPathVariableIsReported}・
 * {@code addedErrorMethodIsReported}・{@code removedErrorMethodIsReported}）を消した。後の3本が見ていたのは、record と
 * {@link Set} の等しさ（Java の振る舞い）だけで、比べの2つの枝（増えた行・減った行）は {@link #addedEndpointIsReported()}・
 * {@link #removedEndpointIsReported()} が確かめる。
 */
class PublicApiInventoryTest {

    private static final PublicApiEntry PROBLEM = PublicApiEntry.of("/api/problems/{slug}", "GET");

    @Test
    @DisplayName("an unchanged set of PUBLIC endpoints shows no difference")
    void unchangedShowsNoDifference() {
        Diff diff = PublicApiInventory.diff(PublicApiInventory.EXPECTED, Set.copyOf(PublicApiInventory.EXPECTED));

        assertThat(diff.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("a PUBLIC endpoint missing from the inventory shows up as added")
    void addedEndpointIsReported() {
        PublicApiEntry extra = PublicApiEntry.of("/api/sample", "POST");
        Set<PublicApiEntry> actual = new HashSet<>(PublicApiInventory.EXPECTED);
        actual.add(extra);

        Diff diff = PublicApiInventory.diff(PublicApiInventory.EXPECTED, actual);

        assertThat(diff.added()).containsExactly(extra);
        assertThat(diff.removed()).isEmpty();
    }

    @Test
    @DisplayName("an inventory row whose endpoint is no longer PUBLIC shows up as removed")
    void removedEndpointIsReported() {
        PublicApiEntry appearance = PublicApiEntry.of("/api/appearance", "GET");
        Set<PublicApiEntry> actual = new HashSet<>(PublicApiInventory.EXPECTED);
        actual.remove(appearance);

        Diff diff = PublicApiInventory.diff(PublicApiInventory.EXPECTED, actual);

        assertThat(diff.added()).isEmpty();
        assertThat(diff.removed()).containsExactly(appearance);
    }

    @Test
    @DisplayName("entryOf keeps only the declared methods and the variable names of the path pattern")
    void entryOfKeepsDeclaredMethodsAndVariableNames() {
        RequestMappingInfo info = RequestMappingInfo.paths("/api/problems/{slug}")
                .methods(RequestMethod.GET)
                .build();

        assertThat(PublicApiInventory.entryOf(info)).isEqualTo(PROBLEM);
    }

    @Test
    @DisplayName("entryOf treats a mapping without declared methods as an empty method set, not as every method")
    void entryOfWithoutMethods() {
        RequestMappingInfo info = RequestMappingInfo.paths("/api/sample").build();

        PublicApiEntry entry = PublicApiInventory.entryOf(info);

        assertThat(entry.methods()).isEmpty();
        assertThat(entry.patterns()).containsExactly("/api/sample");
        assertThat(entry).isNotEqualTo(PublicApiEntry.of("/api/sample", "GET", "POST", "PUT", "PATCH", "DELETE"));
    }
}
