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
package cherry.mastersmith.dslmanage.generate;

import static cherry.mastersmith.dslmanage.generate.GenerateTestSupport.INT;
import static cherry.mastersmith.dslmanage.generate.GenerateTestSupport.VARCHAR_50;
import static cherry.mastersmith.dslmanage.generate.GenerateTestSupport.notNull;
import static cherry.mastersmith.dslmanage.generate.GenerateTestSupport.table;
import static cherry.mastersmith.dslmanage.generate.GenerateTestSupport.valid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import cherry.mastersmith.common.testsupport.LogEvents;
import cherry.mastersmith.dsl.domain.DslFormat;
import cherry.mastersmith.dsl.domain.DslReadResult;
import cherry.mastersmith.dsl.domain.DslStartupReadResult;
import cherry.mastersmith.dsl.service.DslReader;
import cherry.mastersmith.dsl.validate.PatternChecker;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.domain.ReadPurpose;
import cherry.mastersmith.targetdb.domain.TargetSchema;
import cherry.mastersmith.targetdb.domain.TargetSchemaResult;
import cherry.mastersmith.targetdb.domain.TargetTable;
import cherry.mastersmith.targetdb.domain.UnavailableReason;
import cherry.mastersmith.targetdb.service.TargetSchemaReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.slf4j.LoggerFactory;

/**
 * 生成の口の単体テスト（BR1.1・BR5.1〜BR5.3、NFR2.5・NFR1.7・NFR4.9、AC1.1.5 の U3 の側）。U1 の読み取りの口だけを差し替え、
 * U2 の読み込みの口は本物を使う。
 */
class TargetSchemaDslGeneratorTest {

    private static final PatternChecker PATTERNS = GenerateTestSupport.newPatternChecker();

    private static final DslReader READER = GenerateTestSupport.newReader(PATTERNS);

    /** 写しの外にある値の代わり（生成した DSL・結果・ログに出ないことを確かめる）。 */
    private static final String SCHEMA_NAME = "schema_name_value_x9";

    @AfterAll
    static void close() {
        PATTERNS.close();
    }

    /** U2 の読み込みの口を包み、呼ばれた回数を数える。 */
    private static final class CountingReader implements DslReader {

        private final AtomicInteger reads = new AtomicInteger();

        @Override
        public DslReadResult read(byte[] yamlBytes) {
            reads.incrementAndGet();
            return READER.read(yamlBytes);
        }

        @Override
        public DslStartupReadResult readAtStartup(byte[] yamlBytes) {
            return READER.readAtStartup(yamlBytes);
        }

        @Override
        public String hash(byte[] yamlBytes) {
            return READER.hash(yamlBytes);
        }
    }

    private final CountingReader dslReader = new CountingReader();

    private final AtomicReference<ReadPurpose> purpose = new AtomicReference<>();

    private TargetSchemaDslGenerator generator(TargetSchemaResult result) {
        return generator(result, new DslYamlWriter());
    }

    private TargetSchemaDslGenerator generator(TargetSchemaResult result, DslYamlWriter writer) {
        TargetSchemaReader schemaReader = readPurpose -> {
            purpose.set(readPurpose);
            return result;
        };
        return new TargetSchemaDslGenerator(schemaReader, dslReader, new DslTreeBuilder(), writer);
    }

    private static TargetSchema withName(TargetTable... tables) {
        return new TargetSchema(DatabaseProduct.POSTGRESQL, SCHEMA_NAME, List.of(tables));
    }

    @Test
    @DisplayName("an unconfigured target database gives TargetUnconfigured without generating anything")
    void unconfigured() {
        DefaultDslResult result = generator(TargetSchemaResult.unconfigured()).generate();

        assertThat(result).isEqualTo(new DefaultDslResult.TargetUnconfigured());
        assertThat(purpose.get()).isEqualTo(ReadPurpose.GENERATE);
        assertThat(dslReader.reads.get()).isZero();
    }

    @ParameterizedTest
    @EnumSource(UnavailableReason.class)
    @DisplayName("an unavailable target database gives TargetUnavailable with the same reason")
    void unavailable(UnavailableReason reason) {
        DefaultDslResult result =
                generator(TargetSchemaResult.unavailable(reason)).generate();

        assertThat(result).isEqualTo(new DefaultDslResult.TargetUnavailable(reason));
        assertThat(dslReader.reads.get()).isZero();
    }

    @Test
    @DisplayName("a schema is generated with the readSchema purpose GENERATE and the U2 hash of the same bytes")
    void generated() {
        TargetSchema schema = withName(table("emp", "社員", List.of("id"), List.of(), notNull("id", INT)));

        DefaultDslResult result = generator(TargetSchemaResult.success(schema)).generate();

        assertThat(purpose.get()).isEqualTo(ReadPurpose.GENERATE);
        assertThat(result).isInstanceOf(DefaultDslResult.Generated.class);
        DefaultDslResult.Generated generated = (DefaultDslResult.Generated) result;
        assertThat(generated.yamlBytes()).isEqualTo(GenerateTestSupport.generate(schema));
        assertThat(generated.dslHash()).isEqualTo(READER.hash(generated.yamlBytes()));
        assertThat(valid(READER, generated.yamlBytes()).dslHash()).isEqualTo(generated.dslHash());
        assertThat(dslReader.reads.get()).isEqualTo(1);
        assertThat(new String(generated.yamlBytes(), StandardCharsets.UTF_8))
                .as("the schema name of the setting is written (BR4.1・BR4.3)")
                .contains("schemas:\n  " + SCHEMA_NAME + ":\n")
                .contains("    table:\n      schema: " + SCHEMA_NAME + "\n      name: emp\n");
    }

    /**
     * 大きさの判定は書き出した本文の長さだけで決まるため、書き出しを上限+1 バイトを返す差し替えにする（2巡目 段1。もとは 220 表 ×
     * 100 列の写しを実際に書き出して 10MB を超えさせ、約 4〜5 秒かかっていた）。
     */
    @Test
    @DisplayName("a DSL over 10MB fails as unexpected without a partial DSL and without calling U2")
    void overTheSizeLimit() {
        DslYamlWriter oversized = new DslYamlWriter() {
            @Override
            public byte[] write(Map<String, Object> tree) {
                byte[] body = new byte[DslFormat.MAX_BYTES + 1];
                Arrays.fill(body, (byte) 'x');
                byte[] head = "table_000 ".getBytes(StandardCharsets.UTF_8);
                System.arraycopy(head, 0, body, 0, head.length);
                return body;
            }
        };
        TargetSchema schema =
                withName(table("table_000", null, List.of(), List.of(), notNull("column_000", VARCHAR_50)));

        assertThatThrownBy(() ->
                        generator(TargetSchemaResult.success(schema), oversized).generate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageNotContaining("table_")
                .hasMessageNotContaining(SCHEMA_NAME);
        assertThat(dslReader.reads.get()).as("U2 に大きな本文を渡さない").isZero();
    }

    @Test
    @DisplayName("a body that fails the U2 validation is an unexpected failure logging only kinds and counts")
    void invalidBody() {
        String secretValue = "secret_table_value_7q";
        DslYamlWriter broken = new DslYamlWriter() {
            @Override
            public byte[] write(Map<String, Object> tree) {
                return ("version: 2\nmenus:\n  - label: {ja: a, en: a}\n    table: {schema: s, name: " + secretValue
                                + "}\nschemas:\n  s:\n    label: {ja: s, en: s}\n    tables: {}\n")
                        .getBytes(StandardCharsets.UTF_8);
            }
        };
        TargetSchema schema = withName(table("emp", null, List.of(), List.of(), notNull("id", INT)));

        try (LogEvents events = LogEvents.capture(TargetSchemaDslGenerator.class)) {
            assertThatThrownBy(() -> generator(TargetSchemaResult.success(schema), broken)
                            .generate())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageNotContaining(secretValue);

            ILoggingEvent warn = events.list().stream()
                    .filter(event -> event.getLevel() == Level.WARN)
                    .findFirst()
                    .orElseThrow();
            assertThat(warn.getKeyValuePairs()).extracting(pair -> pair.key).containsExactly("errorKinds", "errors");
            assertThat(warn.getKeyValuePairs().get(0).value).isEqualTo(List.of("SEMANTIC"));
            assertThat(warn.getKeyValuePairs().get(1).value).isEqualTo(1);
            assertThat(everything(events.list()))
                    .doesNotContain(secretValue)
                    .doesNotContain(SCHEMA_NAME)
                    .doesNotContain("emp");
        }
    }

    @Test
    @DisplayName("the breakdown of times is logged at DEBUG without the body, names or connection values")
    void breakdownLog() {
        Logger logger = (Logger) LoggerFactory.getLogger(TargetSchemaDslGenerator.class);
        Level original = logger.getLevel();
        logger.setLevel(Level.DEBUG);
        try (LogEvents events = LogEvents.capture(TargetSchemaDslGenerator.class)) {
            TargetSchema schema = withName(table("employee_tbl", "社員の表", List.of(), List.of(), notNull("id", INT)));

            generator(TargetSchemaResult.success(schema)).generate();

            ILoggingEvent debug = events.list().stream()
                    .filter(event -> event.getLevel() == Level.DEBUG)
                    .findFirst()
                    .orElseThrow();
            assertThat(debug.getKeyValuePairs())
                    .extracting(pair -> pair.key)
                    .containsExactly("tables", "bytes", "readMillis", "buildMillis", "writeMillis", "validateMillis");
            assertThat(everything(events.list()))
                    .doesNotContain("employee_tbl")
                    .doesNotContain("社員の表")
                    .doesNotContain(SCHEMA_NAME);
        } finally {
            logger.setLevel(original);
        }
    }

    @Test
    @DisplayName("the generated result keeps its own copy of the bytes and never prints the body")
    void generatedValue() {
        byte[] body = "version: 2\n".getBytes(StandardCharsets.UTF_8);
        DefaultDslResult.Generated generated = new DefaultDslResult.Generated(body, "h");
        body[0] = 'X';
        generated.yamlBytes()[0] = 'Y';

        assertThat(generated.yamlBytes()[0]).isEqualTo((byte) 'v');
        assertThat(generated)
                .isEqualTo(new DefaultDslResult.Generated("version: 2\n".getBytes(StandardCharsets.UTF_8), "h"));
        assertThat(generated).isNotEqualTo(new DefaultDslResult.Generated(new byte[0], "h"));
        assertThat(generated).isNotEqualTo(new DefaultDslResult.Generated(generated.yamlBytes(), "other"));
        assertThat(generated).isNotEqualTo("h");
        assertThat(generated.hashCode())
                .isEqualTo(new DefaultDslResult.Generated(generated.yamlBytes(), "h").hashCode());
        assertThat(generated.toString()).doesNotContain("version").contains("bytes=11");
        assertThatThrownBy(() -> new DefaultDslResult.Generated(null, "h")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DefaultDslResult.Generated(new byte[0], null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DefaultDslResult.TargetUnavailable(null)).isInstanceOf(NullPointerException.class);
    }

    /** ログの出来事の文・キーと値をすべてつないだ文字列。 */
    private static String everything(List<ILoggingEvent> events) {
        StringBuilder all = new StringBuilder();
        for (ILoggingEvent event : events) {
            all.append(event.getFormattedMessage()).append('\n');
            if (event.getKeyValuePairs() != null) {
                event.getKeyValuePairs()
                        .forEach(pair -> all.append(pair.key)
                                .append('=')
                                .append(pair.value)
                                .append('\n'));
            }
        }
        return all.toString();
    }
}
