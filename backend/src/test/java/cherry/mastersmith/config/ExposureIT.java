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
package cherry.mastersmith.config;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.mastersmith.common.testsupport.HttpTestClient;
import cherry.mastersmith.common.testsupport.InternalDbSpringBootTest;
import cherry.mastersmith.dsl.domain.DslFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 公開する範囲と画面の配信の結合テスト（NFR3.5〜NFR3.7、NFR3.12、security-design 4章・6章）。
 *
 * <p>段4（テストの見直し）で、同じ起動の構成（公開の試しの API あり）の3つのクラスを、このクラスと組にまとめた。応答のヘッダー
 * （NFR3.10、security-design 2章、performance-design 5章）はもとの {@code SecurityHeadersIT} を組 {@link SecurityHeaders} に、
 * アイコン・favicon の素材の配信（U6 の SD4.2 の L1）はもとの {@code StaticIconAssetsIT} を組 {@link StaticIconAssets} にした。
 * 要求の本文の上限（起動したアプリ）は組 {@link RequestBodyLimit} にまとめ、上限を超えた本文の 413 の2つ（Content-Length つき・分割の
 * 送信）を1つの表にした。2巡目 段1で、DSL の JSON Schema の公開（ログインなしの静的な配信）のもとの {@code dsl.DslSchemaPublicationIT}
 * を組 {@link DslSchemaPublication} にした（文脈の違いは公開の試しの API の設定だけで、JSON Schema の配信に関わらない）。
 */
@InternalDbSpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "mastersmith.test-fixture.public-api=true")
class ExposureIT {

    private static final int LIMIT = 1024 * 1024;

    private static final String CSP = "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:;"
            + " font-src 'self'; connect-src 'self'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'";

    @LocalServerPort
    int port;

    private HttpTestClient client() {
        return new HttpTestClient(port);
    }

    private static void assertSecurityHeaders(HttpResponse<String> response) {
        assertThat(response.headers().firstValue("Content-Security-Policy")).contains(CSP);
        assertThat(response.headers().firstValue("X-Content-Type-Options")).contains("nosniff");
        assertThat(response.headers().firstValue("X-Frame-Options")).contains("DENY");
        assertThat(response.headers().firstValue("Referrer-Policy")).contains("same-origin");
        assertThat(response.headers().firstValue("Strict-Transport-Security")).isEmpty();
        assertThat(response.headers().firstValue("Set-Cookie")).isEmpty();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("Actuator endpoints other than health are not reachable")
    @ValueSource(
            strings = {"/actuator/env", "/actuator/configprops", "/actuator/heapdump", "/actuator/metrics", "/actuator"
            })
    void actuatorEndpointsNotExposed(String path) {
        HttpResponse<String> response = client().get(path);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(HttpTestClient.json(response)).containsEntry("code", "NOT_FOUND");
    }

    @Test
    @DisplayName("/h2-console is not the H2 console but the screen entry page")
    void noH2Console() {
        HttpResponse<String> response = client().get("/h2-console");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("test-spa-index").doesNotContainIgnoringCase("H2 Console");
    }

    @Test
    @DisplayName("screen URLs opened directly return index.html")
    void screenUrlsReturnIndex() {
        HttpResponse<String> response = client().get("/admin/users/42");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type"))
                .hasValueSatisfying(type -> assertThat(type).startsWith("text/html"));
        assertThat(response.body()).contains("test-spa-index");
    }

    @Test
    @DisplayName("unknown API path returns the 404 error response instead of index.html")
    void unknownApiIsNotIndex() {
        HttpResponse<String> response = client().get("/api/users/42");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).doesNotContain("test-spa-index");
        assertThat(HttpTestClient.json(response)).containsEntry("code", "NOT_FOUND");
    }

    /** 要求の本文の上限（1 MiB）の結び付けとフィルターの登録（細かい判定は {@code RequestSizeLimitFilterTest}）。 */
    @Nested
    class RequestBodyLimit {

        /** 上限を1バイト超える本文の送り方（Content-Length つき・分割の送信）。 */
        static Stream<Arguments> overLimitBodies() {
            return Stream.of(
                    Arguments.of("with Content-Length", (Supplier<HttpRequest.BodyPublisher>)
                            () -> HttpRequest.BodyPublishers.ofByteArray(new byte[LIMIT + 1])),
                    Arguments.of("chunked", (Supplier<HttpRequest.BodyPublisher>)
                            () -> HttpRequest.BodyPublishers.ofInputStream(
                                    () -> new ByteArrayInputStream(new byte[LIMIT + 1]))));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("overLimitBodies")
        @DisplayName(
                "a body over the limit returns 413 PAYLOAD_TOO_LARGE from the filter chain with the security headers and no-store")
        void payloadTooLarge(String name, Supplier<HttpRequest.BodyPublisher> body) {
            HttpResponse<String> response = client().send(client().request("/api/anything")
                    .header("Content-Type", "application/json")
                    .POST(body.get())
                    .build());

            assertThat(response.statusCode()).isEqualTo(413);
            assertSecurityHeaders(response);
            assertThat(response.headers().allValues("Cache-Control")).containsExactly("no-store");
            assertThat(HttpTestClient.json(response)).containsEntry("code", "PAYLOAD_TOO_LARGE");
        }

        @Test
        @DisplayName("body exactly at the limit is accepted by the size check")
        void bodyAtLimitAccepted() {
            HttpResponse<String> response = client().send(client().request("/api/anything")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(new byte[LIMIT]))
                    .build());

            assertThat(response.statusCode()).isNotEqualTo(413);
        }
    }

    /** 応答のヘッダー（NFR3.10、security-design 2章、performance-design 5章）。 */
    @Nested
    class SecurityHeaders {

        static Stream<Arguments> responses() {
            return Stream.of(
                    Arguments.of("problem page", "/api/problems/not-found", 200, "no-store"),
                    Arguments.of("API error response", "/api/no-such-api", 404, "no-store"),
                    Arguments.of("screen entry", "/", 200, "no-cache"),
                    Arguments.of("screen URL", "/admin/users", 200, "no-cache"),
                    Arguments.of("health", "/actuator/health", 200, "no-store"),
                    Arguments.of(
                            "hashed screen file", "/assets/app-test.js", 200, "public, max-age=31536000, immutable"));
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @MethodSource("responses")
        @DisplayName("every kind of response carries the security headers and the expected cache control")
        void headersOnEveryResponse(String name, String path, int status, String cacheControl) {
            HttpResponse<String> response = client().get(path);

            assertThat(response.statusCode()).as(name).isEqualTo(status);
            assertSecurityHeaders(response);
            assertThat(response.headers().allValues("Cache-Control")).as(name).containsExactly(cacheControl);
        }
    }

    /**
     * アイコン・favicon の素材の配信の仕組み（U6 の SD4.2 の L1）。クラスパスの {@code static/} はテスト用の見本のため、本物の素材では
     * なく「ログインなしで画像として返る」仕組みを確かめる。
     */
    @Nested
    class StaticIconAssets {

        private HttpResponse<String> getUnauthenticated(String path) {
            HttpResponse<String> response = client().get(path);
            // 実際の Content-Type を出力に残す（コード生成の記録に使う）
            System.out.println("ExposureIT.StaticIconAssets " + path + " Content-Type="
                    + response.headers().firstValue("Content-Type"));
            return response;
        }

        private static void assertServedAsImage(HttpResponse<String> response) {
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.headers().firstValue("Content-Type"))
                    .hasValueSatisfying(v -> assertThat(v).startsWith("image/"));
            assertThat(response.body()).doesNotStartWithIgnoringCase("<!doctype html");
            assertThat(response.headers().firstValue("X-Content-Type-Options")).contains("nosniff");
            assertThat(response.headers().allValues("Cache-Control")).containsExactly("no-cache");
        }

        @Test
        @DisplayName("favicon.ico is served to an unauthenticated request as an image")
        void faviconIcoIsServedAsImage() {
            assertServedAsImage(getUnauthenticated("/favicon.ico"));
        }

        @Test
        @DisplayName("favicon.svg is served to an unauthenticated request as image/svg+xml")
        void faviconSvgIsServedAsSvg() {
            HttpResponse<String> response = getUnauthenticated("/favicon.svg");

            assertServedAsImage(response);
            assertThat(response.headers().firstValue("Content-Type"))
                    .hasValueSatisfying(v -> assertThat(v).startsWith("image/svg+xml"));
        }

        @Test
        @DisplayName("a missing asset path silently falls back to index.html (why the dist and WAR checks are needed)")
        void missingAssetFallsBackToIndexHtml() {
            HttpResponse<String> response = getUnauthenticated("/missing-icon.ico");

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.headers().firstValue("Content-Type"))
                    .hasValueSatisfying(v -> assertThat(v).startsWith("text/html"));
            assertThat(response.body()).contains("test-spa-index");
        }
    }

    /**
     * DSL の JSON Schema の公開（U2 の NFR 設計 6節、Infrastructure Design の決定 D）。2巡目 段1で、もとの {@code dsl.DslSchemaPublicationIT}
     * をこの組にした。
     *
     * <p>今のセキュリティの決まりは {@code /api/**} の外をログインなしで通すため、許す設定は足していない。ここでは、ログインなしで
     * 取れることと、中身が検証に使う同梱の正本と同じことを、実際の番号で待ち受けるアプリで確かめる。
     */
    @Nested
    class DslSchemaPublication {

        private static String classpathText(String resource) throws IOException {
            try (InputStream in = ExposureIT.class.getClassLoader().getResourceAsStream(resource)) {
                assertThat(in).as(resource).isNotNull();
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }

        @Test
        @DisplayName("the JSON schema is served without login and is the same as the bundled original")
        void schemaIsPublic() throws IOException {
            HttpResponse<String> response = client().get(DslFormat.SCHEMA_PUBLIC_PATH);

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.headers().firstValue("Content-Type"))
                    .hasValueSatisfying(type -> assertThat(type).startsWith("application/json"));
            assertThat(response.body()).isEqualTo(classpathText(DslFormat.SCHEMA_RESOURCE));
            assertThat(HttpTestClient.json(response))
                    .containsEntry("$schema", "https://json-schema.org/draft/2020-12/schema");
        }

        @Test
        @DisplayName("the served schema explains the unsigned type names on dbType and its name")
        @SuppressWarnings("unchecked")
        void schemaDescribesUnsignedNames() {
            HttpResponse<String> response = client().get(DslFormat.SCHEMA_PUBLIC_PATH);

            Map<String, Object> defs =
                    (Map<String, Object>) HttpTestClient.json(response).get("$defs");
            Map<String, Object> dbType = (Map<String, Object>) defs.get("dbType");
            Map<String, Object> name =
                    (Map<String, Object>) ((Map<String, Object>) dbType.get("properties")).get("name");
            assertThat((String) dbType.get("description")).isNotBlank();
            assertThat((String) name.get("description")).contains("int unsigned", "bigint unsigned", "PostgreSQL");
            assertThat(name).containsEntry("$ref", "#/$defs/name");
        }

        @Test
        @DisplayName("the served schema carries nosniff and the build copy equals the original")
        void schemaHeadersAndCopy() throws IOException {
            HttpResponse<String> response = client().get(DslFormat.SCHEMA_PUBLIC_PATH);

            assertThat(response.headers().firstValue("X-Content-Type-Options")).contains("nosniff");
            assertThat(response.headers().firstValue("Set-Cookie")).isEmpty();
            assertThat(classpathText("static/dsl/dsl-schema-v2.json"))
                    .isEqualTo(classpathText(DslFormat.SCHEMA_RESOURCE));
        }
    }
}
