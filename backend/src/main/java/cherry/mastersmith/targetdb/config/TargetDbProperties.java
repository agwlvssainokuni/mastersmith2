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
package cherry.mastersmith.targetdb.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * 対象DB の接続の設定（{@code mastersmith.target-db.*}）。接続先はこの設定だけから受け取り、画面・API・DSL から受け取る口は
 * 持たない。
 *
 * <p>種類とポートも文字列で受ける。数や列挙で受けると、値が不正なときに設定の結び付けで起動が止まるため、点検
 * （{@link TargetDbSettings#inspect}）で判定して、起動は続ける。
 */
@ConfigurationProperties("mastersmith.target-db")
public record TargetDbProperties(
        String type,
        String host,
        String port,
        String database,
        String schema,
        String username,
        String password,
        @DefaultValue("3s") Duration connectTimeout,
        @DefaultValue QueryTimeout queryTimeout,
        @DefaultValue("10s") Duration referenceReadTotal,
        @DefaultValue Pool pool,
        @DefaultValue Write write) {

    /** 設定の接頭辞。 */
    public static final String PREFIX = "mastersmith.target-db";

    /** 接続の待ちの既定値。 */
    static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(3);

    /** 参照先を読む全体の待ちの既定値。 */
    static final Duration DEFAULT_REFERENCE_READ_TOTAL = Duration.ofSeconds(10);

    /** 空の値（環境変数の値が空など）で null になった項目を既定値にする。 */
    public TargetDbProperties {
        connectTimeout = connectTimeout == null ? DEFAULT_CONNECT_TIMEOUT : connectTimeout;
        queryTimeout = queryTimeout == null ? new QueryTimeout(null, null, null, null, null, null) : queryTimeout;
        referenceReadTotal = referenceReadTotal == null ? DEFAULT_REFERENCE_READ_TOTAL : referenceReadTotal;
        pool = pool == null ? new Pool(null, null) : pool;
        write = write == null ? new Write(null, null, null) : write;
    }

    /** 問い合わせ1回の待ちの上限（{@code Statement.setQueryTimeout}。秒の単位で当てる）。 */
    public record QueryTimeout(
            @DefaultValue("20s") Duration generate,
            @DefaultValue("5s") Duration compare,
            @DefaultValue("5s") Duration list,
            @DefaultValue("5s") Duration detail,
            @DefaultValue("5s") Duration reference,
            @DefaultValue("5s") Duration write) {

        /** 空の値で null になった項目を既定値にする。 */
        public QueryTimeout {
            generate = generate == null ? Duration.ofSeconds(20) : generate;
            compare = compare == null ? Duration.ofSeconds(5) : compare;
            list = list == null ? Duration.ofSeconds(5) : list;
            detail = detail == null ? Duration.ofSeconds(5) : detail;
            reference = reference == null ? Duration.ofSeconds(5) : reference;
            write = write == null ? Duration.ofSeconds(5) : write;
        }

        /**
         * 読み取りの5つの目的（生成・照合・一覧・詳細・参照先）のうち、最も長い上限を返す（読み取りのプールのドライバーの通信の待ちの計算に使う。BR8.2、基盤の設計の
         * レビュー R-01）。書き込みの上限は入れない（書き込みのプールは専用で、通信の待ちを書き込みの上限から別に計算する。U2 の基盤の
         * 設計 2.1）。参照先の上限は、20 秒より長くしたときに通信の待ちが問い合わせの上限より先に切れないよう入れる（Intent
         * 261029-reference-lookup-cleanup の U1、reliability-design.md 1.1）。
         */
        public Duration longest() {
            Duration longest = generate;
            for (Duration value : new Duration[] {compare, list, detail, reference}) {
                if (value.compareTo(longest) > 0) {
                    longest = value;
                }
            }
            return longest;
        }
    }

    /** 対象DB の接続のプール（内部DB のプールとは別）。 */
    public record Pool(
            @DefaultValue("10") Integer maximumSize,
            @DefaultValue("60s") Duration idleTimeout) {

        /** 空の値で null になった項目を既定値にする。 */
        public Pool {
            maximumSize = maximumSize == null ? Integer.valueOf(10) : maximumSize;
            idleTimeout = idleTimeout == null ? Duration.ofSeconds(60) : idleTimeout;
        }
    }

    /**
     * 書き込みの接続の設定。ユーザー名とパスワードの両方があるときだけ
     * 書き込みを使う（{@link TargetDbSettings#inspectWrite}）。使っていない接続を閉じるまでの時間は読み取りの
     * {@code pool.idle-timeout} を共用する。
     */
    public record Write(
            String username, String password, @DefaultValue WritePool pool) {

        /** 空の値で null になった項目を既定値にする。 */
        public Write {
            pool = pool == null ? new WritePool(null) : pool;
        }
    }

    /** 書き込みの接続のプール（読み取りのプールとは別）。 */
    public record WritePool(@DefaultValue("5") Integer maximumSize) {

        /** 空の値で null になった項目を既定値にする。 */
        public WritePool {
            maximumSize = maximumSize == null ? Integer.valueOf(5) : maximumSize;
        }
    }
}
