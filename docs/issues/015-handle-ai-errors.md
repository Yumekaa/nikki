# 015 AI応答失敗時もユーザの生ログを失わないようにする

## 目的

AI応答APIの失敗時に、保存済みのユーザ発言を消さず、画面上で短く失敗状態を伝えられるようにする。

## 背景

このアプリでは生ログ保存を最優先する。AI応答は後続処理であり、失敗してもユーザが入力したログはRoomに残る必要がある。

## 関連ドキュメント

- `docs/ui-guidelines.md`
- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- AI応答失敗時にViewModelのUI状態へエラーを反映する
- ユーザ向けに短いエラー文を表示する
- 次の送信時や成功時にエラー表示をクリアする
- ユーザ発言のRoom保存はAI応答失敗の影響を受けないようにする

## 対象外

- リトライボタン
- エラー種別ごとの詳細分岐
- オフライン判定
- Backend側のエラー分類追加

## 実装タスク

- [x] TodayChatUiStateにAI応答エラー状態を追加する
- [x] AI応答失敗時にユーザ向けエラーメッセージを設定する
- [x] 今日のチャット画面にエラー表示を追加する
- [x] 成功時と次回送信時にエラー表示をクリアする
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] AI応答失敗時、保存済みユーザ発言はRoomに残る
- [x] AI応答失敗時、技術詳細ではない短いエラーが表示される
- [x] 次回送信時、古いエラー表示がクリアされる
- [x] AI応答成功時、エラー表示がクリアされる
- [x] 返信不要トグルONの場合、AI応答エラー表示は出ない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: 今日のチャット画面の入力欄上部にエラー表示を追加
- Android: TodayChatUiState、TodayChatViewModel
- Backend: なし
- DB: なし
- AI: 失敗時のUI状態のみ
- Docs: イシューとロードマップ

## 未決事項

- リトライ操作は後続イシューで検討する。
