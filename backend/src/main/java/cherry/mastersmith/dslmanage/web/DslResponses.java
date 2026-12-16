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
package cherry.mastersmith.dslmanage.web;

import cherry.mastersmith.dslmanage.domain.DslAppliedRef;
import cherry.mastersmith.dslmanage.domain.DslPreviewRef;
import cherry.mastersmith.dslmanage.domain.DslStatus;
import cherry.mastersmith.dslmanage.domain.DslUserRef;
import cherry.mastersmith.dslmanage.domain.PreviewView;
import java.time.Instant;
import java.util.List;

/** DSL の管理の API の応答（契約 C6 のスキーマ）。エンティティを直接返さないための {@code record} の DTO をまとめる。 */
public final class DslResponses {

    private DslResponses() {}

    /** 操作した管理者（契約 C6 の {@code by}）。 */
    public record UserResponse(String userId, String email) {

        static UserResponse from(DslUserRef user) {
            return new UserResponse(Long.toString(user.userId()), user.email());
        }
    }

    /** 適用中の版の参照（契約 C6 の {@code AppliedRef}）。 */
    public record AppliedRefResponse(String revisionId, String dslHash, String source, UserResponse by, Instant at) {

        static AppliedRefResponse from(DslStatus.Applied applied) {
            DslAppliedRef ref = applied.ref();
            return new AppliedRefResponse(
                    ref.revisionId().toString(),
                    ref.dslHash(),
                    ref.source().name(),
                    UserResponse.from(applied.by()),
                    ref.appliedAt());
        }
    }

    /** 今のプレビューの参照（契約 C6 の {@code PreviewRef}）。 */
    public record PreviewRefResponse(String previewId, String dslHash, String source, UserResponse by, Instant at) {

        static PreviewRefResponse from(DslPreviewRef ref, DslUserRef by) {
            return new PreviewRefResponse(
                    ref.previewId().toString(),
                    ref.dslHash(),
                    ref.source().name(),
                    UserResponse.from(by),
                    ref.placedAt());
        }
    }

    /** 今の状態（契約 C6 の {@code DslStatus}。U2 dsl-v2 で {@code appliedUnreadable} を足した。BR3.6）。 */
    public record DslStatusResponse(
            AppliedRefResponse applied, PreviewRefResponse preview, boolean appliedUnreadable, int prunedMenuItems) {

        static DslStatusResponse from(DslStatus status) {
            return new DslStatusResponse(
                    status.applied() == null ? null : AppliedRefResponse.from(status.applied()),
                    status.preview() == null
                            ? null
                            : PreviewRefResponse.from(
                                    status.preview().ref(), status.preview().by()),
                    status.appliedUnreadable(),
                    status.prunedMenuItems());
        }
    }

    /**
     * プレビューの中身（契約 C6 の {@code Preview}）。要約・違い・警告は保存しない値（エンティティではない）。書式の版 2（U2 dsl-v2 の
     * BR5.2・BR5.3）では、要約にスキーマの数、違いにスキーマの階層、メニューの木の節にテーブルの組（{@code {schema, name}}）が入る。
     */
    public record PreviewResponse(
            String previewId,
            String dslHash,
            String source,
            UserResponse by,
            Instant at,
            PreviewView.Summary summary,
            PreviewView.Diff diff,
            List<PreviewView.Warning> warnings) {

        static PreviewResponse from(PreviewView view) {
            PreviewRefResponse ref = PreviewRefResponse.from(view.preview(), view.placedBy());
            return new PreviewResponse(
                    ref.previewId(),
                    ref.dslHash(),
                    ref.source(),
                    ref.by(),
                    ref.at(),
                    view.summary(),
                    view.diff(),
                    view.warnings());
        }
    }

    /** 履歴の1件（契約 C6 の {@code HistoryEntry}）。 */
    public record HistoryEntryResponse(
            String revisionId, String dslHash, String source, UserResponse by, Instant at, boolean current) {

        static HistoryEntryResponse from(DslStatus.HistoryEntry entry) {
            AppliedRefResponse ref = AppliedRefResponse.from(entry.applied());
            return new HistoryEntryResponse(
                    ref.revisionId(), ref.dslHash(), ref.source(), ref.by(), ref.at(), entry.current());
        }
    }
}
