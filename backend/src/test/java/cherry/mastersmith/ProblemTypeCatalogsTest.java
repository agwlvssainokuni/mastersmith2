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

import cherry.mastersmith.access.domain.AccessProblemTypes;
import cherry.mastersmith.access.service.AccessProblemTypeCatalog;
import cherry.mastersmith.auth.domain.AuthProblemTypes;
import cherry.mastersmith.auth.service.AuthProblemTypeCatalog;
import cherry.mastersmith.businessdata.domain.BusinessDataProblemTypes;
import cherry.mastersmith.businessdata.service.BusinessDataProblemTypeCatalog;
import cherry.mastersmith.common.error.domain.CommonProblemTypes;
import cherry.mastersmith.common.error.domain.LocalizedText;
import cherry.mastersmith.common.error.domain.ProblemType;
import cherry.mastersmith.common.error.domain.ProblemTypeCatalog;
import cherry.mastersmith.common.error.service.CommonProblemTypeCatalog;
import cherry.mastersmith.common.error.service.ProblemTypeRegistry;
import cherry.mastersmith.dslmanage.service.DslProblemTypeCatalog;
import cherry.mastersmith.group.domain.GroupProblemTypes;
import cherry.mastersmith.group.service.GroupProblemTypeCatalog;
import cherry.mastersmith.invitation.service.InvitationProblemTypeCatalog;
import cherry.mastersmith.role.domain.RoleProblemTypes;
import cherry.mastersmith.role.service.RoleProblemTypeCatalog;
import cherry.mastersmith.user.domain.UserProblemTypes;
import cherry.mastersmith.user.service.UserProblemTypeCatalog;
import cherry.mastersmith.useradmin.domain.UserAdminProblemTypes;
import cherry.mastersmith.useradmin.service.UserAdminProblemTypeCatalog;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * 機能ごとの問題の種類（{@code XxxProblemTypes}）と起動時の一覧（{@code XxxProblemTypeCatalog}）の、機能をまたいで同じ形の確かめ
 * （BR5.16、各機能の問題の種類の決まり）。
 *
 * <p>段4（テストの見直し）で、access・auth・businessdata・group・role・user・useradmin の各機能の {@code XxxProblemTypesTest}・
 * {@code XxxProblemTypeCatalogTest} が同じ形で持っていた3つの確かめ（日英の文言・一覧が定義をそのまま返すこと・登録簿にほかの一覧と
 * 重ならずに集まること）を、機能ごとの一覧を引数の組にした表にまとめた。code と状態コードの組・拒否の理由との対応・その機能だけの
 * 文言の決まりは、各機能のテストに残す。同じ一覧を2回登録したときの重複の拒否は、{@code ProblemTypeDuplicateStartupIT}（起動の失敗）が受け持つ（3巡目で
 * {@code ProblemTypeRegistryTest} の同じ確かめを消した）。
 */
class ProblemTypeCatalogsTest {

    /** アプリの起動時に集まるのと同じ、すべての問題の種類の一覧（共通の一覧と、問題の種類を持つすべての機能の一覧）。 */
    private static final List<ProblemTypeCatalog> ALL_CATALOGS = List.of(
            new CommonProblemTypeCatalog(),
            new AccessProblemTypeCatalog(),
            new AuthProblemTypeCatalog(),
            new BusinessDataProblemTypeCatalog(),
            new DslProblemTypeCatalog(),
            new GroupProblemTypeCatalog(),
            new InvitationProblemTypeCatalog(),
            new RoleProblemTypeCatalog(),
            new UserProblemTypeCatalog(),
            new UserAdminProblemTypeCatalog());

    /**
     * 機能ごとの組。
     *
     * @param name 機能の名前（表の行の名前）
     * @param catalog 起動時の一覧
     * @param definitions 機能の定義（{@code XxxProblemTypes.all()}）
     * @param withoutResolution 解決の手順（resolution）を持たない種類
     */
    record Feature(
            String name,
            ProblemTypeCatalog catalog,
            List<ProblemType> definitions,
            Set<ProblemType> withoutResolution) {

        @Override
        public String toString() {
            return name;
        }
    }

    static Stream<Feature> features() {
        return Stream.of(
                new Feature("access", new AccessProblemTypeCatalog(), AccessProblemTypes.all(), Set.of()),
                new Feature("auth", new AuthProblemTypeCatalog(), AuthProblemTypes.all(), Set.of()),
                new Feature(
                        "businessdata",
                        new BusinessDataProblemTypeCatalog(),
                        BusinessDataProblemTypes.all(),
                        Set.of(BusinessDataProblemTypes.BUSINESS_ROW_OPERATION_NOT_ALLOWED)),
                new Feature("group", new GroupProblemTypeCatalog(), GroupProblemTypes.all(), Set.of()),
                new Feature("role", new RoleProblemTypeCatalog(), RoleProblemTypes.all(), Set.of()),
                new Feature("user", new UserProblemTypeCatalog(), UserProblemTypes.all(), Set.of()),
                new Feature("useradmin", new UserAdminProblemTypeCatalog(), UserAdminProblemTypes.all(), Set.of()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("features")
    @DisplayName("the catalog returns the definitions of its feature as they are, in the same order")
    void catalogReturnsTheDefinitions(Feature feature) {
        assertThat(feature.catalog().problemTypes()).containsExactlyElementsOf(feature.definitions());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("features")
    @DisplayName("every text is in Japanese and English without placeholders, and only listed types lack a resolution")
    void textsInBothLanguages(Feature feature) {
        assertThat(feature.definitions()).isNotEmpty();
        for (ProblemType type : feature.definitions()) {
            if (feature.withoutResolution().contains(type)) {
                assertThat(type.resolution()).as(type.code()).isNull();
            } else {
                assertThat(type.resolution()).as(type.code()).isNotNull();
            }
            Stream.of(type.title(), type.description(), type.resolution())
                    .filter(Objects::nonNull)
                    .flatMap((LocalizedText text) -> Stream.of(text.ja(), text.en()))
                    .forEach(text -> assertThat(text)
                            .as(type.code())
                            .isNotBlank()
                            .doesNotContain("{")
                            .doesNotContain("%s")
                            .doesNotContain("@"));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("features")
    @DisplayName(
            "the registry collects the catalog with every other catalog and finds each type by its code and its slug")
    void registryCollectsItWithEveryOtherCatalog(Feature feature) {
        // 重なる code・slug があれば、ここで IllegalStateException になる（共通の一覧・ほかの機能の一覧と重ならないことの確かめ）。
        ProblemTypeRegistry registry = new ProblemTypeRegistry(ALL_CATALOGS);

        assertThat(registry.all()).containsAll(CommonProblemTypes.all()).containsSubsequence(feature.definitions());
        for (ProblemType type : feature.definitions()) {
            String slug = type.code().toLowerCase(Locale.ROOT).replace('_', '-');
            assertThat(registry.findByCode(type.code())).as(type.code()).containsSame(type);
            assertThat(registry.findBySlug(slug)).as(slug).containsSame(type);
        }
    }
}
