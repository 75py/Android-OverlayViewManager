# OverlayViewManager 3.0.0 作業計画・エージェント指示

作成日: 2026-09-11

## 現在の状態と今回の作業範囲

- 2026-11-01最新依頼: C1〜C4のユーザー判断を確定。C1はdata class維持・デフォルト付き末尾追加・Kotlin constructor/copyとJava Builderのソース互換維持・中間ライブラリのconstructor/copyのminor間バイナリ互換非保証、JavaはBuilder。C2はRestrictTo/internalパッケージ慣習の現状維持、C3は3.0導入せず3.1着手前へ、C4は記録類をmainに維持。CodexがKDoc/文書/検証/統合、Claudeが対向レビューを担当。基点c1eafebの修正済みコアでAPI23/26は各26件、API35は31件のsample connected試験が成功（各failure/error/skip0、専用AVD、物理実機未検証）。指定Gradle全タスクと161 unit testsも成功。製品/テスト変更なし。最終headの対向承認・CI・統合SHAはPR66コメントで追跡する。詳細は[ユーザー決定と追加検証](docs/coordination/3.0.0/2026-11-01-review-fixes.md#c1c4のユーザー決定と追加端末検証)。

- 2026-11-01追加依頼: PR66レビューの削除中再入・drag alpha・A1〜A5・BはPR70/71で修正・検証し、相互承認とCI成功後に `4b9b2a7` へ統合済み。161 unit tests、API36 sample31件、build/lint/publish/consumer成功。coreと設計書をClaude、CI・移行文書・計画/ログ・検証/統合をCodexが所有する。この時点のC1〜C4推奨案は、上記の後続ユーザー決定で確定した。全PRのbaseはrelease/3.0.0。最新の経過は[レビュー対応記録](docs/coordination/3.0.0/2026-11-01-review-fixes.md)。

- Timber削除統合時点の状態: **2026-11-01 JST: [PR68](https://github.com/75py/Android-OverlayViewManager/pull/68)（Timber連携の削除）を対向承認・CI成功後に `8794018` へ統合済み**。`work/3.0.0` も同SHAへfast-forwardして同期した。文書追記後を含む最新のrelease head、CI、SHA付き対向確認は [PR66](https://github.com/75py/Android-OverlayViewManager/pull/66) で追跡する。Timber削除時点の候補は134 unit tests（core 118、lint 12、sample 4）、配布はcoreのみ。Debug/Release、lint、core単体のJava/Kotlin/R8 consumerが成功し、sample全31件をAPI36で再検証した。API23/26/35は2026-10-31の検証結果を維持し、今回は再実行していない。JitPackサービス上の確認はタグ後。mainマージ・タグ・正式配布は未実施で今回の範囲外。詳細は[Timber削除の記録](docs/coordination/3.0.0/2026-11-01-remove-timber.md)。
- 2026-10-31時点の状態: main向けリリースPR作成まで完了。PR65の修正とPR63の最終検証記録を対向承認・CI成功後に統合し、`395f2ff10109068451611a7f3573eb75b2fa923c` から `release/3.0.0` を作成、[Release 3.0.0 PR #66](https://github.com/75py/Android-OverlayViewManager/pull/66) をmain向けに作成した。必須API23/26/35/36、183 unit tests、Debug/Release、lint、独立Java/Kotlin/R8 consumer成功。追加API31のfreeform2件はhost入力非表示による未検証として記録。mainマージ・タグ・正式配布は未実施で今回の範囲外。詳細は[最終検証記録](docs/coordination/3.0.0/2026-10-31-release-validation.md)。
- 作業・統合ブランチ: `work/3.0.0`。
- 分岐元: ローカル `main` の `c71f7fb950ee2a4ce6cba00be82d1b6e02226789`。作成時のローカル `origin/main` も同一。2026-09-12 JSTのfetchでもorigin/mainは同一。
- 準備文書・共有設定を1646b3bへコミット済み。ユーザーの開始指示を受け、同コミットをorigin/work/3.0.0へ初回pushした。以降の変更は個別PRと相互承認を経由する。
- **開始指示受領済み**: 「あなたはcodex側の司令塔として、claudeと一緒に作業を開始してください」。準備中の停止条件を解除し、本書の分担合意・相互承認・検証条件に従って進める。
- `release/3.0.0` は最終統合・検証後の `395f2ff` から作成済み。main向けPRは #66。以後の変更はrelease向けタスクPRと対向承認を経由する。
- `AGENTS.md`、この計画書、`docs/coordination/3.0.0/` の記録、共有用 `.serena/project.yml` と `.serena/.gitignore` をGit管理する。Serenaのcacheとproject.local.ymlはコミットしない。

停止時点の履歴: [2026-09-13-pause.md](docs/coordination/3.0.0/2026-09-13-pause.md)。現在の再開・担当判断: [2026-09-13-coordinator-resume.md](docs/coordination/3.0.0/2026-09-13-coordinator-resume.md)。

## 目的・到達点

ライブラリを3.0.0として大幅に更新し、表示の信頼性、Android互換性、公開API、テスト、配布と利用ドキュメントを整える。破壊的変更は3.0.0として許容するが、必要性・移行方法を記録する。

最終到達点は、検証済みの `release/3.0.0` を作成し、`main` をbaseにしたリリースPRを作成すること。mainへの最終マージ、タグ作成、配布先への公開はこの計画の完了条件に含めない。

## 司令塔・サブエージェントの作業規約

### 固定する司令塔

| 司令塔 | モデル | effort | 責務 |
| --- | --- | --- | --- |
| Codex | Astra (`gpt-6-astra`) | medium | Claudeとの設計・分担合意、担当範囲の直接作業・検証、成果物統合、Claude側PRのレビューと承認 |
| Claude | Fable 5.1 | high | Codexとの設計・分担合意、担当範囲の直接作業・検証、成果物統合、Codex側PRのレビューと承認 |

- 開始時に実際のモデル・effortを確認する。Claudeの正確なCLIモデル識別子は利用環境で確認し、推測で指定しない。指定モデルが利用できなければ、その問題を報告し、無断で代替モデルに変更しない。
- 2026-09-13更新のリポジトリAGENTS.mdに従い、既存の両司令塔が担当範囲の調査・実装・検証と対向レビューを直接行う。従来の必須サブエージェント規約と過去ログの起動案は既定の手順として使用しない。ユーザーが対象作業で明示要求した場合だけ委譲する。
- サブエージェントのモデル・effortは各司令塔がタスクに応じて判断し、**Luna (`gpt-5.6-luna`)、Terra (`gpt-5.6-terra`)、Sonnet 5**から選ぶ。以前のサブエージェント選択方針よりこの指定を優先する。GPT-5.5やHaikuは原則使用しない。許可されたモデルが使えない場合も無断で別モデルに置き換えない。Sonnet 5のCLI識別子も起動時に確認する。
- 両側ともモデル・effort・役割・選択理由をタスク記録へ残す。司令塔のモデル指定とサブエージェントのモデル指定を混同しない。
- サブエージェントの成果報告だけで自動承認しない。相手の司令塔が指摘・検証根拠を確認し、承認判断を行う。
- この指示書とユーザーの最新指示を両司令塔・担当サブエージェントに渡す。作業途中のユーザーによる変更指示も共有する。

### 連絡・作業場所・競合防止

- Orcaの `orca-cli` / `orchestration` スキルを開始時に読み、実環境のガイドに従って調整する。司令塔同士の相談・質問・合意・担当と完了状態をOrca orchestrationへ記録し、**やり取りと判断結果を `docs/coordination/3.0.0/` のMarkdownにも残してGit管理する**。記録方法とテンプレートは同ディレクトリのREADMEを参照する。
- Run、Task、Dispatch、端末、子worktreeは実行時の実在するIDのみ記録する。
- 各編集担当は独立したOrca worktree・ブランチを使い、同じcheckoutを複数エージェントで編集しない。
- 各タスクの開始前に、目的、対象ファイル、編集禁止範囲、依存タスク、受け入れ条件、担当とレビュー担当を双方で合意する。
- 同じファイル、公開API、ビルド設定、バージョン定義、計画書の同時変更は避ける。重なる場合は所有者を一人にし、依存タスクとして順序を付ける。
- Gradle・SDK・エミュレータなど共有資源を変更する作業は調整する。特に依存更新と他担当の基準検証を同時に行わない。
- 担当変更・API変更・新たな不具合・検証失敗・競合を検知したら、影響する作業を止め、両司令塔で範囲と次の手順を決める。無関係な独立作業は継続できる。
- 計画書と統合ブランチの更新・マージ操作はCodex司令塔が直列化する。技術判断と最終的な担当配分は両司令塔の合意を必要とする。
- 連絡や完了確認が途絶えても、同じ編集タスクを重複起動しない。実行状態を確認し、Orcaの復旧手順に従う。

### 言語・計画更新・判断記録

- ユーザーとのやりとりは日本語。PRタイトル・本文は個別PRとリリースPRを含め英語。ソースコードのコメント、JavaDoc、KDocも英語にする。
- 計画と判断ログは振り返り用に日本語で記録してよい。議論の双方の発言要旨・異論・判断根拠・結論を残し、単なる完了一覧にしない。
- タスク着手・担当変更・設計変更・レビュー・検証・統合の節目で、この計画書の台帳と関連ログを更新する。詳細ログを参照しつつ、台帳を現在の状態へ保つ。
- ログには時刻・発言者・Task ID・Orcaメッセージ参照・PR/head SHAを実在する範囲で記録する。未相談・未回答・未承認を合意済みと書かない。
- 合意後は依存する作業への引き渡し前に記録を作る。ログ・計画の更新も関連PRまたは文書PRでGitへ保存し、実装開始後は相互承認規約を適用する。

### PRと相互承認

1. 担当サブエージェントが自己レビューと変更に見合うコンパイル・テストを行い、担当司令塔へ報告する。
2. 担当側がタスクブランチから `work/3.0.0` へのPRを作成する。本文にタスクID、変更理由、破壊的変更、検証結果、未解決事項を記載する。
3. **Codex側のPRはClaude司令塔が、Claude側のPRはCodex司令塔がレビューする。** 相手側の独立サブエージェントによるレビューを使い、相手司令塔が結論を出す。
4. 指摘は実装担当へ戻す。修正後は対象箇所・影響範囲を再確認する。
5. **相手司令塔の明示的なAPPROVE、必要チェック成功、未解決の必須指摘なし**を満たしたPRだけマージする。自分側のレビュー、沈黙、タイムアウトを相手の承認とみなさない。
6. 承認はPR番号とhead commit SHAへ紐付ける。承認後にコード変更、競合解消、rebase等でheadが変われば、相手が差分を再確認して承認を更新する。
7. マージ直前にhead SHA、base、チェック、承認を再確認する。相手の変更を無断で上書きせず、競合解消結果もレビュー対象とする。
8. マージ後は関連タスクの状態と統合SHAを記録し、後続ブランチへ取り込む。新しい変更・失敗・懸念がなければ同じ検証を無目的に繰り返さない。

GitHubのレビュー権限・認証アカウントは開始時に確認する。同一GitHubアカウントでPR作者のself-approvalができない場合も、相手の承認を偽装しない。相手司令塔が実行者・PR番号・head SHA・根拠を記した明示的なAPPROVEコメントを残し、エージェント間承認の証跡とする。GitHubのrequired reviewを満たせない場合、そのコメントで保護ルールを迂回せず、必要な権限・レビュアーの問題として報告する。

## ブランチ運用

```text
main
  └─ work/3.0.0                    # 今回作成した統合先
       ├─ codex/3.0.0/<task-id>    # 個別PR → work/3.0.0
       ├─ claude/3.0.0/<task-id>   # 個別PR → work/3.0.0
       └─ release/3.0.0           # 統合完了後に分岐 → mainへのPR
```

- 個別タスクは合意済みの最新 `work/3.0.0` から分岐する。独立していない変更だけ明示的な依存ブランチを使う。
- 統合先へ実装を直接pushせず、変更は個別PRと相互承認を経由する。
- 開始時のブランチ初回pushには、ユーザー許可済みの準備用文書・共有設定コミットを含めてよい。今回の準備ではpushせず、実装変更を混ぜない。
- release分岐後の修正は `fix/3.0.0/<task-id>` 等から `release/3.0.0` へのPRで行い、同じ承認規約を適用する。`work/3.0.0` への反映要否も記録する。
- タスクID、担当、状態、PR、承認SHAを以下の台帳へ記録する。初期担当は提案であり、開始前に両司令塔が確定する。

## 前回レビューの基準値

2026-09-11、変更前の `c71f7fb` をJDK 17、Gradle 8.9、Android SDK 34で検証。

| 検証 | 結果 |
| --- | --- |
| core / opt-timber / sample Debugビルド | 成功 |
| ローカルテスト | 89件成功（core 69、opt-timber 15、lint 4、sample 1） |
| core lint | エラー0、警告9 |
| sample lint | エラー2、警告124 |
| 実機・エミュレータ試験 | 未実施 |

sampleのエラーは `SampleAllOptionsActivity` と `SampleOverrideScreenBrightnessActivity` のData Binding内部向け `OnProgressChanged` 利用による `RestrictedApi`。

表示状態、並行処理、Androidのタッチ制限などの所見はコード・仕様による確認であり、全てが端末で再現済みではない。Activity保持のリーク懸念は未確定。修正タスクでは再現・根拠を確認してから変更する。

## 作業リスト・依存関係

状態は `未着手 → 合意済み → 作業中 → 相互レビュー中 → 統合済み` とする。検証不能・判断待ちは理由と担当を記録し、完了扱いにしない。

| ID | 作業 | 担当（未合意は案） | 依存 | 状態 |
| --- | --- | --- | --- | --- |
| T00 | 司令塔起動・作業体制と担当の合意 | 両司令塔 | 開始指示 | 統合済み（PR #21、追記あり） |
| T01 | 3.0 API・互換性・ライフサイクル設計 | Codex主担当、Claude協議 | T00 | 統合済み |
| T02 | CI導入・既存lintエラー解消 | Claude | T00 | 統合済み |
| T03 | ビルド・依存・SDKの更新 | Codex（Claudeから残修正を移管） | T01, T02 | 統合済み |
| T04 | 表示状態とスレッド処理の修正（T04a〜cの集約行） | Codex | T01, T03 | 統合済み（T04a〜c） |
| T04a | 不変設定・結果・状態型の追加 | Codex | T01, T03 | 統合済み（補足PR36も統合） |
| T04b | 同期表示状態機械の段階移行 | Codex | T04a | 統合済み（PR40、3e960b8） |
| T04c | 一時互換APIの最終除去 | Claude実装・Codex対向承認（実際はDevin実装・Claudeレビュー） | T07, T10 | 統合済み: PR61 2c256a8（Devin再実装、旧Claude worktreeの7d5af7b/WIPは不採用）、JVM可視性の追補PR62 208588f。両PRともCI成功。PR62はCodex承認なし・ユーザー許可でマージ |
| T05 | 監視・座標・権限境界の見直し | Claude（T05aテスト修正のみCodexが直接実施） | T04b | 実装統合済み。必須matrixの権限・実座標検証成功、追加修正PR65を497a5e2へ統合済み |
| T06 | タッチ透過・ドラッグの互換性改善 | Claude | T05b実装統合 | 実装統合済み。別UIDはPR64で検証/統合、最終drag/freeformはAPI35/36成功。PR65を497a5e2へ統合済み |
| T07 | Timber連携の安全性改善 | Claude | T01 | 段階1〜3統合済み（PR37）。寿命L1〜L7はPR54 head `c13acee`、40 tests成功・lintエラー0/警告2・3 module build成功。最終相互承認・CI成功後6c9e2aaへ統合済み。2026-11-01: ユーザー判断でTimber連携自体を削除（PR68、`8794018` へ統合済み） |
| T08 | 初期化・Activity寿命・リソース解放 | Claude | T05, T06実装統合 | 統合済み（PR51 d6ccdf2、111 tests成功） |
| T09 | カスタムlintの修正・配布 | Claude | T03, T06 | 統合済み（T09a PR42 65c7e95、stage 2はPR61 2c256a8）。Kotlinの`OverlaySpec(allowOutsideBounds = true)`/`copy`は未検出で、移行ガイドに既知の制限として記載 |
| T10 | sample・README・3.0移行ガイド | Claude: sample / Codex: docs、相互レビュー | T07寿命統合、T08、T09 stage 1 | 完了: PR57 c298798 / PR56 9708061へ統合。現SHA対向承認・CI成功、API36端末3件・HTML表示・リンク確認済み |
| T11 | 3.0.0バージョン・成果物の整備 | Claude実装、Codex最終検証 | T10, T04c | 完了: 3.0.0/id10、AAR/POM/sources/consumer rules/lint.jar、独立Java/Kotlin/R8 consumer成功。JitPackサービス上のビルドはユーザー判断に従いタグ作成後。2026-11-01: 配布をcoreのみとし、導入座標を `com.github.75py:Android-OverlayViewManager` へ変更、core単体consumer成功（PR68、`8794018` へ統合済み） |
| T12 | 統合検証・端末試験・最終相互レビュー | 両司令塔 | T11 | 完了: PR65/63の対向承認・CI成功を確認し395f2ffへ統合。183 unit tests、必須端末matrix成功。追加API31 freeform2件は前提不成立の未検証（詳細記録参照）。2026-11-01: Timber削除後の候補で134 unit tests、API36 sample全31件成功。API23/26/35は10/31の結果を維持（PR68、`8794018` へ統合済み） |
| T13 | release/3.0.0作成・mainへのPR | Codex、Claude確認 | T12 | 完了: 395f2ffからrelease/3.0.0を作成しmain向けPR66を作成。mainマージ・タグ・配布は未実施・対象外 |

T02とT01、T04とT07などは編集範囲が独立する場合に並列実行する。T03中のビルド検証や、T04〜T06・T08の同一coreファイル変更は直列化する。大きいタスクはファイル所有範囲が明確な小PRへ分割してよい。

### T00: 起動・合意

- [x] 両司令塔のモデル・effort、Orca連絡経路、GitHub権限とレビュー証跡の方式を確認する。
- [x] main/originの状態と準備用計画書を確認し、`work/3.0.0` を共有する。
- [x] 各司令塔が担当サブエージェントを起動する。Task/Dispatch、worktree、ブランチ、モデル・effortを記録する。
- [x] 各タスクの担当・レビュー担当・ファイル所有者・受け入れ条件を確定する。

受け入れ条件: 両司令塔の合意が記録され、担当が重複せず、相手が実際にレビュー可能。

### T01: 3.0の設計

以下のチェックは設計判断と移行範囲の合意を示す。各機能の実装完了はT04以降で管理する。

- [x] Activity内表示と他アプリ上の表示の責務・権限・公開APIを区別する。
- [x] 公開APIのスレッド契約、表示要求と実際のattachment、失敗通知、再試行、hide/disposeの意味を決める。
- [x] initの複数回呼び出し、Activity破棄・再生成、呼び出し側の所有・終了責任を決める。
- [x] minSdk、compileSdk/targetSdk、JDK/Gradle/AGP、検証OS、Java/Kotlin利用互換性を合意する。バージョンは開始時の公式情報で確認する。
- [x] 保守性改善に合わせて適宜JavaをKotlinへ置き換える。両司令塔が対象・理由・所有者を合意し、各関連タスクに移行範囲を追記する。全面的な機械変換やCompose対応は自動的にスコープへ入れない。
- [x] Kotlin変換と動作変更は可能な範囲でPRまたはコミットを分ける。Java呼び出し互換性、nullability、JVMシグネチャ、公開APIと移行ガイドへの影響を検証する。
- [x] 破壊的変更と2.xからの移行方針を記録する。

受け入れ条件: API・寿命・スレッド・対応環境の判断が文書化され、双方が合意している。

### T02 / T03: CIとビルド基盤

- [x] Debugビルド、全ローカルテスト、core/sample lintをCI化する。
- [x] sampleのRestrictedApiエラー2件を解消する。全体抑制やbaseline追加だけで隠さない。
- [x] 警告を実害・互換性・文書等に分類し、残すものは理由を記録する。
- [x] AGP 3.2.1の旧buildscript宣言と8.5.1のplugins宣言の二重管理を解消する。
- [x] 合意したバージョンへ関連依存を段階更新する。Kotlin移行に必要な設定・依存を維持・整備し、不要なktx、legacy依存、Jetifierの要否を確認する。
- [x] Manifestの古いpackage指定・overrideLibrary等、Gradle非推奨設定、wrapperの整合性・checksumを見直す。

受け入れ条件: 合意したツールチェーンでCI成功。残存警告に説明があり、クリーンな環境で再現できる。

### T04: 表示状態・スレッド

- [x] addView失敗後にisVisibleがtrueになる問題を再現して修正する。
- [x] workerのshowがキュー待ち中にmainのhideが先行する問題を再現して修正する。
- [x] WindowManager操作と状態遷移を一体で直列化し、可変LayoutParamsの共有も契約に合わせて扱う。
- [x] add/update/removeの失敗通知、失敗後の再試行、連続show/hide/updateを確認する。

受け入れ条件: 権限未許可→許可→再表示、無効token、キュー順序、重複操作の回帰テストが通り、実表示と状態が矛盾しない。

### T05 / T06: 監視・座標・操作

- [x] `setDraggable(true).show(); setDraggable(false); hide();` の監視解除漏れを修正する。
- [x] Activity内ドラッグがシステムオーバーレイ権限に依存しないようにする。
- [x] ScreenMonitorの追加ウィンドウ方式を再評価し、対象ウィンドウのInsets・座標とWindowMetrics等を使う方針を検討する。
- [x] Android 12以降の非タッチウィンドウ・不透明度・複数重なりへの対応を行う。alphaを一律0.8にするだけで完了としない。
- [x] DOWN/MOVE/UP/CANCEL、クリックとドラッグの区別、タッチ消費、multitouch、画面外配置を確認する。
- [x] 回転、RTL、ステータス/ナビゲーションバー、edge-to-edge、マルチウィンドウで座標を確認する。

受け入れ条件: 権限なしのActivity内ドラッグ、監視終了、別UIDアプリへのタッチ透過を確認でき、対応範囲・制限が明文化されている。

### T07: Timber

2026-11-01: ユーザー判断でTimber連携自体をリリース前に削除する（PR68）。以下は削除前の作業記録として残す。

- [x] ログバッファ変更とTextView更新を安全に直列化する。
- [x] `maxLines` の0・負数・縮小時の仕様を定め、境界テストを追加する。
- [x] 高頻度ログによるUI負荷、複数行ログ、Activity登録と表示・終了を確認する。
- [x] Timberの対応バージョンと公開依存関係を確認する。

受け入れ条件: 背景・同時ログでUIスレッド違反やコレクション競合がなく、保持量・更新負荷が制御される。

### T08: 寿命と解放

- [x] WeakHashMapの値からActivityが間接保持される懸念を、参照経路・画面再生成・必要に応じヒープで確認する。
- [x] Activity終了時のwindow、cache、listenerの解放を設計に合わせて実装する。
- [x] 再initで既存の監視windowが残らないことを確認する。
- [x] アプリ外表示のContextと明示的な終了処理を検証する。

受け入れ条件: 破棄済みActivityや終了済みwindowの不要な保持がなく、再初期化と終了が定義通り。未再現の懸念を修正済みと報告しない。

### T09: lint

- [x] `lintPublish`でAARへlint.jarを同梱する。
- [x] IssueRegistryのAPI互換性・vendor等の宣言を現行lintへ合わせる。
- [x] Detectorで宣言クラス・引数数・定数値を確認し、同名の他APIで誤警告・例外を出さない。
- [x] Java/Kotlin、quick fix、実際のjarロード、別consumerでの検出を検証する。
- [x] 3.0で変更する公開APIに検査内容を合わせる。

受け入れ条件: 生成AARを取り込む別アプリで必要な警告が出て、無関係なコードには反応しない。

### T10: 利用例・文書

- [x] READMEにActivity内表示とアプリ外表示の動く例を分けて載せる。
- [x] 権限設定からの復帰・再確認、表示参照の保持・終了、スレッド契約を説明する。
- [x] sampleのHTML表示コードと実装を同期する。可能なら実装から生成し、package-private APIの案内を除く。
- [x] 対応OSと制限、長時間表示とアプリ側のサービス責任、現在のAndroid制限を公式仕様で確認して説明する。
- [x] CHANGELOGと2.x→3.0移行ガイドを作る。破壊的変更・置換例を網羅する。
- [x] 見た目や操作の変更はスクリーンショット・動画をPRへ添える。

受け入れ条件: 公開APIだけで例がコンパイル・動作し、初回未許可と終了まで説明されている。

### T11: バージョン・配布

- [x] `version.properties`を3.0.0へ更新する。変更前の値は2.0.0 / id=9、現在は3.0.0 / id=10。sample用versionCodeの増分と既存公開履歴の整合を確認する。
- [x] core / opt-timberの成果物バージョン、artifactId、POM、公開APIに現れる依存のapi/implementationを確認する。
- [x] Release AAR、sources、consumer rules、lint.jar、ライセンスを確認する。
- [x] 新しいconsumerからRelease成果物を取り込み、依存解決・R8有効ビルド・利用例を確認する。
- [x] JitPack等の配布手順・必要なJDK設定・導入座標を確認する。ここでは正式公開しない。
- [x] 2026-11-01: Timber削除後のcoreのみの配布を確認する。AAR/POM/sources/consumer rules/lint.jar、core単体のJava/Kotlin/R8 consumer成功。導入座標は公式の全モジュール形式 `com.github.75py:Android-OverlayViewManager:<version>` へ変更。
- [ ] タグ作成後、JitPackサービス上のビルドと導入座標の解決を確認する。ユーザー判断後に実施。

受け入れ条件: 3.0.0の成果物が一貫し、別consumerから利用でき、配布手順が再現可能。

### T12 / T13: 統合とリリース候補

- [x] 実装タスクのPR・相手承認・統合SHA・検証根拠を照合する（PR61/62は記録済みユーザー指示による例外を明記）。最終記録PR63もa47d95cへのClaude承認・CI成功後に統合済み。
- [x] 計画書と司令塔間ログをGit管理し、分担・異論・判断・承認の経緯を記録する。最終台帳はPR63でレビュー/統合済み。
- [x] Debug/Releaseビルド、全ローカルテスト、lint、consumer試験を最終製品候補で実行する（以後test/doc変更のみ、詳細SHAは最終検証記録）。
- [x] 合意したAPI23/26/35/36の端末で、権限拒否/許可、実表示、再表示、別UID透過、ドラッグ、画面再生成を確認する。SDK対象外と追加API31のfreeform未検証は最終記録で区別する。
- [x] 現AGENTS.mdに従い両司令塔が直接、公開API・移行・配布・状態遷移を相互確認する（追加subagentなし）。
- [x] 合意した統合SHA `395f2ff` から `release/3.0.0` を作成してpushする。
- [x] `release/3.0.0` → `main` のPR #66を作成する。版、変更要約、移行方法、検証結果、既知の制限、関連PRを記載し、Claude司令塔へ最終確認を依頼済み。
- [ ] ユーザーへreleaseブランチ、main向けPR URL、実施済み検証、残課題、利用したエージェント構成を報告する。
- [x] 2026-11-01: Timber削除後の候補で全ローカルテスト134件、lint、Debug/Release、core単体consumer、API36 sample全31件を確認する。API23/26/35は10/31の結果を維持する。
- [x] 2026-11-01: PR68の現head対向承認・CI成功後に `8794018` へ統合し、統合SHAをPR66コメントへ記録、work/3.0.0を同SHAへfast-forwardしてpushした。merge操作はCodex。
- 文書追記後を含むPR66の現headごとのCIと対向確認は、同PRのchecksとSHA付き確認コメントで追跡する。

受け入れ条件: 検証済みリリース候補のmain向けPRが存在する。未解決の不具合・未実施試験・承認状態を隠さない。

## 実行時の記録テンプレート

各タスクについて以下を追記する。計画書の更新担当へ報告し、複数担当が同時にこのファイルを編集しない。

```text
Task ID:
状態:
担当司令塔 / 相手レビュー司令塔:
実装・検証・レビュー担当（モデル / effort）:
Orca Run / Task / Dispatch / worktree:
編集対象・禁止範囲:
依存タスク・合意記録:
ブランチ / base SHA:
PR URL / head SHA:
検証コマンド・結果・証跡:
相手のAPPROVE（URL・対象SHA）:
統合SHA:
未解決事項・次の担当:
```

## 開始後の最初の指示

ユーザーから開始指示を受けた司令塔は、この文書とユーザーの最新指示を読み、T00から始める。相手の司令塔と担当・API設計の進め方を合意してから、それぞれのサブエージェントに限定したタスクを渡す。相手からの承認前に個別PRをマージしない。

## 2026-09-12: T00実行記録

- 開始ログ: [T00開始・分担協議](docs/coordination/3.0.0/2026-09-12-t00-start.md)。
- Orca Run: `run_18f7185e91aa`。
- Codex: 既存端末でAstra / mediumを確認。
- Claude: 既存端末でFable 5.1 / highを確認。Task `task_7ce398407cc5` / Dispatch `ctx_1916f5521532` の開始を確認。
- CLI内のモデル識別子: `claude-fable-5-1`、`claude-sonnet-5`。子の実利用は起動結果で別途確認する。
- 認証: GitHub `75py`、ADMIN。統合ブランチはprotected=false。同一アカウントの場合は相手司令塔自身のSHA付きAPPROVEコメントを用いる。
- 記録用ブランチ: `codex/3.0.0/t00-coordination`。統合先と別worktreeで文書を編集する。
- 提案中: T01の設計文書はCodex、T02のCI/sample既存lintはClaude。実装着手は双方の所有範囲合意後。
- 未解決: ClaudeがCLI実行不能を最終報告。worker_done送信も不能なため当該試行をabandonし既存端末を保持。ユーザーによる実行環境の復旧後、同一Taskを新Dispatchで再開する。双方の分担合意、各側の子起動、相互レビューは未実施。

### 00:32 JST以降の再開

- ユーザーがClaude復旧済みと再開を指示。ClaudeからOrca経由で復旧・分担提案を受信（msg_ce45742087c4）、Codexが同意（msg_0ffb232045e4）。
- T01とT02の所有範囲合意により最初の並列作業を開始。T00のレビュー通信/GitHub側確認は継続する。
- T01: Terra / high（launch.effective確認）、Task task_5c129e6aca40 / Dispatch ctx_f585ff543e5e。隔離worktree codex-3.0.0-t01-design。編集対象docs/design/3.0.0-api.mdのみ。実装・Gradle実行はなし。
- T02: Claude所有の.github/workflows、sampleの既存RestrictedApi修正のみ。ビルド設定・core・opt-timber・lint・version.propertiesの編集禁止。Gradle共有資源はT02側で使用。
- PR #21: 開始記録の文書PR。復旧・合意・子起動記録を追記し、最新headでClaudeの承認を受ける。

### 第1波の台帳（2026-09-12 00:49 JST）

- T00: PR [#21](https://github.com/75py/Android-OverlayViewManager/pull/21)、head cdcd6003559db84aa64b7434bb72a3a5db658b5c、Claude承認 [5636971646](https://github.com/75py/Android-OverlayViewManager/pull/21#issuecomment-5636971646)、統合SHA d67f2e7212fe6b4757b316afae15e384056cfee6。文書差分検査成功、必須CIなし。
- Claudeはユーザーによる復旧後、独立司令塔Run run_3ae778449744を作成。Codex Run run_18f7185e91aaとの対等な相互連絡へ移行。旧T00試行を再Dispatchしない。
- T02: Sonnet 5 / high（Claudeからlaunch.effective報告）、Task task_336fecdad101 / Dispatch ctx_bebb1ab66ddc。worktree claude-3.0.0-t02-ci-lint、base 1646b3b。CIとsampleの指定2 Activity・関連layout/assetsのみ。Codex側の独立レビュー待ち、実装中で未承認。
- T01: 初稿ebccbc8をCodexが確認し、仕様矛盾をTerra highへ差し戻し。後続Task task_5eec657e9b5e / Dispatch ctx_68f179dceb5c、head b374eeeca3403de0c080faecf96b1dec232063c0、[PR #22](https://github.com/75py/Android-OverlayViewManager/pull/22)。文書差分検査成功、Gradle未実行。Claude側レビュー依頼済み、API決定は未承認。子端末はworker_done後に解放済み、worktreeと成果は保持。
- 詳細: [第1波の判断ログ](docs/coordination/3.0.0/2026-09-12-wave1.md)。

- 00:52 JST: T01主要方針は双方合意（msg_aa4d17bac5ae、msg_14ab33b282fa）。cause nullable、有効spec/部分更新、focus/移行例の修正をTerra high（task_a00e41713481 / ctx_422c19486993）が実施中。最新head承認はまだない。

## 中断・再開入口（2026-09-12）

ユーザー: 「そろそろ寝ようと思うので、キリのいいところで中断して」。以降は保存・状態確認のみ。T03以降は未着手。

1. 本書と [中断ログ](docs/coordination/3.0.0/2026-09-12-pause.md) を読む。文書更新はcodex/3.0.0/coordination-wave1に保存し、未承認のため統合しない。
2. ユーザー再開後、両司令塔のOrca Run/端末を再確認。T02既存Dispatchを重複起動せず、許可待ちの解消を確認する。
3. PR22最新headのClaude側増分レビューを実施。旧head b374eeeにはREQUEST CHANGESがあり、最新headの承認はない。
4. T02は未コミットのsample変更を既存worktreeに保持。CI未完成、ビルド/テスト/lint未検証、push/PRなし。検証環境復旧後に担当が完成させる。
5. 文書PRの相互レビュー後に計画・ログを統合。T01/T02が統合されるまでT03へ進まない。

- 中断確定: PR22最新head a1fcfeb11fe61391e3372b9184c30e9568ac73a8をpush/clean確認。設計子はOrca完了通知失敗後に最終応答で終了したためworker-stopで端末を停止。T01再レビューとT02許可待ちは未完了のまま保持。

## 13:17 JST: 再開

- ユーザーが「再開してください」と指示。Codexのmsg_3c935a7e5029、Claudeのmsg_ea9f31f2fa95で再開連絡を確認。
- PR22 a1fcfebに未反映の既知指摘をCodexが確認。Luna/high（launch.effective確認）のtask_0939bd1375f5 / ctx_8da0aa6c1a15が限定修正。spec getter main-thread、明示的spec/Java overload、NOT_ATTACHED診断、移行表の不足を対象とする。新設計は導入しない。
- T02は同一ctx_bebb1ab66ddcのBash許可待ちが続き、進行中扱いだが実行は停止中。ユーザー側操作が必要。重複Dispatch・許可代答はしない。
- ClaudeはFable5.1/highで復帰。PR23の記録確認は継続、最新再開追記後のSHAを承認対象にする。

## 13:25 JST: 段階移行の合意

- T04依存にT03を追加。T04aはcoreの新しいspec/result/state/failure型とJava/Kotlin consumerコンパイル試験のみ、既存OverlayView/OverlayViewManagerへ触れない。
- T04b以降で状態機械・寿命・ドラッグを段階移行。旧API除去はT07/T10のconsumer更新と同期し、最終版に互換shimを残さず各途中PRはビルド可能に保つ。
- T07はT01承認後にJavaのスレッド/maxLines修正を先行可能。新core API依存のdisposeはT04/T08後へ分ける。GradleはT02と直列化する。
- 合意元: Codex msg_e9a0f7964a8b、Claude msg_81f062bf63c9、Codex msg_d08b59b6b18d、Claude msg_ca3fc083ed95。
- PR23 head64f959fへの[Claude承認](https://github.com/75py/Android-OverlayViewManager/pull/23#issuecomment-5643424389)を確認し、506f996474423482b33d14eb80dcaaa278633fa4へ統合。

## 13:35 JST: T01統合・T02検証移管

- T01: Luna/high修正head6a2ce743e724358a1da7548c8cc07a5abf49cf0aへの[Claude承認](https://github.com/75py/Android-OverlayViewManager/pull/22#issuecomment-5643464042)を確認。PR22統合SHA=c8c2660df3a44b14831ab307b0ee4f0b135c0561。文書差分検査成功。Lunaのworker_doneは実受信してsettlement/release済み。
- T02: ユーザーが許可応答し作業再開した後、Claude側JDK読み取り・SSH制約でローカル検証とpushが失敗。ブランチclaude/3.0.0/t02-ci-lintのbf3e42bb48a60d87d5cd838263f4cdad408639cb（12706b6 CI＋bf3e42b sample修正）をCodexが通常権限経路でpush。
- T02独立レビュー・検証: Terra/high、task_2be9b58c2828 / ctx_382b023d4c6e、別worktree codex-3.0.0-t02-review、bf3e42b固定。Gradle共有資源はこの担当へ移管。結果待ち、承認は未実施。
- Claudeが同SHAのdraft PR/remote CIを作成担当。コード変更時は再検証範囲を調整する。

### T02独立検証（2026-09-12 13:42 JST）

- Terra/high（task_2be9b58c2828 / ctx_382b023d4c6e）がbf3e42bb48a60d87d5cd838263f4cdad408639cbを検証。必須ビルド・89テスト・core/sample lint成功（エラー0、警告9/124）。168タスクを再実行し、生成Data Bindingコードもレビューした。
- CIの明示的read権限と既存HTMLのonDestroy順序差を改善提案。Codex司令塔は現在の振る舞いの回帰とは判定せず、限定修正をClaude側へ依頼（msg_aab84c40f1c7）。PR・GitHub Actionsの結果を待ち、承認は最新headへ別途行う。
- ローカルGradle資源を解放。検証担当は最終回答まで完了したがworker_doneがruntime不達で届かず、transcript確認後に当該端末のみworker-stop。成果とworktreeは保持。

### T02統合とT03引渡し（2026-09-12 13:54 JST）

- PR24最新head8510b6e0c8cfd855cc6fcbbe3f3de6e14b47d4edはCodexが限定差分を再確認し、GitHub Actions run34673893306成功後にAPPROVE。統合SHA9192f8360b79ad71d2b37fc3b886d5e5d91c467c。PR25はClaude承認済みhead2b0182fをf69e7bf21f6d27e35d913ef7c6eb856d67700e7fへ統合。
- 残存警告の対応先を双方で合意（msg_611bc9df8fa2 / msg_b0528f5bf522）。SDK/依存はT03、core accessibilityはT06、VisibleForTestsはT04、sample固有はT10。詳細分類はPR24本文。
- msg_5dc7170819a3でClaudeへT03開始を引渡し。Sonnet5/high、統合SHAから独立worktree、公式情報で版を確定、必要ならCodexが検証担当。T07のJava先行段階はソースのみ並行可、dispose統合はT04/T08後、GradleはT03優先。
- 詳細: docs/coordination/3.0.0/2026-09-12-wave2.md。

- 13:58 JST実起動（msg_add30b0b0135）: T03 task_ddc6ad210b34 / ctx_2f7b18d0b503、T07段階1 task_3bee9d099ded / ctx_5816cf1fe027。双方Sonnet5/highをlaunch.effectiveで確認。T07はJavaのバッファ・main描画・maxLinesのみ、dispose/lifecycleは未実施。

### T07段階1統合とT03復旧（2026-09-12 14:19 JST）

- T07 PR27: head27d4f8205b9ff07cfb47388c04173ab55f2c49f2をTerra/high（task_e055de0f3863 / ctx_d7cc040001a3）が独立レビュー。24テスト成功（15既存+9新規）、opt-timber lintエラー0・既存依存警告3。CI run34674836991成功とCodex承認後、5eca72527047b9f16ed931570635e3836f3f60efへ統合。
- T07全体は未完了。次段階でthresholdのスレッド間可視性をvolatile/lockにより修正する（msg_2e4494b74956提案 / msg_4492b071b8f0同意）。Kotlin化はT03後、dispose/lifecycle統合はT04/T08後。今回の承認を全スレッド安全性・寿命管理の完成とは扱わない。
- T03 ctx_2f7b18d0b503は調査後にworker_doneなしでターン終了。Codexがrendered screenで確認しmsg_b7c41f28cf73で通知、Claudeがmsg_8c33cf721900で事実を確認して所有側で復旧すると回答。編集成果はまだない。重複起動しない。
- 最新詳細: docs/coordination/3.0.0/2026-09-12-wave3.md。

- T03再試行（msg_b8baecba66f8）: task_ddc6ad210b34 / ctx_d9dde85f3055、term_d69f62a2-5043-41ba-8710-54fec875164e、同一worktree。旧試行をstop/release後にretry-ofで起動。Sonnet5/highは起動引数で指定、launch.effectiveは空で実効値確認待ち。旧調査を引き継ぐ方針に双方同意（msg_ad03ab603726 / msg_b9dc244277f7）。

- T07実装attemptはターン終了後stop/release（msg_c07bedb9cf18）。PR成果の統合済みとOrca成功通知未受理を区別。旧T03の完全なtranscript回収は停止後に失敗し、確認済み事項の要旨のみを再担当へ引き継いだ。

### T04の段階と最終互換API除去（14:32 JST双方合意）

- T04a: T03統合後に新しいimmutable spec/result/enumを追加。既存OverlayView/Managerは変更しない。
- T04b: 状態機械とmain-thread同期処理を導入。段階の受け入れ合格でT05/T06/T08を順に進められるが、一時互換APIを残す間はT04全体を完了としない。
- T04c: T07/T10のconsumer移行PR後、Codexがcore一時互換APIを除去する独立PRを担当。最終公開APIとJava/Kotlin利用を検証し、Claudeが承認する。
- T10の依存はT04全体ではなくT04bまでとし、T04cとの循環を避ける。T11はT10とT04cの双方完了が必要。
- 提案msg_58204d3d71a0（14:29:50 JST）、Claude同意msg_31c3ba95b7b4（14:32:18 JST）。API設計自体の変更はない。

T03はClaude報告でAGP9.2.1・Gradle9.4.1/JDK17・compile/target36/minSdk23の3コミットまで進行、依存更新中。ここではビルド検証済み・採用確定とは扱わず、候補SHAと公式根拠・検証を次に確認する。

### T03構成判断と基準検証（14:50 JST）

- AGP9の組み込みKotlinと新DSLを採用し、無効化フラグ・明示的kotlin.android適用を除去する方針に双方合意（msg_f61c1953e946 / msg_1a1846f89349）。新DSLへの設定移行をT03内で完了する。
- Terra/high task_5fa509223d3f / ctx_d750aaf55990が86eb4f8を実検証。Gradle9.4.1の設定フェーズでlint/build.gradleのProject直下sourceCompatibilityが未知プロパティとなり停止。ビルド・テスト・lintは未実行。wrapper bootstrap/checksumは成功、選定した直接依存の公式POMは実在を確認した。
- CodexはこれをP1の候補ビルド阻害として修正必須と判断。初期の「coreにKotlin pluginがない可能性」という仮説は実コード確認で訂正（既に適用済み）。JVM target不整合はこの時点で再現されておらず、修正版でJava/Kotlin17の実コンパイルを確認する。
- Claude報告msg_0efbd3db7da6: 新DSL移行c914d43782ef284bc4739c277166f9425eaf1e0e完成、lint DSL修正中。AGP9.2.1 POM上のKotlin2.2.10・lint32.2.1を確認。担当自己申告はclaude-sonnet-5/high（手動起動のlaunch.effectiveは空のまま）。
- PR28は承認・CI成功後に1af6dfb6b23202eca18a3e4f42f8a084061440acへ統合。非ブロッキング指摘のT04a/b台帳行を本更新で追加。
- 詳細: docs/coordination/3.0.0/2026-09-12-toolchain.md。

- T03修正版24fc1f2faacedf088eb7dbefd6d2bf961562af6bをpushし、Terra/high task_74810ea07694 / ctx_d88e20a3160aで再検証開始（msg_be74df233e72 / msg_15ff4dbb7933）。組み込みKotlinのjvmTargetがcompileOptionsを継承する公式既定を採用し、一時Java/Kotlinコードで実証する。前回未実行だった全チェックをこのSHAで行う。

- 24fc1f2のCI run34676815383とTerra再検証はsample/build.gradle36の旧proguard-android.txtで設定失敗（msg_30d961482558）。core/Timberは個別構成でJava/Kotlin双方向コンパイル・class major61を実証。全98テストとlintは未実行のまま。次の設定修正後に必須全チェックを再実行する（msg_4c4ceee43442 / msg_8e7f857cf73f / msg_5b1b01e48d25）。

### T03残修正の担当移管（2026-09-12 15:29 JST）

- 7a05b90のProGuard修正をCI・Terra/highで検証。core/Timberビルド、Timber24件・lint4件は成功。sampleのR.id switchで46件のコンパイルエラー、残るcore/sampleテストとAndroid lintは未完了。
- 事前の条件付き合意に該当し、Claudeから最終SHA・未解決事項・PR本文を引き継いだ（msg_36833232803e）。旧担当のworker_done/releaseと編集終了を確認（msg_f0d13fbdf431）してから、Codex Terra/high task_219a9b571780 / ctx_f6d6f9259023を新checkoutに起動。Gradleと編集を専有する。
- R.id分岐の最小互換修正をT10からT03へ前倒し。広いKotlin移行はT10のまま。既存コミットを保持し、新T03 PRをClaudeが独立レビュー、SHA固定APPROVE後にCodexが統合。PR29は新PRへの参照付きでClaudeがcloseする。
- PR30文書は19c4252674e448cf46bcfdd092cbea4268c48d96へ統合。詳細と根拠はdocs/coordination/3.0.0/2026-09-12-toolchain.md参照。

### T03候補の検証完了（2026-09-12 15:43 JST）

- PR31 head24e93fd78b1e89c4d8d7c737f16b4d1bf2a69546。sampleのID分岐を互換化し、Robolectric fixtureをAPI23へ移行。許可・拒否の両ケースを検証。本番coreの権限動作は未変更。
- 全ビルド・テスト・lint成功後、テストのみの追補をcore70件で確認。総数99件（70/24/4/1）、failure/error/skip 0。core/sample lint error0、warning12/61。sample androidTest APKビルド成功、端末実行は未実施。最終headのCI run34678799436成功。
- 独立レビューと最終SHA APPROVEはClaude待ち。相手端末の受信確認コマンドが許可待ちで停止していることを確認。未承認のため未マージ、T04a以降は未着手。AGENTS.mdのSDK/Gradle記載更新はT03統合後に行う。
- 残存警告の対応案・受信処理の手戻り・担当終了の証拠はtoolchainログに保存。後続作業へ進む前に相手のレビュー/承認を確認する。

### T03統合とT04a開始（2026-09-12 16:10 JST）

- PR31はClaude/Sonnet5 highの独立レビューと24e93fdへのAPPROVE（comment5644370904）、CI run34678799436成功後、00b45cb9fbc78d4911e164fc8c5109b936eafc16へ統合。PR32文書は先に7be795cへ統合済み。
- T04a: Terra/high task_6ca5c3ca3e03 / ctx_31dbaecdd7b2、codex-3.0.0-t04a-models、base00b45cb。新Kotlin spec/result/enumとJava/Kotlin利用テストのみ。既存表示処理は未変更、Gradleはこの担当が専有。
- AGENTS.mdのJDK17/SDK36/Gradle9.4.1/AGP9.2.1と組み込みKotlinの記載を実構成へ更新。成果物のstdlib依存とPOMはT11/T12で実測する。既存Kotlin相互コンパイル証拠と、最終公開成果物の検証を混同しない。
- T04bの読取調査を完了。新結果APIをT04cへ遅らせる子の案は依存循環のため不採用。最小consumer修正を含む分担をClaudeへ相談中。詳細: docs/coordination/3.0.0/2026-09-12-api-implementation.md。

### T04a・T07段階2統合とT04b開始（2026-09-12 17:03 JST）

- T04a PR33: head3224165、Claudeの独立レビューとAPPROVE（5644524714）、CI34680272503成功後、復旧対応Codex端末が997a958へ統合。Java異常系・既定値・Builder snapshot補足と不要なconstructor overload削減は小さな別PRで対応する。
- T07 PR34: headf86c40fec07845a91dead130cee175407a7a84f9。Terra/high独立レビューtask_0f937a90d7eb / ctx_e954a5fd2d52でblockingなし、25 tests成功、lintエラー0。CI34681799560成功、Codex承認5644608014後、d2a1dd6dd78fc1dd30ae0caa7f185cb6b30cb66aへ統合。テストの同期自体にhappens-beforeがあるため、volatile削除を検出するテストとは扱わない。
- T04b: Terra/high（launch.effective確認）task_8dae019402ea / ctx_026ea69247c9、codex-3.0.0-t04b-state、base d2a1dd6。core manager/view/adapterのKotlin同期状態処理、新結果API・4 factoryを導入する。旧setter/noarg updateはeffective specと分離した一時橋渡しのみとしT04cで除去する。
- 段階移行案はClaudeがmsg_bf7ddf364470で合意。Sample2Activityのshow代入分割だけT04bに含め、sample全体はT10、同一Application init契約はT04b、Activity寿命はT08、opacity budgetはT06とする。
- msg_44fa28c940e9でClaudeへT07 Kotlin段階を引き渡し。opt-timberとcoreの編集を分離し、GradleはClaudeに先行枠、T04bは編集後に検証枠を問い合わせる。詳細: docs/coordination/3.0.0/2026-09-12-api-implementation.md。

### 補足検証とKotlin移行のレビュー（2026-09-12 17:25 JST）

- T04a補足PR36 head2d2dc4b: 不要constructor overload削減、Java正常/異常値とsnapshot検証。初回テストの正常サイズ誤認を親が差し戻し、Luna/high修正後83 core testsとjavap確認成功。Claudeの独立レビュー待ち。
- T04b候補4a24cd2は未承認。親が破棄後のbackend参照・古いdetachListener保持等を6点差し戻し、同じTerra/high担当が修正中。
- T04bに補助monitor request/cancel除去と最小drag座標橋渡しを含めることにClaudeが同意（msg_16212d73b4f5）。T05は完全bounds/insetsとmonitor撤去、T06は完全drag処理とopacity admission。橋渡しの限界と検証を明示する。
- T07 Kotlin候補a95f227をpushし、Terra/high task_18c7821b0712 / ctx_c704670bf482で独立レビュー・Gradle検証中。テスト用メンバのpublic化は公開APIの審査対象であり、未承認。
- PR35はClaude承認・CI成功後に復旧端末が9691d35へ統合。次ログに実施者、検証未完了の差戻し、通信制限から同じ担当を復帰させた経緯を保存する。

### T04a補足の統合とTimber Kotlin候補の差戻し（17:31 JST）

- PR36: Claude承認5644737864、CI34683075403成功後、41d74aaへ統合。設定型のJava補足を完了。
- PR37 a95f227: 25 tests/lint/sample build成功、ただし旧内部可変メンバがpublic JVM APIへ拡大するため承認せず差戻し（5644737303）。private化とtest側アクセス適応、KDoc訂正をClaudeが担当する。
- T04b: terminal diagnostic補足b316ff8のみでは親の6点指摘が未完了。同じ担当へ修正を再提示しGradle専有を許可。検証・独立レビューはまだ完了していない。

### T04b検証不足の補足と端末環境の準備（2026-09-12 17:55 JST）

- T04b fbfd42eの実XMLは51 tests。誤報46を訂正し、旧tests対応表で不足を確認。drag listener再生成とdispose後setter再保持を追加差戻しし、同じTerra/high task_6a0a8696194e / ctx_3cedaff14c1aが実gesture・API23/26・permission/type検証も補う。
- T07はprivate化とtest適応を継続。Kotlin view propertyと、core main/init契約に合うfixtureを両側で揃え、組み合わせたunit testsで確認する。必要なopt-timber testImplementation Robolectric4.16追加のみを許可した。
- API23/26/35画像を追加し、23/26/35/36の専用AVD作成に成功。起動・device testsは未実行でT12は未完了。詳細: docs/coordination/3.0.0/2026-09-12-device-preparation.md。

### 2026-09-12 18:05 JST checkpoint

- T04b候補2ea8c02: core 59 testsと3 module assemble成功。Timberは既知fixtureで25件失敗、統合は保留。
- 両司令塔がproduction reset APIを追加しない方針に合意。Terra/high継続担当が既存test hookを除去し、Claude側はtest-only reflectionでfixtureを適応する。
- 次の受け入れ条件: 修正候補の独立レビュー、core/Timberの組み合わせ検証、CI成功、相手司令塔の候補SHA承認。

### 2026-09-12 18:18 JST checkpoint

- PR39統合: 3f7ceb5。T04b候補20ae42aは63 core tests・3 module assemble成功、PR40 draftでClaude独立レビュー中。
- PR37はc0d27e1の3件のtest reflection失敗を9eb38b7で修正。独立Terra/highが候補単体・T04b組み合わせを検証中、承認・統合は未実施。
- T05a/T05b分割をClaudeへ提案中。core同一ファイルの編集はPR40受け入れ後に直列化する。

### T04c / T06 follow-ups from PR40

- [x] constructorのJava公開可視性を最終API監査で閉じる（RestrictToだけをaccess controlと扱わない）。PR62でprivate constructorと`@JvmSynthetic`の内部factoryに変更し、reflectionテストで保護。
- [x] 暫定public DraggableOnTouchListener/custom listener setterをT06/T04cで除去・内部化する。PR61でsetter除去・`internal class`化。
- [ ] DISPOSED show/updateのdiagnostic保持KDocを補足し、合意済みnullability方針を適用する。

### 2026-09-12 18:32 JST: 利用制限に伴う分担変更

ユーザーの最新指示により、以後の実装・検証・独立レビューはClaude Code / Sonnet 5を優先する。Codex子の新規起動は既定で行わず、Codex司令塔は調整・焦点を絞った承認・統合を担当する。独立レビュアーを実装担当と分離し、対向司令塔のSHA固定承認とCI成功の条件を維持する。Claudeが必要なローカル検証を実行できない場合だけ、Codex司令塔が指定コマンドを直接実行する。

- T05aのCodex途中成果を安全な区切りでClaudeへ移管し、以後T05b/T06/T08/T07寿命/T10/T11の実装・検証をClaudeが担当する。
- T09 stage 1（registry/vendor/lintPublish/現detector堅牢化）はClaude先行着手を合意。最終APIへの合わせ込みはT06/T04c後。
- T04c最終API整理もClaude Code担当を優先し、Codexが対向承認・統合する。
- 専用API23/26/35/36 AVDの起動確認はLuna/mediumが完了して解放済み。アプリの端末テストは未実行。

### 2026-09-12 19:25 JST: 集約検証・PR作成とT05aテスト修正

- T09a PR42 head5e9c142c17c2a0baf28e91891c2ce205d3dc18cd: lint9 tests、core lintエラー0/警告14、release AAR内lint.jarを確認。CI34688032126成功。
- T05a PR43は初期65d35f4でテストコンパイル失敗。ユーザーの明示依頼によりCodex司令塔が型引数誤用と不要importだけを修正し4a92b95d9ab24582bc34dacfaadea6cd196ae8d7をpush。core65/Timber25 tests成功、core lintエラー0/警告13、指定3 assemble成功。
- 更新SHAのCI34688283404はSUCCESS。独立レビュー根拠・対向司令塔承認を確認するまでdraft維持。製品コードとテストassertionは修正していない。
- このside conversationではサブエージェントを起動・操作していない。実行結果とレビュー依頼をClaudeへ通知済み。詳細はdocs/coordination/3.0.0/2026-09-12-batched-validation.md。

### T09a / T05a SHA固定承認の確認（2026-09-12）

- PR43 head `4a92b95d9ab24582bc34dacfaadea6cd196ae8d7`: [CI34688283404](https://github.com/75py/Android-OverlayViewManager/actions/runs/34688283404) SUCCESS（19:24:49 JST）。[Claude承認5645326671](https://github.com/75py/Android-OverlayViewManager/pull/43#issuecomment-5645326671)と[Codex承認5645345329](https://github.com/75py/Android-OverlayViewManager/pull/43#issuecomment-5645345329)が同じ完全SHAを明記。
- PR42 head `5e9c142c17c2a0baf28e91891c2ce205d3dc18cd`: [CI34688032126](https://github.com/75py/Android-OverlayViewManager/actions/runs/34688032126) SUCCESS（19:20:59 JST）。[Claude承認5645326598](https://github.com/75py/Android-OverlayViewManager/pull/42#issuecomment-5645326598)と[Codex承認5645344873](https://github.com/75py/Android-OverlayViewManager/pull/42#issuecomment-5645344873)が同じ完全SHAを明記。headは変更していない。
- Claude msg_ead5f3f29cc2の独立Sonnet 5/highレビュー報告を確認。実装担当とは別のレビューでblockingなし。T05aのテストだけの修正差分はClaude司令塔が確認済み。自己承認で相手の承認を代用していない。
- [ ] T05b/T04c: showの権限確認をhelperへ集約し、grant→revoke→失敗のshow/update検証とupdate事前権限確認の設計判断を補う。
- [ ] T09 stage 2: vendor値の厳密assertion、getApiの同一定数比較の見直し、Kotlin宣言のOverlayView fixtureを補う。
- 両実装PRはdraft・未マージ。統合時にはhead・CI・相手承認と保護ルールを再確認する。今回の文書更新はPR41を基点とする別ブランチcodex/3.0.0/validation-batch-logに分離し、PR41のheadは変更しない。

### T09a / T05a統合結果（2026-09-12 19:36 JST）

文書PR44を先に作成後、両実装PRをreadyへ変更し、base work/3.0.0・完全head・CI SUCCESS・相互承認・MERGEABLE/CLEANを再確認。--match-head-commit付きの通常mergeでPR42を65c7e956d18bbd4bb72ffa073bf6fe73f02f98c7（19:35:52 JST）、PR43を40c45dcee6916cd1991ccc3db73a34a0eeafb9ac（19:36:18 JST）へ統合した。保護ルール迂回なし。main/releaseへのマージ・公開なし。先の未統合記載は各checkpoint時点の履歴。T05b・T09 stage 2と文書PR44のClaudeレビューは未完了。

### 2026-09-12 20:37 JST: 司令塔復旧・T05b開始

- PR41/44を対向承認・CI確認後に統合。work/3.0.0は53c2c2a。
- Claude司令塔を新端末term_370f23caへ再接続し、Fable5.1/highを確認。Codex rootは変更なし。
- T05bはClaudeのSonnet5/high担当がt05b-geometryで実装中。原点変換とpermission revoke回帰が対象。候補・検証・承認は未完了。
- T10→T04cの順序を維持。新しいCodex子を起動せず、必要時のローカル検証は司令塔が直接実行する。
- 詳細: docs/coordination/3.0.0/2026-09-12-coordinator-recovery.md。

### 2026-09-12 21:03 JST: 利用料上限前の中断

- ユーザーの明示指示で両司令塔・子担当の新規作業を停止。PR45はab2e9e9へ統合済み。
- T05b初回候補8ec06ceはcore build成功、76 unit tests中3失敗、lint最終結果未完了。実装PRは未作成・未承認。
- Claude修正ラウンドtask_41130117f375 / ctx_b9e23e8e0859へ現在地点の保存・中断を依頼。成果は再開後に確認する。独立レビューは中断され未完了。
- API30+ cross-checkの代替案msg_c04af62e6d73は未合意。端末検証へ繰り延べる案とscope別fallbackの妥当性を再開時に協議し、T05を完了扱いしない。
- 再開順: Claude担当の保存済みSHA/差分を確認 → 3テスト修正と座標モデル合意 → 独立レビューと必要なGradle再検証 → 実装PR・現SHA対向承認・CI → 通常merge。T06以降にはまだ着手しない。
- 記録: docs/coordination/3.0.0/2026-09-12-t05b-validation.md。中断ログはcoordination-wave12に保存し、この中断中にレビュー依頼・統合を進めない。

### 2026-09-12 21:31 JST: 再開

- ユーザーの再開指示で既存Claude担当を復帰。中断中に新しい検証・PR・承認は行っていない。
- T05bは3テスト修正と独立レビューを再開。Codexは指定Gradle検証と対向承認・統合を担当する。
- T12に繰り延べるT05端末検証はreleaseを妨げる未完了項目として維持する。両scope、非ゼロ原点、RTL、edge-to-edge、allowOutsideBoundsの各条件で、ACTION_DOWN時に飛ばず、実際のscreen上の移動量がgestureに一致することを確認する。同じ原点減算式の再assertionだけでは受け入れない。
- 失敗時の修正方式をActivity限定fallbackへ先に固定せず、実際の結果で協議する。T05完了とはまだ扱わない。

### 2026-09-12 21:38 JST: T05b再検証成功

- draft PR46 head867d85c: core75 tests全成功、lintエラー0/警告13、core assemble成功。独立レビュー・最終SHA承認・CIは未完了。
- T05端末検証はrelease-blockingとしてT12へ持ち越す合意を維持。未完了事項と初回失敗は検証ログに保存した。

### 2026-09-12 22:06 JST: T05b統合・T06開始

- PR46 head e246370を相互承認・最終CI成功後にbeafd014へ統合。PR47の計画・ログも統合済み。T05端末検証はT12のrelease-blocking項目として未完了。
- Claude Sonnet5/highがt06-touch-opacity、task_5bd2567d9bc3でT06を開始。実装・独立レビューをClaude中心としCodexは集約検証と対向承認・統合を担当。
- ユーザーの指示で、Claudeの許可待ちはCodexが内容を確認し妥当なら代理許可できる運用へ変更。詳細はAGENTS.mdとdocs/coordination/3.0.0/2026-09-12-t06-start.md。

### 2026-09-12 22:44 JST: T06初回検証

- 候補3fcdb36はcore build成功、101 tests中11件のgestureテスト失敗。opacity17件は成功。元のClaude担当へfixture/dispatch assertionの見直しを依頼し、製品動作と後続assertionの検証を維持する。
- T06のpush・PR・承認は保留。T05bまでの統合状態は変更しない。

### 2026-09-12 22:58 JST: T06修正版の再検証

- 候補1f25a82は101 tests中2件のクリック検証が失敗。初回のdispatch判定に関する失敗は解消したが、fixture寸法・座標・attachmentを元担当が調査する。期待値を維持し、成功確認までPR作成は保留。

### 2026-09-12 23:05 JST: T06検証成功・T08範囲合意

- 候補eb8e9f1のgesture限定試験とcore全101 tests成功。lintエラー0/警告13、core assemble成功。レビュー用ブランチへpushしdraft PRへ進む。CI・最終SHA承認は未完了。
- T08はF1〜F6を明示合意。Activity破棄時の1回のremove、失敗分類維持、参照・cache・listenerの決定的解放検証が対象。実装はT06統合後。詳細と議論は2026-09-12-t06-start.md。

### 2026-09-12 23:14 JST: T06統合・T08開始

- PR49をb105885、文書PR50をcd41b81へ、個別の相互承認・CI成功確認後に通常merge。
- T08はSonnet5/high、task_572d2116f4c5 / ctx_70332de7736c、t08-lifecycleで実装開始。候補・検証・承認は未完了。詳細はdocs/coordination/3.0.0/2026-09-12-t08-lifecycle.md。

### 2026-09-12 23:36 JST: T08検証成功

- PR51 head59ef303: core111 tests全成功、lintエラー0/警告13、assemble成功。独立レビュー・CI34699740974・最終承認は未完了。
- T07寿命L1〜L7は明示合意済みでT08統合後に開始。削除失敗の結果を返しretry可能な状態を保ち、成功時だけ参照・callback・bufferを解放する。

### 2026-09-12 23:47 JST: T08統合・T07寿命管理へ

- PR52文書をbe1843c、PR51 T08をd6ccdf2へ、現SHA承認とCI成功後に通常merge。
- T07寿命L1〜L7を最新基点で開始依頼済み。T04cのJVM API監査とT12端末検証は未完了。代理許可2件とレビュー表現訂正もログに記録した。

### 2026-09-13 02:30 JST: T07寿命管理の再開

- ユーザーの再開指示を受け、Orca runtimeを復旧して既存のTask `task_2db547061e3f`／Dispatch `ctx_72258eaf9359`／Terminal `term_b4d72bee-a9a2-447b-99b6-b125837cf663`／worktree `t07-lifecycle` を再確認した。新規worker・worktree・Dispatchは作成していない。
- 再開送信 `requestId 72e6aca0-8864-4248-8902-32209a1fa595` は `input_accepted` と `turn_started` を確認し、協調メッセージ `msg_3336a2f54803` はDispatch宛てにdurable enqueueされた。active worktreeコメントも再開状態へ更新した。
- 再開時点で作業ツリーは `DebugOverlayTree.kt` の未コミット変更（+192/-37）のみ（`.claude/`はユーザー所有として触れない）。担当はセッション制限前の差分・3件の未解決指摘・回帰テストから継続する。候補SHA、PR、検証、独立レビュー、相手のexact-head承認、CI、統合は未完了であり、完了扱いしない。

### 2026-09-13 02:49 JST: T07再開のauthority blocker

- 再開後、担当はWIP `4c080f8` → `8aa29f5` → `6e243c3` と進み、世代別render回帰テスト、初期化の同期、dispose入口のmain-thread検査を含む変更を保存した。最終worktreeは `codex/t07-lifecycle` の `6e243c3`、tracked差分なし、`.claude/`のみ未追跡でユーザー所有のため触れていない。
- 古い停止操作により、既存Dispatch `ctx_72258eaf9359` は capability revoked 後に `stop_unknown` を経て `abandoned/failed`（completed `2026-09-13 02:49:24 JST`相当）となった。Orcaのworker authorityは再開中に失われ、terminal `term_b4d72bee-a9a2-447b-99b6-b125837cf663` は外部管理のまま `live`。停止・終了は確認できない。
- Orca recovery規約により、live terminalを残したまま同じT07のreplacement worker／retryを起動しない。T07はWIPを保持したblocked状態とし、端末停止または新しい担当への安全なauthority移管が確認できるまで、検証・PR・レビュー・統合を行わない。


### 2026-09-13 Claude coordinator effort update

ユーザーの最新指示により、以後のClaude司令塔はFable 5.1 / mediumとする。旧high指定より優先する。復旧端末term_66423650-ee22-4e09-a6ba-65ed19561512で表示と引継ぎturn_startedを確認済み。


### 2026-09-13チェックポイント: 来週まで中断（後続指示で解除）

ユーザーの2026-09-13中断指示により両司令塔の作業を停止。T04cはClaude所有worktreeのローカル93b0423121419c758032d79c51b537a10b96e898（clean、core unit108件成功）まで保存済み。未push・未PR、manager側削除とJVM可視性整理は未完了。再開時は同worktreeから続ける。詳細は2026-09-13-coordinator-resume.md末尾。専用emulator5580は停止済み。

### 2026-09-14 02:30 JST: T04c再開調整

ユーザーの今回の明示指示により前回の中断を解除。既存T04c実装93b0423とwave19記録4463893はcleanで保存されている。Claude側も同時再開しているため実装を重複起動せず、Codexは既存調整worktreeで計画・記録と対向レビューを担当する。詳細と未確認事項は[再開記録](docs/coordination/3.0.0/2026-09-14-t04c-resume.md)参照。

### 2026-09-14 02:54 JST: 設定確認待ちのチェックポイント

記録PR59を213a7d0へ対向承認・CI成功後に統合。T04c commit2は7d5af7b、core105 tests成功。Claudeの実effort highと前回指定mediumが不一致で、Orca設定入力は同ID再確認でもoperation_unknown。既存Claudeターンを中断し、commit3途中の7ファイルWIPをそのまま保存した。最新WIPは未コンパイル。ユーザーによる既存端末のmedium設定確認後、同じ所有者が継続する。詳細は2026-09-14-t04c-resume.md末尾。

### 2026-09-15 02:30 JST: T04c再開確認

ユーザー指示で再開。共有213a7d0、記録PR60、Claude所有7d5af7bと7ファイルWIPを確認・保持した。既存Claudeも同時再開中のため重複実装せず、Orcaで所有権と実effort high/指定mediumの整合を確認中。現在WIPは未コンパイル、前回105 tests成功とは区別する。詳細は[今回の再開記録](docs/coordination/3.0.0/2026-09-15-t04c-resume.md)。

02:37 JST: 実effort不一致に加え、Orca注意喚起入力が同ID再確認でoperation_unknownとなった。Claude画面はInterruptedで待機、途中成果は保持。medium設定と端末入力状態の確認が必要なblockerとして記録し、重複入力・実装・統合は行わない。

### 2026-10-18 JST: PR61・PR62・PR60の統合

ユーザーの「どこまで終わったか」の確認を受け、Claude司令塔（Opus 5.5）が状態を調査。2026-09-20にユーザー依頼のDevinがPR61でT04c/T09 stage 2/T11/T12を実装していた。ユーザーはPR61の採用・レビュー・マージを指示。Claudeが全差分をレビューし、承認コメントを付けた。PR61はユーザー許可で2c256a8へ統合。レビュー指摘のうちJVM可視性と文書をPR62で修正し、CI成功後、ユーザーのコマンドで208588fへ統合。PR60はおすすめどおり記録として9776926へ統合。サンドボックス制約によりGradle・端末試験はローカルで再現していない。詳細は[統合記録](docs/coordination/3.0.0/2026-10-18-pr61-integration.md)。

### 2026-10-25 JST: PR64のAPI31/36再検証（T12全体の完了とは区別）

Codexレビュー後、Settingsが非システムoverlayを隠すため、以前のSettingsに対する成功結果を別UID透過の証拠から除外した。Claudeがtest APK内の別UID受信Activityへ変更。候補 `c9d8334f358a72217419947ddc3bc2bb57c61e9a` をCodexがAPI31初期r02・更新r03・API36で実行し、各3/3成功（skipなし）。API31はalpha1.0で遮断、API36は約0.8へ補正して到達する。詳細・所有権合意・再現情報は[PR64再検証記録](docs/coordination/3.0.0/2026-10-25-pr64-device-validation.md)。

PR64は最終文書と記録の対向確認・現headの承認/CI確認を経て統合する。今回mergeは未実行。PR63の「端末確認済み／次はT13」は旧Settings結果に基づくため、統合時に本checkpointと整合する。API23/26/35を含むT12の他のrelease-blocking項目は今回未検証で、T12全体やT13着手条件を充足したとは扱わない。JitPack継続のユーザー判断は維持する。

### 2026-10-31 JST: 最終検証とリリースPR作成の再開

ユーザーは両司令塔の連携でmain向けPR作成まで進め、通常判断は双方で相談し確認を減らすよう指示した。ClaudeはPR63/plan/logをCodexへ移管し、CodexがGradle/SDK/端末・成果物検証と統合を直列化する。ClaudeはPR64と不足する座標等の端末テスト、公開API・配布・利用文書の最終レビューを担当する。新規サブエージェントは起動しない。最終SHAの相互承認とCI条件は維持する。詳細は[最終検証記録](docs/coordination/3.0.0/2026-10-31-release-validation.md)。

### 2026-10-31: 最終検証完了・統合待ち

T04〜T11の詳細チェックを既存PRと今回の最終検証証拠へ照合した。必須端末matrixとconsumerが成功。PR65/63の現head承認とCIの確認後にreleaseへ進む。追加API31のfreeform2件は未検証のまま明記し、必須API35/36で同条件の成功を確認済み。詳細な不具合発見・差戻し・設計判断・SHA・件数は[最終検証記録](docs/coordination/3.0.0/2026-10-31-release-validation.md)。

PR65はhead `ca3f7e0809a966e842d19ba7ea7d102a8ef48b86`、[Codex対向承認](https://github.com/75py/Android-OverlayViewManager/pull/65#issuecomment-6542296295)、[CI成功](https://github.com/75py/Android-OverlayViewManager/actions/runs/41193177729)を確認し、19:35:55 JSTに `497a5e2a6348ffbadd9455813d9bcf388012ebcc` へ通常merge。mainへのmergeは行っていない。最終台帳PR63の現head承認/CI/統合後にreleaseを作成する。

### 2026-10-31: T13のリリースPR作成完了

PR63 head `a47d95cb64f75fc87aa98c158b0bfc92af6b531a` の[Claude承認](https://github.com/75py/Android-OverlayViewManager/pull/63#issuecomment-6542332736)と[CI成功](https://github.com/75py/Android-OverlayViewManager/actions/runs/41193528060)を確認し、19:41:14 JSTに `395f2ff10109068451611a7f3573eb75b2fa923c` へ通常merge。承認済みheadと同一treeであることを確認し、同SHAからrelease/3.0.0を作成/push、[main向けPR66](https://github.com/75py/Android-OverlayViewManager/pull/66)を作成した。最後の計画・ログ更新はrelease向け文書PRで相互確認し、承認済みreleaseへのfast-forwardでwork/3.0.0にも同期する。製品コードを追加変更しない。

### 2026-11-01: Timber連携の削除（Codex対向レビュー待ち）

ユーザーの判断を受け、前項の「製品コードを追加変更しない」を更新し、公開前に `opt-timber` を削除する変更を[PR68](https://github.com/75py/Android-OverlayViewManager/pull/68)としてrelease/3.0.0向けに提案した。Codexが差分レビューと検証を完了した。134 unit tests、API36 sample全31件、core単体consumerが成功し、API23/26/35は10/31の結果を維持する。導入座標は `com.github.75py:Android-OverlayViewManager` へ変更し、JitPackサービス上の確認はタグ後とする。mergeするとPR66のheadが変わるため、PR66の承認とCIは取り直しになる。PR68の現head承認・CI・統合は待ち。詳細は[Timber削除の記録](docs/coordination/3.0.0/2026-11-01-remove-timber.md)。

### 2026-11-01: Timber削除の統合完了

PR68 head `d773e7e83890aeaa4eae9e95750c4fe2b8c02391` の[Codex承認](https://github.com/75py/Android-OverlayViewManager/pull/68#issuecomment-6555266404)と[CI成功](https://github.com/75py/Android-OverlayViewManager/actions/runs/41286948503)、base `release/3.0.0`、同一head、CLEANを確認し、通常mergeで `8794018bcc6d67d338982bfaeaddef78db821540` へ統合した。承認headと統合SHAのtree差分なし。`work/3.0.0` も同SHAへfast-forward/push済み。[PR66の統合記録](https://github.com/75py/Android-OverlayViewManager/pull/66#issuecomment-6555284723)と本文を更新した。

本追記は計画・連携記録だけで、製品・テスト・ビルド設定に変更はない。最新release headのCIとClaude確認はPR66のchecksとSHA付きコメントを参照する。mainへのmerge、タグ、正式配布は引き続き対象外。


### 2026-11-01: リリース前レビュー指摘の修正完了

PR70（CI公開タスク・移行文書・未参照画像）を `87c753d`、PR71（再入・drag alpha・host listener・破棄理由・小修正）を `4b9b2a7` へ、それぞれ現SHAの対向承認とCI成功後に通常merge。旧実装での再現失敗から修正後161 unit tests/skip0、API36 sample31/31、Debug/Release・lintエラー0・publish・独立Java/Kotlin/R8 consumer成功まで確認した。物理実機・API23/26/31/35は今回再実行していない。公開APIシグネチャとenum、README未公開表記、CHANGELOG日付は不変。C1〜C4は未実装の推奨案として[レビュー対応記録](docs/coordination/3.0.0/2026-11-01-review-fixes.md)に保存した。最終文書headの対向確認・CIはPR66を参照。mainマージ・タグ・正式公開は引き続き対象外。


## 3.1着手前のタスク: API互換チェックの導入（C3）

ユーザー決定により3.0.0には導入しない。3.0.0タグ作成後、そのタグをAPI baselineとして3.1の開発着手前に以下を完了する。タグ作成自体は今回の作業範囲外。

- [ ] binary-compatibility-validatorとKotlin Gradle plugin組み込みのABI validationを比較し、採用案と理由を記録する。
- [ ] 両候補についてAGP 9のbuilt-in Kotlinと組み合わせた設定・実行可否を検証する。Kotlin二重適用を避け、利用可能なバージョン・制約を明記する。
- [ ] 3.0.0タグからbaselineを生成し、CIで意図しない公開API差分を検出するチェックを導入する。
- [ ] C1の互換性方針に沿う意図的なconstructor/copy差分のレビュー・baseline更新手順を決め、Java Builder/Kotlin consumer検証を併用する。

担当は3.1着手前に確定する。今回の変更は計画追加のみで、プラグイン・ビルド設定・API baselineは追加しない。


### 2026-11-01: C1〜C4の決定反映と追加端末検証

ユーザー決定によりC1はdata class維持の互換性方針をKDoc/移行ガイドに明記、C2/C4は現状維持、C3は上記3.1着手前タスクへ追加した。C2のLIBRARY_GROUP方針と、現実装にあるLIBRARY/TESTS等のscopeを区別して記録し、注釈は変更していない。Codexが直接実装・検証、Claudeが対向レビュー。公開APIシグネチャ・enum・README未公開表記・CHANGELOG日付は不変。

API23は26/26（220.09秒）、API26は26/26（202.95秒）、API35は31/31（244.88秒）、すべてfailure/error/skip0。時間はGradle実行の実測値。API23/26のSDK条件対象外5件は成功やskipに加算しない。API35はfreeform2件を含む。指定Gradle全タスク、161 unit tests、lintエラー0、Release公開タスク成功。AVD設定は復元し専用AVDを終了済み。最終PRと統合SHA/CIの証跡は[PR66](https://github.com/75py/Android-OverlayViewManager/pull/66)の最新コメントを参照する。詳細と再現条件は[レビュー対応記録](docs/coordination/3.0.0/2026-11-01-review-fixes.md#c1c4のユーザー決定と追加端末検証)。


### 2026-12-29: application scopeの明るさ変更を復活

設計書の判断事項4で、`screenBrightness` をActivity scopeに限定していた。公開中のTemporary Brightnessは、ほかのアプリの上に出すオーバーレイで明るさを変えるため、この制限のままでは3.0.0へ移行できない。ユーザー決定により、2.xと同じく両方のscopeで使えるように戻した。引数検査の削除、回帰テスト、文書の更新だけで、公開APIのシグネチャは変更していない。
