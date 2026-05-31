# 022 月次サマリー生成を実装する

## 目的

対象月が終了した後に、その月のMessageから月次Summaryを生成し、Roomに保存できるようにする。

## 背景

月次サマリーは、日々の生ログを月単位で見返すための解釈・エンタメ層データである。外部AI providerの本実装前でも、Android側に「対象期間判定」「重複生成防止」「Summary保存」の土台を作っておく。

MVPでは月の範囲をカレンダー月の1日始まり・月末終わりとし、対象月の最終logDateが閉じた後、つまり翌月1日4:00以降に生成対象にする。

## 関連ドキュメント

- `docs/domain.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/issues/README.md`
- `docs/issues/021-implement-weekly-summary-generation.md`

## 対象範囲

- 月次サマリー生成ユースケースを追加する
- カレンダー月単位の対象期間判定を実装する
- 対象月のMessageがあり、未生成の場合だけ月次Summaryを保存する
- 外部AI provider未接続のため、MVP用のローカル生成本文を保存する
- Unit Testを追加する

## 対象外

- 外部AI APIの呼び出し
- Backendの `POST /ai/summaries` 実装
- サマリー一覧・詳細UIの変更
- SummaryMetric生成
- 自動実行トリガーの追加

## 実装タスク

- [x] 月次サマリー生成ユースケースを追加する
- [x] 月次サマリー対象期間判定を実装する
- [x] 重複生成を防止する
- [x] 対象月のMessageを取得しSummaryを保存する
- [x] Unit Testを追加する
- [x] 関連ドキュメントを更新する
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] 月はカレンダー月の1日始まり・月末終わりとして扱う
- [x] `2026-06-01 03:59 Asia/Tokyo` では `2026-05-01` から `2026-05-31` の月次Summaryを生成しない
- [x] `2026-06-01 04:00 Asia/Tokyo` では `2026-05-01` から `2026-05-31` を月次Summary生成対象にする
- [x] 対象月のMessageがない場合はSummaryを生成しない
- [x] 対象月のSummaryが既にある場合は重複生成しない
- [x] 生成したSummaryが `summaryType = monthly` としてRoomに保存される
- [x] 生ログMessage本文は変更されない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: なし
- Android: Domain UseCase、Unit Test
- Backend: なし
- DB: スキーマ変更なし
- AI: 外部AI呼び出しはまだなし
- Docs: イシュー、ロードマップ、設計ドキュメント

## 未決事項

- 外部AI provider接続後、ローカル生成本文をAI生成結果に差し替える。
