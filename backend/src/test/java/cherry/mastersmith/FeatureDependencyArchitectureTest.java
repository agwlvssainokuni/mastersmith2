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

import static com.tngtech.archunit.lang.conditions.ArchConditions.onlyHaveDependenciesWhere;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.ArchClasses;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.PackageMatchers;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * 機能の間の依存の向きを、送り元のパッケージごとに依存してよい先を並べた1つの表で確かめる構造の検査。
 *
 * <p>表の1行は、送り元のパッケージと、そこから依存してよいアプリのクラス（{@code cherry.mastersmith..}）を持つ。パッケージの形は
 * {@code cherry.mastersmith.} からの相対で、ArchUnit の書き方（{@code ..} は下位のパッケージを含む。{@code ..} の無い形はその
 * パッケージだけ）に従う。
 *
 * <ul>
 *   <li>{@code uses}: 依存してよく、今も依存している先。実際の依存があることも確かめる（表が広すぎて規則が空振りしないため）。
 *       使わなくなったら {@code alsoAllows} へ移すか消す。
 *   <li>{@code alsoAllows}: 依存してよいが、今は依存していない先。使っていることは確かめない。
 *   <li>{@code except}: 行の全体で禁じる先（どの機能の web・repository の層など）。自分のパッケージ・{@code uses}・
 *       {@code alsoAllows} より先に当てる。
 * </ul>
 *
 * <p>送り元のクラスは、自分の行のパッケージ・{@code uses}・{@code alsoAllows} の外のアプリのクラスに依存しない。Java・Spring
 * などのアプリの外の部品への依存は、この表では見ない（見る決まりは機能ごとの境界テストにある）。
 *
 * <p>被依存の向き（「X に依存してよいのは Y だけ」）は、X を Y の行にだけ書くことで受け持つ。そのため、アプリのすべてのクラスが、
 * 機能の行（{@code cherry.mastersmith} の直下のパッケージごとの行と、直下そのものの行）のちょうど1つに入ることを確かめる。新しく
 * 機能を作るときは、行を足して依存してよい先を書く。下位のパッケージの行（{@code common.persistence}・{@code dslmanage.generate}）
 * は、機能の行に重ねて当てる（そのクラスはどちらの行にも違反しない）。
 *
 * <p>行に先を足す・{@code except} を減らすことは境界テストを緩める変更のため、コード生成の計画に明記して依頼者の承認を得る（team.md
 * の Code Style）。
 */
class FeatureDependencyArchitectureTest {

    private static final String APP = "cherry.mastersmith";

    private static final PackageMatchers APPLICATION = PackageMatchers.of(APP + "..");

    private static final String ENTITY = "jakarta.persistence.Entity";

    private static final JavaClasses CLASSES = ArchClasses.production();

    /** アプリの直下のパッケージ（起動のクラス {@code MastersmithApplication}）。 */
    private static final Allowed ROOT =
            Allowed.matching("(root)", javaClass -> javaClass.getPackageName().equals(APP));

    /**
     * group が role に出す口（{@code GroupMembershipQuery}・{@code GroupDeletionGuard}）とその型。role は {@code group.service}
     * のうちこれだけを使い、group の業務処理（{@code GroupAdminService} など）を使わない。
     */
    private static final Set<String> GROUP_PORTS_FOR_ROLE = Set.of(
            APP + ".group.service.GroupMembershipQuery",
            APP + ".group.service.GroupDeletionGuard",
            APP + ".group.service.DeletionDecision",
            APP + ".group.service.DeletionDecision$Allowed",
            APP + ".group.service.DeletionDecision$Blocked",
            APP + ".group.service.GroupRowLock",
            APP + ".group.service.GroupRowLock$Locked",
            APP + ".group.service.GroupRowLock$Busy",
            APP + ".group.service.GroupSummary");

    private static final Allowed GROUP_PORTS = Allowed.matching(
            "group.service の role に出す口とその型", javaClass -> GROUP_PORTS_FOR_ROLE.contains(javaClass.getName()));

    /** invitation の出来事（名前が {@code Event} で終わる型）と、その理由の値 {@code LinkRejection}。audit はこれだけを使う。 */
    private static final Allowed INVITATION_EVENTS = Allowed.matching(
            "invitation.domain の出来事（…Event）と LinkRejection",
            javaClass -> javaClass.getPackageName().equals(APP + ".invitation.domain")
                    && (javaClass.getSimpleName().endsWith("Event")
                            || javaClass.getSimpleName().equals("LinkRejection")));

    /** 管理の権限が無いときの問題の種類（{@code ACCESS_DENIED}）。useradmin は web だけが、access のうちこれだけを使う。 */
    private static final Allowed ACCESS_PROBLEM_TYPES = Allowed.matching(
                    "access.domain.AccessProblemTypes",
                    javaClass -> javaClass.getName().equals(APP + ".access.domain.AccessProblemTypes"))
            .onlyFrom("useradmin.web..");

    /** 機能の間の依存の表。 */
    private static final List<Row> TABLE = List.of(
            // 起動のクラス。被依存を限っていない先だけに依存してよい。
            applicationRoot()
                    .alsoAllows(
                            "audit.domain..",
                            "audit.service..",
                            "auth..",
                            "common..",
                            "config..",
                            "dsl.domain..",
                            "dsl.service..",
                            "dslmanage..",
                            "mail.domain..",
                            "mail.service..",
                            "targetdb.domain..",
                            "targetdb.service.."),
            // access に依存してよいのは audit と useradmin だけ（ほかの行に access を書かない）。
            row("access..")
                    .uses("auth.domain..", "auth.web..", "common..", "config..")
                    .alsoAllows(ROOT),
            // appearance は common の外のほかの機能（config を含む）と依存し合わない（どの行にも appearance を書かない）。
            row("appearance..").uses("common.."),
            // audit は各機能の出来事を受けて記録する。businessdata・role・useradmin は domain だけ（出来事と監査の理由の値）、
            // invitation は出来事と LinkRejection だけを使う。audit.repository を使うのは audit だけ（ほかの行に書かない）。
            row("audit..")
                    .uses(
                            "access..",
                            "auth..",
                            "businessdata.domain..",
                            "dslmanage..",
                            "group..",
                            "role.domain..",
                            "user..",
                            "useradmin.domain..")
                    .uses(INVITATION_EVENTS)
                    .alsoAllows(ROOT)
                    .alsoAllows(
                            "common..",
                            "config..",
                            "dsl.domain..",
                            "dsl.service..",
                            "mail.domain..",
                            "mail.service..",
                            "targetdb.domain..",
                            "targetdb.service.."),
            // auth は user を user.service の公開の操作だけで使い、user.domain はエンティティ（User）を除く値の型だけを使う（秘密の
            // 値の型 Password は user.service の操作の引数として使う）。user.repository と audit に依存しない。
            row("auth..")
                    .uses("common..", "user.service..")
                    .uses(Allowed.packages("user.domain..").withoutEntities())
                    .alsoAllows(ROOT)
                    .alsoAllows(
                            "config..",
                            "dsl.domain..",
                            "dsl.service..",
                            "dslmanage..",
                            "mail.domain..",
                            "mail.service..",
                            "targetdb.domain..",
                            "targetdb.service..",
                            "user.web.."),
            // businessdata は targetdb・role・dsl の service と domain と common だけを使う。businessdata.repository は
            // targetdb.service（対象DB の接続を貸す口）を使わない。businessdata に依存してよいのは audit（domain だけ）だけ。
            row("businessdata..")
                    .uses("common..", "dsl.domain..", "role.domain..", "role.service..", "targetdb.domain..")
                    .uses(Allowed.packages("targetdb.service..").exceptFrom("businessdata.repository.."))
                    .alsoAllows("dsl.service.."),
            // common は user・dsl・dslmanage に依存しない（共通の要求の大きさの上限も DSL の管理を知らない）。今は機能に依存しない。
            row("common..")
                    .alsoAllows(ROOT)
                    .alsoAllows(
                            "audit.domain..",
                            "audit.service..",
                            "auth..",
                            "config..",
                            "mail.domain..",
                            "mail.service..",
                            "targetdb.domain..",
                            "targetdb.service.."),
            // 共通の「あれば更新・無ければ挿入」の手順は、どの機能にも config にも依存しない（呼ぶ側の機能が common に依存する向き
            // だけ）。
            row("common.persistence..").alsoAllows(ROOT).alsoAllows("common.."),
            // config は dsl と dslmanage を知らない。
            row("config..")
                    .uses("common..")
                    .alsoAllows(ROOT)
                    .alsoAllows(
                            "audit.domain..",
                            "audit.service..",
                            "auth..",
                            "mail.domain..",
                            "mail.service..",
                            "targetdb.domain..",
                            "targetdb.service.."),
            // dsl は API を持たず、対象DB・DSL の管理・どの機能の web と repository の層も知らない。dsl.parse・dsl.validate を
            // 使うのは dsl だけ（ほかの行に書かない）。
            row("dsl..")
                    .except("..web..", "..repository..")
                    .alsoAllows(ROOT)
                    .alsoAllows(
                            "audit.domain..",
                            "audit.service..",
                            "auth..",
                            "common..",
                            "config..",
                            "mail.domain..",
                            "mail.service.."),
            // dslmanage は targetdb と dsl については service・domain だけを使う（targetdb の config・repository、dsl の
            // parse・validate を使わない）。
            row("dslmanage..")
                    .uses(
                            "auth..",
                            "common..",
                            "dsl.domain..",
                            "dsl.service..",
                            "targetdb.domain..",
                            "targetdb.service..",
                            "user..")
                    .alsoAllows(ROOT)
                    .alsoAllows("audit.domain..", "audit.service..", "config..", "mail.domain..", "mail.service.."),
            // DSL の生成は targetdb と dsl の service・domain のパッケージだけを使う（その下位のパッケージと dslmanage の
            // ほかの部分を含まない）。
            row("dslmanage.generate..").uses("dsl.domain", "dsl.service", "targetdb.domain", "targetdb.service"),
            // group は role・audit・useradmin に依存しない。group に依存してよいのは role と audit だけ。
            row("group..")
                    .uses("common..", "user..")
                    .alsoAllows(ROOT)
                    .alsoAllows(
                            "auth..",
                            "config..",
                            "dsl.domain..",
                            "dsl.service..",
                            "dslmanage..",
                            "mail.domain..",
                            "mail.service..",
                            "targetdb.domain..",
                            "targetdb.service.."),
            // 内部DB の起動の部品は、アプリのほかのパッケージに依存せず、依存もされない（Spring が自動で組み立てる）。
            row("internaldb.."),
            // invitation は user を user.service と user.domain の値の型（エンティティを除く）だけで使い、mail を service・domain
            // だけで使う。auth・audit・dsl・dslmanage・targetdb・access・appearance に依存しない。invitation に依存してよいのは
            // audit（出来事と LinkRejection だけ）だけ。
            row("invitation..")
                    .uses("common..", "mail.domain..", "mail.service..")
                    .uses(
                            Allowed.packages("user.domain..").withoutEntities(),
                            Allowed.packages("user.service..").withoutEntities())
                    .alsoAllows(ROOT)
                    .alsoAllows("config.."),
            // mail はほかの機能・config・どの機能の web と repository の層にも依存しない（common は使ってよい）。mail の外から
            // 使ってよいのは service と domain だけ（config・template・transport をほかの行に書かない）。
            row("mail..").except("..web..", "..repository..").alsoAllows(ROOT).alsoAllows("common.."),
            // navigation は dsl と role の service・domain、auth.domain、common だけを使う。access に依存しない（ACCESS_DENIED
            // は共通の問題の種類の一覧から code で引く）。主体の型（auth.domain の AuthenticatedUser）は web だけが読み、service・
            // domain には利用者 ID にして渡す。どの機能も navigation に依存しない。
            row("navigation..")
                    .uses("common..", "dsl.domain..", "dsl.service..", "role.domain..", "role.service..")
                    .uses(Allowed.packages("auth.domain..").onlyFrom("navigation.web..")),
            // role は group・user・dsl の service と domain、common だけを使い、group.service はその口だけを使う。role に依存して
            // よいのは audit（role.domain だけ）・navigation と businessdata（role.service と role.domain だけ）。
            row("role..")
                    .uses(
                            "common..",
                            "dsl.domain..",
                            "dsl.service..",
                            "group.domain..",
                            "user.domain..",
                            "user.service..")
                    .uses(GROUP_PORTS),
            // targetdb は API を持たず、DSL・DSL の管理・どの機能の web の層も知らない。targetdb.config・targetdb.repository を
            // 使うのは targetdb だけ（ほかの行に書かない）。
            row("targetdb..")
                    .except("..web..")
                    .alsoAllows(ROOT)
                    .alsoAllows(
                            "audit.domain..",
                            "audit.service..",
                            "auth..",
                            "common..",
                            "config..",
                            "mail.domain..",
                            "mail.service.."),
            // user がアプリの中で依存してよいのは common だけ。user に依存してよいのは audit・auth・dslmanage・group・
            // invitation・role・useradmin だけ。
            row("user..").uses("common..").alsoAllows(ROOT),
            // useradmin は user と auth を service と domain だけで使う。access は web が AccessProblemTypes だけを使う。
            // useradmin に依存してよいのは audit（useradmin.domain だけ）だけ。
            row("useradmin..")
                    .uses("auth.domain..", "auth.service..", "common..", "user.domain..", "user.service..")
                    .uses(ACCESS_PROBLEM_TYPES)
                    .alsoAllows(ROOT)
                    .alsoAllows("config.."));

    static Stream<Row> rows() {
        return TABLE.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rows")
    @DisplayName("each row depends on no application class outside the table")
    void dependsOnlyOnWhatTheTableAllows(Row row) {
        classes()
                .that(DescribedPredicate.describe("are in the row " + row, row::covers))
                .should(onlyHaveDependenciesWhere(DescribedPredicate.describe(
                        "the target is outside the application or allowed by the row " + row,
                        (Dependency dependency) ->
                                row.permits(dependency.getOriginClass(), dependency.getTargetClass()))))
                .check(CLASSES);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rows")
    @DisplayName("each row actually depends on every target the table lists as used")
    void usesEveryTargetListedAsUsed(Row row) {
        List<Dependency> dependencies = CLASSES.stream()
                .filter(row::covers)
                .flatMap(javaClass -> javaClass.getDirectDependenciesFromSelf().stream())
                .filter(row::isJudged)
                .toList();

        List<String> unused = row.uses.stream()
                .filter(entry -> dependencies.stream()
                        .noneMatch(
                                dependency -> entry.permits(dependency.getOriginClass(), dependency.getTargetClass())))
                .map(Allowed::toString)
                .toList();

        assertThat(unused)
                .as("「使う」とした先のうち、実際の依存が無いもの（使わなくなったら alsoAllows へ移すか消す）")
                .isEmpty();
    }

    @Test
    @DisplayName("every application class belongs to exactly one feature row, and every row has classes")
    void tableCoversTheApplication() {
        List<Row> featureRows = TABLE.stream().filter(Row::isFeatureRow).toList();

        List<String> notInExactlyOneRow = CLASSES.stream()
                .filter(javaClass -> featureRows.stream()
                                .filter(row -> row.covers(javaClass))
                                .count()
                        != 1)
                .map(JavaClass::getName)
                .toList();
        List<String> emptyRows = TABLE.stream()
                .filter(row -> CLASSES.stream().noneMatch(row::covers))
                .map(Row::toString)
                .toList();

        assertThat(notInExactlyOneRow).as("機能の行のちょうど1つに入らないクラス（新しい機能なら行を足す）").isEmpty();
        assertThat(emptyRows).as("クラスが1つも無い行").isEmpty();
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "role, cherry.mastersmith.group.service.GroupAdminService",
        "navigation, cherry.mastersmith.access.domain.AccessProblemTypes",
        "auth, cherry.mastersmith.user.domain.User",
        "invitation, cherry.mastersmith.user.domain.User",
        "audit, cherry.mastersmith.invitation.domain.Invitation"
    })
    @DisplayName("the table rejects dependencies on existing classes that a row excludes in part")
    void tableRejectsKnownExamples(String rowName, String targetName) {
        Row row = TABLE.stream()
                .filter(each -> each.toString().equals(rowName))
                .findFirst()
                .orElseThrow();
        JavaClass target = CLASSES.get(targetName);

        assertThat(CLASSES.stream().filter(row::covers))
                .as("行のどのクラスからも依存できない")
                .isNotEmpty()
                .noneMatch(origin -> row.permits(origin, target));
    }

    private static String absolute(String relativePattern) {
        return relativePattern.startsWith("..") ? APP + relativePattern : APP + "." + relativePattern;
    }

    private static PackageMatchers matchers(List<String> relativePatterns) {
        return PackageMatchers.of(relativePatterns.stream()
                .map(FeatureDependencyArchitectureTest::absolute)
                .toList());
    }

    private static Row row(String relativePattern) {
        String name = relativePattern.endsWith("..")
                ? relativePattern.substring(0, relativePattern.length() - 2)
                : relativePattern;
        return new Row(name, PackageMatchers.of(absolute(relativePattern)), List.of(), List.of(), List.of());
    }

    private static Row applicationRoot() {
        return new Row("(root)", PackageMatchers.of(APP), List.of(), List.of(), List.of());
    }

    /** 依存してよい先の1項目（対象のクラスと、この項目で依存してよい送り元）。 */
    private record Allowed(String description, Predicate<JavaClass> target, Predicate<JavaClass> origin) {

        /** パッケージの形で決める項目。 */
        static Allowed packages(String relativePattern) {
            PackageMatchers target = matchers(List.of(relativePattern));
            return new Allowed(relativePattern, javaClass -> target.test(javaClass.getPackageName()), origin -> true);
        }

        /** クラスの条件で決める項目。 */
        static Allowed matching(String description, Predicate<JavaClass> target) {
            return new Allowed(description, target, origin -> true);
        }

        /** JPA のエンティティを除く。 */
        Allowed withoutEntities() {
            return new Allowed(
                    description + "（エンティティを除く）", target.and(javaClass -> !javaClass.isAnnotatedWith(ENTITY)), origin);
        }

        /** この項目で依存してよい送り元を、行の中の下位のパッケージに限る。 */
        Allowed onlyFrom(String... relativePatterns) {
            PackageMatchers from = matchers(Arrays.asList(relativePatterns));
            return new Allowed(
                    description + "（" + String.join("・", relativePatterns) + " からだけ）",
                    target,
                    origin.and(javaClass -> from.test(javaClass.getPackageName())));
        }

        /** この項目で依存してよい送り元から、行の中の下位のパッケージを除く。 */
        Allowed exceptFrom(String... relativePatterns) {
            PackageMatchers from = matchers(Arrays.asList(relativePatterns));
            return new Allowed(
                    description + "（" + String.join("・", relativePatterns) + " からは除く）",
                    target,
                    origin.and(javaClass -> !from.test(javaClass.getPackageName())));
        }

        boolean permits(JavaClass originClass, JavaClass targetClass) {
            return origin.test(originClass) && target.test(targetClass);
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /** 表の1行（送り元のパッケージと、依存してよい先）。 */
    private static final class Row {

        private final String name;

        private final PackageMatchers from;

        private final List<Allowed> uses;

        private final List<Allowed> alsoAllows;

        private final List<String> except;

        private final PackageMatchers exceptMatchers;

        Row(String name, PackageMatchers from, List<Allowed> uses, List<Allowed> alsoAllows, List<String> except) {
            this.name = name;
            this.from = from;
            this.uses = List.copyOf(uses);
            this.alsoAllows = List.copyOf(alsoAllows);
            this.except = List.copyOf(except);
            this.exceptMatchers = matchers(except);
        }

        Row uses(String... relativePatterns) {
            return uses(Arrays.stream(relativePatterns).map(Allowed::packages).toArray(Allowed[]::new));
        }

        Row uses(Allowed... entries) {
            return new Row(name, from, append(uses, entries), alsoAllows, except);
        }

        Row alsoAllows(String... relativePatterns) {
            return alsoAllows(
                    Arrays.stream(relativePatterns).map(Allowed::packages).toArray(Allowed[]::new));
        }

        Row alsoAllows(Allowed... entries) {
            return new Row(name, from, uses, append(alsoAllows, entries), except);
        }

        Row except(String... relativePatterns) {
            List<String> patterns = new ArrayList<>(except);
            patterns.addAll(Arrays.asList(relativePatterns));
            return new Row(name, from, uses, alsoAllows, patterns);
        }

        /** 直下のパッケージごとの行（と直下そのものの行）か。下位のパッケージの行は機能の行に重ねて当てる。 */
        boolean isFeatureRow() {
            return !name.contains(".");
        }

        boolean covers(JavaClass javaClass) {
            return from.test(javaClass.getPackageName());
        }

        /** この行が依存を許すか（アプリの外の先は、この表では見ないため許す）。 */
        boolean permits(JavaClass originClass, JavaClass targetClass) {
            String targetPackage = targetClass.getPackageName();
            if (!APPLICATION.test(targetPackage)) {
                return true;
            }
            if (exceptMatchers.test(targetPackage)) {
                return false;
            }
            if (from.test(targetPackage)) {
                return true;
            }
            return Stream.concat(uses.stream(), alsoAllows.stream())
                    .anyMatch(entry -> entry.permits(originClass, targetClass));
        }

        /** 表が見る依存か（アプリの中で、自分のパッケージと行で禁じる先の外）。 */
        boolean isJudged(Dependency dependency) {
            String targetPackage = dependency.getTargetClass().getPackageName();
            return APPLICATION.test(targetPackage) && !exceptMatchers.test(targetPackage) && !from.test(targetPackage);
        }

        private static List<Allowed> append(List<Allowed> current, Allowed... entries) {
            List<Allowed> result = new ArrayList<>(current);
            result.addAll(Arrays.asList(entries));
            return result;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
