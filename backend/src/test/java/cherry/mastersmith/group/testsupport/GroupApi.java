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
package cherry.mastersmith.group.testsupport;

import cherry.mastersmith.common.testsupport.HttpTestClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

/**
 * グループの管理の API の要求を組み立てる手伝い。ID は文字列でも受け、整数でない値の確かめにも使う。
 * どの方法もスレッドから同時に呼んでよい。
 */
public final class GroupApi {

    /** グループの管理の API の道。 */
    public static final String PATH = "/api/admin/groups";

    private final HttpTestClient client;

    /** 作る。 */
    public GroupApi(int port) {
        this.client = new HttpTestClient(port);
    }

    /** 一覧を読む。 */
    public HttpResponse<String> list(String token, String query, String... headers) {
        return client.send(builder(PATH + query, token, headers).GET().build());
    }

    /** 名前でグループを作る。 */
    public HttpResponse<String> create(String token, String name) {
        return createJson(token, HttpTestClient.toJson(Map.of("name", name)));
    }

    /** 本文の JSON でグループを作る。 */
    public HttpResponse<String> createJson(String token, String body, String... headers) {
        return client.send(builder(PATH, token, headers)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    /** 詳細を読む。 */
    public HttpResponse<String> detail(String token, Object groupId) {
        return client.send(builder(PATH + "/" + groupId, token).GET().build());
    }

    /** 名前を変える。 */
    public HttpResponse<String> rename(String token, Object groupId, String name) {
        return renameJson(token, groupId, HttpTestClient.toJson(Map.of("name", name)));
    }

    /** 本文の JSON で名前を変える。 */
    public HttpResponse<String> renameJson(String token, Object groupId, String body) {
        return client.send(builder(PATH + "/" + groupId, token)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    /** グループを消す。 */
    public HttpResponse<String> delete(String token, Object groupId) {
        return client.send(builder(PATH + "/" + groupId, token).DELETE().build());
    }

    /** メンバーを足す。 */
    public HttpResponse<String> addMember(String token, Object groupId, long userId) {
        return addMemberJson(token, groupId, HttpTestClient.toJson(Map.of("userId", userId)));
    }

    /** 本文の JSON でメンバーを足す。 */
    public HttpResponse<String> addMemberJson(String token, Object groupId, String body) {
        return client.send(builder(PATH + "/" + groupId + "/members", token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    /** メンバーを外す。 */
    public HttpResponse<String> removeMember(String token, Object groupId, Object userId) {
        return client.send(builder(PATH + "/" + groupId + "/members/" + userId, token)
                .DELETE()
                .build());
    }

    private HttpRequest.Builder builder(String path, String token, String... headers) {
        HttpRequest.Builder builder = client.request(path);
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        if (headers.length > 0) {
            builder.headers(headers);
        }
        return builder;
    }
}
