# AI-DLC の段の進め方と道具の癖の学び

> `project.md` から文を変えずに移した学び（2026-12-17 の決まりの見直し）。読む時: AI-DLC の段（要件・設計・コード生成・レビュー・承認の場・配備の段の記録など）を進めるとき。
> 元の見出しを各行の前の注 `<!-- 元: <ファイル> の <見出し> -->` で示す。
> 文中の「上の…」「下の…」は、元のファイル（`aidlc/spaces/default/memory/project.md`）に残した行を指すことがある。

<!-- 元: project.md の ## Way of Working -->
- ワークフロー計画で実現可能性の評価（Feasibility）をドメイン設計に吸収した場合は、ドメイン設計の中で実現可能性の判断（例: 組み込み H2 による単一インスタンス前提）も扱い、質問と ADR に記録する。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:domain-design:ee07c801eb0d3d87e282d50543ccbef44bacce0c9ef7a250387f1efe4dee204f -->
- Construction の設計の段で、単位に新しく決める論点が無いときは、質問を作らず、設計の要点を要約として依頼者に確認する（Looks correct / Request changes）。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:infrastructure-design:43273034433bb9ddc5727514f8d6640170eddfcfff090cc9e50101aaeb3a7182 -->
- Spring Security を使う単位では、セキュリティの決まり（SecurityFilterChain）を、それを前提とするテストより先に入れる。決まりが無いと既定の設定が全要求にログインを求め、関係のないテストが落ちるため。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:code-generation:bfd72fde6eec3e1831dced6070a1f62fffaa4c44bf9f498ba97aa50af15c6737 -->
- 要件の網羅を確かめるときは、要件定義の FR・NFR から、機能設計の BR と NFR 要件の枝番を経て、Code Generation の traceability.json へ至る2段の連鎖でたどる（traceability.json は要件の ID を直接持たず、単位ごとの ID で持つため）。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:build-and-test:1340b2bcd75ac79b135d0768a43f458838dd75a8266977a7f183ed9c9fba3820 -->
- 確認のための要約と、実装または承認済みの設計が食い違ったときは、実装と承認済みの設計を正として記録し、要約との差を成果物に明記する（要約に合わせて実装を変えない）。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:ci-pipeline:14248c7b19e31f384aae87bfe2bc4ccc4a1b979bdd77d36d0ee3452b0e6da01d -->
- 確定済みの設計と違う決定を依頼者がしたときは、設計の文書は書き換えず、差をその段の成果物に明記し、README などの手順を決定に合わせて直す。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:deployment-pipeline:b511560ca6ee8edac9468a296692cea2d0ce2afd343dedd46d09e1691cc7ea6f -->
- 大きい単位を複数の Bolt に分けるときは、設計の段は1つの単位として通し、コード生成の計画で Bolt ごとに分ける（user-admin の U3 を前半 B3・後半 B4 に分けた）。 (learned 2026-10-01) <!-- cid:260930-user-admin:delivery-planning:eeb51d6f303964784162df4356b33c9ff6143b628c976443564ba5121ae3d810 -->
- 担当を同時に多く動かすと利用の上限に達しうる（user-admin の NFR 設計で5人が同時に止まった）。止まったときは単位の作業を unit pause で一時停止にし、次にすることを記録してから、上限が戻った後に作り直す。 (learned 2026-10-01) <!-- cid:260930-user-admin:nfr-design:e6f09109975092bcc3a8e3da4a0571366205a163cebf2105400f08f123dc1875 -->
- 単位の依存の上では先に作れても、合格の条件が後の単位の画面を含むもの（例: axe-core の引き上げは E2E の全件の通過と違反 0 件）は、Delivery Planning で前半と後半の Bolt に分け、後半を後の単位の後に置く（business-data-views で U4 を B3・B7 に分け、Units Generation のレビューの R-01 を解いた）。 (learned 2026-10-18) <!-- cid:261016-business-data-views:delivery-planning:9bdbedc867d8d465a785327558d6bae8473198dc41964c98d89080086e4fe92c -->
- まとめの確認で「この段で行う」とした確かめ（k6 inspect など）は、記録の担当に任せたときも、承認の場の前に実際に流したかを確かめ、流していなければ指揮役が流して記録を直す。 (merged 2026-11-04)
- 質問のファイルの中で、質問ではない節（捨ての試しの結果など）の見出しを「## Q7: …」のような質問の番号の形にしない。質問と重なる見出しとして扱われ、まとめの確認が受け付けられない。 (merged 2026-11-04)

<!-- 元: project.md の ## Testing Posture -->
- Delivery Planning でのカバレッジの実測は、./gradlew verify 全体ではなく :backend:cleanTest :backend:cleanIntegrationTest :backend:test :backend:integrationTest :backend:jacocoTestReport で行い、jacocoTestReport.xml から手を入れる見込みのパッケージの値を読む（user-admin で約 5 分）。 (learned 2026-10-01) <!-- cid:260930-user-admin:delivery-planning:e35925faac38449777eadec784bc2546fb19d593b9a634f5af273fef22f9b364 -->

<!-- 元: project.md の ## Change Control -->
- コード生成の段の承認の場は、最後のコードのコミットの後、記録だけのコミット（aidlc/ の下だけ）を積む前に開く。user-admin で R2・R3・R4 と承認の場の記録のコミットが先頭に続き、aidlc/ の外のコードの作業が見えないとして承認の場が断られた（REQUIRED_SOURCE_WORK_MISSING）。 (learned 2026-10-03) <!-- cid:260930-user-admin:code-generation:82a48423a89edaac5d5346295acd928c13c5ebc6b48abe2741f6c6f687196578 -->
- コード生成のコミットは計画の手順ごとではなく、import の向きを確かめて場所・機能ごとに区切り、最初のコミットの時点で型の検査（コンパイル）が通ることを確かめる（role-menu の B1・B3・B8・B9 で計画の手順ごとの区切りがビルドの通らない区切りになり、場所ごとに変えた）。コミットの提案は確かめたい点の問いとは別に、積む前に必ず尋ねる（B5 で確かめたい点の答えの後に承認なしで C1 を積んだ）。 (learned 2026-10-13) <!-- cid:261004-role-menu:build-and-test:1a3edd202ea8b42358822afbf8772db989401c8b6f89d39b7877d0ac0500d441 -->
- コード生成の段を始める前に、E2E の報告（`frontend/playwright-report`・`frontend/test-results`）など git の対象外の生成物を消しておく。段の途中で消すと単位の一覧に載せられず戻せもしないため、承認の場が止まる。止まったときは、依頼者の明示の承認を得て、承認の場を開く操作1回だけに `AIDLC_SKIP_SOURCE_FRESHNESS=1` を付け、理由を承認の場の記録に残す。 (merged 2026-11-04)

<!-- 元: project.md の ## Code Style -->
- 機能設計のエンティティには、アプリが独自に持つデータだけを書く。フレームワーク（Spring Boot・Spring Security・Micrometer Tracing・Actuator・SLF4J など）が提供する仕組みや設定値（ログの1件、トレースの情報、接続設定、アクセス制御の設定など）はエンティティにせず、求める振る舞いを決まり（rules）として書く。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:functional-design:5b233759b75786707968b69af9d5714d020655d16743c718d001c1fbf9b747db -->

<!-- 元: project.md の ## Corrections -->
- 全単位に効く基盤の設定（タイムゾーンなど）を、それを必要とする単位の段で決めたときは、その単位の設計書に優先と反映先（例: U1 の compose）を明記する。保存する時刻はタイムゾーンに依存しない時点（UTC）として扱う。 (learned 2026-09-22) <!-- cid:260922-auth-audit-base:infrastructure-design:b0c7cc7ddec194d695f0f5a709c737043d5361be34e03785ce7fdb89a011abb1 -->
- 質問への回答の組み合わせで決まらない点が残ったとき（例: 手元の WAR とイメージのタグ local では、戻すときの WAR の入手と動いている版の見分け方が決まらない）は、要約の確認の前に追加の質問で埋める。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:deployment-pipeline:fd6fe58e02174dadf871e79604246bb54ee7adbac088df9e51f1c0dcda41ef93 -->
- 環境に関わる段では、質問を作る前にその PC の実行環境（例: colima の CPU・メモリ、既存のイメージ・ボリューム・.env の有無）を読み取りだけで調べ、設計の値を満たせない点を質問にする。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:environment-provisioning:e1e4bbd98bd4bc930b9341961e8cb33bada2efe1658186645fc558cbd0525e9e -->
- 手順書で予定した確認（例: 戻しの練習）を依頼者の判断でやめたときは、未確認のまま残る前提と、次に確かめる機会をその段の成果物に記録する。 (learned 2026-09-23) <!-- cid:260922-auth-audit-base:deployment-execution:b34ddfa7ebe1fb62622536b635e15d834ec86cf9b982bd0eccce25802001053e -->
- 直し方が決まっているがまだ直していない指摘に後の単位が頼るときは、書く担当に直した後の形を伝えて設計させ、差をその単位の上流との差に記録する（承認の場での直しが後の単位に及ばないようにするため）。 (learned 2026-09-27) <!-- cid:260925-user-management:functional-design:4cdbe8610f0455d21fa032542bb83dc7ef04c4f09a4f319eb976c2a7e670d38e -->
- 承認の場で依頼者が決めたこと（指摘の扱いの選択など）は、承認の操作の理由だけでなく、その段の成果物の「承認の場の決定」の節にも書く。user-admin の NFR 設計で、U3 R-01 のまとめた手当ての決定が承認の理由にしか書かれず、承認済みの文書と監査の記録に残らなかった（Infrastructure Design の U3 の Q2 で、上流との差として記録した）。 (learned 2026-10-01) <!-- cid:260930-user-admin:infrastructure-design:71c7249af67f2e226c4b69659cae40fc7fcdd4fd214b30014c8956e892a067f6 -->
- 契約・設計・まとめの確認の要約・説明用のコードの断片を書く前に、触れる既存のものをコードで確かめる: エンティティと列挙（AuditEventType・AuditResult など）、エラーの仕組み（ProblemType は code と状態コードを1つに固定、GlobalExceptionHandler）、セキュリティの決まり（SecurityConfig の許す道と既定）、既存の仕組みが要求の流れのどこで動くか（ログインの前か後か）、使い回す設定をほかに使っている箇所、ほかの単位の型と名前、承認済みの機能設計と契約の名前。make-you-chic-ui の部品の口は、報告ではなく部品のソース（上流は読み取りだけの `git show`）で確かめる。 (merged 2026-11-04)
- レビュー役への依頼には、最初から次を書く: 記録の見出しは `## Review` の1つだけで、その後に H2 を置かず小見出しは H3、Status は単一の語（New）、表のセルの中に `|` を書かず並べるときは「・」でつなぐ、git・gradlew・docker build を使わず Read だけで確かめる。前の段の承認で決めたことをレビューの前提に書くときは、根拠のファイルの場所も伝える。 (merged 2026-11-04)
- 答えの記録（`aidlc engine log answer`）は依頼者の返事1回につき1回しか受け付けられない。複数の問い（複数の単位の問いを含む）をまとめて尋ねたときは、その返事の全問の答えを1回で記録し、単位ごとに記録が要るものは返事を分けて尋ねる。まとめの確認の答えは `--checkpoint summary-confirmation` と `--questions-file` を付けて記録する。追加の質問のファイルを分けたときは、まとめの確認がどちらのファイルに求められるかを確かめる。 (merged 2026-11-04)
- 決定の要約を出す道具（review-brief summary）が動かないとき（main(argv) を持たないという誤りなど）は、答えのまとめだけを示して確認する。 (merged 2026-11-04)
- 成果物は質問の確認の後に書く（確認の前にシェルで書くと記録された書き込みが無く、レビューの依頼が拒まれる）。担当に成果物を書かせた後は、レビューの依頼の前に指揮役の Edit で各成果物を触り直す（担当の書き込みが記録されないことがある）。 (merged 2026-11-04)
- 担当への依頼は、長い生成・統合を1回にせず手順やファイルの単位に分け、1ファイルずつ書いて保存させる。次の回の担当には前の回の決定と記録の場所を伝える。依頼に差し込む本文（Testing Contract など）は、承認の前に差し込み漏れ（`{CONTRACT}` のまま）が無いかを確かめ、大きな出力は保存したファイルを最初に読ませる形にする。長い再現の試みは、頼む前に時間の上限を決める。 (merged 2026-11-04)
- Reverse Engineering で依頼者が Full rescan を選んでも、記録上の範囲（Scope of Analysis）は実際に深く読んだものだけとし（`kind: partial`、`./` を `analyzed.paths` に入れない）、前回より狭いとき（NARROWER）は流し読みに下げた範囲を書く。部品の名前は英数字の ID にし、`components` と component-inventory.md の見出しを文字どおり一致させる。記録するコミットは `git rev-parse HEAD` で取り、スナップショットの source の値と混ぜない。確かめた事実と未検証の仮説は分けて書く。 (merged 2026-11-04)
- 質問を作るときは、依頼文・前の段・team.md・project.md で決まっている点を質問にせず冒頭に「決まっていること」として書き、判断が分かれる点だけを尋ねる（Practices Discovery ではチームの進め方に当たるものだけを尋ね、機能の中身は要件・設計の段に回す）。答えが team.md・project.md の決まりや別の答えと食い違いうるときは、まとめの確認の前に追加の質問（F）で確かめる。まとめ方・順の選択肢は、出す前に依存の図の上で順に並べられるかを確かめる。 (merged 2026-11-04)
- mob や支援役の意見を取り込むときは、専門の知識で決まるものはリードが決め、利用者の体験や要件との差に当たる点（M1〜）だけを依頼者に尋ねる。M の答えで答えの中身が変わったときは、反映する前にまとめの確認をやり直す。 (merged 2026-11-04)
- Construction の設計の段の単位ごとのレビューは1回きりで、指摘はその場で直さない（直すと記録したレビューが今の中身を覆わなくなる）。指摘は承認の場へ持ち越すことを依頼者に伝え、全単位を通してから承認の場で Request Changes を1回にまとめて直す。advisory のレビューの段で Request Changes を受けたら、直す前に段のやり直し（redo jump）を行ってから直し、まとめの確認を確かめ直してレビューに回す。 (merged 2026-11-04)
- 同じ段で複数の単位を順に進めるときは、先の単位の答えとレビューの指摘を後の単位の質問の案と依頼に先に反映し、E2E のファイルの番号・確かめる組・k6 の場面の名前・NFR の枝番の割り振りを、段の始め（依頼者に尋ねる前）に単位の間でそろえる。複数の単位にまたがる直しを並べて頼むときは、継ぎ目の形（項目の持ち主・入れ子か平らか・列挙の値）を依頼に書いてそろえる。 (merged 2026-11-04)
- NFR 要件の枝番は単位の中で .1 から振り、上流の枝番と同じ番号は同じ意味でだけ使い、足す要件は上流の最後の枝番の次から振る。当たる上流の NFR の ID が無い要件は、応答・同時性・指標を NFR6、画面の側のセキュリティ・依存・テスト・起動を NFR9 の枝番に寄せ、寄せたことと対応表を成果物の冒頭に書く。 (merged 2026-11-04)
- traceability.json の書き方: 機能設計では unit-of-work-story-map.md でその単位が出てくるストーリーの AC をすべて並べ、受け持たない AC は主の単位へ Deferred にし、一部だけ受け持つ AC を OK にするときは「部分」と target に書く。rules.md を作らない ui の単位の target は functional-spec.md の D の番号と流れの番号を指す。NFR 要件では上流の枝番ごとにも行を立て、OK の target にはその単位で定義した ID だけを書く。測っていない目標は OK にせず Deferred（持ち主の段）にする。 (merged 2026-11-04)
- コード生成の計画を書く前に、(1) その単位の各設計の段の承認の場の決定（監査ログの Approve・Request Changes の文言）を洗い出して計画に反映し、(2) 変える型・表・移行の番号・API・画面の骨組み・ログのキーの名前を使っている既存のテストと E2E を検索で洗い出して影響の範囲に入れ、(3) 同じイメージ・同じ値を持つファイルを洗い出す。段を始める前に前の段の計画の未実施の手順（チェックの付いていない Step）を洗い出し、承認の場の前に全単位の code-summary.md の「依頼者に確かめたいこと」の節を並べる。 (merged 2026-11-04)
- DB や部品の振る舞いに頼る設計の前提（排他の後の数え・行を取る順・待ちの上限・メモリの量など）は、文書を書く前に、リポジトリの外の捨ての試しのコードで確かめる。前提が崩れた点は追加の質問（F）で依頼者に確かめてから文書に反映し、結果の要点（版・設定・数値・設計への意味）を成果物に写す。 (merged 2026-11-04)
- zsh ではコマンドを変数に入れても単語に分かれない。手順の中で繰り返すコマンドは関数にする。 (merged 2026-11-04)
