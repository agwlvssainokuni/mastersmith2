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

import cherry.mastersmith.dsl.domain.DslColumn;
import cherry.mastersmith.dsl.domain.DslMenuItem;
import cherry.mastersmith.dsl.domain.DslModel;
import cherry.mastersmith.dsl.domain.DslReadResult;
import cherry.mastersmith.dsl.domain.DslSchema;
import cherry.mastersmith.dsl.parse.SafeYamlParser;
import cherry.mastersmith.dsl.service.DefaultDslReader;
import cherry.mastersmith.dsl.service.DefaultSafeYamlReader;
import cherry.mastersmith.dsl.service.SafeYamlResult;
import cherry.mastersmith.dsl.validate.DslSchemaValidator;
import cherry.mastersmith.dsl.validate.DslSemanticValidator;
import cherry.mastersmith.dsl.validate.PatternChecker;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.PermissionTreeBuilder;
import cherry.mastersmith.role.domain.PermissionValues;
import cherry.mastersmith.role.service.RoleTransferLimits;
import cherry.mastersmith.role.transfer.RoleTransferDocument;
import cherry.mastersmith.role.transfer.RoleTransferReader;
import cherry.mastersmith.role.transfer.RoleTransferTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * docs/samples/internal-db-as-target の見本（内部DB を対象DB にする DSL とロール）が、アプリの検証を通り、内部DB の表と合うことを
 * 確かめる。移行で表を足し引きしたら、見本の README の手順で作り直す。カラムの増減は見ない。
 */
class InternalDbAsTargetSampleTest {

    private static final Path SAMPLE = Path.of("..", "docs", "samples", "internal-db-as-target");

    private static final Path MIGRATIONS = Path.of("src", "main", "resources", "db", "migration-postgresql");

    private static final Pattern CREATE_TABLE = Pattern.compile("(?i)\\bCREATE\\s+TABLE\\s+([a-z_][a-z0-9_]*)");

    private static final String SCHEMA = "public";

    /** 業務データの API の応答に出さないカラム（ハッシュ値）。 */
    private static final Set<PermissionTarget> HASH_COLUMNS = Set.of(
            PermissionTarget.column(SCHEMA, "users", "password_hash"),
            PermissionTarget.column(SCHEMA, "invitations", "token_hash"),
            PermissionTarget.column(SCHEMA, "refresh_tokens", "token_hash"));

    private static PatternChecker patterns;

    @BeforeAll
    static void openPatternChecker() {
        patterns = new PatternChecker();
    }

    @AfterAll
    static void closePatternChecker() {
        patterns.close();
    }

    @Test
    @DisplayName("the sample DSL passes the server-side validation and has exactly the internal DB tables")
    void dslMatchesTheInternalDbTables() throws IOException {
        DslSchema schema = readDsl().schema();

        assertThat(schema.name()).isEqualTo(SCHEMA);
        assertThat(new TreeSet<>(schema.tables().keySet())).isEqualTo(migratedTables());
    }

    @Test
    @DisplayName("the sample menu points to every table exactly once")
    void menuCoversEveryTable() throws IOException {
        DslModel model = readDsl();
        List<String> referenced = new ArrayList<>();
        collectTables(model.menus(), referenced);

        assertThat(referenced)
                .doesNotHaveDuplicates()
                .containsExactlyInAnyOrderElementsOf(model.schema().tables().keySet());
    }

    @Test
    @DisplayName("the hash columns are hidden in the DSL and NONE in the sample role")
    void hashColumnsAreHidden() throws IOException {
        DslModel model = readDsl();
        Map<PermissionTarget, PermissionValues> settings = readRole().settings();

        for (PermissionTarget target : HASH_COLUMNS) {
            DslColumn column =
                    model.schema().tables().get(target.tableName()).columns().get(target.columnName());
            assertThat(column.search().enabled()).as("search %s", target).isFalse();
            assertThat(column.list().visible()).as("list %s", target).isFalse();
            assertThat(column.detail().visible()).as("detail %s", target).isFalse();
            assertThat(settings.get(target).main()).as("permission %s", target).isEqualTo(MainPermission.NONE);
        }
    }

    @Test
    @DisplayName("the sample role is readable and targets only objects in the sample DSL")
    void roleTargetsAreInTheDsl() throws IOException {
        DslModel model = readDsl();

        assertThat(readRole().settings().keySet())
                .isNotEmpty()
                .allMatch(target -> PermissionTreeBuilder.inCurrentDsl(model, target));
    }

    private static DslModel readDsl() throws IOException {
        DefaultDslReader reader = new DefaultDslReader(
                new SafeYamlParser(), new DslSchemaValidator(), new DslSemanticValidator(patterns));
        DslReadResult result = reader.read(Files.readAllBytes(SAMPLE.resolve("dsl.yaml")));
        assertThat(result).isInstanceOf(DslReadResult.Valid.class);
        return ((DslReadResult.Valid) result).model();
    }

    private static RoleTransferDocument.Role readRole() throws IOException {
        SafeYamlResult parsed = new DefaultSafeYamlReader(new SafeYamlParser())
                .read(
                        Files.readAllBytes(SAMPLE.resolve("roles.yaml")),
                        RoleTransferLimits.defaults().toSafeYamlLimits());
        assertThat(parsed).isInstanceOf(SafeYamlResult.Parsed.class);
        SafeYamlResult.Parsed tree = (SafeYamlResult.Parsed) parsed;
        RoleTransferReader.Result result = RoleTransferReader.read(new RoleTransferTree(tree.tree(), tree.positions()));
        assertThat(result).isInstanceOf(RoleTransferReader.Valid.class);
        List<RoleTransferDocument.Role> roles =
                ((RoleTransferReader.Valid) result).document().roles();
        assertThat(roles).hasSize(1);
        return roles.getFirst();
    }

    /** 移行（PostgreSQL）で作る表と、Flyway の履歴の表。 */
    private static Set<String> migratedTables() throws IOException {
        Set<String> tables = new TreeSet<>(Set.of("flyway_schema_history"));
        try (Stream<Path> files = Files.list(MIGRATIONS)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".sql")).toList()) {
                Matcher matcher = CREATE_TABLE.matcher(Files.readString(file));
                while (matcher.find()) {
                    tables.add(matcher.group(1).toLowerCase(Locale.ROOT));
                }
            }
        }
        return tables;
    }

    private static void collectTables(List<DslMenuItem> items, List<String> referenced) {
        for (DslMenuItem item : items) {
            if (item.table() != null) {
                referenced.add(item.table().name());
            }
            if (item.items() != null) {
                collectTables(item.items(), referenced);
            }
        }
    }
}
