# 023 SummaryMetricを表示する

## 目的

サマリー詳細画面で、Summaryに紐づくSummaryMetricを確認できるようにする。

## 背景

SummaryMetricは、タグ出現回数、人物、感情傾向、印象に残った出来事など、サマリーを見返すときの補助情報である。Room schemaとDebug表示用データには既にSummaryMetricがあるため、Domain/Data/Presentation/UIの流れをつなぎ、詳細画面で表示できるようにする。

## 関連ドキュメント

- `docs/domain.md`
- `docs/architecture.md`
- `docs/ui-guidelines.md`
- `docs/testing.md`
- `docs/issues/README.md`
- `docs/issues/020-create-summary-detail-screen.md`

## 対象範囲

- SummaryMetricのDomain ModelとRepository境界を追加する
- RoomのSummaryMetric DAOからDomain Modelへ変換して取得できるようにする
- Summary詳細画面でMetricを種類ごとに表示する
- 表示確認用Debugデータの既存Metricを表示できるようにする
- Unit Testを追加する

## 対象外

- SummaryMetricのAI生成
- SummaryMetricの編集、削除、再生成
- Backendの `POST /ai/summaries` 実装
- Metric集計ロジックの実装
- サマリー種別切り替えUI

## 実装タスク

- [x] SummaryMetric Domain Modelを追加する
- [x] SummaryMetric Repositoryを追加する
- [x] Room SummaryMetric Repositoryを追加する
- [x] Summary詳細ViewModel状態にMetric表示モデルを追加する
- [x] Summary詳細画面にMetric表示を追加する
- [x] Unit Testを追加する
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] Summary詳細画面でSummaryMetricを確認できる
- [x] Metricは `tag_count`、`person_count`、`emotion_count`、`episode_score` の種類ごとに分かるラベルで表示される
- [x] MetricがないSummaryでも詳細画面が表示できる
- [x] SummaryMetricの保存形式をUIに直接露出しない
- [x] このイシューではMetric生成・編集・削除を行わない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon clean :app:testDebugUnitTest --tests app.lifelog.nikki.data.repository.RoomSummaryMetricRepositoryTest`
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: サマリー詳細表示
- Android: Domain Model、Repository、Presentation、Data、Unit Test
- Backend: なし
- DB: スキーマ変更なし
- AI: なし
- Docs: イシュー、ロードマップ

## 未決事項

- Metricの生成元がAIになった後、表示順や見せ方を再調整する。
