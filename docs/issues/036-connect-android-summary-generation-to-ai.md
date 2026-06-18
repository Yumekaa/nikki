# 036 Androidのサマリー生成をAIへ差し替える

## 目的

Androidのローカル仮サマリー生成をやめ、Backendの `POST /ai/summaries` を呼び出してAI生成された日次・週次・月次サマリーを保存・表示する。

## 背景

現在のローカルサマリー生成は、対象期間のMessageを列挙する土台実装であり、ユーザーが期待する「AIからの視点」「外部からの言及」「意外性」「読み返して面白い編集版」にはなっていない。

AIサマリー生成APIとサマリー用DB拡張が入った後、Android側の生成導線をAI生成へ差し替える。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/domain.md`
- `docs/ui-guidelines.md`
- `docs/testing.md`
- `docs/spec/life_log_app_spec.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/spec/summary_generation_format.md`
- `docs/issues/030-generate-daily-summaries-from-summary-screen.md`
- `docs/issues/031-generate-missing-tags-before-summary.md`
- `docs/issues/034-extend-summary-db-for-ai-sections.md`
- `docs/issues/035-implement-ai-summary-generation-api.md`

## 対象範囲

- AndroidにRemoteSummaryGenerationRepositoryを追加する
- 日次・週次・月次サマリー生成UseCaseをAI API対応に差し替える
- 生成対象期間、生成対象件数、最低ログ日数を明文化して実装する
- 対象期間のMessage、タグ、既存サマリーをAPIへ渡す
- サマリー生成前に必要なタグ生成を実行する
- AI生成に失敗した場合はSummaryを保存しない
- 生成中、成功、対象なし、失敗を画面に表示する
- ローカル仮サマリーがユーザー操作から生成されないようにする
- Android unit testを追加・更新する
- 関連ドキュメントを更新する

## 対象外

- Backend `POST /ai/summaries` の実装
- Room schema拡張
- サマリー詳細UIの完成形デザイン
- WorkManagerによるバックグラウンド自動生成
- デプロイ実行

## 生成対象ルール

- 日次サマリー
  - 直近5日以内の完了済み `logDate` を対象にする
  - 現在進行中の `logDate` は対象外にする
  - 対象日にMessageが1件以上あれば生成対象にする
- 週次サマリー
  - 完了済みの直近4週までを対象にする
  - 月曜始まり・日曜終わりとする
  - 対象週にMessageがある `logDate` が1日以上あれば生成対象にする
- 月次サマリー
  - 完了済みの直近3か月までを対象にする
  - カレンダー月の1日始まり・月末終わりとする
  - 対象月にMessageがある `logDate` が1日以上あれば生成対象にする
- 共通
  - 既存サマリーがある期間は重複生成しない
  - 週次/月次は、対象期間内の日次サマリーがなくても生成可。ただし存在すれば材料にする
  - タグ未生成の日が対象に含まれる場合、まずタグ生成を試す
  - タグ生成に失敗したら、その回のサマリー生成は止める

## 実装タスク

- [x] RemoteSummaryGenerationRepositoryを追加する
- [x] Summary generation API DTOとAndroid Domain Modelの変換を実装する
- [x] 日次サマリー生成UseCaseをAI API対応にする
- [x] 週次サマリー生成UseCaseをAI API対応にする
- [x] 月次サマリー生成UseCaseをAI API対応にする
- [x] 対象期間のMessage、タグ、過去サマリーをAPIへ渡す
- [x] AI生成結果をSummary、SummarySection、SummaryMetricなどへ保存する
- [x] 生成状態をUIへ表示する
- [x] ローカル仮生成がユーザー操作から呼ばれないことを確認する
- [x] Android compile / unit testで確認する
- [x] 関連ドキュメントを更新する

## 受け入れ条件

- [x] 日次サマリー生成でBackendの `POST /ai/summaries` が呼ばれる
- [x] 週次サマリー生成でBackendの `POST /ai/summaries` が呼ばれる
- [x] 月次サマリー生成でBackendの `POST /ai/summaries` が呼ばれる
- [x] ローカル仮サマリーがユーザー操作から生成されない
- [x] AI生成に失敗した場合はSummaryを保存しない
- [x] 生成対象なし、生成中、成功、失敗が画面で分かる
- [x] AI生成されたセクションがDBに保存される
- [x] サマリー詳細画面でAI生成結果を確認できる
- [x] Android unit testが成功する
- [ ] ユーザが実機で日次・週次・月次サマリー生成結果を確認し、承認する

## 確認方法

1. Android unit testを実行する
2. Backendデプロイ後、実機で日次サマリーを生成する
3. 実機で週次サマリーを生成する
4. 実機で月次サマリーを生成する
5. サマリー詳細画面でAI生成セクションを確認する
6. ユーザが生成内容を確認し、承認する

## 影響範囲

- UI: サマリー一覧、サマリー詳細
- Android: Summary UseCase / Repository / Room保存 / Presentation
- Backend: 既存 `POST /ai/summaries` を利用
- DB: Summary、SummarySection、SummaryMetricなど
- AI: サマリー生成API呼び出し
- Docs: API契約、Domain、UIガイド、技術設計、サマリー生成フォーマット

## 未決事項

- 週次/月次生成時に、対象期間内の未生成日次サマリーを先に生成するかどうか。初期方針では、日次サマリーがなくても週次/月次は生成可とする。
