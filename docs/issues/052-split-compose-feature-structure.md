# 052 Compose画面をRoute・Screen・機能部品へ分割する

## 目的

大きくなったCompose画面を変更理由ごとに分割し、RPG UI部品への置き換えとPreview・UIテストを行いやすくする。

## 背景

現行ScreenはViewModel接続とStateless Contentの分離ができている。一方、一覧、詳細、状態表示、メニュー、Previewが単一ファイルへ集まり、同じ会話メッセージ表示が今日画面と履歴詳細で重複している。

見た目の共通部品はRPGデザインシステムで作るため、本イシューでは画面構造と意味上の共通挙動だけを整理する。

## 関連ドキュメント

- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/ui-guidelines.md`
- `docs/worklog/2026-06-27-android-ui-structure-audit.md`

## 対象範囲

- 各機能をRoute、Stateless Screen、一覧、詳細、機能内componentsへ分ける
- 今日と履歴で重複するメッセージ表示を統一する
- AI応答のMarkdown表示ルールを今日と履歴で揃える
- 日付Formatterなど表示変換を単一箇所へ寄せる
- RouteのStateFlow購読をLifecycle-awareにする
- Previewデータを画面実装から分離する
- 自動スクロールを実在する最終itemへ安全に行う
- 現在の見た目と操作を維持する

## 対象外

- RPGデザインの適用
- デザイントークンとRPG UIプリミティブの実装
- ViewModelのドメイン処理移動
- Backend、API、Room schemaの変更
- デプロイ

## 実装タスク

- [x] Today ChatをRoute、Screen、Message List、Inputへ分割する
- [x] HistoryをRoute、List、Detail、Tag Operationへ分割する
- [x] SummaryをRoute、List、Detail、Generation Operationへ分割する
- [x] SettingsをRoute、Screen、Prompt Editorへ分割する
- [x] 会話メッセージ表示を意味のある共通部品へ寄せる
- [x] 履歴のAI応答をMarkdown表示にする
- [x] 日付Formatterを共通化する
- [x] `collectAsStateWithLifecycle()`へ統一する
- [x] 自動スクロールのindex計算を修正する
- [x] Previewデータを整理する
- [x] Android unit testとlintを実行する
- [x] 関連Docsを更新する

## 受け入れ条件

- [x] RouteはViewModel接続とイベント転送だけを担当する
- [x] Stateless ScreenをViewModelなしでPreview・テストできる
- [x] 一覧と詳細が別の大きな表示単位として分かれている
- [x] 今日と履歴でAI応答のMarkdown表示が一致する
- [x] 日付表示ルールが重複定義されていない
- [x] 自動スクロールが存在しないindexを指定しない
- [ ] 現行の見た目と操作が変わっていない
- [x] Android unit testとlintが成功する
- [ ] ユーザが主要画面の挙動を確認する

## 確認方法

1. Android unit testとlintを実行する
2. 各Stateless ScreenをPreviewで表示する
3. 今日画面でメッセージ追加とAI待機時の自動スクロールを確認する
4. 履歴詳細でAI Markdownが正しく表示されることを確認する
5. 一覧・詳細・設定編集の現行操作を実機確認する

## 影響範囲

- UI: 全画面のファイル構成と共通メッセージ表示
- Android: UI、Lifecycle Compose依存
- Backend: なし
- DB: なし
- AI: なし
- Docs: Architecture、UI Guidelines

## 未決事項

- 実機で主要画面の見た目と操作が変わっていないことを確認する

## 実装結果

- 各画面にRouteを追加し、Lifecycle-awareな状態購読とイベント転送を集約した
- Stateless Screenから入力、詳細、生成操作などの大きな表示単位を分離した
- 今日画面と履歴詳細の会話表示を`NikkiMessageBubble`へ統一した
- 日付表示を`ui/format`、固定Previewデータを`ui/preview`へ集約した
- 今日画面の自動スクロール先を、Loading表示を含む実在itemの最終indexへ修正した
- `:app:testDebugUnitTest`と`:app:lintDebug`が成功した
