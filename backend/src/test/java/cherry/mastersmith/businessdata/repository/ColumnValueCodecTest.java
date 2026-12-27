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
package cherry.mastersmith.businessdata.repository;

import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.access;
import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.column;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cherry.mastersmith.businessdata.domain.BoundValue;
import cherry.mastersmith.businessdata.domain.ColumnAccess;
import cherry.mastersmith.businessdata.domain.ValueType;
import cherry.mastersmith.dsl.domain.DslColumn;
import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 型の対応・型として読む・型ごとのセッター・値を文字にする（BR7.1〜BR7.3・BR7.6・BR7.8、NFR3.3、F3: A、R-02）の単体テスト。 */
class ColumnValueCodecTest {

    private final ColumnValueCodec codec = new ColumnValueCodec();

    /**
     * 型の名前（と DSL の精度・長さ・フォーム部品）から決まる受け渡しの型の全件の表。列は、型の名前・精度・長さ・フォーム部品（空は
     * 部品の既定の TEXT）・MySQL・MariaDB・PostgreSQL・DB の種類が分からないとき。分からないときは、3種類のどれかで BINARY なら
     * BINARY、3種類で同じならその型、違えば OTHER。
     */
    @ParameterizedTest(name = "{0} precision={1} length={2} form={3}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            # 真偽値の型
            bool                            |    |   |          | BOOLEAN     | BOOLEAN     | BOOLEAN     | BOOLEAN
            boolean                         |    |   |          | BOOLEAN     | BOOLEAN     | BOOLEAN     | BOOLEAN
            BOOLEAN                         |    |   |          | BOOLEAN     | BOOLEAN     | BOOLEAN     | BOOLEAN
            # tinyint(1) と、フォーム部品が checkbox・switch の tinyint は MySQL 系だけで真偽値
            tinyint(1)                      |    |   |          | BOOLEAN     | BOOLEAN     | INTEGER     | OTHER
            tinyint( 1 )                    |    |   |          | BOOLEAN     | BOOLEAN     | INTEGER     | OTHER
            tinyint(1) unsigned             |    |   |          | BOOLEAN     | BOOLEAN     | INTEGER     | OTHER
            tinyint(10)                     |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            tinyint                         |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            tinyint                         |    |   | NUMBER   | INTEGER     | INTEGER     | INTEGER     | INTEGER
            tinyint                         |    |   | CHECKBOX | BOOLEAN     | BOOLEAN     | INTEGER     | OTHER
            tinyint                         |    |   | SWITCH   | BOOLEAN     | BOOLEAN     | INTEGER     | OTHER
            tinyint unsigned                |    |   | CHECKBOX | BOOLEAN     | BOOLEAN     | INTEGER     | OTHER
            smallint                        |    |   | CHECKBOX | INTEGER     | INTEGER     | INTEGER     | INTEGER
            # bit の長さは、名前の (n)・精度・長さの順。どれも無ければ MySQL の既定の 1。PostgreSQL の bit は対応外
            bit                             |    |   |          | BOOLEAN     | BOOLEAN     | OTHER       | OTHER
            bit(1)                          |    |   |          | BOOLEAN     | BOOLEAN     | OTHER       | OTHER
            bit(8)                          |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            bit                             | 1  |   |          | BOOLEAN     | BOOLEAN     | OTHER       | OTHER
            bit                             | 16 |   |          | BINARY      | BINARY      | OTHER       | BINARY
            bit                             |    | 1 |          | BOOLEAN     | BOOLEAN     | OTHER       | OTHER
            bit                             |    | 8 |          | BINARY      | BINARY      | OTHER       | BINARY
            bit(1)                          | 8  |   |          | BOOLEAN     | BOOLEAN     | OTHER       | OTHER
            bit                             | 1  | 8 |          | BOOLEAN     | BOOLEAN     | OTHER       | OTHER
            varbit                          |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            # MySQL・MariaDB の空間の型はバイナリと同じ扱い。PostgreSQL の同じ名前の型は対応外
            geometry                        |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            point                           |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            linestring                      |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            polygon                         |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            multipoint                      |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            multilinestring                 |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            multipolygon                    |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            geometrycollection              |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            geomcollection                  |    |   |          | BINARY      | BINARY      | OTHER       | BINARY
            # 日時・時刻。MySQL 系の timestamp は時点、PostgreSQL の timestamp は時差の無い日時
            timestamp                       |    |   |          | DATETIME_TZ | DATETIME_TZ | DATETIME    | OTHER
            timestamp(3)                    |    |   |          | DATETIME_TZ | DATETIME_TZ | DATETIME    | OTHER
            timestamp with time zone        |    |   |          | DATETIME_TZ | DATETIME_TZ | DATETIME_TZ | DATETIME_TZ
            timestamp(3) with time zone     |    |   |          | DATETIME_TZ | DATETIME_TZ | DATETIME_TZ | DATETIME_TZ
            timestamp without time zone     |    |   |          | DATETIME_TZ | DATETIME_TZ | DATETIME    | OTHER
            timestamp(3) without time zone  |    |   |          | DATETIME_TZ | DATETIME_TZ | DATETIME    | OTHER
            timestamptz                     |    |   |          | OTHER       | OTHER       | DATETIME_TZ | OTHER
            timestamptz(3)                  |    |   |          | OTHER       | OTHER       | DATETIME_TZ | OTHER
            datetime                        |    |   |          | DATETIME    | DATETIME    | OTHER       | OTHER
            datetime(6)                     |    |   |          | DATETIME    | DATETIME    | OTHER       | OTHER
            time                            |    |   |          | TIME        | TIME        | TIME        | TIME
            time(3)                         |    |   |          | TIME        | TIME        | TIME        | TIME
            time without time zone          |    |   |          | OTHER       | OTHER       | TIME        | OTHER
            timetz                          |    |   |          | OTHER       | OTHER       | TIME_TZ     | OTHER
            time with time zone             |    |   |          | OTHER       | OTHER       | TIME_TZ     | OTHER
            time(3) with time zone          |    |   |          | OTHER       | OTHER       | TIME_TZ     | OTHER
            date                            |    |   |          | DATE        | DATE        | DATE        | DATE
            year                            |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            interval                        |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            # 文字
            char                            |    |   |          | STRING      | STRING      | STRING      | STRING
            varchar                         |    |   |          | STRING      | STRING      | STRING      | STRING
            varchar(40)                     |    |   |          | STRING      | STRING      | STRING      | STRING
            VARCHAR                         |    |   |          | STRING      | STRING      | STRING      | STRING
            nchar                           |    |   |          | STRING      | STRING      | STRING      | STRING
            nvarchar                        |    |   |          | STRING      | STRING      | STRING      | STRING
            bpchar                          |    |   |          | STRING      | STRING      | STRING      | STRING
            character                       |    |   |          | STRING      | STRING      | STRING      | STRING
            character varying               |    |   |          | STRING      | STRING      | STRING      | STRING
            character varying(10)           |    |   |          | STRING      | STRING      | STRING      | STRING
            text                            |    |   |          | STRING      | STRING      | STRING      | STRING
            tinytext                        |    |   |          | STRING      | STRING      | STRING      | STRING
            mediumtext                      |    |   |          | STRING      | STRING      | STRING      | STRING
            longtext                        |    |   |          | STRING      | STRING      | STRING      | STRING
            clob                            |    |   |          | STRING      | STRING      | STRING      | STRING
            # 整数と長い整数
            smallint                        |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            mediumint                       |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            int                             |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            int(11)                         |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            int unsigned                    |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            INT(10) UNSIGNED                |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            integer                         |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            int2                            |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            int4                            |    |   |          | INTEGER     | INTEGER     | INTEGER     | INTEGER
            bigint                          |    |   |          | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER
            BIGINT                          |    |   |          | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER
            bigint unsigned                 |    |   |          | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER
            bigint(20) unsigned             |    |   |          | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER
            int8                            |    |   |          | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER | BIG_INTEGER
            serial                          |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            # 小数
            decimal                         |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            decimal(38,10)                  |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            dec                             |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            fixed                           |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            numeric                         |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            numeric(10,2)                   |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            float                           |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            float(24)                       |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            double                          |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            double precision                |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            real                            |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            float4                          |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            float8                          |    |   |          | DECIMAL     | DECIMAL     | DECIMAL     | DECIMAL
            money                           |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            # バイナリ
            binary                          |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            varbinary                       |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            varbinary(16)                   |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            tinyblob                        |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            blob                            |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            mediumblob                      |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            longblob                        |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            bytea                           |    |   |          | BINARY      | BINARY      | BINARY      | BINARY
            # 対応外
            json                            |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            jsonb                           |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            uuid                            |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            enum                            |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            enum('a','b')                   |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            set                             |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            inet                            |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            xml                             |    |   |          | OTHER       | OTHER       | OTHER       | OTHER
            """)
    @DisplayName("the DSL type name, precision, length and form part are mapped to a value type per database")
    void valueTypePerDatabase(
            String typeName,
            Integer precision,
            Integer length,
            FormPart form,
            ValueType mysql,
            ValueType mariadb,
            ValueType postgresql,
            ValueType unknown) {
        DslColumn column = column("c")
                .dbType(typeName, precision)
                .length(length)
                .form(form == null ? FormPart.TEXT : form)
                .build();

        assertThat(List.of(
                        ColumnValueCodec.valueType(Optional.of(DatabaseProduct.MYSQL), column),
                        ColumnValueCodec.valueType(Optional.of(DatabaseProduct.MARIADB), column),
                        ColumnValueCodec.valueType(Optional.of(DatabaseProduct.POSTGRESQL), column),
                        ColumnValueCodec.valueType(Optional.empty(), column)))
                .as("MySQL・MariaDB・PostgreSQL・分からないとき")
                .containsExactly(mysql, mariadb, postgresql, unknown);
    }

    @Test
    @DisplayName("exact matching is supported per database type name")
    void equalsSupportedPerDatabase() {
        assertThat(ColumnValueCodec.kind(
                                Optional.of(DatabaseProduct.MYSQL),
                                column("c").dbType("json").build())
                        .equalsSupported())
                .isFalse();
        assertThat(ColumnValueCodec.kind(
                                Optional.of(DatabaseProduct.MARIADB),
                                column("c").dbType("json").build())
                        .equalsSupported())
                .isTrue();
    }

    @Test
    @DisplayName("numbers keep every digit and malformed numbers are empty")
    void readNumbers() {
        assertThat(codec.read(access(ValueType.INTEGER, "int"), "1e3")).isEmpty();
        assertThat(codec.read(access(ValueType.INTEGER, "int"), "99999999999999999999"))
                .isEmpty();
        assertThat(codec.read(access(ValueType.BIG_INTEGER, "bigint"), "+1"))
                .map(BoundValue::value)
                .contains(new BigDecimal("1"));
        assertThat(codec.read(access(ValueType.DECIMAL, "numeric"), "-1234567890123456789012345678.0123456789"))
                .map(b -> ((BigDecimal) b.value()).toPlainString())
                .contains("-1234567890123456789012345678.0123456789");
        assertThat(codec.read(access(ValueType.DECIMAL, "numeric"), "1e5")).isEmpty();
        assertThat(codec.read(access(ValueType.DECIMAL, "numeric"), "NaN")).isEmpty();
        assertThat(codec.read(access(ValueType.BOOLEAN, "bool"), "TRUE")).isEmpty();
        assertThat(codec.read(access(ValueType.BOOLEAN, "bool"), "false"))
                .map(BoundValue::value)
                .contains(false);
    }

    /**
     * 整数・長い整数の型の名前ごとの値の範囲。列は、受け渡しの型・型の名前・下限・上限・下限の1つ下・上限の1つ上。名前に
     * {@code unsigned} が無い MySQL 系の整数は、符号つきの下限から符号なしの上限まで（DSL の名前に符号の情報が無い既存の DSL を
     * 壊さないため）。PostgreSQL の int2・int4・int8 は符号つきの範囲だけ。
     */
    @ParameterizedTest(name = "{0} {1}")
    @CsvSource(delimiter = '|', textBlock = """
            # MySQL 系の整数（unsigned の無い名前）
            INTEGER     | tinyint              | -128                 | 255                  | -129                 | 256
            INTEGER     | smallint             | -32768               | 65535                | -32769               | 65536
            INTEGER     | mediumint            | -8388608             | 16777215             | -8388609             | 16777216
            INTEGER     | int                  | -2147483648          | 4294967295           | -2147483649          | 4294967296
            INTEGER     | integer              | -2147483648          | 4294967295           | -2147483649          | 4294967296
            INTEGER     | int(11)              | -2147483648          | 4294967295           | -2147483649          | 4294967296
            # MySQL 系の整数（unsigned の有る名前。下限は 0）
            INTEGER     | tinyint unsigned     | 0                    | 255                  | -1                   | 256
            INTEGER     | smallint unsigned    | 0                    | 65535                | -1                   | 65536
            INTEGER     | mediumint unsigned   | 0                    | 16777215             | -1                   | 16777216
            INTEGER     | int unsigned         | 0                    | 4294967295           | -1                   | 4294967296
            INTEGER     | integer unsigned     | 0                    | 4294967295           | -1                   | 4294967296
            INTEGER     | INT(10) UNSIGNED     | 0                    | 4294967295           | -1                   | 4294967296
            INTEGER     | int  unsigned        | 0                    | 4294967295           | -1                   | 4294967296
            # PostgreSQL の整数（符号つきだけ）
            INTEGER     | int2                 | -32768               | 32767                | -32769               | 32768
            INTEGER     | int4                 | -2147483648          | 2147483647           | -2147483649          | 2147483648
            # 符号なしの範囲を持たない名前に unsigned が付いても、符号つきの範囲のまま
            INTEGER     | int2 unsigned        | -32768               | 32767                | -32769               | 32768
            # 長い整数
            BIG_INTEGER | bigint               | -9223372036854775808 | 18446744073709551615 | -9223372036854775809 | 18446744073709551616
            BIG_INTEGER | bigint(20)           | -9223372036854775808 | 18446744073709551615 | -9223372036854775809 | 18446744073709551616
            BIG_INTEGER | bigint unsigned      | 0                    | 18446744073709551615 | -1                   | 18446744073709551616
            BIG_INTEGER | bigint(20) unsigned  | 0                    | 18446744073709551615 | -1                   | 18446744073709551616
            BIG_INTEGER | int8                 | -9223372036854775808 | 9223372036854775807  | -9223372036854775809 | 9223372036854775808
            BIG_INTEGER | INT8                 | -9223372036854775808 | 9223372036854775807  | -9223372036854775809 | 9223372036854775808
            """)
    @DisplayName("an integer type accepts its lower and upper bounds and rejects one below and one above")
    void integerBounds(ValueType type, String typeName, String min, String max, String below, String above) {
        ColumnAccess column = access(type, typeName);

        assertThat(codec.read(column, min)).map(BoundValue::value).contains(number(type, min));
        assertThat(codec.read(column, max)).map(BoundValue::value).contains(number(type, max));
        assertThat(codec.read(column, below)).as("下限の1つ下").isEmpty();
        assertThat(codec.read(column, above)).as("上限の1つ上").isEmpty();
    }

    private static Object number(ValueType type, String text) {
        return type == ValueType.INTEGER ? (Object) Long.parseLong(text) : new BigDecimal(text);
    }

    @Test
    @DisplayName("zoned values without an offset are read as UTC, and Z or +09:00 are moved to UTC")
    void readZoned() {
        OffsetDateTime expected = OffsetDateTime.of(2026, 3, 8, 1, 30, 0, 0, ZoneOffset.UTC);
        ColumnAccess zoned = access(ValueType.DATETIME_TZ, "timestamptz");

        assertThat(codec.read(zoned, "2026-03-08T01:30:00"))
                .map(BoundValue::value)
                .contains(expected);
        assertThat(codec.read(zoned, "2026-03-08T01:30:00Z"))
                .map(BoundValue::value)
                .contains(expected);
        assertThat(codec.read(zoned, "2026-03-08T10:30:00+09:00"))
                .map(BoundValue::value)
                .contains(expected);
        assertThat(codec.read(access(ValueType.TIME_TZ, "timetz"), "10:30:00+09:00"))
                .map(BoundValue::value)
                .as("時差つきの時刻は時差のまま保持する（BR3.13）")
                .contains(OffsetTime.of(10, 30, 0, 0, ZoneOffset.ofHours(9)));
        assertThat(codec.read(access(ValueType.TIME_TZ, "timetz"), "10:30:00"))
                .map(BoundValue::value)
                .as("時差の無い文字は UTC とみなす")
                .contains(OffsetTime.of(10, 30, 0, 0, ZoneOffset.UTC));
        assertThat(codec.read(zoned, "2026-02-30T00:00:00")).isEmpty();
        assertThat(codec.read(access(ValueType.DATE, "date"), "2026-1-1")).isEmpty();
        assertThat(codec.read(access(ValueType.TIME, "time"), "25:00")).isEmpty();
        assertThat(codec.read(access(ValueType.STRING, "varchar"), null)).isEmpty();
    }

    @Test
    @DisplayName("each value type uses its own setter and OTHER and zoned datetimes go through the dialect")
    void bindSetters() throws SQLException {
        PreparedStatement statement = mock(PreparedStatement.class);
        RowDialect postgres = RowDialect.of(DatabaseProduct.POSTGRESQL);
        RowDialect mysql = RowDialect.of(DatabaseProduct.MYSQL);
        OffsetDateTime utc = OffsetDateTime.of(2026, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);

        codec.bind(statement, 1, new BoundValue(ValueType.STRING, "'; --"), postgres);
        codec.bind(statement, 2, new BoundValue(ValueType.INTEGER, 5L), postgres);
        codec.bind(statement, 3, new BoundValue(ValueType.DECIMAL, new BigDecimal("1.50")), postgres);
        codec.bind(statement, 4, new BoundValue(ValueType.BOOLEAN, true), postgres);
        codec.bind(statement, 5, new BoundValue(ValueType.DATE, LocalDate.of(2026, 1, 2)), postgres);
        codec.bind(statement, 6, new BoundValue(ValueType.OTHER, "0b8e1c7a-0000-4000-8000-000000000000"), postgres);
        codec.bind(statement, 7, new BoundValue(ValueType.OTHER, "A"), mysql);
        codec.bind(statement, 8, new BoundValue(ValueType.DATETIME_TZ, utc), postgres);
        codec.bind(statement, 9, new BoundValue(ValueType.DATETIME_TZ, utc), mysql);
        codec.bind(statement, 10, new BoundValue(ValueType.INTEGER, null), postgres);

        verify(statement).setString(1, "'; --");
        verify(statement).setLong(2, 5L);
        verify(statement).setBigDecimal(3, new BigDecimal("1.50"));
        verify(statement).setBoolean(4, true);
        verify(statement).setObject(5, LocalDate.of(2026, 1, 2));
        verify(statement).setObject(6, "0b8e1c7a-0000-4000-8000-000000000000", Types.OTHER);
        verify(statement).setString(7, "A");
        verify(statement).setObject(8, utc);
        verify(statement).setObject(9, LocalDateTime.of(2026, 1, 2, 3, 4, 5));
        verify(statement).setNull(10, Types.BIGINT);
    }

    @Test
    @DisplayName(
            "read values are text without losing digits, zoned ones in UTC with +00:00, and the JVM zone does not matter")
    void readCells() throws SQLException {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"));
            ResultSet resultSet = mock(ResultSet.class);
            RowDialect postgres = RowDialect.of(DatabaseProduct.POSTGRESQL);
            RowDialect mysql = RowDialect.of(DatabaseProduct.MYSQL);
            when(resultSet.getBigDecimal(1)).thenReturn(new BigDecimal("1E+3"));
            when(resultSet.getObject(2, OffsetDateTime.class))
                    .thenReturn(OffsetDateTime.of(2026, 1, 1, 9, 0, 0, 0, ZoneOffset.ofHours(9)));
            when(resultSet.getString(3)).thenReturn("2026-01-01 00:00:00.120");
            when(resultSet.getObject(4, OffsetTime.class)).thenReturn(OffsetTime.of(9, 0, 0, 0, ZoneOffset.ofHours(9)));
            when(resultSet.getObject(5, LocalTime.class)).thenReturn(LocalTime.of(7, 5));
            when(resultSet.getBoolean(6)).thenReturn(false);
            when(resultSet.wasNull()).thenReturn(true);

            assertThat(codec.readCell(resultSet, 1, ValueType.DECIMAL, Integer.MAX_VALUE, postgres))
                    .isEqualTo(new CellValue.Text("1000", false));
            assertThat(codec.readCell(resultSet, 2, ValueType.DATETIME_TZ, Integer.MAX_VALUE, postgres))
                    .isEqualTo(new CellValue.Text("2026-01-01T00:00:00+00:00", false));
            assertThat(codec.readCell(resultSet, 3, ValueType.DATETIME_TZ, Integer.MAX_VALUE, mysql))
                    .isEqualTo(new CellValue.Text("2026-01-01T00:00:00.12+00:00", false));
            assertThat(codec.readCell(resultSet, 3, ValueType.DATETIME, Integer.MAX_VALUE, mysql))
                    .isEqualTo(new CellValue.Text("2026-01-01T00:00:00.12", false));
            assertThat(codec.readCell(resultSet, 4, ValueType.TIME_TZ, Integer.MAX_VALUE, postgres))
                    .as("時差は DB の値のまま付ける")
                    .isEqualTo(new CellValue.Text("09:00:00+09:00", false));
            assertThat(codec.readCell(resultSet, 5, ValueType.TIME, Integer.MAX_VALUE, postgres))
                    .isEqualTo(new CellValue.Text("07:05:00", false));
            assertThat(codec.readCell(resultSet, 6, ValueType.BOOLEAN, Integer.MAX_VALUE, postgres))
                    .as("NULL")
                    .isEqualTo(new CellValue.Text(null, false));
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    @DisplayName(
            "MySQL family booleans are read as integers: 0 is false, 1 is true, NULL is NULL, others are unreadable")
    void readBooleanAsInteger() throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        RowDialect mysql = RowDialect.of(DatabaseProduct.MYSQL);
        RowDialect mariadb = RowDialect.of(DatabaseProduct.MARIADB);
        when(resultSet.getLong(1)).thenReturn(0L);
        when(resultSet.getLong(2)).thenReturn(1L);
        when(resultSet.getLong(3)).thenReturn(5L);
        when(resultSet.getLong(4)).thenReturn(0L);
        when(resultSet.wasNull()).thenReturn(false, false, false, true);

        assertThat(codec.readCell(resultSet, 1, ValueType.BOOLEAN, Integer.MAX_VALUE, mysql))
                .isEqualTo(new CellValue.Text("false", false));
        assertThat(codec.readCell(resultSet, 2, ValueType.BOOLEAN, Integer.MAX_VALUE, mariadb))
                .isEqualTo(new CellValue.Text("true", false));
        assertThat(codec.readCell(resultSet, 3, ValueType.BOOLEAN, Integer.MAX_VALUE, mysql))
                .isEqualTo(new CellValue.Unreadable("java.lang.IllegalStateException"));
        assertThat(codec.readCell(resultSet, 4, ValueType.BOOLEAN, Integer.MAX_VALUE, mysql))
                .isEqualTo(new CellValue.Text(null, false));
    }

    @Test
    @DisplayName("long text is cut at the code point limit and marked, exactly at the limit it is kept")
    void truncation() {
        String emoji = "😀";

        assertThat(ColumnValueCodec.truncate(emoji.repeat(100), 100))
                .isEqualTo(new CellValue.Text(emoji.repeat(100), false));
        assertThat(ColumnValueCodec.truncate(emoji.repeat(101), 100))
                .isEqualTo(new CellValue.Text(emoji.repeat(100), true));
        assertThat(ColumnValueCodec.truncate("", 100)).isEqualTo(new CellValue.Text("", false));
        assertThat(ColumnValueCodec.truncate(null, 100)).isEqualTo(new CellValue.Text(null, false));
    }

    @Test
    @DisplayName("unchecked conversion failures become an unreadable result and never escape")
    void uncheckedFailuresAreResults() throws SQLException {
        ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getObject(anyInt(), eq(LocalDate.class)))
                .thenThrow(new java.time.DateTimeException("0000-00-00"));
        when(resultSet.getString(1)).thenReturn("0000-00-00");
        when(resultSet.getBigDecimal(anyInt())).thenThrow(new NumberFormatException("NaN"));

        CellValue date = codec.readCell(
                resultSet, 1, ValueType.DATE, Integer.MAX_VALUE, RowDialect.of(DatabaseProduct.POSTGRESQL));
        CellValue decimal = codec.readCell(
                resultSet, 2, ValueType.DECIMAL, Integer.MAX_VALUE, RowDialect.of(DatabaseProduct.MYSQL));

        assertThat(date).as("日時・時刻の読めない値は、そのセルだけ DB の文字のまま").isEqualTo(new CellValue.Raw("0000-00-00"));
        assertThat(decimal).isEqualTo(new CellValue.Unreadable("java.lang.NumberFormatException"));
        assertThat(codec.read(access(ValueType.DECIMAL, "numeric"), "9".repeat(1000)))
                .isPresent();
        verify(resultSet).getObject(any(Integer.class), eq(LocalDate.class));

        ResultSet text = mock(ResultSet.class);
        when(text.getString(1)).thenReturn("0000-00-00");
        when(text.getString(2)).thenReturn("838:59:59");
        when(text.getString(3)).thenReturn("2026-03-08 02:30:00.123456");
        RowDialect mariadb = RowDialect.of(DatabaseProduct.MARIADB);
        assertThat(codec.readCell(text, 1, ValueType.DATE, Integer.MAX_VALUE, mariadb))
                .as("ゼロ日付は NULL にせず、そのセルだけ DB の文字のまま")
                .isEqualTo(new CellValue.Raw("0000-00-00"));
        assertThat(codec.readCell(text, 2, ValueType.TIME, Integer.MAX_VALUE, mariadb))
                .as("24 時間を超える時刻は余りにせず、そのセルだけ DB の文字のまま")
                .isEqualTo(new CellValue.Raw("838:59:59"));
        assertThat(codec.readCell(text, 3, ValueType.DATETIME, Integer.MAX_VALUE, mariadb))
                .isEqualTo(new CellValue.Text("2026-03-08T02:30:00.123456", false));
    }

    /**
     * 日時・時刻の型の秒の端数の桁の上限。型の名前の {@code (n)} → DSL の精度 → null（確かめない）の順で、0〜6（結果のセルの書式と同じ）に収める。DB の種類
     * には依らない。列は、受け渡しの型・型の名前・DSL の精度・桁の上限（空は null）。
     */
    @ParameterizedTest(name = "{0} {1} precision={2} -> {3}")
    @CsvSource(delimiter = '|', textBlock = """
            # 名前の (n) が精度より先
            DATETIME    | datetime(3)                 |    | 3
            DATETIME    | datetime(3)                 | 6  | 3
            DATETIME    | datetime(0)                 | 6  | 0
            DATETIME    | datetime( 4 )               |    | 4
            # 名前に (n) が無ければ DSL の精度
            DATETIME    | datetime                    | 6  | 6
            DATETIME    | datetime                    | 0  | 0
            # どちらも無ければ確かめない（製品の既定の桁へ戻さない）
            DATETIME    | datetime                    |    |
            DATETIME_TZ | timestamptz                 |    |
            TIME        | time                        |    |
            TIME_TZ     | timetz                      |    |
            # 6 を超える桁は、結果のセルの書式と同じ 6 に収める（3種類の DB が持てる桁）
            DATETIME    | datetime(7)                 |    | 6
            DATETIME    | datetime(12)                |    | 6
            DATETIME    | datetime                    | 12 | 6
            # 名前の (n) が int に収まらないときも上限（0 と読まない）
            DATETIME    | datetime(99999999999)       |    | 6
            # 4つの日時・時刻の型
            DATETIME_TZ | timestamptz(3)              |    | 3
            DATETIME_TZ | timestamp(3) with time zone |    | 3
            DATETIME_TZ | timestamp                   | 6  | 6
            TIME        | time(2)                     |    | 2
            TIME        | time                        | 5  | 5
            TIME_TZ     | time(3) with time zone      |    | 3
            TIME_TZ     | timetz                      | 1  | 1
            # 日時・時刻でない型は、名前の (n) や精度があっても null
            DATE        | date                        | 6  |
            DECIMAL     | decimal(10,2)               | 10 |
            STRING      | varchar(40)                 |    |
            INTEGER     | int(11)                     | 11 |
            OTHER       | interval(3)                 | 3  |
            """)
    @DisplayName("fractional digits come from the type name, then the DSL precision, clamped to 0..6, else unchecked")
    void fractionDigits(ValueType type, String typeName, Integer precision, Integer expected) {
        DslColumn column = column("t").dbType(typeName, precision).build();

        for (DatabaseProduct product : DatabaseProduct.values()) {
            assertThat(ColumnValueCodec.fractionDigits(Optional.of(product), column, type))
                    .as(product.name())
                    .isEqualTo(expected);
        }
        assertThat(ColumnValueCodec.fractionDigits(Optional.empty(), column, type))
                .as("DB の種類が分からないとき")
                .isEqualTo(expected);
    }

    @Test
    @DisplayName("the column kind carries the fractional digits of the mapped value type")
    void kindCarriesFractionDigits() {
        assertThat(ColumnValueCodec.kind(
                                Optional.of(DatabaseProduct.POSTGRESQL),
                                column("t").dbType("timestamptz(3)").build())
                        .fractionDigits())
                .isEqualTo(3);
        assertThat(ColumnValueCodec.kind(
                                Optional.of(DatabaseProduct.MYSQL),
                                column("t").dbType("time", 0).build())
                        .fractionDigits())
                .isZero();
        assertThat(ColumnValueCodec.kind(
                                Optional.of(DatabaseProduct.POSTGRESQL),
                                column("d").dbType("date", 6).build())
                        .fractionDigits())
                .isNull();
    }

    @Test
    @DisplayName("typed values are written back as the same text as read values")
    void formatTypedValues() {
        assertThat(ColumnValueCodec.format(new BoundValue(ValueType.INTEGER, 7L)))
                .isEqualTo("7");
        assertThat(ColumnValueCodec.format(new BoundValue(ValueType.DECIMAL, new BigDecimal("1.50"))))
                .isEqualTo("1.50");
        assertThat(ColumnValueCodec.format(new BoundValue(ValueType.BOOLEAN, Boolean.TRUE)))
                .isEqualTo("true");
        assertThat(ColumnValueCodec.format(new BoundValue(ValueType.DATE, LocalDate.of(2026, 1, 2))))
                .isEqualTo("2026-01-02");
        assertThat(ColumnValueCodec.format(new BoundValue(ValueType.DATETIME, LocalDateTime.of(2026, 1, 2, 3, 4, 5))))
                .isEqualTo("2026-01-02T03:04:05");
        assertThat(ColumnValueCodec.format(new BoundValue(
                        ValueType.DATETIME_TZ, OffsetDateTime.of(2026, 1, 2, 12, 0, 0, 0, ZoneOffset.ofHours(9)))))
                .isEqualTo("2026-01-02T03:00:00+00:00");
        assertThat(ColumnValueCodec.format(
                        new BoundValue(ValueType.TIME_TZ, OffsetTime.of(10, 30, 0, 0, ZoneOffset.ofHours(9)))))
                .as("時差つきの時刻は時差のまま")
                .isEqualTo("10:30:00+09:00");
        assertThat(ColumnValueCodec.format(new BoundValue(ValueType.STRING, null)))
                .isNull();
    }

    @Test
    @DisplayName("write values are bound with typed setters and NULL keeps its SQL type")
    void bindForWrite() throws SQLException {
        PreparedStatement statement = mock(PreparedStatement.class);
        ColumnValueCodec codec = new ColumnValueCodec();
        RowDialect postgres = RowDialect.of(DatabaseProduct.POSTGRESQL);

        codec.bind(
                statement, 1, new BoundValue(ValueType.BIG_INTEGER, new BigDecimal("9223372036854775807")), postgres);
        codec.bind(
                statement, 2, new BoundValue(ValueType.TIME_TZ, OffsetTime.of(1, 0, 0, 0, ZoneOffset.UTC)), postgres);
        codec.bind(statement, 3, new BoundValue(ValueType.DATETIME_TZ, null), postgres);

        verify(statement).setBigDecimal(1, new BigDecimal("9223372036854775807"));
        verify(statement).setObject(2, OffsetTime.of(1, 0, 0, 0, ZoneOffset.UTC));
        verify(statement).setNull(3, Types.TIMESTAMP_WITH_TIMEZONE);
    }

    @Test
    @DisplayName(
            "PostgreSQL sentinels (infinity, 24:00:00, extreme offsets) are re-read as the text sent by the database")
    void postgresSentinelsAreRaw() throws SQLException {
        RowDialect postgres = RowDialect.of(DatabaseProduct.POSTGRESQL);
        ResultSet rs = mock(ResultSet.class);
        when(rs.getObject(1, LocalDateTime.class)).thenReturn(LocalDateTime.MAX);
        when(rs.getString(1)).thenReturn("infinity");
        when(rs.getObject(2, LocalDate.class)).thenReturn(LocalDate.MIN);
        when(rs.getString(2)).thenReturn("-infinity");
        when(rs.getObject(3, LocalTime.class)).thenReturn(LocalTime.MAX);
        when(rs.getString(3)).thenReturn("24:00:00");
        when(rs.getObject(4, OffsetDateTime.class)).thenReturn(OffsetDateTime.MAX);
        when(rs.getString(4)).thenReturn("infinity");
        when(rs.getObject(5, OffsetTime.class)).thenReturn(OffsetTime.MAX);
        when(rs.getString(5)).thenReturn("24:00:00+00");
        when(rs.getObject(6, LocalDateTime.class)).thenReturn(LocalDateTime.of(2026, 12, 31, 23, 59, 59, 999_999_000));

        assertThat(codec.readCell(rs, 1, ValueType.DATETIME, 100, postgres, 6))
                .isEqualTo(new CellValue.Raw("infinity"));
        assertThat(codec.readCell(rs, 2, ValueType.DATE, 100, postgres, null))
                .isEqualTo(new CellValue.Raw("-infinity"));
        assertThat(codec.readCell(rs, 3, ValueType.TIME, 100, postgres, 6)).isEqualTo(new CellValue.Raw("24:00:00"));
        assertThat(codec.readCell(rs, 4, ValueType.DATETIME_TZ, 100, postgres, 6))
                .isEqualTo(new CellValue.Raw("infinity"));
        assertThat(codec.readCell(rs, 5, ValueType.TIME_TZ, 100, postgres, 6))
                .isEqualTo(new CellValue.Raw("24:00:00+00"));
        assertThat(codec.readCell(rs, 6, ValueType.DATETIME, 100, postgres, 6))
                .as("番兵に近い正しい値は読める")
                .isEqualTo(new CellValue.Text("2026-12-31T23:59:59.999999", false));
    }

    @Test
    @DisplayName("the column digits fix the fraction of every temporal type and no digits leave it free")
    void digitsFixTheFraction() throws SQLException {
        RowDialect postgres = RowDialect.of(DatabaseProduct.POSTGRESQL);
        ResultSet rs = mock(ResultSet.class);
        when(rs.getObject(1, LocalDateTime.class)).thenReturn(LocalDateTime.of(2026, 1, 2, 3, 4, 5, 120_000_000));
        when(rs.getObject(2, OffsetDateTime.class))
                .thenReturn(OffsetDateTime.of(2026, 1, 2, 12, 4, 5, 0, ZoneOffset.ofHours(9)));

        assertThat(codec.readCell(rs, 1, ValueType.DATETIME, 100, postgres, 0))
                .isEqualTo(new CellValue.Text("2026-01-02T03:04:05", false));
        assertThat(codec.readCell(rs, 1, ValueType.DATETIME, 100, postgres, 3))
                .isEqualTo(new CellValue.Text("2026-01-02T03:04:05.120", false));
        assertThat(codec.readCell(rs, 1, ValueType.DATETIME, 100, postgres, 6))
                .isEqualTo(new CellValue.Text("2026-01-02T03:04:05.120000", false));
        assertThat(codec.readCell(rs, 1, ValueType.DATETIME, 100, postgres, null))
                .isEqualTo(new CellValue.Text("2026-01-02T03:04:05.12", false));
        assertThat(codec.readCell(rs, 2, ValueType.DATETIME_TZ, 100, postgres, 3))
                .as("時点は UTC の +00:00 で返す")
                .isEqualTo(new CellValue.Text("2026-01-02T03:04:05.000+00:00", false));
    }

    @Test
    @DisplayName("MySQL family unreadable temporal text becomes Raw and NULL stays NULL")
    void mysqlRawAndUnreadable() throws SQLException {
        RowDialect mysql = RowDialect.of(DatabaseProduct.MYSQL);
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString(1)).thenReturn("0000-00-00 00:00:00");
        when(rs.getString(2)).thenReturn("-01:00:00");
        when(rs.getString(3)).thenReturn(null);

        assertThat(codec.readCell(rs, 1, ValueType.DATETIME_TZ, 100, mysql, 0))
                .isEqualTo(new CellValue.Raw("0000-00-00 00:00:00"));
        assertThat(codec.readCell(rs, 2, ValueType.TIME, 100, mysql, 0)).isEqualTo(new CellValue.Raw("-01:00:00"));
        assertThat(codec.readCell(rs, 3, ValueType.DATETIME, 100, mysql, 0))
                .as("NULL")
                .isEqualTo(new CellValue.Text(null, false));
    }
}
