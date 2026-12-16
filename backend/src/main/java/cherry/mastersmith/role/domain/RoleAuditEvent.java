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
package cherry.mastersmith.role.domain;

import cherry.mastersmith.common.request.domain.RequestOrigin;
import java.time.Instant;
import java.util.Objects;

/**
 * ロールの操作の監査の出来事（アプリの中の知らせ、保存しない。契約 C10、BR11.1〜BR11.4・BR11.8）。業務の判定に届いた変える操作の
 * 1回につき1件。
 *
 * <p>業務処理がトランザクションの中で知らせ、確定の後に AuditLog（{@code audit}）が受けて監査の行を1行追記する。成功は操作の
 * トランザクションの中、業務の拒否と違反の読み替えは1つ目のトランザクションを巻き戻した後の2つ目のトランザクション（書き込みなし）の
 * 中で知らせる（計画の 4.3、13節 Q2: A）。入力の誤り・排他の待ちの上限切れ・読み取りでは出さない。
 *
 * <p>メールアドレス・氏名・パスワード・トークン・ハッシュ値を持たない。対象の利用者・グループは ID だけで示す（B5 の割り当てと
 * 外しで使う。作業ロールの切り替えは対象の利用者に操作した人と同じ ID を入れる。BR11.4。B4 の操作では null）。権限の YAML の適用（B6）は
 * 対象のロール・利用者・グループをどれも持たず、ロールは detail に書く。
 */
public record RoleAuditEvent(
        RoleOperation operation,
        long actorUserId,
        Long targetRoleId,
        Long targetUserId,
        Long targetGroupId,
        boolean succeeded,
        RoleAuditFailure failure,
        RoleAuditDetail detail,
        Instant occurredAt,
        String sourceIp,
        String userAgent,
        String traceId) {

    /** 必須の値と、成否と理由・対象・detail の組み合わせを確かめる。 */
    public RoleAuditEvent {
        Objects.requireNonNull(operation, "operation");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(sourceIp, "sourceIp");
        if (succeeded != (failure == null)) {
            throw new IllegalArgumentException("成功は理由なし、失敗は理由ありです");
        }
        if (operation == RoleOperation.APPLY_TRANSFER) {
            if (targetRoleId != null || targetUserId != null || targetGroupId != null) {
                throw new IllegalArgumentException("権限の YAML の適用は対象の列を持ちません（detail に書く。BR11.4）");
            }
            if (!(detail instanceof RoleAuditDetail.Transfer) && !(detail instanceof RoleAuditDetail.TransferSummary)) {
                throw new IllegalArgumentException("権限の YAML の適用の detail は受け渡しの形です");
            }
        } else if (succeeded && targetRoleId == null) {
            throw new IllegalArgumentException("成功の出来事は対象のロールを持ちます");
        }
        boolean missingTarget =
                failure == RoleAuditFailure.ROLE_NOT_FOUND || failure == RoleAuditFailure.ROLE_NOT_ASSIGNED;
        if (missingTarget && detail != null) {
            throw new IllegalArgumentException("ロールが無い拒否・割り当ての外のロールへの切り替えの拒否は detail を持ちません");
        }
        if (!missingTarget && detail == null) {
            throw new IllegalArgumentException("detail が必要です");
        }
    }

    /** 成功の出来事を作る（B4 の操作。対象の利用者・グループは null）。 */
    public static RoleAuditEvent succeeded(
            RoleOperation operation,
            long actorUserId,
            long targetRoleId,
            RoleAuditDetail detail,
            Instant occurredAt,
            RequestOrigin origin) {
        return succeeded(operation, actorUserId, targetRoleId, null, null, detail, occurredAt, origin);
    }

    /** 成功の出来事を作る（対象の利用者・グループを持つ操作。B5 の割り当て・外し・作業ロールの切り替え）。 */
    public static RoleAuditEvent succeeded(
            RoleOperation operation,
            long actorUserId,
            long targetRoleId,
            Long targetUserId,
            Long targetGroupId,
            RoleAuditDetail detail,
            Instant occurredAt,
            RequestOrigin origin) {
        return new RoleAuditEvent(
                operation,
                actorUserId,
                targetRoleId,
                targetUserId,
                targetGroupId,
                true,
                null,
                detail,
                occurredAt,
                origin.sourceIp(),
                origin.userAgent(),
                origin.traceId());
    }

    /** 権限の YAML の適用の出来事を作る（B6、BR11.4・BR11.7。対象の列は空にし、ロールは detail に書く）。 */
    public static RoleAuditEvent transferApplied(
            long actorUserId,
            RoleAuditFailure failure,
            RoleAuditDetail.Transfer detail,
            Instant occurredAt,
            RequestOrigin origin) {
        Objects.requireNonNull(detail, "detail");
        return new RoleAuditEvent(
                RoleOperation.APPLY_TRANSFER,
                actorUserId,
                null,
                null,
                null,
                failure == null,
                failure,
                detail,
                occurredAt,
                origin.sourceIp(),
                origin.userAgent(),
                origin.traceId());
    }

    /** 業務の拒否の出来事を作る（B4 の操作。対象の利用者・グループは null）。 */
    public static RoleAuditEvent failed(
            RoleOperation operation,
            long actorUserId,
            Long targetRoleId,
            RoleAuditFailure failure,
            RoleAuditDetail detail,
            Instant occurredAt,
            RequestOrigin origin) {
        return failed(operation, actorUserId, targetRoleId, null, null, failure, detail, occurredAt, origin);
    }

    /** 業務の拒否の出来事を作る（対象の利用者・グループを持つ操作。B5 の割り当て・外し・作業ロールの切り替え）。 */
    public static RoleAuditEvent failed(
            RoleOperation operation,
            long actorUserId,
            Long targetRoleId,
            Long targetUserId,
            Long targetGroupId,
            RoleAuditFailure failure,
            RoleAuditDetail detail,
            Instant occurredAt,
            RequestOrigin origin) {
        Objects.requireNonNull(failure, "failure");
        return new RoleAuditEvent(
                operation,
                actorUserId,
                targetRoleId,
                targetUserId,
                targetGroupId,
                false,
                failure,
                detail,
                occurredAt,
                origin.sourceIp(),
                origin.userAgent(),
                origin.traceId());
    }
}
