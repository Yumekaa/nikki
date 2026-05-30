# 011 日付別履歴画面を作る

## 目的

保存済みの生ログを `logDate` ごとに一覧し、過去日の内容を見返せるようにする。

## 背景

Nikki は今日のチャット入力を中心にするが、入力した内容は人生ログとして後から日付単位で見返せる必要がある。日付は端末の暦日ではなく、朝4時区切りの `logDate` を使う。

## 関連ドキュメント

- `docs/ui-guidelines.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- 日付別履歴画面を作る
- 保存済みMessageを `logDate` ごとにまとめて表示する
- 履歴画面で日付、曜日、短いプレビュー、件数を表示する
- 日付を選択すると、その日のMessage本文を同じ画面内で見られるようにする
- 今日の画面と履歴画面を切り替える最小限のナビゲーションを追加する

## 対象外

- サマリー表示
- タグ表示
- 履歴詳細専用画面
- AI応答生成
- Backend連携

## 実装タスク

- [x] 履歴取得用のRepository/DAOメソッドを追加する
- [x] 履歴画面用のUiState/ViewModelを追加する
- [x] 日付別履歴画面をComposeで実装する
- [x] 今日/履歴を切り替えるNavigation Barを追加する
- [x] Repositoryの履歴取得テストを追加する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] Roomに保存済みのMessageが `logDate` 降順で履歴一覧に表示される
- [x] 同じ `logDate` のMessageが1つの日付項目にまとまる
- [x] 履歴項目に日付、曜日、プレビュー、件数が表示される
- [x] 履歴項目を選択すると、その日のMessage本文を時系列で確認できる
- [x] Messageがない場合、履歴画面に短い空状態が表示される
- [x] 今日のチャット画面へ戻れる

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功
- エミュレータで今日の画面からMessageを保存し、履歴画面に表示されることを確認する
  - 未実施: Codex側では画面操作確認までは行っていない

## 影響範囲

- UI: 日付別履歴画面、今日/履歴ナビゲーション
- Android: Repository、DAO、ViewModel
- Backend: なし
- DB: スキーマ変更なし
- AI: なし
- Docs: イシューとロードマップ

## 未決事項

- タグやサマリーの有無の表示は、該当機能の実装時に追加する。
