# 037 チャットメッセージの表示順序バグを修正する

## 目的

AI返答がユーザーメッセージの上に表示されることがある問題を修正する。

## 背景

メッセージはRoomで `createdAtEpochMillis ASC` でソートされている。ユーザーメッセージの `createdAt` はAndroidデバイスの `Instant.now()` で設定される。AI返答の `createdAt` はBackendの Lambda ハンドラが OpenAI 呼び出しの**前**に取得した `new Date()` をそのまま返している。

デバイスとLambdaサーバーの時計にわずかなズレ（数百ms〜数秒）があると、AI返答のタイムスタンプがユーザーメッセージより古くなり、Room のソート結果が逆転する。

## 関連ドキュメント

- `docs/architecture.md`
- `docs/issues/014-save-assistant-message.md`

## 対象範囲

- `TodayChatViewModel` で、サーバーから受け取った `assistantReply.createdAt` を使わず、AI返答受信時のクライアント時刻 `Instant.now()` で上書きして保存する

## 対象外

- Backendの `createdAt` 取得タイミングの修正
- ストリーミング対応
- メッセージソートロジックの変更

## 実装タスク

- [ ] `TodayChatViewModel.saveAssistantMessageIfNeeded` で、`Message` の `createdAt` を `assistantReply.createdAt` から `Instant.now()` に変更する

## 受け入れ条件

- [ ] ユーザーメッセージ送信後、AI返答が必ずユーザーメッセージの**下**に表示される
- [ ] 複数回連続送信した場合も、ユーザー→AI→ユーザー→AIの時系列順が崩れない

## 確認方法

1. 今日のチャット画面でメッセージを送信する（返信不要OFF）
2. AI返答が届いたとき、ユーザーメッセージの下にAI返答が表示されることを確認する
3. 複数回繰り返しても順序が崩れないことを確認する

## 影響範囲

- UI: なし
- Android: `presentation/chat/TodayChatViewModel.kt`
- Backend: なし
- DB: なし
- AI: なし
- Docs: なし
