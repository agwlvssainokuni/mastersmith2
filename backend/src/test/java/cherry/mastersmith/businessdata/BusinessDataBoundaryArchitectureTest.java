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
package cherry.mastersmith.businessdata;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cherry.mastersmith.common.testsupport.ArchClasses;
import cherry.mastersmith.common.testsupport.StatementCallFixture;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 業務データ（businessdata）の中の構造の検査（使ってよいアプリの外の部品、JDBC の文を作る・流すクラス、トランザクション）。
 *
 * <p>businessdata がアプリの中で使ってよい先（targetdb・role・dsl の service と domain、common）と、businessdata.repository が
 * targetdb.service（対象DB の接続を貸す口）を使わないこと、businessdata に依存してよいのは audit（domain だけ）だけであることは、
 * 機能の間の依存の表（{@code FeatureDependencyArchitectureTest}）が受け持つ。
 *
 * <p>{@link #onlyRowSqlExecutorCreatesStatements()} は、businessdata の中で文を作る・流すメソッドの一覧を確かめる。RowSqlExecutor の外の
 * クラスが文を作る・流すことは、許す一覧の外のすべてのクラスを元にする {@link #statementsOnlyInTheAllowedOwners()} が禁じる
 * （businessdata で一覧にあるのは {@code RowSqlExecutor} だけ）。
 */
class BusinessDataBoundaryArchitectureTest {

    private static final String BUSINESSDATA = "cherry.mastersmith.businessdata..";

    private static final JavaClasses CLASSES = ArchClasses.production();

    /** 文を作る JDBC の口の名前（ストアドの呼び出しの {@code prepareCall} を含む）。 */
    private static final Set<String> STATEMENT_FACTORIES = Set.of("prepareStatement", "createStatement", "prepareCall");

    /** 文を実行する JDBC の口の名前（{@code Statement} と {@code PreparedStatement}・{@code CallableStatement} のもの）。 */
    private static final Set<String> STATEMENT_EXECUTIONS = Set.of(
            "execute", "executeQuery", "executeUpdate", "executeBatch", "executeLargeUpdate", "executeLargeBatch");

    private static final DescribedPredicate<JavaCall<?>> STATEMENT_CALL = DescribedPredicate.describe(
            "a statement factory of java.sql.Connection or an execution of java.sql.Statement",
            call -> (STATEMENT_FACTORIES.contains(call.getName())
                            && call.getTargetOwner().isAssignableTo(Connection.class))
                    || (STATEMENT_EXECUTIONS.contains(call.getName())
                            && call.getTargetOwner().isAssignableTo(Statement.class)));

    /**
     * アプリのどこで JDBC の文を作る・実行するかを、クラスの名前で許す一覧（R-06。{@code businessdata} の外を含む）。業務データの SQL は
     * {@code RowSqlExecutor} だけ。ほかは、対象DB のスキーマの読み取りの決まった SQL（{@code targetdb.repository}）と、内部DB の
     * 死活の確かめ（{@code common.health}）。この一覧に足すときは、理由を添えて計画で承認を得る（足すだけで通る規則ではなく、足すこと
     * 自体を見える変更にするための一覧）。
     */
    private static final Set<String> ALLOWED_STATEMENT_OWNERS = Set.of(
            "cherry.mastersmith.businessdata.repository.RowSqlExecutor",
            "cherry.mastersmith.targetdb.repository.MysqlSchemaQueries",
            "cherry.mastersmith.targetdb.repository.PostgresSchemaQueries",
            "cherry.mastersmith.targetdb.repository.SchemaRows",
            "cherry.mastersmith.common.health.TimeBoundedDbHealthIndicator",
            // 内部DB の「あれば更新・無ければ挿入」の手順（H2 と PostgreSQL の両方に通す書き込み。u2-portable-sql）
            "cherry.mastersmith.common.persistence.KeyedUpsertExecutor",
            // 利用者の設定の保存（JDBC の生成キーで 1 文のまま返す。u2-portable-sql）
            "cherry.mastersmith.user.repository.UserRepositoryImpl");

    /** 一覧の外のクラスが JDBC の文を作る・実行することを禁じる規則。 */
    private static ArchRule noStatementsOutsideTheAllowedOwners() {
        return noClasses()
                .that(DescribedPredicate.describe(
                        "is not one of the allowed statement owners",
                        (JavaClass javaClass) -> !ALLOWED_STATEMENT_OWNERS.contains(javaClass.getName())))
                .should()
                .callMethodWhere(STATEMENT_CALL);
    }

    @Test
    @DisplayName(
            "outside the application, businessdata depends only on java, javax, jakarta, Spring, SLF4J and the Jackson"
                    + " annotations")
    void dependsOnlyOnAllowedLibraries() {
        classes()
                .that()
                .resideInAPackage(BUSINESSDATA)
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "cherry.mastersmith..",
                        "java..",
                        "javax..",
                        "jakarta..",
                        "org.springframework..",
                        "org.slf4j..",
                        "com.fasterxml.jackson.annotation..")
                .check(CLASSES);
    }

    @Test
    @DisplayName("only RowSqlExecutor creates statements from a JDBC connection in businessdata")
    void onlyRowSqlExecutorCreatesStatements() {
        List<String> callers = CLASSES.stream()
                .filter(javaClass -> javaClass.getPackageName().startsWith("cherry.mastersmith.businessdata"))
                .flatMap(javaClass -> javaClass.getMethodCallsFromSelf().stream())
                .filter(STATEMENT_CALL)
                .map(call -> call.getOriginOwner().getSimpleName() + "#"
                        + call.getOrigin().getName())
                .distinct()
                .toList();
        assertThat(callers)
                .as("規則が呼び出しを見分けている（RowSqlExecutor の読み取りの search・detail と、U2 の書き込みの5つのメソッドが実際に文を" + "作っている。U2 の計画の A2）")
                .containsExactlyInAnyOrder(
                        "RowSqlExecutor#search",
                        "RowSqlExecutor#detail",
                        "RowSqlExecutor#precheckUnique",
                        "RowSqlExecutor#insert",
                        "RowSqlExecutor#update",
                        "RowSqlExecutor#delete",
                        "RowSqlExecutor#inspectViolation");
    }

    @Test
    @DisplayName("no class outside the allowed owners creates or runs a JDBC statement, in businessdata or elsewhere")
    void statementsOnlyInTheAllowedOwners() {
        noStatementsOutsideTheAllowedOwners().check(CLASSES);
        assertThat(ALLOWED_STATEMENT_OWNERS)
                .as("一覧のクラスが実際に存在する（名前の誤りで規則が空振りしない）")
                .allSatisfy(name -> assertThat(CLASSES.contain(name)).as(name).isTrue());
    }

    @Test
    @DisplayName("the rule finds prepareCall and Statement.execute outside the allowed owners and fails")
    void ruleFindsCallsOutsideTheAllowedOwners() {
        JavaClasses fixture = new ClassFileImporter().importClasses(StatementCallFixture.class);

        assertThatThrownBy(() -> noStatementsOutsideTheAllowedOwners().check(fixture))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("StatementCallFixture")
                .hasMessageContaining("prepareCall")
                .hasMessageContaining("execute");
    }

    @Test
    @DisplayName("the read side of businessdata takes no part in transactions and uses no JdbcTemplate")
    void noTransactionsOnTheReadSide() {
        noClasses()
                .that()
                .resideInAnyPackage(
                        "cherry.mastersmith.businessdata.web..",
                        "cherry.mastersmith.businessdata.domain..",
                        "cherry.mastersmith.businessdata.repository..")
                .or()
                .haveFullyQualifiedName("cherry.mastersmith.businessdata.service.BusinessDataReadService")
                .or()
                .haveFullyQualifiedName("cherry.mastersmith.businessdata.service.TableAccessResolver")
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.transaction.annotation.Transactional")
                .orShould()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.transaction.support.TransactionTemplate")
                .orShould()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.jdbc.core.JdbcTemplate")
                .check(CLASSES);
    }

    @Test
    @DisplayName(
            "the write side of businessdata opens no transaction of the internal database and uses no JdbcTemplate")
    void noTransactionsOnTheWriteSide() {
        // U2 の計画の 3節の足す決まり。対象DB の書き込みのトランザクションは targetdb.service の書き込みの口だけが持つ。
        noClasses()
                .that()
                .resideInAnyPackage(
                        "cherry.mastersmith.businessdata.web..",
                        "cherry.mastersmith.businessdata.domain..",
                        "cherry.mastersmith.businessdata.repository..")
                .or()
                .haveFullyQualifiedName("cherry.mastersmith.businessdata.service.BusinessDataWriteService")
                .should()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.transaction.annotation.Transactional")
                .orShould()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.transaction.support.TransactionTemplate")
                .orShould()
                .dependOnClassesThat()
                .haveFullyQualifiedName("org.springframework.jdbc.core.JdbcTemplate")
                .check(CLASSES);
    }
}
