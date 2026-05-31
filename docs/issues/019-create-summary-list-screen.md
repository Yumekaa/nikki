# 019 サマリー一覧画面を作る

## 目的

Roomに保存済みのSummaryを一覧表示し、日次サマリーを後から見返せる入口を作る。

## 背景

018で日次SummaryをRoomに保存できるようになった。MVPではまず保存済みの日次Summaryを一覧できる画面を作り、詳細画面やメトリクス表示は後続イシューで扱う。

## 関連ドキュメント

- `docs/ui-guidelines.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- Summary一覧用のDAO/Repository観測メソッドを追加する
- Summary一覧用のUiState/ViewModelを追加する
- Summary一覧画面をComposeで実装する
- 下部Navigation Barに「サマリー」を追加する
- Android unit testを実行する

## 対象外

- サマリー詳細画面
- SummaryMetric表示
- サマリー生成の自動起動
- 週次・月次サマリー表示

## 実装タスク

- [x] Summary一覧観測メソッドを追加する
- [x] Summary一覧ViewModelを追加する
- [x] Summary一覧画面を追加する
- [x] 今日/履歴/サマリーを切り替えるNavigation Barへ更新する
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] 保存済みの日次Summaryが生成日または対象日降順で一覧表示される
- [x] 一覧項目に対象日、本文プレビュー、AIコメントが表示される
- [x] Summaryがない場合、短い空状態が表示される
- [x] 今日のチャット画面、履歴画面へ戻れる
- [x] このイシューでは詳細画面へ遷移しない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: サマリー一覧画面、下部Navigation Bar
- Android: Summary DAO、Repository、ViewModel
- Backend: なし
- DB: スキーマ変更なし
- AI: なし
- Docs: イシューとロードマップ

## 未決事項

- 週次・月次サマリーを同じ一覧に混ぜるか、タブで分けるかは後続イシューで決める。
