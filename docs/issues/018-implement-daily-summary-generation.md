# 018 日次サマリー生成を実装する

## 目的

朝4時以降に前日分のMessageから日次Summaryを生成し、Roomに保存できるようにする。

## 背景

日次サマリーは、一定期間の生ログを後から振り返るための解釈・エンタメ層データである。外部AI providerの本実装前でも、Android側に「生成対象判定」「重複生成防止」「Summary保存」の土台を作っておく。

## 関連ドキュメント

- `docs/domain.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- SummaryのDomain Modelを追加する
- Summary保存用Repositoryを追加する
- 朝4時以降に前日分を生成対象にする判定を追加する
- 前日分のMessageがあり、未生成の場合だけ日次Summaryを保存する
- 外部AI provider未接続のため、MVP用のローカル生成本文を保存する
- Unit Testを追加する

## 対象外

- 外部AI APIの呼び出し
- Backendの `POST /ai/summaries` 実装
- サマリー一覧・詳細UI
- サマリー画面やアプリ起動時からの生成トリガー
- SummaryMetric生成
- 週次・月次サマリー

## 実装タスク

- [x] SummaryのDomain Modelを追加する
- [x] SummaryRepositoryとRoom実装を追加する
- [x] 日次サマリー生成ユースケースを追加する
- [x] 朝4時以降の前日対象判定を実装する
- [x] 重複生成を防止する
- [x] Unit Testを追加する
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] `2026-04-27 03:59 Asia/Tokyo` では前日分の日次Summaryを生成しない
- [x] `2026-04-27 04:00 Asia/Tokyo` では `2026-04-26` を日次Summary生成対象にする
- [x] 対象日のMessageがない場合はSummaryを生成しない
- [x] 対象日のSummaryが既にある場合は重複生成しない
- [x] 生成したSummaryがRoomに保存される
- [x] 生ログMessage本文は変更されない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: なし
- Android: Domain Model、Repository、UseCase、Room DAO、Unit Test
- Backend: なし
- DB: スキーマ変更なし
- AI: 外部AI呼び出しはまだなし
- Docs: イシューとロードマップ

## 未決事項

- 外部AI provider接続後、ローカル生成本文をAI生成結果に差し替える。
- 通常利用中に日次サマリーを生成するUI/トリガーは `030-generate-daily-summaries-from-summary-screen.md` で扱う。
