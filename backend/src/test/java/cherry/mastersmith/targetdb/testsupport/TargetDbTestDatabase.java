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
package cherry.mastersmith.targetdb.testsupport;

import cherry.mastersmith.common.testsupport.TestDatabase;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.domain.SqlIdentifiers;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.EnumMap;
import java.util.HexFormat;
import java.util.Map;
import org.testcontainers.containers.JdbcDatabaseContainer;

/**
 * 対象DB の結合テストで使う、コンテナで起動した本物の DB（NFR12.1・NFR12.2、project.md の Mandated）。
 *
 * <p><b>コンテナの共有</b>: {@link #of(DatabaseProduct)} は、DB の種類ごとに JVM で1つのコンテナ（MySQL・MariaDB・PostgreSQL
 * それぞれ1つ）を返し、テストのクラスの間で使い回す（クラスごとにコンテナを起動する時間を省くため）。共有のコンテナでは
 * {@link #start()} はまだ起動していなければ起動するだけで、{@link #stop()} は何もしない（コンテナは JVM の終わりに Testcontainers の
 * Ryuk が片づける）。{@code -PitForks=N} で結合テストを N 個の JVM に分けたときは、JVM ごとに別のコンテナになる。
 *
 * <p>クラスの間の分離は、これまでどおり名前の重ならないスキーマ（MySQL・MariaDB ではデータベース）とアカウント
 * （{@link #uniqueName(String)}）で行い、クラスの終わりに消す。表を作る操作は巻き戻せないため、トランザクションの巻き戻しには頼らない。
 * サーバー全体に効く設定（{@code SET GLOBAL}・{@code ALTER DATABASE ... SET} など）を変えるテストは、変える前の値を読んで
 * クラスの終わりに戻す（{@link #queryForString(String)}）。結合テストのクラスは1つの JVM の中では順に流れる（JUnit の並列の実行は
 * 使っていない）ため、戻すまでの間にほかのクラスが同じコンテナを使うことはない。
 *
 * <p>DB を止めること自体を確かめるテスト（「止めた DB」）は、共有のコンテナを止めるとほかのクラスに響くため、
 * {@link #dedicated(DatabaseProduct)} でそのクラスだけのコンテナを使う。こちらは従来どおり {@link #stop()} でコンテナを止める。
 *
 * <p>管理者のパスワードはコンテナごとに1回だけ乱数で作り（共有のコンテナでは JVM で1回）、読み取りのアカウントのパスワードも
 * 実行のたびに乱数で作る（コードに固定の値を書かない）。
 */
public abstract class TargetDbTestDatabase {

    private static final SecureRandom RANDOM = new SecureRandom();

    /** 種類ごとの共有のテストの DB（JVM で1つずつ。最初に求められたときに作る）。 */
    private static final Map<DatabaseProduct, TargetDbTestDatabase> SHARED = new EnumMap<>(DatabaseProduct.class);

    /** 管理者のパスワード（コンテナごとに1回だけ作る乱数）。 */
    protected final String adminPassword = TestDatabase.randomSecret();

    /** 共有のコンテナか（共有なら {@link #stop()} で止めない）。 */
    private final boolean shared;

    /**
     * 作る。
     *
     * @param shared 共有のコンテナか
     */
    TargetDbTestDatabase(boolean shared) {
        this.shared = shared;
    }

    /**
     * 種類ごとに JVM で共有するテストの DB を返す（まだ起動していないことがある。{@link #start()} で起動する）。
     * {@link #stop()} を呼んでもコンテナは止まらない。
     *
     * @param product DB の種類
     * @return 共有のテストの DB
     */
    public static TargetDbTestDatabase of(DatabaseProduct product) {
        synchronized (SHARED) {
            return SHARED.computeIfAbsent(product, p -> create(p, true));
        }
    }

    /**
     * そのテストだけのコンテナを持つテストの DB を作る（まだ起動しない）。DB を止めるテストなど、共有のコンテナでは
     * ほかのクラスに響く場合に使う。{@link #stop()} でコンテナを止める。
     *
     * @param product DB の種類
     * @return 専用のテストの DB
     */
    public static TargetDbTestDatabase dedicated(DatabaseProduct product) {
        return create(product, false);
    }

    private static TargetDbTestDatabase create(DatabaseProduct product, boolean shared) {
        return switch (product) {
            case MYSQL, MARIADB -> new MysqlFamilyTestDatabase(product, shared);
            case POSTGRESQL -> new PostgresTestDatabase(shared);
        };
    }

    /**
     * 名前の重ならない名前（接頭辞＋16進数8桁）を作る。
     *
     * @param prefix 接頭辞（英数字と {@code _}）
     * @return 名前
     */
    public static String uniqueName(String prefix) {
        byte[] bytes = new byte[4];
        RANDOM.nextBytes(bytes);
        return prefix + HexFormat.of().formatHex(bytes);
    }

    /**
     * DB の種類を返す。
     *
     * @return 種類
     */
    public abstract DatabaseProduct product();

    /**
     * コンテナを返す。
     *
     * @return コンテナ
     */
    protected abstract JdbcDatabaseContainer<?> container();

    /** コンテナを起動する（起動済みなら何もしない）。 */
    public synchronized void start() {
        if (!container().isRunning()) {
            container().start();
        }
    }

    /**
     * コンテナを止める。共有のコンテナ（{@link #of(DatabaseProduct)}）では何もしない（ほかのクラスが使い続けるため）。
     * 「止めた DB」を作るときは {@link #dedicated(DatabaseProduct)} のものを止める。
     */
    public synchronized void stop() {
        if (!shared) {
            container().stop();
        }
    }

    /**
     * 共有のコンテナか（{@link #of(DatabaseProduct)} で得たものか）を返す。
     *
     * @return 共有なら {@code true}
     */
    public boolean shared() {
        return shared;
    }

    /**
     * アプリから接続するホストを返す。
     *
     * @return ホスト
     */
    public String host() {
        return container().getHost();
    }

    /**
     * アプリから接続する番号を返す。
     *
     * @return 番号
     */
    public abstract int port();

    /**
     * アプリの設定の {@code database} の項目に入れる値を返す。
     *
     * @param schema 読むスキーマ
     * @return DB の名前（MySQL・MariaDB はスキーマと同じ）
     */
    public abstract String connectDatabase(String schema);

    /**
     * 管理者で接続する。
     *
     * @return 接続
     * @throws SQLException 接続の失敗
     */
    public Connection admin() throws SQLException {
        return DriverManager.getConnection(container().getJdbcUrl(), adminUser(), adminPassword);
    }

    /**
     * 管理者のユーザー名を返す。
     *
     * @return ユーザー名
     */
    protected abstract String adminUser();

    /**
     * 指定したアカウントで、スキーマを読むための接続を作る。
     *
     * @param schema スキーマ
     * @param user ユーザー名
     * @param password パスワード
     * @return 接続
     * @throws SQLException 接続の失敗
     */
    public abstract Connection connect(String schema, String user, String password) throws SQLException;

    /**
     * 識別子を種類に合った引用符で囲む（テストの DDL を組み立てるため）。
     *
     * @param identifier 識別子
     * @return 囲んだ識別子
     */
    public String q(String identifier) {
        return SqlIdentifiers.quote(product(), identifier);
    }

    /**
     * 管理者で SQL を順に実行する。
     *
     * @param sql SQL
     */
    public void execute(String... sql) {
        try (Connection connection = admin();
                Statement statement = connection.createStatement()) {
            for (String each : sql) {
                statement.execute(each);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("テストの準備の SQL に失敗しました", e);
        }
    }

    /**
     * 管理者で問い合わせ、最初の行の最初の列を文字で返す（サーバー全体の設定を変える前の値を読んで、後で戻すため）。
     *
     * @param sql 問い合わせ
     * @return 値（{@code NULL} なら {@code null}）
     */
    public String queryForString(String sql) {
        try (Connection connection = admin();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new IllegalStateException("テストの問い合わせの結果がありません");
            }
            return resultSet.getString(1);
        } catch (SQLException e) {
            throw new IllegalStateException("テストの問い合わせに失敗しました", e);
        }
    }

    /**
     * 空のスキーマを作る。
     *
     * @param schema スキーマ
     */
    public abstract void createSchema(String schema);

    /**
     * スキーマを中のものごと消す。
     *
     * @param schema スキーマ
     */
    public abstract void dropSchema(String schema);

    /**
     * スキーマの読み取りの権限だけを持つアカウントを作る（スキーマの表・ビューを作った後に呼ぶ）。
     *
     * @param user ユーザー名
     * @param password パスワード
     * @param schema スキーマ
     */
    public abstract void createReadOnlyAccount(String user, String password, String schema);

    /**
     * スキーマの行の操作（{@code SELECT}・{@code INSERT}・{@code UPDATE}・{@code DELETE}）だけを持つ書き込みのアカウントを作る
     * （Intent 261016-business-data-views の U2。DDL を与えない。PostgreSQL は sequence の USAGE も与える）。スキーマの表を作った後に
     * 呼ぶ。
     *
     * @param user ユーザー名
     * @param password パスワード
     * @param schema スキーマ
     */
    public abstract void createWriterAccount(String user, String password, String schema);

    /**
     * アカウントを消す。
     *
     * @param user ユーザー名
     */
    public abstract void dropAccount(String user);

    /**
     * 標準のテストの表・ビュー・外部キー・コメント・記号を含む名前を作る（{@link TargetDbFixture}）。
     *
     * @param schema 読むスキーマ
     * @param otherSchema 別のスキーマ（外部キーの参照先の表を置く）
     */
    public abstract void createStandardFixture(String schema, String otherSchema);
}
