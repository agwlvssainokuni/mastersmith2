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
package cherry.mastersmith.audit.domain;

/**
 * 監査イベントの種類（BR1.2、FR9.2。DSL の操作は Intent 260923-dsl-schema-loader の U4、契約 C7。パスワードの変更は Intent
 * 260925-user-management の U2、招待と登録は同じ Intent の U3、契約 C8。利用者の管理の操作は Intent 260930-user-admin の U3、
 * 契約 C6。初期管理者の作成と救済は Intent 261004-safety-carryover の FR1.5）。
 *
 * <p>どの定数も、種類から決まる結果（{@code ResultRule}）と、DSL の操作か（書き込みに失敗したときの ERROR に DSL の項目を載せるか）を
 * 引数で明示する。既定の値を置かないため、種類を足すときに決め忘れるとコンパイルで気づける（2巡目 段2で、
 * {@code AuditEventFactory#resultOf} と {@code AuditEventListener} の網羅の {@code switch} を、この引数に替えた）。
 */
public enum AuditEventType {
    /** ログインの成功。 */
    LOGIN_SUCCEEDED(ResultRule.SUCCESS, false),
    /** ログインの失敗。 */
    LOGIN_FAILED(ResultRule.FAILURE, false),
    /** ログアウト。 */
    LOGGED_OUT(ResultRule.SUCCESS, false),
    /** 管理者のみの API へのアクセスの拒否。 */
    ACCESS_DENIED(ResultRule.FAILURE, false),
    /** スキーマの読み込みで既定の DSL をプレビューに置いた。 */
    DSL_GENERATED(ResultRule.SUCCESS, true),
    /** DSL を投入した（アップロード・貼り付け・履歴からの戻し）。 */
    DSL_SUBMITTED(ResultRule.SUCCESS, true),
    /** DSL の投入を受け付けなかった。 */
    DSL_SUBMISSION_REJECTED(ResultRule.FAILURE, true),
    /** DSL を適用した。 */
    DSL_APPLIED(ResultRule.SUCCESS, true),
    /** DSL のプレビューを破棄した。 */
    DSL_PREVIEW_DISCARDED(ResultRule.SUCCESS, true),
    /** パスワードの変更（成功と今のパスワードの誤り。結果は出来事が持つ）。 */
    PASSWORD_CHANGED(ResultRule.FROM_EVENT, false),
    /** 招待した（Intent 260925-user-management の U3、契約 C8）。 */
    INVITATION_ISSUED(ResultRule.SUCCESS, false),
    /** 招待を送り直した（U3）。 */
    INVITATION_RESENT(ResultRule.SUCCESS, false),
    /** 招待を取り消した（U3）。 */
    INVITATION_CANCELLED(ResultRule.SUCCESS, false),
    /** 招待から登録を完了した（U3）。 */
    REGISTRATION_COMPLETED(ResultRule.SUCCESS, false),
    /** 登録の完了の要求のリンクを拒否した（U3。リンクの確かめの失敗・入力の誤りは記録しない）。 */
    REGISTRATION_FAILED(ResultRule.FAILURE, false),
    /** 管理者の印を付けた（Intent 260930-user-admin の U3、契約 C6。成功と失敗は結果で分ける）。 */
    USER_ADMIN_GRANTED(ResultRule.FROM_EVENT, false),
    /** 管理者の印を外した（Intent 260930-user-admin の U3）。 */
    USER_ADMIN_REVOKED(ResultRule.FROM_EVENT, false),
    /** 利用を止めた（Intent 260930-user-admin の U3）。 */
    USER_SUSPENDED(ResultRule.FROM_EVENT, false),
    /** 停止を解いた（Intent 260930-user-admin の U3）。 */
    USER_RESUMED(ResultRule.FROM_EVENT, false),
    /** ログインの失敗回数を戻した（Intent 260930-user-admin の U3）。 */
    LOGIN_FAILURES_RESET(ResultRule.FROM_EVENT, false),
    /** 起動時に初期管理者を作成した（Intent 261004-safety-carryover の FR1.5。操作した人は空、接続元は {@code system}）。 */
    INITIAL_ADMIN_CREATED(ResultRule.SUCCESS, false),
    /**
     * 起動時に初期管理者を救済した（Intent 261004-safety-carryover の FR1.5・FR1.6a。操作した人は空、接続元は {@code system}、
     * 当たった条件は {@code rejection_kind} の列）。
     */
    INITIAL_ADMIN_RESCUED(ResultRule.SUCCESS, false),
    /** グループを作った（Intent 261004-role-menu の U3、契約 C10。成功と失敗は結果で分ける）。 */
    GROUP_CREATED(ResultRule.FROM_EVENT, false),
    /** グループの名前を変えた（Intent 261004-role-menu の U3）。 */
    GROUP_RENAMED(ResultRule.FROM_EVENT, false),
    /** グループを消した（Intent 261004-role-menu の U3）。 */
    GROUP_DELETED(ResultRule.FROM_EVENT, false),
    /** グループにメンバーを足した（Intent 261004-role-menu の U3）。 */
    GROUP_MEMBER_ADDED(ResultRule.FROM_EVENT, false),
    /** グループからメンバーを外した（Intent 261004-role-menu の U3）。 */
    GROUP_MEMBER_REMOVED(ResultRule.FROM_EVENT, false),
    /** ロールを作った（Intent 261004-role-menu の U4、契約 C10。成功と失敗は結果で分ける）。 */
    ROLE_CREATED(ResultRule.FROM_EVENT, false),
    /** ロールの名前を変えた（Intent 261004-role-menu の U4）。 */
    ROLE_RENAMED(ResultRule.FROM_EVENT, false),
    /** ロールを消した（Intent 261004-role-menu の U4）。 */
    ROLE_DELETED(ResultRule.FROM_EVENT, false),
    /** ロールの権限の設定を変えた（保存と、今の DSL に無い設定を消す操作。Intent 261004-role-menu の U4）。 */
    ROLE_PERMISSION_CHANGED(ResultRule.FROM_EVENT, false),
    /** 利用者・グループにロールを割り当てた（Intent 261004-role-menu の U4。成功と失敗は結果で分ける）。 */
    ROLE_ASSIGNED(ResultRule.FROM_EVENT, false),
    /** 利用者・グループからロールの割り当てを外した（Intent 261004-role-menu の U4）。 */
    ROLE_UNASSIGNED(ResultRule.FROM_EVENT, false),
    /** 自分の作業ロールを切り替えた（Intent 261004-role-menu の U4。何も変えない切り替えは残さない）。 */
    WORK_ROLE_SWITCHED(ResultRule.FROM_EVENT, false),
    /**
     * 権限の YAML を適用した（Intent 261004-role-menu の U4。1回の適用を1行にし、対象の列は空で detail にロールごとの要約。確かめと
     * 書き出しは残さない）。
     */
    ROLE_TRANSFER_APPLIED(ResultRule.FROM_EVENT, false),
    /**
     * 業務データの行を作った（Intent 261016-business-data-views の U2、契約 C5、BR11.2・BR11.3。成功と失敗は結果で分ける。対象の
     * スキーマ・テーブル・作業ロールは足した列、主キーは detail）。
     */
    BUSINESS_ROW_CREATED(ResultRule.FROM_EVENT, false),
    /** 業務データの行を更新した（Intent 261016-business-data-views の U2）。 */
    BUSINESS_ROW_UPDATED(ResultRule.FROM_EVENT, false),
    /** 業務データの行を削除した（Intent 261016-business-data-views の U2）。 */
    BUSINESS_ROW_DELETED(ResultRule.FROM_EVENT, false);

    /** 種類から決まる結果（BR1.2）。 */
    enum ResultRule {
        /** 成功に決まる。 */
        SUCCESS,
        /** 失敗に決まる。 */
        FAILURE,
        /** 成功も失敗も同じ種類で、結果は出来事が持つ（種類からは決められない）。 */
        FROM_EVENT
    }

    private final ResultRule resultRule;

    private final boolean dslOperation;

    AuditEventType(ResultRule resultRule, boolean dslOperation) {
        this.resultRule = resultRule;
        this.dslOperation = dslOperation;
    }

    /** 種類から決まる結果を返す（{@link AuditEventFactory#resultOf(AuditEventType)} が使う）。 */
    ResultRule resultRule() {
        return resultRule;
    }

    /**
     * DSL の操作の種類かを返す（Intent 260923-dsl-schema-loader の U4。書き込みに失敗したときの ERROR に DSL の項目を載せる）。
     *
     * @return DSL の操作の種類なら true
     */
    public boolean isDslOperation() {
        return dslOperation;
    }
}
