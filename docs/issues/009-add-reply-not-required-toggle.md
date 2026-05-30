# 009 返信不要トグルを追加する

## 目的

今日のチャット画面の入力欄に、AI応答を不要にするためのトグルを追加する。

## 背景

ユーザは、ただ記録したいだけの発言と、AIから返事がほしい発言を分けたい。MVPでは、返信不要トグルONで送信したMessageに `replyRequested = false` を保存する方針である。このイシューでは保存処理の前段として、UI上でトグル状態を切り替えられるようにする。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/ui-guidelines.md`
- `docs/domain.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`

## 対象範囲

- 今日のチャット画面の入力エリアに返信不要トグルを追加する
- トグル状態を画面内状態として保持する
- トグルON/OFFが視覚的に分かるようにする
- Previewでトグルを含む入力エリアを確認できるようにする

## 対象外

- Room保存処理
- `replyRequested` の永続化
- AI応答API呼び出し制御
- ViewModel実装
- リモートGit操作・履歴改変

## 実装タスク

- [x] 入力エリアに返信不要トグルを追加する
- [x] トグル状態を `TodayChatScreen` 内で保持する
- [x] トグルON/OFFの表示ラベルを追加する
- [x] 送信後にトグル状態を維持する
- [x] Previewでトグル込みの画面を確認できるようにする
- [x] 必要な確認を実行する

## 受け入れ条件

- [x] 今日のチャット画面に返信不要トグルが表示されている
- [x] トグルをON/OFFできる
- [x] トグルON状態が視覚的に分かる
- [x] 送信ボタン、入力欄、トグルが小画面でも破綻しにくい配置になっている
- [x] このイシューではRoom保存、AI応答API、ViewModelが実装されていない

## 確認方法

- Android Unit Testまたはビルド相当のGradleタスクが成功すること
- Preview可能なComposableがあること

## 影響範囲

- UI: 今日のチャット画面入力エリア
- Android: Compose UI
- Backend: なし
- DB: なし
- AI: 将来のAI応答呼び出し制御に影響
- Docs: `docs/issues/README.md`

## 未決事項

なし

## 確認状況

- 今日のチャット画面の入力エリアに返信不要トグルを追加済み
- Codex環境で `:app:testDebugUnitTest` の成功を確認済み
- 実行コマンド: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
