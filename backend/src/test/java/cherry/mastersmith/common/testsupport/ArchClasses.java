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

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

/**
 * 構造の検査（ArchUnit）が読み込むクラスを、JVM で1回だけ読み込んで共有する部品（2巡目 段1）。
 *
 * <p>全体の {@code ArchitectureTest}・{@code ApiAccessArchitectureTest} と、機能ごとの {@code *BoundaryArchitectureTest} は、どれも
 * 同じ形（{@code cherry.mastersmith} の本番のクラス、テストのクラスを除く）でクラスを読み込んでいた。クラスごとに読み込むと、読み込みの
 * 時間がクラスの数だけかかり、読み込んだ結果をクラスごとに静的に持つためヒープも圧迫する（{@code build.gradle.kts} の単体テストのヒープの
 * 上限の注記）。読み込みの形は変えず、最初に求められたときに1回だけ読み込む。規則の中身は各テストのクラスが持つ。
 */
public final class ArchClasses {

    private ArchClasses() {}

    /**
     * {@code cherry.mastersmith} の本番のクラス（テストのクラスを除く）を返す。
     *
     * @return 本番のクラス
     */
    public static JavaClasses production() {
        return Production.CLASSES;
    }

    /**
     * {@code cherry.mastersmith} のテストのクラスだけを返す（テストの部品の構造の検査に使う）。
     *
     * @return テストのクラス
     */
    public static JavaClasses tests() {
        return Tests.CLASSES;
    }

    /** 本番のクラスの読み込み（初めて使うときに1回だけ行う）。 */
    private static final class Production {

        static final JavaClasses CLASSES = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("cherry.mastersmith");
    }

    /** テストのクラスの読み込み（初めて使うときに1回だけ行う）。 */
    private static final class Tests {

        static final JavaClasses CLASSES = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.ONLY_INCLUDE_TESTS)
                .importPackages("cherry.mastersmith");
    }
}
