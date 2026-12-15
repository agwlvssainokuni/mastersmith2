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
package cherry.mastersmith.common.testsupport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.test.context.ContextConfigurationAttributes;
import org.springframework.test.context.ContextCustomizer;
import org.springframework.test.context.ContextCustomizerFactory;
import org.springframework.test.context.MergedContextConfiguration;
import org.springframework.util.ClassUtils;

/**
 * 結合テストのクラスごとに、一時ディレクトリの組み込みの H2（ファイル保存）を内部DB にする仕組み（{@link InternalDbSpringBootTest}
 * が使う）。
 *
 * <p>これまで各クラスに書いていた {@code @TempDir static Path} と {@code @DynamicPropertySource}（{@link
 * TestDatabase#register}）の組と同じ働きをする。
 *
 * <ul>
 *   <li>Spring の起動の文脈の設定に、外側のテストのクラス（{@code @Nested} のクラスは外側のクラス）ごとの印を入れる。クラスごとに
 *       別の内部DB を使うため、文脈の使い回しの範囲はこれまでと同じ（クラスごとに1つ。{@code @Nested} のクラスは外側と同じ内部DB）。
 *   <li>一時ディレクトリは文脈を作るときに作り、外側のクラスのテストがすべて終わったら消す（{@code @TempDir} と同じ時点）。
 * </ul>
 */
public final class IsolatedInternalDatabase {

    /** 外側のテストのクラスごとの、内部DB のファイルを置く一時ディレクトリ。 */
    private static final ConcurrentMap<Class<?>, Path> DIRECTORIES = new ConcurrentHashMap<>();

    /** 文脈に足す設定の置き場の名前。 */
    private static final String PROPERTY_SOURCE_NAME = "Isolated internal database";

    private IsolatedInternalDatabase() {}

    /**
     * {@code @Nested} のクラスなら外側のクラスを、そうでなければそのクラスを返す。
     *
     * @param testClass テストのクラス
     * @return 内部DB を分ける単位のクラス
     */
    static Class<?> ownerOf(Class<?> testClass) {
        Class<?> current = testClass;
        while (ClassUtils.isInnerClass(current)) {
            current = current.getEnclosingClass();
        }
        return current;
    }

    private static Path directoryOf(Class<?> owner) {
        return DIRECTORIES.computeIfAbsent(owner, key -> {
            try {
                return Files.createTempDirectory("mastersmith-it-");
            } catch (IOException e) {
                throw new UncheckedIOException("内部DB の一時ディレクトリを作れませんでした: " + key.getName(), e);
            }
        });
    }

    private static void deleteRecursively(Path dir) throws IOException {
        try (Stream<Path> paths = Files.walk(dir)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }

    /** 外側のテストのクラスごとに内部DB の接続先を設定する、Spring の起動の文脈の設定の工場。 */
    public static final class CustomizerFactory implements ContextCustomizerFactory {

        @Override
        public ContextCustomizer createContextCustomizer(
                Class<?> testClass, List<ContextConfigurationAttributes> configAttributes) {
            return new Customizer(ownerOf(testClass));
        }
    }

    /**
     * 内部DB の接続先を、外側のテストのクラスの一時ディレクトリの H2 のファイルにする設定。外側のクラスで等しさを決めるため、文脈の
     * 使い回しの鍵がクラスごとに分かれる。
     *
     * @param owner 外側のテストのクラス
     */
    record Customizer(Class<?> owner) implements ContextCustomizer {

        @Override
        public void customizeContext(ConfigurableApplicationContext context, MergedContextConfiguration mergedConfig) {
            String url = TestDatabase.url(directoryOf(owner));
            context.getEnvironment()
                    .getPropertySources()
                    .addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, Map.of("spring.datasource.url", url)));
        }
    }

    /** 外側のテストのクラスのテストがすべて終わったら、そのクラスの一時ディレクトリを消す JUnit の拡張。 */
    public static final class Cleanup implements AfterAllCallback {

        @Override
        public void afterAll(ExtensionContext context) throws IOException {
            Class<?> testClass = context.getRequiredTestClass();
            if (ownerOf(testClass) != testClass) {
                return;
            }
            Path dir = DIRECTORIES.remove(testClass);
            if (dir != null) {
                deleteRecursively(dir);
            }
        }
    }
}
