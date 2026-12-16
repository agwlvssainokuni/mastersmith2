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
package cherry.mastersmith.role.testsupport;

import cherry.mastersmith.common.testsupport.HttpTestClient;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ロールの管理と権限の設定の API の要求を組み立てる手伝い。ID は文字列でも受け、整数でない
 * 値の確かめにも使う。木の名前は問い合わせの引数としてエンコードする。どの方法もスレッドから同時に呼んでよい。
 */
public final class RoleApi {

    /** ロールの管理の API の道。 */
    public static final String PATH = "/api/admin/roles";

    private final HttpTestClient client;

    /** 作る。 */
    public RoleApi(int port) {
        this.client = new HttpTestClient(port);
    }

    /** 権限の保存の1件を作る（null の項目も載せる）。 */
    public static Map<String, Object> entry(
            String schema, String table, String column, String main, Boolean create, Boolean delete) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("schemaName", schema);
        entry.put("tableName", table);
        entry.put("columnName", column);
        entry.put("main", main);
        entry.put("create", create);
        entry.put("delete", delete);
        return entry;
    }

    /** 権限の保存の本文を作る。 */
    public static String saveBody(String schema, String table, List<Map<String, Object>> entries) {
        Map<String, Object> scope = new LinkedHashMap<>();
        scope.put("schemaName", schema);
        scope.put("tableName", table);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("scope", scope);
        body.put("entries", entries);
        return HttpTestClient.toJson(body);
    }

    /** 一覧を読む。 */
    public HttpResponse<String> list(String token, String query) {
        return send("GET", PATH + query, token, null);
    }

    /** 名前でロールを作る。 */
    public HttpResponse<String> create(String token, String name, String... headers) {
        return createJson(token, HttpTestClient.toJson(Map.of("name", name)), headers);
    }

    /** 本文の JSON でロールを作る。 */
    public HttpResponse<String> createJson(String token, String body, String... headers) {
        return send("POST", PATH, token, body, headers);
    }

    /** ロール1件を読む。 */
    public HttpResponse<String> detail(String token, Object roleId) {
        return send("GET", PATH + "/" + roleId, token, null);
    }

    /** 名前を変える。 */
    public HttpResponse<String> rename(String token, Object roleId, String name) {
        return renameJson(token, roleId, HttpTestClient.toJson(Map.of("name", name)));
    }

    /** 本文の JSON で名前を変える。 */
    public HttpResponse<String> renameJson(String token, Object roleId, String body) {
        return send("PUT", PATH + "/" + roleId, token, body);
    }

    /** ロールを消す。 */
    public HttpResponse<String> delete(String token, Object roleId) {
        return send("DELETE", PATH + "/" + roleId, token, null);
    }

    /** 木の1段目を読む。 */
    public HttpResponse<String> schemas(String token, Object roleId, String... headers) {
        return send("GET", PATH + "/" + roleId + "/permissions/schemas", token, null, headers);
    }

    /** スキーマの下のテーブルを読む。 */
    public HttpResponse<String> tables(String token, Object roleId, String schema) {
        return send(
                "GET", PATH + "/" + roleId + "/permissions/tables" + query("schema", schema, null, null), token, null);
    }

    /** テーブルの下のカラムを読む。 */
    public HttpResponse<String> columns(String token, Object roleId, String schema, String table) {
        return send(
                "GET",
                PATH + "/" + roleId + "/permissions/columns" + query("schema", schema, "table", table),
                token,
                null);
    }

    /** 本文の JSON で権限を保存する。 */
    public HttpResponse<String> save(String token, Object roleId, String body) {
        return send("PUT", PATH + "/" + roleId + "/permissions", token, body);
    }

    /** 本文の JSON で今の DSL に無い設定を消す。 */
    public HttpResponse<String> clear(String token, Object roleId, String body) {
        return send("POST", PATH + "/" + roleId + "/permissions/clear", token, body);
    }

    /** ロールの割り当ての一覧を読む（B5）。 */
    public HttpResponse<String> assignments(String token, Object roleId) {
        return send("GET", PATH + "/" + roleId + "/assignments", token, null);
    }

    /** 利用者にロールを割り当てる（B5）。 */
    public HttpResponse<String> assignUser(String token, Object roleId, Object userId) {
        return assignJson(token, roleId, HttpTestClient.toJson(Map.of("userId", userId)));
    }

    /** グループにロールを割り当てる（B5）。 */
    public HttpResponse<String> assignGroup(String token, Object roleId, Object groupId) {
        return assignJson(token, roleId, HttpTestClient.toJson(Map.of("groupId", groupId)));
    }

    /** 本文の JSON で割り当てる（B5）。 */
    public HttpResponse<String> assignJson(String token, Object roleId, String body) {
        return send("POST", PATH + "/" + roleId + "/assignments", token, body);
    }

    /** 利用者への割り当てを外す（B5）。 */
    public HttpResponse<String> unassignUser(String token, Object roleId, Object userId) {
        return send("DELETE", PATH + "/" + roleId + "/assignments/users/" + userId, token, null);
    }

    /** グループへの割り当てを外す（B5）。 */
    public HttpResponse<String> unassignGroup(String token, Object roleId, Object groupId) {
        return send("DELETE", PATH + "/" + roleId + "/assignments/groups/" + groupId, token, null);
    }

    /** グループに割り当てたロールを読む（B5）。 */
    public HttpResponse<String> groupRoles(String token, Object groupId) {
        return send("GET", "/api/admin/groups/" + groupId + "/roles", token, null);
    }

    /** 利用者のロールを読む（B5）。 */
    public HttpResponse<String> userRoles(String token, Object userId) {
        return send("GET", "/api/admin/users/" + userId + "/roles", token, null);
    }

    /** 自分の作業ロールを読む（B5）。 */
    public HttpResponse<String> workRole(String token) {
        return send("GET", "/api/me/work-role", token, null);
    }

    /** 作業ロールを切り替える（B5）。 */
    public HttpResponse<String> switchWorkRole(String token, Object roleId) {
        return switchWorkRoleJson(token, HttpTestClient.toJson(Map.of("roleId", roleId)));
    }

    /** 本文の JSON で作業ロールを切り替える（B5）。 */
    public HttpResponse<String> switchWorkRoleJson(String token, String body) {
        return send("PUT", "/api/me/work-role", token, body);
    }

    /** 自分の権限の木の1段目を読む（B5）。 */
    public HttpResponse<String> mySchemas(String token, String... headers) {
        return send("GET", "/api/me/permissions/schemas", token, null, headers);
    }

    /** 自分の権限の木のテーブルを読む（B5）。 */
    public HttpResponse<String> myTables(String token, String schema) {
        return send("GET", "/api/me/permissions/tables" + query("schema", schema, null, null), token, null);
    }

    /** 自分の権限の木のカラムを読む（B5）。 */
    public HttpResponse<String> myColumns(String token, String schema, String table) {
        return send("GET", "/api/me/permissions/columns" + query("schema", schema, "table", table), token, null);
    }

    /** 任意の要求を送る（認可の表のテストで使う）。 */
    public HttpResponse<String> send(String method, String path, String token, String body, String... headers) {
        HttpRequest.Builder builder = client.request(path);
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        if (headers.length > 0) {
            builder.headers(headers);
        }
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(builder.build());
    }

    /** 権限の YAML を書き出す（B6）。 */
    public HttpResponse<String> export(String token) {
        return send("GET", "/api/admin/role-transfer/export", token, null);
    }

    /** 権限の YAML を確かめる（B6。本文は {@code application/yaml}）。 */
    public HttpResponse<String> check(String token, String yaml) {
        return sendYaml(
                "/api/admin/role-transfer/check", token, yaml.getBytes(StandardCharsets.UTF_8), "application/yaml");
    }

    /** 権限の YAML を適用する（B6。本文は {@code application/yaml}、指紋は要求のヘッダー）。 */
    public HttpResponse<String> apply(String token, String yaml, String fingerprint) {
        return fingerprint == null
                ? sendYaml(
                        "/api/admin/role-transfer/apply",
                        token,
                        yaml.getBytes(StandardCharsets.UTF_8),
                        "application/yaml")
                : sendYaml(
                        "/api/admin/role-transfer/apply",
                        token,
                        yaml.getBytes(StandardCharsets.UTF_8),
                        "application/yaml",
                        "X-Role-Transfer-Fingerprint",
                        fingerprint);
    }

    /** 本文のバイト列を本文の型を指定して POST で送る（B6）。 */
    public HttpResponse<String> sendYaml(
            String path, String token, byte[] body, String contentType, String... headers) {
        HttpRequest.Builder builder = client.request(path).header("Content-Type", contentType);
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        if (headers.length > 0) {
            builder.headers(headers);
        }
        return client.send(
                builder.POST(HttpRequest.BodyPublishers.ofByteArray(body)).build());
    }

    /** 確かめの応答から指紋を読む（B6）。 */
    public static String fingerprintOf(HttpResponse<String> response) {
        return (String) HttpTestClient.json(response).get("fingerprint");
    }

    private static String query(String name1, String value1, String name2, String value2) {
        StringBuilder query = new StringBuilder();
        append(query, name1, value1);
        append(query, name2, value2);
        return query.toString();
    }

    private static void append(StringBuilder query, String name, String value) {
        if (name == null || value == null) {
            return;
        }
        query.append(query.isEmpty() ? '?' : '&')
                .append(name)
                .append('=')
                .append(URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20"));
    }
}
