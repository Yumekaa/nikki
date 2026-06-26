# 038 チャット返答中のローディングインジケーターを追加する

## 目的

AI返答待ちの間に何も変化がなく、送信できたのか・処理中なのかが分からない問題を解消する。送信からAI返答受信までの間、ローディングバブルを表示する。

## 背景

現在の `TodayChatUiState` にはローディング状態がない。ViewModelはユーザーメッセージを保存した後すぐにAI APIを呼び出すが、完了するまでUIは何も変化しない（10秒以上かかることもある）。

ストリーミング対応（文字を逐次表示）は別途大きな変更が必要なため、このイシューでは「返答が生成中であることを示す表示」に絞る。

## 関連ドキュメント

- `docs/architecture.md`
- `docs/issues/013-connect-android-to-chat-api.md`

## 対象範囲

- `TodayChatUiState` に `isAiLoading: Boolean` を追加する
- `TodayChatViewModel` でAI呼び出し開始時に `true`、完了時（成功・失敗どちらでも）に `false` をセットする
- `TodayChatContent` に `isAiLoading` を渡す
- `TodayChatScreen` でローディングバブル（「・・・」などのインジケーター）を表示する

## 対象外

- ストリーミング（文字を逐次表示する）
- 送信ボタンの無効化（連打防止）
- ローディング中のキャンセル機能

## 実装タスク

- [ ] `TodayChatUiState` に `isAiLoading: Boolean = false` を追加する
- [ ] `TodayChatViewModel.saveAssistantMessageIfNeeded` の開始時に `isAiLoading = true` をセットする
- [ ] `saveAssistantMessageIfNeeded` の終了時（成功・失敗どちらも）に `isAiLoading = false` をセットする
- [ ] `TodayChatContent` のシグネチャに `isAiLoading: Boolean` を追加し、`TodayChatScreen` から渡す
- [ ] `TodayChatScreen` で、`isAiLoading == true` のとき左寄せのローディングバブルをメッセージ一覧の末尾に表示する
- [ ] ローディングバブルのデザインをAssistantバブルと統一する（背景色・角丸）

## 受け入れ条件

- [ ] 返信不要OFFで送信した直後からローディングバブルが表示される
- [ ] AI返答が届いたらローディングバブルが消え、AI返答バブルが表示される
- [ ] AI返答に失敗した場合もローディングバブルが消え、エラーメッセージが表示される
- [ ] 返信不要ONで送信した場合はローディングバブルが表示されない

## 確認方法

1. 返信不要OFFで送信し、送信直後にローディングバブルが出ることを確認する
2. AI返答が届いたらローディングバブルが消えることを確認する
3. API未設定や通信エラー時にローディングバブルが消え、エラー文言が出ることを確認する
4. 返信不要ONで送信し、ローディングバブルが出ないことを確認する

## 影響範囲

- UI: `ui/screen/chat/TodayChatScreen.kt`
- Android: `presentation/chat/TodayChatUiState.kt`、`presentation/chat/TodayChatViewModel.kt`
- Backend: なし
- DB: なし
- AI: なし
- Docs: なし
