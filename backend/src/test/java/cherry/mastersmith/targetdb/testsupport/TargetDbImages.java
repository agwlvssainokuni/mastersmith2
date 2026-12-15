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

import org.testcontainers.utility.DockerImageName;

/**
 * 対象DB の結合テストのイメージの版とダイジェスト（NFR12.1。1か所の定数）。
 *
 * <p>compose.yaml の手元で試す対象DB（profile {@code targetdb-*}）も同じ値を使う（{@code <版>@<ダイジェスト>}）。版を上げる
 * ときは、両方を同じ値に直し、全検査を通してから統合する。負荷の試験の使い捨ての環境（docker/perf/compose.yaml）も同じ値に
 * そろえる。ダイジェストは複数の CPU（amd64・arm64）をまとめた一覧のもの。
 *
 * <p>Testcontainers には、ダイジェストだけで指定する（版とダイジェストを両方書くと、版をイメージの名前の一部と読むため）。
 */
public final class TargetDbImages {

    /**
     * MySQL の版（26.10 の系列）。長く支援される版（8.4 の系列）に限る決まりを外し、Dependabot の更新を結合テストで確かめて
     * 上げた（Intent 260928-quality-followup の FR5.2）。
     */
    public static final String MYSQL_VERSION = "26.10.0";

    /** MySQL のイメージのダイジェスト。 */
    public static final String MYSQL_DIGEST = "sha256:b2d806b60b499a55279a781a292f057263190c4a769e81cd18af013b31ebee92";

    /**
     * MariaDB の版（13.1 の系列）。長く支援される版（11.8 の系列）に限る決まりを外し、Dependabot の更新を結合テストで確かめて
     * 上げた（Intent 260928-quality-followup の FR5.2）。
     */
    public static final String MARIADB_VERSION = "13.1.2";

    /** MariaDB のイメージのダイジェスト。 */
    public static final String MARIADB_DIGEST =
            "sha256:396c449ce655b679f6abca2ecbcf7c2dfe1df233b3f22d83f2db17d5fcd1006c";

    /** PostgreSQL の版（19 の系列）。 */
    public static final String POSTGRES_VERSION = "19.0";

    /** PostgreSQL のイメージのダイジェスト。 */
    public static final String POSTGRES_DIGEST =
            "sha256:4ea94de574c17f0372722806c949757050fbb1cd7648410fe45d6bba275cc00e";

    private TargetDbImages() {}

    /**
     * MySQL のイメージを返す。
     *
     * @return イメージ（ダイジェストで固定）
     */
    public static DockerImageName mysql() {
        return DockerImageName.parse("mysql@" + MYSQL_DIGEST);
    }

    /**
     * MariaDB のイメージを返す。
     *
     * @return イメージ（ダイジェストで固定）
     */
    public static DockerImageName mariadb() {
        return DockerImageName.parse("mariadb@" + MARIADB_DIGEST);
    }

    /**
     * PostgreSQL のイメージを返す。
     *
     * @return イメージ（ダイジェストで固定）
     */
    public static DockerImageName postgres() {
        return DockerImageName.parse("postgres@" + POSTGRES_DIGEST);
    }
}
