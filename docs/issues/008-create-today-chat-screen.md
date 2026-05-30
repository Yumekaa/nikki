# 008 今日のチャット画面を作る

## 目的

アプリ起動時に表示する、今日の人生ログ入力用チャット画面のUI土台を作る。

## 背景

このアプリは、AIとの会話をそのまま人生ログにする体験を中心にする。Room保存やAI応答連携の前に、日付表示、チャット履歴、入力欄、送信アクションを配置した画面を作り、以降の保存処理や返信不要トグルを接続できる状態にする。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/ui-guidelines.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`

## 対象範囲

- 今日のチャット画面Composableを作成する
- 日付表示を配置する
- チャット履歴の表示領域を作成する
- ユーザ発言とAI応答の吹き出しを視覚的に区別する
- 空状態を表示する
- 入力欄と送信ボタンを画面下部に配置する
- `MainActivity` から今日のチャット画面を表示する

## 対象外

- ViewModel実装
- Room保存処理
- Repository接続
- AI応答API呼び出し
- 返信不要トグル
- 履歴画面やナビゲーション
- リモートGit操作・履歴改変

## 実装タスク

- [x] `TodayChatScreen` Composableを作成する
- [x] 画面用の表示モデルを作成する
- [x] 日付ヘッダーを作成する
- [x] チャット吹き出しを作成する
- [x] 空状態を作成する
- [x] 入力欄と送信ボタンを作成する
- [x] `MainActivity` のプレースホルダーを今日のチャット画面へ差し替える
- [x] Previewを追加する
- [x] 必要な確認を実行する

## 受け入れ条件

- [x] アプリ起動時に今日のチャット画面Composableが表示される
- [x] 日付表示がある
- [x] チャット履歴領域がある
- [x] ユーザ発言とAI応答の吹き出しが区別される
- [x] メッセージがない場合の空状態がある
- [x] 入力欄が画面下部にある
- [x] 送信ボタンが入力欄の横にある
- [x] このイシューではRoom保存、AI応答API、返信不要トグルが実装されていない

## 確認方法

- Android Unit Testまたはビルド相当のGradleタスクが成功すること
- Preview可能なComposableがあること

## 影響範囲

- UI: 今日のチャット画面
- Android: Compose UI、MainActivity
- Backend: なし
- DB: なし
- AI: なし
- Docs: `docs/issues/README.md`

## 未決事項

なし

## 確認状況

- `TodayChatScreen` の空状態PreviewとメッセージありPreviewを追加済み
- Codex環境で `:app:testDebugUnitTest` の成功を確認済み
- 実行コマンド: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
