# メール（mail）のテストの PCL

`backend/src/test/java/cherry/mastersmith/mail/` の下のテストを、マトリクス型の PCL に書き起こしたものです（`testsupport/` はテストの部品のため表にしません）。書き方は `docs/pcl/README.md` に従います。

## 対象のテストのファイル

| ファイル | 層 |
|---|---|
| `backend/src/test/java/cherry/mastersmith/mail/MailBoundaryArchitectureTest.java` | Arch |
| `backend/src/test/java/cherry/mastersmith/mail/config/EncryptionModeTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/config/MailConfigTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/config/MailConfigurationIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/mail/config/MailSettingsTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/domain/MailRequestTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/domain/MailRequestValidationPropertyTest.java` | Prop |
| `backend/src/test/java/cherry/mastersmith/mail/domain/MailRequestValidationTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/domain/MailSendResultTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/domain/MailUnexpectedExceptionTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/service/SmtpMailSenderTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/template/InvitationTemplateContentTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/template/MailTemplateLintTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/template/MailTemplateRegistryTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/template/RenderedMailInspectorPropertyTest.java` | Prop |
| `backend/src/test/java/cherry/mastersmith/mail/template/RenderedMailInspectorTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/transport/MailHeaderInjectionIT.java` | IT（3巡目 伏せ字で、もとの `MailSecretLeakIT#inputErrorLeaksNothing` を `#inputErrorLogsOnlyTheKeys` として移した） |
| `backend/src/test/java/cherry/mastersmith/mail/transport/MailSendFailureIT.java` | IT（3巡目 伏せ字で、もとの `MailSecretLeakIT#connectionFailuresLeakNothing`・`#refusalLeaksNothing` を同じ名前で移した） |
| `backend/src/test/java/cherry/mastersmith/mail/transport/MailSendIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/mail/transport/MailTlsIT.java` | IT |
| `backend/src/test/java/cherry/mastersmith/mail/transport/SendFailureClassifierTest.java` | Unit |
| `backend/src/test/java/cherry/mastersmith/mail/transport/SmtpMailTransportTest.java` | Unit |

## 表の目次

- domain
  - MailRequest（送信の依頼の値の型）
  - MailRequestValidation（送信の依頼の確かめ）：言語・テンプレート・規則の順
  - MailRequestValidation（送信の依頼の確かめ）：宛先
  - MailRequestValidation（送信の依頼の確かめ）：差し込みの値
  - MailSendResult（送信の結果の値の型）
  - MailUnexpectedException（想定外の失敗の例外）
- config
  - EncryptionMode.classify（暗号化の方式の分類）
  - MailSettings.inspect（設定の点検）：未設定・使える
  - MailSettings.inspect（設定の点検）：誤りの行
  - MailConfig（起動のときの設定の点検と送信の部品の作成）
- template
  - MailTemplateRegistry（テンプレートの準備と描画）
  - テンプレートのファイルの検査（MailTemplateLint：本番とテスト用のすべてのテンプレート）
  - 招待のテンプレートの中身（invitation）
  - RenderedMailInspector（件名と言語の取り出し）
- transport と service
  - SendFailureClassifier（送信の失敗の分類）
  - SmtpMailTransport（メールの組み立てと1回だけの送信）
  - SmtpMailSender（MailSender.send の入口の流れ・ログ・Observation）
  - MailSender.send（実際の SMTP への送信：成功・失敗の分類・TLS）
- 構造の検査
  - 構造の決まり（mail の境界）

## 重複候補の要約

各表の「重複候補」の記述は 32 件です（表をまたぐ組は両方の表から挙げたものを含みます）。段3（重複を消す）では、どれもまとめる候補か、層の価値がある組・境界の別の値として残す組のため、何も消していません。目立つものは次のとおりです。 段4（重複をまとめる）でも、テストのコードは変えていません。まとめる候補は、片方を消して他方に任せる形・表明を外して絞る形（共通の決まりの 4。段4の依頼で個別に挙げたテストではない）・層が違う組・テストごとにアプリを起こすクラスの組（1クラスにしても起動は減らない）のため、各表の変換メモに「残した（まとめない）」と理由を書きました。

2巡目 段1（テストの時間）で、次の3つを行った（アプリの起動は mail の結合テストの全体で 25 回から 14 回になった）。

- 消した: `MailTlsIT#sendsOverStarttls` は `MailSendFailureIT#authenticationAccepted` に含まれる（同じ STARTTLS 必須・名前の合う証明書で送れて1通届く。後者は認証も通す）。
- 消した: `MailConfigurationIT#startsWithoutSetting`（`MailConfigTest#noHostNoSender` と `SmtpMailSenderTest` の NOT_CONFIGURED に含まれる）と、`MailConfigurationIT#invalidSettingWarnsOnce` の5行のうち4行（`MailSettingsTest#invalidRows` と残した1行（資格情報あり・暗号化なし。`MailConfigTest#invalidSettingLogsOneWarning` と同じ組）に含まれる）。
- まとめた: `MailSendFailureIT` の4本（閉じた番号・応答なし・認証の拒否・宛先の拒否）を、同じ受け手・同じ結果の組の `MailSecretLeakIT` の同じ場面にまとめた（接続の数・メールが届かない・待ち続けないの確かめを移した）。`MailSecretLeakIT` の成功と入力の誤りは、クラスで1回起動したアプリで送る。（3巡目 伏せ字で `MailSecretLeakIT` を消し、4つの場面を `MailSendFailureIT` へ戻した。下の段落）

3巡目 伏せ字（本体の型ごとの toString の上書きを外し、追跡の引数と戻り値を宣言の型で一律に伏せる形にした。機能ごとの `*SecretLeakIT` は `ApplicationSecretLeakIT` にまとめた）で、次の3つを行った。今は 19 枚の表・227 列（前は 20 枚・234 列）。

- 消した: 文字列の形（伏せ字）を確かめていた単体テストの3つのメソッド（`MailRequestTest#toStringHidesRecipientAndValues`・`MailSettingsTest#textFormsHideValues`・`RenderedMailInspectorTest#renderedMailToStringHidesContent`。MailRequest の表の C01、MailSettings.inspect の表の C07〜C10、RenderedMailInspector の表の C13）。MailSettings.inspect の表は、文字列化の列が無くなったため名前から「・文字列化」を外した。
- 消した・移した: `MailSecretLeakIT` を消し、「メールの秘密の値がログに出ないこと（MailSecretLeakIT）」の表（6 列）を外した。成功の送信（もとの C01）は `ApplicationSecretLeakIT.InvitationsAndMail#directMail`（architecture.md の「アプリ全体の漏えいの防止」の表）が受け持つ（もとの C01 だけが見ていた、sample のテンプレートの件名と本文の文面がログに出ないことの確かめは移していない）。接続の失敗・応答しない受け手・認証と宛先の拒否（もとの C02〜C05）は `MailSendFailureIT` へ戻し、入力の誤り（もとの C06）は `MailHeaderInjectionIT` へ移した。どれも実際の SMTP への送信の表の C16〜C20 に足した（2巡目 段1でこの表から秘密の値の表へ移した C06・C07・C09・C11 と同じ場面）。
- 移した先の準備: `MailSendFailureIT` の2本は、もとと同じく TRACE の設定で受け手ごとにアプリを起動し、止める前に水準を戻す（同じ JVM の後のテストへ TRACE を残さないため）。`MailHeaderInjectionIT#inputErrorLogsOnlyTheKeys` は、クラスで1回起動したアプリのまま送る間だけ TRACE にし、追跡が送信の入口を出していることの確かめを足した。

3巡目 層の重なり（同じ入力と結果を結合テストが確かめる単体テストを消す）で、`SmtpMailTransportTest#composesHtmlOnlyMessage`（SmtpMailTransport の表の C01）を消した（実際の SMTP への送信の表の C01・C03・C04 に含まれる）。今は 19 枚の表・226 列（前は 227 列）。機能の境界の表にまとめたとき（機能の間の依存の向きの規則を `FeatureDependencyArchitectureTest` の1つの表へ移した）、構造の決まり（mail の境界）の表から2列（C01・C03）を外した。今は 19 枚の表・224 列（前は 226 列）。調べの報告で消す区分だった次のテストは、挙がった結合テストが同じ入力か結果を確かめていないため、消さなかった（各表の変換メモ）。
- `MailRequestTest` の2件（作った後に元の Map を変えても及ばないこと・変えられないこと、Map そのものが null のとき空になること）
- `SmtpMailSenderTest#notConfigured`・`#validationFailure`・`#sentResultIsReturned`・`#failureLogsOneWarning`（設定の無い送信の NOT_CONFIGURED、ログの鍵と件数、Observation のタグ）
- `SmtpMailTransportTest#japaneseDisplayName`・`#classifiedFailure`（From のヘッダーの MIME の符号化、分類した失敗の例外の型の名前）

段1より前からの候補は次のとおり。
- `MailSendIT#oneConnectionPerSend` は `#sendsJapaneseMail` と同じ受け手・同じ依頼の形で、接続の数だけを見る。1本にまとめる候補。 段4でも残した（まとめない）: 1本にすると流れるケースの数が減るため。
- `MailRequestValidationTest#unsupportedLanguage`・`#badRecipientFormat` は、`@ValueSource` の各回で同じ null の確かめを繰り返す（同じ組の重複の実行）。
- 決まりで必要なテスト（メールのヘッダーへの差し込み・テンプレートの検査・SecretLeakIT・性質ベースのテスト・境界の構造の検査）は、消す候補ではなく「まとめる候補」として挙げています。

---

## domain

### MailRequest（送信の依頼の値の型）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| IN | IN-1 | **[作るときの値]** | | | |
| IN | IN-1.2 | └ 外から変えられる Map を渡し、作った後に元の Map を変える | ◯ | | |
| IN | IN-1.3 | └ 値が null の項目を持つ Map | | ◯ | |
| IN | IN-1.4 | └ Map そのものが null | | | ◯ |
| OU | OU-2 | **[variables]** | | | |
| OU | OU-2.1 | └ 作った時点の写しを持ち、元の Map の変更が及ばない | ◯ | | |
| OU | OU-2.2 | └ 変えようとすると UnsupportedOperationException | ◯ | | |
| OU | OU-2.3 | └ null の値の項目を残す（確かめの側で拒否させるため） | | ◯ | |
| OU | OU-2.4 | └ 空の Map になる | | | ◯ |

#### 2. 列とテストの対応表
- C02: `MailRequestTest#variablesAreAnUnmodifiableCopy` [Unit]
- C03: `MailRequestTest#nullValuesAreKept`（null の値の項目） [Unit]
- C04: `MailRequestTest#nullValuesAreKept`（null の Map） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。
- C01 は `TraceAspect` のログに個人に関する値を出さない決まり（Code Style）の裏付けのため、消す候補にしない、としていた。
- 消した（3巡目 伏せ字）: C01（`MailRequestTest#toStringHidesRecipientAndValues`。文字列の形はテンプレートの ID と言語だけで、宛先と差し込みの値が出ない）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-1.1 と OU-1 を外した）。追跡のログに宛先と値が出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と、実際の SMTP への送信の表の C16〜C20・`ApplicationSecretLeakIT.InvitationsAndMail#directMail`（architecture.md）が受け持つ。
- 残した（3巡目 層の重なり）: C02〜C04（`MailRequestTest` の2件）。調べの報告ではクラスごと消す区分（同じことを確かめる側は `MailHeaderInjectionIT`・`MailRequestValidationTest`）だったが、作った後に元の Map を変えても及ばないこと・変えられないこと（OU-2.1・2.2）と、Map そのものが null のとき空になること（OU-2.4）を確かめるテストはほかに無い。null の値の項目を残すこと（OU-2.3）は `MailRequestValidationTest#nullValuesAreRejected` が依頼を作って通すが、同じメソッドの中の null の Map の回が単体だけの確かめのため、メソッドごと残した。

### MailRequestValidation（送信の依頼の確かめ）：言語・テンプレート・規則の順

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** | | | | | | | | | | | |
| IN | IN-1.1 | └ ja | ◯ | | | | | | | | ◯ | ◯ | |
| IN | IN-1.2 | └ en | | ◯ | | | | | | | | | |
| IN | IN-1.3 | └ 対応しない言語（別の言語の符号） | | | ◯ | | | | | | | | |
| IN | IN-1.4 | └ 大文字の ja | | | | ◯ | | | | | | | |
| IN | IN-1.5 | └ 空文字 | | | | | ◯ | | | | | | |
| IN | IN-1.6 | └ 前に空白の付いた ja | | | | | | ◯ | | | | | |
| IN | IN-1.7 | └ null | | | | | | | ◯ | | | | |
| IN | IN-1.8 | └ 対応しない言語（順の確かめ） | | | | | | | | ◯ | | | |
| IN | IN-2 | **[テンプレート]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 一覧にある | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | |
| IN | IN-2.2 | └ 一覧に無い | | | | | | | | ◯ | ◯ | | ◯ |
| IN | IN-3 | **[宛先と値]** | | | | | | | | | | | |
| IN | IN-3.1 | └ すべての規則を満たす | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | ◯ |
| IN | IN-3.2 | └ 宛先に CR・LF、値に LF と null を含む | | | | | | | | ◯ | ◯ | ◯ | |
| OU | OU-1 | **[結果]** | | | | | | | | | | | |
| OU | OU-1.1 | └ 空（通る） | ◯ | ◯ | | | | | | | | | |
| OU | OU-1.2 | └ INVALID_INPUT | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | ◯ | |
| OU | OU-1.3 | └ TEMPLATE_ERROR | | | | | | | | | ◯ | | ◯ |

#### 2. 列とテストの対応表
- C01: `MailRequestValidationTest#validRequestPasses`（ja） [Unit]
- C02: `MailRequestValidationTest#validRequestPasses`（en） [Unit]
- C03: `MailRequestValidationTest#unsupportedLanguage`（別の言語の符号） [Unit]
- C04: `MailRequestValidationTest#unsupportedLanguage`（大文字） [Unit]
- C05: `MailRequestValidationTest#unsupportedLanguage`（空文字） [Unit]
- C06: `MailRequestValidationTest#unsupportedLanguage`（前に空白） [Unit]
- C07: `MailRequestValidationTest#unsupportedLanguage`（null。どの引数の回でも同じ確かめを繰り返す） [Unit]
- C08: `MailRequestValidationTest#firstFailureWins`（言語が先に効く） [Unit]
- C09: `MailRequestValidationTest#firstFailureWins`（テンプレートが宛先・値より先に効く） [Unit]
- C10: `MailRequestValidationTest#firstFailureWins`（テンプレートがあれば宛先・値の誤り） [Unit]
- C11: `MailRequestValidationTest#unknownTemplate` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C07 は `@ValueSource` の4回すべてで同じ null の確かめを繰り返す（同じ層・同じ組の4回の実行）。null を `@NullSource` などで1回にまとめる候補（小さい）。 段4の理由: null の確かめを `@NullSource` の1行に移すと、流れるケースの数が変わり（行が1つ増える）、データだけが違う同じ形のテストを表にする形（共通の決まりの 1）にも当たらない。今の形でも null の確かめは各行で行われ、確かめる中身は減っていない。
- 残した（まとめない）: C09 と C11 は「テンプレートが無ければ TEMPLATE_ERROR」が重なる。C09 は宛先・値の誤りより先に効く順を見るため、C11 は C09 にまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。

### MailRequestValidation（送信の依頼の確かめ）：宛先

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[宛先の改行]** | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ CR LF の後にヘッダーを足そうとする | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 末尾に LF | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 先頭に CR | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ ランダムな文字列の任意の位置に CR または LF（宛先・値のどちらか） | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2 | **[宛先の長さ]** | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 254 文字 | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.2 | └ 255 文字 | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-3 | **[宛先の形]** | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 大文字を含む（正規化されていない） | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-3.2 | └ 前に空白 | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-3.3 | └ 後ろに空白 | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-3.4 | └ @ が無い | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-3.5 | └ ドメインにドットが無い | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-3.6 | └ ローカル部が空 | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-3.7 | └ ローカル部に空白 | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-3.8 | └ @ が2つ続く | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-3.9 | └ 空文字 | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-3.10 | └ null | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-3.11 | └ ランダムなローカル部とドメインから作った候補 | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 空（通る） | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-1.2 | └ INVALID_INPUT | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| OU | OU-1.3 | └ 宛先の規則で通るものは CR・LF を含まず 254 文字以下（MailAddressRule） | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `MailRequestValidationTest#lineBreakInRecipient`（3つの引数） [Unit]
- C04: `MailRequestValidationPropertyTest#lineBreakIsAlwaysRejected` [Prop] — 宛先と値のどちらに入れるかも乱数で選ぶ
- C05・C06: `MailRequestValidationTest#recipientLengthBoundary`（254・255） [Unit]
- C07〜C15: `MailRequestValidationTest#badRecipientFormat`（9つの引数） [Unit]
- C16: `MailRequestValidationTest#badRecipientFormat`（null。どの引数の回でも同じ確かめを繰り返す） [Unit]
- C17: `MailRequestValidationPropertyTest#acceptedRecipientIsSafe` [Prop] — 対象は `MailAddressRule.isValid`

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01〜C03 と C04 は「宛先の CR・LF は INVALID_INPUT」が重なる（層は Unit と Prop）。性質ベースのテストは決まりで必要（Testing Posture）なため、C01〜C03 を代表1件にまとめる候補（小さい）。値の改行の列（次の表）とも重なる。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C16 は `@ValueSource` の9回すべてで同じ null の確かめを繰り返す。1回にまとめる候補（小さい）。 段4の理由: null の確かめを `@NullSource` の1行に移すと、流れるケースの数が変わり（行が1つ増える）、データだけが違う同じ形のテストを表にする形（共通の決まりの 1）にも当たらない。今の形でも null の確かめは各行で行われ、確かめる中身は減っていない。

### MailRequestValidation（送信の依頼の確かめ）：差し込みの値

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[変数の名前の組]** | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 一覧の名前が1つ欠ける | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.2 | └ 一覧に無い名前が余る | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 空の Map | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 一覧どおり | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[値（2つの変数のそれぞれで確かめる）]** | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ CR LF の後にヘッダーを足そうとする | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ 末尾に LF | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-2.3 | └ CR だけ | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.4 | └ 空文字 | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-2.5 | └ 半角空白1つ | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-2.6 | └ タブ | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-2.7 | └ 全角空白 | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-2.8 | └ 空白の混在 | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-2.9 | └ ランダムな空白だけの文字列（全角・制御の空白を含む） | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-2.10 | └ null（1つ目の変数） | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-2.11 | └ null（2つ目の変数） | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2.12 | └ 中身あり（前後の空白なし） | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-2.13 | └ 中身の前後に半角空白 | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2.14 | └ 中身の前後に全角空白 | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-2.15 | └ ランダムな文字列の任意の位置に CR または LF | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[結果]** | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 空（通る） | | | | | | | | | | | | | | | ◯ | ◯ | ◯ | |
| OU | OU-1.2 | └ INVALID_INPUT | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C03: `MailRequestValidationTest#variableNamesMustMatchExactly`（欠ける・余る・空） [Unit]
- C04〜C06: `MailRequestValidationTest#lineBreakInValue`（3つの引数。2つの変数のそれぞれに入れる） [Unit]
- C07〜C11: `MailRequestValidationTest#emptyOrBlankValuesAreRejected`（5つの引数。2つの変数のそれぞれ） [Unit]
- C12: `MailRequestValidationPropertyTest#blankValueIsAlwaysRejected` [Prop]
- C13・C14: `MailRequestValidationTest#nullValuesAreRejected` [Unit]
- C15〜C17: `MailRequestValidationTest#valuesWithContentPass`（3つの引数。2つの変数のそれぞれ） [Unit]
- C18: `MailRequestValidationPropertyTest#lineBreakIsAlwaysRejected`（値に入れた回。宛先の表の C04 と同じメソッド） [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C07〜C11 と C12 は「空白だけの値は INVALID_INPUT」が重なる（層は Unit と Prop）。C08〜C10（1種類の空白1つ）は C11（混在）と C12 に含まれるため、Unit の引数を空文字と混在の2つにまとめる候補。性質ベースのテストは決まりで必要なため残す。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 残した（まとめない）: C04〜C06 と C18 は「値の CR・LF は INVALID_INPUT」が重なる（Unit と Prop）。Unit は代表1件にまとめる候補（小さい）。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 値の中身の上限の長さは確かめていない（`[要確認: 値の長さの上限があるか]`）。

### MailSendResult（送信の結果の値の型）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[作り方]** | | | | | | |
| IN | IN-1.1 | └ sent() | ◯ | | | | | |
| IN | IN-1.2 | └ failed(種類)（MailFailureKind のすべての値） | | ◯ | | | | |
| IN | IN-1.3 | └ failed(null) | | | ◯ | | | |
| IN | IN-1.4 | └ FAILED と種類 null をコンストラクターに渡す | | | | ◯ | | |
| IN | IN-1.5 | └ SENT と種類ありをコンストラクターに渡す | | | | | ◯ | |
| IN | IN-1.6 | └ 結果も種類も null | | | | | | ◯ |
| OU | OU-1 | **[値]** | | | | | | |
| OU | OU-1.1 | └ SENT・種類 null・isSent が true | ◯ | | | | | |
| OU | OU-1.2 | └ FAILED・渡した種類・isSent が false | | ◯ | | | | |
| OU | OU-1.3 | └ toString は結果と種類だけ | | ◯ | | | | |
| OU | OU-2 | **[例外]** | | | | | | |
| OU | OU-2.1 | └ NullPointerException | | | ◯ | | | ◯ |
| OU | OU-2.2 | └ IllegalArgumentException | | | | ◯ | ◯ | |

#### 2. 列とテストの対応表
- C01: `MailSendResultTest#sentHasNoFailureKind` [Unit]
- C02: `MailSendResultTest#failedCarriesKind`（`@EnumSource` のすべての種類。種類ごとに同じ確かめのため1列にまとめた） [Unit]
- C03〜C06: `MailSendResultTest#inconsistentCombinationsAreRejected`（4つの組） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

### MailUnexpectedException（想定外の失敗の例外）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[包む例外]** | | | | | |
| IN | IN-1.1 | └ 文言に宛先を含む部品の例外1つ | ◯ | | | | |
| IN | IN-1.2 | └ 原因の連なり・MessagingException の次の例外・抑えた例外を持つ（文言に宛先） | | ◯ | | | |
| IN | IN-1.3 | └ 原因と抑えた例外が輪になる | | | ◯ | | |
| IN | IN-1.4 | └ 40 段を超える原因の連なり | | | | ◯ | |
| IN | IN-1.5 | └ null | | | | | ◯ |
| OU | OU-1 | **[文言と原因]** | | | | | |
| OU | OU-1.1 | └ 文言は決まった文で、宛先も部品の文言も含まない | ◯ | ◯ | | | |
| OU | OU-1.2 | └ 原因を付けない・包んだ地点のスタックトレースは残る | ◯ | | | | |
| OU | OU-2 | **[causeTypeNames]** | | | | | |
| OU | OU-2.1 | └ 連なりのすべての型の名前を決まった順に並べる | | ◯ | | | |
| OU | OU-2.2 | └ 輪で止まり、それぞれ1回だけ | | | ◯ | | |
| OU | OU-2.3 | └ 上限（MAX_CAUSES）の件数で切る | | | | ◯ | |
| OU | OU-2.4 | └ 空 | | | | | ◯ |

#### 2. 列とテストの対応表
- C01: `MailUnexpectedExceptionTest#fixedMessageWithoutCause` [Unit]
- C02: `MailUnexpectedExceptionTest#listsTypeNamesOfTheChain` [Unit]
- C03: `MailUnexpectedExceptionTest#cyclicChainStops` [Unit]
- C04: `MailUnexpectedExceptionTest#longChainIsCut` [Unit]
- C05: `MailUnexpectedExceptionTest#nullCause` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし。

## config

### EncryptionMode.classify（暗号化の方式の分類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[プロトコル]** | | | | | | | | | | | |
| IN | IN-1.1 | └ smtp | ◯ | | ◯ | ◯ | ◯ | ◯ | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-1.2 | └ null（smtp と同じ扱い） | | ◯ | | | | | | | | | |
| IN | IN-1.3 | └ smtps | | | | | | | ◯ | | | | |
| IN | IN-2 | **[設定の値]** | | | | | | | | | | | |
| IN | IN-2.1 | └ 何も無い | ◯ | ◯ | | | | | ◯ | | | | |
| IN | IN-2.2 | └ starttls.enable と starttls.required が true | | | ◯ | | | | | | | | |
| IN | IN-2.3 | └ 同上（大文字と小文字の混在） | | | | ◯ | | | | | | | |
| IN | IN-2.4 | └ starttls.enable だけ | | | | | ◯ | | | | | | |
| IN | IN-2.5 | └ starttls.required だけ | | | | | | ◯ | | | | | |
| IN | IN-2.6 | └ smtp の ssl.enable が true | | | | | | | | ◯ | | | |
| IN | IN-2.7 | └ smtp の ssl.enable と STARTTLS の両方 | | | | | | | | | ◯ | | |
| IN | IN-2.8 | └ 別のプロトコル（smtps）の ssl.enable だけ | | | | | | | | | | ◯ | |
| IN | IN-2.9 | └ smtp の ssl.enable が false | | | | | | | | | | | ◯ |
| OU | OU-1 | **[分類]** | | | | | | | | | | | |
| OU | OU-1.1 | └ NONE | ◯ | ◯ | | | ◯ | ◯ | | | | ◯ | ◯ |
| OU | OU-1.2 | └ STARTTLS | | | ◯ | ◯ | | | | | | | |
| OU | OU-1.3 | └ SMTPS | | | | | | | ◯ | ◯ | ◯ | | |

#### 2. 列とテストの対応表
- C01〜C11: `EncryptionModeTest#classify`（`@MethodSource("table")` の 11 行。順に対応） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: なし（分類の表の行ごとに1列）。`MailConfigTest#environmentVariablesForStarttls`（MailConfig の表の C02）は C03 と同じ分類を環境変数の結び付きを通して確かめるが、対象は結び付きのため別の表に置いた。

### MailSettings.inspect（設定の点検）：未設定・使える

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送信の部品]** | | | | | | |
| IN | IN-1.1 | └ 無い（null） | ◯ | ◯ | ◯ | | | |
| IN | IN-1.2 | └ ホストと既定の時間切れあり・暗号化なし・資格情報なし | | | | ◯ | | |
| IN | IN-1.3 | └ STARTTLS とユーザー名・パスワード | | | | | ◯ | |
| IN | IN-1.4 | └ smtps とユーザー名・パスワード | | | | | | ◯ |
| IN | IN-2 | **[送り元の設定（MastersmithMailProperties）]** | | | | | | |
| IN | IN-2.1 | └ 送り元・表示名とも null | ◯ | | | | | |
| IN | IN-2.2 | └ 空白の送り元と表示名だけ | | ◯ | | | | |
| IN | IN-2.3 | └ 設定そのものが null | | | ◯ | | | |
| IN | IN-2.4 | └ 正しい送り元・表示名なし | | | | ◯ | | ◯ |
| IN | IN-2.5 | └ 正しい送り元・日本語の表示名 | | | | | ◯ | |
| IN | IN-3 | **[確かめる対象]** | | | | | | |
| IN | IN-3.1 | └ 点検の結果 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[点検の結果]** | | | | | | |
| OU | OU-1.1 | └ NotConfigured | ◯ | ◯ | ◯ | | | |
| OU | OU-1.2 | └ Usable・方式 NONE | | | | ◯ | | |
| OU | OU-1.3 | └ Usable・方式 STARTTLS | | | | | ◯ | |
| OU | OU-1.4 | └ Usable・方式 SMTPS | | | | | | ◯ |
| OU | OU-2 | **[送り元のアドレス]** | | | | | | |
| OU | OU-2.1 | └ アドレスは設定どおり・表示名は既定の MasterSmith | | | | ◯ | | |
| OU | OU-2.2 | └ 表示名は設定どおりで、MIME の符号化（UTF-8）をした形 | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01〜C03: `MailSettingsTest#nothingConfigured`（3つの組） [Unit]
- C04: `MailSettingsTest#usableWithDefaultName` [Unit]
- C05・C06: `MailSettingsTest#usableWithCredentials`（STARTTLS・SMTPS） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 と C03 は「部品も送り元も無ければ NotConfigured」でほぼ同じ（設定そのものが null か、中が null か）。小さい。
- 重複候補: C04（Usable・NONE）は `MailConfigurationIT#usableSettingUsesSafeDefaults`（MailConfig の表の C12）・`MailConfigTest#environmentVariablesReachTheDottedKeys`（同 C01）と「使える設定は Usable」が重なる。IT はアプリ全体の起動と安全な既定を、MailConfigTest は環境変数の結び付きを確かめるため、どれも価値あり。
- C07〜C10 は、設定の値（資格情報・送り元）を `TraceAspect` のログに出さない決まりの裏付けのため、消す候補にしない、としていた。
- 消した（3巡目 伏せ字）: C07〜C10（`MailSettingsTest#textFormsHideValues`。点検の結果と送り元の設定の文字列の形）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-1.5・IN-2.6・IN-3.2・IN-3.3 と OU-3 を外した）。表の名前から「・文字列化」を外した。設定の値がログに出ないことは、宣言の型で一律に伏せる追跡の部品（common.md の「MaskingTraceInterceptor」）と `ApplicationSecretLeakIT`（architecture.md）の起動の確かめが受け持つ。

### MailSettings.inspect（設定の点検）：誤りの行

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送信の部品]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 正しい（ホストあり・既定の時間切れ） | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | ◯ | ◯ | |
| IN | IN-1.2 | └ 無い（null） | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-1.3 | └ 空白のホスト | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-1.4 | └ 番号が 0 | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-1.5 | └ 番号が 65536 | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-1.6 | └ 知らないプロトコル | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-1.7 | └ 応答の時間切れが 0 | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-1.8 | └ 接続の時間切れが負 | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-1.9 | └ 書き込みの時間切れが数でない | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-1.10 | └ 時間切れが空文字 | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-1.11 | └ smtps で smtps の時間切れが数でない | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-1.12 | └ 空のホスト・番号が 70000 | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[資格情報と暗号化]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ 資格情報なし | | ◯ | ◯ | ◯ | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-2.2 | └ STARTTLS でユーザー名だけ | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-2.3 | └ STARTTLS でパスワードだけ | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-2.4 | └ 両方あり・暗号化なし | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-2.5 | └ 両方あり・starttls.enable だけ（平文で送られうる） | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-2.6 | └ 暗号化なしでユーザー名だけ | | | | | | | | | | | | | | | | | | | ◯ |
| IN | IN-3 | **[送り元の設定]** | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ 正しい | ◯ | ◯ | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | |
| IN | IN-3.2 | └ 送り元が無い | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-3.3 | └ 送り元が形に合わない（大文字を含む） | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-3.4 | └ 送り元に改行（ヘッダーを足そうとする） | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.5 | └ 表示名に改行 | | | | | | ◯ | | | | | | | | | | | | | |
| IN | IN-3.6 | └ @ の無い送り元・CR を含む表示名 | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[点検の結果]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ Invalid | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-2 | **[問題の項目（項目の名前だけ）]** | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ ホスト | ◯ | ◯ | | | | | | | | | | | | | | | | | |
| OU | OU-2.2 | └ 送り元 | | | ◯ | ◯ | ◯ | | | | | | | | | | | | | | |
| OU | OU-2.3 | └ 表示名 | | | | | | ◯ | | | | | | | | | | | | | |
| OU | OU-2.4 | └ パスワード | | | | | | | ◯ | | | | | | | | | | | | |
| OU | OU-2.5 | └ ユーザー名 | | | | | | | | ◯ | | | | | | | | | ◯ | ◯ | |
| OU | OU-2.6 | └ 番号 | | | | | | | | | ◯ | ◯ | | | | | | | | | |
| OU | OU-2.7 | └ プロトコル | | | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.8 | └ 当たる時間切れの設定の鍵（プロトコルに合わせた鍵） | | | | | | | | | | | | ◯ | ◯ | ◯ | ◯ | ◯ | | | |
| OU | OU-2.9 | └ ホスト・送り元・表示名・パスワード・番号を決まった順ですべて集める | | | | | | | | | | | | | | | | | | | ◯ |

#### 2. 列とテストの対応表
- C01〜C18: `MailSettingsTest#invalidRows`（`@MethodSource("invalidRows")` の 18 行。順に対応） [Unit]
- C19: `MailSettingsTest#collectsAllProblems` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C12（応答の時間切れ 0）と C15（空文字）は同じ鍵・同じ結果で、値の種類だけが違う。境界の別の値のため残してよい（小さい）。
- 2巡目 段1: `MailConfigurationIT#invalidSettingWarnsOnce` の5行（MailConfig の表の C07〜C11）を、この表の C17（資格情報あり・暗号化なし）と同じ行の1行（MailConfig の表の C09）に絞った。消した4行（空白のホスト・送り元無し・時間切れ 0・番号の範囲外）は、この表の C02・C03・C12・C09/C10 が同じ点検の行を確かめる。
- `MailConfigTest#invalidSettingLogsOneWarning`（MailConfig の表の C04）も C17 と同じ点検の行（資格情報あり・暗号化なし → ユーザー名）。

### MailConfig（起動のときの設定の点検と送信の部品の作成）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C09 | C12 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[起動の形]** | | | | | | | |
| IN | IN-1.1 | └ MailConfig と送信の自動構成だけ（環境変数の形の設定） | ◯ | ◯ | ◯ | ◯ | | | |
| IN | IN-1.2 | └ アプリ全体（内部DB は H2） | | | | | | ◯ | ◯ |
| IN | IN-1.3 | └ 状態の名前の関数を直接呼ぶ | | | | | ◯ | | |
| IN | IN-2 | **[メールの設定]** | | | | | | | |
| IN | IN-2.1 | └ 何も無い | | | ◯ | | | | |
| IN | IN-2.2 | └ ホスト・番号・3つの時間切れ・送り元 | ◯ | | | | | | |
| IN | IN-2.3 | └ STARTTLS の enable と required・時間切れ・送り元 | | ◯ | | | | | |
| IN | IN-2.4 | └ 資格情報あり・暗号化なし | | | | ◯ | | ◯ | |
| IN | IN-2.9 | └ 届かない番号・送り元・表示名（使える設定） | | | | | | | ◯ |
| OU | OU-1 | **[点検の結果の Bean]** | | | | | | | |
| OU | OU-1.1 | └ NotConfigured | | | ◯ | | | | |
| OU | OU-1.2 | └ Usable | ◯ | | | | | | ◯ |
| OU | OU-1.3 | └ Usable・方式 STARTTLS | | ◯ | | | | | |
| OU | OU-1.4 | └ Invalid（アプリは起動したまま） | | | | ◯ | | ◯ | |
| OU | OU-2 | **[送信の部品]** | | | | | | | |
| OU | OU-2.1 | └ JavaMailSenderImpl を作らない | | | ◯ | | | | |
| OU | OU-2.2 | └ 環境変数が点の付いた鍵に結び付き、時間切れが部品に届く | ◯ | | | | | | |
| OU | OU-2.3 | └ 安全な既定（mail.debug が false・両プロトコルの時間切れ 3000・サーバーの名前の確かめ・TLS の版・メールの部品のロガーが OFF） | | | | | | | ◯ |
| OU | OU-2.4 | └ 起動のときに SMTP へ接続しない・ヘルスチェックは UP で status だけ・メールのヘルスの Bean が無い | | | | | | | ◯ |
| OU | OU-4 | **[ログ]** | | | | | | | |
| OU | OU-4.1 | └ WARN が出ない | | | ◯ | | | | ◯ |
| OU | OU-4.2 | └ 点検の INFO が1件（NOT_CONFIGURED・UNUSED） | | | ◯ | | | | |
| OU | OU-4.3 | └ 点検の INFO が1件（CONFIGURED・NONE） | | | | | | | ◯ |
| OU | OU-4.4 | └ WARN が1件だけで、問題の項目の名前だけを持つ | | | | ◯ | | ◯ | |
| OU | OU-4.5 | └ ログに設定の値（資格情報・ホスト・送り元・表示名）が出ない | | | | ◯ | | ◯ | ◯ |
| OU | OU-5 | **[状態の名前]** | | | | | | | |
| OU | OU-5.1 | └ NOT_CONFIGURED・INVALID・暗号化は UNUSED | | | | | ◯ | | |

#### 2. 列とテストの対応表
- C01: `MailConfigTest#environmentVariablesReachTheDottedKeys` [Unit]
- C02: `MailConfigTest#environmentVariablesForStarttls` [Unit]
- C03: `MailConfigTest#noHostNoSender` [Unit]
- C04: `MailConfigTest#invalidSettingLogsOneWarning` [Unit]
- C05: `MailConfigTest#stateNames` [Unit]
- C09: `MailConfigurationIT#invalidSettingWarnsOnce`（資格情報あり暗号化なし） [IT]（2巡目 段1で、5行の `@MethodSource("invalidSettings")` を、この1行の `@Test` にした）
- C12: `MailConfigurationIT#usableSettingUsesSafeDefaults` [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段1）: C06（`MailConfigurationIT#startsWithoutSetting`）は C03 と「SmtpMailSender」の表の C01 に含まれる。設定が無ければ部品を作らず、警告なしで NOT_CONFIGURED・UNUSED の INFO が1件（C03。`MailConfig` の点検の同じ分岐）、送ると NOT_CONFIGURED で isConfigured が false（「SmtpMailSender」の表の C01。`SmtpMailSender` の設定の状態の分岐）。設定が無いアプリ全体の起動の配線は、メールの設定を持たないほかの結合テストの起動のすべてと、招待の SMTP の設定なしの 503（`InvitationAdminApiIT#notConfigured`。実際の起動で isConfigured が false）が確かめる。受け手に接続しないことは、設定が無く接続先そのものが無いため、C03 の部品を作らないことに含まれる。
- 消した（2巡目 段1）: C07・C08・C10・C11（`MailConfigurationIT#invalidSettingWarnsOnce` の空白のホスト・送り元無し・時間切れ 0・番号の範囲外の4行）は、C09 と「MailSettings.inspect：誤りの行」の表に含まれる。点検の行の判定は `MailSettings.inspect` だけで決まり、4行とも誤りの行の表（C02・C03・C12・C09/C10）が同じ点検の行を確かめる。誤りの WARN が1件で項目の名前だけを持ち値が出ないこと・アプリが起動を続けることは、残した C09 と C04 が同じ分岐（`MailConfig` の誤りの WARN）で確かめる。アプリの起動が5回から1回になった。
- 残した（まとめない）: C04 と C09 は同じ設定（資格情報あり・暗号化なし）で、Invalid・警告1件・値が出ないの組が同じ（Unit と IT）。IT はアプリ全体が起動を続けること・出力の全体に値が出ないことも見るため、誤りの行の代表として残した。
- C12 の値を出さない確かめは、メールアドレスをログに含めない決まり（Forbidden）の裏付けのため残す。

## template

### MailTemplateRegistry（テンプレートの準備と描画）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧と置き場]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-1.1 | └ テスト用の一覧（sample・multiline）と置き場 | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | | | | | | ◯ | | | |
| IN | IN-1.2 | └ 本番の一覧と置き場 | | | | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-1.3 | └ sample だけの一覧・en のファイルが無い置き場 | | | | | | | | | | | ◯ | | | | | | | | | | | |
| IN | IN-1.4 | └ sample だけの一覧・構文の誤りのファイル | | | | | | | | | | | | ◯ | | | | | | | | | | |
| IN | IN-1.5 | └ sample だけの一覧・一覧に無いテンプレートのファイル | | | | | | | | | | | | | ◯ | | | | | | | | | |
| IN | IN-1.6 | └ sample だけの一覧・名前の規則に合わないファイル | | | | | | | | | | | | | | ◯ | | | | | | | | |
| IN | IN-1.7 | └ 空の一覧・無い置き場 | | | | | | | | | | | | | | | ◯ | | | | | | | |
| IN | IN-1.8 | └ 空の一覧・テンプレートを置かない場所 | | | | | | | | | | | | | | | | ◯ | | | | | | |
| IN | IN-1.9 | └ 同じ ID が2つある一覧 | | | | | | | | | | | | | | | | | | ◯ | | | | |
| IN | IN-2 | **[描画の依頼]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.1 | └ sample・ja | ◯ | | | ◯ | | | | | | | | | | | | | | | | | | |
| IN | IN-2.2 | └ sample・en | | ◯ | | | | | | | | | | | | | | | | | | | | |
| IN | IN-2.3 | └ 知らない ID | | | | | ◯ | | | | | | | | | | | | | | | | | |
| IN | IN-2.4 | └ 知らない言語 | | | | | | ◯ | | | | | | | | | | | | | | | | |
| IN | IN-2.5 | └ ID と言語が null | | | | | | | ◯ | | | | | | | | | | | | | | | |
| IN | IN-2.6 | └ 200 件を 8 スレッドで並べて描く（ja・en と値が件ごとに違う） | | | | | | | | | | | | | | | | | | | ◯ | | | |
| IN | IN-3 | **[問い合わせ]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-3.1 | └ contains(null) | | | | | | | | ◯ | | | | | | | | | | | | | | |
| IN | IN-3.2 | └ ある ID の変数の名前 | | | | | | | | | ◯ | | | | | | | | ◯ | | | | | |
| IN | IN-3.3 | └ 無い ID の変数の名前 | | | | | | | | | | ◯ | | | | | | | | | | | | |
| IN | IN-3.4 | └ 準備したテンプレートの名前の一覧 | | | ◯ | | | | | | | | | | | | | | ◯ | | | | | |
| IN | IN-4 | **[定義（MailTemplateDefinition）]** | | | | | | | | | | | | | | | | | | | | | | |
| IN | IN-4.1 | └ 大文字を含む ID | | | | | | | | | | | | | | | | | | | | ◯ | | |
| IN | IN-4.2 | └ _ を含む ID | | | | | | | | | | | | | | | | | | | | | ◯ | |
| IN | IN-4.3 | └ 数字で始まる変数の名前 | | | | | | | | | | | | | | | | | | | | | | ◯ |
| OU | OU-1 | **[描画]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 依頼の言語の lang と文面で、もう一方の言語の文面を含まない | ◯ | ◯ | | | | | | | | | | | | | | | | | | | | |
| OU | OU-1.2 | └ 先頭が DOCTYPE で、ライセンスのヘッダーも {{ も残らない | | | | ◯ | | | | | | | | | | | | | | | | | | |
| OU | OU-1.3 | └ 空（描かない） | | | | | ◯ | ◯ | ◯ | | | | | | | | | | | | | | | |
| OU | OU-1.4 | └ どの件も自分の値で正しく描く | | | | | | | | | | | | | | | | | | | ◯ | | | |
| OU | OU-2 | **[準備]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-2.1 | └ テンプレート_言語 の名前が両言語そろう | | | ◯ | | | | | | | | | | | | | | ◯ | | | | | |
| OU | OU-2.2 | └ 準備の例外（MISSING・ID と言語） | | | | | | | | | | | ◯ | | | | | | | | | | | |
| OU | OU-2.3 | └ 準備の例外（PARSE_ERROR・ID と言語） | | | | | | | | | | | | ◯ | | | | | | | | | | |
| OU | OU-2.4 | └ 準備の例外（UNKNOWN_TEMPLATE・ID と言語） | | | | | | | | | | | | | ◯ | | | | | | | | | |
| OU | OU-2.5 | └ 準備の例外（INVALID_NAME） | | | | | | | | | | | | | | ◯ | | | | | | | | |
| OU | OU-2.6 | └ 例外は原因を持たず、文言にテンプレートの中身を含まない | | | | | | | | | | | ◯ | ◯ | ◯ | | | | | | | | | |
| OU | OU-2.7 | └ 準備でき、名前の一覧が空 | | | | | | | | | | | | | | | ◯ | ◯ | | | | | | |
| OU | OU-2.8 | └ IllegalArgumentException | | | | | | | | | | | | | | | | | | ◯ | | ◯ | ◯ | ◯ |
| OU | OU-3 | **[問い合わせの結果]** | | | | | | | | | | | | | | | | | | | | | | |
| OU | OU-3.1 | └ false | | | | | | | | ◯ | | | | | | | | | | | | | | |
| OU | OU-3.2 | └ 定義どおりの変数の名前の組 | | | | | | | | | ◯ | | | | | | | | ◯ | | | | | |
| OU | OU-3.3 | └ 空 | | | | | | | | | | ◯ | | | | | | | | | | | | |

#### 2. 列とテストの対応表
- C01・C02: `MailTemplateRegistryTest#rendersOnlyWithTheRequestedLanguage`（ja・en） [Unit]
- C03: `MailTemplateRegistryTest#rendersOnlyWithTheRequestedLanguage`（準備した名前の一覧） [Unit]
- C04: `MailTemplateRegistryTest#headerCommentIsNotRendered` [Unit]
- C05〜C10: `MailTemplateRegistryTest#unknownTemplateOrLanguage`（6つの確かめ） [Unit]
- C11〜C13: `MailTemplateRegistryTest#preparationFailures`（`@CsvSource` の3行） [Unit]
- C14: `MailTemplateRegistryTest#invalidFileName` [Unit]
- C15・C16: `MailTemplateRegistryTest#emptyCatalog`（無い置き場・テンプレートを置かない場所） [Unit]
- C17: `MailTemplateRegistryTest#productionCatalog` [Unit]
- C18: `MailTemplateRegistryTest#duplicatedTemplateId` [Unit]
- C19: `MailTemplateRegistryTest#concurrentRendering` [Unit]
- C20〜C22: `MailTemplateRegistryTest#definitionValidation`（3つの組） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C03 と C17 は「準備した名前の一覧が両言語そろう」が同じ（一覧がテスト用か本番か）。C17 は本番の一覧の実在を見るため価値あり。
- 重複候補（表をまたぐ）: C17 は `MailTemplateLintTest#filesMatchTheCatalogs`（テンプレートのファイルの検査の表の C01）と、本番の置き場に招待のテンプレートが両言語あることで重なる。小さい。
- 準備の例外の文言に ID・言語・理由が入ることは、理由・ID・言語の取り出しで確かめるだけで、文言そのものは「{{ と href を含まない」だけを見る。

### テンプレートのファイルの検査（MailTemplateLint：本番とテスト用のすべてのテンプレート）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 | C21 | C22 | C23 | C24 | C25 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[一覧とテンプレート]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 本番の一覧の invitation |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  |
| IN | IN-1.2 | └ テスト用の一覧の sample |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |
| IN | IN-1.3 | └ テスト用の一覧の multiline |  |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |  |  |  |  | ◯ | ◯ |
| IN | IN-1.4 | └ 本番とテスト用の置き場の *.html のすべて | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2 | **[言語]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ ja |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  |
| IN | IN-2.2 | └ en |  |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |  | ◯ |
| IN | IN-3 | **[検査]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ ソースの文字列を調べる |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ HTML のタグの中の差し込みを調べる |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 差し込みのタグの変数の名前を集める |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ すべての変数に HTML の危険な5文字を含む値を入れて描く |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[置き場]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ ファイルの数が「定義の数 × 言語の数」と一致する | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2 | **[ソース]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ エスケープしない差し込み・部分テンプレート・区切りの変更のタグが無い |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 属性の中の差し込みはすべて二重引用符の中にある |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 使う変数の名前の組が一覧の定義と一致する |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-3 | **[描いた結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 危険な文字がすべてエスケープされて出る |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.2 | └ {{ とライセンスのヘッダーが残らない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.3 | └ 件名が取り出せ、空でなく {{ やヘッダーを含まない |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-3.4 | └ lang 属性が依頼の言語 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `MailTemplateLintTest#filesMatchTheCatalogs`（本番とテストの両方の置き場を1つのループで確かめる） [Unit]
- C02〜C07: `MailTemplateLintTest#noForbiddenTags`（`@MethodSource("templates")` の6組。順に invitation の ja・en、sample の ja・en、multiline の ja・en） [Unit]
- C08〜C13: `MailTemplateLintTest#attributeInterpolationsAreDoubleQuoted`（`@MethodSource("templates")` の6組。順に invitation の ja・en、sample の ja・en、multiline の ja・en） [Unit]
- C14〜C19: `MailTemplateLintTest#variableNamesMatchTheCatalog`（`@MethodSource("templates")` の6組。順に invitation の ja・en、sample の ja・en、multiline の ja・en） [Unit]
- C20〜C25: `MailTemplateLintTest#renderedMailIsSafeAndComplete`（`@MethodSource("templates")` の6組。順に invitation の ja・en、sample の ja・en、multiline の ja・en） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: 同じ表の中に同じ IN・OU の組は無い（テンプレート・言語・検査の組ごとに1列）。
- 残した（まとめない）: C20・C21（本番の invitation を描いた結果）は、`InvitationTemplateContentTest#noDateNameOrHeader`（招待のテンプレートの表の C07・C08）と「{{ とライセンスのヘッダーが残らず、件名が空でない」が重なる。招待の表の側は日付・年が出ないことも見るため、重なる確かめをこの表へまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 重複候補（表をまたぐ）: テスト用の sample の描画（C22・C23）は、`MailTemplateRegistryTest#headerCommentIsNotRendered`（MailTemplateRegistry の表の C04）と「ヘッダーも {{ も残らない」が重なる。Registry の側は先頭が DOCTYPE であることも見る。小さい。
- この検査は、メールの本文にエスケープしない差し込みを使わない決まり（Forbidden）と、メールの必須のテスト（team.md）の裏付けのため、消す候補にしない。

### 招待のテンプレートの中身（invitation）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[言語]** | | | | | | | | |
| IN | IN-1.1 | └ ja | ◯ | | ◯ | | ◯ | | ◯ | |
| IN | IN-1.2 | └ en | | ◯ | | ◯ | | ◯ | | ◯ |
| IN | IN-2 | **[有効の時間の値]** | | | | | | | | |
| IN | IN-2.1 | └ 24 | ◯ | ◯ | | | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2.2 | └ 48 | | | ◯ | ◯ | | | | |
| IN | IN-3 | **[登録の URL]** | | | | | | | | |
| IN | IN-3.1 | └ 断片（#token=）に 43 文字のトークンを持つ URL | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[本文]** | | | | | | | | |
| OU | OU-1.1 | └ lang 属性と title（件名）が言語どおり | ◯ | ◯ | | | | | | |
| OU | OU-1.2 | └ 有効の時間の文が変数の値で出る | ◯ | ◯ | | | | | | |
| OU | OU-1.3 | └ 招待された・ログインできる・心当たりが無ければ何もしなくてよい旨 | ◯ | ◯ | | | | | | |
| OU | OU-1.4 | └ en の本文に日本語の文面が混ざらない | | ◯ | | | | | | |
| OU | OU-1.5 | └ 48 だけが出て 24 が出ない（数は変数からだけ） | | | ◯ | ◯ | | | | |
| OU | OU-2 | **[リンク]** | | | | | | | | |
| OU | OU-2.1 | └ href が URL のままで、URL が本文にも文字で出る | | | | | ◯ | ◯ | | |
| OU | OU-2.2 | └ リンクの文言が説明的（「こちら」などでない） | | | | | ◯ | ◯ | | |
| OU | OU-3 | **[出てはいけないもの]** | | | | | | | | |
| OU | OU-3.1 | └ 期限の日付・年・ライセンスのヘッダー・{{ が無い | | | | | | | ◯ | ◯ |
| OU | OU-3.2 | └ 件名が取り出せて空でない | | | | | | | ◯ | ◯ |

#### 2. 列とテストの対応表
- C01: `InvitationTemplateContentTest#japaneseBody` [Unit]
- C02: `InvitationTemplateContentTest#englishBody` [Unit]
- C03・C04: `InvitationTemplateContentTest#validityFollowsTheVariable`（ja・en） [Unit]
- C05・C06: `InvitationTemplateContentTest#linkAndUrlText`（ja・en） [Unit]
- C07・C08: `InvitationTemplateContentTest#noDateNameOrHeader`（ja・en） [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C07・C08 の「ライセンスのヘッダー・{{ が無い・件名が空でない」は、`MailTemplateLintTest#renderedMailIsSafeAndComplete`（テンプレートのファイルの検査の表の C20・C21）と重なる。こちらにしかない「日付・年が出ない」を残し、重なる確かめは片方にまとめる候補（小さい）。 段4の理由: 片方を消して他方に任せる形（または表明を外して絞る形）は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- 招待した人の名前が出ないことは、変数に名前が無いことで担保している（テスト名は no inviter name だが、名前の値の不在を直接は見ない。`[要確認: 名前が出ないことの確かめは変数の組の一致で足りるか]`）。

### RenderedMailInspector（件名と言語の取り出し）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[title]** | | | | | | | | | | | | | |
| IN | IN-1.1 | └ 改行・タブ・文字参照・日本語を含む | ◯ | | | | | | | | | | | | |
| IN | IN-1.2 | └ 改行の文字参照の後にヘッダーを足そうとする | | ◯ | | | | | | | | | | | |
| IN | IN-1.3 | └ title が無い | | | ◯ | | | | | | | | | | |
| IN | IN-1.4 | └ 空の title | | | | ◯ | | | | | | | | | |
| IN | IN-1.5 | └ 空白（全角を含む）だけの title | | | | | ◯ | | | | | | | | |
| IN | IN-1.6 | └ ふつうの件名 | | | | | | ◯ | ◯ | ◯ | ◯ | | | | |
| IN | IN-1.7 | └ 改行・タブ・全角や特別な空白・文字参照・日本語をランダムに組んだ文面 | | | | | | | | | | | | | ◯ |
| IN | IN-2 | **[html の lang 属性（依頼の言語は ja）]** | | | | | | | | | | | | | |
| IN | IN-2.1 | └ lang="ja" | ◯ | | ◯ | ◯ | ◯ | | | | | | | | |
| IN | IN-2.2 | └ lang が無い | | | | | | ◯ | | | | | | | |
| IN | IN-2.3 | └ 別の言語 | | | | | | | ◯ | | | | | | |
| IN | IN-2.4 | └ 空の lang | | | | | | | | ◯ | | | | | |
| IN | IN-2.5 | └ xml:lang だけ | | | | | | | | | ◯ | | | | |
| IN | IN-2.6 | └ 単一引用符の lang（ほかの属性の後） | | | | | | | | | | ◯ | | | |
| IN | IN-2.7 | └ 大文字の要素と属性・引用符なし | | | | | | | | | | | ◯ | | |
| IN | IN-2.8 | └ html 要素が無く body に lang | | | | | | | | | | | | ◯ | |
| OU | OU-1 | **[件名]** | | | | | | | | | | | | | |
| OU | OU-1.1 | └ 文字参照を戻し、空白を1つにまとめ、前後を削る | ◯ | | | | | | | | | | | | |
| OU | OU-1.2 | └ 改行の文字参照も空白1つになり、改行を含まない | | ◯ | | | | | | | | | | | |
| OU | OU-1.3 | └ 取り出せたときは空でなく CR・LF・連続の空白・前後の空白を含まない | | | | | | | | | | | | | ◯ |
| OU | OU-2 | **[inspect の結果]** | | | | | | | | | | | | | |
| OU | OU-2.1 | └ テンプレートの ID・言語・件名を持つ | ◯ | | | | | | | | | | | | |
| OU | OU-2.2 | └ 空 | | | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | | | | |
| OU | OU-3 | **[lang の取り出し]** | | | | | | | | | | | | | |
| OU | OU-3.1 | └ 属性の値を返す | | | | | | | | | | ◯ | ◯ | | |
| OU | OU-3.2 | └ 空 | | | | | | | | | | | | ◯ | |

#### 2. 列とテストの対応表
- C01: `RenderedMailInspectorTest#subjectFromTitle` [Unit]
- C02: `RenderedMailInspectorTest#encodedLineBreakIsCollapsed` [Unit]
- C03〜C05: `RenderedMailInspectorTest#missingOrEmptyTitle`（3つの引数） [Unit]
- C06〜C09: `RenderedMailInspectorTest#missingOrDifferentLang`（4つの引数） [Unit]
- C10〜C12: `RenderedMailInspectorTest#langForms`（3つの確かめ） [Unit]
- C14: `RenderedMailInspectorPropertyTest#subjectIsASingleCleanLine` [Prop]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C02 と C14 は「改行の文字参照を含んでも件名に改行が入らない」が重なる（Unit と Prop）。C02 はヘッダーを足そうとする具体の形を見る回帰に近い確かめのため、まとめる候補にとどめる。 段4の理由: 性質ベースのテスト（決まりで要る）と例の列は形が違い、例の列を外す・絞る形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。 C02 はヘッダーを足そうとする具体の形を見る回帰に近い確かめでもある。
- 重複候補: C04（空の title）と C05（空白だけ）は同じ OU。境界の別の値のため残してよい（小さい）。
- 件名のヘッダーへの差し込みを止める決まり（SMTP_HEADER_INJECTION）の裏付けのため、C02・C14 は消す候補にしない。
- 消した（3巡目 伏せ字）: C13（`RenderedMailInspectorTest#renderedMailToStringHidesContent`。描いたメールの文字列の形に件名と本文が出ない）。本体の型ごとの toString の上書きを外したため、メソッドごと消した（IN-3 と OU-4 を外した）。

## transport と service

### SendFailureClassifier（送信の失敗の分類）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 | C15 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[例外の形]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 接続の失敗が包んだ MessagingException の原因が SocketTimeoutException | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ 1通ごとの失敗の MessagingException の次の例外として SocketTimeoutException |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ MailAuthenticationException が認証の失敗を包む |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.4 | └ 接続の失敗が認証の失敗を包む |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.5 | └ 1通ごとの失敗が宛先の拒否（SendFailedException） |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ 接続の失敗の原因が ConnectException |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ 接続の失敗の原因が SSLHandshakeException |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-1.8 | └ 接続の失敗が「STARTTLS を持たない」の MessagingException |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.9 | └ MailPreparationException |  |  |  |  |  |  |  |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-1.10 | └ MailParseException |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.11 | └ ほかの実行時の例外 |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.12 | └ null |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.13 | └ 原因と抑えた例外が輪になる |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.14 | └ 接続の失敗が、文言に「時間切れ」を含むだけの MessagingException |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2 | **[文言]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 文言に分類の語（時間切れ・拒否・応答の番号）と宛先を含む |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1 | **[分類]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ TIMEOUT | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ REJECTED |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ CONNECTION_FAILED |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ |  |
| OU | OU-1.4 | └ 空（想定外） |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |  | ◯ |
| OU | OU-2 | **[連なりのたどり]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 輪で止まり、2件 |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `SendFailureClassifierTest#timeout` [Unit]
- C02: `SendFailureClassifierTest#timeoutAsNextException` [Unit]
- C03・C04: `SendFailureClassifierTest#authenticationRejected`（2つの形） [Unit]
- C05: `SendFailureClassifierTest#recipientRejected` [Unit]
- C06〜C08: `SendFailureClassifierTest#connectionFailed`（3つの形） [Unit]
- C09〜C12: `SendFailureClassifierTest#unexpected`（4つの形） [Unit]
- C13・C14: `SendFailureClassifierTest#messageTextIsIgnored`（2つの形） [Unit]
- C15: `SendFailureClassifierTest#cyclicChain` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C09 と C13 は同じ例外の型で同じ結果（文言だけが違う）。C13 は文言で分類しないことを見る目的のため、意図は別。小さい。
- 重複候補（表をまたぐ）: 実際の SMTP での分類（実際の SMTP への送信の表の C06〜C09・C11・C14・C15）は、この表の C01・C03〜C08 と同じ分類を実際の部品の例外で確かめる。IT は部品が実際に投げる例外の形を見るため価値あり。

### SmtpMailTransport（メールの組み立てと1回だけの送信）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C03 | C04 | C05 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[送信の部品の振る舞い（send だけ差し替え）]** |  |  |  |  |
| IN | IN-1.1 | └ 送信が成功する |  |  |  | ◯ |
| IN | IN-1.2 | └ 接続の失敗（ConnectException を包む MailSendException）を投げる |  | ◯ |  |  |
| IN | IN-1.3 | └ MailPreparationException（文言に宛先）を投げる |  |  | ◯ |  |
| IN | IN-2 | **[組み立ての入力]** |  |  |  |  |
| IN | IN-2.1 | └ 日本語の件名・表示名 MasterSmith・正しい宛先 |  | ◯ | ◯ |  |
| IN | IN-2.2 | └ 日本語の表示名 | ◯ |  |  |  |
| IN | IN-2.3 | └ 組み立てで解釈できない宛先 |  |  |  | ◯ |
| OU | OU-1 | **[組み立てたメール]** |  |  |  |  |
| OU | OU-1.5 | └ From のヘッダーが MIME の符号化された表示名と送り元のアドレス | ◯ |  |  |  |
| OU | OU-2 | **[送信の結果]** |  |  |  |  |
| OU | OU-2.2 | └ 分類した種類（CONNECTION_FAILED）と例外の型の名前を返す |  | ◯ |  |  |
| OU | OU-2.3 | └ MailUnexpectedException（原因なし・文言に宛先なし・原因の型の名前を持つ） |  |  | ◯ | ◯ |
| OU | OU-3 | **[送信の部品の呼び出し]** |  |  |  |  |
| OU | OU-3.1 | └ 1回だけ（やり直さない） |  | ◯ | ◯ |  |
| OU | OU-3.2 | └ 呼ばない |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C02: `SmtpMailTransportTest#japaneseDisplayName`（`compose` を直接呼ぶ） [Unit]
- C03: `SmtpMailTransportTest#classifiedFailure` [Unit]
- C04: `SmtpMailTransportTest#unexpectedFailureIsWrapped` [Unit]
- C05: `SmtpMailTransportTest#composeFailureIsWrapped` [Unit]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C01 は `MailSendIT#sendsJapaneseMail`（実際の SMTP への送信の表の C01）と「HTML・UTF-8・TO が1件・件名・表示名」が重なる。IT は実際に受けたメールで確かめるため価値あり。C01 の確かめを減らす候補（小さい）。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C02 の日本語の表示名の符号化は `MailSettingsTest#usableWithCredentials`（MailSettings の表の C05）とも重なる（片方は InternetAddress、片方は From のヘッダー）。小さい。
- [要確認: C01 の CC が null の確かめは、BCC の無いことまでは見ていない]
- 消した（3巡目 層の重なり）: C01（`SmtpMailTransportTest#composesHtmlOnlyMessage`）と、それだけが ◯ を持っていた行 OU-1.1（text/html・UTF-8 だけ）・OU-1.2（TO が宛先1件で CC が無い）・OU-1.3（件名の MIME の符号化）・OU-1.4（From の表示名）・OU-2.1（SENT）は、実際の SMTP への送信の表の C01（`MailSendIT#sendsJapaneseMail`。SENT、TO と封筒の宛先が1件、件名、text/html・UTF-8、本文を文字列で読める（multipart でない）、差出人のアドレスと表示名）・C03（`#oneConnectionPerSend`。接続が1回）・C04（`MailHeaderInjectionIT#multilineTitleBecomesOneLine`。生のヘッダーの件名が `=?UTF-8?` の符号化）に含まれる。CC のヘッダーが無いことは IT が見ないが、封筒の宛先が依頼の宛先だけであることは同じ表の C05（`#valuesStayInTheBody`）が見る。
- 残した（3巡目 層の重なり）: C02（`#japaneseDisplayName`）・C03（`#classifiedFailure`）。調べの報告では消す区分（同じことを確かめる側は `MailSendIT`・`MailSendFailureIT`・`MailTlsIT`）だったが、IT は From の表示名を読み直した値だけを見て、生のヘッダーが MIME の符号化であること（OU-1.5）は見ない。分類した失敗の例外の型の名前（OU-2.2。入口の WARN の鍵 `exceptionType` の値になる）を見る IT も無い。単体だけが確かめる結果があるため、消さなかった。

### SmtpMailSender（MailSender.send の入口の流れ・ログ・Observation）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C06 | C07 | C08 | C09 | C10 | C11 | C12 | C13 | C14 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ NotConfigured | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.2 | └ Invalid |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.3 | └ Usable |  |  | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ | ◯ |
| IN | IN-2 | **[依頼]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 正しい依頼 |  | ◯ |  |  |  | ◯ | ◯ | ◯ |  | ◯ | ◯ |  |  |  |
| IN | IN-2.2 | └ 宛先が正規化されていない（大文字） |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.3 | └ 宛先がアドレスの形でない | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.4 | └ 一覧に無いテンプレート |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 宛先に CR LF とヘッダー |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 値に CR LF とヘッダー |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-2.7 | └ 値に LF とヘッダー |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-2.8 | └ テンプレートの ID と言語に改行を含む知らない値 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-3 | **[描画と送信の部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ 描いた結果の lang が依頼の言語と違う（差し替え） |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-3.2 | └ 送信の部品が SENT を返す（差し替え） |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-3.3 | └ 送信の部品が REJECTED と例外の型を返す（差し替え） |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-3.4 | └ 送信の部品が想定外の失敗の例外を投げる（差し替え） |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-3.5 | └ テンプレートの一覧が実行時の例外を投げる（差し替え） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-3.6 | └ 実際の部品と SMTP の受け手（アプリ全体） |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| IN | IN-4 | **[問い合わせ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ isConfigured |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ SENT |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ NOT_CONFIGURED | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.3 | └ INVALID_INPUT |  |  |  | ◯ |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-1.4 | └ TEMPLATE_ERROR |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-1.5 | └ REJECTED |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-1.6 | └ 送信の部品の例外をそのまま投げる |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-1.7 | └ MailUnexpectedException（原因なし・文言に宛先なし） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2 | **[送信の部品]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ 呼ばない | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ 描いた件名と、値をエスケープした本文を渡す |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.3 | └ 受け手のメールが 0 件で、接続の数が増えない |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ |
| OU | OU-3 | **[isConfigured]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ false | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ true |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ INFO が1件で、鍵はテンプレートの ID と言語だけ |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-4.2 | └ WARN が1件で、スタックトレースなし・4つの鍵（ID・言語・種類・例外の型）だけ |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-4.3 | └ 宛先・リンク・氏名の値が出ない |  |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |
| OU | OU-4.4 | └ 知らない ID・言語は unknown と出て、元の値が出ない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-4.5 | └ ログを出さない |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| OU | OU-5 | **[Observation]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 決まった名前で、4つのタグ（template・language・outcome=sent・failure.kind=none）・error なし |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| OU | OU-5.2 | └ outcome=failed・failure.kind=rejected で error なし |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| OU | OU-5.3 | └ template・language のタグが unknown で、タグに宛先・リンクが出ない |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| OU | OU-5.4 | └ error に例外を持ち、failure.kind=unexpected |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |

#### 2. 列とテストの対応表
- C01〜C03: `SmtpMailSenderTest#notConfigured`（NotConfigured・Invalid・Usable の isConfigured） [Unit]
- C04・C05: `SmtpMailSenderTest#validationFailure`（宛先の誤り・知らないテンプレート） [Unit]
- C06: `SmtpMailSenderTest#templateErrorIsNotSent` [Unit]
- C07: `SmtpMailSenderTest#sentResultIsReturned` [Unit]
- C08: `SmtpMailSenderTest#failureLogsOneWarning` [Unit]
- C09: `SmtpMailSenderTest#unknownValuesAreUnknown`（結果の種類は確かめない） [Unit]
- C10: `SmtpMailSenderTest#unexpectedFailure` [Unit]
- C11: `SmtpMailSenderTest#lastGuardWrapsRuntimeExceptions` [Unit]
- C12〜C14: `MailHeaderInjectionIT#lineBreaksAreRejected`（3つの依頼。受け手の確かめは3件の後にまとめて行う） [IT]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 残した（まとめない）: C12〜C14 は `MailRequestValidationTest#lineBreakInRecipient`・`#lineBreakInValue`（MailRequestValidation の表）と「改行は INVALID_INPUT」が重なる（Unit と IT）。IT は受け手に接続しないことまで見るため価値あり。メールのヘッダーへの差し込みの必須のテスト（team.md）のため、まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C01（NotConfigured で送らない）は、2巡目 段1で消した `MailConfigurationIT#startsWithoutSetting`（MailConfig の表の C06）の「送ると NOT_CONFIGURED・isConfigured が false」を受け持つ。
- 残した（まとめない）: C08 の「WARN の4つの鍵・宛先とリンクが出ない」は、`MailSecretLeakIT#inputErrorLeaksNothing`（秘密の値の表の C06。3巡目 伏せ字で `MailHeaderInjectionIT#inputErrorLogsOnlyTheKeys`（実際の SMTP への送信の表の C20）へ移した）と重なる（入力の誤りでは exceptionType の鍵が無い点が違う）。SecretLeakIT は決まりで必要なため、まとめる候補にとどめる。 段4の理由: 層が違い、どちらにも他方に無い確かめがある（データだけが違う同じ形のテストではない）。片方を消して他方に任せる形は共通の決まりの 4 に当たり、段4の依頼で個別に挙げたテストではないため。
- C04 の宛先の誤りは、確かめの単体の表で網羅している形の代表1件。
- 残した（3巡目 層の重なり）: C01〜C03（`SmtpMailSenderTest#notConfigured`）・C04・C05（`#validationFailure`）・C07（`#sentResultIsReturned`）・C08（`#failureLogsOneWarning`）。調べの報告では消す区分（同じことを確かめる側は `MailHeaderInjectionIT`・`MailSendIT`・`MailSendFailureIT`）だったが、次の入力と結果を確かめる IT が無いため、消さなかった。C01・C02: 使える設定が無いときの送信が NOT_CONFIGURED で送信の部品を呼ばないこと（設定なしの起動の IT は2巡目 段1で消し、`MailConfigurationIT` の説明もこのテストに任せている）。C05: 一覧に無いテンプレートが TEMPLATE_ERROR で送らないこと（C04 の宛先の誤りは実際の SMTP への送信の表の C20 が同じ入力で確かめる）。C07: INFO が1件で鍵がテンプレートの ID と言語だけであることと、Observation の名前と4つのタグ（`MailSendIT` は送れたメールの中身だけを見る）。C08: WARN が1件・スタックトレースなし・4つの鍵であることと、Observation のタグ（`MailSendFailureIT#refusalLeaksNothing` は REJECTED と、宛先・SMTP の応答・資格情報がログに出ないことだけを見る）。

### MailSender.send（実際の SMTP への送信：成功・失敗の分類・TLS）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C01 | C02 | C03 | C04 | C05 | C08 | C10 | C13 | C14 | C15 | C16 | C17 | C18 | C19 | C20 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[受け手]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-1.1 | └ 平文の受け手 | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-1.2 | └ 閉じた番号（接続を拒む） |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |
| IN | IN-1.3 | └ 接続を受けて応答しない受け手 |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| IN | IN-1.4 | └ STARTTLS を持たない受け手 |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |
| IN | IN-1.6 | └ SMTPS・名前の合う証明書 |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |
| IN | IN-1.7 | └ STARTTLS 必須・名前の合わない証明書 |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |
| IN | IN-1.8 | └ SMTPS・名前の合わない証明書 |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |  |  |
| IN | IN-1.9 | └ 宛先を拒否する受け手 |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |
| IN | IN-1.10 | └ STARTTLS 必須・名前の合う証明書・認証を求める |  |  |  |  |  |  | ◯ |  |  |  |  |  | ◯ |  |  |
| IN | IN-2 | **[送り側の設定]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-2.1 | └ 暗号化なし | ◯ | ◯ | ◯ | ◯ | ◯ |  |  |  |  |  | ◯ | ◯ |  | ◯ | ◯ |
| IN | IN-2.2 | └ STARTTLS の enable と required（テストの中だけで証明書を信頼） |  |  |  |  |  | ◯ | ◯ |  | ◯ |  |  |  | ◯ |  |  |
| IN | IN-2.3 | └ smtps（テストの中だけで証明書を信頼） |  |  |  |  |  |  |  | ◯ |  | ◯ |  |  |  |  |  |
| IN | IN-2.4 | └ 正しい資格情報 |  |  |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |
| IN | IN-2.5 | └ 違うパスワード |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |
| IN | IN-2.6 | └ 日本語の表示名 | ◯ | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3 | **[依頼]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.1 | └ sample・ja | ◯ |  | ◯ |  |  | ◯ | ◯ |  |  |  | ◯ | ◯ | ◯ | ◯ |  |
| IN | IN-3.2 | └ sample・en |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |  |  |  |  |
| IN | IN-3.3 | └ title に改行を含む multiline・ja |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.4 | └ sample・en で、値に HTML のタグ・属性を閉じる形・ヘッダーの形を含む |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| IN | IN-3.5 | └ sample・ja で、宛先が正規化されていない（大文字を含む） |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| IN | IN-4 | **[ログの水準]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| IN | IN-4.1 | └ `cherry.mastersmith` のロガーが TRACE（メソッドの呼び出しの追跡が有効） |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-1 | **[結果]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-1.1 | └ SENT | ◯ | ◯ |  | ◯ | ◯ |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-1.2 | └ CONNECTION_FAILED |  |  |  |  |  | ◯ |  |  | ◯ | ◯ | ◯ |  |  |  |  |
| OU | OU-1.3 | └ TIMEOUT |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-1.4 | └ REJECTED |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-1.5 | └ INVALID_INPUT |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-2 | **[受け手の側]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-2.1 | └ メールが届く（1通） | ◯ |  |  |  |  |  | ◯ | ◯ |  |  |  |  |  |  |  |
| OU | OU-2.2 | └ メールが届かない |  |  |  |  |  | ◯ |  |  | ◯ | ◯ |  |  | ◯ | ◯ |  |
| OU | OU-2.3 | └ 接続が1回だけ（やり直さない） |  |  | ◯ |  |  | ◯ |  |  |  |  |  | ◯ | ◯ | ◯ |  |
| OU | OU-2.4 | └ 待ち続けない（起動を含めて 60 秒未満） |  |  |  |  |  |  |  |  |  |  |  | ◯ |  |  |  |
| OU | OU-2.5 | └ 受け手に接続しない |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-3 | **[届いたメール]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.1 | └ 封筒の宛先と TO が依頼の宛先1件 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.2 | └ 件名が title の文面 | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.3 | └ text/html・UTF-8 | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.4 | └ 本文が依頼の言語の lang と文面で、もう一方の言語の文面を含まない | ◯ | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.5 | └ 本文にリンク（href）があり、ライセンスのヘッダーと {{ が無い | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.6 | └ 差出人のアドレスと日本語の表示名が設定どおり | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.7 | └ 件名が1行の MIME の符号化で、Bcc・足したヘッダーが無い |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-3.8 | └ 値がエスケープされて本文にとどまり、Bcc のヘッダーが無く、封筒の宛先は依頼の宛先だけ |  |  |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4 | **[isConfigured]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-4.1 | └ true |  |  | ◯ |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5 | **[ログ]** |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |
| OU | OU-5.1 | └ 宛先・差し込みの値（トークン・氏名）がどの出力にも出ない |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ | ◯ | ◯ | ◯ |
| OU | OU-5.2 | └ パスワードが出ない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-5.3 | └ SMTP の応答の番号の形が、メールの機能と部品のロガー（行は空でない）に出ない |  |  |  |  |  |  |  |  |  |  |  |  | ◯ | ◯ |  |
| OU | OU-5.4 | └ 送信の入口のロガーの TRACE 以外の行が WARN 1件で、キーは ID・言語・種類で、例外の型のキーが無い |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |
| OU | OU-5.5 | └ 追跡が送信の入口（`ENTER SmtpMailSender#send`）を出す |  |  |  |  |  |  |  |  |  |  |  |  |  |  | ◯ |

#### 2. 列とテストの対応表
- C01: `MailSendIT#sendsJapaneseMail` [IT]
- C02: `MailSendIT#sendsEnglishMail` [IT]
- C03: `MailSendIT#oneConnectionPerSend`（結果は確かめない） [IT]
- C04: `MailHeaderInjectionIT#multilineTitleBecomesOneLine` [IT]
- C05: `MailHeaderInjectionIT#valuesStayInTheBody` [IT]
- C08: `MailSendFailureIT#starttlsNotOffered` [IT]
- C10: `MailSendFailureIT#authenticationAccepted` [IT]
- C13: `MailTlsIT#smtps` [IT]
- C14・C15: `MailTlsIT#mismatchingCertificate`（STARTTLS・SMTPS） [IT]
- C16・C17: `MailSendFailureIT#connectionFailuresLeakNothing`（閉じた番号・応答しない受け手。ログの確かめは2件の後にまとめて行う） [IT]（3巡目 伏せ字で足した。もとの秘密の値の表の C02・C03 `MailSecretLeakIT#connectionFailuresLeakNothing` を移した）
- C18・C19: `MailSendFailureIT#refusalLeaksNothing`（認証の拒否・宛先の拒否。ログの確かめは2件の後にまとめて行う） [IT]（3巡目 伏せ字で足した。もとの秘密の値の表の C04・C05 `MailSecretLeakIT#refusalLeaksNothing` を移した）
- C20: `MailHeaderInjectionIT#inputErrorLogsOnlyTheKeys` [IT]（3巡目 伏せ字で足した。もとの秘密の値の表の C06 `MailSecretLeakIT#inputErrorLeaksNothing` を移した）

#### 3. 変換メモ・抜け漏れ/要確認事項
- 消した（2巡目 段1）: C12（`MailTlsIT#sendsOverStarttls`）は C10 に含まれる（同じ受け手（STARTTLS 必須・名前の合う証明書）と同じ送り側の設定（STARTTLS の enable と required・テストの中だけの証明書の信頼）で送れて1通届く。C10 は認証も通す）。TLS の経路は `SmtpMailTransport` の同じ送信で、言語（en と ja）は TLS に関わらない。
- 残した（まとめない）: C01 と C03 は同じ受け手・同じ依頼の形で、C03 は接続の数と isConfigured だけを見る。C03 の確かめを C01 に足して1本にまとめる候補（同じ層・同じクラス。小さい）。 段4の理由: 同じ準備で別の確認事項を見る2つのテストで、1本にすると流れるケースの数が減る。
- 消した（2巡目 段1）: C06・C07・C09・C11（`MailSendFailureIT#closedPort`・`#silentReceiver`・`#authenticationRejected`・`#recipientRejected`）は、秘密の値の表の C02〜C05（`MailSecretLeakIT`）に含まれる。同じ受け手・同じ送り側の設定で同じ失敗を起こし（ログの水準が TRACE で違うだけ。本体にログの水準で分かれる経路は無い）、結果に加えて、メールが届かないこと・接続が1回だけ・待ち続けないことを秘密の値の表の側へ移して確かめる（秘密の値の表の OU-3）。アプリの起動が4回減った。
- 重複候補（表をまたぐ）: C01・C02 の本文の言語・lang の確かめは `MailTemplateRegistryTest#rendersOnlyWithTheRequestedLanguage`（MailTemplateRegistry の表の C01・C02）と重なる。IT は実際に届いたメールを見るため価値あり。
- C04・C05 はメールのヘッダーへの差し込みの必須のテスト（team.md）のため、消す候補にしない。
- 移した（3巡目 伏せ字）: `MailSecretLeakIT` を消し、秘密の値の表の C02〜C06 をこの表の C16〜C20 へ移した（その表は外した）。2巡目 段1でこの表から秘密の値の表へ移した C06・C07・C09・C11 と同じ場面で、IN の行（IN-1.2・1.3・1.9・2.5）と OU の行（OU-1.3・1.4・2.4）は、そのときと同じ番号で戻した。確かめ（失敗の種類・メールが届かない・接続が1回だけ・待ち続けない・宛先と値と資格情報と SMTP の応答の形がログに出ない・入力の誤りの WARN のキー）は変えていない。C20 だけ、追跡が送信の入口を出していることの確かめ（OU-5.5）を足した（もとは TRACE で起動したアプリで送っていたが、C20 は送る間だけ TRACE にするため、切り替えが効いたことを確かめる）。もとの秘密の値の表の C01（成功の送信）は移していない（`ApplicationSecretLeakIT.InvitationsAndMail#directMail` が受け持つ。件名と本文の文面がログに出ないことの確かめは無くなった）。
- 重複候補（3巡目 伏せ字）: C16 と C08（`#starttlsNotOffered`）・C14・C15 は同じ CONNECTION_FAILED。受け手の作り方（閉じた番号か、TLS の不一致か）が違い、C16 だけがログを見るため重複ではない。C20 は SmtpMailSender の表の C08（入力の誤りの WARN のキー。Unit）と OU が重なる。IT は実際の JSON のログの行と、受け手に接続しないことを見るため、層の価値がある。

### 構造の決まり（mail の境界）

#### 1. マトリクス型PCL
| 区分 | パターンID | 条件(IN) / 確認事項(OU) | C02 | C04 | C05 | C06 | C07 |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| IN | IN-1 | **[検査の対象（本体のクラス）]** |   |   |   |   |   |
| IN | IN-1.1 | └ mail のパッケージの下のクラス | ◯ | ◯ |   | ◯ | ◯ |
| IN | IN-1.3 | └ mail.template の下のクラス（規則の見分けの確かめ） |   |   | ◯ |   |   |
| OU | OU-2 | **[パッケージの形]** |   |   |   |   |   |
| OU | OU-2.1 | └ 下位のパッケージは service・domain・config・template・transport だけ | ◯ |   |   |   |   |
| OU | OU-3 | **[トランザクション]** |   |   |   |   |   |
| OU | OU-3.1 | └ クラスにもメソッドにも Transactional（2種類）が付かず、トランザクションと永続化の部品に依存しない |   | ◯ |   |   |   |
| OU | OU-4 | **[外の部品の置き場]** |   |   |   |   |   |
| OU | OU-4.1 | └ template は Mustache のエンジンを実際に使う |   |   | ◯ |   |   |
| OU | OU-4.2 | └ Mustache のエンジンは template だけが使う |   |   |   | ◯ |   |
| OU | OU-4.3 | └ メールの部品（jakarta.mail・Spring のメール）は transport と config だけが使う |   |   |   |   | ◯ |

#### 2. 列とテストの対応表
- C02: `MailBoundaryArchitectureTest#onlyKnownSubPackages` [Arch]
- C04: `MailBoundaryArchitectureTest#noTransactions` [Arch]
- C05〜C07: `MailBoundaryArchitectureTest#externalComponentsStayInPlace`（3つの確かめ） [Arch]

#### 3. 変換メモ・抜け漏れ/要確認事項
- 重複候補: C01 の「web 層・repository 層に依存しない」と C02 の「下位のパッケージが決まった5つだけ」は、web・repository を持たないことを別の向きから確かめる（C01 は依存、C02 は置き場）。意図が違うため残してよい。
- 機能ごとの境界テストは決まり（Code Style の `<機能>BoundaryArchitectureTest`）で必要なため、消す候補にしない。
- まとめた（機能の境界の表）: C01（`#mailStaysIndependent`。ほかの機能・config・どの機能の web と repository の層にも依存しない）と C03（`#onlyServiceAndDomainAreUsedFromOutside`。mail の外からは service と domain だけを使う）を、`FeatureDependencyArchitectureTest` の1つの表（mail の行。ほかの行に mail の config・template・transport を書かない）へ移し、列を外した（依頼者の承認による。`docs/pcl/backend/architecture.md` の依存してよい先の表の C17 と、被依存の表の C07）。上の C01 と C02 の組は、表の mail の行と C02 の組になった。

