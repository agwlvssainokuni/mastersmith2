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
package cherry.mastersmith.navigation.web;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.auth.service.RefreshTokenRevocationService;
import cherry.mastersmith.auth.testsupport.AuthApiSpringBootTest;
import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.dsl.domain.DslMenuItem;
import cherry.mastersmith.dsl.domain.DslSchema;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.dsl.domain.MenuDepth;
import cherry.mastersmith.dsl.domain.TableRef;
import cherry.mastersmith.dsl.service.ActiveDslModelHolder;
import cherry.mastersmith.navigation.testsupport.NavigationActors;
import cherry.mastersmith.navigation.testsupport.NavigationDslFixture;
import cherry.mastersmith.navigation.testsupport.NavigationModels;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.testsupport.RoleActors;
import cherry.mastersmith.role.testsupport.RoleActors.Actor;
import cherry.mastersmith.role.testsupport.RoleDslFixture;
import cherry.mastersmith.role.testsupport.RoleFixtures;
import cherry.mastersmith.user.service.UserAccountService;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongConsumer;
import java.util.stream.Stream;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * メニューの API（{@code GET /api/me/navigation}）の結合テスト。
 *
 * <p>段4（テストの見直し）で、同じ起動の構成（{@link AuthApiSpringBootTest}）と同じ準備（役割の利用者を作る部品）を持つ4つのクラスを、
 * このクラスの組にまとめた。応答の中身はもとの {@code NavigationApiIT} を組 {@link Menu} に、認可の表はもとの
 * {@code NavigationAuthorizationApiIT} を組 {@link Authorization} に、信頼できない入力はもとの {@code NavigationUntrustedInputIT} を
 * 組 {@link UntrustedInput} に、メニューと置き場の一致はもとの {@code NavigationMenuAccessConsistencyIT} を組
 * {@link MenuAccessConsistency} にした。各組は、確かめの前に自分の DSL を置く（DSL は起動した文脈の中で1つのため）。
 */
@AuthApiSpringBootTest
class NavigationApiIT {

    @LocalServerPort
    int port;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    RefreshTokenRevocationService revocationService;

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    ActiveDslModelHolder holder;

    @Autowired
    JdbcTemplate jdbc;

    private RoleActors roleActors;

    private RoleFixtures fixtures;

    private NavigationActors actors;

    @BeforeEach
    void setUp() {
        roleActors = new RoleActors(userAccountService, revocationService, transactionManager, port);
        fixtures = new RoleFixtures(jdbc);
        actors = new NavigationActors(roleActors, fixtures, port);
    }

    /**
     * メニューの API の結合テスト（BR1.1・BR1.6・BR2.1・BR3.1〜BR3.5・BR5.2〜BR5.4・BR7.3、NFR1.1・NFR1.4・NFR1.9・NFR6.1、AC5.1.1〜AC5.1.6・
     * AC5.1.11・AC5.1.17）。
     *
     * <p>DSL: スキーマ {@code SALES} のテーブル {@code T0}〜{@code T5}。メニューは「まとまり 販売（T0・T1）」「T2（子 T3）」「T4」の順で、
     * {@code T5} はどの項目も指さない。
     */
    @Nested
    class Menu {

        @BeforeEach
        void installSample() {
            NavigationDslFixture.install(
                    holder,
                    List.of(NavigationModels.schema("SALES", "T0", "T1", "T2", "T3", "T4", "T5")),
                    List.of(
                            NavigationModels.group(
                                    "販売",
                                    NavigationModels.tableItem("T0", "SALES", "T0"),
                                    NavigationModels.tableItem("T1", "SALES", "T1")),
                            NavigationModels.tableItem(
                                    "T2", "SALES", "T2", NavigationModels.tableItem("T3", "SALES", "T3")),
                            NavigationModels.tableItem("T4", "SALES", "T4")));
        }

        /** 半分を NONE にしたロール（T0 READ・T1 NONE・T2 NONE・T3 READ・T4 FULL・T5 READ）。 */
        private long halfNoneRole() {
            return actors.role(
                    "SALES",
                    Map.of(
                            "T0", MainPermission.READ,
                            "T1", MainPermission.NONE,
                            "T2", MainPermission.NONE,
                            "T3", MainPermission.READ,
                            "T4", MainPermission.FULL,
                            "T5", MainPermission.READ));
        }

        @SuppressWarnings("unchecked")
        private static List<Map<String, Object>> items(Map<String, Object> node) {
            return (List<Map<String, Object>>) node.get("items");
        }

        private static Map<String, Object> ok(HttpResponse<String> response) {
            assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
            return HttpTestClient.json(response);
        }

        /** 応答の木の移れる項目のテーブルの名前（深さ優先の順）。 */
        private static List<String> navigableTables(Map<String, Object> body) {
            List<String> found = new java.util.ArrayList<>();
            collect(items(body), found);
            return found;
        }

        @SuppressWarnings("unchecked")
        private static void collect(List<Map<String, Object>> nodes, List<String> found) {
            for (Map<String, Object> node : nodes) {
                if (Boolean.TRUE.equals(node.get("navigable"))) {
                    found.add((String) ((Map<String, Object>) node.get("table")).get("tableName"));
                }
                collect((List<Map<String, Object>>) node.get("items"), found);
            }
        }

        private int auditRows() {
            Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM audit_events", Integer.class);
            return count == null ? 0 : count;
        }

        @Test
        @DisplayName("the menu is filtered by the main permission of the work role and keeps ids, labels and icons")
        void filteredTree() {
            Actor member = actors.memberWithWorkRole(halfNoneRole());

            Map<String, Object> body = ok(actors.navigation(member.token()));

            assertThat(body).containsEntry("emptyReason", null);
            List<Map<String, Object>> roots = items(body);
            assertThat(roots).extracting(node -> node.get("id")).containsExactly("0", "1", "2");
            assertThat(roots.getFirst())
                    .containsEntry("navigable", false)
                    .containsEntry("table", null)
                    .containsEntry("icon", "home")
                    .containsEntry("label", Map.of("ja", "販売", "en", "販売-en"));
            assertThat(items(roots.getFirst()))
                    .singleElement()
                    .satisfies(node -> assertThat(node)
                            .containsEntry("id", "0.0")
                            .containsEntry("navigable", true)
                            .containsEntry("icon", "list")
                            .containsEntry("table", Map.of("schemaName", "SALES", "tableName", "T0")));
            assertThat(roots.get(1)).containsEntry("navigable", false).containsEntry("table", null);
            assertThat(items(roots.get(1))).extracting(node -> node.get("id")).containsExactly("1.0");
            assertThat(roots.get(2)).containsEntry("navigable", true);
            assertThat(navigableTables(body)).containsExactly("T0", "T3", "T4");
            assertThat(roots.getFirst().keySet())
                    .containsExactlyInAnyOrder("id", "label", "icon", "table", "navigable", "items", "tableKind");
        }

        @Test
        @DisplayName(
                "tableKind is TABLE or VIEW on navigable items, null on groups, and never on items the role cannot see")
        void tableKindInResponse() {
            NavigationDslFixture.install(
                    holder,
                    List.of(NavigationModels.schemaWithViews(
                            "SALES", java.util.Set.of("V1", "V2"), "T0", "V1", "V2", "T3")),
                    List.of(
                            NavigationModels.group(
                                    "まとまり",
                                    NavigationModels.tableItem("T0", "SALES", "T0"),
                                    NavigationModels.tableItem("V1", "SALES", "V1")),
                            NavigationModels.tableItem(
                                    "V2", "SALES", "V2", NavigationModels.tableItem("T3", "SALES", "T3")),
                            NavigationModels.tableItem("隠す", "SALES", "T3")));
            long role = actors.role(
                    "SALES",
                    Map.of(
                            "T0", MainPermission.READ,
                            "V1", MainPermission.FULL,
                            "V2", MainPermission.READ,
                            "T3", MainPermission.NONE));
            Actor member = actors.memberWithWorkRole(role);

            Map<String, Object> body = ok(actors.navigation(member.token()));

            List<Map<String, Object>> roots = items(body);
            assertThat(roots).extracting(node -> node.get("id")).containsExactly("0", "1");
            assertThat(roots.getFirst()).containsEntry("navigable", false).containsEntry("tableKind", null);
            assertThat(items(roots.getFirst()))
                    .extracting(node -> node.get("tableKind"))
                    .containsExactly("TABLE", "VIEW");
            // ビューで子を持つ移れる項目も種類を持つ
            assertThat(roots.get(1)).containsEntry("navigable", true).containsEntry("tableKind", "VIEW");
            // 見られない項目（T3 は NONE）は応答に出ず、印も付かない
            assertThat(items(roots.get(1))).isEmpty();
            assertThat(body.toString()).doesNotContain("隠す");
        }

        @Test
        @DisplayName("one more tableKind entry adds at most 22 bytes to an item in the response")
        void responseSizeGrowthIsSmall() {
            Actor member = actors.memberWithWorkRole(halfNoneRole());

            String body = actors.navigation(member.token()).body();

            // 項目ごとに ,"tableKind":"TABLE" か ,"tableKind":null のどちらか（最大 22 バイト）が増える
            int nodes = body.split("\"navigable\":", -1).length - 1;
            int added = body.split("\"tableKind\":", -1).length - 1;
            assertThat(added).isEqualTo(nodes);
            assertThat(",\"tableKind\":\"TABLE\"".length()).isLessThanOrEqualTo(22);
        }

        @Test
        @DisplayName("a userId parameter is ignored and the subject's own tree is returned")
        void idorIsPrevented() {
            Actor member = actors.memberWithWorkRole(halfNoneRole());
            Actor other = actors.memberWithWorkRole(actors.role(
                    "SALES", Map.of("T0", MainPermission.FULL, "T1", MainPermission.FULL, "T2", MainPermission.FULL)));

            Map<String, Object> body = ok(actors.get("/api/me/navigation?userId=" + other.userId(), member.token()));

            assertThat(navigableTables(body)).containsExactly("T0", "T3", "T4");
        }

        @Test
        @DisplayName("the removed table access path is not served: 404 for a member and 401 without a token (FR3.3)")
        void tableAccessPathIsGone() {
            Actor member = actors.memberWithWorkRole(halfNoneRole());

            HttpResponse<String> asMember = actors.get("/api/me/table-access?schema=SALES&table=T0", member.token());
            HttpResponse<String> anonymous = actors.get("/api/me/table-access?schema=SALES&table=T0", null);

            assertThat(asMember.statusCode()).as(asMember.body()).isEqualTo(404);
            assertThat(asMember.body()).doesNotContain("T0", "SALES", "テーブル");
            assertThat(anonymous.statusCode()).isEqualTo(401);
            assertThat(ok(actors.navigation(member.token()))).containsKey("items");
        }

        @Test
        @DisplayName(
                "switching the work role, changing the main permission and removing the assignment apply on the next request")
        void changesApplyOnTheNextRequest() {
            long halfNone = halfNoneRole();
            Actor member = actors.memberWithWorkRole(halfNone);
            long allRead = actors.role("SALES", Map.of("T1", MainPermission.READ));
            fixtures.assignUser(allRead, member.userId());
            String token = member.token();
            assertThat(navigableTables(ok(actors.navigation(token)))).containsExactly("T0", "T3", "T4");

            fixtures.selectWorkRole(member.userId(), allRead);
            assertThat(navigableTables(ok(actors.navigation(token)))).containsExactly("T1");

            jdbc.update(
                    "UPDATE permission_settings SET main_permission = 'NONE' WHERE role_id = ? AND table_name = 'T1'",
                    allRead);
            assertThat(ok(actors.navigation(token))).containsEntry("emptyReason", "NOTHING_VISIBLE");

            fixtures.selectWorkRole(member.userId(), halfNone);
            jdbc.update("DELETE FROM user_role_assignments WHERE user_id = ?", member.userId());
            assertThat(ok(actors.navigation(token))).containsEntry("emptyReason", "NOTHING_VISIBLE");
        }

        @Test
        @DisplayName("a tree of exactly five levels is returned without losing any level")
        void fiveLevels() {
            NavigationDslFixture.install(
                    holder,
                    List.of(NavigationModels.schema("SALES", "T0")),
                    List.of(NavigationModels.group(
                            "1",
                            NavigationModels.group(
                                    "2",
                                    NavigationModels.group(
                                            "3",
                                            NavigationModels.group(
                                                    "4", NavigationModels.tableItem("5", "SALES", "T0")))))));
            Actor member = actors.memberWithWorkRole(actors.role("SALES", Map.of("T0", MainPermission.READ)));

            Map<String, Object> node = ok(actors.navigation(member.token()));
            for (int level = 1; level <= 5; level++) {
                assertThat(items(node)).hasSize(1);
                node = items(node).getFirst();
            }

            assertThat(node).containsEntry("id", "0.0.0.0.0").containsEntry("navigable", true);
            assertThat(items(node)).isEmpty();
        }

        @Test
        @DisplayName("no DSL and empty menus are NOT_CONFIGURED, and no work role is NOTHING_VISIBLE")
        void emptyReasons() {
            Actor withoutRole = actors.member();
            assertThat(ok(actors.navigation(withoutRole.token())))
                    .containsEntry("items", List.of())
                    .containsEntry("emptyReason", "NOTHING_VISIBLE");

            NavigationDslFixture.install(holder, List.of(NavigationModels.schema("SALES", "T0")), List.of());
            assertThat(ok(actors.navigation(withoutRole.token()))).containsEntry("emptyReason", "NOT_CONFIGURED");

            NavigationDslFixture.remove(holder);
            assertThat(ok(actors.navigation(withoutRole.token())))
                    .containsEntry("items", List.of())
                    .containsEntry("emptyReason", "NOT_CONFIGURED");
        }

        @Test
        @DisplayName("an administrator without a work role gets no admin menu, and the API adds no audit rows")
        void noAdminMenuAndNoAudit() {
            Actor admin = roleActors.admin();
            Actor member = actors.memberWithWorkRole(halfNoneRole());
            int before = auditRows();

            assertThat(ok(actors.navigation(admin.token())))
                    .containsEntry("items", List.of())
                    .containsEntry("emptyReason", "NOTHING_VISIBLE");
            ok(actors.navigation(member.token()));

            assertThat(auditRows()).isEqualTo(before);
        }
    }

    /**
     * 2本の API の認可の表（BR6.1、NFR1.2、{@code security-design.md} の 1節、{@code team.md} の「権限ごとの API の認可」）。403 を確かめる
     * 主体は、要るテーブルだけ NONE でほかのテーブルは READ の作業ロールを持つ利用者にする。
     */
    @Nested
    class Authorization {

        @BeforeEach
        void installSample() {
            NavigationDslFixture.install(
                    holder,
                    List.of(NavigationModels.schema("SALES", "ORDER", "LINE", "HEAD")),
                    List.of(
                            NavigationModels.tableItem("受注", "SALES", "ORDER"),
                            NavigationModels.tableItem("明細", "SALES", "LINE")));
        }

        /** 主体。 */
        enum Subject {
            ANONYMOUS,
            SUSPENDED,
            READ,
            FULL,
            ONLY_THIS_NONE
        }

        /** 認可の表（メニューの API 1本。削除した置き場の API の行は FR3.3 で外した）。最後の数はメニューに残る項目の数。 */
        static Stream<Arguments> table() {
            return Stream.of(
                    Arguments.of(Subject.ANONYMOUS, 401, "AUTHENTICATION_REQUIRED", 0),
                    Arguments.of(Subject.SUSPENDED, 401, "AUTHENTICATION_REQUIRED", 0),
                    Arguments.of(Subject.READ, 200, null, 2),
                    Arguments.of(Subject.FULL, 200, null, 2),
                    Arguments.of(Subject.ONLY_THIS_NONE, 200, null, 1));
        }

        @ParameterizedTest(name = "menu by {0} gives {1}")
        @MethodSource("table")
        void authorization(Subject subject, int status, String code, int items) {
            MainPermission order = switch (subject) {
                case FULL -> MainPermission.FULL;
                case ONLY_THIS_NONE -> MainPermission.NONE;
                default -> MainPermission.READ;
            };
            long roleId = actors.role(
                    "SALES", Map.of("ORDER", order, "LINE", MainPermission.READ, "HEAD", MainPermission.READ));
            Actor member = actors.memberWithWorkRole(roleId);
            if (subject == Subject.SUSPENDED) {
                roleActors.suspend(member.userId());
            }
            String token = subject == Subject.ANONYMOUS ? null : member.token();

            HttpResponse<String> response = actors.navigation(token);

            assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
            if (code != null) {
                assertThat(HttpTestClient.json(response)).containsEntry("code", code);
            } else {
                assertThat(HttpTestClient.json(response).get("items"))
                        .asInstanceOf(InstanceOfAssertFactories.LIST)
                        .hasSize(items);
            }
        }
    }

    /**
     * 信頼できない入力の結合テスト（BR3.2・BR4.2・BR5.1、NFR1.7、AC5.1.7・AC5.1.13、計画の 13節 Q3: A・Q4: A・D-9）。
     *
     * <p>名前は捨ての試し N1 の 23 種（DSL の検証が拒みうる制御文字を含む）。モデルは {@link NavigationDslFixture} で直に置く。スキーマの
     * 名前にも記号を入れる。
     */
    @Nested
    class UntrustedInput {

        /** 記号を含むスキーマの名前。 */
        static final String SCHEMA = "s/..;%?# x";

        /** 捨ての試し N1 の 23 種の名前。 */
        static final List<String> NAMES = List.of(
                "/",
                "..",
                "../x",
                "?",
                "#",
                "%",
                "%25",
                "a b",
                ";",
                "javascript:alert(1)",
                "https://example.com/x",
                "\\",
                "a&b",
                "a=b",
                "<'\"&>",
                "受注明細",
                "😀",
                "x".repeat(300),
                "a\tb",
                "a\nb",
                "a\rb",
                "a\u0000b",
                "a\u007Fb");

        /** 空白だけの名前（空と見なさない。計画の 13節 Q4: A）。 */
        static final String BLANK = " ";

        /** 表示名に入れる記号。 */
        static final String MARKUP = "<script>alert(1)</script><>&\"'";

        private Actor reader;

        @BeforeEach
        void installSymbols() {
            List<String> tables = new ArrayList<>(NAMES);
            tables.add(BLANK);
            Map<String, DslTable> map = new LinkedHashMap<>();
            for (String name : tables) {
                map.put(name, RoleDslFixture.table(name, "ID"));
            }
            map.put(
                    "LABELED",
                    new DslTable(
                            "LABELED",
                            new cherry.mastersmith.dsl.domain.DisplayName(MARKUP, MARKUP),
                            false,
                            List.of("ID"),
                            List.of(),
                            Map.of("ID", RoleDslFixture.column("ID"))));
            DslSchema schema =
                    new DslSchema(SCHEMA, new cherry.mastersmith.dsl.domain.DisplayName("記号", "Symbols"), map);
            NavigationDslFixture.install(holder, List.of(schema), menus());
            // 名前の列の長さ（256）を超える 300 文字のテーブルにも当たるよう、スキーマの階層の明示の値を継承させる。
            reader = actors.memberWithWorkRole(actors.schemaRole(SCHEMA, MainPermission.READ));
        }

        private static List<DslMenuItem> menus() {
            List<DslMenuItem> menus = new ArrayList<>();
            menus.add(new DslMenuItem(
                    new cherry.mastersmith.dsl.domain.DisplayName(MARKUP, ""),
                    "user",
                    new TableRef(SCHEMA, "LABELED"),
                    List.of()));
            for (String icon : new String[] {"User", "", " user", "user ", "unknown", "<svg>"}) {
                menus.add(new DslMenuItem(
                        new cherry.mastersmith.dsl.domain.DisplayName("i", "i"),
                        icon,
                        new TableRef(SCHEMA, "LABELED"),
                        List.of()));
            }
            menus.add(new DslMenuItem(
                    new cherry.mastersmith.dsl.domain.DisplayName("n", "n"),
                    null,
                    new TableRef(SCHEMA, "LABELED"),
                    List.of()));
            for (String name : NAMES) {
                menus.add(new DslMenuItem(
                        new cherry.mastersmith.dsl.domain.DisplayName(name, name),
                        null,
                        new TableRef(SCHEMA, name),
                        List.of()));
            }
            return menus;
        }

        @Test
        @DisplayName("labels with markup are returned unchanged and icons are checked against the list")
        void labelsAndIcons() {
            Map<String, Object> body = HttpTestClient.json(actors.navigation(reader.token()));
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");

            assertThat(items.getFirst())
                    .containsEntry("label", Map.of("ja", MARKUP, "en", ""))
                    .containsEntry("icon", "user");
            assertThat(items.subList(1, 8)).extracting(item -> item.get("icon")).containsOnly("list");
            assertThat(items.subList(8, items.size()))
                    .extracting(item -> (Object) ((Map<?, ?>) item.get("table")).get("tableName"))
                    .containsExactlyElementsOf(List.<Object>copyOf(NAMES));
        }
    }

    /**
     * メニューと置き場の一致のテスト（NFR1.12、{@code security-design.md} の 5節、計画の 2.2 の R-03 の手当て）。
     *
     * <p>期待はメニューの応答から作らず、テストの用意から書いた期待の表（DSL の全テーブルの期待の主権限）で持つ。確かめることは2つ。
     *
     * <ul>
     *   <li>置き場: DSL の全テーブルについて、期待が READ・FULL なら 200（{@code main} も期待どおり）、NONE なら 403
     *   <li>メニュー: 移れる項目のテーブルの集まりが、「期待が READ・FULL で、メニューの項目が指すテーブル」の集まりと等しい
     * </ul>
     *
     * <p>組1〜3・5・6 の DSL には、どのメニューの項目も指さない READ（以上）のテーブルを1つ以上置く（組6 は NONE のテーブルとは別に置く）。
     * 組4（作業ロールなし）・組7（DSL なし）は作れないため置かない（R-03）。口の値の網羅は role の {@code EffectivePermissionConsistencyIT}
     * が受け持つ。
     */
    @Nested
    class MenuAccessConsistency {

        /** 7つの組。 */
        enum Group {
            WORST,
            SCHEMA_ONLY,
            TABLE_ONLY,
            NO_WORK_ROLE,
            OVERRIDES,
            COLUMN_ONLY,
            NO_DSL
        }

        /**
         * 組の用意。
         *
         * @param schemas DSL のスキーマ（{@code dsl} が false なら、問い合わせに使う名前の出どころだけ）
         * @param menus メニュー
         * @param dsl DSL を置くか
         * @param settings 作業ロールの明示の設定を入れる操作（null は作業ロールなし）
         * @param expected 全テーブルの期待の主権限
         */
        private record Case(
                List<DslSchema> schemas,
                List<DslMenuItem> menus,
                boolean dsl,
                LongConsumer settings,
                Map<TableRef, MainPermission> expected) {}

        @ParameterizedTest(name = "{0}")
        @EnumSource(Group.class)
        @DisplayName("the navigable menu items agree with the expected main permission of each table")
        void menuAndAccessAgree(Group group) {
            Case target = build(group);
            if (target.dsl()) {
                NavigationDslFixture.install(holder, target.schemas(), target.menus());
            } else {
                NavigationDslFixture.remove(holder);
            }
            Actor member;
            if (target.settings() == null) {
                member = actors.member();
            } else {
                long roleId = fixtures.role(RoleFixtures.uniqueName("一致"));
                target.settings().accept(roleId);
                member = actors.memberWithWorkRole(roleId);
            }

            Set<TableRef> pointed = new HashSet<>();
            collectPointed(target.menus(), pointed);
            Set<TableRef> expectedNavigable = new HashSet<>();
            for (TableRef table : pointed) {
                if (target.dsl() && target.expected().getOrDefault(table, MainPermission.NONE) != MainPermission.NONE) {
                    expectedNavigable.add(table);
                }
            }
            HttpResponse<String> menu = actors.navigation(member.token());
            assertThat(menu.statusCode()).isEqualTo(200);
            assertThat(navigable(HttpTestClient.json(menu))).isEqualTo(expectedNavigable);
            if (group != Group.NO_WORK_ROLE && group != Group.NO_DSL) {
                assertThat(target.expected().entrySet())
                        .as("どの項目も指さない READ 以上のテーブルがある（R-03）")
                        .anyMatch(
                                entry -> entry.getValue() != MainPermission.NONE && !pointed.contains(entry.getKey()));
            }
        }

        private static void collectPointed(List<DslMenuItem> items, Set<TableRef> pointed) {
            for (DslMenuItem item : items) {
                if (item.table() != null) {
                    pointed.add(item.table());
                }
                collectPointed(item.items(), pointed);
            }
        }

        @SuppressWarnings("unchecked")
        private static Set<TableRef> navigable(Map<String, Object> body) {
            Set<TableRef> found = new HashSet<>();
            collectNavigable((List<Map<String, Object>>) body.get("items"), found);
            return found;
        }

        @SuppressWarnings("unchecked")
        private static void collectNavigable(List<Map<String, Object>> nodes, Set<TableRef> found) {
            for (Map<String, Object> node : nodes) {
                if (Boolean.TRUE.equals(node.get("navigable"))) {
                    Map<String, Object> table = (Map<String, Object>) node.get("table");
                    found.add(new TableRef((String) table.get("schemaName"), (String) table.get("tableName")));
                }
                collectNavigable((List<Map<String, Object>>) node.get("items"), found);
            }
        }

        private Case build(Group group) {
            return switch (group) {
                case WORST -> worst();
                case SCHEMA_ONLY -> {
                    DslSchema schema = NavigationModels.schema("SALES", "T0", "T1", "T2", "T3");
                    yield new Case(
                            List.of(schema),
                            pointing("SALES", "T0", "T1", "T2"),
                            true,
                            roleId -> fixtures.setting(roleId, PermissionTarget.schema("SALES"), MainPermission.READ),
                            expected(
                                    "SALES",
                                    Map.of(
                                            "T0", MainPermission.READ,
                                            "T1", MainPermission.READ,
                                            "T2", MainPermission.READ,
                                            "T3", MainPermission.READ)));
                }
                case TABLE_ONLY -> {
                    Map<String, MainPermission> mains = Map.of(
                            "T0", MainPermission.READ,
                            "T1", MainPermission.FULL,
                            "T2", MainPermission.NONE,
                            "T3", MainPermission.READ);
                    yield new Case(
                            List.of(NavigationModels.schema("SALES", "T0", "T1", "T2", "T3")),
                            pointing("SALES", "T0", "T1", "T2"),
                            true,
                            roleId -> mains.forEach((table, main) ->
                                    fixtures.setting(roleId, PermissionTarget.table("SALES", table), main)),
                            expected("SALES", mains));
                }
                case NO_WORK_ROLE ->
                    new Case(
                            List.of(NavigationModels.schema("SALES", "T0", "T1")),
                            pointing("SALES", "T0", "T1"),
                            true,
                            null,
                            expected("SALES", Map.of("T0", MainPermission.NONE, "T1", MainPermission.NONE)));
                case OVERRIDES -> overrides();
                case COLUMN_ONLY ->
                    new Case(
                            List.of(NavigationModels.schema("SALES", "T0", "T1")),
                            pointing("SALES", "T0"),
                            true,
                            roleId -> {
                                fixtures.setting(
                                        roleId, PermissionTarget.column("SALES", "T0", "ID"), MainPermission.READ);
                                fixtures.setting(roleId, PermissionTarget.table("SALES", "T1"), MainPermission.READ);
                            },
                            expected("SALES", Map.of("T0", MainPermission.NONE, "T1", MainPermission.READ)));
                case NO_DSL ->
                    new Case(
                            List.of(NavigationModels.schema("SALES", "T0", "T1")),
                            pointing("SALES", "T0", "T1"),
                            false,
                            roleId -> fixtures.setting(roleId, PermissionTarget.schema("SALES"), MainPermission.FULL),
                            expected("SALES", Map.of("T0", MainPermission.NONE, "T1", MainPermission.NONE)));
            };
        }

        private static List<DslMenuItem> pointing(String schema, String... tables) {
            List<DslMenuItem> items = new ArrayList<>();
            for (String table : tables) {
                items.add(NavigationModels.tableItem(table, schema, table));
            }
            return List.of(NavigationModels.group("まとまり", items.toArray(DslMenuItem[]::new)));
        }

        private static Map<TableRef, MainPermission> expected(String schema, Map<String, MainPermission> mains) {
            Map<TableRef, MainPermission> map = new LinkedHashMap<>();
            mains.forEach((table, main) -> map.put(new TableRef(schema, table), main));
            return map;
        }

        /** 組5: 上書きの向き（スキーマ NONE・テーブル READ と、スキーマ FULL・テーブル NONE）。 */
        private Case overrides() {
            List<DslSchema> schemas =
                    List.of(NavigationModels.schema("A", "T0", "T1"), NavigationModels.schema("B", "T0", "T1"));
            List<DslMenuItem> menus = List.of(
                    NavigationModels.tableItem("A.T0", "A", "T0"),
                    NavigationModels.group(
                            "まとまり",
                            NavigationModels.tableItem("A.T1", "A", "T1"),
                            NavigationModels.tableItem("B.T0", "B", "T0")));
            Map<TableRef, MainPermission> expected = new LinkedHashMap<>();
            expected.put(new TableRef("A", "T0"), MainPermission.READ);
            expected.put(new TableRef("A", "T1"), MainPermission.NONE);
            expected.put(new TableRef("B", "T0"), MainPermission.NONE);
            expected.put(new TableRef("B", "T1"), MainPermission.FULL);
            return new Case(
                    schemas,
                    menus,
                    true,
                    roleId -> {
                        fixtures.setting(roleId, PermissionTarget.schema("A"), MainPermission.NONE);
                        fixtures.setting(roleId, PermissionTarget.table("A", "T0"), MainPermission.READ);
                        fixtures.setting(roleId, PermissionTarget.schema("B"), MainPermission.FULL);
                        fixtures.setting(roleId, PermissionTarget.table("B", "T0"), MainPermission.NONE);
                    },
                    expected);
        }

        /**
         * 組1: 悪い側（100 テーブル × 100 カラム、1万カラムに READ と FULL を交互に明示、テーブルの番号が偶数なら NONE・奇数なら READ と FULL を
         * 交互に明示、menus 1,000 項目・深さ 5）。メニューは P000〜P098 を指し、P099（FULL）はどの項目も指さない。
         */
        private Case worst() {
            List<String> tables = new ArrayList<>();
            Map<String, DslTable> map = new LinkedHashMap<>();
            Map<String, MainPermission> tableMains = new LinkedHashMap<>();
            Map<String, Map<String, MainPermission>> columnMains = new LinkedHashMap<>();
            for (int t = 0; t < 100; t++) {
                String table = String.format("P%03d", t);
                tables.add(table);
                String[] columns = new String[100];
                Map<String, MainPermission> perColumn = new LinkedHashMap<>();
                for (int c = 0; c < 100; c++) {
                    columns[c] = String.format("C%03d", c);
                    perColumn.put(columns[c], c % 2 == 0 ? MainPermission.READ : MainPermission.FULL);
                }
                map.put(table, RoleDslFixture.table(table, columns));
                columnMains.put(table, perColumn);
                tableMains.put(
                        table,
                        t % 2 == 0 ? MainPermission.NONE : t % 4 == 1 ? MainPermission.READ : MainPermission.FULL);
            }
            DslSchema schema = RoleDslFixture.schema("SALES", map.values().toArray(DslTable[]::new));
            List<DslMenuItem> menus = NavigationDslFixture.worstMenus("SALES", tables.subList(0, 99));
            assertThat(count(menus)).as("menus の項目の数").isEqualTo(1_000);
            assertThat(MenuDepth.depth(menus)).as("menus の深さ").isEqualTo(5);
            return new Case(
                    List.of(schema),
                    menus,
                    true,
                    roleId -> {
                        NavigationDslFixture.insertTableSettings(jdbc, roleId, "SALES", tableMains);
                        NavigationDslFixture.insertColumnSettings(jdbc, roleId, "SALES", columnMains);
                    },
                    expected("SALES", tableMains));
        }

        private static int count(List<DslMenuItem> items) {
            int total = 0;
            for (DslMenuItem item : items) {
                total += 1 + count(item.items());
            }
            return total;
        }
    }
}
