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

import static cherry.mastersmith.dslmanage.generate.GenerateTestSupport.generate;
import static cherry.mastersmith.dslmanage.generate.GenerateTestSupport.valid;
import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.businessdata.domain.ValueType;
import cherry.mastersmith.businessdata.repository.ColumnValueCodec;
import cherry.mastersmith.dsl.domain.DslColumn;
import cherry.mastersmith.dsl.domain.DslModel;
import cherry.mastersmith.dsl.service.DslReader;
import cherry.mastersmith.dsl.validate.PatternChecker;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.domain.TargetColumn;
import cherry.mastersmith.targetdb.domain.TargetDbType;
import cherry.mastersmith.targetdb.domain.TargetSchema;
import cherry.mastersmith.targetdb.domain.TargetTable;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * 生成の側の型の分類（{@link TypeCategoryMapping}）と、生成した DSL を実行の側が読んだときの受け渡しの型（{@link ColumnValueCodec}
 * の {@code valueType}）の対応を、今の結果のまま固定する単体テスト。
 *
 * <p>写しの型から本物の組み立てと書き出しで DSL を作り、U2 の本物の読み込みの口で読んだカラムを、同じ DB の種類で受け渡しの型に
 * する（型の名前・精度・フォーム部品は生成が決めたもの）。DB は起動しない。
 */
class TypeCategoryValueTypeCorrespondenceTest {

    private static final PatternChecker PATTERNS = GenerateTestSupport.newPatternChecker();

    private static final DslReader READER = GenerateTestSupport.newReader(PATTERNS);

    @AfterAll
    static void close() {
        PATTERNS.close();
    }

    /**
     * 列は、DB の種類・写しの型の名前・長さ・精度・型の全体の表記（MySQL 系の {@code COLUMN_TYPE}）・生成の分類・受け渡しの型。
     * 「ずれ」の注釈の行は、生成の分類と受け渡しの型が食い違っているもの（今の結果のまま固定する）。生成が受け取る型の名前は情報スキーマの
     * 正規化した名前（MySQL・MariaDB の {@code DATA_TYPE}、PostgreSQL の {@code udt_name}）で、MySQL は精度の無い bit を返さないため、
     * これらの名前は本物の DB からは生成に来ない。受け渡しの側が受けるのは、利用者が DSL に手で書いた名前のためで、生成はそろえない。
     */
    @ParameterizedTest(name = "{0} {1} length={2} precision={3} columnType={4} -> {5} / {6}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            # MySQL の文字
            MYSQL      | varchar           | 40         |    | varchar(40)         | SHORT_TEXT  | STRING
            MYSQL      | varchar           | 300        |    | varchar(300)        | LONG_TEXT   | STRING
            MYSQL      | text              | 65535      |    | text                | LONG_TEXT   | STRING
            MYSQL      | longtext          | 4294967295 |    | longtext            | LONG_TEXT   | STRING
            # MySQL の整数・小数（unsigned は生成が型の名前に写す）
            MYSQL      | tinyint           |            | 3  | tinyint             | NUMBER      | INTEGER
            MYSQL      | tinyint           |            | 3  | tinyint unsigned    | NUMBER      | INTEGER
            MYSQL      | int               |            | 10 | int                 | NUMBER      | INTEGER
            MYSQL      | int               |            | 10 | int unsigned        | NUMBER      | INTEGER
            MYSQL      | bigint            |            | 19 | bigint              | NUMBER      | BIG_INTEGER
            MYSQL      | bigint            |            | 20 | bigint unsigned     | NUMBER      | BIG_INTEGER
            MYSQL      | decimal           |            | 10 | decimal(10,2)       | NUMBER      | DECIMAL
            MYSQL      | double            |            | 22 | double              | NUMBER      | DECIMAL
            MYSQL      | float             |            | 12 | float               | NUMBER      | DECIMAL
            # MySQL の真偽値（tinyint(1) は生成が型の名前を tinyint にし、フォーム部品の checkbox で真偽値になる）
            MYSQL      | tinyint           |            | 3  | tinyint(1)          | BOOLEAN     | BOOLEAN
            MYSQL      | tinyint           |            | 3  | tinyint(1) unsigned | BOOLEAN     | BOOLEAN
            MYSQL      | bit               |            | 1  | bit(1)              | BOOLEAN     | BOOLEAN
            MARIADB    | tinyint           |            | 3  | tinyint(1)          | BOOLEAN     | BOOLEAN
            MARIADB    | bit               |            | 1  | bit(1)              | BOOLEAN     | BOOLEAN
            # MySQL の日時・時刻（timestamp は分類が日時、受け渡しは時点）
            MYSQL      | date              |            |    | date                | DATE        | DATE
            MYSQL      | datetime          |            |    | datetime            | DATETIME    | DATETIME
            MYSQL      | datetime          |            | 6  | datetime(6)         | DATETIME    | DATETIME
            MYSQL      | timestamp         |            |    | timestamp           | DATETIME    | DATETIME_TZ
            MARIADB    | timestamp         |            | 3  | timestamp(3)        | DATETIME    | DATETIME_TZ
            MYSQL      | time              |            |    | time                | TIME        | TIME
            # MySQL の対応外（バイナリと空間の型は BINARY、ほかは OTHER）
            MYSQL      | bit               |            | 8  | bit(8)              | UNSUPPORTED | BINARY
            MYSQL      | geometry          |            |    | geometry            | UNSUPPORTED | BINARY
            MYSQL      | blob              | 65535      |    | blob                | UNSUPPORTED | BINARY
            MYSQL      | varbinary         | 16         |    | varbinary(16)       | UNSUPPORTED | BINARY
            MYSQL      | year              |            |    | year                | UNSUPPORTED | OTHER
            MYSQL      | json              |            |    | json                | UNSUPPORTED | OTHER
            MYSQL      | enum              | 1          |    | enum('a')           | UNSUPPORTED | OTHER
            # ずれ: 精度の無い bit は、分類では対応外、受け渡しでは長さの既定 1 として真偽値
            MYSQL      | bit               |            |    | bit                 | UNSUPPORTED | BOOLEAN
            # ずれ: dec・fixed・double precision は、分類では対応外、受け渡しでは小数
            MYSQL      | dec               |            | 10 | decimal(10,2)       | UNSUPPORTED | DECIMAL
            MYSQL      | fixed             |            | 10 | decimal(10,2)       | UNSUPPORTED | DECIMAL
            POSTGRESQL | double precision  |            | 53 |                     | UNSUPPORTED | DECIMAL
            # ずれ: character varying は、分類では対応外、受け渡しでは文字
            POSTGRESQL | character varying | 10         |    |                     | UNSUPPORTED | STRING
            # PostgreSQL の文字
            POSTGRESQL | varchar           | 40         |    |                     | SHORT_TEXT  | STRING
            POSTGRESQL | varchar           |            |    |                     | LONG_TEXT   | STRING
            POSTGRESQL | bpchar            | 1          |    |                     | SHORT_TEXT  | STRING
            POSTGRESQL | text              |            |    |                     | LONG_TEXT   | STRING
            # PostgreSQL の整数・小数・真偽値
            POSTGRESQL | int2              |            | 16 |                     | NUMBER      | INTEGER
            POSTGRESQL | int4              |            | 32 |                     | NUMBER      | INTEGER
            POSTGRESQL | int8              |            | 64 |                     | NUMBER      | BIG_INTEGER
            POSTGRESQL | numeric           |            | 10 |                     | NUMBER      | DECIMAL
            POSTGRESQL | float4            |            | 24 |                     | NUMBER      | DECIMAL
            POSTGRESQL | float8            |            | 53 |                     | NUMBER      | DECIMAL
            POSTGRESQL | bool              |            |    |                     | BOOLEAN     | BOOLEAN
            # PostgreSQL の日時・時刻（timestamptz・timetz は分類が日時・時刻、受け渡しは時差つき）
            POSTGRESQL | date              |            |    |                     | DATE        | DATE
            POSTGRESQL | timestamp         |            | 6  |                     | DATETIME    | DATETIME
            POSTGRESQL | timestamp         |            | 3  |                     | DATETIME    | DATETIME
            POSTGRESQL | timestamptz       |            | 6  |                     | DATETIME    | DATETIME_TZ
            POSTGRESQL | time              |            | 6  |                     | TIME        | TIME
            POSTGRESQL | timetz            |            | 6  |                     | TIME        | TIME_TZ
            # PostgreSQL の対応外（bytea は BINARY、ほかは OTHER。PostgreSQL の bit は長さ 1 でも OTHER）
            POSTGRESQL | bit               | 1          |    |                     | UNSUPPORTED | OTHER
            POSTGRESQL | bytea             |            |    |                     | UNSUPPORTED | BINARY
            POSTGRESQL | uuid              |            |    |                     | UNSUPPORTED | OTHER
            POSTGRESQL | jsonb             |            |    |                     | UNSUPPORTED | OTHER
            """)
    @DisplayName("the generated category and the value type read from the generated DSL correspond as they do today")
    void categoryAndValueTypeOfTheGeneratedDsl(
            DatabaseProduct product,
            String typeName,
            Long length,
            Integer precision,
            String columnType,
            TypeCategory category,
            ValueType valueType) {
        TargetDbType type = new TargetDbType(typeName, length, precision, null, columnType);

        assertThat(TypeCategoryMapping.categorize(type)).as("生成の分類").isEqualTo(category);
        assertThat(ColumnValueCodec.valueType(Optional.of(product), generatedColumn(product, type)))
                .as("生成した DSL の受け渡しの型")
                .isEqualTo(valueType);
    }

    private static DslColumn generatedColumn(DatabaseProduct product, TargetDbType type) {
        TargetSchema schema = new TargetSchema(
                product,
                "sales",
                List.of(new TargetTable(
                        "t",
                        false,
                        null,
                        List.of(new TargetColumn("c", type, true, null, null)),
                        List.of(),
                        List.of())));
        DslModel model = valid(READER, generate(schema));
        return model.schemas().getFirst().tables().get("t").columns().get("c");
    }
}
