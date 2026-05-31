# 020 サマリー詳細画面を作る

## 目的

サマリー一覧から1つのSummaryを選択し、本文とAIコメントを詳しく読める画面を作る。

## 背景

019でサマリー一覧画面を追加した。MVPではNavigationライブラリを増やさず、一覧画面内の状態切り替えで詳細表示に遷移できるようにする。

## 関連ドキュメント

- `docs/ui-guidelines.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- Summary一覧項目の選択状態をViewModelに追加する
- Summary詳細表示をComposeで実装する
- 詳細画面から一覧へ戻れるようにする
- Android unit testを実行する

## 対象外

- SummaryMetric表示
- 編集、削除、再生成
- Navigationライブラリ導入
- 週次・月次サマリー詳細

## 実装タスク

- [x] Summary一覧ViewModelに選択状態を追加する
- [x] Summary詳細表示を追加する
- [x] 一覧項目タップで詳細へ切り替える
- [x] 詳細から一覧へ戻れるようにする
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] サマリー一覧の項目を選択すると詳細表示に切り替わる
- [x] 詳細表示で対象日、本文、AIコメントを確認できる
- [x] AIコメントがない場合も本文を確認できる
- [x] 詳細表示から一覧へ戻れる
- [x] このイシューでは編集、削除、再生成を行わない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: サマリー一覧、サマリー詳細表示
- Android: SummaryListViewModel
- Backend: なし
- DB: なし
- AI: なし
- Docs: イシューとロードマップ

## 未決事項

- SummaryMetric表示は後続イシューで扱う。
