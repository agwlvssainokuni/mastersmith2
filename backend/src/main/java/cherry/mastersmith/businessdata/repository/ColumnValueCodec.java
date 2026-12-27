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

import cherry.mastersmith.businessdata.domain.BoundValue;
import cherry.mastersmith.businessdata.domain.ColumnAccess;
import cherry.mastersmith.businessdata.domain.ColumnKind;
import cherry.mastersmith.businessdata.domain.ColumnValueReader;
import cherry.mastersmith.businessdata.domain.ValueType;
import cherry.mastersmith.dsl.domain.DslColumn;
import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import java.math.BigDecimal;
import java.math.BigInteger;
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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * DB の型と受け渡しの型の対応・要求の文字を型として読む・型ごとのセッター・結果の値を文字にする、の1か所（BR4.7・BR6.2・BR7.1〜
 * BR7.3・BR7.6・BR7.8、NFR3.3、NFR 設計の F3: A・レビュー R-02）。U2 も同じ部品を使う。
 *
 * <p>Spring の部品にしない（{@code TraceAspect} が引数の要求の値を TRACE に出さないように）。読み取りと変換の非検査の例外は
 * メソッドの中で受けて結果の型にし、外へ出さない。
 */
public final class ColumnValueCodec implements ColumnValueReader {

    /** 一覧の値の文字数の上限（コードポイント。NFR2.5）。 */
    public static final int LIST_TEXT_LIMIT = 100;

    /** 詳細の値の文字数の上限（コードポイント。NFR2.5）。 */
    public static final int DETAIL_TEXT_LIMIT = 10_000;

    private static final Set<String> STRING_TYPES = Set.of(
            "char",
            "varchar",
            "nchar",
            "nvarchar",
            "bpchar",
            "character",
            "character varying",
            "text",
            "tinytext",
            "mediumtext",
            "longtext",
            "clob");

    private static final Set<String> INTEGER_TYPES =
            Set.of("tinyint", "smallint", "mediumint", "int", "integer", "int2", "int4");

    private static final Set<String> BIG_INTEGER_TYPES = Set.of("bigint", "int8");

    private static final Set<String> DECIMAL_TYPES = Set.of(
            "decimal", "dec", "fixed", "numeric", "float", "double", "double precision", "real", "float4", "float8");

    private static final Set<String> BOOLEAN_TYPES = Set.of("bool", "boolean");

    private static final Set<String> BINARY_TYPES =
            Set.of("binary", "varbinary", "tinyblob", "blob", "mediumblob", "longblob", "bytea");

    /** MySQL・MariaDB の空間の型（BINARY と同じ扱い。F3: A）。 */
    private static final Set<String> SPATIAL_TYPES = Set.of(
            "geometry",
            "point",
            "linestring",
            "polygon",
            "multipoint",
            "multilinestring",
            "multipolygon",
            "geometrycollection",
            "geomcollection");

    /** 整数の型ごとの値の範囲（符号なしの型も受け付けるよう、符号つきの下限と符号なしの上限の和）。 */
    private static final Map<String, long[]> INTEGER_RANGES = Map.of(
            "tinyint", new long[] {-128L, 255L},
            "smallint", new long[] {-32_768L, 65_535L},
            "int2", new long[] {-32_768L, 32_767L},
            "mediumint", new long[] {-8_388_608L, 16_777_215L},
            "int", new long[] {Integer.MIN_VALUE, 4_294_967_295L},
            "integer", new long[] {Integer.MIN_VALUE, 4_294_967_295L},
            "int4", new long[] {Integer.MIN_VALUE, Integer.MAX_VALUE});

    /** 符号なしの整数の型ごとの値の範囲（型の名前に {@code unsigned} を含むとき。下限は 0）。 */
    private static final Map<String, long[]> UNSIGNED_INTEGER_RANGES = Map.of(
            "tinyint", new long[] {0L, 255L},
            "smallint", new long[] {0L, 65_535L},
            "mediumint", new long[] {0L, 16_777_215L},
            "int", new long[] {0L, 4_294_967_295L},
            "integer", new long[] {0L, 4_294_967_295L});

    private static final BigInteger BIG_INTEGER_MIN = BigInteger.valueOf(Long.MIN_VALUE);

    private static final BigInteger BIG_INTEGER_MAX = new BigInteger("18446744073709551615");

    /** 符号つきの 64 ビットの整数の上限（PostgreSQL の int8）。 */
    private static final BigInteger BIG_INTEGER_SIGNED_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    /** 符号なしが無い PostgreSQL の 64 ビットの整数の型の名前。 */
    private static final String POSTGRES_BIG_INTEGER = "int8";

    private static final Pattern INTEGER_TEXT = Pattern.compile("[+-]?[0-9]+");

    private static final Pattern DECIMAL_TEXT = Pattern.compile("[+-]?([0-9]+(\\.[0-9]*)?|\\.[0-9]+)");

    /** PostgreSQL の日時・時刻の型（基の部分で引く。MySQL・MariaDB の名前とは同じ名前でも型が違う）。 */
    private static final Map<String, ValueType> POSTGRES_TEMPORAL_TYPES = Map.of(
            "timestamptz", ValueType.DATETIME_TZ,
            "timestamp with time zone", ValueType.DATETIME_TZ,
            "timestamp", ValueType.DATETIME,
            "timestamp without time zone", ValueType.DATETIME,
            "timetz", ValueType.TIME_TZ,
            "time with time zone", ValueType.TIME_TZ,
            "time without time zone", ValueType.TIME);

    private static final DateTimeFormatter TIME = new DateTimeFormatterBuilder()
            .appendPattern("HH:mm:ss")
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .optionalEnd()
            .toFormatter(Locale.ROOT);

    private static final DateTimeFormatter DATE_TIME = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)
            .appendLiteral('T')
            .append(TIME)
            .toFormatter(Locale.ROOT);

    private static final DateTimeFormatter DATE_TIME_UTC = new DateTimeFormatterBuilder()
            .append(DATE_TIME)
            .appendOffset("+HH:MM", "+00:00")
            .toFormatter(Locale.ROOT);

    private static final DateTimeFormatter TIME_UTC = new DateTimeFormatterBuilder()
            .append(TIME)
            .appendOffset("+HH:MM", "+00:00")
            .toFormatter(Locale.ROOT);

    /**
     * DB の種類と DSL のカラムから、受け渡しの型を決める（BR7.1、F3: A）。DB の種類が分からないときは、3種類のどれかで BINARY なら
     * BINARY、3種類で同じならその型、違えば OTHER にする（狭める向き）。
     */
    public static ValueType valueType(Optional<DatabaseProduct> product, DslColumn column) {
        if (product.isPresent()) {
            return valueType(product.get(), column);
        }
        Set<ValueType> types = EnumSet.noneOf(ValueType.class);
        for (DatabaseProduct each : DatabaseProduct.values()) {
            types.add(valueType(each, column));
        }
        if (types.contains(ValueType.BINARY)) {
            return ValueType.BINARY;
        }
        return types.size() == 1 ? types.iterator().next() : ValueType.OTHER;
    }

    /** DB の種類と DSL のカラムから、受け渡しの型と完全一致に使えるかを決める（BR7.1・BR7.9）。 */
    public static ColumnKind kind(Optional<DatabaseProduct> product, DslColumn column) {
        ValueType type = valueType(product, column);
        return new ColumnKind(
                type,
                RowDialect.equalsSupported(product, column.dbType().name()),
                fractionDigits(product, column, type));
    }

    /**
     * 日時・時刻の型の秒の端数の桁の上限を決める。型の名前の {@code (n)} → DSL の精度の順で、結果のセルの書式と同じ 0〜6（3種類の DB
     * が持てる桁）に収める（{@link TemporalCells#clampDigits}）。どちらも無い列と、秒の端数を持たない型は null（端数の桁を確かめない）。
     * DB の種類（{@code product}）の既定の桁は当てないため、DB の種類によらない。
     */
    static Integer fractionDigits(Optional<DatabaseProduct> product, DslColumn column, ValueType type) {
        if (!type.fractionalSeconds()) {
            return null;
        }
        Integer digits = DbTypeName.of(column.dbType().name()).sizeInName();
        if (digits == null) {
            digits = column.dbType().precision();
        }
        return digits == null ? null : TemporalCells.clampDigits(digits);
    }

    /** 型として読んだ値を、結果の値と同じ形の文字にする（U2 の作成した主キーの応答・監査に使う）。 */
    public static String format(BoundValue value) {
        Object raw = value.value();
        if (raw == null) {
            return null;
        }
        return switch (value.valueType()) {
            case STRING, OTHER -> (String) raw;
            case INTEGER -> Long.toString((Long) raw);
            case BIG_INTEGER, DECIMAL -> ((BigDecimal) raw).toPlainString();
            case BOOLEAN -> Boolean.toString((Boolean) raw);
            case DATE -> DateTimeFormatter.ISO_LOCAL_DATE.format((LocalDate) raw);
            case DATETIME -> DATE_TIME.format((LocalDateTime) raw);
            case TIME -> TIME.format((LocalTime) raw);
            case DATETIME_TZ -> DATE_TIME_UTC.format(((OffsetDateTime) raw).withOffsetSameInstant(ZoneOffset.UTC));
            case TIME_TZ -> TIME_UTC.format((OffsetTime) raw);
            case BINARY -> throw new IllegalArgumentException("BINARY の値は文字にしません");
        };
    }

    /**
     * DB の種類が分かるときの受け渡しの型。真偽値の名前 → DB の種類に固有の名前 → 共通の名前の順に当てる（MySQL・MariaDB の
     * {@code timestamp} は時差つき、PostgreSQL の {@code timestamp} は時差なしのように、同じ名前でも DB の種類で型が違うため）。
     *
     * <p>MySQL・MariaDB の {@code tinyint(1)} は BOOLEAN。既定の DSL の生成は型の名前に {@code DATA_TYPE}（{@code tinyint}）だけを
     * 写し {@code (1)} を落とすため、フォーム部品が checkbox・switch の {@code tinyint} も BOOLEAN とする。
     */
    static ValueType valueType(DatabaseProduct product, DslColumn column) {
        DbTypeName name = DbTypeName.of(column.dbType().name());
        if (BOOLEAN_TYPES.contains(name.base())) {
            return ValueType.BOOLEAN;
        }
        ValueType specific = product == DatabaseProduct.POSTGRESQL
                ? POSTGRES_TEMPORAL_TYPES.get(name.base())
                : mysqlFamilyType(name, column);
        return specific != null ? specific : commonType(name);
    }

    /** MySQL・MariaDB に固有の型（語で引く）。当たらなければ null。 */
    private static ValueType mysqlFamilyType(DbTypeName name, DslColumn column) {
        return switch (name.word()) {
            case "tinyint" -> name.tinyintOne() || isToggle(column.formPart()) ? ValueType.BOOLEAN : null;
            case "bit" -> bitLength(name, column) == 1 ? ValueType.BOOLEAN : ValueType.BINARY;
            case "timestamp" -> ValueType.DATETIME_TZ;
            case "datetime" -> ValueType.DATETIME;
            default -> SPATIAL_TYPES.contains(name.word()) ? ValueType.BINARY : null;
        };
    }

    private static boolean isToggle(FormPart formPart) {
        return formPart == FormPart.CHECKBOX || formPart == FormPart.SWITCH;
    }

    /** 3種類の DB に共通の名前の型。この順に当て、どれにも当たらなければ OTHER。 */
    private static ValueType commonType(DbTypeName name) {
        String base = name.base();
        String word = name.word();
        if (STRING_TYPES.contains(base)) {
            return ValueType.STRING;
        }
        if (INTEGER_TYPES.contains(word)) {
            return ValueType.INTEGER;
        }
        if (BIG_INTEGER_TYPES.contains(word)) {
            return ValueType.BIG_INTEGER;
        }
        if (DECIMAL_TYPES.contains(base) || DECIMAL_TYPES.contains(word)) {
            return ValueType.DECIMAL;
        }
        if (base.equals("date")) {
            return ValueType.DATE;
        }
        if (base.equals("time")) {
            return ValueType.TIME;
        }
        if (BINARY_TYPES.contains(base)) {
            return ValueType.BINARY;
        }
        return ValueType.OTHER;
    }

    /** {@code bit} の長さ（名前の {@code (n)}・精度・長さの順。どれも無ければ MySQL の既定の 1）。 */
    private static int bitLength(DbTypeName name, DslColumn column) {
        Integer inName = name.bitLength();
        if (inName != null) {
            return inName;
        }
        if (column.dbType().precision() != null) {
            return column.dbType().precision();
        }
        if (column.dbType().length() != null) {
            return column.dbType().length();
        }
        return 1;
    }

    /**
     * 要求の文字をカラムの型として読む。読めない値・桁あふれは空。時差つきの型はオフセットが無ければ UTC、
     * {@code Z}・{@code ±hh:mm} も受け付けて UTC にそろえる。
     */
    @Override
    public Optional<BoundValue> read(ColumnAccess column, String text) {
        if (text == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(parse(column.valueType(), DbTypeName.of(column.dbTypeName()), text));
        } catch (RuntimeException e) {
            // 読めない値（NumberFormatException・DateTimeParseException・ArithmeticException など）は入力の誤りとして空にする。
            return Optional.empty();
        }
    }

    private static BoundValue parse(ValueType type, DbTypeName name, String text) {
        return switch (type) {
            case STRING, OTHER -> new BoundValue(type, text);
            case INTEGER -> parseInteger(name, text);
            case BIG_INTEGER -> parseBigInteger(name, text);
            case DECIMAL -> DECIMAL_TEXT.matcher(text).matches() ? new BoundValue(type, new BigDecimal(text)) : null;
            case BOOLEAN -> parseBoolean(text);
            case DATE -> new BoundValue(type, LocalDate.parse(text));
            case DATETIME -> new BoundValue(type, LocalDateTime.parse(text));
            case TIME -> new BoundValue(type, LocalTime.parse(text));
            case DATETIME_TZ -> new BoundValue(type, parseDateTimeTz(text));
            case TIME_TZ -> new BoundValue(type, parseTimeTz(text));
            case BINARY -> null;
        };
    }

    private static BoundValue parseInteger(DbTypeName name, String text) {
        if (!INTEGER_TEXT.matcher(text).matches()) {
            return null;
        }
        long value = Long.parseLong(text);
        String word = name.word();
        // 型の名前に unsigned を含むときだけ符号なしの範囲（下限 0）で厳しく判定する。含まない名前は、DSL の型の名前に符号の情報が
        // 無い既存の DSL（符号なしの列も int）を壊さないよう、従来の「符号つきの下限と符号なしの上限の和」のまま（FR3.1、計画の R-08 案 A）。
        long[] range = (name.unsigned() ? UNSIGNED_INTEGER_RANGES : INTEGER_RANGES).get(word);
        if (range == null) {
            range = INTEGER_RANGES.get(word);
        }
        if (range != null && (value < range[0] || value > range[1])) {
            return null;
        }
        return new BoundValue(ValueType.INTEGER, value);
    }

    private static BoundValue parseBigInteger(DbTypeName name, String text) {
        if (!INTEGER_TEXT.matcher(text).matches()) {
            return null;
        }
        BigInteger value = new BigInteger(text);
        // PostgreSQL の int8 には符号なしが無いため、符号つきの上限を当てる。MySQL・MariaDB の bigint は、DSL の型の
        // 名前から符号なしかが分からないため、符号つきの下限と符号なしの上限の和のまま。
        BigInteger max = POSTGRES_BIG_INTEGER.equals(name.base()) ? BIG_INTEGER_SIGNED_MAX : BIG_INTEGER_MAX;
        // 型の名前に unsigned を含むときは下限を 0 にする。
        BigInteger min = name.unsigned() ? BigInteger.ZERO : BIG_INTEGER_MIN;
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            return null;
        }
        return new BoundValue(ValueType.BIG_INTEGER, new BigDecimal(value));
    }

    private static BoundValue parseBoolean(String text) {
        if (text.equals("true")) {
            return new BoundValue(ValueType.BOOLEAN, Boolean.TRUE);
        }
        if (text.equals("false")) {
            return new BoundValue(ValueType.BOOLEAN, Boolean.FALSE);
        }
        return null;
    }

    private static OffsetDateTime parseDateTimeTz(String text) {
        boolean hasOffset = text.endsWith("Z") || text.endsWith("z") || text.matches(".*[+-][0-9]{2}:[0-9]{2}$");
        OffsetDateTime value = hasOffset
                ? OffsetDateTime.parse(text.replace('z', 'Z'))
                : LocalDateTime.parse(text).atOffset(ZoneOffset.UTC);
        return value.withOffsetSameInstant(ZoneOffset.UTC);
    }

    private static OffsetTime parseTimeTz(String text) {
        boolean hasOffset = text.endsWith("Z") || text.endsWith("z") || text.matches(".*[+-][0-9]{2}:[0-9]{2}$");
        // 時差つきの文字は時差のまま保持し、時差の無い文字は UTC とみなす。
        return hasOffset
                ? OffsetTime.parse(text.replace('z', 'Z'))
                : LocalTime.parse(text).atOffset(ZoneOffset.UTC);
    }

    /**
     * 型として読んだ値を、型ごとのセッターでバインドする（BR7.8。OTHER と時差つきの日時は方言に任せる）。
     *
     * @throws SQLException バインドの失敗
     */
    public void bind(PreparedStatement statement, int index, BoundValue value, RowDialect dialect) throws SQLException {
        Object raw = value.value();
        if (raw == null) {
            statement.setNull(index, sqlType(value.valueType()));
            return;
        }
        switch (value.valueType()) {
            case STRING -> statement.setString(index, (String) raw);
            case INTEGER -> statement.setLong(index, (Long) raw);
            case BIG_INTEGER, DECIMAL -> statement.setBigDecimal(index, (BigDecimal) raw);
            case BOOLEAN -> statement.setBoolean(index, (Boolean) raw);
            case DATE, DATETIME, TIME, TIME_TZ -> statement.setObject(index, raw);
            case DATETIME_TZ -> dialect.bindDateTimeTz(statement, index, (OffsetDateTime) raw);
            case OTHER -> dialect.bindOther(statement, index, (String) raw);
            case BINARY -> throw new IllegalArgumentException("BINARY の値はバインドしません");
        }
    }

    private static int sqlType(ValueType type) {
        return switch (type) {
            case STRING -> Types.VARCHAR;
            case INTEGER -> Types.BIGINT;
            case BIG_INTEGER, DECIMAL -> Types.NUMERIC;
            case BOOLEAN -> Types.BOOLEAN;
            case DATE -> Types.DATE;
            case DATETIME -> Types.TIMESTAMP;
            case TIME -> Types.TIME;
            case DATETIME_TZ -> Types.TIMESTAMP_WITH_TIMEZONE;
            case TIME_TZ -> Types.TIME_WITH_TIMEZONE;
            case BINARY, OTHER -> Types.OTHER;
        };
    }

    /**
     * 結果の値を読み、文字にする。STRING と OTHER は、上限の文字数（コードポイント）を超えたら先頭の上限の分
     * だけにして切った印を付ける。型の変換の非検査の例外は {@link CellValue.Unreadable} にする（例外を外へ出さない）。
     *
     * @throws SQLException 読み取りの失敗（時間切れ・接続の失敗を含む）
     */
    public CellValue readCell(
            ResultSet resultSet, int index, ValueType type, int limit, RowDialect dialect, Integer digits)
            throws SQLException {
        try {
            return switch (type) {
                case STRING, OTHER -> truncate(resultSet.getString(index), limit);
                case INTEGER -> {
                    long value = resultSet.getLong(index);
                    yield new CellValue.Text(resultSet.wasNull() ? null : Long.toString(value), false);
                }
                case BIG_INTEGER, DECIMAL -> {
                    BigDecimal value = resultSet.getBigDecimal(index);
                    yield new CellValue.Text(value == null ? null : value.toPlainString(), false);
                }
                case BOOLEAN -> {
                    if (dialect.readsBooleanAsInteger()) {
                        yield readBooleanAsInteger(resultSet, index);
                    }
                    boolean value = resultSet.getBoolean(index);
                    yield new CellValue.Text(resultSet.wasNull() ? null : Boolean.toString(value), false);
                }
                case DATE ->
                    readTemporal(
                            resultSet,
                            index,
                            dialect,
                            TemporalCells::readDateText,
                            LocalDate.class,
                            TemporalCells::formatDate);
                case DATETIME ->
                    readTemporal(
                            resultSet,
                            index,
                            dialect,
                            text -> TemporalCells.readDateTimeText(text, digits),
                            LocalDateTime.class,
                            value -> TemporalCells.formatDateTime(value, digits));
                case TIME ->
                    readTemporal(
                            resultSet,
                            index,
                            dialect,
                            text -> TemporalCells.readTimeText(text, digits),
                            LocalTime.class,
                            value -> TemporalCells.formatTime(value, digits));
                case DATETIME_TZ -> {
                    if (dialect.readsTemporalAsText()) {
                        yield TemporalCells.readDateTimeTzText(resultSet.getString(index), digits);
                    }
                    OffsetDateTime value = dialect.readDateTimeTz(resultSet, index);
                    yield new CellValue.Text(
                            value == null ? null : TemporalCells.formatDateTimeTz(value, digits), false);
                }
                // 時差は DB の値のまま付ける（UTC に直さない。BR3.6）。文字で読む方言でも型付きで読む。
                case TIME_TZ ->
                    readTyped(
                            resultSet,
                            index,
                            dialect,
                            OffsetTime.class,
                            value -> TemporalCells.formatTimeTz(value, digits));
                case BINARY -> throw new IllegalArgumentException("BINARY の値は読みません");
            };
        } catch (RuntimeException e) {
            if (type.temporal()) {
                // 日時・時刻の型として読めない値は、そのセルだけ DB が送った文字のまま返す。
                return TemporalCells.raw(resultSet.getString(index));
            }
            return new CellValue.Unreadable(e.getClass().getName());
        }
    }

    /**
     * 日付・日時・時刻を読む。文字で読む方言は DB が送った文字を {@code fromText} で読み、ほかは型付きで読む（{@link #readTyped}）。
     *
     * @throws SQLException 読み取りの失敗
     */
    private static <T> CellValue readTemporal(
            ResultSet resultSet,
            int index,
            RowDialect dialect,
            Function<String, CellValue> fromText,
            Class<T> javaType,
            Function<T, String> format)
            throws SQLException {
        if (dialect.readsTemporalAsText()) {
            return fromText.apply(resultSet.getString(index));
        }
        return readTyped(resultSet, index, dialect, javaType, format);
    }

    /**
     * 日付・日時・時刻を型付きで読む。NULL は値の無い文字、読めない値の番兵は DB が送った文字のまま（{@link TemporalCells#raw}）、
     * ほかは {@code format} で文字にする。
     *
     * @throws SQLException 読み取りの失敗
     */
    private static <T> CellValue readTyped(
            ResultSet resultSet, int index, RowDialect dialect, Class<T> javaType, Function<T, String> format)
            throws SQLException {
        T value = resultSet.getObject(index, javaType);
        if (value == null) {
            return new CellValue.Text(null, false);
        }
        if (dialect.isUnreadableSentinel(value)) {
            return TemporalCells.raw(resultSet.getString(index));
        }
        return new CellValue.Text(format.apply(value), false);
    }

    /**
     * 結果の値を読み、文字にする。桁を固定しない呼び出し（{@link #readCell(ResultSet, int, ValueType, int, RowDialect, Integer)} の
     * {@code digits} が null）。
     *
     * @throws SQLException 読み取りの失敗
     */
    public CellValue readCell(ResultSet resultSet, int index, ValueType type, int limit, RowDialect dialect)
            throws SQLException {
        return readCell(resultSet, index, type, limit, dialect, null);
    }

    /**
     * 真偽値を整数として読む。0 は false、1 は true、それ以外の値は読めない値（{@link IllegalStateException}。呼び出しが
     * {@link CellValue.Unreadable} にする）。値は例外に入れない。
     */
    private static CellValue readBooleanAsInteger(ResultSet resultSet, int index) throws SQLException {
        long value = resultSet.getLong(index);
        if (resultSet.wasNull()) {
            return new CellValue.Text(null, false);
        }
        if (value != 0L && value != 1L) {
            throw new IllegalStateException("真偽値として読めない値です");
        }
        return new CellValue.Text(Boolean.toString(value == 1L), false);
    }

    /**
     * MySQL・MariaDB が文字で送る日時（{@code 2026-03-08 02:30:00.123456}）を読む。区切りの空白と ISO の {@code T} の両方を受け付ける。
     * ゼロの日時・範囲の外の値は {@code DateTimeParseException}。
     */
    static LocalDateTime parseLocalDateTime(String text) {
        return TemporalCells.parseLocalDateTime(text);
    }

    /** 文字を上限のコードポイントで切る（BR7.6）。 */
    static CellValue.Text truncate(String value, int limit) {
        if (value == null || value.length() <= limit || value.codePointCount(0, value.length()) <= limit) {
            return new CellValue.Text(value, false);
        }
        return new CellValue.Text(value.substring(0, value.offsetByCodePoints(0, limit)), true);
    }
}
