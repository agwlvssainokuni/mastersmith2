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
package cherry.mastersmith.businessdata.web;

import static cherry.mastersmith.businessdata.testsupport.BusinessDataDslFixture.column;

import cherry.mastersmith.businessdata.testsupport.BusinessDataSampleSchema;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp;
import cherry.mastersmith.businessdata.testsupport.BusinessDataTestApp.Target;
import cherry.mastersmith.businessdata.testsupport.CountingDataSource;
import cherry.mastersmith.businessdata.testsupport.CountingDataSourceConfig;
import cherry.mastersmith.dsl.domain.DslColumn;
import cherry.mastersmith.dsl.domain.DslModel;
import cherry.mastersmith.dsl.domain.DslTable;
import cherry.mastersmith.dsl.domain.FormPart;
import cherry.mastersmith.dsl.domain.OptionSource;
import cherry.mastersmith.dsl.domain.OptionSourceKind;
import cherry.mastersmith.role.domain.MainPermission;
import cherry.mastersmith.role.domain.PermissionTarget;
import cherry.mastersmith.role.domain.PermissionValues;
import cherry.mastersmith.targetdb.domain.DatabaseProduct;
import cherry.mastersmith.targetdb.testsupport.ContainerRuntimeCheck;
import cherry.mastersmith.targetdb.testsupport.SilentServer;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.system.OutputCaptureExtension;

/**
 * 対象DB とうまくいかないときの時間と code を確かめる結合テスト（読みの {@link BusinessDataReadTimeoutIT}・書きの
 * {@link BusinessDataWriteTimeoutIT}）の共通の準備と補助。テストのメソッドは持たない。
 *
 * <ul>
 *   <li>DB の種類ごとに見本のスキーマを1つ作り（対象DB のコンテナは製品ごとに1つを使い回す）、子のクラスの組が使う表・ビューを
 *       {@link #prepare(BusinessDataSampleSchema)} で足して、その表を足した DSL を作る
 *   <li>PostgreSQL の見本のスキーマの名前で、接続先だけを応答しない対象DB（{@link SilentServer}）にしたアプリと、接続を拒む番号
 *       （ホストの 1 番）へ向けたアプリを1つずつ起こし、子のクラスの組の間で使い回す。応答しない対象DB へ向けたアプリは、接続を貸す
 *       部品を数える（{@link CountingDataSourceConfig}。対象DB を待つ間に内部DB を借りていないことの確かめ）
 *   <li>時間を測る呼び出し（{@link #timed(Supplier)}）・接続先の付け替え（{@link #at(Target, String, int)}）・スキーマを FULL にした
 *       設定（{@link #schemaFull(BusinessDataSampleSchema)}）・参照のカラム（{@link #ref(String, String, String, String, String)}）・
 *       接続を数える部品（{@link #counter(BusinessDataTestApp, String)}）
 * </ul>
 *
 * <p>起こしたものは {@link #closeables} に積み、クラスの終わりに積んだのと逆の順に閉じる。子のクラスとその組で起こしたものも、ここに
 * 積む。ログの取り込み（{@link OutputCaptureExtension}）は子のクラス全体に1つで、組のテストはクラスの始めからのログを見る。
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
// 拡張の登録の順は、ログの取り込みを先、コンテナの実行環境の確かめを後にする（ExtensionOrderArchitectureTest）。
@ExtendWith({OutputCaptureExtension.class, ContainerRuntimeCheck.class})
abstract class AbstractBusinessDataTimeoutIT {

    /**
     * DB の種類ごとの環境（組の間で使い回すもの）。
     *
     * @param sample 見本のスキーマ（子のクラスの組の表・ビューを置く）
     * @param model 子のクラスの組の表を足した DSL
     */
    record Env(BusinessDataSampleSchema sample, DslModel model) {}

    /** 時間を測った応答。 */
    record Timed(HttpResponse<String> response, Duration elapsed) {}

    /** DB の種類ごとの環境。 */
    final Map<DatabaseProduct, Env> envs = new EnumMap<>(DatabaseProduct.class);

    /** クラスの終わりに閉じるもの（積んだのと逆の順に閉じる）。 */
    final List<AutoCloseable> closeables = new ArrayList<>();

    /** アプリの内部DB のファイルを置くディレクトリ（クラスに1つ）。 */
    Path dir;

    /** 応答しない対象DB へ向けたアプリ（書き込みのアカウントあり。接続を貸す部品を数える。PostgreSQL）。 */
    BusinessDataTestApp silentApp;

    /** 接続を拒む番号（ホストの 1 番）へ向けたアプリ（書き込みのアカウントあり。PostgreSQL）。 */
    BusinessDataTestApp refusedApp;

    /**
     * 見本のスキーマに、子のクラスの組が使う表・ビューを足す（管理者で流す）。
     *
     * @param sample 見本のスキーマ（起動済み）
     * @return DSL に足すテーブル・ビューの定義（見本の {@code item}・{@code other} と同じ名前なら置き換える）
     */
    abstract DslTable[] prepare(BusinessDataSampleSchema sample);

    @BeforeAll
    void start(@TempDir Path tempDir) {
        dir = tempDir;
        for (DatabaseProduct product : DatabaseProduct.values()) {
            BusinessDataSampleSchema sample = new BusinessDataSampleSchema(product);
            sample.start();
            closeables.add(sample::stop);
            envs.put(product, new Env(sample, sample.model(prepare(sample))));
        }
        Env postgres = envs.get(DatabaseProduct.POSTGRESQL);
        Target base = postgres.sample().target();
        SilentServer silent = SilentServer.start();
        closeables.add(silent);
        silentApp = BusinessDataTestApp.start(
                dir.resolve("silent"),
                at(base, "127.0.0.1", silent.port()),
                postgres.sample().writer(),
                new Class<?>[] {CountingDataSourceConfig.class});
        closeables.add(silentApp);
        silentApp.installDsl(postgres.model());
        refusedApp = BusinessDataTestApp.start(
                dir.resolve("refused"),
                at(base, base.host(), 1),
                postgres.sample().writer(),
                new Class<?>[0]);
        closeables.add(refusedApp);
        refusedApp.installDsl(postgres.model());
    }

    @AfterAll
    void stop() throws Exception {
        for (int i = closeables.size() - 1; i >= 0; i--) {
            closeables.get(i).close();
        }
    }

    /**
     * 整数のカラムの型の名前（DB の種類ごと）。
     *
     * @param sample 見本のスキーマ
     * @return 型の名前
     */
    static String integerType(BusinessDataSampleSchema sample) {
        return sample.database().product() == DatabaseProduct.POSTGRESQL ? "int4" : "int";
    }

    /**
     * 他テーブル参照（REFERENCE・選択の部品）のカラム。
     *
     * @param name カラムの名前
     * @param dbType カラムの型の名前
     * @param table 参照先
     * @param value 値のカラム
     * @param label ラベルのカラム
     * @return カラム
     */
    static DslColumn ref(String name, String dbType, String table, String value, String label) {
        return column(name)
                .dbType(dbType)
                .form(FormPart.SELECT)
                .options(new OptionSource(
                        OptionSourceKind.REFERENCE, List.of(), table, value, label, List.of(), List.of()))
                .build();
    }

    /** 接続先のホストと番号だけを変えた接続先。 */
    static Target at(Target base, String host, int port) {
        return new Target(base.product(), host, port, base.database(), base.schema(), base.user(), base.password());
    }

    /** スキーマを FULL（補助権限 CREATE・DELETE あり）にした設定。 */
    static Map<PermissionTarget, PermissionValues> schemaFull(BusinessDataSampleSchema sample) {
        Map<PermissionTarget, PermissionValues> settings = new LinkedHashMap<>();
        settings.put(PermissionTarget.schema(sample.schema()), new PermissionValues(MainPermission.FULL, true, true));
        return settings;
    }

    /**
     * アプリの接続を貸す部品（{@link CountingDataSourceConfig} で包んだもの）を返す。
     *
     * @param app アプリ
     * @param name 部品の名前（{@code dataSource}・{@code targetDataSource}・{@code targetWriteDataSource}）
     * @return 数える部品
     */
    static CountingDataSource counter(BusinessDataTestApp app, String name) {
        return (CountingDataSource) app.bean(name, DataSource.class);
    }

    /** 呼び出しの時間を測る。 */
    static Timed timed(Supplier<HttpResponse<String>> call) {
        long start = System.nanoTime();
        HttpResponse<String> response = call.get();
        return new Timed(response, Duration.ofNanos(System.nanoTime() - start));
    }
}
